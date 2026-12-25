package in.thinktek.aayaa.viewholder.applications;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import cn.iwgang.countdownview.CountdownView;
import cn.iwgang.countdownview.DynamicConfig;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewJobPostingActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApplicationsPostsSubItem extends ApplicationsPostsAbstractModelItem<ApplicationsPostsSubItem.ChildViewHolder>
        implements ISectionable<ApplicationsPostsSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = ApplicationsPostsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ApplicationsPostsSubItem(String id) {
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
        return R.layout.list_item_applications_posts;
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
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewTitleApplicationsPosts.setText(getVacanciesTitle());
            holder.textViewTitleApplicationsPosts.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitleApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewTitleApplicationsPosts.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                holder.textViewSubTitleApplicationsPosts.setVisibility(View.VISIBLE);
                if (getIsClosed() > 0) {
                    holder.textViewSubTitleApplicationsPosts.setText("Created by - " + getVacancyCreatedBy()
                            + " and closed by - " + getVacancyClosedBy());
                } else {
                    holder.textViewSubTitleApplicationsPosts.setText("Created by - " + getVacancyCreatedBy());
                }
                holder.textViewSubTitleApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubTitleApplicationsPosts.setTextColor(ContextCompat.getColor(
                        holder.textViewTitleApplicationsPosts.getContext(), ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewSubTitleApplicationsPosts.setVisibility(View.GONE);
            }

            holder.textViewForApplicationsPosts.setText(getStreamCourseYearTag());
            holder.textViewForApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewForApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewTitleApplicationsPosts.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewSubjectApplicationsPosts.setText(getVacanciesSubjectName());
            holder.textViewSubjectApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewSubjectApplicationsPosts.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewDurationApplicationsPosts.setText(getVacanciesExperienceNeeded());
            holder.textViewDurationApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDurationApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewDurationApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewRepliesApplicationsPosts.setText(getVacanciesNumberOfReplies() + " replies");
            holder.textViewRepliesApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRepliesApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewRepliesApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewSalaryRangeApplicationsPosts.setText(getVacanciesSalaryRange());
            holder.textViewSalaryRangeApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSalaryRangeApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewSalaryRangeApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfHoursApplicationsPosts.setText(getVacancyNumberOfHours() + " hours per day");
            holder.textViewNumberOfHoursApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfHoursApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfHoursApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewTimeRangeApplicationsPosts.setText(getVacancyTimeRange());
            holder.textViewTimeRangeApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeRangeApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewTimeRangeApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));

            if (getIsClosed() > 0) {
                holder.textViewDateCreatedApplicationsPosts.setText("Closed - " + getVacancyDateCreated());
            } else {
                holder.textViewDateCreatedApplicationsPosts.setText("Created - " + getVacancyDateCreated());
            }

            holder.textViewDateCreatedApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreatedApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewDateCreatedApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));


            holder.textViewDescriptionApplicationsPosts.setText(getVacanciesDescription());
            holder.textViewDescriptionApplicationsPosts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescriptionApplicationsPosts.setTextColor(ContextCompat.getColor(
                    holder.textViewDescriptionApplicationsPosts.getContext(), ColorProvider.ColorSecondaryText()));

            if (getVacanciesHasPic() > 0) {
                holder.imageViewPicApplicationsPosts.setVisibility(View.VISIBLE);
                holder.squareLayoutPicApplicationsPosts.setVisibility(View.VISIBLE);

                String imageLink = getVacanciesPic();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicApplicationsPosts);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicApplicationsPosts);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewPicApplicationsPosts.getContext()).clear(
                            holder.imageViewPicApplicationsPosts.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewPicApplicationsPosts.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.imageViewPicApplicationsPosts.setVisibility(View.GONE);
                holder.squareLayoutPicApplicationsPosts.setVisibility(View.GONE);
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if(filter != null){
                    if(getVacanciesTitle() != null && getVacanciesTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewTitleApplicationsPosts, getVacanciesTitle(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewJobPostingActivity.class);
                    launchNewIntent.putExtra("type", "update");
                    launchNewIntent.putExtra("activity_title", getVacanciesTitle());
                    launchNewIntent.putExtra("vacancy_id", getVacanciesId());
                    view.getContext().startActivity(launchNewIntent);
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            switch (getHeaderType().toLowerCase()) {
                case "interview": {
                    holder.textViewInterviewNumber.setVisibility(View.VISIBLE);
                    holder.buttonVacancyStatus.setVisibility(View.VISIBLE);
                    holder.linearLayoutInterviewCountdown.setVisibility(View.VISIBLE);
                    holder.textViewStartsInTime.setVisibility(View.VISIBLE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.VISIBLE);

                    holder.textViewInterviewNumber.setText("Interview number - " + String.valueOf(getVacancyShortlistedInterviewNumber()));
                    holder.textViewInterviewNumber.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewInterviewNumber.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.buttonVacancyStatus.setText("Interview set at " + getInterviewDateTimeStamp());
                    holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                            R.color.ColorWhite));
                    holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                    holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                            R.color.MainColorPrimary));

                    holder.textViewStartsInTime.setText("Starts in ");
                    holder.textViewStartsInTime.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsInTime.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                    dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(holder.countDownViewStartsInCountDown.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    holder.countDownViewStartsInCountDown.start(getInterviewDateTimeMicroSecond());
                    holder.countDownViewStartsInCountDown.dynamicShow(dynamicConfigBuilder.build());
                    final ApplicationsPostsSubItem.ChildViewHolder finalChildViewHolder = holder;
                    holder.countDownViewStartsInCountDown.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                        @Override
                        public void onEnd(CountdownView cv) {
                            finalChildViewHolder.countDownViewStartsInCountDown.setVisibility(View.GONE);
                            finalChildViewHolder.textViewStartsInTime.setText("Interview is LIVE !");
                            finalChildViewHolder.textViewStartsInTime.setTypeface(AppConstants.mTypefaceHeading);
                            finalChildViewHolder.textViewStartsInTime.setTextColor(
                                    ContextCompat.getColor(finalChildViewHolder.textViewStartsInTime.getContext(),
                                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                        }
                    });
                }
                break;

                case "closed": {
                    holder.textViewInterviewNumber.setVisibility(View.GONE);
                    holder.buttonVacancyStatus.setVisibility(View.VISIBLE);
                    holder.linearLayoutInterviewCountdown.setVisibility(View.GONE);
                    holder.textViewStartsInTime.setVisibility(View.GONE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.GONE);

                    if (getIsApproved() > 0) {
                        holder.buttonVacancyStatus.setText("APPROVED !");
                        holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                        holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.GuestColorAccent));
                    } else {
                        holder.buttonVacancyStatus.setText("DECLINED");
                        holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                        holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceAbsent));
                    }
                }
                break;

                case "replies": {
                    holder.textViewInterviewNumber.setVisibility(View.GONE);
                    holder.buttonVacancyStatus.setVisibility(View.VISIBLE);
                    holder.linearLayoutInterviewCountdown.setVisibility(View.GONE);
                    holder.textViewStartsInTime.setVisibility(View.GONE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.GONE);

                    if (getIsRejected() > 0) {
                        holder.buttonVacancyStatus.setText("REJECTED");
                        holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                        holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceAbsent));
                    } else {
                        holder.buttonVacancyStatus.setText("Awaiting reply");
                        holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                        holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceLate));
                    }
                }
                break;

                case "shortlisted": {
                    holder.textViewInterviewNumber.setVisibility(View.GONE);
                    holder.buttonVacancyStatus.setVisibility(View.VISIBLE);
                    holder.linearLayoutInterviewCountdown.setVisibility(View.GONE);
                    holder.textViewStartsInTime.setVisibility(View.GONE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.GONE);

                    if (getIsApproved() > 0) {
                        holder.buttonVacancyStatus.setText("APPROVED !");
                        holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                        holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                holder.textViewStartsInTime.getContext(), R.color.GuestColorAccent));
                    } else {
                        if (getIsRejected() > 0) {
                            holder.buttonVacancyStatus.setText("REJECTED");
                            holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                    holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                            holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                            holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                    holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceAbsent));
                        } else {
                            if (getIsDecline() > 0) {
                                holder.buttonVacancyStatus.setText("DECLINED");
                                holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                        holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                                holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                                holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                        holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceAbsent));
                            } else {
                                holder.buttonVacancyStatus.setText("Awaiting reply ..");
                                holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                                        holder.textViewStartsInTime.getContext(), R.color.ColorWhite));
                                holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                                holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                                        holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceLate));
                            }
                        }
                    }
                }
                break;

                default: {
                    holder.textViewInterviewNumber.setVisibility(View.GONE);
                    holder.buttonVacancyStatus.setVisibility(View.VISIBLE);
                    holder.linearLayoutInterviewCountdown.setVisibility(View.GONE);
                    holder.textViewStartsInTime.setVisibility(View.GONE);
                    holder.countDownViewStartsInCountDown.setVisibility(View.GONE);

                    if (getIsApproved() > 0) {
                        holder.buttonVacancyStatus.setText("APPROVED !");
                        holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                                R.color.ColorWhite));
                        holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                        holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                                R.color.GuestColorAccent));
                    } else {
                        if (getIsRejected() > 0) {
                            holder.buttonVacancyStatus.setText("REJECTED");
                            holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                                    R.color.ColorWhite));
                            holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                            holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceAbsent));
                        } else {
                            if (getIsDecline() > 0) {
                                holder.buttonVacancyStatus.setText("DECLINED");
                                holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                                        R.color.ColorWhite));
                                holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                                holder.buttonVacancyStatus.setBackgroundColor(
                                        ContextCompat.getColor(holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceAbsent));
                            } else {
                                holder.buttonVacancyStatus.setText("Awaiting reply ..");
                                holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                                        R.color.ColorWhite));
                                holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                                holder.buttonVacancyStatus.setBackgroundColor(
                                        ContextCompat.getColor(holder.textViewStartsInTime.getContext(), R.color.ColorAttendanceLate));
                            }
                        }
                    }
                }
                break;
            }
        }

        setAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewJobPostingActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getVacanciesTitle());
                launchNewIntent.putExtra("vacancy_id", getVacanciesId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getVacanciesTitle() != null) {
            name = getVacanciesTitle();
            Log.v(TAG, "filter called! " + getVacanciesTitle().toLowerCase().trim().contains(constraint));
        }
        return (getVacanciesTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewTitleApplicationsPosts, textViewSubTitleApplicationsPosts, textViewDurationApplicationsPosts,
                textViewRepliesApplicationsPosts, textViewSalaryRangeApplicationsPosts, textViewDescriptionApplicationsPosts,
                textViewSubjectApplicationsPosts, textViewNumberOfHoursApplicationsPosts, textViewTimeRangeApplicationsPosts,
                textViewForApplicationsPosts, textViewDateCreatedApplicationsPosts, textViewStartsInTime,
                textViewInterviewNumber;
        private LinearLayout linearLayoutInterviewCountdown;
        private CardView cardViewRootLayout;
        public Context mContext;
        private SquareLayout squareLayoutPicApplicationsPosts;
        private ImageView imageViewPicApplicationsPosts;
        private CountdownView countDownViewStartsInCountDown;
        private Button buttonVacancyStatus;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutPicApplicationsPosts = view.findViewById(R.id.square_layout_pic_applications_posts);
            this.imageViewPicApplicationsPosts = view.findViewById(R.id.image_view_applications_posts_pic);

            this.textViewTitleApplicationsPosts = view.findViewById(R.id.text_view_title_applications_posts);
            this.textViewSubTitleApplicationsPosts = view.findViewById(R.id.text_view_sub_title);
            this.textViewForApplicationsPosts = view.findViewById(R.id.text_view_vacancy_for);
            this.textViewSubjectApplicationsPosts = view.findViewById(R.id.text_view_vacancy_subject);

            this.textViewDurationApplicationsPosts = view.findViewById(R.id.text_view_vacancy_duration);
            this.textViewRepliesApplicationsPosts = view.findViewById(R.id.text_view_vacancy_replies);
            this.textViewSalaryRangeApplicationsPosts = view.findViewById(R.id.text_view_vacancy_salary_range);
            this.textViewNumberOfHoursApplicationsPosts = view.findViewById(R.id.text_view_number_of_hours);
            this.textViewTimeRangeApplicationsPosts = view.findViewById(R.id.text_view_time_range);
            this.textViewDateCreatedApplicationsPosts = view.findViewById(R.id.text_view_date_created);

            this.textViewDescriptionApplicationsPosts = view.findViewById(R.id.text_view_vacancy_description);

            this.textViewInterviewNumber = view.findViewById(R.id.text_view_interview_number);
            this.linearLayoutInterviewCountdown = view.findViewById(R.id.linear_layout_interview_count_down);
            this.textViewStartsInTime = view.findViewById(R.id.text_view_starts_in);
            this.countDownViewStartsInCountDown = view.findViewById(R.id.count_down_view_starts_in_countdown);

            this.buttonVacancyStatus = view.findViewById(R.id.button_vacancy_status);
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
        return "ApplicationsPostsSubItem[" + super.toString() + "]";
    }

}