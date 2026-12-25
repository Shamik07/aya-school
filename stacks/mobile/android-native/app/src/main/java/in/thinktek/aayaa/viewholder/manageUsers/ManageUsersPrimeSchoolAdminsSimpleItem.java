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
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersSchoolAdminActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeSchoolAdminsSimpleItem extends ManageUsersPrimeSchoolAdminsAbstractModelItem<ManageUsersPrimeSchoolAdminsSimpleItem.ParentViewHolder>
        implements IFlexible<ManageUsersPrimeSchoolAdminsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageUsersPrimeSchoolAdminsSimpleItem.class.getSimpleName();

    public ManageUsersPrimeSchoolAdminsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_users_school_admin;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getSchoolAdminName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewJobTitle.setText("Job title - " + getSchoolAdminJobTitle());
            holder.textViewJobTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewJobTitle.setTextColor(ContextCompat.getColor(holder.textViewJobTitle.getContext(),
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
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext()
                        , R.drawable.circle_user_available));
            } else {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext()
                        , R.drawable.circle_user_not_available));
            }

            if (getSchoolAdminReceiveSmsNotification() > 0) {
                holder.imageViewSmsNotification.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewSmsNotification.setImageResource(R.drawable.ic_request_denied_24dp);
            }

            if (getSchoolAdminActivateApp() > 0) {
                holder.imageViewAppIsActivated.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewAppIsActivated.setImageResource(R.drawable.ic_request_denied_24dp);
            }

            if (getSchoolAdminHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getSchoolAdminImageLink();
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

                holder.textViewUserAbb.setText(getSchoolAdminAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getUserSubAccountType())));
            }
        }

        holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersSchoolAdminActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("school_admin_id", getSchoolAdminId());
                launchNewIntent.putExtra("activity_title", getSchoolAdminName());
                view.getContext().startActivity(launchNewIntent);
                ((Activity) view.getContext()).finish();
            }
        });

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if ((getSchoolAdminName()).toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getSchoolAdminName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = getSchoolAdminName();
        Log.v(TAG, "filter called! "+getSchoolAdminName().toLowerCase().trim().contains(constraint));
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
        private TextView textViewUserAbb, textViewUserName, textViewDateCreated,
                textViewUserSchoolName, textViewJobTitle;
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
            this.textViewJobTitle = (TextView) view.findViewById(R.id.text_view_job_title);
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
        return "ManageUsersPrimeSchoolAdminsSimpleItem[" + super.toString() + "]";
    }

}