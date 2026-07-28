PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

- **Panel Name (file name):** BookingListPanel.java / BookingListPanel.form
- **Assigned Member:** edyeeey
- **Date Started:** 07/28/2026
- **Target Completion Date:** ??
- **Tables This Panel Touches:** Bookings (read/write), Clients (read-only), Rooms (read-only), Users/Staff (read-only for display/session), WifiAccess (optional read-only indicator), ActionLog (write-only if implemented)

---

## PURPOSE

Allows authorized staff to view, search, filter, confirm, modify, and cancel existing bookings. It also provides daily, weekly, and monthly schedule views and can hand a selected confirmed booking to `WifiAccessPanel` for temporary Wi-Fi credential generation.

Cancelled bookings are never deleted. Any modification that changes the Room, date, time, or participant count must repeat the same conflict and capacity validation used when creating a booking.

---

## USER STORY

As an **authorized staff member**, I want to **view and manage existing bookings** so that **I can keep reservation schedules accurate, prevent conflicts, retain cancelled records, and generate Wi-Fi access for eligible confirmed bookings**.

---

## FUNCTIONAL REQUIREMENTS

### FR-1 — Load and display booking records

The system shall load booking records into `tblBookings`.

**Acceptance criteria:**

- `tblBookings` displays booking ID, client, Room, booking date, start time, end time, participant count, status, and responsible staff information when available.
- Client and Room names/details are loaded through joins rather than showing only foreign-key IDs.
- The table is read-only; staff must use the panel’s action controls to modify a booking.
- `refreshData()` reloads the latest records every time `BookingListPanel` is shown.
- A booking created in `NewBookingPanel` appears without restarting the application.

### FR-2 — Search booking records

The system shall allow staff to search bookings.

**Acceptance criteria:**

- `txtSearchBooking` searches relevant text such as client name, Room name/type, or booking ID.
- Search does not directly modify database records.
- Clearing the search field restores the current filtered booking list.
- No matching results display an empty table with a clear status message instead of an error.

### FR-3 — Filter booking records

The system shall allow staff to filter bookings by status and date range.

**Acceptance criteria:**

- `cboStatusFilter` supports at least **All**, **Confirmed**, and **Cancelled**.
- Add **Pending** and **Completed** only if those values are included in the final database status set.
- `spnStartDate` and `spnEndDate` filter bookings by `booking_date`.
- End date cannot be earlier than start date.
- `btnApplyFilter` reloads the table using the selected filters.
- `btnClearFilter` restores the default view.

### FR-4 — Provide daily, weekly, and monthly schedule views

The system shall allow staff to view bookings using daily, weekly, and monthly periods.

**Acceptance criteria:**

- Staff selects a schedule period using `cboViewMode` or equivalent controls.
- **Daily** displays bookings for one selected date.
- **Weekly** displays bookings for the selected week.
- **Monthly** displays bookings for the selected month.
- Cancelled bookings may remain visible when **All** or **Cancelled** is selected, but they must be visually distinguishable from active bookings.
- The first version may implement these periods as filtered table views unless the team explicitly requires a graphical calendar component.

### FR-5 — Select a booking for an action

The system shall store the selected booking ID when staff selects a row.

**Acceptance criteria:**

- Selecting a valid row stores the corresponding `booking_id`.
- `btnModifyBooking`, `btnConfirmBooking`, `btnCancelBooking`, and `btnGenerateWifi` update their enabled states according to the booking status and staff permissions.
- Clearing the selection disables actions that require a selected booking.
- Hidden IDs or model objects are used so actions always target the correct record even after sorting or filtering.

### FR-6 — View booking details

The system shall allow staff to review the complete details of the selected booking.

**Acceptance criteria:**

- The detail view includes client, Room, Room capacity, date, start time, end time, participant count, status, and responsible staff information when available.
- The details may be displayed in read-only fields, a detail panel, or a modal `JDialog`.
- The detail view must not open a second application `JFrame`.

### FR-7 — Modify an existing booking

The system shall allow authorized staff to modify an eligible booking.

**Editable information may include:**

- Client
- Room
- Booking date
- Start time
- End time
- Number of participants

