package com.example.moviemanagement.service;
import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.model.Customer;
import com.example.moviemanagement.model.Theatre;
import com.example.moviemanagement.model.Ticket;
import com.example.moviemanagement.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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

    //getComparator takes a sortField, sortType, and a map of comparators. It returns the appropriate comparator based on the sortField and sortType.
    // If the sortField is invalid, it throws a BusinessException.
    public <T> Comparator<T> getComparator(String sortField, String sortType, Map<String, Comparator<T>> comparatorsByField) {
        if (sortField == null || sortField.isBlank()) {
            return null;
        }

        Comparator<T> comparator = comparatorsByField.get(sortField);
        if (comparator == null) {
            throw BusinessException.getException("Invalid sortField parameter: " + sortField);
        }

        return "desc".equalsIgnoreCase(sortType) ? comparator.reversed() : comparator;
    }

    //sortEntities takes a list of entities, a sortField, a sortType, and a map of comparators. It returns the sorted list of entities based on the provided parameters.
    public <T> List<T> sortEntities(List<T> entities, String sortField, String sortType, Map<String, Comparator<T>> comparatorsOfEntity){
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        Comparator<T> comparator = getComparator(sortField, sortType, comparatorsOfEntity);
        if (comparator == null) {
            return entities.stream()
                    .filter(Objects::nonNull)  //elimina elementele = null
                    .toList();
        }
        return entities.stream()
                .filter(Objects::nonNull)
                .sorted(comparator) //sorteaza dp comparatorul nostru
                .toList();
    }


    //customer sorted by name or birthDate, ascending or descending
    public List<Customer> findCustomersSorted(String sortField, boolean ascending) { return sortEntities(findAllCustomers(), sortField, ascending ? "asc" : "desc", customerComparators); }
    }