package in.thinktek.aayaa.viewholder.feedback;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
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

public class FeedbackGiveDoubtsSubItem extends FeedbackGiveDoubtsAbstractModelItem<FeedbackGiveDoubtsSubItem.ChildViewHolder>
        implements ISectionable<FeedbackGiveDoubtsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeedbackGiveDoubtsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public FeedbackGiveDoubtsSubItem(String id) {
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
        // this will be highlighted
            try{
                holder.rootLayout.setVisibility(getFeedbackGiveDoubtsRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.rootLayout.getVisibility() == View.VISIBLE) {
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                        ColorProvider.ColorCardBackground()));

                if (getTeacherHasImage() > 0) {
                    holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewUser.setVisibility(GONE);
                    holder.textViewUserAbb.setVisibility(GONE);

                    String imageLink = getTeacherImageLink();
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
                            ColorProvider.ColorPrimary("Teacher")));
                    holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewUserPic.setVisibility(GONE);

                    holder.relativeLayoutInnerTextViewUser.setVisibility(View.VISIBLE);
                    holder.textViewUserAbb.setVisibility(View.VISIBLE);

                    holder.textViewUserAbb.setText(getTeacherAbb());
                    holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewUser.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewUser.getContext(),
                            CircleProvider.ColorDark("Teacher")));
                    holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                            CircleProvider.ColorPrimary("Teacher")));
                }

                holder.textViewMessageNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available));

                if (getUnreadMessagesCount() > 0) {
                    holder.textViewMessageNumber.setText(String.valueOf(getUnreadMessagesCount()));
                    holder.textViewMessageNumber.setVisibility(View.VISIBLE);
                }else{
                    holder.textViewMessageNumber.setVisibility(View.GONE);
                }

                holder.textViewMessageNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMessageNumber.setTextColor(ContextCompat.getColor(holder.textViewMessageNumber.getContext(),
                        R.color.ColorWhite));

                holder.textViewTitle.setText(getFeedbackDoubtTitle());
                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewUserName.setText(getTeacherName());
                holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary("Teacher")));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.textViewSubject.setText("Subject - " + getSubjectTitle());
                holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewDivision.setVisibility(GONE);
                holder.textViewDivision.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewLastMessage.setText(getFeedbackDoubtLastMessage());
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

                if(getSessionCreated() > 0){
                    holder.textViewChapter.setText("Chapter - "+getChapterPosition()+", "+getChapterTitle());
                    holder.textViewSessionDetails.setText("Session - "+getSessionNumber()+", "+getSessionTitle());
                }else{
                    holder.textViewChapter.setVisibility(GONE);
                    holder.textViewSessionDetails.setText("Session - "+getSessionNumber()+", Subject - "+getSubjectTitle());
                }
            }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), FeedbackChatActivity.class);
                launchNewIntent.putExtra("session_created",getSessionCreated());
                launchNewIntent.putExtra("session_number",getSessionNumber());
                launchNewIntent.putExtra("session_title",getSessionTitle());
                launchNewIntent.putExtra("session_description",getSessionDescription());

                launchNewIntent.putExtra("chapter_title",getFeedbackDoubtTitle());
                launchNewIntent.putExtra("chapter_description",getChapterDescription());
                launchNewIntent.putExtra("chapter_position",getChapterPosition());

                launchNewIntent.putExtra("vote",getChapterPosition());

                launchNewIntent.putExtra("feedback_doubt_chat_id",getFeedbackDoubtChatId());
                launchNewIntent.putExtra("title",getFeedbackDoubtTitle());
                launchNewIntent.putExtra("description",getFeedbackDoubtDescription());
                launchNewIntent.putExtra("subject_title",getSubjectTitle());
                launchNewIntent.putExtra("teacher_name",getTeacherName());
                launchNewIntent.putExtra("room",getFeedbackDoubtRoom());
                launchNewIntent.putExtra("doubt_closed",getFeedbackDoubtIsClosed());



                launchNewIntent.putExtra("closed_by_user_name",getFeedbackDoubtClosedByUserName());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTeacherName() != null && getTeacherName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getTeacherName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getFeedbackDoubtTitle() != null && getFeedbackDoubtTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getFeedbackDoubtTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getFeedbackDoubtTitle() != null) {
            name = getFeedbackDoubtTitle();
            Log.v(TAG, "filter called! " + getFeedbackDoubtTitle().toLowerCase().trim().contains(constraint));
        }
        return (getFeedbackDoubtTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserAbb,textViewMessageNumber,textViewDate;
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
        return "FeedbackGiveDoubtsSubItem[" + super.toString() + "]";
    }

}