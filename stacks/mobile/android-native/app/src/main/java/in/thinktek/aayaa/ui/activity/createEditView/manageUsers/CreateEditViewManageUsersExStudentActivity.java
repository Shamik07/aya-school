package in.thinktek.aayaa.ui.activity.createEditView.manageUsers;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_CREATE_UPDATE_EX_STUDENT;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT;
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
import android.util.TypedValue;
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
import com.bumptech.glide.load.engine.DiskCacheStrategy;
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
import in.thinktek.aayaa.model.individual.manageUsers.IndividualExStudentModel;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualExStudentObjectModel;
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

public class CreateEditViewManageUsersExStudentActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageUsersExStudentActivity.class.getSimpleName();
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
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true,
            exStudentClassSelected = false,exStudentDivSelected = false;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",
            exStudentImageLink = "",exStudentFirstName = "",exStudentMiddleName = "",
            exStudentLastName = "",exStudentAbb = "",exStudentDateOfBirth = "",
            exStudentPhoneNumber = "",exStudentEmailAddress = "",exStudentSex = "",
            exStudentName = "",schoolName = "",schoolAbb = "",schoolImageLink = "",
            exStudentSchoolClassTitle = "",exStudentSchoolClassAbb = "",
            exStudentSchoolClassImageLink = "",exStudentSchoolDivisionTitle = "",
            exStudentSchoolDivisionAbb = "",exStudentSchoolDivisionImageLink = "", skypeId = "";
    int createdByHasImage = 0,exStudentHasImage = 0, exStudentReceiveSmsNotification = 0,
            exStudentActivateApp = 0,exStudentId = 0,
            schoolId = 0,schoolHasImage = 0,exStudentSchoolClassId = 0,
            exStudentSchoolClassHasImage = 0,exStudentSchoolDivisionId = 0,
            exStudentSchoolDivisionHasImage = 0, isFeaturedAlumnia = 0;

    private static final int REQUEST_SELECT_EX_STUDENT_CLASS = 4545;
    private static final int REQUEST_SELECT_EX_STUDENT_DIVISION = 5454;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    private AlertDialog mAlertDialog;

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
    TextInputLayout textInputLayoutExStudentDateOfBirth;
    EditText editTextExStudentDateOfBirth;
    TextView textViewExStudentSexTag;
    Spinner spinnerExStudentSex;
    CustomSpinnerSexAdapter customSpinnerExStudentSexAdapter;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    TextInputLayout textInputLayoutSkypeId;
    EditText editTextSkypeId;

    CardView cardViewExStudentClass;
    TextView textViewExStudentClassTag;
    LinearLayout linearLayoutMainExStudentClass;
    RelativeLayout relativeLayoutImageMainExStudentClass;
    RelativeLayout relativeLayoutOuterCircleImageViewExStudentClass;
    CircleImageView circleImageViewPicExStudentClass;
    RelativeLayout relativeLayoutInnerTextViewExStudentClass;
    TextView textViewAbbExStudentClass;
    TextView textViewExStudentClassTitle;
    Button buttonSelectExStudentClass;

    CardView cardViewExStudentDivision;
    TextView textViewExStudentDivisionTag;
    LinearLayout linearLayoutMainExStudentDivision;
    RelativeLayout relativeLayoutImageMainExStudentDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewExStudentDivision;
    CircleImageView circleImageViewPicExStudentDivision;
    RelativeLayout relativeLayoutInnerTextViewExStudentDivision;
    TextView textViewAbbExStudentDivision;
    TextView textViewExStudentDivisionTitle;
    Button buttonSelectExStudentDivision;

    CardView cardViewProfileSettings;
    CheckBox checkBoxExStudentReceiveSmsNotification;
    CheckBox checkBoxExStudentActivateApp;

    private int levelExStudentSex[] = {0, 1};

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

        setContentView(R.layout.activity_create_edit_manage_users_ex_students);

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
        textInputLayoutExStudentDateOfBirth = findViewById(R.id.text_input_layout_ex_student_date_of_birth);
        editTextExStudentDateOfBirth = findViewById(R.id.edit_text_ex_student_date_of_birth);
        textViewExStudentSexTag = findViewById(R.id.text_view_ex_student_sex_tag);
        spinnerExStudentSex = findViewById(R.id.spinner_ex_student_sex);
        customSpinnerExStudentSexAdapter = new CustomSpinnerSexAdapter(this, levelExStudentSex);
        spinnerExStudentSex.setAdapter(customSpinnerExStudentSexAdapter);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);

        cardViewExStudentClass = findViewById(R.id.card_view_ex_student_class);
        textViewExStudentClassTag = findViewById(R.id.text_view_ex_student_class_tag);
        linearLayoutMainExStudentClass = findViewById(R.id.linear_layout_main_ex_student_class);
        relativeLayoutImageMainExStudentClass = findViewById(R.id.relative_layout_image_main_ex_student_class);
        relativeLayoutOuterCircleImageViewExStudentClass = findViewById(R.id.relative_layout_outer_circle_image_view_ex_student_class);
        circleImageViewPicExStudentClass = findViewById(R.id.circle_image_view_pic_ex_student_class);
        relativeLayoutInnerTextViewExStudentClass = findViewById(R.id.relative_layout_inner_text_view_ex_student_class);
        textViewAbbExStudentClass = findViewById(R.id.text_view_abb_ex_student_class);
        textViewExStudentClassTitle = findViewById(R.id.text_view_ex_student_class_title);
        buttonSelectExStudentClass = findViewById(R.id.button_select_ex_student_class);

        cardViewExStudentDivision = findViewById(R.id.card_view_ex_student_division);
        textViewExStudentDivisionTag = findViewById(R.id.text_view_ex_student_division_tag);
        linearLayoutMainExStudentDivision = findViewById(R.id.linear_layout_main_ex_student_division);
        relativeLayoutImageMainExStudentDivision = findViewById(R.id.relative_layout_image_main_ex_student_division);
        relativeLayoutOuterCircleImageViewExStudentDivision = findViewById(R.id.relative_layout_outer_circle_image_view_ex_student_division);
        circleImageViewPicExStudentDivision = findViewById(R.id.circle_image_view_pic_ex_student_division);
        relativeLayoutInnerTextViewExStudentDivision = findViewById(R.id.relative_layout_inner_text_view_ex_student_division);
        textViewAbbExStudentDivision = findViewById(R.id.text_view_abb_ex_student_division);
        textViewExStudentDivisionTitle = findViewById(R.id.text_view_ex_student_division_title);
        buttonSelectExStudentDivision = findViewById(R.id.button_select_ex_student_division);

        cardViewProfileSettings = findViewById(R.id.card_view_profile_settings);
        checkBoxExStudentReceiveSmsNotification = findViewById(R.id.check_box_ex_student_receive_sms_notification);
        checkBoxExStudentActivateApp = findViewById(R.id.check_box_ex_student_activate_app);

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
        if (exStudentHasImage == 0) {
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
                    exStudentHasImage  = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    exStudentHasImage  = 0;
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
            editTextAbb.setHint("Ex-Student abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Ex-Student abbreviation");
        }

        textViewExStudentSexTag.setText("Sex");
        textViewExStudentSexTag.setTypeface(mTypefaceSubHeading);
        textViewExStudentSexTag.setTextColor(ContextCompat.getColor(textViewExStudentSexTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutExStudentDateOfBirth.setCounterEnabled(true);
        textInputLayoutExStudentDateOfBirth.setErrorEnabled(true);
        textInputLayoutExStudentDateOfBirth.setCounterMaxLength(10);
        textInputLayoutExStudentDateOfBirth.setTypeface(mTypefaceHeading);

        editTextExStudentDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextExStudentDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExStudentDateOfBirth.setHint("");
            editTextExStudentDateOfBirth.setHint("Ex-Student date of birth");
            editTextExStudentDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExStudentDateOfBirth.setHint("");
            textInputLayoutExStudentDateOfBirth.setHint("Ex-Student date of birth");
        }

        editTextExStudentDateOfBirth.setOnClickListener(new View.OnClickListener() {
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

                                editTextExStudentDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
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


        cardViewExStudentClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewExStudentClassTag.setText("Ex-student year - ");
        textViewExStudentClassTag.setTypeface(mTypefaceSubHeading);
        textViewExStudentClassTag.setTextColor(ContextCompat.getColor(textViewExStudentClassTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewExStudentClassTitle.setTypeface(mTypefaceHeading);
        textViewExStudentClassTitle.setTextColor(ContextCompat.getColor(textViewExStudentClassTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectExStudentClass.setText("Select year");
        buttonSelectExStudentClass.setTypeface(mTypefaceHeading);
        buttonSelectExStudentClass.setBackgroundColor(ContextCompat.getColor(buttonSelectExStudentClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectExStudentClass.setTextColor(ContextCompat.getColor(buttonSelectExStudentClass.getContext(), R.color.ColorWhite));
        buttonSelectExStudentClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select ex-student class");
                intent.putExtra("select","ex_student_class");
                intent.putExtra("type","all");
                intent.putExtra("id",SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_EX_STUDENT_CLASS);
            }
        });


        cardViewExStudentDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewExStudentDivisionTag.setText("Ex-student division - ");
        textViewExStudentDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewExStudentDivisionTag.setTextColor(ContextCompat.getColor(textViewExStudentDivisionTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewExStudentDivisionTitle.setTypeface(mTypefaceHeading);
        textViewExStudentDivisionTitle.setTextColor(ContextCompat.getColor(textViewExStudentDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectExStudentDivision.setText("Select batch");
        buttonSelectExStudentDivision.setTypeface(mTypefaceHeading);
        buttonSelectExStudentDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectExStudentDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectExStudentDivision.setTextColor(ContextCompat.getColor(buttonSelectExStudentDivision.getContext(), R.color.ColorWhite));
        buttonSelectExStudentDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select ex-student division");
                intent.putExtra("select","ex_student_division");
                intent.putExtra("type","ex_student_class");
                intent.putExtra("id",exStudentSchoolClassId);
                startActivityForResult(intent, REQUEST_SELECT_EX_STUDENT_DIVISION);
            }
        });
        

        cardViewProfileSettings.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxExStudentReceiveSmsNotification.setText("Ex-student can receive sms notifications");
        checkBoxExStudentReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxExStudentReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxExStudentReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    exStudentReceiveSmsNotification = 1;
                } else {
                    exStudentReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxExStudentActivateApp.setText("Activate app for ex-student");
        checkBoxExStudentActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxExStudentActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxExStudentActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    exStudentActivateApp = 1;
                } else {
                    exStudentActivateApp = 0;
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
                    if(editTextFirstName.getText().length() > 150){
                        setSnackbar("First name has to be less than 150 characters", "alert");
                    }else if (editTextFirstName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("First name cannot be blank ", "alert");
                    }else if(editTextMiddleName.getText().length() > 150){
                        setSnackbar("Middle name cannot be more than 150 characters", "alert");
                    }else if (editTextMiddleName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Middle name cannot be blank ", "alert");
                    }else if(editTextLastName.getText().length() > 150){
                        setSnackbar("Last name cannot be more than 150 characters", "alert");
                    }else if (editTextLastName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Last name cannot be blank", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Abbreviation cannot be blank", "alert");
                    }else if (editTextExStudentDateOfBirth.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Ex-Student date of birth cannot be blank", "alert");
                    }else if(editTextPhoneNumber.getText().length() > 20){
                        setSnackbar("Phone numbers cannot be more than 20 characters", "alert");
                    }else if (editTextPhoneNumber.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Phone numbers cannot be blank", "alert");
                    } else if (editTextSkypeId.getText().length() > 250) {
                        setSnackbar("Skype id cannot be more than 250 characters", "alert");
                    }else if(editTextEmailAddress.getText().length() > 150){
                        setSnackbar("Email addresses cannot be more than 150 characters", "alert");
                    }else if (editTextEmailAddress.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Email addresses cannot be blank", "alert");
                    }else if(!General.isEmailValid(editTextEmailAddress.getText().toString())){
                        setSnackbar("Please enter a valid email address", "alert");
                    }else if(exStudentHasImage > 0 && exStudentImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please select an image for the ex-student", "alert");
                    }else if (exStudentSchoolClassId == 0){
                        setSnackbar("Please select a ex-student year", "alert");
                    }else if(!exStudentClassSelected){
                        setSnackbar("Please select a ex-student year", "alert");
                    }else if (exStudentSchoolDivisionId == 0){
                        setSnackbar("Please select a ex-student batch", "alert");
                    }else if(!exStudentDivSelected){
                        setSnackbar("Please select a ex-student batch", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageUsersExStudentActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new ex-student");
                            }else{
                                progressDialog.setTitle("Updating ex-student");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            exStudentFirstName = editTextFirstName.getText().toString();
                            exStudentMiddleName = editTextMiddleName.getText().toString();
                            exStudentLastName = editTextLastName.getText().toString();
                            exStudentAbb = editTextAbb.getText().toString();
                            exStudentDateOfBirth = editTextExStudentDateOfBirth.getText().toString();
                            exStudentPhoneNumber = editTextPhoneNumber.getText().toString();
                            exStudentEmailAddress = editTextEmailAddress.getText().toString();
                            skypeId = editTextSkypeId.getText().toString();

                            if(spinnerExStudentSex.getSelectedItemPosition() > 0){
                                exStudentSex = "female";
                            }else{
                                exStudentSex = "male";
                            }

                            if(checkBoxHasImage.isChecked()){
                                exStudentHasImage = 1;
                                exStudentImageLink = exStudentImageLink;
                            }else{
                                exStudentHasImage = 0;
                                exStudentImageLink = "";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if(checkBoxExStudentReceiveSmsNotification.isChecked()){
                                exStudentReceiveSmsNotification = 1;
                            }else{
                                exStudentReceiveSmsNotification = 0;
                            }

                            if(checkBoxExStudentActivateApp.isChecked()){
                                exStudentActivateApp = 1;
                            }else{
                                exStudentActivateApp = 0;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + EX_STUDENT_CREATE_UPDATE_EX_STUDENT;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EX_STUDENT_CREATE_UPDATE_EX_STUDENT " + response);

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
                                                    setSnackbar("Ex-student has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create ex-student. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create ex-student. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create ex-student. Please try again","alert");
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
                                        params.put("ex_student_has_image", String.valueOf(exStudentHasImage));
                                        params.put("ex_student_image_link", exStudentImageLink);
                                        params.put("ex_student_first_name", exStudentFirstName);
                                        params.put("ex_student_middle_name", exStudentMiddleName);
                                        params.put("ex_student_last_name", exStudentLastName);
                                        params.put("ex_student_abb", exStudentAbb);
                                        params.put("ex_student_email_address", exStudentEmailAddress);
                                        params.put("ex_student_phone_number", exStudentPhoneNumber);
                                        params.put("ex_student_activate_app", String.valueOf(exStudentActivateApp));
                                        params.put("ex_student_receive_sms_notification", String.valueOf(exStudentReceiveSmsNotification));
                                        params.put("skype_id", skypeId);
                                        params.put("date_of_birth", exStudentDateOfBirth);
                                        params.put("sex", exStudentSex);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("ex_student_class_id", String.valueOf(exStudentSchoolClassId));
                                        params.put("ex_student_division_id", String.valueOf(exStudentSchoolDivisionId));

                                        params.put("ex_student_id", String.valueOf(exStudentId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "ex_student_has_image " + String.valueOf(exStudentHasImage));
                                        Log.d(TAG, "ex_student_image_link " + exStudentImageLink);
                                        Log.d(TAG, "ex_student_first_name " + exStudentFirstName);
                                        Log.d(TAG, "ex_student_middle_name " + exStudentMiddleName);
                                        Log.d(TAG, "ex_student_last_name " + exStudentLastName);
                                        Log.d(TAG, "ex_student_abb " + exStudentAbb);
                                        Log.d(TAG,"skype_id" + skypeId);
                                        Log.d(TAG, "ex_student_email_address " + exStudentEmailAddress);
                                        Log.d(TAG, "ex_student_phone_number " + exStudentPhoneNumber);
                                        Log.d(TAG, "ex_student_activate_app " + String.valueOf(exStudentActivateApp));
                                        Log.d(TAG, "ex_student_receive_sms_notification " + String.valueOf(exStudentReceiveSmsNotification));
                                        Log.d(TAG, "date_of_birth " + exStudentDateOfBirth);
                                        Log.d(TAG, "sex " + exStudentSex);
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "ex_student_class_id " + String.valueOf(exStudentSchoolClassId));
                                        Log.d(TAG, "ex_student_division_id " + String.valueOf(exStudentSchoolDivisionId));

                                        Log.d(TAG, "ex_student_id " + String.valueOf(exStudentId));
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
                                        Log.d(TAG, "Response EX_STUDENT_CREATE_UPDATE_EX_STUDENT " + response);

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
                                                    setSnackbar("Ex-student has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create ex-student. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create ex-student. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create ex-student. Please try again","alert");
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
                                        params.put("ex_student_has_image", String.valueOf(exStudentHasImage));
                                        params.put("ex_student_image_link", exStudentImageLink);
                                        params.put("ex_student_first_name", exStudentFirstName);
                                        params.put("ex_student_middle_name", exStudentMiddleName);
                                        params.put("ex_student_last_name", exStudentLastName);
                                        params.put("ex_student_abb", exStudentAbb);
                                        params.put("skype_id", skypeId);
                                        params.put("ex_student_email_address", exStudentEmailAddress);
                                        params.put("ex_student_phone_number", exStudentPhoneNumber);
                                        params.put("ex_student_activate_app", String.valueOf(exStudentActivateApp));
                                        params.put("ex_student_receive_sms_notification", String.valueOf(exStudentReceiveSmsNotification));
                                        params.put("date_of_birth", exStudentDateOfBirth);
                                        params.put("sex", exStudentSex);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("ex_student_class_id", String.valueOf(exStudentSchoolClassId));
                                        params.put("ex_student_division_id", String.valueOf(exStudentSchoolDivisionId));

                                        params.put("ex_student_id", String.valueOf(exStudentId));

                                        Log.d(TAG, "type " + USER_ID);
                                        Log.d(TAG, "ex_student_has_image " + String.valueOf(exStudentHasImage));
                                        Log.d(TAG, "ex_student_image_link " + exStudentImageLink);
                                        Log.d(TAG, "ex_student_first_name " + exStudentFirstName);
                                        Log.d(TAG, "ex_student_middle_name " + exStudentMiddleName);
                                        Log.d(TAG, "ex_student_last_name " + exStudentLastName);
                                        Log.d(TAG,"skype_id" + skypeId);
                                        Log.d(TAG, "ex_student_abb " + exStudentAbb);
                                        Log.d(TAG, "ex_student_email_address " + exStudentEmailAddress);
                                        Log.d(TAG, "ex_student_phone_number " + exStudentPhoneNumber);
                                        Log.d(TAG, "ex_student_activate_app " + String.valueOf(exStudentActivateApp));
                                        Log.d(TAG, "ex_student_receive_sms_notification " + String.valueOf(exStudentReceiveSmsNotification));
                                        Log.d(TAG, "date_of_birth " + exStudentDateOfBirth);
                                        Log.d(TAG, "sex " + exStudentSex);
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "ex_student_class_id " + String.valueOf(exStudentSchoolClassId));
                                        Log.d(TAG, "ex_student_division_id " + String.valueOf(exStudentSchoolDivisionId));

                                        Log.d(TAG, "ex_student_id " + String.valueOf(exStudentId));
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
            activityTitle = "Create a ex-student";
        }else{
            /*Get individual division*/
            exStudentId = getIntent().getIntExtra("ex_student_id",0);
            exStudentName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ exStudentName;
            if(exStudentId > 0){
                progressDialog = new ProgressDialog(CreateEditViewManageUsersExStudentActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching ex-student details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get ex-student details. Please try again","info");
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

                            params.put("ex_student_id", String.valueOf(exStudentId));
                            Log.d(TAG, "ex_student_id " + String.valueOf(exStudentId));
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
                            Log.d(TAG, "Response EX_STUDENT_GET_INDIVIDUAL_EX_STUDENT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get ex-student details. Please try again","info");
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

                            params.put("ex_student_id", String.valueOf(exStudentId));
                            Log.d(TAG, "ex_student_id " + String.valueOf(exStudentId));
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
                CoordinatorLayout contentView = findViewById(R.id.root_layout);
                contentView.getWindowVisibleDisplayFrame(r);
                int screenHeight = contentView.getRootView().getHeight();

                // r.bottom is the position above soft keypad or device button.
                // if keypad is shown, the r.bottom is smaller than that before.
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) {
                    // 0.15 ratio is perhaps enough to determine keypad height.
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
        IndividualExStudentModel individualExStudentModel;

        if (!response.isEmpty()) {
            IndividualExStudentObjectModel individualExStudentObjectModel = mGson.fromJson(response, IndividualExStudentObjectModel.class);
            error = individualExStudentObjectModel.isError();
            if(error){
                setSnackbar("Unable to get ex-student details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualExStudentModel = individualExStudentObjectModel.getIndividualExStudentModel();
                if(individualExStudentModel != null){
                    /*Set model variables and call setView*/

                    exStudentSchoolClassId = individualExStudentModel.getSchoolClassId();
                    exStudentSchoolClassTitle = individualExStudentModel.getClassName();
                    exStudentSchoolClassAbb = individualExStudentModel.getClassAbb();
                    exStudentSchoolClassHasImage = individualExStudentModel.getClassHasImage();
                    exStudentSchoolClassImageLink = individualExStudentModel.getClassImageLink();

                    exStudentSchoolDivisionId = individualExStudentModel.getSchoolDivisionId();
                    exStudentSchoolDivisionTitle = individualExStudentModel.getDivisionName();
                    exStudentSchoolDivisionAbb = individualExStudentModel.getDivisionAbb();
                    exStudentSchoolDivisionHasImage = individualExStudentModel.getDivisionHasImage();
                    exStudentSchoolDivisionImageLink = individualExStudentModel.getDivisionImageLink();

                    exStudentFirstName = individualExStudentModel.getExStudentFirstName();
                    exStudentMiddleName = individualExStudentModel.getExStudentMiddleName();
                    exStudentLastName = individualExStudentModel.getExStudentLastName();
                    exStudentAbb = individualExStudentModel.getExStudentAbb();
                    exStudentHasImage = individualExStudentModel.getExStudentHasImage();
                    exStudentImageLink = individualExStudentModel.getExStudentImageLink();
                    exStudentDateOfBirth = individualExStudentModel.getExStudentDateOfBirth();
                    exStudentSex = individualExStudentModel.getExStudentSex();
                    exStudentPhoneNumber = individualExStudentModel.getExStudentPhoneNumber();
                    exStudentEmailAddress = individualExStudentModel.getExStudentEmailAddress();

                    schoolId = individualExStudentModel.getSchoolId();
                    schoolName = individualExStudentModel.getSchoolName();
                    schoolAbb = individualExStudentModel.getSchoolAbb();
                    schoolHasImage = individualExStudentModel.getSchoolHasImage();
                    schoolImageLink = individualExStudentModel.getSchoolImageLink();

                    exStudentReceiveSmsNotification = individualExStudentModel.getExStudentReceiveSmsNotification();
                    exStudentActivateApp = individualExStudentModel.getExStudentActivateApp();

                    isDeleted = individualExStudentModel.getIsDeleted();
                    createdByName = individualExStudentModel.getCreatedByUserName();
                    createdByHasImage = individualExStudentModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualExStudentModel.getCreatedByUserImageLink();
                    createdByAbb = individualExStudentModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualExStudentModel.getCreatedByUserSubAccountType();
                    createdByDate = individualExStudentModel.getDateCreated();
                    createdByDateTag = individualExStudentModel.getDateModified();

                    isFeaturedAlumnia = individualExStudentModel.getIsFeaturedAlumnia();
                    skypeId = individualExStudentModel.getSkypeId();

                    if(exStudentSchoolClassId != 0){
                        exStudentClassSelected = true;
                    }else{
                        exStudentClassSelected = false;
                    }

                    if(exStudentSchoolDivisionId != 0){
                        exStudentDivSelected = true;
                    }else{
                        exStudentDivSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get ex-student details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get ex-student details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewExStudentClass.setVisibility(VISIBLE);
            cardViewExStudentDivision.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewExStudentClass.setVisibility(VISIBLE);
            cardViewExStudentDivision.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.show();

            if(exStudentSex.equalsIgnoreCase("male")){
                spinnerExStudentSex.setSelection(0);
            }else{
                spinnerExStudentSex.setSelection(1);
            }
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxExStudentReceiveSmsNotification.setEnabled(true);
            checkBoxExStudentActivateApp.setEnabled(true);

            textInputLayoutFirstName.setEnabled(true);
            textInputLayoutMiddleName.setEnabled(true);
            textInputLayoutLastName.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutExStudentDateOfBirth.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            textInputLayoutSkypeId.setEnabled(true);
            
            AnimationHelper.expand(buttonSelectExStudentClass);
            buttonSelectExStudentClass.setEnabled(true);

            AnimationHelper.expand(buttonSelectExStudentDivision);
            buttonSelectExStudentDivision.setEnabled(true);

            editTextFirstName.setEnabled(true);
            editTextMiddleName.setEnabled(true);
            editTextLastName.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextExStudentDateOfBirth.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            editTextSkypeId.setEnabled(true);
            
            circleImageView.setClickable(true);
            spinnerExStudentSex.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxExStudentReceiveSmsNotification.setEnabled(false);
            checkBoxExStudentActivateApp.setEnabled(false);

            textInputLayoutFirstName.setEnabled(false);
            textInputLayoutMiddleName.setEnabled(false);
            textInputLayoutLastName.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutExStudentDateOfBirth.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            textInputLayoutSkypeId.setEnabled(false);

            AnimationHelper.collapse(buttonSelectExStudentClass);
            buttonSelectExStudentClass.setEnabled(false);

            AnimationHelper.collapse(buttonSelectExStudentDivision);
            buttonSelectExStudentDivision.setEnabled(false);

            editTextFirstName.setEnabled(false);
            editTextMiddleName.setEnabled(false);
            editTextLastName.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextExStudentDateOfBirth.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            editTextSkypeId.setEnabled(false);

            circleImageView.setClickable(false);
            spinnerExStudentSex.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!exStudentFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(exStudentFirstName);
        }

        if (!exStudentMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(exStudentMiddleName);
        }

        if (!exStudentLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(exStudentLastName);
        }

        if (!exStudentAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(exStudentAbb);
        }

        if (!exStudentDateOfBirth.equalsIgnoreCase("")) {
            editTextExStudentDateOfBirth.setText(exStudentDateOfBirth);
        }

        if (!exStudentPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(exStudentPhoneNumber);
        }

        if (!exStudentEmailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(exStudentEmailAddress);
        }

        if (!skypeId.equalsIgnoreCase("")) {
            editTextSkypeId.setText(skypeId);
        }
        
        if(exStudentHasImage > 0){
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        }else{
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }

        if(exStudentReceiveSmsNotification > 0){
            checkBoxExStudentReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxExStudentReceiveSmsNotification.setChecked(false);
        }

        if(exStudentActivateApp > 0){
            checkBoxExStudentActivateApp.setChecked(true);
        }else{
            checkBoxExStudentActivateApp.setChecked(false);
        }

        if(spinnerExStudentSex.getSelectedItemPosition() > 0){
            exStudentSex = "female";
        }else{
            exStudentSex = "male";
        }

        if(exStudentClassSelected){
            AnimationHelper.expand(linearLayoutMainExStudentClass);
            buttonSelectExStudentClass.setText("Change year");
        }else{
            AnimationHelper.collapse(linearLayoutMainExStudentClass);
        }

        if(exStudentDivSelected){
            AnimationHelper.expand(linearLayoutMainExStudentDivision);
            buttonSelectExStudentDivision.setText("Change batch");
        }else{
            AnimationHelper.collapse(linearLayoutMainExStudentDivision);
        }
        
        /*Circle Image Code*/
        if (exStudentHasImage > 0) {
            if (exStudentImageLink != null) {
                if (exStudentImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(exStudentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(exStudentImageLink)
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

        if(exStudentClassSelected){
            if(exStudentSchoolClassHasImage > 0){
                relativeLayoutOuterCircleImageViewExStudentClass.setVisibility(View.VISIBLE);
                circleImageViewPicExStudentClass.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewExStudentClass.setVisibility(View.GONE);
                textViewAbbExStudentClass.setVisibility(View.GONE);

                if (exStudentSchoolClassImageLink != null) {
                    if (exStudentSchoolClassImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(exStudentSchoolClassImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicExStudentClass);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(exStudentSchoolClassImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicExStudentClass);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicExStudentClass.getContext()).clear(
                            circleImageViewPicExStudentClass.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicExStudentClass.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicExStudentClass.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicExStudentClass.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewExStudentClass.setVisibility(View.GONE);
                circleImageViewPicExStudentClass.setVisibility(View.GONE);

                relativeLayoutInnerTextViewExStudentClass.setVisibility(View.VISIBLE);
                textViewAbbExStudentClass.setVisibility(View.VISIBLE);

                textViewAbbExStudentClass.setText(exStudentSchoolClassAbb);
                textViewAbbExStudentClass.setTypeface(mTypefaceHeading);
                textViewAbbExStudentClass.setTextColor(ContextCompat.getColor(textViewAbbExStudentClass.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewExStudentClass.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewExStudentClass.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbExStudentClass.setBackground(ContextCompat.getDrawable(textViewAbbExStudentClass.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewExStudentClassTitle.setText(exStudentSchoolClassTitle);
            textViewExStudentClassTitle.setTypeface(mTypefaceHeading);
            textViewExStudentClassTitle.setTextColor(ContextCompat.getColor(textViewExStudentClassTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(exStudentDivSelected){
            if(exStudentSchoolDivisionHasImage > 0){
                relativeLayoutOuterCircleImageViewExStudentDivision.setVisibility(View.VISIBLE);
                circleImageViewPicExStudentDivision.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewExStudentDivision.setVisibility(View.GONE);
                textViewAbbExStudentDivision.setVisibility(View.GONE);

                if (exStudentSchoolDivisionImageLink != null) {
                    if (exStudentSchoolDivisionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(exStudentSchoolDivisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicExStudentDivision);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(exStudentSchoolDivisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicExStudentDivision);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicExStudentDivision.getContext()).clear(
                            circleImageViewPicExStudentDivision.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicExStudentDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicExStudentDivision.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicExStudentDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewExStudentDivision.setVisibility(View.GONE);
                circleImageViewPicExStudentDivision.setVisibility(View.GONE);

                relativeLayoutInnerTextViewExStudentDivision.setVisibility(View.VISIBLE);
                textViewAbbExStudentDivision.setVisibility(View.VISIBLE);

                textViewAbbExStudentDivision.setText(exStudentSchoolDivisionAbb);
                textViewAbbExStudentDivision.setTypeface(mTypefaceHeading);
                textViewAbbExStudentDivision.setTextColor(ContextCompat.getColor(textViewAbbExStudentDivision.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewExStudentDivision.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewExStudentDivision.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbExStudentDivision.setBackground(ContextCompat.getDrawable(textViewAbbExStudentDivision.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewExStudentDivisionTitle.setText(exStudentSchoolDivisionTitle);
            textViewExStudentDivisionTitle.setTypeface(mTypefaceHeading);
            textViewExStudentDivisionTitle.setTextColor(ContextCompat.getColor(textViewExStudentDivisionTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewExStudentClassTag.setText("Year - ");
        textViewExStudentClassTag.setTypeface(mTypefaceSubHeading);
        textViewExStudentClassTag.setTextColor(ContextCompat.getColor(textViewExStudentClassTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewExStudentDivisionTag.setText("Batch - ");
        textViewExStudentDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewExStudentDivisionTag.setTextColor(ContextCompat.getColor(textViewExStudentDivisionTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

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
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(createdByUserSubAccountType)));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(
                    relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),
                ColorProvider.ColorPrimary(createdByUserSubAccountType)));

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
                            ActivityCompat.requestPermissions(CreateEditViewManageUsersExStudentActivity.this,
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
                    exStudentImageLink = data.getStringExtra("file_path");

                    if (exStudentImageLink != null) {
                        if (exStudentImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(exStudentImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(exStudentImageLink)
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

                case REQUEST_SELECT_EX_STUDENT_CLASS:{
                    exStudentSchoolClassImageLink = data.getStringExtra("select_image_link");
                    exStudentSchoolClassHasImage = data.getIntExtra("select_has_image", 0);
                    exStudentSchoolClassId = data.getIntExtra("select_id",0);
                    exStudentSchoolClassTitle = data.getStringExtra("select_title");
                    exStudentSchoolClassAbb = data.getStringExtra("select_abb");
                    exStudentClassSelected = true;
                    setSnackbar("Ex-student class selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_EX_STUDENT_DIVISION:{
                    exStudentSchoolDivisionImageLink = data.getStringExtra("select_image_link");
                    exStudentSchoolDivisionHasImage = data.getIntExtra("select_has_image", 0);
                    exStudentSchoolDivisionId = data.getIntExtra("select_id",0);
                    exStudentSchoolDivisionTitle = data.getStringExtra("select_title");
                    exStudentSchoolDivisionAbb = data.getStringExtra("select_abb");
                    exStudentDivSelected = true;
                    setSnackbar("Ex-student division selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_EX_STUDENT_CLASS){
                exStudentClassSelected = false;
                setSnackbar("Failed to select ex-student class","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_EX_STUDENT_DIVISION){
                exStudentDivSelected = false;
                setSnackbar("Failed to select ex-student division","alert");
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
        uCrop.start(CreateEditViewManageUsersExStudentActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String exStudentTitleForFileTemp = exStudentName;
            String exStudentTitleForFile = exStudentTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("exStudent");
            String fileName = "record_exStudent_image_userId_" + String.valueOf(USER_ID) + "_" + exStudentTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersExStudentActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersExStudentActivity");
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
