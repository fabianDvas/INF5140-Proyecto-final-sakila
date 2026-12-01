package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Representa una fila de la tabla customer. Agrega Store y Address.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Customer extends Entity {

    private int customerId;
    private Store store;          // agregación
    private String firstName;
    private String lastName;
    private String email;         // opcional
    private Address address;      // agregación
    private boolean active = true;
    private LocalDateTime createDate;

    public Customer() {
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    @Override
    public int getId() {
        return customerId;
    }

    @Override
    public void setId(int id) {
        this.customerId = id;
    }

    @Override
    public String toString() {
        return customerId + " - " + firstName + " " + lastName + (active ? "" : " [inactivo]");
    }
}