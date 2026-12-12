package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Role;
import com.example.moviemanagement.model.SupportStaff;
import com.example.moviemanagement.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/supportstaff")
public class SupportStaffController {
    private final StaffService staffService;

    public SupportStaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public String findAllSupportStaff(@RequestParam(required = false) String sortBy,
                                   @RequestParam(defaultValue = "true") boolean ascending, Model model){

        if (sortBy != null && !sortBy.isBlank()) {
            try {
                model.addAttribute("supportStaff", staffService.findSupportStaffSorted(sortBy, ascending));
            } catch (BusinessException e) {
                model.addAttribute("supportStaff", staffService.findAllSupportStaff());
                model.addAttribute("sortError", e.getMessage());
            }
        } else {
            model.addAttribute("supportStaff", staffService.findAllSupportStaff());
        }
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("ascending", ascending);
        return "supportstaff/index";
    }

    @GetMapping("/new")
    public String createSupportStaff(Model model){
        model.addAttribute("supportStaff", new SupportStaff());
        model.addAttribute("roles", Role.values());
        return "supportstaff/form";
    }

    @PostMapping
    public String saveSupportStaff(@Valid @ModelAttribute SupportStaff supportStaff, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            model.addAttribute("roles", Role.values());
            return "supportstaff/form";
        }
        try {
            staffService.saveStaff(supportStaff);
        } catch (BusinessException e) {
            model.addAttribute("roles", Role.values());
            ErrorLogic.addError(bindingResult, e);
            return "supportstaff/form";
        }
        return "redirect:/supportstaff";
    }

    @PostMapping("{id}/delete")
    public String deleteSupportStaff(@PathVariable String id){
        staffService.deleteStaff(id);
        return "redirect:/supportstaff";
    }

    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        model.addAttribute("supportStaff", staffService.findStaffById(id));
        return "supportstaff/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("supportStaff", staffService.findStaffById(id));
        model.addAttribute("roles", Role.values());
        return "supportstaff/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateSupportStaff(@PathVariable String id, @Valid @ModelAttribute SupportStaff supportStaff, BindingResult bindingResult, Model model){
        supportStaff.setId(id);
        if (bindingResult.hasErrors()){
            model.addAttribute("roles", Role.values());
            return "supportstaff/edit";
        }
        try {
            staffService.updateStaff(supportStaff);
        } catch (BusinessException e) {
            model.addAttribute("roles", Role.values());
            ErrorLogic.addError(bindingResult, e);
            return "supportstaff/edit";
        }
        return "redirect:/supportstaff";
    }
}
