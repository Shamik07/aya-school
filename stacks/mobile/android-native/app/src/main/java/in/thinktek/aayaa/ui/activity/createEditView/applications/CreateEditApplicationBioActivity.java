package in.thinktek.aayaa.ui.activity.createEditView.applications;

import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_CREATE_UPDATE_VACANCY_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_GET_INDIVIDUAL_JOB_PROFILE;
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
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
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
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.IndividualJobProfileModel;
import in.thinktek.aayaa.model.individual.IndividualJobProfileObjectModel;
import in.thinktek.aayaa.model.response.ResponseCreateUpdateJobProfileModel;
import in.thinktek.aayaa.model.response.ResponseCreateUpdateJobProfileObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class CreateEditApplicationBioActivity extends AppCompatActivity implements LocationListener {

    private static final String TAG = CreateEditApplicationBioActivity.class.getSimpleName();
    private LocationManager locationManager;
    private Toolbar toolbar;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewSetCurrentLocationAsHome, cardViewDetails;
    private CheckBox checkBoxSetCurrentLocationAsHome;
    private ScrollView scrollView;
    private LinearLayout linearLayoutMain, linearLayoutDetails;
    private TextInputLayout textInputLayoutHighestQualification, textInputLayoutTeachingExperienceInYears,
            textInputLayoutDateOfBirth, textInputLayoutLastJob, textInputLayoutAboutYou;
    private EditText editTextHighestQualification, editTextTeachingExperienceInYears, editTextDateOfBirth,
            editTextLastJob, editTextAboutYou;
    private FloatingActionButton fabSend, fabEdit;
    private double latitude = 0.0, longitude = 0.0, homeLatitude = 0.0, homeLongitude = 0.0;
    private AlertDialog alertDialog;
    private String type = "create", activityTitle = "", highestQualification = "",
            dateOfBirth = "", lastJob = "", aboutYou = "",dateCreated = "", dateModified = "";
    private ProgressDialog progressDialog;
    private AppBarLayout appBarLayout;
    private TextView textViewActivityTitle;
    private int startYear, startMonth, startDay;
    private boolean changesMade = false, canEdit = false;
    private int jobProfileId = 0,experienceInYears = 0;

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
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);

        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_application_bio);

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

        cardViewDetails = findViewById(R.id.card_view_details);
        cardViewSetCurrentLocationAsHome = findViewById(R.id.card_view_set_current_location_as_home);

        textInputLayoutHighestQualification = findViewById(R.id.text_input_layout_highest_qualification);
        textInputLayoutTeachingExperienceInYears = findViewById(R.id.text_input_layout_teaching_experience_in_years);
        textInputLayoutDateOfBirth = findViewById(R.id.text_input_layout_date_of_birth);
        textInputLayoutLastJob = findViewById(R.id.text_input_layout_last_job);
        textInputLayoutAboutYou = findViewById(R.id.text_input_layout_about_you);

        editTextHighestQualification = findViewById(R.id.edit_text_highest_qualification);
        editTextTeachingExperienceInYears = findViewById(R.id.edit_text_teaching_experience_in_years);
        editTextDateOfBirth = findViewById(R.id.edit_text_date_of_birth);
        editTextLastJob = findViewById(R.id.edit_text_last_job);
        editTextAboutYou = findViewById(R.id.edit_text_about_you);

        checkBoxSetCurrentLocationAsHome = findViewById(R.id.check_box_set_current_location_as_home);

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;
        } else {
            jobProfileId = JOB_PROFILE_ID;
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

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewSetCurrentLocationAsHome.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        textInputLayoutHighestQualification.setCounterEnabled(true);
        textInputLayoutHighestQualification.setErrorEnabled(true);
        textInputLayoutHighestQualification.setCounterMaxLength(250);
        textInputLayoutHighestQualification.setTypeface(mTypefaceHeading);

        editTextHighestQualification.setTypeface(mTypefaceSubHeading);
        editTextHighestQualification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutHighestQualification.setHint("");
            editTextHighestQualification.setHint("Highest qualification");
            editTextHighestQualification.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextHighestQualification.setHint("");
            textInputLayoutHighestQualification.setHint("Highest qualification");
        }

        textInputLayoutTeachingExperienceInYears.setCounterEnabled(true);
        textInputLayoutTeachingExperienceInYears.setErrorEnabled(true);
        textInputLayoutTeachingExperienceInYears.setCounterMaxLength(2);
        textInputLayoutTeachingExperienceInYears.setTypeface(mTypefaceHeading);

        editTextTeachingExperienceInYears.setTypeface(mTypefaceSubHeading);
        editTextTeachingExperienceInYears.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTeachingExperienceInYears.setHint("");
            editTextTeachingExperienceInYears.setHint("Teaching experience in years");
            editTextTeachingExperienceInYears.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTeachingExperienceInYears.setHint("");
            textInputLayoutTeachingExperienceInYears.setHint("Teaching experience in years");
        }

        textInputLayoutDateOfBirth.setCounterEnabled(true);
        textInputLayoutDateOfBirth.setErrorEnabled(true);
        textInputLayoutDateOfBirth.setCounterMaxLength(10);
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

        editTextDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                startYear = c.get(Calendar.YEAR);
                startMonth = c.get(Calendar.MONTH);
                startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 1988;

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();

            }
        });

        textInputLayoutLastJob.setCounterEnabled(true);
        textInputLayoutLastJob.setErrorEnabled(true);
        textInputLayoutLastJob.setCounterMaxLength(250);
        textInputLayoutLastJob.setTypeface(mTypefaceHeading);

        editTextLastJob.setTypeface(mTypefaceSubHeading);
        editTextLastJob.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLastJob.setHint("");
            editTextLastJob.setHint("Last job");
            editTextLastJob.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLastJob.setHint("");
            textInputLayoutLastJob.setHint("Last job");
        }

        textInputLayoutAboutYou.setCounterEnabled(true);
        textInputLayoutAboutYou.setErrorEnabled(true);
        textInputLayoutAboutYou.setCounterMaxLength(500);
        textInputLayoutAboutYou.setTypeface(mTypefaceHeading);

        editTextAboutYou.setTypeface(mTypefaceSubHeading);
        editTextAboutYou.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAboutYou.setHint("");
            editTextAboutYou.setHint("About you");
            editTextAboutYou.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAboutYou.setHint("");
            textInputLayoutAboutYou.setHint("About you");
        }

        checkBoxSetCurrentLocationAsHome.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSetCurrentLocationAsHome.setTypeface(mTypefaceSubHeading);

        if (type.equalsIgnoreCase("create")) {
            cardViewSetCurrentLocationAsHome.setVisibility(View.GONE);
        } else {
            cardViewSetCurrentLocationAsHome.setVisibility(View.VISIBLE);
        }

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        Location location = locationManager.getLastKnownLocation(locationManager.NETWORK_PROVIDER);

        onLocationChanged(location);

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextHighestQualification.getText().length() > 250) {
                        setSnackbar("Highest qualification has to be less than 250 characters", "alert");
                    } else if (editTextHighestQualification.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Highest qualification cannot be blank ", "alert");
                    } else if (editTextTeachingExperienceInYears.getText().length() > 2) {
                        setSnackbar("Experience in years cannot be more than 2 digits", "alert");
                    } else if (editTextTeachingExperienceInYears.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Experience in years cannot be blank ", "alert");
                    } else if (editTextDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Date of birth cannot be blank", "alert");
                    } else if (editTextLastJob.getText().length() > 250) {
                        setSnackbar("Last job details has to be less than 250 characters", "alert");
                    } else if (editTextLastJob.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Last job cannot be blank ", "alert");
                    } else if (editTextAboutYou.getText().length() > 500) {
                        setSnackbar("About you details has to be less than 500 characters", "alert");
                    } else if (editTextAboutYou.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("About you cannot be blank ", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditApplicationBioActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating your job profile");
                            } else {
                                progressDialog.setTitle("Updating job profile");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            highestQualification = editTextHighestQualification.getText().toString();
                            experienceInYears = Integer.parseInt(editTextTeachingExperienceInYears.getText().toString());
                            dateOfBirth = editTextDateOfBirth.getText().toString();
                            lastJob = editTextLastJob.getText().toString();
                            aboutYou = editTextAboutYou.getText().toString();

                            if (type.equalsIgnoreCase("create")) {
                                homeLatitude = latitude;
                                homeLongitude = longitude;
                            }else if (checkBoxSetCurrentLocationAsHome.isChecked()) {
                                homeLatitude = latitude;
                                homeLongitude = longitude;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + VACANCY_CREATE_UPDATE_VACANCY_JOB_PROFILE;
                            if(IS_COMPRESSED > 0){
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response VACANCY_CREATE_UPDATE_VACANCY_JOB_PROFILE " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        ResponseCreateUpdateJobProfileModel responseCreateUpdateJobProfileModel;
                                        boolean error;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseCreateUpdateJobProfileObjectModel responseCreateUpdateJobProfileObjectModel = mGson.fromJson(response, ResponseCreateUpdateJobProfileObjectModel.class);
                                            error = responseCreateUpdateJobProfileObjectModel.isError();
                                            errorMessage = responseCreateUpdateJobProfileObjectModel.getErrorMessage();
                                            responseCreateUpdateJobProfileModel = responseCreateUpdateJobProfileObjectModel.getResponseCreateUpdateJobProfileModel();

                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if(responseCreateUpdateJobProfileModel.isResult()){
                                                    HAS_JOB_PROFILE = 1;
                                                    CANDIDATE_HAS_JOB_PROFILE = HAS_JOB_PROFILE;
                                                    JOB_PROFILE_ID = responseCreateUpdateJobProfileModel.getJobProfileId();
                                                    CANDIDATE_JOB_PROFILE_ID = JOB_PROFILE_ID;
                                                    setSnackbar("Job profile has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create job profile. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create job profile. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create job profile. Please try again", "alert");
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
                                        params.put("highest_qualification", highestQualification);
                                        params.put("exp", String.valueOf(experienceInYears));
                                        params.put("last_job", lastJob);
                                        params.put("date_of_birth", dateOfBirth);
                                        params.put("home_lat", String.valueOf(homeLatitude));
                                        params.put("home_lan", String.valueOf(homeLongitude));
                                        params.put("bio", aboutYou);
                                        params.put("job_profile_id", String.valueOf(jobProfileId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "highest_qualification " + highestQualification);
                                        Log.d(TAG, "exp " + String.valueOf(experienceInYears));
                                        Log.d(TAG, "last_job " + lastJob);
                                        Log.d(TAG, "date_of_birth " + dateOfBirth);
                                        Log.d(TAG, "home_lat " + String.valueOf(homeLatitude));
                                        Log.d(TAG, "home_lan " + String.valueOf(homeLongitude));
                                        Log.d(TAG, "bio " + aboutYou);
                                        Log.d(TAG, "job_profile_id " + String.valueOf(jobProfileId));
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
                                        Log.d(TAG, "Response VACANCY_CREATE_UPDATE_VACANCY_JOB_PROFILE " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        ResponseCreateUpdateJobProfileModel responseCreateUpdateJobProfileModel;
                                        boolean error;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseCreateUpdateJobProfileObjectModel responseCreateUpdateJobProfileObjectModel = mGson.fromJson(response, ResponseCreateUpdateJobProfileObjectModel.class);
                                            error = responseCreateUpdateJobProfileObjectModel.isError();
                                            errorMessage = responseCreateUpdateJobProfileObjectModel.getErrorMessage();
                                            responseCreateUpdateJobProfileModel = responseCreateUpdateJobProfileObjectModel.getResponseCreateUpdateJobProfileModel();

                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if(responseCreateUpdateJobProfileModel.isResult()){
                                                    HAS_JOB_PROFILE = 1;
                                                    CANDIDATE_HAS_JOB_PROFILE = HAS_JOB_PROFILE;
                                                    JOB_PROFILE_ID = responseCreateUpdateJobProfileModel.getJobProfileId();
                                                    CANDIDATE_JOB_PROFILE_ID = JOB_PROFILE_ID;
                                                    setSnackbar("Job profile has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create job profile. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create job profile. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create job profile. Please try again", "alert");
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
                                        params.put("highest_qualification", highestQualification);
                                        params.put("exp", String.valueOf(experienceInYears));
                                        params.put("last_job", lastJob);
                                        params.put("date_of_birth", dateOfBirth);
                                        params.put("home_lat", String.valueOf(homeLatitude));
                                        params.put("home_lan", String.valueOf(homeLongitude));
                                        params.put("bio", aboutYou);
                                        params.put("job_profile_id", String.valueOf(jobProfileId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "highest_qualification " + highestQualification);
                                        Log.d(TAG, "exp " + String.valueOf(experienceInYears));
                                        Log.d(TAG, "last_job " + lastJob);
                                        Log.d(TAG, "date_of_birth " + dateOfBirth);
                                        Log.d(TAG, "home_lat " + String.valueOf(homeLatitude));
                                        Log.d(TAG, "home_lan " + String.valueOf(homeLongitude));
                                        Log.d(TAG, "bio " + aboutYou);
                                        Log.d(TAG, "job_profile_id " + String.valueOf(jobProfileId));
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
                        } else {
                            noInternetError();
                        }
                    }
                } else {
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

        setViews(this);

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create your job profile";
        } else {
            /*Get individual stream*/
            activityTitle = "Edit your job profile";
            if (jobProfileId > 0) {
                progressDialog = new ProgressDialog(CreateEditApplicationBioActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching job profile details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + VACANCY_GET_INDIVIDUAL_JOB_PROFILE;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(General.isOnline()) {
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response VACANCY_GET_INDIVIDUAL_JOB_PROFILE " + response);
                                performOnResponseMethod(response,context);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                setSnackbar("Unable to get job profile details. Please try again", "info");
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

                                params.put("job_profile_id", String.valueOf(jobProfileId));
                                Log.d(TAG, "job_profile_id " + String.valueOf(jobProfileId));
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
                    } else {
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response VACANCY_GET_INDIVIDUAL_JOB_PROFILE " + response);
                                performOnResponseMethod(response,context);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                setSnackbar("Unable to get job profile details. Please try again", "info");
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

                                params.put("job_profile_id", String.valueOf(jobProfileId));
                                Log.d(TAG, "job_profile_id " + String.valueOf(jobProfileId));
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
                    noInternetError();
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

                Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    Log.d(TAG, "keyboard is open");
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    Log.d(TAG, "keyboard is closed");
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void performOnResponseMethod(String response, Context context) {
        final String key = "jsonIndividualJobProfile"+"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
                String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + VACANCY_GET_INDIVIDUAL_JOB_PROFILE + "_" + String.valueOf(jobProfileId);

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualJobProfileModel individualJobProfileModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualJobProfileObjectModel individualJobProfileObjectModel = mGson.fromJson(response, IndividualJobProfileObjectModel.class);
            error = individualJobProfileObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get stream details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualJobProfileModel = individualJobProfileObjectModel.getIndividualJobProfileModel();
                if (individualJobProfileModel != null) {
                    /*Set model variables and call setView*/
                    jobProfileId = individualJobProfileModel.getJobProfileId();
                                    /*hasResume = individualJobProfileModel.getHasResume();
                                    resumeLink = individualJobProfileModel.getResumeLink();*/
                    highestQualification = individualJobProfileModel.getHighestQualification();
                    experienceInYears = individualJobProfileModel.getExp();
                    lastJob = individualJobProfileModel.getLastJob();
                    dateOfBirth = individualJobProfileModel.getDateOfBirth();
                    homeLatitude = individualJobProfileModel.getHomeLat();
                    homeLongitude = individualJobProfileModel.getHomeLan();
                    aboutYou = individualJobProfileModel.getBio();
                    /*age = individualJobProfileModel.getAge();*/
                    dateCreated = individualJobProfileModel.getDateCreated();
                    dateModified = individualJobProfileModel.getDateModified();

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get job profile details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get job profile details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxSetCurrentLocationAsHome.setEnabled(true);

            textInputLayoutHighestQualification.setEnabled(true);
            textInputLayoutTeachingExperienceInYears.setEnabled(true);
            textInputLayoutDateOfBirth.setEnabled(true);
            textInputLayoutLastJob.setEnabled(true);
            textInputLayoutAboutYou.setEnabled(true);

            editTextHighestQualification.setEnabled(true);
            editTextTeachingExperienceInYears.setEnabled(true);
            editTextDateOfBirth.setEnabled(true);
            editTextLastJob.setEnabled(true);
            editTextAboutYou.setEnabled(true);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxSetCurrentLocationAsHome.setEnabled(false);

            textInputLayoutHighestQualification.setEnabled(false);
            textInputLayoutTeachingExperienceInYears.setEnabled(false);
            textInputLayoutDateOfBirth.setEnabled(false);
            textInputLayoutLastJob.setEnabled(false);
            textInputLayoutAboutYou.setEnabled(false);

            editTextHighestQualification.setEnabled(false);
            editTextTeachingExperienceInYears.setEnabled(false);
            editTextDateOfBirth.setEnabled(false);
            editTextLastJob.setEnabled(false);
            editTextAboutYou.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!highestQualification.equalsIgnoreCase("")) {
            editTextHighestQualification.setText(highestQualification);
        }

        if (!String.valueOf(experienceInYears).equalsIgnoreCase("")) {
            editTextTeachingExperienceInYears.setText(String.valueOf(experienceInYears));
        }

        if (!dateOfBirth.equalsIgnoreCase("")) {
            editTextDateOfBirth.setText(dateOfBirth);
        }

        if (!lastJob.equalsIgnoreCase("")) {
            editTextLastJob.setText(lastJob);
        }

        if (!aboutYou.equalsIgnoreCase("")) {
            editTextAboutYou.setText(aboutYou);
        }

        if (!type.equalsIgnoreCase("create")) {
            fabEdit.setVisibility(View.VISIBLE);
            cardViewSetCurrentLocationAsHome.setVisibility(View.VISIBLE);
            checkBoxSetCurrentLocationAsHome.setVisibility(View.VISIBLE);
            cardViewDetails.setVisibility(View.VISIBLE);

        } else {
            activityTitle = "Create a job profile";
            textViewActivityTitle.setText(activityTitle);

            fabEdit.setVisibility(View.GONE);
            cardViewSetCurrentLocationAsHome.setVisibility(View.GONE);
            checkBoxSetCurrentLocationAsHome.setVisibility(View.GONE);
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
                            ActivityCompat.requestPermissions(CreateEditApplicationBioActivity.this,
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
        alertDialog = builder.show();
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

    @Override
    public void onStop() {
        super.onStop();
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        latitude = location.getLatitude();
        longitude = location.getLongitude();
    }

    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {

    }

    @Override
    public void onProviderEnabled(String s) {

    }

    @Override
    public void onProviderDisabled(String s) {

    }
}
