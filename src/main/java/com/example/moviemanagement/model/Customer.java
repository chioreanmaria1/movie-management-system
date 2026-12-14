package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer implements HasId {
    @Id
    private String id;
    @NotBlank(message = "Customer must have a name!")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters!")
    private String name;
    @NotNull(message = "Birth date can't be empty!")
    @Past(message = "Birth date has to be in the past!")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    @OneToMany(mappedBy = "customer")
    @JsonIgnore
    private List<Ticket> ticketList;

    public Customer(String id, String name, LocalDate birthYear) {
        this.id = id;
        this.name = name;
        this.birthDate = birthYear;
        this.ticketList = new ArrayList<>();
    }

    public Customer() {
        ticketList = new ArrayList<>();
    }

    public void addTicket(Ticket ticket) {
        this.ticketList.add(ticket);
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

    public List<Ticket> getTicketList() {
        return ticketList;
    }

    public void setTicketList(List<Ticket> ticketList) {
        this.ticketList = ticketList;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public boolean canWatch(Movie movie) {
        Period period = Period.between(this.birthDate, LocalDate.now());
        if (movie.isAgeRestricted() && period.getYears() < 18) {
            return false;
        }
        return true;
    }
}