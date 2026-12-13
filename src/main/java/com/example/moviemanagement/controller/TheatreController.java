package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Theatre;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import com.example.moviemanagement.service.CinemaService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/theatres")
public class TheatreController {
    private final CinemaService service;

    public TheatreController(CinemaService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllTheatres(Model model,
                                  @RequestParam(value = "sortField", required = false) String sortField,
                                  @RequestParam(value = "sortType", required = false) String sortType,
                                  @RequestParam(required = false) String name,
                                  @RequestParam(required = false) String city){
        List<Theatre> theatres;
        String usedField = null;
        String usedSortType = null;
        boolean hasFilter = (name != null && !name.isBlank())
                || (city != null && !city.isBlank());
        boolean hasSort = sortField != null && !sortField.isBlank();

        if (hasFilter && hasSort) {
            theatres = service.findAllFilterdSortedTheatres(name,city,sortField,sortType);
        } else if (hasFilter) {
            theatres = service.findFilteredTheatres(name, city);
        } else if (hasSort) {
            theatres = service.findAllTheatresSorted(sortField, sortType);
        } else {
            theatres = service.findAllTheatres();
        }

        model.addAttribute("theatres", theatres);
        model.addAttribute("name", name);
        model.addAttribute("city", city);
        model.addAttribute("sortBy", sortField);
        model.addAttribute("sortType", sortType);
        return "theatre/index";
    }

    @GetMapping("/new")
    public String createTheatre(Model model){
        model.addAttribute("theatre", new Theatre());
        return "theatre/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Theatre theatre, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "theatre/form";
        }
        try {
            service.saveTheatre(theatre);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "theatre/form";
        }
        return "redirect:/theatres";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id){
        service.deleteTheatre(id);
        return "redirect:/theatres";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model){
        Theatre theatre = service.findTheatreById(id);
        model.addAttribute("theatre", theatre);
        return "theatre/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTheatre(@PathVariable String id, @Valid @ModelAttribute Theatre theatre, BindingResult bindingResult){
        theatre.setId(id);
        if (bindingResult.hasErrors()){
            return "theatre/edit";
        }
        try {
            service.updateTheatre(theatre);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "theatre/edit";
        }
        return "redirect:/theatres";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model){
        Theatre theatre = service.findTheatreById(id);
        model.addAttribute("theatre", theatre);
        model.addAttribute("halls", service.findHallsByTheatreId(id));
        return "theatre/details";
    }
}