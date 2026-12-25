package in.thinktek.aayaa.viewholder.alumniManagement;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentApplicationActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementApplicationsSubItem extends AlumniManagementApplicationsAbstractModelItem<AlumniManagementApplicationsSubItem.ChildViewHolder>
        implements ISectionable<AlumniManagementApplicationsSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = AlumniManagementApplicationsSubItem.class.getSimpleName();

    private IHeader header;

    public AlumniManagementApplicationsSubItem(String id) {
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
        return R.layout.list_item_alumni_application;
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
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewRequestUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRequestUserName.setTextColor(ContextCompat.getColor(holder.textViewRequestUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText("Guest")));

            holder.textViewYearBatchTag.setText("Year - "+getYearBatchTag());
            holder.textViewYearBatchTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPhoneNumber.setTextColor(ContextCompat.getColor(holder.textViewPhoneNumber.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewPhoneNumber.setVisibility(View.VISIBLE);
            holder.textViewEmail.setVisibility(View.VISIBLE);

            holder.textViewPhoneNumber.setText("Phone - " + getUserPhoneNumber());
            holder.textViewPhoneNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPhoneNumber.setTextColor(ContextCompat.getColor(holder.textViewPhoneNumber.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewEmail.setText("Email - " + getUserEmail());
            holder.textViewEmail.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewEmail.setTextColor(ContextCompat.getColor(holder.textViewEmail.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsReplied() > 0) {
                holder.textViewDateCreatedTimeStamp.setText(getDateModified());
                if (getIsApproved() > 0) {
                    holder.imageViewRequestApproved.setVisibility(View.VISIBLE);
                    holder.imageViewRequestApproved.setImageDrawable(ContextCompat.getDrawable(holder.imageViewRequestApproved.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewRequestApproved.setVisibility(View.VISIBLE);
                    holder.imageViewRequestApproved.setImageDrawable(ContextCompat.getDrawable(holder.imageViewRequestApproved.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }
            } else {
                holder.imageViewRequestApproved.setVisibility(View.GONE);
                holder.textViewDateCreatedTimeStamp.setText(getDateCreated());
            }

            if (getUserIsOnline() > 0) {
                holder.textViewRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.textViewRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_not_available));
            }


            holder.textViewDateCreatedTimeStamp.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreatedTimeStamp.setTextColor(ContextCompat.getColor(holder.textViewDateCreatedTimeStamp.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewRequestUserName.setText(getUserName());
            holder.textViewRequestUserName.setTextColor(ContextCompat.getColor(holder.textViewRequestUserName.getContext(),
                    ColorProvider.ColorPrimary("Guest")));

            if (getUserHasImage() > 0) {
                holder.circleImageViewRequestUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                holder.textViewRequestUserAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewRequestUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewRequestUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewRequestUserPic.getContext()).clear(
                            holder.circleImageViewRequestUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewRequestUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewRequestUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary("Guest")));
                holder.circleImageViewRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewRequestUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                holder.textViewRequestUserAbb.setText(getUserAbb());
                holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                        CircleProvider.ColorDark("Guest")));
                holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                        CircleProvider.ColorDark("Guest")));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewRequestUserName, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        if (getIsReplied() > 0) {
            /*Do nothing*/
        } else {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExStudentApplicationActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getUserName());
                    launchNewIntent.putExtra("ex_student_application_id", getExStudentApplicationId());
                    launchNewIntent.putExtra("has_text", getHasText());
                    launchNewIntent.putExtra("has_image", getHasImage());
                    launchNewIntent.putExtra("text", getText());
                    launchNewIntent.putExtra("image_link", getImageLink());
                    launchNewIntent.putExtra("user_name", getUserName());
                    launchNewIntent.putExtra("user_abb", getUserAbb());
                    launchNewIntent.putExtra("user_has_image", getUserHasImage());
                    launchNewIntent.putExtra("user_image_link", getUserImageLink());
                    launchNewIntent.putExtra("email", getUserEmail());
                    launchNewIntent.putExtra("phone_number", getUserPhoneNumber());
                    launchNewIntent.putExtra("is_approved", getIsApproved());
                    launchNewIntent.putExtra("is_replied", getIsReplied());
                    launchNewIntent.putExtra("date_modified", getDateModified());
                    launchNewIntent.putExtra("date_created", getDateCreated());
                    launchNewIntent.putExtra("year_batch", getYearBatchTag());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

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
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutUserDetails;
        private RelativeLayout relativeLayoutInnerTextViewRequestUserAbb;
        private CircleImageView circleImageViewRequestUserPic;
        private TextView textViewRequestUserAbb, textViewRequestUserOnline, textViewRequestUserName,
                textViewYearBatchTag, textViewPhoneNumber,
                textViewEmail, textViewDateCreatedTimeStamp;
        private ImageView imageViewRequestApproved;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);
            this.circleImageViewRequestUserPic = view.findViewById(R.id.circle_image_view_request_user_pic);

            this.relativeLayoutInnerTextViewRequestUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_request_user_abb);
            this.textViewRequestUserAbb = view.findViewById(R.id.text_view_request_user_abb);
            this.textViewRequestUserOnline = view.findViewById(R.id.text_view_user_online);

            this.textViewRequestUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewYearBatchTag = view.findViewById(R.id.text_view_year_batch_tag);
            this.textViewPhoneNumber = view.findViewById(R.id.text_view_phone_number);
            this.textViewEmail = view.findViewById(R.id.text_view_email);

            this.imageViewRequestApproved = view.findViewById(R.id.image_view_request_approved);
            this.textViewDateCreatedTimeStamp = view.findViewById(R.id.text_view_date_created);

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
        return "AlumniManagementApplicationsSubItem[" + super.toString() + "]";
    }

}