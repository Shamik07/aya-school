package in.thinktek.aayaa.ui.activity.createEditView.manageSchools;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_CREATE_UPDATE_GUEST_SCHOOL;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL;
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
import android.app.Activity;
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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.BuildConfig;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.IndividualGuestSchoolModel;
import in.thinktek.aayaa.model.individual.IndividualGuestSchoolObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.ClientNotesActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity;

public class CreateEditViewManageSchoolsGuestSchoolActivity extends AppCompatActivity{
    private static final String TAG = CreateEditViewManageSchoolsGuestSchoolActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName, textViewCreatedByDate,
            textViewCreatedByDateTag, textViewStreamTag, textViewAbbStream, textViewStreamTitle,
            textViewLocationCenterTag, textViewLocationP1Tag, textViewLocationP2Tag, textViewLocationP3Tag,
            textViewLocationP4Tag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails, cardViewDelete, cardViewCreatedBy,
            cardViewStream, cardViewSchool, cardViewPersonnel, cardViewIsCoaching, cardViewIsPrime,
            cardViewLocationCenter, cardViewLocationP1, cardViewLocationP2, cardViewLocationP3,
            cardViewLocationP4;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails, linearLayoutMainCreatedBy,
            linearLayoutMainStream;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabSchool, fabNote;
    private CheckBox checkBoxHasImage, checkBoxDelete, checkBoxIsCoaching, checkBoxIsPrime;
    private RelativeLayout relativeLayoutImage, relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy, relativeLayoutImageMainStream,
            relativeLayoutOuterCircleImageViewStream, relativeLayoutInnerTextViewStream;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView, circleImageViewPicCreatedBy, circleImageViewPicStream;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutAbb, textInputLayoutDescription, textInputLayoutPhone,
            textInputLayoutWebsite, textInputLayoutAddress, textInputLayoutPrincipal, textInputLayoutVicePrincipal, textInputLayoutLocationCenterLat,
            textInputLayoutLocationCenterLan, textInputLayoutLocationP1Lan, textInputLayoutLocationP1Lat, textInputLayoutLocationP2Lan, textInputLayoutLocationP2Lat,
            textInputLayoutLocationP3Lan, textInputLayoutLocationP3Lat, textInputLayoutLocationP4Lan, textInputLayoutLocationP4Lat;
    private EditText editTextTitle, editTextAbb, editTextDescription, editTextPhone, editTextWebsite,
            editTextAddress, editTextPrincipal, editTextVicePrincipal, editTextLocationCenterLat,
            editTextLocationCenterLan, editTextLocationP1Lan, editTextLocationP1Lat, editTextLocationP2Lan, editTextLocationP2Lat,
            editTextLocationP3Lan, editTextLocationP3Lat, editTextLocationP4Lan, editTextLocationP4Lat;
    private int guestSchoolHasImage = 0, isDeleted = 0;
    private String guestSchoolImageLink = "", guestSchoolTitle = "", guestSchoolAbb = "", guestSchoolDescription = "", errorMessage = "";
    private AyaRealtimeNode databaseReference, databaseReferenceSquareProfile;

    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false,
            streamSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_STREAM = 333;
    private String type = "create", activityTitle, streamImageLink = "", streamTitle = "",
            streamAbb = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectStream, buttonRecordLocationCenter, buttonRecordLocationP1, buttonRecordLocationP2,
            buttonRecordLocationP3, buttonRecordLocationP4;
    int guestSchoolId = 0, streamId = 0, streamHasImage = 0;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "";
    int createdByHasImage = 0, guestSchoolIsPrime = 0, guestSchoolIsCoaching = 0;
    String guestSchoolAddress = "", guestSchoolPhone = "", guestSchoolWebsite = "", guestSchoolPrincipal = "",
            guestSchoolVicePrincipal = "";
    double guestSchoolLat = 0.0, guestSchoolLan = 0.0, guestSchoolLatX1 = 0.0, guestSchoolLatX2 = 0.0, guestSchoolLatX3 = 0.0,
            guestSchoolLatX4 = 0.0, guestSchoolLanX1 = 0.0, guestSchoolLanX2 = 0.0, guestSchoolLanX3 = 0.0, guestSchoolLanX4 = 0.0,
            latitude = 0.0, longitude = 0.0;

    boolean guestSchoolLocationRecordCenter = false, guestSchoolLocationRecordP1 = false, guestSchoolLocationRecordP2 = false,
            guestSchoolLocationRecordP3 = false, guestSchoolLocationRecordP4 = false;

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

