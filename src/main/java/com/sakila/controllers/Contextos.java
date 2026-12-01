package com.sakila.controllers;

import com.sakila.data.ActorDataContext;
import com.sakila.data.AddressDataContext;
import com.sakila.data.CategoryDataContext;
import com.sakila.data.CityDataContext;
import com.sakila.data.CountryDataContext;
import com.sakila.data.CustomerDataContext;
import com.sakila.data.FilmActorDataContext;
import com.sakila.data.FilmCategoryDataContext;
import com.sakila.data.FilmDataContext;
import com.sakila.data.InventoryDataContext;
import com.sakila.data.LanguageDataContext;
import com.sakila.data.PaymentDataContext;
import com.sakila.data.RentalDataContext;
import com.sakila.data.StaffDataContext;
import com.sakila.data.StoreDataContext;

/**
 * Agrupa los 15 contextos de datos, cargados una sola vez y compartidos entre todos los
 * controladores, para que los cambios hechos en uno los vean los demás.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class Contextos {

    /** Países. */
    public final CountryDataContext paises;
    /** Ciudades. */
    public final CityDataContext ciudades;
    /** Direcciones. */
    public final AddressDataContext direcciones;
    /** Idiomas. */
    public final LanguageDataContext idiomas;
    /** Categorías. */
    public final CategoryDataContext categorias;
    /** Actores. */
    public final ActorDataContext actores;
    /** Películas. */
    public final FilmDataContext peliculas;
    /** Vínculos película-actor. */
    public final FilmActorDataContext reparto;
    /** Vínculos película-categoría. */
    public final FilmCategoryDataContext clasificacion;
    /** Tiendas. */
    public final StoreDataContext tiendas;
    /** Empleados. */
    public final StaffDataContext empleados;
    /** Clientes. */
    public final CustomerDataContext clientes;
    /** Copias del inventario. */
    public final InventoryDataContext inventario;
    /** Rentas. */
    public final RentalDataContext rentas;
    /** Pagos. */
    public final PaymentDataContext pagos;

    /** Crea y carga todos los contextos en el orden que exigen sus dependencias. */
    public Contextos() {
        paises = new CountryDataContext();
        ciudades = new CityDataContext(paises);
        direcciones = new AddressDataContext(ciudades);
        idiomas = new LanguageDataContext();
        categorias = new CategoryDataContext();
        actores = new ActorDataContext();
        peliculas = new FilmDataContext(idiomas);
        reparto = new FilmActorDataContext(actores, peliculas);
        clasificacion = new FilmCategoryDataContext(peliculas, categorias);
        tiendas = new StoreDataContext(direcciones);
        empleados = new StaffDataContext(tiendas, direcciones);
        clientes = new CustomerDataContext(tiendas, direcciones);
        inventario = new InventoryDataContext(peliculas, tiendas);
        rentas = new RentalDataContext(inventario, clientes, empleados);
        pagos = new PaymentDataContext(clientes, empleados, rentas);
    }
}