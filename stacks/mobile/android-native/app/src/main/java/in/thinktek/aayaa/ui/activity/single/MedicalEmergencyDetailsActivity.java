package in.thinktek.aayaa.ui.activity.single;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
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
import in.thinktek.aayaa.model.individual.medicalEmergency.IndividualEmployeeMedicalEmergencyModel;
import in.thinktek.aayaa.model.individual.medicalEmergency.IndividualEmployeeMedicalEmergencyObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;

public class MedicalEmergencyDetailsActivity extends AppCompatActivity {

    private static final String TAG = MedicalEmergencyDetailsActivity.class.getSimpleName();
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
            emergencyContactName = "",emergencyContactPhoneNumber = "",schoolDoctorName = "",
            schoolDoctorPhoneNumber = "",emergencyUserSubAccountType = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    int emergencyUserHasImage = 0, emergencyUserAccountId = 0;
    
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
    TextInputLayout textInputLayoutEmergencyContactName;
    EditText editTextEmergencyContactName;
    TextInputLayout textInputLayoutEmergencyContactPhoneNumber;
    EditText editTextEmergencyContactPhoneNumber;
    FloatingActionButton fabEmergencyContactCall;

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

        setContentView(R.layout.activity_medical_emergency);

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
        textInputLayoutEmergencyContactName = findViewById(R.id.text_input_layout_emergency_contact_name);
        editTextEmergencyContactName = findViewById(R.id.edit_text_emergency_contact_name);
        textInputLayoutEmergencyContactPhoneNumber = findViewById(R.id.text_input_layout_emergency_contact_phone_number);
        editTextEmergencyContactPhoneNumber = findViewById(R.id.edit_text_emergency_contact_phone_number);
        fabEmergencyContactCall = findViewById(R.id.fab_emergency_contact_call);
        
        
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
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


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
                setSnackbar("Opening Email Client", "info");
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
        
        textInputLayoutEmergencyContactName.setCounterEnabled(true);
        textInputLayoutEmergencyContactName.setErrorEnabled(true);
        textInputLayoutEmergencyContactName.setCounterMaxLength(150);
        textInputLayoutEmergencyContactName.setTypeface(mTypefaceHeading);

