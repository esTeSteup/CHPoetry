package com.xiaoyaozhu.chpoetry.ui.library;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.databinding.FragmentLibraryBinding;
import com.xiaoyaozhu.chpoetry.adapter.PoemAdapter;
import com.xiaoyaozhu.chpoetry.ui.poemdetail.PoemDetailFragment;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LibraryFragment extends Fragment implements PoemAdapter.OnItemClickListener {

    // region 变量声明
    private FragmentLibraryBinding binding;
    private MyDatabaseHelper dbHelper;
    private PoemAdapter poemAdapter;
    private LibraryViewModel libraryViewModel;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private final String TAG = Constants.LIBRARY_FRAGMENT;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private String searchKeyWord = "";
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
        loadInitialData();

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
        libraryViewModel = new ViewModelProvider(this).get(LibraryViewModel.class);
    }

    private void initializeBinding(LayoutInflater inflater, ViewGroup container) {
        binding = FragmentLibraryBinding.inflate(inflater, container, false);
    }

    private void initializeViews() {
        initializeBackground();
        initializeSwipeRefresh();
        initializeDatabase();
        initializeRecyclerView();
    }

    private void initializeBackground() {
        ConstraintLayout rootLayout = binding.getRoot().findViewById(R.id.root_layout_library);
        LoadBackgroundUtil.loadBackground(this, rootLayout, TAG);
    }

    private void initializeSwipeRefresh() {
        swipeRefreshLayout = binding.getRoot().findViewById(R.id.swipe_refresh_layout);
    }

    private void initializeDatabase() {
        dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());
    }

    private void initializeRecyclerView() {
        recyclerView = binding.recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        poemAdapter = new PoemAdapter(new ArrayList<>(), new boolean[4], new String[0], this);
        recyclerView.setAdapter(poemAdapter);
    }
    // endregion

    // region 观察者和监听器设置
    private void setupObservers() {
        observeSearchKeyword();
        observePoemList();
    }

    private void observeSearchKeyword() {
        libraryViewModel.getSearchKeyWord().observe(getViewLifecycleOwner(), keyword -> {
            this.searchKeyWord = keyword;
        });
    }

    private void observePoemList() {
        libraryViewModel.getPoemList().observe(getViewLifecycleOwner(), poems -> {
            if (poems != null) {
                updatePoemAdapter(poems);
            }
        });
    }

    private void setupEventListeners() {
        setupSwipeRefreshListener();
        setupCheckBoxListeners();
        setupSearchViewListener();
    }

    private void setupSwipeRefreshListener() {
        swipeRefreshLayout.setOnRefreshListener(this::refreshData);
    }

    private void setupCheckBoxListeners() {
        // 复选框保持多选状态，不需要特殊处理
        binding.titleCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
        binding.authorCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
        binding.dynastyCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
        binding.contentCb.setOnCheckedChangeListener((buttonView, isChecked) -> {});
    }

    private void setupSearchViewListener() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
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
    private void loadInitialData() {
        // 可以在这里加载初始数据，比如最近浏览的诗词等
    }

    private void performSearch(String query) {
        showLoadingState(true);
        executor.execute(() -> {
            List<Poem> poemList = searchPoems(query);
            requireActivity().runOnUiThread(() -> {
                handleSearchResults(poemList, query);
            });
        });
    }

    private void handleSearchResults(List<Poem> poemList, String query) {
        libraryViewModel.setPoemList(poemList);
        libraryViewModel.setSearchKeyWord(query);
        shouldScrollToTop = true; // 标记需要滚动到顶部
        updatePoemAdapter(poemList);

        showSearchResultToast(poemList.size());
        showLoadingState(false);
    }

    private void updatePoemAdapter(List<Poem> poems) {
        String[] keywords = searchKeyWord.split("&");
        boolean[] searchFields = getSearchFields();

        poemAdapter.updateData(poems, searchFields, keywords);
        poemAdapter.notifyDataSetChanged();
        
        // 只在明确需要时才滚动到顶部（如新搜索或刷新）
        if (shouldScrollToTop) {
            binding.recyclerView.scrollToPosition(0);
            shouldScrollToTop = false; // 重置标志
        }
    }

    private boolean[] getSearchFields() {
        return new boolean[]{
                binding.titleCb.isChecked(),
                binding.authorCb.isChecked(),
                binding.dynastyCb.isChecked(),
                binding.contentCb.isChecked()
        };
    }

    private void refreshData() {
        showLoadingState(true);
        executor.execute(() -> {
            List<Poem> poemList = searchPoems(searchKeyWord);
            requireActivity().runOnUiThread(() -> {
                handleRefreshResults(poemList);
            });
        });
    }

    private void handleRefreshResults(List<Poem> poemList) {
        libraryViewModel.setPoemList(poemList);
        shouldScrollToTop = true; // 标记需要滚动到顶部
        poemAdapter.notifyDataSetChanged();
        swipeRefreshLayout.setRefreshing(false);
        showSearchResultToast(poemList.size());
        showLoadingState(false);
    }
    // endregion

    // region 工具方法
    private List<Poem> searchPoems(String input) {
        boolean searchTitle = binding.titleCb.isChecked();
        boolean searchAuthor = binding.authorCb.isChecked();
        boolean searchDynasty = binding.dynastyCb.isChecked();
        boolean searchContent = binding.contentCb.isChecked();

        String[] parts = input.split("&");
        SearchConditions conditions = parseSearchConditions(parts, searchTitle, searchAuthor, searchDynasty, searchContent);

        if (!searchTitle && !searchAuthor && !searchDynasty && !searchContent) {
            return dbHelper.getPoemsByTitle(input);
        }

        return dbHelper.getPoemsByMultipleConditions(
                conditions.title, conditions.author, conditions.dynasty, conditions.content
        );
    }

    private SearchConditions parseSearchConditions(String[] parts, boolean searchTitle,
                                                   boolean searchAuthor, boolean searchDynasty,
                                                   boolean searchContent) {
        SearchConditions conditions = new SearchConditions();
        int partIndex = 0;

        if (searchTitle && partIndex < parts.length) conditions.title = parts[partIndex++].trim();
        if (searchAuthor && partIndex < parts.length) conditions.author = parts[partIndex++].trim();
        if (searchDynasty && partIndex < parts.length) conditions.dynasty = parts[partIndex++].trim();
        if (searchContent && partIndex < parts.length) conditions.content = parts[partIndex++].trim();

        return conditions;
    }

    private void showLoadingState(boolean show) {
        if (show) {
            binding.loadingOverlay.setVisibility(View.VISIBLE);
            binding.loadingText.setText("加载中");
            binding.progressBar.setVisibility(View.VISIBLE);
            swipeRefreshLayout.setEnabled(false);
        } else {
            binding.loadingOverlay.setVisibility(View.GONE);
            swipeRefreshLayout.setEnabled(true);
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
    public void onItemClick(Poem poem) {
        navigateToPoemDetail(poem);
    }

    private void navigateToPoemDetail(Poem poem) {
        PoemDetailFragment detailFragment = PoemDetailFragment.newInstance(poem);
        NavController navController = Navigation.findNavController(getActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_libraryFragment_to_poemDetailFragment, detailFragment.getArguments());
    }
    // endregion

    // region 内部类
    private static class SearchConditions {
        String title = "";
        String author = "";
        String dynasty = "";
        String content = "";
    }
    // endregion
}