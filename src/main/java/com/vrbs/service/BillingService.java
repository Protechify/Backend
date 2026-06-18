package com.vrbs.service;

import com.vrbs.management.BillingManagement;
import com.vrbs.model.Billing;
import com.vrbs.model.Booking;
import com.vrbs.model.Vehicle;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.List;

@Service
public class BillingService {

    private BillingManagement billingManagement;
    private BookingService bookingService;
    private VehicleService vehicleService;

    public BillingService(BookingService bookingService, VehicleService vehicleService) {
        this.billingManagement = new BillingManagement();
        this.bookingService = bookingService;
        this.vehicleService = vehicleService;
    }

    public String generateInvoice(String bookingId, String paymentMode) {
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) return "Booking ID not found.";
        if (booking.getBookingStatus().equalsIgnoreCase("Cancelled"))
            return "Cannot generate invoice for a cancelled booking.";
        if (billingManagement.invoiceExistsForBooking(bookingId))
            return "Invoice already exists for this booking.";

        Date today = new Date(System.currentTimeMillis());

        Vehicle vehicle = vehicleService.getVehicleById(booking.getVehicleId());
        if (vehicle == null) return "Vehicle not found.";

        int totalDays = bookingService.calculateDays(booking);
        double totalAmount = totalDays * vehicle.getDailyRate();
        Date paymentDate = new Date(System.currentTimeMillis());

        Billing billing = new Billing(booking, totalDays, totalAmount, paymentDate, paymentMode);
        boolean result = billingManagement.insertInvoice(billing);
        if (result) {
            bookingService.updateBookingStatus(bookingId, "Completed");
            vehicleService.setVehicleStatusInternal(booking.getVehicleId(), "Available");
            return "SUCCESS:" + billing.getInvoiceId() + ":" + totalAmount + ":" + totalDays;
        }
        return "Failed to generate invoice.";
    }

    public Billing getBillByBookingId(String bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) return null;
        return billingManagement.getBillByBookingId(bookingId, booking);
    }

    public Billing getBillByInvoiceId(int invoiceId) {
        return billingManagement.getBillByInvoiceId(invoiceId, null);
    }

    public List<Billing> getAllInvoices() {
        return billingManagement.getAllInvoices(bookingService.getBookingManagement());
    }
}
