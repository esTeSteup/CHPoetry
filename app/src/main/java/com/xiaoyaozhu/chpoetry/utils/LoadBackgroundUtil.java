package com.xiaoyaozhu.chpoetry.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.DisplayMetrics;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.request.target.CustomViewTarget;
import com.bumptech.glide.request.transition.Transition;
import com.xiaoyaozhu.chpoetry.R;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class LoadBackgroundUtil {

    // 定义页面标识与背景URI获取方法的映射
    private static final Map<String, Function<Context, Uri>> URI_GETTERS = new HashMap<>();

    static {
        URI_GETTERS.put(Constants.HOME_FRAGMENT, SettingsManager::getBackHomeUri);
        URI_GETTERS.put(Constants.POEM_DETAIL_FRAGMENT, SettingsManager::getBackPoemDetailUri);
        URI_GETTERS.put(Constants.FAVORITE_FRAGMENT, SettingsManager::getBackFavoriteUri);
        URI_GETTERS.put(Constants.POET_FRAGMENT, SettingsManager::getBackPoetUri);
        URI_GETTERS.put(Constants.LIBRARY_FRAGMENT, SettingsManager::getBackLibraryUri);
        URI_GETTERS.put(Constants.CATEGORIES_FRAGMENT, SettingsManager::getBackCategoriesUri);
        URI_GETTERS.put(Constants.CATEGORY_DETAIL_FRAGMENT, SettingsManager::getBackCategoriesDetailUri);
    }

    // 支持 Fragment 生命周期绑定
    public static void loadBackground(@NonNull Fragment fragment,
                                                   @NonNull ConstraintLayout rootLayout,
                                                   @NonNull String callFrom) {
        loadBackground(Glide.with(fragment), rootLayout, callFrom);
    }

    // 支持 Activity 生命周期绑定
    public static void loadBackground(@NonNull Activity activity,
                                      @NonNull ConstraintLayout rootLayout,
                                      @NonNull String callFrom) {
        loadBackground(Glide.with(activity), rootLayout, callFrom);
    }

    private static void loadBackground(@NonNull RequestManager glide,
                                       @NonNull ConstraintLayout rootLayout,
                                       @NonNull String callFrom) {
        Context context = rootLayout.getContext();
        Uri uri = getBackgroundUri(context, callFrom);

        if (uri == null) {
            handleUriEmpty(rootLayout, callFrom);
            return;
        }

        DisplayMetrics metrics = new DisplayMetrics();
        ((Activity) context).getWindowManager().getDefaultDisplay().getMetrics(metrics);

        glide.load(uri)
                .override(metrics.widthPixels, metrics.heightPixels)
                .error(getDefaultBackgroundRes(callFrom))
                .centerCrop()
                .into(new SafeBackgroundTarget(rootLayout));
    }

    // 适配 CoordinatorLayout 的增强方法
    public static void loadCoordinatorBackground(@NonNull Fragment fragment,
                                                 @NonNull ImageView backgroundImage,
                                                 @NonNull String callFrom) {
        Context context = fragment.getContext();
        if (context == null) return;

        Uri uri = getBackgroundUri(context, callFrom);
        if (uri == null) {
            if (Constants.CATEGORIES_FRAGMENT.equals(callFrom)
                || Constants.CATEGORY_DETAIL_FRAGMENT.equals(callFrom)) {
                backgroundImage.setBackgroundResource(R.drawable.back_category);
            }
            return;
        }

        // 获取屏幕尺寸（优化内存）
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();

        Glide.with(fragment)
                .load(uri)
                .override(metrics.widthPixels, metrics.heightPixels)
                .error(getDefaultBackgroundRes(callFrom))
                .into(backgroundImage);
    }

    @Nullable
    private static Uri getBackgroundUri(@NonNull Context context, @NonNull String callFrom) {
        Function<Context, Uri> getter = URI_GETTERS.get(callFrom);
        return (getter != null) ? getter.apply(context) : null;
    }

    // 统一处理默认背景资源
    private static int getDefaultBackgroundRes(@NonNull String callFrom) {
        switch (callFrom) {
            case Constants.FAVORITE_FRAGMENT:
            case Constants.POET_FRAGMENT:
                return R.drawable.back_favorite;
            case Constants.LIBRARY_FRAGMENT:
                return R.drawable.back_library;
            case Constants.CATEGORIES_FRAGMENT:
            case Constants.CATEGORY_DETAIL_FRAGMENT:
                return R.drawable.back_category;
            default:
                return R.drawable.back_home;
        }
    }

    // 安全处理视图生命周期
    private static class SafeBackgroundTarget extends CustomViewTarget<ConstraintLayout, Drawable> {
        SafeBackgroundTarget(ConstraintLayout view) {
            super(view);
        }

        @Override
        protected void onResourceCleared(@Nullable Drawable placeholder) {
            // 使用安全默认值
            getView().setBackgroundResource(getDefaultBackgroundRes("default"));
        }

        @Override
        public void onLoadFailed(@Nullable Drawable errorDrawable) {
            getView().setBackgroundResource(getDefaultBackgroundRes("default"));
        }

        @Override
        public void onResourceReady(@NonNull Drawable resource,
                                    @Nullable Transition<? super Drawable> transition) {
            if (getView() != null) { // 防止视图已销毁
                getView().setBackground(resource);
            }
        }
    }

    private static void handleUriEmpty(ConstraintLayout rootLayout, String callFrom) {
        if (Constants.HOME_FRAGMENT.equals(callFrom) || Constants.POEM_DETAIL_FRAGMENT.equals(callFrom)) {
            rootLayout.setBackgroundResource(R.drawable.back_home);
        } else if (Constants.FAVORITE_FRAGMENT.equals(callFrom) || Constants.POET_FRAGMENT.equals(callFrom)) {
            rootLayout.setBackgroundResource(R.drawable.back_favorite);
        } else if (Constants.LIBRARY_FRAGMENT.equals(callFrom)) {
            rootLayout.setBackgroundResource(R.drawable.back_library);
        }
    }

}
