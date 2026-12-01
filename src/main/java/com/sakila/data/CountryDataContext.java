package com.sakila.data;

import com.sakila.models.Country;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Gestor de la tabla country.
 *
 * @author Fabian Figueroa
 * @version 2.0
 */
public final class CountryDataContext extends DataContext<Country> {

    public CountryDataContext() {
        cargar();
    }

    @Override
    protected String tabla() {
        return "country";
    }

    @Override
    protected String columnaId() {
        return "country_id";
    }

    @Override
    protected Country mapear(ResultSet rs) throws SQLException {
        return new Country(rs.getInt("country_id"), rs.getString("country"));
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO country (country) VALUES (?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Country obj) throws SQLException {
        ps.setString(1, obj.getCountry().trim());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE country SET country = ? WHERE country_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Country obj) throws SQLException {
        ps.setString(1, obj.getCountry().trim());
        ps.setInt(2, obj.getCountryId());
    }

    @Override
    protected void validar(Country obj) {
        if (obj == null || obj.getCountry() == null || obj.getCountry().isBlank()) {
            throw new IllegalArgumentException("El nombre del país no puede estar vacío.");
        }
        if (obj.getCountry().trim().length() > 50) {
            throw new IllegalArgumentException("El nombre del país no puede pasar de 50 caracteres.");
        }
    }

    @Override
    protected String textoBusqueda(Country obj) {
        return obj.getCountry();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: el país tiene ciudades asociadas.";
    }
}