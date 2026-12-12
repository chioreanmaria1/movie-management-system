package com.example.moviemanagement.service;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final BaseRepository<Customer> customerRepository;
    private final BaseRepository<Ticket> ticketRepository;
    private final BaseRepository<Screening> screeningRepository;
    private final BaseRepository<Seat> seatRepository;
    private final BaseRepository<Movie> movieRepository;
    private final BaseRepository<Hall> hallRepository;


    public BookingService(BaseRepository<Customer> customerRepository, BaseRepository<Ticket> ticketRepository, BaseRepository<Screening> screeningRepository, BaseRepository<Seat> seatRepository, BaseRepository<Movie> movieRepository, BaseRepository<Hall> hallRepository) {
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
        this.screeningRepository = screeningRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
        this.hallRepository = hallRepository;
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
        if (screening == null){
            throw BusinessException.getException("screeningId","Screening doesn't exist!");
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

    private void populateScreeningSnapshots(Ticket ticket){
        if (ticket == null || ticket.getScreeningId() == null) {
            return;
        }
        Screening screening = screeningRepository.findById(ticket.getScreeningId());
        if (screening == null) {
            return;
        }

        ticket.setScreeningDate(screening.getDate());

        if (screening.getMovieId() != null) {
            Movie movie = movieRepository.findById(screening.getMovieId());
            if (movie != null) {
                ticket.setMovieTitle(movie.getTitle());
            }
        }

        if (screening.getHallId() != null) {
            Hall hall = hallRepository.findById(screening.getHallId());
            if (hall != null) {
                ticket.setHallName(hall.getName());
            }
        }
    }

    public void saveTicket(Ticket ticket){
        if (ticket != null) {
            ticket.setAvailable(true);
        }
        ticketValidation(ticket);
        populateScreeningSnapshots(ticket);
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
        populateScreeningSnapshots(ticket);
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

    //customer sorted by name or birthDate, ascending or descending
    public List<Customer> findCustomersSorted(String sortBy, boolean ascending) {
        Comparator<Customer> comparator;
        switch (sortBy) {
            case "name":
                comparator = (c1, c2) -> String.CASE_INSENSITIVE_ORDER.compare(c1.getName(), c2.getName());
                break;
            case "birthDate":
                comparator = (c1, c2) -> c1.getBirthDate().compareTo(c2.getBirthDate());
                break;
            default:
                throw BusinessException.getException("Invalid sortBy parameter: " + sortBy);
        }
        if (ascending) {
            return customerRepository.findAll().stream().sorted(comparator).collect(Collectors.toList());
        } else {
            return customerRepository.findAll().stream().sorted(comparator.reversed()).collect(Collectors.toList());
        }
    }

    //ticket sorted by price or screeningDate, ascending or descending
    public List<Ticket> findTicketsSorted(String sortBy, boolean ascending) {
        Comparator<Ticket> comparator;
        switch (sortBy) {
            case "price":
                comparator = (t1, t2) -> Double.compare(t1.getPrice(), t2.getPrice());
                break;
            case "screeningDate":
                comparator = (t1, t2) -> t1.getScreeningDate().compareTo(t2.getScreeningDate());
                break;
            default:
                throw BusinessException.getException("Invalid sortBy parameter: " + sortBy);
        }
        if (ascending) {
            return ticketRepository.findAll().stream().sorted(comparator).collect(Collectors.toList());
        } else {
            return ticketRepository.findAll().stream().sorted(comparator.reversed()).collect(Collectors.toList());
        }
    }
}


