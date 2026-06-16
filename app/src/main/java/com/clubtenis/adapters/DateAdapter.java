package com.clubtenis.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.clubtenis.R;
import com.clubtenis.utils.DateUtils;

import java.util.Calendar;
import java.util.List;

/**
 * Adaptador para la lista horizontal de fechas disponibles.
 */
public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateViewHolder> {

    public interface OnDateClickListener {
        void onDateClick(Calendar date);
    }

    private final List<Calendar> dates;
    private final OnDateClickListener listener;

    public DateAdapter(List<Calendar> dates, OnDateClickListener listener) {
        this.dates = dates;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_date, parent, false);
        return new DateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DateViewHolder holder, int position) {
        Calendar calendar = dates.get(position);
        holder.tvDayName.setText(DateUtils.getDayName(calendar));
        holder.tvDate.setText(DateUtils.toDisplayFormat(calendar));

        // Resaltar "Hoy"
        if (DateUtils.isToday(calendar)) {
            holder.tvDayName.setText("Hoy");
            int orange = ContextCompat.getColor(holder.itemView.getContext(), R.color.accent_orange);
            holder.card.setCardBackgroundColor(orange);
            holder.tvDayName.setTextColor(0xFFFFFFFF);
            holder.tvDate.setTextColor(0xFFFFFFFF);
        } else {
            holder.card.setCardBackgroundColor(0xFFFFFFFF);
            holder.tvDayName.setTextColor(0xFF333333);
            holder.tvDate.setTextColor(0xFF555555);
        }

        holder.card.setOnClickListener(v -> listener.onDateClick(calendar));
    }

    @Override
    public int getItemCount() {
        return dates.size();
    }

    static class DateViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvDayName;
        TextView tvDate;

        DateViewHolder(@NonNull View itemView) {
            super(itemView);
            card      = itemView.findViewById(R.id.cardDate);
            tvDayName = itemView.findViewById(R.id.tvDayName);
            tvDate    = itemView.findViewById(R.id.tvDate);
        }
    }
}
