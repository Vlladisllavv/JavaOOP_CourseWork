package org.example.models;

import javafx.beans.property.*;
import java.io.Serializable;
import java.util.Objects;

public class Supplier implements Serializable {
    private String id;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String notes;

    // JavaFX Properties
    private transient StringProperty idProperty = new SimpleStringProperty();
    private transient StringProperty nameProperty = new SimpleStringProperty();
    private transient StringProperty contactPersonProperty = new SimpleStringProperty();
    private transient StringProperty phoneProperty = new SimpleStringProperty();
    private transient StringProperty emailProperty = new SimpleStringProperty();
    private transient StringProperty addressProperty = new SimpleStringProperty();
    private transient StringProperty notesProperty = new SimpleStringProperty();

    public Supplier() {
        initProperties();
    }

    public Supplier(String id, String name, String contactPerson, String phone,
                    String email, String address, String notes) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.notes = notes;
        initProperties();
    }

    private void initProperties() {
        if (idProperty == null) idProperty = new SimpleStringProperty();
        if (nameProperty == null) nameProperty = new SimpleStringProperty();
        if (contactPersonProperty == null) contactPersonProperty = new SimpleStringProperty();
        if (phoneProperty == null) phoneProperty = new SimpleStringProperty();
        if (emailProperty == null) emailProperty = new SimpleStringProperty();
        if (addressProperty == null) addressProperty = new SimpleStringProperty();
        if (notesProperty == null) notesProperty = new SimpleStringProperty();

        syncProperties();
    }

    private void syncProperties() {
        idProperty.set(id);
        nameProperty.set(name);
        contactPersonProperty.set(contactPerson);
        phoneProperty.set(phone);
        emailProperty.set(email);
        addressProperty.set(address);
        notesProperty.set(notes);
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

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
        if (contactPersonProperty != null) contactPersonProperty.set(contactPerson);
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        this.phone = phone;
        if (phoneProperty != null) phoneProperty.set(phone);
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        if (emailProperty != null) emailProperty.set(email);
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        this.address = address;
        if (addressProperty != null) addressProperty.set(address);
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        if (notesProperty != null) notesProperty.set(notes);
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

    public StringProperty contactPersonProperty() {
        initProperties();
        return contactPersonProperty;
    }

    public StringProperty phoneProperty() {
        initProperties();
        return phoneProperty;
    }

    public StringProperty emailProperty() {
        initProperties();
        return emailProperty;
    }

    public StringProperty addressProperty() {
        initProperties();
        return addressProperty;
    }

    public StringProperty notesProperty() {
        initProperties();
        return notesProperty;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Supplier supplier = (Supplier) o;
        return Objects.equals(id, supplier.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + contactPerson + ")";
    }

    private void readObject(java.io.ObjectInputStream in)
            throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        initProperties();
    }

    public String generateUniqueId() {
        return "SUP-" + System.currentTimeMillis();
    }

}