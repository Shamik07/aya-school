package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLASS_TEACHER_ID;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NOTIFY_CREATE_UPDATE_NOTICE;
import static in.thinktek.aayaa.tools.AppConstants.NOTIFY_GET_INDIVIDUAL_NOTICE;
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
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerNoticeForAdapter;
import in.thinktek.aayaa.model.individual.IndividualNoticeModel;
import in.thinktek.aayaa.model.individual.IndividualNoticeObjectModel;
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

public class CreateEditViewNoticeActivity extends AppCompatActivity{

    private static final String TAG = CreateEditViewNoticeActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain, linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private String errorMessage = "";
    
    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false,
            receiverSelected = false,classSelected = false,divisionSelected = false,
            individualSelected = false,subjectSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_CLASS = 412;
    private static final int REQUEST_SELECT_DIVISION = 413;
    private static final int REQUEST_SELECT_INDIVIDUAL = 414;
    private static final int REQUEST_SELECT_SUBJECT = 415; // 
    private static final int REQUEST_SELECT_SUBJECT_TEACHER_DIVISION = 416;
    private String type = "create",activityTitle = "Create a notice";
    private ProgressDialog progressDialog;
    int receiverId = 0, receiverUserAccountId = 0;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "";
    int createdByHasImage = 0;

    int noticeId = 0, noticeHasImage = 0, noticeSent = 0,isExpired = 0,schoolId = 0,schoolHasImage = 0,
            sendToStudents = 0, sendToGuardians = 0, sendToTeachers = 0,
            schoolClassHasImage = 0,schoolDivisionHasImage = 0,teacherHasImage = 0,
            subjectHasImage = 0, receiverUserHasImage = 0, schoolClassId = 0,
            schoolDivisionId = 0, teacherId = 0, subjectId = 0;
    
    String title = "",description = "", noticeImageLink = "", noticeType = "",sentDate = "",sentTime = "",
            expiryDate = "",expiryTime = "", schoolTitle = "",schoolImageLink = "",schoolAbb = "",
            schoolClassTitle = "", schoolClassAbb = "",schoolClassImageLink = "",schoolDivisionTitle = "",
            schoolDivisionAbb = "", schoolDivisionImageLink = "",teacherName = "",teacherAbb = "",teacherImageLink = "",
            teacherUserSubAccountType = "", subjectTitle = "",subjectAbb = "",subjectImageLink = "",
            receiverUserName = "",receiverUserImageLink = "", receiverUserAbb = "",receiverUserSubAccountType = "";

    private AyaRealtimeNode databaseReference, databaseReferenceSquareProfile;

    private int startYear, startMonth, startDay, hour, minute;
    private int levelNoticeType[] = {0, 1, 2, 3, 4, 5, 6, 7};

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

    CardView cardViewSendDateTime;
    TextView textViewSendDateTimeTitle;
    LinearLayout linearLayoutSendDateTime;
    TextInputLayout textInputLayoutSendDate;
    EditText editTextSendDate;
    TextInputLayout textInputLayoutSendTime;
    EditText editTextSendTime;

    CardView cardViewExpiryDateTime;
    TextView textViewExpiryDateTimeTitle;
    LinearLayout linearLayoutExpiryDateTime;
    TextInputLayout textInputLayoutExpiryDate;
    EditText editTextExpiryDate;
    TextInputLayout textInputLayoutExpiryTime;
    EditText editTextExpiryTime;

    CardView cardViewNoticeFor;
    TextView textViewNoticeType;
    Spinner spinnerNoticeType;
    CustomSpinnerNoticeForAdapter customSpinnerNoticeForAdapter;
    CheckBox checkBoxSendToStudents;
    CheckBox checkBoxSendToGuardians;
    CheckBox checkBoxSendToTeachers;
    TextView textViewNoticeForTag;
    LinearLayout linearLayoutMainNoticeFor;
    RelativeLayout relativeLayoutImageMainNoticeFor;
    RelativeLayout relativeLayoutOuterCircleImageViewNoticeFor;
    CircleImageView circleImageViewPicNoticeFor;
    RelativeLayout relativeLayoutInnerTextViewNoticeFor;
    TextView textViewAbbNoticeFor;
    TextView textViewNoticeForTitle;
    Button buttonSelectNoticeFor;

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

        setContentView(R.layout.activity_create_edit_view_notice);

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

        databaseReference = FirebaseRealtimeAdapter.getReference();
        databaseReferenceSquareProfile = databaseReference.child("images");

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

        cardViewSendDateTime = findViewById(R.id.card_view_send_date_time);
        textViewSendDateTimeTitle = findViewById(R.id.text_view_send_date_time_title);
        linearLayoutSendDateTime = findViewById(R.id.linear_layout_send_date_time);
        textInputLayoutSendDate = findViewById(R.id.text_input_layout_send_date);
        editTextSendDate = findViewById(R.id.edit_text_send_date);
        textInputLayoutSendTime = findViewById(R.id.text_input_layout_send_time);
        editTextSendTime = findViewById(R.id.edit_text_send_time);

        cardViewExpiryDateTime = findViewById(R.id.card_view_expiry_date_time);
        textViewExpiryDateTimeTitle = findViewById(R.id.text_view_expiry_date_time_title);
        linearLayoutExpiryDateTime = findViewById(R.id.linear_layout_expiry_date_time);
        textInputLayoutExpiryDate = findViewById(R.id.text_input_layout_expiry_date);
        editTextExpiryDate = findViewById(R.id.edit_text_expiry_date);
        textInputLayoutExpiryTime = findViewById(R.id.text_input_layout_expiry_time);
        editTextExpiryTime = findViewById(R.id.edit_text_expiry_time);

