package com.vrbs.controller;

import com.vrbs.dto.ApiResponse;
import com.vrbs.dto.BookingRequest;
import com.vrbs.model.Booking;
import com.vrbs.service.BookingService;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResponse getAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        return new ApiResponse(true, "Bookings retrieved", bookings);
    }

    @GetMapping("/{id}")
    public ApiResponse getBookingById(@PathVariable String id) {
        Booking booking = bookingService.getBookingById(id);
        if (booking == null) return new ApiResponse(false, "Booking not found");
        return new ApiResponse(true, "Booking found", booking);
    }

    @GetMapping("/customer/{customerId}")
    public ApiResponse getBookingsByCustomer(@PathVariable String customerId) {
        List<Booking> bookings = bookingService.getBookingsByCustomer(customerId);
        return new ApiResponse(true, "Bookings retrieved", bookings);
    }

    @PostMapping
    public ApiResponse createBooking(@RequestBody BookingRequest request) {
        String pickupDate = request.getPickupDate();
        String returnDate = request.getReturnDate();
        String customerId = request.getCustomerId();
        String vehicleId = request.getVehicleId();

        if (customerId == null || vehicleId == null || pickupDate == null || returnDate == null) {
            return new ApiResponse(false, "customerId, vehicleId, pickupDate, returnDate are required");
        }

        try {
            Date pickup = Date.valueOf(pickupDate);
            Date ret = Date.valueOf(returnDate);
            String result = bookingService.createBooking(customerId, vehicleId, pickup, ret);

            if (result.startsWith("SUCCESS:")) {
                String bookingId = result.substring(8);
                return new ApiResponse(true, "Booking created successfully. ID: " + bookingId, bookingService.getBookingById(bookingId));
            }
            return new ApiResponse(false, result);
        } catch (IllegalArgumentException e) {
            return new ApiResponse(false, "Invalid date format. Use yyyy-MM-dd.");
        }
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse cancelBooking(@PathVariable String id) {
        boolean result = bookingService.cancelBooking(id);
        if (result) return new ApiResponse(true, "Booking cancelled successfully");
        return new ApiResponse(false, "Failed to cancel booking");
    }
}
