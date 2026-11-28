package com.xiaoyaozhu.chpoetry.bean;

import java.io.Serializable;

public class PoemCategory implements Serializable {
    private int id;
    private int categoryId;
    private int poemId;

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getPoemId() {
        return poemId;
    }

    public void setPoemId(int poemId) {
        this.poemId = poemId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
