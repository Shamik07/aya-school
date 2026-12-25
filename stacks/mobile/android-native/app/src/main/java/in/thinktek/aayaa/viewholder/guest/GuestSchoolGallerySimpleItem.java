package in.thinktek.aayaa.viewholder.guest;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import org.sufficientlysecure.htmltextview.HtmlTextView;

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
import in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolGalleryImageActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolGallerySimpleItem extends GuestSchoolGalleryAbstractModelItem<GuestSchoolGallerySimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolGallerySimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolGallerySimpleItem.class.getSimpleName();

    public GuestSchoolGallerySimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_school_gallery;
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
            holder.cardViewRootLayout.setVisibility(getGuestGalleryRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewGuestGalleryTitle.setText(getGuestGalleryTitle());
            holder.textViewGuestGalleryTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestGalleryTitle.setTextColor(ContextCompat.getColor(holder.textViewGuestGalleryTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewGuestGalleryDescription.setHtml(String.valueOf(getGuestGalleryDescription()));
            holder.textViewGuestGalleryDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestGalleryDescription.setTextColor(ContextCompat.getColor(holder.textViewGuestGalleryDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            String imageLink = getGuestGalleryImageLink();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestGalleryPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestGalleryPic);
                }

                holder.imageViewGuestGalleryPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("image", getGuestGalleryImageLink());
                        bundle.putString("name", getGuestGalleryTitle());
                        bundle.putString("date", "");

                        SchoolActivity schoolActivity = (SchoolActivity) view.getContext();
                        FragmentTransaction ft = schoolActivity.getSupportFragmentManager().beginTransaction();
                        SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                        newFragment.setArguments(bundle);
                        newFragment.show(ft, "slideshow");
                    }
                });
            } else {
                Glide.with(holder.imageViewGuestGalleryPic.getContext()).clear(
                        holder.imageViewGuestGalleryPic.getRootView());
                holder.imageViewGuestGalleryPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolGalleryImageActivity.class);
                        launchNewIntent.putExtra("guest_school_image_id", getGuestGalleryId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getGuestGalleryTitle());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getGuestGalleryTitle() != null && getGuestGalleryTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGuestGalleryTitle, getGuestGalleryTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestGalleryAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getName().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getGuestGalleryTitle() != null) {
            name = getGuestGalleryTitle();
            Log.v(TAG, "filter called! " + getGuestGalleryTitle().toLowerCase().trim().contains(constraint));
        }
        return (getGuestGalleryTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewGuestGalleryTitle;
        private HtmlTextView textViewGuestGalleryDescription;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutGuestGalleryPic;
        private ImageView imageViewGuestGalleryPic;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutGuestGalleryPic = view.findViewById(R.id.square_layout_pic);
            this.imageViewGuestGalleryPic = view.findViewById(R.id.image_view_pic);

            this.textViewGuestGalleryTitle = view.findViewById(R.id.text_view_title);
            this.textViewGuestGalleryDescription = view.findViewById(R.id.text_view_description);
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
        return "GuestSchoolGallerySimpleItem[" + super.toString() + "]";
    }

}