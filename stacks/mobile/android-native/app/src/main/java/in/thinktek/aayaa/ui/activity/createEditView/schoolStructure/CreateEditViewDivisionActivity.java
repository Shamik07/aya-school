package in.thinktek.aayaa.ui.activity.createEditView.schoolStructure;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.DIVISION_CREATE_UPDATE_DIVISION;
import static in.thinktek.aayaa.tools.AppConstants.DIVISION_INDIVIDUAL_DIVISION;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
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
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.ServerValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualDivisionModel;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualDivisionObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.DivisionMonitorsListActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.viewpager.VideoLectureQuizGroupsActivity;
import timber.log.Timber;

public class CreateEditViewDivisionActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewDivisionActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag,textViewClassTag,textViewAbbClass,textViewClassTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails, cardViewDelete, cardViewCreatedBy,
            cardViewClass;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails,linearLayoutMainCreatedBy,
            linearLayoutMainClass;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabDivisionMonitors, fabQuizGroups;
    private CheckBox checkBoxHasImage,checkBoxDelete;
    private RelativeLayout relativeLayoutImage,relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy,relativeLayoutImageMainClass,
            relativeLayoutOuterCircleImageViewClass, relativeLayoutInnerTextViewClass;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView,circleImageViewPicCreatedBy,circleImageViewPicClass;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutAbb, textInputLayoutDescription;
    private EditText editTextTitle, editTextAbb, editTextDescription;
    private int divisionHasImage = 0,isDeleted = 0;
    private String divisionImageLink = "", divisionName = "", divisionAbb = "",  errorMessage = "";
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile, databaseReferenceFixedChats,
            databaseReferenceStudentChatRoom,databaseReferenceStudentChatRoomChat,databaseReferenceStudentChatRoomBody,
            databaseReferenceStudentChatRoomIsTyping,databaseReferenceStudentChatRoomTypingCount,
            databaseReferenceGuardianChatRoom,databaseReferenceGuardianChatRoomChat,databaseReferenceGuardianChatRoomBody,
            databaseReferenceGuardianChatRoomIsTyping,databaseReferenceGuardianChatRoomTypingCount;

    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false,
            classSelected = false, classTeacherSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_CLASS = 911;
    private static final int REQUEST_SELECT_CLASS_TEACHER = 432;
    private String type = "create",activityTitle,classImageLink = "",classTitle = "",
            classAbb = "",schoolName = "",schoolAbb = "",schoolImageLink = "",
            studentChatRoom = "",guardianChatRoom = "",divisionDescription = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectClass;
    int schoolDivId = 0, schoolClassId = 0,classHasImage = 0;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "", firebaseFirstMessageStudentChatId = "",
            firebaseFirstMessageGuardianChatId = "";
    int createdByHasImage = 0,schoolId = 0,schoolHasImage = 0,divisionMonitorSelected = 0,hasStudentChatRoom = 0
            ,hasGuardianChatRoom = 0,autoAttendance = 0,trackStudentLocationDuringSchoolHours = 0,hasLectureAttendance = 0
            ,sendDailyTimetableNotificationBeforeHours = 0,divisionMonitorsCanReviewNews = 0,
            rollNumbersBasedOnLastName = 0,guestSchoolId = 0, hasClassTeacher = 0;

    int classTeacherTeacherId = 0, classTeacherHasImage = 0, defaultAttendancePresent = 0;
    String classTeacherName = "", classTeacherImageLink = "", classTeacherAbb = "";

    CardView cardViewChatRoom;
    CheckBox checkBoxHasStudentChatRoom;
    CheckBox checkBoxHasGuardianChatRoom;
    CheckBox checkBoxAutoAttendance;
    CheckBox checkBoxTrackStudentLocationDuringSchoolHours;
    CheckBox checkBoxHasLectureAttendance;
    CheckBox checkBoxDivisionMonitorsCanReviewNews;
    CheckBox checkBoxRollNumberBasedOnLastName;
    CheckBox checkBoxDefaultAttendanceIsPresent;
    TextInputLayout textInputLayoutSendDailyTimetableNotificationBeforeHours;
    EditText editTextSendDailyTimetableNotificationBeforeHours;

    CardView cardViewClassTeacher;
    CheckBox checkBoxHasClassTeacher;
    LinearLayout linearLayoutMainHasClassTeacher;
    TextView textViewClassTeacherTag;
    LinearLayout linearLayoutMainClassTeacher;
    RelativeLayout relativeLayoutImageMainClassTeacher;
    RelativeLayout relativeLayoutOuterCircleImageViewClassTeacher;
    CircleImageView circleImageViewPicClassTeacher;
    RelativeLayout relativeLayoutInnerTextViewClassTeacher;
    TextView textViewAbbClassTeacher;
    TextView textViewClassTeacherTitle;
    Button buttonSelectClassTeacher;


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

        setContentView(R.layout.activity_create_edit_view_school_structure_division);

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

        cardViewClass = findViewById(R.id.card_view_class);
        textViewClassTag = findViewById(R.id.text_view_class_tag);
        linearLayoutMainClass = findViewById(R.id.linear_layout_main_class);
        relativeLayoutImageMainClass = findViewById(R.id.relative_layout_image_main_class);
        relativeLayoutOuterCircleImageViewClass = findViewById(R.id.relative_layout_outer_circle_image_view_class);
        circleImageViewPicClass = findViewById(R.id.circle_image_view_pic_class);
        relativeLayoutInnerTextViewClass = findViewById(R.id.relative_layout_inner_text_view_class);
        textViewAbbClass = findViewById(R.id.text_view_abb_class);
        textViewClassTitle = findViewById(R.id.text_view_class_title);
        buttonSelectClass = findViewById(R.id.button_select_class);

        cardViewChatRoom = findViewById(R.id.card_view_chat_room);
        checkBoxHasStudentChatRoom = findViewById(R.id.check_box_has_student_chat_room);
        checkBoxHasGuardianChatRoom = findViewById(R.id.check_box_has_guardian_chat_room);
        checkBoxAutoAttendance = findViewById(R.id.check_box_auto_attendance);
        checkBoxTrackStudentLocationDuringSchoolHours = findViewById(R.id.check_box_track_student_location_during_school_hours);
        checkBoxHasLectureAttendance = findViewById(R.id.check_box_has_lecture_attendance);
        checkBoxDivisionMonitorsCanReviewNews = findViewById(R.id.check_box_division_monitors_can_review_news);
        checkBoxRollNumberBasedOnLastName = findViewById(R.id.check_box_roll_numbers_based_on_last_name);
        checkBoxDefaultAttendanceIsPresent = findViewById(R.id.check_box_default_attendance_is_present);
        textInputLayoutSendDailyTimetableNotificationBeforeHours = findViewById(R.id.text_input_layout_send_daily_timetable_notification_before_hours);
        editTextSendDailyTimetableNotificationBeforeHours = findViewById(R.id.edit_text_send_daily_timetable_notification_before_hours);

        cardViewClassTeacher = findViewById(R.id.card_view_class_teacher);
        checkBoxHasClassTeacher = findViewById(R.id.check_box_has_class_teacher);
        linearLayoutMainHasClassTeacher = findViewById(R.id.linear_layout_has_class_teacher);
        textViewClassTeacherTag = findViewById(R.id.text_view_class_teacher_tag);
        linearLayoutMainClassTeacher = findViewById(R.id.linear_layout_main_class_teacher);
        relativeLayoutImageMainClassTeacher = findViewById(R.id.relative_layout_image_main_class_teacher);
        relativeLayoutOuterCircleImageViewClassTeacher = findViewById(R.id.relative_layout_outer_circle_image_view_class_teacher);
        circleImageViewPicClassTeacher = findViewById(R.id.circle_image_view_pic_class_teacher);
        relativeLayoutInnerTextViewClassTeacher = findViewById(R.id.relative_layout_inner_text_view_class_teacher);
        textViewAbbClassTeacher = findViewById(R.id.text_view_abb_class_teacher);
        textViewClassTeacherTitle = findViewById(R.id.text_view_class_teacher_title);
        buttonSelectClassTeacher = findViewById(R.id.button_select_class_teacher);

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
        fabDivisionMonitors = findViewById(R.id.fab_division_monitors);
        fabQuizGroups = findViewById(R.id.fab_quiz_groups);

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
        if (divisionHasImage == 0) {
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
            editTextTitle.setHint("Division title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Division title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Division abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Division abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Division description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Division description");
        }

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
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


        cardViewChatRoom.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasStudentChatRoom.setText("Division has a division wide student chat room");
        checkBoxHasStudentChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasStudentChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasStudentChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasStudentChatRoom = 1;
                } else {
                    hasStudentChatRoom = 0;
                }
            }
        });

        checkBoxHasGuardianChatRoom.setText("Division has a division wide parents/guardians chat room");
        checkBoxHasGuardianChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGuardianChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasGuardianChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasGuardianChatRoom = 1;
                } else {
                    hasGuardianChatRoom = 0;
                }
            }
        });

        checkBoxAutoAttendance.setText("Has auto attendance");
        checkBoxAutoAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxAutoAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxAutoAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    autoAttendance = 1;
                } else {
                    autoAttendance = 0;
                }
            }
        });

        checkBoxTrackStudentLocationDuringSchoolHours.setText("Track student location during school hours");
        checkBoxTrackStudentLocationDuringSchoolHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxTrackStudentLocationDuringSchoolHours.setTypeface(mTypefaceSubHeading);
        checkBoxTrackStudentLocationDuringSchoolHours.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    trackStudentLocationDuringSchoolHours = 1;
                } else {
                    trackStudentLocationDuringSchoolHours = 0;
                }
            }
        });

        checkBoxHasLectureAttendance.setText("Division has lecture attendance");
        checkBoxHasLectureAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasLectureAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxHasLectureAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasLectureAttendance = 1;
                } else {
                    hasLectureAttendance = 0;
                }
            }
        });

        checkBoxDivisionMonitorsCanReviewNews.setText("Division monitors can review news");
        checkBoxDivisionMonitorsCanReviewNews.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDivisionMonitorsCanReviewNews.setTypeface(mTypefaceSubHeading);
        checkBoxDivisionMonitorsCanReviewNews.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    divisionMonitorsCanReviewNews = 1;
                } else {
                    divisionMonitorsCanReviewNews = 0;
                }
            }
        });

        checkBoxRollNumberBasedOnLastName.setText("Roll numbers based on last name");
        checkBoxRollNumberBasedOnLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxRollNumberBasedOnLastName.setTypeface(mTypefaceSubHeading);
        checkBoxRollNumberBasedOnLastName.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    rollNumbersBasedOnLastName = 1;
                } else {
                    rollNumbersBasedOnLastName = 0;
                }
            }
        });

        checkBoxDefaultAttendanceIsPresent.setText("Default attendance is present");
        checkBoxDefaultAttendanceIsPresent.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDefaultAttendanceIsPresent.setTypeface(mTypefaceSubHeading);
        checkBoxDefaultAttendanceIsPresent.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    defaultAttendancePresent = 1;
                } else {
                    defaultAttendancePresent = 0;
                }
            }
        });

        textInputLayoutSendDailyTimetableNotificationBeforeHours.setCounterEnabled(true);
        textInputLayoutSendDailyTimetableNotificationBeforeHours.setErrorEnabled(true);
        textInputLayoutSendDailyTimetableNotificationBeforeHours.setCounterMaxLength(1);
        textInputLayoutSendDailyTimetableNotificationBeforeHours.setTypeface(mTypefaceHeading);

        editTextSendDailyTimetableNotificationBeforeHours.setTypeface(mTypefaceSubHeading);
        editTextSendDailyTimetableNotificationBeforeHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSendDailyTimetableNotificationBeforeHours.setHint("");
            editTextSendDailyTimetableNotificationBeforeHours.setHint("Send daily timetable notification before x number hours");
            editTextSendDailyTimetableNotificationBeforeHours.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSendDailyTimetableNotificationBeforeHours.setHint("");
            textInputLayoutSendDailyTimetableNotificationBeforeHours.setHint("Send daily timetable notification before x number hours");
        }

        cardViewClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectClass.setTypeface(mTypefaceHeading);
        buttonSelectClass.setBackgroundColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectClass.setTextColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorWhite));
        buttonSelectClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select class");
                intent.putExtra("select","class");
                intent.putExtra("type","school");
                intent.putExtra("id",SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_CLASS);
            }
        });

        cardViewClassTeacher.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassTeacherTag.setText("Class Teacher - ");
        textViewClassTeacherTag.setTypeface(mTypefaceHeading);
        textViewClassTeacherTag.setTextColor(ContextCompat.getColor(textViewClassTeacherTag.getContext(), ColorProvider.ColorPrimaryText()));
        textViewClassTeacherTitle.setTypeface(mTypefaceHeading);
        textViewClassTeacherTitle.setTextColor(ContextCompat.getColor(textViewClassTeacherTitle.getContext(), ColorProvider.ColorPrimary("Teacher")));
        checkBoxHasClassTeacher.setText("Has class teacher");
        checkBoxHasClassTeacher.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasClassTeacher.setTypeface(mTypefaceSubHeading);
        checkBoxHasClassTeacher.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasClassTeacher = 1;
                    AnimationHelper.expand(linearLayoutMainHasClassTeacher);
                    buttonSelectClassTeacher.setVisibility(VISIBLE);
                } else {
                    hasClassTeacher = 0;
                    AnimationHelper.collapse(linearLayoutMainHasClassTeacher);
                    buttonSelectClassTeacher.setVisibility(GONE);
                }
            }
        });

        buttonSelectClassTeacher.setTypeface(mTypefaceHeading);
        buttonSelectClassTeacher.setBackgroundColor(ContextCompat.getColor(buttonSelectClassTeacher.getContext(), R.color.ColorButtonSelect));
        buttonSelectClassTeacher.setTextColor(ContextCompat.getColor(buttonSelectClassTeacher.getContext(), R.color.ColorWhite));
        buttonSelectClassTeacher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select class teacher");
                intent.putExtra("select","teacher");
                intent.putExtra("type","division");
                intent.putExtra("id",schoolDivId);
                startActivityForResult(intent, REQUEST_SELECT_CLASS_TEACHER);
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
                        setSnackbar("Division title has to be less than 100 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Division title cannot be blank ", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Division abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Division abbreviation cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Division description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Division description cannot be blank", "alert");
                    }else if(editTextSendDailyTimetableNotificationBeforeHours.getText().length() > 1){
                        setSnackbar("Daily timetable notifications cannot be sent more than 9 hours", "alert");
                    }else if (editTextSendDailyTimetableNotificationBeforeHours.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Send daily timetable notification before x hours can't be blank", "alert");
                    }else if(divisionHasImage > 0 && divisionImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please an image for the division", "alert");
                    }else if (schoolClassId == 0){
                        setSnackbar("Please select a class", "alert");
                    }else if(!classSelected){
                        setSnackbar("Please select a class", "alert");
                    }else if(hasClassTeacher > 0 && !classTeacherSelected && classTeacherTeacherId == 0){
                        setSnackbar("Please select a class teacher", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewDivisionActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new division");
                            }else{
                                progressDialog.setTitle("Updating division");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            divisionName = editTextTitle.getText().toString();
                            divisionAbb = editTextAbb.getText().toString();
                            divisionDescription = editTextDescription.getText().toString();
                            sendDailyTimetableNotificationBeforeHours = Integer.parseInt(editTextSendDailyTimetableNotificationBeforeHours.getText().toString());

                            if(checkBoxHasImage.isChecked()){
                                divisionHasImage = 1;
                                divisionImageLink = divisionImageLink;
                            }else{
                                divisionHasImage = 0;
                                divisionImageLink = "";
                            }
                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if (type.equalsIgnoreCase("create")) {
                                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                guestSchoolId = sharedPreferences.getInt("user_guest_school_id",0);
                                databaseReferenceFixedChats = databaseReferenceMain.child("guest_school_id_"+String.valueOf(guestSchoolId))
                                        .child("chats").child("fixed_chats");

                                /*Student chat*/
                                studentChatRoom = databaseReferenceFixedChats.push().getKey();
                                databaseReferenceStudentChatRoom = databaseReferenceFixedChats.child(studentChatRoom);
                                databaseReferenceStudentChatRoomChat = databaseReferenceStudentChatRoom.child("chat");
                                databaseReferenceStudentChatRoomBody = databaseReferenceStudentChatRoom.child("body");
                                databaseReferenceStudentChatRoomIsTyping = databaseReferenceStudentChatRoomBody.child("is_typing");
                                databaseReferenceStudentChatRoomTypingCount = databaseReferenceStudentChatRoomIsTyping.child("typing_count");

                                firebaseFirstMessageStudentChatId = databaseReferenceStudentChatRoomChat.push().getKey();
                                String firstStudentChatMessage = "Hi ! This is an auto generated group consisting of all the students in your division " +divisionName+
                                        " .Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapStudent = new HashMap<String, Object>();
                                messageMapStudent.put("chatId", firebaseFirstMessageStudentChatId);
                                messageMapStudent.put("chatMessage", firstStudentChatMessage);
                                messageMapStudent.put("chatMessageType", "text");
                                messageMapStudent.put("chatUserId", USER_ID);
                                messageMapStudent.put("chatUserName", USER_NAME);
                                messageMapStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceStudentChatRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });

                                /*Guardian chat*/
                                guardianChatRoom = databaseReferenceFixedChats.push().getKey();
                                databaseReferenceGuardianChatRoom = databaseReferenceFixedChats.child(guardianChatRoom);
                                databaseReferenceGuardianChatRoomChat = databaseReferenceGuardianChatRoom.child("chat");
                                databaseReferenceGuardianChatRoomBody = databaseReferenceGuardianChatRoom.child("body");
                                databaseReferenceGuardianChatRoomIsTyping = databaseReferenceGuardianChatRoomBody.child("is_typing");
                                databaseReferenceGuardianChatRoomTypingCount = databaseReferenceGuardianChatRoomIsTyping.child("typing_count");

                                firebaseFirstMessageGuardianChatId = databaseReferenceGuardianChatRoomChat.push().getKey();
                                String firstGuardianChatMessage = "Hi ! This is an auto generated group consisting of all the parents/guardians in your ward's division " +divisionName+
                                        " .Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapGuardian = new HashMap<String, Object>();
                                messageMapGuardian.put("chatId", firebaseFirstMessageGuardianChatId);
                                messageMapGuardian.put("chatMessage", firstGuardianChatMessage);
                                messageMapGuardian.put("chatMessageType", "text");
                                messageMapGuardian.put("chatUserId", USER_ID);
                                messageMapGuardian.put("chatUserName", USER_NAME);
                                messageMapGuardian.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapGuardian.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapGuardian.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceGuardianChatRoomChat.push().setValue(messageMapGuardian, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + DIVISION_CREATE_UPDATE_DIVISION;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response DIVISION_CREATE_UPDATE_DIVISION " + response);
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
                                                    setSnackbar("Division has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create division. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create division. Please try again","alert");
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
                                        params.put("div_name", divisionName);
                                        params.put("div_description", divisionDescription);
                                        params.put("div_has_image", String.valueOf(divisionHasImage));
                                        params.put("div_image_link", divisionImageLink);
                                        params.put("div_abb", divisionAbb);
                                        params.put("student_chat_room", studentChatRoom);
                                        params.put("guardian_chat_room", guardianChatRoom);
                                        params.put("has_student_chat_room", String.valueOf(hasStudentChatRoom));
                                        params.put("has_guardian_chat_room", String.valueOf(hasGuardianChatRoom));
                                        params.put("auto_attendance", String.valueOf(autoAttendance));
                                        params.put("track_student_location_during_school_hours", String.valueOf(trackStudentLocationDuringSchoolHours));
                                        params.put("has_lecture_attendance", String.valueOf(hasLectureAttendance));
                                        params.put("division_monitors_can_review_news", String.valueOf(divisionMonitorsCanReviewNews));
                                        params.put("send_daily_timetable_notification_before_hours", String.valueOf(sendDailyTimetableNotificationBeforeHours));
                                        params.put("roll_numbers_based_on_last_name", String.valueOf(rollNumbersBasedOnLastName));
                                        params.put("first_message_student_firebase_id", firebaseFirstMessageStudentChatId);
                                        params.put("first_message_guardian_firebase_id", firebaseFirstMessageGuardianChatId);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("school_class_id", String.valueOf(schoolClassId));
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("has_class_teacher", String.valueOf(hasClassTeacher));
                                        params.put("teacher_id", String.valueOf(classTeacherTeacherId));
                                        params.put("default_attendance_present", String.valueOf(defaultAttendancePresent));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "div_name " + divisionName);
                                        Log.d(TAG, "div_description " + divisionDescription);
                                        Log.d(TAG, "div_has_image " + String.valueOf(divisionHasImage));
                                        Log.d(TAG, "div_image_link " + divisionImageLink);
                                        Log.d(TAG, "div_abb " + divisionAbb);
                                        Log.d(TAG, "student_chat_room " + studentChatRoom);
                                        Log.d(TAG, "guardian_chat_room " + guardianChatRoom);
                                        Log.d(TAG, "has_student_chat_room " + String.valueOf(hasStudentChatRoom));
                                        Log.d(TAG, "has_guardian_chat_room " + String.valueOf(hasGuardianChatRoom));
                                        Log.d(TAG, "auto_attendance " + String.valueOf(autoAttendance));
                                        Log.d(TAG, "track_student_location_during_school_hours " + String.valueOf(trackStudentLocationDuringSchoolHours));
                                        Log.d(TAG, "has_lecture_attendance " + String.valueOf(hasLectureAttendance));
                                        Log.d(TAG, "division_monitors_can_review_news " + String.valueOf(divisionMonitorsCanReviewNews));
                                        Log.d(TAG, "send_daily_timetable_notification_before_hours " + String.valueOf(sendDailyTimetableNotificationBeforeHours));
                                        Log.d(TAG, "roll_numbers_based_on_last_name " + String.valueOf(rollNumbersBasedOnLastName));
                                        Log.d(TAG, "first_message_student_firebase_id " + firebaseFirstMessageStudentChatId);
                                        Log.d(TAG, "first_message_guardian_firebase_id " + firebaseFirstMessageGuardianChatId);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "has_class_teacher " + String.valueOf(hasClassTeacher));
                                        Log.d(TAG, "teacher_id " + String.valueOf(classTeacherTeacherId));
                                        Log.d(TAG, "default_attendance_present " + String.valueOf(defaultAttendancePresent));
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
                                        Log.d(TAG, "Response DIVISION_CREATE_UPDATE_DIVISION " + response);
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
                                                    setSnackbar("Division has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create division. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create division. Please try again","alert");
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
                                        params.put("div_name", divisionName);
                                        params.put("div_description", divisionDescription);
                                        params.put("div_has_image", String.valueOf(divisionHasImage));
                                        params.put("div_image_link", divisionImageLink);
                                        params.put("div_abb", divisionAbb);
                                        params.put("student_chat_room", studentChatRoom);
                                        params.put("guardian_chat_room", guardianChatRoom);
                                        params.put("has_student_chat_room", String.valueOf(hasStudentChatRoom));
                                        params.put("has_guardian_chat_room", String.valueOf(hasGuardianChatRoom));
                                        params.put("auto_attendance", String.valueOf(autoAttendance));
                                        params.put("track_student_location_during_school_hours", String.valueOf(trackStudentLocationDuringSchoolHours));
                                        params.put("has_lecture_attendance", String.valueOf(hasLectureAttendance));
                                        params.put("division_monitors_can_review_news", String.valueOf(divisionMonitorsCanReviewNews));
                                        params.put("send_daily_timetable_notification_before_hours", String.valueOf(sendDailyTimetableNotificationBeforeHours));
                                        params.put("roll_numbers_based_on_last_name", String.valueOf(rollNumbersBasedOnLastName));
                                        params.put("first_message_student_firebase_id", firebaseFirstMessageStudentChatId);
                                        params.put("first_message_guardian_firebase_id", firebaseFirstMessageGuardianChatId);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("school_class_id", String.valueOf(schoolClassId));
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("has_class_teacher", String.valueOf(hasClassTeacher));
                                        params.put("teacher_id", String.valueOf(classTeacherTeacherId));
                                        params.put("default_attendance_present", String.valueOf(defaultAttendancePresent));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "div_name " + divisionName);
                                        Log.d(TAG, "div_description " + divisionDescription);
                                        Log.d(TAG, "div_has_image " + String.valueOf(divisionHasImage));
                                        Log.d(TAG, "div_image_link " + divisionImageLink);
                                        Log.d(TAG, "div_abb " + divisionAbb);
                                        Log.d(TAG, "student_chat_room " + studentChatRoom);
                                        Log.d(TAG, "guardian_chat_room " + guardianChatRoom);
                                        Log.d(TAG, "has_student_chat_room " + String.valueOf(hasStudentChatRoom));
                                        Log.d(TAG, "has_guardian_chat_room " + String.valueOf(hasGuardianChatRoom));
                                        Log.d(TAG, "auto_attendance " + String.valueOf(autoAttendance));
                                        Log.d(TAG, "track_student_location_during_school_hours " + String.valueOf(trackStudentLocationDuringSchoolHours));
                                        Log.d(TAG, "has_lecture_attendance " + String.valueOf(hasLectureAttendance));
                                        Log.d(TAG, "division_monitors_can_review_news " + String.valueOf(divisionMonitorsCanReviewNews));
                                        Log.d(TAG, "send_daily_timetable_notification_before_hours " + String.valueOf(sendDailyTimetableNotificationBeforeHours));
                                        Log.d(TAG, "roll_numbers_based_on_last_name " + String.valueOf(rollNumbersBasedOnLastName));
                                        Log.d(TAG, "first_message_student_firebase_id " + firebaseFirstMessageStudentChatId);
                                        Log.d(TAG, "first_message_guardian_firebase_id " + firebaseFirstMessageGuardianChatId);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "has_class_teacher " + String.valueOf(hasClassTeacher));
                                        Log.d(TAG, "teacher_id " + String.valueOf(classTeacherTeacherId));
                                        Log.d(TAG, "default_attendance_present " + String.valueOf(defaultAttendancePresent));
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
                    if(!type.equalsIgnoreCase("create")){
                        fabDivisionMonitors.setVisibility(VISIBLE);
                        fabQuizGroups.setVisibility(VISIBLE);
                    }
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                    fabDivisionMonitors.setVisibility(GONE);
                    fabQuizGroups.setVisibility(GONE);
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });


        fabDivisionMonitors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), DivisionMonitorsListActivity.class);
                launchNewIntent.putExtra("activity_title","Division monitors - "+divisionName);
                launchNewIntent.putExtra("school_div_id",schoolDivId);
                launchNewIntent.putExtra("division_name",divisionName);
                launchNewIntent.putExtra("division_abb",divisionAbb);
                launchNewIntent.putExtra("division_has_image",divisionHasImage);
                launchNewIntent.putExtra("division_image_link",divisionImageLink);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        fabQuizGroups.hide();
        fabQuizGroups.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Student")));
        fabQuizGroups.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Timber.tag(TAG).d("Make groups for video lecture CLICKED");
                /*TODO Make groups for video lecture*/
                Intent launchNewIntent = new Intent(view.getContext(),
                        VideoLectureQuizGroupsActivity.class);
                launchNewIntent.putExtra("session_id", 0);
                launchNewIntent.putExtra("school_div_id", schoolDivId);
                launchNewIntent.putExtra("pager_position", 0);
                launchNewIntent.putExtra("activity_title", "Video lecture quiz groups for " + divisionName);
            }
        });


        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create a division";
        }else{
            /*Get individual division*/
            schoolDivId = getIntent().getIntExtra("school_div_id",0);
            divisionName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ divisionName;
            if(schoolDivId > 0){
                progressDialog = new ProgressDialog(CreateEditViewDivisionActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching division details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + DIVISION_INDIVIDUAL_DIVISION;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(General.isOnline()){
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response DIVISION_INDIVIDUAL_DIVISION " + response);
                                performOnResponseMethod(response,context);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                setSnackbar("Unable to get division details. Please try again","info");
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

                                params.put("school_div_id", String.valueOf(schoolDivId));
                                Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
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
                                Log.d(TAG, "Response DIVISION_INDIVIDUAL_DIVISION " + response);
                                performOnResponseMethod(response,context);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                setSnackbar("Unable to get division details. Please try again","info");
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

                                params.put("school_div_id", String.valueOf(schoolDivId));
                                Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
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
                    fabDivisionMonitors.setVisibility(GONE);
                    fabQuizGroups.setVisibility(GONE);
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.setVisibility(GONE);
                        fabDivisionMonitors.setVisibility(GONE);
                        fabQuizGroups.setVisibility(GONE);
                    }else{
                        fabEdit.setVisibility(VISIBLE);
                        if(canEdit){
                            fabDivisionMonitors.setVisibility(GONE);
                            fabQuizGroups.setVisibility(GONE);
                        }else{
                            fabDivisionMonitors.setVisibility(VISIBLE);
                            fabQuizGroups.setVisibility(VISIBLE);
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
        IndividualDivisionModel individualDivisionModel;

        if (!response.isEmpty()) {
            IndividualDivisionObjectModel individualDivisionObjectModel = mGson.fromJson(response, IndividualDivisionObjectModel.class);
            error = individualDivisionObjectModel.isError();
            if(error){
                setSnackbar("Unable to get division details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualDivisionModel = individualDivisionObjectModel.getIndividualDivisionModel();
                if(individualDivisionModel != null){
                    /*Set model variables and call setView*/
                    divisionName = individualDivisionModel.getDivName();
                    divisionDescription = individualDivisionModel.getDivDescription();
                    divisionAbb = individualDivisionModel.getDivAbb();
                    divisionHasImage = individualDivisionModel.getDivHasImage();
                    divisionImageLink = individualDivisionModel.getDivImageLink();

                    schoolId = individualDivisionModel.getSchoolId();
                    schoolName = individualDivisionModel.getSchoolName();
                    schoolAbb = individualDivisionModel.getSchoolAbb();
                    schoolHasImage = individualDivisionModel.getSchoolHasImage();
                    schoolImageLink = individualDivisionModel.getSchoolImageLink();

                    divisionMonitorSelected = individualDivisionModel.getDivisionMonitorSelected();

                    hasStudentChatRoom = individualDivisionModel.getHasStudentChatRoom();
                    hasGuardianChatRoom = individualDivisionModel.getHasGuardianChatRoom();
                    autoAttendance = individualDivisionModel.getAutoAttendance();
                    trackStudentLocationDuringSchoolHours = individualDivisionModel.getTrackStudentLocationDuringSchoolHours();
                    hasLectureAttendance = individualDivisionModel.getHasLectureAttendance();
                    sendDailyTimetableNotificationBeforeHours = individualDivisionModel.getSendDailyTimetableNotificationBeforeHours();
                    divisionMonitorsCanReviewNews = individualDivisionModel.getDivisionMonitorsCanReviewNews();
                    rollNumbersBasedOnLastName = individualDivisionModel.getRollNumbersBasedOnLastName();

                    isDeleted = individualDivisionModel.getIsDeleted();
                    createdByName = individualDivisionModel.getCreatedByUserName();
                    createdByHasImage = individualDivisionModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualDivisionModel.getCreatedByUserImageLink();
                    createdByAbb = individualDivisionModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualDivisionModel.getCreatedByUserSubAccountType();
                    createdByDate = individualDivisionModel.getDateCreated();
                    createdByDateTag = individualDivisionModel.getDateModified();

                    schoolClassId = individualDivisionModel.getSchoolClassId();
                    classTitle = individualDivisionModel.getClassName();
                    classAbb = individualDivisionModel.getClassAbb();
                    classHasImage = individualDivisionModel.getClassHasImage();
                    classImageLink = individualDivisionModel.getClassImageLink();
                    defaultAttendancePresent = individualDivisionModel.getDefaultAttendancePresent();

                    int tempClassTeacherSelected = individualDivisionModel.getClassTeacherSelected();
                    if(tempClassTeacherSelected > 0){
                        classTeacherSelected = true;
                        classTeacherTeacherId = individualDivisionModel.getClassTeacherTeacherId();
                        classTeacherName = individualDivisionModel.getClassTeacherName();
                        classTeacherAbb = individualDivisionModel.getClassTeacherAbb();
                        classTeacherHasImage = individualDivisionModel.getClassTeacherHasImage();
                        classTeacherImageLink = individualDivisionModel.getClassTeacherImageLink();
                        hasClassTeacher = 1;
                    }else{
                        classTeacherSelected = false;
                        hasClassTeacher = 0;
                    }

                    Log.d(TAG, "createdByUserImageLink " + createdByUserImageLink);

                    if(schoolClassId != 0){
                        classSelected = true;
                    }else{
                        classSelected = false;
                    }
                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get division details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get division details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewChatRoom.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            cardViewClassTeacher.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            fabDivisionMonitors.setVisibility(GONE);
            fabQuizGroups.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewChatRoom.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            cardViewClassTeacher.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasStudentChatRoom.setEnabled(true);
            checkBoxHasGuardianChatRoom.setEnabled(true);
            checkBoxAutoAttendance.setEnabled(true);
            checkBoxTrackStudentLocationDuringSchoolHours.setEnabled(true);
            checkBoxHasLectureAttendance.setEnabled(true);
            checkBoxDivisionMonitorsCanReviewNews.setEnabled(true);
            checkBoxRollNumberBasedOnLastName.setEnabled(true);
            checkBoxHasClassTeacher.setEnabled(true);
            checkBoxDefaultAttendanceIsPresent.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutSendDailyTimetableNotificationBeforeHours.setEnabled(true);

            AnimationHelper.expand(buttonSelectClass);
            buttonSelectClass.setEnabled(true);

            AnimationHelper.expand(buttonSelectClassTeacher);
            buttonSelectClassTeacher.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextSendDailyTimetableNotificationBeforeHours.setEnabled(true);

            circleImageView.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasStudentChatRoom.setEnabled(false);
            checkBoxHasGuardianChatRoom.setEnabled(false);
            checkBoxAutoAttendance.setEnabled(false);
            checkBoxTrackStudentLocationDuringSchoolHours.setEnabled(false);
            checkBoxHasLectureAttendance.setEnabled(false);
            checkBoxDivisionMonitorsCanReviewNews.setEnabled(false);
            checkBoxRollNumberBasedOnLastName.setEnabled(false);
            checkBoxHasClassTeacher.setEnabled(false);
            checkBoxDefaultAttendanceIsPresent.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutSendDailyTimetableNotificationBeforeHours.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClass);
            buttonSelectClass.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClassTeacher);
            buttonSelectClassTeacher.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextSendDailyTimetableNotificationBeforeHours.setEnabled(false);

            circleImageView.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!divisionName.equalsIgnoreCase("")) {
            editTextTitle.setText(divisionName);
        }

        if (!divisionAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(divisionAbb);
        }

        if (!divisionDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(divisionDescription);
        }

        if (sendDailyTimetableNotificationBeforeHours != 0) {
            editTextSendDailyTimetableNotificationBeforeHours.setText(String.valueOf(sendDailyTimetableNotificationBeforeHours));
        }

        if(divisionHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(classSelected){
            AnimationHelper.expand(linearLayoutMainClass);
            buttonSelectClass.setText("Change class");
        }else{
            AnimationHelper.collapse(linearLayoutMainClass);
        }

        if(classTeacherSelected){
            AnimationHelper.expand(linearLayoutMainClassTeacher);
            buttonSelectClassTeacher.setText("Change class teacher");
        }else{
            AnimationHelper.collapse(linearLayoutMainClassTeacher);
            buttonSelectClassTeacher.setText("Select class teacher");
        }

        if(hasStudentChatRoom > 0){
            checkBoxHasStudentChatRoom.setChecked(true);
        }else{
            checkBoxHasStudentChatRoom.setChecked(false);
        }

        if(hasGuardianChatRoom > 0){
            checkBoxHasGuardianChatRoom.setChecked(true);
        }else{
            checkBoxHasGuardianChatRoom.setChecked(false);
        }

        if(autoAttendance > 0){
            checkBoxAutoAttendance.setChecked(true);
        }else{
            checkBoxAutoAttendance.setChecked(false);
        }

        if(trackStudentLocationDuringSchoolHours > 0){
            checkBoxTrackStudentLocationDuringSchoolHours.setChecked(true);
        }else{
            checkBoxTrackStudentLocationDuringSchoolHours.setChecked(false);
        }

        if(hasLectureAttendance > 0){
            checkBoxHasLectureAttendance.setChecked(true);
        }else{
            checkBoxHasLectureAttendance.setChecked(false);
        }

        if(divisionMonitorsCanReviewNews > 0){
            checkBoxDivisionMonitorsCanReviewNews.setChecked(true);
        }else{
            checkBoxDivisionMonitorsCanReviewNews.setChecked(false);
        }

        if(rollNumbersBasedOnLastName > 0){
            checkBoxRollNumberBasedOnLastName.setChecked(true);
        }else{
            checkBoxRollNumberBasedOnLastName.setChecked(false);
        }

        if(defaultAttendancePresent > 0){
            checkBoxDefaultAttendanceIsPresent.setChecked(true);
        }else{
            checkBoxDefaultAttendanceIsPresent.setChecked(false);
        }

        if(hasClassTeacher > 0){
            checkBoxHasClassTeacher.setChecked(true);
            buttonSelectClassTeacher.setVisibility(VISIBLE);
            AnimationHelper.expand(linearLayoutMainHasClassTeacher);
        }else{
            checkBoxHasClassTeacher.setChecked(false);
            buttonSelectClassTeacher.setVisibility(GONE);
            AnimationHelper.collapse(linearLayoutMainHasClassTeacher);
        }

        /*Circle Image Code*/
        if (divisionHasImage > 0) {
            if (divisionImageLink != null) {
                if (divisionImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(divisionImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(divisionImageLink)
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

        textViewClassTag.setText("Class - ");
        textViewClassTag.setTypeface(mTypefaceHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(),ColorProvider.ColorPrimaryText()));

        if(classSelected){
            if(classHasImage > 0){
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.VISIBLE);
                circleImageViewPicClass.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewClass.setVisibility(View.GONE);
                textViewAbbClass.setVisibility(View.GONE);

                if (classImageLink != null) {
                    if (classImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicClass.getContext()).clear(
                            circleImageViewPicClass.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicClass.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicClass.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicClass.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.GONE);
                circleImageViewPicClass.setVisibility(View.GONE);

                relativeLayoutInnerTextViewClass.setVisibility(View.VISIBLE);
                textViewAbbClass.setVisibility(View.VISIBLE);

                textViewAbbClass.setText(classAbb);
                textViewAbbClass.setTypeface(mTypefaceHeading);
                textViewAbbClass.setTextColor(ContextCompat.getColor(textViewAbbClass.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewClass.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClass.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbClass.setBackground(ContextCompat.getDrawable(textViewAbbClass.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewClassTitle.setText(classTitle);
            textViewClassTitle.setTypeface(mTypefaceHeading);
            textViewClassTitle.setTextColor(ContextCompat.getColor(textViewClassTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewClassTeacherTag.setText("Class teacher - ");
        textViewClassTeacherTag.setTypeface(mTypefaceHeading);
        textViewClassTeacherTag.setTextColor(ContextCompat.getColor(textViewClassTeacherTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        if(classTeacherSelected){
            if(classTeacherHasImage > 0){
                relativeLayoutOuterCircleImageViewClassTeacher.setVisibility(View.VISIBLE);
                circleImageViewPicClassTeacher.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewClassTeacher.setVisibility(View.GONE);
                textViewAbbClassTeacher.setVisibility(View.GONE);

                if (classTeacherImageLink != null) {
                    if (classTeacherImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(classTeacherImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClassTeacher);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(classTeacherImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClassTeacher);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicClassTeacher.getContext()).clear(
                            circleImageViewPicClassTeacher.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicClassTeacher.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicClassTeacher.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Teacher")));
                circleImageViewPicClassTeacher.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewClassTeacher.setVisibility(View.GONE);
                circleImageViewPicClassTeacher.setVisibility(View.GONE);

                relativeLayoutInnerTextViewClassTeacher.setVisibility(View.VISIBLE);
                textViewAbbClassTeacher.setVisibility(View.VISIBLE);

                textViewAbbClassTeacher.setText(classTeacherAbb);
                textViewAbbClassTeacher.setTypeface(mTypefaceHeading);
                textViewAbbClassTeacher.setTextColor(ContextCompat.getColor(textViewAbbClassTeacher.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewClassTeacher.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClassTeacher.getContext(),
                        CircleProvider.ColorDark("Teacher")));
                textViewAbbClassTeacher.setBackground(ContextCompat.getDrawable(textViewAbbClassTeacher.getContext(),
                        CircleProvider.ColorPrimary("Teacher")));
            }

            textViewClassTeacherTitle.setText(classTeacherName);
            textViewClassTeacherTitle.setTypeface(mTypefaceHeading);
            textViewClassTeacherTitle.setTextColor(ContextCompat.getColor(textViewClassTeacherTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                            ActivityCompat.requestPermissions(CreateEditViewDivisionActivity.this,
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
                    divisionImageLink = data.getStringExtra("file_path");

                    if (divisionImageLink != null) {
                        if (divisionImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(divisionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(divisionImageLink)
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

                case REQUEST_SELECT_CLASS:{
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id",0);
                    classTitle = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    classSelected = true;
                    setSnackbar("Class selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_CLASS_TEACHER:{
                    classTeacherImageLink = data.getStringExtra("select_image_link");
                    classTeacherHasImage = data.getIntExtra("select_has_image", 0);
                    classTeacherTeacherId = data.getIntExtra("select_id",0);
                    classTeacherName = data.getStringExtra("select_title");
                    classTeacherAbb = data.getStringExtra("select_abb");
                    classTeacherSelected = true;
                    setSnackbar("Class teacher selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_CLASS){
                classSelected = false;
                setSnackbar("Failed to select class","alert");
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
        uCrop.start(CreateEditViewDivisionActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String divisionTitleForFileTemp = divisionName;
            String divisionTitleForFile = divisionTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("division");
            String fileName = "record_division_image_userId_" + String.valueOf(USER_ID) + "_" + divisionTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewDivisionActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewDivisionActivity");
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
