package com.xiaoyaozhu.chpoetry.ui.custom;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

public class PetalDrawingView extends View {
    private static final String TAG = "PetalDrawingView";
    private static final int DEFAULT_CANVAS_SIZE = 300;
    
    private Path currentPath;
    private Paint paint;
    private Canvas canvas;
    private Bitmap bitmap;
    private int backgroundColor = Color.TRANSPARENT;
    
    private float brushSize = 15f;
    private int paintColor = Color.parseColor("#FFB6C1");
    
    public PetalDrawingView(Context context) {
        super(context);
        init();
    }
    
    public PetalDrawingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public PetalDrawingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        currentPath = new Path();
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStrokeWidth(brushSize);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(paintColor);
        
        // 创建画布
        bitmap = Bitmap.createBitmap(DEFAULT_CANVAS_SIZE, DEFAULT_CANVAS_SIZE, Bitmap.Config.ARGB_8888);
        canvas = new Canvas(bitmap);
        canvas.drawColor(backgroundColor);
    }
    
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // 如果尺寸改变，重新创建bitmap
        if (w > 0 && h > 0) {
            bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            canvas = new Canvas(bitmap);
            canvas.drawColor(backgroundColor);
        }
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawBitmap(bitmap, 0, 0, null);
        canvas.drawPath(currentPath, paint);
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                currentPath.moveTo(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                currentPath.lineTo(x, y);
                break;
            case MotionEvent.ACTION_UP:
                canvas.drawPath(currentPath, paint);
                currentPath.reset();
                break;
        }
        
        invalidate();
        return true;
    }
    
    public void clearCanvas() {
        currentPath.reset();
        bitmap.eraseColor(backgroundColor);
        invalidate();
    }
    
    public void undoLastPath() {
        // 简单的撤销实现：清空画布
        // todo 可以保存绘制历史来实现真正的撤销
        clearCanvas();
    }
    
    public void setPaintColor(int color) {
        paintColor = color;
        paint.setColor(color);
    }
    
    public void setBrushSize(float size) {
        brushSize = size;
        paint.setStrokeWidth(size);
    }
    
    public Bitmap getBitmap() {
        return bitmap.copy(Bitmap.Config.ARGB_8888, true);
    }
}