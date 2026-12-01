package com.sakila.Pruebas;

import com.sakila.data.AddressDataContext;
import com.sakila.data.CustomerDataContext;
import com.sakila.data.StaffDataContext;
import com.sakila.data.StoreDataContext;
import com.sakila.models.Customer;
import com.sakila.models.Staff;

public class PruebaTiendaEmpleadoCliente {
    public static void main(String[] args) {
        AddressDataContext direcciones = new AddressDataContext();
        StoreDataContext tiendas = new StoreDataContext(direcciones);
        StaffDataContext empleados = new StaffDataContext(tiendas, direcciones);
        CustomerDataContext clientes = new CustomerDataContext(tiendas, direcciones);

        System.out.println("=== TIENDAS ===");
        System.out.println("Total: " + tiendas.get().size());
        System.out.println("Tienda #1: " + tiendas.get(1));

        System.out.println("\n=== EMPLEADOS ===");
        System.out.println("Total: " + empleados.get().size() + ", activos: " + empleados.getActivos().size());
        System.out.println("Empleado #1: " + empleados.get(1));
        System.out.println("Empleados de la tienda 1: " + empleados.get(tiendas.get(1)));

        Staff nuevoEmpleado = new Staff();
        nuevoEmpleado.setFirstName("Ana");
        nuevoEmpleado.setLastName("Prueba");
        nuevoEmpleado.setAddress(direcciones.get(1));
        nuevoEmpleado.setStore(tiendas.get(1));
        nuevoEmpleado.setUsername("prueba01");
        nuevoEmpleado.setPassword("12345");
        empleados.post(nuevoEmpleado);
        System.out.println("Creado: " + nuevoEmpleado);
        System.out.println("Clave guardada (hash): " + empleados.get(nuevoEmpleado.getId()).getPassword());
        empleados.delete(nuevoEmpleado.getId());
        System.out.println("Tras delete: " + empleados.get(nuevoEmpleado.getId())
                + " | activos: " + empleados.getActivos().size());

        System.out.println("\n=== CLIENTES ===");
        System.out.println("Total: " + clientes.get().size() + ", activos: " + clientes.getActivos().size());
        System.out.println("Cliente #1: " + clientes.get(1));
        System.out.println("Buscar 'smi': " + clientes.get("smi").size());

        Customer c = new Customer();
        c.setFirstName("Juan");
        c.setLastName("Prueba");
        c.setEmail("juan.prueba@correo.com");
        c.setStore(tiendas.get(1));
        c.setAddress(direcciones.get(1));
        clientes.post(c);
        System.out.println("Creado: " + clientes.get(c.getId()) + " | fecha: " + clientes.get(c.getId()).getCreateDate());

        c.setEmail("otro.correo@correo.com");
        clientes.put(c);
        System.out.println("Correo actualizado: " + clientes.get(c.getId()).getEmail());

        clientes.delete(c.getId());
        System.out.println("Tras delete: " + clientes.get(c.getId()) + " | activos: " + clientes.getActivos().size());

        try {
            c.setEmail("esto-no-es-un-correo");
            clientes.post(c);
        } catch (IllegalArgumentException e) {
            System.out.println("Validación esperada: " + e.getMessage());
        }
    }
}