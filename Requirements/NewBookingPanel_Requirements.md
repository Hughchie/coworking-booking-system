PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

- **Panel Name (file name):** NewBookingPanel.java / NewBookingPanel.form
- **Assigned Member:** edyeeey
- **Date Started:** 07/27/2026
- **Target Completion Date:** ??
- **Tables This Panel Touches:** Clients (read-only), Rooms (read-only), Bookings (read/write), ActionLog (write-only, if the team implements audit logging)

---

## PURPOSE

Allows authorized staff to create a room booking on behalf of a registered client. The panel loads available client and room records, validates the selected schedule and participant count, prevents overlapping room reservations, and saves a valid booking with the responsible staff member attached.

---

## USER STORY

As an **authorized staff member**, I want to **select a registered client, room, date, time, and participant count** so that **I can create a valid booking without double-booking a room or exceeding its capacity**.

---

## FUNCTIONAL REQUIREMENTS

### FR-1 — Load selectable clients

The system shall load registered clients from the `Clients` table into `cboClient`.

**Acceptance criteria:**

- `cboClient` displays available client records when the panel opens.
- Each displayed client maps to the correct `client_id`.
- `refreshData()` reloads the client list so newly registered clients appear without restarting the application.

### FR-2 — Load selectable rooms

The system shall load rooms from the `Rooms` table into `cboRoom`.

**Acceptance criteria:**

- `cboRoom` displays rooms that may be selected for a booking.
- Each displayed room maps to the correct `room_id`.
- The selected room's type, capacity, amenities, and status can be shown to the staff member.
- `refreshData()` reloads the room list so RoomPanel changes appear without restarting the application.

**Team note:** The current RoomPanel requirements use `Available`, `Booked`, and `Maintenance` as room statuses and say NewBookingPanel should filter to `status = 'Available'`. Confirm this exact behavior with the RoomPanel owner because booking availability is also checked by date and time.

### FR-3 — Capture complete booking information

The system shall require the following information before saving:

- Registered client
- Selected room
- Booking date
- Start time
- End time
- Expected number of participants

**Acceptance criteria:**

- A booking cannot be submitted when any required value is missing.
- The panel displays a clear inline validation message through `lblStatus`.
- No database insert is attempted while required data is invalid.

### FR-4 — Validate the selected date and time

The system shall validate the booking date, start time, and end time.

**Acceptance criteria:**

- End time must be later than start time.
- A booking cannot use an invalid date/time combination.
- The panel shows a clear message such as:
  `"End time must be later than start time."`

**Team decision required:** Confirm whether past dates and past times on the current date must be blocked.

### FR-5 — Validate room capacity

The system shall prevent a booking when the expected participant count is greater than the selected room's capacity.

**Acceptance criteria:**

- Participant count must be a positive whole number.
- The panel retrieves the selected room's capacity.
- When `participantCount > roomCapacity`, saving is blocked.
- The user sees:
  `"The selected room cannot accommodate the expected number of participants."`

### FR-6 — Detect overlapping bookings

The system shall prevent the same room from being booked for overlapping time periods on the same date.

**Acceptance criteria:**

- Before inserting, the system checks existing non-cancelled bookings for the selected room and date.
- A conflict exists when an existing booking starts before the requested end time and ends after the requested start time.
- When a conflict exists, no booking is inserted.
- The user sees:
  `"This room is already booked for the selected time. Please choose a different time or room."`
- A booking ending exactly when another booking starts is allowed.

### FR-7 — Save a valid booking

The system shall insert a valid booking into the `Bookings` table.

**Acceptance criteria:**

- The inserted row contains `client_id`, `room_id`, the responsible `staff_id`, `booking_date`, `start_time`, `end_time`, `no_of_participants`, and `status`.
- The responsible staff ID comes from the shared session in `MainJframe`.
- The system displays:
  `"Booking saved successfully."`
- The form clears after a successful insert.

**Team decision required:** Confirm the initial booking status:

