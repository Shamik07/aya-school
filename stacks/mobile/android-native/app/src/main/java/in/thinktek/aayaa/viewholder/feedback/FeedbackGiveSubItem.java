package in.thinktek.aayaa.viewholder.feedback;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.single.FeedbackGiveActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackGiveSubItem extends FeedbackGiveAbstractModelItem<FeedbackGiveSubItem.ChildViewHolder>
        implements ISectionable<FeedbackGiveSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeedbackGiveSubItem.class.getSimpleName();

    private IHeader header;

    public FeedbackGiveSubItem(String id) {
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
        return R.layout.list_item_feedback;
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
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.linearLayoutMain.setVisibility(View.VISIBLE);

            holder.textViewSessionTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSessionTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewSessionDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSessionDescription.setTextColor(ContextCompat.getColor(
                    holder.textViewSessionDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getSessionCreated() > 0) {
                holder.textViewSessionTitle.setText(getSessionTitle());
                holder.textViewSessionDescription.setText(getSessionDescription());
                holder.textViewChapterTitle.setText("Chapter - " + getChapterPosition() + " - " + getChapterTitle());
            } else {
                holder.textViewSessionTitle.setText("Session number - " + getSessionNumber() + " of " + getSubjectTitle());
                holder.textViewChapterTitle.setVisibility(View.GONE);
                holder.textViewSessionDescription.setVisibility(View.GONE);
            }

            holder.textViewTeacherName.setText("Teacher - " + getTeacherName());
            holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChapterTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapterTitle.setTextColor(ContextCompat.getColor(holder.textViewChapterTitle.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getFeedbackDoubtSubmitted() > 0) {
                holder.textViewSessionNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSessionNumber.setTextColor(ContextCompat.getColor(holder.textViewSessionNumber.getContext(),
                        R.color.ColorWhite));
                if (getUnreadMessagesCount() > 0) {
                    holder.textViewSessionNumber.setText(String.valueOf(getUnreadMessagesCount()));
                    holder.textViewSessionNumber.setBackground(ContextCompat.getDrawable(
                            holder.textViewSessionNumber.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.textViewSessionNumber.setText("");
                    holder.textViewSessionNumber.setBackground(ContextCompat.getDrawable(
                            holder.textViewSessionNumber.getContext(),
                            R.drawable.circle_user_not_available));
                }
            } else {
                holder.textViewSessionNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSessionNumber.setTextColor(ContextCompat.getColor(holder.textViewSessionNumber.getContext(),
                        R.color.ColorWhite));
                holder.textViewSessionNumber.setText(String.valueOf(getSessionNumber()));
                holder.textViewSessionNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                if(getSessionNumber() > 9){
                    holder.textViewSessionNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            holder.itemView.getContext().getResources().getDimension(R.dimen.list_item_small_text_size));
                }else{
                    holder.textViewSessionNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            holder.itemView.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));
                }

            }

            if (getSubjectHasImage() > 0) {
                holder.relativeLayoutImageViewSubject.setVisibility(View.VISIBLE);
                holder.circleImageViewFeedbackSubjectPic.setVisibility(View.VISIBLE);

                holder.textViewFeedbackSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewFeedbackSubjectPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewFeedbackSubjectPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewFeedbackSubjectPic.getContext()).clear(
                            holder.circleImageViewFeedbackSubjectPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewFeedbackSubjectPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewFeedbackSubjectPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewFeedbackSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                holder.relativeLayoutImageViewSubject.setVisibility(View.GONE);
                holder.circleImageViewFeedbackSubjectPic.setVisibility(View.GONE);

                holder.textViewFeedbackSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewFeedbackSubjectAbb.setText(getSubjectAbb());
                holder.textViewFeedbackSubjectAbb.setTypeface(AppConstants.mTypefaceHeading);

                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSubjectAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewFeedbackSubjectAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewFeedbackSubjectAbb.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewFeedbackSubjectAbb.setTextColor(ContextCompat.getColor(
                        holder.textViewFeedbackSubjectAbb.getContext(),
                        R.color.ColorWhite));
            }

            holder.imageViewFeedbackSubmitted.setVisibility(View.VISIBLE);

            if (getFeedbackPollSubmitted() > 0) {
                holder.imageViewFeedbackSubmitted.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewFeedbackSubmitted.setImageResource(R.drawable.ic_warning_yellow_24dp);
            }

            switch (getFeedbackHeaderTitle().toLowerCase()) {
                case "today": {
                    holder.feedbackSessionTime.setText(General.ordinal(position) + " lec");
                    holder.feedbackSessionTime.setTypeface(AppConstants.mTypefaceHeading);
                    holder.feedbackSessionTime.setTextColor(ContextCompat.getColor(holder.feedbackSessionTime.getContext(),
                            ColorProvider.ColorSecondaryText()));
                }
                break;

                case "pending": {
                    holder.feedbackSessionTime.setText("Expires " + getFeedbackExpiryDate());
                    holder.feedbackSessionTime.setTypeface(AppConstants.mTypefaceHeading);
                    holder.feedbackSessionTime.setTextColor(ContextCompat.getColor(holder.feedbackSessionTime.getContext(),
                            ColorProvider.ColorSecondaryText()));
                }
                break;

                case "open doubts":
                case "closed doubts": {
                    holder.feedbackSessionTime.setText(getFeedbackExpiryDate());
                    holder.feedbackSessionTime.setTypeface(AppConstants.mTypefaceHeading);
                    holder.feedbackSessionTime.setTextColor(ContextCompat.getColor(holder.feedbackSessionTime.getContext(),
                            ColorProvider.ColorSecondaryText()));
                }
                break;

                default: {
                    holder.feedbackSessionTime.setText(getFeedbackExpiryDate());
                    holder.feedbackSessionTime.setTypeface(AppConstants.mTypefaceHeading);
                    holder.feedbackSessionTime.setTextColor(ContextCompat.getColor(holder.feedbackSessionTime.getContext(),
                            ColorProvider.ColorSecondaryText()));
                }
                break;
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getFeedbackTitle() != null && getFeedbackTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSessionTitle, getFeedbackTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), FeedbackGiveActivity.class);
                launchNewIntent.putExtra("session_created", getSessionCreated());
                launchNewIntent.putExtra("feedback_id", getFeedbackId());
                launchNewIntent.putExtra("session_number", String.valueOf(getSessionNumber()));
                launchNewIntent.putExtra("session_title", getSessionTitle());
                launchNewIntent.putExtra("session_description", getSessionDescription());
                launchNewIntent.putExtra("chapter_title", getChapterTitle());
                launchNewIntent.putExtra("chapter_description", getChapterDescription());
                launchNewIntent.putExtra("chapter_position", String.valueOf(getChapterPosition()));
                launchNewIntent.putExtra("feedback_poll_submitted", getFeedbackPollSubmitted());
                launchNewIntent.putExtra("vote", getFeedbackPollVote());

                launchNewIntent.putExtra("feedback_doubt_submitted", getFeedbackDoubtSubmitted());
                launchNewIntent.putExtra("feedback_doubt_chat_id", getFeedbackDoubtChatId());
                launchNewIntent.putExtra("feedback_doubt_room", getFeedbackDoubtRoom());
                launchNewIntent.putExtra("feedback_doubt_title", getFeedbackDoubtTitle());
                launchNewIntent.putExtra("feedback_doubt_description", getFeedbackDoubtDescription());
                launchNewIntent.putExtra("feedback_doubt_is_closed", getFeedbackDoubtIsClosed());

                launchNewIntent.putExtra("subject_title", getSubjectTitle());

                launchNewIntent.putExtra("teacher_name", getTeacherName());
                launchNewIntent.putExtra("teacher_has_image", getTeacherHasImage());
                launchNewIntent.putExtra("teacher_image_link", getTeacherImageLink());
                launchNewIntent.putExtra("teacher_abb", getTeacherAbb());
                launchNewIntent.putExtra("user_last_seen", "");

                launchNewIntent.putExtra("feedback_doubt_date_created", "");
                launchNewIntent.putExtra("feedback_is_expired", getFeedbackIsExpired());
                launchNewIntent.putExtra("feedback_is_mute", 0);
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getFeedbackTitle() != null) {
            name = getFeedbackTitle();
            Log.v(TAG, "filter called! " + getFeedbackTitle().toLowerCase().trim().contains(constraint));
        }
        return (getFeedbackTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewSessionTitle, textViewSessionDescription, textViewFeedbackSubjectAbb,
                textViewSessionNumber, feedbackSessionTime, textViewTeacherName,
                textViewChapterTitle;
        private CircleImageView circleImageViewFeedbackSubjectPic;
        private RelativeLayout relativeLayoutImageViewMainSubject, relativeLayoutImageViewSubject,
                relativeLayoutInnerTextViewSubjectAbb;
        private LinearLayout rootLayout, linearLayoutMain;
        private ImageView imageViewFeedbackSubmitted;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout);
            this.linearLayoutMain = (LinearLayout) view.findViewById(R.id.linear_layout_main);

            this.relativeLayoutImageViewMainSubject = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_main_subject);

            this.relativeLayoutImageViewSubject = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_subject);
            this.circleImageViewFeedbackSubjectPic = (CircleImageView) view.findViewById(R.id.circle_image_view_subject_pic);

            this.relativeLayoutInnerTextViewSubjectAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_subject);
            this.textViewFeedbackSubjectAbb = (TextView) view.findViewById(R.id.text_view_subject);

            this.textViewSessionNumber = (TextView) view.findViewById(R.id.text_view_session_number);

            this.textViewSessionTitle = (TextView) view.findViewById(R.id.text_view_session_title);
            this.textViewTeacherName = (TextView) view.findViewById(R.id.text_view_teacher_name);
            this.textViewChapterTitle = (TextView) view.findViewById(R.id.text_view_chapter_title);
            this.textViewSessionDescription = (TextView) view.findViewById(R.id.text_view_session_description);

            this.feedbackSessionTime = (TextView) view.findViewById(R.id.text_view_session_time);
            this.imageViewFeedbackSubmitted = view.findViewById(R.id.image_view_feedback_submitted);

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
        return "FeedbackGiveSubItem[" + super.toString() + "]";
    }

}