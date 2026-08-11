package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides the live MySQL values displayed by HomePanel.
 */
public final class DashboardManager {

    public record UpcomingBooking(
            int bookingId,
            String displayId,
            String clientName,
            String roomName,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants,
            String status
    ) {
    }

    public record DashboardSnapshot(
            int todayBookings,
            int pendingToday,
            int availableRooms,
            int totalRooms,
            int reservedRooms,
            int unavailableRooms,
            int activeWifiSessions,
            int registeredClients,
            int clientsAddedThisMonth,
            List<UpcomingBooking> upcomingBookings
    ) {
    }

    public DashboardSnapshot loadDashboard() throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            normalizeExpiredWifiSessions(connection);

            BookingCounts bookingCounts = loadTodayBookingCounts(connection);
            RoomCounts roomCounts = loadRoomCounts(connection);
            int activeWifiSessions = loadActiveWifiCount(connection);
            ClientCounts clientCounts = loadClientCounts(connection);
            List<UpcomingBooking> upcoming = loadUpcomingBookings(connection);

            return new DashboardSnapshot(
                    bookingCounts.todayBookings(),
                    bookingCounts.pendingToday(),
                    roomCounts.available(),
                    roomCounts.total(),
                    roomCounts.reserved(),
                    roomCounts.unavailable(),
                    activeWifiSessions,
                    clientCounts.total(),
                    clientCounts.addedThisMonth(),
                    List.copyOf(upcoming)
            );
        }
    }

    private void normalizeExpiredWifiSessions(Connection connection)
            throws SQLException {

        String sql = """
                UPDATE wifi_access
                SET status = 'Expired'
                WHERE status = 'Active'
                  AND expiry_time <= CURRENT_TIMESTAMP()
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    private BookingCounts loadTodayBookingCounts(Connection connection)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) AS today_count,
                       COALESCE(SUM(status = 'Pending'), 0) AS pending_count
                FROM bookings
                WHERE booking_date = CURRENT_DATE()
                  AND status <> 'Cancelled'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            resultSet.next();
            return new BookingCounts(
                    resultSet.getInt("today_count"),
                    resultSet.getInt("pending_count")
            );
        }
    }

    private RoomCounts loadRoomCounts(Connection connection)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) AS total_rooms,
                       COALESCE(SUM(
                           r.status = 'Available'
                           AND NOT EXISTS (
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
                       ), 0) AS available_rooms,
                       COALESCE(SUM(
                           r.status = 'Available'
                           AND EXISTS (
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
                       ), 0) AS reserved_rooms,
                       COALESCE(SUM(r.status = 'Maintenance'), 0)
                           AS unavailable_rooms
                FROM rooms r
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            resultSet.next();
            return new RoomCounts(
                    resultSet.getInt("total_rooms"),
                    resultSet.getInt("available_rooms"),
                    resultSet.getInt("reserved_rooms"),
                    resultSet.getInt("unavailable_rooms")
            );
        }
    }

    private int loadActiveWifiCount(Connection connection) throws SQLException {
        String sql = """
                SELECT COUNT(*) AS active_count
                FROM wifi_access
                WHERE status = 'Active'
                  AND start_time <= CURRENT_TIMESTAMP()
                  AND expiry_time > CURRENT_TIMESTAMP()
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            resultSet.next();
            return resultSet.getInt("active_count");
        }
    }

    private ClientCounts loadClientCounts(Connection connection)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) AS total_clients,
                       COALESCE(SUM(
                           registered_at >= DATE_FORMAT(
                               CURRENT_DATE(), '%Y-%m-01'
                           )
                       ), 0) AS added_this_month
                FROM clients
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            resultSet.next();
            return new ClientCounts(
                    resultSet.getInt("total_clients"),
                    resultSet.getInt("added_this_month")
            );
        }
    }

    private List<UpcomingBooking> loadUpcomingBookings(Connection connection)
            throws SQLException {

        String sql = """
                SELECT b.booking_id,
                       b.created_at,
                       CONCAT(c.first_name, ' ', c.last_name) AS client_name,
                       r.room_name,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.participants,
                       b.status
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                INNER JOIN rooms r ON r.room_id = b.room_id
                WHERE b.status IN ('Pending', 'Confirmed')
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
                LIMIT 8
                """;

        List<UpcomingBooking> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int bookingId = resultSet.getInt("booking_id");
                Timestamp createdTimestamp = resultSet.getTimestamp("created_at");
                LocalDate createdDate = createdTimestamp == null
                        ? LocalDate.now()
                        : createdTimestamp.toLocalDateTime().toLocalDate();

                records.add(new UpcomingBooking(
                        bookingId,
                        formatBookingId(bookingId, createdDate),
                        resultSet.getString("client_name"),
                        resultSet.getString("room_name"),
                        resultSet.getDate("booking_date").toLocalDate(),
                        resultSet.getTime("start_time").toLocalTime(),
                        resultSet.getTime("end_time").toLocalTime(),
                        resultSet.getInt("participants"),
                        resultSet.getString("status")
                ));
            }
        }

        return records;
    }

    private String formatBookingId(int bookingId, LocalDate createdDate) {
        return String.format(
                "BK-%d-%03d",
                createdDate.getYear(),
                bookingId
        );
    }

    private record BookingCounts(int todayBookings, int pendingToday) {
    }

    private record RoomCounts(
            int total,
            int available,
            int reserved,
            int unavailable
    ) {
    }

    private record ClientCounts(int total, int addedThisMonth) {
    }
}
