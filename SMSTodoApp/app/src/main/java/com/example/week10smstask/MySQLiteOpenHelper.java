package com.example.week10smstask;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

/**
 * SQLite helper for the tasks database.
 * Table: tasks (id, task, done, created_at)
 */
public class MySQLiteOpenHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "tasks.db";
    private static final int DB_VERSION = 2;

    public static final String TABLE_NAME = "tasks";
    public static final String COL_ID = "id";
    public static final String COL_TASK = "task";
    public static final String COL_DONE = "done";
    public static final String COL_CREATED = "created_at";

    public MySQLiteOpenHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TASK + " TEXT NOT NULL, " +
                COL_DONE + " INTEGER DEFAULT 0, " +
                COL_CREATED + " INTEGER DEFAULT 0)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add created_at column for version 2
            db.execSQL("ALTER TABLE " + TABLE_NAME +
                    " ADD COLUMN " + COL_CREATED + " INTEGER DEFAULT 0");
        }
    }
}
