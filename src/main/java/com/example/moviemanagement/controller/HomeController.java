package com.example.moviemanagement.controller;

import com.example.moviemanagement.DemoApplication;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Screening;
import com.example.moviemanagement.model.Theatre;
import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import com.example.moviemanagement.service.StaffService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {
    private final CinemaService cinemaService;
    private final BookingService bookingService;
    private final CustomerService customerService;
    private final StaffService staffService;

    public HomeController(
            CinemaService cinemaService,
            BookingService bookingService,
            CustomerService customerService,
            StaffService staffService
    ) {
        this.cinemaService = cinemaService;
        this.bookingService = bookingService;
        this.customerService = customerService;
        this.staffService = staffService;
    }

    @GetMapping("/home")
    public String home(Model model) {
        var theatres = cinemaService.findAllTheatres();
        var halls = cinemaService.findAllHalls();
        var movies = cinemaService.findAllMovies();
        var screenings = cinemaService.findAllScreenings();
        var tickets = bookingService.findAllTickets();

        model.addAttribute("activeProfile", DemoApplication.getCurrentProfile());
        model.addAttribute("restarting", DemoApplication.isRestarting());
        model.addAttribute("totalTheatres", theatres.size());
        model.addAttribute("availableTheatres", theatres.stream().filter(Theatre::isAvailable).count());
        model.addAttribute("totalHalls", halls.size());
        model.addAttribute("availableHalls", halls.stream().filter(Hall::isAvailable).count());
        model.addAttribute("totalMovies", movies.size());
        model.addAttribute("totalScreenings", screenings.size());
        model.addAttribute("availableScreenings", screenings.stream().filter(Screening::isAvailable).count());
        model.addAttribute("totalTickets", tickets.size());
        model.addAttribute("availableTickets", tickets.stream().filter(Ticket::isAvailable).count());
        model.addAttribute("totalCustomers", customerService.findAllCustomers().size());
        model.addAttribute("totalSupportStaff", staffService.findAllSupportStaff().size());
        model.addAttribute("totalTechnicalOperators", staffService.findAllTechnicalOperators().size());
        model.addAttribute("totalStaffAssignments", staffService.findAllStaffAssignments().size());
        return "home/index";
    }

    @PostMapping("/home/switch-profile")
    public String switchProfile(@RequestParam String profile, RedirectAttributes redirectAttributes) {
        DemoApplication.switchProfileAsync(profile);
        redirectAttributes.addFlashAttribute("statusMessage", "Switching profile to " + profile + "... wait 2-3 seconds and refresh if needed.");  //un flash attribute este păstrat scurt (de regulă în sesiune) doar până la următoarea cerere (GET /home), este pus automat în Model-ul acelei cereri și apoi este șters automat, ca să nu rămână blocat la un refresh ulterior. Flash attribute-mecanism din Spring MVC gandit special pt redirect uri
        return "redirect:/home";
    }
}