**Acceptance criteria:**

- Modify is blocked when no booking is selected.
- Cancelled bookings cannot be modified unless the team explicitly approves restoration.
- The system validates required fields.
- End time must be later than start time.
- Room capacity is checked again.
- Booking conflict detection is run again for the proposed Room/date/time.
- The conflict query excludes the booking currently being modified.
- A failed validation does not update the database.
- A successful update refreshes `tblBookings` and displays:
  `"Booking updated successfully."`

### FR-8 — Detect conflicts during modification

The system shall prevent a modified booking from overlapping another non-cancelled booking for the same Room and date.

**Acceptance criteria:**

- A conflict exists when:
  `requestedStart < existingEnd AND requestedEnd > existingStart`
- The currently edited booking is excluded using `booking_id <> ?`.
- A booking ending exactly when another booking begins is allowed.
- On conflict, the update is blocked and the user sees:
  `"This room is already booked for the selected time. Please choose a different time or room."`

### FR-9 — Validate Room capacity during modification

The system shall prevent a modified booking when the participant count exceeds the selected Room’s capacity.

**Acceptance criteria:**

- Participant count must be a positive whole number.
- Capacity is retrieved from the selected Room record.
- When participant count is greater than Room capacity, the update is blocked.
- The user sees:
  `"The selected room cannot accommodate the expected number of participants."`

### FR-10 — Confirm a booking

The system shall allow authorized staff to confirm an eligible booking.

**Acceptance criteria:**

- Confirm is blocked when no booking is selected.
- A cancelled booking cannot be confirmed.
- A booking already marked **Confirmed** does not create a duplicate update.
- The system changes the status to `Confirmed`.
- The action records the responsible staff member and time using the final audit/session design.
- The table refreshes and the user sees:
  `"Booking confirmed successfully."`

**Team consistency note:** The finalized create-booking workflow currently says new bookings are saved directly as `Confirmed`. If the team keeps that rule, the Confirm action may be unnecessary for newly created bookings and should only support imported, older, or `Pending` records. The team must reconcile this before coding.

### FR-11 — Cancel a booking without deleting it

The system shall allow authorized staff to cancel a booking.

**Acceptance criteria:**

- Cancel is blocked when no booking is selected.
- The system asks for confirmation before changing the status.
- A booking already marked `Cancelled` cannot be cancelled again.
- Cancellation performs an `UPDATE`, never a `DELETE`.
- The booking remains visible in history, filters, and reports.
- The responsible staff member and action time are recorded using the final audit design.
- The user sees:
  `"Booking cancelled successfully."`

**Open policy:** Confirm whether a cancellation reason is required.

### FR-12 — Generate Wi-Fi access for a selected booking

The system shall allow staff to send an eligible booking to `WifiAccessPanel`.

**Acceptance criteria:**

- A valid booking row must be selected.
- Only a booking with the final eligible status, initially `Confirmed`, can proceed.
- The panel calls:
  `mainFrame.goToWifiAccess(selectedBookingId);`
- `BookingListPanel` does not create a direct reference to `WifiAccessPanel`.
- `WifiAccessPanel.loadForBooking(int bookingId)` receives the selected booking and preloads its client and booking details.
- No Wi-Fi record is inserted by `BookingListPanel` itself.

### FR-13 — Preserve accurate action-button states

The system shall enable or disable action buttons based on the selected booking and its status.

**Proposed behavior:**

| Selected booking state  |                      Modify |  Confirm |   Cancel |      Generate Wi-Fi |
| ----------------------- | --------------------------: | -------: | -------: | ------------------: |
| No selection            |                    Disabled | Disabled | Disabled |            Disabled |
| Pending, if supported   |                     Enabled |  Enabled |  Enabled |            Disabled |
| Confirmed               |  Enabled, subject to policy | Disabled |  Enabled |             Enabled |
| Cancelled               |                    Disabled | Disabled | Disabled |            Disabled |
| Completed, if supported | Disabled, subject to policy | Disabled | Disabled | Optional / Disabled |

The final behavior must follow the agreed status list and role permissions.

### FR-14 — Refresh after every successful action

