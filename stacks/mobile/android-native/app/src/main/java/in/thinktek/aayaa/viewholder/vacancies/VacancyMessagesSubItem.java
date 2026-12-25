package in.thinktek.aayaa.viewholder.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.chat.VacanciesChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacancyMessagesSubItem extends VacancyMessagesAbstractModelItem<VacancyMessagesSubItem.ChildViewHolder>
        implements ISectionable<VacancyMessagesSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = VacancyMessagesSubItem.class.getSimpleName();

    private IHeader header;

    public VacancyMessagesSubItem(String id) {
        super(id);
        setDraggable(false);
        setSelectable(false);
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
        return R.layout.list_item_vacancies_messages;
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

            holder.textViewUserNameVacancyMessage.setText(getUserName());
            holder.textViewUserNameVacancyMessage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserNameVacancyMessage.setTextColor(ColorProvider.ColorPrimary("Guest"));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getUserOnline() > 0) {
                holder.textViewUserMessageOnlineVacancyMessage.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserMessageOnlineVacancyMessage.getContext(), R.drawable.circle_user_available));
            } else {
                holder.textViewUserMessageOnlineVacancyMessage.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserMessageOnlineVacancyMessage.getContext(), R.drawable.circle_user_not_available));
            }

            if (getMessageUnreadCount() > 0) {
                holder.textViewUserMessageOnlineVacancyMessage.setText(String.valueOf(getMessageUnreadCount()));
                holder.textViewUserMessageOnlineVacancyMessage.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserMessageOnlineVacancyMessage.setTextColor(ContextCompat.getColor(
                        holder.textViewUserMessageOnlineVacancyMessage.getContext(),
                        R.color.ColorWhite));
                holder.textViewUserMessageOnlineVacancyMessage.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewUserMessageOnlineVacancyMessage.getContext().getResources().getDimension(
                                R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewUserMessageOnlineVacancyMessage.getLayoutParams();
                int pixels = (int) (holder.textViewUserMessageOnlineVacancyMessage.getContext().getResources().getDimension(
                        R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewUserMessageOnlineVacancyMessage.setLayoutParams(params);
            } else {
                holder.textViewUserMessageOnlineVacancyMessage.setText("");
                holder.textViewUserMessageOnlineVacancyMessage.setTextSize(8);
                ViewGroup.LayoutParams params = holder.textViewUserMessageOnlineVacancyMessage.getLayoutParams();
                int pixels = (int) (holder.textViewUserMessageOnlineVacancyMessage.getContext().getResources().getDimension(
                        R.dimen.list_item_time_stamp_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewUserMessageOnlineVacancyMessage.setLayoutParams(params);
            }

            holder.textViewTitleVacancyMessage.setText(getSubjectTitle());
            holder.textViewTitleVacancyMessage.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTitleVacancyMessage.setTextColor(ContextCompat.getColor(holder.textViewTitleVacancyMessage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewLastSeen.setText(getUserLastSeen());
            holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewLastMessageVacancyMessage.setText(getLastMessage());
            holder.textViewLastMessageVacancyMessage.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastMessageVacancyMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessageVacancyMessage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (getMuteByUser() > 0) {
                holder.imageViewIsMute.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewIsMute.setVisibility(View.GONE);
            }

            holder.circleImageViewUserPicVacancyMessage.setVisibility(View.VISIBLE);

            String imageLink = getUserPic();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.circleImageViewUserPicVacancyMessage);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.circleImageViewUserPicVacancyMessage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.circleImageViewUserPicVacancyMessage.getContext()).clear(
                        holder.circleImageViewUserPicVacancyMessage.getRootView());
                // remove the placeholder (optional); read comments below
                holder.circleImageViewUserPicVacancyMessage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            holder.circleImageViewUserPicVacancyMessage.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Guest")));
            holder.circleImageViewUserPicVacancyMessage.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserNameVacancyMessage, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), VacanciesChatActivity.class);
                if(getIsCandidate() > 0){
                    launchNewIntent.putExtra("vacancy_type", getVacancyType());
                    launchNewIntent.putExtra("subject_title", getSubjectTitle());
                    launchNewIntent.putExtra("room", getRoom());
                    launchNewIntent.putExtra("vacancy_message_list_id", getVacancyMessageListId());
                    launchNewIntent.putExtra("is_candidate", getIsCandidate());
                    launchNewIntent.putExtra("is_closed", getIsClosed());
                    launchNewIntent.putExtra("is_mute", getMuteByUser());
                    launchNewIntent.putExtra("chat_image", getUserPic());
                    launchNewIntent.putExtra("user_last_seen", getUserLastSeen());
                    launchNewIntent.putExtra("chatUserSubAccountType", getMessageUserSubAccountType());
                    launchNewIntent.putExtra("date_created", getDateCreated());
                    launchNewIntent.putExtra("chat_title", getUserName());
                    launchNewIntent.putExtra("chat_sub_title", getVacancyTitle());
                    launchNewIntent.putExtra("chat_description", getVacancyDescription());
                    launchNewIntent.putExtra("has_square_image", getHasSquareImage());
                    launchNewIntent.putExtra("square_image_link", getSquareImageLink());
                    launchNewIntent.putExtra("candidate_user_id", getCandidateUserId());
                    launchNewIntent.putExtra("candidate_job_profile_id", getCandidateJobProfileId());
                    launchNewIntent.putExtra("candidate_has_resume", getCandidateHasResume());
                    launchNewIntent.putExtra("candidate_resume_link", getCandidateResumeLink());
                    launchNewIntent.putExtra("vacancy_school_id", getVacancySchoolId());
                    launchNewIntent.putExtra("vacancy_id", getVacancyId());
                }else{
                    launchNewIntent.putExtra("vacancy_type", getVacancyType());
                    launchNewIntent.putExtra("subject_title", getSubjectTitle());
                    launchNewIntent.putExtra("room", getRoom());
                    launchNewIntent.putExtra("vacancy_message_list_id", getVacancyMessageListId());
                    launchNewIntent.putExtra("is_candidate", getIsCandidate());
                    launchNewIntent.putExtra("is_closed", getIsClosed());
                    launchNewIntent.putExtra("is_mute", getMuteByUser());
                    launchNewIntent.putExtra("chat_image", getUserPic());
                    launchNewIntent.putExtra("user_last_seen", getUserLastSeen());
                    launchNewIntent.putExtra("chatUserSubAccountType", getMessageUserSubAccountType());
                    launchNewIntent.putExtra("date_created", getDateCreated());
                    launchNewIntent.putExtra("chat_title", getUserName());
                    launchNewIntent.putExtra("chat_sub_title", getSubjectExperience());
                    launchNewIntent.putExtra("chat_description", getCandidateBio());
                    launchNewIntent.putExtra("has_square_image", getHasSquareImage());
                    launchNewIntent.putExtra("square_image_link", getSquareImageLink());
                    launchNewIntent.putExtra("candidate_user_id", getCandidateUserId());
                    launchNewIntent.putExtra("candidate_job_profile_id", getCandidateJobProfileId());
                    launchNewIntent.putExtra("candidate_has_resume", getCandidateHasResume());
                    launchNewIntent.putExtra("candidate_resume_link", getCandidateResumeLink());
                    launchNewIntent.putExtra("vacancy_school_id", getVacancySchoolId());
                    launchNewIntent.putExtra("vacancy_id", getVacancyId());
                }

                view.getContext().startActivity(launchNewIntent);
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
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserNameVacancyMessage, textViewTitleVacancyMessage,
                textViewLastMessageVacancyMessage, textViewLastSeen;
        private LinearLayout rootLayout;
        private CircleImageView circleImageViewUserPicVacancyMessage;
        private TextView textViewUserMessageOnlineVacancyMessage;
        private ImageView imageViewIsMute;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_vacancy_message);
            this.circleImageViewUserPicVacancyMessage = view.findViewById(R.id.circle_image_view_user_pic_vacancy_message);
            this.textViewUserMessageOnlineVacancyMessage = view.findViewById(R.id.text_view_user_message_online_vacancy_message);

            this.textViewUserNameVacancyMessage = view.findViewById(R.id.text_view_user_name_vacancy_message);
            this.textViewTitleVacancyMessage = view.findViewById(R.id.text_view_title_vacancy_message);
            this.textViewLastMessageVacancyMessage = view.findViewById(R.id.text_view_last_message_vacancy_message);

            this.imageViewIsMute = view.findViewById(R.id.image_view_is_mute);

            this.textViewLastSeen = view.findViewById(R.id.text_view_last_seen);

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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}