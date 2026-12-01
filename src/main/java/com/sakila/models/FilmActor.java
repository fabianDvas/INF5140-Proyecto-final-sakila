package com.sakila.models;

/**
 * Representa una fila de la tabla de enlace film_actor (llave compuesta: actor_id y film_id).
 * Une un actor con una película. Agrega Actor y Film.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class FilmActor extends Entity {

    /** Factor para combinar las dos llaves (actor, película) en un solo entero. */
    public static final int FACTOR = 100000;

    private Actor actor;   // agregación
    private Film film;     // agregación

    /** Crea un vínculo vacío. */
    public FilmActor() {
    }

    /**
     * Crea un vínculo entre un actor y una película.
     *
     * @param actor el actor
     * @param film  la película
     */
    public FilmActor(Actor actor, Film film) {
        this.actor = actor;
        this.film = film;
    }

    /**
     * Obtiene el actor del vínculo.
     *
     * @return el actor
     */
    public Actor getActor() {
        return actor;
    }

    /**
     * Asigna el actor del vínculo.
     *
     * @param actor el actor
     */
    public void setActor(Actor actor) {
        this.actor = actor;
    }

    /**
     * Obtiene la película del vínculo.
     *
     * @return la película
     */
    public Film getFilm() {
        return film;
    }

    /**
     * Asigna la película del vínculo.
     *
     * @param film la película
     */
    public void setFilm(Film film) {
        this.film = film;
    }

    /**
     * Devuelve el ID combinado: actor * FACTOR + película (0 si falta alguno).
     *
     * @return el ID combinado
     */
    @Override
    public int getId() {
        if (actor == null || film == null) {
            return 0;
        }
        return actor.getActorId() * FACTOR + film.getFilmId();
    }

    /**
     * No hace nada: el ID se calcula a partir del actor y la película, no se asigna.
     *
     * @param id ignorado
     */
    @Override
    public void setId(int id) {
        // El ID de un vínculo se deriva de sus dos llaves.
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        String a = (actor == null) ? "?" : actor.toString();
        String f = (film == null) ? "?" : film.toString();
        return a + "  ->  " + f;
    }
}