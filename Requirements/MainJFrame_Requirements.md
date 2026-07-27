PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

> **Note:** Unlike the other panels, `MainJFrame` is owned exclusively by the Team Leader per the MainJFrame Architecture doc (§6). This form documents its requirements for team visibility, not as an assignment for a team member to build independently.

## BASIC INFORMATION

**Panel Name (file name):** MainJFrame.java / MainJFrame.form
**Assigned Member:** Team Leader (not assignable to other members)
**Date Started:** _(fill in)_
**Target Completion Date:** _(fill in)_
**Tables This Panel Touches:** none directly — it does not query the database itself; it hosts panels that do

---

## PURPOSE

The single main application window that hosts every screen via `CardLayout`, manages the sidebar navigation, holds shared session state, and integrates all team members' panels into one cohesive app — instead of each module opening its own floating window.

---

## USER STORY

As a **staff member**, I want to **navigate between Home, Clients, Rooms, Bookings, Wi-Fi Access, and Reports from one consistent window** so that **the app feels unified and I don't lose context switching between screens**.

---

## FUNCTIONAL REQUIREMENTS

1. **FR-1.** The system shall initialize FlatLaf as the application's Look and Feel exactly once, before any window is shown.
   *Acceptance criteria:* No panel sets its own L&F; the entire app renders with a consistent FlatLaf appearance from launch.

2. **FR-2.** The system shall hide the sidebar until login succeeds.
   *Acceptance criteria:* On app start, only `LoginPanel` is visible; sidebar is not rendered or is `setVisible(false)`.

3. **FR-3.** The system shall show the sidebar and load `HomePanel` as the default card immediately after successful login.
   *Acceptance criteria:* `LoginPanel` calls a routing method on `MainJFrame` (e.g. `onLoginSuccess(userId, role)`); sidebar appears and `HOME` card is shown with no additional clicks needed.

4. **FR-4.** The system shall swap the visible panel via `CardLayout` when a sidebar item is clicked, without opening a new window.
   *Acceptance criteria:* Clicking any sidebar item swaps `contentPanel`'s contents in place; no `JFrame` is ever instantiated after app launch besides `MainJFrame` itself.

5. **FR-5.** The system shall call `refreshData()` on a panel every time its card becomes visible.
   *Acceptance criteria:* Navigating to `BookingListPanel` after a new booking was added elsewhere shows the new row without restarting the app.

6. **FR-6.** The system shall hold shared session state (`currentUserId`, `currentUserRole`) accessible to all panels.
   *Acceptance criteria:* Any panel can call `mainFrame.getCurrentUserId()` / `getCurrentUserRole()` and receive the correct logged-in staff's data.

7. **FR-7.** The system shall provide cross-panel routing methods for hand-offs that need context (e.g. `goToWifiAccess(int bookingId)`).
   *Acceptance criteria:* Clicking "Generate Wi-Fi" from a specific row in `BookingListPanel` opens `WifiAccessPanel` pre-filled with that booking's data, without the two panels referencing each other directly.

8. **FR-8.** The system shall clear session state, hide the sidebar, and return to `LOGIN` on logout.
   *Acceptance criteria:* After logout, `currentUserId`/`currentUserRole` reset to their defaults (`-1` / null), sidebar is hidden, and `LoginPanel` is shown.

---

## UI REQUIREMENTS

- `sidebarPanel`, JPanel — fixed-width navigation (Home, Clients, Rooms, Booking, Wi-Fi, Reports, Logout), hidden until login.
- `contentPanel`, JPanel with `CardLayout` — hosts all module panels; only one visible at a time.
- Sidebar buttons: `btnNavHome`, `btnNavClients`, `btnNavRooms`, `btnNavBooking`, `btnNavWifi`, `btnNavReports`, `btnLogout` — each swaps `contentPanel` to the corresponding card.

**What happens if a required field is left empty?**

Not applicable — `MainJFrame` itself has no data-entry fields; this applies within the hosted panels individually.

**What happens after a successful save?**

Not applicable to `MainJFrame` directly — saves happen within each hosted panel; `MainJFrame` only ensures the correct panel is visible and refreshed afterward.

**What error messages does the user see, and when?**

`MainJFrame` does not show its own database-related errors (it doesn't query the DB); it should, however, catch and display a generic fallback dialog if a panel fails to load/instantiate during card-switching, so the app doesn't silently freeze or crash.

---

## DATA REQUIREMENTS (DATABASE INTERACTION)

`MainJFrame` performs no direct database queries. It is the routing/session layer above the panels, which do their own queries via `DBConnection`.

---

## VALIDATION RULES

- Sidebar navigation must be disabled/hidden entirely until `currentUserId` is set (i.e., until login succeeds) — no card besides `LOGIN` should be reachable pre-authentication.
- Role-based restrictions (e.g., only Administrator sees "Manage Rooms") should be enforced by hiding/disabling the relevant sidebar button based on `currentUserRole`, not left to the individual panel to self-check after the fact.

---

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Card switching should feel instant (no visible delay) since it's an in-memory panel swap, not a new window/process.
- **Usability:** Sidebar must remain visually consistent (same width, spacing, brand colors) across the app's entire lifetime — it does not resize or reposition when panels change.
- **Error Handling:** Any exception during panel instantiation/integration should show a generic "Something went wrong loading this screen" dialog rather than crashing the whole app.
- **Consistency:** Owns the shared brand styling (Accelerate navy/amber palette) applied to the sidebar and header — individual panels must not override this.

---

## DEPENDENCIES

- Does this panel need another panel's data to function? It depends on every panel being built with the required constructor signature (`YourPanel(MainJFrame mainFrame)`) and a working `refreshData()` method, per the UI Requirements doc (§2) — panels that don't follow this cannot be integrated.
- Does this panel need a table or column that doesn't exist yet? No.
- Does this panel depend on the logged-in staff's session data? It *owns* that session data — all other panels depend on `MainJFrame`, not the other way around.

---

## OUT OF SCOPE

- `MainJFrame` does not implement any module's business logic (booking conflict checks, Wi-Fi generation, report queries) — that belongs entirely to each panel.
- `MainJFrame` does not perform direct database queries — only the panels do, via the shared `DBConnection`.
- Team members other than the Team Leader do not modify this file, the sidebar, `DBConnection.java`, or another member's panel, per the MainJFrame Architecture doc (§6, §8).
