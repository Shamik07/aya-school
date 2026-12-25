package in.thinktek.aayaa.viewholder.assignment;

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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;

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
import in.thinktek.aayaa.ui.activity.viewpager.AssignmentSubmissionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentReceiveSubItem extends AssignmentReceiveAbstractModelItem<AssignmentReceiveSubItem.ChildViewHolder>
        implements ISectionable<AssignmentReceiveSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AssignmentReceiveSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AssignmentReceiveSubItem(String id) {
        super(id);
        setDraggable(false); /// NOTICE ME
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
        return R.layout.list_item_assignment;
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

            holder.linearLayoutMain.setVisibility(View.VISIBLE);

            holder.assignmentTitle.setText(getAssignmentTitle());
            holder.assignmentTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.assignmentTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.assignmentDescription.setText(getAssignmentDescription());
            holder.assignmentDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.assignmentDescription.setTextColor(ContextCompat.getColor(holder.assignmentDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSubjectTitle.setText("Subject - " + getSubjectTitle());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);
                holder.linearLayoutTextViewSubject.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                Log.d("JSON", "imageLink Pre " + imageLink);
                if (imageLink == null) {
                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                }
                imageLink = getSubjectImageLink();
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
                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.linearLayoutTextViewSubject.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(AppConstants.mTypefaceHeading);

                holder.linearLayoutTextViewSubject.setBackground(ContextCompat.getDrawable(holder.linearLayoutTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSubjectAbb.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setTextColor(ContextCompat.getColor(holder.textViewSubjectAbb.getContext(),
                        R.color.ColorWhite));
            }

            holder.imageViewAssignmentSubmitted.setVisibility(View.VISIBLE);

            switch (getAssignmentHeader()) {
                case 0: {
                    holder.linearLayoutGradeRank.setVisibility(View.GONE);
                    if (getCompletedByStudent() > 0) {
                        holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_approved_24dp);
                    } else {
                        if (getAssignmentIsClosed() > 0) {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_denied_24dp);
                        } else {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_warning_yellow_24dp);
                        }
                    }
                    holder.textViewAssignmentTime.setText(getTimeStamp());
                    holder.textViewAssignmentTime.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewAssignmentTime.setTextColor(ContextCompat.getColor(holder.textViewAssignmentTime.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    if (getIsPending() > 0) {
                        holder.textViewAssignmentTime.setText("Was due\n\n" + getTimeStamp());
                    } else {
                        holder.textViewAssignmentTime.setText("Due in\n\n" + getTimeStamp());
                    }
                }
                break;

                case 1: {
                    holder.linearLayoutGradeRank.setVisibility(View.GONE);
                    if (getCompletedByStudent() > 0) {
                        holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_approved_24dp);
                    } else {
                        if (getAssignmentIsClosed() > 0) {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_denied_24dp);
                        } else {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_warning_yellow_24dp);
                        }
                    }
                    holder.textViewAssignmentTime.setText(getTimeStamp());
                    holder.textViewAssignmentTime.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewAssignmentTime.setTextColor(ContextCompat.getColor(holder.textViewAssignmentTime.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewAssignmentTime.setText("Was due\n\n" + getTimeStamp());
                }
                break;

                case 2: {
                    holder.linearLayoutGradeRank.setVisibility(View.GONE);
                    if (getCompletedByStudent() > 0) {
                        holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_approved_24dp);
                    } else {
                        if (getAssignmentIsClosed() > 0) {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_denied_24dp);
                        } else {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_warning_yellow_24dp);
                        }
                    }
                    holder.textViewAssignmentTime.setText(getTimeStamp());
                    holder.textViewAssignmentTime.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewAssignmentTime.setTextColor(ContextCompat.getColor(holder.textViewAssignmentTime.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewAssignmentTime.setText("Due in\n\n" + getTimeStamp());
                }
                break;

                case 3: {
                    if (getCompletedByStudent() > 0) {
                        holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_approved_24dp);
                    } else {
                        if (getAssignmentIsClosed() > 0) {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_denied_24dp);
                        } else {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_warning_yellow_24dp);
                        }
                    }
                    holder.textViewAssignmentTime.setText(getTimeStamp());
                    holder.textViewAssignmentTime.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewAssignmentTime.setTextColor(ContextCompat.getColor(holder.textViewAssignmentTime.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    if (getHasGrading() > 0) {
                        holder.linearLayoutGradeRank.setVisibility(View.VISIBLE);

                        holder.textViewRank.setText("Rank - " + getRank());
                        holder.textViewRank.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewRank.setTextColor(ContextCompat.getColor(holder.textViewRank.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewGrade.setText("Grade - " + getGrade() + "/" + getMaxGrade());
                        holder.textViewGrade.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewGrade.setTextColor(ContextCompat.getColor(holder.textViewGrade.getContext(),
                                ColorProvider.ColorSecondaryText()));
                    } else {
                        holder.linearLayoutGradeRank.setVisibility(View.GONE);
                    }

                    holder.textViewAssignmentTime.setText("Finished\n\n" + getTimeStamp());
                }
                break;

                case 4: {
                    holder.linearLayoutGradeRank.setVisibility(View.GONE);
                    if (getCompletedByStudent() > 0) {
                        holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_approved_24dp);
                    } else {
                        if (getAssignmentIsClosed() > 0) {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_request_denied_24dp);
                        } else {
                            holder.imageViewAssignmentSubmitted.setImageResource(R.drawable.ic_warning_yellow_24dp);
                        }
                    }
                    holder.textViewAssignmentTime.setText(getTimeStamp());
                    holder.textViewAssignmentTime.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewAssignmentTime.setTextColor(ContextCompat.getColor(holder.textViewAssignmentTime.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewAssignmentTime.setText("Submitted\n\n" + getTimeStamp());
                }
                break;
            }

            holder.textViewAssignmentTime.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAssignmentTime.setTextColor(ContextCompat.getColor(holder.textViewAssignmentTime.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Gson gson = new Gson();
                    String myJson = gson.toJson(getAssignmentReceiveModel());

                    Intent launchNewIntent = new Intent(view.getContext(), AssignmentSubmissionActivity.class);
                    launchNewIntent.putExtra("assignment_id", getAssignmentId());
                    launchNewIntent.putExtra("activity_title", getAssignmentTitle());
                    launchNewIntent.putExtra("pager_position", 0);
                    launchNewIntent.putExtra("has_grading", getHasGrading());
                    launchNewIntent.putExtra("has_student_online_submission", getAssignmentHasStudentOnlineSubmission());
                    launchNewIntent.putExtra("class", myJson);
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            // this will be highlighted
            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if(filter != null){
                    if(getAssignmentTitle() != null && getAssignmentTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.assignmentTitle, getAssignmentTitle(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }

                    if(getAssignmentDescription() != null && getAssignmentDescription().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.assignmentDescription, getAssignmentDescription(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        String userAccountType = "";

        if (getAssignmentTitle() != null) {
            name = getAssignmentTitle();
            Log.v(TAG, "filter called! " + getAssignmentTitle().toLowerCase().trim().contains(constraint));
        }
        if (getAssignmentDescription() != null) {
            userAccountType = getAssignmentDescription();
            Log.v(TAG, "filter called! " + getAssignmentDescription().toLowerCase().trim().contains(constraint));
        }
        return (getAssignmentTitle() != null && name.toLowerCase().trim().contains(constraint)) || (getAssignmentDescription() != null && userAccountType.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewSubjectAbb, assignmentTitle, assignmentDescription, textViewAssignmentTime,
                textViewRank, textViewGrade, textViewSubjectTitle;
        private CircleImageView circleImageViewSubjectPic;
        private LinearLayout rootLayout, linearLayoutTextViewSubject, linearLayoutMain;
        private ImageView imageViewAssignmentSubmitted;
        private View viewDivider;
        private LinearLayout linearLayoutGradeRank;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.circleImageViewSubjectPic = view.findViewById(R.id.circle_image_view_assignment_subject_pic);

            this.linearLayoutTextViewSubject = view.findViewById(R.id.linear_layout_text_view_subject);
            this.textViewSubjectAbb = view.findViewById(R.id.text_view_subject_abb);

            this.assignmentTitle = view.findViewById(R.id.text_view_assignment_title);
            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
            this.linearLayoutGradeRank = view.findViewById(R.id.linear_layout_grade_rank);
            this.textViewRank = view.findViewById(R.id.text_view_rank);
            this.textViewGrade = view.findViewById(R.id.text_view_grade);
            this.assignmentDescription = view.findViewById(R.id.text_view_assignment_description);

            this.textViewAssignmentTime = view.findViewById(R.id.text_view_assignment_time);
            this.imageViewAssignmentSubmitted = view.findViewById(R.id.image_view_assignment_submitted);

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
        return "AssignmentReceiveSubItem[" + super.toString() + "]";
    }

}