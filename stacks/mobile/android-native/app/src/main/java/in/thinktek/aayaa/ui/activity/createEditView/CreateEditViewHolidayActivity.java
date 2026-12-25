package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.HOLIDAY_CREATE_UPDATE_HOLIDAY;
import static in.thinktek.aayaa.tools.AppConstants.HOLIDAY_GET_INDIVIDUAL_HOLIDAY;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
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
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerHolidayForAdapter;
import in.thinktek.aayaa.model.individual.desk.IndividualHolidayModel;
import in.thinktek.aayaa.model.individual.desk.IndividualHolidayObjectModel;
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

public class CreateEditViewHolidayActivity extends AppCompatActivity {

    private static final String TAG = CreateEditViewHolidayActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy,
            textViewCreatedByName, textViewCreatedByDate,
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
    private AlertDialog mAlertDialog;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false, imageSelectionTypeSquare = false,
            receiverSelected = false;
    private static final int REQUEST_SELECT_CLASS = 412;
    private static final int REQUEST_SELECT_DIVISION = 413;
    private static final int REQUEST_SELECT_INDIVIDUAL = 414;
    private String type = "create", activityTitle, individualUserSubAccountType = "", holidayType = "",
            holidayTitle = "", holidayDescription = "", holidayImageLink = "",
            holidayFromDate = "", holidayToDate = "", schoolClassTitle = "", schoolClassAbb = "", schoolClassImageLink = "",
            schoolName = "", schoolAbb = "", schoolImageLink = "", divisionTitle = "", divisionAbb = "", divisionImageLink = "",
            individualUserName = "", individualUserImageLink = "", individualUserAbb = "";
    private ProgressDialog progressDialog;
    int schoolClassId = 0, schoolDivId = 0, individualUserPrimeId = 0,
            individualUserAccountId = 0, holidayId = 0, schoolClassHasImage = 0,
            schoolHasImage = 0, divisionHasImage = 0, individualUserHasImage = 0, holidayDone = 0,
            notificationSent = 0, numberOfDays = 0;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "";
    int createdByHasImage = 0, holidayHasImage = 0;
    private int levelHolidayFor[] = {0, 1, 2, 3, 4, 5, 6, 7};
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxIsRegular;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    ImageView imageViewImage;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewHolidayDate;
    TextView textViewDateTimeTitle;
    LinearLayout linearLayoutSendDate;
    TextInputLayout textInputLayoutFromDate;
    EditText editTextFromDate;
    TextInputLayout textInputLayoutToDate;
    EditText editTextToDate;

    CardView cardViewHolidayFor;
    TextView textViewHolidayTypeTag;
    Spinner spinnerHolidayType;
    CustomSpinnerHolidayForAdapter customSpinnerHolidayForAdapter;
    TextView textViewHolidayForTag;
    LinearLayout linearLayoutMainHolidayFor;
    RelativeLayout relativeLayoutImageMainHolidayFor;
    RelativeLayout relativeLayoutOuterCircleImageViewHolidayFor;
    CircleImageView circleImageViewPicHolidayFor;
    RelativeLayout relativeLayoutInnerTextViewHolidayFor;
    TextView textViewAbbHolidayFor;
    TextView textViewHolidayForTitle;
    Button buttonSelectHolidayFor;

    private int startYear, startMonth, startDay, position, isRegular;

    Snackbar snackbar;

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

