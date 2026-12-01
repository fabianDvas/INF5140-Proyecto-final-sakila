package com.sakila.models;

/**
 * Representa una fila de la tabla city. Agrega (tiene un) Country.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class City extends Entity {

    private int cityId;
    private String city;
    private Country country;   // agregación: en vez de int countryId

    public City() {
    }

    public City(int cityId, String city, Country country) {
        this.cityId = cityId;
        this.city = city;
        this.country = country;
    }

    @Override
    public int getId() {
        return cityId;
    }

    @Override
    public void setId(int id) {
        this.cityId = id;
    }

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    @Override
    public String toString() {
        String pais = (country == null) ? "sin país" : country.getCountry();
        return cityId + " - " + city + " (" + pais + ")";
    }
}