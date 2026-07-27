PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access System

## BASIC INFORMATION

**Panel Name (file name):** LoginPanel.java / LoginPanel.form
**Assigned Member:** _(fill in)_
**Date Started:** _(fill in)_
**Target Completion Date:** _(fill in)_
**Tables This Panel Touches:** Users

---

## PURPOSE

Allows any staff member (Administrator, Front Desk Staff, Booking Staff, or Authorized Co-Working Space Personnel) to authenticate into the system with a username and password, establishing the session that every other panel depends on.

---

## USER STORY

As a **staff member**, I want to **log in with my username and password** so that **I can access the parts of the system my role permits and have my actions tied to my account**.

---

## FUNCTIONAL REQUIREMENTS

1. **FR-1.** The system shall verify the entered username and password against the `Users` table before granting access.
   *Acceptance criteria:* Correct credentials for an active account load `HomePanel`; incorrect credentials show an error and stay on `LoginPanel`.

2. **FR-2.** The system shall reject login for a deactivated account.
   *Acceptance criteria:* An account with `is_active = 0` is denied even with correct credentials, showing a distinct "account disabled" message.

3. **FR-3.** The system shall store the logged-in staff member's ID and role in the shared session (`MainJFrame`) on success.
   *Acceptance criteria:* `MainJFrame.currentUserId` and `currentUserRole` are set correctly after login and are readable by other panels.

4. **FR-4.** The system shall show the sidebar and navigate to `HomePanel` only after a successful login.
   *Acceptance criteria:* Sidebar is hidden before login; visible immediately after; default landing card is `HOME`.

5. **FR-5.** The system shall not store or compare plaintext passwords.
   *Acceptance criteria:* Passwords in the `Users` table are hashed (jBCrypt); login compares the entered password against the stored hash, never a plaintext match.

---

## UI REQUIREMENTS

- `txtUsername`, JTextField — free text entry, required.
- `txtPassword`, JPasswordField — masked entry, required.
- `btnLogin`, JButton — triggers authentication; disabled while a request is in progress to prevent double-submit.
- `lblStatus`, JLabel — shows "Invalid username or password" or "Account disabled" in red; hidden by default.

**What happens if a required field is left empty?**

`btnLogin` shows `lblStatus` with "Please enter both username and password" and does not attempt a database call.

**What happens after a successful save?**

There is no save — after successful authentication, `MainJFrame` swaps the visible card to `HomePanel` and shows the sidebar. `txtUsername`/`txtPassword` are cleared.

**What error messages does the user see, and when?**

- Empty field(s) → "Please enter both username and password."
- Wrong credentials → "Invalid username or password."
- Disabled account → "This account has been disabled. Contact your administrator."
- Database unreachable → "Unable to connect to the database. Please check your connection and try again." (per the standard error dialog pattern in the UI Requirements doc)

---

## DATA REQUIREMENTS (DATABASE INTERACTION)

| Action | SQL Type | Table |
|---|---|---|
| Verify username exists and is active | SELECT | Users |
| Retrieve stored password hash, role, user_id for comparison | SELECT | Users |

**Columns read:** `user_id`, `username`, `password`, `role`, `is_active`

**Columns written:** none (LoginPanel is read-only against `Users`)

---

## VALIDATION RULES

- Username and password fields must both be non-empty before the login attempt is submitted.
- Entered password must match the stored hash via `PasswordUtil.verify()`, never a plaintext string comparison.
- `is_active` must be `1` (true) for login to succeed, regardless of correct credentials.

---

## NON-FUNCTIONAL REQUIREMENTS

- **Performance:** Login check should return within 1 second under normal local DB conditions.
- **Usability:** `btnLogin` is reachable via Enter key from either text field (no mouse-only login).
- **Error Handling:** All `SQLException`s caught and shown as a friendly dialog — never a raw stack trace to the user.
- **Consistency:** Follows `txt`, `btn`, `lbl` naming prefixes per the team's UI Requirements and Regulations document.

---

## DEPENDENCIES

- Does this panel need another panel's data to function? No — it is the entry point; nothing precedes it.
- Does this panel need a table or column that doesn't exist yet? No — relies only on existing `Users` columns.
- Does this panel depend on the logged-in staff's session data? No — it *creates* that session data; it doesn't consume it.

---

## OUT OF SCOPE

- This panel does not handle account creation, editing, or deactivation — that is an Administrator-only function and does not belong here (not yet assigned to a specific panel; flag to team lead if no owner exists).
- This panel does not handle "forgot password" or password reset flows unless explicitly assigned later.
- This panel does not build the sidebar or perform card-switching logic itself — it only triggers `MainJFrame`'s routing method after successful authentication, per the MainJFrame Architecture doc (Team Leader owns navigation).
