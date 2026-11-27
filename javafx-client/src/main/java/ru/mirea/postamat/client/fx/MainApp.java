package ru.mirea.postamat.client.fx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        Parent root = load("/ru/mirea/postamat/login.fxml");
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(
                MainApp.class.getResource("/ru/mirea/postamat/css/app.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Точно не озон");
        stage.setMaximized(true);
        stage.show();
    }

    public static Parent load(String fxmlPath) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
        loader.setControllerFactory(c -> {
            try { return c.getDeclaredConstructor().newInstance(); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        return loader.load();
    }

    public static FXMLLoader loader(String fxmlPath) {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
        loader.setControllerFactory(c -> {
            try { return c.getDeclaredConstructor().newInstance(); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
        return loader;
    }

    public static void setRoot(Parent root, String title) {
        primaryStage.getScene().setRoot(root);
        primaryStage.setTitle(title);
    }

    public static Stage getStage() { return primaryStage; }

    public static void main(String[] args) { launch(args); }
}