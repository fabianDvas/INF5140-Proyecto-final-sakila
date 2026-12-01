package com.sakila.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa una fila de la tabla payment. Agrega Customer, Staff y (opcional) Rental.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Payment extends Entity {

    private int paymentId;
    private Customer customer;        // agregación
    private Staff staff;              // agregación
    private Rental rental;            // agregación opcional
    private BigDecimal amount;
    private LocalDateTime paymentDate;

    /** Crea un pago vacío. */
    public Payment() {
    }

    /**
     * Obtiene el ID del pago.
     *
     * @return el ID del pago
     */
    public int getPaymentId() {
        return paymentId;
    }

    /**
     * Asigna el ID del pago.
     *
     * @param paymentId el ID del pago
     */
    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * Obtiene el cliente que pagó.
     *
     * @return el cliente
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Asigna el cliente que pagó.
     *
     * @param customer el cliente
     */
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
     * Obtiene el empleado que cobró.
     *
     * @return el empleado
     */
    public Staff getStaff() {
        return staff;
    }

    /**
     * Asigna el empleado que cobró.
     *
     * @param staff el empleado
     */
    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    /**
     * Obtiene la renta que se paga (puede ser nula).
     *
     * @return la renta
     */
    public Rental getRental() {
        return rental;
    }

    /**
     * Asigna la renta que se paga.
     *
     * @param rental la renta (puede ser nula)
     */
    public void setRental(Rental rental) {
        this.rental = rental;
    }

    /**
     * Obtiene el monto pagado.
     *
     * @return el monto
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Asigna el monto pagado.
     *
     * @param amount el monto
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Obtiene la fecha y hora del pago.
     *
     * @return la fecha del pago
     */
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    /**
     * Asigna la fecha y hora del pago.
     *
     * @param paymentDate la fecha del pago
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    /** {@inheritDoc} */
    @Override
    public int getId() {
        return paymentId;
    }

    /** {@inheritDoc} */
    @Override
    public void setId(int id) {
        this.paymentId = id;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        String cliente = (customer == null) ? "?" : customer.getFirstName() + " " + customer.getLastName();
        return paymentId + " - " + cliente + " pagó " + amount + " el " + paymentDate;
    }
}