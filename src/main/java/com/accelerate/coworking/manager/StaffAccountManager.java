package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.mindrot.jbcrypt.BCrypt;

/** Database operations for administrator-managed staff accounts. */
public final class StaffAccountManager {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_FRONT_DESK = "FRONT_DESK";
    public static final String ROLE_BOOKING_STAFF = "BOOKING_STAFF";
    public static final String ROLE_AUTHORIZED_PERSONNEL = "AUTHORIZED_PERSONNEL";

    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE = "Inactive";

    public List<StaffAccount> findAccounts(
            String query,
            String role,
            String status
    ) throws SQLException {
        String normalizedQuery = query == null ? "" : query.trim();
        String normalizedRole = normalizeOptionalRole(role);
        String normalizedStatus = normalizeOptionalStatus(status);

        String sql = """
                SELECT staff_id, full_name, username, role, status,
                       last_login_at, created_at
                FROM staff_accounts
                WHERE (? = ''
                       OR full_name LIKE CONCAT('%', ?, '%')
                       OR username LIKE CONCAT('%', ?, '%'))
                  AND (? = '' OR role = ?)
                  AND (? = '' OR status = ?)
                ORDER BY full_name, username
                """;

        List<StaffAccount> accounts = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, normalizedQuery);
            statement.setString(2, normalizedQuery);
            statement.setString(3, normalizedQuery);
            statement.setString(4, normalizedRole);
            statement.setString(5, normalizedRole);
            statement.setString(6, normalizedStatus);
            statement.setString(7, normalizedStatus);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    accounts.add(mapAccount(resultSet));
                }
            }
        }
        return accounts;
    }

    public int createAccount(
            String fullName,
            String username,
            char[] password,
            String role
    ) throws SQLException {
        String cleanName = requireText(fullName, "Full name is required.");
        String cleanUsername = validateUsername(username);
        String cleanRole = normalizeRequiredRole(role);
        validatePassword(password);

        if (usernameExists(cleanUsername, null)) {
            throw new IllegalArgumentException("That username is already in use.");
        }

        String sql = """
                INSERT INTO staff_accounts
                    (full_name, username, password_hash, role, status)
                VALUES (?, ?, ?, ?, 'Active')
                """;

        String passwordHash = BCrypt.hashpw(
                new String(password),
                BCrypt.gensalt(12)
        );

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )) {
            statement.setString(1, cleanName);
            statement.setString(2, cleanUsername);
            statement.setString(3, passwordHash);
            statement.setString(4, cleanRole);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void updateAccount(
            int staffId,
            String fullName,
            String username,
            String role
    ) throws SQLException {
        requireValidStaffId(staffId);
        String cleanName = requireText(fullName, "Full name is required.");
        String cleanUsername = validateUsername(username);
        String cleanRole = normalizeRequiredRole(role);

        if (usernameExists(cleanUsername, staffId)) {
            throw new IllegalArgumentException("That username is already in use.");
        }

        StaffAccount current = findById(staffId);
        if (current == null) {
            throw new IllegalArgumentException("The selected staff account no longer exists.");
        }

        if (ROLE_ADMIN.equals(current.role())
                && STATUS_ACTIVE.equalsIgnoreCase(current.status())
                && !ROLE_ADMIN.equals(cleanRole)
                && countActiveAdmins() <= 1) {
            throw new IllegalArgumentException(
                    "The last active administrator cannot be changed to another role."
            );
        }

        String sql = """
                UPDATE staff_accounts
                SET full_name = ?, username = ?, role = ?
                WHERE staff_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cleanName);
            statement.setString(2, cleanUsername);
            statement.setString(3, cleanRole);
            statement.setInt(4, staffId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "The selected staff account no longer exists."
                );
            }
        }
    }

    public void setStatus(int staffId, String newStatus) throws SQLException {
        requireValidStaffId(staffId);
        String cleanStatus = normalizeRequiredStatus(newStatus);
        StaffAccount current = findById(staffId);
        if (current == null) {
            throw new IllegalArgumentException("The selected staff account no longer exists.");
        }

        if (STATUS_INACTIVE.equals(cleanStatus)
                && ROLE_ADMIN.equals(current.role())
                && STATUS_ACTIVE.equalsIgnoreCase(current.status())
                && countActiveAdmins() <= 1) {
            throw new IllegalArgumentException(
                    "The last active administrator cannot be deactivated."
            );
        }

        String sql = "UPDATE staff_accounts SET status = ? WHERE staff_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cleanStatus);
            statement.setInt(2, staffId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "The selected staff account no longer exists."
                );
            }
        }
    }

    public void resetPassword(int staffId, char[] newPassword) throws SQLException {
        requireValidStaffId(staffId);
        validatePassword(newPassword);

        String sql = """
                UPDATE staff_accounts
                SET password_hash = ?
                WHERE staff_id = ?
                """;
        String passwordHash = BCrypt.hashpw(
                new String(newPassword),
                BCrypt.gensalt(12)
        );

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setInt(2, staffId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                        "The selected staff account no longer exists."
                );
            }
        }
    }

    private StaffAccount findById(int staffId) throws SQLException {
        String sql = """
                SELECT staff_id, full_name, username, role, status,
                       last_login_at, created_at
                FROM staff_accounts
                WHERE staff_id = ?
                """;
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, staffId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapAccount(resultSet) : null;
            }
        }
    }

    private boolean usernameExists(
            String username,
            Integer excludedStaffId
    ) throws SQLException {
        String sql = excludedStaffId == null
                ? "SELECT 1 FROM staff_accounts WHERE username = ? LIMIT 1"
                : "SELECT 1 FROM staff_accounts WHERE username = ? AND staff_id <> ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            if (excludedStaffId != null) {
                statement.setInt(2, excludedStaffId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private int countActiveAdmins() throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM staff_accounts
                WHERE role = 'ADMIN' AND status = 'Active'
                """;
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }

    private StaffAccount mapAccount(ResultSet resultSet) throws SQLException {
        return new StaffAccount(
                resultSet.getInt("staff_id"),
                resultSet.getString("full_name"),
                resultSet.getString("username"),
                resultSet.getString("role"),
                resultSet.getString("status"),
                toLocalDateTime(resultSet.getTimestamp("last_login_at")),
                toLocalDateTime(resultSet.getTimestamp("created_at"))
        );
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String validateUsername(String username) {
        String value = requireText(username, "Username is required.")
                .toLowerCase(Locale.ENGLISH);
        if (!value.matches("[a-z0-9._-]{4,50}")) {
            throw new IllegalArgumentException(
                    "Username must be 4-50 characters using letters, numbers, dot, underscore, or hyphen."
            );
        }
        return value;
    }

    private void validatePassword(char[] password) {
        if (password == null || password.length < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }
    }

    private void requireValidStaffId(int staffId) {
        if (staffId <= 0) {
            throw new IllegalArgumentException("Select a valid staff account.");
        }
    }

    private String normalizeOptionalRole(String role) {
        if (role == null || role.isBlank() || "ALL".equalsIgnoreCase(role)) {
            return "";
        }
        return normalizeRequiredRole(role);
    }

    private String normalizeRequiredRole(String role) {
        String value = requireText(role, "Role is required.")
                .toUpperCase(Locale.ENGLISH);
        return switch (value) {
            case ROLE_ADMIN, ROLE_FRONT_DESK, ROLE_BOOKING_STAFF,
                    ROLE_AUTHORIZED_PERSONNEL -> value;
            default -> throw new IllegalArgumentException("Invalid staff role.");
        };
    }

    private String normalizeOptionalStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return "";
        }
        return normalizeRequiredStatus(status);
    }

    private String normalizeRequiredStatus(String status) {
        String value = requireText(status, "Status is required.");
        if (STATUS_ACTIVE.equalsIgnoreCase(value)) {
            return STATUS_ACTIVE;
        }
        if (STATUS_INACTIVE.equalsIgnoreCase(value)) {
            return STATUS_INACTIVE;
        }
        throw new IllegalArgumentException("Invalid account status.");
    }

    public record StaffAccount(
            int staffId,
            String fullName,
            String username,
            String role,
            String status,
            LocalDateTime lastLoginAt,
            LocalDateTime createdAt
    ) {
    }
}
