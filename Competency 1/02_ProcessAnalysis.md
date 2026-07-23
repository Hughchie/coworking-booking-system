# 02 Process Analysis

## Manual Process

### A. Room Booking Process

| Manual Step | System Step |
|---|---|
| 1. Staff receives a booking request from a walk-in client, phone call, message, or email. | Staff opens the booking module and starts a new booking record. |
| 2. Staff asks for the client’s name, contact details, organization, preferred Room, booking date, start time, end time, and expected number of participants. | Staff selects an existing registered client or creates a new client record, then enters the required booking details. |
| 3. Staff checks a paper logbook, calendar, whiteboard, spreadsheet, or asks other staff whether the Room is available. | The system checks Room availability using the selected date, start time, and end time. |
| 4. Staff manually compares the requested schedule with existing reservations. | The system detects overlapping booking periods and prevents double-booking. |
| 5. Staff checks the Room capacity from memory, a printed list, or by asking another staff member. | The system compares the expected number of participants with the selected Room’s recorded capacity. |
| 6. If the Room is unavailable or too small, staff suggests another Room or schedule. | The system displays available Rooms that meet the requested schedule and capacity. |
| 7. Staff writes the booking details in a logbook, paper form, spreadsheet, or calendar. | The system saves the booking in the database with the client, Room, date, start time, end time, participant count, status, and responsible staff user. |
| 8. Staff verbally confirms the reservation or sends a message to the client. | Authorized staff changes the booking status to Confirmed and the system records who performed the action and when. |
| 9. If the client requests changes, staff erases or edits the handwritten or spreadsheet entry. | Authorized staff updates the booking while the system rechecks schedule overlap and Room capacity. |
| 10. If the client cancels, staff may cross out or remove the entry. | Authorized staff marks the booking as Cancelled. The record remains stored for audit and reporting purposes. |
| 11. Staff checks the logbook or calendar throughout the day to know which Rooms are occupied or upcoming. | Staff views the daily, weekly, or monthly booking schedule and current Room availability. |
| 12. Staff manually counts bookings when preparing summaries or Room-usage reports. | The system generates booking summaries, Room-utilization reports, and client booking histories from stored records. |

### B. Wi-Fi Access Process

| Manual Step | System Step |
|---|---|
| 1. A client asks staff for Wi-Fi access. | Staff opens the Wi-Fi access module and selects the registered client or confirmed booking. |
| 2. Staff checks whether the client has a valid booking or is allowed to use the facility. | The system verifies that the credential is associated with a registered client or confirmed booking. |
| 3. Staff gives the client a shared Wi-Fi password verbally, through paper, or by message. | The system generates a temporary Wi-Fi username, password, or access code for the client. |
| 4. Staff writes the issue time on paper, in a logbook, or tries to remember it. | The system records the activation time automatically. |
| 5. Staff manually calculates when the three-hour access period should end. | The system automatically sets the expiration time to three hours after activation. |
| 6. Staff checks the clock or logbook to determine whether access should already be expired. | The system displays active and expired Wi-Fi sessions based on the current time and recorded expiration time. |
| 7. Staff may need to change the shared password, disable a device manually, or simply trust the client to stop using it. | The system marks expired credentials as Inactive and records that they must no longer be usable. |
| 8. If the client requests more time, staff may extend access informally without a complete record. | Authorized staff records the renewal as a new Wi-Fi session or approved extension. |
| 9. Staff may not have a complete history of who received the password and when. | The system stores the client, related booking, credential, activation time, expiration time, status, issuing staff member, and renewal history. |
| 10. Staff manually prepares a list of active or expired access records when needed. | The system generates active Wi-Fi access lists, expired access lists, and daily or monthly usage reports. |

## System Process

### A. Room Booking Process

1. Authorized staff logs into the system.
2. Staff searches for an existing client or registers a new client.
3. Staff enters the booking date, start time, end time, expected participants, and preferred Room.
4. The system validates that all required booking details are complete.
5. The system checks whether the selected Room can accommodate the expected number of participants.
6. The system checks for overlapping bookings for the same Room and schedule.
7. If the Room is unavailable or unsuitable, staff selects another Room or schedule.
8. If all validations pass, the system saves the booking.
9. Authorized staff may confirm, update, or cancel the booking.
10. Cancelled bookings remain in the database for audit purposes.
11. The system logs important actions with the date, time, and responsible user.
12. Staff can view daily, weekly, and monthly schedules and generate booking or Room-usage reports.

### B. Wi-Fi Access Process

1. Authorized staff opens the Wi-Fi access module.
2. Staff selects a registered client or confirmed booking.
3. The system verifies that the client or booking is eligible for Wi-Fi access.
4. The system generates a temporary Wi-Fi credential.
5. The system records the activation time.
6. The system automatically sets the expiration time to three hours after activation.
7. The system displays the credential as Active while it is within the valid period.
8. After the expiration time, the credential is marked Inactive or Expired.
9. Any renewal is recorded as a new session or approved extension.
10. The system logs the responsible staff member and the date and time of the action.
11. Staff can view active, expired, and previously issued Wi-Fi credentials and generate usage reports.

## Open Questions

1. Will the system only generate and track temporary Wi-Fi credentials, or must it connect directly to a router or network controller to disable expired access automatically?
2. What exact format should the Wi-Fi credential use: username and password, access code, voucher code, or QR code?
3. When does the three-hour period begin: when the credential is generated, when staff activates it, or when the client first connects?
4. Can Front Desk Staff, Booking Staff, and Authorized Co-Working Space Personnel all create, update, confirm, and cancel bookings, or will their permissions differ?
5. Who is allowed to approve a Wi-Fi extension or renewal?
6. Should staff be allowed to issue Wi-Fi access to a registered walk-in client without a confirmed Room booking?
7. What booking statuses are required? Suggested statuses are Pending, Confirmed, Completed, and Cancelled.
8. What Room statuses are required? Suggested statuses are Available, Occupied, Under Maintenance, and Inactive.
9. Should the system send notifications to clients, or will confirmation remain a staff responsibility outside the system?
10. Should reports be view-only, printable, exportable, or all three?
11. Should the system automatically mark bookings as Completed after the end time?
12. What information must be included in the audit log besides the responsible user, date, time, and action?
