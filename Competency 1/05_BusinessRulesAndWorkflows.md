# 05_BusinessRulesAndWorkflows.md
## Co-Working Space Booking and Wi-Fi Access Management System
### Task: Define Business Rules and System Workflows

---

## Finalized Business Rules

These build directly on the 10 baseline rules from the project brief, now made specific enough to code against.

1. **No overlapping bookings** — A room cannot be assigned to two clients during overlapping booking periods. Overlap is checked as: `new.start_time < existing.end_time AND new.end_time > existing.start_time`, for the same room and same date, excluding bookings with status `Cancelled`.

2. **Required booking fields** — Every booking must contain: client, room, booking date, start time, end time, and number of participants. A booking cannot be saved with any of these fields blank.

3. **Capacity enforcement** — The selected room's capacity must be greater than or equal to the entered number of participants. If not, the system blocks the save and shows an error (not just a warning) — this is a hard rule, not optional.

4. **Authorized staff only** — Only logged-in staff with an active account may create, update, confirm, or cancel a booking. Enforced by requiring `SessionManager.getCurrentStaff()` to be non-null before any booking action executes.

5. **Wi-Fi tied to client/booking** — A Wi-Fi access credential must be linked to either a registered client or a confirmed booking — never generated standalone.

6. **3-hour validity** — Every Wi-Fi credential's `end_time` is calculated as `start_time + 3 hours` at the moment of generation. This is calculated by the system, never manually entered by staff.

7. **Expired credentials become unusable** — Once `end_time` has passed, the credential's `status` must show as `expired`. This is checked whenever the Wi-Fi list is displayed — the system compares the current time to `end_time` and updates the display accordingly.

8. **Renewal = new session** — Renewing or extending Wi-Fi access creates a **new** `WifiAccess` row referencing the same booking/client — it does not edit the original row's `end_time`. This preserves a full audit history of every access period issued.

9. **Cancelled bookings are retained** — Cancelling a booking sets its `status` to `Cancelled`; the row is never deleted from the database. Reports and history views must still be able to show cancelled bookings when relevant.

10. **Action logging** — Every booking or Wi-Fi action (create, update, cancel, confirm, generate, renew) must record which staff member performed it and when. This is captured via the `staff_id` / `issued_by` foreign keys already in the schema — no separate confirmation step needed as long as those fields are always populated.

---

## Core System Workflows

These describe the step-by-step flow for each major action. Each workflow below will become the basis for tomorrow's Activity Diagram and Sequence Diagram for that same use case — keep the step names consistent so the diagrams trace back to this document.

### Workflow 1: Create Booking

1. Staff logs in (session must be active).
2. Staff opens "New Booking" screen.
3. Staff selects a client (existing or newly registered).
4. Staff selects a room, date, start time, and end time.
5. Staff enters number of participants.
6. System checks for room-time conflicts (Rule 1).
   - If conflict found → show error, stop.
7. System checks room capacity against participant count (Rule 3).
   - If capacity exceeded → show error, stop.
8. System saves the booking with status `Confirmed` and records the logged-in staff as the creator.
9. System shows success confirmation.

### Workflow 2: Generate Wi-Fi Access

1. Staff opens a confirmed booking or a registered client record.
2. Staff selects "Generate Wi-Fi Access."
3. System generates a unique access code.
4. System records `start_time` = now, `end_time` = now + 3 hours.
5. System saves the credential with status `active`, linked to the client/booking and the issuing staff member.
6. System displays the access code and expiration time to staff.

### Workflow 3: Cancel Booking

1. Staff opens the booking list.
2. Staff selects a booking and chooses "Cancel."
3. System asks for confirmation (to prevent accidental cancellation).
4. System updates the booking's status to `Cancelled` — the row is not deleted (Rule 9).
5. System shows confirmation that the booking was cancelled.

### Workflow 4: Renew Wi-Fi Access

1. Staff opens the active Wi-Fi access list.
2. Staff selects a credential and chooses "Renew."
3. System creates a **new** `WifiAccess` row referencing the same booking/client, with a new `start_time` = now and `end_time` = now + 3 hours (Rule 8).
4. System marks the previous credential's status as `expired` (if it hasn't already naturally expired).
5. System displays the new access code and expiration time.

### Workflow 5: View Reports

1. Staff opens the Reports screen.
2. Staff selects a report type (booking summary, room utilization, client history, Wi-Fi lists, usage report) and a date range.
3. System queries the relevant tables based on the selected type and range.
4. System displays the results in a table.

---

## Open Questions Carried Forward

- Rule 3 says capacity violations are hard-blocked (not just a warning) — confirm this matches supervisor's expectation, since this was previously listed as an open question in `01_Requirements.md`.
- Confirm whether Workflow 3 (Cancel Booking) needs a required cancellation reason field, or if a simple confirm dialog is sufficient.
- Confirm whether renewed Wi-Fi access (Workflow 4) has a maximum number of allowed renewals per booking.
