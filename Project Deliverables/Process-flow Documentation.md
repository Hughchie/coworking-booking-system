# Process-flow Documentation

## Co-Working Space Booking and Wi-Fi Access Management System

## 1. Purpose

The process flow documentation describes how authorized staff interact with the system to manage clients, room bookings, Wi-Fi access, and reports. The system centralizes booking and temporary Wi-Fi access management while applying validation rules such as room capacity, booking conflicts, role permissions, and three-hour Wi-Fi validity.

The system is operated by authorized staff; clients do not directly log into the application.

## 2. Overall System Flow

The application provides staff with functions for client management, room availability, booking creation/update/cancellation/confirmation, Wi-Fi credential generation and tracking, schedules, and reports.

```
START
  │
  ▼
Staff Login
  │
  ▼
Validate Credentials
  │
  ├── Invalid ──► Display Error ──► Login Again
  │
  ▼
Identify Staff Role
  │
  ▼
Open Dashboard
  │
  ├───────────────┬────────────────┬─────────────────┐
  ▼               ▼                ▼                 ▼
Clients        Bookings        Wi-Fi Access       Reports
  │               │                │                 │
  ▼               ▼                ▼                 ▼
Manage          Manage          Generate/         View/
Clients         Bookings        Monitor Access    Generate
  │               │                │                 │
  └───────────────┴────────────────┴─────────────────┘
                          │
                          ▼
                       Logout
                          │
                          ▼
                         END
```

## 3. Staff Login Flow

**Process:**

- Staff enters username and password.
- System validates the credentials.
- System identifies the staff member's role.
- System creates an authenticated session.
- Dashboard opens according to the user's permissions.

```
START
  │
  ▼
Enter Username & Password
  │
  ▼
Validate Credentials
  │
  ├── Invalid / Inactive
  │        │
  │        ▼
  │    Display Error
  │        │
  │        └────► Login Again
  │
  ▼
Identify Staff Role
  │
  ▼
Create Authenticated Session
  │
  ▼
Open Dashboard
```

## 4. Client Registration flow

The staff enters the client's name, contact information, and company/organization information. The system validates the required information before creating the client record.

```
START
  │
  ▼
Open Client Management
  │
  ▼
Enter Client Information
  │
  ▼
Validate Required Information
  │
  ├── Invalid ──► Display Error
  │
  ▼
Create Client Record
  │
  ▼
Client Available for Booking
  │
  ▼
END
```

## 5. Room Booking Process

This is the main process flow.

```
START
  │
  ▼
Staff Opens Booking Module
  │
  ▼
Select Existing Client
  │
  ├── Client Not Registered
  │        │
  │        ▼
  │   Register Client
  │
  ▼
Select Room
  │
  ▼
Enter Booking Date
  │
  ▼
Enter Start & End Time
  │
  ▼
Enter Participant Count
  │
  ▼
Validate Required Information
  │
  ├── Invalid ──► Display Error
  │
  ▼
Check Room Capacity
  │
  ├── Capacity Insufficient
  │        │
  │        ▼
  │   Select Another Room
  │
  ▼
Check Booking Conflict
  │
  ├── Conflict Found
  │        │
  │        ▼
  │   Select Another Room/Time
  │
  ▼
Save Booking
  │
  ▼
Booking Created
  │
  ├───────────────┐
  ▼               ▼
Confirm         Modify
  │               │
  ▼               ▼
Confirmed       Updated
  │
  ├───────────────┐
  ▼               ▼
Cancel          Complete
  │               │
  ▼               ▼
Cancelled       Completed
  │
  ▼
View Schedule / Reports
  │
  ▼
END
```

This follows the documented process: required details are checked, room capacity is validated, overlapping bookings are checked, and a valid booking is saved. Staff can subsequently confirm, update, or cancel the booking, while cancelled bookings remain stored for audit purposes.

### Booking validation rules

The system must ensure:

- A room cannot have overlapping bookings.
- Required booking information is provided.
- Room capacity is sufficient.
- Only authorized staff can create/update/confirm/cancel bookings.
- Cancelled bookings are retained for auditing.
- The responsible staff member and action time are recorded.

## 6. Wi-Fi Access Process

This is important because the three-hour automatic validity is one of the core system rules.

```
START
  │
  ▼
Open Wi-Fi Access Module
  │
  ▼
Select Registered Client
        OR
Select Confirmed Booking
  │
  ▼
Check Client / Booking Eligibility
  │
  ├── Not Eligible
  │        │
  │        ▼
  │    Display Error
  │
  ▼
Generate Temporary Wi-Fi Credential
  │
  ▼
Record Activation Time
  │
  ▼
Set Expiration = Activation + 3 Hours
  │
  ▼
Status = ACTIVE
  │
  ▼
Monitor Session
  │
  ▼
Three Hours Reached?
  │
  ├── NO ─────► Remain ACTIVE
  │
  ▼ YES
Status = EXPIRED
  │
  ▼
Credential No Longer Usable
  │
  ▼
Store Session History
  │
  ├── Renewal Requested?
  │          │
  │          ▼
  │     Authorized Staff
  │          │
  │          ▼
  │     New Session /
  │     Approved Extension
  │
  ▼
END
```

The documented process specifically states that the activation time is recorded and expiration is automatically set three hours after activation. Once expired, the credential is marked expired/inactive.

## 7. Reports Process

This identifies booking summaries, room-utilization reports, client booking history, active/expired Wi-Fi lists, and daily/monthly usage reports.

```
START
  │
  ▼
Staff Opens Reports
  │
  ▼
Select Report Type
  │
  ├── Booking Summary
  ├── Room Utilization
  ├── Client Booking History
  ├── Active Wi-Fi Access
  ├── Expired Wi-Fi Access
  └── Daily / Monthly Usage
           │
           ▼
     Retrieve Database Data
           │
           ▼
       Generate Report
           │
           ▼
       Display Results
           │
           ▼
          END
```

## 8. Logout Flow

After logout, protected functions require the staff member to authenticate again.

```
START
  │
  ▼
Staff Selects Logout
  │
  ▼
End Authenticated Session
  │
  ▼
Return to Login Screen
  │
  ▼
END
```

## 9. Summary of Major Processes

| Process                | Main Purpose                                               |
| ---------------------- | ---------------------------------------------------------- |
| **Staff Login**        | Authenticate staff and apply role permissions              |
| **Client Management**  | Register and maintain client records                       |
| **Room Management**    | Maintain available rooms/workspaces                        |
| **Booking Management** | Create and manage room reservations                        |
| **Booking Validation** | Check capacity and prevent overlapping reservations        |
| **Wi-Fi Access**       | Generate temporary credentials                             |
| **Wi-Fi Expiration**   | Automatically expire access after 3 hours                  |
| **Wi-Fi Renewal**      | Record approved extensions/new sessions                    |
| **Reports**            | Provide booking, room, client, and Wi-Fi usage information |
| **Logout**             | End the authenticated staff session                        |
