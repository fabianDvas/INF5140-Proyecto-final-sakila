package com.sakila.models;

/**
 * Representa una fila de la tabla categoria.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Category extends Entity {

    private int categoryId;
    private String name;

    public Category() {
    }

    public Category(int categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }


    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int getId() {
        return categoryId;
    }

    @Override
    public void setId(int id) {
        this.categoryId = id;
    }

    @Override
    public String toString() {
        return categoryId + " - " + name;
    }
}