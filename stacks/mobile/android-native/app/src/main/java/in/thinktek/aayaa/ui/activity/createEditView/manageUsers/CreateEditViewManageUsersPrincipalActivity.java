package in.thinktek.aayaa.ui.activity.createEditView.manageUsers;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PRINCIPAL_CREATE_UPDATE_PRINCIPAL_EMPLOYEE_MEDICAL_INFORMATION;
import static in.thinktek.aayaa.tools.AppConstants.PRINCIPAL_GET_INDIVIDUAL_PRINCIPAL;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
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
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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
import in.thinktek.aayaa.model.individual.manageUsers.IndividualPrincipalModel;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualPrincipalObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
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

public class CreateEditViewManageUsersPrincipalActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageUsersPrincipalActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName, textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain, linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabSubordinates, fabSalaries, fabDocuments;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false, imageSelectionTypeSquare = true,
            supervisorSelected = false;
    private String type = "create", activityTitle, principalImageLink = "", principalFirstName = "",
            principalMiddleName = "", principalLastName = "", principalAbb = "", principalDateOfBirth = "",
            principalPhoneNumber = "", principalEmailAddress = "", principalLocalAddress = "", principalJobTitle = "",
            principalQualification = "", principalBio = "", principalEmployedSince = "", principalDoctorName = "",
            principalDoctorPhoneNumber = "", principalAllergies = "", principalSpecialNeeds = "", principalEmergencyContactName = "",
            principalEmergencyContactPhoneNumber = "", employeeRegId = "", shiftStartTime = "",
            shiftEndTime = "", numberOfWorkingHours = "", employeeSex = "",
            principalBloodGroup = "NA", supervisorUserSubAccountType = "", principalName = "", skypeId = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "", schoolName = "", schoolAbb = "",
            schoolImageLink = "", supervisorEmployeeUserAbb = "", supervisorEmployeeUserImageLink = "",
            supervisorEmployeeUserName = "", principalMessageTitle = "",
            principalMessage = "", principalMessageDescription = "",
            principalUserSubAccountType = "Principal";
    int createdByHasImage = 0, principalHasImage = 0, principalReceiveSmsNotification = 0,
            principalActivateApp = 0, bioIsPublic = 0, principalMedicalInformationIsUploaded = 0,
            enableAutoAttendance = 0, hasHourlyAttendance = 0, hasPerformanceReviews = 0,
            hasSupervisor = 0, supervisorEmployeeId = 0, principalId = 0,employeeId = 0,
            schoolId = 0, schoolHasImage = 0, supervisorEmployeeUserHasImage = 0;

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
    TextInputLayout textInputLayoutPrincipalDateOfBirth;
    EditText editTextPrincipalDateOfBirth;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    TextInputLayout textInputLayoutLocalAddress;
    EditText editTextLocalAddress;
    TextInputLayout textInputLayoutSkypeId;
    EditText editTextSkypeId;

    CardView cardViewProfileSettings;
    CheckBox checkBoxPrincipalReceiveSmsNotification;
    CheckBox checkBoxPrincipalActivateApp;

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
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutMessage;
    EditText editTextMessage;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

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

        setContentView(R.layout.activity_create_edit_view_manage_users_principal);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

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
        textInputLayoutPrincipalDateOfBirth = findViewById(R.id.text_input_layout_principal_date_of_birth);
        editTextPrincipalDateOfBirth = findViewById(R.id.edit_text_principal_date_of_birth);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        textInputLayoutLocalAddress = findViewById(R.id.text_input_layout_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);

        cardViewProfileSettings = findViewById(R.id.card_view_profile_settings);
        checkBoxPrincipalReceiveSmsNotification = findViewById(R.id.check_box_principal_receive_sms_notification);
        checkBoxPrincipalActivateApp = findViewById(R.id.check_box_principal_activate_app);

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
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutMessage = findViewById(R.id.text_input_layout_message);
        editTextMessage = findViewById(R.id.edit_text_message);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewMedicalInformation = findViewById(R.id.card_view_medical_information);
        linearLayoutMainMedicalInformation = findViewById(R.id.linear_layout_main_medical_information);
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
        fabSubordinates = findViewById(R.id.fab_subordinates);
        fabSalaries = findViewById(R.id.fab_salaries);
        fabDocuments = findViewById(R.id.fab_documents);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;
        } else {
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


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (principalHasImage == 0) {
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
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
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
            editTextAbb.setHint("Principal abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Principal abbreviation");
        }

        textInputLayoutPrincipalDateOfBirth.setCounterEnabled(true);
        textInputLayoutPrincipalDateOfBirth.setErrorEnabled(true);
        textInputLayoutPrincipalDateOfBirth.setCounterMaxLength(10);
        textInputLayoutPrincipalDateOfBirth.setTypeface(mTypefaceHeading);

        editTextPrincipalDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextPrincipalDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPrincipalDateOfBirth.setHint("");
            editTextPrincipalDateOfBirth.setHint("Principal date of birth");
            editTextPrincipalDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPrincipalDateOfBirth.setHint("");
            textInputLayoutPrincipalDateOfBirth.setHint("Principal date of birth");
        }

        editTextPrincipalDateOfBirth.setOnClickListener(new View.OnClickListener() {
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

                                editTextPrincipalDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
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
        checkBoxPrincipalReceiveSmsNotification.setText("Principal can receive sms notifications");
        checkBoxPrincipalReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxPrincipalReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxPrincipalReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    principalReceiveSmsNotification = 1;
                } else {
                    principalReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxPrincipalActivateApp.setText("Activate app for principal");
        checkBoxPrincipalActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxPrincipalActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxPrincipalActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    principalActivateApp = 1;
                } else {
                    principalActivateApp = 0;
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

                startYear = 1988;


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

        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(500);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Principal's message title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Principal's message title");
        }

        textInputLayoutMessage.setCounterEnabled(true);
        textInputLayoutMessage.setErrorEnabled(true);
        textInputLayoutMessage.setCounterMaxLength(500);
        textInputLayoutMessage.setTypeface(mTypefaceHeading);

        editTextMessage.setTypeface(mTypefaceSubHeading);
        editTextMessage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMessage.setHint("");
            editTextMessage.setHint("Principal's message body");
            editTextMessage.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMessage.setHint("");
            textInputLayoutMessage.setHint("Principal's message body");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(2000);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Principal's message description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Principal's message description");
        }

        cardViewMedicalInformation.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxMedicalInformationIsUploaded.setText("Principal medical information is uploaded");
        checkBoxMedicalInformationIsUploaded.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxMedicalInformationIsUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxMedicalInformationIsUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    principalMedicalInformationIsUploaded = 1;
                    AnimationHelper.expand(linearLayoutMedicalInformation);
                } else {
                    principalMedicalInformationIsUploaded = 0;
                    AnimationHelper.collapse(linearLayoutMedicalInformation);
                }
            }
        });

        textViewBloodGroupTag.setText("Blood group");
        textViewBloodGroupTag.setTypeface(mTypefaceSubHeading);
        textViewBloodGroupTag.setTextColor(ContextCompat.getColor(textViewBloodGroupTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutDoctorName.setCounterEnabled(true);
        textInputLayoutDoctorName.setErrorEnabled(true);
        textInputLayoutDoctorName.setCounterMaxLength(150);
        textInputLayoutDoctorName.setTypeface(mTypefaceHeading);

        editTextDoctorName.setTypeface(mTypefaceSubHeading);
        editTextDoctorName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorName.setHint("");
            editTextDoctorName.setHint("School doctor name");
            editTextDoctorName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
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
                intent.putExtra("activity_title", "Select supervisor");
                intent.putExtra("select", "employee");
                intent.putExtra("type","supervisor_for_principal");
                intent.putExtra("id",principalId);
                startActivityForResult(intent, REQUEST_SELECT_EMPLOYEE);
            }
        });


        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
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
                        } else if (editTextPrincipalDateOfBirth.getText().toString().equalsIgnoreCase("")) {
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
                            setSnackbar("Local address cannot be more than 500 characters", "alert");
                        } else if (editTextSkypeId.getText().length() > 250) {
                            setSnackbar("Skype id cannot be more than 250 characters", "alert");
                        } else if (principalHasImage > 0 && principalImageLink.equalsIgnoreCase("")) {
                            setSnackbar("Please select an image for the teacher", "alert");
                        } else if (checkBoxHasSupervisor.isChecked() && supervisorEmployeeId == 0) {
                            setSnackbar("Please select a supervisor", "alert");
                        } else if (checkBoxHasSupervisor.isChecked() && !supervisorSelected) {
                            setSnackbar("Please select a supervisor", "alert");
                        } else if (bioIsPublic > 0 && editTextJobTitle.getText().length() > 150) {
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
                        } else if (bioIsPublic > 0 && editTextTitle.getText().length() > 500) {
                            setSnackbar("Principal's message title cannot be more than 500 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Principal's message title cannot be blank ", "alert");
                        } else if (bioIsPublic > 0 && editTextMessage.getText().length() > 500) {
                            setSnackbar("Principal's message cannot be more than 500 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextMessage.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Principal's message cannot be blank ", "alert");
                        } else if (bioIsPublic > 0 && editTextDescription.getText().length() > 2000) {
                            setSnackbar("Principal's message description cannot be more than 2000 characters", "alert");
                        } else if (bioIsPublic > 0 && editTextDescription.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Principal's message description cannot be blank ", "alert");
                        } else if (editTextEmployeeRegId.getText().length() > 150) {
                            setSnackbar("Employee registration id cannot be more than 150 characters", "alert");
                        } else if (editTextEmployeeRegId.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee registration id cannot be blank ", "alert");
                        } else if (editTextShiftStartingTime.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee shift starting time cannot be blank ", "alert");
                        } else if (editTextShiftEndingTime.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee shift ending cannot be blank ", "alert");
                        } else if (editTextNumberOfWorkingHours.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee number of working hours cannot be blank ", "alert");
                        } else {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewManageUsersPrincipalActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                if (type.equalsIgnoreCase("create")) {
                                    progressDialog.setTitle("Creating new principal");
                                } else {
                                    progressDialog.setTitle("Updating principal");
                                }
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                principalFirstName = editTextFirstName.getText().toString();
                                principalMiddleName = editTextMiddleName.getText().toString();
                                principalLastName = editTextLastName.getText().toString();
                                principalAbb = editTextAbb.getText().toString();
                                principalDateOfBirth = editTextPrincipalDateOfBirth.getText().toString();
                                principalPhoneNumber = editTextPhoneNumber.getText().toString();
                                principalEmailAddress = editTextEmailAddress.getText().toString();
                                principalLocalAddress = editTextLocalAddress.getText().toString();
                                skypeId = editTextSkypeId.getText().toString();

                                principalJobTitle = editTextJobTitle.getText().toString();
                                principalQualification = editTextQualification.getText().toString();
                                principalBio = editTextBio.getText().toString();
                                principalEmployedSince = editTextEmployedSince.getText().toString();

                                principalMessageTitle = editTextTitle.getText().toString();
                                principalMessage = editTextMessage.getText().toString();
                                principalMessageDescription = editTextDescription.getText().toString();

                                principalDoctorName = editTextDoctorName.getText().toString();
                                principalDoctorPhoneNumber = editTextDoctorPhoneNumber.getText().toString();
                                principalAllergies = editTextAllergies.getText().toString();
                                principalSpecialNeeds = editTextSpecialNeeds.getText().toString();
                                principalEmergencyContactName = editTextEmergencyContactName.getText().toString();
                                principalEmergencyContactPhoneNumber = editTextEmergencyContactPhoneNumber.getText().toString();

                                employeeRegId = editTextEmployeeRegId.getText().toString();
                                shiftStartTime = editTextShiftStartingTime.getText().toString();
                                shiftEndTime = editTextShiftEndingTime.getText().toString();
                                numberOfWorkingHours = editTextNumberOfWorkingHours.getText().toString();

                                if (checkBoxHasImage.isChecked()) {
                                    principalHasImage = 1;
                                    principalImageLink = principalImageLink;
                                } else {
                                    principalHasImage = 0;
                                    principalImageLink = "";
                                }

                                if (checkBoxDelete.isChecked()) {
                                    isDeleted = 1;
                                } else {
                                    isDeleted = 0;
                                }

                                if (checkBoxPrincipalReceiveSmsNotification.isChecked()) {
                                    principalReceiveSmsNotification = 1;
                                } else {
                                    principalReceiveSmsNotification = 0;
                                }

                                if (checkBoxPrincipalActivateApp.isChecked()) {
                                    principalActivateApp = 1;
                                } else {
                                    principalActivateApp = 0;
                                }

                                if (checkBoxIsPublic.isChecked()) {
                                    bioIsPublic = 1;
                                } else {
                                    bioIsPublic = 0;
                                }

                                if (checkBoxMedicalInformationIsUploaded.isChecked()) {
                                    principalMedicalInformationIsUploaded = 1;
                                } else {
                                    principalMedicalInformationIsUploaded = 0;
                                }

                                if (checkBoxEnableAutoAttendance.isChecked()) {
                                    enableAutoAttendance = 1;
                                } else {
                                    enableAutoAttendance = 0;
                                }

                                if (checkBoxHasHourlyAttendance.isChecked()) {
                                    hasHourlyAttendance = 1;
                                } else {
                                    hasHourlyAttendance = 0;
                                }

                                if (checkBoxHasPerformanceReviews.isChecked()) {
                                    hasPerformanceReviews = 1;
                                } else {
                                    hasPerformanceReviews = 0;
                                }

                                if (spinnerEmployeeSex.getSelectedItemPosition() > 0) {
                                    employeeSex = "female";
                                } else {
                                    employeeSex = "male";
                                }

                                principalBloodGroup = General.getBloodGroupFromAdapterPosition(spinnerBloodGroup.getSelectedItemPosition());

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = URL_API + PRINCIPAL_CREATE_UPDATE_PRINCIPAL_EMPLOYEE_MEDICAL_INFORMATION;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response PRINCIPAL_CREATE_UPDATE_PRINCIPAL_EMPLOYEE_MEDICAL_INFORMATION " + response);
                                            fabSend.setEnabled(true);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        if(type.equalsIgnoreCase("create")){
                                                            setSnackbar("Principal has been created","info");
                                                        }else{
                                                            setSnackbar("Principal has been updated","info");
                                                        }
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        if(type.equalsIgnoreCase("create")) {
                                                            setSnackbar("Unable to create principal. Please try again", "alert");
                                                        }else{
                                                            setSnackbar("Unable to update principal. Please try again", "alert");
                                                        }
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                if(type.equalsIgnoreCase("create")) {
                                                    setSnackbar("Unable to create principal. Please try again", "alert");
                                                }else{
                                                    setSnackbar("Unable to update principal. Please try again", "alert");
                                                }
                                                progressDialog.dismiss();
                                                Log.d(TAG, "E R R O R - Response Empty ");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            if(type.equalsIgnoreCase("create")) {
                                                setSnackbar("Unable to create principal. Please try again", "alert");
                                            }else{
                                                setSnackbar("Unable to create principal. Please try again", "alert");
                                            }progressDialog.dismiss();
                                            error.printStackTrace();
                                            Log.d(TAG, "E R R O R - VolleyError error "+error.toString());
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
                                            params.put("principal_id", String.valueOf(principalId));
                                            params.put("principal_user_sub_account_type", principalUserSubAccountType);
                                            params.put("principal_has_image", String.valueOf(principalHasImage));
                                            params.put("principal_image_link", principalImageLink);
                                            params.put("principal_first_name", principalFirstName);
                                            params.put("principal_middle_name", principalMiddleName);
                                            params.put("principal_last_name", principalLastName);
                                            params.put("principal_abb", principalAbb);
                                            params.put("principal_email_address", principalEmailAddress);
                                            params.put("principal_phone_number", principalPhoneNumber);
                                            params.put("principal_local_address", principalLocalAddress);
                                            params.put("skype_id", skypeId);
                                            params.put("principal_receive_sms_notification", String.valueOf(principalReceiveSmsNotification));
                                            params.put("principal_activate_app", String.valueOf(principalActivateApp));
                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("is_public", String.valueOf(bioIsPublic));

                                            params.put("principal_job_title", principalJobTitle);
                                            params.put("principal_qualification", principalQualification);
                                            params.put("principal_bio", principalBio);
                                            params.put("principal_since", principalEmployedSince);
                                            params.put("principal_title", principalMessageTitle);
                                            params.put("principal_message", principalMessage);
                                            params.put("principal_description", principalMessageDescription);

                                            params.put("medical_information_is_uploaded", String.valueOf(principalMedicalInformationIsUploaded));
                                            params.put("family_doctor_name", principalDoctorName);
                                            params.put("family_doctor_phone_number", principalDoctorPhoneNumber);
                                            params.put("blood_group", principalBloodGroup);
                                            params.put("allergies", principalAllergies);
                                            params.put("special_needs", principalSpecialNeeds);
                                            params.put("emergency_contact_name", principalEmergencyContactName);
                                            params.put("emergency_contact_number", principalEmergencyContactPhoneNumber);

                                            params.put("employee_reg_id", employeeRegId);
                                            params.put("shift_start_time", shiftStartTime);
                                            params.put("shift_end_time", shiftEndTime);
                                            params.put("number_of_working_hours", numberOfWorkingHours);
                                            params.put("enable_auto_attendance", String.valueOf(enableAutoAttendance));
                                            params.put("has_hourly_attendance", String.valueOf(hasHourlyAttendance));
                                            params.put("has_performance_reviews", String.valueOf(hasPerformanceReviews));
                                            params.put("employee_sex", employeeSex);
                                            params.put("date_of_birth", principalDateOfBirth);

                                            params.put("has_supervisor", String.valueOf(hasSupervisor));
                                            params.put("supervisor_employee_id", String.valueOf(supervisorEmployeeId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "principal_id " + String.valueOf(principalId));
                                            Log.d(TAG, "principal_user_sub_account_type " + principalUserSubAccountType);
                                            Log.d(TAG, "principal_has_image " + String.valueOf(principalHasImage));
                                            Log.d(TAG, "principal_image_link " + principalImageLink);
                                            Log.d(TAG, "principal_first_name " + principalFirstName);
                                            Log.d(TAG, "principal_middle_name " + principalMiddleName);
                                            Log.d(TAG, "principal_last_name " + principalLastName);
                                            Log.d(TAG, "principal_abb " + principalAbb);
                                            Log.d(TAG, "principal_email_address " + principalEmailAddress);
                                            Log.d(TAG, "principal_phone_number " + principalPhoneNumber);
                                            Log.d(TAG, "principal_local_address " + principalLocalAddress);
                                            Log.d(TAG,"skype_id" + skypeId);
                                            Log.d(TAG, "principal_receive_sms_notification " + String.valueOf(principalReceiveSmsNotification));
                                            Log.d(TAG, "principal_activate_app " + String.valueOf(principalActivateApp));
                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

                                            Log.d(TAG, "is_public " + String.valueOf(bioIsPublic));
                                            Log.d(TAG, "principal_job_title " + principalJobTitle);
                                            Log.d(TAG, "principal_qualification " + principalQualification);
                                            Log.d(TAG, "principal_bio " + principalBio);
                                            Log.d(TAG, "principal_since " + principalEmployedSince);

                                            Log.d(TAG, "medical_information_is_uploaded " + String.valueOf(principalMedicalInformationIsUploaded));
                                            Log.d(TAG, "family_doctor_name " + principalDoctorName);
                                            Log.d(TAG, "family_doctor_phone_number " + principalDoctorPhoneNumber);
                                            Log.d(TAG, "blood_group " + principalBloodGroup);
                                            Log.d(TAG, "allergies " + principalAllergies);
                                            Log.d(TAG, "special_needs " + principalSpecialNeeds);
                                            Log.d(TAG, "emergency_contact_name " + principalEmergencyContactName);
                                            Log.d(TAG, "emergency_contact_number " + principalEmergencyContactPhoneNumber);

                                            Log.d(TAG, "employee_reg_id " + employeeRegId);
                                            Log.d(TAG, "shift_start_time " + shiftStartTime);
                                            Log.d(TAG, "shift_end_time " + shiftEndTime);
                                            Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);
                                            Log.d(TAG, "enable_auto_attendance " + String.valueOf(enableAutoAttendance));
                                            Log.d(TAG, "has_hourly_attendance " + String.valueOf(hasHourlyAttendance));
                                            Log.d(TAG, "has_performance_reviews " + String.valueOf(hasPerformanceReviews));
                                            Log.d(TAG, "employee_sex " + employeeSex);
                                            Log.d(TAG, "date_of_birth " + principalDateOfBirth);

                                            Log.d(TAG, "has_supervisor " + String.valueOf(hasSupervisor));
                                            Log.d(TAG, "supervisor_employee_id " + String.valueOf(supervisorEmployeeId));
                                            return params;
                                        }
                                    };

                                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                                        @Override
                                        public int getCurrentTimeout() {
                                            Log.d(TAG, "getCurrentTimeout called");
                                            return VOLLEY_TIME_OUT_20_SECONDS;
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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
                                            fabSend.setEnabled(true);

                                            Log.d(TAG, "Response PRINCIPAL_CREATE_UPDATE_PRINCIPAL_EMPLOYEE_MEDICAL_INFORMATION " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        if(type.equalsIgnoreCase("create")){
                                                            setSnackbar("Principal has been created","info");
                                                        }else{
                                                            setSnackbar("Principal has been updated","info");
                                                        }
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        if(type.equalsIgnoreCase("create")) {
                                                            setSnackbar("Unable to create principal. Please try again", "alert");
                                                        }else{
                                                            setSnackbar("Unable to update principal. Please try again", "alert");
                                                        }
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                if(type.equalsIgnoreCase("create")) {
                                                    setSnackbar("Unable to create principal. Please try again", "alert");
                                                }else{
                                                    setSnackbar("Unable to update principal. Please try again", "alert");
                                                }
                                                progressDialog.dismiss();
                                                Log.d(TAG, "E R R O R - Response Empty ");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            if(type.equalsIgnoreCase("create")) {
                                                setSnackbar("Unable to create principal. Please try again", "alert");
                                            }else{
                                                setSnackbar("Unable to create principal. Please try again", "alert");
                                            }progressDialog.dismiss();
                                            error.printStackTrace();
                                            Log.d(TAG, "E R R O R - VolleyError error "+error.toString());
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
                                            params.put("principal_id", String.valueOf(principalId));
                                            params.put("principal_user_sub_account_type", principalUserSubAccountType);
                                            params.put("principal_has_image", String.valueOf(principalHasImage));
                                            params.put("principal_image_link", principalImageLink);
                                            params.put("principal_first_name", principalFirstName);
                                            params.put("principal_middle_name", principalMiddleName);
                                            params.put("principal_last_name", principalLastName);
                                            params.put("principal_abb", principalAbb);
                                            params.put("principal_email_address", principalEmailAddress);
                                            params.put("principal_phone_number", principalPhoneNumber);
                                            params.put("principal_local_address", principalLocalAddress);
                                            params.put("skype_id", skypeId);
                                            params.put("principal_receive_sms_notification", String.valueOf(principalReceiveSmsNotification));
                                            params.put("principal_activate_app", String.valueOf(principalActivateApp));
                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("is_public", String.valueOf(bioIsPublic));

                                            params.put("principal_job_title", principalJobTitle);
                                            params.put("principal_qualification", principalQualification);
                                            params.put("principal_bio", principalBio);
                                            params.put("principal_since", principalEmployedSince);
                                            params.put("principal_title", principalMessageTitle);
                                            params.put("principal_message", principalMessage);
                                            params.put("principal_description", principalMessageDescription);

                                            params.put("medical_information_is_uploaded", String.valueOf(principalMedicalInformationIsUploaded));
                                            params.put("family_doctor_name", principalDoctorName);
                                            params.put("family_doctor_phone_number", principalDoctorPhoneNumber);
                                            params.put("blood_group", principalBloodGroup);
                                            params.put("allergies", principalAllergies);
                                            params.put("special_needs", principalSpecialNeeds);
                                            params.put("emergency_contact_name", principalEmergencyContactName);
                                            params.put("emergency_contact_number", principalEmergencyContactPhoneNumber);

                                            params.put("employee_reg_id", employeeRegId);
                                            params.put("shift_start_time", shiftStartTime);
                                            params.put("shift_end_time", shiftEndTime);
                                            params.put("number_of_working_hours", numberOfWorkingHours);
                                            params.put("enable_auto_attendance", String.valueOf(enableAutoAttendance));
                                            params.put("has_hourly_attendance", String.valueOf(hasHourlyAttendance));
                                            params.put("has_performance_reviews", String.valueOf(hasPerformanceReviews));
                                            params.put("employee_sex", employeeSex);
                                            params.put("date_of_birth", principalDateOfBirth);

                                            params.put("has_supervisor", String.valueOf(hasSupervisor));
                                            params.put("supervisor_employee_id", String.valueOf(supervisorEmployeeId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "principal_id " + String.valueOf(principalId));
                                            Log.d(TAG, "principal_user_sub_account_type " + principalUserSubAccountType);
                                            Log.d(TAG, "principal_has_image " + String.valueOf(principalHasImage));
                                            Log.d(TAG, "principal_image_link " + principalImageLink);
                                            Log.d(TAG, "principal_first_name " + principalFirstName);
                                            Log.d(TAG, "principal_middle_name " + principalMiddleName);
                                            Log.d(TAG, "principal_last_name " + principalLastName);
                                            Log.d(TAG, "principal_abb " + principalAbb);
                                            Log.d(TAG, "principal_email_address " + principalEmailAddress);
                                            Log.d(TAG, "principal_phone_number " + principalPhoneNumber);
                                            Log.d(TAG, "principal_local_address " + principalLocalAddress);
                                            Log.d(TAG,"skype_id" + skypeId);
                                            Log.d(TAG, "principal_receive_sms_notification " + String.valueOf(principalReceiveSmsNotification));
                                            Log.d(TAG, "principal_activate_app " + String.valueOf(principalActivateApp));
                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

                                            Log.d(TAG, "is_public " + String.valueOf(bioIsPublic));
                                            Log.d(TAG, "principal_job_title " + principalJobTitle);
                                            Log.d(TAG, "principal_qualification " + principalQualification);
                                            Log.d(TAG, "principal_bio " + principalBio);
                                            Log.d(TAG, "principal_since " + principalEmployedSince);

                                            Log.d(TAG, "medical_information_is_uploaded " + String.valueOf(principalMedicalInformationIsUploaded));
                                            Log.d(TAG, "family_doctor_name " + principalDoctorName);
                                            Log.d(TAG, "family_doctor_phone_number " + principalDoctorPhoneNumber);
                                            Log.d(TAG, "blood_group " + principalBloodGroup);
                                            Log.d(TAG, "allergies " + principalAllergies);
                                            Log.d(TAG, "special_needs " + principalSpecialNeeds);
                                            Log.d(TAG, "emergency_contact_name " + principalEmergencyContactName);
                                            Log.d(TAG, "emergency_contact_number " + principalEmergencyContactPhoneNumber);

                                            Log.d(TAG, "employee_reg_id " + employeeRegId);
                                            Log.d(TAG, "shift_start_time " + shiftStartTime);
                                            Log.d(TAG, "shift_end_time " + shiftEndTime);
                                            Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);
                                            Log.d(TAG, "enable_auto_attendance " + String.valueOf(enableAutoAttendance));
                                            Log.d(TAG, "has_hourly_attendance " + String.valueOf(hasHourlyAttendance));
                                            Log.d(TAG, "has_performance_reviews " + String.valueOf(hasPerformanceReviews));
                                            Log.d(TAG, "employee_sex " + employeeSex);
                                            Log.d(TAG, "date_of_birth " + principalDateOfBirth);

                                            Log.d(TAG, "has_supervisor " + String.valueOf(hasSupervisor));
                                            Log.d(TAG, "supervisor_employee_id " + String.valueOf(supervisorEmployeeId));
                                            return params;
                                        }
                                    };

                                    stringRequest.setRetryPolicy(new RetryPolicy() {
                                        @Override
                                        public int getCurrentTimeout() {
                                            Log.d(TAG, "getCurrentTimeout called");
                                            return VOLLEY_TIME_OUT_20_SECONDS;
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });
                                    MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                                }
                            } else {
                                noInternetError();
                            }
                        }
                    } else {
                        finish();
                    }
                } else {
                    finish();
                }
            }
        });

        fabSubordinates.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSubordinates.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchConnectionSubordinates = new Intent(view.getContext(), EmployeeSubordinatesListActivity.class);
                launchConnectionSubordinates.putExtra("activity_title", principalName + "'s subordinates");
                launchConnectionSubordinates.putExtra("employee_user_account_id", principalId);
                launchConnectionSubordinates.putExtra("employee_user_account_type", "principal");
                launchConnectionSubordinates.putExtra("employee_name", principalName);
                launchConnectionSubordinates.putExtra("employee_abb", principalAbb);
                launchConnectionSubordinates.putExtra("employee_has_image", principalHasImage);
                launchConnectionSubordinates.putExtra("employee_image_link", principalImageLink);
                startActivity(launchConnectionSubordinates);
            }
        });

        fabSalaries.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent("Guest")));
        fabSalaries.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,ColorProvider.ColorAccent("Guest"))));
        fabSalaries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), SalaryListActivity.class);
                launchNewIntent.putExtra("select_id", employeeId);
                launchNewIntent.putExtra("is_released", 0);
                launchNewIntent.putExtra("is_uploaded", 0);
                launchNewIntent.putExtra("activity_title", "Salaries of "+principalFirstName+" "+principalLastName);
                launchNewIntent.putExtra("type", "employee");
                startActivity(launchNewIntent);
            }
        });

        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit) {
                    canEdit = false;
                    setSnackbar("Editing disabled", "info");
                    fabDocuments.show();
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                    fabDocuments.hide();
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        fabDocuments.setBackgroundColor(ContextCompat.getColor(this,ColorProvider.ColorPrimary("Principal")));
        fabDocuments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchConnectionDocuments = new Intent(view.getContext(), EmployeeStudentDocumentsListActivity.class);
                launchConnectionDocuments.putExtra("document_user_id", employeeId);
                launchConnectionDocuments.putExtra("activity_title", "Documents of "+principalFirstName+" "+principalLastName);
                launchConnectionDocuments.putExtra("is_student", 0);
                launchConnectionDocuments.putExtra("user_name", principalFirstName+" "+principalLastName);

                view.getContext().startActivity(launchConnectionDocuments);
            }
        });

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a principal";
        } else {
            /*Get individual principal*/
            principalId = getIntent().getIntExtra("principal_id", 0);
            principalName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + principalName;
            if (principalId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewManageUsersPrincipalActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching principal details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + PRINCIPAL_GET_INDIVIDUAL_PRINCIPAL;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response PRINCIPAL_GET_INDIVIDUAL_PRINCIPAL " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get principal details. Please try again", "info");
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

                            params.put("principal_id", String.valueOf(principalId));
                            Log.d(TAG, "principal_id " + String.valueOf(principalId));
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
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response PRINCIPAL_GET_INDIVIDUAL_PRINCIPAL " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get principal details. Please try again", "info");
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

                            params.put("principal_id", String.valueOf(principalId));
                            Log.d(TAG, "principal_id " + String.valueOf(principalId));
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
            } else {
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
                    fabSubordinates.setVisibility(GONE);
                    fabSalaries.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.setVisibility(GONE);
                        fabSubordinates.setVisibility(GONE);
                        fabSalaries.setVisibility(GONE);
                    }else if (type.equalsIgnoreCase("update")){
                        fabEdit.setVisibility(VISIBLE);
                        fabSubordinates.setVisibility(VISIBLE);
                        fabSalaries.setVisibility(VISIBLE);
                    }else if (type.equalsIgnoreCase("edit")){
                        fabEdit.setVisibility(VISIBLE);
                        if(canEdit){
                            fabSubordinates.setVisibility(GONE);
                            fabSalaries.setVisibility(GONE);
                        }else{
                            fabSubordinates.setVisibility(VISIBLE);
                            fabSalaries.setVisibility(VISIBLE);
                        }
                    }else{
                        fabEdit.setVisibility(GONE);
                        fabSubordinates.setVisibility(GONE);
                        fabSalaries.setVisibility(GONE);
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void onResponseCall(Context context,String response){
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualPrincipalModel individualPrincipalModel;

        if (!response.isEmpty()) {
            IndividualPrincipalObjectModel individualPrincipalObjectModel = mGson.fromJson(response, IndividualPrincipalObjectModel.class);
            error = individualPrincipalObjectModel.isError();
            if(error){
                setSnackbar("Unable to get principal details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            }else{
                individualPrincipalModel = individualPrincipalObjectModel.getIndividualPrincipalModel();
                if (individualPrincipalModel != null) {
                    /*Set model variables and call setView*/
                    principalId = individualPrincipalModel.getPrincipalId();
                    employeeRegId = individualPrincipalModel.getEmployeeRegId();
                    shiftStartTime = individualPrincipalModel.getShiftStartTime();
                    shiftEndTime = individualPrincipalModel.getShiftEndTime();
                    numberOfWorkingHours = individualPrincipalModel.getNumberOfWorkingHours();

                    enableAutoAttendance = individualPrincipalModel.getEnableAutoAttendance();
                    hasHourlyAttendance = individualPrincipalModel.getHasHourlyAttendance();
                    hasPerformanceReviews = individualPrincipalModel.getHasPerformanceReviews();

                    hasSupervisor = individualPrincipalModel.getHasSupervisor();
                    supervisorEmployeeId = individualPrincipalModel.getSupervisorEmployeeId();
                    supervisorEmployeeUserName = individualPrincipalModel.getSupervisorEmployeeUserName();
                    supervisorEmployeeUserHasImage = individualPrincipalModel.getSupervisorEmployeeUserHasImage();
                    supervisorUserSubAccountType = individualPrincipalModel.getSupervisorEmployeeUserSubAccountType();
                    supervisorEmployeeUserImageLink = individualPrincipalModel.getSupervisorEmployeeUserImageLink();
                    supervisorEmployeeUserAbb = individualPrincipalModel.getSupervisorEmployeeUserAbb();

                    principalUserSubAccountType = individualPrincipalModel.getUserSubAccountType();

                    schoolId = individualPrincipalModel.getSchoolId();
                    schoolName = individualPrincipalModel.getSchoolName();
                    schoolAbb = individualPrincipalModel.getSchoolAbb();
                    schoolHasImage = individualPrincipalModel.getSchoolHasImage();
                    schoolImageLink = individualPrincipalModel.getSchoolImageLink();

                    principalMessageTitle = individualPrincipalModel.getPrincipalTitle();
                    principalMessage = individualPrincipalModel.getPrincipalMessage();
                    principalMessageDescription = individualPrincipalModel.getPrincipalDescription();

                    principalFirstName = individualPrincipalModel.getPrincipalFirstName();
                    principalMiddleName = individualPrincipalModel.getPrincipalMiddleName();
                    principalLastName = individualPrincipalModel.getPrincipalLastName();
                    principalAbb = individualPrincipalModel.getPrincipalAbb();
                    principalJobTitle = individualPrincipalModel.getPrincipalJobTitle();
                    principalHasImage = individualPrincipalModel.getPrincipalHasImage();
                    principalImageLink = individualPrincipalModel.getPrincipalImageLink();
                    principalPhoneNumber = individualPrincipalModel.getPrincipalPhoneNumber();
                    principalEmailAddress = individualPrincipalModel.getPrincipalEmailAddress();
                    principalLocalAddress = individualPrincipalModel.getPrincipalLocalAddress();
                    employeeSex = individualPrincipalModel.getEmployeeSex();

                    bioIsPublic = individualPrincipalModel.getIsPublic();
                    principalQualification = individualPrincipalModel.getPrincipalQualification();
                    principalBio = individualPrincipalModel.getPrincipalBio();
                    principalEmployedSince = individualPrincipalModel.getPrincipalSince();

                    principalMedicalInformationIsUploaded = individualPrincipalModel.getMedicalInformationIsUploaded();
                    principalDoctorName = individualPrincipalModel.getFamilyDoctorName();
                    principalDoctorPhoneNumber = individualPrincipalModel.getFamilyDoctorPhoneNumber();
                    principalBloodGroup = individualPrincipalModel.getBloodGroup();
                    principalAllergies = individualPrincipalModel.getAllergies();
                    principalSpecialNeeds = individualPrincipalModel.getSpecialNeeds();
                    principalEmergencyContactName = individualPrincipalModel.getEmergencyContactName();
                    principalEmergencyContactPhoneNumber = individualPrincipalModel.getEmergencyContactNumber();

                    principalReceiveSmsNotification = individualPrincipalModel.getPrincipalReceiveSmsNotification();
                    principalActivateApp = individualPrincipalModel.getPrincipalActivateApp();

                    isDeleted = individualPrincipalModel.getIsDeleted();
                    createdByName = individualPrincipalModel.getCreatedByUserName();
                    createdByHasImage = individualPrincipalModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualPrincipalModel.getCreatedByUserImageLink();
                    createdByAbb = individualPrincipalModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualPrincipalModel.getCreatedByUserSubAccountType();
                    createdByDate = individualPrincipalModel.getDateCreated();
                    createdByDateTag = individualPrincipalModel.getDateModified();

                    principalDateOfBirth = individualPrincipalModel.getDateOfBirth();
                    employeeId = individualPrincipalModel.getEmployeeId();
                    skypeId = individualPrincipalModel.getSkypeId();

                    if(hasSupervisor > 0){
                        supervisorSelected = true;
                    }else{
                        supervisorSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get principal details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get principal details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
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
            fabSubordinates.setVisibility(GONE);
            fabSalaries.setVisibility(GONE);
            fabDocuments.hide();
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
                fabSubordinates.setVisibility(VISIBLE);
                fabSalaries.setVisibility(VISIBLE);
            }else if (type.equalsIgnoreCase("edit")){
                fabEdit.setVisibility(VISIBLE);
                fabSubordinates.setVisibility(VISIBLE);
                fabSalaries.setVisibility(VISIBLE);
            }else{
                fabEdit.setVisibility(GONE);
                fabSubordinates.setVisibility(VISIBLE);
                fabSalaries.setVisibility(VISIBLE);
            }
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxPrincipalReceiveSmsNotification.setEnabled(true);
            checkBoxPrincipalActivateApp.setEnabled(true);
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
            textInputLayoutPrincipalDateOfBirth.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            textInputLayoutLocalAddress.setEnabled(true);
            textInputLayoutSkypeId.setEnabled(true);
            textInputLayoutJobTitle.setEnabled(true);
            textInputLayoutQualification.setEnabled(true);
            textInputLayoutBio.setEnabled(true);
            textInputLayoutEmployedSince.setEnabled(true);
            textInputLayoutTitle.setEnabled(true);
            textInputLayoutMessage.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);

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
            editTextPrincipalDateOfBirth.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            editTextLocalAddress.setEnabled(true);
            editTextSkypeId.setEnabled(true);
            editTextJobTitle.setEnabled(true);
            editTextQualification.setEnabled(true);
            editTextBio.setEnabled(true);
            editTextEmployedSince.setEnabled(true);
            editTextTitle.setEnabled(true);
            editTextMessage.setEnabled(true);
            editTextDescription.setEnabled(true);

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

            spinnerEmployeeSex.setEnabled(true);
            spinnerBloodGroup.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxPrincipalReceiveSmsNotification.setEnabled(false);
            checkBoxPrincipalActivateApp.setEnabled(false);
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
            textInputLayoutPrincipalDateOfBirth.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            textInputLayoutLocalAddress.setEnabled(false);
            textInputLayoutSkypeId.setEnabled(false);
            textInputLayoutJobTitle.setEnabled(false);
            textInputLayoutQualification.setEnabled(false);
            textInputLayoutBio.setEnabled(false);
            textInputLayoutEmployedSince.setEnabled(false);
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutMessage.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);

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
            editTextPrincipalDateOfBirth.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            editTextLocalAddress.setEnabled(false);
            editTextSkypeId.setEnabled(false);
            editTextJobTitle.setEnabled(false);
            editTextQualification.setEnabled(false);
            editTextBio.setEnabled(false);
            editTextEmployedSince.setEnabled(false);
            editTextTitle.setEnabled(false);
            editTextMessage.setEnabled(false);
            editTextDescription.setEnabled(false);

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

            spinnerEmployeeSex.setEnabled(false);
            spinnerBloodGroup.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!principalFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(principalFirstName);
        }

        if (!principalMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(principalMiddleName);
        }

        if (!principalLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(principalLastName);
        }

        if (!principalAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(principalAbb);
        }

        if (!principalDateOfBirth.equalsIgnoreCase("")) {
            editTextPrincipalDateOfBirth.setText(principalDateOfBirth);
        }

        if (!principalPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(principalPhoneNumber);
        }

        if (!principalEmailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(principalEmailAddress);
        }

        if (!principalLocalAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(principalLocalAddress);
        }

        if (!skypeId.equalsIgnoreCase("")) {
            editTextSkypeId.setText(skypeId);
        }


        if (!principalJobTitle.equalsIgnoreCase("")) {
            editTextJobTitle.setText(principalJobTitle);
        }

        if (!principalQualification.equalsIgnoreCase("")) {
            editTextQualification.setText(principalQualification);
        }

        if (!principalBio.equalsIgnoreCase("")) {
            editTextBio.setText(principalBio);
        }

        if (!principalEmployedSince.equalsIgnoreCase("")) {
            editTextEmployedSince.setText(principalEmployedSince);
        }

        if (!principalMessageTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(principalMessageTitle);
        }

        if (!principalMessage.equalsIgnoreCase("")) {
            editTextMessage.setText(principalMessage);
        }

        if (!principalMessageDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(principalMessageDescription);
        }


        if (!principalDoctorName.equalsIgnoreCase("")) {
            editTextDoctorName.setText(principalDoctorName);
        }

        if (!principalDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextDoctorPhoneNumber.setText(principalDoctorPhoneNumber);
        }

        if (!principalAllergies.equalsIgnoreCase("")) {
            editTextAllergies.setText(principalAllergies);
        }

        if (!principalSpecialNeeds.equalsIgnoreCase("")) {
            editTextSpecialNeeds.setText(principalSpecialNeeds);
        }

        if (!principalEmergencyContactName.equalsIgnoreCase("")) {
            editTextEmergencyContactName.setText(principalEmergencyContactName);
        }

        if (!principalDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextEmergencyContactPhoneNumber.setText(principalDoctorPhoneNumber);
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


        if (principalHasImage > 0) {
            checkBoxHasImage.setChecked(true);
        } else {
            checkBoxHasImage.setChecked(false);
        }

        if (supervisorSelected) {
            AnimationHelper.expand(linearLayoutMainSupervisor);
            buttonSelectSupervisor.setText("Change supervisor");
        } else {
            AnimationHelper.collapse(linearLayoutMainSupervisor);
            buttonSelectSupervisor.setText("Select supervisor");
        }

        if (principalReceiveSmsNotification > 0) {
            checkBoxPrincipalReceiveSmsNotification.setChecked(true);
        } else {
            checkBoxPrincipalReceiveSmsNotification.setChecked(false);
        }

        if (principalActivateApp > 0) {
            checkBoxPrincipalActivateApp.setChecked(true);
        } else {
            checkBoxPrincipalActivateApp.setChecked(false);
        }

        if (bioIsPublic > 0) {
            checkBoxIsPublic.setChecked(true);
        } else {
            checkBoxIsPublic.setChecked(false);
        }

        if (principalMedicalInformationIsUploaded > 0) {
            checkBoxMedicalInformationIsUploaded.setChecked(true);
            AnimationHelper.expand(linearLayoutMedicalInformation);
        } else {
            checkBoxMedicalInformationIsUploaded.setChecked(false);
            AnimationHelper.collapse(linearLayoutMedicalInformation);
        }

        if (enableAutoAttendance > 0) {
            checkBoxEnableAutoAttendance.setChecked(true);
        } else {
            checkBoxEnableAutoAttendance.setChecked(false);
        }

        if (hasHourlyAttendance > 0) {
            checkBoxHasHourlyAttendance.setChecked(true);
        } else {
            checkBoxHasHourlyAttendance.setChecked(false);
        }

        if (hasPerformanceReviews > 0) {
            checkBoxHasPerformanceReviews.setChecked(true);
        } else {
            checkBoxHasPerformanceReviews.setChecked(false);
        }

        if (hasSupervisor > 0) {
            checkBoxHasSupervisor.setChecked(true);
            AnimationHelper.expand(linearLayoutMainHasSupervisor);
            buttonSelectSupervisor.setVisibility(VISIBLE);
        }else{
            checkBoxHasSupervisor.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainHasSupervisor);
            buttonSelectSupervisor.setVisibility(GONE);
        }

        spinnerBloodGroup.setSelection(General.getAdapterPositionFromBloodGroup(principalBloodGroup), true);

        if (employeeSex.equalsIgnoreCase("male")) {
            spinnerEmployeeSex.setSelection(0, true);
        } else {
            spinnerEmployeeSex.setSelection(1, true);
        }

        /*Circle Image Code*/
        if (principalHasImage > 0) {
            if (principalImageLink != null) {
                if (principalImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(principalImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(principalImageLink)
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
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(principalUserSubAccountType)));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (supervisorSelected) {
            if (supervisorEmployeeUserHasImage > 0) {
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

            } else {
                relativeLayoutOuterCircleImageViewSupervisor.setVisibility(View.GONE);
                circleImageViewPicSupervisor.setVisibility(View.GONE);

                relativeLayoutInnerTextViewSupervisor.setVisibility(View.VISIBLE);
                textViewAbbSupervisor.setVisibility(View.VISIBLE);

                textViewAbbSupervisor.setText(supervisorEmployeeUserAbb);
                textViewAbbSupervisor.setTypeface(mTypefaceHeading);
                textViewAbbSupervisor.setTextColor(ContextCompat.getColor(textViewAbbSupervisor.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewSupervisor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSupervisor.getContext(),
                        CircleProvider.ColorDark(supervisorUserSubAccountType)));
                textViewAbbSupervisor.setBackground(ContextCompat.getDrawable(textViewAbbSupervisor.getContext(),
                        CircleProvider.ColorPrimary(supervisorUserSubAccountType)));
            }
            textViewSupervisorTitle.setText(supervisorEmployeeUserName);
            textViewSupervisorTitle.setTypeface(mTypefaceHeading);
            textViewSupervisorTitle.setTextColor(ContextCompat.getColor(textViewSupervisorTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewBio.setText("Bio - ");
        textViewBio.setTypeface(mTypefaceSubHeading);
        textViewBio.setTextColor(ContextCompat.getColor(textViewBio.getContext(), ColorProvider.ColorSecondaryText()));

        textViewBloodGroupTag.setText("Blood group - ");
        textViewBloodGroupTag.setTypeface(mTypefaceSubHeading);
        textViewBloodGroupTag.setTextColor(ContextCompat.getColor(textViewBloodGroupTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewEmployeeSexTag.setText("Sex - ");
        textViewEmployeeSexTag.setTypeface(mTypefaceSubHeading);
        textViewEmployeeSexTag.setTextColor(ContextCompat.getColor(textViewEmployeeSexTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewWorkingHoursTitle.setText("Working hours title - ");
        textViewWorkingHoursTitle.setTypeface(mTypefaceSubHeading);
        textViewWorkingHoursTitle.setTextColor(ContextCompat.getColor(textViewWorkingHoursTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewSupervisorTag.setText("Supervisor - ");
        textViewSupervisorTag.setTypeface(mTypefaceSubHeading);
        textViewSupervisorTag.setTextColor(ContextCompat.getColor(textViewSupervisorTag.getContext(), ColorProvider.ColorSecondaryText()));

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
                this.onBackPressed();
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
                            ActivityCompat.requestPermissions(CreateEditViewManageUsersPrincipalActivity.this,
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
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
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
                    principalImageLink = data.getStringExtra("file_path");

                    if (principalImageLink != null) {
                        if (principalImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(principalImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(principalImageLink)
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

                    circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(principalUserSubAccountType)));
                    circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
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

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        /*MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_template, menu);*/
        return true;
    }

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(1, 1);

        //uCrop = basisConfig(uCrop);
        //uCrop = advancedConfig(uCrop);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this,
                ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditViewManageUsersPrincipalActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String principalTitleForFileTemp = principalName;
            String principalTitleForFile = principalTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("principal");
            String fileName = "record_principal_image_userId_" + String.valueOf(USER_ID) + "_" + principalTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersPrincipalActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersPrincipalActivity");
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
            //Toast.makeText(SampleActivity.this, cropError.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout,
                                        message, Snackbar.LENGTH_SHORT);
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
}
