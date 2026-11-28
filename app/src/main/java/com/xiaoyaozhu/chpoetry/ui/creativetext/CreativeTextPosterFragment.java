package com.xiaoyaozhu.chpoetry.ui.creativetext;

import static android.app.Activity.RESULT_OK;
import static android.content.pm.PackageManager.PERMISSION_GRANTED;
import android.Manifest;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Environment;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.text.InputType;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.database.TextStorageHelper;
import com.xiaoyaozhu.chpoetry.model.SavedTextItem;
import com.xiaoyaozhu.chpoetry.ui.VerticalTextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import com.xiaoyaozhu.chpoetry.utils.ColorPickerUtil;
import com.yalantis.ucrop.UCrop;

public class CreativeTextPosterFragment extends Fragment {
    private static final int REQUEST_PICK_IMAGE = 101;
    private static final int REQUEST_WRITE_EXTERNAL = 102;
    private int currentTextColor;

    private EditText etContent;
    private ImageView ivBackground;
    private Bitmap finalPosterBitmap;
    private Uri backgroundUri;
    private static final int FONT_SERIF = 1;
    private static final int FONT_SANS = 2;
    private static final int FONT_MONO = 3;
    private static final int FONT_XIALU = 4;
    // 记录当前字体类型
    private int mCurrentFontType = FONT_XIALU; // 默认霞鹭文楷
    private static final int ORIENTATION_HORIZONTAL = 0;
    private static final int ORIENTATION_VERTICAL = 1;
    private static final int ALIGN_LEFT = 0;
    private static final int ALIGN_CENTER = 1;
    private static final int ALIGN_RIGHT = 2;
    private int mCurrentOrientation = ORIENTATION_HORIZONTAL;
    private int mCurrentAlignment = ALIGN_CENTER;
    private VerticalTextView verticalTextView;
    private boolean isVerticalMode = false;
    private float currentTextSize = 20f; // 默认字体大小
    private static final String[] FONT_NAMES = {"衬线体", "无衬线体", "等宽体", "霞鹭文楷"};
    private static final int[] FONT_TYPES = {FONT_SERIF, FONT_SANS, FONT_MONO, FONT_XIALU};
    private int currentBackgroundColor = Color.WHITE;
    private HorizontalScrollView scrollView;
    
    // 当前加载的文本项（用于覆盖保存）
    private SavedTextItem currentLoadedItem = null;
    
    // 文字特效相关变量
    private boolean hasShadow = false;
    private boolean hasOutline = false;
    private boolean hasGlow = false;
    private boolean hasUnderline = false;
    private boolean hasStrikeThrough = false;
    private int shadowColor = Color.GRAY;
    private int outlineColor = Color.BLACK;
    private int glowColor = Color.YELLOW;
    

    
    // 模板相关
    private static class Template {
        String name;
        String content;
        int textColor;
        int fontSize;
        int fontType;
        int backgroundColor;
        
        Template(String name, String content, int textColor, int fontSize, 
                 int fontType, int backgroundColor) {
            this.name = name;
            this.content = content;
            this.textColor = textColor;
            this.fontSize = fontSize;
            this.fontType = fontType;
            this.backgroundColor = backgroundColor;
        }
    }
    
