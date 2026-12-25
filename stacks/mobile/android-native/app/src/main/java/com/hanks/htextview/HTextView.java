package com.hanks.htextview;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * AndroidX-native animated text view compatible with legacy HTextView XML/API.
 */
public class HTextView extends AppCompatTextView {

    private HTextViewType animateType = HTextViewType.EVAPORATE;

    public HTextView(@NonNull Context context) {
        super(context);
    }

    public HTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public HTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setAnimateType(@Nullable HTextViewType type) {
        if (type != null) {
            this.animateType = type;
        }
    }

    public HTextViewType getAnimateType() {
        return animateType;
    }

    public void animateText(@Nullable CharSequence text) {
        animate().cancel();
        setAlpha(0.2f);
        setText(text != null ? text : "");
        animate().alpha(1f).setDuration(150).start();
    }
}
