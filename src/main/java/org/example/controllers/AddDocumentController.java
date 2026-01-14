package org.example.controllers;

import org.example.models.*;
import org.example.services.DocumentService;
import org.example.services.ReagentService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AddDocumentController {
    @FXML private ComboBox<String> documentTypeComboBox;
    @FXML private DatePicker documentDatePicker;
    @FXML private TextArea descriptionArea;

    @FXML private ComboBox<Reagent> reagentComboBox;
    @FXML private TextField quantityField;
    @FXML private Button addItemButton;

    @FXML private TableView<DocumentItem> itemsTable;
    @FXML private TableColumn<DocumentItem, String> reagentColumn;
    @FXML private TableColumn<DocumentItem, Double> quantityColumn;
    @FXML private Button removeItemButton;

    @FXML private Label availableLabel;
    @FXML private Label totalItemsLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private DocumentService documentService;
    private ReagentService reagentService;
    private DocumentsController documentsController;
    private Document documentForEdit;
    private boolean viewMode = false;

    private ObservableList<DocumentItem> items = FXCollections.observableArrayList();

    // Удалите аннотацию @FXML и сделаем метод публичным
    public void initialize() {
        // Инициализация ComboBox'ов
        documentTypeComboBox.getItems().addAll("СПИСАНИЕ", "ПОСТУПЛЕНИЕ");
        documentTypeComboBox.setValue("СПИСАНИЕ");

        // Настройка даты
        documentDatePicker.setValue(LocalDate.now());

        // Настройка ComboBox для реактивов
        reagentComboBox.setCellFactory(param -> new ListCell<Reagent>() {
            @Override
            protected void updateItem(Reagent item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getQuantity() + " " + item.getUnit() + ")");
                }
            }
        });

        reagentComboBox.setButtonCell(new ListCell<Reagent>() {
            @Override
            protected void updateItem(Reagent item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getQuantity() + " " + item.getUnit() + ")");
                }
            }
        });

        // Настройка таблицы
        reagentColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getReagentName()));
        quantityColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getQuantity()).asObject());

        itemsTable.setItems(items);

        // Обработчики
        reagentComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateAvailableLabel();
        });

        documentTypeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateAvailableLabel();
        });

        quantityField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateAvailableLabel();
        });

        // Обновление счетчика
        items.addListener((javafx.collections.ListChangeListener.Change<? extends DocumentItem> change) -> {
            updateTotalItems();
        });

        updateTotalItems();
        updateAvailableLabel();
    }

    public void setDocumentService(DocumentService service) {
        this.documentService = service;
    }

    public void setReagentService(ReagentService service) {
        this.reagentService = service;
        // Теперь когда сервис установлен, загружаем реактивы
        loadReagents();

        // Инициализация для новой записи
        if (documentForEdit == null) {
            documentTypeComboBox.setValue("СПИСАНИЕ");
            documentDatePicker.setValue(LocalDate.now());
            descriptionArea.clear();
            items.clear();
        } else {
            // Если есть документ для редактирования, заполняем поля
            populateFields(documentForEdit);
        }
    }

    public void setDocumentsController(DocumentsController controller) {
        this.documentsController = controller;
    }

    public void setDocumentForView(Document document) {
        this.documentForEdit = document;
        this.viewMode = true;
        // Если reagentService уже установлен, заполняем поля
        if (reagentService != null) {
            populateFields(document);
            setViewMode();
        }
    }

    private void loadReagents() {
        if (reagentService != null) {
            List<Reagent> reagents = new ArrayList<>(reagentService.getAllReagents());
            reagentComboBox.getItems().setAll(reagents);
            if (!reagents.isEmpty()) {
                reagentComboBox.setValue(reagents.get(0));
            }
        }
    }

    private void updateAvailableLabel() {
        Reagent selected = reagentComboBox.getValue();
        if (selected != null) {
            String type = documentTypeComboBox.getValue();
            if (type.equals("СПИСАНИЕ")) {
                availableLabel.setText("Доступно: " + selected.getQuantity() + " " + selected.getUnit());
            } else {
                availableLabel.setText("Текущее количество: " + selected.getQuantity() + " " + selected.getUnit());
            }
        } else {
            availableLabel.setText("Выберите реактив");
        }
    }

    private void updateTotalItems() {
        totalItemsLabel.setText("Всего позиций: " + items.size());
    }

    private void populateFields(Document document) {
        documentTypeComboBox.setValue(
                document.getDocumentType().equals("SPISANIE") ? "СПИСАНИЕ" : "ПОСТУПЛЕНИЕ"
        );
        documentDatePicker.setValue(document.getDocumentDate());
        descriptionArea.setText(document.getDescription());

        items.clear();
        if (document.getItems() != null) {
            items.addAll(document.getItems());
        }

        // В режиме просмотра отключаем редактирование
        if (viewMode) {
            setViewMode();
        }
    }

    private void setViewMode() {
        documentTypeComboBox.setDisable(true);
        documentDatePicker.setDisable(true);
        descriptionArea.setDisable(true);
        reagentComboBox.setDisable(true);
        quantityField.setDisable(true);
        addItemButton.setDisable(true);
        removeItemButton.setDisable(true);
        saveButton.setDisable(true);
        saveButton.setText("Закрыть");
    }

    @FXML
    private void handleAddItem() {
        if (validateItemInput()) {
            Reagent reagent = reagentComboBox.getValue();
            try {
                double quantity = Double.parseDouble(quantityField.getText());

                // Проверка для списания
                if (documentTypeComboBox.getValue().equals("СПИСАНИЕ")) {
                    if (!documentService.canWriteOff(reagent.getId(), quantity)) {
                        showAlert("Ошибка",
                                "Недостаточно реактива для списания. Доступно: " +
                                        reagent.getQuantity() + " " + reagent.getUnit());
                        return;
                    }
                }

                // Проверка на дубликаты
                for (DocumentItem item : items) {
                    if (item.getReagentId().equals(reagent.getId())) {
                        // Обновляем существующий элемент
                        item.setQuantity(item.getQuantity() + quantity);
                        itemsTable.refresh();
                        quantityField.clear();
                        return;
                    }
                }

                // Добавляем новый элемент
                DocumentItem newItem = new DocumentItem(
                        reagent.getId(),
                        reagent.getName(),
                        quantity,
                        reagent.getUnit()
                );
                items.add(newItem);
                quantityField.clear();

            } catch (NumberFormatException e) {
                showAlert("Ошибка", "Введите корректное количество");
            }
        }
    }

    @FXML
    private void handleRemoveItem() {
        DocumentItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            items.remove(selected);
        }
    }

    @FXML
    private void handleSave() {
        if (viewMode) {
            closeWindow();
            return;
        }

        if (validateInput()) {
            String documentType = documentTypeComboBox.getValue().equals("СПИСАНИЕ") ?
                    "SPISANIE" : "POSTUPLENIE";

            Document document = new Document(
                    documentService.generateUniqueId(),
                    documentType,
                    documentDatePicker.getValue(),
                    new ArrayList<>(items),
                    descriptionArea.getText().trim(),
                    false,
                    "Система"
            );

            if (documentForEdit != null && !documentForEdit.isPosted()) {
                document.setId(documentForEdit.getId());
                documentService.updateDocument(documentForEdit, document);
                showAlert("Успех", "Документ успешно обновлен");
            } else {
                documentService.addDocument(document);
                showAlert("Успех", "Документ успешно создан");
            }

            // ОБНОВЛЯЕМ ТАБЛИЦУ В ДОКУМЕНТАХ
            if (documentsController != null) {
                documentsController.refreshTable();
            }

            closeWindow();
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();

        if (documentTypeComboBox.getValue() == null) {
            errors.append("• Выберите тип документа\n");
        }

        if (documentDatePicker.getValue() == null) {
            errors.append("• Укажите дату документа\n");
        }

        if (items.isEmpty()) {
            errors.append("• Добавьте хотя бы один реактив в документ\n");
        }

        if (errors.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка ввода");
            alert.setHeaderText("Исправьте следующие ошибки:");
            alert.setContentText(errors.toString());
            alert.showAndWait();
            return false;
        }

        return true;
    }

    private boolean validateItemInput() {
        StringBuilder errors = new StringBuilder();

        if (reagentComboBox.getValue() == null) {
            errors.append("• Выберите реактив\n");
        }

        if (quantityField.getText().trim().isEmpty()) {
            errors.append("• Введите количество\n");
        } else {
            try {
                double quantity = Double.parseDouble(quantityField.getText());
                if (quantity <= 0) {
                    errors.append("• Количество должно быть положительным\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• Количество должно быть числом\n");
            }
        }

        if (errors.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка ввода");
            alert.setHeaderText("Исправьте следующие ошибки:");
            alert.setContentText(errors.toString());
            alert.showAndWait();
            return false;
        }

        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
}