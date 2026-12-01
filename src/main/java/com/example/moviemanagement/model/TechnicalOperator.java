package com.example.moviemanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "technical_operators")
public class TechnicalOperator extends Staff {
    @NotNull(message = "Technical operator must have a specialization!")
    @Enumerated(EnumType.STRING)
    private Specialization specialization;

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public TechnicalOperator() {}

    public TechnicalOperator(String id, String name, Specialization specialization) {
        super(id, name);
        this.specialization = specialization;
    }
}