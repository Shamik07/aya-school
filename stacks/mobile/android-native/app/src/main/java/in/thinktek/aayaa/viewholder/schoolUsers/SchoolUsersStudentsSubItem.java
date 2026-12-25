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
import android.content.res.ColorStateList;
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
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStudentActivity;
import in.thinktek.aayaa.ui.activity.single.MedicalEmergencyStudentDetailsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.EvaluateDetailsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.FeesActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersStudentsSubItem extends SchoolUsersStudentsAbstractModelItem<SchoolUsersStudentsSubItem.ChildViewHolder>
        implements ISectionable<SchoolUsersStudentsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SchoolUsersStudentsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public SchoolUsersStudentsSubItem(String id) {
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
        return R.layout.list_item_school_users_students;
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
                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getStudentName(), adapter.getFilter(String.class),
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

            holder.textViewUserName.setText(getStudentName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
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
                    CircleProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewDivisionAbb.setText(String.valueOf(getDivisionAbb()));
            holder.textViewDivisionAbb.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivisionAbb.setTextColor(ContextCompat.getColor(holder.textViewDivisionAbb.getContext(),
                    R.color.ColorWhite));
            holder.textViewDivisionAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                    CircleProvider.ColorPrimary(getStudentUserSubAccountType())));

            if (isShowCallOption()) {
                holder.fabCall.show();
                holder.fabCall.setSize(FloatingActionButton.SIZE_MINI);
                holder.fabCall.setBackgroundColor(ContextCompat.getColor(holder.fabCall.getContext(), R.color.ColorCall));
                holder.fabCall.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.fabCall.getContext(), R.color.ColorCall)));
                holder.fabCall.setImageResource(R.drawable.ic_call_white_24dp);
                holder.fabCall.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Uri call = Uri.parse("tel:" + getStudentPhoneNumber());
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
                holder.fabCall.hide();
            }

            if (getStudentHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getStudentImage();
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
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getStudentAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
            }
        }

        setSchoolUsersStudentAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getSendTo().equalsIgnoreCase("FeesActivity")) {
                    Intent launchNewIntent = new Intent(view.getContext(), FeesActivity.class);
                    launchNewIntent.putExtra("activity_title", "Fees of " + getStudentName());
                    launchNewIntent.putExtra("student_id", getStudentId());
                    launchNewIntent.putExtra("type", "student");
                    view.getContext().startActivity(launchNewIntent);
                } else if (getSendTo().equalsIgnoreCase("CreateEditViewManageUsersStudentActivity")) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getStudentName());
                    launchNewIntent.putExtra("student_id", getStudentId());
                    view.getContext().startActivity(launchNewIntent);
                } else if (getSendTo().equalsIgnoreCase("MedicalEmergencyDetailsActivity")) {
                    Intent launchNewIntent = new Intent(view.getContext(), MedicalEmergencyStudentDetailsActivity.class);
                    launchNewIntent.putExtra("emergency_user_account_id", getStudentId());
                    launchNewIntent.putExtra("emergency_user_sub_account_type", getStudentUserSubAccountType());
                    launchNewIntent.putExtra("emergency_user_name", getStudentName());
                    launchNewIntent.putExtra("emergency_user_image_link", getStudentImage());
                    launchNewIntent.putExtra("emergency_user_has_image", getStudentHasImage());
                    view.getContext().startActivity(launchNewIntent);
                } else if (getSendTo().equalsIgnoreCase("EvaluateDetailsActivity")) {
                    Log.d(TAG, "EvaluateDetailsActivity reached ");
                    Intent launchNewIntent = new Intent(view.getContext(), EvaluateDetailsActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getStudentName());
                    launchNewIntent.putExtra("select_id", getStudentId());
                    launchNewIntent.putExtra("type", "student");
                    view.getContext().startActivity(launchNewIntent);
                }
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getStudentName() != null) {
            name = getStudentName();
            Log.v(TAG, "filter called! " + getStudentName().toLowerCase().trim().contains(constraint));
        }
        return (getStudentName() != null && name.toLowerCase().trim().contains(constraint));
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
                textViewDivisionName;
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
            this.textViewClassName = (TextView) view.findViewById(R.id.text_view_class);
            this.textViewDivisionName = (TextView) view.findViewById(R.id.text_view_division);

            this.fabCall = view.findViewById(R.id.fab_call);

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
        return "AssignPlanStepsListSubItem[" + super.toString() + "]";
    }
}