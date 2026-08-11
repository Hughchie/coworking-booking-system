package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Database operations used by NewBookingPanel.
 *
 * All booking conflict checks include Pending and Confirmed records. A booking
 * that ends exactly when another starts is allowed.
 */
public final class BookingManager {

    public enum CreateStatus {
        CREATED,
        CLIENT_NOT_ACTIVE,
        ROOM_NOT_FOUND,
        ROOM_MAINTENANCE,
        CAPACITY_EXCEEDED,
        CONFLICT,
        STAFF_NOT_ACTIVE
    }

    public record ClientOption(
            int clientId,
            String displayId,
            String fullName,
            String contactNumber,
            String company
    ) {
        public static ClientOption placeholder() {
            return new ClientOption(0, "", "Select a client", "", "");
        }

        @Override
        public String toString() {
            if (clientId <= 0) {
                return fullName;
            }
            return fullName + " (" + displayId + ")";
        }
    }

    public record RoomOption(
            int roomId,
            String displayId,
            String roomName,
            String roomType,
            int capacity,
            String amenities,
            String baseStatus,
            String effectiveStatus
    ) {
        public static RoomOption placeholder() {
            return new RoomOption(
                    0,
                    "",
                    "Select a room",
                    "",
                    0,
                    "",
                    "",
                    ""
            );
        }

        @Override
        public String toString() {
            if (roomId <= 0) {
                return roomName;
            }
            return roomName + " (" + displayId + ")";
        }
    }

    public record ScheduleEntry(
            int bookingId,
            String displayId,
            String clientName,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants,
            String status
    ) {
    }

    public record AvailabilityResult(
            boolean available,
            String message
    ) {
    }

    public record CreateResult(
            CreateStatus status,
            int bookingId,
            String displayId
    ) {
        public static CreateResult failed(CreateStatus status) {
            return new CreateResult(status, 0, "");
        }
    }

    private static final String ACTIVE_CONFLICT_SQL = """
            SELECT 1
            FROM bookings
            WHERE room_id = ?
              AND booking_date = ?
              AND status IN ('Pending', 'Confirmed')
              AND start_time < ?
              AND end_time > ?
            LIMIT 1
            """;

