package com.xiaoyaozhu.chpoetry.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.xiaoyaozhu.chpoetry.model.QuizRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * 诗词猜谜游戏记录数据库帮助类
 */
public class QuizRecordHelper extends SQLiteOpenHelper {
    private static final String TAG = "QuizRecordHelper";
    private static final String DATABASE_NAME = "quiz_records.db";
    private static final int DATABASE_VERSION = 1;
    
    // 表名
    private static final String TABLE_QUIZ_RECORDS = "quiz_records";
    
    // 列名
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TIMESTAMP = "timestamp";
    private static final String COLUMN_SCORE = "score";
    private static final String COLUMN_TOTAL_QUESTIONS = "total_questions";
    private static final String COLUMN_CORRECT_ANSWERS = "correct_answers";
    private static final String COLUMN_TOTAL_TIME_USED = "total_time_used";
    private static final String COLUMN_DIFFICULTY = "difficulty";
    private static final String COLUMN_ACCURACY = "accuracy";
    private static final String COLUMN_AVERAGE_TIME_PER_QUESTION = "average_time_per_question";
    
    // 创建表的SQL语句
    private static final String CREATE_TABLE_QUIZ_RECORDS = 
            "CREATE TABLE " + TABLE_QUIZ_RECORDS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_TIMESTAMP + " INTEGER NOT NULL, " +
            COLUMN_SCORE + " INTEGER NOT NULL, " +
            COLUMN_TOTAL_QUESTIONS + " INTEGER NOT NULL, " +
            COLUMN_CORRECT_ANSWERS + " INTEGER NOT NULL, " +
            COLUMN_TOTAL_TIME_USED + " INTEGER NOT NULL, " +
            COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
            COLUMN_ACCURACY + " REAL NOT NULL, " +
            COLUMN_AVERAGE_TIME_PER_QUESTION + " INTEGER NOT NULL" +
            ")";
    
    private static volatile QuizRecordHelper instance;
    
    private QuizRecordHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    public static QuizRecordHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (QuizRecordHelper.class) {
                if (instance == null) {
                    instance = new QuizRecordHelper(context);
                }
            }
        }
        return instance;
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_QUIZ_RECORDS);
        Log.d(TAG, "Quiz records table created");
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZ_RECORDS);
        onCreate(db);
    }
    
    /**
     * 保存游戏记录
     */
    public long saveRecord(QuizRecord record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_TIMESTAMP, record.getTimestamp());
        values.put(COLUMN_SCORE, record.getScore());
        values.put(COLUMN_TOTAL_QUESTIONS, record.getTotalQuestions());
        values.put(COLUMN_CORRECT_ANSWERS, record.getCorrectAnswers());
        values.put(COLUMN_TOTAL_TIME_USED, record.getTotalTimeUsed());
        values.put(COLUMN_DIFFICULTY, record.getDifficulty());
        values.put(COLUMN_ACCURACY, record.getAccuracy());
        values.put(COLUMN_AVERAGE_TIME_PER_QUESTION, record.getAverageTimePerQuestion());
        
        long id = db.insert(TABLE_QUIZ_RECORDS, null, values);
        db.close();
        return id;
    }
    
    /**
     * 获取所有游戏记录（按分数降序排列）
     */
    public List<QuizRecord> getAllRecords() {
        List<QuizRecord> records = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_QUIZ_RECORDS, null, null, null, null, null, 
                COLUMN_SCORE + " DESC, " + COLUMN_TIMESTAMP + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                QuizRecord record = cursorToRecord(cursor);
                records.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return records;
    }
    
    /**
     * 获取指定难度的游戏记录
     */
    public List<QuizRecord> getRecordsByDifficulty(String difficulty) {
        List<QuizRecord> records = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        
        String selection = COLUMN_DIFFICULTY + " = ?";
        String[] selectionArgs = {difficulty};
        
        Cursor cursor = db.query(TABLE_QUIZ_RECORDS, null, selection, selectionArgs, 
                null, null, COLUMN_TIMESTAMP + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                QuizRecord record = cursorToRecord(cursor);
                records.add(record);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return records;
    }
    
    /**
     * 获取最高分记录
     */
    public QuizRecord getBestRecord() {
        SQLiteDatabase db = getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_QUIZ_RECORDS, null, null, null, null, null, 
                COLUMN_SCORE + " DESC", "1");
        
        QuizRecord record = null;
        if (cursor.moveToFirst()) {
            record = cursorToRecord(cursor);
        }
        
        cursor.close();
        db.close();
        return record;
    }
    
    /**
     * 获取指定难度的最高分记录
     */
    public QuizRecord getBestRecordByDifficulty(String difficulty) {
        SQLiteDatabase db = getReadableDatabase();
        
        String selection = COLUMN_DIFFICULTY + " = ?";
        String[] selectionArgs = {difficulty};
        
        Cursor cursor = db.query(TABLE_QUIZ_RECORDS, null, selection, selectionArgs, 
                null, null, COLUMN_SCORE + " DESC", "1");
        
        QuizRecord record = null;
        if (cursor.moveToFirst()) {
            record = cursorToRecord(cursor);
        }
        
        cursor.close();
        db.close();
        return record;
    }
    
    /**
     * 删除记录
     */
    public int deleteRecord(long id) {
        SQLiteDatabase db = getWritableDatabase();
        String selection = COLUMN_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        
        int result = db.delete(TABLE_QUIZ_RECORDS, selection, selectionArgs);
        db.close();
        return result;
    }
    
    /**
     * 清空所有记录
     */
    public int clearAllRecords() {
        SQLiteDatabase db = getWritableDatabase();
        int result = db.delete(TABLE_QUIZ_RECORDS, null, null);
        db.close();
        return result;
    }
    
    /**
     * 获取记录总数
     */
    public int getRecordCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_QUIZ_RECORDS, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        
        cursor.close();
        db.close();
        return count;
    }
    
    /**
     * Cursor转换为QuizRecord对象
     */
    private QuizRecord cursorToRecord(Cursor cursor) {
        QuizRecord record = new QuizRecord();
        record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        record.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
        record.setScore(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SCORE)));
        record.setTotalQuestions(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_QUESTIONS)));
        record.setCorrectAnswers(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CORRECT_ANSWERS)));
        record.setTotalTimeUsed(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_TIME_USED)));
        record.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)));
        record.setAccuracy(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ACCURACY)));
        record.setAverageTimePerQuestion(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_AVERAGE_TIME_PER_QUESTION)));
        return record;
    }
}