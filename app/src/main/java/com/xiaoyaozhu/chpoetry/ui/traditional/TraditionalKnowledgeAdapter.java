package com.xiaoyaozhu.chpoetry.ui.traditional;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.Target;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.TraditionalFestival;
import com.xiaoyaozhu.chpoetry.bean.SolarTerm;
import com.xiaoyaozhu.chpoetry.bean.TraditionalColor;
import java.util.List;

public class TraditionalKnowledgeAdapter
        extends RecyclerView.Adapter<TraditionalKnowledgeAdapter.ViewHolder> {

    private final List<?> items;
    private final OnItemClickListener listener;

    public TraditionalKnowledgeAdapter(List<?> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_traditional_knowledge, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Object item = items.get(position);

        if (item instanceof TraditionalFestival) {
            TraditionalFestival festival = (TraditionalFestival) item;
            holder.tvTitle.setText(festival.getName());
            holder.tvSubtitle.setText(festival.getDate());
            holder.tvDescription.setText(festival.getDescription());
            
            // 使用Glide加载图片，先清除之前的加载请求
            Glide.with(holder.itemView.getContext())
                    .clear(holder.ivImage);
            Glide.with(holder.itemView.getContext())
                    .load(festival.getImageRes())
                    .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL)
                    .placeholder(festival.getImageRes()) // 设置占位图为正确图片
                    .into(holder.ivImage);
        }
        else if (item instanceof SolarTerm) {
            SolarTerm term = (SolarTerm) item;
            holder.tvTitle.setText(term.getName());
            holder.tvSubtitle.setText(term.getDate());
            holder.tvDescription.setText(term.getDescription());
            
            // 使用Glide加载图片，先清除之前的加载请求
            Glide.with(holder.itemView.getContext())
                    .clear(holder.ivImage);
            Glide.with(holder.itemView.getContext())
                    .load(term.getImageRes())
                    .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL)
                    .placeholder(term.getImageRes()) // 设置占位图为正确图片
                    .into(holder.ivImage);
        }
        else if (item instanceof TraditionalColor) {
            TraditionalColor color = (TraditionalColor) item;
            holder.tvTitle.setText(color.getName());
            holder.tvTitle.setTextSize(20); // 增大标题字体
            holder.tvDescription.setText(color.getDescription());
            
            // 设置颜色色块而不是图片
            try {
                int colorValue = Color.parseColor(color.getColorCode());
                holder.tvSubtitle.setText(color.getColorCode());
                holder.tvSubtitle.setTextColor(colorValue);
                
                // 创建圆角背景
                android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
                drawable.setColor(colorValue);
                drawable.setCornerRadius(24); // 更大的圆角
                holder.ivImage.setBackground(drawable);
                
                // 清除图片资源
                holder.ivImage.setImageDrawable(null);
                
                // 设置色块尺寸为更大的圆角矩形，更有活力
                ViewGroup.LayoutParams params = holder.ivImage.getLayoutParams();
                params.height = 300; // 增加高度到300像素
                holder.ivImage.setLayoutParams(params);
                
                // 设置圆角效果
                holder.ivImage.setClipToOutline(true);
                
                // 添加阴影效果（API 21+）
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    holder.ivImage.setElevation(8f);
                }
            } catch (IllegalArgumentException e) {
                holder.tvSubtitle.setText(color.getColorCode());
                holder.ivImage.setBackgroundColor(Color.GRAY);
            }
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvDescription;
        ImageView ivImage;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            ivImage = itemView.findViewById(R.id.iv_image);
            tvDescription = itemView.findViewById(R.id.tv_description);
        }
    }
    public interface OnItemClickListener {
        void onItemClick(Object item);
    }
}
