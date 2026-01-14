package org.example.services;

import org.example.models.Supplier;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;
import java.util.stream.Collectors;

public class SupplierService {
    private ObservableList<Supplier> suppliers = FXCollections.observableArrayList();
    private FileStorageService storageService = new FileStorageService();

    public SupplierService() {
        loadData();
    }

    // CRUD операции
    public void addSupplier(Supplier supplier) {
        suppliers.add(supplier);
        saveData();
    }

    public void updateSupplier(Supplier oldSupplier, Supplier newSupplier) {
        int index = suppliers.indexOf(oldSupplier);
        if (index != -1) {
            suppliers.set(index, newSupplier);
            saveData();
        }
    }

    public void deleteSupplier(Supplier supplier) {
        suppliers.remove(supplier);
        saveData();
    }

    public ObservableList<Supplier> getAllSuppliers() {
        return suppliers;
    }

    public Supplier getSupplierById(String id) {
        return suppliers.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Supplier getSupplierByName(String name) {
        return suppliers.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean supplierExists(String id) {
        return suppliers.stream()
                .anyMatch(s -> s.getId().equals(id));
    }

    public String generateUniqueId() {
        String baseId = "SUP" + System.currentTimeMillis();
        String newId = baseId;
        int counter = 1;

        while (supplierExists(newId)) {
            newId = baseId + "_" + counter;
            counter++;
        }

        return newId;
    }

    private void saveData() {
        storageService.saveSuppliers(suppliers);
    }

    private void loadData() {
        List<Supplier> loaded = storageService.loadSuppliers();
        if (loaded != null) {
            suppliers.setAll(loaded);
        }
    }
}