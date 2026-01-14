package org.example.controllers;

import org.example.models.*;
import org.example.services.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

public class MainController {
    @FXML private TableView<Reagent> reagentTable;
    @FXML private TableColumn<Reagent, String> idColumn;
    @FXML private TableColumn<Reagent, String> nameColumn;
    @FXML private TableColumn<Reagent, String> formulaColumn;
    @FXML private TableColumn<Reagent, Double> quantityColumn;
    @FXML private TableColumn<Reagent, LocalDate> expiryColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> sortComboBox;

    @FXML private Label totalCountLabel;
    @FXML private Label totalValueLabel;
    @FXML private Label expiredCountLabel;
    @FXML private Label lowStockLabel;

    @FXML private PieChart categoryChart;
    @FXML private BarChart<String, Number> expiryChart;

    @FXML private MenuItem editMenuItem;
    @FXML private MenuItem deleteMenuItem;
    @FXML private MenuItem duplicateMenuItem;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private ReagentService reagentService;
    private DataAnalysisService analysisService;
    private FilteredList<Reagent> filteredData;
    private DocumentService documentService;

    @FXML
    private void initialize() {
        reagentService = new ReagentService();
        analysisService = new DataAnalysisService();
        documentService = new DocumentService(reagentService);

        setupTable();
        setupFilters();
        setupCharts();
        updateStatistics();
        setupKeyboardShortcuts();
        updateButtonStates();
    }

    private void setupTable() {
        // Настройка колонок
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        formulaColumn.setCellValueFactory(cellData -> cellData.getValue().chemicalFormulaProperty());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        expiryColumn.setCellValueFactory(cellData -> cellData.getValue().expiryDateProperty());

        // Цвет строк для просроченных
        reagentTable.setRowFactory(tv -> new TableRow<Reagent>() {
            @Override
            protected void updateItem(Reagent item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.isExpired()) {
                    setStyle("-fx-background-color: #ffcccc;"); // красный для просроченных
                } else if (item.getQuantity() < 100) {
                    setStyle("-fx-background-color: #fff3cd;"); // желтый для заканчивающихся
                } else {
                    setStyle("");
                }
            }
        });

