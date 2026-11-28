package com.xiaoyaozhu.chpoetry.ui.poet;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;

import java.util.ArrayList;
import java.util.List;

public class PoetWorksAdapter extends RecyclerView.Adapter<PoetWorksAdapter.WorkViewHolder> {
    
    private List<Poem> works = new ArrayList<>();
    private OnWorkClickListener listener;
    
    public interface OnWorkClickListener {
        void onWorkClick(Poem poem);
    }
    
    public void setOnItemClickListener(OnWorkClickListener listener) {
        this.listener = listener;
    }
    
    public void setWorks(List<Poem> works) {
        this.works = works != null ? works : new ArrayList<>();
    }
    
    @NonNull
    @Override
    public WorkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_poet_work, parent, false);
        return new WorkViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull WorkViewHolder holder, int position) {
        Poem poem = works.get(position);
        holder.bind(poem);
    }
    
    @Override
    public int getItemCount() {
        return works.size();
    }
    
    class WorkViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvContent;
        
        public WorkViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_work_title);
            tvContent = itemView.findViewById(R.id.tv_work_content);
        }
        
        public void bind(Poem poem) {
            tvTitle.setText(poem.getTitle());
            
            // 处理作品内容显示
            String content = poem.getContent();
            if (content != null && !content.isEmpty()) {
                // 移除换行符并截取前几行作为预览
                content = content.replace("\r\n", " ").replace("\n", " ");
                if (content.length() > 50) {
                    content = content.substring(0, 50) + "...";
                }
            } else {
                content = "暂无内容";
            }
            tvContent.setText(content);
            
            // 设置点击事件
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onWorkClick(poem);
                }
            });
        }
    }
}