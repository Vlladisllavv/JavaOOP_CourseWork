package org.example.models;

import java.time.LocalDate;

public class ChemicalReagent extends Reagent {
    private double concentration; // в %
    private String purity;        // "чда", "хч", "осч"
    private String hazardClass;   // "1", "2", "3", "4"

    public ChemicalReagent() {
        super();
        setCategory("CHEMICAL");
    }

    public ChemicalReagent(String id, String name, String chemicalFormula,
                           double quantity, String unit, LocalDate arrivalDate,
                           LocalDate expiryDate, String storageLocation,
                           String supplier, double price,
                           double concentration, String purity, String hazardClass) {
        super(id, name, chemicalFormula, quantity, unit, arrivalDate,
                expiryDate, storageLocation, supplier, price, "CHEMICAL");
        this.concentration = concentration;
        this.purity = purity;
        this.hazardClass = hazardClass;
    }

    public double getConcentration() { return concentration; }
    public void setConcentration(double concentration) { this.concentration = concentration; }

    public String getPurity() { return purity; }
    public void setPurity(String purity) { this.purity = purity; }

    public String getHazardClass() { return hazardClass; }
    public void setHazardClass(String hazardClass) { this.hazardClass = hazardClass; }

    @Override
    public String toString() {
        return super.toString() + " [Хим.] Конц.: " + concentration + "%, Чистота: " + purity;
    }
}