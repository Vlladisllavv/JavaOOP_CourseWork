package org.example.controllers;

import org.example.models.Reagent;
import org.example.services.DataAnalysisService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import java.util.Map;
import java.util.List;

public class AnalysisController {
    @FXML private TabPane analysisTabPane;

    // Вкладка 1: Взвешенные показатели
    @FXML private Tab weightedTab;
    @FXML private TableView<Map.Entry<String, Double>> weightedTable;
    @FXML private TableColumn<Map.Entry<String, Double>, String> reagentNameColumn;
    @FXML private TableColumn<Map.Entry<String, Double>, Double> scoreColumn;
    @FXML private BarChart<String, Number> weightedChart;

    // Вкладка 2: Прогнозирование
    @FXML private Tab predictionTab;
    @FXML private TableView<Map.Entry<String, Double>> predictionTable;
    @FXML private TableColumn<Map.Entry<String, Double>, String> predNameColumn;
    @FXML private TableColumn<Map.Entry<String, Double>, Double> predQuantityColumn;
    @FXML private Slider daysSlider;
    @FXML private Label daysLabel;

    // Вкладка 3: Кластеризация
    @FXML private Tab clusteringTab;
    @FXML private TextArea clusteringTextArea;

    // Вкладка 4: Оптимизация
    @FXML private Tab optimizationTab;
    @FXML private TextField budgetField;
    @FXML private TableView<Map.Entry<String, Double>> optimizationTable;
    @FXML private TableColumn<Map.Entry<String, Double>, String> optNameColumn;
    @FXML private TableColumn<Map.Entry<String, Double>, Double> optQuantityColumn;
    @FXML private Label totalCostLabel;

    // Вкладка 5: Поставщики
    @FXML private Tab suppliersTab;
    @FXML private TableView<Map.Entry<String, Double>> suppliersTable;
    @FXML private TableColumn<Map.Entry<String, Double>, String> supplierNameColumn;
    @FXML private TableColumn<Map.Entry<String, Double>, Double> supplierScoreColumn;
    @FXML private PieChart suppliersChart;

    private ObservableList<Reagent> reagents;
    private DataAnalysisService analysisService;

    public void setData(ObservableList<Reagent> reagents, DataAnalysisService service) {
        this.reagents = reagents;
        this.analysisService = service;
        initializeAnalysis();
    }

    @FXML
    private void initialize() {
        // Настройка слайдера
        daysSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            int days = newValue.intValue();
            daysLabel.setText(days + " дней");
            updatePrediction(days);
        });

        // Обработчик бюджета
        budgetField.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                double budget = Double.parseDouble(newValue);
                updateOptimization(budget);
            } catch (NumberFormatException e) {
                // Игнорируем нечисловой ввод
            }
        });
    }

    private void initializeAnalysis() {
        // 1. Взвешенные показатели
        updateWeightedScores();

        // 2. Прогнозирование (по умолчанию 30 дней)
        updatePrediction(30);

        // 3. Кластеризация
        updateClustering();

        // 4. Оптимизация (бюджет по умолчанию 10000)
        budgetField.setText("10000");
        updateOptimization(10000);

        // 5. Анализ поставщиков
        updateSuppliersAnalysis();
    }

    private void updateWeightedScores() {
        Map<String, Double> scores = analysisService.calculateWeightedScores(reagents);

        // Таблица
        ObservableList<Map.Entry<String, Double>> scoreList =
                FXCollections.observableArrayList(scores.entrySet());

        reagentNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey()));
        scoreColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getValue()).asObject());

        weightedTable.setItems(scoreList);

        // График
        weightedChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Оценка эффективности");

        for (Map.Entry<String, Double> entry : scores.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        weightedChart.getData().add(series);
    }

    private void updatePrediction(int days) {
        Map<String, Double> predictions = analysisService.predictConsumption(reagents, days);

        ObservableList<Map.Entry<String, Double>> predictionList =
                FXCollections.observableArrayList(predictions.entrySet());

        predNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey()));
        predQuantityColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getValue()).asObject());

        predictionTable.setItems(predictionList);
    }

    private void updateClustering() {
        Map<String, List<String>> clusters = analysisService.clusterReagents(reagents);

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : clusters.entrySet()) {
            sb.append("Кластер: ").append(entry.getKey()).append("\n");
            sb.append("Количество: ").append(entry.getValue().size()).append("\n");
            sb.append("Реактивы: ");

            for (String reagent : entry.getValue()) {
                sb.append(reagent).append(", ");
            }

            if (!entry.getValue().isEmpty()) {
                sb.delete(sb.length() - 2, sb.length()); // Удаляем последнюю запятую
            }

            sb.append("\n\n");
        }

        clusteringTextArea.setText(sb.toString());
    }

    private void updateOptimization(double budget) {
        Map<String, Double> recommendations = analysisService.optimizePurchases(reagents, budget);

        ObservableList<Map.Entry<String, Double>> optimizationList =
                FXCollections.observableArrayList(recommendations.entrySet());

        optNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey()));
        optQuantityColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getValue()).asObject());

        optimizationTable.setItems(optimizationList);

        // Расчет общей стоимости
        double totalCost = 0;
        for (Reagent reagent : reagents) {
            Double recommendedQty = recommendations.get(reagent.getName());
            if (recommendedQty != null) {
                totalCost += recommendedQty * reagent.getPrice();
            }
        }

        totalCostLabel.setText(String.format("%,.2f ₽", totalCost));
    }

    private void updateSuppliersAnalysis() {
        Map<String, Double> supplierScores = analysisService.analyzeSuppliers(reagents);

        // Таблица
        ObservableList<Map.Entry<String, Double>> supplierList =
                FXCollections.observableArrayList(supplierScores.entrySet());

        supplierNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey()));
        supplierScoreColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getValue()).asObject());

        suppliersTable.setItems(supplierList);

        // Круговая диаграмма
        suppliersChart.getData().clear();

        for (Map.Entry<String, Double> entry : supplierScores.entrySet()) {
            suppliersChart.getData().add(
                    new PieChart.Data(entry.getKey(), entry.getValue())
            );
        }
    }

    @FXML
    private void handleExportAnalysis() {
        // Можно добавить экспорт всех анализов в CSV
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Экспорт");
        alert.setHeaderText("Анализ данных");
        alert.setContentText("Функция экспорта будет реализована в следующей версии");
        alert.showAndWait();
    }

    @FXML
    private void handleClose() {
        analysisTabPane.getScene().getWindow().hide();
    }
}