package org.example.services;

import org.example.models.Storage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;
import java.util.stream.Collectors;

public class StorageService {
    private ObservableList<Storage> storages = FXCollections.observableArrayList();
    private FileStorageService storageService = new FileStorageService();

    public StorageService() {
        loadData();
    }

    // CRUD операции
    public void addStorage(Storage storage) {
        storages.add(storage);
        saveData();
    }

    public void updateStorage(Storage oldStorage, Storage newStorage) {
        int index = storages.indexOf(oldStorage);
        if (index != -1) {
            storages.set(index, newStorage);
            saveData();
        }
    }

    public void deleteStorage(Storage storage) {
        storages.remove(storage);
        saveData();
    }

    public ObservableList<Storage> getAllStorages() {
        return storages;
    }

    public Storage getStorageById(String id) {
        return storages.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Storage getStorageByName(String name) {
        return storages.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean storageExists(String id) {
        return storages.stream()
                .anyMatch(s -> s.getId().equals(id));
    }

    public String generateUniqueId() {
        String baseId = "STO" + System.currentTimeMillis();
        String newId = baseId;
        int counter = 1;

        while (storageExists(newId)) {
            newId = baseId + "_" + counter;
            counter++;
        }

        return newId;
    }

    private void saveData() {
        storageService.saveStorages(storages);
    }

    private void loadData() {
        List<Storage> loaded = storageService.loadStorages();
        if (loaded != null) {
            storages.setAll(loaded);
        }
    }
}