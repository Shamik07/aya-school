package in.thinktek.aayaa.viewholder.library.review;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.ReviewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewMainFavoritesSubItem extends ReviewMainFavoritesAbstractModelItem<ReviewMainFavoritesSubItem.ChildViewHolder>
        implements ISectionable<ReviewMainFavoritesSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ReviewMainFavoritesSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ReviewMainFavoritesSubItem(String id) {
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
        return R.layout.list_item_review_main_favorites;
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
            holder.rootLayout.setVisibility(getReviewMainFavoritesRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewFavoritesTitle.setText("Favorites");
            holder.textViewFavoritesTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewFavoritesTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewFavoritesTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewNumberOfFavorites.setText(String.valueOf("Number of favorites - "+getReviewMainNumberOfFavorites()));
            holder.textViewNumberOfFavorites.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfFavorites.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfFavorites.getContext(), ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                    holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.textViewUserAbb.setVisibility(View.VISIBLE);

            if(getReviewMainFavoriteHasImage() > 0) {

                holder.circleImageViewFavoritesPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewFavoritesPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getReviewMainFavoriteImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewFavoritesPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewFavoritesPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewFavoritesPic.getContext()).clear(
                            holder.circleImageViewFavoritesPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewFavoritesPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewFavoritesPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewFavoritesPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            }else{
                holder.circleImageViewFavoritesPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewFavoritesPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getReviewMainFavoriteAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), ReviewActivity.class);
                    launchNewIntent.putExtra("type", "all");
                    launchNewIntent.putExtra("show_favorites", 1);
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        /*if (getHolidayTitle() != null) {
            name = getHolidayTitle();
            Log.v(TAG, "filter called! " + getHolidayTitle().toLowerCase().trim().contains(constraint));
        }
        return (getHolidayTitle() != null && name.toLowerCase().trim().contains(constraint));*/
        return false;
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewFavoritesPic,
                relativeLayoutOuterTextViewUserAbb, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewFavoritesPic;
        private TextView textViewUserAbb, textViewFavoritesTitle, textViewNumberOfFavorites;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_review_main_favorites);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewFavoritesPic = view.findViewById(R.id.relative_layout_image_view_favorites_pic);
            this.circleImageViewFavoritesPic = view.findViewById(R.id.circle_image_view_favorites_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_favorites_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_favorites_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_favorites_abb);

            this.textViewFavoritesTitle = view.findViewById(R.id.text_view_favorites_title);
            this.textViewNumberOfFavorites = view.findViewById(R.id.text_view_number_of_favorites);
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
        return "ReviewMainFavoritesSubItem[" + super.toString() + "]";
    }

}