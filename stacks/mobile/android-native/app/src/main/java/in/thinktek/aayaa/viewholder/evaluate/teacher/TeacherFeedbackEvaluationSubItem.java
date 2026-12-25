package in.thinktek.aayaa.viewholder.evaluate.teacher;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;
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

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherFeedbackEvaluationSubItem extends TeacherFeedbackEvaluationAbstractModelItem<TeacherFeedbackEvaluationSubItem.ChildViewHolder>
        implements ISectionable<TeacherFeedbackEvaluationSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = TeacherFeedbackEvaluationSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public TeacherFeedbackEvaluationSubItem(String id) {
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
        return R.layout.list_item_teacher_feedback_evaluation;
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
            final ChildViewHolder childViewHolder = holder;

            holder.cardViewRootLayout.setBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getHeaderType().equalsIgnoreCase("subject")) {
                holder.textViewTitle.setVisibility(View.VISIBLE);
                holder.textViewTitle.setText(getSubjectTitle());
                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewTitle.setVisibility(View.GONE);
            }

            if (getHeaderType().equalsIgnoreCase("overall")) {
                holder.textViewObjectName.setVisibility(View.VISIBLE);
                holder.textViewObjectName.setText("Overall");
                holder.textViewObjectName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewObjectName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.circleImageViewPicObject.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewObject.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewObject.setVisibility(View.VISIBLE);
                holder.textViewAbbObject.setVisibility(View.VISIBLE);

                holder.textViewAbbObject.setText("Ova");
                holder.textViewAbbObject.setTypeface(mTypefaceHeading);
                holder.textViewAbbObject.setTextColor(ContextCompat.getColor(holder.textViewAbbObject.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewObject.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewObject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbObject.setBackground(ContextCompat.getDrawable(holder.textViewAbbObject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewObjectName.setVisibility(View.VISIBLE);
                holder.textViewObjectName.setText(getObjectName());
                holder.textViewObjectName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewObjectName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                if (getObjectHasImage() > 0) {
                    holder.circleImageViewPicObject.setVisibility(View.VISIBLE);
                    holder.relativeLayoutOuterCircleImageViewObject.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewObject.setVisibility(View.GONE);
                    holder.textViewAbbObject.setVisibility(View.GONE);

                    String imageLink = getObjectImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicObject);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicObject);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicObject.getContext()).clear(
                                holder.circleImageViewPicObject.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicObject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPicObject.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                    holder.circleImageViewPicObject.setBorderWidth(CIRCLE_STROKE_LARGE);
                } else {
                    holder.circleImageViewPicObject.setVisibility(View.GONE);
                    holder.relativeLayoutOuterCircleImageViewObject.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewObject.setVisibility(View.VISIBLE);
                    holder.textViewAbbObject.setVisibility(View.VISIBLE);

                    holder.textViewAbbObject.setText(getObjectAbb());
                    holder.textViewAbbObject.setTypeface(mTypefaceHeading);
                    holder.textViewAbbObject.setTextColor(ContextCompat.getColor(holder.textViewAbbObject.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewObject.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewObject.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewAbbObject.setBackground(ContextCompat.getDrawable(holder.textViewAbbObject.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
            }

            holder.textViewNumberOfLecturesAttendedTag.setText("Number of lectures votes - ");
            holder.textViewNumberOfLecturesAttendedTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfLecturesAttendedTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfLecturesAttendedTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfLecturesAttended.setText(String.valueOf(getTotalNumberOfLectures()));
            holder.textViewNumberOfLecturesAttended.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfLecturesAttended.setTextColor(ContextCompat.getColor(holder.textViewNumberOfLecturesAttended.getContext(),
                    R.color.ColorWhite));
            holder.textViewNumberOfLecturesAttended.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfLecturesAttended.getContext(),
                    R.drawable.bg_bubble_chat_teacher));

            holder.textViewNumberOfLecturesUnderstoodTag.setText("Number of yes - ");
            holder.textViewNumberOfLecturesUnderstoodTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfLecturesUnderstoodTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfLecturesUnderstoodTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfLecturesUnderstood.setText(String.valueOf(getTotalYesLectures()));
            holder.textViewNumberOfLecturesUnderstood.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfLecturesUnderstood.setTextColor(ContextCompat.getColor(holder.textViewNumberOfLecturesUnderstood.getContext(),
                    R.color.ColorWhite));
            holder.textViewNumberOfLecturesUnderstood.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfLecturesUnderstood.getContext(),
                    R.drawable.bg_bubble_chat_male_student));


            holder.textViewTeacherDoubtsAskedTag.setText("Number of doubts asked - ");
            holder.textViewTeacherDoubtsAskedTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTeacherDoubtsAskedTag.setTextColor(ContextCompat.getColor(holder.textViewTeacherDoubtsAskedTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTeacherDoubtsAsked.setText(String.valueOf(getTotalNumberOfDoubts()));
            holder.textViewTeacherDoubtsAsked.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTeacherDoubtsAsked.setTextColor(ContextCompat.getColor(holder.textViewTeacherDoubtsAsked.getContext(),
                    R.color.ColorWhite));
            holder.textViewTeacherDoubtsAsked.setBackground(ContextCompat.getDrawable(holder.textViewTeacherDoubtsAsked.getContext(),
                    R.drawable.bg_bubble_chat_male_student));

            holder.textViewDivisionDoubtsAskedTag.setText("Number of active doubts - ");
            holder.textViewDivisionDoubtsAskedTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDivisionDoubtsAskedTag.setTextColor(ContextCompat.getColor(holder.textViewDivisionDoubtsAskedTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDivisionDoubtsAsked.setText(String.valueOf(getTotalNumberOfActiveDoubts()));
            holder.textViewDivisionDoubtsAsked.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivisionDoubtsAsked.setTextColor(ContextCompat.getColor(holder.textViewDivisionDoubtsAsked.getContext(),
                    R.color.ColorWhite));
            holder.textViewDivisionDoubtsAsked.setBackground(ContextCompat.getDrawable(holder.textViewDivisionDoubtsAsked.getContext(),
                    R.drawable.bg_bubble_chat_school_admin));

            holder.textViewFeedbackDoubtResult.setText("Students have understood "
                    + String.valueOf(getEvaluationTeacher()) + " % of teacher's lectures");
            holder.textViewFeedbackDoubtResult.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeedbackDoubtResult.setTextColor(ContextCompat.getColor(holder.textViewFeedbackDoubtResult.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.relativeLayoutResultCharts.setVisibility(View.VISIBLE);
            holder.linearLayoutResultToppers.setVisibility(View.VISIBLE);

            holder.fitChartHighest.setMinValue(0f);
            holder.fitChartHighest.setMaxValue(100f);

            holder.fitChartAverage.setMinValue(0f);
            holder.fitChartAverage.setMaxValue(100f);

            holder.fitChartStudent.setMinValue(0f);
            holder.fitChartStudent.setMaxValue(100f);

            holder.fitChartLowest.setMinValue(0f);
            holder.fitChartLowest.setMaxValue(100f);

            setValues(holder.fitChartHighest, holder.fitChartAverage,
                    holder.fitChartStudent, holder.fitChartLowest);

            holder.frameMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "frameMain reached");
                    setValues(childViewHolder.fitChartHighest, childViewHolder.fitChartAverage,
                            childViewHolder.fitChartStudent, childViewHolder.fitChartLowest);
                }
            });

            holder.textViewHighestName.setText("Highest - " + String.valueOf(getEvaluationHighest()));
            holder.textViewHighestName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewHighestName.setTextColor(ContextCompat.getColor(holder.textViewHighestName.getContext(),
                    R.color.colorHighestMarks));

            holder.textViewAverageName.setText("Average - " + String.valueOf(getEvaluationAverage()));
            holder.textViewAverageName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAverageName.setTextColor(ContextCompat.getColor(holder.textViewAverageName.getContext(),
                    R.color.colorAverageMarks));

            holder.textViewTeacherName.setText("Teacher - " + String.valueOf(getEvaluationTeacher()));
            holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                    R.color.TeacherColorPrimary));

            holder.textViewLowestName.setText("Lowest - " + String.valueOf(getEvaluationLowest()));
            holder.textViewLowestName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLowestName.setTextColor(ContextCompat.getColor(holder.textViewLowestName.getContext(),
                    R.color.colorLowestMarks));


            holder.textViewLowest.setText("Lowest - " + String.valueOf(getEvaluationLowest()));
            holder.textViewLowest.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLowest.setTextColor(ContextCompat.getColor(holder.textViewLowest.getContext(),
                    R.color.colorLowestMarks));

            holder.textViewHighest.setText("Highest - " + String.valueOf(getEvaluationHighest()));
            holder.textViewHighest.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewHighest.setTextColor(ContextCompat.getColor(holder.textViewHighest.getContext(),
                    R.color.colorHighestMarks));

            holder.textViewAverage.setText("Average - " + String.valueOf(getEvaluationAverage()));
            holder.textViewAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAverage.setTextColor(ContextCompat.getColor(holder.textViewAverage.getContext(),
                    R.color.colorAverageMarks));

            holder.textViewTeacher.setText("Teacher - " + String.valueOf(getEvaluationTeacher()));
            holder.textViewTeacher.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTeacher.setTextColor(ContextCompat.getColor(holder.textViewTeacher.getContext(),
                    R.color.TeacherColorPrimary));
        }


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void setValues(FitChart fitChartFirst, FitChart fitChartSecond,
                           FitChart fitChartThird, FitChart fitChartAverage) {

        Collection<FitChartValue> valueA = new ArrayList<>();
        float highestRankerPercentage = (float) getEvaluationHighest();
        valueA.add(new FitChartValue(highestRankerPercentage, ContextCompat.getColor(fitChartFirst.getContext(),
                R.color.colorHighestMarks)));
        fitChartFirst.setValues(valueA);

        Collection<FitChartValue> valueB = new ArrayList<>();
        float averageRankerPercentage = (float) getEvaluationAverage();
        valueB.add(new FitChartValue(averageRankerPercentage, ContextCompat.getColor(fitChartSecond.getContext(),
                R.color.colorAverageMarks)));
        fitChartSecond.setValues(valueB);

        Collection<FitChartValue> valueC = new ArrayList<>();
        float studentRankerPercentage = (float) getEvaluationTeacher();
        valueC.add(new FitChartValue(studentRankerPercentage, ContextCompat.getColor(fitChartThird.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartThird.setValues(valueC);

        Collection<FitChartValue> valueD = new ArrayList<>();
        float lowestRankerPercentage = (float) getEvaluationLowest();
        valueD.add(new FitChartValue(lowestRankerPercentage, ContextCompat.getColor(fitChartAverage.getContext(),
                R.color.colorLowestMarks)));
        fitChartAverage.setValues(valueD);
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

        private CardView cardViewRootLayout;
        private TextView textViewTitle;

        private LinearLayout linearLayoutMain;
        private RelativeLayout relativeLayoutImageMainObject;
        private RelativeLayout relativeLayoutOuterCircleImageViewObject;
        private CircleImageView circleImageViewPicObject;
        private RelativeLayout relativeLayoutInnerTextViewObject;
        private TextView textViewAbbObject;
        private TextView textViewObjectName;

        LinearLayout linearLayoutNumberOfLecturesAttended;
        TextView textViewNumberOfLecturesAttendedTag;
        TextView textViewNumberOfLecturesAttended;

        LinearLayout linearLayoutNumberOfLecturesUnderstood;
        TextView textViewNumberOfLecturesUnderstoodTag;
        TextView textViewNumberOfLecturesUnderstood;

        LinearLayout linearLayoutStudentDoubtsAsked;
        TextView textViewTeacherDoubtsAskedTag;
        TextView textViewTeacherDoubtsAsked;

        LinearLayout linearLayoutDivisionDoubtsAsked;
        TextView textViewDivisionDoubtsAskedTag;
        TextView textViewDivisionDoubtsAsked;

        TextView textViewFeedbackDoubtResult;

        private RelativeLayout relativeLayoutResultCharts;
        private FrameLayout frameMain;

        private FitChart fitChartLowest;
        private FitChart fitChartStudent;
        private FitChart fitChartAverage;
        private FitChart fitChartHighest;

        private TextView textViewHighest;
        private TextView textViewAverage;
        private TextView textViewTeacher;
        private TextView textViewLowest;

        private LinearLayout linearLayoutResultToppers;
        private TextView textViewHighestName;
        private TextView textViewAverageName;
        private TextView textViewTeacherName;
        private TextView textViewLowestName;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewTitle = view.findViewById(R.id.text_view_title);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);

            this.relativeLayoutImageMainObject = view.findViewById(R.id.relative_layout_image_main_teacher);
            this.relativeLayoutOuterCircleImageViewObject = view.findViewById(R.id.relative_layout_outer_circle_image_view_teacher);
            this.circleImageViewPicObject = view.findViewById(R.id.circle_image_view_pic_teacher);
            this.relativeLayoutInnerTextViewObject = view.findViewById(R.id.relative_layout_inner_text_view_teacher);
            this.textViewAbbObject = view.findViewById(R.id.text_view_abb_teacher);

            this.textViewObjectName = view.findViewById(R.id.text_view_object_name);

            this.linearLayoutNumberOfLecturesAttended = view.findViewById(R.id.linear_layout_number_of_lectures_attended);
            this.textViewNumberOfLecturesAttendedTag = view.findViewById(R.id.text_view_number_of_lectures_attended_tag);
            this.textViewNumberOfLecturesAttended = view.findViewById(R.id.text_view_number_of_lectures_attended);

            this.linearLayoutNumberOfLecturesUnderstood = view.findViewById(R.id.linear_layout_number_of_lectures_understood);
            this.textViewNumberOfLecturesUnderstoodTag = view.findViewById(R.id.text_view_number_of_lectures_understood_tag);
            this.textViewNumberOfLecturesUnderstood = view.findViewById(R.id.text_view_number_of_lectures_understood);

            this.linearLayoutStudentDoubtsAsked = view.findViewById(R.id.linear_layout_student_doubts_asked);
            this.textViewTeacherDoubtsAskedTag = view.findViewById(R.id.text_view_student_doubts_asked_tag);
            this.textViewTeacherDoubtsAsked = view.findViewById(R.id.text_view_student_doubts_asked);

            this.linearLayoutDivisionDoubtsAsked = view.findViewById(R.id.linear_layout_division_doubts_asked);
            this.textViewDivisionDoubtsAskedTag = view.findViewById(R.id.text_view_division_doubts_asked_tag);
            this.textViewDivisionDoubtsAsked = view.findViewById(R.id.text_view_division_doubts_asked);

            this.textViewFeedbackDoubtResult = view.findViewById(R.id.text_view_feedback_doubt_result);

            this.relativeLayoutResultCharts = view.findViewById(R.id.relative_layout_result_charts);
            this.frameMain = view.findViewById(R.id.frame_main);

            this.fitChartLowest = view.findViewById(R.id.chart_lowest);
            this.fitChartStudent = view.findViewById(R.id.chart_student);
            this.fitChartAverage = view.findViewById(R.id.chart_average);
            this.fitChartHighest = view.findViewById(R.id.chart_highest);

            this.textViewHighest = view.findViewById(R.id.text_view_highest);
            this.textViewAverage = view.findViewById(R.id.text_view_average);
            this.textViewTeacher = view.findViewById(R.id.text_view_student);
            this.textViewLowest = view.findViewById(R.id.text_view_lowest);

            this.linearLayoutResultToppers = view.findViewById(R.id.linear_layout_result_toppers);
            this.textViewHighestName = view.findViewById(R.id.text_view_highest_name);
            this.textViewAverageName = view.findViewById(R.id.text_view_average_name);
            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);
            this.textViewLowestName = view.findViewById(R.id.text_view_lowest_name);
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
        return "FeesPendingSimpleItem[" + super.toString() + "]";
    }

}