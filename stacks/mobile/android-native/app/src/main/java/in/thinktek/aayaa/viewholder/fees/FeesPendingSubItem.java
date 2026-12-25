package in.thinktek.aayaa.viewholder.fees;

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
import in.thinktek.aayaa.ui.activity.MakeFeePaymentActivity;
import timber.log.Timber;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesPendingSubItem extends FeesPendingAbstractModelItem<FeesPendingSubItem.ChildViewHolder>
        implements ISectionable<FeesPendingSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeesPendingSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public FeesPendingSubItem(String id) {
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
        return R.layout.list_item_fees_school_pending;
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

            holder.textViewTaxTitle.setText("Tax - " + getTaxTitle() + "( " + getTaxRate() + " %)");
            holder.textViewTaxTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxTitle.setTextColor(ContextCompat.getColor(holder.textViewTaxTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTaxAmt.setText(getTaxAmount() + " ₹");
            holder.textViewTaxAmt.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxAmt.setTextColor(ContextCompat.getColor(holder.textViewTaxAmt.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getFeeState() > 0) {
                /*Overdue*/
                holder.textViewDueDate.setText("Due date - " + getDateExpiry() + " or since " + getDateExpiryTag());
            } else {
                /*Due*/
                holder.textViewDueDate.setText("Due date - " + getDateExpiry() + " or in " + getDateExpiryTag());
            }

            holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getHasLateFee() > 0) {
                if (getFeeState() > 0) {
                    holder.textViewLateFeeTitle.setText("Late fee (Applicable !) - ");
                    holder.textViewLateFeeAmount.setText(getLateFee() + " ₹");
                } else {
                    holder.textViewLateFeeTitle.setText("Late fee (Not applicable) - ");
                    holder.textViewLateFeeAmount.setText(getLateFee() + " ₹");
                }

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

            holder.textViewDescription.setText("Description - " + String.valueOf(getDescription()));
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.buttonCollectPayment.setBackgroundColor(ContextCompat.getColor(
                    holder.buttonCollectPayment.getContext(), R.color.MainColorPrimary));
            holder.buttonCollectPayment.setTypeface(AppConstants.mTypefaceHeading);
            holder.buttonCollectPayment.setText("Collect Payment");
            holder.buttonCollectPayment.setOnClickListener(new View.OnClickListener() {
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

                    //Timber.d("Reached here ");

                    /*Intent launchNewIntent = new Intent(view.getContext(), CollectFeeActivity.class);
                    launchNewIntent.putExtra("fee_student_id", getFeeStudentId());
                    launchNewIntent.putExtra("fee_title", getTitle());
                    launchNewIntent.putExtra("fee_amount", getTotalPostTax());
                    view.getContext().startActivity(launchNewIntent);*/

                    if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                        Timber.d("Reached and here lateFeeApplied %s", lateFeeApplied);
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
                                                    getFeeStudentId(),getTitle(),view.getContext()
                                                    ,getReceiverUpiId(),getGstin());
                                        }
                                    });
                            builder.setPositiveButton("YES\nCollect - "+getTotalPostTax()+" ₹",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            makePayment(1,Double.parseDouble(getTotalPostTax()),
                                                    getFeeStudentId(),getTitle(),holder.buttonCollectPayment.getContext()
                                                    ,getReceiverUpiId(),getGstin());
                                        }
                                    });
                            builder.show();
                        }else{
                            makePayment(lateFeeApplied,Double.parseDouble(getTotalPostTax()),
                                    getFeeStudentId(),getTitle(),holder.buttonCollectPayment.getContext()
                                    ,getReceiverUpiId(),getGstin());
                        }
                    }else{
                        //Timber.d("Reached or here ");
                        makePayment(lateFeeApplied,Double.parseDouble(getTotalPostTax()),
                                getFeeStudentId(),getTitle(),holder.buttonCollectPayment.getContext()
                                ,getReceiverUpiId(),getGstin());
                    }
                }
            });


            holder.textViewFeeForTag.setText("Fee for - " + getFeeType());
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
                holder.relativeLayoutInnerTextViewFeeFor.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewFeeFor.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbFor.setBackground(ContextCompat.getDrawable(holder.textViewAbbFor.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                    FlexibleUtils.highlightText(holder.textViewFeeTitle, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewFeeStudentName, getStudentName(), adapter.getFilter(String.class),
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
        Timber.d("Reached makePayment ");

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
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewFeesPending;
        private TextView textViewFeeTitle, textViewTotalAmount, textViewCompulsory, textViewFeeAmtTitle,
                textViewFeeAmt, textViewTaxTitle, textViewTaxAmt, textViewDueDate, textViewDescription,
                textViewLateFeeTitle, textViewLateFeeAmount;
        private Button buttonCollectPayment;

        private TextView textViewFeeForTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewFeeFor, relativeLayoutInnerTextViewFeeFor;
        private CircleImageView circleImageViewPicFeeFor;
        private TextView textViewAbbFor;
        private TextView textViewFeeForTitle;

        private TextView textViewFeeStudentTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewFeeStudent, relativeLayoutInnerTextViewFeeStudent;
        private CircleImageView circleImageViewPicFeeStudent;
        private TextView textViewAbbStudent;
        private TextView textViewFeeStudentName;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewFeesPending = view.findViewById(R.id.root_layout);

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

            this.buttonCollectPayment = view.findViewById(R.id.button_collect_payment);


            this.textViewFeeForTag = view.findViewById(R.id.text_view_fee_for_tag);

            this.relativeLayoutOuterCircleImageViewFeeFor = view.findViewById(R.id.relative_layout_outer_circle_image_view_fee_for);
            this.circleImageViewPicFeeFor = view.findViewById(R.id.circle_image_view_pic_fee_for);

            this.relativeLayoutInnerTextViewFeeFor = view.findViewById(R.id.relative_layout_inner_text_view_fee_for);
            this.textViewAbbFor = view.findViewById(R.id.text_view_abb_fee_for);

            this.textViewFeeForTitle = view.findViewById(R.id.text_view_fee_for_title);


            this.textViewFeeStudentTag = view.findViewById(R.id.text_view_fee_student_tag);

            this.relativeLayoutOuterCircleImageViewFeeStudent = view.findViewById(R.id.relative_layout_outer_circle_image_view_fee_student);
            this.circleImageViewPicFeeStudent = view.findViewById(R.id.circle_image_view_pic_fee_student);

            this.relativeLayoutInnerTextViewFeeStudent = view.findViewById(R.id.relative_layout_inner_text_view_fee_student);
            this.textViewAbbStudent = view.findViewById(R.id.text_view_abb_fee_student);

            this.textViewFeeStudentName = view.findViewById(R.id.text_view_fee_student_name);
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