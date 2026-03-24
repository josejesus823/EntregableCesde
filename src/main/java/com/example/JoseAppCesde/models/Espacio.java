package com.example.JoseAppCesde.models;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "espacios")
public class Espacio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
    private String description;
    private String photo;
    private Integer aforo;

    public Espacio() {
    }

    public Espacio(UUID id, String name, String description, String photo, Integer aforo) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.photo = photo;
        this.aforo = aforo;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Integer getAforo() {
        return aforo;
    }

    public void setAforo(Integer aforo) {
        this.aforo = aforo;
    }
}
