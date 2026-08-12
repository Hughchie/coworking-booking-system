package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL operations used by BookingListPanel.
 *
 * Booking modification reuses the same room-capacity and overlap rules used
 * during new-booking creation. Pending and Confirmed records block schedules;
 * the booking currently being edited is excluded from its own conflict check.
 */
public final class BookingListManager {

    public enum ActionStatus {
        SUCCESS,
        NOT_FOUND,
        INVALID_INPUT,
        INVALID_STATUS,
        CLIENT_INACTIVE,
        ROOM_MAINTENANCE,
        CAPACITY_EXCEEDED,
        CONFLICT,
        DATE_IN_PAST,
        NOT_YET_PAST
    }

    public record BookingRecord(
            int bookingId,
            String displayId,
            int clientId,
            String clientName,
            String contactNumber,
            int roomId,
            String roomName,
            String roomType,
            int roomCapacity,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants,
            String status,
            String createdBy,
            LocalDateTime createdAt
    ) {
        public boolean isPast() {
            LocalDate today = LocalDate.now();
            if (bookingDate.isBefore(today)) {
                return true;
            }
            return bookingDate.equals(today)
                    && !endTime.isAfter(LocalTime.now());
        }
    }

    public record RoomOption(
            int roomId,
            String roomName,
            String roomType,
            int capacity,
            String status
    ) {
        @Override
        public String toString() {
            return roomName + " (" + roomType + ", capacity " + capacity + ")";
        }
    }

    public record ActionResult(ActionStatus status, String message) {
        public boolean success() {
            return status == ActionStatus.SUCCESS;
        }
    }

