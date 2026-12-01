package com.sakila.data;

import com.sakila.models.Customer;
import com.sakila.models.Payment;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla payment. Resuelve customer_id, staff_id y rental_id a objetos.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class PaymentDataContext extends DataContext<Payment> {

    private final CustomerDataContext clientes;
    private final StaffDataContext empleados;
    private final RentalDataContext rentas;

    /** Crea el contexto cargando todo lo que necesita. */
    public PaymentDataContext() {
        this(new AddressDataContext());
    }

    /**
     * Crea el contexto reutilizando un AddressDataContext ya cargado.
     *
     * @param direcciones contexto de direcciones a reutilizar
     */
    public PaymentDataContext(AddressDataContext direcciones) {
        this(new StoreDataContext(direcciones), direcciones);
    }

    /**
     * Crea el contexto reutilizando tiendas y direcciones ya cargadas.
     *
     * @param tiendas     contexto de tiendas a reutilizar
     * @param direcciones contexto de direcciones a reutilizar
     */
    public PaymentDataContext(StoreDataContext tiendas, AddressDataContext direcciones) {
        this(new CustomerDataContext(tiendas, direcciones),
                new StaffDataContext(tiendas, direcciones),
                new InventoryDataContext(new FilmDataContext(), tiendas));
    }

    /**
     * Crea el contexto reutilizando clientes y empleados, y arma las rentas con el inventario dado.
     *
     * @param clientes   contexto de clientes a reutilizar
     * @param empleados  contexto de empleados a reutilizar
     * @param inventario contexto de inventario a reutilizar
     */
    public PaymentDataContext(CustomerDataContext clientes, StaffDataContext empleados,
                              InventoryDataContext inventario) {
        this(clientes, empleados, new RentalDataContext(inventario, clientes, empleados));
    }

    /**
     * Crea el contexto reutilizando clientes, empleados y rentas ya cargados.
     *
     * @param clientes  contexto de clientes a reutilizar
     * @param empleados contexto de empleados a reutilizar
     * @param rentas    contexto de rentas a reutilizar
     */
    public PaymentDataContext(CustomerDataContext clientes, StaffDataContext empleados,
                              RentalDataContext rentas) {
        this.clientes = clientes;
        this.empleados = empleados;
        this.rentas = rentas;
        cargar();
    }

    @Override
    protected String tabla() {
        return "payment";
    }

    @Override
    protected String columnaId() {
        return "payment_id";
    }

    @Override
    protected Payment mapear(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setCustomer(clientes.get(rs.getInt("customer_id")));
        p.setStaff(empleados.get(rs.getInt("staff_id")));
        int idRenta = rs.getInt("rental_id");
        p.setRental(rs.wasNull() ? null : rentas.get(idRenta));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setPaymentDate(rs.getTimestamp("payment_date").toLocalDateTime());
        return p;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO payment (customer_id, staff_id, rental_id, amount, payment_date) "
                + "VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Payment obj) throws SQLException {
        ps.setInt(1, obj.getCustomer().getCustomerId());
        ps.setInt(2, obj.getStaff().getStaffId());
        ps.setObject(3, obj.getRental() == null ? null : obj.getRental().getRentalId());
        ps.setBigDecimal(4, obj.getAmount());
        LocalDateTime fecha = (obj.getPaymentDate() == null) ? LocalDateTime.now() : obj.getPaymentDate();
        ps.setTimestamp(5, Timestamp.valueOf(fecha));
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE payment SET customer_id = ?, staff_id = ?, rental_id = ?, amount = ?, "
                + "payment_date = ? WHERE payment_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Payment obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(6, obj.getPaymentId());
    }

    @Override
    protected void validar(Payment obj) {
        if (obj == null || obj.getCustomer() == null || clientes.get(obj.getCustomer().getCustomerId()) == null) {
            throw new IllegalArgumentException("El pago debe tener un cliente válido que exista.");
        }
        if (obj.getStaff() == null || empleados.get(obj.getStaff().getStaffId()) == null) {
            throw new IllegalArgumentException("El pago debe tener un empleado válido que exista.");
        }
        if (obj.getRental() != null && rentas.get(obj.getRental().getRentalId()) == null) {
            throw new IllegalArgumentException("La renta indicada no existe.");
        }
        if (obj.getAmount() == null || obj.getAmount().signum() < 0
                || obj.getAmount().compareTo(new java.math.BigDecimal("999.99")) > 0) {
            throw new IllegalArgumentException("El monto debe estar entre 0 y 999.99.");
        }
    }

    @Override
    protected String textoBusqueda(Payment obj) {
        return (obj.getCustomer() == null) ? "" : obj.getCustomer().getFirstName() + " " + obj.getCustomer().getLastName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar el pago.";
    }

    /** Sobrecarga extra: pagos de un cliente. */
    public List<Payment> get(Customer cliente) {
        List<Payment> resultado = new ArrayList<>();
        for (Payment p : lista) {
            if (p.getCustomer() != null && p.getCustomer().getCustomerId() == cliente.getCustomerId()) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: pagos hechos entre dos fechas (inclusive). */
    public List<Payment> get(LocalDateTime desde, LocalDateTime hasta) {
        List<Payment> resultado = new ArrayList<>();
        for (Payment p : lista) {
            if (!p.getPaymentDate().isBefore(desde) && !p.getPaymentDate().isAfter(hasta)) {
                resultado.add(p);
            }
        }
        return resultado;
    }
}