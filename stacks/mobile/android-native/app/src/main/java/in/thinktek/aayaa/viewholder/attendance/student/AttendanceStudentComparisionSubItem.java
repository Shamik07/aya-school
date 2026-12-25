package in.thinktek.aayaa.viewholder.attendance.student;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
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
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentComparisionSubItem extends AttendanceStudentComparisionAbstractModelItem<AttendanceStudentComparisionSubItem.ChildViewHolder>
        implements ISectionable<AttendanceStudentComparisionSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AttendanceStudentComparisionSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AttendanceStudentComparisionSubItem(String id) {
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
        return R.layout.list_item_attendance_comparision;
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

        if (getRootLayout() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.cardViewAttendanceOverall.setBackgroundColor(ContextCompat.getColor(
                    holder.cardViewAttendanceOverall.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewAttendanceVsDivision.setBackgroundColor(ContextCompat.getColor(
                    holder.cardViewAttendanceVsDivision.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewAttendanceVsClass.setBackgroundColor(ContextCompat.getColor(
                    holder.cardViewAttendanceVsClass.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewAttendanceTotalNumberOfDaysTag.setText("Total number of days - ");
            holder.textViewAttendanceTotalNumberOfDaysTag.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceTotalNumberOfDaysTag.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceTotalNumberOfDaysTag.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewAttendanceTotalNumberOfDays.setText(String.valueOf(getTotalNumberOfDays()));
            holder.textViewAttendanceTotalNumberOfDays.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceTotalNumberOfDays.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceTotalNumberOfDays.getContext(), R.color.ColorWhite));
            holder.textViewAttendanceTotalNumberOfDays.setBackground(ContextCompat.getDrawable(
                    holder.textViewAttendanceTotalNumberOfDays.getContext(),CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewAttendancePresentCountTag.setText(String.valueOf("Present - "));
            holder.textViewAttendancePresentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendancePresentCountTag.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendancePresentCountTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewAttendancePresentCount.setText(String.valueOf(getPresentCount()));
            holder.textViewAttendancePresentCount.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendancePresentCount.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendancePresentCount.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewAttendancePresentCount.setBackground(ContextCompat.getDrawable(
                    holder.textViewAttendancePresentCount.getContext(),R.drawable.circle_attendance_present));

            holder.textViewAttendanceAbsentCountTag.setText(String.valueOf("Absent - "));
            holder.textViewAttendanceAbsentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendanceAbsentCountTag.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceAbsentCountTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewAttendanceAbsentCount.setText(String.valueOf(getAbsentCount()));
            holder.textViewAttendanceAbsentCount.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceAbsentCount.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceAbsentCount.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewAttendanceAbsentCount.setBackground(ContextCompat.getDrawable(
                    holder.textViewAttendanceAbsentCount.getContext(),R.drawable.circle_attendance_absent));

            holder.linearLayoutAttendanceVsDivisionTitle.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutAttendanceVsDivisionTitle.getContext(),
                    ColorProvider.ColorFloatingHeader(USER_SUB_ACCOUNT_TYPE)));
            holder.linearLayoutAttendanceVsClassTitle.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutAttendanceVsClassTitle.getContext(),
                    ColorProvider.ColorFloatingHeader(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewAttendanceVsDivisionTitle.setText(String.valueOf("Division"));
            holder.textViewAttendanceVsDivisionTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsDivisionTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsDivisionTitle.getContext(), R.color.ColorWhite));

            holder.textViewAttendanceVsClassTitle.setText(String.valueOf("Class"));
            holder.textViewAttendanceVsClassTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsClassTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsClassTitle.getContext(), R.color.ColorWhite));

            holder.fitChartAttendanceVsClassHighest.setMinValue(0f);
            holder.fitChartAttendanceVsClassHighest.setMaxValue(100f);
            holder.fitChartAttendanceVsClassAverage.setMinValue(0f);
            holder.fitChartAttendanceVsClassAverage.setMaxValue(100f);
            holder.fitChartAttendanceVsClassUser.setMinValue(0f);
            holder.fitChartAttendanceVsClassUser.setMaxValue(100f);
            holder.fitChartAttendanceVsClassLowest.setMinValue(0f);
            holder.fitChartAttendanceVsClassLowest.setMaxValue(100f);

            holder.fitChartAttendanceVsDivisionHighest.setMinValue(0f);
            holder.fitChartAttendanceVsDivisionHighest.setMaxValue(100f);
            holder.fitChartAttendanceVsDivisionAverage.setMinValue(0f);
            holder.fitChartAttendanceVsDivisionAverage.setMaxValue(100f);
            holder.fitChartAttendanceVsDivisionUser.setMinValue(0f);
            holder.fitChartAttendanceVsDivisionUser.setMaxValue(100f);
            holder.fitChartAttendanceVsDivisionLowest.setMinValue(0f);
            holder.fitChartAttendanceVsDivisionLowest.setMaxValue(100f);

            Collection<FitChartValue> fitChartAttendanceVsDivisionHighestValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsDivisionHighestValue.add(new FitChartValue((float)getDivisionHighest(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsDivisionHighest.getContext(),R.color.colorHighestMarks)));
            holder.fitChartAttendanceVsDivisionHighest.setValues(fitChartAttendanceVsDivisionHighestValue);

            Collection<FitChartValue> fitChartAttendanceVsDivisionAverageValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsDivisionAverageValue.add(new FitChartValue((float)getDivisionAverage(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsDivisionAverage.getContext(),R.color.colorAverageMarks)));
            holder.fitChartAttendanceVsDivisionAverage.setValues(fitChartAttendanceVsDivisionAverageValue);

            Collection<FitChartValue> fitChartAttendanceVsDivisionLowestValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsDivisionLowestValue.add(new FitChartValue((float)getDivisionLower(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsDivisionLowest.getContext(),R.color.colorLowestMarks)));
            holder.fitChartAttendanceVsDivisionLowest.setValues(fitChartAttendanceVsDivisionLowestValue);

            Collection<FitChartValue> fitChartAttendanceVsDivisionUserValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsDivisionUserValue.add(new FitChartValue((float)getDivisionUser(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsDivisionUser.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE))));
            holder.fitChartAttendanceVsDivisionUser.setValues(fitChartAttendanceVsDivisionUserValue);


            Collection<FitChartValue> fitChartAttendanceVsClassHighestValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsClassHighestValue.add(new FitChartValue((float)getClassHighest(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsClassHighest.getContext(),R.color.colorHighestMarks)));
            holder.fitChartAttendanceVsClassHighest.setValues(fitChartAttendanceVsClassHighestValue);

            Collection<FitChartValue> fitChartAttendanceVsClassAverageValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsClassAverageValue.add(new FitChartValue((float)getClassAverage(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsClassAverage.getContext(),R.color.colorAverageMarks)));
            holder.fitChartAttendanceVsClassAverage.setValues(fitChartAttendanceVsClassAverageValue);

            Collection<FitChartValue> fitChartAttendanceVsClassLowestValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsClassLowestValue.add(new FitChartValue((float)getClassLower(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsClassLowest.getContext(),R.color.colorLowestMarks)));
            holder.fitChartAttendanceVsClassLowest.setValues(fitChartAttendanceVsClassLowestValue);

            Collection<FitChartValue> fitChartAttendanceVsClassUserValue = new ArrayList<>();  // Highest in Class
            fitChartAttendanceVsClassUserValue.add(new FitChartValue((float)getClassUser(),
                    ContextCompat.getColor(holder.fitChartAttendanceVsClassUser.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE))));
            holder.fitChartAttendanceVsClassUser.setValues(fitChartAttendanceVsClassUserValue);

            holder.textViewAttendanceVsDivisionUser.setText(String.valueOf(Math.round(getDivisionUser())));
            holder.textViewAttendanceVsDivisionHighest.setText(String.valueOf(Math.round(getDivisionHighest())));
            holder.textViewAttendanceVsDivisionAverage.setText(String.valueOf(Math.round(getDivisionAverage())));
            holder.textViewAttendanceVsDivisionLowest.setText(String.valueOf(Math.round(getDivisionLower())));

            holder.textViewAttendanceVsClassUser.setText(String.valueOf(Math.round(getClassUser())));
            holder.textViewAttendanceVsClassHighest.setText(String.valueOf(Math.round(getClassHighest())));
            holder.textViewAttendanceVsClassAverage.setText(String.valueOf(Math.round(getClassAverage())));
            holder.textViewAttendanceVsClassLowest.setText(String.valueOf(Math.round(getClassLower())));

            holder.textViewAttendanceVsDivisionUser.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsDivisionUser.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsDivisionUser.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewAttendanceVsDivisionHighest.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsDivisionHighest.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsDivisionHighest.getContext(),
                    R.color.colorHighestMarks));
            holder.textViewAttendanceVsDivisionAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsDivisionAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsDivisionAverage.getContext(),
                    R.color.colorAverageMarks));
            holder.textViewAttendanceVsDivisionLowest.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsDivisionLowest.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsDivisionLowest.getContext(),
                    R.color.colorLowestMarks));

            holder.textViewAttendanceVsClassUser.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsClassUser.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsClassUser.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewAttendanceVsClassHighest.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsClassHighest.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsClassHighest.getContext(),
                    R.color.colorHighestMarks));
            holder.textViewAttendanceVsClassAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsClassAverage.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsClassAverage.getContext(),
                    R.color.colorAverageMarks));
            holder.textViewAttendanceVsClassLowest.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendanceVsClassLowest.setTextColor(ContextCompat.getColor(
                    holder.textViewAttendanceVsClassLowest.getContext(),
                    R.color.colorLowestMarks));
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

        private LinearLayout rootLayout;
        private CardView cardViewAttendanceOverall,cardViewAttendanceVsDivision,cardViewAttendanceVsClass;
        private TextView textViewAttendanceTotalNumberOfDaysTag,textViewAttendanceTotalNumberOfDays,textViewAttendancePresentCountTag,
                textViewAttendancePresentCount,textViewAttendanceAbsentCountTag, textViewAttendanceAbsentCount;
        private LinearLayout linearLayoutVsMain,linearLayoutAttendanceVsDivisionTitle,linearLayoutAttendanceVsClassTitle;
        private TextView textViewAttendanceVsDivisionTitle,textViewAttendanceVsClassTitle;
        private FitChart fitChartAttendanceVsDivisionHighest,fitChartAttendanceVsDivisionLowest,fitChartAttendanceVsDivisionAverage,
                fitChartAttendanceVsDivisionUser,fitChartAttendanceVsClassHighest,fitChartAttendanceVsClassLowest,fitChartAttendanceVsClassAverage,
                fitChartAttendanceVsClassUser;
        TextView textViewAttendanceVsDivisionUser,textViewAttendanceVsDivisionHighest,textViewAttendanceVsDivisionAverage,
                textViewAttendanceVsDivisionLowest,textViewAttendanceVsClassUser,textViewAttendanceVsClassHighest,
                textViewAttendanceVsClassAverage,textViewAttendanceVsClassLowest;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_attendance_comparision);

            this.cardViewAttendanceOverall = view.findViewById(R.id.root_layout);
            this.textViewAttendanceTotalNumberOfDaysTag = view.findViewById(R.id.text_view_attendance_total_number_of_days_tag);
            this.textViewAttendanceTotalNumberOfDays = view.findViewById(R.id.text_view_attendance_total_number_of_days);

            this.textViewAttendancePresentCountTag = view.findViewById(R.id.text_view_attendance_present_count_tag);
            this.textViewAttendancePresentCount = view.findViewById(R.id.text_view_attendance_present_count);

            this.textViewAttendanceAbsentCountTag = view.findViewById(R.id.text_view_attendance_absent_count_tag);
            this.textViewAttendanceAbsentCount = view.findViewById(R.id.text_view_attendance_absent_count);

            this.cardViewAttendanceVsDivision = view.findViewById(R.id.card_view_attendance_vs_division);
            this.linearLayoutAttendanceVsDivisionTitle = view.findViewById(R.id.linear_layout_attendance_vs_division_title);
            this.textViewAttendanceVsDivisionTitle = view.findViewById(R.id.text_view_attendance_vs_division_title);
            this.fitChartAttendanceVsDivisionHighest = view.findViewById(R.id.chart_attendance_vs_division_highest);
            this.fitChartAttendanceVsDivisionAverage = view.findViewById(R.id.chart_attendance_vs_division_average);
            this.fitChartAttendanceVsDivisionUser = view.findViewById(R.id.chart_attendance_vs_division_user);
            this.fitChartAttendanceVsDivisionLowest = view.findViewById(R.id.chart_attendance_vs_division_lowest);
            this.textViewAttendanceVsDivisionUser = view.findViewById(R.id.text_view_attendance_vs_division_user);
            this.textViewAttendanceVsDivisionHighest = view.findViewById(R.id.text_view_attendance_vs_division_highest);
            this.textViewAttendanceVsDivisionAverage = view.findViewById(R.id.text_view_attendance_vs_division_average);
            this.textViewAttendanceVsDivisionLowest = view.findViewById(R.id.text_view_attendance_vs_division_lowest);
            
            this.cardViewAttendanceVsClass = view.findViewById(R.id.card_view_attendance_vs_class);
            this.linearLayoutAttendanceVsClassTitle = view.findViewById(R.id.linear_layout_attendance_vs_class_title);
            this.textViewAttendanceVsClassTitle = view.findViewById(R.id.text_view_attendance_vs_class_title);
            this.fitChartAttendanceVsClassHighest = view.findViewById(R.id.chart_attendance_vs_class_highest);
            this.fitChartAttendanceVsClassAverage = view.findViewById(R.id.chart_attendance_vs_class_average);
            this.fitChartAttendanceVsClassUser = view.findViewById(R.id.chart_attendance_vs_class_user);
            this.fitChartAttendanceVsClassLowest = view.findViewById(R.id.chart_attendance_vs_class_lowest);
            this.textViewAttendanceVsClassUser = view.findViewById(R.id.text_view_attendance_vs_class_user);
            this.textViewAttendanceVsClassHighest = view.findViewById(R.id.text_view_attendance_vs_class_highest);
            this.textViewAttendanceVsClassAverage = view.findViewById(R.id.text_view_attendance_vs_class_average);
            this.textViewAttendanceVsClassLowest = view.findViewById(R.id.text_view_attendance_vs_class_lowest);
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