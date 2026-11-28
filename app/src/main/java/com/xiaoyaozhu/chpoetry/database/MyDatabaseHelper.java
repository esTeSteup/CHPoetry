package com.xiaoyaozhu.chpoetry.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.xiaoyaozhu.chpoetry.bean.Category;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.bean.Poet;
import com.xiaoyaozhu.chpoetry.utils.ImportProgressCallback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class MyDatabaseHelper extends SQLiteOpenHelper {
    // 单例实例
    private static volatile MyDatabaseHelper instance;
    private static final String DATABASE_NAME = "mydatabase.db";
    private static final int DATABASE_VERSION = 7;

    public MyDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * 获取单例（双重校验锁模式）
     */
    public static MyDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (MyDatabaseHelper.class) {
                if (instance == null) {
                    instance = new MyDatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_POEMS = "CREATE TABLE poems ("
                + "Id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "RealId INTEGER,"
                + "Title TEXT,"
                + "Dynasty TEXT,"
                + "Author TEXT,"
                + "AuthorId INTEGER,"
                + "Kind TEXT,"
                + "Content TEXT,"
                + "Translation TEXT,"
                + "Comment TEXT,"
                + "Intro TEXT,"
                + "Annotation TEXT,"
                + "PostsCount INTEGER)";

        String CREATE_MYPOEMS = "CREATE TABLE mypoems ("
                + "Id INTEGER,"
                + "RealId INTEGER,"
                + "Title TEXT,"
                + "Dynasty TEXT,"
                + "Author TEXT,"
                + "AuthorId INTEGER,"
                + "Kind TEXT,"
                + "Content TEXT,"
                + "Translation TEXT,"
                + "Comment TEXT,"
                + "Intro TEXT,"
                + "Annotation TEXT,"
                + "PostsCount INTEGER,"
                + "Sentence TEXT,"
                + "MyTag TEXT,"
                + "addTime DATETIME DEFAULT (strftime('%s', 'now')))";

        String CREATE_POETS = "CREATE TABLE poets ("
                + "Id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "RealId INTEGER,"
                + "Name TEXT,"
                + "Dynasty TEXT,"
                + "BirthYear TEXT,"
                + "DeathYear TEXT,"
                + "Description TEXT)";

        String CREATE_TABLE_CATEGORIES = "CREATE TABLE categories ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "parentId INTEGER DEFAULT 0)";

        String CREATE_TABLE_POEM_CATEGORIES = "CREATE TABLE poem_categories ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "poem_id INTEGER,"
                + "category_id INTEGER,"
                + "FOREIGN KEY (poem_id) REFERENCES poems(id),"
                + "FOREIGN KEY (category_id) REFERENCES categories(id))";

        String CREATE_TABLE_CATEGORY_CLOSURE = "CREATE TABLE category_closure ("
                + "ancestor_id INTEGER NOT NULL,"
                + "descendant_id INTEGER NOT NULL,"
                + "depth INTEGER NOT NULL,"
                + "PRIMARY KEY (ancestor_id, descendant_id),"
                + "FOREIGN KEY (ancestor_id) REFERENCES categories(id),"
                + "FOREIGN KEY (descendant_id) REFERENCES categories(id))";

        db.execSQL(CREATE_POEMS);
        db.execSQL(CREATE_MYPOEMS);
        db.execSQL(CREATE_POETS);
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_POEM_CATEGORIES);
        db.execSQL(CREATE_TABLE_CATEGORY_CLOSURE);

        // 建立索引
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_poems_dynasty ON poems(dynasty)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_poems_author ON poems(AuthorId)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_poets_id ON poets(Id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS poems");
        db.execSQL("DROP TABLE IF EXISTS mypoems");
        db.execSQL("DROP TABLE IF EXISTS poets");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS poem_categories");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS category_closure");
        onCreate(db);
    }

    //插入数据
    public long insertPoem(Poem poem) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("RealId", poem.getRealId());
        values.put("Title", poem.getTitle());
        values.put("Dynasty", poem.getDynasty());
        values.put("Author", poem.getAuthor());
        values.put("AuthorId", poem.getAuthorId());
        values.put("Kind", poem.getKind());
        values.put("Content", poem.getContent());
        values.put("Translation", poem.getTranslation());
        values.put("Comment", poem.getComment());
        values.put("Intro", poem.getIntro());
        values.put("Annotation", poem.getAnnotation());
        values.put("PostsCount", poem.getPostsCount());

        long cnt = db.insert("poems", null, values);
        db.close(); // 关闭数据库连接
        return cnt;
    }

    /**
     * 检查ID是否已存在（备用方案）
     */
    public boolean isIdExists(int id) {
        Poem existingPoem = getPoemById(id);
        return existingPoem != null;
    }

    public void insertPoem(Poem poem, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("RealId", poem.getRealId());
        values.put("Title", poem.getTitle());
        values.put("Dynasty", poem.getDynasty());
        values.put("Author", poem.getAuthor());
        values.put("AuthorId", poem.getAuthorId());
        values.put("Kind", poem.getKind());
        values.put("Content", poem.getContent());
        values.put("Translation", poem.getTranslation());
        values.put("Comment", poem.getComment());
        values.put("Intro", poem.getIntro());
        values.put("Annotation", poem.getAnnotation());
        values.put("PostsCount", poem.getPostsCount());

        db.insert("poems", null, values);
    }

    public boolean insertMyPoem(MyPoem poem) {
        SQLiteDatabase db = this.getWritableDatabase();

        if (checkIsExistMyPoem(poem.getRealId())) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("Id", poem.getId());
        values.put("RealId", poem.getRealId());
        values.put("Title", poem.getTitle());
        values.put("Dynasty", poem.getDynasty());
        values.put("Author", poem.getAuthor());
        values.put("AuthorId", poem.getAuthorId());
        values.put("Kind", poem.getKind());
        values.put("Content", poem.getContent());
        values.put("Translation", poem.getTranslation());
        values.put("Comment", poem.getComment());
        values.put("Intro", poem.getIntro());
        values.put("Annotation", poem.getAnnotation());
        values.put("PostsCount", poem.getPostsCount());
        values.put("Sentence", poem.getSentence());
        values.put("MyTag", poem.getMyTag());

        db.insert("mypoems", null, values);
        db.close(); // 关闭数据库连接
        return true;
    }

    // 检查我的收藏是否已经存在这首诗
    @SuppressLint("Range")
    public boolean checkIsExistMyPoem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM mypoems WHERE Id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor != null && cursor.getCount() > 0) {
            cursor.close();
            db.close();
            return true;
        } else {
            return false;
        }
    }

    //查询所有数据
    @SuppressLint("Range")
    public List<Poem> getAllPoems() {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("poems", null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    @SuppressLint("Range")
    public List<MyPoem> getAllMyPoems() {
        List<MyPoem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("mypoems", null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                MyPoem poem = new MyPoem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poem.setSentence(cursor.getString(cursor.getColumnIndex("Sentence")));
                poem.setMyTag(cursor.getString(cursor.getColumnIndex("MyTag")));
                poem.setAddTime(cursor.getString(cursor.getColumnIndex("addTime")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    // 新增联合查询方法
    @SuppressLint("Range")
    public List<Poem> getPoemsByMultipleConditions(String title, String author, String dynasty, String content) {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // 构建动态查询条件
        StringBuilder whereClause = new StringBuilder();
        List<String> whereArgs = new ArrayList<>();

        if (!title.isEmpty()) {
            whereClause.append("Title LIKE ? ");
            whereArgs.add("%" + title + "%");
        }

        if (!author.isEmpty()) {
            if (whereClause.length() > 0) whereClause.append(" AND ");
            whereClause.append("Author LIKE ? ");
            whereArgs.add("%" + author + "%");
        }

        if (!dynasty.isEmpty()) {
            if (whereClause.length() > 0) whereClause.append(" AND ");
            whereClause.append("Dynasty LIKE ? ");
            whereArgs.add("%" + dynasty + "%");
        }

        if (!content.isEmpty()) {
            if (whereClause.length() > 0) whereClause.append(" AND ");
            whereClause.append("Content LIKE ? ");
            whereArgs.add("%" + content + "%");
        }

        // 如果没有选择任何条件，返回空列表
        if (whereClause.length() == 0) {
            return poemList;
        }

        String query = "SELECT * FROM poems WHERE " + whereClause.toString() + " LIMIT 5000";
        Cursor cursor = db.rawQuery(query, whereArgs.toArray(new String[0]));

        // 处理查询结果...
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return poemList;
    }

    //根据标题进行模糊查询
    @SuppressLint("Range")
    public List<Poem> getPoemsByTitle(String title) {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poems WHERE Title LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + title + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    //根据内容进行模糊查询
    @SuppressLint("Range")
    public List<Poem> getPoemsByContent(String content) {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poems WHERE Content LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + content + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    //根据作者进行模糊查询
    @SuppressLint("Range")
    public List<Poem> getPoemsByAuthor(String author) {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poems WHERE Author LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + author + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    //根据作者进行模糊查询
    @SuppressLint("Range")
    public List<Poem> getPoemsByAuthor(String author, int limit) {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poems WHERE Author LIKE ? LIMIT ?";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + author + "%", String.valueOf(limit)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    //根据朝代进行模糊查询
    @SuppressLint("Range")
    public List<Poem> getPoemsByDynasty(String dynasty) {
        List<Poem> poemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poems WHERE Dynasty LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + dynasty + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poem poem = new Poem();
                poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
                poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
                poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
                poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
                poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
                poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
                poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
                poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
                poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
                poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
                poemList.add(poem);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poemList;
    }

    // 根据ID获取诗歌
    public Poem getPoemById(int poemId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Poem poem = null;

        // 查询条件：Id = poemId
        Cursor cursor = db.query(
                "poems",                     // 表名
                null,                        // 返回所有列
                "Id = ?",                    // WHERE条件
                new String[]{String.valueOf(poemId)}, // WHERE参数
                null, null, null             // GROUP BY, HAVING, ORDER BY
        );

        if (cursor != null && cursor.moveToFirst()) {
            poem = new Poem();
            // 从Cursor中提取数据并设置到Poem对象
            poem.setId(cursor.getInt(cursor.getColumnIndexOrThrow("Id")));
            poem.setRealId(cursor.getInt(cursor.getColumnIndexOrThrow("RealId")));
            poem.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("Title")));
            poem.setDynasty(cursor.getString(cursor.getColumnIndexOrThrow("Dynasty")));
            poem.setAuthor(cursor.getString(cursor.getColumnIndexOrThrow("Author")));
            poem.setAuthorId(cursor.getInt(cursor.getColumnIndexOrThrow("AuthorId")));
            poem.setKind(cursor.getString(cursor.getColumnIndexOrThrow("Kind")));
            poem.setContent(cursor.getString(cursor.getColumnIndexOrThrow("Content")));
            poem.setTranslation(cursor.getString(cursor.getColumnIndexOrThrow("Translation")));
            poem.setComment(cursor.getString(cursor.getColumnIndexOrThrow("Comment")));
            poem.setIntro(cursor.getString(cursor.getColumnIndexOrThrow("Intro")));
            poem.setAnnotation(cursor.getString(cursor.getColumnIndexOrThrow("Annotation")));
            poem.setPostsCount(cursor.getInt(cursor.getColumnIndexOrThrow("PostsCount")));
        }

        // 关闭Cursor和数据库连接
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return poem; // 如果未找到返回null
    }

    //更新数据
    public int updatePoem(Poem poem) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("RealId", poem.getRealId());
        values.put("Title", poem.getTitle());
        values.put("Dynasty", poem.getDynasty());
        values.put("Author", poem.getAuthor());
        values.put("AuthorId", poem.getAuthorId());
        values.put("Kind", poem.getKind());
        values.put("Content", poem.getContent());
        values.put("Translation", poem.getTranslation());
        values.put("Comment", poem.getComment());
        values.put("Intro", poem.getIntro());
        values.put("Annotation", poem.getAnnotation());
        values.put("PostsCount", poem.getPostsCount());

        // 更新条件为 Id
        int cnt = db.update("poems", values, "Id = ?", new String[]{String.valueOf(poem.getId())});

        db.close(); // 关闭数据库连接
        return cnt;
    }

    public void updateMyPoem(MyPoem poem) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("Title", poem.getTitle());
        values.put("Dynasty", poem.getDynasty());
        values.put("Author", poem.getAuthor());
        values.put("AuthorId", poem.getAuthorId());
        values.put("Kind", poem.getKind());
        values.put("Content", poem.getContent());
        values.put("Translation", poem.getTranslation());
        values.put("Comment", poem.getComment());
        values.put("Intro", poem.getIntro());
        values.put("Annotation", poem.getAnnotation());
        values.put("PostsCount", poem.getPostsCount());
        values.put("Sentence", poem.getSentence());
        values.put("MyTag", poem.getMyTag());

        // 更新条件为 Id
        db.update("mypoems", values, "Id = ?", new String[]{String.valueOf(poem.getId())});

        db.close(); // 关闭数据库连接
    }

    //删除数据
    public int deletePoem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.delete("poem_categories", "poem_id = ?", new String[]{String.valueOf(id)});
        db.delete("mypoems", "Id = ?", new String[]{String.valueOf(id)});
        // 删除条件为 Id
        int cnt = db.delete("poems", "Id = ?", new String[]{String.valueOf(id)});


        db.close(); // 关闭数据库连接
        return cnt;
    }

    public void deleteMyPoem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 删除条件为 Id
        db.delete("mypoems", "Id = ?", new String[]{String.valueOf(id)});

        db.close(); // 关闭数据库连接
    }

    //批量插入数据
    public void insertPoems(List<Poem> poems) {
        insertPoems(poems, null);
    }
    
    //批量插入数据（带进度回调）
    public void insertPoems(List<Poem> poems, ImportProgressCallback callback) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction(); // 开始事务
        try {
            int totalCount = poems.size();
            if (callback != null) {
                callback.onProgressUpdate(0, totalCount, "开始插入诗词数据");
            }
            
            for (int i = 0; i < poems.size(); i++) {
                insertPoem(poems.get(i), db); // 传递数据库实例
                
                // 每100条更新一次进度
                if (callback != null && (i + 1) % 100 == 0) {
                    callback.onProgressUpdate(i + 1, totalCount, "插入诗词数据中");
                }
            }
            
            db.setTransactionSuccessful(); // 设置事务成功
            
            if (callback != null) {
                callback.onProgressUpdate(totalCount, totalCount, "诗词数据插入完成");
                callback.onComplete(true, totalCount);
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (callback != null) {
                callback.onError("插入诗词数据失败: " + e.getMessage());
            }
        } finally {
            db.endTransaction(); // 结束事务
            db.close(); // 关闭数据库连接
        }
    }

    //清除poem的数据
    public void clearPoems() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM poems"); // 删除表中所有数据
        db.close(); // 关闭数据库连接
    }

    //清除MyPoems的数据
    public void clearMyPoems() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM mypoems"); // 删除表中所有数据
        db.close(); // 关闭数据库连接
    }

    //诗词总数842934
    @SuppressLint("Range")
    public Poem getRandomPoem() {
        SQLiteDatabase db = this.getReadableDatabase();
        Poem randomPoem = null;

        String query = "SELECT *" +
                "FROM poems " +
                "WHERE ROWID >= (ABS(RANDOM()) % (SELECT MAX(ROWID) FROM poems)) + 1 " +
                "ORDER BY ROWID LIMIT 1";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            randomPoem = new Poem();
            randomPoem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
            randomPoem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
            randomPoem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
            randomPoem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
            randomPoem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
            randomPoem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
            randomPoem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
            randomPoem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
            randomPoem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
            randomPoem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
            randomPoem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
            randomPoem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
            randomPoem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
        }

        if (cursor != null) {
            cursor.close(); // 关闭游标
        }

        db.close(); // 关闭数据库连接
        return randomPoem; // 返回随机诗词
    }

    //Poet表相关操作

    //查询所有数据
    @SuppressLint("Range")
    public List<Poet> getAllPoets() {
        List<Poet> poetList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poets LIMIT 5000";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poet poet = new Poet();
                poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
                poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poet.setBirthYear(cursor.getString(cursor.getColumnIndex("BirthYear")));
                poet.setDeathYear(cursor.getString(cursor.getColumnIndex("DeathYear")));
                poet.setDesc(cursor.getString(cursor.getColumnIndex("Description")));

                poetList.add(poet);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poetList;
    }

    @SuppressLint("Range")
    public List<Poet> getPoetsByMultipleConditions(String name, String dynasty, String desc) {
        List<Poet> poetList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // 构建动态查询条件
        StringBuilder whereClause = new StringBuilder();
        List<String> whereArgs = new ArrayList<>();

        if (!name.isEmpty()) {
            whereClause.append("Name LIKE ? ");
            whereArgs.add("%" + name + "%");
        }

        if (!dynasty.isEmpty()) {
            if (whereClause.length() > 0) whereClause.append(" AND ");
            whereClause.append("Dynasty LIKE ? ");
            whereArgs.add("%" + dynasty + "%");
        }

        if (!desc.isEmpty()) {
            if (whereClause.length() > 0) whereClause.append(" AND ");
            whereClause.append("Description LIKE ? ");
            whereArgs.add("%" + desc + "%");
        }

        // 如果没有选择任何条件，返回空列表
        if (whereClause.length() == 0) {
            return poetList;
        }

        String testQuery = "SELECT * FROM poets LIMIT 1";
        Cursor testCursor = db.rawQuery(testQuery, null);
        if (testCursor != null && testCursor.moveToFirst()) {
            String[] columnNames = testCursor.getColumnNames();
            Log.d("DatabaseTest", "表结构 - 列名列表:");
            for (String columnName : columnNames) {
                Log.d("DatabaseTest", "列: " + columnName);
            }
            testCursor.close();
        }

        String query = "SELECT * FROM poets WHERE " + whereClause.toString() + " LIMIT 500";
        Cursor cursor = db.rawQuery(query, whereArgs.toArray(new String[0]));

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poet poet = new Poet();
                poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
                poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poet.setBirthYear(cursor.getString(cursor.getColumnIndex("BirthYear")));
                poet.setDeathYear(cursor.getString(cursor.getColumnIndex("DeathYear")));
                poet.setDesc(cursor.getString(cursor.getColumnIndex("Description")));
                poetList.add(poet);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return poetList;
    }

    //根据姓名查询诗（词）作者数据
    @SuppressLint("Range")
    public List<Poet> getPoetsByName(String name) {
        List<Poet> poetList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poets WHERE Name LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + name + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poet poet = new Poet();
                poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
                poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poet.setBirthYear(cursor.getString(cursor.getColumnIndex("BirthYear")));
                poet.setDeathYear(cursor.getString(cursor.getColumnIndex("DeathYear")));
                poet.setDesc(cursor.getString(cursor.getColumnIndex("Description")));

                poetList.add(poet);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poetList;
    }

    //根据朝代查询诗（词）作者数据
    @SuppressLint("Range")
    public List<Poet> getPoetsByDynasty(String dynasty) {
        List<Poet> poetList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poets WHERE Dynasty LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + dynasty + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poet poet = new Poet();
                poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
                poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poet.setBirthYear(cursor.getString(cursor.getColumnIndex("BirthYear")));
                poet.setDeathYear(cursor.getString(cursor.getColumnIndex("DeathYear")));
                poet.setDesc(cursor.getString(cursor.getColumnIndex("Description")));

                poetList.add(poet);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poetList;
    }

    //根据描述查询诗（词）作者数据
    @SuppressLint("Range")
    public List<Poet> getPoetsByDesc(String description) {
        List<Poet> poetList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // 使用 rawQuery 执行查询
        String query = "SELECT * FROM poets WHERE Description LIKE ? LIMIT 5000";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + description + "%"});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Poet poet = new Poet();
                poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
                poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
                poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
                poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
                poet.setBirthYear(cursor.getString(cursor.getColumnIndex("BirthYear")));
                poet.setDeathYear(cursor.getString(cursor.getColumnIndex("DeathYear")));
                poet.setDesc(cursor.getString(cursor.getColumnIndex("Description")));

                poetList.add(poet);
            } while (cursor.moveToNext());
            cursor.close(); // 关闭游标
        }
        db.close(); // 关闭数据库连接
        return poetList;
    }

    //插入poet数据
    public void insertPoet(Poet poet) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("RealId", poet.getRealId());
        values.put("Name", poet.getName());
        values.put("Dynasty", poet.getDynasty());
        values.put("BirthYear", poet.getBirthYear());
        values.put("DeathYear", poet.getDeathYear());
        values.put("Description", poet.getDesc());

        db.insert("poets", null, values);
        db.close(); // 关闭数据库连接
    }

    //插入poet数据
    public void insertPoet(Poet poet, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("RealId", poet.getRealId());
        values.put("Name", poet.getName());
        values.put("Dynasty", poet.getDynasty());
        values.put("BirthYear", poet.getBirthYear());
        values.put("DeathYear", poet.getDeathYear());
        values.put("Description", poet.getDesc());

        db.insert("poets", null, values);
    }

    //批量插入poet数据
    public void insertPoets(List<Poet> poets) {
        insertPoets(poets, null);
    }
    
    //批量插入poet数据（带进度回调）
    public void insertPoets(List<Poet> poets, ImportProgressCallback callback) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction(); // 开始事务
        try {
            int totalCount = poets.size();
            if (callback != null) {
                callback.onProgressUpdate(0, totalCount, "开始插入诗家数据");
            }
            
            for (int i = 0; i < poets.size(); i++) {
                insertPoet(poets.get(i), db); // 传递数据库实例
                
                // 每50条更新一次进度
                if (callback != null && (i + 1) % 50 == 0) {
                    callback.onProgressUpdate(i + 1, totalCount, "插入诗家数据中");
                }
            }
            
            db.setTransactionSuccessful(); // 设置事务成功
            
            if (callback != null) {
                callback.onProgressUpdate(totalCount, totalCount, "诗家数据插入完成");
                callback.onComplete(true, totalCount);
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (callback != null) {
                callback.onError("插入诗家数据失败: " + e.getMessage());
            }
        } finally {
            db.endTransaction(); // 结束事务
            db.close(); // 关闭数据库连接
        }
    }

    //更新数据
    public void updatePoet(Poet poet) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("Id", poet.getId());
        values.put("RealId", poet.getRealId());
        values.put("Name", poet.getName());
        values.put("Dynasty", poet.getDynasty());
        values.put("BirthYear", poet.getBirthYear());
        values.put("DeathYear", poet.getDeathYear());
        values.put("Description", poet.getDesc());

        // 更新条件为 Id
        db.update("poets", values, "Id = ?", new String[]{String.valueOf(poet.getId())});

        db.close(); // 关闭数据库连接
    }

    //删除poet数据
    public void deletePoet(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 删除条件为 Id
        db.delete("poets", "Id = ?", new String[]{String.valueOf(id)});

        db.close(); // 关闭数据库连接
    }

    //清除poets表的数据
    public void clearPoets() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM poets"); // 删除表中所有数据
        db.close(); // 关闭数据库连接
    }

    //分类表
    public void addCategory(String name) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put("name", name);
