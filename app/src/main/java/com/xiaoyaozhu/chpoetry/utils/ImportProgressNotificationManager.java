package com.xiaoyaozhu.chpoetry.utils;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresPermission;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.xiaoyaozhu.chpoetry.MainActivity;
import com.xiaoyaozhu.chpoetry.R;

/**
 * 导入进度通知管理器
 * 负责在诗词导入过程中显示进度通知
 */
public class ImportProgressNotificationManager {
    private static final String TAG = "ImportProgressNotificationManager";
    private static final String CHANNEL_ID = "IMPORT_PROGRESS_CHANNEL";
    private static final int NOTIFICATION_ID = 1001;
    private static final int COMPLETE_NOTIFICATION_ID = 1002;
    private static final int ERROR_NOTIFICATION_ID = 1003;
    private static final String CHANNEL_NAME = "数据导入通知";
    private static final String CHANNEL_DESCRIPTION = "显示诗词数据导入进度";

    private Context context;
    private NotificationManagerCompat notificationManager;
    private boolean isChannelCreated = false;

    public ImportProgressNotificationManager(Context context) {
        this.context = context;
        this.notificationManager = NotificationManagerCompat.from(this.context);
        createNotificationChannel();
    }

    /**
     * 创建通知渠道（Android 8.0及以上版本需要）
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isChannelCreated) {
            CharSequence name = CHANNEL_NAME;
            String description = CHANNEL_DESCRIPTION;
            int importance = android.app.NotificationManager.IMPORTANCE_LOW;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            channel.setSound(null, null); // 静音通知
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
                isChannelCreated = true;
            }
        }
    }

    /**
     * 显示开始导入的通知
     * @param dataType 数据类型（诗词/诗家）
     */
    public void showStartNotification(String dataType) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_menu_home)
                .setContentTitle(dataType + "数据导入中")
                .setContentText("正在准备导入...")
                .setProgress(0, 0, true)
                .setOngoing(true)
                .setAutoCancel(false);

        // 添加点击打开应用的意图
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);

//        notificationManager.notify(NOTIFICATION_ID, builder.build());
        sendNotification(NOTIFICATION_ID, builder.build());
    }

    /**
     * 更新导入进度
     * @param dataType 数据类型
     * @param current 当前进度
     * @param total 总数
     * @param stage 当前阶段（解析JSON/插入数据库）
     */
    public void updateProgress(String dataType, int current, int total, String stage) {
        int progress = total > 0 ? (int) ((current / (float) total) * 100) : 0;
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_menu_home)
                .setContentTitle(dataType + "数据导入中")
                .setContentText(stage + " " + current + "/" + total)
                .setProgress(100, progress, false)
                .setOngoing(true)
                .setAutoCancel(false);

        // 添加点击打开应用的意图
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);

//        notificationManager.notify(NOTIFICATION_ID, builder.build());
        sendNotification(NOTIFICATION_ID, builder.build());
    }

    /**
     * 显示导入完成的通知
     * @param dataType 数据类型
     * @param success 是否成功
     * @param itemCount 导入的数据条数
     */
    public void showCompleteNotification(String dataType, boolean success, int itemCount) {
        String title = dataType + "数据导入" + (success ? "完成" : "失败");
        String content = success ? 
                "成功导入 " + itemCount + " 条数据" : 
                "导入过程中出现错误";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_menu_home)
                .setContentTitle(title)
                .setContentText(content)
                .setProgress(0, 0, false)
                .setOngoing(false)
                .setAutoCancel(true);

        // 添加点击打开应用的意图
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);
//        notificationManager.notify(COMPLETE_NOTIFICATION_ID, builder.build());
        notificationManager.cancel(NOTIFICATION_ID);
        sendNotification(COMPLETE_NOTIFICATION_ID, builder.build());
    }

    /**
     * 显示导入错误通知
     * @param dataType 数据类型
     * @param errorMessage 错误信息
     */
    public void showErrorNotification(String dataType, String errorMessage) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_menu_home)
                .setContentTitle(dataType + "数据导入失败")
                .setContentText(errorMessage)
                .setProgress(0, 0, false)
                .setOngoing(false)
                .setAutoCancel(true);

        // 添加点击打开应用的意图
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);

//        notificationManager.notify(NOTIFICATION_ID, builder.build());
        notificationManager.cancel(NOTIFICATION_ID);
        sendNotification(ERROR_NOTIFICATION_ID, builder.build());
    }

    /**
     * 取消通知
     */
    public void cancelNotification() {
        notificationManager.cancel(NOTIFICATION_ID);
    }

    /**
     * 获取通知ID
     * @return 通知ID
     */
    public int getNotificationId() {
        return NOTIFICATION_ID;
    }

    // 发送通知
    private void sendNotification(int  id, Notification  notification) {
        // 检查 Android 版本
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // 检查是否已授予通知权限
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                // 已经拥有权限，可以发送通知
                notificationManager.notify(id, notification);
            } else {
                // 请求权限
                ActivityCompat.requestPermissions((Activity)  context, new String[]{Manifest.permission.POST_NOTIFICATIONS}, id);
                // 注意：请求权限是异步的，发送通知的操作应该在权限请求回调中处理
            }
        } else {
            // Android 13 以下版本不需要运行时权限，可以直接发送
            notificationManager.notify(id, notification);
        }
    }
}