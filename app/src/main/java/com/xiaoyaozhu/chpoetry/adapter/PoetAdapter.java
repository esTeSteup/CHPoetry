package com.xiaoyaozhu.chpoetry.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poet;

import java.util.List;

public class PoetAdapter extends RecyclerView.Adapter<PoetAdapter.PoetViewHolder> {
    private List<Poet> poetList;
    private PoetAdapter.OnItemClickListener listener;

    public PoetAdapter(List<Poet> poetList, PoetAdapter.OnItemClickListener listener) {
        this.poetList = poetList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PoetAdapter.PoetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.poet_holder, parent, false);
        return new PoetAdapter.PoetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PoetAdapter.PoetViewHolder holder, int position) {
        Poet poet = poetList.get(position);

        int index = position + 1;

        holder.nameHolder.setText(index + "." + poet.getName());
        holder.dynastyHolder.setText("<" + poet.getDynasty() + "> ");
        holder.birthHolder.setText(poet.getBirthYear() + "年");
        holder.deathHolder.setText(poet.getDeathYear() + "年");
        holder.descHolder.setText(poet.getDesc());

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(poet); // 调用接口方法
            }
        });
    }

    public void updateData(List<Poet> newPoets) {
        this.poetList = newPoets;
    }

    @Override
    public int getItemCount() {
        return poetList.size();
    }

    static class PoetViewHolder extends RecyclerView.ViewHolder {
        TextView nameHolder;
        TextView dynastyHolder;
        TextView birthHolder;
        TextView deathHolder;
        TextView descHolder;

        PoetViewHolder(View itemView) {
            super(itemView);
            nameHolder = itemView.findViewById(R.id.nameHolder);
            dynastyHolder = itemView.findViewById(R.id.poet_dynastyHolder);
            birthHolder = itemView.findViewById(R.id.birthHolder);
            deathHolder = itemView.findViewById(R.id.deathHolder);
            descHolder = itemView.findViewById(R.id.descHolder);
        }
    }
    public interface OnItemClickListener {
        void onItemClick(Poet poet);
    }
}
