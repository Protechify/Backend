package com.vrbs.service;

import com.vrbs.management.BookingManagement;
import com.vrbs.model.Booking;
import com.vrbs.model.Customer;
import com.vrbs.model.Vehicle;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {

    BookingManagement bookingManagement;
    private VehicleService vehicleService;
    private CustomerService customerService;
    private int bookingCounter;

    public BookingService(VehicleService vehicleService, CustomerService customerService) {
        this.bookingManagement = new BookingManagement();
        this.vehicleService = vehicleService;
        this.customerService = customerService;
        String lastId = bookingManagement.getLastBookingId();
        if (lastId != null) {
            bookingCounter = Integer.parseInt(lastId.substring(2)) + 1;
        } else {
            bookingCounter = 1;
        }
    }

    public String generateBookingId() {
        return "BK" + String.format("%03d", bookingCounter++);
    }

    public String createBooking(String customerId, String vehicleId, Date pickupDate, Date returnDate) {
        if (!customerService.customerExists(customerId)) {
            return "Customer ID does not exist. Please register first.";
        }
        if (!vehicleService.vehicleExists(vehicleId)) {
            return "Vehicle ID does not exist.";
        }

        LocalDate todayLocal = LocalDate.now();
        LocalDate pickupLocal = pickupDate.toLocalDate();
        LocalDate returnLocal = returnDate.toLocalDate();

        if (pickupLocal.isBefore(todayLocal)) {
            return "Pickup date is in the past. Please choose today or a future date.";
        }
        if (!returnLocal.isAfter(pickupLocal)) {
            return "Return date must be after pickup date.";
        }

        if (bookingManagement.hasActiveBookingForVehicle(vehicleId, pickupDate, returnDate)) {
            return "This vehicle already has an active booking that overlaps your requested dates.";
        }

        String bookingId = generateBookingId();
        Customer customer = customerService.getCustomerById(customerId);
        Vehicle vehicle = vehicleService.getVehicleById(vehicleId);

        Booking booking = new Booking(bookingId, customer, vehicle,
                new Date(System.currentTimeMillis()), pickupDate, returnDate, "Confirmed");

        boolean result = bookingManagement.insertBooking(booking);
        if (result) {
            vehicleService.setVehicleStatusInternal(vehicleId, "Booked");
            return "SUCCESS:" + bookingId;
        }
        return "Failed to create booking.";
    }

    public boolean cancelBooking(String bookingId) {
        Booking booking = bookingManagement.getBookingById(bookingId);
        if (booking == null) return false;
        if (booking.getBookingStatus().equalsIgnoreCase("Cancelled")) return false;
        if (booking.getBookingStatus().equalsIgnoreCase("Completed")) return false;

        boolean result = bookingManagement.updateBookingStatus(bookingId, "Cancelled");
        if (result) {
            vehicleService.setVehicleStatusInternal(booking.getVehicleId(), "Available");
        }
        return result;
    }

    public boolean updateBookingStatus(String bookingId, String status) {
        if (!bookingManagement.bookingExists(bookingId)) return false;
        return bookingManagement.updateBookingStatus(bookingId, status);
    }

    public Booking getBookingById(String bookingId) {
        return bookingManagement.getBookingById(bookingId);
    }

    public List<Booking> getAllBookings() {
        return bookingManagement.getAllBookings();
    }

    public List<Booking> getBookingsByCustomer(String customerId) {
        return bookingManagement.getBookingsByCustomer(customerId);
    }

    public int calculateDays(Booking booking) {
        long diffMs = booking.getReturnDate().getTime() - booking.getPickupDate().getTime();
        return (int) (diffMs / (1000 * 60 * 60 * 24));
    }

    public boolean bookingExists(String bookingId) {
        return bookingManagement.bookingExists(bookingId);
    }

    public BookingManagement getBookingManagement() {
        return bookingManagement;
    }
}
