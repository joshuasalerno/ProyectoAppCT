package com.clubtenis.utils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Utilidades para manejo de fechas.
 */
public class DateUtils {

    public static final String FORMAT_DB = "yyyy-MM-dd";
    public static final String FORMAT_DISPLAY = "dd/MM";
    public static final String FORMAT_DISPLAY_FULL = "dd/MM/yyyy";

    private DateUtils() {}

    /**
     * Devuelve lista de fechas: hoy + próximos 7 días (8 en total).
     */
    public static List<Calendar> getAvailableDates() {
        List<Calendar> dates = new ArrayList<>();
        Calendar today = Calendar.getInstance();
        // Normalizar a medianoche
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        for (int i = 0; i <= Constants.DAYS_AHEAD; i++) {
            Calendar day = (Calendar) today.clone();
            day.add(Calendar.DAY_OF_YEAR, i);
            dates.add(day);
        }
        return dates;
    }

    /**
     * Formatea Calendar a String para la base de datos (yyyy-MM-dd).
     */
    public static String toDbFormat(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DB, Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    /**
     * Formatea Calendar para mostrar en UI (dd/MM).
     */
    public static String toDisplayFormat(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DISPLAY, Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    /**
     * Devuelve el nombre corto del día de la semana en español.
     */
    public static String getDayName(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE", new Locale("es", "ES"));
        String day = sdf.format(calendar.getTime());
        return day.substring(0, 1).toUpperCase() + day.substring(1);
    }

    /**
     * Construye la etiqueta de franja horaria, p.ej. "10:00".
     */
    public static String getHourLabel(int hour) {
        return String.format(Locale.getDefault(), "%02d:00", hour);
    }

    /**
     * Devuelve las 10 franjas horarias de la aplicación.
     */
    public static List<String> getTimeSlots() {
        List<String> slots = new ArrayList<>();
        for (int h = Constants.HOUR_START; h <= Constants.HOUR_END; h++) {
            slots.add(getHourLabel(h));
        }
        return slots;
    }

    /**
     * Comprueba si un Calendar es hoy.
     */
    public static boolean isToday(Calendar calendar) {
        Calendar today = Calendar.getInstance();
        return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
    }
}
