package com.sakila.data;

import com.sakila.models.Language;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Gestor de la tabla language.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class LanguageDataContext extends DataContext<Language> {

    public LanguageDataContext() {
        cargar();
    }

    @Override
    protected String tabla() {
        return "language";
    }

    @Override
    protected String columnaId() {
        return "language_id";
    }

    @Override
    protected Language mapear(ResultSet rs) throws SQLException {
        return new Language(rs.getInt("language_id"), rs.getString("name"));
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO language (name) VALUES (?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Language obj) throws SQLException {
        ps.setString(1, obj.getName().trim());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE language SET name = ? WHERE language_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Language obj) throws SQLException {
        ps.setString(1, obj.getName().trim());
        ps.setInt(2, obj.getLanguageId());
    }

    @Override
    protected void validar(Language obj) {
        if (obj == null || obj.getName() == null || obj.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre del idioma no puede estar vacío.");
        }
        if (obj.getName().trim().length() > 20) {
            throw new IllegalArgumentException("El nombre del idioma no puede pasar de 20 caracteres.");
        }
    }

    @Override
    protected String textoBusqueda(Language obj) {
        return obj.getName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: hay películas que usan este idioma.";
    }
}