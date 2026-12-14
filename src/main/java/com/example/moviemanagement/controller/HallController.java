package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Theatre;
import com.example.moviemanagement.service.CinemaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/halls")
public class HallController {
    private final CinemaService service;

    public HallController(CinemaService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllHalls(Model model,@RequestParam(required = false) String name,@RequestParam(required = false) Integer minCapacity,@RequestParam(required = false) Integer maxCapacity, @RequestParam(required = false)String sortField, @RequestParam(required = false) String theatreId, @RequestParam(required = false) String sortType){
        List<Hall> halls = service.findAllFilteredSortedHalls(name, minCapacity, maxCapacity, sortField, sortType, theatreId);
        Map<String, Theatre> theatresByHallId = new HashMap<>();

        for(Hall hall: halls){
            if(hall == null){
                continue;
            }
            Theatre theatre = service.findTheatreById(hall.getTheatreId());
            if(theatre!=null){
                theatresByHallId.put(hall.getId(), theatre);
            }
        }
        model.addAttribute("halls", halls);
        model.addAttribute("theatres", service.findAllTheatres());
        model.addAttribute("theatresByHallId", theatresByHallId);
        model.addAttribute("name", name);
        model.addAttribute("minCapacity", minCapacity);
        model.addAttribute("maxCapacity", maxCapacity);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortType", sortType);
        return "hall/index";
    }

    @GetMapping("/new")
    public String createHall(Model model){
        List<Theatre> theatres = service.findAllTheatres();
        model.addAttribute("hall", new Hall());
        model.addAttribute("theatres", theatres);
        return "hall/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Hall hall, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            model.addAttribute("theatres", service.findAllTheatres());
            return "hall/form";
        }
        try {
            service.saveHall(hall);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "hall/form";
        }
        return "redirect:/halls";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id){
        service.deleteHall(id);
        return "redirect:/halls";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model){
        Hall hall = service.findHallById(id);
        List<Theatre> theatres = service.findAllTheatres();
        model.addAttribute("hall", hall);
        model.addAttribute("theatres", theatres);
        return "hall/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateHalls(@PathVariable String id, @Valid @ModelAttribute Hall hall, BindingResult bindingResult, Model model){
        hall.setId(id);
        if (bindingResult.hasErrors()){
            model.addAttribute("theatres", service.findAllTheatres());
            return "hall/edit";
        }
        try {
            Hall originalHall = service.findHallById(id);
            if (originalHall == null) {
                throw BusinessException.getException("Hall with id " + id + " does not exist!");
            }
            service.updateHall(hall);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            model.addAttribute("theatres", service.findAllTheatres());
            return "hall/edit";
        }
        return "redirect:/halls";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model){
        Hall hall = service.findHallById(id);
        Theatre theatre = service.findTheatreById(hall.getTheatreId());
        model.addAttribute("hall", hall);
        model.addAttribute("seats", service.findSeatsByHallId(id));
        model.addAttribute("screenings", service.findScreeningsByHallId(id));
        model.addAttribute("theatre", theatre);
        model.addAttribute("movies", service.findAllMovies());
        return "hall/details";
    }
}