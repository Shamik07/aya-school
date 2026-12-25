package in.thinktek.aayaa.viewholder.temp;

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
import in.thinktek.aayaa.ui.activity.chat.FeedbackChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackReceiveDoubtsSubItem extends FeedbackReceiveDoubtsAbstractModelItem<FeedbackReceiveDoubtsSubItem.ChildViewHolder>
        implements ISectionable<FeedbackReceiveDoubtsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeedbackReceiveDoubtsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public FeedbackReceiveDoubtsSubItem(String id) {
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
        return R.layout.list_item_feedback_receive_doubts;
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
                if (getCreatedByUserName() != null && getCreatedByUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getCreatedByUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getDoubtTitle() != null && getDoubtTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getDoubtTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getFeedbackReceiveDoubtsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            if (getCreatedByUserHasPic() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUser.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getCreatedByUserPic();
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
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUser.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getCreatedByUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUser.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUser.getContext(),
                        CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(getCreatedByUserSubAccountType())));
            }

            if (getCreatedByUserIsOnline() > 0) {
                holder.textViewMessageNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.textViewMessageNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_not_available));
            }

            if (Integer.parseInt(getUnreadMessageCount()) > 0) {
                holder.textViewMessageNumber.setText(getUnreadMessageCount());
                holder.textViewMessageNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMessageNumber.setTextColor(ContextCompat.getColor(holder.textViewMessageNumber.getContext(),
                        R.color.ColorWhite));
            } else {
                holder.textViewMessageNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewMessageNumber.getContext().getResources().getDimension(
                                R.dimen.list_item_small_text_size));
                holder.textViewMessageNumber.setText(".");
                if (getCreatedByUserIsOnline() > 0) {
                    holder.textViewMessageNumber.setTextColor(ContextCompat.getColor(holder.textViewMessageNumber.getContext(),
                            R.color.ColorUserAvailable));
                }else{
                    holder.textViewMessageNumber.setTextColor(ContextCompat.getColor(holder.textViewMessageNumber.getContext(),
                            R.color.ColorUserNotAvailable));
                }
            }



            holder.textViewTitle.setText(getDoubtTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

            holder.textViewUserName.setText(getClosedByUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewSubject.setText("Subject - " + getSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDivision.setText("Division - " + getSchoolDivName());
            holder.textViewDivision.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewLastMessage.setText(getLastMessage());
            holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDate.setText(getDateCreated());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewChapter.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapter.setTextColor(ContextCompat.getColor(holder.textViewChapter.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSessionDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSessionDetails.setTextColor(ContextCompat.getColor(holder.textViewSessionDetails.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getSessionCreated() > 0) {
                holder.textViewChapter.setText("Chapter - " + getChapterPosition() + ", " + getChapterTitle());
                holder.textViewSessionDetails.setText("Session - " + getSessionNumber() + ", " + getSessionTitle());
            } else {
                holder.textViewChapter.setVisibility(View.GONE);
                holder.textViewSessionDetails.setText("Session - " + getSessionNumber() + ", Subject - " + getSubjectTitle());
            }


            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), FeedbackChatActivity.class);
                    launchNewIntent.putExtra("feedback_doubt_chat_id", getFeedbackDoubtChatId());
                    launchNewIntent.putExtra("room", getDoubtRoom());
                    launchNewIntent.putExtra("doubt_closed", getIsClosed());
                    launchNewIntent.putExtra("feedback_title", getDoubtTitle());
                    launchNewIntent.putExtra("feedback_description", getDescription());
                    launchNewIntent.putExtra("closed_by_user_name", getClosedByUserName());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getCreatedByUserName() != null) {
            name = getCreatedByUserName();
            Log.v(TAG, "filter called! " + getCreatedByUserName().toLowerCase().trim().contains(constraint));
        }
        return (getCreatedByUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserAbb, textViewMessageNumber, textViewDate;
        private CircleImageView circleImageViewUserPic;
        private RelativeLayout relativeLayoutInnerTextViewUser;
        private LinearLayout rootLayout;
        private View viewDivider;

        private TextView textViewTitle;
        private TextView textViewUserName;
        private TextView textViewLastMessage;
        private TextView textViewSubject;
        private TextView textViewChapter;
        private TextView textViewDivision;
        private TextView textViewSessionDetails;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUser = view.findViewById(R.id.relative_layout_inner_text_view_user);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewMessageNumber = view.findViewById(R.id.text_view_message_number);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewLastMessage = view.findViewById(R.id.text_view_last_message);
            this.textViewSubject = view.findViewById(R.id.text_view_subject);
            this.textViewChapter = view.findViewById(R.id.text_view_chapter);
            this.textViewDivision = view.findViewById(R.id.text_view_division);
            this.textViewSessionDetails = view.findViewById(R.id.text_view_session_details);

            this.textViewDate = view.findViewById(R.id.text_view_date);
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
        return "FeedbackReceiveDoubtsSubItem[" + super.toString() + "]";
    }

}