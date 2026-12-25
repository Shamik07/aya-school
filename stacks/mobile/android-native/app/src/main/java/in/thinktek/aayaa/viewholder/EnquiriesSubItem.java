package in.thinktek.aayaa.viewholder;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.chat.EnquiryChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EnquiriesSubItem extends EnquiriesAbstractModelItem<EnquiriesSubItem.ChildViewHolder>
        implements ISectionable<EnquiriesSubItem.ChildViewHolder, IHeader>, IFilterable<String>{
    public static final String TAG = EnquiriesSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public EnquiriesSubItem(String id) {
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
        return R.layout.list_item_enquiry;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder, int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
            holder.textViewTitle.setText(getEnquiryTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            switch (getDatabaseType()) {
                case "my": {
                    if (getIsClosed() > 0) {
                        holder.textViewUserName.setVisibility(View.VISIBLE);
                        holder.textViewUserName.setText(getUserName());
                        holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorUserPrimaryText(getEnquiryUserAccountType())));
                    } else {
                        holder.textViewUserName.setVisibility(View.GONE);
                    }

                    holder.textViewSchoolTitle.setVisibility(View.VISIBLE);
                    holder.textViewSchoolTitle.setText(getSchoolTitle());
                    holder.textViewSchoolTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSchoolTitle.setTextColor(ContextCompat.getColor(holder.textViewSchoolTitle.getContext(), ColorProvider.ColorPrimaryText()));
                }
                break;

                case "myschool": {
                    holder.textViewUserName.setVisibility(View.VISIBLE);
                    holder.textViewUserName.setText(getUserName());
                    holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorUserPrimaryText(getEnquiryUserAccountType())));

                    holder.textViewSchoolTitle.setVisibility(View.GONE);
                }
                break;

                case "allguestschool": {
                    holder.textViewUserName.setVisibility(View.VISIBLE);
                    holder.textViewUserName.setText(getUserName());
                    holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorUserPrimaryText(getEnquiryUserAccountType())));

                    holder.textViewSchoolTitle.setVisibility(View.VISIBLE);
                    holder.textViewSchoolTitle.setText(getSchoolTitle());
                    holder.textViewSchoolTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSchoolTitle.setTextColor(ContextCompat.getColor(holder.textViewSchoolTitle.getContext(), ColorProvider.ColorPrimaryText()));
                }
                break;

                default: {
                    holder.textViewUserName.setVisibility(View.VISIBLE);
                    holder.textViewUserName.setText(getUserName());
                    holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorUserPrimaryText(getEnquiryUserAccountType())));

                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                        holder.textViewSchoolTitle.setVisibility(View.GONE);
                    } else {
                        holder.textViewSchoolTitle.setVisibility(View.VISIBLE);
                        holder.textViewSchoolTitle.setText(getSchoolTitle());
                        holder.textViewSchoolTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewSchoolTitle.setTextColor(ContextCompat.getColor(holder.textViewSchoolTitle.getContext(), ColorProvider.ColorPrimaryText()));
                    }
                }
                break;
            }

            switch (getEnquiryType()) {
                case 0: {
                    holder.textViewUrgencyLevel.setText(R.string.enquiry_category_admission);
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.rounded_enquiry_category_admission));
                }
                break;
                case 1: {
                    holder.textViewUrgencyLevel.setText(R.string.enquiry_category_business);
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.rounded_enquiry_category_business));
                }
                break;
                case 2: {
                    holder.textViewUrgencyLevel.setText(R.string.enquiry_category_job_openings);
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.rounded_enquiry_category_job_openings));
                }
                break;
                case 3: {
                    holder.textViewUrgencyLevel.setText(R.string.enquiry_category_others);
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.rounded_enquiry_category_other));
                }
                break;
            }

            holder.textViewLastMessage.setText(getLastMessage());
            holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewDateCreated.setText(getDateCreated());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

            if (getIsOnline() > 0) {
                holder.textViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.circle_user_available));
            } else {
                holder.textViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.circle_user_not_available));
            }

            if (getIsMute() > 0) {
                holder.imageViewIsMute.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewIsMute.setVisibility(View.GONE);
            }

            if (getUnReadMessageCount() > 0) {
                holder.textViewUserIsOnline.setText(String.valueOf(getUnReadMessageCount()));
                holder.textViewUserIsOnline.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserIsOnline.setTextColor(ContextCompat.getColor(holder.textViewUserIsOnline.getContext(), R.color.ColorWhite));
            }

            if (getUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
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

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getEnquiryUserAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getEnquiryUserAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(getEnquiryUserAccountType())));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if(getEnquiryTitle() != null && getEnquiryTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getEnquiryTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
        
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), EnquiryChatActivity.class);
                launchNewIntent.putExtra("enquiry_id", getEnquiryId());
                launchNewIntent.putExtra("chat_title", getUserName());
                launchNewIntent.putExtra("chat_sub_title", getEnquiryTitle());
                launchNewIntent.putExtra("chat_description", getEnquiryDescription());
                launchNewIntent.putExtra("is_closed", getIsClosed());
                launchNewIntent.putExtra("is_mute", getIsMute());
                launchNewIntent.putExtra("room", getEnquiryRoom());
                launchNewIntent.putExtra("chat_image", getUserImageLink());
                launchNewIntent.putExtra("chat_user_sub_account_type", getEnquiryUserAccountType());
                launchNewIntent.putExtra("enquiry_type", getEnquiryType());
                launchNewIntent.putExtra("has_square_image", getEnquiryHasImage());
                launchNewIntent.putExtra("square_image_link", getEnquiryImageLink());
                launchNewIntent.putExtra("date_created", getDateCreated());
                view.getContext().startActivity(launchNewIntent);
                ((Activity) view.getContext()).finish();
            }
        });

        setManageGuestSchoolEnquiryAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String title = "";
        if (getEnquiryTitle() != null) {
            title = getEnquiryTitle();
            Log.v(TAG, "filter called! " + getEnquiryTitle().toLowerCase().trim().contains(constraint));
        }

        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getEnquiryTitle() != null && title.toLowerCase().trim().contains(constraint)) ||
                (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutUserDetails;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewTitle, textViewUserName, textViewUrgencyLevel, textViewDateCreated,
                textViewLastMessage, textViewUserIsOnline, textViewSchoolTitle;
        private ImageView imageViewIsMute;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_manage_schools_guest_school_enquiries);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = (CircleImageView) view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_user_abb);

            this.textViewTitle = (TextView) view.findViewById(R.id.text_view_title);
            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.textViewSchoolTitle = (TextView) view.findViewById(R.id.text_view_school_title);
            this.textViewUserIsOnline = (TextView) view.findViewById(R.id.text_view_user_message_online);
            this.textViewUrgencyLevel = (TextView) view.findViewById(R.id.text_view_urgency_level);
            this.textViewLastMessage = (TextView) view.findViewById(R.id.text_view_last_message);
            this.textViewDateCreated = (TextView) view.findViewById(R.id.text_view_user_date_created);

            this.imageViewIsMute = (ImageView) view.findViewById(R.id.image_view_is_mute);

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
        return "ManageSchoolsGuestSchoolEnquirySubItem[" + super.toString() + "]";
    }

}