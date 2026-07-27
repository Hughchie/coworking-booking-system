PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

- **Panel Name (file name):** ClientPanel
- **Assigned Member:** Juliusly1511
- **Date Started:** 07/27/2026
- **Target Completion Date:** ??
- **Tables This Panel Touches:** Clients (read/write), Bookings (read-only, for history), WifiAccess (read-only, for history)

## PURPOSE

Allows front desk and booking staff to register new clients, update their contact and company information, and look up a client's booking and Wi-Fi access history before creating a new booking on their behalf.

## USER STORY

As a **front desk staff member**, I want to **register a new client or search for an existing one and view their history** so that **I can quickly create bookings and Wi-Fi access for them without re-entering information I already have on file**.

## FUNCTIONAL REQUIREMENTS

FR-1. The system shall allow staff to register a new client with name, contact info, and company name.
Acceptance criteria: Submitting the form with all required fields filled inserts a new row into `Clients` and the new client appears in `tblClients` without restarting the app.

FR-2. The system shall allow staff to update an existing client's details.
Acceptance criteria: Selecting a row, editing fields, and clicking Update writes the changes to `Clients` and the table reflects the change immediately.

FR-3. The system shall allow staff to search/filter clients by name or contact info.
Acceptance criteria: Typing in the search field filters `tblClients` to matching rows only.

FR-4. The system shall display a client's booking and Wi-Fi access history when selected.
Acceptance criteria: Selecting a client row and clicking "View History" shows their past and current bookings and Wi-Fi sessions in a read-only list.

FR-5. The system shall prevent saving a client record with a duplicate contact number or email already on file.
Acceptance criteria: Attempting to save a client whose contact info matches an existing record shows a warning and blocks the save. *(Flag to team: confirm this is actually a required rule — not explicitly stated in the original spec.)*

## UI REQUIREMENTS

| Component | Type | Behavior |
|---|---|---|
| `txtClientName` | JTextField | Required, plain text |
| `txtContactInfo` | JTextField | Required, phone or email |
| `txtCompany` | JTextField | Optional |
| `txtSearchClient` | JTextField | Filters `tblClients` as-you-type |
| `btnSaveClient` | JButton | Inserts a new client; disabled until required fields are filled |
| `btnUpdateClient` | JButton | Enabled only when a row is selected |
| `btnViewHistory` | JButton | Enabled only when a row is selected; opens/shows history panel or dialog |
| `tblClients` (in `scrClients`) | JTable / JScrollPane | Lists all clients; read-only |
| `lblStatus` | JLabel | Shows save/update confirmation or error text |

- **Empty required field:** Save/Update button stays disabled, or clicking it shows an inline error via `lblStatus` — no raw exception ever shown.
- **After successful save:** Form clears, `lblStatus` shows "Client saved successfully," and `tblClients` refreshes via `refreshData()`.
- **Error messages:** Standard `JOptionPane` error dialog on any `SQLException`, per the team's error-handling standard.

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action | SQL Type | Table | Notes |
|---|---|---|---|
| Register new client | INSERT | Clients | `name, contact_info, company, registered_date` |
| Update client info | UPDATE | Clients | by `client_id` |
| List / search clients | SELECT | Clients | filtered by name/contact when searching |
| View client booking history | SELECT | Bookings JOIN Rooms | `WHERE client_id = ?` |
| View client Wi-Fi history | SELECT | WifiAccess | `WHERE client_id = ?` |

*If `Clients` doesn't yet have a `registered_date` column in the live schema, flag this to the team before coding.*

## VALIDATION RULES

- `txtClientName` and `txtContactInfo` cannot be empty on save.
- Contact info must contain either a valid-looking phone number or email format.
- Duplicate contact info blocks save (see FR-5 — confirm with team first).

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Client search/filter should return within 1 second for typical client list sizes.
- **Usability:** All buttons have clear text labels; no icon-only buttons.
- **Error Handling:** All DB calls wrapped in try-catch with a friendly `JOptionPane` dialog; no raw stack traces shown to the user.
- **Consistency:** Follows `txt`, `btn`, `tbl`, `lbl`, `scr` naming prefixes agreed by the team.

## DEPENDENCIES

- Does not depend on other panels to function standalone.
- `NewBookingPanel` and `WifiAccessPanel` depend on `ClientPanel`'s data — they populate their client picker (`cboClient`) from the `Clients` table this panel manages.
- Depends on session data only to log which staff member registered/updated a client, if that's required by rule 10 — confirm with team whether client edits need to be staff-attributed in `ActionLog`.

## OUT OF SCOPE

- This panel does not create or manage bookings — that belongs to `NewBookingPanel` / `BookingListPanel`.
- This panel does not generate Wi-Fi credentials — that belongs to `WifiAccessPanel`.
- This panel does not delete clients (only edits) — cancelled/inactive clients are out of scope unless the team decides a soft-delete/deactivate flag is needed.
