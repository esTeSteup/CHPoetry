package com.xiaoyaozhu.chpoetry.ui.options;

import android.os.Bundle;
import android.util.Log;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.xiaoyaozhu.chpoetry.ui.options.SeekBarPreference;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.AppEnvHelper;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

public class ExpSettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.exp_preferences, rootKey);

        SwitchPreferenceCompat leafFallPref = findPreference(Constants.IS_ENABLE_LEAF_FALL);
        if (leafFallPref != null) {
            leafFallPref.setChecked(SettingsManager.isEnableLeafFall(requireActivity()));
            leafFallPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                AppEnvHelper.INSTANCE.setEnableLeafFall(isChecked);
                SettingsManager.setIsEnableLeafFall(requireContext(), isChecked);
                return true;
            });
        }


        // 动画设置
        SwitchPreferenceCompat poemSwitchAnimPref = findPreference(Constants.ENABLE_POEM_SWITCH_ANIMATION);
        Log.d("PrefDebug", "PoemSwitchAnimPref是否存在: " + (poemSwitchAnimPref != null));

        SwitchPreferenceCompat leafClickAnimPref = findPreference(Constants.ENABLE_LEAF_CLICK_ANIMATION);
        leafClickAnimPref.setChecked(SettingsManager.isLeafClickAnimationEnabled(requireActivity()));
        Log.d("PrefDebug", "LeafClickAnimPref是否存在: " + (leafClickAnimPref != null));

        if (poemSwitchAnimPref != null) {
            poemSwitchAnimPref.setChecked(SettingsManager.isPoemSwitchAnimationEnabled(requireActivity()));
            poemSwitchAnimPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setPoemSwitchAnimationEnabled(requireContext(), isChecked);
                return true;
            });
        }

        if (leafClickAnimPref != null) {
            leafClickAnimPref.setChecked(SettingsManager.isLeafClickAnimationEnabled(requireActivity()));
            leafClickAnimPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setLeafClickAnimationEnabled(requireContext(), isChecked);
                return true;
            });
        }

        androidx.preference.ListPreference animationStylePref = findPreference(Constants.POEM_SWITCH_ANIMATION_STYLE);
        if (animationStylePref != null) {
            animationStylePref.setValue(SettingsManager.getPoemSwitchAnimationStyle(requireContext()));
            animationStylePref.setOnPreferenceChangeListener((preference, newValue) -> {
                SettingsManager.setPoemSwitchAnimationStyle(requireContext(), (String) newValue);
                return true;
            });
        }

        SeekBarPreference animationDurationPref = findPreference(Constants.POEM_SWITCH_DURATION);
        if (animationDurationPref != null) {
            animationDurationPref.setValue(SettingsManager.getPoemSwitchDuration(requireContext()));
            animationDurationPref.setOnPreferenceChangeListener((preference, newValue) -> {
                SettingsManager.setPoemSwitchDuration(requireContext(), (Integer) newValue);
                return true;
            });
        }


        // 花瓣动画详细设置入口
        Preference petalAnimSettingsPref = findPreference("petal_animation_settings");
        petalAnimSettingsPref.setOnPreferenceClickListener(preference -> {
            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.action_to_petal_animation_settings);
            return true;
        });
    }
}
