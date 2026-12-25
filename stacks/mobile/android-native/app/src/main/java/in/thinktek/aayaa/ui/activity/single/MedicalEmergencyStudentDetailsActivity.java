package in.thinktek.aayaa.ui.activity.single;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.MEDICAL_EMERGENCY_DETAILS_MEDICAL_EMERGENCY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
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
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.medicalEmergency.IndividualStudentMedicalEmergencyModel;
import in.thinktek.aayaa.model.individual.medicalEmergency.IndividualStudentMedicalEmergencyObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

public class MedicalEmergencyStudentDetailsActivity extends AppCompatActivity {

    private static final String TAG = MedicalEmergencyStudentDetailsActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;
    private ScrollView scrollView;
    private String activityTitle, emergencyUserImageLink = "", emergencyUserName = "",dateOfBirth = "",
            phoneNumber = "",emailAddress = "",localAddress = "",familyDoctorName = "",
            familyDoctorPhoneNumber = "",bloodGroup = "",allergies = "",specialNeeds = "",
            schoolDoctorName = "", schoolDoctorPhoneNumber = "",emergencyUserSubAccountType = "",
            studentClassName = "",studentDivName = "",guardianOneUserSubAccountType = "",guardianOneEmail = "",
            guardianOneUserLastSeen = "",guardianOneName = "",guardianOneImageLink = "",guardianOnePhoneNumber = "",
            guardianOneAbb = "",guardianTwoUserSubAccountType = "",guardianTwoEmail = "",
            guardianTwoUserLastSeen = "",guardianTwoName = "",guardianTwoImageLink = "",guardianTwoPhoneNumber = "",
            guardianTwoAbb = "",guardianThreeUserSubAccountType = "",guardianThreeEmail = "",
            guardianThreeUserLastSeen = "",guardianThreeName = "",guardianThreeImageLink = "",guardianThreePhoneNumber = "",
            guardianThreeAbb = "",guardianFourUserSubAccountType = "",guardianFourEmail = "",
            guardianFourUserLastSeen = "",guardianFourName = "",guardianFourImageLink = "",guardianFourPhoneNumber = "",
            guardianFourAbb = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    int emergencyUserHasImage = 0, emergencyUserAccountId = 0,studentNumberOfGuardians = 0,
            guardianOneId = 0, guardianOneUserPrimeId = 0, guardianOneUserOnline,
            guardianOneHasImage = 0,guardianFourId = 0, guardianFourUserPrimeId = 0, guardianFourUserOnline,
            guardianFourHasImage = 0,guardianThreeId = 0, guardianThreeUserPrimeId = 0, guardianThreeUserOnline,
            guardianThreeHasImage = 0,guardianTwoId = 0, guardianTwoUserPrimeId = 0, guardianTwoUserOnline,
            guardianTwoHasImage = 0;
    
    Snackbar snackbar;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    CircleImageView circleImageView;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutName;
    EditText editTextName;
    TextInputLayout textInputLayoutClassName;
    EditText editTextClassName;
    TextInputLayout textInputLayoutDivisionName;
    EditText editTextDivisionName;
    TextInputLayout textInputLayoutDateOfBirth;
    EditText editTextDateOfBirth;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    FloatingActionButton fabCall;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    FloatingActionButton fabEmail;
    TextInputLayout textInputLayoutLocalAddress;
    EditText editTextLocalAddress;

    CardView cardViewMedicalInformation;
    LinearLayout linearLayoutMedicalInformation;
    TextInputLayout textInputLayoutBloodGroup;
    EditText editTextBloodGroup;
    TextInputLayout textInputLayoutAllergies;
    EditText editTextAllergies;
    TextInputLayout textInputLayoutSpecialNeeds;
    EditText editTextSpecialNeeds;

    CardView cardViewEmergencyNumbers;
    TextInputLayout textInputLayoutSchoolDoctorName;
    EditText editTextSchoolDoctorName;
    TextInputLayout textInputLayoutSchoolDoctorPhoneNumber;
    EditText editTextSchoolDoctorPhoneNumber;
    FloatingActionButton fabSchoolDoctorCall;
    TextInputLayout textInputLayoutDoctorName;
    EditText editTextDoctorName;
    TextInputLayout textInputLayoutDoctorPhoneNumber;
    EditText editTextDoctorPhoneNumber;
    FloatingActionButton fabDoctorCall;


    CardView cardViewGuardians;
    TextView textViewGuardiansTag;
    LinearLayout linearLayoutMainGuardianOne;
    RelativeLayout relativeLayoutImageMainGuardianOne, relativeLayoutOuterCircleImageViewGuardianOne,
            relativeLayoutInnerTextViewGuardianOne;
    CircleImageView circleImageViewPicGuardianOne;
    TextView textViewAbbGuardianOne, textViewGuardianOneName,
             textViewGuardianOneLastSeen;
    ImageView imageViewOnlineGuardianOne;
    TextInputLayout textInputLayoutGuardianOnePhoneNumber;
    EditText editTextGuardianOnePhoneNumber;
    FloatingActionButton fabGuardianOneCall;
    TextInputLayout textInputLayoutGuardianOneEmailAddress;
    EditText editTextGuardianOneEmailAddress;
    FloatingActionButton fabGuardianOneEmail;

    LinearLayout linearLayoutMainGuardianTwo;
    RelativeLayout relativeLayoutImageMainGuardianTwo, relativeLayoutOuterCircleImageViewGuardianTwo,
            relativeLayoutInnerTextViewGuardianTwo;
    CircleImageView circleImageViewPicGuardianTwo;
    TextView textViewAbbGuardianTwo, textViewGuardianTwoName,
            textViewGuardianTwoLastSeen;
    ImageView imageViewOnlineGuardianTwo;
    TextInputLayout textInputLayoutGuardianTwoPhoneNumber;
    EditText editTextGuardianTwoPhoneNumber;
    FloatingActionButton fabGuardianTwoCall;
    TextInputLayout textInputLayoutGuardianTwoEmailAddress;
    EditText editTextGuardianTwoEmailAddress;
    FloatingActionButton fabGuardianTwoEmail;

    LinearLayout linearLayoutMainGuardianThree;
    RelativeLayout relativeLayoutImageMainGuardianThree, relativeLayoutOuterCircleImageViewGuardianThree,
            relativeLayoutInnerTextViewGuardianThree;
    CircleImageView circleImageViewPicGuardianThree;
    TextView textViewAbbGuardianThree, textViewGuardianThreeName,
            textViewGuardianThreeLastSeen;
    ImageView imageViewOnlineGuardianThree;
    TextInputLayout textInputLayoutGuardianThreePhoneNumber;
    EditText editTextGuardianThreePhoneNumber;
    FloatingActionButton fabGuardianThreeCall;
    TextInputLayout textInputLayoutGuardianThreeEmailAddress;
    EditText editTextGuardianThreeEmailAddress;
    FloatingActionButton fabGuardianThreeEmail;

