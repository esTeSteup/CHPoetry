package com.xiaoyaozhu.chpoetry.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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

public class LeafFallAnimation extends SurfaceView implements SurfaceHolder.Callback {
    private static final String TAG = "LeafFallAnimation";
    private static final int MAX_LEAVES = 8;
    private static final int INITIAL_LEAVES = 0;
    private int leavesToAdd = MAX_LEAVES - INITIAL_LEAVES;
    private long lastAddTime = 0;
    private static final long ADD_INTERVAL = 5000;
    private static final int FRAME_RATE = 60;

    private final Paint paint = new Paint();
    private final Random random = new Random();
    private final LeafPool leafPool = new LeafPool();
    private AnimationThread animationThread;
    private volatile boolean isRunning = false;
    private Bitmap leafBitmap;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isSurfaceCreated = false;

    public LeafFallAnimation(Context context) {
        super(context);
        init();
    }

    public LeafFallAnimation(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LeafFallAnimation(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setBackgroundColor(Color.TRANSPARENT);
        getHolder().addCallback(this);
        setZOrderOnTop(true);
        paint.setAntiAlias(true);
        createLeafBitmap();
    }

    private void createLeafBitmap() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post(this::createLeafBitmap);
            return;
        }

        if (leafBitmap != null && !leafBitmap.isRecycled()) {
            Log.d(TAG, "Recycling leaf bitmap");
            leafBitmap.recycle();
            leafBitmap = null;
        }

        try {
            Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.leaf_type_1);
            if (drawable != null) {
                int size = dpToPx(40);
                leafBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                Log.d(TAG, "Created leaf bitmap: " + leafBitmap.getWidth() + "x" + leafBitmap.getHeight());
                Canvas canvas = new Canvas(leafBitmap);
                Log.d(TAG, "Drawn leaf bitmap");
                drawable.setBounds(0, 0, size, size);
                drawable.draw(canvas);
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OOM when creating leaf", e);
        } catch (Exception e) {
            Log.e(TAG, "Error creating leaf bitmap", e);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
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

        // 确保线程安全地停止动画线程
        if (animationThread != null) {
            animationThread.interrupt();
            try {
                animationThread.join(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            animationThread = null;
        }

        // 安全释放Bitmap
        if (leafBitmap != null && !leafBitmap.isRecycled()) {
            leafBitmap.recycle();
            leafBitmap = null;
        }

        // 清理Leaf池
        leafPool.clear();

        // 移除所有回调
        mainHandler.removeCallbacksAndMessages(null);

        // 释放Surface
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

        // 移除回调
        getHolder().removeCallback(this);
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        isSurfaceCreated = true;
        if (isRunning && animationThread == null) {
            animationThread = new AnimationThread(holder);
            animationThread.start();
        }
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
        // 处理尺寸变化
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
            long frameTime = 1000 / FRAME_RATE;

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
                        updateLeaves();
                        drawLeaves(canvas);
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

        private void updateLeaves() {
            long currentTime = System.currentTimeMillis();

            if (leafPool.getActiveCount() < INITIAL_LEAVES) {
                leafPool.getLeaf(getWidth(), getHeight());
            } else if (leafPool.getActiveCount() < MAX_LEAVES &&
                    leavesToAdd > 0 &&
                    currentTime - lastAddTime > ADD_INTERVAL) {
                leafPool.getLeaf(getWidth(), getHeight());
                leavesToAdd--;
                lastAddTime = currentTime;
            }

            List<Leaf> leavesToRemove = new ArrayList<>();
            for (Leaf leaf : leafPool.getActiveLeaves()) {
                leaf.update();
                if (leaf.y > getHeight()) {
                    leavesToRemove.add(leaf);
                    leavesToAdd++;
                }
            }

            for (Leaf leaf : leavesToRemove) {
                leafPool.returnLeaf(leaf);
            }
        }

        private void drawLeaves(Canvas canvas) {
            if (canvas == null || leafBitmap == null || leafBitmap.isRecycled()) {
                return;
            }

            try {
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);

                for (Leaf leaf : leafPool.getActiveLeaves()) {
                    canvas.save();
                    canvas.translate(leaf.x, leaf.y);
                    canvas.rotate(leaf.rotation);
                    canvas.scale(leaf.scale, leaf.scale);
                    canvas.drawBitmap(leafBitmap,
                            -leafBitmap.getWidth() / 2f,
                            -leafBitmap.getHeight() / 2f,
                            paint);
                    canvas.restore();
                }
            } catch (Exception e) {
                Log.e("LeafFallAnimation", "Error drawing leaves", e);
            }
        }
    }

    private class Leaf {
        float x;
        float y;
        float rotation;
        float rotationSpeed;
        float scale;
        float speed;
        float sway;
        float swayPhase;

        public Leaf(int width, int height) {
            reset(width, height);
        }

        public void reset(int width, int height) {
            x = random.nextInt(width);
            y = -random.nextInt(100);
            rotation = random.nextFloat() * 360;
            rotationSpeed = (random.nextFloat() - 0.5f) * 4;
            scale = 0.5f + random.nextFloat() * 0.5f;
            speed = 0.5f + random.nextFloat() * 2;
            sway = random.nextFloat() * 5;
            swayPhase = random.nextFloat() * (float) Math.PI * 2;
        }

        public void update() {
            y += speed;
            swayPhase += 0.05f;
            x += (float) Math.sin(swayPhase) * sway;
            rotation += rotationSpeed;
        }
    }

    private class LeafPool {
        private final List<Leaf> availableLeaves = new ArrayList<>();
        private final CopyOnWriteArrayList<Leaf> activeLeaves = new CopyOnWriteArrayList<>();

        public Leaf getLeaf(int width, int height) {
            Leaf leaf;
            if (availableLeaves.isEmpty()) {
                leaf = new Leaf(width, height);
                Log.d(TAG, "Created new leaf");
            } else {
                Log.d(TAG, "Reusing leaf");
                leaf = availableLeaves.remove(availableLeaves.size() - 1);
                leaf.reset(width, height);
            }
            activeLeaves.add(leaf);
            return leaf;
        }

        public void returnLeaf(Leaf leaf) {
            activeLeaves.remove(leaf);
            availableLeaves.add(leaf);
        }

        public List<Leaf> getActiveLeaves() {
            return activeLeaves;
        }

        public int getActiveCount() {
            return activeLeaves.size();
        }

        public void clear() {
            availableLeaves.clear();
            activeLeaves.clear();
        }
    }
}