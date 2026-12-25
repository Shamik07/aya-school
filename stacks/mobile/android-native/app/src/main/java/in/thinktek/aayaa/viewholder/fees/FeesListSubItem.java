package in.thinktek.aayaa.viewholder.fees;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.fees.CreateEditViewFeeActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesListSubItem extends FeesListAbstractModelItem<FeesListSubItem.ChildViewHolder>
        implements ISectionable<FeesListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeesListSubItem.class.getSimpleName();

    private IHeader header;

    public FeesListSubItem(String id) {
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
        return R.layout.list_item_fee;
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
                holder.cardViewFeesPending.setVisibility(getRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.cardViewFeesPending.getVisibility() == View.VISIBLE) {
                holder.cardViewFeesPending.setCardBackgroundColor(
                        ContextCompat.getColor(holder.cardViewFeesPending.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewFeesPending.setRadius(holder.cardViewFeesPending.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewFeesPending.setCardElevation(holder.cardViewFeesPending.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewFeesPending.setUseCompatPadding(false);

                holder.textViewFeeTitle.setText(getTitle());
                holder.textViewFeeTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewDateTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateTag.setTextColor(ContextCompat.getColor(holder.textViewDateTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                switch (getFeeState()){
                    case 0:{
                        holder.textViewDateTag.setText("Expiring in "+getTimeTag());
                    }break;

                    case 1:{
                        holder.textViewDateTag.setText("Live in/on "+getTimeTag());
                    }break;

                    case 2:{
                        holder.textViewDateTag.setText("Expired "+getTimeTag());
                    }break;

                    case 3:{
                        holder.textViewDateTag.setText("Closed "+getTimeTag());
                    }break;
                }

                holder.textViewTotalAmount.setText("Total - " + getTotalPostTax() + " ₹");
                holder.textViewTotalAmount.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTotalAmount.setTextColor(ContextCompat.getColor(holder.textViewTotalAmount.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLiveDate.setText("Date live - "+getDateLive());
                holder.textViewLiveDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLiveDate.setTextColor(ContextCompat.getColor(holder.textViewLiveDate.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDueDate.setText("Date due - "+getDateExpiry());
                holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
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

                holder.textViewFeeAmt.setText(String.valueOf(getTotalPreTax()) + " ₹");
                holder.textViewFeeAmt.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFeeAmt.setTextColor(ContextCompat.getColor(holder.textViewFeeAmt.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTaxTitle.setText("Tax - "+ getTaxTitle()+"( "+String.valueOf(getTaxRate())+" %)");
                holder.textViewTaxTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTaxTitle.setTextColor(ContextCompat.getColor(holder.textViewTaxTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTaxAmt.setText(String.valueOf(getTaxAmount())+ " ₹");
                holder.textViewTaxAmt.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTaxAmt.setTextColor(ContextCompat.getColor(holder.textViewTaxAmt.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if(getHasLateFee() > 0){
                    if(getFeeState() == 2){
                        holder.textViewLateFeeTitle.setText("Late fee (Applicable !) - ");
                        holder.textViewLateFeeAmount.setText(getLateFee()+ " ₹");
                    }else{
                        holder.textViewLateFeeTitle.setText("Late fee (Not applicable) - ");
                        holder.textViewLateFeeAmount.setText(getLateFee()+ " ₹");
                    }

                    holder.textViewLateFeeTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewLateFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewLateFeeTitle.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewLateFeeAmount.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewLateFeeAmount.setTextColor(ContextCompat.getColor(holder.textViewLateFeeTitle.getContext(),
                            ColorProvider.ColorPrimaryText()));
                }else{
                    holder.textViewLateFeeTitle.setVisibility(View.GONE);
                    holder.textViewLateFeeAmount.setVisibility(View.GONE);
                }

                holder.textViewDescription.setText("Description - " + String.valueOf(getDescription()));
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                switch (getFeeType()){
                    case "fee_division":{
                        holder.textViewFeeForTag.setText("Fee for - Division");
                    }break;

                    case "fee_class":{
                        holder.textViewFeeForTag.setText("Fee for - Class");
                    }break;

                    case "fee_student":{
                        holder.textViewFeeForTag.setText("Fee for - Student");
                    }break;
                }
                holder.textViewFeeForTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFeeForTag.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewFeeForTitle.setText(getFeeForUser());
                holder.textViewFeeForTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewFeeForTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeForTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(getFeeUserSubAccountType())));

                if (getFeeUserHasImage() > 0) {
                    holder.circleImageViewPicFeeFor.setVisibility(View.VISIBLE);
                    holder.relativeLayoutOuterCircleImageViewFeeFor.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewFeeFor.setVisibility(View.GONE);
                    holder.textViewAbbFor.setVisibility(View.GONE);

                    String imageLink = getFeeUserImageLink();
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
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                    holder.circleImageViewPicFeeFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPicFeeFor.setVisibility(View.GONE);
                    holder.relativeLayoutOuterCircleImageViewFeeFor.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewFeeFor.setVisibility(View.VISIBLE);
                    holder.textViewAbbFor.setVisibility(View.VISIBLE);

                    holder.textViewAbbFor.setText(getFeeUserAbb());
                    holder.textViewAbbFor.setTypeface(mTypefaceHeading);
                    holder.textViewAbbFor.setTextColor(ContextCompat.getColor(holder.textViewAbbFor.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewFeeFor.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewFeeFor.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewAbbFor.setBackground(ContextCompat.getDrawable(holder.textViewAbbFor.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                holder.textViewNumberOfStudents.setText("Number of students - " + String.valueOf(getNumberOfStudents()));
                holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewPaidCount.setText(String.valueOf(getNumberOfPaidStudents()));
                holder.textViewPaidCount.setBackground(ContextCompat.getDrawable(
                        holder.textViewPaidCount.getContext(),R.drawable.circle_attendance_present));
                holder.textViewPaidCount.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPaidCount.setTextColor(ContextCompat.getColor(
                        holder.textViewPaidCountTag.getContext(), R.color.ColorWhite));

                holder.textViewUnPaidCount.setText(String.valueOf(getNumberOfStudents() - getNumberOfPaidStudents()));
                holder.textViewUnPaidCount.setBackground(ContextCompat.getDrawable(
                        holder.textViewUnPaidCount.getContext(),R.drawable.circle_attendance_absent));
                holder.textViewUnPaidCount.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUnPaidCount.setTextColor(ContextCompat.getColor(
                        holder.textViewUnPaidCount.getContext(), R.color.ColorWhite));

                holder.textViewPaidCountTag.setText("Paid - ");
                holder.textViewUnPaidCountTag.setText("Unpaid - ");

                holder.textViewPaidCountTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUnPaidCountTag.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewPaidCountTag.setTextColor(ContextCompat.getColor(
                        holder.textViewPaidCountTag.getContext(), ColorProvider.ColorPrimaryText()));
                holder.textViewUnPaidCountTag.setTextColor(ContextCompat.getColor(
                        holder.textViewUnPaidCountTag.getContext(), ColorProvider.ColorPrimaryText()));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewFeeActivity.class);
                    launchNewIntent.putExtra("fee_id", getFeeId());
                    launchNewIntent.putExtra("type", "edit");
                    launchNewIntent.putExtra("activity_title", getTitle());
                    view.getContext().startActivity(launchNewIntent);
                    //((Activity) view.getContext()).finish();
                }
            });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewFeeTitle, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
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
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewFeesPending;
        private TextView textViewTotalAmount, textViewCompulsory, textViewFeeAmtTitle,
                textViewFeeAmt, textViewTaxTitle, textViewTaxAmt, textViewDueDate, textViewDescription,
        textViewLateFeeTitle,textViewLateFeeAmount;

        private TextView textViewFeeTitle;
        private TextView textViewDateTag;

        private TextView textViewLiveDate;

        private TextView textViewNumberOfStudents;
        private TextView textViewPaidCountTag;
        private TextView textViewPaidCount;
        private TextView textViewUnPaidCountTag;
        private TextView textViewUnPaidCount;

        private TextView textViewFeeForTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewFeeFor,relativeLayoutInnerTextViewFeeFor;
        private CircleImageView circleImageViewPicFeeFor;
        private TextView textViewAbbFor;
        private TextView textViewFeeForTitle;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewFeesPending = view.findViewById(R.id.root_layout);

            this.textViewFeeTitle = view.findViewById(R.id.text_view_fee_title);
            this.textViewDateTag = view.findViewById(R.id.text_view_date_tag);


            this.textViewTotalAmount = view.findViewById(R.id.text_view_total_amount);

            this.textViewLiveDate = view.findViewById(R.id.text_view_live_date);
            this.textViewDueDate = view.findViewById(R.id.text_view_due_date);
            this.textViewCompulsory = view.findViewById(R.id.text_view_is_compulsory);

            this.textViewFeeAmtTitle = view.findViewById(R.id.text_view_fee_amt_title);
            this.textViewFeeAmt = view.findViewById(R.id.text_view_fee_amt);

            this.textViewTaxTitle = view.findViewById(R.id.text_view_tax_title);
            this.textViewTaxAmt = view.findViewById(R.id.text_view_tax_amt);

            this.textViewLateFeeTitle = view.findViewById(R.id.text_view_late_fee_title);
            this.textViewLateFeeAmount = view.findViewById(R.id.text_view_late_fee_amt);

            this.textViewDescription = view.findViewById(R.id.text_view_description);


            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);
            this.textViewPaidCountTag = view.findViewById(R.id.text_view_paid_count_tag);
            this.textViewPaidCount = view.findViewById(R.id.text_view_paid_count);
            this.textViewUnPaidCountTag = view.findViewById(R.id.text_view_unpaid_count_tag);
            this.textViewUnPaidCount = view.findViewById(R.id.text_view_unpaid_count);


            this.textViewFeeForTag = view.findViewById(R.id.text_view_fee_for_tag);

            this.relativeLayoutOuterCircleImageViewFeeFor = view.findViewById(R.id.relative_layout_outer_circle_image_view_fee_for);
            this.circleImageViewPicFeeFor = view.findViewById(R.id.circle_image_view_pic_fee_for);

            this.relativeLayoutInnerTextViewFeeFor = view.findViewById(R.id.relative_layout_inner_text_view_fee_for);
            this.textViewAbbFor = view.findViewById(R.id.text_view_abb_fee_for);

            this.textViewFeeForTitle = view.findViewById(R.id.text_view_fee_for_title);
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