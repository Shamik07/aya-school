package in.thinktek.aayaa.ui.activity.createEditView.social.event;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_CREATE_UPDATE_ITINERARY_EVENT;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_NOTIFY_ITINERARY_EVENT;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;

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

public class CreateEditViewEventItineraryActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewEventItineraryActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,
            textViewCreatedByDate;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabNotify;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByUserName = "",createdByUserAbb = "",createdByUserSubAccountType = "",createdByDateCreated = "",
            createdByUserImageLink = "", eventAbb = "",eventTitle = "",
            eventImageLink = "",itineraryTitle = "",itineraryStartDate = "",itineraryStartTime = "",
            itineraryEndDate = "",itineraryEndTime = "",itineraryImageLink = "",itineraryFee = "",
            itineraryDescription = "",itineraryStartDateTime = "", itineraryEndDateTime = "";
    int createdByUserHasImage = 0,isAdmin = 0, eventId = 0, eventItineraryId = 0,hasFee = 0,
    eventHasImage = 0,itineraryHasImage = 0,itineraryHasFee = 0;
   

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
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

    CardView cardViewItineraryDateTime;
    TextView textViewItineraryDateTimeTitle;
    LinearLayout linearLayoutItineraryDateTime;
    TextInputLayout textInputLayoutItineraryStartDate;
    EditText editTextItineraryStartDate;
    TextInputLayout textInputLayoutItineraryStartTime;
    EditText editTextItineraryStartTime;
    TextInputLayout textInputLayoutItineraryEndDate;
    EditText editTextItineraryEndDate;
    TextInputLayout textInputLayoutItineraryEndTime;
    EditText editTextItineraryEndTime;

    CardView cardViewFee;
    LinearLayout linearLayoutFee;
    CheckBox checkBoxHasEntryFee;
    TextInputLayout textInputLayoutFee;
    EditText editTextFee;

    CardView cardViewEvent;
    TextView textViewEventTag;
    LinearLayout linearLayoutMainEvent;
    RelativeLayout relativeLayoutImageMainEvent;
    RelativeLayout relativeLayoutOuterCircleImageViewEvent;
    CircleImageView circleImageViewPicEvent;
    RelativeLayout relativeLayoutInnerTextViewEvent;
    TextView textViewAbbEvent;
    TextView textViewEventTitle;

    int startYear,startMonth,startDay, hour, minute;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    private AlertDialog mAlertDialog;
    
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
        
        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        setContentView(R.layout.activity_create_edit_view_event_itinerary);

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

        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewItineraryDateTime = findViewById(R.id.card_view_date_time);
        textViewItineraryDateTimeTitle = findViewById(R.id.text_view_date_time_title);
        linearLayoutItineraryDateTime = findViewById(R.id.linear_layout_main_date_time);
        textInputLayoutItineraryStartDate = findViewById(R.id.text_input_layout_start_date);
        editTextItineraryStartDate = findViewById(R.id.edit_text_start_date);
        textInputLayoutItineraryStartTime = findViewById(R.id.text_input_layout_start_time);
        editTextItineraryStartTime = findViewById(R.id.edit_text_start_time);
        textInputLayoutItineraryEndDate = findViewById(R.id.text_input_layout_end_date);
        editTextItineraryEndDate = findViewById(R.id.edit_text_end_date);
        textInputLayoutItineraryEndTime = findViewById(R.id.text_input_layout_end_time);
        editTextItineraryEndTime = findViewById(R.id.edit_text_end_time);

        cardViewFee = findViewById(R.id.card_view_fee);
        linearLayoutFee = findViewById(R.id.linear_layout_fee);
        checkBoxHasEntryFee = findViewById(R.id.check_box_has_entry_fee);
        textInputLayoutFee = findViewById(R.id.text_input_layout_fee);
        editTextFee = findViewById(R.id.edit_text_fee);

        cardViewEvent = findViewById(R.id.card_view_event);
        textViewEventTag = findViewById(R.id.text_view_event_tag);
        linearLayoutMainEvent = findViewById(R.id.linear_layout_main_event);
        relativeLayoutImageMainEvent = findViewById(R.id.relative_layout_image_main_event);
        relativeLayoutOuterCircleImageViewEvent = findViewById(R.id.relative_layout_outer_circle_image_view_event);
        circleImageViewPicEvent = findViewById(R.id.circle_image_view_pic_event);
        relativeLayoutInnerTextViewEvent = findViewById(R.id.relative_layout_inner_text_view_event);
        textViewAbbEvent = findViewById(R.id.text_view_abb_event);
        textViewEventTitle = findViewById(R.id.text_view_event_title);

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

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabNotify = findViewById(R.id.fab_notify);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        eventId = getIntent().getIntExtra("event_id",0);
        eventHasImage = getIntent().getIntExtra("event_has_image",0);
        eventAbb = getIntent().getStringExtra("event_abb");
        eventTitle = getIntent().getStringExtra("event_title");
        eventImageLink = getIntent().getStringExtra("event_image_link");

        isAdmin = getIntent().getIntExtra("is_admin",0);

        if(type.equalsIgnoreCase("create")){
            /*Do nothing*/
        }else{
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

            eventItineraryId = getIntent().getIntExtra("event_itinerary_id",0);
            isDeleted = getIntent().getIntExtra("is_deleted",0);
            itineraryTitle = getIntent().getStringExtra("itinerary_title");
            itineraryDescription = getIntent().getStringExtra("itinerary_description");

            itineraryStartDate = getIntent().getStringExtra("start_date");
            itineraryStartTime = getIntent().getStringExtra("start_time");
            itineraryEndDate = getIntent().getStringExtra("end_date");
            itineraryEndTime = getIntent().getStringExtra("end_time");

            itineraryHasImage = getIntent().getIntExtra("itinerary_has_image",0);
            itineraryImageLink = getIntent().getStringExtra("itinerary_image_link");

            itineraryHasFee = getIntent().getIntExtra("itinerary_has_fee",0);
            itineraryFee = getIntent().getStringExtra("itinerary_fee");

            createdByUserName = getIntent().getStringExtra("created_by_user_name");
            createdByUserAbb = getIntent().getStringExtra("created_by_user_abb");
            createdByUserHasImage = getIntent().getIntExtra("created_by_user_has_image", 0);
            createdByUserImageLink = getIntent().getStringExtra("created_by_user_image_link");
            createdByUserSubAccountType = getIntent().getStringExtra("created_by_user_sub_account_type");
            createdByDateCreated = getIntent().getStringExtra("created_by_date_created");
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
        if (itineraryHasImage == 0) {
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
                    itineraryHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    itineraryHasImage = 0;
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
            editTextTitle.setHint("Itinerary title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Itinerary title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Itinerary description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Itinerary description");
        }


        cardViewItineraryDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewItineraryDateTimeTitle.setText("Itinerary date and time -");
        textViewItineraryDateTimeTitle.setTypeface(mTypefaceHeading);
        textViewItineraryDateTimeTitle.setTextColor(ContextCompat.getColor(textViewItineraryDateTimeTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutItineraryStartDate.setCounterMaxLength(20);
        textInputLayoutItineraryStartDate.setCounterEnabled(true);
        textInputLayoutItineraryStartDate.setErrorEnabled(true);
        textInputLayoutItineraryStartDate.setTypeface(mTypefaceHeading);

        editTextItineraryStartDate.setTypeface(mTypefaceSubHeading);
        editTextItineraryStartDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutItineraryStartDate.setHint("");
            editTextItineraryStartDate.setHint("From -");
            editTextItineraryStartDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextItineraryStartDate.setHint("");
            textInputLayoutItineraryStartDate.setHint("From -");
        }

        editTextItineraryStartDate.setOnClickListener(new View.OnClickListener() {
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

                                editTextItineraryStartDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                itineraryStartDate = editTextItineraryStartDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutItineraryStartTime.setCounterEnabled(true);
        textInputLayoutItineraryStartTime.setErrorEnabled(true);
        textInputLayoutItineraryStartTime.setCounterMaxLength(20);
        textInputLayoutItineraryStartTime.setTypeface(mTypefaceHeading);

        editTextItineraryStartTime.setTypeface(mTypefaceSubHeading);
        editTextItineraryStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutItineraryStartTime.setHint("");
            editTextItineraryStartTime.setHint("Start time -");
            editTextItineraryStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextItineraryStartTime.setHint("");
            textInputLayoutItineraryStartTime.setHint("Start time -");
        }

        editTextItineraryStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                hour = c.get(Calendar.HOUR_OF_DAY);
                minute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextItineraryStartTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextItineraryStartTime.setText(hourOfDay + ":" + minute + "");
                                }
                                itineraryStartTime = editTextItineraryStartTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });
        
        textInputLayoutItineraryEndTime.setCounterEnabled(true);
        textInputLayoutItineraryEndTime.setErrorEnabled(true);
        textInputLayoutItineraryEndTime.setCounterMaxLength(20);
        textInputLayoutItineraryEndTime.setTypeface(mTypefaceHeading);

        editTextItineraryEndTime.setTypeface(mTypefaceSubHeading);
        editTextItineraryEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutItineraryEndTime.setHint("");
            editTextItineraryEndTime.setHint("End time -");
            editTextItineraryEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextItineraryEndTime.setHint("");
            textInputLayoutItineraryEndTime.setHint("End time -");
        }

        editTextItineraryEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                hour = c.get(Calendar.HOUR_OF_DAY);
                minute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextItineraryEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextItineraryEndTime.setText(hourOfDay + ":" + minute + "");
                                }
                                itineraryEndTime = editTextItineraryEndTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });


        cardViewFee.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (hasFee == 0) {
            AnimationHelper.collapse(textInputLayoutFee);
            checkBoxHasEntryFee.setChecked(false);
        } else {
            AnimationHelper.expand(textInputLayoutFee);
            checkBoxHasEntryFee.setChecked(true);
        }

        checkBoxHasEntryFee.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasEntryFee.setTypeface(mTypefaceSubHeading);
        checkBoxHasEntryFee.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(textInputLayoutFee);
                    hasFee = 1;
                } else {
                    AnimationHelper.collapse(textInputLayoutFee);
                    hasFee = 0;
                }
            }
        });

        textInputLayoutFee.setCounterEnabled(true);
        textInputLayoutFee.setErrorEnabled(true);
        textInputLayoutFee.setCounterMaxLength(6);
        textInputLayoutFee.setTypeface(mTypefaceHeading);

        editTextFee.setTypeface(mTypefaceSubHeading);
        editTextFee.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFee.setHint("");
            editTextFee.setHint("Fee");
            editTextFee.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFee.setHint("");
            textInputLayoutFee.setHint("Fee");
        }


        cardViewEvent.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewEventTitle.setTypeface(mTypefaceHeading);
        textViewEventTitle.setTextColor(ContextCompat.getColor(textViewEventTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewEventTag.setTypeface(mTypefaceSubHeading);
        textViewEventTag.setTextColor(ContextCompat.getColor(textViewEventTag.getContext(),
                ColorProvider.ColorSecondaryText()));


        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);
        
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

        fabNotify.setImageResource(R.drawable.ic_notifications_white_24dp);
        fabNotify.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.ColorEnquiryAdmission)));
        fabNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                builder.setTitle("Itinerary notification");
                builder.setMessage("Notification will be sent to all people who have rsvped informing them about the itinerary once you do this."+
                        "Do you want to notify ?");
                builder.setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                            }
                        });
                builder.setPositiveButton("YES",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                                fabNotify.setEnabled(false);
                                final ProgressDialog progressDialog;
                                progressDialog = new ProgressDialog(CreateEditViewEventItineraryActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Itinerary notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + EVENTS_NOTIFY_ITINERARY_EVENT;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EVENTS_NOTIFY_ITINERARY_EVENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
                                            String errorMessage;
                                            fabNotify.setEnabled(true);
                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("Notifications sent !", "confirm");
                                                    progressDialog.dismiss();
                                                }
                                            } else {
                                                setSnackbar("Unable to send notifications. Please try again", "alert");
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabNotify.setEnabled(true);
                                            setSnackbar("Unable to send notifications. Please try again", "alert");
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                            Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                            params.put("event_itinerary_id", String.valueOf(eventItineraryId));
                                            Log.d(TAG, "event_itinerary_id " + String.valueOf(eventItineraryId));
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

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                }else{
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EVENTS_NOTIFY_ITINERARY_EVENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
                                            String errorMessage;
                                            fabNotify.setEnabled(true);
                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("Notifications sent !", "confirm");
                                                    progressDialog.dismiss();
                                                }
                                            } else {
                                                setSnackbar("Unable to send notifications. Please try again", "alert");
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabNotify.setEnabled(true);
                                            setSnackbar("Unable to send notifications. Please try again", "alert");
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                            Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                            params.put("event_itinerary_id", String.valueOf(eventItineraryId));
                                            Log.d(TAG, "event_itinerary_id " + String.valueOf(eventItineraryId));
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

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                }
                            }
                        });
                builder.show();
            }
        });
        

        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Itinerary title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Itinerary title cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Itinerary description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Itinerary description cannot be blank", "alert");
                    } else if (editTextItineraryStartDate.getText().length() > 20) {
                        setSnackbar("Itinerary start date cannot be more than 20 characters", "alert");
                    } else if (editTextItineraryStartDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Itinerary start date cannot be blank", "alert");
                    } else if (editTextItineraryStartTime.getText().length() > 20) {
                        setSnackbar("Itinerary start time cannot be more than 20 characters", "alert");
                    } else if (editTextItineraryStartTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Itinerary start time cannot be blank", "alert");
                    } else if (editTextItineraryEndDate.getText().length() > 20) {
                        setSnackbar("Itinerary end date cannot be more than 20 characters", "alert");
                    } else if (editTextItineraryEndDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Itinerary end date cannot be blank", "alert");
                    } else if (editTextItineraryEndTime.getText().length() > 20) {
                        setSnackbar("Itinerary end time cannot be more than 20 characters", "alert");
                    } else if (editTextItineraryEndTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Itinerary end time cannot be blank", "alert");
                    }else if (checkBoxHasImage.isChecked() && itineraryImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please select an image for the itinerary", "alert");
                    }else if (checkBoxHasEntryFee.isChecked() && itineraryFee.equalsIgnoreCase("")){
                        setSnackbar("Fee cannot be blank", "alert");
                    } else if (checkBoxHasEntryFee.isChecked() && editTextFee.getText().length() > 6) {
                        setSnackbar("Itinerary fee cannot be more than 20 characters", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewEventItineraryActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new itinerary");
                            } else {
                                progressDialog.setTitle("Updating itinerary");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            itineraryTitle = editTextTitle.getText().toString();
                            itineraryFee = editTextFee.getText().toString();
                            itineraryDescription = editTextDescription.getText().toString();

                            itineraryStartDate = editTextItineraryStartDate.getText().toString();
                            itineraryStartTime = editTextItineraryStartTime.getText().toString();

                            itineraryEndDate = editTextItineraryEndDate.getText().toString();
                            itineraryEndTime = editTextItineraryEndTime.getText().toString();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxHasEntryFee.isChecked()) {
                                hasFee = 1;
                            } else {
                                hasFee = 0;
                            }

                            if (checkBoxHasImage.isChecked()) {
                                itineraryHasImage = 1;
                            } else {
                                itineraryHasImage = 0;
                            }

                            itineraryStartDateTime = itineraryStartDate+" "+itineraryStartTime;
                            itineraryEndDateTime = itineraryEndDate+" "+itineraryEndTime;

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EVENTS_CREATE_UPDATE_ITINERARY_EVENT;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EVENTS_CREATE_UPDATE_ITINERARY_EVENT " + response);
                                        fabSend.setEnabled(true);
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
                                                    setSnackbar("Itinerary has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create itinerary. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create itinerary. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create itinerary. Please try again", "alert");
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
                                        params.put("event_id", String.valueOf(eventId));
                                        params.put("title", itineraryTitle);
                                        params.put("description", itineraryDescription);
                                        params.put("entry_fee", itineraryFee);
                                        params.put("start_date", itineraryStartDateTime);
                                        params.put("expiry_date", itineraryEndDateTime);
                                        params.put("has_entry_fee", String.valueOf(hasFee));
                                        params.put("has_image_link", String.valueOf(itineraryHasImage));
                                        params.put("image_link", itineraryImageLink);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("event_itinerary_id", String.valueOf(eventItineraryId));

                                        Log.d(TAG,"type " + type);
                                        Log.d(TAG,"event_id " + String.valueOf(eventId));
                                        Log.d(TAG,"title " + itineraryTitle);
                                        Log.d(TAG,"description " + itineraryDescription);
                                        Log.d(TAG,"entry_fee " + itineraryFee);
                                        Log.d(TAG,"start_date " + itineraryStartDateTime);
                                        Log.d(TAG,"expiry_date " + itineraryEndDateTime);
                                        Log.d(TAG,"has_entry_fee " + String.valueOf(hasFee));
                                        Log.d(TAG,"has_image_link " + String.valueOf(itineraryHasImage));
                                        Log.d(TAG,"image_link " + itineraryImageLink);

                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG,"event_itinerary_id " + String.valueOf(eventItineraryId));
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
                                        Log.d(TAG, "Response EVENTS_CREATE_UPDATE_ITINERARY_EVENT " + response);
                                        fabSend.setEnabled(true);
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
                                                    setSnackbar("Itinerary has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create itinerary. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create itinerary. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create itinerary. Please try again", "alert");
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
                                        params.put("event_id", String.valueOf(eventId));
                                        params.put("title", itineraryTitle);
                                        params.put("description", itineraryDescription);
                                        params.put("entry_fee", itineraryFee);
                                        params.put("start_date", itineraryStartDateTime);
                                        params.put("expiry_date", itineraryEndDateTime);
                                        params.put("has_entry_fee", String.valueOf(hasFee));
                                        params.put("has_image_link", String.valueOf(itineraryHasImage));
                                        params.put("image_link", itineraryImageLink);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("event_itinerary_id", String.valueOf(eventItineraryId));

                                        Log.d(TAG,"type " + type);
                                        Log.d(TAG,"event_id " + String.valueOf(eventId));
                                        Log.d(TAG,"title " + itineraryTitle);
                                        Log.d(TAG,"description " + itineraryDescription);
                                        Log.d(TAG,"entry_fee " + itineraryFee);
                                        Log.d(TAG,"start_date " + itineraryStartDateTime);
                                        Log.d(TAG,"expiry_date " + itineraryEndDateTime);
                                        Log.d(TAG,"has_entry_fee " + String.valueOf(hasFee));
                                        Log.d(TAG,"has_image_link " + String.valueOf(itineraryHasImage));
                                        Log.d(TAG,"image_link " + itineraryImageLink);

                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG,"event_itinerary_id " + String.valueOf(eventItineraryId));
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
        

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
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
                    Log.d(TAG, "keyboard is open");
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    Log.d(TAG, "keyboard is closed");
                    if(type.equalsIgnoreCase("create")){
                        fabEdit.setVisibility(GONE);
                        fabNotify.setVisibility(GONE);
                    }else{
                        if(isAdmin > 0){
                            fabEdit.setVisibility(VISIBLE);
                            fabNotify.setVisibility(VISIBLE);
                        }else{
                            fabEdit.setVisibility(GONE);
                            fabNotify.setVisibility(GONE);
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
                    itineraryImageLink = data.getStringExtra("file_path");
                    if (itineraryImageLink != null) {
                        if (itineraryImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(itineraryImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(itineraryImageLink)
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
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else if (resultCode == UCrop.RESULT_ERROR) {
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
                            ActivityCompat.requestPermissions(CreateEditViewEventItineraryActivity.this,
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
        uCrop.start(CreateEditViewEventItineraryActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String eventTitleForFileTemp = "event_"+String.valueOf(eventId)+"_"+editTextTitle.getText().toString();
            String eventTitleForFile = eventTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("event");
            String fileName = "record_event_image_userId_" + String.valueOf(USER_ID) + "_" + eventTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewEventItineraryActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewEventItineraryActivity");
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewItineraryDateTime.setVisibility(VISIBLE);
            cardViewFee.setVisibility(VISIBLE);
            cardViewEvent.setVisibility(VISIBLE);
            
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewItineraryDateTime.setVisibility(VISIBLE);
            cardViewFee.setVisibility(VISIBLE);
            cardViewEvent.setVisibility(VISIBLE);
            
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            if(isAdmin > 0){
                fabEdit.setVisibility(VISIBLE);
                fabNotify.setVisibility(VISIBLE);
            }else{
                fabEdit.setVisibility(GONE);
                fabNotify.setVisibility(VISIBLE);
            }
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasEntryFee.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutFee.setEnabled(true);
            textInputLayoutItineraryStartDate.setEnabled(true);
            textInputLayoutItineraryStartTime.setEnabled(true);
            textInputLayoutItineraryEndDate.setEnabled(true);
            textInputLayoutItineraryEndTime.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextFee.setEnabled(true);
            editTextItineraryStartDate.setEnabled(true);
            editTextItineraryStartTime.setEnabled(true);
            editTextItineraryEndDate.setEnabled(true);
            editTextItineraryEndTime.setEnabled(true);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));

            imageViewImage.setEnabled(true);
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasEntryFee.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutFee.setEnabled(false);
            textInputLayoutItineraryStartDate.setEnabled(false);
            textInputLayoutItineraryStartTime.setEnabled(false);
            textInputLayoutItineraryEndDate.setEnabled(false);
            textInputLayoutItineraryEndTime.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextFee.setEnabled(false);
            editTextItineraryStartDate.setEnabled(false);
            editTextItineraryStartTime.setEnabled(false);
            editTextItineraryEndDate.setEnabled(false);
            editTextItineraryEndTime.setEnabled(false);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));

            imageViewImage.setEnabled(false);
        }

        textViewActivityTitle.setText(activityTitle);

        if (!itineraryTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(itineraryTitle);
        }

        if (!itineraryDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(itineraryDescription);
        }

        if (!itineraryStartDate.equalsIgnoreCase("")) {
            editTextItineraryStartDate.setText(itineraryStartDate);
        }

        if (!itineraryStartTime.equalsIgnoreCase("")) {
            editTextItineraryStartTime.setText(itineraryStartTime);
        }

        if (!itineraryEndDate.equalsIgnoreCase("")) {
            editTextItineraryEndDate.setText(itineraryEndDate);
        }

        if (!itineraryEndTime.equalsIgnoreCase("")) {
            editTextItineraryEndTime.setText(itineraryEndTime);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(hasFee > 0){
            checkBoxHasEntryFee.setChecked(true);
        }else{
            checkBoxHasEntryFee.setChecked(false);
        }

        if(itineraryHasImage > 0){
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        }else{
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }
        
        /*Image Code*/
        if (itineraryHasImage > 0) {
            if (itineraryImageLink != null) {
                if (itineraryImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(itineraryImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(itineraryImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewImage.getContext()).clear(
                        imageViewImage.getRootView());
            }
        } else {
            imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }
        
        if(createdByUserHasImage > 0){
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

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByUserAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewCreatedByName.setText(createdByUserName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(createdByDateCreated);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));

        
        if(eventHasImage > 0){
            relativeLayoutOuterCircleImageViewEvent.setVisibility(View.VISIBLE);
            circleImageViewPicEvent.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewEvent.setVisibility(View.GONE);
            textViewAbbEvent.setVisibility(View.GONE);

            if (eventImageLink != null) {
                if (eventImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(eventImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicEvent);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(eventImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicEvent);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicEvent.getContext()).clear(
                        circleImageViewPicEvent.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicEvent.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicEvent.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicEvent.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewEvent.setVisibility(View.GONE);
            circleImageViewPicEvent.setVisibility(View.GONE);

            relativeLayoutInnerTextViewEvent.setVisibility(View.VISIBLE);
            textViewAbbEvent.setVisibility(View.VISIBLE);

            textViewAbbEvent.setText(eventAbb);
            textViewAbbEvent.setTypeface(mTypefaceHeading);
            textViewAbbEvent.setTextColor(ContextCompat.getColor(textViewAbbEvent.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewEvent.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewEvent.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbEvent.setBackground(ContextCompat.getDrawable(textViewAbbEvent.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewEventTitle.setText(eventTitle);
        textViewEventTitle.setTypeface(mTypefaceHeading);
        textViewEventTitle.setTextColor(ContextCompat.getColor(textViewEventTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewEventTag.setText("Event - ");
        textViewEventTag.setTypeface(mTypefaceSubHeading);
        textViewEventTag.setTextColor(ContextCompat.getColor(textViewEventTag.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
