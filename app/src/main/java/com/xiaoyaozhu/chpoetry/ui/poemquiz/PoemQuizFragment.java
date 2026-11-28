package com.xiaoyaozhu.chpoetry.ui.poemquiz;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.bean.Poet;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.database.QuizRecordHelper;
import com.xiaoyaozhu.chpoetry.databinding.FragmentPoemQuizBinding;
import com.xiaoyaozhu.chpoetry.model.QuizRecord;
import com.xiaoyaozhu.chpoetry.ui.poemdetail.PoemDetailFragment;
import com.xiaoyaozhu.chpoetry.utils.AppEnvHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class PoemQuizFragment extends Fragment {

    private static final String TAG = "PoemQuizFragment";
    private static final int PRELOAD_COUNT = 4;
    private static final int PRELOAD_POET_COUNT = 12;
    private FragmentPoemQuizBinding binding;
    private MyDatabaseHelper dbHelper;
    private QuizRecordHelper recordHelper;
    private QuizViewModel viewModel;
    private ExecutorService executorService;
    private ScheduledExecutorService timerExecutor;
    private ScheduledFuture<?> timerTask;
    private CountDownLatch questionReadyLatch;
    private final Queue<Poem> preloadedPoems = new LinkedList<>();
    private final Queue<Poet> preloadedPoets = new LinkedList<>();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newFixedThreadPool(4);
        timerExecutor = Executors.newSingleThreadScheduledExecutor();
        dbHelper = MyDatabaseHelper.getInstance(requireActivity());
        recordHelper = QuizRecordHelper.getInstance(requireActivity());
        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPoemQuizBinding.inflate(inflater, container, false);

        // 初始化预加载
        preloadQuestions(PRELOAD_COUNT);
        preloadPoets(PRELOAD_POET_COUNT);

        // 设置按钮点击监听
        binding.btnStart.setOnClickListener(v -> startGame());
        binding.tvStartDifficulty.setOnClickListener(v -> showPreGameDifficultyDialog());
        binding.btnRanking.setOnClickListener(v -> gotoRankingFragment());
        binding.btnSubmit.setOnClickListener(v -> checkAnswer());
        binding.btnNext.setOnClickListener(v -> {
            stopTimer();
            loadNewQuestionAsync();
            // 回答后补充一个题目到队列
            preloadQuestions(1);
            preloadPoets(3);
        });
        binding.btnDetail.setOnClickListener(v -> gotoPoemDetailFragment());
        binding.btnDifficulty.setOnClickListener(v -> showInGameDifficultyDialog());
        binding.btnEndGame.setOnClickListener(v -> showEndGameDialog());

        // 设置 RadioButton 点击监听器
        View.OnClickListener radioButtonClickListener = v -> {
            // 清除所有选择
            resetRadioButtonState();

            // 设置当前选择
            RadioButton selectedRb = (RadioButton) v;
            selectedRb.setChecked(true);
        };

        // 为每个 RadioButton 设置监听器
        binding.rbOption1.setOnClickListener(radioButtonClickListener);
        binding.rbOption2.setOnClickListener(radioButtonClickListener);
        binding.rbOption3.setOnClickListener(radioButtonClickListener);
        binding.rbOption4.setOnClickListener(radioButtonClickListener);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 先检查是否有活跃的游戏状态（有当前题目且有答题记录）
        // 如果有则恢复游戏UI，否则显示开始界面
        if (viewModel.getCurrentPoem() != null
                && viewModel.getQuestionCount() > 0) {
            // 有活跃游戏，恢复游戏中的UI状态
            showInGameUI();
            restoreUIState();
            // 恢复统计面板
            if (viewModel.getIsCorrect() != null) {
                updateStatsPanel();
            } else {
                showStatsPanel();
            }
        } else {
            // 无活跃游戏，显示开始前界面
            initPreGameUI();
        }
    }
    
    private void initPreGameUI() {
        // 显示开始前界面
        binding.startSettingsLayout.setVisibility(View.VISIBLE);
        binding.gameButtonsLayout.setVisibility(View.GONE);
        binding.btnStart.setVisibility(View.VISIBLE);
        
        // 隐藏游戏中元素
        binding.cardResult.setVisibility(View.GONE);
        binding.btnNext.setVisibility(View.GONE);
        binding.btnDetail.setVisibility(View.GONE);
        binding.cardStats.setVisibility(View.GONE);
        
        // 隐藏问题和选项区域
        binding.layoutQuestion.setVisibility(View.GONE);
        binding.cardOptions.setVisibility(View.GONE);
        
        // 更新开始前的难度显示
        updatePreGameDifficultyDisplay();
    }
    
    private void showInGameUI() {
        binding.startSettingsLayout.setVisibility(View.GONE);
        binding.gameButtonsLayout.setVisibility(View.VISIBLE);
        binding.btnStart.setVisibility(View.GONE);
        
        // 显示问题和选项区域
        binding.layoutQuestion.setVisibility(View.VISIBLE);
        binding.cardOptions.setVisibility(View.VISIBLE);
    }

    private void startGame() {
        if (!AppEnvHelper.INSTANCE.isPoemLoaded()
                || !AppEnvHelper.INSTANCE.isPoetLoaded()) {
            Toast.makeText(requireActivity(), "先导入诗词数据吧~", Toast.LENGTH_SHORT).show();
            return;
        }
        // 隐藏开始按钮，显示游戏按钮
        showInGameUI();
        
        // 重置游戏状态
        viewModel.resetGame();
        resetRadioButtonState();
        binding.cardResult.setVisibility(View.GONE);
        binding.btnNext.setVisibility(View.GONE);
        binding.btnDetail.setVisibility(View.GONE);
        binding.btnSubmit.setEnabled(true);
        updateScoreDisplay();
        updateTopInfo();
        
        // 显示统计面板
        showStatsPanel();
        
        // 开始加载第一题
        loadNewQuestionAsync();
    }
    
    private void updatePreGameDifficultyDisplay() {
        binding.tvStartDifficulty.setText(viewModel.getDifficulty());
    }
    
    private void showPreGameDifficultyDialog() {
        String[] difficulties = {"简单", "中等", "困难", "无限制"};
        int selected = 1; // 默认选中中等
        
        switch (viewModel.getDifficulty()) {
            case "简单": selected = 0; break;
            case "中等": selected = 1; break;
            case "困难": selected = 2; break;
            case "无限制": selected = 3; break;
        }
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择难度")
                .setSingleChoiceItems(difficulties, selected, (dialog, which) -> {
                    String selectedDifficulty = difficulties[which];
                    viewModel.setDifficulty(selectedDifficulty);
                    updatePreGameDifficultyDisplay();
                    updateTopInfo(); // 更新游戏中的显示
                    dialog.dismiss();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void showInGameDifficultyDialog() {
        String[] difficulties = {"简单", "中等", "困难", "无限制"};
        int selected = 1;
        
        switch (viewModel.getDifficulty()) {
            case "简单": selected = 0; break;
            case "中等": selected = 1; break;
            case "困难": selected = 2; break;
            case "无限制": selected = 3; break;
        }
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择难度")
                .setSingleChoiceItems(difficulties, selected, (dialog, which) -> {
                    String selectedDifficulty = difficulties[which];
                    viewModel.setDifficulty(selectedDifficulty);
                    updateTopInfo();
                    dialog.dismiss();
                    
                    // 重置游戏
                    viewModel.resetGame();
                    resetRadioButtonState();
                    binding.cardResult.setVisibility(View.GONE);
                    binding.btnNext.setVisibility(View.GONE);
                    binding.btnDetail.setVisibility(View.GONE);
                    binding.cardStats.setVisibility(View.GONE);
                    binding.btnSubmit.setEnabled(true);
                    updateScoreDisplay();
                    
                    // 重新加载题目
                    loadNewQuestionAsync();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    private void showEndGameDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("结束游戏")
                .setMessage(String.format("确定要结束游戏吗？\n\n当前得分：%d分\n答题数：%d题\n正确率：%.1f%%", 
                        viewModel.getScore(), 
                        viewModel.getQuestionCount(), 
                        viewModel.getAccuracy() * 100))
                .setPositiveButton("确定结束", (dialog, which) -> endGame())
                .setNegativeButton("继续游戏", null)
                .show();
    }
    
    private void endGame() {
        // 停止计时器
        stopTimer();
        
        // 保存游戏记录
        saveGameRecord();
        
        // 显示游戏结束结果
        showGameResult();
        
        // 返回开始界面
        returnToStartScreen();
    }
    
    private void showGameResult() {
        String resultMessage = String.format("游戏结束！\n\n"
                + "得分：%d分\n"
                + "答题数：%d题\n"
                + "正确数：%d题\n"
                + "正确率：%.1f%%\n"
                + "平均用时：%.1f秒",
                viewModel.getScore(),
                viewModel.getQuestionCount(),
                viewModel.getCorrectAnswers(),
                viewModel.getAccuracy() * 100,
                viewModel.getAverageTimePerQuestion() / 1000.0);
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("游戏结果")
                .setMessage(resultMessage)
                .setPositiveButton("确定", null)
                .show();
    }
    
    private void returnToStartScreen() {
        // 重置游戏状态
        viewModel.resetGame();
        
        // 清理当前题目数据，避免状态混淆
        viewModel.setCurrentPoem(null);
        viewModel.setOptions(new ArrayList<>());
        
        // 显示开始界面
        initPreGameUI();
        
        // 重置UI元素
        resetRadioButtonState();
        binding.cardResult.setVisibility(View.GONE);
        binding.btnNext.setVisibility(View.GONE);
        binding.btnDetail.setVisibility(View.GONE);
        binding.cardStats.setVisibility(View.GONE);
        updateScoreDisplay();
        updateTopInfo();
        
        // 清空诗词内容显示
        binding.tvPoemContent.setText("准备好踏进诗词的世界了吗？");
        binding.rbOption1.setText("选项一");
        binding.rbOption2.setText("选项二");
        binding.rbOption3.setText("选项三");
        binding.rbOption4.setText("选项四");
    }
    
    private void restoreUIState() {
        Poem poem = viewModel.getCurrentPoem();
        List<Poet> poets = viewModel.getOptions();
        Boolean isCorrect = viewModel.getIsCorrect();

        if (poem != null && poets != null && !poets.isEmpty()) {
            // 恢复诗词内容
            binding.tvPoemContent.setText(poem.getContent());

            // 恢复选项
            RadioButton[] radioButtons = {
                    binding.rbOption1,
                    binding.rbOption2,
                    binding.rbOption3,
                    binding.rbOption4
            };

            for (int i = 0; i < radioButtons.length && i < poets.size(); i++) {
                Poet poet = poets.get(i);
                radioButtons[i].setText(poet.getName() + " (" + poet.getDynasty() + ")");
                radioButtons[i].setEnabled(true);
                radioButtons[i].setVisibility(View.VISIBLE);
            }

            // 恢复分数显示
            updateScoreDisplay();

            disableAllRadioButton();

            setResultCard(isCorrect, poem, true);

            // 恢复按钮状态
            binding.btnSubmit.setEnabled(false);
            binding.btnNext.setVisibility(View.VISIBLE);
            binding.btnDetail.setVisibility(View.VISIBLE);
        }
    }

    // 设置结果卡片显示状态
    private void setResultCard(Boolean isCorrect, Poem poem, Boolean isShow) {
        if (isCorrect != null && poem != null) {
            binding.tvResult.setText(isCorrect ? "✓ 回答正确！" :
                    "✗ 正确答案: " + poem.getAuthor() + " (" + poem.getDynasty() + ")");
            binding.tvResult.setTextColor(ContextCompat.getColor(requireContext(),
                    isCorrect ? R.color.poem_back6 : R.color.red));
        }
        if (isShow) {
            binding.cardResult.setVisibility(View.VISIBLE);
        } else {
            binding.cardResult.setVisibility(View.GONE);
        }
    }


    private void loadNewQuestionAsync() {
        if (!AppEnvHelper.INSTANCE.isPoemAndPoetLoaded()) {
            return;
        }
        // 1. 优先从预加载队列获取
        synchronized (preloadedPoems) {
            if (!preloadedPoems.isEmpty()) {
                Poem poem = preloadedPoems.poll();
                Log.d(TAG, "从预加载队列获取题目，剩余: " + preloadedPoems.size());
                processPoem(poem);

                // 当队列低于阈值时触发后台预加载
                if (preloadedPoems.size() < PRELOAD_COUNT / 2) {
                    preloadQuestions(PRELOAD_COUNT - preloadedPoems.size());
                }
                return;
            }
        }

        // 2. 没有预加载题目时实时加载
        showLoadingState();
        executorService.execute(() -> {
            long startTime = System.currentTimeMillis();
            Poem poem = getRandomPoem();
            Log.d(TAG, "实时查询耗时: " + (System.currentTimeMillis() - startTime) + "ms");

            requireActivity().runOnUiThread(() -> {
                processPoem(poem);
                // 触发后台预加载
                preloadQuestions(PRELOAD_COUNT);
            });
        });
    }

    private void processPoem(Poem poem) {
        if (poem == null) {
            Toast.makeText(requireContext(), "加载题目失败", Toast.LENGTH_SHORT).show();
            hideLoadingState();
            return;
        }

        Poet correctPoet = new Poet();
        correctPoet.setId(-1);
        correctPoet.setName(poem.getAuthor());
        correctPoet.setDynasty(poem.getDynasty());

        // 获取干扰项诗人
        List<Poet> poets = getRandomPoetsWithCorrectAnswer(correctPoet);
        if (poets.size() < 4) {
            Toast.makeText(requireContext(), "选项不足", Toast.LENGTH_SHORT).show();
            hideLoadingState();
            return;
        }

        // 保存到ViewModel
        viewModel.setCurrentPoem(poem);
        viewModel.setOptions(poets);
        viewModel.setStartTime(System.currentTimeMillis());

        updateQuestionUI(poem, poets);
        hideLoadingState();
        
        // 只有在有时间限制时才启动计时器
        if (viewModel.getTimeLimit() > 0) {
            startTimer();
        }
    }

    private List<Poet> getRandomPoetsWithCorrectAnswer(Poet correctPoet) {
        // 从数据库获取3个随机诗人
        List<Poet> poets = load3RandomPoets();

        // 确保干扰项不与正确答案重复
        for (Poet poet : poets) {
            if (poet.getName().equals(correctPoet.getName()) && poet.getDynasty().equals(correctPoet.getDynasty())) {
                poet.setName("韩立");
                poet.setDynasty("天南");
                break;
            }
        }

        // 添加正确答案并打乱顺序
        poets.add(correctPoet);
        Collections.shuffle(poets);
        return poets;
    }

    private List<Poet> load3RandomPoets() {
        // 1. 优先从预加载队列获取
        synchronized (preloadedPoets) {
            if (!preloadedPoets.isEmpty()) {
                //从预加载队列获取3个不重复的诗人
                List<Poet> poets = new ArrayList<>();
                Set<Integer> poetIds = new HashSet<>(); // 用于记录已选诗人ID

                while (poets.size() < 3 && !preloadedPoets.isEmpty()) {
                    Poet poet = preloadedPoets.peek(); // 查看但不移除
                    if (poet != null && !poetIds.contains(poet.getId())) {
                        poets.add(preloadedPoets.poll()); // 添加到结果并从队列移除
                        poetIds.add(poet.getId());
                    } else {
                        // 如果重复，移除这个诗人并继续尝试下一个
                        preloadedPoets.poll();
                    }
                }

                Log.d(TAG, "从预加载队列获取诗人，剩余: " + preloadedPoets.size());

                // 当队列低于阈值时触发后台预加载
                if (preloadedPoets.size() < PRELOAD_POET_COUNT / 2) {
                    preloadPoets(PRELOAD_POET_COUNT - preloadedPoets.size());
                }

                // 如果从预加载队列中获取的不够3个，从数据库补充
                if (poets.size() < 3) {
                    List<Poet> additionalPoets = getUniqueRandomPoetsFromDb(3 - poets.size(), poetIds);
                    poets.addAll(additionalPoets);
                }

                return poets;
            } else {
                // 直接从数据库获取3个不重复的随机诗人
                return getUniqueRandomPoetsFromDb(3, new HashSet<>());
            }
        }
    }

    private List<Poet> getUniqueRandomPoetsFromDb(int count, Set<Integer> excludeIds) {
        List<Poet> poets = new ArrayList<>();
        Set<Integer> poetIds = new HashSet<>(excludeIds);

        while (poets.size() < count) {
            Poet poet = dbHelper.getRandomPoet();
            if (poet != null && !poetIds.contains(poet.getId())) {
                poets.add(poet);
                poetIds.add(poet.getId());
            }
        }

        // 触发后台预加载
        preloadPoets(PRELOAD_POET_COUNT);
        return poets;
    }

    private void preloadPoets(int count) {
        if (count <= 0 || executorService.isShutdown() || AppEnvHelper.INSTANCE.isPoetLoaded()) return;

        // 检查当前预加载队列大小，避免过度预加载
        synchronized (preloadedPoets) {
            if (preloadedPoets.size() >= PRELOAD_POET_COUNT * 2) {
                return;
            }
        }

        executorService.execute(() -> {
            for (int i = 0; i < count; i++) {
                Poet poet = dbHelper.getRandomPoet();
                if (poet != null) {
                    synchronized (preloadedPoets) {
                        if (preloadedPoets.size() < PRELOAD_POET_COUNT * 2) {
                            preloadedPoets.add(poet);
                        }
                    }
                    Log.d(TAG, "预加载诗人成功，当前队列大小: " + preloadedPoets.size());
                }
            }
        });
    }

    private void updateQuestionUI(Poem poem, List<Poet> poets) {
        // 重置UI状态
        binding.cardResult.setVisibility(View.GONE);
        binding.btnNext.setVisibility(View.GONE);
        binding.btnDetail.setVisibility(View.GONE);
        resetRadioButtonState();

        // 更新顶部信息
        updateTopInfo();

        // 设置诗词内容
        binding.tvPoemContent.setText(poem.getContent());

        // 更新选项
        RadioButton[] radioButtons = {
                binding.rbOption1,
                binding.rbOption2,
                binding.rbOption3,
                binding.rbOption4
        };

        for (int i = 0; i < radioButtons.length && i < poets.size(); i++) {
            Poet poet = poets.get(i);
            radioButtons[i].setText(poet.getName() + " (" + poet.getDynasty() + ")");
            radioButtons[i].setEnabled(true);
            radioButtons[i].setVisibility(View.VISIBLE);
        }

        updateScoreDisplay();
    }

    private void updateTopInfo() {
        // 更新难度显示
        binding.tvDifficulty.setText("难度: " + viewModel.getDifficulty());
        
        // 更新时间限制显示
        long timeLimit = viewModel.getTimeLimit();
        if (timeLimit > 0) {
            updateTimeDisplay(timeLimit / 1000);
            binding.tvTimer.setVisibility(View.VISIBLE);
        } else {
            binding.tvTimer.setText("∞");
            binding.tvTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.green));
            binding.tvTimer.setVisibility(View.VISIBLE);
        }
    }

    private void updateTimeDisplay(long seconds) {
        binding.tvTimer.setText(seconds + "s");
        // 根据剩余时间改变颜色
        if (seconds <= 10) {
            binding.tvTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.red));
        } else if (seconds <= 20) {
            binding.tvTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.orange));
        } else {
            binding.tvTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.green));
        }
    }

    private void startTimer() {
        stopTimer(); // 先停止之前的计时器
        
        long timeLimit = viewModel.getTimeLimit();
        
        // 如果是无限制模式，不启动计时器
        if (timeLimit <= 0) {
            return;
        }
        
        long interval = 1000; // 1秒更新一次
        
        timerTask = timerExecutor.scheduleAtFixedRate(() -> {
            long elapsed = System.currentTimeMillis() - viewModel.getStartTime();
            long remaining = timeLimit - elapsed;
            
            if (remaining <= 0) {
                // 时间到了，自动判定为错误
                requireActivity().runOnUiThread(() -> {
                    handleTimeout();
                });
                stopTimer();
            } else {
                // 更新UI
                requireActivity().runOnUiThread(() -> {
                    updateTimeDisplay(remaining / 1000);
                });
            }
        }, 0, interval, TimeUnit.MILLISECONDS);
    }
    
    private void stopTimer() {
        if (timerTask != null && !timerTask.isCancelled()) {
            timerTask.cancel(true);
            timerTask = null;
        }
    }
    
    private void handleTimeout() {
        viewModel.setTimedOut(true);
        
        // 记录超时所用的时间
        long timeUsed = System.currentTimeMillis() - viewModel.getStartTime();
        viewModel.addTimeUsed(timeUsed);
        
        viewModel.incrementQuestionCount();
        
        // 显示超时结果
        Poem currentPoem = viewModel.getCurrentPoem();
        setResultCard(false, currentPoem, true);
        viewModel.setIsCorrect(false);
        
        // 更新统计
        updateStatsPanel();
        
        // 禁用所有选项
        disableAllRadioButton();
        binding.btnSubmit.setEnabled(false);
        
        // 显示下一题按钮
        binding.btnNext.setVisibility(View.VISIBLE);
        binding.btnNext.setEnabled(true);
        binding.btnDetail.setVisibility(View.VISIBLE);
        
        Toast.makeText(requireContext(), "时间到！正确答案是: " + 
                currentPoem.getAuthor() + " (" + currentPoem.getDynasty() + ")", 
                Toast.LENGTH_LONG).show();
    }
    private void checkAnswer() {
        if (!AppEnvHelper.INSTANCE.isPoemAndPoetLoaded() || viewModel.getCurrentPoem() == null ||
                viewModel.getOptions().isEmpty()) return;

        // 停止计时器
        stopTimer();
        
        // 记录答题时间
        long timeUsed = System.currentTimeMillis() - viewModel.getStartTime();
        viewModel.addTimeUsed(timeUsed);
        int selectedIndex = -1;
        RadioButton[] radioButtons = {
                binding.rbOption1,
                binding.rbOption2,
                binding.rbOption3,
                binding.rbOption4
        };

        for (int i = 0; i < radioButtons.length; i++) {
            if (radioButtons[i].isChecked()) {
                selectedIndex = i;
                break;
            }
        }

        if (selectedIndex == -1) {
            Toast.makeText(requireContext(), "请选择一个答案", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedIndex >= viewModel.getOptions().size()) {
            Toast.makeText(requireContext(), "无效的选择", Toast.LENGTH_SHORT).show();
            return;
        }

        Poem currentPoem = viewModel.getCurrentPoem();
        Poet selectedPoet = viewModel.getOptions().get(selectedIndex);

        boolean isCorrect = selectedPoet.getName().equals(currentPoem.getAuthor())
                && selectedPoet.getDynasty().equals(currentPoem.getDynasty());

        // 显示结果
        setResultCard(isCorrect, currentPoem, true);

        viewModel.setIsCorrect(isCorrect);
        
        // 更新统计
        if (isCorrect) {
            viewModel.incrementScore();
            viewModel.incrementCorrectAnswers();
        }
        viewModel.incrementQuestionCount();
        updateScoreDisplay();
        
        // 更新统计面板
        updateStatsPanel();

        // 禁用所有选项和提交按钮
        disableAllRadioButton();
        binding.btnSubmit.setEnabled(false);

        // 显示下一题按钮
        binding.btnNext.setVisibility(View.VISIBLE);
        binding.btnNext.setEnabled(true);
        binding.btnDetail.setVisibility(View.VISIBLE);
    }
    
    private void saveGameRecord() {
        QuizRecord record = new QuizRecord(
                viewModel.getScore(),
                viewModel.getQuestionCount(),
                viewModel.getCorrectAnswers(),
                viewModel.getTotalTimeUsed(),
                viewModel.getDifficulty()
        );
        
        long recordId = recordHelper.saveRecord(record);
        if (recordId != -1) {
            Log.d(TAG, "游戏记录保存成功，ID: " + recordId);
            Toast.makeText(requireContext(), "游戏记录已保存！", Toast.LENGTH_SHORT).show();
        } else {
            Log.e(TAG, "游戏记录保存失败");
        }
    }
    
    private void updateStatsPanel() {
        binding.tvAccuracy.setText(String.format("正确率: %.1f%%", viewModel.getAccuracy() * 100));
        binding.tvAvgTime.setText(String.format("平均用时: %.1fs", viewModel.getAverageTimePerQuestion() / 1000.0));
        binding.cardStats.setVisibility(View.VISIBLE);
    }
    
    // 在游戏开始时显示统计面板
    private void showStatsPanel() {
        binding.cardStats.setVisibility(View.VISIBLE);
        updateStatsPanel();
    }
    
    private void showDifficultyDialog() {
        String[] difficulties = {"简单", "中等", "困难", "无限制"};
        int selected = 1; // 默认选中中等
        
        switch (viewModel.getDifficulty()) {
            case "简单": selected = 0; break;
            case "中等": selected = 1; break;
            case "困难": selected = 2; break;
            case "无限制": selected = 3; break;
        }
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择难度")
                .setSingleChoiceItems(difficulties, selected, (dialog, which) -> {
                    String selectedDifficulty = difficulties[which];
                    viewModel.setDifficulty(selectedDifficulty);
                    updateTopInfo();
                    dialog.dismiss();
                    
                    // 重置游戏
                    viewModel.resetGame();
                    resetRadioButtonState();
                    binding.cardResult.setVisibility(View.GONE);
                    binding.btnNext.setVisibility(View.GONE);
                    binding.btnDetail.setVisibility(View.GONE);
                    binding.cardStats.setVisibility(View.GONE);
                    binding.btnSubmit.setEnabled(true);
                    updateScoreDisplay();
                    
                    // 重新加载题目
                    loadNewQuestionAsync();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void updateScoreDisplay() {
        binding.tvScore.setText(String.format("得分: %d/%d", viewModel.getScore(), viewModel.getQuestionCount()));
    }

    private void gotoPoemDetailFragment() {
        Poem poem = viewModel.getCurrentPoem();
        if (poem != null) {
            Poem currentPoem = dbHelper.getPoemById(poem.getId());
            PoemDetailFragment detailFragment = PoemDetailFragment.newInstance(currentPoem);
            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.action_poemQuizFragment_to_poemDetailFragment, detailFragment.getArguments());
        }
    }
    
    private void gotoRankingFragment() {
        NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_poemQuizFragment_to_quizRankingFragment);
    }

    private Poem getRandomPoem() {
        return dbHelper.getRandomPoemQuiz();
    }

    private void preloadQuestions(int count) {
        if (count <= 0 || executorService.isShutdown() || !AppEnvHelper.INSTANCE.isPoemAndPoetLoaded()) return;

        synchronized (preloadedPoems) {
            if (preloadedPoems.size() >= PRELOAD_COUNT * 2) {
                return;
            }
        }

        executorService.execute(() -> {
            for (int i = 0; i < count; i++) {
                Poem poem = getRandomPoem();
                if (poem != null) {
                    synchronized (preloadedPoems) {
                        if (preloadedPoems.size() < PRELOAD_COUNT * 2) {
                            preloadedPoems.add(poem);
                        }
                    }
                    Log.d(TAG, "预加载题目成功，当前队列大小: " + preloadedPoems.size());
                }
            }
        });
    }

    private void showLoadingState() {
        binding.loadingLayout.setVisibility(View.VISIBLE);
        binding.contentLayout.setVisibility(View.GONE);
        setButtonsEnabled(false);
    }

    private void hideLoadingState() {
        binding.loadingLayout.setVisibility(View.GONE);
        binding.contentLayout.setVisibility(View.VISIBLE);
        binding.btnSubmit.setEnabled(true);
    }

    private void setButtonsEnabled(boolean enabled) {
        binding.btnSubmit.setEnabled(enabled);
        binding.btnNext.setEnabled(enabled);
    }

    private void resetRadioButtonState() {
        binding.rbOption1.setChecked(false);
        binding.rbOption2.setChecked(false);
        binding.rbOption3.setChecked(false);
        binding.rbOption4.setChecked(false);
    }

    private void disableAllRadioButton() {
        binding.rbOption1.setEnabled(false);
        binding.rbOption2.setEnabled(false);
        binding.rbOption3.setEnabled(false);
        binding.rbOption4.setEnabled(false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // 清除视图绑定
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // 关闭后台线程,这样首次进入查询耗时1-5ms左右
        if (executorService != null) {
            executorService.shutdownNow();
        }
        
        // 关闭定时器线程
        if (timerExecutor != null) {
            timerExecutor.shutdownNow();
        }
        
        stopTimer();

        preloadedPoems.clear();
        preloadedPoets.clear();

        // 清理绑定
        if (binding != null) {
            binding.rbOption1.setOnClickListener(null);
            binding.rbOption2.setOnClickListener(null);
            binding.rbOption3.setOnClickListener(null);
            binding.rbOption4.setOnClickListener(null);
            binding.btnSubmit.setOnClickListener(null);
            binding.btnNext.setOnClickListener(null);
            binding.btnDetail.setOnClickListener(null);
            binding.btnDifficulty.setOnClickListener(null);
        }
    }
}