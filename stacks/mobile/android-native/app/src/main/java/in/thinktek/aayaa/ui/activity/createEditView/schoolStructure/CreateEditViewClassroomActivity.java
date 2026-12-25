package in.thinktek.aayaa.ui.activity.createEditView.schoolStructure;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLASSROOM_CREATE_UPDATE_CLASSROOM;
import static in.thinktek.aayaa.tools.AppConstants.CLASSROOM_GET_INDIVIDUAL_CLASSROOM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.MY_CURRENT_LOCATION;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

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
import androidx.fragment.app.FragmentTransaction;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.BuildConfig;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualClassroomModel;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualClassroomObjectModel;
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
import in.thinktek.aayaa.ui.fragment.FragmentDialogError;

public class CreateEditViewClassroomActivity extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, LocationListener, ResultCallback<LocationSettingsResult> {
    private static final String TAG = CreateEditViewClassroomActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName, textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain, linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0,classroomId = 0;
    private boolean changesMade = false, canEdit = false, imageSelectionTypeSquare = false,
            classroomLocationRecordCenter = false, classroomLocationRecordP1 = false,
            classroomLocationRecordP2 = false, classroomLocationRecordP3 = false,
            classroomLocationRecordP4 = false;
    private String type = "create", activityTitle,classroomTitle = "",classroomDescription = "",
            classroomAbb = "",classroomFloor = "",classroomImageLink = "",schoolName = "",
            schoolAbb = "",schoolImageLink = "",divisionName = "",
            divisionAbb = "",divisionImageLink = "";
    private ProgressDialog progressDialog;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "";
    int createdByHasImage = 0, classroomHasImage = 0,schoolDivId = 0,
            divisionHasImage = 0,schoolHasImage = 0,schoolId = 0,
            isOccupied = 0;

    private StorageReference storageReference;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    // Flag permission
    private boolean mFlagGranted = true;

    double classroomLat = 0.0, classroomLan = 0.0,
            classroomLatX1 = 0.0,classroomLatX2 = 0.0,
            classroomLatX3 = 0.0,classroomLatX4 = 0.0,
            classroomLanX1 = 0.0,classroomLanX2 = 0.0,
            classroomLanX3 = 0.0,classroomLanX4 = 0.0,
            latitude = 0.0, longitude = 0.0;

    // Provides the entry point to Google Play services
    protected GoogleApiClient mGoogleApiClient;

    private AlertDialog mAlertDialog;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    CircleImageView circleImageView;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutFloor;
    EditText editTextFloor;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewLocationCenter;
    TextView textViewLocationCenterTag;
    TextInputLayout textInputLayoutLocationCenterLat;
    EditText editTextLocationCenterLat;
    TextInputLayout textInputLayoutLocationCenterLan;
    EditText editTextLocationCenterLan;
    Button buttonRecordLocationCenter;

    CardView cardViewLocationP1;
    TextView textViewLocationP1Tag;
    TextInputLayout textInputLayoutLocationP1Lat;
    EditText editTextLocationP1Lat;
    TextInputLayout textInputLayoutLocationP1Lan;
    EditText editTextLocationP1Lan;
    Button buttonRecordLocationP1;

    CardView cardViewLocationP2;
    TextView textViewLocationP2Tag;
    TextInputLayout textInputLayoutLocationP2Lat;
    EditText editTextLocationP2Lat;
    TextInputLayout textInputLayoutLocationP2Lan;
    EditText editTextLocationP2Lan;
    Button buttonRecordLocationP2;

    CardView cardViewLocationP3;
    TextView textViewLocationP3Tag;
    TextInputLayout textInputLayoutLocationP3Lat;
    EditText editTextLocationP3Lat;
    TextInputLayout textInputLayoutLocationP3Lan;
    EditText editTextLocationP3Lan;
    Button buttonRecordLocationP3;

    CardView cardViewLocationP4;
    TextView textViewLocationP4Tag;
    TextInputLayout textInputLayoutLocationP4Lat;
    EditText editTextLocationP4Lat;
    TextInputLayout textInputLayoutLocationP4Lan;
    EditText editTextLocationP4Lan;
    Button buttonRecordLocationP4;

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 34;
    private static final int REQUEST_CHECK_SETTINGS = 3;
    private static final long UPDATE_INTERVAL_IN_MILLISECONDS = 1000;
    private static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS = UPDATE_INTERVAL_IN_MILLISECONDS / 2;
    private final static String KEY_REQUESTING_LOCATION_UPDATES = "requesting-location-updates";
    private final static String KEY_LOCATION = "location";
    private FusedLocationProviderClient mFusedLocationClient;
    private SettingsClient mSettingsClient;
    private LocationRequest mLocationRequest;
    private LocationSettingsRequest mLocationSettingsRequest;
    private LocationCallback mLocationCallback;
    private Location mCurrentLocation;
    private Boolean mRequestingLocationUpdates;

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

        setContentView(R.layout.activity_create_edit_view_classroom);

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

