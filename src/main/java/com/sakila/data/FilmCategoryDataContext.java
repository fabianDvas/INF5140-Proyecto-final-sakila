package com.sakila.data;

import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmCategory;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla de enlace film_category (llave compuesta).
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class FilmCategoryDataContext extends DataContext<FilmCategory> {

    private final FilmDataContext peliculas;
    private final CategoryDataContext categorias;

    /**
     * Crea el contexto reutilizando películas y categorías ya cargadas.
     *
     * @param peliculas contexto de películas
     * @param categorias contexto de categorías
     */
    public FilmCategoryDataContext(FilmDataContext peliculas, CategoryDataContext categorias) {
        this.peliculas = peliculas;
        this.categorias = categorias;
        cargar();
    }

    @Override
    protected String tabla() {
        return "film_category";
    }

    /** Dos columnas: sirve para ordenar la consulta (ORDER BY film_id, category_id). */
    @Override
    protected String columnaId() {
        return "film_id, category_id";
    }

    @Override
    protected FilmCategory mapear(ResultSet rs) throws SQLException {
        return new FilmCategory(peliculas.get(rs.getInt("film_id")), categorias.get(rs.getInt("category_id")));
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO film_category (film_id, category_id) VALUES (?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, FilmCategory obj) throws SQLException {
        ps.setInt(1, obj.getFilm().getFilmId());
        ps.setInt(2, obj.getCategory().getCategoryId());
    }

    /**
     * El vínculo solo tiene sus dos llaves, así que no hay campos que editar: este UPDATE deja
     * el registro igual. Para cambiar un vínculo se elimina y se crea otro.
     */
    @Override
    protected String sqlUpdate() {
        return "UPDATE film_category SET film_id = ?, category_id = ? WHERE film_id = ? AND category_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, FilmCategory obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(3, obj.getFilm().getFilmId());
        ps.setInt(4, obj.getCategory().getCategoryId());
    }

    @Override
    protected String sqlDelete() {
        return "DELETE FROM film_category WHERE film_id = ? AND category_id = ?";
    }

    /** Separa el ID combinado en las dos llaves. */
    @Override
    protected void llenarDelete(PreparedStatement ps, int id) throws SQLException {
        ps.setInt(1, id / FilmCategory.FACTOR);
        ps.setInt(2, id % FilmCategory.FACTOR);
    }

    @Override
    protected void validar(FilmCategory obj) {
        if (obj == null || obj.getFilm() == null || peliculas.get(obj.getFilm().getFilmId()) == null) {
            throw new IllegalArgumentException("El vínculo debe tener una película válida que exista.");
        }
        if (obj.getCategory() == null || categorias.get(obj.getCategory().getCategoryId()) == null) {
            throw new IllegalArgumentException("El vínculo debe tener una categoría válida que exista.");
        }
    }

    @Override
    protected String textoBusqueda(FilmCategory obj) {
        String pelicula = (obj.getFilm() == null) ? "" : obj.getFilm().getTitle();
        String categoria = (obj.getCategory() == null) ? "" : obj.getCategory().getName();
        return pelicula + " " + categoria;
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar el vínculo.";
    }

    /** Sobrecarga extra: las categorías de una película. */
    public List<FilmCategory> get(Film pelicula) {
        List<FilmCategory> resultado = new ArrayList<>();
        for (FilmCategory v : lista) {
            if (v.getFilm() != null && v.getFilm().getFilmId() == pelicula.getFilmId()) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: las películas de una categoría. */
    public List<FilmCategory> get(Category categoria) {
        List<FilmCategory> resultado = new ArrayList<>();
        for (FilmCategory v : lista) {
            if (v.getCategory() != null && v.getCategory().getCategoryId() == categoria.getCategoryId()) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    /**
     * Elimina el vínculo entre una película y una categoría.
     *
     * @param film     la película
     * @param category la categoría
     * @return {@code true} si el vínculo existía
     */
    public boolean delete(Film film, Category category) {
        return delete(new FilmCategory(film, category).getId());
    }
}