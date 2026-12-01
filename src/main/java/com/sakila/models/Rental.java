package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa una fila de la tabla rental. Agrega Inventory, Customer y Staff.
 * Una renta sin devolver tiene returnDate nulo.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Rental extends Entity {

    private int rentalId;
    private LocalDateTime rentalDate;
    private Inventory inventory;     // agregación
    private Customer customer;       // agregación
    private LocalDateTime returnDate; // opcional: nulo si aún no se devuelve
    private Staff staff;             // agregación

    /** Crea una renta vacía. */
    public Rental() {
    }

    /**
     * Obtiene el ID de la renta.
     *
     * @return el ID de la renta
     */
    public int getRentalId() {
        return rentalId;
    }

    /**
     * Asigna el ID de la renta.
     *
     * @param rentalId el ID de la renta
     */
    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    /**
     * Obtiene la fecha y hora de la renta.
     *
     * @return la fecha de renta
     */
    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    /**
     * Asigna la fecha y hora de la renta.
     *
     * @param rentalDate la fecha de renta
     */
    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    /**
     * Obtiene la copia rentada.
     *
     * @return la copia del inventario
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Asigna la copia rentada.
     *
     * @param inventory la copia del inventario
     */
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Obtiene el cliente que rentó.
     *
     * @return el cliente
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Asigna el cliente que rentó.
     *
     * @param customer el cliente
     */
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
     * Obtiene la fecha de devolución (nula si aún no se devuelve).
     *
     * @return la fecha de devolución
     */
    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    /**
     * Asigna la fecha de devolución.
     *
     * @param returnDate la fecha de devolución
     */
    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    /**
     * Obtiene el empleado que atendió la renta.
     *
     * @return el empleado
     */
    public Staff getStaff() {
        return staff;
    }

    /**
     * Asigna el empleado que atendió la renta.
     *
     * @param staff el empleado
     */
    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    /** {@inheritDoc} */
    @Override
    public int getId() {
        return rentalId;
    }

    /** {@inheritDoc} */
    @Override
    public void setId(int id) {
        this.rentalId = id;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        String copia = (inventory == null) ? "?" : inventory.toString();
        String cliente = (customer == null) ? "?" : customer.getFirstName() + " " + customer.getLastName();
        String estado = (returnDate == null) ? "SIN DEVOLVER" : "devuelta " + returnDate;
        return rentalId + " - " + cliente + " | copia " + copia + " | " + rentalDate + " | " + estado;
    }
}