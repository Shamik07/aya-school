package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_CREATE_UPDATE_PRIME_SCHOOL;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_GET_INDIVIDUAL_PRIME_SCHOOL;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_PULL_NOTIFICATION_HAND_BREAK;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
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
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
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
import com.google.android.material.textfield.TextInputEditText;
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
import in.thinktek.aayaa.model.individual.IndividualSchoolModel;
import in.thinktek.aayaa.model.individual.IndividualSchoolObjectModel;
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

public class UpdateEditViewSchoolActivity extends AppCompatActivity {
    private static final String TAG = UpdateEditViewSchoolActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private ScrollView scrollView;
    private boolean changesMade = false, canEdit = false, imageSelectionTypeSquare = false;
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    private CardView cardViewImage;
    private CheckBox checkBoxHasImage;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView;

    private CardView cardViewDetails;
    private CheckBox checkBoxIsCoaching;
    private TextInputLayout textInputLayoutTitle;
    private TextInputEditText textInputEditTextTitle;
    private TextInputLayout textInputLayoutAbb;
    private TextInputEditText textInputEditTextAbb;
    private TextInputLayout textInputLayoutDescription;
    private TextInputEditText textInputEditTextDescription;
    private TextInputLayout textInputLayoutSchoolDoctorName;
    private TextInputEditText textInputEditTextSchoolDoctorName;
    private TextInputLayout textInputLayoutSchoolDoctorPhoneNumber;
    private TextInputEditText textInputEditTextSchoolDoctorPhoneNumber;
    private CheckBox checkBoxHasAlumniManagement;
    private LinearLayout linearLayoutHasAlumniManagement;
    private TextInputLayout textInputLayoutExStudentProofTitle;
    private TextInputEditText textInputEditTextExStudentProofTitle;
    private TextInputLayout textInputLayoutExStudentProofDescription;
    private TextInputEditText textInputEditTextExStudentProofDescription;

    private CardView cardViewSchool;
    private TextInputLayout textInputLayoutPhone;
    private TextInputEditText textInputEditTextPhone;
    private TextInputLayout textInputLayoutWebsite;
    private TextInputEditText textInputEditTextWebsite;
    private TextInputLayout textInputLayoutAddress;
    private TextInputEditText textInputEditTextAddress;

    private CardView cardViewPersonnel;
    private TextInputLayout textInputLayoutPrincipal;
    private TextInputEditText textInputEditTextPrincipal;
    private TextInputLayout textInputLayoutVicePrincipal;
    private TextInputEditText textInputEditTextVicePrincipal;

    private CardView cardViewContactReferenceDetails;
    private TextInputLayout textInputLayoutContactName;
    private EditText textInputEditTextContactName;
    private TextInputLayout textInputLayoutContactPhoneNumber;
    private EditText textInputEditTextContactPhoneNumber;
    private TextInputLayout textInputLayoutContactEmailAddress;
    private EditText textInputEditTextContactEmailAddress;

    private CardView cardViewWorkingHours;
    private TextView textViewWorkingHoursTitle;
    private TextInputLayout textInputLayoutSchoolStartTime;
    private TextInputEditText textInputEditTextSchoolStartTime;
    private TextInputLayout textInputLayoutSchoolEndTime;
    private TextInputEditText textInputEditTextSchoolEndTime;
    private TextInputLayout textInputLayoutNumberOfWorkingHours;
    private TextInputEditText textInputEditTextNumberOfWorkingHours;

    private CardView cardViewHasChatRoom;
    private TextView textViewSocialSettingsTag;
    private CheckBox checkBoxHasEmployeeChatRoom;
    private CheckBox checkBoxHasExStudentChatRoom;
    private CheckBox checkBoxHasStaffChatRoom;
    private CheckBox checkBoxHasTeacherChatRoom;

    private CardView cardViewSchoolService;
    private TextView textViewServicesTag;
    private CheckBox checkBoxHasSchoolBusService;
    private CheckBox checkBoxHasAutoConfirmEmployeeLocationAttendance;
    private CheckBox checkBoxHasAutoConfirmStudentLocationAttendance;
    private CheckBox checkBoxTrackEmployeeLocationDuringWorkingHours;
    private CheckBox checkBoxHasEmployeePerformanceReviews;
    private LinearLayout linearLayoutEmployeeReviews;
    private CheckBox checkBoxEmployeeReviewShow;
    private CheckBox checkBoxEmployeeReviewShowScores;
    private TextInputLayout textInputLayoutEmployeeReviewInterval;
    private TextInputEditText textInputEditTextEmployeeReviewInterval;

    private CardView cardViewHandlerMain;
    private TextView textViewHandlerMainTag;
    private CircleImageView circleImageViewPicHandlerMain;
    private RelativeLayout relativeLayoutInnerTextViewHandlerMain;
    private TextView textViewAbbHandlerMain;
    private TextView textViewHandlerMainTitle;
    private TextView textViewHandlerMainJobTitle;
    private TextView textViewHandlerMainPhoneNumber;
    private TextView textViewHandlerMainEmail;
    private FloatingActionButton fabCall;
    private FloatingActionButton fabEmail;

    private CardView cardViewStream;
    private TextView textViewStreamTag;
    private CircleImageView circleImageViewPicStream;
    private RelativeLayout relativeLayoutInnerTextViewStream;
    private TextView textViewAbbStream;
    private TextView textViewStreamTitle;

    private FloatingActionButton fabNotificationHandBreak;
    private FloatingActionButton fabSend;
    private FloatingActionButton fabEdit;

    int schoolId;
    int isCoaching;
    String schoolTitle = "";
    String schoolDescription = "";
    String schoolAbb = "";
    int schoolHasImage;
    String schoolImageLink = "";
    String schoolDoctorName = "";
    String schoolDoctorPhoneNumber = "";
    String exStudentProofTitle = "";
    String exStudentProofDescription = "";
    int notificationHandBreak;
    int handlerMainId;
    String handlerName = "";
    int handlerHasImage;
    String handlerImageLink = "";
    String handlerAbb = "";
    String handlerPhoneNumber = "";
    String handlerEmail = "";
    int hasAlumniManagement;
    int employeeReviewShow;
    int employeeReviewShowScores;
    int employeeReviewInterval;
    int hasSchoolBusService;
    int autoConfirmEmployeeLocationAttendance;
    int autoConfirmStudentLocationAttendance;
    String referenceContactName = "";
    String referenceContactPhoneNumber = "";
    String referenceContactEmail = "";
    int trackEmployeeLocationDuringWorkingHours;
    int schoolIsActive;
    int hasEmployeeChatRoom;
    int hasExStudentChatRoom;
    int hasTeacherChatRoom;
    int hasStaffChatRoom;
    String address = "";
    String website = "";
    String phone = "";
    String principal = "";
    String vicePrincipal = "";
    String streamName = "";
    String streamAbb = "";
    int streamHasImage;
    String streamImageLink = "";

    String handlerMainJobTitle = "";
    String workingHoursStartTime = "";
    String workingHoursEndTime = "";
    String numberOfWorkingHours = "";
    int hasEmployeePerformanceReviews;

