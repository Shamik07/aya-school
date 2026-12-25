package in.thinktek.aayaa.viewholder.fees;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesPaidSimpleItem extends FeesPaidAbstractModelItem<FeesPaidSimpleItem.ParentViewHolder>
        implements IFlexible<FeesPaidSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = FeesPaidSimpleItem.class.getSimpleName();

    public FeesPaidSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_fees_school_paid;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.cardViewFeesPaid.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewFeesPaid.getVisibility() == View.VISIBLE) {
            holder.cardViewFeesPaid.setBackgroundColor(ContextCompat.getColor(holder.cardViewFeesPaid.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewFeesPaid.setRadius(holder.cardViewFeesPaid.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewFeesPaid.setCardElevation(holder.cardViewFeesPaid.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewFeesPaid.setUseCompatPadding(false);

            holder.textViewFeeTitle.setText(getTitle());
            holder.textViewFeeTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewTotalAmount.setText("Total amount - " + getTotalPostTax());
            holder.textViewTotalAmount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTotalAmount.setTextColor(ContextCompat.getColor(holder.textViewTotalAmount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsCompulsory() > 0) {
                holder.textViewCompulsory.setText("Is compulsory - Yes");
            } else {
                holder.textViewCompulsory.setText("Is compulsory - No");
            }
            holder.textViewCompulsory.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCompulsory.setTextColor(ContextCompat.getColor(holder.textViewCompulsory.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFeeAmtTitle.setText("Base fee - ");
            holder.textViewFeeAmtTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeeAmtTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeAmtTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFeeAmt.setText(getTotalPreTax() + " ₹");
            holder.textViewFeeAmt.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeeAmt.setTextColor(ContextCompat.getColor(holder.textViewFeeAmt.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTaxTitle.setText("Tax - " + getTaxTitle() + "( " + getTaxRate() + " %)");
            holder.textViewTaxTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxTitle.setTextColor(ContextCompat.getColor(holder.textViewTaxTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTaxAmt.setText(getTaxAmount() + " ₹");
            holder.textViewTaxAmt.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxAmt.setTextColor(ContextCompat.getColor(holder.textViewTaxAmt.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDueDate.setText("Due date - " + getDateExpiry());
            holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewPaidDate.setText("Paid date - " + getDatePaid());
            holder.textViewPaidDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPaidDate.setTextColor(ContextCompat.getColor(holder.textViewPaidDate.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if ((getHasLateFee()) > 0) {
                holder.textViewLateFeeTitle.setText("Late fee (Applicable!) - ");
                holder.textViewLateFeeAmount.setText(getLateFee() + " ₹");

                holder.textViewLateFeeTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLateFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewLateFeeTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLateFeeAmount.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLateFeeAmount.setTextColor(ContextCompat.getColor(holder.textViewLateFeeTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewLateFeeTitle.setVisibility(View.GONE);
                holder.textViewLateFeeAmount.setVisibility(View.GONE);
            }

            holder.textViewPaidBy.setText("Paid/Collected by - ");
            holder.textViewPaidBy.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPaidBy.setTextColor(ContextCompat.getColor(holder.textViewPaidBy.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewPaidByTitle.setText(getFeePaidByUserName());
            holder.textViewPaidByTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewPaidByTitle.setTextColor(ContextCompat.getColor(holder.textViewPaidByTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(getCollectedUserSubAccountType())));

            holder.textViewMedium.setText("Collected method - " + getCollectedMethod());
            holder.textViewMedium.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMedium.setTextColor(ContextCompat.getColor(holder.textViewMedium.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewCollectedMethodDetails.setText("Collected method details - " + getCollectedMethodDetails());
            holder.textViewCollectedMethodDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCollectedMethodDetails.setTextColor(ContextCompat.getColor(holder.textViewCollectedMethodDetails.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTimeAgo.setText(getFeePaidTimeStamp());
            holder.textViewTimeAgo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeAgo.setTextColor(ContextCompat.getColor(holder.textViewTimeAgo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText("Description - " + String.valueOf(getDescription()));
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getFeePaidByUserHasImage() > 0) {
                holder.circleImageViewPicFeeFor.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterCircleImageViewFeeFor.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewFeeFor.setVisibility(View.GONE);
                holder.textViewAbbFor.setVisibility(View.GONE);

                String imageLink = getFeePaidByUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicFeeFor);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicFeeFor);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewPicFeeFor.getContext()).clear(
                            holder.circleImageViewPicFeeFor.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewPicFeeFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewPicFeeFor.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getCollectedUserSubAccountType())));
                holder.circleImageViewPicFeeFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewPicFeeFor.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewFeeFor.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewFeeFor.setVisibility(View.VISIBLE);
                holder.textViewAbbFor.setVisibility(View.VISIBLE);

                holder.textViewAbbFor.setText(getFeePaidByUserAbb());
                holder.textViewAbbFor.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewFeeFor.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewFeeFor.getContext(),
                        CircleProvider.ColorDark(getCollectedUserSubAccountType())));
                holder.textViewAbbFor.setBackground(ContextCompat.getDrawable(holder.textViewAbbFor.getContext(),
                        CircleProvider.ColorPrimary(getCollectedUserSubAccountType())));
            }

            holder.textViewFeeStudentTag.setText("Fee for student - ");
            holder.textViewFeeStudentTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFeeStudentTag.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFeeStudentName.setText(getStudentName());
            holder.textViewFeeStudentName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFeeStudentName.setTextColor(ContextCompat.getColor(holder.textViewFeeStudentName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

            if (getStudentHasImage() > 0) {
                holder.circleImageViewPicFeeStudent.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterCircleImageViewFeeStudent.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewFeeStudent.setVisibility(View.GONE);
                holder.textViewAbbStudent.setVisibility(View.GONE);

                String imageLink = getStudentImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicFeeStudent);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicFeeStudent);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewPicFeeStudent.getContext()).clear(
                            holder.circleImageViewPicFeeStudent.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewPicFeeStudent.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewPicFeeStudent.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.circleImageViewPicFeeStudent.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewPicFeeStudent.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewFeeStudent.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewFeeStudent.setVisibility(View.VISIBLE);
                holder.textViewAbbStudent.setVisibility(View.VISIBLE);

                holder.textViewAbbStudent.setText(getStudentAbb());
                holder.textViewAbbStudent.setTypeface(mTypefaceHeading);
                holder.textViewAbbStudent.setTextColor(ContextCompat.getColor(holder.textViewAbbStudent.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewFeeStudent.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewFeeStudent.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewAbbStudent.setBackground(ContextCompat.getDrawable(holder.textViewAbbStudent.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewFeeTitle, getTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewFeeStudentName, getStudentName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setFeeAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        String secondName = "";
        if (getTitle() != null) {
            name = getTitle();
        }

        if (getStudentName() != null) {
            secondName = getStudentName();
        }

        if (getTitle() != null && name.toLowerCase().trim().contains(constraint)) {
            return (getTitle() != null && name.toLowerCase().trim().contains(constraint));
        } else {
            return (getStudentName() != null && secondName.toLowerCase().trim().contains(constraint));
        }
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends FlexibleViewHolder {

        private CardView cardViewFeesPaid;

        private TextView textViewFeeTitle, textViewTotalAmount, textViewCompulsory, textViewFeeAmtTitle,
                textViewFeeAmt, textViewTaxTitle, textViewTaxAmt, textViewDueDate, textViewPaidDate,
                textViewPaidBy, textViewMedium, textViewCollectedMethodDetails, textViewTimeAgo, textViewDescription,
                textViewLateFeeTitle, textViewLateFeeAmount;

        private TextView textViewFeeStudentTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewFeeStudent, relativeLayoutInnerTextViewFeeStudent;
        private CircleImageView circleImageViewPicFeeStudent;
        private TextView textViewAbbStudent;
        private TextView textViewFeeStudentName;

        private RelativeLayout relativeLayoutOuterCircleImageViewFeeFor, relativeLayoutInnerTextViewFeeFor;
        private CircleImageView circleImageViewPicFeeFor;
        private TextView textViewAbbFor;
        private TextView textViewPaidByTitle;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewFeesPaid = view.findViewById(R.id.root_layout);

            this.textViewFeeTitle = view.findViewById(R.id.text_view_fee_title);
            this.textViewTotalAmount = view.findViewById(R.id.text_view_total_amount);
            this.textViewCompulsory = view.findViewById(R.id.text_view_is_optional);

            this.textViewFeeAmtTitle = view.findViewById(R.id.text_view_fee_amt_title);
            this.textViewFeeAmt = view.findViewById(R.id.text_view_fee_amt);

            this.textViewTaxTitle = view.findViewById(R.id.text_view_tax_title);
            this.textViewTaxAmt = view.findViewById(R.id.text_view_tax_amt);

            this.textViewLateFeeTitle = view.findViewById(R.id.text_view_late_fee_title);
            this.textViewLateFeeAmount = view.findViewById(R.id.text_view_late_fee_amt);

            this.textViewDueDate = view.findViewById(R.id.text_view_due_date);
            this.textViewPaidDate = view.findViewById(R.id.text_view_paid_date);

            this.textViewTimeAgo = view.findViewById(R.id.text_view_time_ago);

            this.textViewDescription = view.findViewById(R.id.text_view_description);

            this.textViewFeeStudentTag = view.findViewById(R.id.text_view_fee_student_tag);

            this.relativeLayoutOuterCircleImageViewFeeStudent = view.findViewById(R.id.relative_layout_outer_circle_image_view_fee_student);
            this.circleImageViewPicFeeStudent = view.findViewById(R.id.circle_image_view_pic_fee_student);

            this.relativeLayoutInnerTextViewFeeStudent = view.findViewById(R.id.relative_layout_inner_text_view_fee_student);
            this.textViewAbbStudent = view.findViewById(R.id.text_view_abb_fee_student);

            this.textViewFeeStudentName = view.findViewById(R.id.text_view_fee_student_name);


            this.textViewPaidBy = view.findViewById(R.id.text_view_paid_by);
            this.textViewMedium = view.findViewById(R.id.text_view_medium);
            this.textViewCollectedMethodDetails = view.findViewById(R.id.text_view_collected_method_details);

            this.relativeLayoutOuterCircleImageViewFeeFor = view.findViewById(R.id.relative_layout_outer_circle_image_view_fee_for);
            this.circleImageViewPicFeeFor = view.findViewById(R.id.circle_image_view_pic_fee_for);

            this.relativeLayoutInnerTextViewFeeFor = view.findViewById(R.id.relative_layout_inner_text_view_fee_for);
            this.textViewAbbFor = view.findViewById(R.id.text_view_abb_fee_for);

            this.textViewPaidByTitle = view.findViewById(R.id.text_view_paid_by_title);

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
        return "FeesPaidSimpleItem[" + super.toString() + "]";
    }

}