The system shall reload the booking list after a successful confirm, modification, or cancellation.

**Acceptance criteria:**

- The changed row immediately reflects the new values/status.
- Current search and filter settings are preserved when practical.
- The selected booking is cleared or safely reselected.
- Button states are recalculated after the refresh.

### FR-15 — Record the responsible staff member

The system shall identify the logged-in staff member for every booking action.

**Acceptance criteria:**

- The panel verifies that a valid authenticated session exists before Modify, Confirm, or Cancel.
- The responsible ID comes from `MainJframe.getCurrentUserId()` or the final agreed session source.
- Action attribution and timestamps follow the final database design.
- A missing or invalid session blocks the action and displays:
  `"Your session is invalid. Please log in again."`

**Schema gap to resolve:** A single `Bookings.staff_id` can identify the original creator, but it may not be enough to separately identify who later modified, confirmed, or cancelled the booking. Confirm whether an `ActionLog`, separate action columns, or another audit structure will be added.

---

## UI REQUIREMENTS

| Component           | Type            | Behavior                                                                              |
| ------------------- | --------------- | ------------------------------------------------------------------------------------- |
| `lblTitle`          | JLabel          | Displays **Booking Management** or **Booking List**; bold 18pt                        |
| `txtSearchBooking`  | JTextField      | Searches client, Room, or booking ID                                                  |
| `cboStatusFilter`   | JComboBox       | Filters by final booking statuses                                                     |
| `cboViewMode`       | JComboBox       | Options: Daily, Weekly, Monthly, or All Records                                       |
| `spnStartDate`      | JSpinner (date) | Start date for custom/date-range filtering                                            |
| `spnEndDate`        | JSpinner (date) | End date; must not be before start date                                               |
| `btnApplyFilter`    | JButton         | Applies search/date/status filters                                                    |
| `btnClearFilter`    | JButton         | Resets filters                                                                        |
| `tblBookings`       | JTable          | Read-only booking list                                                                |
| `scrBookings`       | JScrollPane     | Contains `tblBookings`; stretches in both directions                                  |
| `btnViewDetails`    | JButton         | Displays selected booking details                                                     |
| `btnModifyBooking`  | JButton         | Opens/enables editing for the selected eligible booking                               |
| `btnConfirmBooking` | JButton         | Confirms an eligible selected booking                                                 |
| `btnCancelBooking`  | JButton         | Soft-cancels the selected booking after confirmation                                  |
| `btnGenerateWifi`   | JButton         | Calls `mainFrame.goToWifiAccess(selectedBookingId)` for an eligible confirmed booking |
| `lblStatus`         | JLabel          | Displays validation, success, empty-result, or status messages                        |

### Suggested table columns

```text
Booking ID | Client | Room | Date | Start Time | End Time | Participants | Status | Created By
```

Add or rename the final column according to the final schema.

### Suggested layout

```text
BookingListPanel
├── pnlHeader
│   └── lblTitle — "Booking Management"
├── pnlContent
│   ├── pnlFilters
│   │   ├── txtSearchBooking
│   │   ├── cboStatusFilter
│   │   ├── cboViewMode
│   │   ├── spnStartDate
│   │   ├── spnEndDate
│   │   ├── btnApplyFilter
│   │   └── btnClearFilter
│   ├── scrBookings
│   │   └── tblBookings
│   └── optional read-only/edit detail area
└── pnlFooter
    ├── lblStatus
    ├── btnViewDetails
    ├── btnModifyBooking
    ├── btnConfirmBooking
    ├── btnCancelBooking
    └── btnGenerateWifi
```

### Required UI behavior

- Build one `JPanel`; do not create another application `JFrame`.
- Constructor must accept `MainJframe mainFrame`.
- Implement `refreshData()`.
- `tblBookings` must be inside `scrBookings` and must be read-only.
- The table and scroll pane stretch with the main window.
- Filter controls and buttons stay fixed vertically.
- Action buttons are disabled when no valid row is selected.
- Buttons are disabled while their database action is running to prevent duplicate requests.
- Keep at least 16–20px internal padding and at least 8px between controls.
- Use FlatLaf inherited from `MainJframe`.
- Follow approved navy/amber styling and component naming rules.
- No panel-level navigation buttons may be added except the task-specific **Generate Wi-Fi** handoff.

