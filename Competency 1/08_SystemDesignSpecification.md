# 08_SystemDesignSpecification.md
## Co-Working Space Booking and Wi-Fi Access Management System
### Task: Prepare a System Design Specification Before Development

This is the final Competency 1 deliverable. It consolidates the outputs of tasks 01–07 into one reference document the team uses as the single source of truth going into Competency 2 (development). Nothing new is invented here — everything below should trace back to an earlier file.

---

## 1. Project Summary

A Java-based desktop application for a co-working facility that lets authorized staff manage room bookings (co-working spaces, meeting rooms, conference rooms) and generate/track temporary (3-hour) Wi-Fi access credentials for clients. Clients do not use the system directly — staff act on their behalf.

## 2. System Users (Actors)

| Actor | Role |
|---|---|
| Administrator | Full access — manages staff accounts, rooms, system configuration |
| Front Desk Staff | Registers clients, creates bookings, generates Wi-Fi access |
| Booking Staff | Manages booking schedule — confirms, cancels, modifies bookings |
| Authorized Co-Working Space Personnel | General authorized role per assigned permissions |
| Client (secondary/indirect actor) | Subject of bookings and Wi-Fi access; does not log in |

*(Full actor detail: `03_ActorsAndClasses.md`)*

## 3. Core Classes

| Class | Purpose |
|---|---|
| `Staff` | Staff account: login credentials, role, active status |
| `Client` | Client record: contact info, company, registration date |
| `Room` | Room/workspace record: type, capacity, amenities, status |
| `Booking` | A reservation: client, room, staff, date/time, participant count, status |
| `WifiAccess` | A temporary Wi-Fi credential: linked client/booking, code, start/end time, status |

*(Full attributes/methods: `03_ActorsAndClasses.md`)*

## 4. Class Relationships

- `Client (1) — (many) Booking`
- `Room (1) — (many) Booking`
- `Staff (1) — (many) Booking`
- `Booking (1) — (0..1) WifiAccess`
- `Room` → subclasses: `CoworkingSpace`, `MeetingRoom`, `ConferenceRoom` (inheritance)

*(Full relationship list: `04_ClassRelationships.md`)*

## 5. Business Rules (Finalized)

The 10 business rules, as finalized in `05_BusinessRulesAndWorkflows.md`:

1. No overlapping bookings for the same room.
2. Every booking requires client, room, date, start/end time, participant count.
3. Room capacity must meet or exceed participant count (hard-blocked, not a warning).
4. Only authenticated staff may create/update/confirm/cancel bookings.
5. Wi-Fi credentials must be tied to a client or confirmed booking.
6. Wi-Fi access is valid for exactly 3 hours from activation.
7. Expired credentials are marked inactive and unusable.
8. Wi-Fi renewal creates a new session record, not an edit to the original.
9. Cancelled bookings are retained (soft-deleted via `status`), never removed.
10. All staff actions are logged with date, time, and responsible staff member.

## 6. Core Workflows

Summarized from `05_BusinessRulesAndWorkflows.md` — full step-by-step detail there:

1. **Create Booking** — select client/room/date/time → conflict check → capacity check → save as `Confirmed`.
2. **Generate Wi-Fi Access** — select confirmed booking/client → generate code → set 3-hour expiry → save as `active`.
3. **Cancel Booking** — select booking → confirm → set status to `Cancelled` (row retained).
4. **Renew Wi-Fi Access** — select active credential → create new session row → mark old one `expired`.
5. **View Reports** — select report type + date range → query → display in table.

## 7. Use Case, Class, Activity, Sequence, and Entity-Relationship Diagrams

These five diagrams model the same system from different angles and must stay internally consistent (same class/actor names throughout).

### 7.1 Use Case Diagram (finalized)

Six system-level use cases, grouped by actor:

| Use Case | Primary Actors | Notes |
|---|---|---|
| Authenticate Staff | Front Desk Staff, Booking Staff, Administrator, Authorized Co-Working Space Personnel | Entry point for all other use cases |
| Manage Client Records | Front Desk Staff, Administrator | Register/update client info |
| Manage Room Records | Administrator only | Add/update/deactivate rooms |
| Manage Bookings | Front Desk Staff, Booking Staff, Administrator, Authorized Co-Working Space Personnel | Includes create, update, confirm, cancel, schedule viewing, conflict checking, and capacity validation |
| Manage Wi-Fi Access | Front Desk Staff, Booking Staff, Administrator, Authorized Co-Working Space Personnel | Includes credential generation, 3-hour expiration, monitoring, and renewal/extension |
| Generate Reports | Administrator, Authorized Co-Working Space Personnel | Booking summary, room utilization, usage reports |

All four staff roles connect to **Authenticate Staff**, **Manage Bookings**, and **Manage Wi-Fi Access**. Only the **Administrator** connects to **Manage Room Records** — matching the intent that room configuration is admin-only, not something Front Desk or Booking Staff can alter. **Client** is not shown as a formal actor on this diagram version — since clients never interact with the use cases directly, they remain documented as a secondary/indirect actor in `03_ActorsAndClasses.md`, referenced here rather than duplicated on the diagram.

