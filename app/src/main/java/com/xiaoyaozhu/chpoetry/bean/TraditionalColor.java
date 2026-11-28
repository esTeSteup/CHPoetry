package com.xiaoyaozhu.chpoetry.bean;

public class TraditionalColor {
    private String name;
    private String colorCode;
    private int imageRes;
    private String description;

    public TraditionalColor(String name, String colorCode, int imageRes, String description) {
        this.name = name;
        this.colorCode = colorCode;
        this.imageRes = imageRes;
        this.description = description;
    }

    // Getter方法
    public String getName() { return name; }
    public String getColorCode() { return colorCode; }
    public int getImageRes() { return imageRes; }
    public String getDescription() { return description; }
}
