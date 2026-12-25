package in.thinktek.aayaa.ui.activity.createEditView.examSection.exam;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_CREATE_UPDATE_MAIN_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_GET_INDIVIDUAL_MAIN_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_NOTIFY_CLASS_TEACHER_MAIN_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_NOTIFY_MAIN_EXAM;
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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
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
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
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
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualMainExamModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualMainExamObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.examSection.ExamMainListOfExamsActivity;

public class CreateEditViewExamMainActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewExamMainActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,
            textViewCreatedByName,textViewCreatedByDate, textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabNotify, fabNotifyClassTeacher, fabExamsList;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int  isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true;
    private static final int REQUEST_SELECT_CLASS = 333;
    private static final int REQUEST_SELECT_DIVISION = 444;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "";
    int createdByHasImage = 0;

    private StorageReference storageReference;
    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    String mainExamTitle = "",mainExamAbb = "",mainExamDescription = "", mainExamImageLink = "";
    int passingPercentage = 0,examResultsUploaded = 0,examConducted = 0,notificationSent = 0,
            oneDayNotificationSent = 0,oneWeekNotificationSent = 0;
    int isPublic = 0, mainExamHasImage = 0,examMainId = 0;

    int awardAchievements = 0, firstPoints = 0, secondPoints = 0, thirdPoints = 0;
    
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
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;
    
    CardView cardViewMainExamDetails;
    TextView textViewMainExamDetailsTitle;
    CheckBox checkBoxIsPublic;
    TextInputLayout textInputLayoutPassingPercentage;
    EditText editTextPassingPercentage;

    CardView cardViewMainExamNotifications;
    TextView textViewMainExamNotificationsTitle;
    TextView textViewConductedTag;
    ImageView imageViewConducted;
    TextView textViewResultUploadedTag;
    ImageView imageViewResultUploaded;
    TextView textViewNotificationSentTag;
    ImageView imageViewNotificationSent;
    TextView textViewOneDayNotificationSentTag;
    ImageView imageViewOneDayNotificationSent;
    TextView textViewOneWeekNotificationSentTag;
    ImageView imageViewOneWeekNotificationSent;
    TextView textViewFromDate;
    TextView textViewToDate;

    CardView cardViewAwardAchievements;
    LinearLayout linearLayoutMainAwardAchievements;
    CheckBox checkBoxAwardAchievements;
    LinearLayout linearLayoutAwardAchievements;
    TextInputLayout textInputLayoutFirstPoints;
    EditText editTextFirstPoints;
    TextInputLayout textInputLayoutSecondPoints;
    EditText editTextSecondPoints;
    TextInputLayout textInputLayoutThirdPoints;
    EditText editTextThirdPoints;

    String className, classAbb, classImageLink;
    int classHasImage,schoolClassId = 0;
    boolean classSelected = false;
    CardView cardViewClass;
    TextView textViewClassTag;
    LinearLayout linearLayoutMainClass;
    RelativeLayout relativeLayoutImageMainClass;
    RelativeLayout relativeLayoutOuterCircleImageViewClass;
    CircleImageView circleImageViewPicClass;
    RelativeLayout relativeLayoutInnerTextViewClass;
    TextView textViewAbbClass;
    TextView textViewClassTitle;
    Button buttonSelectClass;

    String divisionName, divisionAbb, divisionImageLink;
    int divisionHasImage,schoolDivId = 0;
    boolean divisionSelected = false;
    CardView cardViewDivision;
    TextView textViewDivisionTag;
    LinearLayout linearLayoutMainDivision;
    RelativeLayout relativeLayoutImageMainDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewDivision;
    CircleImageView circleImageViewPicDivision;
    RelativeLayout relativeLayoutInnerTextViewDivision;
    TextView textViewAbbDivision;
    TextView textViewDivisionTitle;
    Button buttonSelectDivision;
    
    String mainExamStartDate = "", mainExamEndDate = "";
    Snackbar snackbar;

    int isCreator = 0;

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

        storageReference = FirebaseServiceAdapter.getStorageReference(this);
        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        setContentView(R.layout.activity_create_edit_view_exam_main);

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
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewMainExamDetails = findViewById(R.id.card_view_main_exam_details);
        textViewMainExamDetailsTitle = findViewById(R.id.text_view_main_exam_details_title);
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);
        textInputLayoutPassingPercentage = findViewById(R.id.text_input_layout_passing_percentage);
        editTextPassingPercentage = findViewById(R.id.edit_text_passing_percentage);

        cardViewMainExamNotifications = findViewById(R.id.card_view_main_exam_notifications);
        textViewMainExamNotificationsTitle = findViewById(R.id.text_view_main_exam_notifications_title);
        textViewConductedTag = findViewById(R.id.text_view_conducted_tag);
        imageViewConducted = findViewById(R.id.image_view_conducted);
        textViewResultUploadedTag = findViewById(R.id.text_view_result_uploaded_tag);
        imageViewResultUploaded = findViewById(R.id.image_view_result_uploaded);
        textViewNotificationSentTag = findViewById(R.id.text_view_notification_sent_tag);
        imageViewNotificationSent = findViewById(R.id.image_view_notification_sent);
        textViewOneDayNotificationSentTag = findViewById(R.id.text_view_one_day_notification_sent_tag);
        imageViewOneDayNotificationSent = findViewById(R.id.image_view_one_day_notification_sent);
        textViewOneWeekNotificationSentTag = findViewById(R.id.text_view_one_week_notification_sent_tag);
        imageViewOneWeekNotificationSent = findViewById(R.id.image_view_one_week_notification_sent);

        textViewFromDate = findViewById(R.id.text_view_from_date);
        textViewToDate = findViewById(R.id.text_view_to_date);

        cardViewAwardAchievements = findViewById(R.id.card_view_award_achievements);
        linearLayoutMainAwardAchievements = findViewById(R.id.linear_layout_main_award_achievements);
        checkBoxAwardAchievements = findViewById(R.id.check_box_award_achievements);
        linearLayoutAwardAchievements = findViewById(R.id.linear_layout_award_achievements);
        textInputLayoutFirstPoints = findViewById(R.id.text_input_layout_first_points);
        editTextFirstPoints = findViewById(R.id.edit_text_first_points);
        textInputLayoutSecondPoints = findViewById(R.id.text_input_layout_second_points);
        editTextSecondPoints = findViewById(R.id.edit_text_second_points);
        textInputLayoutThirdPoints = findViewById(R.id.text_input_layout_third_points);
        editTextThirdPoints = findViewById(R.id.edit_text_third_points);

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

        cardViewDivision = findViewById(R.id.card_view_division);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);
        buttonSelectDivision = findViewById(R.id.button_select_division);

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
        fabNotifyClassTeacher = findViewById(R.id.fab_notify_class_teacher);
        fabExamsList = findViewById(R.id.fab_exams_list);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if(type.equalsIgnoreCase("create")){
            changesMade = true;
            canEdit = true;
            isCreator = 1;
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
        if (mainExamHasImage == 0) {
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
                    mainExamHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    mainExamHasImage = 0;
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
            editTextTitle.setHint("Exam main title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Exam main title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceSubHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Exam main abb");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Exam main abb");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Exam main description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Exam main description");
        }

        textViewMainExamDetailsTitle.setText("Main exam details - ");
        textViewMainExamDetailsTitle.setTypeface(mTypefaceSubHeading);
        textViewMainExamDetailsTitle.setTextColor(ContextCompat.getColor(textViewMainExamDetailsTitle.getContext(), 
                ColorProvider.ColorSecondaryText()));

        checkBoxIsPublic.setText("Is public");
        checkBoxIsPublic.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPublic.setTypeface(mTypefaceHeading);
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

        textInputLayoutPassingPercentage.setCounterEnabled(true);
        textInputLayoutPassingPercentage.setErrorEnabled(true);
        textInputLayoutPassingPercentage.setCounterMaxLength(4);
        textInputLayoutPassingPercentage.setTypeface(mTypefaceHeading);

        editTextPassingPercentage.setTypeface(mTypefaceSubHeading);
        editTextPassingPercentage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPassingPercentage.setHint("");
            editTextPassingPercentage.setHint("Passing percentage");
            editTextPassingPercentage.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPassingPercentage.setHint("");
            textInputLayoutPassingPercentage.setHint("Passing percentage");
        }


        cardViewAwardAchievements.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (awardAchievements == 0) {
            AnimationHelper.collapse(linearLayoutAwardAchievements);
            checkBoxAwardAchievements.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutAwardAchievements);
            checkBoxAwardAchievements.setChecked(true);
        }

        checkBoxAwardAchievements.setText("Award achievements");
        checkBoxAwardAchievements.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxAwardAchievements.setTypeface(mTypefaceSubHeading);
        checkBoxAwardAchievements.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutAwardAchievements);
                    awardAchievements = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutAwardAchievements);
                    awardAchievements = 0;
                }
            }
        });

        textInputLayoutFirstPoints.setCounterEnabled(true);
        textInputLayoutFirstPoints.setErrorEnabled(true);
        textInputLayoutFirstPoints.setCounterMaxLength(5);
        textInputLayoutFirstPoints.setTypeface(mTypefaceHeading);

        editTextFirstPoints.setTypeface(mTypefaceHeading);
        editTextFirstPoints.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFirstPoints.setHint("");
            editTextFirstPoints.setHint("First rank points");
            editTextFirstPoints.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextFirstPoints.setHint("");
            textInputLayoutFirstPoints.setHint("First rank points");
        }

        textInputLayoutSecondPoints.setCounterEnabled(true);
        textInputLayoutSecondPoints.setErrorEnabled(true);
        textInputLayoutSecondPoints.setCounterMaxLength(5);
        textInputLayoutSecondPoints.setTypeface(mTypefaceHeading);

        editTextSecondPoints.setTypeface(mTypefaceHeading);
        editTextSecondPoints.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSecondPoints.setHint("");
            editTextSecondPoints.setHint("Second rank points");
            editTextSecondPoints.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSecondPoints.setHint("");
            textInputLayoutSecondPoints.setHint("Second rank points");
        }

        textInputLayoutThirdPoints.setCounterEnabled(true);
        textInputLayoutThirdPoints.setErrorEnabled(true);
        textInputLayoutThirdPoints.setCounterMaxLength(5);
        textInputLayoutThirdPoints.setTypeface(mTypefaceHeading);

        editTextThirdPoints.setTypeface(mTypefaceHeading);
        editTextThirdPoints.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutThirdPoints.setHint("");
            editTextThirdPoints.setHint("Third rank points");
            editTextThirdPoints.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextThirdPoints.setHint("");
            textInputLayoutThirdPoints.setHint("Third rank points");
        }


        cardViewMainExamNotifications.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewMainExamNotificationsTitle.setText("Main exam status -");
        textViewMainExamNotificationsTitle.setTypeface(mTypefaceHeading);
        textViewMainExamNotificationsTitle.setTextColor(ContextCompat.getColor(
                textViewMainExamNotificationsTitle.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewConductedTag.setText("All exams in main exam have been conducted - ");
        textViewConductedTag.setTypeface(mTypefaceHeading);
        textViewConductedTag.setTextColor(ContextCompat.getColor(textViewConductedTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        imageViewConducted.setImageDrawable(ContextCompat.getDrawable(imageViewConducted.getContext(),
                R.drawable.ic_request_denied_24dp));

        textViewResultUploadedTag.setText("All exam results in main exam have been uploaded - ");
        textViewResultUploadedTag.setTypeface(mTypefaceHeading);
        textViewResultUploadedTag.setTextColor(ContextCompat.getColor(textViewResultUploadedTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        imageViewResultUploaded.setImageDrawable(ContextCompat.getDrawable(imageViewResultUploaded.getContext(),
                R.drawable.ic_request_denied_24dp));

        textViewNotificationSentTag.setText("Notification sent - ");
        textViewNotificationSentTag.setTypeface(mTypefaceHeading);
        textViewNotificationSentTag.setTextColor(ContextCompat.getColor(textViewNotificationSentTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        imageViewNotificationSent.setImageDrawable(ContextCompat.getDrawable(imageViewNotificationSent.getContext(),
                R.drawable.ic_request_denied_24dp));

        textViewOneDayNotificationSentTag.setText("One day notification sent - ");
        textViewOneDayNotificationSentTag.setTypeface(mTypefaceHeading);
        textViewOneDayNotificationSentTag.setTextColor(ContextCompat.getColor(textViewOneDayNotificationSentTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        imageViewOneDayNotificationSent.setImageDrawable(ContextCompat.getDrawable(imageViewOneDayNotificationSent.getContext(),
                R.drawable.ic_request_denied_24dp));

        textViewOneWeekNotificationSentTag.setText("One week notification sent - ");
        textViewOneWeekNotificationSentTag.setTypeface(mTypefaceHeading);
        textViewOneWeekNotificationSentTag.setTextColor(ContextCompat.getColor(textViewOneWeekNotificationSentTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        imageViewOneWeekNotificationSent.setImageDrawable(ContextCompat.getDrawable(imageViewOneWeekNotificationSent.getContext(),
                R.drawable.ic_request_denied_24dp));

        textViewFromDate.setText("From - ");
        textViewFromDate.setTypeface(mTypefaceHeading);
        textViewFromDate.setTextColor(ContextCompat.getColor(textViewFromDate.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewToDate.setText("To - ");
        textViewToDate.setTypeface(mTypefaceHeading);
        textViewToDate.setTextColor(ContextCompat.getColor(textViewToDate.getContext(),
                ColorProvider.ColorPrimaryText()));

        cardViewClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassTag.setText("Class -");
        textViewClassTag.setTypeface(mTypefaceHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectClass.setTypeface(mTypefaceHeading);
        buttonSelectClass.setBackgroundColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectClass.setTextColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorWhite));
        buttonSelectClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select class");
                intent.putExtra("select", "class");
                intent.putExtra("type", "all_school");
                intent.putExtra("id", SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_CLASS);
            }
        });


        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDivisionTag.setText("Division -");
        textViewDivisionTag.setTypeface(mTypefaceHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectDivision.setTypeface(mTypefaceHeading);
        buttonSelectDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectDivision.setTextColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorWhite));
        buttonSelectDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (classSelected) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select division");
                    intent.putExtra("select", "division");
                    intent.putExtra("type", "class");
                    intent.putExtra("id", schoolClassId);
                    startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                } else {
                    setSnackbar("Select class before selecting division", "alert");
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

        fabNotify.setImageResource(R.drawable.ic_notifications_white_24dp);
        fabNotify.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.ColorEnquiryAdmission)));
        fabNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                builder.setTitle("Exam notification");
                builder.setMessage("Notification will be sent to all students and parents/guardians informing them about the main exam."+
                        "Do you want to notify them ?");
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
                                progressDialog = new ProgressDialog(CreateEditViewExamMainActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Main exam notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + EXAMS_NOTIFY_MAIN_EXAM;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EXAMS_NOTIFY_MAIN_EXAM " + response);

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

                                            params.put("exam_main_id", String.valueOf(examMainId));
                                            Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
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
                                            Log.d(TAG, "Response EXAMS_NOTIFY_MAIN_EXAM " + response);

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

                                            params.put("exam_main_id", String.valueOf(examMainId));
                                            Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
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

        fabNotifyClassTeacher.setImageResource(R.drawable.ic_notifications_white_24dp);
        fabNotifyClassTeacher.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Teacher"))));
        fabNotifyClassTeacher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                builder.setTitle("Exam notification");
                builder.setMessage("Notification will be sent to the class teacher informing about the main exam."+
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
                                fabNotifyClassTeacher.setEnabled(false);
                                final ProgressDialog progressDialog;
                                progressDialog = new ProgressDialog(CreateEditViewExamMainActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Main exam notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + EXAMS_NOTIFY_CLASS_TEACHER_MAIN_EXAM;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EXAMS_NOTIFY_CLASS_TEACHER_MAIN_EXAM " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabNotifyClassTeacher.setEnabled(true);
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
                                            fabNotifyClassTeacher.setEnabled(true);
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

                                            params.put("exam_main_id", String.valueOf(examMainId));
                                            Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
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
                                            Log.d(TAG, "Response EXAMS_NOTIFY_CLASS_TEACHER_MAIN_EXAM " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabNotifyClassTeacher.setEnabled(true);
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
                                            fabNotifyClassTeacher.setEnabled(true);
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

                                            params.put("exam_main_id", String.valueOf(examMainId));
                                            Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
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


        fabExamsList.setImageResource(R.drawable.ic_list_white_24dp);
        fabExamsList.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE))));
        fabExamsList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), ExamMainListOfExamsActivity.class);
                intent.putExtra("main_exam_title", mainExamTitle);
                intent.putExtra("activity_title", "List of exams in main exam");
                intent.putExtra("exam_main_id", examMainId);
                intent.putExtra("exam_main_title",mainExamTitle);
                intent.putExtra("exam_main_has_image",mainExamHasImage);
                intent.putExtra("exam_main_image_link",mainExamImageLink);
                intent.putExtra("exam_main_abb",mainExamAbb);
                startActivity(intent);
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (schoolDivId == 0) {
                        setSnackbar("Please select a division", "alert");
                    } else if (!divisionSelected) {
                        setSnackbar("Please select a division", "alert");
                    } else if (!classSelected) {
                        setSnackbar("Please select a class", "alert");
                    } else if (schoolClassId == 0) {
                        setSnackbar("Please select a class", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Main exam title cannot be blank", "alert");
                    } else if (editTextTitle.getText().toString().length() > 150) {
                        setSnackbar("Main exam title cannot be more than 150 characters", "alert");
                    } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Main exam description cannot be blank", "alert");
                    } else if (editTextDescription.getText().toString().length() > 500) {
                        setSnackbar("Main exam description cannot be more than 150 characters", "alert");
                    } else if (editTextAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Main exam abbreviation cannot be blank", "alert");
                    } else if (editTextAbb.getText().toString().length() > 150) {
                        setSnackbar("Main exam abbreviation cannot be more than 3 characters", "alert");
                    } else if (mainExamHasImage > 1 && mainExamImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select and image for main exam", "alert");
                    } else if (editTextPassingPercentage.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Main exam title cannot be blank", "alert");
                    } else if (editTextPassingPercentage.getText().toString().length() > 5) {
                        setSnackbar("Main exam percentage cannot be blank", "alert");
                    } else if (awardAchievements > 0 && editTextFirstPoints.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("First rank points cannot be blank", "alert");
                    } else if (awardAchievements > 0 && editTextFirstPoints.getText().length() > 5) {
                        setSnackbar("First rank points cannot be more than 5 characters", "alert");
                    } else if (awardAchievements > 0 && editTextSecondPoints.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Second rank points cannot be blank", "alert");
                    } else if (awardAchievements > 0 && editTextSecondPoints.getText().length() > 5) {
                        setSnackbar("Second rank points cannot be more than 5 characters", "alert");
                    } else if (awardAchievements > 0 && editTextThirdPoints.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Third rank points cannot be blank", "alert");
                    } else if (awardAchievements > 0 && editTextThirdPoints.getText().length() > 5) {
                        setSnackbar("Third rank points cannot be more than 5 characters", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewExamMainActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new main exam");
                            } else {
                                progressDialog.setTitle("Updating main exam");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxIsPublic.isChecked()) {
                                isPublic = 1;
                            } else {
                                isPublic = 0;
                            }
                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxAwardAchievements.isChecked()) {
                                awardAchievements = 1;
                            } else {
                                awardAchievements = 0;
                            }

                            firstPoints = Integer.parseInt(editTextFirstPoints.getText().toString());
                            secondPoints = Integer.parseInt(editTextSecondPoints.getText().toString());
                            thirdPoints = Integer.parseInt(editTextThirdPoints.getText().toString());

                            mainExamTitle = editTextTitle.getText().toString();
                            mainExamDescription = editTextDescription.getText().toString();
                            mainExamAbb = editTextAbb.getText().toString();
                            passingPercentage = Integer.parseInt(editTextPassingPercentage.getText().toString());

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EXAMS_CREATE_UPDATE_MAIN_EXAM;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EXAMS_CREATE_UPDATE_MAIN_EXAM " + response);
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
                                                    setSnackbar("Main exam has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create main exam. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create main exam. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create main exam. Please try again", "alert");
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
                                        params.put("passing_score", String.valueOf(passingPercentage));
                                        params.put("title", mainExamTitle);
                                        params.put("description", mainExamDescription);
                                        params.put("exam_main_abb", mainExamAbb);
                                        params.put("exam_main_has_image", String.valueOf(mainExamHasImage));
                                        params.put("exam_main_image_link", mainExamImageLink);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("is_public", String.valueOf(isPublic));


                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("exam_main_id", String.valueOf(examMainId));
                                        params.put("award_achievements", String.valueOf(awardAchievements));
                                        params.put("first_points", String.valueOf(firstPoints));
                                        params.put("second_points", String.valueOf(secondPoints));
                                        params.put("third_points", String.valueOf(thirdPoints));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "passing_score " + String.valueOf(passingPercentage));
                                        Log.d(TAG, "title " + mainExamTitle);
                                        Log.d(TAG, "description " + mainExamDescription);
                                        Log.d(TAG, "exam_main_abb " + mainExamAbb);
                                        Log.d(TAG, "exam_main_has_image " + String.valueOf(mainExamHasImage));
                                        Log.d(TAG, "exam_main_image_link " + mainExamImageLink);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
                                        Log.d(TAG, "award_achievements " + String.valueOf(awardAchievements));
                                        Log.d(TAG, "first_points " + String.valueOf(firstPoints));
                                        Log.d(TAG, "second_points " + String.valueOf(secondPoints));
                                        Log.d(TAG, "third_points " + String.valueOf(thirdPoints));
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
                                        Log.d(TAG, "Response EXAMS_CREATE_UPDATE_MAIN_EXAM " + response);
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
                                                    setSnackbar("Main exam has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create main exam. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create main exam. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create main exam. Please try again", "alert");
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
                                        params.put("passing_score", String.valueOf(passingPercentage));
                                        params.put("title", mainExamTitle);
                                        params.put("description", mainExamDescription);
                                        params.put("exam_main_abb", mainExamAbb);
                                        params.put("exam_main_has_image", String.valueOf(mainExamHasImage));
                                        params.put("exam_main_image_link", mainExamImageLink);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("is_public", String.valueOf(isPublic));


                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("exam_main_id", String.valueOf(examMainId));
                                        params.put("award_achievements", String.valueOf(awardAchievements));
                                        params.put("first_points", String.valueOf(firstPoints));
                                        params.put("second_points", String.valueOf(secondPoints));
                                        params.put("third_points", String.valueOf(thirdPoints));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "passing_score " + String.valueOf(passingPercentage));
                                        Log.d(TAG, "title " + mainExamTitle);
                                        Log.d(TAG, "description " + mainExamDescription);
                                        Log.d(TAG, "exam_main_abb " + mainExamAbb);
                                        Log.d(TAG, "exam_main_has_image " + String.valueOf(mainExamHasImage));
                                        Log.d(TAG, "exam_main_image_link " + mainExamImageLink);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
                                        Log.d(TAG, "award_achievements " + String.valueOf(awardAchievements));
                                        Log.d(TAG, "first_points " + String.valueOf(firstPoints));
                                        Log.d(TAG, "second_points " + String.valueOf(secondPoints));
                                        Log.d(TAG, "third_points " + String.valueOf(thirdPoints));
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
            activityTitle = "Create a main exam";
        } else {
            /*Get individual timetable template*/
            examMainId = getIntent().getIntExtra("exam_main_id", 0);
            activityTitle = "Main exam";
            if (examMainId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewExamMainActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching main exam details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EXAMS_GET_INDIVIDUAL_MAIN_EXAM;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_MAIN_EXAM " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get main exam details. Please try again", "info");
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

                            params.put("exam_main_id", String.valueOf(examMainId));
                            Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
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
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_MAIN_EXAM " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get main exam details. Please try again", "info");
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

                            params.put("exam_main_id", String.valueOf(examMainId));
                            Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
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
                    fabNotify.setVisibility(GONE);
                    fabNotifyClassTeacher.setVisibility(GONE);
                    fabExamsList.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                        fabNotify.setVisibility(GONE);
                        fabNotifyClassTeacher.setVisibility(GONE);
                        fabExamsList.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        if(isCreator > 0 ||
                                USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")
                                || USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                            fabEdit.setVisibility(VISIBLE);

                            if(canEdit){
                                fabNotify.setVisibility(GONE);
                                fabNotifyClassTeacher.setVisibility(GONE);
                                fabExamsList.setVisibility(GONE);
                            }else{
                                fabNotify.setVisibility(VISIBLE);
                                fabNotifyClassTeacher.setVisibility(VISIBLE);
                                fabExamsList.setVisibility(VISIBLE);
                            }
                        }else{
                            fabEdit.setVisibility(GONE);
                            fabNotify.setVisibility(GONE);
                            fabNotifyClassTeacher.setVisibility(GONE);
                            fabExamsList.setVisibility(GONE);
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

    private void onResponseCall(Context context, String response) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualMainExamModel individualMainExamModel;

        if (!response.isEmpty()) {
            IndividualMainExamObjectModel individualMainExamObjectModel = mGson.fromJson(response, IndividualMainExamObjectModel.class);
            error = individualMainExamObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get timetable template main exam details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualMainExamModel = individualMainExamObjectModel.getIndividualMainExamModel();
                if (individualMainExamModel != null) {
                    /*Set model variables and call setView*/
                    examMainId = individualMainExamModel.getExamMainId();

                    examResultsUploaded = individualMainExamModel.getExamResultsUploaded();
                    examConducted = individualMainExamModel.getExamConducted();

                    schoolClassId = individualMainExamModel.getSchoolClassId();
                    className = individualMainExamModel.getClassName();
                    classAbb = individualMainExamModel.getClassAbb();
                    classHasImage = individualMainExamModel.getClassHasImage();
                    classImageLink = individualMainExamModel.getClassImageLink();

                    isDeleted = individualMainExamModel.getIsDeleted();

                    schoolDivId = individualMainExamModel.getSchoolDivId();
                    divisionName = individualMainExamModel.getDivisionName();
                    divisionAbb = individualMainExamModel.getDivisionAbb();
                    divisionHasImage = individualMainExamModel.getDivisionHasImage();
                    divisionImageLink = individualMainExamModel.getDivisionImageLink();

                    notificationSent = individualMainExamModel.getNotificationSent();
                    oneDayNotificationSent = individualMainExamModel.getOneDayNotificationSent();
                    oneWeekNotificationSent = individualMainExamModel.getOneWeekNotificationSent();

                    mainExamStartDate = individualMainExamModel.getStartDate();
                    mainExamEndDate = individualMainExamModel.getEndDate();

                    isPublic = individualMainExamModel.getIsPublic();
                    passingPercentage = individualMainExamModel.getPassingMarks();

                    mainExamTitle = individualMainExamModel.getTitle();
                    mainExamDescription = individualMainExamModel.getDescription();

                    createdByName = individualMainExamModel.getCreatedByUserName();
                    createdByHasImage = individualMainExamModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualMainExamModel.getCreatedByUserImageLink();
                    createdByAbb = individualMainExamModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualMainExamModel.getCreatedByUserSubAccountType();
                    createdByDate = individualMainExamModel.getDateCreated();
                    createdByDateTag = individualMainExamModel.getDateModified();

                    mainExamAbb = individualMainExamModel.getExamMainAbb();
                    mainExamHasImage = individualMainExamModel.getExamMainHasImage();
                    mainExamImageLink = individualMainExamModel.getExamMainImageLink();

                    awardAchievements = individualMainExamModel.getAwardAchievements();
                    firstPoints = individualMainExamModel.getFirstPoints();
                    secondPoints = individualMainExamModel.getSecondPoints();
                    thirdPoints = individualMainExamModel.getThirdPoints();
                    isCreator = individualMainExamModel.getIsCreator();

                    if (schoolClassId != 0) {
                        classSelected = true;
                    } else {
                        classSelected = false;
                    }

                    if (schoolDivId != 0) {
                        divisionSelected = true;
                    } else {
                        divisionSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get main exam details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get main exam details. Please try again", "info");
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
                    mainExamImageLink = data.getStringExtra("file_path");
                    if (mainExamImageLink != null) {
                        if (mainExamImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(mainExamImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(mainExamImageLink)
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

                case REQUEST_SELECT_CLASS:{
                    int currentSchoolClassId = schoolClassId;
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id",0);
                    className = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    classSelected = true;
                    setSnackbar("Class selected","info");

                    if(currentSchoolClassId != schoolClassId){
                        divisionSelected = false;
                    }
                    setViews(this);
                }break;

                case REQUEST_SELECT_DIVISION:{
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id",0);
                    divisionName = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;
                    setSnackbar("Class selected","info");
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
            }else if (requestCode == REQUEST_SELECT_DIVISION){
                divisionSelected = false;
                setSnackbar("Failed to select division","alert");
                setViews(this);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewMainExamDetails.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewAwardAchievements.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            cardViewMainExamNotifications.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            fabNotify.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewMainExamDetails.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            cardViewMainExamNotifications.setVisibility(VISIBLE);
            cardViewAwardAchievements.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
            fabNotify.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxIsPublic.setEnabled(true);

            if(examResultsUploaded > 0){
                checkBoxAwardAchievements.setEnabled(false);
                textInputLayoutFirstPoints.setEnabled(false);
                textInputLayoutSecondPoints.setEnabled(false);
                textInputLayoutThirdPoints.setEnabled(false);

                editTextFirstPoints.setEnabled(false);
                editTextSecondPoints.setEnabled(false);
                editTextThirdPoints.setEnabled(false);
            }else{
                checkBoxAwardAchievements.setEnabled(true);
                textInputLayoutFirstPoints.setEnabled(true);
                textInputLayoutSecondPoints.setEnabled(true);
                textInputLayoutThirdPoints.setEnabled(true);

                editTextFirstPoints.setEnabled(true);
                editTextSecondPoints.setEnabled(true);
                editTextThirdPoints.setEnabled(true);
            }

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutPassingPercentage.setEnabled(true);

            AnimationHelper.expand(buttonSelectClass);
            buttonSelectClass.setEnabled(true);

            AnimationHelper.expand(buttonSelectDivision);
            buttonSelectDivision.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextPassingPercentage.setEnabled(true);

            imageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxIsPublic.setEnabled(false);
            checkBoxAwardAchievements.setEnabled(false);
            
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutPassingPercentage.setEnabled(false);
            textInputLayoutFirstPoints.setEnabled(false);
            textInputLayoutSecondPoints.setEnabled(false);
            textInputLayoutThirdPoints.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClass);
            buttonSelectClass.setEnabled(false);

            AnimationHelper.collapse(buttonSelectDivision);
            buttonSelectDivision.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextPassingPercentage.setEnabled(false);
            editTextFirstPoints.setEnabled(false);
            editTextSecondPoints.setEnabled(false);
            editTextThirdPoints.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if(isCreator > 0 ||
                USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")
        || USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
            canEdit = true;
            activityTitle = "Edit - Main exam - "+mainExamTitle;
        }else{
            canEdit = false;
            activityTitle = "Main exam - "+mainExamTitle;
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }


        if (!mainExamTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(mainExamTitle);
        }

        if (!mainExamAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(mainExamAbb);
        }

        if (!mainExamDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(mainExamDescription);
        }

        if(editTextPassingPercentage.getText().toString().isEmpty() ||
                Double.parseDouble(editTextPassingPercentage.getText().toString()) == 0){
            editTextPassingPercentage.setText(String.valueOf(passingPercentage));
        }

        if(editTextFirstPoints.getText().toString().isEmpty() ||
                Double.parseDouble(editTextFirstPoints.getText().toString()) == 0){
            editTextFirstPoints.setText(String.valueOf(firstPoints));
        }

        if(editTextSecondPoints.getText().toString().isEmpty() ||
                Double.parseDouble(editTextSecondPoints.getText().toString()) == 0){
            editTextSecondPoints.setText(String.valueOf(secondPoints));
        }

        if(editTextThirdPoints.getText().toString().isEmpty() ||
                Double.parseDouble(editTextThirdPoints.getText().toString()) == 0){
            editTextThirdPoints.setText(String.valueOf(thirdPoints));
        }

        if (isPublic > 0) {
            checkBoxIsPublic.setChecked(true);
        }else{
            checkBoxIsPublic.setChecked(false);
        }

        if(mainExamHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if (awardAchievements > 0) {
            AnimationHelper.expand(linearLayoutAwardAchievements);
            checkBoxAwardAchievements.setChecked(true);
        } else {
            AnimationHelper.collapse(linearLayoutAwardAchievements);
            checkBoxAwardAchievements.setChecked(false);
        }

        if(classSelected){
            AnimationHelper.expand(linearLayoutMainClass);
            buttonSelectClass.setText("Change class");
        }else{
            AnimationHelper.collapse(linearLayoutMainClass);
        }

        if(divisionSelected){
            AnimationHelper.expand(linearLayoutMainDivision);
            buttonSelectDivision.setText("Change division");
        }else{
            AnimationHelper.collapse(linearLayoutMainDivision);
        }

        if(examConducted > 0){
            imageViewConducted.setImageDrawable(ContextCompat.getDrawable(imageViewConducted.getContext(),
                    R.drawable.ic_request_approved_24dp));
        }else{
            imageViewConducted.setImageDrawable(ContextCompat.getDrawable(imageViewConducted.getContext(),
                    R.drawable.ic_request_denied_24dp));
        }

        if(examResultsUploaded > 0){
            imageViewResultUploaded.setImageDrawable(ContextCompat.getDrawable(
                    imageViewResultUploaded.getContext(),
                    R.drawable.ic_request_approved_24dp));
        }else{
            imageViewResultUploaded.setImageDrawable(ContextCompat.getDrawable(
                    imageViewResultUploaded.getContext(),
                    R.drawable.ic_request_denied_24dp));
        }

        if(notificationSent > 0){
            imageViewNotificationSent.setImageDrawable(ContextCompat.getDrawable(
                    imageViewNotificationSent.getContext(),
                    R.drawable.ic_request_approved_24dp));
        }else{
            imageViewNotificationSent.setImageDrawable(ContextCompat.getDrawable(
                    imageViewNotificationSent.getContext(),
                    R.drawable.ic_request_denied_24dp));
        }

        if(oneDayNotificationSent > 0){
            imageViewOneDayNotificationSent.setImageDrawable(ContextCompat.getDrawable(
                    imageViewOneDayNotificationSent.getContext(),
                    R.drawable.ic_request_approved_24dp));
        }else{
            imageViewOneDayNotificationSent.setImageDrawable(ContextCompat.getDrawable(
                    imageViewOneDayNotificationSent.getContext(),
                    R.drawable.ic_request_denied_24dp));
        }

        if(oneWeekNotificationSent > 0){
            imageViewOneWeekNotificationSent.setImageDrawable(ContextCompat.getDrawable(
                    imageViewOneWeekNotificationSent.getContext(),
                    R.drawable.ic_request_approved_24dp));
        }else{
            imageViewOneWeekNotificationSent.setImageDrawable(ContextCompat.getDrawable(
                    imageViewOneWeekNotificationSent.getContext(),
                    R.drawable.ic_request_denied_24dp));
        }

        textViewFromDate.setText("From - "+mainExamStartDate);
        textViewToDate.setText("To - "+mainExamEndDate);
        
        /*Circle Image Code*/
        if (mainExamHasImage > 0) {
            if (mainExamImageLink != null) {
                if (mainExamImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(mainExamImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(mainExamImageLink)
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
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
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

            textViewClassTitle.setText(className);
            textViewClassTitle.setTypeface(mTypefaceHeading);
            textViewClassTitle.setTextColor(ContextCompat.getColor(textViewClassTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(divisionSelected){
            if(divisionHasImage > 0){
                relativeLayoutOuterCircleImageViewDivision.setVisibility(View.VISIBLE);
                circleImageViewPicDivision.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewDivision.setVisibility(View.GONE);
                textViewAbbDivision.setVisibility(View.GONE);

                if (divisionImageLink != null) {
                    if (divisionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(divisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicDivision);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(divisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicDivision);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicDivision.getContext()).clear(
                            circleImageViewPicDivision.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicDivision.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewDivision.setVisibility(View.GONE);
                circleImageViewPicDivision.setVisibility(View.GONE);

                relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                textViewAbbDivision.setVisibility(View.VISIBLE);

                textViewAbbDivision.setText(divisionAbb);
                textViewAbbDivision.setTypeface(mTypefaceHeading);
                textViewAbbDivision.setTextColor(ContextCompat.getColor(textViewAbbDivision.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewDivision.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbDivision.setBackground(ContextCompat.getDrawable(textViewAbbDivision.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewDivisionTitle.setText(divisionName);
            textViewDivisionTitle.setTypeface(mTypefaceHeading);
            textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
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
                            ActivityCompat.requestPermissions(CreateEditViewExamMainActivity.this,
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
        uCrop.start(CreateEditViewExamMainActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String mainExamTitleForFileTemp = mainExamTitle;
            String mainExamTitleForFile = mainExamTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("main_exam");
            String fileName = "record_mainExam_image_userId_" + String.valueOf(USER_ID) + "_" + mainExamTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewExamMainActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewExamMainActivity");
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
