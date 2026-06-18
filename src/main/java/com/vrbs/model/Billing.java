package com.vrbs.model;

import java.sql.Date;

public class Billing {
    private int invoiceId;
    private Booking booking;
    private int totalDays;
    private double totalAmount;
    private Date paymentDate;
    private String paymentMode;

    public Billing() {}

    public Billing(int invoiceId, Booking booking, int totalDays,
                   double totalAmount, Date paymentDate, String paymentMode) {
        this.invoiceId = invoiceId;
        this.booking = booking;
        this.totalDays = totalDays;
        this.totalAmount = totalAmount;
        this.paymentDate = paymentDate;
        this.paymentMode = paymentMode;
    }

    public Billing(Booking booking, int totalDays, double totalAmount,
                   Date paymentDate, String paymentMode) {
        this.booking = booking;
        this.totalDays = totalDays;
        this.totalAmount = totalAmount;
        this.paymentDate = paymentDate;
        this.paymentMode = paymentMode;
    }

    public int getInvoiceId() { return invoiceId; }
    public Booking getBooking() { return booking; }
    public String getBookingId() { return booking != null ? booking.getBookingId() : null; }
    public int getTotalDays() { return totalDays; }
    public double getTotalAmount() { return totalAmount; }
    public Date getPaymentDate() { return paymentDate; }
    public String getPaymentMode() { return paymentMode; }

    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public void setTotalDays(int totalDays) { this.totalDays = totalDays; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    @Override
    public String toString() {
        return "Invoice ID: " + invoiceId +
               "\nBooking ID: " + getBookingId() +
               "\nTotal Days: " + totalDays +
               "\nTotal Amount: Rs." + totalAmount +
               "\nPayment Date: " + paymentDate +
               "\nPayment Mode: " + paymentMode;
    }
}
