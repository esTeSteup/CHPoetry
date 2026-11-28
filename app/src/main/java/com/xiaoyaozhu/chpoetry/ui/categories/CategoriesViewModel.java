package com.xiaoyaozhu.chpoetry.ui.categories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.bean.Category;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.utils.SingleLiveEvent;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoriesViewModel extends ViewModel {
    private MutableLiveData<List<Category>> categoriesLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> isDeleteOp = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private SingleLiveEvent<Integer> categoriesSize = new SingleLiveEvent<>();

    public void loadCategories(MyDatabaseHelper dbHelper) {
        executor.execute(() -> {
            List<Category> categories = dbHelper.getAllCategories();
            categoriesLiveData.postValue(categories);
            // 只在确实为空时发送事件
            if (categories.isEmpty()) {
                categoriesSize.postValue(0);
            } else {
                categoriesSize.postValue(-1); // 非空状态标记
            }
        });
    }

    public void addCategory(MyDatabaseHelper dbHelper, String name) {
        isDeleteOp.setValue(false);
        executor.execute(() -> {
            dbHelper.addCategory(name);
            loadCategories(dbHelper); // 重新加载数据
        });
    }

    public void updateCategory(MyDatabaseHelper dbHelper, Category category) {
        isDeleteOp.setValue(false);
        executor.execute(() -> {
            dbHelper.updateCategory(category.getId(), category.getName());
            loadCategories(dbHelper);
        });
    }

    public void deleteCategory(MyDatabaseHelper dbHelper, Category category) {
        isDeleteOp.postValue(true);
        executor.execute(() -> {
            dbHelper.deleteCategory(category.getId());
            loadCategories(dbHelper);
        });
    }

    public void deleteCategory(MyDatabaseHelper dbHelper, int id) {
        isDeleteOp.postValue(true);
        executor.execute(() -> {
            dbHelper.deleteCategory(id);
            loadCategories(dbHelper);
        });
    }

    public LiveData<List<Category>> getCategories() {
        return categoriesLiveData;
    }
    public LiveData<Boolean> getIsDeleteOp() {
        return isDeleteOp;
    }

    public SingleLiveEvent<Integer> getCategoriesSize() {
        return categoriesSize;
    }
}