- `Pending`, so BookingListPanel confirms it later; or
- `Confirmed`, as used in the sample booking INSERT in the UI regulations.

### FR-8 — Record the staff action

The system shall record who created the booking and when.

**Acceptance criteria:**

- At minimum, the booking row stores the logged-in `staff_id`.
- If the team implements an `ActionLog` table, the panel also records the booking creation action, affected booking ID, timestamp, and responsible user.
- Failure of required audit logging must not be silently ignored.

### FR-9 — Clear the form

The system shall allow staff to clear all unsaved booking inputs.

**Acceptance criteria:**

- Clicking `btnClear` resets client, room, date, time, participant count, room details, and `lblStatus`.
- Clearing the form does not alter saved database records.

---

## UI REQUIREMENTS

| Component               | Type                    | Behavior                                                                     |
| ----------------------- | ----------------------- | ---------------------------------------------------------------------------- |
| `cboClient`             | JComboBox               | Required; lists registered clients while preserving each `client_id`         |
| `cboRoom`               | JComboBox               | Required; lists selectable rooms while preserving each `room_id`             |
| `lblRoomTypeValue`      | JLabel                  | Shows selected room type                                                     |
| `lblRoomCapacityValue`  | JLabel                  | Shows selected room capacity                                                 |
| `lblRoomAmenitiesValue` | JLabel                  | Shows selected room amenities                                                |
| `spnBookingDate`        | JSpinner (date model)   | Required; selects booking date                                               |
| `spnStartTime`          | JSpinner (time model)   | Required; selects start time                                                 |
| `spnEndTime`            | JSpinner (time model)   | Required; selects end time                                                   |
| `spnParticipants`       | JSpinner (number model) | Required; minimum value `1`                                                  |
| `btnSaveBooking`        | JButton                 | Validates and inserts the booking; disabled while saving                     |
| `btnClear`              | JButton                 | Clears unsaved form values                                                   |
| `lblStatus`             | JLabel                  | Displays validation, success, or status messages; hidden or blank by default |

### Layout

Follow the shared panel structure:

```text
NewBookingPanel
├── pnlHeader
│   └── lblTitle — "New Booking"
├── pnlContent
│   ├── Client and Room section
│   ├── Selected Room details
│   └── Date, time, and participant fields
└── pnlFooter
    ├── lblStatus
    ├── btnClear
    └── btnSaveBooking
```

### Required behavior

- Use a single `JPanel`; do not create another `JFrame`.
- The panel must accept `MainJframe mainFrame` in its constructor.
- The content area should stretch with the main window.
- Buttons remain fixed-size and are placed at the bottom-right.
- `lblStatus` appears at the bottom-left.
- FlatLaf is inherited from `MainJframe`; the panel must not set its own Look and Feel.
- Use the approved navy/amber brand palette only where allowed by the shared UI regulations.

---

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action                 | SQL Type | Table(s)  | Notes                                                                             |
| ---------------------- | -------- | --------- | --------------------------------------------------------------------------------- |
| Load clients           | SELECT   | Clients   | Retrieve at least `client_id`, `name`, and contact information needed for display |
| Load rooms             | SELECT   | Rooms     | Retrieve at least `room_id`, `room_type`, `capacity`, `amenities`, and `status`   |
| Check booking conflict | SELECT   | Bookings  | Same `room_id` and `booking_date`; ignore `Cancelled`; detect time overlap        |
| Save booking           | INSERT   | Bookings  | Save client, room, staff, schedule, participants, and agreed initial status       |
| Record audit entry     | INSERT   | ActionLog | Only if the team confirms and creates this table                                  |

### Suggested conflict condition

```sql
SELECT COUNT(*)
FROM Bookings
WHERE room_id = ?
  AND booking_date = ?
  AND status <> 'Cancelled'
  AND start_time < ?
  AND end_time > ?;
```

Parameter order for the final two placeholders:

1. Requested end time
2. Requested start time

### Expected Booking columns

- `booking_id`
- `client_id`
- `room_id`
- `staff_id`
- `booking_date`
- `start_time`
- `end_time`
- `no_of_participants`
- `status`

