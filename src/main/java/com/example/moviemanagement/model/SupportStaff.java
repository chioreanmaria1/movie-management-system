package com.example.moviemanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "support_staff")
public class SupportStaff extends Staff {
    @NotNull(message = "Support staff must have a role!")
    @Enumerated(EnumType.STRING)
    private Role role;

    public SupportStaff() {}

    public SupportStaff(String id, String name, Role role) {
        super(id, name);
        this.role = role;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
