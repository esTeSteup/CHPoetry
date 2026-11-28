package com.xiaoyaozhu.chpoetry.model;

import java.io.Serializable;

/**
 * 保存的文本项目数据模型
 */
public class SavedTextItem implements Serializable {
    private long id;                    // 数据库ID
    private String title;               // 标题
    private String content;             // 文本内容
    private String preview;             // 内容预览
    private long createTime;            // 创建时间戳
    private long updateTime;            // 最后修改时间戳
    private int textColor;              // 文字颜色
    private float textSize;             // 文字大小
    private int fontType;               // 字体类型
    private int orientation;            // 方向 (横/竖)
    private int alignment;              // 对齐方式
    private boolean hasShadow;          // 是否有阴影
    private boolean hasOutline;         // 是否有描边
    private boolean hasGlow;            // 是否有发光
    private boolean hasUnderline;       // 是否有下划线
    private boolean hasStrikeThrough;   // 是否有删除线
    private int backgroundColor;        // 背景颜色
    private String backgroundImageUri;  // 背景图片URI（字符串形式）
    
    // 构造函数
    public SavedTextItem() {
        this.createTime = System.currentTimeMillis();
        this.updateTime = System.currentTimeMillis();
    }
    
    public SavedTextItem(String title, String content) {
        this();
        this.title = title;
        this.content = content;
        this.preview = generatePreview(content);
    }
    
    // 生成预览文本
    private String generatePreview(String content) {
        if (content == null || content.isEmpty()) {
            return "无内容";
        }
        
        // 提取前50个字符作为预览
        String previewText = content.replaceAll("\\s+", " ").trim();
        if (previewText.length() > 50) {
            previewText = previewText.substring(0, 50) + "...";
        }
        return previewText;
    }
    
    // 更新预览
    public void updatePreview() {
        this.preview = generatePreview(this.content);
        this.updateTime = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
        this.preview = generatePreview(content);
        this.updateTime = System.currentTimeMillis();
    }
    
    public String getPreview() {
        return preview;
    }
    
    public void setPreview(String preview) {
        this.preview = preview;
    }
    
    public long getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    
    public long getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
    
    public int getTextColor() {
        return textColor;
    }
    
    public void setTextColor(int textColor) {
        this.textColor = textColor;
    }
    
    public float getTextSize() {
        return textSize;
    }
    
    public void setTextSize(float textSize) {
        this.textSize = textSize;
    }
    
    public int getFontType() {
        return fontType;
    }
    
    public void setFontType(int fontType) {
        this.fontType = fontType;
    }
    
    public int getOrientation() {
        return orientation;
    }
    
    public void setOrientation(int orientation) {
        this.orientation = orientation;
    }
    
    public int getAlignment() {
        return alignment;
    }
    
    public void setAlignment(int alignment) {
        this.alignment = alignment;
    }
    
    public boolean isHasShadow() {
        return hasShadow;
    }
    
    public void setHasShadow(boolean hasShadow) {
        this.hasShadow = hasShadow;
    }
    
    public boolean isHasOutline() {
        return hasOutline;
    }
    
    public void setHasOutline(boolean hasOutline) {
        this.hasOutline = hasOutline;
    }
    
    public boolean isHasGlow() {
        return hasGlow;
    }
    
    public void setHasGlow(boolean hasGlow) {
        this.hasGlow = hasGlow;
    }
    
    public boolean isHasUnderline() {
        return hasUnderline;
    }
    
    public void setHasUnderline(boolean hasUnderline) {
        this.hasUnderline = hasUnderline;
    }
    
    public boolean isHasStrikeThrough() {
        return hasStrikeThrough;
    }
    
    public void setHasStrikeThrough(boolean hasStrikeThrough) {
        this.hasStrikeThrough = hasStrikeThrough;
    }
    
    public int getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
    
    public String getBackgroundImageUri() {
        return backgroundImageUri;
    }
    
    public void setBackgroundImageUri(String backgroundImageUri) {
        this.backgroundImageUri = backgroundImageUri;
    }
    
    @Override
    public String toString() {
        return "SavedTextItem{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", contentLength=" + (content != null ? content.length() : 0) +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}