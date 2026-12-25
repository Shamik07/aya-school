package in.thinktek.aayaa.viewholder.manageSubscriptions;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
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

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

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
import in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditManageSubscriptionsClientActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSubscriptionsClientsSimpleItem extends ManageSubscriptionsClientsAbstractModelItem<ManageSubscriptionsClientsSimpleItem.ParentViewHolder>
        implements IFlexible<ManageSubscriptionsClientsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageSubscriptionsClientsSimpleItem.class.getSimpleName();

    public ManageSubscriptionsClientsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_subscription_client;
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
                holder.rootLayout.setVisibility(getManageSubscriptionsClientRootLayout());
            }catch (Exception e){
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.rootLayout.getVisibility() == View.VISIBLE) {
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                        holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

                holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
                holder.textViewClientTitle.setText(getSchoolTitle());
                holder.textViewClientTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewClientTitle.setTextColor(ContextCompat.getColor(
                        holder.textViewClientTitle.getContext(),ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.textViewStreamName.setText("Stream - "+getSubscriptionStreamTitle());
                holder.textViewStreamName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewStreamName.setTextColor(ContextCompat.getColor(holder.textViewStreamName.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDateCreated.setText("Date joined - "+getDateCreated());
                holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewCurrentPlanName.setText("Plan - "+getSubscriptionPlanTitle());
                holder.textViewCurrentPlanName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCurrentPlanName.setTextColor(ContextCompat.getColor(holder.textViewCurrentPlanName.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewTotalAmount.setText("Total amount paid - "+String.valueOf(getSubscriptionClientTotalPaidAmount()));
                holder.textViewTotalAmount.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTotalAmount.setTextColor(ContextCompat.getColor(holder.textViewTotalAmount.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfStudents.setText("Active students - "+String.valueOf(getSubscriptionBillNumberOfActiveStudents()));
                holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfUsers.setText("Active users - "+getSubscriptionBillNumberOfActiveUsers());
                holder.textViewNumberOfUsers.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfUsers.setTextColor(ContextCompat.getColor(holder.textViewCurrentPlanName.getContext(),
                        ColorProvider.ColorSecondaryText()));

                if(getSchoolIsActive() > 0){
                    holder.imageViewUserIsActive.setImageResource(R.drawable.ic_request_approved_24dp);
                }else{
                    holder.imageViewUserIsActive.setImageResource(R.drawable.ic_request_denied_24dp);
                }

                if(getSchoolHasImage() > 0) {
                    holder.circleImageViewClientPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewClientPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewClientAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewClientAbb.setVisibility(View.GONE);
                    holder.textViewClientAbb.setVisibility(View.GONE);

                    String imageLink = getSchoolImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewClientPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewClientPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewClientPic.getContext()).clear(
                                holder.circleImageViewClientPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewClientPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewClientPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewClientPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }else{
                    holder.circleImageViewClientPic.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewClientPic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewClientAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewClientAbb.setVisibility(View.VISIBLE);
                    holder.textViewClientAbb.setVisibility(View.VISIBLE);

                    holder.textViewClientAbb.setText(getSchoolAbb());
                    holder.textViewClientAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewClientAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewClientAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewClientAbb.setBackground(ContextCompat.getDrawable(
                            holder.textViewClientAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }
            }

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSchoolTitle() != null && getSchoolTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewClientTitle, getSchoolTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditManageSubscriptionsClientActivity.class);
                launchNewIntent.putExtra("type","edit");
                launchNewIntent.putExtra("activity_title",getSchoolTitle());
                launchNewIntent.putExtra("subscription_client_id",getSubscriptionClientId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setManageSubscriptionsClientAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";

        if (getSchoolTitle() != null) {
            name = getSchoolTitle();
            Log.v(TAG, "filter called! " + getSchoolTitle().toLowerCase().trim().contains(constraint));
        }

        return (getSchoolTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain,relativeLayoutImageViewClientPic,relativeLayoutOuterTextViewClientAbb,
        relativeLayoutInnerTextViewClientAbb;
        private CircleImageView circleImageViewClientPic;
        private TextView textViewClientAbb,textViewClientTitle,textViewStreamName,textViewTotalAmount,
                textViewCurrentPlanName,textViewNumberOfStudents,textViewNumberOfUsers,textViewDateCreated;
        private ImageView imageViewUserIsActive;
        private View viewDivider;



        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_manage_subscription_client);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main_manage_subscription_client);

            this.relativeLayoutImageViewClientPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_pic_manage_subscription_client);
            this.circleImageViewClientPic = (CircleImageView) view.findViewById(R.id.circle_image_view_pic_manage_subscription_client);

            this.relativeLayoutOuterTextViewClientAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_abb_manage_subscription_client);
            this.relativeLayoutInnerTextViewClientAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_abb_manage_subscription_client);
            this.textViewClientAbb = (TextView) view.findViewById(R.id.text_view_abb_manage_subscription_client);

            this.textViewClientTitle = (TextView) view.findViewById(R.id.text_view_client_title_manage_subscription_client);
            this.textViewStreamName = (TextView) view.findViewById(R.id.text_view_stream_manage_subscription_client);
            this.textViewDateCreated = (TextView) view.findViewById(R.id.text_view_date_created_manage_subscription_client);
            this.textViewCurrentPlanName = (TextView) view.findViewById(R.id.text_view_current_plan_manage_subscription_client);
            this.textViewTotalAmount = (TextView) view.findViewById(R.id.text_view_total_amount_manage_subscription_client);

            this.textViewNumberOfStudents = (TextView) view.findViewById(R.id.text_view_students_manage_subscription_client);
            this.textViewNumberOfUsers = (TextView) view.findViewById(R.id.text_view_total_users_manage_subscription_client);

            this.imageViewUserIsActive = (ImageView) view.findViewById(R.id.image_view_is_active_manage_subscription_client);

            this.viewDivider = (View) view.findViewById(R.id.view_divider);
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
        return "ManageSubscriptionsClientsSimpleItem[" + super.toString() + "]";
    }

}