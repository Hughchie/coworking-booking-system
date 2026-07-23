# 01_Requirements.md
## Co-Working Space Booking and Wi-Fi Access Management System
### Task: Gather and Document System Requirements — Person A

---

## Functional Requirements

### Staff Account Management
- Staff can log in and log out of the system.
- Administrator can create, update, and deactivate staff accounts.
- System enforces role-based permissions (Administrator, Front Desk Staff, Booking Staff, Authorized Co-Working Space Personnel).
- Staff can change their own password.

### Client Management
- Staff can register a new client with name, contact information, and company/organization details.
- Staff can update existing client records.
- Staff can view a client's booking and Wi-Fi access history.

### Room Management
- Staff can view all co-working spaces, meeting rooms, and conference rooms.
- System displays each room's capacity, amenities, and current availability status.
- Administrator can add, update, or deactivate a room.

### Booking Management
- Staff can create a new booking with client, room, date, start time, and end time.
- Staff can update, confirm, or cancel a booking.
- System automatically detects and blocks overlapping bookings for the same room.
- System checks that the room's capacity meets the expected number of participants.
- Staff can view bookings in daily, weekly, and monthly calendar views.
- Cancelled bookings remain in the system (not deleted) for audit purposes.

### Wi-Fi Access Management
- System generates a temporary Wi-Fi username/access code linked to a client or confirmed booking.
- System records activation time and automatically calculates a 3-hour expiration time.
- System automatically marks expired credentials as inactive.
- Staff can renew/extend Wi-Fi access; each renewal is recorded as a new session.
- Staff can view a list of active and expired Wi-Fi credentials.

### Reports
- System can generate a booking summary report.
- System can generate a room-utilization report.
- System can generate a client booking history report.
- System can generate active and expired Wi-Fi access lists.
- System can generate daily and monthly usage reports.

---

## Non-Functional Requirements

| Category | Requirement |
|----------|-------------|
| Security | Only authenticated staff can access the system; passwords must be stored securely (hashed, not plain text) |
| Usability | Staff should be able to complete a booking in a minimal number of steps, with a clear and simple interface |
| Reliability | The 3-hour Wi-Fi limit must be calculated and enforced automatically, with no manual tracking |
| Performance | Room availability checks and booking-conflict detection must return results instantly, with no noticeable delay |
| Auditability | Every important staff action (create, update, cancel, confirm) must be logged with date, time, and responsible staff member |
| Data Integrity | Input must be validated (e.g., no blank required fields, end time must be after start time) before a booking or record is saved |

---

## Open Questions

1. What database engine will we use (MySQL, PostgreSQL, SQLite, or other)?
2. Will the application be a desktop app (Java Swing/JavaFX) or a web-based Java app?
3. What is the exact Wi-Fi renewal policy — is there a maximum number of renewals or a cooldown period?
4. If a booking exceeds a room's capacity, should the system fully block it, or just show a warning?
5. Do reports need to be exportable (PDF/Excel), or is on-screen display enough?
6. Is there a required tool for diagrams (e.g., Lucidchart, draw.io, StarUML)?
