package org.example.models;

import java.io.Serializable;
import java.util.Objects;

public class DocumentItem implements Serializable {
    private String reagentId;
    private String reagentName;
    private double quantity;
    private String unit;

    public DocumentItem() {}

    public DocumentItem(String reagentId, String reagentName, double quantity, String unit) {
        this.reagentId = reagentId;
        this.reagentName = reagentName;
        this.quantity = quantity;
        this.unit = unit;
    }

    // Геттеры и сеттеры
    public String getReagentId() { return reagentId; }
    public void setReagentId(String reagentId) { this.reagentId = reagentId; }

    public String getReagentName() { return reagentName; }
    public void setReagentName(String reagentName) { this.reagentName = reagentName; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentItem that = (DocumentItem) o;
        return Objects.equals(reagentId, that.reagentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reagentId);
    }

    @Override
    public String toString() {
        return reagentName + " - " + quantity + " " + unit;
    }
}