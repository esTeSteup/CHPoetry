package com.xiaoyaozhu.chpoetry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MyPoemAdapter extends RecyclerView.Adapter<MyPoemAdapter.MyPoemViewHolder>{
    private List<MyPoem> poemList;
    private MyPoemAdapter.OnItemClickListener listener;
    private MyPoemAdapter.OnItemLongClickListener longClickListener;
    private Set<Integer> selectedItems = new HashSet<>();
    private boolean isMultiSelectMode = false;

    public MyPoemAdapter(List<MyPoem> poemList, MyPoemAdapter.OnItemClickListener listener, MyPoemAdapter.OnItemLongClickListener longClickListener) {
        this.poemList = poemList;
        this.listener = listener;
        this.longClickListener = longClickListener;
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

    public void clearSelection() {
        selectedItems.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MyPoemAdapter.MyPoemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mypoem_holder_new, parent, false);
        return new MyPoemAdapter.MyPoemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyPoemAdapter.MyPoemViewHolder holder, int position) {
        MyPoem poem = poemList.get(position);

        int index = position + 1;
        // 设置标题、朝代、作者和部分内容
        holder.titleHolder.setText(index + "." + poem.getTitle());
        holder.dynastyHolder.setText(poem.getDynasty());
        holder.authorHolder.setText(poem.getAuthor());
        holder.contentHolder.setText(poem.getContent());

        // 设置选中状态
        if (isMultiSelectMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(selectedItems.contains(poem.getId()));
        } else {
            holder.checkBox.setVisibility(View.GONE);
        }

        // 添加淡入动画
        Animation animation = AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.fade_in);
        animation.setDuration(300);
        animation.setStartOffset(position * 50); // 错开动画时间
        holder.itemView.startAnimation(animation);

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (isMultiSelectMode) {
                toggleSelection(poem.getId());
            } else if (listener != null) {
                listener.onItemClick(poem);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (!isMultiSelectMode && longClickListener != null) {
                longClickListener.onItemLongClick(poem, position);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return poemList.size();
    }

    public void removeItem(int position) {
        // 更新数据集并触发动画
        poemList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, getItemCount()); // 保持位置正确
    }

    public void setPoemList(List<MyPoem> newList) {
        this.poemList = newList;
    }
    static class MyPoemViewHolder extends RecyclerView.ViewHolder {
        TextView titleHolder;
        TextView dynastyHolder;
        TextView authorHolder;
        TextView contentHolder;
        CheckBox checkBox;

        MyPoemViewHolder(View itemView) {
            super(itemView);
            titleHolder = itemView.findViewById(R.id.titleHolder);
            dynastyHolder = itemView.findViewById(R.id.dynastyHolder);
            authorHolder = itemView.findViewById(R.id.authorHolder);
            contentHolder = itemView.findViewById(R.id.contentHolder);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
    //TODO 2025/11/16 点击事件收口到一个接口，参考 CategoryAdapter
    public interface OnItemClickListener {
        void onItemClick(MyPoem poem);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(MyPoem poem, int position);
    }
}
