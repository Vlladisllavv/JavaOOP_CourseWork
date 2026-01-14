package org.example.services;

import org.example.models.Document;
import org.example.models.DocumentItem;
import org.example.models.Reagent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DocumentService {
    private ObservableList<Document> documents = FXCollections.observableArrayList();
    private FileStorageService storageService = new FileStorageService();
    private ReagentService reagentService;
    private static final String DOCUMENTS_FILE = "data/documents.dat";

    public DocumentService(ReagentService reagentService) {
        this.reagentService = reagentService;
        loadData();
    }

    // CRUD операции
    public void addDocument(Document document) {
        documents.add(document);
        saveData();
    }

    public void updateDocument(Document oldDocument, Document newDocument) {
        int index = documents.indexOf(oldDocument);
        if (index != -1) {
            documents.set(index, newDocument);
            saveData();
        }
    }

    public void deleteDocument(Document document) {
        documents.remove(document);
        saveData();
    }

    public void postDocument(Document document) {
        if (!document.isPosted()) {
            // Проводим документ - изменяем количество реактивов
            for (DocumentItem item : document.getItems()) {
                Reagent reagent = reagentService.getReagentById(item.getReagentId());
                if (reagent != null) {
                    if (document.getDocumentType().equals("SPISANIE")) {
                        // Списание - уменьшаем количество
                        double newQuantity = reagent.getQuantity() - item.getQuantity();
                        if (newQuantity >= 0) {
                            reagent.setQuantity(newQuantity);
                        }
                    } else if (document.getDocumentType().equals("POSTUPLENIE")) {
                        // Поступление - увеличиваем количество
                        reagent.setQuantity(reagent.getQuantity() + item.getQuantity());
                    }
                }
            }
            document.setPosted(true);
            reagentService.saveData(); // Сохраняем изменения реактивов
            saveData(); // Сохраняем изменения документа
        }
    }

    public ObservableList<Document> getAllDocuments() {
        return documents;
    }

    public ObservableList<Document> getDocumentsByType(String type) {
        return documents.stream()
                .filter(d -> d.getDocumentType().equals(type))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    public Document getDocumentById(String id) {
        return documents.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public boolean documentExists(String id) {
        return documents.stream()
                .anyMatch(d -> d.getId().equals(id));
    }

    public String generateUniqueId() {
        String baseId = "DOC" + System.currentTimeMillis();
        String newId = baseId;
        int counter = 1;

        while (documentExists(newId)) {
            newId = baseId + "_" + counter;
            counter++;
        }

        return newId;
    }

    // Проверка возможности списания
    public boolean canWriteOff(String reagentId, double quantity) {
        Reagent reagent = reagentService.getReagentById(reagentId);
        if (reagent == null) return false;
        return reagent.getQuantity() >= quantity;
    }

    // Сохранение/загрузка - ИСПРАВЛЕННЫЙ МЕТОД
    private void saveData() {
        try {
            List<Document> list = new ArrayList<>(documents);
            storageService.saveDocuments(list);
            System.out.println("Документы сохранены. Количество: " + documents.size());
        } catch (Exception e) {
            System.err.println("Ошибка при сохранении документов: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadData() {
        try {
            List<Document> loaded = storageService.loadDocuments();
            if (loaded != null) {
                documents.setAll(loaded);
                System.out.println("Документы загружены. Количество: " + documents.size());
            }
        } catch (Exception e) {
            System.err.println("Ошибка при загрузке документов: " + e.getMessage());
            e.printStackTrace();
        }
    }
}