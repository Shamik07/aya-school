package in.thinktek.aayaa.viewholder.desk;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewHolidayActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class HolidaySubItem extends HolidayAbstractModelItem<HolidaySubItem.ChildViewHolder>
        implements ISectionable<HolidaySubItem.ChildViewHolder, IHeader>, IFilterable<String> {
    public static final String TAG = HolidaySubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public HolidaySubItem(String id) {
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
        return R.layout.list_item_holiday;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        try {
            holder.cardViewHoliday.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewHoliday.getVisibility() == View.VISIBLE) {
            holder.cardViewHoliday.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewHoliday.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewHoliday.setRadius(holder.cardViewHoliday.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewHoliday.setCardElevation(holder.cardViewHoliday.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewHoliday.setUseCompatPadding(false);

            holder.linearLayoutMainContent.setVisibility(View.VISIBLE);

            holder.textViewTitleHoliday.setText(getHolidayTitle());
            holder.textViewTitleHoliday.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (String.valueOf(getHolidayType()).equalsIgnoreCase("Individual")) {
                holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(),
                        ColorProvider.ColorPrimary(getHolidaySentToUserAccountType())));
            } else if (String.valueOf(getHolidayType()).equalsIgnoreCase("Teacher")) {
                holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(),
                        ColorProvider.ColorPrimary("Teacher")));
            } else if (String.valueOf(getHolidayType()).equalsIgnoreCase("Staff")) {
                holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(),
                        ColorProvider.ColorPrimary("Staff")));
            } else {
                holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getHolidayHasImage() > 0) {
                holder.squareLayoutPicHoliday.setVisibility(View.VISIBLE);
                holder.imageViewPicHoliday.setVisibility(View.VISIBLE);

                String imageLink = getHolidayImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicHoliday);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicHoliday);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewPicHoliday.getContext()).clear(
                            holder.imageViewPicHoliday.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewPicHoliday.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

            } else {
                holder.squareLayoutPicHoliday.setVisibility(View.GONE);
                holder.imageViewPicHoliday.setVisibility(View.GONE);
            }

            if (getHolidaySentToUserHasImage() > 0) {
                holder.circleImageViewUserPicHoliday.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewAbbUserHoliday.setVisibility(View.GONE);
                holder.textViewUserAbbHoliday.setVisibility(View.GONE);

                String imageLink = getHolidaySentToUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPicHoliday);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPicHoliday);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPicHoliday.getContext()).clear(
                            holder.circleImageViewUserPicHoliday.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPicHoliday.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                if (String.valueOf(getHolidayType()).equalsIgnoreCase("Individual")) {
                    holder.circleImageViewUserPicHoliday.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getHolidaySentToUserAccountType())));
                } else if (String.valueOf(getHolidayType()).equalsIgnoreCase("Teachers")) {
                    holder.circleImageViewUserPicHoliday.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Teacher")));
                } else if (String.valueOf(getHolidayType()).equalsIgnoreCase("Staff")) {
                    holder.circleImageViewUserPicHoliday.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Staff")));
                } else {
                    holder.circleImageViewUserPicHoliday.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                holder.circleImageViewUserPicHoliday.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                holder.circleImageViewUserPicHoliday.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewAbbUserHoliday.setVisibility(View.VISIBLE);
                holder.textViewUserAbbHoliday.setVisibility(View.VISIBLE);

                holder.textViewUserAbbHoliday.setText(getHolidaySentToUserAbb());
                holder.textViewUserAbbHoliday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserAbbHoliday.setTextColor(ContextCompat.getColor(holder.textViewUserAbbHoliday.getContext(), R.color.ColorWhite));

                if (String.valueOf(getHolidayType()).equalsIgnoreCase("Individual")) {
                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(getHolidaySentToUserAccountType())));
                    holder.textViewUserAbbHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getHolidaySentToUserAccountType())));
                } else if (String.valueOf(getHolidayType()).equalsIgnoreCase("Teachers")) {
                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                    holder.textViewUserAbbHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getHolidaySentToUserAccountType())));
                } else if (String.valueOf(getHolidayType()).equalsIgnoreCase("Staff")) {
                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorDark("Staff")));
                    holder.textViewUserAbbHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorPrimary(getHolidaySentToUserAccountType())));
                } else {
                    holder.relativeLayoutInnerTextViewAbbUserHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewUserAbbHoliday.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

            }

            holder.textViewSentToHoliday.setText(getHolidaySentTo());
            holder.textViewSentToHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSentToHoliday.setTextColor(ContextCompat.getColor(holder.textViewSentToHoliday.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewFromDateHoliday.setText("From : " + getHolidayFromDate());
            holder.textViewFromDateHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFromDateHoliday.setTextColor(ContextCompat.getColor(holder.textViewFromDateHoliday.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewToDateHoliday.setText("To : " + getHolidayToDate());
            holder.textViewToDateHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewToDateHoliday.setTextColor(ContextCompat.getColor(holder.textViewToDateHoliday.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfDaysHoliday.setText(getHolidayNumberOfDays());
            holder.textViewNumberOfDaysHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfDaysHoliday.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDaysHoliday.getContext(), R.color.ColorWhite));

            holder.textViewDescriptionHoliday.setText(getHolidayDescription());
            holder.textViewDescriptionHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescriptionHoliday.setTextColor(ContextCompat.getColor(holder.textViewDescriptionHoliday.getContext(), ColorProvider.ColorSecondaryText()));

            if (getHolidayDone() > 0) {
                holder.textViewDaysToHolidayTag.setVisibility(View.GONE);
                holder.textViewDaysToHoliday.setVisibility(View.GONE);
            } else {
                holder.textViewDaysToHolidayTag.setVisibility(View.VISIBLE);
                holder.textViewDaysToHoliday.setVisibility(View.VISIBLE);

                holder.textViewDaysToHolidayTag.setText("Days to Holiday");
                holder.textViewDaysToHolidayTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDaysToHolidayTag.setTextColor(ContextCompat.getColor(holder.textViewDaysToHolidayTag.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewDaysToHoliday.setText(getHolidayDaysToHoliday());
                holder.textViewDaysToHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDaysToHoliday.setTextColor(ContextCompat.getColor(holder.textViewDaysToHolidayTag.getContext(), R.color.ColorWhite));
                holder.textViewDaysToHoliday.setBackground(ContextCompat.getDrawable(holder.textViewDaysToHoliday.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                if (getHolidayDone() > 0) {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                            launchNewIntent.putExtra("type", "view");
                            launchNewIntent.putExtra("activity_title", getHolidayTitle());
                            launchNewIntent.putExtra("holiday_id", getHolidayId());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                } else {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                            launchNewIntent.putExtra("type", "update");
                            launchNewIntent.putExtra("activity_title", getHolidayTitle());
                            launchNewIntent.putExtra("holiday_id", getHolidayId());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }
            } else {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getHolidayTitle());
                        launchNewIntent.putExtra("holiday_id", getHolidayId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }

            setHolidayAdapterPosition(holder.getAdapterPosition());

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if (filter != null) {
                    if (getHolidayTitle() != null && getHolidayTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewTitleHoliday, getHolidayTitle(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getHolidayTitle() != null) {
            name = getHolidayTitle();
            Log.v(TAG, "filter called! " + getHolidayTitle().toLowerCase().trim().contains(constraint));
        }
        return (getHolidayTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserAbbHoliday, textViewTitleHoliday, textViewSentToHoliday, textViewFromDateHoliday, textViewToDateHoliday;
        private TextView textViewDescriptionHoliday, textViewDaysToHolidayTag, textViewNumberOfDaysHoliday, textViewDaysToHoliday;
        private LinearLayout linearLayoutMainContent;
        private CircleImageView circleImageViewUserPicHoliday;
        private ImageView imageViewPicHoliday;
        private RelativeLayout relativeLayoutInnerTextViewAbbUserHoliday;
        public Context mContext;
        private CardView cardViewHoliday;
        private SquareLayout squareLayoutPicHoliday;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();

            this.cardViewHoliday = view.findViewById(R.id.root_layout_holiday);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.squareLayoutPicHoliday = view.findViewById(R.id.square_layout_pic_holiday);
            this.imageViewPicHoliday = view.findViewById(R.id.image_view_pic_holiday);

            this.circleImageViewUserPicHoliday = view.findViewById(R.id.circle_image_view_user_pic_holiday);

            this.relativeLayoutInnerTextViewAbbUserHoliday = view.findViewById(R.id.relative_layout_inner_text_view_user_abb_holiday);
            this.textViewUserAbbHoliday = view.findViewById(R.id.text_view_user_abb_holiday);

            this.textViewNumberOfDaysHoliday = view.findViewById(R.id.text_view_number_of_days_holiday);

            this.textViewTitleHoliday = view.findViewById(R.id.text_view_title_holiday);
            this.textViewSentToHoliday = view.findViewById(R.id.text_view_sent_to_holiday);
            this.textViewFromDateHoliday = view.findViewById(R.id.text_view_start_date_holiday);
            this.textViewToDateHoliday = view.findViewById(R.id.text_view_end_date_holiday);
            this.textViewDescriptionHoliday = view.findViewById(R.id.text_view_description_holiday);
            this.textViewDaysToHolidayTag = view.findViewById(R.id.text_view_days_to_holiday_tag);
            this.textViewDaysToHoliday = view.findViewById(R.id.text_view_days_to_holiday);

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
        return "AchievementMyTeacherSchoolSubItem[" + super.toString() + "]";
    }

}