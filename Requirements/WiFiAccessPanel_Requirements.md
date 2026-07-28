# PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access Management System

**Panel Name (file name):** WifiAccessPanel.md  
**Assigned Member:**S4lvdr
**Date Started:** July 27, 2026  
**Target Completion Date:** ____________________  
**Tables This Panel Touches:**
- wifi_access
- bookings
- clients
- users

---

# PURPOSE

The Wi-Fi Access Panel allows authorized staff to generate, activate, monitor, and deactivate temporary Wi-Fi credentials for clients with confirmed bookings. It ensures that only eligible clients receive Wi-Fi access within the validity period assigned to their reservation.

---

# USER STORY

**As an Authorized Staff Member, I want to generate temporary Wi-Fi credentials for clients with confirmed bookings so that they can securely access the co-working space's internet during their reservation period.**

---

# FUNCTIONAL REQUIREMENTS

### FR-1. Display Confirmed Bookings

The system shall display only bookings with a **Confirmed** status that have not yet been assigned Wi-Fi credentials.

**Acceptance Criteria**
- Only confirmed bookings appear in the booking selection list.
- Cancelled, Pending, or Completed bookings are excluded.

---

### FR-2. Generate Wi-Fi Credentials

The system shall generate a unique Wi-Fi username and password for the selected booking.

**Acceptance Criteria**
- Username and password are automatically generated.
- Credentials are unique.
- Credentials are saved to the **wifi_access** table.

---

### FR-3. Assign Wi-Fi Validity Period

The system shall assign an activation time and expiration time based on the booking schedule.

**Acceptance Criteria**
- Activation time is recorded.
- Expiration time is automatically calculated according to the booking duration.
- Expiration date and time are stored in the database.

---

### FR-4. Activate Wi-Fi Access

The system shall activate Wi-Fi credentials after successful generation.

**Acceptance Criteria**
- Status changes to **Active**.
- Credentials become available for printing or viewing.

---

### FR-5. Deactivate Expired Credentials

The system shall allow staff to deactivate Wi-Fi credentials after expiration or when manually disabled.

**Acceptance Criteria**
- Status changes to **Expired** or **Inactive**.
- Credentials can no longer be used.

---

### FR-6. Search Wi-Fi Records

The system shall allow staff to search Wi-Fi access records.

**Acceptance Criteria**
Staff can search by:

- Wi-Fi ID
- Client Name
- Booking ID
- Username
- Status

Matching records are displayed in the table.

---

### FR-7. View Wi-Fi Access Records

The system shall display all generated Wi-Fi credentials.

**Acceptance Criteria**
The table displays:

- Wi-Fi ID
- Booking ID
- Client Name
- Username
- Activation Time
- Expiration Time
- Status

---

### FR-8. Print Wi-Fi Credentials

The system shall allow staff to print the generated Wi-Fi credentials.

**Acceptance Criteria**
- Printable credential slip contains:
  - Client Name
  - Booking ID
  - Username
  - Password
  - Activation Time
  - Expiration Time

---

# UI REQUIREMENTS

| Component Name | Type | Behavior |
|----------------|------|----------|
| cboBooking | JComboBox | Displays confirmed bookings without Wi-Fi credentials |
| txtWifiID | JTextField | Auto-generated, read-only |
| txtClientName | JTextField | Displays selected client, read-only |
| txtUsername | JTextField | Displays generated username |
| txtPassword | JTextField | Displays generated password |
| txtActivationTime | JTextField | Displays activation time, read-only |
| txtExpirationTime | JTextField | Displays expiration time, read-only |
| cboStatus | JComboBox | Displays Active, Expired, Inactive |
| tblWifiAccess | JTable | Displays Wi-Fi access records |
| txtSearch | JTextField | Search Wi-Fi records |
| btnGenerate | JButton | Generates Wi-Fi credentials |
| btnActivate | JButton | Activates credentials |
| btnDeactivate | JButton | Deactivates credentials |
| btnPrint | JButton | Prints Wi-Fi credentials |
| btnRefresh | JButton | Reloads Wi-Fi records |
| btnClear | JButton | Clears form |

