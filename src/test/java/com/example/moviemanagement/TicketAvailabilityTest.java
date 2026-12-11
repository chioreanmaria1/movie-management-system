package com.example.moviemanagement;

import com.example.moviemanagement.controller.TicketController;
import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.memory.InMemoryRepository;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TicketAvailabilityTest {

    private InMemoryRepository<Theatre> theatreRepo;
    private InMemoryRepository<Hall> hallRepo;
    private InMemoryRepository<Seat> seatRepo;
    private InMemoryRepository<Movie> movieRepo;
    private InMemoryRepository<Screening> screeningRepo;
    private InMemoryRepository<Ticket> ticketRepo;
    private InMemoryRepository<Customer> customerRepo;

    private CinemaService cinemaService;
    private BookingService bookingService;
    private MockMvc mockMvc;

    private Hall hall;
    private Seat seat1;
    private Seat seat2;
    private Movie movie;
    private Customer customer;
    private Screening activeScreening;
    private Screening expiredScreening;

    @BeforeEach
    void setUp() {
        theatreRepo = new InMemoryRepository<>();
        hallRepo = new InMemoryRepository<>();
        seatRepo = new InMemoryRepository<>();
        movieRepo = new InMemoryRepository<>();
        screeningRepo = new InMemoryRepository<>();
        ticketRepo = new InMemoryRepository<>();
        customerRepo = new InMemoryRepository<>();

        cinemaService = new CinemaService(
                theatreRepo,
                hallRepo,
                seatRepo,
                movieRepo,
                screeningRepo,
                new InMemoryRepository<>(),
                ticketRepo
        );

        bookingService = new BookingService(
                customerRepo,
                ticketRepo,
                screeningRepo,
                seatRepo,
                movieRepo
        );

        CustomerService customerService = new CustomerService(customerRepo, ticketRepo);

        Theatre theatre = new Theatre("theatre-1", "Cinema City", "Cluj-Napoca", true);
        theatreRepo.save(theatre);

        hall = new Hall("hall-1", "Hall 1", theatre.getId(), 100, true);
        hallRepo.save(hall);

        seat1 = new Seat("seat-1", hall.getId(), "A", "1", true);
        seat2 = new Seat("seat-2", hall.getId(), "A", "2", true);
        seatRepo.save(seat1);
        seatRepo.save(seat2);

        movie = new Movie("movie-1", "Dune", Genre.ACTION, false, 120, null);
        movieRepo.save(movie);

        customer = new Customer("cust-1", "Ana Pop", LocalDate.of(1998, 5, 10));
        customerRepo.save(customer);

        activeScreening = new Screening(
                "scr-active",
                hall.getId(),
                movie.getId(),
                LocalDateTime.now().plusDays(2),
                null,
                null
        );
        screeningRepo.save(activeScreening);

        expiredScreening = new Screening(
                "scr-expired",
                hall.getId(),
                movie.getId(),
                LocalDateTime.now().minusHours(5),
                null,
                null
        );
        screeningRepo.save(expiredScreening);

        TicketController controller = new TicketController(bookingService, cinemaService, customerService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void expiredScreeningMarksOnlyItsTicketsUnavailable() {
        Ticket activeTicket = new Ticket("t-active", activeScreening.getId(), customer.getId(), seat1.getId(), 30.0);
        Ticket expiredTicket = new Ticket("t-expired", expiredScreening.getId(), customer.getId(), seat2.getId(), 25.0);
        bookingService.saveTicket(activeTicket);
        bookingService.saveTicket(expiredTicket);

        assertTrue(activeTicket.isAvailable());
        assertTrue(expiredTicket.isAvailable());

        int deleted = cinemaService.deleteExpiredScreenings();
        assertEquals(1, deleted);
        assertNull(cinemaService.findScreeningById(expiredScreening.getId()));
        assertNotNull(cinemaService.findScreeningById(activeScreening.getId()));

        assertTrue(bookingService.findTicketById("t-active").isAvailable());
        assertFalse(bookingService.findTicketById("t-expired").isAvailable());
    }

    @Test
    void updatingUnavailableTicketFailsEvenWhenFormBindsAvailableTrueAndScreeningIsDeleted() {
        Ticket expiredTicket = new Ticket("t-expired", expiredScreening.getId(), customer.getId(), seat1.getId(), 25.0);
        bookingService.saveTicket(expiredTicket);
        cinemaService.deleteExpiredScreenings();

        // Simulate form submission (default Ticket() has isAvailable = true)
        Ticket editedFromForm = new Ticket("t-expired", expiredScreening.getId(), customer.getId(), seat1.getId(), 40.0);
        assertTrue(editedFromForm.isAvailable());

        BusinessException ex = assertThrows(BusinessException.class, () -> bookingService.updateTicket(editedFromForm));
        assertEquals("available", ex.getField());
        assertEquals("Cannot modify an unavailable (expired) ticket!", ex.getMessage());
        assertFalse(editedFromForm.isAvailable());
    }

    @Test
    void updatingAvailableTicketSucceedsAndPreservesAvailabilityFlag() {
        Ticket activeTicket = new Ticket("t-active", activeScreening.getId(), customer.getId(), seat1.getId(), 30.0);
        bookingService.saveTicket(activeTicket);

        Ticket editedFromForm = new Ticket("t-active", activeScreening.getId(), customer.getId(), seat1.getId(), 35.0);
        editedFromForm.setAvailable(false); // cannot spoof flag via form

        bookingService.updateTicket(editedFromForm);
        Ticket updated = bookingService.findTicketById("t-active");
        assertEquals(35.0, updated.getPrice());
        assertTrue(updated.isAvailable());
    }

    @Test
    void postEditUnavailableTicketReturnsEditViewWithAvailableFieldError() throws Exception {
        Ticket expiredTicket = new Ticket("t-expired", expiredScreening.getId(), customer.getId(), seat1.getId(), 25.0);
        bookingService.saveTicket(expiredTicket);
        cinemaService.deleteExpiredScreenings();

        mockMvc.perform(post("/tickets/{id}/edit", "t-expired")
                        .param("screeningId", expiredScreening.getId())
                        .param("customerId", customer.getId())
                        .param("seatId", seat1.getId())
                        .param("price", "45.0")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("ticket/edit"))
                .andExpect(model().attributeHasFieldErrors("ticket", "available"));
    }
}
