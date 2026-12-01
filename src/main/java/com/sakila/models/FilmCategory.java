package com.sakila.models;

/**
 * Representa una fila de la tabla de enlace film_category (llave compuesta: film_id y category_id).
 * Une una película con una categoría. Agrega Film y Category.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class FilmCategory extends Entity {

    /** Factor para combinar las dos llaves (película, categoría) en un solo entero. */
    public static final int FACTOR = 100000;

    private Film film;           // agregación
    private Category category;   // agregación

    /** Crea un vínculo vacío. */
    public FilmCategory() {
    }

    /**
     * Crea un vínculo entre una película y una categoría.
     *
     * @param film     la película
     * @param category la categoría
     */
    public FilmCategory(Film film, Category category) {
        this.film = film;
        this.category = category;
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
     * Obtiene la categoría del vínculo.
     *
     * @return la categoría
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Asigna la categoría del vínculo.
     *
     * @param category la categoría
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Devuelve el ID combinado: película * FACTOR + categoría (0 si falta alguna).
     *
     * @return el ID combinado
     */
    @Override
    public int getId() {
        if (film == null || category == null) {
            return 0;
        }
        return film.getFilmId() * FACTOR + category.getCategoryId();
    }

    /**
     * No hace nada: el ID se calcula a partir de la película y la categoría, no se asigna.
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
        String f = (film == null) ? "?" : film.toString();
        String c = (category == null) ? "?" : category.toString();
        return f + "  ->  " + c;
    }
}