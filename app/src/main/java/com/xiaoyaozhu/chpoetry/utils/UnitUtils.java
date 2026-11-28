package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;

public class UnitUtils {
    public static int dp2px(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
