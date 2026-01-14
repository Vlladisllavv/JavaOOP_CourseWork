package org.example.models;

import java.time.LocalDate;

public class Consumable extends Reagent {
    private String material;        // Материал (пластик, стекло, бумага)
    private String size;            // Размер/объем
    private boolean disposable;     // Одноразовый

    public Consumable() {
        super();
        setCategory("CONSUMABLE");
    }

    public Consumable(String id, String name, String chemicalFormula,
                      double quantity, String unit, LocalDate arrivalDate,
                      LocalDate expiryDate, String storageLocation,
                      String supplier, double price,
                      String material, String size, boolean disposable) {
        super(id, name, chemicalFormula, quantity, unit, arrivalDate,
                expiryDate, storageLocation, supplier, price, "CONSUMABLE");
        this.material = material;
        this.size = size;
        this.disposable = disposable;
    }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public boolean isDisposable() { return disposable; }
    public void setDisposable(boolean disposable) { this.disposable = disposable; }

    @Override
    public String toString() {
        return super.toString() + " [Расх.] Материал: " + material + ", Размер: " + size;
    }
}