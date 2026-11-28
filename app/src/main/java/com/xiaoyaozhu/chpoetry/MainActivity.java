package com.xiaoyaozhu.chpoetry;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Menu;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.navigation.NavigationView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.bean.Poet;
import com.xiaoyaozhu.chpoetry.databinding.ActivityMainBinding;
import com.xiaoyaozhu.chpoetry.model.SavedTextItem;
import com.xiaoyaozhu.chpoetry.ui.creativetext.CreativeTextPosterFragment;
import com.xiaoyaozhu.chpoetry.ui.home.HomeFragment;
import com.xiaoyaozhu.chpoetry.ui.poemdetail.PoemDetailFragment;
import com.xiaoyaozhu.chpoetry.utils.AppEnvHelper;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.ImportProgressCallback;
import com.xiaoyaozhu.chpoetry.utils.ImportProgressNotificationManager;
import com.xiaoyaozhu.chpoetry.utils.LoadJsonFile;
import com.xiaoyaozhu.chpoetry.utils.SettingsManager;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;   //应用栏配置
    private ActivityMainBinding binding;    //用于视图绑定的对象
    private MyDatabaseHelper dbHelper;
    private NavController navController;
    int settingCnt = 0;
    private ExecutorService executorService;
    private AtomicBoolean isImportingPoems = new AtomicBoolean(false);
    private AtomicBoolean isImportingPoets = new AtomicBoolean(false);
    private ImportProgressNotificationManager notificationManager;
    private final Object addFavoriteLock = new Object();
    private ImageView navHeaderImage;
    private TextView navTitle;
    private TextView navSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        executorService = Executors.newSingleThreadExecutor();
        notificationManager = new ImportProgressNotificationManager(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        View headerView = navigationView.getHeaderView(0);
        navTitle = headerView.findViewById(R.id.nav_header_title);
        navSubtitle = headerView.findViewById(R.id.nav_header_subtitle);
        navHeaderImage = headerView.findViewById(R.id.nav_header_imageView);
        applyHeaderInsets(headerView);
        updateNavigationHeader(0);
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_library, R.id.nav_favorite, R.id.nav_poet_library, R.id.nav_categories,
                R.id.nav_poem_add, R.id.nav_traditional, R.id.nav_creative_text, R.id.nav_poem_quiz)
                .setOpenableLayout(drawer)
                .build();
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);


        binding.appBarMain.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                // 获取当前显示的 Fragment
                Fragment currentFragment = navHostFragment.getChildFragmentManager().getPrimaryNavigationFragment();
                if (currentFragment instanceof PoemDetailFragment) {
                    PoemDetailFragment poemDetailFragment = (PoemDetailFragment) currentFragment;
                    MyPoem currentPoem = poemDetailFragment.getCurrentPoem();
                    if (currentPoem != null) {
                        insertMyPoem(currentPoem);
                    }
                } else if (currentFragment instanceof HomeFragment) {
                    HomeFragment homeFragment = (HomeFragment) currentFragment;
                    MyPoem currentPoem = homeFragment.getCurrentPoem();
                    if (currentPoem != null) {
                        insertMyPoem(currentPoem);
                    } else {
                        Toast.makeText(MainActivity.this, "先导入诗词数据吧~", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "这个按钮在这个地方没用哦", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 初始化时设置
        boolean isShowAddToFavoriteFab = SettingsManager.isAddToFavoriteButtonVisible(this);
        updateFabVisibility(isShowAddToFavoriteFab ? R.id.nav_home : -1);

        // 导航监听器
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            updateFabVisibility(destination.getId());
        });

        // 初始化数据库
        dbHelper = MyDatabaseHelper.getInstance(getApplicationContext());

        AppEnvHelper.INSTANCE.init(getApplicationContext());
        //clearDB();
        //insertSampleData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateToolBarColor(this);
    }

    private void updateToolBarColor(Activity activity) {
        String toolbarColor = SettingsManager.getToolbarColor(activity);
        String statusBarColor = SettingsManager.getStatusBarColor(activity);
        activity.getWindow().setStatusBarColor(Color.parseColor(statusBarColor));
        Toolbar toolbar = binding.appBarMain.toolbar;
        toolbar.setBackgroundColor(Color.parseColor(toolbarColor));
    }

    /**
     * 给侧边栏头部补上状态栏高度，避免头像被状态栏遮挡。
     */
    private void applyHeaderInsets(View headerView) {
        ViewGroup.LayoutParams layoutParams = headerView.getLayoutParams();
        final int baseHeight = layoutParams.height > 0
                ? layoutParams.height
                : getResources().getDimensionPixelSize(R.dimen.nav_header_height);

        ViewCompat.setOnApplyWindowInsetsListener(headerView, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            int targetHeight = baseHeight + systemBars.top;
            if (lp.height != targetHeight) {
                lp.height = targetHeight;
                view.setLayoutParams(lp);
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(headerView);
    }


    /**
     * 更新侧边导航头部的配置
     * 0：更新全部
     * 1：更新头像
     * 2：更新标题
     * 3：更新副标题
     * @param type
     */
    // 新增更新方法
    public void updateNavigationHeader(int type) {
        if (type == 0 || type == 1) {
            Uri imageUri = SettingsManager.getNavHeaderImageUri(this);
            boolean isCircleCrop = SettingsManager.getNavHeaderImageCropMode(this);

            RequestOptions options = new RequestOptions()
                    .placeholder(R.drawable.mol_square) // 加载中的占位图
                    .error(R.drawable.mol_square);       // 加载失败的默认图

            // 统一应用裁剪模式
            if (isCircleCrop) {
                options.circleCrop();
            } else {
                options.centerCrop();
            }

            // 分情况加载
            if (imageUri == null) {
                // 关键修改：默认头像也通过 Glide 加载
                Glide.with(this)
                        .load(R.drawable.mol_square) // 加载 drawable 资源
                        .apply(options)
                        .into(navHeaderImage);
            } else {
                Glide.with(this)
                        .load(imageUri)
                        .apply(options)
                        .into(navHeaderImage);
            }
        }
        if (type == 0 || type == 2) {
            navTitle.setText(SettingsManager.getNavHeaderTitle(this));
        }
        if (type == 0 || type == 3) {
            navSubtitle.setText(SettingsManager.getNavHeaderSubtitle(this));
        }
    }


    private void updateFabVisibility(int destinationId) {
        boolean isSettingOn = SettingsManager.isAddToFavoriteButtonVisible(this);
        boolean shouldShow = isSettingOn && (destinationId == R.id.nav_home || destinationId == R.id.nav_poemDetail);

        if (shouldShow) {
            binding.appBarMain.fab.show();
        } else {
            binding.appBarMain.fab.hide();
        }
    }

    public void onSettingsChanged() {
        if (navController == null) return;
        updateFabVisibility(navController.getCurrentDestination().getId());
    }

    public void updateHomeTextColor(Integer type) {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_main);
        if (fragment != null && fragment.getChildFragmentManager().getPrimaryNavigationFragment() instanceof HomeFragment) {
            ((HomeFragment) fragment.getChildFragmentManager().getPrimaryNavigationFragment()).updateTextColor(type);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);

        // 更新保存并分享菜单项可见性
        MenuItem saveAndShareItem = menu.findItem(R.id.action_save_and_share);
        if (saveAndShareItem != null) {
            Fragment currentFragment = getCurrentFragment();
            saveAndShareItem.setVisible(currentFragment instanceof HomeFragment);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            // 处理设置项的点击事件
//            Toast.makeText(this, Constants.STRINGS_DIALOG.get(settingCnt), Toast.LENGTH_SHORT).show();
//            settingCnt++;
//            if (settingCnt > 6) {
//                settingCnt = 0;
//            }
            if (navController == null) return true;
            navController.navigate(R.id.navigate_to_optionsFragment);
            return true;
        } else if (item.getItemId() == R.id.action_load_data) {
            // 处理加载数据项的点击事件
            new AlertDialog.Builder(this)
                    .setTitle("导入诗词数据")
                    .setMessage(getLoadDialogMessage(Constants.POEM))
                    .setPositiveButton("是", (dialog, which) -> {
                        //导入诗词数据
                        if (isImportingPoems.get()) {
                            Toast.makeText(MainActivity.this, "诗词数据正在导入中哦！", Toast.LENGTH_SHORT).show();
                        } else {
                            isImportingPoems.set(true);
                            Toast.makeText(MainActivity.this, "诗词数据导入中...", Toast.LENGTH_SHORT).show();
                            executorService.execute(() -> {
                                importDataFromJSON(this, Constants.DYNASTY_JSON_FILE_NAME_4);
                            });
                        }
                    })
                    .setNegativeButton("否", null)
                    .show();
            return true;
        } else if (item.getItemId() == R.id.action_load_poet_data) {
            new AlertDialog.Builder(this)
                    .setTitle("导入诗家数据")
                    .setMessage(getLoadDialogMessage(Constants.POET))
                    .setPositiveButton("是", (dialog, which) -> {
                        //导入诗词数据
                        if (isImportingPoets.get()) {
                            Toast.makeText(MainActivity.this, "诗家数据正在导入中哦！", Toast.LENGTH_SHORT).show();
                        } else {
                            isImportingPoets.set(true);
                            Toast.makeText(MainActivity.this, "诗家数据导入中...", Toast.LENGTH_SHORT).show();
                            executorService.execute(() -> {
                                importDataFromJSON(this, Constants.AUTHOR_JSON_FILE_NAME);
                            });
                        }
                    })
                    .setNegativeButton("否", null)
                    .show();
            return true;
        } else if (item.getItemId() == R.id.action_save_and_share) {
            NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.nav_host_fragment_content_main);
            Fragment currentFragment = navHostFragment != null ? navHostFragment.getChildFragmentManager().getPrimaryNavigationFragment() : null;
            if (currentFragment instanceof HomeFragment) {
                HomeFragment homeFragment = (HomeFragment) currentFragment;
                homeFragment.captureAndShare();
            }
            return true;
        }else {
            return super.onOptionsItemSelected(item);
        }
    }

    private String getLoadDialogMessage(String type) {
        String dataType;
        boolean isDataLoaded = false;
        if (Constants.POEM.equals(type)) {
            dataType = "诗词";
            isDataLoaded = AppEnvHelper.INSTANCE.isPoemLoaded();
        } else {
            dataType = "诗家";
            isDataLoaded = AppEnvHelper.INSTANCE.isPoetLoaded();
        }
        String message = "注意：导入" + dataType + "数据需要花一点时间，请耐心等待。\n" + "确定要导入" + dataType + "数据吗？";
        if (isDataLoaded) {
            message = dataType + "已经导入，是否需要重新导入？";
        }
        return message;
    }

    private Fragment getCurrentFragment() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        return navHostFragment != null ? navHostFragment.getChildFragmentManager().getPrimaryNavigationFragment() : null;
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    public void insertMyPoem(MyPoem myPoem) {
        WeakReference<MainActivity> activityRef = new WeakReference<>(this);
        executorService.execute(() -> {
            synchronized (addFavoriteLock) {
                boolean flag = dbHelper.insertMyPoem(myPoem);
                MainActivity activity = activityRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                activity.runOnUiThread(() -> {
                    if (flag) {
                        Toast.makeText(activity, "已加入我的收藏", Toast.LENGTH_SHORT).show();
                    } else {
                        new AlertDialog.Builder(activity)
                                .setTitle("取消收藏")
                                .setMessage("《" + myPoem.getTitle() + "》已经在我的收藏里，要将其移出吗？")
                                .setPositiveButton("是", (dialog, which) -> {
                                    executorService.execute(() -> {
                                        synchronized (addFavoriteLock) {
                                            dbHelper.deleteMyPoem(myPoem.getId());
                                            activity.runOnUiThread(() ->
                                                    Toast.makeText(activity, "已移除", Toast.LENGTH_SHORT).show()
                                            );
                                        }
                                    });
                                })
                                .setNegativeButton("否", null)
                                .show();
                    }
                });
            }
        });
    }

    private void importDataFromJSON(Context context, String s) {
        try {
            LoadJsonFile loadJsonFile = new LoadJsonFile();
            String dataType = s.equals(Constants.DYNASTY_JSON_FILE_NAME_4) ? "诗词" : "诗家";
            
            // 显示开始通知
            notificationManager.showStartNotification(dataType);
            
            if (s != null && !s.isEmpty()) {
                if (s.equals(Constants.DYNASTY_JSON_FILE_NAME_4)) {
                    dbHelper.clearPoems();
                    List<Poem> poems = loadJsonFile.parseWorksJSON(context, s, new ImportProgressCallback() {
                        @Override
                        public void onProgressUpdate(int current, int total, String stage) {
                            runOnUiThread(() -> notificationManager.updateProgress("诗词", current, total, stage));
                        }
                        
                        @Override
                        public void onComplete(boolean success, int itemCount) {
                            runOnUiThread(() -> {
                                if (success) {
                                    notificationManager.showCompleteNotification("诗词", true, itemCount);
                                } else {
                                    notificationManager.showErrorNotification("诗词", "解析失败");
                                }
                            });
                        }
                        
                        @Override
                        public void onError(String errorMessage) {
                            runOnUiThread(() -> {
                                notificationManager.showErrorNotification("诗词", errorMessage);
                                Toast.makeText(MainActivity.this, "导入失败: " + errorMessage, Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                    
                    // 插入数据库
                    dbHelper.insertPoems(poems, new ImportProgressCallback() {
                        @Override
                        public void onProgressUpdate(int current, int total, String stage) {
                            runOnUiThread(() -> notificationManager.updateProgress("诗词", current, total, stage));
                        }
                        
                        @Override
                        public void onComplete(boolean success, int itemCount) {
                            runOnUiThread(() -> {
                                if (success) {
                                    notificationManager.showCompleteNotification("诗词", true, itemCount);
                                    Toast.makeText(MainActivity.this, "诗词数据导入好啦！", Toast.LENGTH_SHORT).show();
                                    SettingsManager.setPoemLoaded(MainActivity.this, true);
                                    AppEnvHelper.INSTANCE.setPoemLoaded(MainActivity.this, true);
                                } else {
                                    notificationManager.showErrorNotification("诗词", "插入数据库失败");
                                    Toast.makeText(MainActivity.this, "诗词数据导入失败", Toast.LENGTH_SHORT).show();
                                }
                                isImportingPoems.set(false);
                            });
                        }
                        
                        @Override
                        public void onError(String errorMessage) {
                            runOnUiThread(() -> {
                                notificationManager.showErrorNotification("诗词", errorMessage);
                                Toast.makeText(MainActivity.this, "导入失败: " + errorMessage, Toast.LENGTH_SHORT).show();
                                isImportingPoems.set(false);
                            });
                        }
                    });
                } else if (s.equals(Constants.AUTHOR_JSON_FILE_NAME)) {
                    dbHelper.clearPoets();
                    List<Poet> poets = loadJsonFile.parseAuthorJSON(context, s, new ImportProgressCallback() {
                        @Override
                        public void onProgressUpdate(int current, int total, String stage) {
                            runOnUiThread(() -> notificationManager.updateProgress("诗家", current, total, stage));
                        }
                        
                        @Override
                        public void onComplete(boolean success, int itemCount) {
                            runOnUiThread(() -> {
                                if (success) {
                                    notificationManager.showCompleteNotification("诗家", true, itemCount);
                                } else {
                                    notificationManager.showErrorNotification("诗家", "解析失败");
                                }
                            });
                        }
                        
                        @Override
                        public void onError(String errorMessage) {
                            runOnUiThread(() -> {
                                notificationManager.showErrorNotification("诗家", errorMessage);
                                Toast.makeText(MainActivity.this, "导入失败: " + errorMessage, Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                    
                    // 插入数据库
                    dbHelper.insertPoets(poets, new ImportProgressCallback() {
                        @Override
                        public void onProgressUpdate(int current, int total, String stage) {
                            runOnUiThread(() -> notificationManager.updateProgress("诗家", current, total, stage));
                        }
                        
                        @Override
                        public void onComplete(boolean success, int itemCount) {
                            runOnUiThread(() -> {
                                if (success) {
                                    notificationManager.showCompleteNotification("诗家", true, itemCount);
                                    Toast.makeText(MainActivity.this, "诗家数据导入好啦！", Toast.LENGTH_SHORT).show();
                                    SettingsManager.setPoetLoaded(MainActivity.this, true);
                                    AppEnvHelper.INSTANCE.setPoetLoaded(MainActivity.this, true);
                                } else {
                                    notificationManager.showErrorNotification("诗家", "插入数据库失败");
                                    Toast.makeText(MainActivity.this, "诗家数据导入失败", Toast.LENGTH_SHORT).show();
                                }
                                isImportingPoets.set(false);
                            });
                        }
                        
                        @Override
                        public void onError(String errorMessage) {
                            runOnUiThread(() -> {
                                notificationManager.showErrorNotification("诗家", errorMessage);
                                Toast.makeText(MainActivity.this, "导入失败: " + errorMessage, Toast.LENGTH_SHORT).show();
                                isImportingPoets.set(false);
                            });
                        }
                    });
                } else {
                    Toast.makeText(MainActivity.this, "数据导入错误！", Toast.LENGTH_SHORT).show();
                    notificationManager.showErrorNotification(dataType, "未知的数据类型");
                }
            }
        } catch (Exception e) {
            String dataType = s.equals(Constants.DYNASTY_JSON_FILE_NAME_4) ? "诗词" : "诗家";
            runOnUiThread(() -> {
                notificationManager.showErrorNotification(dataType, e.getMessage());
                Toast.makeText(this, "导入失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * 将保存的文本加载到富文本编辑器
     */
    private void loadSavedTextToEditor(SavedTextItem savedTextItem) {
        if (savedTextItem == null) return;
        
        // 延迟执行确保Fragment完全初始化
        findViewById(android.R.id.content).post(() -> {
            attemptLoadWithRetry(savedTextItem, 0);
        });
    }
    
    /**
     * 带重试机制的加载方法
     */
    private void attemptLoadWithRetry(SavedTextItem savedTextItem, int attempt) {
        // 获取当前的NavHostFragment
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        
        if (navHostFragment != null) {
            // 获取当前显示的Fragment
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getPrimaryNavigationFragment();
            
            if (currentFragment instanceof CreativeTextPosterFragment) {
                CreativeTextPosterFragment editorFragment = (CreativeTextPosterFragment) currentFragment;
                editorFragment.loadSavedContent(savedTextItem);
            } else if (attempt < 3) {
                // 如果目标Fragment还没准备好，稍后重试
                findViewById(android.R.id.content).postDelayed(() -> {
                    attemptLoadWithRetry(savedTextItem, attempt + 1);
                }, 300);
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        // 关闭 ExecutorService
//        executorService.shutdown();
        executorService.shutdownNow();
        super.onDestroy();
    }
}