package com.accelerate.coworking.manager;

import com.accelerate.coworking.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

/** Performs database-backed authentication for staff accounts. */
public final class AuthManager {

    public AuthenticationResult authenticate(
            String username,
            char[] password
    ) throws SQLException {
        if (username == null || username.isBlank()
                || password == null || password.length == 0) {
            return AuthenticationResult.failure(
                    "Enter your username and password."
            );
        }

        String sql = """
                SELECT staff_id, full_name, password_hash, role, status
                FROM staff_accounts
                WHERE username = ?
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username.trim());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return AuthenticationResult.failure(
                            "Invalid username or password."
                    );
                }

                String accountStatus = resultSet.getString("status");
                if (!"Active".equalsIgnoreCase(accountStatus)) {
                    return AuthenticationResult.failure(
                            "This staff account is inactive."
                    );
                }

                String passwordHash = resultSet.getString("password_hash");
                boolean passwordMatches;
                try {
                    passwordMatches = BCrypt.checkpw(
                            new String(password),
                            passwordHash
                    );
                } catch (IllegalArgumentException exception) {
                    passwordMatches = false;
                }

                if (!passwordMatches) {
                    return AuthenticationResult.failure(
                            "Invalid username or password."
                    );
                }

                int staffId = resultSet.getInt("staff_id");
                String fullName = resultSet.getString("full_name");
                String role = resultSet.getString("role");

                updateLastLogin(connection, staffId);

                return AuthenticationResult.success(
                        staffId,
                        fullName,
                        role
                );
            }
        }
    }

    private void updateLastLogin(
            Connection connection,
            int staffId
    ) throws SQLException {
        String sql = """
                UPDATE staff_accounts
                SET last_login_at = CURRENT_TIMESTAMP
                WHERE staff_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, staffId);
            statement.executeUpdate();
        }
    }

    public record AuthenticationResult(
            boolean authenticated,
            int staffId,
            String fullName,
            String role,
            String message
    ) {

        public static AuthenticationResult success(
                int staffId,
                String fullName,
                String role
        ) {
            return new AuthenticationResult(
                    true,
                    staffId,
                    fullName,
                    role,
                    ""
            );
        }

        public static AuthenticationResult failure(String message) {
            return new AuthenticationResult(
                    false,
                    -1,
                    "",
                    "",
                    message
            );
        }
    }
}
