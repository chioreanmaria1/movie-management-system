package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Customer;
import com.example.moviemanagement.model.Movie;
import com.example.moviemanagement.model.Screening;
import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final BookingService bookingService;
    private final CinemaService cinemaService;

    public CustomerController(CustomerService customerService, BookingService bookingService, CinemaService cinemaService) {
        this.customerService = customerService;
        this.bookingService = bookingService;
        this.cinemaService = cinemaService;
    }

    @GetMapping
    public String findAllCustomers(@RequestParam(required = false) String sortBy,
                                   @RequestParam(defaultValue = "true") boolean ascending, Model model,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) Integer birthYear) {
        List<Customer> customers = customerService.findAllCustomers();
        Map<String, Integer> ticketCounts = new HashMap<>();
        boolean hasFilter = (name != null && !name.isBlank())
                || (birthYear != null);
        boolean hasSort = sortBy != null && !sortBy.isBlank();

        for (Customer customer : customers) {
            ticketCounts.put(customer.getId(), customerService.ticketsOfCustomer(customer.getId()));
        }

        if (hasFilter && hasSort) {
            try {
                customers = customerService.findFilteredSortedCustomers(name, birthYear, sortBy, ascending);
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
                customers = customerService.findFilteredCustomers(name, birthYear);
            }
        } else if (hasFilter) {
            customers = customerService.findFilteredCustomers(name, birthYear);
        } else if (hasSort) {
            try {
                customers = customerService.findCustomersSorted(sortBy, ascending);
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
            }
        } else {
            customers = customerService.findAllCustomers();
        }


        model.addAttribute("customers", customers);
        model.addAttribute("name", name);
        model.addAttribute("birthYear", birthYear);
        model.addAttribute("ticketCounts", ticketCounts);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("ascending", ascending);
        return "customer/index";
    }

    @GetMapping("/new")
    public String createCustomer(Model model){
        model.addAttribute("customer", new Customer());
        return "customer/form";
    }

    @PostMapping
    public String saveCustomer(@Valid @ModelAttribute Customer customer, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "customer/form";
        }
        try {
            customerService.saveCustomer(customer);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "customer/form";
        }
        return "redirect:/customers";
    }

    @PostMapping("/{id}/delete")
    public String deleteCustomer(@PathVariable String id, RedirectAttributes redirectAttributes){
        try {
            customerService.deleteCustomer(id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/customers";
    }
    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        Customer customer = customerService.findCustomerById(id);
        List<Ticket> tickets = customerService.findTicketsByCustomerId(id);
        Map<String, Screening> screeningsByTicketId = new HashMap<>();
        Map<String, Movie> moviesByTicketId = new HashMap<>();
        for (Ticket ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            Screening screening = cinemaService.findScreeningById(ticket.getScreeningId());
            if (screening != null) {
                screeningsByTicketId.put(ticket.getId(), screening);
                Movie movie = cinemaService.findMovieById(screening.getMovieId());
                if (movie != null) {
                    moviesByTicketId.put(ticket.getId(), movie);
                }
            }
        }
        model.addAttribute("customer", customer);
        model.addAttribute("tickets", tickets);
        model.addAttribute("screeningsByTicketId", screeningsByTicketId);
        model.addAttribute("moviesByTicketId", moviesByTicketId);
        return "customer/details";
    }

    @PostMapping("/{customerId}/tickets/{ticketId}/delete")
    public String deleteCustomerTicket(@PathVariable String customerId, @PathVariable String ticketId){
        bookingService.deleteTicket(ticketId);
        return "redirect:/customers/" + customerId;
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("customer", customerService.findCustomerById(id));
        return "customer/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCustomer(@PathVariable String id, @Valid @ModelAttribute Customer customer, BindingResult bindingResult){
        customer.setId(id);
        if (bindingResult.hasErrors()){
            return "customer/edit";
        }
        try {
            customerService.updateCustomer(customer);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "customer/edit";
        }
        return "redirect:/customers";
    }
}
