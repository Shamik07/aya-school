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
import android.widget.LinearLayout;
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
import in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolTeacherActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersTeacherActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolTeacherSimpleItem extends GuestSchoolTeacherAbstractModelItem<GuestSchoolTeacherSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolTeacherSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolTeacherSimpleItem.class.getSimpleName();

    public GuestSchoolTeacherSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_teacher;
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
            holder.linearLayoutGuestTeacherRootLayout.setVisibility(getGuestTeacherRootLayout());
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

            holder.textViewGuestTeacherName.setText(getName());
            holder.textViewGuestTeacherName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGuestTeacherName.setTextColor(ContextCompat.getColor(holder.textViewGuestTeacherName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewGuestTeacherTitle.setText(getTitle());
            holder.textViewGuestTeacherTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestTeacherTitle.setTextColor(ContextCompat.getColor(holder.textViewGuestTeacherTitle.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewGuestTeacherDescription.setText(String.valueOf(getDescription()));
            holder.textViewGuestTeacherDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestTeacherDescription.setTextColor(ContextCompat.getColor(holder.textViewGuestTeacherDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            String imageLink = getImage();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestTeacherPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestTeacherPic);
                }

                holder.imageViewGuestTeacherPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("image", getImage());
                        bundle.putString("name", getTitle());
                        bundle.putString("date", "");

                        SchoolActivity schoolActivity = (SchoolActivity) view.getContext();
                        FragmentTransaction ft = schoolActivity.getSupportFragmentManager().beginTransaction();
                        SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                        newFragment.setArguments(bundle);
                        newFragment.show(ft, "slideshow");
                    }
                });
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.imageViewGuestTeacherPic.getContext()).clear(
                        holder.imageViewGuestTeacherPic.getRootView());
                // remove the placeholder (optional); read comments below
                holder.imageViewGuestTeacherPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersTeacherActivity.class);
                        launchNewIntent.putExtra("principal_id", getTeacherId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getName());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolTeacherActivity.class);
                        launchNewIntent.putExtra("guest_principal_id", getTeacherId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getName());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getName() != null && getName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGuestTeacherName, getName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestTeacherAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getName() != null) {
            name = getName();
            Log.v(TAG, "filter called! " + getName().toLowerCase().trim().contains(constraint));
        }
        return (getName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewGuestTeacherName, textViewGuestTeacherTitle;
        private HtmlTextView textViewGuestTeacherDescription;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutGuestTeacherPic;
        private ImageView imageViewGuestTeacherPic;
        private LinearLayout linearLayoutGuestTeacherRootLayout;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);

            this.squareLayoutGuestTeacherPic = (SquareLayout) view.findViewById(R.id.square_layout_guest_teacher_pic);
            this.imageViewGuestTeacherPic = (ImageView) view.findViewById(R.id.image_view_guest_teacher_pic);

            this.textViewGuestTeacherName = (TextView) view.findViewById(R.id.text_view_guest_teacher_name);
            this.textViewGuestTeacherTitle = (TextView) view.findViewById(R.id.text_view_guest_teacher_title);
            this.textViewGuestTeacherDescription = (HtmlTextView) view.findViewById(R.id.text_view_guest_teacher_description);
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
        return "GuestSchoolTeacherSimpleItem[" + super.toString() + "]";
    }

}