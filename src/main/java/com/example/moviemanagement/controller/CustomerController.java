package com.example.moviemanagement.controller;

import com.example.moviemanagement.exception.BusinessException;
import com.example.moviemanagement.exception.ErrorLogic;
import com.example.moviemanagement.model.Customer;
import com.example.moviemanagement.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String findAllCustomers(Model model){
        model.addAttribute("customers", customerService.findAllCustomers());
        return "customer/index";
    }

    @GetMapping("/new")
    public String createCustomer(Model model){
        model.addAttribute("customer", new Customer());
        return "customer/form";
    }

    @PostMapping
    public String saveCustomer(@Valid @ModelAttribute Customer customer, BindingResult bindingResult){
        if (bindingResult.hasErrors()){
            return "customer/form";
        }
        try {
            customerService.saveCustomer(customer);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "customer/form";
        }
        return "redirect:/customers";
    }

    @PostMapping("/{id}/delete")
    public String deleteCustomer(@PathVariable String id){
        customerService.deleteCustomer(id);
        return "redirect:/customers";
    }

    @GetMapping("/{id}")
    public String details(Model model, @PathVariable String id){
        model.addAttribute("customer", customerService.findCustomerById(id));
        model.addAttribute("tickets", customerService.findTicketsByCustomerId(id));
        return "customer/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable String id){
        model.addAttribute("customer", customerService.findCustomerById(id));
        return "customer/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCustomer(@PathVariable String id, @Valid @ModelAttribute Customer customer, BindingResult bindingResult){
        customer.setId(id);
        if (bindingResult.hasErrors()){
            return "customer/edit";
        }
        try {
            customerService.updateCustomer(customer);
        } catch (BusinessException e) {
            ErrorLogic.addError(bindingResult, e);
            return "customer/edit";
        }
        return "redirect:/customers";
    }
}
