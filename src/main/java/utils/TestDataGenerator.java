package org.example.utils;

import org.example.models.*;
import org.example.services.ReagentService;
import org.example.services.StorageService;
import org.example.services.SupplierService;
import java.time.LocalDate;
import java.util.Random;

public class TestDataGenerator {

    private static final Random random = new Random();
    private static final String[] SUPPLIER_NAMES = {
            "ООО 'ХимСнаб'", "ЗАО 'БиоЛаб'", "АО 'МедТех'",
            "ИП 'Лаборатория+''", "НПО 'Научные Реактивы'"
    };

    private static final String[] CONTACT_PERSONS = {
            "Иванов И.И.", "Петрова А.С.", "Сидоров В.К.",
            "Козлова М.П.", "Николаев Д.А."
    };

    private static final String[] STORAGE_NAMES = {
            "Основной склад", "Холодильный склад", "Морозильная камера",
            "Карантинная зона", "Склад расходных материалов"
    };

    private static final String[] STORAGE_LOCATIONS = {
            "Корпус А, комната 101", "Корпус Б, подвал",
            "Корпус В, 2 этаж", "Изолированная комната 205",
            "Корпус Г, цокольный этаж"
    };

    private static final String[] REAGENT_NAMES = {
            "Ацетон", "Этанол", "Хлороформ", "Метанол", "Бензол",
            "Глицерин", "Формальдегид", "Серная кислота", "Соляная кислота",
            "Азотная кислота", "Гидроксид натрия", "Гидроксид калия",
            "Пероксид водорода", "Аммиак", "Уксусная кислота",
            "Фенол", "Толуол", "Ксилол", "Гексан", "Гептан",
            "Этилацетат", "Ацетонитрил", "ДМСО", "ДМФА", "ТГФ"
    };

    private static final String[] CHEMICAL_FORMULAS = {
            "C3H6O", "C2H5OH", "CHCl3", "CH3OH", "C6H6",
            "C3H8O3", "CH2O", "H2SO4", "HCl", "HNO3",
            "NaOH", "KOH", "H2O2", "NH3", "CH3COOH",
            "C6H5OH", "C7H8", "C8H10", "C6H14", "C7H16",
            "C4H8O2", "C2H3N", "C2H6OS", "C3H7NO", "C4H8O"
    };

    private static final String[] UNITS = {"г", "кг", "мл", "л", "шт"};
    private static final String[] CATEGORIES = {"CHEMICAL", "BIOLOGICAL", "CONSUMABLE"};

    public static void generateAllTestData() {
        System.out.println("=== Генерация тестовых данных ===");

        // Генерация поставщиков
        generateSuppliers();

        // Генерация складов
        generateStorages();

        // Генерация реактивов
        generateReagents();

        System.out.println("✅ Тестовые данные успешно сгенерированы!");
        System.out.println("• 5 поставщиков");
        System.out.println("• 5 складов");
        System.out.println("• 100 реактивов");
    }

    private static void generateSuppliers() {
        System.out.println("Генерация поставщиков...");
        SupplierService supplierService = new SupplierService();

        for (int i = 0; i < 5; i++) {
            Supplier supplier = new Supplier(
                    "SUP-" + (1000 + i),
                    SUPPLIER_NAMES[i],
                    CONTACT_PERSONS[i],
                    generatePhone(),
                    "contact@" + SUPPLIER_NAMES[i].replaceAll("[^a-zA-Z]", "").toLowerCase() + ".ru",
                    generateAddress(),
                    "Поставщик лабораторных реактивов и оборудования. " +
                            "Специализация: " + (i % 2 == 0 ? "химические реактивы" : "биологические материалы")
            );
            supplierService.addSupplier(supplier);
            System.out.println("  ✓ Создан поставщик: " + supplier.getName());
        }
    }

    private static void generateStorages() {
        System.out.println("Генерация складов...");
        StorageService storageService = new StorageService();

        String[] temperatures = {
                "комнатная температура", "4°C (холодильник)",
                "-20°C", "-80°C", "сухое место"
        };

        for (int i = 0; i < 5; i++) {
            Storage storage = new Storage(
                    "STO-" + (2000 + i),
                    STORAGE_NAMES[i],
                    STORAGE_LOCATIONS[i],
                    temperatures[i],
                    1000 + random.nextInt(9000), // вместимость от 1000 до 10000
                    (i == 0 ? "Основное хранилище для большинства реактивов. " :
                            i == 1 ? "Холодильное оборудование для термочувствительных материалов. " :
                                    i == 2 ? "Морозильная камера для длительного хранения. " :
                                            i == 3 ? "Изолированная зона для карантина новых поставок. " :
                                                    "Специализированный склад для расходных материалов.")
            );
            storageService.addStorage(storage);
            System.out.println("  ✓ Создан склад: " + storage.getName());
        }
    }

    private static void generateReagents() {
        System.out.println("Генерация реактивов (100 штук)...");
        ReagentService reagentService = new ReagentService();

        for (int i = 1; i <= 100; i++) {
            Reagent reagent = createRandomReagent(i);
            reagentService.addReagent(reagent);

            if (i % 10 == 0) {
                System.out.println("  ✓ Создано реактивов: " + i);
            }
        }
    }

