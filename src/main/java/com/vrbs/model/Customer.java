package com.vrbs.model;

public class Customer {
    private String customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String driverLicenseNumber;

    public Customer() {}

    public Customer(String customerId, String firstName, String lastName,
                    String email, String phone, String address, String driverLicenseNumber) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.driverLicenseNumber = driverLicenseNumber;
    }

    public String getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getDriverLicenseNumber() { return driverLicenseNumber; }

    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setDriverLicenseNumber(String driverLicenseNumber) { this.driverLicenseNumber = driverLicenseNumber; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "Customer ID: " + customerId +
               "\nName: " + firstName + " " + lastName +
               "\nEmail: " + email +
               "\nPhone: " + phone +
               "\nAddress: " + address +
               "\nLicense: " + driverLicenseNumber;
    }
}
