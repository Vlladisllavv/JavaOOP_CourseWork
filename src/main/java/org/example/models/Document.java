package org.example.models;

import javafx.beans.property.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class Document implements Serializable {
    private String id;
    private String documentType; // "SPISANIE" или "POSTUPLENIE"
    private LocalDate documentDate;
    private List<DocumentItem> items;
    private String description;
    private boolean posted; // Проведен ли документ
    private String createdBy;

    // JavaFX Properties
    private transient StringProperty idProperty = new SimpleStringProperty();
    private transient StringProperty documentTypeProperty = new SimpleStringProperty();
    private transient ObjectProperty<LocalDate> documentDateProperty = new SimpleObjectProperty<>();
    private transient StringProperty descriptionProperty = new SimpleStringProperty();
    private transient BooleanProperty postedProperty = new SimpleBooleanProperty();
    private transient StringProperty createdByProperty = new SimpleStringProperty();

    public Document() {
        initProperties();
    }

    public Document(String id, String documentType, LocalDate documentDate,
                    List<DocumentItem> items, String description, boolean posted, String createdBy) {
        this.id = id;
        this.documentType = documentType;
        this.documentDate = documentDate;
        this.items = items;
        this.description = description;
        this.posted = posted;
        this.createdBy = createdBy;
        initProperties();
    }

    private void initProperties() {
        if (idProperty == null) idProperty = new SimpleStringProperty();
        if (documentTypeProperty == null) documentTypeProperty = new SimpleStringProperty();
        if (documentDateProperty == null) documentDateProperty = new SimpleObjectProperty<>();
        if (descriptionProperty == null) descriptionProperty = new SimpleStringProperty();
        if (postedProperty == null) postedProperty = new SimpleBooleanProperty();
        if (createdByProperty == null) createdByProperty = new SimpleStringProperty();

        syncProperties();
    }

    private void syncProperties() {
        idProperty.set(id);
        documentTypeProperty.set(documentType);
        documentDateProperty.set(documentDate);
        descriptionProperty.set(description);
        postedProperty.set(posted);
        createdByProperty.set(createdBy);
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) {
        this.id = id;
        if (idProperty != null) idProperty.set(id);
    }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) {
        this.documentType = documentType;
        if (documentTypeProperty != null) documentTypeProperty.set(documentType);
    }

    public LocalDate getDocumentDate() { return documentDate; }
    public void setDocumentDate(LocalDate documentDate) {
        this.documentDate = documentDate;
        if (documentDateProperty != null) documentDateProperty.set(documentDate);
    }

    public List<DocumentItem> getItems() { return items; }
    public void setItems(List<DocumentItem> items) { this.items = items; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        if (descriptionProperty != null) descriptionProperty.set(description);
    }

    public boolean isPosted() { return posted; }
    public void setPosted(boolean posted) {
        this.posted = posted;
        if (postedProperty != null) postedProperty.set(posted);
    }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        if (createdByProperty != null) createdByProperty.set(createdBy);
    }

    // JavaFX Property геттеры
    public StringProperty idProperty() {
        initProperties();
        return idProperty;
    }

    public StringProperty documentTypeProperty() {
        initProperties();
        return documentTypeProperty;
    }

    public ObjectProperty<LocalDate> documentDateProperty() {
        initProperties();
        return documentDateProperty;
    }

    public StringProperty descriptionProperty() {
        initProperties();
        return descriptionProperty;
    }

    public BooleanProperty postedProperty() {
        initProperties();
        return postedProperty;
    }

    public StringProperty createdByProperty() {
        initProperties();
        return createdByProperty;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Document document = (Document) o;
        return Objects.equals(id, document.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " - " + documentType + " (" + documentDate + ")";
    }

    private void readObject(java.io.ObjectInputStream in)
            throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        initProperties();
    }
}