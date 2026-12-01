package com.sakila.data;

import com.sakila.models.Customer;
import com.sakila.models.Store;
import com.sakila.otros.Validadores;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla customer. El borrado es lógico (active = 0).
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class CustomerDataContext extends DataContext<Customer> {

    private final StoreDataContext tiendas;
    private final AddressDataContext direcciones;

    /** Crea el contexto cargando sus propias direcciones y tiendas. */
    public CustomerDataContext() {
        this(new AddressDataContext());
    }

    /**
     * Crea el contexto reutilizando un AddressDataContext ya cargado.
     *
     * @param direcciones contexto de direcciones a reutilizar
     */
    public CustomerDataContext(AddressDataContext direcciones) {
        this(new StoreDataContext(direcciones), direcciones);
    }

    /**
     * Crea el contexto reutilizando tiendas y direcciones ya cargadas.
     *
     * @param tiendas     contexto de tiendas a reutilizar
     * @param direcciones contexto de direcciones a reutilizar
     */
    public CustomerDataContext(StoreDataContext tiendas, AddressDataContext direcciones) {
        this.tiendas = tiendas;
        this.direcciones = direcciones;
        cargar();
    }

    @Override
    protected String tabla() {
        return "customer";
    }

    @Override
    protected String columnaId() {
        return "customer_id";
    }

    @Override
    protected Customer mapear(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setStore(tiendas.get(rs.getInt("store_id")));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setAddress(direcciones.get(rs.getInt("address_id")));
        c.setActive(rs.getBoolean("active"));
        c.setCreateDate(rs.getTimestamp("create_date").toLocalDateTime());
        return c;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO customer (store_id, first_name, last_name, email, address_id, active, "
                + "create_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Customer obj) throws SQLException {
        ps.setInt(1, obj.getStore().getStoreId());
        ps.setString(2, obj.getFirstName().trim());
        ps.setString(3, obj.getLastName().trim());
        ps.setString(4, vacioANull(obj.getEmail()));
        ps.setInt(5, obj.getAddress().getAddressId());
        ps.setBoolean(6, obj.isActive());
        LocalDateTime fecha = (obj.getCreateDate() == null) ? LocalDateTime.now() : obj.getCreateDate();
        ps.setTimestamp(7, Timestamp.valueOf(fecha));
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE customer SET store_id = ?, first_name = ?, last_name = ?, email = ?, "
                + "address_id = ?, active = ?, create_date = ? WHERE customer_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Customer obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(8, obj.getCustomerId());
    }

    /** Borrado lógico: en vez de borrar la fila, la marca como inactiva. */
    @Override
    protected String sqlDelete() {
        return "UPDATE customer SET active = 0 WHERE customer_id = ?";
    }

    @Override
    protected void validar(Customer obj) {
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
        if (obj.getAddress() == null || direcciones.get(obj.getAddress().getAddressId()) == null) {
            throw new IllegalArgumentException("El cliente debe tener una dirección válida que exista.");
        }
        if (obj.getStore() == null || tiendas.get(obj.getStore().getStoreId()) == null) {
            throw new IllegalArgumentException("El cliente debe pertenecer a una tienda que exista.");
        }
    }

    @Override
    protected String textoBusqueda(Customer obj) {
        return obj.getFirstName() + " " + obj.getLastName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar el cliente.";
    }

    /** Clientes activos. */
    public List<Customer> getActivos() {
        List<Customer> resultado = new ArrayList<>();
        for (Customer c : lista) {
            if (c.isActive()) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: clientes de una tienda. */
    public List<Customer> get(Store tienda) {
        List<Customer> resultado = new ArrayList<>();
        for (Customer c : lista) {
            if (c.getStore() != null && c.getStore().getStoreId() == tienda.getStoreId()) {
                resultado.add(c);
            }
        }
        return resultado;
    }
}