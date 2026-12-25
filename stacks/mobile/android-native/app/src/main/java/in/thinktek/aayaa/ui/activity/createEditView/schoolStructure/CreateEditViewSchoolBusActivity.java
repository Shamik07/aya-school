package in.thinktek.aayaa.ui.activity.createEditView.schoolStructure;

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
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_BUS_CREATE_UPDATE_SCHOOL_BUS;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_BUS_GET_INDIVIDUAL_SCHOOL_BUS;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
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
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualSchoolBusModel;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualSchoolBusObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.SchoolBusStudentsListActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewSchoolBusActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewSchoolBusActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabBusStudents;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private AlertDialog mAlertDialog;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true,
            schoolBusDriverSelected = false;
    private static final int REQUEST_SELECT_BUS_DRIVER = 333;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private String type = "create",activityTitle,schoolBusDateOfManufacture = "",schoolBusManufactureName = "",
            schoolBusModelName = "",schoolBusCapacity = "", schoolBusAbb = "", schoolBusName = "";
    private ProgressDialog progressDialog;
    int schoolBusHasImage = 0,isOperational = 0,useBusDriverLocation = 0,hasSchoolBusDriver = 0,schoolBusId = 0;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",schoolBusImageLink = "";
    int createdByHasImage = 0;

    int startYear,startMonth,startDay;

    int schoolBusDriverStaffId = 0, schoolBusDriverHasImage = 0;
    String schoolBusDriverName = "", schoolBusDriverImageLink = "", schoolBusDriverAbb = "";

    CardView cardViewImage;
    CheckBox checkBoxHasImage;
    SquareLayout squareLayoutImage;
    CircleImageView circleImageViewImage;

    CardView cardViewDetails;
    TextInputLayout textInputLayoutBusName;
    EditText editTextBusName;
    TextInputLayout textInputLayoutBusAbb;
    EditText editTextBusAbb;
    TextInputLayout textInputLayoutCapacity;
    EditText editTextCapacity;
    TextInputLayout textInputLayoutModelName;
    EditText editTextModelName;
    TextInputLayout textInputLayoutManufactureName;
    EditText editTextManufactureName;
    TextInputLayout textInputLayoutDateOfManufacture;
    EditText editTextDateOfManufacture;

    CardView cardViewBusDetails;
    CheckBox checkBoxIsOperational;
    CheckBox checkBoxUseBusDriverLocation;

    CardView cardViewSchoolBusDriver;
    CheckBox checkBoxHasSchoolBusDriver;
    LinearLayout linearLayoutMainHasSchoolBusDriver;
    TextView textViewSchoolBusDriverTag;
    LinearLayout linearLayoutMainSchoolBusDriver;
    RelativeLayout relativeLayoutImageMainSchoolBusDriver;
    RelativeLayout relativeLayoutOuterCircleImageViewSchoolBusDriver;
    CircleImageView circleImageViewPicSchoolBusDriver;
    RelativeLayout relativeLayoutInnerTextViewSchoolBusDriver;
    TextView textViewAbbSchoolBusDriver;
    TextView textViewSchoolBusDriverTitle;
    Button buttonSelectSchoolBusDriver;

    private AyaRealtimeNode databaseReferenceMain, databaseReference,databaseReferenceSquareProfile;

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
                assert i != null;
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                assert i != null;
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

        setContentView(R.layout.activity_create_edit_view_school_bus);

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
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageViewImage = findViewById(R.id.circle_image_view_image);


        cardViewDetails = findViewById(R.id.card_view_delete);
        textInputLayoutBusName = findViewById(R.id.text_input_layout_bus_name);
        editTextBusName = findViewById(R.id.edit_text_bus_name);
        textInputLayoutBusAbb = findViewById(R.id.text_input_layout_abb);
        editTextBusAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutCapacity = findViewById(R.id.text_input_layout_capacity);
        editTextCapacity = findViewById(R.id.edit_text_capacity);
        textInputLayoutModelName = findViewById(R.id.text_input_layout_model_name);
        editTextModelName = findViewById(R.id.edit_text_model_name);
        textInputLayoutManufactureName = findViewById(R.id.text_input_layout_manufacture_name);
        editTextManufactureName = findViewById(R.id.edit_text_manufacture_name);
        textInputLayoutDateOfManufacture = findViewById(R.id.text_input_layout_date_of_manufacture);
        editTextDateOfManufacture = findViewById(R.id.edit_text_date_of_manufacture);


        cardViewBusDetails = findViewById(R.id.card_view_bus_details);
        checkBoxIsOperational = findViewById(R.id.check_box_is_operational);
        checkBoxUseBusDriverLocation = findViewById(R.id.check_box_use_bus_driver_location);


        cardViewSchoolBusDriver = findViewById(R.id.card_view_school_bus_driver);
        checkBoxHasSchoolBusDriver = findViewById(R.id.check_box_has_school_bus_driver);
        linearLayoutMainHasSchoolBusDriver = findViewById(R.id.linear_layout_has_school_bus_driver);
        textViewSchoolBusDriverTag = findViewById(R.id.text_view_school_bus_driver_tag);
        linearLayoutMainSchoolBusDriver = findViewById(R.id.linear_layout_main_school_bus_driver);
        relativeLayoutImageMainSchoolBusDriver = findViewById(R.id.relative_layout_image_main_school_bus_driver);
        relativeLayoutOuterCircleImageViewSchoolBusDriver = findViewById(R.id.relative_layout_outer_circle_image_view_school_bus_driver);
        circleImageViewPicSchoolBusDriver = findViewById(R.id.circle_image_view_pic_school_bus_driver);
        relativeLayoutInnerTextViewSchoolBusDriver = findViewById(R.id.relative_layout_inner_text_view_school_bus_driver);
        textViewAbbSchoolBusDriver = findViewById(R.id.text_view_abb_school_bus_driver);
        textViewSchoolBusDriverTitle = findViewById(R.id.text_view_school_bus_driver_title);
        buttonSelectSchoolBusDriver = findViewById(R.id.button_select_school_bus_driver);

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
        fabBusStudents = findViewById(R.id.fab_bus_students);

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
        if (schoolBusHasImage == 0) {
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

        circleImageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutBusName.setCounterEnabled(true);
        textInputLayoutBusName.setErrorEnabled(true);
        textInputLayoutBusName.setCounterMaxLength(150);
        textInputLayoutBusName.setTypeface(mTypefaceHeading);

        editTextBusName.setTypeface(mTypefaceSubHeading);
        editTextBusName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutBusName.setHint("");
            editTextBusName.setHint("Bus name");
            editTextBusName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextBusName.setHint("");
            textInputLayoutBusName.setHint("Bus name");
        }

        textInputLayoutBusAbb.setCounterEnabled(true);
        textInputLayoutBusAbb.setErrorEnabled(true);
        textInputLayoutBusAbb.setCounterMaxLength(3);
        textInputLayoutBusAbb.setTypeface(mTypefaceHeading);

        editTextBusAbb.setTypeface(mTypefaceHeading);
        editTextBusAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutBusAbb.setHint("");
            editTextBusAbb.setHint("Bus abbreviation");
            editTextBusAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextBusAbb.setHint("");
            textInputLayoutBusAbb.setHint("Bus abbreviation");
        }

        textInputLayoutCapacity.setCounterEnabled(true);
        textInputLayoutCapacity.setErrorEnabled(true);
        textInputLayoutCapacity.setCounterMaxLength(3);
        textInputLayoutCapacity.setTypeface(mTypefaceHeading);

        editTextCapacity.setTypeface(mTypefaceSubHeading);
        editTextCapacity.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCapacity.setHint("");
            editTextCapacity.setHint("Capacity");
            editTextCapacity.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextCapacity.setHint("");
            textInputLayoutCapacity.setHint("Capacity");
        }

        textInputLayoutModelName.setCounterEnabled(true);
        textInputLayoutModelName.setErrorEnabled(true);
        textInputLayoutModelName.setCounterMaxLength(150);
        textInputLayoutModelName.setTypeface(mTypefaceHeading);

        editTextModelName.setTypeface(mTypefaceSubHeading);
        editTextModelName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutModelName.setHint("");
            editTextModelName.setHint("Model name");
            editTextModelName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextModelName.setHint("");
            textInputLayoutModelName.setHint("Model name");
        }

        textInputLayoutManufactureName.setCounterEnabled(true);
        textInputLayoutManufactureName.setErrorEnabled(true);
        textInputLayoutManufactureName.setCounterMaxLength(150);
        textInputLayoutManufactureName.setTypeface(mTypefaceHeading);

        editTextManufactureName.setTypeface(mTypefaceSubHeading);
        editTextManufactureName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutManufactureName.setHint("");
            editTextManufactureName.setHint("Manufacture name");
            editTextManufactureName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextManufactureName.setHint("");
            textInputLayoutManufactureName.setHint("Manufacture name");
        }

        textInputLayoutDateOfManufacture.setCounterMaxLength(20);
        textInputLayoutDateOfManufacture.setCounterEnabled(true);
        textInputLayoutDateOfManufacture.setErrorEnabled(true);
        textInputLayoutDateOfManufacture.setTypeface(mTypefaceHeading);

        editTextDateOfManufacture.setTypeface(mTypefaceSubHeading);
        editTextDateOfManufacture.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDateOfManufacture.setHint("");
            editTextDateOfManufacture.setHint("Expiry date");
            editTextDateOfManufacture.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDateOfManufacture.setHint("");
            textInputLayoutDateOfManufacture.setHint("Expiry date");
        }

        editTextDateOfManufacture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Date
                final Calendar c = Calendar.getInstance();
                startYear = c.get(Calendar.YEAR);
                startMonth = c.get(Calendar.MONTH);
                startDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextDateOfManufacture.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                schoolBusDateOfManufacture = editTextDateOfManufacture.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });


        cardViewBusDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsOperational.setText("Is operational");
        checkBoxIsOperational.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsOperational.setTypeface(mTypefaceHeading);
        checkBoxIsOperational.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isOperational = 1;
                } else {
                    isOperational = 0;
                }
            }
        });

        checkBoxUseBusDriverLocation.setText("User bus driver GPS location");
        checkBoxUseBusDriverLocation.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxUseBusDriverLocation.setTypeface(mTypefaceHeading);
        checkBoxUseBusDriverLocation.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    useBusDriverLocation = 1;
                } else {
                    useBusDriverLocation = 0;
                }
            }
        });


        cardViewSchoolBusDriver.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSchoolBusDriverTag.setText("Class Teacher - ");
        textViewSchoolBusDriverTag.setTypeface(mTypefaceHeading);
        textViewSchoolBusDriverTag.setTextColor(ContextCompat.getColor(textViewSchoolBusDriverTag.getContext(), ColorProvider.ColorPrimaryText()));
        textViewSchoolBusDriverTitle.setTypeface(mTypefaceHeading);
        textViewSchoolBusDriverTitle.setTextColor(ContextCompat.getColor(textViewSchoolBusDriverTitle.getContext(), ColorProvider.ColorPrimary("Teacher")));
        checkBoxHasSchoolBusDriver.setText("Has class teacher");
        checkBoxHasSchoolBusDriver.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasSchoolBusDriver.setTypeface(mTypefaceSubHeading);
        checkBoxHasSchoolBusDriver.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasSchoolBusDriver = 1;
                    AnimationHelper.expand(linearLayoutMainHasSchoolBusDriver);
                    buttonSelectSchoolBusDriver.setVisibility(VISIBLE);
                } else {
                    hasSchoolBusDriver = 0;
                    AnimationHelper.collapse(linearLayoutMainHasSchoolBusDriver);
                    buttonSelectSchoolBusDriver.setVisibility(GONE);
                }
            }
        });

        buttonSelectSchoolBusDriver.setTypeface(mTypefaceHeading);
        buttonSelectSchoolBusDriver.setBackgroundColor(ContextCompat.getColor(buttonSelectSchoolBusDriver.getContext(), R.color.ColorButtonSelect));
        buttonSelectSchoolBusDriver.setTextColor(ContextCompat.getColor(buttonSelectSchoolBusDriver.getContext(), R.color.ColorWhite));
        buttonSelectSchoolBusDriver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select school bus driver");
                intent.putExtra("select","employee");
                intent.putExtra("type","school_bus");
                intent.putExtra("id",schoolBusId);
                startActivityForResult(intent, REQUEST_SELECT_BUS_DRIVER);
            }
        });


        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));


        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);
        checkBoxDelete.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isDeleted = 1;
                } else {
                    isDeleted = 0;
                }
            }
        });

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
                    if(editTextBusName.getText().length() > 150){
                        setSnackbar("School bus name has to be less than 150 characters", "alert");
                    }else if (editTextBusName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("School bus name cannot be blank ", "alert");
                    }else if(editTextBusAbb.getText().length() > 3){
                        setSnackbar("School bus abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextBusAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("School bus abbreviation cannot be blank ", "alert");
                    }else if(editTextCapacity.getText().length() > 3){
                        setSnackbar("School bus capacity cannot be more than 3 characters", "alert");
                    }else if (editTextCapacity.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("School bus capacity cannot be blank", "alert");
                    }else if(editTextModelName.getText().length() > 150){
                        setSnackbar("School bus model name cannot be more than 150 characters", "alert");
                    }else if (editTextModelName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("School bus model name cannot be can't be blank", "alert");
                    }else if(editTextManufactureName.getText().length() > 150){
                        setSnackbar("School bus manufacture name cannot be more than 150 characters", "alert");
                    }else if (editTextManufactureName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("School bus manufacture name can't be blank", "alert");
                    }else if(schoolBusHasImage > 0 && schoolBusImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please an image for the school bus", "alert");
                    }else if(hasSchoolBusDriver > 0 && !schoolBusDriverSelected && schoolBusDriverStaffId == 0){
                        setSnackbar("Please select a driver", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewSchoolBusActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new school bus");
                            }else{
                                progressDialog.setTitle("Updating school bus");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            schoolBusName = editTextBusName.getText().toString();
                            schoolBusAbb = editTextBusAbb.getText().toString();
                            schoolBusCapacity = editTextCapacity.getText().toString();
                            schoolBusModelName = editTextModelName.getText().toString();
                            schoolBusManufactureName = editTextManufactureName.getText().toString();
                            schoolBusDateOfManufacture = editTextDateOfManufacture.getText().toString();

                            schoolBusCapacity = editTextCapacity.getText().toString();

                            if(checkBoxUseBusDriverLocation.isChecked()){
                                useBusDriverLocation = 1;
                            }else{
                                useBusDriverLocation = 0;
                            }

                            if(checkBoxHasSchoolBusDriver.isChecked()){
                                hasSchoolBusDriver = 1;
                            }else{
                                hasSchoolBusDriver = 0;
                            }

                            if(checkBoxIsOperational.isChecked()){
                                isOperational = 1;
                            }else{
                                isOperational = 0;
                            }

                            if(checkBoxHasImage.isChecked()){
                                schoolBusHasImage = 1;
                                schoolBusImageLink = schoolBusImageLink;
                            }else{
                                schoolBusHasImage = 0;
                                schoolBusImageLink = "";
                            }
                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + SCHOOL_BUS_CREATE_UPDATE_SCHOOL_BUS;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SCHOOL_BUS_CREATE_UPDATE_SCHOOL_BUS " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
                                        String errorMessage;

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
                                                    setSnackbar("School bus has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create school bus. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create school bus. Please try again","alert");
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

                                        params.put("bus_name", schoolBusName);
                                        params.put("bus_has_image", String.valueOf(schoolBusHasImage));
                                        params.put("bus_image_link", schoolBusImageLink);
                                        params.put("bus_abb", schoolBusAbb);
                                        params.put("capacity", schoolBusCapacity);
                                        params.put("model_name", schoolBusModelName);
                                        params.put("manufacture_name",schoolBusManufactureName);
                                        params.put("date_of_manufacture", schoolBusDateOfManufacture);

                                        params.put("is_operational", String.valueOf(isOperational));
                                        params.put("has_driver", String.valueOf(hasSchoolBusDriver));
                                        params.put("use_bus_driver_location", String.valueOf(useBusDriverLocation));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("school_bus_driver_staff_id", String.valueOf(schoolBusDriverStaffId));

                                        params.put("school_bus_id", String.valueOf(schoolBusId));

                                        Log.d(TAG, "type " + type);

                                        Log.d(TAG, "bus_name " + schoolBusName);
                                        Log.d(TAG, "bus_has_image " + String.valueOf(schoolBusHasImage));
                                        Log.d(TAG, "bus_image_link " + schoolBusImageLink);
                                        Log.d(TAG, "bus_abb " + schoolBusAbb);
                                        Log.d(TAG, "capacity " + schoolBusCapacity);
                                        Log.d(TAG, "model_name " + schoolBusModelName);
                                        Log.d(TAG, "manufacture_name " + schoolBusManufactureName);
                                        Log.d(TAG, "date_of_manufacture " + schoolBusDateOfManufacture);

                                        Log.d(TAG, "is_operational " + String.valueOf(isOperational));
                                        Log.d(TAG, "has_driver " + String.valueOf(hasSchoolBusDriver));
                                        Log.d(TAG, "use_bus_driver_location " + String.valueOf(useBusDriverLocation));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "school_bus_driver_staff_id " + String.valueOf(schoolBusDriverStaffId));

                                        Log.d(TAG, "school_bus_id " + String.valueOf(schoolBusId));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_10_SECONDS;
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
                                        Log.d(TAG, "Response SCHOOL_BUS_CREATE_UPDATE_SCHOOL_BUS " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
                                        String errorMessage;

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
                                                    setSnackbar("School bus has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create school bus. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create school bus. Please try again","alert");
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

                                        params.put("bus_name", schoolBusName);
                                        params.put("bus_has_image", String.valueOf(schoolBusHasImage));
                                        params.put("bus_image_link", schoolBusImageLink);
                                        params.put("bus_abb", schoolBusAbb);
                                        params.put("capacity", schoolBusCapacity);
                                        params.put("model_name", schoolBusModelName);
                                        params.put("manufacture_name",schoolBusManufactureName);
                                        params.put("date_of_manufacture", schoolBusDateOfManufacture);

                                        params.put("is_operational", String.valueOf(isOperational));
                                        params.put("has_driver", String.valueOf(hasSchoolBusDriver));
                                        params.put("use_bus_driver_location", String.valueOf(useBusDriverLocation));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        params.put("school_bus_id", String.valueOf(schoolBusId));

                                        Log.d(TAG, "type " + type);

                                        Log.d(TAG, "bus_name " + schoolBusName);
                                        Log.d(TAG, "bus_has_image " + String.valueOf(schoolBusHasImage));
                                        Log.d(TAG, "bus_image_link " + schoolBusImageLink);
                                        Log.d(TAG, "bus_abb " + schoolBusAbb);
                                        Log.d(TAG, "capacity " + schoolBusCapacity);
                                        Log.d(TAG, "model_name " + schoolBusModelName);
                                        Log.d(TAG, "manufacture_name " + schoolBusManufactureName);
                                        Log.d(TAG, "date_of_manufacture " + schoolBusDateOfManufacture);

                                        Log.d(TAG, "is_operational " + String.valueOf(isOperational));
                                        Log.d(TAG, "has_driver " + String.valueOf(hasSchoolBusDriver));
                                        Log.d(TAG, "use_bus_driver_location " + String.valueOf(useBusDriverLocation));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

                                        Log.d(TAG, "school_bus_id " + String.valueOf(schoolBusId));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_10_SECONDS;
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
                    if(!type.equalsIgnoreCase("create")){
                        fabBusStudents.setVisibility(VISIBLE);
                    }
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                    fabBusStudents.setVisibility(GONE);
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        fabBusStudents.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), SchoolBusStudentsListActivity.class);
                launchNewIntent.putExtra("activity_title","Student of school bus - "+schoolBusName);
                launchNewIntent.putExtra("school_bus_id",schoolBusId);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create a school bus";
        }else{
            /*Get individual school bus*/
            schoolBusId = getIntent().getIntExtra("school_bus_id",0);
            schoolBusName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ schoolBusName;
            if(schoolBusId > 0){
                progressDialog = new ProgressDialog(CreateEditViewSchoolBusActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching school bus details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SCHOOL_BUS_GET_INDIVIDUAL_SCHOOL_BUS;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(General.isOnline()){
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response SCHOOL_BUS_GET_INDIVIDUAL_SCHOOL_BUS " + response);
                                performOnResponseMethod(response,context);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                setSnackbar("Unable to get school bus details. Please try again","info");
                                progressDialog.dismiss();
                                error.printStackTrace();
                                finish();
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

                                params.put("school_bus_id", String.valueOf(schoolBusId));
                                Log.d(TAG, "school_bus_id " + String.valueOf(schoolBusId));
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
                                Log.d(TAG, "Response SCHOOL_BUS_GET_INDIVIDUAL_SCHOOL_BUS " + response);
                                performOnResponseMethod(response,context);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                setSnackbar("Unable to get school bus details. Please try again","info");
                                progressDialog.dismiss();
                                error.printStackTrace();
                                finish();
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

                                params.put("school_bus_id", String.valueOf(schoolBusId));
                                Log.d(TAG, "school_bus_id " + String.valueOf(schoolBusId));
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
                    fabEdit.setVisibility(GONE);
                    fabBusStudents.setVisibility(GONE);
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.setVisibility(GONE);
                        fabBusStudents.setVisibility(GONE);
                    }else{
                        fabEdit.setVisibility(VISIBLE);
                        if(canEdit){
                            fabBusStudents.setVisibility(GONE);
                        }else{
                            fabBusStudents.setVisibility(VISIBLE);
                        }

                    }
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
        IndividualSchoolBusModel individualSchoolBusModel;

        if (!response.isEmpty()) {
            IndividualSchoolBusObjectModel individualSchoolBusObjectModel = mGson.fromJson(response, IndividualSchoolBusObjectModel.class);
            error = individualSchoolBusObjectModel.isError();
            if(error){
                setSnackbar("Unable to get school bus details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualSchoolBusModel = individualSchoolBusObjectModel.getIndividualSchoolBusModel();
                if(individualSchoolBusModel != null){
                    /*Set model variables and call setView*/
                    schoolBusName = individualSchoolBusModel.getBusName();
                    schoolBusAbb = individualSchoolBusModel.getBusAbb();
                    schoolBusHasImage = individualSchoolBusModel.getBusHasImage();
                    schoolBusImageLink = individualSchoolBusModel.getBusImageLink();

                    isOperational = individualSchoolBusModel.getIsOperational();
                    hasSchoolBusDriver = individualSchoolBusModel.getHasDriver();
                    schoolBusCapacity = individualSchoolBusModel.getCapacity();
                    useBusDriverLocation = individualSchoolBusModel.getUseBusDriverLocation();
                    schoolBusManufactureName = individualSchoolBusModel.getManufactureName();
                    schoolBusModelName = individualSchoolBusModel.getModelName();

                    schoolBusDriverStaffId = individualSchoolBusModel.getSchoolBusDriverStaffId();
                    schoolBusDriverName = individualSchoolBusModel.getSchoolBusDriverStaffName();
                    schoolBusDriverHasImage = individualSchoolBusModel.getSchoolBusDriverStaffHasImage();
                    schoolBusDriverImageLink = individualSchoolBusModel.getSchoolBusDriverStaffImageLink();
                    schoolBusDriverAbb = individualSchoolBusModel.getSchoolBusDriverStaffAbb();

                    isDeleted = individualSchoolBusModel.getIsDeleted();
                    createdByName = individualSchoolBusModel.getCreatedByUserName();
                    createdByHasImage = individualSchoolBusModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualSchoolBusModel.getCreatedByUserImageLink();
                    createdByAbb = individualSchoolBusModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualSchoolBusModel.getCreatedByUserSubAccountType();
                    createdByDate = individualSchoolBusModel.getDateCreated();
                    createdByDateTag = individualSchoolBusModel.getDateModified();

                    int tempSchoolBusDriverSelected = individualSchoolBusModel.getSchoolBusDriverSelected();
                    if(tempSchoolBusDriverSelected > 0){
                        schoolBusDriverSelected = true;
                        schoolBusDriverStaffId = individualSchoolBusModel.getSchoolBusDriverStaffId();
                        schoolBusDriverName = individualSchoolBusModel.getSchoolBusDriverStaffName();
                        schoolBusDriverAbb = individualSchoolBusModel.getSchoolBusDriverStaffAbb();
                        schoolBusDriverHasImage = individualSchoolBusModel.getSchoolBusDriverStaffHasImage();
                        schoolBusDriverImageLink = individualSchoolBusModel.getSchoolBusDriverStaffImageLink();
                        hasSchoolBusDriver = 1;
                    }else{
                        schoolBusDriverSelected = false;
                        hasSchoolBusDriver = 0;
                    }

                    Log.d(TAG, "createdByUserImageLink " + createdByUserImageLink);

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get school bus details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get school bus details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewBusDetails.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            cardViewSchoolBusDriver.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            fabBusStudents.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewBusDetails.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            cardViewSchoolBusDriver.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            
            checkBoxIsOperational.setEnabled(true);
            checkBoxUseBusDriverLocation.setEnabled(true);

            textInputLayoutBusName.setEnabled(true);
            textInputLayoutBusAbb.setEnabled(true);
            textInputLayoutCapacity.setEnabled(true);
            textInputLayoutModelName.setEnabled(true);

            textInputLayoutManufactureName.setEnabled(true);
            textInputLayoutDateOfManufacture.setEnabled(true);
            
            AnimationHelper.expand(buttonSelectSchoolBusDriver);
            buttonSelectSchoolBusDriver.setEnabled(true);

            editTextBusName.setEnabled(true);
            editTextBusAbb.setEnabled(true);
            editTextCapacity.setEnabled(true);
            editTextModelName.setEnabled(true);

            editTextManufactureName.setEnabled(true);
            editTextDateOfManufacture.setEnabled(true);

            circleImageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxIsOperational.setEnabled(false);
            checkBoxUseBusDriverLocation.setEnabled(false);

            textInputLayoutBusName.setEnabled(false);
            textInputLayoutBusAbb.setEnabled(false);
            textInputLayoutCapacity.setEnabled(false);
            textInputLayoutModelName.setEnabled(false);

            textInputLayoutManufactureName.setEnabled(false);
            textInputLayoutDateOfManufacture.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSchoolBusDriver);
            buttonSelectSchoolBusDriver.setEnabled(false);

            editTextBusName.setEnabled(false);
            editTextBusAbb.setEnabled(false);
            editTextCapacity.setEnabled(false);
            editTextModelName.setEnabled(false);

            editTextManufactureName.setEnabled(false);
            editTextDateOfManufacture.setEnabled(false);

            circleImageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!schoolBusName.equalsIgnoreCase("")) {
            editTextBusName.setText(schoolBusName);
        }

        if (!schoolBusAbb.equalsIgnoreCase("")) {
            editTextBusAbb.setText(schoolBusAbb);
        }

        if (!schoolBusCapacity.equalsIgnoreCase("")) {
            editTextCapacity.setText(schoolBusCapacity);
        }

        if (!schoolBusModelName.equalsIgnoreCase("")) {
            editTextModelName.setText(String.valueOf(schoolBusModelName));
        }

        if (!schoolBusManufactureName.equalsIgnoreCase("")) {
            editTextManufactureName.setText(String.valueOf(schoolBusManufactureName));
        }

        if (!schoolBusDateOfManufacture.equalsIgnoreCase("")) {
            editTextDateOfManufacture.setText(String.valueOf(schoolBusDateOfManufacture));
        }


        if(schoolBusHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }
        
        if(schoolBusDriverSelected){
            AnimationHelper.expand(linearLayoutMainSchoolBusDriver);
            buttonSelectSchoolBusDriver.setText("Change driver");
        }else{
            AnimationHelper.collapse(linearLayoutMainSchoolBusDriver);
            buttonSelectSchoolBusDriver.setText("Select driver");
        }

        if(isOperational > 0){
            checkBoxIsOperational.setChecked(true);
        }else{
            checkBoxIsOperational.setChecked(false);
        }

        if(useBusDriverLocation > 0){
            checkBoxUseBusDriverLocation.setChecked(true);
        }else{
            checkBoxUseBusDriverLocation.setChecked(false);
        }
        
        if(hasSchoolBusDriver > 0){
            checkBoxHasSchoolBusDriver.setChecked(true);
            buttonSelectSchoolBusDriver.setVisibility(VISIBLE);
            AnimationHelper.expand(linearLayoutMainHasSchoolBusDriver);
        }else{
            checkBoxHasSchoolBusDriver.setChecked(false);
            buttonSelectSchoolBusDriver.setVisibility(GONE);
            AnimationHelper.collapse(checkBoxHasSchoolBusDriver);
        }

        /*Circle Image Code*/
        if (schoolBusHasImage > 0) {
            if (schoolBusImageLink != null) {
                if (schoolBusImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(schoolBusImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(schoolBusImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewImage.getContext()).clear(
                        circleImageViewImage.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewImage.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        
        if(schoolBusDriverSelected){
            if(schoolBusDriverHasImage > 0){
                relativeLayoutOuterCircleImageViewSchoolBusDriver.setVisibility(View.VISIBLE);
                circleImageViewPicSchoolBusDriver.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewSchoolBusDriver.setVisibility(View.GONE);
                textViewAbbSchoolBusDriver.setVisibility(View.GONE);

                if (schoolBusDriverImageLink != null) {
                    if (schoolBusDriverImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(schoolBusDriverImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSchoolBusDriver);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(schoolBusDriverImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSchoolBusDriver);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicSchoolBusDriver.getContext()).clear(
                            circleImageViewPicSchoolBusDriver.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicSchoolBusDriver.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicSchoolBusDriver.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Teacher")));
                circleImageViewPicSchoolBusDriver.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewSchoolBusDriver.setVisibility(View.GONE);
                circleImageViewPicSchoolBusDriver.setVisibility(View.GONE);

                relativeLayoutInnerTextViewSchoolBusDriver.setVisibility(View.VISIBLE);
                textViewAbbSchoolBusDriver.setVisibility(View.VISIBLE);

                textViewAbbSchoolBusDriver.setText(schoolBusDriverAbb);
                textViewAbbSchoolBusDriver.setTypeface(mTypefaceHeading);
                textViewAbbSchoolBusDriver.setTextColor(ContextCompat.getColor(textViewAbbSchoolBusDriver.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewSchoolBusDriver.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSchoolBusDriver.getContext(),
                        CircleProvider.ColorDark("Teacher")));
                textViewAbbSchoolBusDriver.setBackground(ContextCompat.getDrawable(textViewAbbSchoolBusDriver.getContext(),
                        CircleProvider.ColorPrimary("Teacher")));
            }

            textViewSchoolBusDriverTitle.setText(schoolBusDriverName);
            textViewSchoolBusDriverTitle.setTypeface(mTypefaceHeading);
            textViewSchoolBusDriverTitle.setTextColor(ContextCompat.getColor(textViewSchoolBusDriverTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }



        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorPrimaryText()));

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

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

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

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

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
                            ActivityCompat.requestPermissions(CreateEditViewSchoolBusActivity.this,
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
                    schoolBusImageLink = data.getStringExtra("file_path");

                    if (schoolBusImageLink != null) {
                        if (schoolBusImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(schoolBusImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(schoolBusImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewImage);
                        }
                    } else {
                        Glide.with(circleImageViewImage.getContext()).clear(
                                circleImageViewImage.getRootView());
                        circleImageViewImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageViewImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    circleImageViewImage.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }break;

                
                case REQUEST_SELECT_BUS_DRIVER:{
                    schoolBusDriverImageLink = data.getStringExtra("select_image_link");
                    schoolBusDriverHasImage = data.getIntExtra("select_has_image", 0);
                    schoolBusDriverStaffId = data.getIntExtra("select_id",0);
                    schoolBusDriverName = data.getStringExtra("select_title");
                    schoolBusDriverAbb = data.getStringExtra("select_abb");
                    schoolBusDriverSelected = true;
                    setSnackbar("School bus driver selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_BUS_DRIVER){
                schoolBusDriverSelected = false;
                setSnackbar("Failed to select school bus driver","alert");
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
        uCrop.start(CreateEditViewSchoolBusActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String schoolBusTitleForFileTemp = schoolBusName;
            String schoolBusTitleForFile = schoolBusTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("schoolBus");
            String fileName = "record_school_bus_image_userId_" + String.valueOf(USER_ID) + "_" + schoolBusTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewSchoolBusActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewSchoolBusActivity");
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
