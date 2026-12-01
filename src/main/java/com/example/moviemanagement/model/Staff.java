package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "staff")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Staff implements HasId {
    @Id
    private String id;
    @NotBlank(message = "Staff must have a name!")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters!")
    private String name;

    public Staff(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public Staff() {}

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
}
