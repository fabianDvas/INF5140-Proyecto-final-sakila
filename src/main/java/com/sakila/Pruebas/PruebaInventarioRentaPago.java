package com.sakila.Pruebas;

import com.sakila.data.AddressDataContext;
import com.sakila.data.CustomerDataContext;
import com.sakila.data.FilmDataContext;
import com.sakila.data.InventoryDataContext;
import com.sakila.data.PaymentDataContext;
import com.sakila.data.RentalDataContext;
import com.sakila.data.StaffDataContext;
import com.sakila.data.StoreDataContext;
import com.sakila.models.Inventory;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PruebaInventarioRentaPago {
    public static void main(String[] args) {
        AddressDataContext direcciones = new AddressDataContext();
        StoreDataContext tiendas = new StoreDataContext(direcciones);
        FilmDataContext peliculas = new FilmDataContext();
        CustomerDataContext clientes = new CustomerDataContext(tiendas, direcciones);
        StaffDataContext empleados = new StaffDataContext(tiendas, direcciones);
        InventoryDataContext inventario = new InventoryDataContext(peliculas, tiendas);
        RentalDataContext rentas = new RentalDataContext(inventario, clientes, empleados);
        PaymentDataContext pagos = new PaymentDataContext(clientes, empleados, rentas);

        System.out.println("=== INVENTARIO ===");
        System.out.println("Total copias: " + inventario.get().size());
        System.out.println("Copia #1: " + inventario.get(1));
        System.out.println("Copias de la película 1: " + inventario.get(peliculas.get(1)).size());

        System.out.println("\n=== RENTAS ===");
        System.out.println("Total: " + rentas.get().size() + ", sin devolver: " + rentas.getPendientes().size());
        System.out.println("Renta #1: " + rentas.get(1));
        System.out.println("Rentas del cliente 1: " + rentas.get(clientes.get(1)).size());

        System.out.println("\n=== PAGOS ===");
        System.out.println("Total: " + pagos.get().size());
        System.out.println("Pago #1: " + pagos.get(1));
        System.out.println("Pagos del cliente 1: " + pagos.get(clientes.get(1)).size());

        System.out.println("\n=== CICLO COMPLETO ===");
        Inventory copia = new Inventory();
        copia.setFilm(peliculas.get(1));
        copia.setStore(tiendas.get(1));
        inventario.post(copia);
        System.out.println("1. Copia creada: " + inventario.get(copia.getId()));

        Rental renta = new Rental();
        renta.setInventory(copia);
        renta.setCustomer(clientes.get(1));
        renta.setStaff(empleados.get(1));
        rentas.post(renta);
        System.out.println("2. Renta creada: " + rentas.get(renta.getId()));

        Rental guardada = rentas.get(renta.getId());   // objeto completo, con su fecha real
        guardada.setReturnDate(LocalDateTime.now());
        rentas.put(guardada);
        System.out.println("3. Renta devuelta: " + rentas.get(renta.getId()));

        Payment pago = new Payment();
        pago.setCustomer(clientes.get(1));
        pago.setStaff(empleados.get(1));
        pago.setRental(rentas.get(renta.getId()));
        pago.setAmount(new BigDecimal("2.99"));
        pagos.post(pago);
        System.out.println("4. Pago creado: " + pagos.get(pago.getId()));

        System.out.println("\n=== ERRORES ESPERADOS ===");
        try {
            inventario.delete(1);
        } catch (RuntimeException e) {
            System.out.println("Eliminar copia #1: " + e.getMessage());
        }
        try {
            Payment malo = new Payment();
            malo.setCustomer(clientes.get(1));
            malo.setStaff(empleados.get(1));
            malo.setAmount(new BigDecimal("-5"));
            pagos.post(malo);
        } catch (IllegalArgumentException e) {
            System.out.println("Pago negativo: " + e.getMessage());
        }
        try {
            Rental mala = new Rental();
            mala.setInventory(copia);
            mala.setCustomer(clientes.get(1));
            mala.setStaff(empleados.get(1));
            mala.setRentalDate(LocalDateTime.now());
            mala.setReturnDate(LocalDateTime.now().minusDays(1));
            rentas.post(mala);
        } catch (IllegalArgumentException e) {
            System.out.println("Devolución antes de la renta: " + e.getMessage());
        }

        System.out.println("\n=== LIMPIEZA (orden: pago, renta, copia) ===");
        System.out.println("Pago eliminado: " + pagos.delete(pago.getId()));
        System.out.println("Renta eliminada: " + rentas.delete(renta.getId()));
        System.out.println("Copia eliminada: " + inventario.delete(copia.getId()));
        System.out.println("Totales finales: copias " + inventario.get().size()
                + ", rentas " + rentas.get().size() + ", pagos " + pagos.get().size());
    }
}