package com.xiaoyaozhu.chpoetry.ui.home;

import static com.google.android.material.internal.ViewUtils.dpToPx;

import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.request.target.CustomViewTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.databinding.FragmentHomeBinding;
import com.xiaoyaozhu.chpoetry.ui.poemdetail.PoemDetailFragment;
import com.xiaoyaozhu.chpoetry.utils.AppEnvHelper;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LeafFallAnimation;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;
import com.xiaoyaozhu.chpoetry.utils.PetalFallAnimation;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;
import com.xiaoyaozhu.chpoetry.utils.TTSHelper;
import com.xiaoyaozhu.chpoetry.utils.UnitUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private MyDatabaseHelper dbHelper;
    private boolean isPoemSet = false;
    private String sentence;
    private Poem currPoem;
    private final String TAG = Constants.HOME_FRAGMENT;
    private PetalFallAnimation petalFallAnimation;
    private LottieAnimationView lottieAnimationLeaf;
    private Handler fdMonitorHandler;
    private Runnable fdMonitorRunnable;
    private TTSHelper ttsHelper;
    private BroadcastReceiver ttsSettingsReceiver;
    private BroadcastReceiver petalSettingsReceiver;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        dbHelper = MyDatabaseHelper.getInstance(requireContext().getApplicationContext());

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        ConstraintLayout rootLayout = root.findViewById(R.id.root_layout_home);
        LoadBackgroundUtil.loadBackground(this, rootLayout, TAG);

        // 初始化原有的Lottie落叶动画
        lottieAnimationLeaf = binding.leafFallingAnimationViewHome;
        lottieAnimationLeaf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                lottieAnimationLeaf.playAnimation();
            }
        });
        
        // 初始化桃花飘落动画
        petalFallAnimation = new PetalFallAnimation(requireContext());
        ConstraintLayout.LayoutParams petalParams = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.MATCH_PARENT
        );
        petalFallAnimation.setLayoutParams(petalParams);
        binding.rootLayoutHome.addView(petalFallAnimation);
        
        // 立即更新动画参数以应用用户设置
        if (petalFallAnimation != null) {
            petalFallAnimation.updateParameters(requireContext());
        }

        final TextView sentenceView = binding.sentenceHome;
        homeViewModel.getSentence().observe(getViewLifecycleOwner(), sentenceView::setText);

        final TextView authorView = binding.authorHome;
        homeViewModel.getAuthor().observe(getViewLifecycleOwner(), text -> {
            binding.authorHome.setText(text);
            // 优化模式下标题独立一行，去掉作者后面的 " · " 分隔符
            String optimizedAuthor = text != null ? text.replaceAll("\\s*·\\s*$", "") : text;
            binding.authorHomeOptimized.setText(optimizedAuthor);
        });

        final TextView dynastyView = binding.dynastyHome;
        homeViewModel.getDynasty().observe(getViewLifecycleOwner(), text -> {
            binding.dynastyHome.setText(text);
            binding.dynastyHomeOptimized.setText(text);
        });

        final TextView titleView = binding.titleHome;
        homeViewModel.getTitle().observe(getViewLifecycleOwner(), text -> {
            binding.titleHome.setText(text);
            binding.titleHomeOptimized.setText(text);
        });

        if (!isPoemSet) {
            setRandomPoem(homeViewModel);
            isPoemSet = true;
        }

        final TextView dateView = binding.timeDate;
        homeViewModel.getDate().observe(getViewLifecycleOwner(), dateView::setText);

        final TextView seasonView = binding.timeSeason;
        homeViewModel.getSeason().observe(getViewLifecycleOwner(), seasonView::setText);

        final TextView solarTermsView = binding.solarTerms;
        homeViewModel.getSolarTerms().observe(getViewLifecycleOwner(), solarTermsView::setText);

        final TextView lunarCalenderView = binding.lunarCalender;
        homeViewModel.getLunarCalender().observe(getViewLifecycleOwner(), lunarCalenderView::setText);

        final FloatingActionButton refreshFab = binding.fabRefresh;
        refreshFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 检查是否启用点击落叶动画
                if (SettingsManager.isLeafClickAnimationEnabled(requireContext()) && lottieAnimationLeaf != null) {
                    lottieAnimationLeaf.playAnimation();
                }
                
                // 检查是否启用诗词切换动画
                if (SettingsManager.isPoemSwitchAnimationEnabled(requireContext())) {
                    animateRefreshPoem(homeViewModel);
                } else {
                    // 不带动画直接刷新
                    setRandomPoem(homeViewModel);
                }
            }
        });

        // 初始化TTS
        initTTS();
        
        // 注册TTS设置变化广播接收器
        registerTTSReceiver();
        
        // 注册花瓣动画设置变化广播接收器
        registerPetalReceiver();

        final FloatingActionButton readFab = binding.fabRead;
        readFab.setOnClickListener(new View.OnClickListener() {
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

        final View poemBlock = binding.poemBlock;
        poemBlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                setRandomPoem(homeViewModel);
                onPoemBlockClick();
            }
        });

        homeViewModel.loadSettings(requireContext());
        // 观察FAB显示状态
        homeViewModel.getIsFabVisible().observe(getViewLifecycleOwner(), isVisible -> {
            if (isVisible != null) {
                if (isVisible) {
                    refreshFab.show();
                } else {
                    refreshFab.hide();
                }
                
                // 同时控制朗读按钮的显示状态
                boolean isReadVisible = SettingsManager.isReadButtonVisible(requireContext());
                if (isReadVisible) {
                    readFab.show();
                } else {
                    readFab.hide();
                }
            }
        });
        // 设置文字颜色
        homeViewModel.getTextColors().observe(getViewLifecycleOwner(), textColors -> {
            if (textColors != null) {
                binding.sentenceHome.setTextColor(textColors.poemColor);
                binding.authorHome.setTextColor(textColors.poemColor);
                binding.dynastyHome.setTextColor(textColors.poemColor);
                binding.titleHome.setTextColor(textColors.poemColor);
                binding.authorHomeOptimized.setTextColor(textColors.poemColor);
                binding.dynastyHomeOptimized.setTextColor(textColors.poemColor);
                binding.titleHomeOptimized.setTextColor(textColors.poemColor);

                binding.timeDate.setTextColor(textColors.solarColor);
                binding.timeSeason.setTextColor(textColors.solarColor);
                binding.solarTerms.setTextColor(textColors.solarColor);
                binding.lunarCalender.setTextColor(textColors.solarColor);
            }
        });

        // 应用首页诗词布局样式
        applyPoemLayoutStyle();

        return root;
    }

    /**
     * 根据用户设置切换首页诗词块的布局样式
     * 优化模式：诗句换行均衡 + 标题独立一行
     * 经典模式：原始紧凑布局
     */
    private void applyPoemLayoutStyle() {
        boolean isOptimized = SettingsManager.isHomePoemLayoutOptimized(requireContext());

        if (isOptimized) {
            binding.metadataClassic.setVisibility(View.GONE);
            binding.metadataOptimized.setVisibility(View.VISIBLE);
        } else {
            binding.metadataClassic.setVisibility(View.VISIBLE);
            binding.metadataOptimized.setVisibility(View.GONE);
            // 恢复诗句为经典样式
            binding.sentenceHome.setPadding(0, 0, 0, 0);
            binding.sentenceHome.setLineSpacing(0, 1.0f);
            binding.sentenceHome.setBreakStrategy(0); // BREAK_STRATEGY_SIMPLE
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        // 初始化桃花飘落动画
        if (AppEnvHelper.INSTANCE.isEnablePetalFall() && petalFallAnimation == null) {
            petalFallAnimation = new PetalFallAnimation(requireContext());
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_PARENT,
                    ConstraintLayout.LayoutParams.MATCH_PARENT
            );
            petalFallAnimation.setLayoutParams(params);
            binding.rootLayoutHome.addView(petalFallAnimation);
            // 立即更新动画参数
            petalFallAnimation.updateParameters(requireContext());
        }
    }


    @Override
    public void onResume() {
        super.onResume();

        // 从设置页返回时刷新布局样式
        applyPoemLayoutStyle();

        // 控制桃花飘落动画
        if (AppEnvHelper.INSTANCE.isEnablePetalFall()) {
            if (petalFallAnimation != null) {
                petalFallAnimation.startAnimation();
            }
        } else {
            if (petalFallAnimation != null) {
                petalFallAnimation.stopAnimation();
            }
        }
        
        // 控制原有落叶动画
        if (AppEnvHelper.INSTANCE.isEnableLeafFall()) {
            if (lottieAnimationLeaf != null) {
                lottieAnimationLeaf.setVisibility(View.VISIBLE);
                lottieAnimationLeaf.playAnimation();
            }
        } else {
            if (lottieAnimationLeaf != null) {
                lottieAnimationLeaf.setVisibility(View.GONE);
                lottieAnimationLeaf.pauseAnimation();
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (petalFallAnimation != null) {
            petalFallAnimation.stopAnimation();
        }
        if (lottieAnimationLeaf != null) {
            lottieAnimationLeaf.pauseAnimation();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (petalFallAnimation != null) {
            binding.rootLayoutHome.removeView(petalFallAnimation);
            petalFallAnimation.release();
            petalFallAnimation = null;
        }
        if (lottieAnimationLeaf != null) {
            lottieAnimationLeaf.setVisibility(View.GONE);
            lottieAnimationLeaf.cancelAnimation();
        }

        // 注销TTS设置广播接收器
        unregisterTTSReceiver();
        
        // 注销花瓣动画设置广播接收器
        unregisterPetalReceiver();
        
        // 释放TTS资源
        if (ttsHelper != null) {
            ttsHelper.release();
            ttsHelper = null;
        }

        binding = null;
    }

    public void captureAndShare() {
        // Hide FABs before capturing
        FloatingActionButton refreshFab = binding.fabRefresh;
        boolean wasFabVisible = refreshFab.getVisibility() == View.VISIBLE;
        if (wasFabVisible) {
            refreshFab.setVisibility(View.INVISIBLE);
        }

        // 延迟恢复FAB，确保截图完成
        binding.getRoot().post(() -> {
            try {
                // Get root view and create bitmap
                View rootView = binding.getRoot();
                Bitmap bitmap = createBitmapFromView(rootView);

                if (bitmap != null) {
                    // 并行执行保存和分享
                    CompletableFuture.runAsync(() -> saveImageToGalleryAsync(bitmap))
                            .thenRun(() -> {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "图片已保存到相册", Toast.LENGTH_SHORT).show());
                            });

                    // 主线程立即分享
                    File cacheFile = saveBitmapToCache(bitmap);
                    if (cacheFile != null) {
                        shareImage(cacheFile);
                    }

                    bitmap.recycle(); // 及时释放内存
                }
            } finally {
                // Restore FAB
                if (wasFabVisible && refreshFab != null) {
                    requireActivity().runOnUiThread(() ->
                            refreshFab.setVisibility(View.VISIBLE));
                }
            }
        });
    }

    private Bitmap createBitmapFromView(View view) {
        view.setDrawingCacheEnabled(true);
        view.buildDrawingCache();
        try {
            Bitmap drawingCache = view.getDrawingCache();
            if (drawingCache != null) {
                return Bitmap.createBitmap(drawingCache);
            }
            return null;
        } finally {
            view.setDrawingCacheEnabled(false);
            view.destroyDrawingCache();
        }
    }

    private void saveImageToGalleryAsync(Bitmap bitmap) {
        CompletableFuture.runAsync(() -> {
            boolean saved = saveImageToGallery(bitmap);
            if (saved) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "图片已保存到相册", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private File saveBitmapToCache(Bitmap bitmap) {
        // 使用更快的压缩格式和适当的质量
        File cachePath = requireContext().getExternalCacheDir();
        File file = new File(cachePath, "poetry_share_" + System.currentTimeMillis() + ".jpg");

        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            // 使用JPEG格式，质量80%在文件大小和画质间取得平衡
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
            return file;
        } catch (IOException e) {
            Log.e(TAG, "Failed to save screenshot", e);
            return null;
        }
    }

    /**
     * 保存图片到系统相册
     */
    private boolean saveImageToGallery(Bitmap bitmap) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用 MediaStore
            return saveImageToGalleryAndroid10(bitmap);
        } else {
            // Android 10 以下使用传统方式
            return saveImageToGalleryLegacy(bitmap);
        }
    }

    /**
     * Android 10+ 保存到相册
     */
    @RequiresApi(api = Build.VERSION_CODES.Q)
    private boolean saveImageToGalleryAndroid10(Bitmap bitmap) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.Images.Media.DISPLAY_NAME, "诗词分享_" + System.currentTimeMillis() + ".png");
        contentValues.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/诗词欣赏");

        Uri uri = requireContext().getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);

        if (uri != null) {
            try (OutputStream outputStream = requireContext().getContentResolver().openOutputStream(uri)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
                return true;
            } catch (IOException e) {
                Log.e(TAG, "保存到相册失败", e);
            }
        }
        return false;
    }

    /**
     * Android 10 以下保存到相册
     */
    private boolean saveImageToGalleryLegacy(Bitmap bitmap) {
        String galleryPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).getAbsolutePath();
        File galleryDir = new File(galleryPath, "诗词欣赏");
        if (!galleryDir.exists() && !galleryDir.mkdirs()) {
            return false;
        }

        File file = new File(galleryDir, "诗词分享_" + System.currentTimeMillis() + ".png");

        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);

            // 通知系统相册更新
            requireContext().sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)));
            return true;
        } catch (IOException e) {
            Log.e(TAG, "保存到相册失败", e);
            return false;
        }
    }

    /**
     * 分享逻辑（重构为独立方法）
     */
    private void shareImage(File file) {
        Uri contentUri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", file);
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("image/png");
        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, "分享诗词截图"));
    }

    // 调试用，测试内存泄漏
    private void startFdMonitoring() {
        Log.d("FDMonitor", "Start monitoring FD count");
        fdMonitorHandler = new Handler(Looper.getMainLooper());
        fdMonitorRunnable = new Runnable() {
            @Override
            public void run() {
                int fdCount = getFileDescriptorCount();
                Log.d("FDMonitor", "Current FD count: " + fdCount);

                if (fdCount > 800) { // 接近限制时警告
                    Log.w("FDMonitor", "FD count approaching limit!");
                    // 可以尝试释放资源
                    if (petalFallAnimation != null) {
                        petalFallAnimation.release();
                    }
                }

                // 每 5 秒检查一次
                if (fdMonitorHandler != null) {
                    fdMonitorHandler.postDelayed(this, 5000);
                }
            }
        };
        fdMonitorHandler.post(fdMonitorRunnable);
    }

    private void stopFdMonitoring() {
        if (fdMonitorHandler != null && fdMonitorRunnable != null) {
            fdMonitorHandler.removeCallbacks(fdMonitorRunnable);
            fdMonitorHandler = null;
            fdMonitorRunnable = null;
        }
    }

    /** 获取当前进程的 FD 数量 */
    private int getFileDescriptorCount() {
        File fdDir = new File("/proc/self/fd");
        if (fdDir.exists() && fdDir.isDirectory()) {
            String[] fdList = fdDir.list();
            return fdList != null ? fdList.length : -1;
        }
        return -1;
    }


    public void updateTextColor(Integer type) {
        if (isAdded() && getView() != null) {
            applyTextColor(type);
        }
    }

    private void applyTextColor(Integer type) {
        String colorHex;
        int textColor;

        if (type != null && type == 1) {
            colorHex = SettingsManager.getHomeSolarTextColor(requireContext());
            textColor = Color.parseColor(colorHex);
            binding.timeDate.setTextColor(textColor);
            binding.timeSeason.setTextColor(textColor);
            binding.solarTerms.setTextColor(textColor);
            binding.lunarCalender.setTextColor(textColor);
        } else if (type != null && type == 2){
            colorHex = SettingsManager.getHomePoemTextColor(requireContext());
            textColor = Color.parseColor(colorHex);
            binding.sentenceHome.setTextColor(textColor);
            binding.authorHome.setTextColor(textColor);
            binding.dynastyHome.setTextColor(textColor);
            binding.titleHome.setTextColor(textColor);
            binding.authorHomeOptimized.setTextColor(textColor);
            binding.dynastyHomeOptimized.setTextColor(textColor);
            binding.titleHomeOptimized.setTextColor(textColor);
        } else {
            colorHex = SettingsManager.getHomeTextColor(requireContext());
            textColor = Color.parseColor(colorHex);
            binding.timeDate.setTextColor(textColor);
            binding.timeSeason.setTextColor(textColor);
            binding.solarTerms.setTextColor(textColor);
            binding.lunarCalender.setTextColor(textColor);
            binding.sentenceHome.setTextColor(textColor);
            binding.authorHome.setTextColor(textColor);
            binding.dynastyHome.setTextColor(textColor);
            binding.titleHome.setTextColor(textColor);
            binding.authorHomeOptimized.setTextColor(textColor);
            binding.dynastyHomeOptimized.setTextColor(textColor);
            binding.titleHomeOptimized.setTextColor(textColor);
        }
    }

    public Poem getRandomPoem() {
        return dbHelper.getRandomPoem();
    }

    /**
     * 带动画效果的诗词刷新
     */
    private void animateRefreshPoem(HomeViewModel homeViewModel) {
        if (binding == null) return;
        
        // 获取诗词显示区域
        View poemContainer = binding.poemBlock;
        
        // 获取动画设置
        String animationStyle = SettingsManager.getPoemSwitchAnimationStyle(requireContext());
        int duration = SettingsManager.getPoemSwitchDuration(requireContext());
        
        switch (animationStyle) {
            case "fade": // 淡入淡出
                performFadeAnimation(poemContainer, homeViewModel, duration);
                break;
            case "fade_scale": // 淡入淡出+缩放
                performFadeScaleAnimation(poemContainer, homeViewModel, duration);
                break;
            case "slide": // 滑动切换
                performSlideAnimation(poemContainer, homeViewModel, duration);
                break;
            case "flip": // 翻转效果
                performFlipAnimation(poemContainer, homeViewModel, duration);
                break;
            case "rotate": // 旋转进入
                performRotateAnimation(poemContainer, homeViewModel, duration);
                break;
            default:
                performFadeScaleAnimation(poemContainer, homeViewModel, duration);
                break;
        }
    }
    
    /**
     * 淡入淡出动画
     */
    private void performFadeAnimation(View container, HomeViewModel viewModel, int duration) {
        // 淡出
        container.animate()
                .alpha(0f)
                .setDuration(duration / 2)
                .withEndAction(() -> {
                    setRandomPoem(viewModel);
                    // 淡入
                    container.animate()
                            .alpha(1f)
                            .setDuration(duration / 2)
                            .start();
                })
                .start();
    }
    
    /**
     * 淡入淡出+缩放动画
     */
    private void performFadeScaleAnimation(View container, HomeViewModel viewModel, int duration) {
        // 淡出 + 缩小
        container.animate()
                .alpha(0f)
                .scaleX(0.8f)
                .scaleY(0.8f)
                .setDuration(duration / 2)
                .withEndAction(() -> {
                    setRandomPoem(viewModel);
                    // 淡入 + 放大
                    container.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(duration / 2)
                            .start();
                })
                .start();
    }
    
    /**
     * 滑动动画
     */
    private void performSlideAnimation(View container, HomeViewModel viewModel, int duration) {
        float translationX = container.getWidth();
        // 向左滑出
        container.animate()
                .translationX(-translationX)
                .alpha(0f)
                .setDuration(duration / 2)
                .withEndAction(() -> {
                    setRandomPoem(viewModel);
                    container.setTranslationX(translationX);
                    // 从右侧滑入
                    container.animate()
                            .translationX(0f)
                            .alpha(1f)
                            .setDuration(duration / 2)
                            .start();
                })
                .start();
    }
    
    /**
     * 翻转动画
     */
    private void performFlipAnimation(View container, HomeViewModel viewModel, int duration) {
        // 绕Y轴翻转消失
        container.animate()
                .rotationY(90f)
                .alpha(0f)
                .setDuration(duration / 2)
                .withEndAction(() -> {
                    setRandomPoem(viewModel);
                    container.setRotationY(-90f);
                    container.setAlpha(0f);
                    // 从另一侧翻转出现
                    container.animate()
                            .rotationY(0f)
                            .alpha(1f)
                            .setDuration(duration / 2)
                            .start();
                })
                .start();
    }
    
    /**
     * 旋转动画
     */
    private void performRotateAnimation(View container, HomeViewModel viewModel, int duration) {
        // 旋转缩小消失
        container.animate()
                .rotation(180f)
                .scaleX(0f)
                .scaleY(0f)
                .alpha(0f)
                .setDuration(duration / 2)
                .withEndAction(() -> {
                    setRandomPoem(viewModel);
                    container.setRotation(0f);
                    container.setScaleX(0f);
                    container.setScaleY(0f);
                    container.setAlpha(0f);
                    // 旋转放大出现
                    container.animate()
                            .rotation(0f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .alpha(1f)
                            .setDuration(duration / 2)
                            .start();
                })
                .start();
    }
    
    public void setRandomPoem(HomeViewModel homeViewModel) {
         currPoem = getRandomPoem();
        //Log.d("randomPoem", currPoem.toString());
        if(currPoem != null) {
            String title = "《" + currPoem.getTitle() + "》";
            String author = currPoem.getAuthor() + " · ";
            String dynasty = currPoem.getDynasty() + " · ";
            String content = currPoem.getContent().replace("\r\n","");
            String[] lines = content.split("。");
            Random random = new Random();
            int randomIndex = random.nextInt(lines.length);
            sentence = lines[randomIndex].trim() + "。";
            homeViewModel.updatePoemHome(sentence, author, dynasty, title);
        }
    }

    public MyPoem getCurrentPoem() {
        if(currPoem != null) {
            MyPoem myPoem = new MyPoem();
            myPoem.setId(currPoem.getId());
            myPoem.setRealId(currPoem.getRealId());
            myPoem.setTitle(currPoem.getTitle());
            myPoem.setDynasty(currPoem.getDynasty());
            myPoem.setAuthor(currPoem.getAuthor());
            myPoem.setAuthorId(currPoem.getAuthorId());
            myPoem.setKind(currPoem.getKind());
            myPoem.setContent(currPoem.getContent());
            myPoem.setTranslation(currPoem.getTranslation());
            myPoem.setComment(currPoem.getComment());
            myPoem.setIntro(currPoem.getIntro());
            myPoem.setAnnotation(currPoem.getAnnotation());
            myPoem.setPostsCount(currPoem.getPostsCount());
            myPoem.setSentence(sentence);
            myPoem.setMyTag("");
            return myPoem;
        } else {
            return null;
        }
    }

    private void onPoemBlockClick() {
        if (currPoem != null) {
            PoemDetailFragment detailFragment = PoemDetailFragment.newInstance(currPoem);

            NavController navController = Navigation.findNavController(getActivity(), R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.action_homeFragment_to_poemDetailFragment, detailFragment.getArguments());
        }
    }

    public FragmentHomeBinding getBinding() {
        return binding;
    }

    /**
     * 初始化TTS
     */
    private void initTTS() {
        try {
            // 释放之前的TTS实例
            if (ttsHelper != null) {
                ttsHelper.release();
                ttsHelper = null;
            }
            
            // 从设置中获取TTS配置
            String engineName = SettingsManager.getTTSEngine(requireContext());
            float speechRate = SettingsManager.getTTSSpeechRate(requireContext());
            float pitch = SettingsManager.getTTSPitch(requireContext());
            int voiceType = SettingsManager.getTTSVoiceType(requireContext());
            
            Log.d(TAG, "TTS配置: 引擎=" + engineName + ", 语速=" + speechRate + ", 音调=" + pitch);
            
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
                        Toast.makeText(requireContext(), "朗读错误: " + error, Toast.LENGTH_LONG).show();
                        updateReadButtonState(false);
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "TTS初始化异常", e);
        }
    }
    
    /**
     * 重新初始化TTS（当设置改变时调用）
     */
    public void reinitTTS() {
        initTTS();
        Toast.makeText(requireContext(), "TTS设置已更新", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * 注册TTS设置变化广播接收器
     */
    private void registerTTSReceiver() {
        ttsSettingsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("com.xiaoyaozhu.chpoetry.TTS_SETTINGS_CHANGED".equals(intent.getAction())) {
                    reinitTTS();
                }
            }
        };
        
        IntentFilter filter = new IntentFilter("com.xiaoyaozhu.chpoetry.TTS_SETTINGS_CHANGED");
        requireContext().registerReceiver(ttsSettingsReceiver, filter);
    }
    
    /**
     * 注销TTS设置变化广播接收器
     */
    private void unregisterTTSReceiver() {
        if (ttsSettingsReceiver != null) {
            try {
                requireContext().unregisterReceiver(ttsSettingsReceiver);
            } catch (IllegalArgumentException e) {
                // 接收器可能已经注销
            }
            ttsSettingsReceiver = null;
        }
    }

    /**
     * 检查TTS是否准备就绪
     */
    private boolean isTTSReady() {
        if (ttsHelper == null) {
            Toast.makeText(requireContext(), "TTS未初始化，请检查设置", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (!ttsHelper.isAvailable()) {
            Toast.makeText(requireContext(), "TTS不可用，请重启应用或检查系统设置", Toast.LENGTH_LONG).show();
            return false;
        }
        
        return true;
    }
    
    /**
     * 朗读当前诗词
     */
    private void readCurrentPoem() {
        // 检查TTS是否准备就绪
        if (!isTTSReady()) {
            return;
        }
        
        if (sentence != null && !sentence.isEmpty()) {
            // 保留标点符号，让TTS自动处理停顿
            String readableSentence = sentence.trim();
            
            if (!readableSentence.isEmpty()) {
                ttsHelper.speak(readableSentence);
            } else {
                Toast.makeText(requireContext(), "没有可朗读的内容", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(requireContext(), "请先刷新获取诗词", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 更新朗读按钮状态
     * @param isReading 是否正在朗读
     */
    private void updateReadButtonState(boolean isReading) {
        if (binding != null) {
            FloatingActionButton readFab = binding.fabRead;
            if (isReading) {
                // 正在朗读时显示停止图标
                readFab.setImageResource(R.drawable.ic_stop);
            } else {
                // 未朗读时显示播放图标
                readFab.setImageResource(R.drawable.ic_volume_up);
            }
        }
    }
    
    /**
     * 注册花瓣动画设置变化广播接收器
     */
    private void registerPetalReceiver() {
        petalSettingsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("com.xiaoyaozhu.chpoetry.PETAL_SETTINGS_CHANGED".equals(intent.getAction())) {
                    updatePetalAnimation();
                }
            }
        };
        
        IntentFilter filter = new IntentFilter("com.xiaoyaozhu.chpoetry.PETAL_SETTINGS_CHANGED");
        requireContext().registerReceiver(petalSettingsReceiver, filter);
    }
    
    /**
     * 注销花瓣动画设置变化广播接收器
     */
    private void unregisterPetalReceiver() {
        if (petalSettingsReceiver != null) {
            try {
                requireContext().unregisterReceiver(petalSettingsReceiver);
            } catch (IllegalArgumentException e) {
                // 接收器可能已经注销
            }
            petalSettingsReceiver = null;
        }
    }
    
    /**
     * 更新花瓣动画参数
     */
    private void updatePetalAnimation() {
        if (petalFallAnimation != null) {
            petalFallAnimation.updateParameters(requireContext());
            Toast.makeText(requireContext(), "花瓣动画参数已更新", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "花瓣动画参数更新完成");
        } else {
            Log.w(TAG, "花瓣动画实例为空，无法更新参数");
            // 如果动画实例为空但应该启用，则重新创建
            if (AppEnvHelper.INSTANCE.isEnablePetalFall()) {
                recreatePetalAnimation();
            }
        }
    }
    
    /**
     * 重新创建花瓣动画
     */
    private void recreatePetalAnimation() {
        if (petalFallAnimation != null) {
            binding.rootLayoutHome.removeView(petalFallAnimation);
            petalFallAnimation.release();
        }
        
        petalFallAnimation = new PetalFallAnimation(requireContext());
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.MATCH_PARENT
        );
        petalFallAnimation.setLayoutParams(params);
        binding.rootLayoutHome.addView(petalFallAnimation);
        petalFallAnimation.updateParameters(requireContext());
        
        // 如果当前应该运行动画则启动
        if (AppEnvHelper.INSTANCE.isEnablePetalFall()) {
            petalFallAnimation.startAnimation();
        }
        
        Log.d(TAG, "花瓣动画已重新创建");
    }

}