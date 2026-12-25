package in.thinktek.aayaa.viewholder.evaluate.student.attendance;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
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

public class AttendanceEvaluateStudentSubjectTeacherSubItem extends AttendanceEvaluateStudentSubjectTeacherAbstractModelItem<AttendanceEvaluateStudentSubjectTeacherSubItem.ChildViewHolder>
        implements ISectionable<AttendanceEvaluateStudentSubjectTeacherSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AttendanceEvaluateStudentSubjectTeacherSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AttendanceEvaluateStudentSubjectTeacherSubItem(String id) {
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
        return R.layout.list_item_attendance_evaluate_student_subject_teacher;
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

            holder.textViewTeacherName.setText(getTeacherName());
            holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                    ColorProvider.ColorAccent(getTeacherUserSubAccountType())));

            if (getTeacherHasImage() > 0) {
                holder.circleImageViewTeacherPic.setVisibility(View.VISIBLE);

                holder.textViewTeacherAbb.setVisibility(View.GONE);
                holder.relativeLayoutOuterTextViewTeacherAbb.setVisibility(View.GONE);

                String imageLink = getTeacherImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewTeacherPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewTeacherPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewTeacherPic.getContext()).clear(
                            holder.circleImageViewTeacherPic.getRootView());
                    holder.circleImageViewTeacherPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewTeacherPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getTeacherUserSubAccountType())));
                holder.circleImageViewTeacherPic.setBorderWidth(CIRCLE_STROKE_LARGE);

            } else {
                holder.circleImageViewTeacherPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewTeacherAbb.setVisibility(View.VISIBLE);
                holder.textViewTeacherAbb.setVisibility(View.VISIBLE);
                holder.textViewTeacherAbb.setText(getTeacherAbb());
                holder.textViewTeacherAbb.setTypeface(AppConstants.mTypefaceHeading);

                holder.relativeLayoutOuterTextViewTeacherAbb.setBackground(
                        ContextCompat.getDrawable(holder.itemView.getContext(),
                                CircleProvider.ColorDark(getTeacherUserSubAccountType())));
                holder.textViewTeacherAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorPrimary(getTeacherUserSubAccountType())));
            }

            holder.fitChartStudent.setMinValue(0f);
            holder.fitChartStudent.setMaxValue(100f);

            holder.fitChartDivision.setMinValue(0f);
            holder.fitChartDivision.setMaxValue(100f);

            holder.fitChartClass.setMinValue(0f);
            holder.fitChartClass.setMaxValue(100f);

            holder.textViewChartStudent.setText(getStudentFirstName()
                    + " - " + String.valueOf(getTotalSubjectStudentAttendancePercentage()) + " %");
            holder.textViewChartStudent.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChartStudent.setTextColor(ContextCompat.getColor(holder.textViewChartStudent.getContext(),
                    ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewChartDivision.setText("Division - "
                    + String.valueOf(getTotalSubjectDivisionAttendancePercentage()) + " %");
            holder.textViewChartDivision.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChartDivision.setTextColor(ContextCompat.getColor(holder.textViewChartDivision.getContext(),
                    ColorProvider.ColorPrimary("Teacher")));

            holder.textViewChartClass.setText("Class - "
                    + String.valueOf(getTotalSubjectClassAttendancePercentage()) + " %");
            holder.textViewChartClass.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChartClass.setTextColor(ContextCompat.getColor(holder.textViewChartClass.getContext(),
                    ColorProvider.ColorPrimary("SchoolAdmin")));

            holder.textViewSubjectTitle.setText(getSubjectTitle());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewTitle.setText("Subject attendance average of " + getStudentFirstName() +
                    " is " + String.valueOf(getTotalSubjectStudentAttendancePercentage()) + " %");
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotal.setText("Total number of lectures - " + String.valueOf(getTotalSubject()) +
                    "\nTotal number of lectures attended by " + getStudentFirstName() + " - " + String.valueOf(getTotalSubjectStudentAttendance()) +
                    "\nNumber of lectures absent - " + String.valueOf(getTotalSubject() - getTotalSubjectStudentAttendance()));
            holder.textViewTotal.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotal.setTextColor(ContextCompat.getColor(holder.textViewTotal.getContext(),
                    ColorProvider.ColorPrimaryText()));

            setChartValues(holder.frameLayoutChart.getContext(),
                    holder.fitChartStudent,
                    holder.fitChartDivision,
                    holder.fitChartClass);

            holder.frameLayoutChart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    setChartValues(childViewHolder.frameLayoutChart.getContext(),
                            childViewHolder.fitChartStudent,
                            childViewHolder.fitChartDivision,
                            childViewHolder.fitChartClass);
                }
            });
        }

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

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void setChartValues(Context context,
                                FitChart fitChartStudent,
                                FitChart fitChartDivision,
                                FitChart fitChartClass) {
        Resources resources = context.getResources();

        Collection<FitChartValue> valueStudent = new ArrayList<>(); // Student
        valueStudent.add(new FitChartValue((float) getTotalSubjectStudentAttendancePercentage(),
                resources.getColor(ColorProvider.ColorPrimary(getStudentUserSubAccountType()))));
        fitChartStudent.setValues(valueStudent);

        Collection<FitChartValue> valueDivision = new ArrayList<>(); // Division
        valueDivision.add(new FitChartValue((float) getTotalSubjectDivisionAttendancePercentage(),
                resources.getColor(ColorProvider.ColorPrimary("Teacher"))));
        fitChartDivision.setValues(valueDivision);

        Collection<FitChartValue> valueClass = new ArrayList<>(); // Class
        valueClass.add(new FitChartValue((float) getTotalSubjectClassAttendancePercentage(),
                resources.getColor(ColorProvider.ColorPrimary("SchoolAdmin"))));
        fitChartClass.setValues(valueClass);
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        {
            String name = "";
            if (getSubjectTitle() != null) {
                name = getSubjectTitle();
                Log.v(TAG, "filter called! " + getSubjectTitle().toLowerCase().trim().contains(constraint));
            }
            return (getSubjectTitle() != null && name.toLowerCase().trim().contains(constraint));
        }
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

        private TextView textViewChartStudent;
        private TextView textViewChartDivision;
        private TextView textViewChartClass;

        private TextView textViewSubjectTitle;
        private TextView textViewTitle;
        private TextView textViewTotal;

        private CircleImageView circleImageViewTeacherPic;
        private RelativeLayout relativeLayoutOuterTextViewTeacherAbb;
        private TextView textViewTeacherAbb;

        private TextView textViewTeacherName;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewAttendance = view.findViewById(R.id.root_layout);

            this.circleImageViewTeacherPic = view.findViewById(R.id.circle_image_view_teacher_pic);
            this.relativeLayoutOuterTextViewTeacherAbb = view.findViewById(R.id.relative_layout_inner_text_view_teacher_abb);
            this.textViewTeacherAbb = view.findViewById(R.id.text_view_teacher_abb);

            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);

            this.frameLayoutChart = view.findViewById(R.id.frame_layout_attendance_charts);
            this.fitChartStudent = view.findViewById(R.id.chart_student);
            this.fitChartDivision = view.findViewById(R.id.chart_division);
            this.fitChartClass = view.findViewById(R.id.chart_class);

            this.textViewChartStudent = view.findViewById(R.id.text_view_chart_student);
            this.textViewChartDivision = view.findViewById(R.id.text_view_chart_division);
            this.textViewChartClass = view.findViewById(R.id.text_view_chart_class);

            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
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