package com.xiaoyaozhu.chpoetry.ui.options;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.CustomPetalManager;
import com.xiaoyaozhu.chpoetry.utils.ColorPickerUtil;

import com.xiaoyaozhu.chpoetry.ui.custom.PetalDrawingView;

public class CustomPetalDrawingActivity extends AppCompatActivity {
    private static final String TAG = "CustomPetalDrawing";
    private static final int DEFAULT_CANVAS_SIZE = 300;
    
    private PetalDrawingView drawingView;
    private ImageButton btnClear, btnUndo, btnSave;
    private ImageButton btnCurrentColor, btnColorPicker;
    private Button btnBack;
    private SeekBar seekBarBrushSize;
    private TextView tvBrushSize;
    private int currentColor = Color.parseColor("#FFB6C1"); // 默认淡粉色
    private float brushSize = 15f;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_petal_drawing);
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        drawingView = findViewById(R.id.drawing_view);
        btnClear = findViewById(R.id.btn_clear);
        btnUndo = findViewById(R.id.btn_undo);
        btnSave = findViewById(R.id.btn_save);
        btnCurrentColor = findViewById(R.id.btn_current_color);
        btnColorPicker = findViewById(R.id.btn_color_picker);
        btnBack = findViewById(R.id.btn_back);
        seekBarBrushSize = findViewById(R.id.seekbar_brush_size);
        tvBrushSize = findViewById(R.id.tv_brush_size);
        
        // 初始化当前颜色显示
        updateCurrentColorDisplay();
        
        // 设置默认画笔大小显示
        tvBrushSize.setText(getString(R.string.brush_size_format, (int)brushSize));
    }
    
    private void setupListeners() {
        // 返回按钮
        btnBack.setOnClickListener(v -> onBackPressed());
        
        // 颜色选择器按钮
        btnColorPicker.setOnClickListener(v -> showColorPicker());
        
        // 当前颜色显示按钮（也可触发颜色选择）
        btnCurrentColor.setOnClickListener(v -> showColorPicker());
        
        // 清除画布
        btnClear.setOnClickListener(v -> drawingView.clearCanvas());
        
        // 撤销操作
        btnUndo.setOnClickListener(v -> drawingView.undoLastPath());
        
        // 保存花瓣
        btnSave.setOnClickListener(v -> saveCustomPetal());
        
        // 画笔大小调节
        seekBarBrushSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                brushSize = progress + 5f; // 最小5px
                tvBrushSize.setText(getString(R.string.brush_size_format, (int)brushSize));
                drawingView.setBrushSize(brushSize);
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        // 设置默认画笔大小
        seekBarBrushSize.setProgress((int)(brushSize - 5));
    }
    
    private void selectColor(int color) {
        currentColor = color;
        drawingView.setPaintColor(color);
        
        // 更新当前颜色显示
        updateCurrentColorDisplay();
    }
    
    private void showColorPicker() {
        ColorPickerUtil.showColorPickerDialog(this, currentColor, new ColorPickerUtil.ColorPickerListener() {
            @Override
            public void onColorSelected(String colorHex) {
                try {
                    int selectedColor = Color.parseColor(colorHex);
                    selectColor(selectedColor);
                    Toast.makeText(CustomPetalDrawingActivity.this, "颜色已选择: " + colorHex, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "解析颜色失败: " + colorHex, e);
                    Toast.makeText(CustomPetalDrawingActivity.this, "颜色选择失败", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onCancel() {
                // 用户取消选择
            }
        });
    }
    
    private void updateCurrentColorDisplay() {
        if (btnCurrentColor != null) {
            btnCurrentColor.setBackgroundColor(currentColor);
        }
    }
    
    private void saveCustomPetal() {
        try {
            Bitmap petalBitmap = drawingView.getBitmap();
            if (petalBitmap != null) {
                // 检查是否有绘制内容
                if (isBitmapEmpty(petalBitmap)) {
                    Toast.makeText(this, "请先绘制花瓣图案", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // 保存自定义花瓣
                String petalId = CustomPetalManager.saveCustomPetal(this, petalBitmap);
                
                // 返回结果
                Intent resultIntent = new Intent();
                resultIntent.putExtra("petal_id", petalId);
                resultIntent.putExtra("success", true);
                setResult(Activity.RESULT_OK, resultIntent);
                
                Toast.makeText(this, "自定义花瓣保存成功！", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "绘制失败，请重试", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "保存自定义花瓣失败", e);
            Toast.makeText(this, "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private boolean isBitmapEmpty(Bitmap bitmap) {
        if (bitmap == null) return true;
        
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // 检查中心区域是否有非透明像素
        int centerX = width / 2;
        int centerY = height / 2;
        int checkRadius = Math.min(width, height) / 4;
        
        for (int x = centerX - checkRadius; x <= centerX + checkRadius; x++) {
            for (int y = centerY - checkRadius; y <= centerY + checkRadius; y++) {
                if (x >= 0 && x < width && y >= 0 && y < height) {
                    int pixel = bitmap.getPixel(x, y);
                    if (Color.alpha(pixel) > 0) { // 有不透明的像素
                        return false;
                    }
                }
            }
        }
        return true;
    }
}