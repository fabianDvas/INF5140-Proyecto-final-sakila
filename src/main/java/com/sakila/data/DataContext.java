package com.sakila.data;

import com.sakila.models.Entity;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Padre abstracto híbrido del ORM. Implementa el CRUD completo con métodos concretos
 *
 * @param <T> tipo de entidad que gestiona
 * @author Fabian Figueroa
 * @version 2.0
 * @since 2026
 */
public abstract class DataContext<T extends Entity> implements iDatapost<T> {

    /** Lista en memoria con los registros de la tabla, en orden de llave primaria. */
    protected final ArrayList<T> lista = new ArrayList<>();

    /** Índice ID -> objeto para buscar por llave primaria al instante. */
    private final HashMap<Integer, T> indice = new HashMap<>();

    // ---------- Lo que cada hijo debe definir ----------

    /**
     * Nombre de la tabla.
     *
     * @return nombre de la tabla en la BD
     */
    protected abstract String tabla();

    /**
     * Columna(s) de la llave primaria; se usa para ordenar la consulta.
     *
     * @return nombre de la columna de la llave primaria
     */
    protected abstract String columnaId();

    /**
     * Convierte la fila actual del ResultSet en un objeto.
     *
     * @param rs resultado posicionado en una fila
     * @return el objeto construido
     * @throws SQLException si falla la lectura
     */
    protected abstract T mapear(ResultSet rs) throws SQLException;

    /**
     * SQL del INSERT con sus signos de interrogación.
     *
     * @return el texto SQL
     */
    protected abstract String sqlInsert();

    /**
     * Llena los parámetros del INSERT con los datos del objeto.
     *
     * @param ps  consulta preparada
     * @param obj objeto a insertar
     * @throws SQLException si falla al asignar un parámetro
     */
    protected abstract void llenarInsert(PreparedStatement ps, T obj) throws SQLException;

    /**
     * SQL del UPDATE (el WHERE con el ID va al final).
     *
     * @return el texto SQL
     */
    protected abstract String sqlUpdate();

    /**
     * Llena los parámetros del UPDATE, terminando con el ID.
     *
     * @param ps  consulta preparada
     * @param obj objeto a actualizar
     * @throws SQLException si falla al asignar un parámetro
     */
    protected abstract void llenarUpdate(PreparedStatement ps, T obj) throws SQLException;

    /**
     * Valida el objeto antes de guardarlo.
     *
     * @param obj objeto a validar
     * @throws IllegalArgumentException si no cumple las reglas
     */
    protected abstract void validar(T obj);

    /**
     * Texto del objeto sobre el que busca {@link #get(String)}.
     *
     * @param obj objeto
     * @return texto de búsqueda
     */
    protected abstract String textoBusqueda(T obj);

    /**
     * Mensaje que se muestra cuando no se puede eliminar por estar en uso (llave foránea).
     *
     * @return el mensaje
     */
    protected abstract String mensajeEnUso();

    // ---------- Puntos de extensión con comportamiento por defecto ----------

    /**
     * SQL del borrado. Por defecto elimina la fila; las tablas con columna
     * {@code active} lo sobrescriben para hacer un borrado lógico.
     *
     * @return el texto SQL, con un solo parámetro (el ID)
     */
    protected String sqlDelete() {
        return "DELETE FROM " + tabla() + " WHERE " + columnaId() + " = ?";
    }

    /**
     * Llena los parámetros del borrado. Por defecto, un solo parámetro: el ID.
     *
     * @param ps consulta preparada
     * @param id ID del registro
     * @throws SQLException si falla al asignar el parámetro
     */
    protected void llenarDelete(PreparedStatement ps, int id) throws SQLException {
        ps.setInt(1, id);
    }

    // ---------- Lo que el padre hace por todos (final) ----------

    /** Lee la tabla completa y llena la lista y el índice. */
    protected final void cargar() {
        lista.clear();
        indice.clear();
        String sql = "SELECT * FROM " + tabla() + " ORDER BY " + columnaId();
        try (Connection c = Conexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                T obj = mapear(rs);
                obj.setLastUpdate(rs.getTimestamp("last_update").toLocalDateTime());
                lista.add(obj);
                indice.put(obj.getId(), obj);
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo cargar " + tabla() + ": " + e.getMessage(), e);
        }
    }

    /** {@inheritDoc} */
    @Override
    public final List<T> get() {
        return Collections.unmodifiableList(lista);
    }

    /** {@inheritDoc} */
    @Override
    public final T get(int id) {
        return indice.get(id);
    }

    /** {@inheritDoc} */
    @Override
    public final List<T> get(String texto) {
        List<T> resultado = new ArrayList<>();
        String buscado = (texto == null) ? "" : texto.toLowerCase();
        for (T obj : lista) {
            if (String.valueOf(textoBusqueda(obj)).toLowerCase().contains(buscado)) {
                resultado.add(obj);
            }
        }
        return resultado;
    }

    /** {@inheritDoc} */
    @Override
    public final boolean post(T obj) {
        validar(obj);
        try (Connection c = Conexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlInsert(), Statement.RETURN_GENERATED_KEYS)) {
            llenarInsert(ps, obj);
            if (ps.executeUpdate() == 0) {
                return false;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    obj.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traducir(e, "insertar");
        }
        cargar();
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public final boolean put(T obj) {
        validar(obj);
        boolean actualizado;
        try (Connection c = Conexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlUpdate())) {
            llenarUpdate(ps, obj);
            actualizado = ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw traducir(e, "actualizar");
        }
        cargar();
        return actualizado;
    }

    /** {@inheritDoc} */
    @Override
    public final boolean delete(int id) {
        boolean eliminado;
        try (Connection c = Conexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlDelete())) {
            llenarDelete(ps, id);
            eliminado = ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new RuntimeException(mensajeEnUso(), e);
            }
            throw traducir(e, "eliminar");
        }
        cargar();
        return eliminado;
    }

    /**
     * Convierte un error de MySQL en un mensaje claro para el usuario.
     *
     * @param e      error original
     * @param accion verbo de la operación (insertar, actualizar, eliminar)
     * @return excepción con el mensaje traducido
     */
    private RuntimeException traducir(SQLException e, String accion) {
        String mensaje = switch (e.getErrorCode()) {
            case 1062 -> "Registro duplicado en " + tabla() + ": ya existe esa llave o valor único.";
            case 1452 -> "Llave foránea inválida: el registro relacionado no existe.";
            case 1048 -> "Un campo obligatorio no puede quedar vacío.";
            case 1406 -> "Un valor es demasiado largo para su columna.";
            default -> "No se pudo " + accion + " en " + tabla() + ": " + e.getMessage();
        };
        return new RuntimeException(mensaje, e);
    }

    /**
     * Convierte un texto vacío en null (para columnas opcionales).
     *
     * @param texto texto original
     * @return el texto sin espacios sobrantes, o null si estaba vacío
     */
    protected String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}