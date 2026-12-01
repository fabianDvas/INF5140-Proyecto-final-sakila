package com.sakila.reports;

import com.sakila.controllers.Contextos;
import com.sakila.models.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

/**
 * Estadísticas del negocio de renta de películas: totales, promedios, rentas y cobros
 * agrupados, actores con sus películas, existencias en inventario y aging de cuentas por cobrar.
 * Cada método devuelve un {@link Reporte}.
 *
 * @author Fabian Figueroa
 * @version 1.0
 * @since 2026
 */
public final class Estadisticas {

    private final Contextos ctx;

    /**
     * Crea el generador de estadísticas sobre los datos ya cargados.
     *
     * @param ctx contextos de datos compartidos
     */
    public Estadisticas(Contextos ctx) {
        this.ctx = ctx;
    }

    // ---------- Totales y promedios ----------

    /**
     * Resumen general: totales y promedios de películas, inventario, actores, rentas y cobros.
     *
     * @return reporte de dos columnas (métrica y valor)
     */
    public Reporte resumen() {
        double cobrado = ctx.pagos.get().stream().mapToDouble(p -> p.getAmount().doubleValue()).sum();
        int peliculas = ctx.peliculas.get().size();
        int copias = ctx.inventario.get().size();
        int actores = ctx.actores.get().size();
        int clientes = ctx.clientes.getActivos().size();
        int pagos = ctx.pagos.get().size();
        long sinDevolver = ctx.rentas.get().stream().filter(r -> r.getReturnDate() == null).count();
        List<List<String>> filas = List.of(
                fila("Total de películas", peliculas),
                fila("Total de copias en inventario", copias),
                fila("Promedio de copias por película", promedio(copias, peliculas)),
                fila("Total de actores", actores),
                fila("Promedio de películas por actor", promedio(ctx.reparto.get().size(), actores)),
                fila("Total de clientes activos", clientes),
                fila("Total de rentas", ctx.rentas.get().size()),
                fila("Rentas sin devolver", sinDevolver),
                fila("Total cobrado", dinero(cobrado)),
                fila("Promedio por pago", promedio(cobrado, pagos)),
                fila("Promedio cobrado por cliente activo", promedio(cobrado, clientes)));
        return new Reporte("Resumen general", List.of("Métrica", "Valor"), filas);
    }

    // ---------- Rentas y cobros agrupados ----------

    /**
     * Rentas agrupadas. Por tienda se usa la tienda dueña de la copia; por ciudad, país y
     * cliente se usa la dirección del cliente que rentó.
     *
     * @param criterio "tienda", "ciudad", "país" o "cliente"
     * @return reporte con total, suma de tarifas y promedio por grupo
     */
    public Reporte rentasPor(String criterio) {
        return agrupar("Rentas por " + criterio, criterio, "Valor de tarifas", ctx.rentas.get(),
                r -> criterio.equals("tienda")
                        ? "Tienda " + r.getInventory().getStore().getStoreId()
                        : claveCliente(r.getCustomer(), criterio),
                r -> r.getInventory().getFilm().getRentalRate().doubleValue(), 0);
    }

    /**
     * Cobros (pagos) agrupados. Por tienda se usa la tienda del empleado que cobró; por ciudad,
     * país y cliente se usa la dirección del cliente que pagó.
     *
     * @param criterio "tienda", "ciudad", "país" o "cliente"
     * @return reporte con total, monto cobrado y promedio por grupo
     */
    public Reporte pagosPor(String criterio) {
        return agrupar("Cobros por " + criterio, criterio, "Monto cobrado", ctx.pagos.get(),
                p -> criterio.equals("tienda")
                        ? "Tienda " + p.getStaff().getStore().getStoreId()
                        : claveCliente(p.getCustomer(), criterio),
                p -> p.getAmount().doubleValue(), 0);
    }

    /**
     * Las 10 películas más rentadas.
     *
     * @return reporte con las 10 primeras películas
     */
    public Reporte topPeliculas() {
        return agrupar("Top 10 películas más rentadas", "Película", "Valor de tarifas", ctx.rentas.get(),
                r -> r.getInventory().getFilm().getTitle(),
                r -> r.getInventory().getFilm().getRentalRate().doubleValue(), 10);
    }

