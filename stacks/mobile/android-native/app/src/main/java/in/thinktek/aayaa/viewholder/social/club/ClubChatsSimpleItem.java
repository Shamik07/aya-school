package in.thinktek.aayaa.viewholder.social.club;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubChatsSimpleItem extends ClubChatsAbstractModelItem<ClubChatsSimpleItem.ParentViewHolder>
        implements IFlexible<ClubChatsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ClubChatsSimpleItem.class.getSimpleName();

    public ClubChatsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_club_chat;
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
                switch (getMessageType()) {
                    case "text": {
                        if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                            FlexibleUtils.highlightText(holder.textViewTimestampTypeTextOther, getUserName(), adapter.getFilter(String.class),
                                    context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        }
                    }
                    break;

                    case "image": {
                        if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                            FlexibleUtils.highlightText(holder.textViewTimestampImageOther, getUserName(), adapter.getFilter(String.class),
                                    context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        }
                    }
                    break;

                    case "gif": {
                        if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                            FlexibleUtils.highlightText(holder.textViewTimestampGifOther, getUserName(), adapter.getFilter(String.class),
                                    context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        }
                    }
                    break;
                }
            }
        }

        try {
            holder.rootlayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootlayout.getVisibility() == View.VISIBLE) {
            holder.rootlayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootlayout.getContext(), ColorProvider.ColorBackground()));

            if (getIsCreator() > 0) {
                holder.rootLayoutSelf.setVisibility(View.VISIBLE);
                holder.rootLayoutOther.setVisibility(View.GONE);

                switch (getMessageType()) {
                    case "text": {
                        holder.relativeLayoutMessageTypeTextSelf.setVisibility(View.VISIBLE);
                        holder.relativeLayoutMessageTypeImageSelf.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeGifSelf.setVisibility(View.GONE);

                        holder.textViewMessageTypeTextSelf.setVisibility(View.VISIBLE);
                        holder.textViewTimestampTypeTextSelf.setVisibility(View.VISIBLE);

                        holder.textViewMessageTypeTextSelf.setText(getMessage());
                        holder.textViewMessageTypeTextSelf.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewMessageTypeTextSelf.setTextColor(ContextCompat.getColor(
                                holder.textViewMessageTypeTextSelf.getContext(),
                                R.color.ColorWhite));
                        holder.textViewMessageTypeTextSelf.setBackground(ContextCompat.getDrawable(
                                holder.textViewMessageTypeTextSelf.getContext(),
                                CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewTimestampTypeTextSelf.setText(getDateCreated());
                        holder.textViewTimestampTypeTextSelf.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTimestampTypeTextSelf.setTextColor(
                                ContextCompat.getColor(holder.textViewTimestampTypeTextSelf.getContext(),
                                        ColorProvider.ColorSecondaryText()));
                    }
                    break;

                    case "image": {
                        holder.relativeLayoutMessageTypeTextSelf.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeImageSelf.setVisibility(View.VISIBLE);
                        holder.relativeLayoutMessageTypeGifSelf.setVisibility(View.GONE);

                        holder.cardViewTypeImageSelf.setVisibility(View.VISIBLE);
                        holder.squareLayoutImageSelf.setVisibility(View.VISIBLE);
                        holder.imageViewImageSelf.setVisibility(View.VISIBLE);
                        holder.textViewTimestampImageSelf.setVisibility(View.VISIBLE);

                        holder.cardViewTypeImageSelf.setBackgroundColor(
                                ContextCompat.getColor(holder.cardViewTypeImageSelf.getContext(),
                                        ColorProvider.ColorCardBackground()));
                        holder.cardViewTypeImageSelf.setRadius(
                                holder.cardViewTypeImageSelf.getContext().getResources().getDimension(R.dimen.card_elevation));
                        holder.cardViewTypeImageSelf.setCardElevation(
                                holder.cardViewTypeImageSelf.getContext().getResources().getDimension(R.dimen.card_radius));
                        holder.cardViewTypeImageSelf.setUseCompatPadding(false);

                        holder.textViewTimestampTypeTextSelf.setText(getDateCreated());
                        holder.textViewTimestampTypeTextSelf.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTimestampTypeTextSelf.setTextColor(
                                ContextCompat.getColor(holder.textViewTimestampTypeTextSelf.getContext(),
                                        ColorProvider.ColorSecondaryText()));

                        String imageTitleLink = getMessage();
                        if (imageTitleLink != null) {
                            if (imageTitleLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewImageSelf);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewImageSelf);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.imageViewImageSelf.getContext()).clear(
                                    holder.imageViewImageSelf.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.imageViewImageSelf.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                    }
                    break;

                    case "gif": {
                        holder.relativeLayoutMessageTypeTextSelf.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeImageSelf.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeGifSelf.setVisibility(View.VISIBLE);

                        holder.cardViewTypeGifSelf.setVisibility(View.VISIBLE);
                        holder.squareLayoutGifSelf.setVisibility(View.VISIBLE);
                        holder.imageViewGifSelf.setVisibility(View.VISIBLE);
                        holder.textViewTimestampGifSelf.setVisibility(View.VISIBLE);

                        holder.cardViewTypeGifSelf.setBackgroundColor(
                                ContextCompat.getColor(holder.cardViewTypeGifSelf.getContext(),
                                        ColorProvider.ColorCardBackground()));
                        holder.cardViewTypeGifSelf.setRadius(
                                holder.cardViewTypeGifSelf.getContext().getResources().getDimension(R.dimen.card_elevation));
                        holder.cardViewTypeGifSelf.setCardElevation(
                                holder.cardViewTypeGifSelf.getContext().getResources().getDimension(R.dimen.card_radius));
                        holder.cardViewTypeGifSelf.setUseCompatPadding(false);

                        holder.textViewTimestampTypeTextSelf.setText(getDateCreated());
                        holder.textViewTimestampTypeTextSelf.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTimestampTypeTextSelf.setTextColor(
                                ContextCompat.getColor(holder.textViewTimestampTypeTextSelf.getContext(),
                                        ColorProvider.ColorSecondaryText()));

                        String imageTitleLink = getMessage();
                        if (imageTitleLink != null) {
                            if (imageTitleLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewGifSelf);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewGifSelf);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.imageViewGifSelf.getContext()).clear(
                                    holder.imageViewGifSelf.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.imageViewGifSelf.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                    }
                    break;
                }
            } else {
                holder.rootLayoutOther.setVisibility(View.VISIBLE);
                holder.rootLayoutSelf.setVisibility(View.GONE);

                switch (getMessageType()) {
                    case "text": {
                        holder.relativeLayoutMessageTypeTextOther.setVisibility(View.VISIBLE);
                        holder.relativeLayoutMessageTypeImageOther.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeGifOther.setVisibility(View.GONE);

                        holder.textViewMessageTypeTextOther.setVisibility(View.VISIBLE);
                        holder.textViewTimestampTypeTextOther.setVisibility(View.VISIBLE);

                        holder.textViewMessageTypeTextOther.setText(getMessage());
                        holder.textViewMessageTypeTextOther.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewMessageTypeTextOther.setTextColor(ContextCompat.getColor(
                                holder.textViewMessageTypeTextOther.getContext(),
                                R.color.ColorWhite));
                        holder.textViewMessageTypeTextOther.setBackground(ContextCompat.getDrawable(
                                holder.textViewMessageTypeTextOther.getContext(),
                                CircleProvider.BubbleChat(getCreatedByUserSubAccountType())));

                        holder.textViewTimestampTypeTextOther.setText(getUserName() + "\n" + getDateCreated());
                        holder.textViewTimestampTypeTextOther.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTimestampTypeTextOther.setTextColor(
                                ContextCompat.getColor(holder.textViewTimestampTypeTextOther.getContext(),
                                        ColorProvider.ColorSecondaryText()));

                        String imageTitleLink = getUserImageLink();
                        Log.d(TAG, "imageTitleLink Post " + imageTitleLink);
                        if (imageTitleLink != null) {
                            if (imageTitleLink.endsWith("gif")) {
                                Glide.with(holder.circleImageViewUserPicTypeTextOther.getContext())
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewUserPicTypeTextOther);
                            } else {
                                Glide.with(holder.circleImageViewUserPicTypeTextOther.getContext())
                                        .asBitmap()
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewUserPicTypeTextOther);
                            }
                        } else {
                            Glide.with(holder.circleImageViewUserPicTypeTextOther.getContext()).clear(
                                    holder.circleImageViewUserPicTypeTextOther.getRootView());
                            holder.circleImageViewUserPicTypeTextOther.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        holder.circleImageViewUserPicTypeTextOther.setBorderColor(ContextCompat.getColor(
                                holder.circleImageViewUserPicTypeTextOther.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewUserPicTypeTextOther.setBorderWidth(CIRCLE_STROKE_SMALL);

                        holder.circleImageViewUserPicTypeTextOther.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                launchNewIntent.putExtra("type", "view");
                                launchNewIntent.putExtra("has_contact_id", 0);
                                launchNewIntent.putExtra("contact_id", 0);
                                launchNewIntent.putExtra("user_is_prime", 1);
                                launchNewIntent.putExtra("user_id", "1");
                                launchNewIntent.putExtra("user_name", getUserName());
                                launchNewIntent.putExtra("user_abb", "");
                                launchNewIntent.putExtra("user_has_image", 1);
                                launchNewIntent.putExtra("user_image_link", getUserImageLink());
                                launchNewIntent.putExtra("user_sub_account_type", getCreatedByUserSubAccountType());
                                launchNewIntent.putExtra("user_is_online", 0);
                                launchNewIntent.putExtra("user_prime_id", getCreatedByUserPrimeId());
                                launchNewIntent.putExtra("user_account_id", getCreatedByUserAccountId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        });
                    }
                    break;

                    case "image": {
                        holder.relativeLayoutMessageTypeTextOther.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeImageOther.setVisibility(View.VISIBLE);
                        holder.relativeLayoutMessageTypeGifOther.setVisibility(View.GONE);

                        holder.cardViewTypeImageOther.setVisibility(View.VISIBLE);
                        holder.circleImageViewUserPicTypeImageOther.setVisibility(View.VISIBLE);
                        holder.squareLayoutImageOther.setVisibility(View.VISIBLE);
                        holder.imageViewImageOther.setVisibility(View.VISIBLE);
                        holder.textViewTimestampImageOther.setVisibility(View.VISIBLE);

                        holder.cardViewTypeImageOther.setBackgroundColor(
                                ContextCompat.getColor(holder.cardViewTypeImageOther.getContext(),
                                        ColorProvider.ColorCardBackground()));
                        holder.cardViewTypeImageOther.setRadius(
                                holder.cardViewTypeImageOther.getContext().getResources().getDimension(R.dimen.card_elevation));
                        holder.cardViewTypeImageOther.setCardElevation(
                                holder.cardViewTypeImageOther.getContext().getResources().getDimension(R.dimen.card_radius));
                        holder.cardViewTypeImageOther.setUseCompatPadding(false);

                        holder.textViewTimestampTypeTextOther.setText(getUserName() + "\n" + getDateCreated());
                        holder.textViewTimestampTypeTextOther.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTimestampTypeTextOther.setTextColor(
                                ContextCompat.getColor(holder.textViewTimestampTypeTextOther.getContext(),
                                        ColorProvider.ColorSecondaryText()));

                        String imageTitleLink = getMessage();
                        Log.d(TAG, "imageTitleLink Post " + imageTitleLink);
                        if (imageTitleLink != null) {
                            if (imageTitleLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewImageOther);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewImageOther);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.imageViewImageOther.getContext()).clear(
                                    holder.imageViewImageOther.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.imageViewImageOther.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        String imageUserLink = getUserImageLink();
                        Log.d(TAG, "imageUserLink Post " + imageUserLink);
                        if (imageUserLink != null) {
                            if (imageUserLink.endsWith("gif")) {
                                Glide.with(holder.circleImageViewUserPicTypeImageOther.getContext())
                                        .load(imageUserLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewUserPicTypeImageOther);
                            } else {
                                Glide.with(holder.circleImageViewUserPicTypeImageOther.getContext())
                                        .asBitmap()
                                        .load(imageUserLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewUserPicTypeImageOther);
                            }
                        } else {
                            Glide.with(holder.circleImageViewUserPicTypeImageOther.getContext()).clear(
                                    holder.circleImageViewUserPicTypeImageOther.getRootView());
                            holder.circleImageViewUserPicTypeImageOther.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        holder.circleImageViewUserPicTypeImageOther.setBorderColor(ContextCompat.getColor(
                                holder.circleImageViewUserPicTypeImageOther.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                        holder.circleImageViewUserPicTypeImageOther.setBorderWidth(CIRCLE_STROKE_SMALL);
                        holder.circleImageViewUserPicTypeImageOther.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                launchNewIntent.putExtra("type", "view");
                                launchNewIntent.putExtra("user_is_prime", 1);
                                launchNewIntent.putExtra("user_id", "1");
                                launchNewIntent.putExtra("user_name", getUserName());
                                launchNewIntent.putExtra("user_abb", "");
                                launchNewIntent.putExtra("user_has_image", 1);
                                launchNewIntent.putExtra("user_image_link", getUserImageLink());
                                launchNewIntent.putExtra("user_sub_account_type", getCreatedByUserSubAccountType());
                                launchNewIntent.putExtra("user_is_online", 0);
                                launchNewIntent.putExtra("user_prime_id", getCreatedByUserPrimeId());
                                launchNewIntent.putExtra("user_account_id", getCreatedByUserAccountId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        });
                    }
                    break;

                    case "gif": {
                        holder.relativeLayoutMessageTypeTextOther.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeImageOther.setVisibility(View.GONE);
                        holder.relativeLayoutMessageTypeGifOther.setVisibility(View.VISIBLE);

                        holder.cardViewTypeGifOther.setVisibility(View.VISIBLE);
                        holder.circleImageViewUserPicTypeGifOther.setVisibility(View.VISIBLE);
                        holder.squareLayoutGifOther.setVisibility(View.VISIBLE);
                        holder.imageViewGifOther.setVisibility(View.VISIBLE);
                        holder.textViewTimestampGifOther.setVisibility(View.VISIBLE);

                        holder.cardViewTypeGifOther.setBackgroundColor(
                                ContextCompat.getColor(holder.cardViewTypeGifOther.getContext(),
                                        ColorProvider.ColorCardBackground()));
                        holder.cardViewTypeGifOther.setRadius(
                                holder.cardViewTypeGifOther.getContext().getResources().getDimension(R.dimen.card_elevation));
                        holder.cardViewTypeGifOther.setCardElevation(
                                holder.cardViewTypeGifOther.getContext().getResources().getDimension(R.dimen.card_radius));
                        holder.cardViewTypeGifOther.setUseCompatPadding(false);

                        holder.textViewTimestampTypeTextOther.setText(getUserName() + "\n" + getDateCreated());
                        holder.textViewTimestampTypeTextOther.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewTimestampTypeTextOther.setTextColor(
                                ContextCompat.getColor(holder.textViewTimestampTypeTextOther.getContext(),
                                        ColorProvider.ColorSecondaryText()));

                        String imageTitleLink = getMessage();
                        Log.d(TAG, "imageTitleLink Post " + imageTitleLink);
                        if (imageTitleLink != null) {
                            if (imageTitleLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewGifOther);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageTitleLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.imageViewGifOther);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.imageViewGifOther.getContext()).clear(
                                    holder.imageViewGifOther.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.imageViewGifOther.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        String imageUserLink = getUserImageLink();
                        Log.d(TAG, "imageUserLink Post " + imageUserLink);
                        if (imageUserLink != null) {
                            if (imageUserLink.endsWith("gif")) {
                                Glide.with(holder.circleImageViewUserPicTypeGifOther.getContext())
                                        .load(imageUserLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewUserPicTypeGifOther);
                            } else {
                                Glide.with(holder.circleImageViewUserPicTypeGifOther.getContext())
                                        .asBitmap()
                                        .load(imageUserLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewUserPicTypeGifOther);
                            }
                        } else {
                            Glide.with(holder.circleImageViewUserPicTypeGifOther.getContext()).clear(
                                    holder.circleImageViewUserPicTypeGifOther.getRootView());
                            holder.circleImageViewUserPicTypeGifOther.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        holder.circleImageViewUserPicTypeGifOther.setBorderColor(ContextCompat.getColor(
                                holder.circleImageViewUserPicTypeGifOther.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewUserPicTypeGifOther.setBorderWidth(CIRCLE_STROKE_SMALL);

                        holder.circleImageViewUserPicTypeGifOther.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                launchNewIntent.putExtra("type", "view");
                                launchNewIntent.putExtra("user_is_prime", 1);
                                launchNewIntent.putExtra("user_id", "1");
                                launchNewIntent.putExtra("user_name", getUserName());
                                launchNewIntent.putExtra("user_abb", "");
                                launchNewIntent.putExtra("user_has_image", 1);
                                launchNewIntent.putExtra("user_image_link", getUserImageLink());
                                launchNewIntent.putExtra("user_sub_account_type", getCreatedByUserSubAccountType());
                                launchNewIntent.putExtra("user_is_online", 0);
                                launchNewIntent.putExtra("user_prime_id", getCreatedByUserPrimeId());
                                launchNewIntent.putExtra("user_account_id", getCreatedByUserAccountId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        });
                    }
                    break;
                }
            }
        }

    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootlayout;

        private RelativeLayout rootLayoutSelf;
        private RelativeLayout relativeLayoutMessageTypeTextSelf;
        private TextView textViewMessageTypeTextSelf;
        private TextView textViewTimestampTypeTextSelf;

        private RelativeLayout relativeLayoutMessageTypeImageSelf;
        private CardView cardViewTypeImageSelf;
        private SquareLayout squareLayoutImageSelf;
        private ImageView imageViewImageSelf;
        private TextView textViewTimestampImageSelf;

        private RelativeLayout relativeLayoutMessageTypeGifSelf;
        private CardView cardViewTypeGifSelf;
        private SquareLayout squareLayoutGifSelf;
        private ImageView imageViewGifSelf;
        private TextView textViewTimestampGifSelf;


        private RelativeLayout rootLayoutOther;
        private RelativeLayout relativeLayoutMessageTypeTextOther;
        private CircleImageView circleImageViewUserPicTypeTextOther;
        private TextView textViewMessageTypeTextOther;
        private TextView textViewTimestampTypeTextOther;

        private RelativeLayout relativeLayoutMessageTypeImageOther;
        private CircleImageView circleImageViewUserPicTypeImageOther;
        private CardView cardViewTypeImageOther;
        private SquareLayout squareLayoutImageOther;
        private ImageView imageViewImageOther;
        private TextView textViewTimestampImageOther;

        private RelativeLayout relativeLayoutMessageTypeGifOther;
        private CardView cardViewTypeGifOther;
        private CircleImageView circleImageViewUserPicTypeGifOther;
        private SquareLayout squareLayoutGifOther;
        private ImageView imageViewGifOther;
        private TextView textViewTimestampGifOther;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootlayout = view.findViewById(R.id.root_layout);

            this.rootLayoutSelf = view.findViewById(R.id.root_layout_self);
            this.relativeLayoutMessageTypeTextSelf = view.findViewById(R.id.relative_layout_message_type_text_self);
            this.textViewMessageTypeTextSelf = view.findViewById(R.id.message_type_text_self);
            this.textViewTimestampTypeTextSelf = view.findViewById(R.id.timestamp_type_text_self);

            this.relativeLayoutMessageTypeImageSelf = view.findViewById(R.id.relative_layout_message_type_image_self);
            this.cardViewTypeImageSelf = view.findViewById(R.id.card_view_type_image_self);
            this.squareLayoutImageSelf = view.findViewById(R.id.square_layout_image_self);
            this.imageViewImageSelf = view.findViewById(R.id.image_view_image_self);
            this.textViewTimestampImageSelf = view.findViewById(R.id.timestamp_type_image_self);

            this.relativeLayoutMessageTypeGifSelf = view.findViewById(R.id.relative_layout_message_type_gif_self);
            this.cardViewTypeGifSelf = view.findViewById(R.id.card_view_type_gif_self);
            this.squareLayoutGifSelf = view.findViewById(R.id.square_layout_gif_self);
            this.imageViewGifSelf = view.findViewById(R.id.image_view_gif_self);
            this.textViewTimestampGifSelf = view.findViewById(R.id.timestamp_type_gif_self);


            this.rootLayoutOther = view.findViewById(R.id.root_layout_other);
            this.relativeLayoutMessageTypeTextOther = view.findViewById(R.id.relative_layout_message_type_text_other);
            this.circleImageViewUserPicTypeTextOther = view.findViewById(R.id.circle_image_view_user_pic_type_text_other);
            this.textViewMessageTypeTextOther = view.findViewById(R.id.message_type_text_other);
            this.textViewTimestampTypeTextOther = view.findViewById(R.id.timestamp_type_text_other);

            this.relativeLayoutMessageTypeImageOther = view.findViewById(R.id.relative_layout_message_type_image_other);
            this.circleImageViewUserPicTypeImageOther = view.findViewById(R.id.image_view_user_pic_type_image_other);
            this.cardViewTypeImageOther = view.findViewById(R.id.card_view_type_image_other);
            this.squareLayoutImageOther = view.findViewById(R.id.image_view_square_layout_image_other);
            this.imageViewImageOther = view.findViewById(R.id.image_view_image_other);
            this.textViewTimestampImageOther = view.findViewById(R.id.timestamp_type_image_other);

            this.relativeLayoutMessageTypeGifOther = view.findViewById(R.id.relative_layout_message_type_gif_other);
            this.cardViewTypeGifOther = view.findViewById(R.id.card_view_type_gif_other);
            this.circleImageViewUserPicTypeGifOther = view.findViewById(R.id.image_view_user_pic_type_gif_other);
            this.squareLayoutGifOther = view.findViewById(R.id.image_view_square_layout_gif_other);
            this.imageViewGifOther = view.findViewById(R.id.image_view_gif_other);
            this.textViewTimestampGifOther = view.findViewById(R.id.timestamp_type_gif_other);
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
        return "ClubChatsSimpleItem[" + super.toString() + "]";
    }
}