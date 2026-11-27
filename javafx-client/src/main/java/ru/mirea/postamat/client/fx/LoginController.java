package ru.mirea.postamat.client.fx;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import ru.mirea.postamat.client.api.AuthApi;
import ru.mirea.postamat.client.model.User;
import ru.mirea.postamat.client.util.Session;

public class LoginController {

    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void onLogin() {
        errorLabel.setText("");
        try {
            User u = AuthApi.login(phoneField.getText(), passwordField.getText());
            Session.set(u);
            Parent root = MainApp.load("/ru/mirea/postamat/main.fxml");
            MainApp.setRoot(root, "Точно не озон");
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }
}