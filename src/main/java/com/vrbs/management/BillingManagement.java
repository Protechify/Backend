package com.vrbs.management;

import com.vrbs.model.Billing;
import com.vrbs.model.Booking;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingManagement {

    public boolean insertInvoice(Billing billing) {
        String sql = "INSERT INTO Billing(bookingId,totalDays,totalAmount,paymentDate,paymentMode) VALUES(?,?,?,?,?)";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, billing.getBookingId());
            ps.setInt(2, billing.getTotalDays());
            ps.setDouble(3, billing.getTotalAmount());
            ps.setDate(4, billing.getPaymentDate());
            ps.setString(5, billing.getPaymentMode());
            ps.executeUpdate();

            ResultSet generatedKeys = ps.getGeneratedKeys();
            if (generatedKeys.next()) {
                billing.setInvoiceId(generatedKeys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error inserting invoice: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean invoiceExistsForBooking(String bookingId) {
        String sql = "SELECT invoiceId FROM Billing WHERE bookingId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public Billing getBillByBookingId(String bookingId, Booking booking) {
        String sql = "SELECT * FROM Billing WHERE bookingId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Billing(
                    rs.getInt("invoiceId"),
                    booking,
                    rs.getInt("totalDays"),
                    rs.getDouble("totalAmount"),
                    rs.getDate("paymentDate"),
                    rs.getString("paymentMode")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bill: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    public Billing getBillByInvoiceId(int invoiceId, Booking booking) {
        String sql = "SELECT * FROM Billing WHERE invoiceId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Billing(
                    rs.getInt("invoiceId"),
                    booking,
                    rs.getInt("totalDays"),
                    rs.getDouble("totalAmount"),
                    rs.getDate("paymentDate"),
                    rs.getString("paymentMode")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bill: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    public List<Billing> getAllInvoices(BookingManagement bookingManagement) {
        List<Billing> list = new ArrayList<>();
        String sql = "SELECT * FROM Billing";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Booking booking = bookingManagement.getBookingById(rs.getString("bookingId"));
                list.add(new Billing(
                    rs.getInt("invoiceId"),
                    booking,
                    rs.getInt("totalDays"),
                    rs.getDouble("totalAmount"),
                    rs.getDate("paymentDate"),
                    rs.getString("paymentMode")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching invoices: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }
}