    public List<BookingRecord> findBookings(
            String searchText,
            String statusFilter,
            LocalDate fromDate,
            LocalDate toDate
    ) throws SQLException {

        StringBuilder sql = new StringBuilder("""
                SELECT b.booking_id,
                       b.client_id,
                       CONCAT(c.first_name, ' ', c.last_name) AS client_name,
                       c.contact_number,
                       b.room_id,
                       r.room_name,
                       r.room_type,
                       r.capacity AS room_capacity,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.participants,
                       b.status,
                       COALESCE(sa.full_name, 'Legacy / Unknown') AS created_by,
                       b.created_at
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                INNER JOIN rooms r ON r.room_id = b.room_id
                LEFT JOIN staff_accounts sa ON sa.staff_id = b.staff_id
                WHERE 1 = 1
                """);

        List<Object> parameters = new ArrayList<>();
        String query = searchText == null ? "" : searchText.trim();

        if (!query.isBlank()) {
            sql.append("""
                    AND (
                        CONCAT('BK-', YEAR(b.created_at), '-',
                               LPAD(b.booking_id, 3, '0')) LIKE ?
                        OR CONCAT(c.first_name, ' ', c.last_name) LIKE ?
                        OR r.room_name LIKE ?
                        OR r.room_type LIKE ?
                        OR COALESCE(sa.full_name, '') LIKE ?
                    )
                    """);
            String pattern = "%" + query + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }

        if (statusFilter != null
                && !statusFilter.isBlank()
                && !"All Statuses".equals(statusFilter)) {
            sql.append("AND b.status = ?\n");
            parameters.add(statusFilter);
        }

        if (fromDate != null) {
            sql.append("AND b.booking_date >= ?\n");
            parameters.add(Date.valueOf(fromDate));
        }
        if (toDate != null) {
            sql.append("AND b.booking_date <= ?\n");
            parameters.add(Date.valueOf(toDate));
        }

        sql.append("""
                ORDER BY b.booking_date ASC,
                         b.start_time ASC,
                         b.booking_id ASC
                """);

        List<BookingRecord> records = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql.toString()
             )) {

            bind(statement, parameters);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(mapBookingRecord(resultSet));
                }
            }
        }

        return records;
    }

    /** Retained for compatibility with an older panel implementation. */
    public List<BookingRecord> findBookings(
            String searchText,
            String statusFilter,
            String dateFilter
    ) throws SQLException {

        LocalDate from = null;
        LocalDate to = null;
        LocalDate today = LocalDate.now();

        if ("Today".equals(dateFilter)) {
            from = today;
            to = today;
        } else if ("Upcoming".equals(dateFilter)) {
            from = today;
        } else if ("Past".equals(dateFilter)) {
            to = today.minusDays(1);
        }

        return findBookings(searchText, statusFilter, from, to);
    }

    public List<RoomOption> findRooms() throws SQLException {
        String sql = """
                SELECT room_id, room_name, room_type, capacity, status
                FROM rooms
                ORDER BY room_name ASC, room_id ASC
                """;

        List<RoomOption> rooms = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                rooms.add(new RoomOption(
                        resultSet.getInt("room_id"),
                        resultSet.getString("room_name"),
                        resultSet.getString("room_type"),
                        resultSet.getInt("capacity"),
                        resultSet.getString("status")
                ));
            }
        }
        return rooms;
    }

    public ActionResult updateBooking(
            int bookingId,
            int roomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants
    ) throws SQLException {

        if (roomId <= 0
                || bookingDate == null
                || startTime == null
                || endTime == null
                || participants <= 0) {
            return result(
                    ActionStatus.INVALID_INPUT,
                    "Complete all booking fields using valid values."
            );
        }
        if (!endTime.isAfter(startTime)) {
            return result(
                    ActionStatus.INVALID_INPUT,
                    "End time must be later than start time."
            );
        }
        if (bookingDate.isBefore(LocalDate.now())) {
            return result(
                    ActionStatus.DATE_IN_PAST,
                    "Booking date cannot be in the past."
            );
        }
        if (bookingDate.equals(LocalDate.now())
                && !endTime.isAfter(LocalTime.now())) {
            return result(
                    ActionStatus.DATE_IN_PAST,
                    "The selected schedule has already ended."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                LockedBooking current = findBookingForUpdate(
                        connection,
                        bookingId
                );

                if (current == null) {
                    connection.rollback();
                    return result(
                            ActionStatus.NOT_FOUND,
                            "Booking record was not found."
                    );
                }

                if (!"Pending".equalsIgnoreCase(current.status())
                        && !"Confirmed".equalsIgnoreCase(current.status())) {
                    connection.rollback();
                    return result(
                            ActionStatus.INVALID_STATUS,
                            "Only Pending or Confirmed bookings can be modified."
                    );
                }

                if (!"Active".equalsIgnoreCase(current.clientStatus())) {
                    connection.rollback();
                    return result(
                            ActionStatus.CLIENT_INACTIVE,
                            "The selected client is no longer Active."
                    );
                }

                RoomRules room = findRoomRules(connection, roomId, true);
                if (room == null) {
                    connection.rollback();
                    return result(
                            ActionStatus.NOT_FOUND,
                            "The selected room was not found."
                    );
                }
                if ("Maintenance".equalsIgnoreCase(room.status())) {
                    connection.rollback();
                    return result(
                            ActionStatus.ROOM_MAINTENANCE,
                            "The selected room is currently under Maintenance."
                    );
                }
                if (participants > room.capacity()) {
                    connection.rollback();
                    return result(
                            ActionStatus.CAPACITY_EXCEEDED,
                            "The selected room cannot accommodate the expected number of participants."
                    );
                }

                if (hasConflict(
                        connection,
                        bookingId,
                        roomId,
                        bookingDate,
                        startTime,
                        endTime
                )) {
                    connection.rollback();
                    return result(
                            ActionStatus.CONFLICT,
                            "This room is already booked for the selected time. Please choose a different time or room."
                    );
                }

                String updateSql = """
                        UPDATE bookings
                        SET room_id = ?,
                            booking_date = ?,
                            start_time = ?,
                            end_time = ?,
                            participants = ?,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE booking_id = ?
                          AND status IN ('Pending', 'Confirmed')
                        """;

                try (PreparedStatement statement = connection.prepareStatement(
                        updateSql
                )) {
                    statement.setInt(1, roomId);
                    statement.setDate(2, Date.valueOf(bookingDate));
                    statement.setTime(3, Time.valueOf(startTime));
                    statement.setTime(4, Time.valueOf(endTime));
                    statement.setInt(5, participants);
                    statement.setInt(6, bookingId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return result(
                                ActionStatus.INVALID_STATUS,
                                "The booking changed before the update could be saved."
                        );
                    }
                }

                connection.commit();
                return result(
                        ActionStatus.SUCCESS,
                        "Booking updated successfully."
                );
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public ActionResult confirmBooking(int bookingId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                LockedBooking booking = findBookingForUpdate(
                        connection,
                        bookingId
                );

                if (booking == null) {
                    connection.rollback();
                    return result(ActionStatus.NOT_FOUND,
                            "Booking record was not found.");
                }

                if (!"Pending".equalsIgnoreCase(booking.status())) {
                    connection.rollback();
                    return result(ActionStatus.INVALID_STATUS,
                            "Only Pending bookings can be confirmed.");
                }

                if (!"Active".equalsIgnoreCase(booking.clientStatus())) {
                    connection.rollback();
                    return result(ActionStatus.CLIENT_INACTIVE,
                            "The selected client is no longer Active.");
                }

                if ("Maintenance".equalsIgnoreCase(booking.roomStatus())) {
                    connection.rollback();
                    return result(ActionStatus.ROOM_MAINTENANCE,
                            "The room is currently under Maintenance.");
                }

                if (booking.participants() > booking.roomCapacity()) {
                    connection.rollback();
                    return result(ActionStatus.CAPACITY_EXCEEDED,
                            "Participants exceed the room's current capacity.");
                }

                if (hasConflict(
                        connection,
                        booking.bookingId(),
                        booking.roomId(),
                        booking.bookingDate(),
                        booking.startTime(),
                        booking.endTime()
                )) {
                    connection.rollback();
                    return result(ActionStatus.CONFLICT,
                            "Another Pending or Confirmed booking overlaps this schedule.");
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE bookings "
                        + "SET status = 'Confirmed', updated_at = CURRENT_TIMESTAMP "
                        + "WHERE booking_id = ? AND status = 'Pending'"
                )) {
                    statement.setInt(1, bookingId);
                    int changed = statement.executeUpdate();
                    if (changed != 1) {
                        connection.rollback();
                        return result(ActionStatus.INVALID_STATUS,
                                "The booking status changed before confirmation.");
                    }
                }

                connection.commit();
                return result(ActionStatus.SUCCESS,
                        "Booking confirmed successfully.");
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public ActionResult cancelBooking(int bookingId) throws SQLException {
        String sql = """
                UPDATE bookings
                SET status = 'Cancelled',
                    updated_at = CURRENT_TIMESTAMP
                WHERE booking_id = ?
                  AND status IN ('Pending', 'Confirmed')
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);
            if (statement.executeUpdate() == 1) {
                return result(ActionStatus.SUCCESS,
                        "Booking cancelled successfully.");
            }
        }

        return inspectActionFailure(
                bookingId,
                "Only Pending or Confirmed bookings can be cancelled."
        );
    }

    public ActionResult completeBooking(int bookingId) throws SQLException {
        String sql = """
                UPDATE bookings
                SET status = 'Completed',
                    updated_at = CURRENT_TIMESTAMP
                WHERE booking_id = ?
                  AND status = 'Confirmed'
                  AND (
                      booking_date < CURRENT_DATE()
                      OR (
                          booking_date = CURRENT_DATE()
                          AND end_time <= CURRENT_TIME()
                      )
                  )
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);
            if (statement.executeUpdate() == 1) {
                return result(ActionStatus.SUCCESS,
                        "Booking marked Completed successfully.");
            }
        }

        BookingRecord record = findById(bookingId);
        if (record == null) {
            return result(ActionStatus.NOT_FOUND,
                    "Booking record was not found.");
        }
        if (!"Confirmed".equalsIgnoreCase(record.status())) {
            return result(ActionStatus.INVALID_STATUS,
                    "Only Confirmed bookings can be marked Completed.");
        }
        return result(ActionStatus.NOT_YET_PAST,
                "This booking has not ended yet.");
    }

    private ActionResult inspectActionFailure(
            int bookingId,
            String invalidStatusMessage
    ) throws SQLException {
        BookingRecord record = findById(bookingId);
        if (record == null) {
            return result(ActionStatus.NOT_FOUND,
                    "Booking record was not found.");
        }
        return result(ActionStatus.INVALID_STATUS, invalidStatusMessage);
    }

    private BookingRecord findById(int bookingId) throws SQLException {
        String sql = """
                SELECT b.booking_id,
                       b.client_id,
                       CONCAT(c.first_name, ' ', c.last_name) AS client_name,
                       c.contact_number,
                       b.room_id,
                       r.room_name,
                       r.room_type,
                       r.capacity AS room_capacity,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.participants,
                       b.status,
                       COALESCE(sa.full_name, 'Legacy / Unknown') AS created_by,
                       b.created_at
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                INNER JOIN rooms r ON r.room_id = b.room_id
                LEFT JOIN staff_accounts sa ON sa.staff_id = b.staff_id
                WHERE b.booking_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapBookingRecord(resultSet) : null;
            }
        }
    }

    private BookingRecord mapBookingRecord(ResultSet resultSet)
            throws SQLException {

        int bookingId = resultSet.getInt("booking_id");
        LocalDateTime createdAt = resultSet
                .getTimestamp("created_at")
                .toLocalDateTime();

        return new BookingRecord(
                bookingId,
                formatBookingId(bookingId, createdAt.toLocalDate()),
                resultSet.getInt("client_id"),
                resultSet.getString("client_name"),
                resultSet.getString("contact_number"),
                resultSet.getInt("room_id"),
                resultSet.getString("room_name"),
                resultSet.getString("room_type"),
                resultSet.getInt("room_capacity"),
                resultSet.getDate("booking_date").toLocalDate(),
                resultSet.getTime("start_time").toLocalTime(),
                resultSet.getTime("end_time").toLocalTime(),
                resultSet.getInt("participants"),
                resultSet.getString("status"),
                resultSet.getString("created_by"),
                createdAt
        );
    }

    private LockedBooking findBookingForUpdate(
            Connection connection,
            int bookingId
    ) throws SQLException {
        String sql = """
                SELECT b.booking_id,
                       b.client_id,
                       b.room_id,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.participants,
                       b.status,
                       c.status AS client_status,
                       r.status AS room_status,
                       r.capacity AS room_capacity
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                INNER JOIN rooms r ON r.room_id = b.room_id
                WHERE b.booking_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                return new LockedBooking(
                        resultSet.getInt("booking_id"),
                        resultSet.getInt("client_id"),
                        resultSet.getInt("room_id"),
                        resultSet.getDate("booking_date").toLocalDate(),
                        resultSet.getTime("start_time").toLocalTime(),
                        resultSet.getTime("end_time").toLocalTime(),
                        resultSet.getInt("participants"),
                        resultSet.getString("status"),
                        resultSet.getString("client_status"),
                        resultSet.getString("room_status"),
                        resultSet.getInt("room_capacity")
                );
            }
        }
    }

    private RoomRules findRoomRules(
            Connection connection,
            int roomId,
            boolean lockRow
    ) throws SQLException {
        String sql = """
                SELECT capacity, status
                FROM rooms
                WHERE room_id = ?
                """ + (lockRow ? " FOR UPDATE" : "");

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new RoomRules(
                        resultSet.getInt("capacity"),
                        resultSet.getString("status")
                );
            }
        }
    }

    private boolean hasConflict(
            Connection connection,
            int excludedBookingId,
            int roomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime
    ) throws SQLException {
        String sql = """
                SELECT 1
                FROM bookings
                WHERE room_id = ?
                  AND booking_id <> ?
                  AND booking_date = ?
                  AND status IN ('Pending', 'Confirmed')
                  AND start_time < ?
                  AND end_time > ?
                LIMIT 1
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            statement.setInt(2, excludedBookingId);
            statement.setDate(3, Date.valueOf(bookingDate));
            statement.setTime(4, Time.valueOf(endTime));
            statement.setTime(5, Time.valueOf(startTime));

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static void bind(
            PreparedStatement statement,
            List<Object> parameters
    ) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            statement.setObject(i + 1, parameters.get(i));
        }
    }

    private static ActionResult result(
            ActionStatus status,
            String message
    ) {
        return new ActionResult(status, message);
    }

    private static String formatBookingId(
            int bookingId,
            LocalDate createdDate
    ) {
        return String.format(
                "BK-%d-%03d",
                createdDate.getYear(),
                bookingId
        );
    }

    private record LockedBooking(
            int bookingId,
            int clientId,
            int roomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants,
            String status,
            String clientStatus,
            String roomStatus,
            int roomCapacity
    ) {
    }

    private record RoomRules(int capacity, String status) {
    }
}
