package in.thinktek.aayaa.viewholder.guest;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.fees.CreateEditViewFeeCourseYearlyActivity;
import in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolCoursesOfferedActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolCoursesAndFeesSubItem extends GuestSchoolCoursesAndFeesAbstractModelItem<GuestSchoolCoursesAndFeesSubItem.ChildViewHolder>
        implements ISectionable<GuestSchoolCoursesAndFeesSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = GuestSchoolCoursesAndFeesSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public GuestSchoolCoursesAndFeesSubItem(String id) {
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
        return R.layout.list_item_guest_school_fees;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            if(position == 0){
                CardView.LayoutParams params = new CardView.LayoutParams(
                        CardView.LayoutParams.MATCH_PARENT,
                        CardView.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(12, 12, 12, 12);
                holder.cardViewRootLayout.setLayoutParams(params);
            }

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getIsPlan() > 0) {
                holder.textViewFeeTitle.setText(getCourseYearTitle());
            } else {
                holder.textViewFeeTitle.setText(getCourseTitle());
            }

            holder.textViewFeeTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewDateTag.setText("Last updated " + getLastUpdated());
            holder.textViewDateTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateTag.setTextColor(ContextCompat.getColor(holder.textViewDateTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTotalAmount.setText("Total - " + getTotalPostTax());
            holder.textViewTotalAmount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTotalAmount.setTextColor(ContextCompat.getColor(holder.textViewTotalAmount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsPlan() > 0) {
                holder.linearLayoutIsPlan.setVisibility(View.VISIBLE);
                if (getHasInstallments() > 0) {
                    holder.linearLayoutInstallments.setVisibility(View.VISIBLE);

                    holder.textViewHasInstallments.setText("Has installments - Yes");
                    holder.textViewHasInstallments.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewHasInstallments.setTextColor(
                            ContextCompat.getColor(holder.textViewHasInstallments.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewNumberOfInstallments.setText("Number of installments - " + getNumberOfInstallments());
                    holder.textViewNumberOfInstallments.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNumberOfInstallments.setTextColor(
                            ContextCompat.getColor(holder.textViewNumberOfInstallments.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewNumberOfDaysBetweenInstallments.setText(
                            "Number of days between installments - " + getNumberOfDaysBetweenInstallments());
                    holder.textViewNumberOfDaysBetweenInstallments.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewNumberOfDaysBetweenInstallments.setTextColor(
                            ContextCompat.getColor(holder.textViewNumberOfDaysBetweenInstallments.getContext(),
                            ColorProvider.ColorPrimaryText()));
                } else {
                    holder.linearLayoutInstallments.setVisibility(View.GONE);
                }

                holder.textViewFeeAmtTitle.setText("Base fee - ");
                holder.textViewFeeAmtTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFeeAmtTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeAmtTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewFeeAmt.setText(String.valueOf(getTotalPreTaxCost()));
                holder.textViewFeeAmt.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFeeAmt.setTextColor(ContextCompat.getColor(holder.textViewFeeAmt.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTaxTitle.setText("Tax - " + getTaxTitle() + "( " + String.valueOf(getTaxRate()) + " %)");
                holder.textViewTaxTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTaxTitle.setTextColor(ContextCompat.getColor(holder.textViewTaxTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTaxAmt.setText(String.valueOf(getTaxCost()));
                holder.textViewTaxAmt.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTaxAmt.setTextColor(ContextCompat.getColor(holder.textViewTaxAmt.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewPlanTitle.setText("Plan title - " + getPlanTitle());
                holder.textViewPlanTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPlanTitle.setTextColor(ContextCompat.getColor(holder.textViewPlanTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDescription.setText("Description - " + getPlanDescription());
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.linearLayoutIsPlan.setVisibility(View.GONE);
            }
        }

        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin") ||
                USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
            if (getIsPlan() > 0) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewFeeCourseYearlyActivity.class);
                        launchNewIntent.putExtra("prime_school_fee_plan_id", getCoursesOfferedPrimeSchoolFeePlanId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getPlanTitle());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            } else {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolCoursesOfferedActivity.class);
                        launchNewIntent.putExtra("course_offered_id", getCoursesOfferedPrimeSchoolFeePlanId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getCourseTitle());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getCourseYearTitle() != null && getCourseYearTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewFeeTitle, getCourseYearTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if(getCourseTitle() != null && getCourseTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewFeeTitle, getCourseTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        if (getIsPlan() > 0) {
            String name = "";
            if (getCourseYearTitle() != null) {
                name = getCourseYearTitle();
                Log.v(TAG, "filter called! " + getCourseYearTitle().toLowerCase().trim().contains(constraint));
            }
            return (getCourseYearTitle() != null && name.toLowerCase().trim().contains(constraint));
        } else {
            String name = "";
            if (getCourseTitle() != null) {
                name = getCourseTitle();
                Log.v(TAG, "filter called! " + getCourseTitle().toLowerCase().trim().contains(constraint));
            }
            return (getCourseTitle() != null && name.toLowerCase().trim().contains(constraint));
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;
        private TextView textViewNumberOfDaysBetweenInstallments, textViewFeeAmtTitle,
                textViewFeeAmt, textViewTaxTitle, textViewTaxAmt, textViewNumberOfInstallments, textViewDescription,
                textViewPlanTitle;

        private TextView textViewFeeTitle;
        private TextView textViewDateTag;

        private TextView textViewTotalAmount;

        private LinearLayout linearLayoutIsPlan;
        private LinearLayout linearLayoutInstallments;
        private LinearLayout linearLayoutFeeDetails;

        private TextView textViewHasInstallments;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);


            this.textViewFeeTitle = view.findViewById(R.id.text_view_fee_title);
            this.textViewDateTag = view.findViewById(R.id.text_view_date_tag);


            this.textViewTotalAmount = view.findViewById(R.id.text_view_total_amount);

            this.linearLayoutIsPlan = view.findViewById(R.id.linear_layout_is_plan);
            this.linearLayoutInstallments = view.findViewById(R.id.linear_layout_installments);

            this.textViewHasInstallments = view.findViewById(R.id.text_view_has_installments);
            this.textViewNumberOfInstallments = view.findViewById(R.id.text_view_number_of_installments);
            this.textViewNumberOfDaysBetweenInstallments = view.findViewById(R.id.text_view_number_of_days_between_installments);

            this.linearLayoutFeeDetails = view.findViewById(R.id.linear_layout_fee_details);

            this.textViewFeeAmtTitle = view.findViewById(R.id.text_view_fee_amt_title);
            this.textViewFeeAmt = view.findViewById(R.id.text_view_fee_amt);

            this.textViewTaxTitle = view.findViewById(R.id.text_view_tax_title);
            this.textViewTaxAmt = view.findViewById(R.id.text_view_tax_amt);

            this.textViewPlanTitle = view.findViewById(R.id.text_view_plan_title);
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
        return "FeesPendingSimpleItem[" + super.toString() + "]";
    }

}