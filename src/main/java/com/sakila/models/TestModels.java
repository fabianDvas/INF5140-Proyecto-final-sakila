package com.sakila.models;

import com.sakila.models.Country;

public class TestModels {
    public static void main(String[] args) {
        Country c = new Country(1, "Dominican Republic");
        System.out.println(c);
    }
}