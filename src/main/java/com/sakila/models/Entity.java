package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Clase padre abstracta de todas las entidades de sakila.
 * Contiene lo que todas las tablas tienen en común.
 *
 * @author Fabian Figueroa
 * @version 1.0
 */
public abstract class Entity {

    private LocalDateTime lastUpdate;

    public Entity() {
    }

    /** Devuelve el ID (llave primaria) de la entidad. */
    public abstract int getId();

    /** Asigna el ID (llave primaria) de la entidad. */
    public abstract void setId(int id);

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }
}