---

### Required Field Behavior

If no confirmed booking is selected:

Display:

> "Please select a confirmed booking."

Credential generation is not allowed.

---

### After Successful Generation

- Display:

> "Wi-Fi credentials generated successfully."

- Refresh Wi-Fi access table.
- Display generated username and password.
- Enable Print button.

---

### Error Messages

| Situation | Message |
|-----------|---------|
| No booking selected | Please select a confirmed booking. |
| Booking not confirmed | Wi-Fi access can only be generated for confirmed bookings. |
| Wi-Fi already exists | Wi-Fi credentials have already been generated for this booking. |
| Database connection failed | Unable to connect to the database. |
| Failed to generate credentials | Unable to generate Wi-Fi credentials. Please try again. |
| Credential already expired | Wi-Fi credentials have already expired. |

---

# DATA REQUIREMENTS (DATABASE INTERACTION)

| Database Action | SQL Statement | Table |
|-----------------|---------------|-------|
| Load confirmed bookings | SELECT | bookings |
| Load client information | SELECT | clients |
| Check existing Wi-Fi credentials | SELECT | wifi_access |
| Generate Wi-Fi credentials | INSERT | wifi_access |
| Display Wi-Fi records | SELECT | wifi_access |
| Search Wi-Fi records | SELECT | wifi_access |
| Activate Wi-Fi | UPDATE | wifi_access |
| Deactivate Wi-Fi | UPDATE | wifi_access |
| Retrieve logged-in staff | SELECT | users |

---

## Columns Read

### bookings

- booking_id
- client_id
- room_id
- booking_date
- start_time
- end_time
- status

### clients

- client_id
- full_name

### wifi_access

- wifi_id
- booking_id
- username
- password
- activation_time
- expiration_time
- status
- generated_by
- generated_at

### users

- user_id
- full_name

---

## Columns Written

### wifi_access

- wifi_id
- booking_id
- username
- password
- activation_time
- expiration_time
- status
- generated_by
- generated_at

---

# VALIDATION RULES

Before generating Wi-Fi credentials, the following conditions must be true:

- Booking must be selected.
- Booking status must be **Confirmed**.
- Booking must not already have Wi-Fi credentials.
- Client must exist.
- Logged-in staff must exist.
- Generated username must be unique.
- Generated password must not be empty.
- Activation time must be earlier than expiration time.

---

# NON-FUNCTIONAL REQUIREMENTS

## Performance

- Wi-Fi credential generation shall complete within **1 second**.
- Wi-Fi access records shall load within **2 seconds** under normal conditions.

---

## Usability

- Generated credentials shall be clearly visible.
- Print button shall remain disabled until credentials are generated.
- Status indicators shall be easy to understand.
- Search results shall update quickly.

---

## Error Handling

- Friendly error messages shall be displayed for all database failures.
- Duplicate Wi-Fi credentials shall be prevented.
- Invalid operations shall not crash the application.

---

## Consistency

- Java Swing component naming conventions shall be followed:
  - txt
  - lbl
  - cbo
  - btn
  - tbl

- Date and time shall use a consistent format throughout the system.

---

# DEPENDENCIES

This panel depends on:

- **Booking Panel** (confirmed bookings)
- **Client Panel** (client information)
- **User Login Module** (logged-in staff information)
- **Bookings Table**
- **Clients Table**
- **WiFi_Access Table**
- **Users Table**

The panel requires the logged-in user's **user_id** to record which staff member generated the Wi-Fi credentials.

---

# OUT OF SCOPE

The Wi-Fi Access Panel **does not**:

- Create or modify bookings (handled by the Booking Panel).
- Register clients (handled by the Client Panel).
- Manage room information (handled by the Room Panel).
- Manage staff accounts or user roles (handled by the User Management Panel).
- Configure or manage the physical Wi-Fi router or network hardware.
- Process payments or issue receipts.
- Send Wi-Fi credentials via email or SMS.