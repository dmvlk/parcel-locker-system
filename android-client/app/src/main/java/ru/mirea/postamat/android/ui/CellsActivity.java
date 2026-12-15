package ru.mirea.postamat.android.ui;

import android.os.Bundle;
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

import ru.mirea.postamat.android.model.CellDto;
import ru.mirea.postamat.android.model.CellRequest;
import ru.mirea.postamat.android.net.ApiClient;
import ru.mirea.postamat.android.security.SessionManager;
import ru.mirea.postamat.android.util.ApiRunner;
import ru.mirea.postamat.android.util.StatusFormatter;

public class CellsActivity extends AppCompatActivity {
    private final List<CellDto> cells = new ArrayList<>();
    private SimpleTextAdapter adapter;
    private SwipeRefreshLayout refresh;
    private boolean admin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        admin = SessionManager.user() != null && "ADMIN".equals(SessionManager.user().role);

        LinearLayout root = Ui.column(this);
        Ui.add(root, Ui.text(this, "Ячейки и постаматы", 24));
        if (admin) Ui.add(root, Ui.button(this, "Добавить ячейку", () -> showCellDialog(null)));
        refresh = new SwipeRefreshLayout(this);
        RecyclerView list = new RecyclerView(this);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleTextAdapter(this::onCellSelected);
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
        ApiRunner.run(this, ApiClient.api().getCells(), result -> {
            cells.clear();
            if (result != null) cells.addAll(result);
            List<String> rows = new ArrayList<>();
            for (CellDto cell : cells) {
                rows.add(cell.lockerAddress + " · №" + cell.cellNumber
                        + "\n" + cell.sizeType + " · " + StatusFormatter.cell(cell.status)
                        + " · ID " + cell.id);
            }
            adapter.submit(rows);
            refresh.setRefreshing(false);
        }, message -> {
            refresh.setRefreshing(false);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    private void onCellSelected(int position) {
        if (position < 0 || position >= cells.size()) return;
        CellDto cell = cells.get(position);
        if (!admin) {
            new AlertDialog.Builder(this).setTitle("Ячейка " + cell.cellNumber)
                    .setMessage(cell.lockerAddress + "\n" + cell.sizeType
                            + "\n" + StatusFormatter.cell(cell.status))
                    .setPositiveButton("Закрыть", null).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(cell.lockerAddress + " · №" + cell.cellNumber)
                .setItems(new String[]{"Изменить", "Удалить", "Отмена"}, (dialog, which) -> {
                    if (which == 0) showCellDialog(cell);
                    if (which == 1) confirmDelete(cell);
                }).show();
    }

    private void showCellDialog(CellDto current) {
        LinearLayout form = Ui.column(this);
        EditText address = Ui.field(this, "Адрес постамата");
        address.setText(current == null ? "" : current.lockerAddress);
        EditText number = Ui.field(this, "Номер ячейки");
        number.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        number.setText(current == null ? "" : String.valueOf(current.cellNumber));
        Ui.add(form, address);
        Ui.add(form, number);
        Ui.add(form, Ui.text(this, "Размер", 14));
        Spinner size = spinner(new String[]{"SMALL", "MEDIUM", "LARGE"},
                current == null ? null : current.sizeType);
        Ui.add(form, size);
        Ui.add(form, Ui.text(this, "Состояние", 14));
        Spinner status = spinner(new String[]{"FREE", "OCCUPIED", "NOT_WORKING"},
                current == null ? null : current.status);
        Ui.add(form, status);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(current == null ? "Новая ячейка" : "Редактирование ячейки")
                .setView(scroll).setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String enteredAddress = address.getText().toString().trim();
                    String enteredNumber = number.getText().toString().trim();
                    if (enteredAddress.isEmpty()) {
                        address.setError("Укажите адрес");
                        return;
                    }
                    if (enteredNumber.isEmpty()) {
                        number.setError("Укажите номер");
                        return;
                    }
                    int cellNumber;
                    try {
                        cellNumber = Integer.parseInt(enteredNumber);
                    } catch (NumberFormatException exception) {
                        number.setError("Некорректный номер");
                        return;
                    }
                    CellRequest request = new CellRequest(enteredAddress, cellNumber,
                            String.valueOf(size.getSelectedItem()), String.valueOf(status.getSelectedItem()));
                    if (current == null) {
                        ApiRunner.run(this, ApiClient.api().createCell(request),
                                result -> { dialog.dismiss(); load(); },
                                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                    } else {
                        ApiRunner.run(this, ApiClient.api().updateCell(current.id, request),
                                result -> { dialog.dismiss(); load(); },
                                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                    }
                }));
        dialog.show();
    }

    private void confirmDelete(CellDto cell) {
        new AlertDialog.Builder(this).setTitle("Удалить ячейку?")
                .setMessage(cell.lockerAddress + " · №" + cell.cellNumber)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) ->
                        ApiRunner.run(this, ApiClient.api().deleteCell(cell.id), result -> load(),
                                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show()))
                .show();
    }

    private Spinner spinner(String[] values, String selected) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> items = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, values);
        items.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(items);
        if (selected != null) {
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(selected)) spinner.setSelection(i);
            }
        }
        return spinner;
    }
}
