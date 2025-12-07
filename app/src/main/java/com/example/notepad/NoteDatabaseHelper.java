package com.example.notepad;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class NoteDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_NAME = "notes";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_TIMESTAMP = "timestamp";
    public static final String COLUMN_TAG = "tag";

    private static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_TITLE + " TEXT, " +
            COLUMN_CONTENT + " TEXT, " +
            COLUMN_TIMESTAMP + " INTEGER, " +
            COLUMN_TAG + " TEXT)";

    public NoteDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // 添加标签列
            db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_TAG + " TEXT");
        }
    }

    // 添加笔记
    public long addNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_TIMESTAMP, note.getTimestamp());
        values.put(COLUMN_TAG, note.getTag());

        long id = db.insert(TABLE_NAME, null, values);
        db.close();
        return id;
    }

    // 更新笔记
    public int updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_TIMESTAMP, note.getTimestamp());
        values.put(COLUMN_TAG, note.getTag());

        int rowsAffected = db.update(TABLE_NAME, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(note.getId())});
        db.close();
        return rowsAffected;
    }

    // 删除笔记
    public void deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 获取所有笔记
    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int titleIndex = cursor.getColumnIndex(COLUMN_TITLE);
                int contentIndex = cursor.getColumnIndex(COLUMN_CONTENT);
                int timestampIndex = cursor.getColumnIndex(COLUMN_TIMESTAMP);
                int tagIndex = cursor.getColumnIndex(COLUMN_TAG);
                
                if (idIndex != -1) note.setId(cursor.getInt(idIndex));
                if (titleIndex != -1) note.setTitle(cursor.getString(titleIndex));
                if (contentIndex != -1) note.setContent(cursor.getString(contentIndex));
                if (timestampIndex != -1) note.setTimestamp(cursor.getLong(timestampIndex));
                if (tagIndex != -1) note.setTag(cursor.getString(tagIndex));
                
                notes.add(note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notes;
    }

    // 根据关键词搜索笔记（标题、内容或标签）
    public List<Note> searchNotes(String keyword) {
        List<Note> notes = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NAME + " WHERE " +
                COLUMN_TITLE + " LIKE ? OR " + COLUMN_CONTENT + " LIKE ? OR " + COLUMN_TAG + " LIKE ? ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{"%" + keyword + "%", "%" + keyword + "%", "%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int titleIndex = cursor.getColumnIndex(COLUMN_TITLE);
                int contentIndex = cursor.getColumnIndex(COLUMN_CONTENT);
                int timestampIndex = cursor.getColumnIndex(COLUMN_TIMESTAMP);
                int tagIndex = cursor.getColumnIndex(COLUMN_TAG);
                
                if (idIndex != -1) note.setId(cursor.getInt(idIndex));
                if (titleIndex != -1) note.setTitle(cursor.getString(titleIndex));
                if (contentIndex != -1) note.setContent(cursor.getString(contentIndex));
                if (timestampIndex != -1) note.setTimestamp(cursor.getLong(timestampIndex));
                if (tagIndex != -1) note.setTag(cursor.getString(tagIndex));
                
                notes.add(note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notes;
    }
    
    // 根据标签筛选笔记
    public List<Note> getNotesByTag(String tag) {
        List<Note> notes = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NAME + " WHERE " +
                COLUMN_TAG + " = ? ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{tag});

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int titleIndex = cursor.getColumnIndex(COLUMN_TITLE);
                int contentIndex = cursor.getColumnIndex(COLUMN_CONTENT);
                int timestampIndex = cursor.getColumnIndex(COLUMN_TIMESTAMP);
                int tagIndex = cursor.getColumnIndex(COLUMN_TAG);
                
                if (idIndex != -1) note.setId(cursor.getInt(idIndex));
                if (titleIndex != -1) note.setTitle(cursor.getString(titleIndex));
                if (contentIndex != -1) note.setContent(cursor.getString(contentIndex));
                if (timestampIndex != -1) note.setTimestamp(cursor.getLong(timestampIndex));
                if (tagIndex != -1) note.setTag(cursor.getString(tagIndex));
                
                notes.add(note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notes;
    }

    // 根据ID获取笔记
    public Note getNoteById(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_NAME, new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_TIMESTAMP, COLUMN_TAG},
                COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null, null);

        Note note = null;
        if (cursor != null && cursor.moveToFirst()) {
            note = new Note();
            int idIndex = cursor.getColumnIndex(COLUMN_ID);
            int titleIndex = cursor.getColumnIndex(COLUMN_TITLE);
            int contentIndex = cursor.getColumnIndex(COLUMN_CONTENT);
            int timestampIndex = cursor.getColumnIndex(COLUMN_TIMESTAMP);
            int tagIndex = cursor.getColumnIndex(COLUMN_TAG);
            
            if (idIndex != -1) note.setId(cursor.getInt(idIndex));
            if (titleIndex != -1) note.setTitle(cursor.getString(titleIndex));
            if (contentIndex != -1) note.setContent(cursor.getString(contentIndex));
            if (timestampIndex != -1) note.setTimestamp(cursor.getLong(timestampIndex));
            if (tagIndex != -1) note.setTag(cursor.getString(tagIndex));
            cursor.close();
        }
        db.close();
        return note;
    }
}