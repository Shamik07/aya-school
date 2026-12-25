package in.thinktek.aayaa.viewholder.manageContent;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentGifCategoriesActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentGifCategoriesSimpleItem extends ManageContentGifCategoriesAbstractModelItem<ManageContentGifCategoriesSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentGifCategoriesSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentGifCategoriesSimpleItem.class.getSimpleName();

    public ManageContentGifCategoriesSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_gif_category;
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
            holder.rootLayout.setVisibility(getManageContentGifCategoryRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewGifCategoryName.setText(getManageContentGifCategoryTitle());
            holder.textViewGifCategoryName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGifCategoryName.setTextColor(ContextCompat.getColor(holder.textViewGifCategoryName.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewUsedCount.setText("Used Count - " + String.valueOf(getManageContentGifCategoryUsedCount()));
            holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewUsedCount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setText(getDateCreated());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfGifs.setText(String.valueOf(getManageContentGifCategoryNumberOfGifs()));
            holder.textViewNumberOfGifs.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfGifs.setTextColor(ContextCompat.getColor(holder.textViewNumberOfGifs.getContext(), R.color.ColorWhite));
            holder.textViewNumberOfGifs.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfGifs.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

            holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
            holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

            String imageLink = getManageContentGifCategoryIconLink();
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
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentGifCategoriesActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getManageContentGifCategoryTitle());
                launchNewIntent.putExtra("gif_category_id", getManageContentGifCategoryId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentGifCategoryTitle() != null && getManageContentGifCategoryTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGifCategoryName, getManageContentGifCategoryTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentGifCategoryAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getManageContentGifCategoryTitle() != null) {
            name = getManageContentGifCategoryTitle();
            Log.v(TAG, "filter called! " + getManageContentGifCategoryTitle().toLowerCase().trim().contains(constraint));
        }

        return (getManageContentGifCategoryTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewGifCategoryName, textViewUsedCount, textViewDateCreated,
                textViewNumberOfGifs;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_manage_content_gif_category);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_gif_category_pic);
            this.circleImageViewUserPic = (CircleImageView) view.findViewById(R.id.circle_image_view_gif_category_pic);

            this.textViewGifCategoryName = (TextView) view.findViewById(R.id.text_view_gif_category_name);
            this.textViewNumberOfGifs = (TextView) view.findViewById(R.id.text_view_number_of_gifs);
            this.textViewUsedCount = (TextView) view.findViewById(R.id.text_view_used_count);
            this.textViewDateCreated = (TextView) view.findViewById(R.id.text_view_gif_category_date_created);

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
        return "ManageContentGifCategoriesSimpleItem[" + super.toString() + "]";
    }

}