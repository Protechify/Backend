-- Drop existing tables if they exist (for clean setup)
DROP DATABASE IF EXISTS vehicle_rental_system_db;
CREATE DATABASE vehicle_rental_system_db;
USE vehicle_rental_system_db;

-- Customer Table
CREATE TABLE Customer (
    customerId VARCHAR(10) PRIMARY KEY,
    firstName VARCHAR(50) NOT NULL,
    lastName VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(200) NOT NULL,
    driverLicenseNumber VARCHAR(20) NOT NULL
);

-- Vehicle Table
CREATE TABLE Vehicle (
    vehicleId VARCHAR(10) PRIMARY KEY,
    make VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    vehicleType VARCHAR(20) NOT NULL,
    licensePlateNumber VARCHAR(20) NOT NULL UNIQUE,
    dailyRate DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Available',
    mileage INT NOT NULL,
    CHECK (vehicleType IN ('Car', 'Bike', 'Van')),
    CHECK (status IN ('Available', 'Booked', 'In Service'))
);

-- Booking Table (with ON DELETE CASCADE)
CREATE TABLE Booking (
    bookingId VARCHAR(15) PRIMARY KEY,
    customerId VARCHAR(10) NOT NULL,
    vehicleId VARCHAR(10) NOT NULL,
    bookingDate DATE NOT NULL,
    pickupDate DATE NOT NULL,
    returnDate DATE NOT NULL,
    bookingStatus VARCHAR(20) NOT NULL DEFAULT 'Confirmed',
    FOREIGN KEY (customerId) REFERENCES Customer(customerId) ON DELETE CASCADE,
    FOREIGN KEY (vehicleId) REFERENCES Vehicle(vehicleId) ON DELETE CASCADE,
    CHECK (bookingStatus IN ('Confirmed', 'Cancelled', 'Completed'))
);

-- Billing Table (with ON DELETE CASCADE)
CREATE TABLE Billing (
    invoiceId INT AUTO_INCREMENT PRIMARY KEY,
    bookingId VARCHAR(15) NOT NULL UNIQUE,
    totalDays INT NOT NULL,
    totalAmount DECIMAL(10,2) NOT NULL,
    paymentDate DATE NOT NULL,
    paymentMode VARCHAR(20) NOT NULL,
    FOREIGN KEY (bookingId) REFERENCES Booking(bookingId) ON DELETE CASCADE,
    CHECK (paymentMode IN ('Cash', 'Card', 'Online Transfer'))
);

-- Sample Vehicles
INSERT INTO Vehicle VALUES
('V001', 'Toyota', 'Camry', 2022, 'Car', 'KA01AB1234', 1500.00, 'Available', 25000),
('V002', 'Honda', 'CBR', 2023, 'Bike', 'KA02CD5678', 800.00, 'Available', 5000),
('V003', 'Mahindra', 'Bolero', 2021, 'Van', 'KA03EF9012', 2000.00, 'In Service', 35000),
('V004', 'Hyundai', 'i20', 2023, 'Car', 'KA04GH3456', 1200.00, 'Booked', 15000),
('V005', 'Royal Enfield', 'Classic 350', 2022, 'Bike', 'KA05IJ7890', 900.00, 'Available', 8000);

-- Sample Customers
INSERT INTO Customer VALUES
('C001', 'John', 'Doe', 'john@email.com', '9876543210', '123 Main St, Bangalore', 'DL123456'),
('C002', 'Jane', 'Smith', 'jane@email.com', '9876543211', '456 Oak Rd, Mumbai', 'DL789012'),
('C003', 'Alice', 'Brown', 'alice@email.com', '9876543212', '789 Pine Ln, Delhi', 'DL345678');










-- CREATE DATABASE IF NOT EXISTS vehicle_rental_db;
-- USE vehicle_rental_db;

-- CREATE TABLE IF NOT EXISTS Customer (
--     customerId VARCHAR(10) PRIMARY KEY,
--     firstName VARCHAR(50) NOT NULL,
--     lastName VARCHAR(50) NOT NULL,
--     email VARCHAR(100) NOT NULL,
--     phone VARCHAR(15) NOT NULL,
--     address VARCHAR(200) NOT NULL,
--     driverLicenseNumber VARCHAR(20) NOT NULL
-- );

-- CREATE TABLE IF NOT EXISTS Vehicle (
--     vehicleId VARCHAR(10) PRIMARY KEY,
--     make VARCHAR(50) NOT NULL,
--     model VARCHAR(50) NOT NULL,
--     year INT NOT NULL,
--     vehicleType VARCHAR(20) NOT NULL,
--     licensePlateNumber VARCHAR(20) NOT NULL,
--     dailyRate DECIMAL(10,2) NOT NULL,
--     status VARCHAR(20) NOT NULL,
--     mileage INT NOT NULL
-- );

-- CREATE TABLE IF NOT EXISTS Booking (
--     bookingId VARCHAR(15) PRIMARY KEY,
--     customerId VARCHAR(10),
--     vehicleId VARCHAR(10),
--     bookingDate DATE NOT NULL,
--     pickupDate DATE NOT NULL,
--     returnDate DATE NOT NULL,
--     bookingStatus VARCHAR(15) NOT NULL,
--     FOREIGN KEY (customerId) REFERENCES Customer(customerId),
--     FOREIGN KEY (vehicleId) REFERENCES Vehicle(vehicleId)
-- );

-- CREATE TABLE IF NOT EXISTS Billing (
--     invoiceId INT AUTO_INCREMENT PRIMARY KEY,
--     bookingId VARCHAR(15),
--     totalDays INT NOT NULL,
--     totalAmount DECIMAL(10,2) NOT NULL,
--     paymentDate DATE NOT NULL,
--     paymentMode VARCHAR(20) NOT NULL,
--     FOREIGN KEY (bookingId) REFERENCES Booking(bookingId)
-- );
