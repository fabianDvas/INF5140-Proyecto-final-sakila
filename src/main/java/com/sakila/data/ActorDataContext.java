package com.sakila.data;

import com.sakila.models.Actor;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Gestor de la tabla actor.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class ActorDataContext extends DataContext<Actor> {

    public ActorDataContext() {
        cargar();
    }

    @Override
    protected String tabla() {
        return "actor";
    }

    @Override
    protected String columnaId() {
        return "actor_id";
    }

    @Override
    protected Actor mapear(ResultSet rs) throws SQLException {
        return new Actor(rs.getInt("actor_id"), rs.getString("first_name"), rs.getString("last_name"));
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO actor (first_name, last_name) VALUES (?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Actor obj) throws SQLException {
        ps.setString(1, obj.getFirstName().trim());
        ps.setString(2, obj.getLastName().trim());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE actor SET first_name = ?, last_name = ? WHERE actor_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Actor obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(3, obj.getActorId());
    }

    @Override
    protected void validar(Actor obj) {
        if (obj == null || obj.getFirstName() == null || obj.getFirstName().isBlank()
                || obj.getFirstName().trim().length() > 45) {
            throw new IllegalArgumentException("El nombre es obligatorio (máximo 45 caracteres).");
        }
        if (obj.getLastName() == null || obj.getLastName().isBlank()
                || obj.getLastName().trim().length() > 45) {
            throw new IllegalArgumentException("El apellido es obligatorio (máximo 45 caracteres).");
        }
    }

    @Override
    protected String textoBusqueda(Actor obj) {
        return obj.getFirstName() + " " + obj.getLastName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: el actor participa en películas.";
    }
}