---

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action                  | SQL Type      | Table(s)                                               | Notes                                                          |
| ----------------------- | ------------- | ------------------------------------------------------ | -------------------------------------------------------------- |
| Load booking list       | SELECT        | Bookings JOIN Clients JOIN Rooms LEFT JOIN Users/Staff | Display readable names/details                                 |
| Search/filter bookings  | SELECT        | Bookings JOIN Clients JOIN Rooms                       | Filter by text, status, and date                               |
| Load one booking        | SELECT        | Bookings JOIN Clients JOIN Rooms                       | Used for details and edit form                                 |
| Load Room capacity      | SELECT        | Rooms                                                  | Required before modifying participant count                    |
| Check conflict          | SELECT        | Bookings                                               | Same Room/date; ignore Cancelled and current booking           |
| Modify booking          | UPDATE        | Bookings                                               | Update allowed fields by `booking_id`                          |
| Confirm booking         | UPDATE        | Bookings                                               | Set status to `Confirmed`                                      |
| Cancel booking          | UPDATE        | Bookings                                               | Set status to `Cancelled`; never delete                        |
| Check Wi-Fi eligibility | SELECT        | Bookings                                               | Verify selected booking exists and is Confirmed before routing |
| Record audit action     | INSERT/UPDATE | Final audit structure                                  | Depends on team’s chosen schema                                |

### Suggested booking-list query fields

```sql
SELECT
    b.booking_id,
    c.name AS client_name,
    r.room_type,
    b.booking_date,
    b.start_time,
    b.end_time,
    b.no_of_participants,
    b.status,
    b.staff_id
FROM Bookings b
JOIN Clients c ON b.client_id = c.client_id
JOIN Rooms r ON b.room_id = r.room_id
ORDER BY b.booking_date DESC, b.start_time ASC;
```

The exact table/column capitalization must match the final schema.

### Suggested conflict check for an update

```sql
SELECT COUNT(*)
FROM Bookings
WHERE room_id = ?
  AND booking_date = ?
  AND status <> 'Cancelled'
  AND booking_id <> ?
  AND start_time < ?
  AND end_time > ?;
```

Final parameters after `booking_id`:

1. Requested end time
2. Requested start time

### Cancellation rule

```sql
UPDATE Bookings
SET status = 'Cancelled'
WHERE booking_id = ?;
```

A `DELETE FROM Bookings` statement is prohibited for normal cancellation.

---

## VALIDATION RULES

- A valid booking row must be selected before View, Modify, Confirm, Cancel, or Generate Wi-Fi.
- Only authenticated and authorized staff may perform write actions.
- End date in the filter cannot be before start date.
- Modified booking fields cannot be blank.
- Modified end time must be later than start time.
- Participant count must be a positive whole number.
- Participant count cannot exceed Room capacity.
- A modified schedule cannot overlap another non-cancelled booking.
- The conflict query must exclude the current booking.
- Cancelled bookings remain stored and cannot be treated as active conflicts.
- Wi-Fi handoff requires an eligible confirmed booking.
- `PreparedStatement` must be used for all SQL parameters.
- Write-action buttons must be disabled while a request is in progress.

---

## ERROR AND STATUS MESSAGES

| Situation                 | Message                                                                                      |
| ------------------------- | -------------------------------------------------------------------------------------------- |
| No selected booking       | `Please select a booking first.`                                                             |
| Invalid date range        | `End date cannot be earlier than start date.`                                                |
| Missing edit value        | `Please complete all required booking fields.`                                               |
| Invalid time range        | `End time must be later than start time.`                                                    |
| Invalid participant count | `Participant count must be greater than zero.`                                               |
| Capacity exceeded         | `The selected room cannot accommodate the expected number of participants.`                  |
| Booking conflict          | `This room is already booked for the selected time. Please choose a different time or room.` |
| Already confirmed         | `This booking is already confirmed.`                                                         |
| Already cancelled         | `This booking has already been cancelled.`                                                   |
| Ineligible for Wi-Fi      | `Only a confirmed booking can be used to generate Wi-Fi access.`                             |
| Missing session           | `Your session is invalid. Please log in again.`                                              |
| Successful update         | `Booking updated successfully.`                                                              |
| Successful confirmation   | `Booking confirmed successfully.`                                                            |
| Successful cancellation   | `Booking cancelled successfully.`                                                            |
| No matching results       | `No bookings found for the selected filters.`                                                |
| Database load failure     | `Unable to load booking records. Please check your connection and try again.`                |
| Database action failure   | `Unable to update the booking. Please check your connection and try again.`                  |

