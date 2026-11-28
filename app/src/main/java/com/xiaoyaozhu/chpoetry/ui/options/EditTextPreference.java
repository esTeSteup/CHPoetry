package com.xiaoyaozhu.chpoetry.ui.options;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.InputType;
import android.util.AttributeSet;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.preference.DialogPreference;
import androidx.preference.PreferenceDialogFragmentCompat;

import com.xiaoyaozhu.chpoetry.R;

/**
 * 自定义EditText Preference，用于直接数字输入
 */
public class EditTextPreference extends DialogPreference {
    private int mMinValue = 0;
    private int mMaxValue = 100;
    private int mCurrentValue = 50;
    private String mUnit = "";

    public EditTextPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(attrs);
    }

    public EditTextPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    public EditTextPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public EditTextPreference(Context context) {
        super(context);
        init(null);
    }

    private void init(AttributeSet attrs) {
        setDialogLayoutResource(R.layout.dialog_edittext_preference);
        setPositiveButtonText(android.R.string.ok);
        setNegativeButtonText(android.R.string.cancel);
        
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.EditTextPreference);
            mMinValue = a.getInt(R.styleable.EditTextPreference_editTextMinValue, 0);
            mMaxValue = a.getInt(R.styleable.EditTextPreference_editTextMaxValue, 100);
            mCurrentValue = a.getInt(R.styleable.EditTextPreference_editTextCurrentValue, 50);
            mUnit = a.getString(R.styleable.EditTextPreference_editTextUnit);
            if (mUnit == null) mUnit = "";
            a.recycle();
        }
        
        setSummary(getSummaryText());
    }

    private String getSummaryText() {
        return getContext().getString(R.string.pref_summary_format, mCurrentValue, mUnit, mMinValue, mMaxValue);
    }

    public void setValue(int value) {
        if (value < mMinValue) value = mMinValue;
        if (value > mMaxValue) value = mMaxValue;
        
        mCurrentValue = value;
        setSummary(getSummaryText());
        
        if (shouldPersist()) {
            persistInt(value);
        }
        notifyChanged();
    }

    public int getValue() {
        return mCurrentValue;
    }

    public void setMinValue(int minValue) {
        mMinValue = minValue;
        if (mCurrentValue < mMinValue) {
            mCurrentValue = mMinValue;
        }
        setSummary(getSummaryText());
    }

    public void setMaxValue(int maxValue) {
        mMaxValue = maxValue;
        if (mCurrentValue > mMaxValue) {
            mCurrentValue = mMaxValue;
        }
        setSummary(getSummaryText());
    }

    public void setUnit(String unit) {
        mUnit = unit;
        setSummary(getSummaryText());
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getInt(index, mCurrentValue);
    }

    @Override
    protected void onSetInitialValue(Object defaultValue) {
        if (defaultValue == null) {
            defaultValue = mCurrentValue;
        }
        setValue(getPersistedInt((Integer) defaultValue));
    }

    public static class EditTextPreferenceDialogFragment extends PreferenceDialogFragmentCompat {
        private EditText mEditText;
        private int mMinValue;
        private int mMaxValue;

        public static EditTextPreferenceDialogFragment newInstance(String key) {
            EditTextPreferenceDialogFragment fragment = new EditTextPreferenceDialogFragment();
            Bundle b = new Bundle(1);
            b.putString(ARG_KEY, key);
            fragment.setArguments(b);
            return fragment;
        }

        @Override
        protected void onBindDialogView(View view) {
            super.onBindDialogView(view);
            
            mEditText = view.findViewById(R.id.edit_text);
            if (mEditText == null) {
                throw new IllegalStateException("Dialog view must contain an EditText with id 'edit_text'");
            }
            
            // 获取Preference实例
            EditTextPreference preference = (EditTextPreference) getPreference();
            mMinValue = preference.mMinValue;
            mMaxValue = preference.mMaxValue;
            
            // 设置初始值
            mEditText.setText(String.valueOf(preference.getValue()));
            mEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
            mEditText.selectAll();
        }

        @Override
        public void onDialogClosed(boolean positiveResult) {
            if (positiveResult) {
                String valueStr = mEditText.getText().toString();
                if (!valueStr.isEmpty()) {
                    try {
                        int value = Integer.parseInt(valueStr);
                        // 严格限制范围：30-60 FPS
                        if (value < 30) {
                            value = 30;
                            Toast.makeText(getContext(), "帧率不能低于30 FPS，已自动调整", Toast.LENGTH_SHORT).show();
                        } else if (value > 60) {
                            value = 60;
                            Toast.makeText(getContext(), "帧率不能高于60 FPS，已自动调整", Toast.LENGTH_SHORT).show();
                        }
                        
                        EditTextPreference preference = (EditTextPreference) getPreference();
                        preference.setValue(value);
                        
                        // 触发偏好改变监听器
                        if (preference.getOnPreferenceChangeListener() != null) {
                            preference.getOnPreferenceChangeListener().onPreferenceChange(preference, value);
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "请输入有效的数字", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }
}