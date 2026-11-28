package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.xiaoyaozhu.chpoetry.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 桃花飘落动画
 * 优化版本，从右上往左下飘落
 */
public class PetalFallAnimation extends SurfaceView implements SurfaceHolder.Callback {
    private static final String TAG = "PetalFallAnimation";
    
    // 动态参数
    private int maxPetals = 15;
    private int initialPetals = 5;
    private int petalsToAdd;
    private long lastAddTime = 0;
    private long addInterval = 500;  // 缩短到500ms，加快花瓣添加速度
    private int frameRate = 45;
    private String fallDirection = "top_right_to_bottom_left";
    private int petalSize = 30;
    private String petalColor = "#FFB6C1";
    private int petalAlpha = 200;
    private int petalSpeed = 3;
    private int petalSway = 3;
    private int petalRotationSpeed = 2;
    private String petalShape = "heart";
    private boolean useCustomPetal = false;
    private String customPetalId = "";
    
    private final Paint paint = new Paint();
    private final Random random = new Random();
    private final PetalPool petalPool = new PetalPool();
    private AnimationThread animationThread;
    private volatile boolean isRunning = false;
    private Bitmap petalBitmap;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isSurfaceCreated = false;
    private int screenWidth, screenHeight;
    private Context mContext;

    public PetalFallAnimation(Context context) {
        super(context);
        this.mContext = context;
        init();
    }

    public PetalFallAnimation(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mContext = context;
        init();
    }

    public PetalFallAnimation(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mContext = context;
        init();
    }

    private void init() {
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setBackgroundColor(Color.TRANSPARENT);
        getHolder().addCallback(this);
        setZOrderOnTop(true);
        paint.setAntiAlias(true);
        // 注意：这里不直接加载设置，因为Context可能还未完全准备好
        // 设置将在外部通过updateParameters方法加载
        createPetalBitmap();
    }
    
    // 加载设置参数
    private void loadSettings() {
        // 这些参数将在外部通过updateParameters方法设置
        petalsToAdd = maxPetals - initialPetals;
    }
    
    // 更新动画参数
    public void updateParameters(Context context) {
        if (context == null) {
            Log.w(TAG, "Context is null, cannot update parameters");
            return;
        }
        
        try {
            String oldDirection = fallDirection;
            int oldMaxPetals = maxPetals;
            
            fallDirection = SettingsManager.getPetalFallDirection(context);
            petalSize = SettingsManager.getPetalSize(context);
            petalColor = SettingsManager.getPetalColor(context);
            petalAlpha = SettingsManager.getPetalAlpha(context);
            petalSpeed = SettingsManager.getPetalSpeed(context);
            maxPetals = SettingsManager.getPetalCount(context);
            petalSway = SettingsManager.getPetalSway(context);
            petalRotationSpeed = SettingsManager.getPetalRotationSpeed(context);
            petalShape = SettingsManager.getPetalShape(context);
            frameRate = SettingsManager.getAnimationFps(context);
            useCustomPetal = SettingsManager.isUseCustomPetal(context);
            customPetalId = SettingsManager.getCustomPetalId(context);
            
            // 动态调整初始花瓣数量，让更多的花瓣同时出现
            // 初始花瓣设为最大数量的1/3，但不少于5个，不超过15个
            initialPetals = Math.max(5, Math.min(maxPetals / 3, 15));
            if (initialPetals > maxPetals) initialPetals = maxPetals;
            
            petalsToAdd = maxPetals - initialPetals;
            paint.setAlpha(petalAlpha);
            
            // 重新创建花瓣位图
            createPetalBitmap();
            
            Log.d(TAG, "动画参数已更新: 方向=" + fallDirection + ", 大小=" + petalSize + ", 数量=" + maxPetals + ", 颜色=" + petalColor);
            Log.d(TAG, "初始花瓣数=" + initialPetals + ", 待添加数=" + petalsToAdd + ", 添加间隔=" + addInterval + "ms");
            
            // 如果花瓣数量发生变化，重置花瓣池
            if (oldMaxPetals != maxPetals) {
                Log.d(TAG, "花瓣数量从 " + oldMaxPetals + " 变更为 " + maxPetals + "，正在重置动画");
                resetAnimationIfNeeded();
            }
        } catch (Exception e) {
            Log.e(TAG, "更新动画参数时出错", e);
        }
    }

