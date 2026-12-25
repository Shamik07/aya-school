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
import in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolPrincipalActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersPrincipalActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolPrincipalSimpleItem extends GuestSchoolPrincipalAbstractModelItem<GuestSchoolPrincipalSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolPrincipalSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolPrincipalSimpleItem.class.getSimpleName();

    public GuestSchoolPrincipalSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_principal;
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
            holder.cardViewRootLayout.setVisibility(getGuestPrincipalRootLayout());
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

            holder.textViewGuestPrincipalName.setText(getGuestPrincipalName());
            holder.textViewGuestPrincipalName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGuestPrincipalName.setTextColor(ContextCompat.getColor(holder.textViewGuestPrincipalName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewGuestPrincipalTitle.setText(getGuestPrincipalTitle());
            holder.textViewGuestPrincipalTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestPrincipalTitle.setTextColor(ContextCompat.getColor(holder.textViewGuestPrincipalTitle.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewGuestPrincipalDescription.setText(getGuestPrincipalDescription());
            holder.textViewGuestPrincipalDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestPrincipalDescription.setTextColor(ContextCompat.getColor(holder.textViewGuestPrincipalDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewGuestPrincipalMessage.setHtml(String.valueOf(getGuestPrincipalMessage()));
            holder.textViewGuestPrincipalMessage.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestPrincipalMessage.setTextColor(ContextCompat.getColor(holder.textViewGuestPrincipalMessage.getContext(),
                    ColorProvider.ColorSecondaryText()));

            String imageLink = getGuestPrincipalImageLink();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestPrincipalPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestPrincipalPic);
                }

                holder.imageViewGuestPrincipalPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("image", getGuestPrincipalImageLink());
                        bundle.putString("name", getGuestPrincipalName());
                        bundle.putString("date", "");

                        SchoolActivity schoolActivity = (SchoolActivity) view.getContext();
                        FragmentTransaction ft = schoolActivity.getSupportFragmentManager().beginTransaction();
                        SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                        newFragment.setArguments(bundle);
                        newFragment.show(ft, "slideshow");
                    }
                });
            } else {
                Glide.with(holder.imageViewGuestPrincipalPic.getContext()).clear(
                        holder.imageViewGuestPrincipalPic.getRootView());
                holder.imageViewGuestPrincipalPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersPrincipalActivity.class);
                        launchNewIntent.putExtra("principal_id", getGuestPrincipalId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getGuestPrincipalName());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolPrincipalActivity.class);
                        launchNewIntent.putExtra("guest_principal_id", getGuestPrincipalId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getGuestPrincipalName());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getGuestPrincipalName() != null && getGuestPrincipalName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGuestPrincipalName, getGuestPrincipalName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestPrincipalAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getGuestPrincipalName() != null) {
            name = getGuestPrincipalName();
            Log.v(TAG, "filter called! " + getGuestPrincipalName().toLowerCase().trim().contains(constraint));
        }
        return (getGuestPrincipalName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewGuestPrincipalName, textViewGuestPrincipalTitle, textViewGuestPrincipalDescription;
        private HtmlTextView textViewGuestPrincipalMessage;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutGuestPrincipalPic;
        private ImageView imageViewGuestPrincipalPic;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutGuestPrincipalPic = view.findViewById(R.id.square_layout_guest_principal_pic);
            this.imageViewGuestPrincipalPic = view.findViewById(R.id.image_view_guest_principal_pic);

            this.textViewGuestPrincipalName = view.findViewById(R.id.text_view_guest_principal_name);
            this.textViewGuestPrincipalTitle = view.findViewById(R.id.text_view_guest_principal_title);
            this.textViewGuestPrincipalDescription = view.findViewById(R.id.text_view_guest_principal_description);

            this.textViewGuestPrincipalMessage = view.findViewById(R.id.text_view_guest_principal_message);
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
        return "GuestSchoolPrincipalSimpleItem[" + super.toString() + "]";
    }

}