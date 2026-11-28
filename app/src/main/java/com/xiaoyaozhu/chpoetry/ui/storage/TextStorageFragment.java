package com.xiaoyaozhu.chpoetry.ui.storage;

import android.os.Bundle;
import android.text.Editable;
import android.text.Layout;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.xiaoyaozhu.chpoetry.MainActivity;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.adapter.SavedTextAdapter;
import com.xiaoyaozhu.chpoetry.database.TextStorageHelper;
import com.xiaoyaozhu.chpoetry.model.SavedTextItem;
import com.xiaoyaozhu.chpoetry.ui.creativetext.CreativeTextPosterFragment;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 文本存储管理Fragment
 */
public class TextStorageFragment extends Fragment {
    

    private TextInputEditText etSearch;
    private RecyclerView recyclerView;
    private View layoutEmpty;
    private LinearLayout layoutBottomBar;
    private View progressBar;
    private View btnExitSelection;
    private View btnSelectAll;
    private View btnDeleteSelected;
    
    private SavedTextAdapter adapter;
    private TextStorageHelper dbHelper;
    private ExecutorService executorService;
    
    private List<SavedTextItem> allTexts;
    private boolean isSearching = false;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newFixedThreadPool(3);
        dbHelper = TextStorageHelper.getInstance(requireContext());
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_text_storage, container, false);
        
        initViews(root);
        setupRecyclerView();
        setupSearch();
        setupButtons();
        
        loadData();
        
        return root;
    }
    
    private void initViews(View root) {
        etSearch = root.findViewById(R.id.et_search);
        recyclerView = root.findViewById(R.id.recycler_view);
        layoutEmpty = root.findViewById(R.id.layout_empty);
        progressBar = root.findViewById(R.id.progress_bar);
        layoutBottomBar = root.findViewById(R.id.layout_bottom_bar);
        btnExitSelection = root.findViewById(R.id.btn_exit_selection);
        btnSelectAll = root.findViewById(R.id.btn_select_all);
        btnDeleteSelected = root.findViewById(R.id.btn_delete_selected);
    }
    
    private void setupRecyclerView() {
        adapter = new SavedTextAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        
        adapter.setOnItemClickListener(this::onItemClick);
        adapter.setOnItemLongClickListener(this::onItemLongClick);
        adapter.setOnItemSelectedListener(this::onItemSelected);
    }
    
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupButtons() {
        btnExitSelection.setOnClickListener(v -> {
            exitSelectionMode();
        });
        
        btnSelectAll.setOnClickListener(v -> {
            if (adapter.isSelectionMode()) {
                // 检查是否全部选中
                boolean allSelected = adapter.getSelectedItems().size() == adapter.getItemCount() && adapter.getItemCount() > 0;
                if (allSelected) {
                    // 当前是全选状态，点击则取消全选
                    adapter.deselectAll();
                    updateSelectAllButton();
                    updateDeleteButton();
                } else {
                    // 当前不是全选状态，点击则全选
                    adapter.selectAll();
                    updateSelectAllButton();
                    updateDeleteButton();
                }
            } else {
                // 非选择模式下点击全选按钮，进入选择模式并全选
                adapter.setSelectionMode(true);
                adapter.selectAll();
                updateButtonsVisibility();
                updateSelectAllButton();
                updateDeleteButton();
            }
        });
        
        btnDeleteSelected.setOnClickListener(v -> {
            deleteSelectedItems();
        });
    }
    
    private void loadData() {
        showLoading(true);
        
        executorService.execute(() -> {
            allTexts = dbHelper.getAllTexts();
            
            requireActivity().runOnUiThread(() -> {
                showLoading(false);
                adapter.updateData(allTexts);
                updateEmptyState();
                updateSelectAllButton();
            });
        });
    }
    
    private void performSearch(String keyword) {
        if (keyword.isEmpty()) {
            isSearching = false;
            adapter.updateData(allTexts);
        } else {
            isSearching = true;
            executorService.execute(() -> {
                List<SavedTextItem> searchResults = dbHelper.searchTexts(keyword);
                
                requireActivity().runOnUiThread(() -> {
                    adapter.updateData(searchResults);
                    updateEmptyState();
                });
            });
        }
    }
    
    private void onItemClick(SavedTextItem item, int position) {
        if (adapter.isSelectionMode()) {
            // 在选择模式下，点击项目切换选择状态
            if (adapter.isSelected(item)) {
                adapter.deselectItem(item);
            } else {
                adapter.selectItem(item);
            }
            updateSelectAllButton();
            updateDeleteButton();
        } else {
            // 正常模式下，返回到编辑器并加载内容
            loadTextToEditor(item);
        }
    }
    
    private boolean onItemLongClick(SavedTextItem item, int position) {
        // 长按进入选择模式
        if (!adapter.isSelectionMode()) {
            adapter.selectItem(item);
            adapter.setSelectionMode(true);
            updateButtonsVisibility();
            updateSelectAllButton();
            updateDeleteButton();
            return true;
        }
        return false;
    }
    
    private void onItemSelected(SavedTextItem item, boolean isSelected) {
        updateSelectAllButton();
        updateDeleteButton();
    }
    
    private void exitSelectionMode() {
        adapter.setSelectionMode(false);
        adapter.deselectAll();
        updateButtonsVisibility();
        updateSelectAllButton(); // 重置按钮文本
        updateDeleteButton();
    }
    
    private void updateButtonsVisibility() {
        layoutBottomBar.setVisibility(adapter.isSelectionMode() ? View.VISIBLE : View.GONE);
//        btnSelectAll.setVisibility(adapter.isSelectionMode() ? View.VISIBLE : View.GONE);
//        btnDeleteSelected.setVisibility(adapter.isSelectionMode() ? View.VISIBLE : View.GONE);
    }
    
    private void updateSelectAllButton() {
        if (adapter.isSelectionMode()) {
            boolean allSelected = adapter.getSelectedItems().size() == adapter.getItemCount() && adapter.getItemCount() > 0;
            ((com.google.android.material.button.MaterialButton) btnSelectAll).setText(
                    allSelected ? "取消全选" : "全选"
            );
        } else {
            // 非选择模式下重置按钮文本
            ((com.google.android.material.button.MaterialButton) btnSelectAll).setText("全选");
        }
    }
    
    private void updateDeleteButton() {
        boolean hasSelection = !adapter.getSelectedItems().isEmpty();
        btnDeleteSelected.setEnabled(hasSelection);
    }
    
    private void updateEmptyState() {
        boolean isEmpty = adapter.getItemCount() == 0;
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
    
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }
    
    private void loadTextToEditor(SavedTextItem item) {
        // 通过Bundle传递数据
        Bundle args = new Bundle();
        args.putSerializable("savedTextItem", item);
        
        NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_textStorageFragment_to_creativeTextFragment, args);
    }
    
    private void deleteSelectedItems() {
        List<SavedTextItem> selectedItems = adapter.getSelectedItems();
        if (selectedItems.isEmpty()) return;
        
        new AlertDialog.Builder(requireContext())
                .setTitle("删除确认")
                .setMessage("确定要删除选中的 " + selectedItems.size() + " 个项目吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    performDelete(selectedItems);
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void performDelete(List<SavedTextItem> itemsToDelete) {
        executorService.execute(() -> {
            int deletedCount = 0;
            for (SavedTextItem item : itemsToDelete) {
                int result = dbHelper.deleteText(item.getId());
                if (result > 0) {
                    deletedCount++;
                }
            }
            
            final int finalDeletedCount = deletedCount;
            requireActivity().runOnUiThread(() -> {
                // 从列表中移除已删除的项目
                for (SavedTextItem item : itemsToDelete) {
                    int index = allTexts.indexOf(item);
                    if (index >= 0) {
                        allTexts.remove(index);
                    }
                }
                
                adapter.deselectAll();
                adapter.updateData(allTexts);
                updateEmptyState();
                exitSelectionMode();
                
                String message = "已删除 " + finalDeletedCount + " 个项目";
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            });
        });
    }
    
    private void showDeleteAllDialog() {
        if (allTexts == null || allTexts.isEmpty()) {
            Toast.makeText(requireContext(), "没有可删除的项目", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(requireContext())
                .setTitle("清空确认")
                .setMessage("确定要删除所有保存的文本吗？此操作不可恢复！")
                .setPositiveButton("清空", (dialog, which) -> {
                    performDeleteAll();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void performDeleteAll() {
        executorService.execute(() -> {
            // 删除所有项目
            for (SavedTextItem item : allTexts) {
                dbHelper.deleteText(item.getId());
            }
            
            requireActivity().runOnUiThread(() -> {
                allTexts.clear();
                adapter.updateData(allTexts);
                updateEmptyState();
                exitSelectionMode();
                Toast.makeText(requireContext(), "已清空所有文本", Toast.LENGTH_SHORT).show();
            });
        });
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}