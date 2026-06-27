-- RideShare Application — Database Initialization Script
-- Creates all required databases for the microservices

-- Auth Service Database
CREATE DATABASE IF NOT EXISTS rideshare_auth;
-- User Service Database
CREATE DATABASE IF NOT EXISTS rideshare_user;
-- Ride Service Database
CREATE DATABASE IF NOT EXISTS rideshare_ride;
-- Driver Service Database
CREATE DATABASE IF NOT EXISTS rideshare_driver;

-- =========================================
-- Auth Service Schema (rideshare_auth)
-- =========================================
USE rideshare_auth;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('RIDER', 'DRIVER', 'ADMIN') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================
-- User Service Schema (rideshare_user)
-- =========================================
USE rideshare_user;

CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(20),
    rating DOUBLE DEFAULT 5.0,
    profile_image_url VARCHAR(500),
    address TEXT,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS driver_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(20),
    license_number VARCHAR(50) NOT NULL,
    vehicle_type ENUM('SEDAN', 'SUV', 'HATCHBACK', 'AUTO') NOT NULL,
    vehicle_number VARCHAR(20) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    current_lat DOUBLE,
    current_lng DOUBLE,
    rating DOUBLE DEFAULT 5.0,
    INDEX idx_driver_user_id (user_id),
    INDEX idx_availability (is_available)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================
-- Ride Service Schema (rideshare_ride)
-- =========================================
USE rideshare_ride;

CREATE TABLE IF NOT EXISTS rides (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rider_id BIGINT NOT NULL,
    driver_id BIGINT,
    pickup_lat DOUBLE NOT NULL,
    pickup_lng DOUBLE NOT NULL,
    dropoff_lat DOUBLE NOT NULL,
    dropoff_lng DOUBLE NOT NULL,
    pickup_address VARCHAR(500),
    dropoff_address VARCHAR(500),
    status ENUM('REQUESTED','ACCEPTED','IN_PROGRESS','COMPLETED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
    ride_type ENUM('STANDARD', 'POOL') NOT NULL DEFAULT 'STANDARD',
    fare DECIMAL(10,2),
    distance_km DECIMAL(8,2),
    estimated_duration_mins INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    INDEX idx_rider (rider_id),
    INDEX idx_driver (driver_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ride_pools (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ride_id BIGINT NOT NULL,
    rider_id BIGINT NOT NULL,
    pickup_lat DOUBLE NOT NULL,
    pickup_lng DOUBLE NOT NULL,
    dropoff_lat DOUBLE NOT NULL,
    dropoff_lng DOUBLE NOT NULL,
    fare_share DECIMAL(10,2),
    FOREIGN KEY (ride_id) REFERENCES rides(id) ON DELETE CASCADE,
    INDEX idx_ride_pool (ride_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================
-- Driver Service Schema (rideshare_driver)
-- =========================================
USE rideshare_driver;

CREATE TABLE IF NOT EXISTS driver_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT UNIQUE NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_dl_driver (driver_id),
    INDEX idx_dl_location (latitude, longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS driver_assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    ride_id BIGINT NOT NULL,
    status ENUM('PENDING','ACCEPTED','REJECTED','COMPLETED') NOT NULL DEFAULT 'PENDING',
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_da_driver (driver_id),
    INDEX idx_da_ride (ride_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
