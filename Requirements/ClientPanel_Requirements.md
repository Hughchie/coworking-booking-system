# PANEL REQUIREMENTS FORM — Co-Working Space Booking & Wi-Fi Access Management System

**Panel Name (file name):** ClientPanel.md  
**Assigned Member:**s4lvdr 
**Date Started:** July 27, 2026  
**Target Completion Date:** ____________________  
**Tables This Panel Touches:**
- clients
- bookings (read only for booking history)
- users (staff)

---

# PURPOSE

The Client Panel allows authorized staff to register, update, view, search, and manage client information. It maintains accurate client records that can be used when creating room bookings and generating Wi-Fi access credentials.

---

# USER STORY

**As a Front Desk Staff, I want to register and manage client information so that clients can easily book rooms and receive Wi-Fi access during their reservation.**

---

# FUNCTIONAL REQUIREMENTS

### FR-1. Register New Client

The system shall allow authorized staff to register a new client.

**Acceptance Criteria**
- Staff can enter all required client information.
- Client information is saved successfully in the **clients** table.
- A confirmation message is displayed after saving.

---

### FR-2. Prevent Duplicate Client Records

The system shall prevent duplicate client registrations based on email address or contact number.

**Acceptance Criteria**
- If an existing email address or contact number is entered, the system displays:
  > "Client already exists."
- Client information is not saved.

---

### FR-3. Update Client Information

The system shall allow authorized staff to edit existing client information.

**Acceptance Criteria**
- Updated client information is saved successfully.
- Changes are immediately reflected in the client list.

---

### FR-4. Archive Client Record

The system shall allow staff to archive inactive client records without permanently deleting them.

**Acceptance Criteria**
- Client status changes to **Inactive**.
- Inactive clients are hidden from active client lists but remain in the database.

---

### FR-5. Search Client

The system shall allow staff to search registered clients.

**Acceptance Criteria**

Staff can search by:

- Client ID
- Full Name
- Contact Number
- Email Address
- Status

Matching records are displayed immediately.

---

### FR-6. Display Client List

The system shall display all registered clients.

**Acceptance Criteria**

The table displays:

- Client ID
- Full Name
- Contact Number
- Email Address
- Company/Organization (if applicable)
- Registration Date
- Status

---

### FR-7. View Client Booking History

The system shall allow staff to view a selected client's booking history.

**Acceptance Criteria**
- Booking history is displayed in a separate table or dialog.
- Only bookings belonging to the selected client are shown.

---

### FR-8. Record Registered Staff

The system shall automatically record which staff member registered the client.

**Acceptance Criteria**
- The logged-in user's **user_id** is saved in the client record.

---

# UI REQUIREMENTS

| Component Name | Type | Behavior |
|----------------|------|----------|
| txtClientID | JTextField | Auto-generated, read-only |
| txtFirstName | JTextField | Enter client's first name |
| txtLastName | JTextField | Enter client's last name |
| txtContactNumber | JTextField | Enter contact number |
| txtEmail | JTextField | Enter email address |
| txtCompany | JTextField | Optional company or organization |
| txtAddress | JTextArea | Enter client's address |
| cboStatus | JComboBox | Active / Inactive |
| tblClients | JTable | Displays registered clients |
| tblBookingHistory | JTable | Displays selected client's booking history |
| txtSearch | JTextField | Search client records |
| btnSave | JButton | Saves client information |
| btnUpdate | JButton | Updates client information |
| btnArchive | JButton | Archives selected client |
| btnClear | JButton | Clears form |
| btnSearch | JButton | Searches client records |
| btnRefresh | JButton | Reloads client records |

---

### Required Field Behavior

If any required field is empty:

- First Name
- Last Name
- Contact Number
- Email Address

The system displays:

> "Please complete all required fields."

Client information will not be saved.

---

### After Successful Save

- Display:

> "Client registered successfully."

- Clear all input fields.
- Refresh client table.
- Generate the next Client ID.

---

### Error Messages

| Situation | Message |
|-----------|---------|
| Empty required fields | Please complete all required fields. |
| Invalid email format | Please enter a valid email address. |
| Invalid contact number | Please enter a valid contact number. |
| Duplicate client | Client already exists. |
| Database connection failed | Unable to connect to the database. Please try again later. |
| Failed to save client | Unable to save client information. |

---

# DATA REQUIREMENTS (DATABASE INTERACTION)

| Database Action | SQL Statement | Table |
|-----------------|---------------|-------|
| Load clients | SELECT | clients |
| Search clients | SELECT | clients |
| Save client | INSERT | clients |
| Update client | UPDATE | clients |
| Archive client | UPDATE | clients |
| Load booking history | SELECT | bookings |
| Get logged-in user | SELECT | users |

---

## Columns Read

### clients

- client_id
- first_name
- last_name
- contact_number
- email
- company
- address
- status
- registered_by
- registered_at

### bookings

- booking_id
- client_id
- booking_date
- room_id
- status

### users

- user_id
- full_name

---

## Columns Written

### clients

- client_id
- first_name
- last_name
- contact_number
- email
- company
- address
- status
- registered_by
- registered_at

---

# VALIDATION RULES

Before saving, the following conditions must be true:

- First name must not be empty.
- Last name must not be empty.
- Contact number must not be empty.
- Contact number must be valid.
- Email address must not be empty.
- Email address must be in a valid format.
- Email address must be unique.
- Contact number must be unique.
- Logged-in user must exist.

---

# NON-FUNCTIONAL REQUIREMENTS

## Performance

- Client records shall load within **2 seconds** under normal conditions.
- Client search shall return results within **1 second**.

---

## Usability

- All buttons shall have descriptive labels.
- Required fields shall be clearly marked.
- Search shall support partial name matching.
- Client table shall support scrolling and sorting.

---

## Error Handling

- Database errors shall display user-friendly messages.
- Duplicate client records shall be prevented.
- Invalid input shall never crash the application.

---

## Consistency

- Component names shall follow Java Swing naming conventions:
  - txt
  - lbl
  - cbo
  - btn
  - tbl

- The same date format shall be used throughout the system.
- Client names shall follow a consistent display format.

---

# DEPENDENCIES

This panel depends on:

- **Booking Panel** (client booking history)
- **User Login Module** (logged-in staff information)
- **Clients Table**
- **Bookings Table**
- **Users Table**

The panel requires the logged-in user's **user_id** to record who registered or updated the client information.

---

# OUT OF SCOPE

The Client Panel **does not**:

- Create or manage room bookings (handled by the Booking Panel).
- Generate Wi-Fi credentials (handled by the Wi-Fi Access Panel).
- Create or edit room information (handled by the Room Panel).
- Manage staff accounts or user roles (handled by the User Management Panel).
- Process payments or issue receipts.
- Send email or SMS notifications.
- Configure Wi-Fi access or network devices.