package com.xiaoyaozhu.chpoetry.ui.favorite;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.MyPoem;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.databinding.FragmentFavoriteBinding;
import com.xiaoyaozhu.chpoetry.adapter.MyPoemAdapter;
import com.xiaoyaozhu.chpoetry.ui.poemdetail.PoemDetailFragment;
import com.xiaoyaozhu.chpoetry.utils.Constants;
import com.xiaoyaozhu.chpoetry.utils.LoadBackgroundUtil;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.Executors;

public class FavoriteFragment extends Fragment implements MyPoemAdapter.OnItemClickListener, MyPoemAdapter.OnItemLongClickListener{

    private FragmentFavoriteBinding binding;
    private MyPoemAdapter myPoemAdapter;
    private RecyclerView recyclerView;
    private FavoriteViewModel favoriteViewModel;
    private final String TAG = Constants.FAVORITE_FRAGMENT;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // 初始化 ViewModel 和 DataBinding
        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);
        binding = FragmentFavoriteBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        ConstraintLayout rootLayout = root.findViewById(R.id.root_layout_favorite);
        LoadBackgroundUtil.loadBackground(this, rootLayout, TAG);

        // 初始化 RecyclerView
        recyclerView = binding.recyclerViewFav;
        recyclerView.setLayoutManager(new LinearLayoutManager(requireActivity()));

        // 初始化空适配器（避免空指针）
        myPoemAdapter = new MyPoemAdapter(Collections.emptyList(), this, this);
        recyclerView.setAdapter(myPoemAdapter);

        // 观察数据变化（移除原来的空检查）
        favoriteViewModel.getMyPoemsLiveData().observe(getViewLifecycleOwner(), poems -> {
            if (poems != null) {
                myPoemAdapter.setPoemList(poems);
                myPoemAdapter.notifyDataSetChanged();
                
                // 显示/隐藏空状态
                if (poems.isEmpty()) {
                    binding.emptyView.setVisibility(View.VISIBLE);
                    binding.recyclerViewFav.setVisibility(View.GONE);
                } else {
                    binding.emptyView.setVisibility(View.GONE);
                    binding.recyclerViewFav.setVisibility(View.VISIBLE);
                }
            }
        });

        // 设置删除按钮点击事件
        binding.deleteButton.setOnClickListener(v -> {
            Set<Integer> selectedIds = myPoemAdapter.getSelectedItems();
            if (!selectedIds.isEmpty()) {
                new AlertDialog.Builder(requireActivity())
                        .setTitle("删除确认")
                        .setMessage("确定要删除选中的" + selectedIds.size() + "项吗？")
                        .setPositiveButton("确定", (dialog, which) -> {
                            Executors.newSingleThreadExecutor().execute(() -> {
                                for (int id : selectedIds) {
                                    favoriteViewModel.deleteMyPoem(requireActivity(), id);
                                }
                                requireActivity().runOnUiThread(() -> {
                                    myPoemAdapter.setMultiSelectMode(false);
                                    binding.multiSelectToolbar.setVisibility(View.GONE);
                                    favoriteViewModel.loadMyPoems(requireActivity());
                                });
                            });
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });

        // 设置取消按钮点击事件
        binding.cancelButton.setOnClickListener(v -> {
            myPoemAdapter.setMultiSelectMode(false);
            binding.multiSelectToolbar.setVisibility(View.GONE);
        });

        // 首次加载数据
        favoriteViewModel.loadMyPoems(requireActivity());

        return root;
    }

    @Override
    public void onItemClick(MyPoem myPoem) {
        Poem poem = myPoem.toPoem();
        PoemDetailFragment detailFragment = PoemDetailFragment.newInstance(poem);

        NavController navController = Navigation.findNavController(getActivity(), R.id.nav_host_fragment_content_main);
        navController.navigate(R.id.action_favoriteFragment_to_poemDetailFragment, detailFragment.getArguments());
    }

    @Override
    public void onItemLongClick(MyPoem poem, int position) {
        if (!myPoemAdapter.isMultiSelectMode()) {
            myPoemAdapter.setMultiSelectMode(true);
            binding.multiSelectToolbar.setVisibility(View.VISIBLE);
            myPoemAdapter.toggleSelection(poem.getId());
            updateSelectedCount();
            
            // 观察选中项变化
            myPoemAdapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    super.onChanged();
                    updateSelectedCount();
                }
            });
        }
    }

    private void updateSelectedCount() {
        int count = myPoemAdapter.getSelectedItems().size();
        binding.selectedCount.setText("已选" + count + "项");
        binding.deleteButton.setEnabled(count > 0);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        myPoemAdapter = null;
        binding = null;
    }
}