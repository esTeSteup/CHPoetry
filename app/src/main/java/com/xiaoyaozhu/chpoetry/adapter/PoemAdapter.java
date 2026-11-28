package com.xiaoyaozhu.chpoetry.adapter;

import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PoemAdapter extends RecyclerView.Adapter<PoemAdapter.PoemViewHolder> {
    private List<Poem> poemList;
    private OnItemClickListener listener;
    private String[] keywords; // 改为数组存储多个关键字
    private boolean[] searchFields; // 记录哪些字段需要搜索

    public PoemAdapter(List<Poem> poemList, boolean[] searchFields, String[] keywords, OnItemClickListener listener) {
        this.poemList = poemList;
        this.listener = listener;
        this.searchFields = searchFields; // [标题,作者,朝代,内容]
        this.keywords = keywords;
    }

    @NonNull
    @Override
    public PoemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.poem_holder, parent, false);
        return new PoemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PoemViewHolder holder, int position) {
        Poem poem = poemList.get(position);
        int index = position + 1;

        // 设置基础文本
        holder.titleHolder.setText(index + "." + poem.getTitle());
        holder.dynastyHolder.setText(poem.getDynasty());
        holder.authorHolder.setText(poem.getAuthor());
        holder.contentHolder.setText(poem.getContent());

        // 多字段高亮处理
        if (keywords != null) {
            int keywordIndex = 0;

            // 标题高亮
            if (searchFields[0]) {
                if (keywordIndex < keywords.length && keywords[keywordIndex] != null && !keywords[keywordIndex].isEmpty()) {
                    // 获取当前显示的完整文本（带序号）
                    String fullText = holder.titleHolder.getText().toString();

                    // 只对标题部分进行高亮（跳过序号）
                    int titleStart = fullText.indexOf(poem.getTitle());
                    if (titleStart >= 0) {
                        SpannableString spannable = new SpannableString(fullText);
                        Pattern pattern = Pattern.compile(Pattern.quote(keywords[keywordIndex]), Pattern.CASE_INSENSITIVE);
                        Matcher matcher = pattern.matcher(poem.getTitle());

                        while (matcher.find()) {
                            spannable.setSpan(
                                    new ForegroundColorSpan(Color.RED),
                                    titleStart + matcher.start(),
                                    titleStart + matcher.end(),
                                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                            );
                        }
                        holder.titleHolder.setText(spannable);
                    }
                }
                keywordIndex++;
            }

            // 作者高亮
            if (searchFields[1]) {
                if (keywordIndex < keywords.length && keywords[keywordIndex] != null && !keywords[keywordIndex].isEmpty()) {
                    highlightText(holder.authorHolder, poem.getAuthor(), keywords[keywordIndex]);
                }
                keywordIndex++;
            }

            // 朝代高亮
            if (searchFields[2]) {
                if (keywordIndex < keywords.length && keywords[keywordIndex] != null && !keywords[keywordIndex].isEmpty()) {
                    highlightText(holder.dynastyHolder, poem.getDynasty(), keywords[keywordIndex]);
                }
                keywordIndex++;
            }

            // 内容高亮
            if (searchFields[3]) {
                if (keywordIndex < keywords.length && keywords[keywordIndex] != null && !keywords[keywordIndex].isEmpty()) {
                    highlightText(holder.contentHolder, poem.getContent(), keywords[keywordIndex]);
                }
            }
        }

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(poem);
            }
        });
    }

    public void updateData(List<Poem> newPoems, boolean[] newSearchFields, String[] newKeywords) {
        this.poemList = newPoems;
        this.searchFields = newSearchFields;
        this.keywords = newKeywords;
    }

    private void highlightText(TextView textView, String text, String keyword) {
        SpannableString spannable = new SpannableString(text);
        Pattern pattern = Pattern.compile(Pattern.quote(keyword), Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            spannable.setSpan(
                    new ForegroundColorSpan(Color.RED),
                    matcher.start(),
                    matcher.end(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        textView.setText(spannable);
    }

    @Override
    public int getItemCount() {
        return poemList.size();
    }

    static class PoemViewHolder extends RecyclerView.ViewHolder {
        TextView titleHolder;
        TextView dynastyHolder;
        TextView authorHolder;
        TextView contentHolder;

        PoemViewHolder(View itemView) {
            super(itemView);
            titleHolder = itemView.findViewById(R.id.titleHolder);
            dynastyHolder = itemView.findViewById(R.id.dynastyHolder);
            authorHolder = itemView.findViewById(R.id.authorHolder);
            contentHolder = itemView.findViewById(R.id.contentHolder);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(Poem poem);
    }
}
