package com.example.calculator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<DatabaseHelper.HistoryItem> historyItems;
    private OnItemClickListener itemClickListener;
    private OnItemLongClickListener itemLongClickListener;

    public HistoryAdapter(List<DatabaseHelper.HistoryItem> historyItems) {
        this.historyItems = historyItems;
    }

    public void setData(List<DatabaseHelper.HistoryItem> newItems) {
        this.historyItems = newItems;
        notifyDataSetChanged();
    }

    public void clearData() {
        this.historyItems.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DatabaseHelper.HistoryItem item = historyItems.get(position);

        holder.tvExpression.setText(item.getExpression());
        holder.tvResult.setText("= " + item.getResult());

        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd HH:mm", Locale.getDefault());
        try {
            Date date = inputFormat.parse(item.getTimestamp());
            holder.tvTimestamp.setText(outputFormat.format(date));
        } catch (ParseException e) {
            holder.tvTimestamp.setText(item.getTimestamp());
        }

        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(item);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (itemLongClickListener != null) {
                return itemLongClickListener.onItemLongClick(item);
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return historyItems.size();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.itemLongClickListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(DatabaseHelper.HistoryItem item);
    }

    public interface OnItemLongClickListener {
        boolean onItemLongClick(DatabaseHelper.HistoryItem item);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvExpression;
        TextView tvResult;
        TextView tvTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExpression = itemView.findViewById(R.id.tvExpression);
            tvResult = itemView.findViewById(R.id.tvResult);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}
