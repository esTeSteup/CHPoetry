package com.xiaoyaozhu.chpoetry.ui.traditional;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;
import java.util.Arrays;
import java.util.List;

public class TraditionalKnowledgeFragment extends Fragment {

    private final String TAG = Constants.TRADITIONAL_FRAGMENT;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_traditional_knowledge, container, false);

        ConstraintLayout rootLayout = root.findViewById(R.id.root_layout_traditional);
        LoadBackgroundUtil.loadBackground(this, rootLayout, TAG);

        setupViewPager(root);
        return root;
    }

    private void setupViewPager(View root) {
        ViewPager2 viewPager = root.findViewById(R.id.view_pager);
        TabLayout tabLayout = root.findViewById(R.id.tab_layout);

        // 创建页面集合
        List<Fragment> fragments = Arrays.asList(
                new TraditionalFestivalFragment(),
                new SolarTermsFragment(),
                new TraditionalColorFragment()
        );

        // 设置适配器
        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return fragments.get(position);
            }

            @Override
            public int getItemCount() {
                return fragments.size();
            }
        });

        // 设置标签标题
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("传统节日"); break;
                case 1: tab.setText("二十四节气"); break;
                case 2: tab.setText("经典颜色"); break;
            }
        }).attach();
    }
}