//        db.insert("categories", null, values);
//        db.close();
        addCategory(name, 0);
    }
    public void addCategory(String name, int parentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();

            // 插入分类表
            ContentValues categoryValues = new ContentValues();
            categoryValues.put("name", name);
            categoryValues.put("parentId", parentId);
            long newId = db.insert("categories", null, categoryValues);

            // 插入闭包表（包含自身和父节点的所有路径）
            ContentValues closureValues = new ContentValues();
            // 1. 插入自身关系（depth=0）
            closureValues.put("ancestor_id", newId);
            closureValues.put("descendant_id", newId);
            closureValues.put("depth", 0);
            db.insert("category_closure", null, closureValues);

            // 2. 插入父节点路径（如果存在父节点）
            if (parentId != 0) {
                Cursor cursor = db.rawQuery(
                        "SELECT ancestor_id, depth FROM category_closure WHERE descendant_id = ?",
                        new String[]{String.valueOf(parentId)}
                );

                while (cursor.moveToNext()) {
                    int ancestor = cursor.getInt(0);
                    int depth = cursor.getInt(1);

                    closureValues.clear();
                    closureValues.put("ancestor_id", ancestor);
                    closureValues.put("descendant_id", newId);
                    closureValues.put("depth", depth + 1);
                    db.insert("category_closure", null, closureValues);
                }
                cursor.close();
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    @SuppressLint("Range")
    public List<Category> getAllCategories() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM categories";
        Cursor cursor = db.rawQuery(query, null);
        List<Category> categories = new ArrayList<>();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Category category = new Category();
                category.setId(cursor.getInt(cursor.getColumnIndex("id")));
                category.setName(cursor.getString(cursor.getColumnIndex("name")));
                category.setParentId(cursor.getInt(cursor.getColumnIndex("parentId"))); // 新增
                categories.add(category);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return categories;
    }

    public void updateCategory(int id, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", newName);
        db.update("categories", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void updateCategoryParent(int categoryId, int newParentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();

            // ================== 1. 删除旧闭包关系 ==================
            // 删除所有需要更新的路径（保留自身关系）
            db.execSQL(
                    "DELETE FROM category_closure " +
                            "WHERE descendant_id IN (" +
                            "  SELECT descendant_id FROM category_closure WHERE ancestor_id = ?" +
                            ") AND ancestor_id IN (" +
                            "  SELECT ancestor_id FROM category_closure " +
                            "  WHERE descendant_id = ? AND ancestor_id != ?" +
                            ")",
                    new String[]{String.valueOf(categoryId), String.valueOf(categoryId), String.valueOf(categoryId)}
            );

            // ================== 2. 插入新闭包关系 ==================
            if (newParentId != 0) {
                // 获取新父节点的所有祖先路径
                Cursor parentAncestors = db.rawQuery(
                        "SELECT ancestor_id, depth FROM category_closure " +
                                "WHERE descendant_id = ?",
                        new String[]{String.valueOf(newParentId)}
                );

                // 获取当前节点的所有后代节点
                Cursor descendants = db.rawQuery(
                        "SELECT descendant_id FROM category_closure " +
                                "WHERE ancestor_id = ?",
                        new String[]{String.valueOf(categoryId)}
                );

                // 构建新关系
                List<ContentValues> newRelations = new ArrayList<>();
                while (parentAncestors.moveToNext()) {
                    int parentAncestorId = parentAncestors.getInt(0);
                    int parentDepth = parentAncestors.getInt(1);

                    descendants.moveToPosition(-1); // 重置游标
                    while (descendants.moveToNext()) {
                        int descendantId = descendants.getInt(0);

                        ContentValues cv = new ContentValues();
                        cv.put("ancestor_id", parentAncestorId);
                        cv.put("descendant_id", descendantId);
                        cv.put("depth", parentDepth + 1 + getDepth(categoryId, descendantId)); // 计算新深度
                        newRelations.add(cv);
                    }
                }

                // 批量插入新关系
                for (ContentValues cv : newRelations) {
                    db.insert("category_closure", null, cv);
                }

                parentAncestors.close();
                descendants.close();
            }

            // ================== 3. 更新分类表 parentId ==================
            ContentValues values = new ContentValues();
            values.put("parentId", newParentId);
            db.update("categories", values, "id = ?", new String[]{String.valueOf(categoryId)});

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // 辅助方法：计算当前节点到后代节点的深度
    private int getDepth(int ancestorId, int descendantId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT depth FROM category_closure " +
                        "WHERE ancestor_id = ? AND descendant_id = ?",
                new String[]{String.valueOf(ancestorId), String.valueOf(descendantId)}
        );
        int depth = 0;
        if (cursor.moveToFirst()) {
            depth = cursor.getInt(0);
        }
        cursor.close();
        return depth;
    }

    //闭包表初始化
    public void rebuildClosureTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();

            // 清空闭包表
            db.execSQL("DELETE FROM category_closure");

            // 获取所有分类
            Cursor categories = db.rawQuery("SELECT id, parentId FROM categories", null);

            // 递归插入闭包关系
            while (categories.moveToNext()) {
                int categoryId = categories.getInt(0);
                int parentId = categories.getInt(1);

                // 插入自身关系
                ContentValues self = new ContentValues();
                self.put("ancestor_id", categoryId);
                self.put("descendant_id", categoryId);
                self.put("depth", 0);
                db.insert("category_closure", null, self);

                // 插入父路径
                if (parentId != 0) {
                    // 获取父节点的所有祖先
                    Cursor parentAncestors = db.rawQuery(
                            "SELECT ancestor_id, depth FROM category_closure WHERE descendant_id = ?",
                            new String[]{String.valueOf(parentId)}
                    );

                    while (parentAncestors.moveToNext()) {
                        int ancestor = parentAncestors.getInt(0);
                        int depth = parentAncestors.getInt(1);

                        ContentValues cv = new ContentValues();
                        cv.put("ancestor_id", ancestor);
                        cv.put("descendant_id", categoryId);
                        cv.put("depth", depth + 1);
                        db.insert("category_closure", null, cv);
                    }
                    parentAncestors.close();
                }
            }
            categories.close();
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    //查询层级树
    public List<Category> getCategoryTree() {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Category> allCategories = new ArrayList<>();

        // 读取所有分类基础信息
        Cursor cursor = db.rawQuery(
                "SELECT id, name, parentId FROM categories",
                null
        );
        while (cursor.moveToNext()) {
            Category category = new Category();
            category.setId(cursor.getInt(0));
            category.setName(cursor.getString(1));
            category.setParentId(cursor.getInt(2));
            allCategories.add(category);
        }
        cursor.close();

        // 构建树形结构
        Map<Integer, Category> categoryMap = new HashMap<>();
        List<Category> roots = new ArrayList<>();

        // 创建映射
        for (Category category : allCategories) {
            categoryMap.put(category.getId(), category);
        }

        // 构建父子关系
        for (Category category : allCategories) {
            int parentId = category.getParentId();
            if (parentId == 0) {
                roots.add(category);
            } else {
                Category parent = categoryMap.get(parentId);
                if (parent != null) {
                    parent.addChild(category);
                }
            }
        }

        return roots;
    }

    //获取某个分类的所有后代分类的ID（包括子分类、孙分类等所有层级）
    public List<Integer> getDescendantIds(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Integer> ids = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT descendant_id FROM category_closure " +
                        "WHERE ancestor_id = ? AND depth > 0", // 排除自身
                new String[]{String.valueOf(categoryId)}
        );

        while (cursor.moveToNext()) {
            ids.add(cursor.getInt(0));
        }
        cursor.close();
        return ids;
    }

    // 删除某个分类下的所有关联（例如删除分类时使用）
    public void deleteAllCategoriesByCategoryId(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("poem_categories",
                "category_id = ?",
                new String[]{String.valueOf(categoryId)});
        db.close();
    }

    // 删除分类（需要先删除关联关系）
//    public void deleteCategory(int categoryId) {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        // TODO: 2025/3/20 调用deleteAllCategoriesByCategoryId会崩溃，暂时这么写
//        // 先删除关联
//        db.delete("poem_categories",
//                "category_id = ?",
//                new String[]{String.valueOf(categoryId)});
//
//        // 再删除分类
//        db.delete("categories", "id = ?", new String[]{String.valueOf(categoryId)});
//        db.close();
//    }
    public void deleteCategory(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();

            // 1. 删除所有关联的诗词分类
            db.delete("poem_categories",
                    "category_id = ?",
                    new String[]{String.valueOf(categoryId)});

            // 2. 获取所有后代节点ID（通过闭包表）
            List<Integer> descendantIds = new ArrayList<>();
            Cursor cursor = db.rawQuery(
                    "SELECT descendant_id FROM category_closure WHERE ancestor_id = ?",
                    new String[]{String.valueOf(categoryId)}
            );
            while (cursor.moveToNext()) {
                descendantIds.add(cursor.getInt(0));
            }
            cursor.close();

            // 转换 Integer 到 String
            List<String> descendantIdStrs = new ArrayList<>();
            for (Integer id : descendantIds) {
                descendantIdStrs.add(String.valueOf(id));
            }

            // 3. 删除分类表记录（修复类型问题）
            db.delete("categories",
                    "id IN (" + makePlaceholders(descendantIds.size()) + ")",
                    descendantIdStrs.toArray(new String[0]));

            // 4. 删除闭包表相关记录
            db.delete("category_closure",
                    "ancestor_id = ? OR descendant_id = ?",
                    new String[]{String.valueOf(categoryId), String.valueOf(categoryId)});

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // 辅助方法：生成SQL占位符
    private String makePlaceholders(int len) {
        StringBuilder sb = new StringBuilder(len * 2 - 1);
        for (int i = 0; i < len; i++) {
            if (i > 0) sb.append(",");
            sb.append("?");
        }
        return sb.toString();
    }

    //诗词-分类表
    public void addPoemCategory(int poemId, int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("poem_id", poemId);
        values.put("category_id", categoryId);
        db.insert("poem_categories", null, values);
        db.close();
    }

    // 删除指定诗词和分类的关联
    public void deletePoemCategory(int poemId, int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("poem_categories",
                "poem_id = ? AND category_id = ?",
                new String[]{String.valueOf(poemId), String.valueOf(categoryId)});
        db.close();
    }

    // 获取某首诗词的所有分类
    @SuppressLint("Range")
    public List<Category> getCategoriesByPoemId(int poemId) {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT categories.* FROM categories " +
                "INNER JOIN poem_categories ON categories.id = poem_categories.category_id " +
                "WHERE poem_categories.poem_id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(poemId)});

        if (cursor.moveToFirst()) {
            do {
                Category category = new Category();
                category.setId(cursor.getInt(cursor.getColumnIndex("id")));
                category.setName(cursor.getString(cursor.getColumnIndex("name")));
                categories.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return categories;
    }

    // 获取某首诗词的所有分类ID
    public List<Integer> getCategoriesIdByPoemId(long poemId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Integer> categoryIds = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT category_id FROM poem_categories WHERE poem_id = ?",
                new String[]{String.valueOf(poemId)}
        );
        while (cursor.moveToNext()) {
            categoryIds.add(cursor.getInt(0));
        }
        cursor.close();
        return categoryIds;
    }

    // 获取某个分类下的所有诗词ID
//    @SuppressLint("Range")
//    public List<Integer> getPoemIdsByCategoryId(int categoryId) {
//        List<Integer> poemIds = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        Cursor cursor = db.query("poem_categories",
//                new String[]{"poem_id"},
//                "category_id = ?",
//                new String[]{String.valueOf(categoryId)},
//                null, null, null);
//
//        if (cursor.moveToFirst()) {
//            do {
//                poemIds.add(cursor.getInt(cursor.getColumnIndex("poem_id")));
//            } while (cursor.moveToNext());
//        }
//        cursor.close();
//        db.close();
//        return poemIds;
//    }

    //获取某个分类下的所有诗词ID
    public List<Integer> getPoemIdsByCategoryId(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Integer> poemIds = new ArrayList<>();

        // 通过闭包表获取所有后代ID
        String descendantQuery =
                "SELECT descendant_id FROM category_closure " +
                        "WHERE ancestor_id = ? AND depth >= 0"; // 包含自身

        Cursor descendantCursor = db.rawQuery(descendantQuery, new String[]{String.valueOf(categoryId)});
        List<String> descendantIds = new ArrayList<>();
        while (descendantCursor.moveToNext()) {
            descendantIds.add(String.valueOf(descendantCursor.getInt(0)));
        }
        descendantCursor.close();

        if (!descendantIds.isEmpty()) {
            String placeholders = makePlaceholders(descendantIds.size());
            String poemQuery =
                    "SELECT DISTINCT poem_id FROM poem_categories " +
                            "WHERE category_id IN (" + placeholders + ")";

            Cursor poemCursor = db.rawQuery(poemQuery, descendantIds.toArray(new String[0]));
            while (poemCursor.moveToNext()) {
                poemIds.add(poemCursor.getInt(0));
            }
            poemCursor.close();
        }

        db.close();
        return poemIds;
    }

    // 根据分类ID获取诗词列表
    @SuppressLint("Range")
    public List<Poem> getPoemsByCategoryId(long categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Poem> poems = new ArrayList<>();

        String query = "SELECT p.* FROM poems p " +
                "INNER JOIN poem_categories pc ON p.id = pc.poem_id " +
                "WHERE pc.category_id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId)});
        while (cursor.moveToNext()) {
            Poem poem = new Poem();
            poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
            poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
            poem.setTitle(cursor.getString(cursor.getColumnIndex("Title")));
            poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
            poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
            poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
            poem.setKind(cursor.getString(cursor.getColumnIndex("Kind")));
            poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
            poem.setTranslation(cursor.getString(cursor.getColumnIndex("Translation")));
            poem.setComment(cursor.getString(cursor.getColumnIndex("Comment")));
            poem.setIntro(cursor.getString(cursor.getColumnIndex("Intro")));
            poem.setAnnotation(cursor.getString(cursor.getColumnIndex("Annotation")));
            poem.setPostsCount(cursor.getInt(cursor.getColumnIndex("PostsCount")));
            poems.add(poem);
        }
        cursor.close();
        return poems;
    }

    // 更新某首诗词的分类（覆盖旧分类）
    public void updatePoemCategories(int poemId, List<Integer> newCategoryIds) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();

            // 删除旧关联
            db.delete("poem_categories",
                    "poem_id = ?",
                    new String[]{String.valueOf(poemId)});

            // 添加新关联
            for (int categoryId : newCategoryIds) {
                ContentValues values = new ContentValues();
                values.put("poem_id", poemId);
                values.put("category_id", categoryId);
                db.insert("poem_categories", null, values);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    /**
     * 根据ID获取诗人信息
     */
    @SuppressLint("Range")
    public Poet getPoetById(int poetId) {
        SQLiteDatabase db = getReadableDatabase();
        Poet poet = null;

        // 使用更高效的查询方式
        Cursor cursor = db.rawQuery(
                "SELECT Id, Name, Dynasty FROM poets WHERE Id = ? LIMIT 1",
                new String[]{String.valueOf(poetId)});

        if (cursor.moveToFirst()) {
            poet = new Poet();
            poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
            poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
            poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
            poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
        }
        cursor.close();
        return poet;
    }

    /**
     * 根据随机获取 1 首诗的部分数据
     */
    @SuppressLint("Range")
    public Poem getRandomPoemQuiz() {
        SQLiteDatabase db = getReadableDatabase();
        Poem poem = null;

        String query = "SELECT Id, RealId, Content, AuthorId, Author, Dynasty " +
                "FROM poems " +
                "WHERE ROWID >= (ABS(RANDOM()) % (SELECT MAX(ROWID) FROM poems)) + 1 " +
                "ORDER BY ROWID LIMIT 1";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            poem = new Poem();
            poem.setId(cursor.getInt(cursor.getColumnIndex("Id")));
            poem.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
            poem.setContent(cursor.getString(cursor.getColumnIndex("Content")));
            poem.setAuthorId(cursor.getInt(cursor.getColumnIndex("AuthorId")));
            poem.setAuthor(cursor.getString(cursor.getColumnIndex("Author")));
            poem.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
        }
        cursor.close();
        return poem;
    }

    @SuppressLint("Range")
    public Poet getRandomPoet() {
        SQLiteDatabase db = getReadableDatabase();
        Poet poet = null;

        String query = "SELECT Id, RealId, Name, Dynasty " +
                "FROM poets " +
                "WHERE ROWID >= (ABS(RANDOM()) % (SELECT MAX(ROWID) FROM poets)) + 1 " +
                "ORDER BY ROWID LIMIT 1";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            poet = new Poet();
            poet.setId(cursor.getInt(cursor.getColumnIndex("Id")));
            poet.setRealId(cursor.getInt(cursor.getColumnIndex("RealId")));
            poet.setName(cursor.getString(cursor.getColumnIndex("Name")));
            poet.setDynasty(cursor.getString(cursor.getColumnIndex("Dynasty")));
        }
        cursor.close();
        return poet;
    }
}
