package com.xiaoyaozhu.chpoetry.ui.options;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.ColorPickerUtil;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

// 导入自定义Preference组件
import com.xiaoyaozhu.chpoetry.ui.options.SeekBarPreference;
import com.xiaoyaozhu.chpoetry.ui.options.EditTextPreference;

// 导入自定义花瓣相关
import android.content.Intent;
import com.xiaoyaozhu.chpoetry.utils.CustomPetalManager;

public class PetalAnimationSettingsFragment extends PreferenceFragmentCompat {
    private static final String TAG = "PetalAnimSettings";
    
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences_petal_animation, rootKey);
        
        // 基础开关
        Preference enablePref = findPreference("petal_fall_enabled");
        if (enablePref != null) {
            // 设置当前状态
            enablePref.setDefaultValue(SettingsManager.isPetalFallEnabled(requireContext()));
            enablePref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean enabled = (Boolean) newValue;
                SettingsManager.setPetalFallEnabled(requireContext(), enabled);
                Log.d(TAG, "桃花动画开关: " + enabled);
                // 通知首页更新动画状态
                notifySettingsChanged();
                return true;
            });
        }
        
        // 方向设置
        ListPreference directionPref = findPreference("petal_fall_direction");
        if (directionPref != null) {
            directionPref.setValue(SettingsManager.getPetalFallDirection(requireContext()));
            directionPref.setOnPreferenceChangeListener((preference, newValue) -> {
                String direction = (String) newValue;
                SettingsManager.setPetalFallDirection(requireContext(), direction);
                Log.d(TAG, "飘落方向设置: " + direction);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 花瓣大小 - 使用SeekBarPreference处理
        SeekBarPreference sizePref = findPreference("petal_size");
        if (sizePref != null) {
            sizePref.setValue(SettingsManager.getPetalSize(requireContext()));
            sizePref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                SettingsManager.setPetalSize(requireContext(), value);
                Log.d(TAG, "花瓣大小设置: " + value);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 花瓣颜色
        Preference colorPref = findPreference("petal_color");
        if (colorPref != null) {
            colorPref.setOnPreferenceClickListener(preference -> {
                showColorPicker();
                return true;
            });
        }
        
        // 花瓣透明度 - 使用SeekBarPreference处理
        SeekBarPreference alphaPref = findPreference("petal_alpha");
        if (alphaPref != null) {
            alphaPref.setValue(SettingsManager.getPetalAlpha(requireContext()));
            alphaPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                SettingsManager.setPetalAlpha(requireContext(), value);
                Log.d(TAG, "花瓣透明度设置: " + value);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 飘落速度 - 使用SeekBarPreference处理
        SeekBarPreference speedPref = findPreference("petal_speed");
        if (speedPref != null) {
            speedPref.setValue(SettingsManager.getPetalSpeed(requireContext()));
            speedPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                SettingsManager.setPetalSpeed(requireContext(), value);
                Log.d(TAG, "飘落速度设置: " + value);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 花瓣数量 - 使用SeekBarPreference处理
        SeekBarPreference countPref = findPreference("petal_count");
        if (countPref != null) {
            countPref.setValue(SettingsManager.getPetalCount(requireContext()));
            countPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                // 确保花瓣数量不少于5个，避免动画效果不明显
                if (value < 5) value = 5;
                if (value > 30) value = 30;
                
                SettingsManager.setPetalCount(requireContext(), value);
                Log.d(TAG, "花瓣数量设置: " + value);
                Toast.makeText(requireContext(), "花瓣数量已设置为 " + value + " 个", Toast.LENGTH_SHORT).show();
                notifySettingsChanged();
                return true;
            });
        }
        
        // 摇摆幅度 - 使用SeekBarPreference处理
        SeekBarPreference swayPref = findPreference("petal_sway");
        if (swayPref != null) {
            swayPref.setValue(SettingsManager.getPetalSway(requireContext()));
            swayPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                SettingsManager.setPetalSway(requireContext(), value);
                Log.d(TAG, "摇摆幅度设置: " + value);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 旋转速度 - 使用SeekBarPreference处理
        SeekBarPreference rotationPref = findPreference("petal_rotation_speed");
        if (rotationPref != null) {
            rotationPref.setValue(SettingsManager.getPetalRotationSpeed(requireContext()));
            rotationPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                SettingsManager.setPetalRotationSpeed(requireContext(), value);
                Log.d(TAG, "旋转速度设置: " + value);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 花瓣形状
        ListPreference shapePref = findPreference("petal_shape");
        if (shapePref != null) {
            shapePref.setValue(SettingsManager.getPetalShape(requireContext()));
            shapePref.setOnPreferenceChangeListener((preference, newValue) -> {
                String shape = (String) newValue;
                SettingsManager.setPetalShape(requireContext(), shape);
                Log.d(TAG, "花瓣形状设置: " + shape);
                notifySettingsChanged();
                return true;
            });
        }
        
        // 自定义花瓣设置
        Preference customPetalPref = findPreference("custom_petal_draw");
        if (customPetalPref != null) {
            customPetalPref.setOnPreferenceClickListener(preference -> {
                openCustomPetalDrawing();
                return true;
            });
        }
        
        // 管理自定义花瓣
        Preference manageCustomPetalPref = findPreference("manage_custom_petal");
        if (manageCustomPetalPref != null) {
            // 更新摘要显示当前使用的花瓣
            updateCurrentPetalSummary(manageCustomPetalPref);
            manageCustomPetalPref.setOnPreferenceClickListener(preference -> {
                openCustomPetalManager();
                return true;
            });
        }
        
        // 自定义花瓣使用开关
        SwitchPreferenceCompat useCustomPetalPref = findPreference("use_custom_petal");
        if (useCustomPetalPref != null) {
            // 设置当前状态
            useCustomPetalPref.setChecked(SettingsManager.isUseCustomPetal(requireContext()));
            useCustomPetalPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean useCustom = (Boolean) newValue;
                SettingsManager.setUseCustomPetal(requireContext(), useCustom);
                Log.d(TAG, "使用自定义花瓣: " + useCustom);
                notifySettingsChanged();
                
                // 更新管理花瓣选项的摘要
                Preference managePref = findPreference("manage_custom_petal");
                if (managePref != null) {
                    updateCurrentPetalSummary(managePref);
                }
                
                return true;
            });
        }
        
        // 动画帧率 - 使用EditTextPreference处理
        EditTextPreference fpsPref = findPreference("animation_fps");
        if (fpsPref != null) {
            // 限制帧率范围在30-60之间，这是合理的范围
            int currentFps = SettingsManager.getAnimationFps(requireContext());
            fpsPref.setValue(currentFps);
            fpsPref.setOnPreferenceChangeListener((preference, newValue) -> {
                int value = (Integer) newValue;
                // 双重验证：确保值在合理范围内
                if (value < 30) value = 30;
                if (value > 60) value = 60;
                
                SettingsManager.setAnimationFps(requireContext(), value);
                Log.d(TAG, "动画帧率设置: " + value + " FPS");
                Toast.makeText(requireContext(), "帧率已设置为 " + value + " FPS", Toast.LENGTH_SHORT).show();
                notifySettingsChanged();
                return true;
            });
        }
        
        // 诗词详情页花瓣动画开关
        SwitchPreferenceCompat poemDetailPetalPref = findPreference("poem_detail_petal_enabled");
        if (poemDetailPetalPref != null) {
            poemDetailPetalPref.setChecked(SettingsManager.isPoemDetailPetalEnabled(requireContext()));
            poemDetailPetalPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean enabled = (Boolean) newValue;
                SettingsManager.setPoemDetailPetalEnabled(requireContext(), enabled);
                Log.d(TAG, "诗词详情页花瓣动画: " + (enabled ? "开启" : "关闭"));
                return true;
            });
        }
    }
    
    private void showColorPicker() {
        String currentColor = SettingsManager.getPetalColor(requireContext());
        ColorPickerUtil.showColorPickerDialog(requireContext(), currentColor, new ColorPickerUtil.ColorPickerListener() {
            @Override
            public void onColorSelected(String colorHex) {
                SettingsManager.setPetalColor(requireContext(), colorHex);
                Log.d(TAG, "花瓣颜色设置: " + colorHex);
                notifySettingsChanged();
                Toast.makeText(requireContext(), "颜色已保存", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCancel() {
                // 用户取消选择
            }
        });
    }
    
    private void notifySettingsChanged() {
        // 发送广播通知首页更新动画
        requireContext().sendBroadcast(new android.content.Intent("com.xiaoyaozhu.chpoetry.PETAL_SETTINGS_CHANGED"));
    }
    
    private void openCustomPetalDrawing() {
        Intent intent = new Intent(requireContext(), CustomPetalDrawingActivity.class);
        startActivityForResult(intent, 1001);
    }
    
    private void openCustomPetalManager() {
        Intent intent = new Intent(requireContext(), CustomPetalManagerActivity.class);
        startActivityForResult(intent, 1002);
    }
    
    private void updateCurrentPetalSummary(Preference preference) {
        String customPetalId = SettingsManager.getCustomPetalId(requireContext());
        boolean useCustomPetal = SettingsManager.isUseCustomPetal(requireContext());
        
        if (useCustomPetal && customPetalId != null && !customPetalId.isEmpty()) {
            // 尝试获取花瓣名称
            String petalName = "未知花瓣";
            try {
                com.xiaoyaozhu.chpoetry.model.CustomPetal petal = 
                    com.xiaoyaozhu.chpoetry.utils.CustomPetalManager.getCustomPetal(requireContext(), customPetalId);
                if (petal != null) {
                    petalName = petal.getName();
                }
            } catch (Exception e) {
                Log.e(TAG, "获取花瓣名称失败", e);
            }
            preference.setSummary("当前使用: " + petalName + " (点击管理)");
        } else {
            preference.setSummary("查看、选择或删除已创建的自定义花瓣");
        }
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == android.app.Activity.RESULT_OK && data != null) {
            if (data.getBooleanExtra("success", false)) {
                String petalId = data.getStringExtra("petal_id");
                if (petalId != null) {
                    // 保存自定义花瓣ID到设置
                    SettingsManager.setCustomPetalId(requireContext(), petalId);
                    
                    if (requestCode == 1001) {
                        // 来自绘制页面
                        Toast.makeText(requireContext(), "自定义花瓣设置成功！", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "自定义花瓣ID已保存: " + petalId);
                        
                        // 自动开启使用自定义花瓣选项
                        SettingsManager.setUseCustomPetal(requireContext(), true);
                        notifySettingsChanged();
                        
                        // 更新管理花瓣选项的摘要
                        Preference managePref = findPreference("manage_custom_petal");
                        if (managePref != null) {
                            updateCurrentPetalSummary(managePref);
                        }
                    } else if (requestCode == 1002) {
                        // 来自管理页面
                        Toast.makeText(requireContext(), "花瓣选择成功！", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "选择的花瓣ID: " + petalId);
                        
                        // 自动开启使用自定义花瓣选项
                        SettingsManager.setUseCustomPetal(requireContext(), true);
                        notifySettingsChanged();
                        
                        // 更新管理花瓣选项的摘要
                        Preference managePref = findPreference("manage_custom_petal");
                        if (managePref != null) {
                            updateCurrentPetalSummary(managePref);
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public void onDisplayPreferenceDialog(Preference preference) {
        if (preference instanceof EditTextPreference) {
            // 处理自定义EditTextPreference的对话框显示
            EditTextPreference.EditTextPreferenceDialogFragment fragment = 
                EditTextPreference.EditTextPreferenceDialogFragment.newInstance(preference.getKey());
            fragment.setTargetFragment(this, 0);
            fragment.show(getParentFragmentManager(), "androidx.preference.PreferenceFragment.DIALOG");
        } else {
            // 对于其他类型的Preference，调用父类方法
            super.onDisplayPreferenceDialog(preference);
        }
    }
}