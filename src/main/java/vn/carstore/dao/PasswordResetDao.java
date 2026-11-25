package vn.carstore.dao;

import org.mindrot.jbcrypt.BCrypt;
import vn.carstore.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

public class PasswordResetDao {
    public record Recipient(int accountId, String fullName, String email) {
    }

    public Optional<Recipient> create(String email, String tokenHash, LocalDateTime expiresAt)
            throws SQLException {
        String findAccount = """
                SELECT a.id, c.full_name, a.email
                FROM CustomerAccounts a
                JOIN Customers c ON c.id = a.customer_id
                WHERE LOWER(a.email) = ? AND a.active = 1 AND c.active = 1
                """;

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Recipient recipient = null;
                try (PreparedStatement statement = connection.prepareStatement(findAccount)) {
                    statement.setString(1, email);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            recipient = new Recipient(
                                    result.getInt("id"),
                                    result.getString("full_name"),
                                    result.getString("email"));
                        }
                    }
                }

                if (recipient == null) {
                    connection.rollback();
                    return Optional.empty();
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE CustomerPasswordResetTokens
                        SET used_at = SYSDATETIME()
                        WHERE account_id = ? AND used_at IS NULL
                        """)) {
                    statement.setInt(1, recipient.accountId());
                    statement.executeUpdate();
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        INSERT INTO CustomerPasswordResetTokens(account_id, token_hash, expires_at)
                        VALUES (?, ?, ?)
                        """)) {
                    statement.setInt(1, recipient.accountId());
                    statement.setString(2, tokenHash);
                    statement.setTimestamp(3, Timestamp.valueOf(expiresAt));
                    statement.executeUpdate();
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        DELETE FROM CustomerPasswordResetTokens
                        WHERE expires_at < DATEADD(DAY, -7, SYSDATETIME())
                        """)) {
                    statement.executeUpdate();
                }

                connection.commit();
                return Optional.of(recipient);
            } catch (Exception e) {
                connection.rollback();
                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }
                throw new SQLException(e);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public boolean isValid(String tokenHash) throws SQLException {
        String sql = """
                SELECT 1
                FROM CustomerPasswordResetTokens t
                JOIN CustomerAccounts a ON a.id = t.account_id
                JOIN Customers c ON c.id = a.customer_id
                WHERE t.token_hash = ?
                  AND t.used_at IS NULL
                  AND t.expires_at > SYSDATETIME()
                  AND a.active = 1
                  AND c.active = 1
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tokenHash);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean resetPassword(String tokenHash, String newPassword) throws SQLException {
        String findToken = """
                SELECT t.account_id
                FROM CustomerPasswordResetTokens t WITH (UPDLOCK, ROWLOCK)
                JOIN CustomerAccounts a ON a.id = t.account_id
                JOIN Customers c ON c.id = a.customer_id
                WHERE t.token_hash = ?
                  AND t.used_at IS NULL
                  AND t.expires_at > SYSDATETIME()
                  AND a.active = 1
                  AND c.active = 1
                """;

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int accountId;
                try (PreparedStatement statement = connection.prepareStatement(findToken)) {
                    statement.setString(1, tokenHash);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                        accountId = result.getInt("account_id");
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE CustomerAccounts SET password_hash = ? WHERE id = ?
                        """)) {
                    statement.setString(1, BCrypt.hashpw(newPassword, BCrypt.gensalt(12)));
                    statement.setInt(2, accountId);
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE CustomerPasswordResetTokens
                        SET used_at = SYSDATETIME()
                        WHERE account_id = ? AND used_at IS NULL
                        """)) {
                    statement.setInt(1, accountId);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (Exception e) {
                connection.rollback();
                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }
                throw new SQLException(e);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