    private int mHour, mMinute;
    private AyaRealtimeNode databaseReference, databaseReferenceSquareProfile;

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
                }
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_view_school);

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

        databaseReference = FirebaseRealtimeAdapter.getReference().child("app").child("images");
        databaseReferenceSquareProfile = databaseReference.child("guestSchool");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewImage = findViewById(R.id.card_view_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);


        cardViewDetails = findViewById(R.id.card_view_details);
        checkBoxIsCoaching = findViewById(R.id.check_box_is_coaching);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        textInputEditTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        textInputEditTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        textInputEditTextDescription = findViewById(R.id.edit_text_description);
        textInputLayoutSchoolDoctorName = findViewById(R.id.text_input_layout_school_doctor_name);
        textInputEditTextSchoolDoctorName = findViewById(R.id.edit_text_school_doctor_name);
        textInputLayoutSchoolDoctorPhoneNumber = findViewById(R.id.text_input_layout_school_doctor_phone_number);
        textInputEditTextSchoolDoctorPhoneNumber = findViewById(R.id.edit_text_school_doctor_phone_number);
        checkBoxHasAlumniManagement = findViewById(R.id.check_box_has_alumni_management);
        linearLayoutHasAlumniManagement = findViewById(R.id.linear_layout_has_alumni_management);
        textInputLayoutExStudentProofTitle = findViewById(R.id.text_input_layout_ex_student_proof_title);
        textInputEditTextExStudentProofTitle = findViewById(R.id.edit_text_ex_student_proof_title);
        textInputLayoutExStudentProofDescription = findViewById(R.id.text_input_layout_ex_student_proof_description);
        textInputEditTextExStudentProofDescription = findViewById(R.id.edit_text_ex_student_proof_description);


        cardViewSchool = findViewById(R.id.card_view_school);
        textInputLayoutPhone = findViewById(R.id.text_input_layout_phone);
        textInputEditTextPhone = findViewById(R.id.edit_text_phone);
        textInputLayoutWebsite = findViewById(R.id.text_input_layout_website);
        textInputEditTextWebsite = findViewById(R.id.edit_text_website);
        textInputLayoutAddress = findViewById(R.id.text_input_layout_address);
        textInputEditTextAddress = findViewById(R.id.edit_text_address);


        cardViewPersonnel = findViewById(R.id.card_view_personnel);
        textInputLayoutPrincipal = findViewById(R.id.text_input_layout_principal);
        textInputEditTextPrincipal = findViewById(R.id.edit_text_principal);
        textInputLayoutVicePrincipal = findViewById(R.id.text_input_layout_vice_principal);
        textInputEditTextVicePrincipal = findViewById(R.id.edit_text_vice_principal);


        cardViewContactReferenceDetails = findViewById(R.id.card_view_reference_details);
        textInputLayoutContactName = findViewById(R.id.text_input_layout_contact_name);
        textInputEditTextContactName = findViewById(R.id.edit_text_contact_name);
        textInputLayoutContactPhoneNumber = findViewById(R.id.text_input_layout_contact_phone_number);
        textInputEditTextContactPhoneNumber = findViewById(R.id.edit_text_contact_phone_number);
        textInputLayoutContactEmailAddress = findViewById(R.id.text_input_layout_contact_email_address);
        textInputEditTextContactEmailAddress = findViewById(R.id.edit_text_contact_email_address);


        cardViewWorkingHours = findViewById(R.id.card_view_working_hours);
        textViewWorkingHoursTitle = findViewById(R.id.text_view_working_hours_title);
        textInputLayoutSchoolStartTime = findViewById(R.id.text_input_layout_school_start_time);
        textInputEditTextSchoolStartTime = findViewById(R.id.edit_text_school_start_time);
        textInputLayoutSchoolEndTime = findViewById(R.id.text_input_layout_school_end_time);
        textInputEditTextSchoolEndTime = findViewById(R.id.edit_text_school_end_time);
        textInputLayoutNumberOfWorkingHours = findViewById(R.id.text_input_layout_total_number_of_working_hours);
        textInputEditTextNumberOfWorkingHours = findViewById(R.id.edit_text_total_number_of_working_hours);


        cardViewHasChatRoom = findViewById(R.id.card_view_has_chat_room);
        textViewSocialSettingsTag = findViewById(R.id.text_view_social_settings_tag);
        checkBoxHasEmployeeChatRoom = findViewById(R.id.check_box_has_employee_chat_room);
        checkBoxHasExStudentChatRoom = findViewById(R.id.check_box_has_ex_student_chat_room);
        checkBoxHasStaffChatRoom = findViewById(R.id.check_box_has_staff_chat_room);
        checkBoxHasTeacherChatRoom = findViewById(R.id.check_box_has_teacher_chat_room);


        cardViewSchoolService = findViewById(R.id.card_view_school_services);
        textViewServicesTag = findViewById(R.id.text_view_services_tag);
        checkBoxHasSchoolBusService = findViewById(R.id.check_box_has_school_bus_service);
        checkBoxHasAutoConfirmEmployeeLocationAttendance = findViewById(R.id.check_box_auto_confirm_employee_location_attendance);
        checkBoxHasAutoConfirmStudentLocationAttendance = findViewById(R.id.check_box_auto_confirm_student_location_attendance);
        checkBoxTrackEmployeeLocationDuringWorkingHours = findViewById(R.id.check_box_track_employee_location_during_working_hours);
        checkBoxHasEmployeePerformanceReviews = findViewById(R.id.check_box_track_has_employee_performance_reviews);
        linearLayoutEmployeeReviews = findViewById(R.id.linear_layout_employee_reviews);
        checkBoxEmployeeReviewShow = findViewById(R.id.check_box_track_employee_review_show);
        checkBoxEmployeeReviewShowScores = findViewById(R.id.check_box_track_employee_review_show_scores);
        textInputLayoutEmployeeReviewInterval = findViewById(R.id.text_input_layout_employee_review_interval);
        textInputEditTextEmployeeReviewInterval = findViewById(R.id.edit_text_employee_review_interval);


        cardViewHandlerMain = findViewById(R.id.card_view_handler_main);
        textViewHandlerMainTag = findViewById(R.id.text_view_handler_main_tag);
        circleImageViewPicHandlerMain = findViewById(R.id.circle_image_view_pic_handler_main);
        relativeLayoutInnerTextViewHandlerMain = findViewById(R.id.relative_layout_inner_text_view_handler_main);
        textViewAbbHandlerMain = findViewById(R.id.text_view_abb_handler_main);
        textViewHandlerMainTitle = findViewById(R.id.text_view_handler_main_title);
        textViewHandlerMainJobTitle = findViewById(R.id.text_view_handler_main_job_title);
        textViewHandlerMainPhoneNumber = findViewById(R.id.text_view_handler_main_phone_number);
        textViewHandlerMainEmail = findViewById(R.id.text_view_handler_main_email);
        fabCall = findViewById(R.id.fab_call);
        fabEmail = findViewById(R.id.fab_email);


        cardViewStream = findViewById(R.id.card_view_stream);
        textViewStreamTag = findViewById(R.id.text_view_stream_tag);
        circleImageViewPicStream = findViewById(R.id.circle_image_view_pic_stream);
        relativeLayoutInnerTextViewStream = findViewById(R.id.relative_layout_inner_text_view_stream);
        textViewAbbStream = findViewById(R.id.text_view_abb_stream);
        textViewStreamTitle = findViewById(R.id.text_view_stream_title);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabNotificationHandBreak = findViewById(R.id.fab_notification_hand_break);


        /*Manage intents here*/
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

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

        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (schoolHasImage == 0) {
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
                    schoolHasImage = 1;
                    AnimationHelper.expand(squareLayoutImage);
                } else {
                    schoolHasImage = 0;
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
        if (isCoaching == 0) {
            checkBoxIsCoaching.setChecked(false);
        } else {
            checkBoxIsCoaching.setChecked(true);
        }

        checkBoxIsCoaching.setText("Is coaching");
        checkBoxIsCoaching.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxIsCoaching.setTypeface(mTypefaceSubHeading);
        checkBoxIsCoaching.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isCoaching = 1;
                } else {
                    isCoaching = 0;
                }
            }
        });

        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        textInputEditTextTitle.setTypeface(mTypefaceSubHeading);
        textInputEditTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            textInputEditTextTitle.setHint("Institute title");
            textInputEditTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextTitle.setHint("");
            textInputLayoutTitle.setHint("Institute title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        textInputEditTextAbb.setTypeface(mTypefaceHeading);
        textInputEditTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            textInputEditTextAbb.setHint("Institute abbreviation");
            textInputEditTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextAbb.setHint("");
            textInputLayoutAbb.setHint("Institute abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        textInputEditTextDescription.setTypeface(mTypefaceSubHeading);
        textInputEditTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            textInputEditTextDescription.setHint("Institute description");
            textInputEditTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextDescription.setHint("");
            textInputLayoutDescription.setHint("Institute description");
        }

        textInputLayoutSchoolDoctorName.setCounterEnabled(true);
        textInputLayoutSchoolDoctorName.setErrorEnabled(true);
        textInputLayoutSchoolDoctorName.setCounterMaxLength(150);
        textInputLayoutSchoolDoctorName.setTypeface(mTypefaceHeading);

        textInputEditTextSchoolDoctorName.setTypeface(mTypefaceSubHeading);
        textInputEditTextSchoolDoctorName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolDoctorName.setHint("");
            textInputEditTextSchoolDoctorName.setHint("School doctor name");
            textInputEditTextSchoolDoctorName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextSchoolDoctorName.setHint("");
            textInputLayoutSchoolDoctorName.setHint("School doctor name");
        }

        textInputLayoutSchoolDoctorPhoneNumber.setCounterEnabled(true);
        textInputLayoutSchoolDoctorPhoneNumber.setErrorEnabled(true);
        textInputLayoutSchoolDoctorPhoneNumber.setCounterMaxLength(15);
        textInputLayoutSchoolDoctorPhoneNumber.setTypeface(mTypefaceHeading);

        textInputEditTextSchoolDoctorPhoneNumber.setTypeface(mTypefaceSubHeading);
        textInputEditTextSchoolDoctorPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolDoctorPhoneNumber.setHint("");
            textInputEditTextSchoolDoctorPhoneNumber.setHint("School doctor phone number");
            textInputEditTextSchoolDoctorPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextSchoolDoctorPhoneNumber.setHint("");
            textInputLayoutSchoolDoctorPhoneNumber.setHint("School doctor phone number");
        }

        if (hasAlumniManagement == 0) {
            AnimationHelper.collapse(linearLayoutHasAlumniManagement);
            checkBoxHasAlumniManagement.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutHasAlumniManagement);
            checkBoxHasAlumniManagement.setChecked(true);
        }

        checkBoxHasAlumniManagement.setText("Has alumni management");
        checkBoxHasAlumniManagement.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasAlumniManagement.setTypeface(mTypefaceSubHeading);
        checkBoxHasAlumniManagement.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutHasAlumniManagement);
                    hasAlumniManagement = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutHasAlumniManagement);
                    hasAlumniManagement = 0;
                }
            }
        });

        textInputLayoutExStudentProofTitle.setCounterEnabled(true);
        textInputLayoutExStudentProofTitle.setErrorEnabled(true);
        textInputLayoutExStudentProofTitle.setCounterMaxLength(150);
        textInputLayoutExStudentProofTitle.setTypeface(mTypefaceHeading);

        textInputEditTextExStudentProofTitle.setTypeface(mTypefaceSubHeading);
        textInputEditTextExStudentProofTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExStudentProofTitle.setHint("");
            textInputEditTextExStudentProofTitle.setHint("Ex-student proof title");
            textInputEditTextExStudentProofTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextExStudentProofTitle.setHint("");
            textInputLayoutExStudentProofTitle.setHint("Ex-student proof title");
        }

        textInputLayoutExStudentProofDescription.setCounterEnabled(true);
        textInputLayoutExStudentProofDescription.setErrorEnabled(true);
        textInputLayoutExStudentProofDescription.setCounterMaxLength(500);
        textInputLayoutExStudentProofDescription.setTypeface(mTypefaceHeading);

        textInputEditTextExStudentProofDescription.setTypeface(mTypefaceSubHeading);
        textInputEditTextExStudentProofDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExStudentProofDescription.setHint("");
            textInputEditTextExStudentProofDescription.setHint("Ex-student proof description");
            textInputEditTextExStudentProofDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextExStudentProofDescription.setHint("");
            textInputLayoutExStudentProofDescription.setHint("Ex-student proof description");
        }


        cardViewSchool.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutPhone.setCounterEnabled(true);
        textInputLayoutPhone.setErrorEnabled(true);
        textInputLayoutPhone.setCounterMaxLength(15);
        textInputLayoutPhone.setTypeface(mTypefaceHeading);

        textInputEditTextPhone.setTypeface(mTypefaceSubHeading);
        textInputEditTextPhone.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPhone.setHint("");
            textInputEditTextPhone.setHint("Institute phone number");
            textInputEditTextPhone.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextPhone.setHint("");
            textInputLayoutPhone.setHint("Institute phone number");
        }

        textInputLayoutWebsite.setCounterEnabled(true);
        textInputLayoutWebsite.setErrorEnabled(true);
        textInputLayoutWebsite.setCounterMaxLength(100);
        textInputLayoutWebsite.setTypeface(mTypefaceHeading);

        textInputEditTextWebsite.setTypeface(mTypefaceSubHeading);
        textInputEditTextWebsite.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutWebsite.setHint("");
            textInputEditTextWebsite.setHint("Institute website");
            textInputEditTextWebsite.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextWebsite.setHint("");
            textInputLayoutWebsite.setHint("Institute website");
        }

        textInputLayoutAddress.setCounterEnabled(true);
        textInputLayoutAddress.setErrorEnabled(true);
        textInputLayoutAddress.setCounterMaxLength(500);
        textInputLayoutAddress.setTypeface(mTypefaceHeading);

        textInputEditTextAddress.setTypeface(mTypefaceSubHeading);
        textInputEditTextAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAddress.setHint("");
            textInputEditTextAddress.setHint("Institute address");
            textInputEditTextAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextAddress.setHint("");
            textInputLayoutAddress.setHint("Institute address");
        }

        cardViewPersonnel.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutPrincipal.setCounterEnabled(true);
        textInputLayoutPrincipal.setErrorEnabled(true);
        textInputLayoutPrincipal.setCounterMaxLength(150);
        textInputLayoutPrincipal.setTypeface(mTypefaceHeading);

        textInputEditTextPrincipal.setTypeface(mTypefaceSubHeading);
        textInputEditTextPrincipal.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPrincipal.setHint("");
            textInputEditTextPrincipal.setHint("Institute principal");
            textInputEditTextPrincipal.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextPrincipal.setHint("");
            textInputLayoutPrincipal.setHint("Institute principal");
        }

        textInputLayoutVicePrincipal.setCounterEnabled(true);
        textInputLayoutVicePrincipal.setErrorEnabled(true);
        textInputLayoutVicePrincipal.setCounterMaxLength(150);
        textInputLayoutVicePrincipal.setTypeface(mTypefaceHeading);

        textInputEditTextVicePrincipal.setTypeface(mTypefaceSubHeading);
        textInputEditTextVicePrincipal.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutVicePrincipal.setHint("");
            textInputEditTextVicePrincipal.setHint("Institute vice principal");
            textInputEditTextVicePrincipal.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextVicePrincipal.setHint("");
            textInputLayoutVicePrincipal.setHint("Institute vice principal");
        }


        cardViewContactReferenceDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutContactName.setCounterEnabled(true);
        textInputLayoutContactName.setCounterMaxLength(150);
        textInputLayoutContactName.setTypeface(mTypefaceHeading);

        textInputEditTextContactName.setTypeface(mTypefaceSubHeading);
        textInputEditTextContactName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutContactName.setHint("");
            textInputEditTextContactName.setHint("Reference contact name");
            textInputEditTextContactName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextContactName.setHint("");
            textInputLayoutContactName.setHint("Reference contact name");
        }

        textInputLayoutContactPhoneNumber.setCounterEnabled(true);
        textInputLayoutContactPhoneNumber.setCounterMaxLength(15);
        textInputLayoutContactPhoneNumber.setTypeface(mTypefaceHeading);

        textInputEditTextContactPhoneNumber.setTypeface(mTypefaceSubHeading);
        textInputEditTextContactPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutContactPhoneNumber.setHint("");
            textInputEditTextContactPhoneNumber.setHint("Reference contact phone number");
            textInputEditTextContactPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextContactPhoneNumber.setHint("");
            textInputLayoutContactPhoneNumber.setHint("Reference contact phone number");
        }

        textInputLayoutContactEmailAddress.setCounterEnabled(true);
        textInputLayoutContactEmailAddress.setCounterMaxLength(150);
        textInputLayoutContactEmailAddress.setTypeface(mTypefaceHeading);

        textInputEditTextContactEmailAddress.setTypeface(mTypefaceSubHeading);
        textInputEditTextContactEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutContactEmailAddress.setHint("");
            textInputEditTextContactEmailAddress.setHint("Reference contact email address");
            textInputEditTextContactEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextContactEmailAddress.setHint("");
            textInputLayoutContactEmailAddress.setHint("Reference contact email address");
        }


        cardViewWorkingHours.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewWorkingHoursTitle.setText(R.string.institue_working_hours);
        textViewWorkingHoursTitle.setTypeface(mTypefaceSubHeading);
        textViewWorkingHoursTitle.setTextColor(ContextCompat.getColor(textViewWorkingHoursTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutSchoolStartTime.setCounterEnabled(true);
        textInputLayoutSchoolStartTime.setErrorEnabled(true);
        textInputLayoutSchoolStartTime.setTypeface(mTypefaceHeading);

        textInputEditTextSchoolStartTime.setTypeface(mTypefaceSubHeading);
        textInputEditTextSchoolStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolStartTime.setHint("");
            textInputEditTextSchoolStartTime.setHint("Start time");
            textInputEditTextSchoolStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextSchoolStartTime.setHint("");
            textInputLayoutSchoolStartTime.setHint("Start time");
        }

        textInputEditTextSchoolStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    textInputEditTextSchoolStartTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    textInputEditTextSchoolStartTime.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutSchoolEndTime.setCounterEnabled(true);
        textInputLayoutSchoolEndTime.setErrorEnabled(true);
        textInputLayoutSchoolEndTime.setTypeface(mTypefaceHeading);

        textInputEditTextSchoolEndTime.setTypeface(mTypefaceSubHeading);
        textInputEditTextSchoolEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolEndTime.setHint("");
            textInputEditTextSchoolEndTime.setHint("End time");
            textInputEditTextSchoolEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextSchoolEndTime.setHint("");
            textInputLayoutSchoolEndTime.setHint("End time");
        }

        textInputEditTextSchoolEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    textInputEditTextSchoolEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    textInputEditTextSchoolEndTime.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutNumberOfWorkingHours.setCounterEnabled(true);
        textInputLayoutNumberOfWorkingHours.setErrorEnabled(true);
        textInputLayoutNumberOfWorkingHours.setCounterMaxLength(150);
        textInputLayoutNumberOfWorkingHours.setTypeface(mTypefaceHeading);

        textInputEditTextNumberOfWorkingHours.setTypeface(mTypefaceSubHeading);
        textInputEditTextNumberOfWorkingHours.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfWorkingHours.setHint("");
            textInputEditTextNumberOfWorkingHours.setHint("Total number of working hours");
            textInputEditTextNumberOfWorkingHours.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextNumberOfWorkingHours.setHint("");
            textInputLayoutNumberOfWorkingHours.setHint("Total number of working hours");
        }


        cardViewHasChatRoom.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSocialSettingsTag.setText("Chat settings -");
        textViewSocialSettingsTag.setTypeface(mTypefaceSubHeading);
        textViewSocialSettingsTag.setTextColor(ContextCompat.getColor(textViewSocialSettingsTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEmployeeChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasEmployeeChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasEmployeeChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasEmployeeChatRoom = 1;
                } else {
                    hasEmployeeChatRoom = 0;
                }
            }
        });

        checkBoxHasExStudentChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasExStudentChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasExStudentChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasExStudentChatRoom = 1;
                } else {
                    hasExStudentChatRoom = 0;
                }
            }
        });

        checkBoxHasStaffChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasStaffChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasStaffChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasStaffChatRoom = 1;
                } else {
                    hasStaffChatRoom = 0;
                }
            }
        });

        checkBoxHasTeacherChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasTeacherChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasTeacherChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasTeacherChatRoom = 1;
                } else {
                    hasTeacherChatRoom = 0;
                }
            }
        });


        cardViewSchoolService.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewServicesTag.setTypeface(mTypefaceSubHeading);
        textViewServicesTag.setTextColor(ContextCompat.getColor(textViewServicesTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        checkBoxHasSchoolBusService.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasSchoolBusService.setTypeface(mTypefaceSubHeading);
        checkBoxHasSchoolBusService.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasSchoolBusService = 1;
                } else {
                    hasSchoolBusService = 0;
                }
            }
        });

        checkBoxHasAutoConfirmEmployeeLocationAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasAutoConfirmEmployeeLocationAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxHasAutoConfirmEmployeeLocationAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    autoConfirmEmployeeLocationAttendance = 1;
                } else {
                    autoConfirmEmployeeLocationAttendance = 0;
                }
            }
        });

        checkBoxHasAutoConfirmStudentLocationAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasAutoConfirmStudentLocationAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxHasAutoConfirmStudentLocationAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    autoConfirmStudentLocationAttendance = 1;
                } else {
                    autoConfirmStudentLocationAttendance = 0;
                }
            }
        });

        checkBoxTrackEmployeeLocationDuringWorkingHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxTrackEmployeeLocationDuringWorkingHours.setTypeface(mTypefaceSubHeading);
        checkBoxTrackEmployeeLocationDuringWorkingHours.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    trackEmployeeLocationDuringWorkingHours = 1;
                } else {
                    trackEmployeeLocationDuringWorkingHours = 0;
                }
            }
        });

        checkBoxHasEmployeePerformanceReviews.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasEmployeePerformanceReviews.setTypeface(mTypefaceSubHeading);
        checkBoxHasEmployeePerformanceReviews.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasEmployeePerformanceReviews = 1;
                    AnimationHelper.expand(linearLayoutEmployeeReviews);
                } else {
                    hasEmployeePerformanceReviews = 0;
                    AnimationHelper.collapse(linearLayoutEmployeeReviews);
                }
            }
        });

        checkBoxEmployeeReviewShow.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxEmployeeReviewShow.setTypeface(mTypefaceSubHeading);
        checkBoxEmployeeReviewShow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    employeeReviewShow = 1;
                } else {
                    employeeReviewShow = 0;
                }
            }
        });

        checkBoxEmployeeReviewShowScores.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxEmployeeReviewShowScores.setTypeface(mTypefaceSubHeading);
        checkBoxEmployeeReviewShowScores.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    employeeReviewShowScores = 1;
                } else {
                    employeeReviewShowScores = 0;
                }
            }
        });

        textInputLayoutEmployeeReviewInterval.setCounterEnabled(true);
        textInputLayoutEmployeeReviewInterval.setErrorEnabled(true);
        textInputLayoutEmployeeReviewInterval.setCounterMaxLength(2);
        textInputLayoutEmployeeReviewInterval.setTypeface(mTypefaceHeading);

        textInputEditTextEmployeeReviewInterval.setTypeface(mTypefaceSubHeading);
        textInputEditTextEmployeeReviewInterval.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmployeeReviewInterval.setHint("");
            textInputEditTextEmployeeReviewInterval.setHint("Employee review interval (in months)");
            textInputEditTextEmployeeReviewInterval.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextEmployeeReviewInterval.setHint("");
            textInputLayoutEmployeeReviewInterval.setHint("Employee review interval (in months)");
        }


        cardViewHandlerMain.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHandlerMainTag.setTypeface(mTypefaceSubHeading);
        textViewHandlerMainTag.setTextColor(ContextCompat.getColor(textViewHandlerMainTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewHandlerMainTitle.setTypeface(mTypefaceHeading);
        textViewHandlerMainTitle.setTextColor(ContextCompat.getColor(textViewHandlerMainTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewHandlerMainJobTitle.setTypeface(mTypefaceSubHeading);
        textViewHandlerMainJobTitle.setTextColor(ContextCompat.getColor(textViewHandlerMainJobTitle.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewHandlerMainEmail.setTypeface(mTypefaceSubHeading);
        textViewHandlerMainEmail.setTextColor(ContextCompat.getColor(textViewHandlerMainEmail.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewHandlerMainPhoneNumber.setTypeface(mTypefaceSubHeading);
        textViewHandlerMainPhoneNumber.setTextColor(ContextCompat.getColor(textViewHandlerMainPhoneNumber.getContext(),
                ColorProvider.ColorPrimaryText()));

        fabCall.setSize(FloatingActionButton.SIZE_MINI);
        fabCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabCall.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        fabCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse(handlerPhoneNumber));
                if (ActivityCompat.checkSelfPermission(view.getContext(),
                        Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(callIntent);*/

                Uri call = Uri.parse("tel:" + handlerPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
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
                view.getContext().startActivity(surf);
            }
        });

        fabEmail.setSize(FloatingActionButton.SIZE_MINI);
        fabEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabEmail.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        fabEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{handlerEmail});
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
            }
        });


        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewStreamTag.setText("Stream - ");
        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewStreamTitle.setTypeface(mTypefaceHeading);
        textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


        if (notificationHandBreak > 0) {
            fabNotificationHandBreak.setImageResource(R.drawable.ic_notifications_off_white_24dp);
            fabNotificationHandBreak.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ColorAttendanceAbsent)));
        } else {
            fabNotificationHandBreak.setImageResource(R.drawable.ic_notifications_active_white_24dp);
            fabNotificationHandBreak.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ColorAttendancePresent)));
        }

        fabNotificationHandBreak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                if (notificationHandBreak > 0) {
                    builder.setTitle("Resume all notifications !");
                    builder.setMessage("This will resume all notifications being sent to your institutes users." +
                            "\n\nDo you want to do this ?");
                } else {
                    builder.setTitle("Stop all notifications");
                    builder.setMessage("This will stop all notifications being sent to your institutes users." +
                            "\n\nDo you want to do this ?");
                }
                builder.setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                            }
                        });
                builder.setPositiveButton("YES",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                                fabNotificationHandBreak.setEnabled(false);
                                final ProgressDialog progressDialog;
                                progressDialog = new ProgressDialog(UpdateEditViewSchoolActivity.this);
                                if (notificationHandBreak > 0) {
                                    progressDialog.setMessage("Resuming all notifications ....");
                                    progressDialog.setTitle("Resume all notifications");
                                } else {
                                    progressDialog.setMessage("Stop all notifications ....");
                                    progressDialog.setTitle("Stop all notifications");
                                }

                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + SUBSCRIPTION_PULL_NOTIFICATION_HAND_BREAK;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response SUBSCRIPTION_PULL_NOTIFICATION_HAND_BREAK " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabNotificationHandBreak.setEnabled(true);
                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if (result) {
                                                        if (notificationHandBreak > 0) {
                                                            notificationHandBreak = 0;
                                                            setSnackbar("All notifications resumed !", "confirm");
                                                        } else {
                                                            notificationHandBreak = 1;
                                                            setSnackbar("All notifications stopped !", "confirm");
                                                        }
                                                        progressDialog.dismiss();
                                                    } else {
                                                        if (notificationHandBreak > 0) {
                                                            setSnackbar("Unable to resume all notifications. Please try again", "alert");
                                                        } else {
                                                            setSnackbar("Unable to stop all notifications. Please try again", "alert");
                                                        }
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                if (notificationHandBreak > 0) {
                                                    setSnackbar("Unable to resume all notifications. Please try again", "alert");
                                                } else {
                                                    setSnackbar("Unable to stop all notifications. Please try again", "alert");
                                                }
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                            setViews(fabNotificationHandBreak.getContext());
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabNotificationHandBreak.setEnabled(true);
                                            if (notificationHandBreak > 0) {
                                                setSnackbar("Unable to resume all notifications. Please try again", "alert");
                                            } else {
                                                setSnackbar("Unable to stop all notifications. Please try again", "alert");
                                            }
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                            Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                } else {
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response SUBSCRIPTION_PULL_NOTIFICATION_HAND_BREAK " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabNotificationHandBreak.setEnabled(true);
                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if (result) {
                                                        if (notificationHandBreak > 0) {
                                                            notificationHandBreak = 0;
                                                            setSnackbar("All notifications resumed !", "confirm");
                                                        } else {
                                                            notificationHandBreak = 1;
                                                            setSnackbar("All notifications stopped !", "confirm");
                                                        }
                                                        progressDialog.dismiss();
                                                    } else {
                                                        if (notificationHandBreak > 0) {
                                                            setSnackbar("Unable to resume all notifications. Please try again", "alert");
                                                        } else {
                                                            setSnackbar("Unable to stop all notifications. Please try again", "alert");
                                                        }
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                if (notificationHandBreak > 0) {
                                                    setSnackbar("Unable to resume all notifications. Please try again", "alert");
                                                } else {
                                                    setSnackbar("Unable to stop all notifications. Please try again", "alert");
                                                }
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                            setViews(fabNotificationHandBreak.getContext());
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabNotificationHandBreak.setEnabled(true);
                                            if (notificationHandBreak > 0) {
                                                setSnackbar("Unable to resume all notifications. Please try again", "alert");
                                            } else {
                                                setSnackbar("Unable to stop all notifications. Please try again", "alert");
                                            }
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                            Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                }
                            }
                        });
                builder.show();
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (changesMade) {
                    if (checkBoxHasImage.isChecked() && schoolImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select an image for your institute", "alert");
                    } else if (textInputEditTextTitle.getText().length() > 150) {
                        setSnackbar("Institute title has to be less than 150 characters", "alert");
                    } else if (textInputEditTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute title cannot be blank ", "alert");
                    } else if (textInputEditTextAbb.getText().length() > 3) {
                        setSnackbar("Institute abbreviation has to be less than 4 characters", "alert");
                    } else if (textInputEditTextAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute abbreviation cannot be blank ", "alert");
                    } else if (textInputEditTextDescription.getText().length() > 500) {
                        setSnackbar("Institute description has to be less than 500 characters", "alert");
                    } else if (textInputEditTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute description cannot be blank ", "alert");
                    } else if (textInputEditTextSchoolDoctorName.getText().length() > 150) {
                        setSnackbar("School doctor name has to be less than 150 characters", "alert");
                    } else if (textInputEditTextSchoolDoctorName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("School doctor name cannot be blank ", "alert");
                    } else if (textInputEditTextSchoolDoctorPhoneNumber.getText().length() > 10) {
                        setSnackbar("School doctor phone number cannot be more thant 10 characters", "alert");
                    } else if (textInputEditTextSchoolDoctorPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("School doctor phone number cannot be blank ", "alert");
                    } else if (checkBoxHasAlumniManagement.isChecked() && textInputEditTextExStudentProofTitle.getText().length() > 150) {
                        setSnackbar("Ex-student proof title has to be less than 150 characters", "alert");
                    } else if (checkBoxHasAlumniManagement.isChecked() && textInputEditTextExStudentProofTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Ex-student proof title cannot be blank ", "alert");
                    } else if (checkBoxHasAlumniManagement.isChecked() && textInputEditTextExStudentProofDescription.getText().length() > 500) {
                        setSnackbar("Ex-student proof description has to be less than 500 characters", "alert");
                    } else if (checkBoxHasAlumniManagement.isChecked() && textInputEditTextExStudentProofDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Ex-student proof description cannot be blank ", "alert");
                    } else if (textInputEditTextPhone.getText().length() > 10) {
                        setSnackbar("Institute phone number has to be less than 11 characters", "alert");
                    } else if (textInputEditTextPhone.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute phone number cannot be blank ", "alert");
                    } else if (textInputEditTextWebsite.getText().length() > 150) {
                        setSnackbar("Institute website address has to be less than 150 characters", "alert");
                    } else if (textInputEditTextWebsite.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute website address cannot be blank ", "alert");
                    } else if (textInputEditTextAddress.getText().length() > 500) {
                        setSnackbar("Institute address has to be less than 500 characters", "alert");
                    } else if (textInputEditTextAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute address cannot be blank ", "alert");
                    } else if (textInputEditTextPrincipal.getText().length() > 150) {
                        setSnackbar("Principal name has to be less than 150 characters", "alert");
                    } else if (textInputEditTextPrincipal.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Principal name cannot be blank ", "alert");
                    } else if (textInputEditTextVicePrincipal.getText().length() > 150) {
                        setSnackbar("Vice principal name has to be less than 150 characters", "alert");
                    } else if (textInputEditTextVicePrincipal.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Vice principal name cannot be blank ", "alert");
                    } else if (textInputEditTextContactName.getText().length() > 150) {
                        setSnackbar("Reference contact name has to be less than 150 characters", "alert");
                    } else if (textInputEditTextContactName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Reference contact name cannot be blank ", "alert");
                    } else if (textInputEditTextContactPhoneNumber.getText().length() > 10) {
                        setSnackbar("Reference contact phone number has to be less than 10 characters", "alert");
                    } else if (textInputEditTextContactPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Reference contact phone number cannot be blank ", "alert");
                    } else if (textInputEditTextContactEmailAddress.getText().length() > 150) {
                        setSnackbar("Reference contact email address has to be less than 150 characters", "alert");
                    } else if (textInputEditTextContactEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Reference contact email address cannot be blank ", "alert");
                    } else if (textInputEditTextSchoolStartTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute start time cannot be blank ", "alert");
                    } else if (textInputEditTextSchoolEndTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute end time cannot be blank ", "alert");
                    } else if (textInputEditTextNumberOfWorkingHours.getText().length() > 2) {
                        setSnackbar("Institute working hours has to be less than 25 hours", "alert");
                    } else if (checkBoxHasEmployeePerformanceReviews.isChecked() && Integer.parseInt(textInputEditTextNumberOfWorkingHours.getText().toString()) > 24) {
                        setSnackbar("Institute working hours has to be less than 25 hours", "alert");
                    } else if (textInputEditTextNumberOfWorkingHours.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Institute working hours cannot be blank ", "alert");
                    } else if (checkBoxHasEmployeePerformanceReviews.isChecked() && textInputEditTextEmployeeReviewInterval.getText().length() > 2) {
                        setSnackbar("Employee performance review interval cannot be over 12 months", "alert");
                    } else if (checkBoxHasEmployeePerformanceReviews.isChecked() && textInputEditTextEmployeeReviewInterval.getText()
                            .toString().equalsIgnoreCase("")) {
                        setSnackbar("Employee performance review interval cannot be blank ", "alert");
                    } else if (checkBoxHasEmployeePerformanceReviews.isChecked() && Integer.parseInt(textInputEditTextEmployeeReviewInterval.getText().toString()) > 12) {
                        setSnackbar("Employee performance review interval cannot be over 12 months", "alert");
                    }else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(UpdateEditViewSchoolActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            progressDialog.setTitle("Updating school");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxHasEmployeeChatRoom.isChecked()) {
                                hasEmployeeChatRoom = 1;
                            } else {
                                hasEmployeeChatRoom = 0;
                            }

                            if (checkBoxHasExStudentChatRoom.isChecked()) {
                                hasExStudentChatRoom = 1;
                            } else {
                                hasExStudentChatRoom = 0;
                            }

                            if (checkBoxHasStaffChatRoom.isChecked()) {
                                hasStaffChatRoom = 1;
                            } else {
                                hasStaffChatRoom = 0;
                            }

                            if (checkBoxHasTeacherChatRoom.isChecked()) {
                                hasTeacherChatRoom = 1;
                            } else {
                                hasTeacherChatRoom = 0;
                            }

                            if (checkBoxHasAlumniManagement.isChecked()) {
                                hasAlumniManagement = 1;
                            } else {
                                hasAlumniManagement = 0;
                            }

                            if (checkBoxHasEmployeePerformanceReviews.isChecked()) {
                                hasEmployeePerformanceReviews = 1;
                            } else {
                                hasEmployeePerformanceReviews = 0;
                            }

                            if (checkBoxEmployeeReviewShow.isChecked()) {
                                employeeReviewShow = 1;
                            } else {
                                employeeReviewShow = 0;
                            }

                            if (checkBoxEmployeeReviewShowScores.isChecked()) {
                                employeeReviewShowScores = 1;
                            } else {
                                employeeReviewShowScores = 0;
                            }

                            if (checkBoxHasSchoolBusService.isChecked()) {
                                hasSchoolBusService = 1;
                            } else {
                                hasSchoolBusService = 0;
                            }

                            if (checkBoxHasAutoConfirmEmployeeLocationAttendance.isChecked()) {
                                autoConfirmEmployeeLocationAttendance = 1;
                            } else {
                                autoConfirmEmployeeLocationAttendance = 0;
                            }

                            if (checkBoxHasAutoConfirmStudentLocationAttendance.isChecked()) {
                                autoConfirmStudentLocationAttendance = 1;
                            } else {
                                autoConfirmStudentLocationAttendance = 0;
                            }

                            if (checkBoxTrackEmployeeLocationDuringWorkingHours.isChecked()) {
                                trackEmployeeLocationDuringWorkingHours = 1;
                            } else {
                                trackEmployeeLocationDuringWorkingHours = 0;
                            }

                            schoolDoctorName = textInputEditTextSchoolDoctorName.getText().toString();
                            schoolDoctorPhoneNumber = textInputEditTextContactPhoneNumber.getText().toString();
                            exStudentProofTitle = textInputEditTextExStudentProofTitle.getText().toString();
                            exStudentProofDescription = textInputEditTextExStudentProofDescription.getText().toString();
                            workingHoursStartTime = textInputEditTextSchoolStartTime.getText().toString();
                            workingHoursEndTime = textInputEditTextSchoolEndTime.getText().toString();
                            numberOfWorkingHours = textInputEditTextNumberOfWorkingHours.getText().toString();
                            employeeReviewInterval = Integer.parseInt(textInputEditTextEmployeeReviewInterval.getText().toString());
                            referenceContactName = textInputEditTextContactName.getText().toString();
                            referenceContactPhoneNumber = textInputEditTextContactPhoneNumber.getText().toString();
                            referenceContactEmail = textInputEditTextContactEmailAddress.getText().toString();
                            address = textInputEditTextAddress.getText().toString();
                            website = textInputEditTextWebsite.getText().toString();
                            phone = textInputEditTextPhone.getText().toString();
                            principal = textInputEditTextPrincipal.getText().toString();
                            vicePrincipal = textInputEditTextVicePrincipal.getText().toString();

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + SCHOOL_CREATE_UPDATE_PRIME_SCHOOL;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SCHOOL_CREATE_UPDATE_PRIME_SCHOOL " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (result) {
                                                    setSnackbar("Unable to update school. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("School has been update", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to update school. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create school. Please try again", "alert");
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

                                        params.put("school_doctor_name", schoolDoctorName);
                                        params.put("school_doctor_phone_number", schoolDoctorPhoneNumber);
                                        params.put("ex_student_proof_title", exStudentProofTitle);
                                        params.put("ex_student_proof_description", exStudentProofDescription);
                                        params.put("working_hours_start_time", workingHoursStartTime);
                                        params.put("working_hours_end_time", workingHoursEndTime);
                                        params.put("number_of_working_hours", numberOfWorkingHours);
                                        params.put("has_employee_chat_room", String.valueOf(hasEmployeeChatRoom));
                                        params.put("has_ex_student_chat_room", String.valueOf(hasExStudentChatRoom));
                                        params.put("has_staff_chat_room", String.valueOf(hasStaffChatRoom));
                                        params.put("has_teacher_chat_room", String.valueOf(hasTeacherChatRoom));
                                        params.put("has_alumni_management", String.valueOf(hasAlumniManagement));
                                        params.put("has_employee_performance_reviews", String.valueOf(hasEmployeePerformanceReviews));
                                        params.put("employee_review_show", String.valueOf(employeeReviewShow));
                                        params.put("employee_review_show_scores", String.valueOf(employeeReviewShowScores));
                                        params.put("employee_review_interval", String.valueOf(employeeReviewInterval));
                                        params.put("has_school_bus_Service", String.valueOf(hasSchoolBusService));
                                        params.put("auto_confirm_employee_location_attendance", String.valueOf(autoConfirmEmployeeLocationAttendance));
                                        params.put("auto_confirm_student_location_attendance", String.valueOf(autoConfirmStudentLocationAttendance));
                                        params.put("reference_contact_name", referenceContactName);
                                        params.put("reference_contact_phone_number", referenceContactPhoneNumber);
                                        params.put("reference_contact_email", referenceContactEmail);
                                        params.put("track_employee_location_during_working_hours", String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                        params.put("address", address);
                                        params.put("website", website);
                                        params.put("phone", phone);
                                        params.put("principal", principal);
                                        params.put("vice_principal", vicePrincipal);

                                        Log.d(TAG, "school_doctor_name " + schoolDoctorName);
                                        Log.d(TAG, "school_doctor_phone_number " + schoolDoctorPhoneNumber);
                                        Log.d(TAG, "ex_student_proof_title " + exStudentProofTitle);
                                        Log.d(TAG, "ex_student_proof_description " + exStudentProofDescription);
                                        Log.d(TAG, "working_hours_start_time " + workingHoursStartTime);
                                        Log.d(TAG, "working_hours_end_time " + workingHoursEndTime);
                                        Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);
                                        Log.d(TAG, "has_employee_chat_room " + String.valueOf(hasEmployeeChatRoom));
                                        Log.d(TAG, "has_ex_student_chat_room " + String.valueOf(hasExStudentChatRoom));
                                        Log.d(TAG, "has_staff_chat_room " + String.valueOf(hasStaffChatRoom));
                                        Log.d(TAG, "has_teacher_chat_room " + String.valueOf(hasTeacherChatRoom));
                                        Log.d(TAG, "has_alumni_management " + String.valueOf(hasAlumniManagement));
                                        Log.d(TAG, "has_employee_performance_reviews " + String.valueOf(hasEmployeePerformanceReviews));
                                        Log.d(TAG, "employee_review_show " + String.valueOf(employeeReviewShow));
                                        Log.d(TAG, "employee_review_show_scores " + String.valueOf(employeeReviewShowScores));
                                        Log.d(TAG, "employee_review_interval " + String.valueOf(employeeReviewInterval));
                                        Log.d(TAG, "has_school_bus_Service " + String.valueOf(hasSchoolBusService));
                                        Log.d(TAG, "auto_confirm_employee_location_attendance " + String.valueOf(autoConfirmEmployeeLocationAttendance));
                                        Log.d(TAG, "auto_confirm_student_location_attendance " + String.valueOf(autoConfirmStudentLocationAttendance));
                                        Log.d(TAG, "reference_contact_name " + referenceContactName);
                                        Log.d(TAG, "reference_contact_phone_number " + referenceContactPhoneNumber);
                                        Log.d(TAG, "reference_contact_email " + referenceContactEmail);
                                        Log.d(TAG, "track_employee_location_during_working_hours " + String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                        Log.d(TAG, "address " + address);
                                        Log.d(TAG, "website " + website);
                                        Log.d(TAG, "phone " + phone);
                                        Log.d(TAG, "principal " + principal);
                                        Log.d(TAG, "vice_principal " + vicePrincipal);
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
                            } else {
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SCHOOL_CREATE_UPDATE_PRIME_SCHOOL " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (result) {
                                                    setSnackbar("Unable to update school. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("School has been update", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to update school. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create school. Please try again", "alert");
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

                                        params.put("school_doctor_name", schoolDoctorName);
                                        params.put("school_doctor_phone_number", schoolDoctorPhoneNumber);
                                        params.put("ex_student_proof_title", exStudentProofTitle);
                                        params.put("ex_student_proof_description", exStudentProofDescription);
                                        params.put("working_hours_start_time", workingHoursStartTime);
                                        params.put("working_hours_end_time", workingHoursEndTime);
                                        params.put("number_of_working_hours", numberOfWorkingHours);
                                        params.put("has_employee_chat_room", String.valueOf(hasEmployeeChatRoom));
                                        params.put("has_ex_student_chat_room", String.valueOf(hasExStudentChatRoom));
                                        params.put("has_staff_chat_room", String.valueOf(hasStaffChatRoom));
                                        params.put("has_teacher_chat_room", String.valueOf(hasTeacherChatRoom));
                                        params.put("has_alumni_management", String.valueOf(hasAlumniManagement));
                                        params.put("has_employee_performance_reviews", String.valueOf(hasEmployeePerformanceReviews));
                                        params.put("employee_review_show", String.valueOf(employeeReviewShow));
                                        params.put("employee_review_show_scores", String.valueOf(employeeReviewShowScores));
                                        params.put("employee_review_interval", String.valueOf(employeeReviewInterval));
                                        params.put("has_school_bus_Service", String.valueOf(hasSchoolBusService));
                                        params.put("auto_confirm_employee_location_attendance", String.valueOf(autoConfirmEmployeeLocationAttendance));
                                        params.put("auto_confirm_student_location_attendance", String.valueOf(autoConfirmStudentLocationAttendance));
                                        params.put("reference_contact_name", referenceContactName);
                                        params.put("reference_contact_phone_number", referenceContactPhoneNumber);
                                        params.put("reference_contact_email", referenceContactEmail);
                                        params.put("track_employee_location_during_working_hours", String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                        params.put("address", address);
                                        params.put("website", website);
                                        params.put("phone", phone);
                                        params.put("principal", principal);
                                        params.put("vice_principal", vicePrincipal);

                                        Log.d(TAG, "school_doctor_name " + schoolDoctorName);
                                        Log.d(TAG, "school_doctor_phone_number " + schoolDoctorPhoneNumber);
                                        Log.d(TAG, "ex_student_proof_title " + exStudentProofTitle);
                                        Log.d(TAG, "ex_student_proof_description " + exStudentProofDescription);
                                        Log.d(TAG, "working_hours_start_time " + workingHoursStartTime);
                                        Log.d(TAG, "working_hours_end_time " + workingHoursEndTime);
                                        Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);
                                        Log.d(TAG, "has_employee_chat_room " + String.valueOf(hasEmployeeChatRoom));
                                        Log.d(TAG, "has_ex_student_chat_room " + String.valueOf(hasExStudentChatRoom));
                                        Log.d(TAG, "has_staff_chat_room " + String.valueOf(hasStaffChatRoom));
                                        Log.d(TAG, "has_teacher_chat_room " + String.valueOf(hasTeacherChatRoom));
                                        Log.d(TAG, "has_alumni_management " + String.valueOf(hasAlumniManagement));
                                        Log.d(TAG, "has_employee_performance_reviews " + String.valueOf(hasEmployeePerformanceReviews));
                                        Log.d(TAG, "employee_review_show " + String.valueOf(employeeReviewShow));
                                        Log.d(TAG, "employee_review_show_scores " + String.valueOf(employeeReviewShowScores));
                                        Log.d(TAG, "employee_review_interval " + String.valueOf(employeeReviewInterval));
                                        Log.d(TAG, "has_school_bus_Service " + String.valueOf(hasSchoolBusService));
                                        Log.d(TAG, "auto_confirm_employee_location_attendance " + String.valueOf(autoConfirmEmployeeLocationAttendance));
                                        Log.d(TAG, "auto_confirm_student_location_attendance " + String.valueOf(autoConfirmStudentLocationAttendance));
                                        Log.d(TAG, "reference_contact_name " + referenceContactName);
                                        Log.d(TAG, "reference_contact_phone_number " + referenceContactPhoneNumber);
                                        Log.d(TAG, "reference_contact_email " + referenceContactEmail);
                                        Log.d(TAG, "track_employee_location_during_working_hours " + String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                        Log.d(TAG, "address " + address);
                                        Log.d(TAG, "website " + website);
                                        Log.d(TAG, "phone " + phone);
                                        Log.d(TAG, "principal " + principal);
                                        Log.d(TAG, "vice_principal " + vicePrincipal);
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
                }
            }
        });

        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(schoolIsActive > 0){
                    if (canEdit) {
                        canEdit = false;
                        setSnackbar("Editing disabled", "info");
                    } else {
                        canEdit = true;
                        setSnackbar("Editing enabled", "warning");
                    }
                    changesMade = true;
                    setViews(view.getContext());
                }else{
                    setSnackbar("App has been disabled for your institute. Please contact account handler !", "warning");
                }
            }
        });

        /*Get individual school*/
        if (SCHOOL_ID > 0) {
            progressDialog = new ProgressDialog(UpdateEditViewSchoolActivity.this);
            progressDialog.setMessage("Downloading ....");
            progressDialog.setTitle("Fetching school details");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            final Context context = this;
            String url = URL_API + SCHOOL_GET_INDIVIDUAL_PRIME_SCHOOL;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response SCHOOL_GET_INDIVIDUAL_PRIME_SCHOOL " + response);
                        performOnResponseMethod(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get school details. Please try again", "info");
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

                        params.put("prime_school_id", String.valueOf(SCHOOL_ID));
                        Log.d(TAG, "prime_school_id " + String.valueOf(SCHOOL_ID));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM " + response);
                        performOnResponseMethod(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get plan details. Please try again", "info");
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

                        params.put("prime_school_id", String.valueOf(SCHOOL_ID));
                        Log.d(TAG, "prime_school_id " + String.valueOf(SCHOOL_ID));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(this).addToRequestQueue(stringRequest);
            }
        } else {
            finish();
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
                    fabEdit.hide();
                    fabNotificationHandBreak.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    fabNotificationHandBreak.show();
                    fabEdit.show();
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualSchoolModel individualSchoolModel;

        if (!response.isEmpty()) {
            IndividualSchoolObjectModel individualSchoolObjectModel = mGson.fromJson(response, IndividualSchoolObjectModel.class);
            error = individualSchoolObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get school details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualSchoolModel = individualSchoolObjectModel.getIndividualSchoolModel();
                if (individualSchoolModel != null) {
                    /*Set model variables and call setView*/
                    schoolId = individualSchoolModel.getSchoolId();
                    isCoaching = individualSchoolModel.getIsCoaching();

                    schoolTitle = individualSchoolModel.getSchoolTitle();
                    schoolDescription = individualSchoolModel.getSchoolDescription();
                    schoolAbb = individualSchoolModel.getSchoolAbb();
                    schoolHasImage = individualSchoolModel.getSchoolHasImage();
                    schoolImageLink = individualSchoolModel.getSchoolImageLink();
                    schoolDoctorName = individualSchoolModel.getSchoolDoctorName();

                    schoolDoctorPhoneNumber = individualSchoolModel.getSchoolDoctorPhoneNumber();
                    exStudentProofTitle = individualSchoolModel.getExStudentProofTitle();
                    exStudentProofDescription = individualSchoolModel.getExStudentProofDescription();
                    notificationHandBreak = individualSchoolModel.getCurrentNotificationHandBreak();
                    handlerMainId = individualSchoolModel.getHandlerMainId();

                    handlerName = individualSchoolModel.getHandlerName();

                    handlerHasImage = individualSchoolModel.getHandlerHasImage();
                    handlerImageLink = individualSchoolModel.getHandlerImageLink();
                    handlerAbb = individualSchoolModel.getHandlerAbb();
                    handlerPhoneNumber = individualSchoolModel.getHandlerPhoneNumber();
                    handlerEmail = individualSchoolModel.getHandlerEmail();
                    hasAlumniManagement = individualSchoolModel.getHasAlumniManagement();

                    employeeReviewShow = individualSchoolModel.getEmployeeReviewShow();
                    employeeReviewShowScores = individualSchoolModel.getEmployeeReviewShowScores();
                    employeeReviewInterval = individualSchoolModel.getEmployeeReviewInterval();
                    hasSchoolBusService = individualSchoolModel.getHasSchoolBusService();
                    autoConfirmEmployeeLocationAttendance = individualSchoolModel.getAutoConfirmEmployeeLocationAttendance();
                    autoConfirmStudentLocationAttendance = individualSchoolModel.getAutoConfirmStudentLocationAttendance();

                    referenceContactName = individualSchoolModel.getReferenceContactName();
                    referenceContactPhoneNumber = individualSchoolModel.getReferenceContactPhoneNumber();
                    referenceContactEmail = individualSchoolModel.getReferenceContactEmail();
                    trackEmployeeLocationDuringWorkingHours = individualSchoolModel.getTrackEmployeeLocationDuringWorkingHours();
                    schoolIsActive = individualSchoolModel.getSchoolIsActive();
                    hasEmployeeChatRoom = individualSchoolModel.getHasEmployeeChatRoom();

                    hasExStudentChatRoom = individualSchoolModel.getHasExStudentChatRoom();
                    hasTeacherChatRoom = individualSchoolModel.getHasTeacherChatRoom();
                    hasStaffChatRoom = individualSchoolModel.getHasStaffChatRoom();
                    address = individualSchoolModel.getAddress();
                    website = individualSchoolModel.getWebsite();
                    phone = individualSchoolModel.getPhone();

                    principal = individualSchoolModel.getPrinciple();
                    vicePrincipal = individualSchoolModel.getVicePrinciple();
                    streamName = individualSchoolModel.getStreamName();
                    streamAbb = individualSchoolModel.getStreamAbb();
                    streamHasImage = individualSchoolModel.getStreamHasImage();
                    streamImageLink = individualSchoolModel.getStreamImageLink();

                    handlerMainJobTitle = individualSchoolModel.getHandlerMainJobTitle();
                    workingHoursStartTime = individualSchoolModel.getWorkingHoursStartTime();
                    workingHoursEndTime = individualSchoolModel.getWorkingHoursEndTime();
                    numberOfWorkingHours = individualSchoolModel.getNumberOfWorkingHours();
                    hasEmployeePerformanceReviews = individualSchoolModel.getHasEmployeePerformanceReviews();

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get school details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get school details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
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
                            ActivityCompat.requestPermissions(UpdateEditViewSchoolActivity.this,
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
                }break;

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    schoolImageLink = data.getStringExtra("file_path");
                    schoolHasImage = 1;

                    if (schoolImageLink != null) {
                        if (schoolImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(schoolImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(schoolImageLink)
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
                    circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
                }break;

                default: {
                    /*Do nothing*/
                }
                break;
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
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(UpdateEditViewSchoolActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guestSchoolTitleForFileTemp = schoolTitle;
            String guestSchoolTitleForFile = guestSchoolTitleForFileTemp.replaceAll(" ", "_").toLowerCase();


            String fileName = "record_guest_school_image_userId_" + String.valueOf(USER_ID) + "_" + guestSchoolTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(UpdateEditViewSchoolActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageSchoolsGuestSchoolActivity");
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

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxIsCoaching.setEnabled(true);
            checkBoxHasAlumniManagement.setEnabled(true);
            checkBoxHasEmployeeChatRoom.setEnabled(true);
            checkBoxHasExStudentChatRoom.setEnabled(true);
            checkBoxHasStaffChatRoom.setEnabled(true);
            checkBoxHasTeacherChatRoom.setEnabled(true);
            checkBoxHasSchoolBusService.setEnabled(true);
            checkBoxHasAutoConfirmEmployeeLocationAttendance.setEnabled(true);
            checkBoxHasAutoConfirmStudentLocationAttendance.setEnabled(true);
            checkBoxTrackEmployeeLocationDuringWorkingHours.setEnabled(true);
            checkBoxHasEmployeePerformanceReviews.setEnabled(true);
            checkBoxEmployeeReviewShow.setEnabled(true);
            checkBoxEmployeeReviewShowScores.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutSchoolDoctorName.setEnabled(true);
            textInputLayoutSchoolDoctorPhoneNumber.setEnabled(true);
            textInputLayoutExStudentProofTitle.setEnabled(true);
            textInputLayoutExStudentProofDescription.setEnabled(true);
            textInputLayoutPhone.setEnabled(true);
            textInputLayoutWebsite.setEnabled(true);
            textInputLayoutAddress.setEnabled(true);
            textInputLayoutPrincipal.setEnabled(true);
            textInputLayoutVicePrincipal.setEnabled(true);
            textInputLayoutContactName.setEnabled(true);
            textInputLayoutContactPhoneNumber.setEnabled(true);
            textInputLayoutContactEmailAddress.setEnabled(true);
            textInputLayoutSchoolStartTime.setEnabled(true);
            textInputLayoutSchoolEndTime.setEnabled(true);
            textInputLayoutNumberOfWorkingHours.setEnabled(true);
            textInputLayoutEmployeeReviewInterval.setEnabled(true);

            textInputEditTextTitle.setEnabled(true);
            textInputEditTextAbb.setEnabled(true);
            textInputEditTextDescription.setEnabled(true);
            textInputEditTextSchoolDoctorName.setEnabled(true);
            textInputEditTextSchoolDoctorPhoneNumber.setEnabled(true);
            textInputEditTextExStudentProofTitle.setEnabled(true);
            textInputEditTextExStudentProofDescription.setEnabled(true);
            textInputEditTextPhone.setEnabled(true);
            textInputEditTextWebsite.setEnabled(true);
            textInputEditTextAddress.setEnabled(true);
            textInputEditTextPrincipal.setEnabled(true);
            textInputEditTextVicePrincipal.setEnabled(true);
            textInputEditTextContactName.setEnabled(true);
            textInputEditTextContactPhoneNumber.setEnabled(true);
            textInputEditTextContactEmailAddress.setEnabled(true);
            textInputEditTextSchoolStartTime.setEnabled(true);
            textInputEditTextSchoolEndTime.setEnabled(true);
            textInputEditTextNumberOfWorkingHours.setEnabled(true);
            textInputEditTextEmployeeReviewInterval.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxIsCoaching.setEnabled(false);
            checkBoxHasAlumniManagement.setEnabled(false);
            checkBoxHasEmployeeChatRoom.setEnabled(false);
            checkBoxHasExStudentChatRoom.setEnabled(false);
            checkBoxHasStaffChatRoom.setEnabled(false);
            checkBoxHasTeacherChatRoom.setEnabled(false);
            checkBoxHasSchoolBusService.setEnabled(false);
            checkBoxHasAutoConfirmEmployeeLocationAttendance.setEnabled(false);
            checkBoxHasAutoConfirmStudentLocationAttendance.setEnabled(false);
            checkBoxTrackEmployeeLocationDuringWorkingHours.setEnabled(false);
            checkBoxHasEmployeePerformanceReviews.setEnabled(false);
            checkBoxEmployeeReviewShow.setEnabled(false);
            checkBoxEmployeeReviewShowScores.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutSchoolDoctorName.setEnabled(false);
            textInputLayoutSchoolDoctorPhoneNumber.setEnabled(false);
            textInputLayoutExStudentProofTitle.setEnabled(false);
            textInputLayoutExStudentProofDescription.setEnabled(false);
            textInputLayoutPhone.setEnabled(false);
            textInputLayoutWebsite.setEnabled(false);
            textInputLayoutAddress.setEnabled(false);
            textInputLayoutPrincipal.setEnabled(false);
            textInputLayoutVicePrincipal.setEnabled(false);
            textInputLayoutContactName.setEnabled(false);
            textInputLayoutContactPhoneNumber.setEnabled(false);
            textInputLayoutContactEmailAddress.setEnabled(false);
            textInputLayoutSchoolStartTime.setEnabled(false);
            textInputLayoutSchoolEndTime.setEnabled(false);
            textInputLayoutNumberOfWorkingHours.setEnabled(false);
            textInputLayoutEmployeeReviewInterval.setEnabled(false);

            textInputEditTextTitle.setEnabled(false);
            textInputEditTextAbb.setEnabled(false);
            textInputEditTextDescription.setEnabled(false);
            textInputEditTextSchoolDoctorName.setEnabled(false);
            textInputEditTextSchoolDoctorPhoneNumber.setEnabled(false);
            textInputEditTextExStudentProofTitle.setEnabled(false);
            textInputEditTextExStudentProofDescription.setEnabled(false);
            textInputEditTextPhone.setEnabled(false);
            textInputEditTextWebsite.setEnabled(false);
            textInputEditTextAddress.setEnabled(false);
            textInputEditTextPrincipal.setEnabled(false);
            textInputEditTextVicePrincipal.setEnabled(false);
            textInputEditTextContactName.setEnabled(false);
            textInputEditTextContactPhoneNumber.setEnabled(false);
            textInputEditTextContactEmailAddress.setEnabled(false);
            textInputEditTextSchoolStartTime.setEnabled(false);
            textInputEditTextSchoolEndTime.setEnabled(false);
            textInputEditTextNumberOfWorkingHours.setEnabled(false);
            textInputEditTextEmployeeReviewInterval.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText("Settings for "+schoolTitle);

        if (!schoolTitle.equalsIgnoreCase("")) {
            textInputEditTextTitle.setText(schoolTitle);
        }

        if (!schoolAbb.equalsIgnoreCase("")) {
            textInputEditTextAbb.setText(schoolAbb);
        }

        if (!schoolDescription.equalsIgnoreCase("")) {
            textInputEditTextDescription.setText(schoolDescription);
        }

        if (!schoolDoctorName.equalsIgnoreCase("")) {
            textInputEditTextSchoolDoctorName.setText(schoolDoctorName);
        }

        if (!schoolDoctorPhoneNumber.equalsIgnoreCase("")) {
            textInputEditTextSchoolDoctorPhoneNumber.setText(schoolDoctorPhoneNumber);
        }

        if (!exStudentProofTitle.equalsIgnoreCase("")) {
            textInputEditTextExStudentProofTitle.setText(exStudentProofTitle);
        }

        if (!exStudentProofDescription.equalsIgnoreCase("")) {
            textInputEditTextExStudentProofDescription.setText(exStudentProofDescription);
        }

        if (!phone.equalsIgnoreCase("")) {
            textInputEditTextPhone.setText(phone);
        }

        if (!website.equalsIgnoreCase("")) {
            textInputEditTextWebsite.setText(website);
        }

        if (!address.equalsIgnoreCase("")) {
            textInputEditTextAddress.setText(address);
        }

        if (!principal.equalsIgnoreCase("")) {
            textInputEditTextPrincipal.setText(principal);
        }

        if (!vicePrincipal.equalsIgnoreCase("")) {
            textInputEditTextVicePrincipal.setText(vicePrincipal);
        }

        if (!referenceContactName.equalsIgnoreCase("")) {
            textInputEditTextContactName.setText(referenceContactName);
        }

        if (!referenceContactPhoneNumber.equalsIgnoreCase("")) {
            textInputEditTextContactPhoneNumber.setText(referenceContactPhoneNumber);
        }

        if (!referenceContactEmail.equalsIgnoreCase("")) {
            textInputEditTextContactEmailAddress.setText(referenceContactEmail);
        }

        if (!workingHoursStartTime.equalsIgnoreCase("")) {
            textInputEditTextSchoolStartTime.setText(workingHoursStartTime);
        }

        if (!workingHoursEndTime.equalsIgnoreCase("")) {
            textInputEditTextSchoolEndTime.setText(workingHoursEndTime);
        }

        if (!numberOfWorkingHours.equalsIgnoreCase("")) {
            textInputEditTextNumberOfWorkingHours.setText(numberOfWorkingHours);
        }

        if (employeeReviewInterval > 0) {
            textInputEditTextEmployeeReviewInterval.setText(String.valueOf(employeeReviewInterval));
        }

        if (schoolHasImage > 0) {
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        } else {
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }

        if (isCoaching > 0) {
            checkBoxIsCoaching.setChecked(true);
        } else {
            checkBoxIsCoaching.setChecked(false);
        }

        if (hasAlumniManagement > 0) {
            checkBoxHasAlumniManagement.setChecked(true);
        } else {
            checkBoxHasAlumniManagement.setChecked(false);
        }

        if (hasEmployeeChatRoom > 0) {
            checkBoxHasEmployeeChatRoom.setChecked(true);
        } else {
            checkBoxHasEmployeeChatRoom.setChecked(false);
        }

        if (hasExStudentChatRoom > 0) {
            checkBoxHasExStudentChatRoom.setChecked(true);
        } else {
            checkBoxHasExStudentChatRoom.setChecked(false);
        }

        if (hasStaffChatRoom > 0) {
            checkBoxHasStaffChatRoom.setChecked(true);
        } else {
            checkBoxHasStaffChatRoom.setChecked(false);
        }

        if (hasTeacherChatRoom > 0) {
            checkBoxHasTeacherChatRoom.setChecked(true);
        } else {
            checkBoxHasTeacherChatRoom.setChecked(false);
        }

        if (hasSchoolBusService > 0) {
            checkBoxHasSchoolBusService.setChecked(true);
        } else {
            checkBoxHasSchoolBusService.setChecked(false);
        }

        if (autoConfirmEmployeeLocationAttendance > 0) {
            checkBoxHasAutoConfirmEmployeeLocationAttendance.setChecked(true);
        } else {
            checkBoxHasAutoConfirmEmployeeLocationAttendance.setChecked(false);
        }

        if (autoConfirmStudentLocationAttendance > 0) {
            checkBoxHasAutoConfirmStudentLocationAttendance.setChecked(true);
        } else {
            checkBoxHasAutoConfirmStudentLocationAttendance.setChecked(false);
        }

        if (trackEmployeeLocationDuringWorkingHours > 0) {
            checkBoxTrackEmployeeLocationDuringWorkingHours.setChecked(true);
        } else {
            checkBoxTrackEmployeeLocationDuringWorkingHours.setChecked(false);
        }

        if (hasEmployeePerformanceReviews > 0) {
            checkBoxHasEmployeePerformanceReviews.setChecked(true);
            AnimationHelper.expand(linearLayoutEmployeeReviews);
        } else {
            checkBoxHasEmployeePerformanceReviews.setChecked(false);
            AnimationHelper.collapse(linearLayoutEmployeeReviews);
        }

        if (employeeReviewShow > 0) {
            checkBoxEmployeeReviewShow.setChecked(true);
        } else {
            checkBoxEmployeeReviewShow.setChecked(false);
        }

        if (employeeReviewShowScores > 0) {
            checkBoxEmployeeReviewShowScores.setChecked(true);
        } else {
            checkBoxEmployeeReviewShowScores.setChecked(false);
        }

        if (notificationHandBreak > 0) {
            fabNotificationHandBreak.setImageResource(R.drawable.ic_notifications_off_white_24dp);
            fabNotificationHandBreak.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ColorAttendanceAbsent)));
        } else {
            fabNotificationHandBreak.setImageResource(R.drawable.ic_notifications_active_white_24dp);
            fabNotificationHandBreak.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.ColorAttendancePresent)));
        }

        if(schoolHasImage > 0){
            if (schoolImageLink != null) {
                if (schoolImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(schoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(schoolImageLink)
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
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        }

        if (handlerHasImage > 0) {
            circleImageViewPicHandlerMain.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewHandlerMain.setVisibility(View.GONE);
            textViewAbbHandlerMain.setVisibility(View.GONE);

            if (handlerImageLink != null) {
                if (handlerImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(handlerImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicHandlerMain);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(handlerImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicHandlerMain);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicHandlerMain.getContext()).clear(
                        circleImageViewPicHandlerMain.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicHandlerMain.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicHandlerMain.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicHandlerMain.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            circleImageViewPicHandlerMain.setVisibility(View.GONE);

            relativeLayoutInnerTextViewHandlerMain.setVisibility(VISIBLE);
            textViewAbbHandlerMain.setVisibility(VISIBLE);

            textViewAbbHandlerMain.setText(handlerAbb);
            textViewAbbHandlerMain.setTypeface(mTypefaceHeading);
            textViewAbbHandlerMain.setTextColor(ContextCompat.getColor(textViewAbbHandlerMain.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewHandlerMain.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewHandlerMain.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbHandlerMain.setBackground(ContextCompat.getDrawable(textViewAbbHandlerMain.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (streamHasImage > 0) {
            circleImageViewPicStream.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewStream.setVisibility(View.GONE);
            textViewAbbStream.setVisibility(View.GONE);

            if (streamImageLink != null) {
                if (streamImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(streamImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicStream);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(streamImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicStream);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicStream.getContext()).clear(
                        circleImageViewPicStream.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicStream.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicStream.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicStream.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            circleImageViewPicStream.setVisibility(View.GONE);

            relativeLayoutInnerTextViewStream.setVisibility(VISIBLE);
            textViewAbbStream.setVisibility(VISIBLE);

            textViewAbbStream.setText(streamAbb);
            textViewAbbStream.setTypeface(mTypefaceHeading);
            textViewAbbStream.setTextColor(ContextCompat.getColor(textViewAbbStream.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewStream.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStream.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbStream.setBackground(ContextCompat.getDrawable(textViewAbbStream.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewHandlerMainTag.setText("Account handler - ");
        textViewHandlerMainTitle.setText(handlerName);
        textViewHandlerMainJobTitle.setText(handlerMainJobTitle);
        textViewHandlerMainPhoneNumber.setText(handlerPhoneNumber);
        textViewHandlerMainEmail.setText(handlerEmail);
        textViewStreamTitle.setText(streamName);
        textViewStreamTag.setText("Stream - ");
    }
}
