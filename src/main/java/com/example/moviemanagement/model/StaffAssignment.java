package com.example.moviemanagement.model;

import com.example.moviemanagement.repository.HasId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "staff_assignments")
public class StaffAssignment implements HasId {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screening_id", insertable = false, updatable = false)
    @JsonIgnore
    private Screening screening;

    @NotBlank(message = "Staff assignment must have a screeningId!")
    @Column(name = "screening_id", nullable = false)
    private String screeningId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", insertable = false, updatable = false)
    @JsonIgnore
    private Staff staff;

    @NotBlank(message = "Staff assignment must have a staffId!")
    @Column(name = "staff_id", nullable = false)
    private String staffId;

    public StaffAssignment() {}

    public StaffAssignment(String id, String screeningId, String staffId) {
        this.id = id;
        this.screeningId = screeningId;
        this.staffId = staffId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getScreeningId() {
        return screeningId;
    }

    public void setScreeningId(String screeningId) {
        this.screeningId = screeningId;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public void setScreening(Screening screening) {
        this.screening = screening;
    }

    public Screening getScreening() {
        return this.screening;
    }

    public Staff getStaff() {
        return this.staff;
    }


}

