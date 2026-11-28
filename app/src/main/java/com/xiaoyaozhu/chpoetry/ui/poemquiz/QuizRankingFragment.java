package com.xiaoyaozhu.chpoetry.ui.poemquiz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.database.QuizRecordHelper;
import com.xiaoyaozhu.chpoetry.model.QuizRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 排行榜Fragment
 */
public class QuizRankingFragment extends Fragment {
    
    private RecyclerView recyclerView;
    private RankingAdapter adapter;
    private QuizRecordHelper recordHelper;
    private TextView tvBestScore;
    private TextView tvTotalGames;
    private MaterialButton btnClearRecords;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recordHelper = QuizRecordHelper.getInstance(requireContext());
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_quiz_ranking, container, false);
        
        recyclerView = root.findViewById(R.id.recycler_ranking);
        tvBestScore = root.findViewById(R.id.tv_best_score);
        tvTotalGames = root.findViewById(R.id.tv_total_games);
        btnClearRecords = root.findViewById(R.id.btn_clear_records);
        
        setupRecyclerView();
        loadRankingData();
        
        btnClearRecords.setOnClickListener(v -> clearAllRecords());
        
        return root;
    }
    
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RankingAdapter();
        recyclerView.setAdapter(adapter);
    }
    
    private void loadRankingData() {
        List<QuizRecord> records = recordHelper.getAllRecords();
        
        // 更新统计信息
        if (!records.isEmpty()) {
            QuizRecord bestRecord = recordHelper.getBestRecord();
            tvBestScore.setText(String.format("最高分: %d分", bestRecord.getScore()));
        } else {
            tvBestScore.setText("最高分: 0分");
        }
        
        tvTotalGames.setText(String.format("总游戏次数: %d次", records.size()));
        
        // 更新排行榜
        adapter.updateRecords(records);
    }
    
    private void clearAllRecords() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("清除记录")
                .setMessage("确定要清除所有游戏记录吗？此操作不可撤销。")
                .setPositiveButton("确定", (dialog, which) -> {
                    recordHelper.clearAllRecords();
                    loadRankingData();
                    Toast.makeText(requireContext(), "记录已清除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    /**
     * 排行榜适配器
     */
    private static class RankingAdapter extends RecyclerView.Adapter<RankingViewHolder> {
        private List<QuizRecord> records;
        
        public void updateRecords(List<QuizRecord> records) {
            this.records = records;
            notifyDataSetChanged();
        }
        
        @NonNull
        @Override
        public RankingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_quiz_record, parent, false);
            return new RankingViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(@NonNull RankingViewHolder holder, int position) {
            if (records != null && position < records.size()) {
                QuizRecord record = records.get(position);
                holder.bind(record, position + 1);
            }
        }
        
        @Override
        public int getItemCount() {
            return records != null ? records.size() : 0;
        }
    }
    
    /**
     * 排行榜ViewHolder
     */
    private static class RankingViewHolder extends RecyclerView.ViewHolder {
        private TextView tvRank;
        private TextView tvScore;
        private TextView tvTotalQuestions;
        private TextView tvAccuracy;
        private TextView tvTime;
        private TextView tvDate;
//        private TextView tvDifficulty;
        
        public RankingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tv_rank);
            tvScore = itemView.findViewById(R.id.tv_score);
            tvTotalQuestions = itemView.findViewById(R.id.tv_total_questions);
            tvAccuracy = itemView.findViewById(R.id.tv_accuracy);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvDate = itemView.findViewById(R.id.tv_date);
//            tvDifficulty = itemView.findViewById(R.id.tv_difficulty);
        }
        
        public void bind(QuizRecord record, int rank) {
            tvRank.setText(String.valueOf(rank));
            tvScore.setText(String.format("%d分", record.getScore()));
            tvTotalQuestions.setText(String.format("%d题", record.getTotalQuestions()));
            tvAccuracy.setText(String.format("%.1f%%", record.getAccuracy() * 100));
            tvTime.setText(String.format("%.1fs", record.getAverageTimePerQuestion() / 1000.0));
            
            SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(new Date(record.getTimestamp())));
            
//            tvDifficulty.setText(record.getDifficulty());
        }
    }
}