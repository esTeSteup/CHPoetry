package com.xiaoyaozhu.chpoetry.ui.poemedit;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.utils.GenerateNumberUtil;

import java.util.concurrent.Executors;

public class PoemEditorViewModel extends ViewModel {
    private final MutableLiveData<Poem> currentPoem = new MutableLiveData<>();
    private final MutableLiveData<Boolean> operationResult = new MutableLiveData<>();
    private final MutableLiveData<String> formatError = new MutableLiveData<>();

    public LiveData<Poem> loadPoem(int poemId, Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(context.getApplicationContext());
            Poem poem = dbHelper.getPoemById(poemId);
            currentPoem.postValue(poem);
        });
        return currentPoem;
    }

    public LiveData<Boolean> savePoem(Poem poem, Context context) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        Executors.newSingleThreadExecutor().execute(() -> {
            MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(context);
            boolean success = false;

            try {
                if (poem.getId() > 0) {
                    // 理论上不会出现这种情况，做个兜底
                    if (poem.getRealId() < 0) {
                        poem.setRealId(GenerateNumberUtil.generateNewPoemId());
                    }
                    // 更新现有诗歌（不改变ID）
                    success = dbHelper.updatePoem(poem) > 0;
                }
            } catch (Exception e) {
                // ignore
            }

            result.postValue(success);
        });

        return result;
    }

    public LiveData<Boolean> deletePoem(int poemId, Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(context.getApplicationContext());
            boolean success = dbHelper.deletePoem(poemId) > 0;
            operationResult.postValue(success);
        });
        return operationResult;
    }

    // 设置格式错误提示
    public void setFormatError(String error) {
        formatError.setValue(error);
    }

    public LiveData<String> getFormatError() { return formatError; }
}
