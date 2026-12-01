package com.sakila.data;

import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Store;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la tabla inventory. Resuelve film_id y store_id a objetos.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class InventoryDataContext extends DataContext<Inventory> {

    private final FilmDataContext peliculas;
    private final StoreDataContext tiendas;

    /** Crea el contexto cargando sus propias películas y tiendas. */
    public InventoryDataContext() {
        this(new FilmDataContext(), new StoreDataContext());
    }

    /**
     * Crea el contexto reutilizando películas y tiendas ya cargadas.
     *
     * @param peliculas contexto de películas a reutilizar
     * @param tiendas   contexto de tiendas a reutilizar
     */
    public InventoryDataContext(FilmDataContext peliculas, StoreDataContext tiendas) {
        this.peliculas = peliculas;
        this.tiendas = tiendas;
        cargar();
    }

    @Override
    protected String tabla() {
        return "inventory";
    }

    @Override
    protected String columnaId() {
        return "inventory_id";
    }

    @Override
    protected Inventory mapear(ResultSet rs) throws SQLException {
        Inventory i = new Inventory();
        i.setInventoryId(rs.getInt("inventory_id"));
        i.setFilm(peliculas.get(rs.getInt("film_id")));
        i.setStore(tiendas.get(rs.getInt("store_id")));
        return i;
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO inventory (film_id, store_id) VALUES (?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Inventory obj) throws SQLException {
        ps.setInt(1, obj.getFilm().getFilmId());
        ps.setInt(2, obj.getStore().getStoreId());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE inventory SET film_id = ?, store_id = ? WHERE inventory_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Inventory obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(3, obj.getInventoryId());
    }

    @Override
    protected void validar(Inventory obj) {
        if (obj == null || obj.getFilm() == null || peliculas.get(obj.getFilm().getFilmId()) == null) {
            throw new IllegalArgumentException("La copia debe tener una película válida que exista.");
        }
        if (obj.getStore() == null || tiendas.get(obj.getStore().getStoreId()) == null) {
            throw new IllegalArgumentException("La copia debe estar en una tienda que exista.");
        }
    }

    @Override
    protected String textoBusqueda(Inventory obj) {
        return (obj.getFilm() == null) ? "" : obj.getFilm().getTitle();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: la copia tiene rentas registradas.";
    }

    /** Sobrecarga extra: todas las copias de una película. */
    public List<Inventory> get(Film pelicula) {
        List<Inventory> resultado = new ArrayList<>();
        for (Inventory i : lista) {
            if (i.getFilm() != null && i.getFilm().getFilmId() == pelicula.getFilmId()) {
                resultado.add(i);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: todas las copias de una tienda. */
    public List<Inventory> get(Store tienda) {
        List<Inventory> resultado = new ArrayList<>();
        for (Inventory i : lista) {
            if (i.getStore() != null && i.getStore().getStoreId() == tienda.getStoreId()) {
                resultado.add(i);
            }
        }
        return resultado;
    }
}