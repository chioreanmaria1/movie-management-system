package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "halls")
public class Hall implements HasId {
    @Id
    private String id;
    @NotBlank(message = "Hall must have a name!")
    @Size(min = 2, max = 100, message = "Hall name must be between 2 and 100 characters!")
    private String name;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theatre_id", insertable = false, updatable = false)
    @JsonIgnore
    private Theatre theatre;

    @NotBlank(message = "Hall must have a theatreId!")
    @Column(name = "theatre_id", nullable = false)
    private String theatreId;
    @Positive(message = "Capacity must be positive!")
    @Max(value = 400, message = "Capacity cannot exceed 400!")
    private int capacity;
    @Column(name = "is_available")
    private boolean isAvailable;

    @OneToMany(mappedBy = "hall", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Seat> seats;

    @OneToMany(mappedBy = "hall", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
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