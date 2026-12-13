package com.example.moviemanagement.service;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.util.FilterUtils;
import com.example.moviemanagement.util.SortUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Predicate;

@Service
public class BookingService {
    private final BaseRepository<Customer> customerRepository;
    private final BaseRepository<Ticket> ticketRepository;
    private final BaseRepository<Screening> screeningRepository;
    private final BaseRepository<Seat> seatRepository;
    private final BaseRepository<Movie> movieRepository;

    private final Map<String, Comparator<Ticket>> ticketComparators = Map.of(
            "price", Comparator.comparingDouble(Ticket::getPrice),
            "screeningDate", Comparator.comparing(
                    this::getScreeningDate,
                    Comparator.nullsFirst(Comparator.naturalOrder())
            )
    );

    public BookingService(BaseRepository<Customer> customerRepository, BaseRepository<Ticket> ticketRepository, BaseRepository<Screening> screeningRepository, BaseRepository<Seat> seatRepository, BaseRepository<Movie> movieRepository) {
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
        this.screeningRepository = screeningRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
    }

    private LocalDateTime getScreeningDate(Ticket ticket) {
        if (ticket.getScreeningId() == null) {
            return null;
        }
        Screening screening = screeningRepository.findById(ticket.getScreeningId());
        return screening == null ? null : screening.getDate();
    }

    private void ticketValidation(Ticket ticket){
        if (ticket == null) {
            throw BusinessException.getException("Ticket cannot be null!");
        }
        if (ticket.getScreeningId() == null || ticket.getScreeningId().trim().isEmpty()) {
            throw BusinessException.getException("screeningId","Ticket must have a screeningId!");
        }
        if (ticket.getCustomerId() == null || ticket.getCustomerId().trim().isEmpty()) {
            throw  BusinessException.getException("customerId","Ticket must have a customerId!");
        }
        if (ticket.getSeatId() == null || ticket.getSeatId().trim().isEmpty()) {
            throw BusinessException.getException("seatId","Ticket must have a seatId!");
        }
        if (ticket.getPrice() <= 0) {
            throw BusinessException.getException("price","Ticket can't have a negative or zero value!");
        }

        Screening screening = screeningRepository.findById(ticket.getScreeningId());
        if (screening == null || !screening.isAvailable()){
            throw BusinessException.getException("screeningId","Screening doesn't exist or is unavailable!");
        }

        Customer customer = customerRepository.findById(ticket.getCustomerId());
        if (customer == null){
            throw  BusinessException.getException("customerId","Customer doesn't exist!");
        }

        Seat seat = seatRepository.findById(ticket.getSeatId());
        if (seat == null || !seat.isAvailable()){
            throw  BusinessException.getException("seatId","Seat doesn't exist or it is unavailable!");
        }

        if (seat.getHallId() == null || !seat.getHallId().equals(screening.getHallId())) {
            throw  BusinessException.getException("seatId","Seat doesn't belong to this hall!");
        }

        Movie movie = movieRepository.findById(screening.getMovieId());
        if (movie != null && !customer.canWatch(movie)){
            throw BusinessException.getException("customerId", "Customer is underaged and can't buy this ticket");
        }

        List<Ticket> screeningTickets = getTicketsByScreening(ticket.getScreeningId());
        for (Ticket ticket1: screeningTickets){
            if (!ticket1.getId().equals(ticket.getId()) && ticket1.getSeatId().equals(ticket.getSeatId())){
                throw BusinessException.getException("seatId", "Can't book a ticket for a seat that is already taken!");
            }
        }
    }

    public void saveTicket(Ticket ticket){
        if (ticket != null) {
            ticket.setAvailable(true);
        }
        ticketValidation(ticket);
        ticketRepository.save(ticket);
    }

    public void updateTicket(Ticket ticket){
        if (ticket == null) {
            throw BusinessException.getException("Ticket cannot be null!");
        }
        if (ticket.getId() == null || ticket.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update ticket without a valid id!");
        }
        Ticket existingTicket = ticketRepository.findById(ticket.getId());
        if (existingTicket == null) {
            throw BusinessException.getException("Ticket doesn't exist!");
        }
        ticket.setAvailable(existingTicket.isAvailable());
        if (!existingTicket.isAvailable()) {
            throw BusinessException.getException("available", "Cannot modify an unavailable (expired) ticket!");
        }
        ticket.setAvailable(existingTicket.isAvailable());
        ticketValidation(ticket);
        ticketRepository.update(ticket);
    }

    public void deleteTicket(String id){
        if (ticketRepository.findById(id) == null){
            throw BusinessException.getException("You can't delete a ticket that doesnt exist!");
        }
        ticketRepository.delete(id);
    }
    public List<Ticket> getTicketsByScreening(String screeningId){
        List<Ticket> screeningTickets = new ArrayList<>();
        if (screeningId == null) {
            return screeningTickets;
        }
        for (Ticket ticket: ticketRepository.findAll()){
            if (ticket != null && screeningId.equals(ticket.getScreeningId())){
                screeningTickets.add(ticket);
            }
        }
        return screeningTickets;
    }

