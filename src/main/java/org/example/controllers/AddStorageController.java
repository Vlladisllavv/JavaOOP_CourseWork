package org.example.controllers;

import org.example.models.Storage;
import org.example.services.StorageService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddStorageController {
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField locationField;
    @FXML private ComboBox<String> temperatureComboBox;
    @FXML private TextField capacityField;
    @FXML private TextArea descriptionArea;
    @FXML private Button saveButton;

    private StorageService storageService;
    private Storage storageForEdit;
    private StorageController storageController;

    // Флаг для отслеживания инициализации
    private boolean initialized = false;

    @FXML
    private void initialize() {
        // Инициализируем ComboBox
        temperatureComboBox.getItems().addAll(
                "-196°C (жидкий азот)",
                "-80°C",
                "-20°C",
                "4°C (холодильник)",
                "комнатная температура",
                "сухое место"
        );
        temperatureComboBox.setValue("комнатная температура");

        initialized = true;

        // Если storageService уже установлен, генерируем ID
        if (storageService != null) {
            setupIdField();
        }

        // Если storageForEdit уже установлен, заполняем поля
        if (storageForEdit != null) {
            populateFields();
        }
    }

    public void setStorageService(StorageService service) {
        this.storageService = service;
        // Если уже инициализированы, настраиваем поле ID
        if (initialized) {
            setupIdField();
        }
    }

    public void setStorageForEdit(Storage storage) {
        this.storageForEdit = storage;
        // Если уже инициализированы, заполняем поля
        if (initialized) {
            populateFields();
        }
    }

    public void setStorageController(StorageController controller) {
        this.storageController = controller;
    }

    private void setupIdField() {
        if (storageForEdit == null) {
            // Только для нового склада генерируем ID
            idField.setText(generateId());
        }
    }

    private void populateFields() {
        if (storageForEdit == null) {
            // Новый склад
            idField.setText(generateId());
            nameField.clear();
            locationField.clear();
            temperatureComboBox.setValue("комнатная температура");
            capacityField.setText("1000");
            descriptionArea.clear();
        } else {
            // Редактирование существующего
            idField.setText(storageForEdit.getId());
            nameField.setText(storageForEdit.getName());
            locationField.setText(storageForEdit.getLocation());
            temperatureComboBox.setValue(storageForEdit.getTemperature());
            capacityField.setText(String.valueOf(storageForEdit.getCapacity()));
            descriptionArea.setText(storageForEdit.getDescription());
        }
    }

    private String generateId() {
        if (storageService != null) {
            return storageService.generateUniqueId();
        } else {
            // Запасной вариант если сервис еще не установлен
            return "STO-" + System.currentTimeMillis();
        }
    }

    @FXML
    private void handleSave() {
        if (validateInput()) {
            Storage storage = new Storage(
                    idField.getText(),
                    nameField.getText().trim(),
                    locationField.getText().trim(),
                    temperatureComboBox.getValue(),
                    Integer.parseInt(capacityField.getText()),
                    descriptionArea.getText().trim()
            );

            if (storageForEdit != null) {
                storageService.updateStorage(storageForEdit, storage);
                showAlert("Успех", "Склад '" + storage.getName() + "' успешно обновлен");
            } else {
                storageService.addStorage(storage);
                showAlert("Успех", "Склад '" + storage.getName() + "' успешно добавлен");
            }

            if (storageController != null) {
                storageController.refreshTable();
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

        if (nameField.getText().trim().isEmpty()) {
            errors.append("• Введите название склада\n");
        }

        if (locationField.getText().trim().isEmpty()) {
            errors.append("• Введите расположение склада\n");
        }

        if (capacityField.getText().trim().isEmpty()) {
            errors.append("• Введите вместимость\n");
        } else {
            try {
                int capacity = Integer.parseInt(capacityField.getText());
                if (capacity <= 0) errors.append("• Вместимость должна быть положительной\n");
            } catch (NumberFormatException e) {
                errors.append("• Вместимость должна быть числом\n");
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