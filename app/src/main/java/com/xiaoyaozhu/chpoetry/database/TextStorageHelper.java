package com.xiaoyaozhu.chpoetry.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.xiaoyaozhu.chpoetry.model.SavedTextItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 本地文本存储数据库帮助类
 */
public class TextStorageHelper extends SQLiteOpenHelper {
    private static final String TAG = "TextStorageHelper";
    private static final String DATABASE_NAME = "text_storage.db";
    private static final int DATABASE_VERSION = 2;
    
    // 表名
    private static final String TABLE_SAVED_TEXTS = "saved_texts";
    
    // 列名
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_CONTENT = "content";
    private static final String COLUMN_PREVIEW = "preview";
    private static final String COLUMN_CREATE_TIME = "create_time";
    private static final String COLUMN_UPDATE_TIME = "update_time";
    private static final String COLUMN_TEXT_COLOR = "text_color";
    private static final String COLUMN_TEXT_SIZE = "text_size";
    private static final String COLUMN_FONT_TYPE = "font_type";
    private static final String COLUMN_ORIENTATION = "orientation";
    private static final String COLUMN_ALIGNMENT = "alignment";
    private static final String COLUMN_HAS_SHADOW = "has_shadow";
    private static final String COLUMN_HAS_OUTLINE = "has_outline";
    private static final String COLUMN_HAS_GLOW = "has_glow";
    private static final String COLUMN_HAS_UNDERLINE = "has_underline";
    private static final String COLUMN_HAS_STRIKE_THROUGH = "has_strike_through";
    private static final String COLUMN_BACKGROUND_COLOR = "background_color";
    private static final String COLUMN_BACKGROUND_IMAGE_URI = "background_image_uri";
    
    // 创建表的SQL语句
    private static final String CREATE_TABLE_SAVED_TEXTS = 
            "CREATE TABLE " + TABLE_SAVED_TEXTS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_TITLE + " TEXT NOT NULL, " +
            COLUMN_CONTENT + " TEXT NOT NULL, " +
            COLUMN_PREVIEW + " TEXT, " +
            COLUMN_CREATE_TIME + " INTEGER NOT NULL, " +
            COLUMN_UPDATE_TIME + " INTEGER NOT NULL, " +
            COLUMN_TEXT_COLOR + " INTEGER DEFAULT -16777216, " +
            COLUMN_TEXT_SIZE + " REAL DEFAULT 18.0, " +
            COLUMN_FONT_TYPE + " INTEGER DEFAULT 0, " +
            COLUMN_ORIENTATION + " INTEGER DEFAULT 0, " +
            COLUMN_ALIGNMENT + " INTEGER DEFAULT 1, " +
            COLUMN_HAS_SHADOW + " INTEGER DEFAULT 0, " +
            COLUMN_HAS_OUTLINE + " INTEGER DEFAULT 0, " +
            COLUMN_HAS_GLOW + " INTEGER DEFAULT 0, " +
            COLUMN_HAS_UNDERLINE + " INTEGER DEFAULT 0, " +
            COLUMN_HAS_STRIKE_THROUGH + " INTEGER DEFAULT 0, " +
            COLUMN_BACKGROUND_COLOR + " INTEGER DEFAULT -1, " +
            COLUMN_BACKGROUND_IMAGE_URI + " TEXT" +
            ")";
    
    private static TextStorageHelper instance;
    
    private TextStorageHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    public static synchronized TextStorageHelper getInstance(Context context) {
        if (instance == null) {
            instance = new TextStorageHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SAVED_TEXTS);
        Log.d(TAG, "数据库表创建成功");
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库升级逻辑
        if (oldVersion < 2) {
            // 添加背景相关字段
            db.execSQL("ALTER TABLE " + TABLE_SAVED_TEXTS + " ADD COLUMN " + COLUMN_BACKGROUND_COLOR + " INTEGER DEFAULT -1");
            db.execSQL("ALTER TABLE " + TABLE_SAVED_TEXTS + " ADD COLUMN " + COLUMN_BACKGROUND_IMAGE_URI + " TEXT");
            Log.d(TAG, "数据库已升级到版本 " + newVersion);
        }
    }
    
    /**
     * 保存文本项目
     */
    public long saveText(SavedTextItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_CONTENT, item.getContent());
        values.put(COLUMN_PREVIEW, item.getPreview());
        values.put(COLUMN_CREATE_TIME, item.getCreateTime());
        values.put(COLUMN_UPDATE_TIME, item.getUpdateTime());
        values.put(COLUMN_TEXT_COLOR, item.getTextColor());
        values.put(COLUMN_TEXT_SIZE, item.getTextSize());
        values.put(COLUMN_FONT_TYPE, item.getFontType());
        values.put(COLUMN_ORIENTATION, item.getOrientation());
        values.put(COLUMN_ALIGNMENT, item.getAlignment());
        values.put(COLUMN_HAS_SHADOW, item.isHasShadow() ? 1 : 0);
        values.put(COLUMN_HAS_OUTLINE, item.isHasOutline() ? 1 : 0);
        values.put(COLUMN_HAS_GLOW, item.isHasGlow() ? 1 : 0);
        values.put(COLUMN_HAS_UNDERLINE, item.isHasUnderline() ? 1 : 0);
        values.put(COLUMN_HAS_STRIKE_THROUGH, item.isHasStrikeThrough() ? 1 : 0);
        values.put(COLUMN_BACKGROUND_COLOR, item.getBackgroundColor());
        values.put(COLUMN_BACKGROUND_IMAGE_URI, item.getBackgroundImageUri());
        
        long id = db.insert(TABLE_SAVED_TEXTS, null, values);
        db.close();
        