    private void createPetalBitmap() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post(this::createPetalBitmap);
            return;
        }

        if (petalBitmap != null && !petalBitmap.isRecycled()) {
            Log.d(TAG, "Recycling petal bitmap");
            petalBitmap.recycle();
            petalBitmap = null;
        }

        try {
            // 根据设置创建相应大小的位图
            int bitmapSize = dpToPx(petalSize);
            petalBitmap = Bitmap.createBitmap(bitmapSize, bitmapSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(petalBitmap);
            
            // 检查是否使用自定义花瓣
            if (useCustomPetal && !customPetalId.isEmpty()) {
                // 尝试加载自定义花瓣
                Bitmap customBitmap = CustomPetalManager.loadCustomPetal(mContext, customPetalId);
                if (customBitmap != null) {
                    // 缩放自定义花瓣到位图大小
                    Bitmap scaledBitmap = Bitmap.createScaledBitmap(customBitmap, bitmapSize, bitmapSize, true);
                    canvas.drawBitmap(scaledBitmap, 0, 0, null);
                    scaledBitmap.recycle();
                    customBitmap.recycle();
                    Log.d(TAG, "使用自定义花瓣: " + customPetalId);
                    return;
                } else {
                    Log.w(TAG, "自定义花瓣加载失败，使用默认形状");
                    // 回退到默认形状
                    useCustomPetal = false;
                }
            }
            
            // 根据设置的颜色绘制花瓣
            Paint petalPaint = new Paint();
            petalPaint.setAntiAlias(true);
            try {
                petalPaint.setColor(Color.parseColor(petalColor));
            } catch (Exception e) {
                petalPaint.setColor(Color.parseColor("#FFB6C1")); // 默认淡粉色
            }
            
            // 根据形状设置绘制不同类型的花瓣
            drawPetalByShape(canvas, petalPaint, bitmapSize, petalShape);
            
            Log.d(TAG, "Created petal bitmap: " + petalBitmap.getWidth() + "x" + petalBitmap.getHeight() + ", 形状: " + petalShape + ", 自定义: " + useCustomPetal);
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OOM when creating petal", e);
        } catch (Exception e) {
            Log.e(TAG, "Error creating petal bitmap", e);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
    
    // 当参数发生重大变化时重置动画
    private void resetAnimationIfNeeded() {
        if (petalPool != null) {
            // 清空现有花瓣
            petalPool.clear();
            // 重置添加时间，确保能立即生成新花瓣
            lastAddTime = 0;
            Log.d(TAG, "动画已重置，将重新生成花瓣");
        }
    }
    
    // 根据形状绘制花瓣
    private void drawPetalByShape(Canvas canvas, Paint paint, int size, String shape) {
        float centerX = size / 2f;
        float centerY = size / 2f;
        float drawSize = size * 0.7f; // 绘制区域稍小一些
        
        // 如果设置了使用自定义花瓣但没有有效ID，则使用指定的预设形状
        if ("custom".equals(shape) && (!useCustomPetal || customPetalId.isEmpty())) {
            // 回退到心形作为默认形状
            shape = "heart";
            Log.d(TAG, "自定义花瓣未设置，回退到心形");
        }
        
        switch (shape) {
            case "heart": // 心形（桃花）
                drawHeartShape(canvas, paint, centerX, centerY, drawSize);
                break;
            case "circle": // 圆形（樱花）
                canvas.drawCircle(centerX, centerY, drawSize/2, paint);
                break;
            case "oval": // 椭圆形（梨花）
                canvas.drawOval(centerX - drawSize/2, centerY - drawSize/3, 
                              centerX + drawSize/2, centerY + drawSize/3, paint);
                break;
            case "star": // 星形（梅花）
                drawStarShape(canvas, paint, centerX, centerY, drawSize);
                break;
            case "drop": // 水滴形（杏花）
                drawDropShape(canvas, paint, centerX, centerY, drawSize);
                break;
            case "custom": // 自定义形状（已由createPetalBitmap处理）
                // 这里不需要额外绘制，createPetalBitmap已经处理了
                break;
            default: // 默认心形
                drawHeartShape(canvas, paint, centerX, centerY, drawSize);
                break;
        }
    }
    
    // 绘制心形
    private void drawHeartShape(Canvas canvas, Paint paint, float cx, float cy, float size) {
        Path path = new Path();
        float halfSize = size / 2f;
        
        path.moveTo(cx, cy - halfSize/2); // 顶部
        
        // 左侧曲线
        path.cubicTo(
            cx - halfSize/3, cy - halfSize/2,
            cx - halfSize/2, cy - halfSize/6,
            cx - halfSize/3, cy + halfSize/6
        );
        
        // 底部圆润
        path.cubicTo(
            cx - halfSize/6, cy + halfSize/3,
            cx, cy + halfSize/2,
            cx, cy + halfSize/3
        );
        
        // 右侧曲线
        path.cubicTo(
            cx, cy + halfSize/3,
            cx + halfSize/6, cy + halfSize/3,
            cx + halfSize/3, cy + halfSize/6
        );
        
        path.cubicTo(
            cx + halfSize/2, cy - halfSize/6,
            cx + halfSize/3, cy - halfSize/2,
            cx, cy - halfSize/2
        );
        
        canvas.drawPath(path, paint);
    }
    
    // 绘制星形
    private void drawStarShape(Canvas canvas, Paint paint, float cx, float cy, float size) {
        Path path = new Path();
        int points = 5;
        float outerRadius = size / 2f;
        float innerRadius = outerRadius * 0.4f;
        
        for (int i = 0; i < points * 2; i++) {
            float radius = (i % 2 == 0) ? outerRadius : innerRadius;
            float angle = (float) (i * Math.PI / points - Math.PI / 2);
            float x = cx + radius * (float) Math.cos(angle);
            float y = cy + radius * (float) Math.sin(angle);
            
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        canvas.drawPath(path, paint);
    }
    
    // 绘制水滴形
    private void drawDropShape(Canvas canvas, Paint paint, float cx, float cy, float size) {
        Path path = new Path();
        float width = size * 0.6f;
        float height = size * 0.8f;
        
        path.moveTo(cx, cy - height/2); // 顶部尖端
        path.quadTo(cx + width/2, cy - height/4, cx + width/3, cy + height/4);
        path.quadTo(cx, cy + height/2, cx - width/3, cy + height/4);
        path.quadTo(cx - width/2, cy - height/4, cx, cy - height/2);
        
        canvas.drawPath(path, paint);
    }

    public void startAnimation() {
        if (!isRunning) {
            isRunning = true;
            if (animationThread == null && isSurfaceCreated) {
                animationThread = new AnimationThread(getHolder());
                animationThread.start();
            }
        }
    }

    public void stopAnimation() {
        isRunning = false;
        if (animationThread != null) {
            animationThread.interrupt();
            animationThread = null;
        }
    }

    public void release() {
        isRunning = false;

        if (animationThread != null) {
            animationThread.interrupt();
            try {
                animationThread.join(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            animationThread = null;
        }

        if (petalBitmap != null && !petalBitmap.isRecycled()) {
            petalBitmap.recycle();
            petalBitmap = null;
        }

        petalPool.clear();
        mainHandler.removeCallbacksAndMessages(null);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Surface surface = getHolder().getSurface();
                if (surface != null && surface.isValid()) {
                    surface.release();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error releasing surface", e);
            }
        }

        getHolder().removeCallback(this);
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        isSurfaceCreated = true;
        screenWidth = getWidth();
        screenHeight = getHeight();
        if (isRunning && animationThread == null) {
            animationThread = new AnimationThread(holder);
            animationThread.start();
        }
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
        screenWidth = width;
        screenHeight = height;
    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        isSurfaceCreated = false;
        stopAnimation();
    }

    private class AnimationThread extends Thread {
        private final SurfaceHolder surfaceHolder;

        public AnimationThread(SurfaceHolder holder) {
            this.surfaceHolder = holder;
        }

        @Override
        public void run() {
            long lastTime = System.currentTimeMillis();
            long frameTime = 1000 / frameRate;

            while (isRunning && !isInterrupted()) {
                long now = System.currentTimeMillis();
                long elapsed = now - lastTime;

                if (elapsed >= frameTime) {
                    lastTime = now;
                    updateAndDraw();
                }

                try {
                    Thread.sleep(Math.max(1, frameTime - elapsed));
                } catch (InterruptedException e) {
                    break;
                }
            }
        }

        private void updateAndDraw() {
            Canvas canvas = null;
            try {
                synchronized (surfaceHolder) {
                    canvas = surfaceHolder.lockCanvas();
                    if (canvas != null) {
                        updatePetalsInternal();
                        drawPetals(canvas);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in updateAndDraw", e);
            } finally {
                if (canvas != null) {
                    try {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    } catch (Exception e) {
                        Log.e(TAG, "Error unlocking canvas", e);
                    }
                }
            }
        }
        
        private void updatePetalsInternal() {
            long currentTime = System.currentTimeMillis();

            // 初始化花瓣
            if (petalPool.getActiveCount() < initialPetals) {
                petalPool.getPetal(screenWidth, screenHeight);
            } else if (petalPool.getActiveCount() < maxPetals &&
                    petalsToAdd > 0 &&
                    currentTime - lastAddTime > addInterval) {
                petalPool.getPetal(screenWidth, screenHeight);
                petalsToAdd--;
                lastAddTime = currentTime;
            }

            List<Petal> petalsToRemove = new ArrayList<>();
            for (Petal petal : petalPool.getActivePetals()) {
                petal.update();
                // 根据方向判断移除条件
                boolean shouldRemove = false;
                switch (fallDirection) {
                    case "top_right_to_bottom_left":
                        shouldRemove = petal.y > screenHeight || petal.x < -50;
                        break;
                    case "top_left_to_bottom_right":
                        shouldRemove = petal.y > screenHeight || petal.x > screenWidth + 50;
                        break;
                    case "top_to_bottom":
                        shouldRemove = petal.y > screenHeight + 50;
                        break;
                    case "left_to_right":
                        shouldRemove = petal.x > screenWidth + 50;
                        break;
                    case "right_to_left":
                        shouldRemove = petal.x < -50;
                        break;
                    case "random":
                        shouldRemove = petal.y > screenHeight + 50 || petal.x < -50 || petal.x > screenWidth + 50;
                        break;
                    default:
                        shouldRemove = petal.y > screenHeight || petal.x < -50;
                        break;
                }
                
                if (shouldRemove) {
                    petalsToRemove.add(petal);
                    petalsToAdd++;
                }
            }

            for (Petal petal : petalsToRemove) {
                petalPool.returnPetal(petal);
            }
        }

        private void updatePetals() {
            long currentTime = System.currentTimeMillis();

            // 初始化花瓣
            if (petalPool.getActiveCount() < initialPetals) {
                petalPool.getPetal(screenWidth, screenHeight);
            } else if (petalPool.getActiveCount() < maxPetals &&
                    petalsToAdd > 0 &&
                    currentTime - lastAddTime > addInterval) {
                petalPool.getPetal(screenWidth, screenHeight);
                petalsToAdd--;
                lastAddTime = currentTime;
            }

            List<Petal> petalsToRemove = new ArrayList<>();
            for (Petal petal : petalPool.getActivePetals()) {
                petal.update();
                // 当花瓣飘出屏幕底部或左侧时移除
                if (petal.y > screenHeight || petal.x < -50) {
                    petalsToRemove.add(petal);
                    petalsToAdd++;
                }
            }

            for (Petal petal : petalsToRemove) {
                petalPool.returnPetal(petal);
            }
        }

        private void drawPetals(Canvas canvas) {
            if (canvas == null) return;

            try {
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);

                for (Petal petal : petalPool.getActivePetals()) {
                    canvas.save();
                    canvas.translate(petal.x, petal.y);
                    canvas.rotate(petal.rotation);
                    canvas.scale(petal.scale, petal.scale);
                    
                    if (petalBitmap != null && !petalBitmap.isRecycled()) {
                        canvas.drawBitmap(petalBitmap,
                                -petalBitmap.getWidth() / 2f,
                                -petalBitmap.getHeight() / 2f,
                                paint);
                    }
                    canvas.restore();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error drawing petals", e);
            }
        }
    }

    private class Petal {
        float x;
        float y;
        float rotation;
        float rotationSpeed;
        float scale;
        float speedX;  // 水平速度
        float speedY;  // 垂直速度
        float sway;
        float swayPhase;
        String direction;
        int speed;
        int swayAmount;
        int rotSpeed;

        public Petal(int width, int height) {
            reset(width, height);
        }

        public void reset(int width, int height) {
            // 根据方向设置初始位置和速度
            setInitialPosition(width, height);
            
            rotation = random.nextFloat() * 360;
            rotationSpeed = (random.nextFloat() - 0.5f) * rotSpeed;
            scale = 0.8f + random.nextFloat() * 0.4f;
            swayPhase = random.nextFloat() * (float) Math.PI * 2;
        }
        
        private void setInitialPosition(int width, int height) {
            direction = fallDirection;
            speed = petalSpeed;
            swayAmount = petalSway;
            rotSpeed = petalRotationSpeed;
            
            switch (direction) {
                case "top_right_to_bottom_left": // 右上到左下
                    x = width + random.nextInt(100);
                    y = -random.nextInt(100);
                    speedX = -(0.5f + random.nextFloat() * speed);
                    speedY = 0.5f + random.nextFloat() * speed;
                    sway = random.nextFloat() * swayAmount;
                    break;
                    
                case "top_left_to_bottom_right": // 左上到右下
                    x = -random.nextInt(100);
                    y = -random.nextInt(100);
                    speedX = 0.5f + random.nextFloat() * speed;
                    speedY = 0.5f + random.nextFloat() * speed;
                    sway = random.nextFloat() * swayAmount;
                    break;
                    
                case "top_to_bottom": // 垂直下落
                    x = random.nextInt(width);
                    y = -random.nextInt(100);
                    speedX = (random.nextFloat() - 0.5f) * 0.5f; // 微小水平移动
                    speedY = 0.8f + random.nextFloat() * speed;
                    sway = random.nextFloat() * swayAmount * 0.5f; // 减少摇摆
                    break;
                    
                case "left_to_right": // 左侧横向
                    x = -random.nextInt(100);
                    y = random.nextInt(height);
                    speedX = 0.8f + random.nextFloat() * speed;
                    speedY = (random.nextFloat() - 0.5f) * 0.5f; // 微小垂直移动
                    sway = random.nextFloat() * swayAmount * 0.3f; // 很小的摇摆
                    break;
                    
                case "right_to_left": // 右侧横向
                    x = width + random.nextInt(100);
                    y = random.nextInt(height);
                    speedX = -(0.8f + random.nextFloat() * speed);
                    speedY = (random.nextFloat() - 0.5f) * 0.5f; // 微小垂直移动
                    sway = random.nextFloat() * swayAmount * 0.3f; // 很小的摇摆
                    break;
                    
                case "random": // 随机方向
                    int dir = random.nextInt(4);
                    switch (dir) {
                        case 0: // 右上
                            x = width + random.nextInt(100);
                            y = -random.nextInt(100);
                            speedX = -(0.5f + random.nextFloat() * speed);
                            speedY = 0.5f + random.nextFloat() * speed;
                            break;
                        case 1: // 左上
                            x = -random.nextInt(100);
                            y = -random.nextInt(100);
                            speedX = 0.5f + random.nextFloat() * speed;
                            speedY = 0.5f + random.nextFloat() * speed;
                            break;
                        case 2: // 左侧
                            x = -random.nextInt(100);
                            y = random.nextInt(height);
                            speedX = 0.8f + random.nextFloat() * speed;
                            speedY = (random.nextFloat() - 0.5f) * 0.3f;
                            break;
                        case 3: // 右侧
                            x = width + random.nextInt(100);
                            y = random.nextInt(height);
                            speedX = -(0.8f + random.nextFloat() * speed);
                            speedY = (random.nextFloat() - 0.5f) * 0.3f;
                            break;
                    }
                    sway = random.nextFloat() * swayAmount;
                    break;
                    
                default: // 默认右上到左下
                    x = width + random.nextInt(100);
                    y = -random.nextInt(100);
                    speedX = -(0.5f + random.nextFloat() * speed);
                    speedY = 0.5f + random.nextFloat() * speed;
                    sway = random.nextFloat() * swayAmount;
                    break;
            }
        }

        public void update() {
            x += speedX;
            y += speedY;
            swayPhase += 0.05f + random.nextFloat() * 0.05f;
            x += (float) Math.sin(swayPhase) * sway;
            rotation += rotationSpeed;
        }
    }

    private class PetalPool {
        private final List<Petal> availablePetals = new ArrayList<>();
        private final CopyOnWriteArrayList<Petal> activePetals = new CopyOnWriteArrayList<>();

        public Petal getPetal(int width, int height) {
            Petal petal;
            if (availablePetals.isEmpty()) {
                petal = new Petal(width, height);
                Log.d(TAG, "创建新花瓣，当前活跃数=" + (activePetals.size() + 1));
            } else {
                Log.d(TAG, "复用花瓣");
                petal = availablePetals.remove(availablePetals.size() - 1);
                petal.reset(width, height);
            }
            activePetals.add(petal);
            return petal;
        }

        public void returnPetal(Petal petal) {
            activePetals.remove(petal);
            availablePetals.add(petal);
        }

        public List<Petal> getActivePetals() {
            return activePetals;
        }

        public int getActiveCount() {
            return activePetals.size();
        }

        public void clear() {
            availablePetals.clear();
            activePetals.clear();
        }
    }
}