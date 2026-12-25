package in.thinktek.aayaa.viewholder.social.event;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;

import java.util.List;

import cn.iwgang.countdownview.CountdownView;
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
import in.thinktek.aayaa.ui.activity.viewpager.EventActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventConcludedSubItem extends EventConcludedAbstractModelItem<EventConcludedSubItem.ChildViewHolder>
        implements ISectionable<EventConcludedSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EventConcludedSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public EventConcludedSubItem(String id) {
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
        return R.layout.list_item_event;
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
                if (getEventTitle() != null && getEventTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewEventTitle, getEventTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.cardViewRootLayout.setVisibility(getEventConcludedRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            Log.d(TAG, "cardViewRootLayout is visible");

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getEventHasTitleImage() > 0) {
                holder.squareLayoutTitlePicEvent.setVisibility(View.VISIBLE);
                holder.imageViewTitlePicEvent.setVisibility(View.VISIBLE);

                String eventTitleImageLink = getEventTitleImageLink();
                if (eventTitleImageLink != null) {
                    if (eventTitleImageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(eventTitleImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewTitlePicEvent);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(eventTitleImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewTitlePicEvent);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewTitlePicEvent.getContext()).clear(
                            holder.imageViewTitlePicEvent.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewTitlePicEvent.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.squareLayoutTitlePicEvent.setVisibility(View.GONE);
                holder.imageViewTitlePicEvent.setVisibility(View.GONE);
            }

            if (getIsOfIndividualSchool() > 0) {
                holder.linearLayoutTitleMain.setVisibility(View.GONE);
                holder.textViewEventTitle.setVisibility(View.GONE);
                holder.textViewDistance.setVisibility(View.GONE);
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("guest")) {
                holder.linearLayoutTitleMain.setVisibility(View.VISIBLE);
                holder.textViewEventTitle.setVisibility(View.VISIBLE);
                holder.textViewDistance.setVisibility(View.VISIBLE);

                if (getIsClubEvent() > 0) {
                    holder.textViewEventTitle.setText(getEventTitle() + "\nSchool club - " + getEventCreatorName());
                } else {
                    holder.textViewEventTitle.setText(getEventTitle() + "\nSchool - " + getEventCreatorName());
                }

                holder.textViewEventTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewEventTitle.setTextColor(ContextCompat.getColor(holder.textViewEventTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewDistance.setText(getDistance());
                holder.textViewDistance.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewDistance.setTextColor(ContextCompat.getColor(holder.textViewEventTitle.getContext(),
                        R.color.ColorWhite));

                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        4.0f
                );
                holder.textViewEventTitle.setLayoutParams(param);

                LinearLayout.LayoutParams paramDistance = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f
                );
                holder.textViewDistance.setLayoutParams(paramDistance);
            } else {
                holder.textViewDistance.setVisibility(View.GONE);
                if (getIsClubEvent() > 0) {
                    holder.textViewEventTitle.setText("By school club - " + getEventCreatorName());
                } else {
                    holder.textViewEventTitle.setText("By school - " + getEventCreatorName());
                }

                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        5.0f
                );
                holder.textViewEventTitle.setLayoutParams(param);
            }

            holder.buttonEventRsvp.setVisibility(View.VISIBLE);
            holder.textViewDescription.setVisibility(View.VISIBLE);
            holder.buttonEventRsvp.setTypeface(AppConstants.mTypefaceHeading);

            if (getEventHadRsvp() > 0) {
                holder.buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(holder.buttonEventRsvp.getContext(),
                        R.color.ColorAttendancePresent));
                holder.buttonEventRsvp.setText("Attended");
                holder.buttonEventRsvp.setTextColor(ContextCompat.getColor(holder.buttonEventRsvp.getContext(),
                        R.color.ColorWhite));
            } else {
                holder.buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(holder.buttonEventRsvp.getContext(),
                        R.color.MainColorPrimary));
                holder.buttonEventRsvp.setText("Missed");
                holder.buttonEventRsvp.setTextColor(ContextCompat.getColor(holder.buttonEventRsvp.getContext(),
                        R.color.ColorWhite));
            }

            holder.buttonEventRsvp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getEventUserModel() == null) {
                        Log.d(TAG, "getEventUserModel is null");
                    }

                    Gson gson = new Gson();
                    String myJson = gson.toJson(getEventUserModel());
                    Log.d(TAG, "myJson is " + myJson);

                    Intent launchNewIntent = new Intent(view.getContext(), EventActivity.class);
                    launchNewIntent.putExtra("event_user_model", myJson);
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.textViewDescription.setText(getEventShortDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfAttendeesTag.setText("No of Attendees");
            holder.textViewNumberOfAttendeesTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfAttendeesTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendeesTag.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfAttendees.setText(String.valueOf(getEventNumberOfAttendees())); //getNumberOfAttendeesTag()
            holder.textViewNumberOfAttendees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfAttendees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfAttendees.getContext(), R.color.ColorWhite));
            holder.textViewNumberOfAttendees.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfAttendees.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewStartsInTime.setText("Ended - " + getEventTimeStamp());
            holder.textViewStartsInTime.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStartsInTime.setTextColor(ContextCompat.getColor(holder.textViewStartsInTime.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.countDownViewStartsInCountDown.setVisibility(GONE);

            holder.textViewFrom.setText("Fr : " + getEventFrom());
            holder.textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFrom.setTextColor(ContextCompat.getColor(holder.textViewFrom.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTo.setText("To : " + getEventTo());
            holder.textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTo.setTextColor(ContextCompat.getColor(holder.textViewTo.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getEventIsOpenToPublic() > 0) {
                holder.textViewOpenToPublic.setText("Open to public : Yes");
                holder.textViewOpenToPublic.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewOpenToPublic.setTextColor(ContextCompat.getColor(holder.textViewOpenToPublic.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewOpenToPublic.setText("Open to public : No");
                holder.textViewOpenToPublic.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewOpenToPublic.setTextColor(ContextCompat.getColor(holder.textViewOpenToPublic.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            holder.textViewFee.setText("Fee - " + getEventFee());
            holder.textViewFee.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFee.setTextColor(ContextCompat.getColor(holder.textViewFee.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getEventNumberOfItineraries() > 0) {
                holder.textViewNumberOfItineraries.setText("Number of itineraries : " + String.valueOf(getEventNumberOfItineraries()));
                holder.textViewNumberOfItineraries.setVisibility(View.VISIBLE);
                holder.textViewNumberOfItineraries.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfItineraries.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfItineraries.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewNumberOfItineraries.setVisibility(View.GONE);
            }

            holder.textViewLocation.setText("Location : " + getEventLocation());
            holder.textViewLocation.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLocation.setTextColor(ContextCompat.getColor(holder.textViewLocation.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getEventIsEventCoordinator() > 0) {
                holder.imageViewEventIsAdmin.setVisibility(View.VISIBLE);
                holder.linearLayoutTitleAdminMain.setWeightSum(10);
            } else {
                holder.imageViewEventIsAdmin.setVisibility(View.GONE);
                holder.linearLayoutTitleAdminMain.setWeightSum(9);
            }

            if (getEventHasImage() > 0) {
                holder.circleImageViewEventPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewEventPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewEventAbb.setVisibility(GONE);
                holder.relativeLayoutInnerTextViewEventAbb.setVisibility(GONE);
                holder.textViewEventAbb.setVisibility(GONE);

                String imageLink = getEventImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewEventPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewEventPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewEventPic.getContext()).clear(
                            holder.circleImageViewEventPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewEventPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewEventPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewEventPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewEventPic.setVisibility(GONE);
                holder.relativeLayoutImageViewEventPic.setVisibility(GONE);

                holder.relativeLayoutOuterTextViewEventAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewEventAbb.setVisibility(View.VISIBLE);
                holder.textViewEventAbb.setVisibility(View.VISIBLE);

                holder.textViewEventAbb.setText(getEventAbb());
                holder.textViewEventAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewEventAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewEventAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewEventAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewEventAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Gson gson = new Gson();
                    String myJson = gson.toJson(getEventUserModel());
                    Log.d(TAG, "myJson is " + myJson);

                    Intent launchNewIntent = new Intent(view.getContext(), EventActivity.class);
                    launchNewIntent.putExtra("event_user_model", myJson);
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }else{
            Log.d(TAG, "cardViewRootLayout is invisible");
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

        private LinearLayout linearLayoutTitleAdminMain, linearLayoutTitleMain;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutTitlePicEvent;
        private ImageView imageViewTitlePicEvent;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewEventPic, relativeLayoutOuterTextViewEventAbb,
                relativeLayoutInnerTextViewEventAbb;
        private CircleImageView circleImageViewEventPic;
        private TextView textViewEventAbb, textViewEventTitle, textViewDescription, textViewNumberOfAttendees,
                textViewNumberOfAttendeesTag, textViewStartsInTime, textViewFrom, textViewTo,
                textViewOpenToPublic, textViewFee, textViewNumberOfItineraries, textViewLocation, textViewDistance;
        private ImageView imageViewEventIsAdmin;
        private Button buttonEventRsvp;
        private CountdownView countDownViewStartsInCountDown;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);

            this.squareLayoutTitlePicEvent = (SquareLayout) view.findViewById(R.id.square_layout_pic_event);
            this.imageViewTitlePicEvent = (ImageView) view.findViewById(R.id.image_view_pic_event);

            this.linearLayoutTitleMain = view.findViewById(R.id.linear_layout_title);
            this.textViewEventTitle = (TextView) view.findViewById(R.id.text_view_title);
            this.textViewDistance = (TextView) view.findViewById(R.id.text_view_distance);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_event_pic_main);

            this.relativeLayoutImageViewEventPic = (RelativeLayout) view.findViewById(R.id.relative_layout_circle_image_view_event);
            this.circleImageViewEventPic = (CircleImageView) view.findViewById(R.id.circle_image_view_pic_event);

            this.relativeLayoutOuterTextViewEventAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_abb_event);
            this.relativeLayoutInnerTextViewEventAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_abb_event);
            this.textViewEventAbb = (TextView) view.findViewById(R.id.text_view_abb_event);

            this.linearLayoutTitleAdminMain = view.findViewById(R.id.linear_layout_title_admin_main);

            this.textViewStartsInTime = (TextView) view.findViewById(R.id.text_view_starts_in);
            this.countDownViewStartsInCountDown = (CountdownView) view.findViewById(R.id.count_down_view_starts_in_countdown);

            this.imageViewEventIsAdmin = (ImageView) view.findViewById(R.id.image_view_is_admin);

            this.textViewFrom = (TextView) view.findViewById(R.id.text_view_from);
            this.textViewTo = (TextView) view.findViewById(R.id.text_view_to);

            this.textViewOpenToPublic = (TextView) view.findViewById(R.id.text_view_open_to_public);
            this.textViewFee = (TextView) view.findViewById(R.id.text_view_fee);

            this.textViewNumberOfItineraries = (TextView) view.findViewById(R.id.text_view_number_of_itineraries);
            this.textViewLocation = (TextView) view.findViewById(R.id.text_view_location);

            this.textViewDescription = (TextView) view.findViewById(R.id.text_view_description);

            this.textViewNumberOfAttendeesTag = (TextView) view.findViewById(R.id.text_view_no_of_attendees_tag);
            this.textViewNumberOfAttendees = (TextView) view.findViewById(R.id.text_view_no_of_attendees);

            this.buttonEventRsvp = (Button) view.findViewById(R.id.button_event_rsvp);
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
        return "EventConcludedSubItem[" + super.toString() + "]";
    }

}