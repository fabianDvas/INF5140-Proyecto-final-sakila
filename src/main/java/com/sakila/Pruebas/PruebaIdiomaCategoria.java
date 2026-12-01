package com.sakila.Pruebas;

import com.sakila.data.CategoryDataContext;
import com.sakila.data.LanguageDataContext;
import com.sakila.models.Category;
import com.sakila.models.Language;

public class PruebaIdiomaCategoria {
    public static void main(String[] args) {
        probarIdiomas();
        System.out.println();
        probarCategorias();
    }

    static void probarIdiomas() {
        System.out.println("=== IDIOMAS ===");
        LanguageDataContext gestor = new LanguageDataContext();
        System.out.println("Total: " + gestor.get().size());
        System.out.println("Idioma #1: " + gestor.get(1));
        System.out.println("Buscar 'ita': " + gestor.get("ita"));

        Language nuevo = new Language();
        nuevo.setName("Dominicano");
        gestor.post(nuevo);
        System.out.println("Creado: " + nuevo);

        nuevo.setName("Criollo");
        gestor.put(nuevo);
        System.out.println("Actualizado: " + gestor.get(nuevo.getId()));

        System.out.println("Eliminado: " + gestor.delete(nuevo.getId()));
        System.out.println("Total final: " + gestor.get().size());

        try {
            gestor.delete(1);
        } catch (RuntimeException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }

        try {
            Language largo = new Language();
            largo.setName("Un nombre de idioma demasiado largo");
            gestor.post(largo);
        } catch (IllegalArgumentException e) {
            System.out.println("Validación esperada: " + e.getMessage());
        }
    }

    static void probarCategorias() {
        System.out.println("=== CATEGORÍAS ===");
        CategoryDataContext gestor = new CategoryDataContext();
        System.out.println("Total: " + gestor.get().size());
        System.out.println("Categoría #1: " + gestor.get(1));
        System.out.println("Buscar 'com': " + gestor.get("com"));

        Category nueva = new Category();
        nueva.setName("Merengue");
        gestor.post(nueva);
        System.out.println("Creada: " + nueva);

        nueva.setName("Bachata");
        gestor.put(nueva);
        System.out.println("Actualizada: " + gestor.get(nueva.getId()));

        System.out.println("Eliminada: " + gestor.delete(nueva.getId()));
        System.out.println("Total final: " + gestor.get().size());

        try {
            gestor.delete(1);
        } catch (RuntimeException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }

        try {
            gestor.post(new Category());
        } catch (IllegalArgumentException e) {
            System.out.println("Validación esperada: " + e.getMessage());
        }
    }
}