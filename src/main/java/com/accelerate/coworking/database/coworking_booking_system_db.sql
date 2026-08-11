-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Aug 06, 2026 at 05:49 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `coworking_booking_system_db`
--
CREATE DATABASE IF NOT EXISTS `coworking_booking_system_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `coworking_booking_system_db`;

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

CREATE TABLE `bookings` (
  `booking_id` int(10) UNSIGNED NOT NULL,
  `client_id` int(10) UNSIGNED NOT NULL,
  `room_id` int(10) UNSIGNED NOT NULL,
  `staff_id` int(10) UNSIGNED DEFAULT NULL,
  `booking_date` date NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `participants` int(10) UNSIGNED NOT NULL,
  `status` enum('Pending','Confirmed','Cancelled','Completed') NOT NULL DEFAULT 'Pending',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `bookings`
--

INSERT INTO `bookings` (`booking_id`, `client_id`, `room_id`, `staff_id`, `booking_date`, `start_time`, `end_time`, `participants`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 1, '2026-08-07', '08:00:00', '11:00:00', 42, 'Confirmed', '2026-08-06 17:32:59', '2026-08-06 23:34:29');

-- --------------------------------------------------------

--
-- Table structure for table `clients`
--

CREATE TABLE `clients` (
  `client_id` int(10) UNSIGNED NOT NULL,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `contact_number` varchar(25) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `company` varchar(100) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `status` enum('Active','Archived') NOT NULL DEFAULT 'Active',
  `registered_by` varchar(100) NOT NULL DEFAULT 'Current Staff',
  `registered_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `clients`
--

INSERT INTO `clients` (`client_id`, `first_name`, `last_name`, `contact_number`, `email`, `company`, `address`, `status`, `registered_by`, `registered_at`, `updated_at`) VALUES
(1, 'Emmanuel Josh', 'Estuye', '0992 275 6618', 'edyeeey@gmail.com', 'NRG Info Tech', 'Ligao City, Albay', 'Active', 'Administrator', '2026-08-06 17:28:38', '2026-08-06 17:28:38');

-- --------------------------------------------------------

--
-- Table structure for table `rooms`
--

