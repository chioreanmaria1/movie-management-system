package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie implements HasId {
    @Id
    private String id;
    private String title;

    @Enumerated(EnumType.STRING)
    private Genre genre;

    private boolean isAgeRestricted;
    private int durationMin;

    @Transient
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
