package com.example.dersalimauygulamasi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class UserDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "users_auth.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_USERS = "users";

    public static class UserRecord {
        public int id;
        public String username;
        public String email;
        public String password;

        public UserRecord(int id, String username, String email, String password) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.password = password;
        }
    }

    public UserDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "email TEXT, " +
                "password TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("email", email);
        cv.put("password", password);
        long res = db.insert(TABLE_USERS, null, cv);
        return res != -1;
    }

    public boolean checkUserLogin(String username, String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS + " WHERE username=? AND email=? AND password=?",
                new String[]{username, email, password}
        );
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean resetPassword(String username, String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);
        int rows = db.update(TABLE_USERS, cv, "username=? AND email=?", new String[]{username, email});
        return rows > 0;
    }

    public boolean updatePasswordById(int id, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);
        return db.update(TABLE_USERS, cv, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public void deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, "id=?", new String[]{String.valueOf(id)});
    }

    public List<UserRecord> getAllUsers() {
        List<UserRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, username, email, password FROM " + TABLE_USERS + " ORDER BY id DESC", null);
        while (c.moveToNext()) {
            list.add(new UserRecord(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3)
            ));
        }
        c.close();
        return list;
    }
    public java.util.List<String> getAllUsersInfo() {
        java.util.List<String> userList = new java.util.ArrayList<>();
        android.database.sqlite.SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT username, email, password FROM users", null);

        if (cursor.moveToFirst()) {
            do {
                String uName = cursor.getString(0);
                String email = cursor.getString(1);
                String pass = cursor.getString(2);
                userList.add("Kullanıcı: " + uName + "\nE-posta: " + email + "\nŞifre: " + pass);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return userList;
    }
}