CREATE TABLE `rooms` (
  `room_id` int(10) UNSIGNED NOT NULL,
  `room_name` varchar(100) NOT NULL,
  `room_type` enum('Co-Working Space','Meeting Room','Conference Room') NOT NULL,
  `capacity` int(10) UNSIGNED NOT NULL,
  `amenities` text DEFAULT NULL,
  `status` enum('Available','Maintenance') NOT NULL DEFAULT 'Available',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `rooms`
--

INSERT INTO `rooms` (`room_id`, `room_name`, `room_type`, `capacity`, `amenities`, `status`, `created_at`, `updated_at`) VALUES
(1, 'Grand Hall', 'Conference Room', 50, NULL, 'Available', '2026-08-06 17:27:48', '2026-08-06 17:27:48');

-- --------------------------------------------------------

--
-- Table structure for table `staff_accounts`
--

CREATE TABLE `staff_accounts` (
  `staff_id` int(10) UNSIGNED NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(60) NOT NULL,
  `role` enum('ADMIN','FRONT_DESK','BOOKING_STAFF','AUTHORIZED_PERSONNEL') NOT NULL,
  `status` enum('Active','Inactive') NOT NULL DEFAULT 'Active',
  `last_login_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `staff_accounts`
--

INSERT INTO `staff_accounts` (`staff_id`, `full_name`, `username`, `password_hash`, `role`, `status`, `last_login_at`, `created_at`, `updated_at`) VALUES
(1, 'System Administrator', 'admin', '$2a$12$LjhxonSDQDa6yAdI1c.ZLeA7XxEH6rANl1TN7iTU7r7UPbsQAWnrC', 'ADMIN', 'Active', '2026-08-06 23:37:28', '2026-08-06 19:57:29', '2026-08-06 23:37:28'),
(2, 'Front Desk Staff', 'frontdesk', '$2a$12$JYAVyuhy/x86ECBBFrzIc.dGohn5HtHwVZbu1SuF.t7LiO7SS4CTu', 'FRONT_DESK', 'Active', '2026-08-06 22:46:47', '2026-08-06 19:57:29', '2026-08-06 22:46:47'),
(3, 'Booking Staff', 'booking', '$2a$12$JYAVyuhy/x86ECBBFrzIc.dGohn5HtHwVZbu1SuF.t7LiO7SS4CTu', 'BOOKING_STAFF', 'Active', '2026-08-06 22:46:30', '2026-08-06 19:57:29', '2026-08-06 22:46:30'),
(4, 'Authorized Personnel', 'personnel', '$2a$12$JYAVyuhy/x86ECBBFrzIc.dGohn5HtHwVZbu1SuF.t7LiO7SS4CTu', 'AUTHORIZED_PERSONNEL', 'Active', '2026-08-06 22:04:10', '2026-08-06 19:57:29', '2026-08-06 22:04:10');

-- --------------------------------------------------------

--
-- Table structure for table `wifi_access`
--

CREATE TABLE `wifi_access` (
  `access_id` int(10) UNSIGNED NOT NULL,
  `client_id` int(10) UNSIGNED NOT NULL,
  `booking_id` int(10) UNSIGNED DEFAULT NULL,
  `wifi_username` varchar(50) NOT NULL,
  `wifi_password` varchar(100) NOT NULL,
  `start_time` datetime NOT NULL,
  `expiry_time` datetime NOT NULL,
  `duration_minutes` smallint(5) UNSIGNED NOT NULL,
  `status` enum('Active','Expired','Revoked') NOT NULL DEFAULT 'Active',
  `revoked_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Dumping data for table `wifi_access`
--

INSERT INTO `wifi_access` (`access_id`, `client_id`, `booking_id`, `wifi_username`, `wifi_password`, `start_time`, `expiry_time`, `duration_minutes`, `status`, `revoked_at`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 'AIS-BH9MMDE', 'WPqpXwi#xkin', '2026-08-06 19:17:21', '2026-08-06 22:17:21', 180, 'Expired', NULL, '2026-08-06 19:17:21', '2026-08-06 22:18:53');

-- --------------------------------------------------------

--
-- Table structure for table `wifi_access_extensions`
--

CREATE TABLE `wifi_access_extensions` (
  `extension_id` int(10) UNSIGNED NOT NULL,
  `access_id` int(10) UNSIGNED NOT NULL,
  `extension_minutes` smallint(5) UNSIGNED NOT NULL,
  `previous_expiry_time` datetime NOT NULL,
  `new_expiry_time` datetime NOT NULL,
  `approved_by` varchar(100) NOT NULL DEFAULT 'Current Staff',
  `approved_at` datetime NOT NULL DEFAULT current_timestamp()
) ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bookings`
--
ALTER TABLE `bookings`
  ADD PRIMARY KEY (`booking_id`),
  ADD KEY `idx_bookings_client` (`client_id`),
  ADD KEY `idx_bookings_room` (`room_id`),
  ADD KEY `idx_bookings_date` (`booking_date`),
  ADD KEY `idx_bookings_status` (`status`),
  ADD KEY `idx_bookings_staff_id` (`staff_id`);

--
-- Indexes for table `clients`
--
ALTER TABLE `clients`
  ADD PRIMARY KEY (`client_id`),
  ADD UNIQUE KEY `uq_clients_contact` (`contact_number`),
  ADD UNIQUE KEY `uq_clients_email` (`email`),
  ADD KEY `idx_clients_name` (`last_name`,`first_name`),
  ADD KEY `idx_clients_status` (`status`);

--
-- Indexes for table `rooms`
--
ALTER TABLE `rooms`
  ADD PRIMARY KEY (`room_id`),
  ADD UNIQUE KEY `uq_rooms_name` (`room_name`),
  ADD KEY `idx_rooms_type` (`room_type`),
  ADD KEY `idx_rooms_status` (`status`);

--
-- Indexes for table `staff_accounts`
--
ALTER TABLE `staff_accounts`
  ADD PRIMARY KEY (`staff_id`),
  ADD UNIQUE KEY `uq_staff_accounts_username` (`username`),
  ADD KEY `idx_staff_accounts_role` (`role`),
  ADD KEY `idx_staff_accounts_status` (`status`);

--
-- Indexes for table `wifi_access`
--
ALTER TABLE `wifi_access`
  ADD PRIMARY KEY (`access_id`),
  ADD UNIQUE KEY `uq_wifi_access_username` (`wifi_username`),
  ADD KEY `idx_wifi_access_client` (`client_id`),
  ADD KEY `idx_wifi_access_booking` (`booking_id`),
  ADD KEY `idx_wifi_access_status` (`status`),
  ADD KEY `idx_wifi_access_expiry` (`expiry_time`);

--
-- Indexes for table `wifi_access_extensions`
--
ALTER TABLE `wifi_access_extensions`
  ADD PRIMARY KEY (`extension_id`),
  ADD KEY `idx_wifi_extensions_access` (`access_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bookings`
--
ALTER TABLE `bookings`
  MODIFY `booking_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `clients`
--
ALTER TABLE `clients`
  MODIFY `client_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `rooms`
--
ALTER TABLE `rooms`
  MODIFY `room_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `staff_accounts`
--
ALTER TABLE `staff_accounts`
  MODIFY `staff_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `wifi_access`
--
ALTER TABLE `wifi_access`
  MODIFY `access_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `wifi_access_extensions`
--
ALTER TABLE `wifi_access_extensions`
  MODIFY `extension_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `bookings`
--
ALTER TABLE `bookings`
  ADD CONSTRAINT `fk_bookings_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`client_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_bookings_room` FOREIGN KEY (`room_id`) REFERENCES `rooms` (`room_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_bookings_staff_account` FOREIGN KEY (`staff_id`) REFERENCES `staff_accounts` (`staff_id`) ON UPDATE CASCADE;

--
-- Constraints for table `wifi_access`
--
ALTER TABLE `wifi_access`
  ADD CONSTRAINT `fk_wifi_access_booking` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`booking_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_wifi_access_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`client_id`) ON UPDATE CASCADE;

--
-- Constraints for table `wifi_access_extensions`
--
ALTER TABLE `wifi_access_extensions`
  ADD CONSTRAINT `fk_wifi_extensions_access` FOREIGN KEY (`access_id`) REFERENCES `wifi_access` (`access_id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
