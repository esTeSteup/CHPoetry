package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.appcompat.app.AlertDialog;

import com.xiaoyaozhu.chpoetry.R;

// 颜色选择器工具类
public class ColorPickerUtil {

    public interface ColorPickerListener {
        void onColorSelected(String colorHex);
        void onCancel();
    }

    // 预设颜色数组
    private static final int[] PRESET_COLORS = {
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
            0xFF795548,       // 檀木棕
            0xFF8D6E63,       // 秋香色
            0xFF5D4037,       // 黛螺青
            0xFFBCAAA4,       // 藕荷色
            0xFF4E342E,       // 茶褐色
            0xFFA1887F,       // 淡赭石
            0xFF6D4C41,       // 沉香色
            0xFF3E2723        // 乌金黑
    };

    /**
     * 显示颜色选择对话框
     * @param context 上下文
     * @param currentColor 当前颜色值（支持格式：#RRGGBB、#AARRGGBB、颜色名称等）
     * @param listener 颜色选择监听器
     */
    public static void showColorPickerDialog(Context context, String currentColor, ColorPickerListener listener) {
        showColorPickerDialog(context, currentColor, "选择颜色", "确认", "取消", listener);
    }

    /**
     * 显示颜色选择对话框（自定义标题和按钮文字）
     * @param context 上下文
     * @param currentColor 当前颜色值
     * @param title 对话框标题
     * @param confirmText 确认按钮文字
     * @param cancelText 取消按钮文字
     * @param listener 颜色选择监听器
     */
    public static void showColorPickerDialog(Context context, String currentColor,
                                             String title, String confirmText, String cancelText,
                                             ColorPickerListener listener) {
        try {
            // 解析初始颜色
            int initialColor = Color.parseColor(currentColor);
            showColorPickerDialog(context, initialColor, title, confirmText, cancelText, listener);
        } catch (IllegalArgumentException e) {
            // 如果颜色格式错误，使用默认颜色
            showColorPickerDialog(context, Color.BLACK, title, confirmText, cancelText, listener);
        }
    }

    /**
     * 显示颜色选择对话框（使用颜色整数值）
     * @param context 上下文
     * @param currentColor 当前颜色整数值
     * @param listener 颜色选择监听器
     */
    public static void showColorPickerDialog(Context context, int currentColor, ColorPickerListener listener) {
        showColorPickerDialog(context, currentColor, "选择颜色", "确认", "取消", listener);
    }

    /**
     * 显示颜色选择对话框（完整参数）
     * @param context 上下文
     * @param currentColor 当前颜色整数值
     * @param title 对话框标题
     * @param confirmText 确认按钮文字
     * @param cancelText 取消按钮文字
     * @param listener 颜色选择监听器
     */
    public static void showColorPickerDialog(Context context, int currentColor,
                                             String title, String confirmText, String cancelText,
                                             ColorPickerListener listener) {
        // 创建对话框
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_color_picker, null);
        builder.setView(dialogView);

        if (title != null) {
            builder.setTitle(title);
        }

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

        // 设置按钮文字
        if (confirmText != null) {
            btnConfirm.setText(confirmText);
        }
        if (cancelText != null) {
            btnCancel.setText(cancelText);
        }

        // 解析初始颜色
        int red = Color.red(currentColor);
        int green = Color.green(currentColor);
        int blue = Color.blue(currentColor);

        // 设置初始值
        colorPreview.setBackgroundColor(currentColor);
        seekRed.setProgress(red);
        seekGreen.setProgress(green);
        seekBlue.setProgress(blue);
        tvRed.setText(String.valueOf(red));
        tvGreen.setText(String.valueOf(green));
        tvBlue.setText(String.valueOf(blue));

        // 设置预设颜色网格
        setupColorGrid(context, gridColors, colorPreview, seekRed, seekGreen, seekBlue, tvRed, tvGreen, tvBlue);

        // SeekBar 变化监听
        setupSeekBarListeners(seekRed, seekGreen, seekBlue, colorPreview, tvRed, tvGreen, tvBlue);

        // 按钮事件
        setupButtonListeners(dialog, btnCancel, btnConfirm, seekRed, seekGreen, seekBlue, listener);