    LinearLayout linearLayoutMainGuardianFour;
    RelativeLayout relativeLayoutImageMainGuardianFour, relativeLayoutOuterCircleImageViewGuardianFour,
            relativeLayoutInnerTextViewGuardianFour;
    CircleImageView circleImageViewPicGuardianFour;
    TextView textViewAbbGuardianFour, textViewGuardianFourName,
            textViewGuardianFourLastSeen;
    ImageView imageViewOnlineGuardianFour;
    TextInputLayout textInputLayoutGuardianFourPhoneNumber;
    EditText editTextGuardianFourPhoneNumber;
    FloatingActionButton fabGuardianFourCall;
    TextInputLayout textInputLayoutGuardianFourEmailAddress;
    EditText editTextGuardianFourEmailAddress;
    FloatingActionButton fabGuardianFourEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr":{
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr":{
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
            default: {
                setTheme(R.style.GuestTheme);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        //supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        /*Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                window.setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_medical_emergency_student);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        
        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        
        
        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);

        
        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutName = findViewById(R.id.text_input_layout_name);
        editTextName = findViewById(R.id.edit_text_name);
        textInputLayoutClassName = findViewById(R.id.text_input_layout_class);
        editTextClassName = findViewById(R.id.edit_text_class);
        textInputLayoutDivisionName = findViewById(R.id.text_input_layout_division);
        editTextDivisionName = findViewById(R.id.edit_text_division);
        textInputLayoutDateOfBirth = findViewById(R.id.text_input_layout_date_of_birth);
        editTextDateOfBirth = findViewById(R.id.edit_text_date_of_birth);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        fabCall = findViewById(R.id.fab_call);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        fabEmail = findViewById(R.id.fab_email);
        textInputLayoutLocalAddress = findViewById(R.id.text_input_layout_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);
        
        
        cardViewMedicalInformation = findViewById(R.id.card_view_medical_information);
        linearLayoutMedicalInformation = findViewById(R.id.linear_layout_medical_information);
        textInputLayoutBloodGroup = findViewById(R.id.text_input_layout_blood_group);
        editTextBloodGroup = findViewById(R.id.edit_text_blood_group);
        textInputLayoutAllergies = findViewById(R.id.text_input_layout_allergies);
        editTextAllergies = findViewById(R.id.edit_text_allergies);
        textInputLayoutSpecialNeeds = findViewById(R.id.text_input_layout_special_needs);
        editTextSpecialNeeds = findViewById(R.id.edit_text_special_needs);
       
        
        cardViewEmergencyNumbers = findViewById(R.id.card_view_emergency_numbers);
        textInputLayoutSchoolDoctorName = findViewById(R.id.text_input_layout_school_doctor_name);
        editTextSchoolDoctorName = findViewById(R.id.edit_text_school_doctor_name);
        textInputLayoutSchoolDoctorPhoneNumber = findViewById(R.id.text_input_layout_school_doctor_phone_number);
        editTextSchoolDoctorPhoneNumber = findViewById(R.id.edit_text_school_doctor_phone_number);
        fabSchoolDoctorCall = findViewById(R.id.fab_school_doctor_call);
        textInputLayoutDoctorName = findViewById(R.id.text_input_layout_doctor_name);
        editTextDoctorName = findViewById(R.id.edit_text_doctor_name);
        textInputLayoutDoctorPhoneNumber = findViewById(R.id.text_input_layout_doctor_phone_number);
        editTextDoctorPhoneNumber = findViewById(R.id.edit_text_doctor_phone_number);
        fabDoctorCall = findViewById(R.id.fab_doctor_call);

        
        cardViewGuardians = findViewById(R.id.card_view_guardian);
        textViewGuardiansTag = findViewById(R.id.text_view_guardian_tag);

        linearLayoutMainGuardianOne = findViewById(R.id.linear_layout_main_guardian_one);
        relativeLayoutImageMainGuardianOne = findViewById(R.id.relative_layout_image_main_guardian_one);
        relativeLayoutOuterCircleImageViewGuardianOne = findViewById(R.id.relative_layout_outer_circle_image_view_guardian_one);
        circleImageViewPicGuardianOne = findViewById(R.id.circle_image_view_pic_guardian_one);
        relativeLayoutInnerTextViewGuardianOne = findViewById(R.id.relative_layout_inner_text_view_guardian_one);
        textViewAbbGuardianOne = findViewById(R.id.text_view_abb_guardian_one);
        imageViewOnlineGuardianOne = findViewById(R.id.image_view_user_online_guardian_one);
        textViewGuardianOneName = findViewById(R.id.text_view_guardian_one_name);
        textViewGuardianOneLastSeen = findViewById(R.id.text_view_last_seen_guardian_one);

        textInputLayoutGuardianOnePhoneNumber = findViewById(R.id.text_input_layout_phone_number_guardian_one);
        editTextGuardianOnePhoneNumber = findViewById(R.id.edit_text_phone_number_guardian_one);
        fabGuardianOneCall = findViewById(R.id.fab_call_guardian_one);

        textInputLayoutGuardianOneEmailAddress = findViewById(R.id.text_input_layout_email_address_guardian_one);
        editTextGuardianOneEmailAddress = findViewById(R.id.edit_text_email_address_guardian_one);
        fabGuardianOneEmail = findViewById(R.id.fab_email_guardian_one);

        linearLayoutMainGuardianTwo = findViewById(R.id.linear_layout_main_guardian_two);
        relativeLayoutImageMainGuardianTwo = findViewById(R.id.relative_layout_image_main_guardian_two);
        relativeLayoutOuterCircleImageViewGuardianTwo = findViewById(R.id.relative_layout_outer_circle_image_view_guardian_two);
        circleImageViewPicGuardianTwo = findViewById(R.id.circle_image_view_pic_guardian_two);
        relativeLayoutInnerTextViewGuardianTwo = findViewById(R.id.relative_layout_inner_text_view_guardian_two);
        textViewAbbGuardianTwo = findViewById(R.id.text_view_abb_guardian_two);
        imageViewOnlineGuardianTwo = findViewById(R.id.image_view_user_online_guardian_two);
        textViewGuardianTwoName = findViewById(R.id.text_view_guardian_two_name);
        textViewGuardianTwoLastSeen = findViewById(R.id.text_view_last_seen_guardian_two);

        textInputLayoutGuardianTwoPhoneNumber = findViewById(R.id.text_input_layout_phone_number_guardian_two);
        editTextGuardianTwoPhoneNumber = findViewById(R.id.edit_text_phone_number_guardian_two);
        fabGuardianTwoCall = findViewById(R.id.fab_call_guardian_two);

        textInputLayoutGuardianTwoEmailAddress = findViewById(R.id.text_input_layout_email_address_guardian_two);
        editTextGuardianTwoEmailAddress = findViewById(R.id.edit_text_email_address_guardian_two);
        fabGuardianTwoEmail = findViewById(R.id.fab_email_guardian_two);

        linearLayoutMainGuardianThree = findViewById(R.id.linear_layout_main_guardian_three);
        relativeLayoutImageMainGuardianThree = findViewById(R.id.relative_layout_image_main_guardian_three);
        relativeLayoutOuterCircleImageViewGuardianThree = findViewById(R.id.relative_layout_outer_circle_image_view_guardian_three);
        circleImageViewPicGuardianThree = findViewById(R.id.circle_image_view_pic_guardian_three);
        relativeLayoutInnerTextViewGuardianThree = findViewById(R.id.relative_layout_inner_text_view_guardian_three);
        textViewAbbGuardianThree = findViewById(R.id.text_view_abb_guardian_three);
        imageViewOnlineGuardianThree = findViewById(R.id.image_view_user_online_guardian_three);
        textViewGuardianThreeName = findViewById(R.id.text_view_guardian_three_name);
        textViewGuardianThreeLastSeen = findViewById(R.id.text_view_last_seen_guardian_three);

        textInputLayoutGuardianThreePhoneNumber = findViewById(R.id.text_input_layout_phone_number_guardian_three);
        editTextGuardianThreePhoneNumber = findViewById(R.id.edit_text_phone_number_guardian_three);
        fabGuardianThreeCall = findViewById(R.id.fab_call_guardian_three);