    public List<ClientOption> findActiveClients() throws SQLException {
        String sql = """
                SELECT client_id,
                       first_name,
                       last_name,
                       contact_number,
                       company,
                       registered_at
                FROM clients
                WHERE status = 'Active'
                ORDER BY last_name ASC, first_name ASC, client_id ASC
                """;

        List<ClientOption> clients = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int clientId = resultSet.getInt("client_id");
                LocalDate registeredDate = resultSet
                        .getTimestamp("registered_at")
                        .toLocalDateTime()
                        .toLocalDate();

                clients.add(new ClientOption(
                        clientId,
                        formatClientId(clientId, registeredDate),
                        resultSet.getString("first_name")
                                + " "
                                + resultSet.getString("last_name"),
                        resultSet.getString("contact_number"),
                        blankIfNull(resultSet.getString("company"))
                ));
            }
        }

        return clients;
    }

    public List<RoomOption> findRooms() throws SQLException {
        String sql = """
                SELECT r.room_id,
                       r.room_name,
                       r.room_type,
                       r.capacity,
                       r.amenities,
                       r.created_at,
                       r.status AS base_status,
                       CASE
                           WHEN r.status = 'Maintenance'
                               THEN 'Maintenance'
                           WHEN EXISTS (
                               SELECT 1
                               FROM bookings b
                               WHERE b.room_id = r.room_id
                                 AND b.status = 'Confirmed'
                                 AND (
                                     b.booking_date > CURRENT_DATE()
                                     OR (
                                         b.booking_date = CURRENT_DATE()
                                         AND b.end_time >= CURRENT_TIME()
                                     )
                                 )
                           )
                               THEN 'Booked'
                           ELSE 'Available'
                       END AS effective_status
                FROM rooms r
                ORDER BY r.room_name ASC, r.room_id ASC
                """;

        List<RoomOption> rooms = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int roomId = resultSet.getInt("room_id");
                LocalDate createdDate = resultSet
                        .getTimestamp("created_at")
                        .toLocalDateTime()
                        .toLocalDate();

                rooms.add(new RoomOption(
                        roomId,
                        formatRoomId(roomId, createdDate),
                        resultSet.getString("room_name"),
                        resultSet.getString("room_type"),
                        resultSet.getInt("capacity"),
                        blankIfNull(resultSet.getString("amenities")),
                        resultSet.getString("base_status"),
                        resultSet.getString("effective_status")
                ));
            }
        }

        return rooms;
    }

    public List<ScheduleEntry> findUpcomingSchedule(int roomId)
            throws SQLException {

        String sql = """
                SELECT b.booking_id,
                       CONCAT(c.first_name, ' ', c.last_name) AS client_name,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.participants,
                       b.status
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                WHERE b.room_id = ?
                  AND b.status IN ('Pending', 'Confirmed')
                  AND (
                      b.booking_date > CURRENT_DATE()
                      OR (
                          b.booking_date = CURRENT_DATE()
                          AND b.end_time >= CURRENT_TIME()
                      )
                  )
                ORDER BY b.booking_date ASC,
                         b.start_time ASC,
                         b.booking_id ASC
                """;

        List<ScheduleEntry> schedule = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int bookingId = resultSet.getInt("booking_id");
                    LocalDate bookingDate = resultSet
                            .getDate("booking_date")
                            .toLocalDate();

                    schedule.add(new ScheduleEntry(
                            bookingId,
                            formatBookingId(bookingId, bookingDate),
                            resultSet.getString("client_name"),
                            bookingDate,
                            resultSet.getTime("start_time").toLocalTime(),
                            resultSet.getTime("end_time").toLocalTime(),
                            resultSet.getInt("participants"),
                            resultSet.getString("status")
                    ));
                }
            }
        }

        return schedule;
    }

    public AvailabilityResult checkAvailability(
            int clientId,
            int roomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants
    ) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            if (!isActiveClient(connection, clientId, false)) {
                return new AvailabilityResult(
                        false,
                        "The selected client is no longer active."
                );
            }

            RoomBookingRules roomRules = findRoomRules(
                    connection,
                    roomId,
                    false
            );

            if (roomRules == null) {
                return new AvailabilityResult(
                        false,
                        "The selected room no longer exists."
                );
            }

            if ("Maintenance".equalsIgnoreCase(roomRules.baseStatus())) {
                return new AvailabilityResult(
                        false,
                        "The selected room is currently under maintenance."
                );
            }

            if (participants > roomRules.capacity()) {
                return new AvailabilityResult(
                        false,
                        "The selected room cannot accommodate the expected "
                        + "number of participants."
                );
            }

            if (hasConflict(
                    connection,
                    roomId,
                    bookingDate,
                    startTime,
                    endTime,
                    false
            )) {
                return new AvailabilityResult(
                        false,
                        "This room is already booked for the selected time. "
                        + "Please choose a different time or room."
                );
            }
        }

        return new AvailabilityResult(
                true,
                "The selected room is available for this schedule."
        );
    }

    /**
     * Rechecks every database rule inside one transaction immediately before
     * inserting the Pending booking.
     */
    public CreateResult createPendingBooking(
            int clientId,
            int roomId,
            int staffId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants
    ) throws SQLException {

        String insertSql = """
                INSERT INTO bookings (
                    client_id,
                    room_id,
                    staff_id,
                    booking_date,
                    start_time,
                    end_time,
                    participants,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, 'Pending')
                """;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                if (!isActiveStaff(connection, staffId, true)) {
                    connection.rollback();
                    return CreateResult.failed(
                            CreateStatus.STAFF_NOT_ACTIVE
                    );
                }

                if (!isActiveClient(connection, clientId, true)) {
                    connection.rollback();
                    return CreateResult.failed(CreateStatus.CLIENT_NOT_ACTIVE);
                }

                RoomBookingRules roomRules = findRoomRules(
                        connection,
                        roomId,
                        true
                );

                if (roomRules == null) {
                    connection.rollback();
                    return CreateResult.failed(CreateStatus.ROOM_NOT_FOUND);
                }

                if ("Maintenance".equalsIgnoreCase(roomRules.baseStatus())) {
                    connection.rollback();
                    return CreateResult.failed(CreateStatus.ROOM_MAINTENANCE);
                }

                if (participants > roomRules.capacity()) {
                    connection.rollback();
                    return CreateResult.failed(CreateStatus.CAPACITY_EXCEEDED);
                }

                if (hasConflict(
                        connection,
                        roomId,
                        bookingDate,
                        startTime,
                        endTime,
                        true
                )) {
                    connection.rollback();
                    return CreateResult.failed(CreateStatus.CONFLICT);
                }

                int bookingId;

                try (PreparedStatement statement = connection.prepareStatement(
                        insertSql,
                        Statement.RETURN_GENERATED_KEYS
                )) {
                    statement.setInt(1, clientId);
                    statement.setInt(2, roomId);
                    statement.setInt(3, staffId);
                    statement.setDate(4, Date.valueOf(bookingDate));
                    statement.setTime(5, Time.valueOf(startTime));
                    statement.setTime(6, Time.valueOf(endTime));
                    statement.setInt(7, participants);
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Booking was saved, but no generated ID "
                                    + "was returned."
                            );
                        }
                        bookingId = keys.getInt(1);
                    }
                }

                connection.commit();

                return new CreateResult(
                        CreateStatus.CREATED,
                        bookingId,
                        formatBookingId(bookingId, bookingDate)
                );
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private boolean isActiveStaff(
            Connection connection,
            int staffId,
            boolean lockRow
    ) throws SQLException {

        if (staffId <= 0) {
            return false;
        }

        String sql = """
                SELECT status
                FROM staff_accounts
                WHERE staff_id = ?
                """ + (lockRow ? " FOR UPDATE" : "");

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, staffId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        && "Active".equalsIgnoreCase(
                                resultSet.getString("status")
                        );
            }
        }
    }

    private boolean isActiveClient(
            Connection connection,
            int clientId,
            boolean lockRow
    ) throws SQLException {

        String sql = """
                SELECT status
                FROM clients
                WHERE client_id = ?
                """ + (lockRow ? " FOR UPDATE" : "");

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        && "Active".equalsIgnoreCase(
                                resultSet.getString("status")
                        );
            }
        }
    }

    private RoomBookingRules findRoomRules(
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

                return new RoomBookingRules(
                        resultSet.getInt("capacity"),
                        resultSet.getString("status")
                );
            }
        }
    }

    private boolean hasConflict(
            Connection connection,
            int roomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            boolean lockRows
    ) throws SQLException {

        String sql = ACTIVE_CONFLICT_SQL
                + (lockRows ? " FOR UPDATE" : "");

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            statement.setDate(2, Date.valueOf(bookingDate));
            statement.setTime(3, Time.valueOf(endTime));
            statement.setTime(4, Time.valueOf(startTime));

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static String formatClientId(
            int clientId,
            LocalDate registeredDate
    ) {
        return String.format(
                "CL-%d-%03d",
                registeredDate.getYear(),
                clientId
        );
    }

    private static String formatRoomId(int roomId, LocalDate createdDate) {
        return String.format(
                "RM-%d-%03d",
                createdDate.getYear(),
                roomId
        );
    }

    private static String formatBookingId(
            int bookingId,
            LocalDate bookingDate
    ) {
        return String.format(
                "BK-%d-%03d",
                bookingDate.getYear(),
                bookingId
        );
    }

    private static String blankIfNull(String value) {
        return value == null ? "" : value;
    }

    private record RoomBookingRules(int capacity, String baseStatus) {
    }
}
