package vn.carstore.dao;

import vn.carstore.config.DatabaseConfig;
import vn.carstore.model.CustomerInvoice;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerInvoiceDao {
    public Optional<CustomerInvoice> find(int customerId, String orderCode) throws SQLException {
        String orderSql = """
                SELECT o.id,o.order_code,c.full_name,c.phone,c.email,c.address,o.created_at,
                       o.status,o.total_amount,o.paid_amount,o.payment_status,
                       COALESCE(o.purchase_type,'FULL_PAYMENT') purchase_type
                FROM Orders o
                JOIN Customers c ON c.id=o.customer_id
                WHERE o.customer_id=? AND o.order_code=?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(orderSql)) {
            statement.setInt(1, customerId);
            statement.setString(2, orderCode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                int orderId = result.getInt("id");
                List<CustomerInvoice.Item> items = findItems(connection, orderId);
                List<CustomerInvoice.Payment> payments = findPayments(connection, orderId);
                return Optional.of(new CustomerInvoice(
                        result.getString("order_code"),
                        result.getString("full_name"),
                        result.getString("phone"),
                        result.getString("email"),
                        result.getString("address"),
                        result.getTimestamp("created_at").toLocalDateTime(),
                        result.getString("status"),
                        result.getBigDecimal("total_amount"),
                        result.getBigDecimal("paid_amount"),
                        result.getString("payment_status"),
                        result.getString("purchase_type"),
                        items,
                        payments));
            }
        }
    }

    private List<CustomerInvoice.Item> findItems(Connection connection, int orderId)
            throws SQLException {
        String sql = """
                SELECT b.name+' '+v.model_name vehicle_name,i.quantity,i.unit_price,
                       i.quantity*i.unit_price line_total
                FROM OrderItems i
                JOIN Vehicles v ON v.id=i.vehicle_id
                JOIN Brands b ON b.id=v.brand_id
                WHERE i.order_id=?
                ORDER BY i.id
                """;
        List<CustomerInvoice.Item> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(new CustomerInvoice.Item(
                            result.getString("vehicle_name"),
                            result.getInt("quantity"),
                            result.getBigDecimal("unit_price"),
                            result.getBigDecimal("line_total")));
                }
            }
        }
        return items;
    }

    private List<CustomerInvoice.Payment> findPayments(Connection connection, int orderId)
            throws SQLException {
        String sql = """
                SELECT payment_code,amount,payment_method,
                       COALESCE(confirmed_at,paid_at) paid_at,transaction_reference
                FROM Payments
                WHERE order_id=? AND verification_status='CONFIRMED'
                ORDER BY paid_at
                """;
        List<CustomerInvoice.Payment> payments = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    payments.add(new CustomerInvoice.Payment(
                            result.getString("payment_code"),
                            result.getBigDecimal("amount"),
                            result.getString("payment_method"),
                            result.getTimestamp("paid_at").toLocalDateTime(),
                            result.getString("transaction_reference")));
                }
            }
        }
        return payments;
    }
}
