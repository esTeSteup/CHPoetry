package com.xiaoyaozhu.chpoetry.ui.categories;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Category;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.databinding.FragmentCategoriesBinding;
import com.xiaoyaozhu.chpoetry.adapter.CategoryAdapter;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.Executors;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryActionListener {

    private FragmentCategoriesBinding binding;
    private CategoriesViewModel viewModel;
    private CategoryAdapter adapter;
    private MyDatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private FloatingActionButton fabAddCategory;
    private boolean isFabVisible = true;
    private boolean isDeleteOp = false;
    private final String TAG = Constants.CATEGORIES_FRAGMENT;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        ImageView backgroundImage = root.findViewById(R.id.background_image_categories);
        LoadBackgroundUtil.loadCoordinatorBackground(this, backgroundImage, TAG);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 初始化数据库和ViewModel
        dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());
        viewModel = new ViewModelProvider(this).get(CategoriesViewModel.class);

        // 设置RecyclerView
        adapter = new CategoryAdapter(Collections.emptyList(), this);
        binding.recyclerViewCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewCategories.setAdapter(adapter);

        // 观察数据变化
        viewModel.getIsDeleteOp().observe(getViewLifecycleOwner(), isDeleteOp -> {
            this.isDeleteOp = isDeleteOp;
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            adapter.setCategories(categories);
            if (!isDeleteOp) adapter.notifyDataSetChanged();
        });

        viewModel.getCategoriesSize().observe(getViewLifecycleOwner(), categoriesSize -> {
            if (categoriesSize != null && categoriesSize == 0) {
                Toast.makeText(requireActivity(), "空空如也", Toast.LENGTH_SHORT).show();
            }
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
                                    viewModel.deleteCategory(dbHelper, id);
                                }
                                requireActivity().runOnUiThread(() -> {
                                    this.isDeleteOp = false;
                                    adapter.setMultiSelectMode(false);
                                    binding.multiSelectToolbar.setVisibility(View.GONE);
                                    viewModel.loadCategories(dbHelper);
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

        // 加载初始数据
        viewModel.loadCategories(dbHelper);

        // 添加分类按钮
        binding.fabAddCategory.setOnClickListener(v -> showAddCategoryDialog());

        recyclerView = binding.recyclerViewCategories;
        fabAddCategory = binding.fabAddCategory;
        setupRecyclerViewScrollListener();
    }

    // 实现分类操作接口（添加、编辑、删除）
    @Override
    public void onEditCategory(Category category, int position) {
        showEditCategoryDialog(category, position);
    }

    @Override
    public void onDeleteCategory(Category category, int position) {
        showDeleteConfirmDialog(category, position);
    }

    @Override
    public void onCategoryClick(Category category) {
        NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
        Bundle args = new Bundle();
        args.putInt("category_id", category.getId());
        args.putString("category_name", category.getName());
        navController.navigate(R.id.action_categoriesFragment_to_categoryDetailFragment, args);
    }

    @Override
    public void onCategoryLongClick(Category category, int position) {
        if (!adapter.isMultiSelectMode()) {
            adapter.setMultiSelectMode(true);
            binding.multiSelectToolbar.setVisibility(View.VISIBLE);
            adapter.toggleSelection(category.getId());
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

    private void showAddCategoryDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(
                requireContext(),
                R.style.ThemeOverlay_App_MaterialAlertDialog
        );

        // 设置对话框标题和图标
        builder.setTitle("新建标签")
                .setIcon(R.drawable.ic_add);

        // 创建输入框容器
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(
                getResources().getDimensionPixelSize(R.dimen.dialog_padding),
                getResources().getDimensionPixelSize(R.dimen.dialog_padding_top),
                getResources().getDimensionPixelSize(R.dimen.dialog_padding),
                0
        );

        // 创建TextInputLayout并应用样式
        TextInputLayout inputLayout = new TextInputLayout(
                new ContextThemeWrapper(requireContext(), R.style.CustomTextInputLayout),
                null,
                R.style.CustomTextInputLayout
        );
        inputLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        inputLayout.setHint("标签名称");
        inputLayout.setHintTextColor(ContextCompat.getColorStateList(requireContext(), R.color.dark_gray));

        // 创建TextInputEditText并应用样式
        TextInputEditText input = new TextInputEditText(inputLayout.getContext());
        input.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        input.setTextAppearance(R.style.CustomTextInputEditText);
        input.setHint("请输入标签名称");
        input.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.dark_gray));

        inputLayout.addView(input);
        container.addView(inputLayout);

        // 设置对话框视图
        builder.setView(container);

        // 设置按钮
        builder.setPositiveButton("确定", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (validateCategoryName(name)) {
                viewModel.addCategory(dbHelper, name);
            }
        });

        builder.setNegativeButton("取消", null);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setWindowAnimations(R.style.DialogAnimation);

        // 设置对话框背景为白色
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
        dialog.show();

        // 自动弹出键盘
        input.postDelayed(() -> {
            input.requestFocus();
            InputMethodManager imm = (InputMethodManager) requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        }, 100);
    }

    private void showEditCategoryDialog(Category category, int position) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(
                requireContext(),
                R.style.ThemeOverlay_App_MaterialAlertDialog
        );

        // 设置对话框标题和图标
        builder.setTitle("编辑标签")
                .setIcon(R.drawable.ic_edit);

        // 创建输入框容器
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(
                getResources().getDimensionPixelSize(R.dimen.dialog_padding),
                getResources().getDimensionPixelSize(R.dimen.dialog_padding_top),
                getResources().getDimensionPixelSize(R.dimen.dialog_padding),
                0
        );

        // 创建TextInputLayout并应用样式
        TextInputLayout inputLayout = new TextInputLayout(
                new ContextThemeWrapper(requireContext(), R.style.CustomTextInputLayout),
                null,
                R.style.CustomTextInputLayout
        );
        inputLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        inputLayout.setHint("标签名称");
        inputLayout.setHintTextColor(ContextCompat.getColorStateList(requireContext(), R.color.dark_gray));

        // 创建TextInputEditText并应用样式
        TextInputEditText input = new TextInputEditText(inputLayout.getContext());
        input.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        input.setTextAppearance(R.style.CustomTextInputEditText);
        input.setText(category.getName());
        input.setHint("请输入标签名称");
        input.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.dark_gray));
        input.setSelectAllOnFocus(true);

        inputLayout.addView(input);
        container.addView(inputLayout);

        // 设置对话框视图
        builder.setView(container);

        // 设置按钮
        builder.setPositiveButton("保存", null); // 先设为null，后面自定义点击事件
        builder.setNegativeButton("取消", null);
        builder.setNeutralButton("删除", (dialog, which) -> {
            showDeleteConfirmDialog(category, position);
        });

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setOnClickListener(v -> {
                String newName = input.getText().toString().trim();
                if (validateCategoryName(newName)) {
                    category.setName(newName);
                    viewModel.updateCategory(dbHelper, category);
                    dialog.dismiss();
                }
            });

            // 自定义按钮样式
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.poem_back6));
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(requireContext(), R.color.dark_gray));
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                    .setTextColor(ContextCompat.getColor(requireContext(), R.color.red));
        });

        dialog.getWindow().setWindowAnimations(R.style.DialogAnimation);
        // 设置对话框背景为白色
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
        dialog.show();

        // 自动弹出键盘
        input.postDelayed(() -> {
            input.requestFocus();
            InputMethodManager imm = (InputMethodManager) requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        }, 100);
    }

    // 验证标签名称有效性
    private boolean validateCategoryName(String name) {
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "标签名称不能为空", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (name.length() > 20) {
            Toast.makeText(requireContext(), "标签名称不能超过20个字符", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void showDeleteConfirmDialog(Category category, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除标签")
                .setMessage("确定要删除标签 \"" + category.getName() + "\" 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    requireActivity().runOnUiThread(() -> {
                        adapter.removeItem(position);
                    });
                        viewModel.deleteCategory(dbHelper, category);
                    }
                )
                .setNegativeButton("取消", null)
                .show();
    }

    private void setupRecyclerViewScrollListener() {
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                // 只在向上滚动时检测（优化性能）
                if (dy > 0) {
                    if (isAtBottom() && isFabVisible) {
                        fabAddCategory.hide();
                        isFabVisible = false;
                    }
                } else if (dy < 0 && !isFabVisible) {
                    fabAddCategory.show();
                    isFabVisible = true;
                }
            }
        });
    }

    private boolean isAtBottom() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
        int visibleItemCount = layoutManager.getChildCount();
        int totalItemCount = layoutManager.getItemCount();
        int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
        int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();

        // 精确判断条件（防止快速滑动时的误判）
        return (visibleItemCount > 0
                && lastVisibleItemPosition == totalItemCount - 1
                && totalItemCount >= layoutManager.getChildCount());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
