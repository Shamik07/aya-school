package in.thinktek.aayaa.viewholder.api.log;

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

import java.text.DecimalFormat;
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
import in.thinktek.aayaa.ui.activity.ApiLogViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApiLogSubItem extends ApiLogAbstractModelItem<ApiLogSubItem.ChildViewHolder>
        implements ISectionable<ApiLogSubItem.ChildViewHolder, IHeader>,  IFilterable<String>{

    public static final String TAG = ApiLogSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ApiLogSubItem(String id) {
        super(id);
        setDraggable(false);
        setSelectable(false);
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
        return R.layout.list_item_api_log;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder, int position, List<Object> payloads) {
        try {
            holder.linearLayoutRootLayoutApiLog.setVisibility(getApiLogRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutApiLog.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutApiLog.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayoutApiLog.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getApiLogUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getApiLogUserSubAccountType())));

            //buildElements(holder);

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getIsSlaveCall() > 0) {
                holder.textViewApiName.setText("Api - " + getApiLogName() + " - is slave call");
            } else {
                holder.textViewApiName.setText("Api - " + getApiLogName());
            }

            holder.textViewApiName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewApiName.setTextColor(ContextCompat.getColor(holder.textViewApiName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            double percentageTime = 0;
            if (getAverageProcessingTime() > 0) {
                percentageTime = (getApiLogProcessingTime() / getAverageProcessingTime()) * 100;
                percentageTime = Math.round(percentageTime);
            } else {
                percentageTime = 0;
            }

            if (percentageTime > 1) {
                if (getAverageProcessingTime() > getApiLogProcessingTime()) {
                    holder.textViewResponseTime.setText("Processing time - " + String.valueOf(
                            new DecimalFormat("#.##").format(getApiLogProcessingTime())) + " s\n"
                            + String.valueOf(percentageTime) + " % less");
                    holder.textViewResponseTime.setTextColor(ContextCompat.getColor(
                            holder.textViewResponseTime.getContext(), R.color.GuestColorAccent));
                } else {
                    holder.textViewResponseTime.setText("Processing time - " + String.valueOf(
                            new DecimalFormat("#.##").format(getApiLogProcessingTime())) + " s\n"
                            + String.valueOf(percentageTime) + " % more");
                    holder.textViewResponseTime.setTextColor(ContextCompat.getColor(
                            holder.textViewResponseTime.getContext(), R.color.ColorRed));
                }
            } else {
                holder.textViewResponseTime.setText("Processing time - " + String.valueOf(
                        new DecimalFormat("#.##").format(getApiLogProcessingTime())) + " s");
                holder.textViewResponseTime.setTextColor(ContextCompat.getColor(
                        holder.textViewResponseTime.getContext(), ColorProvider.ColorSecondaryText()));
            }


            holder.textViewResponseTime.setTypeface(AppConstants.mTypefaceSubHeading);

            double percentageSize;
            if (getAverageResponseSize() > 0) {
                percentageSize = (getApiLogResponseSize() / getAverageResponseSize()) * 100;
                percentageSize = Math.round(percentageSize);
            } else {
                percentageSize = 0;
            }

            if (percentageSize > 1) {
                if (getAverageResponseSize() > getApiLogResponseSize()) {
                    holder.textViewResponseSize.setText("Response size - " + General.humanReadableByteCount(
                            getApiLogResponseSize(), false) + "\n" + String.valueOf(percentageSize) + " % less");
                    holder.textViewResponseSize.setTextColor(ContextCompat.getColor(
                            holder.textViewResponseSize.getContext(), R.color.GuestColorAccent));
                } else {
                    holder.textViewResponseSize.setText("Response size - " + General.humanReadableByteCount(
                            getApiLogResponseSize(), false) + "\n" + String.valueOf(percentageSize) + " % more");
                    holder.textViewResponseSize.setTextColor(ContextCompat.getColor(
                            holder.textViewResponseSize.getContext(), R.color.ColorRed));
                }
            } else {
                holder.textViewResponseSize.setText("Response size - " + General.humanReadableByteCount(getApiLogResponseSize(), false));
                holder.textViewResponseSize.setTextColor(ContextCompat.getColor(
                        holder.textViewResponseSize.getContext(), ColorProvider.ColorSecondaryText()));
            }

            holder.textViewResponseSize.setTypeface(AppConstants.mTypefaceSubHeading);


            holder.textViewDateCreated.setText("Date - " + getDateCreatedTag());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(
                    holder.textViewDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewApiNumber.setText("No - " + String.valueOf(getApiLogId()));
            holder.textViewApiNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewApiNumber.setTextColor(ContextCompat.getColor(
                    holder.textViewApiNumber.getContext(), ColorProvider.ColorSecondaryText()));

            if (getApiLogUserIsPrime() > 0) {
                holder.imageViewUserIsPrime.setVisibility(View.VISIBLE);
                holder.imageViewUserIsPrime.setImageResource(R.drawable.ic_atom_24dp);
            } else {
                holder.imageViewUserIsPrime.setVisibility(View.GONE);
            }

            if (getApiLogUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getApiLogUserImageLink();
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
                        ColorProvider.ColorPrimary(getApiLogUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getApiLogUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getApiLogUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(getApiLogUserSubAccountType())));
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), ApiLogViewActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getApiLogUserName());
                launchNewIntent.putExtra("api_log_id", getApiLogId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
        
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getApiLogUserName() != null && getApiLogUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getApiLogUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if(getApiLogName() != null && getApiLogName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewApiName, getApiLogName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        String secondName = "";

        if (getApiLogUserName() != null) {
            name = getApiLogUserName();
            Log.v(TAG, "filter called! " + getApiLogUserName().toLowerCase().trim().contains(constraint));
        }

        if (getApiLogName() != null) {
            secondName = getApiLogName();
        }

        if (getApiLogUserName() != null && name.toLowerCase().trim().contains(constraint)) {
            return (getApiLogUserName() != null && name.toLowerCase().trim().contains(constraint));
        } else {
            return (getApiLogName() != null && secondName.toLowerCase().trim().contains(constraint));
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayoutApiLog;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewApiName, textViewResponseTime, textViewDateCreated, textViewApiNumber,
                textViewResponseSize;
        private View viewDivider;
        private ImageView imageViewUserIsPrime;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutApiLog = view.findViewById(R.id.root_layout_api_log);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewApiName = view.findViewById(R.id.text_view_api_name);
            this.textViewResponseTime = view.findViewById(R.id.text_view_response_time);
            this.textViewResponseSize = view.findViewById(R.id.text_view_response_size);
            this.textViewDateCreated = view.findViewById(R.id.text_view_date);
            this.textViewApiNumber = view.findViewById(R.id.text_view_api_number);
            this.imageViewUserIsPrime = view.findViewById(R.id.image_view_user_is_prime);
            this.viewDivider = view.findViewById(R.id.view_divider);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}