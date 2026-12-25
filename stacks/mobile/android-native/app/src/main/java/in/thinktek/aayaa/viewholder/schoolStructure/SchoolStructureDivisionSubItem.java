package in.thinktek.aayaa.viewholder.schoolStructure;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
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
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewDivisionActivity;
import in.thinktek.aayaa.ui.activity.viewpager.TimetableUpcomingTemplateActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureDivisionSubItem extends SchoolStructureDivisionAbstractModelItem<SchoolStructureDivisionSubItem.ChildViewHolder>
        implements ISectionable<SchoolStructureDivisionSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SchoolStructureDivisionSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public SchoolStructureDivisionSubItem(String id) {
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
        return R.layout.list_item_school_structure_division;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSchoolDivisionName() != null && getSchoolDivisionName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewDivisionName, getSchoolDivisionName(), adapter.getFilter(String.class),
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
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
            holder.textViewDivisionName.setText(getSchoolDivisionName());
            holder.textViewDivisionName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivisionName.setTextColor(ContextCompat.getColor(holder.textViewDivisionName.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getHasClassTeacher() > 0) {
                holder.textViewClassTeacherName.setVisibility(View.VISIBLE);
                holder.textViewClassTeacherName.setText("Class teacher : " + getClassTeacherName());
                holder.textViewClassTeacherName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewClassTeacherName.setTextColor(ContextCompat.getColor(holder.textViewClassTeacherName.getContext(), ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewClassTeacherName.setVisibility(View.GONE);
            }

            if (getHasDivisionMonitor() > 0) {
                holder.textViewDivisionMonitorName.setVisibility(View.VISIBLE);
                holder.textViewDivisionMonitorName.setText("Division monitor : " + getDivisionMonitorName());
                holder.textViewDivisionMonitorName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDivisionMonitorName.setTextColor(ContextCompat.getColor(holder.textViewDivisionMonitorName.getContext(), ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewDivisionMonitorName.setVisibility(View.GONE);
            }

            holder.textViewNumberOfTeachers.setText("Number of teachers : " + getNumberOfTeachers());
            holder.textViewNumberOfTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTeachers.getContext(), ColorProvider.ColorPrimaryText()));

            if (getHasCurrentLecture() > 0) {
                holder.textViewCurrentLecture.setVisibility(View.VISIBLE);
                holder.textViewCurrentLecture.setText("Current lecture : " + getCurrentLectureTitle());
                holder.textViewCurrentLecture.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCurrentLecture.setTextColor(ContextCompat.getColor(holder.textViewCurrentLecture.getContext(), ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewCurrentLecture.setVisibility(View.GONE);
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewNumberOfStudents.setText(String.valueOf(getNumberOfStudents()));
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(), R.color.ColorWhite));
            holder.textViewNumberOfStudents.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getNumberOfStudents() == 0) {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            } else if (getNumberOfStudents() > 0 && getNumberOfStudents() < 99) {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            } else {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_small_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            }

            if (getSendTo() == 0) {
                if (getHasStudentChat() > 0) {
                    holder.squareLayoutHasStudentChat.setVisibility(View.VISIBLE);
                } else {
                    holder.squareLayoutHasStudentChat.setVisibility(View.GONE);
                }

                if (getHasGuardianChat() > 0) {
                    holder.squareLayoutHasGuardianChat.setVisibility(View.VISIBLE);
                } else {
                    holder.squareLayoutHasGuardianChat.setVisibility(View.GONE);
                }
            } else {
                holder.squareLayoutHasGuardianChat.setVisibility(View.GONE);
                holder.squareLayoutHasStudentChat.setVisibility(View.GONE);
            }

            if (getSchoolDivisionHasImage() > 0) {
                holder.circleImageViewDivisionPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewDivisionPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewDivisionAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewDivisionAbb.setVisibility(View.GONE);
                holder.textViewDivisionAbb.setVisibility(View.GONE);

                String imageLink = getSchoolDivisionImage();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDivisionPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDivisionPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewDivisionPic.getContext()).clear(
                            holder.circleImageViewDivisionPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewDivisionPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewDivisionPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewDivisionPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewDivisionPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewDivisionPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewDivisionAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewDivisionAbb.setVisibility(View.VISIBLE);
                holder.textViewDivisionAbb.setVisibility(View.VISIBLE);

                holder.textViewDivisionAbb.setText(getSchoolDivisionAbb());
                holder.textViewDivisionAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewDivisionAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewDivisionAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewDivisionAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewDivisionAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        setSchoolStructureDivisionAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                switch (getSendTo()) {
                    case 0: {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewDivisionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getSchoolDivisionName());
                        launchNewIntent.putExtra("school_div_id", getSchoolDivisionId());
                        launchNewIntent.putExtra("division_name", getSchoolDivisionName());
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;

                    case 1: {
                        Intent launchNewIntent = new Intent(view.getContext(), TimetableUpcomingTemplateActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getSchoolDivisionName());
                        launchNewIntent.putExtra("school_div_id", getSchoolDivisionId());
                        launchNewIntent.putExtra("timetable_type", "upcoming");
                        launchNewIntent.putExtra("division_name", getSchoolDivisionName());
                        launchNewIntent.putExtra("show_timetable_for", "division");
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;
                }

            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSchoolDivisionName() != null) {
            name = getSchoolDivisionName();
            Log.v(TAG, "filter called! " + getSchoolDivisionName().toLowerCase().trim().contains(constraint));
        }
        return (getSchoolDivisionName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewDivisionPic, relativeLayoutOuterTextViewDivisionAbb,
                relativeLayoutInnerTextViewDivisionAbb;
        private CircleImageView circleImageViewDivisionPic;
        private TextView textViewDivisionAbb, textViewNumberOfStudents, textViewDivisionName, textViewClassTeacherName,
                textViewNumberOfTeachers, textViewCurrentLecture, textViewDivisionMonitorName;
        private View viewDivider;

        private SquareLayout squareLayoutHasStudentChat, squareLayoutHasGuardianChat;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_school_structure_division);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewDivisionPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_division_pic);
            this.circleImageViewDivisionPic = (CircleImageView) view.findViewById(R.id.circle_image_view_division_pic);

            this.relativeLayoutOuterTextViewDivisionAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_division_abb);
            this.relativeLayoutInnerTextViewDivisionAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_division_abb);
            this.textViewDivisionAbb = (TextView) view.findViewById(R.id.text_view_division_abb);
            this.textViewNumberOfStudents = (TextView) view.findViewById(R.id.text_view_number_of_students);

            this.textViewDivisionName = (TextView) view.findViewById(R.id.text_view_division_name);
            this.textViewClassTeacherName = (TextView) view.findViewById(R.id.text_view_class_teacher_name);
            this.textViewDivisionMonitorName = (TextView) view.findViewById(R.id.text_view_division_monitor_name);
            this.textViewNumberOfTeachers = (TextView) view.findViewById(R.id.text_view_number_of_teachers);
            this.textViewCurrentLecture = (TextView) view.findViewById(R.id.text_view_current_lecture);

            this.squareLayoutHasStudentChat = (SquareLayout) view.findViewById(R.id.square_layout_has_student_chat);
            this.squareLayoutHasGuardianChat = (SquareLayout) view.findViewById(R.id.square_layout_has_guardian_chat);

            this.viewDivider = (View) view.findViewById(R.id.view_divider);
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
        return "AlumniManagementBatchSubItem[" + super.toString() + "]";
    }
}