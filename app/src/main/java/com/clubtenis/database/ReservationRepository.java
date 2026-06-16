package com.clubtenis.database;

// DATABASE LAYER
// TODO: Sustituir SQLite por API REST o backend en producción.

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.clubtenis.models.Reservation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Repositorio de reservas. Único punto de acceso a la tabla 'reservations'.
 * Las Activities NO deben acceder directamente a SQLite.
 */
public class ReservationRepository {

    private static final String TAG = "ReservationRepository";

    private final DatabaseHelper dbHelper;

    public ReservationRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // ──────────────────────────────────────────
    // CREATE
    // ──────────────────────────────────────────

    /**
     * Crea una nueva reserva.
     * @return true si se creó correctamente, false si ya existía o hubo error.
     */
    public boolean createReservation(int userId, String username, String sport,
                                     int court, String date, String hour) {
        // Comprobar disponibilidad antes de insertar
        if (getReservation(sport, court, date, hour) != null) {
            Log.w(TAG, "Intento de reserva duplicada");
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(new Date());

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_RES_USER_ID,  userId);
            values.put(DatabaseHelper.COL_RES_USERNAME, username);
            values.put(DatabaseHelper.COL_RES_SPORT,    sport);
            values.put(DatabaseHelper.COL_RES_COURT,    court);
            values.put(DatabaseHelper.COL_RES_DATE,     date);
            values.put(DatabaseHelper.COL_RES_HOUR,     hour);
            values.put(DatabaseHelper.COL_RES_CREATED,  now);

            long rowId = db.insert(DatabaseHelper.TABLE_RESERVATIONS, null, values);
            return rowId != -1;
        } catch (Exception e) {
            Log.e(TAG, "Error al crear reserva", e);
            return false;
        }
    }

    // ──────────────────────────────────────────
    // READ
    // ──────────────────────────────────────────

    /**
     * Devuelve todas las reservas para un deporte y fecha dados.
     * Usado para construir la cuadrícula de disponibilidad.
     */
    public List<Reservation> getReservationsByDateAndSport(String date, String sport) {
        List<Reservation> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_RESERVATIONS,
                    null,
                    DatabaseHelper.COL_RES_DATE  + " = ? AND " +
                    DatabaseHelper.COL_RES_SPORT + " = ?",
                    new String[]{date, sport},
                    null, null, null
            );
            while (cursor.moveToNext()) {
                list.add(cursorToReservation(cursor));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al obtener reservas", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    /**
     * Busca una reserva concreta por sport + court + date + hour.
     * @return Reservation o null si la franja está libre.
     */
    public Reservation getReservation(String sport, int court, String date, String hour) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_RESERVATIONS,
                    null,
                    DatabaseHelper.COL_RES_SPORT + " = ? AND " +
                    DatabaseHelper.COL_RES_COURT + " = ? AND " +
                    DatabaseHelper.COL_RES_DATE  + " = ? AND " +
                    DatabaseHelper.COL_RES_HOUR  + " = ?",
                    new String[]{sport, String.valueOf(court), date, hour},
                    null, null, null
            );
            if (cursor.moveToFirst()) {
                return cursorToReservation(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al obtener reserva puntual", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    // ──────────────────────────────────────────
    // DELETE
    // ──────────────────────────────────────────

    /**
     * Elimina una reserva por su ID.
     * @return true si se eliminó correctamente.
     */
    public boolean deleteReservation(int reservationId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            int rows = db.delete(
                    DatabaseHelper.TABLE_RESERVATIONS,
                    DatabaseHelper.COL_RES_ID + " = ?",
                    new String[]{String.valueOf(reservationId)}
            );
            return rows > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error al eliminar reserva", e);
            return false;
        }
    }

    // ──────────────────────────────────────────
    // UPDATE (preparado para uso futuro)
    // ──────────────────────────────────────────

    /**
     * Actualiza una reserva existente.
     * Método preparado para uso futuro; actualmente no se utiliza en la UI.
     */
    public boolean updateReservation(int reservationId, String newDate, String newHour, int newCourt) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_RES_DATE,  newDate);
            values.put(DatabaseHelper.COL_RES_HOUR,  newHour);
            values.put(DatabaseHelper.COL_RES_COURT, newCourt);

            int rows = db.update(
                    DatabaseHelper.TABLE_RESERVATIONS,
                    values,
                    DatabaseHelper.COL_RES_ID + " = ?",
                    new String[]{String.valueOf(reservationId)}
            );
            return rows > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error al actualizar reserva", e);
            return false;
        }
    }

    // ──────────────────────────────────────────
    // HELPERS
    // ──────────────────────────────────────────

    private Reservation cursorToReservation(Cursor cursor) {
        Reservation r = new Reservation();
        r.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_ID)));
        r.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_USER_ID)));
        r.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_USERNAME)));
        r.setSport(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_SPORT)));
        r.setCourt(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_COURT)));
        r.setReservationDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_DATE)));
        r.setReservationHour(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_HOUR)));
        r.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RES_CREATED)));
        return r;
    }
}
