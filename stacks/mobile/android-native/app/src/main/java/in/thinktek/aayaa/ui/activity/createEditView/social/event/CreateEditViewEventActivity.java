package in.thinktek.aayaa.ui.activity.createEditView.social.event;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_CREATE_UPDATE_EVENT;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_DELETE_EVENT;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_INDIVIDUAL_EVENT_DETAILS;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_NOTIFY_EVENT;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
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
import android.widget.Button;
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
import in.thinktek.aayaa.model.individual.manageSocial.IndividualEventModel;
import in.thinktek.aayaa.model.individual.manageSocial.IndividualEventObjectModel;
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

public class CreateEditViewEventActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewEventActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabNotify, fabItinerariesList;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = false,
            clubSelected = false;
    private static final int REQUEST_SELECT_CLUB = 467;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",
            eventTitle = "",eventAbb = "",eventImageLink = "",
            eventDescription = "",eventShortDescription = "",eventLocation = "",
            eventStartDate = "",eventEndDate = "",entryFee = "",
            clubName = "",clubAbb = "",clubImageLink = "",schoolTitle = "",
            schoolAbb = "",schoolImageLink = "",eventAttendeesCount = "",
            eventType = "";
    int createdByHasImage = 0,eventHasImage = 0,isPublic = 0,
            hasEntryFee = 0,isExpired = 0,isLive = 0,eventHasItinerary = 0,
            hasItinerary = 0,oneHourNotificationSent = 0,
            oneDayNotificationSent = 0,eventStartNotificationSent = 0,eventEndNotificationSent = 0,
            clubHasImage = 0,schoolHasImage = 0,eventId = 0,clubId = 0,isClubEvent = 0,isAdmin = 0;
    private int mHour, mMinute, mYear, mMonth, mDay;
    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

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
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutLocation;
    EditText editTextLocation;
    TextInputLayout textInputLayoutShortDescription;
    EditText editTextShortDescription;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewEventDate;
    TextView textViewSendDateTimeTitle;
    LinearLayout linearLayoutSendDate;
    TextInputLayout textInputLayoutFromDate;
    EditText editTextFromDate;
    TextInputLayout textInputLayoutToDate;
    EditText editTextToDate;

    CardView cardViewEventDetails;
    TextView textViewEventDetails;
    LinearLayout linearLayoutEventDetail;
    CheckBox checkBoxHasItinerary;
    CheckBox checkBoxIsPublic;
    CheckBox checkBoxHasEntryFee;
    LinearLayout linearLayoutEntryFee;
    TextInputLayout textInputLayoutEntryFee;
    EditText editTextEntryFee;

    CardView cardViewClub;
    CheckBox checkBoxIsClub;
    LinearLayout linearLayoutMainIsClub;
    TextView textViewClubTag;
    LinearLayout linearLayoutMainClub;
    RelativeLayout relativeLayoutImageMainClub;
    RelativeLayout relativeLayoutOuterCircleImageViewClub;
    CircleImageView circleImageViewPicClub;
    RelativeLayout relativeLayoutInnerTextViewClub;
    TextView textViewAbbClub;
    TextView textViewClubTitle;
    Button buttonSelectClub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                setTheme(R.style.MaleStudentTheme);
            }break;

            case "FemaleStudent":
            case "FemaleStudentSr": {
                setTheme(R.style.FemaleStudentTheme);
            }break;

            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                setTheme(R.style.TeacherTheme);
            }break;

            case "GuardianTypeA":
            case "GuardianTypeB": {
                setTheme(R.style.GuardianTheme);
            }break;

            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                setTheme(R.style.StaffTheme);
            }break;

            case "Principal": {
                setTheme(R.style.PrincipalTheme);
            }break;

            case "ExStudentMale": {
                setTheme(R.style.ExStudentMaleTheme);
            }break;

            case "ExStudentFemale": {
                setTheme(R.style.ExStudentFemaleTheme);
            }break;

            case "SchoolAdmin": {
                setTheme(R.style.SchoolAdmin);
            }break;

            case "Guest": {
                setTheme(R.style.GuestTheme);
            }break;

            case "Main": {
                setTheme(R.style.MainTheme);
            }break;

            case "Trustee": {
                setTheme(R.style.Trustee);
            }break;

            case "Restart": {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
            }break;

            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
            }break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_view_event);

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
        imageViewImage = findViewById(R.id.image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutLocation = findViewById(R.id.text_input_layout_location);
        editTextLocation = findViewById(R.id.edit_text_location);
        textInputLayoutShortDescription = findViewById(R.id.text_input_layout_short_description);
        editTextShortDescription = findViewById(R.id.edit_text_short_description);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewEventDate = findViewById(R.id.card_view_event_date);
        textViewSendDateTimeTitle = findViewById(R.id.text_view_send_date_time_title);
        linearLayoutSendDate = findViewById(R.id.linear_layout_send_date);
        textInputLayoutFromDate = findViewById(R.id.text_input_layout_from_date);
        editTextFromDate = findViewById(R.id.edit_text_from_date);
        textInputLayoutToDate = findViewById(R.id.text_input_layout_to_date);
        editTextToDate = findViewById(R.id.edit_text_to_date);

        cardViewEventDetails = findViewById(R.id.card_view_event_details);
        textViewEventDetails = findViewById(R.id.text_view_event_details);
        linearLayoutEventDetail = findViewById(R.id.linear_layout_event_details);
        checkBoxHasItinerary = findViewById(R.id.check_box_has_itinerary);
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);
        checkBoxHasEntryFee = findViewById(R.id.check_box_has_entry_fee);
        linearLayoutEntryFee = findViewById(R.id.linear_layout_entry_fee);
        textInputLayoutEntryFee = findViewById(R.id.text_input_layout_entry_fee);
        editTextEntryFee = findViewById(R.id.edit_text_entry_fee);

        cardViewClub = findViewById(R.id.card_view_club);
        checkBoxIsClub = findViewById(R.id.check_box_is_club);
        linearLayoutMainIsClub = findViewById(R.id.linear_layout_main_is_club);
        textViewClubTag = findViewById(R.id.text_view_club_tag);
        linearLayoutMainClub = findViewById(R.id.linear_layout_main_club);
        relativeLayoutImageMainClub = findViewById(R.id.relative_layout_image_main_club);
        relativeLayoutOuterCircleImageViewClub = findViewById(R.id.relative_layout_outer_circle_image_view_club);
        circleImageViewPicClub = findViewById(R.id.circle_image_view_pic_club);
        relativeLayoutInnerTextViewClub = findViewById(R.id.relative_layout_inner_text_view_club);
        textViewAbbClub = findViewById(R.id.text_view_abb_club);
        textViewClubTitle = findViewById(R.id.text_view_club_title);
        buttonSelectClub = findViewById(R.id.button_select_club);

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
        fabNotify = findViewById(R.id.fab_notify);
        fabItinerariesList = findViewById(R.id.fab_itinerary);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        isAdmin = getIntent().getIntExtra("is_admin",0);
        isClubEvent = getIntent().getIntExtra("is_club_event",0);
        clubId = getIntent().getIntExtra("club_id",0);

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
        if (eventHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setText("Event has image");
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
            editTextTitle.setHint("Event title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Event title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Event abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Event abbreviation");
        }

        textInputLayoutLocation.setCounterEnabled(true);
        textInputLayoutLocation.setErrorEnabled(true);
        textInputLayoutLocation.setCounterMaxLength(150);
        textInputLayoutLocation.setTypeface(mTypefaceHeading);

        editTextLocation.setTypeface(mTypefaceSubHeading);
        editTextLocation.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocation.setHint("");
            editTextLocation.setHint("Event location");
            editTextLocation.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocation.setHint("");
            textInputLayoutLocation.setHint("Event location");
        }

        textInputLayoutShortDescription.setCounterEnabled(true);
        textInputLayoutShortDescription.setErrorEnabled(true);
        textInputLayoutShortDescription.setCounterMaxLength(250);
        textInputLayoutShortDescription.setTypeface(mTypefaceHeading);

        editTextShortDescription.setTypeface(mTypefaceSubHeading);
        editTextShortDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutShortDescription.setHint("");
            editTextShortDescription.setHint("Event short description");
            editTextShortDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextShortDescription.setHint("");
            textInputLayoutShortDescription.setHint("Event short description");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(2000);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Event description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Event description");
        }


        cardViewEventDate.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSendDateTimeTitle.setText("Event timings -");
        textViewSendDateTimeTitle.setTypeface(mTypefaceHeading);
        textViewSendDateTimeTitle.setTextColor(ContextCompat.getColor(textViewSendDateTimeTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutFromDate.setCounterEnabled(true);
        textInputLayoutFromDate.setErrorEnabled(true);
        textInputLayoutFromDate.setCounterMaxLength(100);
        textInputLayoutFromDate.setTypeface(mTypefaceHeading);

        editTextFromDate.setTypeface(mTypefaceSubHeading);
        editTextFromDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFromDate.setHint("");
            editTextFromDate.setHint("From date");
            editTextFromDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFromDate.setHint("");
            textInputLayoutFromDate.setHint("From date");
        }

        editTextFromDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " dayOfMonth " + dayOfMonth);
                                Log.d(TAG, " monthOfYear + 1 " + monthOfYear + 1);
                                Log.d(TAG, " year" + year);
                                eventStartDate = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;

                                // Launch Time Picker Dialog
                                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                                        new TimePickerDialog.OnTimeSetListener() {

                                            @Override
                                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                                  int minute) {
                                                if (minute == 0) {
                                                    editTextFromDate.setText(eventStartDate+" "+hourOfDay + ":" + "00" + "");
                                                } else {
                                                    editTextFromDate.setText(eventStartDate+" "+hourOfDay + ":" + minute + "");
                                                }
                                            }
                                        }, mHour, mMinute, true);
                                timePickerDialog.show();

                            }
                        }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutToDate.setCounterEnabled(true);
        textInputLayoutToDate.setErrorEnabled(true);
        textInputLayoutToDate.setCounterMaxLength(100);
        textInputLayoutToDate.setTypeface(mTypefaceHeading);

        editTextToDate.setTypeface(mTypefaceSubHeading);
        editTextToDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutToDate.setHint("");
            editTextToDate.setHint("To date");
            editTextToDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextToDate.setHint("");
            textInputLayoutToDate.setHint("To date");
        }

        editTextToDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                mYear = c.get(Calendar.YEAR);
                mMonth = c.get(Calendar.MONTH);
                mDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " dayOfMonth " + dayOfMonth);
                                Log.d(TAG, " monthOfYear + 1 " + monthOfYear + 1);
                                Log.d(TAG, " year" + year);
                                eventEndDate = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;

                                // Launch Time Picker Dialog
                                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                                        new TimePickerDialog.OnTimeSetListener() {

                                            @Override
                                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                                  int minute) {
                                                if (minute == 0) {
                                                    editTextToDate.setText(eventEndDate+" "+hourOfDay + ":" + "00" + "");
                                                } else {
                                                    editTextToDate.setText(eventEndDate+" "+hourOfDay + ":" + minute + "");
                                                }
                                            }
                                        }, mHour, mMinute, true);
                                timePickerDialog.show();

                            }
                        }, mYear, mMonth, mDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });


        cardViewEventDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewEventDetails.setText("Event details -");
        textViewEventDetails.setTypeface(mTypefaceHeading);
        textViewEventDetails.setTextColor(ContextCompat.getColor(textViewEventDetails.getContext(),
                ColorProvider.ColorSecondaryText()));
        checkBoxHasItinerary.setText("Event has itinerary/itineraries");
        checkBoxHasItinerary.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasItinerary.setTypeface(mTypefaceSubHeading);
        checkBoxHasItinerary.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasItinerary = 1;
                } else {
                    hasItinerary = 0;
                }
            }
        });
        
        checkBoxIsPublic.setText("Event is public (Open for outsiders)");
        checkBoxIsPublic.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPublic.setTypeface(mTypefaceSubHeading);
        checkBoxIsPublic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isPublic = 1;
                } else {
                    isPublic = 0;
                }
            }
        });

        checkBoxHasEntryFee.setText("Event has an entry fee");
        checkBoxHasEntryFee.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasEntryFee.setTypeface(mTypefaceSubHeading);
        checkBoxHasEntryFee.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasEntryFee = 1;
                    AnimationHelper.expand(linearLayoutEntryFee);
                } else {
                    hasEntryFee = 0;
                    AnimationHelper.collapse(linearLayoutEntryFee);
                }
            }
        });

        textInputLayoutEntryFee.setCounterEnabled(true);
        textInputLayoutEntryFee.setErrorEnabled(true);
        textInputLayoutEntryFee.setCounterMaxLength(150);
        textInputLayoutEntryFee.setTypeface(mTypefaceHeading);

        editTextEntryFee.setTypeface(mTypefaceSubHeading);
        editTextEntryFee.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEntryFee.setHint("");
            editTextEntryFee.setHint("Entry fee");
            editTextEntryFee.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEntryFee.setHint("");
            textInputLayoutEntryFee.setHint("Entry fee");
        }


        cardViewClub.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClubTag.setText("Club - ");
        textViewClubTag.setTypeface(mTypefaceSubHeading);
        textViewClubTag.setTextColor(ContextCompat.getColor(textViewClubTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewClubTitle.setTypeface(mTypefaceHeading);
        textViewClubTitle.setTextColor(ContextCompat.getColor(textViewClubTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        checkBoxIsClub.setText("Is a club event");
        checkBoxIsClub.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsClub.setTypeface(mTypefaceSubHeading);
        checkBoxIsClub.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isClubEvent = 1;
                    AnimationHelper.expand(buttonSelectClub);
                } else {
                    isClubEvent = 0;
                    AnimationHelper.collapse(buttonSelectClub);
                }
                setViews(compoundButton.getContext());
            }
        });
        buttonSelectClub.setTypeface(mTypefaceHeading);
        buttonSelectClub.setBackgroundColor(ContextCompat.getColor(buttonSelectClub.getContext(), R.color.ColorButtonSelect));
        buttonSelectClub.setTextColor(ContextCompat.getColor(buttonSelectClub.getContext(), R.color.ColorWhite));
        buttonSelectClub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select club");
                intent.putExtra("select","club");
                intent.putExtra("type","all");
                intent.putExtra("id",SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_CLUB);
            }
        });


        fabNotify.setImageResource(R.drawable.ic_notifications_white_24dp);
        fabNotify.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.ColorEnquiryAdmission)));
        fabNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                builder.setTitle("Event notification");
                builder.setMessage("Notification will be sent to all people who have rsvp'ed informing them about the event once you do this."+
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
                                progressDialog = new ProgressDialog(CreateEditViewEventActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Event notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + EVENTS_NOTIFY_EVENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EVENTS_NOTIFY_EVENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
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
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        setSnackbar("Notifications sent !", "confirm");
                                                        progressDialog.dismiss();
                                                    }else{
                                                        setSnackbar("Unable to send notifications. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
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

                                            params.put("event_id", String.valueOf(eventId));
                                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                                            Log.d(TAG, "Response EVENTS_NOTIFY_EVENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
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
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        setSnackbar("Notifications sent !", "confirm");
                                                        progressDialog.dismiss();
                                                    }else{
                                                        setSnackbar("Unable to send notifications. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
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

                                            params.put("event_id", String.valueOf(eventId));
                                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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

        fabItinerariesList.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabItinerariesList.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View view) {
                                           Intent intent = new Intent(view.getContext(), CreateEditViewEventItineraryActivity.class);
                                           intent.putExtra("type","create");
                                           intent.putExtra("activity_title","Create an itinerary");
                                           intent.putExtra("event_id",eventId);
                                           intent.putExtra("event_has_image",eventHasImage);
                                           intent.putExtra("event_abb",eventAbb);
                                           intent.putExtra("event_title",eventTitle);
                                           intent.putExtra("event_image_link",eventImageLink);
                                           intent.putExtra("is_admin",isAdmin);
                                           overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                           startActivity(intent);
                                       }
        });

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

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
                    if(editTextTitle.getText().length() > 100){
                        setSnackbar("Event title has to be less than 100 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event title cannot be blank ", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Event abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event abbreviation cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 2000){
                        setSnackbar("Event description cannot be more than 2000 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event description cannot be blank", "alert");
                    }else if(editTextLocation.getText().length() > 150){
                        setSnackbar("Event location cannot be more than 150 characters", "alert");
                    }else if (editTextLocation.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event location cannot be blank", "alert");
                    }else if(editTextShortDescription.getText().length() > 250){
                        setSnackbar("Event short description cannot be more than 250 characters", "alert");
                    }else if (editTextShortDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event short description cannot be blank", "alert");
                    }else if(editTextFromDate.getText().length() > 20){
                        setSnackbar("Event start date cannot be more than 500 characters", "alert");
                    }else if (editTextFromDate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event start date cannot be blank", "alert");
                    }else if(editTextToDate.getText().length() > 20){
                        setSnackbar("Event end date cannot be more than 500 characters", "alert");
                    }else if (editTextToDate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event end date cannot be blank", "alert");
                    }else if(hasEntryFee > 0 && editTextEntryFee.getText().length() > 10){
                        setSnackbar("Event entry fee cannot be more than 10 characters", "alert");
                    }else if (hasEntryFee > 0 && editTextEntryFee.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Event entry fee cannot be blank", "alert");
                    }else if(isClubEvent > 0 && (!clubSelected || clubId == 0)){
                        setSnackbar("Please select club for the event", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewEventActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new event");
                            }else{
                                progressDialog.setTitle("Updating event");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            eventTitle = editTextTitle.getText().toString();
                            eventAbb = editTextAbb.getText().toString();
                            eventLocation = editTextLocation.getText().toString();
                            eventShortDescription = editTextShortDescription.getText().toString();
                            eventDescription = editTextDescription.getText().toString();
                            eventStartDate = editTextFromDate.getText().toString();
                            eventEndDate = editTextToDate.getText().toString();
                            entryFee = editTextEntryFee.getText().toString();
                            
                            if(checkBoxHasImage.isChecked()){
                                eventHasImage = 1;
                                eventImageLink = eventImageLink;
                            }else{
                                eventHasImage = 0;
                                eventImageLink = "";
                            }

                            if(checkBoxIsClub.isChecked()){
                                isClubEvent = 1;
                                eventType = "club";
                            }else{
                                isClubEvent = 0;
                                eventType = "school";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                                final Context context = view.getContext();
                                String url = URL_API + EVENTS_DELETE_EVENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EVENTS_DELETE_EVENT " + response);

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
                                                        setSnackbar("Event has been deleted","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to deleted event. Please try again","alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to deleted event. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to deleted event. Please try again","alert");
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

                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("event_id", String.valueOf(eventId));

                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                                            Log.d(TAG, "Response EVENTS_DELETE_EVENT " + response);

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
                                                        setSnackbar("Event has been deleted","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to deleted event. Please try again","alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to deleted event. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to deleted event. Please try again","alert");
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

                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("event_id", String.valueOf(eventId));

                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                                isDeleted = 0;
                                final Context context = view.getContext();
                                String url = URL_API + EVENTS_CREATE_UPDATE_EVENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EVENTS_CREATE_UPDATE_EVENT " + response);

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
                                                        setSnackbar("Event has been created","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create event. Please try again","alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to create event. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to create event. Please try again","alert");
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
                                            params.put("event_type", eventType);
                                            params.put("club_id", String.valueOf(clubId));
                                            params.put("event_start_date", eventStartDate);
                                            params.put("event_end_date", eventEndDate);
                                            params.put("event_location", eventLocation);
                                            params.put("event_short_description", eventShortDescription);
                                            params.put("event_title", eventTitle);
                                            params.put("event_description", eventDescription);
                                            params.put("event_has_image", String.valueOf(eventHasImage));
                                            params.put("event_image_link", eventImageLink);
                                            params.put("event_abb", eventAbb);
                                            params.put("event_has_itinerary", String.valueOf(eventHasItinerary));
                                            params.put("event_is_public", String.valueOf(isPublic));
                                            params.put("event_has_entry_fee", String.valueOf(hasEntryFee));
                                            params.put("event_entry_fee", entryFee);

                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("event_id", String.valueOf(eventId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "event_type " + eventType);
                                            Log.d(TAG, "club_id " + String.valueOf(clubId));
                                            Log.d(TAG, "event_start_date " + eventStartDate);
                                            Log.d(TAG, "event_end_date " + eventEndDate);
                                            Log.d(TAG, "event_location " + eventLocation);
                                            Log.d(TAG, "event_title " + eventTitle);
                                            Log.d(TAG, "event_short_description " + eventShortDescription);
                                            Log.d(TAG, "event_description " + eventDescription);
                                            Log.d(TAG, "event_has_image " + String.valueOf(eventHasImage));
                                            Log.d(TAG, "event_image_link " + eventImageLink);
                                            Log.d(TAG, "event_abb " + eventAbb);
                                            Log.d(TAG, "event_has_itinerary " + String.valueOf(eventHasItinerary));
                                            Log.d(TAG, "event_is_public " + String.valueOf(isPublic));
                                            Log.d(TAG, "event_has_entry_fee " + String.valueOf(hasEntryFee));
                                            Log.d(TAG, "event_entry_fee " + entryFee);

                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                                            Log.d(TAG, "Response EVENTS_CREATE_UPDATE_EVENT " + response);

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
                                                        setSnackbar("Event has been created","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create event. Please try again","alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to create event. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to create event. Please try again","alert");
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
                                            params.put("event_type", eventType);
                                            params.put("club_id", String.valueOf(clubId));
                                            params.put("event_start_date", eventStartDate);
                                            params.put("event_end_date", eventEndDate);
                                            params.put("event_location", eventLocation);
                                            params.put("event_short_description", eventShortDescription);
                                            params.put("event_title", eventTitle);
                                            params.put("event_description", eventDescription);
                                            params.put("event_has_image", String.valueOf(eventHasImage));
                                            params.put("event_image_link", eventImageLink);
                                            params.put("event_abb", eventAbb);
                                            params.put("event_has_itinerary", String.valueOf(eventHasItinerary));
                                            params.put("event_is_public", String.valueOf(isPublic));
                                            params.put("event_has_entry_fee", String.valueOf(hasEntryFee));
                                            params.put("event_entry_fee", entryFee);

                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("event_id", String.valueOf(eventId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "event_type " + eventType);
                                            Log.d(TAG, "club_id " + String.valueOf(clubId));
                                            Log.d(TAG, "event_start_date " + eventStartDate);
                                            Log.d(TAG, "event_end_date " + eventEndDate);
                                            Log.d(TAG, "event_location " + eventLocation);
                                            Log.d(TAG, "event_title " + eventTitle);
                                            Log.d(TAG, "event_short_description " + eventShortDescription);
                                            Log.d(TAG, "event_description " + eventDescription);
                                            Log.d(TAG, "event_has_image " + String.valueOf(eventHasImage));
                                            Log.d(TAG, "event_image_link " + eventImageLink);
                                            Log.d(TAG, "event_abb " + eventAbb);
                                            Log.d(TAG, "event_has_itinerary " + String.valueOf(eventHasItinerary));
                                            Log.d(TAG, "event_is_public " + String.valueOf(isPublic));
                                            Log.d(TAG, "event_has_entry_fee " + String.valueOf(hasEntryFee));
                                            Log.d(TAG, "event_entry_fee " + entryFee);

                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                if(isExpired > 0){
                    setSnackbar("Cannot edit an expired event", "warning");
                }else if (isLive > 0){
                    setSnackbar("Cannot edit a live event", "warning");
                }else{
                    if (canEdit) {
                        canEdit = false;
                        setSnackbar("Editing disabled", "info");
                    } else {
                        canEdit = true;
                        setSnackbar("Editing enabled", "warning");
                    }
                    changesMade = true;
                }
                setViews(view.getContext());
            }
        });

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create an event";
        }else{
            /*Get individual division*/
            eventId = getIntent().getIntExtra("event_id",0);
            eventTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ eventTitle;
            if(eventId > 0){
                progressDialog = new ProgressDialog(CreateEditViewEventActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching event details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EVENTS_INDIVIDUAL_EVENT_DETAILS;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EVENTS_INDIVIDUAL_EVENT_DETAILS " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get event details. Please try again","info");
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

                            params.put("event_id", String.valueOf(eventId));
                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                            Log.d(TAG, "Response EVENTS_INDIVIDUAL_EVENT_DETAILS " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get event details. Please try again","info");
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

                            params.put("event_id", String.valueOf(eventId));
                            Log.d(TAG, "event_id " + String.valueOf(eventId));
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

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if(type.equalsIgnoreCase("create")){
                        fabEdit.setVisibility(GONE);
                        fabNotify.setVisibility(GONE);
                        fabItinerariesList.setVisibility(GONE);
                    }else{
                        if(isAdmin > 0){
                            fabEdit.setVisibility(VISIBLE);
                            fabNotify.setVisibility(VISIBLE);
                            fabItinerariesList.setVisibility(VISIBLE);
                        }else{
                            fabEdit.setVisibility(GONE);
                            fabNotify.setVisibility(GONE);
                            fabItinerariesList.setVisibility(GONE);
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

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualEventModel individualEventModel;

        if (!response.isEmpty()) {
            IndividualEventObjectModel individualEventObjectModel = mGson.fromJson(response, IndividualEventObjectModel.class);
            error = individualEventObjectModel.isError();
            if(error){
                setSnackbar("Unable to get event details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualEventModel = individualEventObjectModel.getIndividualEventModel();
                if(individualEventModel != null){
                    /*Set model variables and call setView*/
                    eventTitle = individualEventModel.getEventTitle();
                    eventAbb = individualEventModel.getEventAbb();
                    eventHasImage = individualEventModel.getEventHasImage();
                    eventImageLink = individualEventModel.getEventImageLink();
                    eventDescription = individualEventModel.getEventDescription();
                    eventShortDescription = individualEventModel.getEventShortDescription();
                    eventLocation = individualEventModel.getEventLocation();
                    eventStartDate = individualEventModel.getEventStartDate();
                    eventEndDate = individualEventModel.getEventEndDate();

                    isPublic = individualEventModel.getIsPublic();
                    hasEntryFee = individualEventModel.getHasEntryFee();
                    entryFee = individualEventModel.getEntryFee();
                    isExpired = individualEventModel.getIsExpired();
                    isLive = individualEventModel.getIsLive();
                    eventAttendeesCount = individualEventModel.getEventAttendeesCount();
                    hasItinerary = individualEventModel.getHasItinerary();

                    oneHourNotificationSent = individualEventModel.getOneHourNotificationSent();
                    oneDayNotificationSent = individualEventModel.getOneDayNotificationSent();
                    eventStartNotificationSent = individualEventModel.getEventStartNotificationSent();
                    eventEndNotificationSent = individualEventModel.getEventEndNotificationSent();

                    isClubEvent = individualEventModel.getIsClubEvent();
                    clubName = individualEventModel.getClubName();
                    clubAbb = individualEventModel.getClubAbb();
                    clubHasImage = individualEventModel.getClubHasImage();
                    clubImageLink = individualEventModel.getClubImageLink();

                    schoolTitle = individualEventModel.getSchoolTitle();
                    schoolAbb = individualEventModel.getSchoolAbb();
                    schoolHasImage = individualEventModel.getSchoolHasImage();
                    schoolImageLink = individualEventModel.getSchoolImageLink();

                    isDeleted = individualEventModel.getIsDeleted();
                    createdByName = individualEventModel.getCreatedByAdminName();
                    createdByHasImage = individualEventModel.getCreatedByAdminHasImage();
                    createdByUserImageLink = individualEventModel.getCreatedByAdminImageLink();
                    createdByAbb = individualEventModel.getCreatedByAdminAbb();
                    createdByUserSubAccountType = individualEventModel.getCreatedByUserSubAccountType();

                    createdByDate = individualEventModel.getDateCreated();
                    createdByDateTag = individualEventModel.getDateModified();

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get event details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get event details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewEventDate.setVisibility(VISIBLE);
            cardViewEventDetails.setVisibility(VISIBLE);
            cardViewClub.setVisibility(VISIBLE);
            
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);

            AnimationHelper.collapse(linearLayoutEntryFee);
            AnimationHelper.collapse(linearLayoutMainClub);
            textViewClubTag.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewEventDate.setVisibility(VISIBLE);
            cardViewEventDetails.setVisibility(VISIBLE);
            cardViewClub.setVisibility(VISIBLE);
            
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasItinerary.setEnabled(true);
            checkBoxIsPublic.setEnabled(true);
            checkBoxHasEntryFee.setEnabled(true);
            checkBoxIsClub.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutLocation.setEnabled(true);
            textInputLayoutShortDescription.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutFromDate.setEnabled(true);
            textInputLayoutToDate.setEnabled(true);
            textInputLayoutEntryFee.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextLocation.setEnabled(true);
            editTextShortDescription.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextFromDate.setEnabled(true);
            editTextToDate.setEnabled(true);
            editTextEntryFee.setEnabled(true);

            imageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasItinerary.setEnabled(false);
            checkBoxIsPublic.setEnabled(false);
            checkBoxHasEntryFee.setEnabled(false);
            checkBoxIsClub.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutLocation.setEnabled(false);
            textInputLayoutShortDescription.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutFromDate.setEnabled(false);
            textInputLayoutToDate.setEnabled(false);
            textInputLayoutEntryFee.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextLocation.setEnabled(false);
            editTextShortDescription.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextFromDate.setEnabled(false);
            editTextToDate.setEnabled(false);
            editTextEntryFee.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!eventTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(eventTitle);
        }

        if (!clubAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(clubAbb);
        }

        if (!eventLocation.equalsIgnoreCase("")) {
            editTextLocation.setText(eventLocation);
        }

        if (!eventShortDescription.equalsIgnoreCase("")) {
            editTextShortDescription.setText(eventShortDescription);
        }

        if (!eventDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(eventDescription);
        }

        if (!eventStartDate.equalsIgnoreCase("")) {
            editTextFromDate.setText(eventStartDate);
        }

        if (!eventEndDate.equalsIgnoreCase("")) {
            editTextToDate.setText(eventEndDate);
        }

        if (!entryFee.equalsIgnoreCase("")) {
            editTextEntryFee.setText(entryFee);
        }

        if (type.equalsIgnoreCase("create")) {
            if(isClubEvent > 0){
                cardViewClub.setVisibility(GONE);
                clubSelected = true;
            }else{
                cardViewClub.setVisibility(VISIBLE);
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                    buttonSelectClub.setVisibility(VISIBLE);
                }else{
                    buttonSelectClub.setVisibility(GONE);
                }
            }
        }

        if(eventHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(clubSelected){
            linearLayoutMainClub.setVisibility(VISIBLE);
            textViewClubTag.setVisibility(VISIBLE);
        }else{
            linearLayoutMainClub.setVisibility(GONE);
            textViewClubTag.setVisibility(GONE);
        }
        
        /*Image Code*/
        if (eventHasImage > 0) {
            if (eventImageLink != null) {
                if (eventImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(eventImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(eventImageLink)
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

        if(clubHasImage > 0){
            relativeLayoutOuterCircleImageViewClub.setVisibility(View.VISIBLE);
            circleImageViewPicClub.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewClub.setVisibility(View.GONE);
            textViewAbbClub.setVisibility(View.GONE);

            if (clubImageLink != null) {
                if (clubImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(clubImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicClub);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(clubImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicClub);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicClub.getContext()).clear(
                        circleImageViewPicClub.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicClub.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicClub.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicClub.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewClub.setVisibility(View.GONE);
            circleImageViewPicClub.setVisibility(View.GONE);

            relativeLayoutInnerTextViewClub.setVisibility(View.VISIBLE);
            textViewAbbClub.setVisibility(View.VISIBLE);

            textViewAbbClub.setText(clubAbb);
            textViewAbbClub.setTypeface(mTypefaceHeading);
            textViewAbbClub.setTextColor(ContextCompat.getColor(textViewAbbClub.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewClub.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClub.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbClub.setBackground(ContextCompat.getDrawable(textViewAbbClub.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }
        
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
                            ActivityCompat.requestPermissions(CreateEditViewEventActivity.this,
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
                    eventImageLink = data.getStringExtra("file_path");

                    if (eventImageLink != null) {
                        if (eventImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(eventImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(eventImageLink)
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
                
                case REQUEST_SELECT_CLUB:{
                    clubImageLink = data.getStringExtra("select_image_link");
                    clubHasImage = data.getIntExtra("select_has_image", 0);
                    clubId = data.getIntExtra("select_id",0);
                    clubName = data.getStringExtra("select_title");
                    clubAbb = data.getStringExtra("select_abb");
                    clubSelected = true;
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_CLUB){
                clubSelected = false;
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
        uCrop.start(CreateEditViewEventActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String eventTitleForFileTemp = eventTitle;
            String eventTitleForFile = eventTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("event");
            String fileName = "record_event_image_userId_" + String.valueOf(USER_ID) + "_" + eventTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewEventActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewEventActivity");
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
