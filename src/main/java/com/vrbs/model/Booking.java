package com.vrbs.model;

import java.sql.Date;

public class Booking {
    private String bookingId;
    private Customer customer;
    private Vehicle vehicle;
    private Date bookingDate;
    private Date pickupDate;
    private Date returnDate;
    private String bookingStatus;

    public Booking() {}

    public Booking(String bookingId, Customer customer, Vehicle vehicle,
                   Date bookingDate, Date pickupDate, Date returnDate, String bookingStatus) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.bookingDate = bookingDate;
        this.pickupDate = pickupDate;
        this.returnDate = returnDate;
        this.bookingStatus = bookingStatus;
    }

    public String getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public String getCustomerId() { return customer != null ? customer.getCustomerId() : null; }
    public String getVehicleId() { return vehicle != null ? vehicle.getVehicleId() : null; }
    public Date getBookingDate() { return bookingDate; }
    public Date getPickupDate() { return pickupDate; }
    public Date getReturnDate() { return returnDate; }
    public String getBookingStatus() { return bookingStatus; }

    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public void setBookingDate(Date bookingDate) { this.bookingDate = bookingDate; }
    public void setPickupDate(Date pickupDate) { this.pickupDate = pickupDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public long getDurationDays() {
        long diff = returnDate.getTime() - pickupDate.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId +
               "\nCustomer: " + (customer != null ? customer.getFullName() : "N/A") +
               "\nCustomer ID: " + getCustomerId() +
               "\nVehicle: " + (vehicle != null ? vehicle.getFullName() : "N/A") +
               "\nVehicle ID: " + getVehicleId() +
               "\nBooking Date: " + bookingDate +
               "\nPickup Date: " + pickupDate +
               "\nReturn Date: " + returnDate +
               "\nStatus: " + bookingStatus;
    }
}
