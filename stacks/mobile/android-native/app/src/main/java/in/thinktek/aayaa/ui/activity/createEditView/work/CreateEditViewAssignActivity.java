package in.thinktek.aayaa.ui.activity.createEditView.work;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_CLOSE_ASSIGN;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_CREATE_UPDATE_ASSIGN;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_GET_INDIVIDUAL_ASSIGN_TASK;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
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
import android.view.inputmethod.EditorInfo;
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
import com.daasuu.ahp.AnimateHorizontalProgressBar;
import com.github.clans.fab.FloatingActionMenu;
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
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.work.IndividualAssignModel;
import in.thinktek.aayaa.model.individual.work.IndividualAssignObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.model.response.ResponseWithIdObjectModel;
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
import in.thinktek.aayaa.ui.activity.chat.AssignChatActivity;
import in.thinktek.aayaa.ui.activity.list.work.AssignPlanPeopleListActivity;
import in.thinktek.aayaa.ui.activity.list.work.AssignPlanStepsListActivity;
import timber.log.Timber;

public class CreateEditViewAssignActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewAssignActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String assignTitle = "",assignDescription = "",assignAbb = "",assignStartDate = "",
            assignStartTime = "",assignEndDate = "",assignEndTime = "",assignImageLink = "",
            dateCreated = "", dateModified = "",createdByUserName = "",createdByUserImageLink = "",
            createdByUserAbb = "", createdByUserSubAccountType = "",assignStartDateTime = "",
    assignEndDateTime = "",room = "";
    int assignTaskId = 0,isClosed = 0,hasImage = 0,hasSteps = 0, isExpired = 0, isLive = 0,
            isCreator = 1,numberOfSteps = 0, numberOfCompletedSteps = 0, numberOfPeople = 0,
            guestSchoolId = 0,createdByUserHasImage = 0, isMute = 0;
    int startYear,startMonth,startDay, hour, minute;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    ImageView imageViewImage;

    CardView cardViewDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;
    CheckBox checkBoxHasSteps;

    CardView cardViewAssignDateTime;
    TextView textViewAssignDateTimeTitle;
    LinearLayout linearLayoutAssignDateTime;
    TextInputLayout textInputLayoutAssignStartDate;
    EditText editTextAssignStartDate;
    TextInputLayout textInputLayoutAssignStartTime;
    EditText editTextAssignStartTime;
    TextInputLayout textInputLayoutAssignEndDate;
    EditText editTextAssignEndDate;
    TextInputLayout textInputLayoutAssignEndTime;
    EditText editTextAssignEndTime;

    CardView cardViewStatus;
    TextView textViewStatus;
    TextView textViewNumberOfPeople;
    TextView textViewNumberOfSteps;
    TextView textViewNumberOfCompletedSteps;
    AnimateHorizontalProgressBar animateHorizontalProgressBar;
    TextView textView0;
    TextView textView100;

    CardView cardViewCreatedBy;
    LinearLayout linearLayoutMainCreatedBy;
    RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    CircleImageView circleImageViewPicCreatedBy;
    TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;

    CardView cardViewClose;
    Button buttonClose;

    FloatingActionMenu fabMenu;
    com.github.clans.fab.FloatingActionButton fabSteps,fabListUsers,fabChatRoom;

    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain;
    private AyaRealtimeNode databaseReference;
    private AyaRealtimeNode databaseReferenceAssignChats;
    private AyaRealtimeNode databaseReferenceAssignRoom;
    private AyaRealtimeNode databaseReferenceAssignRoomChat;
    private AyaRealtimeNode databaseReferenceAssignRoomBody;
    private AyaRealtimeNode databaseReferenceAssignRoomIsTyping;
    private AyaRealtimeNode databaseReferenceAssignRoomTypingCount;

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
            case "Restart":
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

        StorageReference storageReference = FirebaseServiceAdapter.getStorageReference(this);
        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        setContentView(R.layout.activity_create_edit_view_assign_plan);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Timber.d(TAG, "settingTheme %s", String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Timber.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Timber.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        AppBarLayout appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        ScrollView scrollView = findViewById(R.id.scroll_view);
        LinearLayout linearLayoutMain = findViewById(R.id.linear_layout_main);
        
        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);
        
        cardViewDetails = findViewById(R.id.card_view_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);
        checkBoxHasSteps = findViewById(R.id.check_box_has_steps);
        
        cardViewAssignDateTime = findViewById(R.id.card_view_date_time);
        textViewAssignDateTimeTitle = findViewById(R.id.text_view_date_time_title);
        linearLayoutAssignDateTime = findViewById(R.id.linear_layout_main_date_time);
        textInputLayoutAssignStartDate = findViewById(R.id.text_input_layout_start_date);
        editTextAssignStartDate = findViewById(R.id.edit_text_start_date);
        textInputLayoutAssignStartTime = findViewById(R.id.text_input_layout_start_time);
        editTextAssignStartTime = findViewById(R.id.edit_text_start_time);
        textInputLayoutAssignEndDate = findViewById(R.id.text_input_layout_end_date);
        editTextAssignEndDate = findViewById(R.id.edit_text_end_date);
        textInputLayoutAssignEndTime = findViewById(R.id.text_input_layout_end_time);
        editTextAssignEndTime = findViewById(R.id.edit_text_end_time);
        
        cardViewClose = findViewById(R.id.card_view_close);
        buttonClose = findViewById(R.id.button_close);
        
        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewStatus = findViewById(R.id.card_view_status);
        textViewStatus = findViewById(R.id.text_view_status);
        textViewNumberOfPeople = findViewById(R.id.text_view_number_of_people);
        textViewNumberOfSteps = findViewById(R.id.text_view_number_of_steps);
        textViewNumberOfCompletedSteps = findViewById(R.id.text_view_number_completed_steps);
        animateHorizontalProgressBar = findViewById(R.id.animate_horizontal_progress_bar);
        textView0 = findViewById(R.id.text_view_0);
        textView100 = findViewById(R.id.text_view_100);

        fabMenu = findViewById(R.id.fab_menu);
        fabSteps = findViewById(R.id.fab_steps);
        fabListUsers = findViewById(R.id.fab_list_users);
        fabChatRoom = findViewById(R.id.fab_chat_room);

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
        if (hasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setText("Assign has image");
        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                    hasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    hasImage = 0;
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
            editTextTitle.setHint("Assign title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Assign title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Assign abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Assign abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.onEditorAction(EditorInfo.IME_ACTION_DONE);
        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Assign description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Assign description");
        }

        checkBoxHasSteps.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasSteps.setTypeface(mTypefaceSubHeading);
        checkBoxHasSteps.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasSteps = 1;
                } else {
                    hasSteps = 0;
                }
            }
        });

        
        cardViewAssignDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewAssignDateTimeTitle.setText("Task date and time -");
        textViewAssignDateTimeTitle.setTypeface(mTypefaceHeading);
        textViewAssignDateTimeTitle.setTextColor(ContextCompat.getColor(textViewAssignDateTimeTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutAssignStartDate.setCounterMaxLength(20);
        textInputLayoutAssignStartDate.setCounterEnabled(true);
        textInputLayoutAssignStartDate.setErrorEnabled(true);
        textInputLayoutAssignStartDate.setTypeface(mTypefaceHeading);

        editTextAssignStartDate.setTypeface(mTypefaceSubHeading);
        editTextAssignStartDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAssignStartDate.setHint("");
            editTextAssignStartDate.setHint("From -");
            editTextAssignStartDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAssignStartDate.setHint("");
            textInputLayoutAssignStartDate.setHint("From -");
        }

        editTextAssignStartDate.setOnClickListener(new View.OnClickListener() {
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

                                Timber.d(TAG, " startDay %s", dayOfMonth);
                                Timber.d(TAG, " startMonth + 1 %s", monthOfYear + 1);
                                Timber.d(TAG, " startYear%s", year);

                                editTextAssignStartDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                assignStartDate = editTextAssignStartDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutAssignStartTime.setCounterEnabled(true);
        textInputLayoutAssignStartTime.setErrorEnabled(true);
        textInputLayoutAssignStartTime.setCounterMaxLength(20);
        textInputLayoutAssignStartTime.setTypeface(mTypefaceHeading);

        editTextAssignStartTime.setTypeface(mTypefaceSubHeading);
        editTextAssignStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAssignStartTime.setHint("");
            editTextAssignStartTime.setHint("Start time -");
            editTextAssignStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAssignStartTime.setHint("");
            textInputLayoutAssignStartTime.setHint("Start time -");
        }

        editTextAssignStartTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextAssignStartTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextAssignStartTime.setText(hourOfDay + ":" + minute + "");
                                }
                                assignStartTime = editTextAssignStartTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutAssignEndDate.setCounterMaxLength(20);
        textInputLayoutAssignEndDate.setCounterEnabled(true);
        textInputLayoutAssignEndDate.setErrorEnabled(true);
        textInputLayoutAssignEndDate.setTypeface(mTypefaceHeading);

        editTextAssignEndDate.setTypeface(mTypefaceSubHeading);
        editTextAssignEndDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAssignEndDate.setHint("");
            editTextAssignEndDate.setHint("End -");
            editTextAssignEndDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAssignEndDate.setHint("");
            textInputLayoutAssignEndDate.setHint("End -");
        }

        editTextAssignEndDate.setOnClickListener(new View.OnClickListener() {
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

                                Timber.d(TAG, " startDay %s", dayOfMonth);
                                Timber.d(TAG, " startMonth + 1 %s", monthOfYear + 1);
                                Timber.d(TAG, " startYear%s", year);

                                editTextAssignEndDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                assignEndDate = editTextAssignEndDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutAssignEndTime.setCounterEnabled(true);
        textInputLayoutAssignEndTime.setErrorEnabled(true);
        textInputLayoutAssignEndTime.setCounterMaxLength(20);
        textInputLayoutAssignEndTime.setTypeface(mTypefaceHeading);

        editTextAssignEndTime.setTypeface(mTypefaceSubHeading);
        editTextAssignEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAssignEndTime.setHint("");
            editTextAssignEndTime.setHint("End time -");
            editTextAssignEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAssignEndTime.setHint("");
            textInputLayoutAssignEndTime.setHint("End time -");
        }

        editTextAssignEndTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextAssignEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextAssignEndTime.setText(hourOfDay + ":" + minute + "");
                                }
                                assignEndTime = editTextAssignEndTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });


        cardViewClose.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonClose.setTypeface(mTypefaceHeading);
        buttonClose.setBackgroundColor(ContextCompat.getColor(buttonClose.getContext(), R.color.ColorButtonSelect));
        buttonClose.setTextColor(ContextCompat.getColor(buttonClose.getContext(), R.color.ColorWhite));
        buttonClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (isClosed > 0) {
                    setSnackbar("Already closed", "alert");
                }else{
                    progressDialog = new ProgressDialog(CreateEditViewAssignActivity.this);
                    progressDialog.setMessage("Closing ....");
                    progressDialog.setTitle("Close task");
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.show();

                    buttonClose.setEnabled(false);
                    String url = URL_API + ASSIGN_CLOSE_ASSIGN;
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Timber.d(TAG, "Response ASSIGN_CLOSE_ASSIGN %s", response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error,result;
                                String errorMessage;
                                buttonClose.setEnabled(true);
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
                                            setSnackbar("Task closed !", "confirm");
                                            progressDialog.dismiss();
                                            isClosed = 1;
                                            setViews(view.getContext());
                                        }else{
                                            setSnackbar("Unable to close task. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to close task. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Timber.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonClose.setEnabled(true);
                                setSnackbar("Unable to close task. Please try again", "alert");
                                progressDialog.dismiss();
                                error.printStackTrace();
                                Timber.d(TAG, "Response onErrorResponse %s", String.valueOf(error));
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

                                Timber.d(TAG, "user_id %s", USER_ID);
                                Timber.d(TAG, "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                Timber.d(TAG, "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                Timber.d(TAG, "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                Timber.d(TAG, "public_api_token %s", PUBLIC_API_TOKEN);
                                Timber.d(TAG, "is_prime %s", IS_PRIME_STRING);
                                Timber.d(TAG, "is_compressed %s", String.valueOf(IS_COMPRESSED));
                                Timber.d(TAG, "school_id %s", String.valueOf(SCHOOL_ID));

                                params.put("assign_task_id", String.valueOf(assignTaskId));
                                Timber.d(TAG, "assign_task_id %s", String.valueOf(assignTaskId));
                                return params;
                            }
                        };

                        gZipRequest.setRetryPolicy(new RetryPolicy() {
                            @Override
                            public int getCurrentTimeout() {
                                Timber.d(TAG, "getCurrentTimeout called");
                                return VOLLEY_TIME_OUT_10_SECONDS;
                            }
                            @Override
                            public int getCurrentRetryCount() {
                                Timber.d(TAG, "getCurrentRetryCount called");
                                return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                            }
                            @Override
                            public void retry(VolleyError error) throws VolleyError {
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                Timber.d(TAG, "retry called");
                                Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                                Timber.d(TAG, "Response ASSIGN_CLOSE_ASSIGN %s", response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error,result;
                                String errorMessage;
                                buttonClose.setEnabled(true);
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
                                            setSnackbar("Task closed !", "confirm");
                                            progressDialog.dismiss();
                                            isClosed = 1;
                                            setViews(view.getContext());
                                        }else{
                                            setSnackbar("Unable to close task. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to close task. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Timber.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonClose.setEnabled(true);
                                setSnackbar("Unable to close task. Please try again", "alert");
                                progressDialog.dismiss();
                                error.printStackTrace();
                                Timber.d(TAG, "Response onErrorResponse %s", String.valueOf(error));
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

                                Timber.d(TAG, "user_id %s", USER_ID);
                                Timber.d(TAG, "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                Timber.d(TAG, "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                Timber.d(TAG, "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                Timber.d(TAG, "public_api_token %s", PUBLIC_API_TOKEN);
                                Timber.d(TAG, "is_prime %s", IS_PRIME_STRING);
                                Timber.d(TAG, "is_compressed %s", String.valueOf(IS_COMPRESSED));
                                Timber.d(TAG, "school_id %s", String.valueOf(SCHOOL_ID));

                                params.put("assign_task_id", String.valueOf(assignTaskId));
                                Timber.d(TAG, "assign_task_id %s", String.valueOf(assignTaskId));
                                return params;
                            }
                        };

                        stringRequest.setRetryPolicy(new RetryPolicy() {
                            @Override
                            public int getCurrentTimeout() {
                                Timber.d(TAG, "getCurrentTimeout called");
                                return VOLLEY_TIME_OUT_10_SECONDS;
                            }
                            @Override
                            public int getCurrentRetryCount() {
                                Timber.d(TAG, "getCurrentRetryCount called");
                                return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                            }
                            @Override
                            public void retry(VolleyError error) throws VolleyError {
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                Timber.d(TAG, "retry called");
                                Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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


        cardViewStatus.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStatus.setTypeface(mTypefaceHeading);
        textViewStatus.setTextColor(ContextCompat.getColor(textViewStatus.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewNumberOfPeople.setTypeface(mTypefaceHeading);
        textViewNumberOfPeople.setTextColor(ContextCompat.getColor(textViewNumberOfPeople.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewNumberOfSteps.setTypeface(mTypefaceHeading);
        textViewNumberOfSteps.setTextColor(ContextCompat.getColor(textViewNumberOfSteps.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewNumberOfCompletedSteps.setTypeface(mTypefaceHeading);
        textViewNumberOfCompletedSteps.setTextColor(ContextCompat.getColor(textViewNumberOfCompletedSteps.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textView0.setText("0 %");
        textView0.setTypeface(mTypefaceSubHeading);
        textView0.setTextColor(ContextCompat.getColor(textView0.getContext(),
                ColorProvider.ColorSecondaryText()));

        textView100.setText("100 %");
        textView100.setTypeface(mTypefaceSubHeading);
        textView100.setTextColor(ContextCompat.getColor(textView100.getContext(),
                ColorProvider.ColorSecondaryText()));

        fabMenu = findViewById(R.id.fab_menu);
        fabMenu.setMenuButtonColorNormal(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        fabSteps = findViewById(R.id.fab_steps);
        fabSteps.setColorNormal(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabSteps.setColorPressed(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSteps.setImageResource(R.drawable.ic_list_white_24dp);
        fabSteps.setLabelText("Steps");
        fabSteps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentSteps = new Intent(view.getContext(), AssignPlanStepsListActivity.class);
                intentSteps.putExtra("select_id",assignTaskId);
                intentSteps.putExtra("activity_title","Steps of task - "+assignTitle);
                intentSteps.putExtra("is_creator",isCreator);
                intentSteps.putExtra("is_closed",isClosed);
                intentSteps.putExtra("is_plan",0);
                startActivity(intentSteps);
            }
        });

        fabListUsers = findViewById(R.id.fab_list_users);
        fabListUsers.setColorNormal(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabListUsers.setColorPressed(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabListUsers.setImageResource(R.drawable.ic_contacts_white_24dp);
        fabListUsers.setLabelText("Users");
        fabListUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentAssignTaskUsers = new Intent(view.getContext(), AssignPlanPeopleListActivity.class);
                intentAssignTaskUsers.putExtra("activity_title","Subordinates assigned to this task - "+assignTitle);
                intentAssignTaskUsers.putExtra("select_id",assignTaskId);
                intentAssignTaskUsers.putExtra("is_creator",isCreator);
                intentAssignTaskUsers.putExtra("is_closed",isClosed);
                intentAssignTaskUsers.putExtra("is_plan",0);
                startActivity(intentAssignTaskUsers);
            }
        });

        fabChatRoom = findViewById(R.id.fab_chat_room);
        fabChatRoom.setColorNormal(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabChatRoom.setColorPressed(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabChatRoom.setImageResource(R.drawable.ic_chat_white_24dp);
        fabChatRoom.setLabelText("Message");
        fabChatRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentAssignChat = new Intent(view.getContext(), AssignChatActivity.class);
                intentAssignChat.putExtra("assign_title",assignTitle);
                intentAssignChat.putExtra("room",room);
                intentAssignChat.putExtra("assign_task_id",assignTaskId);
                intentAssignChat.putExtra("is_closed",isClosed);
                if(isClosed > 0){
                    intentAssignChat.putExtra("assign_sub_title","Task is closed");
                }else if(isExpired > 0){
                    intentAssignChat.putExtra("assign_sub_title","Task is expired");
                }else if(isLive > 0){
                    intentAssignChat.putExtra("assign_sub_title","Task is live");
                }else if(isCreator > 0){
                    intentAssignChat.putExtra("assign_sub_title","Task is proposed");
                }
                intentAssignChat.putExtra("date_created","");
                intentAssignChat.putExtra("is_creator",isCreator);
                intentAssignChat.putExtra("is_mute",isMute);
                intentAssignChat.putExtra("date_created","Created on "+dateCreated);

                intentAssignChat.putExtra("assign_has_image",hasImage);
                intentAssignChat.putExtra("assign_image_link",assignImageLink);
                intentAssignChat.putExtra("assign_abb",assignAbb);
                intentAssignChat.putExtra("assign_description",assignDescription);
                intentAssignChat.putExtra("assign_user_sub_account_type",createdByUserSubAccountType);
                startActivity(intentAssignChat);
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Assign task title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assign task title cannot be blank ", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Assign task abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Assign task abbreviation cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Assign task description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Assign task description cannot be blank", "alert");
                    } else if (editTextAssignStartDate.getText().length() > 20) {
                        setSnackbar("Assign start date cannot be more than 20 characters", "alert");
                    } else if (editTextAssignStartDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assign start date cannot be blank", "alert");
                    } else if (editTextAssignStartTime.getText().length() > 20) {
                        setSnackbar("Assign start time cannot be more than 20 characters", "alert");
                    } else if (editTextAssignStartTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assign start time cannot be blank", "alert");
                    } else if (editTextAssignEndDate.getText().length() > 20) {
                        setSnackbar("Assign end date cannot be more than 20 characters", "alert");
                    } else if (editTextAssignEndDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assign end date cannot be blank", "alert");
                    } else if (editTextAssignEndTime.getText().length() > 20) {
                        setSnackbar("Assign end time cannot be more than 20 characters", "alert");
                    } else if (editTextAssignEndTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assign end time cannot be blank", "alert");
                    }else if (checkBoxHasImage.isChecked() && assignImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please select an image for the task", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewAssignActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new assign task");
                            } else {
                                progressDialog.setTitle("Updating assign task");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            assignTitle = editTextTitle.getText().toString();
                            assignAbb = editTextAbb.getText().toString();
                            assignDescription = editTextDescription.getText().toString();

                            assignStartDate = editTextAssignStartDate.getText().toString();
                            assignStartTime = editTextAssignStartTime.getText().toString();

                            assignEndDate = editTextAssignEndDate.getText().toString();
                            assignEndTime = editTextAssignEndTime.getText().toString();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxHasSteps.isChecked()) {
                                hasSteps = 1;
                            } else {
                                hasSteps = 0;
                            }

                            if (checkBoxHasImage.isChecked()) {
                                hasImage = 1;
                            } else {
                                hasImage = 0;
                            }

                            assignStartDateTime = assignStartDate+" "+assignStartTime;
                            assignEndDateTime = assignEndDate+" "+assignEndTime;

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + ASSIGN_CREATE_UPDATE_ASSIGN;

                            if (type.equalsIgnoreCase("create")) {
                                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);
                                databaseReferenceAssignChats = databaseReferenceMain.child("guest_school_id_" + String.valueOf(guestSchoolId))
                                        .child("assign");

                                /*Assign chat*/
                                room = databaseReferenceAssignChats.push().getKey();
                                databaseReferenceAssignRoom = databaseReferenceAssignChats.child(room);
                                databaseReferenceAssignRoomChat = databaseReferenceAssignRoom.child("chat");
                                databaseReferenceAssignRoomBody = databaseReferenceAssignRoom.child("body");
                                databaseReferenceAssignRoomIsTyping = databaseReferenceAssignRoomBody.child("is_typing");
                                databaseReferenceAssignRoomTypingCount = databaseReferenceAssignRoomIsTyping.child("typing_count");

                                /*firebaseFirstMessageNewsId = databaseReferenceAssignRoomChat.push().getKey();
                                String firstNewsMessage = "Hi ! This is an auto generated group consisting of all the students in your class " + classTitle +
                                        ".Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapStudent = new HashMap<String, Object>();
                                messageMapStudent.put("chatId", firebaseFirstMessageNewsId);
                                messageMapStudent.put("chatMessage", firstNewsMessage);
                                messageMapStudent.put("chatMessageType", "text");
                                messageMapStudent.put("chatUserId", USER_ID);
                                messageMapStudent.put("chatUserName", USER_NAME);
                                messageMapStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceAssignRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });*/
                            }

                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Timber.d(TAG, "Response ASSIGN_CREATE_UPDATE_ASSIGN %s", response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            if(type.equalsIgnoreCase("create")){
                                                ResponseWithIdObjectModel responseWithIdObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                                error = responseWithIdObjectModel.isError();
                                                errorMessage = responseWithIdObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("Task has been created", "info");
                                                    progressDialog.dismiss();

                                                    assignTaskId = responseWithIdObjectModel.getResponseId();
                                                    Intent intentAssignTaskUsers = new Intent(fabSend.getContext(), AssignPlanPeopleListActivity.class);
                                                    intentAssignTaskUsers.putExtra("activity_title","Add subordinates to this task - "+assignTitle);
                                                    intentAssignTaskUsers.putExtra("select_id",assignTaskId);
                                                    intentAssignTaskUsers.putExtra("is_creator",1);
                                                    intentAssignTaskUsers.putExtra("is_closed",isClosed);
                                                    intentAssignTaskUsers.putExtra("is_plan",0);
                                                    startActivity(intentAssignTaskUsers);
                                                    finish();
                                                }
                                            }else{
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    if(responseObjectModel.getResponse()){
                                                        setSnackbar("Task has been updated", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Could not update task", "info");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create task. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create assign task. Please try again", "alert");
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

                                        Timber.d(TAG, "user_id %s", USER_ID);
                                        Timber.d(TAG, "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                        Timber.d(TAG, "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                        Timber.d(TAG, "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                        Timber.d(TAG, "public_api_token %s", PUBLIC_API_TOKEN);
                                        Timber.d(TAG, "is_prime %s", IS_PRIME_STRING);
                                        Timber.d(TAG, "is_compressed %s", String.valueOf(IS_COMPRESSED));
                                        Timber.d(TAG, "school_id %s", String.valueOf(SCHOOL_ID));

                                        params.put("type", type);
                                        params.put("assign_task_id", String.valueOf(assignTaskId));
                                        params.put("title", assignTitle);
                                        params.put("description", assignDescription);
                                        params.put("abb", assignAbb);
                                        params.put("start_date", assignStartDateTime);
                                        params.put("expiry_date", assignEndDateTime);
                                        params.put("has_steps", String.valueOf(hasSteps));
                                        params.put("room", room);
                                        params.put("has_image", String.valueOf(hasImage));
                                        params.put("image_link", assignImageLink);
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Timber.d(TAG,"type %s", type);
                                        Timber.d(TAG,"assign_task_id %s", String.valueOf(assignTaskId));
                                        Timber.d(TAG,"title %s", assignTitle);
                                        Timber.d(TAG,"description %s", assignDescription);
                                        Timber.d(TAG,"abb %s", assignAbb);
                                        Timber.d(TAG,"start_date %s", assignStartDateTime);
                                        Timber.d(TAG,"expiry_date %s", assignEndDateTime);
                                        Timber.d(TAG,"has_steps %s", String.valueOf(hasSteps));
                                        Timber.d(TAG,"room %s", room);
                                        Timber.d(TAG,"has_image %s", String.valueOf(hasImage));
                                        Timber.d(TAG,"image_link %s", assignImageLink);
                                        Timber.d(TAG,"is_deleted %s", String.valueOf(isDeleted));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Timber.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
                                    }

                                    @Override
                                    public int getCurrentRetryCount() {
                                        Timber.d(TAG, "getCurrentRetryCount called");
                                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                    }

                                    @Override
                                    public void retry(VolleyError error) throws VolleyError {
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                        Timber.d(TAG, "retry called");
                                        Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                                        Timber.d(TAG, "Response ASSIGN_CREATE_UPDATE_ASSIGN %s", response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            if(type.equalsIgnoreCase("create")){
                                                ResponseWithIdObjectModel responseWithIdObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                                error = responseWithIdObjectModel.isError();
                                                errorMessage = responseWithIdObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("Task has been created", "info");
                                                    progressDialog.dismiss();

                                                    assignTaskId = responseWithIdObjectModel.getResponseId();
                                                    Intent intentAssignTaskUsers = new Intent(fabSend.getContext(), AssignPlanPeopleListActivity.class);
                                                    intentAssignTaskUsers.putExtra("activity_title","Add subordinates to this task - "+assignTitle);
                                                    intentAssignTaskUsers.putExtra("select_id",assignTaskId);
                                                    intentAssignTaskUsers.putExtra("is_creator",1);
                                                    intentAssignTaskUsers.putExtra("is_closed",isClosed);
                                                    intentAssignTaskUsers.putExtra("is_plan",0);
                                                    startActivity(intentAssignTaskUsers);
                                                    finish();
                                                }
                                            }else{
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    if(responseObjectModel.getResponse()){
                                                        setSnackbar("Task has been updated", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Could not update task", "info");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create task. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create assign task. Please try again", "alert");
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

                                        Timber.d(TAG, "user_id %s", USER_ID);
                                        Timber.d(TAG, "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                        Timber.d(TAG, "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                        Timber.d(TAG, "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                        Timber.d(TAG, "public_api_token %s", PUBLIC_API_TOKEN);
                                        Timber.d(TAG, "is_prime %s", IS_PRIME_STRING);
                                        Timber.d(TAG, "is_compressed %s", String.valueOf(IS_COMPRESSED));
                                        Timber.d(TAG, "school_id %s", String.valueOf(SCHOOL_ID));

                                        params.put("type", type);
                                        params.put("assign_task_id", String.valueOf(assignTaskId));
                                        params.put("title", assignTitle);
                                        params.put("description", assignDescription);
                                        params.put("abb", assignAbb);
                                        params.put("start_date", assignStartDateTime);
                                        params.put("expiry_date", assignEndDateTime);
                                        params.put("has_steps", String.valueOf(hasSteps));
                                        params.put("room", room);
                                        params.put("has_image", String.valueOf(hasImage));
                                        params.put("image_link", assignImageLink);
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Timber.d(TAG,"type %s", type);
                                        Timber.d(TAG,"assign_task_id %s", String.valueOf(assignTaskId));
                                        Timber.d(TAG,"title %s", assignTitle);
                                        Timber.d(TAG,"description %s", assignDescription);
                                        Timber.d(TAG,"abb %s", assignAbb);
                                        Timber.d(TAG,"start_date %s", assignStartDateTime);
                                        Timber.d(TAG,"expiry_date %s", assignEndDateTime);
                                        Timber.d(TAG,"has_steps %s", String.valueOf(hasSteps));
                                        Timber.d(TAG,"room %s", room);
                                        Timber.d(TAG,"has_image %s", String.valueOf(hasImage));
                                        Timber.d(TAG,"image_link %s", assignImageLink);
                                        Timber.d(TAG,"is_deleted %s", String.valueOf(isDeleted));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Timber.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
                                    }

                                    @Override
                                    public int getCurrentRetryCount() {
                                        Timber.d(TAG, "getCurrentRetryCount called");
                                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                    }

                                    @Override
                                    public void retry(VolleyError error) throws VolleyError {
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                        Timber.d(TAG, "retry called");
                                        Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                if(isExpired > 0){
                    setSnackbar("Task has expired. Cannot edit task now", "info");
                } else if(isClosed > 0){
                    setSnackbar("Task has been closed. Cannot edit task now", "info");
                }else{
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
            }
        });

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
            fabMenu.setVisibility(View.GONE);
        } else {
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
            fabMenu.setVisibility(View.VISIBLE);
        }

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create an assign task";
        } else {
            /*Get individual subject*/
            assignTaskId = getIntent().getIntExtra("assign_task_id", 0);
            assignTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit task - " + assignTitle;
            if (assignTaskId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewAssignActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching assign task details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + ASSIGN_GET_INDIVIDUAL_ASSIGN_TASK;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Timber.d(TAG, "Response ASSIGN_GET_INDIVIDUAL_ASSIGN_TASK %s", response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get assign task details. Please try again", "info");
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

                            Timber.d(TAG, "user_id %s", USER_ID);
                            Timber.d(TAG, "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                            Timber.d(TAG, "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                            Timber.d(TAG, "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                            Timber.d(TAG, "public_api_token %s", PUBLIC_API_TOKEN);
                            Timber.d(TAG, "is_prime %s", IS_PRIME_STRING);
                            Timber.d(TAG, "is_compressed %s", String.valueOf(IS_COMPRESSED));
                            Timber.d(TAG, "school_id %s", String.valueOf(SCHOOL_ID));

                            params.put("assign_task_id", String.valueOf(assignTaskId));
                            Timber.d(TAG, "assign_task_id %s", String.valueOf(assignTaskId));
                            return params;
                        }
                    };

                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Timber.d(TAG, "getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_15_SECONDS;
                        }
                        @Override
                        public int getCurrentRetryCount() {
                            Timber.d(TAG, "getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }
                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Timber.d(TAG, "retry called");
                            Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                            Timber.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM %s", response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get assignTask details. Please try again", "info");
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

                            Timber.d(TAG, "user_id %s", USER_ID);
                            Timber.d(TAG, "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                            Timber.d(TAG, "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                            Timber.d(TAG, "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                            Timber.d(TAG, "public_api_token %s", PUBLIC_API_TOKEN);
                            Timber.d(TAG, "is_prime %s", IS_PRIME_STRING);
                            Timber.d(TAG, "is_compressed %s", String.valueOf(IS_COMPRESSED));
                            Timber.d(TAG, "school_id %s", String.valueOf(SCHOOL_ID));

                            params.put("assign_task_id", String.valueOf(assignTaskId));
                            Timber.d(TAG, "assign_task_id %s", String.valueOf(assignTaskId));
                            return params;
                        }
                    };

                    stringRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Timber.d(TAG, "getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_15_SECONDS;
                        }
                        @Override
                        public int getCurrentRetryCount() {
                            Timber.d(TAG, "getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }
                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Timber.d(TAG, "retry called");
                            Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                    fabEdit.setVisibility(GONE);
                    fabMenu.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                        fabMenu.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        fabMenu.setVisibility(VISIBLE);

                        if(isCreator > 0){
                            fabEdit.setVisibility(VISIBLE);
                        }else{
                            fabEdit.setVisibility(GONE);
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
        final String key = "jsonIndividualAssign" + USER_ID + USER_SUB_ACCOUNT_TYPE + 
                ASSIGN_GET_INDIVIDUAL_ASSIGN_TASK + String.valueOf(assignTaskId);
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualAssignModel individualAssignModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualAssignObjectModel individualAssignObjectModel = mGson.fromJson(response, IndividualAssignObjectModel.class);
            error = individualAssignObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get assign task details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualAssignModel = individualAssignObjectModel.getIndividualAssignModel();
                if (individualAssignModel != null) {
                    /*Set model variables and call setView*/
                    assignTaskId = individualAssignModel.getAssignTaskId();
                    hasImage = individualAssignModel.getHasImage();

                    assignImageLink = individualAssignModel.getImageLink();
                    isDeleted = individualAssignModel.getIsDeleted();
                    assignTitle = individualAssignModel.getTitle();
                    assignDescription = individualAssignModel.getDescription();
                    assignAbb = individualAssignModel.getAbb();

                    isExpired = individualAssignModel.getIsExpired();
                    isLive = individualAssignModel.getIsLive();
                    isClosed = individualAssignModel.getIsClosed();
                    hasSteps = individualAssignModel.getHasSteps();

                    assignStartDate = individualAssignModel.getAssignTaskStartDate();
                    assignStartTime = individualAssignModel.getAssignTaskStartTime();
                    assignEndDate = individualAssignModel.getAssignTaskExpiryDate();
                    assignEndTime = individualAssignModel.getAssignTaskExpiryTime();

                    createdByUserName = individualAssignModel.getCreatedByUserName();
                    createdByUserHasImage = individualAssignModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualAssignModel.getCreatedByUserImageLink();
                    createdByUserAbb = individualAssignModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualAssignModel.getCreatedByUserSubAccountType();
                    isCreator = individualAssignModel.getIsCreator();

                    dateCreated = individualAssignModel.getDateCreated();
                    dateModified = individualAssignModel.getDateModified();
                    numberOfSteps = individualAssignModel.getNumberOfSteps();
                    numberOfCompletedSteps = individualAssignModel.getNumberOfCompletedSteps();
                    numberOfPeople = individualAssignModel.getNumberOfPeople();

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get assign task details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get assign task details. Please try again", "info");
            progressDialog.dismiss();
            finish();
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Timber.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Timber.d(TAG, "In Activity Result Okay");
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
                    Timber.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    assignImageLink = data.getStringExtra("file_path");
                    if (assignImageLink != null) {
                        if (assignImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(assignImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(assignImageLink)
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
                            ActivityCompat.requestPermissions(CreateEditViewAssignActivity.this,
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
        uCrop.start(CreateEditViewAssignActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String assignTitleForFileTemp = "assign_"+String.valueOf(assignTaskId)+"_"+editTextTitle.getText().toString();
            String assignTitleForFile = assignTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            AyaRealtimeNode databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("assign");
            String fileName = "record_assign_image_userId_" + String.valueOf(USER_ID) + "_" + assignTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewAssignActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewAssignActivity");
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
            cardViewAssignDateTime.setVisibility(VISIBLE);

            cardViewStatus.setVisibility(GONE);
            cardViewClose.setVisibility(GONE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            fabMenu.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewAssignDateTime.setVisibility(VISIBLE);
            cardViewClose.setVisibility(VISIBLE);
            cardViewStatus.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            if(isCreator > 0){
                fabEdit.setVisibility(VISIBLE);
            }else{
                fabEdit.setVisibility(GONE);
            }
            fabMenu.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasSteps.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutAssignStartDate.setEnabled(true);
            textInputLayoutAssignStartTime.setEnabled(true);
            textInputLayoutAssignEndDate.setEnabled(true);
            textInputLayoutAssignEndTime.setEnabled(true);
            
            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextAssignStartDate.setEnabled(true);
            editTextAssignStartTime.setEnabled(true);
            editTextAssignEndDate.setEnabled(true);
            editTextAssignEndTime.setEnabled(true);
            
            buttonClose.setEnabled(true);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context, 
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));

            imageViewImage.setEnabled(true);
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasSteps.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutAssignStartDate.setEnabled(false);
            textInputLayoutAssignStartTime.setEnabled(false);
            textInputLayoutAssignEndDate.setEnabled(false);
            textInputLayoutAssignEndTime.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextAssignStartDate.setEnabled(false);
            editTextAssignStartTime.setEnabled(false);
            editTextAssignEndDate.setEnabled(false);
            editTextAssignEndTime.setEnabled(false);

            buttonClose.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));

            imageViewImage.setEnabled(false);
        }

        textViewActivityTitle.setText(activityTitle);

        if (!assignTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(assignTitle);
        }

        if (!assignTitle.equalsIgnoreCase("")) {
            editTextAbb.setText(assignTitle);
        }

        if (!assignDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(assignDescription);
        }

        if (!assignStartDate.equalsIgnoreCase("")) {
            editTextAssignStartDate.setText(assignStartDate);
        }

        if (!assignStartTime.equalsIgnoreCase("")) {
            editTextAssignStartTime.setText(assignStartTime);
        }

        if (!assignEndDate.equalsIgnoreCase("")) {
            editTextAssignEndDate.setText(assignEndDate);
        }

        if (!assignEndTime.equalsIgnoreCase("")) {
            editTextAssignEndTime.setText(assignEndTime);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(hasSteps > 0){
            checkBoxHasSteps.setChecked(true);
        }else{
            checkBoxHasSteps.setChecked(false);
        }

        if(hasImage > 0){
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        }else{
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }


        if(isClosed > 0){
            textViewStatus.setText("Status - Task is closed");
            buttonClose.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorRed));
            buttonClose.setText("CLOSED");
        }else if(isExpired > 0){
            textViewStatus.setText("Status - Task has expired. Please close it.");
            buttonClose.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorWarning));
            buttonClose.setText("CLOSE");
        }else if(isLive > 0){
            textViewStatus.setText("Status - Task is active and live");
            buttonClose.setBackgroundColor(ContextCompat.getColor(context,R.color.GuestColorAccent));
            buttonClose.setText("CLOSE");
        }else{
            textViewStatus.setText("Status - Task has not yet been assigned");
            buttonClose.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorButtonSelect));
            buttonClose.setText("CLOSE");
        }

        textViewStatus.setTypeface(mTypefaceHeading);
        textViewStatus.setTextColor(ContextCompat.getColor(textViewStatus.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewNumberOfPeople.setText("Number of people - "+String.valueOf(numberOfPeople));
        textViewNumberOfPeople.setTypeface(mTypefaceHeading);
        textViewNumberOfPeople.setTextColor(ContextCompat.getColor(textViewNumberOfPeople.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewNumberOfSteps.setTypeface(mTypefaceHeading);
        textViewNumberOfSteps.setTextColor(ContextCompat.getColor(textViewNumberOfSteps.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewNumberOfCompletedSteps.setTypeface(mTypefaceHeading);
        textViewNumberOfCompletedSteps.setTextColor(ContextCompat.getColor(textViewNumberOfCompletedSteps.getContext(),
                ColorProvider.ColorPrimaryText()));

        textView0.setTypeface(mTypefaceSubHeading);
        textView0.setTextColor(ContextCompat.getColor(textViewStatus.getContext(),
                ColorProvider.ColorPrimaryText()));

        textView100.setTypeface(mTypefaceSubHeading);
        textView100.setTextColor(ContextCompat.getColor(textView100.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(hasSteps > 0){
            textViewNumberOfSteps.setText("Number of steps - "+String.valueOf(numberOfSteps));
            textViewNumberOfCompletedSteps.setText("Number of completed steps - "+String.valueOf(numberOfCompletedSteps));

            animateHorizontalProgressBar.setMax(numberOfSteps);
            animateHorizontalProgressBar.setProgress(numberOfCompletedSteps);

            textViewNumberOfSteps.setVisibility(VISIBLE);
            textViewNumberOfCompletedSteps.setVisibility(VISIBLE);
            animateHorizontalProgressBar.setVisibility(VISIBLE);
            textView0.setVisibility(VISIBLE);
            textView100.setVisibility(VISIBLE);
        }else{
            textViewNumberOfSteps.setVisibility(GONE);
            textViewNumberOfCompletedSteps.setVisibility(GONE);
            animateHorizontalProgressBar.setVisibility(GONE);
            textView0.setVisibility(GONE);
            textView100.setVisibility(GONE);
        }

        /*Image Code*/
        if (hasImage > 0) {
            if (assignImageLink != null) {
                if (assignImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(assignImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(assignImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewImage.getContext()).clear(
                        imageViewImage.getRootView());
                imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        } else {
            imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if(hasSteps > 0){
            animateHorizontalProgressBar.setMax(numberOfSteps);
            animateHorizontalProgressBar.setProgress(numberOfCompletedSteps);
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

        textViewCreatedByDateTag.setText(dateModified);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(dateCreated);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(isCreator == 1){
            if(isClosed == 0){
                if(isLive == 1 && isExpired == 0){
                    buttonClose.setEnabled(true);
                }else if(isLive == 0 && isExpired == 1){
                    buttonClose.setEnabled(true);
                }
            }
        }
    }
}
