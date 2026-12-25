package in.thinktek.aayaa.viewholder.finance;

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
import in.thinktek.aayaa.ui.activity.list.finances.SalaryListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SalaryMonthsSubItem extends SalaryMonthsAbstractModelItem<SalaryMonthsSubItem.ChildViewHolder>
        implements ISectionable<SalaryMonthsSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = SalaryMonthsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public SalaryMonthsSubItem(String id) {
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
        return R.layout.list_item_salary_months;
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
                    FlexibleUtils.highlightText(holder.textViewMonth, getForTheMonthOf(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayoutRequest.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayoutRequest.getVisibility() == View.VISIBLE) {
            holder.rootLayoutRequest.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayoutRequest.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewMonth.setText(getForTheMonthOf());
            holder.textViewMonth.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewMonth.setTextColor(ContextCompat.getColor(holder.textViewMonth.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewDateSalaryReleased.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateSalaryReleased.setTextColor(ContextCompat.getColor(
                    holder.textViewDateSalaryReleased.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewUploadedCountTag.setText("Uploaded");
            holder.textViewPendingCountTag.setText("Pending");

            holder.textViewUploadedCount.setText(String.valueOf(getTotalNumberOfSalaryUploadedEmployees()));
            holder.textViewUploadedCount.setBackground(ContextCompat.getDrawable(
                    holder.textViewUploadedCount.getContext(),R.drawable.circle_attendance_present));
            holder.textViewUploadedCount.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.textViewPendingCount.setText(String.valueOf(getTotalNumberOfEmployees() - getTotalNumberOfSalaryUploadedEmployees()));
            holder.textViewPendingCount.setBackground(ContextCompat.getDrawable(
                    holder.textViewPendingCount.getContext(),R.drawable.circle_attendance_absent));
            holder.textViewPendingCount.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.textViewUploadedCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPendingCountTag.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.textViewUploadedCountTag.setTextColor(ContextCompat.getColor(
                    holder.textViewUploadedCountTag.getContext(), ColorProvider.ColorPrimaryText()));
            holder.textViewPendingCountTag.setTextColor(ContextCompat.getColor(
                    holder.textViewPendingCountTag.getContext(), ColorProvider.ColorPrimaryText()));

            if (getIsUpload() > 0) {
                if (getIsReleased() > 0) {
                    holder.textViewDateSalaryReleased.setVisibility(View.VISIBLE);
                    holder.textViewDateSalaryReleased.setText(getDateSalaryReleased());

                    holder.imageViewReleased.setVisibility(View.VISIBLE);
                    holder.imageViewReleased.setImageDrawable(ContextCompat.getDrawable(
                            holder.imageViewReleased.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    holder.textViewDateSalaryReleased.setVisibility(View.GONE);

                    holder.imageViewReleased.setVisibility(View.VISIBLE);
                    holder.imageViewReleased.setImageDrawable(ContextCompat.getDrawable(
                            holder.imageViewReleased.getContext(),
                            R.drawable.ic_warning_yellow_24dp));
                }
            } else {
                holder.imageViewReleased.setVisibility(View.GONE);
                holder.textViewDateSalaryReleased.setVisibility(View.GONE);
            }


            holder.textViewDateSalaryReleased.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateSalaryReleased.setTextColor(ContextCompat.getColor(
                    holder.textViewDateSalaryReleased.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMonth.setText(getForTheMonthOf());
            holder.textViewMonth.setTextColor(ContextCompat.getColor(holder.textViewMonth.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.relativeLayoutInnerTextViewMonthAbb.setVisibility(View.VISIBLE);
            holder.textViewMonthAbb.setVisibility(View.VISIBLE);

            holder.textViewMonthAbb.setText(getForTheMonthOfAbb());
            holder.textViewMonthAbb.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewMonthAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewMonthAbb.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewMonthAbb.setBackground(ContextCompat.getDrawable(holder.textViewMonthAbb.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), SalaryListActivity.class);
                    launchNewIntent.putExtra("select_id", getSalaryMonthId());
                    launchNewIntent.putExtra("is_released", getIsReleased());
                    launchNewIntent.putExtra("is_uploaded", getIsUpload());
                    launchNewIntent.putExtra("activity_title", "Salaries of employees for the month of "+getForTheMonthOf());
                    launchNewIntent.putExtra("type", "month");
                    view.getContext().startActivity(launchNewIntent);
                    //((Activity) view.getContext()).finish();
                }
            });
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

        private LinearLayout rootLayoutRequest, linearLayoutCount;
        private RelativeLayout relativeLayoutInnerTextViewMonthAbb;
        private TextView textViewMonthAbb, textViewMonth,
                textViewDateSalaryReleased;
        private ImageView imageViewReleased;
        private View viewDivider;

        private TextView textViewUploadedCountTag, textViewUploadedCount,
                textViewPendingCountTag, textViewPendingCount;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayoutRequest = view.findViewById(R.id.root_layout);

            this.relativeLayoutInnerTextViewMonthAbb = view.findViewById(R.id.relative_layout_inner_text_view_month_abb);
            this.textViewMonthAbb = view.findViewById(R.id.text_view_month_abb);

            this.textViewMonth = view.findViewById(R.id.text_view_month);
            this.textViewDateSalaryReleased = view.findViewById(R.id.text_view_date_salary_released);

            this.linearLayoutCount =  view.findViewById(R.id.linear_layout_count);
            this.textViewUploadedCountTag =  view.findViewById(R.id.text_view_uploaded_count_tag);
            this.textViewUploadedCount = view.findViewById(R.id.text_view_uploaded_count);
            this.textViewPendingCountTag = view.findViewById(R.id.text_view_pending_count_tag);
            this.textViewPendingCount = view.findViewById(R.id.text_view_pending_count);

            this.imageViewReleased = view.findViewById(R.id.image_view_released);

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
        return "SalaryMonthsSubItem[" + super.toString() + "]";
    }

}