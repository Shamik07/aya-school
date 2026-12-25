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
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ADMIN_CREATE_UPDATE_SCHOOL_ADMIN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ADMIN_GET_INDIVIDUAL_SCHOOL_ADMIN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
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
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerSexAdapter;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualSchoolAdminModel;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualSchoolAdminObjectModel;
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

public class CreateEditViewManageUsersSchoolAdminActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageUsersSchoolAdminActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,
            textViewAbbCreatedBy,textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;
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
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = false;
    private String type = "create",activityTitle,schoolAdminImageLink = "",schoolAdminFirstName = "",
            schoolAdminMiddleName = "",schoolAdminLastName = "",schoolAdminAbb = "",schoolAdminDateOfBirth = "",
            schoolAdminPhoneNumber = "",schoolAdminEmailAddress = "",schoolAdminLocalAddress = "",
            schoolAdminName = "", skypeId = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",schoolName = "",schoolAbb = "",
            schoolImageLink = "", schoolAdminSex = "male",schoolAdminJobTitle = "",
            schoolAdminUserSubAccountType = "SchoolAdmin";
    int createdByHasImage = 0,schoolAdminHasImage = 0,schoolAdminReceiveSmsNotification = 0,
            schoolAdminActivateApp = 0,schoolAdminId = 0,
            schoolId = 0,schoolHasImage = 0;

    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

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
    TextInputLayout textInputLayoutSchoolAdminDateOfBirth;
    EditText editTextSchoolAdminDateOfBirth;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    TextInputLayout textInputLayoutLocalAddress;
    EditText editTextLocalAddress;
    TextInputLayout textInputLayoutSkypeId;
    EditText editTextSkypeId;
    TextInputLayout textInputLayoutJobTitle;
    EditText editTextJobTitle;

    CardView cardViewProfileSettings;
    CheckBox checkBoxSchoolAdminReceiveSmsNotification;
    CheckBox checkBoxSchoolAdminActivateApp;
    TextView textViewSchoolAdminSexTag;
    Spinner spinnerSchoolAdminSex;
    CustomSpinnerSexAdapter customSpinnerSchoolAdminSexAdapter;

    Snackbar snackbar;

    private int levelEmployeeSex[] = {0, 1};
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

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

        setContentView(R.layout.activity_create_edit_manage_users_school_admin);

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
        textInputLayoutSchoolAdminDateOfBirth = findViewById(R.id.text_input_layout_school_admin_date_of_birth);
        editTextSchoolAdminDateOfBirth = findViewById(R.id.edit_text_school_admin_date_of_birth);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        textInputLayoutLocalAddress = findViewById(R.id.text_input_layout_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);
        textInputLayoutJobTitle = findViewById(R.id.text_input_layout_job_title);
        editTextJobTitle = findViewById(R.id.edit_text_job_title);

        cardViewProfileSettings = findViewById(R.id.card_view_profile_settings);
        checkBoxSchoolAdminReceiveSmsNotification = findViewById(R.id.check_box_school_admin_receive_sms_notification);
        checkBoxSchoolAdminActivateApp = findViewById(R.id.check_box_school_admin_activate_app);
        textViewSchoolAdminSexTag = findViewById(R.id.text_view_school_admin_sex_tag);
        spinnerSchoolAdminSex = findViewById(R.id.spinner_school_admin_sex);
        customSpinnerSchoolAdminSexAdapter = new CustomSpinnerSexAdapter(this, levelEmployeeSex);
        spinnerSchoolAdminSex.setAdapter(customSpinnerSchoolAdminSexAdapter);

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
        if (schoolAdminHasImage == 0) {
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
            editTextAbb.setHint("School admin abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("School admin abbreviation");
        }

        textInputLayoutSchoolAdminDateOfBirth.setCounterEnabled(true);
        textInputLayoutSchoolAdminDateOfBirth.setErrorEnabled(true);
        textInputLayoutSchoolAdminDateOfBirth.setCounterMaxLength(20);
        textInputLayoutSchoolAdminDateOfBirth.setTypeface(mTypefaceHeading);

        editTextSchoolAdminDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextSchoolAdminDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolAdminDateOfBirth.setHint("");
            editTextSchoolAdminDateOfBirth.setHint("School admin date of birth");
            editTextSchoolAdminDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolAdminDateOfBirth.setHint("");
            textInputLayoutSchoolAdminDateOfBirth.setHint("School admin date of birth");
        }

        editTextSchoolAdminDateOfBirth.setOnClickListener(new View.OnClickListener() {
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

                                editTextSchoolAdminDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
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
        checkBoxSchoolAdminReceiveSmsNotification.setText("School admin can receive sms notifications");
        checkBoxSchoolAdminReceiveSmsNotification.setTextColor(
                ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSchoolAdminReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxSchoolAdminReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    schoolAdminReceiveSmsNotification = 1;
                } else {
                    schoolAdminReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxSchoolAdminActivateApp.setText("Activate app for school admin");
        checkBoxSchoolAdminActivateApp.setTextColor(
                ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSchoolAdminActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxSchoolAdminActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    schoolAdminActivateApp = 1;
                } else {
                    schoolAdminActivateApp = 0;
                }
            }
        });

        textViewSchoolAdminSexTag.setText("Employee sex");
        textViewSchoolAdminSexTag.setTypeface(mTypefaceSubHeading);
        textViewSchoolAdminSexTag.setTextColor(
                ContextCompat.getColor(textViewSchoolAdminSexTag.getContext(), ColorProvider.ColorSecondaryText()));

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
                    } else if (editTextSchoolAdminDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("School admin date of birth cannot be blank", "alert");
                    } else if (editTextPhoneNumber.getText().length() > 20) {
                        setSnackbar("Phone numbers cannot be more than 20 characters", "alert");
                    } else if (editTextPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Phone numbers cannot be blank", "alert");
                    } else if (editTextEmailAddress.getText().length() > 150) {
                        setSnackbar("Email addresses cannot be more than 150 characters", "alert");
                    } else if (editTextEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Email addresses cannot be blank", "alert");
                    } else if (editTextLocalAddress.getText().length() > 500) {
                        setSnackbar("Local address cannot be more than 500 characters", "alert");
                    } else if (editTextSkypeId.getText().length() > 250) {
                        setSnackbar("Skype id cannot be more than 250 characters", "alert");
                    } else if (editTextJobTitle.getText().length() > 150) {
                        setSnackbar("Job title cannot be more than 150 characters", "alert");
                    } else if (editTextJobTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Job title cannot be blank", "alert");
                    } else if (!General.isEmailValid(editTextEmailAddress.getText().toString())) {
                        setSnackbar("Please enter a valid email address", "alert");
                    } else if (schoolAdminHasImage > 0 && schoolAdminImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select an image for the school admin", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageUsersSchoolAdminActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new school admin");
                            }else{
                                progressDialog.setTitle("Updating school admin");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            schoolAdminFirstName = editTextFirstName.getText().toString();
                            schoolAdminMiddleName = editTextMiddleName.getText().toString();
                            schoolAdminLastName = editTextLastName.getText().toString();
                            schoolAdminAbb = editTextAbb.getText().toString();
                            schoolAdminDateOfBirth = editTextSchoolAdminDateOfBirth.getText().toString();
                            schoolAdminPhoneNumber = editTextPhoneNumber.getText().toString();
                            schoolAdminEmailAddress = editTextEmailAddress.getText().toString();
                            schoolAdminLocalAddress = editTextLocalAddress.getText().toString();
                            schoolAdminJobTitle = editTextJobTitle.getText().toString();
                            skypeId = editTextSkypeId.getText().toString();

                            if(checkBoxHasImage.isChecked()){
                                schoolAdminHasImage = 1;
                                schoolAdminImageLink = schoolAdminImageLink;
                            }else{
                                schoolAdminHasImage = 0;
                                schoolAdminImageLink = "";
                            }

                            if(checkBoxSchoolAdminReceiveSmsNotification.isChecked()){
                                schoolAdminReceiveSmsNotification = 1;
                            }else{
                                schoolAdminReceiveSmsNotification = 0;
                            }

                            if(checkBoxSchoolAdminActivateApp.isChecked()){
                                schoolAdminActivateApp = 1;
                            }else{
                                schoolAdminActivateApp = 0;
                            }
                            
                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + SCHOOL_ADMIN_CREATE_UPDATE_SCHOOL_ADMIN;
                            fabSend.setEnabled(false);
                            if(IS_COMPRESSED > 0){
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SCHOOL_ADMIN_CREATE_UPDATE_SCHOOL_ADMIN " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        fabSend.setEnabled(true);

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                if(result){
                                                    setSnackbar("School admin has been created/updated","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create/update school admin. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create/update school admin. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create/update school admin. Please try again","alert");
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
                                        params.put("school_admin_id", String.valueOf(schoolAdminId));
                                        params.put("school_admin_has_image", String.valueOf(schoolAdminHasImage));
                                        params.put("school_admin_image_link", schoolAdminImageLink);
                                        params.put("school_admin_first_name", schoolAdminFirstName);
                                        params.put("school_admin_middle_name", schoolAdminMiddleName);
                                        params.put("school_admin_last_name", schoolAdminLastName);
                                        params.put("school_admin_abb", schoolAdminAbb);
                                        params.put("school_admin_email_address", schoolAdminEmailAddress);
                                        params.put("school_admin_phone_number", schoolAdminPhoneNumber);
                                        params.put("school_admin_local_address", schoolAdminLocalAddress);
                                        params.put("school_admin_job_title", schoolAdminJobTitle);
                                        params.put("skype_id", skypeId);
                                        params.put("school_admin_receive_sms_notification", String.valueOf(schoolAdminReceiveSmsNotification));
                                        params.put("school_admin_activate_app", String.valueOf(schoolAdminActivateApp));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("sex", schoolAdminSex);
                                        params.put("date_of_birth", schoolAdminDateOfBirth);

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"school_admin_id" + String.valueOf(schoolAdminId));
                                        Log.d(TAG,"school_admin_has_image" + String.valueOf(schoolAdminHasImage));
                                        Log.d(TAG,"school_admin_image_link" + schoolAdminImageLink);
                                        Log.d(TAG,"school_admin_first_name" + schoolAdminFirstName);
                                        Log.d(TAG,"school_admin_middle_name" + schoolAdminMiddleName);
                                        Log.d(TAG,"school_admin_last_name" + schoolAdminLastName);
                                        Log.d(TAG,"school_admin_abb" + schoolAdminAbb);
                                        Log.d(TAG,"skype_id" + skypeId);
                                        Log.d(TAG,"school_admin_email_address" + schoolAdminEmailAddress);
                                        Log.d(TAG,"school_admin_phone_number" + schoolAdminPhoneNumber);
                                        Log.d(TAG,"school_admin_local_address" + schoolAdminLocalAddress);
                                        Log.d(TAG,"school_admin_job_title " + schoolAdminJobTitle);
                                        Log.d(TAG,"school_admin_receive_sms_notification" + String.valueOf(schoolAdminReceiveSmsNotification));
                                        Log.d(TAG,"school_admin_activate_app" + String.valueOf(schoolAdminActivateApp));
                                        Log.d(TAG,"sex" + schoolAdminSex);
                                        Log.d(TAG,"date_of_birth" + schoolAdminDateOfBirth);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
                                        Log.d(TAG, "Response SCHOOL_ADMIN_CREATE_UPDATE_SCHOOL_ADMIN " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        fabSend.setEnabled(true);

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                if(result){
                                                    setSnackbar("School admin has been created/updated","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create/update school admin. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create/update school admin. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create/update school admin. Please try again","alert");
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
                                        params.put("school_admin_id", String.valueOf(schoolAdminId));
                                        params.put("school_admin_has_image", String.valueOf(schoolAdminHasImage));
                                        params.put("school_admin_image_link", schoolAdminImageLink);
                                        params.put("school_admin_first_name", schoolAdminFirstName);
                                        params.put("school_admin_middle_name", schoolAdminMiddleName);
                                        params.put("school_admin_last_name", schoolAdminLastName);
                                        params.put("school_admin_abb", schoolAdminAbb);
                                        params.put("skype_id", skypeId);
                                        params.put("school_admin_email_address", schoolAdminEmailAddress);
                                        params.put("school_admin_phone_number", schoolAdminPhoneNumber);
                                        params.put("school_admin_local_address", schoolAdminLocalAddress);
                                        params.put("school_admin_job_title", schoolAdminJobTitle);
                                        params.put("school_admin_receive_sms_notification", String.valueOf(schoolAdminReceiveSmsNotification));
                                        params.put("school_admin_activate_app", String.valueOf(schoolAdminActivateApp));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("sex", schoolAdminSex);
                                        params.put("date_of_birth", schoolAdminDateOfBirth);

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"school_admin_id" + String.valueOf(schoolAdminId));
                                        Log.d(TAG,"school_admin_has_image" + String.valueOf(schoolAdminHasImage));
                                        Log.d(TAG,"school_admin_image_link" + schoolAdminImageLink);
                                        Log.d(TAG,"school_admin_first_name" + schoolAdminFirstName);
                                        Log.d(TAG,"school_admin_middle_name" + schoolAdminMiddleName);
                                        Log.d(TAG,"school_admin_last_name" + schoolAdminLastName);
                                        Log.d(TAG,"skype_id" + skypeId);
                                        Log.d(TAG,"school_admin_abb" + schoolAdminAbb);
                                        Log.d(TAG,"school_admin_email_address" + schoolAdminEmailAddress);
                                        Log.d(TAG,"school_admin_phone_number" + schoolAdminPhoneNumber);
                                        Log.d(TAG,"school_admin_local_address" + schoolAdminLocalAddress);
                                        Log.d(TAG,"school_admin_job_title " + schoolAdminJobTitle);
                                        Log.d(TAG,"school_admin_receive_sms_notification" + String.valueOf(schoolAdminReceiveSmsNotification));
                                        Log.d(TAG,"school_admin_activate_app" + String.valueOf(schoolAdminActivateApp));
                                        Log.d(TAG,"sex" + schoolAdminSex);
                                        Log.d(TAG,"date_of_birth" + schoolAdminDateOfBirth);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
            activityTitle = "Create a school admin";
        }else{
            /*Get individual division*/
            schoolAdminId = getIntent().getIntExtra("school_admin_id",0);
            schoolAdminName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ schoolAdminName;
            if(schoolAdminId > 0){
                progressDialog = new ProgressDialog(CreateEditViewManageUsersSchoolAdminActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching school admin details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SCHOOL_ADMIN_GET_INDIVIDUAL_SCHOOL_ADMIN;
                final String key = "jsonIndividualSchoolAdmin" + USER_ID + USER_SUB_ACCOUNT_TYPE + SCHOOL_ADMIN_GET_INDIVIDUAL_SCHOOL_ADMIN + String.valueOf(schoolAdminId);

                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            onResponseCall(context,response,key);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get school admin details. Please try again","info");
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

                            params.put("school_admin_id", String.valueOf(schoolAdminId));
                            Log.d(TAG, "school_admin_id " + String.valueOf(schoolAdminId));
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
                            onResponseCall(context,response,key);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get school admin details. Please try again","info");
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

                            params.put("school_admin_id", String.valueOf(schoolAdminId));
                            Log.d(TAG, "school_admin_id " + String.valueOf(schoolAdminId));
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
                    fabEdit.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if(type.equalsIgnoreCase("create")){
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

    private void onResponseCall(Context context,String response,String key){
        Log.d(TAG, "Response SCHOOL_ADMIN_GET_INDIVIDUAL_SCHOOL_ADMIN " + response);

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualSchoolAdminModel individualSchoolAdminModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualSchoolAdminObjectModel individualSchoolAdminObjectModel = mGson.fromJson(response, IndividualSchoolAdminObjectModel.class);
            error = individualSchoolAdminObjectModel.isError();
            if(error){
                setSnackbar("Unable to get school admin details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualSchoolAdminModel = individualSchoolAdminObjectModel.getIndividualSchoolAdminModel();
                if(individualSchoolAdminModel != null){
                    /*Set model variables and call setView*/
                    schoolAdminId = individualSchoolAdminModel.getSchoolAdminId();

                    schoolId = individualSchoolAdminModel.getSchoolId();
                    schoolName = individualSchoolAdminModel.getSchoolName();
                    schoolAbb = individualSchoolAdminModel.getSchoolAbb();
                    schoolHasImage = individualSchoolAdminModel.getSchoolHasImage();
                    schoolImageLink = individualSchoolAdminModel.getSchoolImageLink();

                    schoolAdminUserSubAccountType = individualSchoolAdminModel.getUserSubAccountType();

                    schoolAdminFirstName = individualSchoolAdminModel.getSchoolAdminFirstName();
                    schoolAdminMiddleName = individualSchoolAdminModel.getSchoolAdminMiddleName();
                    schoolAdminLastName = individualSchoolAdminModel.getSchoolAdminLastName();
                    schoolAdminAbb = individualSchoolAdminModel.getSchoolAdminAbb();
                    schoolAdminJobTitle = individualSchoolAdminModel.getJobTitle();
                    schoolAdminHasImage = individualSchoolAdminModel.getSchoolAdminHasImage();
                    schoolAdminImageLink = individualSchoolAdminModel.getSchoolAdminImageLink();
                    schoolAdminPhoneNumber = individualSchoolAdminModel.getSchoolAdminPhoneNumber();
                    schoolAdminEmailAddress = individualSchoolAdminModel.getSchoolAdminEmailAddress();
                    schoolAdminLocalAddress = individualSchoolAdminModel.getSchoolAdminLocalAddress();
                    schoolAdminSex = individualSchoolAdminModel.getSchoolAdminSex();

                    isDeleted = individualSchoolAdminModel.getIsDeleted();
                    createdByName = individualSchoolAdminModel.getCreatedByUserName();
                    createdByHasImage = individualSchoolAdminModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualSchoolAdminModel.getCreatedByUserImageLink();
                    createdByAbb = individualSchoolAdminModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualSchoolAdminModel.getCreatedByUserSubAccountType();
                    createdByDate = individualSchoolAdminModel.getDateCreated();
                    createdByDateTag = individualSchoolAdminModel.getDateModified();

                    schoolAdminReceiveSmsNotification = individualSchoolAdminModel.getSchoolAdminReceiveSmsNotification();
                    schoolAdminActivateApp = individualSchoolAdminModel.getSchoolAdminActivateApp();
                    skypeId = individualSchoolAdminModel.getSkypeId();
                    schoolAdminDateOfBirth = individualSchoolAdminModel.getSchoolAdminDateOfBirth();

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get school admin details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get school admin details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.show();
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxSchoolAdminReceiveSmsNotification.setEnabled(true);
            checkBoxSchoolAdminActivateApp.setEnabled(true);

            textInputLayoutFirstName.setEnabled(true);
            textInputLayoutMiddleName.setEnabled(true);
            textInputLayoutLastName.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutSchoolAdminDateOfBirth.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            textInputLayoutLocalAddress.setEnabled(true);
            textInputLayoutJobTitle.setEnabled(true);
            textInputLayoutSkypeId.setEnabled(true);
            
            editTextFirstName.setEnabled(true);
            editTextMiddleName.setEnabled(true);
            editTextLastName.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextSchoolAdminDateOfBirth.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            editTextLocalAddress.setEnabled(true);
            editTextJobTitle.setEnabled(true);
            editTextSkypeId.setEnabled(true);
            
            circleImageView.setClickable(true);

            spinnerSchoolAdminSex.setEnabled(true);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxSchoolAdminReceiveSmsNotification.setEnabled(false);
            checkBoxSchoolAdminActivateApp.setEnabled(false);
            
            textInputLayoutFirstName.setEnabled(false);
            textInputLayoutMiddleName.setEnabled(false);
            textInputLayoutLastName.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            editTextSchoolAdminDateOfBirth.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            textInputLayoutLocalAddress.setEnabled(false);
            textInputLayoutJobTitle.setEnabled(false);
            textInputLayoutSkypeId.setEnabled(false);
            
            editTextFirstName.setEnabled(false);
            editTextMiddleName.setEnabled(false);
            editTextLastName.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextSchoolAdminDateOfBirth.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            editTextLocalAddress.setEnabled(false);
            editTextJobTitle.setEnabled(false);
            editTextSkypeId.setEnabled(false);

            circleImageView.setClickable(false);

            spinnerSchoolAdminSex.setEnabled(false);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!schoolAdminFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(schoolAdminFirstName);
        }

        if (!schoolAdminMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(schoolAdminMiddleName);
        }

        if (!schoolAdminLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(schoolAdminLastName);
        }

        if (!schoolAdminAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(schoolAdminAbb);
        }

        if (!schoolAdminDateOfBirth.equalsIgnoreCase("")) {
            editTextSchoolAdminDateOfBirth.setText(schoolAdminDateOfBirth);
        }

        if (!schoolAdminPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(schoolAdminPhoneNumber);
        }

        if (!schoolAdminEmailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(schoolAdminEmailAddress);
        }

        if (!schoolAdminLocalAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(schoolAdminLocalAddress);
        }


        if (!schoolAdminJobTitle.equalsIgnoreCase("")) {
            editTextJobTitle.setText(schoolAdminJobTitle);
        }

        if (!skypeId.equalsIgnoreCase("")) {
            editTextSkypeId.setText(skypeId);
        }

        
        if(schoolAdminHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }
        
        if(schoolAdminReceiveSmsNotification > 0){
            checkBoxSchoolAdminReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxSchoolAdminReceiveSmsNotification.setChecked(false);
        }

        if(schoolAdminActivateApp > 0){
            checkBoxSchoolAdminActivateApp.setChecked(true);
        }else{
            checkBoxSchoolAdminActivateApp.setChecked(false);
        }

        
        if(schoolAdminSex.equalsIgnoreCase("male")){
            spinnerSchoolAdminSex.setSelection(0,true);
        }else{
            spinnerSchoolAdminSex.setSelection(1,true);
        }

        /*Circle Image Code*/
        if (schoolAdminHasImage > 0) {
            if (schoolAdminImageLink != null) {
                if (schoolAdminImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(schoolAdminImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(schoolAdminImageLink)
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

        if (createdByHasImage > 0) {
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

        } else {
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext()
                ,ColorProvider.ColorSecondaryText()));

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext()
                ,ColorProvider.ColorUserPrimaryText(createdByUserSubAccountType)));

        textViewCreatedByDate.setText(createdByDate);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext()
                ,ColorProvider.ColorPrimaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext()
                ,ColorProvider.ColorSecondaryText()));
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
                            ActivityCompat.requestPermissions(CreateEditViewManageUsersSchoolAdminActivity.this,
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
                    schoolAdminImageLink = data.getStringExtra("file_path");

                    if (schoolAdminImageLink != null) {
                        if (schoolAdminImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(schoolAdminImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(schoolAdminImageLink)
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
                
                default: {
                    /*Do nothing*/
                }break;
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
        uCrop.start(CreateEditViewManageUsersSchoolAdminActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String schoolAdminTitleForFileTemp = schoolAdminName;
            String schoolAdminTitleForFile = schoolAdminTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("schoolAdmin");
            String fileName = "record_schoolAdmin_image_userId_" + String.valueOf(USER_ID) + "_" + schoolAdminTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersSchoolAdminActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersSchoolAdminActivity");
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
}
