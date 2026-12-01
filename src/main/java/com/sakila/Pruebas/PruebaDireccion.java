package com.sakila.Pruebas;

import com.sakila.data.AddressDataContext;
import com.sakila.data.CityDataContext;
import com.sakila.models.Address;
import com.sakila.models.City;

public class PruebaDireccion {
    public static void main(String[] args) {
        CityDataContext ciudades = new CityDataContext();
        AddressDataContext direcciones = new AddressDataContext();

        System.out.println("Total direcciones: " + direcciones.get().size());
        System.out.println("Dirección #1: " + direcciones.get(1));

        City ciudad = ciudades.get(1);
        Address nueva = new Address();
        nueva.setAddress("Calle Prueba 123");
        nueva.setDistrict("Distrito Test");
        nueva.setCity(ciudad);
        nueva.setPhone("809-555-1234");
        direcciones.post(nueva);
        System.out.println("Creada: " + nueva);

        nueva.setAddress2("Apto 4B");
        direcciones.put(nueva);
        System.out.println("Actualizada: " + direcciones.get(nueva.getAddressId()).getAddress2());

        System.out.println("Eliminada: " + direcciones.delete(nueva.getAddressId()));
        System.out.println("Total: " + direcciones.get().size());
    }
}