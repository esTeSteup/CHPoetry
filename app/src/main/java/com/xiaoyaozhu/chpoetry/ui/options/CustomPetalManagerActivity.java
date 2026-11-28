package com.xiaoyaozhu.chpoetry.ui.options;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.model.CustomPetal;
import com.xiaoyaozhu.chpoetry.ui.adapter.CustomPetalAdapter;
import com.xiaoyaozhu.chpoetry.utils.CustomPetalManager;

import java.util.List;

/**
 * 自定义花瓣管理Activity
 */
public class CustomPetalManagerActivity extends AppCompatActivity {
    
    private static final int REQUEST_CREATE_PETAL = 1001;
    
    private RecyclerView recyclerPetals;
    private CustomPetalAdapter adapter;
    private Button btnBack, btnCreateNew, btnDone;
    private TextView tvEmptyHint;
    private TextView tvCurrentUsedHint;
    
    private List<CustomPetal> petalList;
    private CustomPetal selectedPetal; // 当前选中的花瓣
    private String currentUsedPetalId; // 当前正在使用的花瓣ID
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_petal_manager);
        
        initViews();
        loadPetalList();
        setupListeners();
    }
    
    private void initViews() {
        recyclerPetals = findViewById(R.id.recycler_petals);
        btnBack = findViewById(R.id.btn_back);
        btnCreateNew = findViewById(R.id.btn_create_new);
        btnDone = findViewById(R.id.btn_done);
        tvEmptyHint = findViewById(R.id.tv_empty_hint);
        tvCurrentUsedHint = findViewById(R.id.tv_current_used_hint);
        
        // 设置RecyclerView
        recyclerPetals.setLayoutManager(new LinearLayoutManager(this));
    }
    
    private void loadPetalList() {
        petalList = CustomPetalManager.getAllCustomPetals(this);
        // 获取当前使用的花瓣ID
        currentUsedPetalId = com.xiaoyaozhu.chpoetry.utils.SettingsManager.getCustomPetalId(this);
        updateUI();
    }
    
    private void updateUI() {
        if (petalList == null || petalList.isEmpty()) {
            tvEmptyHint.setVisibility(View.VISIBLE);
            recyclerPetals.setVisibility(View.GONE);
        } else {
            tvEmptyHint.setVisibility(View.GONE);
            recyclerPetals.setVisibility(View.VISIBLE);
            
            if (adapter == null) {
                adapter = new CustomPetalAdapter(petalList);
                recyclerPetals.setAdapter(adapter);
                
                // 设置点击事件
                adapter.setOnPetalClickListener(this::selectPetal);
                adapter.setOnPetalDeleteListener(this::deletePetal);
            } else {
                adapter.updateData(petalList);
            }
            
            // 设置当前使用的花瓣高亮显示
            if (currentUsedPetalId != null && !currentUsedPetalId.isEmpty()) {
                for (int i = 0; i < petalList.size(); i++) {
                    if (petalList.get(i).getId().equals(currentUsedPetalId)) {
                        selectedPetal = petalList.get(i);
                        break;
                    }
                }
            }
            
            // 更新适配器状态
            adapter.setSelectedPetal(selectedPetal);
            adapter.setCurrentUsedPetalId(currentUsedPetalId);
            
            // 更新当前使用提示
            updateCurrentUsedHint();
        }
    }
    
    private void setupListeners() {
        // 返回按钮
        btnBack.setOnClickListener(v -> onBackPressed());
        
        // 创建新花瓣
        btnCreateNew.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomPetalDrawingActivity.class);
            startActivityForResult(intent, REQUEST_CREATE_PETAL);
        });
        
        // 完成选择
        btnDone.setOnClickListener(v -> {
            if (selectedPetal != null) {
                // 返回选中的花瓣ID
                Intent resultIntent = new Intent();
                resultIntent.putExtra("petal_id", selectedPetal.getId());
                resultIntent.putExtra("success", true);
                setResult(Activity.RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "请先选择一个花瓣", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void selectPetal(CustomPetal petal) {
        selectedPetal = petal;
        Toast.makeText(this, "已选择: " + petal.getName(), Toast.LENGTH_SHORT).show();
        
        // 更新列表显示选中状态
        adapter.setSelectedPetal(selectedPetal);
        updateCurrentUsedHint();
    }
    
    private void updateCurrentUsedHint() {
        if (currentUsedPetalId != null && !currentUsedPetalId.isEmpty()) {
            // 查找当前使用的花瓣名称
            String usedPetalName = "未知花瓣";
            for (CustomPetal petal : petalList) {
                if (petal.getId().equals(currentUsedPetalId)) {
                    usedPetalName = petal.getName();
                    break;
                }
            }
            tvCurrentUsedHint.setText("当前正在使用: " + usedPetalName);
            tvCurrentUsedHint.setVisibility(View.VISIBLE);
        } else {
            tvCurrentUsedHint.setText("当前未使用自定义花瓣");
            tvCurrentUsedHint.setVisibility(View.VISIBLE);
        }
    }
    
    private void deletePetal(CustomPetal petal) {
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定要删除花瓣 \"" + petal.getName() + "\" 吗？此操作不可撤销。")
                .setPositiveButton("删除", (dialog, which) -> {
                    boolean success = CustomPetalManager.deleteCustomPetal(this, petal.getId());
                    if (success) {
                        Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
                        loadPetalList(); // 重新加载列表
                        
                        // 如果删除的是当前选中的花瓣，取消选中
                        if (selectedPetal != null && selectedPetal.getId().equals(petal.getId())) {
                            selectedPetal = null;
                        }
                    } else {
                        Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CREATE_PETAL && resultCode == Activity.RESULT_OK) {
            if (data != null && data.getBooleanExtra("success", false)) {
                // 创建成功，重新加载列表
                loadPetalList();
                Toast.makeText(this, "新花瓣创建成功！", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    @Override
    public void onBackPressed() {
        // 返回时传递结果
        Intent resultIntent = new Intent();
        resultIntent.putExtra("success", false);
        setResult(Activity.RESULT_CANCELED, resultIntent);
        super.onBackPressed();
    }
}