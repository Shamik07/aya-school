package in.thinktek.aayaa.viewholder.social.event.eventDetails;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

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
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;
import in.thinktek.aayaa.ui.activity.createEditView.social.event.CreateEditViewEventImageActivity;
import in.thinktek.aayaa.ui.activity.viewpager.EventActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventImagesSimpleItem extends EventImagesAbstractModelItem<EventImagesSimpleItem.ParentViewHolder>
        implements IFlexible<EventImagesSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = EventImagesSimpleItem.class.getSimpleName();

    public EventImagesSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_event_image;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getEventImageTitle() != null && getEventImageTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewImageTitle, getEventImageTitle(), adapter.getFilter(String.class),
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
            holder.rootLayout.setRadius(holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);

            String imageTitleLink = getEventImageTitle();
            if (imageTitleLink != null) {
                if (imageTitleLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageTitleLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewEventImage);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageTitleLink)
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

            holder.textViewImageTitle.setText(getEventImageTitle());
            holder.textViewImageTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewImageTitle.setTextColor(ContextCompat.getColor(holder.textViewImageTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

            holder.textViewDate.setText(getDateCreated());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.squareLayoutEventImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Bundle bundle = new Bundle();
                    bundle.putSerializable("image", getEventImageTitle());
                    bundle.putString("name", getEventImageTitle());
                    bundle.putString("date", getDateCreated());

                    EventActivity eventActivity = (EventActivity) view.getContext();
                    FragmentTransaction ft = eventActivity.getSupportFragmentManager().beginTransaction();
                    SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                    newFragment.setArguments(bundle);
                    newFragment.show(ft, "slideshow");
                }
            });

            if (IS_PRIME) {
                holder.relativeLayoutEventPicMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("user_name", getUserName());
                        launchNewIntent.putExtra("user_abb", getUserAbb());
                        launchNewIntent.putExtra("user_has_image", getUserHasImage());
                        launchNewIntent.putExtra("user_image_link", getUserImageLink());
                        launchNewIntent.putExtra("user_sub_account_type", getCreatedByUserSubAccountType());
                        launchNewIntent.putExtra("user_is_online", 0);
                        launchNewIntent.putExtra("user_prime_id", getCreatedByUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getCreatedByUserAccountId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }


            if (getIsAdmin() > 0) {
                holder.linearLayoutMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewEventImageActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("event_id", getEventId());
                        launchNewIntent.putExtra("is_admin", getIsAdmin());
                        launchNewIntent.putExtra("event_image_id", getEventImageId());
                        launchNewIntent.putExtra("is_deleted", 0);
                        launchNewIntent.putExtra("image_link", getEventImageLink());
                        launchNewIntent.putExtra("title", getEventImageTitle());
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

            if (getUserHasImage() > 0) {
                holder.circleImageViewEventPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewEventPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewEventAbb.setVisibility(View.GONE);
                holder.textViewEventAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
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
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                holder.circleImageViewEventPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewEventPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewEventPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewEventAbb.setVisibility(View.VISIBLE);
                holder.textViewEventAbb.setVisibility(View.VISIBLE);

                holder.textViewEventAbb.setText(getUserAbb());
                holder.textViewEventAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewEventAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewEventAbb.getContext(),
                        CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                holder.textViewEventAbb.setBackground(ContextCompat.getDrawable(holder.textViewEventAbb.getContext(),
                        CircleProvider.ColorPrimary(getCreatedByUserSubAccountType())));
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getEventImageTitle() != null) {
            name = getEventImageTitle();
            Log.v(TAG, "filter called! " + getEventImageTitle().toLowerCase().trim().contains(constraint));
        }
        return (getEventImageTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private CardView rootLayout;
        private RelativeLayout relativeLayoutEventPicMain, relativeLayoutImageViewEventPic, relativeLayoutInnerTextViewEventAbb;
        private CircleImageView circleImageViewEventPic;
        private TextView textViewEventAbb;
        private SquareLayout squareLayoutEventImage;
        private ImageView imageViewEventImage;
        private LinearLayout linearLayoutMain;

        private TextView textViewImageTitle, textViewUserName, textViewDate;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayout = (CardView) view.findViewById(R.id.root_layout);

            this.squareLayoutEventImage = view.findViewById(R.id.square_layout_event_image);
            this.imageViewEventImage = view.findViewById(R.id.image_view_event_image);

            this.relativeLayoutEventPicMain = (RelativeLayout) view.findViewById(R.id.relative_layout_event_pic_main);

            this.relativeLayoutImageViewEventPic = (RelativeLayout) view.findViewById(R.id.relative_layout_circle_image_view_event);
            this.circleImageViewEventPic = (CircleImageView) view.findViewById(R.id.circle_image_view_pic_event);

            this.relativeLayoutInnerTextViewEventAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_abb_event);
            this.textViewEventAbb = (TextView) view.findViewById(R.id.text_view_abb_event);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.textViewImageTitle = (TextView) view.findViewById(R.id.text_view_image_title);
            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.textViewDate = (TextView) view.findViewById(R.id.text_view_date);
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
        return "FeesPaidSimpleItem[" + super.toString() + "]";
    }

}