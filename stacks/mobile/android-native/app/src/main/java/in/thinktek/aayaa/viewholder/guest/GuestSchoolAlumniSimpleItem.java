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
import in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolAlumniActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersExStudentActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolAlumniSimpleItem extends GuestSchoolAlumniAbstractModelItem<GuestSchoolAlumniSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolAlumniSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolAlumniSimpleItem.class.getSimpleName();

    public GuestSchoolAlumniSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_alumni;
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
            holder.cardViewRootLayout.setVisibility(getRootLayout());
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

            holder.textViewGuestAlumniName.setText(getName());
            holder.textViewGuestAlumniName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGuestAlumniName.setTextColor(ContextCompat.getColor(
                    holder.textViewGuestAlumniName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewGuestAlumniHeading.setText(getOccupation());
            holder.textViewGuestAlumniHeading.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestAlumniHeading.setTextColor(ContextCompat.getColor(
                    holder.textViewGuestAlumniHeading.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewGuestAlumniBatch.setText("Batch of " + String.valueOf(getBatch()));
            holder.textViewGuestAlumniBatch.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.htmlTextViewGuestAlumniDescription.setHtml(getDescription());
            holder.htmlTextViewGuestAlumniDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewGuestAlumniHeading.setTextColor(ContextCompat.getColor(
                    holder.textViewGuestAlumniHeading.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsActiveExStudent() > 0) {
                holder.imageViewIsActiveStudent.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewIsActiveStudent.setVisibility(View.GONE);
            }

            String imageLink = getImage();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestAlumni);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewGuestAlumni);
                }

                holder.imageViewGuestAlumni.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("image", getImage());
                        bundle.putString("name", getName());
                        bundle.putString("date", "");

                        SchoolActivity schoolActivity = (SchoolActivity) view.getContext();
                        FragmentTransaction ft = schoolActivity.getSupportFragmentManager().beginTransaction();
                        SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                        newFragment.setArguments(bundle);
                        newFragment.show(ft, "slideshow");
                    }
                });
            } else {
                Glide.with(holder.imageViewGuestAlumni.getContext()).clear(
                        holder.imageViewGuestAlumni.getRootView());
                holder.imageViewGuestAlumni.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                if (getIsActiveExStudent() > 0) {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersExStudentActivity.class);
                            launchNewIntent.putExtra("ex_student_id", getGuestAlumniId());
                            launchNewIntent.putExtra("type", "edit");
                            launchNewIntent.putExtra("activity_title", getName());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                } else {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolAlumniActivity.class);
                            launchNewIntent.putExtra("guest_alumni_id", getGuestAlumniId());
                            launchNewIntent.putExtra("type", "edit");
                            launchNewIntent.putExtra("activity_title", getName());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewGuestSchoolAlumniActivity.class);
                        launchNewIntent.putExtra("guest_alumni_id", getGuestAlumniId());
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
                    FlexibleUtils.highlightText(holder.textViewGuestAlumniName, getName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestAlumniAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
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

        private TextView textViewGuestAlumniName, textViewGuestAlumniHeading, textViewGuestAlumniBatch;
        private HtmlTextView htmlTextViewGuestAlumniDescription;
        private CardView cardViewRootLayout;
        public Context mContext;
        private ImageView imageViewGuestAlumni, imageViewIsActiveStudent;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewGuestAlumniName = view.findViewById(R.id.text_view_guest_alumni_name);
            this.imageViewIsActiveStudent = view.findViewById(R.id.image_view_is_active_student);

            this.textViewGuestAlumniHeading = view.findViewById(R.id.text_view_guest_alumni_heading);
            this.textViewGuestAlumniBatch = view.findViewById(R.id.text_view_guest_alumni_batch);

            this.htmlTextViewGuestAlumniDescription = view.findViewById(R.id.html_text_view_guest_alumni_description);

            this.imageViewGuestAlumni = view.findViewById(R.id.image_view_guest_alumni_pic);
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
        return "GuestSchoolAlumniSimpleItem[" + super.toString() + "]";
    }

}