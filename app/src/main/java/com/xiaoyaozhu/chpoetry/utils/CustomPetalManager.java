package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.xiaoyaozhu.chpoetry.model.CustomPetal;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CustomPetalManager {
    private static final String TAG = "CustomPetalManager";
    private static final String CUSTOM_PETAL_DIR = "custom_petals";
    
    /**
     * 保存自定义花瓣
     * @param context 上下文
     * @param bitmap 花瓣位图
     * @return 花瓣ID
     */
    public static String saveCustomPetal(Context context, Bitmap bitmap) {
        String petalId = UUID.randomUUID().toString();
        File petalDir = getCustomPetalDirectory(context);
        
        if (!petalDir.exists()) {
            petalDir.mkdirs();
        }
        
        File petalFile = new File(petalDir, petalId + ".png");
        
        try (FileOutputStream fos = new FileOutputStream(petalFile)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            Log.d(TAG, "自定义花瓣已保存: " + petalFile.getAbsolutePath());
            return petalId;
        } catch (IOException e) {
            Log.e(TAG, "保存自定义花瓣失败", e);
            return null;
        }
    }
    
    /**
     * 加载自定义花瓣
     * @param context 上下文
     * @param petalId 花瓣ID
     * @return 花瓣位图
     */
    public static Bitmap loadCustomPetal(Context context, String petalId) {
        File petalFile = new File(getCustomPetalDirectory(context), petalId + ".png");
        
        if (petalFile.exists()) {
            return BitmapFactory.decodeFile(petalFile.getAbsolutePath());
        }
        
        return null;
    }
    
    /**
     * 删除自定义花瓣
     * @param context 上下文
     * @param petalId 花瓣ID
     * @return 是否删除成功
     */
    public static boolean deleteCustomPetal(Context context, String petalId) {
        File petalFile = new File(getCustomPetalDirectory(context), petalId + ".png");
        
        if (petalFile.exists()) {
            boolean deleted = petalFile.delete();
            Log.d(TAG, "删除自定义花瓣: " + petalId + ", 结果: " + deleted);
            return deleted;
        }
        
        return false;
    }
    
    /**
     * 获取所有自定义花瓣ID列表
     * @param context 上下文
     * @return 花瓣ID列表
     */
    public static List<String> getAllCustomPetalIds(Context context) {
        List<String> petalIds = new ArrayList<>();
        File petalDir = getCustomPetalDirectory(context);
        
        if (petalDir.exists() && petalDir.isDirectory()) {
            File[] files = petalDir.listFiles((dir, name) -> name.endsWith(".png"));
            if (files != null) {
                for (File file : files) {
                    String fileName = file.getName();
                    String petalId = fileName.substring(0, fileName.lastIndexOf('.'));
                    petalIds.add(petalId);
                }
            }
        }
        
        Log.d(TAG, "找到 " + petalIds.size() + " 个自定义花瓣");
        return petalIds;
    }
    
    /**
     * 根据ID获取单个自定义花瓣对象
     * @param context 上下文
     * @param petalId 花瓣ID
     * @return 花瓣对象
     */
    public static CustomPetal getCustomPetal(Context context, String petalId) {
        if (petalId == null || petalId.isEmpty()) {
            return null;
        }
        
        Bitmap bitmap = loadCustomPetal(context, petalId);
        if (bitmap != null) {
            CustomPetal petal = new CustomPetal();
            petal.setId(petalId);
            petal.setName("自定义花瓣");
            petal.setPreview(bitmap);
            petal.setFilePath(new File(getCustomPetalDirectory(context), petalId + ".png").getAbsolutePath());
            return petal;
        }
        
        return null;
    }
    
    /**
     * 获取所有自定义花瓣对象列表
     * @param context 上下文
     * @return 花瓣对象列表
     */
    public static List<CustomPetal> getAllCustomPetals(Context context) {
        List<CustomPetal> petals = new ArrayList<>();
        List<String> petalIds = getAllCustomPetalIds(context);
        
        for (String petalId : petalIds) {
            Bitmap bitmap = loadCustomPetal(context, petalId);
            if (bitmap != null) {
                CustomPetal petal = new CustomPetal();
                petal.setId(petalId);
                petal.setName("自定义花瓣 " + (petals.size() + 1));
                petal.setPreview(bitmap);
                petal.setFilePath(new File(getCustomPetalDirectory(context), petalId + ".png").getAbsolutePath());
                petals.add(petal);
            }
        }
        
        Log.d(TAG, "加载了 " + petals.size() + " 个自定义花瓣对象");
        return petals;
    }
    
    /**
     * 检查是否存在自定义花瓣
     * @param context 上下文
     * @param petalId 花瓣ID
     * @return 是否存在
     */
    public static boolean isCustomPetalExists(Context context, String petalId) {
        File petalFile = new File(getCustomPetalDirectory(context), petalId + ".png");
        return petalFile.exists();
    }
    
    /**
     * 获取自定义花瓣目录
     * @param context 上下文
     * @return 目录文件
     */
    private static File getCustomPetalDirectory(Context context) {
        File filesDir = context.getFilesDir();
        return new File(filesDir, CUSTOM_PETAL_DIR);
    }
    
    /**
     * 清除所有自定义花瓣
     * @param context 上下文
     * @return 删除的文件数量
     */
    public static int clearAllCustomPetals(Context context) {
        File petalDir = getCustomPetalDirectory(context);
        int deletedCount = 0;
        
        if (petalDir.exists() && petalDir.isDirectory()) {
            File[] files = petalDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.delete()) {
                        deletedCount++;
                    }
                }
            }
        }
        
        Log.d(TAG, "清除了 " + deletedCount + " 个自定义花瓣");
        return deletedCount;
    }
    
    /**
     * 获取自定义花瓣文件大小
     * @param context 上下文
     * @param petalId 花瓣ID
     * @return 文件大小（字节）
     */
    public static long getCustomPetalFileSize(Context context, String petalId) {
        File petalFile = new File(getCustomPetalDirectory(context), petalId + ".png");
        return petalFile.exists() ? petalFile.length() : 0;
    }
    
    /**
     * 获取所有自定义花瓣占用的总空间
     * @param context 上下文
     * @return 总大小（字节）
     */
    public static long getTotalCustomPetalSize(Context context) {
        long totalSize = 0;
        List<String> petalIds = getAllCustomPetalIds(context);
        
        for (String petalId : petalIds) {
            totalSize += getCustomPetalFileSize(context, petalId);
        }
        
        return totalSize;
    }
}