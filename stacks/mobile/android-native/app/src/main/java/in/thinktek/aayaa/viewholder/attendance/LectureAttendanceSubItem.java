package in.thinktek.aayaa.viewholder.attendance;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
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
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewHolidayActivity;
import in.thinktek.aayaa.ui.activity.list.attendance.AttendanceHourlyEmployeesListActivity;
import in.thinktek.aayaa.ui.activity.list.attendance.AttendancePeriodStudentsListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class LectureAttendanceSubItem extends LectureAttendanceAbstractModelItem<LectureAttendanceSubItem.ChildViewHolder>
        implements ISectionable<LectureAttendanceSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = LectureAttendanceSubItem.class.getSimpleName();

    private IHeader header;

    public LectureAttendanceSubItem(String id) {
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
        return R.layout.list_item_take_period_attendance;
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
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAttendanceTitle() != null && getAttendanceTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTakeAttendanceSessionTitle, getAttendanceTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayoutTakeAttendance.setVisibility(getLectureAttendanceRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayoutTakeAttendance.getVisibility() == View.VISIBLE) {
            holder.rootLayoutTakeAttendance.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayoutTakeAttendance.getContext(),
                    ColorProvider.ColorCardBackground()));

            if (isNoAttendanceFound()) {
                holder.linearLayoutMainContent.setVisibility(View.GONE);
                holder.linearLayoutHoliday.setVisibility(View.GONE);
                holder.relativeLayoutMainNoAttendance.setVisibility(View.VISIBLE);

                holder.textViewNoAttendance.setText("No attendance records found");
                holder.textViewNoAttendance.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNoAttendance.setTextColor(ContextCompat.getColor(holder.textViewNoAttendance.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewNoAttendance.setMaxLines(1);
                holder.textViewNoAttendance.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                holder.textViewNoAttendance.setGravity(Gravity.START);
                holder.textViewNoAttendance.setVisibility(View.VISIBLE);
            } else if (getIsHoliday() > 0) {
                holder.linearLayoutMainContent.setVisibility(View.GONE);
                holder.linearLayoutHoliday.setVisibility(View.VISIBLE);
                holder.relativeLayoutMainNoAttendance.setVisibility(View.GONE);

                holder.textViewTitleHoliday.setText(getHolidayTitle());
                holder.textViewTitleHoliday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewTitleHoliday.setTextColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));

                if (getHolidayHasImage() > 0) {
                    holder.squareLayoutPicHoliday.setVisibility(View.VISIBLE);
                    holder.imageViewPicHoliday.setVisibility(View.VISIBLE);

                    String imageLink = getHolidayImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewPicHoliday);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewPicHoliday);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.imageViewPicHoliday.getContext()).clear(
                                holder.imageViewPicHoliday.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.imageViewPicHoliday.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                } else {
                    holder.squareLayoutPicHoliday.setVisibility(View.GONE);
                    holder.imageViewPicHoliday.setVisibility(View.GONE);
                }

                if (getHolidayIconHasImage() > 0) {
                    holder.relativeLayoutCircleImageViewUserHoliday.setVisibility(View.VISIBLE);
                    holder.circleImageViewUserPicHoliday.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewAbbUserHoliday.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setVisibility(View.GONE);
                    holder.textViewUserAbbHoliday.setVisibility(View.GONE);

                    String imageLink = getHolidayIconImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewUserPicHoliday);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewUserPicHoliday);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewUserPicHoliday.getContext()).clear(
                                holder.circleImageViewUserPicHoliday.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewUserPicHoliday.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewUserPicHoliday.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewUserPicHoliday.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.relativeLayoutCircleImageViewUserHoliday.setVisibility(View.GONE);
                    holder.circleImageViewUserPicHoliday.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewAbbUserHoliday.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setVisibility(View.VISIBLE);
                    holder.textViewUserAbbHoliday.setVisibility(View.VISIBLE);

                    holder.textViewUserAbbHoliday.setText(getHolidayIconAbb());
                    holder.textViewUserAbbHoliday.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewUserAbbHoliday.setTextColor(ContextCompat.getColor(holder.textViewUserAbbHoliday.getContext(), R.color.ColorWhite));

                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewUserAbbHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                holder.textViewFromDateHoliday.setText("From - " + getHolidayFromDate());
                holder.textViewFromDateHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFromDateHoliday.setTextColor(ContextCompat.getColor(
                        holder.textViewFromDateHoliday.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewToDateHoliday.setText("To - " + getHolidayToDate());
                holder.textViewToDateHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewToDateHoliday.setTextColor(ContextCompat.getColor(
                        holder.textViewToDateHoliday.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewNumberOfDaysHoliday.setText(getHolidayNumberOfDays());
                holder.textViewNumberOfDaysHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfDaysHoliday.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfDaysHoliday.getContext(), R.color.ColorWhite));

                holder.textViewDescriptionHoliday.setText(getHolidayDescription());
                holder.textViewDescriptionHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescriptionHoliday.setTextColor(ContextCompat.getColor(
                        holder.textViewDescriptionHoliday.getContext(), ColorProvider.ColorSecondaryText()));

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                            launchNewIntent.putExtra("type", "update");
                            launchNewIntent.putExtra("activity_title", getHolidayTitle());
                            launchNewIntent.putExtra("holiday_id", getHolidayId());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                } else {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                            launchNewIntent.putExtra("type", "view");
                            launchNewIntent.putExtra("activity_title", getHolidayTitle());
                            launchNewIntent.putExtra("holiday_id", getHolidayId());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }
            } else {
                holder.linearLayoutMainContent.setVisibility(View.VISIBLE);
                holder.linearLayoutHoliday.setVisibility(View.GONE);
                holder.relativeLayoutMainNoAttendance.setVisibility(View.GONE);

                holder.textViewTakeAttendanceSessionTitle.setText(getAttendanceTitle());
                holder.textViewTakeAttendanceSessionTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTakeAttendanceSessionTitle.setTextColor(ContextCompat.getColor(
                        holder.textViewTakeAttendanceSessionTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                if (isForStudents()) {
                    holder.textViewSubjectTitle.setText("Subject - " + getSubjectTitle() + "\nNumber of students - " + getAttendanceTotal());
                    holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewPeriodNumber.setText(getPeriodNumber());
                    holder.textViewPeriodNumber.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewPeriodNumber.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                            ColorProvider.ColorSecondaryText()));
                } else {
                    holder.textViewSubjectTitle.setText("Number of employees - " + String.valueOf(getAttendanceTotal()));
                    holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewPeriodNumber.setText(getDateTag());
                    holder.textViewPeriodNumber.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewPeriodNumber.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                            ColorProvider.ColorSecondaryText()));
                }


                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                        holder.textViewTakeAttendanceSessionTitle.getContext(), ColorProvider.ColorBackground()));

                if (getIsToday() > 0) {
                    holder.linearLayoutTakeAttendancePreAttendance.setVisibility(View.VISIBLE);

                    holder.textViewTakeAttendanceTimeStart.setText("From - " + getAttendanceTimeStart());
                    holder.textViewTakeAttendanceTimeStart.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTakeAttendanceTimeStart.setTextColor(ContextCompat.getColor(
                            holder.textViewTakeAttendanceTimeStart.getContext(), ColorProvider.ColorPrimaryText()));

                    holder.textViewTakeAttendanceTimeEnd.setText("To - " + getAttendanceTimeEnd());
                    holder.textViewTakeAttendanceTimeEnd.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTakeAttendanceTimeEnd.setTextColor(ContextCompat.getColor(
                            holder.textViewTakeAttendanceTimeEnd.getContext(), ColorProvider.ColorPrimaryText()));

                    if (getAttendanceTaken() > 0) {
                        holder.imageViewTakeAttendanceDone.setImageDrawable(ContextCompat.getDrawable(
                                holder.imageViewTakeAttendanceDone.getContext(), R.drawable.ic_request_approved_24dp));
                        holder.linearLayoutTakeAttendancePostAttendance.setVisibility(View.VISIBLE);

                        holder.textViewTakeAttendancePresentCount.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendancePresentCount.setText(String.valueOf(getAttendancePresent()));
                        holder.textViewTakeAttendancePresentCount.setBackground(ContextCompat.getDrawable(
                                holder.textViewTakeAttendancePresentCount.getContext(), R.drawable.circle_attendance_present));
                        holder.textViewTakeAttendancePresentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                        holder.textViewTakeAttendanceAbsentCount.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendanceAbsentCount.setText(String.valueOf(getAttendanceAbsent()));
                        holder.textViewTakeAttendanceAbsentCount.setBackground(ContextCompat.getDrawable(
                                holder.textViewTakeAttendanceAbsentCount.getContext(), R.drawable.circle_attendance_absent));
                        holder.textViewTakeAttendanceAbsentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                        holder.textViewTakeAttendancePresentCountTag.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendancePresentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTakeAttendanceAbsentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);

                        holder.textViewTakeAttendancePresentCountTag.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendancePresentCountTag.setTextColor(ContextCompat.getColor(
                                holder.textViewTakeAttendancePresentCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                        holder.textViewTakeAttendanceAbsentCountTag.setTextColor(ContextCompat.getColor(
                                holder.textViewTakeAttendanceAbsentCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                    } else {
                        holder.linearLayoutTakeAttendancePostAttendance.setVisibility(View.GONE);
                        holder.imageViewTakeAttendanceDone.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTakeAttendanceDone.getContext(), R.drawable.ic_warning_yellow_24dp));
                    }
                } else {
                    holder.linearLayoutTakeAttendancePreAttendance.setVisibility(View.GONE);
                    holder.linearLayoutTakeAttendancePostAttendance.setVisibility(View.VISIBLE);

                    holder.textViewTakeAttendancePresentCount.setText(String.valueOf(getAttendancePresent()));
                    holder.textViewTakeAttendancePresentCount.setBackground(ContextCompat.getDrawable(
                            holder.textViewTakeAttendancePresentCount.getContext(), R.drawable.circle_attendance_present));
                    holder.textViewTakeAttendancePresentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.textViewTakeAttendanceAbsentCount.setText(String.valueOf(getAttendanceAbsent()));
                    holder.textViewTakeAttendanceAbsentCount.setBackground(ContextCompat.getDrawable(
                            holder.textViewTakeAttendanceAbsentCount.getContext(), R.drawable.circle_attendance_absent));
                    holder.textViewTakeAttendanceAbsentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.textViewTakeAttendancePresentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTakeAttendanceAbsentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.textViewTakeAttendancePresentCountTag.setTextColor(ContextCompat.getColor(
                            holder.textViewTakeAttendancePresentCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                    holder.textViewTakeAttendanceAbsentCountTag.setTextColor(ContextCompat.getColor(
                            holder.textViewTakeAttendanceAbsentCountTag.getContext(), ColorProvider.ColorPrimaryText()));

                    if (getAttendanceTaken() > 0) {
                        holder.imageViewTakeAttendanceDone.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTakeAttendanceDone.getContext(), R.drawable.ic_request_approved_24dp));
                        holder.linearLayoutTakeAttendancePostAttendance.setVisibility(View.VISIBLE);
                    } else {
                        holder.imageViewTakeAttendanceDone.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTakeAttendanceDone.getContext(), R.drawable.ic_request_denied_24dp));
                        holder.linearLayoutTakeAttendancePostAttendance.setVisibility(View.GONE);
                    }
                }

                if (isForStudents()) {
                    if (getDivisionHasImage() > 0) {
                        holder.relativeLayoutImageViewTakeAttendanceDivisionPic.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendanceDivisionAbb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewTakeAttendanceDivisionAbb.setVisibility(View.GONE);
                        holder.relativeLayoutOuterTextViewTakeAttendanceDivisionAbb.setVisibility(View.GONE);

                        String imageLink = getDivisionImageLink();
                        if (imageLink != null) {
                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewTakeAttendanceUserPic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewTakeAttendanceUserPic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewTakeAttendanceUserPic.getContext()).clear(
                                    holder.circleImageViewTakeAttendanceUserPic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewTakeAttendanceUserPic.setImageResource(
                                    R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        holder.circleImageViewTakeAttendanceUserPic.setBorderColor(
                                ContextCompat.getColor(holder.itemView.getContext(),
                                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        holder.circleImageViewTakeAttendanceUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.relativeLayoutImageViewTakeAttendanceDivisionPic.setVisibility(View.GONE);
                        holder.relativeLayoutOuterTextViewTakeAttendanceDivisionAbb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewTakeAttendanceDivisionAbb.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendanceDivisionAbb.setVisibility(View.VISIBLE);
                        holder.textViewTakeAttendanceDivisionAbb.setText(getDivisionAbb());
                        holder.textViewTakeAttendanceDivisionAbb.setTypeface(AppConstants.mTypefaceSubHeading);

                        holder.relativeLayoutInnerTextViewTakeAttendanceDivisionAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        holder.textViewTakeAttendanceDivisionAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }
                } else {
                    holder.relativeLayoutImageViewTakeAttendanceDivisionPic.setVisibility(View.GONE);
                    holder.relativeLayoutOuterTextViewTakeAttendanceDivisionAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewTakeAttendanceDivisionAbb.setVisibility(View.VISIBLE);
                    holder.textViewTakeAttendanceDivisionAbb.setVisibility(View.VISIBLE);
                    holder.textViewTakeAttendanceDivisionAbb.setText(getHourOfAttendance());
                    holder.textViewTakeAttendanceDivisionAbb.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.relativeLayoutInnerTextViewTakeAttendanceDivisionAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewTakeAttendanceDivisionAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }


                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (isForStudents()) {
                            Intent launchNewIntent = new Intent(view.getContext(), AttendancePeriodStudentsListActivity.class);
                            launchNewIntent.putExtra("type", "view");
                            launchNewIntent.putExtra("activity_title", getAttendanceTitle());
                            launchNewIntent.putExtra("attendance_period_id", getAttendanceLectureId());
                            launchNewIntent.putExtra("attendance_taken", getAttendanceTaken());
                            view.getContext().startActivity(launchNewIntent);
                        } else {
                            Intent launchNewIntent = new Intent(view.getContext(), AttendanceHourlyEmployeesListActivity.class);
                            launchNewIntent.putExtra("type", "view");
                            launchNewIntent.putExtra("activity_title", getAttendanceTitle());
                            launchNewIntent.putExtra("employee_attendance_hourly_id", getAttendanceLectureId());
                            launchNewIntent.putExtra("attendance_taken", getAttendanceTaken());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    }
                });
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAttendanceTitle() != null) {
            name = getAttendanceTitle();
            Log.v(TAG, "filter called! " + getAttendanceTitle().toLowerCase().trim().contains(constraint));
        }
        return (getAttendanceTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewTakeAttendanceSessionTitle, textViewTakeAttendanceDivisionAbb,
                textViewTakeAttendanceTimeStart, textViewTakeAttendanceTimeEnd,
                textViewTakeAttendancePresentCountTag, textViewTakeAttendanceAbsentCountTag,
                textViewTakeAttendancePresentCount, textViewTakeAttendanceAbsentCount;
        private CircleImageView circleImageViewTakeAttendanceUserPic;
        private ImageView imageViewTakeAttendanceDone, imageViewPicHoliday;
        private RelativeLayout relativeLayoutImageViewTakeAttendanceDivisionPic, relativeLayoutOuterTextViewTakeAttendanceDivisionAbb,
                relativeLayoutInnerTextViewTakeAttendanceDivisionAbb;
        private LinearLayout rootLayoutTakeAttendance, linearLayoutTakeAttendancePreAttendance,
                linearLayoutTakeAttendancePostAttendance;
        private View viewDivider;

        private LinearLayout linearLayoutMainAttendance, linearLayoutHoliday, linearLayoutMainContent;
        private SquareLayout squareLayoutPicHoliday;
        private RelativeLayout relativeLayoutCircleImageViewUserHoliday, relativeLayoutOuterTextViewAbbUserHoliday,
                relativeLayoutInnerTextViewAbbUserHoliday, relativeLayoutMainNoHolidays, relativeLayoutMainNoAttendance;
        private CircleImageView circleImageViewUserPicHoliday;
        private TextView textViewUserAbbHoliday, textViewNumberOfDaysHoliday, textViewTitleHoliday,
                textViewFromDateHoliday, textViewToDateHoliday, textViewDescriptionHoliday, textViewNoAttendance,
                textViewSubjectTitle, textViewPeriodNumber;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayoutTakeAttendance = view.findViewById(R.id.root_layout_take_attendance);

            this.linearLayoutMainAttendance = view.findViewById(R.id.linear_layout_main_attendance);
            this.linearLayoutHoliday = view.findViewById(R.id.linear_layout_holiday);
            this.squareLayoutPicHoliday = view.findViewById(R.id.square_layout_pic_holiday);
            this.imageViewPicHoliday = view.findViewById(R.id.image_view_pic_holiday);

            this.relativeLayoutCircleImageViewUserHoliday = view.findViewById(R.id.relative_layout_circle_image_view_user_holiday);
            this.circleImageViewUserPicHoliday = view.findViewById(R.id.circle_image_view_user_pic_holiday);

            this.relativeLayoutOuterTextViewAbbUserHoliday = view.findViewById(R.id.relative_layout_outer_text_view_user_abb_holiday);
            this.relativeLayoutInnerTextViewAbbUserHoliday = view.findViewById(R.id.relative_layout_inner_text_view_user_abb_holiday);
            this.textViewUserAbbHoliday = view.findViewById(R.id.text_view_user_abb_holiday);

            this.textViewNumberOfDaysHoliday = view.findViewById(R.id.text_view_number_of_days_holiday);

            this.relativeLayoutMainNoAttendance = view.findViewById(R.id.relative_layout_main_no_attendance);
            this.textViewNoAttendance = view.findViewById(R.id.text_view_no_attendance);

            this.textViewTitleHoliday = view.findViewById(R.id.text_view_title_holiday);
            this.textViewFromDateHoliday = view.findViewById(R.id.text_view_start_date_holiday);
            this.textViewToDateHoliday = view.findViewById(R.id.text_view_end_date_holiday);
            this.textViewDescriptionHoliday = view.findViewById(R.id.text_view_description_holiday);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.circleImageViewTakeAttendanceUserPic = view.findViewById(R.id.circle_image_view_take_attendance_division_pic);
            this.relativeLayoutImageViewTakeAttendanceDivisionPic = view.findViewById(R.id.relative_layout_image_view_take_attendance_division_pic);
            this.relativeLayoutOuterTextViewTakeAttendanceDivisionAbb = view.findViewById(R.id.relative_layout_outer_text_view_take_attendance_division_abb);
            this.relativeLayoutInnerTextViewTakeAttendanceDivisionAbb = view.findViewById(R.id.relative_layout_inner_text_view_take_attendance_division_abb);
            this.textViewTakeAttendanceDivisionAbb = view.findViewById(R.id.text_view_take_attendance_division_abb);
            this.textViewTakeAttendanceSessionTitle = view.findViewById(R.id.text_view_take_attendance_session_title);
            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
            this.linearLayoutTakeAttendancePreAttendance = view.findViewById(R.id.linear_layout_take_attendance_pre_attendance);
            this.linearLayoutTakeAttendancePostAttendance = view.findViewById(R.id.linear_layout_take_attendance_post_attendance);
            this.textViewTakeAttendanceTimeStart = view.findViewById(R.id.text_view_take_attendance_time_start);
            this.textViewTakeAttendanceTimeEnd = view.findViewById(R.id.text_view_take_attendance_time_end);
            this.textViewTakeAttendancePresentCountTag = view.findViewById(R.id.text_view_take_attendance_present_count_tag);
            this.textViewTakeAttendancePresentCount = view.findViewById(R.id.text_view_take_attendance_present_count);
            this.textViewTakeAttendanceAbsentCountTag = view.findViewById(R.id.text_view_take_attendance_absent_count_tag);
            this.textViewTakeAttendanceAbsentCount = view.findViewById(R.id.text_view_take_attendance_absent_count);
            this.imageViewTakeAttendanceDone = view.findViewById(R.id.image_view_take_attendance_done);
            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
            this.textViewPeriodNumber = view.findViewById(R.id.text_view_period_number);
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
        return "AttendanceStudentLectureSubItem[" + super.toString() + "]";
    }

}