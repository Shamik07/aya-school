package in.thinktek.aayaa.viewholder.subscription;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolAdminOverviewSimpleItem extends SchoolAdminOverviewAbstractModelItem<SchoolAdminOverviewSimpleItem.ParentViewHolder>
        implements IFlexible<SchoolAdminOverviewSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = SchoolAdminOverviewSimpleItem.class.getSimpleName();
    
    public SchoolAdminOverviewSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }
    
    @Override
    public int getLayoutRes() {
        return R.layout.list_item_school_admin_overview;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
            try {
                holder.rootLayout.setVisibility(getRootLayout());
            }catch (Exception e){
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.rootLayout.getVisibility() == View.VISIBLE) {
                final ParentViewHolder tempParentViewHolder = holder;

                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                        ColorProvider.ColorBackground()));

                /*AccountStatus*/
                holder.cardViewAccountStatus.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewAccountStatus.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewAccountStatus.setRadius(holder.cardViewAccountStatus.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewAccountStatus.setCardElevation(holder.cardViewAccountStatus.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewAccountStatus.setUseCompatPadding(false);
                holder.cardViewAccountStatus.setVisibility(View.VISIBLE);

                if(getIsActive() > 0){
                    holder.textViewActiveTag.setText("ACTIVE");
                    holder.textViewActiveTag.setTextColor(ContextCompat.getColor(
                            holder.textViewActiveTag.getContext(),R.color.ColorWhite));
                    holder.textViewActiveTag.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewActiveTag.setBackground(ContextCompat.getDrawable(
                            holder.textViewActiveTag.getContext(),
                            R.drawable.bg_bubble_attendance_present));
                    holder.textViewReasonForDeactivation.setVisibility(View.GONE);
                }else{
                    holder.textViewActiveTag.setText("DEACTIVATED");
                    holder.textViewActiveTag.setTextColor(ContextCompat.getColor(holder.textViewActiveTag.getContext(),R.color.ColorWhite));
                    holder.textViewActiveTag.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewActiveTag.setBackground(ContextCompat.getDrawable(holder.textViewActiveTag.getContext(),
                            R.drawable.bg_bubble_attendance_absent));

                    holder.textViewReasonForDeactivation.setVisibility(View.VISIBLE);
                    holder.textViewReasonForDeactivation.setText(getReasonForDeactivation());
                    holder.textViewReasonForDeactivation.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewReasonForDeactivation.setTextColor(ContextCompat.getColor(holder.textViewReasonForDeactivation.getContext(),
                            ColorProvider.ColorPrimaryText()));
                }

                holder.textViewDateActivated.setText("Date activate - "+getDateActivated()+"\nor "+getDateActivatedTag());
                holder.textViewDateActivated.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewDateActivated.setTextColor(ContextCompat.getColor(holder.textViewDateActivated.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewUsingAyaSince.setText("Using "+APP_NAME+" since "+getUsingAyaSince()+"\nor "+getUsingAyaSinceTag());
                holder.textViewUsingAyaSince.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUsingAyaSince.setTextColor(ContextCompat.getColor(holder.textViewUsingAyaSince.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.linearLayoutNotificationHandBreak.setVisibility(View.VISIBLE);
                holder.textViewNotificationHandBreakTag.setText("Stop all notifications - ");
                holder.textViewNotificationHandBreakTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNotificationHandBreakTag.setTextColor(ContextCompat.getColor(holder.textViewNotificationHandBreakTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewNotificationHandBreak.setVisibility(View.VISIBLE);
                if (getNotificationHandBreak() > 0) {
                    holder.imageViewNotificationHandBreak.setImageDrawable(ContextCompat.getDrawable(holder.imageViewNotificationHandBreak.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewNotificationHandBreak.setImageDrawable(ContextCompat.getDrawable(holder.imageViewNotificationHandBreak.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }


                /*ExamStatus*/
                holder.cardViewExamStatus.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewExamStatus.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewExamStatus.setRadius(holder.cardViewExamStatus.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewExamStatus.setCardElevation(holder.cardViewExamStatus.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewExamStatus.setUseCompatPadding(false);
                holder.cardViewExamStatus.setVisibility(View.VISIBLE);

                holder.linearLayoutExamStatus.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfExamsToday.setVisibility(View.VISIBLE);
                holder.textViewNumberOfExamsTodayTag.setText("Exams today - ");
                holder.textViewNumberOfExamsTodayTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfExamsTodayTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfExamsTodayTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfExamsToday.setText(getNumberOfExamToday());
                holder.textViewNumberOfExamsToday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfExamsToday.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfExamsToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfExamsToday.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfExamsToday.getContext(),
                       R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfMainExamsToday.setVisibility(View.VISIBLE);
                holder.textViewNumberOfMainExamsTodayTag.setText("Main exams currently going on - ");
                holder.textViewNumberOfMainExamsTodayTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfMainExamsTodayTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfMainExamsTodayTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfMainExamsToday.setText(getNumberOfLiveMainExams());
                holder.textViewNumberOfMainExamsToday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfMainExamsToday.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfMainExamsToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfMainExamsToday.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfMainExamsToday.getContext(),
                        R.drawable.bg_bubble_chat_teacher));

                holder.linearLayoutNumberOfResultsPending.setVisibility(View.VISIBLE);
                holder.textViewNumberOfResultsPendingTag.setText("Pending results - ");
                holder.textViewNumberOfResultsPendingTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfResultsPendingTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfResultsPendingTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfResultsPending.setText(getNumberOfExamResultsPending());
                holder.textViewNumberOfResultsPending.setTextColor(ContextCompat.getColor(holder.textViewNumberOfResultsPending.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfResultsPending.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfResultsPending.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfResultsPending.getContext(),
                        R.drawable.bg_bubble_chat_teacher));

                holder.linearLayoutNumberOfStudentExamResultsPending.setVisibility(View.VISIBLE);
                holder.textViewNumberOfStudentExamResultsPendingTag.setText("Students results pending - ");
                holder.textViewNumberOfStudentExamResultsPendingTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentExamResultsPendingTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentExamResultsPendingTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfStudentExamResultsPending.setText(getNumberOfExamStudentResultsPending());
                holder.textViewNumberOfStudentExamResultsPending.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentExamResultsPending.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfStudentExamResultsPending.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentExamResultsPending.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfStudentExamResultsPending.getContext(),
                        R.drawable.bg_bubble_chat_male_student));


                /*LecturesToday*/
                holder.cardViewLecturesToday.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewLecturesToday.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewLecturesToday.setRadius(holder.cardViewLecturesToday.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewLecturesToday.setCardElevation(holder.cardViewLecturesToday.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewLecturesToday.setUseCompatPadding(false);
                holder.cardViewLecturesToday.setVisibility(View.VISIBLE);

                holder.linearLayoutLecturesToday.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfTotalLecturesToday.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalLecturesTodayTag.setText("Total lectures today - ");
                holder.textViewNumberOfTotalLecturesTodayTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalLecturesTodayTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalLecturesTodayTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalLecturesToday.setText(getNumberOfTotalLecturesToday());
                holder.textViewNumberOfTotalLecturesToday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalLecturesToday.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalLecturesToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalLecturesToday.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalLecturesToday.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfLiveLecturesToday.setVisibility(View.VISIBLE);
                holder.textViewNumberOfLiveLecturesTodayTag.setText("Ongoing lectures - ");
                holder.textViewNumberOfLiveLecturesTodayTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfLiveLecturesTodayTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfLiveLecturesTodayTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfLiveLecturesToday.setText(getNumberOfLiveLecturesToday());
                holder.textViewNumberOfLiveLecturesToday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfLiveLecturesToday.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfLiveLecturesToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfLiveLecturesToday.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfLiveLecturesToday.getContext(),
                        R.drawable.bg_bubble_chat_teacher));

                holder.linearLayoutNumberOfUpcomingLecturesToday.setVisibility(View.VISIBLE);
                holder.textViewNumberOfUpcomingLecturesTodayTag.setText("Upcoming lectures - ");
                holder.textViewNumberOfUpcomingLecturesTodayTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfUpcomingLecturesTodayTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUpcomingLecturesTodayTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfUpcomingLecturesToday.setText(getNumberOfPendingLecturesToday());
                holder.textViewNumberOfUpcomingLecturesToday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUpcomingLecturesToday.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfUpcomingLecturesToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfUpcomingLecturesToday.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfUpcomingLecturesToday.getContext(),
                        R.drawable.bg_bubble_attendance_na));


                /*AttendanceToday*/
                holder.cardViewAttendanceToday.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewAttendanceToday.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewAttendanceToday.setRadius(holder.cardViewAttendanceToday.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewAttendanceToday.setCardElevation(holder.cardViewAttendanceToday.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewAttendanceToday.setUseCompatPadding(false);
                holder.cardViewAttendanceToday.setVisibility(View.VISIBLE);

                holder.linearLayoutAttendanceToday.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfAttendanceDaily.setVisibility(View.VISIBLE);
                holder.textViewNumberOfAttendanceDailyTag.setText("Pending division attendance - ");
                holder.textViewNumberOfAttendanceDailyTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceDailyTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceDailyTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfAttendanceDaily.setText(getNumberOfPendingAttendanceDaily());
                holder.textViewNumberOfAttendanceDaily.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceDaily.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfAttendanceDaily.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceDaily.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfAttendanceDaily.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.textViewNumberOfAttendanceLectureTag.setText("Pending division attendance - ");
                holder.textViewNumberOfAttendanceLectureTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceLectureTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceLectureTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfAttendanceLecture.setText(getNumberOfPendingAttendanceLecture());
                holder.textViewNumberOfAttendanceLecture.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceLecture.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfAttendanceLecture.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceLecture.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfAttendanceLecture.getContext(),
                        R.drawable.bg_bubble_chat_female_student));
                
                holder.linearLayoutNumberOfAttendanceDailyEmployees.setVisibility(View.VISIBLE);
                holder.textViewNumberOfAttendanceDailyEmployeesTag.setText("Pending employees daily attendance - ");
                holder.textViewNumberOfAttendanceDailyEmployeesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceDailyEmployeesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceDailyEmployeesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfAttendanceDailyEmployees.setText(getNumberOfPendingAttendanceDailyEmployees());
                holder.textViewNumberOfAttendanceDailyEmployees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceDailyEmployees.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfAttendanceDailyEmployees.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceDailyEmployees.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfAttendanceDailyEmployees.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfAttendanceHourlyEmployees.setVisibility(View.VISIBLE);
                holder.textViewNumberOfAttendanceHourlyEmployeesTag.setText("Pending employees hourly attendance - ");
                holder.textViewNumberOfAttendanceHourlyEmployeesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceHourlyEmployeesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceHourlyEmployeesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfAttendanceHourlyEmployees.setText(getNumberOfPendingAttendanceHourlyEmployees());
                holder.textViewNumberOfAttendanceHourlyEmployees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendanceHourlyEmployees.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfAttendanceHourlyEmployees.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfAttendanceHourlyEmployees.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfAttendanceHourlyEmployees.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfStudentAbsentees.setVisibility(View.VISIBLE);
                holder.textViewNumberOfStudentAbsenteesTag.setText("Student absentees today - ");
                holder.textViewNumberOfStudentAbsenteesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentAbsenteesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentAbsenteesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfStudentAbsentees.setText(getNumberOfAbsenteeStudents());
                holder.textViewNumberOfStudentAbsentees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentAbsentees.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfStudentAbsentees.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentAbsentees.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfStudentAbsentees.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfEmployeeAbsentees.setVisibility(View.VISIBLE);
                holder.textViewNumberOfEmployeeAbsenteesTag.setText("Employee absentees today - ");
                holder.textViewNumberOfEmployeeAbsenteesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfEmployeeAbsenteesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfEmployeeAbsenteesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfEmployeeAbsentees.setText(getNumberOfAbsenteeEmployees());
                holder.textViewNumberOfEmployeeAbsentees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfEmployeeAbsentees.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfEmployeeAbsentees.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfEmployeeAbsentees.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfEmployeeAbsentees.getContext(),
                        R.drawable.bg_bubble_chat_staff));


                /*FeesToday*/
                holder.cardViewFeesToday.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewFeesToday.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewFeesToday.setRadius(holder.cardViewFeesToday.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewFeesToday.setCardElevation(holder.cardViewFeesToday.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewFeesToday.setUseCompatPadding(false);
                holder.cardViewFeesToday.setVisibility(View.VISIBLE);

                holder.linearLayoutFeesToday.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfFeesOverdue.setVisibility(View.VISIBLE);
                holder.textViewNumberOfFeesOverdueTag.setText("Fees overdue - ");
                holder.textViewNumberOfFeesOverdueTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfFeesOverdueTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfFeesOverdueTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfFeesOverdue.setText(getNumberOfFeesOverdue());
                holder.textViewNumberOfFeesOverdue.setTextColor(ContextCompat.getColor(holder.textViewNumberOfFeesOverdue.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfFeesOverdue.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfFeesOverdue.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfFeesOverdue.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfFeesDue.setVisibility(View.VISIBLE);
                holder.textViewNumberOfFeesDueTag.setText("Fees due - ");
                holder.textViewNumberOfFeesDueTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfFeesDueTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfFeesDueTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfFeesDue.setText(getNumberOfFeesDue());
                holder.textViewNumberOfFeesDue.setTextColor(ContextCompat.getColor(holder.textViewNumberOfFeesDue.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfFeesDue.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfFeesDue.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfFeesDue.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfStudentWithFeesOverdue.setVisibility(View.VISIBLE);
                holder.textViewNumberOfStudentWithFeesOverdueTag.setText("Students with fees overdue - ");
                holder.textViewNumberOfStudentWithFeesOverdueTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentWithFeesOverdueTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentWithFeesOverdueTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfStudentWithFeesOverdue.setText(getNumberOfStudentsWithFeesOverdue());
                holder.textViewNumberOfStudentWithFeesOverdue.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentWithFeesOverdue.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfStudentWithFeesOverdue.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentWithFeesOverdue.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfStudentWithFeesOverdue.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfStudentWithFeesDue.setVisibility(View.VISIBLE);
                holder.textViewNumberOfStudentWithFeesDueTag.setText("Students with fees due - ");
                holder.textViewNumberOfStudentWithFeesDueTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentWithFeesDueTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentWithFeesDueTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfStudentWithFeesDue.setText(getNumberOfStudentsWithFeesDue());
                holder.textViewNumberOfStudentWithFeesDue.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentWithFeesDue.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfStudentWithFeesDue.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentWithFeesDue.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfStudentWithFeesDue.getContext(),
                        R.drawable.bg_bubble_chat_male_student));


                /*NotificationsToday*/
                holder.cardViewNotificationsToday.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewNotificationsToday.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewNotificationsToday.setRadius(holder.cardViewNotificationsToday.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewNotificationsToday.setCardElevation(holder.cardViewNotificationsToday.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewNotificationsToday.setUseCompatPadding(false);
                holder.cardViewNotificationsToday.setVisibility(View.VISIBLE);

                holder.linearLayoutNotificationsToday.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfNotificationsSent.setVisibility(View.VISIBLE);
                holder.textViewNumberOfNotificationsSentTag.setText("Mobile notifications sent today - ");
                holder.textViewNumberOfNotificationsSentTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfNotificationsSentTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfNotificationsSentTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfNotificationsSent.setText(getNumberOfNotificationsSentToday());
                holder.textViewNumberOfNotificationsSent.setTextColor(ContextCompat.getColor(holder.textViewNumberOfNotificationsSent.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfNotificationsSent.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfNotificationsSent.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfNotificationsSent.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfSms.setVisibility(View.VISIBLE);
                holder.textViewNumberOfSmsTag.setText("Sms sent today - ");
                holder.textViewNumberOfSmsTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfSmsTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfSms.setText(getNumberOfSmsSentToday());
                holder.textViewNumberOfSms.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSms.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfSms.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfSms.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfSms.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfActiveLeaves.setVisibility(View.VISIBLE);
                holder.textViewNumberOfActiveLeavesTag.setText("Active leaves - ");
                holder.textViewNumberOfActiveLeavesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveLeavesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveLeavesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActiveLeaves.setText(getNumberOfActiveLeaves());
                holder.textViewNumberOfActiveLeaves.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveLeaves.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfActiveLeaves.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveLeaves.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfActiveLeaves.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfPendingLeaves.setVisibility(View.VISIBLE);
                holder.textViewNumberOfPendingLeavesTag.setText("Pending leave applications - ");
                holder.textViewNumberOfPendingLeavesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfPendingLeavesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPendingLeavesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfPendingLeaves.setText(getNumberOfPendingLeaves());
                holder.textViewNumberOfPendingLeaves.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPendingLeaves.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfPendingLeaves.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfPendingLeaves.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfPendingLeaves.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfActiveRequests.setVisibility(View.VISIBLE);
                holder.textViewNumberOfActiveRequestsTag.setText("Active requests - ");
                holder.textViewNumberOfActiveRequestsTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveRequestsTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveRequestsTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActiveRequests.setText(getNumberOfActiveRequests());
                holder.textViewNumberOfActiveRequests.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveRequests.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfActiveRequests.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveRequests.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfActiveRequests.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfTotalRequests.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalRequestsTag.setText("Total requests - ");
                holder.textViewNumberOfTotalRequestsTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalRequestsTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalRequestsTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalRequests.setText(getNumberOfTotalRequests());
                holder.textViewNumberOfTotalRequests.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalRequests.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalRequests.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalRequests.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalRequests.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfTodayNotices.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTodayNoticesTag.setText("Notices sent today - ");
                holder.textViewNumberOfTodayNoticesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTodayNoticesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTodayNoticesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTodayNotices.setText(getNumberOfNoticesSentToday());
                holder.textViewNumberOfTodayNotices.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTodayNotices.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTodayNotices.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTodayNotices.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTodayNotices.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfTotalNotices.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalNoticesTag.setText("Total notices sent - ");
                holder.textViewNumberOfTotalNoticesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalNoticesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalNoticesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalNotices.setText(getNumberOfNoticesSentTotal());
                holder.textViewNumberOfTotalNotices.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalNotices.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalNotices.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalNotices.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalNotices.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfActiveEnquiries.setVisibility(View.VISIBLE);
                holder.textViewNumberOfActiveEnquiriesTag.setText("Active enquiries - ");
                holder.textViewNumberOfActiveEnquiriesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveEnquiriesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveEnquiriesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActiveEnquiries.setText(getNumberOfActiveEnquiries());
                holder.textViewNumberOfActiveEnquiries.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveEnquiries.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfActiveEnquiries.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveEnquiries.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfActiveEnquiries.getContext(),
                        R.drawable.bg_bubble_chat_guest));

                holder.linearLayoutNumberOfTotalEnquiries.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalEnquiriesTag.setText("Total enquiries - ");
                holder.textViewNumberOfTotalEnquiriesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalEnquiriesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalEnquiriesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalEnquiries.setText(getNumberOfTotalEnquiries());
                holder.textViewNumberOfTotalEnquiries.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalEnquiries.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalEnquiries.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalEnquiries.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalEnquiries.getContext(),
                        R.drawable.bg_bubble_chat_guest));


                /*Workflow*/
                holder.cardViewWorkFlow.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewWorkFlow.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewWorkFlow.setRadius(holder.cardViewWorkFlow.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewWorkFlow.setCardElevation(holder.cardViewWorkFlow.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewWorkFlow.setUseCompatPadding(false);
                holder.cardViewWorkFlow.setVisibility(View.VISIBLE);

                holder.linearLayoutWorkFlow.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfActiveTasks.setVisibility(View.VISIBLE);
                holder.textViewNumberOfActiveTasksTag.setText("Active tasks - ");
                holder.textViewNumberOfActiveTasksTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveTasksTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveTasksTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActiveTasks.setText(getNumberOfTasksActive());
                holder.textViewNumberOfActiveTasks.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveTasks.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfActiveTasks.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveTasks.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfActiveTasks.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfCompletedTodayTasks.setVisibility(View.VISIBLE);
                holder.textViewNumberOfCompletedTodayTasksTag.setText("Tasks completed today - ");
                holder.textViewNumberOfCompletedTodayTasksTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfCompletedTodayTasksTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfCompletedTodayTasksTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfCompletedTodayTasks.setText(getNumberOfTasksCompletedToday());
                holder.textViewNumberOfCompletedTodayTasks.setTextColor(ContextCompat.getColor(holder.textViewNumberOfCompletedTodayTasks.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfCompletedTodayTasks.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfCompletedTodayTasks.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfCompletedTodayTasks.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfTotalCompletedTasks.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalCompletedTasksTag.setText("Total completed tasks - ");
                holder.textViewNumberOfTotalCompletedTasksTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalCompletedTasksTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalCompletedTasksTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalCompletedTasks.setText(getNumberOfTasksCompleted());
                holder.textViewNumberOfTotalCompletedTasks.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalCompletedTasks.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalCompletedTasks.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalCompletedTasks.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalCompletedTasks.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfActivePlans.setVisibility(View.VISIBLE);
                holder.textViewNumberOfActivePlansTag.setText("Active plans - ");
                holder.textViewNumberOfActivePlansTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActivePlansTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActivePlansTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActivePlans.setText(getNumberOfPlansActive());
                holder.textViewNumberOfActivePlans.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActivePlans.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfActivePlans.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActivePlans.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfActivePlans.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfCompletedTodayPlans.setVisibility(View.VISIBLE);
                holder.textViewNumberOfCompletedTodayPlansTag.setText("Plans completed today - ");
                holder.textViewNumberOfCompletedTodayPlansTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfCompletedTodayPlansTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfCompletedTodayPlansTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfCompletedTodayPlans.setText(getNumberOfPlansCompletedToday());
                holder.textViewNumberOfCompletedTodayPlans.setTextColor(ContextCompat.getColor(holder.textViewNumberOfCompletedTodayPlans.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfCompletedTodayPlans.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfCompletedTodayPlans.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfCompletedTodayPlans.getContext(),
                        R.drawable.bg_bubble_chat_staff));

                holder.linearLayoutNumberOfTotalCompletedPlans.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalCompletedPlansTag.setText("Total completed plans - ");
                holder.textViewNumberOfTotalCompletedPlansTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalCompletedPlansTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalCompletedPlansTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalCompletedPlans.setText(getNumberOfPlansCompleted());
                holder.textViewNumberOfTotalCompletedPlans.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalCompletedPlans.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalCompletedPlans.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalCompletedPlans.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalCompletedPlans.getContext(),
                        R.drawable.bg_bubble_chat_staff));


                /*Social*/
                holder.cardViewSocial.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewSocial.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewSocial.setRadius(holder.cardViewSocial.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewSocial.setCardElevation(holder.cardViewSocial.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewSocial.setUseCompatPadding(false);
                holder.cardViewSocial.setVisibility(View.VISIBLE);

                holder.linearLayoutSocial.setVisibility(View.VISIBLE);

                holder.linearLayoutNumberOfArticlesPublishedToday.setVisibility(View.VISIBLE);
                holder.textViewNumberOfArticlesPublishedTodayTag.setText("Articles published today - ");
                holder.textViewNumberOfArticlesPublishedTodayTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfArticlesPublishedTodayTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfArticlesPublishedTodayTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfArticlesPublishedToday.setText(getNumberOfArticlesPublishedToday());
                holder.textViewNumberOfArticlesPublishedToday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfArticlesPublishedToday.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfArticlesPublishedToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfArticlesPublishedToday.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfArticlesPublishedToday.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfArticlesPublishedTotal.setVisibility(View.VISIBLE);
                holder.textViewNumberOfArticlesPublishedTotalTag.setText("Articles published total - ");
                holder.textViewNumberOfArticlesPublishedTotalTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfArticlesPublishedTotalTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfArticlesPublishedTotalTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfArticlesPublishedTotal.setText(getNumberOfArticlesPublishedAllTime());
                holder.textViewNumberOfArticlesPublishedTotal.setTextColor(ContextCompat.getColor(holder.textViewNumberOfArticlesPublishedTotal.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfArticlesPublishedTotal.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfArticlesPublishedTotal.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfArticlesPublishedTotal.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfChatMessages.setVisibility(View.VISIBLE);
                holder.textViewNumberOfChatMessagesTag.setText("Chat messages sent today - ");
                holder.textViewNumberOfChatMessagesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfChatMessagesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfChatMessagesTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfChatMessages.setText(getNumberOfChatsMessagesSentToday());
                holder.textViewNumberOfChatMessages.setTextColor(ContextCompat.getColor(holder.textViewNumberOfChatMessages.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfChatMessages.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfChatMessages.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfChatMessages.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfDiscussionStarted.setVisibility(View.VISIBLE);
                holder.textViewNumberOfDiscussionStartedTag.setText("Discussions started today - ");
                holder.textViewNumberOfDiscussionStartedTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfDiscussionStartedTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDiscussionStartedTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfDiscussionStarted.setText(getNumberOfDiscussionStartedToday());
                holder.textViewNumberOfDiscussionStarted.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDiscussionStarted.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfDiscussionStarted.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfDiscussionStarted.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfDiscussionStarted.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfStudentsPlayedQuiz.setVisibility(View.VISIBLE);
                holder.textViewNumberOfStudentsPlayedQuizTag.setText("Students played quiz today - ");
                holder.textViewNumberOfStudentsPlayedQuizTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentsPlayedQuizTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentsPlayedQuizTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfStudentsPlayedQuiz.setText(getNumberOfQuizzesPlayedToday());
                holder.textViewNumberOfStudentsPlayedQuiz.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudentsPlayedQuiz.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfStudentsPlayedQuiz.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfStudentsPlayedQuiz.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfStudentsPlayedQuiz.getContext(),
                        R.drawable.bg_bubble_chat_male_student));

                holder.linearLayoutNumberOfActiveEvents.setVisibility(View.VISIBLE);
                holder.textViewNumberOfActiveEventsTag.setText("Active events - ");
                holder.textViewNumberOfActiveEventsTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveEventsTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveEventsTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfActiveEvents.setText(getNumberOfEventsActive());
                holder.textViewNumberOfActiveEvents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveEvents.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfActiveEvents.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveEvents.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfActiveEvents.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutNumberOfTotalEvents.setVisibility(View.VISIBLE);
                holder.textViewNumberOfTotalEventsTag.setText("Total events - ");
                holder.textViewNumberOfTotalEventsTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalEventsTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalEventsTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfTotalEvents.setText(getNumberOfEventsTotal());
                holder.textViewNumberOfTotalEvents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTotalEvents.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfTotalEvents.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfTotalEvents.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfTotalEvents.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));


                /*Settings*/
                holder.cardViewSettings.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewSettings.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewSettings.setRadius(holder.cardViewSettings.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewSettings.setCardElevation(holder.cardViewSettings.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewSettings.setUseCompatPadding(false);
                holder.cardViewSettings.setVisibility(View.VISIBLE);

                holder.linearLayoutSettings.setVisibility(View.VISIBLE);

                holder.linearLayoutHasEmployeePerformanceReview.setVisibility(View.VISIBLE);
                holder.textViewHasEmployeePerformanceReviewTag.setText("Generate employee performance reviews - ");
                holder.textViewHasEmployeePerformanceReviewTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHasEmployeePerformanceReviewTag.setTextColor(ContextCompat.getColor(holder.textViewHasEmployeePerformanceReviewTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewHasEmployeePerformanceReview.setVisibility(View.VISIBLE);
                if (getHasEmployeePerformanceReviews() > 0) {
                    holder.imageViewHasEmployeePerformanceReview.setImageDrawable(ContextCompat.getDrawable(holder.imageViewHasEmployeePerformanceReview.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewHasEmployeePerformanceReview.setImageDrawable(ContextCompat.getDrawable(holder.imageViewHasEmployeePerformanceReview.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutTrackEmployeeLocationDuringWorkingHours.setVisibility(View.VISIBLE);
                holder.textViewTrackEmployeeLocationDuringWorkingHoursTag.setText("Track employee location during working hours - ");
                holder.textViewTrackEmployeeLocationDuringWorkingHoursTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTrackEmployeeLocationDuringWorkingHoursTag.setTextColor(ContextCompat.getColor(holder.textViewTrackEmployeeLocationDuringWorkingHoursTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewTrackEmployeeLocationDuringWorkingHours.setVisibility(View.VISIBLE);
                if (getTrackEmployeeLocationDuringWorkingHours() > 0) {
                    holder.imageViewTrackEmployeeLocationDuringWorkingHours.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTrackEmployeeLocationDuringWorkingHours.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewTrackEmployeeLocationDuringWorkingHours.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTrackEmployeeLocationDuringWorkingHours.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutEmployeeReviewShow.setVisibility(View.VISIBLE);
                holder.textViewEmployeeReviewShowTag.setText("Show employees performance review -");
                holder.textViewEmployeeReviewShowTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEmployeeReviewShowTag.setTextColor(ContextCompat.getColor(holder.textViewEmployeeReviewShowTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewEmployeeReviewShow.setVisibility(View.VISIBLE);
                if (getEmployeeReviewShow() > 0) {
                    holder.imageViewEmployeeReviewShow.setImageDrawable(ContextCompat.getDrawable(holder.imageViewEmployeeReviewShow.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewEmployeeReviewShow.setImageDrawable(ContextCompat.getDrawable(holder.imageViewEmployeeReviewShow.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutEmployeeReviewShowScores.setVisibility(View.VISIBLE);
                holder.textViewEmployeeReviewShowScoresTag.setText("Show employees performance review scores - ");
                holder.textViewEmployeeReviewShowScoresTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEmployeeReviewShowScoresTag.setTextColor(ContextCompat.getColor(holder.textViewEmployeeReviewShowScoresTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewEmployeeReviewShowScores.setVisibility(View.VISIBLE);
                if (getEmployeeReviewShowScores() > 0) {
                    holder.imageViewEmployeeReviewShowScores.setImageDrawable(ContextCompat.getDrawable(holder.imageViewEmployeeReviewShowScores.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewEmployeeReviewShowScores.setImageDrawable(ContextCompat.getDrawable(holder.imageViewEmployeeReviewShowScores.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutEmployeeReviewInterval.setVisibility(View.VISIBLE);
                holder.textViewEmployeeReviewIntervalTag.setText("Employee review interval - ");
                holder.textViewEmployeeReviewIntervalTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEmployeeReviewIntervalTag.setTextColor(ContextCompat.getColor(holder.textViewEmployeeReviewIntervalTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewEmployeeReviewInterval.setText(String.valueOf(getEmployeeReviewInterval()));
                holder.textViewEmployeeReviewInterval.setTextColor(ContextCompat.getColor(holder.textViewEmployeeReviewInterval.getContext(),
                        R.color.ColorWhite));
                holder.textViewEmployeeReviewInterval.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEmployeeReviewInterval.setBackground(ContextCompat.getDrawable(holder.textViewEmployeeReviewInterval.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutHasSchoolBusService.setVisibility(View.VISIBLE);
                holder.textViewHasSchoolBusServiceTag.setText("Has school bus service -");
                holder.textViewHasSchoolBusServiceTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHasSchoolBusServiceTag.setTextColor(ContextCompat.getColor(holder.textViewHasSchoolBusServiceTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewHasSchoolBusService.setVisibility(View.VISIBLE);
                if (getHasSchoolBusService() > 0) {
                    holder.imageViewHasSchoolBusService.setImageDrawable(ContextCompat.getDrawable(holder.imageViewHasSchoolBusService.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewHasSchoolBusService.setImageDrawable(ContextCompat.getDrawable(holder.imageViewHasSchoolBusService.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutAutoConfirmEmployeeLocationAttendance.setVisibility(View.VISIBLE);
                holder.textViewAutoConfirmEmployeeLocationAttendanceTag.setText("Auto confirm employee location -");
                holder.textViewAutoConfirmEmployeeLocationAttendanceTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAutoConfirmEmployeeLocationAttendanceTag.setTextColor(ContextCompat.getColor(holder.textViewAutoConfirmEmployeeLocationAttendanceTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewAutoConfirmEmployeeLocationAttendance.setVisibility(View.VISIBLE);
                if (getAutoConfirmEmployeeLocationAttendance() > 0) {
                    holder.imageViewAutoConfirmEmployeeLocationAttendance.setImageDrawable(ContextCompat.getDrawable(holder.imageViewAutoConfirmEmployeeLocationAttendance.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewAutoConfirmEmployeeLocationAttendance.setImageDrawable(ContextCompat.getDrawable(holder.imageViewAutoConfirmEmployeeLocationAttendance.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutAutoConfirmStudentLocationAttendance.setVisibility(View.VISIBLE);
                holder.textViewAutoConfirmStudentLocationAttendanceTag.setText("Auto confirm student location -");
                holder.textViewAutoConfirmStudentLocationAttendanceTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAutoConfirmStudentLocationAttendanceTag.setTextColor(ContextCompat.getColor(holder.textViewAutoConfirmStudentLocationAttendanceTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewAutoConfirmStudentLocationAttendance.setVisibility(View.VISIBLE);
                if (getAutoConfirmStudentLocationAttendance() > 0) {
                    holder.imageViewAutoConfirmStudentLocationAttendance.setImageDrawable(ContextCompat.getDrawable(holder.imageViewAutoConfirmStudentLocationAttendance.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewAutoConfirmStudentLocationAttendance.setImageDrawable(ContextCompat.getDrawable(holder.imageViewAutoConfirmStudentLocationAttendance.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutHasPrivateServer.setVisibility(View.VISIBLE);
                holder.textViewHasPrivateServerTag.setText("Has private server -");
                holder.textViewHasPrivateServerTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHasPrivateServerTag.setTextColor(ContextCompat.getColor(holder.textViewHasPrivateServerTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewHasPrivateServer.setVisibility(View.VISIBLE);
                if (getHasPrivateServer() > 0) {
                    holder.imageViewHasPrivateServer.setImageDrawable(ContextCompat.getDrawable(holder.imageViewHasPrivateServer.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewHasPrivateServer.setImageDrawable(ContextCompat.getDrawable(holder.imageViewHasPrivateServer.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutEmployeeChatRoom.setVisibility(View.VISIBLE);
                holder.textViewEmployeeChatRoomTag.setText("Employee chat room -");
                holder.textViewEmployeeChatRoomTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEmployeeChatRoomTag.setTextColor(ContextCompat.getColor(holder.textViewEmployeeChatRoomTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewEmployeeChatRoom.setVisibility(View.VISIBLE);
                if (getHasEmployeeChatRoom() > 0) {
                    holder.imageViewEmployeeChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewEmployeeChatRoom.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewEmployeeChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewEmployeeChatRoom.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutExStudentChatRoom.setVisibility(View.VISIBLE);
                holder.textViewExStudentChatRoomTag.setText("Ex-student chat room -");
                holder.textViewExStudentChatRoomTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewExStudentChatRoomTag.setTextColor(ContextCompat.getColor(holder.textViewExStudentChatRoomTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewExStudentChatRoom.setVisibility(View.VISIBLE);
                if (getHasExStudentChatRoom() > 0) {
                    holder.imageViewExStudentChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewExStudentChatRoom.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewExStudentChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewExStudentChatRoom.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutStaffChatRoom.setVisibility(View.VISIBLE);
                holder.textViewStaffChatRoomTag.setText("Staff chat room -");
                holder.textViewStaffChatRoomTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewStaffChatRoomTag.setTextColor(ContextCompat.getColor(holder.textViewStaffChatRoomTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewStaffChatRoom.setVisibility(View.VISIBLE);
                if (getHasStaffChatRoom() > 0) {
                    holder.imageViewStaffChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewStaffChatRoom.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewStaffChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewStaffChatRoom.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }

                holder.linearLayoutTeacherChatRoom.setVisibility(View.VISIBLE);
                holder.textViewTeacherChatRoomTag.setText("Teacher chat room -");
                holder.textViewTeacherChatRoomTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherChatRoomTag.setTextColor(ContextCompat.getColor(holder.textViewTeacherChatRoomTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.imageViewTeacherChatRoom.setVisibility(View.VISIBLE);
                if (getHasTeacherChatRoom() > 0) {
                    holder.imageViewTeacherChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTeacherChatRoom.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.imageViewTeacherChatRoom.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTeacherChatRoom.getContext(),
                            R.drawable.ic_request_denied_24dp));
                }


                holder.cardViewSchool.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewSchool.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewSchool.setRadius(holder.cardViewSchool.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewSchool.setCardElevation(holder.cardViewSchool.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewSchool.setUseCompatPadding(false);
                holder.cardViewSchool.setVisibility(View.VISIBLE);

                holder.linearLayoutSchool.setVisibility(View.VISIBLE);

                holder.linearLayoutWorkingHoursStartTime.setVisibility(View.VISIBLE);
                holder.textViewWorkingHoursStartTimeTag.setText("Working hours start time - ");
                holder.textViewWorkingHoursStartTimeTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewWorkingHoursStartTimeTag.setTextColor(ContextCompat.getColor(holder.textViewWorkingHoursStartTimeTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewWorkingHoursStartTime.setText(getWorkingHoursStartTime());
                holder.textViewWorkingHoursStartTime.setTextColor(ContextCompat.getColor(holder.textViewWorkingHoursStartTime.getContext(),
                        R.color.ColorWhite));
                holder.textViewWorkingHoursStartTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewWorkingHoursStartTime.setBackground(ContextCompat.getDrawable(holder.textViewWorkingHoursStartTime.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));

                holder.linearLayoutWorkingHoursEndTime.setVisibility(View.VISIBLE);
                holder.textViewWorkingHoursEndTimeTag.setText("Working hours end time - ");
                holder.textViewWorkingHoursEndTimeTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewWorkingHoursEndTimeTag.setTextColor(ContextCompat.getColor(holder.textViewWorkingHoursEndTimeTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewWorkingHoursEndTime.setText(getWorkingHoursEndTime());
                holder.textViewWorkingHoursEndTime.setTextColor(ContextCompat.getColor(holder.textViewWorkingHoursEndTime.getContext(),
                        R.color.ColorWhite));
                holder.textViewWorkingHoursEndTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewWorkingHoursEndTime.setBackground(ContextCompat.getDrawable(holder.textViewWorkingHoursEndTime.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));


                holder.linearLayoutNumberOfWorkingHours.setVisibility(View.VISIBLE);
                holder.textViewNumberOfWorkingHoursTag.setText("Number of working hours - ");
                holder.textViewNumberOfWorkingHoursTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfWorkingHoursTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfWorkingHoursTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfWorkingHours.setText(String.valueOf(getNumberOfWorkingHours()));
                holder.textViewNumberOfWorkingHours.setTextColor(ContextCompat.getColor(holder.textViewNumberOfWorkingHours.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfWorkingHours.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfWorkingHours.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfWorkingHours.getContext(),
                        R.drawable.bg_bubble_chat_school_admin));


                holder.cardViewSchoolDoctor.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewSchool.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewSchoolDoctor.setRadius(holder.cardViewSchoolDoctor.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewSchoolDoctor.setCardElevation(holder.cardViewSchoolDoctor.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewSchoolDoctor.setUseCompatPadding(false);
                holder.cardViewSchoolDoctor.setVisibility(View.VISIBLE);

                holder.linearLayoutSchoolDoctor.setVisibility(View.VISIBLE);

                holder.textViewSchoolDoctorUserName.setVisibility(View.VISIBLE);
                holder.textViewSchoolDoctorUserName.setText(getSchoolDoctorName());
                holder.textViewSchoolDoctorUserName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSchoolDoctorUserName.setTextColor(ContextCompat.getColor(holder.textViewSchoolDoctorUserName.getContext(),
                        R.color.ColorRed));

                holder.circleImageViewSchoolDoctorUserPic.setVisibility(View.GONE);

                holder.relativeLayoutImageSchoolDoctorUserAbb.setVisibility(View.VISIBLE);
                holder.textViewSchoolDoctorUserAbb.setVisibility(View.VISIBLE);

                holder.textViewSchoolDoctorUserAbb.setText("Dr");
                holder.textViewSchoolDoctorUserAbb.setTypeface(mTypefaceHeading);
                holder.textViewSchoolDoctorUserAbb.setTextColor(ContextCompat.getColor(holder.textViewSchoolDoctorUserAbb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutImageSchoolDoctorUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutImageSchoolDoctorUserAbb.getContext(),
                        R.drawable.circle_attendance_absent));
                holder.textViewSchoolDoctorUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewSchoolDoctorUserAbb.getContext(),
                        R.drawable.circle_lowest_marks));

                holder.textViewSchoolDoctorTag.setVisibility(View.VISIBLE);
                holder.textViewSchoolDoctorTag.setText("School doctor");
                holder.textViewSchoolDoctorTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSchoolDoctorTag.setTextColor(ContextCompat.getColor(holder.textViewSchoolDoctorTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.floatingActionButtonDoctorCall.show();
                holder.floatingActionButtonDoctorCall.setSize(FloatingActionButton.SIZE_MINI);
                holder.floatingActionButtonDoctorCall.setImageResource(R.drawable.ic_call_white_24dp);
                holder.floatingActionButtonDoctorCall.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Uri call = Uri.parse("tel:" + getSchoolDoctorPhoneNumber());
                        Intent surf = new Intent(Intent.ACTION_CALL, call);
                        if (ActivityCompat.checkSelfPermission(v.getContext(), Manifest.permission.CALL_PHONE)
                                != PackageManager.PERMISSION_GRANTED) {
                            // TODO: Consider calling
                            //    ActivityCompat#requestPermissions
                            // here to request the missing permissions, and then overriding
                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                            //                                          int[] grantResults)
                            // to handle the case where the user grants the permission. See the documentation
                            // for ActivityCompat#requestPermissions for more details.
                            return;
                        }
                        v.getContext().startActivity(surf);
                    }
                });


                holder.cardViewSchoolHandler.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewSchool.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewSchoolHandler.setRadius(holder.cardViewSchoolHandler.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewSchoolHandler.setCardElevation(holder.cardViewSchoolHandler.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewSchoolHandler.setUseCompatPadding(false);
                holder.cardViewSchoolHandler.setVisibility(View.VISIBLE);

                holder.linearLayoutSchoolHandler.setVisibility(View.VISIBLE);

                holder.textViewSchoolHandlerUserName.setVisibility(View.VISIBLE);
                holder.textViewSchoolHandlerUserName.setText(getHandlerName());
                holder.textViewSchoolHandlerUserName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSchoolHandlerUserName.setTextColor(ContextCompat.getColor(holder.textViewSchoolHandlerUserName.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewSchoolHandlerTag.setVisibility(View.VISIBLE);
                holder.textViewSchoolHandlerTag.setText("Account manager");
                holder.textViewSchoolHandlerTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSchoolHandlerTag.setTextColor(ContextCompat.getColor(holder.textViewSchoolHandlerTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if (getHandlerHasImage() > 0) {
                    holder.circleImageViewSchoolHandlerUserPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutImageSchoolHandlerUserAbb.setVisibility(View.GONE);
                    holder.textViewSchoolHandlerUserAbb.setVisibility(View.GONE);

                    String imageLink = getHandlerImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewSchoolHandlerUserPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewSchoolHandlerUserPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewSchoolHandlerUserPic.getContext()).clear(
                                holder.circleImageViewSchoolHandlerUserPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewSchoolHandlerUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewSchoolHandlerUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Main")));

                    holder.circleImageViewSchoolHandlerUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewSchoolHandlerUserPic.setVisibility(View.GONE);

                    holder.relativeLayoutImageSchoolHandlerUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewSchoolHandlerUserAbb.setVisibility(View.VISIBLE);

                    holder.textViewSchoolHandlerUserAbb.setText(getHandlerAbb());
                    holder.textViewSchoolHandlerUserAbb.setTypeface(mTypefaceHeading);
                    holder.textViewSchoolHandlerUserAbb.setTextColor(ContextCompat.getColor(holder.textViewSchoolHandlerUserAbb.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutImageSchoolHandlerUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutImageSchoolHandlerUserAbb.getContext(),
                            CircleProvider.ColorDark("Main")));
                    holder.textViewSchoolHandlerUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewSchoolHandlerUserAbb.getContext(),
                            CircleProvider.ColorPrimary("Main")));
                }

                holder.floatingActionButtonHandlerCall.show();
                holder.floatingActionButtonHandlerCall.setSize(FloatingActionButton.SIZE_MINI);
                holder.floatingActionButtonHandlerCall.setImageResource(R.drawable.ic_call_white_24dp);
                holder.floatingActionButtonHandlerCall.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Uri call = Uri.parse("tel:" + getHandlerPhoneNumber());
                        Intent surf = new Intent(Intent.ACTION_CALL, call);
                        if (ActivityCompat.checkSelfPermission(v.getContext(), Manifest.permission.CALL_PHONE)
                                != PackageManager.PERMISSION_GRANTED) {
                            // TODO: Consider calling
                            //    ActivityCompat#requestPermissions
                            // here to request the missing permissions, and then overriding
                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                            //                                          int[] grantResults)
                            // to handle the case where the user grants the permission. See the documentation
                            // for ActivityCompat#requestPermissions for more details.
                            return;
                        }
                        v.getContext().startActivity(surf);
                    }
                });

                holder.floatingActionButtonHandlerEmail.show();
                holder.floatingActionButtonHandlerEmail.setSize(FloatingActionButton.SIZE_MINI);
                holder.floatingActionButtonHandlerEmail.setImageResource(R.drawable.ic_email_white_24dp);
                holder.floatingActionButtonHandlerEmail.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setData(Uri.parse("mailto:"));
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_EMAIL, new String[] { getHandlerEmail() });
                        intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                        view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                    }
                });
            }

        setAdapterPosition(holder.getAdapterPosition());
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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;

        private CardView cardViewAccountStatus;
        private LinearLayout linearLayoutAccountStatus;
        private TextView textViewActiveTag;
        private TextView textViewReasonForDeactivation;
        private TextView textViewDateActivated;
        private TextView textViewUsingAyaSince;
        private LinearLayout linearLayoutNotificationHandBreak;
        private TextView textViewNotificationHandBreakTag;
        private ImageView imageViewNotificationHandBreak;

        private CardView cardViewExamStatus;
        private LinearLayout linearLayoutExamStatus;
        private LinearLayout linearLayoutNumberOfExamsToday;
        private TextView textViewNumberOfExamsTodayTag;
        private TextView textViewNumberOfExamsToday;
        private LinearLayout linearLayoutNumberOfMainExamsToday;
        private TextView textViewNumberOfMainExamsTodayTag;
        private TextView textViewNumberOfMainExamsToday;
        private LinearLayout linearLayoutNumberOfResultsPending;
        private TextView textViewNumberOfResultsPendingTag;
        private TextView textViewNumberOfResultsPending;
        private LinearLayout linearLayoutNumberOfStudentExamResultsPending;
        private TextView textViewNumberOfStudentExamResultsPendingTag;
        private TextView textViewNumberOfStudentExamResultsPending;

        private CardView cardViewLecturesToday;
        private LinearLayout linearLayoutLecturesToday;
        private LinearLayout linearLayoutNumberOfTotalLecturesToday;
        private TextView textViewNumberOfTotalLecturesTodayTag;
        private TextView textViewNumberOfTotalLecturesToday;
        private LinearLayout linearLayoutNumberOfLiveLecturesToday;
        private TextView textViewNumberOfLiveLecturesTodayTag;
        private TextView textViewNumberOfLiveLecturesToday;
        private LinearLayout linearLayoutNumberOfUpcomingLecturesToday;
        private TextView textViewNumberOfUpcomingLecturesTodayTag;
        private TextView textViewNumberOfUpcomingLecturesToday;

        private CardView cardViewAttendanceToday;
        private LinearLayout linearLayoutAttendanceToday;
        private LinearLayout linearLayoutNumberOfAttendanceDaily;
        private TextView textViewNumberOfAttendanceDailyTag;
        private TextView textViewNumberOfAttendanceDaily;
        private LinearLayout linearLayoutNumberOfAttendanceLecture;
        private TextView textViewNumberOfAttendanceLectureTag;
        private TextView textViewNumberOfAttendanceLecture;
        private LinearLayout linearLayoutNumberOfAttendanceDailyEmployees;
        private TextView textViewNumberOfAttendanceDailyEmployeesTag;
        private TextView textViewNumberOfAttendanceDailyEmployees;
        private LinearLayout linearLayoutNumberOfAttendanceHourlyEmployees;
        private TextView textViewNumberOfAttendanceHourlyEmployeesTag;
        private TextView textViewNumberOfAttendanceHourlyEmployees;
        private LinearLayout linearLayoutNumberOfStudentAbsentees;
        private TextView textViewNumberOfStudentAbsenteesTag;
        private TextView textViewNumberOfStudentAbsentees;
        private LinearLayout linearLayoutNumberOfEmployeeAbsentees;
        private TextView textViewNumberOfEmployeeAbsenteesTag;
        private TextView textViewNumberOfEmployeeAbsentees;

        private CardView cardViewFeesToday;
        private LinearLayout linearLayoutFeesToday;
        private LinearLayout linearLayoutNumberOfFeesOverdue;
        private TextView textViewNumberOfFeesOverdueTag;
        private TextView textViewNumberOfFeesOverdue;
        private LinearLayout linearLayoutNumberOfFeesDue;
        private TextView textViewNumberOfFeesDueTag;
        private TextView textViewNumberOfFeesDue;
        private LinearLayout linearLayoutNumberOfStudentWithFeesOverdue;
        private TextView textViewNumberOfStudentWithFeesOverdueTag;
        private TextView textViewNumberOfStudentWithFeesOverdue;
        private LinearLayout linearLayoutNumberOfStudentWithFeesDue;
        private TextView textViewNumberOfStudentWithFeesDueTag;
        private TextView textViewNumberOfStudentWithFeesDue;

        private CardView cardViewNotificationsToday;
        private LinearLayout linearLayoutNotificationsToday;
        private LinearLayout linearLayoutNumberOfNotificationsSent;
        private TextView textViewNumberOfNotificationsSentTag;
        private TextView textViewNumberOfNotificationsSent;
        private LinearLayout linearLayoutNumberOfSms;
        private TextView textViewNumberOfSmsTag;
        private TextView textViewNumberOfSms;
        private LinearLayout linearLayoutNumberOfActiveLeaves;
        private TextView textViewNumberOfActiveLeavesTag;
        private TextView textViewNumberOfActiveLeaves;
        private LinearLayout linearLayoutNumberOfPendingLeaves;
        private TextView textViewNumberOfPendingLeavesTag;
        private TextView textViewNumberOfPendingLeaves;
        private LinearLayout linearLayoutNumberOfActiveRequests;
        private TextView textViewNumberOfActiveRequestsTag;
        private TextView textViewNumberOfActiveRequests;
        private LinearLayout linearLayoutNumberOfTotalRequests;
        private TextView textViewNumberOfTotalRequestsTag;
        private TextView textViewNumberOfTotalRequests;
        private LinearLayout linearLayoutNumberOfTodayNotices;
        private TextView textViewNumberOfTodayNoticesTag;
        private TextView textViewNumberOfTodayNotices;
        private LinearLayout linearLayoutNumberOfTotalNotices;
        private TextView textViewNumberOfTotalNoticesTag;
        private TextView textViewNumberOfTotalNotices;
        private LinearLayout linearLayoutNumberOfActiveEnquiries;
        private TextView textViewNumberOfActiveEnquiriesTag;
        private TextView textViewNumberOfActiveEnquiries;
        private LinearLayout linearLayoutNumberOfTotalEnquiries;
        private TextView textViewNumberOfTotalEnquiriesTag;
        private TextView textViewNumberOfTotalEnquiries;

        private CardView cardViewWorkFlow;
        private LinearLayout linearLayoutWorkFlow;
        private LinearLayout linearLayoutNumberOfActiveTasks;
        private TextView textViewNumberOfActiveTasksTag;
        private TextView textViewNumberOfActiveTasks;
        private LinearLayout linearLayoutNumberOfCompletedTodayTasks;
        private TextView textViewNumberOfCompletedTodayTasksTag;
        private TextView textViewNumberOfCompletedTodayTasks;
        private LinearLayout linearLayoutNumberOfTotalCompletedTasks;
        private TextView textViewNumberOfTotalCompletedTasksTag;
        private TextView textViewNumberOfTotalCompletedTasks;
        private LinearLayout linearLayoutNumberOfActivePlans;
        private TextView textViewNumberOfActivePlansTag;
        private TextView textViewNumberOfActivePlans;
        private LinearLayout linearLayoutNumberOfCompletedTodayPlans;
        private TextView textViewNumberOfCompletedTodayPlansTag;
        private TextView textViewNumberOfCompletedTodayPlans;
        private LinearLayout linearLayoutNumberOfTotalCompletedPlans;
        private TextView textViewNumberOfTotalCompletedPlansTag;
        private TextView textViewNumberOfTotalCompletedPlans;
        
        private CardView cardViewSocial;
        private LinearLayout linearLayoutSocial;
        private LinearLayout linearLayoutNumberOfArticlesPublishedToday;
        private TextView textViewNumberOfArticlesPublishedTodayTag;
        private TextView textViewNumberOfArticlesPublishedToday;
        private LinearLayout linearLayoutNumberOfArticlesPublishedTotal;
        private TextView textViewNumberOfArticlesPublishedTotalTag;
        private TextView textViewNumberOfArticlesPublishedTotal;
        private LinearLayout linearLayoutNumberOfChatMessages;
        private TextView textViewNumberOfChatMessagesTag;
        private TextView textViewNumberOfChatMessages;
        private LinearLayout linearLayoutNumberOfDiscussionStarted;
        private TextView textViewNumberOfDiscussionStartedTag;
        private TextView textViewNumberOfDiscussionStarted;
        private LinearLayout linearLayoutNumberOfStudentsPlayedQuiz;
        private TextView textViewNumberOfStudentsPlayedQuizTag;
        private TextView textViewNumberOfStudentsPlayedQuiz;
        private LinearLayout linearLayoutNumberOfActiveEvents;
        private TextView textViewNumberOfActiveEventsTag;
        private TextView textViewNumberOfActiveEvents;
        private LinearLayout linearLayoutNumberOfTotalEvents;
        private TextView textViewNumberOfTotalEventsTag;
        private TextView textViewNumberOfTotalEvents;

        private CardView cardViewSettings;
        private LinearLayout linearLayoutSettings;
        private LinearLayout linearLayoutHasEmployeePerformanceReview;
        private TextView textViewHasEmployeePerformanceReviewTag;
        private ImageView imageViewHasEmployeePerformanceReview;
        private LinearLayout linearLayoutTrackEmployeeLocationDuringWorkingHours;
        private TextView textViewTrackEmployeeLocationDuringWorkingHoursTag;
        private ImageView imageViewTrackEmployeeLocationDuringWorkingHours;
        private LinearLayout linearLayoutEmployeeReviewShow;
        private TextView textViewEmployeeReviewShowTag;
        private ImageView imageViewEmployeeReviewShow;
        private LinearLayout linearLayoutEmployeeReviewShowScores;
        private TextView textViewEmployeeReviewShowScoresTag;
        private ImageView imageViewEmployeeReviewShowScores;
        private LinearLayout linearLayoutEmployeeReviewInterval;
        private TextView textViewEmployeeReviewIntervalTag;
        private TextView textViewEmployeeReviewInterval;
        private LinearLayout linearLayoutHasSchoolBusService;
        private TextView textViewHasSchoolBusServiceTag;
        private ImageView imageViewHasSchoolBusService;
        private LinearLayout linearLayoutAutoConfirmEmployeeLocationAttendance;
        private TextView textViewAutoConfirmEmployeeLocationAttendanceTag;
        private ImageView imageViewAutoConfirmEmployeeLocationAttendance;
        private LinearLayout linearLayoutAutoConfirmStudentLocationAttendance;
        private TextView textViewAutoConfirmStudentLocationAttendanceTag;
        private ImageView imageViewAutoConfirmStudentLocationAttendance;
        private LinearLayout linearLayoutHasPrivateServer;
        private TextView textViewHasPrivateServerTag;
        private ImageView imageViewHasPrivateServer;
        private LinearLayout linearLayoutEmployeeChatRoom;
        private TextView textViewEmployeeChatRoomTag;
        private ImageView imageViewEmployeeChatRoom;
        private LinearLayout linearLayoutExStudentChatRoom;
        private TextView textViewExStudentChatRoomTag;
        private ImageView imageViewExStudentChatRoom;
        private LinearLayout linearLayoutStaffChatRoom;
        private TextView textViewStaffChatRoomTag;
        private ImageView imageViewStaffChatRoom;
        private LinearLayout linearLayoutTeacherChatRoom;
        private TextView textViewTeacherChatRoomTag;
        private ImageView imageViewTeacherChatRoom;

        private CardView cardViewSchool;
        private LinearLayout linearLayoutSchool;
        private LinearLayout linearLayoutWorkingHoursStartTime;
        private TextView textViewWorkingHoursStartTimeTag;
        private TextView textViewWorkingHoursStartTime;
        private LinearLayout linearLayoutWorkingHoursEndTime;
        private TextView textViewWorkingHoursEndTimeTag;
        private TextView textViewWorkingHoursEndTime;
        private LinearLayout linearLayoutNumberOfWorkingHours;
        private TextView textViewNumberOfWorkingHoursTag;
        private TextView textViewNumberOfWorkingHours;

        private CardView cardViewSchoolDoctor;
        private LinearLayout linearLayoutSchoolDoctor;
        private RelativeLayout relativeLayoutImageSchoolDoctorUserPic;
        private CircleImageView circleImageViewSchoolDoctorUserPic;
        private RelativeLayout relativeLayoutImageSchoolDoctorUserAbb;
        private TextView textViewSchoolDoctorUserAbb;
        private TextView textViewSchoolDoctorUserName;
        private TextView textViewSchoolDoctorTag;
        private FloatingActionButton floatingActionButtonDoctorCall;

        private CardView cardViewSchoolHandler;
        private LinearLayout linearLayoutSchoolHandler;
        private RelativeLayout relativeLayoutImageSchoolHandlerUserPic;
        private CircleImageView circleImageViewSchoolHandlerUserPic;
        private RelativeLayout relativeLayoutImageSchoolHandlerUserAbb;
        private TextView textViewSchoolHandlerUserAbb;
        private TextView textViewSchoolHandlerUserName;
        private TextView textViewSchoolHandlerTag;
        private FloatingActionButton floatingActionButtonHandlerCall;
        private FloatingActionButton floatingActionButtonHandlerEmail;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);
            
            this.cardViewAccountStatus = view.findViewById(R.id.card_view_account_status);
            this.linearLayoutAccountStatus = view.findViewById(R.id.linear_layout_account_status);
            this.textViewActiveTag = view.findViewById(R.id.text_view_active_tag);
            this.textViewReasonForDeactivation = view.findViewById(R.id.text_view_reason_for_deactivation);
            this.textViewDateActivated = view.findViewById(R.id.text_view_date_activated);
            this.textViewUsingAyaSince = view.findViewById(R.id.text_view_using_aya_since);
            this.linearLayoutNotificationHandBreak = view.findViewById(R.id.linear_layout_notification_hand_break);
            this.textViewNotificationHandBreakTag = view.findViewById(R.id.text_view_notification_hand_break_tag);
            this.imageViewNotificationHandBreak = view.findViewById(R.id.image_view_notification_hand_break);

            this.cardViewExamStatus = view.findViewById(R.id.card_view_exams_status);
            this.linearLayoutExamStatus = view.findViewById(R.id.linear_layout_exams_status);
            this.linearLayoutNumberOfExamsToday = view.findViewById(R.id.linear_layout_number_of_exams_today);
            this.textViewNumberOfExamsTodayTag = view.findViewById(R.id.text_view_number_of_exams_today_tag);
            this.textViewNumberOfExamsToday = view.findViewById(R.id.text_view_number_of_exams_today);
            this.linearLayoutNumberOfMainExamsToday = view.findViewById(R.id.linear_layout_number_of_main_exams_today);
            this.textViewNumberOfMainExamsTodayTag = view.findViewById(R.id.text_view_number_of_main_exams_today_tag);
            this.textViewNumberOfMainExamsToday = view.findViewById(R.id.text_view_number_of_main_exams_today);
            this.linearLayoutNumberOfResultsPending = view.findViewById(R.id.linear_layout_number_of_results_pending);
            this.textViewNumberOfResultsPendingTag = view.findViewById(R.id.text_view_number_of_results_pending_tag);
            this.textViewNumberOfResultsPending = view.findViewById(R.id.text_view_number_of_results_pending);
            this.linearLayoutNumberOfStudentExamResultsPending = view.findViewById(R.id.linear_layout_number_of_student_exam_results_pending);
            this.textViewNumberOfStudentExamResultsPendingTag = view.findViewById(R.id.text_view_number_of_student_exam_results_pending_tag);
            this.textViewNumberOfStudentExamResultsPending = view.findViewById(R.id.text_view_number_of_student_exam_results_pending);

            this.cardViewLecturesToday = view.findViewById(R.id.card_view_lectures_today);
            this.linearLayoutLecturesToday = view.findViewById(R.id.linear_layout_lectures_today);
            this.linearLayoutNumberOfTotalLecturesToday = view.findViewById(R.id.linear_layout_number_of_total_lectures_today);
            this.textViewNumberOfTotalLecturesTodayTag = view.findViewById(R.id.text_view_number_of_total_lectures_today_tag);
            this.textViewNumberOfTotalLecturesToday = view.findViewById(R.id.text_view_number_of_total_lectures_today);
            this.linearLayoutNumberOfLiveLecturesToday = view.findViewById(R.id.linear_layout_number_of_live_lectures_today);
            this.textViewNumberOfLiveLecturesTodayTag = view.findViewById(R.id.text_view_number_of_live_lectures_today_tag);
            this.textViewNumberOfLiveLecturesToday = view.findViewById(R.id.text_view_number_of_live_lectures_today);
            this.linearLayoutNumberOfUpcomingLecturesToday = view.findViewById(R.id.linear_layout_number_of_pending_lectures_today);
            this.textViewNumberOfUpcomingLecturesTodayTag = view.findViewById(R.id.text_view_number_of_pending_lectures_today_tag);
            this.textViewNumberOfUpcomingLecturesToday = view.findViewById(R.id.text_view_number_of_pending_lectures_today);

            this.cardViewAttendanceToday = view.findViewById(R.id.card_view_attendance_today);
            this.linearLayoutAttendanceToday = view.findViewById(R.id.linear_layout_attendance_today);
            this.linearLayoutNumberOfAttendanceDaily = view.findViewById(R.id.linear_layout_number_of_attendance_daily);
            this.textViewNumberOfAttendanceDailyTag = view.findViewById(R.id.text_view_number_of_attendance_daily_tag);
            this.textViewNumberOfAttendanceDaily = view.findViewById(R.id.text_view_number_of_attendance_daily);
            this.linearLayoutNumberOfAttendanceLecture = view.findViewById(R.id.linear_layout_number_of_attendance_lecture);
            this.textViewNumberOfAttendanceLectureTag = view.findViewById(R.id.text_view_number_of_attendance_lecture_tag);
            this.textViewNumberOfAttendanceLecture = view.findViewById(R.id.text_view_number_of_attendance_lecture);
            this.linearLayoutNumberOfAttendanceDailyEmployees = view.findViewById(R.id.linear_layout_number_of_attendance_daily_employees);
            this.textViewNumberOfAttendanceDailyEmployeesTag = view.findViewById(R.id.text_view_number_of_attendance_daily_employees_tag);
            this.textViewNumberOfAttendanceDailyEmployees = view.findViewById(R.id.text_view_number_of_employees_attendance_daily);
            this.linearLayoutNumberOfAttendanceHourlyEmployees = view.findViewById(R.id.linear_layout_number_of_attendance_hourly_employees);
            this.textViewNumberOfAttendanceHourlyEmployeesTag = view.findViewById(R.id.text_view_number_of_attendance_hourly_employees_tag);
            this.textViewNumberOfAttendanceHourlyEmployees = view.findViewById(R.id.text_view_number_of_employees_attendance_hourly);
            this.linearLayoutNumberOfStudentAbsentees = view.findViewById(R.id.linear_layout_number_of_student_absentees);
            this.textViewNumberOfStudentAbsenteesTag = view.findViewById(R.id.text_view_number_of_student_absentees_tag);
            this.textViewNumberOfStudentAbsentees = view.findViewById(R.id.text_view_number_of_student_absentees);
            this.linearLayoutNumberOfEmployeeAbsentees = view.findViewById(R.id.linear_layout_number_of_employee_absentees);
            this.textViewNumberOfEmployeeAbsenteesTag = view.findViewById(R.id.text_view_number_of_employee_absentees_tag);
            this.textViewNumberOfEmployeeAbsentees = view.findViewById(R.id.text_view_number_of_employee_absentees);

            this.cardViewFeesToday = view.findViewById(R.id.card_view_fees_today);
            this.linearLayoutFeesToday = view.findViewById(R.id.linear_layout_fees_today);
            this.linearLayoutNumberOfFeesOverdue = view.findViewById(R.id.linear_layout_number_of_fees_overdue);
            this.textViewNumberOfFeesOverdueTag = view.findViewById(R.id.text_view_number_of_fees_overdue_tag);
            this.textViewNumberOfFeesOverdue = view.findViewById(R.id.text_view_number_of_fees_overdue);
            this.linearLayoutNumberOfFeesDue = view.findViewById(R.id.linear_layout_number_of_fees_due);
            this.textViewNumberOfFeesDueTag = view.findViewById(R.id.text_view_number_of_fees_due_tag);
            this.textViewNumberOfFeesDue = view.findViewById(R.id.text_view_number_of_fees_due);
            this.linearLayoutNumberOfStudentWithFeesOverdue = view.findViewById(R.id.linear_layout_number_of_students_with_fees_overdue);
            this.textViewNumberOfStudentWithFeesOverdueTag = view.findViewById(R.id.text_view_number_of_students_with_fees_overdue_tag);
            this.textViewNumberOfStudentWithFeesOverdue = view.findViewById(R.id.text_view_number_of_students_with_fees_overdue);
            this.linearLayoutNumberOfStudentWithFeesDue = view.findViewById(R.id.linear_layout_number_of_students_with_fees_due);
            this.textViewNumberOfStudentWithFeesDueTag = view.findViewById(R.id.text_view_number_of_students_with_fees_due_tag);
            this.textViewNumberOfStudentWithFeesDue = view.findViewById(R.id.text_view_number_of_students_with_fees_due);

            this.cardViewNotificationsToday = view.findViewById(R.id.card_view_notifications_today);
            this.linearLayoutNotificationsToday = view.findViewById(R.id.linear_layout_notifications_today);
            this.linearLayoutNumberOfNotificationsSent = view.findViewById(R.id.linear_layout_number_of_notifications_sent);
            this.textViewNumberOfNotificationsSentTag = view.findViewById(R.id.text_view_number_of_notifications_sent_tag);
            this.textViewNumberOfNotificationsSent = view.findViewById(R.id.text_view_number_of_notifications_sent);
            this.linearLayoutNumberOfSms = view.findViewById(R.id.linear_layout_number_of_sms_sent);
            this.textViewNumberOfSmsTag = view.findViewById(R.id.text_view_number_of_sms_sent_tag);
            this.textViewNumberOfSms = view.findViewById(R.id.text_view_number_of_sms_sent);
            this.linearLayoutNumberOfActiveLeaves = view.findViewById(R.id.linear_layout_number_of_active_leaves);
            this.textViewNumberOfActiveLeavesTag = view.findViewById(R.id.text_view_number_of_active_leaves_tag);
            this.textViewNumberOfActiveLeaves = view.findViewById(R.id.text_view_number_of_active_leaves);
            this.linearLayoutNumberOfPendingLeaves = view.findViewById(R.id.linear_layout_number_of_pending_leaves);
            this.textViewNumberOfPendingLeavesTag = view.findViewById(R.id.text_view_number_of_pending_leaves_tag);
            this.textViewNumberOfPendingLeaves = view.findViewById(R.id.text_view_number_of_pending_leaves);
            this.linearLayoutNumberOfActiveRequests = view.findViewById(R.id.linear_layout_number_of_active_requests);
            this.textViewNumberOfActiveRequestsTag = view.findViewById(R.id.text_view_number_of_active_requests_tag);
            this.textViewNumberOfActiveRequests = view.findViewById(R.id.text_view_number_of_active_requests);
            this.linearLayoutNumberOfTotalRequests = view.findViewById(R.id.linear_layout_number_of_total_requests);
            this.textViewNumberOfTotalRequestsTag = view.findViewById(R.id.text_view_number_of_total_requests_tag);
            this.textViewNumberOfTotalRequests = view.findViewById(R.id.text_view_number_of_total_requests);
            this.linearLayoutNumberOfTodayNotices = view.findViewById(R.id.linear_layout_number_of_today_notices);
            this.textViewNumberOfTodayNoticesTag = view.findViewById(R.id.text_view_number_of_today_notices_tag);
            this.textViewNumberOfTodayNotices = view.findViewById(R.id.text_view_number_of_today_notices);
            this.linearLayoutNumberOfTotalNotices = view.findViewById(R.id.linear_layout_number_of_total_notices);
            this.textViewNumberOfTotalNoticesTag = view.findViewById(R.id.text_view_number_of_total_notices_tag);
            this.textViewNumberOfTotalNotices = view.findViewById(R.id.text_view_number_of_total_notices);
            this.linearLayoutNumberOfActiveEnquiries = view.findViewById(R.id.linear_layout_number_of_active_enquiries);
            this.textViewNumberOfActiveEnquiriesTag = view.findViewById(R.id.text_view_number_of_active_enquiries_tag);
            this.textViewNumberOfActiveEnquiries = view.findViewById(R.id.text_view_number_of_active_enquiries);
            this.linearLayoutNumberOfTotalEnquiries = view.findViewById(R.id.linear_layout_number_of_total_enquiries);
            this.textViewNumberOfTotalEnquiriesTag = view.findViewById(R.id.text_view_number_of_total_enquiries_tag);
            this.textViewNumberOfTotalEnquiries = view.findViewById(R.id.text_view_number_of_total_enquiries);

            this.cardViewWorkFlow = view.findViewById(R.id.card_view_work_flow);
            this.linearLayoutWorkFlow = view.findViewById(R.id.linear_layout_work_flow);
            this.linearLayoutNumberOfActiveTasks = view.findViewById(R.id.linear_layout_number_of_active_tasks);
            this.textViewNumberOfActiveTasksTag = view.findViewById(R.id.text_view_number_of_active_tasks_tag);
            this.textViewNumberOfActiveTasks = view.findViewById(R.id.text_view_number_of_active_tasks);
            this.linearLayoutNumberOfCompletedTodayTasks = view.findViewById(R.id.linear_layout_number_of_completed_today_tasks);
            this.textViewNumberOfCompletedTodayTasksTag = view.findViewById(R.id.text_view_number_of_completed_today_tasks_tag);
            this.textViewNumberOfCompletedTodayTasks = view.findViewById(R.id.text_view_number_of_completed_today_tasks);
            this.linearLayoutNumberOfTotalCompletedTasks = view.findViewById(R.id.linear_layout_number_of_completed_tasks);
            this.textViewNumberOfTotalCompletedTasksTag = view.findViewById(R.id.text_view_number_of_completed_tasks_tag);
            this.textViewNumberOfTotalCompletedTasks = view.findViewById(R.id.text_view_number_of_completed_tasks);
            this.linearLayoutNumberOfActivePlans = view.findViewById(R.id.linear_layout_number_of_active_plans);
            this.textViewNumberOfActivePlansTag = view.findViewById(R.id.text_view_number_of_active_plans_tag);
            this.textViewNumberOfActivePlans = view.findViewById(R.id.text_view_number_of_active_plans);
            this.linearLayoutNumberOfCompletedTodayPlans = view.findViewById(R.id.linear_layout_number_of_completed_today_plans);
            this.textViewNumberOfCompletedTodayPlansTag = view.findViewById(R.id.text_view_number_of_completed_today_plans_tag);
            this.textViewNumberOfCompletedTodayPlans = view.findViewById(R.id.text_view_number_of_completed_today_plans);
            this.linearLayoutNumberOfTotalCompletedPlans = view.findViewById(R.id.linear_layout_number_of_completed_plans);
            this.textViewNumberOfTotalCompletedPlansTag = view.findViewById(R.id.text_view_number_of_completed_plans_tag);
            this.textViewNumberOfTotalCompletedPlans = view.findViewById(R.id.text_view_number_of_completed_plans);

            this.cardViewSocial = view.findViewById(R.id.card_view_social);
            this.linearLayoutSocial = view.findViewById(R.id.linear_layout_social);
            this.linearLayoutNumberOfArticlesPublishedToday = view.findViewById(R.id.linear_layout_number_of_articles_published_today);
            this.textViewNumberOfArticlesPublishedTodayTag = view.findViewById(R.id.text_view_number_of_articles_published_today_tag);
            this.textViewNumberOfArticlesPublishedToday = view.findViewById(R.id.text_view_number_of_articles_published_today);
            this.linearLayoutNumberOfArticlesPublishedTotal = view.findViewById(R.id.linear_layout_number_of_articles_published_total);
            this.textViewNumberOfArticlesPublishedTotalTag = view.findViewById(R.id.text_view_number_of_articles_published_total_tag);
            this.textViewNumberOfArticlesPublishedTotal = view.findViewById(R.id.text_view_number_of_articles_published_total);
            this.linearLayoutNumberOfChatMessages = view.findViewById(R.id.linear_layout_number_of_chat_messages_sent);
            this.textViewNumberOfChatMessagesTag = view.findViewById(R.id.text_view_number_of_chat_messages_sent_tag);
            this.textViewNumberOfChatMessages = view.findViewById(R.id.text_view_number_of_chat_messages_sent);
            this.linearLayoutNumberOfDiscussionStarted = view.findViewById(R.id.linear_layout_number_of_discussion_started);
            this.textViewNumberOfDiscussionStartedTag = view.findViewById(R.id.text_view_number_of_discussion_started_tag);
            this.textViewNumberOfDiscussionStarted = view.findViewById(R.id.text_view_number_of_discussion_started);
            this.linearLayoutNumberOfStudentsPlayedQuiz = view.findViewById(R.id.linear_layout_number_of_students_played_quiz);
            this.textViewNumberOfStudentsPlayedQuizTag = view.findViewById(R.id.text_view_number_of_students_played_quiz_tag);
            this.textViewNumberOfStudentsPlayedQuiz = view.findViewById(R.id.text_view_number_of_students_played_quiz);
            this.linearLayoutNumberOfActiveEvents = view.findViewById(R.id.linear_layout_number_of_active_events);
            this.textViewNumberOfActiveEventsTag = view.findViewById(R.id.text_view_number_of_active_events_tag);
            this.textViewNumberOfActiveEvents = view.findViewById(R.id.text_view_number_of_active_events);
            this.linearLayoutNumberOfTotalEvents = view.findViewById(R.id.linear_layout_number_of_total_events);
            this.textViewNumberOfTotalEventsTag = view.findViewById(R.id.text_view_number_of_total_events_tag);
            this.textViewNumberOfTotalEvents = view.findViewById(R.id.text_view_number_of_total_events);

            this.cardViewSettings = view.findViewById(R.id.card_view_settings);
            this.linearLayoutSettings = view.findViewById(R.id.linear_layout_settings);
            this.linearLayoutHasEmployeePerformanceReview = view.findViewById(R.id.linear_layout_has_employee_performance_review);
            this.textViewHasEmployeePerformanceReviewTag = view.findViewById(R.id.text_view_has_employee_performance_review_tag);
            this.imageViewHasEmployeePerformanceReview = view.findViewById(R.id.image_view_has_employee_performance_review);
            this.linearLayoutTrackEmployeeLocationDuringWorkingHours = view.findViewById(R.id.linear_layout_track_employee_location_during_working_hours);
            this.textViewTrackEmployeeLocationDuringWorkingHoursTag = view.findViewById(R.id.text_view_track_employee_location_during_working_hours_tag);
            this.imageViewTrackEmployeeLocationDuringWorkingHours = view.findViewById(R.id.image_view_track_employee_location_during_working_hours);
            this.linearLayoutEmployeeReviewShow = view.findViewById(R.id.linear_layout_employee_review_show);
            this.textViewEmployeeReviewShowTag = view.findViewById(R.id.text_view_employee_review_show_tag);
            this.imageViewEmployeeReviewShow = view.findViewById(R.id.image_view_employee_review_show);
            this.linearLayoutEmployeeReviewShowScores = view.findViewById(R.id.linear_layout_employee_review_show_scores);
            this.textViewEmployeeReviewShowScoresTag = view.findViewById(R.id.text_view_employee_review_show_scores_tag);
            this.imageViewEmployeeReviewShowScores = view.findViewById(R.id.image_view_employee_review_show_scores);
            this.linearLayoutEmployeeReviewInterval = view.findViewById(R.id.linear_layout_employee_review_interval);
            this.textViewEmployeeReviewIntervalTag = view.findViewById(R.id.text_view_employee_review_interval_tag);
            this.textViewEmployeeReviewInterval = view.findViewById(R.id.text_view_employee_review_interval);
            this.linearLayoutHasSchoolBusService = view.findViewById(R.id.linear_layout_has_school_bus_service);
            this.textViewHasSchoolBusServiceTag = view.findViewById(R.id.text_view_has_school_bus_service_tag);
            this.imageViewHasSchoolBusService = view.findViewById(R.id.image_view_has_school_bus_service);
            this.linearLayoutAutoConfirmEmployeeLocationAttendance = view.findViewById(R.id.linear_layout_auto_confirm_employee_location_attendance);
            this.textViewAutoConfirmEmployeeLocationAttendanceTag = view.findViewById(R.id.text_view_auto_confirm_employee_location_attendance_tag);
            this.imageViewAutoConfirmEmployeeLocationAttendance = view.findViewById(R.id.image_view_auto_confirm_employee_location_attendance);
            this.linearLayoutAutoConfirmStudentLocationAttendance = view.findViewById(R.id.linear_layout_auto_confirm_student_location_attendance);
            this.textViewAutoConfirmStudentLocationAttendanceTag = view.findViewById(R.id.text_view_auto_confirm_student_location_attendance_tag);
            this.imageViewAutoConfirmStudentLocationAttendance = view.findViewById(R.id.image_view_auto_confirm_student_location_attendance);
            this.linearLayoutHasPrivateServer = view.findViewById(R.id.linear_layout_has_private_server);
            this.textViewHasPrivateServerTag = view.findViewById(R.id.text_view_has_private_server_tag);
            this.imageViewHasPrivateServer = view.findViewById(R.id.image_view_has_private_server);
            this.linearLayoutEmployeeChatRoom = view.findViewById(R.id.linear_layout_has_employee_chat_room);
            this.textViewEmployeeChatRoomTag = view.findViewById(R.id.text_view_has_employee_chat_room_tag);
            this.imageViewEmployeeChatRoom = view.findViewById(R.id.image_view_has_employee_chat_room);
            this.linearLayoutExStudentChatRoom = view.findViewById(R.id.linear_layout_has_ex_student_chat_room);
            this.textViewExStudentChatRoomTag = view.findViewById(R.id.text_view_has_ex_student_chat_room_tag);
            this.imageViewExStudentChatRoom = view.findViewById(R.id.image_view_has_ex_student_chat_room);
            this.linearLayoutStaffChatRoom = view.findViewById(R.id.linear_layout_has_staff_chat_room);
            this.textViewStaffChatRoomTag = view.findViewById(R.id.text_view_has_staff_chat_room_tag);
            this.imageViewStaffChatRoom = view.findViewById(R.id.image_view_has_staff_chat_room);
            this.linearLayoutTeacherChatRoom = view.findViewById(R.id.linear_layout_has_teacher_chat_room);
            this.textViewTeacherChatRoomTag = view.findViewById(R.id.text_view_has_teacher_chat_room_tag);
            this.imageViewTeacherChatRoom = view.findViewById(R.id.image_view_has_teacher_chat_room);

            this.cardViewSchool = view.findViewById(R.id.card_view_school);
            this.linearLayoutSchool = view.findViewById(R.id.linear_layout_school);
            this.linearLayoutWorkingHoursStartTime = view.findViewById(R.id.linear_layout_working_hours_start_time);
            this.textViewWorkingHoursStartTimeTag = view.findViewById(R.id.text_view_working_hours_start_time_tag);
            this.textViewWorkingHoursStartTime = view.findViewById(R.id.text_view_working_hours_start_time);
            this.linearLayoutWorkingHoursEndTime = view.findViewById(R.id.linear_layout_working_hours_end_time);
            this.textViewWorkingHoursEndTimeTag = view.findViewById(R.id.text_view_working_hours_end_time_tag);
            this.textViewWorkingHoursEndTime = view.findViewById(R.id.text_view_working_hours_end_time);
            this.linearLayoutNumberOfWorkingHours = view.findViewById(R.id.linear_layout_number_of_working_hours);
            this.textViewNumberOfWorkingHoursTag = view.findViewById(R.id.text_view_number_of_working_hours_tag);
            this.textViewNumberOfWorkingHours = view.findViewById(R.id.text_view_number_of_working_hours);

            this.cardViewSchoolDoctor = view.findViewById(R.id.card_view_school_doctor);
            this.linearLayoutSchoolDoctor = view.findViewById(R.id.linear_layout_school_doctor);
            this.relativeLayoutImageSchoolDoctorUserPic = view.findViewById(R.id.relative_layout_image_school_doctor_user_pic);
            this.circleImageViewSchoolDoctorUserPic = view.findViewById(R.id.circle_image_view_school_doctor_user_pic);
            this.relativeLayoutImageSchoolDoctorUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_school_doctor_user_abb);
            this.textViewSchoolDoctorUserAbb = view.findViewById(R.id.text_view_school_doctor_user_abb);
            this.textViewSchoolDoctorUserName = view.findViewById(R.id.text_view_school_doctor_user_name);
            this.textViewSchoolDoctorTag = view.findViewById(R.id.text_view_school_doctor_tag);
            this.floatingActionButtonDoctorCall = view.findViewById(R.id.fab_doctor_call);

            this.cardViewSchoolHandler = view.findViewById(R.id.card_view_handler);
            this.linearLayoutSchoolHandler = view.findViewById(R.id.linear_layout_main);
            this.relativeLayoutImageSchoolHandlerUserPic = view.findViewById(R.id.relative_layout_image_main_user_pic);
            this.circleImageViewSchoolHandlerUserPic = view.findViewById(R.id.circle_image_view_user_pic);
            this.relativeLayoutImageSchoolHandlerUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewSchoolHandlerUserAbb = view.findViewById(R.id.text_view_user_abb);
            this.textViewSchoolHandlerUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewSchoolHandlerTag = view.findViewById(R.id.text_view_user_tag);
            this.floatingActionButtonHandlerCall = view.findViewById(R.id.fab_call);
            this.floatingActionButtonHandlerEmail = view.findViewById(R.id.fab_email);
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