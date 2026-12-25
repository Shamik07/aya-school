package in.thinktek.aayaa.viewholder.fees;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.FEES_REMOVE_STUDENT_FROM_FEE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.MakeFeePaymentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeeListOfStudentSubItem extends FeeListOfStudentAbstractModelItem<FeeListOfStudentSubItem.ChildViewHolder>
        implements ISectionable<FeeListOfStudentSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = FeeListOfStudentSubItem.class.getSimpleName();
    private Snackbar snackbar;
    /**
     * The header of this item
     */
    private IHeader header;

    public FeeListOfStudentSubItem(String id) {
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
        return R.layout.list_item_fee_student_list;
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
            holder.cardViewFees.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewFees.getVisibility() == View.VISIBLE) {
            holder.cardViewFees.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewFees.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewFees.setRadius(holder.cardViewFees.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewFees.setCardElevation(holder.cardViewFees.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewFees.setUseCompatPadding(false);

            final ChildViewHolder childViewHolder = holder;

            if (getStudentHasImage() > 0) {
                holder.circleImageViewPicStudent.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterCircleImageViewStudent.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewStudent.setVisibility(View.GONE);
                holder.textViewAbbStudent.setVisibility(View.GONE);

                String imageLink = getStudentImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicStudent);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicStudent);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewPicStudent.getContext()).clear(
                            holder.circleImageViewPicStudent.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewPicStudent.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewPicStudent.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.circleImageViewPicStudent.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewPicStudent.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewStudent.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewStudent.setVisibility(View.VISIBLE);
                holder.textViewAbbStudent.setVisibility(View.VISIBLE);

                holder.textViewAbbStudent.setText(getStudentAbb());
                holder.textViewAbbStudent.setTypeface(mTypefaceHeading);
                holder.textViewAbbStudent.setTextColor(ContextCompat.getColor(holder.textViewAbbStudent.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewStudent.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewStudent.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewAbbStudent.setBackground(ContextCompat.getDrawable(holder.textViewAbbStudent.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            holder.textViewRollNumber.setText(getStudentRollNumber());
            holder.textViewRollNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRollNumber.setTextColor(ContextCompat.getColor(holder.textViewRollNumber.getContext(),
                    R.color.ColorWhite));
            holder.textViewRollNumber.setBackground(ContextCompat.getDrawable(holder.textViewRollNumber.getContext(),
                    CircleProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewStudentTitle.setText(getStudentName());
            holder.textViewStudentTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentTitle.setTextColor(ContextCompat.getColor(holder.textViewStudentTitle.getContext(),
                    ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewFeeTitle.setText(getFeeTitle());
            holder.textViewFeeTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFeeTitle.setTextColor(ContextCompat.getColor(holder.textViewFeeTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewTotalAmount.setText("Total - " + getAmountPaid() + " ₹");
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

            if (getIsPaid() > 0) {
                holder.textViewDueDate.setText("Date paid - " + getDatePaid() + "\n" +
                        "Expiry date - " + getDateExpiryDate());
                holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else if (getIsOverDue() > 0) {
                /*Overdue*/
                holder.textViewDueDate.setText("Due date - " + getDateExpiryDate() + "\nor since " + getDateExpiryTag());
                holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDueDate.setBackground(ContextCompat.getDrawable(holder.textViewDueDate.getContext(),
                        R.drawable.bg_bubble_attendance_absent));
                holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                        R.color.ColorWhite));
            } else {
                /*Due*/
                holder.textViewDueDate.setText("Due date - " + getDateExpiryDate() + "\nor in " + getDateExpiryTag());
                holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDueDate.setBackground(ContextCompat.getDrawable(holder.textViewDueDate.getContext(),
                        R.drawable.bg_bubble_warning));
                holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                        R.color.ColorWhite));
            }

            if (getLateFeeApplied() > 0) {
                holder.textViewLateFeeTitle.setText("Late fee (Applicable !) - ");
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

            if (getIsPaid() > 1) {
                holder.buttonPayNow.setVisibility(View.GONE);
                holder.linearLayoutPaidByTag.setVisibility(View.VISIBLE);

                if (getCollectedMethod().equalsIgnoreCase("cheque") ||
                        getCollectedMethod().equalsIgnoreCase("cash")) {
                    holder.textViewPaidByTag.setText("Collected by -");
                } else {
                    holder.textViewPaidByTag.setText("Paid by -");
                }

                holder.textViewPaidByTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPaidByTag.setTextColor(ContextCompat.getColor(holder.textViewPaidByTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewPaidByTitle.setText(getFeePaidByUserName());
                holder.textViewPaidByTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewPaidByTitle.setTextColor(ContextCompat.getColor(holder.textViewPaidByTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(getFeePaidByUserSubAccountType())));

                holder.textViewPaidMethod.setText(getFeePaidByUserName());
                holder.textViewPaidMethod.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPaidMethod.setTextColor(ContextCompat.getColor(holder.textViewPaidMethod.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if (getFeePaidByUserHasImage() > 0) {
                    holder.circleImageViewPicPaidBy.setVisibility(View.VISIBLE);
                    holder.relativeLayoutOuterCircleImageViewPaidBy.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewPaidBy.setVisibility(View.GONE);
                    holder.textViewAbbFor.setVisibility(View.GONE);

                    String imageLink = getFeePaidByUserImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicPaidBy);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicPaidBy);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicPaidBy.getContext()).clear(
                                holder.circleImageViewPicPaidBy.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicPaidBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPicPaidBy.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                    holder.circleImageViewPicPaidBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPicPaidBy.setVisibility(View.GONE);
                    holder.relativeLayoutOuterCircleImageViewPaidBy.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewPaidBy.setVisibility(View.VISIBLE);
                    holder.textViewAbbFor.setVisibility(View.VISIBLE);

                    holder.textViewAbbFor.setText(getFeePaidByUserAbb());
                    holder.textViewAbbFor.setTypeface(mTypefaceHeading);
                    holder.textViewAbbFor.setTextColor(ContextCompat.getColor(holder.textViewAbbFor.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewPaidBy.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewPaidBy.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewAbbFor.setBackground(ContextCompat.getDrawable(holder.textViewAbbFor.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
            } else {
                holder.linearLayoutPaidByTag.setVisibility(View.GONE);
                holder.buttonPayNow.setVisibility(View.VISIBLE);
                holder.buttonPayNow.setTypeface(mTypefaceHeading);
                holder.buttonPayNow.setBackgroundColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorButtonSelect));
                holder.buttonPayNow.setTextColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorWhite));
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                    holder.buttonPayNow.setText("Collect payment");
                    holder.buttonPayNow.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                            childViewHolder.progressBar.animate();
                            childViewHolder.buttonPayNow.setEnabled(false);
                            if(getLateFeeApplied() > 0){
                                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                        view.getContext());
                                builder.setTitle("Late fees are applicable for this student !");
                                builder.setMessage("Fee is being collected past its due date and hence late fee's of ."+ getLateFee()
                                        +" ₹ are applicable."+ "\n\nDo you want to apply late fees ?");
                                final double total = getAmountPaid() - getLateFee();
                                builder.setNegativeButton("NO\nCollect - "+String.valueOf(total)+" ₹",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                makePayment(0,total,
                                                        getFeeStudentId(),getFeeTitle(),childViewHolder.buttonPayNow.getContext()
                                                        ,getReceiverUpiId(),getGstin());
                                            }
                                        });
                                builder.setPositiveButton("YES\nCollect - "+getAmountPaid()+" ₹",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                makePayment(1,getAmountPaid(),
                                                        getFeeStudentId(),getFeeTitle(),childViewHolder.buttonPayNow.getContext()
                                                        ,getReceiverUpiId(),getGstin());
                                            }
                                        });
                            }else{
                                makePayment(0,getAmountPaid(),
                                        getFeeStudentId(),getFeeTitle(),childViewHolder.buttonPayNow.getContext()
                                        ,getReceiverUpiId(),getGstin());
                            }
                        }
                    });
                } else {
                    holder.buttonPayNow.setText("Pay now");
                    holder.buttonPayNow.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                            childViewHolder.progressBar.animate();
                            childViewHolder.buttonPayNow.setEnabled(false);
                            if(getLateFeeApplied() > 0){
                                makePayment(1,getAmountPaid(),
                                        getFeeStudentId(),getFeeTitle(),childViewHolder.buttonPayNow.getContext()
                                        ,getReceiverUpiId(),getGstin());
                            }else{
                                makePayment(0,getAmountPaid(),
                                        getFeeStudentId(),getFeeTitle(),childViewHolder.buttonPayNow.getContext()
                                        ,getReceiverUpiId(),getGstin());
                            }
                        }
                    });
                }
            }

            if (getCanRemove() > 0) {
                holder.buttonRemove.setText("Remove");
                holder.buttonRemove.setVisibility(View.VISIBLE);
                holder.buttonRemove.setTypeface(mTypefaceHeading);
                holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                        R.color.ColorRed));
                holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                        R.color.ColorWhite));
                holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        childViewHolder.progressBar.setVisibility(View.VISIBLE);
                        childViewHolder.progressBar.animate();
                        childViewHolder.buttonRemove.setEnabled(false);
                        if (snackbar != null) {
                            snackbar.dismiss();
                        }
                        setSnackbar(getCoordinatorLayout(), "Removing student fee. Please wait !", "info");

                        String url = URL_API + FEES_REMOVE_STUDENT_FROM_FEE;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response FEES_REMOVE_STUDENT_FROM_FEE " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonRemove.setEnabled(true);
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                setSnackbar(getCoordinatorLayout(), "Student removed from fee", "info");

                                                adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                adapter.notifyDataSetChanged();
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to remove student fee. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonRemove.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove student fee. Please try again", "alert");
                                    error.printStackTrace();
                                }
                            }) {
                                @Override
                                protected Map<String, String> getParams() throws AuthFailureError {
                                    Map<String, String> params = new HashMap<String, String>();
                                    params.put("user_id", USER_ID);
                                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                                    params.put("public_api_token", PUBLIC_API_TOKEN);
                                    params.put("is_prime", IS_PRIME_STRING);
                                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                                    params.put("school_id", String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    params.put("fee_student_id", String.valueOf(getFeeStudentId()));
                                    Log.d(TAG, "fee_student_id " + String.valueOf(getFeeStudentId()));
                                    return params;
                                }
                            };

                            gZipRequest.setRetryPolicy(new RetryPolicy() {
                                @Override
                                public int getCurrentTimeout() {
                                    Log.d(TAG, "getCurrentTimeout called");
                                    return VOLLEY_TIME_OUT_5_SECONDS;
                                }

                                @Override
                                public int getCurrentRetryCount() {
                                    Log.d(TAG, "getCurrentRetryCount called");
                                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                }

                                @Override
                                public void retry(VolleyError error) throws VolleyError {
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                    Log.d(TAG, "retry called");
                                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                        /* Restart app maybe */
                                        setSnackbar(getCoordinatorLayout(), "Something went wrong here ", "info");
                                        throw error;
                                    }
                                }
                            });

                            MySingleton.getInstance(childViewHolder.buttonRemove.getContext()).addToRequestQueue(gZipRequest);
                        } else {
                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response FEES_REMOVE_STUDENT_FROM_FEE " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonRemove.setEnabled(true);
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                setSnackbar(getCoordinatorLayout(), "Student removed from fee", "info");

                                                adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                adapter.notifyDataSetChanged();
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to remove student fee. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonRemove.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove student fee. Please try again", "alert");
                                    error.printStackTrace();
                                }
                            }) {
                                @Override
                                protected Map<String, String> getParams() throws AuthFailureError {
                                    Map<String, String> params = new HashMap<String, String>();
                                    params.put("user_id", USER_ID);
                                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                                    params.put("public_api_token", PUBLIC_API_TOKEN);
                                    params.put("is_prime", IS_PRIME_STRING);
                                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                                    params.put("school_id", String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    params.put("fee_student_id", String.valueOf(getFeeStudentId()));
                                    Log.d(TAG, "fee_student_id " + String.valueOf(getFeeStudentId()));
                                    return params;
                                }
                            };

                            stringRequest.setRetryPolicy(new RetryPolicy() {
                                @Override
                                public int getCurrentTimeout() {
                                    Log.d(TAG, "getCurrentTimeout called");
                                    return VOLLEY_TIME_OUT_5_SECONDS;
                                }

                                @Override
                                public int getCurrentRetryCount() {
                                    Log.d(TAG, "getCurrentRetryCount called");
                                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                }

                                @Override
                                public void retry(VolleyError error) throws VolleyError {
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                    Log.d(TAG, "retry called");
                                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                        /* Restart app maybe */
                                        setSnackbar(getCoordinatorLayout(), "Something went wrong here ", "info");
                                        throw error;
                                    }
                                }
                            });

                            MySingleton.getInstance(childViewHolder.buttonRemove.getContext()).addToRequestQueue(stringRequest);
                        }
                    }
                });
            } else {
                holder.buttonRemove.setVisibility(View.GONE);
            }
        }


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStudentTitle, getStudentName(), adapter.getFilter(String.class),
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
        if (getStudentName() != null) {
            name = getStudentName();
            Log.v(TAG, "filter called! " + getStudentName().toLowerCase().trim().contains(constraint));
        }
        return (getStudentName() != null && name.toLowerCase().trim().contains(constraint));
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

        private CardView cardViewFees;

        private LinearLayout linearLayoutMainStudent;
        private RelativeLayout relativeLayoutImageMainStudent;
        private RelativeLayout relativeLayoutImageStudent;
        private RelativeLayout relativeLayoutOuterCircleImageViewStudent;
        private CircleImageView circleImageViewPicStudent;
        private RelativeLayout relativeLayoutInnerTextViewStudent;
        private TextView textViewAbbStudent;
        private TextView textViewRollNumber;
        private TextView textViewStudentTitle;

        private TextView textViewFeeTitle, textViewTotalAmount, textViewCompulsory, textViewFeeAmtTitle,
                textViewFeeAmt, textViewTaxTitle, textViewTaxAmt, textViewDueDate,
                textViewLateFeeTitle, textViewLateFeeAmount;
        private Button buttonPayNow;

        private LinearLayout linearLayoutPaidByTag;
        private TextView textViewPaidByTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewPaidBy, relativeLayoutInnerTextViewPaidBy;
        private CircleImageView circleImageViewPicPaidBy;
        private TextView textViewAbbFor;
        private TextView textViewPaidByTitle;
        private TextView textViewPaidMethod;

        private Button buttonRemove;
        private ProgressBar progressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.cardViewFees = view.findViewById(R.id.root_layout);

            this.linearLayoutMainStudent = view.findViewById(R.id.linear_layout_main_student);
            this.relativeLayoutImageMainStudent = view.findViewById(R.id.relative_layout_image_main_student);
            this.relativeLayoutImageStudent = view.findViewById(R.id.relative_layout_image_student);
            this.relativeLayoutOuterCircleImageViewStudent = view.findViewById(R.id.relative_layout_outer_circle_image_view_student);
            this.circleImageViewPicStudent = view.findViewById(R.id.circle_image_view_pic_student);
            this.relativeLayoutInnerTextViewStudent = view.findViewById(R.id.relative_layout_inner_text_view_student);
            this.textViewAbbStudent = view.findViewById(R.id.text_view_abb_student);
            this.textViewRollNumber = view.findViewById(R.id.text_view_roll_number);

            this.textViewStudentTitle = view.findViewById(R.id.text_view_student_title);
            this.buttonRemove = view.findViewById(R.id.button_remove);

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

            this.linearLayoutPaidByTag = view.findViewById(R.id.linear_layout_main_paid_by);
            this.textViewPaidByTag = view.findViewById(R.id.text_view_paid_by_tag);

            this.relativeLayoutOuterCircleImageViewPaidBy = view.findViewById(R.id.relative_layout_outer_circle_image_view_paid_by);
            this.circleImageViewPicPaidBy = view.findViewById(R.id.circle_image_view_pic_paid_by);

            this.relativeLayoutInnerTextViewPaidBy = view.findViewById(R.id.relative_layout_inner_text_view_paid_by);
            this.textViewAbbFor = view.findViewById(R.id.text_view_abb_paid_by);

            this.textViewPaidByTitle = view.findViewById(R.id.text_view_paid_by_title);
            this.textViewPaidMethod = view.findViewById(R.id.text_view_paid_method);

            this.buttonPayNow = view.findViewById(R.id.button_pay_now);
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