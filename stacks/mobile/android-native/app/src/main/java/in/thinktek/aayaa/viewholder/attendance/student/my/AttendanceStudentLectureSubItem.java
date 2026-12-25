package in.thinktek.aayaa.viewholder.attendance.student.my;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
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
import in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewSessionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentLectureSubItem extends AttendanceStudentLectureAbstractModelItem<AttendanceStudentLectureSubItem.ChildViewHolder>
        implements ISectionable<AttendanceStudentLectureSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AttendanceStudentLectureSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AttendanceStudentLectureSubItem(String id) {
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
        return R.layout.list_item_student_lecture_attendance;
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
                    FlexibleUtils.highlightText(holder.textViewSessionTitle, getAttendanceTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.linearLayoutMainContent.setVisibility(View.VISIBLE);

            holder.textViewSessionTitle.setText(getAttendanceTitle());
            holder.textViewSessionTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSessionTitle.setTextColor(ContextCompat.getColor(holder.textViewSessionTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewSubjectTitle.setText("Subject - " + getSubjectTitle() + "\nNumber of students - " + getAttendanceTotal());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTeacherName.setText("Teacher - " + getTeacherName());
            holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                    ColorProvider.ColorUserPrimaryText("Teacher")));

            holder.textViewPeriodNumber.setText(getPeriodNumber());
            holder.textViewPeriodNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPeriodNumber.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getAttendanceTaken() > 0) {
                switch (getAttendanceState()) {
                    case 0: {
                        holder.textViewAttendance.setText("Absent");
                        holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                R.drawable.bg_bubble_attendance_absent));
                    }
                    break;

                    case 1: {
                        holder.textViewAttendance.setText("Present");
                        holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                R.drawable.bg_bubble_attendance_present));
                    }
                    break;

                    case 2: {
                        if (getLateBy().equalsIgnoreCase("")) {
                            holder.textViewAttendance.setText("Late");
                        } else {
                            holder.textViewAttendance.setText("Late - By " + getLateBy());
                        }

                        holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                R.drawable.bg_bubble_attendance_late));
                    }
                    break;
                }
            } else {
                holder.textViewAttendance.setText("Pending");
                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                        R.drawable.bg_bubble_attendance_pending));
            }

            holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                    R.color.ColorWhite));

            if (getIsToday() > 0) {
                holder.linearLayoutPreAttendance.setVisibility(View.VISIBLE);

                holder.textViewTimeStart.setText("From - " + getAttendanceTimeStart());
                holder.textViewTimeStart.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTimeStart.setTextColor(ContextCompat.getColor(
                        holder.textViewTimeStart.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewTimeEnd.setText("To - " + getAttendanceTimeEnd());
                holder.textViewTimeEnd.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTimeEnd.setTextColor(ContextCompat.getColor(
                        holder.textViewTimeEnd.getContext(), ColorProvider.ColorPrimaryText()));

                if (getAttendanceTaken() > 0) {
                    holder.imageViewDone.setImageDrawable(ContextCompat.getDrawable(
                            holder.imageViewDone.getContext(), R.drawable.ic_request_approved_24dp));
                    holder.linearLayoutPostAttendance.setVisibility(View.VISIBLE);

                    holder.textViewPresentCount.setVisibility(View.VISIBLE);
                    holder.textViewPresentCount.setText(String.valueOf(getAttendancePresent()));
                    holder.textViewPresentCount.setBackground(ContextCompat.getDrawable(
                            holder.textViewPresentCount.getContext(), R.drawable.circle_attendance_present));
                    holder.textViewPresentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.textViewAbsentCount.setVisibility(View.VISIBLE);
                    holder.textViewAbsentCount.setText(String.valueOf(getAttendanceAbsent()));
                    holder.textViewAbsentCount.setBackground(ContextCompat.getDrawable(
                            holder.textViewAbsentCount.getContext(), R.drawable.circle_attendance_absent));
                    holder.textViewAbsentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.textViewPresentCountTag.setVisibility(View.VISIBLE);
                    holder.textViewPresentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewAbsentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.textViewPresentCountTag.setVisibility(View.VISIBLE);
                    holder.textViewPresentCountTag.setTextColor(ContextCompat.getColor(
                            holder.textViewPresentCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                    holder.textViewAbsentCountTag.setTextColor(ContextCompat.getColor(
                            holder.textViewAbsentCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                } else {
                    holder.linearLayoutPostAttendance.setVisibility(View.GONE);
                    holder.imageViewDone.setImageDrawable(ContextCompat.getDrawable(holder.imageViewDone.getContext(), R.drawable.ic_warning_yellow_24dp));
                }
            } else {
                holder.linearLayoutPreAttendance.setVisibility(View.GONE);
                holder.linearLayoutPostAttendance.setVisibility(View.VISIBLE);

                holder.textViewPresentCount.setText(String.valueOf(getAttendancePresent()));
                holder.textViewPresentCount.setBackground(ContextCompat.getDrawable(
                        holder.textViewPresentCount.getContext(), R.drawable.circle_attendance_present));
                holder.textViewPresentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewAbsentCount.setText(String.valueOf(getAttendanceAbsent()));
                holder.textViewAbsentCount.setBackground(ContextCompat.getDrawable(
                        holder.textViewAbsentCount.getContext(), R.drawable.circle_attendance_absent));
                holder.textViewAbsentCount.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewPresentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAbsentCountTag.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewPresentCountTag.setTextColor(ContextCompat.getColor(
                        holder.textViewPresentCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                holder.textViewAbsentCountTag.setTextColor(ContextCompat.getColor(
                        holder.textViewAbsentCountTag.getContext(), ColorProvider.ColorPrimaryText()));

                if (getAttendanceTaken() > 0) {
                    holder.imageViewDone.setImageDrawable(ContextCompat.getDrawable(holder.imageViewDone.getContext(),
                            R.drawable.ic_request_approved_24dp));
                    holder.linearLayoutPostAttendance.setVisibility(View.VISIBLE);
                } else {
                    holder.imageViewDone.setImageDrawable(ContextCompat.getDrawable(holder.imageViewDone.getContext(),
                            R.drawable.ic_request_denied_24dp));
                    holder.linearLayoutPostAttendance.setVisibility(View.GONE);
                }
            }

            if (getSubjectHasImage() > 0) {
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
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
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.GONE);
                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setText(getSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(),
                            CreateEditViewSessionActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("session_id", getSessionId());
                    launchNewIntent.putExtra("activity_title", getAttendanceTitle());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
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

        private TextView textViewSessionTitle, textViewSubjectAbb,
                textViewTimeStart, textViewTimeEnd,
                textViewPresentCountTag, textViewAbsentCountTag,
                textViewPresentCount, textViewAbsentCount;
        private CircleImageView circleImageViewUserPic;
        private ImageView imageViewDone;
        private RelativeLayout relativeLayoutImageViewSubjectPic, relativeLayoutOuterTextViewSubjectAbb,
                relativeLayoutInnerTextViewSubjectAbb;
        private LinearLayout rootLayout, linearLayoutPreAttendance,
                linearLayoutPostAttendance;
        private View viewDivider;

        private LinearLayout linearLayoutMainAttendance, linearLayoutMainContent;
        private TextView textViewSubjectTitle, textViewPeriodNumber;
        private TextView textViewAttendance;
        private TextView textViewTeacherName;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutMainAttendance = view.findViewById(R.id.linear_layout_main_attendance);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_subject_pic);
            this.relativeLayoutImageViewSubjectPic = view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.relativeLayoutOuterTextViewSubjectAbb = view.findViewById(R.id.relative_layout_outer_text_view_subject_abb);
            this.relativeLayoutInnerTextViewSubjectAbb = view.findViewById(R.id.relative_layout_inner_text_view_subject_abb);
            this.textViewSubjectAbb = view.findViewById(R.id.text_view_subject_abb);

            this.textViewSessionTitle = view.findViewById(R.id.text_view_session_title);
            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

            this.linearLayoutPreAttendance = view.findViewById(R.id.linear_layout_pre_attendance);
            this.textViewTimeStart = view.findViewById(R.id.text_view_time_start);
            this.textViewTimeEnd = view.findViewById(R.id.text_view_time_end);

            this.linearLayoutPostAttendance = view.findViewById(R.id.linear_layout_post_attendance);
            this.textViewPresentCountTag = view.findViewById(R.id.text_view_present_count_tag);
            this.textViewPresentCount = view.findViewById(R.id.text_view_present_count);
            this.textViewAbsentCountTag = view.findViewById(R.id.text_view_absent_count_tag);
            this.textViewAbsentCount = view.findViewById(R.id.text_view_absent_count);

            this.imageViewDone = view.findViewById(R.id.image_view_done);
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