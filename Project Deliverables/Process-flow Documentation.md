# Process-flow Documentation

## Co-Working Space Booking and Wi-Fi Access Management System

## 1. Purpose

The process flow documentation describes how authorized staff interact with the system to manage clients, room bookings, Wi-Fi access, and reports. The system centralizes booking and temporary Wi-Fi access management while applying validation rules such as room capacity, booking conflicts, role permissions, and three-hour Wi-Fi validity.

The system is operated by authorized staff; clients do not directly log into the application.

## 2. Overall System Flow

The application provides staff with functions for client management, room availability, booking creation/update/cancellation/confirmation, Wi-Fi credential generation and tracking, schedules, and reports.

```mermaid
flowchart TD
    A([Start]) --> B[Staff Login]
    B --> C{Valid Credentials?}

    C -- No --> D[Display Login Error]
    D --> B

    C -- Yes --> E[Identify Staff Role]
    E --> F[Open Dashboard]

    F --> G{Select Module}

    G --> H[Client Management]
    G --> I[Room Management]
    G --> J[Booking Management]
    G --> K[Wi-Fi Access]
    G --> L[Reports]

    H --> F
    I --> F
    J --> F
    K --> F
    L --> F

    F --> M[Logout]
    M --> N([End])
```

## 3. Staff Login Flow

**Process:**

- Staff enters username and password.
- System validates the credentials.
- System identifies the staff member's role.
- System creates an authenticated session.
- Dashboard opens according to the user's permissions.

```mermaid
flowchart TD
    A([Start]) --> B[Enter Username and Password]
    B --> C[Submit Login]
    C --> D{Credentials Valid?}

    D -- No --> E[Display Error Message]
    E --> B

    D -- Yes --> F{Staff Account Active?}

    F -- No --> G[Display Account Inactive Message]
    G --> B

    F -- Yes --> H[Authenticate Staff]
    H --> I[Create User Session]
    I --> J[Load Dashboard]
    J --> K([End])
```

## 4. Client Registration flow

The staff enters the client's name, contact information, and company/organization information. The system validates the required information before creating the client record.

```mermaid
flowchart TD
    A([Start]) --> B[Open Client Management]
    B --> C[Enter Client Information]
    C --> D{Required Information Complete?}

    D -- No --> E[Display Validation Error]
    E --> C

    D -- Yes --> F[Validate Client Information]
    F --> G{Information Valid?}

    G -- No --> H[Display Error]
    H --> C

    G -- Yes --> I[Save Client Record]
    I --> J[Display Registration Success]
    J --> K([End])
```

## 5. Room Booking Process

The Room Booking Process allows authorized staff to create and manage reservations for registered clients. The system validates the booking information, checks room capacity, and prevents overlapping bookings before saving the reservation.

### 5.1 Booking Process Flow

```mermaid
flowchart TD
    A([Start]) --> B[Staff opens Booking Module]

    B --> C{Client registered?}

    C -- No --> D[Register Client]
    D --> E[Select Client]

    C -- Yes --> E[Select Client]

    E --> F[Select Room]
    F --> G[Enter Booking Date]
    G --> H[Enter Start Time and End Time]
    H --> I[Enter Number of Participants]

    I --> J{Required information complete?}

    J -- No --> K[Display validation error]
    K --> E

    J -- Yes --> L{Room capacity sufficient?}

    L -- No --> M[Select another room]
    M --> F

    L -- Yes --> N{Booking conflict?}

    N -- Yes --> O[Select another room or schedule]
    O --> F

    N -- No --> P[Save Booking]

    P --> Q[Booking Created]

    Q --> R{Staff action}

    R -- Confirm --> S[Set Status to Confirmed]
    R -- Modify --> T[Update Booking Details]
    R -- Cancel --> U[Set Status to Cancelled]
    R -- Complete --> V[Set Status to Completed]
    R -- No action --> W[Keep Current Status]

    S --> X[Update Booking Record]
    T --> X
    U --> X
    V --> X
    W --> X

    X --> Y[Display Updated Booking]
    Y --> Z([End])
```

### 5.2 Booking Validation Flow

The system performs validation before a booking is saved.

```mermaid
flowchart TD
    A([Booking Details Submitted]) --> B{Client exists?}

    B -- No --> C[Display Client Error]
    C --> A

    B -- Yes --> D{Required fields complete?}

    D -- No --> E[Display Validation Error]
    E --> A

    D -- Yes --> F{Participants within room capacity?}

    F -- No --> G[Display Capacity Error]
    G --> A

    F -- Yes --> H{Existing booking overlaps?}

    H -- Yes --> I[Display Booking Conflict]
    I --> A

    H -- No --> J[Save Booking]

    J --> K[Record Responsible Staff]
    K --> L[Display Successful Booking]
    L --> M([End])
```

