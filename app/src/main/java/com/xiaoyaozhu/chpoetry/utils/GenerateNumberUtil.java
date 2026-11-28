package com.xiaoyaozhu.chpoetry.utils;

import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;

public class GenerateNumberUtil {

    /**
     * 生成新的诗歌ID（100开头）
     */
    public static int generateNewPoemId() {
        int newId = 100_000_000 + (int)(System.currentTimeMillis() % 900_000_000);

        return newId;
    }
}
