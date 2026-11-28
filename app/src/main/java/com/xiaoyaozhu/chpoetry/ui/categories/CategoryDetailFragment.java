package com.xiaoyaozhu.chpoetry.ui.categories;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.adapter.CategoryPoemAdapter;
import com.xiaoyaozhu.chpoetry.databinding.FragmentCategoriesBinding;
import com.xiaoyaozhu.chpoetry.databinding.FragmentCategoryDetailBinding;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;

import android.widget.ImageView;
import android.widget.Toast;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;

public class CategoryDetailFragment extends Fragment {
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";
    private RecyclerView recyclerView;
    private CategoryPoemAdapter adapter;
    private MyDatabaseHelper dbHelper;
    private FragmentCategoryDetailBinding binding;
    private final String TAG = Constants.CATEGORY_DETAIL_FRAGMENT;

    public static CategoryDetailFragment newInstance(int categoryId, String categoryName) {
        CategoryDetailFragment fragment = new CategoryDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, categoryName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCategoryDetailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        recyclerView = root.findViewById(R.id.category_recycler_view_poems);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ImageView backgroundImage = root.findViewById(R.id.background_image_categories_detail);
        LoadBackgroundUtil.loadCoordinatorBackground(this, backgroundImage, TAG);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());
        int categoryId = getArguments().getInt(ARG_CATEGORY_ID);
        String categoryName = getArguments().getString(ARG_CATEGORY_NAME);

        // 设置ActionBar标题
        ActionBar actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(categoryName);
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            List<Poem> poems = dbHelper.getPoemsByCategoryId(categoryId);
//            Log.d(TAG, poems.toString());
            requireActivity().runOnUiThread(() -> {
                if (poems.isEmpty()) Toast.makeText(requireActivity(), "空空如也", Toast.LENGTH_SHORT).show();
                adapter = new CategoryPoemAdapter(
                        poems,
                        // 删除按钮点击监听
                        position -> handleDeletePoem(categoryId, poems.get(position).getId(), position),
                        // 列表项点击监听
                        poem -> navigateToPoemDetail(poem),
                        // 列表项长按监听
                        (poem, position) -> onItemLongClick(poem, position)
                );
                recyclerView.setAdapter(adapter);
            });
        });

        // 设置删除按钮点击事件
        binding.deleteButton.setOnClickListener(v -> {
            Set<Integer> selectedIds = adapter.getSelectedItems();
            if (!selectedIds.isEmpty()) {
                new AlertDialog.Builder(requireActivity())
                        .setTitle("删除确认")
                        .setMessage("确定要删除选中的" + selectedIds.size() + "项吗？")
                        .setPositiveButton("确定", (dialog, which) -> {
                            Executors.newSingleThreadExecutor().execute(() -> {
                                for (int id : selectedIds) {
                                    // 从分类中移除诗词
                                    dbHelper.deletePoemCategory(id, categoryId);
                                }
                                requireActivity().runOnUiThread(() -> {
                                    adapter.removeItems(selectedIds);
                                    adapter.setMultiSelectMode(false);
                                    binding.multiSelectToolbar.setVisibility(View.GONE);

                                });
                            });
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });

        // 设置取消按钮点击事件
        binding.cancelButton.setOnClickListener(v -> {
            adapter.setMultiSelectMode(false);
            binding.multiSelectToolbar.setVisibility(View.GONE);
        });
    }
    private void handleDeletePoem(int categoryId, int poemId, int position) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // 从分类中移除诗词
                dbHelper.deletePoemCategory(poemId, categoryId);

                requireActivity().runOnUiThread(() -> {
                    adapter.removeItem(position);
                    Toast.makeText(requireContext(), "已从标签中移除", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "移除失败", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void navigateToPoemDetail(Poem poem) {
        NavController navController = Navigation.findNavController(requireActivity(),
                R.id.nav_host_fragment_content_main);
        Bundle args = new Bundle();
        args.putSerializable("poem", poem);
        navController.navigate(R.id.action_categoryDetailFragment_to_poemDetailFragment, args);
    }

    public void onItemLongClick(Poem poem, int position) {
        if (!adapter.isMultiSelectMode()) {
            adapter.setMultiSelectMode(true);
            binding.multiSelectToolbar.setVisibility(View.VISIBLE);
            adapter.toggleSelection(poem.getId());
            updateSelectedCount();

            // 观察选中项变化
            adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    super.onChanged();
                    updateSelectedCount();
                }
            });
        }
    }

    private void updateSelectedCount() {
        int count = adapter.getSelectedItems().size();
        binding.selectedCount.setText("已选" + count + "项");
        binding.deleteButton.setEnabled(count > 0);
    }
}
