package com.sakila.data;

import com.sakila.models.City;
import com.sakila.models.Country;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor de la tabla city. Resuelve country_id a un objeto Country.
 *
 * @author Fabian Figueroa
 * @version 2.0
 */
public final class CityDataContext extends DataContext<City> {

    private final CountryDataContext paises;

    /** Crea el contexto cargando sus propios países. */
    public CityDataContext() {
        this.paises = new CountryDataContext();
        cargar();
    }

    /**
     * Crea el contexto reutilizando un contexto de países ya cargado.
     *
     * @param paises contexto de países a reutilizar
     */
    public CityDataContext(CountryDataContext paises) {
        this.paises = paises;
        cargar();
    }

    @Override
    protected String tabla() {
        return "city";
    }

    @Override
    protected String columnaId() {
        return "city_id";
    }

    @Override
    protected City mapear(ResultSet rs) throws SQLException {
        City ci = new City();
        ci.setCityId(rs.getInt("city_id"));
        ci.setCity(rs.getString("city"));
        ci.setCountry(paises.get(rs.getInt("country_id")));
        return ci;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO city (city, country_id) VALUES (?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, City obj) throws SQLException {
        ps.setString(1, obj.getCity().trim());
        ps.setInt(2, obj.getCountry().getCountryId());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE city SET city = ?, country_id = ? WHERE city_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, City obj) throws SQLException {
        ps.setString(1, obj.getCity().trim());
        ps.setInt(2, obj.getCountry().getCountryId());
        ps.setInt(3, obj.getCityId());
    }

    @Override
    protected void validar(City obj) {
        if (obj == null || obj.getCity() == null || obj.getCity().isBlank()) {
            throw new IllegalArgumentException("El nombre de la ciudad no puede estar vacío.");
        }
        if (obj.getCity().trim().length() > 50) {
            throw new IllegalArgumentException("El nombre de la ciudad no puede pasar de 50 caracteres.");
        }
        if (obj.getCountry() == null || paises.get(obj.getCountry().getCountryId()) == null) {
            throw new IllegalArgumentException("La ciudad debe tener un país válido que exista.");
        }
    }

    @Override
    protected String textoBusqueda(City obj) {
        return obj.getCity();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: la ciudad tiene direcciones asociadas.";
    }

    /** Sobrecarga extra: todas las ciudades de un país. */
    public List<City> get(Country pais) {
        List<City> resultado = new ArrayList<>();
        for (City ci : lista) {
            if (ci.getCountry() != null && ci.getCountry().getCountryId() == pais.getCountryId()) {
                resultado.add(ci);
            }
        }
        return resultado;
    }
}