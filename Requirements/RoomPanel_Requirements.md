PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

- **Panel Name (file name):** RoomPanel
- **Assigned Member:** Juliusly1511
- **Date Started:** 07/27/2026
- **Target Completion Date:** ??
- **Tables This Panel Touches:** Rooms (read/write), Bookings (read-only, to check for active bookings before allowing status changes)

## PURPOSE

Allows staff to manage co-working space, meeting room, and conference room records — adding new rooms, editing capacity/amenities/type, and marking rooms as Available, Booked, or under Maintenance.

## USER STORY

As an **administrator or booking staff member**, I want to **view, add, and update room records** so that **staff creating bookings always see accurate room capacity, amenities, and availability**.

## FUNCTIONAL REQUIREMENTS

FR-1. The system shall allow staff to add a new room with type, capacity, amenities, and status.
Acceptance criteria: Submitting the form with all required fields inserts a new row into `Rooms` and it appears in `tblRooms` immediately.

FR-2. The system shall allow staff to edit an existing room's capacity, amenities, and type.
Acceptance criteria: Selecting a room, editing fields, and clicking Update writes changes to `Rooms` and the table reflects the change without restarting the app.

FR-3. The system shall allow staff to mark a room as Available, Booked, or Maintenance.
Acceptance criteria: Changing status via `cboStatus` and saving updates the `status` column in `Rooms`.

FR-4. The system shall prevent a room from being marked Maintenance if it has a Confirmed booking during a future/current time window.
Acceptance criteria: Attempting to set status to Maintenance while an active/future confirmed booking exists shows a warning and blocks the change. *(Depends on Bookings table — coordinate with whoever owns NewBookingPanel/BookingListPanel.)*

FR-5. The system shall let staff filter/search rooms by type or status.
Acceptance criteria: Typing in the search field or selecting a filter narrows `tblRooms` to matching rows.

## UI REQUIREMENTS

| Component | Type | Behavior |
|---|---|---|
| `cboRoomType` | JComboBox | Options: CoworkingSpace, MeetingRoom, ConferenceRoom |
| `txtCapacity` | JTextField | Required, numeric only |
| `txtAmenities` | JTextField or JTextArea | Optional, comma-separated or free text |
| `cboStatus` | JComboBox | Options: Available, Booked, Maintenance |
| `txtSearchRoom` | JTextField | Filters `tblRooms` as-you-type |
| `btnSaveRoom` | JButton | Inserts a new room; disabled until required fields are filled |
| `btnUpdateRoom` | JButton | Enabled only when a row is selected |
| `tblRooms` (in `scrRooms`) | JTable / JScrollPane | Lists all rooms; read-only |
| `lblStatus` | JLabel | Shows save/update confirmation or error text |

- **Empty required field:** Save/Update disabled or blocked with an inline error via `lblStatus`.
- **After successful save:** Form clears, `lblStatus` confirms the save, `tblRooms` refreshes via `refreshData()`.
- **Error messages:** Standard `JOptionPane` error dialog on any `SQLException`. Capacity field rejects non-numeric input with a clear message before it ever reaches the database.

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action | SQL Type | Table | Notes |
|---|---|---|---|
| Add new room | INSERT | Rooms | `room_type, capacity, amenities, status` |
| Update room details | UPDATE | Rooms | by `room_id` |
| List / search rooms | SELECT | Rooms | filtered by type/status when searching |
| Check for active bookings before Maintenance change | SELECT | Bookings | `WHERE room_id = ? AND status = 'Confirmed' AND booking_date >= CURDATE()` |

*Uses `room_type` as the column name to match the SQL convention already used in the Booking sample code, not `type`.*

## VALIDATION RULES

- `cboRoomType` and `txtCapacity` are required.
- `txtCapacity` must be a positive whole number.
- Cannot set status to Maintenance if the room has an active confirmed booking (see FR-4).

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Room list/search should load within 1 second for the expected room count.
- **Usability:** Status dropdown clearly distinguishes Available/Booked/Maintenance (e.g. color-coded label optional, using approved brand palette only).
- **Error Handling:** All DB calls wrapped in try-catch with a friendly dialog; capacity validated client-side before hitting the database.
- **Consistency:** Follows `txt`, `cbo`, `btn`, `tbl`, `lbl`, `scr` naming prefixes.

## DEPENDENCIES

- `NewBookingPanel` depends on this panel's data — it populates `cboRoom` from `Rooms`, filtered to `status = 'Available'`.
- FR-4 depends on `Bookings` table structure and status values owned by whoever builds `NewBookingPanel`/`BookingListPanel` — needs to be confirmed with them so the query and status values match exactly.
- Depends on session data only if room changes need to be staff-attributed for `ActionLog`/audit purposes — confirm with team.

## OUT OF SCOPE

- This panel does not create or manage bookings — that belongs to `NewBookingPanel` / `BookingListPanel`.
- This panel does not automatically flip a room back to Available when a booking ends — that's either a scheduled check or handled when `BookingListPanel` marks a booking Completed (needs team decision on who owns that logic).
- This panel does not delete rooms — only edits and status changes, to preserve booking history/referential integrity.
