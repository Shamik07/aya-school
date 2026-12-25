package in.thinktek.aayaa.viewholder.manageSubscriptions;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.textfield.TextInputLayout;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.MakePaymentActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditManageSubscriptionsPlanActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class BillingCurrentPlanSimpleItem extends BillingCurrentPlanAbstractModelItem<BillingCurrentPlanSimpleItem.ParentViewHolder>
        implements IFlexible<BillingCurrentPlanSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = BillingCurrentPlanSimpleItem.class.getSimpleName();

    public BillingCurrentPlanSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_bill_current_plan;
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
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder parentViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewBillTitle.setText(getSubscriptionBillTitle());
            holder.textViewBillTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewBillTitle.setTextColor(ContextCompat.getColor(holder.textViewBillTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewDateTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateTag.setTextColor(ContextCompat.getColor(holder.textViewBillTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getBillIsPaid() > 0) {
                holder.textViewDateTag.setText("Bill paid on " + getDateCollected());
            } else if (getBillIsOnGrace() > 0) {
                holder.textViewDateTag.setText("On grace period. Number of grace days left " + String.valueOf(getNumberOfGraceDaysLeft()));
            } else if (getBillIsOverdue() > 0) {
                holder.textViewDateTag.setText("Bill is overdue.\nLast date of payment was " + getDateOfExpiry());
            } else {
                holder.textViewDateTag.setText("Current plan expires on " + getDateOfExpiry());
            }

            holder.textViewActiveTag.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewActiveTag.setTextColor(ContextCompat.getColor(holder.textViewActiveTag.getContext(),
                    R.color.ColorWhite));

            if (getBillIsOnGrace() > 0 && getBillIsActive() > 0) {
                holder.textViewActiveTag.setVisibility(View.VISIBLE);
                holder.textViewActiveTag.setText("On grace period - Is active");
                holder.textViewActiveTag.setBackground(ContextCompat.getDrawable(holder.textViewActiveTag.getContext(),
                        R.drawable.bg_bubble_attendance_absent));
            } else if (getBillIsActive() > 0) {
                holder.textViewActiveTag.setVisibility(View.VISIBLE);
                holder.textViewActiveTag.setText("Is active");
                holder.textViewActiveTag.setBackground(ContextCompat.getDrawable(holder.textViewActiveTag.getContext(),
                        R.drawable.bg_bubble_attendance_holiday));
            } else {
                holder.textViewActiveTag.setVisibility(View.GONE);
            }

            holder.textViewFinalTag.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFinalTag.setTextColor(ContextCompat.getColor(holder.textViewFinalTag.getContext(),
                    R.color.ColorWhite));

            if (getIsBillFinal() > 0) {
                holder.textViewFinalTag.setText("Bill is final");
                holder.textViewFinalTag.setBackground(ContextCompat.getDrawable(holder.textViewFinalTag.getContext(),
                        R.drawable.bg_bubble_attendance_present));
            } else {
                holder.textViewFinalTag.setText("Bill is not final");
                holder.textViewFinalTag.setBackground(ContextCompat.getDrawable(holder.textViewFinalTag.getContext(),
                        R.drawable.bg_bubble_warning));
            }

            holder.textViewTotalAmount.setText(String.valueOf("Total amount - " + getTotalBillPostTax()) + " ₹");
            holder.textViewTotalAmount.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalAmount.setTextColor(ContextCompat.getColor(holder.textViewTotalAmount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewBillPreTaxTag.setText("Pre tax amount - ");
            holder.textViewBillPreTaxTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewBillPreTaxTag.setTextColor(ContextCompat.getColor(holder.textViewBillPreTaxTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewBillPreTax.setText(String.valueOf(getTotalBillPreTax()) + " ₹");
            holder.textViewBillPreTax.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewBillPreTax.setTextColor(ContextCompat.getColor(holder.textViewBillPreTax.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTaxTag.setText("Tax ( " + getBillTaxTitle() + " ) @ " + getBillTaxRate() + "% - ");
            holder.textViewTaxTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTaxTag.setTextColor(ContextCompat.getColor(holder.textViewTaxTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTax.setText(String.valueOf(getBillTaxedAmount()) + " ₹");
            holder.textViewTax.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTax.setTextColor(ContextCompat.getColor(holder.textViewTax.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewActiveStudentsTag.setText("Number of active students - ");
            holder.textViewActiveStudentsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewActiveStudentsTag.setTextColor(ContextCompat.getColor(holder.textViewActiveStudentsTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewActiveStudents.setText(String.valueOf(getNumberOfActiveStudents()));
            holder.textViewActiveStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewActiveStudents.setTextColor(ContextCompat.getColor(holder.textViewActiveStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChargePerActiveStudentsTag.setText("Charge per active student - ");
            holder.textViewChargePerActiveStudentsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChargePerActiveStudentsTag.setTextColor(ContextCompat.getColor(holder.textViewBillPreTaxTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewChargePerActiveStudents.setText(String.valueOf(getChargePerActiveStudent()) + " ₹");
            holder.textViewChargePerActiveStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChargePerActiveStudents.setTextColor(ContextCompat.getColor(holder.textViewChargePerActiveStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChargeForActiveStudentsTag.setText("Charge for active students - ");
            holder.textViewChargeForActiveStudentsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChargeForActiveStudentsTag.setTextColor(ContextCompat.getColor(holder.textViewChargeForActiveStudentsTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewChargeForActiveStudents.setText(String.valueOf(getChargePerActiveStudent()) + " ₹");
            holder.textViewChargeForActiveStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChargeForActiveStudents.setTextColor(ContextCompat.getColor(holder.textViewChargeForActiveStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewSmsSentTag.setText("Number of sms sent - ");
            holder.textViewSmsSentTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSmsSentTag.setTextColor(ContextCompat.getColor(holder.textViewSmsSentTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfSmsSent.setText(String.valueOf(getNumberOfSmsSent()));
            holder.textViewNumberOfSmsSent.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsSent.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsSent.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChargePerSmsSentTag.setText("Charge per sms sent - ");
            holder.textViewChargePerSmsSentTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChargePerSmsSentTag.setTextColor(ContextCompat.getColor(holder.textViewChargePerSmsSentTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewChargePerSmsSent.setText(String.valueOf(getChargePerSmsSent()) + " ₹");
            holder.textViewChargePerSmsSent.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChargePerSmsSent.setTextColor(ContextCompat.getColor(holder.textViewChargePerSmsSent.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChargeForSmsSentTag.setText("Charge for sms sent - ");
            holder.textViewChargeForSmsSentTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChargeForSmsSentTag.setTextColor(ContextCompat.getColor(holder.textViewChargeForSmsSentTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewChargeForSmsSent.setText(String.valueOf(getChargeForSmsSent()) + " ₹");
            holder.textViewChargeForSmsSent.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChargeForSmsSent.setTextColor(ContextCompat.getColor(holder.textViewChargeForSmsSent.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutNumberOfApiCalls.setVisibility(View.VISIBLE);
            holder.textViewNumberOfApiCallsTag.setText("Number of api calls - ");
            holder.textViewNumberOfApiCallsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfApiCallsTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfApiCallsTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfApiCalls.setText(String.valueOf(getNumberOfApiCalls()));
            holder.textViewNumberOfApiCalls.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfApiCalls.setTextColor(ContextCompat.getColor(holder.textViewNumberOfApiCalls.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutTotalSizeOfApiCalls.setVisibility(View.VISIBLE);
            holder.textViewTotalSizeOfApiCallsTag.setText("Total size of api calls - ");
            holder.textViewTotalSizeOfApiCallsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTotalSizeOfApiCallsTag.setTextColor(ContextCompat.getColor(holder.textViewTotalSizeOfApiCallsTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTotalSizeOfApiCalls.setText(getTotalSizeOfApiCalls());
            holder.textViewTotalSizeOfApiCalls.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalSizeOfApiCalls.setTextColor(ContextCompat.getColor(holder.textViewTotalSizeOfApiCalls.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutNumberOfFirebaseNotifications.setVisibility(View.VISIBLE);
            holder.textViewNumberOfFirebaseNotificationsTag.setText("Number of app notification sent - ");
            holder.textViewNumberOfFirebaseNotificationsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfFirebaseNotificationsTag.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfFirebaseNotificationsTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfFirebaseNotifications.setText(String.valueOf(getNumberOfFirebaseMessages()));
            holder.textViewNumberOfFirebaseNotifications.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfFirebaseNotifications.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfFirebaseNotifications.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutTotalSizeOfFirebaseStorage.setVisibility(View.VISIBLE);
            holder.textViewTotalSizeOfFirebaseStorageTag.setText("Total images & files storage  - ");
            holder.textViewTotalSizeOfFirebaseStorageTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTotalSizeOfFirebaseStorageTag.setTextColor(ContextCompat.getColor(holder.textViewTotalSizeOfFirebaseStorageTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTotalSizeOfFirebaseStorage.setText(getTotalSizeOfFirebaseStorage());
            holder.textViewTotalSizeOfFirebaseStorage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalSizeOfFirebaseStorage.setTextColor(ContextCompat.getColor(holder.textViewTotalSizeOfFirebaseStorage.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewLiveDate.setText("Date of commencement - " + getDateOfCommencement());
            holder.textViewLiveDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLiveDate.setTextColor(ContextCompat.getColor(holder.textViewLiveDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDueDate.setText("Date of expiry - " + getDateOfExpiry());
            holder.textViewDueDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDueDate.setTextColor(ContextCompat.getColor(holder.textViewDueDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewGracePeriodDate.setText("Date of grace period end - " + getDateOfExpiry());
            holder.textViewGracePeriodDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGracePeriodDate.setTextColor(ContextCompat.getColor(holder.textViewGracePeriodDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getBillIsPaid() > 0) {
                holder.textViewPaidDate.setVisibility(View.VISIBLE);
                holder.textViewPaidDate.setText("Date paid - " + getDateOfExpiry());
                holder.textViewPaidDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPaidDate.setTextColor(ContextCompat.getColor(holder.textViewPaidDate.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewPaidDate.setVisibility(View.GONE);
            }

            holder.textViewNumberOfPlanDaysLeft.setVisibility(View.VISIBLE);
            holder.textViewNumberOfPlanDaysLeft.setText("Number of plan days left - " + getNumberOfPlanDaysLeft());
            holder.textViewNumberOfPlanDaysLeft.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfPlanDaysLeft.setTextColor(ContextCompat.getColor(holder.textViewNumberOfPlanDaysLeft.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsPrePaid() > 0) {
                holder.textViewIsPrePaid.setText("Plan is pre-paid");
                holder.textViewIsPrePaid.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewIsPrePaid.setTextColor(ContextCompat.getColor(holder.textViewIsPrePaid.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewIsPrePaid.setText("Plan is post paid");
                holder.textViewIsPrePaid.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewIsPrePaid.setTextColor(ContextCompat.getColor(holder.textViewIsPrePaid.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            holder.linearLayoutPlan.setVisibility(View.VISIBLE);
            holder.textViewPlanTag.setText("Plan -");
            holder.textViewPlanTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPlanTag.setTextColor(ContextCompat.getColor(holder.textViewPlanTag.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewPlanTitle.setText(getSubscriptionBillPlanName());
            holder.textViewPlanTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewPlanTitle.setTextColor(ContextCompat.getColor(holder.textViewPlanTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (getSubscriptionBillPlanHasImage() > 0) {
                holder.circleImageViewPicPlan.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterCircleImageViewPlan.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewPlan.setVisibility(View.GONE);
                holder.textViewAbbPlan.setVisibility(View.GONE);

                String imageLink = getSubscriptionBillPlanImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicPlan);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPicPlan);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewPicPlan.getContext()).clear(
                            holder.circleImageViewPicPlan.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewPicPlan.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewPicPlan.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.circleImageViewPicPlan.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewPicPlan.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewPlan.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewPlan.setVisibility(View.VISIBLE);
                holder.textViewAbbPlan.setVisibility(View.VISIBLE);

                holder.textViewAbbPlan.setText(getSubscriptionBillPlanAbb());
                holder.textViewAbbPlan.setTypeface(mTypefaceHeading);
                holder.textViewAbbPlan.setTextColor(ContextCompat.getColor(holder.textViewAbbPlan.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewPlan.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewPlan.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAbbPlan.setBackground(ContextCompat.getDrawable(holder.textViewAbbPlan.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.linearLayoutSchool.setVisibility(View.VISIBLE);

                holder.textViewSchoolTag.setText("School -");
                holder.textViewSchoolTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSchoolTag.setTextColor(ContextCompat.getColor(holder.textViewSchoolTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewSchoolTitle.setText(getSubscriptionBillClientName());
                holder.textViewSchoolTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewSchoolTitle.setTextColor(ContextCompat.getColor(holder.textViewSchoolTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                if (getSubscriptionBillClientHasImage() > 0) {
                    holder.circleImageViewPicSchool.setVisibility(View.VISIBLE);
                    holder.relativeLayoutOuterCircleImageViewSchool.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewSchool.setVisibility(View.GONE);
                    holder.textViewAbbSchool.setVisibility(View.GONE);

                    String imageLink = getSubscriptionBillClientImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicSchool);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicSchool);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicSchool.getContext()).clear(
                                holder.circleImageViewPicSchool.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicSchool.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPicSchool.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                    holder.circleImageViewPicSchool.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPicSchool.setVisibility(View.GONE);
                    holder.relativeLayoutOuterCircleImageViewSchool.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewSchool.setVisibility(View.VISIBLE);
                    holder.textViewAbbSchool.setVisibility(View.VISIBLE);

                    holder.textViewAbbSchool.setText(getSubscriptionBillClientAbb());
                    holder.textViewAbbSchool.setTypeface(mTypefaceHeading);
                    holder.textViewAbbSchool.setTextColor(ContextCompat.getColor(holder.textViewAbbSchool.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewSchool.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewSchool.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewAbbSchool.setBackground(ContextCompat.getDrawable(holder.textViewAbbSchool.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }
            } else {
                holder.linearLayoutSchool.setVisibility(View.GONE);
            }

            if (getBillIsPaid() > 0) {
                holder.linearLayoutCollected.setVisibility(View.VISIBLE);
                holder.textViewCollectedTag.setText("Collected by -");
                holder.textViewCollectedTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCollectedTag.setTextColor(ContextCompat.getColor(holder.textViewCollectedTag.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewCollectedTitle.setText(getCollectedByUserName());
                holder.textViewCollectedTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewCollectedTitle.setTextColor(ContextCompat.getColor(holder.textViewCollectedTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(getCollectedByUserSubAccountType())));

                if (getCollectedByUserHasImage() > 0) {
                    holder.circleImageViewPicCollected.setVisibility(View.VISIBLE);
                    holder.relativeLayoutOuterCircleImageViewCollected.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewCollected.setVisibility(View.GONE);
                    holder.textViewAbbCollected.setVisibility(View.GONE);

                    String imageLink = getCollectedByUserImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicCollected);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPicCollected);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPicCollected.getContext()).clear(
                                holder.circleImageViewPicCollected.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPicCollected.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPicCollected.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getCollectedByUserSubAccountType())));
                    holder.circleImageViewPicCollected.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewPicCollected.setVisibility(View.GONE);
                    holder.relativeLayoutOuterCircleImageViewCollected.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewCollected.setVisibility(View.VISIBLE);
                    holder.textViewAbbCollected.setVisibility(View.VISIBLE);

                    holder.textViewAbbCollected.setText(getCollectedByUserAbb());
                    holder.textViewAbbCollected.setTypeface(mTypefaceHeading);
                    holder.textViewAbbCollected.setTextColor(ContextCompat.getColor(holder.textViewAbbCollected.getContext()
                            , R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewCollected.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewCollected.getContext(),
                            CircleProvider.ColorDark(getCollectedByUserSubAccountType())));
                    holder.textViewAbbCollected.setBackground(ContextCompat.getDrawable(holder.textViewAbbCollected.getContext(),
                            CircleProvider.ColorPrimary(getCollectedByUserSubAccountType())));
                }

                holder.textViewCollectedDescription.setText("Email - " + getCollectedByEmail() + "\nPhone - " + getCollectedByPhoneNumber()
                        + "\nCollected method - " + getCollectedMode() + "\nCollected method details - " + getCollectedModeDetails());
                holder.textViewCollectedDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCollectedDescription.setTextColor(ContextCompat.getColor(holder.textViewCollectedTag.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.linearLayoutCollected.setVisibility(View.GONE);
            }

            holder.linearLayoutUsers.setVisibility(View.VISIBLE);
            holder.linearLayoutNumberOfUsersRow.setVisibility(View.VISIBLE);

            holder.textViewUsersTag.setText("Number of users -");
            holder.textViewUsersTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsersTag.setTextColor(ContextCompat.getColor(holder.textViewUsersTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfUsersTitle.setText("Users");
            holder.textViewNumberOfUsersTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTitle.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalNumberOfUsers.setText(String.valueOf(getNumberOfUsers()));
            holder.textViewTotalNumberOfUsers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalNumberOfUsers.setTextColor(ContextCompat.getColor(holder.textViewTotalNumberOfUsers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagStudents.setText("Students");
            holder.textViewNumberOfUsersTagStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersStudents.setText(String.valueOf(getNumberOfStudents()));
            holder.textViewNumberOfUsersStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersGuardians.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagGuardians.setText("Guardians");
            holder.textViewNumberOfUsersTagGuardians.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersGuardians.setText(String.valueOf(getNumberOfGuardians()));
            holder.textViewNumberOfUsersGuardians.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersTeachers.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagTeachers.setText("Teachers");
            holder.textViewNumberOfUsersTagTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersTeachers.setText(String.valueOf(getNumberOfTeachers()));
            holder.textViewNumberOfUsersTeachers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersStaff.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagStaff.setText("Staff");
            holder.textViewNumberOfUsersTagStaff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersStaff.setText(String.valueOf(getNumberOfStaff()));
            holder.textViewNumberOfUsersStaff.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersPrincipals.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagPrincipals.setText("Principals");
            holder.textViewNumberOfUsersTagPrincipals.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersPrincipals.setText(String.valueOf(getNumberOfPrincipals()));
            holder.textViewNumberOfUsersPrincipals.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersTrustees.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagTrustees.setText("Trustees");
            holder.textViewNumberOfUsersTagTrustees.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersTrustees.setText(String.valueOf(getNumberOfTrustees()));
            holder.textViewNumberOfUsersTrustees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersExStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagExStudents.setText("Ex-students");
            holder.textViewNumberOfUsersTagExStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersExStudents.setText(String.valueOf(getNumberOfExStudents()));
            holder.textViewNumberOfUsersExStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersSchoolAdmin.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagSchoolAdmin.setText("School admins");
            holder.textViewNumberOfUsersTagSchoolAdmin.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersSchoolAdmin.setText(String.valueOf(getNumberOfSchoolAdmins()));
            holder.textViewNumberOfUsersSchoolAdmin.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialNumberUsers.setMinValue(0f);
            holder.chartDialNumberUsers.setMaxValue(100f);

            holder.chartDialNumberUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartNumberOfUsers(view, parentViewHolder);
                }
            });

            performChartNumberOfUsers(holder.chartDialNumberUsers, holder);

            holder.linearLayoutActiveUsers.setVisibility(View.VISIBLE);
            holder.linearLayoutNumberOfActiveUsersRow.setVisibility(View.VISIBLE);

            holder.textViewActiveUsersTag.setText("Number of active users -");
            holder.textViewActiveUsersTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewActiveUsersTag.setTextColor(ContextCompat.getColor(holder.textViewActiveUsersTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfActiveUsersTitle.setText("Active users");
            holder.textViewNumberOfActiveUsersTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTitle.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalNumberOfActiveUsers.setText(String.valueOf(getNumberOfActiveUsers()));
            holder.textViewTotalNumberOfActiveUsers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalNumberOfActiveUsers.setTextColor(ContextCompat.getColor(holder.textViewTotalNumberOfActiveUsers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagStudents.setText("Students");
            holder.textViewNumberOfActiveUsersTagStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersStudents.setText(String.valueOf(getNumberOfActiveStudents()));
            holder.textViewNumberOfActiveUsersStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersGuardians.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagGuardians.setText("Guardians");
            holder.textViewNumberOfActiveUsersTagGuardians.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagGuardians.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersGuardians.setText(String.valueOf(getNumberOfActiveGuardians()));
            holder.textViewNumberOfActiveUsersGuardians.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersGuardians.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersTeachers.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagTeachers.setText("Teachers");
            holder.textViewNumberOfActiveUsersTagTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagTeachers.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersTeachers.setText(String.valueOf(getNumberOfActiveTeachers()));
            holder.textViewNumberOfActiveUsersTeachers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersStaff.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagStaff.setText("Staff");
            holder.textViewNumberOfActiveUsersTagStaff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersStaff.setText(String.valueOf(getNumberOfActiveStaff()));
            holder.textViewNumberOfActiveUsersStaff.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersPrincipals.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagPrincipals.setText("Principals");
            holder.textViewNumberOfActiveUsersTagPrincipals.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagPrincipals.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersPrincipals.setText(String.valueOf(getNumberOfActivePrincipals()));
            holder.textViewNumberOfActiveUsersPrincipals.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersPrincipals.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersTrustees.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagTrustees.setText("Trustees");
            holder.textViewNumberOfActiveUsersTagTrustees.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagTrustees.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersTrustees.setText(String.valueOf(getNumberOfActiveTrustees()));
            holder.textViewNumberOfActiveUsersTrustees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersTrustees.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersExStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagExStudents.setText("Ex-students");
            holder.textViewNumberOfActiveUsersTagExStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagExStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersExStudents.setText(String.valueOf(getNumberOfActiveExStudents()));
            holder.textViewNumberOfActiveUsersExStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersExStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersSchoolAdmin.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagSchoolAdmin.setText("School admins");
            holder.textViewNumberOfActiveUsersTagSchoolAdmin.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagSchoolAdmin.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersTagSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersSchoolAdmin.setText(String.valueOf(getNumberOfActiveSchoolAdmins()));
            holder.textViewNumberOfActiveUsersSchoolAdmin.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersSchoolAdmin.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfActiveUsersSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialNumberActiveUsers.setMinValue(0f);
            holder.chartDialNumberActiveUsers.setMaxValue(100f);

            holder.chartDialNumberActiveUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartNumberOfActiveUsers(parentViewHolder.chartDialNumberActiveUsers, parentViewHolder);
                }
            });

            performChartNumberOfActiveUsers(holder.chartDialNumberActiveUsers, holder);

            holder.linearLayoutPlan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditManageSubscriptionsPlanActivity.class);
                    launchNewIntent.putExtra("subscription_plan_id", getSubscriptionBillPlanId());
                    launchNewIntent.putExtra("type", "update");
                    launchNewIntent.putExtra("activity_title", getSubscriptionBillPlanName());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                if (getIsActive() == 0) {
                    holder.textInputLayoutReasonForDeactivation.setCounterEnabled(true);
                    holder.textInputLayoutReasonForDeactivation.setErrorEnabled(true);
                    holder.textInputLayoutReasonForDeactivation.setCounterMaxLength(100);
                    holder.textInputLayoutReasonForDeactivation.setTypeface(mTypefaceHeading);

                    holder.editTextReasonForDeactivation.setTypeface(mTypefaceSubHeading);
                    holder.editTextReasonForDeactivation.setTextColor(ContextCompat.getColor(
                            holder.editTextReasonForDeactivation.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    SharedPreferences sharedPreferences;
                    sharedPreferences = holder.textInputLayoutReasonForDeactivation.getContext().getSharedPreferences(
                            AppConstants.PREFERENCE_FILE, 0);
                    final int settingTheme = sharedPreferences.getInt("settings_theme", 1);

                    if (settingTheme == 2) {
                        holder.textInputLayoutReasonForDeactivation.setHint("");
                        holder.editTextReasonForDeactivation.setHint("Reason for deactivation");
                        holder.editTextReasonForDeactivation.setHintTextColor(ContextCompat.getColor(
                                holder.textInputLayoutReasonForDeactivation.getContext(),
                                ColorProvider.ColorSecondaryText()));
                    } else {
                        holder.editTextReasonForDeactivation.setHint("");
                        holder.textInputLayoutReasonForDeactivation.setHint("Reason for deactivation");
                    }

                    holder.buttonPayNow.setVisibility(View.VISIBLE);
                    holder.textInputLayoutReasonForDeactivation.setVisibility(View.VISIBLE);
                    holder.editTextReasonForDeactivation.setVisibility(View.VISIBLE);

                    holder.buttonPayNow.setEnabled(false);
                    holder.textInputLayoutReasonForDeactivation.setEnabled(false);
                    holder.editTextReasonForDeactivation.setEnabled(false);

                    holder.buttonPayNow.setText("ACCOUNT DEACTIVATED");
                    holder.buttonPayNow.setTypeface(mTypefaceHeading);
                    holder.buttonPayNow.setBackgroundColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorRed));
                    holder.buttonPayNow.setTextColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorWhite));

                    holder.editTextReasonForDeactivation.setText(getReasonForDeactivation());
                } else if (getBillIsPaid() > 0) {
                    holder.buttonPayNow.setVisibility(View.GONE);
                    holder.textInputLayoutReasonForDeactivation.setVisibility(View.GONE);
                    holder.editTextReasonForDeactivation.setVisibility(View.GONE);
                } else {
                    holder.buttonPayNow.setVisibility(View.VISIBLE);
                    holder.buttonPayNow.setText("Pay now");
                    holder.textInputLayoutReasonForDeactivation.setVisibility(View.GONE);
                    holder.editTextReasonForDeactivation.setVisibility(View.GONE);
                }
            } else {
                if (getIsActive() == 0) {
                    holder.textInputLayoutReasonForDeactivation.setCounterEnabled(true);
                    holder.textInputLayoutReasonForDeactivation.setErrorEnabled(true);
                    holder.textInputLayoutReasonForDeactivation.setCounterMaxLength(100);
                    holder.textInputLayoutReasonForDeactivation.setTypeface(mTypefaceHeading);

                    holder.editTextReasonForDeactivation.setTypeface(mTypefaceSubHeading);
                    holder.editTextReasonForDeactivation.setTextColor(ContextCompat.getColor(holder.editTextReasonForDeactivation.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    SharedPreferences sharedPreferences;
                    sharedPreferences = holder.textInputLayoutReasonForDeactivation.getContext().getSharedPreferences(
                            AppConstants.PREFERENCE_FILE, 0);
                    final int settingTheme = sharedPreferences.getInt("settings_theme", 1);

                    if (settingTheme == 2) {
                        holder.textInputLayoutReasonForDeactivation.setHint("");
                        holder.editTextReasonForDeactivation.setHint("Reason for deactivation");
                        holder.editTextReasonForDeactivation.setHintTextColor(ContextCompat.getColor(
                                holder.textInputLayoutReasonForDeactivation.getContext(),
                                ColorProvider.ColorSecondaryText()));
                    } else {
                        holder.editTextReasonForDeactivation.setHint("");
                        holder.textInputLayoutReasonForDeactivation.setHint("Reason for deactivation");
                    }

                    holder.buttonPayNow.setVisibility(View.VISIBLE);
                    holder.textInputLayoutReasonForDeactivation.setVisibility(View.VISIBLE);
                    holder.editTextReasonForDeactivation.setVisibility(View.VISIBLE);

                    holder.buttonPayNow.setEnabled(false);
                    holder.textInputLayoutReasonForDeactivation.setEnabled(false);
                    holder.editTextReasonForDeactivation.setEnabled(false);

                    holder.buttonPayNow.setText("ACCOUNT DEACTIVATED");
                    holder.buttonPayNow.setTypeface(mTypefaceHeading);

                    holder.editTextReasonForDeactivation.setText(getReasonForDeactivation());

                    holder.buttonPayNow.setBackgroundColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorRed));
                    holder.buttonPayNow.setTextColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorWhite));
                    holder.buttonPayNow.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                                /*Intent launchNewIntent = new Intent(view.getContext(), MakePaymentActivity.class);
                                launchNewIntent.putExtra("subscription_bill_id", getSubscriptionBillId());
                                launchNewIntent.putExtra("amount", getTotalBillPostTax());
                                view.getContext().startActivity(launchNewIntent);*/
                        }
                    });

                } else if (getBillIsPaid() > 0) {
                    holder.buttonPayNow.setVisibility(View.GONE);
                    holder.textInputLayoutReasonForDeactivation.setVisibility(View.GONE);
                    holder.editTextReasonForDeactivation.setVisibility(View.GONE);
                } else {
                    holder.textInputLayoutReasonForDeactivation.setVisibility(View.GONE);
                    holder.editTextReasonForDeactivation.setVisibility(View.GONE);

                    holder.buttonPayNow.setText("Collect payment");
                    holder.buttonPayNow.setTypeface(mTypefaceHeading);
                    holder.buttonPayNow.setVisibility(View.VISIBLE);
                    holder.buttonPayNow.setBackgroundColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorButtonSelect));
                    holder.buttonPayNow.setTextColor(ContextCompat.getColor(holder.buttonPayNow.getContext(), R.color.ColorWhite));
                    holder.buttonPayNow.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), MakePaymentActivity.class);
                            launchNewIntent.putExtra("subscription_bill_id", getSubscriptionBillId());
                            launchNewIntent.putExtra("bill_amount", getTotalBillPostTax());
                            launchNewIntent.putExtra("receiver_upi_id", getReceiverUpiId());
                            launchNewIntent.putExtra("bill_title", getSubscriptionBillTitle());
                            launchNewIntent.putExtra("gstin", getGstin());
                            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                                launchNewIntent.putExtra("is_manual", 1);
                            }else{
                                launchNewIntent.putExtra("is_manual", 0);
                            }
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }
            }
        }

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubscriptionBillTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewBillTitle, getSubscriptionBillTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void performChartNumberOfUsers(View view, ParentViewHolder holder) {
        float numberOfStudents;
        if (getNumberOfStudents() > 0) {
            numberOfStudents = ((float) getNumberOfStudents() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfStudents = 0f;
        }

        float numberOfGuardians;
        if (getNumberOfGuardians() > 0) {
            numberOfGuardians = ((float) getNumberOfGuardians() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfGuardians = 0f;
        }

        float numberOfTeachers;
        if (getNumberOfTeachers() > 0) {
            numberOfTeachers = ((float) getNumberOfTeachers() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfTeachers = 0f;
        }

        float numberOfPrincipals;
        if (getNumberOfPrincipals() > 0) {
            numberOfPrincipals = ((float) getNumberOfPrincipals() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfPrincipals = 0f;
        }

        float numberOfStaff;
        if (getNumberOfStaff() > 0) {
            numberOfStaff = ((float) getNumberOfStaff() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfStaff = 0f;
        }

        float numberOfTrustees;
        if (getNumberOfTrustees() > 0) {
            numberOfTrustees = ((float) getNumberOfTrustees() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfTrustees = 0f;
        }

        float numberOfExStudents;
        if (getNumberOfExStudents() > 0) {
            numberOfExStudents = ((float) getNumberOfExStudents() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfExStudents = 0f;
        }

        float numberOfSchoolAdmins;
        if (getNumberOfSchoolAdmins() > 0) {
            numberOfSchoolAdmins = ((float) getNumberOfSchoolAdmins() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfSchoolAdmins = 0f;
        }

        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue(numberOfStudents, ContextCompat.getColor(view.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfGuardians, ContextCompat.getColor(view.getContext(),
                R.color.GuardianColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfTeachers, ContextCompat.getColor(view.getContext(),
                R.color.TeacherColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfPrincipals, ContextCompat.getColor(view.getContext(),
                R.color.PrincipalColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfStaff, ContextCompat.getColor(view.getContext(),
                R.color.StaffColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfTrustees, ContextCompat.getColor(view.getContext(),
                R.color.TrusteeColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfExStudents, ContextCompat.getColor(view.getContext(),
                R.color.ExStudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSchoolAdmins, ContextCompat.getColor(view.getContext(),
                R.color.SchoolAdminColorPrimary)));
        holder.chartDialNumberUsers.setValues(fitChartValues);
    }

    private void performChartNumberOfActiveUsers(View view, ParentViewHolder holder) {
        float numberOfStudents;
        if (getNumberOfStudents() > 0) {
            numberOfStudents = ((float) getNumberOfStudents() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfStudents = 0f;
        }

        float numberOfGuardians;
        if (getNumberOfGuardians() > 0) {
            numberOfGuardians = ((float) getNumberOfGuardians() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfGuardians = 0f;
        }

        float numberOfTeachers;
        if (getNumberOfTeachers() > 0) {
            numberOfTeachers = ((float) getNumberOfTeachers() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfTeachers = 0f;
        }

        float numberOfPrincipals;
        if (getNumberOfPrincipals() > 0) {
            numberOfPrincipals = ((float) getNumberOfPrincipals() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfPrincipals = 0f;
        }

        float numberOfStaff;
        if (getNumberOfStaff() > 0) {
            numberOfStaff = ((float) getNumberOfStaff() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfStaff = 0f;
        }

        float numberOfTrustees;
        if (getNumberOfTrustees() > 0) {
            numberOfTrustees = ((float) getNumberOfTrustees() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfTrustees = 0f;
        }

        float numberOfExStudents;
        if (getNumberOfExStudents() > 0) {
            numberOfExStudents = ((float) getNumberOfExStudents() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfExStudents = 0f;
        }

        float numberOfSchoolAdmins;
        if (getNumberOfSchoolAdmins() > 0) {
            numberOfSchoolAdmins = ((float) getNumberOfSchoolAdmins() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfSchoolAdmins = 0f;
        }

        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue(numberOfStudents, ContextCompat.getColor(view.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfGuardians, ContextCompat.getColor(view.getContext(),
                R.color.GuardianColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfTeachers, ContextCompat.getColor(view.getContext(),
                R.color.TeacherColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfPrincipals, ContextCompat.getColor(view.getContext(),
                R.color.PrincipalColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfStaff, ContextCompat.getColor(view.getContext(),
                R.color.StaffColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfTrustees, ContextCompat.getColor(view.getContext(),
                R.color.TrusteeColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfExStudents, ContextCompat.getColor(view.getContext(),
                R.color.ExStudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSchoolAdmins, ContextCompat.getColor(view.getContext(),
                R.color.SchoolAdminColorPrimary)));
        holder.chartDialNumberActiveUsers.setValues(fitChartValues);
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSubscriptionBillTitle() != null) {
            name = getSubscriptionBillTitle();
            Log.v(TAG, "filter called! " + getSubscriptionBillTitle().toLowerCase().trim().contains(constraint));
        }
        return (getSubscriptionBillTitle() != null && name.toLowerCase().trim().contains(constraint));

    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private CardView cardViewRootLayout;
        private TextView textViewBillTitle;
        private TextView textViewDateTag;
        private TextView textViewActiveTag;
        private TextView textViewFinalTag;

        private TextView textViewTotalAmount;

        private TextView textViewBillPreTaxTag;
        private TextView textViewBillPreTax;

        private TextView textViewTaxTag;
        private TextView textViewTax;

        private TextView textViewActiveStudentsTag;
        private TextView textViewActiveStudents;

        private TextView textViewChargePerActiveStudentsTag;
        private TextView textViewChargePerActiveStudents;

        private TextView textViewChargeForActiveStudentsTag;
        private TextView textViewChargeForActiveStudents;

        private TextView textViewSmsSentTag;
        private TextView textViewNumberOfSmsSent;

        private TextView textViewChargePerSmsSentTag;
        private TextView textViewChargePerSmsSent;

        private TextView textViewChargeForSmsSentTag;
        private TextView textViewChargeForSmsSent;

        private LinearLayout linearLayoutNumberOfApiCalls;
        private TextView textViewNumberOfApiCallsTag;
        private TextView textViewNumberOfApiCalls;

        private LinearLayout linearLayoutTotalSizeOfApiCalls;
        private TextView textViewTotalSizeOfApiCallsTag;
        private TextView textViewTotalSizeOfApiCalls;

        private LinearLayout linearLayoutNumberOfFirebaseNotifications;
        private TextView textViewNumberOfFirebaseNotificationsTag;
        private TextView textViewNumberOfFirebaseNotifications;

        private LinearLayout linearLayoutTotalSizeOfFirebaseStorage;
        private TextView textViewTotalSizeOfFirebaseStorageTag;
        private TextView textViewTotalSizeOfFirebaseStorage;

        private TextView textViewLiveDate;
        private TextView textViewDueDate;
        private TextView textViewGracePeriodDate;
        private TextView textViewPaidDate;
        private TextView textViewNumberOfPlanDaysLeft;
        private TextView textViewIsPrePaid;

        private LinearLayout linearLayoutPlan;
        private LinearLayout linearLayoutMainPlan;
        private TextView textViewPlanTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewPlan, relativeLayoutInnerTextViewPlan;
        private CircleImageView circleImageViewPicPlan;
        private TextView textViewAbbPlan;
        private TextView textViewPlanTitle;


        private LinearLayout linearLayoutSchool;
        private LinearLayout linearLayoutMainSchool;
        private TextView textViewSchoolTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewSchool, relativeLayoutInnerTextViewSchool;
        private CircleImageView circleImageViewPicSchool;
        private TextView textViewAbbSchool;
        private TextView textViewSchoolTitle;


        private LinearLayout linearLayoutCollected;
        private LinearLayout linearLayoutMainCollected;
        private TextView textViewCollectedTag;
        private RelativeLayout relativeLayoutOuterCircleImageViewCollected, relativeLayoutInnerTextViewCollected;
        private CircleImageView circleImageViewPicCollected;
        private TextView textViewAbbCollected;
        private TextView textViewCollectedTitle;
        private TextView textViewCollectedDescription;


        private LinearLayout linearLayoutUsers;
        private TextView textViewUsersTag;
        private FitChart chartDialNumberUsers;
        private TextView textViewTotalNumberOfUsers;
        private TextView textViewNumberOfUsersTitle;
        private LinearLayout linearLayoutNumberOfUsersRow;

        private LinearLayout linearLayoutMainNumberOfUsersStudents;
        private TextView textViewNumberOfUsersTagStudents;
        private TextView textViewNumberOfUsersStudents;

        private LinearLayout linearLayoutMainNumberOfUsersGuardians;
        private TextView textViewNumberOfUsersTagGuardians;
        private TextView textViewNumberOfUsersGuardians;

        private LinearLayout linearLayoutMainNumberOfUsersTeachers;
        private TextView textViewNumberOfUsersTagTeachers;
        private TextView textViewNumberOfUsersTeachers;

        private LinearLayout linearLayoutMainNumberOfUsersStaff;
        private TextView textViewNumberOfUsersTagStaff;
        private TextView textViewNumberOfUsersStaff;

        private LinearLayout linearLayoutMainNumberOfUsersPrincipals;
        private TextView textViewNumberOfUsersTagPrincipals;
        private TextView textViewNumberOfUsersPrincipals;

        private LinearLayout linearLayoutMainNumberOfUsersTrustees;
        private TextView textViewNumberOfUsersTagTrustees;
        private TextView textViewNumberOfUsersTrustees;

        private LinearLayout linearLayoutMainNumberOfUsersExStudents;
        private TextView textViewNumberOfUsersTagExStudents;
        private TextView textViewNumberOfUsersExStudents;

        private LinearLayout linearLayoutMainNumberOfUsersSchoolAdmin;
        private TextView textViewNumberOfUsersTagSchoolAdmin;
        private TextView textViewNumberOfUsersSchoolAdmin;


        private LinearLayout linearLayoutActiveUsers;
        private TextView textViewActiveUsersTag;
        private FitChart chartDialNumberActiveUsers;
        private TextView textViewTotalNumberOfActiveUsers;
        private TextView textViewNumberOfActiveUsersTitle;
        private LinearLayout linearLayoutNumberOfActiveUsersRow;

        private LinearLayout linearLayoutMainNumberOfActiveUsersStudents;
        private TextView textViewNumberOfActiveUsersTagStudents;
        private TextView textViewNumberOfActiveUsersStudents;

        private LinearLayout linearLayoutMainNumberOfActiveUsersGuardians;
        private TextView textViewNumberOfActiveUsersTagGuardians;
        private TextView textViewNumberOfActiveUsersGuardians;

        private LinearLayout linearLayoutMainNumberOfActiveUsersTeachers;
        private TextView textViewNumberOfActiveUsersTagTeachers;
        private TextView textViewNumberOfActiveUsersTeachers;

        private LinearLayout linearLayoutMainNumberOfActiveUsersStaff;
        private TextView textViewNumberOfActiveUsersTagStaff;
        private TextView textViewNumberOfActiveUsersStaff;

        private LinearLayout linearLayoutMainNumberOfActiveUsersPrincipals;
        private TextView textViewNumberOfActiveUsersTagPrincipals;
        private TextView textViewNumberOfActiveUsersPrincipals;

        private LinearLayout linearLayoutMainNumberOfActiveUsersTrustees;
        private TextView textViewNumberOfActiveUsersTagTrustees;
        private TextView textViewNumberOfActiveUsersTrustees;

        private LinearLayout linearLayoutMainNumberOfActiveUsersExStudents;
        private TextView textViewNumberOfActiveUsersTagExStudents;
        private TextView textViewNumberOfActiveUsersExStudents;

        private LinearLayout linearLayoutMainNumberOfActiveUsersSchoolAdmin;
        private TextView textViewNumberOfActiveUsersTagSchoolAdmin;
        private TextView textViewNumberOfActiveUsersSchoolAdmin;

        private TextInputLayout textInputLayoutReasonForDeactivation;
        private EditText editTextReasonForDeactivation;

        private Button buttonPayNow;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);


            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewBillTitle = view.findViewById(R.id.text_view_bill_title);
            this.textViewDateTag = view.findViewById(R.id.text_view_date_tag);
            this.textViewActiveTag = view.findViewById(R.id.text_view_active_tag);
            this.textViewFinalTag = view.findViewById(R.id.text_view_final_tag);

            this.textViewTotalAmount = view.findViewById(R.id.text_view_total_amount);

            this.textViewBillPreTaxTag = view.findViewById(R.id.text_view_bill_pre_tax_tag);
            this.textViewBillPreTax = view.findViewById(R.id.text_view_bill_pre_tax);

            this.textViewTaxTag = view.findViewById(R.id.text_view_tax_tag);
            this.textViewTax = view.findViewById(R.id.text_view_tax);

            this.textViewActiveStudentsTag = view.findViewById(R.id.text_view_active_students_tag);
            this.textViewActiveStudents = view.findViewById(R.id.text_view_active_students);

            this.textViewChargePerActiveStudentsTag = view.findViewById(R.id.text_view_charge_per_active_student_tag);
            this.textViewChargePerActiveStudents = view.findViewById(R.id.text_view_charge_per_active_student);

            this.textViewChargeForActiveStudentsTag = view.findViewById(R.id.text_view_charge_for_active_students_tag);
            this.textViewChargeForActiveStudents = view.findViewById(R.id.text_view_charge_for_active_students);

            this.textViewSmsSentTag = view.findViewById(R.id.text_view_sms_sent_tag);
            this.textViewNumberOfSmsSent = view.findViewById(R.id.text_view_sms_sent);

            this.textViewChargePerSmsSentTag = view.findViewById(R.id.text_view_charge_per_sms_sent_tag);
            this.textViewChargePerSmsSent = view.findViewById(R.id.text_view_charge_per_sms_sent);

            this.textViewChargeForSmsSentTag = view.findViewById(R.id.text_view_charge_for_sms_sent_tag);
            this.textViewChargeForSmsSent = view.findViewById(R.id.text_view_charge_for_sms_sent);

            this.linearLayoutNumberOfApiCalls = view.findViewById(R.id.linear_layout_number_of_api_calls);
            this.textViewNumberOfApiCallsTag = view.findViewById(R.id.text_view_number_of_api_calls_tag);
            this.textViewNumberOfApiCalls = view.findViewById(R.id.text_view_number_of_api_calls);

            this.linearLayoutTotalSizeOfApiCalls = view.findViewById(R.id.linear_layout_total_size_of_api_calls);
            this.textViewTotalSizeOfApiCallsTag = view.findViewById(R.id.text_view_total_size_of_api_calls_tag);
            this.textViewTotalSizeOfApiCalls = view.findViewById(R.id.text_view_total_size_of_api_calls);

            this.linearLayoutNumberOfFirebaseNotifications = view.findViewById(R.id.linear_layout_number_of_firebase_notifications);
            this.textViewNumberOfFirebaseNotificationsTag = view.findViewById(R.id.text_view_number_of_firebase_notifications_tag);
            this.textViewNumberOfFirebaseNotifications = view.findViewById(R.id.text_view_number_of_firebase_notifications);

            this.linearLayoutTotalSizeOfFirebaseStorage = view.findViewById(R.id.linear_layout_total_size_of_firebase_storage);
            this.textViewTotalSizeOfFirebaseStorageTag = view.findViewById(R.id.text_view_total_size_of_firebase_storage_tag);
            this.textViewTotalSizeOfFirebaseStorage = view.findViewById(R.id.text_view_total_size_of_firebase_storage);

            this.textViewLiveDate = view.findViewById(R.id.text_view_live_date);
            this.textViewDueDate = view.findViewById(R.id.text_view_due_date);
            this.textViewGracePeriodDate = view.findViewById(R.id.text_view_grace_period_date);
            this.textViewPaidDate = view.findViewById(R.id.text_view_paid_date);
            this.textViewNumberOfPlanDaysLeft = view.findViewById(R.id.text_view_number_of_plan_days_left);
            this.textViewIsPrePaid = view.findViewById(R.id.text_view_is_pre_paid);


            this.linearLayoutPlan = view.findViewById(R.id.linear_layout_plan);
            this.textViewPlanTag = view.findViewById(R.id.text_view_plan_tag);

            this.linearLayoutMainPlan = view.findViewById(R.id.linear_layout_main_plan);
            this.relativeLayoutOuterCircleImageViewPlan = view.findViewById(R.id.relative_layout_outer_circle_image_view_plan);
            this.circleImageViewPicPlan = view.findViewById(R.id.circle_image_view_pic_plan);

            this.relativeLayoutInnerTextViewPlan = view.findViewById(R.id.relative_layout_inner_text_view_plan);
            this.textViewAbbPlan = view.findViewById(R.id.text_view_abb_plan);

            this.textViewPlanTitle = view.findViewById(R.id.text_view_plan_title);


            this.linearLayoutSchool = view.findViewById(R.id.linear_layout_school);
            this.textViewSchoolTag = view.findViewById(R.id.text_view_school_tag);

            this.linearLayoutMainSchool = view.findViewById(R.id.linear_layout_main_school);
            this.relativeLayoutOuterCircleImageViewSchool = view.findViewById(R.id.relative_layout_outer_circle_image_view_school);
            this.circleImageViewPicSchool = view.findViewById(R.id.circle_image_view_pic_school);

            this.relativeLayoutInnerTextViewSchool = view.findViewById(R.id.relative_layout_inner_text_view_school);
            this.textViewAbbSchool = view.findViewById(R.id.text_view_abb_school);

            this.textViewSchoolTitle = view.findViewById(R.id.text_view_school_title);


            this.linearLayoutCollected = view.findViewById(R.id.linear_layout_collected);
            this.textViewCollectedTag = view.findViewById(R.id.text_view_collected_tag);

            this.linearLayoutMainCollected = view.findViewById(R.id.linear_layout_main_collected);
            this.relativeLayoutOuterCircleImageViewCollected = view.findViewById(R.id.relative_layout_outer_circle_image_view_collected);
            this.circleImageViewPicCollected = view.findViewById(R.id.circle_image_view_pic_collected);

            this.relativeLayoutInnerTextViewCollected = view.findViewById(R.id.relative_layout_inner_text_view_collected);
            this.textViewAbbCollected = view.findViewById(R.id.text_view_abb_collected);

            this.textViewCollectedTitle = view.findViewById(R.id.text_view_collected_title);
            this.textViewCollectedDescription = view.findViewById(R.id.text_view_collected_description);


            this.linearLayoutUsers = view.findViewById(R.id.linear_layout_users);
            this.textViewUsersTag = view.findViewById(R.id.text_view_users_tag);
            this.chartDialNumberUsers = view.findViewById(R.id.chart_dial_number_users);
            this.textViewTotalNumberOfUsers = view.findViewById(R.id.text_view_total_number_of_users);
            this.textViewNumberOfUsersTitle = view.findViewById(R.id.text_view_number_of_users_title);
            this.linearLayoutNumberOfUsersRow = view.findViewById(R.id.linear_layout_number_of_users_row);

            this.linearLayoutMainNumberOfUsersStudents = view.findViewById(R.id.linear_layout_main_number_of_users_students);
            this.textViewNumberOfUsersTagStudents = view.findViewById(R.id.text_view_number_of_users_tag_students);
            this.textViewNumberOfUsersStudents = view.findViewById(R.id.text_view_number_of_users_students);

            this.linearLayoutMainNumberOfUsersGuardians = view.findViewById(R.id.linear_layout_main_number_of_users_guardians);
            this.textViewNumberOfUsersTagGuardians = view.findViewById(R.id.text_view_number_of_users_tag_guardians);
            this.textViewNumberOfUsersGuardians = view.findViewById(R.id.text_view_number_of_users_guardians);

            this.linearLayoutMainNumberOfUsersTeachers = view.findViewById(R.id.linear_layout_main_number_of_users_teachers);
            this.textViewNumberOfUsersTagTeachers = view.findViewById(R.id.text_view_number_of_users_tag_teachers);
            this.textViewNumberOfUsersTeachers = view.findViewById(R.id.text_view_number_of_users_teachers);

            this.linearLayoutMainNumberOfUsersStaff = view.findViewById(R.id.linear_layout_main_number_of_users_staff);
            this.textViewNumberOfUsersTagStaff = view.findViewById(R.id.text_view_number_of_users_tag_staff);
            this.textViewNumberOfUsersStaff = view.findViewById(R.id.text_view_number_of_users_staff);

            this.linearLayoutMainNumberOfUsersPrincipals = view.findViewById(R.id.linear_layout_main_number_of_users_principals);
            this.textViewNumberOfUsersTagPrincipals = view.findViewById(R.id.text_view_number_of_users_tag_principals);
            this.textViewNumberOfUsersPrincipals = view.findViewById(R.id.text_view_number_of_users_principals);

            this.linearLayoutMainNumberOfUsersTrustees = view.findViewById(R.id.linear_layout_main_number_of_users_trustees);
            this.textViewNumberOfUsersTagTrustees = view.findViewById(R.id.text_view_number_of_users_tag_trustees);
            this.textViewNumberOfUsersTrustees = view.findViewById(R.id.text_view_number_of_users_trustees);

            this.linearLayoutMainNumberOfUsersExStudents = view.findViewById(R.id.linear_layout_main_number_of_users_ex_students);
            this.textViewNumberOfUsersTagExStudents = view.findViewById(R.id.text_view_number_of_users_tag_ex_students);
            this.textViewNumberOfUsersExStudents = view.findViewById(R.id.text_view_number_of_users_ex_students);

            this.linearLayoutMainNumberOfUsersSchoolAdmin = view.findViewById(R.id.linear_layout_main_number_of_users_school_admins);
            this.textViewNumberOfUsersTagSchoolAdmin = view.findViewById(R.id.text_view_number_of_users_tag_school_admins);
            this.textViewNumberOfUsersSchoolAdmin = view.findViewById(R.id.text_view_number_of_users_school_admins);


            this.linearLayoutActiveUsers = view.findViewById(R.id.linear_layout_active_users);
            this.textViewActiveUsersTag = view.findViewById(R.id.text_view_active_users_tag);
            this.chartDialNumberActiveUsers = view.findViewById(R.id.chart_dial_number_active_users);
            this.textViewTotalNumberOfActiveUsers = view.findViewById(R.id.text_view_total_number_of_active_users);
            this.textViewNumberOfActiveUsersTitle = view.findViewById(R.id.text_view_number_of_active_users_title);
            this.linearLayoutNumberOfActiveUsersRow = view.findViewById(R.id.linear_layout_number_of_active_users_row);

            this.linearLayoutMainNumberOfActiveUsersStudents = view.findViewById(R.id.linear_layout_main_number_of_active_users_students);
            this.textViewNumberOfActiveUsersTagStudents = view.findViewById(R.id.text_view_number_of_active_users_tag_students);
            this.textViewNumberOfActiveUsersStudents = view.findViewById(R.id.text_view_number_of_active_users_students);

            this.linearLayoutMainNumberOfActiveUsersGuardians = view.findViewById(R.id.linear_layout_main_number_of_active_users_guardians);
            this.textViewNumberOfActiveUsersTagGuardians = view.findViewById(R.id.text_view_number_of_active_users_tag_guardians);
            this.textViewNumberOfActiveUsersGuardians = view.findViewById(R.id.text_view_number_of_active_users_guardians);

            this.linearLayoutMainNumberOfActiveUsersTeachers = view.findViewById(R.id.linear_layout_main_number_of_active_users_teachers);
            this.textViewNumberOfActiveUsersTagTeachers = view.findViewById(R.id.text_view_number_of_active_users_tag_teachers);
            this.textViewNumberOfActiveUsersTeachers = view.findViewById(R.id.text_view_number_of_active_users_teachers);

            this.linearLayoutMainNumberOfActiveUsersStaff = view.findViewById(R.id.linear_layout_main_number_of_active_users_staff);
            this.textViewNumberOfActiveUsersTagStaff = view.findViewById(R.id.text_view_number_of_active_users_tag_staff);
            this.textViewNumberOfActiveUsersStaff = view.findViewById(R.id.text_view_number_of_active_users_staff);

            this.linearLayoutMainNumberOfActiveUsersPrincipals = view.findViewById(R.id.linear_layout_main_number_of_active_users_principals);
            this.textViewNumberOfActiveUsersTagPrincipals = view.findViewById(R.id.text_view_number_of_active_users_tag_principals);
            this.textViewNumberOfActiveUsersPrincipals = view.findViewById(R.id.text_view_number_of_active_users_principals);

            this.linearLayoutMainNumberOfActiveUsersTrustees = view.findViewById(R.id.linear_layout_main_number_of_active_users_trustees);
            this.textViewNumberOfActiveUsersTagTrustees = view.findViewById(R.id.text_view_number_of_active_users_tag_trustees);
            this.textViewNumberOfActiveUsersTrustees = view.findViewById(R.id.text_view_number_of_active_users_trustees);

            this.linearLayoutMainNumberOfActiveUsersExStudents = view.findViewById(R.id.linear_layout_main_number_of_active_users_ex_students);
            this.textViewNumberOfActiveUsersTagExStudents = view.findViewById(R.id.text_view_number_of_active_users_tag_ex_students);
            this.textViewNumberOfActiveUsersExStudents = view.findViewById(R.id.text_view_number_of_active_users_ex_students);

            this.linearLayoutMainNumberOfActiveUsersSchoolAdmin = view.findViewById(R.id.linear_layout_main_number_of_active_users_school_admins);
            this.textViewNumberOfActiveUsersTagSchoolAdmin = view.findViewById(R.id.text_view_number_of_active_users_tag_school_admins);
            this.textViewNumberOfActiveUsersSchoolAdmin = view.findViewById(R.id.text_view_number_of_active_users_school_admins);

            this.textInputLayoutReasonForDeactivation = view.findViewById(R.id.text_input_layout_reason_for_deactivation);
            this.editTextReasonForDeactivation = view.findViewById(R.id.edit_text_reason_for_deactivation);

            this.buttonPayNow = view.findViewById(R.id.button_pay_now);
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
        return "SchoolAdminOverviewSimpleItem[" + super.toString() + "]";
    }

}