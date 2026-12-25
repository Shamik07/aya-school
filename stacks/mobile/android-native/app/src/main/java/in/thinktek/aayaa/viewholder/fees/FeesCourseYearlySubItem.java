package in.thinktek.aayaa.viewholder.fees;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.fees.CreateEditViewFeeCourseYearlyActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesCourseYearlySubItem extends FeesCourseYearlyAbstractModelItem<FeesCourseYearlySubItem.ChildViewHolder>
        implements ISectionable<FeesCourseYearlySubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeesCourseYearlySubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public FeesCourseYearlySubItem(String id) {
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
        return R.layout.list_item_fees_course_yearly;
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
            holder.cardViewFeeCourseYearly.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewFeeCourseYearly.getVisibility() == View.VISIBLE) {
            holder.cardViewFeeCourseYearly.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewFeeCourseYearly.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewFeeCourseYearly.setRadius(holder.cardViewFeeCourseYearly.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewFeeCourseYearly.setCardElevation(holder.cardViewFeeCourseYearly.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewFeeCourseYearly.setUseCompatPadding(false);

            holder.textViewPlanTitle.setText(getPlanTitle());
            holder.textViewPlanTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewPlanTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewPlanTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewFeeTotalAmount.setText("Total - " + getTotalPostTax() + " ₹");
            holder.textViewFeeTotalAmount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeeTotalAmount.setTextColor(ContextCompat.getColor(
                    holder.textViewFeeTotalAmount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsPublic() > 0) {
                holder.textViewIsPublic.setText("Is public - Yes");
            } else {
                holder.textViewIsPublic.setText("Is public - No");
            }
            holder.textViewIsPublic.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsPublic.setTextColor(ContextCompat.getColor(
                    holder.textViewIsPublic.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFeeAmtTitle.setText("Base fee - ");
            holder.textViewFeeAmtTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeeAmtTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewFeeAmtTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFeeAmt.setText(getTotalPreTaxCost() + " ₹");
            holder.textViewFeeAmt.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeeAmt.setTextColor(ContextCompat.getColor(
                    holder.textViewFeeAmt.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTaxTitle.setText("Tax - " + getTaxTitle() + "( " + getTaxRate() + " %)");
            holder.textViewTaxTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewTaxTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTaxAmt.setText(getTaxCost() + " ₹");
            holder.textViewTaxAmt.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxAmt.setTextColor(ContextCompat.getColor(
                    holder.textViewTaxAmt.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewLastUpdate.setText("Last updated - " + getDateCreated());
            holder.textViewLastUpdate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastUpdate.setTextColor(ContextCompat.getColor(
                    holder.textViewLastUpdate.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getHasInstallments() > 0) {
                holder.textViewNumberOfInstallments.setVisibility(View.VISIBLE);
                holder.textViewDaysBetweenInstallments.setVisibility(View.VISIBLE);

                holder.textViewNumberOfInstallments.setText("Number of installments - "
                        + getNumberOfInstallments());
                holder.textViewNumberOfInstallments.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfInstallments.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfInstallments.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDaysBetweenInstallments.setText("Days between installments - "
                        + getNumberOfDaysBetweenInstallments());
                holder.textViewDaysBetweenInstallments.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDaysBetweenInstallments.setTextColor(ContextCompat.getColor(
                        holder.textViewDaysBetweenInstallments.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewNumberOfInstallments.setVisibility(View.GONE);
                holder.textViewDaysBetweenInstallments.setVisibility(View.GONE);
            }

            holder.textViewNumberOfStudents.setText("Number of students - " + getNumberOfStudents());
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfPaidStudents.setText("Number of paid students - "
                    + getNumberOfPaidStudents());
            holder.textViewNumberOfPaidStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfPaidStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfPaidStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDescription.setText("Description - " + getPlanDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));
        }

        if (USER_SUB_ACCOUNT_TYPE.equals("SchoolAdmin")) {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewFeeCourseYearlyActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getPlanTitle());
                    launchNewIntent.putExtra("prime_school_fee_plan_id", getPrimeSchoolFeePlanId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getPlanTitle() != null && getPlanTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewPlanTitle, getPlanTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getPlanTitle() != null) {
            name = getPlanTitle();
            Log.v(TAG, "filter called! " + getPlanTitle().toLowerCase().trim().contains(constraint));
        }
        return (getPlanTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {
        private CardView cardViewFeeCourseYearly;
        private TextView textViewPlanTitle;
        private TextView textViewFeeTotalAmount;
        private TextView textViewFeeAmtTitle;
        private TextView textViewFeeAmt;
        private TextView textViewTaxTitle;
        private TextView textViewTaxAmt;

        private TextView textViewLastUpdate;
        private TextView textViewIsPublic;
        private TextView textViewNumberOfInstallments;
        private TextView textViewDaysBetweenInstallments;
        private TextView textViewNumberOfStudents;
        private TextView textViewNumberOfPaidStudents;

        private TextView textViewDescription;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewFeeCourseYearly = view.findViewById(R.id.root_layout);

            this.textViewPlanTitle = view.findViewById(R.id.text_view_plan_title);
            this.textViewFeeTotalAmount = view.findViewById(R.id.text_view_total_amount);

            this.textViewFeeAmtTitle = view.findViewById(R.id.text_view_fee_amt_title);
            this.textViewFeeAmt = view.findViewById(R.id.text_view_fee_amt);

            this.textViewTaxTitle = view.findViewById(R.id.text_view_tax_title);
            this.textViewTaxAmt = view.findViewById(R.id.text_view_tax_amt);

            this.textViewLastUpdate = view.findViewById(R.id.text_view_last_updated);
            this.textViewIsPublic = view.findViewById(R.id.text_view_is_public);

            this.textViewNumberOfInstallments = view.findViewById(R.id.text_view_number_of_installments);
            this.textViewDaysBetweenInstallments = view.findViewById(R.id.text_view_days_between_installments);

            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);
            this.textViewNumberOfPaidStudents = view.findViewById(R.id.text_view_number_of_paid_students);

            this.textViewDescription = view.findViewById(R.id.text_view_description);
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
        return "FeesCourseYearlySubItem[" + super.toString() + "]";
    }

}