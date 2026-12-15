package ru.mirea.postamat.android.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

import ru.mirea.postamat.android.net.ApiClient;
import ru.mirea.postamat.android.util.ApiRunner;

public class StatsActivity extends AppCompatActivity {
    private LinearLayout report;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        report = Ui.column(this);
        Ui.add(report, Ui.text(this, "Аналитика", 24));
        Ui.add(report, Ui.button(this, "Обновить", this::load));
        Ui.setContent(this, report);
        load();
    }

    private void load() {
        ApiRunner.run(this, ApiClient.api().getStats(), this::showReport,
                message -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
    }

    private void showReport(Map<String, Object> stats) {
        report.removeViews(2, Math.max(0, report.getChildCount() - 2));
        if (stats == null) {
            Ui.add(report, Ui.text(this, "Нет данных для отчёта.", 16));
            return;
        }
        addStat(stats, "users", "Пользователи");
        addStat(stats, "cellsTotal", "Всего ячеек");
        addStat(stats, "cellsFree", "Свободно");
        addStat(stats, "cellsOccupied", "Занято");
        addStat(stats, "cellsBroken", "Не работает");
        addStat(stats, "occupancyPercent", "Загрузка, %");
        addStat(stats, "parcelsWaiting", "Ожидают выдачи");
        addStat(stats, "parcelsPickedUp", "Выданы");
        addStat(stats, "byAddress", "Ячейки по адресу");
        addStat(stats, "bySize", "Ячейки по размеру");
    }

    private void addStat(Map<String, Object> stats, String key, String title) {
        if (stats.containsKey(key)) {
            Ui.add(report, Ui.text(this, title + ": " + stats.get(key), 16));
        }
    }
}
