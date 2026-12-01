package com.sakila.data;

import com.sakila.models.Address;
import com.sakila.models.City;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor de la tabla address. Resuelve city_id a un objeto City.
 *
 * @author Fabian Figueroa
 * @version 2.0
 */
public final class AddressDataContext extends DataContext<Address> {

    private final CityDataContext ciudades;

    /** Crea el contexto cargando sus propias ciudades. */
    public AddressDataContext() {
        this.ciudades = new CityDataContext();
        cargar();
    }

    /**
     * Crea el contexto reutilizando un contexto de ciudades ya cargado.
     *
     * @param ciudades contexto de ciudades a reutilizar
     */
    public AddressDataContext(CityDataContext ciudades) {
        this.ciudades = ciudades;
        cargar();
    }

    @Override
    protected String tabla() {
        return "address";
    }

    @Override
    protected String columnaId() {
        return "address_id";
    }

    @Override
    protected Address mapear(ResultSet rs) throws SQLException {
        Address a = new Address();
        a.setAddressId(rs.getInt("address_id"));
        a.setAddress(rs.getString("address"));
        a.setAddress2(rs.getString("address2"));
        a.setDistrict(rs.getString("district"));
        a.setCity(ciudades.get(rs.getInt("city_id")));
        a.setPostalCode(rs.getString("postal_code"));
        a.setPhone(rs.getString("phone"));
        return a;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO address (address, address2, district, city_id, postal_code, phone, location) "
                + "VALUES (?, ?, ?, ?, ?, ?, ST_GeomFromText('POINT(0 0)'))";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Address obj) throws SQLException {
        ps.setString(1, obj.getAddress().trim());
        ps.setString(2, vacioANull(obj.getAddress2()));
        ps.setString(3, obj.getDistrict().trim());
        ps.setInt(4, obj.getCity().getCityId());
        ps.setString(5, vacioANull(obj.getPostalCode()));
        ps.setString(6, obj.getPhone().trim());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE address SET address = ?, address2 = ?, district = ?, city_id = ?, "
                + "postal_code = ?, phone = ? WHERE address_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Address obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(7, obj.getAddressId());
    }

    @Override
    protected void validar(Address obj) {
        if (obj == null || obj.getAddress() == null || obj.getAddress().isBlank()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        if (obj.getAddress().trim().length() > 50) {
            throw new IllegalArgumentException("La dirección no puede pasar de 50 caracteres.");
        }
        if (obj.getAddress2() != null && obj.getAddress2().trim().length() > 50) {
            throw new IllegalArgumentException("La dirección 2 no puede pasar de 50 caracteres.");
        }
        if (obj.getDistrict() == null || obj.getDistrict().isBlank()
                || obj.getDistrict().trim().length() > 20) {
            throw new IllegalArgumentException("El distrito es obligatorio (máximo 20 caracteres).");
        }
        if (obj.getPostalCode() != null && obj.getPostalCode().trim().length() > 10) {
            throw new IllegalArgumentException("El código postal no puede pasar de 10 caracteres.");
        }
        if (obj.getPhone() == null || obj.getPhone().isBlank() || obj.getPhone().trim().length() > 20) {
            throw new IllegalArgumentException("El teléfono es obligatorio (máximo 20 caracteres).");
        }
        if (obj.getCity() == null || ciudades.get(obj.getCity().getCityId()) == null) {
            throw new IllegalArgumentException("La dirección debe tener una ciudad válida que exista.");
        }
    }

    @Override
    protected String textoBusqueda(Address obj) {
        return obj.getAddress();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: la dirección la usa un cliente, empleado o tienda.";
    }

    /** Sobrecarga extra: todas las direcciones de una ciudad. */
    public List<Address> get(City ciudad) {
        List<Address> resultado = new ArrayList<>();
        for (Address a : lista) {
            if (a.getCity() != null && a.getCity().getCityId() == ciudad.getCityId()) {
                resultado.add(a);
            }
        }
        return resultado;
    }
}