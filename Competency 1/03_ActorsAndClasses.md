# 03 — System Actors, Objects, Classes, Attributes, and Methods
### Co-Working Space Booking and Wi-Fi Access Management System
**Author:** Person C - Julius

---

## 1. Actors

| Actor | Description |
|---|---|
| **Administrator** | Has full system access — manages staff accounts and roles, configures rooms, views all reports, and can override/cancel any booking or Wi-Fi credential. |
| **Front Desk Staff** | Registers clients, creates and confirms bookings, and generates Wi-Fi access credentials for walk-in or scheduled clients. |
| **Booking Staff** | Creates, updates, confirms, and cancels bookings, and checks room availability/conflicts on behalf of clients. |
| **Authorized Co-Working Space Personnel** | Monitors active bookings and Wi-Fi sessions on-site, renews/extends Wi-Fi access, and marks expired credentials inactive. |
| **Client** *(indirect actor)* | Never logs into the system directly. All actions on a client's behalf (registration, booking, Wi-Fi generation) are performed by staff. Included here because the client's data and history are central to the domain, even though no client-facing login exists (per business rule 5). |

**Note:** All four staff actors inherit a shared set of base capabilities (login/logout, password change) from the **Staff/User** class, then differ by which actions their role permits — this maps to business rule 4 ("Only authorized staff may create, update, confirm, or cancel a booking").

---

## 2. Classes

### 2.1 Staff / User (base class for all staff roles)
**Attributes:**
| Attribute | Data Type |
|---|---|
| staffId | String / int (unique ID) |
| name | String |
| username | String |
| password | String (stored hashed) |
| role | Enum {Administrator, FrontDeskStaff, BookingStaff, AuthorizedPersonnel} |
| isActive | boolean |

**Methods:**
- `login(username, password): boolean`
- `logout(): void`
- `changePassword(oldPw, newPw): boolean`
- `hasPermission(action): boolean` — checks role-based access before allowing booking/account actions (supports rule 4)

---

### 2.2 Client
**Attributes:**
| Attribute | Data Type |
|---|---|
| clientId | String / int |
| name | String |
| contactInfo | String (phone/email) |
| company | String |
| registeredDate | Date |

**Methods:**
- `register(): void` — invoked by staff, not by the client directly
- `updateInfo(): void`
- `viewHistory(): List<Booking>`

---

### 2.3 Room (parent/abstract class)
**Attributes:**
| Attribute | Data Type |
|---|---|
| roomId | String / int |
| type | Enum {CoworkingSpace, MeetingRoom, ConferenceRoom} |
| capacity | int |
| amenities | List\<String\> |
| status | Enum {Available, Booked, Maintenance} |

**Methods:**
- `checkAvailability(date, startTime, endTime): boolean` — supports rule 1 (no overlapping bookings) and rule 3 (capacity check)
- `updateStatus(newStatus): void`
- `getDetails(): String`

#### Subclasses of Room (see Inheritance Notes below)
- **CoworkingSpace** — open seating, may add `numberOfDesks: int`
- **MeetingRoom** — may add `hasProjector: boolean`, `hasWhiteboard: boolean`
- **ConferenceRoom** — may add `hasVideoConferencing: boolean`, `maxCapacityTier: String`

---

### 2.4 Booking
**Attributes:**
| Attribute | Data Type |
|---|---|
| bookingId | String / int |
| client | Client (reference) |
| room | Room (reference) |
| staff | Staff (reference — who created/handled it) |
| bookingDate | Date |
| startTime | Time |
| endTime | Time |
| numberOfParticipants | int |
| status | Enum {Pending, Confirmed, Cancelled, Completed} |

**Methods:**
- `create(): void` — validates rule 2 (must contain client, room, date, start/end time)
- `update(): void`
- `cancel(): void` — sets status to Cancelled but record is retained (rule 9, never deleted)
- `confirm(): void`
- `checkConflict(): boolean` — enforces rule 1 (no overlapping bookings for same room)
- `validateCapacity(): boolean` — enforces rule 3

---

### 2.5 WifiAccess
**Attributes:**
| Attribute | Data Type |
|---|---|
| wifiAccessId | String / int |
| booking | Booking (reference, optional) |
| client | Client (reference) |
| code | String |
| activationTime | DateTime |
| expirationTime | DateTime |
| status | Enum {Active, Expired, Renewed} |

**Methods:**
- `generate(): void` — requires a registered client or confirmed booking (rule 5)
- `expire(): void` — auto-triggered 3 hours after activation (rules 6 & 7)
- `renew(): void` — creates a new session/approved extension rather than editing the old one (rule 8)
- `isValid(): boolean` — checked against current time vs. expirationTime

---

### 2.6 Report
**Attributes:**
| Attribute | Data Type |
|---|---|
| reportId | String / int |
| type | Enum {BookingSummary, RoomUtilization, ClientHistory, WifiUsage} |
| dateRangeStart | Date |
| dateRangeEnd | Date |
| generatedBy | Staff (reference) |

**Methods:**
- `generateBookingSummary(): void`
- `generateRoomUtilization(): void`
- `generateClientHistory(clientId): void`
- `generateWifiUsageReport(): void`

---

### 2.7 ActionLog (added class — see note)
**Attributes:**
| Attribute | Data Type |
|---|---|
| logId | String / int |
| staff | Staff (reference) |
| actionType | String |
| timestamp | DateTime |
| affectedEntity | String (e.g., "Booking #123") |

**Methods:**
- `recordAction(staff, actionType, entity): void`

**Why added:** Business rule 10 requires that "all important staff actions must be logged with date, time, and responsible user." None of the baseline classes explicitly own this responsibility, so a dedicated `ActionLog` class keeps logging consistent across Staff, Booking, and WifiAccess actions instead of duplicating logging logic in each class.

---

## 3. Inheritance Notes

- **Room → CoworkingSpace, MeetingRoom, ConferenceRoom**
  Room is treated as the parent class because all three room types share the same core attributes (id, capacity, amenities, status) and core methods (`checkAvailability()`, `updateStatus()`). Each subclass only adds type-specific attributes (e.g., `hasVideoConferencing` for ConferenceRoom). This avoids duplicating shared booking-conflict and capacity logic in three separate classes, and keeps rule 1 and rule 3 enforcement in one place (the parent).

- **Staff/User → Administrator, FrontDeskStaff, BookingStaff, AuthorizedPersonnel**
  Rather than four unrelated classes, staff roles are modeled as a shared base class (login, logout, password) with role-based permission checks (`hasPermission()`) rather than full subclassing, since the four roles differ mainly in *what they're allowed to do*, not in their attributes. This was flagged as an open point — see below.

**Open question for team check-in:** Should staff roles be modeled as true subclasses (Administrator extends Staff, etc.) or as a single Staff class with a `role` attribute and permission checks? Went with the single-class + role-attribute approach here for simplicity, but this affects how Person D models the Staff–Booking relationship, so worth confirming together.
