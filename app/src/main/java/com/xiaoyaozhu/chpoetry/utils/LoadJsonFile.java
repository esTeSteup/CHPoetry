package com.xiaoyaozhu.chpoetry.utils;
import android.content.Context;
import android.util.JsonReader;
import android.util.JsonToken;

import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.bean.Poet;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
public class LoadJsonFile {
    public LoadJsonFile() {}

    public List<Poem> parseWorksJSON(Context context, String fileName) {
        return parseWorksJSON(context, fileName, null);
    }

    public List<Poet> parseAuthorJSON(Context context, String fileName) {
        return parseAuthorJSON(context, fileName, null);
    }

    public List<Poem> parseWorksJSON(Context context, String fileName, ImportProgressCallback callback) {
        List<Poem> poemList = new ArrayList<>();
        try (InputStream is = context.getAssets().open(fileName);
             JsonReader reader = new JsonReader(new InputStreamReader(is))) {
            
            // 先统计总数
            int totalCount = countJsonArrayElements(is, context.getAssets().open(fileName));
            if (callback != null) {
                callback.onProgressUpdate(0, totalCount, "开始解析诗词JSON");
            }
            
            readPoemsArray(reader, poemList, callback, totalCount);
        } catch (IOException e) {
            e.printStackTrace();
            if (callback != null) {
                callback.onError("解析诗词JSON文件失败: " + e.getMessage());
            }
        }
        return poemList;
    }

    public List<Poet> parseAuthorJSON(Context context, String fileName, ImportProgressCallback callback) {
        List<Poet> poetList = new ArrayList<>();
        try (InputStream is = context.getAssets().open(fileName);
             JsonReader reader = new JsonReader(new InputStreamReader(is))) {
            
            // 先统计总数
            int totalCount = countJsonArrayElements(is, context.getAssets().open(fileName));
            if (callback != null) {
                callback.onProgressUpdate(0, totalCount, "开始解析诗家JSON");
            }
            
            readPoetsArray(reader, poetList, callback, totalCount);
        } catch (IOException e) {
            e.printStackTrace();
            if (callback != null) {
                callback.onError("解析诗家JSON文件失败: " + e.getMessage());
            }
        }
        return poetList;
    }

    private void readPoemsArray(JsonReader reader, List<Poem> poemList, ImportProgressCallback callback, int totalCount) throws IOException {
        reader.beginArray();
        int count = 0;
        while (reader.hasNext()) {
            Poem poem = readPoem(reader);
            poemList.add(poem);
            count++;
            
            // 每100条更新一次进度
            if (callback != null && count % 100 == 0) {
                callback.onProgressUpdate(count, totalCount, "解析诗词中");
            }
        }
        reader.endArray();
        
        // 最终进度更新
        if (callback != null) {
            callback.onProgressUpdate(totalCount, totalCount, "诗词解析完成");
        }
    }

    private void readPoetsArray(JsonReader reader, List<Poet> poetList, ImportProgressCallback callback, int totalCount) throws IOException {
        reader.beginArray();
        int count = 0;
        while (reader.hasNext()) {
            Poet poet = readPoet(reader);
            poetList.add(poet);
            count++;
            
            // 每50条更新一次进度
            if (callback != null && count % 50 == 0) {
                callback.onProgressUpdate(count, totalCount, "解析诗家中");
            }
        }
        reader.endArray();
        
        // 最终进度更新
        if (callback != null) {
            callback.onProgressUpdate(totalCount, totalCount, "诗家解析完成");
        }
    }

    private Poem readPoem(JsonReader reader) throws IOException {
        Poem poem = new Poem();
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            switch (name) {
                case "Id":
                    poem.setRealId(reader.nextInt());
                    break;
                case "Title":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setTitle(reader.nextString());
                    } else {
                        reader.skipValue(); // 跳过 null 值
                        poem.setTitle(""); // 设置一个默认值
                    }
                    break;
                case "Dynasty":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setDynasty(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setDynasty("");
                    }
                    break;
                case "Author":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setAuthor(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setAuthor("");
                    }
                    break;
                case "AuthorId":
                    poem.setAuthorId(reader.nextInt());
                    break;
                case "Kind":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setKind(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setKind("");
                    }
                    break;
                case "Content":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setContent(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setContent("");
                    }
                    break;
                case "Translation":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setTranslation(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setTranslation("");
                    }
                    break;
                case "Comment":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setComment(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setComment("");
                    }
                    break;
                case "Intro":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setIntro(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setIntro("");
                    }
                    break;
                case "Annotation":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setAnnotation(reader.nextString());
                    } else {
                        reader.skipValue();
                        poem.setAnnotation("");
                    }
                    break;
                case "PostsCount":
                    if (reader.peek() != JsonToken.NULL) {
                        poem.setPostsCount(reader.nextInt());
                    } else {
                        reader.skipValue();
                        poem.setPostsCount(0);
                    }
                    break;
                default:
                    reader.skipValue();
            }
        }
        reader.endObject();
        return poem;
    }

    private Poet readPoet(JsonReader reader) throws IOException {
        Poet poet = new Poet();
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            switch (name) {
                case "Id":
                    poet.setRealId(reader.nextInt());
                    break;
                case "Name":
                    if (reader.peek() != JsonToken.NULL) {
                        poet.setName(reader.nextString());
                    } else {
                        reader.skipValue(); // 跳过 null 值
                        poet.setName(""); // 设置一个默认值
                    }
                    break;
                case "Dynasty":
                    if (reader.peek() != JsonToken.NULL) {
                        poet.setDynasty(reader.nextString());
                    } else {
                        reader.skipValue();
                        poet.setDynasty("");
                    }
                    break;
                case "Desc":
                    if (reader.peek() != JsonToken.NULL) {
                        poet.setDesc(reader.nextString());
                    } else {
                        reader.skipValue();
                        poet.setDesc("");
                    }
                    break;
                case "BirthYear":
                    if (reader.peek() != JsonToken.NULL) {
                        poet.setBirthYear(reader.nextString());
                    } else {
                        reader.skipValue();
                        poet.setBirthYear("");
                    }
                    break;
                case "DeathYear":
                    if (reader.peek() != JsonToken.NULL) {
                        poet.setDeathYear(reader.nextString());
                    } else {
                        reader.skipValue();
                        poet.setDeathYear("");
                    }
                    break;
                default:
                    reader.skipValue();
            }
        }
        reader.endObject();
        return poet;
    }

    /**
     * 统计JSON数组元素数量
     */
    private int countJsonArrayElements(InputStream is, InputStream is2) throws IOException {
        try (JsonReader reader = new JsonReader(new InputStreamReader(is2))) {
            reader.beginArray();
            int count = 0;
            while (reader.hasNext()) {
                reader.skipValue();
                count++;
            }
            reader.endArray();
            return count;
        }
    }
}