    // ---------- Inventario y actores ----------

    /**
     * Películas que tienen copias, con cuántas hay, cuántas están rentadas y cuántas disponibles.
     *
     * @return reporte con una fila por película
     */
    public Reporte peliculasEnInventario() {
        Set<Integer> fuera = new HashSet<>(); // IDs de copias que están rentadas ahora
        for (Rental r : ctx.rentas.get()) {
            if (r.getReturnDate() == null) {
                fuera.add(r.getInventory().getInventoryId());
            }
        }
        Map<Integer, int[]> porPelicula = new HashMap<>(); // filmId -> {copias, rentadas}
        for (Inventory i : ctx.inventario.get()) {
            int[] c = porPelicula.computeIfAbsent(i.getFilm().getFilmId(), k -> new int[2]);
            c[0]++;
            if (fuera.contains(i.getInventoryId())) {
                c[1]++;
            }
        }
        List<List<String>> filas = new ArrayList<>();
        for (Film f : ctx.peliculas.get()) {
            int[] c = porPelicula.get(f.getFilmId());
            if (c != null) {
                filas.add(List.of(String.valueOf(f.getFilmId()), f.getTitle(),
                        String.valueOf(c[0]), String.valueOf(c[1]), String.valueOf(c[0] - c[1])));
            }
        }
        return new Reporte("Películas en inventario",
                List.of("ID", "Título", "Copias", "Rentadas", "Disponibles"), filas);
    }

    /**
     * Cada actor con la cantidad de películas en que participa y sus títulos.
     *
     * @return reporte ordenado de más a menos películas
     */
    public Reporte actoresYPeliculas() {
        Map<Integer, List<String>> titulos = new HashMap<>(); // actorId -> títulos
        for (FilmActor fa : ctx.reparto.get()) {
            titulos.computeIfAbsent(fa.getActor().getActorId(), k -> new ArrayList<>())
                    .add(fa.getFilm().getTitle());
        }
        List<List<String>> filas = new ArrayList<>();
        for (Actor a : ctx.actores.get()) {
            List<String> lista = titulos.getOrDefault(a.getActorId(), List.of());
            filas.add(List.of(String.valueOf(a.getActorId()), a.getFirstName() + " " + a.getLastName(),
                    String.valueOf(lista.size()), String.join("; ", lista)));
        }
        filas.sort((x, y) -> Integer.parseInt(y.get(2)) - Integer.parseInt(x.get(2)));
        return new Reporte("Actores y sus películas", List.of("ID", "Actor", "Películas", "Títulos"), filas);
    }

    // ---------- Aging de cuentas por cobrar ----------

    /**
     * Fecha de la renta más reciente registrada (sirve como fecha de corte por defecto, porque
     * los datos de Sakila son de 2005 y 2006).
     *
     * @return la fecha más reciente, o la actual si no hay rentas
     */
    public LocalDateTime fechaMasReciente() {
        return ctx.rentas.get().stream().map(Rental::getRentalDate)
                .max(Comparator.naturalOrder()).orElse(LocalDateTime.now());
    }

