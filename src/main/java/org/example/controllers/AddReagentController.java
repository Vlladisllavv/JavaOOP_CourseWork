package org.example.controllers;

import org.example.models.*;
import org.example.services.ReagentService;
import org.example.services.SupplierService;
import org.example.services.StorageService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;

public class AddReagentController {
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField formulaField;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> unitComboBox;
    @FXML private DatePicker arrivalDatePicker;
    @FXML private DatePicker expiryDatePicker;
    @FXML private ComboBox<Storage> storageComboBox;
    @FXML private ComboBox<Supplier> supplierComboBox;
    @FXML private TextField priceField;

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private Label categoryLabel;

    // Панели для специфических полей
    @FXML private VBox chemicalPanel;
    @FXML private TextField concentrationField;
    @FXML private ComboBox<String> purityComboBox;
    @FXML private ComboBox<String> hazardComboBox;

    @FXML private VBox biologicalPanel;
    @FXML private TextField organismField;
    @FXML private ComboBox<String> temperatureComboBox;
    @FXML private CheckBox sterileCheckBox;

    @FXML private VBox consumablePanel;
    @FXML private TextField materialField;
    @FXML private TextField sizeField;
    @FXML private CheckBox disposableCheckBox;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private ReagentService reagentService;
    private SupplierService supplierService;
    private StorageService storageService;
    private Reagent reagentForEdit;
    private MainController mainController;

    public void setReagentService(ReagentService service) {
        this.reagentService = service;
    }

    public void setSupplierService(SupplierService service) {
        this.supplierService = service;
    }

    public void setStorageService(StorageService service) {
        this.storageService = service;
    }

