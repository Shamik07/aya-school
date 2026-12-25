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
import in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditManageSubscriptionsPlanActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSubscriptionsPlansSimpleItem extends ManageSubscriptionsPlansAbstractModelItem<ManageSubscriptionsPlansSimpleItem.ParentViewHolder>
        implements IFlexible<ManageSubscriptionsPlansSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageSubscriptionsPlansSimpleItem.class.getSimpleName();

    public ManageSubscriptionsPlansSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_subscription_plan;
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
                holder.rootLayout.setVisibility(getManageSubscriptionsPlanRootLayout());
            }catch (Exception e){
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.rootLayout.getVisibility() == View.VISIBLE) {
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                        holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

                holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
                holder.textViewPlanName.setText(getSubscriptionPlanTitle());
                holder.textViewPlanName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewPlanName.setTextColor(ContextCompat.getColor(
                        holder.textViewPlanName.getContext(),ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                        holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

                holder.textViewChargePerStudent.setText("Charge per student - "+String.valueOf(getChargePerStudent()));
                holder.textViewChargePerStudent.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewChargePerStudent.setTextColor(ContextCompat.getColor(
                        holder.textViewChargePerStudent.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfDays.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDays.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfDays.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfDays.setText(String.valueOf(getNumberOfDays()));
                holder.textViewNumberOfDays.setBackground(ContextCompat.getDrawable(
                        holder.textViewNumberOfDays.getContext(),CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewNumberOfActiveClients.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfActiveClients.getContext(), R.color.ColorWhite));
                holder.textViewNumberOfActiveClients.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewNumberOfActiveClients.setText(String.valueOf(getNumberOfActiveClients()));
                holder.textViewNumberOfActiveClients.setBackground(ContextCompat.getDrawable(
                        holder.itemView.getContext(),R.drawable.circle_user_available));

                if(getSubscriptionPlanHasImage() > 0) {
                    holder.circleImageViewPlanPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewPlanPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewPlanAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewPlanAbb.setVisibility(View.GONE);
                    holder.textViewPlanAbb.setVisibility(View.GONE);

                    String imageLink = getSubscriptionPlanImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPlanPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewPlanPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewPlanPic.getContext()).clear(
                                holder.circleImageViewPlanPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewPlanPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    holder.circleImageViewPlanPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewPlanPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }else{
                    holder.circleImageViewPlanPic.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewPlanPic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewPlanAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewPlanAbb.setVisibility(View.VISIBLE);
                    holder.textViewPlanAbb.setVisibility(View.VISIBLE);

                    holder.textViewPlanAbb.setText(getSubscriptionPlanAbb());
                    holder.textViewPlanAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewPlanAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewPlanAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewPlanAbb.setBackground(ContextCompat.getDrawable(holder.textViewPlanAbb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }
            }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditManageSubscriptionsPlanActivity.class);
                launchNewIntent.putExtra("type","edit");
                launchNewIntent.putExtra("activity_title",getSubscriptionPlanTitle());
                launchNewIntent.putExtra("subscription_plan_id",getSubscriptionPlanId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSubscriptionPlanTitle() != null && getSubscriptionPlanTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewPlanName, getSubscriptionPlanTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageSubscriptionsPlanAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getSubscriptionPlanTitle() != null) {
            name = getSubscriptionPlanTitle();
            Log.v(TAG, "filter called! " + getSubscriptionPlanTitle().toLowerCase().trim().contains(constraint));
        }

        return (getSubscriptionPlanTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain,relativeLayoutImageViewPlanPic,relativeLayoutOuterTextViewPlanAbb,
        relativeLayoutInnerTextViewPlanAbb;
        private CircleImageView circleImageViewPlanPic;
        private TextView textViewPlanAbb,textViewPlanName,
                textViewChargePerStudent,textViewNumberOfDays,textViewNumberOfActiveClients;
        private View viewDivider;



        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_manage_subscription_plan);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewPlanPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_subscription_plan_pic);
            this.circleImageViewPlanPic = (CircleImageView) view.findViewById(R.id.circle_image_view_subscription_plan_pic);

            this.relativeLayoutOuterTextViewPlanAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_subscription_plan_abb);
            this.relativeLayoutInnerTextViewPlanAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_subscription_plan_abb);
            this.textViewPlanAbb = (TextView) view.findViewById(R.id.text_view_subscription_plan_abb);

            this.textViewNumberOfActiveClients = (TextView) view.findViewById(R.id.text_view_number_of_active_clients);

            this.textViewPlanName = (TextView) view.findViewById(R.id.text_view_subscription_plan_name);
            this.textViewChargePerStudent = (TextView) view.findViewById(R.id.text_view_charge_per_student);
            this.textViewNumberOfDays = (TextView) view.findViewById(R.id.text_view_number_of_days);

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
        return "ManageSubscriptionsPlansSimpleItem[" + super.toString() + "]";
    }

}