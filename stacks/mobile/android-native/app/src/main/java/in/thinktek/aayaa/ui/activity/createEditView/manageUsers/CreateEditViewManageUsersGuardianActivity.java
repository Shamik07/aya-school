package in.thinktek.aayaa.ui.activity.createEditView.manageUsers;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GUARDIAN_CREATE_UPDATE_GUARDIAN;
import static in.thinktek.aayaa.tools.AppConstants.GUARDIAN_GET_INDIVIDUAL_GUARDIAN;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerSexAdapter;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualGuardianModel;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualGuardianObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewManageUsersGuardianActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageUsersGuardianActivity.class.getSimpleName();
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
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = false,studentSelected = false,
            classSelected = false, divisionSelected = false;
    private String type = "create",activityTitle,guardianImageLink = "",guardianFirstName = "",
            guardianMiddleName = "",guardianLastName = "",guardianAbb = "",guardianDateOfBirth = "",
            guardianPhoneNumber = "",guardianEmailAddress = "",guardianLocalAddress = "",
            studentUserSubAccountType = "",guardianName = "",className = "",divisionName = "",
    classImageLink = "", divisionImageLink = "",classAbb = "",divisionAbb = "",studentName = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",schoolName = "",schoolAbb = "",
            schoolImageLink = "", studentAbb = "",studentImageLink = "",
            guardianUserSubAccountType = "GuardianTypeA",guardianSex = "male";
    int createdByHasImage = 0,guardianHasImage = 0,guardianReceiveSmsNotification = 0,
            guardianActivateApp = 0,schoolDivId = 0,
            schoolClassId = 0,studentId = 0,guardianId = 0,
            schoolId = 0,schoolHasImage = 0,studentHasImage = 0,guardianCanLeaveFeedback = 0,
    classHasImage = 0, divisionHasImage = 0;

    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    private static final int REQUEST_SELECT_CLASS = 561;
    private static final int REQUEST_SELECT_DIVISION = 562;
    private static final int REQUEST_SELECT_STUDENT = 563;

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
    TextInputLayout textInputLayoutGuardianDateOfBirth;
    EditText editTextGuardianDateOfBirth;
    TextView textViewGuardianSexTag;
    Spinner spinnerGuardianSex;
    CustomSpinnerSexAdapter customSpinnerGuardianSexAdapter;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    TextInputLayout textInputLayoutLocalAddress;
    EditText editTextLocalAddress;
    TextInputLayout textInputLayoutSkypeId;
    EditText editTextSkypeId;
    TextInputLayout textInputLayoutRelationship;
    EditText editTextRelationship;

    CardView cardViewStudentClass;
    TextView textViewStudentClassTag;
    LinearLayout linearLayoutMainStudentClass;
    RelativeLayout relativeLayoutImageMainStudentClass;
    RelativeLayout relativeLayoutOuterCircleImageViewStudentClass;
    CircleImageView circleImageViewPicStudentClass;
    RelativeLayout relativeLayoutInnerTextViewStudentClass;
    TextView textViewAbbStudentClass;
    TextView textViewStudentClassTitle;
    Button buttonSelectStudentClass;

    CardView cardViewStudentDivision;
    TextView textViewStudentDivisionTag;
    LinearLayout linearLayoutMainStudentDivision;
    RelativeLayout relativeLayoutImageMainStudentDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewStudentDivision;
    CircleImageView circleImageViewPicStudentDivision;
    RelativeLayout relativeLayoutInnerTextViewStudentDivision;
    TextView textViewAbbStudentDivision;
    TextView textViewStudentDivisionTitle;
    Button buttonSelectStudentDivision;

    CardView cardViewStudent;
    TextView textViewStudentTag;
    LinearLayout linearLayoutMainStudent;
    RelativeLayout relativeLayoutImageMainStudent;
    RelativeLayout relativeLayoutOuterCircleImageViewStudent;
    CircleImageView circleImageViewPicStudent;
    RelativeLayout relativeLayoutInnerTextViewStudent;
    TextView textViewAbbStudent;
    TextView textViewStudentTitle;
    Button buttonSelectStudent;

    CardView cardViewProfileSettings;
    CheckBox checkBoxGuardianReceiveSmsNotification;
    CheckBox checkBoxGuardianActivateApp;
    CheckBox checkBoxGuardianCanLeaveFeedback;

    private int levelGuardianSex[] = {0, 1};
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    String skypeId = "", relationship = "";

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

        setContentView(R.layout.activity_create_edit_view_manage_users_guardian);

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
        textInputLayoutGuardianDateOfBirth = findViewById(R.id.text_input_layout_guardian_date_of_birth);
        editTextGuardianDateOfBirth = findViewById(R.id.edit_text_guardian_date_of_birth);
        textViewGuardianSexTag = findViewById(R.id.text_view_guardian_sex_tag);
        spinnerGuardianSex = findViewById(R.id.spinner_guardian_sex);
        customSpinnerGuardianSexAdapter = new CustomSpinnerSexAdapter(this, levelGuardianSex);
        spinnerGuardianSex.setAdapter(customSpinnerGuardianSexAdapter);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        textInputLayoutLocalAddress = findViewById(R.id.text_input_layout_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);
        textInputLayoutRelationship = findViewById(R.id.text_input_layout_relationship);
        editTextRelationship = findViewById(R.id.edit_text_relationship);

        cardViewStudentClass = findViewById(R.id.card_view_student_class);
        textViewStudentClassTag = findViewById(R.id.text_view_student_class_tag);
        linearLayoutMainStudentClass = findViewById(R.id.linear_layout_main_student_class);
        relativeLayoutImageMainStudentClass = findViewById(R.id.relative_layout_image_main_student_class);
        relativeLayoutOuterCircleImageViewStudentClass = findViewById(R.id.relative_layout_outer_circle_image_view_student_class);
        circleImageViewPicStudentClass = findViewById(R.id.circle_image_view_pic_student_class);
        relativeLayoutInnerTextViewStudentClass = findViewById(R.id.relative_layout_inner_text_view_student_class);
        textViewAbbStudentClass = findViewById(R.id.text_view_abb_student_class);
        textViewStudentClassTitle = findViewById(R.id.text_view_student_class_title);
        buttonSelectStudentClass = findViewById(R.id.button_select_student_class);

        cardViewStudentDivision = findViewById(R.id.card_view_student_division);
        textViewStudentDivisionTag = findViewById(R.id.text_view_student_division_tag);
        linearLayoutMainStudentDivision = findViewById(R.id.linear_layout_main_student_division);
        relativeLayoutImageMainStudentDivision = findViewById(R.id.relative_layout_image_main_student_division);
        relativeLayoutOuterCircleImageViewStudentDivision = findViewById(R.id.relative_layout_outer_circle_image_view_student_division);
        circleImageViewPicStudentDivision = findViewById(R.id.circle_image_view_pic_student_division);
        relativeLayoutInnerTextViewStudentDivision = findViewById(R.id.relative_layout_inner_text_view_student_division);
        textViewAbbStudentDivision = findViewById(R.id.text_view_abb_student_division);
        textViewStudentDivisionTitle = findViewById(R.id.text_view_student_division_title);
        buttonSelectStudentDivision = findViewById(R.id.button_select_student_division);

        cardViewStudent = findViewById(R.id.card_view_student);
        textViewStudentTag = findViewById(R.id.text_view_student_tag);
        linearLayoutMainStudent = findViewById(R.id.linear_layout_main_student);
        relativeLayoutImageMainStudent = findViewById(R.id.relative_layout_image_main_student);
        relativeLayoutOuterCircleImageViewStudent = findViewById(R.id.relative_layout_outer_circle_image_view_student);
        circleImageViewPicStudent = findViewById(R.id.circle_image_view_pic_student);
        relativeLayoutInnerTextViewStudent = findViewById(R.id.relative_layout_inner_text_view_student);
        textViewAbbStudent = findViewById(R.id.text_view_abb_student);
        textViewStudentTitle = findViewById(R.id.text_view_student_title);
        buttonSelectStudent = findViewById(R.id.button_select_student);

        cardViewProfileSettings = findViewById(R.id.card_view_profile_settings);
        checkBoxGuardianReceiveSmsNotification = findViewById(R.id.check_box_guardian_receive_sms_notification);
        checkBoxGuardianActivateApp = findViewById(R.id.check_box_guardian_activate_app);
        checkBoxGuardianCanLeaveFeedback = findViewById(R.id.check_box_guardian_can_leave_feedback);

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

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if(type.equalsIgnoreCase("create")){
            changesMade = true;
            canEdit = true;
        }else{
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
        if (guardianHasImage == 0) {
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
            editTextAbb.setHint("Guardian abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Guardian abbreviation");
        }

        textInputLayoutGuardianDateOfBirth.setCounterEnabled(true);
        textInputLayoutGuardianDateOfBirth.setErrorEnabled(true);
        textInputLayoutGuardianDateOfBirth.setCounterMaxLength(10);
        textInputLayoutGuardianDateOfBirth.setTypeface(mTypefaceHeading);

        editTextGuardianDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextGuardianDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianDateOfBirth.setHint("");
            editTextGuardianDateOfBirth.setHint("Guardian date of birth");
            editTextGuardianDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianDateOfBirth.setHint("");
            textInputLayoutGuardianDateOfBirth.setHint("Guardian date of birth");
        }
        editTextGuardianDateOfBirth.setOnClickListener(new View.OnClickListener() {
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

                                editTextGuardianDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textViewGuardianSexTag.setText("Guardian sex");
        textViewGuardianSexTag.setTypeface(mTypefaceSubHeading);
        textViewGuardianSexTag.setTextColor(ContextCompat.getColor(textViewGuardianSexTag.getContext(), ColorProvider.ColorSecondaryText()));
        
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

        textInputLayoutRelationship.setCounterEnabled(true);
        textInputLayoutRelationship.setErrorEnabled(true);
        textInputLayoutRelationship.setCounterMaxLength(50);
        textInputLayoutRelationship.setTypeface(mTypefaceHeading);

        editTextRelationship.setTypeface(mTypefaceSubHeading);
        editTextRelationship.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutRelationship.setHint("");
            editTextRelationship.setHint("Relationship");
            editTextRelationship.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextRelationship.setHint("");
            textInputLayoutRelationship.setHint("Relationship");
        }


        cardViewStudentClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStudentClassTag.setTypeface(mTypefaceSubHeading);
        textViewStudentClassTag.setTextColor(ContextCompat.getColor(textViewStudentClassTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewStudentClassTitle.setTypeface(mTypefaceHeading);
        textViewStudentClassTitle.setTextColor(ContextCompat.getColor(textViewStudentClassTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectStudentClass.setTypeface(mTypefaceHeading);
        buttonSelectStudentClass.setBackgroundColor(ContextCompat.getColor(buttonSelectStudentClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectStudentClass.setTextColor(ContextCompat.getColor(buttonSelectStudentClass.getContext(), R.color.ColorWhite));
        buttonSelectStudentClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select class");
                intent.putExtra("select","class");
                intent.putExtra("type","all_school");
                intent.putExtra("id",SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_CLASS);
            }
        });


        cardViewStudentDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStudentDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewStudentDivisionTag.setTextColor(ContextCompat.getColor(textViewStudentDivisionTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewStudentDivisionTitle.setTypeface(mTypefaceHeading);
        textViewStudentDivisionTitle.setTextColor(ContextCompat.getColor(textViewStudentDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectStudentDivision.setTypeface(mTypefaceHeading);
        buttonSelectStudentDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectStudentDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectStudentDivision.setTextColor(ContextCompat.getColor(buttonSelectStudentDivision.getContext(), R.color.ColorWhite));
        buttonSelectStudentDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select division");
                intent.putExtra("select","division");
                intent.putExtra("type","class");
                intent.putExtra("id",schoolClassId);
                startActivityForResult(intent, REQUEST_SELECT_DIVISION);
            }
        });


        cardViewStudent.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStudentTag.setTypeface(mTypefaceSubHeading);
        textViewStudentTag.setTextColor(ContextCompat.getColor(textViewStudentTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewStudentTitle.setTypeface(mTypefaceHeading);
        textViewStudentTitle.setTextColor(ContextCompat.getColor(textViewStudentTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectStudent.setTypeface(mTypefaceHeading);
        buttonSelectStudent.setBackgroundColor(ContextCompat.getColor(buttonSelectStudent.getContext(), R.color.ColorButtonSelect));
        buttonSelectStudent.setTextColor(ContextCompat.getColor(buttonSelectStudent.getContext(), R.color.ColorWhite));
        buttonSelectStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select student");
                intent.putExtra("select","student");
                intent.putExtra("type","division");
                intent.putExtra("id",schoolDivId);
                startActivityForResult(intent, REQUEST_SELECT_STUDENT);
            }
        });


        cardViewProfileSettings.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxGuardianReceiveSmsNotification.setText("Guardian can receive sms notifications");
        checkBoxGuardianReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianReceiveSmsNotification = 1;
                } else {
                    guardianReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxGuardianActivateApp.setText("Activate app for guardian");
        checkBoxGuardianActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianActivateApp = 1;
                } else {
                    guardianActivateApp = 0;
                }
            }
        });

        checkBoxGuardianCanLeaveFeedback.setText("Guardian can leave feedback for lectures");
        checkBoxGuardianCanLeaveFeedback.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianCanLeaveFeedback.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianCanLeaveFeedback.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianCanLeaveFeedback = 1;
                } else {
                    guardianCanLeaveFeedback = 0;
                }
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
                    } else if (editTextGuardianDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian date of birth cannot be blank", "alert");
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
                    } else if (guardianHasImage > 0 && guardianImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select an image for the guardian", "alert");
                    } else if (editTextSkypeId.getText().length() > 250) {
                        setSnackbar("Skype id cannot be more than 250 characters", "alert");
                    } else if (editTextRelationship.getText().length() > 50) {
                        setSnackbar("Relationship cannot be more than 50 characters", "alert");
                    } else if (editTextRelationship.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Relationship cannot be blank", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageUsersGuardianActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new guardian");
                            }else{
                                progressDialog.setTitle("Updating guardian");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            guardianFirstName = editTextFirstName.getText().toString();
                            guardianMiddleName = editTextMiddleName.getText().toString();
                            guardianLastName = editTextLastName.getText().toString();
                            guardianAbb = editTextAbb.getText().toString();
                            guardianDateOfBirth = editTextGuardianDateOfBirth.getText().toString();
                            guardianPhoneNumber = editTextPhoneNumber.getText().toString();
                            guardianEmailAddress = editTextEmailAddress.getText().toString();
                            guardianLocalAddress = editTextLocalAddress.getText().toString();
                            skypeId = editTextSkypeId.getText().toString();
                            relationship = editTextRelationship.getText().toString();
                            
                            if(checkBoxHasImage.isChecked()){
                                guardianHasImage = 1;
                                guardianImageLink = guardianImageLink;
                            }else{
                                guardianHasImage = 0;
                                guardianImageLink = "";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if(checkBoxGuardianReceiveSmsNotification.isChecked()){
                                guardianReceiveSmsNotification = 1;
                            }else{
                                guardianReceiveSmsNotification = 0;
                            }

                            if(checkBoxGuardianActivateApp.isChecked()){
                                guardianActivateApp = 1;
                            }else{
                                guardianActivateApp = 0;
                            }
                            
                            if (spinnerGuardianSex.getSelectedItemPosition() > 0) {
                                guardianSex = "female";
                            } else {
                                guardianSex = "male";
                            }

                            
                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if (checkBoxGuardianCanLeaveFeedback.isChecked()) {
                                guardianCanLeaveFeedback = 1;
                                guardianUserSubAccountType = "GuardianTypeA";
                            } else {
                                guardianCanLeaveFeedback = 0;
                                guardianUserSubAccountType = "GuardianTypeB";
                            }

                            final Context context = view.getContext();
                            String url = URL_API + GUARDIAN_CREATE_UPDATE_GUARDIAN;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response GUARDIAN_CREATE_UPDATE_GUARDIAN " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("Guardian has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create guardian. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create guardian. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create guardian. Please try again","alert");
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
                                        params.put("student_id", String.valueOf(studentId));
                                        params.put("guardian_id", String.valueOf(guardianId));
                                        params.put("guardian_user_sub_account_type", guardianUserSubAccountType);
                                        params.put("guardian_has_image", String.valueOf(guardianHasImage));
                                        params.put("guardian_image_link", guardianImageLink);
                                        params.put("guardian_first_name", guardianFirstName);
                                        params.put("guardian_middle_name", guardianMiddleName);
                                        params.put("guardian_last_name", guardianLastName);
                                        params.put("guardian_abb", guardianAbb);
                                        params.put("guardian_email_address", guardianEmailAddress);
                                        params.put("guardian_phone_number", guardianPhoneNumber);
                                        params.put("guardian_local_address", guardianLocalAddress);
                                        params.put("guardian_receive_sms_notification", String.valueOf(guardianReceiveSmsNotification));
                                        params.put("guardian_app_activate", String.valueOf(guardianActivateApp));
                                        params.put("skype_id", skypeId);
                                        params.put("relationship", relationship);

                                        params.put("guardian_date_of_birth", guardianDateOfBirth);
                                        params.put("guardian_sex", guardianSex);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("can_leave_feedback", String.valueOf(guardianCanLeaveFeedback));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"student_id" + String.valueOf(studentId));
                                        Log.d(TAG,"guardian_id" + String.valueOf(guardianId));
                                        Log.d(TAG,"guardian_user_sub_account_type" + guardianUserSubAccountType);
                                        Log.d(TAG,"guardian_has_image" + String.valueOf(guardianHasImage));
                                        Log.d(TAG,"guardian_image_link" + guardianImageLink);
                                        Log.d(TAG,"guardian_first_name" + guardianFirstName);
                                        Log.d(TAG,"guardian_middle_name" + guardianMiddleName);
                                        Log.d(TAG,"guardian_last_name" + guardianLastName);
                                        Log.d(TAG,"guardian_abb" + guardianAbb);
                                        Log.d(TAG,"guardian_email_address" + guardianEmailAddress);
                                        Log.d(TAG,"guardian_phone_number" + guardianPhoneNumber);
                                        Log.d(TAG,"guardian_local_address" + guardianLocalAddress);
                                        Log.d(TAG,"guardian_receive_sms_notification" + String.valueOf(guardianReceiveSmsNotification));
                                        Log.d(TAG,"guardian_app_activate" + String.valueOf(guardianActivateApp));
                                        Log.d(TAG,"skype_id" + skypeId);
                                        Log.d(TAG,"relationship" + relationship);

                                        Log.d(TAG,"guardian_date_of_birth" + guardianDateOfBirth);
                                        Log.d(TAG,"guardian_sex" + guardianSex);
                                        Log.d(TAG,"is_deleted" + String.valueOf(isDeleted));
                                        Log.d(TAG,"can_leave_feedback" + String.valueOf(guardianCanLeaveFeedback));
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
                                        Log.d(TAG, "Response GUARDIAN_CREATE_UPDATE_GUARDIAN " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("Guardian has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create guardian. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create guardian. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create guardian. Please try again","alert");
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
                                        params.put("student_id", String.valueOf(studentId));
                                        params.put("guardian_id", String.valueOf(guardianId));
                                        params.put("guardian_user_sub_account_type", guardianUserSubAccountType);
                                        params.put("guardian_has_image", String.valueOf(guardianHasImage));
                                        params.put("guardian_image_link", guardianImageLink);
                                        params.put("guardian_first_name", guardianFirstName);
                                        params.put("guardian_middle_name", guardianMiddleName);
                                        params.put("guardian_last_name", guardianLastName);
                                        params.put("guardian_abb", guardianAbb);
                                        params.put("guardian_email_address", guardianEmailAddress);
                                        params.put("guardian_phone_number", guardianPhoneNumber);
                                        params.put("guardian_local_address", guardianLocalAddress);
                                        params.put("guardian_receive_sms_notification", String.valueOf(guardianReceiveSmsNotification));
                                        params.put("guardian_app_activate", String.valueOf(guardianActivateApp));
                                        params.put("skype_id", skypeId);
                                        params.put("relationship", relationship);

                                        params.put("guardian_date_of_birth", guardianDateOfBirth);
                                        params.put("guardian_sex", guardianSex);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("can_leave_feedback", String.valueOf(guardianCanLeaveFeedback));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"student_id" + String.valueOf(studentId));
                                        Log.d(TAG,"guardian_id" + String.valueOf(guardianId));
                                        Log.d(TAG,"guardian_user_sub_account_type" + guardianUserSubAccountType);
                                        Log.d(TAG,"guardian_has_image" + String.valueOf(guardianHasImage));
                                        Log.d(TAG,"guardian_image_link" + guardianImageLink);
                                        Log.d(TAG,"guardian_first_name" + guardianFirstName);
                                        Log.d(TAG,"guardian_middle_name" + guardianMiddleName);
                                        Log.d(TAG,"guardian_last_name" + guardianLastName);
                                        Log.d(TAG,"guardian_abb" + guardianAbb);
                                        Log.d(TAG,"guardian_email_address" + guardianEmailAddress);
                                        Log.d(TAG,"guardian_phone_number" + guardianPhoneNumber);
                                        Log.d(TAG,"guardian_local_address" + guardianLocalAddress);
                                        Log.d(TAG,"guardian_receive_sms_notification" + String.valueOf(guardianReceiveSmsNotification));
                                        Log.d(TAG,"guardian_app_activate" + String.valueOf(guardianActivateApp));
                                        Log.d(TAG,"skype_id" + skypeId);
                                        Log.d(TAG,"relationship" + relationship);

                                        Log.d(TAG,"guardian_date_of_birth" + guardianDateOfBirth);
                                        Log.d(TAG,"guardian_sex" + guardianSex);
                                        Log.d(TAG,"is_deleted" + String.valueOf(isDeleted));
                                        Log.d(TAG,"can_leave_feedback" + String.valueOf(guardianCanLeaveFeedback));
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
                        }else{
                            noInternetError();
                        }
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
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create a guardian";
        }else{
            /*Get individual division*/
            guardianId = getIntent().getIntExtra("guardian_id",0);
            guardianName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ guardianName;
            if(guardianId > 0){
                progressDialog = new ProgressDialog(CreateEditViewManageUsersGuardianActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching guardian details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + GUARDIAN_GET_INDIVIDUAL_GUARDIAN;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response GUARDIAN_GET_INDIVIDUAL_GUARDIAN " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guardian details. Please try again","info");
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

                            params.put("guardian_id", String.valueOf(guardianId));
                            Log.d(TAG, "guardian_id " + String.valueOf(guardianId));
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
                                /* Restart app maybe */
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response GUARDIAN_GET_INDIVIDUAL_GUARDIAN " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guardian details. Please try again","info");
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

                            params.put("guardian_id", String.valueOf(guardianId));
                            Log.d(TAG, "guardian_id " + String.valueOf(guardianId));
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
                                /* Restart app maybe */
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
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
                coordinatorLayout.getWindowVisibleDisplayFrame(r);
                int screenHeight = coordinatorLayout.getRootView().getHeight();

                // r.bottom is the position above soft keypad or device button.
                // if keypad is shown, the r.bottom is smaller than that before.
                int keypadHeight = screenHeight - r.bottom;
                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.hide();
                    }else{
                        fabEdit.show();
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualGuardianModel individualGuardianModel;

        if (!response.isEmpty()) {
            IndividualGuardianObjectModel individualGuardianObjectModel = mGson.fromJson(response, IndividualGuardianObjectModel.class);
            error = individualGuardianObjectModel.isError();
            if(error){
                setSnackbar("Unable to get guardian details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualGuardianModel = individualGuardianObjectModel.getIndividualGuardianModel();
                if(individualGuardianModel != null){
                    /*Set model variables and call setView*/
                    guardianId = individualGuardianModel.getGuardianId();

                    schoolId = individualGuardianModel.getSchoolId();
                    schoolName = individualGuardianModel.getSchoolName();
                    schoolAbb = individualGuardianModel.getSchoolAbb();
                    schoolHasImage = individualGuardianModel.getSchoolHasImage();
                    schoolImageLink = individualGuardianModel.getSchoolImageLink();

                    studentId = individualGuardianModel.getStudentId();
                    studentName = individualGuardianModel.getStudentName();
                    studentAbb = individualGuardianModel.getStudentAbb();
                    studentHasImage = individualGuardianModel.getStudentHasImage();
                    studentImageLink = individualGuardianModel.getStudentImageLink();
                    studentUserSubAccountType = individualGuardianModel.getStudentUserSubAccountType();

                    schoolClassId = individualGuardianModel.getSchoolClassId();
                    className = individualGuardianModel.getClassName();
                    classAbb = individualGuardianModel.getClassAbb();
                    classHasImage = individualGuardianModel.getClassHasImage();
                    classImageLink = individualGuardianModel.getClassImageLink();

                    schoolDivId = individualGuardianModel.getSchoolDivId();
                    divisionName = individualGuardianModel.getDivisionName();
                    divisionAbb = individualGuardianModel.getDivisionAbb();
                    divisionHasImage = individualGuardianModel.getDivisionHasImage();
                    divisionImageLink = individualGuardianModel.getDivisionImageLink();

                    guardianFirstName = individualGuardianModel.getGuardianFirstName();
                    guardianMiddleName = individualGuardianModel.getGuardianMiddleName();
                    guardianLastName = individualGuardianModel.getGuardianLastName();
                    guardianAbb = individualGuardianModel.getGuardianAbb();
                    guardianHasImage = individualGuardianModel.getGuardianHasImage();
                    guardianImageLink = individualGuardianModel.getGuardianImageLink();
                    guardianPhoneNumber = individualGuardianModel.getGuardianPhoneNumber();
                    guardianEmailAddress = individualGuardianModel.getGuardianEmailAddress();
                    guardianLocalAddress = individualGuardianModel.getGuardianLocalAddress();
                    guardianSex = individualGuardianModel.getGuardianSex();
                    guardianUserSubAccountType = individualGuardianModel.getGuardianUserSubAccountType();
                    guardianCanLeaveFeedback = individualGuardianModel.getCanLeaveFeedback();

                    guardianReceiveSmsNotification = individualGuardianModel.getGuardianReceiveSmsNotification();
                    guardianActivateApp = individualGuardianModel.getGuardianActivateApp();
                    isDeleted = individualGuardianModel.getIsDeleted();

                    createdByName = individualGuardianModel.getCreatedByUserName();
                    createdByHasImage = individualGuardianModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualGuardianModel.getCreatedByUserImageLink();
                    createdByAbb = individualGuardianModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualGuardianModel.getCreatedByUserSubAccountType();
                    createdByDate = individualGuardianModel.getDateCreated();
                    createdByDateTag = individualGuardianModel.getDateModified();

                    skypeId = individualGuardianModel.getSkypeId();
                    relationship = individualGuardianModel.getRelationship();

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get guardian details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get guardian details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewStudentClass.setVisibility(VISIBLE);
            cardViewStudentDivision.setVisibility(VISIBLE);
            cardViewStudent.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewStudentClass.setVisibility(VISIBLE);
            cardViewStudentDivision.setVisibility(VISIBLE);
            cardViewStudent.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxGuardianReceiveSmsNotification.setEnabled(true);
            checkBoxGuardianActivateApp.setEnabled(true);
            checkBoxGuardianCanLeaveFeedback.setEnabled(true);

            textInputLayoutFirstName.setEnabled(true);
            textInputLayoutMiddleName.setEnabled(true);
            textInputLayoutLastName.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutGuardianDateOfBirth.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            textInputLayoutLocalAddress.setEnabled(true);
            textInputLayoutSkypeId.setEnabled(true);
            textInputLayoutRelationship.setEnabled(true);

            AnimationHelper.expand(buttonSelectStudentClass);
            buttonSelectStudentClass.setEnabled(true);

            AnimationHelper.expand(buttonSelectStudentDivision);
            buttonSelectStudentDivision.setEnabled(true);

            AnimationHelper.expand(buttonSelectStudent);
            buttonSelectStudent.setEnabled(true);

            editTextFirstName.setEnabled(true);
            editTextMiddleName.setEnabled(true);
            editTextLastName.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextGuardianDateOfBirth.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            editTextLocalAddress.setEnabled(true);
            editTextSkypeId.setEnabled(true);
            editTextRelationship.setEnabled(true);

            circleImageView.setClickable(true);

            spinnerGuardianSex.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxGuardianReceiveSmsNotification.setEnabled(false);
            checkBoxGuardianActivateApp.setEnabled(false);
            checkBoxGuardianCanLeaveFeedback.setEnabled(false);

            textInputLayoutFirstName.setEnabled(false);
            textInputLayoutMiddleName.setEnabled(false);
            textInputLayoutLastName.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutGuardianDateOfBirth.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            textInputLayoutLocalAddress.setEnabled(false);
            textInputLayoutSkypeId.setEnabled(false);
            textInputLayoutRelationship.setEnabled(false);

            AnimationHelper.expand(buttonSelectStudentClass);
            buttonSelectStudentClass.setEnabled(false);

            AnimationHelper.expand(buttonSelectStudentDivision);
            buttonSelectStudentDivision.setEnabled(false);

            AnimationHelper.expand(buttonSelectStudent);
            buttonSelectStudent.setEnabled(false);

            editTextFirstName.setEnabled(false);
            editTextMiddleName.setEnabled(false);
            editTextLastName.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextGuardianDateOfBirth.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            editTextLocalAddress.setEnabled(false);
            editTextSkypeId.setEnabled(false);
            editTextRelationship.setEnabled(false);

            circleImageView.setClickable(false);

            spinnerGuardianSex.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(
                    context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!guardianFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(guardianFirstName);
        }

        if (!guardianMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(guardianMiddleName);
        }

        if (!guardianLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(guardianLastName);
        }
        
        if (!guardianAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(guardianAbb);
        }

        if (!guardianDateOfBirth.equalsIgnoreCase("")) {
            editTextGuardianDateOfBirth.setText(guardianDateOfBirth);
        }

        if (!guardianPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(guardianPhoneNumber);
        }

        if (!guardianEmailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(guardianEmailAddress);
        }

        if (!guardianLocalAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(guardianLocalAddress);
        }

        if (!skypeId.equalsIgnoreCase("")) {
            editTextSkypeId.setText(skypeId);
        }

        if (!relationship.equalsIgnoreCase("")) {
            editTextRelationship.setText(relationship);
        }

        if(guardianHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(classSelected){
            AnimationHelper.expand(linearLayoutMainStudentClass);
            buttonSelectStudentClass.setText("Change class");
        }else{
            AnimationHelper.collapse(linearLayoutMainStudentClass);
        }

        if(divisionSelected){
            AnimationHelper.expand(linearLayoutMainStudentDivision);
            buttonSelectStudentDivision.setText("Change division");
        }else{
            AnimationHelper.collapse(linearLayoutMainStudentDivision);
        }

        if(studentSelected){
            AnimationHelper.expand(linearLayoutMainStudent);
            buttonSelectStudent.setText("Change student");
        }else{
            AnimationHelper.collapse(linearLayoutMainStudent);
        }

        if(guardianActivateApp > 0){
            checkBoxGuardianActivateApp.setChecked(true);
        }else{
            checkBoxGuardianActivateApp.setChecked(false);
        }

        if(guardianReceiveSmsNotification > 0){
            checkBoxGuardianReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxGuardianReceiveSmsNotification.setChecked(false);
        }

        if(guardianCanLeaveFeedback > 0){
            checkBoxGuardianCanLeaveFeedback.setChecked(true);
        }else{
            checkBoxGuardianCanLeaveFeedback.setChecked(false);
        }
        
        /*Circle Image Code*/
        if (guardianHasImage > 0) {
            if (guardianImageLink != null) {
                if (guardianImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guardianImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guardianImageLink)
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
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if(classSelected){
            if(classHasImage > 0){
                relativeLayoutOuterCircleImageViewStudentClass.setVisibility(View.VISIBLE);
                circleImageViewPicStudentClass.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStudentClass.setVisibility(View.GONE);
                textViewAbbStudentClass.setVisibility(View.GONE);

                if (classImageLink != null) {
                    if (classImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudentClass);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudentClass);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicStudentClass.getContext()).clear(
                            circleImageViewPicStudentClass.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicStudentClass.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicStudentClass.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicStudentClass.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewStudentClass.setVisibility(View.GONE);
                circleImageViewPicStudentClass.setVisibility(View.GONE);

                relativeLayoutInnerTextViewStudentClass.setVisibility(View.VISIBLE);
                textViewAbbStudentClass.setVisibility(View.VISIBLE);

                textViewAbbStudentClass.setText(classAbb);
                textViewAbbStudentClass.setTypeface(mTypefaceHeading);
                textViewAbbStudentClass.setTextColor(ContextCompat.getColor(textViewAbbStudentClass.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewStudentClass.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStudentClass.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbStudentClass.setBackground(ContextCompat.getDrawable(textViewAbbStudentClass.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewStudentClassTitle.setText(className);
            textViewStudentClassTitle.setTypeface(mTypefaceHeading);
            textViewStudentClassTitle.setTextColor(ContextCompat.getColor(textViewStudentClassTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewStudentClassTag.setText("Student class - ");
            textViewStudentClassTag.setTypeface(mTypefaceSubHeading);
            textViewStudentClassTag.setTextColor(ContextCompat.getColor(textViewStudentClassTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(divisionSelected){
            if(divisionHasImage > 0){
                relativeLayoutOuterCircleImageViewStudentDivision.setVisibility(View.VISIBLE);
                circleImageViewPicStudentDivision.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStudentDivision.setVisibility(View.GONE);
                textViewAbbStudentDivision.setVisibility(View.GONE);

                if (divisionImageLink != null) {
                    if (divisionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(divisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudentDivision);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(divisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudentDivision);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicStudentDivision.getContext()).clear(
                            circleImageViewPicStudentDivision.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicStudentDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicStudentDivision.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicStudentDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewStudentDivision.setVisibility(View.GONE);
                circleImageViewPicStudentDivision.setVisibility(View.GONE);

                relativeLayoutInnerTextViewStudentDivision.setVisibility(View.VISIBLE);
                textViewAbbStudentDivision.setVisibility(View.VISIBLE);

                textViewAbbStudentDivision.setText(divisionAbb);
                textViewAbbStudentDivision.setTypeface(mTypefaceHeading);
                textViewAbbStudentDivision.setTextColor(ContextCompat.getColor(
                        textViewAbbStudentDivision.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewStudentDivision.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewStudentDivision.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbStudentDivision.setBackground(ContextCompat.getDrawable(textViewAbbStudentDivision.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewStudentDivisionTitle.setText(divisionName);
            textViewStudentDivisionTitle.setTypeface(mTypefaceHeading);
            textViewStudentDivisionTitle.setTextColor(ContextCompat.getColor(textViewStudentDivisionTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewStudentDivisionTag.setText("Student division - ");
            textViewStudentDivisionTag.setTypeface(mTypefaceSubHeading);
            textViewStudentDivisionTag.setTextColor(ContextCompat.getColor(textViewStudentDivisionTag.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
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
                            ActivityCompat.requestPermissions(CreateEditViewManageUsersGuardianActivity.this,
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
                    guardianImageLink = data.getStringExtra("file_path");

                    if (guardianImageLink != null) {
                        if (guardianImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(guardianImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(guardianImageLink)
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
                }break;

                case REQUEST_SELECT_CLASS:{
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id",0);
                    className = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    classSelected = true;
                    setSnackbar("Class selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_DIVISION:{
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id",0);
                    divisionName = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;
                    setSnackbar("Division selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_STUDENT:{
                    studentImageLink = data.getStringExtra("select_image_link");
                    studentHasImage = data.getIntExtra("select_has_image", 0);
                    studentId = data.getIntExtra("select_id",0);
                    studentName = data.getStringExtra("select_title");
                    studentAbb = data.getStringExtra("select_abb");
                    studentSelected = true;
                    setSnackbar("Student selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_CLASS){
                classSelected = false;
                setSnackbar("Failed to select class","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_DIVISION){
                divisionSelected = false;
                setSnackbar("Failed to select division","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_STUDENT){
                studentSelected = false;
                setSnackbar("Failed to select student","alert");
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
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditViewManageUsersGuardianActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guardianTitleForFileTemp = guardianName;
            String guardianTitleForFile = guardianTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("guardian");
            String fileName = "record_guardian_image_userId_" + String.valueOf(USER_ID) + "_" + guardianTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersGuardianActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersGuardianActivity");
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
}
