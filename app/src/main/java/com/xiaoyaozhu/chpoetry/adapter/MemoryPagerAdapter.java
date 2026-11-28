package com.xiaoyaozhu.chpoetry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.xiaoyaozhu.chpoetry.R;
import java.util.ArrayList;
import java.util.List;

public class MemoryPagerAdapter extends RecyclerView.Adapter<MemoryPagerAdapter.ViewHolder> {

    private List<Integer> memoryImages = new ArrayList<>();

    public MemoryPagerAdapter() {
        memoryImages.add(R.drawable.souvenir);
        memoryImages.add(R.drawable.souvenir);
        memoryImages.add(R.drawable.souvenir);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_memory_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.imageView.setImageResource(memoryImages.get(position));
    }

    @Override
    public int getItemCount() {
        return memoryImages.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.memory_image_item);
        }
    }
}