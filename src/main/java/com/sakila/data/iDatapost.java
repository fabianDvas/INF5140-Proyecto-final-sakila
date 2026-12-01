package com.sakila.data;

import java.util.List;

/**
 * Interfaz estándar de manejo de datos (CRUD).
 *
 * @param <T> tipo de entidad que maneja el gestor
 * @author Fabian Figueroa
 * @version 1.0
 */
public interface iDatapost<T> {

    /** Inserta un registro nuevo. */
    boolean post(T obj);

    /** Devuelve todos los registros. */
    List<T> get();

    /** Busca un registro por su ID (null si no existe). */
    T get(int id);

    /** Busca registros cuyo texto principal contenga el texto dado. */
    List<T> get(String texto);

    /** Actualiza un registro existente. */
    boolean put(T obj);

    /** Elimina (o marca como inactivo) un registro por su ID. */
    boolean delete(int id);
}