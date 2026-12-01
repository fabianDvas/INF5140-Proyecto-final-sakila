package com.sakila.data;

import com.sakila.models.Category;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Gestor de la tabla category.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class CategoryDataContext extends DataContext<Category> {

    public CategoryDataContext() {
        cargar();
    }

    @Override
    protected String tabla() {
        return "category";
    }

    @Override
    protected String columnaId() {
        return "category_id";
    }

    @Override
    protected Category mapear(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("category_id"), rs.getString("name"));
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO category (name) VALUES (?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Category obj) throws SQLException {
        ps.setString(1, obj.getName().trim());
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE category SET name = ? WHERE category_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Category obj) throws SQLException {
        ps.setString(1, obj.getName().trim());
        ps.setInt(2, obj.getCategoryId());
    }

    @Override
    protected void validar(Category obj) {
        if (obj == null || obj.getName() == null || obj.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío.");
        }
        if (obj.getName().trim().length() > 25) {
            throw new IllegalArgumentException("El nombre de la categoría no puede pasar de 25 caracteres.");
        }
    }

    @Override
    protected String textoBusqueda(Category obj) {
        return obj.getName();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: hay películas asignadas a esta categoría.";
    }
}