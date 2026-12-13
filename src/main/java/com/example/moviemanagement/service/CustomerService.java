package com.example.moviemanagement.service;
import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.Customer;
import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

import static com.example.moviemanagement.util.FilterUtils.*;
import static com.example.moviemanagement.util.SortUtils.sortEntities;

@Service
public class CustomerService {
    private final BaseRepository<Customer> customerRepository;
    private final BaseRepository<Ticket> ticketRepository;

    public CustomerService(BaseRepository<Customer> customerRepository, BaseRepository<Ticket> ticketRepository) {
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
    }

    private void customerValidation(Customer customer){
        if (customer == null) {
            throw BusinessException.getException("Customer cannot be null!");
        }
        if(customer.getName() == null || customer.getName().trim().isEmpty()){
            throw BusinessException.getException("name", "Customer's name cannot be empty!");
        }
        if (customer.getBirthDate() == null){
            throw BusinessException.getException("birthDate", "Customer has to insert a date!");
        }
    }

    public void saveCustomer(Customer customer){
        customerValidation(customer);
        customerRepository.save(customer);
    }

    public void updateCustomer(Customer customer){
        customerValidation(customer);
        if (customer.getId() == null || customer.getId().trim().isEmpty()) {
            throw BusinessException.getException("Cannot update customer without a valid id!");
        }
        if (findCustomerById(customer.getId()) == null) {
            throw BusinessException.getException("Customer with id " + customer.getId() + " does not exist!");
        }
        customerRepository.update(customer);
    }

    public List<Customer> findAllCustomers(){
        return customerRepository.findAll();
    }

    public Customer findCustomerById(String id){
        return customerRepository.findById(id);
    }

    public List<Ticket> findTicketsByCustomerId(String customerId){
        List<Ticket> result = new ArrayList<>();
        for(Ticket ticket: ticketRepository.findAll()){
            if(ticket.getCustomerId().equals(customerId)){
                result.add(ticket);
            }
        }
        return result;
    }

    public void deleteCustomer(String id){
        if(findCustomerById(id) == null){
            throw BusinessException.getException("You can't delete a customer that does not exist!");
        }
        if(!findTicketsByCustomerId(id).isEmpty()){
            throw BusinessException.getException("You can't delete customer with id "+id+" because it has tickets");
        }
        customerRepository.delete(id);
    }

    public int ticketsOfCustomer(String customerId){
        return findTicketsByCustomerId(customerId).size();
    }

    public List<Customer> findCustomersWithMinTickets(int minimum){
        if (minimum < 0) {
            throw BusinessException.getException("Minimum number of tickets cannot be negative!");
        }
        List<Customer> result = new ArrayList<>();
        for(Customer customer: customerRepository.findAll()){
            if(ticketsOfCustomer(customer.getId())>=minimum){
                result.add(customer);
            }
        }
        return result;
    }

    //comparators for sorting customers by name or birthDate
    private static final Map<String, Comparator<Customer>> customerComparators = Map.of(
            "name", Comparator.comparing(Customer::getName, String.CASE_INSENSITIVE_ORDER),
            "birthDate", Comparator.comparing(Customer::getBirthDate)
    );

    //customer sorted by name or birthDate, ascending or descending
    public List<Customer> findCustomersSorted(String sortField, boolean ascending) { return sortEntities(findAllCustomers(), sortField, ascending ? "asc" : "desc", customerComparators); }

    //function that returns a predicate for filtering customers based on name and birthDate
    private Predicate<Customer> getCustomerFilterPredicate(String name, Integer birthYear) {
        List<Predicate<Customer>> predicates = new ArrayList<>();
        addContainsIgnoreCase(predicates, Customer::getName, name);
        addEqualsFilter(predicates, c->c.getBirthDate().getYear(), birthYear);
        return combinePredicates(predicates);
    }

    //function that returns a list of customers filtered by name and birthDate
    public List<Customer> findFilteredCustomers(String name, Integer birthYear){
        return findAllCustomers().stream()
                .filter(getCustomerFilterPredicate(name, birthYear))
                .toList();
    }

    //function that returns a list of customers filtered by name and birthDate, and sorted by sortField and ascending
    public List<Customer> findFilteredSortedCustomers(String name, Integer birthYear, String sortField, boolean ascending){
        List<Customer> filteredCustomers = findFilteredCustomers(name, birthYear);
        return sortEntities(filteredCustomers, sortField, ascending ? "asc" : "desc", customerComparators);
    }
}

