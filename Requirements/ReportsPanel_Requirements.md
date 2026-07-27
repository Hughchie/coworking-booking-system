PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

- **Panel Name (file name):** ReportsPanel
- **Assigned Member:** Juliusly1511
- **Date Started:** 07/27/2026
- **Target Completion Date:** ??
- **Tables This Panel Touches:** Bookings (read-only), Rooms (read-only), Clients (read-only), WifiAccess (read-only)

## PURPOSE

Allows staff — primarily administrators — to generate booking summaries, room-utilization reports, active/expired Wi-Fi access lists, and daily/monthly usage reports for a selected date range.

## USER STORY

As an **administrator**, I want to **generate summary reports on bookings, room usage, and Wi-Fi access** so that **I can monitor how the facility is being used and report on it without manually querying the database**.

## FUNCTIONAL REQUIREMENTS

FR-1. The system shall generate a booking summary for a selected date range.
Acceptance criteria: Selecting a start/end date, choosing "Booking Summary," and clicking Generate populates `tblReportResults` with all bookings in that range (client, room, date, time, status).

FR-2. The system shall generate a room-utilization report showing how often each room was booked in a date range.
Acceptance criteria: Selecting "Room Utilization" and generating shows each room with a count/percentage of time booked within the range.

FR-3. The system shall display a list of currently active Wi-Fi access sessions.
Acceptance criteria: Selecting "Active Wi-Fi" and generating shows all `WifiAccess` rows where `status = 'Active'`, filtered by non-expired `expiration_time`.

FR-4. The system shall display a list of expired Wi-Fi access sessions.
Acceptance criteria: Selecting "Expired Wi-Fi" and generating shows all `WifiAccess` rows where `status = 'Expired'` (or where `expiration_time` has passed).

FR-5. The system shall generate a daily or monthly usage report combining booking and Wi-Fi activity.
Acceptance criteria: Selecting "Daily/Monthly Usage" and a date range shows counts of bookings and Wi-Fi sessions grouped by day or month.

## UI REQUIREMENTS

| Component | Type | Behavior |
|---|---|---|
| `cboReportType` | JComboBox | Options: Booking Summary, Room Utilization, Active Wi-Fi, Expired Wi-Fi, Daily/Monthly Usage |
| `spnStartDate` | JSpinner (date) | Required for date-ranged reports |
| `spnEndDate` | JSpinner (date) | Required for date-ranged reports; must be ≥ start date |
| `btnGenerate` | JButton | Disabled until report type (and dates, if applicable) are selected |
| `tblReportResults` (in `scrReportResults`) | JTable / JScrollPane | Shows generated report rows; read-only |
| `lblStatus` | JLabel | Shows "Report generated" or an error/empty-result message |

- **Empty required field (e.g. no date range for a date-based report):** `btnGenerate` stays disabled, or clicking it shows an inline error.
- **After successful generation:** `tblReportResults` populates; `lblStatus` confirms; no navigation away from the panel.
- **No results found:** `tblReportResults` clears and `lblStatus` shows "No data found for the selected range" rather than an empty table with no explanation.
- **Error messages:** Standard `JOptionPane` error dialog on any `SQLException`.

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action | SQL Type | Table(s) | Notes |
|---|---|---|---|
| Booking summary | SELECT | Bookings JOIN Clients JOIN Rooms | filtered by `booking_date BETWEEN ? AND ?` |
| Room utilization | SELECT | Bookings JOIN Rooms | grouped by `room_id`, counted/summed by duration within range |
| Active Wi-Fi list | SELECT | WifiAccess JOIN Clients | `WHERE status = 'Active'` |
| Expired Wi-Fi list | SELECT | WifiAccess JOIN Clients | `WHERE status = 'Expired'` |
| Daily/monthly usage | SELECT | Bookings, WifiAccess | grouped by date/month |

**Open item — flag to team before coding:** the earlier class design (Person C's doc) modeled `Report` as its own persisted table with a `generated_by` staff reference, but neither the MainJFrame architecture doc nor the UI requirements doc lists a `Report.java` model class in the `model/` folder. As currently scoped, this panel is written as **read-only SELECT queries only — nothing is inserted into a `Report` table, and report generation is not staff-attributed in an audit log.** If the team wants generated reports tracked (who ran what, when), that requires adding a `Report` table and model class before this panel is built — confirm with the team lead first, since it changes FR list and the data requirements above.

## VALIDATION RULES

- `cboReportType` must be selected before Generate is enabled.
- For date-ranged reports, end date must not be earlier than start date.
- Date range should not be left both-blank for reports that require one (Booking Summary, Room Utilization, Daily/Monthly Usage); Active/Expired Wi-Fi lists don't require a date range.

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Reports should return within ~2 seconds for a typical date range (e.g. one month); very large ranges may need to be paginated or capped.
- **Usability:** Report type and date pickers are clearly labeled; results table has readable column headers per report type.
- **Error Handling:** All DB calls wrapped in try-catch with a friendly dialog; distinguishes "no results" from an actual error.
- **Consistency:** Follows `cbo`, `spn`, `btn`, `tbl`, `lbl`, `scr` naming prefixes.

## DEPENDENCIES

- Depends on `Bookings`, `Rooms`, `Clients`, and `WifiAccess` all having real data — cannot be meaningfully tested until those panels/tables are populated. Recommend building/testing this panel last among your three.
- Depends on session data (`role`) if certain reports are meant to be admin-only — confirm with team whether Front Desk/Booking Staff should see all report types or a restricted subset.
- Depends on the open Report-table decision above.

## OUT OF SCOPE

- This panel does not create, edit, or cancel bookings, rooms, clients, or Wi-Fi sessions — it is read-only.
- This panel does not export reports to PDF/Excel or print them, unless the team explicitly adds that as a requirement.
- This panel does not persist a history of which reports were generated by whom, unless the team decides to add the `Report` table (see open item above).