        if (id != -1) {
            Log.d(TAG, "文本保存成功，ID: " + id);
        } else {
            Log.e(TAG, "文本保存失败");
        }
        
        return id;
    }
    
    /**
     * 更新文本项目
     */
    public int updateText(SavedTextItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_CONTENT, item.getContent());
        values.put(COLUMN_PREVIEW, item.getPreview());
        values.put(COLUMN_UPDATE_TIME, item.getUpdateTime());
        values.put(COLUMN_TEXT_COLOR, item.getTextColor());
        values.put(COLUMN_TEXT_SIZE, item.getTextSize());
        values.put(COLUMN_FONT_TYPE, item.getFontType());
        values.put(COLUMN_ORIENTATION, item.getOrientation());
        values.put(COLUMN_ALIGNMENT, item.getAlignment());
        values.put(COLUMN_HAS_SHADOW, item.isHasShadow() ? 1 : 0);
        values.put(COLUMN_HAS_OUTLINE, item.isHasOutline() ? 1 : 0);
        values.put(COLUMN_HAS_GLOW, item.isHasGlow() ? 1 : 0);
        values.put(COLUMN_HAS_UNDERLINE, item.isHasUnderline() ? 1 : 0);
        values.put(COLUMN_HAS_STRIKE_THROUGH, item.isHasStrikeThrough() ? 1 : 0);
        values.put(COLUMN_BACKGROUND_COLOR, item.getBackgroundColor());
        values.put(COLUMN_BACKGROUND_IMAGE_URI, item.getBackgroundImageUri());
        
        int rowsAffected = db.update(TABLE_SAVED_TEXTS, values, 
                COLUMN_ID + " = ?", new String[]{String.valueOf(item.getId())});
        db.close();
        
        if (rowsAffected > 0) {
            Log.d(TAG, "文本更新成功，ID: " + item.getId());
        } else {
            Log.e(TAG, "文本更新失败，ID: " + item.getId());
        }
        
        return rowsAffected;
    }
    
    /**
     * 删除文本项目
     */
    public int deleteText(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_SAVED_TEXTS, 
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        
        if (rowsDeleted > 0) {
            Log.d(TAG, "文本删除成功，ID: " + id);
        } else {
            Log.e(TAG, "文本删除失败，ID: " + id);
        }
        
        return rowsDeleted;
    }
    
    /**
     * 根据ID获取文本项目
     */
    public SavedTextItem getTextById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SAVED_TEXTS, null, 
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)}, 
                null, null, null);
        
        SavedTextItem item = null;
        if (cursor != null && cursor.moveToFirst()) {
            item = cursorToSavedTextItem(cursor);
            cursor.close();
        }
        db.close();
        
        return item;
    }
    
    /**
     * 获取所有文本项目（按更新时间倒序）
     */
    public List<SavedTextItem> getAllTexts() {
        List<SavedTextItem> textList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_SAVED_TEXTS, null, null, null, 
                null, null, COLUMN_UPDATE_TIME + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                SavedTextItem item = cursorToSavedTextItem(cursor);
                textList.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        
        Log.d(TAG, "获取到 " + textList.size() + " 个保存的文本");
        return textList;
    }
    
    /**
     * 搜索文本项目
     */
    public List<SavedTextItem> searchTexts(String keyword) {
        List<SavedTextItem> textList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = COLUMN_TITLE + " LIKE ? OR " + COLUMN_CONTENT + " LIKE ?";
        String[] selectionArgs = {"%" + keyword + "%", "%" + keyword + "%"};
        
        Cursor cursor = db.query(TABLE_SAVED_TEXTS, null, selection, selectionArgs,
                null, null, COLUMN_UPDATE_TIME + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                SavedTextItem item = cursorToSavedTextItem(cursor);
                textList.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        
        Log.d(TAG, "搜索到 " + textList.size() + " 个匹配的文本");
        return textList;
    }
    
    /**
     * 获取文本项目总数
     */
    public int getTextCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SAVED_TEXTS, null);
        
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        
        return count;
    }
    
    /**
     * Cursor转换为SavedTextItem对象
     */
    private SavedTextItem cursorToSavedTextItem(Cursor cursor) {
        SavedTextItem item = new SavedTextItem();
        
        item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        item.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)));
        item.setPreview(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PREVIEW)));
        item.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATE_TIME)));
        item.setUpdateTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_UPDATE_TIME)));
        item.setTextColor(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TEXT_COLOR)));
        item.setTextSize(cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_TEXT_SIZE)));
        item.setFontType(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FONT_TYPE)));
        item.setOrientation(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORIENTATION)));
        item.setAlignment(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ALIGNMENT)));
        item.setHasShadow(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAS_SHADOW)) == 1);
        item.setHasOutline(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAS_OUTLINE)) == 1);
        item.setHasGlow(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAS_GLOW)) == 1);
        item.setHasUnderline(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAS_UNDERLINE)) == 1);
        item.setHasStrikeThrough(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAS_STRIKE_THROUGH)) == 1);
        
        // 处理可能不存在的背景字段（兼容旧版本数据库）
        int backgroundColorIndex = cursor.getColumnIndex(COLUMN_BACKGROUND_COLOR);
        if (backgroundColorIndex != -1) {
            item.setBackgroundColor(cursor.getInt(backgroundColorIndex));
        }
        
        int backgroundImageUriIndex = cursor.getColumnIndex(COLUMN_BACKGROUND_IMAGE_URI);
        if (backgroundImageUriIndex != -1) {
            item.setBackgroundImageUri(cursor.getString(backgroundImageUriIndex));
        }
        
        return item;
    }
}