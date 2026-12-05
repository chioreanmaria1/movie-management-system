package com.example.moviemanagement.service;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import org.springframework.stereotype.Service;
import com.example.moviemanagement.exception.BusinessException;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {
    private final BaseRepository<Customer> customerRepository;
    private final BaseRepository<Ticket> ticketRepository;
    private final BaseRepository<Screening> screeningRepository;
    private final BaseRepository<Seat> seatRepository;
    private final BaseRepository<Movie> movieRepository;


    public BookingService(BaseRepository<Customer> customerRepository, BaseRepository<Ticket> ticketRepository, BaseRepository<Screening> screeningRepository, BaseRepository<Seat> seatRepository, BaseRepository<Movie> movieRepository) {
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
        this.screeningRepository = screeningRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
    }

    private void ticketValidation(Ticket ticket){
        if (ticket == null) {
            throw BusinessException.getException("id", "Ticket cannot be null!");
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
            throw   BusinessException.getException("movieId","Customer is underaged and can't but this ticket");
        }

        List<Ticket> screeningTickets = getTicketsByScreening(ticket.getScreeningId());
        for (Ticket ticket1: screeningTickets){
            if (!ticket1.getId().equals(ticket.getId()) && ticket1.getSeatId().equals(ticket.getSeatId())){
                throw BusinessException.getException("id","Can't book a ticket for a seat that is already taken!");
            }
        }
    }

    public void saveTicket(Ticket ticket){
        ticketValidation(ticket);
        ticketRepository.save(ticket);
    }

    public void updateTicket(Ticket ticket){
        ticketValidation(ticket);
        if (ticket.getId() == null || ticket.getId().trim().isEmpty()) {
            throw  BusinessException.getException("id","Cannot update ticket without a valid id!");
        }
        if (findTicketById(ticket.getId()) == null) {
            throw BusinessException.getException("id","Ticket doesn't exist!");
        }
        ticketRepository.update(ticket);
    }

    public void deleteTicket(String id){
        if (ticketRepository.findById(id) == null){
            throw BusinessException.getException("id","You can't delete a ticket that doesnt exist!");
        }
        ticketRepository.delete(id);
    }
    public List<Ticket> getTicketsByScreening(String screeningId){
        List <Ticket> screeningTickets = new ArrayList<>();
        for (Ticket ticket: ticketRepository.findAll()){
            if (ticket.getScreeningId().equals(screeningId)){
                screeningTickets.add(ticket);
            }
        }
        return screeningTickets;
    }

    public Ticket findTicketById(String id){
        if (ticketRepository.findById(id) == null){
            throw BusinessException.getException("id","Ticket not found!");
        }
        return ticketRepository.findById(id);
    }

    public List<Ticket> findAllTickets(){
        return ticketRepository.findAll();
    }



}