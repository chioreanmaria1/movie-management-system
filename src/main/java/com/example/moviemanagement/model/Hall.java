package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "halls")
public class Hall implements HasId {
    @Id
    private String id;
    private String name;
    private String theatreId;
    private int capacity;
    private boolean isAvailable;

    @Transient
    private List<Seat> seats;

    @Transient
    private List<Screening> screenings;

    public Hall(String id, String name, String theatreId, int capacity, boolean available) {
        this.id = id;
        this.name = name;
        this.theatreId = theatreId;
        this.capacity = capacity;
        this.isAvailable = available;
        this.seats = new ArrayList<>();
        this.screenings = new ArrayList<>();
    }

    public Hall(){
        this.isAvailable = true;
        this.seats = new ArrayList<>();
        this.screenings = new ArrayList<>();
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public void addSeat(Seat seat){
        seats.add(seat);
    }

    public void addScreening(Screening screening){
        screenings.add(screening);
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

    public String getTheatreId() {
        return theatreId;
    }

    public void setTheatreId(String theatreId) {
        this.theatreId = theatreId;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public List<Screening> getScreenings() {
        return screenings;
    }
}
