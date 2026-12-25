package in.thinktek.aayaa.viewholder.clientRequests;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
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
import in.thinktek.aayaa.ui.activity.chat.ClientShamikChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClientRequestsSubItem extends ClientRequestsAbstractModelItem<ClientRequestsSubItem.ChildViewHolder>
        implements ISectionable<ClientRequestsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ClientRequestsSubItem.class.getSimpleName();

    private IHeader header;

    public ClientRequestsSubItem(String id) {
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
        return R.layout.list_item_client_request;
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
                if (getClientSupportTitle() != null && getClientSupportTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getClientSupportTitle(), adapter.getFilter(String.class),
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
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
            holder.textViewTitle.setText(getClientSupportTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(getCreatedByUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewUserName.setText(getCreatedByUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "client_support_id " + String.valueOf(getClientSupportId()));
                    Log.d(TAG, "chat_title " + getCreatedByUserName());
                    Log.d(TAG, "chat_sub_title " + getClientSupportTitle());
                    Log.d(TAG, "chat_description " + getClientSupportDescription());
                    Log.d(TAG, "is_closed " + String.valueOf(getClientSupportIsClosed()));
                    Log.d(TAG, "room " + getClientSupportRoom());
                    Log.d(TAG, "chat_image " + getCreatedByUserImageLink());
                    Log.d(TAG, "chat_user_sub_account_type " + getCreatedByUserSubAccountType());
                    Log.d(TAG, "client_support_school_id " + String.valueOf(getSchoolId()));
                    Log.d(TAG, "urgency_level " + String.valueOf(getClientSupportUrgencyLevel()));
                    Log.d(TAG, "has_square_image " + String.valueOf(getClientSupportHasImage()));
                    Log.d(TAG, "square_image_link " + getClientSupportImageLink());
                    Log.d(TAG, "date_created " + getDateCreated());
                }
            });

            switch (getClientSupportUrgencyLevel()) {
                case 0: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_casual);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_casual));
                }
                break;
                case 1: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_low);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_low));
                }
                break;
                case 2: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_moderate);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_moderate));
                }
                break;
                case 3: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_major);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_major));
                }
                break;
                case 4: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_critical);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_critical));
                }
                break;
                case 5: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_bug_report);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_bug_report));
                }
                break;
                case 6: {
                    holder.textViewUrgencyLevel.setText(R.string.urgency_level_business);
                    holder.textViewUrgencyLevel.setTextColor(ContextCompat.getColor(
                            holder.textViewUrgencyLevel.getContext(), R.color.ColorWhite));
                    holder.textViewUrgencyLevel.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewUrgencyLevel.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.rounded_urgency_level_business));
                }
                break;
            }

            holder.textViewLastMessage.setText(getClientSupportLastMessage());
            holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastMessage.setTextColor(ContextCompat.getColor(
                    holder.textViewLastMessage.getContext(), ColorProvider.ColorSecondaryText()));

            if (getClientSupportIsClosed() > 0) {
                holder.textViewDateCreated.setText(getDateClosed());
                holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateCreated.setTextColor(ContextCompat.getColor(
                        holder.textViewDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

            } else {
                holder.textViewDateCreated.setText(getDateCreated());
                holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateCreated.setTextColor(ContextCompat.getColor(
                        holder.textViewDateCreated.getContext(), ColorProvider.ColorSecondaryText()));
            }

            if (getClientSupportIsOnline() > 0) {
                holder.textViewUserIsOnline.setBackground(ContextCompat.getDrawable(
                        holder.itemView.getContext(), R.drawable.circle_user_available));
            } else {
                holder.textViewUserIsOnline.setBackground(ContextCompat.getDrawable(
                        holder.itemView.getContext(), R.drawable.circle_user_not_available));
            }

            if (getClientSupportUnReadMessageNumber() > 0) {
                holder.textViewUserIsOnline.setText(String.valueOf(getClientSupportUnReadMessageNumber()));
                holder.textViewUserIsOnline.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserIsOnline.setTextColor(ContextCompat.getColor(
                        holder.textViewUserIsOnline.getContext(), R.color.ColorWhite));
                holder.textViewUserIsOnline.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewUserIsOnline.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewUserIsOnline.getLayoutParams();
                int pixels = (int) (holder.textViewUserIsOnline.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewUserIsOnline.setLayoutParams(params);
            } else {
                holder.textViewUserIsOnline.setText("");
                holder.textViewUserIsOnline.setTextSize(8);
                ViewGroup.LayoutParams params = holder.textViewUserIsOnline.getLayoutParams();
                int pixels = (int) (holder.textViewUserIsOnline.getContext().getResources().getDimension(R.dimen.list_item_time_stamp_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewUserIsOnline.setLayoutParams(params);
            }

            if (getCreatedByUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getCreatedByUserImageLink();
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

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getCreatedByUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
            }
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "client_support_id " + String.valueOf(getClientSupportId()));
                Log.d(TAG, "chat_title " + getCreatedByUserName());
                Log.d(TAG, "chat_sub_title " + getClientSupportTitle());
                Log.d(TAG, "chat_description " + getClientSupportDescription());
                Log.d(TAG, "is_closed " + String.valueOf(getClientSupportIsClosed()));
                Log.d(TAG, "room " + getClientSupportRoom());
                Log.d(TAG, "chat_image " + getCreatedByUserImageLink());
                Log.d(TAG, "chat_user_sub_account_type " + getCreatedByUserSubAccountType());
                Log.d(TAG, "client_support_school_id " + String.valueOf(getSchoolId()));
                Log.d(TAG, "urgency_level " + String.valueOf(getClientSupportUrgencyLevel()));
                Log.d(TAG, "has_square_image " + String.valueOf(getClientSupportHasImage()));
                Log.d(TAG, "square_image_link " + getClientSupportImageLink());
                Log.d(TAG, "date_created " + getDateCreated());


                Intent launchNewIntent = new Intent(view.getContext(), ClientShamikChatActivity.class);
                launchNewIntent.putExtra("client_support_id", getClientSupportId());
                launchNewIntent.putExtra("chat_title", getCreatedByUserName());
                launchNewIntent.putExtra("chat_sub_title", getClientSupportTitle());
                launchNewIntent.putExtra("chat_description", getClientSupportDescription());
                launchNewIntent.putExtra("is_closed", getClientSupportIsClosed());
                launchNewIntent.putExtra("room", getClientSupportRoom());
                launchNewIntent.putExtra("chat_image", getCreatedByUserImageLink());
                launchNewIntent.putExtra("chat_user_sub_account_type", getCreatedByUserSubAccountType());
                launchNewIntent.putExtra("client_support_school_id", getSchoolId());
                launchNewIntent.putExtra("urgency_level", getClientSupportUrgencyLevel());
                launchNewIntent.putExtra("has_square_image", getClientSupportHasImage());
                launchNewIntent.putExtra("square_image_link", getClientSupportImageLink());
                launchNewIntent.putExtra("date_created", getDateCreated());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setClientRequestAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getClientSupportTitle() != null) {
            name = getClientSupportTitle();
            Log.v(TAG, "filter called! " + getClientSupportTitle().toLowerCase().trim().contains(constraint));
        }
        return (getClientSupportTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutUserDetails;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewTitle, textViewUserName, textViewUrgencyLevel, textViewDateCreated,
                textViewLastMessage, textViewUserIsOnline;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_client_request);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewUserIsOnline = view.findViewById(R.id.text_view_user_message_online);
            this.textViewUrgencyLevel = view.findViewById(R.id.text_view_urgency_level);
            this.textViewLastMessage = view.findViewById(R.id.text_view_last_message);
            this.textViewDateCreated = view.findViewById(R.id.text_view_user_date_created);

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
        return "ClientRequestsSubItem[" + super.toString() + "]";
    }

}