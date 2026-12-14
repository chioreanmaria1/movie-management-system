package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Customer;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Movie;
import com.example.moviemanagement.model.Screening;
import com.example.moviemanagement.model.Seat;
import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.boot.Banner;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    public String findAllTickets(@RequestParam(required = false) String sortBy,
                                 @RequestParam(defaultValue = "true") boolean ascending,
                                 @RequestParam(required = false) LocalDate screeningDate,
                                 @RequestParam(required = false) LocalTime screeningTime,
                                 @RequestParam(required = false) String row,
                                 @RequestParam(required = false) String column,
                                 @RequestParam(required = false) Double minPrice,
                                 @RequestParam(required = false) Double maxPrice,
                                 @RequestParam(required = false) Boolean available,
                                 Model model) {
        List<Ticket> tickets = bookingService.findAllTickets();
        boolean hasFilter = screeningDate != null
                || screeningTime != null
                || (row != null && !row.isBlank())
                || (column != null && !column.isBlank())
                || minPrice != null
                || maxPrice != null
                || available != null;
        boolean hasSort = sortBy != null && !sortBy.isBlank();

        if (hasFilter && hasSort) {
            try {
                tickets = bookingService.findFilteredSortedTickets(
                        screeningDate, screeningTime, row, column, minPrice, maxPrice, available, sortBy, ascending);
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
                tickets = bookingService.findFilteredTickets(
                        screeningDate, screeningTime, row, column, minPrice, maxPrice, available);
            }
        } else if (hasFilter) {
            tickets = bookingService.findFilteredTickets(
                    screeningDate, screeningTime, row, column, minPrice, maxPrice, available);
        } else if (hasSort) {
            try {
                tickets = bookingService.findTicketsSorted(sortBy, ascending);
            } catch (BusinessException e) {
                model.addAttribute("sortError", e.getMessage());
            }
        }

        Map<String, Screening> screeningsByTicketId = new HashMap<>();
        Map<String, Movie> moviesByTicketId = new HashMap<>();
        Map<String, Hall> hallsByTicketId = new HashMap<>();
        Map<String, Customer> customersByTicketId = new HashMap<>();
        Map<String, Seat> seatsByTicketId = new HashMap<>();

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
                Hall hall = cinemaService.findHallById(screening.getHallId());
                if (hall != null) {
                    hallsByTicketId.put(ticket.getId(), hall);
                }
            }
            Customer customer = customerService.findCustomerById(ticket.getCustomerId());
            if (customer != null) {
                customersByTicketId.put(ticket.getId(), customer);
            }
            Seat seat = cinemaService.findSeatById(ticket.getSeatId());
            if (seat != null) {
                seatsByTicketId.put(ticket.getId(), seat);
            }
        }

        model.addAttribute("tickets", tickets);
        model.addAttribute("screeningsByTicketId", screeningsByTicketId);
        model.addAttribute("moviesByTicketId", moviesByTicketId);
        model.addAttribute("hallsByTicketId", hallsByTicketId);
        model.addAttribute("customersByTicketId", customersByTicketId);
        model.addAttribute("seatsByTicketId", seatsByTicketId);
        model.addAttribute("screeningDate", screeningDate);
        model.addAttribute("screeningTime", screeningTime);
        model.addAttribute("row", row);
        model.addAttribute("column", column);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("available", available);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("ascending", ascending);
        return "ticket/index";
    }

    public record SeatOption(String id, String label) {}

    private void populateFormModel(Model model, Ticket ticket) {
        List<Screening> screenings = new ArrayList<>(cinemaService.findAllScreenings().stream()
                .filter(screening -> screening != null && screening.isAvailable())
                .toList());
        List<Customer> customers = customerService.findAllCustomers();

        if (ticket != null && ticket.getScreeningId() != null && !ticket.getScreeningId().isBlank()
                && screenings.stream().noneMatch(screening -> ticket.getScreeningId().equals(screening.getId()))) {
            Screening currentScreening = cinemaService.findScreeningById(ticket.getScreeningId());
            if (currentScreening != null) {
                screenings.add(currentScreening);
            }
        }

        Map<String, Movie> moviesByScreeningId = new HashMap<>();
        Map<String, Hall> hallsByScreeningId = new HashMap<>();
        for (Screening screening : screenings) {
            if (screening == null) {
                continue;
            }
            Movie movie = cinemaService.findMovieById(screening.getMovieId());
            if (movie != null) {
                moviesByScreeningId.put(screening.getId(), movie);
            }
            Hall hall = cinemaService.findHallById(screening.getHallId());
            if (hall != null) {
                hallsByScreeningId.put(screening.getId(), hall);
            }
        }

        Screening selectedScreening = null;
        if (ticket != null && ticket.getScreeningId() != null && !ticket.getScreeningId().isBlank()) {
            selectedScreening = screenings.stream()
                    .filter(screening -> ticket.getScreeningId().equals(screening.getId()))
                    .findFirst()
                    .orElse(null);
        }
        if (selectedScreening == null && !screenings.isEmpty()) {
            selectedScreening = screenings.get(0);
        }

        List<Seat> seats = selectedScreening != null && selectedScreening.getId() != null
                ? bookingService.findAvailableSeatsForScreening(selectedScreening.getId())
                : List.of();
        if (ticket != null && ticket.getSeatId() != null && !ticket.getSeatId().isBlank()
                && seats.stream().noneMatch(seat -> ticket.getSeatId().equals(seat.getId()))) {
            Seat currentSeat = cinemaService.findSeatById(ticket.getSeatId());
            if (currentSeat != null) {
                seats = new ArrayList<>(seats);
                seats.add(currentSeat);
            }
        }

        Map<String, Hall> hallsBySeatId = new HashMap<>();
        for (Seat seat : seats) {
            if (seat == null) {
                continue;
            }
            Hall hall = cinemaService.findHallById(seat.getHallId());
            if (hall != null) {
                hallsBySeatId.put(seat.getId(), hall);
            }
        }

        model.addAttribute("screenings", screenings);
        model.addAttribute("customers", customers);
        model.addAttribute("seats", seats);
        model.addAttribute("moviesByScreeningId", moviesByScreeningId);
        model.addAttribute("hallsByScreeningId", hallsByScreeningId);
        model.addAttribute("hallsBySeatId", hallsBySeatId);
    }

    @GetMapping("/new")
    public String createTicket(@RequestParam(required = false) String screeningId, Model model){
        Ticket ticket = new Ticket();
        List<Screening> screenings = cinemaService.findAllScreenings().stream()
                .filter(screening -> screening != null && screening.isAvailable())
                .toList();
        if (screeningId != null && !screeningId.isBlank()) {
            screenings.stream()
                    .filter(screening -> screeningId.equals(screening.getId()))
                    .findFirst()
                    .ifPresent(screening -> ticket.setScreeningId(screening.getId()));
        }
        if (ticket.getScreeningId() == null && !screenings.isEmpty()) {
            ticket.setScreeningId(screenings.get(0).getId());
        }
        model.addAttribute("ticket", ticket);
        populateFormModel(model, ticket);
        return "ticket/form";
    }

    @GetMapping("/new/seats")
    @ResponseBody
    public List<SeatOption> getSeatsByScreening(@RequestParam(required = false) String screeningId) {
        if (screeningId == null || screeningId.isBlank()) {
            return List.of();
        }
        Screening screening = cinemaService.findScreeningById(screeningId);
        if (screening == null || screening.getHallId() == null) {
            return List.of();
        }
        Hall hall = cinemaService.findHallById(screening.getHallId());
        List<Seat> seats = bookingService.findAvailableSeatsForScreening(screeningId);
        return seats.stream()
                .filter(seat -> seat != null)
                .map(seat -> new SeatOption(
                        seat.getId(),
                        "Row " + seat.getRow() + ", Col " + seat.getColumn()
                                + (hall != null ? " (" + hall.getName() + ")" : "")))
                .toList();
    }

    @PostMapping
    public String saveTicket(@Valid @ModelAttribute Ticket ticket, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            populateFormModel(model, ticket);
            return "ticket/form";
        }
        try {
            bookingService.saveTicket(ticket);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, ticket);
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
        Screening screening = (ticket.getScreeningId() != null && !ticket.getScreeningId().isBlank())? cinemaService.findScreeningById(ticket.getScreeningId()): null;
        Movie movie = screening != null ? cinemaService.findMovieById(screening.getMovieId()) : null;
        Hall hall = screening != null ? cinemaService.findHallById(screening.getHallId()) : null;
        model.addAttribute("ticket", ticket);
        model.addAttribute("screening", screening);
        model.addAttribute("movie", movie);
        model.addAttribute("hall", hall);
        model.addAttribute("seat", cinemaService.findSeatById(ticket.getSeatId()));
        model.addAttribute("customer", customerService.findCustomerById(ticket.getCustomerId()));
        return "ticket/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("ticket", bookingService.findTicketById(id));
        populateFormModel(model, bookingService.findTicketById(id));
        return "ticket/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTicket(@PathVariable String id, @Valid @ModelAttribute Ticket ticket, BindingResult bindingResult, Model model){
        ticket.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormModel(model, ticket);
            return "ticket/edit";
        }
        try {
            bookingService.updateTicket(ticket);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, ticket);
            return "ticket/edit";
        }
        return "redirect:/tickets";
    }
}