All `SQLException`s must be caught. Show a friendly `JOptionPane` error dialog and print stack traces only to the developer console.

---

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Normal list loading, filtering, and conflict checks should return within 1–2 seconds on the local database.
- **Usability:** Staff can clearly identify booking status and available actions; button labels must not be icon-only.
- **Reliability:** Capacity and conflict checks must run immediately before the booking `UPDATE`, not only when the edit form opens.
- **Security:** Use `PreparedStatement`; never concatenate search or edit input directly into SQL.
- **Auditability:** Confirm, modify, and cancel actions must remain attributable to the responsible staff member and time according to the final audit design.
- **Consistency:** Follow the team’s `txt`, `cbo`, `spn`, `btn`, `tbl`, `scr`, `lbl`, and `pnl` naming conventions.
- **Maintainability:** Use `DBConnection.getConnection()` and do not hardcode JDBC URLs.
- **Integration:** Use `mainFrame.goToWifiAccess(bookingId)` for the Wi-Fi handoff; panels must not reference each other directly.
- **History preservation:** Cancelled records remain available for history and reporting.

---

## DEPENDENCIES

- Depends on booking records created by `NewBookingPanel`.
- Depends on registered clients from `ClientPanel`.
- Depends on Room records and capacities from `RoomPanel`.
- Depends on the final booking status values and exact database schema.
- Depends on `MainJframe` for session data, `refreshData()` navigation behavior, and `goToWifiAccess(int bookingId)`.
- `WifiAccessPanel` depends on this panel passing the correct confirmed `booking_id`.
- `HomePanel`, `ClientPanel` history, and `ReportsPanel` depend on accurate booking statuses maintained here.
- Audit requirements depend on the team finalizing how later actions are attributed and timestamped.

---

## OPEN QUESTIONS FOR TEAM CHECK-IN

1. New-booking workflow currently saves bookings directly as `Confirmed`; is `Pending` still required, and when is `btnConfirmBooking` used?
2. What is the complete final status set: `Pending`, `Confirmed`, `Cancelled`, and `Completed`, or only a subset?
3. Which roles may modify, confirm, and cancel bookings?
4. May a confirmed booking still be modified, or must it be returned to Pending/reconfirmed?
5. Is a cancellation reason required and, if yes, which table/column stores it?
6. How are the staff member and timestamp for modify/confirm/cancel stored? Is an `ActionLog` table being added?
7. Should daily/weekly/monthly be graphical calendar views or filtered table views for the first version?
8. Should bookings automatically become `Completed` after their end time, and which panel/service owns that logic?
9. Does changing or cancelling a booking affect an already issued Wi-Fi session?
10. Should Room status be manually stored as `Booked`, or should schedule availability always be calculated from bookings?
11. What are the exact final table and column names, including whether the staff key is `staff_id` or `user_id`?
12. Should cancelled bookings be shown by default or only when the user selects **All** or **Cancelled**?
13. Should the selected filters remain after a successful action and refresh?

---

## OUT OF SCOPE

- This panel does not register or update clients.
- This panel does not add or update Room records.
- This panel does not create brand-new bookings; that belongs to `NewBookingPanel`.
- This panel does not generate or insert Wi-Fi credentials; it only routes an eligible booking to `WifiAccessPanel`.
- This panel does not permanently delete booking records.
- This panel does not generate reports.
- This panel does not manage staff accounts.
- Navigation between main modules remains the responsibility of the shared sidebar and `MainJframe`.
