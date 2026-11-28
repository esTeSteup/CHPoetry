package com.xiaoyaozhu.chpoetry.bean;

public class SolarTerm {
    private String name;
    private String date;
    private int imageRes;
    private String description;

    public SolarTerm(String name, String date, int imageRes, String description) {
        this.name = name;
        this.date = date;
        this.imageRes = imageRes;
        this.description = description;
    }

    // Getter方法
    public String getName() { return name; }
    public String getDate() { return date; }
    public int getImageRes() { return imageRes; }
    public String getDescription() { return description; }
}