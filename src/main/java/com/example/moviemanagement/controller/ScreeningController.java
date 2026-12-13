package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Movie;
import com.example.moviemanagement.model.Screening;
import com.example.moviemanagement.model.Theatre;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import com.example.moviemanagement.service.StaffService;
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
@RequestMapping("/screenings")
public class ScreeningController {
    private final CinemaService service;
    private final BookingService bookingService;
    private final StaffService staffService;
    private final CustomerService customerService;

    public ScreeningController(CinemaService service, BookingService bookingService, StaffService staffService, CustomerService customerService) {
        this.service = service;
        this.bookingService = bookingService;
        this.staffService = staffService;
        this.customerService = customerService;
    }

    @GetMapping
    public String findAllScreenings(Model model, @RequestParam(required = false) String movie,
                                    @RequestParam(required = false) String theatreId,
                                    @RequestParam(required = false) String sortField,
                                    @RequestParam(required = false) String sortType ){

        List<Screening> screenings = service.findAllFilteredSortedScreenings(movie, theatreId, sortField, sortType);
        Map<String, Hall> hallsByScreeningId = new HashMap<>();
        Map<String, Theatre> theatresByScreeningId = new HashMap<>();
        Map<String, Movie> moviesByScreeningId = new HashMap<>();

        for (Screening screening : screenings) {
            if (screening == null) {
                continue;
            }
            Hall hall = service.findHallById(screening.getHallId());
            if (hall != null) {
                hallsByScreeningId.put(screening.getId(), hall);
                Theatre theatre = service.findTheatreById(hall.getTheatreId());
                if (theatre != null) {
                    theatresByScreeningId.put(screening.getId(), theatre);
                }
            }
            Movie movieId = service.findMovieById(screening.getMovieId());
            if (movieId != null) {
                moviesByScreeningId.put(screening.getId(), movieId);
            }
        }

        model.addAttribute("screenings", screenings);
        model.addAttribute("hallsByScreeningId", hallsByScreeningId);
        model.addAttribute("theatresByScreeningId", theatresByScreeningId);
        model.addAttribute("moviesByScreeningId", moviesByScreeningId);
        model.addAttribute("theatres", service.findAllTheatres());
        model.addAttribute("movie", movie);
        model.addAttribute("theatreId", theatreId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortType", sortType);
        return "screening/index";
    }

    private void populateFormModel(Model model, Screening screening) {
        List<Hall> halls = service.findAllHalls();
        Map<String, Theatre> theatresByHallId = new HashMap<>();
        for (Hall hall : halls) {
            if (hall == null) {
                continue;
            }
            Theatre theatre = service.findTheatreById(hall.getTheatreId());
            if (theatre != null) {
                theatresByHallId.put(hall.getId(), theatre);
            }
        }
        model.addAttribute("screening", screening);
        model.addAttribute("halls", halls);
        model.addAttribute("theatresByHallId", theatresByHallId);
        model.addAttribute("movies", service.findAllMovies());
    }

    @GetMapping("/new")
    public String createScreening(Model model){
        populateFormModel(model, new Screening());
        return "screening/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Screening screening, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            populateFormModel(model, screening);
            return "screening/form";
        }
        try {
            service.saveScreening(screening);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, screening);
            return "screening/form";
        }
        return "redirect:/screenings";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes){
        try{
            service.deleteScreening(id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/screenings";
        }
        return "redirect:/screenings";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model){
        Screening screening  = service.findScreeningById(id);
        populateFormModel(model, screening);
        return "screening/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateScreenings(@PathVariable String id, @Valid @ModelAttribute Screening screening, BindingResult bindingResult, Model model){
        screening.setId(id);
        if (bindingResult.hasErrors()){
            populateFormModel(model, screening);
            return "screening/edit";
        }
        try {
            Screening originalScreening = service.findScreeningById(id);
            if (originalScreening == null) {
                throw BusinessException.getException("Screening with id " + id + " does not exist!");
            }
            screening.setHallId(originalScreening.getHallId());
            screening.setMovieId(originalScreening.getMovieId());
            service.updateScreening(screening);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            populateFormModel(model, screening);
            return "screening/edit";
        }
        return "redirect:/screenings";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model){
        Screening screening  = service.findScreeningById(id);
        model.addAttribute("screening", screening);
        Hall hall = service.findHallById(screening.getHallId());
        Movie movie = service.findMovieById(screening.getMovieId());
        model.addAttribute("hall", hall);
        model.addAttribute("movie", movie);
        model.addAttribute("tickets", bookingService.getTicketsByScreening(id));
        model.addAttribute("customers", customerService.findAllCustomers());
        model.addAttribute("assignments", staffService.findStaffAssignmentsForScreening(id));
        model.addAttribute("supportStaffList", staffService.findAllSupportStaff());
        model.addAttribute("technicalStaffList", staffService.findAllTechnicalOperators());

        return "screening/details";
    }

    @PostMapping("/{id}/duplicate-next-week")
    public String duplicateScreeningNextWeek(@PathVariable String id, RedirectAttributes redirectAttributes){
        try {
            service.duplicateScreeningForNextWeek(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Screening duplicated for next week (+7 days)!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/screenings";
    }
}