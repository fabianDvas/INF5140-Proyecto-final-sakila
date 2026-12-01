package com.sakila.controllers;

import com.sakila.data.InventoryDataContext;
import com.sakila.data.RentalDataContext;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Rental;
import com.sakila.models.Store;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controlador de inventario: copias por película y tienda, y su disponibilidad.
 * Una copia está disponible si no tiene una renta sin devolver.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class InventoryController extends CrudController<Inventory> {

    private final InventoryDataContext inventario;
    private final RentalDataContext rentas;

    /**
     * Crea el controlador de inventario.
     *
     * @param ctx contextos de datos compartidos
     */
    public InventoryController(Contextos ctx) {
        super("Inventario", ctx.inventario);
        this.inventario = ctx.inventario;
        this.rentas = ctx.rentas;
    }

    /** IDs de las copias que tienen una renta sin devolver (un HashSet permite consultar al instante). */
    private Set<Integer> idsRentados() {
        Set<Integer> ids = new HashSet<>();
        for (Rental r : rentas.getPendientes()) {
            if (r.getInventory() != null) {
                ids.add(r.getInventory().getInventoryId());
            }
        }
        return ids;
    }

    /**
     * Indica si una copia está disponible para rentar.
     *
     * @param copia la copia
     * @return {@code true} si no tiene una renta sin devolver
     */
    public boolean estaDisponible(Inventory copia) {
        return !idsRentados().contains(copia.getInventoryId());
    }

    /**
     * Copias disponibles de una película, en una tienda o en todas.
     *
     * @param pelicula la película
     * @param tienda   la tienda, o {@code null} para todas
     * @return copias disponibles
     */
    public List<Inventory> copiasDisponibles(Film pelicula, Store tienda) {
        Set<Integer> rentados = idsRentados();
        List<Inventory> resultado = new ArrayList<>();
        for (Inventory i : inventario.get(pelicula)) {
            boolean mismaTienda = tienda == null
                    || (i.getStore() != null && i.getStore().getStoreId() == tienda.getStoreId());
            if (mismaTienda && !rentados.contains(i.getInventoryId())) {
                resultado.add(i);
            }
        }
        return resultado;
    }

    /**
     * Copias disponibles de una película en todas las tiendas.
     *
     * @param pelicula la película
     * @return copias disponibles
     */
    public List<Inventory> copiasDisponibles(Film pelicula) {
        return copiasDisponibles(pelicula, null);
    }

    /**
     * Agrega varias copias de una película a una tienda.
     *
     * @param pelicula la película
     * @param tienda   la tienda
     * @param cantidad cantidad de copias (de 1 a 50)
     * @return las copias creadas
     */
    public List<Inventory> agregarCopias(Film pelicula, Store tienda, int cantidad) {
        if (cantidad < 1 || cantidad > 50) {
            throw new IllegalArgumentException("La cantidad de copias debe estar entre 1 y 50.");
        }
        List<Inventory> creadas = new ArrayList<>();
        for (int n = 0; n < cantidad; n++) {
            Inventory copia = new Inventory();
            copia.setFilm(pelicula);
            copia.setStore(tienda);
            creadas.add(crear(copia));
        }
        return creadas;
    }

    /**
     * Existencias por película: cuántas copias tiene cada una.
     *
     * @return mapa (HashMap) de ID de película a cantidad de copias
     */
    public Map<Integer, Integer> existenciasPorPelicula() {
        Map<Integer, Integer> existencias = new HashMap<>();
        for (Inventory i : listar()) {
            if (i.getFilm() != null) {
                existencias.merge(i.getFilm().getFilmId(), 1, Integer::sum);
            }
        }
        return existencias;
    }
}