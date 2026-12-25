package in.thinktek.aayaa.viewholder.evaluate.student.feedback;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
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

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentFeedbackEvaluationOverallSubItem extends StudentFeedbackEvaluationOverallAbstractModelItem<StudentFeedbackEvaluationOverallSubItem.ChildViewHolder>
        implements ISectionable<StudentFeedbackEvaluationOverallSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = StudentFeedbackEvaluationOverallSubItem.class.getSimpleName();

    private IHeader header;

    public StudentFeedbackEvaluationOverallSubItem(String id) {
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
        return R.layout.list_item_student_overall_feedback_evaluation;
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
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(
                    ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getHeaderTitle().equalsIgnoreCase("overall")) {
                holder.textViewTitle.setText("Overall");

                holder.textViewTeacherName.setVisibility(View.GONE);

                holder.circleImageViewPicTeacher.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewTeacher.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewTeacher.setVisibility(View.VISIBLE);
                holder.textViewAbbTeacher.setVisibility(View.VISIBLE);

                holder.textViewAbbTeacher.setText("Ovr");
                holder.textViewAbbTeacher.setTypeface(mTypefaceHeading);
                holder.textViewAbbTeacher.setTextColor(ContextCompat.getColor(holder.textViewAbbTeacher.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewTeacher.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewTeacher.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbTeacher.setBackground(ContextCompat.getDrawable(holder.textViewAbbTeacher.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewTitle.setText(getSubjectTitle());

                holder.textViewTeacherName.setVisibility(View.VISIBLE);
                holder.textViewTeacherName.setText(getTeacherName());
                holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                        ColorProvider.ColorPrimary(getTeacherUserSubAccountType())));

                if (getTeacherHasImage() > 0) {
                    holder.circleImageViewPicTeacher.setVisibility(View.VISIBLE);
                    holder.relativeLayoutOuterCircleImageViewTeacher.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewTeacher.setVisibility(View.GONE);
                    holder.textViewAbbTeacher.setVisibility(View.GONE);

                    String imageLink = getTeacherImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicTeacher);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicTeacher);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicTeacher.getContext()).clear(
                                holder.circleImageViewPicTeacher.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicTeacher.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPicTeacher.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getTeacherUserSubAccountType())));

                    holder.circleImageViewPicTeacher.setBorderWidth(CIRCLE_STROKE_LARGE);
                } else {
                    holder.circleImageViewPicTeacher.setVisibility(View.GONE);
                    holder.relativeLayoutOuterCircleImageViewTeacher.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewTeacher.setVisibility(View.VISIBLE);
                    holder.textViewAbbTeacher.setVisibility(View.VISIBLE);

                    holder.textViewAbbTeacher.setText(getTeacherAbb());
                    holder.textViewAbbTeacher.setTypeface(mTypefaceHeading);
                    holder.textViewAbbTeacher.setTextColor(ContextCompat.getColor(holder.textViewAbbTeacher.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewTeacher.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewTeacher.getContext(),
                            CircleProvider.ColorDark(getTeacherUserSubAccountType())));
                    holder.textViewAbbTeacher.setBackground(ContextCompat.getDrawable(holder.textViewAbbTeacher.getContext(),
                            CircleProvider.ColorPrimary(getTeacherUserSubAccountType())));
                }
            }

            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewNumberOfLecturesAttendedTag.setText("Number of lectures attended");
            holder.textViewNumberOfLecturesAttendedTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfLecturesAttendedTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfLecturesAttendedTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfLecturesAttended.setText(String.valueOf(getTotal()));
            holder.textViewNumberOfLecturesAttended.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfLecturesAttended.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfLecturesAttended.getContext(),
                    R.color.ColorWhite));
            holder.textViewNumberOfLecturesAttended.setBackground(ContextCompat.getDrawable(
                    holder.textViewNumberOfLecturesAttended.getContext(),
                    R.drawable.bg_bubble_chat_teacher));

            holder.textViewNumberOfLecturesUnderstoodTag.setText("Number of lectures understood");
            holder.textViewNumberOfLecturesUnderstoodTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfLecturesUnderstoodTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfLecturesUnderstoodTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfLecturesUnderstood.setText(String.valueOf(getTotalYes()));
            holder.textViewNumberOfLecturesUnderstood.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfLecturesUnderstood.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfLecturesUnderstood.getContext(),
                    R.color.ColorWhite));
            holder.textViewNumberOfLecturesUnderstood.setBackground(ContextCompat.getDrawable(
                    holder.textViewNumberOfLecturesUnderstood.getContext(),
                    R.drawable.bg_bubble_chat_male_student));


            holder.textViewStudentFeedbackResultTag.setText("Percentage of lectures understood by student");
            holder.textViewStudentFeedbackResultTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStudentFeedbackResultTag.setTextColor(ContextCompat.getColor(
                    holder.textViewStudentFeedbackResultTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewStudentFeedbackResult.setText(String.valueOf(getStudentFeedbackResultPercentage()) + " %");
            holder.textViewStudentFeedbackResult.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentFeedbackResult.setTextColor(ContextCompat.getColor(holder.textViewStudentFeedbackResult.getContext(),
                    R.color.ColorWhite));
            holder.textViewStudentFeedbackResult.setBackground(ContextCompat.getDrawable(holder.textViewStudentFeedbackResult.getContext(),
                    R.drawable.bg_bubble_chat_male_student));

            holder.textViewDivisionFeedbackResultTag.setText("Percentage of lectures understood by division");
            holder.textViewDivisionFeedbackResultTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDivisionFeedbackResultTag.setTextColor(ContextCompat.getColor(holder.textViewDivisionFeedbackResultTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDivisionFeedbackResult.setText(String.valueOf(getDivisionFeedbackResultAveragePercentage()) + " %");
            holder.textViewDivisionFeedbackResult.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivisionFeedbackResult.setTextColor(ContextCompat.getColor(holder.textViewDivisionFeedbackResult.getContext(),
                    R.color.ColorWhite));
            holder.textViewDivisionFeedbackResult.setBackground(ContextCompat.getDrawable(holder.textViewDivisionFeedbackResult.getContext(),
                    R.drawable.bg_bubble_chat_school_admin));


            holder.textViewStudentDoubtsAskedTag.setText("Number of doubts asked by student");
            holder.textViewStudentDoubtsAskedTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStudentDoubtsAskedTag.setTextColor(ContextCompat.getColor(holder.textViewStudentDoubtsAskedTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewStudentDoubtsAsked.setText(String.valueOf(getTotalNumberOfStudentDoubtsAsked()));
            holder.textViewStudentDoubtsAsked.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentDoubtsAsked.setTextColor(ContextCompat.getColor(holder.textViewStudentDoubtsAsked.getContext(),
                    R.color.ColorWhite));
            holder.textViewStudentDoubtsAsked.setBackground(ContextCompat.getDrawable(holder.textViewStudentDoubtsAsked.getContext(),
                    R.drawable.bg_bubble_chat_male_student));

            holder.textViewDivisionDoubtsAskedTag.setText("Number of doubts asked by division");
            holder.textViewDivisionDoubtsAskedTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDivisionDoubtsAskedTag.setTextColor(ContextCompat.getColor(holder.textViewDivisionDoubtsAskedTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDivisionDoubtsAsked.setText(String.valueOf(getTotalNumberOfDivisionDoubtsAsked()));
            holder.textViewDivisionDoubtsAsked.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivisionDoubtsAsked.setTextColor(ContextCompat.getColor(holder.textViewDivisionDoubtsAsked.getContext(),
                    R.color.ColorWhite));
            holder.textViewDivisionDoubtsAsked.setBackground(ContextCompat.getDrawable(holder.textViewDivisionDoubtsAsked.getContext(),
                    R.drawable.bg_bubble_chat_school_admin));

            double totalNumberOfStudentDoubtsAsked = getTotalNumberOfStudentDoubtsAsked();
            double totalNumberOfDivisionDoubtsAsked = getTotalNumberOfDivisionDoubtsAsked();
            double percentageOfDoubtsAsked = (totalNumberOfStudentDoubtsAsked / totalNumberOfDivisionDoubtsAsked) * 100;
            percentageOfDoubtsAsked = round(percentageOfDoubtsAsked, 3);

            holder.textViewFeedbackDoubtResult.setText("Student has asked " + String.valueOf(percentageOfDoubtsAsked)
                    + " % of division's doubts");
            holder.textViewFeedbackDoubtResult.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeedbackDoubtResult.setTextColor(ContextCompat.getColor(holder.textViewFeedbackDoubtResult.getContext(),
                    ColorProvider.ColorPrimaryText()));
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    public static double round(double value, int precision) {
        int scale = (int) Math.pow(10, precision);
        return (double) Math.round(value * scale) / scale;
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

        private CardView cardViewRootLayout;

        private TextView textViewTitle;

        private LinearLayout linearLayoutMain;
        private RelativeLayout relativeLayoutImageMainTeacher;
        private RelativeLayout relativeLayoutOuterCircleImageViewTeacher;
        private CircleImageView circleImageViewPicTeacher;
        private RelativeLayout relativeLayoutInnerTextViewTeacher;
        private TextView textViewAbbTeacher;
        private TextView textViewTeacherName;

        LinearLayout linearLayoutNumberOfLecturesAttended;
        TextView textViewNumberOfLecturesAttendedTag;
        TextView textViewNumberOfLecturesAttended;

        LinearLayout linearLayoutNumberOfLecturesUnderstood;
        TextView textViewNumberOfLecturesUnderstoodTag;
        TextView textViewNumberOfLecturesUnderstood;

        LinearLayout linearLayoutStudentFeedbackResult;
        TextView textViewStudentFeedbackResultTag;
        TextView textViewStudentFeedbackResult;

        LinearLayout linearLayoutDivisionFeedbackResult;
        TextView textViewDivisionFeedbackResultTag;
        TextView textViewDivisionFeedbackResult;

        LinearLayout linearLayoutStudentDoubtsAsked;
        TextView textViewStudentDoubtsAskedTag;
        TextView textViewStudentDoubtsAsked;

        LinearLayout linearLayoutDivisionDoubtsAsked;
        TextView textViewDivisionDoubtsAskedTag;
        TextView textViewDivisionDoubtsAsked;

        TextView textViewFeedbackDoubtResult;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);
            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);

            this.relativeLayoutImageMainTeacher = view.findViewById(R.id.relative_layout_image_main_teacher);
            this.relativeLayoutOuterCircleImageViewTeacher = view.findViewById(R.id.relative_layout_outer_circle_image_view_teacher);
            this.circleImageViewPicTeacher = view.findViewById(R.id.circle_image_view_pic_teacher);
            this.relativeLayoutInnerTextViewTeacher = view.findViewById(R.id.relative_layout_inner_text_view_teacher);
            this.textViewAbbTeacher = view.findViewById(R.id.text_view_abb_teacher);

            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);

            this.linearLayoutNumberOfLecturesAttended = view.findViewById(R.id.linear_layout_number_of_lectures_attended);
            this.textViewNumberOfLecturesAttendedTag = view.findViewById(R.id.text_view_number_of_lectures_attended_tag);
            this.textViewNumberOfLecturesAttended = view.findViewById(R.id.text_view_number_of_lectures_attended);

            this.linearLayoutNumberOfLecturesUnderstood = view.findViewById(R.id.linear_layout_number_of_lectures_understood);
            this.textViewNumberOfLecturesUnderstoodTag = view.findViewById(R.id.text_view_number_of_lectures_understood_tag);
            this.textViewNumberOfLecturesUnderstood = view.findViewById(R.id.text_view_number_of_lectures_understood);

            this.linearLayoutStudentFeedbackResult = view.findViewById(R.id.linear_layout_student_feedback_result);
            this.textViewStudentFeedbackResultTag = view.findViewById(R.id.text_view_student_feedback_result_tag);
            this.textViewStudentFeedbackResult = view.findViewById(R.id.text_view_student_feedback_result);

            this.linearLayoutDivisionFeedbackResult = view.findViewById(R.id.linear_layout_division_feedback_result);
            this.textViewDivisionFeedbackResultTag = view.findViewById(R.id.text_view_division_feedback_result_tag);
            this.textViewDivisionFeedbackResult = view.findViewById(R.id.text_view_division_feedback_result);

            this.linearLayoutStudentDoubtsAsked = view.findViewById(R.id.linear_layout_student_doubts_asked);
            this.textViewStudentDoubtsAskedTag = view.findViewById(R.id.text_view_student_doubts_asked_tag);
            this.textViewStudentDoubtsAsked = view.findViewById(R.id.text_view_student_doubts_asked);

            this.linearLayoutDivisionDoubtsAsked = view.findViewById(R.id.linear_layout_division_doubts_asked);
            this.textViewDivisionDoubtsAskedTag = view.findViewById(R.id.text_view_division_doubts_asked_tag);
            this.textViewDivisionDoubtsAsked = view.findViewById(R.id.text_view_division_doubts_asked);

            this.textViewFeedbackDoubtResult = view.findViewById(R.id.text_view_feedback_doubt_result);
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
        return "FeesPendingSimpleItem[" + super.toString() + "]";
    }

}