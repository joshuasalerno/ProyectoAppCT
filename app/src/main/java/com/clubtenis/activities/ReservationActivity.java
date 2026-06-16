package com.clubtenis.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clubtenis.R;
import com.clubtenis.adapters.ReservationGridAdapter;
import com.clubtenis.database.ReservationRepository;
import com.clubtenis.models.Reservation;
import com.clubtenis.utils.Constants;
import com.clubtenis.utils.DateUtils;

import java.util.List;

/**
 * Pantalla principal de reservas.
 * Muestra la cuadrícula de disponibilidad para el deporte y fecha seleccionados.
 */
public class ReservationActivity extends AppCompatActivity
        implements ReservationGridAdapter.OnCellClickListener {

    private String sport;
    private String date;
    private int loggedUserId;
    private String loggedUsername;

    private ReservationRepository reservationRepository;
    private ReservationGridAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        sport = getIntent().getStringExtra(Constants.EXTRA_SPORT);
        date  = getIntent().getStringExtra(Constants.EXTRA_DATE);

        SharedPreferences prefs = getSharedPreferences(Constants.PREF_SESSION, MODE_PRIVATE);
        loggedUserId   = prefs.getInt(Constants.KEY_LOGGED_USER_ID, -1);
        loggedUsername = prefs.getString(Constants.KEY_LOGGED_USERNAME, "");

        reservationRepository = new ReservationRepository(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(sport + " · " + date);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        int courtCount = getCourtCount(sport);
        List<String> timeSlots = DateUtils.getTimeSlots();

        RecyclerView rvGrid = findViewById(R.id.rvReservationGrid);
        // columnas = 1 (hora) + courtCount (pistas/calles)
        rvGrid.setLayoutManager(new GridLayoutManager(this, 1 + courtCount));

        adapter = new ReservationGridAdapter(
                timeSlots,
                courtCount,
                sport,
                date,
                loggedUserId,
                reservationRepository,
                this
        );
        rvGrid.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshGrid();
    }

    // ──────────────────────────────────────────
    // CALLBACKS DEL ADAPTADOR
    // ──────────────────────────────────────────

    @Override
    public void onFreeSlotClick(int court, String hour) {
        // Intentar crear reserva
        boolean ok = reservationRepository.createReservation(
                loggedUserId, loggedUsername, sport, court, date, hour
        );
        if (ok) {
            Toast.makeText(this, "Reserva creada", Toast.LENGTH_SHORT).show();
            refreshGrid();
        } else {
            Toast.makeText(this, "Horario ya reservado", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMyReservationClick(Reservation reservation) {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar reserva")
                .setMessage("¿Desea cancelar la reserva?")
                .setPositiveButton("Aceptar", (dialog, which) -> {
                    boolean ok = reservationRepository.deleteReservation(reservation.getId());
                    if (ok) {
                        Toast.makeText(this, "Reserva cancelada", Toast.LENGTH_SHORT).show();
                        refreshGrid();
                    } else {
                        Toast.makeText(this, "Error de base de datos", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onOtherReservationClick() {
        Toast.makeText(this, "Horario ocupado", Toast.LENGTH_SHORT).show();
    }

    // ──────────────────────────────────────────
    // HELPERS
    // ──────────────────────────────────────────

    private void refreshGrid() {
        List<Reservation> reservations =
                reservationRepository.getReservationsByDateAndSport(date, sport);
        adapter.updateReservations(reservations);
    }

    private int getCourtCount(String sport) {
        switch (sport) {
            case Constants.SPORT_TENIS:    return Constants.COURTS_TENIS;
            case Constants.SPORT_PADEL:    return Constants.COURTS_PADEL;
            case Constants.SPORT_NATACION: return Constants.LANES_NATACION;
            default: return 1;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
