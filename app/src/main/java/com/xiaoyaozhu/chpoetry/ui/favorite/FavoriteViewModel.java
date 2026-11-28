package com.xiaoyaozhu.chpoetry.ui.favorite;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.database.MyDatabaseHelper;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoriteViewModel extends ViewModel {
    private MutableLiveData<List<MyPoem>> myPoemsLiveData = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();


    public void loadMyPoems(Context context) {
        executor.execute(() -> {
            MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(context.getApplicationContext());
            try {
                List<MyPoem> poems = dbHelper.getAllMyPoems();
                Collections.sort(poems, (p1, p2) ->
                        Long.compare(p2.getAddTimeAsLong(), p1.getAddTimeAsLong()));
                myPoemsLiveData.postValue(poems);
            } finally {
                dbHelper.close();
            }
        });
    }

    public void deleteMyPoem(Context context, int myPoemId) {
        executor.execute(() -> {
            MyDatabaseHelper dbHelper = MyDatabaseHelper.getInstance(context.getApplicationContext());
            try {
                dbHelper.deleteMyPoem(myPoemId);
            } finally {
                dbHelper.close();
            }
        });
    }

    public LiveData<List<MyPoem>> getMyPoemsLiveData() {
        return myPoemsLiveData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}