    /**
     * Aging de cuentas por cobrar: las películas rentadas que siguen sin devolverse, clasificadas
     * por los días transcurridos desde la renta hasta la fecha de corte. El saldo de cada renta es
     * su tarifa menos lo ya cobrado.
     *
     * @param corte fecha contra la que se cuentan los días
     * @return reporte con los rangos de 0-30, 31-60, 61-90 y más de 90 días, y un total
     */
    public Reporte aging(LocalDateTime corte) {
        Map<Integer, Double> cobrado = new HashMap<>(); // rentalId -> monto ya cobrado
        for (Payment p : ctx.pagos.get()) {
            if (p.getRental() != null) {
                cobrado.merge(p.getRental().getRentalId(), p.getAmount().doubleValue(), Double::sum);
            }
        }
        String[] rangos = {"0-30 días", "31-60 días", "61-90 días", "Más de 90 días"};
        int[] cantidad = new int[4];
        double[] saldo = new double[4];
        for (Rental r : ctx.rentas.get()) {
            if (r.getReturnDate() != null) {
                continue;
            }
            long dias = ChronoUnit.DAYS.between(r.getRentalDate(), corte);
            int b = dias <= 30 ? 0 : dias <= 60 ? 1 : dias <= 90 ? 2 : 3;
            double tarifa = r.getInventory().getFilm().getRentalRate().doubleValue();
            cantidad[b]++;
            saldo[b] += Math.max(0, tarifa - cobrado.getOrDefault(r.getRentalId(), 0.0));
        }
        List<List<String>> filas = new ArrayList<>();
        int totalCantidad = 0;
        double totalSaldo = 0;
        for (int b = 0; b < 4; b++) {
            filas.add(List.of(rangos[b], String.valueOf(cantidad[b]), dinero(saldo[b])));
            totalCantidad += cantidad[b];
            totalSaldo += saldo[b];
        }
        filas.add(List.of("TOTAL", String.valueOf(totalCantidad), dinero(totalSaldo)));
        return new Reporte("Aging de cuentas por cobrar (corte " + corte.toLocalDate() + ")",
                List.of("Antigüedad", "Rentas sin devolver", "Saldo por cobrar"), filas);
    }

    // ---------- Utilidades ----------

    /**
     * Agrupa datos con un HashMap (clave del grupo -> {cantidad, suma}) y arma el reporte
     * ordenado de mayor a menor suma. Con límite 0 agrega una fila TOTAL.
     */
    private static <T> Reporte agrupar(String titulo, String columna, String nombreValor, List<T> datos,
                                       Function<T, String> clave, ToDoubleFunction<T> valor, int limite) {
        Map<String, double[]> grupos = new HashMap<>();
        for (T d : datos) {
            double[] g = grupos.computeIfAbsent(clave.apply(d), k -> new double[2]);
            g[0]++;
            g[1] += valor.applyAsDouble(d);
        }
        List<Map.Entry<String, double[]>> orden = new ArrayList<>(grupos.entrySet());
        orden.sort((a, b) -> {
            int c = Double.compare(b.getValue()[1], a.getValue()[1]);
            return c != 0 ? c : a.getKey().compareTo(b.getKey());
        });
        List<List<String>> filas = new ArrayList<>();
        double cantidad = 0;
        double suma = 0;
        for (int i = 0; i < orden.size(); i++) {
            double[] g = orden.get(i).getValue();
            cantidad += g[0];
            suma += g[1];
            if (limite == 0 || i < limite) {
                filas.add(List.of(orden.get(i).getKey(), String.valueOf((int) g[0]), dinero(g[1]),
                        promedio(g[1], g[0])));
            }
        }
        if (limite == 0) {
            filas.add(List.of("TOTAL", String.valueOf((int) cantidad), dinero(suma), promedio(suma, cantidad)));
        }
        return new Reporte(titulo, List.of(columna, "Total", nombreValor, "Promedio"), filas);
    }

    /** Texto que identifica al cliente según el criterio: su ciudad, su país o él mismo. */
    private static String claveCliente(Customer c, String criterio) {
        City ciudad = c.getAddress().getCity();
        return switch (criterio) {
            case "ciudad" -> ciudad.getCity() + ", " + ciudad.getCountry().getCountry();
            case "país" -> ciudad.getCountry().getCountry();
            default -> c.getFirstName() + " " + c.getLastName() + " (#" + c.getCustomerId() + ")";
        };
    }

    /** Crea una fila de dos celdas: nombre y valor. */
    private static List<String> fila(String nombre, Object valor) {
        return List.of(nombre, String.valueOf(valor));
    }

    /** Da formato de dinero con dos decimales. */
    private static String dinero(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    /** Divide con dos decimales, devolviendo 0.00 si no hay elementos. */
    private static String promedio(double total, double n) {
        return dinero(n == 0 ? 0 : total / n);
    }
}