package in.thinktek.aayaa.viewholder.finance;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.finances.SalaryModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.finances.CreateEditViewSalaryActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SalaryListSimpleItem extends SalaryListAbstractModelItem<SalaryListSimpleItem.ParentViewHolder>
        implements IFlexible<SalaryListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SalaryListSimpleItem.class.getSimpleName();

    public SalaryListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_salary_list;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSalaryListSalaryTitle, getUserName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getIsCreator() > 0) {
                holder.linearLayoutMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Gson gson = new Gson();
                        SalaryModel salaryModel = getSalaryModel();
                        String myJson = gson.toJson(salaryModel);
                        if (getType().equalsIgnoreCase("employee") ||
                                getType().equalsIgnoreCase("my")) {
                            if (getIsTemplate() > 0) {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSalaryActivity.class);
                                launchNewIntent.putExtra("salary_id", getSalaryId());
                                launchNewIntent.putExtra("salary_model", myJson);
                                launchNewIntent.putExtra("show_employee", 0);
                                launchNewIntent.putExtra("activity_title", "Salary package of employee");
                                view.getContext().startActivity(launchNewIntent);
                            }else{
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSalaryActivity.class);
                                launchNewIntent.putExtra("salary_id", getSalaryId());
                                launchNewIntent.putExtra("salary_model", myJson);
                                launchNewIntent.putExtra("show_employee", 1);
                                launchNewIntent.putExtra("activity_title", "Salary of "+getUserName());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        }else{
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSalaryActivity.class);
                            launchNewIntent.putExtra("salary_id", getSalaryId());
                            launchNewIntent.putExtra("salary_model", myJson);
                            launchNewIntent.putExtra("show_employee", 1);
                            launchNewIntent.putExtra("activity_title", "Salary of "+getUserName());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    }
                });
            }

            holder.linearLayoutMain.setVisibility(View.VISIBLE);
            if (getType().equalsIgnoreCase("employee") ||
                    getType().equalsIgnoreCase("my")) {
                holder.textViewJobTitle.setVisibility(View.GONE);
                if (getIsTemplate() > 0) {
                    holder.textViewUserName.setText("Package");
                } else {
                    holder.textViewUserName.setText(getUserName());
                }

                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewUserName.setText(getUserName());
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(getUserSubAccountType())));

                holder.textViewJobTitle.setText(getJobTitle());
                holder.textViewJobTitle.setVisibility(View.VISIBLE);
            }

            holder.textViewUserName.setTypeface(mTypefaceHeading);

            holder.textViewJobTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewJobTitle.setTextColor(ContextCompat.getColor(holder.textViewJobTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsTemplate() > 0) {
                holder.linearLayoutReleased.setVisibility(View.GONE);
            } else {
                if (getType().equalsIgnoreCase("month")) {
                    holder.linearLayoutReleased.setVisibility(View.GONE);
                } else {
                    holder.linearLayoutReleased.setVisibility(View.VISIBLE);
                    holder.textViewReleased.setText("Released");
                    holder.textViewReleased.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewReleased.setTextColor(
                            ContextCompat.getColor(holder.textViewReleased.getContext(),
                                    ColorProvider.ColorSecondaryText()));

                    if (getUserHasImage() > 0) {
                        holder.imageViewSalaryReleased.setVisibility(View.VISIBLE);
                        holder.imageViewSalaryReleased.setImageDrawable(ContextCompat.getDrawable(holder.imageViewSalaryReleased.getContext(),
                                R.drawable.ic_request_approved_24dp));
                    } else {
                        holder.imageViewSalaryReleased.setVisibility(View.VISIBLE);
                        holder.imageViewSalaryReleased.setImageDrawable(ContextCompat.getDrawable(holder.imageViewSalaryReleased.getContext(),
                                R.drawable.ic_request_denied_24dp));
                    }
                }
            }

            if (getType().equalsIgnoreCase("employee") ||
                    getType().equalsIgnoreCase("my")) {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);
            }else{
                if (getUserHasImage() > 0) {
                    holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                    holder.textViewUserAbb.setVisibility(View.GONE);

                    String imageLink = getUserImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewUserPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewUserPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                                holder.circleImageViewUserPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getUserSubAccountType())));
                    holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewUserPic.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewUserAbb.setVisibility(View.VISIBLE);

                    holder.textViewUserAbb.setText(getUserAbb());
                    holder.textViewUserAbb.setTypeface(mTypefaceHeading);

                    holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                    holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                            holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                }
            }

            final ParentViewHolder parentViewHolder = holder;

            NumberFormat indiaFormat = NumberFormat.getCurrencyInstance(new Locale("en", "in"));

            double total = getEarnings() - getDeductions();
            holder.textViewSalaryListSalaryTitle.setText("Total - " + indiaFormat.format(total).replaceAll("\\.00", "") + " ₹");
            holder.textViewSalaryListSalaryTitle.setTypeface(mTypefaceHeading);

            holder.relativeLayoutSalaryListSalaryTitleContainer.setBackgroundColor(ContextCompat.getColor(
                    holder.relativeLayoutSalaryListSalaryTitleContainer.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.chartDialEarnings.setMinValue(0f);
            holder.chartDialEarnings.setMaxValue(100f);
            holder.chartDialDeductions.setMinValue(0f);
            holder.chartDialDeductions.setMaxValue(100f);

            holder.textViewSalaryListSalaryEarningsTitle.setText("Earnings");
            holder.textViewSalaryListSalaryEarningsTitle.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.textViewSalaryListSalaryDeductionsTitle.setText("Deductions");
            holder.textViewSalaryListSalaryDeductionsTitle.setTypeface(AppConstants.mTypefaceSubHeading);


            holder.textViewSalaryListSalaryEarningsAmount.setText(indiaFormat.format(getEarnings()).replaceAll("\\.00", "") + " ₹");
            holder.textViewSalaryListSalaryEarningsAmount.setTypeface(mTypefaceHeading);

            holder.textViewSalaryListSalaryDeductionsAmount.setText(indiaFormat.format(getDeductions()).replaceAll("\\.00", "") + " ₹");
            holder.textViewSalaryListSalaryDeductionsAmount.setTypeface(mTypefaceHeading);

            switch (getNumberOfEarningsComponent()) {
                case 0: {
                    // Do Nothing
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 1: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);

                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);

                    Log.d(TAG, "Salary List Number of earning is one");
                }
                break;

                case 2: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 3: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 4: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 5: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFive.setText(getEarningsTitleFive());
                    holder.textViewSalaryListEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFive.setText(indiaFormat.format(getEarningsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer5 = ((float) getEarningsAmountFive() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 6: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFive.setText(getEarningsTitleFive());
                    holder.textViewSalaryListEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFive.setText(indiaFormat.format(getEarningsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSix.setText(getEarningsTitleSix());
                    holder.textViewSalaryListEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSix.setText(indiaFormat.format(getEarningsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer5 = ((float) getEarningsAmountFive() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer6 = ((float) getEarningsAmountSix() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 7: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFive.setText(getEarningsTitleFive());
                    holder.textViewSalaryListEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFive.setText(indiaFormat.format(getEarningsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSix.setText(getEarningsTitleSix());
                    holder.textViewSalaryListEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSix.setText(indiaFormat.format(getEarningsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSeven.setText(getEarningsTitleSeven());
                    holder.textViewSalaryListEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSeven.setText(indiaFormat.format(getEarningsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer5 = ((float) getEarningsAmountFive() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer6 = ((float) getEarningsAmountSix() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer7 = ((float) getEarningsAmountSeven() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 8: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFive.setText(getEarningsTitleFive());
                    holder.textViewSalaryListEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFive.setText(indiaFormat.format(getEarningsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSix.setText(getEarningsTitleSix());
                    holder.textViewSalaryListEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSix.setText(indiaFormat.format(getEarningsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSeven.setText(getEarningsTitleSeven());
                    holder.textViewSalaryListEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSeven.setText(indiaFormat.format(getEarningsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleEight.setText(getEarningsTitleEight());
                    holder.textViewSalaryListEarningsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountEight.setText(indiaFormat.format(getEarningsAmountEight()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    Log.d(TAG, "Salary List Number of earning is eight");

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer5 = ((float) getEarningsAmountFive() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer6 = ((float) getEarningsAmountSix() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer7 = ((float) getEarningsAmountSeven() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer8 = ((float) getEarningsAmountEight() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent8)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 9: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFive.setText(getEarningsTitleFive());
                    holder.textViewSalaryListEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFive.setText(indiaFormat.format(getEarningsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSix.setText(getEarningsTitleSix());
                    holder.textViewSalaryListEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSix.setText(indiaFormat.format(getEarningsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSeven.setText(getEarningsTitleSeven());
                    holder.textViewSalaryListEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSeven.setText(indiaFormat.format(getEarningsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleEight.setText(getEarningsTitleEight());
                    holder.textViewSalaryListEarningsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountEight.setText(indiaFormat.format(getEarningsAmountEight()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleNine.setText(getEarningsTitleNine());
                    holder.textViewSalaryListEarningsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountNine.setText(indiaFormat.format(getEarningsAmountNine()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer5 = ((float) getEarningsAmountFive() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer6 = ((float) getEarningsAmountSix() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer7 = ((float) getEarningsAmountSeven() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer8 = ((float) getEarningsAmountEight() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer9 = ((float) getEarningsAmountNine() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent9)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 10: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleOne.setText(getEarningsTitleOne());
                    holder.textViewSalaryListEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountOne.setText(indiaFormat.format(getEarningsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTwo.setText(getEarningsTitleTwo());
                    holder.textViewSalaryListEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTwo.setText(indiaFormat.format(getEarningsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleThree.setText(getEarningsTitleThree());
                    holder.textViewSalaryListEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountThree.setText(indiaFormat.format(getEarningsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFour.setText(getEarningsTitleFour());
                    holder.textViewSalaryListEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFour.setText(indiaFormat.format(getEarningsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleFive.setText(getEarningsTitleFive());
                    holder.textViewSalaryListEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountFive.setText(indiaFormat.format(getEarningsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSix.setText(getEarningsTitleSix());
                    holder.textViewSalaryListEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSix.setText(indiaFormat.format(getEarningsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleSeven.setText(getEarningsTitleSeven());
                    holder.textViewSalaryListEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountSeven.setText(indiaFormat.format(getEarningsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleEight.setText(getEarningsTitleEight());
                    holder.textViewSalaryListEarningsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountEight.setText(indiaFormat.format(getEarningsAmountEight()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleNine.setText(getEarningsTitleNine());
                    holder.textViewSalaryListEarningsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountNine.setText(indiaFormat.format(getEarningsAmountNine()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListEarningsTitleTen.setText(getEarningsTitleTen());
                    holder.textViewSalaryListEarningsTitleTen.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListEarningsAmountTen.setText(indiaFormat.format(getEarningsAmountTen()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListEarningsAmountTen.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getEarningsAmountOne() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer2 = ((float) getEarningsAmountTwo() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer3 = ((float) getEarningsAmountThree() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer4 = ((float) getEarningsAmountFour() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer5 = ((float) getEarningsAmountFive() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer6 = ((float) getEarningsAmountSix() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer7 = ((float) getEarningsAmountSeven() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer8 = ((float) getEarningsAmountEight() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer9 = ((float) getEarningsAmountNine() * 100) / (float) getEarnings();
                            float earningsComponentAmountPer10 = ((float) getEarningsAmountTen() * 100) / (float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent9)));
                            values.add(new FitChartValue(earningsComponentAmountPer10, ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent10)));
                            parentViewHolder.chartDialEarnings.setValues(values);
                        }
                    });
                }
                break;

                default: {
                    holder.linearLayoutSalaryListEarningsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListEarningsComponent10.setVisibility(View.GONE);
                }
                break;
            }

            switch (getNumberOfDeductionsComponent()) {
                case 0: {
                    // Do Nothing
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 1: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);

                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 2: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 3: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 4: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 5: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFive.setText(getDeductionsTitleFive());
                    holder.textViewSalaryListDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFive.setText(indiaFormat.format(getDeductionsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer5 = ((float) getDeductionsAmountFive() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 6: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFive.setText(getDeductionsTitleFive());
                    holder.textViewSalaryListDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFive.setText(indiaFormat.format(getDeductionsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSix.setText(getDeductionsTitleSix());
                    holder.textViewSalaryListDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSix.setText(indiaFormat.format(getDeductionsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer5 = ((float) getDeductionsAmountFive() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer6 = ((float) getDeductionsAmountSix() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 7: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFive.setText(getDeductionsTitleFive());
                    holder.textViewSalaryListDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFive.setText(indiaFormat.format(getDeductionsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSix.setText(getDeductionsTitleSix());
                    holder.textViewSalaryListDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSix.setText(indiaFormat.format(getDeductionsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSeven.setText(getDeductionsTitleSeven());
                    holder.textViewSalaryListDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSeven.setText(indiaFormat.format(getDeductionsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer5 = ((float) getDeductionsAmountFive() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer6 = ((float) getDeductionsAmountSix() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer7 = ((float) getDeductionsAmountSeven() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 8: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFive.setText(getDeductionsTitleFive());
                    holder.textViewSalaryListDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFive.setText(indiaFormat.format(getDeductionsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSix.setText(getDeductionsTitleSix());
                    holder.textViewSalaryListDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSix.setText(indiaFormat.format(getDeductionsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSeven.setText(getDeductionsTitleSeven());
                    holder.textViewSalaryListDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSeven.setText(indiaFormat.format(getDeductionsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleEight.setText(getDeductionsTitleEight());
                    holder.textViewSalaryListDeductionsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountEight.setText(indiaFormat.format(getDeductionsAmountEight()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer5 = ((float) getDeductionsAmountFive() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer6 = ((float) getDeductionsAmountSix() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer7 = ((float) getDeductionsAmountSeven() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer8 = ((float) getDeductionsAmountEight() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent8)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 9: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFive.setText(getDeductionsTitleFive());
                    holder.textViewSalaryListDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFive.setText(indiaFormat.format(getDeductionsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSix.setText(getDeductionsTitleSix());
                    holder.textViewSalaryListDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSix.setText(indiaFormat.format(getDeductionsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSeven.setText(getDeductionsTitleSeven());
                    holder.textViewSalaryListDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSeven.setText(indiaFormat.format(getDeductionsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleEight.setText(getDeductionsTitleEight());
                    holder.textViewSalaryListDeductionsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountEight.setText(indiaFormat.format(getDeductionsAmountEight()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleNine.setText(getDeductionsTitleNine());
                    holder.textViewSalaryListDeductionsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountNine.setText(indiaFormat.format(getDeductionsAmountNine()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer5 = ((float) getDeductionsAmountFive() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer6 = ((float) getDeductionsAmountSix() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer7 = ((float) getDeductionsAmountSeven() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer8 = ((float) getDeductionsAmountEight() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer9 = ((float) getDeductionsAmountNine() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent9)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 10: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleOne.setText(getDeductionsTitleOne());
                    holder.textViewSalaryListDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountOne.setText(indiaFormat.format(getDeductionsAmountOne()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTwo.setText(getDeductionsTitleTwo());
                    holder.textViewSalaryListDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTwo.setText(indiaFormat.format(getDeductionsAmountTwo()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleThree.setText(getDeductionsTitleThree());
                    holder.textViewSalaryListDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountThree.setText(indiaFormat.format(getDeductionsAmountThree()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFour.setText(getDeductionsTitleFour());
                    holder.textViewSalaryListDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFour.setText(indiaFormat.format(getDeductionsAmountFour()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleFive.setText(getDeductionsTitleFive());
                    holder.textViewSalaryListDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountFive.setText(indiaFormat.format(getDeductionsAmountFive()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSix.setText(getDeductionsTitleSix());
                    holder.textViewSalaryListDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSix.setText(indiaFormat.format(getDeductionsAmountSix()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleSeven.setText(getDeductionsTitleSeven());
                    holder.textViewSalaryListDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountSeven.setText(indiaFormat.format(getDeductionsAmountSeven()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleEight.setText(getDeductionsTitleEight());
                    holder.textViewSalaryListDeductionsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountEight.setText(indiaFormat.format(getDeductionsAmountEight()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleNine.setText(getDeductionsTitleNine());
                    holder.textViewSalaryListDeductionsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountNine.setText(indiaFormat.format(getDeductionsAmountNine()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.VISIBLE);
                    holder.textViewSalaryListDeductionsTitleTen.setText(getDeductionsTitleTen());
                    holder.textViewSalaryListDeductionsTitleTen.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewSalaryListDeductionsAmountTen.setText(indiaFormat.format(getDeductionsAmountTen()).replaceAll("\\.00", "") + " ₹");
                    holder.textViewSalaryListDeductionsAmountTen.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float) getDeductionsAmountOne() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer2 = ((float) getDeductionsAmountTwo() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer3 = ((float) getDeductionsAmountThree() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer4 = ((float) getDeductionsAmountFour() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer5 = ((float) getDeductionsAmountFive() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer6 = ((float) getDeductionsAmountSix() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer7 = ((float) getDeductionsAmountSeven() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer8 = ((float) getDeductionsAmountEight() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer9 = ((float) getDeductionsAmountNine() * 100) / (float) getDeductions();
                            float earningsComponentAmountPer10 = ((float) getDeductionsAmountTen() * 100) / (float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent9)));
                            values.add(new FitChartValue(earningsComponentAmountPer10, ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent10)));
                            parentViewHolder.chartDialDeductions.setValues(values);
                        }
                    });
                }
                break;

                default: {
                    holder.linearLayoutSalaryListDeductionsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutSalaryListDeductionsComponent10.setVisibility(View.GONE);
                }
                break;
            }
        }

        setSalaryListAdapterPosition(holder.getAdapterPosition());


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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private RelativeLayout relativeLayoutSalaryListSalaryTitleContainer;
        private TextView textViewSalaryListSalaryTitle, textViewSalaryListSalaryEarningsAmount, textViewSalaryListSalaryDeductionsAmount,
                textViewSalaryListSalaryEarningsTitle, textViewSalaryListSalaryDeductionsTitle;
        private LinearLayout linearLayoutSalaryEarningsRow, linearLayoutSalaryDeductionsRow;
        private CardView cardViewRootLayout;
        public Context mContext;
        private FitChart chartDialEarnings, chartDialDeductions;

        private LinearLayout linearLayoutSalaryListEarningsComponent1, linearLayoutSalaryListEarningsComponent2, linearLayoutSalaryListEarningsComponent3,
                linearLayoutSalaryListEarningsComponent4, linearLayoutSalaryListEarningsComponent5, linearLayoutSalaryListEarningsComponent6,
                linearLayoutSalaryListEarningsComponent7, linearLayoutSalaryListEarningsComponent8, linearLayoutSalaryListEarningsComponent9,
                linearLayoutSalaryListEarningsComponent10;

        private LinearLayout linearLayoutSalaryListDeductionsComponent1, linearLayoutSalaryListDeductionsComponent2, linearLayoutSalaryListDeductionsComponent3,
                linearLayoutSalaryListDeductionsComponent4, linearLayoutSalaryListDeductionsComponent5, linearLayoutSalaryListDeductionsComponent6,
                linearLayoutSalaryListDeductionsComponent7, linearLayoutSalaryListDeductionsComponent8, linearLayoutSalaryListDeductionsComponent9,
                linearLayoutSalaryListDeductionsComponent10;

        private TextView textViewSalaryListEarningsTitleOne, textViewSalaryListEarningsTitleTwo, textViewSalaryListEarningsTitleThree,
                textViewSalaryListEarningsTitleFour, textViewSalaryListEarningsTitleFive, textViewSalaryListEarningsTitleSix,
                textViewSalaryListEarningsTitleSeven, textViewSalaryListEarningsTitleEight, textViewSalaryListEarningsTitleNine,
                textViewSalaryListEarningsTitleTen;

        private TextView textViewSalaryListDeductionsTitleOne, textViewSalaryListDeductionsTitleTwo, textViewSalaryListDeductionsTitleThree,
                textViewSalaryListDeductionsTitleFour, textViewSalaryListDeductionsTitleFive, textViewSalaryListDeductionsTitleSix,
                textViewSalaryListDeductionsTitleSeven, textViewSalaryListDeductionsTitleEight, textViewSalaryListDeductionsTitleNine,
                textViewSalaryListDeductionsTitleTen;

        private TextView textViewSalaryListEarningsAmountOne, textViewSalaryListEarningsAmountTwo, textViewSalaryListEarningsAmountThree,
                textViewSalaryListEarningsAmountFour, textViewSalaryListEarningsAmountFive, textViewSalaryListEarningsAmountSix,
                textViewSalaryListEarningsAmountSeven, textViewSalaryListEarningsAmountEight, textViewSalaryListEarningsAmountNine,
                textViewSalaryListEarningsAmountTen;

        private TextView textViewSalaryListDeductionsAmountOne, textViewSalaryListDeductionsAmountTwo, textViewSalaryListDeductionsAmountThree,
                textViewSalaryListDeductionsAmountFour, textViewSalaryListDeductionsAmountFive, textViewSalaryListDeductionsAmountSix,
                textViewSalaryListDeductionsAmountSeven, textViewSalaryListDeductionsAmountEight, textViewSalaryListDeductionsAmountNine,
                textViewSalaryListDeductionsAmountTen;

        private LinearLayout linearLayoutMain;
        private RelativeLayout relativeLayoutCircleUserImageMain;
        private CircleImageView circleImageViewUserPic;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb;
        private TextView textViewUserAbb;
        private TextView textViewUserName;
        private TextView textViewJobTitle;
        private LinearLayout linearLayoutReleased;
        private TextView textViewReleased;
        private ImageView imageViewSalaryReleased;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.relativeLayoutCircleUserImageMain = view.findViewById(R.id.relative_layout_circle_main);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_abb);
            this.textViewUserName = view.findViewById(R.id.text_view_name);
            this.textViewJobTitle = view.findViewById(R.id.text_view_job_title);

            this.linearLayoutReleased = view.findViewById(R.id.linear_layout_released);
            this.textViewReleased = view.findViewById(R.id.text_view_released);
            this.imageViewSalaryReleased = view.findViewById(R.id.image_view_salary_released);

            this.relativeLayoutSalaryListSalaryTitleContainer = view.findViewById(R.id.relative_layout_salary_title_container);
            this.textViewSalaryListSalaryTitle = view.findViewById(R.id.text_view_salary_title);

            this.chartDialEarnings = view.findViewById(R.id.chart_dial_earnings);
            this.chartDialDeductions = view.findViewById(R.id.chart_dial_deductions);

            this.textViewSalaryListSalaryTitle = view.findViewById(R.id.text_view_salary_title);

            this.textViewSalaryListSalaryEarningsAmount = view.findViewById(R.id.text_view_salary_earnings_amount);
            this.textViewSalaryListSalaryDeductionsAmount = view.findViewById(R.id.text_view_salary_deductions_amount);

            this.textViewSalaryListSalaryEarningsTitle = view.findViewById(R.id.text_view_salary_earnings_title);
            this.textViewSalaryListSalaryDeductionsTitle = view.findViewById(R.id.text_view_salary_deductions_title);

            this.linearLayoutSalaryEarningsRow = view.findViewById(R.id.linear_layout_salary_earnings_row);
            this.linearLayoutSalaryDeductionsRow = view.findViewById(R.id.linear_layout_salary_deductions_row);

            this.linearLayoutSalaryListEarningsComponent1 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_1);
            this.linearLayoutSalaryListEarningsComponent2 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_2);
            this.linearLayoutSalaryListEarningsComponent3 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_3);
            this.linearLayoutSalaryListEarningsComponent4 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_4);
            this.linearLayoutSalaryListEarningsComponent5 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_5);
            this.linearLayoutSalaryListEarningsComponent6 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_6);
            this.linearLayoutSalaryListEarningsComponent7 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_7);
            this.linearLayoutSalaryListEarningsComponent8 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_8);
            this.linearLayoutSalaryListEarningsComponent9 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_9);
            this.linearLayoutSalaryListEarningsComponent10 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_10);

            this.linearLayoutSalaryListDeductionsComponent1 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_1);
            this.linearLayoutSalaryListDeductionsComponent2 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_2);
            this.linearLayoutSalaryListDeductionsComponent3 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_3);
            this.linearLayoutSalaryListDeductionsComponent4 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_4);
            this.linearLayoutSalaryListDeductionsComponent5 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_5);
            this.linearLayoutSalaryListDeductionsComponent6 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_6);
            this.linearLayoutSalaryListDeductionsComponent7 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_7);
            this.linearLayoutSalaryListDeductionsComponent8 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_8);
            this.linearLayoutSalaryListDeductionsComponent9 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_9);
            this.linearLayoutSalaryListDeductionsComponent10 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_10);


            this.textViewSalaryListEarningsTitleOne = view.findViewById(R.id.text_view_salary_earnings_title_1);
            this.textViewSalaryListEarningsTitleTwo = view.findViewById(R.id.text_view_salary_earnings_title_2);
            this.textViewSalaryListEarningsTitleThree = view.findViewById(R.id.text_view_salary_earnings_title_3);
            this.textViewSalaryListEarningsTitleFour = view.findViewById(R.id.text_view_salary_earnings_title_4);
            this.textViewSalaryListEarningsTitleFive = view.findViewById(R.id.text_view_salary_earnings_title_5);
            this.textViewSalaryListEarningsTitleSix = view.findViewById(R.id.text_view_salary_earnings_title_6);
            this.textViewSalaryListEarningsTitleSeven = view.findViewById(R.id.text_view_salary_earnings_title_7);
            this.textViewSalaryListEarningsTitleEight = view.findViewById(R.id.text_view_salary_earnings_title_8);
            this.textViewSalaryListEarningsTitleNine = view.findViewById(R.id.text_view_salary_earnings_title_9);
            this.textViewSalaryListEarningsTitleTen = view.findViewById(R.id.text_view_salary_earnings_title_10);

            this.textViewSalaryListDeductionsTitleOne = view.findViewById(R.id.text_view_salary_deductions_title_1);
            this.textViewSalaryListDeductionsTitleTwo = view.findViewById(R.id.text_view_salary_deductions_title_2);
            this.textViewSalaryListDeductionsTitleThree = view.findViewById(R.id.text_view_salary_deductions_title_3);
            this.textViewSalaryListDeductionsTitleFour = view.findViewById(R.id.text_view_salary_deductions_title_4);
            this.textViewSalaryListDeductionsTitleFive = view.findViewById(R.id.text_view_salary_deductions_title_5);
            this.textViewSalaryListDeductionsTitleSix = view.findViewById(R.id.text_view_salary_deductions_title_6);
            this.textViewSalaryListDeductionsTitleSeven = view.findViewById(R.id.text_view_salary_deductions_title_7);
            this.textViewSalaryListDeductionsTitleEight = view.findViewById(R.id.text_view_salary_deductions_title_8);
            this.textViewSalaryListDeductionsTitleNine = view.findViewById(R.id.text_view_salary_deductions_title_9);
            this.textViewSalaryListDeductionsTitleTen = view.findViewById(R.id.text_view_salary_deductions_title_10);

            this.textViewSalaryListEarningsAmountOne = view.findViewById(R.id.text_view_salary_earnings_amount_1);
            this.textViewSalaryListEarningsAmountTwo = view.findViewById(R.id.text_view_salary_earnings_amount_2);
            this.textViewSalaryListEarningsAmountThree = view.findViewById(R.id.text_view_salary_earnings_amount_3);
            this.textViewSalaryListEarningsAmountFour = view.findViewById(R.id.text_view_salary_earnings_amount_4);
            this.textViewSalaryListEarningsAmountFive = view.findViewById(R.id.text_view_salary_earnings_amount_5);
            this.textViewSalaryListEarningsAmountSix = view.findViewById(R.id.text_view_salary_earnings_amount_6);
            this.textViewSalaryListEarningsAmountSeven = view.findViewById(R.id.text_view_salary_earnings_amount_7);
            this.textViewSalaryListEarningsAmountEight = view.findViewById(R.id.text_view_salary_earnings_amount_8);
            this.textViewSalaryListEarningsAmountNine = view.findViewById(R.id.text_view_salary_earnings_amount_9);
            this.textViewSalaryListEarningsAmountTen = view.findViewById(R.id.text_view_salary_earnings_amount_10);

            this.textViewSalaryListDeductionsAmountOne = view.findViewById(R.id.text_view_salary_deductions_amount_1);
            this.textViewSalaryListDeductionsAmountTwo = view.findViewById(R.id.text_view_salary_deductions_amount_2);
            this.textViewSalaryListDeductionsAmountThree = view.findViewById(R.id.text_view_salary_deductions_amount_3);
            this.textViewSalaryListDeductionsAmountFour = view.findViewById(R.id.text_view_salary_deductions_amount_4);
            this.textViewSalaryListDeductionsAmountFive = view.findViewById(R.id.text_view_salary_deductions_amount_5);
            this.textViewSalaryListDeductionsAmountSix = view.findViewById(R.id.text_view_salary_deductions_amount_6);
            this.textViewSalaryListDeductionsAmountSeven = view.findViewById(R.id.text_view_salary_deductions_amount_7);
            this.textViewSalaryListDeductionsAmountEight = view.findViewById(R.id.text_view_salary_deductions_amount_8);
            this.textViewSalaryListDeductionsAmountNine = view.findViewById(R.id.text_view_salary_deductions_amount_9);
            this.textViewSalaryListDeductionsAmountTen = view.findViewById(R.id.text_view_salary_deductions_amount_10);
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
        return "SalaryListSimpleItem[" + super.toString() + "]";
    }

}