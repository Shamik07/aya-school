package in.thinktek.aayaa.viewholder.examSection.student;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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
import in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewExamPracticeResultStudentActivity;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewExamResultStudentActivity;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewMainExamResultStudentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultsStudentSubItem extends ResultsStudentAbstractModelItem<ResultsStudentSubItem.ChildViewHolder>
        implements ISectionable<ResultsStudentSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ResultsStudentSubItem.class.getSimpleName();

    private IHeader header;

    public ResultsStudentSubItem(String id) {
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
        return R.layout.list_item_main_result_student;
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
            final ChildViewHolder childViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getIsExamMain() > 0) {
                holder.textViewResultTitle.setText(getExamMainTitle());
            } else {
                holder.textViewResultTitle.setText(getExamTitle());
            }

            holder.textViewResultTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewResultTitle.setTextColor(ContextCompat.getColor(holder.textViewResultTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (getIsExamMain() > 0) {
                holder.textViewSubjectName.setVisibility(View.GONE);
                holder.textViewPartOfMainExam.setVisibility(View.GONE);
                holder.textViewNumberOfPapers.setVisibility(View.VISIBLE);

                holder.textViewOverallTag.setText("Overall %");
                holder.textViewOverallTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewOverallTag.setTextColor(ContextCompat.getColor(holder.textViewOverallTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewNumberOfPapers.setText("Number of papers : " + getNumberOfPapers());
                holder.textViewNumberOfPapers.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfPapers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPapers.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewSubjectName.setVisibility(View.VISIBLE);
                holder.textViewNumberOfPapers.setVisibility(View.GONE);

                holder.textViewSubjectName.setText(getSubjectTitle());
                holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewOverallTag.setText("Marks");
                holder.textViewOverallTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewOverallTag.setTextColor(ContextCompat.getColor(holder.textViewOverallTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewPartOfMainExam.setVisibility(View.GONE);
            }


            if (getIsExamMain() > 0) {
                holder.textViewPassingMarks.setText("Passing % - " + Math.round(getExamPassingMarks()) + " %");
                holder.textViewMaximumMarks.setVisibility(View.GONE);
            } else {
                holder.textViewPassingMarks.setText("Passing marks - " + Math.round(getExamPassingMarks()));
                holder.textViewMaximumMarks.setText("Max marks - " + Math.round(getExamMaxScore()));
                holder.textViewMaximumMarks.setVisibility(View.VISIBLE);
            }

            holder.textViewPassingMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPassingMarks.setTextColor(ContextCompat.getColor(holder.textViewPassingMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMaximumMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMaximumMarks.setTextColor(ContextCompat.getColor(holder.textViewMaximumMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewExamDate.setText("Exam date - " + getExamConductedOn());
            holder.textViewExamDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamDate.setTextColor(ContextCompat.getColor(holder.textViewExamDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfStudents.setText("Number of students - " + getNumberOfStudents());
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getResultUploaded() == 0) {
                holder.textViewResultDate.setVisibility(View.GONE);
                holder.textViewTeacherCommentTitle.setVisibility(View.GONE);
                holder.textViewTeacherCommentDescription.setVisibility(View.GONE);
                holder.textViewTeacherCommentTag.setVisibility(View.GONE);
                holder.textViewAllPapersChecked.setVisibility(View.GONE);

                holder.relativeLayoutMainOverall.setVisibility(View.GONE);
                holder.relativeLayoutMainRank.setVisibility(View.GONE);

                holder.textViewOverallTag.setVisibility(View.GONE);
                holder.textViewRankTag.setVisibility(View.GONE);
            } else {
                holder.textViewResultDate.setVisibility(View.VISIBLE);
                holder.textViewTeacherCommentTitle.setVisibility(View.VISIBLE);
                holder.textViewTeacherCommentDescription.setVisibility(View.VISIBLE);
                holder.textViewTeacherCommentTag.setVisibility(View.VISIBLE);
                holder.textViewAllPapersChecked.setVisibility(View.VISIBLE);

                holder.relativeLayoutMainOverall.setVisibility(View.VISIBLE);
                holder.relativeLayoutMainRank.setVisibility(View.VISIBLE);

                if (getExamResultsUploaded() > 0) {
                    holder.textViewAllPapersChecked.setText("All papers checked have been checked.\nResult is FINAL");
                } else {
                    holder.textViewAllPapersChecked.setText("All papers checked have not been checked.\nResult is NOT FINAL");
                }

                holder.textViewAllPapersChecked.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAllPapersChecked.setTextColor(ContextCompat.getColor(holder.textViewAllPapersChecked.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewResultDate.setText("Result published " + getResultDate());
                holder.textViewResultDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewResultDate.setTextColor(ContextCompat.getColor(holder.textViewResultDate.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewTeacherCommentTag.setText("Teacher's comment");
                holder.textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTag.getContext(), ColorProvider.ColorSecondaryText()));

                if (getTeacherHasCommented() > 0) {
                    holder.textViewTeacherCommentTitle.setVisibility(View.VISIBLE);
                    holder.textViewTeacherCommentTitle.setText(getTeacherName() + " - " + getTeacherCommentTitle());
                    holder.textViewTeacherCommentTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTeacherCommentTitle.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTitle.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewTeacherCommentDescription.setVisibility(View.GONE);
                    holder.textViewTeacherCommentDescription.setText(getTeacherComment());
                    holder.textViewTeacherCommentDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTeacherCommentDescription.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentDescription.getContext(),
                            ColorProvider.ColorSecondaryText()));
                } else {
                    holder.textViewTeacherCommentTitle.setVisibility(View.VISIBLE);
                    holder.textViewTeacherCommentTitle.setText("Teacher hasn't commented yet.");
                    holder.textViewTeacherCommentTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTeacherCommentTitle.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTitle.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewTeacherCommentDescription.setVisibility(View.GONE);

                }

                holder.relativeLayoutInnerTextViewOverall.setVisibility(View.VISIBLE);
                holder.textViewAbbOverall.setVisibility(View.VISIBLE);

                if (getIsExamMain() > 0) {
                    holder.textViewAbbOverall.setText(String.valueOf(getObtainedScore()));
                } else {
                    holder.textViewAbbOverall.setText(String.valueOf(Math.round(getObtainedScore())));
                }

                holder.textViewAbbOverall.setTypeface(mTypefaceHeading);
                holder.textViewAbbOverall.setTextColor(ContextCompat.getColor(
                        holder.textViewAbbOverall.getContext(), R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewOverall.setBackground(
                        ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewOverall.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbOverall.setBackground(
                        ContextCompat.getDrawable(holder.textViewAbbOverall.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewRankTag.setText("Rank");
                holder.textViewRankTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewRankTag.setTextColor(ContextCompat.getColor(holder.textViewRankTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.relativeLayoutInnerTextViewRank.setVisibility(View.VISIBLE);
                holder.textViewUserAbbRank.setVisibility(View.VISIBLE);

                holder.textViewUserAbbRank.setText(getRank());
                holder.textViewUserAbbRank.setTypeface(mTypefaceHeading);
                holder.textViewUserAbbRank.setTextColor(ContextCompat.getColor(holder.textViewUserAbbRank.getContext(), R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewRank.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRank.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbbRank.setBackground(ContextCompat.getDrawable(holder.textViewUserAbbRank.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getExamResultsUploaded() > 0) {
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

                if (getIsExamMain() > 0) {
                    holder.textViewHighestName.setText("Highest - " + String.valueOf(getExamHighestScore()) + " %");
                    holder.textViewAverageName.setText("Average - " + String.valueOf(getExamAverageScore()) + " %");
                    holder.textViewStudentName.setText("Student - " + String.valueOf(getObtainedScore()) + " %");
                    holder.textViewLowestName.setText("Lowest - " + String.valueOf(getExamLowestScore()) + " %");

                    holder.textViewHighest.setText("Highest - " + String.valueOf(getExamHighestScore()) + " %");
                    holder.textViewAverage.setText("Average - " + String.valueOf(getExamAverageScore()) + " %");
                    holder.textViewStudent.setText("Student - " + String.valueOf(getObtainedScore()) + " %");
                    holder.textViewLowest.setText("Lowest - " + String.valueOf(getExamLowestScore()) + " %");
                } else {
                    holder.textViewHighestName.setText("Highest - " + String.valueOf(Math.round(getExamHighestScore())));
                    holder.textViewAverageName.setText("Average - " + String.valueOf(Math.round(getExamAverageScore())));
                    holder.textViewStudentName.setText("Student - " + String.valueOf(Math.round(getObtainedScore())));
                    holder.textViewLowestName.setText("Lowest - " + String.valueOf(Math.round(getExamLowestScore())));

                    holder.textViewHighest.setText("Highest - " + String.valueOf(Math.round(getExamHighestScore())));
                    holder.textViewAverage.setText("Average - " + String.valueOf(Math.round(getExamAverageScore())));
                    holder.textViewStudent.setText("Student - " + String.valueOf(Math.round(getObtainedScore())));
                    holder.textViewLowest.setText("Lowest - " + String.valueOf(Math.round(getExamLowestScore())));
                }

                holder.textViewHighestName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHighestName.setTextColor(ContextCompat.getColor(holder.textViewHighestName.getContext(),
                        R.color.colorHighestMarks));

                holder.textViewAverageName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAverageName.setTextColor(ContextCompat.getColor(holder.textViewAverageName.getContext(),
                        R.color.colorAverageMarks));

                holder.textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                        R.color.StudentMaleColorPrimary));

                holder.textViewLowestName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLowestName.setTextColor(ContextCompat.getColor(holder.textViewLowestName.getContext(),
                        R.color.colorLowestMarks));

                holder.textViewLowest.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLowest.setTextColor(ContextCompat.getColor(holder.textViewLowest.getContext(),
                        R.color.colorLowestMarks));

                holder.textViewHighest.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHighest.setTextColor(ContextCompat.getColor(holder.textViewHighest.getContext(),
                        R.color.colorHighestMarks));

                holder.textViewAverage.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAverage.setTextColor(ContextCompat.getColor(holder.textViewAverage.getContext(),
                        R.color.colorAverageMarks));

                holder.textViewStudent.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewStudent.setTextColor(ContextCompat.getColor(holder.textViewStudent.getContext(),
                        R.color.StudentMaleColorPrimary));

            } else {
                holder.relativeLayoutResultCharts.setVisibility(View.GONE);
                holder.linearLayoutResultToppers.setVisibility(View.GONE);
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getExamMainTitle() != null && getExamMainTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewResultTitle, getExamMainTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getExamTitle() != null && getExamTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewResultTitle, getExamTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        if (getResultUploaded() > 0) {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getIsPracticeExam() > 0) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamPracticeResultStudentActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getSubjectTitle() + " conducted on " + getExamConductedOn());
                        launchNewIntent.putExtra("exam_practice_result_id", getExamResultId());
                        launchNewIntent.putExtra("can_edit", 0);
                        view.getContext().startActivity(launchNewIntent);
                    } else if (getIsExamMain() > 0) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewMainExamResultStudentActivity.class);
                        launchNewIntent.putExtra("activity_title", getExamMainTitle());
                        launchNewIntent.putExtra("exam_main_result_id", getExamResultId());
                        launchNewIntent.putExtra("can_edit", 0);
                        view.getContext().startActivity(launchNewIntent);
                    } else {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getExamTitle());
                        launchNewIntent.putExtra("exam_result_id", getExamResultId());
                        launchNewIntent.putExtra("can_edit", 0);
                        view.getContext().startActivity(launchNewIntent);
                    }
                }
            });
        }
    }

    private void setValues(FitChart fitChartFirst, FitChart fitChartSecond,
                           FitChart fitChartThird, FitChart fitChartAverage) {

        float examMaximumMarks = (float) getExamMaxScore();

        float highestRanker = (float) getExamHighestScore() / examMaximumMarks;
        float averageRanker = (float) getExamAverageScore() / examMaximumMarks;
        float studentRanker = (float) getObtainedScore() / examMaximumMarks;
        float lowestRanker = (float) getExamLowestScore() / examMaximumMarks;

        Collection<FitChartValue> valueA = new ArrayList<>();
        float highestRankerPercentage = (float) Math.round(highestRanker * 100);
        valueA.add(new FitChartValue(highestRankerPercentage, ContextCompat.getColor(fitChartFirst.getContext(),
                R.color.colorHighestMarks)));
        fitChartFirst.setValues(valueA);

        Collection<FitChartValue> valueB = new ArrayList<>();
        float averageRankerPercentage = (float) Math.round(averageRanker * 100);
        valueB.add(new FitChartValue(averageRankerPercentage, ContextCompat.getColor(fitChartSecond.getContext(),
                R.color.colorAverageMarks)));
        fitChartSecond.setValues(valueB);

        Collection<FitChartValue> valueC = new ArrayList<>();
        float studentRankerPercentage = (float) Math.round(studentRanker * 100);
        valueC.add(new FitChartValue(studentRankerPercentage, ContextCompat.getColor(fitChartThird.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartThird.setValues(valueC);

        Collection<FitChartValue> valueD = new ArrayList<>();
        float lowestRankerPercentage = (float) Math.round(lowestRanker * 100);
        valueD.add(new FitChartValue(lowestRankerPercentage, ContextCompat.getColor(fitChartAverage.getContext(),
                R.color.colorLowestMarks)));
        fitChartAverage.setValues(valueD);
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

        private RelativeLayout relativeLayoutMainOverall, relativeLayoutInnerTextViewOverall, relativeLayoutMainRank, relativeLayoutInnerTextViewRank;
        private TextView textViewAbbOverall, textViewResultTitle, textViewSubjectName, textViewOverallTag, textViewMaximumMarks, textViewExamDate,
                textViewPassingMarks, textViewResultDate, textViewNumberOfStudents, textViewAllPapersChecked, textViewPartOfMainExam,
                textViewNumberOfPapers, textViewUserAbbRank, textViewRankTag;
        private TextView textViewTeacherCommentTag, textViewTeacherCommentTitle, textViewTeacherCommentDescription;
        private CardView cardViewRootLayout;

        private RelativeLayout relativeLayoutResultCharts;
        private FrameLayout frameMain;

        private FitChart fitChartLowest;
        private FitChart fitChartStudent;
        private FitChart fitChartAverage;
        private FitChart fitChartHighest;

        private TextView textViewHighest;
        private TextView textViewAverage;
        private TextView textViewStudent;
        private TextView textViewLowest;

        private LinearLayout linearLayoutResultToppers;
        private TextView textViewHighestName;
        private TextView textViewAverageName;
        private TextView textViewStudentName;
        private TextView textViewLowestName;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutMainOverall = view.findViewById(R.id.relative_layout_main_overall);

            this.relativeLayoutInnerTextViewOverall = view.findViewById(R.id.relative_layout_inner_text_view_overall);
            this.textViewAbbOverall = view.findViewById(R.id.text_view_abb_overall);

            this.textViewResultTitle = view.findViewById(R.id.text_view_result_title);
            this.textViewSubjectName = view.findViewById(R.id.text_view_subject_name);
            this.textViewOverallTag = view.findViewById(R.id.text_view_overall_tag);

            this.textViewPassingMarks = view.findViewById(R.id.text_view_passing_marks);
            this.textViewMaximumMarks = view.findViewById(R.id.text_view_maximum_marks);

            this.textViewExamDate = view.findViewById(R.id.text_view_exam_date);
            this.textViewResultDate = view.findViewById(R.id.text_view_result_date);

            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);
            this.textViewAllPapersChecked = view.findViewById(R.id.text_view_all_papers_checked);

            this.textViewPartOfMainExam = view.findViewById(R.id.text_view_part_of_main_exam);
            this.textViewNumberOfPapers = view.findViewById(R.id.text_view_number_of_papers);

            this.relativeLayoutMainRank = view.findViewById(R.id.relative_layout_main_rank);

            this.textViewRankTag = view.findViewById(R.id.text_view_rank_tag);
            this.relativeLayoutInnerTextViewRank = view.findViewById(R.id.relative_layout_inner_text_view_rank);
            this.textViewUserAbbRank = view.findViewById(R.id.text_view_abb_rank);

            this.textViewTeacherCommentTag = view.findViewById(R.id.text_view_teacher_comment_tag);
            this.textViewTeacherCommentTitle = view.findViewById(R.id.text_view_teacher_comment_title);
            this.textViewTeacherCommentDescription = view.findViewById(R.id.text_view_teacher_comment_description);

            this.relativeLayoutResultCharts = view.findViewById(R.id.relative_layout_result_charts);
            this.frameMain = view.findViewById(R.id.frame_main);

            this.fitChartLowest = view.findViewById(R.id.chart_lowest);
            this.fitChartStudent = view.findViewById(R.id.chart_student);
            this.fitChartAverage = view.findViewById(R.id.chart_average);
            this.fitChartHighest = view.findViewById(R.id.chart_highest);

            this.textViewHighest = view.findViewById(R.id.text_view_highest);
            this.textViewAverage = view.findViewById(R.id.text_view_average);
            this.textViewStudent = view.findViewById(R.id.text_view_student);
            this.textViewLowest = view.findViewById(R.id.text_view_lowest);

            this.linearLayoutResultToppers = view.findViewById(R.id.linear_layout_result_toppers);
            this.textViewHighestName = view.findViewById(R.id.text_view_highest_name);
            this.textViewAverageName = view.findViewById(R.id.text_view_average_name);
            this.textViewStudentName = view.findViewById(R.id.text_view_student_name);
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
        return "ApiStatsSubItem[" + super.toString() + "]";
    }

}