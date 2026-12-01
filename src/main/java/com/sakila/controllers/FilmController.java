package com.sakila.controllers;

import com.sakila.data.FilmActorDataContext;
import com.sakila.data.FilmCategoryDataContext;
import com.sakila.data.InventoryDataContext;
import com.sakila.models.Actor;
import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import com.sakila.models.FilmCategory;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de películas: su reparto y sus categorías.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class FilmController extends CrudController<Film> {

    private final FilmActorDataContext reparto;
    private final FilmCategoryDataContext clasificacion;
    private final InventoryDataContext inventario;

    /**
     * Crea el controlador de películas.
     *
     * @param ctx contextos de datos compartidos
     */
    public FilmController(Contextos ctx) {
        super("Películas", ctx.peliculas);
        this.reparto = ctx.reparto;
        this.clasificacion = ctx.clasificacion;
        this.inventario = ctx.inventario;
    }

    /**
     * Actores que participan en una película.
     *
     * @param pelicula la película
     * @return el reparto
     */
    public List<Actor> actoresDe(Film pelicula) {
        List<Actor> resultado = new ArrayList<>();
        for (FilmActor v : reparto.get(pelicula)) {
            resultado.add(v.getActor());
        }
        return resultado;
    }

    /**
     * Categorías de una película.
     *
     * @param pelicula la película
     * @return sus categorías
     */
    public List<Category> categoriasDe(Film pelicula) {
        List<Category> resultado = new ArrayList<>();
        for (FilmCategory v : clasificacion.get(pelicula)) {
            resultado.add(v.getCategory());
        }
        return resultado;
    }

    /**
     * Películas en las que participa un actor.
     *
     * @param actor el actor
     * @return sus películas
     */
    public List<Film> peliculasDe(Actor actor) {
        List<Film> resultado = new ArrayList<>();
        for (FilmActor v : reparto.get(actor)) {
            resultado.add(v.getFilm());
        }
        return resultado;
    }

    /**
     * Películas de una categoría.
     *
     * @param categoria la categoría
     * @return sus películas
     */
    public List<Film> peliculasDe(Category categoria) {
        List<Film> resultado = new ArrayList<>();
        for (FilmCategory v : clasificacion.get(categoria)) {
            resultado.add(v.getFilm());
        }
        return resultado;
    }

    /**
     * Agrega un actor al reparto de una película.
     *
     * @param pelicula la película
     * @param actor    el actor
     */
    public void agregarActor(Film pelicula, Actor actor) {
        reparto.post(new FilmActor(actor, pelicula));
    }

    /**
     * Quita un actor del reparto de una película.
     *
     * @param pelicula la película
     * @param actor    el actor
     * @return {@code true} si el vínculo existía
     */
    public boolean quitarActor(Film pelicula, Actor actor) {
        return reparto.delete(actor, pelicula);
    }

    /**
     * Asigna una categoría a una película.
     *
     * @param pelicula  la película
     * @param categoria la categoría
     */
    public void agregarCategoria(Film pelicula, Category categoria) {
        clasificacion.post(new FilmCategory(pelicula, categoria));
    }

    /**
     * Quita una categoría de una película.
     *
     * @param pelicula  la película
     * @param categoria la categoría
     * @return {@code true} si el vínculo existía
     */
    public boolean quitarCategoria(Film pelicula, Category categoria) {
        return clasificacion.delete(pelicula, categoria);
    }

    /**
     * Crea una película junto con su reparto y sus categorías. Si algo falla a mitad de camino,
     * deshace lo que ya había creado y vuelve a lanzar el error.
     *
     * @param pelicula   película a crear
     * @param actores    actores del reparto (puede estar vacío)
     * @param categorias categorías (puede estar vacío)
     * @return la película creada
     */
    public Film crearConVinculos(Film pelicula, List<Actor> actores, List<Category> categorias) {
        Film creada = crear(pelicula);
        try {
            for (Actor a : actores) {
                agregarActor(creada, a);
            }
            for (Category c : categorias) {
                agregarCategoria(creada, c);
            }
        } catch (RuntimeException e) {
            quitarTodo(creada);
            throw e;
        }
        return creada;
    }

    /**
     * Elimina una película y sus vínculos de reparto y categoría. No lo permite si la película
     * tiene copias en el inventario (primero hay que eliminarlas).
     *
     * @param pelicula la película
     * @return {@code true} si se eliminó
     */
    public boolean eliminarConVinculos(Film pelicula) {
        int copias = inventario.get(pelicula).size();
        if (copias > 0) {
            throw new IllegalStateException("No se puede eliminar: la película tiene " + copias
                    + " copia(s) en inventario.");
        }
        return quitarTodo(pelicula);
    }

    /** Borra los vínculos de la película y luego la película. */
    private boolean quitarTodo(Film pelicula) {
        for (FilmActor v : reparto.get(pelicula)) {
            reparto.delete(v.getId());
        }
        for (FilmCategory v : clasificacion.get(pelicula)) {
            clasificacion.delete(v.getId());
        }
        return getDatos().delete(pelicula.getFilmId());
    }
}