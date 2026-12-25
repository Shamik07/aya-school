package in.thinktek.aayaa.viewholder.social.event.eventDetails;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import cn.iwgang.countdownview.CountdownView;
import cn.iwgang.countdownview.DynamicConfig;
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
import in.thinktek.aayaa.ui.activity.createEditView.social.event.CreateEditViewEventItineraryActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventItinerariesSubItem extends EventItinerariesAbstractModelItem<EventItinerariesSubItem.ChildViewHolder>
        implements ISectionable<EventItinerariesSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EventItinerariesSubItem.class.getSimpleName();

    private IHeader header;

    public EventItinerariesSubItem(String id) {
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
        return R.layout.list_item_event_itinerary;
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
                if (getEventItineraryTitle() != null && getEventItineraryTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewItineraryTitle, getEventItineraryTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (getRootLayout() == View.VISIBLE) {
            holder.rootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.rootLayout.setRadius(holder.rootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(holder.rootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);

            holder.textViewItineraryTitle.setText(getEventItineraryTitle());
            holder.textViewItineraryTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewItineraryTitle.setTextColor(ContextCompat.getColor(holder.textViewItineraryTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            switch (getEventItineraryState()) {
                case 0: {
                    /* Upcoming */
                    holder.textViewStartsIn.setText("Starts in : ");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                    DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                    dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(holder.countdownViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                    holder.countdownViewStartsIn.setVisibility(View.VISIBLE);
                    holder.countdownViewStartsIn.start(getDifferenceInMilliSeconds());
                    holder.countdownViewStartsIn.dynamicShow(dynamicConfigBuilder.build());
                    final ChildViewHolder finalChildViewHolder = holder;
                    holder.countdownViewStartsIn.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                        @Override
                        public void onEnd(CountdownView cv) {
                            finalChildViewHolder.countdownViewStartsIn.setVisibility(View.GONE);
                            finalChildViewHolder.textViewStartsIn.setText("LIVE !");
                            finalChildViewHolder.textViewStartsIn.setTypeface(AppConstants.mTypefaceHeading);
                            finalChildViewHolder.textViewStartsIn.setTextColor(ContextCompat.getColor(
                                    finalChildViewHolder.textViewStartsIn.getContext(),
                                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                        }
                    });
                }
                break;

                case 1: {
                    /* Live */
                    holder.countdownViewStartsIn.setVisibility(View.GONE);
                    holder.textViewStartsIn.setText("LIVE !");
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                }
                break;

                case 2: {
                    /* Past */
                    holder.countdownViewStartsIn.setVisibility(View.GONE);
                    holder.textViewStartsIn.setText("Itinerary ended " + getEventItineraryEndDate() + " at " + getEventItineraryTo());
                    holder.textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStartsIn.setTextColor(ContextCompat.getColor(holder.textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
                }
                break;
            }


            holder.textViewFrom.setText("From - " + getEventItineraryStartDate() + " " + getEventItineraryFrom());
            holder.textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFrom.setTextColor(ContextCompat.getColor(holder.textViewFrom.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTo.setText("To - " + getEventItineraryEndDate() + " " + getEventItineraryTo());
            holder.textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTo.setTextColor(ContextCompat.getColor(holder.textViewTo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getEventItineraryHasEntryFee() > 0) {
                holder.textViewFee.setText("Fee - " + getEventItineraryEntryFee() + " ₹");

            } else {
                holder.textViewFee.setText("Fee - None");
            }
            holder.textViewFee.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFee.setTextColor(ContextCompat.getColor(holder.textViewFee.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText("Description - " + getEventItineraryDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.relativeLayoutInnerTextViewItineraryNumber.setVisibility(View.VISIBLE);
            holder.textViewItineraryNumber.setVisibility(View.VISIBLE);

            holder.textViewItineraryNumber.setText(getIterator());
            holder.textViewItineraryNumber.setTypeface(mTypefaceHeading);
            holder.textViewItineraryNumber.setTextColor(ContextCompat.getColor(holder.textViewItineraryNumber.getContext()
                    , R.color.ColorWhite));
            holder.relativeLayoutInnerTextViewItineraryNumber.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewItineraryNumber.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewItineraryNumber.setBackground(ContextCompat.getDrawable(holder.textViewItineraryNumber.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getEventItineraryCanEdit() > 0) {
                holder.imageViewIsAdmin.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewIsAdmin.setVisibility(View.GONE);
            }

            if (getEventItineraryHasImage() > 0) {
                holder.squareLayoutEventImage.setVisibility(View.VISIBLE);

                String imageLink = getEventItineraryImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewEventImage);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewEventImage);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewEventImage.getContext()).clear(
                            holder.imageViewEventImage.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewEventImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.squareLayoutEventImage.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewEventItineraryActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("event_id", getEventId());
                    launchNewIntent.putExtra("event_has_image", getEventHasImage());
                    launchNewIntent.putExtra("event_abb", getEventAbb());
                    launchNewIntent.putExtra("event_title", getEventTitle());
                    launchNewIntent.putExtra("event_image_link", getEventImageLink());
                    launchNewIntent.putExtra("is_admin", getIsAdmin());
                    launchNewIntent.putExtra("event_itinerary_id", getEventItineraryId());
                    launchNewIntent.putExtra("is_deleted", 0);
                    launchNewIntent.putExtra("itinerary_title", getEventItineraryTitle());
                    launchNewIntent.putExtra("itinerary_description", getEventItineraryDescription());

                    launchNewIntent.putExtra("start_date", getEventItineraryStartDate());
                    launchNewIntent.putExtra("start_time", getEventItineraryFrom());
                    launchNewIntent.putExtra("end_date", getEventItineraryEndDate());
                    launchNewIntent.putExtra("end_time", getEventItineraryTo());
                    launchNewIntent.putExtra("itinerary_has_image", getEventItineraryHasImage());
                    launchNewIntent.putExtra("itinerary_image_link", getEventItineraryImageLink());
                    launchNewIntent.putExtra("itinerary_has_fee", getEventItineraryHasEntryFee());
                    launchNewIntent.putExtra("itinerary_fee", getEventItineraryEntryFee());
                    launchNewIntent.putExtra("created_by_user_name", getUserName());
                    launchNewIntent.putExtra("created_by_user_abb", getUserAbb());
                    launchNewIntent.putExtra("created_by_user_has_image", getUserHasImage());
                    launchNewIntent.putExtra("created_by_user_image_link", getUserImageLink());
                    launchNewIntent.putExtra("created_by_user_sub_account_type", getCreatedByUserSubAccountType());
                    launchNewIntent.putExtra("created_by_date_created", getDateCreated());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getEventTitle() != null) {
            name = getEventTitle();
            Log.v(TAG, "filter called! " + getEventTitle().toLowerCase().trim().contains(constraint));
        }
        return (getEventTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private RelativeLayout relativeLayoutInnerTextViewItineraryNumber;
        private TextView textViewItineraryNumber, textViewItineraryTitle, textViewStartsIn, textViewFrom, textViewFee,
                textViewTo, textViewDescription;
        private ImageView imageViewIsAdmin;
        private SquareLayout squareLayoutEventImage;
        private ImageView imageViewEventImage;
        private CardView rootLayout;
        private CountdownView countdownViewStartsIn;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutEventImage = view.findViewById(R.id.square_layout_pic_event_itinerary);
            this.imageViewEventImage = view.findViewById(R.id.image_view_pic_event_itinerary);

            this.relativeLayoutInnerTextViewItineraryNumber = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_itinerary_number);
            this.textViewItineraryNumber = (TextView) view.findViewById(R.id.text_view_itinerary_number);

            this.textViewItineraryTitle = (TextView) view.findViewById(R.id.text_view_itinerary_title);

            this.textViewStartsIn = (TextView) view.findViewById(R.id.text_view_starts_in);
            this.countdownViewStartsIn = view.findViewById(R.id.count_down_view_starts_in);
            this.imageViewIsAdmin = (ImageView) view.findViewById(R.id.image_view_is_admin);

            this.textViewFrom = (TextView) view.findViewById(R.id.text_view_from);
            this.textViewTo = (TextView) view.findViewById(R.id.text_view_to);

            this.textViewFee = (TextView) view.findViewById(R.id.text_view_fee);
            this.textViewDescription = (TextView) view.findViewById(R.id.text_view_description);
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
        return "EventItinerariesSubItem[" + super.toString() + "]";
    }

}