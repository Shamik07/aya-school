package in.thinktek.aayaa.viewholder.fees.student;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;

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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.MakeFeePaymentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesStudentPendingSubItem extends FeesStudentPendingAbstractModelItem<FeesStudentPendingSubItem.ChildViewHolder>
        implements ISectionable<FeesStudentPendingSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeesStudentPendingSubItem.class.getSimpleName();
    private Snackbar snackbar;

    /**
     * The header of this item
     */
    private IHeader header;

    public FeesStudentPendingSubItem(String id) {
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
        return R.layout.list_item_fees_pending;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, final List<Object> payloads) {
            try {
                holder.cardViewFeesPending.setVisibility(getRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.cardViewFeesPending.getVisibility() == View.VISIBLE) {
                holder.cardViewFeesPending.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewFeesPending.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewFeesPending.setRadius(holder.cardViewFeesPending.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewFeesPending.setCardElevation(holder.cardViewFeesPending.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewFeesPending.setUseCompatPadding(false);

                final ChildViewHolder childViewHolder = holder;
                
                holder.textViewFeeTitle.setText(getTitle());
                holder.textViewFeeTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewTotalAmount.setText("Total - " + getTotalPostTax() + " ₹");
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

                holder.textViewTaxTitle.setText("Tax "+ getTaxTitle()+" ( "+getTaxRate()+" %) - ");
                holder.textViewTaxTitle.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTaxTitle.setTextColor(ContextCompat.getColor(holder.textViewTaxTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTaxAmt.setText(getTaxAmount()+ " ₹");
                holder.textViewTaxAmt.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTaxAmt.setTextColor(ContextCompat.getColor(holder.textViewTaxAmt.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if(getFeeState() > 0){
                    /*Overdue*/
                    holder.textViewDueDate.setText("Due date - " + String.valueOf(getDateExpiry())+"\nor since "+getDateExpiryTag());
                    holder.textViewDaysLeftTag.setText("Days overdue");
                    holder.textViewDaysLeftAbb.setBackground(ContextCompat.getDrawable(holder.textViewDaysLeftAbb.getContext(),
                            R.drawable.circle_red_light));
                    holder.relativeLayoutInnerTextViewDaysLeftAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewDaysLeftAbb.getContext(),
                            R.drawable.circle_red_dark));

                }else{
                    /*Due*/
                    holder.textViewDueDate.setText("Due date - " + String.valueOf(getDateExpiry())+" or in "+getDateExpiryTag());
                    holder.textViewDaysLeftTag.setText("Days left");
                    holder.textViewDaysLeftAbb.setBackground(ContextCompat.getDrawable(holder.textViewDaysLeftAbb.getContext(),
                            R.drawable.circle_green_light));
                    holder.relativeLayoutInnerTextViewDaysLeftAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewDaysLeftAbb.getContext(),
                            R.drawable.circle_green_dark));
                }

                holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if(getHasLateFee() > 0){
                    if(getFeeState() > 0){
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

                holder.textViewDaysLeftTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDaysLeftTag.setTextColor(ContextCompat.getColor(holder.textViewDaysLeftTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDescription.setText("Description - " + String.valueOf(getDescription()));
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if(getFeeState() > 1){
                    holder.relativeLayoutOuterTextViewDaysLeftAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewDaysLeftAbb.setVisibility(View.GONE);
                    holder.textViewDaysLeftAbb.setVisibility(View.GONE);
                }else{
                    holder.relativeLayoutOuterTextViewDaysLeftAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewDaysLeftAbb.setVisibility(View.VISIBLE);
                    holder.textViewDaysLeftAbb.setVisibility(View.VISIBLE);
                }

                holder.textViewDaysLeftAbb.setText(String.valueOf(getDaysLeft()));
                holder.textViewDaysLeftAbb.setTypeface(mTypefaceHeading);
                holder.textViewDaysLeftAbb.setTextColor(ContextCompat.getColor(holder.textViewDaysLeftAbb.getContext(),
                        R.color.ColorWhite));

                if(getFeeState() > 1){
                    holder.buttonPayNow.setVisibility(View.GONE);
                }else{
                    holder.buttonPayNow.setVisibility(View.VISIBLE);
                }

                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                    holder.buttonPayNow.setText("Collect payment");
                }else{
                    holder.buttonPayNow.setText("Pay now");
                }
                holder.buttonPayNow.setTypeface(mTypefaceHeading);
                holder.buttonPayNow.setBackgroundColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorButtonSelect));
                holder.buttonPayNow.setTextColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorWhite));
                holder.buttonPayNow.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int lateFeeApplied;
                        if(getHasLateFee() > 0) {
                            if (getFeeState() > 0) {
                                lateFeeApplied = 1;
                            } else {
                                lateFeeApplied = 0;
                            }
                        }else{
                            lateFeeApplied = 0;
                        }

                        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                            if(lateFeeApplied > 0){
                                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                        view.getContext());
                                builder.setTitle("Late fees are applicable for this student !");
                                builder.setMessage("Fee is being collected past its due date and hence late fee's of ."+ getLateFee()
                                        +" ₹ are applicable."+ "\n\nDo you want to apply late fees ?");
                                final double total = Double.parseDouble(getTotalPostTax()) - Double.parseDouble(getLateFee());
                                builder.setNegativeButton("NO\nCollect - "+String.valueOf(total)+" ₹",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                makePayment(0,total,
                                                        getFeeStudentId(),getTitle(),childViewHolder.buttonPayNow.getContext()
                                                        ,getReceiverUpiId(),getGstin());
                                            }
                                        });
                                builder.setPositiveButton("YES\nCollect - "+getTotalPostTax()+" ₹",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                makePayment(1,Double.parseDouble(getTotalPostTax()),
                                                        getFeeStudentId(),getTitle(),childViewHolder.buttonPayNow.getContext()
                                                        ,getReceiverUpiId(),getGstin());
                                            }
                                        });
                                builder.show();
                            }else{
                                makePayment(lateFeeApplied,Double.parseDouble(getTotalPostTax()),
                                        getFeeStudentId(),getTitle(),childViewHolder.buttonPayNow.getContext()
                                        ,getReceiverUpiId(),getGstin());
                            }
                        }else{
                            makePayment(lateFeeApplied,Double.parseDouble(getTotalPostTax()),
                                    getFeeStudentId(),getTitle(),childViewHolder.buttonPayNow.getContext()
                                    ,getReceiverUpiId(),getGstin());
                        }
                    }
                });

                switch(getFeeType()){
                    case "fee_school":{
                        holder.textViewFeeForTag.setText("Fee for - Entire school");
                    }break;

                    case "fee_plan":{
                        holder.textViewFeeForTag.setText("Fee for - Yearly course fee");
                    }break;

                    case "fee_division":{
                        holder.textViewFeeForTag.setText("Fee for - Entire division");
                    }break;

                    case "fee_class":{
                        holder.textViewFeeForTag.setText("Fee for - Entire class");
                    }break;

                    case "fee_student":{
                        holder.textViewFeeForTag.setText("Fee for - Student");
                    }break;
                }

                holder.textViewFeeForTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFeeForTag.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewFeeForTitle.setText(getFeeUserName());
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
                            ColorProvider.ColorPrimary(getFeeUserSubAccountType())));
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
                    holder.relativeLayoutInnerTextViewFeeFor.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewFeeFor.getContext(),
                            CircleProvider.ColorDark(getFeeUserSubAccountType())));
                    holder.textViewAbbFor.setBackground(ContextCompat.getDrawable(holder.textViewAbbFor.getContext(),
                            CircleProvider.ColorPrimary(getFeeUserSubAccountType())));
                }
            }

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

    private void makePayment(int lateFeeApplied,
                             double total,
                             int feeStudentId,
                             String feeTitle,
                             Context context,
                             String receiverUpiId,
                             String gstin) {
        Intent launchNewIntent = new Intent(context, MakeFeePaymentActivity.class);
        launchNewIntent.putExtra("fee_student_id", feeStudentId);
        launchNewIntent.putExtra("fee_title", feeTitle);
        launchNewIntent.putExtra("fee_amount", total);
        launchNewIntent.putExtra("receiver_upi_id", receiverUpiId);
        launchNewIntent.putExtra("gstin", gstin);
        launchNewIntent.putExtra("late_fee_applied", lateFeeApplied);
        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
            launchNewIntent.putExtra("is_manual", 1);
        }else{
            launchNewIntent.putExtra("is_manual", 0);
        }
        context.startActivity(launchNewIntent);
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getTitle() != null) {
            name = getTitle();
            Log.v(TAG, "filter called! " + getTitle().toLowerCase().trim().contains(constraint));
        }
        return (getTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_INDEFINITE)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewFeesPending;
        private RelativeLayout relativeLayoutOuterTextViewDaysLeftAbb,
                relativeLayoutInnerTextViewDaysLeftAbb;
        private TextView textViewDaysLeftAbb, textViewDaysLeftTag;
        private TextView textViewFeeTitle, textViewTotalAmount, textViewCompulsory, textViewFeeAmtTitle,
                textViewFeeAmt, textViewTaxTitle, textViewTaxAmt, textViewDueDate, textViewDescription,
        textViewLateFeeTitle,textViewLateFeeAmount;
        private Button buttonPayNow;

        private TextView textViewFeeForTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewFeeFor,relativeLayoutInnerTextViewFeeFor;
        private CircleImageView circleImageViewPicFeeFor;
        private TextView textViewAbbFor;
        private TextView textViewFeeForTitle;
        private ProgressBar progressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewFeesPending = view.findViewById(R.id.root_layout_fees_pending);

            this.relativeLayoutOuterTextViewDaysLeftAbb = view.findViewById(R.id.relative_layout_outer_text_view_days_left_abb);
            this.relativeLayoutInnerTextViewDaysLeftAbb = view.findViewById(R.id.relative_layout_inner_text_view_days_left_abb);
            this.textViewDaysLeftAbb = view.findViewById(R.id.text_view_days_left_abb);
            this.textViewDaysLeftTag = view.findViewById(R.id.text_view_days_left_tag);

            this.textViewFeeTitle = view.findViewById(R.id.text_view_fee_title);
            this.textViewTotalAmount = view.findViewById(R.id.text_view_total_amount);

            this.textViewDueDate = view.findViewById(R.id.text_view_due_date);
            this.textViewCompulsory = view.findViewById(R.id.text_view_is_compulsory);

            this.textViewFeeAmtTitle = view.findViewById(R.id.text_view_fee_amt_title);
            this.textViewFeeAmt = view.findViewById(R.id.text_view_fee_amt);

            this.textViewTaxTitle = view.findViewById(R.id.text_view_tax_title);
            this.textViewTaxAmt = view.findViewById(R.id.text_view_tax_amt);

            this.textViewLateFeeTitle = view.findViewById(R.id.text_view_late_fee_title);
            this.textViewLateFeeAmount = view.findViewById(R.id.text_view_late_fee_amt);

            this.textViewDescription = view.findViewById(R.id.text_view_description);

            this.buttonPayNow = view.findViewById(R.id.button_pay_now);


            this.textViewFeeForTag = view.findViewById(R.id.text_view_fee_for_tag);

            this.relativeLayoutOuterCircleImageViewFeeFor = view.findViewById(R.id.relative_layout_outer_circle_image_view_fee_for);
            this.circleImageViewPicFeeFor = view.findViewById(R.id.circle_image_view_pic_fee_for);

            this.relativeLayoutInnerTextViewFeeFor = view.findViewById(R.id.relative_layout_inner_text_view_fee_for);
            this.textViewAbbFor = view.findViewById(R.id.text_view_abb_fee_for);

            this.textViewFeeForTitle = view.findViewById(R.id.text_view_fee_for_title);
            this.progressBar = view.findViewById(R.id.progress_bar);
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