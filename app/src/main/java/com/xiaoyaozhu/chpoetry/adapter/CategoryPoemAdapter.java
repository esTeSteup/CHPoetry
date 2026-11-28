package com.xiaoyaozhu.chpoetry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryPoemAdapter extends RecyclerView.Adapter<CategoryPoemAdapter.ViewHolder> {
    private List<Poem> poemList;
    private final OnDeleteClickListener deleteClickListener;
    private final OnItemClickListener itemClickListener;
    private final OnItemLongClickListener longClickListener;
    private Set<Integer> selectedItems = new HashSet<>();
    private boolean isMultiSelectMode = false;

    //TODO 2025/11/16 点击事件收口到一个接口，参考 CategoryAdapter
    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public interface OnItemClickListener {
        void onItemClick(Poem poem);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Poem poem, int position);
    }



    public CategoryPoemAdapter(List<Poem> poems,
                               OnDeleteClickListener deleteListener,
                               OnItemClickListener itemListener,
                               OnItemLongClickListener longClickListener) {
        this.poemList = poems;
        this.deleteClickListener = deleteListener;
        this.itemClickListener = itemListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.category_poem_holder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Poem poem = poemList.get(position);
        holder.bind(poem);

        // 设置朝代标签背景色
        setDynastyColor(holder.cpDynasty, poem.getDynasty());

        // 设置选中状态
        if (isMultiSelectMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(selectedItems.contains(poem.getId()));
        } else {
            holder.checkBox.setVisibility(View.GONE);
        }

        // 点击整项跳转详情
        holder.itemView.setOnClickListener(v -> {
            if (isMultiSelectMode) {
                toggleSelection(poem.getId());
            } else if (itemClickListener != null) {
                itemClickListener.onItemClick(poem);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (!isMultiSelectMode && longClickListener != null) {
                longClickListener.onItemLongClick(poem, position);
                return true;
            }
            return false;
        });

        // 点击删除按钮
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return poemList.size();
    }

    public void removeItem(int position) {
        poemList.remove(position);
        notifyItemRemoved(position);
    }

    // 批量删除方法
    public void removeItems(Set<Integer> selectedIds) {
        // 记录要删除的位置
        List<Integer> positionsToRemove = new ArrayList<>();
        for (int i = poemList.size() - 1; i >= 0; i--) {
            if (selectedIds.contains(poemList.get(i).getId())) {
                positionsToRemove.add(i);
            }
        }

        // 从后往前删除，避免位置错乱
        for (int position : positionsToRemove) {
            poemList.remove(position);
        }

        notifyDataSetChanged();
        selectedItems.clear();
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

    // 根据朝代设置不同颜色
    private void setDynastyColor(TextView textView, String dynasty) {
        int colorRes = R.color.dynasty_tang; // 默认唐朝颜色

        if (dynasty.contains("唐")) {
            colorRes = R.color.dynasty_tang;
        } else if (dynasty.contains("宋")) {
            colorRes = R.color.dynasty_song;
        } else if (dynasty.contains("汉")) {
            colorRes = R.color.dynasty_han;
        } else if (dynasty.contains("元")) {
            colorRes = R.color.dynasty_yuan;
        } else if (dynasty.contains("明")) {
            colorRes = R.color.dynasty_ming;
        } else if (dynasty.contains("清")) {
            colorRes = R.color.dynasty_qing;
        } else if (dynasty.contains("五代十国")) {
            colorRes = R.color.dynasty_wudaishiguo;
        }

        textView.setBackgroundColor(ContextCompat.getColor(textView.getContext(), colorRes));
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView cpTitle, cpAuthor, cpDynasty, cpPreview;
        ImageButton btnDelete;
        CheckBox checkBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cpTitle = itemView.findViewById(R.id.cp_poem_title);
            cpAuthor = itemView.findViewById(R.id.cp_poem_author);
            cpDynasty = itemView.findViewById(R.id.cp_poem_dynasty);
            cpPreview = itemView.findViewById(R.id.cp_poem_preview);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            checkBox = itemView.findViewById(R.id.cp_checkBox);
        }

        public void bind(Poem poem) {
            cpTitle.setText("《" + poem.getTitle() + "》");
            cpAuthor.setText(poem.getAuthor());
            cpDynasty.setText(poem.getDynasty());

            String dynasty = poem.getDynasty();
            if (dynasty != null && !dynasty.isEmpty()) {
                if (dynasty.length() == 4) {
                    // 四个字在中间加换行（如"魏晋南北朝" -> "魏晋\n南北朝"）
                    cpDynasty.setText(dynasty.substring(0, 2) + "\n" + dynasty.substring(2));
                } else {
                    cpDynasty.setText(dynasty);
                }
            } else {
                cpDynasty.setText("");
            }

            // 设置诗词预览内容（取前两句）
            String content = poem.getContent();
            if (content != null && !content.isEmpty()) {
                String[] lines = content.split("[\n，。]");
                StringBuilder preview = new StringBuilder();
                int count = 0;
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        preview.append(line.trim());
                        if (++count >= 2) break;
                        preview.append("，");
                    }
                }
                cpPreview.setText(preview.toString() + "...");
            } else {
                cpPreview.setText("");
            }
        }
    }
}
