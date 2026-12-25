package in.thinktek.aayaa.viewholder.requests;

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
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewRequestActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class RequestsSubItem extends RequestsAbstractModelItem<RequestsSubItem.ChildViewHolder>
        implements ISectionable<RequestsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = RequestsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public RequestsSubItem(String id) {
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
        return R.layout.list_item_request;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getRequestTitle() != null && getRequestTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewRequestTitle, getRequestTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayoutRequest.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayoutRequest.getVisibility() == View.VISIBLE) {
            holder.rootLayoutRequest.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayoutRequest.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewRequestTitle.setText(getRequestTitle());
            holder.textViewRequestTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRequestTitle.setTextColor(ContextCompat.getColor(holder.textViewRequestTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(getCreatedByUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewRequestUserName.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.textViewRequestDescription.setText(getRequestDescription());
            holder.textViewRequestDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRequestDescription.setTextColor(ContextCompat.getColor(holder.textViewRequestDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsLeaveApplication() > 0) {
                holder.textViewRequestStartDate.setVisibility(View.VISIBLE);
                holder.textViewRequestEndDate.setVisibility(View.VISIBLE);
                holder.textViewRequestNumberOfDays.setVisibility(View.VISIBLE);

                holder.textViewRequestStartDate.setText("From - " + getLeaveFromDate());
                holder.textViewRequestStartDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewRequestStartDate.setTextColor(ContextCompat.getColor(holder.textViewRequestStartDate.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewRequestEndDate.setText("To - " + getLeaveToDate());
                holder.textViewRequestEndDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewRequestEndDate.setTextColor(ContextCompat.getColor(holder.textViewRequestEndDate.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewRequestNumberOfDays.setText("Number of days - " + getLeaveNumberOfDays());
                holder.textViewRequestNumberOfDays.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewRequestNumberOfDays.setTextColor(ContextCompat.getColor(holder.textViewRequestNumberOfDays.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewRequestStartDate.setVisibility(View.GONE);
                holder.textViewRequestEndDate.setVisibility(View.GONE);
                holder.textViewRequestNumberOfDays.setVisibility(View.GONE);
            }

            if (getIsReplied() > 0) {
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
            }

            if (getIsOnline() > 0) {
                holder.textViewRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.textViewRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_not_available));
            }

            holder.textViewDateCreatedTimeStamp.setText(getDateCreated());
            holder.textViewDateCreatedTimeStamp.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreatedTimeStamp.setTextColor(ContextCompat.getColor(holder.textViewDateCreatedTimeStamp.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsCreator() > 0) {
                holder.textViewRequestUserName.setText(getReplyUserName());
                holder.textViewRequestUserName.setTextColor(ContextCompat.getColor(holder.textViewRequestUserName.getContext(),
                        ColorProvider.ColorPrimary(getReplyUserSubAccountType())));

                if (getReplyUserHasImage() > 0) {
                    holder.circleImageViewRequestUserPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                    holder.textViewRequestUserAbb.setVisibility(View.GONE);

                    String imageLink = getReplyUserImageLink();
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
                        holder.circleImageViewRequestUserPic.setImageResource(
                                R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewRequestUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getReplyUserSubAccountType())));
                    holder.circleImageViewRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewRequestUserPic.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                    holder.textViewRequestUserAbb.setText(getReplyUserAbb());
                    holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                            CircleProvider.ColorDark(getReplyUserSubAccountType())));
                    holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                            CircleProvider.ColorDark(getReplyUserSubAccountType())));
                }
            } else {
                holder.textViewRequestUserName.setText(getCreatedByUserName());
                holder.textViewRequestUserName.setTextColor(ContextCompat.getColor(holder.textViewRequestUserName.getContext(),
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                if (getCreatedByUserHasImage() > 0) {
                    holder.circleImageViewRequestUserPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                    holder.textViewRequestUserAbb.setVisibility(View.GONE);

                    String imageLink = getCreatedByUserImageLink();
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
                        holder.circleImageViewRequestUserPic.setImageResource(
                                R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewRequestUserPic.setBorderColor(ContextCompat.getColor(
                            holder.itemView.getContext(), ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                    holder.circleImageViewRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewRequestUserPic.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                    holder.textViewRequestUserAbb.setText(getCreatedByUserAbb());
                    holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                            CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                    holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                            CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewRequestActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("request_type", getRequestType());
                launchNewIntent.putExtra("activity_title", getRequestTitle());
                launchNewIntent.putExtra("request_id", getRequestId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getRequestTitle() != null) {
            name = getRequestTitle();
            Log.v(TAG, "filter called! " + getRequestTitle().toLowerCase().trim().contains(constraint));
        }
        return (getRequestTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayoutRequest, linearLayoutUserDetails;
        private RelativeLayout relativeLayoutInnerTextViewRequestUserAbb;
        private CircleImageView circleImageViewRequestUserPic;
        private TextView textViewRequestUserAbb, textViewRequestUserOnline, textViewRequestUserName,
                textViewRequestTitle, textViewRequestStartDate,
                textViewRequestEndDate, textViewRequestNumberOfDays, textViewRequestDescription,
                textViewDateCreatedTimeStamp;
        private ImageView imageViewRequestApproved;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayoutRequest = view.findViewById(R.id.linear_layout_request_main);
            this.circleImageViewRequestUserPic = view.findViewById(R.id.circle_image_view_request_user_pic);

            this.relativeLayoutInnerTextViewRequestUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_request_user_abb);
            this.textViewRequestUserAbb = view.findViewById(R.id.text_view_request_user_abb);
            this.textViewRequestUserOnline = view.findViewById(R.id.text_view_user_online);

            this.textViewRequestUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewRequestTitle = view.findViewById(R.id.text_view_request_title);
            this.textViewRequestStartDate = view.findViewById(R.id.text_view_start_date);
            this.textViewRequestEndDate = view.findViewById(R.id.text_view_end_date);
            this.textViewRequestNumberOfDays = view.findViewById(R.id.text_view_number_of_days);
            this.textViewRequestDescription = view.findViewById(R.id.text_view_request_description);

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
        return "CashFlowMonthsSubItem[" + super.toString() + "]";
    }

}