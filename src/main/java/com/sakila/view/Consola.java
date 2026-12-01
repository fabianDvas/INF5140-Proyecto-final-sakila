package com.sakila.view;

import com.sakila.controllers.Contextos;
import com.sakila.controllers.CrudController;
import com.sakila.controllers.FilmController;
import com.sakila.controllers.InventoryController;
import com.sakila.controllers.RentalController;
import com.sakila.models.*;
import com.sakila.otros.Validadores;
import com.sakila.reports.Estadisticas;
import com.sakila.reports.Listados;
import com.sakila.reports.Reporte;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Vista del MVC: menú de consola con CRUD genérico para las 15 tablas, renta y devolución
 * de películas y un validador de datos. Solo habla con los controladores.
 *
 * @author Fabian Figueroa
 * @version 2.0
 * @since 2026
 */
public final class Consola {

    private final Scanner in = new Scanner(System.in);
    private final Contextos ctx;
    private final InventoryController inventario;
    private final RentalController rentas;
    private final Estadisticas stats;
    /** Un controlador por cada tabla, en el orden en que se muestran en el menú. */
    private final Map<Class<? extends Entity>, CrudController<?>> tablas = new LinkedHashMap<>();

    /**
     * Crea la consola y registra el controlador de cada tabla.
     *
     * @param ctx contextos de datos ya cargados
     */
    public Consola(Contextos ctx) {
        this.ctx = ctx;

        inventario = new InventoryController(ctx);
        rentas = new RentalController(ctx, inventario);
        stats = new Estadisticas(ctx);

        tablas.put(Country.class, new CrudController<>("Países", ctx.paises));
        tablas.put(City.class, new CrudController<>("Ciudades", ctx.ciudades));
        tablas.put(Address.class, new CrudController<>("Direcciones", ctx.direcciones));
        tablas.put(Language.class, new CrudController<>("Idiomas", ctx.idiomas));
        tablas.put(Category.class, new CrudController<>("Categorías", ctx.categorias));
        tablas.put(Actor.class, new CrudController<>("Actores", ctx.actores));
        tablas.put(Film.class, new FilmController(ctx));
        tablas.put(FilmActor.class, new CrudController<>("Reparto (película-actor)", ctx.reparto));
        tablas.put(FilmCategory.class, new CrudController<>("Clasificación (película-categoría)", ctx.clasificacion));
        tablas.put(Store.class, new CrudController<>("Tiendas", ctx.tiendas));
        tablas.put(Staff.class, new CrudController<>("Empleados", ctx.empleados));
        tablas.put(Customer.class, new CrudController<>("Clientes", ctx.clientes));
        tablas.put(Inventory.class, inventario);
        tablas.put(Rental.class, rentas);
        tablas.put(Payment.class, new CrudController<>("Pagos", ctx.pagos));
    }

