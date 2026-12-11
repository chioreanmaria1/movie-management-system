package com.example.moviemanagement;

import com.example.moviemanagement.controller.ScreeningController;
import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.memory.InMemoryRepository;
import com.example.moviemanagement.service.CinemaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ScreeningFeatureTest {

    private InMemoryRepository<Theatre> theatreRepo;
    private InMemoryRepository<Hall> hallRepo;
    private InMemoryRepository<Movie> movieRepo;
    private InMemoryRepository<Screening> screeningRepo;
    private CinemaService cinemaService;
    private MockMvc mockMvc;

    private Theatre theatre;
    private Hall hall;
    private Movie movie;
    private Screening screening;

    @BeforeEach
    void setUp() {
        theatreRepo = new InMemoryRepository<>();
        hallRepo = new InMemoryRepository<>();
        movieRepo = new InMemoryRepository<>();
        screeningRepo = new InMemoryRepository<>();

        cinemaService = new CinemaService(
                theatreRepo,
                hallRepo,
                new InMemoryRepository<>(),
                movieRepo,
                screeningRepo,
                new InMemoryRepository<>(),
                new InMemoryRepository<>()
        );

        theatre = new Theatre("theatre-1", "Cinema Arta", "Cluj-Napoca", true);
        theatreRepo.save(theatre);

        hall = new Hall("hall-1", "Hall 1", theatre.getId(), 100, true);
        hallRepo.save(hall);

        movie = new Movie("movie-1", "Inception", Genre.ACTION, false, 148, null);
        movieRepo.save(movie);

        screening = new Screening(
                "screening-1",
                hall.getId(),
                movie.getId(),
                LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).withSecond(0).withNano(0),
                null,
                null
        );
        screeningRepo.save(screening);

        ScreeningController controller = new ScreeningController(cinemaService, null, null, null);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void duplicateScreeningForNextWeekSavesNewScreeningAndRejectsOverlap() {
        Screening duplicated = cinemaService.duplicateScreeningForNextWeek(screening.getId());

        assertNotNull(duplicated.getId());
        assertNotEquals(screening.getId(), duplicated.getId());
        assertEquals(screening.getHallId(), duplicated.getHallId());
        assertEquals(screening.getMovieId(), duplicated.getMovieId());
        assertEquals(screening.getDate().plusWeeks(1), duplicated.getDate());

        List<Screening> all = cinemaService.findAllScreenings();
        assertEquals(2, all.size());
        assertNotNull(cinemaService.findScreeningById(duplicated.getId()));

        BusinessException overlapEx = assertThrows(BusinessException.class,
                () -> cinemaService.duplicateScreeningForNextWeek(screening.getId()));
        assertTrue(overlapEx.getMessage().contains("overlaps"));
    }

    @Test
    void postDuplicateNextWeekEndpointWorksAndFlashesSuccessThenError() throws Exception {
        mockMvc.perform(post("/screenings/{id}/duplicate-next-week", screening.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/screenings"))
                .andExpect(flash().attributeExists("successMessage"));

        assertEquals(2, cinemaService.findAllScreenings().size());

        mockMvc.perform(post("/screenings/{id}/duplicate-next-week", screening.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/screenings"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void indexAndFormsPopulateHallMovieAndTheatreMaps() throws Exception {
        MvcResult indexResult = mockMvc.perform(get("/screenings"))
                .andExpect(status().isOk())
                .andExpect(view().name("screening/index"))
                .andExpect(model().attributeExists("screenings", "hallsByScreeningId", "theatresByScreeningId", "moviesByScreeningId"))
                .andReturn();

        Map<String, Hall> hallsByScreeningId = (Map<String, Hall>) indexResult.getModelAndView().getModel().get("hallsByScreeningId");
        Map<String, Theatre> theatresByScreeningId = (Map<String, Theatre>) indexResult.getModelAndView().getModel().get("theatresByScreeningId");
        Map<String, Movie> moviesByScreeningId = (Map<String, Movie>) indexResult.getModelAndView().getModel().get("moviesByScreeningId");

        assertEquals("Hall 1", hallsByScreeningId.get(screening.getId()).getName());
        assertEquals("Cinema Arta", theatresByScreeningId.get(screening.getId()).getName());
        assertEquals("Inception", moviesByScreeningId.get(screening.getId()).getTitle());

        mockMvc.perform(get("/screenings/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("screening/form"))
                .andExpect(model().attributeExists("screening", "halls", "theatresByHallId", "movies"));

        mockMvc.perform(get("/screenings/{id}/edit", screening.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("screening/edit"))
                .andExpect(model().attributeExists("screening", "halls", "theatresByHallId", "movies"));
    }
}
