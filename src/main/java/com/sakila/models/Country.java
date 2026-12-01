package com.sakila.models;

/**
 * Representa una fila de la tabla country.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Country extends Entity {

    private int countryId;
    private String country;

    public Country() {
    }



    public Country(int countryId, String country) {
        this.countryId = countryId;
        this.country = country;
    }

    @Override
    public int getId() {
        return countryId;
    }

    @Override
    public void setId(int id) {
        this.countryId = id;
    }

    public int getCountryId() {
        return countryId;
    }

    public void setCountryId(int countryId) {
        this.countryId = countryId;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public String toString() {
        return countryId + " - " + country;
    }
}