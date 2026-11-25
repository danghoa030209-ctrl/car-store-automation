package vn.carstore.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Set;

public record PurchasePlan(String type, BigDecimal downPayment, int months,
                           BigDecimal interestRate, BigDecimal loanAmount,
                           BigDecimal monthlyPayment) {
    private static final BigDecimal MINIMUM_RATE = new BigDecimal("0.30");
    private static final BigDecimal DEFAULT_INTEREST = new BigDecimal("8.50");
    private static final Set<Integer> TERMS = Set.of(12, 24, 36, 48, 60);

    public static PurchasePlan fullPayment() {
        return new PurchasePlan("FULL_PAYMENT", null, 0, null, null, null);
    }

    public static PurchasePlan installment(BigDecimal total, BigDecimal downPayment, int months) throws SQLException {
        BigDecimal minimum = total.multiply(MINIMUM_RATE).setScale(0, RoundingMode.CEILING);
        if (!TERMS.contains(months)) throw new SQLException("Kỳ hạn trả góp không hợp lệ.");
        if (downPayment == null || downPayment.compareTo(minimum) < 0)
            throw new SQLException("Số tiền trả trước phải đạt tối thiểu 30% giá trị đơn hàng (" + minimum.toPlainString() + " VNĐ).");
        if (downPayment.compareTo(total) >= 0) throw new SQLException("Tiền trả trước phải nhỏ hơn tổng giá trị đơn hàng.");
        BigDecimal loan = total.subtract(downPayment);
        double monthlyRate = DEFAULT_INTEREST.doubleValue() / 100d / 12d;
        double factor = Math.pow(1d + monthlyRate, months);
        BigDecimal monthly = BigDecimal.valueOf(loan.doubleValue() * monthlyRate * factor / (factor - 1d)).setScale(0, RoundingMode.HALF_UP);
        return new PurchasePlan("INSTALLMENT", downPayment.setScale(2), months, DEFAULT_INTEREST, loan.setScale(2), monthly);
    }
}
