package org.example.services;

import org.example.models.Reagent;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.*;

public class DataAnalysisService {

    // 1. Метод взвешенных показателей для анализа эффективности использования
    public Map<String, Double> calculateWeightedScores(ObservableList<Reagent> reagents) {
        Map<String, Double> scores = new HashMap<>();

        for (Reagent reagent : reagents) {
            double score = 0;

            // Вес 1: срок годности (чем ближе к истечению, тем ниже оценка)
            double expiryWeight = calculateExpiryWeight(reagent);
            score += expiryWeight * 0.4;

            // Вес 2: стоимость (чем дороже, тем важнее контроль)
            double costWeight = reagent.getTotalCost() / 10000.0; // нормализация
            if (costWeight > 1) costWeight = 1;
            score += costWeight * 0.3;

            // Вес 3: количество (чем меньше остаток, тем важнее)
            double quantityWeight = 1 - (reagent.getQuantity() / 1000.0);
            if (quantityWeight < 0) quantityWeight = 0;
            score += quantityWeight * 0.3;

            scores.put(reagent.getName(), score * 100); // в процентах
        }

        return scores;
    }

    private double calculateExpiryWeight(Reagent reagent) {
        if (reagent.getExpiryDate() == null) return 0.5;

        long totalDays = reagent.getArrivalDate().until(reagent.getExpiryDate()).getDays();
        long passedDays = reagent.getArrivalDate().until(java.time.LocalDate.now()).getDays();

        if (totalDays <= 0) return 0;
        double progress = (double) passedDays / totalDays;

        // Чем больше прогресс, тем ниже вес (ближе к истечению)
        return 1 - progress;
    }

    // 2. Линейная регрессия для прогнозирования расхода
    public Map<String, Double> predictConsumption(ObservableList<Reagent> reagents, int days) {
        Map<String, Double> predictions = new HashMap<>();

        LocalDate today = LocalDate.now();

        for (Reagent reagent : reagents) {
            // Проверяем наличие необходимых данных
            if (reagent.getArrivalDate() == null) {
                continue; // пропускаем если нет даты поступления
            }

            // Количество дней с момента поступления
            long daysSinceArrival = reagent.getArrivalDate().until(today).getDays();

            // Проверяем валидность данных
            if (daysSinceArrival <= 0) {
                // Если реактив поступил сегодня или в будущем, прогнозируем что расход будет медленным
                predictions.put(reagent.getName(), reagent.getQuantity() * 0.9); // предполагаем 10% расход
                continue;
            }

            // Рассчитываем средний дневной расход
            // Предполагаем, что изначально было больше (или равно текущему)
            // Если не знаем начальное количество, используем эмпирическое правило
            double initialQuantity = reagent.getQuantity() * 2; // предполагаем начальное в 2 раза больше
            double dailyConsumption = (initialQuantity - reagent.getQuantity()) / daysSinceArrival;

            // Если расход отрицательный или слишком маленький, устанавливаем минимальный
            if (dailyConsumption <= 0) {
                dailyConsumption = reagent.getQuantity() * 0.001; // 0.1% в день
            }

            // Рассчитываем прогноз
            double predicted = reagent.getQuantity() - (dailyConsumption * days);
            predictions.put(reagent.getName(), Math.max(predicted, 0));
        }

        return predictions;
    }

    // 3. Кластеризация по категориям и стоимости (упрощенная)
    public Map<String, List<String>> clusterReagents(ObservableList<Reagent> reagents) {
        Map<String, List<String>> clusters = new HashMap<>();
        clusters.put("ВЫСОКАЯ_СТОИМОСТЬ", new ArrayList<>());
        clusters.put("СРЕДНЯЯ_СТОИМОСТЬ", new ArrayList<>());
        clusters.put("НИЗКАЯ_СТОИМОСТЬ", new ArrayList<>());

        for (Reagent reagent : reagents) {
            double cost = reagent.getTotalCost();
            if (cost > 10000) {
                clusters.get("ВЫСОКАЯ_СТОИМОСТЬ").add(reagent.getName());
            } else if (cost > 1000) {
                clusters.get("СРЕДНЯЯ_СТОИМОСТЬ").add(reagent.getName());
            } else {
                clusters.get("НИЗКАЯ_СТОИМОСТЬ").add(reagent.getName());
            }
        }

        return clusters;
    }

    // 4. Оптимизация закупок (линейное программирование - упрощенный вариант)
    public Map<String, Double> optimizePurchases(ObservableList<Reagent> reagents, double budget) {
        Map<String, Double> recommendations = new HashMap<>();
        double remainingBudget = budget;

        // Приоритет: просроченные -> с малым запасом -> остальные
        List<Reagent> priorityList = new ArrayList<>(reagents);
        priorityList.sort((r1, r2) -> {
            if (r1.isExpired() && !r2.isExpired()) return -1;
            if (!r1.isExpired() && r2.isExpired()) return 1;

            double shortage1 = 1000 - r1.getQuantity(); // целевой запас 1000 единиц
            double shortage2 = 1000 - r2.getQuantity();

            return Double.compare(shortage2, shortage1); // сортировка по нехватке
        });

        for (Reagent reagent : priorityList) {
            double needed = 1000 - reagent.getQuantity();
            if (needed > 0 && remainingBudget > 0) {
                double costToBuy = needed * reagent.getPrice();
                double canBuy = Math.min(costToBuy, remainingBudget);
                double quantityToBuy = canBuy / reagent.getPrice();

                if (quantityToBuy > 0) {
                    recommendations.put(reagent.getName(), quantityToBuy);
                    remainingBudget -= canBuy;
                }
            }
        }

        return recommendations;
    }

    // 5. Анализ эффективности поставщиков
    public Map<String, Double> analyzeSuppliers(ObservableList<Reagent> reagents) {
        Map<String, Double> supplierScores = new HashMap<>();
        Map<String, Integer> supplierCount = new HashMap<>();
        Map<String, Double> supplierTotalCost = new HashMap<>();

        for (Reagent reagent : reagents) {
            String supplier = reagent.getSupplier();
            supplierCount.put(supplier, supplierCount.getOrDefault(supplier, 0) + 1);
            supplierTotalCost.put(supplier,
                    supplierTotalCost.getOrDefault(supplier, 0.0) + reagent.getPrice());
        }

        // Оценка: чем больше товаров и ниже средняя цена, тем выше оценка
        for (String supplier : supplierCount.keySet()) {
            int count = supplierCount.get(supplier);
            double totalCost = supplierTotalCost.get(supplier);
            double avgPrice = totalCost / count;

            // Нормализация (чем ниже цена и больше товаров, тем лучше)
            double score = (10000 / avgPrice) * count;
            supplierScores.put(supplier, score);
        }

        return supplierScores;
    }
}