        // Двойной клик для редактирования
        reagentTable.setRowFactory(tv -> {
            TableRow<Reagent> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Reagent selected = row.getItem();
                    handleEditReagent(selected);
                }
            });
            return row;
        });

        // Инициализация фильтрованного списка
        filteredData = new FilteredList<>(reagentService.getAllReagents(), p -> true);
        SortedList<Reagent> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(reagentTable.comparatorProperty());
        reagentTable.setItems(sortedData);

        // Обновление состояния кнопок при выборе строки
        reagentTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates());
    }

    private void setupFilters() {
        // Категории для фильтра
        categoryFilter.setItems(FXCollections.observableArrayList(
                "ВСЕ", "ХИМИЧЕСКИЕ", "БИОЛОГИЧЕСКИЕ", "РАСХОДНЫЕ"
        ));
        categoryFilter.setValue("ВСЕ");

        // Сортировка
        sortComboBox.setItems(FXCollections.observableArrayList(
                "По названию (А-Я)", "По названию (Я-А)",
                "По сроку годности", "По количеству", "По поставщику"
        ));
        sortComboBox.setValue("По названию (А-Я)");

        // Обработчики
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(reagent -> {
                if (newValue == null || newValue.isEmpty()) return true;

                String lowerCaseFilter = newValue.toLowerCase();
                return reagent.getName().toLowerCase().contains(lowerCaseFilter) ||
                        reagent.getChemicalFormula().toLowerCase().contains(lowerCaseFilter) ||
                        reagent.getSupplier().toLowerCase().contains(lowerCaseFilter) ||
                        reagent.getId().toLowerCase().contains(lowerCaseFilter);
            });
            updateStatistics();
            updateCharts();
        });

        categoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(reagent -> {
                if (newValue.equals("ВСЕ")) return true;

                String category = reagent.getCategory();
                return (newValue.equals("ХИМИЧЕСКИЕ") && category.equals("CHEMICAL")) ||
                        (newValue.equals("БИОЛОГИЧЕСКИЕ") && category.equals("BIOLOGICAL")) ||
                        (newValue.equals("РАСХОДНЫЕ") && category.equals("CONSUMABLE"));
            });
            updateStatistics();
            updateCharts();
        });

        sortComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            reagentTable.getSortOrder().clear();

            switch (newValue) {
                case "По названию (А-Я)":
                    nameColumn.setSortType(TableColumn.SortType.ASCENDING);
                    reagentTable.getSortOrder().add(nameColumn);
                    break;
                case "По названию (Я-А)":
                    nameColumn.setSortType(TableColumn.SortType.DESCENDING);
                    reagentTable.getSortOrder().add(nameColumn);
                    break;
                case "По сроку годности":
                    expiryColumn.setSortType(TableColumn.SortType.ASCENDING);
                    reagentTable.getSortOrder().add(expiryColumn);
                    break;
                case "По количеству":
                    quantityColumn.setSortType(TableColumn.SortType.ASCENDING);
                    reagentTable.getSortOrder().add(quantityColumn);
                    break;
            }
        });
    }

    private void setupCharts() {
        // Круговая диаграмма по категориям
        updateCharts();
    }

    private void setupKeyboardShortcuts() {
        // Горячие клавиши
        Scene scene = reagentTable.getScene();
        if (scene != null) {
            // Ctrl+E для редактирования
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.E, KeyCombination.CONTROL_DOWN),
                    this::handleEditReagentAction
            );

            // Delete для удаления
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.DELETE),
                    this::handleDeleteReagentAction
            );

            // Ctrl+N для добавления
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN),
                    this::handleAddReagent
            );
        }
    }

    private void handleEditReagentAction() {
        Reagent selected = reagentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleEditReagent(selected);
        }
    }

    private void handleDeleteReagentAction() {
        Reagent selected = reagentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleDeleteReagent(selected);
        }
    }

    private void updateButtonStates() {
        Reagent selected = reagentTable.getSelectionModel().getSelectedItem();
        boolean isSelected = selected != null;

        if (editButton != null) {
            editButton.setDisable(!isSelected);
        }
        if (deleteButton != null) {
            deleteButton.setDisable(!isSelected);
        }
        if (editMenuItem != null) {
            editMenuItem.setDisable(!isSelected);
        }
        if (deleteMenuItem != null) {
            deleteMenuItem.setDisable(!isSelected);
        }
        if (duplicateMenuItem != null) {
            duplicateMenuItem.setDisable(!isSelected);
        }
    }

    private void updateCharts() {
        // Обновление круговой диаграммы
        categoryChart.getData().clear();

        long chemicalCount = filteredData.stream()
                .filter(r -> r.getCategory().equals("CHEMICAL"))
                .count();
        long biologicalCount = filteredData.stream()
                .filter(r -> r.getCategory().equals("BIOLOGICAL"))
                .count();
        long consumableCount = filteredData.stream()
                .filter(r -> r.getCategory().equals("CONSUMABLE"))
                .count();

        categoryChart.getData().add(new PieChart.Data("Химические", chemicalCount));
        categoryChart.getData().add(new PieChart.Data("Биологические", biologicalCount));
        categoryChart.getData().add(new PieChart.Data("Расходные", consumableCount));

        // Обновление гистограммы по срокам
        expiryChart.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Количество реактивов");

        series.getData().add(new XYChart.Data<>("Химические", chemicalCount));
        series.getData().add(new XYChart.Data<>("Биологические", biologicalCount));
        series.getData().add(new XYChart.Data<>("Расходные", consumableCount));

        expiryChart.getData().add(series);
    }

    private void updateStatistics() {
        int total = filteredData.size();
        double totalValue = filteredData.stream()
                .mapToDouble(Reagent::getTotalCost)
                .sum();
        long expired = filteredData.stream()
                .filter(Reagent::isExpired)
                .count();
        long lowStock = filteredData.stream()
                .filter(r -> r.getQuantity() < 100)
                .count();

        totalCountLabel.setText(String.valueOf(total));
        totalValueLabel.setText(String.format("%,.2f ₽", totalValue));
        expiredCountLabel.setText(String.valueOf(expired));
        lowStockLabel.setText(String.valueOf(lowStock));
    }

    @FXML
    private void handleAddReagent() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_reagent.fxml"));
            Parent root = loader.load();

            AddReagentController controller = loader.getController();
            controller.setReagentService(reagentService);
            controller.setSupplierService(new SupplierService()); // ДОБАВЛЕНО
            controller.setStorageService(new StorageService());   // ДОБАВЛЕНО
            controller.setReagentForEdit(null);
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Добавить новый реактив");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму добавления: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditReagent() {
        Reagent selected = reagentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleEditReagent(selected);
        } else {
            showAlert("Ошибка", "Выберите реактив для редактирования");
        }
    }

    private void handleEditReagent(Reagent reagent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_reagent.fxml"));
            Parent root = loader.load();

            AddReagentController controller = loader.getController();
            controller.setReagentService(reagentService);
            controller.setSupplierService(new SupplierService()); // ДОБАВЛЕНО
            controller.setStorageService(new StorageService());   // ДОБАВЛЕНО
            controller.setReagentForEdit(reagent);
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Редактировать реактив: " + reagent.getName());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму редактирования: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteReagent() {
        Reagent selected = reagentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleDeleteReagent(selected);
        } else {
            showAlert("Ошибка", "Выберите реактив для удаления");
        }
    }

    private void handleDeleteReagent(Reagent reagent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удалить реактив: " + reagent.getName());
        alert.setContentText("Вы уверены, что хотите удалить этот реактив?\nЭто действие нельзя отменить.");

        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

        if (alert.showAndWait().get() == ButtonType.YES) {
            reagentService.deleteReagent(reagent);
            refreshTable();
            showAlert("Успех", "Реактив '" + reagent.getName() + "' успешно удален");
        }
    }

    @FXML
    private void handleManageDocuments() {
        try {
            // Создаем контроллер вручную
            DocumentsController controller = new DocumentsController();

            // Устанавливаем сервисы ДО загрузки FXML
            controller.setDocumentService(documentService);
            controller.setReagentService(reagentService);
            controller.setMainController(this);

            // Загружаем FXML с уже созданным контроллером
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/documents.fxml"));
            loader.setController(controller); // Устанавливаем контроллер вручную
            Parent root = loader.load();

            // После загрузки FXML вызываем инициализацию
            controller.setupTable(); // ДОБАВИТЬ ЭТУ СТРОЧКУ

            Stage stage = new Stage();
            stage.setTitle("Управление документами");
            stage.setScene(new Scene(root, 800, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть управление документами: " + e.getMessage());
        }
    }

    @FXML
    private void handleDuplicateReagent() {
        Reagent selected = reagentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleDuplicateReagent(selected);
        }
    }

    private void handleDuplicateReagent(Reagent original) {
        try {
            // Создаем копию реактива
            Reagent copy = createCopyOfReagent(original);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_reagent.fxml"));
            Parent root = loader.load();

            AddReagentController controller = loader.getController();
            controller.setReagentService(reagentService);
            controller.setSupplierService(new SupplierService()); // ДОБАВЛЕНО
            controller.setStorageService(new StorageService());   // ДОБАВЛЕНО
            controller.setReagentForEdit(copy); // Передаем копию для редактирования
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Создать копию: " + original.getName());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось создать копию: " + e.getMessage());
        }
    }

    private Reagent createCopyOfReagent(Reagent original) {
        // Создаем новую копию с уникальным ID
        Reagent copy = null;

        if (original instanceof ChemicalReagent) {
            ChemicalReagent chem = (ChemicalReagent) original;
            copy = new ChemicalReagent(
                    generateNewId(),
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
            copy = new BiologicalReagent(
                    generateNewId(),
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
            copy = new Consumable(
                    generateNewId(),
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
            // Базовый класс Reagent
            copy = new Reagent(
                    generateNewId(),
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

        return copy;
    }

    private String generateNewId() {
        return "R" + System.currentTimeMillis();
    }

    @FXML
    private void handleShowAnalysis() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/analysis.fxml"));
            Parent root = loader.load();

            AnalysisController controller = loader.getController();
            controller.setData(reagentService.getAllReagents(), analysisService);

            Stage stage = new Stage();
            stage.setTitle("Анализ данных");
            stage.setScene(new Scene(root, 800, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExportCSV() {
        FileStorageService exportService = new FileStorageService();
        exportService.exportToCSV(reagentService.getAllReagents(), "reagents_export.csv");
        showAlert("Экспорт", "Данные экспортированы в файл reagents_export.csv");
    }

    @FXML
    private void handleShowExpired() {
        filteredData.setPredicate(Reagent::isExpired);
        updateStatistics();
        updateCharts();
        categoryFilter.setValue("ВСЕ");
    }

    @FXML
    private void handleShowLowStock() {
        filteredData.setPredicate(r -> r.getQuantity() < 100);
        updateStatistics();
        updateCharts();
        categoryFilter.setValue("ВСЕ");
    }

    @FXML
    private void handleResetFilters() {
        filteredData.setPredicate(r -> true);
        searchField.clear();
        categoryFilter.setValue("ВСЕ");
        sortComboBox.setValue("По названию (А-Я)");
        updateStatistics();
        updateCharts();
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("О программе");
        alert.setHeaderText("Система учета реактивов в лаборатории");
        alert.setContentText("Версия 1.0\nКурсовая работа по ООП\n\nФункционал:\n• Учет реактивов (CRUD)\n• Поиск и фильтрация\n• Анализ данных\n• Экспорт в CSV\n• Автосохранение");
        alert.showAndWait();
    }

    @FXML
    private void handleManageSuppliers() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/suppliers.fxml"));
            Parent root = loader.load();

            SupplierController controller = loader.getController();
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Управление поставщиками");
            stage.setScene(new Scene(root, 800, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть управление поставщиками: " + e.getMessage());
        }
    }

    @FXML
    private void handleManageStorages() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/storages.fxml"));
            Parent root = loader.load();

            StorageController controller = loader.getController();
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Управление складами");
            stage.setScene(new Scene(root, 800, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть управление складами: " + e.getMessage());
        }
    }

    public void refreshTable() {
        reagentTable.refresh();
        updateStatistics();
        updateCharts();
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