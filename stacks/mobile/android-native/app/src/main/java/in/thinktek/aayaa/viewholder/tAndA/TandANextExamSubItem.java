package in.thinktek.aayaa.viewholder.tAndA;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandANextExamSubItem extends TandANextExamAbstractModelItem<TandANextExamSubItem.ChildViewHolder>
        implements ISectionable<TandANextExamSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = TandANextExamSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public TandANextExamSubItem(String id) {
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
        return R.layout.list_item_t_and_a_next_exams;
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
            holder.linearLayoutRootLayoutTandANextExam.setVisibility(getTandANextExamRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutTandANextExam.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutTandANextExam.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayoutTandANextExam.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewExamTitle.setText(getExamTitle());
            holder.textViewExamTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewExamTitle.setTextColor(ContextCompat.getColor(holder.textViewExamTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewExamSubjectName.setText(getExamSubjectTitle());
            holder.textViewExamSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamSubjectName.setTextColor(ContextCompat.getColor(holder.textViewExamSubjectName.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewExamDate.setText("Exam starts in " + getExamInTime());
            holder.textViewExamDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamDate.setTextColor(ContextCompat.getColor(holder.textViewExamDate.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewExamTimeFrom.setText(getExamStartTime());
            holder.textViewExamTimeFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamTimeFrom.setTextColor(ContextCompat.getColor(holder.textViewExamTimeFrom.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewExamTimeTo.setText(getExamEndTime());
            holder.textViewExamTimeTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamTimeTo.setTextColor(ContextCompat.getColor(holder.textViewExamTimeTo.getContext(), ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.textViewUserAbb.setVisibility(View.VISIBLE);

            holder.textViewUserAbb.setText(String.valueOf(getExamDaysLeft()));
            holder.textViewUserAbb.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("exam_id", getExamId());
                    launchNewIntent.putExtra("exam_title", getExamTitle());
                    launchNewIntent.putExtra("exam_number_of_days_left", getExamDaysLeft());
                    launchNewIntent.putExtra("subject_name", getExamSubjectTitle());
                    launchNewIntent.putExtra("exam_is_part_of_main_exam", getExamIsMainExam());
                    launchNewIntent.putExtra("main_exam_title", getExamMainTitle());
                    launchNewIntent.putExtra("exam_date", getExamInTime());
                    launchNewIntent.putExtra("exam_time_start", getExamStartTime());
                    launchNewIntent.putExtra("exam_time_end", getExamStartTime());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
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

        private LinearLayout linearLayoutRootLayoutTandANextExam;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private TextView textViewUserAbb, textViewExamTitle, textViewExamSubjectName, textViewExamDate,
                textViewExamTimeFrom, textViewExamTimeTo;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutTandANextExam = (LinearLayout) view.findViewById(R.id.root_layout_t_and_a_next_exam);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutOuterTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_exam_abb);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_exam_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_exam_abb);

            this.textViewExamTitle = (TextView) view.findViewById(R.id.text_view_exam_title);
            this.textViewExamSubjectName = (TextView) view.findViewById(R.id.text_view_subject_name);
            this.textViewExamDate = (TextView) view.findViewById(R.id.text_view_exam_date);
            this.textViewExamTimeFrom = (TextView) view.findViewById(R.id.text_view_exam_start_time);
            this.textViewExamTimeTo = (TextView) view.findViewById(R.id.text_view_exam_end_time);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}