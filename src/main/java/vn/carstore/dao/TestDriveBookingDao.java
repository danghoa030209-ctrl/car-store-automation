package vn.carstore.dao;

import vn.carstore.config.DatabaseConfig;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import vn.carstore.model.StoreAppointment;

public class TestDriveBookingDao {
    public String create(int vehicleId, String fullName, String phone, String email,
                         LocalDateTime scheduledAt, String note) throws SQLException {
        if (scheduledAt.isBefore(LocalDateTime.now())) throw new SQLException("Thời gian lái thử phải ở tương lai.");
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int customerId = findCustomer(connection, phone);
                if (customerId == 0) customerId = createCustomer(connection, fullName, phone, email);
                ensureVehicleAvailable(connection, vehicleId);
                String code = "WEB" + System.currentTimeMillis();
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO TestDriveAppointments(appointment_code,customer_id,vehicle_id,scheduled_at,note) VALUES(?,?,?,?,?)")) {
                    statement.setString(1, code); statement.setInt(2, customerId); statement.setInt(3, vehicleId);
                    statement.setTimestamp(4, Timestamp.valueOf(scheduledAt));
                    statement.setString(5, note.isBlank() ? null : note); statement.executeUpdate();
                }
                connection.commit(); return code;
            } catch (Exception e) {
                connection.rollback();
                if (e instanceof SQLException sql) throw sql;
                throw new SQLException(e);
            } finally { connection.setAutoCommit(true); }
        }
    }

    private int findCustomer(Connection c, String phone) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT id FROM Customers WITH(UPDLOCK) WHERE phone=?")) {
            p.setString(1, phone); try (ResultSet r = p.executeQuery()) { return r.next() ? r.getInt(1) : 0; }
        }
    }
    private int createCustomer(Connection c, String name, String phone, String email) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO Customers(full_name,phone,email) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, name); p.setString(2, phone); p.setString(3, email.isBlank() ? null : email); p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { r.next(); return r.getInt(1); }
        }
    }
    private void ensureVehicleAvailable(Connection c, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT id FROM Vehicles WHERE id=? AND status='AVAILABLE' AND quantity>0")) {
            p.setInt(1, id); try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new SQLException("Xe không còn sẵn sàng để đặt lịch."); }
        }
    }

    public List<StoreAppointment> findByCustomer(int customerId) throws SQLException {
        String sql = "SELECT a.appointment_code,b.name+' '+v.model_name vehicle_name,a.scheduled_at,a.status,a.note FROM TestDriveAppointments a JOIN Vehicles v ON v.id=a.vehicle_id JOIN Brands b ON b.id=v.brand_id WHERE a.customer_id=? ORDER BY a.scheduled_at DESC";
        List<StoreAppointment> list = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, customerId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(new StoreAppointment(r.getString("appointment_code"), r.getString("vehicle_name"), r.getTimestamp("scheduled_at").toLocalDateTime(), r.getString("status"), r.getString("note")));
            }
        }
        return list;
    }

    public void cancel(int customerId, String code) throws SQLException {
        String sql = "UPDATE TestDriveAppointments SET status='CANCELLED',updated_at=SYSDATETIME() WHERE customer_id=? AND appointment_code=? AND status='PENDING'";
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, customerId); p.setString(2, code);
            if (p.executeUpdate() != 1) throw new SQLException("Chỉ có thể hủy lịch đang chờ xác nhận.");
        }
    }
}
