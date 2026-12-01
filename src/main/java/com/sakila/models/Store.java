package com.sakila.models;

/**
 * Representa una fila de la tabla store. Agrega (tiene un) Address.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Store extends Entity {

    private int storeId;
    private int managerStaffId;   // se queda como número: ver explicación abajo
    private Address address;

    public Store() {
    }

    public int getStoreId() {
        return storeId;
    }

    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }

    public int getManagerStaffId() {
        return managerStaffId;
    }

    public void setManagerStaffId(int managerStaffId) {
        this.managerStaffId = managerStaffId;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    @Override
    public int getId() {
        return storeId;
    }

    @Override
    public void setId(int id) {
        this.storeId = id;
    }

    @Override
    public String toString() {
        String lugar = "sin dirección";
        if (address != null) {
            String ciudad = (address.getCity() == null) ? "?" : address.getCity().getCity();
            lugar = address.getAddress() + ", " + ciudad;
        }
        return storeId + " - Tienda en " + lugar;
    }
}