package com.xiaoyaozhu.chpoetry.ui.library;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.xiaoyaozhu.chpoetry.bean.Poem;

import java.util.List;

public class LibraryViewModel extends ViewModel {

    private final MutableLiveData<List<Poem>> poemList;
    private final MutableLiveData <String> searchKeyWord;

    public LibraryViewModel() {
        poemList = new MutableLiveData<>();
        searchKeyWord = new MutableLiveData<>();
    }

    public void setPoemList(List<Poem> poems) {
        poemList.setValue(poems);
    }

    public LiveData<List<Poem>> getPoemList() {
        return poemList;
    }

    public void setSearchKeyWord(String s) {
        searchKeyWord.setValue(s);
    }

    public LiveData<String> getSearchKeyWord() {
        return searchKeyWord;
    }

}