package in.thinktek.aayaa.viewholder;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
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
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentParentsListSimpleItem extends StudentParentsListAbstractModelItem<StudentParentsListSimpleItem.ParentViewHolder>
        implements IFlexible<StudentParentsListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = StudentParentsListSimpleItem.class.getSimpleName();

    public StudentParentsListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_student_parents;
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
            holder.cardViewRootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getGuardianName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText("Guardian")));

            holder.textViewPhoneNumber.setText("Phone - " + getGuardianPhoneNumber());
            holder.textViewPhoneNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPhoneNumber.setTextColor(ContextCompat.getColor(holder.textViewPhoneNumber.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getAppActivated() > 0) {
                holder.textViewAppActivated.setText("App activated - Yes");
            } else {
                holder.textViewAppActivated.setText("App activated - No");
            }
            holder.textViewAppActivated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAppActivated.setTextColor(ContextCompat.getColor(holder.textViewAppActivated.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewEmailAddress.setText("Email - " + getGuardianEmail());
            holder.textViewEmailAddress.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewEmailAddress.setTextColor(ContextCompat.getColor(holder.textViewEmailAddress.getContext(), ColorProvider.ColorSecondaryText()));
            holder.textViewEmailAddress.setVisibility(View.VISIBLE);

            holder.fabCall.show();
            holder.fabCall.setSize(FloatingActionButton.SIZE_MINI);
            holder.fabCall.setBackgroundColor(ContextCompat.getColor(holder.fabCall.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.fabCall.setImageResource(R.drawable.ic_call_white_24dp);
            holder.fabCall.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Uri call = Uri.parse("tel:" + getGuardianPhoneNumber());
                    Intent surf = new Intent(Intent.ACTION_CALL, call);
                    if (ActivityCompat.checkSelfPermission(v.getContext(), Manifest.permission.CALL_PHONE)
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
                    v.getContext().startActivity(surf);
                }
            });

            if (getGuardianHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getGuardianImageLink();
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

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary("Guardian")));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_LARGE);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getGuardianAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark("Guardian")));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbb.getContext(), CircleProvider.ColorDark("Guardian")));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getGuardianName() != null && getGuardianName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getGuardianName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("user_name", getGuardianName());
                launchNewIntent.putExtra("user_abb", getGuardianAbb());
                launchNewIntent.putExtra("user_has_image", getGuardianHasImage());
                launchNewIntent.putExtra("user_image_link", getGuardianImageLink());
                launchNewIntent.putExtra("user_sub_account_type", getGuardianUserSubAccountType());
                launchNewIntent.putExtra("user_is_online", 0);
                launchNewIntent.putExtra("user_prime_id", getGuardianUserPrimeId());
                launchNewIntent.putExtra("user_account_id", getGuardianId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getGuardianName() != null) {
            name = getGuardianName();
            Log.v(TAG, "filter called! " + getGuardianName().toLowerCase().trim().contains(constraint));
        }
        return (getGuardianName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private CardView cardViewRootLayout;
        private LinearLayout linearLayoutMain;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewPhoneNumber,
                textViewAppActivated, textViewEmailAddress;
        private FloatingActionButton fabCall;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);
            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewAppActivated = view.findViewById(R.id.text_view_app_activated);
            this.textViewEmailAddress = view.findViewById(R.id.text_view_email_address);
            this.textViewPhoneNumber = view.findViewById(R.id.text_view_phone_number);

            this.fabCall = view.findViewById(R.id.fab_call);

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
        return "StudentParentsListSimpleItem[" + super.toString() + "]";
    }

}