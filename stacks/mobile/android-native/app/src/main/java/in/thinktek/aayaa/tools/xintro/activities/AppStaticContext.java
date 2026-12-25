package in.thinktek.aayaa.tools.xintro.activities;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.viewpager.widget.ViewPager;

import java.util.ArrayList;

import in.thinktek.aayaa.tools.xintro.imageloaders.ImageLoader;
import in.thinktek.aayaa.tools.xintro.introduction.entities.IntroFragmentModel;

/**
 * HACK ALERT!
 * Created by yonatan on 23/03/16.
 */
//TODO: remove this hack class.
public class AppStaticContext {
    @Nullable
    public static ArrayList<IntroFragmentModel> introFragmentModelArrayList;
    @Nullable
    public static ViewPager.PageTransformer pageTransformer;
    @Nullable
    public static XintroActivity.OnFragmentChangedListener onFragmentChangedListener;
    @Nullable
    public static XintroActivity.OnIntroductionFinishedListener onIntroductionFinishedListener;
    public static ImageLoader customImageLoader;
    public static Context callerContext;
}