    private java.util.List<Template> templates = new java.util.ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_creative_text_poster, container, false);

        etContent = root.findViewById(R.id.et_content);
        ivBackground = root.findViewById(R.id.iv_background);

        scrollView = root.findViewById(R.id.horizontal_scroll_view);
        verticalTextView = root.findViewById(R.id.vertical_text_view);

        setupToolbar(root);
        setupTextWatcher();
        initializeState();
        initializeTemplates();
        
        return root;
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // 在View创建完成后处理Bundle参数
        handleIncomingArguments();
    }

    private void setupToolbar(View root) {
        BottomAppBar bottomAppBar = root.findViewById(R.id.bottom_app_bar);
        bottomAppBar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_font) {
                showFontDialog();
                return true;
            } else if (id == R.id.menu_bg_color) {
                showColorPicker();
                return true;
            } else if (id == R.id.menu_bg_image) {
                pickImageFromGallery();
                return true;
            } else if (id == R.id.menu_export_image) {
                exportAsImage();
                return true;
            } else if (id == R.id.menu_export_text) {
                exportAsText();
                return true;
            } else if (id == R.id.menu_save) {
                saveCurrentContent();
                return true;
            } else if (id == R.id.menu_storage) {
                showStorageManagement();
                return true;
            } else if (id == R.id.menu_templates) {
                showTemplatesDialog();
                return true;
            } else if (id == R.id.menu_share) {
                sharePoster();
                return true;
            }
            return false;
        });
    }

    // 文字样式对话框
    private void showFontDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_text_style, null);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("确定", null)
                .create();

        // 获取控件
        Spinner spFont = dialogView.findViewById(R.id.sp_font);
        SeekBar sbSize = dialogView.findViewById(R.id.sb_size);
        Button btnTextColor = dialogView.findViewById(R.id.btn_text_color);
        CheckBox cbBold = dialogView.findViewById(R.id.cb_bold);
        CheckBox cbItalic = dialogView.findViewById(R.id.cb_italic);
        RadioGroup rgOrientation = dialogView.findViewById(R.id.rg_orientation);
        RadioGroup rgAlignment = dialogView.findViewById(R.id.rg_alignment);
        
        // 文字特效控件
        Button btnShadow = dialogView.findViewById(R.id.btn_shadow);
        Button btnOutline = dialogView.findViewById(R.id.btn_outline);
        Button btnGlow = dialogView.findViewById(R.id.btn_glow);
        CheckBox cbUnderline = dialogView.findViewById(R.id.cb_underline);
        CheckBox cbStrikeThrough = dialogView.findViewById(R.id.cb_strike_through);

        // 初始化当前文字颜色
        currentTextColor = etContent.getCurrentTextColor();
        btnTextColor.setBackgroundTintList(ColorStateList.valueOf(currentTextColor));

        // 初始化字体类型
        Typeface currentTypeface = etContent.getTypeface();

        // 初始化字体下拉框
        ArrayAdapter<String> fontAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                FONT_NAMES);
        fontAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFont.setAdapter(fontAdapter);

        // 设置当前选中的字体
        for (int i = 0; i < FONT_TYPES.length; i++) {
            if (FONT_TYPES[i] == mCurrentFontType) {
                spFont.setSelection(i);
                break;
            }
        }

        // 初始化字号
        sbSize.setProgress((int) currentTextSize);

        // 初始化加粗/斜体状态
        if (currentTypeface != null) {
            int style = currentTypeface.getStyle();
            cbBold.setChecked((style & Typeface.BOLD) == Typeface.BOLD);
            cbItalic.setChecked((style & Typeface.ITALIC) == Typeface.ITALIC);
        }

        // 初始化方向
        rgOrientation.check(mCurrentOrientation == ORIENTATION_HORIZONTAL ?
                R.id.rb_horizontal : R.id.rb_vertical);

        // 初始化对齐方式
        switch (mCurrentAlignment) {
            case ALIGN_LEFT: rgAlignment.check(R.id.rb_left); break;
            case ALIGN_CENTER: rgAlignment.check(R.id.rb_center); break;
            case ALIGN_RIGHT: rgAlignment.check(R.id.rb_right); break;
        }
        
        // 初始化文字特效状态
        cbUnderline.setChecked(hasUnderline);
        cbStrikeThrough.setChecked(hasStrikeThrough);
        updateEffectButtonStates(btnShadow, btnOutline, btnGlow);

        rgOrientation.setOnCheckedChangeListener((group, checkedId) -> {
            mCurrentOrientation = checkedId == R.id.rb_horizontal ?
                    ORIENTATION_HORIZONTAL : ORIENTATION_VERTICAL;
            isVerticalMode = mCurrentOrientation == ORIENTATION_VERTICAL;

            if (isVerticalMode) {
                // 从横向切换到竖向：同步当前文本
                String currentText = etContent.getText().toString();
                verticalTextView.setText(currentText);
                scrollView.setVisibility(View.VISIBLE);
                etContent.setVisibility(View.GONE);

                // 强制重新测量
                verticalTextView.post(() -> {
                    verticalTextView.measure(
                            View.MeasureSpec.makeMeasureSpec(scrollView.getWidth(), View.MeasureSpec.AT_MOST),
                            View.MeasureSpec.makeMeasureSpec(scrollView.getHeight(), View.MeasureSpec.EXACTLY)
                    );
                    scrollView.fullScroll(View.FOCUS_RIGHT);
                });
            } else {
                // 从竖向切换到横向：同步当前文本
                if (verticalTextView != null) {
                    String currentText = verticalTextView.getText();
                    etContent.setText(currentText);
                    etContent.setSelection(Math.min(etContent.getText().length(), currentText.length()));
                }
                scrollView.setVisibility(View.GONE);
                etContent.setVisibility(View.VISIBLE);
            }
        });

        // 颜色选择
        btnTextColor.setOnClickListener(v -> {
            ColorPickerUtil.showColorPickerDialog(requireContext(), currentTextColor, new ColorPickerUtil.ColorPickerListener() {
                @Override
                public void onColorSelected(String colorHex) {
                    int color = Color.parseColor(colorHex);
                    btnTextColor.setBackgroundTintList(ColorStateList.valueOf(color));
                    currentTextColor = color;
                    etContent.setTextColor(currentTextColor);
                    if (isVerticalMode) {
                        verticalTextView.setTextColor(currentTextColor);
                    }
                }

                @Override
                public void onCancel() {
                    return;
                }
            });
        });
        
        // 特效按钮点击事件
        btnShadow.setOnClickListener(v -> {
            hasShadow = !hasShadow;
            updateEffectButtonStates(btnShadow, btnOutline, btnGlow);
        });
        
        btnOutline.setOnClickListener(v -> {
            hasOutline = !hasOutline;
            updateEffectButtonStates(btnShadow, btnOutline, btnGlow);
        });
        
        btnGlow.setOnClickListener(v -> {
            hasGlow = !hasGlow;
            updateEffectButtonStates(btnShadow, btnOutline, btnGlow);
        });

        // 确定按钮
        dialog.setOnShowListener(d -> {
            Button btnOk = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnOk.setOnClickListener(v -> {
                // 应用字体
                int selectedPosition = spFont.getSelectedItemPosition();
                mCurrentFontType = FONT_TYPES[selectedPosition];

                Typeface typeface = Typeface.DEFAULT;
                switch (mCurrentFontType) {
                    case FONT_SERIF:
                        typeface = Typeface.SERIF;
                        break;
                    case FONT_SANS:
                        typeface = Typeface.SANS_SERIF;
                        break;
                    case FONT_MONO:
                        typeface = Typeface.MONOSPACE;
                        break;
                    case FONT_XIALU:
                        typeface = ResourcesCompat.getFont(requireContext(), R.font.xialuwenkai);
                        break;
                    case FONT_BOLD:
                        typeface = Typeface.DEFAULT_BOLD;
                        break;
                    default:
                        typeface = Typeface.DEFAULT;
                        break;
                }

                // 应用字号
                float textSize = sbSize.getProgress();

                // 应用样式（加粗/斜体）
                int style = Typeface.NORMAL;
                if (cbBold.isChecked() && cbItalic.isChecked()) {
                    style = Typeface.BOLD_ITALIC;
                } else if (cbBold.isChecked()) {
                    style = Typeface.BOLD;
                } else if (cbItalic.isChecked()) {
                    style = Typeface.ITALIC;
                }

                // 处理方向
                mCurrentOrientation = rgOrientation.getCheckedRadioButtonId() == R.id.rb_horizontal ?
                        ORIENTATION_HORIZONTAL : ORIENTATION_VERTICAL;

                // 处理对齐方式
                int checkedAlignId = rgAlignment.getCheckedRadioButtonId();
                if (checkedAlignId == R.id.rb_left) {
                    mCurrentAlignment = ALIGN_LEFT;
                } else if (checkedAlignId == R.id.rb_center) {
                    mCurrentAlignment = ALIGN_CENTER;
                } else if (checkedAlignId == R.id.rb_right) {
                    mCurrentAlignment = ALIGN_RIGHT;
                }
                
                // 处理文字特效
                hasUnderline = cbUnderline.isChecked();
                hasStrikeThrough = cbStrikeThrough.isChecked();

                // 关键修复：在应用样式前，确保获取最新的文本内容
                syncTextBeforeApplyStyle();
                
                // 设置最终样式
                applyTextStyle(typeface, style, textSize);
                applyTextEffects();

                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void applyTextStyle(Typeface typeface, int style, float textSize) {
        currentTextSize = textSize;
        
        // 关键：在应用样式前确保获取最新文本
        String currentText = getCurrentText();
        
        if (isVerticalMode) {
            // 使用VerticalTextView
            verticalTextView.setTypeface(Typeface.create(typeface, style));
            verticalTextView.setTextSize(textSize);
            verticalTextView.setTextColor(currentTextColor);
            verticalTextView.setAlignment(mCurrentAlignment);
            verticalTextView.setText(currentText); // 使用同步后的文本
            verticalTextView.setLineSpacing(1.5f); // 调整行间距
            verticalTextView.setColumnSpacing(2.0f); // 调整列间距
            verticalTextView.setVisibility(View.VISIBLE);
            etContent.setVisibility(View.GONE);
            
            // 确保竖向模式下的对齐方式正确应用
            updateVerticalTextAlignment();
        } else {
            // 使用普通EditText
            etContent.setTypeface(Typeface.create(typeface, style));
            etContent.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
            etContent.setTextColor(currentTextColor);
            etContent.setText(currentText); // 确保文本一致
            etContent.setVisibility(View.VISIBLE);
            verticalTextView.setVisibility(View.GONE);

            // 应用对齐方式
            updateHorizontalTextAlignment();
        }
    }
    
    // 更新竖向文本对齐方式
    private void updateVerticalTextAlignment() {
        if (verticalTextView != null) {
            verticalTextView.setAlignment(mCurrentAlignment);
        }
    }
    
    // 更新横向文本对齐方式
    private void updateHorizontalTextAlignment() {
        switch (mCurrentAlignment) {
            case ALIGN_LEFT:
                etContent.setGravity(Gravity.START | Gravity.TOP);
                break;
            case ALIGN_CENTER:
                etContent.setGravity(Gravity.CENTER);
                break;
            case ALIGN_RIGHT:
                etContent.setGravity(Gravity.END | Gravity.TOP);
                break;
        }
    }
    
    // 获取当前最新文本的统一方法
    private String getCurrentText() {
        if (isVerticalMode && verticalTextView != null) {
            // 竖向模式优先使用VerticalTextView的内容
            return verticalTextView.getText();
        } else {
            // 横向模式使用EditText的内容
            return etContent.getText().toString();
        }
    }

    // 修改背景颜色选择方法
    private void showColorPicker() {
        // 获取当前背景颜色
        int initialColor = currentBackgroundColor;

        // 如果当前是图片背景，使用默认白色
        if (backgroundUri != null) {
            initialColor = Color.WHITE;
        } else if (ivBackground.getDrawable() instanceof ColorDrawable) {
            // 如果当前是纯色背景，获取颜色值
            ColorDrawable colorDrawable = (ColorDrawable) ivBackground.getDrawable();
            initialColor = colorDrawable.getColor();
        }

        // 更新当前背景颜色
        currentBackgroundColor = initialColor;

        ColorPickerUtil.showColorPickerDialog(requireContext(), currentBackgroundColor, new ColorPickerUtil.ColorPickerListener() {
            @Override
            public void onColorSelected(String colorHex) {
                int color = Color.parseColor(colorHex);
                // 更新背景颜色
                ivBackground.setImageDrawable(new ColorDrawable(color));
                backgroundUri = null;  // 清除图片背景
                currentBackgroundColor = color;  // 保存当前颜色
            }

            @Override
            public void onCancel() {
                return;
            }
        });
    }

    // 选择背景图片
    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_PICK_IMAGE) {
                Uri sourceUri = data.getData();
                if (sourceUri != null) {
                    // 立即启动裁剪，不返回UI
                    startCropActivity(sourceUri);
                }
            } else if (requestCode == UCrop.REQUEST_CROP) {
                handleCropResult(data);
            }
        } else if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }
    }

    private void startCropActivity(Uri sourceUri) {
        try {
            // 创建临时文件
            File tempFile = File.createTempFile(
                    "ucrop_" + System.currentTimeMillis(),
                    ".jpg",
                    requireContext().getCacheDir()
            );

            // 使用FileProvider解决Android 7+权限问题
            Uri destinationUri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    tempFile
            );

            // 配置UCrop
            UCrop.of(sourceUri, destinationUri)
                    .withOptions(getCropOptions())
                    .start(requireActivity(), this);

        } catch (IOException e) {
            Toast.makeText(requireContext(), "无法创建临时文件", Toast.LENGTH_SHORT).show();
        }
    }

    private UCrop.Options getCropOptions() {
        UCrop.Options options = new UCrop.Options();
        options.setToolbarColor(ContextCompat.getColor(requireContext(), R.color.poem_back1));
        options.setStatusBarColor(ContextCompat.getColor(requireContext(), R.color.poem_back1));
        options.setActiveControlsWidgetColor(ContextCompat.getColor(requireContext(), R.color.poem_back6));
        options.setFreeStyleCropEnabled(true); // 允许自由调整裁剪框
        return options;
    }

    private void handleCropResult(Intent data) {
        Uri resultUri = UCrop.getOutput(data);
        if (resultUri != null) {
            // 保存背景图片URI
            backgroundUri = resultUri;
            
            // 加载背景图片
            Glide.with(requireView())
                    .load(resultUri)
                    .into(ivBackground);

            // 异步删除临时文件
            new Thread(() -> {
                File file = new File(resultUri.getPath());
                if (file.exists()) file.delete();
            }).start();
        }
    }

    private void handleCropError(Intent data) {
        Throwable error = UCrop.getError(data);
        Toast.makeText(requireContext(), "裁剪错误: " + error.getMessage(), Toast.LENGTH_SHORT).show();
    }

    // 导出为图片
    private void exportAsImage() {
        exportAsImageWithQuality(1.0f); // 默认质量
    }
    
    // 高质量导出图片
    private void exportHighQualityImage() {
        exportAsImageWithQuality(2.0f); // 2倍质量
    }
    
    // 带质量参数的图片导出
    private void exportAsImageWithQuality(float qualityScale) {
        // 1. 获取内容视图（不包含BottomAppBar）
        FrameLayout contentLayout = requireView().findViewById(R.id.content_frame);

        // 2. 临时提高绘制缓存质量
        contentLayout.setDrawingCacheEnabled(true);
        contentLayout.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);
        
        // 3. 创建高分辨率Bitmap
        Bitmap originalBitmap = contentLayout.getDrawingCache();
        if (originalBitmap == null) {
            Toast.makeText(requireContext(), "无法生成图片", Toast.LENGTH_SHORT).show();
            contentLayout.setDrawingCacheEnabled(false);
            return;
        }
        
        // 4. 缩放Bitmap以获得更高分辨率
        int width = (int) (originalBitmap.getWidth() * qualityScale);
        int height = (int) (originalBitmap.getHeight() * qualityScale);
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true);
        
        contentLayout.setDrawingCacheEnabled(false);

        // 5. 检查并请求权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PERMISSION_GRANTED) {
            saveImageToGallery(scaledBitmap, qualityScale > 1.0f);
        } else {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_EXTERNAL);
        }
    }

    @SuppressLint("NewApi")
    private void saveImageToGallery(Bitmap bitmap, boolean isHighQuality) {
        String fileName = (isHighQuality ? "高清海报_" : "海报_") + System.currentTimeMillis() + ".jpg";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用MediaStore API
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);

            Uri uri = requireContext().getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            try (OutputStream out = requireContext().getContentResolver().openOutputStream(uri)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, isHighQuality ? 95 : 85, out);
                Toast.makeText(requireContext(), isHighQuality ? "高清图片已保存到相册" : "已保存到相册", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(requireContext(), "保存失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            // 旧版本保存方式
            String savedImagePath = MediaStore.Images.Media.insertImage(
                    requireContext().getContentResolver(),
                    bitmap,
                    fileName,
                    "创意文字海报");

            if (savedImagePath != null) {
                Toast.makeText(requireContext(), isHighQuality ? "高清图片已保存到相册" : "已保存到相册", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "保存失败", Toast.LENGTH_SHORT).show();
            }
        }
        
        // 回收Bitmap
        if (!bitmap.isRecycled()) {
            bitmap.recycle();
        }
    }

    // 处理权限请求结果
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_WRITE_EXTERNAL) {
            if (grantResults.length > 0 && grantResults[0] == PERMISSION_GRANTED) {
                exportAsImage(); // 权限通过后重新执行保存
            } else {
                Toast.makeText(requireContext(), "需要存储权限才能保存图片", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 更新特效按钮状态
    private void updateEffectButtonStates(Button btnShadow, Button btnOutline, Button btnGlow) {
        // 更新阴影按钮状态
        if (hasShadow) {
            btnShadow.setBackgroundTintList(ColorStateList.valueOf(shadowColor));
            btnShadow.setTextColor(Color.WHITE);
        } else {
            btnShadow.setBackgroundTintList(ColorStateList.valueOf(Color.LTGRAY));
            btnShadow.setTextColor(Color.BLACK);
        }
        
        // 更新描边按钮状态
        if (hasOutline) {
            btnOutline.setBackgroundTintList(ColorStateList.valueOf(outlineColor));
            btnOutline.setTextColor(Color.WHITE);
        } else {
            btnOutline.setBackgroundTintList(ColorStateList.valueOf(Color.LTGRAY));
            btnOutline.setTextColor(Color.BLACK);
        }
        
        // 更新发光按钮状态
        if (hasGlow) {
            btnGlow.setBackgroundTintList(ColorStateList.valueOf(glowColor));
            btnGlow.setTextColor(Color.BLACK);
        } else {
            btnGlow.setBackgroundTintList(ColorStateList.valueOf(Color.LTGRAY));
            btnGlow.setTextColor(Color.BLACK);
        }
    }
    
    // 应用文字特效
    private void applyTextEffects() {
        if (isVerticalMode) {
            // 对VerticalTextView应用特效
            applyEffectsToVerticalTextView();
        } else {
            // 对普通EditText应用特效
            applyEffectsToEditText();
        }
        
        // 确保特效状态同步到UI
        updateCurrentEffectStates();
    }
    
    // 更新当前特效状态
    private void updateCurrentEffectStates() {
        // 这里可以添加更新特效按钮状态的逻辑
        // 例如更新颜色选择器的状态等
    }
    
    private void applyEffectsToEditText() {
        // 处理下划线和删除线
        int paintFlags = etContent.getPaintFlags();
        if (hasUnderline) {
            paintFlags |= Paint.UNDERLINE_TEXT_FLAG;
        } else {
            paintFlags &= ~Paint.UNDERLINE_TEXT_FLAG;
        }
        
        if (hasStrikeThrough) {
            paintFlags |= Paint.STRIKE_THRU_TEXT_FLAG;
        } else {
            paintFlags &= ~Paint.STRIKE_THRU_TEXT_FLAG;
        }
        etContent.setPaintFlags(paintFlags);
        
        // 处理各种特效
        if (hasGlow) {
            // 发光效果
            etContent.setShadowLayer(12f, 0f, 0f, glowColor);
        } else if (hasShadow) {
            // 阴影效果
            etContent.setShadowLayer(8f, 4f, 4f, shadowColor);
        } else {
            // 清除阴影
            etContent.setShadowLayer(0, 0, 0, Color.TRANSPARENT);
        }
        
        // 处理描边效果（需要自定义绘制）
        if (hasOutline) {
            // 为EditText添加描边效果
            addOutlineToEditText();
        }
    }
    
    private void applyEffectsToVerticalTextView() {
        // 为VerticalTextView设置特效
        verticalTextView.setShadow(hasShadow, shadowColor);
        verticalTextView.setOutline(hasOutline, outlineColor);
        verticalTextView.setGlow(hasGlow, glowColor);
    }
    
    // 为EditText添加描边效果
    private void addOutlineToEditText() {
        // 使用多重阴影层来模拟描边效果
        // 第一层：深色外层（模拟描边）
        etContent.setShadowLayer(3f, 0f, 0f, outlineColor);
        // 注意：EditText本身不直接支持描边，这是通过阴影模拟的最佳方案
    }
    
    // 关键方法：在应用样式前同步文本内容
    private void syncTextBeforeApplyStyle() {
        if (isVerticalMode && verticalTextView != null) {
            // 竖向模式下，将VerticalTextView的内容同步到EditText
            String verticalText = verticalTextView.getText();
            etContent.setText(verticalText);
            // 同时更新输入框的光标位置到最后
            etContent.setSelection(etContent.getText().length());
        } else {
            // 横向模式下，确保EditText内容是最新的
            // （这种情况通常不需要额外处理，因为EditText本身就是主输入源）
        }
    }
    
    // 设置文本监听器用于自动保存历史和同步
    private void setupTextWatcher() {
        // 横向EditText监听器
        etContent.addTextChangedListener(new android.text.TextWatcher() {
            private String beforeText = "";
            
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                beforeText = etContent.getText().toString();
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 文本正在变化
            }
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                String currentText = s.toString();
                // 同步到竖向视图（如果可见）
                if (isVerticalMode && verticalTextView != null) {
                    verticalTextView.setText(currentText);
                }
                
                // 文本已同步
            }
        });
        
        // 添加全局文本同步检查
        // 确保在任何可能丢失同步的地方都能恢复
        ensureTextSync();
    }
    
    // 确保文本同步的辅助方法
    private void ensureTextSync() {
        // 在关键操作前检查并同步文本
        View.OnClickListener syncClickListener = v -> {
            if (isVerticalMode && verticalTextView != null) {
                // 确保竖向视图的内容与横向一致
                String currentHorizontalText = etContent.getText().toString();
                String currentVerticalText = verticalTextView.getText();
                
                // 如果不一致，以竖向为准（因为竖向可能是用户最新输入的）
                if (!currentHorizontalText.equals(currentVerticalText)) {
                    etContent.setText(currentVerticalText);
                }
            }
        };
        
        // 为重要的UI元素添加同步检查
        // （这里可以根据实际需要添加更多的同步点）
    }
    
    // 初始化状态
    private void initializeState() {
        // 初始化基本状态
    }
    
    // 根据类型获取字体
    private Typeface getTypefaceByType(int fontType) {
        switch (fontType) {
            case FONT_SERIF: return Typeface.SERIF;
            case FONT_SANS: return Typeface.SANS_SERIF;
            case FONT_MONO: return Typeface.MONOSPACE;
            case FONT_XIALU: return ResourcesCompat.getFont(requireContext(), R.font.xialuwenkai);
            default: return Typeface.DEFAULT;
        }
    }
    
    // 处理传入的Bundle参数
    private void handleIncomingArguments() {
        Bundle args = getArguments();
        if (args != null && args.containsKey("savedTextItem")) {
            SavedTextItem savedItem = (SavedTextItem) args.getSerializable("savedTextItem");
            if (savedItem != null) {
                // 在onViewCreated中调用，View已经准备就绪
                // 延迟执行确保所有组件都已初始化
                requireView().post(() -> loadSavedContent(savedItem));
            }
        }
    }
    
    // 初始化模板
    private void initializeTemplates() {
        templates.add(new Template("春晓", "春眠不觉晓，处处闻啼鸟。夜来风雨声，花落知多少。", 
                Color.BLACK, 24, FONT_XIALU, Color.WHITE));
        templates.add(new Template("静夜思", "床前明月光，疑是地上霜。举头望明月，低头思故乡。", 
                Color.BLACK, 22, FONT_XIALU, Color.rgb(255, 255, 224)));
        templates.add(new Template("登鹳雀楼", "白日依山尽，黄河入海流。欲穷千里目，更上一层楼。", 
                Color.BLUE, 20, FONT_SERIF, Color.WHITE));
        templates.add(new Template("现代诗", "在这个快节奏的时代\n我们都需要\n一点诗意的栖居", 
                Color.DKGRAY, 18, FONT_SANS, Color.rgb(240, 248, 255)));
    }
    
    // 显示模板对话框
    private void showTemplatesDialog() {
        String[] templateNames = new String[templates.size()];
        for (int i = 0; i < templates.size(); i++) {
            templateNames[i] = templates.get(i).name;
        }
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择模板")
                .setItems(templateNames, (dialog, which) -> {
                    applyTemplate(templates.get(which));
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    // 应用模板
    private void applyTemplate(Template template) {
        
        // 应用模板内容
        etContent.setText(template.content);
        currentTextColor = template.textColor;
        currentTextSize = template.fontSize;
        mCurrentFontType = template.fontType;
        currentBackgroundColor = template.backgroundColor;
        
        // 应用样式
        Typeface typeface = getTypefaceByType(mCurrentFontType);
        applyTextStyle(typeface, Typeface.NORMAL, currentTextSize);
        
        // 设置背景
        ivBackground.setImageDrawable(new ColorDrawable(currentBackgroundColor));
        backgroundUri = null;
        
        // 重置特效
        hasShadow = false;
        hasOutline = false;
        hasGlow = false;
        hasUnderline = false;
        hasStrikeThrough = false;
        
        Toast.makeText(requireContext(), "已应用模板: " + template.name, Toast.LENGTH_SHORT).show();
    }
    
    // 添加常量
    private static final int FONT_BOLD = 5;
    
    // 分享海报
    private void sharePoster() {
        FrameLayout contentLayout = requireView().findViewById(R.id.content_frame);
        
        contentLayout.setDrawingCacheEnabled(true);
        contentLayout.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);
        
        Bitmap bitmap = contentLayout.getDrawingCache();
        if (bitmap == null) {
            Toast.makeText(requireContext(), "无法生成分享图片", Toast.LENGTH_SHORT).show();
            contentLayout.setDrawingCacheEnabled(false);
            return;
        }
        
        // 保存临时文件
        try {
            File cachePath = new File(requireContext().getCacheDir(), "images");
            cachePath.mkdirs();
            FileOutputStream stream = new FileOutputStream(cachePath + "/temp_image.png");
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();
            contentLayout.setDrawingCacheEnabled(false);
            
            // 分享
            File imagePath = new File(requireContext().getCacheDir(), "images");
            File newFile = new File(imagePath, "temp_image.png");
            Uri contentUri = FileProvider.getUriForFile(requireContext(), 
                requireContext().getPackageName() + ".fileprovider", newFile);
            
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "分享海报"));
            
        } catch (IOException e) {
            Toast.makeText(requireContext(), "分享失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            contentLayout.setDrawingCacheEnabled(false);
        }
    }
    
    // 导出为文本
    private void exportAsText() {
        String text = etContent.getText().toString();
        String fileName = "文字_" + System.currentTimeMillis() + ".txt";

        try (FileOutputStream fos = requireContext().openFileOutput(fileName, Context.MODE_PRIVATE)) {
            fos.write(text.getBytes());
            Toast.makeText(requireContext(), "文本已保存", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(requireContext(), "保存失败", Toast.LENGTH_SHORT).show();
        }
    }
    
    // 显示存储管理
    private void showStorageManagement() {
        // 导航到存储管理Fragment
        NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_creativeTextFragment_to_textStorageFragment);
    }
    
    // 保存当前内容到本地存储
    public void saveCurrentContent() {
        String content = getCurrentText();
        if (content.trim().isEmpty()) {
            Toast.makeText(requireContext(), "内容为空，无法保存", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 显示保存选项对话框
        showSaveOptionsDialog(content);
    }
    
    // 显示保存选项对话框
    private void showSaveOptionsDialog(String content) {
        String[] options = {"新建", "覆盖"};
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("保存选项")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // 新建保存
                        showSaveAsNewDialog(content);
                    } else {
                        // 覆盖保存
                        performOverwriteSave(content);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    // 新建保存对话框
    private void showSaveAsNewDialog(String content) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edittext_preference, null);
        EditText editText = dialogView.findViewById(R.id.edit_text);
        editText.setHint("请输入标题");
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("新建保存")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String title = editText.getText().toString().trim();
                    if (title.isEmpty()) {
                        title = "未命名文本_" + System.currentTimeMillis();
                    }
                    performSave(title, content, true); // true表示新建
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    // 覆盖保存
    private void performOverwriteSave(String content) {
        // 检查是否有当前加载的项
        if (currentLoadedItem == null) {
            Toast.makeText(requireContext(), "没有可覆盖的项目", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 直接使用当前加载项的ID进行覆盖
        performSave(currentLoadedItem.getTitle(), content, false, currentLoadedItem.getId());
    }

    
    // 执行保存操作
    private void performSave(String title, String content, boolean isNew) {
        performSave(title, content, isNew, -1);
    }
    
    // 执行保存操作（支持覆盖）
    private void performSave(String title, String content, boolean isNew, long itemId) {
        SavedTextItem item;
        
        if (isNew) {
            // 新建保存
            item = new SavedTextItem(title, content);
        } else {
            // 覆盖保存，使用现有ID
            item = new SavedTextItem(title, content);
            item.setId(itemId);
        }
        
        // 设置当前的样式属性
        item.setTextColor(currentTextColor);
        item.setTextSize(currentTextSize);
        item.setFontType(mCurrentFontType);
        item.setOrientation(mCurrentOrientation);
        item.setAlignment(mCurrentAlignment);
        item.setHasShadow(hasShadow);
        item.setHasOutline(hasOutline);
        item.setHasGlow(hasGlow);
        item.setHasUnderline(hasUnderline);
        item.setHasStrikeThrough(hasStrikeThrough);
        
        // 设置背景信息
        item.setBackgroundColor(currentBackgroundColor);
        String backgroundImageUriStr = backgroundUri != null ? backgroundUri.toString() : null;
        item.setBackgroundImageUri(backgroundImageUriStr);
        
        // 添加调试信息
        Log.d("CreativeTextPosterFragment", "保存背景信息 - 颜色: " + currentBackgroundColor + ", 图片URI: " + backgroundImageUriStr);
        
        // 保存到数据库
        TextStorageHelper dbHelper = TextStorageHelper.getInstance(requireContext());
        long id;
        
        if (isNew) {
            id = dbHelper.saveText(item);
        } else {
            // 覆盖保存
            id = dbHelper.updateText(item);
        }
        
        if (id != -1) {
            item.setId(id);
            String message = isNew ? "已保存: " + title : "已覆盖保存: " + title;
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "保存失败", Toast.LENGTH_SHORT).show();
        }
    }
    
    // 从存储管理加载文本内容
    public void loadSavedContent(SavedTextItem item) {
        if (item == null) return;
        
        // 保存当前加载的项引用（用于覆盖保存）
        currentLoadedItem = item;
        
        // 设置样式属性（必须在设置文本内容之前）
        currentTextColor = item.getTextColor();
        currentTextSize = item.getTextSize();
        mCurrentFontType = item.getFontType();
        mCurrentOrientation = item.getOrientation();
        mCurrentAlignment = item.getAlignment();
        hasShadow = item.isHasShadow();
        hasOutline = item.isHasOutline();
        hasGlow = item.isHasGlow();
        hasUnderline = item.isHasUnderline();
        hasStrikeThrough = item.isHasStrikeThrough();
        
        // 设置背景属性
        currentBackgroundColor = item.getBackgroundColor();
        String backgroundImageUriStr = item.getBackgroundImageUri();
        
        // 添加调试信息
        Log.d("CreativeTextPosterFragment", "加载背景信息 - 颜色: " + currentBackgroundColor + ", 图片URI: " + backgroundImageUriStr);
        
        backgroundUri = backgroundImageUriStr != null ? Uri.parse(backgroundImageUriStr) : null;
        
        // 更新方向显示状态
        isVerticalMode = mCurrentOrientation == ORIENTATION_VERTICAL;
        
        // 根据方向设置相应的视图可见性
        if (isVerticalMode) {
            scrollView.setVisibility(View.VISIBLE);
            etContent.setVisibility(View.GONE);
            // 先设置竖向文本内容
            verticalTextView.setText(item.getContent());
            verticalTextView.setTextColor(currentTextColor);
        } else {
            scrollView.setVisibility(View.GONE);
            etContent.setVisibility(View.VISIBLE);
            // 先设置横向文本内容
            etContent.setText(item.getContent());
            etContent.setTextColor(currentTextColor);
        }
        
        // 应用字体样式
        Typeface typeface = getTypefaceByType(mCurrentFontType);
        int style = Typeface.NORMAL;
        if (hasUnderline || hasStrikeThrough) {
            // 处理下划线和删除线
            int paintFlags = 0;
            if (hasUnderline) {
                paintFlags |= Paint.UNDERLINE_TEXT_FLAG;
            }
            if (hasStrikeThrough) {
                paintFlags |= Paint.STRIKE_THRU_TEXT_FLAG;
            }
            // VerticalTextView不支持PaintFlags，只对EditText应用
            if (!isVerticalMode) {
                etContent.setPaintFlags(paintFlags);
            }
        }
        
        // 应用完整的文本样式
        applyTextStyle(typeface, style, currentTextSize);
        
        // 应用文字特效
        applyTextEffects();
        
        // 应用背景
        applyBackground();
        
        // 确保文本同步
        ensureTextConsistency(item.getContent());
        
        Toast.makeText(requireContext(), "已加载: " + item.getTitle(), Toast.LENGTH_SHORT).show();
    }
    
    // 应用背景设置
    private void applyBackground() {
        if (backgroundUri != null) {
            // 加载背景图片
            loadBackgroundImage();
        } else {
            // 设置背景颜色
            ivBackground.setImageDrawable(new ColorDrawable(currentBackgroundColor));
        }
    }
    
    // 专门处理背景图片加载
    private void loadBackgroundImage() {
        // 确保在主线程执行
        if (Looper.myLooper() != Looper.getMainLooper()) {
            requireActivity().runOnUiThread(this::loadBackgroundImage);
            return;
        }
        
        // 检查Fragment状态
        if (!isAdded() || getActivity() == null || ivBackground == null) {
            // 延迟重试
            requireView().postDelayed(this::loadBackgroundImage, 100);
            return;
        }
        
        try {
            // 使用更安全的Glide加载方式
            RequestManager requestManager = Glide.with(this);
            requestManager
                    .load(backgroundUri)
                    .placeholder(new ColorDrawable(Color.LTGRAY))
                    .error(new ColorDrawable(currentBackgroundColor))
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(GlideException e, Object model, 
                                                  Target<Drawable> target, boolean isFirstResource) {
                            // 加载失败时设置背景颜色
                            if (ivBackground != null) {
                                ivBackground.setImageDrawable(new ColorDrawable(currentBackgroundColor));
                            }
                            return true; // 处理错误，不继续传播
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, 
                                                     Target<Drawable> target, DataSource dataSource, 
                                                     boolean isFirstResource) {
                            return false; // 正常显示图片
                        }
                    })
                    .into(ivBackground);
        } catch (Exception e) {
            // Glide加载异常时的备用方案
            if (ivBackground != null) {
                ivBackground.setImageDrawable(new ColorDrawable(currentBackgroundColor));
            }
            Log.e("CreativeTextPosterFragment", "背景图片加载失败: " + e.getMessage());
        }
    }
    
    // 确保文本一致性
    private void ensureTextConsistency(String content) {
        if (isVerticalMode) {
            // 确保竖向视图显示正确内容
            if (!verticalTextView.getText().equals(content)) {
                verticalTextView.setText(content);
            }
            // 确保横向视图也有相同内容（用于备份）
            if (!etContent.getText().toString().equals(content)) {
                etContent.setText(content);
            }
        } else {
            // 确保横向视图显示正确内容
            if (!etContent.getText().toString().equals(content)) {
                etContent.setText(content);
            }
            // 确保竖向视图也有相同内容（用于备份）
            if (!verticalTextView.getText().equals(content)) {
                verticalTextView.setText(content);
            }
        }
    }
}