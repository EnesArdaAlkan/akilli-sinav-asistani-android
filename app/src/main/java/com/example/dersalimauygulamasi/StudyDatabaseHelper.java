package com.example.dersalimauygulamasi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudyDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ders_calisma_gecmisi.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_HISTORY = "study_history";
    private static final String COL_ID = "id";
    private static final String COL_COURSE_TITLE = "course_title";
    private static final String COL_NOTE_TITLE = "note_title";
    private static final String COL_NOTE_CONTENT = "note_content";
    private static final String COL_PAST_TITLE = "past_title";
    private static final String COL_PAST_CONTENT = "past_content";
    private static final String COL_SOURCE_MODE = "source_mode";
    private static final String COL_EXAM_TYPE = "exam_type";
    private static final String COL_LEVEL = "level";
    private static final String COL_QUESTION_INDEX = "question_index";
    private static final String COL_CORRECT_COUNT = "correct_count";
    private static final String COL_UPDATED_AT = "updated_at";

    public static class StudySession {
        public long id;
        public String courseTitle;
        public String noteTitle;
        public String noteContent;
        public String pastTitle;
        public String pastContent;
        public String sourceMode;
        public String examType;
        public String level;
        public int questionIndex;
        public int correctCount;
        public String updatedAt;
    }

    public StudyDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_HISTORY + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_COURSE_TITLE + " TEXT, " +
                COL_NOTE_TITLE + " TEXT, " +
                COL_NOTE_CONTENT + " TEXT, " +
                COL_PAST_TITLE + " TEXT, " +
                COL_PAST_CONTENT + " TEXT, " +
                COL_SOURCE_MODE + " TEXT, " +
                COL_EXAM_TYPE + " TEXT, " +
                COL_LEVEL + " TEXT, " +
                COL_QUESTION_INDEX + " INTEGER, " +
                COL_CORRECT_COUNT + " INTEGER, " +
                COL_UPDATED_AT + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        onCreate(db);
    }

    // Aynı ders başlığı varsa günceller, yoksa yeni kayıt ekler
    public void saveOrUpdateSession(
            String courseTitle,
            String noteTitle,
            String noteContent,
            String pastTitle,
            String pastContent,
            String sourceMode,
            String examType,
            String level,
            int questionIndex,
            int correctCount
    ) {
        SQLiteDatabase db = this.getWritableDatabase();
        String now = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());

        ContentValues values = new ContentValues();
        values.put(COL_COURSE_TITLE, courseTitle);
        values.put(COL_NOTE_TITLE, noteTitle);
        values.put(COL_NOTE_CONTENT, noteContent);
        values.put(COL_PAST_TITLE, pastTitle);
        values.put(COL_PAST_CONTENT, pastContent);
        values.put(COL_SOURCE_MODE, sourceMode);
        values.put(COL_EXAM_TYPE, examType);
        values.put(COL_LEVEL, level);
        values.put(COL_QUESTION_INDEX, questionIndex);
        values.put(COL_CORRECT_COUNT, correctCount);
        values.put(COL_UPDATED_AT, now);

        Cursor cursor = db.query(
                TABLE_HISTORY,
                new String[]{COL_ID},
                COL_COURSE_TITLE + "=?",
                new String[]{courseTitle},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            long existingId = cursor.getLong(0);
            db.update(TABLE_HISTORY, values, COL_ID + "=?", new String[]{String.valueOf(existingId)});
            cursor.close();
        } else {
            if (cursor != null) cursor.close();
            db.insert(TABLE_HISTORY, null, values);
        }
    }

    // Tüm geçmiş çalışmaları en yeniden eskiye sıralı getirir
    public List<StudySession> getAllSessions() {
        List<StudySession> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HISTORY, null, null, null, null, null, COL_ID + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                StudySession s = new StudySession();
                s.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
                s.courseTitle = cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_TITLE));
                s.noteTitle = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_TITLE));
                s.noteContent = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_CONTENT));
                s.pastTitle = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAST_TITLE));
                s.pastContent = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAST_CONTENT));
                s.sourceMode = cursor.getString(cursor.getColumnIndexOrThrow(COL_SOURCE_MODE));
                s.examType = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXAM_TYPE));
                s.level = cursor.getString(cursor.getColumnIndexOrThrow(COL_LEVEL));
                s.questionIndex = cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUESTION_INDEX));
                s.correctCount = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CORRECT_COUNT));
                s.updatedAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_UPDATED_AT));
                list.add(s);
            }
            cursor.close();
        }
        return list;
    }

    public void deleteSession(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HISTORY, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
public void renameSession(long id, String newTitle) {
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COL_COURSE_TITLE, newTitle);
    db.update(TABLE_HISTORY, values, COL_ID + "=?", new String[]{String.valueOf(id)});
   }
}