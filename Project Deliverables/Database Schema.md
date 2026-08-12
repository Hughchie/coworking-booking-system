# DATABASE SCHEMA

**Co-Working Space Booking and Wi-Fi Access Management System's final SQL has 6 tables:**

## 1. clients

Stores registered client information

| Column           | Type         | Key    |
| ---------------- | ------------ | ------ |
| `client_id`      | INT UNSIGNED | **PK** |
| `first_name`     | VARCHAR(50)  |        |
| `last_name`      | VARCHAR(50)  |        |
| `contact_number` | VARCHAR(25)  |        |
| `email`          | VARCHAR(100) |        |
| `company`        | VARCHAR(100) |        |
| `address`        | TEXT         |        |
| `status`         | ENUM         |        |
| `registered_by`  | VARCHAR(100) |        |
| `registered_at`  | DATETIME     |        |
| `updated_at`     | DATETIME     |        |

## 2. rooms

Stores available co-working spaces/rooms

| Column       | Type         | Key    |
| ------------ | ------------ | ------ |
| `room_id`    | INT UNSIGNED | **PK** |
| `room_name`  | VARCHAR(100) |        |
| `room_type`  | ENUM         |        |
| `capacity`   | INT UNSIGNED |        |
| `amenities`  | TEXT         |        |
| `status`     | ENUM         |        |
| `created_at` | DATETIME     |        |
| `updated_at` | DATETIME     |        |

## 3. staff_accounts

Stores the people who operate the system

| Column          | Type         | Key    |
| --------------- | ------------ | ------ |
| `staff_id`      | INT UNSIGNED | **PK** |
| `full_name`     | VARCHAR(100) |        |
| `username`      | VARCHAR(50)  |        |
| `password_hash` | VARCHAR(60)  |        |
| `role`          | ENUM         |        |
| `status`        | ENUM         |        |
| `last_login_at` | DATETIME     |        |
| `created_at`    | DATETIME     |        |
| `updated_at`    | DATETIME     |        |

**Roles are:**

- ADMIN
- FRONT_DESK
- BOOKING_STAFF
- AUTHORIZED_PERSONNEL

## 4. bookings

This is the main reservation table

| Column         | Type         | Key                     |
| -------------- | ------------ | ----------------------- |
| `booking_id`   | INT UNSIGNED | **PK**                  |
| `client_id`    | INT UNSIGNED | **FK → clients**        |
| `room_id`      | INT UNSIGNED | **FK → rooms**          |
| `staff_id`     | INT UNSIGNED | **FK → staff_accounts** |
| `booking_date` | DATE         |                         |
| `start_time`   | TIME         |                         |
| `end_time`     | TIME         |                         |
| `participants` | INT UNSIGNED |                         |
| `status`       | ENUM         |                         |
| `created_at`   | DATETIME     |                         |
| `updated_at`   | DATETIME     |                         |

## 5. wifi_access

Stores temporary Wi-Fi credentials

| Column          | Type         | Key               |
| --------------- | ------------ | ----------------- |
| `access_id`     | INT UNSIGNED | **PK**            |
| `client_id`     | INT UNSIGNED | **FK → clients**  |
| `booking_id`    | INT UNSIGNED | **FK → bookings** |
| `wifi_username` | VARCHAR(...) |                   |
| `wifi_password` | VARCHAR(...) |                   |
| `start_time`    | DATETIME     |                   |
| `expiry_time`   | DATETIME     |                   |
| `status`        | ENUM         |                   |
| `created_at`    | DATETIME     |                   |

## 6. wifi_access_extensions

Keeps track of Wi-Fi session extensions.

| Column            | Type         | Key                  |
| ----------------- | ------------ | -------------------- |
| `extension_id`    | INT UNSIGNED | **PK**               |
| `access_id`       | INT UNSIGNED | **FK → wifi_access** |
| `previous_expiry` | DATETIME     |                      |
| `new_expiry`      | DATETIME     |                      |
| `extended_by`     | VARCHAR(...) |                      |
| `extended_at`     | DATETIME     |                      |
| `reason`          | TEXT         |                      |
