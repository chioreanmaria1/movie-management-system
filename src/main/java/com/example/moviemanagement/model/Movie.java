package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie implements HasId {
    @Id
    private String id;
    @NotBlank(message = "Movie must have a title!")
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters!")
    private String title;

    @NotNull(message = "Movie must have a genre!")
    @Enumerated(EnumType.STRING)
    private Genre genre;

    private boolean isAgeRestricted;
    @Positive(message = "Duration must be positive!")
    private int durationMin;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Screening> screenings;

    public Movie(String id, String title, Genre genre, boolean ageRestricted, int durationMin, List<Screening> screenings) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.isAgeRestricted = ageRestricted;
        this.durationMin = durationMin;
        this.screenings = new ArrayList<>();
    }

    public Movie(){
        screenings = new ArrayList<>();
        isAgeRestricted = true;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(int durationMin) {
        this.durationMin = durationMin;
    }

    public List<Screening> getScreenings() {
        return screenings;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public boolean isAgeRestricted() {
        return isAgeRestricted;
    }

    public void setAgeRestricted(boolean ageRestricted) {
        isAgeRestricted = ageRestricted;
    }
}
