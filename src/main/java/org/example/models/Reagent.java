package org.example.models;

import javafx.beans.property.*;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class Reagent implements Serializable {
    // Стандартные поля
    private String id;
    private String name;
    private String chemicalFormula;
    private double quantity;
    private String unit;
    private LocalDate arrivalDate;
    private LocalDate expiryDate;
    private String storageLocation;
    private String supplier;
    private double price;
    private String category; // "CHEMICAL", "BIOLOGICAL", "CONSUMABLE"

    // JavaFX Properties для работы с TableView
    private transient StringProperty idProperty = new SimpleStringProperty();
    private transient StringProperty nameProperty = new SimpleStringProperty();
    private transient StringProperty chemicalFormulaProperty = new SimpleStringProperty();
    private transient DoubleProperty quantityProperty = new SimpleDoubleProperty();
    private transient StringProperty unitProperty = new SimpleStringProperty();
    private transient ObjectProperty<LocalDate> arrivalDateProperty = new SimpleObjectProperty<>();
    private transient ObjectProperty<LocalDate> expiryDateProperty = new SimpleObjectProperty<>();
    private transient StringProperty storageLocationProperty = new SimpleStringProperty();
    private transient StringProperty supplierProperty = new SimpleStringProperty();
    private transient DoubleProperty priceProperty = new SimpleDoubleProperty();
    private transient StringProperty categoryProperty = new SimpleStringProperty();

    public Reagent() {
        // Инициализация свойств
        initProperties();
    }

    public Reagent(String id, String name, String chemicalFormula,
                   double quantity, String unit, LocalDate arrivalDate,
                   LocalDate expiryDate, String storageLocation,
                   String supplier, double price, String category) {
        this.id = id;
        this.name = name;
        this.chemicalFormula = chemicalFormula;
        this.quantity = quantity;
        this.unit = unit;
        this.arrivalDate = arrivalDate;
        this.expiryDate = expiryDate;
        this.storageLocation = storageLocation;
        this.supplier = supplier;
        this.price = price;
        this.category = category;

        // Инициализация свойств
        initProperties();
    }

    private void initProperties() {
        if (idProperty == null) idProperty = new SimpleStringProperty();
        if (nameProperty == null) nameProperty = new SimpleStringProperty();
        if (chemicalFormulaProperty == null) chemicalFormulaProperty = new SimpleStringProperty();
        if (quantityProperty == null) quantityProperty = new SimpleDoubleProperty();
        if (unitProperty == null) unitProperty = new SimpleStringProperty();
        if (arrivalDateProperty == null) arrivalDateProperty = new SimpleObjectProperty<>();
        if (expiryDateProperty == null) expiryDateProperty = new SimpleObjectProperty<>();
        if (storageLocationProperty == null) storageLocationProperty = new SimpleStringProperty();
        if (supplierProperty == null) supplierProperty = new SimpleStringProperty();
        if (priceProperty == null) priceProperty = new SimpleDoubleProperty();
        if (categoryProperty == null) categoryProperty = new SimpleStringProperty();

        // Синхронизация значений
        syncProperties();
    }

    private void syncProperties() {
        idProperty.set(id);
        nameProperty.set(name);
        chemicalFormulaProperty.set(chemicalFormula);
        quantityProperty.set(quantity);
        unitProperty.set(unit);
        arrivalDateProperty.set(arrivalDate);
        expiryDateProperty.set(expiryDate);
        storageLocationProperty.set(storageLocation);
        supplierProperty.set(supplier);
        priceProperty.set(price);
        categoryProperty.set(category);
    }

    // Геттеры и сеттеры для стандартных полей
    public String getId() { return id; }
    public void setId(String id) {
        this.id = id;
        if (idProperty != null) idProperty.set(id);
    }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        if (nameProperty != null) nameProperty.set(name);
    }

    public String getChemicalFormula() { return chemicalFormula; }
    public void setChemicalFormula(String chemicalFormula) {
        this.chemicalFormula = chemicalFormula;
        if (chemicalFormulaProperty != null) chemicalFormulaProperty.set(chemicalFormula);
    }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) {
        this.quantity = quantity;
        if (quantityProperty != null) quantityProperty.set(quantity);
    }

    public String getUnit() { return unit; }
    public void setUnit(String unit) {
        this.unit = unit;
        if (unitProperty != null) unitProperty.set(unit);
    }

    public LocalDate getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
        if (arrivalDateProperty != null) arrivalDateProperty.set(arrivalDate);
    }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
        if (expiryDateProperty != null) expiryDateProperty.set(expiryDate);
    }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
        if (storageLocationProperty != null) storageLocationProperty.set(storageLocation);
    }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) {
        this.supplier = supplier;
        if (supplierProperty != null) supplierProperty.set(supplier);
    }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        this.price = price;
        if (priceProperty != null) priceProperty.set(price);
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
        if (categoryProperty != null) categoryProperty.set(category);
    }

    // JavaFX Property геттеры
    public StringProperty idProperty() {
        initProperties();
        return idProperty;
    }

    public StringProperty nameProperty() {
        initProperties();
        return nameProperty;
    }

    public StringProperty chemicalFormulaProperty() {
        initProperties();
        return chemicalFormulaProperty;
    }

    public DoubleProperty quantityProperty() {
        initProperties();
        return quantityProperty;
    }

    public StringProperty unitProperty() {
        initProperties();
        return unitProperty;
    }

    public ObjectProperty<LocalDate> arrivalDateProperty() {
        initProperties();
        return arrivalDateProperty;
    }

    public ObjectProperty<LocalDate> expiryDateProperty() {
        initProperties();
        return expiryDateProperty;
    }

    public StringProperty storageLocationProperty() {
        initProperties();
        return storageLocationProperty;
    }

    public StringProperty supplierProperty() {
        initProperties();
        return supplierProperty;
    }

    public DoubleProperty priceProperty() {
        initProperties();
        return priceProperty;
    }

    public StringProperty categoryProperty() {
        initProperties();
        return categoryProperty;
    }

    // Бизнес-логика
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public double getTotalCost() {
        return quantity * price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Reagent reagent = (Reagent) o;
        return Objects.equals(id, reagent.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + chemicalFormula + ") - " + quantity + " " + unit;
    }

    // Метод для десериализации (после загрузки из файла)
    private void readObject(java.io.ObjectInputStream in)
            throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        initProperties(); // Переинициализируем properties после десериализации
    }
}