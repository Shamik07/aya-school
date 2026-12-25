package in.thinktek.aayaa.tools.xintro.transformers;

import android.view.View;

import androidx.viewpager.widget.ViewPager;

/**
 * Created by yonatan on 12/03/16.
 */
public class FadeTransformer implements ViewPager.PageTransformer {
    public void transformPage(View view, float position) {
        view.setTranslationX(view.getWidth() * -position);

        if (position <= -1.0F || position >= 1.0F) {
            view.setAlpha(0.0F);
        } else if (position == 0.0F) {
            view.setAlpha(1.0F);
        } else {
            // position is between -1.0F & 0.0F OR 0.0F & 1.0F
            view.setAlpha(1.0F - Math.abs(position));
        }
    }
}

