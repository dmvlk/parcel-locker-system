package ru.mirea.postamat.android.ui;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ru.mirea.postamat.android.model.LoginRequest;
import ru.mirea.postamat.android.model.LoginResponse;
import ru.mirea.postamat.android.net.ApiClient;
import ru.mirea.postamat.android.security.SessionManager;
import ru.mirea.postamat.android.util.ApiRunner;
import ru.mirea.postamat.android.util.PhoneValidator;

public class LoginActivity extends AppCompatActivity {
    private EditText phone;
    private EditText password;
    private android.widget.Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SessionManager.clear();

        LinearLayout form = Ui.column(this);
        Ui.add(form, Ui.text(this, "Вход в систему постаматов", 24));
        Ui.add(form, Ui.text(this, "Введите телефон и пароль учетной записи", 15));
        phone = Ui.field(this, "Телефон");
        phone.setInputType(InputType.TYPE_CLASS_PHONE);
        Ui.add(form, phone);
        password = Ui.field(this, "Пароль");
        password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        Ui.add(form, password);
        loginButton = Ui.button(this, "Войти", this::login);
        Ui.add(form, loginButton);
        Ui.setContent(this, form);
    }

    private void login() {
        String enteredPhone = phone.getText().toString().trim();
        String enteredPassword = password.getText().toString();
        if (!PhoneValidator.isValid(enteredPhone)) {
            phone.setError("Введите телефон: 10–15 цифр, можно с +");
            return;
        }
        if (enteredPassword.trim().isEmpty()) {
            password.setError("Введите пароль");
            return;
        }

        loginButton.setEnabled(false);
        ApiRunner.run(this, ApiClient.api().login(new LoginRequest(enteredPhone, enteredPassword)),
                response -> onLoginSuccess(response),
                message -> {
                    loginButton.setEnabled(true);
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                });
    }

    private void onLoginSuccess(LoginResponse response) {
        loginButton.setEnabled(true);
        if (response == null || response.user == null || response.token == null) {
            Toast.makeText(this, "Сервер вернул неполные данные входа.", Toast.LENGTH_LONG).show();
            return;
        }
        SessionManager.start(response.token, response.user);
        startActivity(new android.content.Intent(this, DashboardActivity.class));
        finish();
    }
}
