package vn.carstore.model;

import java.math.BigDecimal;

public class StoreVehicle {
    private final int id;
    private final String brandName;
    private final String modelName;
    private final int modelYear;
    private final String color;
    private final BigDecimal price;
    private final int quantity;
    private final String conditionType;
    private final Integer mileageKm;
    private final String imageUrl;
    private final String description;
    private final boolean limited;
    private final String vehicleCategory;

    public StoreVehicle(int id, String brandName, String modelName, int modelYear,
                        String color, BigDecimal price, int quantity,
                        String conditionType, Integer mileageKm, String imageUrl, String description,
                        boolean limited, String vehicleCategory) {
        this.id = id;
        this.brandName = brandName;
        this.modelName = modelName;
        this.modelYear = modelYear;
        this.color = color;
        this.price = price;
        this.quantity = quantity;
        this.conditionType = conditionType;
        this.mileageKm = mileageKm;
        this.imageUrl = imageUrl;
        this.description = description;
        this.limited = limited;
        this.vehicleCategory = vehicleCategory;
    }

    public int getId() { return id; }
    public String getBrandName() { return brandName; }
    public String getModelName() { return modelName; }
    public int getModelYear() { return modelYear; }
    public String getColor() { return color; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getConditionType() { return conditionType; }
    public Integer getMileageKm() { return mileageKm; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
    public boolean isLimited() { return limited; }
    public String getVehicleCategory() { return vehicleCategory; }
    public String getVehicleGroup() {
        return vehicleCategory != null && vehicleCategory.startsWith("CAR_")
                ? "FOUR_WHEEL" : "TWO_WHEEL";
    }
    public String getVehicleCategoryLabel() {
        return switch (vehicleCategory == null ? "CAR_GAS" : vehicleCategory) {
            case "CAR_ELECTRIC" -> "Ô tô điện";
            case "MOTORCYCLE" -> "Mô tô";
            case "MOTORBIKE" -> "Xe máy";
            case "ELECTRIC_MOTORBIKE" -> "Xe máy điện";
            default -> "Ô tô xăng";
        };
    }
}