    /** Menú principal: se repite hasta que el usuario elija salir. */
    public void iniciar() {
        while (true) {
            System.out.println("\n=== SAKILA ===\n1. Gestión de datos (CRUD)\n2. Rentar película"
                    + "\n3. Devolver película\n4. Validar un dato\n5. Reportes y estadísticas\n0. Salir");
            int op = entero("Opción");
            if (op == 0) {
                return;
            }
            try {
                switch (op) {
                    case 1 -> menuTablas();
                    case 2 -> rentar();
                    case 3 -> System.out.println("Devuelta: " + rentas.devolver(entero("ID de la renta")));
                    case 4 -> validar();
                    case 5 -> menuReportes();
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }

    /** Abre el CRUD de la tabla elegida, hasta que el usuario elija volver. */
    private void menuTablas() {
        Class<? extends Entity> tipo;
        while ((tipo = elegirTabla()) != null) {
            crud(tipo);
        }
    }

    /**
     * Muestra las 15 tablas y pide una.
     *
     * @return la clase del modelo elegido, o {@code null} si el usuario quiere volver
     */
    private Class<? extends Entity> elegirTabla() {
        List<Class<? extends Entity>> tipos = new ArrayList<>(tablas.keySet());
        for (int i = 0; i < tipos.size(); i++) {
            System.out.println((i + 1) + ". " + tablas.get(tipos.get(i)).getTitulo());
        }
        int op = entero("Tabla (0 = volver)");
        return (op > 0 && op <= tipos.size()) ? tipos.get(op - 1) : null;
    }

    /**
     * Menú CRUD de una tabla: listar, buscar, crear, editar y eliminar.
     *
     * @param tipo clase del modelo de la tabla
     * @param <T>  tipo de entidad
     */
    @SuppressWarnings("unchecked")
    private <T extends Entity> void crud(Class<T> tipo) {
        CrudController<T> c = (CrudController<T>) tablas.get(tipo);
        boolean vinculo = esVinculo(tipo);
        while (true) {
            System.out.println("\n--- " + c.getTitulo() + " (" + c.total() + " registros) ---\n"
                    + "1. Listar  2. Buscar  3. Crear  4. Editar  5. Eliminar  0. Volver");
            int op = entero("Opción");
            if (op == 0) {
                return;
            }
            try {
                switch (op) {
                    case 1 -> mostrar(c.listar(entero("Página (1, 2, 3...)"), 15));
                    case 2 -> mostrar(c.buscar(texto("Texto a buscar")));
                    case 3 -> {
                        T nuevo = crearVacio(tipo);
                        pedir(nuevo);
                        c.crear(nuevo);
                        System.out.println("Creado: " + nuevo);
                    }
                    case 4 -> {
                        if (vinculo) {
                            throw new IllegalArgumentException("Un vínculo no se edita: elimínelo y cree otro.");
                        }
                        T original = c.buscar(entero("ID a editar"));
                        if (original == null) {
                            throw new IllegalArgumentException("No existe ese ID.");
                        }
                        T copia = copiar(tipo, original);
                        pedir(copia);
                        c.actualizar(copia);
                        System.out.println("Actualizado: " + c.buscar(copia.getId()));
                    }
                    case 5 -> {
                        if (vinculo) {
                            T clave = crearVacio(tipo);
                            System.out.println("Indique los dos registros que une el vínculo:");
                            pedir(clave);
                            System.out.println(c.eliminar(clave.getId()) ? "Vínculo eliminado." : "Ese vínculo no existe.");
                        } else {
                            int id = entero("ID a eliminar");
                            if (texto("¿Seguro? (s/n)").equalsIgnoreCase("s")) {
                                System.out.println(c.eliminar(id) ? "Listo." : "No existe ese ID.");
                            }
                        }
                    }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }

    // ---------- Formulario genérico (reflexión) ----------

    /** Nombre del campo ID de un modelo: Customer da customerId. */
    private static String nombreId(Class<?> tipo) {
        String n = tipo.getSimpleName();
        return Character.toLowerCase(n.charAt(0)) + n.substring(1) + "Id";
    }

    /** Una tabla es de enlace si su modelo no tiene un campo de ID propio (FilmActor, FilmCategory). */
    private static boolean esVinculo(Class<?> tipo) {
        try {
            tipo.getDeclaredField(nombreId(tipo));
            return false;
        } catch (NoSuchFieldException e) {
            return true;
        }
    }

    /** Campos que se piden al usuario: los del modelo, sin los estáticos ni el ID propio. */
    private static List<Field> campos(Class<?> tipo) {
        List<Field> lista = new ArrayList<>();
        for (Field f : tipo.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.getName().equals(nombreId(tipo))) {
                f.setAccessible(true);
                lista.add(f);
            }
        }
        return lista;
    }

    /** Crea un objeto vacío del tipo dado con su constructor sin parámetros. */
    private <T extends Entity> T crearVacio(Class<T> tipo) throws Exception {
        return tipo.getDeclaredConstructor().newInstance();
    }

    /** Copia un objeto para editar la copia: si algo falla, el original queda intacto. */
    private <T extends Entity> T copiar(Class<T> tipo, T original) throws Exception {
        T copia = crearVacio(tipo);
        for (Field f : campos(tipo)) {
            f.set(copia, f.get(original));
        }
        copia.setId(original.getId());
        copia.setLastUpdate(original.getLastUpdate());
        return copia;
    }

    /** Pide cada campo del objeto. Enter conserva el valor entre corchetes; "-" lo deja vacío. */
    private void pedir(Object obj) throws Exception {
        System.out.println("(Enter = mantener el valor [entre corchetes]; - = dejar vacío)");
        for (Field f : campos(obj.getClass())) {
            while (true) {
                Object actual = f.get(obj);
                String t = texto(f.getName() + (actual == null ? "" : " [" + actual + "]"));
                if (t.isEmpty()) {
                    break;
                }
                try {
                    f.set(obj, t.equals("-") ? null : convertir(f, t));
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("  Número inválido.");
                } catch (IllegalArgumentException e) {
                    System.out.println("  " + e.getMessage());
                }
            }
        }
    }

    /** Convierte el texto escrito al tipo del campo, aplicando las expresiones regulares. */
    private Object convertir(Field f, String t) {
        Class<?> tipo = f.getType();
        if (Entity.class.isAssignableFrom(tipo)) { // llave foránea: el usuario escribe el ID
            Entity e = tablas.get(tipo).getDatos().get(Integer.parseInt(t));
            if (e == null) {
                throw new IllegalArgumentException("No existe " + tipo.getSimpleName() + " con ese ID.");
            }
            return e;
        }
        Validadores.validarCampo(f.getName(), t);
        if (tipo == String.class) {
            return t;
        } else if (tipo == int.class || tipo == Integer.class) {
            return Integer.parseInt(t);
        } else if (tipo == boolean.class) {
            return Set.of("s", "si", "sí", "true", "1").contains(t.toLowerCase());
        } else if (tipo == BigDecimal.class) {
            return new BigDecimal(t);
        } else if (tipo == LocalDateTime.class) {
            return Validadores.parsearFechaHora(t);
        }
        throw new IllegalArgumentException("Tipo no soportado: " + tipo.getSimpleName());
    }

    // ---------- Renta y validador ----------

    /** Renta una película: toma la primera copia disponible y cobra la tarifa. */
    private void rentar() {
        Customer cliente = ctx.clientes.get(entero("ID del cliente"));
        Film pelicula = ctx.peliculas.get(entero("ID de la película"));
        Staff empleado = ctx.empleados.get(entero("ID del empleado"));
        if (cliente == null || pelicula == null || empleado == null) {
            throw new IllegalArgumentException("El cliente, la película o el empleado no existe.");
        }
        List<Inventory> libres = inventario.copiasDisponibles(pelicula);
        if (libres.isEmpty()) {
            throw new IllegalArgumentException("No hay copias disponibles de " + pelicula.getTitle() + ".");
        }
        System.out.println("Renta registrada y cobrada: " + rentas.rentar(cliente, libres.get(0), empleado));
    }

    /** Prueba las expresiones regulares con un valor escrito por el usuario. */
    private void validar() {
        int op = entero("1 Fecha, 2 Cédula, 3 SSN, 4 Teléfono, 5 Correo");
        String valor = texto("Valor a validar");
        boolean ok = switch (op) {
            case 1 -> {
                try {
                    Validadores.parsearFechaHora(valor);
                    yield true;
                } catch (IllegalArgumentException e) {
                    yield false;
                }
            }
            case 2 -> Validadores.coincide(Validadores.CEDULA, valor);
            case 3 -> Validadores.coincide(Validadores.SSN, valor);
            case 4 -> Validadores.coincide(Validadores.TELEFONO, valor);
            case 5 -> Validadores.coincide(Validadores.EMAIL, valor);
            default -> throw new IllegalArgumentException("Opción no válida.");
        };
        System.out.println(ok ? "  Válido." : "  NO válido.");
    }

    // ---------- Reportes ----------

    /** Menú de reportes: muestra el elegido en pantalla y ofrece exportarlo a CSV o JSON. */
    private void menuReportes() throws Exception {
        System.out.println("\n--- REPORTES Y ESTADÍSTICAS ---\n1. Listado de una tabla\n2. Resumen general (totales y promedios)"
                + "\n3. Películas en inventario\n4. Actores y sus películas\n5. Rentas por tienda/ciudad/país/cliente"
                + "\n6. Cobros por tienda/ciudad/país/cliente\n7. Aging de cuentas por cobrar\n8. Top 10 películas más rentadas");
        Reporte r = switch (entero("Opción")) {
            case 1 -> listado();
            case 2 -> stats.resumen();
            case 3 -> stats.peliculasEnInventario();
            case 4 -> stats.actoresYPeliculas();
            case 5 -> stats.rentasPor(criterio());
            case 6 -> stats.pagosPor(criterio());
            case 7 -> stats.aging(corte());
            case 8 -> stats.topPeliculas();
            default -> throw new IllegalArgumentException("Opción no válida.");
        };
        r.imprimir(20);
        String formato = texto("Exportar: 1 = CSV, 2 = JSON, 3 = ambos, Enter = no");
        if (formato.equals("1") || formato.equals("3")) {
            System.out.println("Guardado: " + r.guardar("csv"));
        }
        if (formato.equals("2") || formato.equals("3")) {
            System.out.println("Guardado: " + r.guardar("json"));
        }
    }

    /** Pide una tabla y arma su listado completo. */
    private Reporte listado() throws Exception {
        Class<? extends Entity> tipo = elegirTabla();
        if (tipo == null) {
            throw new IllegalArgumentException("Tabla no válida.");
        }
        CrudController<?> c = tablas.get(tipo);
        return Listados.deTabla("Listado de " + c.getTitulo(), tipo, c.listar());
    }

    /** Pide cómo agrupar los reportes de rentas y cobros. */
    private String criterio() {
        return switch (entero("1 Tienda, 2 Ciudad, 3 País, 4 Cliente")) {
            case 1 -> "tienda";
            case 2 -> "ciudad";
            case 3 -> "país";
            case 4 -> "cliente";
            default -> throw new IllegalArgumentException("Opción no válida.");
        };
    }

    /** Pide la fecha de corte del aging; con Enter usa la renta más reciente. */
    private LocalDateTime corte() {
        String t = texto("Fecha de corte yyyy-MM-dd (Enter = la renta más reciente)");
        return t.isEmpty() ? stats.fechaMasReciente() : Validadores.parsearFechaHora(t);
    }

    // ---------- Utilidades de entrada y salida ----------

    /** Muestra los primeros 20 elementos de una lista y el total. */
    private void mostrar(List<?> lista) {
        for (int i = 0; i < Math.min(20, lista.size()); i++) {
            System.out.println("  " + lista.get(i));
        }
        System.out.println("  (" + lista.size() + " en total)");
    }

    /** Lee una línea de texto sin espacios sobrantes. */
    private String texto(String etiqueta) {
        System.out.print(etiqueta + ": ");
        return in.nextLine().trim();
    }

    /** Lee un entero, insistiendo hasta que se escriba uno válido. */
    private int entero(String etiqueta) {
        while (true) {
            try {
                return Integer.parseInt(texto(etiqueta));
            } catch (NumberFormatException e) {
                System.out.println("  Escriba un número entero.");
            }
        }
    }
}