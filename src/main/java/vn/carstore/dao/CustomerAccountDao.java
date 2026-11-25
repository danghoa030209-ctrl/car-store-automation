package vn.carstore.dao;

import org.mindrot.jbcrypt.BCrypt;
import vn.carstore.config.DatabaseConfig;
import vn.carstore.model.CustomerProfile;
import vn.carstore.model.CustomerSession;

import java.sql.*;
import java.util.Optional;

public class CustomerAccountDao {
    public void register(String fullName, String phone, String email, String password) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                int customerId;
                try (PreparedStatement p = c.prepareStatement("SELECT id FROM Customers WITH(UPDLOCK) WHERE phone=?")) {
                    p.setString(1, phone);
                    try (ResultSet r = p.executeQuery()) { customerId = r.next() ? r.getInt(1) : 0; }
                }
                if (customerId == 0) {
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO Customers(full_name,phone,email) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                        p.setString(1, fullName); p.setString(2, phone); p.setString(3, email); p.executeUpdate();
                        try (ResultSet r = p.getGeneratedKeys()) { r.next(); customerId = r.getInt(1); }
                    }
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO CustomerAccounts(customer_id,email,password_hash) VALUES(?,?,?)")) {
                    p.setInt(1, customerId); p.setString(2, email);
                    p.setString(3, BCrypt.hashpw(password, BCrypt.gensalt(12))); p.executeUpdate();
                }
                c.commit();
            } catch (Exception e) {
                c.rollback();
                if (e instanceof SQLException se) throw se;
                throw new SQLException(e);
            } finally { c.setAutoCommit(true); }
        }
    }

    public Optional<CustomerSession> login(String email, String password) throws SQLException {
        String sql = "SELECT a.id account_id,a.customer_id,a.email,a.password_hash,c.full_name FROM CustomerAccounts a JOIN Customers c ON c.id=a.customer_id WHERE a.email=? AND a.active=1 AND c.active=1";
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, email);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return Optional.empty();
                String hash = r.getString("password_hash");
                if (hash == null || !BCrypt.checkpw(password, hash)) return Optional.empty();
                return Optional.of(new CustomerSession(r.getInt("account_id"), r.getInt("customer_id"), r.getString("full_name"), r.getString("email")));
            }
        }
    }

    public CustomerProfile findProfile(int accountId) throws SQLException {
        String sql = "SELECT c.full_name,c.phone,a.email,c.address FROM CustomerAccounts a JOIN Customers c ON c.id=a.customer_id WHERE a.id=?";
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, accountId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("Không tìm thấy tài khoản.");
                return new CustomerProfile(r.getString("full_name"), r.getString("phone"), r.getString("email"), r.getString("address"));
            }
        }
    }

    public CustomerSession loginWithFacebook(String facebookId, String email, String fullName) throws SQLException {
        if (facebookId == null || facebookId.isBlank()) throw new SQLException("Facebook không cung cấp mã tài khoản.");
        if (email == null || email.isBlank()) email = "fb_" + facebookId + "@facebook.local";
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                CustomerSession existing = findSocialAccount(c, facebookId, email);
                if (existing != null) { c.commit(); return existing; }
                int customerId = findCustomerByEmail(c, email);
                if (customerId == 0) {
                    String phone = ("FB" + facebookId).substring(0, Math.min(20, 2 + facebookId.length()));
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO Customers(full_name,phone,email) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                        p.setString(1, fullName); p.setString(2, phone); p.setString(3, email); p.executeUpdate();
                        try (ResultSet r = p.getGeneratedKeys()) { r.next(); customerId = r.getInt(1); }
                    }
                }
                int accountId;
                try (PreparedStatement p = c.prepareStatement("INSERT INTO CustomerAccounts(customer_id,email,password_hash,auth_provider,facebook_id) VALUES(?,?,NULL,'FACEBOOK',?)", Statement.RETURN_GENERATED_KEYS)) {
                    p.setInt(1, customerId); p.setString(2, email); p.setString(3, facebookId); p.executeUpdate();
                    try (ResultSet r = p.getGeneratedKeys()) { r.next(); accountId = r.getInt(1); }
                }
                c.commit(); return new CustomerSession(accountId, customerId, fullName, email);
            } catch (Exception e) { c.rollback(); if (e instanceof SQLException se) throw se; throw new SQLException(e); }
            finally { c.setAutoCommit(true); }
        }
    }

    private CustomerSession findSocialAccount(Connection c, String facebookId, String email) throws SQLException {
        String sql = "SELECT a.id,a.customer_id,a.facebook_id,c.full_name FROM CustomerAccounts a JOIN Customers c ON c.id=a.customer_id WHERE (a.facebook_id=? OR a.email=?) AND a.active=1";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, facebookId); p.setString(2, email);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                if (r.getString("facebook_id") == null) try (PreparedStatement update = c.prepareStatement("UPDATE CustomerAccounts SET facebook_id=?,auth_provider='EMAIL_FACEBOOK' WHERE id=?")) { update.setString(1, facebookId); update.setInt(2, r.getInt("id")); update.executeUpdate(); }
                return new CustomerSession(r.getInt("id"), r.getInt("customer_id"), r.getString("full_name"), email);
            }
        }
    }

    private int findCustomerByEmail(Connection c, String email) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT id FROM Customers WHERE email=?")) {
            p.setString(1, email); try (ResultSet r = p.executeQuery()) { return r.next() ? r.getInt(1) : 0; }
        }
    }

    public CustomerSession updateProfile(int accountId, String fullName, String phone, String email, String address) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                int customerId;
                try (PreparedStatement p = c.prepareStatement("SELECT customer_id FROM CustomerAccounts WHERE id=?")) {
                    p.setInt(1, accountId);
                    try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new SQLException("Không tìm thấy tài khoản."); customerId = r.getInt(1); }
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE Customers SET full_name=?,phone=?,email=?,address=? WHERE id=?")) {
                    p.setString(1, fullName); p.setString(2, phone); p.setString(3, email);
                    p.setString(4, address.isBlank() ? null : address); p.setInt(5, customerId); p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE CustomerAccounts SET email=? WHERE id=?")) {
                    p.setString(1, email); p.setInt(2, accountId); p.executeUpdate();
                }
                c.commit(); return new CustomerSession(accountId, customerId, fullName, email);
            } catch (Exception e) {
                c.rollback(); if (e instanceof SQLException se) throw se; throw new SQLException(e);
            } finally { c.setAutoCommit(true); }
        }
    }

    public boolean changePassword(int accountId, String currentPassword, String newPassword) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            String hash;
            try (PreparedStatement p = c.prepareStatement("SELECT password_hash FROM CustomerAccounts WHERE id=? AND active=1")) {
                p.setInt(1, accountId);
                try (ResultSet r = p.executeQuery()) { if (!r.next()) return false; hash = r.getString(1); }
            }
            if (!BCrypt.checkpw(currentPassword, hash)) return false;
            try (PreparedStatement p = c.prepareStatement("UPDATE CustomerAccounts SET password_hash=? WHERE id=?")) {
                p.setString(1, BCrypt.hashpw(newPassword, BCrypt.gensalt(12))); p.setInt(2, accountId); return p.executeUpdate() == 1;
            }
        }
    }
}
