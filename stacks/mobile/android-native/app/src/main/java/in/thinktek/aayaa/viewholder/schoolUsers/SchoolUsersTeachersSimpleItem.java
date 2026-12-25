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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersTeacherActivity;
import in.thinktek.aayaa.ui.activity.single.MedicalEmergencyDetailsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.EvaluateDetailsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.TimetableUpcomingTemplateActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersTeachersSimpleItem extends SchoolUsersTeachersAbstractModelItem<SchoolUsersTeachersSimpleItem.ParentViewHolder>
        implements IFlexible<SchoolUsersTeachersSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SchoolUsersTeachersSimpleItem.class.getSimpleName();

    public SchoolUsersTeachersSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_school_users_teachers;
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
                if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.linearLayoutRootLayout.setVisibility(getSchoolUsersTeachersRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(holder.linearLayoutRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText("Teacher")));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewPhoneNumber.setText("Phone - " + getUserPhone());
            holder.textViewPhoneNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPhoneNumber.setTextColor(ContextCompat.getColor(holder.textViewPhoneNumber.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewJobTitle.setText("Job title - " + getUserJobTitle());
            holder.textViewJobTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewJobTitle.setTextColor(ContextCompat.getColor(holder.textViewJobTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewEmailAddress.setText("Email - " + getUserEmail());
            holder.textViewEmailAddress.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewEmailAddress.setTextColor(ContextCompat.getColor(holder.textViewEmailAddress.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewEmailAddress.setVisibility(View.VISIBLE);

            holder.textViewSubjects.setText("Subjects - " + getTeacherSubjects());
            holder.textViewSubjects.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjects.setTextColor(ContextCompat.getColor(holder.textViewSubjects.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewSubjects.setVisibility(View.VISIBLE);

            if (isShowCallOption()) {
                holder.fabCall.show();
                holder.fabCall.setSize(FloatingActionButton.SIZE_MINI);
                holder.fabCall.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.fabCall.getContext(), R.color.ColorCall)));
                holder.fabCall.setBackgroundColor(ContextCompat.getColor(holder.fabCall.getContext(), R.color.ColorCall));
                holder.fabCall.setImageResource(R.drawable.ic_call_white_24dp);
                holder.fabCall.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Uri call = Uri.parse("tel:" + getUserPhone());
                        Intent surf = new Intent(Intent.ACTION_CALL, call);
                        if (ActivityCompat.checkSelfPermission(v.getContext(), Manifest.permission.CALL_PHONE)
                                != PackageManager.PERMISSION_GRANTED) {
                            return;
                        }
                        v.getContext().startActivity(surf);
                    }
                });
            } else {
                holder.fabCall.hide();
            }

            if (getUserIsOnline() > 0) {
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_not_available));
            }

            if (getUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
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
                        ColorProvider.ColorPrimary("Teacher")));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark("Teacher")));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark("Teacher")));
            }
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                switch (getViewPagerAdapterName()) {
                    case "SchoolUsers":
                    case "ManageUsers": {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersTeacherActivity.class);
                        launchNewIntent.putExtra("type", "update");
                        launchNewIntent.putExtra("activity_title", getUserName());
                        launchNewIntent.putExtra("teacher_id", getTeacherId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;

                    case "Timetable": {
                        Intent launchNewIntent = new Intent(view.getContext(), TimetableUpcomingTemplateActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getUserName());
                        launchNewIntent.putExtra("teacher_id", getTeacherId());
                        launchNewIntent.putExtra("timetable_type", "upcoming");
                        launchNewIntent.putExtra("teacher_name", getUserName());
                        launchNewIntent.putExtra("show_timetable_for", "teacher");
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;

                    case "MedicalEmergencyDetailsActivity": {
                        Intent launchNewIntent = new Intent(view.getContext(), MedicalEmergencyDetailsActivity.class);
                        launchNewIntent.putExtra("emergency_user_account_id", getTeacherId());
                        launchNewIntent.putExtra("emergency_user_sub_account_type", getUserSubAccountType());
                        launchNewIntent.putExtra("emergency_user_name", getUserName());
                        launchNewIntent.putExtra("emergency_user_image_link", getUserImageLink());
                        launchNewIntent.putExtra("emergency_user_has_image", getUserHasImage());
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;

                    case "EvaluateDetailsActivity": {
                        Intent launchNewIntent = new Intent(view.getContext(), EvaluateDetailsActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("activity_title", getUserName());
                        launchNewIntent.putExtra("select_id", getTeacherId());
                        launchNewIntent.putExtra("type", "teacher");
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;
                }
            }
        });

        setSchoolUsersTeachersAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewPhoneNumber,
                textViewJobTitle, textViewEmailAddress, textViewSubjects;
        private View viewDivider;
        private ImageView imageViewUserOnline;
        private FloatingActionButton fabCall;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.imageViewUserOnline = view.findViewById(R.id.image_view_user_online);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewJobTitle = view.findViewById(R.id.text_view_job_title);
            this.textViewEmailAddress = view.findViewById(R.id.text_view_email_address);
            this.textViewPhoneNumber = view.findViewById(R.id.text_view_phone_number);
            this.textViewSubjects = view.findViewById(R.id.text_view_subjects);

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
        return "SchoolUsersTeachersSimpleItem[" + super.toString() + "]";
    }

}