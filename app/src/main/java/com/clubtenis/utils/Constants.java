package com.clubtenis.utils;

/**
 * Constantes globales de la aplicación.
 */
public class Constants {

    // SharedPreferences
    public static final String PREF_SESSION = "session_pref";
    public static final String KEY_LOGGED_USER_ID = "logged_user_id";
    public static final String KEY_LOGGED_USERNAME = "logged_username";
    public static final String KEY_IS_LOGGED = "is_logged";

    // Intent extras
    public static final String EXTRA_SPORT = "extra_sport";
    public static final String EXTRA_DATE = "extra_date";

    // Deportes
    public static final String SPORT_TENIS = "Tenis";
    public static final String SPORT_PADEL = "Pádel";
    public static final String SPORT_NATACION = "Natación";

    // Instalaciones por deporte
    public static final int COURTS_TENIS = 5;
    public static final int COURTS_PADEL = 3;
    public static final int LANES_NATACION = 4;

    // Horario
    public static final int HOUR_START = 10;
    public static final int HOUR_END = 19; // última franja es 19:00
    public static final int TOTAL_SLOTS = 10;

    // Días disponibles para reserva (hoy + 7 días)
    public static final int DAYS_AHEAD = 7;

    private Constants() {}
}
