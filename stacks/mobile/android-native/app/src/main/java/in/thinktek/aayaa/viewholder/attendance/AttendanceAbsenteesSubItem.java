package in.thinktek.aayaa.viewholder.attendance;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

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
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;
import in.thinktek.aayaa.ui.activity.list.attendance.AttendanceDailyEmployeesListActivity;
import in.thinktek.aayaa.ui.activity.list.attendance.AttendanceDailyStudentsListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceAbsenteesSubItem extends AttendanceAbsenteesAbstractModelItem<AttendanceAbsenteesSubItem.ChildViewHolder>
        implements ISectionable<AttendanceAbsenteesSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AttendanceAbsenteesSubItem.class.getSimpleName();

    private IHeader header;

    public AttendanceAbsenteesSubItem(String id) {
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
        return R.layout.list_item_attendance_absentees_list;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    private void setAttendance(String attendance, TextView textViewDayNumberAttendance, TextView textViewDayNumberAttendanceTag) {
        switch (attendance.toLowerCase()) {
            case "l": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_late);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(),
                        R.drawable.circle_attendance_late));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "p": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_present);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(),
                        R.drawable.circle_attendance_present));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "a": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_absent);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(),
                        R.drawable.circle_attendance_absent));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "h": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_holiday);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_holiday));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "n": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            default: {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;
        }
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAbsenteeUserName() != null && getAbsenteeUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getAbsenteeUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayoutTakeAttendance.setVisibility(getAbsenteeRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayoutTakeAttendance.getVisibility() == View.VISIBLE) {
            holder.rootLayoutTakeAttendance.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayoutTakeAttendance.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getAbsenteeUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getAbsenteeUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getAbsenteeUserHasImage() > 0) {
                holder.relativeLayoutCircleImageViewUser.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbbUser.setVisibility(View.GONE);
                holder.relativeLayoutOuterTextViewAbbUser.setVisibility(View.GONE);

                String imageLink = getAbsenteeUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getAbsenteeUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                holder.relativeLayoutCircleImageViewUser.setVisibility(View.GONE);
                holder.relativeLayoutOuterTextViewAbbUser.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbbUser.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setText(getAbsenteeUserAbb());
                holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.relativeLayoutInnerTextViewAbbUser.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(getAbsenteeUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getAbsenteeUserSubAccountType())));
            }

            if (getAbsenteeUserIsOnline() > 0) {
                holder.textViewRollNumber.setTextColor(ContextCompat.getColor(holder.textViewRollNumber.getContext(), R.color.ColorUserAvailable));
            } else {
                holder.textViewRollNumber.setTextColor(ContextCompat.getColor(holder.textViewRollNumber.getContext(), R.color.ColorUserNotAvailable));
            }

            if (String.valueOf(General.getUserAccountTypeFromUserSubAccountType(getAbsenteeUserSubAccountType())).equalsIgnoreCase("student")) {
                holder.textViewRollNumber.setText(String.valueOf(getAbsenteeUserRollNumber()));
                holder.textViewRollNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewRollNumber.setTextColor(ContextCompat.getColor(holder.textViewRollNumber.getContext(), R.color.ColorWhite));

                holder.textViewUserSubTitle.setText("Division - " + getAbsenteeUserSubtitle());
                holder.textViewUserSubTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserSubTitle.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewRollNumber.setText("");
                holder.textViewRollNumber.setTextSize(2);

                holder.textViewUserSubTitle.setText("Job title - " + getAbsenteeUserSubtitle());
                holder.textViewUserSubTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserSubTitle.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorPrimaryText()));
            }

            if (getAbsenteeUserIsExpected() > 0) {
                holder.textViewUserExpected.setText("Expected - Yes");
                holder.textViewUserExpected.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserExpected.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewUserExpected.setText("Expected - No");
                holder.textViewUserExpected.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserExpected.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(), ColorProvider.ColorSecondaryText()));
            }

            holder.relativeLayoutUserImageMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getAbsenteeUserName());
                    launchNewIntent.putExtra("user_prime_id", getAbsenteeUserPrimeId());
                    launchNewIntent.putExtra("user_account_id", getAbsenteeUserAccountId());
                    launchNewIntent.putExtra("user_sub_account_type", getAbsenteeUserSubAccountType());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.linearLayoutAttendanceMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getAbsenteeUserIsStudent() > 1) {
                        Intent launchNewIntent = new Intent(view.getContext(), AttendanceDailyStudentsListActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", "");
                        launchNewIntent.putExtra("attendance_daily_id", getAttendanceId());
                        launchNewIntent.putExtra("attendance_taken", 1);
                        view.getContext().startActivity(launchNewIntent);
                    } else {
                        Intent launchNewIntent = new Intent(view.getContext(), AttendanceDailyEmployeesListActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", "");
                        launchNewIntent.putExtra("employee_attendance_daily_id", getAttendanceId());
                        launchNewIntent.putExtra("attendance_taken", 1);
                        view.getContext().startActivity(launchNewIntent);
                    }
                }
            });


            holder.linearLayoutTakeAttendanceStudentListAttendanceMain.setVisibility(View.VISIBLE);

            holder.textViewDayNumberAttendanceTag1.setText(String.valueOf(getAbsenteeDayTag1()));
            holder.textViewDayNumberAttendanceTag2.setText(String.valueOf(getAbsenteeDayTag2()));
            holder.textViewDayNumberAttendanceTag3.setText(String.valueOf(getAbsenteeDayTag3()));
            holder.textViewDayNumberAttendanceTag4.setText(String.valueOf(getAbsenteeDayTag4()));
            holder.textViewDayNumberAttendanceTag5.setText(String.valueOf(getAbsenteeDayTag5()));
            holder.textViewDayNumberAttendanceTag6.setText(String.valueOf(getAbsenteeDayTag6()));
            holder.textViewDayNumberAttendanceTag7.setText(String.valueOf(getAbsenteeDayTag7()));
            holder.textViewDayNumberAttendanceTag8.setText(String.valueOf(getAbsenteeDayTag8()));
            holder.textViewDayNumberAttendanceTag9.setText(String.valueOf(getAbsenteeDayTag9()));
            holder.textViewDayNumberAttendanceTag10.setText(String.valueOf(getAbsenteeDayTag10()));

            setAttendance(getAbsenteeDayAttendance1(), holder.textViewDayNumberAttendance1, holder.textViewDayNumberAttendanceTag1);
            setAttendance(getAbsenteeDayAttendance2(), holder.textViewDayNumberAttendance2, holder.textViewDayNumberAttendanceTag2);
            setAttendance(getAbsenteeDayAttendance3(), holder.textViewDayNumberAttendance3, holder.textViewDayNumberAttendanceTag3);
            setAttendance(getAbsenteeDayAttendance4(), holder.textViewDayNumberAttendance4, holder.textViewDayNumberAttendanceTag4);
            setAttendance(getAbsenteeDayAttendance5(), holder.textViewDayNumberAttendance5, holder.textViewDayNumberAttendanceTag5);
            setAttendance(getAbsenteeDayAttendance6(), holder.textViewDayNumberAttendance6, holder.textViewDayNumberAttendanceTag6);
            setAttendance(getAbsenteeDayAttendance7(), holder.textViewDayNumberAttendance7, holder.textViewDayNumberAttendanceTag7);
            setAttendance(getAbsenteeDayAttendance8(), holder.textViewDayNumberAttendance8, holder.textViewDayNumberAttendanceTag8);
            setAttendance(getAbsenteeDayAttendance9(), holder.textViewDayNumberAttendance9, holder.textViewDayNumberAttendanceTag9);
            setAttendance(getAbsenteeDayAttendance10(), holder.textViewDayNumberAttendance10, holder.textViewDayNumberAttendanceTag10);
        }

    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAbsenteeUserName() != null) {
            name = getAbsenteeUserName();
            Log.v(TAG, "filter called! " + getAbsenteeUserName().toLowerCase().trim().contains(constraint));
        }
        return (getAbsenteeUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayoutTakeAttendance;
        private RelativeLayout relativeLayoutCircleImageViewUser, relativeLayoutOuterTextViewAbbUser,
                relativeLayoutInnerTextViewAbbUser, relativeLayoutUserImageMain;
        private CircleImageView circleImageViewUserPic;

        private TextView textViewUserAbb, textViewRollNumber, textViewUserName, textViewUserExpected;

        private LinearLayout linearLayoutTakeAttendanceStudentListAttendanceMain, linearLayoutTakeAttendanceStudentListAttendance1, linearLayoutTakeAttendanceStudentListAttendance2,
                linearLayoutTakeAttendanceStudentListAttendance3, linearLayoutTakeAttendanceStudentListAttendance4, linearLayoutTakeAttendanceStudentListAttendance5,
                linearLayoutTakeAttendanceStudentListAttendance6, linearLayoutTakeAttendanceStudentListAttendance7, linearLayoutTakeAttendanceStudentListAttendance8,
                linearLayoutTakeAttendanceStudentListAttendance9, linearLayoutTakeAttendanceStudentListAttendance10,
                linearLayoutAttendanceMain;
        private TextView textViewDayNumberAttendance1, textViewDayNumberAttendance2, textViewDayNumberAttendance3, textViewDayNumberAttendance4,
                textViewDayNumberAttendance5, textViewDayNumberAttendance6, textViewDayNumberAttendance7, textViewDayNumberAttendance8, textViewDayNumberAttendance9,
                textViewDayNumberAttendance10, textViewUserSubTitle;

        private TextView textViewDayNumberAttendanceTag1, textViewDayNumberAttendanceTag2, textViewDayNumberAttendanceTag3, textViewDayNumberAttendanceTag4,
                textViewDayNumberAttendanceTag5, textViewDayNumberAttendanceTag6, textViewDayNumberAttendanceTag7, textViewDayNumberAttendanceTag8, textViewDayNumberAttendanceTag9,
                textViewDayNumberAttendanceTag10;

        private View viewDivider;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayoutTakeAttendance = view.findViewById(R.id.root_layout_take_attendance_student_list);

            this.relativeLayoutUserImageMain = view.findViewById(R.id.relative_layout_user_image_main);

            this.relativeLayoutCircleImageViewUser = view.findViewById(R.id.relative_layout_image_view_take_attendance_student_list_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_take_attendance_student_list_user_pic);

            this.relativeLayoutOuterTextViewAbbUser = view.findViewById(R.id.relative_layout_outer_text_view_take_attendance_student_list_user_abb);
            this.relativeLayoutInnerTextViewAbbUser = view.findViewById(R.id.relative_layout_inner_text_view_take_attendance_student_list_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_take_attendance_student_list_abb);

            this.textViewRollNumber = view.findViewById(R.id.text_view_take_attendance_student_list_roll_number);

            this.linearLayoutAttendanceMain = view.findViewById(R.id.linear_layout_attendance_main);

            this.textViewUserName = view.findViewById(R.id.text_view_take_attendance_student_list_user_name);
            this.textViewUserSubTitle = view.findViewById(R.id.text_user_sub_title);
            this.textViewUserExpected = view.findViewById(R.id.text_take_attendance_student_list_attendance_status);

            this.linearLayoutTakeAttendanceStudentListAttendanceMain = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_main);
            this.linearLayoutTakeAttendanceStudentListAttendance1 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_1);
            this.textViewDayNumberAttendance1 = view.findViewById(R.id.text_view_lecture_number_attendance_1);
            this.linearLayoutTakeAttendanceStudentListAttendance2 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_2);
            this.textViewDayNumberAttendance2 = view.findViewById(R.id.text_view_lecture_number_attendance_2);
            this.linearLayoutTakeAttendanceStudentListAttendance3 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_3);
            this.textViewDayNumberAttendance3 = view.findViewById(R.id.text_view_lecture_number_attendance_3);
            this.linearLayoutTakeAttendanceStudentListAttendance4 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_4);
            this.textViewDayNumberAttendance4 = view.findViewById(R.id.text_view_lecture_number_attendance_4);
            this.linearLayoutTakeAttendanceStudentListAttendance5 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_5);
            this.textViewDayNumberAttendance5 = view.findViewById(R.id.text_view_lecture_number_attendance_5);
            this.linearLayoutTakeAttendanceStudentListAttendance6 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_6);
            this.textViewDayNumberAttendance6 = view.findViewById(R.id.text_view_lecture_number_attendance_6);
            this.linearLayoutTakeAttendanceStudentListAttendance7 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_7);
            this.textViewDayNumberAttendance7 = view.findViewById(R.id.text_view_lecture_number_attendance_7);
            this.linearLayoutTakeAttendanceStudentListAttendance8 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_8);
            this.textViewDayNumberAttendance8 = view.findViewById(R.id.text_view_lecture_number_attendance_8);
            this.linearLayoutTakeAttendanceStudentListAttendance9 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_9);
            this.textViewDayNumberAttendance9 = view.findViewById(R.id.text_view_lecture_number_attendance_9);
            this.linearLayoutTakeAttendanceStudentListAttendance10 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_10);
            this.textViewDayNumberAttendance10 = view.findViewById(R.id.text_view_lecture_number_attendance_10);

            this.textViewDayNumberAttendanceTag1 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_1);
            this.textViewDayNumberAttendanceTag2 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_2);
            this.textViewDayNumberAttendanceTag3 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_3);
            this.textViewDayNumberAttendanceTag4 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_4);
            this.textViewDayNumberAttendanceTag5 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_5);
            this.textViewDayNumberAttendanceTag6 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_6);
            this.textViewDayNumberAttendanceTag7 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_7);
            this.textViewDayNumberAttendanceTag8 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_8);
            this.textViewDayNumberAttendanceTag9 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_9);
            this.textViewDayNumberAttendanceTag10 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_10);
            this.viewDivider = view.findViewById(R.id.view_divider);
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
        return "AttendanceDefaultersListSubItem[" + super.toString() + "]";
    }

}