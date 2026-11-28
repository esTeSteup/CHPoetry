package com.xiaoyaozhu.chpoetry.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.model.CustomPetal;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 自定义花瓣列表适配器
 */
public class CustomPetalAdapter extends RecyclerView.Adapter<CustomPetalAdapter.ViewHolder> {
    
    private List<CustomPetal> petalList;
    private OnPetalClickListener clickListener;
    private OnPetalDeleteListener deleteListener;
    private CustomPetal selectedPetal; // 当前选中的花瓣
    private String currentUsedPetalId; // 当前使用的花瓣ID
    
    public interface OnPetalClickListener {
        void onPetalClick(CustomPetal petal);
    }
    
    public interface OnPetalDeleteListener {
        void onPetalDelete(CustomPetal petal);
    }
    
    public CustomPetalAdapter(List<CustomPetal> petalList) {
        this.petalList = petalList;
    }
    
    public void setOnPetalClickListener(OnPetalClickListener listener) {
        this.clickListener = listener;
    }
    
    public void setOnPetalDeleteListener(OnPetalDeleteListener listener) {
        this.deleteListener = listener;
    }
    
    public void setSelectedPetal(CustomPetal selectedPetal) {
        this.selectedPetal = selectedPetal;
        notifyDataSetChanged();
    }
    
    public void setCurrentUsedPetalId(String petalId) {
        this.currentUsedPetalId = petalId;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_custom_petal, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomPetal petal = petalList.get(position);
        
        // 设置花瓣预览
        if (petal.getPreview() != null) {
            holder.ivPreview.setImageBitmap(petal.getPreview());
        }
        
        // 设置花瓣名称
        holder.tvName.setText(petal.getName());
        
        // 设置创建时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String timeStr = sdf.format(new Date(petal.getCreateTime()));
        holder.tvDate.setText(timeStr);
        
        // 设置选中状态和使用状态
        if (selectedPetal != null && petal.getId().equals(selectedPetal.getId())) {
            // 当前选中的花瓣
            holder.itemView.setBackgroundColor(android.graphics.Color.parseColor("#E3F2FD")); // 浅蓝色背景
            holder.tvName.setText(petal.getName() + " (已选中)");
        } else if (currentUsedPetalId != null && petal.getId().equals(currentUsedPetalId)) {
            // 当前正在使用的花瓣
            holder.itemView.setBackgroundColor(android.graphics.Color.parseColor("#E8F5E8")); // 浅绿色背景
            holder.tvName.setText(petal.getName() + " (正在使用)");
        } else {
            // 普通花瓣
            holder.itemView.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            holder.tvName.setText(petal.getName());
        }
        
        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onPetalClick(petal);
            }
        });
        
        // 设置删除事件
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onPetalDelete(petal);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return petalList != null ? petalList.size() : 0;
    }
    
    public void updateData(List<CustomPetal> newList) {
        this.petalList = newList;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPreview;
        TextView tvName;
        TextView tvDate;
        ImageButton btnDelete;
        
        ViewHolder(View itemView) {
            super(itemView);
            ivPreview = itemView.findViewById(R.id.iv_petal_preview);
            tvName = itemView.findViewById(R.id.tv_petal_name);
            tvDate = itemView.findViewById(R.id.tv_petal_date);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}