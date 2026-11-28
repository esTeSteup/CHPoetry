package com.xiaoyaozhu.chpoetry.ui.options;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.UriPermission;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.xiaoyaozhu.chpoetry.MainActivity;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.AppEnvHelper;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

import java.util.List;

public class OptionsFragment extends PreferenceFragmentCompat {
    private final String TAG = Constants.OPTIONS_FRAGMENT;
    NavController navController;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
        navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);

        // 获取偏好设置引用
        Preference resetPref = findPreference("reset_all_settings");
        resetPref.setOnPreferenceClickListener(preference -> {
            //重置全部设置
            showResetConfirmationDialog();
            return true;
        });

        Preference aboutPref = findPreference("about_app");
        aboutPref.setOnPreferenceClickListener(preference -> {
            navController.navigate(R.id.action_to_about_app);
            return true;
        });

        findPreference("ui_settings").setOnPreferenceClickListener(preference -> {
            navController.navigate(R.id.action_to_ui_settings);
            return true;
        });

        findPreference("exp_settings").setOnPreferenceClickListener(preference -> {
            navController.navigate(R.id.action_to_exp_settings);
            return true;
        });
        
        findPreference("tts_settings").setOnPreferenceClickListener(preference -> {
            navController.navigate(R.id.action_to_tts_settings);
            return true;
        });

    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.reset_settings_title)
                .setMessage(R.string.reset_settings_message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> performFullReset())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void performFullReset() {
        // 1. 重置所有SharedPreferences
        resetAllPreferences();

        // 2. 清除图片URI权限
        clearPersistedUriPermissions();

        // 3. 更新UI
        updateUIAfterReset();

        // 4. 提示用户
        Toast.makeText(requireContext(), "已经恢复默认设置", Toast.LENGTH_SHORT).show();
    }

    private void resetAllPreferences() {
        // 获取默认值资源
        Resources res = getResources();

        // 重置导航头相关
        SettingsManager.setNavHeaderTitle(requireContext(), res.getString(R.string.nav_header_title));
        SettingsManager.setNavHeaderSubtitle(requireContext(), res.getString(R.string.nav_header_subtitle));
        SettingsManager.setNavHeaderImageUri(requireContext(), null);
        SettingsManager.setNavHeaderImageCircleCropMode(requireContext(), false);

        // 重置开关状态
        SettingsManager.setRefreshButtonVisible(requireContext(), true);
        SettingsManager.setAddToCategoryButtonVisible(requireContext(), true);
        SettingsManager.setAddToFavoriteButtonVisible(requireContext(), true);
        SettingsManager.setReadButtonVisible(requireContext(), false);

        // 重置背景
        SettingsManager.setBackHomeUri(requireContext(), null);
        SettingsManager.setBackPoemDetailUri(requireContext(), null);
        SettingsManager.setBackFavoriteUri(requireContext(), null);
        SettingsManager.setBackLibraryUri(requireContext(), null);
        SettingsManager.setBackPoetUri(requireContext(), null);
        SettingsManager.setBackCategoriesUri(requireContext(), null);
        SettingsManager.setBackCategoriesDetailUri(requireContext(), null);
        SettingsManager.setToolbarColor(requireContext(), null);
        SettingsManager.setStatusBarColor(requireContext(), null);

        // 重置字体颜色
        SettingsManager.setHomeTextColor(requireContext(), Constants.DEFAULT_HOME_TEXT_COLOR);
        SettingsManager.setHomePoemTextColor(requireContext(), Constants.DEFAULT_HOME_TEXT_COLOR);
        SettingsManager.setHomeSolarTextColor(requireContext(), Constants.DEFAULT_HOME_TEXT_COLOR);

        // 重置实验性设置
        SettingsManager.setIsEnableLeafFall(requireContext(), true);
        SettingsManager.setLeafClickAnimationEnabled(requireContext(), false);
        SettingsManager.setPoemSwitchAnimationEnabled(requireContext(), true);
        SettingsManager.setPoemSwitchAnimationStyle(requireContext(), "fade");
        SettingsManager.setPoemSwitchDuration(requireContext(), 500);

        // 重置TTS设置
        SettingsManager.setTTSEngine(requireContext(), null);
        SettingsManager.setTTSSpeechRate(requireContext(), 0.8f);
        SettingsManager.setTTSPitch(requireContext(), 1.0f);

        // 重置花瓣动画设置
        SettingsManager.setPetalFallEnabled(requireContext(), false);
        SettingsManager.setPetalFallDirection(requireContext(), "top_right_to_bottom_left");
        SettingsManager.setPetalSize(requireContext(), 25);
        SettingsManager.setPetalColor(requireContext(), "#FFB6C1");
        SettingsManager.setPetalAlpha(requireContext(), 178);
        SettingsManager.setPetalCount(requireContext(), 10);
        SettingsManager.setPetalSpeed(requireContext(), 2);
        SettingsManager.setPetalSway(requireContext(), 2);
        SettingsManager.setPetalRotationSpeed(requireContext(), 2);
        SettingsManager.setPetalShape(requireContext(), "heart");
        SettingsManager.setAnimationFps(requireContext(), 45);
        SettingsManager.setUseCustomPetal(requireContext(), false);

    }

    private void clearPersistedUriPermissions() {
        // 清除所有持久化URI权限
        List<UriPermission> permissions = requireContext().getContentResolver().getPersistedUriPermissions();
        for (UriPermission permission : permissions) {
            requireContext().getContentResolver().releasePersistableUriPermission(
                    permission.getUri(),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            );
        }
    }

    private void updateUIAfterReset() {
        // 更新导航头
        updateNavigationHeader(0); // 0表示全部更新

    }

    private void updateNavigationHeader(int type) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateNavigationHeader(type);
        }
    }
}
