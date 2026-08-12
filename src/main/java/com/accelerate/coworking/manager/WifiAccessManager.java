package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL operations used by WifiAccessPanel.
 *
 * Expired Active sessions are normalized before reads and actions. Session
 * creation and extension are transactionally revalidated against the current
 * client, booking, and Wi-Fi access state.
 */
public final class WifiAccessManager {

    public enum ActionStatus {
        SUCCESS,
        NOT_FOUND,
        CLIENT_INACTIVE,
        BOOKING_INVALID,
        INVALID_DURATION,
        INVALID_STATUS,
        MAX_DURATION_EXCEEDED,
        SESSION_EXPIRED,
        CREDENTIAL_GENERATION_FAILED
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

    public record BookingOption(
            int bookingId,
            String displayId,
            int clientId,
            String roomName,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime
    ) {
        public static BookingOption placeholder() {
            return new BookingOption(
                    0,
                    "",
                    0,
                    "No linked booking",
                    null,
                    null,
                    null
            );
        }

        @Override
        public String toString() {
            if (bookingId <= 0) {
                return roomName;
            }
            return displayId + " - " + roomName + " (" + bookingDate + ")";
        }
    }

    public record AccessRecord(
            int accessId,
            String displayId,
            int clientId,
            String clientDisplayId,
            String clientName,
            String contactNumber,
            String company,
            Integer bookingId,
            String bookingDisplayId,
            String bookingRoomName,
            String wifiUsername,
            String wifiPassword,
            LocalDateTime startTime,
            LocalDateTime expiryTime,
            int durationMinutes,
            String status,
            LocalDateTime createdAt
    ) {
        public String linkedBookingText() {
            if (bookingId == null || bookingId <= 0) {
                return "No linked booking";
            }
            if (bookingRoomName == null || bookingRoomName.isBlank()) {
                return bookingDisplayId;
            }
            return bookingDisplayId + " - " + bookingRoomName;
        }

        public int remainingExtensionMinutes() {
            return Math.max(0, 180 - durationMinutes);
        }
    }

    public record ActionResult(
            ActionStatus status,
            String message,
            int accessId
    ) {
        public boolean success() {
            return status == ActionStatus.SUCCESS;
        }

        public static ActionResult failed(
                ActionStatus status,
                String message
        ) {
            return new ActionResult(status, message, 0);
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String USERNAME_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final String PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";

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
                        formatId("CL", clientId, registeredDate),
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

    public List<BookingOption> findConfirmedBookingsForClient(int clientId)
            throws SQLException {

        String sql = """
                SELECT b.booking_id,
                       b.client_id,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.created_at,
                       r.room_name
                FROM bookings b
                INNER JOIN rooms r ON r.room_id = b.room_id
                WHERE b.client_id = ?
                  AND b.status = 'Confirmed'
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

        List<BookingOption> bookings = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int bookingId = resultSet.getInt("booking_id");
                    LocalDate createdDate = resultSet
                            .getTimestamp("created_at")
                            .toLocalDateTime()
                            .toLocalDate();

                    bookings.add(new BookingOption(
                            bookingId,
                            formatId("BK", bookingId, createdDate),
                            resultSet.getInt("client_id"),
                            resultSet.getString("room_name"),
                            resultSet.getDate("booking_date").toLocalDate(),
                            resultSet.getTime("start_time").toLocalTime(),
                            resultSet.getTime("end_time").toLocalTime()
                    ));
                }
            }
        }

        return bookings;
    }

    /**
     * Finds one current or upcoming confirmed booking that can be linked to a
     * Wi-Fi access session. The client must still be Active.
     *
     * @param bookingId numeric database ID
     * @return eligible booking, or null when it is missing or ineligible
     */
    public BookingOption findEligibleConfirmedBooking(int bookingId)
            throws SQLException {

        String sql = """
                SELECT b.booking_id,
                       b.client_id,
                       b.booking_date,
                       b.start_time,
                       b.end_time,
                       b.created_at,
                       r.room_name
                FROM bookings b
                INNER JOIN clients c ON c.client_id = b.client_id
                INNER JOIN rooms r ON r.room_id = b.room_id
                WHERE b.booking_id = ?
                  AND b.status = 'Confirmed'
                  AND c.status = 'Active'
                  AND (
                      b.booking_date > CURRENT_DATE()
                      OR (
                          b.booking_date = CURRENT_DATE()
                          AND b.end_time >= CURRENT_TIME()
                      )
                  )
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                LocalDate createdDate = resultSet
                        .getTimestamp("created_at")
                        .toLocalDateTime()
                        .toLocalDate();

                return new BookingOption(
                        resultSet.getInt("booking_id"),
                        formatId(
                                "BK",
                                resultSet.getInt("booking_id"),
                                createdDate
                        ),
                        resultSet.getInt("client_id"),
                        resultSet.getString("room_name"),
                        resultSet.getDate("booking_date").toLocalDate(),
                        resultSet.getTime("start_time").toLocalTime(),
                        resultSet.getTime("end_time").toLocalTime()
                );
            }
        }
    }

