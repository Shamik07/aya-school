package in.thinktek.aayaa.viewholder.timetable;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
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
import in.thinktek.aayaa.ui.activity.createEditView.timetable.CreateEditViewTimetableDailyActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableSchoolUpcomingSubItem extends TimetableSchoolUpcomingAbstractModelItem<TimetableSchoolUpcomingSubItem.ChildViewHolder>
        implements ISectionable<TimetableSchoolUpcomingSubItem.ChildViewHolder, IHeader>, IFilterable<String>{
    public static final String TAG = TimetableSchoolUpcomingSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public TimetableSchoolUpcomingSubItem(String id) {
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
        return R.layout.list_item_timetable_school_upcoming;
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
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            if (isNoLecturesFound()) {
                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.linearLayoutMainContent.setVisibility(View.GONE);
                holder.relativeLayoutNoLectures.setVisibility(View.VISIBLE);

                holder.textViewNoLectures.setText("No lectures found");
                holder.textViewNoLectures.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNoLectures.setTextColor(
                        ContextCompat.getColor(holder.textViewNoLectures.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewNoLectures.setMaxLines(1);
                holder.textViewNoLectures.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                holder.textViewNoLectures.setGravity(Gravity.START);
                holder.textViewNoLectures.setVisibility(View.VISIBLE);
            } else {
                holder.linearLayoutMainContent.setVisibility(View.VISIBLE);
                holder.relativeLayoutNoLectures.setVisibility(View.GONE);

                holder.relativeLayoutTeacherPicMain.setVisibility(View.VISIBLE);
                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));
                if (getIsBreak() > 0) {
                    holder.textViewTimeTableDivisionAbb.setVisibility(View.GONE);

                    holder.textViewTimeTableSubjectName.setText("Break");
                    holder.textViewTimeTableSubjectName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewTimeTableSubjectName.setTextColor(
                            ContextCompat.getColor(holder.textViewTimeTableSubjectName.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewTimeTableSubjectName.setMaxLines(1);
                    holder.textViewTimeTableSubjectName.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableSubjectName.setGravity(Gravity.START);
                    holder.textViewTimeTableSubjectName.setVisibility(View.VISIBLE);

                    holder.textViewTimeTableTeacher.setVisibility(View.GONE);
                    holder.textViewTimeTableChapterTitle.setVisibility(View.GONE);
                    holder.textViewTimeTableSessionTitle.setVisibility(View.GONE);

                    holder.circleImageViewTimeTableTeacherPic.setVisibility(View.GONE);
                    holder.relativeLayoutTimetableTeacherPic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewTimetableAbbTeacher.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewTimetableAbbTeacher.setVisibility(View.VISIBLE);
                    holder.textViewTimetableTeacherAbb.setVisibility(View.VISIBLE);

                    holder.textViewTimetableTeacherAbb.setText("Brk");
                    holder.textViewTimetableTeacherAbb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewTimetableTeacherAbb.setTextColor(
                            ContextCompat.getColor(holder.textViewTimetableTeacherAbb.getContext(), R.color.ColorWhite));
                    holder.textViewTimetableTeacherAbb.setBackground(
                            ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutInnerTextViewTimetableAbbTeacher.setBackground(
                            ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    if(getHasVideoLecture() > 0){
                        holder.appCompatImageViewVideoLectureStatus.setVisibility(View.VISIBLE);
                        if(getVideoLectureStatus() == 0){
                            holder.appCompatImageViewVideoLectureStatus.setImageDrawable(ContextCompat.getDrawable(holder.appCompatImageViewVideoLectureStatus.getContext(),
                                    R.drawable.video_lecture_up_coming_24dp));
                        }else if(getVideoLectureStatus() == 1){
                            holder.appCompatImageViewVideoLectureStatus.setImageDrawable(ContextCompat.getDrawable(holder.appCompatImageViewVideoLectureStatus.getContext(),
                                    R.drawable.video_lecture_on_going_24dp));
                        }else{
                            holder.appCompatImageViewVideoLectureStatus.setImageDrawable(ContextCompat.getDrawable(holder.appCompatImageViewVideoLectureStatus.getContext(),
                                    R.drawable.video_lecture_over_24dp));
                        }
                    }else{
                        holder.appCompatImageViewVideoLectureStatus.setVisibility(View.GONE);
                    }

                    holder.textViewTimeTableDivisionAbb.setVisibility(View.VISIBLE);
                    holder.textViewTimeTableDivisionAbb.setText(getDivisionAbb());
                    holder.textViewTimeTableDivisionAbb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewTimeTableDivisionAbb.setTextColor(
                            ContextCompat.getColor(holder.textViewTimeTableDivisionAbb.getContext(),
                            R.color.ColorWhite));
                    holder.textViewTimeTableDivisionAbb.setBackground(
                            ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                    holder.textViewTimeTableSubjectName.setText(getSubjectTitle() + " - " + getDivisionName());
                    holder.textViewTimeTableSubjectName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewTimeTableSubjectName.setTextColor(
                            ContextCompat.getColor(holder.textViewTimeTableSubjectName.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewTimeTableSubjectName.setMaxLines(1);
                    holder.textViewTimeTableSubjectName.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableSubjectName.setGravity(Gravity.START);
                    holder.textViewTimeTableSubjectName.setVisibility(View.VISIBLE);

                    holder.textViewTimeTableTeacher.setText("Teacher - " + getTeacherName());
                    holder.textViewTimeTableTeacher.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTimeTableTeacher.setTextColor(
                            ContextCompat.getColor(holder.textViewTimeTableTeacher.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.textViewTimeTableTeacher.setMaxLines(1);
                    holder.textViewTimeTableTeacher.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableTeacher.setGravity(Gravity.START);
                    holder.textViewTimeTableTeacher.setVisibility(View.VISIBLE);

                    holder.textViewTimeTableSessionNumber.setVisibility(View.VISIBLE);
                    holder.textViewTimeTableSessionNumber.setText("Session - " + String.valueOf(getSessionNumber()));
                    holder.textViewTimeTableSessionNumber.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTimeTableSessionNumber.setTextColor(
                            ContextCompat.getColor(holder.textViewTimeTableSessionNumber.getContext(),
                            ColorProvider.ColorSecondaryText()));
                    holder.textViewTimeTableSessionNumber.setMaxLines(1);
                    holder.textViewTimeTableSessionNumber.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableSessionNumber.setGravity(Gravity.START);

                    if (getTeacherHasImage() > 0) {
                        holder.circleImageViewTimeTableTeacherPic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutTimetableTeacherPic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewTimetableAbbTeacher.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewTimetableAbbTeacher.setVisibility(View.GONE);
                        holder.textViewTimetableTeacherAbb.setVisibility(View.GONE);

                        String imageLink = getTeacherImageLink();
                        Log.d("JSON", "imageLink Pre " + imageLink);
                        if (imageLink == null) {
                            imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                        }
                        imageLink = getTeacherImageLink();
                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewTimeTableTeacherPic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewTimeTableTeacherPic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewTimeTableTeacherPic.getContext()).clear(
                                    holder.circleImageViewTimeTableTeacherPic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewTimeTableTeacherPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        holder.circleImageViewTimeTableTeacherPic.setBorderColor(ContextCompat.getColor(
                                holder.circleImageViewTimeTableTeacherPic.getContext(),
                                ColorProvider.ColorPrimary("Teacher")));
                        holder.circleImageViewTimeTableTeacherPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewTimeTableTeacherPic.setVisibility(View.GONE);
                        holder.relativeLayoutTimetableTeacherPic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewTimetableAbbTeacher.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewTimetableAbbTeacher.setVisibility(View.VISIBLE);
                        holder.textViewTimetableTeacherAbb.setVisibility(View.VISIBLE);

                        holder.textViewTimetableTeacherAbb.setText(getTeacherAbb());
                        holder.textViewTimetableTeacherAbb.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewTimetableTeacherAbb.setTextColor(ContextCompat.getColor(
                                holder.textViewTimetableTeacherAbb.getContext(), R.color.ColorWhite));
                        holder.textViewTimetableTeacherAbb.setBackground(ContextCompat.getDrawable(
                                holder.textViewTimetableTeacherAbb.getContext(),
                                CircleProvider.ColorPrimary("Teacher")));
                        holder.relativeLayoutInnerTextViewTimetableAbbTeacher.setBackground(
                                ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                    }
                }

                if (getClassRoomSelected() > 0) {
                    holder.textViewTimeTableClassRoomName.setVisibility(View.VISIBLE);
                    holder.textViewTimeTableClassRoomName.setText("Room - " + getClassRoomTitle());
                    holder.textViewTimeTableClassRoomName.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTimeTableClassRoomName.setTextColor(ContextCompat.getColor(holder.textViewTimeTableClassRoomName.getContext(),
                            ColorProvider.ColorSecondaryText()));
                    holder.textViewTimeTableClassRoomName.setMaxLines(1);
                    holder.textViewTimeTableClassRoomName.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableClassRoomName.setGravity(Gravity.START);
                } else {
                    holder.textViewTimeTableClassRoomName.setVisibility(View.GONE);
                }

                if (getSessionCreated() > 0) {
                    holder.textViewTimeTableSessionTitle.setVisibility(View.VISIBLE);
                    holder.textViewTimeTableSessionTitle.setText("Session - " + getSessionTitle());
                    holder.textViewTimeTableSessionTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTimeTableSessionTitle.setTextColor(ContextCompat.getColor(holder.textViewTimeTableSessionTitle.getContext(),
                            ColorProvider.ColorSecondaryText()));
                    holder.textViewTimeTableSessionTitle.setMaxLines(1);
                    holder.textViewTimeTableSessionTitle.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableSessionTitle.setGravity(Gravity.START);
                } else {
                    holder.textViewTimeTableSessionTitle.setVisibility(View.GONE);
                }

                if (getChapterSelected() > 0) {
                    holder.textViewTimeTableChapterTitle.setVisibility(View.VISIBLE);
                    holder.textViewTimeTableChapterTitle.setText("Chapter - " + getChapterNumber() + " : " + getChapterTitle());
                    holder.textViewTimeTableChapterTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTimeTableChapterTitle.setTextColor(ContextCompat.getColor(holder.textViewTimeTableChapterTitle.getContext(),
                            ColorProvider.ColorSecondaryText()));
                    holder.textViewTimeTableChapterTitle.setMaxLines(1);
                    holder.textViewTimeTableChapterTitle.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    holder.textViewTimeTableChapterTitle.setGravity(Gravity.START);
                } else {
                    holder.textViewTimeTableChapterTitle.setVisibility(View.GONE);
                }

                holder.textViewTimeTableLectureStartTime.setVisibility(View.VISIBLE);
                holder.textViewTimeTableLectureStartTime.setText("From - " + getStartTime());
                holder.textViewTimeTableLectureStartTime.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTimeTableLectureStartTime.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureStartTime.getContext(), ColorProvider.ColorSecondaryText()));
                holder.textViewTimeTableLectureStartTime.setMaxLines(1);
                holder.textViewTimeTableLectureStartTime.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                holder.textViewTimeTableLectureStartTime.setGravity(Gravity.START);

                holder.textViewTimeTableLectureEndTime.setVisibility(View.VISIBLE);
                holder.textViewTimeTableLectureEndTime.setText("To - " + getEndTime());
                holder.textViewTimeTableLectureEndTime.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTimeTableLectureEndTime.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureEndTime.getContext(), ColorProvider.ColorSecondaryText()));
                holder.textViewTimeTableLectureEndTime.setMaxLines(1);
                holder.textViewTimeTableLectureEndTime.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                holder.textViewTimeTableLectureEndTime.setGravity(Gravity.START);

                holder.textViewTimeTableLectureNumber.setVisibility(View.VISIBLE);
                holder.textViewTimeTableLectureNumber.setText(getLectureNumber());
                holder.textViewTimeTableLectureNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTimeTableLectureNumber.setMaxLines(1);
                holder.textViewTimeTableLectureNumber.setGravity(Gravity.CENTER);
                holder.textViewTimeTableLectureNumber.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureNumber.getContext(),
                        R.color.ColorWhite));
                holder.textViewTimeTableLectureNumber.setBackground(ContextCompat.getDrawable(holder.textViewTimeTableLectureNumber.getContext(),
                        R.drawable.circle_attendance_present));

                if (getIsToday() > 0) {
                    holder.relativeLayoutTimetableLectureStatus.setVisibility(View.VISIBLE);
                    holder.textViewTimeTableLectureStatus.setVisibility(View.VISIBLE);
                    switch (getLectureState()) {
                        case 0: {
                            holder.textViewTimeTableLectureStatus.setText("Over");
                            holder.textViewTimeTableLectureStatus.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewTimeTableLectureStatus.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.color.ColorWhite));
                            holder.textViewTimeTableLectureStatus.setBackground(ContextCompat.getDrawable(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.drawable.rounded_urgency_level_casual));
                        }
                        break;

                        case 1: {
                            holder.textViewTimeTableLectureStatus.setText("Current");
                            holder.textViewTimeTableLectureStatus.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewTimeTableLectureStatus.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.color.ColorWhite));
                            holder.textViewTimeTableLectureStatus.setBackground(ContextCompat.getDrawable(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.drawable.rounded_background));
                        }
                        break;

                        case 2: {
                            holder.textViewTimeTableLectureStatus.setText("Future");
                            holder.textViewTimeTableLectureStatus.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewTimeTableLectureStatus.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.color.ColorWhite));
                            holder.textViewTimeTableLectureStatus.setBackground(ContextCompat.getDrawable(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.drawable.rounded_urgency_level_moderate));
                        }
                        break;

                        default: {
                            holder.textViewTimeTableLectureStatus.setText("Future");
                            holder.textViewTimeTableLectureStatus.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewTimeTableLectureStatus.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.color.ColorWhite));
                            holder.textViewTimeTableLectureStatus.setBackground(ContextCompat.getDrawable(holder.textViewTimeTableLectureStatus.getContext(),
                                    R.drawable.rounded_urgency_level_moderate));
                        }
                        break;
                    }
                } else {
                    holder.relativeLayoutTimetableLectureStatus.setVisibility(View.GONE);
                    holder.textViewTimeTableLectureStatus.setVisibility(View.GONE);
                }

                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewTimetableDailyActivity.class);
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", String.valueOf("Session " + getSessionNumber()) + " : " + getSubjectTitle() + " - " + getDivisionName());
                        launchNewIntent.putExtra("timetable_daily_id", getTimetableDailyId());
                        launchNewIntent.putExtra("timetable_type", "teacher");
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTimeTableSubjectName, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setTimetableUpcomingAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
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

        private TextView textViewTimetableTeacherAbb, textViewTimeTableDivisionAbb, textViewTimeTableSubjectName,
                textViewTimeTableTeacher, textViewTimeTableClassRoomName, textViewTimeTableSessionNumber, textViewTimeTableChapterTitle,
                textViewTimeTableSessionTitle, textViewTimeTableLectureStatus;
        private TextView textViewTimeTableLectureStartTime, textViewTimeTableLectureEndTime, textViewTimeTableLectureNumber, textViewNoLectures;
        private LinearLayout rootLayout, linearLayoutTimetableLectureTimes;
        private CircleImageView circleImageViewTimeTableTeacherPic;
        private RelativeLayout relativeLayoutTeacherPicMain, relativeLayoutTimetableLectureStatus,
                relativeLayoutTimetableTeacherPic, relativeLayoutOuterTextViewTimetableAbbTeacher,
                relativeLayoutInnerTextViewTimetableAbbTeacher, relativeLayoutTimetableLectureNumber,
                relativeLayoutNoLectures;
        public Context mContext;
        private View viewDivider;
        private LinearLayout linearLayoutMainContent;
        private AppCompatImageView appCompatImageViewVideoLectureStatus;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout);

            this.relativeLayoutNoLectures = (RelativeLayout) view.findViewById(R.id.relative_layout_main_no_lectures);
            this.textViewNoLectures = (TextView) view.findViewById(R.id.text_view_no_lectures);

            this.linearLayoutMainContent = (LinearLayout) view.findViewById(R.id.linear_layout_main_content);

            this.relativeLayoutTeacherPicMain = (RelativeLayout) view.findViewById(R.id.relative_layout_teacher_pic_main);

            this.relativeLayoutTimetableTeacherPic = (RelativeLayout) view.findViewById(R.id.relative_layout_timetable_teacher_pic);
            this.circleImageViewTimeTableTeacherPic = (CircleImageView) view.findViewById(R.id.circle_image_view_timetable_teacher_pic);

            this.relativeLayoutOuterTextViewTimetableAbbTeacher = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_timetable_abb_teacher);
            this.relativeLayoutInnerTextViewTimetableAbbTeacher = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_timetable_abb_teacher);
            this.textViewTimetableTeacherAbb = (TextView) view.findViewById(R.id.text_view_timetable_abb_teacher);

            this.textViewTimeTableDivisionAbb = (TextView) view.findViewById(R.id.text_view_timetable_division_abb);

            this.textViewTimeTableSubjectName = (TextView) view.findViewById(R.id.text_view_timetable_subject_name);
            this.textViewTimeTableTeacher = (TextView) view.findViewById(R.id.text_view_timetable_teacher_name);
            this.textViewTimeTableClassRoomName = (TextView) view.findViewById(R.id.text_view_timetable_class_room_name);
            this.textViewTimeTableSessionNumber = (TextView) view.findViewById(R.id.text_view_timetable_session_number);
            this.textViewTimeTableChapterTitle = (TextView) view.findViewById(R.id.text_view_timetable_chapter_title);
            this.textViewTimeTableSessionTitle = (TextView) view.findViewById(R.id.text_view_timetable_session_title);

            this.linearLayoutTimetableLectureTimes = view.findViewById(R.id.linear_layout_timetable_lecture_times);
            this.textViewTimeTableLectureStartTime = (TextView) view.findViewById(R.id.text_view_timetable_lecture_time_start);
            this.textViewTimeTableLectureEndTime = (TextView) view.findViewById(R.id.text_view_timetable_lecture_time_end);

            this.relativeLayoutTimetableLectureNumber = view.findViewById(R.id.relative_layout_timetable_lecture_number);
            this.textViewTimeTableLectureNumber = (TextView) view.findViewById(R.id.text_view_timetable_lecture_number);
            this.viewDivider = (View) view.findViewById(R.id.view_divider);

            this.relativeLayoutTimetableLectureStatus = view.findViewById(R.id.relative_layout_timetable_lecture_status);
            this.textViewTimeTableLectureStatus = (TextView) view.findViewById(R.id.text_view_timetable_lecture_status);

            this.appCompatImageViewVideoLectureStatus = (AppCompatImageView) view.findViewById(R.id.app_compact_image_view_video_lecture_status);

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
        return "TimetableSchoolUpcomingSubItem[" + super.toString() + "]";
    }

}