    public Ticket findTicketById(String id){
        if (ticketRepository.findById(id) == null){
            throw BusinessException.getException("Ticket not found!");
        }
        return ticketRepository.findById(id);
    }

    public List<Ticket> findAllTickets(){
        return ticketRepository.findAll();
    }

    public List<Seat> findAvailableSeatsForScreening(String screeningId) {
        if (screeningId == null || screeningId.trim().isEmpty()) {
            return List.of();
        }
        Screening screening = screeningRepository.findById(screeningId);
        if (screening == null || screening.getHallId() == null) {
            return List.of();
        }

        Set<String> takenSeatIds = new HashSet<>();
        for (Ticket ticket : getTicketsByScreening(screeningId)) {
            if (ticket != null && ticket.getSeatId() != null) {
                takenSeatIds.add(ticket.getSeatId());
            }
        }

        List<Seat> availableSeats = new ArrayList<>();
        for (Seat seat : seatRepository.findAll()) {
            if (seat != null
                    && screening.getHallId().equals(seat.getHallId())
                    && seat.isAvailable()
                    && !takenSeatIds.contains(seat.getId())) {
                availableSeats.add(seat);
            }
        }
        return availableSeats;
    }


    //ticket sorted by price or screeningDate, ascending or descending
    public List<Ticket> findTicketsSorted(String sortBy, boolean ascending) {
        return SortUtils.sortEntities(findAllTickets(), sortBy, ascending ? "asc" : "desc", ticketComparators);
    }


    private Predicate<Ticket> getTicketFilterPredicate(
            LocalDate screeningDate,
            LocalTime screeningTime,
            String row,
            String column,
            Double minPrice,
            Double maxPrice,
            Boolean available
    ) {
        List<Predicate<Ticket>> predicates = new ArrayList<>();
        if (screeningDate != null) {
            predicates.add(ticket -> {
                if (ticket.getScreeningId() == null) {
                    return false;
                }
                Screening screening = screeningRepository.findById(ticket.getScreeningId());
                return screening != null
                        && screening.getDate() != null
                        && screening.getDate().toLocalDate().equals(screeningDate);
            });
        }
        if (screeningTime != null) {
            predicates.add(ticket -> {
                if (ticket.getScreeningId() == null) {
                    return false;
                }
                Screening screening = screeningRepository.findById(ticket.getScreeningId());
                return screening != null
                        && screening.getDate() != null
                        && screening.getDate().toLocalTime().truncatedTo(ChronoUnit.MINUTES)
                        .equals(screeningTime.truncatedTo(ChronoUnit.MINUTES));
            });
        }
        if (row != null && !row.isBlank()) {
            predicates.add(ticket -> {
                if (ticket.getSeatId() == null) {
                    return false;
                }
                Seat seat = seatRepository.findById(ticket.getSeatId());
                return seat != null
                        && seat.getRow() != null
                        && seat.getRow().toLowerCase().contains(row.trim().toLowerCase());
            });
        }
        if (column != null && !column.isBlank()) {
            predicates.add(ticket -> {
                if (ticket.getSeatId() == null) {
                    return false;
                }
                Seat seat = seatRepository.findById(ticket.getSeatId());
                return seat != null
                        && seat.getColumn() != null
                        && seat.getColumn().toLowerCase().contains(column.trim().toLowerCase());
            });
        }
        if (minPrice != null) {
            predicates.add(ticket -> ticket.getPrice() >= minPrice);
        }
        if (maxPrice != null) {
            predicates.add(ticket -> ticket.getPrice() <= maxPrice);
        }
        FilterUtils.addEqualsFilter(predicates, Ticket::isAvailable, available);
        return FilterUtils.combinePredicates(predicates);
    }

    public List<Ticket> findFilteredTickets(
            LocalDate screeningDate,
            LocalTime screeningTime,
            String row,
            String column,
            Double minPrice,
            Double maxPrice,
            Boolean available
    ) {
        return findAllTickets().stream()
                .filter(getTicketFilterPredicate(
                        screeningDate, screeningTime, row, column, minPrice, maxPrice, available))
                .toList();
    }

    public List<Ticket> findFilteredSortedTickets(
            LocalDate screeningDate,
            LocalTime screeningTime,
            String row,
            String column,
            Double minPrice,
            Double maxPrice,
            Boolean available,
            String sortBy,
            boolean ascending
    ) {
        return SortUtils.sortEntities(
                findFilteredTickets(screeningDate, screeningTime, row, column, minPrice, maxPrice, available),
                sortBy,
                ascending ? "asc" : "desc",
                ticketComparators
        );
    }
}
