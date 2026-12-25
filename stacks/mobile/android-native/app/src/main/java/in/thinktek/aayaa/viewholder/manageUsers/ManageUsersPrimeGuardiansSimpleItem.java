package in.thinktek.aayaa.viewholder.manageUsers;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersGuardianActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeGuardiansSimpleItem extends ManageUsersPrimeGuardiansAbstractModelItem<ManageUsersPrimeGuardiansSimpleItem.ParentViewHolder>
        implements IFlexible<ManageUsersPrimeGuardiansSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = ManageUsersPrimeGuardiansSimpleItem.class.getSimpleName();

    public ManageUsersPrimeGuardiansSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_users_guardians;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getGuardianName() != null && getGuardianName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getGuardianName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getGuardianName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewStudentName.setText("Student - " + getStudentName());
            holder.textViewStudentName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

            holder.textViewCourseName.setText("Course - " + getSchoolCourseYearName());
            holder.textViewCourseName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseName.setTextColor(ContextCompat.getColor(holder.textViewCourseName.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDateCreated.setText("Date - " + getDateCreatedTag());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewUserSchoolName.setText("School - " + getSchoolName());
            holder.textViewUserSchoolName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserSchoolName.setTextColor(ContextCompat.getColor(holder.textViewUserSchoolName.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getUserIsOnline() > 0) {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_not_available));
            }

            if (getGuardianReceiveSmsNotification() > 0) {
                holder.imageViewSmsNotification.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewSmsNotification.setImageResource(R.drawable.ic_request_denied_24dp);
            }

            if (getGuardianActivateApp() > 0) {
                holder.imageViewAppIsActivated.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewAppIsActivated.setImageResource(R.drawable.ic_request_denied_24dp);
            }

            if (getGuardianHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getGuardianImageLink();

                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getGuardianAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getUserSubAccountType())));
            }


            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersGuardianActivity.class);
                    launchNewIntent.putExtra("type", "edit");
                    launchNewIntent.putExtra("guardian_id", getGuardianId());
                    launchNewIntent.putExtra("guardian_name", getGuardianName());
                    view.getContext().startActivity(launchNewIntent);
                    ((Activity) view.getContext()).finish();
                }
            });
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = getStudentName();
        Log.v(TAG, "filter called! "+getGuardianName().toLowerCase().trim().contains(constraint));
        return (name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewStudentName, textViewDateCreated,
                textViewUserSchoolName, textViewCourseName;
        private ImageView imageViewSmsNotification, imageViewAppIsActivated, imageViewUserIsOnline;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);
            this.circleImageViewUserPic = (CircleImageView) view.findViewById(R.id.circle_image_view_user_pic);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.textViewStudentName = (TextView) view.findViewById(R.id.text_view_student_name);
            this.textViewCourseName = (TextView) view.findViewById(R.id.text_view_course_year_name);
            this.textViewDateCreated = (TextView) view.findViewById(R.id.text_view_user_date_created);
            this.textViewUserSchoolName = (TextView) view.findViewById(R.id.text_view_user_school_name);

            this.imageViewUserIsOnline = (ImageView) view.findViewById(R.id.image_view_user_online);
            this.imageViewSmsNotification = (ImageView) view.findViewById(R.id.image_view_sms_notification);
            this.imageViewAppIsActivated = (ImageView) view.findViewById(R.id.image_view_app_is_activated);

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
        return "ManageUsersPrimeGuardiansSimpleItem[" + super.toString() + "]";
    }

}