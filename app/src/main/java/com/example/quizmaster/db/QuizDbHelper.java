package com.example.quizmaster.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.quizmaster.model.Question;
import java.util.ArrayList;
import java.util.List;

public class QuizDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuizMaster.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_QUESTIONS = "questions";
    private static final String COL_ID = "id";
    private static final String COL_CONTENT = "content";
    private static final String COL_OPTIONS = "options";
    private static final String COL_ANSWERS = "answers";
    private static final String COL_IS_HISTORY = "is_history"; // 0 for current, 1 for history

    public QuizDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_QUESTIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CONTENT + " TEXT, " +
                COL_OPTIONS + " TEXT, " +
                COL_ANSWERS + " TEXT, " +
                COL_IS_HISTORY + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        onCreate(db);
    }

    public void addQuestion(String content, String optionsJson, String answersJson, boolean isHistory) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CONTENT, content);
        values.put(COL_OPTIONS, optionsJson);
        values.put(COL_ANSWERS, answersJson);
        values.put(COL_IS_HISTORY, isHistory ? 1 : 0);
        db.insert(TABLE_QUESTIONS, null, values);
    }

    public void deleteQuestion(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_QUESTIONS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void moveCurrentToHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_HISTORY, 1);
        db.update(TABLE_QUESTIONS, values, COL_IS_HISTORY + " = ?", new String[]{"0"});
    }

    public List<Question> getQuestions(boolean onlyHistory, String searchQuery) {
        List<Question> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = "";
        List<String> args = new ArrayList<>();

        if (onlyHistory) {
            selection += COL_IS_HISTORY + " = 1";
        } else {
            selection += COL_IS_HISTORY + " = 0";
        }

        if (searchQuery != null && !searchQuery.isEmpty()) {
            selection += " AND " + COL_CONTENT + " LIKE ?";
            args.add("%" + searchQuery + "%");
        }

        Cursor cursor = db.query(TABLE_QUESTIONS, null, selection, args.toArray(new String[0]), null, null, COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String content = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT));
                String opts = cursor.getString(cursor.getColumnIndexOrThrow(COL_OPTIONS));
                String ans = cursor.getString(cursor.getColumnIndexOrThrow(COL_ANSWERS));
                boolean isHist = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_HISTORY)) == 1;

                list.add(new Question(id, content, Question.jsonToStringList(opts), Question.jsonToIntList(ans), isHist));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}