        textInputLayoutGuardianThreeEmailAddress = findViewById(R.id.text_input_layout_email_address_guardian_three);
        editTextGuardianThreeEmailAddress = findViewById(R.id.edit_text_email_address_guardian_three);
        fabGuardianThreeEmail = findViewById(R.id.fab_email_guardian_three);

        linearLayoutMainGuardianFour = findViewById(R.id.linear_layout_main_guardian_four);
        relativeLayoutImageMainGuardianFour = findViewById(R.id.relative_layout_image_main_guardian_four);
        relativeLayoutOuterCircleImageViewGuardianFour = findViewById(R.id.relative_layout_outer_circle_image_view_guardian_four);
        circleImageViewPicGuardianFour = findViewById(R.id.circle_image_view_pic_guardian_four);
        relativeLayoutInnerTextViewGuardianFour = findViewById(R.id.relative_layout_inner_text_view_guardian_four);
        textViewAbbGuardianFour = findViewById(R.id.text_view_abb_guardian_four);
        imageViewOnlineGuardianFour = findViewById(R.id.image_view_user_online_guardian_four);
        textViewGuardianFourName = findViewById(R.id.text_view_guardian_four_name);
        textViewGuardianFourLastSeen = findViewById(R.id.text_view_last_seen_guardian_four);

        textInputLayoutGuardianFourPhoneNumber = findViewById(R.id.text_input_layout_phone_number_guardian_four);
        editTextGuardianFourPhoneNumber = findViewById(R.id.edit_text_phone_number_guardian_four);
        fabGuardianFourCall = findViewById(R.id.fab_call_guardian_four);

        textInputLayoutGuardianFourEmailAddress = findViewById(R.id.text_input_layout_email_address_guardian_four);
        editTextGuardianFourEmailAddress = findViewById(R.id.edit_text_email_address_guardian_four);
        fabGuardianFourEmail = findViewById(R.id.fab_email_guardian_four);
        
        
        fabSend = findViewById(R.id.fab_send);
        
        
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

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        
        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutName.setCounterEnabled(true);
        textInputLayoutName.setErrorEnabled(true);
        textInputLayoutName.setCounterMaxLength(150);
        textInputLayoutName.setTypeface(mTypefaceHeading);

