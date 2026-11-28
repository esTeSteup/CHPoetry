package com.xiaoyaozhu.chpoetry.ui.options;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.xiaoyaozhu.chpoetry.MainActivity;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.ColorPickerUtil;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

public class UISettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.ui_preferences, rootKey);

        SwitchPreferenceCompat refreshPref = findPreference(Constants.IS_SHOW_REFRESH_FAB);
        refreshPref.setChecked(SettingsManager.isRefreshButtonVisible(requireActivity()));
        Log.d("PrefDebug", "RefreshPref是否存在: " + (refreshPref != null)); // 关键日志

        SwitchPreferenceCompat categoryPref = findPreference(Constants.IS_SHOW_ADD_TO_CATEGORY);
        categoryPref.setChecked(SettingsManager.isAddToCategoryButtonVisible(requireActivity()));
        Log.d("PrefDebug", "CategoryPref是否存在: " + (categoryPref != null)); // 关键日志

        SwitchPreferenceCompat favoritePref = findPreference(Constants.IS_SHOW_ADD_TO_FAVORITE);
        favoritePref.setChecked(SettingsManager.isAddToFavoriteButtonVisible(requireActivity()));
        Log.d("PrefDebug", "FavoritePref是否存在: " + (favoritePref != null)); // 关键日志

        // 设置监听器
        if (refreshPref != null) {
            refreshPref.setOnPreferenceChangeListener((preference, newValue) -> {
                Log.d("PrefDebug", "刷新按钮状态变化: " + newValue);
                boolean isChecked = (Boolean) newValue;
                // 更新全局状态
                SettingsManager.setRefreshButtonVisible(requireContext(), isChecked);
                return true;
            });
        }

        if (categoryPref != null) {
            categoryPref.setOnPreferenceChangeListener((preference, newValue) -> {
                Log.d("PrefDebug", "标签按钮状态变化: " + newValue);
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setAddToCategoryButtonVisible(requireContext(), isChecked);
                return true;
            });
        }

        if (favoritePref != null) {
            favoritePref.setOnPreferenceChangeListener((preference, newValue) -> {
                Log.d("PrefDebug", "收藏按钮状态变化: " + newValue);
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setAddToFavoriteButtonVisible(requireContext(), isChecked);
                return true;
            });
        }

        SwitchPreferenceCompat reciteFabPref = findPreference(Constants.IS_SHOW_RECITE_FAB);
        if (reciteFabPref != null) {
            reciteFabPref.setChecked(SettingsManager.isReciteButtonVisible(requireActivity()));
            reciteFabPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setReciteButtonVisible(requireContext(), isChecked);
                return true;
            });
        }

        SwitchPreferenceCompat shareFabPref = findPreference(Constants.IS_SHOW_SHARE_FAB);
        if (shareFabPref != null) {
            shareFabPref.setChecked(SettingsManager.isShareCardButtonVisible(requireActivity()));
            shareFabPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setShareCardButtonVisible(requireContext(), isChecked);
                return true;
            });
        }

        SwitchPreferenceCompat layoutPref = findPreference(Constants.HOME_POEM_LAYOUT_OPTIMIZED);
        if (layoutPref != null) {
            layoutPref.setChecked(SettingsManager.isHomePoemLayoutOptimized(requireActivity()));
            layoutPref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                SettingsManager.setHomePoemLayoutOptimized(requireContext(), isChecked);
                Toast.makeText(requireContext(), "布局已切换，返回首页生效", Toast.LENGTH_SHORT).show();
                return true;
            });
        }

        EditTextPreference titlePref = findPreference(Constants.NAV_HEADER_TITLE);
        if (titlePref != null) {
            titlePref.setOnPreferenceChangeListener((preference, newValue) -> {
                String newTitle = (String) newValue;
                SettingsManager.setNavHeaderTitle(requireContext(), newTitle);
                updateNavigationHeader(2);
                return true;
            });
        }

        EditTextPreference subtitlePref = findPreference(Constants.NAV_HEADER_SUBTITLE);
        if (subtitlePref != null) {
            subtitlePref.setOnPreferenceChangeListener((preference, newValue) -> {
                String newSubtitle = (String) newValue;
                SettingsManager.setNavHeaderSubtitle(requireContext(), newSubtitle);
                updateNavigationHeader(3);
                return true;
            });
        }

        Preference imagePref = findPreference(Constants.NAV_HEADER_IMAGE);
        imagePref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_IMAGE);
            return true;
        });

        SwitchPreferenceCompat cropModePref = findPreference(Constants.IS_CIRCLE_CROP);
        cropModePref.setChecked(SettingsManager.getNavHeaderImageCropMode(requireActivity()));
        if (cropModePref != null) {
            cropModePref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isChecked = (Boolean) newValue;
                // 更新全局状态
                SettingsManager.setNavHeaderImageCircleCropMode(requireContext(), isChecked);
                updateNavigationHeader(1);
                return true;
            });
        }

        Preference backHomePref = findPreference(Constants.BACK_HOME);
        backHomePref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_HOME);
            return true;
        });

        Preference backPoemDetailPref = findPreference(Constants.BACK_POEM_DETAIL);
        backPoemDetailPref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_POEM_DETAIL);
            return true;
        });

        Preference backFavoritePref = findPreference(Constants.BACK_FAVORITE);
        backFavoritePref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_FAVORITE);
            return true;
        });

        Preference backLibraryPref = findPreference(Constants.BACK_LIBRARY);
        backLibraryPref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_LIBRARY);
            return true;
        });

        Preference backPoetPref = findPreference(Constants.BACK_POET);
        backPoetPref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_POET);
            return true;
        });

        Preference backCategoriesPref = findPreference(Constants.BACK_CATEGORIES);
        backCategoriesPref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_CATEGORIES);
            return true;
        });

        Preference backCategoriesDetailPref = findPreference(Constants.BACK_CATEGORIES_DETAIL);
        backCategoriesDetailPref.setOnPreferenceClickListener(preference -> {
            openGallery(Constants.REQUEST_PICK_BACK_CATEGORIES_DETAIL);
            return true;
        });

        Preference colorPref = findPreference("home_text_color");
        if (colorPref != null) {
            colorPref.setOnPreferenceClickListener(preference -> {
                // 使用ColorPickerDialog选择颜色
                showColorPickerDialog(0);
                return true;
            });
        }

        Preference colorSolarPref = findPreference("home_solar_text_color");
        if (colorSolarPref != null) {
            colorSolarPref.setOnPreferenceClickListener(preference -> {
                showColorPickerDialog(1);
                return true;
            });
        }

        Preference colorPoemPref = findPreference("home_poem_text_color");
        if (colorPoemPref != null) {
            colorPoemPref.setOnPreferenceClickListener(preference -> {
                showColorPickerDialog(2);
                return true;
            });
        }

        Preference toolBarColorPref = findPreference("toolbar_color");
        if (toolBarColorPref != null) {
            toolBarColorPref.setOnPreferenceClickListener(preference -> {
                ColorPickerUtil.showColorPickerDialog(requireContext(), SettingsManager.getToolbarColor(requireContext()), new ColorPickerUtil.ColorPickerListener() {
                    @Override
                    public void onColorSelected(String colorHex) {
                        SettingsManager.setToolbarColor(requireContext(), colorHex);
                        String statusBarColor = ColorPickerUtil.generateVariantColor(colorHex, 0.8f);
                        SettingsManager.setStatusBarColor(requireContext(), statusBarColor);
                        Toast.makeText(requireContext(), "设置成功，重启生效！", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCancel() {

                    }
                });
                return true;
            });
        }
    }

    private void updateNavigationHeader(int type) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateNavigationHeader(type);
        }
    }

    // 直接打开相册
    private void openGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    /**
     * 显示颜色选择对话框,type为 1 时更新日期颜色，为 2 时更新诗词颜色
     * @param type
     */
    private void showColorPickerDialog(Integer type) {
        // 获取当前颜色
        String currentColor;
        if (type != null && type == 1) {
            currentColor = SettingsManager.getHomeSolarTextColor(requireContext());
        } else if(type != null && type == 2) {
            currentColor = SettingsManager.getHomePoemTextColor(requireContext());
        } else {
            currentColor = SettingsManager.getHomeTextColor(requireContext());
        }

        int initialColor = Color.parseColor(currentColor);

        // 解析初始颜色
        int red = Color.red(initialColor);
        int green = Color.green(initialColor);
        int blue = Color.blue(initialColor);

        // 创建对话框
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_color_picker, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        // 初始化视图
        GridView gridColors = dialogView.findViewById(R.id.grid_colors);
        View colorPreview = dialogView.findViewById(R.id.color_preview);
        SeekBar seekRed = dialogView.findViewById(R.id.seek_red);
        SeekBar seekGreen = dialogView.findViewById(R.id.seek_green);
        SeekBar seekBlue = dialogView.findViewById(R.id.seek_blue);
        TextView tvRed = dialogView.findViewById(R.id.tv_red);
        TextView tvGreen = dialogView.findViewById(R.id.tv_green);
        TextView tvBlue = dialogView.findViewById(R.id.tv_blue);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm);

        // 设置初始值
        colorPreview.setBackgroundColor(initialColor);
        seekRed.setProgress(red);
        seekGreen.setProgress(green);
        seekBlue.setProgress(blue);
        tvRed.setText(String.valueOf(red));
        tvGreen.setText(String.valueOf(green));
        tvBlue.setText(String.valueOf(blue));

