package com.clubtenis.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clubtenis.R;
import com.clubtenis.adapters.DateAdapter;
import com.clubtenis.utils.Constants;
import com.clubtenis.utils.DateUtils;

import java.util.Calendar;
import java.util.List;

/**
 * Pantalla de selección de fecha.
 * Muestra hoy + los próximos 7 días como tarjetas horizontales.
 */
public class DateSelectionActivity extends AppCompatActivity {

    private String sport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_date_selection);

        sport = getIntent().getStringExtra(Constants.EXTRA_SPORT);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(sport + " - Selecciona fecha");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        List<Calendar> dates = DateUtils.getAvailableDates();

        RecyclerView rvDates = findViewById(R.id.rvDates);
        rvDates.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        DateAdapter adapter = new DateAdapter(dates, selectedDate -> {
            Intent intent = new Intent(this, ReservationActivity.class);
            intent.putExtra(Constants.EXTRA_SPORT, sport);
            intent.putExtra(Constants.EXTRA_DATE, DateUtils.toDbFormat(selectedDate));
            startActivity(intent);
        });
        rvDates.setAdapter(adapter);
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
