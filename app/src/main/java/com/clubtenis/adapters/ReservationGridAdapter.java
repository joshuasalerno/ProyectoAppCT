package com.clubtenis.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.clubtenis.R;
import com.clubtenis.database.ReservationRepository;
import com.clubtenis.models.Reservation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adaptador de cuadrícula para la pantalla de reservas.
 *
 * Estructura de columnas:
 *   Col 0        → etiqueta de hora
 *   Col 1..N     → pistas/calles
 *
 * Estructura de filas:
 *   Fila 0       → cabecera (vacío + nombres de pistas)
 *   Filas 1..10  → franjas horarias
 */
public class ReservationGridAdapter extends RecyclerView.Adapter<ReservationGridAdapter.CellViewHolder> {

    // Tipos de celda
    private static final int TYPE_HEADER       = 0;
    private static final int TYPE_HOUR_LABEL   = 1;
    private static final int TYPE_FREE         = 2;
    private static final int TYPE_MINE         = 3;
    private static final int TYPE_OTHER        = 4;

    // Colores
    private static final int COLOR_FREE   = Color.parseColor("#4CAF50");
    private static final int COLOR_MINE   = Color.parseColor("#9C27B0");
    private static final int COLOR_OTHER  = Color.parseColor("#F44336");
    private static final int COLOR_HEADER = Color.parseColor("#EEEEEE");

    public interface OnCellClickListener {
        void onFreeSlotClick(int court, String hour);
        void onMyReservationClick(Reservation reservation);
        void onOtherReservationClick();
    }

    private final List<String> timeSlots;
    private final int courtCount;
    private final String sport;
    private final String date;
    private final int loggedUserId;
    private final ReservationRepository repository;
    private final OnCellClickListener listener;

    // Mapa de reservas: clave = "court_hour", valor = Reservation
    private final Map<String, Reservation> reservationMap = new HashMap<>();

    public ReservationGridAdapter(List<String> timeSlots, int courtCount,
                                  String sport, String date, int loggedUserId,
                                  ReservationRepository repository,
                                  OnCellClickListener listener) {
        this.timeSlots     = timeSlots;
        this.courtCount    = courtCount;
        this.sport         = sport;
        this.date          = date;
        this.loggedUserId  = loggedUserId;
        this.repository    = repository;
        this.listener      = listener;
    }

    /**
     * Actualiza el mapa de reservas y recarga la cuadrícula.
     */
    public void updateReservations(List<Reservation> reservations) {
        reservationMap.clear();
        for (Reservation r : reservations) {
            String key = r.getCourt() + "_" + r.getReservationHour();
            reservationMap.put(key, r);
        }
        notifyDataSetChanged();
    }

    // ──────────────────────────────────────────
    // Cálculo de posición en la cuadrícula
    // ──────────────────────────────────────────

    private int totalColumns() { return 1 + courtCount; }

    // Fila 0 = cabecera; filas 1+ = slots
    private int rowOf(int position)    { return position / totalColumns(); }
    private int columnOf(int position) { return position % totalColumns(); }

    @Override
    public int getItemCount() {
        // 1 fila de cabecera + 10 filas de slots
        return totalColumns() * (1 + timeSlots.size());
    }

    @Override
    public int getItemViewType(int position) {
        int row = rowOf(position);
        int col = columnOf(position);

        if (row == 0) return TYPE_HEADER;          // fila cabecera
        if (col == 0) return TYPE_HOUR_LABEL;      // columna de hora

        // Celda de reserva
        String hour  = timeSlots.get(row - 1);
        int court    = col;                        // 1-based
        String key   = court + "_" + hour;
        Reservation r = reservationMap.get(key);

        if (r == null)                    return TYPE_FREE;
        if (r.getUserId() == loggedUserId) return TYPE_MINE;
        return TYPE_OTHER;
    }

    @NonNull
    @Override
    public CellViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grid_cell, parent, false);
        return new CellViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CellViewHolder holder, int position) {
        int row = rowOf(position);
        int col = columnOf(position);
        int type = getItemViewType(position);

        holder.itemView.setOnClickListener(null);

        switch (type) {
            case TYPE_HEADER:
                if (col == 0) {
                    holder.tvCell.setText("Hora");
                } else {
                    holder.tvCell.setText(getCourtLabel() + " " + col);
                }
                holder.itemView.setBackgroundColor(COLOR_HEADER);
                holder.tvCell.setTextColor(Color.parseColor("#333333"));
                break;

            case TYPE_HOUR_LABEL:
                holder.tvCell.setText(timeSlots.get(row - 1));
                holder.itemView.setBackgroundColor(Color.parseColor("#EEEEEE"));
                holder.tvCell.setTextColor(Color.parseColor("#555555"));
                break;

            case TYPE_FREE: {
                String hour  = timeSlots.get(row - 1);
                int court    = col;
                holder.tvCell.setText("LIBRE");
                holder.itemView.setBackgroundColor(COLOR_FREE);
                holder.tvCell.setTextColor(Color.WHITE);
                holder.itemView.setOnClickListener(v -> listener.onFreeSlotClick(court, hour));
                break;
            }

            case TYPE_MINE: {
                String hour  = timeSlots.get(row - 1);
                int court    = col;
                String key   = court + "_" + hour;
                Reservation r = reservationMap.get(key);
                holder.tvCell.setText(r != null ? r.getUsername() : "");
                holder.itemView.setBackgroundColor(COLOR_MINE);
                holder.tvCell.setTextColor(Color.WHITE);
                holder.itemView.setOnClickListener(v -> listener.onMyReservationClick(r));
                break;
            }

            case TYPE_OTHER: {
                String hour  = timeSlots.get(row - 1);
                int court    = col;
                String key   = court + "_" + hour;
                Reservation r = reservationMap.get(key);
                holder.tvCell.setText(r != null ? r.getUsername() : "");
                holder.itemView.setBackgroundColor(COLOR_OTHER);
                holder.tvCell.setTextColor(Color.WHITE);
                holder.itemView.setOnClickListener(v -> listener.onOtherReservationClick());
                break;
            }
        }
    }

    private String getCourtLabel() {
        if ("Natación".equals(sport)) return "Calle";
        return "Pista";
    }

    static class CellViewHolder extends RecyclerView.ViewHolder {
        TextView tvCell;

        CellViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCell = itemView.findViewById(R.id.tvCell);
        }
    }
}
