package in.thinktek.aayaa.viewholder.examSection;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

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
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamMainActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionMainExamsSubItem extends ExamSectionMainExamsAbstractModelItem<ExamSectionMainExamsSubItem.ChildViewHolder>
        implements ISectionable<ExamSectionMainExamsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ExamSectionMainExamsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ExamSectionMainExamsSubItem(String id) {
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
        return R.layout.list_item_exam_section_main_exam;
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
            holder.cardViewExam.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewExam.getVisibility() == View.VISIBLE) {
            holder.cardViewExam.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewExam.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewExam.setRadius(holder.cardViewExam.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewExam.setCardElevation(holder.cardViewExam.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewExam.setUseCompatPadding(false);

            holder.textViewExamTitle.setText(getExamTitle());
            holder.textViewExamTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewExamTitle.setTextColor(ContextCompat.getColor(holder.textViewExamTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewFrom.setText("From - " + getExamStartDate());
            holder.textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFrom.setTextColor(ContextCompat.getColor(holder.textViewFrom.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTo.setText("To - " + getExamEndDate());
            holder.textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTo.setTextColor(ContextCompat.getColor(holder.textViewTo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfPapers.setText("Number of exams : " + getNumberOfExams());
            holder.textViewNumberOfPapers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfPapers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPapers.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNextPaperDate.setText("Next exam date : " + getNextExamDate()); //getPrimaryUserAccountType()
            holder.textViewNextPaperDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNextPaperDate.setTextColor(ContextCompat.getColor(holder.textViewNextPaperDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNextPaper.setText("Next exam - " + getNextExamTitle());
            holder.textViewNextPaper.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNextPaper.setTextColor(ContextCompat.getColor(holder.textViewNextPaper.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText("Description - " + getExamDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                holder.textViewDivision.setVisibility(View.GONE);

                if (getExamMainHasImage() > 0) {
                    holder.circleImageViewPicDivision.setVisibility(View.VISIBLE);
                    holder.relativeLayoutCircleImageViewDivisionPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewDivision.setVisibility(View.GONE);
                    holder.textViewUserAbbDivision.setVisibility(View.GONE);

                    String imageLink = getExamMainImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicDivision);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicDivision);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicDivision.getContext()).clear(
                                holder.circleImageViewPicDivision.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewPicDivision.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewPicDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPicDivision.setVisibility(View.GONE);
                    holder.relativeLayoutCircleImageViewDivisionPic.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                    holder.textViewUserAbbDivision.setVisibility(View.VISIBLE);

                    holder.textViewUserAbbDivision.setText(getExamMainAbb());
                    holder.textViewUserAbbDivision.setTypeface(mTypefaceHeading);
                    holder.textViewUserAbbDivision.setTextColor(ContextCompat.getColor(holder.textViewUserAbbDivision.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewDivision.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewUserAbbDivision.setBackground(ContextCompat.getDrawable(holder.textViewUserAbbDivision.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
            } else {
                holder.textViewDivision.setVisibility(View.VISIBLE);
                holder.textViewDivision.setText("Division - " + getSchoolDivName());
                holder.textViewDivision.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                        ColorProvider.ColorSecondaryText()));

                if (getSchoolDivHasImage() > 0) {
                    holder.circleImageViewPicDivision.setVisibility(View.VISIBLE);
                    holder.relativeLayoutCircleImageViewDivisionPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewDivision.setVisibility(View.GONE);
                    holder.textViewUserAbbDivision.setVisibility(View.GONE);

                    String imageLink = getSchoolDivImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicDivision);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicDivision);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicDivision.getContext()).clear(
                                holder.circleImageViewPicDivision.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewPicDivision.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewPicDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPicDivision.setVisibility(View.GONE);
                    holder.relativeLayoutCircleImageViewDivisionPic.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                    holder.textViewUserAbbDivision.setVisibility(View.VISIBLE);

                    holder.textViewUserAbbDivision.setText(getSchoolDivAbb());
                    holder.textViewUserAbbDivision.setTypeface(mTypefaceHeading);
                    holder.textViewUserAbbDivision.setTextColor(ContextCompat.getColor(holder.textViewUserAbbDivision.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewDivision.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewUserAbbDivision.setBackground(ContextCompat.getDrawable(holder.textViewUserAbbDivision.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
            }


            switch (getExamState()) {
                case 0: {
                    /* Upcoming */
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.relativeLayoutNoOfDaysLeftMain.setVisibility(View.VISIBLE);

                    holder.textViewNoOfDaysLeftTag.setText("No of days left");
                    holder.textViewNoOfDaysLeftTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNoOfDaysLeftTag.setTextColor(ContextCompat.getColor(
                            holder.textViewNoOfDaysLeftTag.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewNoOfDaysLeft.setText(String.valueOf(getDaysLeft()));
                    holder.textViewNoOfDaysLeft.setTypeface(mTypefaceHeading);
                    holder.textViewNoOfDaysLeft.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeft.getContext()
                            , R.color.ColorWhite));
                    holder.textViewNoOfDaysLeft.setBackground(ContextCompat.getDrawable(holder.textViewNoOfDaysLeft.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutNoOfDaysLeftInner.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutNoOfDaysLeftInner.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                    holder.textViewStartsIn.setText("Starts in : ");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    holder.linearLayoutContent.setWeightSum(4f);

                    DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                    dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(holder.countdownViewStartsInCountdown.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.countdownViewStartsInCountdown.start(getDifferenceInMilliSeconds());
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

                    holder.textViewNoOfDaysLeftTag.setText("No of exams left");
                    holder.textViewNoOfDaysLeftTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNoOfDaysLeftTag.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeftTag.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewNoOfDaysLeft.setText(getNumberOfExamsLeft());
                    holder.textViewNoOfDaysLeft.setTypeface(mTypefaceHeading);
                    holder.textViewNoOfDaysLeft.setTextColor(ContextCompat.getColor(holder.textViewNoOfDaysLeft.getContext()
                            , R.color.ColorWhite));
                    holder.textViewNoOfDaysLeft.setBackground(ContextCompat.getDrawable(holder.textViewNoOfDaysLeft.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutNoOfDaysLeftInner.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutNoOfDaysLeftInner.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                    holder.linearLayoutContent.setWeightSum(4f);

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

                    holder.textViewStartsIn.setText("Exam ended " + getExamInTime());
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        holder.textViewStartsIn.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                        holder.textViewFrom.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                        holder.textViewTo.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                        holder.textViewNumberOfPapers.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                        holder.textViewDivision.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                    }

                    holder.linearLayoutContent.setWeightSum(3.2f);

                    holder.textViewNextPaper.setVisibility(View.GONE);
                    holder.textViewNextPaperDate.setVisibility(View.GONE);


                }
                break;
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamMainActivity.class);
                        launchNewIntent.putExtra("type", "update");
                        launchNewIntent.putExtra("activity_title", getExamTitle());
                        launchNewIntent.putExtra("exam_main_id", getExamMainId());
                        view.getContext().startActivity(launchNewIntent);
                        // ((Activity)view.getContext()).finish();
                    }
                });
            } else {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamMainActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getExamTitle());
                        launchNewIntent.putExtra("exam_main_id", getExamMainId());
                        view.getContext().startActivity(launchNewIntent);
                        // ((Activity)view.getContext()).finish();
                    }
                });
            }

        }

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

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getExamTitle() != null) {
            name = getExamTitle();
            Log.v(TAG, "filter called! " + getExamTitle().toLowerCase().trim().contains(constraint));
        }
        return (getExamTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout  linearLayoutCountDownMain, linearLayoutContent;
        private RelativeLayout relativeLayoutNoOfDaysLeftInner, relativeLayoutNoOfDaysLeftMain, relativeLayoutMainDivision,
                relativeLayoutCircleImageViewDivisionPic, relativeLayoutInnerTextViewDivision;
        private TextView textViewExamTitle, textViewStartsIn, textViewNextPaperDate, textViewNextPaper,
                textViewNumberOfPapers, textViewFrom, textViewTo, textViewNoOfDaysLeftTag, textViewNoOfDaysLeft;
        private TextView textViewDescription, textViewUserAbbDivision;
        private CardView cardViewExam;
        private CountdownView countdownViewStartsInCountdown;
        private CircleImageView circleImageViewPicDivision;
        private TextView textViewDivision;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewExam = view.findViewById(R.id.root_layout);

            this.textViewExamTitle = view.findViewById(R.id.text_view_exam_title);

            this.relativeLayoutMainDivision = view.findViewById(R.id.relative_layout_main_division);

            this.relativeLayoutCircleImageViewDivisionPic = view.findViewById(R.id.relative_layout_circle_image_view_division_pic);
            this.circleImageViewPicDivision = view.findViewById(R.id.circle_image_view_division_pic);

            this.relativeLayoutInnerTextViewDivision = view.findViewById(R.id.relative_layout_inner_text_view_division);
            this.textViewUserAbbDivision = view.findViewById(R.id.text_view_abb_division);

            this.linearLayoutCountDownMain = view.findViewById(R.id.linear_layout_count_down_main);
            this.textViewStartsIn = view.findViewById(R.id.text_view_starts_in);
            this.countdownViewStartsInCountdown = view.findViewById(R.id.count_down_view_starts_in_countdown);

            this.linearLayoutContent = view.findViewById(R.id.linear_layout_content);

            this.textViewNextPaper = view.findViewById(R.id.text_view_next_paper);
            this.textViewDivision = view.findViewById(R.id.text_view_division);

            this.textViewFrom = view.findViewById(R.id.text_view_from);
            this.textViewTo = view.findViewById(R.id.text_view_to);

            this.textViewNumberOfPapers = view.findViewById(R.id.text_view_number_of_papers);
            this.textViewNextPaperDate = view.findViewById(R.id.text_view_next_paper_date);

            this.relativeLayoutNoOfDaysLeftMain = view.findViewById(R.id.relative_layout_no_of_days_left);
            this.textViewNoOfDaysLeftTag = view.findViewById(R.id.text_view_no_of_days_left_tag);
            this.textViewNoOfDaysLeft = view.findViewById(R.id.text_view_no_of_days_left);
            this.relativeLayoutNoOfDaysLeftInner = view.findViewById(R.id.relative_layout_inner_text_view_no_of_days_left);

            this.textViewDescription = view.findViewById(R.id.text_view_description);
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
        return "ExamSectionMainExamsSubItem[" + super.toString() + "]";
    }

}