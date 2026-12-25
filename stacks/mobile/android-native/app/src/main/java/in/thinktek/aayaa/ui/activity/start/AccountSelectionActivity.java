package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.ACCOUNT_UPDATE_FREQUENCY;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_EX_STUDENT;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_GUARDIAN;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_GUEST;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_MAIN;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_PRINCIPAL;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_SCHOOL_ADMIN;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_STAFF;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_STUDENT;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.AYA_UI_DEFAULT_ACCOUNT_PIC_TRUSTEE;
import static in.thinktek.aayaa.tools.AppConstants.CLASS_TEACHER_ID;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GUARDIAN_TRACK_CHILD_LOCATION;
import static in.thinktek.aayaa.tools.AppConstants.IS_CLASS_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_CAN_REVIEW_NEWS;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Calendar;

import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.GalleryAdapter;
import in.thinktek.aayaa.model.Image;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountExStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuardian;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountMain;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountPrincipal;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountSchoolAdmin;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStaff;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountStudent;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTeacher;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountTrustee;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.MainKidsActivity;

public class AccountSelectionActivity extends AppCompatActivity {

    private final String TAG = AccountSelectionActivity.class.getSimpleName();
    private ArrayList<Image> images;
    private ProgressDialog progressDialog;
    private GalleryAdapter galleryAdapter;
    private RecyclerView recyclerView;
    private TextView textViewAppTitle;
    private AppBarLayout appBarLayout;
    private Toolbar toolbar;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;

    String  guestMoveTo, trusteeAccountPic, trusteeMoveTo, mainAccountPic,
            mainMoveTo, guestUserSubAccountType, guestAccountPic, schoolAdminMoveTo, schoolAdminAccountPic, exStudentMoveTo,
            exStudentAccountPic, principalMoveTo, principalAccountPic, staffMoveTo, staffAccountPic, guardianAccountPic,
            guardianMoveTo, teacherMoveTo, teacherAccountPic, studentMoveTo, studentAccountPic;
    Boolean trusteeAccountValid, schoolAdminAccountValid, mainAccountValid, guestAccountValid, exStudentAccountValid,
            principalAccountValid, staffAccountValid, guardianAccountValid, teacherAccountValid, studentAccountValid;

    String registrationAccountStudentString, registrationAccountTeacherString, registrationAccountGuardianString,
            registrationAccountStaffString, registrationAccountPrincipalString, registrationAccountExStudentString,
            registrationAccountSchoolAdminString, registrationAccountMainString, registrationAccountTrusteeString;

    RegistrationAccountStudent registrationAccountStudent;
    RegistrationAccountGuardian registrationAccountGuardian;
    RegistrationAccountTeacher registrationAccountTeacher;
    RegistrationAccountStaff registrationAccountStaff;
    RegistrationAccountPrincipal registrationAccountPrincipal;
    RegistrationAccountExStudent registrationAccountExStudent;
    RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin;
    RegistrationAccountTrustee registrationAccountTrustee;
    RegistrationAccountMain registrationAccountMain;
    
    private boolean switchAccounts = false;

