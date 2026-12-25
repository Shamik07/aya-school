package in.thinktek.aayaa.viewholder.finance;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.finances.CashFlowMonthHeadersModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.finances.CashFlowMonthlyListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class CashFlowMonthsSubItem extends CashFlowMonthsAbstractModelItem<CashFlowMonthsSubItem.ChildViewHolder>
        implements ISectionable<CashFlowMonthsSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = CashFlowMonthsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public CashFlowMonthsSubItem(String id) {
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
        return R.layout.list_item_cash_flow_months;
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
                if (getForTheMonthOf() != null && getForTheMonthOf().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewCashFlowMonthTitle, getForTheMonthOf(), adapter.getFilter(String.class),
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

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CashFlowMonthlyListActivity.class);
                    launchNewIntent.putExtra("cash_flow_monthly_id", getCashFlowMonthlyId());
                    launchNewIntent.putExtra("activity_title", "Cash flow for the month of "+getForTheMonthOf());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            final ChildViewHolder childViewHolder = holder;

            NumberFormat indiaFormat = NumberFormat.getCurrencyInstance(new Locale("en", "in"));

            double total = getEarnings() - getDeductions();
            holder.textViewCashFlowMonthTitle.setText(getForTheMonthOf()+"\n\nTotal - " +
                    indiaFormat.format(total).replaceAll("\\.00", "") + " ₹");
            holder.textViewCashFlowMonthTitle.setTypeface(AppConstants.mTypefaceHeading);

            holder.relativeLayoutCashFlowMonthTitleContainer.setBackgroundColor(ContextCompat.getColor(
                    holder.relativeLayoutCashFlowMonthTitleContainer.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.chartDialEarnings.setMinValue(0f);
            holder.chartDialEarnings.setMaxValue(100f);
            holder.chartDialDeductions.setMinValue(0f);
            holder.chartDialDeductions.setMaxValue(100f);

            holder.textViewCashFlowMonthEarningsTitle.setText("Earnings");
            holder.textViewCashFlowMonthEarningsTitle.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.textViewCashFlowMonthDeductionsTitle.setText("Deductions");
            holder.textViewCashFlowMonthDeductionsTitle.setTypeface(AppConstants.mTypefaceSubHeading);


            holder.textViewCashFlowMonthEarningsAmount.setText(
                    indiaFormat.format(getEarnings()).replaceAll("\\.00", "") + " ₹");
            holder.textViewCashFlowMonthEarningsAmount.setTypeface(AppConstants.mTypefaceHeading);

            holder.textViewCashFlowMonthDeductionsAmount.setText(
                    indiaFormat.format(getDeductions()).replaceAll("\\.00", "") + " ₹");
            holder.textViewCashFlowMonthDeductionsAmount.setTypeface(AppConstants.mTypefaceHeading);

            holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);

            holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
            holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);

            List<CashFlowMonthHeadersModel> listOfCashFlowMonthEarningsHeadersModel = getListOfCashFlowMonthEarningsHeadersModel();
            List<CashFlowMonthHeadersModel> listOfCashFlowMonthDeductionsHeadersModel = getListOfCashFlowMonthDeductionsHeadersModel();


            switch (listOfCashFlowMonthEarningsHeadersModel.size()) {
                case 0: {
                    // Do Nothing
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 1: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);

                    Log.d(TAG, "Salary List Number of earning is one");
                }
                break;

                case 2: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 3: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 4: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 5: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthEarningsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFive.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 6: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthEarningsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFive.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthEarningsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSix.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 7: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthEarningsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFive.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthEarningsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSix.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthEarningsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);

                    
                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 8: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthEarningsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFive.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthEarningsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSix.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthEarningsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelEight = listOfCashFlowMonthEarningsHeadersModel.get(7);
                    if(cashFlowMonthHeadersModelEight.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleEight.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleEight.setText(cashFlowMonthHeadersModelEight.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountEight.setText(indiaFormat.format(cashFlowMonthHeadersModelEight.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    Log.d(TAG, "Salary List Number of earning is eight");

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer8 = ((float)cashFlowMonthHeadersModelEight.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent8)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 9: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthEarningsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFive.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthEarningsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSix.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthEarningsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelEight = listOfCashFlowMonthEarningsHeadersModel.get(7);
                    if(cashFlowMonthHeadersModelEight.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleEight.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleEight.setText(cashFlowMonthHeadersModelEight.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountEight.setText(indiaFormat.format(cashFlowMonthHeadersModelEight.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelNine = listOfCashFlowMonthEarningsHeadersModel.get(8);
                    if(cashFlowMonthHeadersModelNine.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleNine.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleNine.setText(cashFlowMonthHeadersModelNine.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountNine.setText(indiaFormat.format(cashFlowMonthHeadersModelNine.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer8 = ((float)cashFlowMonthHeadersModelEight.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer9 = ((float)cashFlowMonthHeadersModelNine.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent9)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;

                case 10: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthEarningsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleOne.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthEarningsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthEarningsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleThree.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthEarningsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFour.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthEarningsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleFive.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthEarningsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSix.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthEarningsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelEight = listOfCashFlowMonthEarningsHeadersModel.get(7);
                    if(cashFlowMonthHeadersModelEight.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleEight.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleEight.setText(cashFlowMonthHeadersModelEight.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountEight.setText(indiaFormat.format(cashFlowMonthHeadersModelEight.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelNine = listOfCashFlowMonthEarningsHeadersModel.get(8);
                    if(cashFlowMonthHeadersModelNine.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleNine.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleNine.setText(cashFlowMonthHeadersModelNine.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountNine.setText(indiaFormat.format(cashFlowMonthHeadersModelNine.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTen = listOfCashFlowMonthEarningsHeadersModel.get(9);
                    if(cashFlowMonthHeadersModelTen.getType().equalsIgnoreCase("student_fee")){
                        holder.textViewCashFlowMonthEarningsTitleTen.setText("Student fee");
                    }else{
                        holder.textViewCashFlowMonthEarningsTitleTen.setText(cashFlowMonthHeadersModelTen.getType());
                    }

                    holder.textViewCashFlowMonthEarningsTitleTen.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthEarningsAmountTen.setText(indiaFormat.format(cashFlowMonthHeadersModelTen.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthEarningsAmountTen.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialEarnings.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer8 = ((float)cashFlowMonthHeadersModelEight.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer9 = ((float)cashFlowMonthHeadersModelNine.getTotalCashFlow()*100)
                                    /(float) getEarnings();
                            float earningsComponentAmountPer10 = ((float)cashFlowMonthHeadersModelTen.getTotalCashFlow()*100)
                                    /(float) getEarnings();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent9)));
                            values.add(new FitChartValue(earningsComponentAmountPer10,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorEarningsComponent10)));
                            childViewHolder.chartDialEarnings.setValues(values);
                        }
                    });
                }
                break;

                default: {
                    holder.linearLayoutCashFlowMonthEarningsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthEarningsComponent10.setVisibility(View.GONE);
                }
                break;
            }

            switch (listOfCashFlowMonthDeductionsHeadersModel.size()) {
                case 0: {
                    // Do Nothing
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 1: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);

                    Log.d(TAG, "Salary List Number of earning is one");
                }
                break;

                case 2: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 3: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 4: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 5: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthDeductionsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 6: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthDeductionsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthDeductionsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 7: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthDeductionsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthDeductionsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthDeductionsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 8: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthDeductionsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthDeductionsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthDeductionsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelEight = listOfCashFlowMonthDeductionsHeadersModel.get(7);
                    if(cashFlowMonthHeadersModelEight.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleEight.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleEight.setText(cashFlowMonthHeadersModelEight.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountEight.setText(indiaFormat.format(cashFlowMonthHeadersModelEight.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);

                    Log.d(TAG, "Salary List Number of earning is eight");

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer8 = ((float)cashFlowMonthHeadersModelEight.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent8)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 9: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthDeductionsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthDeductionsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthDeductionsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelEight = listOfCashFlowMonthDeductionsHeadersModel.get(7);
                    if(cashFlowMonthHeadersModelEight.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleEight.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleEight.setText(cashFlowMonthHeadersModelEight.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountEight.setText(indiaFormat.format(cashFlowMonthHeadersModelEight.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelNine = listOfCashFlowMonthDeductionsHeadersModel.get(8);
                    if(cashFlowMonthHeadersModelNine.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleNine.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleNine.setText(cashFlowMonthHeadersModelNine.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountNine.setText(indiaFormat.format(cashFlowMonthHeadersModelNine.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer8 = ((float)cashFlowMonthHeadersModelEight.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer9 = ((float)cashFlowMonthHeadersModelNine.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent9)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });

                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;

                case 10: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelOne = listOfCashFlowMonthDeductionsHeadersModel.get(0);
                    if(cashFlowMonthHeadersModelOne.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleOne.setText(cashFlowMonthHeadersModelOne.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleOne.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountOne.setText(indiaFormat.format(cashFlowMonthHeadersModelOne.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountOne.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTwo = listOfCashFlowMonthDeductionsHeadersModel.get(1);
                    if(cashFlowMonthHeadersModelTwo.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTwo.setText(cashFlowMonthHeadersModelTwo.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTwo.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setText(indiaFormat.format(cashFlowMonthHeadersModelTwo.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTwo.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelThree = listOfCashFlowMonthDeductionsHeadersModel.get(2);
                    if(cashFlowMonthHeadersModelThree.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleThree.setText(cashFlowMonthHeadersModelThree.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleThree.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountThree.setText(indiaFormat.format(cashFlowMonthHeadersModelThree.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountThree.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFour = listOfCashFlowMonthDeductionsHeadersModel.get(3);
                    if(cashFlowMonthHeadersModelFour.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFour.setText(cashFlowMonthHeadersModelFour.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFour.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFour.setText(indiaFormat.format(cashFlowMonthHeadersModelFour.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFour.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelFive = listOfCashFlowMonthDeductionsHeadersModel.get(4);
                    if(cashFlowMonthHeadersModelFive.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleFive.setText(cashFlowMonthHeadersModelFive.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleFive.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountFive.setText(indiaFormat.format(cashFlowMonthHeadersModelFive.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountFive.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSix = listOfCashFlowMonthDeductionsHeadersModel.get(5);
                    if(cashFlowMonthHeadersModelSix.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSix.setText(cashFlowMonthHeadersModelSix.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSix.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSix.setText(indiaFormat.format(cashFlowMonthHeadersModelSix.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSix.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelSeven = listOfCashFlowMonthDeductionsHeadersModel.get(6);
                    if(cashFlowMonthHeadersModelSeven.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleSeven.setText(cashFlowMonthHeadersModelSeven.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleSeven.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setText(indiaFormat.format(cashFlowMonthHeadersModelSeven.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountSeven.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelEight = listOfCashFlowMonthDeductionsHeadersModel.get(7);
                    if(cashFlowMonthHeadersModelEight.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleEight.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleEight.setText(cashFlowMonthHeadersModelEight.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleEight.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountEight.setText(indiaFormat.format(cashFlowMonthHeadersModelEight.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountEight.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelNine = listOfCashFlowMonthDeductionsHeadersModel.get(8);
                    if(cashFlowMonthHeadersModelNine.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleNine.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleNine.setText(cashFlowMonthHeadersModelNine.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleNine.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountNine.setText(indiaFormat.format(cashFlowMonthHeadersModelNine.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountNine.setTypeface(AppConstants.mTypefaceSubHeading);


                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.VISIBLE);
                    final CashFlowMonthHeadersModel cashFlowMonthHeadersModelTen = listOfCashFlowMonthDeductionsHeadersModel.get(9);
                    if(cashFlowMonthHeadersModelTen.getType().equalsIgnoreCase("salary")){
                        holder.textViewCashFlowMonthDeductionsTitleTen.setText("Salary");
                    }else{
                        holder.textViewCashFlowMonthDeductionsTitleTen.setText(cashFlowMonthHeadersModelTen.getType());
                    }

                    holder.textViewCashFlowMonthDeductionsTitleTen.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewCashFlowMonthDeductionsAmountTen.setText(indiaFormat.format(cashFlowMonthHeadersModelTen.getTotalCashFlow())
                            .replaceAll("\\.00", "") + " ₹");
                    holder.textViewCashFlowMonthDeductionsAmountTen.setTypeface(AppConstants.mTypefaceSubHeading);

                    holder.chartDialDeductions.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            float earningsComponentAmountPer1 = ((float)cashFlowMonthHeadersModelOne.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer2 = ((float)cashFlowMonthHeadersModelTwo.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer3 = ((float)cashFlowMonthHeadersModelThree.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer4 = ((float)cashFlowMonthHeadersModelFour.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer5 = ((float)cashFlowMonthHeadersModelFive.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer6 = ((float)cashFlowMonthHeadersModelSix.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer7 = ((float)cashFlowMonthHeadersModelSeven.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer8 = ((float)cashFlowMonthHeadersModelEight.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer9 = ((float)cashFlowMonthHeadersModelNine.getTotalCashFlow()*100)
                                    /(float) getDeductions();
                            float earningsComponentAmountPer10 = ((float)cashFlowMonthHeadersModelTen.getTotalCashFlow()*100)
                                    /(float) getDeductions();

                            Collection<FitChartValue> values = new ArrayList<>();
                            values.add(new FitChartValue(earningsComponentAmountPer1,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent1)));
                            values.add(new FitChartValue(earningsComponentAmountPer2,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent2)));
                            values.add(new FitChartValue(earningsComponentAmountPer3,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent3)));
                            values.add(new FitChartValue(earningsComponentAmountPer4,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent4)));
                            values.add(new FitChartValue(earningsComponentAmountPer5,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent5)));
                            values.add(new FitChartValue(earningsComponentAmountPer6,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent6)));
                            values.add(new FitChartValue(earningsComponentAmountPer7,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent7)));
                            values.add(new FitChartValue(earningsComponentAmountPer8,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent8)));
                            values.add(new FitChartValue(earningsComponentAmountPer9,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent9)));
                            values.add(new FitChartValue(earningsComponentAmountPer10,
                                    ContextCompat.getColor(view.getContext(), R.color.ColorDeductionsComponent10)));
                            childViewHolder.chartDialDeductions.setValues(values);
                        }
                    });
                }
                break;

                default: {
                    holder.linearLayoutCashFlowMonthDeductionsComponent1.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent2.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent3.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent4.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent5.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent6.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent7.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent8.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent9.setVisibility(View.GONE);
                    holder.linearLayoutCashFlowMonthDeductionsComponent10.setVisibility(View.GONE);
                }
                break;
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getForTheMonthOf() != null) {
            name = getForTheMonthOf();
            Log.v(TAG, "filter called! " + getForTheMonthOf().toLowerCase().trim().contains(constraint));
        }
        return (getForTheMonthOf() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private RelativeLayout relativeLayoutCashFlowMonthTitleContainer;
        private TextView textViewCashFlowMonthTitle, textViewCashFlowMonthEarningsAmount, textViewCashFlowMonthDeductionsAmount,
                textViewCashFlowMonthEarningsTitle, textViewCashFlowMonthDeductionsTitle;
        private LinearLayout linearLayoutSalaryEarningsRow, linearLayoutSalaryDeductionsRow;
        private CardView cardViewRootLayout;
        public Context mContext;
        private FitChart chartDialEarnings, chartDialDeductions;

        private LinearLayout linearLayoutCashFlowMonthEarningsComponent1, linearLayoutCashFlowMonthEarningsComponent2, linearLayoutCashFlowMonthEarningsComponent3,
                linearLayoutCashFlowMonthEarningsComponent4, linearLayoutCashFlowMonthEarningsComponent5, linearLayoutCashFlowMonthEarningsComponent6,
                linearLayoutCashFlowMonthEarningsComponent7, linearLayoutCashFlowMonthEarningsComponent8, linearLayoutCashFlowMonthEarningsComponent9,
                linearLayoutCashFlowMonthEarningsComponent10;

        private LinearLayout linearLayoutCashFlowMonthDeductionsComponent1, linearLayoutCashFlowMonthDeductionsComponent2, linearLayoutCashFlowMonthDeductionsComponent3,
                linearLayoutCashFlowMonthDeductionsComponent4, linearLayoutCashFlowMonthDeductionsComponent5, linearLayoutCashFlowMonthDeductionsComponent6,
                linearLayoutCashFlowMonthDeductionsComponent7, linearLayoutCashFlowMonthDeductionsComponent8, linearLayoutCashFlowMonthDeductionsComponent9,
                linearLayoutCashFlowMonthDeductionsComponent10;

        private TextView textViewCashFlowMonthEarningsTitleOne, textViewCashFlowMonthEarningsTitleTwo, textViewCashFlowMonthEarningsTitleThree,
                textViewCashFlowMonthEarningsTitleFour, textViewCashFlowMonthEarningsTitleFive, textViewCashFlowMonthEarningsTitleSix,
                textViewCashFlowMonthEarningsTitleSeven, textViewCashFlowMonthEarningsTitleEight, textViewCashFlowMonthEarningsTitleNine,
                textViewCashFlowMonthEarningsTitleTen;

        private TextView textViewCashFlowMonthDeductionsTitleOne, textViewCashFlowMonthDeductionsTitleTwo, textViewCashFlowMonthDeductionsTitleThree,
                textViewCashFlowMonthDeductionsTitleFour, textViewCashFlowMonthDeductionsTitleFive, textViewCashFlowMonthDeductionsTitleSix,
                textViewCashFlowMonthDeductionsTitleSeven, textViewCashFlowMonthDeductionsTitleEight, textViewCashFlowMonthDeductionsTitleNine,
                textViewCashFlowMonthDeductionsTitleTen;

        private TextView textViewCashFlowMonthEarningsAmountOne, textViewCashFlowMonthEarningsAmountTwo, textViewCashFlowMonthEarningsAmountThree,
                textViewCashFlowMonthEarningsAmountFour, textViewCashFlowMonthEarningsAmountFive, textViewCashFlowMonthEarningsAmountSix,
                textViewCashFlowMonthEarningsAmountSeven, textViewCashFlowMonthEarningsAmountEight, textViewCashFlowMonthEarningsAmountNine,
                textViewCashFlowMonthEarningsAmountTen;

        private TextView textViewCashFlowMonthDeductionsAmountOne, textViewCashFlowMonthDeductionsAmountTwo, textViewCashFlowMonthDeductionsAmountThree,
                textViewCashFlowMonthDeductionsAmountFour, textViewCashFlowMonthDeductionsAmountFive, textViewCashFlowMonthDeductionsAmountSix,
                textViewCashFlowMonthDeductionsAmountSeven, textViewCashFlowMonthDeductionsAmountEight, textViewCashFlowMonthDeductionsAmountNine,
                textViewCashFlowMonthDeductionsAmountTen;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutCashFlowMonthTitleContainer = view.findViewById(R.id.relative_layout_salary_title_container);

            this.textViewCashFlowMonthTitle = view.findViewById(R.id.text_view_salary_title);

            this.chartDialEarnings = view.findViewById(R.id.chart_dial_earnings);
            this.chartDialDeductions = view.findViewById(R.id.chart_dial_deductions);

            this.textViewCashFlowMonthTitle = view.findViewById(R.id.text_view_salary_title);

            this.textViewCashFlowMonthEarningsAmount = view.findViewById(R.id.text_view_salary_earnings_amount);
            this.textViewCashFlowMonthDeductionsAmount = view.findViewById(R.id.text_view_salary_deductions_amount);

            this.textViewCashFlowMonthEarningsTitle = view.findViewById(R.id.text_view_salary_earnings_title);
            this.textViewCashFlowMonthDeductionsTitle = view.findViewById(R.id.text_view_salary_deductions_title);

            this.linearLayoutSalaryEarningsRow = view.findViewById(R.id.linear_layout_salary_earnings_row);
            this.linearLayoutSalaryDeductionsRow = view.findViewById(R.id.linear_layout_salary_deductions_row);

            this.linearLayoutCashFlowMonthEarningsComponent1 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_1);
            this.linearLayoutCashFlowMonthEarningsComponent2 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_2);
            this.linearLayoutCashFlowMonthEarningsComponent3 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_3);
            this.linearLayoutCashFlowMonthEarningsComponent4 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_4);
            this.linearLayoutCashFlowMonthEarningsComponent5 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_5);
            this.linearLayoutCashFlowMonthEarningsComponent6 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_6);
            this.linearLayoutCashFlowMonthEarningsComponent7 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_7);
            this.linearLayoutCashFlowMonthEarningsComponent8 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_8);
            this.linearLayoutCashFlowMonthEarningsComponent9 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_9);
            this.linearLayoutCashFlowMonthEarningsComponent10 = view.findViewById(R.id.linear_layout_salary_list_earnings_component_10);

            this.linearLayoutCashFlowMonthDeductionsComponent1 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_1);
            this.linearLayoutCashFlowMonthDeductionsComponent2 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_2);
            this.linearLayoutCashFlowMonthDeductionsComponent3 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_3);
            this.linearLayoutCashFlowMonthDeductionsComponent4 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_4);
            this.linearLayoutCashFlowMonthDeductionsComponent5 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_5);
            this.linearLayoutCashFlowMonthDeductionsComponent6 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_6);
            this.linearLayoutCashFlowMonthDeductionsComponent7 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_7);
            this.linearLayoutCashFlowMonthDeductionsComponent8 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_8);
            this.linearLayoutCashFlowMonthDeductionsComponent9 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_9);
            this.linearLayoutCashFlowMonthDeductionsComponent10 = view.findViewById(R.id.linear_layout_salary_list_deductions_component_10);


            this.textViewCashFlowMonthEarningsTitleOne = view.findViewById(R.id.text_view_salary_earnings_title_1);
            this.textViewCashFlowMonthEarningsTitleTwo = view.findViewById(R.id.text_view_salary_earnings_title_2);
            this.textViewCashFlowMonthEarningsTitleThree = view.findViewById(R.id.text_view_salary_earnings_title_3);
            this.textViewCashFlowMonthEarningsTitleFour = view.findViewById(R.id.text_view_salary_earnings_title_4);
            this.textViewCashFlowMonthEarningsTitleFive = view.findViewById(R.id.text_view_salary_earnings_title_5);
            this.textViewCashFlowMonthEarningsTitleSix = view.findViewById(R.id.text_view_salary_earnings_title_6);
            this.textViewCashFlowMonthEarningsTitleSeven = view.findViewById(R.id.text_view_salary_earnings_title_7);
            this.textViewCashFlowMonthEarningsTitleEight = view.findViewById(R.id.text_view_salary_earnings_title_8);
            this.textViewCashFlowMonthEarningsTitleNine = view.findViewById(R.id.text_view_salary_earnings_title_9);
            this.textViewCashFlowMonthEarningsTitleTen = view.findViewById(R.id.text_view_salary_earnings_title_10);

            this.textViewCashFlowMonthDeductionsTitleOne = view.findViewById(R.id.text_view_salary_deductions_title_1);
            this.textViewCashFlowMonthDeductionsTitleTwo = view.findViewById(R.id.text_view_salary_deductions_title_2);
            this.textViewCashFlowMonthDeductionsTitleThree = view.findViewById(R.id.text_view_salary_deductions_title_3);
            this.textViewCashFlowMonthDeductionsTitleFour = view.findViewById(R.id.text_view_salary_deductions_title_4);
            this.textViewCashFlowMonthDeductionsTitleFive = view.findViewById(R.id.text_view_salary_deductions_title_5);
            this.textViewCashFlowMonthDeductionsTitleSix = view.findViewById(R.id.text_view_salary_deductions_title_6);
            this.textViewCashFlowMonthDeductionsTitleSeven = view.findViewById(R.id.text_view_salary_deductions_title_7);
            this.textViewCashFlowMonthDeductionsTitleEight = view.findViewById(R.id.text_view_salary_deductions_title_8);
            this.textViewCashFlowMonthDeductionsTitleNine = view.findViewById(R.id.text_view_salary_deductions_title_9);
            this.textViewCashFlowMonthDeductionsTitleTen = view.findViewById(R.id.text_view_salary_deductions_title_10);

            this.textViewCashFlowMonthEarningsAmountOne = view.findViewById(R.id.text_view_salary_earnings_amount_1);
            this.textViewCashFlowMonthEarningsAmountTwo = view.findViewById(R.id.text_view_salary_earnings_amount_2);
            this.textViewCashFlowMonthEarningsAmountThree = view.findViewById(R.id.text_view_salary_earnings_amount_3);
            this.textViewCashFlowMonthEarningsAmountFour = view.findViewById(R.id.text_view_salary_earnings_amount_4);
            this.textViewCashFlowMonthEarningsAmountFive = view.findViewById(R.id.text_view_salary_earnings_amount_5);
            this.textViewCashFlowMonthEarningsAmountSix = view.findViewById(R.id.text_view_salary_earnings_amount_6);
            this.textViewCashFlowMonthEarningsAmountSeven = view.findViewById(R.id.text_view_salary_earnings_amount_7);
            this.textViewCashFlowMonthEarningsAmountEight = view.findViewById(R.id.text_view_salary_earnings_amount_8);
            this.textViewCashFlowMonthEarningsAmountNine = view.findViewById(R.id.text_view_salary_earnings_amount_9);
            this.textViewCashFlowMonthEarningsAmountTen = view.findViewById(R.id.text_view_salary_earnings_amount_10);

            this.textViewCashFlowMonthDeductionsAmountOne = view.findViewById(R.id.text_view_salary_deductions_amount_1);
            this.textViewCashFlowMonthDeductionsAmountTwo = view.findViewById(R.id.text_view_salary_deductions_amount_2);
            this.textViewCashFlowMonthDeductionsAmountThree = view.findViewById(R.id.text_view_salary_deductions_amount_3);
            this.textViewCashFlowMonthDeductionsAmountFour = view.findViewById(R.id.text_view_salary_deductions_amount_4);
            this.textViewCashFlowMonthDeductionsAmountFive = view.findViewById(R.id.text_view_salary_deductions_amount_5);
            this.textViewCashFlowMonthDeductionsAmountSix = view.findViewById(R.id.text_view_salary_deductions_amount_6);
            this.textViewCashFlowMonthDeductionsAmountSeven = view.findViewById(R.id.text_view_salary_deductions_amount_7);
            this.textViewCashFlowMonthDeductionsAmountEight = view.findViewById(R.id.text_view_salary_deductions_amount_8);
            this.textViewCashFlowMonthDeductionsAmountNine = view.findViewById(R.id.text_view_salary_deductions_amount_9);
            this.textViewCashFlowMonthDeductionsAmountTen = view.findViewById(R.id.text_view_salary_deductions_amount_10);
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
        return "CashFlowMonthsSubItem[" + super.toString() + "]";
    }

}