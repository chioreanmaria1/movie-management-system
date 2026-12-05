package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Seat;
import com.example.moviemanagement.service.CinemaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/seats")
public class SeatController {
    private final CinemaService service;

    public SeatController(CinemaService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllSeats(Model model){
        model.addAttribute("seats", service.findAllSeats());
        return "seat/index";
    }

    @GetMapping("/new")
    public String createSeat(Model model){
        model.addAttribute("seat", new Seat());
        model.addAttribute("rows", service.getSeatRows());
        model.addAttribute("columns", service.getSeatColumns());
        return "seat/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Seat seat, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            model.addAttribute("rows", service.getSeatRows());
            model.addAttribute("columns", service.getSeatColumns());
            return "seat/form";
        }
        try {
            service.saveSeat(seat);
        } catch (BusinessException e) {
            model.addAttribute("rows", service.getSeatRows());
            model.addAttribute("columns", service.getSeatColumns());
            ErrorLogic.addError(bindingResult, e);
            return "seat/form";
        }
        return "redirect:/seats";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id){
        service.deleteSeat(id);
        return "redirect:/seats";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model){
        Seat seat = service.findSeatById(id);
        model.addAttribute("seat", seat);
        model.addAttribute("rows", service.getSeatRows());
        model.addAttribute("columns", service.getSeatColumns());
        return "seat/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateSeats(@PathVariable String id, @Valid @ModelAttribute Seat seat, BindingResult bindingResult, Model model){
        seat.setId(id);
        if (bindingResult.hasErrors()){
            model.addAttribute("rows", service.getSeatRows());
            model.addAttribute("columns", service.getSeatColumns());
            return "seat/edit";
        }
        try {
            Seat originalSeat = service.findSeatById(id);
            if (originalSeat == null) {
                throw BusinessException.getException("Seat with id " + id + " does not exist!");
            }
            seat.setHallId(originalSeat.getHallId());
            service.updateSeat(seat);
        } catch (BusinessException e) {
            model.addAttribute("rows", service.getSeatRows());
            model.addAttribute("columns", service.getSeatColumns());
            ErrorLogic.addError(bindingResult, e);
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