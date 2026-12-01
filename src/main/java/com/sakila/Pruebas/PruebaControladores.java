package com.sakila.Pruebas;

import com.sakila.controllers.Contextos;
import com.sakila.controllers.FilmController;
import com.sakila.controllers.InventoryController;
import com.sakila.controllers.RentalController;
import com.sakila.models.Actor;
import com.sakila.models.Category;
import com.sakila.models.Customer;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import java.util.ArrayList;
import java.util.List;

public class PruebaControladores {
    public static void main(String[] args) {
        Contextos ctx = new Contextos();
        FilmController peliculas = new FilmController(ctx);
        InventoryController inventario = new InventoryController(ctx);
        RentalController rentas = new RentalController(ctx, inventario);

        Film f1 = peliculas.buscar(1);
        System.out.println("Reparto de " + f1.getTitle() + ": " + peliculas.actoresDe(f1).size() + " actores");
        System.out.println("Categorías: " + peliculas.categoriasDe(f1));

        // 1. Película nueva con reparto y categoría
        Film nueva = new Film();
        nueva.setTitle("PELICULA DEL CONTROLADOR");
        nueva.setLanguage(ctx.idiomas.get(1));
        List<Actor> actores = List.of(ctx.actores.get(1), ctx.actores.get(2));
        List<Category> categorias = List.of(ctx.categorias.get(1));
        Film creada = peliculas.crearConVinculos(nueva, actores, categorias);
        System.out.println("\n1. Creada: " + creada + " | actores: " + peliculas.actoresDe(creada).size()
                + " | categorías: " + peliculas.categoriasDe(creada).size());

        // 2. Dos copias en la tienda 1
        inventario.agregarCopias(creada, ctx.tiendas.get(1), 2);
        System.out.println("2. Copias disponibles: " + inventario.copiasDisponibles(creada).size());

        // 3. Rentar
        Customer cliente = ctx.clientes.get(1);
        Staff empleado = ctx.empleados.get(1);
        int pagosAntes = rentas.pagosDe(cliente).size();
        Inventory copia = inventario.copiasDisponibles(creada).get(0);
        Rental renta = rentas.rentar(cliente, copia, empleado);
        System.out.println("3. Rentada: " + renta);
        System.out.println("   Pagos del cliente: " + pagosAntes + " -> " + rentas.pagosDe(cliente).size());
        System.out.println("   Copias disponibles ahora: " + inventario.copiasDisponibles(creada).size());

        // 4. Reglas de negocio
        try {
            rentas.rentar(cliente, copia, empleado);
        } catch (RuntimeException e) {
            System.out.println("4a. " + e.getMessage());
        }
        Customer inactivo = null;
        for (Customer c : ctx.clientes.get()) {
            if (!c.isActive()) {
                inactivo = c;
                break;
            }
        }
        try {
            rentas.rentar(inactivo, inventario.copiasDisponibles(creada).get(0), empleado);
        } catch (RuntimeException e) {
            System.out.println("4b. " + e.getMessage());
        }

        // 5. Devolver
        Rental devuelta = rentas.devolver(renta.getRentalId());
        System.out.println("5. Devuelta: " + devuelta);
        System.out.println("   Copias disponibles ahora: " + inventario.copiasDisponibles(creada).size());
        try {
            rentas.devolver(renta.getRentalId());
        } catch (RuntimeException e) {
            System.out.println("5b. " + e.getMessage());
        }

        // 6. Existencias
        System.out.println("6. Existencias de la película: "
                + inventario.existenciasPorPelicula().get(creada.getFilmId()));

        // 7. Limpieza (orden: pagos, renta, copias, película)
        try {
            peliculas.eliminarConVinculos(creada);
        } catch (RuntimeException e) {
            System.out.println("7a. " + e.getMessage());
        }
        for (Payment p : rentas.pagosDe(cliente)) {
            if (p.getRental() != null && p.getRental().getRentalId() == renta.getRentalId()) {
                ctx.pagos.delete(p.getId());
            }
        }
        rentas.eliminar(renta.getRentalId());
        for (Inventory i : new ArrayList<>(ctx.inventario.get(creada))) {
            inventario.eliminar(i.getInventoryId());
        }
        System.out.println("7b. Película eliminada: " + peliculas.eliminarConVinculos(creada));

        System.out.println("\nTotales finales: películas " + ctx.peliculas.get().size()
                + ", copias " + ctx.inventario.get().size()
                + ", rentas " + ctx.rentas.get().size()
                + ", pagos " + ctx.pagos.get().size());
    }
}