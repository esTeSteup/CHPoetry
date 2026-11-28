package com.xiaoyaozhu.chpoetry.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.Style;
import android.graphics.Typeface;
import android.text.InputType;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.HorizontalScrollView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VerticalTextView extends View {
    // 输入相关
    private StringBuilder mInputText = new StringBuilder();
    private boolean mIsFocused = false;
    private int mCursorPosition = 0; // 光标位置
    private boolean mShowCursor = true; // 是否显示光标
    private long mLastCursorToggle = 0; // 光标闪烁时间
    private static final int CURSOR_BLINK_INTERVAL = 500; // 光标闪烁间隔(ms)
    private String mText = "";
    private TextPaint mTextPaint;
    private int mTextColor = Color.BLACK;
    private float mTextSize = 16f;
    private Typeface mTypeface = Typeface.DEFAULT;
    private int mAlignment = ALIGN_CENTER;
    private float mLineSpacing = 1.2f;
    private float mColumnSpacing = 1.5f;
    private List<String> mOriginalLines = new ArrayList<>();
    
    // 特效相关属性
    private boolean mHasShadow = false;
    private boolean mHasOutline = false;
    private boolean mHasGlow = false;
    private int mShadowColor = Color.GRAY;
    private int mOutlineColor = Color.BLACK;
    private int mGlowColor = Color.YELLOW;

    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;
    private float lastX = 0;
    private final float touchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();

    public VerticalTextView(Context context) {
        super(context);
        init();
    }

    public VerticalTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        mTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mTextPaint.setTextSize(mTextSize);
        mTextPaint.setColor(mTextColor);
        mTextPaint.setTypeface(mTypeface);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // 1. 计算文本所需的总宽度（所有列）
        float columnWidth = mTextSize * mColumnSpacing;
        int totalColumns = mOriginalLines.isEmpty() ? 1 : mOriginalLines.size();
        int desiredWidth = (int) (columnWidth * totalColumns) + getPaddingLeft() + getPaddingRight();

        // 2. 计算文本所需高度（最长列的行数）
        int maxLineLength = 0;
        for (String line : mOriginalLines) {
            maxLineLength = Math.max(maxLineLength, line.length());
        }
        float charHeight = mTextSize * mLineSpacing;
        int desiredHeight = (int) (charHeight * (maxLineLength == 0 ? 1 : maxLineLength))
                + getPaddingTop() + getPaddingBottom();

        // 3. 考虑父容器的限制
        int measuredWidth = resolveSize(desiredWidth, widthMeasureSpec);
        int measuredHeight = resolveSize(desiredHeight, heightMeasureSpec);

        // 关键修复：确保宽度足够大以支持滚动
        if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.AT_MOST) {
            measuredWidth = Math.max(measuredWidth, getSuggestedMinimumWidth());
        }

        setMeasuredDimension(measuredWidth, measuredHeight);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mOriginalLines.isEmpty()) return;

        // 1. 计算基本参数
        float charHeight = mTextSize * mLineSpacing;
        float columnWidth = mTextSize * mColumnSpacing;
        int padding = 32; // 与EditText的margin一致

        // 2. 计算可用高度和最大列数
        int availableHeight = getHeight() - padding * 2;
        int availableWidth = getWidth() - padding * 2;
        int maxColumns = (int) (availableWidth / columnWidth);
        if (maxColumns == 0) maxColumns = 1;

        // 3. 计算每列能显示多少字符（根据最长行的长度）
        int maxCharsPerLine = 0;
        for (String line : mOriginalLines) {
            if (line.length() > maxCharsPerLine) {
                maxCharsPerLine = line.length();
            }
        }

        // 4. 计算起始绘制位置（考虑对齐方式）
        float startX = padding;
        if (mAlignment == ALIGN_CENTER) {
            int totalColumns = Math.min(mOriginalLines.size(), maxColumns);
            float totalWidth = totalColumns * columnWidth;
            startX += (availableWidth - totalWidth) / 2;
        } else if (mAlignment == ALIGN_RIGHT) {
            int totalColumns = Math.min(mOriginalLines.size(), maxColumns);
            startX = getWidth() - padding - (totalColumns * columnWidth);
        }

        // 5. 绘制每一列（每一列对应原始的一行文本）
        for (int col = 0; col < mOriginalLines.size() && col < maxColumns; col++) {
            String line = mOriginalLines.get(col);
            float x = startX + col * columnWidth + columnWidth / 2;

            // 6. 绘制该列的所有字符（从上到下）
            for (int row = 0; row < line.length(); row++) {
                String character = String.valueOf(line.charAt(row));
                float y = padding + (row + 1) * charHeight;

                // 字符居中修正
                float charWidth = mTextPaint.measureText(character);
                float drawX = x - (charWidth / 2);

                // 使用带特效的绘制方法
                drawTextWithOutline(canvas, character, drawX, y);
            }
        }
        
        // 7. 绘制光标
        if (mIsFocused && mShowCursor) {
            drawCursor(canvas, startX, padding, columnWidth, charHeight);
        }
    }
    
    // 绘制光标
    private void drawCursor(Canvas canvas, float startX, int padding, float columnWidth, float charHeight) {
        if (mCursorPosition < 0) return;
        
        // 计算光标位置
        int totalLength = 0;
        int targetCol = 0;
        int targetRow = 0;
        
        // 找到光标所在的行列位置
        for (int col = 0; col < mOriginalLines.size(); col++) {
            String line = mOriginalLines.get(col);
            if (mCursorPosition <= totalLength + line.length()) {
                targetCol = col;
                targetRow = mCursorPosition - totalLength;
                break;
            }
            totalLength += line.length() + 1; // +1 for newline
        }
        
        // 如果光标在文本末尾
        if (mCursorPosition >= totalLength) {
            targetCol = Math.max(0, mOriginalLines.size() - 1);
            String lastLine = mOriginalLines.get(targetCol);
            targetRow = lastLine.length();
        }
        
        // 计算光标坐标
        float cursorX = startX + targetCol * columnWidth + columnWidth / 2;
        float cursorY = padding + (targetRow + 1) * charHeight;
        
        // 绘制光标线条
        Paint cursorPaint = new Paint();
        cursorPaint.setColor(mTextColor);
        cursorPaint.setStrokeWidth(2f);
        
        float cursorHeight = charHeight * 0.8f;
        canvas.drawLine(cursorX, cursorY - cursorHeight, cursorX, cursorY, cursorPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // 获取父HorizontalScrollView
        HorizontalScrollView scrollView = (HorizontalScrollView) getParent();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastX = event.getX();
                scrollView.requestDisallowInterceptTouchEvent(false);
                // 请求焦点并显示输入法
                requestFocus();
                showSoftKeyboard();
                break;

            case MotionEvent.ACTION_MOVE:
                float deltaX = Math.abs(event.getX() - lastX);
                if (deltaX > touchSlop) {
                    // 横向滑动时由ScrollView处理
                    scrollView.requestDisallowInterceptTouchEvent(true);
                    return scrollView.onTouchEvent(event);
                }
                break;
        }
        return true;
    }
    
    // 显示软键盘的方法
    private void showSoftKeyboard() {
        postDelayed(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = (InputMethodManager) getContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(VerticalTextView.this, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        }, 100); // 延迟100ms确保焦点已设置
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        // 确保父容器是HorizontalScrollView
        if (!(getParent() instanceof HorizontalScrollView)) {
            throw new IllegalStateException("VerticalTextView必须放在HorizontalScrollView内");
        }
        
        // 设置可聚焦
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        
        // 强制启用输入法
        setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    requestFocus();
                    // 显示软键盘
                    InputMethodManager imm = (InputMethodManager) getContext()
                            .getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(VerticalTextView.this, InputMethodManager.SHOW_IMPLICIT);
                    }
                }
                return false;
            }
        });
    }
    
    @Override
    public boolean onCheckIsTextEditor() {
        return true;
    }
    
    @Override
    public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
        outAttrs.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        outAttrs.imeOptions = EditorInfo.IME_ACTION_DONE;
        outAttrs.initialSelStart = outAttrs.initialSelEnd = mInputText.length();
        
        return new BaseInputConnection(this, true) {
            @Override
            public boolean commitText(CharSequence text, int newCursorPosition) {
                mInputText.append(text);
                mCursorPosition = mInputText.length();
                setText(mInputText.toString());
                return true;
            }
            
            @Override
            public boolean deleteSurroundingText(int beforeLength, int afterLength) {
                if (beforeLength > 0 && mInputText.length() > 0) {
                    int deleteStart = Math.max(0, mInputText.length() - beforeLength);
                    mInputText.delete(deleteStart, mInputText.length());
                    mCursorPosition = mInputText.length();
                    setText(mInputText.toString());
                }
                return true;
            }
            
            @Override
            public boolean sendKeyEvent(KeyEvent event) {
                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (event.getKeyCode() == KeyEvent.KEYCODE_DEL) {
                        if (mInputText.length() > 0 && mCursorPosition > 0) {
                            mInputText.deleteCharAt(mCursorPosition - 1);
                            mCursorPosition = Math.max(0, mCursorPosition - 1);
                            setText(mInputText.toString());
                        }
                        return true;
                    } else if (event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                        mInputText.insert(mCursorPosition, "\n");
                        mCursorPosition++;
                        setText(mInputText.toString());
                        return true;
                    }
                }
                return super.sendKeyEvent(event);
            }
            
            @Override
            public CharSequence getTextBeforeCursor(int n, int flags) {
                int start = Math.max(0, mCursorPosition - n);
                return mInputText.substring(start, mCursorPosition);
            }
            
            @Override
            public CharSequence getTextAfterCursor(int n, int flags) {
                int end = Math.min(mInputText.length(), mCursorPosition + n);
                return mInputText.substring(mCursorPosition, end);
            }
            
            @Override
            public CharSequence getSelectedText(int flags) {
                return ""; // 简化实现
            }
            
            @Override
            public boolean setComposingText(CharSequence text, int newCursorPosition) {
                // 处理输入法的组合文本
                mInputText.insert(mCursorPosition, text);
                mCursorPosition += text.length();
                setText(mInputText.toString());
                return true;
            }
        };
    }
    
    @Override
    protected void onFocusChanged(boolean gainFocus, int direction, android.graphics.Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        mIsFocused = gainFocus;
        if (gainFocus) {
            mCursorPosition = mInputText.length();
            startCursorBlink();
        } else {
            stopCursorBlink();
        }
        invalidate();
    }
    
    // 光标闪烁控制
    private void startCursorBlink() {
        postDelayed(cursorBlinkRunnable, CURSOR_BLINK_INTERVAL);
    }
    
    private void stopCursorBlink() {
        removeCallbacks(cursorBlinkRunnable);
        mShowCursor = true;
    }
    
    private Runnable cursorBlinkRunnable = new Runnable() {
        @Override
        public void run() {
            if (mIsFocused) {
                mShowCursor = !mShowCursor;
                invalidate();
                postDelayed(this, CURSOR_BLINK_INTERVAL);
            }
        }
    };

    public void setText(String text) {
        mText = text;
        mInputText = new StringBuilder(text);
        mOriginalLines.clear();
        // 按行分割文本，保留空行
        String[] lines = text.split("\n", -1);
        Collections.addAll(mOriginalLines, lines);
        invalidate();
    }
    
    public String getText() {
        return mText;
    }

    public void setTextSize(float sizeInSp) {
        // 将sp单位转换为px
        float sizeInPx = spToPx(sizeInSp);
        mTextSize = sizeInPx;
        mTextPaint.setTextSize(sizeInPx);
        requestLayout();
        invalidate();
    }

    private float spToPx(float sp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                sp,
                getResources().getDisplayMetrics()
        );
    }

    public void setTextColor(int color) {
        mTextColor = color;
        mTextPaint.setColor(color);
        invalidate();
    }

    public void setTypeface(Typeface typeface) {
        mTypeface = typeface;
        mTextPaint.setTypeface(typeface);
        requestLayout();
        invalidate();
    }

    public void setAlignment(int alignment) {
        mAlignment = alignment;
        invalidate();
    }

    public void setLineSpacing(float spacing) {
        mLineSpacing = spacing;
        requestLayout();
        invalidate();
    }

    public void setColumnSpacing(float spacing) {
        mColumnSpacing = spacing;
        requestLayout();
        invalidate();
    }
    
    // 特效设置方法
    public void setShadow(boolean hasShadow, int shadowColor) {
        mHasShadow = hasShadow;
        mShadowColor = shadowColor;
        updatePaintEffects();
        invalidate();
    }
    
    public void setOutline(boolean hasOutline, int outlineColor) {
        mHasOutline = hasOutline;
        mOutlineColor = outlineColor;
        updatePaintEffects();
        invalidate();
    }
    
    public void setGlow(boolean hasGlow, int glowColor) {
        mHasGlow = hasGlow;
        mGlowColor = glowColor;
        updatePaintEffects();
        invalidate();
    }
    
    private void updatePaintEffects() {
        // 清除之前的特效
        mTextPaint.clearShadowLayer();
        
        // 应用发光效果
        if (mHasGlow) {
            mTextPaint.setShadowLayer(12f, 0f, 0f, mGlowColor);
        }
        // 应用阴影效果
        else if (mHasShadow) {
            mTextPaint.setShadowLayer(8f, 4f, 4f, mShadowColor);
        }
    }
    
    // 绘制带描边的文字
    private void drawTextWithOutline(Canvas canvas, String text, float x, float y) {
        if (mHasOutline) {
            // 保存原始画笔设置
            int originalColor = mTextPaint.getColor();
            Style originalStyle = mTextPaint.getStyle();
            float originalStrokeWidth = mTextPaint.getStrokeWidth();
            
            // 绘制描边
            mTextPaint.setStyle(Style.STROKE);
            mTextPaint.setStrokeWidth(3f);
            mTextPaint.setColor(mOutlineColor);
            canvas.drawText(text, x, y, mTextPaint);
            
            // 恢复原始设置并绘制文字主体
            mTextPaint.setStyle(originalStyle);
            mTextPaint.setStrokeWidth(originalStrokeWidth);
            mTextPaint.setColor(originalColor);
            canvas.drawText(text, x, y, mTextPaint);
        } else {
            // 直接绘制文字
            canvas.drawText(text, x, y, mTextPaint);
        }
    }
}