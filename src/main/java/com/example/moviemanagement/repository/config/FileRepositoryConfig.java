package com.example.moviemanagement.repository.config;

import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.repository.file.InFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tools.jackson.databind.ObjectMapper;

@Configuration
@Profile("file")
public class FileRepositoryConfig {

    @Bean
    public BaseRepository<Theatre> theatreRepository(
            @Value("${repository.theatres.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Theatre.class, objectMapper);
    }

    @Bean
    public BaseRepository<Hall> hallRepository(
            @Value("${repository.halls.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Hall.class, objectMapper);
    }

    @Bean
    public BaseRepository<Seat> seatRepository(
            @Value("${repository.seats.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Seat.class, objectMapper);
    }

    @Bean
    public BaseRepository<Movie> movieRepository(
            @Value("${repository.movies.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Movie.class, objectMapper);
    }

    @Bean
    public BaseRepository<Screening> screeningRepository(
            @Value("${repository.screenings.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Screening.class, objectMapper);
    }

    @Bean
    public BaseRepository<Customer> customerRepository(
            @Value("${repository.customers.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Customer.class, objectMapper);
    }

    @Bean
    public BaseRepository<Ticket> ticketRepository(
            @Value("${repository.tickets.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, Ticket.class, objectMapper);
    }

    @Bean
    public BaseRepository<SupportStaff> supportStaffRepository(
            @Value("${repository.support-staff.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, SupportStaff.class, objectMapper);
    }

    @Bean
    public BaseRepository<TechnicalOperator> technicalOperatorRepository(
            @Value("${repository.technical-operators.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, TechnicalOperator.class, objectMapper);
    }

    @Bean
    public BaseRepository<StaffAssignment> staffAssignmentRepository(
            @Value("${repository.staff-assignments.file}") String path,
            ObjectMapper objectMapper) {
        return new InFileRepository<>(path, StaffAssignment.class, objectMapper);
    }
}
