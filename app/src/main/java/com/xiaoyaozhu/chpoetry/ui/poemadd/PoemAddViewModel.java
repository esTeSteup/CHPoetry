package com.xiaoyaozhu.chpoetry.ui.poemadd;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;
import com.xiaoyaozhu.chpoetry.utils.GenerateNumberUtil;

import java.util.concurrent.Executors;

public class PoemAddViewModel extends ViewModel {
    private final MutableLiveData<String> formatError = new MutableLiveData<>();

    public LiveData<Boolean> savePoem(Poem poem, Context context) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        Executors.newSingleThreadExecutor().execute(() -> {
            MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(context);
            boolean success;
            try {
                poem.setRealId(GenerateNumberUtil.generateNewPoemId());
                success = dbHelper.insertPoem(poem) > 0;
            } catch (Exception e) {
                success = false;
            }

            result.postValue(success);
        });

        return result;
    }

    // 设置格式错误提示
    public void setFormatError(String error) {
        formatError.setValue(error);
    }

    public LiveData<String> getFormatError() { return formatError; }
}

