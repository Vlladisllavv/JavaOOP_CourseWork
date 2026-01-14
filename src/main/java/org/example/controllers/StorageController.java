package org.example.controllers;

import org.example.models.Storage;
import org.example.services.StorageService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class StorageController {
    @FXML private TableView<Storage> storageTable;
    @FXML private TableColumn<Storage, String> idColumn;
    @FXML private TableColumn<Storage, String> nameColumn;
    @FXML private TableColumn<Storage, String> locationColumn;
    @FXML private TableColumn<Storage, String> temperatureColumn;
    @FXML private TableColumn<Storage, Number> capacityColumn;

    @FXML private TextField searchField;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private StorageService storageService = new StorageService();
    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        setupTable();
        updateButtonStates();

        storageTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates());

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                storageTable.setItems(storageService.getAllStorages());
            } else {
                storageTable.setItems(storageService.getAllStorages().filtered(storage ->
                        storage.getName().toLowerCase().contains(newValue.toLowerCase()) ||
                                storage.getLocation().toLowerCase().contains(newValue.toLowerCase()) ||
                                storage.getTemperature().contains(newValue)));
            }
        });
    }

    private void setupTable() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        locationColumn.setCellValueFactory(cellData -> cellData.getValue().locationProperty());
        temperatureColumn.setCellValueFactory(cellData -> cellData.getValue().temperatureProperty());
        capacityColumn.setCellValueFactory(cellData -> cellData.getValue().capacityProperty());

        storageTable.setItems(storageService.getAllStorages());

        storageTable.setRowFactory(tv -> {
            TableRow<Storage> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEditStorage();
                }
            });
            return row;
        });
    }

    private void updateButtonStates() {
        Storage selected = storageTable.getSelectionModel().getSelectedItem();
        boolean isSelected = selected != null;

        if (editButton != null) editButton.setDisable(!isSelected);
        if (deleteButton != null) deleteButton.setDisable(!isSelected);
    }

    @FXML
    private void handleAddStorage() {
        try {
            System.out.println("=== Opening add_storage form ===");

            URL fxmlUrl = getClass().getResource("/fxml/add_storage.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            AddStorageController controller = loader.getController();
            System.out.println("Controller created: " + controller);

            // ВАЖНО: Сначала устанавливаем service, потом остальное
            controller.setStorageService(storageService);
            controller.setStorageForEdit(null);  // null для нового склада
            controller.setStorageController(this);

            Stage stage = new Stage();
            stage.setTitle("Добавить новый склад");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(storageTable.getScene().getWindow());

            System.out.println("Showing stage...");
            stage.showAndWait();
            System.out.println("Stage closed");

            refreshTable();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditStorage() {
        Storage selected = storageTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                System.out.println("=== Opening edit_storage form ===");

                URL fxmlUrl = getClass().getResource("/fxml/add_storage.fxml");
                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent root = loader.load();

                AddStorageController controller = loader.getController();
                System.out.println("Controller created: " + controller);

                // Сначала service, потом данные для редактирования
                controller.setStorageService(storageService);
                controller.setStorageForEdit(selected);  // Указываем редактируемый склад
                controller.setStorageController(this);

                Stage stage = new Stage();
                stage.setTitle("Редактировать склад: " + selected.getName());
                stage.setScene(new Scene(root));
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.initOwner(storageTable.getScene().getWindow());

                stage.showAndWait();
                refreshTable();

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Ошибка", "Не удалось открыть форму: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите склад для редактирования");
        }
    }

    @FXML
    private void handleDeleteStorage() {
        Storage selected = storageTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить склад: " + selected.getName());
            alert.setContentText("Вы уверены, что хотите удалить этот склад?");

            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            if (alert.showAndWait().get() == ButtonType.YES) {
                storageService.deleteStorage(selected);
                refreshTable();
                showAlert("Успех", "Склад '" + selected.getName() + "' успешно удален");
            }
        } else {
            showAlert("Ошибка", "Выберите склад для удаления");
        }
    }

    public void refreshTable() {
        storageTable.refresh();
        updateButtonStates();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}