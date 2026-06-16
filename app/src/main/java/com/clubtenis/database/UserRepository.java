package com.clubtenis.database;

// DATABASE LAYER
// TODO: Sustituir SQLite por API REST o backend en producción.

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.clubtenis.models.User;

/**
 * Repositorio de usuarios. Único punto de acceso a la tabla 'users'.
 * Las Activities NO deben acceder directamente a SQLite.
 */
public class UserRepository {

    private static final String TAG = "UserRepository";

    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // ──────────────────────────────────────────
    // LOGIN
    // ──────────────────────────────────────────

    /**
     * Valida credenciales. Devuelve el User si son correctas, null en caso contrario.
     */
    public User login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;
        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_USERS,
                    null,
                    DatabaseHelper.COL_USERNAME + " = ? AND " + DatabaseHelper.COL_PASSWORD + " = ?",
                    new String[]{username, password},
                    null, null, null
            );
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error en login", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return user;
    }

    // ──────────────────────────────────────────
    // READ
    // ──────────────────────────────────────────

    /**
     * Obtiene un usuario por su ID.
     */
    public User getUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;
        Cursor cursor = null;
        try {
            cursor = db.query(
                    DatabaseHelper.TABLE_USERS,
                    null,
                    DatabaseHelper.COL_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)},
                    null, null, null
            );
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error al obtener usuario", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return user;
    }

    // ──────────────────────────────────────────
    // DATOS DE PRUEBA
    // ──────────────────────────────────────────

    /**
     * Inserta los usuarios de prueba si no existen ya en la BD.
     * Se llama automáticamente al iniciar la aplicación.
     */
    public void insertDefaultUsers() {
        String[][] defaults = {
                {"1001", "1234"},
                {"1002", "1234"},
                {"1003", "1234"},
                {"1004", "1234"},
                {"1005", "1234"}
        };
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        for (String[] u : defaults) {
            // Verificar si ya existe
            Cursor cursor = null;
            try {
                cursor = db.query(
                        DatabaseHelper.TABLE_USERS,
                        new String[]{DatabaseHelper.COL_USER_ID},
                        DatabaseHelper.COL_USERNAME + " = ?",
                        new String[]{u[0]},
                        null, null, null
                );
                if (!cursor.moveToFirst()) {
                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.COL_USERNAME, u[0]);
                    values.put(DatabaseHelper.COL_PASSWORD, u[1]);
                    db.insert(DatabaseHelper.TABLE_USERS, null, values);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error insertando usuario por defecto: " + u[0], e);
            } finally {
                if (cursor != null) cursor.close();
            }
        }
    }

    // ──────────────────────────────────────────
    // HELPERS
    // ──────────────────────────────────────────

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
        user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USERNAME)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PASSWORD)));
        return user;
    }
}
