package com.sakila.Pruebas;

import com.sakila.data.CountryDataContext;
import com.sakila.models.Country;

public class PruebaGestor {
    public static void main(String[] args) {
        CountryDataContext gestor = new CountryDataContext();

        Country nuevo = new Country();
        nuevo.setCountry("Test Land");
        gestor.post(nuevo);
        System.out.println("Creado: " + nuevo);

        nuevo.setCountry("Test Land 2");
        gestor.put(nuevo);
        System.out.println("Actualizado: " + gestor.get(nuevo.getCountryId()));

        System.out.println("Eliminado: " + gestor.delete(nuevo.getCountryId()));
        System.out.println("Total: " + gestor.get().size());

        try {
            gestor.delete(1);
        } catch (RuntimeException e) {
            System.out.println("Esperado: " + e.getMessage());
        }
    }
}