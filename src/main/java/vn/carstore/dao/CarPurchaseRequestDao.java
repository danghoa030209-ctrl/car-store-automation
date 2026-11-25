package vn.carstore.dao;

import vn.carstore.config.DatabaseConfig;
import vn.carstore.model.CarPurchaseRequest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class CarPurchaseRequestDao {
    public String create(
            int customerId,
            String brandName,
            String modelName,
            int modelYear,
            String licensePlate,
            String color,
            int mileageKm,
            String conditionDescription,
            BigDecimal expectedPrice,
            String imageUrl,
            String contactPhone,
            String inspectionAddress,
            LocalDateTime preferredInspectionAt) throws SQLException {
        validate(brandName, modelName, modelYear, color, mileageKm,
                conditionDescription, expectedPrice, contactPhone, inspectionAddress);
        if (preferredInspectionAt != null
                && preferredInspectionAt.isBefore(LocalDateTime.now())) {
            throw new SQLException("Thời gian kiểm định mong muốn phải ở tương lai.");
        }
        String code = "THUMUA" + System.currentTimeMillis();
        String sql = """
                INSERT INTO CarPurchaseRequests
                (request_code,customer_id,brand_name,model_name,model_year,license_plate,
                 color,mileage_km,condition_description,expected_price,image_url,
                 contact_phone,inspection_address,preferred_inspection_at)
                VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setInt(2, customerId);
            statement.setString(3, brandName.trim());
            statement.setString(4, modelName.trim());
            statement.setInt(5, modelYear);
            statement.setString(6, blank(licensePlate) == null
                    ? null : licensePlate.trim().toUpperCase());
            statement.setString(7, color.trim());
            statement.setInt(8, mileageKm);
            statement.setString(9, conditionDescription.trim());
            statement.setBigDecimal(10, expectedPrice);
            statement.setString(11, blank(imageUrl));
            statement.setString(12, contactPhone.trim());
            statement.setString(13, inspectionAddress.trim());
            if (preferredInspectionAt == null) statement.setNull(14, Types.TIMESTAMP);
            else statement.setTimestamp(14, Timestamp.valueOf(preferredInspectionAt));
            statement.executeUpdate();
            return code;
        }
    }

    public List<CarPurchaseRequest> findByCustomer(int customerId) throws SQLException {
        String sql = """
                SELECT id,request_code,brand_name,model_name,model_year,license_plate,color,
                       mileage_km,condition_description,expected_price,image_url,
                       contact_phone,inspection_address,preferred_inspection_at,status,
                       offered_price,inspection_at,management_note,created_at
                FROM CarPurchaseRequests
                WHERE customer_id=?
                ORDER BY id DESC
                """;
        List<CarPurchaseRequest> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) result.add(map(rows));
            }
        }
        return result;
    }

    public void cancel(int customerId, int requestId) throws SQLException {
        String sql = """
                UPDATE CarPurchaseRequests
                SET status='CANCELLED',updated_at=SYSDATETIME()
                WHERE id=? AND customer_id=?
                  AND status IN ('SUBMITTED','CONTACTED','APPRAISED')
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requestId);
            statement.setInt(2, customerId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Yêu cầu này không còn có thể hủy.");
            }
        }
    }

    public void respondToOffer(int customerId, int requestId, boolean accepted)
            throws SQLException {
        String sql = """
                UPDATE CarPurchaseRequests
                SET status=?,updated_at=SYSDATETIME()
                WHERE id=? AND customer_id=? AND status='APPRAISED'
                  AND offered_price IS NOT NULL
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accepted ? "ACCEPTED" : "REJECTED");
            statement.setInt(2, requestId);
            statement.setInt(3, customerId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Báo giá không còn ở trạng thái chờ bạn phản hồi.");
            }
        }
    }

    private CarPurchaseRequest map(ResultSet row) throws SQLException {
        Timestamp preferred = row.getTimestamp("preferred_inspection_at");
        Timestamp inspection = row.getTimestamp("inspection_at");
        Timestamp created = row.getTimestamp("created_at");
        return new CarPurchaseRequest(
                row.getInt("id"),
                row.getString("request_code"),
                row.getString("brand_name"),
                row.getString("model_name"),
                row.getInt("model_year"),
                row.getString("license_plate"),
                row.getString("color"),
                row.getInt("mileage_km"),
                row.getString("condition_description"),
                row.getBigDecimal("expected_price"),
                row.getString("image_url"),
                row.getString("contact_phone"),
                row.getString("inspection_address"),
                preferred == null ? null : preferred.toLocalDateTime(),
                row.getString("status"),
                row.getBigDecimal("offered_price"),
                inspection == null ? null : inspection.toLocalDateTime(),
                row.getString("management_note"),
                created == null ? null : created.toLocalDateTime());
    }

    private void validate(
            String brandName,
            String modelName,
            int modelYear,
            String color,
            int mileageKm,
            String conditionDescription,
            BigDecimal expectedPrice,
            String contactPhone,
            String inspectionAddress) throws SQLException {
        int maximumYear = Year.now().getValue() + 1;
        if (blank(brandName) == null || blank(modelName) == null
                || blank(color) == null || blank(conditionDescription) == null
                || blank(contactPhone) == null || blank(inspectionAddress) == null) {
            throw new SQLException("Vui lòng nhập đầy đủ thông tin bắt buộc.");
        }
        if (modelYear < 1900 || modelYear > maximumYear) {
            throw new SQLException("Đời xe không hợp lệ.");
        }
        if (mileageKm < 0) throw new SQLException("Số kilomet không được âm.");
        if (expectedPrice == null || expectedPrice.signum() <= 0) {
            throw new SQLException("Giá mong muốn phải lớn hơn 0.");
        }
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
