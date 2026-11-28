package com.xiaoyaozhu.chpoetry.ui.poet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.bean.Poet;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PoetDetailFragment extends Fragment {

    private static final String ARG_POET = "poet";
    private static final String STATE_WORKS_LOADED = "works_loaded";
    
    private Poet poet;
    private MyDatabaseHelper dbHelper;
    private ExecutorService executorService;
    
    // UI组件
    private TextView tvPoetName;
    private TextView tvPoetDynasty;
    private TextView tvPoetLifespan;
    private TextView tvPoetDescription;
    private RecyclerView recyclerPoetWorks;
    private ProgressBar progressBarWorks;
    private TextView tvNoWorks;
    private PoetWorksAdapter worksAdapter;
    
    // 状态管理
    private boolean worksLoaded = false;
    private List<Poem> cachedWorks = null;

    public static PoetDetailFragment newInstance(Poet poet) {
        PoetDetailFragment fragment = new PoetDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_POET, poet);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            poet = (Poet) getArguments().getSerializable(ARG_POET);
        }
        dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());
        executorService = Executors.newSingleThreadExecutor();
        
        // 恢复状态
        if (savedInstanceState != null) {
            worksLoaded = savedInstanceState.getBoolean(STATE_WORKS_LOADED, false);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_poet_detail, container, false);
        
        // 加载背景
        ConstraintLayout rootLayout = root.findViewById(R.id.root_layout_poet_detail);
        LoadBackgroundUtil.loadBackground(this, rootLayout, Constants.POET_FRAGMENT);
        
        // 初始化UI组件
        initViews(root);
        
        // 设置数据
        if (poet != null) {
            setupPoetInfo();
            // 只有在未加载过的情况下才加载作品
            if (!worksLoaded) {
                loadPoetWorks();
            } else {
                // 如果已经加载过，直接显示缓存的数据
                showCachedWorks();
            }
        }
        
        // 设置事件监听
        setupEventListeners();
        
        return root;
    }

    private void initViews(View root) {
        tvPoetName = root.findViewById(R.id.tv_poet_name);
        tvPoetDynasty = root.findViewById(R.id.tv_poet_dynasty);
        tvPoetLifespan = root.findViewById(R.id.tv_poet_lifespan);
        tvPoetDescription = root.findViewById(R.id.tv_poet_description);
        recyclerPoetWorks = root.findViewById(R.id.recycler_poet_works);
        progressBarWorks = root.findViewById(R.id.progress_bar_works);
        tvNoWorks = root.findViewById(R.id.tv_no_works);
        
        // 初始化作品列表
        recyclerPoetWorks.setLayoutManager(new LinearLayoutManager(requireContext()));
        worksAdapter = new PoetWorksAdapter();
        recyclerPoetWorks.setAdapter(worksAdapter);
    }

    private void setupPoetInfo() {
        // 设置诗人姓名
        tvPoetName.setText(poet.getName() != null ? poet.getName() : "未知诗人");
        
        // 设置朝代
        tvPoetDynasty.setText(poet.getDynasty() != null ? poet.getDynasty() : "");
        
        // 设置生卒年
        String lifespan = "";
        if (poet.getBirthYear() != null && !poet.getBirthYear().isEmpty()) {
            lifespan += poet.getBirthYear() + "年";
        }
        if (poet.getDeathYear() != null && !poet.getDeathYear().isEmpty()) {
            if (!lifespan.isEmpty()) lifespan += " - ";
            lifespan += poet.getDeathYear() + "年";
        }
        tvPoetLifespan.setText(lifespan);
        
        // 设置简介
        String description = poet.getDesc();
        if (description == null || description.isEmpty() || "null".equals(description)) {
            description = "暂无详细介绍";
        }
        tvPoetDescription.setText(description);
    }

    private void loadPoetWorks() {
        progressBarWorks.setVisibility(View.VISIBLE);
        recyclerPoetWorks.setVisibility(View.GONE);
        tvNoWorks.setVisibility(View.GONE);
        
        executorService.execute(() -> {
            try {
                // 查询该诗人的5首作品
                List<Poem> works = dbHelper.getPoemsByAuthor(poet.getName(), 5);
                
                requireActivity().runOnUiThread(() -> {
                    progressBarWorks.setVisibility(View.GONE);
                    
                    if (works != null && !works.isEmpty()) {
                        // 缓存数据并标记已加载
                        cachedWorks = works;
                        worksLoaded = true;
                        
                        worksAdapter.setWorks(works);
                        worksAdapter.notifyDataSetChanged();
                        recyclerPoetWorks.setVisibility(View.VISIBLE);
                    } else {
                        tvNoWorks.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    progressBarWorks.setVisibility(View.GONE);
                    tvNoWorks.setVisibility(View.VISIBLE);
                    tvNoWorks.setText("加载作品失败");
                    Toast.makeText(requireContext(), "加载作品失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupEventListeners() {
        
        // 设置作品点击事件
        worksAdapter.setOnItemClickListener(poem -> {
            // 跳转到诗词详情页
            Bundle args = new Bundle();
            args.putSerializable("poem", poem);
            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.action_poetDetailFragment_to_poemDetailFragment, args);
        });
    }

    /**
     * 显示缓存的作品数据
     */
    private void showCachedWorks() {
        if (cachedWorks != null && !cachedWorks.isEmpty()) {
            progressBarWorks.setVisibility(View.GONE);
            worksAdapter.setWorks(cachedWorks);
            worksAdapter.notifyDataSetChanged();
            recyclerPoetWorks.setVisibility(View.VISIBLE);
            tvNoWorks.setVisibility(View.GONE);
        } else {
            progressBarWorks.setVisibility(View.GONE);
            recyclerPoetWorks.setVisibility(View.GONE);
            tvNoWorks.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // 保存加载状态
        outState.putBoolean(STATE_WORKS_LOADED, worksLoaded);
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
        // 清理引用
        cachedWorks = null;
    }
}