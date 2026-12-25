package in.thinktek.aayaa.tools.xintro.introduction;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.Serializable;
import java.security.InvalidParameterException;

import in.thinktek.aayaa.tools.xintro.introduction.entities.IntroFragmentModel;

/**
 * Created by yonatan on 08/03/16.
 */
public abstract class IntroFragment extends Fragment implements Serializable {
    public static final String TAG = IntroFragment.class.getSimpleName();
    /**
     * The Intro fragment model object.
     */
    protected IntroFragmentModel introFragmentModelObject;

    /**
     * This method should return the View to inflate for the IntroFragment.
     *
     * Example:
     * return inflater.inflate(R.layout.base_fragment_layout, container, false);
     *
     * @param inflater  the inflater
     * @param container the container
     * @return the view to inflate
     * @see SimpleIntroFragment
     */
    public abstract View getViewToInflate(LayoutInflater inflater, ViewGroup container);

    /**
     * This method should set the title of the fragment by the given parameters.
     *
     * @param title the title
     */
    public abstract void setTitle(String title);

    public abstract void setSubTitle(String subTitle);

    /**
     * This method should set the image in the fragment by the given parameter (drawable resource ID).
     *
     * @param image the image
     * @see SimpleIntroFragment
     */
    public abstract void setImage(@DrawableRes int image,String glideImage);

    /**
     * This method should set the image elevation by the given parameter.
     *
     * @param imageElevation the image elevation
     * @see SimpleIntroFragment
     */
    public abstract void setImageElevation(float imageElevation);

    /**
     * This method should set the description of the fragment by the given parameter.
     *
     * @param description the description
     * @see SimpleIntroFragment
     */
    public abstract void setDescription(String description);

    /**
     * This method should set the fragment's background color by the given color.
     *
     * @param backgroundColor the background color
     * @see SimpleIntroFragment
     */
    public abstract void setBackgroundColor(int backgroundColor);

    /**
     * This method should set the title text color by the given color.
     *
     * @param titleColor the title color
     * @see SimpleIntroFragment
     */
    public abstract void setTitleTextColor(int titleColor);

    /**
     * This method should set the description text color by the given color.
     *
     * @param descriptionTextColor the description text color
     * @see SimpleIntroFragment
     */
    public abstract void setDescriptionTextColor(int descriptionTextColor);

    /**
     * This method should initialize its components and sets all the variables.
     * This method must add its components and call for the setters by the parameters of introFragmentModel.
     *
     * @param view               the view
     * @param introFragmentModel the intro fragment model
     * @see SimpleIntroFragment
     */
    public abstract void initialize(View view, IntroFragmentModel introFragmentModel);

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView");
        View view = getViewToInflate(inflater, container);
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            introFragmentModelObject = (IntroFragmentModel) bundle.get("introFragmentModelObject");
        } else {
            throw new InvalidParameterException("Unable to create IntroFragment without 'introFragmentModelObject' bundle as parameter for the fragment.");
        }

        initialize(view, introFragmentModelObject);

        return view;
    }
}
