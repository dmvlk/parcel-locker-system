package ru.mirea.postamat.fx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.mirea.postamat.config.AppConfig;

public class MainApp extends Application {

    private static Stage primaryStage;
    private static AnnotationConfigApplicationContext context;

    @Override
    public void start(Stage stage) throws Exception {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
        primaryStage = stage;

        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/ru/mirea/postamat/login.fxml"));
        loader.setControllerFactory(context::getBean);
        Parent root = loader.load();

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(MainApp.class.getResource("/ru/mirea/postamat/css/app.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Точно не озон");
        stage.setMaximized(true);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        if (context != null) context.close();
        super.stop();
    }

    public static AnnotationConfigApplicationContext getContext() { return context; }

    public static void setRoot(Parent root, String title) {
        primaryStage.getScene().setRoot(root);
        primaryStage.setTitle(title);
    }

    public static Stage getStage() { return primaryStage; }

    public static void main(String[] args) { launch(args); }
}