package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Hall;
import com.example.moviemanagement.model.Movie;
import com.example.moviemanagement.model.Screening;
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
    public String findAllScreenings(Model model){
        model.addAttribute("screenings", service.findAllScreenings());
        return "screening/index";
    }

    @GetMapping("/new")
    public String createScreening(Model model){
        model.addAttribute("screening", new Screening());
        return "screening/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Screening screening, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "screening/form";
        }
        try {
            service.saveScreening(screening);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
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
        model.addAttribute("screening", screening);
        return "screening/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateScreenings(@PathVariable String id, @Valid @ModelAttribute Screening screening, BindingResult bindingResult){
        screening.setId(id);
        if (bindingResult.hasErrors()){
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