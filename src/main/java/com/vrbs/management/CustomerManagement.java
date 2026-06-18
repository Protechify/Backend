package com.vrbs.management;

import com.vrbs.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerManagement {

    public boolean insertCustomer(Customer customer) {
        String sql = "INSERT INTO Customer VALUES(?,?,?,?,?,?,?)";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getCustomerId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getLastName());
            ps.setString(4, customer.getEmail());
            ps.setString(5, customer.getPhone());
            ps.setString(6, customer.getAddress());
            ps.setString(7, customer.getDriverLicenseNumber());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error inserting customer: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean customerExists(String customerId) {
        String sql = "SELECT customerId FROM Customer WHERE customerId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE Customer SET firstName=?, lastName=?, email=?, phone=?, address=?, driverLicenseNumber=? WHERE customerId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getAddress());
            ps.setString(6, customer.getDriverLicenseNumber());
            ps.setString(7, customer.getCustomerId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public Customer getCustomerById(String customerId) {
        String sql = "SELECT * FROM Customer WHERE customerId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Customer(
                    rs.getString("customerId"),
                    rs.getString("firstName"),
                    rs.getString("lastName"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("address"),
                    rs.getString("driverLicenseNumber")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching customer: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM Customer ORDER BY customerId";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(
                    rs.getString("customerId"),
                    rs.getString("firstName"),
                    rs.getString("lastName"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("address"),
                    rs.getString("driverLicenseNumber")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching customers: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public boolean deleteCustomer(String customerId) {
        String sql = "DELETE FROM Customer WHERE customerId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public String getLastCustomerId() {
        String sql = "SELECT customerId FROM Customer ORDER BY customerId DESC LIMIT 1";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("customerId");
        } catch (SQLException e) {
            System.out.println("Error fetching last customer ID: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }
}
