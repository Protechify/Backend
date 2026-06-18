package com.vrbs.management;

import com.vrbs.model.Booking;
import com.vrbs.model.Customer;
import com.vrbs.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingManagement {

    private CustomerManagement customerManagement = new CustomerManagement();
    private VehicleManagement vehicleManagement = new VehicleManagement();

    public boolean insertBooking(Booking booking) {
        String sql = "INSERT INTO Booking VALUES(?,?,?,?,?,?,?)";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, booking.getBookingId());
            ps.setString(2, booking.getCustomerId());
            ps.setString(3, booking.getVehicleId());
            ps.setDate(4, booking.getBookingDate());
            ps.setDate(5, booking.getPickupDate());
            ps.setDate(6, booking.getReturnDate());
            ps.setString(7, booking.getBookingStatus());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error inserting booking: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean bookingExists(String bookingId) {
        String sql = "SELECT bookingId FROM Booking WHERE bookingId=?";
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

    public boolean hasActiveBookingForVehicle(String vehicleId, Date pickupDate, Date returnDate) {
        String sql = "SELECT bookingId FROM Booking " +
                     "WHERE vehicleId=? " +
                     "AND bookingStatus != 'Cancelled' " +
                     "AND pickupDate < ? AND returnDate > ?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) { System.out.println("No DB connection."); return false; }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleId);
            ps.setDate(2, returnDate);
            ps.setDate(3, pickupDate);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error checking vehicle booking conflict: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean updateBookingStatus(String bookingId, String status) {
        String sql = "UPDATE Booking SET bookingStatus=? WHERE bookingId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, bookingId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating booking status: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public Booking getBookingById(String bookingId) {
        String sql = "SELECT * FROM Booking WHERE bookingId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Customer customer = customerManagement.getCustomerById(rs.getString("customerId"));
                Vehicle vehicle = vehicleManagement.getVehicleById(rs.getString("vehicleId"));
                return new Booking(
                    rs.getString("bookingId"),
                    customer,
                    vehicle,
                    rs.getDate("bookingDate"),
                    rs.getDate("pickupDate"),
                    rs.getDate("returnDate"),
                    rs.getString("bookingStatus")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching booking: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM Booking ORDER BY bookingDate DESC";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Customer customer = customerManagement.getCustomerById(rs.getString("customerId"));
                Vehicle vehicle = vehicleManagement.getVehicleById(rs.getString("vehicleId"));
                list.add(new Booking(
                    rs.getString("bookingId"),
                    customer,
                    vehicle,
                    rs.getDate("bookingDate"),
                    rs.getDate("pickupDate"),
                    rs.getDate("returnDate"),
                    rs.getString("bookingStatus")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bookings: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public List<Booking> getBookingsByCustomer(String customerId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM Booking WHERE customerId=? ORDER BY bookingDate DESC";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Customer customer = customerManagement.getCustomerById(customerId);
                Vehicle vehicle = vehicleManagement.getVehicleById(rs.getString("vehicleId"));
                list.add(new Booking(
                    rs.getString("bookingId"),
                    customer,
                    vehicle,
                    rs.getDate("bookingDate"),
                    rs.getDate("pickupDate"),
                    rs.getDate("returnDate"),
                    rs.getString("bookingStatus")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bookings by customer: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public String getLastBookingId() {
        String sql = "SELECT bookingId FROM Booking ORDER BY bookingId DESC LIMIT 1";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("bookingId");
        } catch (SQLException e) {
            System.out.println("Error fetching last booking ID: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }
}
