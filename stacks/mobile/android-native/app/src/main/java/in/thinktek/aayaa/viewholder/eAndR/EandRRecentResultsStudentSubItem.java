package in.thinktek.aayaa.viewholder.eAndR;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import java.util.List;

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
import in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewExamResultStudentActivity;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewMainExamResultStudentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EandRRecentResultsStudentSubItem extends EandRRecentResultsStudentAbstractModelItem<EandRRecentResultsStudentSubItem.ChildViewHolder>
        implements ISectionable<EandRRecentResultsStudentSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EandRRecentResultsStudentSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public EandRRecentResultsStudentSubItem(String id) {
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
        return R.layout.list_item_e_and_r_student_results;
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
            holder.cardViewRootLayout.setVisibility(geteAndRRecentResultsStudentItemRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewResultTitle.setText(getResultTitle());
            holder.textViewResultTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewResultTitle.setTextColor(ContextCompat.getColor(holder.textViewResultTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (getResultIsMain() > 0) {
                holder.textViewSubjectName.setVisibility(View.GONE);
                holder.textViewPartOfMainExam.setVisibility(View.GONE);
                holder.textViewNumberOfPapers.setVisibility(View.VISIBLE);
                holder.textViewOverallTag.setText("Overall %");
                holder.textViewOverallTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewOverallTag.setTextColor(ContextCompat.getColor(holder.textViewOverallTag.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewNumberOfPapers.setText("Number of papers : " + getNumberOfPapers());
                holder.textViewNumberOfPapers.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfPapers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPapers.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewSubjectName.setVisibility(View.VISIBLE);
                holder.textViewNumberOfPapers.setVisibility(View.GONE);
                holder.textViewSubjectName.setText(getSubjectName());
                holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewOverallTag.setText("Marks");
                holder.textViewOverallTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewOverallTag.setTextColor(ContextCompat.getColor(holder.textViewOverallTag.getContext(), ColorProvider.ColorSecondaryText()));

                if (getResultIsPartOfExamMain() > 0) {
                    holder.textViewPartOfMainExam.setVisibility(View.VISIBLE);
                    holder.textViewPartOfMainExam.setText("Part of Main Exam : " + getMainExamName());
                    holder.textViewPartOfMainExam.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewPartOfMainExam.setTextColor(ContextCompat.getColor(holder.textViewPartOfMainExam.getContext(),
                            ColorProvider.ColorSecondaryText()));
                } else {
                    holder.textViewPartOfMainExam.setVisibility(View.GONE);
                }
            }

            if (getResultIsMain() > 0) {
                holder.textViewPassingMarks.setText("Passing % - " + Math.round(Integer.parseInt(getPassingMarks())) + " %");
                holder.textViewMaximumMarks.setVisibility(View.GONE);
            } else {
                holder.textViewPassingMarks.setText("Passing marks - " + Math.round(Integer.parseInt(getPassingMarks())));
                holder.textViewMaximumMarks.setText("Max marks - " + Math.round(Integer.parseInt(getMaximumMarks())));
                holder.textViewMaximumMarks.setVisibility(View.VISIBLE);
            }

            holder.textViewPassingMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPassingMarks.setTextColor(ContextCompat.getColor(holder.textViewPassingMarks.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewMaximumMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMaximumMarks.setTextColor(ContextCompat.getColor(holder.textViewMaximumMarks.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewExamDate.setText("Exam date - " + getExamDate());
            holder.textViewExamDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamDate.setTextColor(ContextCompat.getColor(holder.textViewExamDate.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfStudents.setText("Number of students - " + getNumberOfStudents());
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(), ColorProvider.ColorSecondaryText()));

            if (getIsPending() > 0) {
                holder.textViewResultDate.setVisibility(View.GONE);
                holder.textViewTeacherComment.setVisibility(View.GONE);
                holder.textViewTeacherCommentTag.setVisibility(View.GONE);
                holder.textViewAllPapersChecked.setVisibility(View.GONE);

                holder.relativeLayoutMainOverall.setVisibility(View.GONE);
                holder.relativeLayoutMainRank.setVisibility(View.GONE);

            } else {
                holder.textViewResultDate.setVisibility(View.VISIBLE);
                holder.textViewTeacherComment.setVisibility(View.VISIBLE);
                holder.textViewTeacherCommentTag.setVisibility(View.VISIBLE);
                holder.textViewAllPapersChecked.setVisibility(View.VISIBLE);

                holder.relativeLayoutMainOverall.setVisibility(View.VISIBLE);
                holder.relativeLayoutMainRank.setVisibility(View.VISIBLE);


                holder.textViewAllPapersChecked.setText("All papers checked : " + getAllPapersChecked());
                holder.textViewAllPapersChecked.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAllPapersChecked.setTextColor(ContextCompat.getColor(holder.textViewAllPapersChecked.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewResultDate.setText("Result date - " + getResultDate());
                holder.textViewResultDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewResultDate.setTextColor(ContextCompat.getColor(holder.textViewResultDate.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewTeacherCommentTag.setText("Teacher's comment");
                holder.textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTag.getContext(), ColorProvider.ColorSecondaryText()));

                if (getTeacherHasCommented() > 0) {
                    holder.textViewTeacherComment.setText(getTeacherName() + " - " + getTeacherComment());
                    holder.textViewTeacherComment.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTeacherComment.setTextColor(ContextCompat.getColor(holder.textViewTeacherComment.getContext(), ColorProvider.ColorSecondaryText()));

                } else {
                    holder.textViewTeacherComment.setText("Teacher hasn't commented yet.");
                    holder.textViewTeacherComment.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTeacherComment.setTextColor(ContextCompat.getColor(holder.textViewTeacherComment.getContext(), ColorProvider.ColorSecondaryText()));
                }

                holder.relativeLayoutInnerTextViewOverall.setVisibility(View.VISIBLE);
                holder.textViewAbbOverall.setVisibility(View.VISIBLE);

                holder.textViewAbbOverall.setText(String.valueOf(getResultOverall()));
                holder.textViewAbbOverall.setTypeface(mTypefaceHeading);
                holder.textViewAbbOverall.setTextColor(ContextCompat.getColor(holder.textViewAbbOverall.getContext(), R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewOverall.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewOverall.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbOverall.setBackground(ContextCompat.getDrawable(holder.textViewAbbOverall.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewRankTag.setText("Rank");
                holder.textViewRankTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewRankTag.setTextColor(ContextCompat.getColor(holder.textViewRankTag.getContext(), ColorProvider.ColorSecondaryText()));

                holder.relativeLayoutInnerTextViewRank.setVisibility(View.VISIBLE);
                holder.textViewUserAbbRank.setVisibility(View.VISIBLE);

                holder.textViewUserAbbRank.setText(String.valueOf(getRank()));
                holder.textViewUserAbbRank.setTypeface(mTypefaceHeading);
                holder.textViewUserAbbRank.setTextColor(ContextCompat.getColor(holder.textViewUserAbbRank.getContext(), R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewRank.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRank.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbbRank.setBackground(ContextCompat.getDrawable(holder.textViewUserAbbRank.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getResultIsMain() > 0) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewMainExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getResultTitle());
                    launchNewIntent.putExtra("exam_main_result_id", getResultId());
                    launchNewIntent.putExtra("can_edit", 0);
                    view.getContext().startActivity(launchNewIntent);
                } else {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getResultTitle());
                    launchNewIntent.putExtra("exam_result_id", getResultId());
                    launchNewIntent.putExtra("can_edit", 0);
                    view.getContext().startActivity(launchNewIntent);
                }
            }
        });


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getResultTitle() != null && getResultTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewResultTitle, getResultTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private RelativeLayout relativeLayoutMainOverall, relativeLayoutInnerTextViewOverall, relativeLayoutMainRank, relativeLayoutInnerTextViewRank;
        private TextView textViewAbbOverall, textViewResultTitle, textViewSubjectName, textViewOverallTag, textViewMaximumMarks, textViewExamDate,
                textViewPassingMarks, textViewResultDate, textViewNumberOfStudents, textViewAllPapersChecked, textViewPartOfMainExam,
                textViewNumberOfPapers, textViewUserAbbRank, textViewRankTag;
        private TextView textViewTeacherCommentTag, textViewTeacherComment;
        private CardView cardViewRootLayout;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutMainOverall = view.findViewById(R.id.relative_layout_main_overall);

            this.relativeLayoutInnerTextViewOverall = view.findViewById(R.id.relative_layout_inner_text_view_overall);
            this.textViewAbbOverall = view.findViewById(R.id.text_view_abb_overall);

            this.textViewResultTitle = view.findViewById(R.id.text_view_result_title);
            this.textViewSubjectName = view.findViewById(R.id.text_view_subject_name);
            this.textViewOverallTag = view.findViewById(R.id.text_view_overall_tag);

            this.textViewPassingMarks = view.findViewById(R.id.text_view_passing_marks);
            this.textViewMaximumMarks = view.findViewById(R.id.text_view_maximum_marks);

            this.textViewExamDate = view.findViewById(R.id.text_view_exam_date);
            this.textViewResultDate = view.findViewById(R.id.text_view_result_date);

            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);
            this.textViewAllPapersChecked = view.findViewById(R.id.text_view_all_papers_checked);

            this.textViewPartOfMainExam = view.findViewById(R.id.text_view_part_of_main_exam);
            this.textViewNumberOfPapers = view.findViewById(R.id.text_view_number_of_papers);

            this.relativeLayoutMainRank = view.findViewById(R.id.relative_layout_main_rank);

            this.textViewRankTag = view.findViewById(R.id.text_view_rank_tag);
            this.relativeLayoutInnerTextViewRank = view.findViewById(R.id.relative_layout_inner_text_view_rank);
            this.textViewUserAbbRank = view.findViewById(R.id.text_view_abb_rank);

            this.textViewTeacherCommentTag = view.findViewById(R.id.text_view_teacher_comment_tag);
            this.textViewTeacherComment = view.findViewById(R.id.text_view_teacher_comment_title);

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
        return "FeedbackReceiveDoubtsSubItem[" + super.toString() + "]";
    }

}