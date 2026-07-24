# Co-Working Space Booking & Wi-Fi Access Management System
## MainJFrame Project Architecture Guidelines

## 1. Overview

This project follows the **Single MainJFrame Architecture** used successfully in our previous Laundry Service project. The application consists of one main window (`MainJFrame`) that dynamically swaps `JPanel`s into a central content area via `CardLayout`, instead of opening multiple floating `JFrame` windows.

Every module — Home, Client, Room, Booking, Wi-Fi Access, Reports — is implemented as a standalone `JPanel` and displayed inside the `MainJFrame`. This keeps the app clean, maintainable, and easy for a team to integrate without merge conflicts.

---

## 2. Stack

- **IDE:** NetBeans, GUI built with JFrame/JPanel forms (`.form` + `.java` pairs)
- **Build tool:** Maven (`pom.xml`)
- **Database:** MySQL via XAMPP, administered through phpMyAdmin
- **Driver:** `mysql-connector-j` via Maven dependency (`groupId com.mysql`), not a manually linked `.jar`
- **Version control:** GitHub Desktop (GUI-based pull/push, no CLI required)
- **DB connection:** `jdbc:mysql://localhost:3306/coworking_db` — local XAMPP instance, no shared/remote DB, to avoid a single point of failure across the team

---

## 3. Architecture Diagram

```
+--------------------------------------------------+
|                    MainJFrame                     |
+--------------------------------------------------+
|  Sidebar    |         Content Panel                |
|  Navigation |         (CardLayout)                 |
|-------------|---------------------------------------|
|  Home       |  HomePanel                           |
|  Clients    |  ClientPanel                          |
|  Rooms      |  RoomPanel                            |
|  Booking    |  NewBookingPanel / BookingListPanel   |
|  Wi-Fi      |  WifiAccessPanel                      |
|  Reports    |  ReportsPanel                         |
+--------------------------------------------------+
```

Only the **Content Panel** changes. `MainJFrame` and the sidebar remain mounted for the app's entire lifetime. The sidebar is hidden (`setVisible(false)`) until login succeeds, then shown with `HOME` as the default landing card.

---

## 4. Navigation Flow

```
Login (successful)
      │
      ▼
HomePanel  ──sidebar──▶  ClientPanel
      │
      ├──sidebar──▶  RoomPanel
      ├──sidebar──▶  NewBookingPanel / BookingListPanel
      ├──sidebar──▶  WifiAccessPanel
      └──sidebar──▶  ReportsPanel
```

No additional windows should ever appear. Navigation buttons live **only** in the shared sidebar — individual panels must not contain their own "go to X" buttons, only task-specific ones (Save, Cancel, Confirm, Generate, etc.).

---

## 5. Shared Session State & Cross-Panel Handoff

- `MainJFrame` holds session state shared across all panels, e.g. `currentUserId` (int, default `-1`) and `currentUserRole` (String — `ADMIN`, `FRONT_DESK`, `BOOKING_STAFF`), set by `LoginPanel` on success and cleared on logout.
- Cross-panel handoffs (e.g. `BookingListPanel` → `WifiAccessPanel` needing a specific `booking_id`, or "Generate Wi-Fi for this booking") are done through dedicated routing methods on `MainJFrame` (e.g. `goToWifiAccess(int bookingId)`), which act as the central data broker — panels never reference each other directly.
- Every panel that reads from the database implements a public `void refreshData()` method. `MainJFrame` calls it whenever that panel's card is shown, so newly added rooms, clients, or bookings appear without restarting the app.
- Logout clears session state, hides the sidebar, and returns to the `LOGIN` card.

---

## 6. Team Responsibilities

### Team Leader
Owns the shared backbone — teammates should not edit these files:
- `MainJFrame.java` / `.form`
- Sidebar navigation
- Login flow & session state
- Panel switching (CardLayout wiring)
- `DBConnection.java`
- Overall UI consistency (shared colors, fonts, spacing)
- Final integration of all panels

### Team Members
Each member owns exactly one `JPanel` module. Typical scope per panel:
- UI design (form layout)
- CRUD operations for that module
- Input validation specific to that module
- Database queries scoped to that module's tables
- The panel's `refreshData()` method

**Do NOT** modify navigation, `MainJFrame`, shared utilities, or another member's panel.

---

## 7. Suggested Panel Ownership

Mapped from the project's Core System Modules:

