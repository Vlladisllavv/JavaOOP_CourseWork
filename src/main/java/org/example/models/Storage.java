package org.example.models;

import javafx.beans.property.*;
import java.io.Serializable;
import java.util.Objects;

public class Storage implements Serializable {
    private String id;
    private String name;
    private String location;
    private String temperature;
    private int capacity;
    private String description;

    // JavaFX Properties
    private transient StringProperty idProperty = new SimpleStringProperty();
    private transient StringProperty nameProperty = new SimpleStringProperty();
    private transient StringProperty locationProperty = new SimpleStringProperty();
    private transient StringProperty temperatureProperty = new SimpleStringProperty();
    private transient IntegerProperty capacityProperty = new SimpleIntegerProperty();
    private transient StringProperty descriptionProperty = new SimpleStringProperty();

    public Storage() {
        initProperties();
    }

    public Storage(String id, String name, String location, String temperature,
                   int capacity, String description) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.temperature = temperature;
        this.capacity = capacity;
        this.description = description;
        initProperties();
    }

    private void initProperties() {
        if (idProperty == null) idProperty = new SimpleStringProperty();
        if (nameProperty == null) nameProperty = new SimpleStringProperty();
        if (locationProperty == null) locationProperty = new SimpleStringProperty();
        if (temperatureProperty == null) temperatureProperty = new SimpleStringProperty();
        if (capacityProperty == null) capacityProperty = new SimpleIntegerProperty();
        if (descriptionProperty == null) descriptionProperty = new SimpleStringProperty();

        syncProperties();
    }

    private void syncProperties() {
        idProperty.set(id);
        nameProperty.set(name);
        locationProperty.set(location);
        temperatureProperty.set(temperature);
        capacityProperty.set(capacity);
        descriptionProperty.set(description);
    }

    // Геттеры и сеттеры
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

    public String getLocation() { return location; }
    public void setLocation(String location) {
        this.location = location;
        if (locationProperty != null) locationProperty.set(location);
    }

    public String getTemperature() { return temperature; }
    public void setTemperature(String temperature) {
        this.temperature = temperature;
        if (temperatureProperty != null) temperatureProperty.set(temperature);
    }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
        if (capacityProperty != null) capacityProperty.set(capacity);
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        if (descriptionProperty != null) descriptionProperty.set(description);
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

    public StringProperty locationProperty() {
        initProperties();
        return locationProperty;
    }

    public StringProperty temperatureProperty() {
        initProperties();
        return temperatureProperty;
    }

    public IntegerProperty capacityProperty() {
        initProperties();
        return capacityProperty;
    }

    public StringProperty descriptionProperty() {
        initProperties();
        return descriptionProperty;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Storage storage = (Storage) o;
        return Objects.equals(id, storage.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + location + ")";
    }

    private void readObject(java.io.ObjectInputStream in)
            throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        initProperties();
    }
}