package com.clubtenis.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.clubtenis.R;
import com.clubtenis.database.UserRepository;
import com.clubtenis.models.User;
import com.clubtenis.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * LoginActivity — primera pantalla. Siempre es el punto de entrada.
 * No existe acceso a la app sin autenticación.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = new UserRepository(this);

        // Insertar usuarios de prueba si no existen
        userRepository.insertDefaultUsers();

        // Verificar si ya hay sesión activa
        SharedPreferences prefs = getSharedPreferences(Constants.PREF_SESSION, MODE_PRIVATE);
        if (prefs.getBoolean(Constants.KEY_IS_LOGGED, false)) {
            goToSportSelection();
            return;
        }

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        // Validar campos vacíos
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Intentar login
        User user = userRepository.login(username, password);
        if (user != null) {
            // Guardar sesión
            SharedPreferences.Editor editor = getSharedPreferences(Constants.PREF_SESSION, MODE_PRIVATE).edit();
            editor.putInt(Constants.KEY_LOGGED_USER_ID, user.getId());
            editor.putString(Constants.KEY_LOGGED_USERNAME, user.getUsername());
            editor.putBoolean(Constants.KEY_IS_LOGGED, true);
            editor.apply();

            goToSportSelection();
        } else {
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }

    private void goToSportSelection() {
        startActivity(new Intent(this, SportSelectionActivity.class));
        finish();
    }
}
