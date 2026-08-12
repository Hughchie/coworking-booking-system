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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generates read-only operational reports from the live MySQL database.
 */
public final class ReportsManager {

    public enum ReportType {
        BOOKING_SUMMARY("Booking Summary"),
        ROOM_UTILIZATION("Room Utilization"),
        CLIENT_ACTIVITY("Client Activity"),
        WIFI_ACCESS_SUMMARY("Wi-Fi Access Summary");

        private final String displayName;

        ReportType(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public record SummaryData(
            int total,
            int second,
            int third,
            int fourth
    ) {
    }

    public record ReportData(
            List<String> columns,
            List<Object[]> rows,
            SummaryData summary,
            int statusColumn
    ) {
    }

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a", Locale.ENGLISH);

    public ReportData generateReport(
            ReportType reportType,
            LocalDate startDate,
            LocalDate endDate
    ) throws SQLException {

        if (reportType == null) {
            throw new IllegalArgumentException("Report type is required.");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("A date range is required.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be later than end date."
            );
        }

        return switch (reportType) {
            case BOOKING_SUMMARY -> bookingSummary(startDate, endDate);
            case ROOM_UTILIZATION -> roomUtilization(startDate, endDate);
            case CLIENT_ACTIVITY -> clientActivity(startDate, endDate);
            case WIFI_ACCESS_SUMMARY -> wifiAccessSummary(startDate, endDate);
        };
    }

    private ReportData bookingSummary(
            LocalDate startDate,
            LocalDate endDate
    ) throws SQLException {

        String sql = """
                SELECT b.booking_id,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.participants,
                       b.status,
                       b.created_at,
                       CONCAT(c.first_name, ' ', c.last_name) AS client_name,
                       r.room_name
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                INNER JOIN rooms r ON r.room_id = b.room_id
                WHERE b.booking_date BETWEEN ? AND ?
                ORDER BY b.booking_date ASC,
                         b.start_time ASC,
                         b.booking_id ASC
                """;

        List<Object[]> rows = new ArrayList<>();
        int pending = 0;
        int confirmed = 0;
        int cancelled = 0;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, java.sql.Date.valueOf(startDate));
            statement.setDate(2, java.sql.Date.valueOf(endDate));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int bookingId = resultSet.getInt("booking_id");
                    LocalDateTime createdAt = toLocalDateTime(
                            resultSet.getTimestamp("created_at")
                    );
                    String status = resultSet.getString("status");

                    switch (status) {
                        case "Pending" -> pending++;
                        case "Confirmed" -> confirmed++;
                        case "Cancelled" -> cancelled++;
                        default -> {
                            // Completed is still included in Total Records.
                        }
                    }

                    rows.add(new Object[]{
                        formatId(
                                "BK",
                                bookingId,
                                createdAt == null
                                        ? resultSet.getDate("booking_date")
                                                .toLocalDate()
                                        : createdAt.toLocalDate()
                        ),
                        resultSet.getString("client_name"),
                        resultSet.getString("room_name"),
                        DATE_FORMAT.format(
                                resultSet.getDate("booking_date").toLocalDate()
                        ),
                        TIME_FORMAT.format(
                                resultSet.getTime("start_time").toLocalTime()
                        ),
                        TIME_FORMAT.format(
                                resultSet.getTime("end_time").toLocalTime()
                        ),
                        resultSet.getInt("participants"),
                        status
                    });
                }
            }
        }

        return new ReportData(
                List.of(
                        "Booking ID",
                        "Client",
                        "Room",
                        "Booking Date",
                        "Start Time",
                        "End Time",
                        "Participants",
                        "Status"
                ),
                rows,
                new SummaryData(rows.size(), pending, confirmed, cancelled),
                7
        );
    }

    private ReportData roomUtilization(
            LocalDate startDate,
            LocalDate endDate
    ) throws SQLException {

        String sql = """
                SELECT r.room_id,
                       r.room_name,
                       r.room_type,
                       r.capacity,
                       r.created_at,
                       COUNT(b.booking_id) AS total_bookings,
                       COALESCE(SUM(
                           CASE WHEN b.status = 'Confirmed' THEN 1 ELSE 0 END
                       ), 0) AS confirmed_bookings,
                       COALESCE(SUM(
                           CASE WHEN b.status = 'Completed' THEN 1 ELSE 0 END
                       ), 0) AS completed_bookings,
                       COALESCE(SUM(
                           CASE
                               WHEN b.status IN ('Confirmed', 'Completed')
                               THEN TIME_TO_SEC(
                                   TIMEDIFF(b.end_time, b.start_time)
                               ) / 60
                               ELSE 0
                           END
                       ), 0) AS used_minutes
                FROM rooms r
                LEFT JOIN bookings b
                       ON b.room_id = r.room_id
                      AND b.booking_date BETWEEN ? AND ?
                GROUP BY r.room_id,
                         r.room_name,
                         r.room_type,
                         r.capacity,
                         r.created_at
                ORDER BY total_bookings DESC,
                         r.room_name ASC,
                         r.room_id ASC
                """;

        List<Object[]> rows = new ArrayList<>();
        int totalBookings = 0;
        int confirmedBookings = 0;
        int completedBookings = 0;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, java.sql.Date.valueOf(startDate));
            statement.setDate(2, java.sql.Date.valueOf(endDate));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int roomId = resultSet.getInt("room_id");
                    LocalDateTime createdAt = toLocalDateTime(
                            resultSet.getTimestamp("created_at")
                    );
                    int total = resultSet.getInt("total_bookings");
                    int confirmed = resultSet.getInt("confirmed_bookings");
                    int completed = resultSet.getInt("completed_bookings");
                    double hours = resultSet.getDouble("used_minutes") / 60.0;

                    totalBookings += total;
                    confirmedBookings += confirmed;
                    completedBookings += completed;

                    rows.add(new Object[]{
                        formatId(
                                "RM",
                                roomId,
                                createdAt == null
                                        ? LocalDate.now()
                                        : createdAt.toLocalDate()
                        ),
                        resultSet.getString("room_name"),
                        resultSet.getString("room_type"),
                        resultSet.getInt("capacity"),
                        total,
                        confirmed,
                        completed,
                        String.format(Locale.ENGLISH, "%.2f", hours)
                    });
                }
            }
        }

        return new ReportData(
                List.of(
                        "Room ID",
                        "Room Name",
                        "Room Type",
                        "Capacity",
                        "Total Bookings",
                        "Confirmed Bookings",
                        "Completed Bookings",
                        "Total Hours Used"
                ),
                rows,
                new SummaryData(
                        rows.size(),
                        totalBookings,
                        confirmedBookings,
                        completedBookings
                ),
                -1
        );
    }

    private ReportData clientActivity(
            LocalDate startDate,
            LocalDate endDate
    ) throws SQLException {

        String sql = """
                SELECT c.client_id,
                       c.first_name,
                       c.last_name,
                       c.contact_number,
                       c.status,
                       c.registered_at,
                       COALESCE(b.total_bookings, 0) AS total_bookings,
                       COALESCE(b.confirmed_bookings, 0) AS confirmed_bookings,
                       COALESCE(b.cancelled_bookings, 0) AS cancelled_bookings,
                       COALESCE(w.wifi_sessions, 0) AS wifi_sessions
                FROM clients c
                LEFT JOIN (
                    SELECT client_id,
                           COUNT(*) AS total_bookings,
                           SUM(CASE WHEN status = 'Confirmed' THEN 1 ELSE 0 END)
                               AS confirmed_bookings,
                           SUM(CASE WHEN status = 'Cancelled' THEN 1 ELSE 0 END)
                               AS cancelled_bookings
                    FROM bookings
                    WHERE booking_date BETWEEN ? AND ?
                    GROUP BY client_id
                ) b ON b.client_id = c.client_id
                LEFT JOIN (
                    SELECT client_id,
                           COUNT(*) AS wifi_sessions
                    FROM wifi_access
                    WHERE DATE(start_time) BETWEEN ? AND ?
                    GROUP BY client_id
                ) w ON w.client_id = c.client_id
                ORDER BY total_bookings DESC,
                         c.last_name ASC,
                         c.first_name ASC,
                         c.client_id ASC
                """;

        List<Object[]> rows = new ArrayList<>();
        int totalBookings = 0;
        int confirmedBookings = 0;
        int cancelledBookings = 0;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, java.sql.Date.valueOf(startDate));
            statement.setDate(2, java.sql.Date.valueOf(endDate));
            statement.setDate(3, java.sql.Date.valueOf(startDate));
            statement.setDate(4, java.sql.Date.valueOf(endDate));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int clientId = resultSet.getInt("client_id");
                    LocalDateTime registeredAt = toLocalDateTime(
                            resultSet.getTimestamp("registered_at")
                    );
                    int total = resultSet.getInt("total_bookings");
                    int confirmed = resultSet.getInt("confirmed_bookings");
                    int cancelled = resultSet.getInt("cancelled_bookings");

                    totalBookings += total;
                    confirmedBookings += confirmed;
                    cancelledBookings += cancelled;

                    rows.add(new Object[]{
                        formatId(
                                "CL",
                                clientId,
                                registeredAt == null
                                        ? LocalDate.now()
                                        : registeredAt.toLocalDate()
                        ),
                        resultSet.getString("first_name")
                                + " "
                                + resultSet.getString("last_name"),
                        resultSet.getString("contact_number"),
                        total,
                        confirmed,
                        cancelled,
                        resultSet.getInt("wifi_sessions"),
                        resultSet.getString("status")
                    });
                }
            }
        }

        return new ReportData(
                List.of(
                        "Client ID",
                        "Client Name",
                        "Contact Number",
                        "Total Bookings",
                        "Confirmed",
                        "Cancelled",
                        "Wi-Fi Sessions",
                        "Status"
                ),
                rows,
                new SummaryData(
                        rows.size(),
                        totalBookings,
                        confirmedBookings,
                        cancelledBookings
                ),
                7
        );
    }

    private ReportData wifiAccessSummary(
            LocalDate startDate,
            LocalDate endDate
    ) throws SQLException {

        String sql = """
                SELECT wa.access_id,
                       wa.start_time,
                       wa.expiry_time,
                       wa.duration_minutes,
                       wa.status,
                       wa.created_at,
                       CONCAT(c.first_name, ' ', c.last_name) AS client_name,
                       b.booking_id,
                       b.created_at AS booking_created_at,
                       r.room_name
                FROM wifi_access wa
                INNER JOIN clients c ON c.client_id = wa.client_id
                LEFT JOIN bookings b ON b.booking_id = wa.booking_id
                LEFT JOIN rooms r ON r.room_id = b.room_id
                WHERE DATE(wa.start_time) BETWEEN ? AND ?
                ORDER BY wa.start_time DESC,
                         wa.access_id DESC
                """;

        List<Object[]> rows = new ArrayList<>();
        int active = 0;
        int expired = 0;
        int revoked = 0;

        try (Connection connection = DBConnection.getConnection()) {
            normalizeExpiredSessions(connection);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setDate(1, java.sql.Date.valueOf(startDate));
                statement.setDate(2, java.sql.Date.valueOf(endDate));

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        int accessId = resultSet.getInt("access_id");
                        LocalDateTime createdAt = toLocalDateTime(
                                resultSet.getTimestamp("created_at")
                        );
                        String status = resultSet.getString("status");

                        switch (status) {
                            case "Active" -> active++;
                            case "Expired" -> expired++;
                            case "Revoked" -> revoked++;
                            default -> {
                            }
                        }

                        int bookingId = resultSet.getInt("booking_id");
                        String linkedBooking = "No linked booking";
                        if (!resultSet.wasNull()) {
                            LocalDateTime bookingCreatedAt = toLocalDateTime(
                                    resultSet.getTimestamp("booking_created_at")
                            );
                            linkedBooking = formatId(
                                    "BK",
                                    bookingId,
                                    bookingCreatedAt == null
                                            ? LocalDate.now()
                                            : bookingCreatedAt.toLocalDate()
                            );
                            String roomName = resultSet.getString("room_name");
                            if (roomName != null && !roomName.isBlank()) {
                                linkedBooking += " - " + roomName;
                            }
                        }

                        rows.add(new Object[]{
                            formatId(
                                    "WA",
                                    accessId,
                                    createdAt == null
                                            ? LocalDate.now()
                                            : createdAt.toLocalDate()
                            ),
                            resultSet.getString("client_name"),
                            linkedBooking,
                            DATE_TIME_FORMAT.format(
                                    resultSet.getTimestamp("start_time")
                                            .toLocalDateTime()
                            ),
                            DATE_TIME_FORMAT.format(
                                    resultSet.getTimestamp("expiry_time")
                                            .toLocalDateTime()
                            ),
                            formatDuration(
                                    resultSet.getInt("duration_minutes")
                            ),
                            status
                        });
                    }
                }
            }
        }

        return new ReportData(
                List.of(
                        "Access ID",
                        "Client",
                        "Linked Booking",
                        "Start Time",
                        "Expiry Time",
                        "Duration",
                        "Status"
                ),
                rows,
                new SummaryData(rows.size(), active, expired, revoked),
                6
        );
    }

    private void normalizeExpiredSessions(Connection connection)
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

    private String formatDuration(int minutes) {
        if (minutes == 30) {
            return "30 Minutes";
        }
        if (minutes % 60 == 0) {
            int hours = minutes / 60;
            return hours + (hours == 1 ? " Hour" : " Hours");
        }
        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;
        return hours + "h " + remainingMinutes + "m";
    }

    private String formatId(
            String prefix,
            int numericId,
            LocalDate referenceDate
    ) {
        int year = referenceDate == null
                ? LocalDate.now().getYear()
                : referenceDate.getYear();
        return String.format(
                Locale.ENGLISH,
                "%s-%d-%03d",
                prefix,
                year,
                numericId
        );
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
