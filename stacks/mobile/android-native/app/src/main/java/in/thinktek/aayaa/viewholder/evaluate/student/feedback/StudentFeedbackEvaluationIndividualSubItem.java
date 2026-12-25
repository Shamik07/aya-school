package in.thinktek.aayaa.viewholder.evaluate.student.feedback;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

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
import com.daasuu.ahp.AnimateHorizontalProgressBar;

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
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;
import in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewSessionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentFeedbackEvaluationIndividualSubItem extends StudentFeedbackEvaluationIndividualAbstractModelItem<StudentFeedbackEvaluationIndividualSubItem.ChildViewHolder>
        implements ISectionable<StudentFeedbackEvaluationIndividualSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = StudentFeedbackEvaluationIndividualSubItem.class.getSimpleName();

    private IHeader header;

    public StudentFeedbackEvaluationIndividualSubItem(String id) {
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
        return R.layout.list_item_student_individual_feedback_evaluation;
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
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewChapter.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapter.setTextColor(ContextCompat.getColor(holder.textViewChapter.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getSessionCreated() > 0) {
                holder.textViewTitle.setText("Session number - " + getSessionNumber() + ", " + getSessionTitle());
                holder.textViewChapter.setText("Chapter - " + getChapterPosition() + ", " + getChapterTitle());
                holder.textViewChapter.setVisibility(View.VISIBLE);
            } else {
                holder.textViewTitle.setText("Session number - " + getSessionNumber() + ", Subject - " + getSubjectTitle());
                holder.textViewChapter.setVisibility(View.GONE);
            }

            holder.textViewSubject.setText("Subject - " + getSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDivision.setText("Teacher - " + getTeacherName());
            holder.textViewDivision.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfDoubts.setText("Session - " + getSessionTitle());
            holder.textViewNumberOfDoubts.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfDoubts.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfDoubts.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFeedbackResultTag.setText("Feedback answered - ");
            holder.textViewFeedbackResultTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeedbackResultTag.setTextColor(ContextCompat.getColor(
                    holder.textViewFeedbackResultTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getFeedbackPollSubmitted() > 0) {
                if (getVoteCharacOutcome() > 0) {
                    holder.textViewFeedbackResult.setText("Yes");
                    holder.textViewFeedbackResult.setBackground(ContextCompat.getDrawable(
                            holder.textViewFeedbackResult.getContext(),
                            R.drawable.bg_bubble_attendance_present));
                } else {
                    holder.textViewFeedbackResult.setText("No");
                    holder.textViewFeedbackResult.setBackground(ContextCompat.getDrawable(
                            holder.textViewFeedbackResult.getContext(),
                            R.drawable.bg_bubble_attendance_absent));
                }
            } else {
                holder.textViewFeedbackResult.setText("Not submitted");
                holder.textViewFeedbackResult.setBackground(ContextCompat.getDrawable(
                        holder.textViewFeedbackResult.getContext(),
                        R.drawable.bg_bubble_warning));
            }

            holder.textViewFeedbackResult.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFeedbackResult.setTextColor(ContextCompat.getColor(
                    holder.textViewFeedbackResult.getContext(),
                    R.color.ColorWhite));


            if (getIsExpired() > 0) {
                holder.textViewExpiryDate.setText("Expired -\n" + getFeedbackEndTime());
            } else {
                holder.textViewExpiryDate.setText("Expiring in -\n" + getFeedbackEndTime());
            }

            holder.textViewExpiryDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExpiryDate.setTextColor(ContextCompat.getColor(holder.textViewExpiryDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textView0.setText("0 %");
            holder.textView0.setTypeface(AppConstants.mTypefaceHeading);
            holder.textView0.setTextColor(ContextCompat.getColor(holder.textView0.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textView100.setText("100 %");
            holder.textView100.setTypeface(AppConstants.mTypefaceHeading);
            holder.textView100.setTextColor(ContextCompat.getColor(holder.textView100.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.animateHorizontalProgressBar.setMax(100);
            holder.animateHorizontalProgressBar.setProgress(getFeedbackResult());

            if (getTeacherHasImage() > 0) {
                holder.circleImageViewDivision.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewDivision.setVisibility(View.GONE);
                holder.textViewAbbDivision.setVisibility(View.GONE);

                String imageLink = getTeacherImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDivision);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDivision);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewDivision.getContext()).clear(
                            holder.circleImageViewDivision.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewDivision.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getTeacherUserSubAccountType())));
                holder.circleImageViewDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewDivision.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                holder.textViewAbbDivision.setVisibility(View.VISIBLE);

                holder.textViewAbbDivision.setText(getTeacherAbb());
                holder.textViewAbbDivision.setTypeface(mTypefaceHeading);
                holder.textViewAbbDivision.setTextColor(ContextCompat.getColor(
                        holder.textViewAbbDivision.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewDivision.getContext(),
                        CircleProvider.ColorDark(getTeacherUserSubAccountType())));
                holder.textViewAbbDivision.setBackground(ContextCompat.getDrawable(
                        holder.textViewAbbDivision.getContext(),
                        CircleProvider.ColorPrimary(getTeacherUserSubAccountType())));
            }

            if (getSubjectHasImage() > 0) {
                Log.d(TAG, "getSubjectHasImage yes " + getSubjectImageLink());

                holder.circleImageViewSubject.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSubject.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSubject.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubject.setVisibility(View.GONE);
                holder.textViewAbbSubject.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubject);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubject);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSubject.getContext()).clear(
                            holder.circleImageViewSubject.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubject.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubject.setBorderWidth(CIRCLE_STROKE_SMALL);
            } else {
                Log.d(TAG, "getSubjectHasImage no " + getSubjectAbb());

                holder.circleImageViewSubject.setVisibility(View.GONE);
                holder.relativeLayoutImageViewSubject.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSubject.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                holder.textViewAbbSubject.setVisibility(View.VISIBLE);

                holder.textViewAbbSubject.setText(getSubjectAbb());
                holder.textViewAbbSubject.setTypeface(mTypefaceHeading);
                holder.textViewAbbSubject.setTextColor(ContextCompat.getColor(
                        holder.textViewAbbSubject.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbSubject.setBackground(ContextCompat.getDrawable(
                        holder.textViewAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getSubjectTitle());
                    launchNewIntent.putExtra("session_id", getSessionId());
                    view.getContext().startActivity(launchNewIntent);
                    // ((Activity)view.getContext()).finish();
                }
            });

            holder.relativeLayoutMainDivision.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("user_name", getTeacherName());
                    launchNewIntent.putExtra("user_abb", getTeacherAbb());
                    launchNewIntent.putExtra("user_has_image", getTeacherHasImage());
                    launchNewIntent.putExtra("user_image_link", getTeacherImageLink());
                    launchNewIntent.putExtra("user_sub_account_type", getTeacherUserSubAccountType());
                    launchNewIntent.putExtra("user_is_online", 0);
                    launchNewIntent.putExtra("user_prime_id", getTeacherUserPrimeId());
                    launchNewIntent.putExtra("user_account_id", getTeacherId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubject, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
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

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutMainDivision;
        private CircleImageView circleImageViewDivision;
        private RelativeLayout relativeLayoutInnerTextViewDivision;
        private TextView textViewAbbDivision;

        private RelativeLayout relativeLayoutMainSubject;
        private RelativeLayout relativeLayoutImageViewSubject;
        private CircleImageView circleImageViewSubject;
        private RelativeLayout relativeLayoutOuterTextViewSubject;
        private RelativeLayout relativeLayoutInnerTextViewSubject;
        private TextView textViewAbbSubject;

        private TextView textViewTitle;
        private TextView textViewSubject;
        private TextView textViewChapter;
        private TextView textViewDivision;
        private TextView textViewNumberOfDoubts;

        private TextView textViewFeedbackResultTag;
        private TextView textViewFeedbackResult;

        private TextView textViewExpiryDate;

        private TextView textView0;
        private TextView textView100;

        private AnimateHorizontalProgressBar animateHorizontalProgressBar;

        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutMainDivision = view.findViewById(R.id.relative_layout_main_division);
            this.circleImageViewDivision = view.findViewById(R.id.circle_image_view_division);
            this.relativeLayoutInnerTextViewDivision = view.findViewById(R.id.relative_layout_inner_text_view_division);
            this.textViewAbbDivision = view.findViewById(R.id.text_view_abb_division);

            this.relativeLayoutMainSubject = view.findViewById(R.id.relative_layout_image_main_subject);
            this.relativeLayoutImageViewSubject = view.findViewById(R.id.relative_layout_image_view_subject);
            this.circleImageViewSubject = view.findViewById(R.id.circle_image_view_subject);
            this.relativeLayoutOuterTextViewSubject = view.findViewById(R.id.relative_layout_outer_text_view_subject);
            this.relativeLayoutInnerTextViewSubject = view.findViewById(R.id.relative_layout_inner_text_view_subject);
            this.textViewAbbSubject = view.findViewById(R.id.text_view_abb_subject);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewSubject = view.findViewById(R.id.text_view_subject);
            this.textViewChapter = view.findViewById(R.id.text_view_chapter);
            this.textViewDivision = view.findViewById(R.id.text_view_division);
            this.textViewNumberOfDoubts = view.findViewById(R.id.text_view_number_of_doubts);

            this.textViewFeedbackResultTag = view.findViewById(R.id.text_view_feedback_result_tag);
            this.textViewFeedbackResult = view.findViewById(R.id.text_view_feedback_result);

            this.textViewExpiryDate = view.findViewById(R.id.text_view_expiry_date);

            this.animateHorizontalProgressBar = view.findViewById(R.id.animate_horizontal_progress_bar);

            this.textView0 = view.findViewById(R.id.text_view_0);
            this.textView100 = view.findViewById(R.id.text_view_100);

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
        return "StudentFeedbackEvaluationIndividualSubItem[" + super.toString() + "]";
    }

}