    public void setReagentForEdit(Reagent reagent) {
        this.reagentForEdit = reagent;
        populateFields(reagent);
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        // Инициализируем сервисы
        supplierService = new SupplierService();
        storageService = new StorageService();

        // Настройка ComboBox'ов
        unitComboBox.getItems().addAll("г", "мл", "л", "кг", "шт", "ед");
        unitComboBox.setValue("г");

        categoryComboBox.getItems().addAll("ХИМИЧЕСКИЙ", "БИОЛОГИЧЕСКИЙ", "РАСХОДНЫЙ");
        categoryComboBox.setValue("ХИМИЧЕСКИЙ");

        purityComboBox.getItems().addAll("чда", "хч", "осч", "тех.");
        purityComboBox.setValue("чда");

        hazardComboBox.getItems().addAll("1", "2", "3", "4", "5");
        hazardComboBox.setValue("3");

        temperatureComboBox.getItems().addAll("-196°C", "-80°C", "-20°C", "4°C", "комнатная");
        temperatureComboBox.setValue("4°C");

        // Настройка ComboBox для поставщиков
        supplierComboBox.setCellFactory(param -> new ListCell<Supplier>() {
            @Override
            protected void updateItem(Supplier item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });

        supplierComboBox.setButtonCell(new ListCell<Supplier>() {
            @Override
            protected void updateItem(Supplier item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });

        // Настройка ComboBox для складов
        storageComboBox.setCellFactory(param -> new ListCell<Storage>() {
            @Override
            protected void updateItem(Storage item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getLocation() + ")");
                }
            }
        });

        storageComboBox.setButtonCell(new ListCell<Storage>() {
            @Override
            protected void updateItem(Storage item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getLocation() + ")");
                }
            }
        });

        quantityField.setEditable(false); // ДОБАВЛЕНО
        quantityField.setText("100");

        // Загрузка данных
        loadSuppliers();
        loadStorages();

        // Настройка дат
        arrivalDatePicker.setValue(LocalDate.now());
        expiryDatePicker.setValue(LocalDate.now().plusYears(1));

        // Генерация ID если это новая запись
        idField.setText(generateId());

        // Обработчик смены категории
        categoryComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateCategoryPanel(newValue);
        });

        // Активируем панель химических реактивов по умолчанию
        updateCategoryPanel("ХИМИЧЕСКИЙ");
    }

    private void loadSuppliers() {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        supplierComboBox.getItems().setAll(suppliers);
        if (!suppliers.isEmpty()) {
            supplierComboBox.setValue(suppliers.get(0));
        }
    }

    private void loadStorages() {
        List<Storage> storages = storageService.getAllStorages();
        storageComboBox.getItems().setAll(storages);
        if (!storages.isEmpty()) {
            storageComboBox.setValue(storages.get(0));
        }
    }

    private void updateCategoryPanel(String category) {
        chemicalPanel.setVisible(false);
        biologicalPanel.setVisible(false);
        consumablePanel.setVisible(false);

        switch (category) {
            case "ХИМИЧЕСКИЙ":
                chemicalPanel.setVisible(true);
                categoryLabel.setText("ХИМИЧЕСКИЙ РЕАКТИВ");
                categoryLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                break;
            case "БИОЛОГИЧЕСКИЙ":
                biologicalPanel.setVisible(true);
                categoryLabel.setText("БИОЛОГИЧЕСКИЙ РЕАКТИВ");
                categoryLabel.setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                break;
            case "РАСХОДНЫЙ":
                consumablePanel.setVisible(true);
                categoryLabel.setText("РАСХОДНЫЙ МАТЕРИАЛ");
                categoryLabel.setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");
                break;
        }
    }

    private String generateId() {
        return "R" + System.currentTimeMillis();
    }

    private void populateFields(Reagent reagent) {
        if (reagent == null) {
            // Новая запись
            quantityField.setText("100");
            quantityField.setEditable(false);
            idField.setText(generateId());
            nameField.clear();
            formulaField.clear();
            quantityField.setText("100");
            unitComboBox.setValue("г");
            arrivalDatePicker.setValue(LocalDate.now());
            expiryDatePicker.setValue(LocalDate.now().plusYears(1));
            if (!storageComboBox.getItems().isEmpty()) {
                storageComboBox.setValue(storageComboBox.getItems().get(0));
            }
            if (!supplierComboBox.getItems().isEmpty()) {
                supplierComboBox.setValue(supplierComboBox.getItems().get(0));
            }
            priceField.setText("0");
            categoryComboBox.setValue("ХИМИЧЕСКИЙ");

            // Очистка специфических полей
            concentrationField.clear();
            purityComboBox.setValue("чда");
            hazardComboBox.setValue("3");
            organismField.clear();
            temperatureComboBox.setValue("4°C");
            sterileCheckBox.setSelected(false);
            materialField.clear();
            sizeField.clear();
            disposableCheckBox.setSelected(false);
        } else {
            // Редактирование существующей записи
            quantityField.setText(String.valueOf(reagent.getQuantity()));
            quantityField.setEditable(false);
            idField.setText(reagent.getId());
            nameField.setText(reagent.getName());
            formulaField.setText(reagent.getChemicalFormula());
            quantityField.setText(String.valueOf(reagent.getQuantity()));
            unitComboBox.setValue(reagent.getUnit());
            arrivalDatePicker.setValue(reagent.getArrivalDate());
            expiryDatePicker.setValue(reagent.getExpiryDate());

            // Находим склад и поставщика по имени
            if (reagent.getStorageLocation() != null && !reagent.getStorageLocation().isEmpty()) {
                Storage storage = storageService.getStorageByName(reagent.getStorageLocation());
                if (storage != null) {
                    storageComboBox.setValue(storage);
                }
            }

            if (reagent.getSupplier() != null && !reagent.getSupplier().isEmpty()) {
                Supplier supplier = supplierService.getSupplierByName(reagent.getSupplier());
                if (supplier != null) {
                    supplierComboBox.setValue(supplier);
                }
            }

            priceField.setText(String.valueOf(reagent.getPrice()));

            // Устанавливаем категорию и специфические поля
            if (reagent instanceof ChemicalReagent) {
                categoryComboBox.setValue("ХИМИЧЕСКИЙ");
                ChemicalReagent chem = (ChemicalReagent) reagent;
                concentrationField.setText(String.valueOf(chem.getConcentration()));
                purityComboBox.setValue(chem.getPurity());
                hazardComboBox.setValue(chem.getHazardClass());
            } else if (reagent instanceof BiologicalReagent) {
                categoryComboBox.setValue("БИОЛОГИЧЕСКИЙ");
                BiologicalReagent bio = (BiologicalReagent) reagent;
                organismField.setText(bio.getOrganismSource());
                temperatureComboBox.setValue(bio.getStorageTemperature());
                sterileCheckBox.setSelected(bio.isSterile());
            } else if (reagent instanceof Consumable) {
                categoryComboBox.setValue("РАСХОДНЫЙ");
                Consumable cons = (Consumable) reagent;
                materialField.setText(cons.getMaterial());
                sizeField.setText(cons.getSize());
                disposableCheckBox.setSelected(cons.isDisposable());
            }
        }
    }

    @FXML
    private void handleSave() {
        if (validateInput()) {
            Reagent reagent = createReagentFromFields();

            if (reagentForEdit != null) {
                reagentService.updateReagent(reagentForEdit, reagent);
                showAlert("Успех", "Реактив '" + reagent.getName() + "' успешно обновлен");
            } else {
                reagentService.addReagent(reagent);
                showAlert("Успех", "Реактив '" + reagent.getName() + "' успешно добавлен");
            }

            // Обновляем главную таблицу
            if (mainController != null) {
                mainController.refreshTable();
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
            errors.append("• Введите название реактива\n");
        }

        if (quantityField.getText().trim().isEmpty()) {
            errors.append("• Введите количество\n");
        } else {
            try {
                double qty = Double.parseDouble(quantityField.getText());
                if (qty <= 0) errors.append("• Количество должно быть положительным\n");
            } catch (NumberFormatException e) {
                errors.append("• Количество должно быть числом\n");
            }
        }

        if (priceField.getText().trim().isEmpty()) {
            errors.append("• Введите цену\n");
        } else {
            try {
                double price = Double.parseDouble(priceField.getText());
                if (price < 0) errors.append("• Цена не может быть отрицательной\n");
            } catch (NumberFormatException e) {
                errors.append("• Цена должна быть числом\n");
            }
        }

        if (arrivalDatePicker.getValue() == null) {
            errors.append("• Укажите дату поступления\n");
        }

        if (expiryDatePicker.getValue() == null) {
            errors.append("• Укажите срок годности\n");
        } else if (arrivalDatePicker.getValue() != null &&
                expiryDatePicker.getValue().isBefore(arrivalDatePicker.getValue())) {
            errors.append("• Срок годности не может быть раньше даты поступления\n");
        }

        if (storageComboBox.getValue() == null) {
            errors.append("• Выберите склад хранения\n");
        }

        if (supplierComboBox.getValue() == null) {
            errors.append("• Выберите поставщика\n");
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

    private Reagent createReagentFromFields() {
        String category = categoryComboBox.getValue();
        String storageLocation = storageComboBox.getValue() != null ?
                storageComboBox.getValue().getName() : "";
        String supplier = supplierComboBox.getValue() != null ?
                supplierComboBox.getValue().getName() : "";

        switch (category) {
            case "ХИМИЧЕСКИЙ":
                return new ChemicalReagent(
                        idField.getText(),
                        nameField.getText().trim(),
                        formulaField.getText().trim(),
                        Double.parseDouble(quantityField.getText()),
                        unitComboBox.getValue(),
                        arrivalDatePicker.getValue(),
                        expiryDatePicker.getValue(),
                        storageLocation,
                        supplier,
                        Double.parseDouble(priceField.getText()),
                        concentrationField.getText().isEmpty() ? 0 : Double.parseDouble(concentrationField.getText()),
                        purityComboBox.getValue(),
                        hazardComboBox.getValue()
                );

            case "БИОЛОГИЧЕСКИЙ":
                return new BiologicalReagent(
                        idField.getText(),
                        nameField.getText().trim(),
                        formulaField.getText().trim(),
                        Double.parseDouble(quantityField.getText()),
                        unitComboBox.getValue(),
                        arrivalDatePicker.getValue(),
                        expiryDatePicker.getValue(),
                        storageLocation,
                        supplier,
                        Double.parseDouble(priceField.getText()),
                        organismField.getText().trim(),
                        temperatureComboBox.getValue(),
                        sterileCheckBox.isSelected()
                );

            case "РАСХОДНЫЙ":
                return new Consumable(
                        idField.getText(),
                        nameField.getText().trim(),
                        formulaField.getText().trim(),
                        Double.parseDouble(quantityField.getText()),
                        unitComboBox.getValue(),
                        arrivalDatePicker.getValue(),
                        expiryDatePicker.getValue(),
                        storageLocation,
                        supplier,
                        Double.parseDouble(priceField.getText()),
                        materialField.getText().trim(),
                        sizeField.getText().trim(),
                        disposableCheckBox.isSelected()
                );

            default:
                return new Reagent(
                        idField.getText(),
                        nameField.getText().trim(),
                        formulaField.getText().trim(),
                        Double.parseDouble(quantityField.getText()),
                        unitComboBox.getValue(),
                        arrivalDatePicker.getValue(),
                        expiryDatePicker.getValue(),
                        storageLocation,
                        supplier,
                        Double.parseDouble(priceField.getText()),
                        category
                );
        }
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