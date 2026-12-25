package in.thinktek.aayaa.viewholder.location;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import in.thinktek.aayaa.ui.activity.LocateStudentActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersPrincipalActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStaffActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStudentActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersTeacherActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class LocationStudentListSubItem extends LocationStudentListAbstractModelItem<LocationStudentListSubItem.ChildViewHolder>
        implements ISectionable<LocationStudentListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = LocationStudentListSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public LocationStudentListSubItem(String id) {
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
        return R.layout.list_item_student_location;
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

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewLocateStudentUserName.setText(getStudentUserName());
            holder.textViewLocateStudentUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLocateStudentUserName.setTextColor(ContextCompat.getColor(
                    holder.textViewLocateStudentUserName.getContext(),
                    ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                holder.textViewClassDivisionTag.setVisibility(GONE);
            } else {
                holder.textViewClassDivisionTag.setVisibility(View.VISIBLE);
                holder.textViewClassDivisionTag.setText(getClassDivisionTag());
                holder.textViewClassDivisionTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewClassDivisionTag.setTextColor(ContextCompat.getColor(
                        holder.textViewClassDivisionTag.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }


            if (getIsInsideSchool() > 0) {
                holder.linearLayoutMainContent.setWeightSum(3.6f);
                holder.relativeLayoutDistanceTag.setVisibility(GONE);
            } else {
                holder.linearLayoutMainContent.setWeightSum(4f);
                holder.relativeLayoutDistanceTag.setVisibility(View.VISIBLE);
                holder.textViewLocateStudentDistance.setText(getDistanceTag());
                holder.textViewLocateStudentDistance.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLocateStudentDistance.setTextColor(ContextCompat.getColor(holder.textViewLocateStudentDistance.getContext(),
                        R.color.ColorWhite));
                holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.rounded_not_in_school));
            }

            String isExpected = "Yes";
            if (getStudentIsExpected() > 0) {
                isExpected = "Yes";
            } else {
                isExpected = "No";
            }

            holder.textViewLocateStudentUserExpected.setText("Expected - " + isExpected);
            holder.textViewLocateStudentUserExpected.setTypeface(mTypefaceSubHeading);
            holder.textViewClassDivisionTag.setTextColor(ContextCompat.getColor(holder.textViewClassDivisionTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewLocateStudentDistance.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLocateStudentDistance.setTextColor(ContextCompat.getColor(holder.textViewLocateStudentDistance.getContext(),
                    R.color.ColorWhite));

            switch (getAttendanceTag()) {
                case "l": {
                    holder.textViewLocateStudentDistance.setText("Marked as LATE");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_late));
                }
                break;

                case "p": {
                    holder.textViewLocateStudentDistance.setText("Marked as PRESENT");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_present));
                }
                break;

                case "a": {
                    holder.textViewLocateStudentDistance.setText("Marked as ABSENT");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_absent));
                }
                break;

                case "h": {
                    holder.textViewLocateStudentDistance.setText("HOLIDAY");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_holiday));
                }
                break;

                case "f": {
                    holder.textViewLocateStudentDistance.setText("Future");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_pending));
                }
                break;

                case "n": {
                    holder.textViewLocateStudentDistance.setText("NA");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_na));
                }
                break;

                default: {
                    holder.textViewLocateStudentDistance.setText("NA");
                    holder.textViewLocateStudentDistance.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.bg_bubble_attendance_na));
                }
                break;
            }

            if (getStudentUserHasImage() > 0) {
                holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(GONE);
                holder.textViewLevel2Abb.setVisibility(GONE);

                String imageLink = getStudentUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewLevel2Pic.getContext()).clear(
                            holder.circleImageViewLevel2Pic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLevel2Pic.setVisibility(GONE);
                holder.relativeLayoutLevel2Pic.setVisibility(GONE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                holder.textViewLevel2Abb.setText(getStudentUserAbb());
                holder.textViewLevel2Abb.setTypeface(mTypefaceHeading);
                holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            holder.relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);

            if (getIsStudents() > 0) {
                holder.textViewLevel1Abb.setText(getStudentRollNumber());
                holder.textViewLevel1Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
                holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            } else {
                holder.textViewLevel1Abb.setVisibility(View.GONE);
            }

            holder.linearLayoutLocateStudentListAttendanceMain.setWeightSum(getNumberOfLectures());
            holder.linearLayoutLocateStudentListAttendanceMain.setVisibility(View.VISIBLE);

            if (getNumberOfLectures() > 0) {
                holder.linearLayoutLocateStudentListAttendance1.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance1(), holder.textViewLectureNumberAttendance1, holder.textViewLectureNumberAttendanceTag1);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("1");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag1());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance1.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 1) {
                holder.linearLayoutLocateStudentListAttendance2.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance2(), holder.textViewLectureNumberAttendance2, holder.textViewLectureNumberAttendanceTag2);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("2");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag2());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance2.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 2) {
                holder.linearLayoutLocateStudentListAttendance3.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance3(), holder.textViewLectureNumberAttendance3, holder.textViewLectureNumberAttendanceTag3);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("3");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag3());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance3.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 3) {
                holder.linearLayoutLocateStudentListAttendance4.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance4(), holder.textViewLectureNumberAttendance4, holder.textViewLectureNumberAttendanceTag4);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("4");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag4());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance4.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 4) {
                holder.linearLayoutLocateStudentListAttendance5.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance5(), holder.textViewLectureNumberAttendance5, holder.textViewLectureNumberAttendanceTag5);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("5");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag5());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance5.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 5) {
                holder.linearLayoutLocateStudentListAttendance6.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance6(), holder.textViewLectureNumberAttendance6, holder.textViewLectureNumberAttendanceTag6);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("6");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag6());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance6.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 6) {
                holder.linearLayoutLocateStudentListAttendance7.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance7(), holder.textViewLectureNumberAttendance7, holder.textViewLectureNumberAttendanceTag7);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("7");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag7());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance7.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 7) {
                holder.linearLayoutLocateStudentListAttendance8.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance8(), holder.textViewLectureNumberAttendance8, holder.textViewLectureNumberAttendanceTag8);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("8");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag8());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance8.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 8) {
                holder.linearLayoutLocateStudentListAttendance9.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance9(), holder.textViewLectureNumberAttendance9, holder.textViewLectureNumberAttendanceTag9);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("9");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag9());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance9.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 9) {
                holder.linearLayoutLocateStudentListAttendance10.setVisibility(View.VISIBLE);
                setAttendance(getStudentLectureAttendance10(), holder.textViewLectureNumberAttendance10, holder.textViewLectureNumberAttendanceTag10);
                if (getIsStudents() > 0) {
                    holder.textViewLectureNumberAttendanceTag10.setText("10");
                } else {
                    holder.textViewLectureNumberAttendanceTag10.setText(getAttendanceEmployeeDayTag10());
                }
            } else {
                holder.linearLayoutLocateStudentListAttendance10.setVisibility(View.GONE);
            }

            holder.relativeLayoutUserImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getIsStudents() > 0) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getStudentUserName());
                        launchNewIntent.putExtra("student_id", getStudentId());
                        view.getContext().startActivity(launchNewIntent);
                    } else {
                        String userAccountType = General.getUserAccountTypeFromUserSubAccountType(getStudentUserSubAccountType());
                        switch (userAccountType.toLowerCase()) {
                            case "staff": {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStaffActivity.class);
                                launchNewIntent.putExtra("type", "edit");
                                launchNewIntent.putExtra("activity_title", getStudentUserName());
                                launchNewIntent.putExtra("staff_id", getStudentId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                            break;

                            case "teacher": {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersTeacherActivity.class);
                                launchNewIntent.putExtra("type", "update");
                                launchNewIntent.putExtra("activity_title", getStudentUserName());
                                launchNewIntent.putExtra("teacher_id", getStudentId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                            break;

                            case "principal": {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersPrincipalActivity.class);
                                launchNewIntent.putExtra("type", "update");
                                launchNewIntent.putExtra("activity_title", getStudentUserName());
                                launchNewIntent.putExtra("principal_id", getStudentId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                            break;
                        }
                    }
                }
            });

            holder.linearLayoutContent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), LocateStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getStudentUserName());
                    launchNewIntent.putExtra("user_account_id", getStudentId());
                    launchNewIntent.putExtra("user_lat", getUserLat());
                    launchNewIntent.putExtra("user_lan", getUserLan());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.relativeLayoutDistanceTag.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), LocateStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getStudentUserName());
                    launchNewIntent.putExtra("user_account_id", getStudentId());
                    launchNewIntent.putExtra("user_lat", getUserLat());
                    launchNewIntent.putExtra("user_lan", getUserLan());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStudentUserName() != null && getStudentUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewLocateStudentUserName, getStudentUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    private void setAttendance(String attendance,
                               TextView textViewDayNumberAttendance,
                               TextView textViewDayNumberAttendanceTag) {
        switch (attendance.toLowerCase()) {
            case "l": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_late);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_late));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "p": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_present);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_present));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "a": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_absent);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_absent));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "h": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_holiday);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_holiday));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "f": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_future));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "n": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_na);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            default: {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getStudentUserName() != null) {
            name = getStudentUserName();
            Log.v(TAG, "filter called! " + getStudentUserName().toLowerCase().trim().contains(constraint));
        }
        return (getStudentUserName() != null && name.toLowerCase().trim().contains(constraint));

    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewLocateStudentUserName, textViewClassDivisionTag, textViewLocateStudentUserExpected, textViewLocateStudentDistance;

        private LinearLayout rootLayout;

        public Context mContext;
        private LinearLayout linearLayoutLocateStudentListAttendanceMain, linearLayoutLocateStudentListAttendance1, linearLayoutLocateStudentListAttendance2,
                linearLayoutLocateStudentListAttendance3, linearLayoutLocateStudentListAttendance4, linearLayoutLocateStudentListAttendance5,
                linearLayoutLocateStudentListAttendance6, linearLayoutLocateStudentListAttendance7, linearLayoutLocateStudentListAttendance8,
                linearLayoutLocateStudentListAttendance9, linearLayoutLocateStudentListAttendance10;
        private TextView textViewLectureNumberAttendance1, textViewLectureNumberAttendance2, textViewLectureNumberAttendance3, textViewLectureNumberAttendance4,
                textViewLectureNumberAttendance5, textViewLectureNumberAttendance6, textViewLectureNumberAttendance7, textViewLectureNumberAttendance8, textViewLectureNumberAttendance9,
                textViewLectureNumberAttendance10;

        private LinearLayout linearLayoutLocateStudentListAttendanceTagMain;

        private TextView textViewLectureNumberAttendanceTag1, textViewLectureNumberAttendanceTag2, textViewLectureNumberAttendanceTag3, textViewLectureNumberAttendanceTag4,
                textViewLectureNumberAttendanceTag5, textViewLectureNumberAttendanceTag6, textViewLectureNumberAttendanceTag7, textViewLectureNumberAttendanceTag8, textViewLectureNumberAttendanceTag9,
                textViewLectureNumberAttendanceTag10;

        private RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
        private CircleImageView circleImageViewLevel2Pic;
        private RelativeLayout relativeLayoutOuterTextViewLevel2Abb,
                relativeLayoutInnerTextViewLevel2Abb;
        private TextView textViewLevel2Abb;

        private RelativeLayout relativeLayoutLevel1And3Main;
        private TextView textViewLevel1Abb;

        private TextView textViewAttendance;

        private RelativeLayout relativeLayoutDistanceTag;
        private LinearLayout linearLayoutContent;
        private LinearLayout linearLayoutMainContent;
        private RelativeLayout relativeLayoutUserImage;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout_student_location);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.relativeLayoutUserImage = view.findViewById(R.id.relative_layout_user_image);
            this.relativeLayoutLevel2PicMain = view.findViewById(R.id.relative_layout_level_2_pic_main);
            this.relativeLayoutLevel2Pic = view.findViewById(R.id.relative_layout_level_2_pic);
            this.circleImageViewLevel2Pic = view.findViewById(R.id.circle_image_view_level_2_pic);
            this.relativeLayoutOuterTextViewLevel2Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
            this.relativeLayoutInnerTextViewLevel2Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
            this.textViewLevel2Abb = view.findViewById(R.id.text_view_level_2_abb);

            this.relativeLayoutLevel1And3Main = view.findViewById(R.id.relative_layout_level_1_3_main);
            this.textViewLevel1Abb = view.findViewById(R.id.text_view_level_1_abb);

            this.linearLayoutContent = view.findViewById(R.id.linear_layout_content);
            this.textViewLocateStudentUserName = view.findViewById(R.id.text_view_student_location_user_name);
            this.textViewClassDivisionTag = view.findViewById(R.id.text_view_class_division_tag);
            this.textViewLocateStudentUserExpected = view.findViewById(R.id.text_view_student_location_user_expected);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

            this.relativeLayoutDistanceTag = view.findViewById(R.id.relative_layout_distance_tag);
            this.textViewLocateStudentDistance = view.findViewById(R.id.text_view_student_location_distance);

            this.linearLayoutLocateStudentListAttendanceMain = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_main);

            this.linearLayoutLocateStudentListAttendance1 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_1);
            this.textViewLectureNumberAttendance1 = view.findViewById(R.id.text_view_lecture_number_attendance_1);

            this.linearLayoutLocateStudentListAttendance2 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_2);
            this.textViewLectureNumberAttendance2 = view.findViewById(R.id.text_view_lecture_number_attendance_2);

            this.linearLayoutLocateStudentListAttendance3 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_3);
            this.textViewLectureNumberAttendance3 = view.findViewById(R.id.text_view_lecture_number_attendance_3);

            this.linearLayoutLocateStudentListAttendance4 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_4);
            this.textViewLectureNumberAttendance4 = view.findViewById(R.id.text_view_lecture_number_attendance_4);

            this.linearLayoutLocateStudentListAttendance5 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_5);
            this.textViewLectureNumberAttendance5 = view.findViewById(R.id.text_view_lecture_number_attendance_5);

            this.linearLayoutLocateStudentListAttendance6 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_6);
            this.textViewLectureNumberAttendance6 = view.findViewById(R.id.text_view_lecture_number_attendance_6);

            this.linearLayoutLocateStudentListAttendance7 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_7);
            this.textViewLectureNumberAttendance7 = view.findViewById(R.id.text_view_lecture_number_attendance_7);

            this.linearLayoutLocateStudentListAttendance8 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_8);
            this.textViewLectureNumberAttendance8 = view.findViewById(R.id.text_view_lecture_number_attendance_8);

            this.linearLayoutLocateStudentListAttendance9 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_9);
            this.textViewLectureNumberAttendance9 = view.findViewById(R.id.text_view_lecture_number_attendance_9);

            this.linearLayoutLocateStudentListAttendance10 = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_10);
            this.textViewLectureNumberAttendance10 = view.findViewById(R.id.text_view_lecture_number_attendance_10);

            this.linearLayoutLocateStudentListAttendanceTagMain = view.findViewById(R.id.linear_layout_student_location_student_list_attendance_tag_main);

            this.textViewLectureNumberAttendanceTag1 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_1);

            this.textViewLectureNumberAttendanceTag2 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_2);

            this.textViewLectureNumberAttendanceTag3 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_3);

            this.textViewLectureNumberAttendanceTag4 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_4);

            this.textViewLectureNumberAttendanceTag5 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_5);

            this.textViewLectureNumberAttendanceTag6 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_6);

            this.textViewLectureNumberAttendanceTag7 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_7);

            this.textViewLectureNumberAttendanceTag8 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_8);

            this.textViewLectureNumberAttendanceTag9 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_9);

            this.textViewLectureNumberAttendanceTag10 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_10);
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
        return "LocationStudentListSubItem[" + super.toString() + "]";
    }

}