package com.xiaoyaozhu.chpoetry.ui.poemquiz;

import androidx.lifecycle.ViewModel;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.bean.Poet;

import java.util.ArrayList;
import java.util.List;

public class QuizViewModel extends ViewModel {
    private Poem currentPoem;
    private List<Poet> options = new ArrayList<>();
    private int score = 0;
    private int questionCount = 0;
    private Boolean isCorrect;
    
    // 增强功能相关字段
    private String difficulty = "中等"; // 简单/中等/困难
    private long startTime; // 游戏开始时间
    private long currentTime; // 当前时间
    private long timeLimit = 30000; // 时间限制(毫秒)
    private long totalTimeUsed = 0; // 总用时
    private int correctAnswers = 0; // 正确答案数
    private boolean isTimedOut = false; // 是否超时

    // Getters and Setters
    public Poem getCurrentPoem() {
        return currentPoem;
    }

    public void setCurrentPoem(Poem currentPoem) {
        this.currentPoem = currentPoem;
    }

    public List<Poet> getOptions() {
        return options;
    }

    public void setOptions(List<Poet> options) {
        this.options = options;
    }

    public void setIsCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public void incrementScore() {
        score++;
    }

    public void incrementQuestionCount() {
        questionCount++;
    }
    
    // 增强功能相关方法
    public String getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
        // 根据难度设置时间限制
        setTimeLimitByDifficulty(difficulty);
    }
    
    private void setTimeLimitByDifficulty(String difficulty) {
        switch (difficulty) {
            case "简单":
                timeLimit = 45000; // 45秒
                break;
            case "中等":
                timeLimit = 30000; // 30秒
                break;
            case "困难":
                timeLimit = 15000; // 15秒
                break;
            case "无限制":
                timeLimit = 0; // 无时间限制
                break;
            default:
                timeLimit = 30000;
        }
    }
    
    public long getTimeLimit() {
        return timeLimit;
    }
    
    public void setTimeLimit(long timeLimit) {
        this.timeLimit = timeLimit;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getCurrentTime() {
        return currentTime;
    }
    
    public void setCurrentTime(long currentTime) {
        this.currentTime = currentTime;
    }
    
    public long getTotalTimeUsed() {
        return totalTimeUsed;
    }
    
    public void setTotalTimeUsed(long totalTimeUsed) {
        this.totalTimeUsed = totalTimeUsed;
    }
    
    public void addTimeUsed(long timeUsed) {
        this.totalTimeUsed += timeUsed;
    }
    
    public int getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public void incrementCorrectAnswers() {
        this.correctAnswers++;
    }
    
    public boolean isTimedOut() {
        return isTimedOut;
    }
    
    public void setTimedOut(boolean timedOut) {
        isTimedOut = timedOut;
    }
    
    public double getAccuracy() {
        return questionCount > 0 ? (double) correctAnswers / questionCount : 0;
    }
    
    public long getAverageTimePerQuestion() {
        return questionCount > 0 ? totalTimeUsed / questionCount : 0;
    }
    
    /**
     * 重置游戏状态
     */
    public void resetGame() {
        score = 0;
        questionCount = 0;
        correctAnswers = 0;
        totalTimeUsed = 0;
        isTimedOut = false;
        isCorrect = null;
        startTime = 0;
        currentTime = 0;
    }
}