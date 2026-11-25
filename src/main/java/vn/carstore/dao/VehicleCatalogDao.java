package vn.carstore.dao;

import vn.carstore.config.DatabaseConfig;
import vn.carstore.model.StoreVehicle;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehicleCatalogDao {
    private static final String LIMITED_EXISTS = """
            EXISTS(
                SELECT 1
                FROM PurchaseReceiptItems pri
                JOIN PurchaseReceipts pr ON pr.id = pri.receipt_id
                JOIN Suppliers s ON s.id = pr.supplier_id
                WHERE pri.vehicle_id = v.id AND s.supplier_type = 'INDIVIDUAL'
            )
            """;

    private static final String C = """
            SELECT v.id, b.name brand_name, v.model_name, v.model_year, v.color,
                   v.price, v.quantity, v.condition_type, v.mileage_km,
                   v.image_url, v.description, v.vehicle_category,
                   CAST(CASE WHEN %s THEN 1 ELSE 0 END AS bit) limited
            FROM Vehicles v
            JOIN Brands b ON b.id = v.brand_id
            """.formatted(LIMITED_EXISTS);

    public List<StoreVehicle> search(String q, String condition) throws SQLException {
        return search(q, condition, "", null, null, null, null, "", "newest", "", "");
    }

    public List<StoreVehicle> search(String q, String condition, String brand,
                                     BigDecimal minPrice, BigDecimal maxPrice,
                                     Integer minYear, Integer maxYear,
                                     String source, String sort) throws SQLException {
        return search(q, condition, brand, minPrice, maxPrice, minYear, maxYear,
                source, sort, "", "");
    }

    public List<StoreVehicle> search(String q, String condition, String brand,
                                     BigDecimal minPrice, BigDecimal maxPrice,
                                     Integer minYear, Integer maxYear,
                                     String source, String sort,
                                     String vehicleGroup, String vehicleCategory) throws SQLException {
        String keyword = q == null ? "" : q.trim();
        String type = condition == null ? "" : condition.trim();
        String selectedBrand = brand == null ? "" : brand.trim();
        String selectedSource = source == null ? "" : source.trim();
        String selectedGroup = vehicleGroup == null ? "" : vehicleGroup.trim();
        String selectedCategory = vehicleCategory == null ? "" : vehicleCategory.trim();

        StringBuilder sql = new StringBuilder(C)
                .append(" WHERE v.status='AVAILABLE' AND v.quantity>0 ");
        List<Object> parameters = new ArrayList<>();

        if (!keyword.isBlank()) {
            sql.append(" AND (b.name LIKE ? OR v.model_name LIKE ? OR b.name+' '+v.model_name LIKE ?) ");
            String like = "%" + keyword + "%";
            parameters.add(like);
            parameters.add(like);
            parameters.add(like);
        }
        if (type.matches("NEW|USED")) {
            sql.append(" AND v.condition_type=? ");
            parameters.add(type);
        }
        if (!selectedBrand.isBlank()) {
            sql.append(" AND b.name=? ");
            parameters.add(selectedBrand);
        }
        if (minPrice != null) {
            sql.append(" AND v.price>=? ");
            parameters.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND v.price<=? ");
            parameters.add(maxPrice);
        }
        if (minYear != null) {
            sql.append(" AND v.model_year>=? ");
            parameters.add(minYear);
        }
        if (maxYear != null) {
            sql.append(" AND v.model_year<=? ");
            parameters.add(maxYear);
        }
        if ("INDIVIDUAL".equals(selectedSource)) {
            sql.append(" AND ").append(LIMITED_EXISTS);
        } else if ("COMPANY".equals(selectedSource)) {
            sql.append(" AND NOT ").append(LIMITED_EXISTS);
        }
        if (selectedCategory.matches("CAR_GAS|CAR_ELECTRIC|MOTORCYCLE|MOTORBIKE|ELECTRIC_MOTORBIKE")) {
            sql.append(" AND v.vehicle_category=? ");
            parameters.add(selectedCategory);
        } else if ("FOUR_WHEEL".equals(selectedGroup)) {
            sql.append(" AND v.vehicle_category IN ('CAR_GAS','CAR_ELECTRIC') ");
        } else if ("TWO_WHEEL".equals(selectedGroup)) {
            sql.append(" AND v.vehicle_category IN ('MOTORCYCLE','MOTORBIKE','ELECTRIC_MOTORBIKE') ");
        }

        sql.append(switch (sort == null ? "" : sort) {
            case "price-asc" -> " ORDER BY v.price ASC, v.id DESC";
            case "price-desc" -> " ORDER BY v.price DESC, v.id DESC";
            case "year-desc" -> " ORDER BY v.model_year DESC, v.id DESC";
            default -> " ORDER BY v.id DESC";
        });

        List<StoreVehicle> list = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int index = 0; index < parameters.size(); index++) {
                statement.setObject(index + 1, parameters.get(index));
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) list.add(map(result));
            }
        }
        return list;
    }

    public List<String> suggestions() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = """
                SELECT DISTINCT TOP 24 b.name+' '+v.model_name vehicle_name
                FROM Vehicles v JOIN Brands b ON b.id=v.brand_id
                WHERE v.status='AVAILABLE' AND v.quantity>0
                ORDER BY vehicle_name
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) list.add(result.getString("vehicle_name"));
        }
        return list;
    }

    public List<String> brands() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = """
                SELECT DISTINCT b.name
                FROM Vehicles v JOIN Brands b ON b.id=v.brand_id
                WHERE v.status='AVAILABLE' AND v.quantity>0
                ORDER BY b.name
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) list.add(result.getString(1));
        }
        return list;
    }

    public Optional<StoreVehicle> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     C + " WHERE v.id=? AND v.status='AVAILABLE' AND v.quantity>0")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    private StoreVehicle map(ResultSet result) throws SQLException {
        return new StoreVehicle(
                result.getInt("id"), result.getString("brand_name"),
                result.getString("model_name"), result.getInt("model_year"),
                result.getString("color"), result.getBigDecimal("price"),
                result.getInt("quantity"), result.getString("condition_type"),
                (Integer) result.getObject("mileage_km"), result.getString("image_url"),
                result.getString("description"), result.getBoolean("limited"),
                result.getString("vehicle_category"));
    }
}
