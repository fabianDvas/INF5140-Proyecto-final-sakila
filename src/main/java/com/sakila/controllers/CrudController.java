package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.models.Entity;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador genérico: gestiona la lista de objetos de un modelo a través de su contexto
 * de datos. Los controladores específicos lo extienden con reglas de negocio.
 *
 * @param <T> tipo de entidad que gestiona
 * @author Fabian Figueroa
 * @version 1.0
 */
public class CrudController<T extends Entity> {

    private final String titulo;
    private final DataContext<T> datos;

    /**
     * Crea el controlador.
     *
     * @param titulo nombre legible del módulo (por ejemplo, "Películas")
     * @param datos  contexto de datos que gestiona
     */
    public CrudController(String titulo, DataContext<T> datos) {
        this.titulo = titulo;
        this.datos = datos;
    }

    /**
     * Devuelve el nombre legible del módulo.
     *
     * @return el título
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Devuelve el contexto de datos que gestiona.
     *
     * @return el contexto de datos
     */
    public DataContext<T> getDatos() {
        return datos;
    }

    /**
     * Lista todos los objetos.
     *
     * @return lista de solo lectura con todos los objetos
     */
    public List<T> listar() {
        return datos.get();
    }

    /**
     * Lista una página de objetos.
     *
     * @param pagina número de página (desde 1)
     * @param tamano cantidad de objetos por página
     * @return los objetos de esa página (lista vacía si la página no existe)
     */
    public List<T> listar(int pagina, int tamano) {
        if (tamano < 1) {
            throw new IllegalArgumentException("El tamaño de página debe ser al menos 1.");
        }
        List<T> todos = datos.get();
        int desde = Math.max(pagina - 1, 0) * tamano;
        if (desde >= todos.size()) {
            return new ArrayList<>();
        }
        int hasta = Math.min(desde + tamano, todos.size());
        return new ArrayList<>(todos.subList(desde, hasta));
    }

    /**
     * Busca un objeto por su ID.
     *
     * @param id llave primaria
     * @return el objeto, o {@code null} si no existe
     */
    public T buscar(int id) {
        return datos.get(id);
    }

    /**
     * Busca objetos por texto.
     *
     * @param texto texto a buscar
     * @return coincidencias
     */
    public List<T> buscar(String texto) {
        return datos.get(texto);
    }

    /**
     * Crea un objeto.
     *
     * @param obj objeto a crear
     * @return el mismo objeto, ya con su ID asignado
     */
    public T crear(T obj) {
        if (!datos.post(obj)) {
            throw new IllegalStateException("No se pudo crear el registro.");
        }
        return obj;
    }

    /**
     * Actualiza un objeto.
     *
     * @param obj objeto con los valores nuevos
     * @return {@code true} si existía y se actualizó
     */
    public boolean actualizar(T obj) {
        return datos.put(obj);
    }

    /**
     * Elimina un objeto (o lo marca inactivo, según la tabla).
     *
     * @param id llave primaria
     * @return {@code true} si existía
     */
    public boolean eliminar(int id) {
        return datos.delete(id);
    }

    /**
     * Cantidad de objetos.
     *
     * @return el total
     */
    public int total() {
        return datos.get().size();
    }
}