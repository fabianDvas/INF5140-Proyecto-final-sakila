package com.sakila.models;


/**
 * Representa una fila de la tabla address. Agrega (tiene un) City.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Address extends Entity {

    private int addressId;
    private String address;
    private String address2;     // opcional
    private String district;
    private City city;           // agregación: en vez de int cityId
    private String postalCode;   // opcional
    private String phone;

    public Address() {
    }

    @Override
    public int getId() {
        return addressId;
    }

    @Override
    public void setId(int id) {
        this.addressId = id;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        String ciudad = (city == null) ? "sin ciudad" : city.getCity();
        return addressId + " - " + address + ", " + district + ", " + ciudad;
    }
}