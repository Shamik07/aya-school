package in.thinktek.aayaa.viewholder.feedback;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import com.daasuu.ahp.AnimateHorizontalProgressBar;

import java.util.List;

import cn.iwgang.countdownview.CountdownView;
import cn.iwgang.countdownview.DynamicConfig;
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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.chat.FeedbackChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeedbackReceiveDoubtsListSubItem extends FeedbackReceiveDoubtsListAbstractModelItem<FeedbackReceiveDoubtsListSubItem.ChildViewHolder>
        implements ISectionable<FeedbackReceiveDoubtsListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeedbackReceiveDoubtsListSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public FeedbackReceiveDoubtsListSubItem(String id) {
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
        return R.layout.list_item_feedback_receive_doubts_list;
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
            holder.linearLayoutRootLayout.setVisibility(getRootLayout());
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {

            if (getIsPoll() > 0) {
                holder.linearLayoutPoll.setVisibility(View.VISIBLE);
                holder.linearLayoutDoubt.setVisibility(View.GONE);

                holder.textViewNumberOfDoubts.setText("Number of doubts - "
                        + String.valueOf(getNumberOfDoubts()));
                holder.textViewNumberOfDoubts.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfDoubts.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfDoubts.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActiveDoubts.setText("Number of active doubts - "
                        + String.valueOf(getNumberOfDoubts()));
                holder.textViewNumberOfActiveDoubts.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfActiveDoubts.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfActiveDoubts.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if (getFeedbackIsExpired() > 0) {
                    holder.textViewExpiryTag.setText("Expired " + getFeedbackExpiryDateTag());
                    holder.textViewExpiryTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewExpiryTag.setTextColor(ContextCompat.getColor(holder.textViewExpiryTag.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewExpiresIn.setVisibility(View.GONE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.GONE);
                } else {
                    holder.textViewExpiryTag.setText("Expiring in " + getFeedbackExpiryDateTag());
                    holder.textViewExpiryTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewExpiryTag.setTextColor(ContextCompat.getColor(holder.textViewExpiryTag.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewExpiresIn.setVisibility(View.VISIBLE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.VISIBLE);

                    holder.textViewExpiresIn.setText("Expires in - ");
                    holder.textViewExpiresIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewExpiresIn.setTextColor(ContextCompat.getColor(holder.textViewExpiresIn.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                    dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(
                            holder.countDownViewStartsInCountDown.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.countDownViewStartsInCountDown.setVisibility(View.VISIBLE);
                    holder.countDownViewStartsInCountDown.start(getStartTimeMilli());
                    holder.countDownViewStartsInCountDown.dynamicShow(dynamicConfigBuilder.build());
                    final ChildViewHolder finalChildViewHolder = holder;
                    holder.countDownViewStartsInCountDown.setOnCountdownEndListener(
                            new CountdownView.OnCountdownEndListener() {
                        @Override
                        public void onEnd(CountdownView cv) {
                            finalChildViewHolder.countDownViewStartsInCountDown.setVisibility(View.GONE);
                            finalChildViewHolder.textViewExpiresIn.setVisibility(View.GONE);
                        }
                    });
                }

                holder.textView0.setText("0 %");
                holder.textView0.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView0.setTextColor(ContextCompat.getColor(holder.textView0.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textView100.setText("100 %");
                holder.textView100.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView100.setTextColor(ContextCompat.getColor(holder.textView100.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.animateHorizontalProgressBar.setMax(100);
                holder.animateHorizontalProgressBar.setProgress(getEvaluation());

                holder.textViewEvaluation.setText("Evaluation - " + String.valueOf(getEvaluation()) + " %  Yes");
                holder.textViewEvaluation.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEvaluation.setTextColor(ContextCompat.getColor(holder.textViewEvaluation.getContext(),
                        R.color.ColorWhite));
            } else {
                holder.linearLayoutPoll.setVisibility(View.GONE);
                holder.linearLayoutDoubt.setVisibility(View.VISIBLE);

                holder.textViewUserName.setText(getCreatedByUserName());
                holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                holder.textViewLastMessage.setText(getLastMessage());
                holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if (getCreatedByUserHasPic() > 0) {
                    holder.relativeLayoutImageViewUser.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);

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
                    holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(
                            holder.itemView.getContext(), ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                    holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                } else {
                    holder.relativeLayoutImageViewUser.setVisibility(View.GONE);
                    holder.textViewUserOnlineMessageNumber.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewUserAbb.setText(getCreatedByUserSubAccountType());
                    holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext(),
                            R.color.ColorWhite));
                }

                holder.textViewUserOnlineMessageNumber.setVisibility(View.VISIBLE);
                holder.textViewUserOnlineMessageNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserOnlineMessageNumber.setTextColor(ContextCompat.getColor(
                        holder.textViewUserOnlineMessageNumber.getContext(),
                        R.color.ColorWhite));

                if (getCreatedByUserOnline() > 0) {
                    holder.textViewUserOnlineMessageNumber.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.textViewUserOnlineMessageNumber.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.circle_user_not_available));
                }

                if (getUnreadMessageCount() > 0) {
                    holder.textViewUserOnlineMessageNumber.setText(String.valueOf(getUnreadMessageCount()));
                } else {
                    holder.textViewUserOnlineMessageNumber.setText(String.valueOf(""));
                }

                if (getIsMute() > 0) {
                    holder.imageViewIsMute.setVisibility(View.VISIBLE);
                } else {
                    holder.imageViewIsMute.setVisibility(View.GONE);
                }

                holder.textViewLastSeen.setText(getCreatedByUserLastSeen());
                holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewTitle.setText(getTitle());
                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDescription.setText(getDescription());
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));
        }


        if (getIsPoll() > 0) {
            /*Do nothing*/
        } else {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), FeedbackChatActivity.class);
                    launchNewIntent.putExtra("feedback_doubt_chat_id", getFeedbackDoubtChatId());
                    launchNewIntent.putExtra("room", getRoom());
                    launchNewIntent.putExtra("doubt_closed", getIsClosed());
                    launchNewIntent.putExtra("feedback_title", getTitle());
                    launchNewIntent.putExtra("feedback_description", getDescription());
                    launchNewIntent.putExtra("closed_by_user_name", getClosedByUserName());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getTitle() != null) {
            name = getClosedByUserName();
            Log.v(TAG, "filter called! " + getClosedByUserName().toLowerCase().trim().contains(constraint));
        }
        return (getClosedByUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayout, linearLayoutPoll, linearLayoutDoubt;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb, relativeLayoutImageViewUser,
                relativeLayoutImageViewMainUser;
        private TextView textViewUserAbb, textViewUserName, textViewLastMessage,
                textViewLastSeen, textViewNumberOfDoubts, textViewNumberOfActiveDoubts,
                textViewExpiryTag, textViewEvaluation, textViewExpiresIn,
                textView0, textView100, textViewDateCreated, textViewTitle,
                textViewDescription;
        private CircleImageView circleImageViewUserPic;
        private View viewDivider;
        private ImageView imageViewIsMute;
        private TextView textViewUserOnlineMessageNumber;
        private CountdownView countDownViewStartsInCountDown;
        private AnimateHorizontalProgressBar animateHorizontalProgressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutPoll = view.findViewById(R.id.linear_layout_poll);
            this.textViewNumberOfDoubts = view.findViewById(R.id.text_view_number_of_doubts);
            this.textViewNumberOfActiveDoubts = view.findViewById(R.id.text_view_number_of_active_doubts);
            this.textViewExpiryTag = view.findViewById(R.id.text_view_expiry_tag);
            this.textViewEvaluation = view.findViewById(R.id.text_view_evaluation);

            this.textViewExpiresIn = view.findViewById(R.id.text_view_starts_in);
            this.countDownViewStartsInCountDown = view.findViewById(R.id.count_down_view_starts_in_countdown);
            this.animateHorizontalProgressBar = view.findViewById(R.id.animate_horizontal_progress_bar);
            this.textView0 = view.findViewById(R.id.text_view_0);
            this.textView100 = view.findViewById(R.id.text_view_100);

            this.linearLayoutDoubt = view.findViewById(R.id.linear_layout_doubt);
            this.relativeLayoutImageViewMainUser = view.findViewById(R.id.relative_layout_image_view_main_user);
            this.relativeLayoutImageViewUser = view.findViewById(R.id.relative_layout_image_view_user);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserOnlineMessageNumber = view.findViewById(R.id.text_view_message_number);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewLastMessage = view.findViewById(R.id.text_view_last_message);

            this.textViewDateCreated = view.findViewById(R.id.text_view_date_created);
            this.imageViewIsMute = view.findViewById(R.id.image_view_is_mute);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewDescription = view.findViewById(R.id.text_view_description);

            this.textViewLastSeen = view.findViewById(R.id.text_view_user_last_seen);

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
        return "FeedbackReceiveDoubtsListSubItem[" + super.toString() + "]";
    }

}