package in.thinktek.aayaa.viewholder.examSection.student;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamPractice;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamsPracticeSubItem extends ExamsPracticeAbstractModelItem<ExamsPracticeSubItem.ChildViewHolder>
        implements ISectionable<ExamsPracticeSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ExamsPracticeSubItem.class.getSimpleName();

    private IHeader header;

    public ExamsPracticeSubItem(String id) {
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
        return R.layout.list_item_exam_practice;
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
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewStartExamDate.setText("Exam date - " + getExamStartDate());
            holder.textViewStartExamDate.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStartExamDate.setTextColor(ContextCompat.getColor(holder.textViewStartExamDate.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewSubjectTitle.setText(getSubjectTitle());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewFrom.setText("From : " + getExamFrom());
            holder.textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFrom.setTextColor(ContextCompat.getColor(holder.textViewFrom.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTo.setText("To : " + getExamTo());
            holder.textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTo.setTextColor(ContextCompat.getColor(holder.textViewTo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewPassingMarks.setText("Passing marks : " + getPassingMarks());
            holder.textViewPassingMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPassingMarks.setTextColor(ContextCompat.getColor(holder.textViewPassingMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMaximumMarks.setText("Max marks : " + getMaxMarks());
            holder.textViewMaximumMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMaximumMarks.setTextColor(ContextCompat.getColor(holder.textViewMaximumMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDuration.setText("Duration - " + getDuration());
            holder.textViewDuration.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDuration.setTextColor(ContextCompat.getColor(holder.textViewDuration.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfChapters.setText("Number of chapters - " + getNumberOfChapters());
            holder.textViewNumberOfChapters.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfChapters.setTextColor(ContextCompat.getColor(holder.textViewNumberOfChapters.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewCreatedBy.setText("Created by - " + getCreatedByUserName()+" from "+getSchoolTitle());
            holder.textViewCreatedBy.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCreatedBy.setTextColor(ContextCompat.getColor(holder.textViewCreatedBy.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getShowExtras() > 0) {
                if(getChaptersAdded() > 0){
                    holder.textViewChaptersAdded.setText("Chapters added - Yes");
                }else{
                    holder.textViewChaptersAdded.setText("Chapters added - No");
                }

                if (getQuestionPaperIsSet() > 0) {
                    holder.textViewQuestionPaperSet.setText("Paper set - Yes");
                }else{
                    holder.textViewQuestionPaperSet.setText("Paper set - No");
                }

                if (getIsPrivate() > 0) {
                    holder.textViewIsPrivate.setText("Is private - Yes");
                }else{
                    holder.textViewIsPrivate.setText("Is private - No");
                }

                holder.textViewQuestionPaperSet.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewQuestionPaperSet.setTextColor(ContextCompat.getColor(
                        holder.textViewQuestionPaperSet.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewChaptersAdded.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewChaptersAdded.setTextColor(ContextCompat.getColor(
                        holder.textViewChaptersAdded.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewIsPrivate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewIsPrivate.setTextColor(ContextCompat.getColor(
                        holder.textViewIsPrivate.getContext(),
                        ColorProvider.ColorSecondaryText()));

            } else {
                holder.textViewQuestionPaperSet.setVisibility(View.GONE);
                holder.textViewChaptersAdded.setVisibility(View.GONE);
                holder.textViewIsPrivate.setVisibility(View.GONE);
            }

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewPicSubject.setVisibility(View.VISIBLE);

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

                holder.relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                holder.textViewUserAbbSubject.setVisibility(View.VISIBLE);

                holder.textViewUserAbbSubject.setText(getSubjectAbb());
                holder.textViewUserAbbSubject.setTypeface(mTypefaceHeading);
                holder.textViewUserAbbSubject.setTextColor(ContextCompat.getColor(holder.textViewUserAbbSubject.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbbSubject.setBackground(ContextCompat.getDrawable(holder.textViewUserAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if(getStudentHasAlreadySignedUpForPracticeExam() > 0){
                holder.buttonStatus.setBackgroundColor(ContextCompat.getColor(
                        holder.buttonStatus.getContext(), R.color.ColorShortlist));
                holder.buttonStatus.setText("Leave");
            }else{
                holder.buttonStatus.setText("Attend");
                holder.buttonStatus.setBackgroundColor(ContextCompat.getColor(
                        holder.buttonStatus.getContext(), R.color.MainColorPrimary));
            }

            int examState = 0;
            if(getIsLive() > 0){
                examState = 1;
            }else if (getIsExpired() > 0){
                examState = 2;
            }else{
                examState = 0;
            }

            switch (examState) {
                case 0: {
                    /* Upcoming */
                    holder.countdownViewStartsInCountdown.setVisibility(View.VISIBLE);
                    holder.relativeLayoutNoOfStudents.setVisibility(View.VISIBLE);
                    holder.buttonStatus.setVisibility(View.VISIBLE);

                    holder.textViewNoOfStudentsTag.setText("No of students");
                    holder.textViewNoOfStudentsTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNoOfStudentsTag.setTextColor(ContextCompat.getColor(holder.textViewNoOfStudentsTag.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewNoOfStudents.setText(getNumberOfStudents());
                    holder.textViewNoOfStudents.setTypeface(mTypefaceHeading);
                    holder.textViewNoOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNoOfStudents.getContext()
                            , R.color.ColorWhite));
                    holder.textViewNoOfStudents.setBackground(ContextCompat.getDrawable(holder.textViewNoOfStudents.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewStartsIn.setText("Starts in : ");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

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
                            finalChildViewHolder.textViewStartsIn.setTextColor(ContextCompat.getColor(
                                    finalChildViewHolder.textViewStartsIn.getContext(),
                                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        }
                    });
                }break;

                case 1: {
                    /* Live */
                    holder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                    holder.relativeLayoutNoOfStudents.setVisibility(View.GONE);
                    holder.buttonStatus.setVisibility(View.GONE);

                    holder.textViewStartsIn.setText("LIVE !");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                }break;

                case 2: {
                    /* Past */
                    holder.countdownViewStartsInCountdown.setVisibility(View.GONE);
                    holder.relativeLayoutNoOfStudents.setVisibility(View.GONE);
                    holder.textViewStartsIn.setVisibility(View.GONE);
                    holder.buttonStatus.setVisibility(View.GONE);
                }break;
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamPractice.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getSubjectTitle()+" exam at "+getExamStartDate());
                launchNewIntent.putExtra("exam_practice_id", getExamPracticeId());
                launchNewIntent.putExtra("can_edit", 0);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectTitle, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSubjectTitle() != null) {
            name = getSubjectTitle();
            Log.v(TAG, "filter called! " + getSubjectTitle().toLowerCase().trim().contains(constraint));
        }
        return (getSubjectTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutCountDownMain;
        private RelativeLayout relativeLayoutMainSubject, relativeLayoutInnerTextViewSubject, relativeLayoutNoOfStudents;
        private TextView textViewUserAbbSubject, textViewSubjectTitle,
                textViewStartsIn, textViewMaximumMarks, textViewStartExamDate,
                textViewPassingMarks, textViewDuration, textViewQuestionPaperSet,
                textViewCreatedBy, textViewFrom, textViewTo, textViewChaptersAdded, textViewNoOfStudentsTag,
                textViewNoOfStudents,textViewNumberOfChapters, textViewIsPrivate;
        private CardView cardViewRootLayout;
        private CircleImageView circleImageViewPicSubject;
        private CountdownView countdownViewStartsInCountdown;
        private Button buttonStatus;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_name);
            this.textViewStartExamDate = view.findViewById(R.id.text_view_exam_date);

            this.relativeLayoutMainSubject = view.findViewById(R.id.relative_layout_main_subject);
            this.circleImageViewPicSubject = view.findViewById(R.id.circle_image_view_subject_pic);
            this.relativeLayoutInnerTextViewSubject = view.findViewById(R.id.relative_layout_inner_text_view_subject);
            this.textViewUserAbbSubject = view.findViewById(R.id.text_view_abb_subject);

            this.linearLayoutCountDownMain = view.findViewById(R.id.linear_layout_count_down_main);
            this.textViewStartsIn = view.findViewById(R.id.text_view_starts_in);
            this.countdownViewStartsInCountdown = view.findViewById(R.id.count_down_view_starts_in_countdown);

            this.textViewFrom = view.findViewById(R.id.text_view_from);
            this.textViewTo = view.findViewById(R.id.text_view_to);

            this.textViewPassingMarks = view.findViewById(R.id.text_view_passing_marks);
            this.textViewMaximumMarks = view.findViewById(R.id.text_view_maximum_marks);

            this.textViewDuration = view.findViewById(R.id.text_view_duration);

            this.textViewCreatedBy = view.findViewById(R.id.text_view_created_by);
            this.textViewNumberOfChapters = view.findViewById(R.id.text_view_number_of_chapters);

            this.textViewChaptersAdded = view.findViewById(R.id.text_view_chapters_added);
            this.textViewQuestionPaperSet = view.findViewById(R.id.text_view_question_paper_set);
            this.textViewIsPrivate = view.findViewById(R.id.text_view_is_private);

            this.relativeLayoutNoOfStudents = view.findViewById(R.id.relative_layout_number_of_students);
            this.textViewNoOfStudentsTag = view.findViewById(R.id.text_view_number_of_students_tag);
            this.textViewNoOfStudents = view.findViewById(R.id.text_view_number_of_students);

            this.buttonStatus = view.findViewById(R.id.button_status);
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
        return "ExamsPracticeSubItem[" + super.toString() + "]";
    }

}