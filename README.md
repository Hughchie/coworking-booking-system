# Co-Working Space Booking & Wi-Fi Access Management System

A Java-based desktop application developed as a 120-hour OJT/SIL internship project for Accelerate Integrated Solutions Inc. The system allows staff to manage room bookings and temporary Wi-Fi access for clients at a co-working facility.

## Overview

The system enables authorized staff to manage reservations for co-working spaces, meeting rooms, and conference rooms, while generating and controlling temporary Wi-Fi access credentials for clients. Each Wi-Fi access session is valid for a maximum of three hours.

## Features

- **Staff Account Management** — login/logout, role-based permissions, password management
- **Client Management** — client registration, contact info, booking & Wi-Fi history
- **Room & Workspace Management** — co-working, meeting, and conference room records with capacity and availability tracking
- **Booking Management** — create, update, cancel, and confirm bookings with overlap/conflict detection; daily, weekly, and monthly calendar views
- **Wi-Fi Access Management** — temporary credential generation with automatic 3-hour expiration, active/expired tracking, and renewal by authorized staff
- **Reports & Monitoring** — booking summaries, room-utilization reports, client booking history, active/expired Wi-Fi lists, daily and monthly usage reports

## Tech Stack

- Java (Swing/JavaFX — *update once decided*)
- Database: *update once decided (e.g., MySQL / SQLite)*
- Build tool: *update once decided (e.g., Maven / Gradle)*

## Project Structure

```
coworking-booking-system/
├── src/main/java/com/yourteam/coworking/
│   ├── model/        # Client, Room, Booking, WiFiAccess, StaffAccount
│   ├── dao/           # database access classes
│   ├── service/        # business logic (conflict detection, expiration, etc.)
│   ├── ui/             # forms/screens
│   └── Main.java
├── database/
│   └── schema.sql
├── docs/
│   ├── diagrams/        # use case, class, activity, sequence, ERD
│   ├── requirements-spec.md
│   └── user-manual.md
├── test/
└── README.md
```

## Getting Started

1. Clone the repo:
   ```
   git clone <repo-url>
   ```
2. Import into your IDE (IntelliJ / Eclipse / NetBeans)
3. Set up the database using `database/schema.sql`
4. Update DB connection settings in *(config file location — update once decided)*
5. Run `Main.java`

## Team

| Name | Role |
|---|---|
| Hughchie | Team Lead |
| *(add members)* | *(add roles)* |

## Business Rules

1. A room cannot be assigned to two clients during overlapping booking periods.
2. Each booking must contain the client's name, room, date, start time, and end time.
3. The selected room must accommodate the expected number of participants.
4. Only authorized staff may create, update, confirm, or cancel a booking.
5. Wi-Fi credentials must be associated with a registered client or confirmed booking.
6. Each Wi-Fi access credential remains valid for three hours from activation.
7. Expired credentials are marked inactive and can no longer be used.
8. Any extension/renewal of Wi-Fi access is recorded as a new session or approved extension.
9. Cancelled bookings remain in the system for audit and reporting purposes.
10. All important staff actions are logged with date, time, and responsible user.

## Status

🚧 In development — OJT project in progress.

## License

Private project — internal use for internship purposes only.
