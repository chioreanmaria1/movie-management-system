package com.example.moviemanagement.controller;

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
    public String findAllSupportStaff(Model model){
        model.addAttribute("supportStaff", staffService.findAllSupportStaff());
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
        staffService.saveStaff(supportStaff);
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
        staffService.updateStaff(supportStaff);
        return "redirect:/supportstaff";
    }
}
