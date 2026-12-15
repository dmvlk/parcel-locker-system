package ru.mirea.postamat.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import ru.mirea.postamat.android.model.UserDto;
import ru.mirea.postamat.android.security.SessionManager;

public class DashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UserDto user = SessionManager.user();
        if (user == null || SessionManager.accessToken() == null) {
            returnToLogin();
            return;
        }

        boolean admin = "ADMIN".equals(user.role);
        LinearLayout menu = Ui.column(this);
        Ui.add(menu, Ui.text(this, "Постамат", 26));
        Ui.add(menu, Ui.text(this, user.fullName + "\n" + user.phone + "\nРоль: "
                + (admin ? "администратор" : "пользователь"), 16));
        Ui.add(menu, Ui.button(this, "Посылки", () ->
                startActivity(new Intent(this, ParcelsActivity.class))));
        Ui.add(menu, Ui.button(this, "Ячейки и постаматы", () ->
                startActivity(new Intent(this, CellsActivity.class))));
        if (admin) {
            Ui.add(menu, Ui.button(this, "Аналитика", () ->
                    startActivity(new Intent(this, StatsActivity.class))));
            Ui.add(menu, Ui.button(this, "Пользователи", () ->
                    startActivity(new Intent(this, UsersActivity.class))));
        }
        Ui.add(menu, Ui.button(this, "Выйти", this::logout));
        Ui.setContent(this, menu);
    }

    private void logout() {
        SessionManager.clear();
        returnToLogin();
    }

    private void returnToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
