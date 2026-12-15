package ru.mirea.postamat.android.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.postamat.android.model.UserCreateRequest;
import ru.mirea.postamat.android.model.UserDto;
import ru.mirea.postamat.android.model.UserUpdateRequest;
import ru.mirea.postamat.android.net.ApiClient;
import ru.mirea.postamat.android.security.SessionManager;
import ru.mirea.postamat.android.util.ApiRunner;
import ru.mirea.postamat.android.util.PasswordValidator;

public class UsersActivity extends AppCompatActivity {
    private final List<UserDto> users = new ArrayList<>();
    private SimpleTextAdapter adapter;
    private SwipeRefreshLayout refresh;
    private EditText search;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (SessionManager.user() == null || !"ADMIN".equals(SessionManager.user().role)) {
            finish();
            return;
        }
        LinearLayout root = Ui.column(this);
        Ui.add(root, Ui.text(this, "Пользователи", 24));
        search = Ui.field(this, "Поиск по телефону");
        Ui.add(root, search);
        Ui.add(root, Ui.button(this, "Искать", this::load));
        Ui.add(root, Ui.button(this, "Создать пользователя", () -> showUserDialog(null)));
        refresh = new SwipeRefreshLayout(this);
        RecyclerView list = new RecyclerView(this);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleTextAdapter(this::onUserSelected);
        list.setAdapter(adapter);
        refresh.addView(list);
        root.addView(refresh, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        Ui.setContent(this, root);
        refresh.setOnRefreshListener(this::load);
        load();
    }

    private void load() {
        refresh.setRefreshing(true);
        String query = search.getText().toString().trim();
        ApiRunner.run(this, ApiClient.api().getUsers(query.isEmpty() ? null : query), result -> {
            users.clear();
            if (result != null) users.addAll(result);
            List<String> rows = new ArrayList<>();
            for (UserDto user : users) {
                rows.add(user.fullName + "\n" + user.phone + " · "
                        + (user.email == null ? "email не указан" : user.email)
                        + "\nРоль: " + user.role + " · ID " + user.id);
            }
            adapter.submit(rows);
            refresh.setRefreshing(false);
        }, message -> {
            refresh.setRefreshing(false);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    private void onUserSelected(int position) {
        if (position < 0 || position >= users.size()) return;
        UserDto user = users.get(position);
        new AlertDialog.Builder(this).setTitle(user.fullName)
                .setItems(new String[]{"Изменить", "Удалить", "Отмена"}, (dialog, which) -> {
                    if (which == 0) showUserDialog(user);
                    if (which == 1) confirmDelete(user);
                }).show();
    }

    private void showUserDialog(UserDto current) {
        LinearLayout form = Ui.column(this);
        EditText name = Ui.field(this, "ФИО");
        EditText phone = Ui.field(this, "Телефон");
        EditText email = Ui.field(this, "Email (необязательно)");
        EditText password = Ui.field(this, current == null
                ? "Пароль (не менее 6 символов)" : "Новый пароль (необязательно)");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        name.setText(current == null ? "" : current.fullName);
        phone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        phone.setText(current == null ? "" : current.phone);
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setText(current == null || current.email == null ? "" : current.email);
        Ui.add(form, name);
        Ui.add(form, phone);
        Ui.add(form, email);
        Ui.add(form, password);
        Spinner role = new Spinner(this);
        ArrayAdapter<String> roleItems = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"USER", "ADMIN"});
        roleItems.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        role.setAdapter(roleItems);
        if (current != null) role.setSelection("ADMIN".equals(current.role) ? 1 : 0);
        Ui.add(form, Ui.text(this, "Роль", 14));
        Ui.add(form, role);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(current == null ? "Новый пользователь" : "Изменение пользователя")
                .setView(scroll).setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String enteredName = name.getText().toString().trim();
                    String enteredPhone = phone.getText().toString().trim();
                    String enteredPassword = password.getText().toString();
                    if (enteredName.isEmpty()) {
                        name.setError("Укажите ФИО");
                        return;
                    }
                    if (!ru.mirea.postamat.android.util.PhoneValidator.isValid(enteredPhone)) {
                        phone.setError("Введите телефон: 10–15 цифр, можно с +");
                        return;
                    }
                    if (current == null && !PasswordValidator.isValid(enteredPassword)) {
                        password.setError("Пароль должен содержать от 6 до 100 символов");
                        return;
                    }
                    if (current != null && !enteredPassword.isEmpty()
                            && !PasswordValidator.isValid(enteredPassword)) {
                        password.setError("Пароль должен содержать от 6 до 100 символов");
                        return;
                    }
                    String enteredEmail = email.getText().toString().trim();
                    String enteredRole = String.valueOf(role.getSelectedItem());
                    if (current == null) {
                        UserCreateRequest request = new UserCreateRequest(enteredName, enteredPhone,
                                enteredEmail, enteredPassword, enteredRole);
                        ApiRunner.run(this, ApiClient.api().createUser(request),
                                result -> { dialog.dismiss(); load(); },
                                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                    } else {
                        UserUpdateRequest request = new UserUpdateRequest(enteredName, enteredPhone,
                                enteredEmail, enteredPassword, enteredRole);
                        ApiRunner.run(this, ApiClient.api().updateUser(current.id, request),
                                result -> { dialog.dismiss(); load(); },
                                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                    }
                }));
        dialog.show();
    }

    private void confirmDelete(UserDto user) {
        new AlertDialog.Builder(this).setTitle("Удалить пользователя?")
                .setMessage(user.fullName + " · " + user.phone)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) ->
                        ApiRunner.run(this, ApiClient.api().deleteUser(user.id),
                                result -> load(),
                                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show()))
                .show();
    }
}
