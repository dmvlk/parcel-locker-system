package ru.mirea.postamat.android.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

final class Ui {
    private Ui() {}

    static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 20);
        layout.setPadding(padding, padding, padding, padding);
        return layout;
    }

    static TextView text(Context context, String value, float size) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(32, 42, 56));
        view.setPadding(0, dp(context, 8), 0, dp(context, 8));
        return view;
    }

    static EditText field(Context context, String hint) {
        EditText field = new EditText(context);
        field.setHint(hint);
        field.setSingleLine(true);
        return field;
    }

    static Button button(Context context, String label, Runnable action) {
        Button button = new Button(context);
        button.setText(label);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    static void add(LinearLayout parent, android.view.View child) {
        parent.addView(child, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    static void setContent(AppCompatActivity activity, android.view.View view) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), true);
        activity.setContentView(view);
    }
}
