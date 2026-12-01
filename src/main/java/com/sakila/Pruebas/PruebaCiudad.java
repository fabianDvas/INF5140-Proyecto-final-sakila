package com.sakila.Pruebas;

import com.sakila.data.CityDataContext;
import com.sakila.data.CountryDataContext;
import com.sakila.models.City;
import com.sakila.models.Country;

public class PruebaCiudad {
    public static void main(String[] args) {
        CountryDataContext paises = new CountryDataContext();
        CityDataContext ciudades = new CityDataContext();

        System.out.println("Total ciudades: " + ciudades.get().size());
        System.out.println("Ciudad #1: " + ciudades.get(1));

        Country rd = paises.get("Dominican").get(0);
        System.out.println("Ciudades de " + rd.getCountry() + ": " + ciudades.get(rd).size());

        City nueva = new City();
        nueva.setCity("Ciudad Prueba");
        nueva.setCountry(rd);
        ciudades.post(nueva);
        System.out.println("Creada: " + nueva);

        nueva.setCity("Ciudad Prueba 2");
        ciudades.put(nueva);
        System.out.println("Actualizada: " + ciudades.get(nueva.getCityId()));

        System.out.println("Eliminada: " + ciudades.delete(nueva.getCityId()));
    }
}