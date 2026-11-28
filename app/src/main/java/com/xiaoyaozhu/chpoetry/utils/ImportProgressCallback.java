package com.xiaoyaozhu.chpoetry.utils;

/**
 * 导入进度回调接口
 * 用于在数据导入过程中报告进度
 */
public interface ImportProgressCallback {
    /**
     * 进度更新回调
     * @param current 当前进度
     * @param total 总数
     * @param stage 当前阶段描述
     */
    void onProgressUpdate(int current, int total, String stage);
    
    /**
     * 导入完成回调
     * @param success 是否成功
     * @param itemCount 成功导入的数量
     */
    void onComplete(boolean success, int itemCount);
    
    /**
     * 导入出错回调
     * @param errorMessage 错误信息
     */
    void onError(String errorMessage);
}