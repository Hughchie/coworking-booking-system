package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class RoomManager {

    public enum UpdateResult {
        UPDATED,
        NOT_FOUND,
        MAINTENANCE_BLOCKED
    }

    public record RoomSummary(
            int roomId,
            String displayId,
            String roomName,
            String roomType,
            int capacity,
            String amenities,
            String baseStatus,
            String effectiveStatus
    ) {
    }

    public record RoomDetails(
            int roomId,
            String displayId,
            String roomName,
            String roomType,
            int capacity,
            String amenities,
            String baseStatus,
            String effectiveStatus
    ) {
    }

    public record UpcomingBooking(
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

    private static final String CURRENT_OR_FUTURE_CONFIRMED_SQL = """
            b.status = 'Confirmed'
            AND (
                b.booking_date > CURRENT_DATE()
                OR (
                    b.booking_date = CURRENT_DATE()
                    AND b.end_time >= CURRENT_TIME()
                )
            )
            """;

    public List<RoomSummary> findRooms(
            String query,
            String type,
            String status
    ) throws SQLException {

        String safeQuery = query == null ? "" : query.trim();
        String safeType = type == null ? "All Types" : type.trim();
        String safeStatus = status == null ? "All Statuses" : status.trim();

        StringBuilder sql = new StringBuilder("""
                SELECT room_id, room_name, room_type, capacity, amenities,
                       created_at, base_status, effective_status
                FROM (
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
                                     AND %s
                               )
                                   THEN 'Booked'
                               ELSE 'Available'
                           END AS effective_status
                    FROM rooms r
                ) room_view
                WHERE 1 = 1
                """.formatted(CURRENT_OR_FUTURE_CONFIRMED_SQL));

        List<Object> parameters = new ArrayList<>();

        if (!safeQuery.isBlank()) {
            sql.append("""
                    AND (
                        CAST(room_id AS CHAR) LIKE ?
                        OR CONCAT(
                            'RM-', YEAR(created_at), '-',
                            LPAD(room_id, 3, '0')
                        ) LIKE ?
                        OR room_name LIKE ?
                        OR room_type LIKE ?
                        OR COALESCE(amenities, '') LIKE ?
                    )
                    """);

            String like = "%" + safeQuery + "%";
            for (int i = 0; i < 5; i++) {
                parameters.add(like);
            }
        }

        if (!safeType.isBlank() && !"All Types".equalsIgnoreCase(safeType)) {
            sql.append("AND room_type = ?\n");
            parameters.add(safeType);
        }

        if (!safeStatus.isBlank()
                && !"All Statuses".equalsIgnoreCase(safeStatus)) {
            sql.append("AND effective_status = ?\n");
            parameters.add(safeStatus);
        }

        sql.append("ORDER BY room_name ASC, room_id ASC");

        List<RoomSummary> rooms = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            bindParameters(statement, parameters);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int roomId = resultSet.getInt("room_id");
                    LocalDate createdDate =
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime()
                                    .toLocalDate();

                    rooms.add(new RoomSummary(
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
        }

        return rooms;
    }

    public Optional<RoomDetails> findById(int roomId) throws SQLException {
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
                                 AND %s
                           )
                               THEN 'Booked'
                           ELSE 'Available'
                       END AS effective_status
                FROM rooms r
                WHERE r.room_id = ?
                """.formatted(CURRENT_OR_FUTURE_CONFIRMED_SQL);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                LocalDate createdDate =
                        resultSet.getTimestamp("created_at")
                                .toLocalDateTime()
                                .toLocalDate();

                return Optional.of(new RoomDetails(
                        resultSet.getInt("room_id"),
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
    }

    public int createRoom(
            String roomName,
            String roomType,
            int capacity,
            String amenities,
            String status
    ) throws SQLException {

        String sql = """
                INSERT INTO rooms (
                    room_name, room_type, capacity, amenities, status
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            statement.setString(1, roomName.trim());
            statement.setString(2, roomType);
            statement.setInt(3, capacity);
            setNullableString(statement, 4, amenities);
            statement.setString(5, status);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException(
                "Room was saved, but no generated ID was returned."
        );
    }

    public UpdateResult updateRoom(
            int roomId,
            String roomName,
            String roomType,
            int capacity,
            String amenities,
            String status
    ) throws SQLException {

        String sql = """
                UPDATE rooms
                SET room_name = ?,
                    room_type = ?,
                    capacity = ?,
                    amenities = ?,
                    status = ?
                WHERE room_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                if (!lockRoomExists(connection, roomId)) {
                    connection.rollback();
                    return UpdateResult.NOT_FOUND;
                }

                if ("Maintenance".equalsIgnoreCase(status)
                        && hasConfirmedUpcomingBooking(connection, roomId)) {
                    connection.rollback();
                    return UpdateResult.MAINTENANCE_BLOCKED;
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(1, roomName.trim());
                    statement.setString(2, roomType);
                    statement.setInt(3, capacity);
                    setNullableString(statement, 4, amenities);
                    statement.setString(5, status);
                    statement.setInt(6, roomId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return UpdateResult.NOT_FOUND;
                    }
                }

                connection.commit();
                return UpdateResult.UPDATED;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public UpdateResult setMaintenance(int roomId) throws SQLException {
        String sql = """
                UPDATE rooms
                SET status = 'Maintenance'
                WHERE room_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                if (!lockRoomExists(connection, roomId)) {
                    connection.rollback();
                    return UpdateResult.NOT_FOUND;
                }

                if (hasConfirmedUpcomingBooking(connection, roomId)) {
                    connection.rollback();
                    return UpdateResult.MAINTENANCE_BLOCKED;
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setInt(1, roomId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return UpdateResult.NOT_FOUND;
                    }
                }

                connection.commit();
                return UpdateResult.UPDATED;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public boolean roomNameExists(String roomName, int ignoredRoomId)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM rooms
                WHERE LOWER(room_name) = LOWER(?)
                  AND room_id <> ?
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roomName.trim());
            statement.setInt(2, ignoredRoomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public List<UpcomingBooking> findUpcomingBookings(int roomId)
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
                  AND b.status <> 'Completed'
                  AND (
                      b.booking_date > CURRENT_DATE()
                      OR (
                          b.booking_date = CURRENT_DATE()
                          AND b.end_time >= CURRENT_TIME()
                      )
                  )
                ORDER BY b.booking_date ASC, b.start_time ASC, b.booking_id ASC
                """;

        List<UpcomingBooking> bookings = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int bookingId = resultSet.getInt("booking_id");
                    LocalDate bookingDate =
                            resultSet.getDate("booking_date").toLocalDate();

                    bookings.add(new UpcomingBooking(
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

        return bookings;
    }

    private boolean lockRoomExists(
            Connection connection,
            int roomId
    ) throws SQLException {

        String sql = """
                SELECT room_id
                FROM rooms
                WHERE room_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private boolean hasConfirmedUpcomingBooking(
            Connection connection,
            int roomId
    ) throws SQLException {

        String sql = """
                SELECT 1
                FROM bookings b
                WHERE b.room_id = ?
                  AND %s
                LIMIT 1
                """.formatted(CURRENT_OR_FUTURE_CONFIRMED_SQL);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static void bindParameters(
            PreparedStatement statement,
            List<Object> parameters
    ) throws SQLException {

        for (int index = 0; index < parameters.size(); index++) {
            statement.setObject(index + 1, parameters.get(index));
        }
    }

    private static void setNullableString(
            PreparedStatement statement,
            int index,
            String value
    ) throws SQLException {

        String trimmed = value == null ? "" : value.trim();

        if (trimmed.isBlank()) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, trimmed);
        }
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
}
