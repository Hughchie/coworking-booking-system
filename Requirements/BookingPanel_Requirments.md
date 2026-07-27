# PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access Management System

**Panel Name (file name):** BookingPanel.md  
**Assigned Member:**S4lvdr
**Date Started:** July 27, 2026  
**Target Completion Date:** ____________________  
**Tables This Panel Touches:**
- bookings
- clients
- rooms
- users (staff)
- wifi_access (read only for booking status)

---

# PURPOSE

The Booking Panel allows authorized staff to create, update, view, and cancel reservations for co-working spaces, meeting rooms, and conference rooms. It ensures room availability, prevents scheduling conflicts, and records all booking information in the database.

---

# USER STORY

**As a Front Desk Staff, I want to create and manage room bookings so that clients can reserve available workspaces without schedule conflicts.**

---

# FUNCTIONAL REQUIREMENTS

### FR-1. Create New Booking

The system shall allow authorized staff to create a new booking for a client.

**Acceptance Criteria**
- Staff can enter all required booking details.
- Booking is saved successfully in the **bookings** table.
- A confirmation message is displayed after saving.

---

### FR-2. Check Room Availability

The system shall verify that the selected room is available before saving a booking.

**Acceptance Criteria**
- If another confirmed booking overlaps the selected date and time, the system displays:
  > "Selected room is unavailable for the chosen schedule."
- Booking is not saved.

---

### FR-3. Validate Room Capacity

The system shall prevent bookings that exceed the selected room's maximum capacity.

**Acceptance Criteria**
- If participant count exceeds room capacity, Save is disabled or an error message is displayed.
- Booking cannot be saved until corrected.

---

### FR-4. Record Logged-in Staff

The system shall record which staff member created the booking.

**Acceptance Criteria**
- The logged-in user's **user_id** is automatically stored in the booking record.

---

### FR-5. Edit Existing Booking

The system shall allow authorized staff to modify booking information before the booking date.

**Acceptance Criteria**
- Updated booking information is saved successfully.
- Changes are reflected immediately in the booking list.

---

### FR-6. Cancel Booking

The system shall allow staff to cancel an existing booking.

**Acceptance Criteria**
- Booking status changes to **Cancelled**.
- Cancelled bookings no longer appear as active reservations.

---

### FR-7. Search Booking

The system shall allow staff to search bookings.

**Acceptance Criteria**
Staff can search by:
- Booking ID
- Client Name
- Room
- Date
- Booking Status

Matching records are displayed instantly.

---

### FR-8. Display Booking List

The system shall display all bookings.

**Acceptance Criteria**
The table displays:

- Booking ID
- Client Name
- Room
- Booking Date
- Start Time
- End Time
- Status

---

# UI REQUIREMENTS

| Component Name | Type | Behavior |
|----------------|------|----------|
| txtBookingID | JTextField | Auto-generated, read-only |
| cboClient | JComboBox | Displays registered clients |
| cboRoom | JComboBox | Displays available rooms |
| txtParticipants | JTextField | Accepts number of participants |
| dcBookingDate | JDateChooser | Select booking date |
| cboStartTime | JComboBox | Select booking start time |
| cboEndTime | JComboBox | Select booking end time |
| txtPurpose | JTextArea | Booking purpose |
| lblRoomCapacity | JLabel | Displays selected room capacity |
| tblBookings | JTable | Displays booking records |
| txtSearch | JTextField | Search bookings |
| btnSave | JButton | Saves booking |
| btnUpdate | JButton | Updates booking |
| btnDelete | JButton | Cancels booking |
| btnClear | JButton | Clears form |
| btnSearch | JButton | Searches booking |

### Required Field Behavior

If any required field is empty:

- Client
- Room
- Booking Date
- Start Time
- End Time
- Participant Count

The system displays:

> "Please complete all required fields."

Booking will not be saved.

---

### After Successful Save

- Display:

> "Booking saved successfully."

- Clear all input fields.
- Refresh booking table.
- Generate the next Booking ID.

---

### Error Messages

| Situation | Message |
|-----------|---------|
| Empty required fields | Please complete all required fields. |
| Room unavailable | Selected room is unavailable. |
| Invalid booking time | End time must be later than start time. |
| Participant exceeds room capacity | Participant count exceeds room capacity. |
| Database connection failed | Unable to connect to the database. Please try again later. |
| Duplicate booking | Booking already exists for the selected schedule. |

---

# DATA REQUIREMENTS (DATABASE INTERACTION)

| Database Action | SQL Statement | Table |
|-----------------|---------------|-------|
| Load clients | SELECT | clients |
| Load available rooms | SELECT | rooms |
| Load bookings | SELECT | bookings |
| Search bookings | SELECT | bookings |
| Save booking | INSERT | bookings |
| Update booking | UPDATE | bookings |
| Cancel booking | UPDATE | bookings |
| Check booking conflicts | SELECT | bookings |
| Get logged-in user | SELECT | users |

---

## Columns Read

### bookings

- booking_id
- client_id
- room_id
- booking_date
- start_time
- end_time
- participants
- purpose
- status
- created_by

### clients

- client_id
- full_name

### rooms

- room_id
- room_name
- room_type
- capacity
- availability_status

### users

- user_id
- full_name

---

## Columns Written

### bookings

- booking_id
- client_id
- room_id
- booking_date
- start_time
- end_time
- participants
- purpose
- status
- created_by

---

# VALIDATION RULES

Before saving, the following conditions must be true:

- Client must be selected.
- Room must be selected.
- Booking date must not be empty.
- Booking date cannot be in the past.
- Start time must be selected.
- End time must be selected.
- End time must be later than start time.
- Participant count must be greater than zero.
- Participant count must not exceed room capacity.
- Selected room must be available.
- Booking schedule must not overlap an existing confirmed booking.
- Logged-in user must exist.

---

# NON-FUNCTIONAL REQUIREMENTS

## Performance

- Room availability checking shall complete within **1 second**.
- Booking list shall load within **2 seconds** under normal conditions.

---

## Usability

- All buttons shall have descriptive text labels.
- Required fields shall be clearly indicated.
- Error messages shall be easy to understand.
- Booking table shall support scrolling and sorting.

---

## Error Handling

- Database errors shall display user-friendly messages.
- The application shall prevent duplicate bookings.
- Invalid input shall never crash the application.

---

## Consistency

- Component names shall follow Java Swing naming conventions:
  - txt
  - lbl
  - cbo
  - btn
  - tbl
  - dc
- Date and time shall use a consistent format throughout the system.

---

# DEPENDENCIES

This panel depends on:

- **Clients Panel** (registered clients)
- **Rooms Panel** (available rooms and room capacity)
- **User Login Module** (logged-in staff information)
- **Bookings Table**
- **Rooms Table**
- **Clients Table**
- **Users Table**

The panel requires the logged-in user's **user_id** to record who created or modified the booking.

---

# OUT OF SCOPE

The Booking Panel **does not**:

- Create, edit, or delete room information (handled by the Room Panel).
- Register new clients (handled by the Client Panel).
- Generate Wi-Fi usernames or passwords (handled by the Wi-Fi Access Panel).
- Manage user accounts or staff roles (handled by the User Management Panel).
- Process payments or billing.
- Send email or SMS notifications.