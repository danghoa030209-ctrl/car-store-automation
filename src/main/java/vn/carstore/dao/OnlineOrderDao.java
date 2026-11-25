package vn.carstore.dao;

import vn.carstore.config.DatabaseConfig;
import vn.carstore.model.StoreOrder;
import vn.carstore.model.PurchasePlan;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class OnlineOrderDao {
    public String create(int customerId, int vehicleId, int quantity, String note) throws SQLException {
        return create(customerId, Map.of(vehicleId, quantity), note);
    }

    public String create(int customerId, Map<Integer, Integer> items, String note) throws SQLException {
        return create(customerId, items, note, "FULL_PAYMENT", null, 0);
    }

    public String create(int customerId, Map<Integer, Integer> items, String note, String purchaseType,
                         BigDecimal requestedDownPayment, int requestedMonths) throws SQLException {
        return create(customerId,items,note,purchaseType,requestedDownPayment,requestedMonths,null,null);
    }

    public String create(int customerId, Map<Integer, Integer> items, String note, String purchaseType,
                         BigDecimal requestedDownPayment, int requestedMonths, LocalDateTime deliveryAt,
                         String deliveryAddress) throws SQLException {
        if (items.isEmpty()) throw new SQLException("Giỏ hàng đang trống.");
        if(deliveryAt==null||deliveryAt.isBefore(LocalDateTime.now().plusHours(2)))throw new SQLException("Thời gian giao xe phải sau hiện tại ít nhất 2 giờ.");
        if(deliveryAddress==null||deliveryAddress.isBlank()||deliveryAddress.trim().length()>255)throw new SQLException("Vui lòng nhập địa chỉ giao xe hợp lệ.");
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                Map<Integer, BigDecimal> prices = new LinkedHashMap<>();
                BigDecimal total = BigDecimal.ZERO;
                for (var item : items.entrySet()) {
                    if (item.getValue() < 1) throw new SQLException("Số lượng xe không hợp lệ.");
                    try (PreparedStatement p = c.prepareStatement("SELECT price,quantity FROM Vehicles WITH(UPDLOCK,ROWLOCK) WHERE id=? AND status='AVAILABLE'")) {
                        p.setInt(1, item.getKey());
                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next()) throw new SQLException("Có xe trong giỏ không còn sẵn sàng.");
                            if (r.getInt("quantity") < item.getValue()) throw new SQLException("Số lượng trong kho không đủ.");
                            BigDecimal price = r.getBigDecimal("price"); prices.put(item.getKey(), price);
                            total = total.add(price.multiply(BigDecimal.valueOf(item.getValue())));
                        }
                    }
                }
                PurchasePlan plan = "INSTALLMENT".equals(purchaseType)
                        ? PurchasePlan.installment(total, requestedDownPayment, requestedMonths)
                        : PurchasePlan.fullPayment();
                boolean financeColumns = hasColumn(c, "Orders", "purchase_type");
                boolean deliveryColumns=hasColumn(c,"Orders","delivery_scheduled_at");
                if(!deliveryColumns)throw new SQLException("Lịch giao xe cần chạy database/16-add-payment-verification-delivery.sql trước.");
                if ("INSTALLMENT".equals(plan.type()) && !financeColumns)
                    throw new SQLException("Chức năng trả góp cần chạy database/13-add-installments-facebook-login.sql trước.");
                String code = "WEBORD" + System.currentTimeMillis();
                int orderId;
                String insertSql = financeColumns
                        ? "INSERT INTO Orders(order_code,customer_id,user_id,status,total_amount,note,order_source,purchase_type,down_payment,loan_amount,installment_months,annual_interest_rate,estimated_monthly_payment,delivery_scheduled_at,delivery_address) VALUES(?, ?, NULL, 'NEW', ?, ?, 'WEB',?,?,?,?,?,?,?,?)"
                        : "INSERT INTO Orders(order_code,customer_id,user_id,status,total_amount,note,order_source,delivery_scheduled_at,delivery_address) VALUES(?, ?, NULL, 'NEW', ?, ?, 'WEB',?,?)";
                try (PreparedStatement p = c.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1, code); p.setInt(2, customerId); p.setBigDecimal(3, total);
                    p.setString(4, note == null || note.isBlank() ? null : note.trim());
                    if (financeColumns) {
                        p.setString(5, plan.type());
                        if (plan.downPayment() == null) p.setNull(6, Types.DECIMAL); else p.setBigDecimal(6, plan.downPayment());
                        if (plan.loanAmount() == null) p.setNull(7, Types.DECIMAL); else p.setBigDecimal(7, plan.loanAmount());
                        if (plan.months() == 0) p.setNull(8, Types.INTEGER); else p.setInt(8, plan.months());
                        if (plan.interestRate() == null) p.setNull(9, Types.DECIMAL); else p.setBigDecimal(9, plan.interestRate());
                        if (plan.monthlyPayment() == null) p.setNull(10, Types.DECIMAL); else p.setBigDecimal(10, plan.monthlyPayment());
                        p.setTimestamp(11,Timestamp.valueOf(deliveryAt));p.setString(12,deliveryAddress.trim());
                    }else{
                        p.setTimestamp(5,Timestamp.valueOf(deliveryAt));p.setString(6,deliveryAddress.trim());
                    }
                    p.executeUpdate();
                    try (ResultSet r = p.getGeneratedKeys()) { r.next(); orderId = r.getInt(1); }
                }
                for (var item : items.entrySet()) {
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO OrderItems(order_id,vehicle_id,quantity,unit_price) VALUES(?,?,?,?)")) {
                        p.setInt(1, orderId); p.setInt(2, item.getKey()); p.setInt(3, item.getValue()); p.setBigDecimal(4, prices.get(item.getKey())); p.executeUpdate();
                    }
                    try (PreparedStatement p = c.prepareStatement("UPDATE Vehicles SET quantity=quantity-?,status=CASE WHEN quantity-?=0 THEN 'OUT_OF_STOCK' ELSE status END WHERE id=?")) {
                        p.setInt(1, item.getValue()); p.setInt(2, item.getValue()); p.setInt(3, item.getKey()); p.executeUpdate();
                    }
                }
                c.commit(); return code;
            } catch (Exception e) {
                c.rollback(); if (e instanceof SQLException se) throw se; throw new SQLException(e);
            } finally { c.setAutoCommit(true); }
        }
    }

    public List<StoreOrder> findByCustomer(int customerId) throws SQLException {
        List<StoreOrder> list = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection()) {
            boolean installments = hasColumn(c,"Orders","purchase_type");
            boolean delivery=hasColumn(c,"Orders","delivery_scheduled_at");
            boolean verification=hasColumn(c,"Payments","verification_status");
            String financeSelect=installments?",o.purchase_type,o.down_payment,o.installment_months,o.estimated_monthly_payment":"";
            String financeGroup=installments?",o.purchase_type,o.down_payment,o.installment_months,o.estimated_monthly_payment":"";
            String deliverySelect=delivery?",o.delivery_scheduled_at,o.delivery_address,o.delivery_status":"",deliveryGroup=delivery?",o.delivery_scheduled_at,o.delivery_address,o.delivery_status":"";
            String requestSelect=verification?",(SELECT TOP 1 p.verification_status FROM Payments p WHERE p.order_id=o.id ORDER BY p.id DESC) latest_payment_request":"";
            String sql="SELECT o.order_code,STRING_AGG(b.name+' '+v.model_name,N', ') vehicle_name,SUM(i.quantity) quantity,o.total_amount,o.status,o.paid_amount,o.payment_status,o.created_at"+financeSelect+deliverySelect+requestSelect+" FROM Orders o JOIN OrderItems i ON i.order_id=o.id JOIN Vehicles v ON v.id=i.vehicle_id JOIN Brands b ON b.id=v.brand_id WHERE o.customer_id=? GROUP BY o.id,o.order_code,o.total_amount,o.status,o.paid_amount,o.payment_status,o.created_at"+financeGroup+deliveryGroup+" ORDER BY o.id DESC";
            try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, customerId);
            try (ResultSet r = p.executeQuery()) {
                while(r.next()){Timestamp dt=delivery?r.getTimestamp("delivery_scheduled_at"):null;list.add(new StoreOrder(r.getString("order_code"),r.getString("vehicle_name"),r.getInt("quantity"),r.getBigDecimal("total_amount"),r.getString("status"),r.getBigDecimal("paid_amount"),r.getString("payment_status"),r.getTimestamp("created_at").toLocalDateTime(),installments?r.getString("purchase_type"):"FULL_PAYMENT",installments?r.getBigDecimal("down_payment"):null,installments?(Integer)r.getObject("installment_months"):null,installments?r.getBigDecimal("estimated_monthly_payment"):null,dt==null?null:dt.toLocalDateTime(),delivery?r.getString("delivery_address"):null,delivery?r.getString("delivery_status"):null,verification?r.getString("latest_payment_request"):null));}
            }
            }
        }
        return list;
    }

    private boolean hasColumn(Connection c,String table,String column)throws SQLException{try(PreparedStatement p=c.prepareStatement("SELECT COL_LENGTH(?,?)")){p.setString(1,table);p.setString(2,column);try(ResultSet r=p.executeQuery()){return r.next()&&r.getObject(1)!=null;}}}

    public void cancel(int customerId, String orderCode) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement p = c.prepareStatement("SELECT id FROM Orders WITH(UPDLOCK) WHERE customer_id=? AND order_code=? AND status='NEW' AND paid_amount=0")) {
                    p.setInt(1, customerId); p.setString(2, orderCode);
                    try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new SQLException("Chỉ có thể hủy đơn mới và chưa thanh toán."); orderId = r.getInt(1); }
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE v SET v.quantity=v.quantity+i.quantity,v.status=CASE WHEN v.status='OUT_OF_STOCK' THEN 'AVAILABLE' ELSE v.status END FROM Vehicles v JOIN OrderItems i ON i.vehicle_id=v.id WHERE i.order_id=?")) {
                    p.setInt(1, orderId); p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE Orders SET status='CANCELLED',updated_at=SYSDATETIME() WHERE id=?")) {
                    p.setInt(1, orderId); p.executeUpdate();
                }
                c.commit();
            } catch (Exception e) { c.rollback(); if (e instanceof SQLException se) throw se; throw new SQLException(e); }
            finally { c.setAutoCommit(true); }
        }
    }

    public String pay(int customerId,int accountId,String orderCode,BigDecimal amount,String method,String reference)throws SQLException{
        if(amount.signum()<=0||!Set.of("BANK_TRANSFER","CARD","CASH").contains(method))throw new SQLException("Thông tin thanh toán không hợp lệ.");
        if("BANK_TRANSFER".equals(method)&&(reference==null||reference.isBlank()))throw new SQLException("Vui lòng nhập mã giao dịch chuyển khoản.");
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                int orderId; BigDecimal remaining;
                try (PreparedStatement p = c.prepareStatement("SELECT id,total_amount-paid_amount remaining FROM Orders WITH(UPDLOCK) WHERE customer_id=? AND order_code=? AND status<>'CANCELLED'")) {
                    p.setInt(1, customerId); p.setString(2, orderCode);
                    try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new SQLException("Đơn hàng không tồn tại hoặc đã hủy."); orderId=r.getInt("id"); remaining=r.getBigDecimal("remaining"); }
                }
                if (amount.compareTo(remaining) > 0) throw new SQLException("Số tiền vượt quá số tiền còn lại.");
                String code = "WEBPAY" + System.currentTimeMillis();
                try(PreparedStatement check=c.prepareStatement("SELECT 1 FROM Payments WHERE order_id=? AND verification_status='REQUESTED'")){check.setInt(1,orderId);try(ResultSet r=check.executeQuery()){if(r.next())throw new SQLException("Đơn hàng đang có một yêu cầu thanh toán chờ xác nhận.");}}
                try (PreparedStatement p = c.prepareStatement("INSERT INTO Payments(payment_code,order_id,user_id,customer_account_id,amount,payment_method,note,payment_source,verification_status,transaction_reference) VALUES(?,?,NULL,?,?,?,?,'WEB','REQUESTED',?)")) {
                    p.setString(1,code);p.setInt(2,orderId);p.setInt(3,accountId);p.setBigDecimal(4,amount);p.setString(5,method);p.setString(6,"Khách gửi yêu cầu xác minh thanh toán");p.setString(7,reference==null||reference.isBlank()?null:reference.trim());p.executeUpdate();
                }
                c.commit(); return code;
            } catch (Exception e) { c.rollback(); if (e instanceof SQLException se) throw se; throw new SQLException(e); }
            finally { c.setAutoCommit(true); }
        }
    }
}
