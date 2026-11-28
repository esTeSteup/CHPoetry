package com.xiaoyaozhu.chpoetry.ui.options;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.card.MaterialCardView;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.databinding.FragmentAboutAppBinding;
import com.xiaoyaozhu.chpoetry.adapter.MemoryPagerAdapter;

public class AboutAppFragment extends Fragment {

    private FragmentAboutAppBinding binding;
    TextView developerInfo;
    MaterialCardView materialCardView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAboutAppBinding.inflate(inflater, container, false);
        developerInfo = binding.developerInfo;
        materialCardView = binding.memoryCard;
        developerInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean isVisible = materialCardView.getVisibility() == View.VISIBLE;
                if (isVisible) {
                    materialCardView.setVisibility(View.GONE);
                } else {
                    materialCardView.setVisibility(View.VISIBLE);
                }
            }
        });

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 设置应用信息
        binding.appName.setText(getString(R.string.app_name));
        binding.versionName.setText(String.format("版本: %s", "0.98.26"));
        binding.versionCode.setText(String.format("构建号: %s", "1024"));

        // 设置应用描述
        binding.appDescription.setText(R.string.about_app_message);

        // 设置开发者信息
        binding.developerInfo.setText("逍遥竹");

        // 设置联系方式
        binding.contactInfo.setText("2212867378@qq.com");
        binding.contact2Info.setText("es7eSt\nhttps://space.bilibili.com/321539161");

        // 设置版权信息
        binding.copyrightInfo.setText("Copyright © 2026 CHPoetry. All rights reserved.");

        // 在onViewCreated方法中添加
//        ViewPager2 memoryViewPager = binding.memoryViewPager;

        // 设置适配器
//        MemoryPagerAdapter adapter = new MemoryPagerAdapter();
//        memoryViewPager.setAdapter(adapter);

        // 设置页面变换效果
//        memoryViewPager.setPageTransformer(new MarginPageTransformer(16));

        // 可选：设置离屏页面限制
//        memoryViewPager.setOffscreenPageLimit(1);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}