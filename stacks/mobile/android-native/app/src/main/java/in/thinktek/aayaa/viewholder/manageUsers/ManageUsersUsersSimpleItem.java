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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersUsersActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersUsersSimpleItem extends ManageUsersUsersAbstractModelItem<ManageUsersUsersSimpleItem.ParentViewHolder>
        implements IFlexible<ManageUsersUsersSimpleItem.ParentViewHolder>,  IFilterable<String> {

    public static final String TAG = ManageUsersUsersSimpleItem.class.getSimpleName();

    public ManageUsersUsersSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_users_users;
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
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(
                    holder.textViewUserName.getContext(), ColorProvider.ColorUserPrimaryText(getPrimaryUserAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewUserId.setText("User id - " + getUserId());
            holder.textViewUserId.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserId.setTextColor(ContextCompat.getColor(holder.textViewUserId.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setText("Date - " + General.timeAgo(getUserDateCreated()));
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewUserEmail.setText("Email - " + getUserEmail());
            holder.textViewUserEmail.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserEmail.setTextColor(ContextCompat.getColor(holder.textViewUserEmail.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewAppVersion.setText("App version - " + getUserAppVersion());
            holder.textViewAppVersion.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAppVersion.setTextColor(ContextCompat.getColor(holder.textViewAppVersion.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getUserIsBlocked() == 1) {
                holder.imageViewUserIsBlocked.setImageResource(R.drawable.ic_request_denied_24dp);
            } else {
                holder.imageViewUserIsBlocked.setImageResource(R.drawable.ic_request_approved_24dp);
            }

            if (getUserOtpVerified() == 1) {
                holder.imageViewOtpVerified.setImageResource(R.drawable.ic_phone_green_600_24dp);

                holder.textViewUserPhone.setText("Phone - " + getUserPhone());
                holder.textViewUserPhone.setVisibility(View.VISIBLE);
                holder.textViewUserPhone.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserPhone.setTextColor(ContextCompat.getColor(holder.textViewUserPhone.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.imageViewOtpVerified.setImageResource(R.drawable.ic_phone_locked_red_600_24dp);
                holder.textViewUserPhone.setVisibility(View.GONE);
            }

            if (getUserIsPrime() > 0) {
                holder.imageViewUserIsPrime.setImageResource(R.drawable.ic_fav_yellow_24dp);
                holder.imageViewUserIsPrime.setVisibility(View.VISIBLE);
                holder.textViewSchool.setVisibility(View.GONE);
            } else {
                holder.imageViewUserIsPrime.setVisibility(View.INVISIBLE);

                holder.textViewSchool.setText("Institute - " + getSchoolName());
                holder.textViewSchool.setVisibility(View.VISIBLE);
                holder.textViewSchool.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSchool.setTextColor(ContextCompat.getColor(holder.textViewSchool.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if (getUserIsOnline() > 0) {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available));
                holder.textViewLastSeen.setVisibility(View.GONE);
            } else {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_not_available));

                holder.textViewLastSeen.setText(getUserLastSeen());
                holder.textViewLastSeen.setVisibility(View.VISIBLE);
                holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if (getUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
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

                if (getUserIsPrime() > 0) {
                    holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getPrimaryUserAccountType())));
                } else {
                    holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Guest")));
                }

                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                if (getUserIsPrime() > 0) {
                    holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getPrimaryUserAccountType())));
                    holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                            CircleProvider.ColorDark(getPrimaryUserAccountType())));
                } else {
                    holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark("Guest")));
                    holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                            CircleProvider.ColorDark("Guest")));
                }
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if (filter != null) {
                    if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersUsersActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getUserName());
                launchNewIntent.putExtra("user_id", getUserId());
                view.getContext().startActivity(launchNewIntent);
                ((Activity) view.getContext()).finish();
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewUserId, textViewDateCreated,
                textViewUserEmail,textViewUserPhone,textViewAppVersion,textViewSchool,textViewLastSeen;
        private ImageView imageViewUserIsOnline, imageViewUserIsPrime, imageViewUserIsBlocked, imageViewOtpVerified;
        private View viewDivider;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_manage_users_users);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewLastSeen = view.findViewById(R.id.text_view_last_seen);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewUserId = view.findViewById(R.id.text_view_user_id);
            this.textViewDateCreated = view.findViewById(R.id.text_view_user_date_created);
            this.textViewUserEmail = view.findViewById(R.id.text_view_user_email);
            this.textViewUserPhone = view.findViewById(R.id.text_view_user_phone);
            this.textViewAppVersion = view.findViewById(R.id.text_view_app_version);
            this.textViewSchool = view.findViewById(R.id.text_view_school);

            this.imageViewUserIsBlocked = view.findViewById(R.id.image_view_user_is_blocked);
            this.imageViewOtpVerified = view.findViewById(R.id.image_view_otp_verified);
            this.imageViewUserIsPrime = view.findViewById(R.id.image_view_is_prime);
            this.imageViewUserIsOnline = view.findViewById(R.id.image_view_user_online);

            this.viewDivider = view.findViewById(R.id.view_divider);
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
        return "ManageUsersUsersSimpleItem[" + super.toString() + "]";
    }

}