package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.LAST_USER_ACCOUNT_SUB_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.OTP_VERIFIED;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.mikhaellopez.circularfillableloaders.CircularFillableLoaders;

import java.util.Calendar;

import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.service.DatabaseNotificationsService;
import in.thinktek.aayaa.service.api.DatabaseApiLogService;
import in.thinktek.aayaa.service.assignment.DatabaseAssignmentReceiveService;
import in.thinktek.aayaa.service.feedback.DatabaseFeedbackGiveService;
import in.thinktek.aayaa.service.home.DatabaseEandRStudentService;
import in.thinktek.aayaa.service.home.DatabaseTandAStudentService;
import in.thinktek.aayaa.service.timetable.DatabaseTimetableSchoolUpcomingService;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.MainKidsActivity;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 */
public class AccountLoadingActivity extends AppCompatActivity {

    /**
     * Code used in requesting runtime permissions.
     */
    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 34;

    /**
     * Callback for Location events.
     */
    private LocationCallback mLocationCallback;

    /**
     * Constant used in the location settings dialog.
     */
    private static final int REQUEST_CHECK_SETTINGS = 0x1;

    /**
     * The desired interval for location updates. Inexact. Updates may be more or less frequent.
     */
    private static final long UPDATE_INTERVAL_IN_MILLISECONDS = 10000;

    /**
     * Tracks the status of the location updates request. Value changes when the user presses the
     * Start Updates and Stop Updates buttons.
     */
    private Boolean mRequestingLocationUpdates;

    private boolean userDeniedPermission = false;

    /**
     * Provides access to the Fused Location Provider API.
     */
    private FusedLocationProviderClient mFusedLocationClient;

    private final Handler mHideHandler = new Handler();

    int initial = 0, locationPermissionGranted = 0, isJunior = 0;
    Boolean loadNext = false;
    CoordinatorLayout coordinatorLayout;
    Snackbar snackbar;
    SharedPreferences sharedPreferences;

    private boolean mVisible;
    CircularFillableLoaders circularFillableLoaders;
    private final Runnable mHideRunnable = new Runnable() {
        @Override
        public void run() {
            hide();
        }
    };

    /**
     * The fastest rate for active location updates. Exact. Updates will never be more frequent
     * than this value.
     */
    private static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS =
            UPDATE_INTERVAL_IN_MILLISECONDS / 2;

    private static final String TAG = AccountLoadingActivity.class.getSimpleName();

    /**
     * Stores parameters for requests to the FusedLocationProviderApi.
     */
    private LocationRequest mLocationRequest;

    /**
     * Stores the types of location services the client is interested in using. Used for checking
     * settings to determine if the device has optimal location settings.
     */
    private LocationSettingsRequest mLocationSettingsRequest;

    // Keys for storing activity state in the Bundle.
    private final static String KEY_REQUESTING_LOCATION_UPDATES = "requesting-location-updates";
    private final static String KEY_LOCATION = "location";
    private final static String KEY_LAST_UPDATED_TIME_STRING = "last-updated-time-string";

    /**
     * Represents a geographical location.
     */
    private Location mCurrentLocation;

    /**
     * Provides access to the Location Settings API.
     */
    private SettingsClient mSettingsClient;


    /**
     * Touch listener to use for in-layout UI controls to delay hiding the
     * system UI. This is to prevent the jarring behavior of controls going away
     * while interacting with activity UI.
     */


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        super.onCreate(savedInstanceState);

