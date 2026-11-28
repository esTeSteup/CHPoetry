package com.xiaoyaozhu.chpoetry.ui.traditional;

import android.graphics.drawable.Drawable;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.TraditionalFestival;
import com.xiaoyaozhu.chpoetry.utils.TraditionalFestivalConstants;

import java.util.ArrayList;
import java.util.List;

public class TraditionalFestivalFragment extends Fragment implements TraditionalKnowledgeAdapter.OnItemClickListener {
    private View animationView;
    private ImageView animationImage;
    private TextView animationTitle, animationDate;
    private Animation enterAnimation;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_traditional_list, container, false);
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

        TextView tvEmpty = root.findViewById(R.id.tv_empty);
        RecyclerView recyclerView = root.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<TraditionalFestival> festivals = getFestivalData();
        if(festivals.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            TraditionalKnowledgeAdapter adapter = new TraditionalKnowledgeAdapter(festivals, this);
            recyclerView.setAdapter(adapter);
        }


        return root;
    }

    private List<TraditionalFestival> getFestivalData() {
        return new ArrayList<>(TraditionalFestivalConstants.FESTIVALS);
    }

    @Override
    public void onItemClick(Object item) {
        if (item instanceof TraditionalFestival) {
            TraditionalFestival festival = (TraditionalFestival) item;
            showFestivalAnimation(festival);
        }
    }

    private void showFestivalAnimation(TraditionalFestival festival) {
        // 设置动画内容
        animationTitle.setText(festival.getName());
        animationDate.setText(festival.getDate());

        // 设置图片
        animationImage.setImageResource(festival.getImageRes());

        // 计算图片的显示尺寸
        animationImage.post(() -> {
            // 获取图片的实际宽高比
            Drawable drawable = animationImage.getDrawable();
            if (drawable != null) {
                float aspectRatio = (float)drawable.getIntrinsicWidth() / drawable.getIntrinsicHeight();

                // 设置ImageView的宽度为按比例计算的值
                ViewGroup.LayoutParams params = animationImage.getLayoutParams();
                params.width = (int)(animationImage.getHeight() * aspectRatio);
                animationImage.setLayoutParams(params);
            }
        });

        // 显示动画视图
        animationView.setVisibility(View.VISIBLE);

        // 启动动画
        animationImage.startAnimation(enterAnimation);

        // 设置点击图片关闭动画
        animationImage.setOnClickListener(v -> hideAnimation());

        // 同时设置整个视图的点击关闭
        animationView.setOnClickListener(v -> hideAnimation());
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