        storageReference = FirebaseServiceAdapter.getStorageReference(this);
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
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutFloor = findViewById(R.id.text_input_layout_floor);
        editTextFloor = findViewById(R.id.edit_text_floor);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);


        cardViewLocationCenter = findViewById(R.id.card_view_location_center);
        textViewLocationCenterTag = findViewById(R.id.text_view_location_center_tag);
        textInputLayoutLocationCenterLat = findViewById(R.id.text_input_layout_location_center_lat);
        editTextLocationCenterLat = findViewById(R.id.edit_text_location_center_lat);
        textInputLayoutLocationCenterLan = findViewById(R.id.text_input_layout_location_center_lan);
        editTextLocationCenterLan = findViewById(R.id.edit_text_location_center_lan);
        buttonRecordLocationCenter = findViewById(R.id.button_record_location_center);


        cardViewLocationP1 = findViewById(R.id.card_view_location_p1);
        textViewLocationP1Tag = findViewById(R.id.text_view_location_p1_tag);
        textInputLayoutLocationP1Lat = findViewById(R.id.text_input_layout_location_p1_lat);
        editTextLocationP1Lat = findViewById(R.id.edit_text_location_p1_lat);
        textInputLayoutLocationP1Lan = findViewById(R.id.text_input_layout_location_p1_lan);
        editTextLocationP1Lan = findViewById(R.id.edit_text_location_p1_lan);
        buttonRecordLocationP1 = findViewById(R.id.button_record_location_p1);


        cardViewLocationP2 = findViewById(R.id.card_view_location_p2);
        textViewLocationP2Tag = findViewById(R.id.text_view_location_p2_tag);
        textInputLayoutLocationP2Lat = findViewById(R.id.text_input_layout_location_p2_lat);
        editTextLocationP2Lat = findViewById(R.id.edit_text_location_p2_lat);
        textInputLayoutLocationP2Lan = findViewById(R.id.text_input_layout_location_p2_lan);
        editTextLocationP2Lan = findViewById(R.id.edit_text_location_p2_lan);
        buttonRecordLocationP2 = findViewById(R.id.button_record_location_p2);


        cardViewLocationP3 = findViewById(R.id.card_view_location_p3);
        textViewLocationP3Tag = findViewById(R.id.text_view_location_p3_tag);
        textInputLayoutLocationP3Lat = findViewById(R.id.text_input_layout_location_p3_lat);
        editTextLocationP3Lat = findViewById(R.id.edit_text_location_p3_lat);
        textInputLayoutLocationP3Lan = findViewById(R.id.text_input_layout_location_p3_lan);
        editTextLocationP3Lan = findViewById(R.id.edit_text_location_p3_lan);
        buttonRecordLocationP3 = findViewById(R.id.button_record_location_p3);


        cardViewLocationP4 = findViewById(R.id.card_view_location_p4);
        textViewLocationP4Tag = findViewById(R.id.text_view_location_p4_tag);
        textInputLayoutLocationP4Lat = findViewById(R.id.text_input_layout_location_p4_lat);
        editTextLocationP4Lat = findViewById(R.id.edit_text_location_p4_lat);
        textInputLayoutLocationP4Lan = findViewById(R.id.text_input_layout_location_p4_lan);
        editTextLocationP4Lan = findViewById(R.id.edit_text_location_p4_lan);
        buttonRecordLocationP4 = findViewById(R.id.button_record_location_p4);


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

        mRequestingLocationUpdates = false;

        // Update values using data stored in the Bundle.
        updateValuesFromBundle(savedInstanceState);

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mSettingsClient = LocationServices.getSettingsClient(this);

        // Kick off the process of building the LocationCallback, LocationRequest, and
        // LocationSettingsRequest objects.
        createLocationCallback();
        createLocationRequest();
        buildLocationSettingsRequest();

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
        if (classroomHasImage == 0) {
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
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Classroom title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Classroom title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Classroom abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Classroom abbreviation");
        }

        textInputLayoutFloor.setCounterEnabled(true);
        textInputLayoutFloor.setErrorEnabled(true);
        textInputLayoutFloor.setCounterMaxLength(150);
        textInputLayoutFloor.setTypeface(mTypefaceHeading);

        editTextFloor.setTypeface(mTypefaceSubHeading);
        editTextFloor.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFloor.setHint("");
            editTextFloor.setHint("Classroom floor");
            editTextFloor.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFloor.setHint("");
            textInputLayoutFloor.setHint("Classroom floor");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Classroom description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Classroom description");
        }


        cardViewLocationCenter.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationCenterTag.setText("Location center - ");
        textViewLocationCenterTag.setTypeface(mTypefaceHeading);
        textViewLocationCenterTag.setTextColor(ContextCompat.getColor(textViewLocationCenterTag.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textInputLayoutLocationCenterLat.setCounterEnabled(true);
        textInputLayoutLocationCenterLat.setErrorEnabled(true);
        textInputLayoutLocationCenterLat.setCounterMaxLength(10);
        textInputLayoutLocationCenterLat.setTypeface(mTypefaceHeading);

        editTextLocationCenterLat.setTypeface(mTypefaceSubHeading);
        editTextLocationCenterLat.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationCenterLat.setHint("");
            editTextLocationCenterLat.setHint("Center latitude");
            editTextLocationCenterLat.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationCenterLat.setHint("");
            textInputLayoutLocationCenterLat.setHint("Center latitude");
        }

        textInputLayoutLocationCenterLan.setCounterEnabled(true);
        textInputLayoutLocationCenterLan.setErrorEnabled(true);
        textInputLayoutLocationCenterLan.setCounterMaxLength(10);
        textInputLayoutLocationCenterLan.setTypeface(mTypefaceHeading);

        editTextLocationCenterLan.setTypeface(mTypefaceSubHeading);
        editTextLocationCenterLan.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationCenterLan.setHint("");
            editTextLocationCenterLan.setHint("Center longitude");
            editTextLocationCenterLan.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationCenterLan.setHint("");
            textInputLayoutLocationCenterLan.setHint("Center longitude");
        }

        buttonRecordLocationCenter.setTypeface(mTypefaceHeading);
        buttonRecordLocationCenter.setBackgroundColor(ContextCompat.getColor(buttonRecordLocationCenter.getContext(), R.color.ColorButtonSelect));
        buttonRecordLocationCenter.setTextColor(ContextCompat.getColor(buttonRecordLocationCenter.getContext(), R.color.ColorWhite));
        buttonRecordLocationCenter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (classroomLocationRecordCenter) {
                    classroomLocationRecordCenter = false;
                    stopLocationUpdates();
                } else {
                    classroomLocationRecordCenter = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });


        cardViewLocationP1.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP1Tag.setText("Location point 1 - ");
        textViewLocationP1Tag.setTypeface(mTypefaceHeading);
        textViewLocationP1Tag.setTextColor(ContextCompat.getColor(textViewLocationP1Tag.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textInputLayoutLocationP1Lat.setCounterEnabled(true);
        textInputLayoutLocationP1Lat.setErrorEnabled(true);
        textInputLayoutLocationP1Lat.setCounterMaxLength(10);
        textInputLayoutLocationP1Lat.setTypeface(mTypefaceHeading);

        editTextLocationP1Lat.setTypeface(mTypefaceSubHeading);
        editTextLocationP1Lat.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP1Lat.setHint("");
            editTextLocationP1Lat.setHint("P1 latitude");
            editTextLocationP1Lat.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP1Lat.setHint("");
            textInputLayoutLocationP1Lat.setHint("P1 latitude");
        }

        textInputLayoutLocationP1Lan.setCounterEnabled(true);
        textInputLayoutLocationP1Lan.setErrorEnabled(true);
        textInputLayoutLocationP1Lan.setCounterMaxLength(10);
        textInputLayoutLocationP1Lan.setTypeface(mTypefaceHeading);

        editTextLocationP1Lan.setTypeface(mTypefaceSubHeading);
        editTextLocationP1Lan.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP1Lan.setHint("");
            editTextLocationP1Lan.setHint("P1 longitude");
            editTextLocationP1Lan.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP1Lan.setHint("");
            textInputLayoutLocationP1Lan.setHint("P1 longitude");
        }

        buttonRecordLocationP1.setTypeface(mTypefaceHeading);
        buttonRecordLocationP1.setBackgroundColor(ContextCompat.getColor(buttonRecordLocationP1.getContext(), R.color.ColorButtonSelect));
        buttonRecordLocationP1.setTextColor(ContextCompat.getColor(buttonRecordLocationP1.getContext(), R.color.ColorWhite));
        buttonRecordLocationP1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (classroomLocationRecordP1) {
                    classroomLocationRecordP1 = false;
                    stopLocationUpdates();
                } else {
                    classroomLocationRecordP1 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });


        cardViewLocationP2.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP2Tag.setText("Location point 2 - ");
        textViewLocationP2Tag.setTypeface(mTypefaceHeading);
        textViewLocationP2Tag.setTextColor(ContextCompat.getColor(textViewLocationP2Tag.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textInputLayoutLocationP2Lat.setCounterEnabled(true);
        textInputLayoutLocationP2Lat.setErrorEnabled(true);
        textInputLayoutLocationP2Lat.setCounterMaxLength(10);
        textInputLayoutLocationP2Lat.setTypeface(mTypefaceHeading);

        editTextLocationP2Lat.setTypeface(mTypefaceSubHeading);
        editTextLocationP2Lat.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP2Lat.setHint("");
            editTextLocationP2Lat.setHint("P2 latitude");
            editTextLocationP2Lat.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP2Lat.setHint("");
            textInputLayoutLocationP2Lat.setHint("P2 latitude");
        }

        textInputLayoutLocationP2Lan.setCounterEnabled(true);
        textInputLayoutLocationP2Lan.setErrorEnabled(true);
        textInputLayoutLocationP2Lan.setCounterMaxLength(10);
        textInputLayoutLocationP2Lan.setTypeface(mTypefaceHeading);

        editTextLocationP2Lan.setTypeface(mTypefaceSubHeading);
        editTextLocationP2Lan.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP2Lan.setHint("");
            editTextLocationP2Lan.setHint("P2 longitude");
            editTextLocationP2Lan.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP2Lan.setHint("");
            textInputLayoutLocationP2Lan.setHint("P2 longitude");
        }

        buttonRecordLocationP2.setTypeface(mTypefaceHeading);
        buttonRecordLocationP2.setBackgroundColor(ContextCompat.getColor(buttonRecordLocationP2.getContext(), R.color.ColorButtonSelect));
        buttonRecordLocationP2.setTextColor(ContextCompat.getColor(buttonRecordLocationP2.getContext(), R.color.ColorWhite));
        buttonRecordLocationP2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (classroomLocationRecordP2) {
                    classroomLocationRecordP2 = false;
                    stopLocationUpdates();
                } else {
                    classroomLocationRecordP2 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        cardViewLocationP3.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP3Tag.setText("Location point 3 - ");
        textViewLocationP3Tag.setTypeface(mTypefaceHeading);
        textViewLocationP3Tag.setTextColor(ContextCompat.getColor(textViewLocationP3Tag.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textInputLayoutLocationP3Lat.setCounterEnabled(true);
        textInputLayoutLocationP3Lat.setErrorEnabled(true);
        textInputLayoutLocationP3Lat.setCounterMaxLength(10);
        textInputLayoutLocationP3Lat.setTypeface(mTypefaceHeading);

        editTextLocationP3Lat.setTypeface(mTypefaceSubHeading);
        editTextLocationP3Lat.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP3Lat.setHint("");
            editTextLocationP3Lat.setHint("P3 latitude");
            editTextLocationP3Lat.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP3Lat.setHint("");
            textInputLayoutLocationP3Lat.setHint("P3 latitude");
        }

        textInputLayoutLocationP3Lan.setCounterEnabled(true);
        textInputLayoutLocationP3Lan.setErrorEnabled(true);
        textInputLayoutLocationP3Lan.setCounterMaxLength(10);
        textInputLayoutLocationP3Lan.setTypeface(mTypefaceHeading);

        editTextLocationP3Lan.setTypeface(mTypefaceSubHeading);
        editTextLocationP3Lan.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP3Lan.setHint("");
            editTextLocationP3Lan.setHint("P3 longitude");
            editTextLocationP3Lan.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP3Lan.setHint("");
            textInputLayoutLocationP3Lan.setHint("P3 longitude");
        }

        buttonRecordLocationP3.setTypeface(mTypefaceHeading);
        buttonRecordLocationP3.setBackgroundColor(ContextCompat.getColor(buttonRecordLocationP3.getContext(), R.color.ColorButtonSelect));
        buttonRecordLocationP3.setTextColor(ContextCompat.getColor(buttonRecordLocationP3.getContext(), R.color.ColorWhite));
        buttonRecordLocationP3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (classroomLocationRecordP3) {
                    classroomLocationRecordP3 = false;
                    stopLocationUpdates();
                } else {
                    classroomLocationRecordP3 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        cardViewLocationP4.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP4Tag.setText("Location point 3 - ");
        textViewLocationP4Tag.setTypeface(mTypefaceHeading);
        textViewLocationP4Tag.setTextColor(ContextCompat.getColor(textViewLocationP4Tag.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textInputLayoutLocationP4Lat.setCounterEnabled(true);
        textInputLayoutLocationP4Lat.setErrorEnabled(true);
        textInputLayoutLocationP4Lat.setCounterMaxLength(10);
        textInputLayoutLocationP4Lat.setTypeface(mTypefaceHeading);

        editTextLocationP4Lat.setTypeface(mTypefaceSubHeading);
        editTextLocationP4Lat.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP4Lat.setHint("");
            editTextLocationP4Lat.setHint("P4 latitude");
            editTextLocationP4Lat.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP4Lat.setHint("");
            textInputLayoutLocationP4Lat.setHint("P4 latitude");
        }

        textInputLayoutLocationP4Lan.setCounterEnabled(true);
        textInputLayoutLocationP4Lan.setErrorEnabled(true);
        textInputLayoutLocationP4Lan.setCounterMaxLength(10);
        textInputLayoutLocationP4Lan.setTypeface(mTypefaceHeading);

        editTextLocationP4Lan.setTypeface(mTypefaceSubHeading);
        editTextLocationP4Lan.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocationP4Lan.setHint("");
            editTextLocationP4Lan.setHint("P4 longitude");
            editTextLocationP4Lan.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocationP4Lan.setHint("");
            textInputLayoutLocationP4Lan.setHint("P4 longitude");
        }

        buttonRecordLocationP4.setTypeface(mTypefaceHeading);
        buttonRecordLocationP4.setBackgroundColor(ContextCompat.getColor(buttonRecordLocationP4.getContext(), R.color.ColorButtonSelect));
        buttonRecordLocationP4.setTextColor(ContextCompat.getColor(buttonRecordLocationP4.getContext(), R.color.ColorWhite));
        buttonRecordLocationP4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (classroomLocationRecordP4) {
                    classroomLocationRecordP4 = false;
                    stopLocationUpdates();
                } else {
                    classroomLocationRecordP4 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 100) {
                        setSnackbar("Classroom title has to be less than 100 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Classroom title cannot be blank ", "alert");
                    } else if (editTextDescription.getText().length() > 500) {
                        setSnackbar("Description cannot be more than 500 characters", "alert");
                    } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Description cannot be blank ", "alert");
                    } else if (editTextAbb.getText().length() > 3) {
                        setSnackbar("Classroom abbreviation cannot be more than 3 characters", "alert");
                    } else if (editTextAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Classroom abb cannot be blank ", "alert");
                    } else if (editTextFloor.getText().length() > 150) {
                        setSnackbar("Floor cannot be more than 150 characters", "alert");
                    } else if (editTextFloor.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Floor cannot be blank ", "alert");
                    } else if (editTextLocationCenterLan.getText().length() > 11) {
                        setSnackbar("Location center lan cannot be more than 10 characters", "alert");
                    } else if (editTextLocationCenterLan.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location center lan cannot be blank ", "alert");
                    } else if (editTextLocationCenterLat.getText().length() > 11) {
                        setSnackbar("Location center lat cannot be more than 10 characters", "alert");
                    } else if (editTextLocationCenterLat.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location center lat cannot be blank ", "alert");
                    } else if (editTextLocationP1Lan.getText().length() > 11) {
                        setSnackbar("Location P1 lan cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP1Lan.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P1 lan cannot be blank ", "alert");
                    } else if (editTextLocationP1Lat.getText().length() > 11) {
                        setSnackbar("Location P1 lat cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP1Lat.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P1 lat cannot be blank ", "alert");
                    } else if (editTextLocationP2Lan.getText().length() > 11) {
                        setSnackbar("Location P2 lan cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP2Lan.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P2 lan cannot be blank ", "alert");
                    } else if (editTextLocationP2Lat.getText().length() > 11) {
                        setSnackbar("Location P2 lat cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP2Lat.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P2 lat cannot be blank ", "alert");
                    } else if (editTextLocationP3Lan.getText().length() > 11) {
                        setSnackbar("Location P3 lan cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP3Lan.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P3 lan cannot be blank ", "alert");
                    } else if (editTextLocationP3Lat.getText().length() > 11) {
                        setSnackbar("Location P3 lat cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP3Lat.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P3 lat cannot be blank ", "alert");
                    } else if (editTextLocationP4Lan.getText().length() > 11) {
                        setSnackbar("Location P4 lan cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP4Lan.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P4 lan cannot be blank ", "alert");
                    } else if (editTextLocationP4Lat.getText().length() > 11) {
                        setSnackbar("Location P4 lat cannot be more than 10 characters", "alert");
                    } else if (editTextLocationP4Lat.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Location P4 lat cannot be blank ", "alert");
                    } else if (checkBoxHasImage.isChecked() && classroomImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select an image for the classroom", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewClassroomActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new classroom");
                            } else {
                                progressDialog.setTitle("Updating classroom");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            classroomTitle = editTextTitle.getText().toString();
                            classroomAbb = editTextAbb.getText().toString();
                            classroomDescription = editTextDescription.getText().toString();
                            classroomFloor = editTextFloor.getText().toString();
                            
                            classroomLan = Double.parseDouble(editTextLocationCenterLan.getText().toString());
                            classroomLat = Double.parseDouble(editTextLocationCenterLat.getText().toString());

                            classroomLanX1 = Double.parseDouble(editTextLocationP1Lan.getText().toString());
                            classroomLatX1 = Double.parseDouble(editTextLocationP1Lat.getText().toString());

                            classroomLanX2 = Double.parseDouble(editTextLocationP2Lan.getText().toString());
                            classroomLatX2 = Double.parseDouble(editTextLocationP2Lat.getText().toString());

                            classroomLanX3 = Double.parseDouble(editTextLocationP3Lan.getText().toString());
                            classroomLatX3 = Double.parseDouble(editTextLocationP3Lat.getText().toString());

                            classroomLanX4 = Double.parseDouble(editTextLocationP4Lan.getText().toString());
                            classroomLatX4 = Double.parseDouble(editTextLocationP4Lat.getText().toString());

                            if (checkBoxHasImage.isChecked()) {
                                classroomHasImage = 1;
                                classroomImageLink = classroomImageLink;
                            } else {
                                classroomHasImage = 0;
                                classroomImageLink = "";
                            }
                            
                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + CLASSROOM_CREATE_UPDATE_CLASSROOM;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response CLASSROOM_CREATE_UPDATE_CLASSROOM " + response);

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
                                                    setSnackbar("Classroom has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create classroom. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create classroom. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create classroom. Please try again", "alert");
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
                                        params.put("classroom_title", classroomTitle);
                                        params.put("classroom_description", classroomDescription);
                                        params.put("classroom_abb", classroomAbb);
                                        params.put("floor", classroomFloor);
                                        params.put("classroom_lat", String.valueOf(classroomLat));
                                        params.put("classroom_lan", String.valueOf(classroomLan));

                                        params.put("x1_lat", String.valueOf(classroomLatX1));
                                        params.put("x2_lat", String.valueOf(classroomLatX2));
                                        params.put("x3_lat", String.valueOf(classroomLatX3));
                                        params.put("x4_lat", String.valueOf(classroomLatX4));

                                        params.put("x1_lan", String.valueOf(classroomLanX1));
                                        params.put("x2_lan", String.valueOf(classroomLanX2));
                                        params.put("x3_lan", String.valueOf(classroomLanX3));
                                        params.put("x4_lan", String.valueOf(classroomLanX4));

                                        params.put("classroom_has_image", String.valueOf(classroomHasImage));
                                        params.put("classroom_image_link", classroomImageLink);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("classroom_id", String.valueOf(classroomId));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"classroom_title" + classroomTitle);
                                        Log.d(TAG,"classroom_description" + classroomDescription);
                                        Log.d(TAG,"classroom_abb" + classroomAbb);
                                        Log.d(TAG,"floor" + classroomFloor);
                                        Log.d(TAG,"classroom_lat" + String.valueOf(classroomLat));
                                        Log.d(TAG,"classroom_lan" + String.valueOf(classroomLan));

                                        Log.d(TAG,"x1_lat" + String.valueOf(classroomLatX1));
                                        Log.d(TAG,"x2_lat" + String.valueOf(classroomLatX2));
                                        Log.d(TAG,"x3_lat" + String.valueOf(classroomLatX3));
                                        Log.d(TAG,"x4_lat" + String.valueOf(classroomLatX4));

                                        Log.d(TAG,"x1_lan" + String.valueOf(classroomLanX1));
                                        Log.d(TAG,"x2_lan" + String.valueOf(classroomLanX2));
                                        Log.d(TAG,"x3_lan" + String.valueOf(classroomLanX3));
                                        Log.d(TAG,"x4_lan" + String.valueOf(classroomLanX4));

                                        Log.d(TAG,"classroom_has_image" + String.valueOf(classroomHasImage));
                                        Log.d(TAG,"classroom_image_link" + classroomImageLink);

                                        Log.d(TAG,"is_deleted" + String.valueOf(isDeleted));
                                        Log.d(TAG,"classroom_id" + String.valueOf(classroomId));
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
                                        Log.d(TAG, "Response CLASSROOM_CREATE_UPDATE_CLASSROOM " + response);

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
                                                    setSnackbar("Classroom has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create classroom. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create classroom. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create classroom. Please try again", "alert");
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
                                        params.put("classroom_title", classroomTitle);
                                        params.put("classroom_description", classroomDescription);
                                        params.put("classroom_abb", classroomAbb);
                                        params.put("floor", classroomFloor);
                                        params.put("classroom_lat", String.valueOf(classroomLat));
                                        params.put("classroom_lan", String.valueOf(classroomLan));

                                        params.put("x1_lat", String.valueOf(classroomLatX1));
                                        params.put("x2_lat", String.valueOf(classroomLatX2));
                                        params.put("x3_lat", String.valueOf(classroomLatX3));
                                        params.put("x4_lat", String.valueOf(classroomLatX4));

                                        params.put("x1_lan", String.valueOf(classroomLanX1));
                                        params.put("x2_lan", String.valueOf(classroomLanX2));
                                        params.put("x3_lan", String.valueOf(classroomLanX3));
                                        params.put("x4_lan", String.valueOf(classroomLanX4));

                                        params.put("classroom_has_image", String.valueOf(classroomHasImage));
                                        params.put("classroom_image_link", classroomImageLink);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("classroom_id", String.valueOf(classroomId));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"classroom_title" + classroomTitle);
                                        Log.d(TAG,"classroom_description" + classroomDescription);
                                        Log.d(TAG,"classroom_abb" + classroomAbb);
                                        Log.d(TAG,"floor" + classroomFloor);
                                        Log.d(TAG,"classroom_lat" + String.valueOf(classroomLat));
                                        Log.d(TAG,"classroom_lan" + String.valueOf(classroomLan));

                                        Log.d(TAG,"x1_lat" + String.valueOf(classroomLatX1));
                                        Log.d(TAG,"x2_lat" + String.valueOf(classroomLatX2));
                                        Log.d(TAG,"x3_lat" + String.valueOf(classroomLatX3));
                                        Log.d(TAG,"x4_lat" + String.valueOf(classroomLatX4));

                                        Log.d(TAG,"x1_lan" + String.valueOf(classroomLanX1));
                                        Log.d(TAG,"x2_lan" + String.valueOf(classroomLanX2));
                                        Log.d(TAG,"x3_lan" + String.valueOf(classroomLanX3));
                                        Log.d(TAG,"x4_lan" + String.valueOf(classroomLanX4));

                                        Log.d(TAG,"classroom_has_image" + String.valueOf(classroomHasImage));
                                        Log.d(TAG,"classroom_image_link" + classroomImageLink);

                                        Log.d(TAG,"is_deleted" + String.valueOf(isDeleted));
                                        Log.d(TAG,"classroom_id" + String.valueOf(classroomId));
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


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a classroom";
        } else {
            /*Get individual stream*/
            classroomId = getIntent().getIntExtra("classroom_id", 0);
            classroomTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + classroomTitle;
            if (classroomId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewClassroomActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching classroom details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + CLASSROOM_GET_INDIVIDUAL_CLASSROOM;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response CLASSROOM_GET_INDIVIDUAL_CLASSROOM " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get classroom details. Please try again", "info");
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

                            params.put("classroom_id", String.valueOf(classroomId));
                            Log.d(TAG, "classroom_id " + String.valueOf(classroomId));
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
                            Log.d(TAG, "Response CLASSROOM_GET_INDIVIDUAL_CLASSROOM " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get classroom details. Please try again", "info");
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

                            params.put("classroom_id", String.valueOf(classroomId));
                            Log.d(TAG, "classroom_id " + String.valueOf(classroomId));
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
                    fabEdit.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    fabEdit.show();
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);

        // Build Google API client. Check if Google play services is available and get user position.
        buildGoogleApiClient(this);
    }

    //Builds a GoogleApiClient. Uses the {@code #addApi} method to request the
    protected synchronized void buildGoogleApiClient(Context context) {
        Log.d(TAG, "buildGoogleApiClient");
        if (mGoogleApiClient == null && checkGooglePlayService(context)) {
            Log.d(TAG, "Building GoogleApiClient");
            mGoogleApiClient = new GoogleApiClient.Builder(context)
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .addApi(LocationServices.API)
                    .build();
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

            LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
            builder.addLocationRequest(mLocationRequest);
            builder.setAlwaysShow(true);
            mLocationSettingsRequest = builder.build();

            PendingResult<LocationSettingsResult> result =
                    LocationServices.SettingsApi.checkLocationSettings(
                            mGoogleApiClient,
                            mLocationSettingsRequest
                    );
            result.setResultCallback(this);

        } else {
            Log.d(TAG, "buildGoogleApiClient error");
            // Display an error dialog
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(0, this, 0);
            if (dialog != null) {
                FragmentDialogError errorFragment = new FragmentDialogError();
                errorFragment.setDialog(dialog);
                FragmentTransaction ft = this.getSupportFragmentManager().beginTransaction();
                ft.add(errorFragment, null);
                ft.commitAllowingStateLoss();
            }
        }
    }

    //**** Start: Setting Location ****//
    // Check google play service if available run map
    private boolean checkGooglePlayService(Context context) {
        /*
          verify that Google Play services is available before making a request.
          @return true if Google Play services is available, otherwise false
         */
        int resultCode = GooglePlayServicesUtil.isGooglePlayServicesAvailable(context);

        // If Google Play services is available
        if (ConnectionResult.SUCCESS == resultCode) {
            // In debug mode, log the status
            // Log.d(TAG, getString(R.string.play_services_available));
            return true;
            // Google Play services was not available for some reason
        } else {
            // Display an error dialog
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(resultCode, this, 0);
            if (dialog != null) {
                FragmentDialogError errorFragment = new FragmentDialogError();
                errorFragment.setDialog(dialog);
                FragmentTransaction ft = this.getSupportFragmentManager().beginTransaction();
                ft.add(errorFragment, null);
                ft.commitAllowingStateLoss();
            }
            return false;
        }
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualClassroomModel individualClassroomModel;

        if (!response.isEmpty()) {
            IndividualClassroomObjectModel individualClassroomObjectModel = mGson.fromJson(response, IndividualClassroomObjectModel.class);
            error = individualClassroomObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get classroom details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualClassroomModel = individualClassroomObjectModel.getIndividualClassroomModel();
                if (individualClassroomModel != null) {
                    /*Set model variables and call setView*/
                    classroomId = individualClassroomModel.getClassroomId();
                    isOccupied = individualClassroomModel.getIsOccupied();

                    schoolId = individualClassroomModel.getSchoolId();
                    schoolName = individualClassroomModel.getSchoolName();
                    schoolAbb = individualClassroomModel.getSchoolAbb();
                    schoolHasImage = individualClassroomModel.getSchoolHasImage();
                    schoolImageLink = individualClassroomModel.getSchoolImageLink();

                    classroomTitle = individualClassroomModel.getClassroomTitle();
                    classroomDescription = individualClassroomModel.getClassroomDescription();
                    classroomAbb = individualClassroomModel.getClassroomAbb();
                    classroomHasImage = individualClassroomModel.getClassroomHasImage();
                    classroomImageLink = individualClassroomModel.getClassroomImageLink();
                    classroomFloor = individualClassroomModel.getClassroomFloor();

                    classroomLat = individualClassroomModel.getClassroomLat();
                    classroomLan = individualClassroomModel.getClassroomLan();

                    classroomLatX1 = individualClassroomModel.getClassroomP1Lat();
                    classroomLatX2 = individualClassroomModel.getClassroomP2Lat();
                    classroomLatX3 = individualClassroomModel.getClassroomP3Lat();
                    classroomLatX4 = individualClassroomModel.getClassroomP4Lat();

                    classroomLanX1 = individualClassroomModel.getClassroomP1Lan();
                    classroomLanX2 = individualClassroomModel.getClassroomP2Lan();
                    classroomLanX3 = individualClassroomModel.getClassroomP3Lan();
                    classroomLanX4 = individualClassroomModel.getClassroomP4Lan();

                    isDeleted = individualClassroomModel.getIsDeleted();
                    createdByName = individualClassroomModel.getCreatedByUserName();
                    createdByHasImage = individualClassroomModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualClassroomModel.getCreatedByUserImageLink();
                    createdByAbb = individualClassroomModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualClassroomModel.getCreatedByUserSubAccountType();
                    createdByDate = individualClassroomModel.getDateCreated();
                    createdByDateTag = individualClassroomModel.getDateModified();

                    schoolDivId = individualClassroomModel.getSchoolDivId();
                    divisionName = individualClassroomModel.getDivisionName();
                    divisionAbb = individualClassroomModel.getDivisionAbb();
                    divisionHasImage = individualClassroomModel.getDivisionHasImage();
                    divisionImageLink = individualClassroomModel.getDivisionImageLink();

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get classroom details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get classroom details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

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
            updateUI();
        }
    }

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

    private void createLocationCallback() {
        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                super.onLocationResult(locationResult);

                mCurrentLocation = locationResult.getLastLocation();
                updateUI();
            }
        };
    }

    private void buildLocationSettingsRequest() {
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
        builder.addLocationRequest(mLocationRequest);
        mLocationSettingsRequest = builder.build();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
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
                            ActivityCompat.requestPermissions(CreateEditViewClassroomActivity.this,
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
                    classroomImageLink = data.getStringExtra("file_path");

                    if (classroomImageLink != null) {
                        if (classroomImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(classroomImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(classroomImageLink)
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
                }
                break;

                case REQUEST_CHECK_SETTINGS: {
                    switch (resultCode) {
                        case Activity.RESULT_OK:
                            Log.i(TAG, "User agreed to make required location settings changes.");
                            // Nothing to do. startLocationupdates() gets called in onResume again.
                            break;
                        case Activity.RESULT_CANCELED:
                            Log.i(TAG, "User chose not to make required location settings changes.");
                            mRequestingLocationUpdates = false;
                            updateUI();
                            break;
                    }
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        }else{
            Log.d(TAG, "In Activity Result Not Okay");
            Log.d(TAG, "In Activity Result Code is"+resultCode);
        }

        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }
    }

    public void startButtonLocationUpdates(Context context) {
        Log.i(TAG, "startButtonLocationUpdates");
        if (!mRequestingLocationUpdates) {
            Log.i(TAG, "startButtonLocationUpdates !mRequestingLocationUpdates");
            mRequestingLocationUpdates = true;
            startLocationUpdates(context);
        }
    }

    /**
     * Requests location updates from the FusedLocationApi. Note: we don't call this unless location
     * runtime permission has been granted.
     */
    private void startLocationUpdates(final Context context) {
        // When request permission mFlagGranted false
        mFlagGranted = false;

        Log.i(TAG, "startLocationUpdates");
        // Begin by checking if the device has the necessary location settings.
        mSettingsClient.checkLocationSettings(mLocationSettingsRequest)
                .addOnSuccessListener(this, new OnSuccessListener<LocationSettingsResponse>() {
                    @Override
                    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
                        Log.i(TAG, "All location settings are satisfied.");

                        //noinspection MissingPermission
                        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                                != PackageManager.PERMISSION_GRANTED &&
                                ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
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
                        mFusedLocationClient.requestLocationUpdates(mLocationRequest,
                                mLocationCallback, Looper.myLooper());

                        updateUI();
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
                                    rae.startResolutionForResult(CreateEditViewClassroomActivity.this, REQUEST_CHECK_SETTINGS);
                                } catch (IntentSender.SendIntentException sie) {
                                    Log.i(TAG, "PendingIntent unable to execute request.");
                                }
                                break;

                            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                                String errorMessage = "Location settings are inadequate, and cannot be " +
                                        "fixed here. Fix in Settings.";
                                Log.e(TAG, errorMessage);
                                Toast.makeText(CreateEditViewClassroomActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                                mRequestingLocationUpdates = false;
                        }

                        updateUI();
                    }
                });

        // after get permission mFlagGranted true
        mFlagGranted = true;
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
        uCrop.start(CreateEditViewClassroomActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String classroomTitleForFileTemp = classroomTitle;
            String classroomTitleForFile = classroomTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("classroom");
            String fileName = "record_classroom_image_userId_" + String.valueOf(USER_ID) + "_"
                    + classroomTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewClassroomActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewClassroomActivity");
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

    @Override
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewLocationCenter.setVisibility(VISIBLE);
            cardViewLocationP1.setVisibility(VISIBLE);
            cardViewLocationP2.setVisibility(VISIBLE);
            cardViewLocationP3.setVisibility(VISIBLE);
            cardViewLocationP4.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewLocationCenter.setVisibility(VISIBLE);
            cardViewLocationP1.setVisibility(VISIBLE);
            cardViewLocationP2.setVisibility(VISIBLE);
            cardViewLocationP3.setVisibility(VISIBLE);
            cardViewLocationP4.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.show();
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutFloor.setEnabled(true);
            textInputLayoutLocationCenterLat.setEnabled(true);
            textInputLayoutLocationCenterLan.setEnabled(true);
            textInputLayoutLocationP1Lat.setEnabled(true);
            textInputLayoutLocationP1Lan.setEnabled(true);
            textInputLayoutLocationP2Lat.setEnabled(true);
            textInputLayoutLocationP2Lan.setEnabled(true);
            textInputLayoutLocationP3Lat.setEnabled(true);
            textInputLayoutLocationP3Lan.setEnabled(true);
            textInputLayoutLocationP4Lat.setEnabled(true);
            textInputLayoutLocationP4Lan.setEnabled(true);

            editTextLocationCenterLat.setEnabled(true);
            editTextLocationCenterLan.setEnabled(true);
            editTextLocationP1Lat.setEnabled(true);
            editTextLocationP1Lan.setEnabled(true);
            editTextLocationP2Lat.setEnabled(true);
            editTextLocationP2Lan.setEnabled(true);
            editTextLocationP3Lat.setEnabled(true);
            editTextLocationP3Lan.setEnabled(true);
            editTextLocationP4Lat.setEnabled(true);
            editTextLocationP4Lan.setEnabled(true);

            AnimationHelper.expand(buttonRecordLocationCenter);
            buttonRecordLocationCenter.setEnabled(true);
            AnimationHelper.expand(buttonRecordLocationP1);
            buttonRecordLocationP1.setEnabled(true);
            AnimationHelper.expand(buttonRecordLocationP2);
            buttonRecordLocationP2.setEnabled(true);
            AnimationHelper.expand(buttonRecordLocationP3);
            buttonRecordLocationP3.setEnabled(true);
            AnimationHelper.expand(buttonRecordLocationP4);
            buttonRecordLocationP4.setEnabled(true);

            circleImageView.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutFloor.setEnabled(false);
            textInputLayoutLocationCenterLat.setEnabled(false);
            textInputLayoutLocationCenterLan.setEnabled(false);
            textInputLayoutLocationP1Lat.setEnabled(false);
            textInputLayoutLocationP1Lan.setEnabled(false);
            textInputLayoutLocationP2Lat.setEnabled(false);
            textInputLayoutLocationP2Lan.setEnabled(false);
            textInputLayoutLocationP3Lat.setEnabled(false);
            textInputLayoutLocationP3Lan.setEnabled(false);
            textInputLayoutLocationP4Lat.setEnabled(false);
            textInputLayoutLocationP4Lan.setEnabled(false);

            editTextLocationCenterLat.setEnabled(false);
            editTextLocationCenterLan.setEnabled(false);
            editTextLocationP1Lat.setEnabled(false);
            editTextLocationP1Lan.setEnabled(false);
            editTextLocationP2Lat.setEnabled(false);
            editTextLocationP2Lan.setEnabled(false);
            editTextLocationP3Lat.setEnabled(false);
            editTextLocationP3Lan.setEnabled(false);
            editTextLocationP4Lat.setEnabled(false);
            editTextLocationP4Lan.setEnabled(false);

            AnimationHelper.collapse(buttonRecordLocationCenter);
            buttonRecordLocationCenter.setEnabled(false);
            AnimationHelper.collapse(buttonRecordLocationP1);
            buttonRecordLocationP1.setEnabled(false);
            AnimationHelper.collapse(buttonRecordLocationP2);
            buttonRecordLocationP2.setEnabled(false);
            AnimationHelper.collapse(buttonRecordLocationP3);
            buttonRecordLocationP3.setEnabled(false);
            AnimationHelper.collapse(buttonRecordLocationP4);
            buttonRecordLocationP4.setEnabled(false);

            circleImageView.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!classroomTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(classroomTitle);
        }

        if (!classroomAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(classroomAbb);
        }

        if (!classroomDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(classroomDescription);
        }

        if (!classroomFloor.equalsIgnoreCase("")) {
            editTextFloor.setText(classroomFloor);
        }
        
        if (classroomHasImage > 0) {
            checkBoxHasImage.setChecked(true);
        } else {
            checkBoxHasImage.setChecked(false);
        }

        editTextLocationCenterLat.setText(String.valueOf(classroomLat));
        editTextLocationCenterLan.setText(String.valueOf(classroomLan));

        editTextLocationP1Lat.setText(String.valueOf(classroomLatX1));
        editTextLocationP1Lan.setText(String.valueOf(classroomLanX1));

        editTextLocationP2Lat.setText(String.valueOf(classroomLatX2));
        editTextLocationP2Lan.setText(String.valueOf(classroomLanX2));

        editTextLocationP3Lat.setText(String.valueOf(classroomLatX3));
        editTextLocationP3Lan.setText(String.valueOf(classroomLanX3));

        editTextLocationP4Lat.setText(String.valueOf(classroomLatX4));
        editTextLocationP4Lan.setText(String.valueOf(classroomLanX4));

        if (isDeleted > 0) {
            checkBoxDelete.setChecked(true);
        } else {
            checkBoxDelete.setChecked(false);
        }

        if(classroomLocationRecordCenter){
            classroomLat = latitude;
            classroomLan = longitude;

            editTextLocationCenterLat.setText(String.valueOf(classroomLat));
            editTextLocationCenterLan.setText(String.valueOf(classroomLan));

            buttonRecordLocationCenter.setText("RECORDING");
            buttonRecordLocationCenter.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationCenter.setTypeface(mTypefaceHeading);
            buttonRecordLocationCenter.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorRed));
        }else{
            buttonRecordLocationCenter.setText("LOCKED");
            buttonRecordLocationCenter.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationCenter.setTypeface(mTypefaceHeading);
            buttonRecordLocationCenter.setBackgroundColor(ContextCompat.getColor(context,R.color.MainColorPrimary));
        }

        if(classroomLocationRecordP1){
            classroomLatX1 = latitude;
            classroomLanX1 = longitude;

            editTextLocationP1Lat.setText(String.valueOf(classroomLatX1));
            editTextLocationP1Lan.setText(String.valueOf(classroomLanX1));

            buttonRecordLocationP1.setText("RECORDING");
            buttonRecordLocationP1.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP1.setTypeface(mTypefaceHeading);
            buttonRecordLocationP1.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorRed));
        }else{
            buttonRecordLocationP1.setText("LOCKED");
            buttonRecordLocationP1.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP1.setTypeface(mTypefaceHeading);
            buttonRecordLocationP1.setBackgroundColor(ContextCompat.getColor(context,R.color.MainColorPrimary));
        }

        if(classroomLocationRecordP2){
            classroomLatX2 = latitude;
            classroomLanX2 = longitude;

            editTextLocationP2Lat.setText(String.valueOf(classroomLatX2));
            editTextLocationP2Lan.setText(String.valueOf(classroomLanX2));

            buttonRecordLocationP2.setText("RECORDING");
            buttonRecordLocationP2.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP2.setTypeface(mTypefaceHeading);
            buttonRecordLocationP2.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorRed));
        }else{
            buttonRecordLocationP2.setText("LOCKED");
            buttonRecordLocationP2.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP2.setTypeface(mTypefaceHeading);
            buttonRecordLocationP2.setBackgroundColor(ContextCompat.getColor(context,R.color.MainColorPrimary));
        }

        if(classroomLocationRecordP3){
            classroomLatX3 = latitude;
            classroomLanX3 = longitude;

            editTextLocationP3Lat.setText(String.valueOf(classroomLatX3));
            editTextLocationP3Lan.setText(String.valueOf(classroomLanX3));

            buttonRecordLocationP3.setText("RECORDING");
            buttonRecordLocationP3.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP3.setTypeface(mTypefaceHeading);
            buttonRecordLocationP3.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorRed));
        }else{
            buttonRecordLocationP3.setText("LOCKED");
            buttonRecordLocationP3.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP3.setTypeface(mTypefaceHeading);
            buttonRecordLocationP3.setBackgroundColor(ContextCompat.getColor(context,R.color.MainColorPrimary));
        }

        if(classroomLocationRecordP4){
            classroomLatX4 = latitude;
            classroomLanX4 = longitude;

            editTextLocationP4Lat.setText(String.valueOf(classroomLatX4));
            editTextLocationP4Lan.setText(String.valueOf(classroomLanX4));

            buttonRecordLocationP4.setText("RECORDING");
            buttonRecordLocationP4.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP4.setTypeface(mTypefaceHeading);
            buttonRecordLocationP4.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorRed));
        }else{
            buttonRecordLocationP4.setText("LOCKED");
            buttonRecordLocationP4.setTextColor(ContextCompat.getColor(context,R.color.ColorWhite));
            buttonRecordLocationP4.setTypeface(mTypefaceHeading);
            buttonRecordLocationP4.setBackgroundColor(ContextCompat.getColor(context,R.color.MainColorPrimary));
        }

        /*Circle Image Code*/
        if (classroomHasImage > 0) {
            if (classroomImageLink != null) {
                if (classroomImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(classroomImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(classroomImageLink)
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
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(createdByDate);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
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

    /**
     * Removes location updates from the FusedLocationApi.
     */
    private void stopLocationUpdates() {
        if (!mRequestingLocationUpdates) {
            Log.d(TAG, "stopLocationUpdates: updates never requested, no-op.");
            return;
        }

        // It is a good practice to remove location requests when the activity is in a paused or
        // stopped state. Doing so helps battery performance and is especially
        // recommended in applications that request frequent location updates.
        mFusedLocationClient.removeLocationUpdates(mLocationCallback)
                .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        mRequestingLocationUpdates = false;
                    }
                });
    }

    private void updateUI() {
        if (mCurrentLocation != null) {
            latitude = mCurrentLocation.getLatitude();
            longitude = mCurrentLocation.getLongitude();
            setViews(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Within {@code onPause()}, we remove location updates. Here, we resume receiving
        // location updates if the user has requested them.
        if (mRequestingLocationUpdates && checkPermissions()) {
            startLocationUpdates(this);
        } else if (!checkPermissions()) {
            requestPermissions();
        }

        Log.d(TAG, "onResume");
        if (checkGooglePlayService(this)) {
            if (mGoogleApiClient.isConnected() && mFlagGranted) {
                startLocationUpdates(this);
            }else{
                Log.d(TAG, "onResume mGoogleApiClient.isConnected() && mFlagGranted false");
            }
        }else{
            Log.d(TAG, "onResume checkGooglePlayService false");
        }

        updateUI();
    }

    @Override
    protected void onPause() {
        super.onPause();

        // Remove location updates to save battery.
        stopLocationUpdates();
    }

    /*
        latitude = location.getLatitude();
        longitude = location.getLongitude();
        setViews(this);
        */

    public void onSaveInstanceState(Bundle savedInstanceState) {
        savedInstanceState.putBoolean(KEY_REQUESTING_LOCATION_UPDATES, mRequestingLocationUpdates);
        savedInstanceState.putParcelable(KEY_LOCATION, mCurrentLocation);
        super.onSaveInstanceState(savedInstanceState);
    }

    private void showSnackbar(final int mainTextStringId, final int actionStringId,
                              View.OnClickListener listener) {
        Snackbar.make(
                findViewById(android.R.id.content),
                getString(mainTextStringId),
                Snackbar.LENGTH_INDEFINITE)
                .setAction(getString(actionStringId), listener).show();
    }

    private boolean checkPermissions() {
        int permissionState = ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION);
        return permissionState == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        boolean shouldProvideRationale =
                ActivityCompat.shouldShowRequestPermissionRationale(this,
                        Manifest.permission.ACCESS_FINE_LOCATION);

        // Provide an additional rationale to the user. This would happen if the user denied the
        // request previously, but didn't check the "Don't ask again" checkbox.
        if (shouldProvideRationale) {
            Log.i(TAG, "Displaying permission rationale to provide additional context.");
            showSnackbar(R.string.permission_rationale,
                    android.R.string.ok, new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            // Request permission
                            ActivityCompat.requestPermissions(CreateEditViewClassroomActivity.this,
                                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                                    REQUEST_PERMISSIONS_REQUEST_CODE);
                        }
                    });
        } else {
            Log.i(TAG, "Requesting permission");
            // Request permission. It's possible this can be auto answered if device policy
            // sets the permission in a given state or the user denied the permission
            // previously and checked "Never ask again".
            ActivityCompat.requestPermissions(CreateEditViewClassroomActivity.this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_PERMISSIONS_REQUEST_CODE);
        }
    }

    /**
     * Callback received when a permissions request has been completed.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
                                               super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.i(TAG, "onRequestPermissionResult");
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE) {
            if (grantResults.length <= 0) {
                // If user interaction was interrupted, the permission request is cancelled and you
                // receive empty arrays.
                Log.i(TAG, "User interaction was cancelled.");
            } else if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (mRequestingLocationUpdates) {
                    Log.i(TAG, "Permission granted, updates requested, starting location updates");
                    startLocationUpdates(this);
                }
            } else {
                // Permission denied.

                // Notify the user via a SnackBar that they have rejected a core permission for the
                // app, which makes the Activity useless. In a real app, core permissions would
                // typically be best requested during a welcome-screen flow.

                // Additionally, it is important to remember that a permission might have been
                // rejected without asking the user for permission (device policy or "Never ask
                // again" prompts). Therefore, a user interface affordance is typically implemented
                // when permissions are denied. Otherwise, your app could appear unresponsive to
                // touches or interactions which have required permissions.
                showSnackbar(R.string.permission_denied_explanation,
                        R.string.settings, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                // Build intent that displays the App settings screen.
                                Intent intent = new Intent();
                                intent.setAction(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                Uri uri = Uri.fromParts("package",
                                        BuildConfig.APPLICATION_ID, null);
                                intent.setData(uri);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                            }
                        });
            }
        }
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        Log.d(TAG, "Wait until user position");
    }

    @Override
    public void onConnectionSuspended(int i) {
        Log.d(TAG, "Connection suspended");
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        Log.d(TAG, "onConnectionFailed");
        /*
         * Google Play services can resolve some errors it detects.
         * If the error has a resolution, try sending an Intent to
         * start a Google Play services activity that can resolve
         * error.
         */
        if (connectionResult.hasResolution()) {
            try {

                // Start an Activity that tries to resolve the error
                connectionResult.startResolutionForResult(
                        this,
                        9000);

                /*
                 * thrown if Google Play services canceled the original
                 * PendingIntent
                 */

            } catch (IntentSender.SendIntentException e) {

                // Log the error
                e.printStackTrace();
                Log.i("onConnectionFailed", "" + e);
            }
        } else {
            Dialog dialog = GooglePlayServicesUtil.getErrorDialog(0, this, 0);
            if (dialog != null) {
                FragmentDialogError errorFragment = new FragmentDialogError();
                errorFragment.setDialog(dialog);
                FragmentTransaction ft = this.getSupportFragmentManager().beginTransaction();
                ft.add(errorFragment, null);
                ft.commitAllowingStateLoss();
            }
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        MY_CURRENT_LOCATION = location;
        USER_LAT = MY_CURRENT_LOCATION.getLatitude();
        USER_LON = MY_CURRENT_LOCATION.getLongitude();

        Log.d(TAG, "onLocationChanged");
    }

    @Override
    public void onResult(LocationSettingsResult locationSettingsResult) {
        Log.d(TAG, "onResult");

        final Status status = locationSettingsResult.getStatus();
        switch (status.getStatusCode()) {
            case LocationSettingsStatusCodes.SUCCESS:
                Log.d(TAG, "All location settings are satisfied.");
                if (MY_CURRENT_LOCATION == null) {
                    Log.d(TAG, "onResult SUCCESS MY_CURRENT_LOCATION == null");
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED
                            && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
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

                    mFusedLocationClient.getLastLocation()
                            .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                                @Override
                                public void onSuccess(Location location) {
                                    // Got last known location. In some rare situations, this can be null.
                                    if (location != null) {
                                        // Logic to handle location object
                                        MY_CURRENT_LOCATION = location;
                                        Log.d(TAG, "Reached new location code");
                                        USER_LAT = MY_CURRENT_LOCATION.getLatitude();
                                        USER_LON = MY_CURRENT_LOCATION.getLongitude();

                                        updateUI();
                                    }
                                }
                            });

                    //MY_CURRENT_LOCATION = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient);
                    //USER_LAT = MY_CURRENT_LOCATION.getLatitude();
                    //USER_LON = MY_CURRENT_LOCATION.getLongitude();
                }
                startLocationUpdates(this);
                break;

            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                Log.d(TAG,
                        "Location settings are not satisfied. Show the user a dialog to" +
                                "upgrade location settings ");

                try {
                    // Show the dialog by calling startResolutionForResult(), and check the result
                    // in onActivityResult().
                    status.startResolutionForResult(this, REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException e) {
                    Log.d(TAG, "PendingIntent unable to execute request.");
                }
                break;

            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                Log.d(TAG,
                        "Location settings are inadequate, and cannot be fixed here. Dialog " +
                                "not created.");
                break;
        }
    }
}
