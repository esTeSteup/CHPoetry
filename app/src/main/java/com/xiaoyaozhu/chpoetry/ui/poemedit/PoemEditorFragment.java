package com.xiaoyaozhu.chpoetry.ui.poemedit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.xiaoyaozhu.chpoetry.R;
import com.xiaoyaozhu.chpoetry.bean.Poem;
import com.xiaoyaozhu.chpoetry.databinding.FragmentPoemEditorBinding;
import com.xiaoyaozhu.chpoetry.utils.Constants;

import java.util.Objects;

public class PoemEditorFragment extends Fragment {
    private FragmentPoemEditorBinding binding;
    private PoemEditorViewModel viewModel;
    private int poemId = -1; // 默认-1表示新建
    private int poemRealId = -1;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            Poem poem = (Poem) getArguments().getSerializable(Constants.POEM);
            if (poem != null) {
                poemId = poem.getId();
            }
        }
    }

    public static PoemEditorFragment newInstance(Poem poem) {
        PoemEditorFragment fragment = new PoemEditorFragment();
        Bundle args = new Bundle();
        args.putSerializable(Constants.POEM, poem); // 确保 Poem 实现了 Serializable
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPoemEditorBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(PoemEditorViewModel.class);

        setupUI();
        setupObservers();
        loadPoemIfExists();
        setupToggleListeners();

        return binding.getRoot();
    }

    private void setupUI() {
        // 设置编辑器样式
        binding.etContent.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.xialuwenkai));
        binding.etContent.setTextSize(18);

        // 按钮事件
        binding.btnSave.setOnClickListener(v -> savePoem());
        binding.btnDelete.setOnClickListener(v -> showDeleteDialog());
        binding.btnFormat.setOnClickListener(v -> formatContent());
    }

    private void setupToggleListeners() {
        // 为每个折叠区域的标题栏和箭头设置点击
        View.OnClickListener translationListener = v -> toggleTranslation();
        binding.ivTranslationArrow.setOnClickListener(translationListener);
        ((View) binding.ivTranslationArrow.getParent()).setOnClickListener(translationListener);

        View.OnClickListener introListener = v -> toggleIntro();
        binding.ivIntroArrow.setOnClickListener(introListener);
        ((View) binding.ivIntroArrow.getParent()).setOnClickListener(introListener);

        View.OnClickListener commentListener = v -> toggleComment();
        binding.ivCommentArrow.setOnClickListener(commentListener);
        ((View) binding.ivCommentArrow.getParent()).setOnClickListener(commentListener);

        View.OnClickListener annotationListener = v -> toggleAnnotation();
        binding.ivAnnotationArrow.setOnClickListener(annotationListener);
        ((View) binding.ivAnnotationArrow.getParent()).setOnClickListener(annotationListener);

    }

    private void loadPoemIfExists() {
        if (poemId != -1) {
            viewModel.loadPoem(poemId, getContext()).observe(getViewLifecycleOwner(), poem -> {
                if (poem != null) {
                    poemRealId = poem.getRealId();
                    binding.etTitle.setText(poem.getTitle());
                    binding.spDynasty.setSelection(getDynastyPosition(poem.getDynasty()));
                    binding.etAuthor.setText(poem.getAuthor());
                    binding.etContent.setText(poem.getContent());
                    binding.etTranslation.setText(poem.getTranslation());
                    binding.etIntro.setText(poem.getIntro());
                    binding.etComment.setText(poem.getComment());
                    binding.etAnnotation.setText(poem.getAnnotation());
                }
            });
        }
    }

    private void setupObservers() {
        // 观察格式错误提示
        viewModel.getFormatError().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null) {
                binding.etContent.setError(errorMsg);
            }
        });
    }

    // 折叠/展开控制方法
    public void toggleTranslation() {
        toggleSection(binding.layoutTranslation, binding.ivTranslationArrow);
    }

    public void toggleIntro() {
        toggleSection(binding.layoutIntro, binding.ivIntroArrow);
    }

    public void toggleComment() {
        toggleSection(binding.layoutComment, binding.ivCommentArrow);
    }

    public void toggleAnnotation() {
        toggleSection(binding.layoutAnnotation, binding.ivAnnotationArrow);
    }

    private void toggleSection(View sectionLayout, ImageView arrowView) {
        boolean isExpanded = sectionLayout.getVisibility() == View.VISIBLE;
        if (isExpanded) {
            sectionLayout.setVisibility(View.GONE);
            arrowView.setImageResource(R.drawable.ic_expand_more);
        } else {
            sectionLayout.setVisibility(View.VISIBLE);
            arrowView.setImageResource(R.drawable.ic_expand_less);
        }
    }

    private int getDynastyPosition(String dynasty) {
        String[] dynasties = getResources().getStringArray(R.array.dynasties);
        for (int i = 0; i < dynasties.length; i++) {
            if (dynasties[i].equals(dynasty)) {
                return i;
            }
        }
        return 0;
    }

    private void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void formatContent() {
        String rawContent = binding.etContent.getText().toString();
        if (rawContent.isEmpty()) {
            viewModel.setFormatError("内容不能为空");
            return;
        }

        String formatted = rawContent
                .replaceAll("\\s+", " ")
                .replaceAll("([^。])$", "$1。")
                .replaceAll("([^。])。", "$1。\n")
                .replaceAll("(。。)", "$1\n");

        binding.etContent.setText(formatted);
        binding.etContent.setSelection(formatted.length());
    }

    private void savePoem() {
        Poem poem = new Poem();
        if (poemId != -1) poem.setId(poemId);

        poem.setRealId(poemRealId);
        poem.setTitle(Objects.requireNonNull(binding.etTitle.getText()).toString());
        poem.setDynasty(binding.spDynasty.getSelectedItem().toString());
        poem.setAuthor(Objects.requireNonNull(binding.etAuthor.getText()).toString());
        poem.setContent(binding.etContent.getText().toString());
        poem.setTranslation(binding.etTranslation.getText().toString());
        poem.setIntro(binding.etIntro.getText().toString());
        poem.setComment(binding.etComment.getText().toString());
        poem.setAnnotation(binding.etAnnotation.getText().toString());

        viewModel.savePoem(poem, getContext()).observe(getViewLifecycleOwner(), success -> {
            if (success) {
                Bundle args = new Bundle();
                args.putSerializable("poem", poem);
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_poemEditor_to_poemDetailFragment, args);
                showToast("保存成功");
            } else {
                showToast("保存失败，请重试");
            }
        });
    }

    private void showDeleteDialog() {
        if (poemId == -1) return;

        new AlertDialog.Builder(requireContext())
                .setTitle("删除确认")
                .setMessage("确定要删除这首诗吗？")
                .setPositiveButton("删除", (d, w) -> deletePoem())
                .setNegativeButton("取消", null)
                .show();
    }

    private void deletePoem() {
        viewModel.deletePoem(poemId, getContext()).observe(getViewLifecycleOwner(), success -> {
            if (success) {
                showToast("删除成功");
            } else {
                showToast("删除失败，请重试");
            }
        });
    }
}