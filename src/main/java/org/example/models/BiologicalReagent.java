package org.example.models;

import java.time.LocalDate;

public class BiologicalReagent extends Reagent {
    private String organismSource;   // Источник (бактерия, вирус, клетки)
    private String storageTemperature; // "-20°C", "4°C", "комнатная"
    private boolean sterile;          // Стерильность

    public BiologicalReagent() {
        super();
        setCategory("BIOLOGICAL");
    }

    public BiologicalReagent(String id, String name, String chemicalFormula,
                             double quantity, String unit, LocalDate arrivalDate,
                             LocalDate expiryDate, String storageLocation,
                             String supplier, double price,
                             String organismSource, String storageTemperature, boolean sterile) {
        super(id, name, chemicalFormula, quantity, unit, arrivalDate,
                expiryDate, storageLocation, supplier, price, "BIOLOGICAL");
        this.organismSource = organismSource;
        this.storageTemperature = storageTemperature;
        this.sterile = sterile;
    }

    public String getOrganismSource() { return organismSource; }
    public void setOrganismSource(String organismSource) { this.organismSource = organismSource; }

    public String getStorageTemperature() { return storageTemperature; }
    public void setStorageTemperature(String storageTemperature) { this.storageTemperature = storageTemperature; }

    public boolean isSterile() { return sterile; }
    public void setSterile(boolean sterile) { this.sterile = sterile; }

    @Override
    public String toString() {
        return super.toString() + " [Био.] Источник: " + organismSource + ", Темп.: " + storageTemperature;
    }
}