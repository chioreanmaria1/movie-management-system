package com.example.moviemanagement.repository.config;

import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.repository.database.InDataBaseRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("mysql")
public class DataBaseRepositoryConfig {

    @Bean
    public BaseRepository<Theatre> theatreRepository(EntityManager entityManager){
        return new InDataBaseRepository<>(Theatre.class, entityManager);
    }

    @Bean
    public BaseRepository<Hall> hallRepository(EntityManager entityManager){
        return new InDataBaseRepository<>(Hall.class, entityManager);
    }

    @Bean
    public BaseRepository<Seat> seatRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(Seat.class, entityManager);
    }

    @Bean
    public BaseRepository<Movie> movieRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(Movie.class, entityManager);
    }

    @Bean
    public BaseRepository<Screening> screeningRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(Screening.class, entityManager);
    }

    @Bean
    public BaseRepository<Customer> customerRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(Customer.class, entityManager);
    }

    @Bean
    public BaseRepository<Ticket> ticketRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(Ticket.class, entityManager);
    }

    @Bean
    public BaseRepository<SupportStaff> supportStaffRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(SupportStaff.class, entityManager);
    }

    @Bean
    public BaseRepository<TechnicalOperator> technicalOperatorRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(TechnicalOperator.class, entityManager);
    }

    @Bean
    public BaseRepository<StaffAssignment> staffAssignmentRepository(EntityManager entityManager) {
        return new InDataBaseRepository<>(StaffAssignment.class, entityManager);
    }
}