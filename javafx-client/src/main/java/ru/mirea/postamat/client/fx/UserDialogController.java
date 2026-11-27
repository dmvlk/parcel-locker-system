package ru.mirea.postamat.client.fx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.mirea.postamat.client.model.Role;
import ru.mirea.postamat.client.model.User;

public class UserDialogController {
    @FXML private TextField fullNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<Role> roleBox;
    @FXML private Label passwordHint;
    @FXML private Label errorLabel;

    private User user;
    private boolean isNew;
    private boolean saved = false;

    @FXML
    public void initialize() {
        roleBox.setItems(FXCollections.observableArrayList(Role.values()));
        roleBox.setValue(Role.USER);
    }

    public void setUser(User u, boolean isNew) {
        this.user = u;
        this.isNew = isNew;
        fullNameField.setText(u.getFullName() == null ? "" : u.getFullName());
        phoneField.setText(u.getPhone() == null ? "" : u.getPhone());
        emailField.setText(u.getEmail() == null ? "" : u.getEmail());
        if (u.getRole() != null) roleBox.setValue(u.getRole());
        if (passwordHint != null) {
            passwordHint.setText(isNew ? "Обязательно (мин. 6 символов)"
                    : "Оставьте пустым, чтобы не менять");
        }
    }

    public boolean isSaved() { return saved; }

    @FXML
    private void onSave() {
        errorLabel.setText("");
        try {
            String name = fullNameField.getText();
            if (name == null || name.isBlank()) throw new IllegalArgumentException("ФИО не может быть пустым");
            if (name.trim().length() > 100) throw new IllegalArgumentException("ФИО длиннее 100 символов");

            String phone = phoneField.getText();
            if (phone == null || phone.isBlank()) throw new IllegalArgumentException("Телефон не может быть пустым");
            phone = phone.trim();
            if (!phone.matches("^\\+?[0-9]{10,15}$"))
                throw new IllegalArgumentException("Телефон: 10–15 цифр, возможно с '+'");

            String email = emailField.getText();
            if (email != null && !email.isBlank()) {
                email = email.trim();
                if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                    throw new IllegalArgumentException("Некорректный email");
            } else email = null;

            String pass = passwordField.getText();
            if (isNew) {
                if (pass == null || pass.length() < 6)
                    throw new IllegalArgumentException("Пароль должен быть не короче 6 символов");
            } else if (pass != null && !pass.isBlank() && pass.length() < 6) {
                throw new IllegalArgumentException("Пароль короче 6 символов");
            }
            if (roleBox.getValue() == null) throw new IllegalArgumentException("Выберите роль");

            user.setFullName(name.trim());
            user.setPhone(phone);
            user.setEmail(email);
            user.setPasswordHash(pass == null || pass.isBlank() ? null : pass);
            user.setRole(roleBox.getValue());
            saved = true;
            ((Stage) fullNameField.getScene().getWindow()).close();
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        ((Stage) fullNameField.getScene().getWindow()).close();
    }
}