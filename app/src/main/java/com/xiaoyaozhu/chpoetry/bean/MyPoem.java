package com.xiaoyaozhu.chpoetry.bean;
import java.io.Serializable;

public class MyPoem implements Serializable{
    private int id;
    private int realId;
    private String title;//标题
    private String dynasty;//朝代
    private String author;//作者
    private int authorId;
    private String kind;//类别
    private String content;//内容
    private String translation;//翻译
    private String comment;//赏析
    private String intro;//介绍
    private String annotation;//注释
    private int postsCount;
    private String sentence;
    private String myTag;
    private String addTime;

    public MyPoem() {
    }

    public Poem toPoem() {
        Poem poem = new Poem();
        poem.setId(getId());
        poem.setRealId(getRealId());
        poem.setTitle(getTitle());
        poem.setDynasty(getDynasty());
        poem.setAuthor(getAuthor());
        poem.setAuthorId(getAuthorId());
        poem.setKind(getKind());
        poem.setContent(getContent());
        poem.setTranslation(getTranslation());
        poem.setComment(getComment());
        poem.setIntro(getIntro());
        poem.setAnnotation(getAnnotation());
        poem.setPostsCount(getPostsCount());
        return poem;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRealId() {
        return realId;
    }

    public void setRealId(int realId) {
        this.realId = realId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDynasty() {
        return dynasty;
    }

    public void setDynasty(String dynasty) {
        this.dynasty = dynasty;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public String getAnnotation() {
        return annotation;
    }

    public void setAnnotation(String annotation) {
        this.annotation = annotation;
    }

    public int getPostsCount() {
        return postsCount;
    }

    public void setPostsCount(int postsCount) {
        this.postsCount = postsCount;
    }

    public String getSentence() {
        return sentence;
    }

    public void setSentence(String sentence) {
        this.sentence = sentence;
    }

    public String getMyTag() {
        return myTag;
    }

    public void setMyTag(String myTag) {
        this.myTag = myTag;
    }

    public String getAddTime() {
        return addTime;
    }

    public void setAddTime(String addTime) {
        this.addTime = addTime;
    }

    // 将时间戳字符串转为 Long 类型
    public long getAddTimeAsLong() {
        try {
            return Long.parseLong(addTime); // 直接解析为长整型
        } catch (NumberFormatException e) {
            return 0L; // 无效时间戳返回默认值（如 0）
        }
    }

    @Override
    public String toString() {
        return "Poem{" +
                "id= " + id +
                ", title= " + title + '\'' +
                ", dynasty= " + dynasty + '\'' +
                ", author= " + author + '\'' +
                ", authorId= " + authorId +
                ", kind= " + kind + '\'' +
                ", content= " + content + '\'' +
                ", translation= " + translation + '\'' +
                ", comment= " + comment + '\'' +
                ", intro= " + intro + '\'' +
                ", annotation= " + annotation + '\'' +
                ", postsCount=" + postsCount + '\'' +
                ", sentence= " + sentence + '\'' +
                ", myTag= " + myTag + '\'' +
                ",addTime= " + addTime + '\'' +
                '}';
    }

}
