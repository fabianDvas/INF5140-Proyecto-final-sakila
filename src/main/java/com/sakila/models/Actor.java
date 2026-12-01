package com.sakila.models;

/**
 * Representa una fila de la tabla actor.
 *
 * @author Fabian Fabian
 * @version 1.0
 */
public class Actor extends Entity {

    private int actorId;
    private String firstName;
    private String lastName;

    public Actor() {
    }

    public Actor(int actorId, String firstName, String lastName) {
        this.actorId = actorId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getActorId() {
        return actorId;
    }

    public void setActorId(int actorId) {
        this.actorId = actorId;
    }

    @Override
    public int getId() {
        return actorId;
    }

    @Override
    public void setId(int id) {
        this.actorId = id;
    }

    @Override
    public String toString() {
        return actorId + " - " + firstName + " " + lastName;
    }
}