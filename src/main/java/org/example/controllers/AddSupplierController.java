package org.example.controllers;

import org.example.models.Supplier;
import org.example.services.SupplierService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddSupplierController {
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField contactPersonField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private TextArea notesArea;
    @FXML private Button saveButton;

    private SupplierService supplierService;
    private Supplier supplierForEdit;
    private SupplierController supplierController;

    // Флаг для отслеживания инициализации
    private boolean initialized = false;

    public void setSupplierService(SupplierService service) {
        this.supplierService = service;
        // Если уже инициализированы, настраиваем поле ID
        if (initialized) {
            setupIdField();
        }
    }

    public void setSupplierForEdit(Supplier supplier) {
        this.supplierForEdit = supplier;
        // Если уже инициализированы, заполняем поля
        if (initialized) {
            populateFields();
        }
    }

    public void setSupplierController(SupplierController controller) {
        this.supplierController = controller;
    }

    @FXML
    private void initialize() {
        // Простая инициализация без вызова generateId()
        initialized = true;

        // Если supplierService уже установлен, настраиваем ID
        if (supplierService != null) {
            setupIdField();
        }

        // Если supplierForEdit уже установлен, заполняем поля
        if (supplierForEdit != null) {
            populateFields();
        }
    }

    private void setupIdField() {
        if (supplierForEdit == null) {
            // Только для нового поставщика генерируем ID
            idField.setText(generateId());
        }
    }

    private String generateId() {
        if (supplierService != null) {
            return supplierService.generateUniqueId();
        } else {
            // Запасной вариант если сервис еще не установлен
            return "SUP-" + System.currentTimeMillis();
        }
    }

    private void populateFields() {
        if (supplierForEdit == null) {
            // Новый поставщик
            idField.setText(generateId());
            nameField.clear();
            contactPersonField.clear();
            phoneField.clear();
            emailField.clear();
            addressField.clear();
            notesArea.clear();
        } else {
            // Редактирование существующего
            idField.setText(supplierForEdit.getId());
            nameField.setText(supplierForEdit.getName());
            contactPersonField.setText(supplierForEdit.getContactPerson());
            phoneField.setText(supplierForEdit.getPhone());
            emailField.setText(supplierForEdit.getEmail());
            addressField.setText(supplierForEdit.getAddress());
            notesArea.setText(supplierForEdit.getNotes());
        }
    }

    @FXML
    private void handleSave() {
        if (validateInput()) {
            Supplier supplier = new Supplier(
                    idField.getText(),
                    nameField.getText().trim(),
                    contactPersonField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim(),
                    notesArea.getText().trim()
            );

            if (supplierForEdit != null) {
                supplierService.updateSupplier(supplierForEdit, supplier);
                showAlert("Успех", "Поставщик '" + supplier.getName() + "' успешно обновлен");
            } else {
                supplierService.addSupplier(supplier);
                showAlert("Успех", "Поставщик '" + supplier.getName() + "' успешно добавлен");
            }

            if (supplierController != null) {
                supplierController.refreshTable();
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
            errors.append("• Введите название поставщика\n");
        }

        if (contactPersonField.getText().trim().isEmpty()) {
            errors.append("• Введите контактное лицо\n");
        }

        if (phoneField.getText().trim().isEmpty()) {
            errors.append("• Введите телефон\n");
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