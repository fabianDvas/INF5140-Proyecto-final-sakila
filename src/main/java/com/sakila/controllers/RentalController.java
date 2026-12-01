package com.sakila.controllers;

import com.sakila.data.PaymentDataContext;
import com.sakila.data.RentalDataContext;
import com.sakila.models.Customer;
import com.sakila.models.Inventory;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador de rentas: rentar una copia (y cobrarla), devolverla y consultar rentas y pagos.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class RentalController extends CrudController<Rental> {

    private final RentalDataContext rentas;
    private final PaymentDataContext pagos;
    private final InventoryController inventario;

    /**
     * Crea el controlador de rentas.
     *
     * @param ctx        contextos de datos compartidos
     * @param inventario controlador de inventario (para saber si una copia está disponible)
     */
    public RentalController(Contextos ctx, InventoryController inventario) {
        super("Rentas", ctx.rentas);
        this.rentas = ctx.rentas;
        this.pagos = ctx.pagos;
        this.inventario = inventario;
    }

    /**
     * Renta una copia a un cliente y registra el pago de la tarifa de la película.
     * Reglas: el cliente y el empleado deben estar activos y la copia debe estar disponible.
     * Si el cobro falla, la renta se deshace.
     *
     * @param cliente  cliente que renta
     * @param copia    copia que se renta
     * @param empleado empleado que atiende
     * @return la renta creada
     */
    public Rental rentar(Customer cliente, Inventory copia, Staff empleado) {
        if (cliente == null || !cliente.isActive()) {
            throw new IllegalStateException("El cliente no existe o está inactivo.");
        }
        if (empleado == null || !empleado.isActive()) {
            throw new IllegalStateException("El empleado no existe o está inactivo.");
        }
        if (copia == null) {
            throw new IllegalArgumentException("La copia no existe.");
        }
        if (!inventario.estaDisponible(copia)) {
            throw new IllegalStateException("La copia #" + copia.getInventoryId()
                    + " ya está rentada y no ha sido devuelta.");
        }

        Rental nueva = new Rental();
        nueva.setInventory(copia);
        nueva.setCustomer(cliente);
        nueva.setStaff(empleado);
        crear(nueva);

        BigDecimal tarifa = (copia.getFilm() == null) ? null : copia.getFilm().getRentalRate();
        if (tarifa != null && tarifa.signum() > 0) {
            try {
                Payment pago = new Payment();
                pago.setCustomer(cliente);
                pago.setStaff(empleado);
                pago.setRental(rentas.get(nueva.getRentalId()));
                pago.setAmount(tarifa);
                pagos.post(pago);
            } catch (RuntimeException e) {
                rentas.delete(nueva.getRentalId());
                throw e;
            }
        }
        return rentas.get(nueva.getRentalId());
    }

    /**
     * Registra la devolución de una renta con la fecha y hora actuales.
     *
     * @param idRenta ID de la renta
     * @return la renta actualizada
     */
    public Rental devolver(int idRenta) {
        Rental renta = rentas.get(idRenta);
        if (renta == null) {
            throw new IllegalArgumentException("La renta #" + idRenta + " no existe.");
        }
        if (renta.getReturnDate() != null) {
            throw new IllegalStateException("La renta #" + idRenta + " ya fue devuelta el "
                    + renta.getReturnDate() + ".");
        }
        renta.setReturnDate(LocalDateTime.now());
        try {
            rentas.put(renta);
        } catch (RuntimeException e) {
            renta.setReturnDate(null);
            throw e;
        }
        return rentas.get(idRenta);
    }

    /**
     * Rentas que todavía no se han devuelto.
     *
     * @return rentas pendientes
     */
    public List<Rental> pendientes() {
        return rentas.getPendientes();
    }

    /**
     * Historial de rentas de un cliente.
     *
     * @param cliente el cliente
     * @return sus rentas
     */
    public List<Rental> historial(Customer cliente) {
        return rentas.get(cliente);
    }

    /**
     * Pagos de un cliente.
     *
     * @param cliente el cliente
     * @return sus pagos
     */
    public List<Payment> pagosDe(Customer cliente) {
        return pagos.get(cliente);
    }

    /**
     * Registra un pago asociado a una renta existente.
     *
     * @param renta    la renta que se paga
     * @param empleado el empleado que cobra
     * @param monto    monto pagado
     * @return el pago creado
     */
    public Payment registrarPago(Rental renta, Staff empleado, BigDecimal monto) {
        Payment pago = new Payment();
        pago.setCustomer(renta.getCustomer());
        pago.setStaff(empleado);
        pago.setRental(renta);
        pago.setAmount(monto);
        pagos.post(pago);
        return pago;
    }
}