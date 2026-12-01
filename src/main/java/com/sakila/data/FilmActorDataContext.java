package com.sakila.data;

import com.sakila.models.Actor;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla de enlace film_actor (llave compuesta).
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class FilmActorDataContext extends DataContext<FilmActor> {

    private final ActorDataContext actores;
    private final FilmDataContext peliculas;

    /**
     * Crea el contexto reutilizando actores y películas ya cargados.
     *
     * @param actores   contexto de actores
     * @param peliculas contexto de películas
     */
    public FilmActorDataContext(ActorDataContext actores, FilmDataContext peliculas) {
        this.actores = actores;
        this.peliculas = peliculas;
        cargar();
    }

    @Override
    protected String tabla() {
        return "film_actor";
    }

    /** Dos columnas: sirve para ordenar la consulta (ORDER BY actor_id, film_id). */
    @Override
    protected String columnaId() {
        return "actor_id, film_id";
    }

    @Override
    protected FilmActor mapear(ResultSet rs) throws SQLException {
        return new FilmActor(actores.get(rs.getInt("actor_id")), peliculas.get(rs.getInt("film_id")));
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO film_actor (actor_id, film_id) VALUES (?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, FilmActor obj) throws SQLException {
        ps.setInt(1, obj.getActor().getActorId());
        ps.setInt(2, obj.getFilm().getFilmId());
    }

    /**
     * El vínculo solo tiene sus dos llaves, así que no hay campos que editar: este UPDATE deja
     * el registro igual. Para cambiar un vínculo se elimina y se crea otro.
     */
    @Override
    protected String sqlUpdate() {
        return "UPDATE film_actor SET actor_id = ?, film_id = ? WHERE actor_id = ? AND film_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, FilmActor obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(3, obj.getActor().getActorId());
        ps.setInt(4, obj.getFilm().getFilmId());
    }

    @Override
    protected String sqlDelete() {
        return "DELETE FROM film_actor WHERE actor_id = ? AND film_id = ?";
    }

    /** Separa el ID combinado en las dos llaves. */
    @Override
    protected void llenarDelete(PreparedStatement ps, int id) throws SQLException {
        ps.setInt(1, id / FilmActor.FACTOR);
        ps.setInt(2, id % FilmActor.FACTOR);
    }

    @Override
    protected void validar(FilmActor obj) {
        if (obj == null || obj.getActor() == null || actores.get(obj.getActor().getActorId()) == null) {
            throw new IllegalArgumentException("El vínculo debe tener un actor válido que exista.");
        }
        if (obj.getFilm() == null || peliculas.get(obj.getFilm().getFilmId()) == null) {
            throw new IllegalArgumentException("El vínculo debe tener una película válida que exista.");
        }
    }

    @Override
    protected String textoBusqueda(FilmActor obj) {
        String actor = (obj.getActor() == null) ? "" : obj.getActor().getFirstName() + " " + obj.getActor().getLastName();
        String pelicula = (obj.getFilm() == null) ? "" : obj.getFilm().getTitle();
        return actor + " " + pelicula;
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar el vínculo.";
    }

    /** Sobrecarga extra: el reparto de una película. */
    public List<FilmActor> get(Film pelicula) {
        List<FilmActor> resultado = new ArrayList<>();
        for (FilmActor v : lista) {
            if (v.getFilm() != null && v.getFilm().getFilmId() == pelicula.getFilmId()) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: las películas en que participa un actor. */
    public List<FilmActor> get(Actor actor) {
        List<FilmActor> resultado = new ArrayList<>();
        for (FilmActor v : lista) {
            if (v.getActor() != null && v.getActor().getActorId() == actor.getActorId()) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    /**
     * Elimina el vínculo entre un actor y una película.
     *
     * @param actor el actor
     * @param film  la película
     * @return {@code true} si el vínculo existía
     */
    public boolean delete(Actor actor, Film film) {
        return delete(new FilmActor(actor, film).getId());
    }
}