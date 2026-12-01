package com.sakila.Pruebas;

import com.sakila.data.ActorDataContext;
import com.sakila.data.FilmDataContext;
import com.sakila.data.LanguageDataContext;
import com.sakila.models.Actor;
import com.sakila.models.Film;

public class PruebaActorFilm {
    public static void main(String[] args) {
        // ---- Actor ----
        ActorDataContext actores = new ActorDataContext();
        System.out.println("Actores: " + actores.get().size());
        System.out.println("Actor #1: " + actores.get(1));
        System.out.println("Buscar 'pen': " + actores.get("pen").size());

        Actor a = new Actor();
        a.setFirstName("JUAN");
        a.setLastName("PRUEBA");
        actores.post(a);
        a.setLastName("PRUEBA2");
        actores.put(a);
        System.out.println("Actualizado: " + actores.get(a.getId()));
        System.out.println("Eliminado: " + actores.delete(a.getId()));
        try {
            actores.delete(1);
        } catch (RuntimeException e) {
            System.out.println("Esperado: " + e.getMessage());
        }

        // ---- Film ----
        LanguageDataContext idiomas = new LanguageDataContext();
        FilmDataContext peliculas = new FilmDataContext();
        System.out.println("\nPelículas: " + peliculas.get().size());
        System.out.println("Película #1: " + peliculas.get(1));
        System.out.println("Buscar 'academy': " + peliculas.get("academy"));
        System.out.println("Rating NC-17: " + peliculas.getPorRating("NC-17").size());
        System.out.println("Entre 180 y 185 min: " + peliculas.get(180, 185).size());

        Film f = new Film();
        f.setTitle("PELICULA DE PRUEBA");
        f.setLanguage(idiomas.get(1));
        f.setReleaseYear(2026);
        f.setLength(95);
        f.setSpecialFeatures("Trailers,Deleted Scenes");
        peliculas.post(f);
        System.out.println("Creada: " + f);

        f.setRating("PG-13");
        peliculas.put(f);
        System.out.println("Actualizada: " + peliculas.get(f.getId()));
        System.out.println("Eliminada: " + peliculas.delete(f.getId()));
        try {
            peliculas.delete(1);
        } catch (RuntimeException e) {
            System.out.println("Esperado: " + e.getMessage());
        }
        try {
            f.setRating("X");
            peliculas.post(f);
        } catch (IllegalArgumentException e) {
            System.out.println("Validación: " + e.getMessage());
        }
    }
}