        setContentView(R.layout.activity_create_edit_manage_schools_guest_school);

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
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);

        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);

        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);

        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewSchool = findViewById(R.id.card_view_school);
        textInputLayoutPhone = findViewById(R.id.text_input_layout_phone);
        textInputLayoutWebsite = findViewById(R.id.text_input_layout_website);
        textInputLayoutAddress = findViewById(R.id.text_input_layout_address);
        editTextPhone = findViewById(R.id.edit_text_phone);
        editTextWebsite = findViewById(R.id.edit_text_website);
        editTextAddress = findViewById(R.id.edit_text_address);

        cardViewPersonnel = findViewById(R.id.card_view_personnel);
        textInputLayoutPrincipal = findViewById(R.id.text_input_layout_principal);
        textInputLayoutVicePrincipal = findViewById(R.id.text_input_layout_vice_principal);
        editTextPrincipal = findViewById(R.id.edit_text_principal);
        editTextVicePrincipal = findViewById(R.id.edit_text_vice_principal);

        cardViewIsCoaching = findViewById(R.id.card_view_is_coaching);
        checkBoxIsCoaching = findViewById(R.id.check_box_is_coaching);

        cardViewIsPrime = findViewById(R.id.card_view_is_prime);
        checkBoxIsPrime = findViewById(R.id.check_box_is_prime);

        cardViewLocationCenter = findViewById(R.id.card_view_location_center);
        textViewLocationCenterTag = findViewById(R.id.text_view_location_center_tag);
        textInputLayoutLocationCenterLat = findViewById(R.id.text_input_layout_location_center_lat);
        textInputLayoutLocationCenterLan = findViewById(R.id.text_input_layout_location_center_lan);
        editTextLocationCenterLat = findViewById(R.id.edit_text_location_center_lat);
        editTextLocationCenterLan = findViewById(R.id.edit_text_location_center_lan);
        buttonRecordLocationCenter = findViewById(R.id.button_record_location_center);

        cardViewLocationP1 = findViewById(R.id.card_view_location_p1);
        textViewLocationP1Tag = findViewById(R.id.text_view_location_p1_tag);
        textInputLayoutLocationP1Lat = findViewById(R.id.text_input_layout_location_p1_lat);
        textInputLayoutLocationP1Lan = findViewById(R.id.text_input_layout_location_p1_lan);
        editTextLocationP1Lat = findViewById(R.id.edit_text_location_p1_lat);
        editTextLocationP1Lan = findViewById(R.id.edit_text_location_p1_lan);
        buttonRecordLocationP1 = findViewById(R.id.button_record_location_p1);

        cardViewLocationP2 = findViewById(R.id.card_view_location_p2);
        textViewLocationP2Tag = findViewById(R.id.text_view_location_p2_tag);
        textInputLayoutLocationP2Lat = findViewById(R.id.text_input_layout_location_p2_lat);
        textInputLayoutLocationP2Lan = findViewById(R.id.text_input_layout_location_p2_lan);
        editTextLocationP2Lat = findViewById(R.id.edit_text_location_p2_lat);
        editTextLocationP2Lan = findViewById(R.id.edit_text_location_p2_lan);
        buttonRecordLocationP2 = findViewById(R.id.button_record_location_p2);

        cardViewLocationP3 = findViewById(R.id.card_view_location_p3);
        textViewLocationP3Tag = findViewById(R.id.text_view_location_p3_tag);
        textInputLayoutLocationP3Lat = findViewById(R.id.text_input_layout_location_p3_lat);
        textInputLayoutLocationP3Lan = findViewById(R.id.text_input_layout_location_p3_lan);
        editTextLocationP3Lat = findViewById(R.id.edit_text_location_p3_lat);
        editTextLocationP3Lan = findViewById(R.id.edit_text_location_p3_lan);
        buttonRecordLocationP3 = findViewById(R.id.button_record_location_p3);

        cardViewLocationP4 = findViewById(R.id.card_view_location_p4);
        textViewLocationP4Tag = findViewById(R.id.text_view_location_p4_tag);
        textInputLayoutLocationP4Lat = findViewById(R.id.text_input_layout_location_p4_lat);
        textInputLayoutLocationP4Lan = findViewById(R.id.text_input_layout_location_p4_lan);
        editTextLocationP4Lat = findViewById(R.id.edit_text_location_p4_lat);
        editTextLocationP4Lan = findViewById(R.id.edit_text_location_p4_lan);
        buttonRecordLocationP4 = findViewById(R.id.button_record_location_p4);

        cardViewStream = findViewById(R.id.card_view_stream);
        textViewStreamTag = findViewById(R.id.text_view_stream_tag);
        linearLayoutMainStream = findViewById(R.id.linear_layout_main_stream);
        relativeLayoutImageMainStream = findViewById(R.id.relative_layout_image_main_stream);
        relativeLayoutOuterCircleImageViewStream = findViewById(R.id.relative_layout_outer_circle_image_view_stream);
        circleImageViewPicStream = findViewById(R.id.circle_image_view_pic_stream);
        relativeLayoutInnerTextViewStream = findViewById(R.id.relative_layout_inner_text_view_stream);
        textViewAbbStream = findViewById(R.id.text_view_abb_stream);
        textViewStreamTitle = findViewById(R.id.text_view_stream_title);
        buttonSelectStream = findViewById(R.id.button_select_stream);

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
        fabSchool = findViewById(R.id.fab_school);
        fabNote = findViewById(R.id.fab_note);

        fabSchool.setSize(FloatingActionButton.SIZE_MINI);
        fabNote.setSize(FloatingActionButton.SIZE_MINI);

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

        if (guestSchoolHasImage == 0) {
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
                    guestSchoolHasImage = 1;
                    AnimationHelper.expand(squareLayoutImage);
                } else {
                    guestSchoolHasImage = 0;
                    AnimationHelper.collapse(squareLayoutImage);
                }
            }
        });

        checkBoxDelete.setText("Delete institute");
        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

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
        textInputLayoutTitle.setCounterMaxLength(100);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Guest school title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Guest school title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Guest school abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Guest school abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Guest school description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Guest school description");
        }

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        cardViewSchool.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutPhone.setCounterEnabled(true);
        textInputLayoutPhone.setErrorEnabled(true);
        textInputLayoutPhone.setCounterMaxLength(15);
        textInputLayoutPhone.setTypeface(mTypefaceHeading);

        editTextPhone.setTypeface(mTypefaceSubHeading);
        editTextPhone.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPhone.setHint("");
            editTextPhone.setHint("Guest school phone number");
            editTextPhone.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPhone.setHint("");
            textInputLayoutPhone.setHint("Guest school phone number");
        }

        textInputLayoutWebsite.setCounterEnabled(true);
        textInputLayoutWebsite.setErrorEnabled(true);
        textInputLayoutWebsite.setCounterMaxLength(100);
        textInputLayoutWebsite.setTypeface(mTypefaceHeading);

        editTextWebsite.setTypeface(mTypefaceSubHeading);
        editTextWebsite.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutWebsite.setHint("");
            editTextWebsite.setHint("Guest school website");
            editTextWebsite.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextWebsite.setHint("");
            textInputLayoutWebsite.setHint("Guest school website");
        }

        textInputLayoutAddress.setCounterEnabled(true);
        textInputLayoutAddress.setErrorEnabled(true);
        textInputLayoutAddress.setCounterMaxLength(500);
        textInputLayoutAddress.setTypeface(mTypefaceHeading);

        editTextAddress.setTypeface(mTypefaceSubHeading);
        editTextAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAddress.setHint("");
            editTextAddress.setHint("Guest school address");
            editTextAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAddress.setHint("");
            textInputLayoutAddress.setHint("Guest school address");
        }

        cardViewPersonnel.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutPrincipal.setCounterEnabled(true);
        textInputLayoutPrincipal.setErrorEnabled(true);
        textInputLayoutPrincipal.setCounterMaxLength(150);
        textInputLayoutPrincipal.setTypeface(mTypefaceHeading);

        editTextPrincipal.setTypeface(mTypefaceSubHeading);
        editTextPrincipal.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPrincipal.setHint("");
            editTextPrincipal.setHint("Guest school principal");
            editTextPrincipal.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPrincipal.setHint("");
            textInputLayoutPrincipal.setHint("Guest school principal");
        }

        textInputLayoutVicePrincipal.setCounterEnabled(true);
        textInputLayoutVicePrincipal.setErrorEnabled(true);
        textInputLayoutVicePrincipal.setCounterMaxLength(150);
        textInputLayoutVicePrincipal.setTypeface(mTypefaceHeading);

        editTextVicePrincipal.setTypeface(mTypefaceSubHeading);
        editTextVicePrincipal.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutVicePrincipal.setHint("");
            editTextVicePrincipal.setHint("Guest school vice principal");
            editTextVicePrincipal.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextVicePrincipal.setHint("");
            textInputLayoutVicePrincipal.setHint("Guest school vice principal");
        }

        cardViewIsCoaching.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsCoaching.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsCoaching.setTypeface(mTypefaceSubHeading);

        checkBoxIsCoaching.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    guestSchoolIsCoaching = 1;
                }else{
                    guestSchoolIsCoaching = 0;
                }
            }
        });

        cardViewIsPrime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsPrime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPrime.setTypeface(mTypefaceSubHeading);

        checkBoxIsPrime.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    guestSchoolIsPrime = 1;
                }else{
                    guestSchoolIsPrime = 0;
                }
            }
        });

        cardViewLocationCenter.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationCenterTag.setTypeface(mTypefaceHeading);
        textViewLocationCenterTag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewLocationCenterTag.setTypeface(mTypefaceHeading);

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

        cardViewLocationP1.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP1Tag.setTypeface(mTypefaceHeading);
        textViewLocationP1Tag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewLocationP1Tag.setTypeface(mTypefaceHeading);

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

        cardViewLocationP2.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP2Tag.setTypeface(mTypefaceHeading);
        textViewLocationP2Tag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewLocationP2Tag.setTypeface(mTypefaceHeading);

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

        cardViewLocationP3.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP3Tag.setTypeface(mTypefaceHeading);
        textViewLocationP3Tag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewLocationP3Tag.setTypeface(mTypefaceHeading);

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

        cardViewLocationP4.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewLocationP4Tag.setTypeface(mTypefaceHeading);
        textViewLocationP4Tag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewLocationP4Tag.setTypeface(mTypefaceHeading);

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

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        buttonRecordLocationCenter.setTypeface(mTypefaceHeading);
        buttonRecordLocationCenter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(guestSchoolLocationRecordCenter){
                    guestSchoolLocationRecordCenter = false;
                    stopLocationUpdates();
                }else{
                    guestSchoolLocationRecordCenter = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        buttonRecordLocationP1.setTypeface(mTypefaceHeading);
        buttonRecordLocationP1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(guestSchoolLocationRecordP1){
                    guestSchoolLocationRecordP1 = false;
                    stopLocationUpdates();
                }else{
                    guestSchoolLocationRecordP1 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        buttonRecordLocationP2.setTypeface(mTypefaceHeading);
        buttonRecordLocationP2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(guestSchoolLocationRecordP2){
                    guestSchoolLocationRecordP2 = false;
                    stopLocationUpdates();
                }else{
                    guestSchoolLocationRecordP2 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        buttonRecordLocationP3.setTypeface(mTypefaceHeading);
        buttonRecordLocationP3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(guestSchoolLocationRecordP3){
                    guestSchoolLocationRecordP3 = false;
                    stopLocationUpdates();
                }else{
                    guestSchoolLocationRecordP3 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        buttonRecordLocationP4.setTypeface(mTypefaceHeading);
        buttonRecordLocationP4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(guestSchoolLocationRecordP4){
                    guestSchoolLocationRecordP4 = false;
                    stopLocationUpdates();
                }else{
                    guestSchoolLocationRecordP4 = true;
                    startButtonLocationUpdates(view.getContext());
                }
                setViews(view.getContext());
            }
        });

        buttonSelectStream.setTypeface(mTypefaceHeading);
        buttonSelectStream.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select stream");
                intent.putExtra("select","stream");
                intent.putExtra("type","all");
                intent.putExtra("id",0);
                startActivityForResult(intent, REQUEST_SELECT_STREAM);
            }
        });

        fabSchool.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSchool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Go to school page*/
                GUEST_SCHOOL_ID = guestSchoolId;
                Intent launchNewIntent = new Intent(view.getContext(), SchoolActivity.class);
                launchNewIntent.putExtra("activity_title", guestSchoolTitle);
                launchNewIntent.putExtra("guest_school_id", guestSchoolId);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        fabNote.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), ClientNotesActivity.class);
                launchNewIntent.putExtra("guest_school_id", guestSchoolId);
                launchNewIntent.putExtra("guest_school_title", guestSchoolTitle);
                launchNewIntent.putExtra("guest_school_has_image", guestSchoolHasImage);
                launchNewIntent.putExtra("guest_school_image_link", guestSchoolImageLink);
                launchNewIntent.putExtra("guest_school_abb", guestSchoolAbb);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(editTextTitle.getText().length() > 100){
                        setSnackbar("Guest school title has to be less than 100 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Guest school title cannot be blank ", "alert");
                    }

                    else if(editTextDescription.getText().length() > 501){
                        setSnackbar("Description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Description cannot be blank ", "alert");
                    }

                    else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Guest school abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Guest school abb cannot be blank ", "alert");
                    }

                    else if(editTextAddress.getText().length() > 501){
                        setSnackbar("Address cannot be more than 500 characters", "alert");
                    }else if (editTextAddress.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Address cannot be blank ", "alert");
                    }

                    else if(editTextPhone.getText().length() > 16){
                        setSnackbar("Phone number cannot be more than 15 digits", "alert");
                    }else if (editTextPhone.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Phone number cannot be blank ", "alert");
                    }

                    else if(editTextWebsite.getText().length() > 101){
                        setSnackbar("Website address cannot be more than 100 characters", "alert");
                    }else if (editTextWebsite.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Website address cannot be blank ", "alert");
                    }

                    else if(editTextPrincipal.getText().length() > 150){
                        setSnackbar("Principal name cannot be more than 150 characters", "alert");
                    }else if (editTextPrincipal.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Principal name cannot be blank ", "alert");
                    }

                    else if(editTextVicePrincipal.getText().length() > 150){
                        setSnackbar("Vice principal name cannot be more than 150 characters", "alert");
                    }else if (editTextVicePrincipal.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Vice principal name cannot be blank ", "alert");
                    }

                    else if(editTextLocationCenterLan.getText().length() > 11){
                        setSnackbar("Location center lan cannot be more than 10 characters", "alert");
                    }else if (editTextLocationCenterLan.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location center lan cannot be blank ", "alert");
                    }

                    else if(editTextLocationCenterLat.getText().length() > 11){
                        setSnackbar("Location center lat cannot be more than 10 characters", "alert");
                    }else if (editTextLocationCenterLat.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location center lat cannot be blank ", "alert");
                    }

                    else if(editTextLocationP1Lan.getText().length() > 11){
                        setSnackbar("Location P1 lan cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP1Lan.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P1 lan cannot be blank ", "alert");
                    }

                    else if(editTextLocationP1Lat.getText().length() > 11){
                        setSnackbar("Location P1 lat cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP1Lat.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P1 lat cannot be blank ", "alert");
                    }

                    else if(editTextLocationP2Lan.getText().length() > 11){
                        setSnackbar("Location P2 lan cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP2Lan.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P2 lan cannot be blank ", "alert");
                    }

                    else if(editTextLocationP2Lat.getText().length() > 11){
                        setSnackbar("Location P2 lat cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP2Lat.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P2 lat cannot be blank ", "alert");
                    }

                    else if(editTextLocationP3Lan.getText().length() > 11){
                        setSnackbar("Location P3 lan cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP3Lan.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P3 lan cannot be blank ", "alert");
                    }

                    else if(editTextLocationP3Lat.getText().length() > 11){
                        setSnackbar("Location P3 lat cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP3Lat.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P3 lat cannot be blank ", "alert");
                    }

                    else if(editTextLocationP4Lan.getText().length() > 11){
                        setSnackbar("Location P4 lan cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP4Lan.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P4 lan cannot be blank ", "alert");
                    }

                    else if(editTextLocationP4Lat.getText().length() > 11){
                        setSnackbar("Location P4 lat cannot be more than 10 characters", "alert");
                    }else if (editTextLocationP4Lat.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Location P4 lat cannot be blank ", "alert");
                    }

                    else if (streamId == 0){
                        setSnackbar("Please select a stream ", "alert");
                    }else if(!streamSelected){
                        setSnackbar("Please select a stream ", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageSchoolsGuestSchoolActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new guest school");
                            }else{
                                progressDialog.setTitle("Updating guest school");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            guestSchoolTitle = editTextTitle.getText().toString();
                            guestSchoolAbb = editTextAbb.getText().toString();
                            guestSchoolDescription = editTextDescription.getText().toString();
                            guestSchoolAddress = editTextAddress.getText().toString();
                            guestSchoolPhone = editTextPhone.getText().toString();
                            guestSchoolWebsite = editTextWebsite.getText().toString();
                            guestSchoolPrincipal = editTextPrincipal.getText().toString();
                            guestSchoolVicePrincipal = editTextVicePrincipal.getText().toString();

                            guestSchoolLan = Double.parseDouble(editTextLocationCenterLan.getText().toString());
                            guestSchoolLat = Double.parseDouble(editTextLocationCenterLat.getText().toString());

                            guestSchoolLanX1 = Double.parseDouble(editTextLocationP1Lan.getText().toString());
                            guestSchoolLatX1 = Double.parseDouble(editTextLocationP1Lat.getText().toString());

                            guestSchoolLanX2 = Double.parseDouble(editTextLocationP2Lan.getText().toString());
                            guestSchoolLatX2 = Double.parseDouble(editTextLocationP2Lat.getText().toString());

                            guestSchoolLanX3 = Double.parseDouble(editTextLocationP3Lan.getText().toString());
                            guestSchoolLatX3 = Double.parseDouble(editTextLocationP3Lat.getText().toString());

                            guestSchoolLanX4 = Double.parseDouble(editTextLocationP4Lan.getText().toString());
                            guestSchoolLatX4 = Double.parseDouble(editTextLocationP4Lat.getText().toString());

                            if(checkBoxIsCoaching.isChecked()){
                                guestSchoolIsCoaching = 1;
                            }else{
                                guestSchoolIsCoaching = 0;
                            }

                            if(checkBoxHasImage.isChecked()){
                                guestSchoolHasImage = 1;
                                guestSchoolImageLink = guestSchoolImageLink;
                            }else{
                                guestSchoolHasImage = 0;
                                guestSchoolImageLink = "";
                            }
                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + SCHOOL_CREATE_UPDATE_GUEST_SCHOOL;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SCHOOL_CREATE_UPDATE_GUEST_SCHOOL " + response);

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
                                                    setSnackbar("Guest school has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create guest school. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create guest school. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create guest school. Please try again","alert");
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
                                        params.put("title", guestSchoolTitle);
                                        params.put("description", guestSchoolDescription);
                                        params.put("abb", guestSchoolAbb);
                                        params.put("address", guestSchoolAddress);
                                        params.put("phone", guestSchoolPhone);
                                        params.put("website", guestSchoolWebsite);
                                        params.put("principle", guestSchoolPrincipal);
                                        params.put("vice_principle", guestSchoolVicePrincipal);
                                        params.put("lat", String.valueOf(guestSchoolLat));
                                        params.put("lan", String.valueOf(guestSchoolLan));

                                        params.put("lat_x1", String.valueOf(guestSchoolLatX1));
                                        params.put("lat_x2", String.valueOf(guestSchoolLatX2));
                                        params.put("lat_x3", String.valueOf(guestSchoolLatX3));
                                        params.put("lat_x4", String.valueOf(guestSchoolLatX4));

                                        params.put("lan_x1", String.valueOf(guestSchoolLanX1));
                                        params.put("lan_x2", String.valueOf(guestSchoolLanX2));
                                        params.put("lan_x3", String.valueOf(guestSchoolLanX3));
                                        params.put("lan_x4", String.valueOf(guestSchoolLanX4));

                                        params.put("has_image", String.valueOf(guestSchoolHasImage));
                                        params.put("image_link", guestSchoolImageLink);

                                        params.put("is_coaching", String.valueOf(guestSchoolIsCoaching));
                                        params.put("school_is_prime", String.valueOf(guestSchoolIsPrime));
                                        params.put("stream_id", String.valueOf(streamId));

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("guest_school_id", String.valueOf(guestSchoolId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "title " + guestSchoolTitle);
                                        Log.d(TAG, "description " + guestSchoolDescription);
                                        Log.d(TAG, "abb " + guestSchoolAbb);
                                        Log.d(TAG, "phone " + guestSchoolPhone);
                                        Log.d(TAG, "website " + guestSchoolWebsite);
                                        Log.d(TAG, "principle " + guestSchoolPrincipal);
                                        Log.d(TAG, "vice_principle " + guestSchoolVicePrincipal);
                                        Log.d(TAG, "lat " + String.valueOf(guestSchoolLat));
                                        Log.d(TAG, "lan " + String.valueOf(guestSchoolLan));

                                        Log.d(TAG, "lat_x1 " + String.valueOf(guestSchoolLatX1));
                                        Log.d(TAG, "lat_x2 " + String.valueOf(guestSchoolLatX2));
                                        Log.d(TAG, "lat_x3 " + String.valueOf(guestSchoolLatX3));
                                        Log.d(TAG, "lat_x4 " + String.valueOf(guestSchoolLatX4));

                                        Log.d(TAG, "lan_x1 " + String.valueOf(guestSchoolLanX1));
                                        Log.d(TAG, "lan_x2 " + String.valueOf(guestSchoolLanX2));
                                        Log.d(TAG, "lan_x3 " + String.valueOf(guestSchoolLanX3));
                                        Log.d(TAG, "lan_x4 " + String.valueOf(guestSchoolLanX4));

                                        Log.d(TAG, "has_image " + String.valueOf(guestSchoolHasImage));
                                        Log.d(TAG, "image_link " + guestSchoolImageLink);

                                        Log.d(TAG, "is_coaching " + String.valueOf(guestSchoolIsCoaching));
                                        Log.d(TAG, "school_is_prime " + String.valueOf(guestSchoolIsPrime));
                                        Log.d(TAG, "stream_id " + String.valueOf(streamId));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));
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
                                        Log.d(TAG, "Response SCHOOL_CREATE_UPDATE_GUEST_SCHOOL " + response);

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
                                                    setSnackbar("Guest school has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create guest school. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create guest school. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create guest school. Please try again","alert");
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
                                        params.put("title", guestSchoolTitle);
                                        params.put("description", guestSchoolDescription);
                                        params.put("abb", guestSchoolAbb);
                                        params.put("address", guestSchoolAddress);
                                        params.put("phone", guestSchoolPhone);
                                        params.put("website", guestSchoolWebsite);
                                        params.put("principle", guestSchoolPrincipal);
                                        params.put("vice_principle", guestSchoolVicePrincipal);
                                        params.put("lat", String.valueOf(guestSchoolLat));
                                        params.put("lan", String.valueOf(guestSchoolLan));

                                        params.put("lat_x1", String.valueOf(guestSchoolLatX1));
                                        params.put("lat_x2", String.valueOf(guestSchoolLatX2));
                                        params.put("lat_x3", String.valueOf(guestSchoolLatX3));
                                        params.put("lat_x4", String.valueOf(guestSchoolLatX4));

                                        params.put("lan_x1", String.valueOf(guestSchoolLanX1));
                                        params.put("lan_x2", String.valueOf(guestSchoolLanX2));
                                        params.put("lan_x3", String.valueOf(guestSchoolLanX3));
                                        params.put("lan_x4", String.valueOf(guestSchoolLanX4));

                                        params.put("has_image", String.valueOf(guestSchoolHasImage));
                                        params.put("image_link", guestSchoolImageLink);

                                        params.put("is_coaching", String.valueOf(guestSchoolIsCoaching));
                                        params.put("school_is_prime", String.valueOf(guestSchoolIsPrime));
                                        params.put("stream_id", String.valueOf(streamId));

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("guest_school_id", String.valueOf(guestSchoolId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "title " + guestSchoolTitle);
                                        Log.d(TAG, "description " + guestSchoolDescription);
                                        Log.d(TAG, "abb " + guestSchoolAbb);
                                        Log.d(TAG, "phone " + guestSchoolPhone);
                                        Log.d(TAG, "website " + guestSchoolWebsite);
                                        Log.d(TAG, "principle " + guestSchoolPrincipal);
                                        Log.d(TAG, "vice_principle " + guestSchoolVicePrincipal);
                                        Log.d(TAG, "lat " + String.valueOf(guestSchoolLat));
                                        Log.d(TAG, "lan " + String.valueOf(guestSchoolLan));

                                        Log.d(TAG, "lat_x1 " + String.valueOf(guestSchoolLatX1));
                                        Log.d(TAG, "lat_x2 " + String.valueOf(guestSchoolLatX2));
                                        Log.d(TAG, "lat_x3 " + String.valueOf(guestSchoolLatX3));
                                        Log.d(TAG, "lat_x4 " + String.valueOf(guestSchoolLatX4));

                                        Log.d(TAG, "lan_x1 " + String.valueOf(guestSchoolLanX1));
                                        Log.d(TAG, "lan_x2 " + String.valueOf(guestSchoolLanX2));
                                        Log.d(TAG, "lan_x3 " + String.valueOf(guestSchoolLanX3));
                                        Log.d(TAG, "lan_x4 " + String.valueOf(guestSchoolLanX4));

                                        Log.d(TAG, "has_image " + String.valueOf(guestSchoolHasImage));
                                        Log.d(TAG, "image_link " + guestSchoolImageLink);

                                        Log.d(TAG, "is_coaching " + String.valueOf(guestSchoolIsCoaching));
                                        Log.d(TAG, "school_is_prime " + String.valueOf(guestSchoolIsPrime));
                                        Log.d(TAG, "stream_id " + String.valueOf(streamId));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));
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
            activityTitle = "Create a guest school";
        }else{
            /*Get individual stream*/
            guestSchoolId = getIntent().getIntExtra("guest_school_id",0);
            guestSchoolTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ guestSchoolTitle;
            if(guestSchoolId > 0){
                progressDialog = new ProgressDialog(CreateEditViewManageSchoolsGuestSchoolActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching guest school details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guest school details. Please try again","info");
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

                            params.put("guest_school_id", String.valueOf(guestSchoolId));
                            Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));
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
                            Log.d(TAG, "Response SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guest school details. Please try again","info");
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

                            params.put("guest_school_id", String.valueOf(guestSchoolId));
                            Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));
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
                    fabEdit.hide();
                    fabNote.hide();
                } else {
                    if(type.equalsIgnoreCase("create")) {
                        fabSend.show();
                        fabEdit.hide();
                        fabNote.hide();
                    }else{
                        fabSend.show();
                        fabEdit.show();
                        fabNote.show();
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
        IndividualGuestSchoolModel individualGuestSchoolModel;

        if (!response.isEmpty()) {
            IndividualGuestSchoolObjectModel individualGuestSchoolObjectModel = mGson.fromJson(response, IndividualGuestSchoolObjectModel.class);
            error = individualGuestSchoolObjectModel.isError();
            if(error){
                setSnackbar("Unable to get guest school details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualGuestSchoolModel = individualGuestSchoolObjectModel.getIndividualGuestSchoolModel();
                if(individualGuestSchoolModel != null){
                    /*Set model variables and call setView*/
                    guestSchoolId = individualGuestSchoolModel.getGuestSchoolId();
                    guestSchoolTitle = individualGuestSchoolModel.getSchoolTitle();
                    guestSchoolDescription = individualGuestSchoolModel.getSchoolDescription();
                    guestSchoolAbb = individualGuestSchoolModel.getSchoolAbb();
                    guestSchoolHasImage = individualGuestSchoolModel.getSchoolHasImage();
                    guestSchoolImageLink = individualGuestSchoolModel.getSchoolImageLink();
                    guestSchoolIsPrime = individualGuestSchoolModel.getIsPrime();
                    guestSchoolIsCoaching = individualGuestSchoolModel.getIsCoaching();

                    guestSchoolAddress = individualGuestSchoolModel.getSchoolAddress();
                    guestSchoolPhone = individualGuestSchoolModel.getSchoolPhone();
                    guestSchoolWebsite = individualGuestSchoolModel.getSchoolWebsite();
                    guestSchoolPrincipal = individualGuestSchoolModel.getPrincipal();
                    guestSchoolVicePrincipal = individualGuestSchoolModel.getVicePrincipal();

                    guestSchoolLat = individualGuestSchoolModel.getSchoolLat();
                    guestSchoolLan = individualGuestSchoolModel.getSchoolLan();

                    guestSchoolLatX1 = individualGuestSchoolModel.getSchoolLatX1();
                    guestSchoolLatX2 = individualGuestSchoolModel.getSchoolLatX2();
                    guestSchoolLatX3 = individualGuestSchoolModel.getSchoolLatX3();
                    guestSchoolLatX4 = individualGuestSchoolModel.getSchoolLatX4();

                    guestSchoolLanX1 = individualGuestSchoolModel.getSchoolLanX1();
                    guestSchoolLanX2 = individualGuestSchoolModel.getSchoolLanX2();
                    guestSchoolLanX3 = individualGuestSchoolModel.getSchoolLanX3();
                    guestSchoolLanX4 = individualGuestSchoolModel.getSchoolLanX4();

                    isDeleted = individualGuestSchoolModel.getIsDeleted();
                    createdByName = individualGuestSchoolModel.getCreatedByUserName();
                    createdByHasImage = individualGuestSchoolModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualGuestSchoolModel.getCreatedByUserImageLink();
                    createdByAbb = individualGuestSchoolModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualGuestSchoolModel.getCreatedByUserSubAccountType();
                    createdByDate = individualGuestSchoolModel.getDateCreated();
                    createdByDateTag = individualGuestSchoolModel.getDateModified();

                    streamId = individualGuestSchoolModel.getStreamId();
                    streamTitle = individualGuestSchoolModel.getStreamTitle();
                    streamAbb = individualGuestSchoolModel.getStreamAbb();
                    streamHasImage = individualGuestSchoolModel.getStreamHasImage();
                    streamImageLink = individualGuestSchoolModel.getStreamImageLink();

                    if(streamId != 0){
                        streamSelected = true;
                    }else{
                        streamSelected = false;
                    }
                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get guest school details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get guest school details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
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



    public void setViews(Context context) {
        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);

            textInputLayoutPhone.setEnabled(true);
            textInputLayoutWebsite.setEnabled(true);
            textInputLayoutAddress.setEnabled(true);

            textInputLayoutPrincipal.setEnabled(true);
            textInputLayoutVicePrincipal.setEnabled(true);

            AnimationHelper.expand(buttonSelectStream);
            buttonSelectStream.setVisibility(View.VISIBLE);
            buttonSelectStream.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);

            editTextPhone.setEnabled(true);
            editTextWebsite.setEnabled(true);
            editTextAddress.setEnabled(true);

            editTextPrincipal.setEnabled(true);
            editTextVicePrincipal.setEnabled(true);

            textInputLayoutLocationCenterLat.setEnabled(true);
            textInputLayoutLocationCenterLan.setEnabled(true);
            editTextLocationCenterLat.setEnabled(true);
            editTextLocationCenterLan.setEnabled(true);
            buttonRecordLocationCenter.setEnabled(true);
            buttonRecordLocationCenter.setVisibility(View.VISIBLE);
            AnimationHelper.expand(buttonRecordLocationCenter);

            textInputLayoutLocationP1Lat.setEnabled(true);
            textInputLayoutLocationP1Lan.setEnabled(true);
            editTextLocationP1Lat.setEnabled(true);
            editTextLocationP1Lan.setEnabled(true);
            buttonRecordLocationP1.setEnabled(true);
            buttonRecordLocationP1.setVisibility(View.VISIBLE);
            AnimationHelper.expand(buttonRecordLocationP1);

            textInputLayoutLocationP2Lat.setEnabled(true);
            textInputLayoutLocationP2Lan.setEnabled(true);
            editTextLocationP2Lat.setEnabled(true);
            editTextLocationP2Lan.setEnabled(true);
            buttonRecordLocationP2.setEnabled(true);
            buttonRecordLocationP2.setVisibility(View.VISIBLE);
            AnimationHelper.expand(buttonRecordLocationP2);

            textInputLayoutLocationP3Lat.setEnabled(true);
            textInputLayoutLocationP3Lan.setEnabled(true);
            editTextLocationP3Lat.setEnabled(true);
            editTextLocationP3Lan.setEnabled(true);
            buttonRecordLocationP3.setEnabled(true);
            buttonRecordLocationP3.setVisibility(View.VISIBLE);
            AnimationHelper.expand(buttonRecordLocationP3);

            textInputLayoutLocationP4Lat.setEnabled(true);
            textInputLayoutLocationP4Lan.setEnabled(true);
            editTextLocationP4Lat.setEnabled(true);
            editTextLocationP4Lan.setEnabled(true);
            buttonRecordLocationP4.setEnabled(true);
            buttonRecordLocationP4.setVisibility(View.VISIBLE);
            AnimationHelper.expand(buttonRecordLocationP4);

            checkBoxIsCoaching.setEnabled(true);
            checkBoxIsPrime.setEnabled(true);

            circleImageView.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);

            textInputLayoutPhone.setEnabled(false);
            textInputLayoutWebsite.setEnabled(false);
            textInputLayoutAddress.setEnabled(false);

            textInputLayoutPrincipal.setEnabled(false);
            textInputLayoutVicePrincipal.setEnabled(false);

            AnimationHelper.collapse(buttonSelectStream);
            buttonSelectStream.setVisibility(GONE);
            buttonSelectStream.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);

            editTextPhone.setEnabled(false);
            editTextWebsite.setEnabled(false);
            editTextAddress.setEnabled(false);

            editTextPrincipal.setEnabled(false);
            editTextVicePrincipal.setEnabled(false);

            textInputLayoutLocationCenterLat.setEnabled(false);
            textInputLayoutLocationCenterLan.setEnabled(false);
            editTextLocationCenterLat.setEnabled(false);
            editTextLocationCenterLan.setEnabled(false);
            buttonRecordLocationCenter.setEnabled(false);
            buttonRecordLocationCenter.setVisibility(GONE);
            AnimationHelper.collapse(buttonRecordLocationCenter);

            textInputLayoutLocationP1Lat.setEnabled(false);
            textInputLayoutLocationP1Lan.setEnabled(false);
            editTextLocationP1Lat.setEnabled(false);
            editTextLocationP1Lan.setEnabled(false);
            buttonRecordLocationP1.setEnabled(false);
            buttonRecordLocationP1.setVisibility(GONE);
            AnimationHelper.collapse(buttonRecordLocationP1);

            textInputLayoutLocationP2Lat.setEnabled(false);
            textInputLayoutLocationP2Lan.setEnabled(false);
            editTextLocationP2Lat.setEnabled(false);
            editTextLocationP2Lan.setEnabled(false);
            buttonRecordLocationP2.setEnabled(false);
            buttonRecordLocationP2.setVisibility(GONE);
            AnimationHelper.collapse(buttonRecordLocationP2);

            textInputLayoutLocationP3Lat.setEnabled(false);
            textInputLayoutLocationP3Lan.setEnabled(false);
            editTextLocationP3Lat.setEnabled(false);
            editTextLocationP3Lan.setEnabled(false);
            buttonRecordLocationP3.setEnabled(false);
            buttonRecordLocationP3.setVisibility(GONE);
            AnimationHelper.collapse(buttonRecordLocationP3);

            textInputLayoutLocationP4Lat.setEnabled(false);
            textInputLayoutLocationP4Lan.setEnabled(false);
            editTextLocationP4Lat.setEnabled(false);
            editTextLocationP4Lan.setEnabled(false);
            buttonRecordLocationP4.setEnabled(false);
            buttonRecordLocationP4.setVisibility(GONE);
            AnimationHelper.collapse(buttonRecordLocationP4);

            checkBoxIsCoaching.setEnabled(false);
            checkBoxIsPrime.setEnabled(false);

            circleImageView.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!guestSchoolTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(guestSchoolTitle);
        }

        if (!guestSchoolAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(guestSchoolAbb);
        }

        if (!guestSchoolDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(guestSchoolDescription);
        }


        if (!guestSchoolPhone.equalsIgnoreCase("")) {
            editTextPhone.setText(guestSchoolPhone);
        }

        if (!guestSchoolWebsite.equalsIgnoreCase("")) {
            editTextWebsite.setText(guestSchoolWebsite);
        }

        if (!guestSchoolAddress.equalsIgnoreCase("")) {
            editTextAddress.setText(guestSchoolAddress);
        }


        if (!guestSchoolPrincipal.equalsIgnoreCase("")) {
            editTextPrincipal.setText(guestSchoolPrincipal);
        }

        if (!guestSchoolVicePrincipal.equalsIgnoreCase("")) {
            editTextVicePrincipal.setText(guestSchoolVicePrincipal);
        }

        if(guestSchoolIsCoaching > 0){
            checkBoxIsCoaching.setChecked(true);
        }else{
            checkBoxIsCoaching.setChecked(false);
        }

        if(guestSchoolIsPrime > 0){
            checkBoxIsPrime.setChecked(true);
        }else{
            checkBoxIsPrime.setChecked(false);
        }

        if(guestSchoolLocationRecordCenter){
            guestSchoolLat = latitude;
            guestSchoolLan = longitude;

            editTextLocationCenterLat.setText(String.valueOf(guestSchoolLat));
            editTextLocationCenterLan.setText(String.valueOf(guestSchoolLan));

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

        if(guestSchoolLocationRecordP1){
            guestSchoolLatX1 = latitude;
            guestSchoolLanX1 = longitude;

            editTextLocationP1Lat.setText(String.valueOf(guestSchoolLatX1));
            editTextLocationP1Lan.setText(String.valueOf(guestSchoolLanX1));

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

        if(guestSchoolLocationRecordP2){
            guestSchoolLatX2 = latitude;
            guestSchoolLanX2 = longitude;

            editTextLocationP2Lat.setText(String.valueOf(guestSchoolLatX2));
            editTextLocationP2Lan.setText(String.valueOf(guestSchoolLanX2));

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

        if(guestSchoolLocationRecordP3){
            guestSchoolLatX3 = latitude;
            guestSchoolLanX3 = longitude;

            editTextLocationP3Lat.setText(String.valueOf(guestSchoolLatX3));
            editTextLocationP3Lan.setText(String.valueOf(guestSchoolLanX3));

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

        if(guestSchoolLocationRecordP4){
            guestSchoolLatX4 = latitude;
            guestSchoolLanX4 = longitude;

            editTextLocationP4Lat.setText(String.valueOf(guestSchoolLatX4));
            editTextLocationP4Lan.setText(String.valueOf(guestSchoolLanX4));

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

        editTextLocationCenterLat.setText(String.valueOf(guestSchoolLat));
        editTextLocationCenterLan.setText(String.valueOf(guestSchoolLan));

        editTextLocationP1Lat.setText(String.valueOf(guestSchoolLatX1));
        editTextLocationP1Lan.setText(String.valueOf(guestSchoolLanX1));

        editTextLocationP2Lat.setText(String.valueOf(guestSchoolLatX2));
        editTextLocationP2Lan.setText(String.valueOf(guestSchoolLanX2));

        editTextLocationP3Lat.setText(String.valueOf(guestSchoolLatX3));
        editTextLocationP3Lan.setText(String.valueOf(guestSchoolLanX3));

        editTextLocationP4Lat.setText(String.valueOf(guestSchoolLatX4));
        editTextLocationP4Lan.setText(String.valueOf(guestSchoolLanX4));

        if(guestSchoolHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(streamSelected){
            AnimationHelper.expand(linearLayoutMainStream);
        }else{
            AnimationHelper.collapse(linearLayoutMainStream);
        }

        /*Circle Image Code*/
        if (guestSchoolHasImage > 0) {
            if (guestSchoolImageLink != null) {
                if (guestSchoolImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guestSchoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guestSchoolImageLink)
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

        if(streamSelected){
            if(streamHasImage > 0){
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.VISIBLE);
                circleImageViewPicStream.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStream.setVisibility(GONE);
                textViewAbbStream.setVisibility(GONE);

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

            }else{
                relativeLayoutOuterCircleImageViewStream.setVisibility(GONE);
                circleImageViewPicStream.setVisibility(GONE);

                relativeLayoutInnerTextViewStream.setVisibility(View.VISIBLE);
                textViewAbbStream.setVisibility(View.VISIBLE);

                textViewAbbStream.setText(streamAbb);
                textViewAbbStream.setTypeface(mTypefaceHeading);
                textViewAbbStream.setTextColor(ContextCompat.getColor(textViewAbbStream.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewStream.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStream.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbStream.setBackground(ContextCompat.getDrawable(textViewAbbStream.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewStreamTitle.setText(streamTitle);
            textViewStreamTitle.setTypeface(mTypefaceHeading);
            textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewStreamTag.setText("Stream - ");
        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(!type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.VISIBLE);
            checkBoxDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
            textViewCreatedByTitle.setVisibility(View.VISIBLE);
            linearLayoutMainCreatedBy.setVisibility(View.VISIBLE);
            relativeLayoutImageMainCreateBy.setVisibility(View.VISIBLE);
            textViewCreatedByName.setVisibility(View.VISIBLE);
            textViewCreatedByDate.setVisibility(View.VISIBLE);
            textViewCreatedByDateTag.setVisibility(View.VISIBLE);
            cardViewStream.setVisibility(View.VISIBLE);

            fabEdit.show();
            fabSchool.show();
            fabNote.show();

            buttonSelectStream.setText("Change stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            if(isDeleted > 0){
                checkBoxDelete.setChecked(true);
            }else{
                checkBoxDelete.setChecked(false);
            }

            if(createdByHasImage > 0){
                relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.VISIBLE);
                circleImageViewPicCreatedBy.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCreatedBy.setVisibility(GONE);
                textViewAbbCreatedBy.setVisibility(GONE);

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
                circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(createdByUserSubAccountType)));
                circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(GONE);
                circleImageViewPicCreatedBy.setVisibility(GONE);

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

            textViewCreatedByDate.setText("Date created - "+createdByDate);
            textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
            textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),ColorProvider.ColorSecondaryText()));

            textViewCreatedByDateTag.setText(createdByDateTag);
            textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
            textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),ColorProvider.ColorSecondaryText()));
        }else{
            activityTitle = "Create a guest school";
            textViewActivityTitle.setText(activityTitle);

            buttonSelectStream.setText("Select stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            cardViewDelete.setVisibility(GONE);
            checkBoxDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            textViewCreatedByTitle.setVisibility(GONE);
            linearLayoutMainCreatedBy.setVisibility(GONE);
            relativeLayoutImageMainCreateBy.setVisibility(GONE);
            textViewCreatedByName.setVisibility(GONE);
            textViewCreatedByDate.setVisibility(GONE);
            textViewCreatedByDateTag.setVisibility(GONE);

            fabEdit.hide();
            fabSchool.hide();
            fabNote.hide();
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
                            ActivityCompat.requestPermissions(CreateEditViewManageSchoolsGuestSchoolActivity.this,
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
                }break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    guestSchoolImageLink = data.getStringExtra("file_path");
                    guestSchoolHasImage = 1;

                    if (guestSchoolImageLink != null) {
                        if (guestSchoolImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(guestSchoolImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(guestSchoolImageLink)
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

                case REQUEST_SELECT_STREAM:{
                    streamImageLink = data.getStringExtra("select_image_link");
                    streamHasImage = data.getIntExtra("select_has_image", 0);
                    streamId = data.getIntExtra("select_id",0);
                    streamTitle = data.getStringExtra("select_title");
                    streamAbb = data.getStringExtra("select_abb");
                    streamSelected = true;
                    setSnackbar("Stream selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_STREAM){
                streamSelected = false;
                setViews(this);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }
    }

    public void startButtonLocationUpdates(Context context) {
        if (!mRequestingLocationUpdates) {
            mRequestingLocationUpdates = true;
            startLocationUpdates(context);
        }
    }

    /**
     * Requests location updates from the FusedLocationApi. Note: we don't call this unless location
     * runtime permission has been granted.
     */
    private void startLocationUpdates(final Context context) {
        // Begin by checking if the device has the necessary location settings.
        mSettingsClient.checkLocationSettings(mLocationSettingsRequest)
                .addOnSuccessListener(this, new OnSuccessListener<LocationSettingsResponse>() {
                    @Override
                    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
                        Log.i(TAG, "All location settings are satisfied.");

                        //noinspection MissingPermission
                        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                                != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(context,
                                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
                                    rae.startResolutionForResult(CreateEditViewManageSchoolsGuestSchoolActivity.this, REQUEST_CHECK_SETTINGS);
                                } catch (IntentSender.SendIntentException sie) {
                                    Log.i(TAG, "PendingIntent unable to execute request.");
                                }
                                break;
                            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                                String errorMessage = "Location settings are inadequate, and cannot be " +
                                        "fixed here. Fix in Settings.";
                                Log.e(TAG, errorMessage);
                                Toast.makeText(CreateEditViewManageSchoolsGuestSchoolActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                                mRequestingLocationUpdates = false;
                        }

                        updateUI();
                    }
                });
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
        uCrop.start(CreateEditViewManageSchoolsGuestSchoolActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guestSchoolTitleForFileTemp = guestSchoolTitle;
            String guestSchoolTitleForFile = guestSchoolTitleForFileTemp.replaceAll(" ", "_").toLowerCase();


            String fileName = "record_guest_school_image_userId_" + String.valueOf(USER_ID) + "_" + guestSchoolTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageSchoolsGuestSchoolActivity.this, ImageCropResultActivity.class);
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
                            ActivityCompat.requestPermissions(CreateEditViewManageSchoolsGuestSchoolActivity.this,
                                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                                    REQUEST_PERMISSIONS_REQUEST_CODE);
                        }
                    });
        } else {
            Log.i(TAG, "Requesting permission");
            // Request permission. It's possible this can be auto answered if device policy
            // sets the permission in a given state or the user denied the permission
            // previously and checked "Never ask again".
            ActivityCompat.requestPermissions(CreateEditViewManageSchoolsGuestSchoolActivity.this,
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
}
