package com.xiaoyaozhu.chpoetry.model;

import java.io.Serializable;

/**
 * 诗词猜谜游戏记录数据模型
 */
public class QuizRecord implements Serializable {
    private long id;                    // 数据库ID
    private long timestamp;             // 游戏时间戳
    private int score;                  // 得分
    private int totalQuestions;         // 总题数
    private int correctAnswers;         // 正确答案数
    private long totalTimeUsed;         // 总用时(毫秒)
    private String difficulty;          // 难度等级
    private double accuracy;            // 正确率
    private long averageTimePerQuestion; // 平均每题用时
    
    // 构造函数
    public QuizRecord() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public QuizRecord(int score, int totalQuestions, int correctAnswers, 
                     long totalTimeUsed, String difficulty) {
        this();
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.totalTimeUsed = totalTimeUsed;
        this.difficulty = difficulty;
        this.accuracy = totalQuestions > 0 ? (double) correctAnswers / totalQuestions : 0;
        this.averageTimePerQuestion = correctAnswers > 0 ? totalTimeUsed / correctAnswers : 0;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getScore() {
        return score;
    }
    
    public void setScore(int score) {
        this.score = score;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public int getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public long getTotalTimeUsed() {
        return totalTimeUsed;
    }
    
    public void setTotalTimeUsed(long totalTimeUsed) {
        this.totalTimeUsed = totalTimeUsed;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    public double getAccuracy() {
        return accuracy;
    }
    
    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }
    
    public long getAverageTimePerQuestion() {
        return averageTimePerQuestion;
    }
    
    public void setAverageTimePerQuestion(long averageTimePerQuestion) {
        this.averageTimePerQuestion = averageTimePerQuestion;
    }
    
    @Override
    public String toString() {
        return "QuizRecord{" +
                "id=" + id +
                ", timestamp=" + timestamp +
                ", score=" + score +
                ", totalQuestions=" + totalQuestions +
                ", correctAnswers=" + correctAnswers +
                ", totalTimeUsed=" + totalTimeUsed +
                ", difficulty='" + difficulty + '\'' +
                ", accuracy=" + accuracy +
                ", averageTimePerQuestion=" + averageTimePerQuestion +
                '}';
    }
}