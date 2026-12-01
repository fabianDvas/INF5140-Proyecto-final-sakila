package com.sakila.data;

import com.sakila.models.Staff;
import com.sakila.models.Store;
import com.sakila.otros.Validadores;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla staff. El borrado es lógico (active = 0).
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class StaffDataContext extends DataContext<Staff> {

    private final StoreDataContext tiendas;
    private final AddressDataContext direcciones;

    /** Crea el contexto cargando sus propias direcciones y tiendas. */
    public StaffDataContext() {
        this(new AddressDataContext());
    }

    /**
     * Crea el contexto reutilizando un AddressDataContext ya cargado.
     *
     * @param direcciones contexto de direcciones a reutilizar
     */
    public StaffDataContext(AddressDataContext direcciones) {
        this(new StoreDataContext(direcciones), direcciones);
    }

    /**
     * Crea el contexto reutilizando tiendas y direcciones ya cargadas.
     *
     * @param tiendas     contexto de tiendas a reutilizar
     * @param direcciones contexto de direcciones a reutilizar
     */
    public StaffDataContext(StoreDataContext tiendas, AddressDataContext direcciones) {
        this.tiendas = tiendas;
        this.direcciones = direcciones;
        cargar();
    }

    @Override
    protected String tabla() {
        return "staff";
    }

    @Override
    protected String columnaId() {
        return "staff_id";
    }

    @Override
    protected Staff mapear(ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setStaffId(rs.getInt("staff_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setAddress(direcciones.get(rs.getInt("address_id")));
        s.setEmail(rs.getString("email"));
        s.setStore(tiendas.get(rs.getInt("store_id")));
        s.setActive(rs.getBoolean("active"));
        s.setUsername(rs.getString("username"));
        s.setPassword(rs.getString("password"));
        return s;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO staff (first_name, last_name, address_id, email, store_id, active, "
                + "username, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Staff obj) throws SQLException {
        ps.setString(1, obj.getFirstName().trim());
        ps.setString(2, obj.getLastName().trim());
        ps.setInt(3, obj.getAddress().getAddressId());
        ps.setString(4, vacioANull(obj.getEmail()));
        ps.setInt(5, obj.getStore().getStoreId());
        ps.setBoolean(6, obj.isActive());
        ps.setString(7, obj.getUsername().trim());
        ps.setString(8, protegerClave(obj.getPassword()));
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE staff SET first_name = ?, last_name = ?, address_id = ?, email = ?, "
                + "store_id = ?, active = ?, username = ?, password = ? WHERE staff_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Staff obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(9, obj.getStaffId());
    }

    /** Borrado lógico: en vez de borrar la fila, la marca como inactiva. */
    @Override
    protected String sqlDelete() {
        return "UPDATE staff SET active = 0 WHERE staff_id = ?";
    }

    @Override
    protected void validar(Staff obj) {
        if (obj == null || obj.getFirstName() == null || obj.getFirstName().isBlank()
                || obj.getFirstName().trim().length() > 45) {
            throw new IllegalArgumentException("El nombre es obligatorio (máximo 45 caracteres).");
        }
        if (obj.getLastName() == null || obj.getLastName().isBlank()
                || obj.getLastName().trim().length() > 45) {
            throw new IllegalArgumentException("El apellido es obligatorio (máximo 45 caracteres).");
        }
        if (obj.getEmail() != null && !obj.getEmail().isBlank()
                && (obj.getEmail().trim().length() > 50 || !Validadores.coincide(Validadores.EMAIL, obj.getEmail()))) {
            throw new IllegalArgumentException("Correo inválido (ej.: nombre@dominio.com, máximo 50 caracteres).");
        }
        if (!Validadores.coincide(Validadores.USUARIO, obj.getUsername())) {
            throw new IllegalArgumentException("Usuario inválido: 3 a 16 caracteres (letras, números, _ . -).");
        }
        if (obj.getAddress() == null || direcciones.get(obj.getAddress().getAddressId()) == null) {
            throw new IllegalArgumentException("El empleado debe tener una dirección válida que exista.");
        }
        if (obj.getStore() == null || tiendas.get(obj.getStore().getStoreId()) == null) {
            throw new IllegalArgumentException("El empleado debe pertenecer a una tienda que exista.");
        }
    }

    @Override
    protected String textoBusqueda(Staff obj) {
        return obj.getFirstName() + " " + obj.getLastName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar el empleado.";
    }

    /**
     * Convierte la clave en un hash SHA-1 de 40 caracteres (el formato de Sakila).
     * Si ya viene como hash, la deja igual para no volver a convertirla.
     */
    private String protegerClave(String clave) {
        if (clave == null || clave.isBlank()) {
            return null;
        }
        if (Validadores.coincide(Validadores.SHA1, clave)) {
            return clave;
        }
        try {
            byte[] hash = MessageDigest.getInstance("SHA-1").digest(clave.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 no está disponible", e);
        }
    }

    /** Empleados activos. */
    public List<Staff> getActivos() {
        List<Staff> resultado = new ArrayList<>();
        for (Staff s : lista) {
            if (s.isActive()) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: empleados de una tienda. */
    public List<Staff> get(Store tienda) {
        List<Staff> resultado = new ArrayList<>();
        for (Staff s : lista) {
            if (s.getStore() != null && s.getStore().getStoreId() == tienda.getStoreId()) {
                resultado.add(s);
            }
        }
        return resultado;
    }
}