    public List<AccessRecord> findAccessRecords(
            String searchText,
            String statusFilter,
            String sessionFilter
    ) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            expireSessions(connection);
        }

        StringBuilder sql = new StringBuilder("""
                SELECT wa.access_id,
                       wa.client_id,
                       wa.booking_id,
                       wa.wifi_username,
                       wa.wifi_password,
                       wa.start_time,
                       wa.expiry_time,
                       wa.duration_minutes,
                       wa.status,
                       wa.created_at,
                       c.first_name,
                       c.last_name,
                       c.contact_number,
                       c.company,
                       c.registered_at,
                       b.created_at AS booking_created_at,
                       r.room_name AS booking_room_name
                FROM wifi_access wa
                INNER JOIN clients c ON c.client_id = wa.client_id
                LEFT JOIN bookings b ON b.booking_id = wa.booking_id
                LEFT JOIN rooms r ON r.room_id = b.room_id
                WHERE 1 = 1
                """);

        List<Object> parameters = new ArrayList<>();
        String query = searchText == null ? "" : searchText.trim();

        if (!query.isBlank()) {
            sql.append("""
                    AND (
                        CONCAT('WA-', YEAR(wa.created_at), '-',
                               LPAD(wa.access_id, 3, '0')) LIKE ?
                        OR CONCAT(c.first_name, ' ', c.last_name) LIKE ?
                        OR wa.wifi_username LIKE ?
                        OR CONCAT('BK-', YEAR(b.created_at), '-',
                                  LPAD(b.booking_id, 3, '0')) LIKE ?
                        OR r.room_name LIKE ?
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
            sql.append("AND wa.status = ?\n");
            parameters.add(statusFilter);
        }

        if ("Current".equals(sessionFilter)) {
            sql.append("AND wa.status = 'Active'\n");
        } else if ("Expired".equals(sessionFilter)) {
            sql.append("AND wa.status = 'Expired'\n");
        }

        sql.append("ORDER BY wa.created_at DESC, wa.access_id DESC\n");

        List<AccessRecord> records = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql.toString()
             )) {

            bind(statement, parameters);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(mapRecord(resultSet));
                }
            }
        }

        return records;
    }

    public ActionResult createAccess(
            int clientId,
            Integer bookingId,
            int durationMinutes
    ) throws SQLException {

        // Project rule: every newly generated credential receives an exact
        // three-hour validity period from its activation time.
        durationMinutes = 180;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                expireSessions(connection);

                String clientStatus = lockClientStatus(connection, clientId);
                if (clientStatus == null) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.NOT_FOUND,
                            "The selected client was not found."
                    );
                }
                if (!"Active".equalsIgnoreCase(clientStatus)) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.CLIENT_INACTIVE,
                            "Only Active clients can receive Wi-Fi access."
                    );
                }

                if (bookingId != null && bookingId > 0
                        && !isValidLinkedBooking(
                                connection,
                                bookingId,
                                clientId
                        )) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.BOOKING_INVALID,
                            "The linked booking must be a current or upcoming Confirmed booking for this client."
                    );
                }

                LocalDateTime start = LocalDateTime.now().withNano(0);
                LocalDateTime expiry = start.plusMinutes(durationMinutes);

                for (int attempt = 0; attempt < 8; attempt++) {
                    String username = "AIS-" + randomText(USERNAME_CHARS, 7);
                    String password = randomText(PASSWORD_CHARS, 12);

                    String insertSql = """
                            INSERT INTO wifi_access (
                                client_id,
                                booking_id,
                                wifi_username,
                                wifi_password,
                                start_time,
                                expiry_time,
                                duration_minutes,
                                status
                            ) VALUES (?, ?, ?, ?, ?, ?, ?, 'Active')
                            """;

                    try (PreparedStatement statement = connection.prepareStatement(
                            insertSql,
                            Statement.RETURN_GENERATED_KEYS
                    )) {
                        statement.setInt(1, clientId);
                        if (bookingId == null || bookingId <= 0) {
                            statement.setNull(2, java.sql.Types.INTEGER);
                        } else {
                            statement.setInt(2, bookingId);
                        }
                        statement.setString(3, username);
                        statement.setString(4, password);
                        statement.setTimestamp(5, Timestamp.valueOf(start));
                        statement.setTimestamp(6, Timestamp.valueOf(expiry));
                        statement.setInt(7, durationMinutes);

                        try {
                            statement.executeUpdate();
                        } catch (SQLException exception) {
                            if (isDuplicateKey(exception)) {
                                continue;
                            }
                            throw exception;
                        }

                        try (ResultSet keys = statement.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException(
                                        "Wi-Fi access was inserted without a generated ID."
                                );
                            }

                            int accessId = keys.getInt(1);
                            connection.commit();
                            return new ActionResult(
                                    ActionStatus.SUCCESS,
                                    "Wi-Fi access generated successfully.",
                                    accessId
                            );
                        }
                    }
                }

                connection.rollback();
                return ActionResult.failed(
                        ActionStatus.CREDENTIAL_GENERATION_FAILED,
                        "Unable to generate unique Wi-Fi credentials. Please try again."
                );
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public ActionResult extendSession(
            int accessId,
            int extensionMinutes,
            String approvedBy
    ) throws SQLException {

        if (extensionMinutes <= 0) {
            return ActionResult.failed(
                    ActionStatus.INVALID_DURATION,
                    "Select a valid extension duration."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                expireSessions(connection);
                LockedAccess access = findAccessForUpdate(connection, accessId);

                if (access == null) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.NOT_FOUND,
                            "Wi-Fi access record was not found."
                    );
                }

                if (!"Active".equalsIgnoreCase(access.status())) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.INVALID_STATUS,
                            "Only Active sessions can be extended."
                    );
                }

                if (!access.expiryTime().isAfter(LocalDateTime.now())) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.SESSION_EXPIRED,
                            "This Wi-Fi session has already expired."
                    );
                }

                int newDuration = access.durationMinutes() + extensionMinutes;
                if (newDuration > 180) {
                    connection.rollback();
                    return ActionResult.failed(
                            ActionStatus.MAX_DURATION_EXCEEDED,
                            "The total Wi-Fi session cannot exceed 3 hours."
                    );
                }

                LocalDateTime previousExpiry = access.expiryTime();
                LocalDateTime newExpiry = previousExpiry.plusMinutes(
                        extensionMinutes
                );

                try (PreparedStatement statement = connection.prepareStatement(
                        """
                        UPDATE wifi_access
                        SET expiry_time = ?,
                            duration_minutes = ?,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE access_id = ?
                          AND status = 'Active'
                        """
                )) {
                    statement.setTimestamp(1, Timestamp.valueOf(newExpiry));
                    statement.setInt(2, newDuration);
                    statement.setInt(3, accessId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return ActionResult.failed(
                                ActionStatus.INVALID_STATUS,
                                "The session status changed before it could be extended."
                        );
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        """
                        INSERT INTO wifi_access_extensions (
                            access_id,
                            extension_minutes,
                            previous_expiry_time,
                            new_expiry_time,
                            approved_by
                        ) VALUES (?, ?, ?, ?, ?)
                        """
                )) {
                    statement.setInt(1, accessId);
                    statement.setInt(2, extensionMinutes);
                    statement.setTimestamp(
                            3,
                            Timestamp.valueOf(previousExpiry)
                    );
                    statement.setTimestamp(4, Timestamp.valueOf(newExpiry));
                    statement.setString(
                            5,
                            approvedBy == null || approvedBy.isBlank()
                                    ? "Current Staff"
                                    : approvedBy.trim()
                    );
                    statement.executeUpdate();
                }

                connection.commit();
                return new ActionResult(
                        ActionStatus.SUCCESS,
                        "Wi-Fi session extended successfully.",
                        accessId
                );
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public ActionResult revokeAccess(int accessId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            expireSessions(connection);

            String sql = """
                    UPDATE wifi_access
                    SET status = 'Revoked',
                        revoked_at = CURRENT_TIMESTAMP,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE access_id = ?
                      AND status = 'Active'
                      AND expiry_time > CURRENT_TIMESTAMP
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, accessId);
                if (statement.executeUpdate() == 1) {
                    return new ActionResult(
                            ActionStatus.SUCCESS,
                            "Wi-Fi access revoked successfully.",
                            accessId
                    );
                }
            }
        }

        AccessRecord record = findById(accessId);
        if (record == null) {
            return ActionResult.failed(
                    ActionStatus.NOT_FOUND,
                    "Wi-Fi access record was not found."
            );
        }
        return ActionResult.failed(
                ActionStatus.INVALID_STATUS,
                "Only an Active, unexpired session can be revoked."
        );
    }

    public AccessRecord findById(int accessId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            expireSessions(connection);
        }

        String sql = baseRecordSelect() + " WHERE wa.access_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accessId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRecord(resultSet) : null;
            }
        }
    }

    private String lockClientStatus(Connection connection, int clientId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT status FROM clients WHERE client_id = ? FOR UPDATE"
        )) {
            statement.setInt(1, clientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("status") : null;
            }
        }
    }

    private boolean isValidLinkedBooking(
            Connection connection,
            int bookingId,
            int clientId
    ) throws SQLException {

        String sql = """
                SELECT 1
                FROM bookings
                WHERE booking_id = ?
                  AND client_id = ?
                  AND status = 'Confirmed'
                  AND (
                      booking_date > CURRENT_DATE()
                      OR (
                          booking_date = CURRENT_DATE()
                          AND end_time >= CURRENT_TIME()
                      )
                  )
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.setInt(2, clientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private LockedAccess findAccessForUpdate(
            Connection connection,
            int accessId
    ) throws SQLException {

        String sql = """
                SELECT status,
                       expiry_time,
                       duration_minutes
                FROM wifi_access
                WHERE access_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accessId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new LockedAccess(
                        resultSet.getString("status"),
                        resultSet.getTimestamp("expiry_time").toLocalDateTime(),
                        resultSet.getInt("duration_minutes")
                );
            }
        }
    }

    /**
     * Marks elapsed Active sessions Expired. This is called by the panel timer,
     * reads, and write actions so the displayed status changes automatically
     * without requiring staff to press Refresh.
     */
    public int expireElapsedSessions() throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            return expireSessions(connection);
        }
    }

    private int expireSessions(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                """
                UPDATE wifi_access
                SET status = 'Expired',
                    updated_at = CURRENT_TIMESTAMP
                WHERE status = 'Active'
                  AND expiry_time <= CURRENT_TIMESTAMP
                """
        )) {
            return statement.executeUpdate();
        }
    }

    private AccessRecord mapRecord(ResultSet resultSet) throws SQLException {
        int accessId = resultSet.getInt("access_id");
        LocalDateTime createdAt = resultSet
                .getTimestamp("created_at")
                .toLocalDateTime();
        LocalDate registeredDate = resultSet
                .getTimestamp("registered_at")
                .toLocalDateTime()
                .toLocalDate();

        Integer bookingId = null;
        int rawBookingId = resultSet.getInt("booking_id");
        if (!resultSet.wasNull()) {
            bookingId = rawBookingId;
        }

        String bookingDisplayId = "";
        Timestamp bookingCreatedAt = resultSet.getTimestamp(
                "booking_created_at"
        );
        if (bookingId != null && bookingCreatedAt != null) {
            bookingDisplayId = formatId(
                    "BK",
                    bookingId,
                    bookingCreatedAt.toLocalDateTime().toLocalDate()
            );
        }

        return new AccessRecord(
                accessId,
                formatId("WA", accessId, createdAt.toLocalDate()),
                resultSet.getInt("client_id"),
                formatId(
                        "CL",
                        resultSet.getInt("client_id"),
                        registeredDate
                ),
                resultSet.getString("first_name")
                        + " "
                        + resultSet.getString("last_name"),
                resultSet.getString("contact_number"),
                blankIfNull(resultSet.getString("company")),
                bookingId,
                bookingDisplayId,
                blankIfNull(resultSet.getString("booking_room_name")),
                resultSet.getString("wifi_username"),
                resultSet.getString("wifi_password"),
                resultSet.getTimestamp("start_time").toLocalDateTime(),
                resultSet.getTimestamp("expiry_time").toLocalDateTime(),
                resultSet.getInt("duration_minutes"),
                resultSet.getString("status"),
                createdAt
        );
    }

    private String baseRecordSelect() {
        return """
                SELECT wa.access_id,
                       wa.client_id,
                       wa.booking_id,
                       wa.wifi_username,
                       wa.wifi_password,
                       wa.start_time,
                       wa.expiry_time,
                       wa.duration_minutes,
                       wa.status,
                       wa.created_at,
                       c.first_name,
                       c.last_name,
                       c.contact_number,
                       c.company,
                       c.registered_at,
                       b.created_at AS booking_created_at,
                       r.room_name AS booking_room_name
                FROM wifi_access wa
                INNER JOIN clients c ON c.client_id = wa.client_id
                LEFT JOIN bookings b ON b.booking_id = wa.booking_id
                LEFT JOIN rooms r ON r.room_id = b.room_id
                """;
    }

    private static boolean isValidDuration(int minutes) {
        return minutes == 30
                || minutes == 60
                || minutes == 120
                || minutes == 180;
    }

    private static boolean isDuplicateKey(SQLException exception) {
        return exception.getErrorCode() == 1062
                || "23000".equals(exception.getSQLState());
    }

    private static String randomText(String alphabet, int length) {
        StringBuilder text = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            text.append(alphabet.charAt(RANDOM.nextInt(alphabet.length())));
        }
        return text.toString();
    }

    private static void bind(
            PreparedStatement statement,
            List<Object> parameters
    ) throws SQLException {
        for (int index = 0; index < parameters.size(); index++) {
            statement.setObject(index + 1, parameters.get(index));
        }
    }

    private static String formatId(
            String prefix,
            int numericId,
            LocalDate date
    ) {
        int year = date == null ? LocalDate.now().getYear() : date.getYear();
        return String.format("%s-%d-%03d", prefix, year, numericId);
    }

    private static String blankIfNull(String value) {
        return value == null ? "" : value.trim();
    }

    private record LockedAccess(
            String status,
            LocalDateTime expiryTime,
            int durationMinutes
    ) {
    }
}
