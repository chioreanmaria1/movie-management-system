package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Screening;
import com.example.moviemanagement.model.Staff;
import com.example.moviemanagement.model.StaffAssignment;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
    public String findAllStaffAssignments(Model model){
        model.addAttribute("staffAssignments", staffService.findAllStaffAssignments());
        return "staffassignment/index";
    }

    @GetMapping("/new")
    public String createStaffAssignment(Model model){
        model.addAttribute("staffAssignment", new StaffAssignment());
        return "staffassignment/form";
    }

    @PostMapping
    public String saveStaffAssignment(@Valid @ModelAttribute StaffAssignment staffAssignment, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "staffassignment/form";
        }
        try {
            staffService.saveStaffAssignment(staffAssignment);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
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

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("staffAssignment", staffService.findStaffAssignmentById(id));
        return "staffassignment/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateStaffAssignment(@PathVariable String id, @Valid @ModelAttribute StaffAssignment staffAssignment, BindingResult bindingResult){
        staffAssignment.setId(id);
        if (bindingResult.hasErrors()){
            return "staffassignment/edit";
        }
        try {
            staffService.updateStaffAssignment(staffAssignment);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "staffassignment/edit";
        }
        return "redirect:/staffassignments";
    }
}
