package com.clubtenis.database;

// DATABASE LAYER
// TODO: Sustituir SQLite por API REST o backend en producción.

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Helper principal de la base de datos SQLite.
 * Gestiona creación y migraciones de esquema.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "clubtenis.db";
    private static final int DATABASE_VERSION = 1;

    // ──────────────────────────────────────────
    // Tabla USERS
    // ──────────────────────────────────────────
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
            COL_USER_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_USERNAME  + " TEXT UNIQUE NOT NULL, " +
            COL_PASSWORD  + " TEXT NOT NULL" +
            ");";

    // ──────────────────────────────────────────
    // Tabla RESERVATIONS
    // ──────────────────────────────────────────
    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String COL_RES_ID       = "id";
    public static final String COL_RES_USER_ID  = "user_id";
    public static final String COL_RES_USERNAME = "username";
    public static final String COL_RES_SPORT    = "sport";
    public static final String COL_RES_COURT    = "court";
    public static final String COL_RES_DATE     = "reservation_date";
    public static final String COL_RES_HOUR     = "reservation_hour";
    public static final String COL_RES_CREATED  = "created_at";

    private static final String CREATE_TABLE_RESERVATIONS =
            "CREATE TABLE " + TABLE_RESERVATIONS + " (" +
            COL_RES_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_RES_USER_ID  + " INTEGER NOT NULL, " +
            COL_RES_USERNAME + " TEXT NOT NULL, " +
            COL_RES_SPORT    + " TEXT NOT NULL, " +
            COL_RES_COURT    + " INTEGER NOT NULL, " +
            COL_RES_DATE     + " TEXT NOT NULL, " +
            COL_RES_HOUR     + " TEXT NOT NULL, " +
            COL_RES_CREATED  + " TEXT NOT NULL" +
            ");";

    // Singleton
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_RESERVATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // En versiones futuras aplicar migraciones incrementales.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}
