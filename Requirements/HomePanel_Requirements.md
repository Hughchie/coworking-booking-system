PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

**Panel Name (file name):** HomePanel.java / HomePanel.form
**Assigned Member:** _(fill in)_
**Date Started:** _(fill in)_
**Target Completion Date:** _(fill in)_
**Tables This Panel Touches:** Bookings, WifiAccess, Rooms (read-only, summary queries only)

---

## PURPOSE

Gives any logged-in staff member an at-a-glance dashboard of the day's activity — today's bookings, currently active Wi-Fi sessions, and room availability status — as the default landing screen after login.

---

## USER STORY

As a **staff member**, I want to **see a summary of today's bookings, active Wi-Fi sessions, and room availability as soon as I log in** so that **I know the current state of the co-working space without navigating through multiple panels**.

---

## FUNCTIONAL REQUIREMENTS

FR-1. The system shall display the count of today's confirmed bookings. Acceptance criteria: `lblTodayBookings` shows an accurate count matching `Bookings` where `booking_date = CURDATE()` and `status = 'Confirmed'`.

FR-2. The system shall display the count of currently active Wi-Fi sessions. Acceptance criteria: `lblActiveWifi` shows an accurate count of `WifiAccess` rows where `status = 'active'` and `end_time` has not yet passed.

FR-3. The system shall display room availability at a glance. Acceptance criteria: `tblRoomStatus` lists all rooms with their current status (Available/Booked/Inactive), matching the live `Rooms.status` value.

FR-4. The system shall refresh all summary data every time the panel becomes visible. Acceptance criteria: `refreshData()` re-queries all three data points; navigating away and back shows updated counts without restarting the app.

---

## UI REQUIREMENTS

- `lblTitle`, JLabel — "Dashboard" or "Home", bold 18pt.
- `lblTodayBookings`, JLabel — numeric count + short caption ("Today's Bookings").
- `lblActiveWifi`, JLabel — numeric count + short caption ("Active Wi-Fi Sessions").
- `tblRoomStatus`, JTable inside `scrRoomStatus` (JScrollPane) — columns: Room Type, Capacity, Status.
- No action buttons required on this panel — it is read-only/informational; navigation happens via the shared sidebar only, not from within this panel.

**What happens if a required field is left empty?**
Not applicable — this panel has no input fields, only display elements.

**What happens after a successful save?**
Not applicable — this panel performs no saves.

**What error messages does the user see, and when?**
If any of the three summary queries fail, show: "Unable to load dashboard data. Please check your connection." Each summary section (bookings count, Wi-Fi count, room table) should fail independently — one failed query should not blank out the other two if they succeeded.

---

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action | SQL Type | Table |
|---|---|---|
| Count today's confirmed bookings | SELECT (COUNT) | Bookings |
| Count active Wi-Fi sessions | SELECT (COUNT) | WifiAccess |
| List all rooms with current status | SELECT | Rooms |

**Columns read:** `Bookings.booking_date`, `Bookings.status`; `WifiAccess.status`, `WifiAccess.end_time`; `Rooms.room_type`, `Rooms.capacity`, `Rooms.status`
**Columns written:** none (HomePanel is read-only)

---

## VALIDATION RULES

- "Active" Wi-Fi sessions must be filtered by both `status = 'active'` AND `end_time` not yet passed — do not rely on `status` alone, since a session may not have been marked expired yet yet by the time this panel loads (see business rule 7, which flags this exact edge case).
- Today's booking count must use the server/database's current date (`CURDATE()`), not the client machine's local date, to stay consistent across staff using different devices.

---

## NON-FUNCTIONAL REQUIREMENTS

**Performance:** All three summary queries combined should return within 1–2 seconds — this is the first screen staff see after login, so it should feel instant.
**Usability:** Numbers should be large and legible at a glance (dashboard-style), not buried in small text.
**Error Handling:** Each of the three data sections fails independently with its own friendly message; one failure does not block the other two from displaying.
**Consistency:** Follows `lbl`, `tbl`, `scr` naming prefixes per the team's UI Requirements and Regulations document. No hardcoded colors outside the approved brand palette.

---

## DEPENDENCIES

- Does this panel need another panel's data to function? No — it only reads existing `Bookings`, `WifiAccess`, and `Rooms` data; it does not require any other panel to have run first.
- Does this panel need a table or column that doesn't exist yet? No.
- Does this panel depend on the logged-in staff's session data? Only indirectly — it requires a successful login to be shown at all (per `MainJFrame`'s navigation flow), but does not filter its data by the logged-in user's ID or role.

---

## OUT OF SCOPE

- This panel does not create, edit, or cancel bookings — that belongs to `NewBookingPanel` and `BookingListPanel`.
- This panel does not generate or renew Wi-Fi access — that belongs to `WifiAccessPanel`.
- This panel does not include its own navigation buttons ("Go to Bookings," etc.) — all navigation lives in the shared sidebar per the MainJFrame Architecture doc.
- This panel does not include detailed reports (date-range filtering, exportable summaries) — that belongs to `ReportsPanel`.
