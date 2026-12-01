package com.sakila.Pruebas;

import com.sakila.data.ActorDataContext;
import com.sakila.data.CategoryDataContext;
import com.sakila.data.FilmActorDataContext;
import com.sakila.data.FilmCategoryDataContext;
import com.sakila.data.FilmDataContext;
import com.sakila.models.FilmActor;
import com.sakila.models.FilmCategory;

public class PruebaEnlaces {
    public static void main(String[] args) {
        ActorDataContext actores = new ActorDataContext();
        FilmDataContext peliculas = new FilmDataContext();
        CategoryDataContext categorias = new CategoryDataContext();
        FilmActorDataContext reparto = new FilmActorDataContext(actores, peliculas);
        FilmCategoryDataContext clasificacion = new FilmCategoryDataContext(peliculas, categorias);

        System.out.println("=== FILM_ACTOR ===");
        System.out.println("Total vínculos: " + reparto.get().size());
        System.out.println("Primer vínculo: " + reparto.get().get(0));
        System.out.println("Reparto de la película 1: " + reparto.get(peliculas.get(1)).size() + " actores");
        System.out.println("Películas del actor 1: " + reparto.get(actores.get(1)).size());

        FilmActor v = new FilmActor(actores.get(1), peliculas.get(2));
        reparto.post(v);
        System.out.println("Creado: " + reparto.get(v.getId()));
        try {
            reparto.post(new FilmActor(actores.get(1), peliculas.get(2)));
        } catch (RuntimeException e) {
            System.out.println("Duplicado esperado: " + e.getMessage());
        }
        System.out.println("put (sin cambios): " + reparto.put(v));
        System.out.println("Eliminado: " + reparto.delete(actores.get(1), peliculas.get(2)));
        System.out.println("Total final: " + reparto.get().size());

        System.out.println("\n=== FILM_CATEGORY ===");
        System.out.println("Total vínculos: " + clasificacion.get().size());
        System.out.println("Categoría de la película 1: " + clasificacion.get(peliculas.get(1)));
        System.out.println("Películas de la categoría 1: " + clasificacion.get(categorias.get(1)).size());

        FilmCategory c = new FilmCategory(peliculas.get(1), categorias.get(1));
        clasificacion.post(c);
        System.out.println("Creado: " + clasificacion.get(c.getId()));
        System.out.println("Eliminado: " + clasificacion.delete(peliculas.get(1), categorias.get(1)));
        System.out.println("Total final: " + clasificacion.get().size());

        try {
            reparto.post(new FilmActor(null, peliculas.get(1)));
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidación esperada: " + e.getMessage());
        }
    }
}