package in.thinktek.aayaa.viewholder;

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

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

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
import in.thinktek.aayaa.ui.activity.createEditView.finances.CreateEditViewCashFlowActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class CashFlowSubItem extends CashFlowAbstractModelItem<CashFlowSubItem.ChildViewHolder>
        implements ISectionable<CashFlowSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = CashFlowSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public CashFlowSubItem(String id) {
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
        return R.layout.list_item_cash_flow;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getCashFlowTitle() != null && getCashFlowTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getCashFlowTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewTitle.setText(getCashFlowTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if(getType().equalsIgnoreCase("student_fee")){
                holder.textViewType.setText("Student fee");
            }else if(getType().equalsIgnoreCase("salary")){
                holder.textViewType.setText("Salary");
            }else{
                holder.textViewType.setText(getType());
            }

            holder.textViewType.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewType.setTextColor(ContextCompat.getColor(
                    holder.textViewType.getContext(),
                    ColorProvider.ColorPrimaryText()));

            NumberFormat indiaFormat = NumberFormat.getCurrencyInstance(new Locale("en", "in"));

            holder.textViewTotal.setText(indiaFormat.format(getAmount()).replaceAll("\\.00", "") + " ₹");
            if(getIsIncome() > 0){
                holder.textViewTotal.setBackground(ContextCompat.getDrawable(
                        holder.textViewTotal.getContext(),R.drawable.bg_bubble_attendance_present));
            }else{
                holder.textViewTotal.setBackground(ContextCompat.getDrawable(
                        holder.textViewTotal.getContext(),R.drawable.bg_bubble_attendance_absent));
            }

            holder.textViewTotal.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotal.setTextColor(ContextCompat.getColor(
                    holder.textViewTotal.getContext(), R.color.ColorWhite));


            holder.textViewUserName.setText(getCreatedByUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getCreatedByUserSubAccountType())));

            holder.textViewDate.setText(getDateCreated());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(
                    holder.textViewDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getCreatedByUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getCreatedByUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getCreatedByUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
            }

            if(getIsCreator() > 0){
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int canMakeChanges = 0;
                        String type = "view";
                        if(getType().equalsIgnoreCase("student_fee")){
                            canMakeChanges = 0;
                            type = "view";
                        }else if(getType().equalsIgnoreCase("salary")){
                            canMakeChanges = 0;
                            type = "view";
                        }else{
                            canMakeChanges = 1;
                            type = "update";
                        }

                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewCashFlowActivity.class);
                        launchNewIntent.putExtra("type",type);
                        launchNewIntent.putExtra("cash_flow_id", getCashFlowId());
                        launchNewIntent.putExtra("can_make_changes",canMakeChanges);
                        if(canMakeChanges > 0){
                            launchNewIntent.putExtra("activity_title", "Edit "+getCashFlowTitle());
                        }else{
                            launchNewIntent.putExtra("activity_title", "View "+getCashFlowTitle());
                        }

                        launchNewIntent.putExtra("is_income",getIsIncome());
                        launchNewIntent.putExtra("amount",getAmount());
                        launchNewIntent.putExtra("cash_flow_type",getType());
                        launchNewIntent.putExtra("title",getCashFlowTitle());
                        launchNewIntent.putExtra("created_by_user_name",getCreatedByUserName());
                        launchNewIntent.putExtra("created_by_user_has_image",getCreatedByUserHasImage());
                        launchNewIntent.putExtra("created_by_user_abb",getCreatedByUserAbb());
                        launchNewIntent.putExtra("created_by_user_sub_account_type",getCreatedByUserSubAccountType());
                        launchNewIntent.putExtra("date_created",getDateCreated());

                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getCashFlowTitle() != null) {
            name = getCashFlowTitle();
            Log.v(TAG, "filter called! " + getCashFlowTitle().toLowerCase().trim().contains(constraint));
        }
        return (getCashFlowTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;
        private RelativeLayout relativeLayoutImageMain,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewDate,
                textViewType, textViewTotal, textViewTitle;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewType = view.findViewById(R.id.text_view_type);
            this.textViewTotal = view.findViewById(R.id.text_view_amount);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);

            this.textViewDate = view.findViewById(R.id.text_view_date);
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
        return "CashFlowSubItem[" + super.toString() + "]";
    }

}