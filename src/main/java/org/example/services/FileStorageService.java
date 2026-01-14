package org.example.services;

import org.example.models.*;
import javafx.collections.ObservableList;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorageService {
    private static final String DATA_FILE = "data/reagents.dat";
    private static final String SUPPLIERS_FILE = "data/suppliers.dat";
    private static final String STORAGES_FILE = "data/storages.dat";

    // Методы для реактивов (старые)
    public void saveReagents(ObservableList<Reagent> reagents) {
        saveToFile(DATA_FILE, new ArrayList<>(reagents));
    }

    @SuppressWarnings("unchecked")
    public List<Reagent> loadReagents() {
        return (List<Reagent>) loadFromFile(DATA_FILE);
    }

    // Методы для поставщиков (новые)
    public void saveSuppliers(ObservableList<Supplier> suppliers) {
        saveToFile(SUPPLIERS_FILE, new ArrayList<>(suppliers));
    }

    @SuppressWarnings("unchecked")
    public List<Supplier> loadSuppliers() {
        return (List<Supplier>) loadFromFile(SUPPLIERS_FILE);
    }

    // Методы для складов (новые)
    public void saveStorages(ObservableList<Storage> storages) {
        saveToFile(STORAGES_FILE, new ArrayList<>(storages));
    }

    @SuppressWarnings("unchecked")
    public List<Storage> loadStorages() {
        return (List<Storage>) loadFromFile(STORAGES_FILE);
    }

    void saveToFile(String filename, List<?> list) {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }

            FileOutputStream fileOut = new FileOutputStream(filename);
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            out.writeObject(list);
            out.close();
            fileOut.close();
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении в " + filename + ": " + e.getMessage());
        }
    }

    List<?> loadFromFile(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()) {
                return new ArrayList<>();
            }

            FileInputStream fileIn = new FileInputStream(filename);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            List<?> list = (List<?>) in.readObject();
            in.close();
            fileIn.close();
            return list;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке из " + filename + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Экспорт в CSV (старый метод)
    public void exportToCSV(ObservableList<Reagent> reagents, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("ID;Название;Формула;Количество;Ед.изм;Дата поступления;" +
                    "Срок годности;Место хранения;Поставщик;Цена;Категория;Просрочен");

            for (Reagent reagent : reagents) {
                writer.println(String.format("%s;%s;%s;%.2f;%s;%s;%s;%s;%s;%.2f;%s;%s",
                        reagent.getId(),
                        reagent.getName(),
                        reagent.getChemicalFormula(),
                        reagent.getQuantity(),
                        reagent.getUnit(),
                        reagent.getArrivalDate(),
                        reagent.getExpiryDate(),
                        reagent.getStorageLocation(),
                        reagent.getSupplier(),
                        reagent.getPrice(),
                        reagent.getCategory(),
                        reagent.isExpired() ? "ДА" : "НЕТ"
                ));
            }
            writer.flush();
        } catch (IOException e) {
            System.err.println("Ошибка при экспорте в CSV: " + e.getMessage());
        }
    }

    // Методы для документов (новые)
    public void saveDocuments(List<Document> documents) {
        saveToFile("data/documents.dat", documents);
        System.out.println("Документы сохранены в файл. Количество: " + documents.size());
    }

    @SuppressWarnings("unchecked")
    public List<Document> loadDocuments() {
        try {
            List<?> loaded = loadFromFile("data/documents.dat");
            if (loaded != null && !loaded.isEmpty()) {
                System.out.println("Документы загружены из файла. Количество: " + loaded.size());
                return (List<Document>) loaded;
            }
        } catch (Exception e) {
            System.err.println("Ошибка при загрузке документов: " + e.getMessage());
        }
        System.out.println("Загружен пустой список документов");
        return new ArrayList<>();
    }
}