package org.example.controllers;

import org.example.models.Document;
import org.example.models.DocumentItem;
import org.example.services.DocumentService;
import org.example.services.ReagentService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import java.time.LocalDate;

public class DocumentsController {
    @FXML private TableView<Document> documentsTable;
    @FXML private TableColumn<Document, String> idColumn;
    @FXML private TableColumn<Document, String> typeColumn;
    @FXML private TableColumn<Document, LocalDate> dateColumn;
    @FXML private TableColumn<Document, String> descriptionColumn;
    @FXML private TableColumn<Document, Boolean> postedColumn;

    @FXML private Button viewButton;
    @FXML private Button postButton;
    @FXML private Button deleteButton;
    @FXML private ComboBox<String> typeFilter;

    private DocumentService documentService;
    private ReagentService reagentService;
    private MainController mainController;

    public void setDocumentService(DocumentService service) {
        this.documentService = service;
        // После установки сервиса настраиваем таблицу
        if (documentsTable != null) {
            setupTable();
        }
    }

    public void setReagentService(ReagentService service) {
        this.reagentService = service;
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        System.out.println("Инициализация DocumentsController");

        // Инициализируем таблицу сразу
        setupTable(); // ДОБАВИТЬ ЭТУ СТРОЧКУ

        updateButtonStates();

        typeFilter.getItems().addAll("ВСЕ", "СПИСАНИЕ", "ПОСТУПЛЕНИЕ");
        typeFilter.setValue("ВСЕ");

        typeFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("ВСЕ")) {
                documentsTable.setItems(documentService.getAllDocuments());
            } else if (newValue.equals("СПИСАНИЕ")) {
                documentsTable.setItems(documentService.getDocumentsByType("SPISANIE"));
            } else if (newValue.equals("ПОСТУПЛЕНИЕ")) {
                documentsTable.setItems(documentService.getDocumentsByType("POSTUPLENIE"));
            }
        });

        documentsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates());
    }

    // Добавьте метод для настройки таблицы после установки сервиса
    public void setupTableAfterInit() {
        if (documentService != null) {
            setupTable();
        }
    }

    void setupTable() {
        System.out.println("Настройка таблицы документов...");

        // Проверяем наличие сервиса
        if (documentService == null) {
            System.out.println("ОШИБКА: DocumentService не установлен!");
            return;
        }

        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        typeColumn.setCellValueFactory(cellData -> cellData.getValue().documentTypeProperty());
        dateColumn.setCellValueFactory(cellData -> cellData.getValue().documentDateProperty());
        descriptionColumn.setCellValueFactory(cellData -> cellData.getValue().descriptionProperty());
        postedColumn.setCellValueFactory(cellData -> cellData.getValue().postedProperty().asObject());

        // Форматирование колонки типа
        typeColumn.setCellFactory(column -> new TableCell<Document, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.equals("SPISANIE") ? "СПИСАНИЕ" : "ПОСТУПЛЕНИЕ");
                }
            }
        });

        // Форматирование колонки проведенного документа
        postedColumn.setCellFactory(column -> new TableCell<Document, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "ДА" : "НЕТ");
                }
            }
        });

        // Устанавливаем данные
        documentsTable.setItems(documentService.getAllDocuments());
        System.out.println("Таблица настроена. Документов: " + documentService.getAllDocuments().size());

        // Добавить авто-выбор первой строки
        if (!documentService.getAllDocuments().isEmpty()) {
            documentsTable.getSelectionModel().selectFirst();
        }
    }

    private void updateButtonStates() {
        Document selected = documentsTable.getSelectionModel().getSelectedItem();
        boolean isSelected = selected != null;
        boolean isPosted = selected != null && selected.isPosted();

        if (viewButton != null) viewButton.setDisable(!isSelected);
        if (postButton != null) postButton.setDisable(!isSelected || isPosted);
        if (deleteButton != null) deleteButton.setDisable(!isSelected || isPosted);
    }

    @FXML
    private void handleAddDocument() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_document.fxml"));
            Parent root = loader.load();

            AddDocumentController controller = loader.getController();
            controller.setDocumentService(documentService);
            controller.setReagentService(reagentService); // ДОБАВЬТЕ ЭТУ СТРОЧКУ
            controller.setDocumentsController(this);

            Stage stage = new Stage();
            stage.setTitle("Создать документ");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(documentsTable.getScene().getWindow());
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму создания документа: " + e.getMessage());
        }
    }

    @FXML
    private void handleViewDocument() {
        Document selected = documentsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_document.fxml"));
                Parent root = loader.load();

                AddDocumentController controller = loader.getController();
                controller.setDocumentService(documentService);
                controller.setReagentService(reagentService); // ДОБАВЬТЕ ЭТУ СТРОЧКУ
                controller.setDocumentsController(this);
                controller.setDocumentForView(selected);

                String title = selected.getDocumentType().equals("SPISANIE") ?
                        "Просмотр документа списания" : "Просмотр документа поступления";

                Stage stage = new Stage();
                stage.setTitle(title);
                stage.setScene(new Scene(root));
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.initOwner(documentsTable.getScene().getWindow());
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Ошибка", "Не удалось открыть документ для просмотра: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handlePostDocument() {
        Document selected = documentsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.isPosted()) {
                showAlert("Ошибка", "Документ уже проведен!");
                return;
            }

            // Проверяем возможность списания для документов списания
            if (selected.getDocumentType().equals("SPISANIE")) {
                for (DocumentItem item : selected.getItems()) {
                    if (!documentService.canWriteOff(item.getReagentId(), item.getQuantity())) {
                        showAlert("Ошибка",
                                "Недостаточно реактива '" + item.getReagentName() +
                                        "' для списания. Остаток: " +
                                        reagentService.getReagentById(item.getReagentId()).getQuantity());
                        return;
                    }
                }
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Проведение документа");
            alert.setHeaderText("Провести документ: " + selected.getId());
            alert.setContentText("Вы уверены, что хотите провести этот документ?\n" +
                    "После проведения изменения будут внесены в учет.");

            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            if (alert.showAndWait().get() == ButtonType.YES) {
                documentService.postDocument(selected);
                refreshTable();
                showAlert("Успех", "Документ проведен успешно!");

                // Обновляем главную таблицу если есть доступ к mainController
                if (mainController != null) {
                    mainController.refreshTable();
                }
            }
        }
    }

    @FXML
    private void handleDeleteDocument() {
        Document selected = documentsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.isPosted()) {
                showAlert("Ошибка", "Нельзя удалить проведенный документ!");
                return;
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить документ: " + selected.getId());
            alert.setContentText("Вы уверены, что хотите удалить этот документ?");

            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            if (alert.showAndWait().get() == ButtonType.YES) {
                documentService.deleteDocument(selected);
                refreshTable();
                showAlert("Успех", "Документ удален успешно");
            }
        }
    }

    public void refreshTable() {
        System.out.println("Обновление таблицы документов...");
        System.out.println("Всего документов в сервисе: " + documentService.getAllDocuments().size());

        // Очистить и переустановить данные
        ObservableList<Document> documents = documentService.getAllDocuments();
        documentsTable.setItems(null); // Сначала очистить
        documentsTable.setItems(documents); // Затем установить новые данные
        documentsTable.refresh();
        updateButtonStates();

        // Вывод всех документов для отладки
        for (Document doc : documentService.getAllDocuments()) {
            System.out.println("Документ: " + doc.getId() + " - " + doc.getDocumentType() +
                    " - " + doc.getDocumentDate() + " - Проведен: " + doc.isPosted());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) documentsTable.getScene().getWindow();
        stage.close();
    }

}