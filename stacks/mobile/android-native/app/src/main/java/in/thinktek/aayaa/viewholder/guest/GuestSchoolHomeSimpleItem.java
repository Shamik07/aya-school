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
import in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolHomeActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolHomeSimpleItem extends GuestSchoolHomeAbstractModelItem<GuestSchoolHomeSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolHomeSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolHomeSimpleItem.class.getSimpleName();

    public GuestSchoolHomeSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_school_home;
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
            holder.cardViewRootLayout.setVisibility(getGuestSchoolRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if(holder.cardViewRootLayout.getVisibility() == View.VISIBLE){
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewGuestSchoolTitle.setText(getGuestSchoolTitle());
            holder.textViewGuestSchoolTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGuestSchoolTitle.setTextColor(ContextCompat.getColor(holder.textViewGuestSchoolTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewGuestSchoolDescription.setText(String.valueOf(getGuestSchoolDescription()));
            holder.textViewGuestSchoolDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestSchoolDescription.setTextColor(ContextCompat.getColor(holder.textViewGuestSchoolDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            String imageLink = getGuestSchoolImageLink();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestSchoolPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestSchoolPic);
                }

                holder.imageViewGuestSchoolPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("image", getGuestSchoolImageLink());
                        bundle.putString("name", getGuestSchoolTitle());
                        bundle.putString("date", "");

                        SchoolActivity schoolActivity = (SchoolActivity) view.getContext();
                        FragmentTransaction ft = schoolActivity.getSupportFragmentManager().beginTransaction();
                        SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                        newFragment.setArguments(bundle);
                        newFragment.show(ft, "slideshow");
                    }
                });
            } else {
                Glide.with(holder.imageViewGuestSchoolPic.getContext()).clear(
                        holder.imageViewGuestSchoolPic.getRootView());
                holder.imageViewGuestSchoolPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolHomeActivity.class);
                        launchNewIntent.putExtra("guest_home_id", getGuestSchoolHomeId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getGuestSchoolTitle());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getGuestSchoolTitle() != null && getGuestSchoolTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGuestSchoolTitle, getGuestSchoolTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestSchoolAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getName().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getGuestSchoolTitle() != null) {
            name = getGuestSchoolTitle();
            Log.v(TAG, "filter called! " + getGuestSchoolTitle().toLowerCase().trim().contains(constraint));
        }
        return (getGuestSchoolTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewGuestSchoolTitle;
        private HtmlTextView textViewGuestSchoolDescription;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutGuestSchoolPic;
        private ImageView imageViewGuestSchoolPic;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutGuestSchoolPic = view.findViewById(R.id.square_layout_guest_school_pic);
            this.imageViewGuestSchoolPic = view.findViewById(R.id.image_view_guest_school_pic);

            this.textViewGuestSchoolTitle = view.findViewById(R.id.text_view_guest_school_heading);
            this.textViewGuestSchoolDescription = view.findViewById(R.id.text_view_guest_school_description);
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
        return "GuestSchoolReviewSimpleItem[" + super.toString() + "]";
    }

}