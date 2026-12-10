package vn.carstore.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("smoke")
class PurchasePlanTest {

    private static final BigDecimal TOTAL = new BigDecimal("100000000");

    @Test
    void inst01_rejectsDownPaymentBelowThirtyPercent() {
        SQLException error = assertThrows(SQLException.class, () ->
                PurchasePlan.installment(TOTAL, new BigDecimal("29999999"), 12));

        assertTrue(error.getMessage().contains("tối thiểu 30%"), error::getMessage);
    }

    @Test
    void inst01_acceptsDownPaymentAtThirtyPercent() throws SQLException {
        PurchasePlan plan =
                PurchasePlan.installment(TOTAL, new BigDecimal("30000000"), 12);

        assertEquals("INSTALLMENT", plan.type());
        assertEquals(new BigDecimal("70000000.00"), plan.loanAmount());
    }
}
