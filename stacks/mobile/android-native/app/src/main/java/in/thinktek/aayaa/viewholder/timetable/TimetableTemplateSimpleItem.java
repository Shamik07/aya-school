package in.thinktek.aayaa.viewholder.timetable;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.timetable.CreateEditViewTimetableTemplateActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableTemplateSimpleItem extends TimetableTemplateAbstractModelItem<TimetableTemplateSimpleItem.ParentViewHolder>
        implements IFlexible<TimetableTemplateSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = TimetableTemplateSimpleItem.class.getSimpleName();

    public TimetableTemplateSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_timetable_template;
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
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            if(getIsBlankView() > 0){
                holder.viewBlankView.setVisibility(View.VISIBLE);
                holder.linearLayoutMainContent.setVisibility(View.GONE);
                holder.viewDivider.setVisibility(View.GONE);
            }else{
                holder.viewBlankView.setVisibility(View.GONE);
                holder.linearLayoutMainContent.setVisibility(View.VISIBLE);
                holder.viewDivider.setVisibility(View.VISIBLE);

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                if (getClassroomSelected() > 0) {
                    holder.textViewClassroomName.setText("Classroom - " + getClassroomName());
                    holder.textViewClassroomName.setVisibility(View.VISIBLE);
                    holder.textViewClassroomName.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassroomName.setTextColor(
                            ContextCompat.getColor(holder.textViewClassroomName.getContext(),
                                    ColorProvider.ColorSecondaryText()));
                } else {
                    holder.textViewClassroomName.setVisibility(View.GONE);
                }

                holder.textViewLectureTimeStart.setText("From - " + getLectureStartTime());
                holder.textViewLectureTimeStart.setVisibility(View.VISIBLE);
                holder.textViewLectureTimeStart.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLectureTimeStart.setTextColor(ContextCompat.getColor(holder.textViewLectureTimeStart.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLectureTimeEnd.setText("To - " + getLectureEndTime());
                holder.textViewLectureTimeEnd.setVisibility(View.VISIBLE);
                holder.textViewLectureTimeEnd.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLectureTimeEnd.setTextColor(ContextCompat.getColor(holder.textViewLectureTimeEnd.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLectureNumber.setText(getLectureNumber());
                holder.textViewLectureNumber.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLectureNumber.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber.getContext(),
                        R.color.ColorWhite));
                holder.textViewLectureNumber.setBackground(ContextCompat.getDrawable(holder.textViewLectureNumber.getContext(),
                        R.drawable.circle_attendance_present));

                holder.textViewDuration.setText(getLectureDuration() + " mins");
                holder.textViewDuration.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewDuration.setTextColor(ContextCompat.getColor(holder.textViewDuration.getContext(),
                        R.color.ColorWhite));
                holder.textViewDuration.setBackground(ContextCompat.getDrawable(holder.textViewDuration.getContext(),
                        R.drawable.rounded_background));

                if (getIsBreak() > 0) {
                    holder.relativeLayoutLevel1And3Main.setVisibility(View.GONE);

                    holder.circleImageViewLevel2Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel2Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel2Abb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                    holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                    holder.textViewLevel2Abb.setText("Brk");
                    holder.textViewLevel2Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                    holder.textViewLevel1Title.setText("Break");
                    holder.textViewLevel1Title.setVisibility(View.VISIBLE);
                    holder.textViewLevel1Title.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel1Title.setTextColor(ContextCompat.getColor(holder.textViewLevel1Title.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    holder.textViewLevel2Name.setVisibility(View.GONE);
                } else {
                    holder.textViewLevel1Title.setText(getSubjectTitle());
                    holder.textViewLevel1Title.setVisibility(View.VISIBLE);
                    holder.textViewLevel1Title.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel1Title.setTextColor(ContextCompat.getColor(holder.textViewLevel1Title.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    holder.relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);

                    holder.textViewLevel1Abb.setText(getSubjectAbb());
                    holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(), R.drawable.circle_attendance_present));

                    if (getShowTimetableFor().equalsIgnoreCase("division")) {
                        if (getTeacherHasImage() > 0) {
                            holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                            holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                            holder.relativeLayoutOuterTextViewLevel2Abb.setVisibility(View.GONE);
                            holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.GONE);
                            holder.textViewLevel2Abb.setVisibility(View.GONE);

                            String imageLink = getTeacherImageLink();
                            if (imageLink != null) {
                                if (imageLink.endsWith("gif")) {
                                    Glide.with(holder.circleImageViewLevel2Pic.getContext())
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel2Pic);
                                } else {
                                    Glide.with(holder.circleImageViewLevel2Pic.getContext())
                                            .asBitmap()
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel2Pic);
                                }
                            } else {
                                Glide.with(holder.circleImageViewLevel2Pic.getContext()).clear(
                                        holder.circleImageViewLevel2Pic.getRootView());
                                holder.circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                            }

                            holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel2Pic.getContext(), ColorProvider.ColorPrimary("Teacher")));
                            holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                        } else {
                            holder.circleImageViewLevel2Pic.setVisibility(View.GONE);
                            holder.relativeLayoutLevel2Pic.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLevel2Abb.setVisibility(View.VISIBLE);
                            holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                            holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                            holder.textViewLevel2Abb.setText(getTeacherAbb());
                            holder.textViewLevel2Abb.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext(), R.color.ColorWhite));
                            holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(), CircleProvider.ColorPrimary("Teacher")));
                            holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                        }

                        if (getDivisionHasImage() > 0) {
                            holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                            holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                            holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                            holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                            holder.textViewLevel3Abb.setVisibility(View.GONE);

                            String imageLink = getDivisionImageLink();
                            if (imageLink != null) {
                                if (imageLink.endsWith("gif")) {
                                    Glide.with(holder.circleImageViewLevel3Pic.getContext())
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel3Pic);
                                } else {
                                    Glide.with(holder.circleImageViewLevel3Pic.getContext())
                                            .asBitmap()
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel3Pic);
                                }
                            } else {
                                Glide.with(holder.circleImageViewLevel3Pic.getContext()).clear(
                                        holder.circleImageViewLevel3Pic.getRootView());
                                holder.circleImageViewLevel3Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                            }

                            holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel3Pic.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                        } else {
                            holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                            holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                            holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                            holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                            holder.textViewLevel3Abb.setText(getDivisionAbb());
                            holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                            holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        }
                    } else {
                        if (getDivisionHasImage() > 0) {
                            holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                            holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                            holder.relativeLayoutOuterTextViewLevel2Abb.setVisibility(View.GONE);
                            holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.GONE);
                            holder.textViewLevel2Abb.setVisibility(View.GONE);

                            String imageLink = getDivisionImageLink();
                            if (imageLink != null) {
                                if (imageLink.endsWith("gif")) {
                                    Glide.with(holder.circleImageViewLevel2Pic.getContext())
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel2Pic);
                                } else {
                                    Glide.with(holder.circleImageViewLevel2Pic.getContext())
                                            .asBitmap()
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel2Pic);
                                }
                            } else {
                                Glide.with(holder.circleImageViewLevel2Pic.getContext()).clear(
                                        holder.circleImageViewLevel2Pic.getRootView());
                                holder.circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                            }

                            holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(
                                    holder.circleImageViewLevel2Pic.getContext(), ColorProvider.ColorPrimary("Teacher")));
                            holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                        } else {
                            holder.circleImageViewLevel2Pic.setVisibility(View.GONE);
                            holder.relativeLayoutLevel2Pic.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLevel2Abb.setVisibility(View.VISIBLE);
                            holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                            holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                            holder.textViewLevel2Abb.setText(getDivisionAbb());
                            holder.textViewLevel2Abb.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(
                                    holder.textViewLevel2Abb.getContext(), R.color.ColorWhite));
                            holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(
                                    holder.textViewLevel2Abb.getContext(), CircleProvider.ColorPrimary("Teacher")));
                            holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(
                                    holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                        }

                        if (getTeacherHasImage() > 0) {
                            holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                            holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                            holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                            holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                            holder.textViewLevel3Abb.setVisibility(View.GONE);

                            String imageLink = getTeacherImageLink();
                            if (imageLink != null) {
                                if (imageLink.endsWith("gif")) {
                                    Glide.with(holder.circleImageViewLevel3Pic.getContext())
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel3Pic);
                                } else {
                                    Glide.with(holder.circleImageViewLevel3Pic.getContext())
                                            .asBitmap()
                                            .load(imageLink)
                                            .apply(new RequestOptions()
                                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                    .fitCenter())
                                            .into(holder.circleImageViewLevel3Pic);
                                }
                            } else {
                                Glide.with(holder.circleImageViewLevel3Pic.getContext()).clear(
                                        holder.circleImageViewLevel3Pic.getRootView());
                                holder.circleImageViewLevel3Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                            }

                            holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel3Pic.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                        } else {
                            holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                            holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                            holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                            holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                            holder.textViewLevel3Abb.setText(getTeacherAbb());
                            holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(
                                    holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                            holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                    holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                    holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        }
                    }
                }
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewLevel1Title, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        if(getIsBlankView() > 0){
            /*Do nothing*/
        }else{
            holder.rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.v(TAG, "itemView onClick");
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewTimetableTemplateActivity.class);
                    launchNewIntent.putExtra("type", "edit");
                    launchNewIntent.putExtra("activity_title", getDivisionName() + " - " + getSubjectTitle());
                    launchNewIntent.putExtra("timetable_template_id", getTimeTableTemplateId());
                    launchNewIntent.putExtra("timetable_type", getShowTimetableFor());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        setAdapterPosition(holder.getAdapterPosition());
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
        public Context context;

        private LinearLayout rootLayout, linearLayoutMainContent;

        RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
        CircleImageView circleImageViewLevel2Pic;
        RelativeLayout relativeLayoutOuterTextViewLevel2Abb, relativeLayoutInnerTextViewLevel2Abb;
        TextView textViewLevel2Abb;

        RelativeLayout relativeLayoutLevel1And3Main;
        TextView textViewLevel1Abb;
        RelativeLayout relativeLayoutLevel3ImageMain, relativeLayoutLevel3Pic;
        CircleImageView circleImageViewLevel3Pic;
        RelativeLayout relativeLayoutOuterTextViewLevel3Abb, relativeLayoutInnerTextViewLevel3Abb;
        TextView textViewLevel3Abb;

        TextView textViewLevel1Title;
        TextView textViewLevel2Name;
        TextView textViewClassroomName;
        LinearLayout linearLayoutLectureTimes;
        TextView textViewLectureTimeStart, textViewLectureTimeEnd;

        RelativeLayout relativeLayoutLectureNumber;
        TextView textViewLectureNumber;
        RelativeLayout relativeLayoutDuration;
        TextView textViewDuration;

        private View viewDivider;
        private View viewBlankView;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.context = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.relativeLayoutLevel2PicMain = view.findViewById(R.id.relative_layout_level_2_pic_main);
            this.relativeLayoutLevel2Pic = view.findViewById(R.id.relative_layout_level_2_pic);
            this.circleImageViewLevel2Pic = view.findViewById(R.id.circle_image_view_level_2_pic);
            this.relativeLayoutOuterTextViewLevel2Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
            this.relativeLayoutInnerTextViewLevel2Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
            this.textViewLevel2Abb = view.findViewById(R.id.text_view_level_2_abb);

            this.relativeLayoutLevel1And3Main = view.findViewById(R.id.relative_layout_level_1_3_main);

            this.textViewLevel1Abb = view.findViewById(R.id.text_view_level_1_abb);
            this.relativeLayoutLevel3ImageMain = view.findViewById(R.id.relative_layout_level_3_image_main);
            this.relativeLayoutLevel3Pic = view.findViewById(R.id.relative_layout_image_view_level_3_pic);
            this.circleImageViewLevel3Pic = view.findViewById(R.id.circle_image_view_level_3_pic);

            this.relativeLayoutOuterTextViewLevel3Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_3_abb);
            this.relativeLayoutInnerTextViewLevel3Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_3_abb);
            this.textViewLevel3Abb = view.findViewById(R.id.text_view_level_3_abb);

            this.textViewLevel1Title = view.findViewById(R.id.text_view_level_1_title);
            this.textViewLevel2Name = view.findViewById(R.id.text_view_level_2_name);
            this.textViewClassroomName = view.findViewById(R.id.text_view_classroom_name);

            this.linearLayoutLectureTimes = view.findViewById(R.id.linear_layout_lecture_times);
            this.textViewLectureTimeStart = view.findViewById(R.id.text_view_lecture_time_start);
            this.textViewLectureTimeEnd = view.findViewById(R.id.text_view_lecture_time_end);

            this.relativeLayoutLectureNumber = view.findViewById(R.id.relative_layout_lecture_number);
            this.textViewLectureNumber = view.findViewById(R.id.text_view_lecture_number);
            this.relativeLayoutDuration = view.findViewById(R.id.relative_layout_duration);
            this.textViewDuration = view.findViewById(R.id.text_view_duration);

            this.viewDivider = view.findViewById(R.id.view_divider);
            this.viewBlankView = view.findViewById(R.id.view_blank_view);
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
        return "TimetableTemplateSimpleItem[" + super.toString() + "]";
    }

}