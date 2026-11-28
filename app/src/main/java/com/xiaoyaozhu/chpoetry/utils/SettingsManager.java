package com.xiaoyaozhu.chpoetry.utils;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import com.xiaoyaozhu.chpoetry.MainActivity;

public class SettingsManager {
    private static final String PREFS_NAME = "app_settings";

    // 刷新按钮可见性
    public static void setRefreshButtonVisible(Context context, boolean visible) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_SHOW_REFRESH_FAB, visible);
        editor.apply();
    }

    public static Boolean isRefreshButtonVisible(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.IS_SHOW_REFRESH_FAB, true);
    }

    public static void setAddToCategoryButtonVisible(Context context, boolean visible) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_SHOW_ADD_TO_CATEGORY, visible);
        editor.apply();
    }

    public static Boolean isAddToCategoryButtonVisible(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.IS_SHOW_ADD_TO_CATEGORY, true);
    }

    public static void setAddToFavoriteButtonVisible(Context context, boolean visible) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_SHOW_ADD_TO_FAVORITE, visible);
        editor.apply();
        if (context instanceof MainActivity) {
            ((MainActivity) context).onSettingsChanged();
        }
    }

    public static Boolean isAddToFavoriteButtonVisible(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.IS_SHOW_ADD_TO_FAVORITE, true);
    }

    public static void setReadButtonVisible(Context context, boolean visible) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_SHOW_READ_FAB, visible);
        editor.apply();
    }

    public static Boolean isReadButtonVisible(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.IS_SHOW_READ_FAB, false);
    }

    public static void setReciteButtonVisible(Context context, boolean visible) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_SHOW_RECITE_FAB, visible);
        editor.apply();
    }

    public static Boolean isReciteButtonVisible(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.IS_SHOW_RECITE_FAB, true);
    }

    public static void setShareCardButtonVisible(Context context, boolean visible) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_SHOW_SHARE_FAB, visible);
        editor.apply();
    }

    public static Boolean isShareCardButtonVisible(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.IS_SHOW_SHARE_FAB, true);
    }

    // 动画设置相关方法
    public static void setPoemSwitchAnimationEnabled(Context context, boolean enabled) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.ENABLE_POEM_SWITCH_ANIMATION, enabled);
        editor.apply();
    }
    
    public static boolean isPoemSwitchAnimationEnabled(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.ENABLE_POEM_SWITCH_ANIMATION, true);
    }
    
    public static void setLeafClickAnimationEnabled(Context context, boolean enabled) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.ENABLE_LEAF_CLICK_ANIMATION, enabled);
        editor.apply();
    }
    
    public static boolean isLeafClickAnimationEnabled(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.ENABLE_LEAF_CLICK_ANIMATION, false);
    }
    
    public static void setPoemSwitchAnimationStyle(Context context, String style) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.POEM_SWITCH_ANIMATION_STYLE, style);
        editor.apply();
    }
    
    public static String getPoemSwitchAnimationStyle(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getString(Constants.POEM_SWITCH_ANIMATION_STYLE, "fade");
    }
    
    public static void setPoemSwitchDuration(Context context, int duration) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt(Constants.POEM_SWITCH_DURATION, duration);
        editor.apply();
    }
    
    public static int getPoemSwitchDuration(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getInt(Constants.POEM_SWITCH_DURATION, 500);
    }
    
    // TTS设置相关方法
    public static void setTTSEngine(Context context, String engineName) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.TTS_ENGINE, engineName);
        editor.apply();
    }
    
    public static String getTTSEngine(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getString(Constants.TTS_ENGINE, "");
    }
    
    public static void setTTSSpeechRate(Context context, float rate) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putFloat(Constants.TTS_SPEECH_RATE, rate);
        editor.apply();
    }
    
    public static float getTTSSpeechRate(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getFloat(Constants.TTS_SPEECH_RATE, 0.8f);
    }
    
    public static void setTTSPitch(Context context, float pitch) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putFloat(Constants.TTS_PITCH, pitch);
        editor.apply();
    }
    
    public static float getTTSPitch(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getFloat(Constants.TTS_PITCH, 1.0f);
    }
    
    public static void setTTSVoiceType(Context context, int voiceType) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt(Constants.TTS_VOICE_TYPE, voiceType);
        editor.apply();
    }
    
    public static int getTTSVoiceType(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getInt(Constants.TTS_VOICE_TYPE, 0);
    }

    public static void setNavHeaderTitle(Context context, String title) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.NAV_HEADER_TITLE, title);
        editor.apply();
    }

    public static String getNavHeaderTitle(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.NAV_HEADER_TITLE, Constants.DEFAULT_NAV_HEADER_TITLE);
    }

    public static void setNavHeaderSubtitle(Context context, String subtitle) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.NAV_HEADER_SUBTITLE, subtitle);
        editor.apply();
    }

    public static String getNavHeaderSubtitle(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.NAV_HEADER_SUBTITLE, Constants.DEFAULT_NAV_HEADER_SUBTITLE);
    }

    public static void setNavHeaderImageUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.NAV_HEADER_IMAGE_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getNavHeaderImageUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.NAV_HEADER_IMAGE_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setNavHeaderImageCircleCropMode(Context context, boolean isCircle) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_CIRCLE_CROP, isCircle);
        editor.apply();
    }

    public static boolean getNavHeaderImageCropMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(Constants.IS_CIRCLE_CROP, false);
    }

    public static void setBackHomeUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_HOME_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackHomeUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_HOME_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setBackPoemDetailUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_POEM_DETAIL_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackPoemDetailUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_POEM_DETAIL_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setBackFavoriteUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_FAVORITE_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackFavoriteUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_FAVORITE_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setBackLibraryUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_LIBRARY_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackLibraryUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_LIBRARY_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setBackPoetUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_POET_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackPoetUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_POET_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setBackCategoriesUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_CATEGORIES_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackCategoriesUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_CATEGORIES_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static void setBackCategoriesDetailUri(Context context, String imagePathUri) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.BACK_CATEGORIES_DETAIL_URI, imagePathUri);
        editor.apply();
    }

    public static Uri getBackCategoriesDetailUri(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String uriString = prefs.getString(Constants.BACK_CATEGORIES_DETAIL_URI, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    public static Uri getUriByKey(Context context, String key) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(key, null);
        return (uriString != null) ? Uri.parse(uriString) : null;
    }

    // 保存首页文字颜色
    public static void setHomeTextColor(Context context, String colorHex) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.HOME_TEXT_COLOR, colorHex);
        editor.putString(Constants.HOME_POEM_TEXT_COLOR, colorHex);
        editor.putString(Constants.HOME_SOLAR_TEXT_COLOR, colorHex);
        editor.apply();
    }

    // 获取首页文字颜色
    public static String getHomeTextColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.HOME_TEXT_COLOR, Constants.DEFAULT_HOME_TEXT_COLOR);
    }

    // 保存首页诗词文字颜色
    public static void setHomePoemTextColor(Context context, String colorHex) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.HOME_POEM_TEXT_COLOR, colorHex);
        editor.apply();
    }

    // 获取首页诗词文字颜色
    public static String getHomePoemTextColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.HOME_POEM_TEXT_COLOR, Constants.DEFAULT_HOME_TEXT_COLOR);
    }

    // 保存首页节气文字颜色
    public static void setHomeSolarTextColor(Context context, String colorHex) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.HOME_SOLAR_TEXT_COLOR, colorHex);
        editor.apply();
    }

    // 获取首页节气文字颜色
    public static String getHomeSolarTextColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.HOME_SOLAR_TEXT_COLOR, Constants.DEFAULT_HOME_TEXT_COLOR);
    }

    // 诗词是否已加载过
    public static void setPoemLoaded(Context context, boolean loaded) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_POEM_LOADED, loaded);
        editor.apply();
    }

    // 获取诗词是否已加载过
    public static boolean isPoemLoaded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(Constants.IS_POEM_LOADED, false);
    }

    // 诗人是否已加载过
    public static void setPoetLoaded(Context context, boolean loaded) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_POET_LOADED, loaded);
        editor.apply();
    }

    // 获取诗人是否已加载过
    public static boolean isPoetLoaded(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(Constants.IS_POET_LOADED, false);
    }

    // 是否开启树叶飘动动画
    public static void setIsEnableLeafFall(Context context, boolean enable) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.IS_ENABLE_LEAF_FALL, enable);
        editor.apply();
    }

    // 获取是否开启树叶飘动动画
    public static boolean isEnableLeafFall(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(Constants.IS_ENABLE_LEAF_FALL, true);
    }

    // 设置toolbar颜色
    public static void setToolbarColor(Context context, String colorHex) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.TOOLBAR_COLOR, colorHex);
        editor.apply();
    }

    // 获取toolbar颜色
    public static String getToolbarColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.TOOLBAR_COLOR, "#DFD4C5");
    }

    // 设置状态栏颜色
    public static void setStatusBarColor(Context context, String colorHex) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(Constants.STATUS_BAR_COLOR, colorHex);
        editor.apply();
    }

    // 获取状态栏颜色
    public static String getStatusBarColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(Constants.STATUS_BAR_COLOR, "#EDEADB");
    }
    
    // 桃花飘落动画设置
    public static void setPetalFallEnabled(Context context, boolean enabled) {
        AppEnvHelper.INSTANCE.setEnablePetalFall(enabled);
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean("petal_fall_enabled", enabled);
        editor.apply();
    }
    
    public static boolean isPetalFallEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean("petal_fall_enabled", false);
    }
    
    // 动画自定义参数设置
    public static String getPetalFallDirection(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString("petal_fall_direction", "top_right_to_bottom_left");
    }
    
    public static void setPetalFallDirection(Context context, String direction) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString("petal_fall_direction", direction);
        editor.apply();
    }
    
    public static int getPetalSize(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("petal_size", 25);
    }
    
    public static void setPetalSize(Context context, int size) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("petal_size", size);
        editor.apply();
    }
    
    public static String getPetalColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString("petal_color", "#FFB6C1");
    }
    
    public static void setPetalColor(Context context, String color) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString("petal_color", color);
        editor.apply();
    }
    
    public static int getPetalAlpha(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("petal_alpha", 178);
    }
    
    public static void setPetalAlpha(Context context, int alpha) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("petal_alpha", alpha);
        editor.apply();
    }
    
    public static int getPetalSpeed(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("petal_speed", 2);
    }
    
    public static void setPetalSpeed(Context context, int speed) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("petal_speed", speed);
        editor.apply();
    }
    
    public static int getPetalCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("petal_count", 10);
    }
    
    public static void setPetalCount(Context context, int count) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("petal_count", count);
        editor.apply();
    }
    
    public static int getPetalSway(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("petal_sway", 2);
    }
    
    public static void setPetalSway(Context context, int sway) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("petal_sway", sway);
        editor.apply();
    }
    
    public static int getPetalRotationSpeed(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("petal_rotation_speed", 2);
    }
    
    public static void setPetalRotationSpeed(Context context, int speed) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("petal_rotation_speed", speed);
        editor.apply();
    }
    
    public static String getPetalShape(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString("petal_shape", "heart");
    }
    
    public static void setPetalShape(Context context, String shape) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString("petal_shape", shape);
        editor.apply();
    }
    
    public static int getAnimationFps(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt("animation_fps", 45);
    }
    
    public static void setAnimationFps(Context context, int fps) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt("animation_fps", fps);
        editor.apply();
    }
    
    // 自定义花瓣相关设置
    public static boolean isUseCustomPetal(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean("use_custom_petal", false);
    }
    
    public static void setUseCustomPetal(Context context, boolean useCustom) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean("use_custom_petal", useCustom);
        editor.apply();
    }
    
    public static String getCustomPetalId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString("custom_petal_id", "");
    }
    
    public static void setCustomPetalId(Context context, String petalId) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString("custom_petal_id", petalId);
        editor.apply();
    }
    
    // 诗词详情页花瓣动画设置
    public static boolean isPoemDetailPetalEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean("poem_detail_petal_enabled", false); // 默认开启
    }
    
    public static void setPoemDetailPetalEnabled(Context context, boolean enabled) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean("poem_detail_petal_enabled", enabled);
        editor.apply();
    }

    public static boolean isHomePoemLayoutOptimized(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(Constants.HOME_POEM_LAYOUT_OPTIMIZED, true);
    }

    public static void setHomePoemLayoutOptimized(Context context, boolean optimized) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(Constants.HOME_POEM_LAYOUT_OPTIMIZED, optimized);
        editor.apply();
    }
}
