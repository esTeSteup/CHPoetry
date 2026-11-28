package com.xiaoyaozhu.chpoetry.ui.poet;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.bean.Poet;

import java.util.List;

public class PoetViewModel extends ViewModel {
    private final MutableLiveData<List<Poet>> poetList;

    public PoetViewModel() {
        poetList = new MutableLiveData<>();
    }

    public void setPoetList(List<Poet> poets) {
        poetList.setValue(poets);
    }

    public LiveData<List<Poet>> getPoetList() {
        return poetList;
    }
}
