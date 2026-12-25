package in.thinktek.aayaa.ui.activity.createEditView.manageUsers;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.TEACHER_CREATE_UPDATE_TEACHER_EMPLOYEE_MEDICAL_INFORMATION;
import static in.thinktek.aayaa.tools.AppConstants.TEACHER_GET_INDIVIDUAL_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerBloodGroupAdapter;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerSexAdapter;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualTeacherModel;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualTeacherObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.CustomTypefaceSpan;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;
import in.thinktek.aayaa.ui.activity.list.EmployeeStudentDocumentsListActivity;
import in.thinktek.aayaa.ui.activity.list.EmployeeSubordinatesListActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.list.finances.SalaryListActivity;
import in.thinktek.aayaa.ui.activity.list.teacher.TeacherClassesListActivity;
import in.thinktek.aayaa.ui.activity.list.teacher.TeacherDivisionSubjectsListActivity;
import in.thinktek.aayaa.ui.activity.list.teacher.TeacherSubjectsListActivity;

public class CreateEditViewManageUsersTeacherActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private static final String TAG = CreateEditViewManageUsersTeacherActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0,canUploadVideos = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true,
    supervisorSelected = false;
    private String type = "create",activityTitle,teacherImageLink = "",teacherFirstName = "",
            teacherMiddleName = "",teacherLastName = "",teacherAbb = "",teacherDateOfBirth = "",
            teacherPhoneNumber = "",teacherEmailAddress = "",teacherLocalAddress = "",teacherJobTitle = "",
            teacherQualification = "",teacherBio = "",teacherEmployedSince = "",teacherDoctorName = "",
            teacherDoctorPhoneNumber = "",teacherAllergies = "",teacherSpecialNeeds = "",teacherEmergencyContactName = "",
            teacherEmergencyContactPhoneNumber = "", employeeRegId = "", shiftStartTime = "",
            shiftEndTime = "", numberOfWorkingHours = "",employeeSex = "",
            teacherBloodGroup = "NA",supervisorUserSubAccountType = "",teacherName = "", skypeId = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",divisionName = "",divisionAbb = "",
            divisionImageLink = "",schoolName = "",schoolAbb = "",schoolImageLink = "",userSubAccountType = "",
            supervisorEmployeeUserAbb = "",supervisorEmployeeUserImageLink = "",
            supervisorEmployeeUserName = "";
    int createdByHasImage = 0,teacherHasImage = 0,teacherReceiveSmsNotification = 0,
            teacherActivateApp = 0,bioIsPublic = 0,teacherMedicalInformationIsUploaded = 0,
            enableAutoAttendance = 0,hasHourlyAttendance = 0,hasPerformanceReviews = 0,
            hasSupervisor = 0,supervisorEmployeeId = 0,teacherId = 0,isClassTeacher = 0,employeeId = 0,
            divisionHasImage = 0,schoolId = 0,schoolHasImage = 0,supervisorEmployeeUserHasImage = 0;

    private static final int REQUEST_SELECT_EMPLOYEE = 721;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    Snackbar snackbar;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    CircleImageView circleImageView;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutFirstName;
    EditText editTextFirstName;
    TextInputLayout textInputLayoutMiddleName;
    EditText editTextMiddleName;
    TextInputLayout textInputLayoutLastName;
    EditText editTextLastName;
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutTeacherDateOfBirth;
    EditText editTextTeacherDateOfBirth;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    TextInputLayout textInputLayoutLocalAddress;
    EditText editTextLocalAddress;
    TextInputLayout textInputLayoutSkypeId;
    EditText editTextSkypeId;

    CardView cardViewProfileSettings;
    CheckBox checkBoxTeacherReceiveSmsNotification;
    CheckBox checkBoxTeacherActivateApp;
    CheckBox checkBoxCanUploadVideos;

    CardView cardViewExtraDetails;
    TextView textViewBio;
    LinearLayout linearLayoutExtraDetails;
    CheckBox checkBoxIsPublic;
    LinearLayout linearLayoutJobDetails;
    TextInputLayout textInputLayoutJobTitle;
    EditText editTextJobTitle;
    TextInputLayout textInputLayoutQualification;
    EditText editTextQualification;
    TextInputLayout textInputLayoutBio;
    EditText editTextBio;
    TextInputLayout textInputLayoutEmployedSince;
    EditText editTextEmployedSince;

    CardView cardViewMedicalInformation;
    LinearLayout linearLayoutMainMedicalInformation;
    CheckBox checkBoxMedicalInformationIsUploaded;
    LinearLayout linearLayoutMedicalInformation;
    TextView textViewBloodGroupTag;
    Spinner spinnerBloodGroup;
    CustomSpinnerBloodGroupAdapter customSpinnerBloodGroupAdapter;
    TextInputLayout textInputLayoutDoctorName;
    EditText editTextDoctorName;
    TextInputLayout textInputLayoutDoctorPhoneNumber;
    EditText editTextDoctorPhoneNumber;
    TextInputLayout textInputLayoutAllergies;
    EditText editTextAllergies;
    TextInputLayout textInputLayoutSpecialNeeds;
    EditText editTextSpecialNeeds;
    TextInputLayout textInputLayoutEmergencyContactName;
    EditText editTextEmergencyContactName;
    TextInputLayout textInputLayoutEmergencyContactPhoneNumber;
    EditText editTextEmergencyContactPhoneNumber;

    CardView cardViewEmployeeDetails;
    TextView textViewEmployeeSexTag;
    Spinner spinnerEmployeeSex;
    CustomSpinnerSexAdapter customSpinnerEmployeeSexAdapter;
    TextInputLayout textInputLayoutEmployeeRegId;
    EditText editTextEmployeeRegId;
    TextView textViewWorkingHoursTitle;
    LinearLayout linearLayoutWorkingHours;
    TextInputLayout textInputLayoutShiftStartingTime;
    EditText editTextShiftStartingTime;
    TextInputLayout textInputLayoutShiftEndingTime;
    EditText editTextShiftEndingTime;
    TextInputLayout textInputLayoutNumberOfWorkingHours;
    EditText editTextNumberOfWorkingHours;
    CheckBox checkBoxEnableAutoAttendance;
    CheckBox checkBoxHasHourlyAttendance;
    CheckBox checkBoxHasPerformanceReviews;

    CardView cardViewSupervisor;
    CheckBox checkBoxHasSupervisor;
    LinearLayout linearLayoutMainHasSupervisor;
    TextView textViewSupervisorTag;
    LinearLayout linearLayoutMainSupervisor;
    RelativeLayout relativeLayoutImageMainSupervisor;
    RelativeLayout relativeLayoutOuterCircleImageViewSupervisor;
    CircleImageView circleImageViewPicSupervisor;
    RelativeLayout relativeLayoutInnerTextViewSupervisor;
    TextView textViewAbbSupervisor;
    TextView textViewSupervisorTitle;
    Button buttonSelectSupervisor;

    private int levelEmployeeSex[] = {0, 1};
    private int levelBloodGroup[] = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    private NavigationView navigationViewSideMenu;
    private DrawerLayout drawerLayout;
    private MenuItem rightDrawerMenuItem;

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
            case "Main": {
                setTheme(R.style.MainTheme);
            }
            break;
            case "Trustee": {
                setTheme(R.style.Trustee);
            }
            break;
            case "Restart": {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_manage_users_teacher);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        drawerLayout = findViewById(R.id.drawer_layout);
        drawerLayout.setStatusBarBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewImage = findViewById(R.id.card_view_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutFirstName = findViewById(R.id.text_input_layout_first_name);
        editTextFirstName = findViewById(R.id.edit_text_first_name);
        textInputLayoutMiddleName = findViewById(R.id.text_input_layout_middle_name);
        editTextMiddleName = findViewById(R.id.edit_text_middle_name);
        textInputLayoutLastName = findViewById(R.id.text_input_layout_last_name);
        editTextLastName = findViewById(R.id.edit_text_last_name);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutTeacherDateOfBirth = findViewById(R.id.text_input_layout_teacher_date_of_birth);
        editTextTeacherDateOfBirth = findViewById(R.id.edit_text_teacher_date_of_birth);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        textInputLayoutLocalAddress = findViewById(R.id.text_input_layout_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);

        cardViewProfileSettings = findViewById(R.id.card_view_profile_settings);
        checkBoxTeacherReceiveSmsNotification = findViewById(R.id.check_box_teacher_receive_sms_notification);
        checkBoxTeacherActivateApp = findViewById(R.id.check_box_teacher_activate_app);
        checkBoxCanUploadVideos = findViewById(R.id.check_box_can_upload_videos);

        cardViewExtraDetails = findViewById(R.id.card_view_extra_details);
        textViewBio = findViewById(R.id.text_view_bio);
        linearLayoutExtraDetails = findViewById(R.id.linear_layout_extra_details);
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);
        linearLayoutJobDetails = findViewById(R.id.linear_layout_job_details);
        textInputLayoutJobTitle = findViewById(R.id.text_input_layout_job_title);
        editTextJobTitle = findViewById(R.id.edit_text_job_title);
        textInputLayoutQualification = findViewById(R.id.text_input_layout_qualification);
        editTextQualification = findViewById(R.id.edit_text_qualification);
        textInputLayoutBio = findViewById(R.id.text_input_layout_bio);
        editTextBio = findViewById(R.id.edit_text_bio);
        textInputLayoutEmployedSince = findViewById(R.id.text_input_layout_employed_since);
        editTextEmployedSince = findViewById(R.id.edit_text_employed_since);

        cardViewMedicalInformation = findViewById(R.id.card_view_medical_information);
        linearLayoutMainMedicalInformation = null;
        checkBoxMedicalInformationIsUploaded = findViewById(R.id.check_box_medical_information_is_uploaded);
        linearLayoutMedicalInformation = findViewById(R.id.linear_layout_medical_information);
        textViewBloodGroupTag = findViewById(R.id.text_view_blood_group_tag);
        spinnerBloodGroup = findViewById(R.id.spinner_blood_group);
        customSpinnerBloodGroupAdapter = new CustomSpinnerBloodGroupAdapter(this, levelBloodGroup);
        spinnerBloodGroup.setAdapter(customSpinnerBloodGroupAdapter);
        textInputLayoutDoctorName = findViewById(R.id.text_input_layout_doctor_name);
        editTextDoctorName = findViewById(R.id.edit_text_doctor_name);
        textInputLayoutDoctorPhoneNumber = findViewById(R.id.text_input_layout_doctor_phone_number);
        editTextDoctorPhoneNumber = findViewById(R.id.edit_text_doctor_phone_number);
        textInputLayoutAllergies = findViewById(R.id.text_input_layout_allergies);
        editTextAllergies = findViewById(R.id.edit_text_allergies);
        textInputLayoutSpecialNeeds = findViewById(R.id.text_input_layout_special_needs);
        editTextSpecialNeeds = findViewById(R.id.edit_text_special_needs);
        textInputLayoutEmergencyContactName = findViewById(R.id.text_input_layout_emergency_contact_name);
        editTextEmergencyContactName = findViewById(R.id.edit_text_emergency_contact_name);
        textInputLayoutEmergencyContactPhoneNumber = findViewById(R.id.text_input_layout_emergency_contact_phone_number);
        editTextEmergencyContactPhoneNumber = findViewById(R.id.edit_text_emergency_contact_phone_number);

        cardViewEmployeeDetails = findViewById(R.id.card_view_employee_details);
        textViewEmployeeSexTag = findViewById(R.id.text_view_employee_sex_tag);
        spinnerEmployeeSex = findViewById(R.id.spinner_employee_sex);
        customSpinnerEmployeeSexAdapter = new CustomSpinnerSexAdapter(this, levelEmployeeSex);
        spinnerEmployeeSex.setAdapter(customSpinnerEmployeeSexAdapter);
        textInputLayoutEmployeeRegId = findViewById(R.id.text_input_layout_employee_reg_id);
        editTextEmployeeRegId = findViewById(R.id.edit_text_employee_reg_id);
        textViewWorkingHoursTitle = findViewById(R.id.text_view_working_hours_title);
        linearLayoutWorkingHours = findViewById(R.id.linear_layout_working_hours);
        textInputLayoutShiftStartingTime = findViewById(R.id.text_input_layout_shift_starting_time);
        editTextShiftStartingTime = findViewById(R.id.edit_text_shift_starting_time);
        textInputLayoutShiftEndingTime = findViewById(R.id.text_input_layout_shift_ending_time);
        editTextShiftEndingTime = findViewById(R.id.edit_text_shift_ending_time);
        textInputLayoutNumberOfWorkingHours = findViewById(R.id.text_input_layout_number_of_working_hours);
        editTextNumberOfWorkingHours = findViewById(R.id.edit_text_number_of_hours);
        checkBoxEnableAutoAttendance = findViewById(R.id.check_box_enable_auto_attendance);
        checkBoxHasHourlyAttendance = findViewById(R.id.check_box_has_hourly_attendance);
        checkBoxHasPerformanceReviews = findViewById(R.id.check_box_has_performance_reviews);

        cardViewSupervisor = findViewById(R.id.card_view_supervisor);
        checkBoxHasSupervisor = findViewById(R.id.check_box_has_supervisor);
        linearLayoutMainHasSupervisor = findViewById(R.id.linear_layout_has_supervisor);
        textViewSupervisorTag = findViewById(R.id.text_view_supervisor_tag);
        linearLayoutMainSupervisor = findViewById(R.id.linear_layout_main_supervisor);
        relativeLayoutImageMainSupervisor = findViewById(R.id.relative_layout_image_main_supervisor);
        relativeLayoutOuterCircleImageViewSupervisor = findViewById(R.id.relative_layout_outer_circle_image_view_supervisor);
        circleImageViewPicSupervisor = findViewById(R.id.circle_image_view_pic_supervisor);
        relativeLayoutInnerTextViewSupervisor = findViewById(R.id.relative_layout_inner_text_view_supervisor);
        textViewAbbSupervisor = findViewById(R.id.text_view_abb_supervisor);
        textViewSupervisorTitle = findViewById(R.id.text_view_supervisor_title);
        buttonSelectSupervisor = findViewById(R.id.button_select_supervisor);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreateBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);

        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);

        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        navigationViewSideMenu = findViewById(R.id.nav_view_right);

        initializeDrawer();

        initializeNavigationSideMenu();

        navigationViewSideMenu.setNavigationItemSelectedListener(this);
        ActionBarDrawerToggle actionBarDrawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close) {
            @Override
            public void onDrawerClosed(View drawerView) {
                // Code here will be triggered once the drawer closes as we dont want anything to happen so we leave this blank
                Log.d(TAG, "Drawer Closed");
                super.onDrawerClosed(drawerView);
            }

            @Override
            public void onDrawerOpened(View drawerView) {
                // Code here will be triggered once the drawer open as we dont want anything to happen so we leave this blank
                Log.d(TAG, "Drawer Opened");
                super.onDrawerOpened(drawerView);
            }
        };

        //Setting the actionbarToggle to drawer layout
        drawerLayout.addDrawerListener(actionBarDrawerToggle);
        //calling sync state is necessary or else your hamburger icon wont show up
        actionBarDrawerToggle.syncState();
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED, findViewById(R.id.nav_view_right));
        
        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if(type.equalsIgnoreCase("create")){
            changesMade = true;
            canEdit = true;
            activityTitle = "Create a teacher";
        }else{
            teacherName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ teacherName;
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (teacherHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                    teacherHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    teacherHasImage = 0;
                }
            }
        });

        circleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });

        
        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutFirstName.setCounterEnabled(true);
        textInputLayoutFirstName.setErrorEnabled(true);
        textInputLayoutFirstName.setCounterMaxLength(150);
        textInputLayoutFirstName.setTypeface(mTypefaceHeading);

        editTextFirstName.setTypeface(mTypefaceSubHeading);
        editTextFirstName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFirstName.setHint("");
            editTextFirstName.setHint("First name");
            editTextFirstName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFirstName.setHint("");
            textInputLayoutFirstName.setHint("First name");
        }

        textInputLayoutMiddleName.setCounterEnabled(true);
        textInputLayoutMiddleName.setErrorEnabled(true);
        textInputLayoutMiddleName.setCounterMaxLength(150);
        textInputLayoutMiddleName.setTypeface(mTypefaceHeading);

        editTextMiddleName.setTypeface(mTypefaceSubHeading);
        editTextMiddleName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMiddleName.setHint("");
            editTextMiddleName.setHint("Middle name");
            editTextMiddleName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMiddleName.setHint("");
            textInputLayoutMiddleName.setHint("Middle name");
        }

        textInputLayoutLastName.setCounterEnabled(true);
        textInputLayoutLastName.setErrorEnabled(true);
        textInputLayoutLastName.setCounterMaxLength(150);
        textInputLayoutLastName.setTypeface(mTypefaceHeading);

        editTextLastName.setTypeface(mTypefaceSubHeading);
        editTextLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLastName.setHint("");
            editTextLastName.setHint("Last name");
            editTextLastName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLastName.setHint("");
            textInputLayoutLastName.setHint("Last name");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Teacher abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Teacher abbreviation");
        }

        textInputLayoutTeacherDateOfBirth.setCounterEnabled(true);
        textInputLayoutTeacherDateOfBirth.setErrorEnabled(true);
        textInputLayoutTeacherDateOfBirth.setCounterMaxLength(10);
        textInputLayoutTeacherDateOfBirth.setTypeface(mTypefaceHeading);

        editTextTeacherDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextTeacherDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTeacherDateOfBirth.setHint("");
            editTextTeacherDateOfBirth.setHint("Teacher date of birth");
            editTextTeacherDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTeacherDateOfBirth.setHint("");
            textInputLayoutTeacherDateOfBirth.setHint("Teacher date of birth");
        }
        
        editTextTeacherDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 1988;


                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextTeacherDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutPhoneNumber.setCounterEnabled(true);
        textInputLayoutPhoneNumber.setErrorEnabled(true);
        textInputLayoutPhoneNumber.setCounterMaxLength(20);
        textInputLayoutPhoneNumber.setTypeface(mTypefaceHeading);

        editTextPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPhoneNumber.setHint("");
            editTextPhoneNumber.setHint("Phone number");
            editTextPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPhoneNumber.setHint("");
            textInputLayoutPhoneNumber.setHint("Phone number");
        }

        textInputLayoutEmailAddress.setCounterEnabled(true);
        textInputLayoutEmailAddress.setErrorEnabled(true);
        textInputLayoutEmailAddress.setCounterMaxLength(150);
        textInputLayoutEmailAddress.setTypeface(mTypefaceHeading);

        editTextEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmailAddress.setHint("");
            editTextEmailAddress.setHint("Email address");
            editTextEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmailAddress.setHint("");
            textInputLayoutEmailAddress.setHint("Email address");
        }

        textInputLayoutLocalAddress.setCounterEnabled(true);
        textInputLayoutLocalAddress.setErrorEnabled(true);
        textInputLayoutLocalAddress.setCounterMaxLength(500);
        textInputLayoutLocalAddress.setTypeface(mTypefaceHeading);

        editTextLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextLocalAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocalAddress.setHint("");
            editTextLocalAddress.setHint("Local address");
            editTextLocalAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocalAddress.setHint("");
            textInputLayoutLocalAddress.setHint("Local address");
        }

        textInputLayoutSkypeId.setCounterEnabled(true);
        textInputLayoutSkypeId.setErrorEnabled(true);
        textInputLayoutSkypeId.setCounterMaxLength(250);
        textInputLayoutSkypeId.setTypeface(mTypefaceHeading);

        editTextSkypeId.setTypeface(mTypefaceSubHeading);
        editTextSkypeId.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSkypeId.setHint("");
            editTextSkypeId.setHint("Skype id");
            editTextSkypeId.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSkypeId.setHint("");
            textInputLayoutSkypeId.setHint("Skype id");
        }

        cardViewProfileSettings.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxTeacherReceiveSmsNotification.setText("Teacher can receive sms notifications");
        checkBoxTeacherReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxTeacherReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxTeacherReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    teacherReceiveSmsNotification = 1;
                } else {
                    teacherReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxTeacherActivateApp.setText("Activate app for teacher");
        checkBoxTeacherActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxTeacherActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxTeacherActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    teacherActivateApp = 1;
                } else {
                    teacherActivateApp = 0;
                }
            }
        });

        checkBoxCanUploadVideos.setText("Teacher can upload videos");
        checkBoxCanUploadVideos.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxCanUploadVideos.setTypeface(mTypefaceSubHeading);
        checkBoxCanUploadVideos.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    canUploadVideos = 1;
                } else {
                    canUploadVideos = 0;
                }
            }
        });
        
        
        cardViewExtraDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewBio.setText("Bio");
        textViewBio.setTypeface(mTypefaceHeading);
        textViewBio.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));

        checkBoxIsPublic.setText("Bio is public");
        checkBoxIsPublic.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPublic.setTypeface(mTypefaceSubHeading);
        checkBoxIsPublic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    bioIsPublic = 1;
                } else {
                    bioIsPublic = 0;
                }
            }
        });

        textInputLayoutJobTitle.setCounterEnabled(true);
        textInputLayoutJobTitle.setErrorEnabled(true);
        textInputLayoutJobTitle.setCounterMaxLength(150);
        textInputLayoutJobTitle.setTypeface(mTypefaceHeading);

        editTextJobTitle.setTypeface(mTypefaceSubHeading);
        editTextJobTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutJobTitle.setHint("");
            editTextJobTitle.setHint("Job title");
            editTextJobTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextJobTitle.setHint("");
            textInputLayoutJobTitle.setHint("Job title");
        }

        textInputLayoutQualification.setCounterEnabled(true);
        textInputLayoutQualification.setErrorEnabled(true);
        textInputLayoutQualification.setCounterMaxLength(500);
        textInputLayoutQualification.setTypeface(mTypefaceHeading);

        editTextQualification.setTypeface(mTypefaceSubHeading);
        editTextQualification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutQualification.setHint("");
            editTextQualification.setHint("Qualification");
            editTextQualification.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextQualification.setHint("");
            textInputLayoutQualification.setHint("Qualification");
        }

        textInputLayoutBio.setCounterEnabled(true);
        textInputLayoutBio.setErrorEnabled(true);
        textInputLayoutBio.setCounterMaxLength(500);
        textInputLayoutBio.setTypeface(mTypefaceHeading);

        editTextBio.setTypeface(mTypefaceSubHeading);
        editTextBio.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutBio.setHint("");
            editTextBio.setHint("Bio");
            editTextBio.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextBio.setHint("");
            textInputLayoutBio.setHint("Bio");
        }

        textInputLayoutEmployedSince.setCounterEnabled(true);
        textInputLayoutEmployedSince.setErrorEnabled(true);
        textInputLayoutEmployedSince.setCounterMaxLength(10);
        textInputLayoutEmployedSince.setTypeface(mTypefaceHeading);
        
        editTextEmployedSince.setTypeface(mTypefaceSubHeading);
        editTextEmployedSince.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmployedSince.setHint("");
            editTextEmployedSince.setHint("Employed since");
            editTextEmployedSince.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmployedSince.setHint("");
            textInputLayoutEmployedSince.setHint("Employed since");
        }
        
        editTextEmployedSince.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 2010;

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextEmployedSince.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });


        cardViewMedicalInformation.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxMedicalInformationIsUploaded.setText("Teacher medical information is uploaded");
        checkBoxMedicalInformationIsUploaded.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxMedicalInformationIsUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxMedicalInformationIsUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    teacherMedicalInformationIsUploaded = 1;
                    AnimationHelper.expand(linearLayoutMedicalInformation);
                } else {
                    teacherMedicalInformationIsUploaded = 0;
                    AnimationHelper.collapse(linearLayoutMedicalInformation);
                }
            }
        });

        textViewBloodGroupTag.setText("Blood group");
        textViewBloodGroupTag.setTypeface(mTypefaceSubHeading);
        textViewBloodGroupTag.setTextColor(ContextCompat.getColor(textViewBloodGroupTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutDoctorName.setCounterEnabled(true);
        textInputLayoutDoctorName.setErrorEnabled(true);
        textInputLayoutDoctorName.setCounterMaxLength(150);
        textInputLayoutDoctorName.setTypeface(mTypefaceHeading);

        editTextDoctorName.setTypeface(mTypefaceSubHeading);
        editTextDoctorName.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorName.setHint("");
            editTextDoctorName.setHint("School doctor name");
            editTextDoctorName.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDoctorName.setHint("");
            textInputLayoutDoctorName.setHint("School doctor name");
        }

        textInputLayoutDoctorPhoneNumber.setCounterEnabled(true);
        textInputLayoutDoctorPhoneNumber.setErrorEnabled(true);
        textInputLayoutDoctorPhoneNumber.setCounterMaxLength(20);
        textInputLayoutDoctorPhoneNumber.setTypeface(mTypefaceHeading);

        editTextDoctorPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextDoctorPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorPhoneNumber.setHint("");
            editTextDoctorPhoneNumber.setHint("School doctor phone number");
            editTextDoctorPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDoctorPhoneNumber.setHint("");
            textInputLayoutDoctorPhoneNumber.setHint("School doctor phone number");
        }

        textInputLayoutAllergies.setCounterEnabled(true);
        textInputLayoutAllergies.setErrorEnabled(true);
        textInputLayoutAllergies.setCounterMaxLength(500);
        textInputLayoutAllergies.setTypeface(mTypefaceHeading);

        editTextAllergies.setTypeface(mTypefaceSubHeading);
        editTextAllergies.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAllergies.setHint("");
            editTextAllergies.setHint("Allergies");
            editTextAllergies.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAllergies.setHint("");
            textInputLayoutAllergies.setHint("Allergies");
        }

        textInputLayoutSpecialNeeds.setCounterEnabled(true);
        textInputLayoutSpecialNeeds.setErrorEnabled(true);
        textInputLayoutSpecialNeeds.setCounterMaxLength(500);
        textInputLayoutSpecialNeeds.setTypeface(mTypefaceHeading);

        editTextSpecialNeeds.setTypeface(mTypefaceSubHeading);
        editTextSpecialNeeds.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSpecialNeeds.setHint("");
            editTextSpecialNeeds.setHint("Special needs");
            editTextSpecialNeeds.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSpecialNeeds.setHint("");
            textInputLayoutSpecialNeeds.setHint("Special needs");
        }

        textInputLayoutEmergencyContactName.setCounterEnabled(true);
        textInputLayoutEmergencyContactName.setErrorEnabled(true);
        textInputLayoutEmergencyContactName.setCounterMaxLength(150);
        textInputLayoutEmergencyContactName.setTypeface(mTypefaceHeading);

        editTextEmergencyContactName.setTypeface(mTypefaceSubHeading);
        editTextEmergencyContactName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmergencyContactName.setHint("");
            editTextEmergencyContactName.setHint("Emergency contact name");
            editTextEmergencyContactName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmergencyContactName.setHint("");
            textInputLayoutEmergencyContactName.setHint("Emergency contact name");
        }

        textInputLayoutEmergencyContactPhoneNumber.setCounterEnabled(true);
        textInputLayoutEmergencyContactPhoneNumber.setErrorEnabled(true);
        textInputLayoutEmergencyContactPhoneNumber.setCounterMaxLength(20);
        textInputLayoutEmergencyContactPhoneNumber.setTypeface(mTypefaceHeading);

        editTextEmergencyContactPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextEmergencyContactPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmergencyContactPhoneNumber.setHint("");
            editTextEmergencyContactPhoneNumber.setHint("Emergency contact phone number");
            editTextEmergencyContactPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmergencyContactPhoneNumber.setHint("");
            textInputLayoutEmergencyContactPhoneNumber.setHint("Emergency contact phone number");
        }


        cardViewEmployeeDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewEmployeeSexTag.setText("Employee sex");
        textViewEmployeeSexTag.setTypeface(mTypefaceSubHeading);
        textViewEmployeeSexTag.setTextColor(ContextCompat.getColor(textViewEmployeeSexTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutEmployeeRegId.setCounterEnabled(true);
        textInputLayoutEmployeeRegId.setErrorEnabled(true);
        textInputLayoutEmployeeRegId.setCounterMaxLength(150);
        textInputLayoutEmployeeRegId.setTypeface(mTypefaceHeading);

        editTextEmployeeRegId.setTypeface(mTypefaceSubHeading);
        editTextEmployeeRegId.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmployeeRegId.setHint("");
            editTextEmployeeRegId.setHint("Employee registration id");
            editTextEmployeeRegId.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmployeeRegId.setHint("");
            textInputLayoutEmployeeRegId.setHint("Employee registration id");
        }

        textViewWorkingHoursTitle.setText("Working hours");
        textViewWorkingHoursTitle.setTypeface(mTypefaceSubHeading);
        textViewWorkingHoursTitle.setTextColor(ContextCompat.getColor(textViewWorkingHoursTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutShiftStartingTime.setCounterEnabled(true);
        textInputLayoutShiftStartingTime.setErrorEnabled(true);
        textInputLayoutShiftStartingTime.setTypeface(mTypefaceHeading);

        editTextShiftStartingTime.setTypeface(mTypefaceSubHeading);
        editTextShiftStartingTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutShiftStartingTime.setHint("");
            editTextShiftStartingTime.setHint("Start time");
            editTextShiftStartingTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextShiftStartingTime.setHint("");
            textInputLayoutShiftStartingTime.setHint("Start time");
        }

        editTextShiftStartingTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                int mHour = c.get(Calendar.HOUR_OF_DAY);
                int mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextShiftStartingTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextShiftStartingTime.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutShiftEndingTime.setCounterEnabled(true);
        textInputLayoutShiftEndingTime.setErrorEnabled(true);
        textInputLayoutShiftEndingTime.setTypeface(mTypefaceHeading);

        editTextShiftEndingTime.setTypeface(mTypefaceSubHeading);
        editTextShiftEndingTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutShiftEndingTime.setHint("");
            editTextShiftEndingTime.setHint("End time");
            editTextShiftEndingTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextShiftEndingTime.setHint("");
            textInputLayoutShiftEndingTime.setHint("End time");
        }

        editTextShiftEndingTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                int mHour = c.get(Calendar.HOUR_OF_DAY);
                int mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextShiftEndingTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextShiftEndingTime.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutNumberOfWorkingHours.setCounterEnabled(true);
        textInputLayoutNumberOfWorkingHours.setErrorEnabled(true);
        textInputLayoutNumberOfWorkingHours.setCounterMaxLength(2);
        textInputLayoutNumberOfWorkingHours.setTypeface(mTypefaceHeading);

        editTextNumberOfWorkingHours.setTypeface(mTypefaceSubHeading);
        editTextNumberOfWorkingHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfWorkingHours.setHint("");
            editTextNumberOfWorkingHours.setHint("Total number of working hours");
            editTextNumberOfWorkingHours.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfWorkingHours.setHint("");
            textInputLayoutNumberOfWorkingHours.setHint("Total number of working hours");
        }

        checkBoxEnableAutoAttendance.setText("Enable auto attendance");
        checkBoxEnableAutoAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxEnableAutoAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxEnableAutoAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    enableAutoAttendance = 1;
                } else {
                    enableAutoAttendance = 0;
                }
            }
        });

        checkBoxHasHourlyAttendance.setText("Has hourly attendance");
        checkBoxHasHourlyAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasHourlyAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxHasHourlyAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasHourlyAttendance = 1;
                } else {
                    hasHourlyAttendance = 0;
                }
            }
        });

        checkBoxHasPerformanceReviews.setText("Has performance reviews");
        checkBoxHasPerformanceReviews.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasPerformanceReviews.setTypeface(mTypefaceSubHeading);
        checkBoxHasPerformanceReviews.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasPerformanceReviews = 1;
                } else {
                    hasPerformanceReviews = 0;
                }
            }
        });


        cardViewSupervisor.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSupervisorTag.setText("Supervisor - ");
        textViewSupervisorTag.setTypeface(mTypefaceSubHeading);
        textViewSupervisorTag.setTextColor(ContextCompat.getColor(textViewSupervisorTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSupervisorTitle.setTypeface(mTypefaceHeading);
        textViewSupervisorTitle.setTextColor(ContextCompat.getColor(textViewSupervisorTitle.getContext(), ColorProvider.ColorPrimary(supervisorUserSubAccountType)));
        checkBoxHasSupervisor.setText("Has supervisor");
        checkBoxHasSupervisor.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasSupervisor.setTypeface(mTypefaceSubHeading);
        checkBoxHasSupervisor.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasSupervisor = 1;
                    AnimationHelper.expand(linearLayoutMainHasSupervisor);
                    buttonSelectSupervisor.setVisibility(VISIBLE);
                } else {
                    hasSupervisor = 0;
                    AnimationHelper.collapse(linearLayoutMainHasSupervisor);
                    buttonSelectSupervisor.setVisibility(GONE);
                }
            }
        });
        buttonSelectSupervisor.setTypeface(mTypefaceHeading);
        buttonSelectSupervisor.setBackgroundColor(ContextCompat.getColor(buttonSelectSupervisor.getContext(), R.color.ColorButtonSelect));
        buttonSelectSupervisor.setTextColor(ContextCompat.getColor(buttonSelectSupervisor.getContext(), R.color.ColorWhite));
        buttonSelectSupervisor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select supervisor");
                intent.putExtra("select","employee");
                intent.putExtra("type","supervisor_for_teacher");
                intent.putExtra("id",teacherId);
                startActivityForResult(intent, REQUEST_SELECT_EMPLOYEE);
            }
        });


        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (type.equalsIgnoreCase("create") || type.equalsIgnoreCase("update") || type.equalsIgnoreCase("edit")) {
                    if (changesMade) {
                        if (editTextFirstName.getText().length() > 150) {
                            setSnackbar("First name has to be less than 150 characters", "alert");
                        } else if (editTextFirstName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("First name cannot be blank ", "alert");
                        } else if (editTextMiddleName.getText().length() > 150) {
                            setSnackbar("Middle name cannot be more than 150 characters", "alert");
                        } else if (editTextMiddleName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Middle name cannot be blank ", "alert");
                        } else if (editTextLastName.getText().length() > 150) {
                            setSnackbar("Last name cannot be more than 150 characters", "alert");
                        } else if (editTextLastName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Last name cannot be blank", "alert");
                        } else if (editTextAbb.getText().length() > 3) {
                            setSnackbar("Abbreviation cannot be more than 3 characters", "alert");
                        } else if (editTextAbb.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Abbreviation cannot be blank", "alert");
                        } else if (editTextTeacherDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Teacher date of birth cannot be blank", "alert");
                        } else if (editTextPhoneNumber.getText().length() > 20) {
                            setSnackbar("Phone numbers cannot be more than 20 characters", "alert");
                        } else if (editTextPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Phone numbers cannot be blank", "alert");
                        } else if (editTextEmailAddress.getText().length() > 150) {
                            setSnackbar("Email addresses cannot be more than 150 characters", "alert");
                        } else if (editTextEmailAddress.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Email addresses cannot be blank", "alert");
                        } else if (!General.isEmailValid(editTextEmailAddress.getText().toString())) {
                            setSnackbar("Please enter a valid email address", "alert");
                        } else if (editTextLocalAddress.getText().length() > 500) {
                            setSnackbar("Local addresses cannot be more than 500 characters", "alert");
                        } else if (editTextSkypeId.getText().length() > 250) {
                            setSnackbar("Skype id cannot be more than 250 characters", "alert");
                        } else if (teacherHasImage > 0 && teacherImageLink.equalsIgnoreCase("")) {
                            setSnackbar("Please select an image for the teacher", "alert");
                        } else if (checkBoxHasSupervisor.isChecked() && supervisorEmployeeId == 0) {
                            setSnackbar("Please select a supervisor", "alert");
                        } else if (checkBoxHasSupervisor.isChecked() && !supervisorSelected) {
                            setSnackbar("Please select a supervisor", "alert");
                        } else if (bioIsPublic > 0 &&  editTextJobTitle.getText().length() > 150) {
                            setSnackbar("Job title cannot be more than 150 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextJobTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Job title cannot be blank ", "alert");
                        } else if (bioIsPublic > 0 && editTextQualification.getText().length() > 500) {
                            setSnackbar("Qualification cannot be more than 500 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextQualification.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Qualification cannot be blank ", "alert");
                        } else if (bioIsPublic > 0 && editTextBio.getText().length() > 500) {
                            setSnackbar("Bio cannot be more than 500 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextBio.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Bio cannot be blank ", "alert");
                        } else if (bioIsPublic > 0 && editTextEmployedSince.getText().length() > 20) {
                            setSnackbar("Employment date cannot be more than 20 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextEmployedSince.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employment date cannot be blank ", "alert");
                        } else if (editTextEmployeeRegId.getText().length() > 150) {
                            setSnackbar("Employee registration id cannot be more than 150 characters", "alert");
                        } else if (editTextEmployeeRegId.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee registration id cannot be blank ", "alert");
                        } else if (editTextShiftStartingTime.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee shift starting time cannot be blank ", "alert");
                        } else if (editTextShiftEndingTime.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee shift ending cannot be blank ", "alert");
                        } else if (editTextNumberOfWorkingHours.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee number of hours cannot be blank ", "alert");
                        }else{
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewManageUsersTeacherActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                if(type.equalsIgnoreCase("create")){
                                    progressDialog.setTitle("Creating new teacher");
                                }else{
                                    progressDialog.setTitle("Updating teacher");
                                }
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                teacherFirstName = editTextFirstName.getText().toString();
                                teacherMiddleName = editTextMiddleName.getText().toString();
                                teacherLastName = editTextLastName.getText().toString();
                                teacherAbb = editTextAbb.getText().toString();
                                teacherDateOfBirth = editTextTeacherDateOfBirth.getText().toString();
                                teacherPhoneNumber = editTextPhoneNumber.getText().toString();
                                teacherEmailAddress = editTextEmailAddress.getText().toString();
                                teacherLocalAddress = editTextLocalAddress.getText().toString();
                                skypeId = editTextSkypeId.getText().toString();

                                teacherJobTitle = editTextJobTitle.getText().toString();
                                teacherQualification = editTextQualification.getText().toString();
                                teacherBio = editTextBio.getText().toString();
                                teacherEmployedSince= editTextEmployedSince.getText().toString();

                                teacherDoctorName = editTextDoctorName.getText().toString();
                                teacherDoctorPhoneNumber = editTextDoctorPhoneNumber.getText().toString();
                                teacherAllergies = editTextAllergies.getText().toString();
                                teacherSpecialNeeds = editTextSpecialNeeds.getText().toString();
                                teacherEmergencyContactName = editTextEmergencyContactName.getText().toString();
                                teacherEmergencyContactPhoneNumber = editTextEmergencyContactPhoneNumber.getText().toString();

                                employeeRegId = editTextEmployeeRegId.getText().toString();
                                shiftStartTime = editTextShiftStartingTime.getText().toString();
                                shiftEndTime = editTextShiftEndingTime.getText().toString();
                                numberOfWorkingHours = editTextNumberOfWorkingHours.getText().toString();

                                if(checkBoxHasImage.isChecked()){
                                    teacherHasImage = 1;
                                    teacherImageLink = teacherImageLink;
                                }else{
                                    teacherHasImage = 0;
                                    teacherImageLink = "";
                                }

                                if(checkBoxDelete.isChecked()){
                                    isDeleted = 1;
                                }else{
                                    isDeleted = 0;
                                }

                                if(checkBoxTeacherReceiveSmsNotification.isChecked()){
                                    teacherReceiveSmsNotification = 1;
                                }else{
                                    teacherReceiveSmsNotification = 0;
                                }

                                if(checkBoxTeacherActivateApp.isChecked()){
                                    teacherActivateApp = 1;
                                }else{
                                    teacherActivateApp = 0;
                                }

                                if(checkBoxCanUploadVideos.isChecked()){
                                    canUploadVideos = 1;
                                }else{
                                    canUploadVideos = 0;
                                }

                                if(checkBoxIsPublic.isChecked()){
                                    bioIsPublic = 1;
                                }else{
                                    bioIsPublic = 0;
                                }

                                if(checkBoxMedicalInformationIsUploaded.isChecked()){
                                    teacherMedicalInformationIsUploaded = 1;
                                }else{
                                    teacherMedicalInformationIsUploaded = 0;
                                }

                                if(checkBoxEnableAutoAttendance.isChecked()){
                                    enableAutoAttendance = 1;
                                }else{
                                    enableAutoAttendance = 0;
                                }

                                if(checkBoxHasHourlyAttendance.isChecked()){
                                    hasHourlyAttendance = 1;
                                }else{
                                    hasHourlyAttendance = 0;
                                }

                                if(checkBoxHasPerformanceReviews.isChecked()){
                                    hasPerformanceReviews = 1;
                                }else{
                                    hasPerformanceReviews = 0;
                                }

                                if (spinnerEmployeeSex.getSelectedItemPosition() > 0) {
                                    employeeSex = "female";
                                } else {
                                    employeeSex = "male";
                                }

                                teacherBloodGroup = General.getBloodGroupFromAdapterPosition(spinnerBloodGroup.getSelectedItemPosition());

                                final Context context = view.getContext();
                                String url = URL_API + TEACHER_CREATE_UPDATE_TEACHER_EMPLOYEE_MEDICAL_INFORMATION;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                fabSend.setEnabled(false);
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response TEACHER_CREATE_UPDATE_TEACHER_EMPLOYEE_MEDICAL_INFORMATION " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabSend.setEnabled(true);

                                            if (response != null && !response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if(error){
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }else{
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        if(type.equalsIgnoreCase("create")){
                                                            setSnackbar("Teacher has been created","info");
                                                        }else{
                                                            setSnackbar("Teacher has been updated","info");
                                                        }
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create assignment. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to create teacher. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            if(type.equalsIgnoreCase("create")) {
                                                setSnackbar("Unable to create teacher. Please try again","alert");
                                            }else{
                                                setSnackbar("Unable to update teacher. Please try again","alert");
                                            }
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                        }
                                    }) {

                                        @Override
                                        protected Map<String, String> getParams() throws AuthFailureError {
                                            Map<String, String> params = new HashMap<String, String>();
                                            params.put("user_id", USER_ID);
                                            params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                                            params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                                            params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                                            params.put("public_api_token", PUBLIC_API_TOKEN);
                                            params.put("is_prime", IS_PRIME_STRING);
                                            params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                                            params.put("school_id", String.valueOf(SCHOOL_ID));

                                            Log.d(TAG, "user_id " + USER_ID);
                                            Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                            Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                            Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                            Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                            Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                            Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                            Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                            params.put("type", type);
                                            params.put("teacher_id", String.valueOf(teacherId));
                                            params.put("teacher_has_image", String.valueOf(teacherHasImage));
                                            params.put("teacher_image_link", teacherImageLink);
                                            params.put("teacher_first_name", teacherFirstName);
                                            params.put("teacher_middle_name", teacherMiddleName);
                                            params.put("teacher_last_name", teacherLastName);
                                            params.put("teacher_abb", teacherAbb);
                                            params.put("date_of_birth", teacherDateOfBirth);
                                            params.put("teacher_email_address", teacherEmailAddress);
                                            params.put("teacher_phone_number", teacherPhoneNumber);
                                            params.put("teacher_local_address", teacherLocalAddress);
                                            params.put("skype_id", skypeId);
                                            params.put("teacher_receive_sms_notification", String.valueOf(teacherReceiveSmsNotification));
                                            params.put("teacher_activate_app", String.valueOf(teacherActivateApp));
                                            params.put("is_deleted", String.valueOf(isDeleted));

                                            params.put("is_public", String.valueOf(bioIsPublic));
                                            params.put("teacher_job_title", teacherJobTitle);
                                            params.put("teacher_qualification", teacherQualification);
                                            params.put("teacher_bio", teacherBio);
                                            params.put("teacher_since", teacherEmployedSince);

                                            params.put("medical_information_is_uploaded", String.valueOf(teacherMedicalInformationIsUploaded));
                                            params.put("family_doctor_name", teacherDoctorName);
                                            params.put("family_doctor_phone_number", teacherDoctorPhoneNumber);
                                            params.put("blood_group", teacherBloodGroup);
                                            params.put("allergies", teacherAllergies);
                                            params.put("special_needs", teacherSpecialNeeds);
                                            params.put("emergency_contact_name", teacherEmergencyContactName);
                                            params.put("emergency_contact_number", teacherEmergencyContactPhoneNumber);

                                            params.put("employee_reg_id", employeeRegId);
                                            params.put("shift_start_time", shiftStartTime);
                                            params.put("shift_end_time", shiftEndTime);
                                            params.put("number_of_working_hours", numberOfWorkingHours);
                                            params.put("enable_auto_attendance", String.valueOf(enableAutoAttendance));
                                            params.put("has_hourly_attendance", String.valueOf(hasHourlyAttendance));
                                            params.put("has_performance_reviews", String.valueOf(hasPerformanceReviews));
                                            params.put("employee_sex", employeeSex);

                                            params.put("has_supervisor", String.valueOf(hasSupervisor));
                                            params.put("supervisor_employee_id", String.valueOf(supervisorEmployeeId));
                                            params.put("can_upload_videos", String.valueOf(canUploadVideos));

                                            Log.d(TAG,"type " + type);
                                            Log.d(TAG,"teacher_id " + String.valueOf(teacherId));
                                            Log.d(TAG,"teacher_has_image " + String.valueOf(teacherHasImage));
                                            Log.d(TAG,"teacher_image_link " + teacherImageLink);
                                            Log.d(TAG,"teacher_first_name " + teacherFirstName);
                                            Log.d(TAG,"teacher_middle_name " + teacherMiddleName);
                                            Log.d(TAG,"teacher_last_name " + teacherLastName);
                                            Log.d(TAG,"teacher_abb " + teacherAbb);
                                            Log.d(TAG,"date_of_birth " + teacherDateOfBirth);
                                            Log.d(TAG,"teacher_email_address " + teacherEmailAddress);
                                            Log.d(TAG,"teacher_phone_number " + teacherPhoneNumber);
                                            Log.d(TAG,"teacher_local_address " + teacherLocalAddress);
                                            Log.d(TAG,"skype_id" + skypeId);
                                            Log.d(TAG,"teacher_receive_sms_notification " + String.valueOf(teacherReceiveSmsNotification));
                                            Log.d(TAG,"teacher_activate_app " + String.valueOf(teacherActivateApp));
                                            Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));

                                            Log.d(TAG,"is_public " + String.valueOf(bioIsPublic));
                                            Log.d(TAG,"teacher_job_title " + teacherJobTitle);
                                            Log.d(TAG,"teacher_qualification " + teacherQualification);
                                            Log.d(TAG,"teacher_bio " + teacherBio);
                                            Log.d(TAG,"teacher_since " + teacherEmployedSince);

                                            Log.d(TAG,"medical_information_is_uploaded " + String.valueOf(teacherMedicalInformationIsUploaded));
                                            Log.d(TAG,"family_doctor_name " + teacherDoctorName);
                                            Log.d(TAG,"family_doctor_phone_number " + teacherDoctorPhoneNumber);
                                            Log.d(TAG,"blood_group " + teacherBloodGroup);
                                            Log.d(TAG,"allergies " + teacherAllergies);
                                            Log.d(TAG,"special_needs " + teacherSpecialNeeds);
                                            Log.d(TAG,"emergency_contact_name " + teacherEmergencyContactName);
                                            Log.d(TAG,"emergency_contact_number " + teacherEmergencyContactPhoneNumber);

                                            Log.d(TAG,"employee_reg_id " + employeeRegId);
                                            Log.d(TAG,"shift_start_time " + shiftStartTime);
                                            Log.d(TAG,"shift_end_time " + shiftEndTime);
                                            Log.d(TAG,"number_of_working_hours " + numberOfWorkingHours);
                                            Log.d(TAG,"enable_auto_attendance " + String.valueOf(enableAutoAttendance));
                                            Log.d(TAG,"has_hourly_attendance " + String.valueOf(hasHourlyAttendance));
                                            Log.d(TAG,"has_performance_reviews " + String.valueOf(hasPerformanceReviews));
                                            Log.d(TAG,"employee_sex " + employeeSex);

                                            Log.d(TAG,"has_supervisor " + String.valueOf(hasSupervisor));
                                            Log.d(TAG,"supervisor_employee_id " + String.valueOf(supervisorEmployeeId));
                                            Log.d(TAG,"can_upload_videos " + String.valueOf(canUploadVideos));
                                            return params;
                                        }
                                    };

                                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                                        @Override
                                        public int getCurrentTimeout() {
                                            Log.d(TAG, "getCurrentTimeout called");
                                            return VOLLEY_TIME_OUT_15_SECONDS;
                                        }
                                        @Override
                                        public int getCurrentRetryCount() {
                                            Log.d(TAG, "getCurrentRetryCount called");
                                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                        }
                                        @Override
                                        public void retry(VolleyError error) throws VolleyError {
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                            Log.d(TAG, "retry called");
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });
                                    MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                                }else{
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response TEACHER_CREATE_UPDATE_TEACHER_EMPLOYEE_MEDICAL_INFORMATION " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabSend.setEnabled(true);

                                            if (response != null && !response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if(error){
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }else{
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        if(type.equalsIgnoreCase("create")){
                                                            setSnackbar("Teacher has been created","info");
                                                        }else{
                                                            setSnackbar("Teacher has been updated","info");
                                                        }
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create assignment. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to create teacher. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to create teacher. Please try again","alert");
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                        }
                                    }) {

                                        @Override
                                        protected Map<String, String> getParams() throws AuthFailureError {
                                            Map<String, String> params = new HashMap<String, String>();
                                            params.put("user_id", USER_ID);
                                            params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                                            params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                                            params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                                            params.put("public_api_token", PUBLIC_API_TOKEN);
                                            params.put("is_prime", IS_PRIME_STRING);
                                            params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                                            params.put("school_id", String.valueOf(SCHOOL_ID));

                                            Log.d(TAG, "user_id " + USER_ID);
                                            Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                            Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                            Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                            Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                            Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                            Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                            Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                            params.put("type", type);
                                            params.put("teacher_id", String.valueOf(teacherId));
                                            params.put("teacher_has_image", String.valueOf(teacherHasImage));
                                            params.put("teacher_image_link", teacherImageLink);
                                            params.put("teacher_first_name", teacherFirstName);
                                            params.put("teacher_middle_name", teacherMiddleName);
                                            params.put("teacher_last_name", teacherLastName);
                                            params.put("teacher_abb", teacherAbb);
                                            params.put("date_of_birth", teacherDateOfBirth);
                                            params.put("teacher_email_address", teacherEmailAddress);
                                            params.put("teacher_phone_number", teacherPhoneNumber);
                                            params.put("teacher_local_address", teacherLocalAddress);
                                            params.put("skype_id", skypeId);
                                            params.put("teacher_receive_sms_notification", String.valueOf(teacherReceiveSmsNotification));
                                            params.put("teacher_activate_app", String.valueOf(teacherActivateApp));
                                            params.put("is_deleted", String.valueOf(isDeleted));

                                            params.put("is_public", String.valueOf(bioIsPublic));
                                            params.put("teacher_job_title", teacherJobTitle);
                                            params.put("teacher_qualification", teacherQualification);
                                            params.put("teacher_bio", teacherBio);
                                            params.put("teacher_since", teacherEmployedSince);

                                            params.put("medical_information_is_uploaded", String.valueOf(teacherMedicalInformationIsUploaded));
                                            params.put("family_doctor_name", teacherDoctorName);
                                            params.put("family_doctor_phone_number", teacherDoctorPhoneNumber);
                                            params.put("blood_group", teacherBloodGroup);
                                            params.put("allergies", teacherAllergies);
                                            params.put("special_needs", teacherSpecialNeeds);
                                            params.put("emergency_contact_name", teacherEmergencyContactName);
                                            params.put("emergency_contact_number", teacherEmergencyContactPhoneNumber);

                                            params.put("employee_reg_id", employeeRegId);
                                            params.put("shift_start_time", shiftStartTime);
                                            params.put("shift_end_time", shiftEndTime);
                                            params.put("number_of_working_hours", numberOfWorkingHours);
                                            params.put("enable_auto_attendance", String.valueOf(enableAutoAttendance));
                                            params.put("has_hourly_attendance", String.valueOf(hasHourlyAttendance));
                                            params.put("has_performance_reviews", String.valueOf(hasPerformanceReviews));
                                            params.put("employee_sex", employeeSex);

                                            params.put("has_supervisor", String.valueOf(hasSupervisor));
                                            params.put("supervisor_employee_id", String.valueOf(supervisorEmployeeId));
                                            params.put("can_upload_videos", String.valueOf(canUploadVideos));

                                            Log.d(TAG,"type " + type);
                                            Log.d(TAG,"teacher_id " + String.valueOf(teacherId));
                                            Log.d(TAG,"teacher_has_image " + String.valueOf(teacherHasImage));
                                            Log.d(TAG,"teacher_image_link " + teacherImageLink);
                                            Log.d(TAG,"teacher_first_name " + teacherFirstName);
                                            Log.d(TAG,"teacher_middle_name " + teacherMiddleName);
                                            Log.d(TAG,"teacher_last_name " + teacherLastName);
                                            Log.d(TAG,"teacher_abb " + teacherAbb);
                                            Log.d(TAG,"date_of_birth " + teacherDateOfBirth);
                                            Log.d(TAG,"teacher_email_address " + teacherEmailAddress);
                                            Log.d(TAG,"teacher_phone_number " + teacherPhoneNumber);
                                            Log.d(TAG,"teacher_local_address " + teacherLocalAddress);
                                            Log.d(TAG,"skype_id" + skypeId);
                                            Log.d(TAG,"teacher_receive_sms_notification " + String.valueOf(teacherReceiveSmsNotification));
                                            Log.d(TAG,"teacher_activate_app " + String.valueOf(teacherActivateApp));
                                            Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));

                                            Log.d(TAG,"is_public " + String.valueOf(bioIsPublic));
                                            Log.d(TAG,"teacher_job_title " + teacherJobTitle);
                                            Log.d(TAG,"teacher_qualification " + teacherQualification);
                                            Log.d(TAG,"teacher_bio " + teacherBio);
                                            Log.d(TAG,"teacher_since " + teacherEmployedSince);

                                            Log.d(TAG,"medical_information_is_uploaded " + String.valueOf(teacherMedicalInformationIsUploaded));
                                            Log.d(TAG,"family_doctor_name " + teacherDoctorName);
                                            Log.d(TAG,"family_doctor_phone_number " + teacherDoctorPhoneNumber);
                                            Log.d(TAG,"blood_group " + teacherBloodGroup);
                                            Log.d(TAG,"allergies " + teacherAllergies);
                                            Log.d(TAG,"special_needs " + teacherSpecialNeeds);
                                            Log.d(TAG,"emergency_contact_name " + teacherEmergencyContactName);
                                            Log.d(TAG,"emergency_contact_number " + teacherEmergencyContactPhoneNumber);

                                            Log.d(TAG,"employee_reg_id " + employeeRegId);
                                            Log.d(TAG,"shift_start_time " + shiftStartTime);
                                            Log.d(TAG,"shift_end_time " + shiftEndTime);
                                            Log.d(TAG,"number_of_working_hours " + numberOfWorkingHours);
                                            Log.d(TAG,"enable_auto_attendance " + String.valueOf(enableAutoAttendance));
                                            Log.d(TAG,"has_hourly_attendance " + String.valueOf(hasHourlyAttendance));
                                            Log.d(TAG,"has_performance_reviews " + String.valueOf(hasPerformanceReviews));
                                            Log.d(TAG,"employee_sex " + employeeSex);

                                            Log.d(TAG,"has_supervisor " + String.valueOf(hasSupervisor));
                                            Log.d(TAG,"supervisor_employee_id " + String.valueOf(supervisorEmployeeId));
                                            Log.d(TAG,"can_upload_videos " + String.valueOf(canUploadVideos));
                                            return params;
                                        }
                                    };

                                    stringRequest.setRetryPolicy(new RetryPolicy() {
                                        @Override
                                        public int getCurrentTimeout() {
                                            Log.d(TAG, "getCurrentTimeout called");
                                            return VOLLEY_TIME_OUT_15_SECONDS;
                                        }
                                        @Override
                                        public int getCurrentRetryCount() {
                                            Log.d(TAG, "getCurrentRetryCount called");
                                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                        }
                                        @Override
                                        public void retry(VolleyError error) throws VolleyError {
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                            Log.d(TAG, "retry called");
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });
                                    MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                                }
                            }else{
                                noInternetError();
                            }
                        }
                    }else{
                        finish();
                    }
                }else{
                    finish();
                }
            }
        });

        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit) {
                    canEdit = false;
                    setSnackbar("Editing disabled", "info");
                    rightDrawerMenuItem.setVisible(true);
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                    rightDrawerMenuItem.setVisible(false);
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
        }else{
            /*Get individual division*/
            teacherId = getIntent().getIntExtra("teacher_id",0);
            if(teacherId > 0){
                progressDialog = new ProgressDialog(CreateEditViewManageUsersTeacherActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching teacher details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + TEACHER_GET_INDIVIDUAL_TEACHER;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response TEACHER_GET_INDIVIDUAL_TEACHER " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get teacher details. Please try again","info");
                            progressDialog.dismiss();
                            error.printStackTrace();
                        }
                    }) {

                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> params = new HashMap<String, String>();
                            params.put("user_id", USER_ID);
                            params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                            params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                            params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                            params.put("public_api_token", PUBLIC_API_TOKEN);
                            params.put("is_prime", IS_PRIME_STRING);
                            params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                            params.put("school_id", String.valueOf(SCHOOL_ID));

                            Log.d(TAG, "user_id " + USER_ID);
                            Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                            Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                            Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                            Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                            Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                            Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                            Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                            params.put("teacher_id", String.valueOf(teacherId));
                            Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                            return params;
                        }
                    };

                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Log.d(TAG, "getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_15_SECONDS;
                        }
                        @Override
                        public int getCurrentRetryCount() {
                            Log.d(TAG, "getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }
                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Log.d(TAG, "retry called");
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }else{
                                setSnackbar("Retrying. Attempt number - "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response TEACHER_GET_INDIVIDUAL_TEACHER " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get teacher details. Please try again","info");
                            progressDialog.dismiss();
                            error.printStackTrace();
                        }
                    }) {

                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> params = new HashMap<String, String>();
                            params.put("user_id", USER_ID);
                            params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                            params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                            params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                            params.put("public_api_token", PUBLIC_API_TOKEN);
                            params.put("is_prime", IS_PRIME_STRING);
                            params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                            params.put("school_id", String.valueOf(SCHOOL_ID));

                            Log.d(TAG, "user_id " + USER_ID);
                            Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                            Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                            Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                            Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                            Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                            Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                            Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                            params.put("teacher_id", String.valueOf(teacherId));
                            Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                            return params;
                        }
                    };

                    stringRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Log.d(TAG, "getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_15_SECONDS;
                        }
                        @Override
                        public int getCurrentRetryCount() {
                            Log.d(TAG, "getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }
                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Log.d(TAG, "retry called");
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }else{
                                setSnackbar("Retrying. Attempt number - "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(stringRequest);
                }
            }else{
                finish();
            }
        }

        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                CoordinatorLayout contentView = findViewById(R.id.root_layout);
                contentView.getWindowVisibleDisplayFrame(r);
                int screenHeight = contentView.getRootView().getHeight();
                // r.bottom is the position above soft keypad or device button.
                // if keypad is shown, the r.bottom is smaller than that before.
                int keypadHeight = screenHeight - r.bottom;
                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.setVisibility(GONE);
                    }else if (type.equalsIgnoreCase("update")){
                        fabEdit.setVisibility(VISIBLE);
                    }else if (type.equalsIgnoreCase("edit")){
                        fabEdit.setVisibility(VISIBLE);
                    }else{
                        fabEdit.setVisibility(GONE);
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);

        navigationViewToApplyFontTo(navigationViewSideMenu);
    }
    
    private void onResponseCall(Context context,String response){
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualTeacherModel individualTeacherModel;

        if (response != null && !response.isEmpty()) {
            IndividualTeacherObjectModel individualTeacherObjectModel = mGson.fromJson(response, IndividualTeacherObjectModel.class);
            error = individualTeacherObjectModel.isError();
            if(error){
                setSnackbar("Unable to get teacher details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualTeacherModel = individualTeacherObjectModel.getIndividualTeacherModel();
                if(individualTeacherModel != null){
                    /*Set model variables and call setView*/
                    teacherId = individualTeacherModel.getTeacherId();
                    employeeRegId = individualTeacherModel.getEmployeeRegId();
                    shiftStartTime = individualTeacherModel.getShiftStartTime();
                    shiftEndTime = individualTeacherModel.getShiftEndTime();
                    numberOfWorkingHours = individualTeacherModel.getNumberOfWorkingHours();

                    enableAutoAttendance = individualTeacherModel.getEnableAutoAttendance();
                    hasHourlyAttendance = individualTeacherModel.getHasHourlyAttendance();
                    hasPerformanceReviews = individualTeacherModel.getHasPerformanceReviews();

                    hasSupervisor = individualTeacherModel.getHasSupervisor();
                    supervisorEmployeeId = individualTeacherModel.getSupervisorEmployeeId();
                    supervisorEmployeeUserName = individualTeacherModel.getSupervisorEmployeeUserName();
                    supervisorEmployeeUserHasImage = individualTeacherModel.getSupervisorEmployeeUserHasImage();
                    supervisorUserSubAccountType = individualTeacherModel.getSupervisorEmployeeUserSubAccountType();
                    supervisorEmployeeUserImageLink = individualTeacherModel.getSupervisorEmployeeUserImageLink();
                    supervisorEmployeeUserAbb = individualTeacherModel.getSupervisorEmployeeUserAbb();

                    userSubAccountType = individualTeacherModel.getUserSubAccountType();

                    schoolId = individualTeacherModel.getSchoolId();
                    schoolName = individualTeacherModel.getSchoolName();
                    schoolAbb = individualTeacherModel.getSchoolAbb();
                    schoolHasImage = individualTeacherModel.getSchoolHasImage();
                    schoolImageLink = individualTeacherModel.getSchoolImageLink();

                    isClassTeacher = individualTeacherModel.getIsClassTeacher();
                    divisionName = individualTeacherModel.getDivisionName();
                    divisionAbb = individualTeacherModel.getDivisionAbb();
                    divisionHasImage = individualTeacherModel.getDivisionHasImage();
                    divisionImageLink = individualTeacherModel.getDivisionImageLink();

                    teacherFirstName = individualTeacherModel.getTeacherFirstName();
                    teacherMiddleName = individualTeacherModel.getTeacherMiddleName();
                    teacherLastName = individualTeacherModel.getTeacherLastName();
                    teacherAbb = individualTeacherModel.getTeacherAbb();
                    teacherJobTitle = individualTeacherModel.getTeacherJobTitle();
                    teacherHasImage = individualTeacherModel.getTeacherHasImage();
                    teacherImageLink = individualTeacherModel.getTeacherImageLink();
                    teacherPhoneNumber = individualTeacherModel.getTeacherPhoneNumber();
                    teacherEmailAddress = individualTeacherModel.getTeacherEmailAddress();
                    teacherLocalAddress = individualTeacherModel.getTeacherLocalAddress();
                    employeeSex = individualTeacherModel.getEmployeeSex();

                    bioIsPublic = individualTeacherModel.getIsPublic();
                    teacherQualification = individualTeacherModel.getTeacherQualification();
                    teacherBio = individualTeacherModel.getTeacherBio();
                    teacherEmployedSince = individualTeacherModel.getTeacherSince();

                    teacherMedicalInformationIsUploaded = individualTeacherModel.getMedicalInformationIsUploaded();
                    teacherDoctorName = individualTeacherModel.getFamilyDoctorName();
                    teacherDoctorPhoneNumber = individualTeacherModel.getFamilyDoctorPhoneNumber();
                    teacherBloodGroup = individualTeacherModel.getBloodGroup();
                    teacherAllergies = individualTeacherModel.getAllergies();
                    teacherSpecialNeeds = individualTeacherModel.getSpecialNeeds();
                    teacherEmergencyContactName = individualTeacherModel.getEmergencyContactName();
                    teacherEmergencyContactPhoneNumber = individualTeacherModel.getEmergencyContactNumber();

                    teacherReceiveSmsNotification = individualTeacherModel.getTeacherReceiveSmsNotification();
                    teacherActivateApp = individualTeacherModel.getTeacherActivateApp();

                    isDeleted = individualTeacherModel.getIsDeleted();
                    createdByName = individualTeacherModel.getCreatedByUserName();
                    createdByHasImage = individualTeacherModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualTeacherModel.getCreatedByUserImageLink();
                    createdByAbb = individualTeacherModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualTeacherModel.getCreatedByUserSubAccountType();
                    createdByDate = individualTeacherModel.getDateCreated();
                    createdByDateTag = individualTeacherModel.getDateModified();

                    teacherDateOfBirth = individualTeacherModel.getTeacherDateOfBirth();
                    canUploadVideos = individualTeacherModel.getCanUploadVideos();
                    employeeId = individualTeacherModel.getEmployeeId();
                    skypeId = individualTeacherModel.getSkypeId();

                    if(hasSupervisor > 0){
                        supervisorSelected = true;
                    }else{
                        supervisorSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get teacher details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get teacher details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    private void initializeDrawer() {
        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private void initializeNavigationSideMenu() {
        Context context = this;
        Resources resources = context.getResources();
        navigationViewSideMenu.getMenu().clear();
        navigationViewSideMenu.inflateMenu(R.menu.nav_menu_create_teacher);

        ColorDrawable colorDrawable = new ColorDrawable(ContextCompat.getColor(context,
                ColorProvider.ColorNavigationDrawerBackground(USER_SUB_ACCOUNT_TYPE)));
        navigationViewSideMenu.setItemBackground(colorDrawable);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            navigationViewSideMenu.setItemTextColor(resources.getColorStateList(R.color.drawer_item_school_admin, context.getTheme()));
            navigationViewSideMenu.setItemIconTintList(resources.getColorStateList(R.color.drawer_icon_school_admin, context.getTheme()));
        } else {
            navigationViewSideMenu.setItemTextColor(resources.getColorStateList(R.color.drawer_item_school_admin));
            navigationViewSideMenu.setItemIconTintList(resources.getColorStateList(R.color.drawer_icon_school_admin));
        }

        View header = navigationViewSideMenu.inflateHeaderView(R.layout.nav_header_create_teacher);
        Menu body = navigationViewSideMenu.getMenu();

        RelativeLayout relativeLayoutManageConnectionsDrawerRootLayout = header.findViewById(R.id.relative_layout_drawer_root);
        TextView textViewManageContentDrawerTitle = header.findViewById(R.id.text_view_drawer_title);
        textViewManageContentDrawerTitle.setText(R.string.navigation_drawer_manage_connections_title);
        textViewManageContentDrawerTitle.setTypeface(mTypefaceHeading);

        header.setBackgroundColor(ContextCompat.getColor(context,ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        navigationViewSideMenu.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorBackground));
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewExtraDetails.setVisibility(VISIBLE);
            cardViewMedicalInformation.setVisibility(VISIBLE);
            cardViewEmployeeDetails.setVisibility(VISIBLE);
            cardViewSupervisor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewExtraDetails.setVisibility(VISIBLE);
            cardViewMedicalInformation.setVisibility(VISIBLE);
            cardViewEmployeeDetails.setVisibility(VISIBLE);
            cardViewSupervisor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            if (type.equalsIgnoreCase("update")){
                fabEdit.setVisibility(VISIBLE);
            }else if (type.equalsIgnoreCase("edit")){
                fabEdit.setVisibility(VISIBLE);
            }else{
                fabEdit.setVisibility(GONE);
            }
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxTeacherReceiveSmsNotification.setEnabled(true);
            checkBoxTeacherActivateApp.setEnabled(true);
            checkBoxCanUploadVideos.setEnabled(true);
            checkBoxIsPublic.setEnabled(true);
            checkBoxMedicalInformationIsUploaded.setEnabled(true);
            checkBoxEnableAutoAttendance.setEnabled(true);
            checkBoxHasHourlyAttendance.setEnabled(true);
            checkBoxHasPerformanceReviews.setEnabled(true);
            checkBoxHasSupervisor.setEnabled(true);

            textInputLayoutFirstName.setEnabled(true);
            textInputLayoutMiddleName.setEnabled(true);
            textInputLayoutLastName.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutTeacherDateOfBirth.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            textInputLayoutLocalAddress.setEnabled(true);
            textInputLayoutSkypeId.setEnabled(true);
            textInputLayoutJobTitle.setEnabled(true);
            textInputLayoutQualification.setEnabled(true);
            textInputLayoutBio.setEnabled(true);
            textInputLayoutEmployedSince.setEnabled(true);
            textInputLayoutDoctorName.setEnabled(true);
            textInputLayoutDoctorPhoneNumber.setEnabled(true);
            textInputLayoutAllergies.setEnabled(true);
            textInputLayoutSpecialNeeds.setEnabled(true);
            textInputLayoutEmergencyContactName.setEnabled(true);
            textInputLayoutEmergencyContactPhoneNumber.setEnabled(true);
            textInputLayoutEmployeeRegId.setEnabled(true);
            textInputLayoutShiftStartingTime.setEnabled(true);
            textInputLayoutShiftEndingTime.setEnabled(true);
            textInputLayoutNumberOfWorkingHours.setEnabled(true);
            
            AnimationHelper.expand(buttonSelectSupervisor);
            buttonSelectSupervisor.setEnabled(true);

            editTextFirstName.setEnabled(true);
            editTextMiddleName.setEnabled(true);
            editTextLastName.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextTeacherDateOfBirth.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            editTextLocalAddress.setEnabled(true);
            editTextSkypeId.setEnabled(true);
            editTextJobTitle.setEnabled(true);
            editTextQualification.setEnabled(true);
            editTextBio.setEnabled(true);
            editTextEmployedSince.setEnabled(true);
            editTextDoctorName.setEnabled(true);
            editTextDoctorPhoneNumber.setEnabled(true);
            editTextAllergies.setEnabled(true);
            editTextSpecialNeeds.setEnabled(true);
            editTextEmergencyContactName.setEnabled(true);
            editTextEmergencyContactPhoneNumber.setEnabled(true);
            editTextEmployeeRegId.setEnabled(true);
            editTextShiftStartingTime.setEnabled(true);
            editTextShiftEndingTime.setEnabled(true);
            editTextNumberOfWorkingHours.setEnabled(true);

            circleImageView.setClickable(true);

            spinnerBloodGroup.setEnabled(true);
            spinnerEmployeeSex.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxTeacherReceiveSmsNotification.setEnabled(false);
            checkBoxTeacherActivateApp.setEnabled(false);
            checkBoxCanUploadVideos.setEnabled(false);
            checkBoxIsPublic.setEnabled(false);
            checkBoxMedicalInformationIsUploaded.setEnabled(false);
            checkBoxEnableAutoAttendance.setEnabled(false);
            checkBoxHasHourlyAttendance.setEnabled(false);
            checkBoxHasPerformanceReviews.setEnabled(false);
            checkBoxHasSupervisor.setEnabled(false);

            textInputLayoutFirstName.setEnabled(false);
            textInputLayoutMiddleName.setEnabled(false);
            textInputLayoutLastName.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutTeacherDateOfBirth.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            textInputLayoutLocalAddress.setEnabled(false);
            textInputLayoutSkypeId.setEnabled(false);
            textInputLayoutJobTitle.setEnabled(false);
            textInputLayoutQualification.setEnabled(false);
            textInputLayoutBio.setEnabled(false);
            textInputLayoutEmployedSince.setEnabled(false);
            textInputLayoutDoctorName.setEnabled(false);
            textInputLayoutDoctorPhoneNumber.setEnabled(false);
            textInputLayoutAllergies.setEnabled(false);
            textInputLayoutSpecialNeeds.setEnabled(false);
            textInputLayoutEmergencyContactName.setEnabled(false);
            textInputLayoutEmergencyContactPhoneNumber.setEnabled(false);
            textInputLayoutEmployeeRegId.setEnabled(false);
            textInputLayoutShiftStartingTime.setEnabled(false);
            textInputLayoutShiftEndingTime.setEnabled(false);
            textInputLayoutNumberOfWorkingHours.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSupervisor);
            buttonSelectSupervisor.setEnabled(false);

            editTextFirstName.setEnabled(false);
            editTextMiddleName.setEnabled(false);
            editTextLastName.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextTeacherDateOfBirth.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            editTextLocalAddress.setEnabled(false);
            editTextSkypeId.setEnabled(false);
            editTextJobTitle.setEnabled(false);
            editTextQualification.setEnabled(false);
            editTextBio.setEnabled(false);
            editTextEmployedSince.setEnabled(false);
            editTextDoctorName.setEnabled(false);
            editTextDoctorPhoneNumber.setEnabled(false);
            editTextAllergies.setEnabled(false);
            editTextSpecialNeeds.setEnabled(false);
            editTextEmergencyContactName.setEnabled(false);
            editTextEmergencyContactPhoneNumber.setEnabled(false);
            editTextEmployeeRegId.setEnabled(false);
            editTextShiftStartingTime.setEnabled(false);
            editTextShiftEndingTime.setEnabled(false);
            editTextNumberOfWorkingHours.setEnabled(false);

            circleImageView.setClickable(false);

            spinnerBloodGroup.setEnabled(false);
            spinnerEmployeeSex.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!teacherFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(teacherFirstName);
        }

        if (!teacherMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(teacherMiddleName);
        }

        if (!teacherLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(teacherLastName);
        }

        if (!teacherAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(teacherAbb);
        }

        if (!teacherDateOfBirth.equalsIgnoreCase("")) {
            editTextTeacherDateOfBirth.setText(teacherDateOfBirth);
        }

        if (!teacherPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(teacherPhoneNumber);
        }

        if (!teacherEmailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(teacherEmailAddress);
        }

        if (!teacherLocalAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(teacherLocalAddress);
        }

        if (!skypeId.equalsIgnoreCase("")) {
            editTextSkypeId.setText(skypeId);
        }


        if (!teacherJobTitle.equalsIgnoreCase("")) {
            editTextJobTitle.setText(teacherJobTitle);
        }

        if (!teacherQualification.equalsIgnoreCase("")) {
            editTextQualification.setText(teacherQualification);
        }

        if (!teacherBio.equalsIgnoreCase("")) {
            editTextBio.setText(teacherBio);
        }

        if (!teacherEmployedSince.equalsIgnoreCase("")) {
            editTextEmployedSince.setText(teacherEmployedSince);
        }


        if (!teacherDoctorName.equalsIgnoreCase("")) {
            editTextDoctorName.setText(teacherDoctorName);
        }

        if (!teacherDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextDoctorPhoneNumber.setText(teacherDoctorPhoneNumber);
        }

        if (!teacherAllergies.equalsIgnoreCase("")) {
            editTextAllergies.setText(teacherAllergies);
        }

        if (!teacherSpecialNeeds.equalsIgnoreCase("")) {
            editTextSpecialNeeds.setText(teacherSpecialNeeds);
        }

        if (!teacherEmergencyContactName.equalsIgnoreCase("")) {
            editTextEmergencyContactName.setText(teacherEmergencyContactName);
        }

        if (!teacherDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextEmergencyContactPhoneNumber.setText(teacherDoctorPhoneNumber);
        }



        if (!employeeRegId.equalsIgnoreCase("")) {
            editTextEmployeeRegId.setText(employeeRegId);
        }

        if (!shiftStartTime.equalsIgnoreCase("")) {
            editTextShiftStartingTime.setText(shiftStartTime);
        }

        if (!shiftEndTime.equalsIgnoreCase("")) {
            editTextShiftEndingTime.setText(shiftEndTime);
        }

        if (!numberOfWorkingHours.equalsIgnoreCase("")) {
            editTextNumberOfWorkingHours.setText(numberOfWorkingHours);
        }


        if(teacherHasImage > 0){
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        }else{
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }

        if(supervisorSelected){
            AnimationHelper.expand(linearLayoutMainSupervisor);
            buttonSelectSupervisor.setText("Change supervisor");
        }else{
            AnimationHelper.collapse(linearLayoutMainSupervisor);
        }

        if(teacherReceiveSmsNotification > 0){
            checkBoxTeacherReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxTeacherReceiveSmsNotification.setChecked(false);
        }

        if(teacherActivateApp > 0){
            checkBoxTeacherActivateApp.setChecked(true);
        }else{
            checkBoxTeacherActivateApp.setChecked(false);
        }
        
        if(bioIsPublic > 0){
            checkBoxIsPublic.setChecked(true);
        }else{
            checkBoxIsPublic.setChecked(false);
        }

        if(teacherMedicalInformationIsUploaded > 0){
            checkBoxMedicalInformationIsUploaded.setChecked(true);
            AnimationHelper.expand(linearLayoutMedicalInformation);
        }else{
            checkBoxMedicalInformationIsUploaded.setChecked(false);
            AnimationHelper.collapse(linearLayoutMedicalInformation);
        }

        if(enableAutoAttendance > 0){
            checkBoxEnableAutoAttendance.setChecked(true);
        }else{
            checkBoxEnableAutoAttendance.setChecked(false);
        }

        if(hasHourlyAttendance > 0){
            checkBoxHasHourlyAttendance.setChecked(true);
        }else{
            checkBoxHasHourlyAttendance.setChecked(false);
        }

        if(hasPerformanceReviews > 0){
            checkBoxHasPerformanceReviews.setChecked(true);
        }else{
            checkBoxHasPerformanceReviews.setChecked(false);
        }

        if(hasSupervisor > 0){
            checkBoxHasSupervisor.setChecked(true);
            AnimationHelper.expand(linearLayoutMainHasSupervisor);
            buttonSelectSupervisor.setVisibility(VISIBLE);
        }else{
            checkBoxHasSupervisor.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainHasSupervisor);
            buttonSelectSupervisor.setVisibility(GONE);
        }

        if(employeeSex.equalsIgnoreCase("")){
            spinnerEmployeeSex.setSelection(0);
        }else if (employeeSex.equalsIgnoreCase("male")){
            spinnerEmployeeSex.setSelection(0);
        }else{
            spinnerEmployeeSex.setSelection(1);
        }

        if(teacherBloodGroup.equalsIgnoreCase("")){
            spinnerBloodGroup.setSelection(0);
        }else {
            spinnerBloodGroup.setSelection(General.getAdapterPositionFromBloodGroup(teacherBloodGroup));
            Log.v(TAG, "spinnerBloodGroup "+String.valueOf(General.getAdapterPositionFromBloodGroup(teacherBloodGroup)));
        }

        /*Circle Image Code*/
        if (teacherHasImage > 0) {
            if (teacherImageLink != null) {
                if (teacherImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(teacherImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(teacherImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageView.getContext()).clear(
                        circleImageView.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Teacher")));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if(supervisorSelected){
            if(supervisorEmployeeUserHasImage > 0){
                relativeLayoutOuterCircleImageViewSupervisor.setVisibility(View.VISIBLE);
                circleImageViewPicSupervisor.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewSupervisor.setVisibility(View.GONE);
                textViewAbbSupervisor.setVisibility(View.GONE);

                if (supervisorEmployeeUserImageLink != null) {
                    if (supervisorEmployeeUserImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(supervisorEmployeeUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSupervisor);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(supervisorEmployeeUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSupervisor);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicSupervisor.getContext()).clear(
                            circleImageViewPicSupervisor.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicSupervisor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicSupervisor.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(supervisorUserSubAccountType)));
                circleImageViewPicSupervisor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewSupervisor.setVisibility(View.GONE);
                circleImageViewPicSupervisor.setVisibility(View.GONE);

                relativeLayoutInnerTextViewSupervisor.setVisibility(View.VISIBLE);
                textViewAbbSupervisor.setVisibility(View.VISIBLE);

                textViewAbbSupervisor.setText(supervisorEmployeeUserAbb);
                textViewAbbSupervisor.setTypeface(mTypefaceHeading);
                textViewAbbSupervisor.setTextColor(ContextCompat.getColor(textViewAbbSupervisor.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewSupervisor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSupervisor.getContext(),
                        CircleProvider.ColorDark(supervisorUserSubAccountType)));
                textViewAbbSupervisor.setBackground(ContextCompat.getDrawable(textViewAbbSupervisor.getContext(),
                        CircleProvider.ColorPrimary(supervisorUserSubAccountType)));
            }

            textViewSupervisorTitle.setText(supervisorEmployeeUserName);
            textViewSupervisorTitle.setTypeface(mTypefaceHeading);
            textViewSupervisorTitle.setTextColor(ContextCompat.getColor(textViewSupervisorTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewBio.setText("Bio - ");
        textViewBio.setTypeface(mTypefaceSubHeading);
        textViewBio.setTextColor(ContextCompat.getColor(textViewBio.getContext(),ColorProvider.ColorSecondaryText()));

        textViewBloodGroupTag.setText("Blood group - ");
        textViewBloodGroupTag.setTypeface(mTypefaceSubHeading);
        textViewBloodGroupTag.setTextColor(ContextCompat.getColor(textViewBloodGroupTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewEmployeeSexTag.setText("Sex - ");
        textViewEmployeeSexTag.setTypeface(mTypefaceSubHeading);
        textViewEmployeeSexTag.setTextColor(ContextCompat.getColor(textViewEmployeeSexTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewWorkingHoursTitle.setText("Working hours title - ");
        textViewWorkingHoursTitle.setTypeface(mTypefaceSubHeading);
        textViewWorkingHoursTitle.setTextColor(ContextCompat.getColor(textViewWorkingHoursTitle.getContext(),ColorProvider.ColorSecondaryText()));
        
        textViewSupervisorTag.setText("Supervisor - ");
        textViewSupervisorTag.setTypeface(mTypefaceSubHeading);
        textViewSupervisorTag.setTextColor(ContextCompat.getColor(textViewSupervisorTag.getContext(),ColorProvider.ColorSecondaryText()));

        if(createdByHasImage > 0){
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.VISIBLE);
            circleImageViewPicCreatedBy.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.GONE);
            textViewAbbCreatedBy.setVisibility(View.GONE);

            if (createdByUserImageLink != null) {
                if (createdByUserImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(createdByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(createdByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicCreatedBy.getContext()).clear(
                        circleImageViewPicCreatedBy.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicCreatedBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(createdByUserSubAccountType)));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(createdByDate);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }
	
public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // this takes the user 'back', as if they pressed the left-facing triangle icon on the main android toolbar.
                // if this doesn't work as desired, another possibility is to call `finish()` here.
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return true;
                }else{
                    this.onBackPressed();
                    return true;
                }
            case R.id.action_right_drawer:
                drawerLayout.openDrawer(navigationViewSideMenu);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    /**
     * Requests given permission.
     * If the permission has been denied previously, a Dialog will prompt the user to grant the
     * permission, otherwise it is requested directly.
     */
    protected void requestPermission(final String permission, String rationale, final int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            showAlertDialog(getString(R.string.permission_title_rationale), rationale,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(CreateEditViewManageUsersTeacherActivity.this,
                                    new String[]{permission}, requestCode);
                        }
                    }, getString(R.string.label_ok), null, getString(R.string.label_cancel));
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
        }
    }

    /**
     * This method shows dialog with given title & message.
     * Also there is an option to pass onClickListener for positive & negative button.
     *
     * @param title                         - dialog title
     * @param message                       - dialog message
     * @param onPositiveButtonClickListener - listener for positive button
     * @param positiveText                  - positive button text
     * @param onNegativeButtonClickListener - listener for negative button
     * @param negativeText                  - negative button text
     */
    protected void showAlertDialog(@Nullable String title, @Nullable String message,
                                   @Nullable DialogInterface.OnClickListener onPositiveButtonClickListener,
                                   @NonNull String positiveText,
                                   @Nullable DialogInterface.OnClickListener onNegativeButtonClickListener,
                                   @NonNull String negativeText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton(positiveText, onPositiveButtonClickListener);
        builder.setNegativeButton(negativeText, onNegativeButtonClickListener);
        mAlertDialog = builder.show();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }

    private void pickSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_SELECT_PICTURE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }
                break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    teacherImageLink = data.getStringExtra("file_path");

                    if (teacherImageLink != null) {
                        if (teacherImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(teacherImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(teacherImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        }
                    } else {
                        Glide.with(circleImageView.getContext()).clear(
                                circleImageView.getRootView());
                        circleImageView.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    circleImageView.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }
                break;

                case REQUEST_SELECT_EMPLOYEE: {
                    int currentSupervisorEmployeeId = data.getIntExtra("select_id", 0);
                    if (currentSupervisorEmployeeId == supervisorEmployeeId) {
                        supervisorSelected = false;
                        setSnackbar("Employee and Supervisor can't be the same person !", "alert");
                        setViews(this);
                    } else {
                        supervisorEmployeeUserImageLink = data.getStringExtra("select_image_link");
                        supervisorEmployeeUserHasImage = data.getIntExtra("select_has_image", 0);
                        supervisorEmployeeId = data.getIntExtra("select_id", 0);
                        supervisorEmployeeUserName = data.getStringExtra("select_title");
                        supervisorEmployeeUserAbb = data.getStringExtra("select_abb");
                        supervisorUserSubAccountType = data.getStringExtra("select_user_sub_account_type");
                        supervisorSelected = true;
                        setSnackbar("Supervisor selected", "info");
                        setViews(this);
                    }
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_EMPLOYEE) {
                supervisorSelected = false;
                setSnackbar("Failed to select supervisor", "alert");
                setViews(this);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }
    }

    private void startIntroAnimation() {
        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewActivityTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewActivityTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));
        if (settingTheme == 0) {
            getMenuInflater().inflate(R.menu.menu_create_teacher_black, menu);
        }else{
            getMenuInflater().inflate(R.menu.menu_create_teacher_white, menu);
        }

        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        rightDrawerMenuItem = menu.findItem(R.id.action_right_drawer);
        if(canEdit){
            rightDrawerMenuItem.setVisible(false);
        }else{
            rightDrawerMenuItem.setVisible(true);
        }
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        Log.v(TAG, "onPrepareOptionsMenu called!");
        return super.onPrepareOptionsMenu(menu);
    }

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));
        uCrop.withAspectRatio(1, 1);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditViewManageUsersTeacherActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String teacherTitleForFileTemp = teacherName;
            String teacherTitleForFile = teacherTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("teacher");
            String fileName = "record_teacher_image_userId_" + String.valueOf(USER_ID) + "_" + teacherTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersTeacherActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersTeacherActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        setSnackbar("Something went wrong while cropping image. Please try again", "info");
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
        }
    }

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            //Replacing the main content with ContentFragment Which is our Inbox View;
            case R.id.connection_classes:
                Intent launchConnectionClasses = new Intent(this, TeacherClassesListActivity.class);
                launchConnectionClasses.putExtra("activity_title", teacherName + "'s classes");
                launchConnectionClasses.putExtra("teacher_id", teacherId);
                launchConnectionClasses.putExtra("teacher_name", teacherName);
                launchConnectionClasses.putExtra("teacher_abb", teacherAbb);
                launchConnectionClasses.putExtra("teacher_has_image", teacherHasImage);
                launchConnectionClasses.putExtra("teacher_image_link", teacherImageLink);
                startActivity(launchConnectionClasses);
                drawerLayout.closeDrawer(navigationViewSideMenu, true);
                return true;

            case R.id.connection_divisions:
                Intent launchConnectionDivisions = new Intent(this, TeacherDivisionSubjectsListActivity.class);
                launchConnectionDivisions.putExtra("activity_title", teacherName + "'s divisions and subjects");
                launchConnectionDivisions.putExtra("teacher_id", teacherId);
                launchConnectionDivisions.putExtra("teacher_name", teacherName);
                launchConnectionDivisions.putExtra("teacher_abb", teacherAbb);
                launchConnectionDivisions.putExtra("teacher_has_image", teacherHasImage);
                launchConnectionDivisions.putExtra("teacher_image_link", teacherImageLink);
                startActivity(launchConnectionDivisions);
                drawerLayout.closeDrawer(navigationViewSideMenu, true);
                return true;

            case R.id.connection_subjects:
                Intent launchConnectionSubjects = new Intent(this, TeacherSubjectsListActivity.class);
                launchConnectionSubjects.putExtra("activity_title", teacherName + "'s subjects");
                launchConnectionSubjects.putExtra("teacher_id", teacherId);
                launchConnectionSubjects.putExtra("teacher_name", teacherName);
                launchConnectionSubjects.putExtra("teacher_abb", teacherAbb);
                launchConnectionSubjects.putExtra("teacher_has_image", teacherHasImage);
                launchConnectionSubjects.putExtra("teacher_image_link", teacherImageLink);
                startActivity(launchConnectionSubjects);
                drawerLayout.closeDrawer(navigationViewSideMenu, true);
                return true;

            case R.id.connection_subordinates:
                Intent launchConnectionSubordinates = new Intent(this, EmployeeSubordinatesListActivity.class);
                launchConnectionSubordinates.putExtra("activity_title", teacherName + "'s subordinates");
                launchConnectionSubordinates.putExtra("employee_user_account_id", teacherId);
                launchConnectionSubordinates.putExtra("employee_user_account_type", "teacher");
                launchConnectionSubordinates.putExtra("employee_name", teacherName);
                launchConnectionSubordinates.putExtra("employee_abb", teacherAbb);
                launchConnectionSubordinates.putExtra("employee_has_image", teacherHasImage);
                launchConnectionSubordinates.putExtra("employee_image_link", teacherImageLink);
                startActivity(launchConnectionSubordinates);
                drawerLayout.closeDrawer(navigationViewSideMenu, true);
                return true;

            case R.id.connection_salaries:
                Intent launchConnectionSalaries = new Intent(this, SalaryListActivity.class);
                launchConnectionSalaries.putExtra("select_id", employeeId);
                launchConnectionSalaries.putExtra("is_released", 0);
                launchConnectionSalaries.putExtra("is_uploaded", 0);
                launchConnectionSalaries.putExtra("activity_title",
                        "Salaries of "+teacherFirstName+" "+teacherLastName);
                launchConnectionSalaries.putExtra("type", "employee");
                startActivity(launchConnectionSalaries);
                drawerLayout.closeDrawer(navigationViewSideMenu, true);
                return true;

            case R.id.connection_documents:
                Intent launchConnectionDocuments = new Intent(this, EmployeeStudentDocumentsListActivity.class);
                launchConnectionDocuments.putExtra("document_user_id", employeeId);
                launchConnectionDocuments.putExtra("activity_title", "Documents of "+teacherFirstName+" "+teacherLastName);
                launchConnectionDocuments.putExtra("is_student", 0);
                launchConnectionDocuments.putExtra("user_name", teacherFirstName+" "+teacherLastName);
                startActivity(launchConnectionDocuments);
                drawerLayout.closeDrawer(navigationViewSideMenu, true);
                return true;
        }
        
        return false;
    }

    private void navigationViewToApplyFontTo(NavigationView navigationView) {
        Menu m = navigationView.getMenu();
        for (int i = 0; i < m.size(); i++) {
            MenuItem mi = m.getItem(i);
            //for applying a font to subMenu ...
            SubMenu subMenu = mi.getSubMenu();
            if (subMenu != null && subMenu.size() > 0) {
                for (int j = 0; j < subMenu.size(); j++) {
                    MenuItem subMenuItem = subMenu.getItem(j);
                    applyFontToMenuItem(subMenuItem);
                }
            }
            //the method to apply font
            applyFontToMenuItem(mi);
        }
    }

    private void applyFontToMenuItem(MenuItem mi) {
        Typeface font;
        font = mTypefaceHeading;
        SpannableString mNewTitle = new SpannableString(mi.getTitle());
        mNewTitle.setSpan(new CustomTypefaceSpan("", font), 0, mNewTitle.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE);
        mi.setTitle(mNewTitle);
    }
}