**Schema check required:** Confirm these exact names and capitalization before coding because no finalized SQL schema was included in the reviewed repository.

---

## VALIDATION RULES

- `cboClient` must contain a valid selected client.
- `cboRoom` must contain a valid selected room.
- Booking date, start time, and end time are required.
- End time must be later than start time.
- Participant count must be a positive whole number.
- Participant count must not exceed room capacity.
- The selected room must not have an overlapping non-cancelled booking.
- Only an authenticated and authorized staff member may save a booking.
- The Save button must be disabled while the database request is in progress to prevent duplicate submission.

---

## ERROR AND STATUS MESSAGES

| Situation                 | Message                                                                                      |
| ------------------------- | -------------------------------------------------------------------------------------------- |
| Missing required value    | `Please complete all required booking fields.`                                               |
| Invalid time range        | `End time must be later than start time.`                                                    |
| Invalid participant count | `Participant count must be greater than zero.`                                               |
| Capacity exceeded         | `The selected room cannot accommodate the expected number of participants.`                  |
| Booking conflict          | `This room is already booked for the selected time. Please choose a different time or room.` |
| Missing session           | `Your session is invalid. Please log in again.`                                              |
| Successful save           | `Booking saved successfully.`                                                                |
| Database error            | `Unable to save the booking. Please check your connection and try again.`                    |

All `SQLException`s must be caught. Show a friendly `JOptionPane` error dialog and print the stack trace only to the developer console.

---

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Client/room loading and conflict checking should normally complete within 1 second on the local database.
- **Usability:** Labels clearly identify every field; keyboard navigation is logical; the Save action is not mouse-only.
- **Reliability:** The conflict and capacity checks must run immediately before the INSERT, not only when a room is first selected.
- **Security:** Use `PreparedStatement` for every query. Do not concatenate user-controlled values into SQL.
- **Consistency:** Follow the team's `cbo`, `spn`, `btn`, `lbl`, and `pnl` naming conventions.
- **Maintainability:** Database connection must use `DBConnection.getConnection()`. Do not hardcode a JDBC URL.
- **Integration:** Implement `refreshData()` to reload clients and rooms every time MainJframe shows this card.

---

## DEPENDENCIES

- Depends on `Clients` records created through `ClientPanel`.
- Depends on `Rooms` records created through `RoomPanel`.
- Depends on the final `Bookings` table schema and agreed booking status values.
- Depends on `MainJframe` or the shared session utility for the current staff ID and role.
- `BookingListPanel`, `HomePanel`, `WifiAccessPanel`, and `ReportsPanel` depend on bookings created here.
- Audit logging depends on the team deciding whether an `ActionLog` table will be implemented.

---

## OPEN QUESTIONS FOR TEAM CHECK-IN

1. Should a new booking begin as `Pending` or `Confirmed`?
2. Which roles may create bookings: Administrator, Front Desk Staff, Booking Staff, and/or Authorized Co-Working Space Personnel?
3. Should past booking dates and times be blocked?
4. Should `cboRoom` list only rows with `status = 'Available'`, as stated by RoomPanel requirements?
5. Does the final schema use `staff_id` or `user_id` for the responsible staff account?
6. Will an `ActionLog` table be implemented now, or will `staff_id` and timestamps in `Bookings` be sufficient for the first version?
7. What are the exact status values and capitalization used in the database?
8. Should a client be selectable only when active, if the team later adds a client status field?

---

## OUT OF SCOPE

- This panel does not register or update client records; that belongs to `ClientPanel`.
- This panel does not add or edit room records; that belongs to `RoomPanel`.
- This panel does not update, confirm, cancel, or display existing bookings; that belongs to `BookingListPanel`.
- This panel does not generate Wi-Fi credentials; that belongs to `WifiAccessPanel`.
- This panel does not generate reports.
- This panel does not directly navigate to other modules; navigation belongs to the shared sidebar and `MainJframe`.
