package in.thinktek.aayaa.viewholder.attendance.list;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStudentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDefaulterStudentsSimpleItem extends AttendanceDefaulterStudentsAbstractModelItem<AttendanceDefaulterStudentsSimpleItem.ParentViewHolder>
        implements IFlexible<AttendanceDefaulterStudentsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AttendanceDefaulterStudentsSimpleItem.class.getSimpleName();

    public AttendanceDefaulterStudentsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_attendance_defaulter_students;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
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
            holder.linearLayoutRootLayout.setVisibility(getAttendanceDefaulterStudentsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(holder.linearLayoutRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getStudentName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewAttendance.setText("Attendance - " + String.valueOf(getAttendancePercentage())+" %");
            holder.textViewAttendance.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewLecturesAttended.setText("Lectures attended - " + String.valueOf(getLecturesAttended()));
            holder.textViewLecturesAttended.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLecturesAttended.setTextColor(ContextCompat.getColor(holder.textViewLecturesAttended.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalLectures.setText("Total lectures - " + String.valueOf(getTotalLectures()));
            holder.textViewTotalLectures.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTotalLectures.setTextColor(ContextCompat.getColor(holder.textViewTotalLectures.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewTotalLectures.setVisibility(View.VISIBLE);

            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")){
                holder.fabCall.hide();
            }else{
                holder.fabCall.show();
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getStudentName());
                        launchNewIntent.putExtra("student_id", getStudentId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }

            holder.fabCall.setSize(FloatingActionButton.SIZE_MINI);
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

            if (getStudentHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getStudentImageLink();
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

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getStudentUserSubAccountType());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
            }
        }

        setAttendanceDefaulterStudentsAdapterPosition(holder.getAdapterPosition());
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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayout;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewAttendance,
                textViewLecturesAttended, textViewTotalLectures;
        private View viewDivider;
        private FloatingActionButton fabCall;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewLecturesAttended = view.findViewById(R.id.text_view_lectures_attended);
            this.textViewTotalLectures = view.findViewById(R.id.text_view_total_lectures);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

            this.fabCall = view.findViewById(R.id.fab_call);

            this.viewDivider = view.findViewById(R.id.view_divider);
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
        return "AttendanceDefaulterStudentsSimpleItem[" + super.toString() + "]";
    }

}