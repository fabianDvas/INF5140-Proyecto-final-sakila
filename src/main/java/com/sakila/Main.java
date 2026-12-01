package com.sakila;

import com.sakila.controllers.Contextos;
import com.sakila.view.Consola;

/**
 * Punto de entrada del programa: carga los datos de Sakila y abre la consola.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class Main {

    private Main() {
    }

    /**
     * Inicia el programa.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        System.out.println("Conectando y cargando los datos de Sakila (puede tardar unos segundos)...");
        Contextos ctx;
        try {
            ctx = new Contextos();
        } catch (RuntimeException e) {
            System.out.println("No se pudo iniciar: " + e.getMessage());
            System.out.println("Verifique que el servicio de MySQL esté iniciado y los datos de conexión.");
            return;
        }
        new Consola(ctx).iniciar();
    }
}