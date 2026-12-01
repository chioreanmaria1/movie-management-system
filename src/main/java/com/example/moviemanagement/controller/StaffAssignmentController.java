package com.example.moviemanagement.controller;

import com.example.moviemanagement.model.StaffAssignment;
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

    public StaffAssignmentController(StaffService staffService) {
        this.staffService = staffService;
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
        staffService.saveStaffAssignment(staffAssignment);
        return "redirect:/staffassignments";
    }

    @PostMapping("/{id}/delete")
    public String deleteStaffAssignment(@PathVariable String id){
        staffService.deleteStaffAssignment(id);
        return "redirect:/staffassignments";
    }

    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        model.addAttribute("staffAssignment", staffService.findStaffAssignmentById(id));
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
        staffService.updateStaffAssignment(staffAssignment);
        return "redirect:/staffassignments";
    }
}
