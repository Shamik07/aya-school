package in.thinktek.aayaa.viewholder;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountExStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuardian;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuest;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountMain;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountPrincipal;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountSchoolAdmin;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStaff;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTeacher;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTrustee;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountsModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.start.AccountSelectionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AccountSchoolSelectionListSimpleItem extends AccountSchoolSelectionListAbstractModelItem<AccountSchoolSelectionListSimpleItem.ParentViewHolder>
        implements IFlexible<AccountSchoolSelectionListSimpleItem.ParentViewHolder>,IFilterable<String>{

    public static final String TAG = AccountSchoolSelectionListSimpleItem.class.getSimpleName();

    public AccountSchoolSelectionListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_account_school_selection_list;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder, int position,
                               List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getAccountSchoolSelectionListRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.rootLayout.setRadius(holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);

            holder.textViewSchoolTitleAccountSchoolSelectionActivity.setText(getSchoolTitle());
            holder.textViewSchoolTitleAccountSchoolSelectionActivity.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSchoolTitleAccountSchoolSelectionActivity.setTextColor(ContextCompat.getColor(
                    holder.textViewSchoolTitleAccountSchoolSelectionActivity.getContext(),
                    ColorProvider.ColorUserPrimaryText("Main")));

            String imageLink = getSchoolImageLink();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.circleImageViewSchoolPicAccountSchoolSelectionActivity);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.circleImageViewSchoolPicAccountSchoolSelectionActivity);
                }
            } else {
                Glide.with(holder.circleImageViewSchoolPicAccountSchoolSelectionActivity.getContext()).clear(
                        holder.circleImageViewSchoolPicAccountSchoolSelectionActivity.getRootView());
                holder.circleImageViewSchoolPicAccountSchoolSelectionActivity.setImageResource(
                        R.drawable.ic_account_circle_grey_400_24dp);
            }

            holder.circleImageViewSchoolPicAccountSchoolSelectionActivity.setBorderColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.MainColorPrimary));
            holder.circleImageViewSchoolPicAccountSchoolSelectionActivity.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            holder.rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    USER_PRIME_ID = getUserPrimeId();
                    SCHOOL_ID = getSchoolId();
                    GUEST_SCHOOL_ID = getGuestSchoolId();
                    SCHOOL_NAME = getSchoolTitle();

                    int isStudent = 0, isTeacher = 0, isGuardian = 0, isExStudent = 0,
                            isStaff = 0, isPrincipal = 0, isMain = 0, isTrustee = 0,
                            isSchoolAdmin = 0, hasSchoolBusService = 0, hasChat = 0,
                            hasContact = 0, hasNews = 0;
                    RegistrationAccountsModel registrationAccountsModel = getRegistrationAccountsModel();

                    isStudent = getIsStudent();
                    isTeacher = getIsTeacher();
                    isGuardian = getIsGuardian();
                    isExStudent = getIsExStudent();
                    isStaff = getIsStaff();
                    isPrincipal = getIsPrincipal();
                    isMain = getIsMain();
                    isTrustee = getIsTrustee();
                    isSchoolAdmin = getIsSchoolAdmin();
                    hasChat = getHasChat();
                    hasContact = getHasContacts();
                    hasNews = getHasNews();

                    SharedPreferences sharedPreferences = view.getContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    SharedPreferences.Editor editorTemp = sharedPreferences.edit();
                    editorTemp.putInt("user_school_id", SCHOOL_ID);
                    editorTemp.putInt("user_guest_school_id", GUEST_SCHOOL_ID);
                    editorTemp.putString("user_school_name", SCHOOL_NAME);
                    editorTemp.putInt("user_has_school_bus_service", hasSchoolBusService);
                    editorTemp.putInt("user_has_chat", hasChat);
                    editorTemp.putInt("user_has_contact", hasContact);
                    editorTemp.putInt("user_has_news", hasNews);

                    USER_NAME = getFirstName() + " " + getLastName();
                    editorTemp.putString("google_profile_name", USER_NAME);
                    editorTemp.putString("user_first_name", getFirstName());
                    editorTemp.putString("user_middle_name", getMiddleName());
                    editorTemp.putString("user_last_name", getLastName());
                    editorTemp.putInt("user_profile_pic_set", getUserProfilePicSet());
                    editorTemp.putString("user_home_square_image", getUserHomeSquareImage());
                    editorTemp.putInt("user_home_rectangle_image_set", getUserHomeRectangleImageSet());
                    editorTemp.putString("user_home_rectangle_image", getUserHomeRectangleImage());
                    editorTemp.putString("user_status", getUserStatus());

                    editorTemp.apply();

                    Gson gson = new Gson();

                    RegistrationAccountStudent registrationAccountStudent = registrationAccountsModel.getRegistrationAccountStudent();
                    RegistrationAccountTeacher registrationAccountTeacher = registrationAccountsModel.getRegistrationAccountTeacher();
                    RegistrationAccountGuardian registrationAccountGuardian = registrationAccountsModel.getRegistrationAccountGuardian();
                    RegistrationAccountExStudent registrationAccountExStudent = registrationAccountsModel.getRegistrationAccountExStudent();
                    RegistrationAccountStaff registrationAccountStaff = registrationAccountsModel.getRegistrationAccountStaff();
                    RegistrationAccountPrincipal registrationAccountPrincipal = registrationAccountsModel.getRegistrationAccountPrincipal();
                    RegistrationAccountMain registrationAccountMain = registrationAccountsModel.getRegistrationAccountMain();
                    RegistrationAccountTrustee registrationAccountTrustee = registrationAccountsModel.getRegistrationAccountTrustee();
                    RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin = registrationAccountsModel.getRegistrationAccountSchoolAdmin();
                    RegistrationAccountGuest registrationAccountGuest = registrationAccountsModel.getRegistrationAccountGuest();

                    Intent intent = new Intent(view.getContext(), AccountSelectionActivity.class);
                    intent.putExtra("switch_accounts", true);
                    if (isStudent > 0) {
                        String registrationAccountStudentString = gson.toJson(registrationAccountStudent);
                        intent.putExtra("registration_account_student", registrationAccountStudentString);
                    }
                    intent.putExtra("student_account_valid", registrationAccountStudent.getAccountValid());
                    intent.putExtra("student_account_pic", registrationAccountStudent.getAccountPic());
                    intent.putExtra("student_move_to", registrationAccountStudent.getMoveTo());


                    if (isTeacher > 0) {
                        String registrationAccountTeacherString = gson.toJson(registrationAccountTeacher);
                        intent.putExtra("registration_account_teacher", registrationAccountTeacherString);
                    }
                    intent.putExtra("teacher_account_valid", registrationAccountTeacher.getAccountValid());
                    intent.putExtra("teacher_account_pic", registrationAccountTeacher.getAccountPic());
                    intent.putExtra("teacher_move_to", registrationAccountTeacher.getMoveTo());

                    if (isGuardian > 0) {
                        String registrationAccountGuardianString = gson.toJson(registrationAccountGuardian);
                        intent.putExtra("registration_account_guardian", registrationAccountGuardianString);
                    }
                    intent.putExtra("guardian_account_valid", registrationAccountGuardian.getAccountValid());
                    intent.putExtra("guardian_account_pic", registrationAccountGuardian.getAccountPic());
                    intent.putExtra("guardian_move_to", registrationAccountGuardian.getMoveTo());

                    if (isStaff > 0) {
                        String registrationAccountStaffString = gson.toJson(registrationAccountStaff);
                        intent.putExtra("registration_account_staff", registrationAccountStaffString);
                    }
                    intent.putExtra("staff_account_valid", registrationAccountStaff.getAccountValid());
                    intent.putExtra("staff_account_pic", registrationAccountStaff.getAccountPic());
                    intent.putExtra("staff_move_to", registrationAccountStaff.getMoveTo());

                    if (isPrincipal > 0) {
                        String registrationAccountPrincipalString = gson.toJson(registrationAccountPrincipal);
                        intent.putExtra("registration_account_principal", registrationAccountPrincipalString);
                    }
                    intent.putExtra("principal_account_valid", registrationAccountPrincipal.getAccountValid());
                    intent.putExtra("principal_account_pic", registrationAccountPrincipal.getAccountPic());
                    intent.putExtra("principal_move_to", registrationAccountPrincipal.getMoveTo());

                    if (isExStudent > 0) {
                        String registrationAccountExStudentString = gson.toJson(registrationAccountExStudent);
                        intent.putExtra("registration_account_ex_student", registrationAccountExStudentString);
                    }
                    intent.putExtra("ex_student_account_valid", registrationAccountExStudent.getAccountValid());
                    intent.putExtra("ex_student_account_pic", registrationAccountExStudent.getAccountPic());
                    intent.putExtra("ex_student_move_to", registrationAccountExStudent.getMoveTo());

                    if (isSchoolAdmin > 0) {
                        String registrationAccountSchoolAdminString = gson.toJson(registrationAccountSchoolAdmin);
                        intent.putExtra("registration_account_school_admin", registrationAccountSchoolAdminString);
                    }
                    intent.putExtra("school_admin_account_valid", registrationAccountSchoolAdmin.getAccountValid());
                    intent.putExtra("school_admin_account_pic", registrationAccountSchoolAdmin.getAccountPic());
                    intent.putExtra("school_admin_move_to", registrationAccountSchoolAdmin.getMoveTo());

                    if (isMain > 0) {
                        String registrationAccountMainString = gson.toJson(registrationAccountMain);
                        intent.putExtra("registration_account_main", registrationAccountMainString);
                    }
                    intent.putExtra("main_account_valid", registrationAccountMain.getAccountValid());
                    intent.putExtra("main_account_pic", registrationAccountMain.getAccountPic());
                    intent.putExtra("main_move_to", registrationAccountMain.getMoveTo());

                    if (isTrustee > 0) {
                        String registrationAccountTrusteeString = gson.toJson(registrationAccountTrustee);
                        intent.putExtra("registration_account_trustee", registrationAccountTrusteeString);
                    }
                    intent.putExtra("trustee_account_valid", registrationAccountTrustee.getAccountValid());
                    intent.putExtra("trustee_account_pic", registrationAccountTrustee.getAccountPic());
                    intent.putExtra("trustee_move_to", registrationAccountTrustee.getMoveTo());

                    intent.putExtra("guest_account_valid", registrationAccountGuest.getAccountValid());
                    intent.putExtra("guest_account_pic", registrationAccountGuest.getAccountPic());
                    intent.putExtra("guest_user_sub_account_type", registrationAccountGuest.getUserAccountSubType());
                    intent.putExtra("guest_move_to", registrationAccountGuest.getMoveTo());

                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    // REMOVE IF YOU FACE ISSUES
                    view.getContext().startActivity(intent);
                    ((Activity) view.getContext()).finish();
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSchoolTitle() != null && getSchoolTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSchoolTitleAccountSchoolSelectionActivity, getSchoolTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAccountSchoolSelectionListAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewSchoolTitleAccountSchoolSelectionActivity;
        private CardView rootLayout;
        public Context mContext;
        private CircleImageView circleImageViewSchoolPicAccountSchoolSelectionActivity;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout_account_school_selection_activity);

            this.textViewSchoolTitleAccountSchoolSelectionActivity =
                    view.findViewById(R.id.text_view_school_title_account_school_selection_activity);
            this.circleImageViewSchoolPicAccountSchoolSelectionActivity =
                    view.findViewById(R.id.circle_image_view_school_pic_account_school_selection_activity);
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
        return "AccountSchoolSelectionListSimpleItem[" + super.toString() + "]";
    }

}