package vn.carstore.model;

import java.math.BigDecimal;

public record CartLine(StoreVehicle vehicle, int quantity) {
    public BigDecimal getLineTotal() {
        return vehicle.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public StoreVehicle getVehicle() { return vehicle; }
    public int getQuantity() { return quantity; }
}
