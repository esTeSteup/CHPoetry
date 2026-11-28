package com.xiaoyaozhu.chpoetry.ui.traditional;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.TraditionalColor;
import com.xiaoyaozhu.chpoetry.utils.TraditionalColorConstants;

import java.util.ArrayList;
import java.util.List;

public class TraditionalColorFragment extends Fragment
        implements TraditionalKnowledgeAdapter.OnItemClickListener {
    private View animationView;
    private ImageView animationImage;
    private TextView animationTitle, animationDate;
    private Animation enterAnimation;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_traditional_list, container, false);
        
        // 设置渐变背景
        root.setBackgroundResource(R.drawable.bg_traditional_color_gradient);
        
        // 初始化动画视图
        animationView = inflater.inflate(R.layout.festival_animation_layout, container, false);
        animationImage = animationView.findViewById(R.id.animation_image);
        animationTitle = animationView.findViewById(R.id.animation_title);
        animationDate = animationView.findViewById(R.id.animation_date);

        // 将动画视图添加到根布局
        ((ViewGroup) root).addView(animationView);

        // 加载动画
        enterAnimation = AnimationUtils.loadAnimation(getContext(), R.anim.festival_enter_animation);

        RecyclerView recyclerView = root.findViewById(R.id.recycler_view);
        TextView tvEmpty = root.findViewById(R.id.tv_empty);

        List<TraditionalColor> colors = getColorData();

        if (colors.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            TraditionalKnowledgeAdapter adapter =
                    new TraditionalKnowledgeAdapter(colors, this);
            recyclerView.setAdapter(adapter);
        }
        return root;
    }

    private List<TraditionalColor> getColorData() {
        return new ArrayList<>(TraditionalColorConstants.COLORS);
    }

    @Override
    public void onItemClick(Object item) {
        if (item instanceof TraditionalColor) {
            TraditionalColor color = (TraditionalColor) item;
            showColorAnimation(color);
        }
    }

    private void showColorAnimation(TraditionalColor color) {
        // 设置动画内容
        animationTitle.setText(color.getName());
        animationDate.setText(color.getColorCode());

        // 设置背景颜色而不是图片，使用渐变效果更有活力
        try {
            int colorValue = Color.parseColor(color.getColorCode());
            
            // 创建渐变背景，从原色到稍微浅一点的颜色
            android.graphics.drawable.GradientDrawable gradientDrawable = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{colorValue, lightenColor(colorValue, 0.2f)}
            );
            gradientDrawable.setCornerRadius(32); // 更大的圆角
            animationImage.setBackground(gradientDrawable);
            
            // 清除之前的图片资源
            animationImage.setImageResource(0);
            
            // 添加阴影效果
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                animationImage.setElevation(16f);
            }
        } catch (IllegalArgumentException e) {
            // 如果颜色代码解析失败，使用默认颜色
            animationImage.setBackgroundColor(Color.GRAY);
        }

        // 设置ImageView的尺寸为正方形，适中大小
        ViewGroup.LayoutParams params = animationImage.getLayoutParams();
        // 获取屏幕宽度，设置为屏幕宽度的70%（更大一些）
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int imageSize = (int) (screenWidth * 0.7);
        params.width = imageSize;
        params.height = imageSize;
        animationImage.setLayoutParams(params);

        // 显示动画视图
        animationView.setVisibility(View.VISIBLE);

        // 启动动画
        animationImage.startAnimation(enterAnimation);

        // 设置点击图片关闭动画
        animationImage.setOnClickListener(v -> hideAnimation());

        // 同时设置整个视图的点击关闭
        animationView.setOnClickListener(v -> hideAnimation());
    }
    
    /**
     * 将颜色变亮指定比例
     * @param color 原始颜色
     * @param factor 变亮因子 (0-1)
     * @return 变亮后的颜色
     */
    private int lightenColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = Math.min(255, (int) (Color.red(color) + (255 - Color.red(color)) * factor));
        int g = Math.min(255, (int) (Color.green(color) + (255 - Color.green(color)) * factor));
        int b = Math.min(255, (int) (Color.blue(color) + (255 - Color.blue(color)) * factor));
        return Color.argb(a, r, g, b);
    }

    private void hideAnimation() {
        Animation exitAnimation = AnimationUtils.loadAnimation(getContext(), R.anim.festival_exit_animation);
        exitAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                animationView.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        animationImage.startAnimation(exitAnimation);
    }
}