### 7.2 Class, Activity, and Sequence Diagrams

- **Class Diagram** — the 5 core classes plus Room's subclasses, attributes/methods, and relationships from Sections 3–4.
- **Activity Diagrams** — one per workflow in Section 6, showing decision points (conflict check, capacity check).
- **Sequence Diagrams** — one per workflow in Section 6, showing the object interactions (Panel → Database → Model) behind each activity diagram.

*(Diagram files should be attached/linked alongside this document once finalized by the team.)*

## 8. Database Structure (Entity-Relationship Diagram)

Tables: `Users` (Staff), `Clients`, `Rooms`, `Bookings`, `wifi access`, `report` — matching the current ERD.

### 8.1 Finalized relationships

- `Users (1) — (many) Bookings` via `staff_id`
- `Clients (1) — (many) Bookings` via `client_id`
- `Rooms (1) — (many) Bookings` via `room_id`
- `Clients (1) — (many) wifi access` via `client_id`
- `Bookings (1) — (many) wifi access` via `booking_id` — **should be tightened to 0..1** per business rule 5; add a `UNIQUE` constraint on `booking_id` in `wifi access` when writing `schema.sql`
- `Users (1) — (many) wifi access` via `issued_by`
- `Users (1) — (many) report` via `generated_by`

### 8.2 Outstanding fixes — not yet corrected in the current ERD image

These were flagged in an earlier review and are **still present** in the latest diagram version. They must be fixed before `schema.sql` is written, not carried into the actual database:

1. **Remove the `Rooms → wifi_access_id` line (purple).** It connects `Rooms` directly into the `wifi access` primary key. No business rule supports a direct Room–WifiAccess relationship — Wi-Fi access is tied to a client or a confirmed booking (rule 5), never to a room directly.
2. **Remove the `report → date_range_start` line (yellow).** Reports are generated by querying `Bookings`/`wifi access`, not by a stored foreign key into a date column. This isn't a real database relationship.
3. **Tighten `Bookings ↔ wifi access` cardinality** as noted in 8.1 — currently drawn as a plain one-to-many both ends; it should read one booking to **at most one** Wi-Fi access record.
4. **Naming consistency** — `Users`, `Clients`, `Rooms`, `Bookings` are capitalized plural; `wifi access` and `report` are lowercase/singular with a space. Rename to `WifiAccess` and `Reports` (or match your codebase's actual table naming) before finalizing `schema.sql`.

### 8.3 What's already correct

- `status` fields on `Bookings` and `wifi access` are stored values, not computed on the fly — required for rules 7 and 9.
- Foreign key directions and one-to-many crow's feet for `Users`, `Clients`, `Rooms` into `Bookings` and `wifi access` are all correctly modeled.
- `is_active` on `Users` supports soft-deactivation of staff accounts.

## 9. Overall Architecture

Following the Laundry Service reference pattern:

```
com.accelerate.coworking/
├── MainJFrame.java       — main window, CardLayout host
├── model/                — Staff, Client, Room, Booking, WifiAccess (plain data classes)
├── database/             — DBConnection only; SQL is written directly inside panel button handlers
├── panels/               — one screen per use case (LoginPanel, HomePanel, ClientPanel, RoomPanel,
│                             NewBookingPanel, BookingListPanel, WifiAccessPanel, ReportsPanel)
└── util/                 — SessionManager (current logged-in staff), PasswordUtil (jBCrypt wrapper)
```

- **Look and Feel:** FlatLaf, initialized once in `MainJFrame`.
- **Build tool:** Maven (`pom.xml` includes MySQL connector, FlatLaf, jBCrypt).
- **Database:** MySQL (local via XAMPP for development).
- **UI standards:** see `UI_Requirements_and_Regulations.md` for full component naming, layout, and brand-color conventions (Accelerate navy/amber palette).

## 10. Traceability Summary

| Deliverable | Source file |
|---|---|
| Requirements | `01_Requirements.md` |
| Process analysis | `02_ProcessAnalysis.md` |
| Actors & classes | `03_ActorsAndClasses.md` |
| Class relationships | `04_ClassRelationships.md` |
| Business rules & workflows | `05_BusinessRulesAndWorkflows.md` |
| UI/UX standards | `UI_Requirements_and_Regulations.md` |
| Database schema | `database/schema.sql` (from finalized ERD/DBML) |

---

## Sign-off Checklist Before Starting Competency 2

- [ ] All five diagrams (use case, class, activity, sequence, ER) use identical class/actor names
- [ ] `schema.sql` matches the finalized ERD exactly (no leftover incorrect relationships)
- [ ] Open questions from `01_Requirements.md` and `05_BusinessRulesAndWorkflows.md` have supervisor answers
- [ ] Project structure (`model/database/panels/util`) matches Section 9 exactly
- [ ] `pom.xml` dependencies confirmed working (MySQL, FlatLaf, jBCrypt resolved locally)
