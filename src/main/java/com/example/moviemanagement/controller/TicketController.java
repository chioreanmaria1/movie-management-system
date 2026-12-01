package com.example.moviemanagement.controller;

import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tickets")
public class TicketController {
    private final BookingService bookingService;

    public TicketController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public String findAllTickets(Model model){
        model.addAttribute("tickets", bookingService.findAllTickets());
        return "ticket/index";
    }

    @GetMapping("/new")
    public String createTicket(Model model){
        model.addAttribute("ticket", new Ticket());
        return "ticket/form";
    }

    @PostMapping
    public String saveTicket(@Valid @ModelAttribute Ticket ticket, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "ticket/form";
        }
        try {
            bookingService.saveTicket(ticket);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            return "ticket/form";
        }
        return "redirect:/tickets";
    }

    @PostMapping("/{id}/delete")
    public String deleteTicket(@PathVariable String id){
        bookingService.deleteTicket(id);
        return "redirect:/tickets";
    }

    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        model.addAttribute("ticket", bookingService.findTicketById(id));
        return "ticket/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("ticket", bookingService.findTicketById(id));
        return "ticket/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTicket(@PathVariable String id, @Valid @ModelAttribute Ticket ticket, BindingResult bindingResult){
        ticket.setId(id);
        if (bindingResult.hasErrors()){
            return "ticket/edit";
        }
        try {
            bookingService.updateTicket(ticket);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("businessError", e.getMessage());
            return "ticket/edit";
        }
        return "redirect:/tickets";
    }
}
