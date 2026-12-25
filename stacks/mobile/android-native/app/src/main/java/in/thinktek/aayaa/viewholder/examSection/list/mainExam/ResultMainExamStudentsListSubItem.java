package in.thinktek.aayaa.viewholder.examSection.list.mainExam;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;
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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewMainExamResultStudentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultMainExamStudentsListSubItem extends ResultMainExamStudentsListAbstractModelItem<ResultMainExamStudentsListSubItem.ChildViewHolder>
        implements ISectionable<ResultMainExamStudentsListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ResultMainExamStudentsListSubItem.class.getSimpleName();

    private Snackbar snackbar;

    private IHeader header;

    public ResultMainExamStudentsListSubItem(String id) {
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
        return R.layout.list_item_result_exam_student_list;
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
            final ChildViewHolder childViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewStudentName.setText(getStudentFirstName() + " " + getStudentLastName());
            holder.textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

            if (getResultUploaded() > 0) {
                holder.linearLayoutResultUploaded.setVisibility(View.VISIBLE);

                holder.textViewStudentRank.setText(getRank());
                holder.textViewStudentRank.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewStudentRank.setTextColor(ContextCompat.getColor(holder.textViewStudentRank.getContext(),
                        ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

                holder.textViewStudentMarks.setText(String.valueOf(getOverall()) + " %");
                holder.textViewStudentMarks.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewStudentMarks.setTextColor(ContextCompat.getColor(holder.textViewStudentRank.getContext(),
                        ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

                if (getExamResultsUploaded() > 0) {
                    holder.textViewResultIsFinal.setText("Result is final - Yes");
                } else {
                    holder.textViewResultIsFinal.setText("Result is final - No");
                }
                holder.textViewResultIsFinal.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewResultIsFinal.setTextColor(ContextCompat.getColor(holder.textViewResultIsFinal.getContext(),
                        ColorProvider.ColorSecondaryText()));

                if (getOverall() >= getExamPassingScore()) {
                    holder.textViewResult.setText("Result - " + getStudentFirstName() + " has PASSED");
                    holder.textViewResult.setTextColor(ContextCompat.getColor(holder.textViewResult.getContext(),
                            R.color.ColorGreen));
                } else {
                    holder.textViewResult.setText("Result - " + getStudentFirstName() + " has FAILED");
                    holder.textViewResult.setTextColor(ContextCompat.getColor(holder.textViewResult.getContext(),
                            R.color.ColorRed));
                }
                holder.textViewResult.setTypeface(AppConstants.mTypefaceHeading);

            } else {
                holder.textViewStudentRank.setVisibility(GONE);
                holder.textViewStudentMarks.setVisibility(GONE);
                holder.textViewStudentRank.setVisibility(GONE);
                holder.textViewResultIsFinal.setVisibility(GONE);
                holder.linearLayoutResultUploaded.setVisibility(View.GONE);
            }

            holder.textViewPassingMarks.setText("Passing percentage - " + String.valueOf(getExamPassingScore()) + " %");
            holder.textViewPassingMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPassingMarks.setTextColor(ContextCompat.getColor(holder.textViewPassingMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMaximumMarks.setVisibility(GONE);
            holder.textViewPaperLinkAttached.setVisibility(GONE);

            if (getTeacherHasCommented() > 0) {
                holder.textViewTeacherHasCommented.setText("Class Teacher has commented - Yes");
            } else {
                holder.textViewTeacherHasCommented.setText("Class Teacher has commented - No");
            }

            holder.textViewTeacherHasCommented.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTeacherHasCommented.setTextColor(ContextCompat.getColor(holder.textViewTeacherHasCommented.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getStudentHasImage() > 0) {
                holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(GONE);
                holder.textViewLevel2Abb.setVisibility(GONE);

                String imageLink = getStudentImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewLevel2Pic.getContext()).clear(
                            holder.circleImageViewLevel2Pic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLevel2Pic.setVisibility(GONE);
                holder.relativeLayoutLevel2Pic.setVisibility(GONE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                holder.textViewLevel2Abb.setText(getStudentAbb());
                holder.textViewLevel2Abb.setTypeface(mTypefaceHeading);
                holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            holder.textViewLevel1Abb.setText(getRollNumber());
            holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
            holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                    CircleProvider.ColorPrimary(getStudentUserSubAccountType())));

            if (getTeacherHasCommented() > 0) {
                holder.linearLayoutMainTeacherComment.setVisibility(View.VISIBLE);

                holder.textViewTeacherCommentTag.setText("Class teacher's comment");
                holder.textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewTeacherCommentTitle.setText(getTeacherCommentTitle());
                holder.textViewTeacherCommentTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherCommentTitle.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTeacherName.setText(getTeacherName());
                holder.textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherName.setTextColor(ContextCompat.getColor(holder.textViewTeacherName.getContext(),
                        ColorProvider.ColorPrimary("Teacher")));

                holder.textViewTeacherDescription.setText("Class teacher");
                holder.textViewTeacherDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTeacherDescription.setTextColor(ContextCompat.getColor(holder.textViewTeacherDescription.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewTeacherComment.setText(getTeacherCommentDescription());
                holder.textViewTeacherComment.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherComment.setTextColor(ContextCompat.getColor(holder.textViewTeacherComment.getContext(),
                        ColorProvider.ColorSecondaryText()));

                if (getTeacherHasImage() > 0) {
                    holder.circleImageViewPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutCircleImageViewPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutTextViewAbb.setVisibility(GONE);
                    holder.relativeLayoutInnerTextViewAbb.setVisibility(GONE);
                    holder.textViewAbb.setVisibility(GONE);

                    String imageLink = getTeacherImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.circleImageViewPic.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPic);
                        } else {
                            Glide.with(holder.circleImageViewPic.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPic);
                        }
                    } else {
                        Glide.with(holder.circleImageViewPic.getContext()).clear(
                                holder.circleImageViewPic.getRootView());
                        holder.circleImageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewPic.setBorderColor(ContextCompat.getColor(
                            holder.circleImageViewPic.getContext(), ColorProvider.ColorPrimary("Teacher")));
                    holder.circleImageViewPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPic.setVisibility(GONE);
                    holder.relativeLayoutCircleImageViewPic.setVisibility(GONE);

                    holder.relativeLayoutTextViewAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                    holder.textViewAbb.setVisibility(View.VISIBLE);

                    holder.textViewAbb.setText(getTeacherAbb());
                    holder.textViewAbb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewAbb.setTextColor(ContextCompat.getColor(holder.textViewAbb.getContext(), R.color.ColorWhite));
                    holder.textViewAbb.setBackground(ContextCompat.getDrawable(holder.textViewAbb.getContext(),
                            CircleProvider.ColorPrimary("Teacher")));
                    holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewAbb.getContext(),
                            CircleProvider.ColorDark("Teacher")));
                }
            } else {
                holder.linearLayoutMainTeacherComment.setVisibility(View.GONE);
            }


            if (getResultUploaded() > 0) {
                if (getOverall() > getStudentExpectedAverage()) {
                    holder.textViewChartFooter.setText(getStudentFirstName() + " has scored more than expected. Performance has been "
                            + getStudentEvaluationWords() + ".");
                } else {
                    holder.textViewChartFooter.setText(getStudentFirstName() + " has scored less than expected. Performance has been "
                            + getStudentEvaluationWords() + ".");
                }
                holder.textViewChartFooter.setVisibility(View.VISIBLE);
                holder.textViewChartFooter.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewChartFooter.setTextColor(ContextCompat.getColor(holder.textViewChartFooter.getContext(),
                        ColorProvider.ColorSecondaryText()));


                holder.relativeLayoutResultCharts.setVisibility(View.VISIBLE);

                holder.fitChartHighest.setMinValue(0f);
                holder.fitChartHighest.setMaxValue(100f);

                holder.fitChartAverage.setMinValue(0f);
                holder.fitChartAverage.setMaxValue(100f);

                holder.fitChartStudent.setMinValue(0f);
                holder.fitChartStudent.setMaxValue(100f);

                holder.fitChartExpected.setMinValue(0f);
                holder.fitChartExpected.setMaxValue(100f);

                holder.fitChartLowest.setMinValue(0f);
                holder.fitChartLowest.setMaxValue(100f);

                setValues(holder.fitChartHighest, holder.fitChartAverage,
                        holder.fitChartStudent, holder.fitChartExpected,
                        holder.fitChartLowest);

                holder.frameMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        setValues(childViewHolder.fitChartHighest, childViewHolder.fitChartAverage,
                                childViewHolder.fitChartStudent, childViewHolder.fitChartExpected,
                                childViewHolder.fitChartLowest);
                    }
                });

                holder.textViewHighest.setText("Highest - " + String.valueOf(getExamHighestScore()) + " %");
                holder.textViewHighest.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHighest.setTextColor(ContextCompat.getColor(holder.textViewHighest.getContext(),
                        R.color.colorHighestMarks));

                holder.textViewAverage.setText("Average - " + String.valueOf(getExamAverageScore()) + " %");
                holder.textViewAverage.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAverage.setTextColor(ContextCompat.getColor(holder.textViewAverage.getContext(),
                        R.color.colorAverageMarks));

                holder.textViewStudent.setText("Student - " + String.valueOf(getOverall()) + " %");
                holder.textViewStudent.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewStudent.setTextColor(ContextCompat.getColor(holder.textViewStudent.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.textViewExpected.setText("Expected - " + String.valueOf(getStudentExpectedAverage()) + " %");
                holder.textViewExpected.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewExpected.setTextColor(ContextCompat.getColor(holder.textViewStudent.getContext(),
                        ColorProvider.ColorPrimary("Teacher")));

                holder.textViewLowest.setText("Lowest - " + String.valueOf(getExamLowestScore()) + " %");
                holder.textViewLowest.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLowest.setTextColor(ContextCompat.getColor(holder.textViewLowest.getContext(),
                        R.color.colorLowestMarks));
            } else {
                holder.relativeLayoutResultCharts.setVisibility(GONE);
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(getExamResultsUploaded() > 0){
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewMainExamResultStudentActivity.class);
                    launchNewIntent.putExtra("activity_title", getStudentFirstName() + " " + getStudentLastName());
                    launchNewIntent.putExtra("exam_main_result_id", getExamMainResultId());
                    launchNewIntent.putExtra("can_edit", getCanEdit());
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    setSnackbar(getCoordinatorLayout(), getStudentFirstName() + "'s results have not been uploaded yet.", "info");
                }
            }
        });

        setAdapterPosition(holder.getAdapterPosition());

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if ((getStudentFirstName() + " " + getStudentLastName()).toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStudentName, getStudentFirstName() + " " + getStudentLastName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    private void setValues(FitChart fitChartHighest, FitChart fitChartAverage,
                           FitChart fitChartStudent, FitChart fitChartExpected,
                           FitChart fitChartLowest) {
        Collection<FitChartValue> valueA = new ArrayList<>();
        float highestPercentage = (float) getExamHighestScore();
        valueA.add(new FitChartValue(highestPercentage, ContextCompat.getColor(fitChartHighest.getContext(), R.color.colorHighestMarks)));
        fitChartHighest.setValues(valueA);

        Collection<FitChartValue> valueB = new ArrayList<>();
        float averagePercentage = (float) getExamAverageScore();
        valueB.add(new FitChartValue(averagePercentage, ContextCompat.getColor(fitChartAverage.getContext(), R.color.colorAverageMarks)));
        fitChartAverage.setValues(valueB);

        Collection<FitChartValue> valueC = new ArrayList<>();
        float studentPercentage = (float) getOverall();
        valueC.add(new FitChartValue(studentPercentage, ContextCompat.getColor(fitChartStudent.getContext(), ColorProvider.ColorPrimary(getStudentUserSubAccountType()))));
        fitChartStudent.setValues(valueC);

        Collection<FitChartValue> valueD = new ArrayList<>();
        float expectedPercentage = (float) getStudentExpectedAverage();
        valueD.add(new FitChartValue(expectedPercentage, ContextCompat.getColor(fitChartExpected.getContext(), ColorProvider.ColorPrimary("Teacher"))));
        fitChartExpected.setValues(valueD);

        Collection<FitChartValue> valueE = new ArrayList<>();
        float lowestPercentage = (float) getExamLowestScore();
        valueE.add(new FitChartValue(lowestPercentage, ContextCompat.getColor(fitChartLowest.getContext(), R.color.colorLowestMarks)));
        fitChartLowest.setValues(valueE);
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        name = getStudentFirstName() + " " + getStudentLastName();
        Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        return (name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "info_long":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_INDEFINITE)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;
        private TextView textViewStudentName, textViewStudentRank, textViewStudentMarks;

        private RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
        private CircleImageView circleImageViewLevel2Pic;
        private RelativeLayout relativeLayoutOuterTextViewLevel2Abb,
                relativeLayoutInnerTextViewLevel2Abb;
        private TextView textViewLevel2Abb;

        private TextView textViewLevel1Abb;

        private TextView textViewPassingMarks;
        private TextView textViewMaximumMarks;

        private TextView textViewResultIsFinal;

        private TextView textViewPaperLinkAttached;
        private TextView textViewTeacherHasCommented;

        private LinearLayout linearLayoutResultUploaded;
        private RelativeLayout relativeLayoutResultCharts;
        private TextView textViewResult;
        private FrameLayout frameMain;

        private FitChart fitChartLowest;
        private FitChart fitChartExpected;
        private FitChart fitChartStudent;
        private FitChart fitChartAverage;
        private FitChart fitChartHighest;

        private TextView textViewHighest;
        private TextView textViewAverage;
        private TextView textViewStudent;
        private TextView textViewExpected;
        private TextView textViewLowest;
        private TextView textViewChartFooter;

        private LinearLayout linearLayoutMainTeacherComment;
        private TextView textViewTeacherCommentTag;
        private TextView textViewTeacherCommentTitle;

        private LinearLayout linearLayoutTeacherComment;
        private RelativeLayout relativeLayoutCircleMain;
        private RelativeLayout relativeLayoutCircleSubMain;
        private RelativeLayout relativeLayoutCircleImageViewPic;

        private CircleImageView circleImageViewPic;
        private RelativeLayout relativeLayoutTextViewAbb;
        private RelativeLayout relativeLayoutInnerTextViewAbb;
        private TextView textViewAbb;
        private TextView textViewTeacherName;
        private TextView textViewTeacherDescription;
        private TextView textViewTeacherComment;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewStudentName = view.findViewById(R.id.text_view_student_name);
            this.textViewStudentRank = view.findViewById(R.id.text_view_title_student_rank);
            this.textViewStudentMarks = view.findViewById(R.id.text_view_title_student_marks);

            this.relativeLayoutLevel2PicMain = view.findViewById(R.id.relative_layout_level_2_pic_main);
            this.relativeLayoutLevel2Pic = view.findViewById(R.id.relative_layout_level_2_pic);
            this.circleImageViewLevel2Pic = view.findViewById(R.id.circle_image_view_level_2_pic);
            this.relativeLayoutOuterTextViewLevel2Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
            this.relativeLayoutInnerTextViewLevel2Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
            this.textViewLevel2Abb = view.findViewById(R.id.text_view_level_2_abb);

            this.textViewLevel1Abb = view.findViewById(R.id.text_view_level_1_abb);

            this.textViewPassingMarks = view.findViewById(R.id.text_view_passing_marks);
            this.textViewMaximumMarks = view.findViewById(R.id.text_view_maximum_marks);

            this.textViewResultIsFinal = view.findViewById(R.id.text_view_result_is_final);

            this.textViewPaperLinkAttached = view.findViewById(R.id.text_view_paper_link_attached);
            this.textViewTeacherHasCommented = view.findViewById(R.id.text_view_teacher_has_commented);


            this.linearLayoutResultUploaded = view.findViewById(R.id.linear_layout_result_uploaded);

            this.relativeLayoutResultCharts = view.findViewById(R.id.relative_layout_result_charts);
            this.textViewResult = view.findViewById(R.id.text_view_result);
            this.frameMain = view.findViewById(R.id.frame_main);

            this.fitChartHighest = view.findViewById(R.id.chart_first);
            this.fitChartAverage = view.findViewById(R.id.chart_average);
            this.fitChartStudent = view.findViewById(R.id.chart_student);
            this.fitChartExpected = view.findViewById(R.id.chart_expected);
            this.fitChartLowest = view.findViewById(R.id.chart_lowest);

            this.textViewHighest = view.findViewById(R.id.text_view_highest);
            this.textViewAverage = view.findViewById(R.id.text_view_average);
            this.textViewStudent = view.findViewById(R.id.text_view_student);
            this.textViewExpected = view.findViewById(R.id.text_view_expected);
            this.textViewLowest = view.findViewById(R.id.text_view_lowest);

            this.textViewChartFooter = view.findViewById(R.id.text_view_chart_footer);

            this.linearLayoutMainTeacherComment = view.findViewById(R.id.linear_layout_main_teacher_comment);
            this.textViewTeacherCommentTag = view.findViewById(R.id.text_view_teachers_comment_tag);
            this.textViewTeacherCommentTitle = view.findViewById(R.id.text_view_teachers_comment_title);

            this.linearLayoutTeacherComment = view.findViewById(R.id.linear_layout_teacher_comment);
            this.relativeLayoutCircleMain = view.findViewById(R.id.relative_layout_circle_main);
            this.relativeLayoutCircleSubMain = view.findViewById(R.id.relative_layout_circle_sub_main);
            this.relativeLayoutCircleImageViewPic = view.findViewById(R.id.relative_layout_circle_image_view_pic);
            this.circleImageViewPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutTextViewAbb = view.findViewById(R.id.relative_layout_text_view_abb);
            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewAbb = view.findViewById(R.id.text_view_abb);
            this.textViewTeacherName = view.findViewById(R.id.text_view_teacher_name);
            this.textViewTeacherDescription = view.findViewById(R.id.text_view_teacher_description);
            this.textViewTeacherComment = view.findViewById(R.id.text_view_teacher_comment);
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
        return "ResultMainExamStudentsListSubItem[" + super.toString() + "]";
    }

}