        dialog.show();
    }

    /**
     * 设置预设颜色网格
     */
    private static void setupColorGrid(Context context, GridView gridColors, View colorPreview,
                                       SeekBar seekRed, SeekBar seekGreen, SeekBar seekBlue,
                                       TextView tvRed, TextView tvGreen, TextView tvBlue) {
        gridColors.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return PRESET_COLORS.length;
            }

            @Override
            public Object getItem(int position) {
                return PRESET_COLORS[position];
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = convertView;
                if (view == null) {
                    view = new View(parent.getContext());
                    // 动态计算宽度使每行填满
                    int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;
                    int spacing = (int) TypedValue.applyDimension(
                            TypedValue.COMPLEX_UNIT_DIP,
                            8,
                            context.getResources().getDisplayMetrics()
                    );
                    int itemSize = (screenWidth - spacing * 5) / 6;
                    view.setLayoutParams(new GridView.LayoutParams(itemSize, itemSize));

                    // 添加边框以便区分颜色
                    view.setPadding(2, 2, 2, 2);
                }
                view.setBackgroundColor(PRESET_COLORS[position]);
                return view;
            }
        });

        // 预设颜色点击事件
        gridColors.setOnItemClickListener((parent, view, position, id) -> {
            int selectedColor = PRESET_COLORS[position];
            updateColorSelection(selectedColor, colorPreview, seekRed, seekGreen, seekBlue, tvRed, tvGreen, tvBlue);
        });
    }

    /**
     * 设置SeekBar监听器
     */
    private static void setupSeekBarListeners(SeekBar seekRed, SeekBar seekGreen, SeekBar seekBlue,
                                              View colorPreview, TextView tvRed, TextView tvGreen, TextView tvBlue) {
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
    }

    /**
     * 设置按钮监听器
     */
    private static void setupButtonListeners(AlertDialog dialog, Button btnCancel, Button btnConfirm,
                                             SeekBar seekRed, SeekBar seekGreen, SeekBar seekBlue,
                                             ColorPickerListener listener) {
        if (btnCancel == null || btnConfirm == null) {
            return;
        }

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            if (listener != null) {
                listener.onCancel();
            }
        });

        btnConfirm.setOnClickListener(v -> {
            int selectedColor = Color.argb(255, seekRed.getProgress(), seekGreen.getProgress(), seekBlue.getProgress());
            String colorHex = String.format("#%06X", (0xFFFFFF & selectedColor));
            dialog.dismiss();
            if (listener != null) {
                listener.onColorSelected(colorHex);
            }
        });
    }

    /**
     * 更新颜色选择
     */
    private static void updateColorSelection(int color, View colorPreview, SeekBar seekRed,
                                             SeekBar seekGreen, SeekBar seekBlue,
                                             TextView tvRed, TextView tvGreen, TextView tvBlue) {
        colorPreview.setBackgroundColor(color);
        seekRed.setProgress(Color.red(color));
        seekGreen.setProgress(Color.green(color));
        seekBlue.setProgress(Color.blue(color));
        tvRed.setText(String.valueOf(Color.red(color)));
        tvGreen.setText(String.valueOf(Color.green(color)));
        tvBlue.setText(String.valueOf(Color.blue(color)));
    }

    /**
     * 获取预设颜色数组
     */
    public static int[] getPresetColors() {
        return PRESET_COLORS.clone();
    }

    /**
     * 获取预设颜色的十六进制字符串数组
     */
    public static String[] getPresetColorHexStrings() {
        String[] hexStrings = new String[PRESET_COLORS.length];
        for (int i = 0; i < PRESET_COLORS.length; i++) {
            hexStrings[i] = String.format("#%06X", (0xFFFFFF & PRESET_COLORS[i]));
        }
        return hexStrings;
    }

    /**
     * 从颜色生成变体（辅助方法）
     */
    public static int generateVariantColor(@ColorInt int color, float darkenFactor) {
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(color, hsv);
        hsv[2] *= darkenFactor; // 调整亮度
        return android.graphics.Color.HSVToColor(hsv);
    }

    /**
     * 从颜色生成变体（辅助方法）- 十六进制字符串版本
     * @param colorHex 十六进制颜色字符串，格式如 "#RRGGBB" 或 "#AARRGGBB"
     * @param darkenFactor 亮度调整因子：小于1变暗，大于1变亮
     * @return 十六进制颜色字符串，格式为 "#AARRGGBB"
     */
    public static String generateVariantColor(String colorHex, float darkenFactor) {
        try {
            // 将十六进制字符串转换为颜色整数
            @ColorInt int color = Color.parseColor(colorHex);
            // 使用原有的HSV调整方法
            float[] hsv = new float[3];
            android.graphics.Color.colorToHSV(color, hsv);
            hsv[2] *= darkenFactor; // 调整亮度
            // 转换回颜色整数
            @ColorInt int variantColor = android.graphics.Color.HSVToColor(hsv);
            // 将颜色整数转换回十六进制字符串
            return String.format("#%08X", variantColor);
        } catch (IllegalArgumentException e) {
            return colorHex; // 或者抛出异常：throw new IllegalArgumentException("Invalid color hex format");
        }
    }

    /**
     * 从颜色生成变体（辅助方法）- 带透明度支持的十六进制字符串版本
     * @param colorHex 十六进制颜色字符串，格式如 "#RRGGBB" 或 "#AARRGGBB"
     * @param darkenFactor 亮度调整因子：小于1变暗，大于1变亮
     * @param preserveAlpha 是否保留原始透明度
     * @return 十六进制颜色字符串，格式为 "#AARRGGBB"
     */
    public static String generateVariantColor(String colorHex, float darkenFactor, boolean preserveAlpha) {
        try {
            // 将十六进制字符串转换为颜色整数
            @ColorInt int color = Color.parseColor(colorHex);

            if (preserveAlpha) {
                // 提取Alpha通道
                int alpha = Color.alpha(color);

                // 使用原有的HSV调整方法（只调整RGB，保持Alpha不变）
                float[] hsv = new float[3];
                android.graphics.Color.colorToHSV(color, hsv);
                hsv[2] *= darkenFactor; // 调整亮度

                // 转换回颜色整数并重新设置Alpha通道
                @ColorInt int variantColor = android.graphics.Color.HSVToColor(hsv);
                variantColor = (alpha << 24) | (variantColor & 0x00FFFFFF);

                // 将颜色整数转换回十六进制字符串
                return String.format("#%08X", variantColor);
            } else {
                return generateVariantColor(colorHex, darkenFactor);
            }

        } catch (IllegalArgumentException e) {
            return colorHex;
        }
    }

    /**
     * 从颜色生成变体（辅助方法）- 支持多种输出格式
     * @param colorHex 十六进制颜色字符串，格式如 "#RRGGBB" 或 "#AARRGGBB"
     * @param darkenFactor 亮度调整因子：小于1变暗，大于1变亮
     * @param outputFormat 输出格式：0-带Alpha("#AARRGGBB"), 1-不带Alpha("#RRGGBB")
     * @return 十六进制颜色字符串
     */
    public static String generateVariantColor(String colorHex, float darkenFactor, int outputFormat) {
        try {
            // 将十六进制字符串转换为颜色整数
            @ColorInt int color = Color.parseColor(colorHex);

            // 使用原有的HSV调整方法
            float[] hsv = new float[3];
            android.graphics.Color.colorToHSV(color, hsv);
            hsv[2] *= darkenFactor; // 调整亮度

            // 转换回颜色整数
            @ColorInt int variantColor = android.graphics.Color.HSVToColor(hsv);

            // 根据输出格式返回不同的字符串
            switch (outputFormat) {
                case 0: // 带Alpha通道
                    return String.format("#%08X", variantColor);
                case 1: // 不带Alpha通道
                    return String.format("#%06X", variantColor & 0x00FFFFFF);
                default:
                    return String.format("#%08X", variantColor);
            }

        } catch (IllegalArgumentException e) {
            return colorHex;
        }
    }

    /**
     * 检查颜色是否适合作为文字颜色（对比度检查）
     */
    public static boolean isColorSuitableForText(@ColorInt int backgroundColor, @ColorInt int textColor) {
        // 简单的对比度检查
        double contrast = calculateContrastRatio(backgroundColor, textColor);
        return contrast > 4.5; // WCAG AA 标准
    }

    private static double calculateContrastRatio(@ColorInt int color1, @ColorInt int color2) {
        double luminance1 = calculateLuminance(color1);
        double luminance2 = calculateLuminance(color2);
        return (Math.max(luminance1, luminance2) + 0.05) / (Math.min(luminance1, luminance2) + 0.05);
    }

    private static double calculateLuminance(@ColorInt int color) {
        double r = android.graphics.Color.red(color) / 255.0;
        double g = android.graphics.Color.green(color) / 255.0;
        double b = android.graphics.Color.blue(color) / 255.0;

        r = r <= 0.03928 ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
        g = g <= 0.03928 ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
        b = b <= 0.03928 ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);

        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }
}