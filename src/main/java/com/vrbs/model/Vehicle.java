package com.vrbs.model;

public class Vehicle {
    private String vehicleId;
    private String make;
    private String model;
    private int year;
    private String vehicleType;
    private String licensePlateNumber;
    private double dailyRate;
    private String status;
    private int mileage;

    public Vehicle() {}

    public Vehicle(String vehicleId, String make, String model, int year, String vehicleType,
                   String licensePlateNumber, double dailyRate, String status, int mileage) {
        this.vehicleId = vehicleId;
        this.make = make;
        this.model = model;
        this.year = year;
        this.vehicleType = vehicleType;
        this.licensePlateNumber = licensePlateNumber;
        this.dailyRate = dailyRate;
        this.status = status;
        this.mileage = mileage;
    }

    public String getVehicleId() { return vehicleId; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getVehicleType() { return vehicleType; }
    public String getLicensePlateNumber() { return licensePlateNumber; }
    public double getDailyRate() { return dailyRate; }
    public String getStatus() { return status; }
    public int getMileage() { return mileage; }

    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(int year) { this.year = year; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public void setLicensePlateNumber(String licensePlateNumber) { this.licensePlateNumber = licensePlateNumber; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public void setStatus(String status) { this.status = status; }
    public void setMileage(int mileage) { this.mileage = mileage; }

    public String getFullName() {
        return make + " " + model + " (" + year + ")";
    }

    @Override
    public String toString() {
        return "Vehicle ID: " + vehicleId +
               "\nMake: " + make +
               "\nModel: " + model +
               "\nYear: " + year +
               "\nType: " + vehicleType +
               "\nPlate: " + licensePlateNumber +
               "\nDaily Rate: Rs." + dailyRate +
               "\nStatus: " + status +
               "\nMileage: " + mileage;
    }
}