    private static Reagent createRandomReagent(int index) {
        String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
        LocalDate arrivalDate = LocalDate.now().minusDays(random.nextInt(365));
        LocalDate expiryDate = arrivalDate.plusDays(180 + random.nextInt(540));

        switch (category) {
            case "CHEMICAL":
                return createChemicalReagent(index, arrivalDate, expiryDate);
            case "BIOLOGICAL":
                return createBiologicalReagent(index, arrivalDate, expiryDate);
            case "CONSUMABLE":
                return createConsumable(index, arrivalDate, expiryDate);
            default:
                return createBasicReagent(index, arrivalDate, expiryDate, category);
        }
    }

    private static ChemicalReagent createChemicalReagent(int index, LocalDate arrival, LocalDate expiry) {
        String name = REAGENT_NAMES[random.nextInt(REAGENT_NAMES.length)];
        String formula = CHEMICAL_FORMULAS[random.nextInt(CHEMICAL_FORMULAS.length)];

        return new ChemicalReagent(
                "R-" + (3000 + index),
                name + " " + getPurityLabel(),
                formula,
                50 + random.nextDouble() * 4950, // количество от 50 до 5000
                UNITS[random.nextInt(UNITS.length)],
                arrival,
                expiry,
                "STO-" + (2000 + random.nextInt(5)),
                "SUP-" + (1000 + random.nextInt(5)),
                10 + random.nextDouble() * 990, // цена от 10 до 1000
                0.95 + random.nextDouble() * 0.05, // концентрация 95-100%
                getRandomPurity(),
                getRandomHazardClass()
        );
    }

    private static BiologicalReagent createBiologicalReagent(int index, LocalDate arrival, LocalDate expiry) {
        String[] organisms = {"E. coli", "S. cerevisiae", "H. sapiens", "M. musculus", "A. thaliana"};
        String[] storageTemps = {"-80°C", "-20°C", "4°C", "комнатная температура"};

        return new BiologicalReagent(
                "R-" + (3000 + index),
                "Биологический реактив " + index,
                "CxHyNzOw",
                10 + random.nextDouble() * 490, // количество от 10 до 500
                "мл",
                arrival,
                expiry,
                "STO-" + (2000 + random.nextInt(5)),
                "SUP-" + (1000 + random.nextInt(5)),
                50 + random.nextDouble() * 1950, // цена от 50 до 2000
                organisms[random.nextInt(organisms.length)],
                storageTemps[random.nextInt(storageTemps.length)],
                random.nextBoolean()
        );
    }

    private static Consumable createConsumable(int index, LocalDate arrival, LocalDate expiry) {
        String[] materials = {"пластик", "стекло", "металл", "бумага", "текстиль"};
        String[] sizes = {"S", "M", "L", "XL", "стандарт"};

        return new Consumable(
                "R-" + (3000 + index),
                "Расходный материал " + index,
                "-",
                100 + random.nextDouble() * 4900, // количество от 100 до 5000
                "шт",
                arrival,
                expiry,
                "STO-" + (2000 + random.nextInt(5)),
                "SUP-" + (1000 + random.nextInt(5)),
                1 + random.nextDouble() * 99, // цена от 1 до 100
                materials[random.nextInt(materials.length)],
                sizes[random.nextInt(sizes.length)],
                random.nextBoolean()
        );
    }

    private static Reagent createBasicReagent(int index, LocalDate arrival, LocalDate expiry, String category) {
        return new Reagent(
                "R-" + (3000 + index),
                "Реактив " + index,
                "Формула-" + index,
                100 + random.nextDouble() * 900, // количество от 100 до 1000
                UNITS[random.nextInt(UNITS.length)],
                arrival,
                expiry,
                "STO-" + (2000 + random.nextInt(5)),
                "SUP-" + (1000 + random.nextInt(5)),
                5 + random.nextDouble() * 495, // цена от 5 до 500
                category
        );
    }

    // Вспомогательные методы
    private static String generatePhone() {
        return "+7 (" + (900 + random.nextInt(100)) + ") " +
                (100 + random.nextInt(900)) + "-" +
                (10 + random.nextInt(90)) + "-" +
                (10 + random.nextInt(90));
    }

    private static String generateAddress() {
        String[] cities = {"Москва", "Санкт-Петербург", "Новосибирск", "Екатеринбург", "Казань"};
        String[] streets = {"ул. Ленина", "пр. Мира", "ул. Советская", "ул. Победы", "пр. Науки"};

        return cities[random.nextInt(cities.length)] + ", " +
                streets[random.nextInt(streets.length)] + ", " +
                (1 + random.nextInt(200));
    }

    private static String getPurityLabel() {
        String[] purities = {"тех.", "ч.", "ч.д.а.", "х.ч.", "ос.ч."};
        return purities[random.nextInt(purities.length)];
    }

    private static String getRandomPurity() {
        double purity = 0.95 + random.nextDouble() * 0.05;
        return String.format("%.3f", purity);
    }

    private static String getRandomHazardClass() {
        String[] classes = {"I", "II", "III", "IV", "неопасный"};
        return classes[random.nextInt(classes.length)];
    }

    // Метод для запуска из Main
    public static void main(String[] args) {
        System.out.println("🚀 Запуск генератора тестовых данных...");
        generateAllTestData();
    }
}