        setContentView(R.layout.activity_create_edit_view_holiday);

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
        checkBoxIsRegular = findViewById(R.id.check_box_is_regular);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);


        cardViewHolidayDate = findViewById(R.id.card_view_holiday_date);
        textViewDateTimeTitle = findViewById(R.id.text_view_send_date_time_title);
        linearLayoutSendDate = findViewById(R.id.linear_layout_send_date);
        textInputLayoutFromDate = findViewById(R.id.text_input_layout_from_date);
        editTextFromDate = findViewById(R.id.edit_text_from_date);
        textInputLayoutToDate = findViewById(R.id.text_input_layout_to_date);
        editTextToDate = findViewById(R.id.edit_text_to_date);


        cardViewHolidayFor = findViewById(R.id.card_view_holiday_for);
        textViewHolidayTypeTag = findViewById(R.id.text_view_holiday_type_tag);
        spinnerHolidayType = findViewById(R.id.spinner_holiday_type);
        customSpinnerHolidayForAdapter = new CustomSpinnerHolidayForAdapter(this, levelHolidayFor);
        spinnerHolidayType.setAdapter(customSpinnerHolidayForAdapter);
        textViewHolidayForTag = findViewById(R.id.text_view_holiday_for_tag);
        linearLayoutMainHolidayFor = findViewById(R.id.linear_layout_main_holiday_for);
        relativeLayoutImageMainHolidayFor = findViewById(R.id.relative_layout_image_main_holiday_for);
        relativeLayoutOuterCircleImageViewHolidayFor = findViewById(R.id.relative_layout_outer_circle_image_view_holiday_for);
        circleImageViewPicHolidayFor = findViewById(R.id.circle_image_view_pic_holiday_for);
        relativeLayoutInnerTextViewHolidayFor = findViewById(R.id.relative_layout_inner_text_view_holiday_for);
        textViewAbbHolidayFor = findViewById(R.id.text_view_abb_holiday_for);
        textViewHolidayForTitle = findViewById(R.id.text_view_holiday_for_title);
        buttonSelectHolidayFor = findViewById(R.id.button_select_holiday_for);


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
        if (type.equalsIgnoreCase("create")) {
            position = getIntent().getIntExtra("position", 0);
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
        if (holidayHasImage == 0) {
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

        checkBoxIsRegular.setText("Holiday is periodic");
        checkBoxIsRegular.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsRegular.setTypeface(mTypefaceSubHeading);
        checkBoxIsRegular.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isRegular = 1;
                } else {
                    isRegular = 0;
                }
            }
        });

        imageViewImage.setOnClickListener(new View.OnClickListener() {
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
            editTextTitle.setHint("Title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Description");
        }


        cardViewHolidayDate.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDateTimeTitle.setText("Select holiday from and to dates -");
        textViewDateTimeTitle.setTypeface(mTypefaceSubHeading);
        textViewDateTimeTitle.setTextColor(ContextCompat.getColor(textViewDateTimeTitle.getContext(), ColorProvider.ColorSecondaryText()));
        textInputLayoutFromDate.setCounterEnabled(true);
        textInputLayoutFromDate.setErrorEnabled(true);
        textInputLayoutFromDate.setTypeface(mTypefaceHeading);

        editTextFromDate.setTypeface(mTypefaceSubHeading);
        editTextFromDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFromDate.setHint("");
            editTextFromDate.setHint("From -");
            editTextFromDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFromDate.setHint("");
            textInputLayoutFromDate.setHint("From -");
        }

        editTextFromDate.setOnClickListener(new View.OnClickListener() {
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

                                editTextFromDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                holidayFromDate = editTextFromDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutToDate.setCounterEnabled(true);
        textInputLayoutToDate.setErrorEnabled(true);
        textInputLayoutToDate.setTypeface(mTypefaceHeading);

        editTextToDate.setTypeface(mTypefaceSubHeading);
        editTextToDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutToDate.setHint("");
            editTextToDate.setHint("To -");
            editTextToDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextToDate.setHint("");
            textInputLayoutToDate.setHint("To -");
        }

        editTextToDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Date
                final Calendar c = Calendar.getInstance();
                startYear = c.get(Calendar.YEAR);
                startMonth = c.get(Calendar.MONTH);
                startDay = c.get(Calendar.DAY_OF_MONTH);
                startDay = startDay + 1;

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextToDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                holidayToDate = editTextToDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });


        cardViewHolidayFor.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewHolidayTypeTag.setText("Type - ");
        textViewHolidayTypeTag.setTypeface(mTypefaceSubHeading);
        textViewHolidayTypeTag.setTextColor(ContextCompat.getColor(textViewHolidayTypeTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewHolidayForTag.setText("Holiday for - ");
        textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
        textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewHolidayForTitle.setTypeface(mTypefaceHeading);
        textViewHolidayForTitle.setTextColor(ContextCompat.getColor(textViewHolidayForTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectHolidayFor.setTypeface(mTypefaceHeading);
        buttonSelectHolidayFor.setBackgroundColor(ContextCompat.getColor(buttonSelectHolidayFor.getContext(), R.color.ColorButtonSelect));
        buttonSelectHolidayFor.setTextColor(ContextCompat.getColor(buttonSelectHolidayFor.getContext(), R.color.ColorWhite));
        buttonSelectHolidayFor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (spinnerHolidayType.getSelectedItemPosition()) {
                    case 0: {
                        /*All*/
                    }
                    break;

                    case 1: {
                        /*School*/
                    }
                    break;

                    case 2: {
                        /*Class*/
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select class");
                        intent.putExtra("select", "class");
                        intent.putExtra("type", "all");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_CLASS);
                    }
                    break;

                    case 3: {
                        /*Division*/
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select division");
                        intent.putExtra("select", "division");
                        intent.putExtra("type", "all");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                    }
                    break;

                    case 4: {
                        /*Students*/
                    }
                    break;

                    case 5: {
                        /*Teachers*/
                    }
                    break;

                    case 6: {
                        /*Staff*/
                    }
                    break;

                    case 7: {
                        /*Individual*/
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select individual");
                        intent.putExtra("select", "individual");
                        intent.putExtra("type", "all");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_INDIVIDUAL);
                    }
                    break;

                    default: {
                        /*All*/
                    }
                    break;
                }
            }
        });

        spinnerHolidayType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                holidayAdapterCode(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                /*Nothing*/
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                receiverSelected = true;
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


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Holiday title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Holiday title cannot be blank ", "alert");
                    } else if (editTextFromDate.getText().length() > 20) {
                        setSnackbar("From date cannot be more than 20 characters", "alert");
                    } else if (editTextFromDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("From date cannot be blank ", "alert");
                    } else if (editTextToDate.getText().length() > 20) {
                        setSnackbar("To date cannot be more than 20 characters", "alert");
                    } else if (editTextToDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("To date cannot be blank ", "alert");
                    } else if (editTextDescription.getText().length() > 500) {
                        setSnackbar("Holiday description cannot be more than 500 characters", "alert");
                    } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Holiday description cannot be blank", "alert");
                    } else if (!receiverSelected) {
                        setSnackbar("Please select holiday receiver", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewHolidayActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new holiday");
                            } else {
                                progressDialog.setTitle("Updating holiday");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            holidayTitle = editTextTitle.getText().toString();
                            holidayDescription = editTextDescription.getText().toString();
                            holidayFromDate = editTextFromDate.getText().toString();
                            holidayToDate = editTextToDate.getText().toString();

                            if (checkBoxHasImage.isChecked()) {
                                holidayHasImage = 1;
                                holidayImageLink = holidayImageLink;
                            } else {
                                holidayHasImage = 0;
                                holidayImageLink = "";
                            }

                            if (checkBoxIsRegular.isChecked()) {
                                isRegular = 1;
                            } else {
                                isRegular = 0;
                            }

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            fabSend.setEnabled(false);

                            holidayType = General.getHolidayForFromAdapterPosition(spinnerHolidayType.getSelectedItemPosition());

                            final Context context = view.getContext();
                            String url = URL_API + HOLIDAY_CREATE_UPDATE_HOLIDAY;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response HOLIDAY_CREATE_UPDATE_HOLIDAY " + response);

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
                                                    setSnackbar("Holiday has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create holiday. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create holiday. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }

                                        fabSend.setEnabled(true);
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create holiday. Please try again", "alert");
                                        progressDialog.dismiss();
                                        error.printStackTrace();
                                        fabSend.setEnabled(true);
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
                                        params.put("school_class_id", String.valueOf(schoolClassId));
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("individual_user_prime_id", String.valueOf(individualUserPrimeId));
                                        params.put("individual_user_account_id", String.valueOf(individualUserAccountId));
                                        params.put("individual_user_sub_account_type", individualUserSubAccountType);
                                        params.put("holiday_type", holidayType);
                                        params.put("holiday_title", holidayTitle);
                                        params.put("holiday_description", holidayDescription);
                                        params.put("holiday_has_image", String.valueOf(holidayHasImage));
                                        params.put("holiday_image_link", holidayImageLink);
                                        params.put("holiday_from_date", holidayFromDate);
                                        params.put("holiday_to_date", holidayToDate);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("is_regular", String.valueOf(isRegular));

                                        params.put("holiday_id", String.valueOf(holidayId));

                                        Log.d(TAG, "type  " + type);
                                        Log.d(TAG, "school_class_id  " + String.valueOf(schoolClassId));
                                        Log.d(TAG, "school_div_id  " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "individual_user_prime_id  " + String.valueOf(individualUserPrimeId));
                                        Log.d(TAG, "individual_user_account_id  " + String.valueOf(individualUserAccountId));
                                        Log.d(TAG, "individual_user_sub_account_type  " + individualUserSubAccountType);
                                        Log.d(TAG, "holiday_type  " + holidayType);
                                        Log.d(TAG, "holiday_title  " + holidayTitle);
                                        Log.d(TAG, "holiday_description  " + holidayDescription);
                                        Log.d(TAG, "holiday_has_image  " + String.valueOf(holidayHasImage));
                                        Log.d(TAG, "holiday_image_link  " + holidayImageLink);
                                        Log.d(TAG, "holiday_from_date  " + holidayFromDate);
                                        Log.d(TAG, "holiday_to_date  " + holidayToDate);
                                        Log.d(TAG, "is_deleted  " + String.valueOf(isDeleted));
                                        Log.d(TAG, "is_regular  " + String.valueOf(isRegular));

                                        Log.d(TAG, "holiday_id  " + String.valueOf(holidayId));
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
                            } else {
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response HOLIDAY_CREATE_UPDATE_HOLIDAY " + response);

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
                                                    setSnackbar("Holiday has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create holiday. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create holiday. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }

                                        fabSend.setEnabled(true);
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create holiday. Please try again", "alert");
                                        progressDialog.dismiss();
                                        error.printStackTrace();
                                        fabSend.setEnabled(true);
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
                                        params.put("school_class_id", String.valueOf(schoolClassId));
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("individual_user_prime_id", String.valueOf(individualUserPrimeId));
                                        params.put("individual_user_account_id", String.valueOf(individualUserAccountId));
                                        params.put("individual_user_sub_account_type", individualUserSubAccountType);
                                        params.put("holiday_type", holidayType);
                                        params.put("holiday_title", holidayTitle);
                                        params.put("holiday_description", holidayDescription);
                                        params.put("holiday_has_image", String.valueOf(holidayHasImage));
                                        params.put("holiday_image_link", holidayImageLink);
                                        params.put("holiday_from_date", holidayFromDate);
                                        params.put("holiday_to_date", holidayToDate);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("is_regular", String.valueOf(isRegular));

                                        params.put("holiday_id", String.valueOf(holidayId));

                                        Log.d(TAG, "type  " + type);
                                        Log.d(TAG, "school_class_id  " + String.valueOf(schoolClassId));
                                        Log.d(TAG, "school_div_id  " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "individual_user_prime_id  " + String.valueOf(individualUserPrimeId));
                                        Log.d(TAG, "individual_user_account_id  " + String.valueOf(individualUserAccountId));
                                        Log.d(TAG, "individual_user_sub_account_type  " + individualUserSubAccountType);
                                        Log.d(TAG, "holiday_type  " + holidayType);
                                        Log.d(TAG, "holiday_title  " + holidayTitle);
                                        Log.d(TAG, "holiday_description  " + holidayDescription);
                                        Log.d(TAG, "holiday_has_image  " + String.valueOf(holidayHasImage));
                                        Log.d(TAG, "holiday_image_link  " + holidayImageLink);
                                        Log.d(TAG, "holiday_from_date  " + holidayFromDate);
                                        Log.d(TAG, "holiday_to_date  " + holidayToDate);
                                        Log.d(TAG, "is_deleted  " + String.valueOf(isDeleted));
                                        Log.d(TAG, "is_regular  " + String.valueOf(isRegular));

                                        Log.d(TAG, "holiday_id  " + String.valueOf(holidayId));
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

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a holiday";
        } else {
            /*Get individual division*/
            holidayId = getIntent().getIntExtra("holiday_id", 0);
            holidayTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + holidayTitle;
            if (holidayId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewHolidayActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching holiday details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + HOLIDAY_GET_INDIVIDUAL_HOLIDAY;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response HOLIDAY_GET_INDIVIDUAL_HOLIDAY " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get holiday details. Please try again", "info");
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

                            params.put("holiday_id", String.valueOf(holidayId));
                            Log.d(TAG, "holiday_id " + String.valueOf(holidayId));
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
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                /* Restart app maybe */
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                } else {
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response HOLIDAY_GET_INDIVIDUAL_HOLIDAY " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get holiday details. Please try again", "info");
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

                            params.put("holiday_id", String.valueOf(holidayId));
                            Log.d(TAG, "holiday_id " + String.valueOf(holidayId));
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
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                /* Restart app maybe */
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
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
                    fabEdit.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        fabEdit.setVisibility(VISIBLE);
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void holidayAdapterCode(int position) {
        this.position = position;
        switch (position) {
            case 0:
                /*All*/
                textViewHolidayForTag.setText("Holiday for - All");
                buttonSelectHolidayFor.setVisibility(GONE);
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                receiverSelected = true;
                holidayType = "all";
                break;
            case 1:
                /*School*/
                textViewHolidayForTag.setText("Holiday for - School (Students and teachers)");
                buttonSelectHolidayFor.setVisibility(GONE);
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                receiverSelected = true;
                holidayType = "school";
                break;
            case 2:
                /*Class*/
                textViewHolidayForTag.setText("Holiday for - Class");
                buttonSelectHolidayFor.setVisibility(VISIBLE);
                receiverSelected = false;
                holidayType = "class";
                break;
            case 3:
                /*Division*/
                textViewHolidayForTag.setText("Holiday for - Division");
                buttonSelectHolidayFor.setVisibility(VISIBLE);
                receiverSelected = false;
                holidayType = "division";
                break;
            case 4:
                /*Students*/
                textViewHolidayForTag.setText("Holiday for - Students");
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
                receiverSelected = true;
                holidayType = "students";
                break;
            case 5:
                /*Teachers*/
                textViewHolidayForTag.setText("Holiday for - Teachers");
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
                receiverSelected = true;
                holidayType = "teachers";
                break;
            case 6:
                /*Staff*/
                textViewHolidayForTag.setText("Holiday for - Staff");
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
                receiverSelected = true;
                holidayType = "staff";
                break;
            case 7:
                /*Individual*/
                textViewHolidayForTag.setText("Holiday for - An individual");
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(VISIBLE);
                receiverSelected = false;
                holidayType = "individual";
                break;
            default:
                /*All*/
                break;
        }
    }

    private void onResponseCall(Context context, String response) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualHolidayModel individualHolidayModel;

        if (!response.isEmpty()) {
            IndividualHolidayObjectModel individualHolidayObjectModel = mGson.fromJson(response, IndividualHolidayObjectModel.class);
            error = individualHolidayObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get holiday details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualHolidayModel = individualHolidayObjectModel.getIndividualHolidayModel();
                if (individualHolidayModel != null) {
                    /*Set model variables and call setView*/
                    holidayId = individualHolidayModel.getHolidayId();

                    schoolClassId = individualHolidayModel.getSchoolClassId();
                    schoolClassTitle = individualHolidayModel.getSchoolClassName();
                    schoolClassAbb = individualHolidayModel.getSchoolClassAbb();
                    schoolClassHasImage = individualHolidayModel.getSchoolClassHasImage();
                    schoolClassImageLink = individualHolidayModel.getSchoolClassImageLink();

                    schoolName = individualHolidayModel.getSchoolTitle();
                    schoolAbb = individualHolidayModel.getSchoolAbb();
                    schoolHasImage = individualHolidayModel.getSchoolHasImage();
                    schoolImageLink = individualHolidayModel.getSchoolImageLink();

                    schoolDivId = individualHolidayModel.getSchoolDivisionId();
                    divisionTitle = individualHolidayModel.getSchoolDivisionName();
                    divisionAbb = individualHolidayModel.getSchoolDivisionAbb();
                    divisionHasImage = individualHolidayModel.getSchoolDivisionHasImage();
                    divisionImageLink = individualHolidayModel.getSchoolDivisionImageLink();

                    individualUserPrimeId = individualHolidayModel.getIndividualUserPrimeId();
                    individualUserAccountId = individualHolidayModel.getIndividualUserAccountId();
                    individualUserSubAccountType = individualHolidayModel.getIndividualUserSubAccountType();
                    individualUserName = individualHolidayModel.getIndividualUserName();
                    individualUserHasImage = individualHolidayModel.getIndividualUserHasImage();
                    individualUserImageLink = individualHolidayModel.getIndividualUserImageLink();
                    individualUserAbb = individualHolidayModel.getIndividualUserAbb();

                    holidayTitle = individualHolidayModel.getHolidayTitle();
                    holidayDescription = individualHolidayModel.getHolidayDescription();
                    holidayHasImage = individualHolidayModel.getHolidayHasImage();
                    holidayImageLink = individualHolidayModel.getHolidayImageLink();
                    holidayType = individualHolidayModel.getHolidayType();
                    holidayDone = individualHolidayModel.getHolidayDone();
                    holidayFromDate = individualHolidayModel.getHolidayFromDate();
                    holidayToDate = individualHolidayModel.getHolidayToDate();
                    notificationSent = individualHolidayModel.getNotificationSent();
                    numberOfDays = individualHolidayModel.getNumberOfDays();

                    isDeleted = individualHolidayModel.getIsDeleted();
                    createdByName = individualHolidayModel.getCreatedByAdminName();
                    createdByHasImage = individualHolidayModel.getCreatedByAdminHasImage();
                    createdByUserImageLink = individualHolidayModel.getCreatedByAdminImageLink();
                    createdByAbb = individualHolidayModel.getCreatedByAdminAbb();
                    createdByUserSubAccountType = individualHolidayModel.getCreatedByUserSubAccountType();
                    createdByDate = individualHolidayModel.getDateCreated();
                    createdByDateTag = individualHolidayModel.getDateModified();
                    isRegular = individualHolidayModel.getIsRegular();

                    receiverSelected = true;

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get holiday details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get holiday details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewHolidayDate.setVisibility(VISIBLE);
            cardViewHolidayFor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            spinnerHolidayType.setSelection(position);

            switch (position) {
                case 0: {
                    holidayType = "all";
                    receiverSelected = false;
                }
                break;

                case 1: {
                    holidayType = "school";
                    receiverSelected = false;
                }
                break;

                case 2: {
                    holidayType = "class";
                    receiverSelected = false;
                }
                break;

                case 3: {
                    holidayType = "division";
                    receiverSelected = false;
                }
                break;

                case 4: {
                    holidayType = "students";
                    receiverSelected = false;
                }
                break;

                case 5: {
                    holidayType = "teachers";
                    receiverSelected = false;
                }
                break;

                case 6: {
                    holidayType = "staff";
                    receiverSelected = false;
                }
                break;

                case 7: {
                    holidayType = "individual";
                    receiverSelected = false;
                }
                break;
            }

        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewHolidayDate.setVisibility(VISIBLE);
            cardViewHolidayFor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                fabEdit.show();
            }else{
                fabEdit.hide();
            }
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxIsRegular.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutFromDate.setEnabled(true);
            textInputLayoutToDate.setEnabled(true);

            AnimationHelper.expand(buttonSelectHolidayFor);
            buttonSelectHolidayFor.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextFromDate.setEnabled(true);
            editTextToDate.setEnabled(true);

            imageViewImage.setClickable(true);

            spinnerHolidayType.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxIsRegular.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutFromDate.setEnabled(false);
            textInputLayoutToDate.setEnabled(false);

            AnimationHelper.expand(buttonSelectHolidayFor);
            buttonSelectHolidayFor.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextFromDate.setEnabled(false);
            editTextToDate.setEnabled(false);

            imageViewImage.setClickable(false);

            spinnerHolidayType.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if (activityTitle.length() > 30) {
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!holidayTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(holidayTitle);
        }

        if (!holidayDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(holidayDescription);
        }

        if (!holidayFromDate.equalsIgnoreCase("")) {
            editTextFromDate.setText(holidayFromDate);
        }

        if (!holidayToDate.equalsIgnoreCase("")) {
            editTextToDate.setText(holidayToDate);
        }

        if (holidayHasImage > 0) {
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        } else {
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }

        if(isRegular > 0){
            checkBoxIsRegular.setChecked(true);
        }else{
            checkBoxIsRegular.setChecked(false);
        }

        if (!holidayImageLink.equalsIgnoreCase("")) {
            if (holidayHasImage > 0) {
                if (holidayImageLink != null) {
                    if (holidayImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(holidayImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(imageViewImage);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(holidayImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(imageViewImage);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(imageViewImage.getContext()).clear(
                            imageViewImage.getRootView());
                    // remove the placeholder (optional); read comments below
                    imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }

        switch (holidayType) {
            case "all": {
                textViewHolidayForTag.setText("Holiday for - All");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
            }
            break;

            case "school": {
                textViewHolidayForTag.setText("Holiday for - School");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
            }
            break;

            case "teachers": {
                textViewHolidayForTag.setText("Holiday for - Teachers");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
            }
            break;

            case "students": {
                textViewHolidayForTag.setText("Holiday for - Students");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
            }
            break;

            case "staff": {
                textViewHolidayForTag.setText("Holiday for - Staff");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainHolidayFor);
                buttonSelectHolidayFor.setVisibility(GONE);
            }
            break;

            case "class": {
                textViewHolidayForTag.setText("Holiday for - Class");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));

                if (canEdit) {
                    buttonSelectHolidayFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectHolidayFor.setVisibility(GONE);
                }

                if(receiverSelected){
                    buttonSelectHolidayFor.setText("Change class");
                }else{
                    buttonSelectHolidayFor.setText("Select class");
                }

                if (receiverSelected) {
                    AnimationHelper.expand(linearLayoutMainHolidayFor);
                    if (schoolClassHasImage > 0) {
                        relativeLayoutOuterCircleImageViewHolidayFor.setVisibility(View.VISIBLE);
                        circleImageViewPicHolidayFor.setVisibility(View.VISIBLE);

                        relativeLayoutInnerTextViewHolidayFor.setVisibility(View.GONE);
                        textViewAbbHolidayFor.setVisibility(View.GONE);

                        if (schoolClassImageLink != null) {
                            if (schoolClassImageLink.endsWith("gif")) {
                                Glide.with(this)
                                        .load(schoolClassImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewPicHolidayFor);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(schoolClassImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewPicHolidayFor);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(circleImageViewPicHolidayFor.getContext()).clear(
                                    circleImageViewPicHolidayFor.getRootView());
                            // remove the placeholder (optional); read comments below
                            circleImageViewPicHolidayFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        circleImageViewPicHolidayFor.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        circleImageViewPicHolidayFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                    } else {
                        relativeLayoutOuterCircleImageViewHolidayFor.setVisibility(View.GONE);
                        circleImageViewPicHolidayFor.setVisibility(View.GONE);

                        relativeLayoutInnerTextViewHolidayFor.setVisibility(View.VISIBLE);
                        textViewAbbHolidayFor.setVisibility(View.VISIBLE);

                        textViewAbbHolidayFor.setText(schoolClassAbb);
                        textViewAbbHolidayFor.setTypeface(mTypefaceHeading);
                        textViewAbbHolidayFor.setTextColor(ContextCompat.getColor(textViewAbbHolidayFor.getContext(), R.color.ColorWhite));
                        relativeLayoutInnerTextViewHolidayFor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewHolidayFor.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        textViewAbbHolidayFor.setBackground(ContextCompat.getDrawable(textViewAbbHolidayFor.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }

                    textViewHolidayForTitle.setText(schoolClassTitle);
                    textViewHolidayForTitle.setTypeface(mTypefaceHeading);
                    textViewHolidayForTitle.setTextColor(ContextCompat.getColor(textViewHolidayForTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    AnimationHelper.collapse(linearLayoutMainHolidayFor);
                }
            }
            break;

            case "division": {
                textViewHolidayForTag.setText("Holiday for - Division");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));

                if(receiverSelected){
                    buttonSelectHolidayFor.setText("Change division");
                }else{
                    buttonSelectHolidayFor.setText("Select division");
                }

                if (canEdit) {
                    buttonSelectHolidayFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectHolidayFor.setVisibility(GONE);
                }

                if (receiverSelected) {
                    AnimationHelper.expand(linearLayoutMainHolidayFor);
                    if (divisionHasImage > 0) {
                        relativeLayoutOuterCircleImageViewHolidayFor.setVisibility(View.VISIBLE);
                        circleImageViewPicHolidayFor.setVisibility(View.VISIBLE);

                        relativeLayoutInnerTextViewHolidayFor.setVisibility(View.GONE);
                        textViewAbbHolidayFor.setVisibility(View.GONE);

                        if (divisionImageLink != null) {
                            if (divisionImageLink.endsWith("gif")) {
                                Glide.with(this)
                                        .load(divisionImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewPicHolidayFor);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(divisionImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewPicHolidayFor);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(circleImageViewPicHolidayFor.getContext()).clear(
                                    circleImageViewPicHolidayFor.getRootView());
                            // remove the placeholder (optional); read comments below
                            circleImageViewPicHolidayFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        circleImageViewPicHolidayFor.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        circleImageViewPicHolidayFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                    } else {
                        relativeLayoutOuterCircleImageViewHolidayFor.setVisibility(View.GONE);
                        circleImageViewPicHolidayFor.setVisibility(View.GONE);

                        relativeLayoutInnerTextViewHolidayFor.setVisibility(View.VISIBLE);
                        textViewAbbHolidayFor.setVisibility(View.VISIBLE);

                        textViewAbbHolidayFor.setText(divisionAbb);
                        textViewAbbHolidayFor.setTypeface(mTypefaceHeading);
                        textViewAbbHolidayFor.setTextColor(ContextCompat.getColor(textViewAbbHolidayFor.getContext(), R.color.ColorWhite));
                        relativeLayoutInnerTextViewHolidayFor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewHolidayFor.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        textViewAbbHolidayFor.setBackground(ContextCompat.getDrawable(textViewAbbHolidayFor.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }

                    textViewHolidayForTitle.setText(divisionTitle);
                    textViewHolidayForTitle.setTypeface(mTypefaceHeading);
                    textViewHolidayForTitle.setTextColor(ContextCompat.getColor(textViewHolidayForTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    AnimationHelper.collapse(linearLayoutMainHolidayFor);
                }
            }
            break;

            case "individual": {
                textViewHolidayForTag.setText("Holiday for - Individual");
                textViewHolidayForTag.setTypeface(mTypefaceSubHeading);
                textViewHolidayForTag.setTextColor(ContextCompat.getColor(textViewHolidayForTag.getContext(), ColorProvider.ColorSecondaryText()));

                if(receiverSelected){
                    buttonSelectHolidayFor.setText("Change individual");
                }else{
                    buttonSelectHolidayFor.setText("Select individual");
                }

                if (canEdit) {
                    buttonSelectHolidayFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectHolidayFor.setVisibility(GONE);
                }

                if (receiverSelected) {
                    AnimationHelper.expand(linearLayoutMainHolidayFor);
                    if (individualUserHasImage > 0) {
                        relativeLayoutOuterCircleImageViewHolidayFor.setVisibility(View.VISIBLE);
                        circleImageViewPicHolidayFor.setVisibility(View.VISIBLE);

                        relativeLayoutInnerTextViewHolidayFor.setVisibility(View.GONE);
                        textViewAbbHolidayFor.setVisibility(View.GONE);

                        if (individualUserImageLink != null) {
                            if (individualUserImageLink.endsWith("gif")) {
                                Glide.with(this)
                                        .load(individualUserImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewPicHolidayFor);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(individualUserImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewPicHolidayFor);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(circleImageViewPicHolidayFor.getContext()).clear(
                                    circleImageViewPicHolidayFor.getRootView());
                            // remove the placeholder (optional); read comments below
                            circleImageViewPicHolidayFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }
                        circleImageViewPicHolidayFor.setBorderColor(ContextCompat.getColor(this,
                                ColorProvider.ColorPrimary(individualUserSubAccountType)));
                        circleImageViewPicHolidayFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                    } else {
                        relativeLayoutOuterCircleImageViewHolidayFor.setVisibility(View.GONE);
                        circleImageViewPicHolidayFor.setVisibility(View.GONE);

                        relativeLayoutInnerTextViewHolidayFor.setVisibility(View.VISIBLE);
                        textViewAbbHolidayFor.setVisibility(View.VISIBLE);

                        textViewAbbHolidayFor.setText(individualUserAbb);
                        textViewAbbHolidayFor.setTypeface(mTypefaceHeading);
                        textViewAbbHolidayFor.setTextColor(ContextCompat.getColor(textViewAbbHolidayFor.getContext(), R.color.ColorWhite));
                        relativeLayoutInnerTextViewHolidayFor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewHolidayFor.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        textViewAbbHolidayFor.setBackground(ContextCompat.getDrawable(textViewAbbHolidayFor.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }

                    textViewHolidayForTitle.setText(individualUserName);
                    textViewHolidayForTitle.setTypeface(mTypefaceHeading);
                    textViewHolidayForTitle.setTextColor(ContextCompat.getColor(textViewHolidayForTitle.getContext(),
                            ColorProvider.ColorPrimary(individualUserSubAccountType)));
                } else {
                    AnimationHelper.collapse(linearLayoutMainHolidayFor);
                }
            }
            break;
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(createdByUserSubAccountType)));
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
                            ActivityCompat.requestPermissions(CreateEditViewHolidayActivity.this,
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
                    holidayImageLink = data.getStringExtra("file_path");

                    if (holidayImageLink != null) {
                        if (holidayImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(holidayImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(holidayImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        }
                    } else {
                        Glide.with(imageViewImage.getContext()).clear(
                                imageViewImage.getRootView());
                        imageViewImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }
                }
                break;

                case REQUEST_SELECT_CLASS: {
                    schoolClassImageLink = data.getStringExtra("select_image_link");
                    schoolClassHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id", 0);
                    schoolClassTitle = data.getStringExtra("select_title");
                    schoolClassAbb = data.getStringExtra("select_abb");
                    receiverSelected = true;
                    setSnackbar("Class selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_DIVISION: {
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id", 0);
                    divisionTitle = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    receiverSelected = true;
                    setSnackbar("Division selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_INDIVIDUAL: {
                    individualUserImageLink = data.getStringExtra("select_image_link");
                    individualUserHasImage = data.getIntExtra("select_has_image", 0);
                    individualUserAccountId = data.getIntExtra("select_id", 0);
                    individualUserName = data.getStringExtra("select_title");
                    individualUserSubAccountType = data.getStringExtra("select_description");
                    individualUserAbb = data.getStringExtra("select_abb");
                    receiverSelected = true;
                    setSnackbar("Individual selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_CLASS) {
                receiverSelected = false;
                setSnackbar("Failed to select class", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_DIVISION) {
                receiverSelected = false;
                setSnackbar("Failed to select division", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_INDIVIDUAL) {
                receiverSelected = false;
                setSnackbar("Failed to select individual", "alert");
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
        uCrop.start(CreateEditViewHolidayActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String holidayTitleForFileTemp = holidayTitle;
            String holidayTitleForFile = holidayTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("holiday");
            String fileName = "record_holiday_image_userId_" + String.valueOf(USER_ID) + "_" + holidayTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewHolidayActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewHolidayActivity");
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
