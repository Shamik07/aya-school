package in.thinktek.aayaa.viewholder.desk;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewSessionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SessionMySimpleItem extends SessionMyAbstractModelItem<SessionMySimpleItem.ParentViewHolder>
        implements IFlexible<SessionMySimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SessionMySimpleItem.class.getSimpleName();

    public SessionMySimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_session_my;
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
            holder.rootLayout.setVisibility(getSessionMyRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewSessionTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSessionTitle.setTextColor(ContextCompat.getColor(holder.textViewSessionTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewSessionDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSessionDescription.setTextColor(ContextCompat.getColor(holder.textViewSessionDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewSubjectName.setText("Subject - " + getSubjectTitle());
            holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSessionAttendanceTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSessionAttendanceTag.setTextColor(ContextCompat.getColor(holder.textViewSessionAttendanceTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Student") || USER_ACCOUNT_TYPE.equalsIgnoreCase("Guardian")) {
                holder.textViewTeacherName.setText("Teacher - " + getTeacherDivisionName());
                holder.textViewSessionAttendanceTag.setText("Attendance - ");

                holder.textViewSessionAttendanceTag.setVisibility(View.VISIBLE);
                holder.textViewSessionAttendance.setVisibility(View.VISIBLE);

                if (getSessionCreated() > 0) {
                    holder.textViewSessionTitle.setText(getSessionTitle());
                    holder.textViewSessionDescription.setText("Description - " + getSessionDescription());
                    holder.textViewSessionDescription.setVisibility(View.VISIBLE);
                } else {
                    holder.textViewSessionTitle.setText(getSubjectTitle() + " - Session " + getSessionNumber());
                    holder.textViewSessionDescription.setVisibility(View.GONE);
                }
            } else {
                holder.textViewTeacherName.setText("Division - " + getTeacherDivisionName());

                holder.textViewSessionAttendanceTag.setVisibility(View.GONE);
                holder.textViewSessionAttendance.setVisibility(View.GONE);

                if (getSessionCreated() > 0) {
                    holder.textViewSessionTitle.setText(getSessionTitle());
                    holder.textViewSessionDescription.setText("Description - " + getSessionDescription());
                    holder.textViewSessionDescription.setVisibility(View.VISIBLE);
                } else {
                    holder.textViewSessionTitle.setText(getSubjectTitle() + " - Session " + getSessionNumber() + ". \nSession not created");
                    holder.textViewSessionDescription.setVisibility(View.GONE);
                }
            }

            holder.textViewChapterName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapterName.setTextColor(ContextCompat.getColor(holder.textViewChapterName.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getChapterSelected() > 0) {
                holder.textViewChapterName.setText("Chapter - " + getChapterPosition() + " - " + getChapterTitle());
            } else {
                holder.textViewChapterName.setVisibility(View.GONE);
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewDate.setText("Date - " + getSessionDate() + "\n From - " + getStartTime() + " To - " + getEndTime());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSessionLectureNumber.setText("Lecture number - " + getPeriodNumber());
            holder.textViewSessionLectureNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSessionLectureNumber.setTextColor(ContextCompat.getColor(holder.textViewSessionLectureNumber.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSessionNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSessionNumber.setTextColor(ContextCompat.getColor(holder.textViewSessionNumber.getContext(),
                    R.color.ColorWhite));
            holder.textViewSessionNumber.setBackground(ContextCompat.getDrawable(holder.textViewSessionNumber.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getSessionNumber().length() > 2) {
                Log.d(TAG, "getSessionNumber IS MORE THAN 2");
                holder.textViewSessionNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewSessionNumber.getContext().getResources().getDimension(R.dimen.list_item_small_text_size));
            }
            holder.textViewSessionNumber.setText(getSessionNumber());

            switch (getAttendanceState()) {
                case 0: {
                    /* Absent */
                    holder.textViewSessionAttendance.setText("Absent");
                    holder.textViewSessionAttendance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewSessionAttendance.setTextColor(ContextCompat.getColor(holder.textViewSessionAttendance.getContext(),
                            R.color.ColorWhite));
                    holder.textViewSessionAttendance.setBackground(ContextCompat.getDrawable(holder.textViewSessionAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_absent));
                }
                break;

                case 1: {
                    /* Present */
                    holder.textViewSessionAttendance.setText("Present");
                    holder.textViewSessionAttendance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewSessionAttendance.setTextColor(ContextCompat.getColor(holder.textViewSessionAttendance.getContext(),
                            R.color.ColorWhite));
                    holder.textViewSessionAttendance.setBackground(ContextCompat.getDrawable(holder.textViewSessionAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_present));
                }
                break;

                case 2: {
                    /* Late */
                    holder.textViewSessionAttendance.setText("Late");
                    holder.textViewSessionAttendance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewSessionAttendance.setTextColor(ContextCompat.getColor(holder.textViewSessionAttendance.getContext(),
                            R.color.ColorWhite));
                    holder.textViewSessionAttendance.setBackground(ContextCompat.getDrawable(holder.textViewSessionAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_late));
                }
                break;

                case 3: {
                    /* Not Taken */
                    holder.textViewSessionAttendance.setText("Pending");
                    holder.textViewSessionAttendance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewSessionAttendance.setTextColor(ContextCompat.getColor(holder.textViewSessionAttendance.getContext(),
                            R.color.ColorWhite));
                    holder.textViewSessionAttendance.setBackground(ContextCompat.getDrawable(holder.textViewSessionAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_pending));
                }
                break;
            }

            if (getActivateSessionChat() > 0) {
                holder.imageViewActiveSessionChat.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewActiveSessionChat.setVisibility(View.GONE);
            }

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSubjectPic.getContext()).clear(
                            holder.circleImageViewSubjectPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSubjectPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewSubjectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSubjectAbb.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getTeacherDivisionHasImage() > 0) {
                holder.circleImageViewTeacherPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewTeacherPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewTeacherAbb.setVisibility(View.GONE);
                holder.textViewTeacherAbb.setVisibility(View.GONE);

                String imageLink = getTeacherDivisionImageLink();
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
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewTeacherPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Student") || USER_ACCOUNT_TYPE.equalsIgnoreCase("Guardian")) {
                    holder.circleImageViewTeacherPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Teacher")));
                } else {
                    holder.circleImageViewTeacherPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                holder.circleImageViewTeacherPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewTeacherPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewTeacherPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewTeacherAbb.setVisibility(View.VISIBLE);
                holder.textViewTeacherAbb.setVisibility(View.VISIBLE);

                holder.textViewTeacherAbb.setText(getTeacherDivisionAbb());
                holder.textViewTeacherAbb.setTypeface(mTypefaceHeading);

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Student") || USER_ACCOUNT_TYPE.equalsIgnoreCase("Guardian")) {
                    holder.relativeLayoutInnerTextViewTeacherAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewTeacherAbb.getContext(),
                            CircleProvider.ColorDark("Teacher")));
                    holder.textViewTeacherAbb.setBackground(ContextCompat.getDrawable(holder.textViewTeacherAbb.getContext(),
                            CircleProvider.ColorPrimary("Teacher")));
                } else {
                    holder.relativeLayoutInnerTextViewTeacherAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewTeacherAbb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewTeacherAbb.setBackground(ContextCompat.getDrawable(holder.textViewTeacherAbb.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "itemView session Session id " + String.valueOf(getSessionId()));

                Intent launchNewIntent = new Intent(view.getContext(),
                        CreateEditViewSessionActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("session_id", getSessionId());
                launchNewIntent.putExtra("activity_title", getTeacherDivisionName() +
                        "'s "+ getSubjectTitle() +" session - " + getSessionNumber());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getSessionTitle() != null && getSessionTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectName, getSessionTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewSubjectPic, relativeLayoutOuterTextViewSubjectAbb,
                relativeLayoutInnerTextViewSubjectAbb, relativeLayoutImageTeacherMain, relativeLayoutImageViewTeacherPic,
                relativeLayoutInnerTextViewTeacherAbb;
        private CircleImageView circleImageViewSubjectPic, circleImageViewTeacherPic;
        private TextView textViewSubjectAbb, textViewSessionTitle, textViewTeacherName, textViewSubjectName, textViewDate, textViewSessionLectureNumber,
                textViewChapterName;
        private View viewDivider;
        private TextView textViewSessionNumber, textViewTeacherAbb, textViewSessionAttendanceTag, textViewSessionAttendance,
                textViewSessionDescription;
        private ImageView imageViewActiveSessionChat;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_session_student);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewSubjectPic = view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.circleImageViewSubjectPic = view.findViewById(R.id.circle_image_view_subject_pic);

            this.relativeLayoutOuterTextViewSubjectAbb = view.findViewById(R.id.relative_layout_outer_text_view_subject_abb);
            this.relativeLayoutInnerTextViewSubjectAbb = view.findViewById(R.id.relative_layout_inner_text_view_subject_abb);
            this.textViewSubjectAbb = view.findViewById(R.id.text_view_subject_abb);
            this.textViewSessionNumber = view.findViewById(R.id.text_view_session_number);

            this.relativeLayoutImageTeacherMain = view.findViewById(R.id.relative_layout_session_image_main_teacher);

            this.relativeLayoutImageViewTeacherPic = view.findViewById(R.id.relative_layout_session_image_teacher);
            this.circleImageViewTeacherPic = view.findViewById(R.id.circle_image_view_image_teacher);

            this.relativeLayoutInnerTextViewTeacherAbb = view.findViewById(R.id.relative_layout_session_abb_teacher);
            this.textViewTeacherAbb = view.findViewById(R.id.text_view_session_abb_teacher);

            this.textViewSessionTitle = view.findViewById(R.id.text_view_session_title);
            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);
            this.imageViewActiveSessionChat = view.findViewById(R.id.image_view_active_session_chat);

            this.textViewSubjectName = view.findViewById(R.id.text_view_subject_name);
            this.textViewChapterName = view.findViewById(R.id.text_view_chapter_name);
            this.textViewDate = view.findViewById(R.id.text_view_date);
            this.textViewSessionLectureNumber = view.findViewById(R.id.text_view_session_lecture_number);
            this.textViewSessionAttendanceTag = view.findViewById(R.id.text_view_session_attendance_tag);
            this.textViewSessionAttendance = view.findViewById(R.id.text_view_session_attendance);
            this.textViewSessionDescription = view.findViewById(R.id.text_view_session_description);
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
        return "SessionMySimpleItem[" + super.toString() + "]";
    }

}