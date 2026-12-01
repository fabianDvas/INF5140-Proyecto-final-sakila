package com.sakila.data;

import com.sakila.models.Customer;
import com.sakila.models.Rental;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla rental. Resuelve inventory_id, customer_id y staff_id a objetos.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class RentalDataContext extends DataContext<Rental> {

    private final InventoryDataContext inventario;
    private final CustomerDataContext clientes;
    private final StaffDataContext empleados;

    /** Crea el contexto cargando todo lo que necesita. */
    public RentalDataContext() {
        this(new AddressDataContext());
    }

    /**
     * Crea el contexto reutilizando un AddressDataContext ya cargado.
     *
     * @param direcciones contexto de direcciones a reutilizar
     */
    public RentalDataContext(AddressDataContext direcciones) {
        this(new StoreDataContext(direcciones), direcciones);
    }

    /**
     * Crea el contexto reutilizando tiendas y direcciones ya cargadas.
     *
     * @param tiendas     contexto de tiendas a reutilizar
     * @param direcciones contexto de direcciones a reutilizar
     */
    public RentalDataContext(StoreDataContext tiendas, AddressDataContext direcciones) {
        this(new InventoryDataContext(new FilmDataContext(), tiendas),
                new CustomerDataContext(tiendas, direcciones),
                new StaffDataContext(tiendas, direcciones));
    }

    /**
     * Crea el contexto reutilizando inventario, clientes y empleados ya cargados.
     *
     * @param inventario contexto de inventario a reutilizar
     * @param clientes   contexto de clientes a reutilizar
     * @param empleados  contexto de empleados a reutilizar
     */
    public RentalDataContext(InventoryDataContext inventario, CustomerDataContext clientes,
                             StaffDataContext empleados) {
        this.inventario = inventario;
        this.clientes = clientes;
        this.empleados = empleados;
        cargar();
    }

    @Override
    protected String tabla() {
        return "rental";
    }

    @Override
    protected String columnaId() {
        return "rental_id";
    }

    @Override
    protected Rental mapear(ResultSet rs) throws SQLException {
        Rental r = new Rental();
        r.setRentalId(rs.getInt("rental_id"));
        r.setRentalDate(rs.getTimestamp("rental_date").toLocalDateTime());
        r.setInventory(inventario.get(rs.getInt("inventory_id")));
        r.setCustomer(clientes.get(rs.getInt("customer_id")));
        Timestamp devolucion = rs.getTimestamp("return_date");
        r.setReturnDate(devolucion == null ? null : devolucion.toLocalDateTime());
        r.setStaff(empleados.get(rs.getInt("staff_id")));
        return r;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO rental (rental_date, inventory_id, customer_id, return_date, staff_id) "
                + "VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Rental obj) throws SQLException {
        LocalDateTime fecha = (obj.getRentalDate() == null) ? LocalDateTime.now() : obj.getRentalDate();
        ps.setTimestamp(1, Timestamp.valueOf(fecha));
        ps.setInt(2, obj.getInventory().getInventoryId());
        ps.setInt(3, obj.getCustomer().getCustomerId());
        ps.setTimestamp(4, obj.getReturnDate() == null ? null : Timestamp.valueOf(obj.getReturnDate()));
        ps.setInt(5, obj.getStaff().getStaffId());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE rental SET rental_date = ?, inventory_id = ?, customer_id = ?, return_date = ?, "
                + "staff_id = ? WHERE rental_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Rental obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(6, obj.getRentalId());
    }

    @Override
    protected void validar(Rental obj) {
        if (obj == null || obj.getInventory() == null || inventario.get(obj.getInventory().getInventoryId()) == null) {
            throw new IllegalArgumentException("La renta debe tener una copia válida del inventario.");
        }
        if (obj.getCustomer() == null || clientes.get(obj.getCustomer().getCustomerId()) == null) {
            throw new IllegalArgumentException("La renta debe tener un cliente válido que exista.");
        }
        if (obj.getStaff() == null || empleados.get(obj.getStaff().getStaffId()) == null) {
            throw new IllegalArgumentException("La renta debe tener un empleado válido que exista.");
        }
        if (obj.getRentalDate() != null && obj.getReturnDate() != null
                && obj.getReturnDate().isBefore(obj.getRentalDate())) {
            throw new IllegalArgumentException("La devolución no puede ser anterior a la renta.");
        }
    }

    @Override
    protected String textoBusqueda(Rental obj) {
        return (obj.getCustomer() == null) ? "" : obj.getCustomer().getFirstName() + " " + obj.getCustomer().getLastName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar la renta.";
    }

    /** Sobrecarga extra: rentas de un cliente. */
    public List<Rental> get(Customer cliente) {
        List<Rental> resultado = new ArrayList<>();
        for (Rental r : lista) {
            if (r.getCustomer() != null && r.getCustomer().getCustomerId() == cliente.getCustomerId()) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    /** Rentas que todavía no se han devuelto. */
    public List<Rental> getPendientes() {
        List<Rental> resultado = new ArrayList<>();
        for (Rental r : lista) {
            if (r.getReturnDate() == null) {
                resultado.add(r);
            }
        }
        return resultado;
    }
}