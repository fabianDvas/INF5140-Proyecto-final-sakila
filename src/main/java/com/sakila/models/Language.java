package com.sakila.models;

/**
 * Representa una fila de la tabla language.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Language extends Entity {

    private int languageId;
    private String name;

    public Language() {
    }

    public Language(int languageId, String name) {
        this.languageId = languageId;
        this.name = name;
    }

    public int getLanguageId() {
        return languageId;
    }

    public void setLanguageId(int languageId) {
        this.languageId = languageId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int getId() {
        return languageId;
    }

    @Override
    public void setId(int id) {
        this.languageId = id;
    }

    @Override
    public String toString() {
        return languageId + " - " + name;
    }
}