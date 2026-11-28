package com.xiaoyaozhu.chpoetry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Category;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private List<Category> categories;
    private final OnCategoryActionListener listener;
    private Set<Integer> selectedItems = new HashSet<>();
    private boolean isMultiSelectMode = false;

    // TODO 2025/11/16 抽象一个带有各种点击事件、删除、多选删除等功能的通用 Adapter
    public CategoryAdapter(List<Category> categories, OnCategoryActionListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.category_holder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.textCategoryName.setText(category.getName());

        // 设置选中状态
        if (isMultiSelectMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(selectedItems.contains(category.getId()));
        } else {
            holder.checkBox.setVisibility(View.GONE);
        }

        holder.buttonEdit.setOnClickListener(v ->
                listener.onEditCategory(category, position)
        );

        holder.buttonDelete.setOnClickListener(v ->
                listener.onDeleteCategory(category, position)
        );


        holder.itemView.setOnClickListener(v -> {
                if (isMultiSelectMode) {
                    toggleSelection(category.getId());
                } else if (listener != null) {
                    listener.onCategoryClick(categories.get(position));
                }
            }
        );

        holder.itemView.setOnLongClickListener(v -> {
            if (!isMultiSelectMode && listener != null) {
                listener.onCategoryLongClick(category, position);
                return true;
            }
            return false;
        });
    }

    public void setMultiSelectMode(boolean multiSelectMode) {
        isMultiSelectMode = multiSelectMode;
        if (!multiSelectMode) {
            selectedItems.clear();
        }
        notifyDataSetChanged();
    }

    public boolean isMultiSelectMode() {
        return isMultiSelectMode;
    }

    public Set<Integer> getSelectedItems() {
        return selectedItems;
    }

    public void toggleSelection(Integer id) {
        if (selectedItems.contains(id)) {
            selectedItems.remove(id);
        } else {
            selectedItems.add(id);
        }
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        // 更新数据集并触发动画
        categories.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount()); // 保持位置正确
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textCategoryName;
        ImageButton buttonEdit, buttonDelete;
        CheckBox checkBox;

        public ViewHolder(View itemView) {
            super(itemView);
            textCategoryName = itemView.findViewById(R.id.textCategoryName);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }

    public interface OnCategoryActionListener {
        void onEditCategory(Category category, int position);
        void onDeleteCategory(Category category, int position);
        void onCategoryClick(Category category);
        void onCategoryLongClick(Category category, int position);
    }
}
