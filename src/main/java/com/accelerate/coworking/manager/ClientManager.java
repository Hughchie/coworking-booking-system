package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ClientManager {

    private static final String NORMALIZED_CONTACT_SQL =
            "REPLACE(REPLACE(REPLACE(REPLACE(REPLACE("
            + "contact_number, ' ', ''), '-', ''), '(', ''), ')', ''), '+', '')";

    public record ClientSummary(
            int clientId,
            String displayId,
            String fullName,
            String contactNumber,
            String email,
            String company,
            String status,
            LocalDate registeredDate,
            String registeredBy
    ) {
    }

    public record ClientDetails(
            int clientId,
            String firstName,
            String lastName,
            String contactNumber,
            String email,
            String company,
            String address,
            String status,
            LocalDate registeredDate,
            String registeredBy
    ) {
    }

    public record BookingHistory(
            int bookingId,
            String displayId,
            String roomName,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int participants,
            String status
    ) {
    }

    public List<ClientSummary> findClients(String query, String status)
            throws SQLException {

        String safeQuery = query == null ? "" : query.trim();
        String safeStatus = status == null ? "All Status" : status.trim();

        StringBuilder sql = new StringBuilder("""
                SELECT client_id, first_name, last_name, contact_number,
                       email, company, status, registered_at, registered_by
                FROM clients
                WHERE 1 = 1
                """);

        List<Object> parameters = new ArrayList<>();

        if (!safeQuery.isBlank()) {
            sql.append("""
                    AND (
                        CAST(client_id AS CHAR) LIKE ?
                        OR CONCAT(
                            'CL-', YEAR(registered_at), '-',
                            LPAD(client_id, 3, '0')
                        ) LIKE ?
                        OR CONCAT(first_name, ' ', last_name) LIKE ?
                        OR contact_number LIKE ?
                        OR COALESCE(email, '') LIKE ?
                        OR COALESCE(company, '') LIKE ?
                    )
                    """);

            String like = "%" + safeQuery + "%";
            for (int i = 0; i < 6; i++) {
                parameters.add(like);
            }
        }

        if (!safeStatus.isBlank() && !"All Status".equalsIgnoreCase(safeStatus)) {
            sql.append("AND status = ?\n");
            parameters.add(safeStatus);
        }

        sql.append("ORDER BY registered_at DESC, client_id DESC");

        List<ClientSummary> clients = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            bindParameters(statement, parameters);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    LocalDate registeredDate =
                            resultSet.getTimestamp("registered_at")
                                    .toLocalDateTime()
                                    .toLocalDate();

                    int clientId = resultSet.getInt("client_id");

                    clients.add(new ClientSummary(
                            clientId,
                            formatClientId(clientId, registeredDate),
                            resultSet.getString("first_name")
                                    + " "
                                    + resultSet.getString("last_name"),
                            resultSet.getString("contact_number"),
                            blankIfNull(resultSet.getString("email")),
                            blankIfNull(resultSet.getString("company")),
                            resultSet.getString("status"),
                            registeredDate,
                            blankIfNull(resultSet.getString("registered_by"))
                    ));
                }
            }
        }

        return clients;
    }

    public Optional<ClientDetails> findById(int clientId) throws SQLException {
        String sql = """
                SELECT client_id, first_name, last_name, contact_number,
                       email, company, address, status, registered_at,
                       registered_by
                FROM clients
                WHERE client_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                LocalDate registeredDate =
                        resultSet.getTimestamp("registered_at")
                                .toLocalDateTime()
                                .toLocalDate();

                return Optional.of(new ClientDetails(
                        resultSet.getInt("client_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("contact_number"),
                        blankIfNull(resultSet.getString("email")),
                        blankIfNull(resultSet.getString("company")),
                        blankIfNull(resultSet.getString("address")),
                        resultSet.getString("status"),
                        registeredDate,
                        blankIfNull(resultSet.getString("registered_by"))
                ));
            }
        }
    }

    public int createClient(
            String firstName,
            String lastName,
            String contactNumber,
            String email,
            String company,
            String address,
            String status,
            String registeredBy
    ) throws SQLException {

        String sql = """
                INSERT INTO clients (
                    first_name, last_name, contact_number, email,
                    company, address, status, registered_by
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            statement.setString(1, firstName.trim());
            statement.setString(2, lastName.trim());
            statement.setString(3, contactNumber.trim());
            setNullableString(statement, 4, email);
            setNullableString(statement, 5, company);
            setNullableString(statement, 6, address);
            statement.setString(7, status);
            statement.setString(8, registeredBy);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Client was saved, but no generated ID was returned.");
    }

    public boolean updateClient(
            int clientId,
            String firstName,
            String lastName,
            String contactNumber,
            String email,
            String company,
            String address,
            String status
    ) throws SQLException {

        String sql = """
                UPDATE clients
                SET first_name = ?,
                    last_name = ?,
                    contact_number = ?,
                    email = ?,
                    company = ?,
                    address = ?,
                    status = ?
                WHERE client_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName.trim());
            statement.setString(2, lastName.trim());
            statement.setString(3, contactNumber.trim());
            setNullableString(statement, 4, email);
            setNullableString(statement, 5, company);
            setNullableString(statement, 6, address);
            statement.setString(7, status);
            statement.setInt(8, clientId);

            return statement.executeUpdate() == 1;
        }
    }

    public boolean archiveClient(int clientId) throws SQLException {
        String sql = """
                UPDATE clients
                SET status = 'Archived'
                WHERE client_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clientId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean contactExists(String contactDigits, int ignoredClientId)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM clients
                WHERE %s = ?
                  AND client_id <> ?
                LIMIT 1
                """.formatted(NORMALIZED_CONTACT_SQL);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, contactDigits);
            statement.setInt(2, ignoredClientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean emailExists(String email, int ignoredClientId)
            throws SQLException {

        if (email == null || email.isBlank()) {
            return false;
        }

        String sql = """
                SELECT 1
                FROM clients
                WHERE LOWER(email) = LOWER(?)
                  AND client_id <> ?
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email.trim());
            statement.setInt(2, ignoredClientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public List<BookingHistory> findBookingHistory(int clientId)
            throws SQLException {

        String sql = """
                SELECT b.booking_id, r.room_name, b.booking_date,
                       b.start_time, b.end_time, b.participants, b.status
                FROM bookings b
                INNER JOIN rooms r ON r.room_id = b.room_id
                WHERE b.client_id = ?
                ORDER BY b.booking_date DESC, b.start_time DESC
                """;

        List<BookingHistory> rows = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    LocalDate bookingDate =
                            resultSet.getDate("booking_date").toLocalDate();
                    int bookingId = resultSet.getInt("booking_id");

                    rows.add(new BookingHistory(
                            bookingId,
                            formatBookingId(bookingId, bookingDate),
                            resultSet.getString("room_name"),
                            bookingDate,
                            resultSet.getTime("start_time").toLocalTime(),
                            resultSet.getTime("end_time").toLocalTime(),
                            resultSet.getInt("participants"),
                            resultSet.getString("status")
                    ));
                }
            }
        }

        return rows;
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

    private static String formatClientId(int clientId, LocalDate registeredDate) {
        return String.format(
                "CL-%d-%03d",
                registeredDate.getYear(),
                clientId
        );
    }

    private static String formatBookingId(int bookingId, LocalDate bookingDate) {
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
