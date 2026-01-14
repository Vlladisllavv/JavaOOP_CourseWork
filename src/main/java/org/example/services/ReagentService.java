package org.example.services;

import org.example.models.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;
import java.util.stream.Collectors;

public class ReagentService {
    private ObservableList<Reagent> reagents = FXCollections.observableArrayList();
    private FileStorageService storageService = new FileStorageService();
    private SupplierService supplierService = new SupplierService();
    private StorageService storageServiceStorages = new StorageService();

    public ReagentService() {
        loadData();
    }

    // CRUD операции
    public void addReagent(Reagent reagent) {
        reagents.add(reagent);
        saveData();
    }

    public void updateReagent(Reagent oldReagent, Reagent newReagent) {
        int index = reagents.indexOf(oldReagent);
        if (index != -1) {
            reagents.set(index, newReagent);
            saveData();
        }
    }

    public void deleteReagent(Reagent reagent) {
        reagents.remove(reagent);
        saveData();
    }

    // Метод для дублирования реактива
    public void duplicateReagent(Reagent original) {
        Reagent copy = createCopy(original);
        addReagent(copy);
    }

    private Reagent createCopy(Reagent original) {
        // Создаем копию с новым ID
        if (original instanceof ChemicalReagent) {
            ChemicalReagent chem = (ChemicalReagent) original;
            return new ChemicalReagent(
                    "R" + System.currentTimeMillis(),
                    chem.getName() + " (копия)",
                    chem.getChemicalFormula(),
                    chem.getQuantity(),
                    chem.getUnit(),
                    chem.getArrivalDate(),
                    chem.getExpiryDate(),
                    chem.getStorageLocation(),
                    chem.getSupplier(),
                    chem.getPrice(),
                    chem.getConcentration(),
                    chem.getPurity(),
                    chem.getHazardClass()
            );
        } else if (original instanceof BiologicalReagent) {
            BiologicalReagent bio = (BiologicalReagent) original;
            return new BiologicalReagent(
                    "R" + System.currentTimeMillis(),
                    bio.getName() + " (копия)",
                    bio.getChemicalFormula(),
                    bio.getQuantity(),
                    bio.getUnit(),
                    bio.getArrivalDate(),
                    bio.getExpiryDate(),
                    bio.getStorageLocation(),
                    bio.getSupplier(),
                    bio.getPrice(),
                    bio.getOrganismSource(),
                    bio.getStorageTemperature(),
                    bio.isSterile()
            );
        } else if (original instanceof Consumable) {
            Consumable cons = (Consumable) original;
            return new Consumable(
                    "R" + System.currentTimeMillis(),
                    cons.getName() + " (копия)",
                    cons.getChemicalFormula(),
                    cons.getQuantity(),
                    cons.getUnit(),
                    cons.getArrivalDate(),
                    cons.getExpiryDate(),
                    cons.getStorageLocation(),
                    cons.getSupplier(),
                    cons.getPrice(),
                    cons.getMaterial(),
                    cons.getSize(),
                    cons.isDisposable()
            );
        } else {
            return new Reagent(
                    "R" + System.currentTimeMillis(),
                    original.getName() + " (копия)",
                    original.getChemicalFormula(),
                    original.getQuantity(),
                    original.getUnit(),
                    original.getArrivalDate(),
                    original.getExpiryDate(),
                    original.getStorageLocation(),
                    original.getSupplier(),
                    original.getPrice(),
                    original.getCategory()
            );
        }
    }

    public ObservableList<Reagent> getAllReagents() {
        return reagents;
    }

    // Поиск и фильтрация
    public ObservableList<Reagent> searchByName(String name) {
        return reagents.stream()
                .filter(r -> r.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    public ObservableList<Reagent> filterByCategory(String category) {
        return reagents.stream()
                .filter(r -> r.getCategory().equals(category))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    public ObservableList<Reagent> getExpiredReagents() {
        return reagents.stream()
                .filter(Reagent::isExpired)
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    public ObservableList<Reagent> getLowStockReagents(double threshold) {
        return reagents.stream()
                .filter(r -> r.getQuantity() < threshold)
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    // Статистика
    public double getTotalInventoryValue() {
        return reagents.stream()
                .mapToDouble(Reagent::getTotalCost)
                .sum();
    }

    public long getExpiredCount() {
        return reagents.stream()
                .filter(Reagent::isExpired)
                .count();
    }

    public long getTotalCount() {
        return reagents.size();
    }

    public long getCountByCategory(String category) {
        return reagents.stream()
                .filter(r -> r.getCategory().equals(category))
                .count();
    }

    // Получение реактива по ID
    public Reagent getReagentById(String id) {
        return reagents.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Проверка существования ID
    public boolean idExists(String id) {
        return reagents.stream()
                .anyMatch(r -> r.getId().equals(id));
    }

    // Генерация нового уникального ID
    public String generateUniqueId() {
        String baseId = "R" + System.currentTimeMillis();
        String newId = baseId;
        int counter = 1;

        while (idExists(newId)) {
            newId = baseId + "_" + counter;
            counter++;
        }

        return newId;
    }

    // Сохранение/загрузка
    void saveData() {
        storageService.saveReagents(reagents);
    }

    private void loadData() {
        List<Reagent> loaded = storageService.loadReagents();
        if (loaded != null) {
            reagents.setAll(loaded);
        }
    }

    // Очистка всех данных (для тестирования)
    public void clearAllData() {
        reagents.clear();
        saveData();
    }

    // Импорт данных из другого источника
    public void importData(List<Reagent> importedReagents) {
        for (Reagent reagent : importedReagents) {
            // Проверяем уникальность ID
            if (!idExists(reagent.getId())) {
                reagents.add(reagent);
            } else {
                // Генерируем новый ID для дубликатов
                Reagent copy = createCopy(reagent);
                copy.setId(generateUniqueId());
                reagents.add(copy);
            }
        }
        saveData();
    }
}