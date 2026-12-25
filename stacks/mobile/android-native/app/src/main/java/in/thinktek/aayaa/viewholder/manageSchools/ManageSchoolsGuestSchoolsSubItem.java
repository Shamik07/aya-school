package in.thinktek.aayaa.viewholder.manageSchools;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.manageSchools.CreateEditViewManageSchoolsGuestSchoolActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSchoolsGuestSchoolsSubItem extends ManageSchoolsGuestSchoolsAbstractModelItem<ManageSchoolsGuestSchoolsSubItem.ChildViewHolder>
        implements ISectionable<ManageSchoolsGuestSchoolsSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = ManageSchoolsGuestSchoolsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ManageSchoolsGuestSchoolsSubItem(String id) {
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
        return R.layout.list_item_manage_schools_guest_school;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getManageSchoolsGuestSchoolRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewTitle.setText(getManageSchoolsGuestSchoolTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewStreamName.setText(getManageSchoolsGuestSchoolStreamName());
            holder.textViewStreamName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStreamName.setTextColor(ContextCompat.getColor(holder.textViewStreamName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewLocalAddress.setText(getManageSchoolsGuestSchoolLocalAddress());
            holder.textViewLocalAddress.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLocalAddress.setTextColor(ContextCompat.getColor(holder.textViewLocalAddress.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getManageSchoolsGuestSchoolIsPrime() > 0) {
                holder.linearLayoutIsPrime.setVisibility(View.VISIBLE);
                holder.imageViewIsPrime.setVisibility(View.VISIBLE);
                holder.imageViewIsPrime.setImageResource(R.drawable.ic_fav_yellow_24dp);
            } else {
                holder.linearLayoutIsPrime.setVisibility(View.GONE);
                holder.imageViewIsPrime.setVisibility(View.GONE);
            }

            if (getManageSchoolsGuestSchoolHasImage() > 0) {
                holder.circleImageViewSchoolPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSchoolPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSchoolAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.GONE);
                holder.textViewSchoolAbb.setVisibility(View.GONE);

                String imageLink = getManageSchoolsGuestSchoolImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSchoolPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSchoolPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSchoolPic.getContext()).clear(
                            holder.circleImageViewSchoolPic.getRootView());
                    holder.circleImageViewSchoolPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                if (getManageSchoolsGuestSchoolIsPrime() > 0) {
                    holder.circleImageViewSchoolPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("SchoolAdmin")));
                } else {
                    holder.circleImageViewSchoolPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Guest")));
                }
                holder.circleImageViewSchoolPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSchoolPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewSchoolPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSchoolAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.VISIBLE);
                holder.textViewSchoolAbb.setVisibility(View.VISIBLE);

                holder.textViewSchoolAbb.setText(getManageSchoolsGuestSchoolAbb());
                holder.textViewSchoolAbb.setTypeface(mTypefaceHeading);
                if (getManageSchoolsGuestSchoolIsPrime() > 0) {
                    holder.relativeLayoutInnerTextViewSchoolAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewSchoolAbb.getContext(), CircleProvider.ColorDark("SchoolAdmin")));
                    holder.textViewSchoolAbb.setBackground(ContextCompat.getDrawable(holder.textViewSchoolAbb.getContext(),
                            CircleProvider.ColorDark("SchoolAdmin")));
                } else {
                    holder.relativeLayoutInnerTextViewSchoolAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewSchoolAbb.getContext(), CircleProvider.ColorDark("Guest")));
                    holder.textViewSchoolAbb.setBackground(ContextCompat.getDrawable(holder.textViewSchoolAbb.getContext(),
                            CircleProvider.ColorDark("Guest")));
                }
            }
        }

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageSchoolsGuestSchoolTitle() != null && getManageSchoolsGuestSchoolTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getManageSchoolsGuestSchoolTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageSchoolsGuestSchoolActivity.class);
                launchNewIntent.putExtra("type", "update");
                launchNewIntent.putExtra("activity_title", getManageSchoolsGuestSchoolTitle());
                launchNewIntent.putExtra("guest_school_id", getManageSchoolsGuestSchoolId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setManageSchoolsGuestSchoolAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getManageSchoolsGuestSchoolTitle() != null) {
            name = getManageSchoolsGuestSchoolTitle();
            Log.v(TAG, "filter called! " + getManageSchoolsGuestSchoolTitle().toLowerCase().trim().contains(constraint));
        }
        return (getManageSchoolsGuestSchoolTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutIsPrime;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewSchoolPic, relativeLayoutOuterTextViewSchoolAbb,
                relativeLayoutInnerTextViewSchoolAbb;
        private CircleImageView circleImageViewSchoolPic;
        private TextView textViewSchoolAbb, textViewTitle, textViewStreamName, textViewLocalAddress;
        private View viewDivider;
        private ImageView imageViewIsPrime;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_manage_schools_guest_school);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewSchoolPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_school_pic);
            this.circleImageViewSchoolPic = (CircleImageView) view.findViewById(R.id.circle_image_view_school_pic);

            this.relativeLayoutOuterTextViewSchoolAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_school_abb);
            this.relativeLayoutInnerTextViewSchoolAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_school_abb);
            this.textViewSchoolAbb = (TextView) view.findViewById(R.id.text_view_school_abb);

            this.textViewTitle = (TextView) view.findViewById(R.id.text_view_title);
            this.textViewStreamName = (TextView) view.findViewById(R.id.text_view_stream_name);
            this.textViewLocalAddress = (TextView) view.findViewById(R.id.text_view_local_address);

            this.linearLayoutIsPrime = (LinearLayout) view.findViewById(R.id.linear_layout_is_prime);
            this.imageViewIsPrime = (ImageView) view.findViewById(R.id.image_view_is_prime);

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
        return "ManageSchoolsGuestSchoolSubItem[" + super.toString() + "]";
    }

}