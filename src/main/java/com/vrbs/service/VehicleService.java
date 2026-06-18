package com.vrbs.service;

import com.vrbs.management.VehicleManagement;
import com.vrbs.model.Vehicle;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.List;

@Service
public class VehicleService {

    private VehicleManagement vehicleManagement;
    private int vehicleCounter;

    public VehicleService() {
        this.vehicleManagement = new VehicleManagement();
        String lastId = vehicleManagement.getLastVehicleId();
        if (lastId != null) {
            vehicleCounter = Integer.parseInt(lastId.substring(1)) + 1;
        } else {
            vehicleCounter = 1;
        }
    }

    public String generateVehicleId() {
        return "V" + String.format("%03d", vehicleCounter++);
    }

    public Vehicle buildVehicle(String make, String model, int year, String vehicleType,
                                 String licensePlate, double dailyRate, int mileage, String vehicleId) {
        return new Vehicle(vehicleId, make, model, year, vehicleType, licensePlate, dailyRate, "Available", mileage);
    }

    public boolean addVehicle(Vehicle vehicle) {
        if (vehicleManagement.vehicleExists(vehicle.getVehicleId())) {
            return false;
        }
        return vehicleManagement.insertVehicle(vehicle);
    }

    public boolean updateVehicle(Vehicle vehicle) {
        if (!vehicleManagement.vehicleExists(vehicle.getVehicleId())) {
            return false;
        }
        return vehicleManagement.updateVehicle(vehicle);
    }

    public boolean updateVehicleStatus(String vehicleId, String status) {
        if (!vehicleManagement.vehicleExists(vehicleId)) {
            return false;
        }
        return vehicleManagement.updateVehicleStatus(vehicleId, status);
    }

    public boolean setVehicleStatusInternal(String vehicleId, String status) {
        return vehicleManagement.updateVehicleStatus(vehicleId, status);
    }

    public boolean deleteVehicle(String vehicleId) {
        if (!vehicleManagement.vehicleExists(vehicleId)) {
            return false;
        }
        return vehicleManagement.deleteVehicle(vehicleId);
    }

    public Vehicle getVehicleById(String vehicleId) {
        return vehicleManagement.getVehicleById(vehicleId);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleManagement.getAllVehicles();
    }

    public List<Vehicle> getVehiclesByType(String vehicleType) {
        return vehicleManagement.getVehiclesByType(vehicleType);
    }

    public List<Vehicle> getVehiclesByStatus(String status) {
        return vehicleManagement.getVehiclesByStatus(status);
    }

    public List<Vehicle> getVehiclesByMake(String make) {
        return vehicleManagement.getVehiclesByMake(make);
    }

    public List<Vehicle> getVehiclesByModel(String model) {
        return vehicleManagement.getVehiclesByModel(model);
    }

    public List<Vehicle> getVehiclesAvailableForDates(Date pickupDate, Date returnDate) {
        return vehicleManagement.getVehiclesAvailableForDates(pickupDate, returnDate);
    }

    public boolean vehicleExists(String vehicleId) {
        return vehicleManagement.vehicleExists(vehicleId);
    }
}
