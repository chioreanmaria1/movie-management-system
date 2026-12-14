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
        // 10 cinematografe realiste; primele au mai multe sali/locuri pt. demo-ul "on cascade"
        String[][] theatres = {
                {"CineWave Central", "Cluj-Napoca"},
                {"CineWave Iulius", "Cluj-Napoca"},
                {"CineWave AFI", "Bucuresti"},
                {"CineWave MegaMall", "Bucuresti"},
                {"CineWave Palas", "Iasi"},
                {"CineWave Moldova", "Iasi"},
                {"CineWave Shopping City", "Timisoara"},
                {"CineWave Vox", "Timisoara"},
                {"CineWave Coresi", "Brasov"},
                {"CineWave Astra", "Brasov"}
        };
        for (String[] t : theatres) {
            cinemaService.saveTheatre(new Theatre(null, t[0], t[1], true));
        }
    }

    private void seedHalls() {
        if (!isEmpty(hallRepository)) return;
        List<Theatre> theatres = cinemaService.findAllTheatres().stream()
                .filter(Theatre::isAvailable)
                .toList();
        requireAvailable(theatres, "available theatres");

        // Primele 3 sali sunt in primul cinematograf ("CineWave Central") ca sa arati frumos stergerea "on cascade"
        String[] hallNames = {
                "IMAX Sala 1", "VIP Sala 2", "Sala 3 Atmos",
                "Sala 1", "Sala 2", "Sala 1", "Sala 2", "Sala 1", "Sala 1", "Sala 1"
        };
        int[] theatreIndexes = {0, 0, 0, 1, 1, 2, 3, 4, 6, 8};

        for (int i = 0; i < INITIAL_RECORD_COUNT; i++) {
            Theatre theatre = theatres.get(theatreIndexes[i] % theatres.size());
            cinemaService.saveHall(new Hall(null, hallNames[i], theatre.getId(), 20, true));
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

        // Primele 8 locuri in Hall 1 (pentru screening-uri si bilete), iar ultimele 2 in Hall 2 (pentru demo cascade)
        int[] hallAssignments = {0, 0, 0, 0, 0, 0, 0, 0, 1, 1};
        for (int i = 0; i < INITIAL_RECORD_COUNT; i++) {
            Hall hall = eligibleHalls.get(hallAssignments[i] % eligibleHalls.size());
            int position = cinemaService.findSeatsByHallId(hall.getId()).size();
            String row = String.valueOf((char) ('A' + position / 20));
            String column = String.valueOf(position % 20 + 1);
            cinemaService.saveSeat(new Seat(null, hall.getId(), row, column, true));
        }
    }

    private void seedMovies() {
        if (!isEmpty(movieRepository)) return;
        Genre[] genres = Genre.values();
        // Filme variate: unele 18+ (ageRestricted = true) pt. demo restrictie varsta, altele accesibile tuturor
        Object[][] moviesData = {
                {"Dune: Part Two", genres[0], false, 166},
                {"Deadpool & Wolverine (18+)", genres[1 % genres.length], true, 128},
                {"Inside Out 2", genres[2 % genres.length], false, 96},
                {"Oppenheimer (18+)", genres[3 % genres.length], true, 180},
                {"Interstellar", genres[0], false, 169},
                {"John Wick: Chapter 4 (18+)", genres[1 % genres.length], true, 169},
                {"Spider-Man: Across the Spider-Verse", genres[2 % genres.length], false, 140},
                {"The Godfather (18+)", genres[3 % genres.length], true, 175},
                {"Inception", genres[0], false, 148},
                {"Joker (18+)", genres[1 % genres.length], true, 122}
        };

        for (Object[] m : moviesData) {
            Movie movie = new Movie();
            movie.setTitle((String) m[0]);
            movie.setGenre((Genre) m[1]);
            movie.setAgeRestricted((Boolean) m[2]);
            movie.setDurationMin((Integer) m[3]);
            cinemaService.saveMovie(movie);
        }
    }

    private void seedCustomers() {
        if (!isEmpty(customerRepository)) return;
        // Include clienti adulti + 2 clienti minori (2010, 2012) pentru demo-ul cu film 18+
        // + acelasi prenume ("Andrei") si acelasi an (2002) pentru demo-ul de filtrare & sortare
        Object[][] customersData = {
                {"Andrei Popescu", LocalDate.of(2002, 5, 14)},
                {"Andrei Ionescu", LocalDate.of(2002, 11, 3)},
                {"Maria Dumitrescu", LocalDate.of(1999, 3, 22)},
                {"Elena Stan", LocalDate.of(2001, 8, 19)},
                {"Cristian Radu", LocalDate.of(1995, 1, 10)},
                {"Sofia Moldovan", LocalDate.of(2004, 7, 30)},
                {"Vlad Muresan", LocalDate.of(1998, 12, 5)},
                {"Bianca Gheorghe", LocalDate.of(2003, 9, 17)},
                {"Luca Marin (Minor - 16 ani)", LocalDate.of(LocalDate.now().getYear() - 16, 4, 12)},
                {"Maya Rusu (Minor - 14 ani)", LocalDate.of(LocalDate.now().getYear() - 14, 9, 25)}
        };

        for (Object[] c : customersData) {
            customerService.saveCustomer(new Customer(null, (String) c[0], (LocalDate) c[1]));
        }
    }

    private void seedSupportStaff() {
        if (!isEmpty(supportStaffRepository)) return;
        Role[] roles = Role.values();
        String[] names = {
                "Alexandru Stoica", "Ioana Neagu", "Alexandru Barbu", "Diana Tudor",
                "Mihai Lazar", "Laura Nistor", "Gabriel Dinu", "Teodora Enache",
                "Sorin Vasile", "Camelia Oprea"
        };
        for (int i = 0; i < INITIAL_RECORD_COUNT; i++) {
            staffService.saveStaff(new SupportStaff(
                    null, names[i], roles[i % roles.length]));
        }
    }

    private void seedTechnicalOperators() {
        if (!isEmpty(technicalOperatorRepository)) return;
        Specialization[] specializations = Specialization.values();
        String[] names = {
                "Stefan Petrescu", "Raluca Florea", "Bogdan Preda", "Alina Voicu",
                "Daniel Ilie", "Oana Albu", "Victor Serban", "Corina Toma",
                "Dragos Cristea", "Mihaela Lungu"
        };
        for (int i = 0; i < INITIAL_RECORD_COUNT; i++) {
            staffService.saveStaff(new TechnicalOperator(
                    null, names[i], specializations[i % specializations.length]));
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
        LocalDateTime nextStart = LocalDateTime.now().plusDays(1).withHour(16).withMinute(0).withSecond(0).withNano(0);
        for (Screening existing : cinemaService.findAllScreenings()) {
            Movie movie = cinemaService.findMovieById(existing.getMovieId());
            if (movie != null) {
                LocalDateTime end = existing.getDate().plusMinutes(movie.getDurationMin()).plusHours(1);
                if (!end.isBefore(nextStart)) nextStart = end;
            }
        }

        for (int i = 0; i < INITIAL_RECORD_COUNT; i++) {
            Movie movie = movies.get(i % movies.size());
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

                Ticket ticket = new Ticket(
                        null,
                        screening.getId(),
                        eligibleCustomer.getId(),
                        seat.getId(),
                        25.0 + ticketNumber);

                bookingService.saveTicket(ticket);

                // Ultimul bilet (nr. 10) il marcam ca indisponibil ca sa arati la Edit ca nu poate fi modificat!
                if (ticketNumber == INITIAL_RECORD_COUNT) {
                    ticket.setAvailable(false);
                    ticketRepository.update(ticket);
                }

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

        for (int i = 0; i < INITIAL_RECORD_COUNT; i++) {
            Screening screening = screenings.get(i % screenings.size());
            Staff member = staff.get(i % staff.size());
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