        editTextName.setTypeface(mTypefaceSubHeading);
        editTextName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutName.setHint("");
            editTextName.setHint("Name");
            editTextName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextName.setHint("");
            textInputLayoutName.setHint("Name");
        }

        textInputLayoutClassName.setCounterEnabled(true);
        textInputLayoutClassName.setErrorEnabled(true);
        textInputLayoutClassName.setCounterMaxLength(150);
        textInputLayoutClassName.setTypeface(mTypefaceHeading);

        editTextClassName.setTypeface(mTypefaceSubHeading);
        editTextClassName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutClassName.setHint("");
            editTextClassName.setHint("Class");
            editTextClassName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextClassName.setHint("");
            textInputLayoutClassName.setHint("Class");
        }

        textInputLayoutDivisionName.setCounterEnabled(true);
        textInputLayoutDivisionName.setErrorEnabled(true);
        textInputLayoutDivisionName.setCounterMaxLength(150);
        textInputLayoutDivisionName.setTypeface(mTypefaceHeading);

        editTextDivisionName.setTypeface(mTypefaceSubHeading);
        editTextDivisionName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDivisionName.setHint("");
            editTextDivisionName.setHint("Division");
            editTextDivisionName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDivisionName.setHint("");
            textInputLayoutDivisionName.setHint("Division");
        }
        
        textInputLayoutDateOfBirth.setCounterEnabled(true);
        textInputLayoutDateOfBirth.setErrorEnabled(true);
        textInputLayoutDateOfBirth.setCounterMaxLength(30);
        textInputLayoutDateOfBirth.setTypeface(mTypefaceHeading);

        editTextDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDateOfBirth.setHint("");
            editTextDateOfBirth.setHint("Date of birth");
            editTextDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDateOfBirth.setHint("");
            textInputLayoutDateOfBirth.setHint("Date of birth");
        }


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

        fabCall.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(emergencyUserSubAccountType)));
        fabCall.setSize(FloatingActionButton.SIZE_MINI);
        fabCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + phoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });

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

        fabEmail.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(emergencyUserSubAccountType)));
        fabEmail.setSize(FloatingActionButton.SIZE_MINI);
        fabEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[] { emailAddress });
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                setSnackbar("Emailing ...","info");
            }
        });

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

        
        cardViewMedicalInformation.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textInputLayoutBloodGroup.setCounterEnabled(true);
        textInputLayoutBloodGroup.setErrorEnabled(true);
        textInputLayoutBloodGroup.setCounterMaxLength(20);
        textInputLayoutBloodGroup.setTypeface(mTypefaceHeading);

        editTextBloodGroup.setTypeface(mTypefaceSubHeading);
        editTextBloodGroup.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutBloodGroup.setHint("");
            editTextBloodGroup.setHint("Blood group");
            editTextBloodGroup.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextBloodGroup.setHint("");
            textInputLayoutBloodGroup.setHint("Blood group");
        }

        textInputLayoutAllergies.setCounterEnabled(true);
        textInputLayoutAllergies.setErrorEnabled(true);
        textInputLayoutAllergies.setCounterMaxLength(500);
        textInputLayoutAllergies.setTypeface(mTypefaceHeading);

        editTextAllergies.setTypeface(mTypefaceSubHeading);
        editTextAllergies.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAllergies.setHint("");
            editTextAllergies.setHint("Allergies");
            editTextAllergies.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAllergies.setHint("");
            textInputLayoutAllergies.setHint("Allergies");
        }

        textInputLayoutSpecialNeeds.setCounterEnabled(true);
        textInputLayoutSpecialNeeds.setErrorEnabled(true);
        textInputLayoutSpecialNeeds.setCounterMaxLength(500);
        textInputLayoutSpecialNeeds.setTypeface(mTypefaceHeading);

        editTextSpecialNeeds.setTypeface(mTypefaceSubHeading);
        editTextSpecialNeeds.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSpecialNeeds.setHint("");
            editTextSpecialNeeds.setHint("Special needs");
            editTextSpecialNeeds.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSpecialNeeds.setHint("");
            textInputLayoutSpecialNeeds.setHint("Special needs");
        }
        
        
        cardViewEmergencyNumbers.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textInputLayoutSchoolDoctorName.setCounterEnabled(true);
        textInputLayoutSchoolDoctorName.setErrorEnabled(true);
        textInputLayoutSchoolDoctorName.setCounterMaxLength(150);
        textInputLayoutSchoolDoctorName.setTypeface(mTypefaceHeading);

        editTextSchoolDoctorName.setTypeface(mTypefaceSubHeading);
        editTextSchoolDoctorName.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolDoctorName.setHint("");
            editTextSchoolDoctorName.setHint("School doctor");
            editTextSchoolDoctorName.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolDoctorName.setHint("");
            textInputLayoutSchoolDoctorName.setHint("School doctor");
        }

        textInputLayoutSchoolDoctorPhoneNumber.setCounterEnabled(true);
        textInputLayoutSchoolDoctorPhoneNumber.setErrorEnabled(true);
        textInputLayoutSchoolDoctorPhoneNumber.setCounterMaxLength(20);
        textInputLayoutSchoolDoctorPhoneNumber.setTypeface(mTypefaceHeading);

        editTextSchoolDoctorPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextSchoolDoctorPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolDoctorPhoneNumber.setHint("");
            editTextSchoolDoctorPhoneNumber.setHint("School doctor phone number");
            editTextSchoolDoctorPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolDoctorPhoneNumber.setHint("");
            textInputLayoutSchoolDoctorPhoneNumber.setHint("School doctor phone number");
        }

        fabSchoolDoctorCall.setBackgroundColor(ContextCompat.getColor(this,
                R.color.ColorRed));
        fabSchoolDoctorCall.setSize(FloatingActionButton.SIZE_MINI);
        fabSchoolDoctorCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabSchoolDoctorCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + schoolDoctorPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });
        
        textInputLayoutDoctorName.setCounterEnabled(true);
        textInputLayoutDoctorName.setErrorEnabled(true);
        textInputLayoutDoctorName.setCounterMaxLength(150);
        textInputLayoutDoctorName.setTypeface(mTypefaceHeading);

        editTextDoctorName.setTypeface(mTypefaceSubHeading);
        editTextDoctorName.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorName.setHint("");
            editTextDoctorName.setHint("Personal doctor");
            editTextDoctorName.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDoctorName.setHint("");
            textInputLayoutDoctorName.setHint("Personal doctor");
        }

        textInputLayoutDoctorPhoneNumber.setCounterEnabled(true);
        textInputLayoutDoctorPhoneNumber.setErrorEnabled(true);
        textInputLayoutDoctorPhoneNumber.setCounterMaxLength(20);
        textInputLayoutDoctorPhoneNumber.setTypeface(mTypefaceHeading);

        editTextDoctorPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextDoctorPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorPhoneNumber.setHint("");
            editTextDoctorPhoneNumber.setHint("Personal doctor phone number");
            editTextDoctorPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDoctorPhoneNumber.setHint("");
            textInputLayoutDoctorPhoneNumber.setHint("Personal doctor phone number");
        }

        fabDoctorCall.setBackgroundColor(ContextCompat.getColor(this,
                R.color.ColorRed));
        fabDoctorCall.setSize(FloatingActionButton.SIZE_MINI);
        fabDoctorCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabDoctorCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + familyDoctorPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });

        
        cardViewGuardians.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewGuardiansTag.setText("Guardians");
        textViewGuardiansTag.setTypeface(mTypefaceSubHeading);
        textViewGuardiansTag.setTextColor(ContextCompat.getColor(textViewGuardiansTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        
        textViewGuardianOneName.setTypeface(mTypefaceHeading);
        textViewGuardianOneName.setTextColor(ContextCompat.getColor(textViewGuardianOneName.getContext(),
                ColorProvider.ColorPrimary("Guardian")));

        textViewGuardianOneLastSeen.setTypeface(mTypefaceSubHeading);
        textViewGuardianOneLastSeen.setTextColor(ContextCompat.getColor(textViewGuardianOneLastSeen.getContext(),
                ColorProvider.ColorSecondaryText()));
        
        textInputLayoutGuardianOnePhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianOnePhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianOnePhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianOnePhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianOnePhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianOnePhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOnePhoneNumber.setHint("");
            editTextGuardianOnePhoneNumber.setHint("Guardian one phone number");
            editTextGuardianOnePhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOnePhoneNumber.setHint("");
            textInputLayoutGuardianOnePhoneNumber.setHint("Guardian one phone number");
        }

        fabGuardianOneCall.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabGuardianOneCall.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianOneCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabGuardianOneCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + guardianOnePhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });
        
        textInputLayoutGuardianOneEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianOneEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianOneEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianOneEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianOneEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneEmailAddress.setHint("");
            editTextGuardianOneEmailAddress.setHint("Email address");
            editTextGuardianOneEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneEmailAddress.setHint("");
            textInputLayoutGuardianOneEmailAddress.setHint("Email address");
        }

        fabGuardianOneEmail.setBackgroundColor(ContextCompat.getColor(this, 
                ColorProvider.ColorPrimary("Guardian")));
        fabGuardianOneEmail.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianOneEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabGuardianOneEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[] { guardianOneEmail });
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                setSnackbar("Emailing ...","info");
            }
        });


        textViewGuardianTwoName.setTypeface(mTypefaceHeading);
        textViewGuardianTwoName.setTextColor(ContextCompat.getColor(textViewGuardianTwoName.getContext(),
                ColorProvider.ColorPrimary("Guardian")));

        textViewGuardianTwoLastSeen.setTypeface(mTypefaceSubHeading);
        textViewGuardianTwoLastSeen.setTextColor(ContextCompat.getColor(textViewGuardianTwoLastSeen.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianTwoPhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianTwoPhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianTwoPhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianTwoPhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianTwoPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoPhoneNumber.setHint("");
            editTextGuardianTwoPhoneNumber.setHint("Guardian one phone number");
            editTextGuardianTwoPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoPhoneNumber.setHint("");
            textInputLayoutGuardianTwoPhoneNumber.setHint("Guardian one phone number");
        }

        fabGuardianTwoCall.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabGuardianTwoCall.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianTwoCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabGuardianTwoCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + guardianTwoPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });

        textInputLayoutGuardianTwoEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianTwoEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianTwoEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianTwoEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianTwoEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoEmailAddress.setHint("");
            editTextGuardianTwoEmailAddress.setHint("Email address");
            editTextGuardianTwoEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoEmailAddress.setHint("");
            textInputLayoutGuardianTwoEmailAddress.setHint("Email address");
        }

        fabGuardianTwoEmail.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Guardian")));
        fabGuardianTwoEmail.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianTwoEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabGuardianTwoEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[] { guardianTwoEmail });
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                setSnackbar("Emailing ...","info");
            }
        });


        textViewGuardianThreeName.setTypeface(mTypefaceHeading);
        textViewGuardianThreeName.setTextColor(ContextCompat.getColor(textViewGuardianThreeName.getContext(),
                ColorProvider.ColorPrimary("Guardian")));

        textViewGuardianThreeLastSeen.setTypeface(mTypefaceSubHeading);
        textViewGuardianThreeLastSeen.setTextColor(ContextCompat.getColor(textViewGuardianThreeLastSeen.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianThreePhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianThreePhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianThreePhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianThreePhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianThreePhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreePhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreePhoneNumber.setHint("");
            editTextGuardianThreePhoneNumber.setHint("Guardian one phone number");
            editTextGuardianThreePhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreePhoneNumber.setHint("");
            textInputLayoutGuardianThreePhoneNumber.setHint("Guardian one phone number");
        }

        fabGuardianThreeCall.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabGuardianThreeCall.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianThreeCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabGuardianThreeCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + guardianThreePhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });

        textInputLayoutGuardianThreeEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianThreeEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianThreeEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianThreeEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianThreeEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeEmailAddress.setHint("");
            editTextGuardianThreeEmailAddress.setHint("Email address");
            editTextGuardianThreeEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeEmailAddress.setHint("");
            textInputLayoutGuardianThreeEmailAddress.setHint("Email address");
        }

        fabGuardianThreeEmail.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Guardian")));
        fabGuardianThreeEmail.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianThreeEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabGuardianThreeEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[] { guardianThreeEmail });
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                setSnackbar("Emailing ...","info");
            }
        });


        textViewGuardianFourName.setTypeface(mTypefaceHeading);
        textViewGuardianFourName.setTextColor(ContextCompat.getColor(textViewGuardianFourName.getContext(),
                ColorProvider.ColorPrimary("Guardian")));

        textViewGuardianFourLastSeen.setTypeface(mTypefaceSubHeading);
        textViewGuardianFourLastSeen.setTextColor(ContextCompat.getColor(textViewGuardianFourLastSeen.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianFourPhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianFourPhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianFourPhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianFourPhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianFourPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourPhoneNumber.setHint("");
            editTextGuardianFourPhoneNumber.setHint("Guardian one phone number");
            editTextGuardianFourPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourPhoneNumber.setHint("");
            textInputLayoutGuardianFourPhoneNumber.setHint("Guardian one phone number");
        }

        fabGuardianFourCall.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabGuardianFourCall.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianFourCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabGuardianFourCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + guardianFourPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
            }
        });

        textInputLayoutGuardianFourEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianFourEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianFourEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianFourEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianFourEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourEmailAddress.setHint("");
            editTextGuardianFourEmailAddress.setHint("Email address");
            editTextGuardianFourEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourEmailAddress.setHint("");
            textInputLayoutGuardianFourEmailAddress.setHint("Email address");
        }

        fabGuardianFourEmail.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Guardian")));
        fabGuardianFourEmail.setSize(FloatingActionButton.SIZE_MINI);
        fabGuardianFourEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabGuardianFourEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[] { guardianFourEmail });
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                setSnackbar("Emailing ...","info");
            }
        });
        

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        {
            /*Get individual*/
            emergencyUserAccountId = getIntent().getIntExtra("emergency_user_account_id",0);
            emergencyUserSubAccountType = getIntent().getStringExtra("emergency_user_sub_account_type");
            emergencyUserName = getIntent().getStringExtra("emergency_user_name");
            emergencyUserImageLink = getIntent().getStringExtra("emergency_user_image_link");
            emergencyUserHasImage = getIntent().getIntExtra("emergency_user_has_image",0);

            activityTitle = emergencyUserName;
            if(emergencyUserAccountId > 0){
                progressDialog = new ProgressDialog(MedicalEmergencyStudentDetailsActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching medical details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + MEDICAL_EMERGENCY_DETAILS_MEDICAL_EMERGENCY;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response MEDICAL_EMERGENCY_DETAILS_MEDICAL_EMERGENCY " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get medical details. Please try again","info");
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

                            params.put("emergency_user_account_id", String.valueOf(emergencyUserAccountId));
                            Log.d(TAG, "emergency_user_account_id " + String.valueOf(emergencyUserAccountId));
                            params.put("emergency_user_sub_account_type", emergencyUserSubAccountType);
                            Log.d(TAG, "emergency_user_sub_account_type " + emergencyUserSubAccountType);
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
                            Log.d(TAG, "Response MEDICAL_EMERGENCY_DETAILS_MEDICAL_EMERGENCY " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get medical details. Please try again","info");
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

                            params.put("emergency_user_account_id", String.valueOf(emergencyUserAccountId));
                            Log.d(TAG, "emergency_user_account_id " + String.valueOf(emergencyUserAccountId));
                            params.put("emergency_user_sub_account_type", emergencyUserSubAccountType);
                            Log.d(TAG, "emergency_user_sub_account_type " + emergencyUserSubAccountType);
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
                }
                else {
                    // keyboard is closed
                    fabSend.show();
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
        IndividualStudentMedicalEmergencyModel individualStudentMedicalEmergencyModel;

        if (!response.isEmpty()) {
            IndividualStudentMedicalEmergencyObjectModel individualStudentMedicalEmergencyObjectModel = mGson.fromJson(response, IndividualStudentMedicalEmergencyObjectModel.class);
            error = individualStudentMedicalEmergencyObjectModel.isError();
            if(error){
                setSnackbar("Unable to get medical details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualStudentMedicalEmergencyModel = individualStudentMedicalEmergencyObjectModel.getIndividualStudentMedicalEmergencyModel();
                if(individualStudentMedicalEmergencyModel != null){
                    /*Set model variables and call setView*/
                    phoneNumber = individualStudentMedicalEmergencyModel.getStudentPhoneNumber();
                    dateOfBirth = individualStudentMedicalEmergencyModel.getStudentDateOfBirth();
                    emailAddress = individualStudentMedicalEmergencyModel.getStudentEmailId();
                    localAddress = individualStudentMedicalEmergencyModel.getStudentLocalAddress();
                    familyDoctorName = individualStudentMedicalEmergencyModel.getStudentFamilyDoctorName();
                    familyDoctorPhoneNumber = individualStudentMedicalEmergencyModel.getStudentFamilyDoctorPhoneNumber();

                    bloodGroup = individualStudentMedicalEmergencyModel.getStudentBloodGroup();
                    allergies = individualStudentMedicalEmergencyModel.getStudentAllergies();
                    specialNeeds = individualStudentMedicalEmergencyModel.getStudentSpecialRequirement();
                    
                    schoolDoctorName = individualStudentMedicalEmergencyModel.getStudentSchoolDoctorName();
                    schoolDoctorPhoneNumber = individualStudentMedicalEmergencyModel.getStudentSchoolDoctorPhoneNumber();

                    studentClassName = individualStudentMedicalEmergencyModel.getStudentClassName();
                    studentDivName = individualStudentMedicalEmergencyModel.getStudentDivName();
                    studentNumberOfGuardians = individualStudentMedicalEmergencyModel.getStudentNumberOfGuardians();

                    guardianOneId = individualStudentMedicalEmergencyModel.getGuardianOneId();
                    guardianOneUserPrimeId = individualStudentMedicalEmergencyModel.getGuardianOneUserPrimeId();
                    guardianOneUserSubAccountType = individualStudentMedicalEmergencyModel.getGuardianOneUserSubAccountType();
                    guardianOneEmail = individualStudentMedicalEmergencyModel.getGuardianOneEmail();
                    guardianOneUserOnline = individualStudentMedicalEmergencyModel.getGuardianOneUserOnline();
                    guardianOneUserLastSeen = individualStudentMedicalEmergencyModel.getGuardianOneUserLastSeen();
                    guardianOneName = individualStudentMedicalEmergencyModel.getGuardianOneName();
                    guardianOneHasImage = individualStudentMedicalEmergencyModel.getGuardianOneHasImage();
                    guardianOneImageLink = individualStudentMedicalEmergencyModel.getGuardianOneImageLink();
                    guardianOnePhoneNumber = individualStudentMedicalEmergencyModel.getGuardianOnePhoneNumber();
                    guardianOneAbb = individualStudentMedicalEmergencyModel.getGuardianOneAbb();

                    guardianTwoId = individualStudentMedicalEmergencyModel.getGuardianTwoId();
                    guardianTwoUserPrimeId = individualStudentMedicalEmergencyModel.getGuardianTwoUserPrimeId();
                    guardianTwoUserSubAccountType = individualStudentMedicalEmergencyModel.getGuardianTwoUserSubAccountType();
                    guardianTwoEmail = individualStudentMedicalEmergencyModel.getGuardianTwoEmail();
                    guardianTwoUserOnline = individualStudentMedicalEmergencyModel.getGuardianTwoUserOnline();
                    guardianTwoUserLastSeen = individualStudentMedicalEmergencyModel.getGuardianTwoUserLastSeen();
                    guardianTwoName = individualStudentMedicalEmergencyModel.getGuardianTwoName();
                    guardianTwoHasImage = individualStudentMedicalEmergencyModel.getGuardianTwoHasImage();
                    guardianTwoImageLink = individualStudentMedicalEmergencyModel.getGuardianTwoImageLink();
                    guardianTwoPhoneNumber = individualStudentMedicalEmergencyModel.getGuardianTwoPhoneNumber();
                    guardianTwoAbb = individualStudentMedicalEmergencyModel.getGuardianTwoAbb();

                    guardianThreeId = individualStudentMedicalEmergencyModel.getGuardianThreeId();
                    guardianThreeUserPrimeId = individualStudentMedicalEmergencyModel.getGuardianThreeUserPrimeId();
                    guardianThreeUserSubAccountType = individualStudentMedicalEmergencyModel.getGuardianThreeUserSubAccountType();
                    guardianThreeEmail = individualStudentMedicalEmergencyModel.getGuardianThreeEmail();
                    guardianThreeUserOnline = individualStudentMedicalEmergencyModel.getGuardianThreeUserOnline();
                    guardianThreeUserLastSeen = individualStudentMedicalEmergencyModel.getGuardianThreeUserLastSeen();
                    guardianThreeName = individualStudentMedicalEmergencyModel.getGuardianThreeName();
                    guardianThreeHasImage = individualStudentMedicalEmergencyModel.getGuardianThreeHasImage();
                    guardianThreeImageLink = individualStudentMedicalEmergencyModel.getGuardianThreeImageLink();
                    guardianThreePhoneNumber = individualStudentMedicalEmergencyModel.getGuardianThreePhoneNumber();
                    guardianThreeAbb = individualStudentMedicalEmergencyModel.getGuardianThreeAbb();

                    guardianFourId = individualStudentMedicalEmergencyModel.getGuardianFourId();
                    guardianFourUserPrimeId = individualStudentMedicalEmergencyModel.getGuardianFourUserPrimeId();
                    guardianFourUserSubAccountType = individualStudentMedicalEmergencyModel.getGuardianFourUserSubAccountType();
                    guardianFourEmail = individualStudentMedicalEmergencyModel.getGuardianFourEmail();
                    guardianFourUserOnline = individualStudentMedicalEmergencyModel.getGuardianFourUserOnline();
                    guardianFourUserLastSeen = individualStudentMedicalEmergencyModel.getGuardianFourUserLastSeen();
                    guardianFourName = individualStudentMedicalEmergencyModel.getGuardianFourName();
                    guardianFourHasImage = individualStudentMedicalEmergencyModel.getGuardianFourHasImage();
                    guardianFourImageLink = individualStudentMedicalEmergencyModel.getGuardianFourImageLink();
                    guardianFourPhoneNumber = individualStudentMedicalEmergencyModel.getGuardianFourPhoneNumber();
                    guardianFourAbb = individualStudentMedicalEmergencyModel.getGuardianFourAbb();

                    setViews(this);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get medical details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get medical details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        cardViewImage.setVisibility(VISIBLE);
        cardViewDetails.setVisibility(VISIBLE);
        cardViewEmergencyNumbers.setVisibility(VISIBLE);
        cardViewMedicalInformation.setVisibility(VISIBLE);
        
        circleImageView.setClickable(false);

        textInputLayoutName.setEnabled(false);
        textInputLayoutClassName.setEnabled(false);
        textInputLayoutDivisionName.setEnabled(false);
        textInputLayoutDateOfBirth.setEnabled(false);
        textInputLayoutPhoneNumber.setEnabled(false);
        textInputLayoutEmailAddress.setEnabled(false);
        textInputLayoutLocalAddress.setEnabled(false);

        editTextName.setEnabled(false);
        editTextClassName.setEnabled(false);
        editTextDivisionName.setEnabled(false);
        editTextDateOfBirth.setEnabled(false);
        editTextPhoneNumber.setEnabled(false);
        editTextEmailAddress.setEnabled(false);
        editTextLocalAddress.setEnabled(false);

        textInputLayoutBloodGroup.setEnabled(false);
        textInputLayoutAllergies.setEnabled(false);
        textInputLayoutSpecialNeeds.setEnabled(false);

        editTextBloodGroup.setEnabled(false);
        editTextAllergies.setEnabled(false);
        editTextSpecialNeeds.setEnabled(false);

        textInputLayoutSchoolDoctorName.setEnabled(false);
        textInputLayoutSchoolDoctorPhoneNumber.setEnabled(false);
        textInputLayoutDoctorName.setEnabled(false);
        textInputLayoutDoctorPhoneNumber.setEnabled(false);
        
        editTextSchoolDoctorName.setEnabled(false);
        editTextSchoolDoctorPhoneNumber.setEnabled(false);
        editTextDoctorName.setEnabled(false);
        editTextDoctorPhoneNumber.setEnabled(false);

        textInputLayoutGuardianOnePhoneNumber.setEnabled(false);
        textInputLayoutGuardianOneEmailAddress.setEnabled(false);
        editTextGuardianOnePhoneNumber.setEnabled(false);
        editTextGuardianOneEmailAddress.setEnabled(false);

        textInputLayoutGuardianTwoPhoneNumber.setEnabled(false);
        textInputLayoutGuardianTwoEmailAddress.setEnabled(false);
        editTextGuardianTwoPhoneNumber.setEnabled(false);
        editTextGuardianTwoEmailAddress.setEnabled(false);

        textInputLayoutGuardianThreePhoneNumber.setEnabled(false);
        textInputLayoutGuardianThreeEmailAddress.setEnabled(false);
        editTextGuardianThreePhoneNumber.setEnabled(false);
        editTextGuardianThreeEmailAddress.setEnabled(false);

        textInputLayoutGuardianFourPhoneNumber.setEnabled(false);
        textInputLayoutGuardianFourEmailAddress.setEnabled(false);
        editTextGuardianFourPhoneNumber.setEnabled(false);
        editTextGuardianFourEmailAddress.setEnabled(false);

        textViewActivityTitle.setText(activityTitle);

        if (!emergencyUserName.equalsIgnoreCase("")) {
            editTextName.setText(emergencyUserName);
        }

        if (!studentClassName.equalsIgnoreCase("")) {
            editTextClassName.setText(studentClassName);
        }

        if (!studentDivName.equalsIgnoreCase("")) {
            editTextDivisionName.setText(studentDivName);
        }

        if (!dateOfBirth.equalsIgnoreCase("")) {
            editTextDateOfBirth.setText(dateOfBirth);
        }

        if (!phoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(phoneNumber);
        }

        if (!emailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(emailAddress);
        }

        if (!localAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(localAddress);
        }

        if (!bloodGroup.equalsIgnoreCase("")) {
            editTextBloodGroup.setText(bloodGroup);
        }

        if (!allergies.equalsIgnoreCase("")) {
            editTextAllergies.setText(allergies);
        }

        if (!specialNeeds.equalsIgnoreCase("")) {
            editTextSpecialNeeds.setText(specialNeeds);
        }

        if (!schoolDoctorName.equalsIgnoreCase("")) {
            editTextSchoolDoctorName.setText(schoolDoctorName);
        }

        if (!schoolDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextSchoolDoctorPhoneNumber.setText(schoolDoctorPhoneNumber);
        }

        if (!familyDoctorName.equalsIgnoreCase("")) {
            editTextDoctorName.setText(familyDoctorName);
        }

        if (!familyDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextDoctorPhoneNumber.setText(familyDoctorPhoneNumber);
        }

        if(studentNumberOfGuardians > 0){
            cardViewGuardians.setVisibility(VISIBLE);

            linearLayoutMainGuardianOne.setVisibility(VISIBLE);
            relativeLayoutImageMainGuardianOne.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type","view");

                    launchNewIntent.putExtra("user_name",guardianOneName);
                    launchNewIntent.putExtra("user_abb",guardianOneAbb);
                    launchNewIntent.putExtra("user_has_image",guardianOneHasImage);
                    launchNewIntent.putExtra("user_image_link",guardianOneImageLink);
                    launchNewIntent.putExtra("user_sub_account_type",guardianOneUserSubAccountType);
                    launchNewIntent.putExtra("user_is_online",guardianOneUserOnline);
                    launchNewIntent.putExtra("user_prime_id",guardianOneUserPrimeId);
                    launchNewIntent.putExtra("user_account_id",guardianOneId);
                    view.getContext().startActivity(launchNewIntent);
                }
            });
            
            if (!guardianOnePhoneNumber.equalsIgnoreCase("")) {
                editTextGuardianOnePhoneNumber.setText(guardianOnePhoneNumber);
            }

            if (!guardianOneEmail.equalsIgnoreCase("")) {
                editTextGuardianOneEmailAddress.setText(guardianOneEmail);
            }

            if(guardianOneUserOnline > 0){
                imageViewOnlineGuardianOne.setBackground(getDrawable(R.drawable.circle_user_available));
                textViewGuardianOneLastSeen.setText("Online");
            }else{
                imageViewOnlineGuardianOne.setBackground(getDrawable(R.drawable.circle_user_not_available));
                textViewGuardianOneLastSeen.setText(guardianOneUserLastSeen);
            }

            if(guardianOneHasImage > 0){
                relativeLayoutOuterCircleImageViewGuardianOne.setVisibility(View.VISIBLE);
                circleImageViewPicGuardianOne.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewGuardianOne.setVisibility(View.GONE);
                textViewAbbGuardianOne.setVisibility(View.GONE);

                if (guardianOneImageLink != null) {
                    if (guardianOneImageLink.endsWith("gif")) {
                        Glide.with(context)
                                .load(guardianOneImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicGuardianOne);
                    } else {
                        Glide.with(context)
                                .asBitmap()
                                .load(guardianOneImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicGuardianOne);
                    }
                } else {
                    // make sure Glide doesn't load anything into context view until told otherwise
                    Glide.with(circleImageViewPicGuardianOne.getContext()).clear(
                            circleImageViewPicGuardianOne.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicGuardianOne.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicGuardianOne.setBorderColor(ContextCompat.getColor(context,
                        ColorProvider.ColorPrimary("Guardian")));
                circleImageViewPicGuardianOne.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewGuardianOne.setVisibility(View.GONE);
                circleImageViewPicGuardianOne.setVisibility(View.GONE);

                relativeLayoutInnerTextViewGuardianOne.setVisibility(View.VISIBLE);
                textViewAbbGuardianOne.setVisibility(View.VISIBLE);

                textViewAbbGuardianOne.setText(guardianOneAbb);
                textViewAbbGuardianOne.setTypeface(mTypefaceHeading);
                textViewAbbGuardianOne.setTextColor(ContextCompat.getColor(textViewAbbGuardianOne.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewGuardianOne.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewGuardianOne.getContext(),
                        CircleProvider.ColorDark("Guardian")));
                textViewAbbGuardianOne.setBackground(ContextCompat.getDrawable(textViewAbbGuardianOne.getContext(),
                        CircleProvider.ColorPrimary("Guardian")));
            }

            if(studentNumberOfGuardians > 1){
                linearLayoutMainGuardianTwo.setVisibility(VISIBLE);
                relativeLayoutImageMainGuardianTwo.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type","view");

                        launchNewIntent.putExtra("user_name",guardianTwoName);
                        launchNewIntent.putExtra("user_abb",guardianTwoAbb);
                        launchNewIntent.putExtra("user_has_image",guardianTwoHasImage);
                        launchNewIntent.putExtra("user_image_link",guardianTwoImageLink);
                        launchNewIntent.putExtra("user_sub_account_type",guardianTwoUserSubAccountType);
                        launchNewIntent.putExtra("user_is_online",guardianTwoUserOnline);
                        launchNewIntent.putExtra("user_prime_id",guardianTwoUserPrimeId);
                        launchNewIntent.putExtra("user_account_id",guardianTwoId);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
                
                if (!guardianTwoPhoneNumber.equalsIgnoreCase("")) {
                    editTextGuardianTwoPhoneNumber.setText(guardianTwoPhoneNumber);
                }

                if (!guardianTwoEmail.equalsIgnoreCase("")) {
                    editTextGuardianTwoEmailAddress.setText(guardianTwoEmail);
                }

                if(guardianTwoUserOnline > 0){
                    imageViewOnlineGuardianTwo.setBackground(getDrawable(R.drawable.circle_user_available));
                    textViewGuardianTwoLastSeen.setText("Online");
                }else{
                    imageViewOnlineGuardianTwo.setBackground(getDrawable(R.drawable.circle_user_not_available));
                    textViewGuardianTwoLastSeen.setText(guardianTwoUserLastSeen);
                }

                if(guardianTwoHasImage > 0){
                    relativeLayoutOuterCircleImageViewGuardianTwo.setVisibility(View.VISIBLE);
                    circleImageViewPicGuardianTwo.setVisibility(View.VISIBLE);

                    relativeLayoutInnerTextViewGuardianTwo.setVisibility(View.GONE);
                    textViewAbbGuardianTwo.setVisibility(View.GONE);

                    if (guardianTwoImageLink != null) {
                        if (guardianTwoImageLink.endsWith("gif")) {
                            Glide.with(context)
                                    .load(guardianTwoImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageViewPicGuardianTwo);
                        } else {
                            Glide.with(context)
                                    .asBitmap()
                                    .load(guardianTwoImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewPicGuardianTwo);
                        }
                    } else {
                        // make sure Glide doesn't load anything into context view until told otherwise
                        Glide.with(circleImageViewPicGuardianTwo.getContext()).clear(
                                circleImageViewPicGuardianTwo.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewPicGuardianTwo.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    circleImageViewPicGuardianTwo.setBorderColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewPicGuardianTwo.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                }else{
                    relativeLayoutOuterCircleImageViewGuardianTwo.setVisibility(View.GONE);
                    circleImageViewPicGuardianTwo.setVisibility(View.GONE);

                    relativeLayoutInnerTextViewGuardianTwo.setVisibility(View.VISIBLE);
                    textViewAbbGuardianTwo.setVisibility(View.VISIBLE);

                    textViewAbbGuardianTwo.setText(guardianTwoAbb);
                    textViewAbbGuardianTwo.setTypeface(mTypefaceHeading);
                    textViewAbbGuardianTwo.setTextColor(ContextCompat.getColor(textViewAbbGuardianTwo.getContext(),R.color.ColorWhite));
                    relativeLayoutInnerTextViewGuardianTwo.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewGuardianTwo.getContext(),
                            CircleProvider.ColorDark("Guardian")));
                    textViewAbbGuardianTwo.setBackground(ContextCompat.getDrawable(textViewAbbGuardianTwo.getContext(),
                            CircleProvider.ColorPrimary("Guardian")));
                }
            }else{
                linearLayoutMainGuardianTwo.setVisibility(GONE);
            }

            if(studentNumberOfGuardians > 2){
                linearLayoutMainGuardianThree.setVisibility(VISIBLE);
                relativeLayoutImageMainGuardianThree.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type","view");

                        launchNewIntent.putExtra("user_name",guardianThreeName);
                        launchNewIntent.putExtra("user_abb",guardianThreeAbb);
                        launchNewIntent.putExtra("user_has_image",guardianThreeHasImage);
                        launchNewIntent.putExtra("user_image_link",guardianThreeImageLink);
                        launchNewIntent.putExtra("user_sub_account_type",guardianThreeUserSubAccountType);
                        launchNewIntent.putExtra("user_is_online",guardianThreeUserOnline);
                        launchNewIntent.putExtra("user_prime_id",guardianThreeUserPrimeId);
                        launchNewIntent.putExtra("user_account_id",guardianThreeId);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
                
                if (!guardianThreePhoneNumber.equalsIgnoreCase("")) {
                    editTextGuardianThreePhoneNumber.setText(guardianThreePhoneNumber);
                }

                if (!guardianThreeEmail.equalsIgnoreCase("")) {
                    editTextGuardianThreeEmailAddress.setText(guardianThreeEmail);
                }

                if(guardianThreeUserOnline > 0){
                    imageViewOnlineGuardianThree.setBackground(getDrawable(R.drawable.circle_user_available));
                    textViewGuardianThreeLastSeen.setText("Online");
                }else{
                    imageViewOnlineGuardianThree.setBackground(getDrawable(R.drawable.circle_user_not_available));
                    textViewGuardianThreeLastSeen.setText(guardianThreeUserLastSeen);
                }

                if(guardianThreeHasImage > 0){
                    relativeLayoutOuterCircleImageViewGuardianThree.setVisibility(View.VISIBLE);
                    circleImageViewPicGuardianThree.setVisibility(View.VISIBLE);

                    relativeLayoutInnerTextViewGuardianThree.setVisibility(View.GONE);
                    textViewAbbGuardianThree.setVisibility(View.GONE);

                    if (guardianThreeImageLink != null) {
                        if (guardianThreeImageLink.endsWith("gif")) {
                            Glide.with(context)
                                    .load(guardianThreeImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageViewPicGuardianThree);
                        } else {
                            Glide.with(context)
                                    .asBitmap()
                                    .load(guardianThreeImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewPicGuardianThree);
                        }
                    } else {
                        // make sure Glide doesn't load anything into context view until told otherwise
                        Glide.with(circleImageViewPicGuardianThree.getContext()).clear(
                                circleImageViewPicGuardianThree.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewPicGuardianThree.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    circleImageViewPicGuardianThree.setBorderColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewPicGuardianThree.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                }else{
                    relativeLayoutOuterCircleImageViewGuardianThree.setVisibility(View.GONE);
                    circleImageViewPicGuardianThree.setVisibility(View.GONE);

                    relativeLayoutInnerTextViewGuardianThree.setVisibility(View.VISIBLE);
                    textViewAbbGuardianThree.setVisibility(View.VISIBLE);

                    textViewAbbGuardianThree.setText(guardianThreeAbb);
                    textViewAbbGuardianThree.setTypeface(mTypefaceHeading);
                    textViewAbbGuardianThree.setTextColor(ContextCompat.getColor(textViewAbbGuardianThree.getContext(),R.color.ColorWhite));
                    relativeLayoutInnerTextViewGuardianThree.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewGuardianThree.getContext(),
                            CircleProvider.ColorDark("Guardian")));
                    textViewAbbGuardianThree.setBackground(ContextCompat.getDrawable(textViewAbbGuardianThree.getContext(),
                            CircleProvider.ColorPrimary("Guardian")));
                }
            }else{
                linearLayoutMainGuardianThree.setVisibility(GONE);
            }

            if(studentNumberOfGuardians > 3){
                linearLayoutMainGuardianFour.setVisibility(VISIBLE);
                relativeLayoutImageMainGuardianFour.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type","view");

                        launchNewIntent.putExtra("user_name",guardianFourName);
                        launchNewIntent.putExtra("user_abb",guardianFourAbb);
                        launchNewIntent.putExtra("user_has_image",guardianFourHasImage);
                        launchNewIntent.putExtra("user_image_link",guardianFourImageLink);
                        launchNewIntent.putExtra("user_sub_account_type",guardianFourUserSubAccountType);
                        launchNewIntent.putExtra("user_is_online",guardianFourUserOnline);
                        launchNewIntent.putExtra("user_prime_id",guardianFourUserPrimeId);
                        launchNewIntent.putExtra("user_account_id",guardianFourId);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
                
                if (!guardianFourPhoneNumber.equalsIgnoreCase("")) {
                    editTextGuardianFourPhoneNumber.setText(guardianFourPhoneNumber);
                }

                if (!guardianFourEmail.equalsIgnoreCase("")) {
                    editTextGuardianFourEmailAddress.setText(guardianFourEmail);
                }

                if(guardianFourUserOnline > 0){
                    imageViewOnlineGuardianFour.setBackground(getDrawable(R.drawable.circle_user_available));
                    textViewGuardianFourLastSeen.setText("Online");
                }else{
                    imageViewOnlineGuardianFour.setBackground(getDrawable(R.drawable.circle_user_not_available));
                    textViewGuardianFourLastSeen.setText(guardianFourUserLastSeen);
                }

                if(guardianFourHasImage > 0){
                    relativeLayoutOuterCircleImageViewGuardianFour.setVisibility(View.VISIBLE);
                    circleImageViewPicGuardianFour.setVisibility(View.VISIBLE);

                    relativeLayoutInnerTextViewGuardianFour.setVisibility(View.GONE);
                    textViewAbbGuardianFour.setVisibility(View.GONE);

                    if (guardianFourImageLink != null) {
                        if (guardianFourImageLink.endsWith("gif")) {
                            Glide.with(context)
                                    .load(guardianFourImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageViewPicGuardianFour);
                        } else {
                            Glide.with(context)
                                    .asBitmap()
                                    .load(guardianFourImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewPicGuardianFour);
                        }
                    } else {
                        // make sure Glide doesn't load anything into context view until told otherwise
                        Glide.with(circleImageViewPicGuardianFour.getContext()).clear(
                                circleImageViewPicGuardianFour.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewPicGuardianFour.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    circleImageViewPicGuardianFour.setBorderColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewPicGuardianFour.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                }else{
                    relativeLayoutOuterCircleImageViewGuardianFour.setVisibility(View.GONE);
                    circleImageViewPicGuardianFour.setVisibility(View.GONE);

                    relativeLayoutInnerTextViewGuardianFour.setVisibility(View.VISIBLE);
                    textViewAbbGuardianFour.setVisibility(View.VISIBLE);

                    textViewAbbGuardianFour.setText(guardianFourAbb);
                    textViewAbbGuardianFour.setTypeface(mTypefaceHeading);
                    textViewAbbGuardianFour.setTextColor(ContextCompat.getColor(textViewAbbGuardianFour.getContext(),R.color.ColorWhite));
                    relativeLayoutInnerTextViewGuardianFour.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewGuardianFour.getContext(),
                            CircleProvider.ColorDark("Guardian")));
                    textViewAbbGuardianFour.setBackground(ContextCompat.getDrawable(textViewAbbGuardianFour.getContext(),
                            CircleProvider.ColorPrimary("Guardian")));
                }
            }else{
                linearLayoutMainGuardianFour.setVisibility(GONE);
            }
        }else{
            cardViewGuardians.setVisibility(GONE);
        }

        
        /*Circle Image Code*/
        if (emergencyUserHasImage > 0) {
            cardViewImage.setVisibility(VISIBLE);
            if (emergencyUserImageLink != null) {
                if (emergencyUserImageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(emergencyUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(emergencyUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                }
            } else {
                // make sure Glide doesn't load anything into context view until told otherwise
                Glide.with(circleImageView.getContext()).clear(
                        circleImageView.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageView.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(emergencyUserSubAccountType)));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            cardViewImage.setVisibility(GONE);
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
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
