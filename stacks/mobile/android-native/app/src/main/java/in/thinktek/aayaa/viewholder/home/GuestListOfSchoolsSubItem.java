package in.thinktek.aayaa.viewholder.home;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestListOfSchoolsSubItem extends GuestListOfSchoolsAbstractModelItem<GuestListOfSchoolsSubItem.ChildViewHolder>
        implements ISectionable<GuestListOfSchoolsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = GuestListOfSchoolsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public GuestListOfSchoolsSubItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public IHeader getHeader() {
        return header;
    }

    @Override
    public void setHeader(IHeader header) {
        this.header = header;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_list_of_schools;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getGuestListOfSchoolsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.linearLayoutMain.setVisibility(View.VISIBLE);

            holder.textViewSchoolName.setText(getSchoolTitle());
            holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSchoolName.setTextColor(ContextCompat.getColor(holder.textViewSchoolName.getContext(),
                    ColorProvider.ColorUserPrimaryText("Main")));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                if(getCourseId() > 0){
                    holder.textViewCourseTitle.setText("Visited");
                }else{
                    holder.textViewCourseTitle.setText("Not visited");
                }
            }else{
                holder.textViewCourseTitle.setText(getCourseTitle());
            }

            holder.textViewCourseTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseTitle.setTextColor(ContextCompat.getColor(holder.textViewCourseTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewAddress.setText(getAddress());
            holder.textViewAddress.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAddress.setTextColor(ContextCompat.getColor(holder.textViewAddress.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDistance.setText(getDistanceTag());
            holder.textViewDistance.setTextColor(ContextCompat.getColor(
                    holder.textViewDistance.getContext(), R.color.ColorWhite));
            holder.textViewDistance.setBackground(ContextCompat.getDrawable(
                    holder.textViewDistance.getContext(), R.drawable.rounded_background));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                    holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (getSchoolHasImage() > 0) {
                holder.circleImageViewSchoolPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSchoolPic.setVisibility(View.VISIBLE);
                if (getIsPrime() > 0) {
                    holder.imageViewIsPrime.setVisibility(View.VISIBLE);
                } else {
                    holder.imageViewIsPrime.setVisibility(View.GONE);
                }

                holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.GONE);
                holder.textViewSchoolAbb.setVisibility(View.GONE);

                String imageLink = getSchoolImage();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSchoolPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSchoolPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSchoolPic.getContext()).clear(
                            holder.circleImageViewSchoolPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSchoolPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSchoolPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary("Main")));
                holder.circleImageViewSchoolPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSchoolPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.VISIBLE);
                holder.textViewSchoolAbb.setVisibility(View.VISIBLE);

                if (getIsPrime() > 0) {
                    holder.imageViewIsPrime.setVisibility(View.VISIBLE);
                } else {
                    holder.imageViewIsPrime.setVisibility(View.GONE);
                }

                holder.textViewSchoolAbb.setText(getSchoolAbb());
                holder.textViewSchoolAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewSchoolAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSchoolAbb.getContext(), CircleProvider.ColorDark("Main")));
                holder.textViewSchoolAbb.setBackground(ContextCompat.getDrawable(holder.textViewSchoolAbb.getContext(),
                        CircleProvider.ColorDark("Main")));
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Uri gmmIntentUri = Uri.parse("google.navigation:q=" + getSchoolLat() + ","
                                + getSchoolLng()); // "google.navigation:q=28.5675,77.3260"
                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                        mapIntent.setPackage("com.google.android.apps.maps");
                        view.getContext().startActivity(mapIntent);
                    }
                });
            }else{
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), SchoolActivity.class);
                        GUEST_SCHOOL_ID = getGuestSchoolId();
                        GUEST_SCHOOL_NAME = getSchoolTitle();
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getSchoolTitle());
                        launchNewIntent.putExtra("guest_school_id", GUEST_SCHOOL_ID);
                        launchNewIntent.putExtra("guest_school_title", GUEST_SCHOOL_NAME);
                        view.getContext().startActivity(launchNewIntent);
                        //((Activity) view.getContext()).finish();
                    }
                });
            }
        }


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSchoolTitle() != null && getSchoolTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSchoolName, getSchoolTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getCourseTitle() != null && getCourseTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewCourseTitle, getCourseTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        String secondName = "";

        if (getSchoolTitle() != null) {
            name = getSchoolTitle();
        }

        if (getCourseTitle() != null) {
            secondName = getCourseTitle();
        }

        if (getSchoolTitle() != null && name.toLowerCase().trim().contains(constraint)) {
            return (getSchoolTitle() != null && name.toLowerCase().trim().contains(constraint));
        } else {
            return (getCourseTitle() != null && secondName.toLowerCase().trim().contains(constraint));
        }
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutMain;
        private RelativeLayout relativeLayoutInnerTextViewSchoolAbb, relativeLayoutImageViewSchoolPic;
        private TextView textViewSchoolAbb, textViewSchoolName, textViewCourseTitle, textViewAddress,
                textViewDistance;
        private CircleImageView circleImageViewSchoolPic;
        private View viewDivider;
        private ImageView imageViewIsPrime;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_linear_layout);

            this.linearLayoutMain = (LinearLayout) view.findViewById(R.id.linear_layout_main);

            this.relativeLayoutImageViewSchoolPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_school_pic);
            this.circleImageViewSchoolPic = (CircleImageView) view.findViewById(R.id.circle_image_view_school_pic);

            this.relativeLayoutInnerTextViewSchoolAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_school_abb);
            this.textViewSchoolAbb = (TextView) view.findViewById(R.id.text_view_school_abb);

            this.imageViewIsPrime = (ImageView) view.findViewById(R.id.image_view_is_prime);

            this.textViewSchoolName = (TextView) view.findViewById(R.id.text_view_school_name);
            this.textViewCourseTitle = (TextView) view.findViewById(R.id.text_view_course_title);
            this.textViewAddress = (TextView) view.findViewById(R.id.text_view_address);

            this.textViewDistance = (TextView) view.findViewById(R.id.text_view_distance);

            this.viewDivider = (View) view.findViewById(R.id.view_divider);
        }

        @Override
        public float getActivationElevation() {
            return in.thinktek.aayaa.tools.Utils.dpToPx(itemView.getContext(), 4f);
        }

        @Override
        public void scrollAnimators(@NonNull List<Animator> animators, int position, boolean isForward) {
            AnimatorHelper.scaleAnimator(animators, itemView, 0f);
        }
    }

    @Override
    public String toString() {
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}