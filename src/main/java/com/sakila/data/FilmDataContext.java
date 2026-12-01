package com.sakila.data;

import com.sakila.models.Film;
import com.sakila.models.Language;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Gestor de la tabla film. Resuelve language_id y original_language_id a objetos Language.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public final class FilmDataContext extends DataContext<Film> {

    private static final Set<String> RATINGS = Set.of("G", "PG", "PG-13", "R", "NC-17");
    private static final Set<String> FEATURES =
            Set.of("Trailers", "Commentaries", "Deleted Scenes", "Behind the Scenes");

    private final LanguageDataContext idiomas;

    /** Crea el contexto cargando sus propios idiomas. */
    public FilmDataContext() {
        this.idiomas = new LanguageDataContext();
        cargar();
    }

    /**
     * Crea el contexto reutilizando un contexto de idiomas ya cargado.
     *
     * @param idiomas contexto de idiomas a reutilizar
     */
    public FilmDataContext(LanguageDataContext idiomas) {
        this.idiomas = idiomas;
        cargar();
    }
    @Override
    protected String tabla() {
        return "film";
    }

    @Override
    protected String columnaId() {
        return "film_id";
    }

    @Override
    protected Film mapear(ResultSet rs) throws SQLException {
        Film f = new Film();
        f.setFilmId(rs.getInt("film_id"));
        f.setTitle(rs.getString("title"));
        f.setDescription(rs.getString("description"));
        f.setReleaseYear(leerAnio(rs, "release_year"));
        f.setLanguage(idiomas.get(rs.getInt("language_id")));
        int orig = rs.getInt("original_language_id");
        f.setOriginalLanguage(rs.wasNull() ? null : idiomas.get(orig));
        f.setRentalDuration(rs.getInt("rental_duration"));
        f.setRentalRate(rs.getBigDecimal("rental_rate"));
        int len = rs.getInt("length");
        f.setLength(rs.wasNull() ? null : len);
        f.setReplacementCost(rs.getBigDecimal("replacement_cost"));
        f.setRating(rs.getString("rating"));
        f.setSpecialFeatures(rs.getString("special_features"));
        return f;
    }

    /** Lee una columna YEAR de forma segura (el driver puede entregarla como Date o como número). */
    private Integer leerAnio(ResultSet rs, String columna) throws SQLException {
        Object valor = rs.getObject(columna);
        if (valor == null) {
            return null;
        }
        if (valor instanceof java.sql.Date fecha) {
            return fecha.toLocalDate().getYear();
        }
        if (valor instanceof Number numero) {
            return numero.intValue();
        }
        return Integer.valueOf(valor.toString().trim());
    }

    @Override
    protected String sqlInsert() {
        return "INSERT INTO film (title, description, release_year, language_id, original_language_id, "
                + "rental_duration, rental_rate, length, replacement_cost, rating, special_features) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected void llenarInsert(PreparedStatement ps, Film obj) throws SQLException {
        ps.setString(1, obj.getTitle().trim());
        ps.setString(2, vacioANull(obj.getDescription()));
        ps.setObject(3, obj.getReleaseYear());
        ps.setInt(4, obj.getLanguage().getLanguageId());
        ps.setObject(5, obj.getOriginalLanguage() == null ? null : obj.getOriginalLanguage().getLanguageId());
        ps.setInt(6, obj.getRentalDuration());
        ps.setBigDecimal(7, obj.getRentalRate());
        ps.setObject(8, obj.getLength());
        ps.setBigDecimal(9, obj.getReplacementCost());
        ps.setString(10, obj.getRating());
        ps.setString(11, vacioANull(obj.getSpecialFeatures()));
    }

    @Override
    protected String sqlUpdate() {
        return "UPDATE film SET title = ?, description = ?, release_year = ?, language_id = ?, "
                + "original_language_id = ?, rental_duration = ?, rental_rate = ?, length = ?, "
                + "replacement_cost = ?, rating = ?, special_features = ? WHERE film_id = ?";
    }

    @Override
    protected void llenarUpdate(PreparedStatement ps, Film obj) throws SQLException {
        llenarInsert(ps, obj);
        ps.setInt(12, obj.getFilmId());
    }

    @Override
    protected void validar(Film obj) {
        if (obj == null || obj.getTitle() == null || obj.getTitle().isBlank()
                || obj.getTitle().trim().length() > 128) {
            throw new IllegalArgumentException("El título es obligatorio (máximo 128 caracteres).");
        }
        if (obj.getReleaseYear() != null && (obj.getReleaseYear() < 1901 || obj.getReleaseYear() > 2155)) {
            throw new IllegalArgumentException("El año de estreno debe estar entre 1901 y 2155.");
        }
        if (obj.getLanguage() == null || idiomas.get(obj.getLanguage().getLanguageId()) == null) {
            throw new IllegalArgumentException("La película debe tener un idioma válido.");
        }
        if (obj.getOriginalLanguage() != null
                && idiomas.get(obj.getOriginalLanguage().getLanguageId()) == null) {
            throw new IllegalArgumentException("El idioma original no existe.");
        }
        if (obj.getRentalDuration() < 1 || obj.getRentalDuration() > 255) {
            throw new IllegalArgumentException("La duración de renta debe estar entre 1 y 255 días.");
        }
        if (obj.getRentalRate() == null || obj.getRentalRate().compareTo(BigDecimal.ZERO) < 0
                || obj.getRentalRate().compareTo(new BigDecimal("99.99")) > 0) {
            throw new IllegalArgumentException("La tarifa de renta debe estar entre 0 y 99.99.");
        }
        if (obj.getLength() != null && (obj.getLength() < 1 || obj.getLength() > 65535)) {
            throw new IllegalArgumentException("La duración en minutos no es válida.");
        }
        if (obj.getReplacementCost() == null || obj.getReplacementCost().compareTo(BigDecimal.ZERO) < 0
                || obj.getReplacementCost().compareTo(new BigDecimal("999.99")) > 0) {
            throw new IllegalArgumentException("El costo de reposición debe estar entre 0 y 999.99.");
        }
        if (obj.getRating() == null || !RATINGS.contains(obj.getRating())) {
            throw new IllegalArgumentException("Clasificación válida: G, PG, PG-13, R, NC-17.");
        }
        String extras = vacioANull(obj.getSpecialFeatures());
        if (extras != null) {
            for (String e : extras.split(",")) {
                if (!FEATURES.contains(e.trim())) {
                    throw new IllegalArgumentException("Característica no válida: '" + e.trim()
                            + "'. Use: Trailers, Commentaries, Deleted Scenes, Behind the Scenes.");
                }
            }
        }
    }

    @Override
    protected String textoBusqueda(Film obj) {
        return obj.getTitle();
    }

    @Override
    protected String mensajeEnUso() {
        return "No se puede eliminar: la película tiene reparto, categorías o copias en inventario.";
    }

    /** Sobrecarga extra: películas de un idioma. */
    public List<Film> get(Language idioma) {
        List<Film> resultado = new ArrayList<>();
        for (Film f : lista) {
            if (f.getLanguage() != null && f.getLanguage().getLanguageId() == idioma.getLanguageId()) {
                resultado.add(f);
            }
        }
        return resultado;
    }

    /** Sobrecarga extra: películas con una duración entre dos valores (minutos, inclusive). */
    public List<Film> get(int minimo, int maximo) {
        List<Film> resultado = new ArrayList<>();
        for (Film f : lista) {
            if (f.getLength() != null && f.getLength() >= minimo && f.getLength() <= maximo) {
                resultado.add(f);
            }
        }
        return resultado;
    }

    /** Películas por clasificación (G, PG, PG-13, R, NC-17). */
    public List<Film> getPorRating(String rating) {
        List<Film> resultado = new ArrayList<>();
        for (Film f : lista) {
            if (f.getRating().equalsIgnoreCase(rating)) {
                resultado.add(f);
            }
        }
        return resultado;
    }
}