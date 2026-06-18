package com.vrbs.controller;

import com.vrbs.dto.ApiResponse;
import com.vrbs.dto.InvoiceRequest;
import com.vrbs.model.Billing;
import com.vrbs.service.BillingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping
    public ApiResponse getAllInvoices() {
        List<Billing> invoices = billingService.getAllInvoices();
        return new ApiResponse(true, "Invoices retrieved", invoices);
    }

    @GetMapping("/booking/{bookingId}")
    public ApiResponse getBillByBookingId(@PathVariable String bookingId) {
        Billing bill = billingService.getBillByBookingId(bookingId);
        if (bill == null) return new ApiResponse(false, "No invoice found for this booking");
        return new ApiResponse(true, "Invoice found", bill);
    }

    @PostMapping("/generate")
    public ApiResponse generateInvoice(@RequestBody InvoiceRequest request) {
        String result = billingService.generateInvoice(request.getBookingId(), request.getPaymentMode());
        if (result.startsWith("SUCCESS:")) {
            String[] parts = result.split(":");
            return new ApiResponse(true, "Invoice generated successfully. Invoice ID: " + parts[1],
                    billingService.getBillByBookingId(request.getBookingId()));
        }
        return new ApiResponse(false, result);
    }
}
