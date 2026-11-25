package vn.carstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record CarPurchaseRequest(
        int id,
        String requestCode,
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
        LocalDateTime preferredInspectionAt,
        String status,
        BigDecimal offeredPrice,
        LocalDateTime inspectionAt,
        String managementNote,
        LocalDateTime createdAt) {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");

    public String createdAtText() {
        return createdAt == null ? "" : createdAt.format(DATE_TIME);
    }

    public String preferredInspectionText() {
        return preferredInspectionAt == null ? "Chưa chọn"
                : preferredInspectionAt.format(DATE_TIME);
    }

    public String inspectionText() {
        return inspectionAt == null ? "Showroom chưa xác nhận"
                : inspectionAt.format(DATE_TIME);
    }

    public String statusLabel() {
        return switch (status) {
            case "SUBMITTED" -> "Đã gửi";
            case "CONTACTED" -> "Đang liên hệ";
            case "APPRAISED" -> "Đã định giá";
            case "ACCEPTED" -> "Đã chấp nhận mua";
            case "REJECTED" -> "Từ chối thu mua";
            case "CANCELLED" -> "Đã hủy";
            default -> status;
        };
    }

    public boolean cancellable() {
        return "SUBMITTED".equals(status)
                || "CONTACTED".equals(status)
                || "APPRAISED".equals(status);
    }
}