        cardViewNoticeFor = findViewById(R.id.card_view_notice_for);
        textViewNoticeType = findViewById(R.id.text_view_notice_type_tag);
        spinnerNoticeType = findViewById(R.id.spinner_notice_type);
        customSpinnerNoticeForAdapter = new CustomSpinnerNoticeForAdapter(this, levelNoticeType);
        spinnerNoticeType.setAdapter(customSpinnerNoticeForAdapter);
        checkBoxSendToStudents = findViewById(R.id.check_box_send_to_students);
        checkBoxSendToGuardians = findViewById(R.id.check_box_send_to_guardians);
        checkBoxSendToTeachers = findViewById(R.id.check_box_send_to_teachers);
        textViewNoticeForTag = findViewById(R.id.text_view_notice_for_tag);
        linearLayoutMainNoticeFor = findViewById(R.id.linear_layout_main_notice_for);
        relativeLayoutImageMainNoticeFor = findViewById(R.id.relative_layout_image_main_notice_for);
        relativeLayoutOuterCircleImageViewNoticeFor = findViewById(R.id.relative_layout_outer_circle_image_view_notice_for);
        circleImageViewPicNoticeFor = findViewById(R.id.circle_image_view_pic_notice_for);
        relativeLayoutInnerTextViewNoticeFor = findViewById(R.id.relative_layout_inner_text_view_notice_for);
        textViewAbbNoticeFor = findViewById(R.id.text_view_abb_notice_for);
        textViewNoticeForTitle = findViewById(R.id.text_view_notice_for_title);
        buttonSelectNoticeFor = findViewById(R.id.button_select_notice_for);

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
        noticeType = getIntent().getStringExtra("notice_type");
        if(type.equalsIgnoreCase("create")){
            changesMade = true;
            canEdit = true;
        }else{
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }

        if(noticeType.equalsIgnoreCase("default")){
            Intent i = getBaseContext().getPackageManager()
                    .getLaunchIntentForPackage(getBaseContext().getPackageName());
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }
            startActivity(i);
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
        if (noticeHasImage == 0) {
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
                    noticeHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    noticeHasImage = 0;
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
            editTextTitle.setHint("Notice title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Notice title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Notice description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Notice description");
        }


        cardViewSendDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSendDateTimeTitle.setText("Select notice send date and time -");
        textViewSendDateTimeTitle.setTypeface(mTypefaceSubHeading);
        textViewSendDateTimeTitle.setTextColor(ContextCompat.getColor(textViewSendDateTimeTitle.getContext(), ColorProvider.ColorSecondaryText()));
        
