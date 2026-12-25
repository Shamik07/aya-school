package in.thinktek.aayaa.viewholder.evaluate.employee;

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
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.EmployeePerformanceReviewsListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EmployeePerformanceReviewMonthsSubItem extends EmployeePerformanceReviewMonthsAbstractModelItem<EmployeePerformanceReviewMonthsSubItem.ChildViewHolder>
        implements ISectionable<EmployeePerformanceReviewMonthsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EmployeePerformanceReviewMonthsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public EmployeePerformanceReviewMonthsSubItem(String id) {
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
        return R.layout.list_item_employee_performance_review_month;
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
            holder.linearLayoutRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewTitle.setText(getTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewTotalReviews.setText("Total reviews - " + String.valueOf(getTotalNumberOfReview()));
            holder.textViewTotalReviews.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTotalReviews.setTextColor(ContextCompat.getColor(holder.textViewTotalReviews.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsCompleted() > 0) {
                holder.linearLayoutPendingReviews.setVisibility(View.GONE);
                holder.imageViewComplete.setImageDrawable((ContextCompat.getDrawable(holder.imageViewComplete.getContext(),
                        R.drawable.ic_request_approved_24dp)));
            } else {
                holder.linearLayoutPendingReviews.setVisibility(View.VISIBLE);

                holder.textViewPendingReviewsTag.setVisibility(View.VISIBLE);
                holder.textViewPendingReviewsTag.setText("Pending reviews - ");
                holder.textViewPendingReviewsTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPendingReviewsTag.setTextColor(ContextCompat.getColor(holder.textViewPendingReviewsTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewPendingReviewsCount.setVisibility(View.VISIBLE);
                holder.textViewPendingReviewsCount.setText(String.valueOf(getTotalNumberOfReviewPending()));
                holder.textViewPendingReviewsCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewPendingReviewsCount.setTextColor(ContextCompat.getColor(holder.textViewPendingReviewsCount.getContext(),
                        R.color.ColorWhite));
                holder.textViewPendingReviewsCount.setBackground(ContextCompat.getDrawable(holder.textViewPendingReviewsCount.getContext(),
                        R.drawable.circle_attendance_absent));

                holder.imageViewComplete.setImageDrawable((ContextCompat.getDrawable(holder.imageViewComplete.getContext(),
                        R.drawable.ic_warning_yellow_24dp)));
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
            holder.textViewAbb.setVisibility(View.VISIBLE);

            holder.textViewAbb.setText(getMonthTag());
            holder.textViewAbb.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewAbb.setBackground(ContextCompat.getDrawable(holder.textViewAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), EmployeePerformanceReviewsListActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getTitle());
                launchNewIntent.putExtra("employee_monthly_review_id", getEmployeeMonthlyReviewId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getTitle() != null) {
            name = getTitle();
            Log.v(TAG, "filter called! " + getTitle().toLowerCase().trim().contains(constraint));
        }
        return (getTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewTitle, textViewTotalReviews, textViewPendingReviewsTag, textViewPendingReviewsCount, textViewAbb;
        private RelativeLayout relativeLayoutInnerTextViewAbb;
        private LinearLayout linearLayoutRootLayout, linearLayoutPendingReviews;
        public Context mContext;
        private ImageView imageViewComplete;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewAbb = view.findViewById(R.id.text_view_abb);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewTotalReviews = view.findViewById(R.id.text_view_total_reviews);

            this.linearLayoutPendingReviews = view.findViewById(R.id.linear_layout_pending_reviews);
            this.textViewPendingReviewsTag = view.findViewById(R.id.text_view_pending_reviews_count_tag);
            this.textViewPendingReviewsCount = view.findViewById(R.id.text_view_pending_reviews_count);

            this.imageViewComplete = view.findViewById(R.id.image_view_complete);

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
        return "EmployeePerformanceReviewSubItem[" + super.toString() + "]";
    }

}