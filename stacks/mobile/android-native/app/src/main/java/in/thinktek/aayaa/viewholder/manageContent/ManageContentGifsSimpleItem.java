package in.thinktek.aayaa.viewholder.manageContent;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentGifActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentGifsSimpleItem extends ManageContentGifsAbstractModelItem<ManageContentGifsSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentGifsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentGifsSimpleItem.class.getSimpleName();

    public ManageContentGifsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_gif;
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
            holder.cardViewRootLayout.setVisibility(getManageContentGifRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewGifTitle.setText(getManageContentGifTitle());
            holder.textViewGifTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGifTitle.setTextColor(ContextCompat.getColor(holder.textViewGifTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewGifCategory.setText("Gif Category - " + getManageContentGifCategoryTitle());
            holder.textViewGifCategory.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGifCategory.setTextColor(ContextCompat.getColor(holder.textViewGifCategory.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewUsedCount.setText("Used count - " + getManageContentGifUsedCount());
            holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewUsedCount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setText("Date - " + getDateCreated());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            String imageLink = getManageContentGifLink();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentGif);

                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentGif);
                }
            } else {
                Glide.with(holder.imageViewManageContentGif.getContext()).clear(
                        holder.imageViewManageContentGif.getRootView());
                holder.imageViewManageContentGif.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentGifActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getManageContentGifTitle());
                launchNewIntent.putExtra("gif_id", getManageContentGifId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentGifTitle() != null && getManageContentGifTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGifTitle, getManageContentGifTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentGifAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getManageContentGifTitle() != null) {
            name = getManageContentGifTitle();
            Log.v(TAG, "filter called! " + getManageContentGifTitle().toLowerCase().trim().contains(constraint));
        }
        return (getManageContentGifTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayoutManageContentGif;
        private SquareLayout squareLayoutPicManageContentGif;
        private TextView textViewGifTitle, textViewGifCategory, textViewUsedCount, textViewDateCreated;
        private ImageView imageViewManageContentGif;
        private View viewDivider;
        private CardView cardViewRootLayout;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);
            this.squareLayoutPicManageContentGif = (SquareLayout) view.findViewById(R.id.square_layout_pic_manage_content_gif);
            this.imageViewManageContentGif = (ImageView) view.findViewById(R.id.image_view_pic_manage_content_gif);

            this.textViewGifTitle = (TextView) view.findViewById(R.id.text_view_gif_title);
            this.textViewGifCategory = (TextView) view.findViewById(R.id.text_view_gif_category);
            this.textViewUsedCount = (TextView) view.findViewById(R.id.text_view_used_count);

            this.textViewDateCreated = (TextView) view.findViewById(R.id.text_view_user_date_created);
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
        return "ManageContentGifsSimpleItem[" + super.toString() + "]";
    }

}