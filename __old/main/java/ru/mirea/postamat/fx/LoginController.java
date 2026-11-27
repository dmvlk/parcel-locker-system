package ru.mirea.postamat.fx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.stereotype.Component;
import ru.mirea.postamat.model.User;
import ru.mirea.postamat.service.AuthService;

@Component
public class LoginController {

    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @FXML
    private void onLogin() {
        errorLabel.setText("");
        try {
            User u = authService.login(phoneField.getText(), passwordField.getText());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/mirea/postamat/main.fxml"));
            loader.setControllerFactory(MainApp.getContext()::getBean);
            Parent root = loader.load();
            MainApp.setRoot(root, "Точно не озон");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getMessage());
        }
    }
}