//        // 预设颜色
//        final int[] presetColors = {
//                Color.BLACK, Color.WHITE, Color.RED, Color.GREEN,
//                Color.BLUE, Color.YELLOW, Color.CYAN, Color.MAGENTA,
//                Color.GRAY, Color.DKGRAY, Color.LTGRAY, 0xFFF44336,
//                0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5
//        };

        // 预设颜色
        final int[] presetColors = {
                Color.BLACK,      // 墨黑 #000000
                Color.WHITE,      // 雪白 #FFFFFF
                Color.RED,        // 朱砂 #FF0000
                Color.GREEN,      // 碧绿 #00FF00
                Color.BLUE,       // 靛蓝 #0000FF
                Color.YELLOW,     // 明黄 #FFFF00
                Color.CYAN,       // 天青 #00FFFF
                Color.MAGENTA,    // 胭脂 #FF00FF
                Color.GRAY,       // 烟灰 #808080
                Color.DKGRAY,     // 玄青 #A9A9A9
                Color.LTGRAY,     // 月白 #D3D3D3
                0xFFF44336,       // 枫叶红
                0xFFE91E63,       // 牡丹粉
                0xFF9C27B0,       // 紫罗兰
                0xFF673AB7,       // 青莲
                0xFF3F51B5,       // 宝蓝

                0xFF795548,       // 檀木棕 (古朴木质色调)
                0xFF8D6E63,       // 秋香色 (传统中国画常用色)
                0xFF5D4037,       // 黛螺青 (深青绿色)
                0xFFBCAAA4,       // 藕荷色 (浅灰紫色)

                0xFF4E342E,       // 茶褐色
                0xFFA1887F,       // 淡赭石
                0xFF6D4C41,       // 沉香色
                0xFF3E2723        // 乌金黑
        };

        gridColors.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return presetColors.length;
            }

            @Override
            public Object getItem(int position) {
                return presetColors[position];
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            //            @Override
//            public View getView(int position, View convertView, ViewGroup parent) {
//                View view = convertView;
//                if (view == null) {
//                    view = new View(parent.getContext());
//                    view.setLayoutParams(new GridView.LayoutParams(80, 80));
//                    view.setBackgroundResource(R.drawable.color_item_bg);
//                }
//                view.setBackgroundColor(presetColors[position]);
//                return view;
//            }
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = convertView;
                if (view == null) {
                    view = new View(parent.getContext());
                    // 动态计算宽度使每行填满
                    int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;
                    int spacing = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());
                    int itemSize = (screenWidth - spacing * 5) / 6;
                    view.setLayoutParams(new GridView.LayoutParams(itemSize, itemSize));
                }
                view.setBackgroundColor(presetColors[position]);
                return view;
            }
        });

        // 预设颜色点击事件
        gridColors.setOnItemClickListener((parent, view, position, id) -> {
            int selectedColor = presetColors[position];
            colorPreview.setBackgroundColor(selectedColor);
            seekRed.setProgress(Color.red(selectedColor));
            seekGreen.setProgress(Color.green(selectedColor));
            seekBlue.setProgress(Color.blue(selectedColor));
            tvRed.setText(String.valueOf(Color.red(selectedColor)));
            tvGreen.setText(String.valueOf(Color.green(selectedColor)));
            tvBlue.setText(String.valueOf(Color.blue(selectedColor)));
        });

        // SeekBar 变化监听
        SeekBar.OnSeekBarChangeListener seekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int color = Color.argb(255, seekRed.getProgress(), seekGreen.getProgress(), seekBlue.getProgress());
                colorPreview.setBackgroundColor(color);
                tvRed.setText(String.valueOf(seekRed.getProgress()));
                tvGreen.setText(String.valueOf(seekGreen.getProgress()));
                tvBlue.setText(String.valueOf(seekBlue.getProgress()));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekRed.setOnSeekBarChangeListener(seekBarChangeListener);
        seekGreen.setOnSeekBarChangeListener(seekBarChangeListener);
        seekBlue.setOnSeekBarChangeListener(seekBarChangeListener);

        // 按钮事件
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            int selectedColor = Color.argb(255, seekRed.getProgress(), seekGreen.getProgress(), seekBlue.getProgress());
            String colorHex = String.format("#%06X", (0xFFFFFF & selectedColor));

            if (type != null && type == 1) {
                SettingsManager.setHomeSolarTextColor(requireContext(), colorHex);
            } else if (type != null && type == 2){
                SettingsManager.setHomePoemTextColor(requireContext(), colorHex);
            } else {
                SettingsManager.setHomeTextColor(requireContext(), colorHex);
            }

            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateHomeTextColor(type);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Uri selectedImageUri = data.getData();
        handleImageSelection(requestCode, selectedImageUri);
    }

    private void handleImageSelection(int requestCode, Uri uri) {
        // 获取持久化权限（适配 Android 10+）
        try {
            requireContext().getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (SecurityException e) {
            Log.e("Permission", "URI权限获取失败: " + e.getMessage());
        }

        // 根据请求码保存并更新对应UI
        switch (requestCode) {
            case Constants.REQUEST_PICK_IMAGE:
                saveImageUri(uri, requestCode);
                updateNavigationHeader(1); // 更新导航头
                break;

            case Constants.REQUEST_PICK_BACK_HOME:
            case Constants.REQUEST_PICK_BACK_POEM_DETAIL:
            case Constants.REQUEST_PICK_BACK_FAVORITE:
            case Constants.REQUEST_PICK_BACK_LIBRARY:
            case Constants.REQUEST_PICK_BACK_POET:
            case Constants.REQUEST_PICK_BACK_CATEGORIES:
            case Constants.REQUEST_PICK_BACK_CATEGORIES_DETAIL:
                saveImageUri(uri, requestCode);
                break;

            default:
                Log.w("OptionsFragment", "未知请求码: " + requestCode);
        }
    }


    // 保存 Uri 到 SharedPreferences
    private void saveImageUri(Uri uri, int requestCode) {
        switch (requestCode) {
            case Constants.REQUEST_PICK_IMAGE:
                SettingsManager.setNavHeaderImageUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_HOME:
                SettingsManager.setBackHomeUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_POEM_DETAIL:
                SettingsManager.setBackPoemDetailUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_FAVORITE:
                SettingsManager.setBackFavoriteUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_LIBRARY:
                SettingsManager.setBackLibraryUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_POET:
                SettingsManager.setBackPoetUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_CATEGORIES:
                SettingsManager.setBackCategoriesUri(requireContext(), uri.toString());
                return;
            case Constants.REQUEST_PICK_BACK_CATEGORIES_DETAIL:
                SettingsManager.setBackCategoriesDetailUri(requireContext(), uri.toString());
                return;
            default:
                throw new IllegalArgumentException("Invalid requestCode: " + requestCode);
        }
    }
}
