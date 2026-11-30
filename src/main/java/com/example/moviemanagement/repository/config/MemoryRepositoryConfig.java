package com.example.moviemanagement.repository.config;

import com.example.moviemanagement.model.*;
import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.repository.memory.InMemoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("memory")
public class MemoryRepositoryConfig {

    @Bean
    public BaseRepository<Theatre> theatreRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<Hall> hallRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<Seat> seatRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<Movie> movieRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<Screening> screeningRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<Customer> customerRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<Ticket> ticketRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<SupportStaff> supportStaffRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<TechnicalOperator> technicalOperatorRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public BaseRepository<StaffAssignment> staffAssignmentRepository() {
        return new InMemoryRepository<>();
    }
}
