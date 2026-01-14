package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import java.io.IOException;
import org.example.utils.TestDataGenerator;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Загружаем главное окно
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        Parent root = loader.load();

        // Настраиваем сцену
        Scene scene = new Scene(root,800, 800);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        // Настраиваем окно
        stage.setTitle("Система учета реактивов в лаборатории - Курсовая работа по ООП");
        stage.setScene(scene);

        // Добавляем иконку (опционально)
        try {
            // Можно добавить файл icon.png в resources
            // stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));
        } catch (Exception e) {
            // Игнорируем, если иконки нет
        }

        // Показываем окно
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}