package com.xiaoyaozhu.chpoetry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.model.SavedTextItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 保存文本列表适配器
 */
public class SavedTextAdapter extends RecyclerView.Adapter<SavedTextAdapter.ViewHolder> {
    
    private List<SavedTextItem> textList;
    private List<SavedTextItem> selectedItems;
    private boolean isSelectionMode;
    private OnItemClickListener itemClickListener;
    private OnItemLongClickListener itemLongClickListener;
    private OnItemSelectedListener itemSelectedListener;
    
    public interface OnItemClickListener {
        void onItemClick(SavedTextItem item, int position);
    }
    
    public interface OnItemLongClickListener {
        boolean onItemLongClick(SavedTextItem item, int position);
    }
    
    public interface OnItemSelectedListener {
        void onItemSelected(SavedTextItem item, boolean isSelected);
    }
    
    public SavedTextAdapter() {
        this.textList = new ArrayList<>();
        this.selectedItems = new ArrayList<>();
        this.isSelectionMode = false;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saved_text, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SavedTextItem item = textList.get(position);
        holder.bind(item, position);
    }
    
    @Override
    public int getItemCount() {
        return textList.size();
    }
    
    public void updateData(List<SavedTextItem> newList) {
        this.textList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public void addItem(SavedTextItem item) {
        textList.add(0, item); // 添加到开头
        notifyItemInserted(0);
    }
    
    public void removeItem(int position) {
        if (position >= 0 && position < textList.size()) {
            SavedTextItem item = textList.get(position);
            if (selectedItems.contains(item)) {
                selectedItems.remove(item);
            }
            textList.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    public void updateItem(int position, SavedTextItem newItem) {
        if (position >= 0 && position < textList.size()) {
            textList.set(position, newItem);
            notifyItemChanged(position);
        }
    }
    
    public List<SavedTextItem> getSelectedItems() {
        return new ArrayList<>(selectedItems);
    }
    
    public boolean isSelected(SavedTextItem item) {
        return selectedItems.contains(item);
    }
    
    public void selectItem(SavedTextItem item) {
        if (!selectedItems.contains(item)) {
            selectedItems.add(item);
            notifyItemChanged(textList.indexOf(item));
            if (itemSelectedListener != null) {
                itemSelectedListener.onItemSelected(item, true);
            }
        }
    }
    
    public void deselectItem(SavedTextItem item) {
        if (selectedItems.remove(item)) {
            notifyItemChanged(textList.indexOf(item));
            if (itemSelectedListener != null) {
                itemSelectedListener.onItemSelected(item, false);
            }
        }
    }
    
    public void selectAll() {
        selectedItems.clear();
        selectedItems.addAll(textList);
        notifyDataSetChanged();
        if (itemSelectedListener != null) {
            for (SavedTextItem item : selectedItems) {
                itemSelectedListener.onItemSelected(item, true);
            }
        }
    }
    
    public void deselectAll() {
        selectedItems.clear();
        notifyDataSetChanged();
        if (itemSelectedListener != null) {
            // 通知所有项目取消选择
            for (SavedTextItem item : textList) {
                itemSelectedListener.onItemSelected(item, false);
            }
        }
    }
    
    public boolean isSelectionMode() {
        return isSelectionMode;
    }
    
    public void setSelectionMode(boolean selectionMode) {
        this.isSelectionMode = selectionMode;
        notifyDataSetChanged();
    }
    
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }
    
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.itemLongClickListener = listener;
    }
    
    public void setOnItemSelectedListener(OnItemSelectedListener listener) {
        this.itemSelectedListener = listener;
    }
    
    class ViewHolder extends RecyclerView.ViewHolder {
        private CheckBox cbSelect;
        private TextView tvTitle;
        private TextView tvPreview;
        private TextView tvCreateTime;
        private TextView tvUpdateTime;
        private Chip chipFont;
        private Chip chipEffects;
        private ImageButton btnMore;
        
        private SimpleDateFormat dateFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSelect = itemView.findViewById(R.id.cb_select);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvPreview = itemView.findViewById(R.id.tv_preview);
            tvCreateTime = itemView.findViewById(R.id.tv_create_time);
            tvUpdateTime = itemView.findViewById(R.id.tv_update_time);
            chipFont = itemView.findViewById(R.id.chip_font);
            chipEffects = itemView.findViewById(R.id.chip_effects);
            btnMore = itemView.findViewById(R.id.btn_more);
        }
        
        public void bind(SavedTextItem item, int position) {
            // 绑定数据
            tvTitle.setText(item.getTitle());
            tvPreview.setText(item.getPreview());
            
            // 格式化时间
            tvCreateTime.setText("创建: " + dateFormat.format(new Date(item.getCreateTime())));
            tvUpdateTime.setText("更新: " + dateFormat.format(new Date(item.getUpdateTime())));
            
            // 设置字体信息
            String fontName = getFontName(item.getFontType());
            chipFont.setText(fontName);
            
            // 设置特效信息
            StringBuilder effects = new StringBuilder();
            if (item.isHasShadow()) effects.append("阴影 ");
            if (item.isHasOutline()) effects.append("描边 ");
            if (item.isHasGlow()) effects.append("发光 ");
            if (item.isHasUnderline()) effects.append("下划线 ");
            if (item.isHasStrikeThrough()) effects.append("删除线 ");
            
            if (effects.length() > 0) {
                chipEffects.setText(effects.toString().trim());
                chipEffects.setVisibility(View.VISIBLE);
            } else {
                chipEffects.setVisibility(View.GONE);
            }
            
            // 设置选择状态
            cbSelect.setVisibility(isSelectionMode ? View.VISIBLE : View.GONE);
            cbSelect.setChecked(selectedItems.contains(item));
            
            // 设置点击事件
            itemView.setOnClickListener(v -> {
                if (isSelectionMode) {
                    toggleSelection(item);
                } else if (itemClickListener != null) {
                    itemClickListener.onItemClick(item, position);
                }
            });
            
            itemView.setOnLongClickListener(v -> {
                if (itemLongClickListener != null) {
                    return itemLongClickListener.onItemLongClick(item, position);
                }
                return false;
            });
            
            cbSelect.setOnClickListener(v -> toggleSelection(item));
            
            btnMore.setOnClickListener(v -> {
                // 显示更多操作菜单
                showContextMenu(item, position);
            });
        }
        
        private void toggleSelection(SavedTextItem item) {
            if (selectedItems.contains(item)) {
                deselectItem(item);
            } else {
                selectItem(item);
            }
        }
        
        private void showContextMenu(SavedTextItem item, int position) {
            // 这里可以在后续实现具体的上下文菜单
            if (itemClickListener != null) {
                itemClickListener.onItemClick(item, position);
            }
        }
        
        private String getFontName(int fontType) {
            switch (fontType) {
                case 1: return "宋体";
                case 2: return "黑体";
                case 3: return "等宽";
                case 4: return "霞鹜文楷";
                case 5: return "粗体";
                default: return "默认";
            }
        }
    }
}