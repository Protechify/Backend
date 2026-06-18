package com.vrbs.service;

import com.vrbs.management.CustomerManagement;
import com.vrbs.model.Customer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private CustomerManagement customerManagement;
    private int customerCounter;

    public CustomerService() {
        this.customerManagement = new CustomerManagement();
        String lastId = customerManagement.getLastCustomerId();
        if (lastId != null) {
            customerCounter = Integer.parseInt(lastId.substring(1)) + 1;
        } else {
            customerCounter = 1;
        }
    }

    public String generateCustomerId() {
        return "C" + String.format("%03d", customerCounter++);
    }

    public Customer buildCustomer(String firstName, String lastName, String email,
                                   String phone, String address, String driverLicenseNumber, String customerId) {
        return new Customer(customerId, firstName, lastName, email, phone, address, driverLicenseNumber);
    }

    public boolean addCustomer(Customer customer) {
        if (customerManagement.customerExists(customer.getCustomerId())) {
            return false;
        }
        return customerManagement.insertCustomer(customer);
    }

    public boolean updateCustomer(Customer customer) {
        if (!customerManagement.customerExists(customer.getCustomerId())) {
            return false;
        }
        return customerManagement.updateCustomer(customer);
    }

    public boolean deleteCustomer(String customerId) {
        if (!customerManagement.customerExists(customerId)) {
            return false;
        }
        return customerManagement.deleteCustomer(customerId);
    }

    public Customer getCustomerById(String customerId) {
        return customerManagement.getCustomerById(customerId);
    }

    public List<Customer> getAllCustomers() {
        return customerManagement.getAllCustomers();
    }

    public boolean customerExists(String customerId) {
        return customerManagement.customerExists(customerId);
    }
}
