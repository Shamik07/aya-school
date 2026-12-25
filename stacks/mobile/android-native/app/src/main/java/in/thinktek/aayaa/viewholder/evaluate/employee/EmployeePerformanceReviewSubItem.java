package in.thinktek.aayaa.viewholder.evaluate.employee;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DecimalFormat;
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
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewEmployeePerformanceReviewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EmployeePerformanceReviewSubItem extends EmployeePerformanceReviewAbstractModelItem<EmployeePerformanceReviewSubItem.ChildViewHolder>
        implements ISectionable<EmployeePerformanceReviewSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EmployeePerformanceReviewSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public EmployeePerformanceReviewSubItem(String id) {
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
        return R.layout.list_item_employee_performance_review;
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
            holder.cardViewRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getEmployeeMonthlyReviewTitle().equalsIgnoreCase("")) {
                holder.textViewMonthlyReviewTitle.setVisibility(View.GONE);
            } else {
                holder.textViewMonthlyReviewTitle.setVisibility(View.VISIBLE);
                holder.textViewMonthlyReviewTitle.setText(getEmployeeMonthlyReviewTitle());
                holder.textViewMonthlyReviewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMonthlyReviewTitle.setTextColor(ContextCompat.getColor(holder.textViewMonthlyReviewTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getUserHasImage() > 0) {
                holder.circleImageViewEmployeePic.setVisibility(View.VISIBLE);

                holder.textViewEmployeeAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewEmployeeAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewEmployeePic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewEmployeePic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewEmployeePic.getContext()).clear(
                            holder.circleImageViewEmployeePic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewEmployeePic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewEmployeePic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getUserSubAccountType())));
                holder.circleImageViewEmployeePic.setBorderWidth(CIRCLE_STROKE_LARGE);

            } else {
                holder.circleImageViewEmployeePic.setVisibility(View.GONE);

                holder.textViewEmployeeAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewEmployeeAbb.setVisibility(View.VISIBLE);

                holder.textViewEmployeeAbb.setText(getUserAbb());
                holder.textViewEmployeeAbb.setTypeface(AppConstants.mTypefaceHeading);

                holder.relativeLayoutInnerTextViewEmployeeAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                holder.textViewEmployeeAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getUserSubAccountType())));
            }

            holder.textViewEmployeeName.setText(getUserName());
            holder.textViewEmployeeName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewEmployeeName.setTextColor(ContextCompat.getColor(holder.textViewEmployeeName.getContext(),
                    ColorProvider.ColorPrimary(getUserSubAccountType())));

            holder.textViewEmployeeJobTitle.setText("Job title - " + getJobTitle());
            holder.textViewEmployeeJobTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewEmployeeJobTitle.setTextColor(ContextCompat.getColor(holder.textViewEmployeeJobTitle.getContext(),
                    ColorProvider.ColorSecondaryText()));

            int attendancePresent = getAttendancePresent();
            int attendanceTotal = getAttendanceTotal();

            double attendancePercentage = (double) (attendancePresent / attendanceTotal) * 100;

            DecimalFormat decimalFormat = new DecimalFormat(".#");
            String result = decimalFormat.format(attendancePercentage);

            holder.textViewAttendanceSummary.setText("Attended " + String.valueOf(getAttendancePresent())
                    + " days out of a possible " + String.valueOf(getAttendanceTotal())
                    + " days.\nAttendance is " + result + " %");
            holder.textViewAttendanceSummary.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendanceSummary.setTextColor(ContextCompat.getColor(holder.textViewAttendanceSummary.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsSubmitted() == 0) {
                holder.linearLayoutRatingsRow.setVisibility(View.GONE);
                holder.linearLayoutMainSupervisorsComment.setVisibility(View.GONE);
            } else {
                holder.linearLayoutMainSupervisorsComment.setVisibility(View.VISIBLE);

                holder.textViewSupervisorsCommentTag.setText("Supervisors's comment");
                holder.textViewSupervisorsCommentTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSupervisorsCommentTag.setTextColor(ContextCompat.getColor(holder.textViewSupervisorsCommentTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewSupervisorName.setText(getUserSupervisorName());
                holder.textViewSupervisorName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSupervisorName.setTextColor(ContextCompat.getColor(holder.textViewSupervisorName.getContext(),
                        ColorProvider.ColorPrimary(getUserSupervisorSubAccountType())));

                holder.textViewReviewDate.setText("Date submitted - " + getReviewDate() + " or " + getReviewDateTag());
                holder.textViewReviewDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewReviewDate.setTextColor(ContextCompat.getColor(holder.textViewReviewDate.getContext(),
                        ColorProvider.ColorSecondaryText()));

                if (getUserSupervisorHasImage() > 0) {
                    holder.circleImageViewPicSupervisor.setVisibility(View.VISIBLE);

                    holder.textViewAbbSupervisor.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewAbbSupervisor.setVisibility(View.GONE);

                    String imageLink = getUserSupervisorImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicSupervisor);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicSupervisor);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicSupervisor.getContext()).clear(
                                holder.circleImageViewPicSupervisor.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicSupervisor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPicSupervisor.setBorderColor(ContextCompat.getColor(holder.circleImageViewPicSupervisor.getContext(),
                            ColorProvider.ColorPrimary(getUserSupervisorSubAccountType())));
                    holder.circleImageViewPicSupervisor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                } else {
                    holder.circleImageViewPicSupervisor.setVisibility(View.GONE);

                    holder.textViewAbbSupervisor.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewAbbSupervisor.setVisibility(View.VISIBLE);

                    holder.textViewAbbSupervisor.setText(getUserSupervisorAbb());
                    holder.textViewAbbSupervisor.setTypeface(AppConstants.mTypefaceHeading);

                    holder.relativeLayoutInnerTextViewAbbSupervisor.setBackground(
                            ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbbSupervisor.getContext(),
                                    CircleProvider.ColorDark(getUserSupervisorSubAccountType())));
                    holder.textViewAbbSupervisor.setBackground(
                            ContextCompat.getDrawable(holder.textViewAbbSupervisor.getContext(),
                                    CircleProvider.ColorPrimary(getUserSupervisorSubAccountType())));
                }

                holder.textInputLayoutCommentTitle.setCounterEnabled(true);
                holder.textInputLayoutCommentTitle.setErrorEnabled(true);
                holder.textInputLayoutCommentTitle.setCounterMaxLength(150);
                holder.textInputLayoutCommentTitle.setTypeface(mTypefaceHeading);
                holder.textInputLayoutCommentTitle.setEnabled(false);

                holder.editTextCommentTitle.setEnabled(false);
                holder.editTextCommentTitle.setTypeface(mTypefaceSubHeading);
                holder.editTextCommentTitle.setTextColor(ContextCompat.getColor(holder.editTextCommentTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));
                holder.editTextCommentTitle.setHint("");
                holder.textInputLayoutCommentTitle.setHint("Title");
                holder.editTextCommentTitle.setText(getReviewTitle());

                holder.textInputLayoutCommentDescription.setCounterEnabled(true);
                holder.textInputLayoutCommentDescription.setErrorEnabled(true);
                holder.textInputLayoutCommentDescription.setCounterMaxLength(500);
                holder.textInputLayoutCommentDescription.setTypeface(mTypefaceHeading);
                holder.textInputLayoutCommentDescription.setEnabled(false);

                holder.editTextCommentDescription.setEnabled(false);
                holder.editTextCommentDescription.setTypeface(mTypefaceSubHeading);
                holder.editTextCommentDescription.setTextColor(ContextCompat.getColor(holder.editTextCommentDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));
                holder.editTextCommentDescription.setHint("");
                holder.textInputLayoutCommentDescription.setHint("Description");
                holder.editTextCommentDescription.setText(getReviewDescription());

                if (getShowScores() == 0) {
                    holder.linearLayoutRatingsRow.setVisibility(View.GONE);
                } else {
                    holder.linearLayoutRatingsRow.setVisibility(View.VISIBLE);


                    holder.textViewRatingTagAttendanceAndPunctuality.setText(R.string.employee_performance_rating_tag_one);
                    holder.textViewRatingTagAttendanceAndPunctuality.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagAttendanceAndPunctuality.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagAttendanceAndPunctuality.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarAttendanceAndPunctuality.setEnabled(false);
                    holder.ratingBarAttendanceAndPunctuality.setNumStars(getAttendanceAndPunctuality());
                    holder.ratingBarAttendanceAndPunctuality.setMax(10);

                    holder.textViewRatingValueAttendanceAndPunctuality.setText(String.valueOf(getAttendanceAndPunctuality()));
                    holder.textViewRatingValueAttendanceAndPunctuality.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueAttendanceAndPunctuality.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueAttendanceAndPunctuality.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagCommunicationSkill.setText(R.string.employee_performance_rating_tag_two);
                    holder.textViewRatingTagCommunicationSkill.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagCommunicationSkill.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagCommunicationSkill.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarCommunicationSkill.setEnabled(false);
                    holder.ratingBarCommunicationSkill.setNumStars(getCommunicationSkill());
                    holder.ratingBarCommunicationSkill.setMax(10);

                    holder.textViewRatingValueCommunicationSkill.setText(String.valueOf(getCommunicationSkill()));
                    holder.textViewRatingValueCommunicationSkill.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueCommunicationSkill.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueCommunicationSkill.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagAppearance.setText(R.string.employee_performance_rating_tag_three);
                    holder.textViewRatingTagAppearance.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagAppearance.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagAppearance.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarAppearance.setEnabled(false);
                    holder.ratingBarAppearance.setNumStars(getAppearance());
                    holder.ratingBarAppearance.setMax(10);

                    holder.textViewRatingValueAppearance.setText(String.valueOf(getAppearance()));
                    holder.textViewRatingValueAppearance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueAppearance.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueAppearance.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagProductivity.setText(R.string.employee_performance_rating_tag_four);
                    holder.textViewRatingTagProductivity.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagProductivity.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagProductivity.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarProductivity.setEnabled(false);
                    holder.ratingBarProductivity.setNumStars(getProductivity());
                    holder.ratingBarProductivity.setMax(10);

                    holder.textViewRatingValueProductivity.setText(String.valueOf(getProductivity()));
                    holder.textViewRatingValueProductivity.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueProductivity.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueProductivity.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagWorkQuantity.setText(R.string.employee_performance_rating_tag_five);
                    holder.textViewRatingTagWorkQuantity.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagWorkQuantity.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagWorkQuantity.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarWorkQuantity.setEnabled(false);
                    holder.ratingBarWorkQuantity.setNumStars(getWorkQuantity());
                    holder.ratingBarWorkQuantity.setMax(10);

                    holder.textViewRatingValueWorkQuantity.setText(String.valueOf(getWorkQuantity()));
                    holder.textViewRatingValueWorkQuantity.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueWorkQuantity.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueWorkQuantity.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagWorkQuality.setText(R.string.employee_performance_rating_tag_six);
                    holder.textViewRatingTagWorkQuality.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagWorkQuality.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagWorkQuality.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarWorkQuality.setEnabled(false);
                    holder.ratingBarWorkQuality.setNumStars(getWorkQuality());
                    holder.ratingBarWorkQuality.setMax(10);

                    holder.textViewRatingValueWorkQuality.setText(String.valueOf(getWorkQuality()));
                    holder.textViewRatingValueWorkQuality.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueWorkQuality.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueWorkQuality.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagWorkConsistency.setText(R.string.employee_performance_rating_tag_seven);
                    holder.textViewRatingTagWorkConsistency.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagWorkConsistency.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagWorkConsistency.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarWorkConsistency.setEnabled(false);
                    holder.ratingBarWorkConsistency.setNumStars(getWorkConsistency());
                    holder.ratingBarWorkConsistency.setMax(10);

                    holder.textViewRatingValueWorkConsistency.setText(String.valueOf(getWorkConsistency()));
                    holder.textViewRatingValueWorkConsistency.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueWorkConsistency.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueWorkConsistency.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagKnowledgeOfJob.setText(R.string.employee_performance_rating_tag_eight);
                    holder.textViewRatingTagKnowledgeOfJob.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagKnowledgeOfJob.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagKnowledgeOfJob.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarKnowledgeOfJob.setEnabled(false);
                    holder.ratingBarKnowledgeOfJob.setNumStars(getKnowledgeOfJob());
                    holder.ratingBarKnowledgeOfJob.setMax(10);

                    holder.textViewRatingValueKnowledgeOfJob.setText(String.valueOf(getKnowledgeOfJob()));
                    holder.textViewRatingValueKnowledgeOfJob.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueKnowledgeOfJob.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueKnowledgeOfJob.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagAttitude.setText(R.string.employee_performance_rating_tag_nine);
                    holder.textViewRatingTagAttitude.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagAttitude.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagAttitude.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarAttitude.setEnabled(false);
                    holder.ratingBarAttitude.setNumStars(getAttitude());
                    holder.ratingBarAttitude.setMax(10);

                    holder.textViewRatingValueAttitude.setText(String.valueOf(getAttitude()));
                    holder.textViewRatingValueAttitude.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueAttitude.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueAttitude.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


                    holder.textViewRatingTagJudgement.setText(R.string.employee_performance_rating_tag_ten);
                    holder.textViewRatingTagJudgement.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewRatingTagJudgement.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingTagJudgement.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.ratingBarJudgement.setEnabled(false);
                    holder.ratingBarJudgement.setNumStars(getJudgement());
                    holder.ratingBarJudgement.setMax(10);

                    holder.textViewRatingValueJudgement.setText(String.valueOf(getJudgement()));
                    holder.textViewRatingValueJudgement.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRatingValueJudgement.setTextColor(ContextCompat.getColor(
                            holder.textViewRatingValueJudgement.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if (filter != null) {
                    if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewEmployeeName, getUserName(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());

        if (getIsSubmitted() > 0) {
            /*Do nothing*/
        } else if (getIsSupervisor() > 0) {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewEmployeePerformanceReviewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getEmployeeMonthlyReviewTitle());

                    launchNewIntent.putExtra("employeePerformanceReviewId", getEmployeePerformanceReviewId());
                    launchNewIntent.putExtra("userName", getUserName());
                    launchNewIntent.putExtra("userHasImage", getUserHasImage());
                    launchNewIntent.putExtra("userImageLink", getUserImageLink());
                    launchNewIntent.putExtra("userAbb", getUserAbb());
                    launchNewIntent.putExtra("userSubAccountType", getUserSubAccountType());
                    launchNewIntent.putExtra("userSupervisorName", getUserSupervisorName());
                    launchNewIntent.putExtra("userSupervisorHasImage", getUserSupervisorHasImage());
                    launchNewIntent.putExtra("userSupervisorImageLink", getUserSupervisorImageLink());
                    launchNewIntent.putExtra("userSupervisorAbb", getUserSupervisorAbb());
                    launchNewIntent.putExtra("userSupervisorSubAccountType", getUserSupervisorSubAccountType());
                    launchNewIntent.putExtra("jobTitle", getJobTitle());
                    launchNewIntent.putExtra("employeeMonthlyReviewTitle", getEmployeeMonthlyReviewTitle());
                    launchNewIntent.putExtra("reviewTitle", getReviewTitle());
                    launchNewIntent.putExtra("isSubmitted", getIsSubmitted());
                    launchNewIntent.putExtra("attendanceAndPunctuality", getAttendanceAndPunctuality());
                    launchNewIntent.putExtra("communicationSkill", getCommunicationSkill());
                    launchNewIntent.putExtra("appearance", getAppearance());
                    launchNewIntent.putExtra("productivity", getProductivity());
                    launchNewIntent.putExtra("workQuantity", getWorkQuantity());
                    launchNewIntent.putExtra("workQuality", getWorkQuality());
                    launchNewIntent.putExtra("workConsistency", getWorkConsistency());
                    launchNewIntent.putExtra("knowledgeOfJob", getKnowledgeOfJob());
                    launchNewIntent.putExtra("attitude", getAttitude());
                    launchNewIntent.putExtra("judgement", getJudgement());
                    launchNewIntent.putExtra("reviewDate", getReviewDate());
                    launchNewIntent.putExtra("reviewDateTag", getReviewDateTag());
                    launchNewIntent.putExtra("attendanceTotal", getAttendanceTotal());
                    launchNewIntent.putExtra("attendancePresent", getAttendancePresent());
                    launchNewIntent.putExtra("showScores", getShowScores());
                    launchNewIntent.putExtra("reviewDescription", getReviewDescription());

                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private CardView cardViewRootLayout;
        private LinearLayout linearLayoutMainContent;

        private TextView textViewMonthlyReviewTitle;

        private RelativeLayout relativeLayoutImageMainEmployee;
        private CircleImageView circleImageViewEmployeePic;
        private RelativeLayout relativeLayoutInnerTextViewEmployeeAbb;
        private TextView textViewEmployeeAbb;

        private TextView textViewEmployeeName;
        private TextView textViewEmployeeJobTitle;

        private LinearLayout linearLayoutRatingsRow;

        private LinearLayout linearLayoutMainAttendanceAndPunctuality;
        private TextView textViewRatingTagAttendanceAndPunctuality;
        private RatingBar ratingBarAttendanceAndPunctuality;
        private TextView textViewRatingValueAttendanceAndPunctuality;

        private LinearLayout linearLayoutMainCommunicationSkill;
        private TextView textViewRatingTagCommunicationSkill;
        private RatingBar ratingBarCommunicationSkill;
        private TextView textViewRatingValueCommunicationSkill;

        private LinearLayout linearLayoutMainAppearance;
        private TextView textViewRatingTagAppearance;
        private RatingBar ratingBarAppearance;
        private TextView textViewRatingValueAppearance;

        private LinearLayout linearLayoutMainProductivity;
        private TextView textViewRatingTagProductivity;
        private RatingBar ratingBarProductivity;
        private TextView textViewRatingValueProductivity;

        private LinearLayout linearLayoutMainWorkQuantity;
        private TextView textViewRatingTagWorkQuantity;
        private RatingBar ratingBarWorkQuantity;
        private TextView textViewRatingValueWorkQuantity;

        private LinearLayout linearLayoutMainWorkQuality;
        private TextView textViewRatingTagWorkQuality;
        private RatingBar ratingBarWorkQuality;
        private TextView textViewRatingValueWorkQuality;

        private LinearLayout linearLayoutMainWorkConsistency;
        private TextView textViewRatingTagWorkConsistency;
        private RatingBar ratingBarWorkConsistency;
        private TextView textViewRatingValueWorkConsistency;

        private LinearLayout linearLayoutMainKnowledgeOfJob;
        private TextView textViewRatingTagKnowledgeOfJob;
        private RatingBar ratingBarKnowledgeOfJob;
        private TextView textViewRatingValueKnowledgeOfJob;

        private LinearLayout linearLayoutMainAttitude;
        private TextView textViewRatingTagAttitude;
        private RatingBar ratingBarAttitude;
        private TextView textViewRatingValueAttitude;

        private LinearLayout linearLayoutMainJudgement;
        private TextView textViewRatingTagJudgement;
        private RatingBar ratingBarJudgement;
        private TextView textViewRatingValueJudgement;


        private TextView textViewAttendanceSummary;
        private LinearLayout linearLayoutMainSupervisorsComment;

        private TextView textViewSupervisorsCommentTag;
        private LinearLayout linearLayoutSupervisor;


        private RelativeLayout relativeLayoutCircleMainSupervisor;
        private CircleImageView circleImageViewPicSupervisor;
        private RelativeLayout relativeLayoutInnerTextViewAbbSupervisor;
        private TextView textViewAbbSupervisor;

        private TextView textViewSupervisorName;
        private TextView textViewReviewDate;

        private LinearLayout linearLayoutSupervisorComment;
        private TextInputLayout textInputLayoutCommentTitle;
        private EditText editTextCommentTitle;
        private TextInputLayout textInputLayoutCommentDescription;
        private EditText editTextCommentDescription;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);
            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);
            this.textViewMonthlyReviewTitle = view.findViewById(R.id.text_view_review_title);

            this.relativeLayoutImageMainEmployee = view.findViewById(R.id.relative_layout_image_main_employee);
            this.circleImageViewEmployeePic = view.findViewById(R.id.circle_image_view_employee_pic);
            this.relativeLayoutInnerTextViewEmployeeAbb = view.findViewById(R.id.relative_layout_inner_text_view_employee_abb);
            this.textViewEmployeeAbb = view.findViewById(R.id.text_view_employee_abb);

            this.textViewEmployeeName = view.findViewById(R.id.text_view_employee_name);
            this.textViewEmployeeJobTitle = view.findViewById(R.id.text_view_employee_job_title);


            this.linearLayoutRatingsRow = view.findViewById(R.id.linear_layout_ratings_row);

            this.linearLayoutMainAttendanceAndPunctuality = view.findViewById(R.id.linear_layout_main_attendance_and_punctuality);
            this.textViewRatingTagAttendanceAndPunctuality = view.findViewById(R.id.text_view_rating_tag_attendance_and_punctuality);
            this.ratingBarAttendanceAndPunctuality = view.findViewById(R.id.rating_bar_attendance_and_punctuality);
            this.textViewRatingValueAttendanceAndPunctuality = view.findViewById(R.id.text_view_rating_value_attendance_and_punctuality);

            this.linearLayoutMainCommunicationSkill = view.findViewById(R.id.linear_layout_main_communication_skill);
            this.textViewRatingTagCommunicationSkill = view.findViewById(R.id.text_view_rating_tag_communication_skill);
            this.ratingBarCommunicationSkill = view.findViewById(R.id.rating_bar_communication_skill);
            this.textViewRatingValueCommunicationSkill = view.findViewById(R.id.text_view_rating_value_communication_skill);

            this.linearLayoutMainAppearance = view.findViewById(R.id.linear_layout_main_appearance);
            this.textViewRatingTagAppearance = view.findViewById(R.id.text_view_rating_tag_appearance);
            this.ratingBarAppearance = view.findViewById(R.id.rating_bar_appearance);
            this.textViewRatingValueAppearance = view.findViewById(R.id.text_view_rating_value_appearance);

            this.linearLayoutMainProductivity = view.findViewById(R.id.linear_layout_main_productivity);
            this.textViewRatingTagProductivity = view.findViewById(R.id.text_view_rating_tag_productivity);
            this.ratingBarProductivity = view.findViewById(R.id.rating_bar_productivity);
            this.textViewRatingValueProductivity = view.findViewById(R.id.text_view_rating_value_productivity);

            this.linearLayoutMainWorkQuantity = view.findViewById(R.id.linear_layout_main_work_quantity);
            this.textViewRatingTagWorkQuantity = view.findViewById(R.id.text_view_rating_tag_work_quantity);
            this.ratingBarWorkQuantity = view.findViewById(R.id.rating_bar_work_quantity);
            this.textViewRatingValueWorkQuantity = view.findViewById(R.id.text_view_rating_value_work_quantity);

            this.linearLayoutMainWorkQuality = view.findViewById(R.id.linear_layout_main_work_quality);
            this.textViewRatingTagWorkQuality = view.findViewById(R.id.text_view_rating_tag_work_quality);
            this.ratingBarWorkQuality = view.findViewById(R.id.rating_bar_work_quality);
            this.textViewRatingValueWorkQuality = view.findViewById(R.id.text_view_rating_value_work_quality);

            this.linearLayoutMainWorkConsistency = view.findViewById(R.id.linear_layout_main_work_consistency);
            this.textViewRatingTagWorkConsistency = view.findViewById(R.id.text_view_rating_tag_work_consistency);
            this.ratingBarWorkConsistency = view.findViewById(R.id.rating_bar_work_consistency);
            this.textViewRatingValueWorkConsistency = view.findViewById(R.id.text_view_rating_value_work_consistency);

            this.linearLayoutMainKnowledgeOfJob = view.findViewById(R.id.linear_layout_main_knowledge_of_job);
            this.textViewRatingTagKnowledgeOfJob = view.findViewById(R.id.text_view_rating_tag_knowledge_of_job);
            this.ratingBarKnowledgeOfJob = view.findViewById(R.id.rating_bar_knowledge_of_job);
            this.textViewRatingValueKnowledgeOfJob = view.findViewById(R.id.text_view_rating_value_knowledge_of_job);

            this.linearLayoutMainAttitude = view.findViewById(R.id.linear_layout_main_attitude);
            this.textViewRatingTagAttitude = view.findViewById(R.id.text_view_rating_tag_attitude);
            this.ratingBarAttitude = view.findViewById(R.id.rating_bar_attitude);
            this.textViewRatingValueAttitude = view.findViewById(R.id.text_view_rating_value_attitude);

            this.linearLayoutMainJudgement = view.findViewById(R.id.linear_layout_main_judgement);
            this.textViewRatingTagJudgement = view.findViewById(R.id.text_view_rating_tag_judgement);
            this.ratingBarJudgement = view.findViewById(R.id.rating_bar_judgement);
            this.textViewRatingValueJudgement = view.findViewById(R.id.text_view_rating_value_judgement);

            this.textViewAttendanceSummary = view.findViewById(R.id.text_view_attendance_summary);

            this.linearLayoutMainSupervisorsComment = view.findViewById(R.id.linear_layout_main_supervisors_comment);

            this.textViewSupervisorsCommentTag = view.findViewById(R.id.text_view_supervisors_comment_tag);
            this.linearLayoutSupervisor = view.findViewById(R.id.linear_layout_supervisor);

            this.relativeLayoutCircleMainSupervisor = view.findViewById(R.id.relative_layout_circle_main_supervisor);
            this.circleImageViewPicSupervisor = view.findViewById(R.id.circle_image_view_pic_supervisor);
            this.relativeLayoutInnerTextViewAbbSupervisor = view.findViewById(R.id.relative_layout_inner_text_view_abb_supervisor);
            this.textViewAbbSupervisor = view.findViewById(R.id.text_view_abb_supervisor);

            this.textViewSupervisorName = view.findViewById(R.id.text_view_supervisor_name);
            this.textViewReviewDate = view.findViewById(R.id.text_view_review_date);

            this.linearLayoutSupervisorComment = view.findViewById(R.id.linear_layout_supervisor_comment);
            this.textInputLayoutCommentTitle = view.findViewById(R.id.text_input_layout_comment_title);
            this.editTextCommentTitle = view.findViewById(R.id.edit_text_comment_title);
            this.textInputLayoutCommentDescription = view.findViewById(R.id.text_input_layout_comment_description);
            this.editTextCommentDescription = view.findViewById(R.id.edit_text_comment_description);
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
        return "EmployeePerformanceReviewSubItem[" + super.toString() + "]";
    }

}