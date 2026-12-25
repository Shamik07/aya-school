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

public class LecturesMySubItem extends LecturesMyAbstractModelItem<LecturesMySubItem.ChildViewHolder>
        implements ISectionable<LecturesMySubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = LecturesMySubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public LecturesMySubItem(String id) {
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
        return R.layout.list_item_lecture_my;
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
            holder.rootLayout.setVisibility(getLectureMyRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewSessionTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSessionTitle.setTextColor(ContextCompat.getColor(holder.textViewSessionTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewSessionDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSessionDescription.setTextColor(ContextCompat.getColor(holder.textViewSessionDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                    ColorProvider.ColorPrimaryText()));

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

            holder.textViewSubjectName.setText("Subject - " + getSubjectTitle());
            holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Student") || USER_ACCOUNT_TYPE.equalsIgnoreCase("Guardian")) {
                holder.textViewTeacherName.setText("Teacher - " + getTeacherDivisionName());
                holder.imageViewSessionCreated.setVisibility(View.GONE);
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
                holder.imageViewSessionCreated.setVisibility(View.VISIBLE);
                if (getSessionCreated() > 0) {
                    holder.textViewSessionTitle.setText(getSessionTitle());
                    holder.textViewSessionDescription.setText("Description - " + getSessionDescription());
                    holder.textViewSessionDescription.setVisibility(View.VISIBLE);
                    holder.imageViewSessionCreated.setImageResource(R.drawable.ic_request_approved_24dp);
                } else {
                    holder.textViewSessionTitle.setText(getSubjectTitle() + " - Session " + getSessionNumber() +
                            ". \nSession not created");
                    holder.textViewSessionDescription.setVisibility(View.GONE);
                    holder.imageViewSessionCreated.setImageResource(R.drawable.ic_request_denied_24dp);
                }
            }

            if (getIsToday() > 0) {
                holder.textViewTimeTableLectureNumber.setVisibility(View.VISIBLE);
                holder.textViewTimeTableLectureNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTimeTableLectureNumber.setText(getPeriodNumber());
                holder.textViewTimeTableLectureNumber.setTextColor(ContextCompat.getColor(holder.textViewTimeTableLectureNumber.getContext(),
                        R.color.ColorWhite));
            } else {
                holder.textViewTimeTableLectureNumber.setVisibility(View.GONE);
            }

            holder.textViewChapterName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapterName.setTextColor(ContextCompat.getColor(holder.textViewChapterName.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getChapterSelected() > 0) {
                holder.textViewChapterName.setText("Chapter - " + getChapterPosition() + " - " + getChapterTitle());
            } else {
                holder.textViewChapterName.setVisibility(View.GONE);
            }

            if (getIsToday() > 0) {
                holder.textViewDate.setVisibility(View.GONE);
            } else {
                holder.textViewDate.setText("Date - " + getSessionDate());
                holder.textViewDate.setVisibility(View.VISIBLE);
                holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }


            holder.textViewLectureTimings.setText("From - " + getStartTime() + " To - " + getEndTime());
            holder.textViewLectureTimings.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLectureTimings.setTextColor(ContextCompat.getColor(holder.textViewLectureTimings.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getActivateSessionChat() > 0) {
                holder.imageViewActiveSessionChat.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewActiveSessionChat.setVisibility(View.GONE);
            }

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutSubjectPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewAbbSubject.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbbSubject.setVisibility(View.GONE);
                holder.textViewAbbSubject.setVisibility(View.GONE);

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
                    Glide.with(holder.circleImageViewSubjectPic.getContext()).clear(
                            holder.circleImageViewSubjectPic.getRootView());
                    holder.circleImageViewSubjectPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);
                holder.relativeLayoutSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbbSubject.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbbSubject.setVisibility(View.VISIBLE);
                holder.textViewAbbSubject.setVisibility(View.VISIBLE);

                holder.textViewAbbSubject.setText(getSubjectAbb());
                holder.textViewAbbSubject.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewAbbSubject.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbbSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbSubject.setBackground(ContextCompat.getDrawable(holder.textViewAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getTeacherDivisionHasImage() > 0) {
                holder.circleImageViewLectureImageTeacher.setVisibility(View.VISIBLE);
                holder.relativeLayoutLectureImageTeacher.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLectureAbbTeacher.setVisibility(View.GONE);
                holder.textViewLectureTeacherAbb.setVisibility(View.GONE);

                String imageLink = getTeacherDivisionImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLectureImageTeacher);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLectureImageTeacher);
                    }
                } else {
                    Glide.with(holder.circleImageViewLectureImageTeacher.getContext()).clear(
                            holder.circleImageViewLectureImageTeacher.getRootView());
                    holder.circleImageViewLectureImageTeacher.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Student") || USER_ACCOUNT_TYPE.equalsIgnoreCase("Guardian")) {
                    holder.circleImageViewLectureImageTeacher.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Teacher")));
                } else {
                    holder.circleImageViewLectureImageTeacher.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
                holder.circleImageViewLectureImageTeacher.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLectureImageTeacher.setVisibility(View.GONE);
                holder.relativeLayoutLectureImageTeacher.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewLectureAbbTeacher.setVisibility(View.VISIBLE);
                holder.textViewLectureTeacherAbb.setVisibility(View.VISIBLE);

                holder.textViewLectureTeacherAbb.setText(getTeacherDivisionAbb());
                holder.textViewLectureTeacherAbb.setTypeface(mTypefaceHeading);

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Student") || USER_ACCOUNT_TYPE.equalsIgnoreCase("Guardian")) {
                    holder.relativeLayoutInnerTextViewLectureAbbTeacher.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureAbbTeacher.getContext(),
                            CircleProvider.ColorDark("Teacher")));
                    holder.textViewLectureTeacherAbb.setBackground(ContextCompat.getDrawable(holder.textViewLectureTeacherAbb.getContext(),
                            CircleProvider.ColorPrimary("Teacher")));
                } else {
                    holder.relativeLayoutInnerTextViewLectureAbbTeacher.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureAbbTeacher.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewLectureTeacherAbb.setBackground(ContextCompat.getDrawable(holder.textViewLectureTeacherAbb.getContext(),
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
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectName, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSessionTitle() != null) {
            name = getSessionTitle();
            Log.v(TAG, "filter called! " + getSessionTitle().toLowerCase().trim().contains(constraint));
        }
        return (getSessionTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewAbbSubject, textViewSessionTitle,
                textViewTeacherName, textViewLectureTeacherAbb,
                textViewSubjectName, textViewSessionDescription, textViewSessionNumber,
                textViewDate;
        private TextView textViewLectureTimings, textViewTimeTableLectureNumber, textViewChapterName;
        private LinearLayout rootLayout, linearLayoutLectureTimes, linearLayoutSessionNumber;
        private CircleImageView circleImageViewSubjectPic, circleImageViewLectureImageTeacher;
        private RelativeLayout relativeLayoutImageMainTeacher, relativeLayoutSubjectPicMain, relativeLayoutLectureImageTeacher,
                relativeLayoutSubjectPic, relativeLayoutOuterTextViewAbbSubject, relativeLayoutInnerTextViewLectureAbbTeacher,
                relativeLayoutInnerTextViewAbbSubject;
        public Context mContext;
        private View viewDivider;
        private ImageView imageViewActiveSessionChat, imageViewSessionCreated;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout_lecture_my);

            this.relativeLayoutSubjectPicMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutSubjectPic = view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.circleImageViewSubjectPic = view.findViewById(R.id.circle_image_view_subject_pic);

            this.relativeLayoutOuterTextViewAbbSubject = view.findViewById(R.id.relative_layout_outer_text_view_subject_abb);
            this.relativeLayoutInnerTextViewAbbSubject = view.findViewById(R.id.relative_layout_inner_text_view_subject_abb);
            this.textViewAbbSubject = view.findViewById(R.id.text_view_subject_abb);

            this.textViewSessionNumber = view.findViewById(R.id.text_view_session_number);

            this.relativeLayoutImageMainTeacher = view.findViewById(R.id.relative_layout_session_image_main_teacher);

            this.relativeLayoutLectureImageTeacher = view.findViewById(R.id.relative_layout_session_image_teacher);
            this.circleImageViewLectureImageTeacher = view.findViewById(R.id.circle_image_view_image_teacher);

            this.relativeLayoutInnerTextViewLectureAbbTeacher = view.findViewById(R.id.relative_layout_session_abb_teacher);
            this.textViewLectureTeacherAbb = view.findViewById(R.id.text_view_session_abb_teacher);

            this.textViewSessionTitle = view.findViewById(R.id.text_view_session_title);
            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);
            this.imageViewActiveSessionChat = view.findViewById(R.id.image_view_active_session_chat);


            this.textViewSubjectName = view.findViewById(R.id.text_view_subject_name);
            this.textViewChapterName = view.findViewById(R.id.text_view_chapter_name);
            this.textViewDate = view.findViewById(R.id.text_view_date);

            this.textViewLectureTimings = view.findViewById(R.id.text_view_lecture_timings);

            this.textViewSessionDescription = view.findViewById(R.id.text_view_session_description);

            this.textViewTimeTableLectureNumber = view.findViewById(R.id.text_view_lecture_number);
            this.imageViewSessionCreated = view.findViewById(R.id.image_view_session_created);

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
        return "QuizListOfChaptersSubItem[" + super.toString() + "]";
    }

}