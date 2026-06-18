package com.vrbs.controller;

import com.vrbs.dto.ApiResponse;
import com.vrbs.model.Customer;
import com.vrbs.service.CustomerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ApiResponse getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        return new ApiResponse(true, "Customers retrieved", customers);
    }

    @GetMapping("/{id}")
    public ApiResponse getCustomerById(@PathVariable String id) {
        Customer customer = customerService.getCustomerById(id);
        if (customer == null) return new ApiResponse(false, "Customer not found");
        return new ApiResponse(true, "Customer found", customer);
    }

    @PostMapping
    public ApiResponse addCustomer(@RequestBody Customer customer) {
        String id = customerService.generateCustomerId();
        customer.setCustomerId(id);
        boolean result = customerService.addCustomer(customer);
        if (result) {
            return new ApiResponse(true, "Customer registered successfully. ID: " + id, customer);
        }
        return new ApiResponse(false, "Failed to register customer");
    }

    @PutMapping("/{id}")
    public ApiResponse updateCustomer(@PathVariable String id, @RequestBody Customer customer) {
        customer.setCustomerId(id);
        boolean result = customerService.updateCustomer(customer);
        if (result) return new ApiResponse(true, "Customer updated successfully");
        return new ApiResponse(false, "Failed to update customer");
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteCustomer(@PathVariable String id) {
        boolean result = customerService.deleteCustomer(id);
        if (result) return new ApiResponse(true, "Customer deleted successfully");
        return new ApiResponse(false, "Failed to delete customer");
    }

    @PostMapping("/check")
    public ApiResponse checkCustomer(@RequestBody Customer body) {
        boolean exists = customerService.customerExists(body.getCustomerId());
        if (exists) {
            Customer customer = customerService.getCustomerById(body.getCustomerId());
            return new ApiResponse(true, "Customer found", customer);
        }
        return new ApiResponse(false, "Customer not found");
    }
}