        editTextEmergencyContactName.setTypeface(mTypefaceSubHeading);
        editTextEmergencyContactName.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmergencyContactName.setHint("");
            editTextEmergencyContactName.setHint("Emergency contact name");
            editTextEmergencyContactName.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmergencyContactName.setHint("");
            textInputLayoutEmergencyContactName.setHint("Emergency contact name");
        }

        textInputLayoutEmergencyContactPhoneNumber.setCounterEnabled(true);
        textInputLayoutEmergencyContactPhoneNumber.setErrorEnabled(true);
        textInputLayoutEmergencyContactPhoneNumber.setCounterMaxLength(20);
        textInputLayoutEmergencyContactPhoneNumber.setTypeface(mTypefaceHeading);

        editTextEmergencyContactPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextEmergencyContactPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmergencyContactPhoneNumber.setHint("");
            editTextEmergencyContactPhoneNumber.setHint("Emergency contact phone number");
            editTextEmergencyContactPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmergencyContactPhoneNumber.setHint("");
            textInputLayoutEmergencyContactPhoneNumber.setHint("Emergency contact phone number");
        }

        fabEmergencyContactCall.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEmergencyContactCall.setSize(FloatingActionButton.SIZE_MINI);
        fabEmergencyContactCall.setImageResource(R.drawable.ic_call_white_24dp);
        fabEmergencyContactCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + emergencyContactPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                view.getContext().startActivity(surf);
                setSnackbar("Calling","info");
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
            /*Get individual user*/
            emergencyUserAccountId = getIntent().getIntExtra("emergency_user_account_id",0);
            emergencyUserSubAccountType = getIntent().getStringExtra("emergency_user_sub_account_type");
            emergencyUserName = getIntent().getStringExtra("emergency_user_name");
            emergencyUserImageLink = getIntent().getStringExtra("emergency_user_image_link");
            emergencyUserHasImage = getIntent().getIntExtra("emergency_user_has_image",0);

            activityTitle = emergencyUserName;
            if(emergencyUserAccountId > 0){
                progressDialog = new ProgressDialog(MedicalEmergencyDetailsActivity.this);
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
        IndividualEmployeeMedicalEmergencyModel individualEmployeeMedicalEmergencyModel;

        if (!response.isEmpty()) {
            IndividualEmployeeMedicalEmergencyObjectModel individualEmployeeMedicalEmergencyObjectModel = mGson.fromJson(response, IndividualEmployeeMedicalEmergencyObjectModel.class);
            error = individualEmployeeMedicalEmergencyObjectModel.isError();
            if(error){
                setSnackbar("Unable to get medical details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualEmployeeMedicalEmergencyModel = individualEmployeeMedicalEmergencyObjectModel.getIndividualEmployeeMedicalEmergencyModel();
                if(individualEmployeeMedicalEmergencyModel != null){
                    /*Set model variables and call setView*/
                    phoneNumber = individualEmployeeMedicalEmergencyModel.getEmployeePhoneNumber();
                    dateOfBirth = individualEmployeeMedicalEmergencyModel.getEmployeeDateOfBirth();
                    emailAddress = individualEmployeeMedicalEmergencyModel.getEmployeeEmailAddress();
                    localAddress = individualEmployeeMedicalEmergencyModel.getEmployeeLocalAddress();
                    familyDoctorName = individualEmployeeMedicalEmergencyModel.getEmployeeFamilyDoctorName();
                    familyDoctorPhoneNumber = individualEmployeeMedicalEmergencyModel.getEmployeeFamilyDoctorPhoneNumber();

                    bloodGroup = individualEmployeeMedicalEmergencyModel.getEmployeeBloodGroup();
                    allergies = individualEmployeeMedicalEmergencyModel.getEmployeeAllergies();
                    specialNeeds = individualEmployeeMedicalEmergencyModel.getEmployeeSpecialNeeds();

                    emergencyContactName = individualEmployeeMedicalEmergencyModel.getEmployeeEmergencyContactName();
                    emergencyContactPhoneNumber = individualEmployeeMedicalEmergencyModel.getEmployeeEmergencyContactPhoneNumber();
                    schoolDoctorName = individualEmployeeMedicalEmergencyModel.getSchoolDoctorName();
                    schoolDoctorPhoneNumber = individualEmployeeMedicalEmergencyModel.getSchoolDoctorPhoneNumber();

                    setViews(context);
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
        textInputLayoutDateOfBirth.setEnabled(false);
        textInputLayoutPhoneNumber.setEnabled(false);
        textInputLayoutEmailAddress.setEnabled(false);
        textInputLayoutLocalAddress.setEnabled(false);

        editTextName.setEnabled(false);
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
        textInputLayoutEmergencyContactName.setEnabled(false);
        textInputLayoutEmergencyContactPhoneNumber.setEnabled(false);

        editTextSchoolDoctorName.setEnabled(false);
        editTextSchoolDoctorPhoneNumber.setEnabled(false);
        editTextDoctorName.setEnabled(false);
        editTextDoctorPhoneNumber.setEnabled(false);
        editTextEmergencyContactName.setEnabled(false);
        editTextEmergencyContactPhoneNumber.setEnabled(false);

        textViewActivityTitle.setText(activityTitle);

        if (!emergencyUserName.equalsIgnoreCase("")) {
            editTextName.setText(emergencyUserName);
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
        
        if (!emergencyContactName.equalsIgnoreCase("")) {
            editTextEmergencyContactName.setText(emergencyContactName);
        }

        if (!emergencyContactPhoneNumber.equalsIgnoreCase("")) {
            editTextEmergencyContactPhoneNumber.setText(emergencyContactPhoneNumber);
        }

        
        /*Circle Image Code*/
        if (emergencyUserHasImage > 0) {
            cardViewImage.setVisibility(VISIBLE);
            if (emergencyUserImageLink != null) {
                if (emergencyUserImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(emergencyUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(emergencyUserImageLink)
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
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(emergencyUserSubAccountType)));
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
