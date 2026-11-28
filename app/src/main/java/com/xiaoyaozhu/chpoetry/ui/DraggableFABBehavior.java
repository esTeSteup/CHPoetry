package com.xiaoyaozhu.chpoetry.ui;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DraggableFABBehavior extends CoordinatorLayout.Behavior<FloatingActionButton> {
    private int lastX, lastY;
    private boolean isDragging;
    private Rect fabRect = new Rect(); // 新增：记录 FAB 的点击区域

    public DraggableFABBehavior() {}
    public DraggableFABBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    // 拦截触摸事件
    @Override
    public boolean onInterceptTouchEvent(CoordinatorLayout parent,
                                         FloatingActionButton child,
                                         MotionEvent event) {
        // 只拦截 FAB 自身区域的触摸事件
        child.getHitRect(fabRect);
        return fabRect.contains((int) event.getX(), (int) event.getY());
    }

    // 处理拖动逻辑
    @Override
    public boolean onTouchEvent(CoordinatorLayout parent,
                                FloatingActionButton child,
                                MotionEvent event) {
        int x = (int) event.getRawX();
        int y = (int) event.getRawY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // 只处理 FAB 区域内的触摸
                child.getHitRect(fabRect);
                if (!fabRect.contains((int) event.getX(), (int) event.getY())) {
                    return false; // 事件传递给其他视图
                }
                lastX = x;
                lastY = y;
                isDragging = false;
                break;

            case MotionEvent.ACTION_MOVE:
                int deltaX = x - lastX;
                int deltaY = y - lastY;

                // 移动超过阈值视为拖动
                if (Math.abs(deltaX) > 5 || Math.abs(deltaY) > 5) {
                    isDragging = true;
                }

                // 更新位置（保持相对位置）
                float newX = child.getX() + deltaX;
                float newY = child.getY() + deltaY;

                // 边界检查（防止移出屏幕）
                newX = Math.max(0, Math.min(newX, parent.getWidth() - child.getWidth()));
                newY = Math.max(0, Math.min(newY, parent.getHeight() - child.getHeight()));

                child.setX(newX);
                child.setY(newY);

                lastX = x;
                lastY = y;
                break;

            case MotionEvent.ACTION_UP:
                // 如果是点击事件则触发点击
                if (!isDragging) {
                    child.performClick();
                    break;
                }

                // 添加左右边距（这里用20dp举例）
                int marginPx = (int) TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP,
                        16,
                        child.getContext().getResources().getDisplayMetrics()
                );

                // 计算中心位置
                float centerX = child.getX() + child.getWidth() / 2f;
                float parentWidth = parent.getWidth();

                // 决定吸附到左边还是右边
//                float targetX = (centerX > parentWidth / 2f) ?
//                        parentWidth - child.getWidth() : 0;

                float targetX;
                if (centerX > parentWidth / 2f) {
                    // 吸附右边时，用父宽度减去子控件宽度再减去右边距
                    targetX = parentWidth - child.getWidth() - marginPx;
                } else {
                    // 吸附左边时直接使用左边距
                    targetX = marginPx;
                }

                // 添加动画
                child.animate()
                        .x(targetX)
                        .setDuration(200)
                        .start();
                break;
        }
        return true;
    }
}