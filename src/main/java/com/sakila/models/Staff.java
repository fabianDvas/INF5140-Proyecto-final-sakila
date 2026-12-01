package com.sakila.models;

/**
 * Representa una fila de la tabla staff. Agrega Address y Store.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Staff extends Entity {

    private int staffId;
    private String firstName;
    private String lastName;
    private Address address;      // agregación
    private String email;         // opcional
    private Store store;          // agregación
    private boolean active = true;
    private String username;
    private String password;      // se guarda como hash SHA-1 (40 caracteres)

    public Staff() {
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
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

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    @Override
    public int getId() {
        return staffId;
    }

    @Override
    public void setId(int id) {
        this.staffId = id;
    }

    @Override
    public String toString() {
        return staffId + " - " + firstName + " " + lastName + (active ? "" : " [inactivo]");
    }
}