        textInputLayoutSendDate.setCounterEnabled(true);
        textInputLayoutSendDate.setErrorEnabled(true);
        textInputLayoutSendDate.setTypeface(mTypefaceHeading);
        editTextSendDate.setTypeface(mTypefaceSubHeading);
        editTextSendDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSendDate.setHint("");
            editTextSendDate.setHint("Send date -");
            editTextSendDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSendDate.setHint("");
            textInputLayoutSendDate.setHint("Send date -");
        }

        editTextSendDate.setOnClickListener(new View.OnClickListener() {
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

                                editTextSendDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                sentDate = editTextSendDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                datePickerDialog.show();
            }
        });

        textInputLayoutSendTime.setCounterEnabled(true);
        textInputLayoutSendTime.setErrorEnabled(true);
        textInputLayoutSendTime.setTypeface(mTypefaceHeading);

        editTextSendTime.setTypeface(mTypefaceSubHeading);
        editTextSendTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSendTime.setHint("");
            editTextSendTime.setHint("Send time");
            editTextSendTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSendTime.setHint("");
            textInputLayoutSendTime.setHint("Send time");
        }

        editTextSendTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextSendTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextSendTime.setText(hourOfDay + ":" + minute + "");
                                }
                                sentTime = editTextSendTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });


        cardViewExpiryDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewExpiryDateTimeTitle.setText("Select notice expiry date and time -");
        textViewExpiryDateTimeTitle.setTypeface(mTypefaceSubHeading);
        textViewExpiryDateTimeTitle.setTextColor(ContextCompat.getColor(textViewExpiryDateTimeTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutExpiryDate.setCounterEnabled(true);
        textInputLayoutExpiryDate.setErrorEnabled(true);
        textInputLayoutExpiryDate.setTypeface(mTypefaceHeading);
        editTextExpiryDate.setTypeface(mTypefaceSubHeading);
        editTextExpiryDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExpiryDate.setHint("");
            editTextExpiryDate.setHint("Expiry date -");
            editTextExpiryDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExpiryDate.setHint("");
            textInputLayoutExpiryDate.setHint("Expiry date -");
        }

        editTextExpiryDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(sentDate.equalsIgnoreCase("")){
                    setSnackbar("Please select send date before selecting expiry date", "alert");
                }else{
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

                                    editTextExpiryDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                    expiryDate = editTextExpiryDate.getText().toString();
                                }
                            }, startYear, startMonth, startDay);
                    datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
                    datePickerDialog.show();
                }
            }
        });

        textInputLayoutExpiryTime.setCounterEnabled(true);
        textInputLayoutExpiryTime.setErrorEnabled(true);
        textInputLayoutExpiryTime.setTypeface(mTypefaceHeading);

        editTextExpiryTime.setTypeface(mTypefaceSubHeading);
        editTextExpiryTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExpiryTime.setHint("");
            editTextExpiryTime.setHint("Expiry time");
            editTextExpiryTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExpiryTime.setHint("");
            textInputLayoutExpiryTime.setHint("Expiry time");
        }

        editTextExpiryTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextExpiryTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextExpiryTime.setText(hourOfDay + ":" + minute + "");
                                }
                                expiryTime = editTextExpiryTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });


        cardViewNoticeFor.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewNoticeForTag.setText("Notice for - ");
        textViewNoticeForTag.setTypeface(mTypefaceSubHeading);
        textViewNoticeForTag.setTextColor(ContextCompat.getColor(textViewNoticeForTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewNoticeForTitle.setTypeface(mTypefaceHeading);
        textViewNoticeForTitle.setTextColor(ContextCompat.getColor(textViewNoticeForTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        checkBoxSendToStudents.setText("Send to students");
        checkBoxSendToStudents.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSendToStudents.setTypeface(mTypefaceSubHeading);
        checkBoxSendToStudents.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    sendToStudents = 1;
                } else {
                    sendToStudents = 0;
                }
            }
        });

        checkBoxSendToGuardians.setText("Send to guardians");
        checkBoxSendToGuardians.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSendToGuardians.setTypeface(mTypefaceSubHeading);
        checkBoxSendToGuardians.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    sendToGuardians = 1;
                } else {
                    sendToGuardians = 0;
                }
            }
        });

        checkBoxSendToTeachers.setText("Send to teachers");
        checkBoxSendToTeachers.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSendToTeachers.setTypeface(mTypefaceSubHeading);
        checkBoxSendToTeachers.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    sendToTeachers = 1;
                } else {
                    sendToTeachers = 0;
                }
            }
        });

        buttonSelectNoticeFor.setTypeface(mTypefaceHeading);
        buttonSelectNoticeFor.setBackgroundColor(ContextCompat.getColor(buttonSelectNoticeFor.getContext(), R.color.ColorButtonSelect));
        buttonSelectNoticeFor.setTextColor(ContextCompat.getColor(buttonSelectNoticeFor.getContext(), R.color.ColorWhite));
        buttonSelectNoticeFor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(noticeType.equalsIgnoreCase("subject_teacher")){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title","Select division");
                    intent.putExtra("select","division");
                    intent.putExtra("type","subject_teacher_division");
                    intent.putExtra("id",USER_ACCOUNT_ID);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT_TEACHER_DIVISION);
                }else{
                    switch(spinnerNoticeType.getSelectedItemPosition()){
                        case 0:{
                            /*School*/
                        }break;

                        case 1:{
                            /*Class*/
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title","Select class");
                            intent.putExtra("select","class");
                            intent.putExtra("type","all");
                            intent.putExtra("id",SCHOOL_ID);
                            startActivityForResult(intent, REQUEST_SELECT_CLASS);
                        }break;

                        case 2:{
                            /*Division*/
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title","Select division");
                            intent.putExtra("select","division");
                            intent.putExtra("type","all");
                            intent.putExtra("id",SCHOOL_ID);
                            startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                        }break;

                        case 3:{
                            /*Students*/
                        }break;

                        case 4:{
                            /*Teachers*/
                        }break;

                        case 5:{
                            /*Staff*/
                        }break;

                        case 6:{
                            /*Guardians*/
                        }break;

                        case 7:{
                            /*Employees*/
                        }break;

                        case 8:{
                            /*ExStudents*/
                        }break;

                        case 9:{
                            /*Individual*/
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title","Select individual");
                            intent.putExtra("select","individual");
                            intent.putExtra("type","all");
                            intent.putExtra("id",SCHOOL_ID);
                            startActivityForResult(intent, REQUEST_SELECT_INDIVIDUAL);
                        }break;

                        case 10:{
                            /*All class teachers*/
                        }break;

                        case 11:{
                            /*All subject teachers*/
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title","Select subject");
                            intent.putExtra("select","school_subjects");
                            intent.putExtra("type","all");
                            intent.putExtra("id",SCHOOL_ID);
                            startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                        }break;

                        default:{
                            /*All*/
                        }break;
                    }
                }
            }
        });


        spinnerNoticeType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                noticeAdapterCode(position,view.getContext());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                /*Nothing*/
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                receiverSelected = true;
            }
        });
        
        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);
        
        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
       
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
                    if(editTextTitle.getText().length() > 150){
                        setSnackbar("Notice title has to be less than 150 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Notice title cannot be blank ", "alert");
                    }else if(editTextSendDate.getText().length() > 20){
                        setSnackbar("Send date cannot be more than 20 characters", "alert");
                    }else if (editTextSendDate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Send date cannot be blank ", "alert");
                    }else if(editTextSendTime.getText().length() > 20){
                        setSnackbar("Send time cannot be more than 20 characters", "alert");
                    }else if (editTextSendTime.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Send time cannot be blank ", "alert");
                    }else if(editTextExpiryDate.getText().length() > 20){
                        setSnackbar("Expiry date cannot be more than 20 characters", "alert");
                    }else if (editTextExpiryDate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Expiry date cannot be blank ", "alert");
                    }else if(editTextExpiryTime.getText().length() > 20){
                        setSnackbar("Expiry time cannot be more than 20 characters", "alert");
                    }else if (editTextExpiryTime.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Expiry time cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Notice description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Notice description cannot be blank", "alert");
                    }else if (!receiverSelected){
                        setSnackbar("Please select notice receiver", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewNoticeActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new notice");
                            }else{
                                progressDialog.setTitle("Updating notice");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            title = editTextTitle.getText().toString();
                            description = editTextDescription.getText().toString();

                            sentDate = editTextSendDate.getText().toString();
                            sentTime = editTextSendTime.getText().toString();
                            expiryDate = editTextExpiryDate.getText().toString();
                            expiryTime = editTextExpiryTime.getText().toString();

                            if(checkBoxHasImage.isChecked()){
                                noticeHasImage = 1;
                                noticeImageLink = noticeImageLink;
                            }else{
                                noticeHasImage = 0;
                                noticeImageLink = "";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if(checkBoxSendToStudents.isChecked()){
                                sendToStudents = 1;
                            }else{
                                sendToStudents = 0;
                            }

                            if(checkBoxSendToGuardians.isChecked()){
                                sendToGuardians = 1;
                            }else{
                                sendToGuardians = 0;
                            }

                            if(checkBoxSendToTeachers.isChecked()){
                                sendToTeachers = 1;
                            }else{
                                sendToTeachers = 0;
                            }

                            if(noticeType.equalsIgnoreCase("subject_teacher")){
                            }else if (noticeType.equalsIgnoreCase("class_teacher")){
                                receiverId = CLASS_TEACHER_ID;
                            }else{
                                noticeType = General.getHolidayForFromAdapterPosition(spinnerNoticeType.getSelectedItemPosition());
                            }

                            final Context context = view.getContext();
                            String url = URL_API + NOTIFY_CREATE_UPDATE_NOTICE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NOTIFY_CREATE_UPDATE_NOTICE " + response);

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
                                                    setSnackbar("Notice has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create notice. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create notice. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create notice. Please try again","alert");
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
                                        params.put("notify_id", String.valueOf(noticeId));
                                        params.put("notify_type", noticeType);
                                        params.put("title", title);
                                        params.put("description", description);
                                        params.put("notify_has_image", String.valueOf(noticeHasImage));
                                        params.put("notify_image_link", noticeImageLink);
                                        params.put("notify_sent_date", sentDate);
                                        params.put("notify_sent_time", sentTime);
                                        params.put("notify_expiry_date", expiryDate);
                                        params.put("notify_expiry_time", expiryTime);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("receiver_id", String.valueOf(receiverId));
                                        params.put("receiver_user_account_id", String.valueOf(receiverUserAccountId));
                                        params.put("receiver_user_sub_account_type", receiverUserSubAccountType);
                                        params.put("send_to_students", String.valueOf(sendToStudents));
                                        params.put("send_to_guardians", String.valueOf(sendToGuardians));
                                        params.put("send_to_teacher", String.valueOf(sendToTeachers));

                                        Log.d(TAG,"type" +  type);
                                        Log.d(TAG,"notify_id" +  String.valueOf(noticeId));
                                        Log.d(TAG,"notify_type" +  noticeType);
                                        Log.d(TAG,"title" +  title);
                                        Log.d(TAG,"description" +  description);
                                        Log.d(TAG,"notify_has_image" +  String.valueOf(noticeHasImage));
                                        Log.d(TAG,"notify_image_link" +  noticeImageLink);
                                        Log.d(TAG,"notify_sent_date" +  sentDate);
                                        Log.d(TAG,"notify_sent_time" +  sentTime);
                                        Log.d(TAG,"notify_expiry_date" +  expiryDate);
                                        Log.d(TAG,"notify_expiry_time" +  expiryTime);
                                        Log.d(TAG,"is_deleted" +  String.valueOf(isDeleted));
                                        Log.d(TAG,"receiver_id" +  String.valueOf(receiverId));
                                        Log.d(TAG,"receiver_user_account_id" +  String.valueOf(receiverUserAccountId));
                                        Log.d(TAG,"receiver_user_sub_account_type" +  receiverUserSubAccountType);
                                        Log.d(TAG,"send_to_students" +  String.valueOf(sendToStudents));
                                        Log.d(TAG,"send_to_guardians" +  String.valueOf(sendToGuardians));
                                        Log.d(TAG,"send_to_teacher" +  String.valueOf(sendToTeachers));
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
                                        Log.d(TAG, "Response NOTIFY_CREATE_UPDATE_NOTICE " + response);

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
                                                    setSnackbar("Notice has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create notice. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create notice. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create notice. Please try again","alert");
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
                                        params.put("notify_id", String.valueOf(noticeId));
                                        params.put("notify_type", noticeType);
                                        params.put("title", title);
                                        params.put("description", description);
                                        params.put("notify_has_image", String.valueOf(noticeHasImage));
                                        params.put("notify_image_link", noticeImageLink);
                                        params.put("notify_sent_date", sentDate);
                                        params.put("notify_sent_time", sentTime);
                                        params.put("notify_expiry_date", expiryDate);
                                        params.put("notify_expiry_time", expiryTime);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("receiver_id", String.valueOf(receiverId));
                                        params.put("receiver_user_account_id", String.valueOf(receiverUserAccountId));
                                        params.put("receiver_user_sub_account_type", receiverUserSubAccountType);
                                        params.put("send_to_students", String.valueOf(sendToStudents));
                                        params.put("send_to_guardians", String.valueOf(sendToGuardians));
                                        params.put("send_to_teacher", String.valueOf(sendToTeachers));

                                        Log.d(TAG,"type" +  type);
                                        Log.d(TAG,"notify_id" +  String.valueOf(noticeId));
                                        Log.d(TAG,"notify_type" +  noticeType);
                                        Log.d(TAG,"title" +  title);
                                        Log.d(TAG,"description" +  description);
                                        Log.d(TAG,"notify_has_image" +  String.valueOf(noticeHasImage));
                                        Log.d(TAG,"notify_image_link" +  noticeImageLink);
                                        Log.d(TAG,"notify_sent_date" +  sentDate);
                                        Log.d(TAG,"notify_sent_time" +  sentTime);
                                        Log.d(TAG,"notify_expiry_date" +  expiryDate);
                                        Log.d(TAG,"notify_expiry_time" +  expiryTime);
                                        Log.d(TAG,"is_deleted" +  String.valueOf(isDeleted));
                                        Log.d(TAG,"receiver_id" +  String.valueOf(receiverId));
                                        Log.d(TAG,"receiver_user_account_id" +  String.valueOf(receiverUserAccountId));
                                        Log.d(TAG,"receiver_user_sub_account_type" +  receiverUserSubAccountType);
                                        Log.d(TAG,"send_to_students" +  String.valueOf(sendToStudents));
                                        Log.d(TAG,"send_to_guardians" +  String.valueOf(sendToGuardians));
                                        Log.d(TAG,"send_to_teacher" +  String.valueOf(sendToTeachers));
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

        setViews(this);

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create a notice";
        }else{
            /*Get individual stream*/
            noticeId = getIntent().getIntExtra("notify_id",0);
            title = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ title;
            if(noticeId > 0){
                progressDialog = new ProgressDialog(CreateEditViewNoticeActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching notice details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + NOTIFY_GET_INDIVIDUAL_NOTICE;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response NOTIFY_GET_INDIVIDUAL_NOTICE " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get notice details. Please try again","info");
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

                            params.put("notify_id", String.valueOf(noticeId));
                            Log.d(TAG, "notify_id " + String.valueOf(noticeId));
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
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response NOTIFY_GET_INDIVIDUAL_NOTICE " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get notice details. Please try again","info");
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

                            params.put("notify_id", String.valueOf(noticeId));
                            Log.d(TAG, "notify_id " + String.valueOf(noticeId));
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

    private void noticeAdapterCode(int position, Context context) {
        switch (position) {
            case 0:{
                /*School*/
                textViewNoticeForTag.setText("Notice for - All");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "school";
            }break;

            case 1:{
                /*Class*/
                textViewNoticeForTag.setText("Notice for - Class");
                buttonSelectNoticeFor.setVisibility(VISIBLE);
                receiverSelected = false;
                noticeType = "class";
            }break;

            case 2:{
                /*Division*/
                textViewNoticeForTag.setText("Notice for - Division");
                buttonSelectNoticeFor.setVisibility(VISIBLE);
                receiverSelected = false;
                noticeType = "division";
            }break;

            case 3:{
                /*Students*/
                textViewNoticeForTag.setText("Notice for - Students");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "students";
            }break;

            case 4:{
                /*Teachers*/
                textViewNoticeForTag.setText("Notice for - Teachers");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "teachers";
            }break;

            case 5:{
                /*Staff*/
                textViewNoticeForTag.setText("Notice for - Staff");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "staff";
            }break;

            case 6:{
                /*Guardians*/
                textViewNoticeForTag.setText("Notice for - Guardians");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "guardians";
            }break;

            case 7:{
                /*Employees*/
                textViewNoticeForTag.setText("Notice for - Employees");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "employees";
            }break;

            case 8:{
                /*ExStudents*/
                textViewNoticeForTag.setText("Notice for - Ex-Students");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "ex_students";
            }break;

            case 9:{
                /*Individual*/
                textViewNoticeForTag.setText("Notice for - Individual");
                buttonSelectNoticeFor.setVisibility(VISIBLE);
                receiverSelected = false;
                noticeType = "individual";
            }break;

            case 10:{
                /*All class teachers*/
                textViewNoticeForTag.setText("Notice for - All class teachers");
                buttonSelectNoticeFor.setVisibility(GONE);
                receiverSelected = true;
                noticeType = "all_class_teachers";
            }break;

            case 11:{
                /*All subject teachers*/
                textViewNoticeForTag.setText("Notice for - All subject teachers");
                buttonSelectNoticeFor.setVisibility(VISIBLE);
                receiverSelected = false;
                noticeType = "all_subject_teachers";
            }break;

            default:{
                /*All*/
            }break;
        }
        setViews(context);
    }

    private void onResponseCall(Context context, String response) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualNoticeModel individualNoticeModel;

        if (!response.isEmpty()) {
            IndividualNoticeObjectModel individualNoticeObjectModel = mGson.fromJson(response, IndividualNoticeObjectModel.class);
            error = individualNoticeObjectModel.isError();
            if(error){
                setSnackbar("Unable to get notice details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualNoticeModel = individualNoticeObjectModel.getIndividualNoticeModel();
                if(individualNoticeModel != null){
                    /*Set model variables and call setView*/
                    noticeId = individualNoticeModel.getNotifyId();
                    title = individualNoticeModel.getTitle();
                    description = individualNoticeModel.getDescription();
                    noticeHasImage = individualNoticeModel.getNotifyHasImage();
                    noticeImageLink = individualNoticeModel.getNotifyImageLink();
                    noticeType = individualNoticeModel.getNotifyType();
                    noticeSent = individualNoticeModel.getNotifySent();
                    isExpired = individualNoticeModel.getIsExpired();

                    sentDate = individualNoticeModel.getSentDate();
                    sentTime = individualNoticeModel.getSentTime();
                    expiryDate = individualNoticeModel.getExpiryDate();
                    expiryTime = individualNoticeModel.getExpiryTime();

                    schoolId = individualNoticeModel.getSchoolId();
                    schoolTitle = individualNoticeModel.getSchoolTitle();
                    schoolHasImage = individualNoticeModel.getSchoolHasImage();
                    schoolImageLink = individualNoticeModel.getSchoolImageLink();
                    schoolAbb = individualNoticeModel.getSchoolAbb();

                    isDeleted = individualNoticeModel.getIsDeleted();
                    createdByName = individualNoticeModel.getCreatedByUserName();
                    createdByHasImage = individualNoticeModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualNoticeModel.getCreatedByUserImageLink();
                    createdByAbb = individualNoticeModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualNoticeModel.getCreatedByUserSubAccountType();
                    createdByDate = individualNoticeModel.getDateCreated();
                    createdByDateTag = individualNoticeModel.getDateModified();

                    sendToStudents = individualNoticeModel.getSendToStudents();
                    sendToGuardians = individualNoticeModel.getSendToGuardians();
                    sendToTeachers = individualNoticeModel.getSendToTeachers();

                    schoolClassId = individualNoticeModel.getSchoolClassId();
                    schoolClassTitle = individualNoticeModel.getSchoolClassTitle();
                    schoolClassAbb = individualNoticeModel.getSchoolClassAbb();
                    schoolClassHasImage = individualNoticeModel.getSchoolClassHasImage();
                    schoolClassImageLink = individualNoticeModel.getSchoolClassImageLink();

                    schoolDivisionId = individualNoticeModel.getSchoolDivisionId();
                    schoolDivisionTitle = individualNoticeModel.getSchoolDivisionTitle();
                    schoolDivisionAbb = individualNoticeModel.getSchoolDivisionAbb();
                    schoolDivisionHasImage = individualNoticeModel.getSchoolDivisionHasImage();
                    schoolDivisionImageLink = individualNoticeModel.getSchoolDivisionImageLink();

                    teacherId = individualNoticeModel.getTeacherId();
                    teacherName = individualNoticeModel.getTeacherName();
                    teacherAbb = individualNoticeModel.getTeacherAbb();
                    teacherHasImage = individualNoticeModel.getTeacherHasImage();
                    teacherImageLink = individualNoticeModel.getTeacherImageLink();
                    teacherUserSubAccountType = individualNoticeModel.getTeacherUserSubAccountType();

                    subjectId = individualNoticeModel.getSubjectId();
                    subjectTitle = individualNoticeModel.getSubjectTitle();
                    subjectAbb = individualNoticeModel.getSubjectAbb();
                    subjectHasImage = individualNoticeModel.getSubjectHasImage();
                    subjectImageLink = individualNoticeModel.getSubjectImageLink();

                    receiverUserName = individualNoticeModel.getReceiverUserName();
                    receiverUserHasImage = individualNoticeModel.getReceiverUserHasImage();
                    receiverUserImageLink = individualNoticeModel.getReceiverUserImageLink();
                    receiverUserAbb = individualNoticeModel.getReceiverUserAbb();
                    receiverUserSubAccountType = individualNoticeModel.getReceiverUserSubAccountType();
                    receiverId = individualNoticeModel.getReceiverId();
                    receiverUserAccountId = individualNoticeModel.getReceiverUserAccountId();

                    switch(noticeType) {
                        case "class": {
                            classSelected = true;
                            receiverSelected = true;
                            receiverId = schoolClassId;
                        }break;

                        case "division": {
                            divisionSelected = true;
                            receiverSelected = true;
                            receiverId = schoolDivisionId;
                        }break;

                        case "subject_teacher": {
                            divisionSelected = true;
                            receiverSelected = true;
                            receiverId = schoolDivisionId;
                        }break;

                        case "class_teacher": {
                            divisionSelected = true;
                            receiverSelected = true;
                            receiverId = schoolDivisionId;
                        }break;

                        case "individual": {
                            individualSelected = true;
                            receiverSelected = true;
                        }break;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get notice details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get notice details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewSendDateTime.setVisibility(VISIBLE);
            cardViewExpiryDateTime.setVisibility(VISIBLE);
            cardViewNoticeFor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewSendDateTime.setVisibility(VISIBLE);
            cardViewExpiryDateTime.setVisibility(VISIBLE);
            cardViewNoticeFor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxSendToStudents.setEnabled(true);
            checkBoxSendToGuardians.setEnabled(true);
            checkBoxSendToTeachers.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutSendDate.setEnabled(true);
            textInputLayoutSendTime.setEnabled(true);
            textInputLayoutExpiryDate.setEnabled(true);
            textInputLayoutExpiryTime.setEnabled(true);

            AnimationHelper.expand(buttonSelectNoticeFor);
            buttonSelectNoticeFor.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextSendDate.setEnabled(true);
            editTextSendTime.setEnabled(true);
            editTextExpiryDate.setEnabled(true);
            editTextExpiryTime.setEnabled(true);

            imageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxSendToStudents.setEnabled(false);
            checkBoxSendToGuardians.setEnabled(false);
            checkBoxSendToTeachers.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutSendDate.setEnabled(false);
            textInputLayoutSendTime.setEnabled(false);
            textInputLayoutExpiryDate.setEnabled(false);
            textInputLayoutExpiryTime.setEnabled(false);

            AnimationHelper.expand(buttonSelectNoticeFor);
            buttonSelectNoticeFor.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextSendDate.setEnabled(false);
            editTextSendTime.setEnabled(false);
            editTextExpiryDate.setEnabled(false);
            editTextExpiryTime.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!title.equalsIgnoreCase("")) {
            editTextTitle.setText(title);
        }

        if (!description.equalsIgnoreCase("")) {
            editTextDescription.setText(description);
        }

        if (!sentDate.equalsIgnoreCase("")) {
            editTextSendDate.setText(sentDate);
        }

        if (!sentTime.equalsIgnoreCase("")) {
            editTextSendTime.setText(sentTime);
        }

        if (!expiryDate.equalsIgnoreCase("")) {
            editTextExpiryDate.setText(expiryDate);
        }

        if (!expiryTime.equalsIgnoreCase("")) {
            editTextExpiryTime.setText(expiryTime);
        }

        if(noticeHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(sendToStudents > 0){
            checkBoxSendToStudents.setChecked(true);
        }else{
            checkBoxSendToStudents.setChecked(false);
        }

        if(sendToGuardians > 0){
            checkBoxSendToGuardians.setChecked(true);
        }else{
            checkBoxSendToGuardians.setChecked(false);
        }

        if(sendToTeachers > 0){
            checkBoxSendToTeachers.setChecked(true);
        }else{
            checkBoxSendToTeachers.setChecked(false);
        }

        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
            checkBoxSendToTeachers.setVisibility(GONE);
        }else{
            checkBoxSendToTeachers.setVisibility(VISIBLE);
        }

        if (noticeHasImage > 0) {
            if (noticeImageLink != null) {
                if (noticeImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(noticeImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(noticeImageLink)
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

        switch(noticeType){
            case "school":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                buttonSelectNoticeFor.setVisibility(GONE);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(0);
                receiverSelected = true;
            }break;

            case "class":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                if(receiverSelected){
                    if(classSelected){
                        if(schoolClassId != 0){
                            if(receiverId != 0){
                                AnimationHelper.expand(linearLayoutMainNoticeFor);
                                buttonSelectNoticeFor.setText("Change class");
                            }
                        }
                    }
                }else{
                    AnimationHelper.collapse(linearLayoutMainNoticeFor);
                    buttonSelectNoticeFor.setText("Select class");
                }

                if (canEdit) {
                    buttonSelectNoticeFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectNoticeFor.setVisibility(GONE);
                }

                checkBoxSendToStudents.setVisibility(VISIBLE);
                checkBoxSendToGuardians.setVisibility(VISIBLE);
                checkBoxSendToTeachers.setVisibility(VISIBLE);
                spinnerNoticeType.setSelection(1);
                receiverId = schoolClassId;
                receiverUserName = schoolClassTitle;
                receiverUserAbb = schoolClassAbb;
                receiverUserHasImage = schoolClassHasImage;
                receiverUserImageLink = schoolClassImageLink;
                receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
            }break;

            case "division":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.expand(linearLayoutMainNoticeFor);
                if(receiverSelected){
                    if(divisionSelected){
                        if(schoolDivisionId != 0){
                            if(receiverId != 0){
                                AnimationHelper.expand(linearLayoutMainNoticeFor);
                                buttonSelectNoticeFor.setText("Change division");
                            }
                        }
                    }
                }else{
                    AnimationHelper.collapse(linearLayoutMainNoticeFor);
                    buttonSelectNoticeFor.setText("Select division");
                }

                if (canEdit) {
                    buttonSelectNoticeFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectNoticeFor.setVisibility(GONE);
                }

                checkBoxSendToStudents.setVisibility(VISIBLE);
                checkBoxSendToGuardians.setVisibility(VISIBLE);
                checkBoxSendToTeachers.setVisibility(VISIBLE);
                spinnerNoticeType.setSelection(2);
                receiverId = schoolDivisionId;
                receiverUserName = schoolDivisionTitle;
                receiverUserAbb = schoolDivisionAbb;
                receiverUserHasImage = schoolDivisionHasImage;
                receiverUserImageLink = schoolDivisionImageLink;
                receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
            }break;

            case "students":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(VISIBLE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(3);
                buttonSelectNoticeFor.setVisibility(GONE);
            }break;

            case "teachers":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(4);
                buttonSelectNoticeFor.setVisibility(GONE);
            }break;

            case "staff":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(5);
            }break;

            case "guardians":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(6);
                buttonSelectNoticeFor.setVisibility(GONE);
            }break;

            case "employees":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(7);
                buttonSelectNoticeFor.setVisibility(GONE);
            }break;

            case "ex_students":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(8);
                buttonSelectNoticeFor.setVisibility(GONE);
            }break;

            case "individual": {
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.expand(linearLayoutMainNoticeFor);
                if(receiverSelected){
                    if(individualSelected){
                            if(receiverId != 0){
                                AnimationHelper.expand(linearLayoutMainNoticeFor);
                                buttonSelectNoticeFor.setText("Change individual");
                            }
                    }
                }else{
                    AnimationHelper.collapse(linearLayoutMainNoticeFor);
                    buttonSelectNoticeFor.setText("Select individual");
                }

                if (canEdit) {
                    buttonSelectNoticeFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectNoticeFor.setVisibility(GONE);
                }

                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(9);
            }break;

            case "all_class_teachers":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                AnimationHelper.collapse(linearLayoutMainNoticeFor);
                spinnerNoticeType.setSelection(10);
                buttonSelectNoticeFor.setVisibility(GONE);
            }break;

            case "all_subject_teachers":{
                textViewNoticeType.setText("Notice type -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                AnimationHelper.expand(linearLayoutMainNoticeFor);
                if(receiverSelected){
                    if(subjectSelected){
                        if(subjectId != 0){
                            if(receiverId != 0){
                                AnimationHelper.expand(linearLayoutMainNoticeFor);
                                buttonSelectNoticeFor.setText("Change subject");
                            }
                        }
                    }
                }else{
                    AnimationHelper.collapse(linearLayoutMainNoticeFor);
                    buttonSelectNoticeFor.setText("Select subject");
                }

                if (canEdit) {
                    buttonSelectNoticeFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectNoticeFor.setVisibility(GONE);
                }

                checkBoxSendToStudents.setVisibility(GONE);
                checkBoxSendToGuardians.setVisibility(GONE);
                checkBoxSendToTeachers.setVisibility(GONE);
                spinnerNoticeType.setSelection(11);
            }break;

            case "class_teacher": {
                textViewNoticeType.setVisibility(GONE);
                spinnerNoticeType.setVisibility(GONE);
                textViewNoticeForTag.setVisibility(GONE);
                linearLayoutMainNoticeFor.setVisibility(GONE);
                buttonSelectNoticeFor.setVisibility(GONE);
                checkBoxSendToStudents.setVisibility(VISIBLE);
                checkBoxSendToGuardians.setVisibility(VISIBLE);
                checkBoxSendToTeachers.setVisibility(GONE);
                receiverSelected = true;
            }break;

            case "subject_teacher":{
                textViewNoticeType.setText("Notice for -");
                textViewNoticeType.setTypeface(mTypefaceSubHeading);
                textViewNoticeType.setTextColor(ContextCompat.getColor(textViewNoticeType.getContext(),
                        ColorProvider.ColorSecondaryText()));
                spinnerNoticeType.setVisibility(GONE);
                AnimationHelper.expand(linearLayoutMainNoticeFor);
                if(receiverSelected){
                    if(divisionSelected){
                        if(schoolDivisionId != 0){
                            if(receiverId != 0){
                                AnimationHelper.expand(linearLayoutMainNoticeFor);
                                buttonSelectNoticeFor.setText("Change division");
                            }
                        }
                    }
                }else{
                    AnimationHelper.collapse(linearLayoutMainNoticeFor);
                    buttonSelectNoticeFor.setText("Select division");
                }

                if (canEdit) {
                    buttonSelectNoticeFor.setVisibility(VISIBLE);
                }else{
                    buttonSelectNoticeFor.setVisibility(GONE);
                }

                checkBoxSendToStudents.setVisibility(VISIBLE);
                checkBoxSendToGuardians.setVisibility(VISIBLE);
                receiverUserName = schoolDivisionTitle;
                receiverUserAbb = schoolDivisionAbb;
                receiverUserHasImage = schoolDivisionHasImage;
                receiverUserImageLink = schoolDivisionImageLink;
                receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
            }break;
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(createdByUserSubAccountType)));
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

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(receiverSelected){
            if(receiverUserHasImage > 0){
                relativeLayoutOuterCircleImageViewNoticeFor.setVisibility(View.VISIBLE);
                circleImageViewPicNoticeFor.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewNoticeFor.setVisibility(View.GONE);
                textViewAbbNoticeFor.setVisibility(View.GONE);

                if (receiverUserImageLink != null) {
                    if (receiverUserImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(receiverUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicNoticeFor);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(receiverUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicNoticeFor);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicNoticeFor.getContext()).clear(
                            circleImageViewPicNoticeFor.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicNoticeFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicNoticeFor.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(receiverUserSubAccountType)));
                circleImageViewPicNoticeFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewNoticeFor.setVisibility(View.GONE);
                circleImageViewPicNoticeFor.setVisibility(View.GONE);

                relativeLayoutInnerTextViewNoticeFor.setVisibility(View.VISIBLE);
                textViewAbbNoticeFor.setVisibility(View.VISIBLE);

                textViewAbbNoticeFor.setText(receiverUserAbb);
                textViewAbbNoticeFor.setTypeface(mTypefaceHeading);
                textViewAbbNoticeFor.setTextColor(ContextCompat.getColor(textViewAbbNoticeFor.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewNoticeFor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewNoticeFor.getContext(),
                        CircleProvider.ColorDark(receiverUserSubAccountType)));
                textViewAbbNoticeFor.setBackground(ContextCompat.getDrawable(textViewAbbNoticeFor.getContext(),
                        CircleProvider.ColorPrimary(receiverUserSubAccountType)));
            }

            textViewNoticeForTitle.setText(receiverUserName);
            textViewNoticeForTitle.setTypeface(mTypefaceHeading);
            textViewNoticeForTitle.setTextColor(ContextCompat.getColor(textViewNoticeForTitle.getContext(),
                    ColorProvider.ColorPrimary(receiverUserSubAccountType)));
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
                            ActivityCompat.requestPermissions(CreateEditViewNoticeActivity.this,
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
                    noticeImageLink = data.getStringExtra("file_path");

                    if (noticeImageLink != null) {
                        if (noticeImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(noticeImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(noticeImageLink)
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

                case REQUEST_SELECT_SUBJECT:{
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectId = data.getIntExtra("select_id",0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;
                    receiverSelected = true;
                    receiverId = subjectId;
                    receiverUserName = subjectTitle;
                    receiverUserAbb = subjectAbb;
                    receiverUserHasImage = subjectHasImage;
                    receiverUserImageLink = subjectImageLink;
                    receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    setSnackbar("Subject selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_INDIVIDUAL:{
                    receiverUserImageLink = data.getStringExtra("select_image_link");
                    receiverUserHasImage = data.getIntExtra("select_has_image", 0);
                    receiverId = data.getIntExtra("select_id",0);
                    receiverUserName = data.getStringExtra("select_title");
                    receiverUserAbb = data.getStringExtra("select_abb");
                    receiverUserSubAccountType = data.getStringExtra("select_user_sub_account_type");
                    receiverSelected = true;
                    setSnackbar("Individual selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_CLASS:{
                    schoolClassImageLink = data.getStringExtra("select_image_link");
                    schoolClassHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id",0);
                    schoolClassTitle = data.getStringExtra("select_title");
                    schoolClassAbb = data.getStringExtra("select_abb");
                    classSelected = true;
                    receiverSelected = true;
                    receiverId = schoolClassId;
                    receiverUserName = schoolClassTitle;
                    receiverUserAbb = schoolClassAbb;
                    receiverUserHasImage = schoolClassHasImage;
                    receiverUserImageLink = schoolClassImageLink;
                    receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    setSnackbar("Class selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_DIVISION:{
                    schoolDivisionImageLink = data.getStringExtra("select_image_link");
                    schoolDivisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivisionId = data.getIntExtra("select_id",0);
                    schoolDivisionTitle = data.getStringExtra("select_title");
                    schoolDivisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;
                    receiverSelected = true;
                    receiverId = schoolDivisionId;
                    receiverUserName = schoolDivisionTitle;
                    receiverUserAbb = schoolDivisionAbb;
                    receiverUserHasImage = schoolDivisionHasImage;
                    receiverUserImageLink = schoolDivisionImageLink;
                    receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    setSnackbar("Division selected","info");
                    setViews(this);
                }break; // 

                case REQUEST_SELECT_SUBJECT_TEACHER_DIVISION:{
                    schoolDivisionImageLink = data.getStringExtra("select_image_link");
                    schoolDivisionHasImage = data.getIntExtra("select_has_image", 0);
                    receiverId = data.getIntExtra("select_id",0);
                    schoolDivisionTitle = data.getStringExtra("select_title");
                    schoolDivisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;
                    receiverSelected = true;
                    receiverUserName = schoolDivisionTitle;
                    receiverUserAbb = schoolDivisionAbb;
                    receiverUserHasImage = schoolDivisionHasImage;
                    receiverUserImageLink = schoolDivisionImageLink;
                    receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    setSnackbar("Division selected","info");
                    setViews(this);
                }break;
                
                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_CLASS){
                classSelected = false;
                receiverSelected = false;
                setSnackbar("Failed to select class","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_DIVISION){
                divisionSelected = false;
                receiverSelected = false;
                setSnackbar("Failed to select division","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_INDIVIDUAL){
                individualSelected = false;
                receiverSelected = false;
                setSnackbar("Failed to select individual","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_SUBJECT){
                subjectSelected = false;
                receiverSelected = false;
                setSnackbar("Failed to select subject","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_SUBJECT_TEACHER_DIVISION){
                divisionSelected = false;
                receiverSelected = false;
                setSnackbar("Failed to select division","alert");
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
        uCrop.start(CreateEditViewNoticeActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String noticeTitleForFileTemp = title;
            String noticeTitleForFile = noticeTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("notice");
            String fileName = "record_notice_image_userId_" + String.valueOf(USER_ID) + "_" + noticeTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewNoticeActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewNoticeActivity");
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