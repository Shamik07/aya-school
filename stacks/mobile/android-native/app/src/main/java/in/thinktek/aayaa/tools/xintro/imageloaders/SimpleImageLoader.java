package in.thinktek.aayaa.tools.xintro.imageloaders;

import android.content.Context;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.core.content.ContextCompat;

/**
 * Load the images with the View.setImageDrawable();.
 * This is NOT RECOMMENDED.
 *
 * @see ImageLoader
 * @see GlideImageLoader
 * @since 1.0
 * @deprecated This should not be use, use GlideImageLoader instead.
 */
@Deprecated
public class SimpleImageLoader implements ImageLoader {
    @Override
    public void loadImage(Context context, ImageView target, @DrawableRes int drawable) {
        target.setImageDrawable(ContextCompat.getDrawable(context, drawable));
    }
}
