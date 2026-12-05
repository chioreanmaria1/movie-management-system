package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Customer;
import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tickets")
public class TicketController {
    private final BookingService bookingService;
    private final CinemaService cinemaService;
    private final CustomerService customerService;

    public TicketController(BookingService bookingService, CinemaService cinemaService, CustomerService customerService) {
        this.bookingService = bookingService;
        this.cinemaService = cinemaService;
        this.customerService = customerService;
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
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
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
        Ticket ticket = bookingService.findTicketById(id);
        model.addAttribute("ticket",ticket);
        model.addAttribute("screening",cinemaService.findScreeningById(ticket.getScreeningId()));
        model.addAttribute("seat", cinemaService.findSeatById(ticket.getSeatId()));
        model.addAttribute("customer", customerService.findCustomerById(ticket.getCustomerId()));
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
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "ticket/edit";
        }
        return "redirect:/tickets";
    }
}
