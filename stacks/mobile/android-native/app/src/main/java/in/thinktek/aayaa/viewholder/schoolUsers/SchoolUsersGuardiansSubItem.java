package in.thinktek.aayaa.viewholder.schoolUsers;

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
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.github.clans.fab.FloatingActionButton;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStudentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersGuardiansSubItem extends SchoolUsersGuardiansAbstractModelItem<SchoolUsersGuardiansSubItem.ChildViewHolder>
        implements ISectionable<SchoolUsersGuardiansSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SchoolUsersGuardiansSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public SchoolUsersGuardiansSubItem(String id) {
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
        return R.layout.list_item_school_users_guardians;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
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

        try {
            holder.linearLayoutRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getGuardianName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimary(getGuardianUserSubAccountType())));

            holder.textViewStudentName.setVisibility(View.VISIBLE);
            holder.textViewStudentName.setText("Student name - " + getStudentName());
            holder.textViewStudentName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewClassName.setVisibility(View.VISIBLE);
            holder.textViewClassName.setText("Class - " + getClassName());
            holder.textViewClassName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewClassName.setTextColor(ContextCompat.getColor(holder.textViewClassName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDivisionName.setVisibility(View.VISIBLE);
            holder.textViewDivisionName.setText("Division - " + getDivisionName());
            holder.textViewDivisionName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDivisionName.setTextColor(ContextCompat.getColor(holder.textViewDivisionName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewRollNumber.setText(String.valueOf(getStudentRollNumber()));
            holder.textViewRollNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRollNumber.setTextColor(ContextCompat.getColor(holder.textViewRollNumber.getContext(),
                    R.color.ColorWhite));
            holder.textViewRollNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                    CircleProvider.ColorPrimary(getGuardianUserSubAccountType())));

            holder.textViewDivisionAbb.setText(String.valueOf(getDivisionAbb()));
            holder.textViewDivisionAbb.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivisionAbb.setTextColor(ContextCompat.getColor(holder.textViewDivisionAbb.getContext(),
                    R.color.ColorWhite));
            holder.textViewDivisionAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                    CircleProvider.ColorPrimary(getGuardianUserSubAccountType())));

            if (isShowCallOption()) {
                holder.fabCall.setVisibility(View.VISIBLE);
                holder.fabCall.setButtonSize(FloatingActionButton.SIZE_MINI);
                holder.fabCall.setColorNormal(ContextCompat.getColor(holder.fabCall.getContext(), R.color.ColorCall));
                holder.fabCall.setColorPressed(ContextCompat.getColor(holder.fabCall.getContext(),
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
            } else {
                holder.fabCall.setVisibility(View.GONE);
            }

            if (getGuardianHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getGuardianImage();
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
                        ColorProvider.ColorPrimary(getGuardianUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getGuardianAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getGuardianUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getGuardianUserSubAccountType())));
            }
        }

        setSchoolUsersGuardianAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                switch (getSendTo()) {
                    case "SchoolUsers":
                    case "ManageUsers":
                    case "CreateEditViewManageUsersGuardianActivity":{
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getStudentName());
                        launchNewIntent.putExtra("student_id", getStudentId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;
                }
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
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
    static final class ChildViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewRollNumber, textViewDivisionAbb, textViewUserName, textViewClassName,
                textViewDivisionName, textViewStudentName;
        private View viewDivider;

        private FloatingActionButton fabCall;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayout = (LinearLayout) view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = (CircleImageView) view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_user_abb);

            this.textViewRollNumber = (TextView) view.findViewById(R.id.text_view_roll_number);
            this.textViewDivisionAbb = (TextView) view.findViewById(R.id.text_view_division_abb);

            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.textViewStudentName = (TextView) view.findViewById(R.id.text_view_student_name);
            this.textViewClassName = (TextView) view.findViewById(R.id.text_view_class);
            this.textViewDivisionName = (TextView) view.findViewById(R.id.text_view_division);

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
        return "SchoolUsersGuardiansSubItem[" + super.toString() + "]";
    }
}