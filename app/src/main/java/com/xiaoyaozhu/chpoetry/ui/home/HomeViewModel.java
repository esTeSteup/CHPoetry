package com.xiaoyaozhu.chpoetry.ui.home;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.utils.LunarCalender;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.concurrent.Executors;

public class HomeViewModel extends ViewModel {

    private MutableLiveData<String> mSentence;
    private MutableLiveData<String> mDynasty;
    private MutableLiveData<String> mAuthor;
    private MutableLiveData<String> mTitle;
    private LocalDate today;
    private String festival;
    private String lunarCalender;
    private MutableLiveData<String> mDate;
    private MutableLiveData<String> mSeason;
    private MutableLiveData<String> mSolarTerms;
    private MutableLiveData<String> mLunarCalender;
    private MutableLiveData<TextColors> mTextColors = new MutableLiveData<>();
    private MutableLiveData<Boolean> mIsFabVisible = new MutableLiveData<>();

    public HomeViewModel() {
        initPoem();
        initDate();
    }

    public void initPoem() {
        mSentence = new MutableLiveData<>();
        mDynasty = new MutableLiveData<>();
        mAuthor = new MutableLiveData<>();
        mTitle = new MutableLiveData<>();
        mSentence.setValue("为君持酒劝斜阳，且向花间留晚照。（右上角先导入诗词数据吧~）");
        mAuthor.setValue("宋祁 · ");
        mDynasty.setValue("宋 · ");
        mTitle.setValue("《玉楼春·春景》");
    }

    public void initDate() {
        today = LocalDate.now();
        festival = getFestival();
        if( festival.isEmpty() || festival == null){
            festival = "今日无事";
        }
        lunarCalender = getDayLunar();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        mDate = new MutableLiveData<>();
        mSeason = new MutableLiveData<>();
        mSolarTerms = new MutableLiveData<>();
        mLunarCalender = new MutableLiveData<>();
        mDate.setValue(today.format(formatter));
        mSeason.setValue(SeasonJudge(today));
        mSolarTerms.setValue(festival);
        mLunarCalender.setValue(lunarCalender);
        //Log.d("lunar", getDayLunar() + getFestival());
    }

    public LiveData<String> getSentence() {
        return mSentence;
    }

    public LiveData<String> getDynasty() {
        return mDynasty;
    }

    public LiveData<String> getAuthor() {
        return mAuthor;
    }

    public LiveData<String> getTitle() {
        return mTitle;
    }

    public LiveData<String> getDate() {
        return mDate;
    }

    public LiveData<String> getSeason() {
        return mSeason;
    }

    public LiveData<String> getSolarTerms() {
        return mSolarTerms;
    }

    public LiveData<String> getLunarCalender() {
        return mLunarCalender;
    }

    public void updatePoemHome(String newSentence, String newAuthor, String newDynasty, String newTitle) {
        mSentence.setValue(newSentence);
        mAuthor.setValue(newAuthor);
        mDynasty.setValue(newDynasty);
        mTitle.setValue(newTitle);
    }

//    public String SeasonJudge(LocalDate localDate) {
//        int month = localDate.getMonthValue(); // 获取月份
//
//        if (month >= 3 && month <= 5) {
//            return "春";
//        } else if (month >= 6 && month <= 8) {
//            return "夏";
//        } else if (month >= 9 && month <= 11) {
//            return "秋";
//        } else {
//            return "冬";
//        }
//    }
    /**
     * 获取现在农历的日期
     */
    public String getDayLunar() {
        LunarCalender lunarCalender = new LunarCalender();
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DATE);
        String lunarString = lunarCalender.getLunarString(year, month, day);
        return "农历 " + lunarString;
    }

    public String getFestival(){
        LunarCalender lunarCalender = new LunarCalender();
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DATE);
        return lunarCalender.getFestival(year, month, day);
    }
    // 新增颜色数据类
    public static class TextColors {
        public final int poemColor;
        public final int solarColor;

        public TextColors(int poemColor, int solarColor) {
            this.poemColor = poemColor;
            this.solarColor = solarColor;
        }
    }

    public void loadSettings(Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            // 在IO线程执行所有SP读取
            int poemColor = Color.parseColor(SettingsManager.getHomePoemTextColor(context));
            int solarColor = Color.parseColor(SettingsManager.getHomeSolarTextColor(context));
            boolean isFabVisible = SettingsManager.isRefreshButtonVisible(context);

            // 回到主线程更新LiveData
            new Handler(Looper.getMainLooper()).post(() -> {
                mTextColors.setValue(new TextColors(poemColor, solarColor));
                mIsFabVisible.setValue(isFabVisible);
            });
        });
    }

    public LiveData<TextColors> getTextColors() {
        return mTextColors;
    }

    public LiveData<Boolean> getIsFabVisible() {
        return mIsFabVisible;
    }

    public String SeasonJudge(LocalDate localDate) {
        LunarCalender lunarCalender = new LunarCalender();
        // 获取当天的节气（如果有）
        String solarTerm = getSolarTermForDate(lunarCalender, localDate.getYear(),
                localDate.getMonthValue(), localDate.getDayOfMonth());
        // 根据节气判断季节
        if (solarTerm != null && !solarTerm.isEmpty()) {
            return lunarCalender.getSeasonBySolarTerm(solarTerm);
        }
        // 没有节气数据时，使用节气边界修正
        return getSeasonByMonthWithSolarTermCorrection(localDate);
    }

    // 使用你的工具类获取节气
    private String getSolarTermForDate(LunarCalender lunarCalender, int year, int month, int day) {
        // 获取该月的两个节气日期
        int solarTermDays = lunarCalender.getDateOfSolarTerms(year, month);
        int firstTermDay = solarTermDays / 100;    // 第一个节气日期
        int secondTermDay = solarTermDays % 100;   // 第二个节气日期

        // 节气名称数组
        String[] solarTerms = {
                "小寒", "大寒",
                "立春", "雨水",
                "惊蛰", "春分",
                "清明", "谷雨",
                "立夏", "小满",
                "芒种", "夏至",
                "小暑", "大暑",
                "立秋", "处暑",
                "白露", "秋分",
                "寒露", "霜降",
                "立冬", "小雪",
                "大雪", "冬至"
        };

        // 判断当天是哪个节气
        if (day == firstTermDay) {
            // 第一个节气
            return solarTerms[(month - 1) * 2];
        } else if (day == secondTermDay) {
            // 第二个节气
            return solarTerms[(month - 1) * 2 + 1];
        }

        return ""; // 不是节气日
    }

    // 节气边界修正的月份判断
    private String getSeasonByMonthWithSolarTermCorrection(LocalDate date) {
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();

        // 使用精确的节气边界（根据历史节气日期平均值）
        if (month == 2) {
            // 立春通常在2月4日左右
            return (day >= 4) ? "春" : "冬";
        } else if (month == 5) {
            // 立夏通常在5月5-6日左右
            return (day >= 6) ? "夏" : "春";
        } else if (month == 8) {
            // 立秋通常在8月7-8日左右
            return (day >= 8) ? "秋" : "夏";
        } else if (month == 11) {
            // 立冬通常在11月7-8日左右
            return (day >= 8) ? "冬" : "秋";
        }

        // 其他月份不需要特殊处理
        if (month >= 3 && month <= 5) {
            return "春";
        } else if (month >= 6 && month <= 8) {
            return "夏";
        } else if (month >= 9 && month <= 11) {
            return "秋";
        } else {
            return "冬";
        }
    }

}