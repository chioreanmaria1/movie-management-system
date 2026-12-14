package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/staffassignments")
public class StaffAssignmentController {
    private final StaffService staffService;
    private final CinemaService cinemaService;

    public StaffAssignmentController(StaffService staffService, CinemaService cinemaService) {
        this.staffService = staffService;
        this.cinemaService = cinemaService;
    }

    @GetMapping
    public String findAllStaffAssignments(
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = false) String hallId,
            @RequestParam(required = false) LocalDate screeningDate,
            @RequestParam(required = false) LocalTime screeningTime,
            @RequestParam(required = false) String staffName,
            Model model) {

        List<StaffAssignment> staffAssignments;
        boolean hasFilter = (hallId != null && !hallId.isBlank())
                || screeningDate != null
                || screeningTime != null
                || (staffName != null && !staffName.isBlank());
        boolean hasSort = sortBy != null && !sortBy.isBlank();

        if (hasFilter && hasSort) {
            try {
                staffAssignments = staffService.findFilteredSortedStaffAssignments(
                        hallId, screeningDate, screeningTime, staffName, sortBy, ascending
                );
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
                staffAssignments = staffService.findFilteredStaffAssignments(
                        hallId, screeningDate, screeningTime, staffName
                );
            }
        } else if (hasFilter) {
            staffAssignments = staffService.findFilteredStaffAssignments(
                    hallId, screeningDate, screeningTime, staffName
            );
        } else if (hasSort) {
            try {
                staffAssignments = staffService.findStaffAssignmentsSorted(sortBy, ascending);
            } catch (BusinessException e) {
                staffAssignments = staffService.findAllStaffAssignments();
                model.addAttribute("sortError", e.getMessage());
            }
        } else {
            staffAssignments = staffService.findAllStaffAssignments();
        }

        Map<String, Screening> screeningsByAssignmentId = new HashMap<>();
        Map<String, Movie> moviesByAssignmentId = new HashMap<>();
        Map<String, Hall> hallsByAssignmentId = new HashMap<>();
        Map<String, Staff> staffByAssignmentId = new HashMap<>();
        Map<String, String> staffTypesByAssignmentId = new HashMap<>();

        Map<String, Staff> allStaffById = new HashMap<>();
        Map<String, String> allStaffTypesById = new HashMap<>();
        for (Staff s : staffService.findAllSupportStaff()) {
            if (s != null && s.getId() != null) {
                allStaffById.put(s.getId(), s);
                allStaffTypesById.put(s.getId(), "Support Staff");
            }
        }
        for (Staff s : staffService.findAllTechnicalOperators()) {
            if (s != null && s.getId() != null) {
                allStaffById.put(s.getId(), s);
                allStaffTypesById.put(s.getId(), "Technical Operator");
            }
        }

        for (StaffAssignment assignment : staffAssignments) {
            if (assignment == null) {
                continue;
            }
            Screening screening = cinemaService.findScreeningById(assignment.getScreeningId());
            if (screening != null) {
                screeningsByAssignmentId.put(assignment.getId(), screening);
                Movie movie = cinemaService.findMovieById(screening.getMovieId());
                if (movie != null) {
                    moviesByAssignmentId.put(assignment.getId(), movie);
                }
                Hall hall = cinemaService.findHallById(screening.getHallId());
                if (hall != null) {
                    hallsByAssignmentId.put(assignment.getId(), hall);
                }
            }
            Staff staff = allStaffById.get(assignment.getStaffId());
            if (staff != null) {
                staffByAssignmentId.put(assignment.getId(), staff);
                staffTypesByAssignmentId.put(assignment.getId(), allStaffTypesById.get(staff.getId()));
            }
        }

        model.addAttribute("staffAssignments", staffAssignments);
        model.addAttribute("screeningsByAssignmentId", screeningsByAssignmentId);
        model.addAttribute("moviesByAssignmentId", moviesByAssignmentId);
        model.addAttribute("hallsByAssignmentId", hallsByAssignmentId);
        model.addAttribute("staffByAssignmentId", staffByAssignmentId);
        model.addAttribute("staffTypesByAssignmentId", staffTypesByAssignmentId);
        List<Hall> halls = cinemaService.findAllHalls();
        Map<String, Theatre> theatresById = new HashMap<>();
        for (Theatre theatre : cinemaService.findAllTheatres()) {
            if (theatre != null && theatre.getId() != null) {
                theatresById.put(theatre.getId(), theatre);
            }
        }
        model.addAttribute("halls", halls);
        model.addAttribute("theatresById", theatresById);
        model.addAttribute("hallId", hallId);
        model.addAttribute("screeningDate", screeningDate);
        model.addAttribute("screeningTime", screeningTime);
        model.addAttribute("staffName", staffName);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("ascending", ascending);
        return "staffassignment/index";
    }

    //adding all objects to the model for the create form
    private void populateFormModel(Model model, StaffAssignment staffAssignment) {
        List<Screening> screenings = new ArrayList<>(cinemaService.findAllScreenings().stream()
                .filter(screening -> screening != null && screening.isAvailable())
                .toList());
        if (staffAssignment != null && staffAssignment.getScreeningId() != null
                && !staffAssignment.getScreeningId().isBlank()
                && screenings.stream().noneMatch(screening ->
                        staffAssignment.getScreeningId().equals(screening.getId()))) {
            Screening currentScreening = cinemaService.findScreeningById(staffAssignment.getScreeningId());
            if (currentScreening != null) {
                screenings.add(currentScreening);
            }
        }
        Map<String, Movie> moviesByScreeningId = new HashMap<>();
        Map<String, Hall> hallsByScreeningId = new HashMap<>();

        for (Screening screening : screenings) {
            if (screening == null) {
                continue;
            }
            Movie movie = cinemaService.findMovieById(screening.getMovieId());
            if (movie != null) {
                moviesByScreeningId.put(screening.getId(), movie);
            }
            Hall hall = cinemaService.findHallById(screening.getHallId());
            if (hall != null) {
                hallsByScreeningId.put(screening.getId(), hall);
            }
        }

        List<Staff> staffList = new ArrayList<>();
        Map<String, String> staffTypesById = new HashMap<>();
        for (Staff s: staffService.findAllStaff()){
            if (s != null) {
                staffList.add(s);
                if (s instanceof SupportStaff) {
                    staffTypesById.put(s.getId(), "Support Staff");
                } else if (s instanceof TechnicalOperator) {
                    staffTypesById.put(s.getId(), "Technical Operator");
                }
            }
        }

        model.addAttribute("screenings", screenings);
        model.addAttribute("moviesByScreeningId", moviesByScreeningId);
        model.addAttribute("hallsByScreeningId", hallsByScreeningId);
        model.addAttribute("staffList", staffList);
        model.addAttribute("staffTypesById", staffTypesById);
    }



    @GetMapping("/new")
    public String createStaffAssignment(Model model){
        StaffAssignment staffAssignment = new StaffAssignment();
        model.addAttribute("staffAssignment", staffAssignment);
        populateFormModel(model, staffAssignment);
        return "staffassignment/form";
    }

    @PostMapping
    public String saveStaffAssignment(@Valid @ModelAttribute StaffAssignment staffAssignment, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            populateFormModel(model, staffAssignment);
            return "staffassignment/form";
        }
        try {
            staffService.saveStaffAssignment(staffAssignment);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, staffAssignment);
            return "staffassignment/form";
        }
        return "redirect:/staffassignments";
    }

    @PostMapping("/{id}/delete")
    public String deleteStaffAssignment(@PathVariable String id){
        staffService.deleteStaffAssignment(id);
        return "redirect:/staffassignments";
    }

    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        StaffAssignment staffAssignment = staffService.findStaffAssignmentById(id);
        Screening screening = cinemaService.findScreeningById(staffAssignment.getScreeningId());
        model.addAttribute("staffAssignment", staffService.findStaffAssignmentById(id));
        model.addAttribute("screening", screening);
        model.addAttribute("supportStaffList", staffService.findAllSupportStaff()); // verifică numele metodei tale
        model.addAttribute("technicalStaffList", staffService.findAllTechnicalOperators()); // verifică numele metodei tale
        return "staffassignment/details";
    }

    //adding all objects to the model for the edit form
    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        StaffAssignment staffAssignment = staffService.findStaffAssignmentById(id);
        model.addAttribute("staffAssignment", staffAssignment);
        populateFormModel(model, staffAssignment);
        return "staffassignment/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateStaffAssignment(@PathVariable String id, @Valid @ModelAttribute StaffAssignment staffAssignment, BindingResult bindingResult, Model model){
        staffAssignment.setId(id);
        if (bindingResult.hasErrors()){
            populateFormModel(model, staffAssignment);
            return "staffassignment/edit";
        }
        try {
            staffService.updateStaffAssignment(staffAssignment);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, staffAssignment);
            return "staffassignment/edit";
        }
        return "redirect:/staffassignments";
    }

}
