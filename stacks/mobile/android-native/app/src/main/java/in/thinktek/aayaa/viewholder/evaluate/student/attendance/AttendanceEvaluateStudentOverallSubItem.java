package in.thinktek.aayaa.viewholder.evaluate.student.attendance;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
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

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateStudentOverallSubItem extends AttendanceEvaluateStudentOverallAbstractModelItem<AttendanceEvaluateStudentOverallSubItem.ChildViewHolder>
        implements ISectionable<AttendanceEvaluateStudentOverallSubItem.ChildViewHolder, IHeader>,  IFilterable<String> {

    public static final String TAG = AttendanceEvaluateStudentOverallSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AttendanceEvaluateStudentOverallSubItem(String id) {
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
        return R.layout.list_item_attendance_evaluate_student_overall;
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
                holder.cardViewAttendance.setVisibility(getRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.cardViewAttendance.getVisibility() == View.VISIBLE) {
                final ChildViewHolder childViewHolder = holder;

                holder.cardViewAttendance.setCardBackgroundColor(ContextCompat.getColor(
                        holder.cardViewAttendance.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewAttendance.setRadius(holder.cardViewAttendance.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewAttendance.setCardElevation(holder.cardViewAttendance.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewAttendance.setUseCompatPadding(false);

                holder.fitChartStudent.setMinValue(0f);
                holder.fitChartStudent.setMaxValue(100f);

                holder.fitChartDivision.setMinValue(0f);
                holder.fitChartDivision.setMaxValue(100f);

                holder.fitChartClass.setMinValue(0f);
                holder.fitChartClass.setMaxValue(100f);

                holder.fitChartSchool.setMinValue(0f);
                holder.fitChartSchool.setMaxValue(100f);

                holder.textViewChartStudent.setText(getStudentFirstName()+" - "+String.valueOf(getTotalOverallStudentAttendancePercentage())+" %");
                holder.textViewChartStudent.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewChartStudent.setTextColor(ContextCompat.getColor(holder.textViewChartStudent.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.textViewChartDivision.setText("Division - "+String.valueOf(getTotalOverallDivisionAttendancePercentage())+" %");
                holder.textViewChartDivision.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewChartDivision.setTextColor(ContextCompat.getColor(holder.textViewChartDivision.getContext(),
                        ColorProvider.ColorPrimary("Teacher")));

                holder.textViewChartClass.setText("Class - "+String.valueOf(getTotalOverallClassAttendancePercentage())+" %");
                holder.textViewChartClass.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewChartClass.setTextColor(ContextCompat.getColor(holder.textViewChartClass.getContext(),
                        ColorProvider.ColorPrimary("SchoolAdmin")));

                holder.textViewChartSchool.setText("School - "+String.valueOf(getTotalOverallSchoolAttendancePercentage())+" %");
                holder.textViewChartSchool.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewChartSchool.setTextColor(ContextCompat.getColor(holder.textViewChartSchool.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewTitle.setText("Overall attendance average of "+getStudentFirstName()+
                        " is "+String.valueOf(getTotalOverallStudentAttendancePercentage())+" %");
                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewTotal.setText("Total number of school days - "+String.valueOf(getTotalOverall())+
                        "\nTotal number of school days attended by "+getStudentFirstName()+" - "+String.valueOf(getTotalOverallStudentAttendance())+
                        "\nNumber of days absent - "+String.valueOf(getTotalOverall()- getTotalOverallStudentAttendance()));
                holder.textViewTotal.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTotal.setTextColor(ContextCompat.getColor(holder.textViewTotal.getContext(),
                        ColorProvider.ColorPrimaryText()));
                
                setChartValues(holder.frameLayoutChart.getContext(),
                        holder.fitChartStudent,
                        holder.fitChartDivision,
                        holder.fitChartClass,
                        holder.fitChartSchool);

                holder.frameLayoutChart.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        setChartValues(childViewHolder.frameLayoutChart.getContext(),
                                childViewHolder.fitChartStudent,
                                childViewHolder.fitChartDivision,
                                childViewHolder.fitChartClass,
                                childViewHolder.fitChartSchool);
                    }
                });
            }

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void setChartValues(Context context, 
                                FitChart fitChartStudent,
                                FitChart fitChartDivision, 
                                FitChart fitChartClass, 
                                FitChart fitChartSchool) {
        Resources resources = context.getResources();
        
        Collection<FitChartValue> valueStudent = new ArrayList<>(); // Student
        valueStudent.add(new FitChartValue((float) getTotalOverallStudentAttendancePercentage(),
                resources.getColor(ColorProvider.ColorPrimary(getStudentUserSubAccountType()))));
        fitChartStudent.setValues(valueStudent);

        Collection<FitChartValue> valueDivision = new ArrayList<>(); // Division
        valueDivision.add(new FitChartValue((float) getTotalOverallDivisionAttendancePercentage(),
                resources.getColor(ColorProvider.ColorPrimary("Teacher"))));
        fitChartDivision.setValues(valueDivision);

        Collection<FitChartValue> valueClass = new ArrayList<>(); // Class
        valueClass.add(new FitChartValue((float) getTotalOverallClassAttendancePercentage(),
                resources.getColor(ColorProvider.ColorPrimary("SchoolAdmin"))));
        fitChartClass.setValues(valueClass);

        Collection<FitChartValue> valueSchool = new ArrayList<>(); // School
        valueSchool.add(new FitChartValue((float) getTotalOverallSchoolAttendancePercentage(),
                resources.getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        fitChartSchool.setValues(valueSchool);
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

        private CardView cardViewAttendance;

        private FrameLayout frameLayoutChart;
        private FitChart fitChartStudent;
        private FitChart fitChartDivision;
        private FitChart fitChartClass;
        private FitChart fitChartSchool;

        private TextView textViewChartStudent;
        private TextView textViewChartDivision;
        private TextView textViewChartClass;
        private TextView textViewChartSchool;

        private TextView textViewTitle;
        private TextView textViewTotal;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewAttendance = view.findViewById(R.id.root_layout);

            this.frameLayoutChart = view.findViewById(R.id.frame_layout_attendance_charts);
            this.fitChartStudent = view.findViewById(R.id.chart_student);
            this.fitChartDivision = view.findViewById(R.id.chart_division);
            this.fitChartClass = view.findViewById(R.id.chart_class);
            this.fitChartSchool = view.findViewById(R.id.chart_school);

            this.textViewChartStudent = view.findViewById(R.id.text_view_chart_student);
            this.textViewChartDivision = view.findViewById(R.id.text_view_chart_division);
            this.textViewChartClass = view.findViewById(R.id.text_view_chart_class);
            this.textViewChartSchool = view.findViewById(R.id.text_view_chart_school);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewTotal = view.findViewById(R.id.text_view_total);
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