package in.thinktek.aayaa.viewholder.evaluate.student.subject;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.UpdateViewStudentGoalActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentSubjectEvaluationSubItem extends StudentSubjectEvaluationAbstractModelItem<StudentSubjectEvaluationSubItem.ChildViewHolder>
        implements ISectionable<StudentSubjectEvaluationSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = StudentSubjectEvaluationSubItem.class.getSimpleName();

    private IHeader header;

    public StudentSubjectEvaluationSubItem(String id) {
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
        return R.layout.list_item_student_subject_evaluation;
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

            holder.textViewStudentAverage.setText(String.valueOf(getStudentAverage()) + " %");
            holder.textViewStudentAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentAverage.setTextColor(ContextCompat.getColor(holder.textViewStudentAverage.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewDateTag.setVisibility(View.VISIBLE);
            holder.textViewDateTag.setText("Evaluation");
            holder.textViewDateTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateTag.setTextColor(ContextCompat.getColor(holder.textViewStudentAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewEvaluation.setVisibility(View.VISIBLE);
            holder.textViewEvaluation.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewEvaluation.setTextColor(ContextCompat.getColor(holder.textViewEvaluation.getContext(),
                    R.color.ColorWhite));

            switch (getStudentLevel()) {
                case 0: {
                    holder.textViewEvaluation.setText("Low");
                    holder.textViewEvaluation.setBackground(ContextCompat.getDrawable(holder.textViewEvaluation.getContext(),
                            R.drawable.bg_bubble_evaluation_low));
                }
                break;

                case 1: {
                    holder.textViewEvaluation.setText("Below average");
                    holder.textViewEvaluation.setBackground(ContextCompat.getDrawable(holder.textViewEvaluation.getContext(),
                            R.drawable.bg_bubble_evaluation_below_average));
                }
                break;

                case 2: {
                    holder.textViewEvaluation.setText("Average");
                    holder.textViewEvaluation.setBackground(ContextCompat.getDrawable(holder.textViewEvaluation.getContext(),
                            R.drawable.bg_bubble_evaluation_average));
                }
                break;

                case 3: {
                    holder.textViewEvaluation.setText("Above average");
                    holder.textViewEvaluation.setBackground(ContextCompat.getDrawable(holder.textViewEvaluation.getContext(),
                            R.drawable.bg_bubble_evaluation_above_average));
                }
                break;

                case 4: {
                    holder.textViewEvaluation.setText("High");
                    holder.textViewEvaluation.setBackground(ContextCompat.getDrawable(holder.textViewEvaluation.getContext(),
                            R.drawable.bg_bubble_evaluation_high));
                }
                break;

                case 5: {
                    holder.textViewEvaluation.setText("Exceptional");
                    holder.textViewEvaluation.setBackground(ContextCompat.getDrawable(holder.textViewEvaluation.getContext(),
                            R.drawable.bg_bubble_evaluation_exceptional));
                }
                break;
            }

            if(getGoalsSet() > 0){
                holder.textViewGoalSetTag.setVisibility(View.GONE);
                holder.linearLayoutGoals.setVisibility(View.VISIBLE);

                holder.textViewGoalTag.setText("Goal");
                holder.textViewGoalTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewGoalTag.setTextColor(ContextCompat.getColor(
                        holder.textViewGoalTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewPredictedTag.setText("Predicted");
                holder.textViewPredictedTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPredictedTag.setTextColor(ContextCompat.getColor(
                        holder.textViewPredictedTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewGoal.setText(String.valueOf(getTarget()));
                holder.textViewGoal.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewGoal.setTextColor(ContextCompat.getColor(
                        holder.textViewGoal.getContext(),
                        R.color.GuestColorAccent));

                holder.textViewPredicted.setText(String.valueOf(getPredicted()));
                holder.textViewPredicted.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPredicted.setTextColor(ContextCompat.getColor(
                        holder.textViewPredicted.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewGoalSetTag.setVisibility(View.VISIBLE);
                holder.linearLayoutGoals.setVisibility(View.GONE);

                holder.textViewGoalSetTag.setText("Goal has not been set for this subject.\nPlease click here to set goal.");
                holder.textViewGoalSetTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewGoalSetTag.setTextColor(ContextCompat.getColor(
                        holder.textViewGoalSetTag.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }

            if(getStudentGoalId() > 0){
                holder.linearLayoutGoalsMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "itemView student_goal_id " + String.valueOf(getStudentGoalId()));
                        Intent launchNewIntent = new Intent(view.getContext(),
                                UpdateViewStudentGoalActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("student_goal_id", getStudentGoalId());
                        launchNewIntent.putExtra("activity_title", getSubjectTitle());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }else{
                holder.textViewGoalSetTag.setVisibility(View.VISIBLE);
                holder.textViewGoalSetTag.setText("Something went wrong while fetching your goals.\nPlease refresh.");
                holder.textViewGoalSetTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewGoalSetTag.setTextColor(ContextCompat.getColor(
                        holder.textViewGoalSetTag.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }

            holder.linearLayoutDivision.setVisibility(View.VISIBLE);
            holder.linearLayoutAcrossDivisionRow.setVisibility(View.VISIBLE);

            holder.textViewAcrossDivisionTag.setText("Across division");
            holder.textViewAcrossDivisionTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAcrossDivisionTag.setTextColor(ContextCompat.getColor(holder.textViewAcrossDivisionTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            switch (getStudentLevel()) {
                case 0: {
                    holder.textViewAcrossDivisionEvaluationWords.setText(getStudentFirstName() + " is part of "
                            + String.valueOf(getDivisionLowPercentage()) + " %\nof students in division\nwho are evaluated as \n\nlow");
                }
                break;

                case 1: {
                    holder.textViewAcrossDivisionEvaluationWords.setText(getStudentFirstName() + " is part of "
                            + String.valueOf(getDivisionBelowAveragePercentage()) + " %\nof students in division\nwho are evaluated as \n\nbelow average");
                }
                break;

                case 2: {
                    holder.textViewAcrossDivisionEvaluationWords.setText(getStudentFirstName() + " is part of "
                            + String.valueOf(getDivisionAveragePercentage()) + " %\nof students in division\nwho are evaluated as \n\naverage");
                }
                break;

                case 3: {
                    holder.textViewAcrossDivisionEvaluationWords.setText(getStudentFirstName() + " is part of "
                            + String.valueOf(getDivisionAboveAveragePercentage()) + " %\nof students in division\nwho are evaluated as \n\nabove average");
                }
                break;

                case 4: {
                    holder.textViewAcrossDivisionEvaluationWords.setText(getStudentFirstName() + " is part of "
                            + String.valueOf(getDivisionHighPercentage()) + " %\nof students in division\nwho are evaluated as \n\nhigh");
                }
                break;

                case 5: {
                    holder.textViewAcrossDivisionEvaluationWords.setText(getStudentFirstName() + " is part of "
                            + String.valueOf(getDivisionExceptionalPercentage()) + " %\nof students in division\nwho are evaluated as \n\nexceptional");
                }
                break;
            }
            holder.textViewAcrossDivisionEvaluationWords.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAcrossDivisionEvaluationWords.setTextColor(ContextCompat.getColor(
                    holder.textViewAcrossDivisionEvaluationWords.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossDivisionExceptional.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossDivisionExceptionalTag.setText("Exceptional -");
            holder.textViewNumberOfStudentsAcrossDivisionExceptionalTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossDivisionExceptionalTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionExceptionalTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossDivisionExceptional.setText(String.valueOf(getDivisionExceptionalPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossDivisionExceptional.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossDivisionExceptional.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionExceptional.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossDivisionHigh.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossDivisionHighTag.setText("High -");
            holder.textViewNumberOfStudentsAcrossDivisionHighTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossDivisionHighTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionHighTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossDivisionHigh.setText(String.valueOf(getDivisionHighPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossDivisionHigh.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossDivisionHigh.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionHigh.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossDivisionAboveAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossDivisionAboveAverageTag.setText("Above average -");
            holder.textViewNumberOfStudentsAcrossDivisionAboveAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossDivisionAboveAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionAboveAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossDivisionAboveAverage.setText(String.valueOf(getDivisionAboveAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossDivisionAboveAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossDivisionAboveAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionAboveAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossDivisionAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossDivisionAverageTag.setText("Average -");
            holder.textViewNumberOfStudentsAcrossDivisionAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossDivisionAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossDivisionAverage.setText(String.valueOf(getDivisionAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossDivisionAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossDivisionAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossDivisionBelowAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossDivisionBelowAverageTag.setText("Below average -");
            holder.textViewNumberOfStudentsAcrossDivisionBelowAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossDivisionBelowAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionBelowAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossDivisionBelowAverage.setText(String.valueOf(getDivisionBelowAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossDivisionBelowAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossDivisionBelowAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionBelowAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossDivisionLow.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossDivisionLowTag.setText("Low -");
            holder.textViewNumberOfStudentsAcrossDivisionLowTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossDivisionLowTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionLowTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossDivisionLow.setText(String.valueOf(getDivisionLowPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossDivisionLow.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossDivisionLow.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossDivisionLow.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialAcrossDivision.setMinValue(0f);
            holder.chartDialAcrossDivision.setMaxValue(100f);
            holder.chartDialAcrossDivision.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartDivision(childViewHolder.chartDialAcrossDivision, childViewHolder);
                }
            });


            holder.linearLayoutClass.setVisibility(View.VISIBLE);
            holder.linearLayoutAcrossClassRow.setVisibility(View.VISIBLE);

            holder.textViewAcrossClassTag.setText("Across class");
            holder.textViewAcrossClassTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAcrossClassTag.setTextColor(ContextCompat.getColor(holder.textViewAcrossClassTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            switch (getStudentLevel()) {
                case 0: {
                    holder.textViewAcrossClassEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getClassLowPercentage()) + " %\nof students in class\nwho are evaluated as \n\nlow");
                }
                break;

                case 1: {
                    holder.textViewAcrossClassEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getClassBelowAveragePercentage()) + " %\nof students in class\nwho are evaluated as \n\nbelow average");
                }
                break;

                case 2: {
                    holder.textViewAcrossClassEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getClassAveragePercentage()) + " %\nof students in class\nwho are evaluated as \n\naverage");
                }
                break;

                case 3: {
                    holder.textViewAcrossClassEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getClassAboveAveragePercentage()) + " %\nof students in class\nwho are evaluated as \n\nabove average");
                }
                break;

                case 4: {
                    holder.textViewAcrossClassEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getClassHighPercentage()) + " %\nof students in class\nwho are evaluated as \n\nhigh");
                }
                break;

                case 5: {
                    holder.textViewAcrossClassEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getClassExceptionalPercentage()) + " %\nof students in class\nwho are evaluated as \n\nexceptional");
                }
                break;
            }
            holder.textViewAcrossClassEvaluationWords.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAcrossClassEvaluationWords.setTextColor(ContextCompat.getColor(
                    holder.textViewAcrossClassEvaluationWords.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossClassExceptional.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossClassExceptionalTag.setText("Exceptional -");
            holder.textViewNumberOfStudentsAcrossClassExceptionalTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossClassExceptionalTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassExceptionalTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossClassExceptional.setText(String.valueOf(getClassExceptionalPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossClassExceptional.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossClassExceptional.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassExceptional.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossClassHigh.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossClassHighTag.setText("High -");
            holder.textViewNumberOfStudentsAcrossClassHighTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossClassHighTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassHighTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossClassHigh.setText(String.valueOf(getClassHighPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossClassHigh.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossClassHigh.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassHigh.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossClassAboveAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossClassAboveAverageTag.setText("Above average -");
            holder.textViewNumberOfStudentsAcrossClassAboveAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossClassAboveAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassAboveAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossClassAboveAverage.setText(String.valueOf(getClassAboveAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossClassAboveAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossClassAboveAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassAboveAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossClassAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossClassAverageTag.setText("Average -");
            holder.textViewNumberOfStudentsAcrossClassAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossClassAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossClassAverage.setText(String.valueOf(getClassAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossClassAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossClassAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossClassBelowAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossClassBelowAverageTag.setText("Below average -");
            holder.textViewNumberOfStudentsAcrossClassBelowAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossClassBelowAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassBelowAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossClassBelowAverage.setText(String.valueOf(getClassBelowAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossClassBelowAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossClassBelowAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassBelowAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossClassLow.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossClassLowTag.setText("Low -");
            holder.textViewNumberOfStudentsAcrossClassLowTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossClassLowTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassLowTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossClassLow.setText(String.valueOf(getClassLowPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossClassLow.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossClassLow.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossClassLow.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialAcrossClass.setMinValue(0f);
            holder.chartDialAcrossClass.setMaxValue(100f);
            holder.chartDialAcrossClass.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartClass(childViewHolder.chartDialAcrossClass, childViewHolder);
                }
            });


            holder.linearLayoutAya.setVisibility(View.VISIBLE);
            holder.linearLayoutAcrossAyaRow.setVisibility(View.VISIBLE);

            holder.textViewAcrossAyaTag.setText("Across aya");
            holder.textViewAcrossAyaTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAcrossAyaTag.setTextColor(ContextCompat.getColor(holder.textViewAcrossAyaTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            switch (getStudentLevel()) {
                case 0: {
                    holder.textViewAcrossAyaEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getAyaLowPercentage()) + " %\nof students in aya\nwho are evaluated as \n\nlow");
                }
                break;

                case 1: {
                    holder.textViewAcrossAyaEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getAyaBelowAveragePercentage()) + " %\nof students in aya\nwho are evaluated as \n\nbelow average");
                }
                break;

                case 2: {
                    holder.textViewAcrossAyaEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getAyaAveragePercentage()) + " %\nof students in aya\nwho are evaluated as \n\naverage");
                }
                break;

                case 3: {
                    holder.textViewAcrossAyaEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getAyaAboveAveragePercentage()) + " %\nof students in aya\nwho are evaluated as \n\nabove average");
                }
                break;

                case 4: {
                    holder.textViewAcrossAyaEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getAyaHighPercentage()) + " %\nof students in aya\nwho are evaluated as \n\nhigh");
                }
                break;

                case 5: {
                    holder.textViewAcrossAyaEvaluationWords.setText(getStudentFirstName() + " is\npart of "
                            + String.valueOf(getAyaExceptionalPercentage()) + " %\nof students in aya\nwho are evaluated as \n\nexceptional");
                }
                break;
            }
            holder.textViewAcrossAyaEvaluationWords.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAcrossAyaEvaluationWords.setTextColor(ContextCompat.getColor(
                    holder.textViewAcrossAyaEvaluationWords.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossAyaExceptional.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossAyaExceptionalTag.setText("Exceptional -");
            holder.textViewNumberOfStudentsAcrossAyaExceptionalTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossAyaExceptionalTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaExceptionalTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossAyaExceptional.setText(String.valueOf(getAyaExceptionalPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossAyaExceptional.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossAyaExceptional.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaExceptional.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossAyaHigh.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossAyaHighTag.setText("High -");
            holder.textViewNumberOfStudentsAcrossAyaHighTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossAyaHighTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaHighTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossAyaHigh.setText(String.valueOf(getAyaHighPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossAyaHigh.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossAyaHigh.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaHigh.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossAyaAboveAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossAyaAboveAverageTag.setText("Above average -");
            holder.textViewNumberOfStudentsAcrossAyaAboveAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossAyaAboveAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaAboveAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossAyaAboveAverage.setText(String.valueOf(getAyaAboveAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossAyaAboveAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossAyaAboveAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaAboveAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossAyaAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossAyaAverageTag.setText("Average -");
            holder.textViewNumberOfStudentsAcrossAyaAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossAyaAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossAyaAverage.setText(String.valueOf(getAyaAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossAyaAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossAyaAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossAyaBelowAverage.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossAyaBelowAverageTag.setText("Below average -");
            holder.textViewNumberOfStudentsAcrossAyaBelowAverageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossAyaBelowAverageTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaBelowAverageTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossAyaBelowAverage.setText(String.valueOf(getAyaBelowAveragePercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossAyaBelowAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossAyaBelowAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaBelowAverage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainAcrossAyaLow.setVisibility(View.VISIBLE);
            holder.textViewNumberOfStudentsAcrossAyaLowTag.setText("Low -");
            holder.textViewNumberOfStudentsAcrossAyaLowTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudentsAcrossAyaLowTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaLowTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfStudentsAcrossAyaLow.setText(String.valueOf(getAyaLowPercentage()) + " %");
            holder.textViewNumberOfStudentsAcrossAyaLow.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudentsAcrossAyaLow.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudentsAcrossAyaLow.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialAcrossAya.setMinValue(0f);
            holder.chartDialAcrossAya.setMaxValue(100f);
            holder.chartDialAcrossAya.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartAya(childViewHolder.chartDialAcrossAya, childViewHolder);
                }
            });

            performChartDivision(holder.chartDialAcrossDivision, holder);
            performChartClass(holder.chartDialAcrossClass, holder);
            performChartAya(holder.chartDialAcrossAya, holder);
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void performChartDivision(View view, ChildViewHolder holder) {
        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue((float) getDivisionExceptionalPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachExceptional)));

        fitChartValues.add(new FitChartValue((float) getDivisionHighPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachHigh)));

        fitChartValues.add(new FitChartValue((float) getDivisionAboveAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachAboveAverage)));

        fitChartValues.add(new FitChartValue((float) getDivisionAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachAverage)));

        fitChartValues.add(new FitChartValue((float) getDivisionBelowAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachBelowAverage)));

        fitChartValues.add(new FitChartValue((float) getDivisionLowPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachLow)));

        holder.chartDialAcrossDivision.setValues(fitChartValues);
    }

    private void performChartClass(View view, ChildViewHolder holder) {
        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue((float) getClassExceptionalPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachExceptional)));

        fitChartValues.add(new FitChartValue((float) getClassHighPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachHigh)));

        fitChartValues.add(new FitChartValue((float) getClassAboveAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachAboveAverage)));

        fitChartValues.add(new FitChartValue((float) getClassAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachAverage)));

        fitChartValues.add(new FitChartValue((float) getClassBelowAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachBelowAverage)));

        fitChartValues.add(new FitChartValue((float) getClassLowPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachLow)));

        holder.chartDialAcrossClass.setValues(fitChartValues);
    }

    private void performChartAya(View view, ChildViewHolder holder) {
        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue((float) getAyaExceptionalPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachExceptional)));

        fitChartValues.add(new FitChartValue((float) getAyaHighPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachHigh)));

        fitChartValues.add(new FitChartValue((float) getAyaAboveAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachAboveAverage)));

        fitChartValues.add(new FitChartValue((float) getAyaAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachAverage)));

        fitChartValues.add(new FitChartValue((float) getAyaBelowAveragePercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachBelowAverage)));

        fitChartValues.add(new FitChartValue((float) getAyaLowPercentage(), ContextCompat.getColor(view.getContext(),
                R.color.ColorExamCoachLow)));

        holder.chartDialAcrossAya.setValues(fitChartValues);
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

        private CardView cardViewRootLayout;
        private TextView textViewStudentAverage;
        private TextView textViewDateTag;
        private TextView textViewEvaluation;

        private LinearLayout linearLayoutGoalsMain;
        private TextView textViewGoalSetTag;

        private LinearLayout linearLayoutGoals;
        private TextView textViewGoalTag;
        private TextView textViewGoal;
        private TextView textViewPredictedTag;
        private TextView textViewPredicted;

        private LinearLayout linearLayoutDivision;
        private TextView textViewAcrossDivisionTag;
        private FitChart chartDialAcrossDivision;
        private TextView textViewAcrossDivisionEvaluationWords;
        private LinearLayout linearLayoutAcrossDivisionRow;

        private LinearLayout linearLayoutMainAcrossDivisionExceptional;
        private TextView textViewNumberOfStudentsAcrossDivisionExceptionalTag;
        private TextView textViewNumberOfStudentsAcrossDivisionExceptional;

        private LinearLayout linearLayoutMainAcrossDivisionHigh;
        private TextView textViewNumberOfStudentsAcrossDivisionHighTag;
        private TextView textViewNumberOfStudentsAcrossDivisionHigh;

        private LinearLayout linearLayoutMainAcrossDivisionAboveAverage;
        private TextView textViewNumberOfStudentsAcrossDivisionAboveAverageTag;
        private TextView textViewNumberOfStudentsAcrossDivisionAboveAverage;

        private LinearLayout linearLayoutMainAcrossDivisionAverage;
        private TextView textViewNumberOfStudentsAcrossDivisionAverageTag;
        private TextView textViewNumberOfStudentsAcrossDivisionAverage;

        private LinearLayout linearLayoutMainAcrossDivisionBelowAverage;
        private TextView textViewNumberOfStudentsAcrossDivisionBelowAverageTag;
        private TextView textViewNumberOfStudentsAcrossDivisionBelowAverage;

        private LinearLayout linearLayoutMainAcrossDivisionLow;
        private TextView textViewNumberOfStudentsAcrossDivisionLowTag;
        private TextView textViewNumberOfStudentsAcrossDivisionLow;


        private LinearLayout linearLayoutClass;
        private TextView textViewAcrossClassTag;
        private FitChart chartDialAcrossClass;
        private TextView textViewAcrossClassEvaluationWords;
        private LinearLayout linearLayoutAcrossClassRow;

        private LinearLayout linearLayoutMainAcrossClassExceptional;
        private TextView textViewNumberOfStudentsAcrossClassExceptionalTag;
        private TextView textViewNumberOfStudentsAcrossClassExceptional;

        private LinearLayout linearLayoutMainAcrossClassHigh;
        private TextView textViewNumberOfStudentsAcrossClassHighTag;
        private TextView textViewNumberOfStudentsAcrossClassHigh;

        private LinearLayout linearLayoutMainAcrossClassAboveAverage;
        private TextView textViewNumberOfStudentsAcrossClassAboveAverageTag;
        private TextView textViewNumberOfStudentsAcrossClassAboveAverage;

        private LinearLayout linearLayoutMainAcrossClassAverage;
        private TextView textViewNumberOfStudentsAcrossClassAverageTag;
        private TextView textViewNumberOfStudentsAcrossClassAverage;

        private LinearLayout linearLayoutMainAcrossClassBelowAverage;
        private TextView textViewNumberOfStudentsAcrossClassBelowAverageTag;
        private TextView textViewNumberOfStudentsAcrossClassBelowAverage;

        private LinearLayout linearLayoutMainAcrossClassLow;
        private TextView textViewNumberOfStudentsAcrossClassLowTag;
        private TextView textViewNumberOfStudentsAcrossClassLow;


        private LinearLayout linearLayoutAya;
        private TextView textViewAcrossAyaTag;
        private FitChart chartDialAcrossAya;
        private TextView textViewAcrossAyaEvaluationWords;
        private LinearLayout linearLayoutAcrossAyaRow;

        private LinearLayout linearLayoutMainAcrossAyaExceptional;
        private TextView textViewNumberOfStudentsAcrossAyaExceptionalTag;
        private TextView textViewNumberOfStudentsAcrossAyaExceptional;

        private LinearLayout linearLayoutMainAcrossAyaHigh;
        private TextView textViewNumberOfStudentsAcrossAyaHighTag;
        private TextView textViewNumberOfStudentsAcrossAyaHigh;

        private LinearLayout linearLayoutMainAcrossAyaAboveAverage;
        private TextView textViewNumberOfStudentsAcrossAyaAboveAverageTag;
        private TextView textViewNumberOfStudentsAcrossAyaAboveAverage;

        private LinearLayout linearLayoutMainAcrossAyaAverage;
        private TextView textViewNumberOfStudentsAcrossAyaAverageTag;
        private TextView textViewNumberOfStudentsAcrossAyaAverage;

        private LinearLayout linearLayoutMainAcrossAyaBelowAverage;
        private TextView textViewNumberOfStudentsAcrossAyaBelowAverageTag;
        private TextView textViewNumberOfStudentsAcrossAyaBelowAverage;

        private LinearLayout linearLayoutMainAcrossAyaLow;
        private TextView textViewNumberOfStudentsAcrossAyaLowTag;
        private TextView textViewNumberOfStudentsAcrossAyaLow;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewStudentAverage = view.findViewById(R.id.text_view_student_average);
            this.textViewDateTag = view.findViewById(R.id.text_view_evaluation_tag);
            this.textViewEvaluation = view.findViewById(R.id.text_view_evaluation);

            this.linearLayoutGoalsMain = view.findViewById(R.id.linear_layout_goals_main);
            this.textViewGoalSetTag = view.findViewById(R.id.text_view_goals_set_tag);
            this.linearLayoutGoals = view.findViewById(R.id.linear_layout_goals);
            this.textViewGoalTag = view.findViewById(R.id.text_view_goal_tag);
            this.textViewGoal = view.findViewById(R.id.text_view_goal);
            this.textViewPredictedTag = view.findViewById(R.id.text_view_predicted_tag);
            this.textViewPredicted = view.findViewById(R.id.text_view_predicted);

            this.linearLayoutDivision = view.findViewById(R.id.linear_layout_division);
            this.textViewAcrossDivisionTag = view.findViewById(R.id.text_view_across_division_tag);
            this.chartDialAcrossDivision = view.findViewById(R.id.chart_dial_across_division);
            this.textViewAcrossDivisionEvaluationWords = view.findViewById(R.id.text_view_across_division_evaluation_words);
            this.linearLayoutAcrossDivisionRow = view.findViewById(R.id.linear_layout_across_division_row);

            this.linearLayoutMainAcrossDivisionExceptional = view.findViewById(R.id.linear_layout_main_across_division_exceptional);
            this.textViewNumberOfStudentsAcrossDivisionExceptionalTag = view.findViewById(R.id.text_view_number_of_students_across_division_exceptional_tag);
            this.textViewNumberOfStudentsAcrossDivisionExceptional = view.findViewById(R.id.text_view_number_of_students_across_division_exceptional);

            this.linearLayoutMainAcrossDivisionHigh = view.findViewById(R.id.linear_layout_main_across_division_high);
            this.textViewNumberOfStudentsAcrossDivisionHighTag = view.findViewById(R.id.text_view_number_of_students_across_division_high_tag);
            this.textViewNumberOfStudentsAcrossDivisionHigh = view.findViewById(R.id.text_view_number_of_students_across_division_high);

            this.linearLayoutMainAcrossDivisionAboveAverage = view.findViewById(R.id.linear_layout_main_across_division_above_average);
            this.textViewNumberOfStudentsAcrossDivisionAboveAverageTag = view.findViewById(R.id.text_view_number_of_students_across_division_above_average_tag);
            this.textViewNumberOfStudentsAcrossDivisionAboveAverage = view.findViewById(R.id.text_view_number_of_students_across_division_above_average);

            this.linearLayoutMainAcrossDivisionAverage = view.findViewById(R.id.linear_layout_main_across_division_average);
            this.textViewNumberOfStudentsAcrossDivisionAverageTag = view.findViewById(R.id.text_view_number_of_students_across_division_average_tag);
            this.textViewNumberOfStudentsAcrossDivisionAverage = view.findViewById(R.id.text_view_number_of_students_across_division_average);

            this.linearLayoutMainAcrossDivisionBelowAverage = view.findViewById(R.id.linear_layout_main_across_division_below_average);
            this.textViewNumberOfStudentsAcrossDivisionBelowAverageTag = view.findViewById(R.id.text_view_number_of_students_across_division_below_average_tag);
            this.textViewNumberOfStudentsAcrossDivisionBelowAverage = view.findViewById(R.id.text_view_number_of_students_across_division_below_average);

            this.linearLayoutMainAcrossDivisionLow = view.findViewById(R.id.linear_layout_main_across_division_low);
            this.textViewNumberOfStudentsAcrossDivisionLowTag = view.findViewById(R.id.text_view_number_of_students_across_division_low_tag);
            this.textViewNumberOfStudentsAcrossDivisionLow = view.findViewById(R.id.text_view_number_of_students_across_division_low);


            this.linearLayoutClass = view.findViewById(R.id.linear_layout_class);
            this.textViewAcrossClassTag = view.findViewById(R.id.text_view_across_class_tag);
            this.chartDialAcrossClass = view.findViewById(R.id.chart_dial_across_class);
            this.textViewAcrossClassEvaluationWords = view.findViewById(R.id.text_view_across_class_evaluation_words);
            this.linearLayoutAcrossClassRow = view.findViewById(R.id.linear_layout_across_class_row);

            this.linearLayoutMainAcrossClassExceptional = view.findViewById(R.id.linear_layout_main_across_class_exceptional);
            this.textViewNumberOfStudentsAcrossClassExceptionalTag = view.findViewById(R.id.text_view_number_of_students_across_class_exceptional_tag);
            this.textViewNumberOfStudentsAcrossClassExceptional = view.findViewById(R.id.text_view_number_of_students_across_class_exceptional);

            this.linearLayoutMainAcrossClassHigh = view.findViewById(R.id.linear_layout_main_across_class_high);
            this.textViewNumberOfStudentsAcrossClassHighTag = view.findViewById(R.id.text_view_number_of_students_across_class_high_tag);
            this.textViewNumberOfStudentsAcrossClassHigh = view.findViewById(R.id.text_view_number_of_students_across_class_high);

            this.linearLayoutMainAcrossClassAboveAverage = view.findViewById(R.id.linear_layout_main_across_class_above_average);
            this.textViewNumberOfStudentsAcrossClassAboveAverageTag = view.findViewById(R.id.text_view_number_of_students_across_class_above_average_tag);
            this.textViewNumberOfStudentsAcrossClassAboveAverage = view.findViewById(R.id.text_view_number_of_students_across_class_above_average);

            this.linearLayoutMainAcrossClassAverage = view.findViewById(R.id.linear_layout_main_across_class_average);
            this.textViewNumberOfStudentsAcrossClassAverageTag = view.findViewById(R.id.text_view_number_of_students_across_class_average_tag);
            this.textViewNumberOfStudentsAcrossClassAverage = view.findViewById(R.id.text_view_number_of_students_across_class_average);

            this.linearLayoutMainAcrossClassBelowAverage = view.findViewById(R.id.linear_layout_main_across_class_below_average);
            this.textViewNumberOfStudentsAcrossClassBelowAverageTag = view.findViewById(R.id.text_view_number_of_students_across_class_below_average_tag);
            this.textViewNumberOfStudentsAcrossClassBelowAverage = view.findViewById(R.id.text_view_number_of_students_across_class_below_average);

            this.linearLayoutMainAcrossClassLow = view.findViewById(R.id.linear_layout_main_across_class_low);
            this.textViewNumberOfStudentsAcrossClassLowTag = view.findViewById(R.id.text_view_number_of_students_across_class_low_tag);
            this.textViewNumberOfStudentsAcrossClassLow = view.findViewById(R.id.text_view_number_of_students_across_class_low);


            this.linearLayoutAya = view.findViewById(R.id.linear_layout_aya);
            this.textViewAcrossAyaTag = view.findViewById(R.id.text_view_across_aya_tag);
            this.chartDialAcrossAya = view.findViewById(R.id.chart_dial_across_aya);
            this.textViewAcrossAyaEvaluationWords = view.findViewById(R.id.text_view_across_aya_evaluation_words);
            this.linearLayoutAcrossAyaRow = view.findViewById(R.id.linear_layout_across_aya_row);

            this.linearLayoutMainAcrossAyaExceptional = view.findViewById(R.id.linear_layout_main_across_aya_exceptional);
            this.textViewNumberOfStudentsAcrossAyaExceptionalTag = view.findViewById(R.id.text_view_number_of_students_across_aya_exceptional_tag);
            this.textViewNumberOfStudentsAcrossAyaExceptional = view.findViewById(R.id.text_view_number_of_students_across_aya_exceptional);

            this.linearLayoutMainAcrossAyaHigh = view.findViewById(R.id.linear_layout_main_across_aya_high);
            this.textViewNumberOfStudentsAcrossAyaHighTag = view.findViewById(R.id.text_view_number_of_students_across_aya_high_tag);
            this.textViewNumberOfStudentsAcrossAyaHigh = view.findViewById(R.id.text_view_number_of_students_across_aya_high);

            this.linearLayoutMainAcrossAyaAboveAverage = view.findViewById(R.id.linear_layout_main_across_aya_above_average);
            this.textViewNumberOfStudentsAcrossAyaAboveAverageTag = view.findViewById(R.id.text_view_number_of_students_across_aya_above_average_tag);
            this.textViewNumberOfStudentsAcrossAyaAboveAverage = view.findViewById(R.id.text_view_number_of_students_across_aya_above_average);

            this.linearLayoutMainAcrossAyaAverage = view.findViewById(R.id.linear_layout_main_across_aya_average);
            this.textViewNumberOfStudentsAcrossAyaAverageTag = view.findViewById(R.id.text_view_number_of_students_across_aya_average_tag);
            this.textViewNumberOfStudentsAcrossAyaAverage = view.findViewById(R.id.text_view_number_of_students_across_aya_average);

            this.linearLayoutMainAcrossAyaBelowAverage = view.findViewById(R.id.linear_layout_main_across_aya_below_average);
            this.textViewNumberOfStudentsAcrossAyaBelowAverageTag = view.findViewById(R.id.text_view_number_of_students_across_aya_below_average_tag);
            this.textViewNumberOfStudentsAcrossAyaBelowAverage = view.findViewById(R.id.text_view_number_of_students_across_aya_below_average);

            this.linearLayoutMainAcrossAyaLow = view.findViewById(R.id.linear_layout_main_across_aya_low);
            this.textViewNumberOfStudentsAcrossAyaLowTag = view.findViewById(R.id.text_view_number_of_students_across_aya_low_tag);
            this.textViewNumberOfStudentsAcrossAyaLow = view.findViewById(R.id.text_view_number_of_students_across_aya_low);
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
        return "SchoolAdminOverviewSimpleItem[" + super.toString() + "]";
    }

}