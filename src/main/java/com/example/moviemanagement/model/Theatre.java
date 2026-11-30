package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "theatres")
public class Theatre implements HasId {
    @Id
    private String id;
    private String name;
    private String city;
    private boolean isAvailable;

    @Transient
    private List<Hall> halls;

    public Theatre(String id, String name, String city, boolean available) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.isAvailable = available;
        this.halls = new ArrayList<>();
    }

    public Theatre(){
        this.isAvailable = true;
        this.halls = new ArrayList<>();
    }

    public void addHall(Hall hall){
        halls.add(hall);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<Hall> getHalls() {
        return halls;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}