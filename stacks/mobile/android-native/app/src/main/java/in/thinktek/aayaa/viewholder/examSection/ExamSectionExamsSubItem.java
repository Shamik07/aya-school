package in.thinktek.aayaa.viewholder.examSection;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionExamsSubItem extends ExamSectionExamsAbstractModelItem<ExamSectionExamsSubItem.ChildViewHolder>
        implements ISectionable<ExamSectionExamsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ExamSectionExamsSubItem.class.getSimpleName();

    private IHeader header;

    public ExamSectionExamsSubItem(String id) {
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
        return R.layout.list_item_exam_section_exam;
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

            holder.textViewSubjectName.setText(getSubjectName());
            holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewFrom.setText("From : " + getExamFrom());
            holder.textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFrom.setTextColor(ContextCompat.getColor(holder.textViewFrom.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTo.setText("To : " + getExamTo());
            holder.textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTo.setTextColor(ContextCompat.getColor(holder.textViewTo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewPassingMarks.setText("Passing marks : " + getExamPassingMarks());
            holder.textViewPassingMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPassingMarks.setTextColor(ContextCompat.getColor(holder.textViewPassingMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMaximumMarks.setText("Max marks : " + getExamMaximumMarks()); //getPrimaryUserAccountType()
            holder.textViewMaximumMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMaximumMarks.setTextColor(ContextCompat.getColor(holder.textViewMaximumMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewStartExamDate.setText("Exam date - " + getExamStartDate());
            holder.textViewStartExamDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStartExamDate.setTextColor(ContextCompat.getColor(holder.textViewStartExamDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfStudents.setText("Num of students - " + getNumberOfStudents());
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDuration.setText("Duration - " + getExamDuration());
            holder.textViewDuration.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDuration.setTextColor(ContextCompat.getColor(holder.textViewDuration.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText("Description - " + getExamDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getPaperSet() > 0) {
                holder.textViewPaperSet.setText("Paper set - Yes");
                holder.textViewPaperSet.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPaperSet.setTextColor(ContextCompat.getColor(holder.textViewPaperSet.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewPaperSet.setText("Paper set - No");
                holder.textViewPaperSet.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPaperSet.setTextColor(ContextCompat.getColor(holder.textViewPaperSet.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if(getType() != null){
                if (getType().equalsIgnoreCase("exam_main")) {
                    holder.textViewCreatedBy.setText("Created by - School");
                    holder.textViewPartOfMainExam.setVisibility(View.GONE);
                } else {
                    holder.textViewCreatedBy.setText("Created by - " + getCreatedBy());
                    if (getIsPartOfMainExam() > 0) {
                        holder.textViewPartOfMainExam.setVisibility(View.VISIBLE);
                        holder.textViewPartOfMainExam.setText("Part of Main Exam - " + getMainExamName());
                        holder.textViewPartOfMainExam.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewPartOfMainExam.setTextColor(ContextCompat.getColor(holder.textViewPartOfMainExam.getContext(),
                                ColorProvider.ColorSecondaryText()));
                    } else {
                        holder.textViewPartOfMainExam.setVisibility(View.GONE);
                    }
                }
            }else{
                if(getIsPartOfMainExam() > 0){
                    holder.textViewCreatedBy.setText("Created by - School");
                    holder.textViewPartOfMainExam.setVisibility(View.GONE);
                }else{
                    holder.textViewCreatedBy.setText("Created by - " + getCreatedBy());
                }
            }


            holder.textViewCreatedBy.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCreatedBy.setTextColor(ContextCompat.getColor(holder.textViewCreatedBy.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")) {
                holder.textViewDivisionName.setVisibility(View.GONE);
            } else {
                holder.textViewDivisionName.setVisibility(View.VISIBLE);
                holder.textViewDivisionName.setText("Division - " + getDivisionName());
                holder.textViewDivisionName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDivisionName.setTextColor(ContextCompat.getColor(holder.textViewCreatedBy.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewPicSubject.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageViewSubjectPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewSubject.setVisibility(View.GONE);
                holder.textViewUserAbbSubject.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicSubject);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicSubject);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewPicSubject.getContext()).clear(
                            holder.circleImageViewPicSubject.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewPicSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewPicSubject.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewPicSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewPicSubject.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageViewSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                holder.textViewUserAbbSubject.setVisibility(View.VISIBLE);

                holder.textViewUserAbbSubject.setText(getSubjectAbb());
                holder.textViewUserAbbSubject.setTypeface(mTypefaceHeading);
                holder.textViewUserAbbSubject.setTextColor(ContextCompat.getColor(
                        holder.textViewUserAbbSubject.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbbSubject.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            switch (getExamState()) {
                case 0: {
                    /* Upcoming */
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.relativeLayoutNoOfDaysLeft.setVisibility(View.VISIBLE);

                    holder.linearLayoutCountDownMain.setWeightSum(10f);

                    holder.textViewNoOfDaysLeftTag.setText("No of days left");
                    holder.textViewNoOfDaysLeftTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNoOfDaysLeftTag.setTextColor(ContextCompat.getColor(
                            holder.textViewNoOfDaysLeftTag.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewNoOfDaysLeft.setText(getNumberOfDaysLeft());
                    holder.textViewNoOfDaysLeft.setTypeface(mTypefaceHeading);
                    holder.textViewNoOfDaysLeft.setTextColor(ContextCompat.getColor(
                            holder.textViewNoOfDaysLeft.getContext()
                            , R.color.ColorWhite));
                    holder.textViewNoOfDaysLeft.setBackground(ContextCompat.getDrawable(
                            holder.textViewNoOfDaysLeft.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewStartsIn.setText("Starts in : ");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                    dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(
                            holder.countdownViewStartsInCountdown.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.countdownViewStartsInCountdown.start(getExamStartTimeMilliseconds());
                    holder.countdownViewStartsInCountdown.dynamicShow(dynamicConfigBuilder.build());
                    final ChildViewHolder finalChildViewHolder = holder;
                    holder.countdownViewStartsInCountdown.setOnCountdownEndListener(
                            new CountdownView.OnCountdownEndListener() {
                        @Override
                        public void onEnd(CountdownView cv) {
                            finalChildViewHolder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                            finalChildViewHolder.textViewStartsIn.setText("LIVE !");
                            finalChildViewHolder.textViewStartsIn.setTypeface(AppConstants.mTypefaceHeading);
                            finalChildViewHolder.textViewStartsIn.setTextColor(ContextCompat.getColor(
                                    finalChildViewHolder.textViewStartsIn.getContext(),
                                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        }
                    });
                }
                break;

                case 1: {
                    /* Live */
                    holder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                    holder.relativeLayoutNoOfDaysLeft.setVisibility(View.GONE);

                    holder.linearLayoutCountDownMain.setWeightSum(10f);

                    holder.textViewStartsIn.setText("LIVE !");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                }
                break;

                case 2: {
                    /* Past */
                    holder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                    holder.relativeLayoutNoOfDaysLeft.setVisibility(View.GONE);

                    holder.textViewStartsIn.setText("Exam ended on " + getExamTimeTag());
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    holder.linearLayoutCountDownMain.setWeightSum(3f);
                }
                break;
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getExamTitle());
                launchNewIntent.putExtra("exam_id", getExamId());
                view.getContext().startActivity(launchNewIntent);
                // ((Activity)view.getContext()).finish();
            }
        });

        setAdapterPosition(holder.getAdapterPosition());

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

        private LinearLayout linearLayoutCountDownMain;
        private RelativeLayout relativeLayoutMainSubject, relativeLayoutInnerTextViewSubject, relativeLayoutNoOfDaysLeft,
                relativeLayoutCircleImageViewSubjectPic;
        private TextView textViewUserAbbSubject, textViewExamTitle, textViewSubjectName,
                textViewStartsIn, textViewMaximumMarks, textViewStartExamDate,
                textViewPassingMarks, textViewNumberOfStudents, textViewDuration, textViewPaperSet,
                textViewCreatedBy, textViewFrom, textViewTo, textViewPartOfMainExam, textViewNoOfDaysLeftTag, textViewNoOfDaysLeft;
        private TextView textViewDescription, textViewDivisionName;
        private CardView cardViewExam;
        private CircleImageView circleImageViewPicSubject;
        private CountdownView countdownViewStartsInCountdown;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewExam = view.findViewById(R.id.root_layout);

            this.textViewExamTitle = view.findViewById(R.id.text_view_exam_title);
            this.textViewSubjectName = view.findViewById(R.id.text_view_subject_name);

            this.relativeLayoutMainSubject = view.findViewById(R.id.relative_layout_main_subject);

            this.relativeLayoutCircleImageViewSubjectPic = view.findViewById(R.id.relative_layout_circle_image_view_subject_pic);
            this.circleImageViewPicSubject = view.findViewById(R.id.circle_image_view_subject_pic);

            this.relativeLayoutInnerTextViewSubject = view.findViewById(R.id.relative_layout_inner_text_view_subject);
            this.textViewUserAbbSubject = view.findViewById(R.id.text_view_abb_subject);

            this.linearLayoutCountDownMain = view.findViewById(R.id.linear_layout_count_down_main);
            this.textViewStartsIn = view.findViewById(R.id.text_view_starts_in);
            this.countdownViewStartsInCountdown = view.findViewById(R.id.count_down_view_starts_in_countdown);

            this.textViewStartExamDate = view.findViewById(R.id.text_view_exam_date);

            this.textViewFrom = view.findViewById(R.id.text_view_from);
            this.textViewTo = view.findViewById(R.id.text_view_to);

            this.textViewPassingMarks = view.findViewById(R.id.text_view_passing_marks);
            this.textViewMaximumMarks = view.findViewById(R.id.text_view_maximum_marks);

            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);
            this.textViewDuration = view.findViewById(R.id.text_view_duration);

            this.textViewPaperSet = view.findViewById(R.id.text_view_paper_set);
            this.textViewCreatedBy = view.findViewById(R.id.text_view_created_by);
            this.textViewDivisionName = view.findViewById(R.id.text_view_division);

            this.textViewPartOfMainExam = view.findViewById(R.id.text_view_part_of_main_exam);

            this.relativeLayoutNoOfDaysLeft = view.findViewById(R.id.relative_layout_no_of_days_left);
            this.textViewNoOfDaysLeftTag = view.findViewById(R.id.text_view_no_of_days_left_tag);
            this.textViewNoOfDaysLeft = view.findViewById(R.id.text_view_no_of_days_left);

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
        return "ExamSectionExamsSubItem[" + super.toString() + "]";
    }

}