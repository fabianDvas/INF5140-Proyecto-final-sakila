package com.sakila.models;

/**
 * Representa una fila de la tabla inventory: una copia física de una película en una tienda.
 * Agrega Film y Store.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Inventory extends Entity {

    private int inventoryId;
    private Film film;       // agregación
    private Store store;     // agregación

    /** Crea una copia vacía. */
    public Inventory() {
    }

    /**
     * Obtiene el ID de la copia.
     *
     * @return el ID de la copia
     */
    public int getInventoryId() {
        return inventoryId;
    }

    /**
     * Asigna el ID de la copia.
     *
     * @param inventoryId el ID de la copia
     */
    public void setInventoryId(int inventoryId) {
        this.inventoryId = inventoryId;
    }

    /**
     * Obtiene la película de la copia.
     *
     * @return la película
     */
    public Film getFilm() {
        return film;
    }

    /**
     * Asigna la película de la copia.
     *
     * @param film la película
     */
    public void setFilm(Film film) {
        this.film = film;
    }

    /**
     * Obtiene la tienda donde está la copia.
     *
     * @return la tienda
     */
    public Store getStore() {
        return store;
    }

    /**
     * Asigna la tienda donde está la copia.
     *
     * @param store la tienda
     */
    public void setStore(Store store) {
        this.store = store;
    }

    /** {@inheritDoc} */
    @Override
    public int getId() {
        return inventoryId;
    }

    /** {@inheritDoc} */
    @Override
    public void setId(int id) {
        this.inventoryId = id;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        String titulo = (film == null) ? "?" : film.getTitle();
        String tienda = (store == null) ? "?" : String.valueOf(store.getStoreId());
        return inventoryId + " - " + titulo + " (tienda " + tienda + ")";
    }
}