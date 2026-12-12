package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Specialization;
import com.example.moviemanagement.model.TechnicalOperator;
import com.example.moviemanagement.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/technicaloperators")
public class TechnicalOperatorController {
    private final StaffService staffService;

    public TechnicalOperatorController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public String findAllTechnicalOperators(@RequestParam(required = false) String sortBy,
                                           @RequestParam(defaultValue = "true") boolean ascending, Model model){
        if (sortBy != null && !sortBy.isBlank()) {
            try {
                model.addAttribute("technicalOperators", staffService.findTechnicalOperatorsSorted(sortBy, ascending));
            } catch (BusinessException e) {
                model.addAttribute("technicalOperators", staffService.findAllTechnicalOperators());
                model.addAttribute("sortError", e.getMessage());
            }
        } else {
            model.addAttribute("technicalOperators", staffService.findAllTechnicalOperators());
        }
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
