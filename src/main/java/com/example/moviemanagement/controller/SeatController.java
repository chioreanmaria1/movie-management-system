package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Seat;
import com.example.moviemanagement.model.Theatre;
import com.example.moviemanagement.service.CinemaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/seats")
public class SeatController {
    private final CinemaService service;

    public SeatController(CinemaService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllSeats(Model model, @RequestParam(required = false) String hallId,
                               @RequestParam(required = false) String row,
                               @RequestParam(required = false) String column,
                               @RequestParam(required = false) String sortField,
                               @RequestParam(required = false) String sortType){
        List<Seat> seats = service.findAllFilteredSortedSeats(hallId, row, column, sortField, sortType);
        Map<String, Hall> hallsBySeatId = new HashMap<>();
        for(Seat seat: seats){
            if(seat == null){
                continue;
            }
            Hall hall = service.findHallById(seat.getHallId());
            if(hall!=null){
                hallsBySeatId.put(seat.getId(), hall);
            }
        }
        model.addAttribute("seats", seats);
        model.addAttribute("hallsBySeatId", hallsBySeatId);
        model.addAttribute("halls", service.findAllHalls());
        model.addAttribute("hallId", hallId);
        model.addAttribute("row", row);
        model.addAttribute("column", column);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortType", sortType);
        return "seat/index";
    }

    private void populateFormModel(Model model, Seat seat){
        List<Hall> halls = service.findAllHalls();
        List<Theatre> theatres = service.findAllTheatres();
        Map<String, Theatre> theatresById = new HashMap<>();
        for(Theatre theatre: theatres){
            if (theatre != null && theatre.getId() != null) {
                theatresById.put(theatre.getId(), theatre);
            }
        }
        model.addAttribute("seat", seat);
        model.addAttribute("rows", service.getSeatRows());
        model.addAttribute("columns", service.getSeatColumns());
        model.addAttribute("halls", halls);
        model.addAttribute("theatres", theatres);
        model.addAttribute("theatresById", theatresById);
    }

    @GetMapping("/new")
    public String createSeat(Model model){
        populateFormModel(model, new Seat());

        return "seat/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Seat seat, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            populateFormModel(model, seat);
            return "seat/form";
        }
        try {
            service.saveSeat(seat);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, seat);
            return "seat/form";
        }
        return "redirect:/seats";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes){
        try {
            service.deleteSeat(id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/seats";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model){
        Seat seat = service.findSeatById(id);
        populateFormModel(model, seat);
        return "seat/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateSeats(@PathVariable String id, @Valid @ModelAttribute Seat seat, BindingResult bindingResult, Model model){
        seat.setId(id);
        if (bindingResult.hasErrors()){
            populateFormModel(model, seat);
            return "seat/edit";
        }
        try {
            Seat originalSeat = service.findSeatById(id);
            if (originalSeat == null) {
                throw BusinessException.getException("Seat with id " + id + " does not exist!");
            }
            service.updateSeat(seat);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model,seat);
            return "seat/edit";
        }
        return "redirect:/seats";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model){
        Seat seat = service.findSeatById(id);
        Hall hall = service.findHallById(seat.getHallId());
        model.addAttribute("seat", seat);
        model.addAttribute("hall", hall);
        return "seat/details";
    }
}