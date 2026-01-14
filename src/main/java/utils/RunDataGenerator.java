package utils;

public class RunDataGenerator {
    public static void main(String[] args) {
        System.out.println("=== Генерация тестовых данных ===");
        org.example.utils.TestDataGenerator.generateAllTestData();
        System.out.println("✅ Готово! Перезапустите приложение чтобы увидеть данные.");
    }
}