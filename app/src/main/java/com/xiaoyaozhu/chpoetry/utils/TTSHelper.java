package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Locale;

/**
 * 文本转语音工具类
 * 提供诗词朗读功能
 */
public class TTSHelper implements TextToSpeech.OnInitListener {
    private static final String TAG = "TTSHelper";
    private static final String UTTERANCE_ID = "poem_reading";
    
    private TextToSpeech textToSpeech;
    private Context context;
    private boolean isInitialized = false;
    private OnSpeechListener speechListener;
    
    // TTS设置参数
    private String engineName;
    private float speechRate = 0.8f;  // 语速 (0.5-2.0)
    private float pitch = 1.0f;       // 音调 (0.5-2.0)
    private int voiceType = 0;        // 声音类型 (0-默认, 1-男声, 2-女声) //todo可以删除
    
    // 回调接口
    public interface OnSpeechListener {
        void onSpeechStart();
        void onSpeechComplete();
        void onSpeechError(String error);
    }
    
    public TTSHelper(Context context) {
        this.context = context.getApplicationContext();
        initTTS();
    }
    
    public TTSHelper(Context context, String engineName, float speechRate, float pitch, int voiceType) {
        this.context = context.getApplicationContext();
        this.engineName = engineName;
        this.speechRate = speechRate;
        this.pitch = pitch;
        this.voiceType = voiceType;
        initTTS();
    }
    
    /**
     * 初始化TTS引擎
     */
    private void initTTS() {
        if (engineName != null && !engineName.isEmpty()) {
            textToSpeech = new TextToSpeech(context, this, engineName);
        } else {
            textToSpeech = new TextToSpeech(context, this);
        }
        
        textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                if (speechListener != null && UTTERANCE_ID.equals(utteranceId)) {
                    speechListener.onSpeechStart();
                }
            }
            
            @Override
            public void onDone(String utteranceId) {
                if (speechListener != null && UTTERANCE_ID.equals(utteranceId)) {
                    speechListener.onSpeechComplete();
                }
            }
            
            @Override
            public void onError(String utteranceId) {
                if (speechListener != null && UTTERANCE_ID.equals(utteranceId)) {
                    speechListener.onSpeechError("朗读出错");
                }
            }
        });
    }
    
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            // 设置语言为中文
            int result = textToSpeech.setLanguage(Locale.CHINESE);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "不支持中文朗读");
                Toast.makeText(context, "不支持中文朗读", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // 设置语速和音调
            textToSpeech.setSpeechRate(speechRate);
            textToSpeech.setPitch(pitch);

            // 设置声音类型（如果支持的话）
            if (voiceType > 0) {
                Log.d(TAG, "设置声音类型: " + voiceType);
            }
            
            isInitialized = true;
            Log.d(TAG, "TTS初始化成功");
        } else {
            handleTTSInitializationError(status);
        }
    }
    
    /**
     * 朗读文本
     * @param text 要朗读的文本
     */
    public void speak(String text) {
        if (!isInitialized) {
            Toast.makeText(context, "语音朗读未准备好", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (textToSpeech.isSpeaking()) {
            textToSpeech.stop();
        }
        
        // 处理文本，为标点符号添加停顿
        String processedText = addPauseForPunctuation(text);
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            // Android 5.0+ 使用Bundle参数
            android.os.Bundle params = new android.os.Bundle();
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID);
            textToSpeech.speak(processedText, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID);
        } else {
            // 旧版本使用HashMap参数
            HashMap<String, String> params = new HashMap<>();
            params.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID);
            textToSpeech.speak(processedText, TextToSpeech.QUEUE_FLUSH, params);
        }
    }
    
    /**
     * 为标点符号添加停顿效果
     * @param text 原始文本
     * @return 处理后的文本
     */
    private String addPauseForPunctuation(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 简化处理：直接在标点符号后添加空格来实现自然停顿
        // 避免使用SSML标签导致被朗读出来
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            result.append(c);
            
            // 在标点符号后添加空格来实现自然停顿效果
            switch (c) {
                case '，': // 逗号
                case '。': // 句号
                case '！': // 感叹号
                case '？': // 问号
                case '；': // 分号
                case '：': // 冒号
                    result.append("  "); // 添加两个空格实现停顿
                    break;
                case '\n': // 换行符
                    result.append("   "); // 换行添加三个空格
                    break;
            }
        }
        
        return result.toString();
    }
    
    /**
     * 停止朗读
     */
    public void stop() {
        if (textToSpeech != null && textToSpeech.isSpeaking()) {
            textToSpeech.stop();
        }
    }
    
    /**
     * 暂停朗读
     */
    public void pause() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }
    
    /**
     * 检查是否正在朗读
     */
    public boolean isSpeaking() {
        return textToSpeech != null && textToSpeech.isSpeaking();
    }
    
    /**
     * 设置朗读监听器
     */
    public void setOnSpeechListener(OnSpeechListener listener) {
        this.speechListener = listener;
    }
    
    /**
     * 释放资源
     */
    public void release() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
            isInitialized = false;
        }
    }
    
    /**
     * 处理TTS初始化错误
     */
    private void handleTTSInitializationError(int status) {
        String errorMessage;
        switch (status) {
            case TextToSpeech.ERROR:
                errorMessage = "TTS引擎错误";
                break;
            case TextToSpeech.ERROR_SERVICE:
                errorMessage = "TTS服务错误";
                break;
            case TextToSpeech.ERROR_NETWORK:
                errorMessage = "网络连接错误";
                break;
            case TextToSpeech.ERROR_NETWORK_TIMEOUT:
                errorMessage = "网络超时";
                break;
            case TextToSpeech.ERROR_OUTPUT:
                errorMessage = "音频输出错误";
                break;
            case TextToSpeech.ERROR_SYNTHESIS:
                errorMessage = "语音合成错误";
                break;
            default:
                errorMessage = "TTS初始化失败 (错误码: " + status + ")";
                break;
        }
        
        Log.e(TAG, "TTS初始化失败: " + errorMessage);
    }
    
    /**
     * 检查TTS是否可用
     */
    public boolean isAvailable() {
        return isInitialized && textToSpeech != null;
    }
}