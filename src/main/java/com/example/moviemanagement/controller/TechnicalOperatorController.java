package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Staff;
import com.example.moviemanagement.model.Specialization;
import com.example.moviemanagement.model.TechnicalOperator;
import com.example.moviemanagement.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/technicaloperators")
public class TechnicalOperatorController {
    private final StaffService staffService;

    public TechnicalOperatorController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public String findAllTechnicalOperators(@RequestParam(required = false) String sortBy,
                                           @RequestParam(defaultValue = "true") boolean ascending,
                                           @RequestParam(required = false) String name,
                                           @RequestParam(required = false) Specialization specialization,
                                           Model model){
        boolean hasFilter = (name != null && !name.isBlank()) || specialization != null;
        boolean hasSort = sortBy != null && !sortBy.isBlank();
        List<? extends Staff> technicalOperators;

        if (hasFilter && hasSort) {
            try {
                technicalOperators = staffService.findFilteredSortedTechnicalOperators(
                        name, specialization, sortBy, ascending
                );
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
                technicalOperators = staffService.findFilteredTechnicalOperators(name, specialization);
            }
        } else if (hasFilter) {
            technicalOperators = staffService.findFilteredTechnicalOperators(name, specialization);
        } else if (hasSort) {
            try {
                technicalOperators = staffService.findTechnicalOperatorsSorted(sortBy, ascending);
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
                technicalOperators = staffService.findAllTechnicalOperators();
            }
        } else {
            technicalOperators = staffService.findAllTechnicalOperators();
        }
        model.addAttribute("technicalOperators", technicalOperators);
        model.addAttribute("specializations", Specialization.values());
        model.addAttribute("name", name);
        model.addAttribute("specialization", specialization);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("ascending", ascending);
        return "technicaloperator/index";
    }

    @GetMapping("/new")
    public String createTechnicalOperator(Model model){
        model.addAttribute("technicalOperator", new TechnicalOperator());
        model.addAttribute("specializations", Specialization.values());
        return "technicaloperator/form";
    }

    @PostMapping
    public String saveTechnicalOperator(@Valid @ModelAttribute TechnicalOperator technicalOperator, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            model.addAttribute("specializations", Specialization.values());
            return "technicaloperator/form";
        }
        try {
            staffService.saveStaff(technicalOperator);
        } catch (BusinessException e) {
            model.addAttribute("specializations", Specialization.values());
            ErrorLogic.addError(bindingResult, e);
            return "technicaloperator/form";
        }
        return "redirect:/technicaloperators";
    }

    @PostMapping("{id}/delete")
    public String deleteTechnicalOperator(@PathVariable String id){
        staffService.deleteStaff(id);
        return "redirect:/technicaloperators";
    }

    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        model.addAttribute("technicalOperator", staffService.findStaffById(id));
        return "technicaloperator/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("technicalOperator", staffService.findStaffById(id));
        model.addAttribute("specializations", Specialization.values());
        return "technicaloperator/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTechnicalOperator(@PathVariable String id, @Valid @ModelAttribute TechnicalOperator technicalOperator, BindingResult bindingResult, Model model){
        technicalOperator.setId(id);
        if (bindingResult.hasErrors()){
            model.addAttribute("specializations", Specialization.values());
            return "technicaloperator/edit";
        }
        try {
            staffService.updateStaff(technicalOperator);
        } catch (BusinessException e) {
            model.addAttribute("specializations", Specialization.values());
            ErrorLogic.addError(bindingResult, e);
            return "technicaloperator/edit";
        }
        return "redirect:/technicaloperators";
    }

}
