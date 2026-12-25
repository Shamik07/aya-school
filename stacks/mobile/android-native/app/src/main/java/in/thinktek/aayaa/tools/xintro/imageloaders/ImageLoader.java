package in.thinktek.aayaa.tools.xintro.imageloaders;

import android.content.Context;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

/**
 * Created by yonatan on 23/03/16.
 */
public interface ImageLoader {
    /**
     * This method should load the drawable to the target using the context.
     *
     * @param context  the context
     * @param target   the target
     * @param drawable the drawable
     */
    void loadImage(Context context, ImageView target, @DrawableRes int drawable);
}