| Panel | Responsibility |
|---|---|
| `LoginPanel` | Staff authentication, role-based session setup |
| `HomePanel` | Dashboard summary (today's bookings, active Wi-Fi sessions, room status at a glance) |
| `ClientPanel` | Client registration, contact/company info, booking & Wi-Fi history lookup |
| `RoomPanel` | Room/workspace records, capacity, amenities, availability status |
| `NewBookingPanel` | Booking creation — client + room + date/time selection, capacity check, overlap/conflict detection |
| `BookingListPanel` | View/search bookings, confirm, modify, cancel; daily/weekly/monthly calendar view |
| `WifiAccessPanel` | Generate temporary Wi-Fi credentials tied to a confirmed booking, enforce 3-hour validity, track active/expired sessions, handle renewals |
| `ReportsPanel` | Booking summary, room-utilization, active/expired Wi-Fi lists, daily/monthly usage reports |
| `MainJFrame` | Integration, CardLayout, sidebar, session state, routing (Team Leader only) |

---

## 8. Development Rules

### DO
- Create only a `JPanel` — never a `JFrame`
- Follow the shared package structure (see §10)
- Use the shared `DBConnection` for all queries
- Implement `refreshData()` for any panel backed by the database
- Keep code modular — one panel, one responsibility
- Follow the shared UI guidelines (fonts, colors, spacing)

```java
public class ClientPanel extends JPanel {
    public void refreshData() {
        // reload table/list contents from DB
    }
}
```

### DON'T
Never open a new window.

```java
// ❌ Wrong
JFrame frame = new JFrame();
frame.setVisible(true);

// ❌ Wrong
new WifiAccessFrame().setVisible(true);
```

Do not modify:
- `MainJFrame.java` / `.form`
- Sidebar navigation
- Shared utilities / `DBConnection`
- Another team member's panel

---

## 9. Panel Integration

Once a panel is complete, the Team Leader integrates it into `MainJFrame` like so:

```java
contentPanel.removeAll();
contentPanel.add(new WifiAccessPanel(this)); // `this` = MainJFrame, for routing/session access
contentPanel.revalidate();
contentPanel.repaint();
```

You do not need to implement this yourself — just make sure your panel's constructor and `refreshData()` are ready to be called externally.

---

## 10. Project File Structure

```
com.mycompany.coworkingspace/
├── MainJFrame.java / MainJFrame.form
├── database/
│   └── DBConnection.java
├── model/
│   ├── Client.java
│   ├── Room.java
│   ├── Booking.java
│   ├── WifiAccess.java
│   └── User.java
└── panels/
    ├── LoginPanel.java / .form
    ├── HomePanel.java / .form
    ├── ClientPanel.java / .form
    ├── RoomPanel.java / .form
    ├── NewBookingPanel.java / .form
    ├── BookingListPanel.java / .form
    ├── WifiAccessPanel.java / .form
    └── ReportsPanel.java / .form
```

Model classes are UI-independent POJOs: private fields, public getters/setters, a no-arg constructor plus a full constructor for loading from a `ResultSet`. Panels interact with model objects, never raw SQL result sets.

---

## 11. Business Rules to Enforce in Code

Carried over from the project specification — these should be validated at the panel/service layer, not left to the database alone:

1. A room cannot be double-booked for overlapping time periods (check on save, in `NewBookingPanel`).
2. Every booking requires client name, room, date, start time, and end time.
3. Room capacity must be ≥ expected number of participants.
4. Only authenticated staff can create/update/confirm/cancel bookings (enforced via session role check).
5. Wi-Fi credentials can only be generated for a registered client with a confirmed booking.
6. Wi-Fi access is valid for exactly 3 hours from activation — compute and store `expires_at` on generation.
7. Expired credentials must be flagged inactive (checked on read, or via a scheduled/status query — no hard delete).
8. Renewals/extensions are recorded as a new session or explicit extension, not an overwrite of the original.
9. Cancelled bookings remain in the database for audit purposes (soft-cancel via status flag, not `DELETE`).
10. Key staff actions (booking created/modified/cancelled, Wi-Fi generated/renewed) should be timestamped with the responsible `user_id`.

---

## 12. Why This Architecture?

- Faster navigation, no window-management overhead
- Consistent user experience across modules
- Easier maintenance and debugging
- Cleaner project structure and separation of concerns
- Simpler team integration — fewer merge conflicts since each member owns one file
- Professional, standard desktop application design pattern

---

## 13. Final Reminder

Each developer focuses only on their assigned panel. The Team Leader handles navigation, panel switching, login flow, session state, integration, and shared components. Following this architecture avoids merge conflicts, keeps the UI consistent, and ensures all modules work together seamlessly — exactly as it did for the Laundry Service project.
