package org.example.controllers;

import org.example.models.Supplier;
import org.example.services.SupplierService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class SupplierController {
    @FXML private TableView<Supplier> supplierTable;
    @FXML private TableColumn<Supplier, String> idColumn;
    @FXML private TableColumn<Supplier, String> nameColumn;
    @FXML private TableColumn<Supplier, String> contactColumn;
    @FXML private TableColumn<Supplier, String> phoneColumn;
    @FXML private TableColumn<Supplier, String> emailColumn;

    @FXML private TextField searchField;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private SupplierService supplierService = new SupplierService();
    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        setupTable();
        updateButtonStates();

        supplierTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates());

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                supplierTable.setItems(supplierService.getAllSuppliers());
            } else {
                supplierTable.setItems(supplierService.getAllSuppliers().filtered(supplier ->
                        supplier.getName().toLowerCase().contains(newValue.toLowerCase()) ||
                                supplier.getContactPerson().toLowerCase().contains(newValue.toLowerCase()) ||
                                supplier.getPhone().contains(newValue)));
            }
        });
    }

    private void setupTable() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        contactColumn.setCellValueFactory(cellData -> cellData.getValue().contactPersonProperty());
        phoneColumn.setCellValueFactory(cellData -> cellData.getValue().phoneProperty());
        emailColumn.setCellValueFactory(cellData -> cellData.getValue().emailProperty());

        supplierTable.setItems(supplierService.getAllSuppliers());

        supplierTable.setRowFactory(tv -> {
            TableRow<Supplier> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEditSupplier();
                }
            });
            return row;
        });
    }

    private void updateButtonStates() {
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        boolean isSelected = selected != null;

        if (editButton != null) editButton.setDisable(!isSelected);
        if (deleteButton != null) deleteButton.setDisable(!isSelected);
    }

    @FXML
    private void handleAddSupplier() {
        try {
            System.out.println("=== Opening add_supplier form ===");

            URL fxmlUrl = getClass().getResource("/fxml/add_supplier.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            AddSupplierController controller = loader.getController();
            System.out.println("Controller created: " + controller);

            // ВАЖНО: Сначала устанавливаем service, потом остальное
            controller.setSupplierService(supplierService);
            controller.setSupplierForEdit(null);  // null для нового поставщика
            controller.setSupplierController(this);

            Stage stage = new Stage();
            stage.setTitle("Добавить нового поставщика");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(supplierTable.getScene().getWindow());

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
    private void handleEditSupplier() {
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                System.out.println("=== Opening edit_supplier form ===");

                URL fxmlUrl = getClass().getResource("/fxml/add_supplier.fxml");
                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent root = loader.load();

                AddSupplierController controller = loader.getController();
                System.out.println("Controller created: " + controller);

                // Сначала service, потом данные для редактирования
                controller.setSupplierService(supplierService);
                controller.setSupplierForEdit(selected);  // Указываем редактируемого поставщика
                controller.setSupplierController(this);

                Stage stage = new Stage();
                stage.setTitle("Редактировать поставщика: " + selected.getName());
                stage.setScene(new Scene(root));
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.initOwner(supplierTable.getScene().getWindow());

                stage.showAndWait();
                refreshTable();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Ошибка", "Не удалось открыть форму: " + e.getMessage());
            }
        } else {
            showAlert("Ошибка", "Выберите поставщика для редактирования");
        }
    }

    @FXML
    private void handleDeleteSupplier() {
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить поставщика: " + selected.getName());
            alert.setContentText("Вы уверены, что хотите удалить этого поставщика?");

            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            if (alert.showAndWait().get() == ButtonType.YES) {
                supplierService.deleteSupplier(selected);
                refreshTable();
                showAlert("Успех", "Поставщик '" + selected.getName() + "' успешно удален");
            }
        } else {
            showAlert("Ошибка", "Выберите поставщика для удаления");
        }
    }

    public void refreshTable() {
        supplierTable.refresh();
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