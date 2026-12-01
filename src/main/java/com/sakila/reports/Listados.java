package com.sakila.reports;

import com.sakila.models.Entity;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Listado completo de cualquier tabla del modelo. Usa reflexión para sacar las columnas
 * de los campos de la clase, así sirve para las 15 tablas sin código repetido.
 *
 * @author Fabian Figueroa
 * @version 1.0
 * @since 2026
 */
public final class Listados {

    private Listados() {
    }

    /**
     * Arma el reporte con todos los registros de una tabla. Las llaves foráneas salen como su ID
     * (por ejemplo, la columna {@code cityId}) y la clave de los empleados no se exporta.
     *
     * @param titulo nombre del reporte
     * @param tipo   clase del modelo
     * @param datos  registros a listar
     * @return el reporte con una columna por campo y una fila por registro
     * @throws IllegalAccessException si no se puede leer un campo
     */
    public static Reporte deTabla(String titulo, Class<?> tipo, List<? extends Entity> datos)
            throws IllegalAccessException {
        List<Field> campos = new ArrayList<>();
        List<String> columnas = new ArrayList<>();
        for (Field f : tipo.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.getName().equals("password")) {
                f.setAccessible(true);
                campos.add(f);
                columnas.add(Entity.class.isAssignableFrom(f.getType()) ? f.getName() + "Id" : f.getName());
            }
        }
        columnas.add("lastUpdate");
        List<List<String>> filas = new ArrayList<>();
        for (Entity e : datos) {
            List<String> fila = new ArrayList<>();
            for (Field f : campos) {
                fila.add(celda(f.get(e)));
            }
            fila.add(celda(e.getLastUpdate()));
            filas.add(fila);
        }
        return new Reporte(titulo, columnas, filas);
    }

    /** Convierte un valor a texto: vacío si es nulo y el ID si es otra entidad. */
    private static String celda(Object valor) {
        if (valor == null) {
            return "";
        }
        return (valor instanceof Entity e) ? String.valueOf(e.getId()) : valor.toString();
    }
}