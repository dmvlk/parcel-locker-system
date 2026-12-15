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

import ru.mirea.postamat.android.model.ParcelDto;
import ru.mirea.postamat.android.model.PutParcelRequest;
import ru.mirea.postamat.android.model.PutParcelResponse;
import ru.mirea.postamat.android.net.ApiClient;
import ru.mirea.postamat.android.util.ApiRunner;
import ru.mirea.postamat.android.util.StatusFormatter;

public class ParcelsActivity extends AppCompatActivity {
    private final List<ParcelDto> parcels = new ArrayList<>();
    private final List<ParcelDto> visibleParcels = new ArrayList<>();
    private SimpleTextAdapter adapter;
    private EditText search;
    private SwipeRefreshLayout refresh;
    private List<String> addresses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.column(this);
        Ui.add(root, Ui.text(this, "Посылки", 24));
        search = Ui.field(this, "Поиск по коду или статусу");
        Ui.add(root, search);
        Ui.add(root, Ui.button(this, "Оформить отправление", this::showPutDialog));
        Ui.add(root, Ui.button(this, "Выдать по коду", this::showTakeDialog));
        refresh = new SwipeRefreshLayout(this);
        RecyclerView list = new RecyclerView(this);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleTextAdapter(position -> showDetails(position));
        list.setAdapter(adapter);
        refresh.addView(list);
        root.addView(refresh, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        Ui.setContent(this, root);

        refresh.setOnRefreshListener(this::load);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                render();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        loadAddresses();
        load();
    }

    private void load() {
        refresh.setRefreshing(true);
        ApiRunner.run(this, ApiClient.api().getParcels(), result -> {
            parcels.clear();
            if (result != null) parcels.addAll(result);
            render();
            refresh.setRefreshing(false);
        }, message -> {
            refresh.setRefreshing(false);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    private void loadAddresses() {
        ApiRunner.run(this, ApiClient.api().getAddresses(), result -> {
            addresses = result == null ? new ArrayList<>() : result;
        }, message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
    }

    private void render() {
        String query = search.getText().toString().trim().toLowerCase();
        List<String> rows = new ArrayList<>();
        visibleParcels.clear();
        for (ParcelDto parcel : parcels) {
            String label = "Код " + parcel.code + " · " + StatusFormatter.parcel(parcel.status)
                    + "\nПосылка #" + parcel.id + " · Ячейка "
                    + (parcel.cellId == null ? "—" : parcel.cellId)
                    + "\n" + (parcel.createdAt == null ? "" : parcel.createdAt);
            if (query.isEmpty() || label.toLowerCase().contains(query)) {
                rows.add(label);
                visibleParcels.add(parcel);
            }
        }
        adapter.submit(rows);
    }

    private void showDetails(int position) {
        if (position < 0 || position >= visibleParcels.size()) return;
        ParcelDto parcel = visibleParcels.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Посылка " + parcel.code)
                .setMessage("Статус: " + StatusFormatter.parcel(parcel.status)
                        + "\nПолучатель ID: " + parcel.userId
                        + "\nЯчейка ID: " + (parcel.cellId == null ? "—" : parcel.cellId))
                .setPositiveButton("Закрыть", null)
                .show();
    }

    private void showPutDialog() {
        LinearLayout form = Ui.column(this);
        EditText phone = Ui.field(this, "Телефон получателя");
        Ui.add(form, phone);
        Spinner size = spinner(new String[]{"SMALL", "MEDIUM", "LARGE"});
        Ui.add(form, Ui.text(this, "Размер", 14));
        Ui.add(form, size);
        Spinner address = spinner(addresses.toArray(new String[0]));
        Ui.add(form, Ui.text(this, "Адрес постамата", 14));
        Ui.add(form, address);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Новое отправление")
                .setView(scroll)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Создать", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    if (!ru.mirea.postamat.android.util.PhoneValidator.isValid(
                            phone.getText().toString().trim())) {
                        phone.setError("Введите телефон: 10–15 цифр, можно с +");
                        return;
                    }
                    if (addresses.isEmpty()) {
                        Toast.makeText(this, "Список адресов пока не загружен.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    String selectedAddress = String.valueOf(address.getSelectedItem());
                    ApiRunner.run(this, ApiClient.api().putParcel(new PutParcelRequest(
                                    phone.getText().toString().trim(),
                                    String.valueOf(size.getSelectedItem()), selectedAddress)),
                            response -> onParcelCreated(response, dialog),
                            message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                }));
        dialog.show();
    }

    private void onParcelCreated(PutParcelResponse response, AlertDialog dialog) {
        dialog.dismiss();
        String code = response == null ? "" : response.code;
        new AlertDialog.Builder(this)
                .setTitle("Отправление оформлено")
                .setMessage(code == null ? "Посылка создана." : "Код получения: " + code)
                .setPositiveButton("Готово", null)
                .show();
        load();
    }

    private void showTakeDialog() {
        EditText code = Ui.field(this, "Пятизначный код");
        new AlertDialog.Builder(this)
                .setTitle("Выдача посылки")
                .setView(code)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Выдать", (dialog, which) -> {
                    String enteredCode = code.getText().toString().trim();
                    if (enteredCode.isEmpty()) {
                        Toast.makeText(this, "Введите код посылки.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    ApiRunner.run(this, ApiClient.api().takeParcel(enteredCode), result -> {
                        Toast.makeText(this, "Посылка выдана.", Toast.LENGTH_SHORT).show();
                        load();
                    }, message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                })
                .show();
    }

    private Spinner spinner(String[] values) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        return spinner;
    }
}
