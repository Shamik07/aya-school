package in.thinktek.aayaa.viewholder.subscription;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.txusballesteros.widgets.AnimationMode;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolAdminDashboardSimpleItem extends SchoolAdminDashboardAbstractModelItem<SchoolAdminDashboardSimpleItem.ParentViewHolder>
        implements IFlexible<SchoolAdminDashboardSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SchoolAdminDashboardSimpleItem.class.getSimpleName();

    public SchoolAdminDashboardSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_school_admin_dashboard;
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
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder tempParentViewHolder = holder;

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorBackground()));

            holder.cardViewUsers.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewUsers.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewUsers.setRadius(holder.cardViewUsers.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewUsers.setCardElevation(holder.cardViewUsers.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewUsers.setUseCompatPadding(false);

            holder.linearLayoutUsers.setVisibility(View.VISIBLE);
            holder.linearLayoutNumberOfUsersRow.setVisibility(View.VISIBLE);

            holder.textViewUsersTag.setText("Total number of users -");
            holder.textViewUsersTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsersTag.setTextColor(ContextCompat.getColor(holder.textViewUsersTag.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewUsersTag.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUsersTag.setTextColor(ContextCompat.getColor(holder.textViewUsersTag.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewNumberOfUsersTitle.setText("Users");
            holder.textViewNumberOfUsersTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTitle.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalNumberOfUsers.setText(String.valueOf(getNumberOfUsers()));
            holder.textViewTotalNumberOfUsers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalNumberOfUsers.setTextColor(ContextCompat.getColor(holder.textViewTotalNumberOfUsers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagStudents.setText("Students");
            holder.textViewNumberOfUsersTagStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersStudents.setText(String.valueOf(getNumberOfStudents()));
            holder.textViewNumberOfUsersStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersGuardians.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagGuardians.setText("Guardians");
            holder.textViewNumberOfUsersTagGuardians.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersGuardians.setText(String.valueOf(getNumberOfGuardians()));
            holder.textViewNumberOfUsersGuardians.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersTeachers.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagTeachers.setText("Teachers");
            holder.textViewNumberOfUsersTagTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersTeachers.setText(String.valueOf(getNumberOfTeachers()));
            holder.textViewNumberOfUsersTeachers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersStaff.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagStaff.setText("Staff");
            holder.textViewNumberOfUsersTagStaff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersStaff.setText(String.valueOf(getNumberOfStaff()));
            holder.textViewNumberOfUsersStaff.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersPrincipals.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagPrincipals.setText("Principals");
            holder.textViewNumberOfUsersTagPrincipals.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersPrincipals.setText(String.valueOf(getNumberOfPrincipals()));
            holder.textViewNumberOfUsersPrincipals.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersTrustees.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagTrustees.setText("Trustees");
            holder.textViewNumberOfUsersTagTrustees.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersTrustees.setText(String.valueOf(getNumberOfTrustees()));
            holder.textViewNumberOfUsersTrustees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersExStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagExStudents.setText("Ex-students");
            holder.textViewNumberOfUsersTagExStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersExStudents.setText(String.valueOf(getNumberOfExStudents()));
            holder.textViewNumberOfUsersExStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfUsersSchoolAdmin.setVisibility(View.VISIBLE);
            holder.textViewNumberOfUsersTagSchoolAdmin.setText("School admins");
            holder.textViewNumberOfUsersTagSchoolAdmin.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfUsersTagSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersTagSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfUsersSchoolAdmin.setText(String.valueOf(getNumberOfSchoolAdmins()));
            holder.textViewNumberOfUsersSchoolAdmin.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfUsersSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfUsersSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialNumberUsers.setMinValue(0f);
            holder.chartDialNumberUsers.setMaxValue(100f);
            holder.chartDialNumberUsers.setAnimationMode(AnimationMode.OVERDRAW);

            holder.chartDialNumberUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartNumberOfUsers(view, tempParentViewHolder);
                }
            });

            performChartNumberOfUsers(holder.chartDialNumberUsers, holder);


            holder.cardViewActiveUsers.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewActiveUsers.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewActiveUsers.setRadius(holder.cardViewActiveUsers.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewActiveUsers.setCardElevation(holder.cardViewActiveUsers.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewActiveUsers.setUseCompatPadding(false);

            holder.linearLayoutActiveUsers.setVisibility(View.VISIBLE);
            holder.linearLayoutNumberOfActiveUsersRow.setVisibility(View.VISIBLE);

            holder.textViewActiveUsersTag.setText("Number of app activated users -");
            holder.textViewActiveUsersTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewActiveUsersTag.setTextColor(ContextCompat.getColor(holder.textViewActiveUsersTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfActiveUsersTitle.setText("Active users");
            holder.textViewNumberOfActiveUsersTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTitle.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalNumberOfActiveUsers.setText(String.valueOf(getNumberOfActiveUsers()));
            holder.textViewTotalNumberOfActiveUsers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalNumberOfActiveUsers.setTextColor(ContextCompat.getColor(holder.textViewTotalNumberOfActiveUsers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagStudents.setText("Students");
            holder.textViewNumberOfActiveUsersTagStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersStudents.setText(String.valueOf(getNumberOfActiveStudents()));
            holder.textViewNumberOfActiveUsersStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersGuardians.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagGuardians.setText("Guardians");
            holder.textViewNumberOfActiveUsersTagGuardians.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersGuardians.setText(String.valueOf(getNumberOfActiveGuardians()));
            holder.textViewNumberOfActiveUsersGuardians.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersTeachers.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagTeachers.setText("Teachers");
            holder.textViewNumberOfActiveUsersTagTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersTeachers.setText(String.valueOf(getNumberOfActiveTeachers()));
            holder.textViewNumberOfActiveUsersTeachers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersStaff.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagStaff.setText("Staff");
            holder.textViewNumberOfActiveUsersTagStaff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersStaff.setText(String.valueOf(getNumberOfActiveStaff()));
            holder.textViewNumberOfActiveUsersStaff.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersPrincipals.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagPrincipals.setText("Principals");
            holder.textViewNumberOfActiveUsersTagPrincipals.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersPrincipals.setText(String.valueOf(getNumberOfActivePrincipals()));
            holder.textViewNumberOfActiveUsersPrincipals.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersTrustees.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagTrustees.setText("Trustees");
            holder.textViewNumberOfActiveUsersTagTrustees.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersTrustees.setText(String.valueOf(getNumberOfActiveTrustees()));
            holder.textViewNumberOfActiveUsersTrustees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersExStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagExStudents.setText("Ex-students");
            holder.textViewNumberOfActiveUsersTagExStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersExStudents.setText(String.valueOf(getNumberOfActiveExStudents()));
            holder.textViewNumberOfActiveUsersExStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfActiveUsersSchoolAdmin.setVisibility(View.VISIBLE);
            holder.textViewNumberOfActiveUsersTagSchoolAdmin.setText("School admins");
            holder.textViewNumberOfActiveUsersTagSchoolAdmin.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfActiveUsersTagSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersTagSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfActiveUsersSchoolAdmin.setText(String.valueOf(getNumberOfActiveSchoolAdmins()));
            holder.textViewNumberOfActiveUsersSchoolAdmin.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfActiveUsersSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfActiveUsersSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialNumberActiveUsers.setMinValue(0f);
            holder.chartDialNumberActiveUsers.setMaxValue(100f);
            holder.chartDialNumberActiveUsers.setAnimationMode(AnimationMode.OVERDRAW);

            holder.chartDialNumberActiveUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartNumberOfActiveUsers(view, tempParentViewHolder);
                }
            });

            performChartNumberOfActiveUsers(holder.chartDialNumberActiveUsers, holder);


            holder.cardViewOnlineUsers.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewOnlineUsers.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewOnlineUsers.setRadius(holder.cardViewOnlineUsers.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewOnlineUsers.setCardElevation(holder.cardViewOnlineUsers.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewOnlineUsers.setUseCompatPadding(false);

            holder.linearLayoutOnlineUsers.setVisibility(View.VISIBLE);
            holder.linearLayoutNumberOfOnlineUsersRow.setVisibility(View.VISIBLE);

            holder.textViewOnlineUsersTag.setText("Number of online users -");
            holder.textViewOnlineUsersTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewOnlineUsersTag.setTextColor(ContextCompat.getColor(holder.textViewOnlineUsersTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfOnlineUsersTitle.setText("Online users");
            holder.textViewNumberOfOnlineUsersTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTitle.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalNumberOfOnlineUsers.setText(String.valueOf(getNumberOfOnlineUsers()));
            holder.textViewTotalNumberOfOnlineUsers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalNumberOfOnlineUsers.setTextColor(ContextCompat.getColor(holder.textViewTotalNumberOfOnlineUsers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagStudents.setText("Students");
            holder.textViewNumberOfOnlineUsersTagStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersStudents.setText(String.valueOf(getNumberOfOnlineStudents()));
            holder.textViewNumberOfOnlineUsersStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersGuardians.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagGuardians.setText("Guardians");
            holder.textViewNumberOfOnlineUsersTagGuardians.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersGuardians.setText(String.valueOf(getNumberOfOnlineGuardians()));
            holder.textViewNumberOfOnlineUsersGuardians.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersTeachers.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagTeachers.setText("Teachers");
            holder.textViewNumberOfOnlineUsersTagTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersTeachers.setText(String.valueOf(getNumberOfOnlineTeachers()));
            holder.textViewNumberOfOnlineUsersTeachers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersStaff.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagStaff.setText("Staff");
            holder.textViewNumberOfOnlineUsersTagStaff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersStaff.setText(String.valueOf(getNumberOfOnlineStaff()));
            holder.textViewNumberOfOnlineUsersStaff.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersPrincipals.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagPrincipals.setText("Principals");
            holder.textViewNumberOfOnlineUsersTagPrincipals.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersPrincipals.setText(String.valueOf(getNumberOfOnlinePrincipals()));
            holder.textViewNumberOfOnlineUsersPrincipals.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersTrustees.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagTrustees.setText("Trustees");
            holder.textViewNumberOfOnlineUsersTagTrustees.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersTrustees.setText(String.valueOf(getNumberOfOnlineTrustees()));
            holder.textViewNumberOfOnlineUsersTrustees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersExStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagExStudents.setText("Ex-students");
            holder.textViewNumberOfOnlineUsersTagExStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersExStudents.setText(String.valueOf(getNumberOfOnlineExStudents()));
            holder.textViewNumberOfOnlineUsersExStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfOnlineUsersSchoolAdmin.setVisibility(View.VISIBLE);
            holder.textViewNumberOfOnlineUsersTagSchoolAdmin.setText("School admins");
            holder.textViewNumberOfOnlineUsersTagSchoolAdmin.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOnlineUsersTagSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersTagSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOnlineUsersSchoolAdmin.setText(String.valueOf(getNumberOfOnlineSchoolAdmins()));
            holder.textViewNumberOfOnlineUsersSchoolAdmin.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfOnlineUsersSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOnlineUsersSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialNumberOnlineUsers.setMinValue(0f);
            holder.chartDialNumberOnlineUsers.setMaxValue(100f);
            holder.chartDialNumberOnlineUsers.setAnimationMode(AnimationMode.OVERDRAW);

            holder.chartDialNumberOnlineUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartNumberOfOnlineUsers(view, tempParentViewHolder);
                }
            });

            performChartNumberOfOnlineUsers(holder.chartDialNumberOnlineUsers, holder);


            holder.cardViewSmsUsers.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewSmsUsers.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewSmsUsers.setRadius(holder.cardViewSmsUsers.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewSmsUsers.setCardElevation(holder.cardViewSmsUsers.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewSmsUsers.setUseCompatPadding(false);

            holder.linearLayoutSmsUsers.setVisibility(View.VISIBLE);
            holder.linearLayoutNumberOfSmsUsersRow.setVisibility(View.VISIBLE);

            holder.textViewSmsUsersTag.setText("Number of sms enabled users -");
            holder.textViewSmsUsersTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSmsUsersTag.setTextColor(ContextCompat.getColor(holder.textViewSmsUsersTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfSmsUsersTitle.setText("Sms users");
            holder.textViewNumberOfSmsUsersTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTitle.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewTotalNumberOfSmsUsers.setText(String.valueOf(getNumberOfSmsUsers()));
            holder.textViewTotalNumberOfSmsUsers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTotalNumberOfSmsUsers.setTextColor(ContextCompat.getColor(holder.textViewTotalNumberOfSmsUsers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagStudents.setText("Students");
            holder.textViewNumberOfSmsUsersTagStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersStudents.setText(String.valueOf(getNumberOfSmsStudents()));
            holder.textViewNumberOfSmsUsersStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersGuardians.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagGuardians.setText("Guardians");
            holder.textViewNumberOfSmsUsersTagGuardians.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersGuardians.setText(String.valueOf(getNumberOfSmsGuardians()));
            holder.textViewNumberOfSmsUsersGuardians.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersGuardians.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersGuardians.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersTeachers.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagTeachers.setText("Teachers");
            holder.textViewNumberOfSmsUsersTagTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersTeachers.setText(String.valueOf(getNumberOfSmsTeachers()));
            holder.textViewNumberOfSmsUsersTeachers.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTeachers.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersStaff.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagStaff.setText("Staff");
            holder.textViewNumberOfSmsUsersTagStaff.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersStaff.setText(String.valueOf(getNumberOfSmsStaff()));
            holder.textViewNumberOfSmsUsersStaff.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersStaff.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersStaff.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersPrincipals.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagPrincipals.setText("Principals");
            holder.textViewNumberOfSmsUsersTagPrincipals.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersPrincipals.setText(String.valueOf(getNumberOfSmsPrincipals()));
            holder.textViewNumberOfSmsUsersPrincipals.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersPrincipals.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersPrincipals.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersTrustees.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagTrustees.setText("Trustees");
            holder.textViewNumberOfSmsUsersTagTrustees.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersTrustees.setText(String.valueOf(getNumberOfSmsTrustees()));
            holder.textViewNumberOfSmsUsersTrustees.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersTrustees.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTrustees.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersExStudents.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagExStudents.setText("Ex-students");
            holder.textViewNumberOfSmsUsersTagExStudents.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersExStudents.setText(String.valueOf(getNumberOfSmsExStudents()));
            holder.textViewNumberOfSmsUsersExStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersExStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersExStudents.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.linearLayoutMainNumberOfSmsUsersSchoolAdmin.setVisibility(View.VISIBLE);
            holder.textViewNumberOfSmsUsersTagSchoolAdmin.setText("School admins");
            holder.textViewNumberOfSmsUsersTagSchoolAdmin.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfSmsUsersTagSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersTagSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfSmsUsersSchoolAdmin.setText(String.valueOf(getNumberOfSmsSchoolAdmins()));
            holder.textViewNumberOfSmsUsersSchoolAdmin.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSmsUsersSchoolAdmin.setTextColor(ContextCompat.getColor(holder.textViewNumberOfSmsUsersSchoolAdmin.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.chartDialNumberSmsUsers.setMinValue(0f);
            holder.chartDialNumberSmsUsers.setMaxValue(100f);
            holder.chartDialNumberSmsUsers.setAnimationMode(AnimationMode.OVERDRAW);

            holder.chartDialNumberSmsUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    performChartNumberOfSmsUsers(view, tempParentViewHolder);
                }
            });

            performChartNumberOfSmsUsers(holder.chartDialNumberSmsUsers, holder);
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    private void performChartNumberOfUsers(View view, ParentViewHolder holder) {
        float numberOfStudents;
        if (getNumberOfStudents() > 0) {
            numberOfStudents = ((float) getNumberOfStudents() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfStudents = 0f;
        }

        float numberOfGuardians;
        if (getNumberOfGuardians() > 0) {
            numberOfGuardians = ((float) getNumberOfGuardians() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfGuardians = 0f;
        }

        float numberOfTeachers;
        if (getNumberOfTeachers() > 0) {
            numberOfTeachers = ((float) getNumberOfTeachers() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfTeachers = 0f;
        }

        float numberOfPrincipals;
        if (getNumberOfPrincipals() > 0) {
            numberOfPrincipals = ((float) getNumberOfPrincipals() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfPrincipals = 0f;
        }

        float numberOfStaff;
        if (getNumberOfStaff() > 0) {
            numberOfStaff = ((float) getNumberOfStaff() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfStaff = 0f;
        }

        float numberOfTrustees;
        if (getNumberOfTrustees() > 0) {
            numberOfTrustees = ((float) getNumberOfTrustees() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfTrustees = 0f;
        }

        float numberOfExStudents;
        if (getNumberOfExStudents() > 0) {
            numberOfExStudents = ((float) getNumberOfExStudents() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfExStudents = 0f;
        }

        float numberOfSchoolAdmins;
        if (getNumberOfSchoolAdmins() > 0) {
            numberOfSchoolAdmins = ((float) getNumberOfSchoolAdmins() * 100) / (float) getNumberOfUsers();
        } else {
            numberOfSchoolAdmins = 0f;
        }

        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue(numberOfStudents, ContextCompat.getColor(view.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfGuardians, ContextCompat.getColor(view.getContext(),
                R.color.GuardianColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfTeachers, ContextCompat.getColor(view.getContext(),
                R.color.TeacherColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfPrincipals, ContextCompat.getColor(view.getContext(),
                R.color.PrincipalColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfStaff, ContextCompat.getColor(view.getContext(),
                R.color.StaffColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfTrustees, ContextCompat.getColor(view.getContext(),
                R.color.TrusteeColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfExStudents, ContextCompat.getColor(view.getContext(),
                R.color.ExStudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSchoolAdmins, ContextCompat.getColor(view.getContext(),
                R.color.SchoolAdminColorPrimary)));
        holder.chartDialNumberUsers.setValues(fitChartValues);
    }

    private void performChartNumberOfActiveUsers(View view, ParentViewHolder holder) {
        float numberOfActiveStudents;
        if (getNumberOfActiveStudents() > 0) {
            numberOfActiveStudents = ((float) getNumberOfActiveStudents() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveStudents = 0f;
        }

        float numberOfActiveGuardians;
        if (getNumberOfActiveGuardians() > 0) {
            numberOfActiveGuardians = ((float) getNumberOfActiveGuardians() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveGuardians = 0f;
        }

        float numberOfActiveTeachers;
        if (getNumberOfActiveTeachers() > 0) {
            numberOfActiveTeachers = ((float) getNumberOfActiveTeachers() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveTeachers = 0f;
        }

        float numberOfActivePrincipals;
        if (getNumberOfActivePrincipals() > 0) {
            numberOfActivePrincipals = ((float) getNumberOfActivePrincipals() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActivePrincipals = 0f;
        }

        float numberOfActiveStaff;
        if (getNumberOfActiveStaff() > 0) {
            numberOfActiveStaff = ((float) getNumberOfActiveStaff() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveStaff = 0f;
        }

        float numberOfActiveTrustees;
        if (getNumberOfActiveTrustees() > 0) {
            numberOfActiveTrustees = ((float) getNumberOfActiveTrustees() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveTrustees = 0f;
        }

        float numberOfActiveExStudents;
        if (getNumberOfActiveExStudents() > 0) {
            numberOfActiveExStudents = ((float) getNumberOfActiveExStudents() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveExStudents = 0f;
        }

        float numberOfActiveSchoolAdmins;
        if (getNumberOfActiveSchoolAdmins() > 0) {
            numberOfActiveSchoolAdmins = ((float) getNumberOfActiveSchoolAdmins() * 100) / (float) getNumberOfActiveUsers();
        } else {
            numberOfActiveSchoolAdmins = 0f;
        }

        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue(numberOfActiveStudents, ContextCompat.getColor(view.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActiveGuardians, ContextCompat.getColor(view.getContext(),
                R.color.GuardianColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActiveTeachers, ContextCompat.getColor(view.getContext(),
                R.color.TeacherColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActivePrincipals, ContextCompat.getColor(view.getContext(),
                R.color.PrincipalColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActiveStaff, ContextCompat.getColor(view.getContext(),
                R.color.StaffColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActiveTrustees, ContextCompat.getColor(view.getContext(),
                R.color.TrusteeColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActiveExStudents, ContextCompat.getColor(view.getContext(),
                R.color.ExStudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfActiveSchoolAdmins, ContextCompat.getColor(view.getContext(),
                R.color.SchoolAdminColorPrimary)));
        holder.chartDialNumberActiveUsers.setValues(fitChartValues);
    }

    private void performChartNumberOfOnlineUsers(View view, ParentViewHolder holder) {
        float numberOfOnlineStudents;
        if (getNumberOfOnlineStudents() > 0) {
            numberOfOnlineStudents = ((float) getNumberOfOnlineStudents() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineStudents = 0f;
        }

        float numberOfOnlineGuardians;
        if (getNumberOfOnlineGuardians() > 0) {
            numberOfOnlineGuardians = ((float) getNumberOfOnlineGuardians() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineGuardians = 0f;
        }

        float numberOfOnlineTeachers;
        if (getNumberOfOnlineTeachers() > 0) {
            numberOfOnlineTeachers = ((float) getNumberOfOnlineTeachers() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineTeachers = 0f;
        }

        float numberOfOnlinePrincipals;
        if (getNumberOfOnlinePrincipals() > 0) {
            numberOfOnlinePrincipals = ((float) getNumberOfOnlinePrincipals() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlinePrincipals = 0f;
        }

        float numberOfOnlineStaff;
        if (getNumberOfOnlineStaff() > 0) {
            numberOfOnlineStaff = ((float) getNumberOfOnlineStaff() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineStaff = 0f;
        }

        float numberOfOnlineTrustees;
        if (getNumberOfOnlineTrustees() > 0) {
            numberOfOnlineTrustees = ((float) getNumberOfOnlineTrustees() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineTrustees = 0f;
        }

        float numberOfOnlineExStudents;
        if (getNumberOfOnlineExStudents() > 0) {
            numberOfOnlineExStudents = ((float) getNumberOfOnlineExStudents() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineExStudents = 0f;
        }

        float numberOfOnlineSchoolAdmins;
        if (getNumberOfOnlineSchoolAdmins() > 0) {
            numberOfOnlineSchoolAdmins = ((float) getNumberOfOnlineSchoolAdmins() * 100) / (float) getNumberOfOnlineUsers();
        } else {
            numberOfOnlineSchoolAdmins = 0f;
        }

        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue(numberOfOnlineStudents, ContextCompat.getColor(view.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlineGuardians, ContextCompat.getColor(view.getContext(),
                R.color.GuardianColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlineTeachers, ContextCompat.getColor(view.getContext(),
                R.color.TeacherColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlinePrincipals, ContextCompat.getColor(view.getContext(),
                R.color.PrincipalColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlineStaff, ContextCompat.getColor(view.getContext(),
                R.color.StaffColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlineTrustees, ContextCompat.getColor(view.getContext(),
                R.color.TrusteeColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlineExStudents, ContextCompat.getColor(view.getContext(),
                R.color.ExStudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfOnlineSchoolAdmins, ContextCompat.getColor(view.getContext(),
                R.color.SchoolAdminColorPrimary)));
        holder.chartDialNumberOnlineUsers.setValues(fitChartValues);
    }

    private void performChartNumberOfSmsUsers(View view, ParentViewHolder holder) {
        float numberOfSmsStudents;
        if (getNumberOfSmsStudents() > 0) {
            numberOfSmsStudents = ((float) getNumberOfSmsStudents() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsStudents = 0f;
        }

        float numberOfSmsGuardians;
        if (getNumberOfSmsGuardians() > 0) {
            numberOfSmsGuardians = ((float) getNumberOfSmsGuardians() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsGuardians = 0f;
        }

        float numberOfSmsTeachers;
        if (getNumberOfSmsTeachers() > 0) {
            numberOfSmsTeachers = ((float) getNumberOfSmsTeachers() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsTeachers = 0f;
        }

        float numberOfSmsPrincipals;
        if (getNumberOfSmsPrincipals() > 0) {
            numberOfSmsPrincipals = ((float) getNumberOfSmsPrincipals() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsPrincipals = 0f;
        }

        float numberOfSmsStaff;
        if (getNumberOfSmsStaff() > 0) {
            numberOfSmsStaff = ((float) getNumberOfSmsStaff() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsStaff = 0f;
        }

        float numberOfSmsTrustees;
        if (getNumberOfSmsTrustees() > 0) {
            numberOfSmsTrustees = ((float) getNumberOfSmsTrustees() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsTrustees = 0f;
        }

        float numberOfSmsExStudents;
        if (getNumberOfSmsExStudents() > 0) {
            numberOfSmsExStudents = ((float) getNumberOfSmsExStudents() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsExStudents = 0f;
        }

        float numberOfSmsSchoolAdmins;
        if (getNumberOfSmsSchoolAdmins() > 0) {
            numberOfSmsSchoolAdmins = ((float) getNumberOfSmsSchoolAdmins() * 100) / (float) getNumberOfSmsUsers();
        } else {
            numberOfSmsSchoolAdmins = 0f;
        }

        Collection<FitChartValue> fitChartValues = new ArrayList<>();
        fitChartValues.add(new FitChartValue(numberOfSmsStudents, ContextCompat.getColor(view.getContext(),
                R.color.StudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsGuardians, ContextCompat.getColor(view.getContext(),
                R.color.GuardianColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsTeachers, ContextCompat.getColor(view.getContext(),
                R.color.TeacherColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsPrincipals, ContextCompat.getColor(view.getContext(),
                R.color.PrincipalColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsStaff, ContextCompat.getColor(view.getContext(),
                R.color.StaffColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsTrustees, ContextCompat.getColor(view.getContext(),
                R.color.TrusteeColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsExStudents, ContextCompat.getColor(view.getContext(),
                R.color.ExStudentMaleColorPrimary)));
        fitChartValues.add(new FitChartValue(numberOfSmsSchoolAdmins, ContextCompat.getColor(view.getContext(),
                R.color.SchoolAdminColorPrimary)));

        holder.chartDialNumberSmsUsers.setValues(fitChartValues);
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;

        private CardView cardViewOnlineUsers;
        private LinearLayout linearLayoutOnlineUsers;
        private TextView textViewOnlineUsersTag;
        private FitChart chartDialNumberOnlineUsers;
        private TextView textViewTotalNumberOfOnlineUsers;
        private TextView textViewNumberOfOnlineUsersTitle;
        private LinearLayout linearLayoutNumberOfOnlineUsersRow;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersStudents;
        private TextView textViewNumberOfOnlineUsersTagStudents;
        private TextView textViewNumberOfOnlineUsersStudents;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersGuardians;
        private TextView textViewNumberOfOnlineUsersTagGuardians;
        private TextView textViewNumberOfOnlineUsersGuardians;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersTeachers;
        private TextView textViewNumberOfOnlineUsersTagTeachers;
        private TextView textViewNumberOfOnlineUsersTeachers;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersStaff;
        private TextView textViewNumberOfOnlineUsersTagStaff;
        private TextView textViewNumberOfOnlineUsersStaff;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersPrincipals;
        private TextView textViewNumberOfOnlineUsersTagPrincipals;
        private TextView textViewNumberOfOnlineUsersPrincipals;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersTrustees;
        private TextView textViewNumberOfOnlineUsersTagTrustees;
        private TextView textViewNumberOfOnlineUsersTrustees;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersExStudents;
        private TextView textViewNumberOfOnlineUsersTagExStudents;
        private TextView textViewNumberOfOnlineUsersExStudents;

        private LinearLayout linearLayoutMainNumberOfOnlineUsersSchoolAdmin;
        private TextView textViewNumberOfOnlineUsersTagSchoolAdmin;
        private TextView textViewNumberOfOnlineUsersSchoolAdmin;


        private CardView cardViewUsers;
        private LinearLayout linearLayoutUsers;
        private TextView textViewUsersTag;
        private FitChart chartDialNumberUsers;
        private TextView textViewTotalNumberOfUsers;
        private TextView textViewNumberOfUsersTitle;
        private LinearLayout linearLayoutNumberOfUsersRow;

        private LinearLayout linearLayoutMainNumberOfUsersStudents;
        private TextView textViewNumberOfUsersTagStudents;
        private TextView textViewNumberOfUsersStudents;

        private LinearLayout linearLayoutMainNumberOfUsersGuardians;
        private TextView textViewNumberOfUsersTagGuardians;
        private TextView textViewNumberOfUsersGuardians;

        private LinearLayout linearLayoutMainNumberOfUsersTeachers;
        private TextView textViewNumberOfUsersTagTeachers;
        private TextView textViewNumberOfUsersTeachers;

        private LinearLayout linearLayoutMainNumberOfUsersStaff;
        private TextView textViewNumberOfUsersTagStaff;
        private TextView textViewNumberOfUsersStaff;

        private LinearLayout linearLayoutMainNumberOfUsersPrincipals;
        private TextView textViewNumberOfUsersTagPrincipals;
        private TextView textViewNumberOfUsersPrincipals;

        private LinearLayout linearLayoutMainNumberOfUsersTrustees;
        private TextView textViewNumberOfUsersTagTrustees;
        private TextView textViewNumberOfUsersTrustees;

        private LinearLayout linearLayoutMainNumberOfUsersExStudents;
        private TextView textViewNumberOfUsersTagExStudents;
        private TextView textViewNumberOfUsersExStudents;

        private LinearLayout linearLayoutMainNumberOfUsersSchoolAdmin;
        private TextView textViewNumberOfUsersTagSchoolAdmin;
        private TextView textViewNumberOfUsersSchoolAdmin;


        private CardView cardViewActiveUsers;
        private LinearLayout linearLayoutActiveUsers;
        private TextView textViewActiveUsersTag;
        private FitChart chartDialNumberActiveUsers;
        private TextView textViewTotalNumberOfActiveUsers;
        private TextView textViewNumberOfActiveUsersTitle;
        private LinearLayout linearLayoutNumberOfActiveUsersRow;

        private LinearLayout linearLayoutMainNumberOfActiveUsersStudents;
        private TextView textViewNumberOfActiveUsersTagStudents;
        private TextView textViewNumberOfActiveUsersStudents;

        private LinearLayout linearLayoutMainNumberOfActiveUsersGuardians;
        private TextView textViewNumberOfActiveUsersTagGuardians;
        private TextView textViewNumberOfActiveUsersGuardians;

        private LinearLayout linearLayoutMainNumberOfActiveUsersTeachers;
        private TextView textViewNumberOfActiveUsersTagTeachers;
        private TextView textViewNumberOfActiveUsersTeachers;

        private LinearLayout linearLayoutMainNumberOfActiveUsersStaff;
        private TextView textViewNumberOfActiveUsersTagStaff;
        private TextView textViewNumberOfActiveUsersStaff;

        private LinearLayout linearLayoutMainNumberOfActiveUsersPrincipals;
        private TextView textViewNumberOfActiveUsersTagPrincipals;
        private TextView textViewNumberOfActiveUsersPrincipals;

        private LinearLayout linearLayoutMainNumberOfActiveUsersTrustees;
        private TextView textViewNumberOfActiveUsersTagTrustees;
        private TextView textViewNumberOfActiveUsersTrustees;

        private LinearLayout linearLayoutMainNumberOfActiveUsersExStudents;
        private TextView textViewNumberOfActiveUsersTagExStudents;
        private TextView textViewNumberOfActiveUsersExStudents;

        private LinearLayout linearLayoutMainNumberOfActiveUsersSchoolAdmin;
        private TextView textViewNumberOfActiveUsersTagSchoolAdmin;
        private TextView textViewNumberOfActiveUsersSchoolAdmin;


        private CardView cardViewSmsUsers;
        private LinearLayout linearLayoutSmsUsers;
        private TextView textViewSmsUsersTag;
        private FitChart chartDialNumberSmsUsers;
        private TextView textViewTotalNumberOfSmsUsers;
        private TextView textViewNumberOfSmsUsersTitle;
        private LinearLayout linearLayoutNumberOfSmsUsersRow;

        private LinearLayout linearLayoutMainNumberOfSmsUsersStudents;
        private TextView textViewNumberOfSmsUsersTagStudents;
        private TextView textViewNumberOfSmsUsersStudents;

        private LinearLayout linearLayoutMainNumberOfSmsUsersGuardians;
        private TextView textViewNumberOfSmsUsersTagGuardians;
        private TextView textViewNumberOfSmsUsersGuardians;

        private LinearLayout linearLayoutMainNumberOfSmsUsersTeachers;
        private TextView textViewNumberOfSmsUsersTagTeachers;
        private TextView textViewNumberOfSmsUsersTeachers;

        private LinearLayout linearLayoutMainNumberOfSmsUsersStaff;
        private TextView textViewNumberOfSmsUsersTagStaff;
        private TextView textViewNumberOfSmsUsersStaff;

        private LinearLayout linearLayoutMainNumberOfSmsUsersPrincipals;
        private TextView textViewNumberOfSmsUsersTagPrincipals;
        private TextView textViewNumberOfSmsUsersPrincipals;

        private LinearLayout linearLayoutMainNumberOfSmsUsersTrustees;
        private TextView textViewNumberOfSmsUsersTagTrustees;
        private TextView textViewNumberOfSmsUsersTrustees;

        private LinearLayout linearLayoutMainNumberOfSmsUsersExStudents;
        private TextView textViewNumberOfSmsUsersTagExStudents;
        private TextView textViewNumberOfSmsUsersExStudents;

        private LinearLayout linearLayoutMainNumberOfSmsUsersSchoolAdmin;
        private TextView textViewNumberOfSmsUsersTagSchoolAdmin;
        private TextView textViewNumberOfSmsUsersSchoolAdmin;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.cardViewOnlineUsers = view.findViewById(R.id.card_view_online_users);
            this.linearLayoutOnlineUsers = view.findViewById(R.id.linear_layout_online_users);
            this.textViewOnlineUsersTag = view.findViewById(R.id.text_view_online_users_tag);
            this.chartDialNumberOnlineUsers = view.findViewById(R.id.chart_dial_number_online_users);
            this.textViewTotalNumberOfOnlineUsers = view.findViewById(R.id.text_view_total_number_of_online_users);
            this.textViewNumberOfOnlineUsersTitle = view.findViewById(R.id.text_view_number_of_online_users_title);
            this.linearLayoutNumberOfOnlineUsersRow = view.findViewById(R.id.linear_layout_number_of_online_users_row);

            this.linearLayoutMainNumberOfOnlineUsersStudents = view.findViewById(R.id.linear_layout_main_number_of_online_users_students);
            this.textViewNumberOfOnlineUsersTagStudents = view.findViewById(R.id.text_view_number_of_online_users_tag_students);
            this.textViewNumberOfOnlineUsersStudents = view.findViewById(R.id.text_view_number_of_online_users_students);

            this.linearLayoutMainNumberOfOnlineUsersGuardians = view.findViewById(R.id.linear_layout_main_number_of_online_users_guardians);
            this.textViewNumberOfOnlineUsersTagGuardians = view.findViewById(R.id.text_view_number_of_online_users_tag_guardians);
            this.textViewNumberOfOnlineUsersGuardians = view.findViewById(R.id.text_view_number_of_online_users_guardians);

            this.linearLayoutMainNumberOfOnlineUsersTeachers = view.findViewById(R.id.linear_layout_main_number_of_online_users_teachers);
            this.textViewNumberOfOnlineUsersTagTeachers = view.findViewById(R.id.text_view_number_of_online_users_tag_teachers);
            this.textViewNumberOfOnlineUsersTeachers = view.findViewById(R.id.text_view_number_of_online_users_teachers);

            this.linearLayoutMainNumberOfOnlineUsersStaff = view.findViewById(R.id.linear_layout_main_number_of_online_users_staff);
            this.textViewNumberOfOnlineUsersTagStaff = view.findViewById(R.id.text_view_number_of_online_users_tag_staff);
            this.textViewNumberOfOnlineUsersStaff = view.findViewById(R.id.text_view_number_of_online_users_staff);

            this.linearLayoutMainNumberOfOnlineUsersPrincipals = view.findViewById(R.id.linear_layout_main_number_of_online_users_principals);
            this.textViewNumberOfOnlineUsersTagPrincipals = view.findViewById(R.id.text_view_number_of_online_users_tag_principals);
            this.textViewNumberOfOnlineUsersPrincipals = view.findViewById(R.id.text_view_number_of_online_users_principals);

            this.linearLayoutMainNumberOfOnlineUsersTrustees = view.findViewById(R.id.linear_layout_main_number_of_online_users_trustees);
            this.textViewNumberOfOnlineUsersTagTrustees = view.findViewById(R.id.text_view_number_of_online_users_tag_trustees);
            this.textViewNumberOfOnlineUsersTrustees = view.findViewById(R.id.text_view_number_of_online_users_trustees);

            this.linearLayoutMainNumberOfOnlineUsersExStudents = view.findViewById(R.id.linear_layout_main_number_of_online_users_ex_students);
            this.textViewNumberOfOnlineUsersTagExStudents = view.findViewById(R.id.text_view_number_of_online_users_tag_ex_students);
            this.textViewNumberOfOnlineUsersExStudents = view.findViewById(R.id.text_view_number_of_online_users_ex_students);

            this.linearLayoutMainNumberOfOnlineUsersSchoolAdmin = view.findViewById(R.id.linear_layout_main_number_of_online_users_school_admins);
            this.textViewNumberOfOnlineUsersTagSchoolAdmin = view.findViewById(R.id.text_view_number_of_online_users_tag_school_admins);
            this.textViewNumberOfOnlineUsersSchoolAdmin = view.findViewById(R.id.text_view_number_of_online_users_school_admins);


            this.cardViewUsers = view.findViewById(R.id.card_view_users);
            this.linearLayoutUsers = view.findViewById(R.id.linear_layout_users);
            this.textViewUsersTag = view.findViewById(R.id.text_view_users_tag);
            this.chartDialNumberUsers = view.findViewById(R.id.chart_dial_number_users);
            this.textViewTotalNumberOfUsers = view.findViewById(R.id.text_view_total_number_of_users);
            this.textViewNumberOfUsersTitle = view.findViewById(R.id.text_view_number_of_users_title);
            this.linearLayoutNumberOfUsersRow = view.findViewById(R.id.linear_layout_number_of_users_row);

            this.linearLayoutMainNumberOfUsersStudents = view.findViewById(R.id.linear_layout_main_number_of_users_students);
            this.textViewNumberOfUsersTagStudents = view.findViewById(R.id.text_view_number_of_users_tag_students);
            this.textViewNumberOfUsersStudents = view.findViewById(R.id.text_view_number_of_users_students);

            this.linearLayoutMainNumberOfUsersGuardians = view.findViewById(R.id.linear_layout_main_number_of_users_guardians);
            this.textViewNumberOfUsersTagGuardians = view.findViewById(R.id.text_view_number_of_users_tag_guardians);
            this.textViewNumberOfUsersGuardians = view.findViewById(R.id.text_view_number_of_users_guardians);

            this.linearLayoutMainNumberOfUsersTeachers = view.findViewById(R.id.linear_layout_main_number_of_users_teachers);
            this.textViewNumberOfUsersTagTeachers = view.findViewById(R.id.text_view_number_of_users_tag_teachers);
            this.textViewNumberOfUsersTeachers = view.findViewById(R.id.text_view_number_of_users_teachers);

            this.linearLayoutMainNumberOfUsersStaff = view.findViewById(R.id.linear_layout_main_number_of_users_staff);
            this.textViewNumberOfUsersTagStaff = view.findViewById(R.id.text_view_number_of_users_tag_staff);
            this.textViewNumberOfUsersStaff = view.findViewById(R.id.text_view_number_of_users_staff);

            this.linearLayoutMainNumberOfUsersPrincipals = view.findViewById(R.id.linear_layout_main_number_of_users_principals);
            this.textViewNumberOfUsersTagPrincipals = view.findViewById(R.id.text_view_number_of_users_tag_principals);
            this.textViewNumberOfUsersPrincipals = view.findViewById(R.id.text_view_number_of_users_principals);

            this.linearLayoutMainNumberOfUsersTrustees = view.findViewById(R.id.linear_layout_main_number_of_users_trustees);
            this.textViewNumberOfUsersTagTrustees = view.findViewById(R.id.text_view_number_of_users_tag_trustees);
            this.textViewNumberOfUsersTrustees = view.findViewById(R.id.text_view_number_of_users_trustees);

            this.linearLayoutMainNumberOfUsersExStudents = view.findViewById(R.id.linear_layout_main_number_of_users_ex_students);
            this.textViewNumberOfUsersTagExStudents = view.findViewById(R.id.text_view_number_of_users_tag_ex_students);
            this.textViewNumberOfUsersExStudents = view.findViewById(R.id.text_view_number_of_users_ex_students);

            this.linearLayoutMainNumberOfUsersSchoolAdmin = view.findViewById(R.id.linear_layout_main_number_of_users_school_admins);
            this.textViewNumberOfUsersTagSchoolAdmin = view.findViewById(R.id.text_view_number_of_users_tag_school_admins);
            this.textViewNumberOfUsersSchoolAdmin = view.findViewById(R.id.text_view_number_of_users_school_admins);


            this.cardViewActiveUsers = view.findViewById(R.id.card_view_active_users);
            this.linearLayoutActiveUsers = view.findViewById(R.id.linear_layout_active_users);
            this.textViewActiveUsersTag = view.findViewById(R.id.text_view_active_users_tag);
            this.chartDialNumberActiveUsers = view.findViewById(R.id.chart_dial_number_active_users);
            this.textViewTotalNumberOfActiveUsers = view.findViewById(R.id.text_view_total_number_of_active_users);
            this.textViewNumberOfActiveUsersTitle = view.findViewById(R.id.text_view_number_of_active_users_title);
            this.linearLayoutNumberOfActiveUsersRow = view.findViewById(R.id.linear_layout_number_of_active_users_row);

            this.linearLayoutMainNumberOfActiveUsersStudents = view.findViewById(R.id.linear_layout_main_number_of_active_users_students);
            this.textViewNumberOfActiveUsersTagStudents = view.findViewById(R.id.text_view_number_of_active_users_tag_students);
            this.textViewNumberOfActiveUsersStudents = view.findViewById(R.id.text_view_number_of_active_users_students);

            this.linearLayoutMainNumberOfActiveUsersGuardians = view.findViewById(R.id.linear_layout_main_number_of_active_users_guardians);
            this.textViewNumberOfActiveUsersTagGuardians = view.findViewById(R.id.text_view_number_of_active_users_tag_guardians);
            this.textViewNumberOfActiveUsersGuardians = view.findViewById(R.id.text_view_number_of_active_users_guardians);

            this.linearLayoutMainNumberOfActiveUsersTeachers = view.findViewById(R.id.linear_layout_main_number_of_active_users_teachers);
            this.textViewNumberOfActiveUsersTagTeachers = view.findViewById(R.id.text_view_number_of_active_users_tag_teachers);
            this.textViewNumberOfActiveUsersTeachers = view.findViewById(R.id.text_view_number_of_active_users_teachers);

            this.linearLayoutMainNumberOfActiveUsersStaff = view.findViewById(R.id.linear_layout_main_number_of_active_users_staff);
            this.textViewNumberOfActiveUsersTagStaff = view.findViewById(R.id.text_view_number_of_active_users_tag_staff);
            this.textViewNumberOfActiveUsersStaff = view.findViewById(R.id.text_view_number_of_active_users_staff);

            this.linearLayoutMainNumberOfActiveUsersPrincipals = view.findViewById(R.id.linear_layout_main_number_of_active_users_principals);
            this.textViewNumberOfActiveUsersTagPrincipals = view.findViewById(R.id.text_view_number_of_active_users_tag_principals);
            this.textViewNumberOfActiveUsersPrincipals = view.findViewById(R.id.text_view_number_of_active_users_principals);

            this.linearLayoutMainNumberOfActiveUsersTrustees = view.findViewById(R.id.linear_layout_main_number_of_active_users_trustees);
            this.textViewNumberOfActiveUsersTagTrustees = view.findViewById(R.id.text_view_number_of_active_users_tag_trustees);
            this.textViewNumberOfActiveUsersTrustees = view.findViewById(R.id.text_view_number_of_active_users_trustees);

            this.linearLayoutMainNumberOfActiveUsersExStudents = view.findViewById(R.id.linear_layout_main_number_of_active_users_ex_students);
            this.textViewNumberOfActiveUsersTagExStudents = view.findViewById(R.id.text_view_number_of_active_users_tag_ex_students);
            this.textViewNumberOfActiveUsersExStudents = view.findViewById(R.id.text_view_number_of_active_users_ex_students);

            this.linearLayoutMainNumberOfActiveUsersSchoolAdmin = view.findViewById(R.id.linear_layout_main_number_of_active_users_school_admins);
            this.textViewNumberOfActiveUsersTagSchoolAdmin = view.findViewById(R.id.text_view_number_of_active_users_tag_school_admins);
            this.textViewNumberOfActiveUsersSchoolAdmin = view.findViewById(R.id.text_view_number_of_active_users_school_admins);


            this.cardViewSmsUsers = view.findViewById(R.id.card_view_sms_users);
            this.linearLayoutSmsUsers = view.findViewById(R.id.linear_layout_sms_users);
            this.textViewSmsUsersTag = view.findViewById(R.id.text_view_sms_users_tag);
            this.chartDialNumberSmsUsers = view.findViewById(R.id.chart_dial_number_sms_users);
            this.textViewTotalNumberOfSmsUsers = view.findViewById(R.id.text_view_total_number_of_sms_users);
            this.textViewNumberOfSmsUsersTitle = view.findViewById(R.id.text_view_number_of_sms_users_title);
            this.linearLayoutNumberOfSmsUsersRow = view.findViewById(R.id.linear_layout_number_of_sms_users_row);

            this.linearLayoutMainNumberOfSmsUsersStudents = view.findViewById(R.id.linear_layout_main_number_of_sms_users_students);
            this.textViewNumberOfSmsUsersTagStudents = view.findViewById(R.id.text_view_number_of_sms_users_tag_students);
            this.textViewNumberOfSmsUsersStudents = view.findViewById(R.id.text_view_number_of_sms_users_students);

            this.linearLayoutMainNumberOfSmsUsersGuardians = view.findViewById(R.id.linear_layout_main_number_of_sms_users_guardians);
            this.textViewNumberOfSmsUsersTagGuardians = view.findViewById(R.id.text_view_number_of_sms_users_tag_guardians);
            this.textViewNumberOfSmsUsersGuardians = view.findViewById(R.id.text_view_number_of_sms_users_guardians);

            this.linearLayoutMainNumberOfSmsUsersTeachers = view.findViewById(R.id.linear_layout_main_number_of_sms_users_teachers);
            this.textViewNumberOfSmsUsersTagTeachers = view.findViewById(R.id.text_view_number_of_sms_users_tag_teachers);
            this.textViewNumberOfSmsUsersTeachers = view.findViewById(R.id.text_view_number_of_sms_users_teachers);

            this.linearLayoutMainNumberOfSmsUsersStaff = view.findViewById(R.id.linear_layout_main_number_of_sms_users_staff);
            this.textViewNumberOfSmsUsersTagStaff = view.findViewById(R.id.text_view_number_of_sms_users_tag_staff);
            this.textViewNumberOfSmsUsersStaff = view.findViewById(R.id.text_view_number_of_sms_users_staff);

            this.linearLayoutMainNumberOfSmsUsersPrincipals = view.findViewById(R.id.linear_layout_main_number_of_sms_users_principals);
            this.textViewNumberOfSmsUsersTagPrincipals = view.findViewById(R.id.text_view_number_of_sms_users_tag_principals);
            this.textViewNumberOfSmsUsersPrincipals = view.findViewById(R.id.text_view_number_of_sms_users_principals);

            this.linearLayoutMainNumberOfSmsUsersTrustees = view.findViewById(R.id.linear_layout_main_number_of_sms_users_trustees);
            this.textViewNumberOfSmsUsersTagTrustees = view.findViewById(R.id.text_view_number_of_sms_users_tag_trustees);
            this.textViewNumberOfSmsUsersTrustees = view.findViewById(R.id.text_view_number_of_sms_users_trustees);

            this.linearLayoutMainNumberOfSmsUsersExStudents = view.findViewById(R.id.linear_layout_main_number_of_sms_users_ex_students);
            this.textViewNumberOfSmsUsersTagExStudents = view.findViewById(R.id.text_view_number_of_sms_users_tag_ex_students);
            this.textViewNumberOfSmsUsersExStudents = view.findViewById(R.id.text_view_number_of_sms_users_ex_students);

            this.linearLayoutMainNumberOfSmsUsersSchoolAdmin = view.findViewById(R.id.linear_layout_main_number_of_sms_users_school_admins);
            this.textViewNumberOfSmsUsersTagSchoolAdmin = view.findViewById(R.id.text_view_number_of_sms_users_tag_school_admins);
            this.textViewNumberOfSmsUsersSchoolAdmin = view.findViewById(R.id.text_view_number_of_sms_users_school_admins);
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
        return "SchoolAdminOverviewSimpleItem[" + super.toString() + "]";
    }

}