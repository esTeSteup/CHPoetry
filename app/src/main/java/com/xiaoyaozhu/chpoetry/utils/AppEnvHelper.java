package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;

import java.lang.ref.WeakReference;

/**
 * 应用环境帮助类
 * 获取一些数据状态
 */
public enum AppEnvHelper {
    INSTANCE;

    private volatile boolean isPoemLoaded = false;
    private volatile boolean isPoetLoaded = false;
    private volatile boolean isEnableLeafFall = false;
    private volatile boolean isEnablePetalFall = false;
    private WeakReference<Context> contextRef;

    public void init(Context context) {
        if (context != null) {
            contextRef = new WeakReference<>(context.getApplicationContext());
            Context appContext = getSafeContext();
            if (appContext != null) {
                isPoemLoaded = SettingsManager.isPoemLoaded(appContext);
                isPoetLoaded = SettingsManager.isPoetLoaded(appContext);
                isEnableLeafFall = SettingsManager.isEnableLeafFall(appContext);
                isEnablePetalFall = SettingsManager.isPetalFallEnabled(appContext);
            }
        }
    }

    private Context getSafeContext() {
        return contextRef != null ? contextRef.get() : null;
    }

    public boolean isPoemLoaded() {
        return isPoemLoaded;
    }

    public boolean isPoetLoaded() {
        return isPoetLoaded;
    }

    public void setPoemLoaded(Context context, boolean loaded) {
        SettingsManager.setPoemLoaded(context, true);
        isPoemLoaded = loaded;
    }

    public void setPoetLoaded(Context context, boolean loaded) {
        SettingsManager.setPoetLoaded(context, true);
        isPoetLoaded = loaded;
    }

    public boolean isPoemAndPoetLoaded() {
        return isPoemLoaded && isPoetLoaded;
    }

    public boolean isEnableLeafFall() {
        return isEnableLeafFall;
    }

    public void setEnableLeafFall(boolean enable) {
        isEnableLeafFall = enable;
    }

    public boolean isEnablePetalFall() {
        return isEnablePetalFall;
    }

    public void setEnablePetalFall(boolean enable) {
        isEnablePetalFall = enable;
    }
}
