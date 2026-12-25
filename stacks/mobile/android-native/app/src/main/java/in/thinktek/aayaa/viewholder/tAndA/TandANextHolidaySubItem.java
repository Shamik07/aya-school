package in.thinktek.aayaa.viewholder.tAndA;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewHolidayActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandANextHolidaySubItem extends TandANextHolidayAbstractModelItem<TandANextHolidaySubItem.ChildViewHolder>
        implements ISectionable<TandANextHolidaySubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = TandANextHolidaySubItem.class.getSimpleName();

    private IHeader header;

    public TandANextHolidaySubItem(String id) {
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
        return R.layout.list_item_t_and_a_next_holiday;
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
            holder.linearLayoutRootLayoutTandANextHoliday.setVisibility(getTandANextHolidayRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutTandANextHoliday.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutTandANextHoliday.setBackgroundColor(
                    ContextCompat.getColor(holder.linearLayoutRootLayoutTandANextHoliday.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.textViewHolidayTitle.setText(getHolidayTitle());
            holder.textViewHolidayTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewHolidayTitle.setTextColor(ContextCompat.getColor(holder.textViewHolidayTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewNumberOfDaysOff.setText(String.valueOf("Number of days off - " + getHolidayNumberOfDays()));
            holder.textViewNumberOfDaysOff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfDaysOff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDaysOff.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewHolidayFromDate.setText("From - " + getHolidayFromDate());
            holder.textViewHolidayFromDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewHolidayFromDate.setTextColor(ContextCompat.getColor(holder.textViewHolidayFromDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewHolidayEndDate.setText("To - " + getHolidayToDate());
            holder.textViewHolidayEndDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewHolidayEndDate.setTextColor(ContextCompat.getColor(holder.textViewHolidayEndDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewHolidayStartsInTag.setText("Starts in ");
            holder.textViewHolidayStartsInTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewHolidayStartsInTag.setTextColor(ContextCompat.getColor(holder.textViewHolidayStartsInTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewHolidayStartsInDaysTag.setText("days");
            holder.textViewHolidayStartsInDaysTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewHolidayStartsInDaysTag.setTextColor(ContextCompat.getColor(holder.textViewHolidayStartsInDaysTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.textViewUserAbb.setVisibility(View.VISIBLE);

            holder.textViewUserAbb.setText(String.valueOf(getHolidayNumberOfDaysLeft()));
            holder.textViewUserAbb.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("holiday_id", getHolidayId());
                    launchNewIntent.putExtra("holiday_title", getHolidayTitle());
                    launchNewIntent.putExtra("holiday_from_date", getHolidayFromDate());
                    launchNewIntent.putExtra("holiday_to_date", getHolidayToDate());
                    launchNewIntent.putExtra("holiday_number_of_days_left", getHolidayNumberOfDaysLeft());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayoutTandANextHoliday;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private TextView textViewUserAbb, textViewHolidayTitle, textViewNumberOfDaysOff,
                textViewHolidayFromDate, textViewHolidayEndDate,
                textViewHolidayStartsInTag, textViewHolidayStartsInDaysTag;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutTandANextHoliday = (LinearLayout) view.findViewById(R.id.root_layout_t_and_a_next_holiday);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.textViewHolidayStartsInTag = (TextView) view.findViewById(R.id.text_view_holiday_starts_in_tag);
            this.textViewHolidayStartsInDaysTag = (TextView) view.findViewById(R.id.text_view_holiday_starts_in_days_tag);

            this.relativeLayoutOuterTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_holiday_abb);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_holiday_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_holiday_abb);

            this.textViewHolidayTitle = (TextView) view.findViewById(R.id.text_view_holiday_title);
            this.textViewNumberOfDaysOff = (TextView) view.findViewById(R.id.text_view_holiday_number_of_days_off);
            this.textViewHolidayFromDate = (TextView) view.findViewById(R.id.text_view_holiday_date_from);
            this.textViewHolidayEndDate = (TextView) view.findViewById(R.id.text_view_holiday_date_end);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}