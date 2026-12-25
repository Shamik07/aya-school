package com.hsalf.smilerating;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

/**
 * AndroidX-native rating bar compatible with legacy SmileRating API.
 */
public class SmileRating extends LinearLayout {

    private final String[] labels = new String[]{"Terrible", "Bad", "Okay", "Good", "Great"};
    private final TextView[] buttons = new TextView[5];
    private int selectedSmile = BaseRating.OKAY;
    @ColorInt
    private int selectedColor = Color.BLACK;
    @ColorInt
    private int nonSelectedColor = Color.GRAY;
    private Typeface typeface;

    public SmileRating(Context context) {
        this(context, null);
    }

    public SmileRating(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmileRating(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            TextView tv = new TextView(context);
            tv.setText(labels[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(8, 16, 8, 16);
            LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(lp);
            tv.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (isEnabled()) {
                        setSelectedSmile(idx, true);
                    }
                }
            });
            buttons[i] = tv;
            addView(tv);
        }
        refreshViews();
    }

    public void setNameForSmile(int smile, String name) {
        if (smile >= 0 && smile < buttons.length && name != null) {
            labels[smile] = name;
            buttons[smile].setText(name);
        }
    }

    public void setTypeface(@Nullable Typeface typeface) {
        this.typeface = typeface;
        refreshViews();
    }

    public void setTextNonSelectedColor(@ColorInt int color) {
        this.nonSelectedColor = color;
        refreshViews();
    }

    public void setTextSelectedColor(@ColorInt int color) {
        this.selectedColor = color;
        refreshViews();
    }

    public void setSelectedSmile(int smile, boolean animate) {
        if (smile >= 0 && smile < buttons.length) {
            this.selectedSmile = smile;
            refreshViews();
        }
    }

    public int getRating() {
        return selectedSmile + 1;
    }

    private void refreshViews() {
        for (int i = 0; i < buttons.length; i++) {
            TextView tv = buttons[i];
            if (tv == null) continue;
            boolean selected = (i == selectedSmile);
            tv.setTextColor(selected ? selectedColor : nonSelectedColor);
            if (typeface != null) {
                tv.setTypeface(typeface, selected ? Typeface.BOLD : Typeface.NORMAL);
            } else {
                tv.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
            }
        }
    }
}
