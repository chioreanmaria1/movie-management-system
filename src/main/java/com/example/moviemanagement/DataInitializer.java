package com.example.moviemanagement;

import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.service.BookingService;
import com.example.moviemanagement.service.CinemaService;
import com.example.moviemanagement.service.CustomerService;
import com.example.moviemanagement.service.StaffService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {
    private static final int INITIAL_RECORD_COUNT = 10;

    private final BaseRepository<Theatre> theatreRepository;
    private final BaseRepository<Hall> hallRepository;
    private final BaseRepository<Seat> seatRepository;
    private final BaseRepository<Movie> movieRepository;
    private final BaseRepository<Screening> screeningRepository;
    private final BaseRepository<Customer> customerRepository;
    private final BaseRepository<Ticket> ticketRepository;
    private final BaseRepository<SupportStaff> supportStaffRepository;
    private final BaseRepository<TechnicalOperator> technicalOperatorRepository;
    private final BaseRepository<StaffAssignment> staffAssignmentRepository;
    private final CinemaService cinemaService;
    private final CustomerService customerService;
    private final BookingService bookingService;
    private final StaffService staffService;

    public DataInitializer(
            BaseRepository<Theatre> theatreRepository,
            BaseRepository<Hall> hallRepository,
            BaseRepository<Seat> seatRepository,
            BaseRepository<Movie> movieRepository,
            BaseRepository<Screening> screeningRepository,
            BaseRepository<Customer> customerRepository,
            BaseRepository<Ticket> ticketRepository,
            BaseRepository<SupportStaff> supportStaffRepository,
            BaseRepository<TechnicalOperator> technicalOperatorRepository,
            BaseRepository<StaffAssignment> staffAssignmentRepository,
            CinemaService cinemaService,
            CustomerService customerService,
            BookingService bookingService,
            StaffService staffService) {
        this.theatreRepository = theatreRepository;
        this.hallRepository = hallRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
        this.screeningRepository = screeningRepository;
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
        this.supportStaffRepository = supportStaffRepository;
        this.technicalOperatorRepository = technicalOperatorRepository;
        this.staffAssignmentRepository = staffAssignmentRepository;
        this.cinemaService = cinemaService;
        this.customerService = customerService;
        this.bookingService = bookingService;
        this.staffService = staffService;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedTheatres();
        seedHalls();
        seedSeats();
        seedMovies();
        seedCustomers();
        seedSupportStaff();
        seedTechnicalOperators();
        seedScreenings();
        seedTickets();
        seedStaffAssignments();
    }

    private void seedTheatres() {
        if (!isEmpty(theatreRepository)) return;
        String[] cities = {"Cluj-Napoca", "Bucuresti", "Iasi", "Timisoara", "Brasov"};
        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            cinemaService.saveTheatre(new Theatre(
                    null, "Cinema " + i, cities[(i - 1) % cities.length], true));
        }
    }

    private void seedHalls() {
        if (!isEmpty(hallRepository)) return;
        List<Theatre> availableTheatres = cinemaService.findAllTheatres().stream()
                .filter(Theatre::isAvailable)
                .toList();
        requireAvailable(availableTheatres, "available theatres");
        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            Theatre theatre = availableTheatres.get((i - 1) % availableTheatres.size());
            cinemaService.saveHall(new Hall(null, "Hall " + i, theatre.getId(), 20, true));
        }
    }

    private void seedSeats() {
        if (!isEmpty(seatRepository)) return;
        List<Hall> eligibleHalls = cinemaService.findAllHalls().stream()
                .filter(Hall::isAvailable)
                .filter(hall -> {
                    Theatre theatre = cinemaService.findTheatreById(hall.getTheatreId());
                    return theatre != null && theatre.isAvailable() && hall.getCapacity() > 0;
                })
                .toList();
        requireAvailable(eligibleHalls, "available halls");

        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            Hall hall = eligibleHalls.stream()
                    .filter(candidate -> cinemaService.findSeatsByHallId(candidate.getId()).size()
                            < candidate.getCapacity())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Cannot seed seats: available halls do not have enough capacity."));
            int position = cinemaService.findSeatsByHallId(hall.getId()).size();
            String row = String.valueOf((char) ('A' + position / 20));
            String column = String.valueOf(position % 20 + 1);
            cinemaService.saveSeat(new Seat(null, hall.getId(), row, column, true));
        }
    }

    private void seedMovies() {
        if (!isEmpty(movieRepository)) return;
        Genre[] genres = Genre.values();
        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            Movie movie = new Movie();
            movie.setTitle("Sample Movie " + i);
            movie.setGenre(genres[(i - 1) % genres.length]);
            movie.setAgeRestricted(i % 2 == 0);
            movie.setDurationMin(90 + i * 5);
            cinemaService.saveMovie(movie);
        }
    }

    private void seedCustomers() {
        if (!isEmpty(customerRepository)) return;
        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            customerService.saveCustomer(new Customer(
                    null,
                    "Sample Customer " + i,
                    LocalDate.now().minusYears(25 + i)));
        }
    }

    private void seedSupportStaff() {
        if (!isEmpty(supportStaffRepository)) return;
        Role[] roles = Role.values();
        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            staffService.saveStaff(new SupportStaff(
                    null, "Support Staff " + i, roles[(i - 1) % roles.length]));
        }
    }

    private void seedTechnicalOperators() {
        if (!isEmpty(technicalOperatorRepository)) return;
        Specialization[] specializations = Specialization.values();
        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            staffService.saveStaff(new TechnicalOperator(
                    null,
                    "Technical Operator " + i,
                    specializations[(i - 1) % specializations.length]));
        }
    }

    private void seedScreenings() {
        if (!isEmpty(screeningRepository)) return;
        List<Hall> availableHalls = cinemaService.findAllHalls().stream()
                .filter(Hall::isAvailable)
                .toList();
        List<Movie> movies = cinemaService.findAllMovies();
        requireAvailable(availableHalls, "available halls");
        requireAvailable(movies, "movies");

        Hall hall = availableHalls.get(0);
        LocalDateTime nextStart = LocalDateTime.now().plusDays(1);
        for (Screening existing : cinemaService.findAllScreenings()) {
            Movie movie = cinemaService.findMovieById(existing.getMovieId());
            if (movie != null) {
                LocalDateTime end = existing.getDate().plusMinutes(movie.getDurationMin()).plusHours(1);
                if (!end.isBefore(nextStart)) nextStart = end;
            }
        }

        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            Movie movie = movies.get((i - 1) % movies.size());
            cinemaService.saveScreening(new Screening(
                    null, hall.getId(), movie.getId(), nextStart, null, null));
            nextStart = nextStart.plusHours(4);
        }
    }

    private void seedTickets() {
        if (!isEmpty(ticketRepository)) return;
        List<Customer> customers = customerService.findAllCustomers();
        List<Seat> seats = cinemaService.findAllSeats().stream()
                .filter(Seat::isAvailable)
                .toList();
        List<Screening> screenings = cinemaService.findAllScreenings();
        requireAvailable(customers, "customers");
        requireAvailable(seats, "available seats");
        requireAvailable(screenings, "screenings");

        Set<String> usedScreeningSeats = new HashSet<>();
        int ticketNumber = 1;
        for (Screening screening : screenings) {
            Movie movie = cinemaService.findMovieById(screening.getMovieId());
            if (movie == null) continue;
            for (Seat seat : seats) {
                if (!screening.getHallId().equals(seat.getHallId())
                        || !usedScreeningSeats.add(screening.getId() + ":" + seat.getId())) {
                    continue;
                }
                Customer eligibleCustomer = customers.stream()
                        .filter(customer -> customer.canWatch(movie))
                        .findFirst()
                        .orElse(null);
                if (eligibleCustomer == null) continue;

                bookingService.saveTicket(new Ticket(
                        null,
                        screening.getId(),
                        eligibleCustomer.getId(),
                        seat.getId(),
                        20.0 + ticketNumber));
                ticketNumber++;
                if (ticketNumber > INITIAL_RECORD_COUNT) return;
            }
        }
        if (ticketNumber <= INITIAL_RECORD_COUNT) {
            throw new IllegalStateException(
                    "Cannot seed 10 valid tickets: not enough available screening/seat/customer combinations.");
        }
    }

    private void seedStaffAssignments() {
        if (!isEmpty(staffAssignmentRepository)) return;
        List<Screening> screenings = cinemaService.findAllScreenings();
        List<Staff> staff = new ArrayList<>();
        staff.addAll(supportStaffRepository.findAll());
        staff.addAll(technicalOperatorRepository.findAll());
        requireAvailable(screenings, "screenings");
        requireAvailable(staff, "staff");

        for (int i = 1; i <= INITIAL_RECORD_COUNT; i++) {
            Screening screening = screenings.get((i - 1) % screenings.size());
            Staff member = staff.get((i - 1) % staff.size());
            staffService.saveStaffAssignment(new StaffAssignment(
                    null, screening.getId(), member.getId()));
        }
    }

    private static boolean isEmpty(BaseRepository<?> repository) {
        return repository.findAll().isEmpty();
    }

    private static void requireAvailable(List<?> values, String description) {
        if (values.isEmpty()) {
            throw new IllegalStateException("Cannot initialize sample data: no " + description + " are available.");
        }
    }
}
