package com.xiaoyaozhu.chpoetry.ui.poemdetail;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Category;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.ui.poemedit.PoemEditorFragment;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;
import com.xiaoyaozhu.chpoetry.utils.PetalFallAnimation;
import com.xiaoyaozhu.chpoetry.utils.PoemCardGenerator;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;
import com.xiaoyaozhu.chpoetry.utils.TTSHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;

public class PoemDetailFragment extends Fragment {

    private static final String ARG_POEM = "poem";
    private Poem poem;
    private final String TAG = Constants.POEM_DETAIL_FRAGMENT;
    private View root;
    private NestedScrollView nestedScrollView;
    private FloatingActionButton fabAddToCategory;
    private FloatingActionButton fabReadDetail;
    private boolean isShowAddToCategoryFab;
    private TTSHelper ttsHelper;
    private PetalFallAnimation petalFallAnimation;
    private boolean isPetalAnimationEnabled = false;

    // 背诵模式
    private FloatingActionButton fabRecite;
    private FloatingActionButton fabSharePoem;
    private TextView contentTextView;
    private int recitationLevel = 0;
    private String originalContent;
    private boolean isRecitationMode = false;

    public static PoemDetailFragment newInstance(Poem poem) {
        PoemDetailFragment fragment = new PoemDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_POEM, poem); // 确保 Poem 实现了 Serializable
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_poemdetail, container, false);
        ConstraintLayout rootLayout = root.findViewById(R.id.root_layout_poem_detail);
        LoadBackgroundUtil.loadBackground(this, rootLayout, TAG);
        if (getArguments() != null) {
            // 获取传递的诗词对象
            poem = (Poem) getArguments().getSerializable(ARG_POEM);

            // 在这里显示诗词的详细信息
            TextView titleTextView = root.findViewById(R.id.title_poem_detail);
            titleTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    gotoPoemEditor(poem);
                }
            });

            TextView dynastyTextView = root.findViewById(R.id.dynasty_poem_detail);
            TextView authorTextView = root.findViewById(R.id.author_poem_detail);
            contentTextView = root.findViewById(R.id.content_poem_detail);

            TextView translationTextView = root.findViewById(R.id.translation_poem_detail);
            TextView introTextView = root.findViewById(R.id.intro_poem_detail);
            TextView commentTextView = root.findViewById(R.id.comment_poem_detail);
            TextView annotationTextView = root.findViewById(R.id.annotation_poem_detail);

            if (poem != null) {
                titleTextView.setText(poem.getTitle());
                dynastyTextView.setText(poem.getDynasty());
                authorTextView.setText(poem.getAuthor());
                originalContent = poem.getContent().replace("\r", "");
                contentTextView.setText(originalContent);


                translationTextView.setText(handleTextEmpty(poem.getTranslation()));
                introTextView.setText(handleTextEmpty(poem.getIntro()));
                commentTextView.setText(handleTextEmpty(poem.getComment()));
                annotationTextView.setText(handleTextEmpty(poem.getAnnotation()));
            }
        } else {
            Toast.makeText(requireActivity(), "出错啦~", Toast.LENGTH_SHORT).show();
            // 处理无参数情况（如关闭 Fragment）
        }

        fabAddToCategory = root.findViewById(R.id.fab_add_to_category);
        fabAddToCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG,"onClickFabAddCategory");
                showCategorySelectionDialog(poem);
            }
        });
        
        // 初始化朗读按钮
        fabReadDetail = root.findViewById(R.id.fab_read_detail);
        fabReadDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ttsHelper != null && ttsHelper.isSpeaking()) {
                    // 如果正在朗读，则停止
                    ttsHelper.stop();
                    updateReadButtonState(false);
                    Toast.makeText(requireContext(), "已停止朗读", Toast.LENGTH_SHORT).show();
                } else {
                    // 如果没有在朗读，则开始朗读
                    readCurrentPoem();
                }
            }
        });
        
        // 初始化TTS
        initTTS();
        
        // 初始化花瓣动画
        initPetalAnimation(rootLayout);

         isShowAddToCategoryFab = SettingsManager.isAddToCategoryButtonVisible(requireActivity());
        if (isShowAddToCategoryFab) {
            fabAddToCategory.show();
        } else {
            fabAddToCategory.hide();
        }

        // 同时控制朗读按钮的显示状态
        boolean isReadVisible = SettingsManager.isReadButtonVisible(requireContext());
        if (isReadVisible) {
            fabReadDetail.show();
        } else {
            fabReadDetail.hide();
        }

        nestedScrollView = root.findViewById(R.id.poem_detail_nested_scroll_view);
        setupScrollListener();

        // 初始化背诵按钮
        fabRecite = root.findViewById(R.id.fab_recite);
        if (SettingsManager.isReciteButtonVisible(requireContext())) {
            fabRecite.show();
        } else {
            fabRecite.hide();
        }
        fabRecite.setOnClickListener(v -> toggleRecitation());
        fabRecite.setOnLongClickListener(v -> {
            // 长按退出背诵模式
            exitRecitationMode();
            Toast.makeText(requireContext(), "已退出背诵模式", Toast.LENGTH_SHORT).show();
            return true;
        });

        // 初始化分享卡片按钮
        fabSharePoem = root.findViewById(R.id.fab_share_poem);
        if (SettingsManager.isShareCardButtonVisible(requireContext())) {
            fabSharePoem.show();
        } else {
            fabSharePoem.hide();
        }
        fabSharePoem.setOnClickListener(v -> sharePoemCard());

        return root;
    }

    private void gotoPoemEditor(Poem poem) {
        PoemEditorFragment poemEditorFragment = PoemEditorFragment.newInstance(poem);
        NavController navController = Navigation.findNavController(getActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_poemDetailFragment_to_poemEditorFragment, poemEditorFragment.getArguments());

    }

    private void setupScrollListener() {
        nestedScrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            // 判断是否滚动到底部
            if (isAtBottom()) {
                fabAddToCategory.hide(); // 隐藏 FAB
            } else {
                if (isShowAddToCategoryFab) {
                    fabAddToCategory.show(); // 显示 FAB
                }
            }
        });
    }

    private boolean isAtBottom() {
        // 通过测量子视图高度判断是否到底部
        View child = nestedScrollView.getChildAt(0);
        if (child == null) return false;

        int scrollY = nestedScrollView.getScrollY();
        int height = nestedScrollView.getHeight();
        int childHeight = child.getHeight();

        // 允许 10px 的误差范围
        return (childHeight - (scrollY + height)) <= 10;
    }

    public String handleTextEmpty(String s) {
        if (s.isEmpty() || s.equals("null")) {
            return getString(R.string.default_placeholder);
        } else {
            return s;
        }
    }

    public MyPoem getCurrentPoem() {
        if (poem == null) return null;
        MyPoem myPoem = new MyPoem();
        myPoem.setId(poem.getId());
        myPoem.setRealId(poem.getRealId());
        myPoem.setTitle(poem.getTitle());
        myPoem.setDynasty(poem.getDynasty());
        myPoem.setAuthor(poem.getAuthor());
        myPoem.setAuthorId(poem.getAuthorId());
        myPoem.setKind(poem.getKind());
        myPoem.setContent(poem.getContent());
        myPoem.setTranslation(poem.getTranslation());
        myPoem.setComment(poem.getComment());
        myPoem.setIntro(poem.getIntro());
        myPoem.setAnnotation(poem.getAnnotation());
        myPoem.setPostsCount(poem.getPostsCount());
        myPoem.setSentence("");
        myPoem.setMyTag("");
        return myPoem;
    }

    private void showCategorySelectionDialog(Poem poem) {
        if (getActivity() == null || isDetached()) {
            Log.w(TAG, "Fragment 未附加到 Activity");
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());
                List<Category> categories = dbHelper.getAllCategories();
                List<Integer> linkedIds = dbHelper.getCategoriesIdByPoemId(poem.getId());

                requireActivity().runOnUiThread(() -> {
                    if (categories.isEmpty()) {
                        Toast.makeText(requireContext(), "请前往标签管理创建标签", Toast.LENGTH_LONG).show();
                        return;
                    }

                    CharSequence[] categoryNames = new CharSequence[categories.size()];
                    boolean[] checkedItems = new boolean[categories.size()];
                    for (int i = 0; i < categories.size(); i++) {
                        Category category = categories.get(i);
                        categoryNames[i] = category.getName();
                        checkedItems[i] = linkedIds.contains(category.getId());
                    }

                    AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                    builder.setTitle("管理标签");
                    builder.setMultiChoiceItems(categoryNames, checkedItems,
                            (dialog, which, isChecked) -> checkedItems[which] = isChecked);

                    builder.setPositiveButton("保存", (dialog, which) -> {
                        List<Integer> selectedIds = new ArrayList<>();
                        for (int i = 0; i < checkedItems.length; i++) {
                            if (checkedItems[i]) {
                                selectedIds.add(categories.get(i).getId());
                            }
                        }

                        Executors.newSingleThreadExecutor().execute(() -> {
                            try {
                                dbHelper.updatePoemCategories(poem.getId(), selectedIds);
                                if (!isAdded()) return;
                                String msg = selectedIds.isEmpty()
                                        ? "已移除全部标签"
                                        : "已保存 " + selectedIds.size() + " 个标签";
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show());
                            } catch (Exception e) {
                                Log.e(TAG, "保存失败: ", e);
                                if (isAdded()) {
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(), "保存失败", Toast.LENGTH_SHORT).show());
                                }
                            }
                        });
                    });

                    builder.setNegativeButton("取消", null);
                    builder.show();
                });
            } catch (Exception e) {
                Log.e(TAG, "加载失败: ", e);
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "加载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    /**
     * 初始化花瓣动画
     */
    private void initPetalAnimation(ConstraintLayout rootLayout) {
        // 从设置中读取是否启用诗词详情页的花瓣动画
        isPetalAnimationEnabled = SettingsManager.isPoemDetailPetalEnabled(requireContext());
        
        if (isPetalAnimationEnabled) {
            petalFallAnimation = new PetalFallAnimation(requireContext());
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_PARENT,
                    ConstraintLayout.LayoutParams.MATCH_PARENT
            );
            petalFallAnimation.setLayoutParams(params);
            rootLayout.addView(petalFallAnimation);
            petalFallAnimation.updateParameters(requireContext());
            petalFallAnimation.startAnimation();
        }
    }
    
    /**
     * 初始化TTS
     */
    private void initTTS() {
        // 从设置中获取TTS配置
        String engineName = SettingsManager.getTTSEngine(requireContext());
        float speechRate = SettingsManager.getTTSSpeechRate(requireContext());
        float pitch = SettingsManager.getTTSPitch(requireContext());
        int voiceType = SettingsManager.getTTSVoiceType(requireContext());
        
        // 创建带配置的TTSHelper
        ttsHelper = new TTSHelper(requireContext(), engineName, speechRate, pitch, voiceType);
        ttsHelper.setOnSpeechListener(new TTSHelper.OnSpeechListener() {
            @Override
            public void onSpeechStart() {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "开始朗读", Toast.LENGTH_SHORT).show();
                    updateReadButtonState(true);
                });
            }

            @Override
            public void onSpeechComplete() {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "朗读完成", Toast.LENGTH_SHORT).show();
                    updateReadButtonState(false);
                });
            }

            @Override
            public void onSpeechError(String error) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    updateReadButtonState(false);
                });
            }
        });
    }
    
    /**
     * 朗读当前诗词
     */
    private void readCurrentPoem() {
        if (poem != null) {
            // 构造要朗读的文本：标题 + 朝代 + 作者 + 内容，添加明显的停顿
            StringBuilder textToRead = new StringBuilder();
            
            // 添加标题
            if (poem.getTitle() != null && !poem.getTitle().isEmpty()) {
                textToRead.append("《").append(poem.getTitle()).append("》");
                // 标题后添加明显停顿（使用句号）
                textToRead.append("。。");
            }
            
            // 添加朝代
            if (poem.getDynasty() != null && !poem.getDynasty().isEmpty()) {
                textToRead.append(poem.getDynasty());
                // 朝代后添加中等停顿（使用逗号）
                textToRead.append("，");
            }
            
            // 添加作者
            if (poem.getAuthor() != null && !poem.getAuthor().isEmpty()) {
                textToRead.append(poem.getAuthor());
                // 作者后添加中等停顿（使用逗号）
                textToRead.append("，");
            }
            
            // 添加内容
            if (poem.getContent() != null && !poem.getContent().isEmpty()) {
                textToRead.append(poem.getContent().replace("\r\n", "，，").replace("\n", "，，"));
//                textToRead.append(poem.getContent());
            }
            
            String readableText = textToRead.toString().trim();
            
            if (!readableText.isEmpty()) {
                ttsHelper.speak(readableText);
            } else {
                Toast.makeText(requireContext(), "没有可朗读的内容", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(requireContext(), "诗词数据为空", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * 更新朗读按钮状态
     * @param isReading 是否正在朗读
     */
    private void updateReadButtonState(boolean isReading) {
        if (fabReadDetail != null) {
            if (isReading) {
                // 正在朗读时显示停止图标
                fabReadDetail.setImageResource(R.drawable.ic_stop);
            } else {
                // 未朗读时显示播放图标
                fabReadDetail.setImageResource(R.drawable.ic_volume_up);
            }
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 释放花瓣动画资源
        if (petalFallAnimation != null) {
            View root = getRoot();
            if (root instanceof ConstraintLayout) {
                ((ConstraintLayout) root).removeView(petalFallAnimation);
            }
            petalFallAnimation.release();
            petalFallAnimation = null;
        }
        // 释放TTS资源
        if (ttsHelper != null) {
            ttsHelper.release();
            ttsHelper = null;
        }
    }
    
    public View getRoot() {
        return root;
    }

    // ========== 背诵模式 ==========

    /**
     * 切换背诵遮挡级别：0→1→2→3→4→5→0 循环
     */
    private void toggleRecitation() {
        if (originalContent == null || originalContent.isEmpty()) return;

        recitationLevel = (recitationLevel + 1) % 6;
        isRecitationMode = recitationLevel > 0;

        if (recitationLevel == 0) {
            // 全显示
            contentTextView.setText(originalContent);
            updateReciteIcon();
            return;
        }

        applyRecitationMask(recitationLevel);
        updateReciteIcon();
    }

    /**
     * 退出背诵模式，恢复原文
     */
    private void exitRecitationMode() {
        recitationLevel = 0;
        isRecitationMode = false;
        if (originalContent != null) {
            contentTextView.setText(originalContent);
        }
        updateReciteIcon();
    }

    /**
     * 更新背诵按钮图标（根据级别变化）
     */
    private void updateReciteIcon() {
        if (fabRecite == null) return;
        if (recitationLevel == 0) {
            fabRecite.setImageResource(R.drawable.ic_recite);
        } else {
            fabRecite.setImageResource(R.drawable.ic_recite);
        }
    }

    /**
     * 对诗词正文应用遮挡
     * @param level 遮挡级别 1-5，每级遮挡约 20% 字符
     */
    private void applyRecitationMask(int level) {
        if (originalContent == null) return;

        String[] lines = originalContent.split("\n");
        StringBuilder masked = new StringBuilder();
        Random random = new Random(42); // 固定种子，同一级别每次遮挡一致

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                if (i < lines.length - 1) masked.append("\n");
                continue;
            }

            // 收集可遮挡的字符位置（跳过首字符和标点符号）
            java.util.List<Integer> maskablePositions = new java.util.ArrayList<>();
            for (int j = 1; j < line.length(); j++) {
                char c = line.charAt(j);
                if (isChineseCharacter(c)) {
                    maskablePositions.add(j);
                }
            }

            int totalMaskable = maskablePositions.size();
            int maskCount = (int) Math.ceil(totalMaskable * level * 0.2);
            if (maskCount > totalMaskable) maskCount = totalMaskable;

            // 随机选择要遮挡的位置
            java.util.Set<Integer> maskSet = new java.util.HashSet<>();
            java.util.Collections.shuffle(maskablePositions, random);
            for (int k = 0; k < maskCount; k++) {
                maskSet.add(maskablePositions.get(k));
            }

            // 构建该行的遮罩文本
            for (int j = 0; j < line.length(); j++) {
                if (maskSet.contains(j)) {
                    masked.append("□");
                } else {
                    masked.append(line.charAt(j));
                }
            }

            if (i < lines.length - 1) {
                masked.append("\n");
            }
        }

        contentTextView.setText(masked.toString());
    }

    /**
     * 判断是否为中文字符
     */
    private boolean isChineseCharacter(char c) {
        return Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN;
    }

    // ========== 分享卡片 ==========

    /**
     * 生成诗词卡片并分享
     */
    private void sharePoemCard() {
        if (poem == null) {
            Toast.makeText(requireContext(), "诗词数据为空", Toast.LENGTH_SHORT).show();
            return;
        }

        // 显示生成中提示
        Toast.makeText(requireContext(), "正在生成卡片...", Toast.LENGTH_SHORT).show();

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // 生成卡片 Bitmap
                Bitmap cardBitmap = PoemCardGenerator.generateCard(requireContext(), poem);
                if (cardBitmap == null) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "卡片生成失败", Toast.LENGTH_SHORT).show());
                    return;
                }

                // 保存到相册
                String fileName = "诗词卡片_" + System.currentTimeMillis() + ".jpg";
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/诗词卡片");

                Uri galleryUri = requireContext().getContentResolver()
                        .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (galleryUri != null) {
                    try (java.io.OutputStream out = requireContext().getContentResolver().openOutputStream(galleryUri)) {
                        cardBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out);
                    }
                }

                // 保存到缓存目录（用于分享）
                File cachePath = new File(requireContext().getCacheDir(), "poem_cards");
                cachePath.mkdirs();
                File imageFile = new File(cachePath, "poem_card_share.jpg");
                FileOutputStream fos = new FileOutputStream(imageFile);
                cardBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();

                // 通过 FileProvider 获取 URI 并分享
                Uri contentUri = FileProvider.getUriForFile(requireContext(),
                        requireContext().getPackageName() + ".fileprovider", imageFile);

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("image/jpeg");
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                cardBitmap.recycle();

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "卡片已保存到相册", Toast.LENGTH_SHORT).show();
                    startActivity(Intent.createChooser(shareIntent, "分享诗词卡片"));
                });

            } catch (IOException e) {
                Log.e(TAG, "分享卡片失败", e);
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "操作失败: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }
}
