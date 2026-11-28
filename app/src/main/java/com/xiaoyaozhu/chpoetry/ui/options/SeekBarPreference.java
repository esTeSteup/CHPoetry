package com.xiaoyaozhu.chpoetry.ui.options;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.xiaoyaozhu.chpoetry.R;

/**
 * 自定义SeekBar Preference，用于数值调节
 */
public class SeekBarPreference extends Preference {
    private int mMinValue = 0;
    private int mMaxValue = 100;
    private int mCurrentValue = 50;
    private String mUnit = "";
    private TextView mValueTextView;
    private boolean mTrackingTouch = false;

    public SeekBarPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(attrs);
    }

    public SeekBarPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    public SeekBarPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public SeekBarPreference(Context context) {
        super(context);
        init(null);
    }

    private void init(AttributeSet attrs) {
        setLayoutResource(R.layout.preference_seekbar);
        
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.SeekBarPreference);
            mMinValue = a.getInt(R.styleable.SeekBarPreference_seekBarMinValue, 0);
            mMaxValue = a.getInt(R.styleable.SeekBarPreference_seekBarMaxValue, 100);
            mCurrentValue = a.getInt(R.styleable.SeekBarPreference_seekBarCurrentValue, 50);
            mUnit = a.getString(R.styleable.SeekBarPreference_seekBarUnit);
            if (mUnit == null) mUnit = "";
            a.recycle();
        }
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        
        SeekBar seekBar = (SeekBar) holder.findViewById(R.id.seekbar);
        mValueTextView = (TextView) holder.findViewById(R.id.value_text);
        
        if (seekBar != null && mValueTextView != null) {
            seekBar.setMax(mMaxValue - mMinValue);
            seekBar.setProgress(mCurrentValue - mMinValue);
            updateValueText();
            
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && !mTrackingTouch) {
                        mCurrentValue = progress + mMinValue;
                        updateValueText();
                        if (shouldPersist()) {
                            persistInt(mCurrentValue);
                        }
                        notifyChanged();
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                    mTrackingTouch = true;
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    mTrackingTouch = false;
                    mCurrentValue = seekBar.getProgress() + mMinValue;
                    updateValueText();
                    
                    if (shouldPersist()) {
                        persistInt(mCurrentValue);
                    }
                    
                    // 触发偏好改变监听器
                    if (getOnPreferenceChangeListener() != null) {
                        getOnPreferenceChangeListener().onPreferenceChange(SeekBarPreference.this, mCurrentValue);
                    }
                }
            });
        }
    }

    private void updateValueText() {
        if (mValueTextView != null) {
            mValueTextView.setText(String.valueOf(mCurrentValue) + mUnit);
        }
    }

    public void setValue(int value) {
        if (value < mMinValue) value = mMinValue;
        if (value > mMaxValue) value = mMaxValue;
        
        mCurrentValue = value;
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
    }

    public void setMaxValue(int maxValue) {
        mMaxValue = maxValue;
        if (mCurrentValue > mMaxValue) {
            mCurrentValue = mMaxValue;
        }
    }

    public void setUnit(String unit) {
        mUnit = unit;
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

    @Override
    protected Parcelable onSaveInstanceState() {
        final Parcelable superState = super.onSaveInstanceState();
        if (isPersistent()) {
            return superState;
        }

        final SavedState myState = new SavedState(superState);
        myState.currentValue = mCurrentValue;
        myState.minValue = mMinValue;
        myState.maxValue = mMaxValue;
        return myState;
    }

    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        if (state == null || !state.getClass().equals(SavedState.class)) {
            super.onRestoreInstanceState(state);
            return;
        }

        SavedState myState = (SavedState) state;
        super.onRestoreInstanceState(myState.getSuperState());
        mCurrentValue = myState.currentValue;
        mMinValue = myState.minValue;
        mMaxValue = myState.maxValue;
        notifyChanged();
    }

    private static class SavedState extends BaseSavedState {
        int currentValue;
        int minValue;
        int maxValue;

        public SavedState(Parcel source) {
            super(source);
            currentValue = source.readInt();
            minValue = source.readInt();
            maxValue = source.readInt();
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeInt(currentValue);
            dest.writeInt(minValue);
            dest.writeInt(maxValue);
        }

        public SavedState(Parcelable superState) {
            super(superState);
        }

        public static final Creator<SavedState> CREATOR = new Creator<SavedState>() {
            @Override
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            @Override
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
    }
}