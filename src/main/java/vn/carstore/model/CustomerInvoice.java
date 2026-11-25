package vn.carstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CustomerInvoice(
        String orderCode,
        String customerName,
        String phone,
        String email,
        String address,
        LocalDateTime createdAt,
        String orderStatus,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        String paymentStatus,
        String purchaseType,
        List<Item> items,
        List<Payment> payments) {

    public BigDecimal remainingAmount() {
        return totalAmount.subtract(paidAmount);
    }

    public record Item(
            String vehicleName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {}

    public record Payment(
            String paymentCode,
            BigDecimal amount,
            String method,
            LocalDateTime paidAt,
            String reference) {}
}
