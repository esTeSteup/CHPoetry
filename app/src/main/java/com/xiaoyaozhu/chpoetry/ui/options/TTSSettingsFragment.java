package com.xiaoyaozhu.chpoetry.ui.options;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TTSSettingsFragment extends PreferenceFragmentCompat {
    private static final String TAG = "TTSSettingsFragment";
    
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.tts_preferences, rootKey);

        SwitchPreferenceCompat readPref = findPreference(Constants.IS_SHOW_READ_FAB);
        readPref.setChecked(SettingsManager.isReadButtonVisible(requireActivity()));
        Log.d("PrefDebug", "ReadPref是否存在: " + (readPref != null)); // 关键日志

        if (readPref != null) {
            readPref.setOnPreferenceChangeListener((preference, newValue) -> {
                Log.d("PrefDebug", "朗读按钮状态变化: " + newValue);
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setReadButtonVisible(requireContext(), isChecked);
                return true;
            });
        }

        // 初始化TTS引擎选择器
        initEnginePreference();
        
        // 初始化声音类型选择器
        initVoiceTypePreference();
        
        // 初始化语速设置
        initSpeechRatePreference();
        
        // 初始化音调设置
        initPitchPreference();
    }
    
    private void initEnginePreference() {
        ListPreference enginePref = findPreference(Constants.TTS_ENGINE);
        if (enginePref != null) {
            // 获取可用的TTS引擎
            TextToSpeech tts = new TextToSpeech(requireContext(), null);
            List<TextToSpeech.EngineInfo> engines = tts.getEngines();
            tts.shutdown();
            List<String> entries = new ArrayList<>();
            List<String> entryValues = new ArrayList<>();
            
            // 添加默认选项
            entries.add("系统默认");
            entryValues.add("");
            
            // 添加其他可用引擎
            for (TextToSpeech.EngineInfo engine : engines) {
                entries.add(engine.label);
                entryValues.add(engine.name);
            }
            
            enginePref.setEntries(entries.toArray(new String[0]));
            enginePref.setEntryValues(entryValues.toArray(new String[0]));
            enginePref.setValue(SettingsManager.getTTSEngine(requireContext()));
            
            enginePref.setOnPreferenceChangeListener((preference, newValue) -> {
                SettingsManager.setTTSEngine(requireContext(), (String) newValue);
                Toast.makeText(requireContext(), "TTS引擎已更改，重启应用生效", Toast.LENGTH_SHORT).show();
                return true;
            });
        }
    }
    
    private void initVoiceTypePreference() {
        ListPreference voiceTypePref = findPreference(Constants.TTS_VOICE_TYPE);
        if (voiceTypePref != null) {
            CharSequence[] entries = {"默认声音", "男声", "女声"};
            CharSequence[] entryValues = {"0", "1", "2"};
            
            voiceTypePref.setEntries(entries);
            voiceTypePref.setEntryValues(entryValues);
            voiceTypePref.setValue(String.valueOf(SettingsManager.getTTSVoiceType(requireContext())));
            
            voiceTypePref.setOnPreferenceChangeListener((preference, newValue) -> {
                SettingsManager.setTTSVoiceType(requireContext(), Integer.parseInt((String) newValue));
                return true;
            });
        }
    }
    
    private void initSpeechRatePreference() {
        Preference speechRatePref = findPreference(Constants.TTS_SPEECH_RATE);
        if (speechRatePref != null) {
            updateSpeechRateSummary(speechRatePref);
            speechRatePref.setOnPreferenceClickListener(preference -> {
                showSpeechRateDialog();
                return true;
            });
        }
    }
    
    private void updateSpeechRateSummary(Preference preference) {
        float currentRate = SettingsManager.getTTSSpeechRate(requireContext());
        preference.setSummary("当前语速: " + String.format("%.1f", currentRate) + "倍");
    }
    
    private void showSpeechRateDialog() {
        float currentRate = SettingsManager.getTTSSpeechRate(requireContext());
        int progress = (int)(currentRate * 10);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("调节语速");
        
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);
        
        TextView valueText = new TextView(requireContext());
        valueText.setText(String.format("%.1f倍", currentRate));
        valueText.setTextSize(18);
        valueText.setGravity(Gravity.CENTER);
        valueText.setPadding(0, 0, 0, 20);
        
        SeekBar seekBar = new SeekBar(requireContext());
        seekBar.setMax(15); // 0.5到2.0倍，共15个档位
        seekBar.setProgress(progress - 5); // offset
        seekBar.setPadding(20, 0, 20, 0);
        
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float rate = (progress + 5) / 10.0f;
                valueText.setText(String.format("%.1f倍", rate));
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        layout.addView(valueText);
        layout.addView(seekBar);
        builder.setView(layout);
        
        builder.setPositiveButton("确定", (dialog, which) -> {
            float rate = (seekBar.getProgress() + 5) / 10.0f;
            SettingsManager.setTTSSpeechRate(requireContext(), rate);
            Preference pref = findPreference(Constants.TTS_SPEECH_RATE);
            if (pref != null) {
                updateSpeechRateSummary(pref);
            }
            notifyTTSUpdate();
            Toast.makeText(requireContext(), "语速已设置为" + String.format("%.1f", rate) + "倍", Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    private void initPitchPreference() {
        Preference pitchPref = findPreference(Constants.TTS_PITCH);
        if (pitchPref != null) {
            updatePitchSummary(pitchPref);
            pitchPref.setOnPreferenceClickListener(preference -> {
                showPitchDialog();
                return true;
            });
        }
    }
    
    private void updatePitchSummary(Preference preference) {
        float currentPitch = SettingsManager.getTTSPitch(requireContext());
        preference.setSummary("当前音调: " + String.format("%.1f", currentPitch));
    }
    
    private void showPitchDialog() {
        float currentPitch = SettingsManager.getTTSPitch(requireContext());
        int progress = (int)(currentPitch * 10);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("调节音调");
        
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);
        
        TextView valueText = new TextView(requireContext());
        valueText.setText(String.format("%.1f", currentPitch));
        valueText.setTextSize(18);
        valueText.setGravity(Gravity.CENTER);
        valueText.setPadding(0, 0, 0, 20);
        
        SeekBar seekBar = new SeekBar(requireContext());
        seekBar.setMax(15); // 0.5到2.0音调，共15个档位
        seekBar.setProgress(progress - 5); // offset
        seekBar.setPadding(20, 0, 20, 0);
        
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float pitch = (progress + 5) / 10.0f;
                valueText.setText(String.format("%.1f", pitch));
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        layout.addView(valueText);
        layout.addView(seekBar);
        builder.setView(layout);
        
        builder.setPositiveButton("确定", (dialog, which) -> {
            float pitch = (seekBar.getProgress() + 5) / 10.0f;
            SettingsManager.setTTSPitch(requireContext(), pitch);
            Preference pref = findPreference(Constants.TTS_PITCH);
            if (pref != null) {
                updatePitchSummary(pref);
            }
            notifyTTSUpdate();
            Toast.makeText(requireContext(), "音调已设置为" + String.format("%.1f", pitch), Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    /**
     * 通知HomeFragment更新TTS设置
     */
    private void notifyTTSUpdate() {
        // 通过共享ViewModel或者广播通知HomeFragment重新初始化TTS
        // 这里使用简单的广播方式
        Intent intent = new Intent("com.xiaoyaozhu.chpoetry.TTS_SETTINGS_CHANGED");
        requireContext().sendBroadcast(intent);
    }
}