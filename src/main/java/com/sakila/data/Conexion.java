package com.sakila.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase general de conexión JDBC hacia la base de datos sakila.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/sakila";
    private static final String USUARIO = "root";
    private static final String CLAVE = " "; // quité mi clave al subir a Github por precauciones

    /**
     * Abre una nueva conexión a la base de datos.
     *
     * @return una conexión abierta (quien la pide debe cerrarla)
     * @throws SQLException si no se puede conectar
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}