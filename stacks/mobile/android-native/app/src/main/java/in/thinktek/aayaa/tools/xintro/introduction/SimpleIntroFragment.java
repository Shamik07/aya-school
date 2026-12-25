package in.thinktek.aayaa.tools.xintro.introduction;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.annotation.TargetApi;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.xintro.activities.AppStaticContext;
import in.thinktek.aayaa.tools.xintro.imageloaders.GlideImageLoader;
import in.thinktek.aayaa.tools.xintro.introduction.entities.IntroFragmentModel;

/**
 * Created by yonatan on 08/03/16.
 */
public class SimpleIntroFragment extends IntroFragment {
    public static final String TAG = SimpleIntroFragment.class.getSimpleName();

    TextView mTitleTextView;
    TextView mSubTitleTextView;
    TextView mDescriptionTextView;
    ImageView mImageView;
    private View mView;
    private RelativeLayout mBaseRelativeView;
    int backgroundColor = ColorProvider.ColorDark("Main");

    @Override
    public View getViewToInflate(LayoutInflater inflater, ViewGroup container) {
        return inflater.inflate(R.layout.base_fragment_layout, container, false);
    }

    @Override
    public void setTitle(String title) {
        mTitleTextView.setText(title);
    }

    @Override
    public void setSubTitle(String subTitle) {
        if(subTitle.equalsIgnoreCase("")){
            mSubTitleTextView.setVisibility(GONE);
        }else{
            mSubTitleTextView.setText(subTitle);
        }

    }

    @Override
    public final void setImage(int image,String glideImage) {
        if(glideImage.equalsIgnoreCase("")){
            if (image == 0) {
                // dont try to load null images.
                return;
            }

            if (AppStaticContext.customImageLoader != null) {
                AppStaticContext.customImageLoader.loadImage(getContext(), mImageView, image);
            } else {
                new GlideImageLoader().loadImage(getContext(), mImageView, image);
            }
        }else{
            /*Glide.with(getContext())
                    .load(glideImage)
                    .asBitmap()
                    .fitCenter()
                    .placeholder(R.drawable.gif_loading)
                    .into(mImageView);*/

            Glide.with(getContext())
                    .load(glideImage)
                    .thumbnail(Glide.with(getContext())
                            .load(R.drawable.gif_loading))
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .fitCenter())
                    .into(mImageView);
        }
    }

    @Override
    @TargetApi(android.os.Build.VERSION_CODES.LOLLIPOP)
    public void setImageElevation(float imageElevation) {
        mImageView.setElevation(imageElevation);
    }

    @Override
    public void setDescription(String description) {
        mDescriptionTextView.setText(description);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void setBackgroundColor(int backgroundColor) {
        if (backgroundColor == 0) {
            return;
        }
        this.backgroundColor = backgroundColor;
        mBaseRelativeView.setBackgroundColor(backgroundColor);
    }

    @Override
    public void setTitleTextColor(int titleColor) {
        if (titleColor == 0) {
            return;
        }
        mTitleTextView.setTextColor(titleColor);
        mSubTitleTextView.setTextColor(titleColor);
        mDescriptionTextView.setTextColor(titleColor);
    }

    @Override
    public void setDescriptionTextColor(int descriptionTextColor) {
        if (descriptionTextColor == 0) {
            return;
        }
        mDescriptionTextView.setTextColor(descriptionTextColor);
    }

    @Override
    public void initialize(View view, IntroFragmentModel introFragmentModel) {
        mView = view;
        mTitleTextView = mView.findViewById(R.id.titleTextView);
        mSubTitleTextView = mView.findViewById(R.id.subTitleTextView);
        mDescriptionTextView = mView.findViewById(R.id.descriptionTextView);
        mImageView = mView.findViewById(R.id.imageView);
        mBaseRelativeView = mView.findViewById(R.id.baseRelativeView);

        mTitleTextView.setTypeface(mTypefaceHeading);
        mSubTitleTextView.setTypeface(mTypefaceHeading);
        mDescriptionTextView.setTypeface(mTypefaceSubHeading);

        setTitle(introFragmentModel.getTitle());
        setSubTitle(introFragmentModel.getSubTitle());
        setDescription(introFragmentModel.getDescription());
        setImage(introFragmentModel.getImage(),introFragmentModel.getGlideImage());
        setBackgroundColor(introFragmentModel.getBackgroundColor());
        setTitleTextColor(introFragmentModel.getTitleTextColor());
        setDescriptionTextColor(introFragmentModel.getDescriptionTextColor());
    }

}
