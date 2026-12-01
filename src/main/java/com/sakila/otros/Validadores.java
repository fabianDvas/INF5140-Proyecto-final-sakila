package com.sakila.otros;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Validaciones con expresiones regulares: fechas, correo, teléfono, cédula, SSN y otros.
 *
 * @author Fabian Figueroa
 * @version 2.0
 * @since 2026
 */
public final class Validadores {

    /** Fecha ISO: yyyy-MM-dd. */
    public static final Pattern FECHA =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$");

    /** Fecha con hora opcional: yyyy-MM-dd, yyyy-MM-dd HH:mm o yyyy-MM-dd HH:mm:ss (admite 'T'). */
    public static final Pattern FECHA_HORA =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])"
                    + "([ T]([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?)?$");

    /** Correo electrónico: texto@dominio.ext */
    public static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Teléfono: dígitos con prefijo +, espacios, paréntesis, puntos o guiones (6 a 20 caracteres). */
    public static final Pattern TELEFONO = Pattern.compile("^\\+?[0-9][0-9 ()\\-.]{5,19}$");

    /** Cédula dominicana: 000-0000000-0 (los guiones son opcionales). */
    public static final Pattern CEDULA = Pattern.compile("^\\d{3}-?\\d{7}-?\\d$");

    /** Número de seguro social de EE. UU.: 000-00-0000 (sin áreas 000, 666 ni 9xx; guiones opcionales). */
    public static final Pattern SSN =
            Pattern.compile("^(?!000|666|9\\d\\d)\\d{3}-?(?!00)\\d{2}-?(?!0000)\\d{4}$");

    /** Código postal genérico: hasta 10 letras, números, espacios o guiones. */
    public static final Pattern CODIGO_POSTAL = Pattern.compile("^[A-Za-z0-9\\- ]{1,10}$");

    /** Nombre de usuario: 3 a 16 caracteres entre letras, números, punto, guion y guion bajo. */
    public static final Pattern USUARIO = Pattern.compile("^[A-Za-z0-9_.-]{3,16}$");

    /** Hash SHA-1 en hexadecimal: exactamente 40 caracteres. */
    public static final Pattern SHA1 = Pattern.compile("^[0-9a-fA-F]{40}$");

    /** Clasificación de película permitida por la base de datos. */
    public static final Pattern RATING = Pattern.compile("^(G|PG|PG-13|R|NC-17)$");

    /** Año de estreno (1900 a 2099). */
    public static final Pattern ANIO = Pattern.compile("^(19|20)\\d{2}$");

    private Validadores() {
    }

    /**
     * Comprueba si el texto completo cumple el patrón.
     *
     * @param patron expresión regular
     * @param texto  texto a evaluar
     * @return {@code true} si coincide; {@code false} si no coincide o el texto es nulo
     */
    public static boolean coincide(Pattern patron, String texto) {
        return texto != null && patron.matcher(texto.trim()).matches();
    }

    /**
     * Exige que el texto cumpla el patrón.
     *
     * @param patron  expresión regular
     * @param texto   texto a evaluar
     * @param mensaje mensaje del error si no cumple
     * @throws IllegalArgumentException si el texto no cumple el patrón
     */
    public static void exigir(Pattern patron, String texto, String mensaje) {
        if (!coincide(patron, texto)) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    /**
     * Convierte un texto de fecha (con o sin hora) a {@link LocalDateTime}.
     *
     * @param texto fecha con formato yyyy-MM-dd[ HH:mm[:ss]]
     * @return la fecha y hora (medianoche si no trae hora)
     * @throws IllegalArgumentException si el formato es inválido o la fecha no existe
     */
    public static LocalDateTime parsearFechaHora(String texto) {
        String t = (texto == null) ? "" : texto.trim();
        exigir(FECHA_HORA, t, "Fecha inválida. Use yyyy-MM-dd o yyyy-MM-dd HH:mm[:ss].");
        try {
            if (FECHA.matcher(t).matches()) {
                return LocalDate.parse(t).atStartOfDay();
            }
            String iso = t.replace(' ', 'T');
            if (iso.length() == 16) {
                iso += ":00";
            }
            return LocalDateTime.parse(iso);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Esa fecha no existe en el calendario: " + t);
        }
    }

    /**
     * Valida el texto de un campo del modelo según su nombre (email, phone, rentalDate...).
     * Los campos sin regla propia no se validan aquí.
     *
     * @param nombreCampo nombre del campo en camelCase
     * @param texto       valor escrito por el usuario
     * @throws IllegalArgumentException si el valor no cumple el formato esperado
     */
    public static void validarCampo(String nombreCampo, String texto) {
        switch (nombreCampo) {
            case "email" -> exigir(EMAIL, texto, "Correo inválido (ej.: nombre@dominio.com).");
            case "phone" -> exigir(TELEFONO, texto, "Teléfono inválido (ej.: 809-555-1234 o +18095551234).");
            case "postalCode" -> exigir(CODIGO_POSTAL, texto, "Código postal inválido (máximo 10 caracteres).");
            case "username" -> exigir(USUARIO, texto, "Usuario inválido: 3 a 16 caracteres (letras, números, _ . -).");
            case "rating" -> exigir(RATING, texto, "Clasificación válida: G, PG, PG-13, R, NC-17.");
            case "releaseYear" -> exigir(ANIO, texto, "Año inválido (1900 a 2099).");
            default -> {
                if (nombreCampo.endsWith("Date")) {
                    parsearFechaHora(texto);
                }
            }
        }
    }
}