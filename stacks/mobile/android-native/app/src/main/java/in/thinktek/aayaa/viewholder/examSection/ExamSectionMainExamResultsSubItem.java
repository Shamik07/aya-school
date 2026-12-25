package in.thinktek.aayaa.viewholder.examSection;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import in.thinktek.aayaa.ui.activity.list.examSection.ExamMainResultListOfStudentsActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionMainExamResultsSubItem extends ExamSectionMainExamResultsAbstractModelItem<ExamSectionMainExamResultsSubItem.ChildViewHolder>
        implements ISectionable<ExamSectionMainExamResultsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {
    public static final String TAG = ExamSectionMainExamResultsSubItem.class.getSimpleName();

    private IHeader header;

    public ExamSectionMainExamResultsSubItem(String id) {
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
        return R.layout.list_item_exam_section_main_exam_results;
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

            holder.textViewResultTitle.setText(getExamTitle());
            holder.textViewResultTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewResultTitle.setTextColor(ContextCompat.getColor(holder.textViewResultTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewDivision.setText(getDivisionName());
            holder.textViewDivision.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (getExamHasImage() > 0) {
                holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.GONE);
                holder.textViewLevel2Abb.setVisibility(View.GONE);

                String imageLink = getExamImageLink();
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
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLevel2Pic.setVisibility(View.GONE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                holder.textViewLevel2Abb.setText(getExamAbb());
                holder.textViewLevel2Abb.setTypeface(mTypefaceHeading);
                holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                holder.textViewLevel1Abb.setVisibility(View.GONE);
            } else {
                holder.textViewLevel1Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel1Abb.setText(getDivisionAbb());
                holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(),
                        R.color.ColorWhite));
                holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                        R.drawable.circle_attendance_present));
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                holder.textViewTeacher.setVisibility(View.GONE);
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

                    holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel3Pic.getContext(),
                            ColorProvider.ColorPrimary("SchoolAdmin")));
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
                    holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel3Abb.getContext(),
                            CircleProvider.ColorPrimary("SchoolAdmin")));
                    holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorDark("SchoolAdmin")));
                }
            } else {
                if (getHasClassTeacher() > 0) {
                    holder.textViewTeacher.setVisibility(View.VISIBLE);
                    holder.textViewTeacher.setText("Class teacher - " + getTeacherName());
                    holder.textViewTeacher.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewTeacher.setTextColor(ContextCompat.getColor(holder.textViewTeacher.getContext(),
                            ColorProvider.ColorSecondaryText()));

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
                            holder.circleImageViewLevel3Pic.setImageResource(
                                    R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(
                                holder.circleImageViewLevel3Pic.getContext(),
                                ColorProvider.ColorPrimary("Teacher")));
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
                                holder.textViewLevel3Abb.getContext(),
                                CircleProvider.ColorPrimary("Teacher")));
                        holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(
                                ContextCompat.getDrawable(holder.itemView.getContext(),
                                CircleProvider.ColorDark("Teacher")));
                    }
                } else {
                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);

                    holder.textViewTeacher.setVisibility(View.GONE);
                }
            }

            holder.textViewNumberOfStudents.setText("Students - " + getNumberOfStudents());
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudents.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewExamDate.setText("Date - " + getExamStartDate());
            holder.textViewExamDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExamDate.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewChecked.setText("Checked - " + getNumberOfChecked() + "/" + getNumberOfStudents());
            holder.textViewChecked.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChecked.setTextColor(ContextCompat.getColor(holder.textViewChecked.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewCommented.setText("Commented - " + getNumberOfCommented() + "/" + getNumberOfStudents());
            holder.textViewCommented.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCommented.setTextColor(ContextCompat.getColor(holder.textViewCommented.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getResultState() == 0) {
                holder.relativeLayoutResultCharts.setVisibility(View.VISIBLE);
                holder.linearLayoutResultToppers.setVisibility(View.VISIBLE);

                holder.fitChartFirst.setMinValue(0f);
                holder.fitChartFirst.setMaxValue(100f);

                holder.fitChartSecond.setMinValue(0f);
                holder.fitChartSecond.setMaxValue(100f);

                holder.fitChartThird.setMinValue(0f);
                holder.fitChartThird.setMaxValue(100f);

                holder.fitChartAverage.setMinValue(0f);
                holder.fitChartAverage.setMaxValue(100f);

                setValues(holder.fitChartFirst, holder.fitChartSecond,
                        holder.fitChartThird, holder.fitChartAverage);

                holder.frameMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "frameMain reached");
                        setValues(childViewHolder.fitChartFirst, childViewHolder.fitChartSecond,
                                childViewHolder.fitChartThird, childViewHolder.fitChartAverage);
                    }
                });

                holder.textViewFirst.setText(getFirstRankerFirstName() + " - " + String.valueOf(getFirstRankerPercentage()) + " %");
                holder.textViewFirst.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewFirst.setTextColor(ContextCompat.getColor(holder.textViewFirst.getContext(),
                        R.color.colorHighestMarks));

                holder.textViewSecond.setText(getFirstRankerFirstName() + " - " + String.valueOf(getSecondRankerPercentage()) + " %");
                holder.textViewSecond.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSecond.setTextColor(ContextCompat.getColor(holder.textViewSecond.getContext(),
                        R.color.colorAverageMarks));

                holder.textViewThird.setText(getFirstRankerFirstName() + " - " + String.valueOf(getThirdRankerPercentage()) + " %");
                holder.textViewThird.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewThird.setTextColor(ContextCompat.getColor(holder.textViewThird.getContext(),
                        R.color.StudentMaleColorPrimary));

                holder.textViewAverage.setText("Average - " + String.valueOf(getAverageRankerPercentage()) + " %");
                holder.textViewAverage.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAverage.setTextColor(ContextCompat.getColor(holder.textViewAverage.getContext(),
                        R.color.colorLowestMarks));

                holder.textViewFirstName.setText("1st - " + getFirstRankerFirstName() + " " + getFirstRankerLastName());
                holder.textViewFirstName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewFirstName.setTextColor(ContextCompat.getColor(holder.textViewFirstName.getContext(),
                        R.color.colorHighestMarks));

                holder.textViewSecondName.setText("2nd - " + getSecondRankerFirstName() + " " + getSecondRankerLastName());
                holder.textViewSecondName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSecondName.setTextColor(ContextCompat.getColor(holder.textViewSecondName.getContext(),
                        R.color.colorAverageMarks));

                holder.textViewThirdName.setText("3rd - " + getThirdRankerFirstName() + " " + getThirdRankerLastName());
                holder.textViewThirdName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewThirdName.setTextColor(ContextCompat.getColor(holder.textViewThirdName.getContext(),
                        R.color.StudentMaleColorPrimary));

                holder.textViewAverageName.setText("Average");
                holder.textViewAverageName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAverageName.setTextColor(ContextCompat.getColor(holder.textViewAverageName.getContext(),
                        R.color.colorLowestMarks));

            } else {
                holder.relativeLayoutResultCharts.setVisibility(View.GONE);
                holder.linearLayoutResultToppers.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), ExamMainResultListOfStudentsActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getExamTitle());
                launchNewIntent.putExtra("exam_main_id", getExamMainId());
                launchNewIntent.putExtra("result_uploaded", getResultState());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getExamTitle() != null && getExamTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewResultTitle, getExamTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void setValues(FitChart fitChartFirst, FitChart fitChartSecond,
                           FitChart fitChartThird, FitChart fitChartAverage) {
        Collection<FitChartValue> valueA = new ArrayList<>();
        float firstRankerPercentage = getFirstRankerPercentage();
        valueA.add(new FitChartValue(firstRankerPercentage,
                ContextCompat.getColor(fitChartFirst.getContext(), R.color.colorHighestMarks)));
        fitChartFirst.setValues(valueA);

        Collection<FitChartValue> valueB = new ArrayList<>();
        float secondRankerPercentage = getSecondRankerPercentage();
        valueB.add(new FitChartValue(secondRankerPercentage,
                ContextCompat.getColor(fitChartSecond.getContext(), R.color.colorAverageMarks)));
        fitChartSecond.setValues(valueB);

        Collection<FitChartValue> valueC = new ArrayList<>();
        float thirdRankerPercentage = getThirdRankerPercentage();
        valueC.add(new FitChartValue(thirdRankerPercentage,
                ContextCompat.getColor(fitChartThird.getContext(), R.color.StudentMaleColorPrimary)));
        fitChartThird.setValues(valueC);

        Collection<FitChartValue> valueD = new ArrayList<>();
        float averageRankerPercentage = getAverageRankerPercentage();
        valueD.add(new FitChartValue(averageRankerPercentage,
                ContextCompat.getColor(fitChartAverage.getContext(), R.color.colorLowestMarks)));
        fitChartAverage.setValues(valueD);
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getExamTitle() != null) {
            name = getExamTitle();
            Log.v(TAG, "filter called! " + getExamTitle().toLowerCase().trim().contains(constraint));
        }
        return (getExamTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;
        private TextView textViewResultTitle, textViewDivision;

        private RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
        private CircleImageView circleImageViewLevel2Pic;
        private RelativeLayout relativeLayoutOuterTextViewLevel2Abb, relativeLayoutInnerTextViewLevel2Abb;
        private TextView textViewLevel2Abb;

        private TextView textViewLevel1Abb;
        private RelativeLayout relativeLayoutLevel3ImageMain, relativeLayoutLevel3Pic;
        private CircleImageView circleImageViewLevel3Pic;
        private RelativeLayout relativeLayoutOuterTextViewLevel3Abb, relativeLayoutInnerTextViewLevel3Abb;
        private TextView textViewLevel3Abb;

        private TextView textViewNumberOfStudents;
        private TextView textViewExamDate;

        private TextView textViewChecked;
        private TextView textViewCommented;

        private TextView textViewTeacher;

        private RelativeLayout relativeLayoutResultCharts;
        private FrameLayout frameMain;

        private FitChart fitChartAverage;
        private FitChart fitChartThird;
        private FitChart fitChartSecond;
        private FitChart fitChartFirst;

        private TextView textViewFirst;
        private TextView textViewSecond;
        private TextView textViewThird;
        private TextView textViewAverage;

        private LinearLayout linearLayoutResultToppers;
        private TextView textViewFirstName;
        private TextView textViewSecondName;
        private TextView textViewThirdName;
        private TextView textViewAverageName;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewResultTitle = view.findViewById(R.id.text_view_result_title);
            this.textViewDivision = view.findViewById(R.id.text_view_division_name);

            this.relativeLayoutLevel2PicMain = view.findViewById(R.id.relative_layout_level_2_pic_main);
            this.relativeLayoutLevel2Pic = view.findViewById(R.id.relative_layout_level_2_pic);
            this.circleImageViewLevel2Pic = view.findViewById(R.id.circle_image_view_level_2_pic);
            this.relativeLayoutOuterTextViewLevel2Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
            this.relativeLayoutInnerTextViewLevel2Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
            this.textViewLevel2Abb = view.findViewById(R.id.text_view_level_2_abb);

            this.textViewLevel1Abb = view.findViewById(R.id.text_view_level_1_abb);
            this.relativeLayoutLevel3ImageMain = view.findViewById(R.id.relative_layout_level_3_image_main);
            this.relativeLayoutLevel3Pic = view.findViewById(R.id.relative_layout_image_view_level_3_pic);
            this.circleImageViewLevel3Pic = view.findViewById(R.id.circle_image_view_level_3_pic);

            this.relativeLayoutOuterTextViewLevel3Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_3_abb);
            this.relativeLayoutInnerTextViewLevel3Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_3_abb);
            this.textViewLevel3Abb = view.findViewById(R.id.text_view_level_3_abb);

            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);
            this.textViewExamDate = view.findViewById(R.id.text_view_exam_date);

            this.textViewChecked = view.findViewById(R.id.text_view_checked);
            this.textViewCommented = view.findViewById(R.id.text_view_commented);

            this.textViewTeacher = view.findViewById(R.id.text_view_teacher);

            this.relativeLayoutResultCharts = view.findViewById(R.id.relative_layout_result_charts);
            this.frameMain = view.findViewById(R.id.frame_main);

            this.fitChartAverage = view.findViewById(R.id.chart_average);
            this.fitChartThird = view.findViewById(R.id.chart_third);
            this.fitChartSecond = view.findViewById(R.id.chart_second);
            this.fitChartFirst = view.findViewById(R.id.chart_first);

            this.textViewFirst = view.findViewById(R.id.text_view_first);
            this.textViewSecond = view.findViewById(R.id.text_view_second);
            this.textViewThird = view.findViewById(R.id.text_view_third);
            this.textViewAverage = view.findViewById(R.id.text_view_average);

            this.linearLayoutResultToppers = view.findViewById(R.id.linear_layout_result_toppers);
            this.textViewFirstName = view.findViewById(R.id.text_view_first_name);
            this.textViewSecondName = view.findViewById(R.id.text_view_second_name);
            this.textViewThirdName = view.findViewById(R.id.text_view_third_name);
            this.textViewAverageName = view.findViewById(R.id.text_view_average_name);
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
        return "ExamSectionMainExamResultsSubItem[" + super.toString() + "]";
    }

}