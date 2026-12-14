package com.example.moviemanagement.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import com.example.moviemanagement.repository.HasId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "screenings")
public class Screening implements HasId {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id",  insertable = false, updatable = false)
    @JsonIgnore
    private Hall hall;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id",  insertable = false, updatable = false)
    @JsonIgnore
    private Movie movie;

    @NotBlank(message = "Screening must have a hallId!")
    @Column(name = "hall_id", nullable = false)
    private String hallId;
    @NotBlank(message = "Screening must have a movieId!")
    @Column(name = "movie_id", nullable = false)
    private String movieId;
    @NotNull(message = "Screening must have a date!")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime date;

    @Column(name = "is_available")
    private boolean isAvailable;

    @OneToMany(mappedBy = "screening")
    @JsonIgnore
    private List<Ticket> tickets;

    @OneToMany(mappedBy = "screening")
    @JsonIgnore
    private List<StaffAssignment> assignments;

    public Screening(String id, String hallId, String movieId, LocalDateTime date, List<Ticket> tickets, List<StaffAssignment> assignments) {
        this.id = id;
        this.hallId = hallId;
        this.movieId = movieId;
        this.date = date;
        this.isAvailable = true;
        this.tickets = new ArrayList<>();
        this.assignments = new ArrayList<>();
    }

    public Screening(){
        this.isAvailable = true;
        this.tickets = new ArrayList<>();
        this.assignments= new ArrayList<>();
    }

    public void addTicket(Ticket ticket){
        tickets.add(ticket);
    }

    public void addAssignment(StaffAssignment assignment){
        assignments.add(assignment);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHallId() {
        return hallId;
    }

    public void setHallId(String hallId) {
        this.hallId = hallId;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public List<StaffAssignment> getAssignments() {
        return assignments;
    }
}