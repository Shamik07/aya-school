package in.thinktek.aayaa.viewholder.eAndR;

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
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamMainActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EandRUpcomingMainExamsStudentSubItem extends EandRUpcomingMainExamsStudentAbstractModelItem<EandRUpcomingMainExamsStudentSubItem.ChildViewHolder>
        implements ISectionable<EandRUpcomingMainExamsStudentSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EandRUpcomingMainExamsStudentSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public EandRUpcomingMainExamsStudentSubItem(String id) {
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
        return R.layout.list_item_main_exam_student;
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
            holder.cardViewRootLayout.setVisibility(geteAndRUpcomingMainExamsStudentRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewExamTitle.setText(getExamTitle());
            holder.textViewExamTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewExamTitle.setTextColor(ContextCompat.getColor(holder.textViewExamTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewFrom.setText("From : " + getExamFrom());
            holder.textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFrom.setTextColor(ContextCompat.getColor(holder.textViewFrom.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTo.setText("To : " + getExamTo());
            holder.textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTo.setTextColor(ContextCompat.getColor(holder.textViewTo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfPapers.setText("Number of papers : " + getNumberOfPapers());
            holder.textViewNumberOfPapers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfPapers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPapers.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNextPaperDate.setText("Next paper date : " + getNextPaperDate()); //getPrimaryUserAccountType()
            holder.textViewNextPaperDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNextPaperDate.setTextColor(ContextCompat.getColor(holder.textViewNextPaperDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNextPaper.setText("Next paper - " + getNextPaperTitle());
            holder.textViewNextPaper.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNextPaper.setTextColor(ContextCompat.getColor(holder.textViewNextPaper.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText("Description - " + getExamDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            switch (getExamState()) {
                case 0: {
                    /* Upcoming */
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.relativeLayoutNoOfDaysLeftMain.setVisibility(View.VISIBLE);

                    holder.textViewNoOfDaysLeftTag.setText("No of days left");
                    holder.textViewNoOfDaysLeftTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNoOfDaysLeftTag.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeftTag.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewNoOfDaysLeft.setText(getNumberOfDaysLeft());
                    holder.textViewNoOfDaysLeft.setTypeface(mTypefaceHeading);
                    holder.textViewNoOfDaysLeft.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeft.getContext()
                            , R.color.ColorWhite));
                    holder.textViewNoOfDaysLeft.setBackground(ContextCompat.getDrawable(holder.textViewNoOfDaysLeft.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutNoOfDaysLeftInner.setBackground(ContextCompat.getDrawable(holder.relativeLayoutNoOfDaysLeftInner.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                    holder.textViewStartsIn.setText("Starts in : ");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                    dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(holder.countdownViewStartsInCountdown.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.countdownViewStartsInCountdown.start(getExamStartTimeMilliseconds());
                    holder.countdownViewStartsInCountdown.dynamicShow(dynamicConfigBuilder.build());
                    final ChildViewHolder finalChildViewHolder = holder;
                    holder.countdownViewStartsInCountdown.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                        @Override
                        public void onEnd(CountdownView cv) {
                            finalChildViewHolder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                            finalChildViewHolder.textViewStartsIn.setText("LIVE !");
                            finalChildViewHolder.textViewStartsIn.setTypeface(AppConstants.mTypefaceHeading);
                            finalChildViewHolder.textViewStartsIn.setTextColor(ContextCompat.getColor(finalChildViewHolder.textViewStartsIn.getContext(),
                                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        }
                    });
                }
                break;

                case 1: {
                    /* Live */
                    holder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                    holder.relativeLayoutNoOfDaysLeftMain.setVisibility(View.GONE);

                    holder.textViewNoOfDaysLeftTag.setText("No of papers left");
                    holder.textViewNoOfDaysLeftTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNoOfDaysLeftTag.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeftTag.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewNoOfDaysLeft.setText(getNumberOfPapersLeft());
                    holder.textViewNoOfDaysLeft.setTypeface(mTypefaceHeading);
                    holder.textViewNoOfDaysLeft.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeft.getContext()
                            , R.color.ColorWhite));
                    holder.textViewNoOfDaysLeft.setBackground(ContextCompat.getDrawable(holder.textViewNoOfDaysLeft.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutNoOfDaysLeftInner.setBackground(ContextCompat.getDrawable(holder.relativeLayoutNoOfDaysLeftInner.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewStartsIn.setText("LIVE !");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                }
                break;

                case 2: {
                    /* Past */
                    holder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                    holder.relativeLayoutNoOfDaysLeftMain.setVisibility(View.GONE);

                    holder.textViewStartsIn.setText("Exam ended " + General.timeAgo(getExamFrom()));
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamMainActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getExamTitle());
                launchNewIntent.putExtra("exam_main_id", getExamMainId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getExamTitle() != null && getExamTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewExamTitle, getExamTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutCountDownMain;
        private RelativeLayout relativeLayoutNoOfDaysLeftInner, relativeLayoutNoOfDaysLeftMain;
        private TextView textViewExamTitle, textViewStartsIn, textViewNextPaperDate, textViewNextPaper,
                textViewNumberOfPapers, textViewFrom, textViewTo, textViewNoOfDaysLeftTag, textViewNoOfDaysLeft;
        private TextView textViewDescription;
        private CardView cardViewRootLayout;
        private CountdownView countdownViewStartsInCountdown;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);

            this.textViewExamTitle = (TextView) view.findViewById(R.id.text_view_exam_title);

            this.linearLayoutCountDownMain = (LinearLayout) view.findViewById(R.id.linear_layout_count_down_main);
            this.textViewStartsIn = (TextView) view.findViewById(R.id.text_view_starts_in);
            this.countdownViewStartsInCountdown = (CountdownView) view.findViewById(R.id.count_down_view_starts_in_countdown);

            this.textViewNextPaper = (TextView) view.findViewById(R.id.text_view_next_paper);

            this.textViewFrom = (TextView) view.findViewById(R.id.text_view_from);
            this.textViewTo = (TextView) view.findViewById(R.id.text_view_to);

            this.textViewNumberOfPapers = (TextView) view.findViewById(R.id.text_view_number_of_papers);
            this.textViewNextPaperDate = (TextView) view.findViewById(R.id.text_view_next_paper_date);

            this.relativeLayoutNoOfDaysLeftMain = (RelativeLayout) view.findViewById(R.id.relative_layout_no_of_days_left);
            this.textViewNoOfDaysLeftTag = (TextView) view.findViewById(R.id.text_view_no_of_days_left_tag);
            this.textViewNoOfDaysLeft = (TextView) view.findViewById(R.id.text_view_no_of_days_left);
            this.relativeLayoutNoOfDaysLeftInner = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_no_of_days_left);

            this.textViewDescription = (TextView) view.findViewById(R.id.text_view_description);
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
        return "EandRUpcomingMainExamsStudentSubItem[" + super.toString() + "]";
    }

}