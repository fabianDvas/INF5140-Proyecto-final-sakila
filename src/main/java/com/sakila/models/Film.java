package com.sakila.models;

import java.math.BigDecimal;

/**
 * Representa una fila de la tabla film. Agrega Language (y opcionalmente otro Language original).
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Film extends Entity {

    private int filmId;
    private String title;
    private String description;               // opcional
    private Integer releaseYear;              // opcional
    private Language language;                // agregación (obligatoria)
    private Language originalLanguage;        // agregación (opcional)
    private int rentalDuration = 3;
    private BigDecimal rentalRate = new BigDecimal("4.99");
    private Integer length;                   // opcional (minutos)
    private BigDecimal replacementCost = new BigDecimal("19.99");
    private String rating = "G";
    private String specialFeatures;           // opcional: "Trailers,Deleted Scenes"

    public Film() {
    }

    public int getFilmId() {
        return filmId;
    }

    public void setFilmId(int filmId) {
        this.filmId = filmId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public Language getOriginalLanguage() {
        return originalLanguage;
    }

    public void setOriginalLanguage(Language originalLanguage) {
        this.originalLanguage = originalLanguage;
    }

    public int getRentalDuration() {
        return rentalDuration;
    }

    public void setRentalDuration(int rentalDuration) {
        this.rentalDuration = rentalDuration;
    }

    public BigDecimal getRentalRate() {
        return rentalRate;
    }

    public void setRentalRate(BigDecimal rentalRate) {
        this.rentalRate = rentalRate;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }

    public BigDecimal getReplacementCost() {
        return replacementCost;
    }

    public void setReplacementCost(BigDecimal replacementCost) {
        this.replacementCost = replacementCost;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getSpecialFeatures() {
        return specialFeatures;
    }

    public void setSpecialFeatures(String specialFeatures) {
        this.specialFeatures = specialFeatures;
    }

    @Override
    public int getId() {
        return filmId;
    }

    @Override
    public void setId(int id) {
        this.filmId = id;
    }

    @Override
    public String toString() {
        return filmId + " - " + title + " [" + rating + "]";
    }
}