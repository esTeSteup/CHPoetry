package com.xiaoyaozhu.chpoetry.ui.poet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.bean.Poet;
import com.xiaoyaozhu.chpoetry.databinding.FragmentPoetBinding;
import com.xiaoyaozhu.chpoetry.adapter.PoetAdapter;
import com.xiaoyaozhu.chpoetry.ui.poet.PoetDetailFragment;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PoetFragment extends Fragment implements PoetAdapter.OnItemClickListener {

    // region 变量声明
    private FragmentPoetBinding binding;
    private MyDatabaseHelper dbHelper;
    private PoetViewModel poetViewModel;
    private PoetAdapter poetAdapter;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private final String TAG = Constants.POET_FRAGMENT;
    private boolean shouldScrollToTop = false;
    // endregion

    // region 生命周期方法
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        initializeViewModel();
        initializeBinding(inflater, container);
        initializeViews();
        setupObservers();
        setupEventListeners();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cleanupResources();
    }
    // endregion

    // region 初始化方法
    private void initializeViewModel() {
        poetViewModel = new ViewModelProvider(this).get(PoetViewModel.class);
    }

    private void initializeBinding(LayoutInflater inflater, ViewGroup container) {
        binding = FragmentPoetBinding.inflate(inflater, container, false);
    }

    private void initializeViews() {
        initializeBackground();
        initializeDatabase();
        initializeRecyclerView();
    }

    private void initializeBackground() {
        ConstraintLayout rootLayout = binding.getRoot().findViewById(R.id.root_layout_poet);
        LoadBackgroundUtil.loadBackground(this, rootLayout, TAG);
    }

    private void initializeDatabase() {
        dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());
    }

    private void initializeRecyclerView() {
        RecyclerView recyclerView = binding.poetRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        poetAdapter = new PoetAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(poetAdapter);
    }
    // endregion

    // region 观察者和监听器设置
    private void setupObservers() {
        poetViewModel.getPoetList().observe(getViewLifecycleOwner(), poets -> {
            if (poets != null) {
                updatePoetAdapter(poets);
            }
        });
    }

    private void setupEventListeners() {
        setupCheckBoxListeners();
        setupSearchViewListener();
    }

    private void setupCheckBoxListeners() {
        // 允许多选，不需要特殊处理
        binding.poetNameCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
        binding.poetDynastyCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
        binding.poetDescCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
    }

    private void setupSearchViewListener() {
        binding.poetSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }
    // endregion

    // region 数据操作
    private void performSearch(String query) {
        showLoadingState(true);
        executor.execute(() -> {
            List<Poet> poetList = searchPoets(query);
            requireActivity().runOnUiThread(() -> {
                handleSearchResults(poetList);
            });
        });
    }

    private void handleSearchResults(List<Poet> poetList) {
        poetViewModel.setPoetList(poetList);
        shouldScrollToTop = true; // 标记需要滚动到顶部
        updatePoetAdapter(poetList);
        showSearchResultToast(poetList.size());
        showLoadingState(false);
    }

    private void updatePoetAdapter(List<Poet> poets) {
        poetAdapter.updateData(poets);
        poetAdapter.notifyDataSetChanged();
        
        // 只在明确需要时才滚动到顶部(如新搜索)
        if (shouldScrollToTop) {
            binding.poetRecyclerView.scrollToPosition(0);
            shouldScrollToTop = false; // 重置标志
        }
    }
    // endregion

    // region 工具方法
    private List<Poet> searchPoets(String input) {
        boolean searchName = binding.poetNameCb.isChecked();
        boolean searchDynasty = binding.poetDynastyCb.isChecked();
        boolean searchDesc = binding.poetDescCb.isChecked();

        String[] parts = input.split("&");
        SearchConditions conditions = parseSearchConditions(parts, searchName, searchDynasty, searchDesc);

        if (!searchName && !searchDynasty && !searchDesc) {
            return dbHelper.getPoetsByName(input);
        }

        return dbHelper.getPoetsByMultipleConditions(conditions.name, conditions.dynasty, conditions.desc);
    }

    private SearchConditions parseSearchConditions(String[] parts, boolean searchName,
                                                   boolean searchDynasty, boolean searchDesc) {
        SearchConditions conditions = new SearchConditions();
        int partIndex = 0;

        if (searchName && partIndex < parts.length) conditions.name = parts[partIndex++].trim();
        if (searchDynasty && partIndex < parts.length) conditions.dynasty = parts[partIndex++].trim();
        if (searchDesc && partIndex < parts.length) conditions.desc = parts[partIndex++].trim();

        return conditions;
    }

    private void showLoadingState(boolean show) {
        if (show) {
            binding.loadingOverlayPoet.setVisibility(View.VISIBLE);
            binding.loadingTextPoet.setText("加载中");
            binding.progressBarPoet.setVisibility(View.VISIBLE);
        } else {
            binding.loadingOverlayPoet.setVisibility(View.GONE);
        }
    }

    private void showSearchResultToast(int count) {
        Toast.makeText(getActivity(), "数量：" + count, Toast.LENGTH_SHORT).show();
    }

    private void cleanupResources() {
        binding = null;
    }
    // endregion

    // region 事件处理
    @Override
    public void onItemClick(Poet poet) {
        // 跳转到诗人详情页
        PoetDetailFragment detailFragment = PoetDetailFragment.newInstance(poet);
        NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_poetFragment_to_poetDetailFragment, detailFragment.getArguments());
    }
    // endregion

    // region 内部类
    private static class SearchConditions {
        String name = "";
        String dynasty = "";
        String desc = "";
    }
    // endregion
}