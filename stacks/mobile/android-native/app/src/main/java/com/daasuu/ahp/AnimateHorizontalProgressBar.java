package com.daasuu.ahp;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.util.AttributeSet;
import android.widget.ProgressBar;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import in.thinktek.aayaa.R;

/**
 * AndroidX-native animated horizontal progress bar compatible with legacy com.daasuu.ahp XML/API.
 */
public class AnimateHorizontalProgressBar extends ProgressBar {

    public AnimateHorizontalProgressBar(Context context) {
        this(context, null);
    }

    public AnimateHorizontalProgressBar(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, android.R.attr.progressBarStyleHorizontal);
    }

    public AnimateHorizontalProgressBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, android.R.attr.progressBarStyleHorizontal);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.AnimateHorizontalProgressBar);
            int bg = a.getColor(R.styleable.AnimateHorizontalProgressBar_ahp_backgroundColor, Color.LTGRAY);
            int fg = a.getColor(R.styleable.AnimateHorizontalProgressBar_ahp_progressColor, Color.GREEN);
            a.recycle();
            setProgressBackgroundTintList(ColorStateList.valueOf(bg));
            setProgressTintList(ColorStateList.valueOf(fg));
        }
    }

    public void setMaxWithAnim(int max) {
        setMax(Math.max(1, max));
    }

    public void setProgressWithAnim(int progress) {
        int clamped = Math.max(0, Math.min(progress, getMax()));
        ObjectAnimator animator = ObjectAnimator.ofInt(this, "progress", getProgress(), clamped);
        animator.setDuration(250);
        animator.start();
    }

    public void setProgressColor(@ColorInt int color) {
        setProgressTintList(ColorStateList.valueOf(color));
    }

    public void setBackgroundColorCompat(@ColorInt int color) {
        setProgressBackgroundTintList(ColorStateList.valueOf(color));
    }
}