### 5.3 Booking Status Flow

After a booking is created, authorized staff can manage its status.

```mermaid
flowchart TD
    A([Booking Created]) --> B[Pending]

    B --> C{Staff Action}

    C -- Confirm --> D[Confirmed]
    C -- Modify --> E[Update Booking]
    E --> B

    C -- Cancel --> F[Cancelled]
    C -- Complete --> G[Completed]
    C -- No Action --> B

    D --> H{Booking Action}

    H -- Modify --> E
    H -- Cancel --> F
    H -- Complete --> G
    H -- No Action --> D

    F --> I([End])
    G --> I
```

### 5.4 Booking Process Description

1. Authorized staff opens the Booking module.
2. Staff selects an existing registered client.
3. If the client is not yet registered, staff creates a client record first.
4. Staff selects the room, booking date, start time, end time, and number of participants.
5. The system validates that all required information is complete.
6. The system checks whether the number of participants is within the room's capacity.
7. The system checks for an existing booking that overlaps the selected room and schedule.
8. If a conflict exists, staff must select another room or schedule.
9. If all validations pass, the system saves the booking.
10. The system records the staff member responsible for creating the booking.
11. The booking can subsequently be confirmed, modified, cancelled, or completed.
12. Cancelled bookings remain stored rather than being deleted.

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

```mermaid
flowchart TD
    A([Start]) --> B[Open Wi-Fi Access Module]
    B --> C[Select Registered Client]
    C --> D{Confirmed Booking Selected?}

    D -- Yes --> E[Validate Booking]
    D -- No --> F[Validate Client Eligibility]

    E --> G{Booking Valid and Belongs to Client?}
    G -- No --> H[Display Booking Error]
    H --> C

    G -- Yes --> I[Generate Temporary Wi-Fi Credential]

    F --> I

    I --> J[Record Activation Time]
    J --> K[Set Expiration to 3 Hours]
    K --> L[Set Status to Active]
    L --> M[Display Wi-Fi Credentials]
    M --> N[Monitor Access]
    N --> O([End])
```

### 6.1 Automatic Wi-Fi expiration flow

```mermaid
flowchart TD
    A([Wi-Fi Credential Active]) --> B[System Checks Current Time]
    B --> C{Expiration Time Reached?}

    C -- No --> D[Keep Status Active]
    D --> B

    C -- Yes --> E[Change Status to Expired]
    E --> F[Credential Becomes Unusable]
    F --> G[Keep Session in Access History]
    G --> H([End])
```

### 6.2 Wi-Fi Renewal / Extension Flow

```mermaid
flowchart TD
    A([Start]) --> B[Staff Opens Wi-Fi Access Records]
    B --> C[Select Existing Access Record]
    C --> D{Renewal Authorized?}

    D -- No --> E[Display Authorization Error]
    E --> F([End])

    D -- Yes --> G[Validate Client]
    G --> H{Client Eligible?}

    H -- No --> I[Display Validation Error]
    I --> F

    H -- Yes --> J[Create New Wi-Fi Session / Extension]
    J --> K[Set New Expiration]
    K --> L[Record Responsible Staff]
    L --> M[Keep Previous Session in History]
    M --> N[Display Updated Access Record]
    N --> F
```

The documented process specifically states that the activation time is recorded and expiration is automatically set three hours after activation. Once expired, the credential is marked expired/inactive.

## 7. Reports Process

This identifies booking summaries, room-utilization reports, client booking history, active/expired Wi-Fi lists, and daily/monthly usage reports.

```mermaid
flowchart TD
    A([Start]) --> B[Open Reports Module]
    B --> C[Select Report Type]

    C --> D[Booking Summary]
    C --> E[Room Utilization]
    C --> F[Client Booking History]
    C --> G[Wi-Fi Access Report]
    C --> H[Daily / Monthly Usage]

    D --> I[Retrieve Database Records]
    E --> I
    F --> I
    G --> I
    H --> I

    I --> J[Process and Summarize Data]
    J --> K[Display Report]
    K --> L([End])
```

## 8. Logout Flow

After logout, protected functions require the staff member to authenticate again.

```mermaid
flowchart TD
    A([Start]) --> B[Staff Selects Logout]
    B --> C[End Current User Session]
    C --> D[Clear Session Information]
    D --> E[Return to Login Screen]
    E --> F([End])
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
