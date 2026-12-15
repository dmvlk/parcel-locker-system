package ru.mirea.postamat.android.ui;

import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

final class SimpleTextAdapter extends RecyclerView.Adapter<SimpleTextAdapter.RowHolder> {
    private final List<String> rows = new ArrayList<>();
    private final IntConsumer onClick;

    SimpleTextAdapter(IntConsumer onClick) {
        this.onClick = onClick;
    }

    void submit(List<String> values) {
        rows.clear();
        rows.addAll(values);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView text = Ui.text(parent.getContext(), "", 16);
        int horizontal = Ui.dp(parent.getContext(), 12);
        text.setPadding(horizontal, Ui.dp(parent.getContext(), 12), horizontal,
                Ui.dp(parent.getContext(), 12));
        return new RowHolder(text);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.text.setText(rows.get(position));
        holder.text.setOnClickListener(view -> onClick.accept(holder.getBindingAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static final class RowHolder extends RecyclerView.ViewHolder {
        final TextView text;

        RowHolder(TextView text) {
            super(text);
            this.text = text;
        }
    }
}