    Window window;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr": {
                setTheme(R.style.FemaleStudentTheme);
            }
            break;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                setTheme(R.style.TeacherTheme);
            }
            break;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB": {
                setTheme(R.style.GuardianTheme);
            }
            break;
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                setTheme(R.style.StaffTheme);
            }
            break;
            case "Principal": {
                setTheme(R.style.PrincipalTheme);
            }
            break;
            case "ExStudentMale": {
                setTheme(R.style.ExStudentMaleTheme);
            }
            break;
            case "ExStudentFemale": {
                setTheme(R.style.ExStudentFemaleTheme);
            }
            break;
            case "SchoolAdmin": {
                setTheme(R.style.SchoolAdmin);

            }
            break;
            case "Guest": {
                setTheme(R.style.GuestTheme);
            }
            break;
            case "Trustee": {
                setTheme(R.style.Trustee);
            }
            break;
            case "Restart":
            case "Main":
            default: {
                setTheme(R.style.MainTheme);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);

        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_account_selection);
        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        window = this.getWindow();

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewAppTitle = findViewById(R.id.text_view_app_title);
        textViewAppTitle.setTypeface(mTypefaceHeading);
        textViewAppTitle.setVisibility(View.VISIBLE);
        textViewAppTitle.setTypeface(mTypefaceHeading);
        textViewAppTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this,
                    R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        recyclerView = findViewById(R.id.recycler_view);

        progressDialog = new ProgressDialog(this);
        images = new ArrayList<>();
        galleryAdapter = new GalleryAdapter(getApplicationContext(), images);

        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(getApplicationContext(), 2);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(galleryAdapter);

        switchAccounts = getIntent().getBooleanExtra("switch_accounts", false);

        fetchAccounts();

        //fetchImages();

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        /// Intialize Firebase
        FirebaseServiceAdapter.subscribeToTopic(this, "test");
        FirebaseServiceAdapter.getLegacyTokenOrNull(this);

        General.registerTokenWithoutSnackBar(this);

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
    }

    private void startIntroAnimation() {

        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewAppTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewAppTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    public void setSnackbar(String message, String type) {
        Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                .setAction("Action", null);
        switch (type) {
            case "alert":
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            default:
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Respond to the action bar's Up/Home button
        if (item.getItemId() == android.R.id.home) {
            Intent intentLogout = new Intent(this, LoginActivity.class);
            Log.d(TAG, "perform logout is true");
            intentLogout.putExtra("logout_is", true);
            // intentLogout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intentLogout);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void fetchAccounts() {
        Log.d(TAG, "reached fetchAccounts");
        Gson gson = new Gson();
        Bundle bundle = getIntent().getExtras();
        String lastLoginType = sharedPreferences.getString("last_login_type", "");

        Log.d(TAG, "switchaCcount is "+switchAccounts);

        if(bundle != null){
            int iterator = 0;
            //Student
            studentAccountValid = bundle.getBoolean("student_account_valid", false);
            studentAccountPic = bundle.getString("student_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_STUDENT);
            studentMoveTo = bundle.getString("student_move_to");

            if (studentAccountValid) {
                registrationAccountStudentString = bundle.getString("registration_account_student");
                registrationAccountStudent = gson.fromJson(registrationAccountStudentString, RegistrationAccountStudent.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountStudent.getUserSubAccountType())) {
                        performClickCode(1);
                    }
                }
            }

            //Teacher
            teacherAccountValid = bundle.getBoolean("teacher_account_valid", false);
            teacherAccountPic = bundle.getString("teacher_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_TEACHER);
            teacherMoveTo = bundle.getString("teacher_move_to");
            if (teacherAccountValid) {
                registrationAccountTeacherString = bundle.getString("registration_account_teacher");
                registrationAccountTeacher = gson.fromJson(registrationAccountTeacherString, RegistrationAccountTeacher.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountTeacher.getUserSubAccountType())) {
                        performClickCode(2);
                    }
                }
            }

            //Guardian
            guardianAccountValid = bundle.getBoolean("guardian_account_valid", false);
            guardianAccountPic = bundle.getString("guardian_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_GUARDIAN);
            guardianMoveTo = bundle.getString("guardian_move_to");
            if (guardianAccountValid) {
                registrationAccountGuardianString = bundle.getString("registration_account_guardian");
                registrationAccountGuardian = gson.fromJson(registrationAccountGuardianString, RegistrationAccountGuardian.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountGuardian.getUserSubAccountType())) {
                        performClickCode(3);
                    }
                }
            }

            //Staff
            staffAccountValid = bundle.getBoolean("staff_account_valid", false);
            staffAccountPic = bundle.getString("staff_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_STAFF);
            staffMoveTo = bundle.getString("staff_move_to");
            if (staffAccountValid) {
                registrationAccountStaffString = bundle.getString("registration_account_staff");
                registrationAccountStaff = gson.fromJson(registrationAccountStaffString, RegistrationAccountStaff.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountStaff.getUserSubAccountType())) {
                        performClickCode(5);
                    }
                }
            }

            //Principal
            principalAccountValid = bundle.getBoolean("principal_account_valid", false);
            principalAccountPic = bundle.getString("principal_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_PRINCIPAL);
            principalMoveTo = bundle.getString("principal_move_to");
            if (principalAccountValid) {
                registrationAccountPrincipalString = bundle.getString("registration_account_principal");
                registrationAccountPrincipal = gson.fromJson(registrationAccountPrincipalString, RegistrationAccountPrincipal.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountPrincipal.getUserSubAccountType())) {
                        performClickCode(6);
                    }
                }
            }

            //ExStudent
            exStudentAccountValid = bundle.getBoolean("ex_student_account_valid", false);
            exStudentAccountPic = bundle.getString("ex_student_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_EX_STUDENT);
            exStudentMoveTo = bundle.getString("ex_student_move_to");
            if (exStudentAccountValid) {
                registrationAccountExStudentString = bundle.getString("registration_account_ex_student");
                registrationAccountExStudent = gson.fromJson(registrationAccountExStudentString, RegistrationAccountExStudent.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountExStudent.getUserSubAccountType())) {
                        performClickCode(4);
                    }
                }
            }

            //SchoolAdmin
            schoolAdminAccountValid = bundle.getBoolean("school_admin_account_valid", false);
            schoolAdminAccountPic = bundle.getString("school_admin_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_SCHOOL_ADMIN);
            schoolAdminMoveTo = bundle.getString("school_admin_move_to");
            if (schoolAdminAccountValid) {
                registrationAccountSchoolAdminString = bundle.getString("registration_account_school_admin");
                registrationAccountSchoolAdmin = gson.fromJson(registrationAccountSchoolAdminString, RegistrationAccountSchoolAdmin.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountSchoolAdmin.getUserSubAccountType())) {
                        performClickCode(7);
                    }
                }
            }

            //Guest
            guestAccountValid = bundle.getBoolean("guest_account_valid", true);
            guestAccountPic = bundle.getString("guest_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_GUEST);
            guestUserSubAccountType = bundle.getString("guest_user_sub_account_type", "Guest");
            guestMoveTo = bundle.getString("guest_move_to");
            iterator++;
            if (!switchAccounts) {
                if (lastLoginType.equalsIgnoreCase(guestUserSubAccountType)) {
                    performClickCode(0);
                }
            }

            //Main
            mainAccountValid = bundle.getBoolean("main_account_valid", false);
            mainAccountPic = bundle.getString("main_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_MAIN);
            mainMoveTo = bundle.getString("main_move_to");
            if (mainAccountValid) {
                registrationAccountMainString = bundle.getString("registration_account_main");
                registrationAccountMain = gson.fromJson(registrationAccountMainString, RegistrationAccountMain.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountMain.getUserSubAccountType())) {
                        performClickCode(9);
                    }
                }
            }

            //Trustee
            trusteeAccountValid = bundle.getBoolean("trustee_account_valid", false);
            trusteeAccountPic = bundle.getString("trustee_account_pic",
                    AYA_UI_DEFAULT_ACCOUNT_PIC_TRUSTEE);
            trusteeMoveTo = bundle.getString("trustee_move_to");
            if (trusteeAccountValid) {
                registrationAccountTrusteeString = bundle.getString("registration_account_trustee");
                registrationAccountTrustee = gson.fromJson(registrationAccountTrusteeString, RegistrationAccountTrustee.class);
                iterator++;
                if (!switchAccounts) {
                    if (lastLoginType.equalsIgnoreCase(registrationAccountTrustee.getUserSubAccountType())) {
                        performClickCode(8);
                    }
                }
            }

            images.clear();
            for (int i = 0; i < 10; i++) {
                Image image = new Image();
                switch (i) {
                    case 0:
                        image.setMedium(guestAccountPic);
                        break;
                    case 1:
                        image.setMedium(studentAccountPic);
                        break;
                    case 2:
                        image.setMedium(teacherAccountPic);
                        break;
                    case 3:
                        image.setMedium(guardianAccountPic);
                        break;
                    case 4:
                        image.setMedium(exStudentAccountPic);
                        break;
                    case 5:
                        image.setMedium(staffAccountPic);
                        break;
                    case 6:
                        image.setMedium(principalAccountPic);
                        break;
                    case 7:
                        image.setMedium(schoolAdminAccountPic);
                        break;
                    case 8:
                        image.setMedium(trusteeAccountPic);
                        break;
                    case 9:
                        image.setMedium(mainAccountPic);
                        break;
                    default:
                        image.setMedium(guestAccountPic);
                        break;
                }
                images.add(image);
            }
            galleryAdapter.notifyDataSetChanged();
            progressDialog.hide();

            recyclerView.addOnItemTouchListener(new GalleryAdapter.RecyclerTouchListener(getApplicationContext(), recyclerView, new GalleryAdapter.ClickListener() {
                @Override
                public void onClick(View view, int position) {
                    performClickCode(position);
                }

                @Override
                public void onLongClick(View view, int position) {

                }
            }));

            if (iterator == 0) {
                /*Since only one account is present*/
                Intent intentAccountLoading;
                long timeRightNow;
                long lastApiCallTime;
                long tempLastApiCallTime;
                String key;

                timeRightNow = Calendar.getInstance().getTimeInMillis();
                key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                        USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                lastApiCallTime = sharedPreferences.getLong(key, 0);
                if (timeRightNow != lastApiCallTime) {
                    tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                } else {
                    tempLastApiCallTime = timeRightNow - 1;
                }

                if (lastApiCallTime == 0) {
                    intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                } else {
                    if (timeRightNow != lastApiCallTime) {
                        if (timeRightNow > tempLastApiCallTime) {
                            intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    } else {
                        /*Cache*/
                        intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                    }
                }

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean("gps_record", false);
                editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                editor.apply();

                USER_SUB_ACCOUNT_TYPE = guestUserSubAccountType;
                startActivity(intentAccountLoading);
                finish();

                    Log.d(TAG, "iterator is "+studentAccountValid);
            }else{
                Log.d(TAG, "iterator is "+ iterator);
                //finish();
            }
        }else{
            Log.d(TAG, "bundle null");
        }

        Log.d(TAG, "reached fetchAccounts end");
    }

    private void performClickCode(int position) {
        Intent intentAccountLoading;
        long timeRightNow;
        long lastApiCallTime;
        long tempLastApiCallTime;
        String key;
        SharedPreferences.Editor editor;
        switch (position) {
            case 0:
                timeRightNow = Calendar.getInstance().getTimeInMillis();
                key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                        USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                lastApiCallTime = sharedPreferences.getLong(key, 0);
                if (timeRightNow != lastApiCallTime) {
                    tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                } else {
                    tempLastApiCallTime = timeRightNow - 1;
                }

                if (lastApiCallTime == 0) {
                    intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                } else {
                    if (timeRightNow != lastApiCallTime) {
                        if (timeRightNow > tempLastApiCallTime) {
                            intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    } else {
                        /*Cache*/
                        intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                    }
                }

                USER_SUB_ACCOUNT_TYPE = guestUserSubAccountType;
                USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);

                editor = sharedPreferences.edit();
                editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                editor.putBoolean("gps_record", false);
                editor.apply();

                startActivity(intentAccountLoading);
                finish();
                break;
            case 1:
                if (studentAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountStudent.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountStudent.getStudentId();
                    int isJunior = registrationAccountStudent.getIsJunior();
                    Log.d(TAG, "isJunior is "+isJunior);

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                if(isJunior > 0){
                                    Log.d(TAG, "MainKidsActivity is "+isJunior);
                                    intentAccountLoading = new Intent(recyclerView.getContext(), MainKidsActivity.class);
                                }else{
                                    Log.d(TAG, "MainActivity is "+isJunior);
                                    intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                                }
                            }
                        } else {
                            /*Cache*/
                            if(isJunior > 0){
                                Log.d(TAG, "MainKidsActivity is "+isJunior);
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainKidsActivity.class);
                            }else{
                                Log.d(TAG, "MainActivity is "+isJunior);
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        }
                    }

                    intentAccountLoading.putExtra("is_junior", isJunior);
                    intentAccountLoading.putExtra("registration_account_student", registrationAccountStudentString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", registrationAccountStudent.isTrackLocation());
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_student", registrationAccountStudentString);
                    editor.apply();

                    if(registrationAccountStudent.getStudentCanReviewNews() > 0){
                        STUDENT_CAN_REVIEW_NEWS = 1;
                    }else{
                        STUDENT_CAN_REVIEW_NEWS = 0;
                    }

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 2:
                if (teacherAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountTeacher.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_NAME = registrationAccountTeacher.getTeacherFirstName() + " " + registrationAccountTeacher.getTeacherLastName();
                    if (registrationAccountTeacher.getTeacherHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountTeacher.getTeacherImageLink();
                    }
                    USER_ACCOUNT_ID = registrationAccountTeacher.getTeacherId();

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_teacher", registrationAccountTeacherString);
                    if (registrationAccountTeacher.getIsClassTeacher() > 0) {
                        IS_CLASS_TEACHER = true;
                        CLASS_TEACHER_ID = registrationAccountTeacher.getClassTeacherId();
                    } else {
                        IS_CLASS_TEACHER = false;
                    }

                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", registrationAccountTeacher.isTrackLocation());
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_teacher", registrationAccountTeacherString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 3:
                if (guardianAccountValid) {
                    if (guardianMoveTo.equalsIgnoreCase("many")) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountStudentSelectionActivity.class);
                        startActivity(intentAccountLoading);
                    } else {
                        USER_SUB_ACCOUNT_TYPE = registrationAccountGuardian.getUserSubAccountType();
                        USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                        USER_ACCOUNT_ID = registrationAccountGuardian.getGuardianId();
                        USER_NAME = registrationAccountGuardian.getGuardianFirstName() + " " + registrationAccountGuardian.getGuardianLastName();
                        if (registrationAccountGuardian.getGuardianHasImage() > 0) {
                            USER_PROFILE_IMAGE = registrationAccountGuardian.getGuardianImageLink();
                        }

                        GUARDIAN_TRACK_CHILD_LOCATION = registrationAccountGuardian.getTrackStudentLocation() > 0;


                        timeRightNow = Calendar.getInstance().getTimeInMillis();
                        key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                                USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                        lastApiCallTime = sharedPreferences.getLong(key, 0);
                        if (timeRightNow != lastApiCallTime) {
                            tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                        } else {
                            tempLastApiCallTime = timeRightNow - 1;
                        }

                        if (lastApiCallTime == 0) {
                            intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                        } else {
                            if (timeRightNow != lastApiCallTime) {
                                if (timeRightNow > tempLastApiCallTime) {
                                    intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                                } else {
                                    /*Cache*/
                                    intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                                }
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        }

                        intentAccountLoading.putExtra("registration_account_guardian", registrationAccountGuardianString);

                        editor = sharedPreferences.edit();
                        editor.putBoolean("gps_record", false);
                        editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                        editor.putString("registration_account_guardian", registrationAccountGuardianString);
                        editor.apply();

                        startActivity(intentAccountLoading);
                    }
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 4:
                if (exStudentAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountExStudent.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountExStudent.getExStudentId();
                    USER_NAME = registrationAccountExStudent.getExStudentFirstName() + " " + registrationAccountExStudent.getExStudentLastName();
                    if (registrationAccountExStudent.getExStudentHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountExStudent.getExStudentImageLink();
                    }

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_ex_student", registrationAccountExStudentString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", false);
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_ex_student", registrationAccountExStudentString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 5:
                if (staffAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountStaff.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountStaff.getStaffId();
                    USER_NAME = registrationAccountStaff.getStaffFirstName() + " " + registrationAccountStaff.getStaffLastName();
                    if (registrationAccountStaff.getStaffHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountStaff.getStaffImageLink();
                    }

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_staff", registrationAccountStaffString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", registrationAccountStaff.isTrackLocation());
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_staff", registrationAccountStaffString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 6:
                if (principalAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountPrincipal.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountPrincipal.getPrincipalId();
                    USER_NAME = registrationAccountPrincipal.getPrincipalFirstName() + " " + registrationAccountPrincipal.getPrincipalLastName();
                    if (registrationAccountPrincipal.getPrincipalHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountPrincipal.getPrincipalImageLink();
                    }

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_principal", registrationAccountPrincipalString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", registrationAccountPrincipal.isTrackLocation());
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_principal", registrationAccountPrincipalString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 7:
                if (schoolAdminAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountSchoolAdmin.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountSchoolAdmin.getSchoolAdminId();
                    USER_NAME = registrationAccountSchoolAdmin.getSchoolAdminFirstName() + " " + registrationAccountSchoolAdmin.getSchoolAdminLastName();
                    if (registrationAccountSchoolAdmin.getSchoolAdminHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountSchoolAdmin.getSchoolAdminImageLink();
                    }

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_school_admin", registrationAccountSchoolAdminString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", false);
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_school_admin", registrationAccountSchoolAdminString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 8:
                if (trusteeAccountValid) {
                    USER_SUB_ACCOUNT_TYPE = registrationAccountTrustee.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountTrustee.getTrusteeId();
                    USER_NAME = registrationAccountTrustee.getTrusteeFirstName() + " " + registrationAccountTrustee.getTrusteeLastName();
                    if (registrationAccountTrustee.getTrusteeHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountTrustee.getTrusteeImageLink();
                    }

                    Log.d(TAG, "USER_SUB_ACCOUNT_TYPE is " + USER_SUB_ACCOUNT_TYPE);

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_trustee", registrationAccountTrusteeString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", false);
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_trustee", registrationAccountTrusteeString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            case 9:
                if (mainAccountValid) {
                    SCHOOL_ID = 2;
                    USER_SUB_ACCOUNT_TYPE = registrationAccountMain.getUserSubAccountType();
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    USER_ACCOUNT_ID = registrationAccountMain.getMainId();
                    USER_NAME = registrationAccountMain.getMainFirstName() + " " + registrationAccountMain.getMainLastName();
                    if (registrationAccountMain.getMainHasImage() > 0) {
                        USER_PROFILE_IMAGE = registrationAccountMain.getMainImageLink();
                    }
                    Log.d(TAG, "USER_SUB_ACCOUNT_TYPE is " + USER_SUB_ACCOUNT_TYPE);

                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    intentAccountLoading.putExtra("registration_account_main", registrationAccountMainString);
                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", false);
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.putString("registration_account_main", registrationAccountMainString);
                    editor.apply();

                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
            default:
                if (guestAccountValid) {
                    timeRightNow = Calendar.getInstance().getTimeInMillis();
                    key = "account_login_time_" + USER_ID + "_" + USER_SUB_ACCOUNT_TYPE;
                    lastApiCallTime = sharedPreferences.getLong(key, 0);
                    if (timeRightNow != lastApiCallTime) {
                        tempLastApiCallTime = lastApiCallTime + ACCOUNT_UPDATE_FREQUENCY;
                    } else {
                        tempLastApiCallTime = timeRightNow - 1;
                    }

                    if (lastApiCallTime == 0) {
                        intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                    } else {
                        if (timeRightNow != lastApiCallTime) {
                            if (timeRightNow > tempLastApiCallTime) {
                                intentAccountLoading = new Intent(recyclerView.getContext(), AccountLoadingActivity.class);
                            } else {
                                /*Cache*/
                                intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                            }
                        } else {
                            /*Cache*/
                            intentAccountLoading = new Intent(recyclerView.getContext(), MainActivity.class);
                        }
                    }

                    editor = sharedPreferences.edit();
                    editor.putBoolean("gps_record", false);
                    editor.putString("last_login_type", USER_SUB_ACCOUNT_TYPE);
                    editor.apply();

                    USER_SUB_ACCOUNT_TYPE = guestUserSubAccountType;
                    USER_ACCOUNT_TYPE = General.getUserAccountTypeFromUserSubAccountType(USER_SUB_ACCOUNT_TYPE);
                    startActivity(intentAccountLoading);
                    finish();
                } else {
                    setSnackbar("You do not have access to this account. Contact care@aya.shamik.app for information.", "alert");
                }
                break;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intentLogout = new Intent(this, LoginActivity.class);
        Log.d(TAG, "perform logout is true");
        intentLogout.putExtra("logout_is", true);
        intentLogout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intentLogout);
        finish();
    }

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
        }
    }
}