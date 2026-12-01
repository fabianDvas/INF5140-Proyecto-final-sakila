package com.sakila.data;

import com.sakila.models.City;
import com.sakila.models.Store;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla store. Resuelve address_id a un objeto Address.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class StoreDataContext extends DataContext<Store> {

    private final AddressDataContext direcciones;

    /** Crea el contexto cargando sus propias direcciones. */
    public StoreDataContext() {
        this(new AddressDataContext());
    }

    /**
     * Crea el contexto reutilizando un AddressDataContext que ya está cargado.
     *
     * @param direcciones contexto de direcciones a reutilizar
     */
    public StoreDataContext(AddressDataContext direcciones) {
        this.direcciones = direcciones;
        cargar();
    }

    @Override
    protected String tabla() {
        return "store";
    }

    @Override
    protected String columnaId() {
        return "store_id";
    }

    @Override
    protected Store mapear(ResultSet rs) throws SQLException {
        Store t = new Store();
        t.setStoreId(rs.getInt("store_id"));
        t.setManagerStaffId(rs.getInt("manager_staff_id"));
        t.setAddress(direcciones.get(rs.getInt("address_id")));
        return t;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO store (manager_staff_id, address_id) VALUES (?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Store obj) throws SQLException {
        ps.setInt(1, obj.getManagerStaffId());
        ps.setInt(2, obj.getAddress().getAddressId());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE store SET manager_staff_id = ?, address_id = ? WHERE store_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Store obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(3, obj.getStoreId());
    }

    @Override
    protected void validar(Store obj) {
        if (obj == null || obj.getManagerStaffId() <= 0) {
            throw new IllegalArgumentException("La tienda debe tener un gerente (ID de empleado válido).");
        }
        if (obj.getAddress() == null || direcciones.get(obj.getAddress().getAddressId()) == null) {
            throw new IllegalArgumentException("La tienda debe tener una dirección válida que exista.");
        }
    }

    @Override
    protected String textoBusqueda(Store obj) {
        return (obj.getAddress() == null) ? "" : obj.getAddress().getAddress();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: la tienda tiene empleados, clientes o inventario.";
    }

    /** Sobrecarga extra: tiendas ubicadas en una ciudad. */
    public List<Store> get(City ciudad) {
        List<Store> resultado = new ArrayList<>();
        for (Store t : lista) {
            if (t.getAddress() != null && t.getAddress().getCity() != null
                    && t.getAddress().getCity().getCityId() == ciudad.getCityId()) {
                resultado.add(t);
            }
        }
        return resultado;
    }
}