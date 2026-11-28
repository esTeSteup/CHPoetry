package com.xiaoyaozhu.chpoetry.model;

import android.graphics.Bitmap;

/**
 * 自定义花瓣数据模型
 */
public class CustomPetal {
    private String id;          // 花瓣唯一标识
    private String name;        // 花瓣名称
    private long createTime;    // 创建时间戳
    private Bitmap preview;     // 预览图
    private String filePath;    // 文件路径

    public CustomPetal() {
        this.createTime = System.currentTimeMillis();
    }

    public CustomPetal(String id, String name, Bitmap preview, String filePath) {
        this.id = id;
        this.name = name;
        this.preview = preview;
        this.filePath = filePath;
        this.createTime = System.currentTimeMillis();
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public Bitmap getPreview() {
        return preview;
    }

    public void setPreview(Bitmap preview) {
        this.preview = preview;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public String toString() {
        return "CustomPetal{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", createTime=" + createTime +
                ", filePath='" + filePath + '\'' +
                '}';
    }
}