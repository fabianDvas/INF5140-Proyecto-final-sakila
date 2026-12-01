package com.sakila.Pruebas;

import com.sakila.data.Conexion;
import java.sql.Connection;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection c = Conexion.getConnection()) {
            System.out.println("Conectado: " + !c.isClosed());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}