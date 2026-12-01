package com.sakila.reports;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Resultado de un reporte: un título, los nombres de las columnas y las filas (todo como texto).
 * Sabe mostrarse en pantalla y exportarse a CSV o JSON.
 *
 * @param titulo   nombre del reporte
 * @param columnas encabezados de las columnas
 * @param filas    filas de datos (cada fila tiene tantas celdas como columnas)
 * @author Fabian Figueroa
 * @version 1.0
 * @since 2026
 */
public record Reporte(String titulo, List<String> columnas, List<List<String>> filas) {

    /**
     * Muestra el reporte en consola.
     *
     * @param max máximo de filas a mostrar (la exportación siempre incluye todas)
     */
    public void imprimir(int max) {
        System.out.println("\n== " + titulo + " ==");
        System.out.println(String.join(" | ", columnas));
        for (int i = 0; i < Math.min(max, filas.size()); i++) {
            System.out.println(String.join(" | ", filas.get(i)));
        }
        System.out.println("(" + filas.size() + " filas)");
    }

    /**
     * Convierte el reporte a CSV: una línea por fila, celdas entre comillas separadas por comas.
     *
     * @return el texto CSV
     */
    public String aCsv() {
        StringBuilder sb = new StringBuilder(lineaCsv(columnas)).append("\n");
        for (List<String> fila : filas) {
            sb.append(lineaCsv(fila)).append("\n");
        }
        return sb.toString();
    }

    /**
     * Convierte el reporte a JSON: una lista de objetos, uno por fila, con el nombre de columna como clave.
     *
     * @return el texto JSON
     */
    public String aJson() {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < filas.size(); i++) {
            sb.append("  {");
            for (int j = 0; j < columnas.size(); j++) {
                sb.append(j > 0 ? ", " : "")
                        .append("\"").append(escapar(columnas.get(j))).append("\": \"")
                        .append(escapar(filas.get(i).get(j))).append("\"");
            }
            sb.append(i < filas.size() - 1 ? "},\n" : "}\n");
        }
        return sb.append("]\n").toString();
    }

    /**
     * Guarda el reporte en la carpeta {@code reportes} (se crea si no existe).
     *
     * @param formato "csv" o "json"
     * @return la ruta del archivo creado
     * @throws IOException si no se puede escribir el archivo
     */
    public Path guardar(String formato) throws IOException {
        Path carpeta = Path.of("reportes");
        Files.createDirectories(carpeta);
        String sinTildes = Normalizer.normalize(titulo, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String nombre = sinTildes.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        Path archivo = carpeta.resolve(nombre + "." + formato);
        // El \uFEFF al inicio del CSV hace que Excel muestre bien las tildes.
        Files.writeString(archivo, formato.equals("csv") ? "\uFEFF" + aCsv() : aJson());
        return archivo;
    }

    /** Une las celdas de una línea CSV, poniendo cada una entre comillas. */
    private static String lineaCsv(List<String> celdas) {
        return celdas.stream().map(c -> "\"" + c.replace("\"", "\"\"") + "\"").collect(Collectors.joining(","));
    }

    /** Escapa las barras, comillas y saltos de línea para poder ponerlos dentro de un texto JSON. */
    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}