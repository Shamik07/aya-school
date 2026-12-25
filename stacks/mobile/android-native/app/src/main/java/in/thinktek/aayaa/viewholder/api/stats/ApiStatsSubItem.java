package in.thinktek.aayaa.viewholder.api.stats;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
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

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiStatsSubItem extends ApiStatsAbstractModelItem<ApiStatsSubItem.ChildViewHolder>
        implements ISectionable<ApiStatsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ApiStatsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ApiStatsSubItem(String id) {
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
        return R.layout.list_item_api_stats;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder, int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            final ChildViewHolder childViewHolder = holder;

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewApiName.setText(getApiName());
            holder.textViewApiName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewApiName.setTextColor(ContextCompat.getColor(holder.textViewApiName.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            /*Response Size*/
            {
                holder.cardViewResponseSize.setBackgroundColor(ContextCompat.getColor(holder.cardViewResponseSize.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewResponseSize.setRadius(holder.cardViewResponseSize.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewResponseSize.setCardElevation(holder.cardViewResponseSize.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewResponseSize.setUseCompatPadding(false);

                holder.textViewResponseSize.setText("Response size");
                holder.textViewResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewResponseSize.setTextColor(ContextCompat.getColor(holder.textViewResponseSize.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                /*Average Response Size*/
                holder.textViewTitleAverageResponseSize.setText("Average");
                holder.textViewTitleAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewResponseSize.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsAverageResponseSize.setVisibility(View.VISIBLE);
                holder.linearLayoutAverageResponseSize.setVisibility(View.VISIBLE);

                holder.fitChartTodayAverageResponseSize.setMinValue(0f);
                holder.fitChartTodayAverageResponseSize.setMaxValue(100f);

                holder.fitChart7DaysAverageResponseSize.setMinValue(0f);
                holder.fitChart7DaysAverageResponseSize.setMaxValue(100f);

                holder.fitChart30DaysAverageResponseSize.setMinValue(0f);
                holder.fitChart30DaysAverageResponseSize.setMaxValue(100f);

                holder.fitChartOverallAverageResponseSize.setMinValue(0f);
                holder.fitChartOverallAverageResponseSize.setMaxValue(100f);

                int maxAverageResponseSize = getAverageResponseSizeToday() + getAverageResponseSizeLast7Days()
                        + getAverageResponseSizeLast30Days() + getAverageResponseSize();

                float percentageAverageResponseSizeToday = (float) getAverageResponseSizeToday() / maxAverageResponseSize;
                percentageAverageResponseSizeToday = (float) Math.round(percentageAverageResponseSizeToday * 100);

                float percentageAverageResponseSize7Days = (float) getAverageResponseSizeLast7Days() / maxAverageResponseSize;
                percentageAverageResponseSize7Days = (float) Math.round(percentageAverageResponseSize7Days * 100);

                float percentageAverageResponseSize30Days = (float) getAverageResponseSizeLast30Days() / maxAverageResponseSize;
                percentageAverageResponseSize30Days = (float) Math.round(percentageAverageResponseSize30Days * 100);

                float percentageAverageResponseSizeOverall = (float) getAverageResponseSize() / maxAverageResponseSize;
                percentageAverageResponseSizeOverall = (float) Math.round(percentageAverageResponseSizeOverall * 100);

                setValues(holder.fitChartTodayAverageResponseSize, holder.fitChart7DaysAverageResponseSize,
                        holder.fitChart30DaysAverageResponseSize, holder.fitChartOverallAverageResponseSize,
                        percentageAverageResponseSizeToday, percentageAverageResponseSize7Days,
                        percentageAverageResponseSize30Days, percentageAverageResponseSizeOverall,
                        R.color.ColorTodayAverageResponseSize, R.color.Color7DaysAverageResponseSize,
                        R.color.Color30DaysAverageResponseSize, R.color.ColorOverallAverageResponseSize);

                final float finalPercentageAverageResponseSizeToday = percentageAverageResponseSizeToday;
                final float finalPercentageAverageResponseSize7Days = percentageAverageResponseSize7Days;
                final float finalPercentageAverageResponseSize30Days = percentageAverageResponseSize30Days;
                final float finalPercentageAverageResponseSizeOverall = percentageAverageResponseSizeOverall;

                holder.relativeLayoutChartsAverageResponseSize.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsAverageResponseSize reached");
                        setValues(childViewHolder.fitChartTodayAverageResponseSize, childViewHolder.fitChart7DaysAverageResponseSize,
                                childViewHolder.fitChart30DaysAverageResponseSize, childViewHolder.fitChartOverallAverageResponseSize,
                                finalPercentageAverageResponseSizeToday, finalPercentageAverageResponseSize7Days,
                                finalPercentageAverageResponseSize30Days, finalPercentageAverageResponseSizeOverall,
                                R.color.ColorTodayAverageResponseSize, R.color.Color7DaysAverageResponseSize,
                                R.color.Color30DaysAverageResponseSize, R.color.ColorOverallAverageResponseSize);
                    }
                });

                holder.textViewTodayAverageResponseSize.setText("Today - " + String.valueOf(percentageAverageResponseSizeToday) + " %");
                holder.textViewTodayAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewTodayAverageResponseSize.getContext(),
                        R.color.ColorTodayAverageResponseSize));

                holder.textView7DaysAverageResponseSize.setText("7 days - " + String.valueOf(percentageAverageResponseSize7Days) + " %");
                holder.textView7DaysAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textView7DaysAverageResponseSize.getContext(),
                        R.color.Color7DaysAverageResponseSize));

                holder.textView30DaysAverageResponseSize.setText("30 days - " + String.valueOf(percentageAverageResponseSize30Days) + " %");
                holder.textView30DaysAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textView30DaysAverageResponseSize.getContext(),
                        R.color.Color30DaysAverageResponseSize));

                holder.textViewOverallAverageResponseSize.setText("Overall - " + String.valueOf(percentageAverageResponseSizeOverall) + " %");
                holder.textViewOverallAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewOverallAverageResponseSize.getContext(),
                        R.color.ColorOverallAverageResponseSize));


                holder.textViewValueTodayAverageResponseSize.setText("Today - " + General.humanReadableByteCount(getAverageResponseSizeToday(), true));
                holder.textViewValueTodayAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueTodayAverageResponseSize.getContext(),
                        R.color.ColorTodayAverageResponseSize));

                holder.textViewValue7DaysAverageResponseSize.setText("7 days - " + General.humanReadableByteCount(getAverageResponseSizeLast7Days(), true));
                holder.textViewValue7DaysAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysAverageResponseSize.getContext(),
                        R.color.Color7DaysAverageResponseSize));

                holder.textViewValue30DaysAverageResponseSize.setText("30 days - " + General.humanReadableByteCount(getAverageResponseSizeLast30Days(), true));
                holder.textViewValue30DaysAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysAverageResponseSize.getContext(),
                        R.color.Color30DaysAverageResponseSize));

                holder.textViewValueOverallAverageResponseSize.setText("Overall - " + General.humanReadableByteCount(getAverageResponseSize(), true));
                holder.textViewValueOverallAverageResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallAverageResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueOverallAverageResponseSize.getContext(),
                        R.color.ColorOverallAverageResponseSize));


                /*Highest Response Size*/
                holder.textViewTitleHighestResponseSize.setText("Highest");
                holder.textViewTitleHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewResponseSize.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsHighestResponseSize.setVisibility(View.VISIBLE);
                holder.linearLayoutHighestResponseSize.setVisibility(View.VISIBLE);

                holder.fitChartTodayHighestResponseSize.setMinValue(0f);
                holder.fitChartTodayHighestResponseSize.setMaxValue(100f);

                holder.fitChart7DaysHighestResponseSize.setMinValue(0f);
                holder.fitChart7DaysHighestResponseSize.setMaxValue(100f);

                holder.fitChart30DaysHighestResponseSize.setMinValue(0f);
                holder.fitChart30DaysHighestResponseSize.setMaxValue(100f);

                holder.fitChartOverallHighestResponseSize.setMinValue(0f);
                holder.fitChartOverallHighestResponseSize.setMaxValue(100f);

                int maxHighestResponseSize = getHighestResponseSizeToday() + getHighestResponseSizeLast7Days()
                        + getHighestResponseSizeLast30Days() + getHighestResponseSize();

                float percentageHighestResponseSizeToday = (float) getHighestResponseSizeToday() / maxHighestResponseSize;
                percentageHighestResponseSizeToday = (float) Math.round(percentageHighestResponseSizeToday * 100);

                float percentageHighestResponseSize7Days = (float) getHighestResponseSizeLast7Days() / maxHighestResponseSize;
                percentageHighestResponseSize7Days = (float) Math.round(percentageHighestResponseSize7Days * 100);

                float percentageHighestResponseSize30Days = (float) getHighestResponseSizeLast30Days() / maxHighestResponseSize;
                percentageHighestResponseSize30Days = (float) Math.round(percentageHighestResponseSize30Days * 100);

                float percentageHighestResponseSizeOverall = (float) getHighestResponseSize() / maxHighestResponseSize;
                percentageHighestResponseSizeOverall = (float) Math.round(percentageHighestResponseSizeOverall * 100);

                setValues(holder.fitChartTodayHighestResponseSize, holder.fitChart7DaysHighestResponseSize,
                        holder.fitChart30DaysHighestResponseSize, holder.fitChartOverallHighestResponseSize,
                        percentageHighestResponseSizeToday, percentageHighestResponseSize7Days,
                        percentageHighestResponseSize30Days, percentageHighestResponseSizeOverall,
                        R.color.ColorTodayHighestResponseSize, R.color.Color7DaysHighestResponseSize,
                        R.color.Color30DaysHighestResponseSize, R.color.ColorOverallHighestResponseSize);

                final float finalPercentageHighestResponseSizeToday = percentageHighestResponseSizeToday;
                final float finalPercentageHighestResponseSize7Days = percentageHighestResponseSize7Days;
                final float finalPercentageHighestResponseSize30Days = percentageHighestResponseSize30Days;
                final float finalPercentageHighestResponseSizeOverall = percentageHighestResponseSizeOverall;

                holder.relativeLayoutChartsHighestResponseSize.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsHighestResponseSize reached");
                        setValues(childViewHolder.fitChartTodayHighestResponseSize, childViewHolder.fitChart7DaysHighestResponseSize,
                                childViewHolder.fitChart30DaysHighestResponseSize, childViewHolder.fitChartOverallHighestResponseSize,
                                finalPercentageHighestResponseSizeToday, finalPercentageHighestResponseSize7Days,
                                finalPercentageHighestResponseSize30Days, finalPercentageHighestResponseSizeOverall,
                                R.color.ColorTodayHighestResponseSize, R.color.Color7DaysHighestResponseSize,
                                R.color.Color30DaysHighestResponseSize, R.color.ColorOverallHighestResponseSize);
                    }
                });

                holder.textViewTodayHighestResponseSize.setText("Today - " + String.valueOf(percentageHighestResponseSizeToday) + " %");
                holder.textViewTodayHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewTodayHighestResponseSize.getContext(),
                        R.color.ColorTodayHighestResponseSize));

                holder.textView7DaysHighestResponseSize.setText("7 days - " + String.valueOf(percentageHighestResponseSize7Days) + " %");
                holder.textView7DaysHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textView7DaysHighestResponseSize.getContext(),
                        R.color.Color7DaysHighestResponseSize));

                holder.textView30DaysHighestResponseSize.setText("30 days - " + String.valueOf(percentageHighestResponseSize30Days) + " %");
                holder.textView30DaysHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textView30DaysHighestResponseSize.getContext(),
                        R.color.Color30DaysHighestResponseSize));

                holder.textViewOverallHighestResponseSize.setText("Overall - " + String.valueOf(percentageHighestResponseSizeOverall) + " %");
                holder.textViewOverallHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewOverallHighestResponseSize.getContext(),
                        R.color.ColorOverallHighestResponseSize));


                holder.textViewValueTodayHighestResponseSize.setText("Today - " + General.humanReadableByteCount(getHighestResponseSizeToday(), true));
                holder.textViewValueTodayHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueTodayHighestResponseSize.getContext(),
                        R.color.ColorTodayHighestResponseSize));

                holder.textViewValue7DaysHighestResponseSize.setText("7 days - " + General.humanReadableByteCount(getHighestResponseSizeLast7Days(), true));
                holder.textViewValue7DaysHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysHighestResponseSize.getContext(),
                        R.color.Color7DaysHighestResponseSize));

                holder.textViewValue30DaysHighestResponseSize.setText("30 days - " + General.humanReadableByteCount(getHighestResponseSizeLast30Days(), true));
                holder.textViewValue30DaysHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysHighestResponseSize.getContext(),
                        R.color.Color30DaysHighestResponseSize));

                holder.textViewValueOverallHighestResponseSize.setText("Overall - " + General.humanReadableByteCount(getHighestResponseSize(), true));
                holder.textViewValueOverallHighestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallHighestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueOverallHighestResponseSize.getContext(),
                        R.color.ColorOverallHighestResponseSize));


                /*Lowest Response Size*/
                holder.textViewTitleLowestResponseSize.setText("Lowest");
                holder.textViewTitleLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewResponseSize.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsLowestResponseSize.setVisibility(View.VISIBLE);
                holder.linearLayoutLowestResponseSize.setVisibility(View.VISIBLE);

                holder.fitChartTodayLowestResponseSize.setMinValue(0f);
                holder.fitChartTodayLowestResponseSize.setMaxValue(100f);

                holder.fitChart7DaysLowestResponseSize.setMinValue(0f);
                holder.fitChart7DaysLowestResponseSize.setMaxValue(100f);

                holder.fitChart30DaysLowestResponseSize.setMinValue(0f);
                holder.fitChart30DaysLowestResponseSize.setMaxValue(100f);

                holder.fitChartOverallLowestResponseSize.setMinValue(0f);
                holder.fitChartOverallLowestResponseSize.setMaxValue(100f);

                int maxLowestResponseSize = getLowestResponseSizeToday() + getLowestResponseSizeLast7Days()
                        + getLowestResponseSizeLast30Days() + getLowestResponseSize();

                float percentageLowestResponseSizeToday = (float) getLowestResponseSizeToday() / maxLowestResponseSize;
                percentageLowestResponseSizeToday = (float) Math.round(percentageLowestResponseSizeToday * 100);

                float percentageLowestResponseSize7Days = (float) getLowestResponseSizeLast7Days() / maxLowestResponseSize;
                percentageLowestResponseSize7Days = (float) Math.round(percentageLowestResponseSize7Days * 100);

                float percentageLowestResponseSize30Days = (float) getLowestResponseSizeLast30Days() / maxLowestResponseSize;
                percentageLowestResponseSize30Days = (float) Math.round(percentageLowestResponseSize30Days * 100);

                float percentageLowestResponseSizeOverall = (float) getLowestResponseSize() / maxLowestResponseSize;
                percentageLowestResponseSizeOverall = (float) Math.round(percentageLowestResponseSizeOverall * 100);

                setValues(holder.fitChartTodayLowestResponseSize, holder.fitChart7DaysLowestResponseSize,
                        holder.fitChart30DaysLowestResponseSize, holder.fitChartOverallLowestResponseSize,
                        percentageLowestResponseSizeToday, percentageLowestResponseSize7Days,
                        percentageLowestResponseSize30Days, percentageLowestResponseSizeOverall,
                        R.color.ColorTodayLowestResponseSize, R.color.Color7DaysLowestResponseSize,
                        R.color.Color30DaysLowestResponseSize, R.color.ColorOverallLowestResponseSize);

                final float finalPercentageLowestResponseSizeToday = percentageLowestResponseSizeToday;
                final float finalPercentageLowestResponseSize7Days = percentageLowestResponseSize7Days;
                final float finalPercentageLowestResponseSize30Days = percentageLowestResponseSize30Days;
                final float finalPercentageLowestResponseSizeOverall = percentageLowestResponseSizeOverall;

                holder.relativeLayoutChartsLowestResponseSize.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsLowestResponseSize reached");
                        setValues(childViewHolder.fitChartTodayLowestResponseSize, childViewHolder.fitChart7DaysLowestResponseSize,
                                childViewHolder.fitChart30DaysLowestResponseSize, childViewHolder.fitChartOverallLowestResponseSize,
                                finalPercentageLowestResponseSizeToday, finalPercentageLowestResponseSize7Days,
                                finalPercentageLowestResponseSize30Days, finalPercentageLowestResponseSizeOverall,
                                R.color.ColorTodayLowestResponseSize, R.color.Color7DaysLowestResponseSize,
                                R.color.Color30DaysLowestResponseSize, R.color.ColorOverallLowestResponseSize);
                    }
                });

                holder.textViewTodayLowestResponseSize.setText("Today - " + String.valueOf(percentageLowestResponseSizeToday) + " %");
                holder.textViewTodayLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewTodayLowestResponseSize.getContext(),
                        R.color.ColorTodayLowestResponseSize));

                holder.textView7DaysLowestResponseSize.setText("7 days - " + String.valueOf(percentageLowestResponseSize7Days) + " %");
                holder.textView7DaysLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textView7DaysLowestResponseSize.getContext(),
                        R.color.Color7DaysLowestResponseSize));

                holder.textView30DaysLowestResponseSize.setText("30 days - " + String.valueOf(percentageLowestResponseSize30Days) + " %");
                holder.textView30DaysLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textView30DaysLowestResponseSize.getContext(),
                        R.color.Color30DaysLowestResponseSize));

                holder.textViewOverallLowestResponseSize.setText("Overall - " + String.valueOf(percentageLowestResponseSizeOverall) + " %");
                holder.textViewOverallLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewOverallLowestResponseSize.getContext(),
                        R.color.ColorOverallLowestResponseSize));


                holder.textViewValueTodayLowestResponseSize.setText("Today - " + General.humanReadableByteCount(getLowestResponseSizeToday(), true));
                holder.textViewValueTodayLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueTodayLowestResponseSize.getContext(),
                        R.color.ColorTodayLowestResponseSize));

                holder.textViewValue7DaysLowestResponseSize.setText("7 days - " + General.humanReadableByteCount(getLowestResponseSizeLast7Days(), true));
                holder.textViewValue7DaysLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysLowestResponseSize.getContext(),
                        R.color.Color7DaysLowestResponseSize));

                holder.textViewValue30DaysLowestResponseSize.setText("30 days - " + General.humanReadableByteCount(getLowestResponseSizeLast30Days(), true));
                holder.textViewValue30DaysLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysLowestResponseSize.getContext(),
                        R.color.Color30DaysLowestResponseSize));

                holder.textViewValueOverallLowestResponseSize.setText("Overall - " + General.humanReadableByteCount(getLowestResponseSize(), true));
                holder.textViewValueOverallLowestResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallLowestResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueOverallLowestResponseSize.getContext(),
                        R.color.ColorOverallLowestResponseSize));


                /*Total Response Size*/
                holder.textViewTitleTotalResponseSize.setText("Total");
                holder.textViewTitleTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewResponseSize.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsTotalResponseSize.setVisibility(View.VISIBLE);
                holder.linearLayoutTotalResponseSize.setVisibility(View.VISIBLE);

                holder.fitChartTodayTotalResponseSize.setMinValue(0f);
                holder.fitChartTodayTotalResponseSize.setMaxValue(100f);

                holder.fitChart7DaysTotalResponseSize.setMinValue(0f);
                holder.fitChart7DaysTotalResponseSize.setMaxValue(100f);

                holder.fitChart30DaysTotalResponseSize.setMinValue(0f);
                holder.fitChart30DaysTotalResponseSize.setMaxValue(100f);

                holder.fitChartOverallTotalResponseSize.setMinValue(0f);
                holder.fitChartOverallTotalResponseSize.setMaxValue(100f);

                int maxTotalResponseSize = getTotalResponseSize();

                float percentageTotalResponseSizeToday = (float) getTotalResponseSizeToday() / maxTotalResponseSize;
                percentageTotalResponseSizeToday = (float) Math.round(percentageTotalResponseSizeToday * 100);

                float percentageTotalResponseSize7Days = (float) getTotalResponseSizeLast7Days() / maxTotalResponseSize;
                percentageTotalResponseSize7Days = (float) Math.round(percentageTotalResponseSize7Days * 100);

                float percentageTotalResponseSize30Days = (float) getTotalResponseSizeLast30Days() / maxTotalResponseSize;
                percentageTotalResponseSize30Days = (float) Math.round(percentageTotalResponseSize30Days * 100);

                float percentageTotalResponseSizeOverall = (float) getTotalResponseSize() / maxTotalResponseSize;
                percentageTotalResponseSizeOverall = (float) Math.round(percentageTotalResponseSizeOverall * 100);

                setValues(holder.fitChartTodayTotalResponseSize, holder.fitChart7DaysTotalResponseSize,
                        holder.fitChart30DaysTotalResponseSize, holder.fitChartOverallTotalResponseSize,
                        percentageTotalResponseSizeToday, percentageTotalResponseSize7Days,
                        percentageTotalResponseSize30Days, percentageTotalResponseSizeOverall,
                        R.color.ColorTodayTotalResponseSize, R.color.Color7DaysTotalResponseSize,
                        R.color.Color30DaysTotalResponseSize, R.color.ColorOverallTotalResponseSize);

                final float finalPercentageTotalResponseSizeToday = percentageTotalResponseSizeToday;
                final float finalPercentageTotalResponseSize7Days = percentageTotalResponseSize7Days;
                final float finalPercentageTotalResponseSize30Days = percentageTotalResponseSize30Days;
                final float finalPercentageTotalResponseSizeOverall = percentageTotalResponseSizeOverall;

                holder.relativeLayoutChartsTotalResponseSize.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsTotalResponseSize reached");
                        setValues(childViewHolder.fitChartTodayTotalResponseSize, childViewHolder.fitChart7DaysTotalResponseSize,
                                childViewHolder.fitChart30DaysTotalResponseSize, childViewHolder.fitChartOverallTotalResponseSize,
                                finalPercentageTotalResponseSizeToday, finalPercentageTotalResponseSize7Days,
                                finalPercentageTotalResponseSize30Days, finalPercentageTotalResponseSizeOverall,
                                R.color.ColorTodayTotalResponseSize, R.color.Color7DaysTotalResponseSize,
                                R.color.Color30DaysTotalResponseSize, R.color.ColorOverallTotalResponseSize);
                    }
                });

                holder.textViewTodayTotalResponseSize.setText("Today - " + String.valueOf(percentageTotalResponseSizeToday) + " %");
                holder.textViewTodayTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewTodayTotalResponseSize.getContext(),
                        R.color.ColorTodayTotalResponseSize));

                holder.textView7DaysTotalResponseSize.setText("7 days - " + String.valueOf(percentageTotalResponseSize7Days) + " %");
                holder.textView7DaysTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textView7DaysTotalResponseSize.getContext(),
                        R.color.Color7DaysTotalResponseSize));

                holder.textView30DaysTotalResponseSize.setText("30 days - " + String.valueOf(percentageTotalResponseSize30Days) + " %");
                holder.textView30DaysTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textView30DaysTotalResponseSize.getContext(),
                        R.color.Color30DaysTotalResponseSize));

                holder.textViewOverallTotalResponseSize.setText("Overall - " + String.valueOf(percentageTotalResponseSizeOverall) + " %");
                holder.textViewOverallTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewOverallTotalResponseSize.getContext(),
                        R.color.ColorOverallTotalResponseSize));


                holder.textViewValueTodayTotalResponseSize.setText("Today - " + General.humanReadableByteCount(getTotalResponseSizeToday(), true));
                holder.textViewValueTodayTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueTodayTotalResponseSize.getContext(),
                        R.color.ColorTodayTotalResponseSize));

                holder.textViewValue7DaysTotalResponseSize.setText("7 days - " + General.humanReadableByteCount(getTotalResponseSizeLast7Days(), true));
                holder.textViewValue7DaysTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysTotalResponseSize.getContext(),
                        R.color.Color7DaysTotalResponseSize));

                holder.textViewValue30DaysTotalResponseSize.setText("30 days - " + General.humanReadableByteCount(getTotalResponseSizeLast30Days(), true));
                holder.textViewValue30DaysTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysTotalResponseSize.getContext(),
                        R.color.Color30DaysTotalResponseSize));

                holder.textViewValueOverallTotalResponseSize.setText("Overall - " + General.humanReadableByteCount(getTotalResponseSize(), true));
                holder.textViewValueOverallTotalResponseSize.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallTotalResponseSize.setTextColor(ContextCompat.getColor(holder.textViewValueOverallTotalResponseSize.getContext(),
                        R.color.ColorOverallTotalResponseSize));
            }

            /*Response Time*/
            {
                holder.cardViewResponseTime.setBackgroundColor(ContextCompat.getColor(holder.cardViewResponseTime.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewResponseTime.setRadius(holder.cardViewResponseTime.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewResponseTime.setCardElevation(holder.cardViewResponseTime.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewResponseTime.setUseCompatPadding(false);

                holder.textViewResponseTime.setText("Response time");
                holder.textViewResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewResponseTime.setTextColor(ContextCompat.getColor(holder.textViewResponseTime.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                /*Average Response Time*/
                holder.textViewTitleAverageResponseTime.setText("Average");
                holder.textViewTitleAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewResponseTime.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsAverageResponseTime.setVisibility(View.VISIBLE);
                holder.linearLayoutAverageResponseTime.setVisibility(View.VISIBLE);

                holder.fitChartTodayAverageResponseTime.setMinValue(0f);
                holder.fitChartTodayAverageResponseTime.setMaxValue(100f);

                holder.fitChart7DaysAverageResponseTime.setMinValue(0f);
                holder.fitChart7DaysAverageResponseTime.setMaxValue(100f);

                holder.fitChart30DaysAverageResponseTime.setMinValue(0f);
                holder.fitChart30DaysAverageResponseTime.setMaxValue(100f);

                holder.fitChartOverallAverageResponseTime.setMinValue(0f);
                holder.fitChartOverallAverageResponseTime.setMaxValue(100f);

                double maxAverageResponseTime = getAverageResponseTimeToday() + getAverageResponseTimeLast7Days()
                        + getAverageResponseTimeLast30Days() + getAverageResponseTime();

                double averageResponseTimeToday = getAverageResponseTimeToday();
                double averageResponseTimeLast7Days = getAverageResponseTimeLast7Days();
                double averageResponseTimeLast30Days = getAverageResponseTimeLast30Days();
                double averageResponseTimeOverall = getAverageResponseTime();

                float percentageAverageResponseTimeToday = (float) (averageResponseTimeToday / maxAverageResponseTime);
                percentageAverageResponseTimeToday = (float) Math.round(percentageAverageResponseTimeToday * 100);

                float percentageAverageResponseTime7Days = (float) (averageResponseTimeLast7Days / maxAverageResponseTime);
                percentageAverageResponseTime7Days = (float) Math.round(percentageAverageResponseTime7Days * 100);

                float percentageAverageResponseTime30Days = (float) (averageResponseTimeLast30Days / maxAverageResponseTime);
                percentageAverageResponseTime30Days = (float) Math.round(percentageAverageResponseTime30Days * 100);

                float percentageAverageResponseTimeOverall = (float) (averageResponseTimeOverall / maxAverageResponseTime);
                percentageAverageResponseTimeOverall = (float) Math.round(percentageAverageResponseTimeOverall * 100);

                setValues(holder.fitChartTodayAverageResponseTime, holder.fitChart7DaysAverageResponseTime,
                        holder.fitChart30DaysAverageResponseTime, holder.fitChartOverallAverageResponseTime,
                        percentageAverageResponseTimeToday, percentageAverageResponseTime7Days,
                        percentageAverageResponseTime30Days, percentageAverageResponseTimeOverall,
                        R.color.ColorTodayAverageResponseTime, R.color.Color7DaysAverageResponseTime,
                        R.color.Color30DaysAverageResponseTime, R.color.ColorOverallAverageResponseTime);

                final float finalPercentageAverageResponseTimeToday = percentageAverageResponseTimeToday;
                final float finalPercentageAverageResponseTime7Days = percentageAverageResponseTime7Days;
                final float finalPercentageAverageResponseTime30Days = percentageAverageResponseTime30Days;
                final float finalPercentageAverageResponseTimeOverall = percentageAverageResponseTimeOverall;

                holder.relativeLayoutChartsAverageResponseTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsAverageResponseTime reached");
                        setValues(childViewHolder.fitChartTodayAverageResponseTime, childViewHolder.fitChart7DaysAverageResponseTime,
                                childViewHolder.fitChart30DaysAverageResponseTime, childViewHolder.fitChartOverallAverageResponseTime,
                                finalPercentageAverageResponseTimeToday, finalPercentageAverageResponseTime7Days,
                                finalPercentageAverageResponseTime30Days, finalPercentageAverageResponseTimeOverall,
                                R.color.ColorTodayAverageResponseTime, R.color.Color7DaysAverageResponseTime,
                                R.color.Color30DaysAverageResponseTime, R.color.ColorOverallAverageResponseTime);
                    }
                });

                holder.textViewTodayAverageResponseTime.setText("Today - " + String.valueOf(percentageAverageResponseTimeToday) + " %");
                holder.textViewTodayAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewTodayAverageResponseTime.getContext(),
                        R.color.ColorTodayAverageResponseTime));

                holder.textView7DaysAverageResponseTime.setText("7 days - " + String.valueOf(percentageAverageResponseTime7Days) + " %");
                holder.textView7DaysAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textView7DaysAverageResponseTime.getContext(),
                        R.color.Color7DaysAverageResponseTime));

                holder.textView30DaysAverageResponseTime.setText("30 days - " + String.valueOf(percentageAverageResponseTime30Days) + " %");
                holder.textView30DaysAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textView30DaysAverageResponseTime.getContext(),
                        R.color.Color30DaysAverageResponseTime));

                holder.textViewOverallAverageResponseTime.setText("Overall - " + String.valueOf(percentageAverageResponseTimeOverall) + " %");
                holder.textViewOverallAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewOverallAverageResponseTime.getContext(),
                        R.color.ColorOverallAverageResponseTime));


                holder.textViewValueTodayAverageResponseTime.setText("Today - " + String.valueOf(new DecimalFormat("#.##").format(averageResponseTimeToday)) + " s");
                holder.textViewValueTodayAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValueTodayAverageResponseTime.getContext(),
                        R.color.ColorTodayAverageResponseTime));

                holder.textViewValue7DaysAverageResponseTime.setText("7 days - " + String.valueOf(new DecimalFormat("#.##").format(averageResponseTimeLast7Days)) + " s");
                holder.textViewValue7DaysAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysAverageResponseTime.getContext(),
                        R.color.Color7DaysAverageResponseTime));

                holder.textViewValue30DaysAverageResponseTime.setText("30 days - " + String.valueOf(new DecimalFormat("#.##").format(averageResponseTimeLast30Days)) + " s");
                holder.textViewValue30DaysAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysAverageResponseTime.getContext(),
                        R.color.Color30DaysAverageResponseTime));

                holder.textViewValueOverallAverageResponseTime.setText("Overall - " + String.valueOf(new DecimalFormat("#.##").format(averageResponseTimeOverall)) + " s");
                holder.textViewValueOverallAverageResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallAverageResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValueOverallAverageResponseTime.getContext(),
                        R.color.ColorOverallAverageResponseTime));


                /*Highest Response Time*/
                holder.textViewTitleHighestResponseTime.setText("Highest");
                holder.textViewTitleHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewResponseTime.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsHighestResponseTime.setVisibility(View.VISIBLE);
                holder.linearLayoutHighestResponseTime.setVisibility(View.VISIBLE);

                holder.fitChartTodayHighestResponseTime.setMinValue(0f);
                holder.fitChartTodayHighestResponseTime.setMaxValue(100f);

                holder.fitChart7DaysHighestResponseTime.setMinValue(0f);
                holder.fitChart7DaysHighestResponseTime.setMaxValue(100f);

                holder.fitChart30DaysHighestResponseTime.setMinValue(0f);
                holder.fitChart30DaysHighestResponseTime.setMaxValue(100f);

                holder.fitChartOverallHighestResponseTime.setMinValue(0f);
                holder.fitChartOverallHighestResponseTime.setMaxValue(100f);

                double maxHighestResponseTime = getHighestResponseTimeToday() + getHighestResponseTimeLast7Days()
                        + getHighestResponseTimeLast30Days() + getHighestResponseTime();

                double highestResponseTimeToday = getHighestResponseTimeToday();
                double highestResponseTimeLast7Days = getHighestResponseTimeLast7Days();
                double highestResponseTimeLast30Days = getHighestResponseTimeLast30Days();
                double highestResponseTimeOverall = getHighestResponseTime();

                float percentageHighestResponseTimeToday = (float) (highestResponseTimeToday / maxHighestResponseTime);
                percentageHighestResponseTimeToday = (float) Math.round(percentageHighestResponseTimeToday * 100);

                float percentageHighestResponseTime7Days = (float) (highestResponseTimeLast7Days / maxHighestResponseTime);
                percentageHighestResponseTime7Days = (float) Math.round(percentageHighestResponseTime7Days * 100);

                float percentageHighestResponseTime30Days = (float) (highestResponseTimeLast30Days / maxHighestResponseTime);
                percentageHighestResponseTime30Days = (float) Math.round(percentageHighestResponseTime30Days * 100);

                float percentageHighestResponseTimeOverall = (float) (highestResponseTimeOverall / maxHighestResponseTime);
                percentageHighestResponseTimeOverall = (float) Math.round(percentageHighestResponseTimeOverall * 100);

                setValues(holder.fitChartTodayHighestResponseTime, holder.fitChart7DaysHighestResponseTime,
                        holder.fitChart30DaysHighestResponseTime, holder.fitChartOverallHighestResponseTime,
                        percentageHighestResponseTimeToday, percentageHighestResponseTime7Days,
                        percentageHighestResponseTime30Days, percentageHighestResponseTimeOverall,
                        R.color.ColorTodayHighestResponseTime, R.color.Color7DaysHighestResponseTime,
                        R.color.Color30DaysHighestResponseTime, R.color.ColorOverallHighestResponseTime);

                final float finalPercentageHighestResponseTimeToday = percentageHighestResponseTimeToday;
                final float finalPercentageHighestResponseTime7Days = percentageHighestResponseTime7Days;
                final float finalPercentageHighestResponseTime30Days = percentageHighestResponseTime30Days;
                final float finalPercentageHighestResponseTimeOverall = percentageHighestResponseTimeOverall;

                holder.relativeLayoutChartsHighestResponseTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsHighestResponseTime reached");
                        setValues(childViewHolder.fitChartTodayHighestResponseTime, childViewHolder.fitChart7DaysHighestResponseTime,
                                childViewHolder.fitChart30DaysHighestResponseTime, childViewHolder.fitChartOverallHighestResponseTime,
                                finalPercentageHighestResponseTimeToday, finalPercentageHighestResponseTime7Days,
                                finalPercentageHighestResponseTime30Days, finalPercentageHighestResponseTimeOverall,
                                R.color.ColorTodayHighestResponseTime, R.color.Color7DaysHighestResponseTime,
                                R.color.Color30DaysHighestResponseTime, R.color.ColorOverallHighestResponseTime);
                    }
                });

                holder.textViewTodayHighestResponseTime.setText("Today - " + String.valueOf(percentageHighestResponseTimeToday) + " %");
                holder.textViewTodayHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewTodayHighestResponseTime.getContext(),
                        R.color.ColorTodayHighestResponseTime));

                holder.textView7DaysHighestResponseTime.setText("7 days - " + String.valueOf(percentageHighestResponseTime7Days) + " %");
                holder.textView7DaysHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textView7DaysHighestResponseTime.getContext(),
                        R.color.Color7DaysHighestResponseTime));

                holder.textView30DaysHighestResponseTime.setText("30 days - " + String.valueOf(percentageHighestResponseTime30Days) + " %");
                holder.textView30DaysHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textView30DaysHighestResponseTime.getContext(),
                        R.color.Color30DaysHighestResponseTime));

                holder.textViewOverallHighestResponseTime.setText("Overall - " + String.valueOf(percentageHighestResponseTimeOverall) + " %");
                holder.textViewOverallHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewOverallHighestResponseTime.getContext(),
                        R.color.ColorOverallHighestResponseTime));


                holder.textViewValueTodayHighestResponseTime.setText("Today - " + String.valueOf(new DecimalFormat("#.##").format(highestResponseTimeToday)) + " s");
                holder.textViewValueTodayHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValueTodayHighestResponseTime.getContext(),
                        R.color.ColorTodayHighestResponseTime));

                holder.textViewValue7DaysHighestResponseTime.setText("7 days - " + String.valueOf(new DecimalFormat("#.##").format(highestResponseTimeLast7Days)) + " s");
                holder.textViewValue7DaysHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysHighestResponseTime.getContext(),
                        R.color.Color7DaysHighestResponseTime));

                holder.textViewValue30DaysHighestResponseTime.setText("30 days - " + String.valueOf(new DecimalFormat("#.##").format(highestResponseTimeLast30Days)) + " s");
                holder.textViewValue30DaysHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysHighestResponseTime.getContext(),
                        R.color.Color30DaysHighestResponseTime));

                holder.textViewValueOverallHighestResponseTime.setText("Overall - " + String.valueOf(new DecimalFormat("#.##").format(highestResponseTimeOverall)) + " s");
                holder.textViewValueOverallHighestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallHighestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValueOverallHighestResponseTime.getContext(),
                        R.color.ColorOverallHighestResponseTime));


                /*Lowest Response Time*/
                holder.textViewTitleLowestResponseTime.setText("Lowest");
                holder.textViewTitleLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewResponseTime.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsLowestResponseTime.setVisibility(View.VISIBLE);
                holder.linearLayoutLowestResponseTime.setVisibility(View.VISIBLE);

                holder.fitChartTodayLowestResponseTime.setMinValue(0f);
                holder.fitChartTodayLowestResponseTime.setMaxValue(100f);

                holder.fitChart7DaysLowestResponseTime.setMinValue(0f);
                holder.fitChart7DaysLowestResponseTime.setMaxValue(100f);

                holder.fitChart30DaysLowestResponseTime.setMinValue(0f);
                holder.fitChart30DaysLowestResponseTime.setMaxValue(100f);

                holder.fitChartOverallLowestResponseTime.setMinValue(0f);
                holder.fitChartOverallLowestResponseTime.setMaxValue(100f);

                double maxLowestResponseTime = getLowestResponseTimeToday() + getLowestResponseTimeLast7Days()
                        + getLowestResponseTimeLast30Days() + getLowestResponseTime();

                double lowestResponseTimeToday = getLowestResponseTimeToday();
                double lowestResponseTimeLast7Days = getLowestResponseTimeLast7Days();
                double lowestResponseTimeLast30Days = getLowestResponseTimeLast30Days();
                double lowestResponseTimeOverall = getLowestResponseTime();

                float percentageLowestResponseTimeToday = (float) (lowestResponseTimeToday / maxLowestResponseTime);
                percentageLowestResponseTimeToday = (float) Math.round(percentageLowestResponseTimeToday * 100);

                float percentageLowestResponseTime7Days = (float) (lowestResponseTimeLast7Days / maxLowestResponseTime);
                percentageLowestResponseTime7Days = (float) Math.round(percentageLowestResponseTime7Days * 100);

                float percentageLowestResponseTime30Days = (float) (lowestResponseTimeLast30Days / maxLowestResponseTime);
                percentageLowestResponseTime30Days = (float) Math.round(percentageLowestResponseTime30Days * 100);

                float percentageLowestResponseTimeOverall = (float) (lowestResponseTimeOverall / maxLowestResponseTime);
                percentageLowestResponseTimeOverall = (float) Math.round(percentageLowestResponseTimeOverall * 100);

                setValues(holder.fitChartTodayLowestResponseTime, holder.fitChart7DaysLowestResponseTime,
                        holder.fitChart30DaysLowestResponseTime, holder.fitChartOverallLowestResponseTime,
                        percentageLowestResponseTimeToday, percentageLowestResponseTime7Days,
                        percentageLowestResponseTime30Days, percentageLowestResponseTimeOverall,
                        R.color.ColorTodayLowestResponseTime, R.color.Color7DaysLowestResponseTime,
                        R.color.Color30DaysLowestResponseTime, R.color.ColorOverallLowestResponseTime);

                final float finalPercentageLowestResponseTimeToday = percentageLowestResponseTimeToday;
                final float finalPercentageLowestResponseTime7Days = percentageLowestResponseTime7Days;
                final float finalPercentageLowestResponseTime30Days = percentageLowestResponseTime30Days;
                final float finalPercentageLowestResponseTimeOverall = percentageLowestResponseTimeOverall;

                holder.relativeLayoutChartsLowestResponseTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsLowestResponseTime reached");
                        setValues(childViewHolder.fitChartTodayLowestResponseTime, childViewHolder.fitChart7DaysLowestResponseTime,
                                childViewHolder.fitChart30DaysLowestResponseTime, childViewHolder.fitChartOverallLowestResponseTime,
                                finalPercentageLowestResponseTimeToday, finalPercentageLowestResponseTime7Days,
                                finalPercentageLowestResponseTime30Days, finalPercentageLowestResponseTimeOverall,
                                R.color.ColorTodayLowestResponseTime, R.color.Color7DaysLowestResponseTime,
                                R.color.Color30DaysLowestResponseTime, R.color.ColorOverallLowestResponseTime);
                    }
                });

                holder.textViewTodayLowestResponseTime.setText("Today - "
                        + String.valueOf(percentageLowestResponseTimeToday) + " %");
                holder.textViewTodayLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewTodayLowestResponseTime.getContext(),
                        R.color.ColorTodayLowestResponseTime));

                holder.textView7DaysLowestResponseTime.setText("7 days - "
                        + String.valueOf(percentageLowestResponseTime7Days) + " %");
                holder.textView7DaysLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textView7DaysLowestResponseTime.getContext(),
                        R.color.Color7DaysLowestResponseTime));

                holder.textView30DaysLowestResponseTime.setText("30 days - "
                        + String.valueOf(percentageLowestResponseTime30Days) + " %");
                holder.textView30DaysLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textView30DaysLowestResponseTime.getContext(),
                        R.color.Color30DaysLowestResponseTime));

                holder.textViewOverallLowestResponseTime.setText("Overall - "
                        + String.valueOf(percentageLowestResponseTimeOverall) + " %");
                holder.textViewOverallLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewOverallLowestResponseTime.getContext(),
                        R.color.ColorOverallLowestResponseTime));


                holder.textViewValueTodayLowestResponseTime.setText("Today - "
                        + String.valueOf(new DecimalFormat("#.##").format(lowestResponseTimeToday)) + " s");
                holder.textViewValueTodayLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValueTodayLowestResponseTime.getContext(),
                        R.color.ColorTodayLowestResponseTime));

                holder.textViewValue7DaysLowestResponseTime.setText("7 days - "
                        + String.valueOf(new DecimalFormat("#.##").format(lowestResponseTimeLast7Days)) + " s");
                holder.textViewValue7DaysLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValue7DaysLowestResponseTime.getContext(),
                        R.color.Color7DaysLowestResponseTime));

                holder.textViewValue30DaysLowestResponseTime.setText("30 days - "
                        + String.valueOf(new DecimalFormat("#.##").format(lowestResponseTimeLast30Days)) + " s");
                holder.textViewValue30DaysLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValue30DaysLowestResponseTime.getContext(),
                        R.color.Color30DaysLowestResponseTime));

                holder.textViewValueOverallLowestResponseTime.setText("Overall - "
                        + String.valueOf(new DecimalFormat("#.##").format(lowestResponseTimeOverall)) + " s");
                holder.textViewValueOverallLowestResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallLowestResponseTime.setTextColor(ContextCompat.getColor(holder.textViewValueOverallLowestResponseTime.getContext(),
                        R.color.ColorOverallLowestResponseTime));


                /*Total Response Time*/
                holder.textViewTitleTotalResponseTime.setText("Total");
                holder.textViewTitleTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleTotalResponseTime.setTextColor(ContextCompat.getColor(holder.textViewResponseTime.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsTotalResponseTime.setVisibility(View.VISIBLE);
                holder.linearLayoutTotalResponseTime.setVisibility(View.VISIBLE);

                holder.fitChartTodayTotalResponseTime.setMinValue(0f);
                holder.fitChartTodayTotalResponseTime.setMaxValue(100f);

                holder.fitChart7DaysTotalResponseTime.setMinValue(0f);
                holder.fitChart7DaysTotalResponseTime.setMaxValue(100f);

                holder.fitChart30DaysTotalResponseTime.setMinValue(0f);
                holder.fitChart30DaysTotalResponseTime.setMaxValue(100f);

                holder.fitChartOverallTotalResponseTime.setMinValue(0f);
                holder.fitChartOverallTotalResponseTime.setMaxValue(100f);

                double maxTotalResponseTime = getTotalResponseTime();

                double totalResponseTimeToday = getTotalResponseTimeToday();
                double totalResponseTimeLast7Days = getTotalResponseTimeLast7Days();
                double totalResponseTimeLast30Days = getTotalResponseTimeLast30Days();
                double totalResponseTimeOverall = getTotalResponseTime();

                float percentageTotalResponseTimeToday = (float) (totalResponseTimeToday / maxTotalResponseTime);
                percentageTotalResponseTimeToday = (float) Math.round(percentageTotalResponseTimeToday * 100);

                float percentageTotalResponseTime7Days = (float) (totalResponseTimeLast7Days / maxTotalResponseTime);
                percentageTotalResponseTime7Days = (float) Math.round(percentageTotalResponseTime7Days * 100);

                float percentageTotalResponseTime30Days = (float) (totalResponseTimeLast30Days / maxTotalResponseTime);
                percentageTotalResponseTime30Days = (float) Math.round(percentageTotalResponseTime30Days * 100);

                float percentageTotalResponseTimeOverall = (float) (totalResponseTimeOverall / maxTotalResponseTime);
                percentageTotalResponseTimeOverall = (float) Math.round(percentageTotalResponseTimeOverall * 100);

                setValues(holder.fitChartTodayTotalResponseTime, holder.fitChart7DaysTotalResponseTime,
                        holder.fitChart30DaysTotalResponseTime, holder.fitChartOverallTotalResponseTime,
                        percentageTotalResponseTimeToday, percentageTotalResponseTime7Days,
                        percentageTotalResponseTime30Days, percentageTotalResponseTimeOverall,
                        R.color.ColorTodayTotalResponseTime, R.color.Color7DaysTotalResponseTime,
                        R.color.Color30DaysTotalResponseTime, R.color.ColorOverallTotalResponseTime);

                final float finalPercentageTotalResponseTimeToday = percentageTotalResponseTimeToday;
                final float finalPercentageTotalResponseTime7Days = percentageTotalResponseTime7Days;
                final float finalPercentageTotalResponseTime30Days = percentageTotalResponseTime30Days;
                final float finalPercentageTotalResponseTimeOverall = percentageTotalResponseTimeOverall;

                holder.relativeLayoutChartsTotalResponseTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsTotalResponseTime reached");
                        setValues(childViewHolder.fitChartTodayTotalResponseTime, childViewHolder.fitChart7DaysTotalResponseTime,
                                childViewHolder.fitChart30DaysTotalResponseTime, childViewHolder.fitChartOverallTotalResponseTime,
                                finalPercentageTotalResponseTimeToday, finalPercentageTotalResponseTime7Days,
                                finalPercentageTotalResponseTime30Days, finalPercentageTotalResponseTimeOverall,
                                R.color.ColorTodayTotalResponseTime, R.color.Color7DaysTotalResponseTime,
                                R.color.Color30DaysTotalResponseTime, R.color.ColorOverallTotalResponseTime);
                    }
                });

                holder.textViewTodayTotalResponseTime.setText("Today - "
                        + String.valueOf(percentageTotalResponseTimeToday) + " %");
                holder.textViewTodayTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewTodayTotalResponseTime.getContext(),
                        R.color.ColorTodayTotalResponseTime));

                holder.textView7DaysTotalResponseTime.setText("7 days - "
                        + String.valueOf(percentageTotalResponseTime7Days) + " %");
                holder.textView7DaysTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textView7DaysTotalResponseTime.getContext(),
                        R.color.Color7DaysTotalResponseTime));

                holder.textView30DaysTotalResponseTime.setText("30 days - "
                        + String.valueOf(percentageTotalResponseTime30Days) + " %");
                holder.textView30DaysTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textView30DaysTotalResponseTime.getContext(),
                        R.color.Color30DaysTotalResponseTime));

                holder.textViewOverallTotalResponseTime.setText("Overall - "
                        + String.valueOf(percentageTotalResponseTimeOverall) + " %");
                holder.textViewOverallTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewOverallTotalResponseTime.getContext(),
                        R.color.ColorOverallTotalResponseTime));


                holder.textViewValueTodayTotalResponseTime.setText("Today - "
                        + General.humanReadableTime(totalResponseTimeToday));
                holder.textViewValueTodayTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewValueTodayTotalResponseTime.getContext(),
                        R.color.ColorTodayTotalResponseTime));

                holder.textViewValue7DaysTotalResponseTime.setText("7 days - "
                        + General.humanReadableTime(totalResponseTimeLast7Days));
                holder.textViewValue7DaysTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewValue7DaysTotalResponseTime.getContext(),
                        R.color.Color7DaysTotalResponseTime));

                holder.textViewValue30DaysTotalResponseTime.setText("30 days - "
                        + General.humanReadableTime(totalResponseTimeLast30Days));
                holder.textViewValue30DaysTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewValue30DaysTotalResponseTime.getContext(),
                        R.color.Color30DaysTotalResponseTime));

                holder.textViewValueOverallTotalResponseTime.setText("Overall - "
                        + General.humanReadableTime(totalResponseTimeOverall));
                holder.textViewValueOverallTotalResponseTime.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallTotalResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewValueOverallTotalResponseTime.getContext(),
                        R.color.ColorOverallTotalResponseTime));
            }

            /*Used Count*/
            {
                holder.cardViewUsedCount.setBackgroundColor(ContextCompat.getColor(holder.cardViewUsedCount.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewUsedCount.setRadius(holder.cardViewUsedCount.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewUsedCount.setCardElevation(holder.cardViewUsedCount.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewUsedCount.setUseCompatPadding(false);

                holder.textViewUsedCount.setText("Used count");
                holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewUsedCount.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.relativeLayoutChartsUsedCount.setVisibility(View.VISIBLE);
                holder.linearLayoutUsedCount.setVisibility(View.VISIBLE);

                holder.fitChartTodayUsedCount.setMinValue(0f);
                holder.fitChartTodayUsedCount.setMaxValue(100f);

                holder.fitChart7DaysUsedCount.setMinValue(0f);
                holder.fitChart7DaysUsedCount.setMaxValue(100f);

                holder.fitChart30DaysUsedCount.setMinValue(0f);
                holder.fitChart30DaysUsedCount.setMaxValue(100f);

                holder.fitChartOverallUsedCount.setMinValue(0f);
                holder.fitChartOverallUsedCount.setMaxValue(100f);

                int maxUsedCount = getApiUsedCountTotal();

                int totalUsedCountToday = getApiUsedCountToday();
                int totalUsedCountLast7Days = getApiUsedCountLast7Days();
                int totalUsedCountLast30Days = getApiUsedCountLast30Days();
                int totalUsedCountOverall = getApiUsedCountTotal();

                float percentageUsedCountToday = (float) (totalUsedCountToday / maxUsedCount);
                percentageUsedCountToday = (float) Math.round(percentageUsedCountToday * 100);

                float percentageUsedCount7Days = (float) (totalUsedCountLast7Days / maxUsedCount);
                percentageUsedCount7Days = (float) Math.round(percentageUsedCount7Days * 100);

                float percentageUsedCount30Days = (float) (totalUsedCountLast30Days / maxUsedCount);
                percentageUsedCount30Days = (float) Math.round(percentageUsedCount30Days * 100);

                float percentageUsedCountOverall = (float) (totalUsedCountOverall / maxUsedCount);
                percentageUsedCountOverall = (float) Math.round(percentageUsedCountOverall * 100);

                setValues(holder.fitChartTodayUsedCount, holder.fitChart7DaysUsedCount,
                        holder.fitChart30DaysUsedCount, holder.fitChartOverallUsedCount,
                        percentageUsedCountToday, percentageUsedCount7Days,
                        percentageUsedCount30Days, percentageUsedCountOverall,
                        R.color.ColorTodayUsedCount, R.color.Color7DaysUsedCount,
                        R.color.Color30DaysUsedCount, R.color.ColorOverallUsedCount);

                final float finalPercentageUsedCountToday = percentageUsedCountToday;
                final float finalPercentageUsedCount7Days = percentageUsedCount7Days;
                final float finalPercentageUsedCount30Days = percentageUsedCount30Days;
                final float finalPercentageUsedCountOverall = percentageUsedCountOverall;

                holder.relativeLayoutChartsUsedCount.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "relativeLayoutChartsUsedCount reached");
                        setValues(childViewHolder.fitChartTodayUsedCount, childViewHolder.fitChart7DaysUsedCount,
                                childViewHolder.fitChart30DaysUsedCount, childViewHolder.fitChartOverallUsedCount,
                                finalPercentageUsedCountToday, finalPercentageUsedCount7Days,
                                finalPercentageUsedCount30Days, finalPercentageUsedCountOverall,
                                R.color.ColorTodayUsedCount, R.color.Color7DaysUsedCount,
                                R.color.Color30DaysUsedCount, R.color.ColorOverallUsedCount);
                    }
                });

                holder.textViewTodayUsedCount.setText("Today - " + String.valueOf(percentageUsedCountToday) + " %");
                holder.textViewTodayUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTodayUsedCount.setTextColor(ContextCompat.getColor(holder.textViewTodayUsedCount.getContext(),
                        R.color.ColorTodayUsedCount));

                holder.textView7DaysUsedCount.setText("7 days - " + String.valueOf(percentageUsedCount7Days) + " %");
                holder.textView7DaysUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView7DaysUsedCount.setTextColor(ContextCompat.getColor(holder.textView7DaysUsedCount.getContext(),
                        R.color.Color7DaysUsedCount));

                holder.textView30DaysUsedCount.setText("30 days - " + String.valueOf(percentageUsedCount30Days) + " %");
                holder.textView30DaysUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textView30DaysUsedCount.setTextColor(ContextCompat.getColor(holder.textView30DaysUsedCount.getContext(),
                        R.color.Color30DaysUsedCount));

                holder.textViewOverallUsedCount.setText("Overall - " + String.valueOf(percentageUsedCountOverall) + " %");
                holder.textViewOverallUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewOverallUsedCount.setTextColor(ContextCompat.getColor(holder.textViewOverallUsedCount.getContext(),
                        R.color.ColorOverallUsedCount));


                holder.textViewValueTodayUsedCount.setText("Today - " + String.valueOf(totalUsedCountToday));
                holder.textViewValueTodayUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueTodayUsedCount.setTextColor(ContextCompat.getColor(holder.textViewValueTodayUsedCount.getContext(),
                        R.color.ColorTodayUsedCount));

                holder.textViewValue7DaysUsedCount.setText("7 days - " + String.valueOf(totalUsedCountLast7Days));
                holder.textViewValue7DaysUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue7DaysUsedCount.setTextColor(ContextCompat.getColor(
                        holder.textViewValue7DaysUsedCount.getContext(),
                        R.color.Color7DaysUsedCount));

                holder.textViewValue30DaysUsedCount.setText("30 days - " + String.valueOf(totalUsedCountLast30Days));
                holder.textViewValue30DaysUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValue30DaysUsedCount.setTextColor(ContextCompat.getColor(
                        holder.textViewValue30DaysUsedCount.getContext(),
                        R.color.Color30DaysUsedCount));

                holder.textViewValueOverallUsedCount.setText("Overall - " + String.valueOf(totalUsedCountOverall));
                holder.textViewValueOverallUsedCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewValueOverallUsedCount.setTextColor(ContextCompat.getColor(
                        holder.textViewValueOverallUsedCount.getContext(),
                        R.color.ColorOverallUsedCount));
            }
        }
    }

    private void setValues(FitChart fitChartToday, FitChart fitChart7Days,
                           FitChart fitChart30Days, FitChart fitChartOverall,
                           float percentageAverageResponseSizeToday,
                           float percentageAverageResponseSize7Days,
                           float percentageAverageResponseSize30Days,
                           float percentageAverageResponseSizeOverall,
                           int colorTodayAverageResponseSize,
                           int color7DaysAverageResponseSize,
                           int color30DaysAverageResponseSize,
                           int colorOverallAverageResponseSize) {

        Collection<FitChartValue> valueToday = new ArrayList<>();
        valueToday.add(new FitChartValue(percentageAverageResponseSizeToday, ContextCompat.getColor(fitChartToday.getContext(),
                colorTodayAverageResponseSize)));
        fitChartToday.setValues(valueToday);

        Collection<FitChartValue> value7Days = new ArrayList<>();
        value7Days.add(new FitChartValue(percentageAverageResponseSize7Days, ContextCompat.getColor(fitChart7Days.getContext(),
                color7DaysAverageResponseSize)));
        fitChart7Days.setValues(value7Days);

        Collection<FitChartValue> value30Days = new ArrayList<>();
        value30Days.add(new FitChartValue(percentageAverageResponseSize30Days, ContextCompat.getColor(fitChart30Days.getContext(),
                color30DaysAverageResponseSize)));
        fitChart30Days.setValues(value30Days);

        Collection<FitChartValue> valueOverall = new ArrayList<>();
        valueOverall.add(new FitChartValue(percentageAverageResponseSizeOverall, ContextCompat.getColor(fitChartOverall.getContext(),
                colorOverallAverageResponseSize)));
        fitChartOverall.setValues(valueOverall);
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getUserAccountType() != null) {
            name = getUserAccountType();
            Log.v(TAG, "filter called! " + getUserAccountType().toLowerCase().trim().contains(constraint));
        }
        return (getUserAccountType() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;

        private TextView textViewApiName;


        private CardView cardViewResponseSize;
        private TextView textViewResponseSize;


        private LinearLayout linearLayoutMainAverageResponseSize;
        private TextView textViewTitleAverageResponseSize;
        private RelativeLayout relativeLayoutChartsAverageResponseSize;

        private FitChart fitChartOverallAverageResponseSize;
        private FitChart fitChart30DaysAverageResponseSize;
        private FitChart fitChart7DaysAverageResponseSize;
        private FitChart fitChartTodayAverageResponseSize;

        private TextView textViewTodayAverageResponseSize;
        private TextView textView7DaysAverageResponseSize;
        private TextView textView30DaysAverageResponseSize;
        private TextView textViewOverallAverageResponseSize;

        private LinearLayout linearLayoutAverageResponseSize;
        private TextView textViewValueTodayAverageResponseSize;
        private TextView textViewValue7DaysAverageResponseSize;
        private TextView textViewValue30DaysAverageResponseSize;
        private TextView textViewValueOverallAverageResponseSize;


        private LinearLayout linearLayoutMainHighestResponseSize;
        private TextView textViewTitleHighestResponseSize;
        private RelativeLayout relativeLayoutChartsHighestResponseSize;

        private FitChart fitChartOverallHighestResponseSize;
        private FitChart fitChart30DaysHighestResponseSize;
        private FitChart fitChart7DaysHighestResponseSize;
        private FitChart fitChartTodayHighestResponseSize;

        private TextView textViewTodayHighestResponseSize;
        private TextView textView7DaysHighestResponseSize;
        private TextView textView30DaysHighestResponseSize;
        private TextView textViewOverallHighestResponseSize;

        private LinearLayout linearLayoutHighestResponseSize;
        private TextView textViewValueTodayHighestResponseSize;
        private TextView textViewValue7DaysHighestResponseSize;
        private TextView textViewValue30DaysHighestResponseSize;
        private TextView textViewValueOverallHighestResponseSize;


        private LinearLayout linearLayoutMainLowestResponseSize;
        private TextView textViewTitleLowestResponseSize;
        private RelativeLayout relativeLayoutChartsLowestResponseSize;

        private FitChart fitChartOverallLowestResponseSize;
        private FitChart fitChart30DaysLowestResponseSize;
        private FitChart fitChart7DaysLowestResponseSize;
        private FitChart fitChartTodayLowestResponseSize;

        private TextView textViewTodayLowestResponseSize;
        private TextView textView7DaysLowestResponseSize;
        private TextView textView30DaysLowestResponseSize;
        private TextView textViewOverallLowestResponseSize;

        private LinearLayout linearLayoutLowestResponseSize;
        private TextView textViewValueTodayLowestResponseSize;
        private TextView textViewValue7DaysLowestResponseSize;
        private TextView textViewValue30DaysLowestResponseSize;
        private TextView textViewValueOverallLowestResponseSize;


        private LinearLayout linearLayoutMainTotalResponseSize;
        private TextView textViewTitleTotalResponseSize;
        private RelativeLayout relativeLayoutChartsTotalResponseSize;

        private FitChart fitChartOverallTotalResponseSize;
        private FitChart fitChart30DaysTotalResponseSize;
        private FitChart fitChart7DaysTotalResponseSize;
        private FitChart fitChartTodayTotalResponseSize;

        private TextView textViewTodayTotalResponseSize;
        private TextView textView7DaysTotalResponseSize;
        private TextView textView30DaysTotalResponseSize;
        private TextView textViewOverallTotalResponseSize;

        private LinearLayout linearLayoutTotalResponseSize;
        private TextView textViewValueTodayTotalResponseSize;
        private TextView textViewValue7DaysTotalResponseSize;
        private TextView textViewValue30DaysTotalResponseSize;
        private TextView textViewValueOverallTotalResponseSize;


        private CardView cardViewResponseTime;
        private TextView textViewResponseTime;


        private LinearLayout linearLayoutMainAverageResponseTime;
        private TextView textViewTitleAverageResponseTime;
        private RelativeLayout relativeLayoutChartsAverageResponseTime;

        private FitChart fitChartOverallAverageResponseTime;
        private FitChart fitChart30DaysAverageResponseTime;
        private FitChart fitChart7DaysAverageResponseTime;
        private FitChart fitChartTodayAverageResponseTime;

        private TextView textViewTodayAverageResponseTime;
        private TextView textView7DaysAverageResponseTime;
        private TextView textView30DaysAverageResponseTime;
        private TextView textViewOverallAverageResponseTime;

        private LinearLayout linearLayoutAverageResponseTime;
        private TextView textViewValueTodayAverageResponseTime;
        private TextView textViewValue7DaysAverageResponseTime;
        private TextView textViewValue30DaysAverageResponseTime;
        private TextView textViewValueOverallAverageResponseTime;


        private LinearLayout linearLayoutMainHighestResponseTime;
        private TextView textViewTitleHighestResponseTime;
        private RelativeLayout relativeLayoutChartsHighestResponseTime;

        private FitChart fitChartOverallHighestResponseTime;
        private FitChart fitChart30DaysHighestResponseTime;
        private FitChart fitChart7DaysHighestResponseTime;
        private FitChart fitChartTodayHighestResponseTime;

        private TextView textViewTodayHighestResponseTime;
        private TextView textView7DaysHighestResponseTime;
        private TextView textView30DaysHighestResponseTime;
        private TextView textViewOverallHighestResponseTime;

        private LinearLayout linearLayoutHighestResponseTime;
        private TextView textViewValueTodayHighestResponseTime;
        private TextView textViewValue7DaysHighestResponseTime;
        private TextView textViewValue30DaysHighestResponseTime;
        private TextView textViewValueOverallHighestResponseTime;


        private LinearLayout linearLayoutMainLowestResponseTime;
        private TextView textViewTitleLowestResponseTime;
        private RelativeLayout relativeLayoutChartsLowestResponseTime;

        private FitChart fitChartOverallLowestResponseTime;
        private FitChart fitChart30DaysLowestResponseTime;
        private FitChart fitChart7DaysLowestResponseTime;
        private FitChart fitChartTodayLowestResponseTime;

        private TextView textViewTodayLowestResponseTime;
        private TextView textView7DaysLowestResponseTime;
        private TextView textView30DaysLowestResponseTime;
        private TextView textViewOverallLowestResponseTime;

        private LinearLayout linearLayoutLowestResponseTime;
        private TextView textViewValueTodayLowestResponseTime;
        private TextView textViewValue7DaysLowestResponseTime;
        private TextView textViewValue30DaysLowestResponseTime;
        private TextView textViewValueOverallLowestResponseTime;


        private LinearLayout linearLayoutMainTotalResponseTime;
        private TextView textViewTitleTotalResponseTime;
        private RelativeLayout relativeLayoutChartsTotalResponseTime;

        private FitChart fitChartOverallTotalResponseTime;
        private FitChart fitChart30DaysTotalResponseTime;
        private FitChart fitChart7DaysTotalResponseTime;
        private FitChart fitChartTodayTotalResponseTime;

        private TextView textViewTodayTotalResponseTime;
        private TextView textView7DaysTotalResponseTime;
        private TextView textView30DaysTotalResponseTime;
        private TextView textViewOverallTotalResponseTime;

        private LinearLayout linearLayoutTotalResponseTime;
        private TextView textViewValueTodayTotalResponseTime;
        private TextView textViewValue7DaysTotalResponseTime;
        private TextView textViewValue30DaysTotalResponseTime;
        private TextView textViewValueOverallTotalResponseTime;


        private CardView cardViewUsedCount;
        private TextView textViewUsedCount;
        private RelativeLayout relativeLayoutChartsUsedCount;

        private FitChart fitChartOverallUsedCount;
        private FitChart fitChart30DaysUsedCount;
        private FitChart fitChart7DaysUsedCount;
        private FitChart fitChartTodayUsedCount;

        private TextView textViewTodayUsedCount;
        private TextView textView7DaysUsedCount;
        private TextView textView30DaysUsedCount;
        private TextView textViewOverallUsedCount;

        private LinearLayout linearLayoutUsedCount;
        private TextView textViewValueTodayUsedCount;
        private TextView textViewValue7DaysUsedCount;
        private TextView textViewValue30DaysUsedCount;
        private TextView textViewValueOverallUsedCount;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.textViewApiName = view.findViewById(R.id.text_view_api_name);

            this.cardViewResponseSize = view.findViewById(R.id.card_view_response_size);
            this.textViewResponseSize = view.findViewById(R.id.text_view_response_size);


            this.linearLayoutMainAverageResponseSize = view.findViewById(R.id.linear_layout_main_average_response_size);
            this.textViewTitleAverageResponseSize = view.findViewById(R.id.text_view_title_average_response_size);
            this.relativeLayoutChartsAverageResponseSize = view.findViewById(R.id.relative_layout_charts_average_response_size);

            this.fitChartOverallAverageResponseSize = view.findViewById(R.id.chart_overall_average_response_size);
            this.fitChart30DaysAverageResponseSize = view.findViewById(R.id.chart_30_days_average_response_size);
            this.fitChart7DaysAverageResponseSize = view.findViewById(R.id.chart_7_days_average_response_size);
            this.fitChartTodayAverageResponseSize = view.findViewById(R.id.chart_today_average_response_size);

            this.textViewTodayAverageResponseSize = view.findViewById(R.id.text_view_today_average_response_size);
            this.textView7DaysAverageResponseSize = view.findViewById(R.id.text_view_7_days_average_response_size);
            this.textView30DaysAverageResponseSize = view.findViewById(R.id.text_view_30_days_average_response_size);
            this.textViewOverallAverageResponseSize = view.findViewById(R.id.text_view_overall_average_response_size);

            this.linearLayoutAverageResponseSize = view.findViewById(R.id.linear_layout_average_response_size);
            this.textViewValueTodayAverageResponseSize = view.findViewById(R.id.text_view_value_today_average_response_size);
            this.textViewValue7DaysAverageResponseSize = view.findViewById(R.id.text_view_value_7_days_average_response_size);
            this.textViewValue30DaysAverageResponseSize = view.findViewById(R.id.text_view_value_30_days_average_response_size);
            this.textViewValueOverallAverageResponseSize = view.findViewById(R.id.text_view_value_overall_average_response_size);


            this.linearLayoutMainHighestResponseSize = view.findViewById(R.id.linear_layout_main_highest_response_size);
            this.textViewTitleHighestResponseSize = view.findViewById(R.id.text_view_title_highest_response_size);
            this.relativeLayoutChartsHighestResponseSize = view.findViewById(R.id.relative_layout_charts_highest_response_size);

            this.fitChartOverallHighestResponseSize = view.findViewById(R.id.chart_overall_highest_response_size);
            this.fitChart30DaysHighestResponseSize = view.findViewById(R.id.chart_30_days_highest_response_size);
            this.fitChart7DaysHighestResponseSize = view.findViewById(R.id.chart_7_days_highest_response_size);
            this.fitChartTodayHighestResponseSize = view.findViewById(R.id.chart_today_highest_response_size);

            this.textViewTodayHighestResponseSize = view.findViewById(R.id.text_view_today_highest_response_size);
            this.textView7DaysHighestResponseSize = view.findViewById(R.id.text_view_7_days_highest_response_size);
            this.textView30DaysHighestResponseSize = view.findViewById(R.id.text_view_30_days_highest_response_size);
            this.textViewOverallHighestResponseSize = view.findViewById(R.id.text_view_overall_highest_response_size);

            this.linearLayoutHighestResponseSize = view.findViewById(R.id.linear_layout_highest_response_size);
            this.textViewValueTodayHighestResponseSize = view.findViewById(R.id.text_view_value_today_highest_response_size);
            this.textViewValue7DaysHighestResponseSize = view.findViewById(R.id.text_view_value_7_days_highest_response_size);
            this.textViewValue30DaysHighestResponseSize = view.findViewById(R.id.text_view_value_30_days_highest_response_size);
            this.textViewValueOverallHighestResponseSize = view.findViewById(R.id.text_view_value_overall_highest_response_size);


            this.linearLayoutMainLowestResponseSize = view.findViewById(R.id.linear_layout_main_lowest_response_size);
            this.textViewTitleLowestResponseSize = view.findViewById(R.id.text_view_title_lowest_response_size);
            this.relativeLayoutChartsLowestResponseSize = view.findViewById(R.id.relative_layout_charts_lowest_response_size);

            this.fitChartOverallLowestResponseSize = view.findViewById(R.id.chart_overall_lowest_response_size);
            this.fitChart30DaysLowestResponseSize = view.findViewById(R.id.chart_30_days_lowest_response_size);
            this.fitChart7DaysLowestResponseSize = view.findViewById(R.id.chart_7_days_lowest_response_size);
            this.fitChartTodayLowestResponseSize = view.findViewById(R.id.chart_today_lowest_response_size);

            this.textViewTodayLowestResponseSize = view.findViewById(R.id.text_view_today_lowest_response_size);
            this.textView7DaysLowestResponseSize = view.findViewById(R.id.text_view_7_days_lowest_response_size);
            this.textView30DaysLowestResponseSize = view.findViewById(R.id.text_view_30_days_lowest_response_size);
            this.textViewOverallLowestResponseSize = view.findViewById(R.id.text_view_overall_lowest_response_size);

            this.linearLayoutLowestResponseSize = view.findViewById(R.id.linear_layout_lowest_response_size);
            this.textViewValueTodayLowestResponseSize = view.findViewById(R.id.text_view_value_today_lowest_response_size);
            this.textViewValue7DaysLowestResponseSize = view.findViewById(R.id.text_view_value_7_days_lowest_response_size);
            this.textViewValue30DaysLowestResponseSize = view.findViewById(R.id.text_view_value_30_days_lowest_response_size);
            this.textViewValueOverallLowestResponseSize = view.findViewById(R.id.text_view_value_overall_lowest_response_size);


            this.linearLayoutMainTotalResponseSize = view.findViewById(R.id.linear_layout_main_total_response_size);
            this.textViewTitleTotalResponseSize = view.findViewById(R.id.text_view_title_total_response_size);
            this.relativeLayoutChartsTotalResponseSize = view.findViewById(R.id.relative_layout_charts_total_response_size);

            this.fitChartOverallTotalResponseSize = view.findViewById(R.id.chart_overall_total_response_size);
            this.fitChart30DaysTotalResponseSize = view.findViewById(R.id.chart_30_days_total_response_size);
            this.fitChart7DaysTotalResponseSize = view.findViewById(R.id.chart_7_days_total_response_size);
            this.fitChartTodayTotalResponseSize = view.findViewById(R.id.chart_today_total_response_size);

            this.textViewTodayTotalResponseSize = view.findViewById(R.id.text_view_today_total_response_size);
            this.textView7DaysTotalResponseSize = view.findViewById(R.id.text_view_7_days_total_response_size);
            this.textView30DaysTotalResponseSize = view.findViewById(R.id.text_view_30_days_total_response_size);
            this.textViewOverallTotalResponseSize = view.findViewById(R.id.text_view_overall_total_response_size);

            this.linearLayoutTotalResponseSize = view.findViewById(R.id.linear_layout_total_response_size);
            this.textViewValueTodayTotalResponseSize = view.findViewById(R.id.text_view_value_today_total_response_size);
            this.textViewValue7DaysTotalResponseSize = view.findViewById(R.id.text_view_value_7_days_total_response_size);
            this.textViewValue30DaysTotalResponseSize = view.findViewById(R.id.text_view_value_30_days_total_response_size);
            this.textViewValueOverallTotalResponseSize = view.findViewById(R.id.text_view_value_overall_total_response_size);


            this.cardViewResponseTime = view.findViewById(R.id.card_view_response_time);
            this.textViewResponseTime = view.findViewById(R.id.text_view_response_time);


            this.linearLayoutMainAverageResponseTime = view.findViewById(R.id.linear_layout_main_average_response_time);
            this.textViewTitleAverageResponseTime = view.findViewById(R.id.text_view_title_average_response_time);
            this.relativeLayoutChartsAverageResponseTime = view.findViewById(R.id.relative_layout_charts_average_response_time);

            this.fitChartOverallAverageResponseTime = view.findViewById(R.id.chart_overall_average_response_time);
            this.fitChart30DaysAverageResponseTime = view.findViewById(R.id.chart_30_days_average_response_time);
            this.fitChart7DaysAverageResponseTime = view.findViewById(R.id.chart_7_days_average_response_time);
            this.fitChartTodayAverageResponseTime = view.findViewById(R.id.chart_today_average_response_time);

            this.textViewTodayAverageResponseTime = view.findViewById(R.id.text_view_today_average_response_time);
            this.textView7DaysAverageResponseTime = view.findViewById(R.id.text_view_7_days_average_response_time);
            this.textView30DaysAverageResponseTime = view.findViewById(R.id.text_view_30_days_average_response_time);
            this.textViewOverallAverageResponseTime = view.findViewById(R.id.text_view_overall_average_response_time);

            this.linearLayoutAverageResponseTime = view.findViewById(R.id.linear_layout_average_response_time);
            this.textViewValueTodayAverageResponseTime = view.findViewById(R.id.text_view_value_today_average_response_time);
            this.textViewValue7DaysAverageResponseTime = view.findViewById(R.id.text_view_value_7_days_average_response_time);
            this.textViewValue30DaysAverageResponseTime = view.findViewById(R.id.text_view_value_30_days_average_response_time);
            this.textViewValueOverallAverageResponseTime = view.findViewById(R.id.text_view_value_overall_average_response_time);


            this.linearLayoutMainHighestResponseTime = view.findViewById(R.id.linear_layout_main_highest_response_time);
            this.textViewTitleHighestResponseTime = view.findViewById(R.id.text_view_title_highest_response_time);
            this.relativeLayoutChartsHighestResponseTime = view.findViewById(R.id.relative_layout_charts_highest_response_time);

            this.fitChartOverallHighestResponseTime = view.findViewById(R.id.chart_overall_highest_response_time);
            this.fitChart30DaysHighestResponseTime = view.findViewById(R.id.chart_30_days_highest_response_time);
            this.fitChart7DaysHighestResponseTime = view.findViewById(R.id.chart_7_days_highest_response_time);
            this.fitChartTodayHighestResponseTime = view.findViewById(R.id.chart_today_highest_response_time);

            this.textViewTodayHighestResponseTime = view.findViewById(R.id.text_view_today_highest_response_time);
            this.textView7DaysHighestResponseTime = view.findViewById(R.id.text_view_7_days_highest_response_time);
            this.textView30DaysHighestResponseTime = view.findViewById(R.id.text_view_30_days_highest_response_time);
            this.textViewOverallHighestResponseTime = view.findViewById(R.id.text_view_overall_highest_response_time);

            this.linearLayoutHighestResponseTime = view.findViewById(R.id.linear_layout_highest_response_time);
            this.textViewValueTodayHighestResponseTime = view.findViewById(R.id.text_view_value_today_highest_response_time);
            this.textViewValue7DaysHighestResponseTime = view.findViewById(R.id.text_view_value_7_days_highest_response_time);
            this.textViewValue30DaysHighestResponseTime = view.findViewById(R.id.text_view_value_30_days_highest_response_time);
            this.textViewValueOverallHighestResponseTime = view.findViewById(R.id.text_view_value_overall_highest_response_time);


            this.linearLayoutMainLowestResponseTime = view.findViewById(R.id.linear_layout_main_lowest_response_time);
            this.textViewTitleLowestResponseTime = view.findViewById(R.id.text_view_title_lowest_response_time);
            this.relativeLayoutChartsLowestResponseTime = view.findViewById(R.id.relative_layout_charts_lowest_response_time);

            this.fitChartOverallLowestResponseTime = view.findViewById(R.id.chart_overall_lowest_response_time);
            this.fitChart30DaysLowestResponseTime = view.findViewById(R.id.chart_30_days_lowest_response_time);
            this.fitChart7DaysLowestResponseTime = view.findViewById(R.id.chart_7_days_lowest_response_time);
            this.fitChartTodayLowestResponseTime = view.findViewById(R.id.chart_today_lowest_response_time);

            this.textViewTodayLowestResponseTime = view.findViewById(R.id.text_view_today_lowest_response_time);
            this.textView7DaysLowestResponseTime = view.findViewById(R.id.text_view_7_days_lowest_response_time);
            this.textView30DaysLowestResponseTime = view.findViewById(R.id.text_view_30_days_lowest_response_time);
            this.textViewOverallLowestResponseTime = view.findViewById(R.id.text_view_overall_lowest_response_time);

            this.linearLayoutLowestResponseTime = view.findViewById(R.id.linear_layout_lowest_response_time);
            this.textViewValueTodayLowestResponseTime = view.findViewById(R.id.text_view_value_today_lowest_response_time);
            this.textViewValue7DaysLowestResponseTime = view.findViewById(R.id.text_view_value_7_days_lowest_response_time);
            this.textViewValue30DaysLowestResponseTime = view.findViewById(R.id.text_view_value_30_days_lowest_response_time);
            this.textViewValueOverallLowestResponseTime = view.findViewById(R.id.text_view_value_overall_lowest_response_time);


            this.linearLayoutMainTotalResponseTime = view.findViewById(R.id.linear_layout_main_total_response_time);
            this.textViewTitleTotalResponseTime = view.findViewById(R.id.text_view_title_total_response_time);
            this.relativeLayoutChartsTotalResponseTime = view.findViewById(R.id.relative_layout_charts_total_response_time);

            this.fitChartOverallTotalResponseTime = view.findViewById(R.id.chart_overall_total_response_time);
            this.fitChart30DaysTotalResponseTime = view.findViewById(R.id.chart_30_days_total_response_time);
            this.fitChart7DaysTotalResponseTime = view.findViewById(R.id.chart_7_days_total_response_time);
            this.fitChartTodayTotalResponseTime = view.findViewById(R.id.chart_today_total_response_time);

            this.textViewTodayTotalResponseTime = view.findViewById(R.id.text_view_today_total_response_time);
            this.textView7DaysTotalResponseTime = view.findViewById(R.id.text_view_7_days_total_response_time);
            this.textView30DaysTotalResponseTime = view.findViewById(R.id.text_view_30_days_total_response_time);
            this.textViewOverallTotalResponseTime = view.findViewById(R.id.text_view_overall_total_response_time);

            this.linearLayoutTotalResponseTime = view.findViewById(R.id.linear_layout_total_response_time);
            this.textViewValueTodayTotalResponseTime = view.findViewById(R.id.text_view_value_today_total_response_time);
            this.textViewValue7DaysTotalResponseTime = view.findViewById(R.id.text_view_value_7_days_total_response_time);
            this.textViewValue30DaysTotalResponseTime = view.findViewById(R.id.text_view_value_30_days_total_response_time);
            this.textViewValueOverallTotalResponseTime = view.findViewById(R.id.text_view_value_overall_total_response_time);


            this.cardViewUsedCount = view.findViewById(R.id.card_view_used_count);
            this.textViewUsedCount = view.findViewById(R.id.text_view_used_count);
            this.relativeLayoutChartsUsedCount = view.findViewById(R.id.relative_layout_charts_used_count);

            this.fitChartOverallUsedCount = view.findViewById(R.id.chart_overall_used_count);
            this.fitChart30DaysUsedCount = view.findViewById(R.id.chart_30_days_used_count);
            this.fitChart7DaysUsedCount = view.findViewById(R.id.chart_7_days_used_count);
            this.fitChartTodayUsedCount = view.findViewById(R.id.chart_today_used_count);

            this.textViewTodayUsedCount = view.findViewById(R.id.text_view_today_used_count);
            this.textView7DaysUsedCount = view.findViewById(R.id.text_view_7_days_used_count);
            this.textView30DaysUsedCount = view.findViewById(R.id.text_view_30_days_used_count);
            this.textViewOverallUsedCount = view.findViewById(R.id.text_view_overall_used_count);

            this.linearLayoutUsedCount = view.findViewById(R.id.linear_layout_used_count);
            this.textViewValueTodayUsedCount = view.findViewById(R.id.text_view_value_today_used_count);
            this.textViewValue7DaysUsedCount = view.findViewById(R.id.text_view_value_7_days_used_count);
            this.textViewValue30DaysUsedCount = view.findViewById(R.id.text_view_value_30_days_used_count);
            this.textViewValueOverallUsedCount = view.findViewById(R.id.text_view_value_overall_used_count);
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
        return "ApiStatsSubItem[" + super.toString() + "]";
    }

}