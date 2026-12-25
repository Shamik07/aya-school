package in.thinktek.aayaa.viewholder.manageSchools;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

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
import in.thinktek.aayaa.ui.activity.createEditView.manageSchools.CreateEditViewManageSchoolsPrimeSchoolActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageSchoolsPrimeSchoolsSubItem extends ManageSchoolsPrimeSchoolsAbstractModelItem<ManageSchoolsPrimeSchoolsSubItem.ChildViewHolder>
        implements ISectionable<ManageSchoolsPrimeSchoolsSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = ManageSchoolsPrimeSchoolsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ManageSchoolsPrimeSchoolsSubItem(String id) {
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
        return R.layout.list_item_manage_schools_prime_school;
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
                holder.rootLayout.setVisibility(getManageSchoolsPrimeSchoolRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if(holder.rootLayout.getVisibility() == View.VISIBLE) {
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                        holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

                holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
                holder.textViewTitle.setText(getSchoolTitle());
                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.textViewStreamName.setText(getStreamName());
                holder.textViewStreamName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewStreamName.setTextColor(ContextCompat.getColor(holder.textViewStreamName.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewReferenceDetails.setText("Ref - " + getReferenceContactName() + " "
                        + getReferenceContactPhoneNumber());
                holder.textViewReferenceDetails.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewReferenceDetails.setTextColor(ContextCompat.getColor(
                        holder.textViewReferenceDetails.getContext(), ColorProvider.ColorSecondaryText()));

                if (getIsActive() > 0) {
                    holder.imageViewIsCoaching.setVisibility(View.GONE);
                } else {
                    holder.imageViewIsCoaching.setVisibility(View.VISIBLE);
                    holder.textViewReasonForDeactivation.setText("Reason - " + getReasonForDeactivation());
                    holder.textViewReasonForDeactivation.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewReasonForDeactivation.setTextColor(ContextCompat.getColor(
                            holder.textViewStreamName.getContext(), ColorProvider.ColorSecondaryText()));
                }


                holder.textViewLocalAddress.setText("Add - "+getSchoolLocalAddress());
                holder.textViewLocalAddress.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLocalAddress.setTextColor(ContextCompat.getColor(
                        holder.textViewLocalAddress.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewDateCreated.setText(getDateCreated());
                holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewDateCreated.setTextColor(ContextCompat.getColor(
                        holder.textViewDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

                if (getIsCoaching() > 0) {
                    holder.imageViewIsCoaching.setVisibility(View.VISIBLE);
                    holder.imageViewIsCoaching.setImageResource(R.mipmap.ic_marker_coaching_classes);
                } else {
                    holder.imageViewIsCoaching.setVisibility(View.VISIBLE);
                    holder.imageViewIsCoaching.setImageResource(R.drawable.ic_school_yellow_24dp);
                }

                holder.fabCall.setSize(FloatingActionButton.SIZE_MINI);
                holder.fabCall.setImageResource(R.drawable.ic_call_white_24dp);
                holder.fabCall.setBackgroundColor(ContextCompat.getColor(holder.fabCall.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                holder.fabCall.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(Intent.ACTION_CALL);
                        intent.setData(Uri.parse("tel:" + getReferenceContactPhoneNumber()));
                        if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                                != PackageManager.PERMISSION_GRANTED) {
                            // TODO: Consider calling
                            //    ActivityCompat#requestPermissions
                            // here to request the missing permissions, and then overriding
                            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                            //                                          int[] grantResults)
                            // to handle the case where the user grants the permission. See the documentation
                            // for ActivityCompat#requestPermissions for more details.
                            return;
                        }
                        view.getContext().startActivity(intent);
                    }
                });

                if (getSchoolHasImage() > 0) {

                    holder.circleImageViewSchoolPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewSchoolPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewSchoolAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.GONE);
                    holder.textViewSchoolAbb.setVisibility(View.GONE);

                    String imageLink = getSchoolImageLink();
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
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewSchoolPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewSchoolPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewSchoolPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewSchoolPic.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewSchoolPic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewSchoolAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.VISIBLE);
                    holder.textViewSchoolAbb.setVisibility(View.VISIBLE);

                    holder.textViewSchoolAbb.setText(getSchoolAbb());
                    holder.textViewSchoolAbb.setTypeface(mTypefaceHeading);

                    holder.relativeLayoutInnerTextViewSchoolAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewSchoolAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewSchoolAbb.setBackground(ContextCompat.getDrawable(
                            holder.textViewSchoolAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                }
            }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageSchoolsPrimeSchoolActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("prime_school_id", getPrimeSchoolId());
                view.getContext().startActivity(launchNewIntent);
            }
        });


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getSchoolTitle() != null && getSchoolTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getSchoolTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageSchoolsPrimeSchoolAdapterPosition(holder.getAdapterPosition());

    }

    @Override
    public boolean filter(String constraint) {
        String name = "";

        if (getSchoolTitle() != null) {
            name = getSchoolTitle();
            Log.v(TAG, "filter called! " + getSchoolTitle().toLowerCase().trim().contains(constraint));
        }

        return (getSchoolTitle() != null && name.toLowerCase().trim().contains(constraint));

    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewSchoolPic, relativeLayoutOuterTextViewSchoolAbb,
                relativeLayoutInnerTextViewSchoolAbb;
        private CircleImageView circleImageViewSchoolPic;
        private TextView textViewSchoolAbb, textViewTitle, textViewStreamName, textViewDateCreated,
                textViewReferenceDetails,textViewReasonForDeactivation,textViewLocalAddress;
        private View viewDivider;
        private ImageView imageViewIsCoaching;
        private FloatingActionButton fabCall;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_manage_schools_prime_school);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewSchoolPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_school_pic);
            this.circleImageViewSchoolPic = (CircleImageView) view.findViewById(R.id.circle_image_view_school_pic);

            this.relativeLayoutOuterTextViewSchoolAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_school_abb);
            this.relativeLayoutInnerTextViewSchoolAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_school_abb);
            this.textViewSchoolAbb = (TextView) view.findViewById(R.id.text_view_school_abb);

            this.textViewTitle = (TextView) view.findViewById(R.id.text_view_title);
            this.textViewStreamName = (TextView) view.findViewById(R.id.text_view_stream_name);

            this.textViewReferenceDetails = (TextView) view.findViewById(R.id.text_view_reference_details);
            this.textViewReasonForDeactivation = (TextView) view.findViewById(R.id.text_view_reason_for_deactivation);
            this.textViewLocalAddress = (TextView) view.findViewById(R.id.text_view_local_address);
            this.textViewDateCreated = (TextView) view.findViewById(R.id.text_view_date_created);

            this.imageViewIsCoaching = (ImageView) view.findViewById(R.id.image_view_is_coaching);



            this.fabCall = (FloatingActionButton) view.findViewById(R.id.fab_call);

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
        return "ManageSchoolsPrimeSchoolSubItem[" + super.toString() + "]";
    }

}