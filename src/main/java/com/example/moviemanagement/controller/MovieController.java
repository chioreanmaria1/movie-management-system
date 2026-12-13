package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Genre;
import com.example.moviemanagement.model.Movie;
import com.example.moviemanagement.service.CinemaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/movies")
public class MovieController {
    private final CinemaService service;

    public MovieController(CinemaService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllMovies(Model model, @RequestParam(required = false) String title,
                                @RequestParam(required = false) Genre genre,
                                @RequestParam(required = false) String sortField,
                                @RequestParam(required = false) String sortType){
        List<Movie> movies = service.findAllFilteredSortedMovies(title, genre, sortField, sortType);
        model.addAttribute("movies", movies);
        model.addAttribute("title", title);
        model.addAttribute("genre", genre);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortType", sortType);
        model.addAttribute("genres", Genre.values());
        return "movie/index";
    }

    @GetMapping("/new")
    public String createMovie(Model model){
        model.addAttribute("movie", new Movie());
        model.addAttribute("genres", Genre.values());
        return "movie/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Movie movie, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()){
            model.addAttribute("genres", Genre.values());
            return "movie/form";
        }
        try {
            service.saveMovie(movie);
        } catch (BusinessException e) {
            model.addAttribute("genres", Genre.values());
            ErrorLogic.addError(bindingResult, e);
            return "movie/form";
        }
        return "redirect:/movies";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes){
        try {
            service.deleteMovie(id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/movies";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable String id, Model model){
        Movie movie = service.findMovieById(id);
        model.addAttribute("movie", movie);
        model.addAttribute("genres", Genre.values());
        model.addAttribute("screenings", service.findScreeningsByMovieId(id));
        return "movie/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateMovies(@PathVariable String id, @Valid @ModelAttribute Movie movie, BindingResult bindingResult, Model model){
        movie.setId(id);
        if (bindingResult.hasErrors()){
            model.addAttribute("genres", Genre.values());
            return "movie/edit";
        }
        try {
            service.updateMovie(movie);
        } catch (BusinessException e) {
            model.addAttribute("genres", Genre.values());
            ErrorLogic.addError(bindingResult, e);
            return "movie/edit";
        }
        return "redirect:/movies";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model){
        Movie movie = service.findMovieById(id);
        model.addAttribute("movie", movie);
        model.addAttribute("screenings", service.findScreeningsByMovieId(id));
        return "movie/details";
    }
}
