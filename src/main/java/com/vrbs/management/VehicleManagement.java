package com.vrbs.management;

import com.vrbs.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleManagement {

    public boolean insertVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO Vehicle VALUES(?,?,?,?,?,?,?,?,?)";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicle.getVehicleId());
            ps.setString(2, vehicle.getMake());
            ps.setString(3, vehicle.getModel());
            ps.setInt(4, vehicle.getYear());
            ps.setString(5, vehicle.getVehicleType());
            ps.setString(6, vehicle.getLicensePlateNumber());
            ps.setDouble(7, vehicle.getDailyRate());
            ps.setString(8, vehicle.getStatus());
            ps.setInt(9, vehicle.getMileage());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error inserting vehicle: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean vehicleExists(String vehicleId) {
        String sql = "SELECT vehicleId FROM Vehicle WHERE vehicleId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean updateVehicleStatus(String vehicleId, String status) {
        String sql = "UPDATE Vehicle SET status=? WHERE vehicleId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, vehicleId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating vehicle status: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean updateVehicle(Vehicle vehicle) {
        String sql = "UPDATE Vehicle SET make=?, model=?, year=?, vehicleType=?, licensePlateNumber=?, dailyRate=?, mileage=? WHERE vehicleId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicle.getMake());
            ps.setString(2, vehicle.getModel());
            ps.setInt(3, vehicle.getYear());
            ps.setString(4, vehicle.getVehicleType());
            ps.setString(5, vehicle.getLicensePlateNumber());
            ps.setDouble(6, vehicle.getDailyRate());
            ps.setInt(7, vehicle.getMileage());
            ps.setString(8, vehicle.getVehicleId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating vehicle: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public Vehicle getVehicleById(String vehicleId) {
        String sql = "SELECT * FROM Vehicle WHERE vehicleId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return buildVehicle(rs);
        } catch (SQLException e) {
            System.out.println("Error fetching vehicle: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle ORDER BY vehicleId";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(buildVehicle(rs));
        } catch (SQLException e) {
            System.out.println("Error fetching vehicles: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public List<Vehicle> getVehiclesByType(String vehicleType) {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle WHERE vehicleType=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleType);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(buildVehicle(rs));
        } catch (SQLException e) {
            System.out.println("Error fetching vehicles by type: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public List<Vehicle> getVehiclesByStatus(String status) {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle WHERE status=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(buildVehicle(rs));
        } catch (SQLException e) {
            System.out.println("Error fetching vehicles by status: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public List<Vehicle> getVehiclesByMake(String make) {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle WHERE make=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, make);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(buildVehicle(rs));
        } catch (SQLException e) {
            System.out.println("Error fetching vehicles by make: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public List<Vehicle> getVehiclesByModel(String model) {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle WHERE model=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return list;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, model);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(buildVehicle(rs));
        } catch (SQLException e) {
            System.out.println("Error fetching vehicles by model: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public List<Vehicle> getVehiclesAvailableForDates(Date pickupDate, Date returnDate) {
        List<Vehicle> available = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle WHERE status != 'In Service'";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return available;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Vehicle v = buildVehicle(rs);
                if (!hasOverlappingBooking(v.getVehicleId(), pickupDate, returnDate, conn)) {
                    available.add(v);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching vehicles available for dates: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return available;
    }

    private boolean hasOverlappingBooking(String vehicleId, Date pickup, Date ret, Connection conn) {
        String sql = "SELECT 1 FROM Booking WHERE vehicleId=? AND bookingStatus != 'Cancelled' " +
                     "AND pickupDate < ? AND returnDate > ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleId);
            ps.setDate(2, ret);
            ps.setDate(3, pickup);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return true;
        }
    }

    public boolean deleteVehicle(String vehicleId) {
        Vehicle v = getVehicleById(vehicleId);
        if (v != null && v.getStatus().equalsIgnoreCase("Booked")) {
            System.out.println("Cannot delete a vehicle that is currently Booked.");
            return false;
        }
        String sql = "DELETE FROM Vehicle WHERE vehicleId=?";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return false;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error deleting vehicle: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
    }

    public String getLastVehicleId() {
        String sql = "SELECT vehicleId FROM Vehicle ORDER BY vehicleId DESC LIMIT 1";
        Connection conn = DBConnectionManager.getConnection();
        if (conn == null) return null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("vehicleId");
        } catch (SQLException e) {
            System.out.println("Error fetching last vehicle ID: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    private Vehicle buildVehicle(ResultSet rs) throws SQLException {
        return new Vehicle(
            rs.getString("vehicleId"),
            rs.getString("make"),
            rs.getString("model"),
            rs.getInt("year"),
            rs.getString("vehicleType"),
            rs.getString("licensePlateNumber"),
            rs.getDouble("dailyRate"),
            rs.getString("status"),
            rs.getInt("mileage")
        );
    }
}