        setTheme(R.style.FullscreenTheme);

        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        View decorView = getWindow().getDecorView();
        // Hide the status bar.
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);
        // Remember that you should never show the action bar if the
        // status bar is hidden, so hide that too if necessary.
        setContentView(R.layout.activity_account_loading);
        Log.d(TAG, "USER_SUB_ACCOUNT_TYPE is " + USER_SUB_ACCOUNT_TYPE);

        isJunior = getIntent().getIntExtra("is_junior", 0);
        Log.d(TAG, "isJunior is "+isJunior);

        // Update values using data stored in the Bundle.
        updateValuesFromBundle(savedInstanceState);

        mRequestingLocationUpdates = false;
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mSettingsClient = LocationServices.getSettingsClient(this);

        // Kick off the process of building the LocationCallback, LocationRequest, and
        // LocationSettingsRequest objects.
        createLocationCallback();
        createLocationRequest();
        buildLocationSettingsRequest();

        coordinatorLayout = findViewById(R.id.root_layout);
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_male_student);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_female_student);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_teacher);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_guardian);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_staff);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "Principal": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_principal);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_ex_student);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;

            case "SchoolAdmin": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_school_admin);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "Guest": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_guest);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "Main": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_main);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            case "Trustee": {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_trustee);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
            default: {
                circularFillableLoaders = findViewById(R.id.circular_fillable_loader_male_student);
                circularFillableLoaders.setVisibility(View.VISIBLE);
            }
            break;
        }

        // Set Progress
        circularFillableLoaders.setProgress(0);
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        //String userPicUrl = sharedPreferences.getString("google_profile_image", "default@gmail.com");
        String userPicUrl = General.getAccountLoadingImage(USER_SUB_ACCOUNT_TYPE, this);
        LAST_USER_ACCOUNT_SUB_TYPE = sharedPreferences.getString("last_login_type", "Guest");
        Log.d(TAG, "LAST_USER_ACCOUNT_SUB_TYPE IS " + LAST_USER_ACCOUNT_SUB_TYPE);
        Log.d(TAG, "userPicUrl IS " + userPicUrl);

        Glide.with(this)
                .asBitmap()
                .load(userPicUrl)
                .apply(new RequestOptions()
                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                        .fitCenter())
                .into(circularFillableLoaders);

        mVisible = true;
        setProgressValue(this);

        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)));
        }
    }

    /**
     * Updates fields based on data stored in the bundle.
     *
     * @param savedInstanceState The activity state saved in the Bundle.
     */
    private void updateValuesFromBundle(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            // Update the value of mRequestingLocationUpdates from the Bundle, and make sure that
            // the Start Updates and Stop Updates buttons are correctly enabled or disabled.
            if (savedInstanceState.keySet().contains(KEY_REQUESTING_LOCATION_UPDATES)) {
                mRequestingLocationUpdates = savedInstanceState.getBoolean(
                        KEY_REQUESTING_LOCATION_UPDATES);
            }

            // Update the value of mCurrentLocation from the Bundle and update the UI to show the
            // correct latitude and longitude.
            if (savedInstanceState.keySet().contains(KEY_LOCATION)) {
                // Since KEY_LOCATION was found in the Bundle, we can be sure that mCurrentLocation
                // is not null.
                mCurrentLocation = savedInstanceState.getParcelable(KEY_LOCATION);
            }
        }
    }

    private void loadNextActivity() {
        Log.d(TAG, "loadNextActivity reached");
        setSnackbar("Done !", "accountLoading");
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        String key = "account_login_time_" + USER_ID + "_" + USER_PRIME_ID + "_" +
                USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(key, timeRightNow);
        editor.apply();

        Intent intent;
        if (OTP_VERIFIED) {
            if (isJunior > 0) {
                intent = new Intent(this, MainKidsActivity.class);
                Log.d(TAG, "MainKidsActivity is "+isJunior);
            } else {
                Log.d(TAG, "MainActivity is "+isJunior);
                intent = new Intent(this, MainActivity.class);
            }
        } else {
            intent = new Intent(this, OtpUserApprovalActivity.class);
            intent.putExtra("otp_verify_type", "optional");
            intent.putExtra("is_junior", isJunior);
            if (isJunior > 0) {
                intent.putExtra("next_activity", "mainkidsactivity");
            } else {
                intent.putExtra("next_activity", "mainactivity");
            }
        }
        startActivity(intent);
        overridePendingTransition(R.anim.open_next, R.anim.close_main);
        finish();
    }


    private void setProgressValue(final Context context) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (loadNext) {
                    if (locationPermissionGranted > 1) {
                        Log.d(TAG, "setProgressValue loadNext reached");
                        loadNextActivity();
                    } else {
                        Log.d(TAG, "loadNext reached " + initial);
                        loadActivity(context);
                        setProgressValue(context);
                    }
                } else {
                    Log.d(TAG, "loadActivity  reached " + initial);
                    loadActivity(context);
                    setProgressValue(context);
                }
            }
        }, 600);
    }

    private void loadActivity(Context context) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudentJr":
            case "FemaleStudentJr":{
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Games..", "accountLoading");  // {"", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Videos..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Books..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    case 3:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Apps..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Friends and Photos..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                }
            }break;

            case "MaleStudent":
            case "Student":
            case "FemaleStudent": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Timetable..", "accountLoading");  // {"", "", "", "", "", "", "", "", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        DatabaseTandAStudentService databaseTandAStudentService = new DatabaseTandAStudentService();
                        databaseTandAStudentService.performInitialCall(this);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Feedback..", "accountLoading");
                        DatabaseFeedbackGiveService databaseFeedbackGiveService = new DatabaseFeedbackGiveService();
                        databaseFeedbackGiveService.performInitialCall(this);
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        DatabaseAssignmentReceiveService databaseAssignmentReceiveService = new DatabaseAssignmentReceiveService();
                        databaseAssignmentReceiveService.performInitialCall(this);
                        circularFillableLoaders.setProgress(15);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Assignments..", "accountLoading");
                        DatabaseEandRStudentService databaseEandRStudentService = new DatabaseEandRStudentService();
                        databaseEandRStudentService.performInitialCall(this);
                        circularFillableLoaders.setProgress(25);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Lecture..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        DatabaseNotificationsService databaseNotificationsService = new DatabaseNotificationsService();
                        databaseNotificationsService.performInitialCall(this);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Review..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Textbooks..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 14:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 15:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "MaleStudentSr":
            case "FemaleStudentSr": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Timetable..", "accountLoading");  // {"Timetable", "Attendance", "Feedback", "Assignments", "Lecture", "Review", "Notifications", "Fees", "Textbooks", "Discuss", "Results", "Achievements", "News", "Chat", "Contacts", "Events", "Scrapbook"};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Feedback..", "accountLoading");
                        circularFillableLoaders.setProgress(15);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Assignments..", "accountLoading");
                        circularFillableLoaders.setProgress(25);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Lecture..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Review..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(45);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Fees..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Textbooks..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 14:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 15:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 16:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "Teacher":
            case "TeacherTypeA": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Timetable..", "accountLoading");  // {"", "", "", "", "", "", "","", "", "", "", "", "", "", "", "","", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Lesson Plans..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Attendances..", "accountLoading");
                        circularFillableLoaders.setProgress(15);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Lectures..", "accountLoading");
                        circularFillableLoaders.setProgress(25);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Feedback..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Class..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Assignments..", "accountLoading");
                        circularFillableLoaders.setProgress(45);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");
                        circularFillableLoaders.setProgress(54);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(56);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Plans..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Students..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(72);
                        break;
                    case 14:
                        initial += 1;
                        setSnackbar("Loading Textbooks..", "accountLoading");
                        circularFillableLoaders.setProgress(76);
                        break;
                    case 15:
                        initial += 1;
                        setSnackbar("Loading Reviews..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 16:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 17:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(85);
                        break;
                    case 18:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(88);
                        break;
                    case 19:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 20:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(95);
                        break;
                    case 21:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "TeacherTypeB": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Timetable..", "accountLoading");  // {"", "", "", "", "", "", "","", "", "", "", "", "", "", "", "","", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Lesson Plans..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Attendances..", "accountLoading");
                        circularFillableLoaders.setProgress(15);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Lectures..", "accountLoading");
                        circularFillableLoaders.setProgress(25);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Feedback..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Assignments..", "accountLoading");
                        circularFillableLoaders.setProgress(45);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");
                        circularFillableLoaders.setProgress(54);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(56);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Plans..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Students..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(72);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Textbooks..", "accountLoading");
                        circularFillableLoaders.setProgress(76);
                        break;
                    case 14:
                        initial += 1;
                        setSnackbar("Loading Reviews..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 15:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 16:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(85);
                        break;
                    case 17:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(88);
                        break;
                    case 18:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 19:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(95);
                        break;
                    case 20:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "Guardian":
            case "GuardianTypeA": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Timetable..", "accountLoading");  // {"", "", "", "", "", "", "","", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Feedback..", "accountLoading");
                        circularFillableLoaders.setProgress(15);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Assignments..", "accountLoading");
                        circularFillableLoaders.setProgress(25);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Review..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Textbooks..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Fees..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 14:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 15:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "GuardianTypeB": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Timetable..", "accountLoading");  // {"", "", "", "", "", "", "","", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Assignments..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Review..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Textbooks..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Fees..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 14:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "StaffTypeA": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");  // {"", "", "", "", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Plan..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 11:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "StaffTypeB": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");  // {"", "", "", "", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Plan..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Enquiries..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 12:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "StaffTypeC": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");  // {"", "", "", "", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Plan..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Councilor..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 12:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "StaffTypeD": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");  // {"", "", "", "", "", "", "", "", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Plan..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading HR..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 12:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "Principal": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Work..", "accountLoading");  // {"", "", "", "", "", "", "", "","", "", "", "", "", "", "", "","", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading School..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Assign..", "accountLoading");
                        circularFillableLoaders.setProgress(15);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Plan..", "accountLoading");
                        circularFillableLoaders.setProgress(25);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Feedback..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Attendance..", "accountLoading");
                        circularFillableLoaders.setProgress(45);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(54);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(56);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 11:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 12:
                        initial += 1;
                        setSnackbar("Loading Students..", "accountLoading");
                        circularFillableLoaders.setProgress(72);
                        break;
                    case 13:
                        initial += 1;
                        setSnackbar("Loading Teachers..", "accountLoading");
                        circularFillableLoaders.setProgress(76);
                        break;
                    case 14:
                        initial += 1;
                        setSnackbar("Loading Parents..", "accountLoading");
                        circularFillableLoaders.setProgress(78);
                        break;
                    case 15:
                        initial += 1;
                        setSnackbar("Loading Staff..", "accountLoading");
                        circularFillableLoaders.setProgress(80);
                        break;
                    case 16:
                        initial += 1;
                        setSnackbar("Loading Ex Students..", "accountLoading");
                        circularFillableLoaders.setProgress(85);
                        break;
                    case 17:
                        initial += 1;
                        setSnackbar("Loading Enquiries..", "accountLoading");
                        circularFillableLoaders.setProgress(88);
                        break;
                    case 18:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(90);
                        break;
                    case 19:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading News..", "accountLoading");  // {"", "", "", "", "", "", "","", "", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Chat..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Contacts..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Notifications..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Achievements..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Yearbook..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Moments..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Discuss..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    case 10:
                        initial += 1;
                        setSnackbar("Loading Results..", "accountLoading");
                        circularFillableLoaders.setProgress(75);
                        break;
                    case 11:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "SchoolAdmin": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Students..", "accountLoading");  // {"", "", "", "", "", "", "", "","", ""};
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Teachers..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        DatabaseTimetableSchoolUpcomingService.initializeSchoolAdminTimetableDatabase(context);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Staff..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Parents..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Classes..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Divisions..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Fees..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Exams..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Exam Results..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Salaries..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "Guest": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Map..", "accountLoading");  // {"", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        // Log.d(TAG, "circularFillableLoaders Guest  reached "+String.valueOf(initial));
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Schools..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        // Log.d(TAG, "circularFillableLoaders Guest  reached "+String.valueOf(initial));
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        // Log.d(TAG, "circularFillableLoaders Guest  reached "+String.valueOf(initial));
                        break;
                    case 3:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Vacancies..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        // Log.d(TAG, "circularFillableLoaders Guest  reached "+String.valueOf(initial));
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Schools..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        // Log.d(TAG, "circularFillableLoaders Guest  reached "+String.valueOf(initial));
                        break;
                }
            }
            break;

            case "Main": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Students..", "accountLoading");
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        circularFillableLoaders.setProgress(10);
                        DatabaseApiLogService.performInitialCall(context);
                        setSnackbar("Loading Api's..", "warning");
                        break;
                    case 2:
                        initial += 1;
                        circularFillableLoaders.setProgress(20);
                        setSnackbar("Loading Users's..", "accountLoading");
                        break;
                    case 3:
                        initial += 1;
                        circularFillableLoaders.setProgress(30);
                        setSnackbar("Loading Prime Users's..", "accountLoading");
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Classes..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Divisions..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Fees..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Exams..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Exam Results..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Salaries..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            case "Trustee": {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Students..", "accountLoading");
                        circularFillableLoaders.setProgress(5);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Teachers..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Staff..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        break;
                    case 3:
                        initial += 1;
                        setSnackbar("Loading Parents..", "accountLoading");
                        circularFillableLoaders.setProgress(30);
                        break;
                    case 4:
                        initial += 1;
                        setSnackbar("Loading Classes..", "accountLoading");
                        circularFillableLoaders.setProgress(40);
                        break;
                    case 5:
                        initial += 1;
                        setSnackbar("Loading Divisions..", "accountLoading");
                        circularFillableLoaders.setProgress(50);
                        break;
                    case 6:
                        initial += 1;
                        setSnackbar("Loading Fees..", "accountLoading");
                        circularFillableLoaders.setProgress(55);
                        break;
                    case 7:
                        initial += 1;
                        setSnackbar("Loading Exams..", "accountLoading");
                        circularFillableLoaders.setProgress(60);
                        break;
                    case 8:
                        initial += 1;
                        setSnackbar("Loading Exam Results..", "accountLoading");
                        circularFillableLoaders.setProgress(65);
                        break;
                    case 9:
                        initial += 1;
                        setSnackbar("Loading Salaries..", "accountLoading");
                        circularFillableLoaders.setProgress(70);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Scrapbook..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        break;
                }
            }
            break;

            default: {
                switch (initial) {
                    case 0:
                        initial += 1;
                        setSnackbar("Loading Map..", "accountLoading");  // {"", "", "", ""};
                        circularFillableLoaders.setProgress(5);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    case 1:
                        initial += 1;
                        setSnackbar("Loading Schools..", "accountLoading");
                        circularFillableLoaders.setProgress(10);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    case 2:
                        initial += 1;
                        setSnackbar("Loading Events..", "accountLoading");
                        circularFillableLoaders.setProgress(20);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    case 3:
                        initial += 1;
                        loadNext = true;
                        setSnackbar("Loading Vacancies..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                    default:
                        loadNext = true;
                        setSnackbar("Loading Schools..", "accountLoading");
                        circularFillableLoaders.setProgress(100);
                        Log.d(TAG, "circularFillableLoaders default  reached " + initial);
                        break;
                }
            }
            break;
        }
    }

    public void setSnackbar(String message, String type) {
        snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                .setAction("Action", null);
        snackbar.setDuration(750);
        // get snackbar view
        View mView = snackbar.getView();
        // get textview inside snackbar view
        TextView mTextView = mView.findViewById(com.google.android.material.R.id.snackbar_text);
        // set text to center
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            mTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        } else {
            mTextView.setGravity(Gravity.CENTER_HORIZONTAL);
        }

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
            case "accountLoading":
                General.ColoredSnackbar.accountLoading(snackbar, this).show();
                break;
            default:
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        // Trigger the initial hide() shortly after the activity has been
        // created, to briefly hint to the user that UI controls
        // are available.
        delayedHide(100);
    }

    private void hide() {
        // Hide UI first
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }
        mVisible = false;
    }

    /**
     * Schedules a call to hide() in [delay] milliseconds, canceling any
     * previously scheduled calls.
     */
    private void delayedHide(int delayMillis) {
        mHideHandler.removeCallbacks(mHideRunnable);
        mHideHandler.postDelayed(mHideRunnable, delayMillis);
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

    /**
     * Sets up the location request. Android has two location request settings:
     * {@code ACCESS_COARSE_LOCATION} and {@code ACCESS_FINE_LOCATION}. These settings control
     * the accuracy of the current location. This sample uses ACCESS_FINE_LOCATION, as defined in
     * the AndroidManifest.xml.
     * <p/>
     * When the ACCESS_FINE_LOCATION setting is specified, combined with a fast update
     * interval (5 seconds), the Fused Location Provider API returns location updates that are
     * accurate to within a few feet.
     * <p/>
     * These settings are appropriate for mapping applications that show real-time location
     * updates.
     */
    private void createLocationRequest() {
        mLocationRequest = new LocationRequest();

        // Sets the desired interval for active location updates. This interval is
        // inexact. You may not receive updates at all if no location sources are available, or
        // you may receive them slower than requested. You may also receive updates faster than
        // requested if other applications are requesting location at a faster interval.
        mLocationRequest.setInterval(UPDATE_INTERVAL_IN_MILLISECONDS);

        // Sets the fastest rate for active location updates. This interval is exact, and your
        // application will never receive updates faster than this value.
        mLocationRequest.setFastestInterval(FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS);

        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    /**
     * Creates a callback for receiving location events.
     */
    private void createLocationCallback() {
        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                super.onLocationResult(locationResult);

                mCurrentLocation = locationResult.getLastLocation();
            }
        };
    }

    /**
     * Uses a {@link com.google.android.gms.location.LocationSettingsRequest.Builder} to build
     * a {@link com.google.android.gms.location.LocationSettingsRequest} that is used for checking
     * if a device has the needed location settings.
     */
    private void buildLocationSettingsRequest() {
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
        builder.addLocationRequest(mLocationRequest);
        mLocationSettingsRequest = builder.build();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Check for the integer request code originally supplied to startResolutionForResult().
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            switch (resultCode) {
                case Activity.RESULT_OK:
                    Log.i(TAG, "User agreed to make required location settings changes.");
                    // Nothing to do. startLocationupdates() gets called in onResume again.
                    setProgressValue(this);
                    break;
                case Activity.RESULT_CANCELED:
                    Log.i(TAG, "User chose not to make required location settings changes.");
                    mRequestingLocationUpdates = false;

                    AlertDialog.Builder builder = new AlertDialog.Builder(
                            AccountLoadingActivity.this);
                    builder.setTitle("Location is needed");
                    builder.setMessage("Your current location is needed for the app to function");
                    builder.setNegativeButton("NO, Close app",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    if (Build.VERSION.SDK_INT >= 16 && Build.VERSION.SDK_INT < 21) {
                                        finishAffinity();
                                    } else if (Build.VERSION.SDK_INT >= 21) {
                                        finishAndRemoveTask();
                                    }
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                        /*createLocationCallback();
                                        createLocationRequest();
                                        buildLocationSettingsRequest();*/
                                    requestPermissions();
                                }
                            });
                    builder.show();
                    break;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
                                               super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE) {// If request is cancelled, the result arrays are empty.
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // permission was granted, yay! Do the
                setProgressValue(this);
            } else {
                userDeniedPermission = true;
                // permission denied, boo! Disable the
                // functionality that depends on this permission.
                mRequestingLocationUpdates = false;

                AlertDialog.Builder builder = new AlertDialog.Builder(
                        AccountLoadingActivity.this);
                builder.setTitle("Location is needed");
                builder.setMessage("Your current location is needed for the app to function.");
                builder.setNegativeButton("NO, Close app",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                if (Build.VERSION.SDK_INT >= 16 && Build.VERSION.SDK_INT < 21) {
                                    finishAffinity();
                                } else if (Build.VERSION.SDK_INT >= 21) {
                                    finishAndRemoveTask();
                                }
                            }
                        });
                builder.setPositiveButton("YES",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                requestPermissions();
                            }
                        });
                builder.show();
            }

            // other 'case' lines to check for other
            // permissions this app might request.
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.i(TAG, "onResume");
        // Within {@code onPause()}, we remove location updates. Here, we resume receiving
        // location updates if the user has requested them.
        if (mRequestingLocationUpdates && checkPermissions()) {
            startLocationUpdates();
            Log.i(TAG, "mRequestingLocationUpdates && checkPermissions()");
        } else if (!checkPermissions()) {
            if (userDeniedPermission) {
                /*Do nothing*/
            } else {
                requestPermissions();
                Log.i(TAG, "requestPermissions();");
            }
        } else {
            Log.i(TAG, "onResume() nothing so here;");
            locationPermissionGranted = 2;
        }
    }

    /**
     * Return the current state of the permissions needed.
     */
    private boolean checkPermissions() {
        int permissionState = ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION);
        return permissionState == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        Log.i(TAG, "Requesting permission");
        // Request permission. It's possible this can be auto answered if device policy
        // sets the permission in a given state or the user denied the permission
        // previously and checked "Never ask again".
        ActivityCompat.requestPermissions(AccountLoadingActivity.this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                REQUEST_PERMISSIONS_REQUEST_CODE);
    }

    /**
     * Shows a {@link Snackbar}.
     *
     * @param mainTextStringId The id for the string resource for the Snackbar text.
     * @param actionStringId   The text of the action item.
     * @param listener         The listener associated with the Snackbar action.
     */
    private void showSnackbar(final int mainTextStringId, final int actionStringId,
                              View.OnClickListener listener) {
        Snackbar.make(
                findViewById(android.R.id.content),
                getString(mainTextStringId),
                Snackbar.LENGTH_INDEFINITE)
                .setAction(getString(actionStringId), listener).show();
    }

    /**
     * Requests location updates from the FusedLocationApi. Note: we don't call this unless location
     * runtime permission has been granted.
     */
    private void startLocationUpdates() {
        // Begin by checking if the device has the necessary location settings.
        mSettingsClient.checkLocationSettings(mLocationSettingsRequest)
                .addOnSuccessListener(this, new OnSuccessListener<LocationSettingsResponse>() {
                    @Override
                    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
                        Log.i(TAG, "All location settings are satisfied.");

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            //noinspection MissingPermission
                            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                                    checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                //  Consider calling
                                //    Activity#requestPermissions
                                // here to request the missing permissions, and then overriding
                                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                //                                          int[] grantResults)
                                // to handle the case where the user grants the permission. See the documentation
                                // for Activity#requestPermissions for more details.
                                return;
                            }
                        }
                        mFusedLocationClient.requestLocationUpdates(mLocationRequest,
                                mLocationCallback, Looper.myLooper());
                    }
                })
                .addOnFailureListener(this, new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        int statusCode = ((ApiException) e).getStatusCode();
                        switch (statusCode) {
                            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                                Log.i(TAG, "Location settings are not satisfied. Attempting to upgrade " +
                                        "location settings ");
                                try {
                                    // Show the dialog by calling startResolutionForResult(), and check the
                                    // result in onActivityResult().
                                    ResolvableApiException rae = (ResolvableApiException) e;
                                    rae.startResolutionForResult(AccountLoadingActivity.this, REQUEST_CHECK_SETTINGS);
                                } catch (IntentSender.SendIntentException sie) {
                                    Log.i(TAG, "PendingIntent unable to execute request.");
                                }
                                break;
                            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                                String errorMessage = "Location settings are inadequate, and cannot be " +
                                        "fixed here. Fix in Settings.";
                                Log.e(TAG, errorMessage);
                                Toast.makeText(AccountLoadingActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                                mRequestingLocationUpdates = false;
                        }
                    }
                });
    }
}
