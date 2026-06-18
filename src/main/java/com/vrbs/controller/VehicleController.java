package com.vrbs.controller;

import com.vrbs.dto.ApiResponse;
import com.vrbs.model.Vehicle;
import com.vrbs.service.VehicleService;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public ApiResponse getAllVehicles() {
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        return new ApiResponse(true, "Vehicles retrieved", vehicles);
    }

    @GetMapping("/{id}")
    public ApiResponse getVehicleById(@PathVariable String id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) return new ApiResponse(false, "Vehicle not found");
        return new ApiResponse(true, "Vehicle found", vehicle);
    }

    @PostMapping
    public ApiResponse addVehicle(@RequestBody Vehicle vehicle) {
        String id = vehicleService.generateVehicleId();
        vehicle.setVehicleId(id);
        if (vehicle.getStatus() == null) vehicle.setStatus("Available");
        boolean result = vehicleService.addVehicle(vehicle);
        if (result) {
            return new ApiResponse(true, "Vehicle added successfully. ID: " + id, vehicle);
        }
        return new ApiResponse(false, "Failed to add vehicle");
    }

    @PutMapping("/{id}")
    public ApiResponse updateVehicle(@PathVariable String id, @RequestBody Vehicle vehicle) {
        vehicle.setVehicleId(id);
        boolean result = vehicleService.updateVehicle(vehicle);
        if (result) return new ApiResponse(true, "Vehicle updated successfully");
        return new ApiResponse(false, "Failed to update vehicle");
    }

    @PutMapping("/{id}/status")
    public ApiResponse updateVehicleStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null) return new ApiResponse(false, "Status is required");
        boolean result = vehicleService.updateVehicleStatus(id, status);
        if (result) return new ApiResponse(true, "Vehicle status updated to: " + status);
        return new ApiResponse(false, "Failed to update vehicle status");
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteVehicle(@PathVariable String id) {
        boolean result = vehicleService.deleteVehicle(id);
        if (result) return new ApiResponse(true, "Vehicle deleted successfully");
        return new ApiResponse(false, "Failed to delete vehicle");
    }

    @GetMapping("/available")
    public ApiResponse getAvailableVehicles(
            @RequestParam(required = false) String pickupDate,
            @RequestParam(required = false) String returnDate) {
        if (pickupDate != null && returnDate != null) {
            Date pickup = Date.valueOf(pickupDate);
            Date ret = Date.valueOf(returnDate);
            List<Vehicle> vehicles = vehicleService.getVehiclesAvailableForDates(pickup, ret);
            return new ApiResponse(true, "Available vehicles retrieved", vehicles);
        }
        List<Vehicle> vehicles = vehicleService.getVehiclesByStatus("Available");
        return new ApiResponse(true, "Available vehicles retrieved", vehicles);
    }

    @GetMapping("/type/{type}")
    public ApiResponse getVehiclesByType(@PathVariable String type) {
        List<Vehicle> vehicles = vehicleService.getVehiclesByType(type);
        return new ApiResponse(true, "Vehicles by type retrieved", vehicles);
    }

    @GetMapping("/status/{status}")
    public ApiResponse getVehiclesByStatus(@PathVariable String status) {
        List<Vehicle> vehicles = vehicleService.getVehiclesByStatus(status);
        return new ApiResponse(true, "Vehicles by status retrieved", vehicles);
    }

    @GetMapping("/search")
    public ApiResponse searchVehicles(
            @RequestParam(required = false) String make,
            @RequestParam(required = false) String model) {
        if (make != null) {
            List<Vehicle> vehicles = vehicleService.getVehiclesByMake(make);
            return new ApiResponse(true, "Search by make results", vehicles);
        }
        if (model != null) {
            List<Vehicle> vehicles = vehicleService.getVehiclesByModel(model);
            return new ApiResponse(true, "Search by model results", vehicles);
        }
        return new ApiResponse(false, "Provide make or model parameter");
    }
}
