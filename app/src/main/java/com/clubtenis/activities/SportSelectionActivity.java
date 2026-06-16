package com.clubtenis.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.clubtenis.R;
import com.clubtenis.utils.Constants;

/**
 * Pantalla de selección de deporte.
 * Muestra las 3 opciones disponibles: Tenis, Pádel y Natación.
 */
public class SportSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sport_selection);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Club Tenis - Selecciona deporte");
        }

        SharedPreferences prefs = getSharedPreferences(Constants.PREF_SESSION, MODE_PRIVATE);
        String username = prefs.getString(Constants.KEY_LOGGED_USERNAME, "");
        Toast.makeText(this, "Bienvenido, socio " + username, Toast.LENGTH_SHORT).show();

        CardView cardTenis    = findViewById(R.id.cardTenis);
        CardView cardPadel    = findViewById(R.id.cardPadel);
        CardView cardNatacion = findViewById(R.id.cardNatacion);

        cardTenis.setOnClickListener(v -> openDateSelection(Constants.SPORT_TENIS));
        cardPadel.setOnClickListener(v -> openDateSelection(Constants.SPORT_PADEL));
        cardNatacion.setOnClickListener(v -> openDateSelection(Constants.SPORT_NATACION));
    }

    private void openDateSelection(String sport) {
        Intent intent = new Intent(this, DateSelectionActivity.class);
        intent.putExtra(Constants.EXTRA_SPORT, sport);
        startActivity(intent);
    }

    // ──────────────────────────────────────────
    // MENÚ - Logout
    // ──────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        getSharedPreferences(Constants.PREF_SESSION, MODE_PRIVATE)
                .edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
