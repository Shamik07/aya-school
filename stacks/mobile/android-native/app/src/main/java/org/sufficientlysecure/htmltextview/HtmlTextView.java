package org.sufficientlysecure.htmltextview;

import android.content.Context;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.text.HtmlCompat;

/**
 * AndroidX-native HtmlTextView using HtmlCompat.
 */
public class HtmlTextView extends AppCompatTextView {

    public HtmlTextView(@NonNull Context context) {
        super(context);
    }

    public HtmlTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public HtmlTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setHtml(@Nullable String html) {
        if (html == null) {
            setText("");
            return;
        }
        setText(HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT));
        setMovementMethod(LinkMovementMethod.getInstance());
    }
}
