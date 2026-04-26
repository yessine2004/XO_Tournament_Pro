package com.example.xotournament;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.Date;

public class GameDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "xo_tournament.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_NAME = "games";

    private static final String COL_ID = "id";
    private static final String COL_DATE = "date";
    private static final String COL_WINNER = "winner";
    private static final String COL_SCORE_X = "score_x";
    private static final String COL_SCORE_O = "score_o";
    private static final String COL_SCORE_NULL = "score_null";
    private static final String COL_MODE = "mode";
    private static final String COL_GRID_SIZE = "grid_size";
    private static final String COL_P1_NAME = "p1_name";
    private static final String COL_P2_NAME = "p2_name";

    public GameDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_DATE + " LONG, " +
            COL_WINNER + " TEXT, " +
            COL_SCORE_X + " INTEGER, " +
            COL_SCORE_O + " INTEGER, " +
            COL_SCORE_NULL + " INTEGER, " +
            COL_MODE + " TEXT, " +
            COL_GRID_SIZE + " INTEGER, " +
            COL_P1_NAME + " TEXT DEFAULT 'Joueur X', " +
            COL_P2_NAME + " TEXT DEFAULT 'Joueur O')";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void addRecord(GameRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_DATE, record.date.getTime());
        values.put(COL_WINNER, record.winner);
        values.put(COL_SCORE_X, record.scoreX);
        values.put(COL_SCORE_O, record.scoreO);
        values.put(COL_SCORE_NULL, record.scoreNull);
        values.put(COL_MODE, record.mode);
        values.put(COL_GRID_SIZE, record.gridSize);
        values.put(COL_P1_NAME, record.p1Name);
        values.put(COL_P2_NAME, record.p2Name);

        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    public ArrayList<GameRecord> getAllRecords() {
        ArrayList<GameRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
            "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_DATE + " DESC LIMIT 30", null);

        if (cursor.moveToFirst()) {
            do {
                GameRecord record = new GameRecord(
                    new Date(cursor.getLong(cursor.getColumnIndexOrThrow(COL_DATE))),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_WINNER)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_SCORE_X)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_SCORE_O)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_SCORE_NULL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MODE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_GRID_SIZE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_P1_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_P2_NAME))
                );
                records.add(record);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return records;
    }

    /**
     * Retourne les statistiques globales : [total, xWins, oWins, draws]
     */
    public int[] getGlobalStats() {
        int[] stats = new int[4];
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery(
            "SELECT COUNT(*), " +
            "SUM(CASE WHEN winner NOT IN ('O','Aucun') THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN winner = 'O' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN winner = 'Aucun' THEN 1 ELSE 0 END) " +
            "FROM " + TABLE_NAME, null);

        if (c.moveToFirst()) {
            stats[0] = c.getInt(0);
            stats[1] = c.getInt(1);
            stats[2] = c.getInt(2);
            stats[3] = c.getInt(3);
        }
        c.close();
        db.close();
        return stats;
    }

    /**
     * Retourne le mode le plus utilisé ("2P" ou "AI")
     */
    public String getFavoriteMode() {
        SQLiteDatabase db = this.getReadableDatabase();
        String result = "—";
        Cursor c = db.rawQuery(
            "SELECT " + COL_MODE + ", COUNT(*) as cnt FROM " + TABLE_NAME +
            " GROUP BY " + COL_MODE + " ORDER BY cnt DESC LIMIT 1", null);
        if (c.moveToFirst()) {
            result = c.getString(0);
        }
        c.close();
        db.close();
        return result;
    }

    /**
     * Retourne la taille de grille la plus utilisée
     */
    public String getFavoriteGridSize() {
        SQLiteDatabase db = this.getReadableDatabase();
        String result = "—";
        Cursor c = db.rawQuery(
            "SELECT " + COL_GRID_SIZE + ", COUNT(*) as cnt FROM " + TABLE_NAME +
            " GROUP BY " + COL_GRID_SIZE + " ORDER BY cnt DESC LIMIT 1", null);
        if (c.moveToFirst()) {
            int size = c.getInt(0);
            result = size + "×" + size;
        }
        c.close();
        db.close();
        return result;
    }

    public void deleteAllRecords() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_NAME);
        db.close();
    }
}
