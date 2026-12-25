package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.OTP_VERIFIED;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_APPLY_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_CLOSE_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_CREATE_UPDATE_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_GET_INDIVIDUAL_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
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
import android.transition.Fade;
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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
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
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.IndividualVacancyModel;
import in.thinktek.aayaa.model.individual.IndividualVacancyObjectModel;
import in.thinktek.aayaa.model.response.ResponseApplyVacancyModel;
import in.thinktek.aayaa.model.response.ResponseApplyVacancyObjectModel;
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
import in.thinktek.aayaa.ui.activity.start.OtpUserApprovalActivity;
import in.thinktek.aayaa.ui.activity.viewpager.ApplicationsActivity;
import timber.log.Timber;

public class CreateEditViewJobPostingActivity extends AppCompatActivity {

    private static final String TAG = CreateEditViewJobPostingActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag, textViewStreamTag, textViewAbbStream, textViewStreamTitle,
            textViewCourseTag, textViewAbbCourse, textViewCourseTitle, textViewCourseYearTag, textViewAbbCourseYear,
            textViewCourseYearTitle, textViewCourseSemTag, textViewAbbCourseSem, textViewCourseSemTitle,
            textViewCourseUnitTag, textViewAbbCourseUnit, textViewCourseUnitTitle, textViewSubjectTag,
            textViewAbbSubject, textViewSubjectTitle, textViewSalaryTitle, textViewExperienceTitle, textViewWorkingHoursTitle,
            textViewSchoolTag, textViewAbbSchool, textViewNumberOfApplicants, textViewSchoolTitle, textViewVacancyType;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails, cardViewDelete, cardViewCreatedBy,
            cardViewStream, cardViewCourse, cardViewCourseYear, cardViewCourseSem, cardViewCourseUnit,
            cardViewSubject, cardViewSalary, cardViewExperience, cardViewWorkingHours, cardViewSchool,
            cardViewCloseVacancy, cardViewVacancyStatus;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails, linearLayoutMainCreatedBy,
            linearLayoutMainStream, linearLayoutMainCourse, linearLayoutMainCourseYear, linearLayoutMainCourseSem,
            linearLayoutMainCourseUnit, linearLayoutMainHasCourseSem, linearLayoutMainHasCourseUnit,
            linearLayoutMainSubject, linearLayoutSalary, linearLayoutExperience, linearLayoutWorkingHours,
            linearLayoutMainIsSchool, linearLayoutMainSchool;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxHasImage, checkBoxDelete, checkBoxHasCourseSem, checkBoxHasCourseUnit,
            checkBoxIsSchool, checkBoxIsPrimeSchool;
    private RelativeLayout relativeLayoutImage, relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy, relativeLayoutImageMainStream,
            relativeLayoutOuterCircleImageViewStream, relativeLayoutInnerTextViewStream,
            relativeLayoutImageMainCourse, relativeLayoutOuterCircleImageViewCourse,
            relativeLayoutInnerTextViewCourse, relativeLayoutImageMainCourseYear, relativeLayoutOuterCircleImageViewCourseYear,
            relativeLayoutInnerTextViewCourseYear, relativeLayoutImageMainCourseSem, relativeLayoutOuterCircleImageViewCourseSem,
            relativeLayoutInnerTextViewCourseSem, relativeLayoutImageMainCourseUnit, relativeLayoutOuterCircleImageViewCourseUnit,
            relativeLayoutInnerTextViewCourseUnit, relativeLayoutImageMainSubject, relativeLayoutImageMainSchool,
            relativeLayoutOuterCircleImageViewSubject, relativeLayoutInnerTextViewSubject, relativeLayoutOuterCircleImageViewSchool,
            relativeLayoutInnerTextViewSchool;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageViewImagePicCreatedBy, circleImageViewImagePicStream,
            circleImageViewImagePicCourse, circleImageViewImagePicCourseYear, circleImageViewImagePicCourseSem,
            circleImageViewImagePicCourseUnit, circleImageViewImagePicSubject, circleImageViewImagePicSchool;
    private ImageView imageViewImage;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutDescription,
            textInputLayoutSalaryMinimum, textInputLayoutExperienceMinimum, textInputLayoutSalaryMaximum,
            textInputLayoutExperienceMaximum, textInputLayoutWorkingHoursStarting, textInputLayoutWorkingHoursEnding,
            textInputLayoutNumberOfHours;
    private EditText editTextTitle, editTextDescription, editTextSalaryMinimum, editTextSalaryMaximum,
            editTextExperienceMinimum, editTextExperienceMaximum, editTextWorkingHoursStarting,
            editTextWorkingHoursEnding, editTextNumberOfHours;
    private String courseImageLink = "", courseSemTitle = "", courseAbb = "", errorMessage = "",
            courseYearImageLink = "", courseYearAbb = "", courseTitle = "", courseSemAbb = "", vacancyTitle = "",
            subjectAbb = "", vacancyDescription = "", courseUnitImageLink = "", courseUnitAbb = "", subjectTitle = "", vacancyRoom = "";
    private AyaRealtimeNode databaseReference, databaseReferenceSquareProfile,
            databaseReferenceVacancyRoot, databaseReferenceVacancy,
            databaseReferenceVacancyMainChatRoom,databaseReferenceVacancyChat,
            databaseReferenceVacancyBody,databaseReferenceVacancyIsTyping,
            databaseReferenceVacancyTypingCount;

    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false,
            streamSelected = false, courseSelected = false, courseYearSelected = false,
            courseSemSelected = false, courseUnitSelected = false, subjectSelected = false,
            schoolSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_STREAM = 333;
    private static final int REQUEST_SELECT_COURSE = 444;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;
    private static final int REQUEST_SELECT_COURSE_SEM = 666;
    private static final int REQUEST_SELECT_COURSE_UNIT = 777;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private static final int REQUEST_SELECT_GUEST_SCHOOL = 1111;
    private static final int REQUEST_SELECT_PRIME_SCHOOL = 2222;
    protected static final int REQUEST_OTP_VERIFICATION_CREATE_VACANCY = 9999;
    protected static final int REQUEST_OTP_VERIFICATION_APPLY_VACANCY = 8888;

    private String type = "create", activityTitle, streamImageLink = "", streamTitle = "",
            streamAbb = "", courseYearTitle = "", courseSemImageLink = "", vacancyImageLink = "",
            courseUnitTitle = "", subjectImageLink = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectStream, buttonSelectCourse, buttonSelectCourseYear, buttonSelectCourseSem,
            buttonSelectCourseUnit, buttonSelectSubject, buttonSelectSchool, buttonCloseVacancy, buttonVacancyStatus;
    int courseId = 0, courseHasImage = 0, isDeleted = 0, streamId = 0, streamHasImage = 0,
            courseYearId = 0, courseYearHasImage = 0,
            courseSemHasImage = 0, vacancyHasImage = 0, subjectHasImage = 0,
            courseUnitId = 0, courseUnitHasImage = 0, hasCourseSem = 0, hasCourseUnit = 0;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "";
    int createdByHasImage = 0, courseSemId = 0, vacancyId = 0, subjectId = 0;
    double salaryPerLectureMinimum = 0.0, salaryPerLectureMaximum = 0.0, vacancyLongitude = 0.0,
            vacancyLatitude = 0.0, latitude = 0.0, longitude = 0.0;

    String startTime = "", endTime = "", localAddress = "", dateClosed = "", vacancyType = "", schoolTitle = "",
            schoolImageLink = "", schoolAbb = "";
    int expYearsMin = 0, expYearsMax = 0, numberOfHours = 0, isClosed = 0, numberOfApplicants = 0, isSchool = 0;
    int isPrimeSchool = 0, schoolId = 0, schoolHasImage = 0, isCreator = 0, hasAppliedToTheVacancy = 0;
    int mHour, mMinute;


    // location updates interval - 10sec
    private static final long UPDATE_INTERVAL_IN_MILLISECONDS = 10000;

    // fastest updates interval - 5 sec
    // location updates will be received if another app is requesting the locations
    // than your app can handle
    private static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS = 5000;

    private static final int REQUEST_CHECK_SETTINGS = 100;
    private String mLastUpdateTime;


    // bunch of location related apis
    private FusedLocationProviderClient mFusedLocationClient;
    private SettingsClient mSettingsClient;
    private LocationRequest mLocationRequest;
    private LocationSettingsRequest mLocationSettingsRequest;
    private LocationCallback mLocationCallback;
    private Location mCurrentLocation;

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

        setContentView(R.layout.activity_create_edit_job_posting);
        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Timber.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Timber.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Timber.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        databaseReference = FirebaseRealtimeAdapter.getReference().child("vacancy");

        databaseReferenceSquareProfile = databaseReference.child("images");
        databaseReferenceVacancyRoot = databaseReference.child("chat");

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

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewStream = findViewById(R.id.card_view_stream);
        textViewStreamTag = findViewById(R.id.text_view_stream_tag);
        linearLayoutMainStream = findViewById(R.id.linear_layout_main_stream);
        relativeLayoutImageMainStream = findViewById(R.id.relative_layout_image_main_stream);
        relativeLayoutOuterCircleImageViewStream = findViewById(R.id.relative_layout_outer_circle_image_view_stream);
        circleImageViewImagePicStream = findViewById(R.id.circle_image_view_pic_stream);
        relativeLayoutInnerTextViewStream = findViewById(R.id.relative_layout_inner_text_view_stream);
        textViewAbbStream = findViewById(R.id.text_view_abb_stream);
        textViewStreamTitle = findViewById(R.id.text_view_stream_title);
        buttonSelectStream = findViewById(R.id.button_select_stream);

        cardViewCourse = findViewById(R.id.card_view_course);
        textViewCourseTag = findViewById(R.id.text_view_course_tag);
        linearLayoutMainCourse = findViewById(R.id.linear_layout_main_course);
        relativeLayoutImageMainCourse = findViewById(R.id.relative_layout_image_main_course);
        relativeLayoutOuterCircleImageViewCourse = findViewById(R.id.relative_layout_outer_circle_image_view_course);
        circleImageViewImagePicCourse = findViewById(R.id.circle_image_view_pic_course);
        relativeLayoutInnerTextViewCourse = findViewById(R.id.relative_layout_inner_text_view_course);
        textViewAbbCourse = findViewById(R.id.text_view_abb_course);
        textViewCourseTitle = findViewById(R.id.text_view_course_title);
        buttonSelectCourse = findViewById(R.id.button_select_course);

        cardViewCourseYear = findViewById(R.id.card_view_course_year);
        textViewCourseYearTag = findViewById(R.id.text_view_course_year_tag);
        linearLayoutMainCourseYear = findViewById(R.id.linear_layout_main_course_year);
        relativeLayoutImageMainCourseYear = findViewById(R.id.relative_layout_image_main_course_year);
        relativeLayoutOuterCircleImageViewCourseYear = findViewById(R.id.relative_layout_outer_circle_image_view_course_year);
        circleImageViewImagePicCourseYear = findViewById(R.id.circle_image_view_pic_course_year);
        relativeLayoutInnerTextViewCourseYear = findViewById(R.id.relative_layout_inner_text_view_course_year);
        textViewAbbCourseYear = findViewById(R.id.text_view_abb_course_year);
        textViewCourseYearTitle = findViewById(R.id.text_view_course_year_title);
        buttonSelectCourseYear = findViewById(R.id.button_select_course_year);

        cardViewCourseSem = findViewById(R.id.card_view_course_sem);
        checkBoxHasCourseSem = findViewById(R.id.check_box_has_course_sem);
        linearLayoutMainHasCourseSem = findViewById(R.id.linear_layout_main_has_course_sem);
        textViewCourseSemTag = findViewById(R.id.text_view_course_sem_tag);
        linearLayoutMainCourseSem = findViewById(R.id.linear_layout_main_course_sem);
        relativeLayoutImageMainCourseSem = findViewById(R.id.relative_layout_image_main_course_sem);
        relativeLayoutOuterCircleImageViewCourseSem = findViewById(R.id.relative_layout_outer_circle_image_view_course_sem);
        circleImageViewImagePicCourseSem = findViewById(R.id.circle_image_view_pic_course_sem);
        relativeLayoutInnerTextViewCourseSem = findViewById(R.id.relative_layout_inner_text_view_course_sem);
        textViewAbbCourseSem = findViewById(R.id.text_view_abb_course_sem);
        textViewCourseSemTitle = findViewById(R.id.text_view_course_sem_title);
        buttonSelectCourseSem = findViewById(R.id.button_select_course_sem);

        cardViewCourseUnit = findViewById(R.id.card_view_course_unit);
        checkBoxHasCourseUnit = findViewById(R.id.check_box_has_course_unit);
        linearLayoutMainHasCourseUnit = findViewById(R.id.linear_layout_main_has_course_unit);
        textViewCourseUnitTag = findViewById(R.id.text_view_course_unit_tag);
        linearLayoutMainCourseUnit = findViewById(R.id.linear_layout_main_course_unit);
        relativeLayoutImageMainCourseUnit = findViewById(R.id.relative_layout_image_main_course_unit);
        relativeLayoutOuterCircleImageViewCourseUnit = findViewById(R.id.relative_layout_outer_circle_image_view_course_unit);
        circleImageViewImagePicCourseUnit = findViewById(R.id.circle_image_view_pic_course_unit);
        relativeLayoutInnerTextViewCourseUnit = findViewById(R.id.relative_layout_inner_text_view_course_unit);
        textViewAbbCourseUnit = findViewById(R.id.text_view_abb_course_unit);
        textViewCourseUnitTitle = findViewById(R.id.text_view_course_unit_title);
        buttonSelectCourseUnit = findViewById(R.id.button_select_course_unit);

        cardViewSubject = findViewById(R.id.card_view_subject);
        textViewSubjectTag = findViewById(R.id.text_view_subject_tag);
        linearLayoutMainSubject = findViewById(R.id.linear_layout_main_subject);
        relativeLayoutImageMainSubject = findViewById(R.id.relative_layout_image_main_subject);
        relativeLayoutOuterCircleImageViewSubject = findViewById(R.id.relative_layout_outer_circle_image_view_subject);
        circleImageViewImagePicSubject = findViewById(R.id.circle_image_view_pic_subject);
        relativeLayoutInnerTextViewSubject = findViewById(R.id.relative_layout_inner_text_view_subject);
        textViewAbbSubject = findViewById(R.id.text_view_abb_subject);
        textViewSubjectTitle = findViewById(R.id.text_view_subject_title);
        buttonSelectSubject = findViewById(R.id.button_select_subject);

        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreateBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewImagePicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);

        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);
        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        /*New Layout aa*/
        cardViewSalary = findViewById(R.id.card_view_salary);
        textViewSalaryTitle = findViewById(R.id.text_view_salary_title);
        linearLayoutSalary = findViewById(R.id.linear_layout_salary);
        textInputLayoutSalaryMinimum = findViewById(R.id.text_input_layout_salary_minimum);
        editTextSalaryMinimum = findViewById(R.id.edit_text_salary_minimum);
        textInputLayoutSalaryMaximum = findViewById(R.id.text_input_layout_salary_maximum);
        editTextSalaryMaximum = findViewById(R.id.edit_text_salary_maximum);

        cardViewExperience = findViewById(R.id.card_view_experience);
        textViewExperienceTitle = findViewById(R.id.text_view_experience_title);
        linearLayoutExperience = findViewById(R.id.linear_layout_experience);
        textInputLayoutExperienceMinimum = findViewById(R.id.text_input_layout_experience_minimum);
        editTextExperienceMinimum = findViewById(R.id.edit_text_experience_minimum);
        textInputLayoutExperienceMaximum = findViewById(R.id.text_input_layout_experience_maximum);
        editTextExperienceMaximum = findViewById(R.id.edit_text_experience_maximum);

        cardViewWorkingHours = findViewById(R.id.card_view_working_hours);
        textViewWorkingHoursTitle = findViewById(R.id.text_view_working_hours_title);
        linearLayoutWorkingHours = findViewById(R.id.linear_layout_working_hours);
        textInputLayoutWorkingHoursStarting = findViewById(R.id.text_input_layout_working_hours_starting);
        editTextWorkingHoursStarting = findViewById(R.id.edit_text_working_hours_starting);
        textInputLayoutWorkingHoursEnding = findViewById(R.id.text_input_layout_working_hours_ending);
        editTextWorkingHoursEnding = findViewById(R.id.edit_text_working_hours_ending);
        textInputLayoutNumberOfHours = findViewById(R.id.text_input_layout_number_of_hours);
        editTextNumberOfHours = findViewById(R.id.edit_text_number_of_hours);

        cardViewSchool = findViewById(R.id.card_view_school);
        checkBoxIsSchool = findViewById(R.id.check_box_is_school);
        linearLayoutMainIsSchool = findViewById(R.id.linear_layout_main_is_school);
        textViewSchoolTag = findViewById(R.id.text_view_school_tag);
        checkBoxIsPrimeSchool = findViewById(R.id.check_box_is_prime_school);
        linearLayoutMainSchool = findViewById(R.id.linear_layout_main_school);
        relativeLayoutImageMainSchool = findViewById(R.id.relative_layout_image_main_school);
        relativeLayoutOuterCircleImageViewSchool = findViewById(R.id.relative_layout_outer_circle_image_view_school);
        circleImageViewImagePicSchool = findViewById(R.id.circle_image_view_pic_school);
        relativeLayoutInnerTextViewSchool = findViewById(R.id.relative_layout_inner_text_view_school);
        textViewAbbSchool = findViewById(R.id.text_view_abb_school);
        textViewSchoolTitle = findViewById(R.id.text_view_school_title);
        buttonSelectSchool = findViewById(R.id.button_select_school);

        cardViewCloseVacancy = findViewById(R.id.card_view_close_vacancy);
        textViewNumberOfApplicants = findViewById(R.id.text_view_number_of_applicants);
        textViewVacancyType = findViewById(R.id.text_view_vacancy_type);
        buttonCloseVacancy = findViewById(R.id.button_close_vacancy);

        cardViewVacancyStatus = findViewById(R.id.card_view_vacancy_status);
        buttonVacancyStatus = findViewById(R.id.button_vacancy_status);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;
            isCreator = 1;
            init();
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
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)),
                    PorterDuff.Mode.SRC_ATOP);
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
        if (vacancyHasImage == 0) {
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

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewSalary.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewExperience.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewWorkingHours.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewSchool.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseYear.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseSem.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseUnit.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCloseVacancy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewVacancyStatus.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (hasCourseSem == 0) {
            AnimationHelper.collapse(linearLayoutMainHasCourseSem);
            checkBoxHasCourseSem.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutMainHasCourseSem);
            checkBoxHasCourseSem.setChecked(true);
        }
        checkBoxHasCourseSem.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasCourseSem.setTypeface(mTypefaceSubHeading);
        checkBoxHasCourseSem.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutMainHasCourseSem);
                } else {
                    AnimationHelper.collapse(linearLayoutMainHasCourseSem);
                }
            }
        });

        if (hasCourseUnit == 0) {
            AnimationHelper.collapse(linearLayoutMainHasCourseUnit);
            checkBoxHasCourseUnit.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutMainHasCourseUnit);
            checkBoxHasCourseUnit.setChecked(true);
        }
        checkBoxHasCourseUnit.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasCourseUnit.setTypeface(mTypefaceSubHeading);
        checkBoxHasCourseUnit.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutMainHasCourseUnit);
                } else {
                    AnimationHelper.collapse(linearLayoutMainHasCourseUnit);
                }
            }
        });

        if (isSchool == 0) {
            AnimationHelper.collapse(linearLayoutMainIsSchool);
            checkBoxIsSchool.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutMainIsSchool);
            checkBoxIsSchool.setChecked(true);
        }
        checkBoxIsSchool.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsSchool.setTypeface(mTypefaceSubHeading);
        checkBoxIsSchool.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutMainIsSchool);
                } else {
                    AnimationHelper.collapse(linearLayoutMainIsSchool);
                }

                if (isSchool > 0) {
                    isSchool = 0;
                } else {
                    isSchool = 1;
                }
                schoolSelected = false;
            }
        });

        checkBoxIsPrimeSchool.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPrimeSchool.setTypeface(mTypefaceSubHeading);
        checkBoxIsPrimeSchool.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (isPrimeSchool > 0) {
                    isPrimeSchool = 0;
                } else {
                    isPrimeSchool = 1;
                }
                schoolSelected = false;
            }
        });

        imageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });

        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(100);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Vacancy title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Vacancy title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Vacancy description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Vacancy description");
        }

        textInputLayoutSalaryMinimum.setCounterEnabled(true);
        textInputLayoutSalaryMinimum.setErrorEnabled(true);
        textInputLayoutSalaryMinimum.setCounterMaxLength(6);
        textInputLayoutSalaryMinimum.setTypeface(mTypefaceHeading);

        editTextSalaryMinimum.setTypeface(mTypefaceSubHeading);
        editTextSalaryMinimum.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSalaryMinimum.setHint("");
            editTextSalaryMinimum.setHint("Salary minimum");
            editTextSalaryMinimum.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSalaryMinimum.setHint("");
            textInputLayoutSalaryMinimum.setHint("Salary minimum");
        }

        textInputLayoutSalaryMaximum.setCounterEnabled(true);
        textInputLayoutSalaryMaximum.setErrorEnabled(true);
        textInputLayoutSalaryMaximum.setCounterMaxLength(6);
        textInputLayoutSalaryMaximum.setTypeface(mTypefaceHeading);

        editTextSalaryMaximum.setTypeface(mTypefaceSubHeading);
        editTextSalaryMaximum.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSalaryMaximum.setHint("");
            editTextSalaryMaximum.setHint("Salary maximum");
            editTextSalaryMaximum.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSalaryMaximum.setHint("");
            textInputLayoutSalaryMaximum.setHint("Salary maximum");
        }

        textInputLayoutExperienceMinimum.setCounterEnabled(true);
        textInputLayoutExperienceMinimum.setErrorEnabled(true);
        textInputLayoutExperienceMinimum.setCounterMaxLength(2);
        textInputLayoutExperienceMinimum.setTypeface(mTypefaceHeading);

        editTextExperienceMinimum.setTypeface(mTypefaceSubHeading);
        editTextExperienceMinimum.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExperienceMinimum.setHint("");
            editTextExperienceMinimum.setHint("Experience minimum");
            editTextExperienceMinimum.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExperienceMinimum.setHint("");
            textInputLayoutExperienceMinimum.setHint("Experience minimum");
        }

        textInputLayoutExperienceMaximum.setCounterEnabled(true);
        textInputLayoutExperienceMaximum.setErrorEnabled(true);
        textInputLayoutExperienceMaximum.setCounterMaxLength(2);
        textInputLayoutExperienceMaximum.setTypeface(mTypefaceHeading);

        editTextExperienceMaximum.setTypeface(mTypefaceSubHeading);
        editTextExperienceMaximum.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExperienceMaximum.setHint("");
            editTextExperienceMaximum.setHint("Experience maximum");
            editTextExperienceMaximum.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExperienceMaximum.setHint("");
            textInputLayoutExperienceMaximum.setHint("Experience maximum");
        }

        textInputLayoutWorkingHoursStarting.setCounterEnabled(true);
        textInputLayoutWorkingHoursStarting.setErrorEnabled(true);
        textInputLayoutWorkingHoursStarting.setTypeface(mTypefaceHeading);

        editTextWorkingHoursStarting.setTypeface(mTypefaceSubHeading);
        editTextWorkingHoursStarting.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutWorkingHoursStarting.setHint("");
            editTextWorkingHoursStarting.setHint("Start time");
            editTextWorkingHoursStarting.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextWorkingHoursStarting.setHint("");
            textInputLayoutWorkingHoursStarting.setHint("Start time");
        }

        textInputLayoutWorkingHoursEnding.setCounterEnabled(true);
        textInputLayoutWorkingHoursEnding.setErrorEnabled(true);
        textInputLayoutWorkingHoursEnding.setTypeface(mTypefaceHeading);

        editTextWorkingHoursEnding.setTypeface(mTypefaceSubHeading);
        editTextWorkingHoursEnding.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutWorkingHoursEnding.setHint("");
            editTextWorkingHoursEnding.setHint("End time");
            editTextWorkingHoursEnding.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextWorkingHoursEnding.setHint("");
            textInputLayoutWorkingHoursEnding.setHint("End time");
        }

        textInputLayoutNumberOfHours.setCounterEnabled(true);
        textInputLayoutNumberOfHours.setErrorEnabled(true);
        textInputLayoutNumberOfHours.setTypeface(mTypefaceHeading);
        textInputLayoutNumberOfHours.setCounterMaxLength(2);

        editTextNumberOfHours.setTypeface(mTypefaceSubHeading);
        editTextNumberOfHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfHours.setHint("");
            editTextNumberOfHours.setHint("Number of hours");
            editTextNumberOfHours.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfHours.setHint("");
            textInputLayoutNumberOfHours.setHint("Number of hours");
        }

        editTextWorkingHoursStarting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextWorkingHoursStarting.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextWorkingHoursStarting.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        editTextWorkingHoursEnding.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextWorkingHoursEnding.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextWorkingHoursEnding.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        /*New Layout bb*/
        buttonSelectStream.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select stream");
                intent.putExtra("select", "stream");
                intent.putExtra("type", "all");
                intent.putExtra("id", 0);
                startActivityForResult(intent, REQUEST_SELECT_STREAM);
            }
        });

        buttonSelectCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (streamSelected) {
                    if (streamId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select course");
                        intent.putExtra("select", "course");
                        intent.putExtra("type", "stream");
                        intent.putExtra("id", streamId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE);
                    } else {
                        setSnackbar("Select stream before selecting course", "alert");
                    }
                } else {
                    setSnackbar("Select stream before selecting course", "alert");
                }
            }
        });

        buttonSelectCourseYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (courseSelected) {
                    if (courseId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select course year");
                        intent.putExtra("select", "course_year");
                        intent.putExtra("type", "course");
                        intent.putExtra("id", courseId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE_YEAR);
                    } else {
                        setSnackbar("Select course before selecting course year", "alert");
                    }
                } else {
                    setSnackbar("Select course before selecting course year", "alert");
                }
            }
        });

        buttonSelectCourseSem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (courseYearSelected) {
                    if (courseYearId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select course sem");
                        intent.putExtra("select", "course_sem");
                        intent.putExtra("type", "course_year");
                        intent.putExtra("id", courseYearId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE_SEM);
                    } else {
                        setSnackbar("Select course year before selecting course sem", "alert");
                    }
                } else {
                    setSnackbar("Select course year before selecting course sem", "alert");
                }
            }
        });

        buttonSelectCourseUnit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (courseSemSelected) {
                    if (courseSemId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select course unit");
                        intent.putExtra("select", "course_unit");
                        intent.putExtra("type", "course_sem");
                        intent.putExtra("id", courseSemId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE_UNIT);
                    } else {
                        setSnackbar("Select course sem before selecting course unit", "alert");
                    }
                } else {
                    setSnackbar("Select course sem before selecting course unit", "alert");
                }
            }
        });

        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (streamSelected) {
                    if (streamId != 0) {
                        if (courseSelected) {
                            if (courseId != 0) {
                                if (courseYearSelected) {
                                    if (courseYearId != 0) {
                                        if (hasCourseSem > 0) {
                                            if (courseSemSelected) {
                                                if (courseSemId != 0) {
                                                    if (hasCourseUnit > 0) {
                                                        if (courseUnitSelected) {
                                                            if (courseUnitId != 0) {
                                                                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                                                                intent.putExtra("activity_title", "Select subject");
                                                                intent.putExtra("select", "subject");
                                                                intent.putExtra("type", "course_unit");
                                                                intent.putExtra("id", courseUnitId);
                                                                startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                                                            } else {
                                                                setSnackbar("Select course unit before selecting subject", "alert");
                                                            }
                                                        } else {
                                                            setSnackbar("Select course unit before selecting subject", "alert");
                                                        }
                                                    } else {
                                                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                                                        intent.putExtra("activity_title", "Select subject");
                                                        intent.putExtra("select", "subject");
                                                        intent.putExtra("type", "course_sem");
                                                        intent.putExtra("id", courseSemId);
                                                        startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                                                    }
                                                } else {
                                                    setSnackbar("Select course sem before selecting subject", "alert");
                                                }
                                            } else {
                                                setSnackbar("Select course sem before selecting subject", "alert");
                                            }
                                        } else {
                                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                                            intent.putExtra("activity_title", "Select subject");
                                            intent.putExtra("select", "subject");
                                            intent.putExtra("type", "course_year");
                                            intent.putExtra("id", courseYearId);
                                            startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                                        }
                                    } else {
                                        setSnackbar("Select course year before selecting subject", "alert");
                                    }
                                } else {
                                    setSnackbar("Select course year before selecting subject", "alert");
                                }
                            } else {
                                setSnackbar("Select course before selecting subject", "alert");
                            }
                        } else {
                            setSnackbar("Select course before selecting subject", "alert");
                        }
                    } else {
                        setSnackbar("Select stream before selecting subject", "alert");
                    }
                } else {
                    setSnackbar("Select stream before selecting subject", "alert");
                }
            }
        });

        buttonSelectSchool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (streamSelected) {
                    if (streamId != 0) {
                        if (isPrimeSchool > 0) {
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title", "Select school");
                            intent.putExtra("select", "prime_school");
                            intent.putExtra("type", "stream");
                            intent.putExtra("id", streamId);
                            startActivityForResult(intent, REQUEST_SELECT_PRIME_SCHOOL);
                        } else {
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title", "Select school");
                            intent.putExtra("select", "guest_school");
                            intent.putExtra("type", "stream");
                            intent.putExtra("id", streamId);
                            startActivityForResult(intent, REQUEST_SELECT_GUEST_SCHOOL);
                        }
                    } else {
                        setSnackbar("Select stream before selecting school", "alert");
                    }
                } else {
                    setSnackbar("Select stream before selecting school", "alert");
                }
            }
        });

        buttonCloseVacancy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isClosed > 0) {
                    setSnackbar("Vacancy is already closed", "info");
                } else {
                    progressDialog = new ProgressDialog(CreateEditViewJobPostingActivity.this);
                    progressDialog.setMessage("Closing ....");
                    progressDialog.setTitle("Close vacancy");
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.show();

                    buttonCloseVacancy.setEnabled(false);

                    String url = URL_API + VACANCY_CLOSE_VACANCY;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                buttonCloseVacancy.setEnabled(true);
                                Timber.d(TAG, "Response VACANCY_CLOSE_VACANCY " + response);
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
                                            setSnackbar("Vacancy has been closed", "info");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to close vacancy. Please try again", "alert");
                                    progressDialog.dismiss();
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonCloseVacancy.setEnabled(true);
                                setSnackbar("Unable to close vacancy. Please try again", "alert");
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

                                Timber.d(TAG, "user_id " + USER_ID);
                                Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                params.put("vacancy_id", String.valueOf(vacancyId));
                                Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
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
                                Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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
                                buttonCloseVacancy.setEnabled(true);
                                Timber.d(TAG, "Response VACANCY_CLOSE_VACANCY " + response);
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
                                            setSnackbar("Vacancy has been closed", "info");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to close vacancy. Please try again", "alert");
                                    progressDialog.dismiss();
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonCloseVacancy.setEnabled(true);
                                setSnackbar("Unable to close vacancy. Please try again", "alert");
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

                                Timber.d(TAG, "user_id " + USER_ID);
                                Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                params.put("vacancy_id", String.valueOf(vacancyId));
                                Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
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
                                Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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

        buttonVacancyStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (isCreator > 0) {
                    /*Do nothing*/
                    setSnackbar("This is your vacancy. Cannot apply to your own vacancy", "alert");
                } else if (hasAppliedToTheVacancy > 0) {
                    /*Do nothing*/
                    setSnackbar("You have already applied for this vacancy", "alert");
                } else if (HAS_JOB_PROFILE > 0) {
                    if (!OTP_VERIFIED) {
                        Timber.d(TAG, "OTP is not verified buttonVacancyStatus");
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        builder.setTitle(APP_NAME + " verification needed");
                        builder.setMessage("We need to verify your phone number through OTP before you can apply for a vacancy. " +
                                "Would you like to verify right now ?");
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
                                        Intent intentOTPVerification = new Intent(view.getContext(), OtpUserApprovalActivity.class);
                                        intentOTPVerification.putExtra("otp_verify_type", "compulsory");
                                        intentOTPVerification.putExtra("next_activity", "result");
                                        startActivityForResult(intentOTPVerification, REQUEST_OTP_VERIFICATION_APPLY_VACANCY);
                                        Timber.d(TAG, "FAB OTP verification create a vacancy Clicked");
                                    }
                                });
                        builder.show();
                    } else {
                        String url = URL_API + VACANCY_APPLY_VACANCY;
                        switch (vacancyType) {
                            case "prime_student":
                            case "prime_guardian":
                            case "prime_school": {
                                databaseReferenceVacancy = databaseReferenceVacancyRoot.child(("school_id_") + String.valueOf(schoolId)).child(vacancyType);
                                Timber.d(TAG, "vacancyType before applying is prime_school prime_guardian prime_student");
                            }
                            break;

                            case "guest_school": {
                                databaseReferenceVacancy = databaseReferenceVacancyRoot.child(vacancyType).child(("guest_school_id_") + String.valueOf(schoolId));
                                Timber.d(TAG, "vacancyType before applying is guest_school");
                            }
                            break;

                            case "guest_parent": {
                                databaseReferenceVacancy = databaseReferenceVacancyRoot.child(vacancyType);
                                Timber.d(TAG, "vacancyType before applying is guest_parent");
                            }
                            break;
                        }

                        vacancyRoom = databaseReferenceVacancy.child(("vacancy_id_") + String.valueOf(vacancyId)).push().getKey();
                        Timber.d(TAG, "Response vacancyRoom " + vacancyRoom);

                        if(vacancyRoom.equalsIgnoreCase("")){
                            setSnackbar("Unable to apply for the vacancy. Please try again", "alert");
                        }else{
                            /*Create first message*/
                            databaseReferenceVacancyMainChatRoom = databaseReferenceVacancy.child(("vacancy_id_") + String.valueOf(vacancyId)).child(vacancyRoom);
                            databaseReferenceVacancyChat = databaseReferenceVacancyMainChatRoom.child("chat");
                            databaseReferenceVacancyBody = databaseReferenceVacancyMainChatRoom.child("body");
                            databaseReferenceVacancyIsTyping = databaseReferenceVacancyBody.child("is_typing");
                            databaseReferenceVacancyTypingCount = databaseReferenceVacancyIsTyping.child("typing_count");

                            sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

                            final String firebaseFirstMessageId = databaseReferenceVacancyChat.push().getKey();

                            String firstChatMessage = "Hi, I am interested in your vacancy !";

                            String selfUserId = sharedPreferences.getString("user_id", "1");
                            String userName = sharedPreferences.getString("google_profile_name", "Default");
                            String chatUserImageLinkSharedPreference = sharedPreferences.getString("google_profile_image", "http://52.29.164.171/Aayaa/app/images/school/0/profile/img_dp_teacher_aarti_sachdeva.png");

                            Map<String, Object> messageMap = new HashMap<String, Object>();
                            messageMap.put("chatId", firebaseFirstMessageId);
                            messageMap.put("chatMessage", firstChatMessage);
                            messageMap.put("chatMessageType", "text");
                            messageMap.put("chatUserId", selfUserId);
                            messageMap.put("chatUserName", userName);
                            messageMap.put("chatUserImageLink", chatUserImageLinkSharedPreference);
                            messageMap.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                            messageMap.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                            databaseReferenceVacancyChat.push().setValue(messageMap, new AyaRealtimeNode.CompletionListener() {
                                @Override
                                public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                    if (databaseError != null) {
                                        Timber.e(TAG, "Failed to write message", databaseError.toException());
                                    }
                                }
                            });

                            progressDialog = new ProgressDialog(CreateEditViewJobPostingActivity.this);
                            progressDialog.setMessage("Applying ....");
                            progressDialog.setTitle("Apply for the vacancy");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Timber.d(TAG, "Response VACANCY_APPLY_VACANCY " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error;
                                        String errorMessage;
                                        ResponseApplyVacancyModel responseApplyVacancyModel;

                                        if (!response.isEmpty()) {
                                            ResponseApplyVacancyObjectModel responseApplyVacancyObjectModel = mGson.fromJson(response, ResponseApplyVacancyObjectModel.class);
                                            error = responseApplyVacancyObjectModel.isError();
                                            errorMessage = responseApplyVacancyObjectModel.getErrorMessage();
                                            responseApplyVacancyModel = responseApplyVacancyObjectModel.getResponseApplyVacancyModel();

                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (responseApplyVacancyModel.isResult()) {
                                                    hasAppliedToTheVacancy = 1;
                                                    setSnackbar("Successfully applied for the vacancy !", "confirm");
                                                    progressDialog.dismiss();
                                                    setViews(view.getContext());
                                                } else {
                                                    hasAppliedToTheVacancy = 0;
                                                    setSnackbar(responseApplyVacancyModel.getMessage(), "alert");
                                                    progressDialog.dismiss();
                                                    setViews(view.getContext());
                                                }
                                            }
                                        } else {
                                            hasAppliedToTheVacancy = 0;
                                            setSnackbar("Unable to apply for the vacancy. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        hasAppliedToTheVacancy = 0;
                                        setSnackbar("Unable to apply for the vacancy. Please try again", "alert");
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

                                        Timber.d(TAG, "user_id " + USER_ID);
                                        Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                        params.put("vacancy_id", String.valueOf(vacancyId));
                                        Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
                                        params.put("room", vacancyRoom);
                                        Timber.d(TAG, "room " + vacancyRoom);
                                        params.put("message_firebase_id", firebaseFirstMessageId);
                                        Timber.d(TAG, "message_firebase_id " + firebaseFirstMessageId);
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
                                        Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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
                                        Timber.d(TAG, "Response VACANCY_APPLY_VACANCY " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error;
                                        String errorMessage;
                                        ResponseApplyVacancyModel responseApplyVacancyModel;

                                        if (!response.isEmpty()) {
                                            ResponseApplyVacancyObjectModel responseApplyVacancyObjectModel = mGson.fromJson(response, ResponseApplyVacancyObjectModel.class);
                                            error = responseApplyVacancyObjectModel.isError();
                                            errorMessage = responseApplyVacancyObjectModel.getErrorMessage();
                                            responseApplyVacancyModel = responseApplyVacancyObjectModel.getResponseApplyVacancyModel();

                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (responseApplyVacancyModel.isResult()) {
                                                    hasAppliedToTheVacancy = 1;
                                                    setSnackbar("Successfully applied for the vacancy !", "confirm");
                                                    progressDialog.dismiss();
                                                    setViews(view.getContext());
                                                } else {
                                                    hasAppliedToTheVacancy = 0;
                                                    setSnackbar(responseApplyVacancyModel.getMessage(), "alert");
                                                    progressDialog.dismiss();
                                                    setViews(view.getContext());
                                                }
                                            }
                                        } else {
                                            hasAppliedToTheVacancy = 0;
                                            setSnackbar("Unable to apply for the vacancy. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        hasAppliedToTheVacancy = 0;
                                        setSnackbar("Unable to apply for the vacancy. Please try again", "alert");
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

                                        Timber.d(TAG, "user_id " + USER_ID);
                                        Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                        params.put("vacancy_id", String.valueOf(vacancyId));
                                        Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
                                        params.put("room", vacancyRoom);
                                        Timber.d(TAG, "room " + vacancyRoom);
                                        params.put("message_firebase_id", firebaseFirstMessageId);
                                        Timber.d(TAG, "message_firebase_id " + firebaseFirstMessageId);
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
                                        Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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
                } else {
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("You don't have a job profile");
                    builder.setMessage("You have'nt created a job profile yet. " +
                            "A job profile is required to apply for vacancies. " +
                            "Would you like to create one right now ?");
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
                                    Intent intentYourApplications = new Intent(view.getContext(), ApplicationsActivity.class);
                                    intentYourApplications.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    intentYourApplications.putExtra("pager_position", 2);
                                    startActivity(intentYourApplications);
                                    finish();
                                }
                            });
                    builder.show();
                }
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setSize(FloatingActionButton.SIZE_MINI);
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (isCreator > 0) {
                    if (changesMade) {
                        if (!OTP_VERIFIED) {
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    view.getContext());
                            builder.setTitle(APP_NAME + " verification needed");
                            builder.setMessage("We need to verify your phone number through OTP before you can create a vacancy. " +
                                    "Would you like to verify right now ?");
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
                                            Intent intentOTPVerification = new Intent(view.getContext(), OtpUserApprovalActivity.class);
                                            intentOTPVerification.putExtra("otp_verify_type", "compulsory");
                                            intentOTPVerification.putExtra("next_activity", "result");
                                            startActivityForResult(intentOTPVerification, REQUEST_OTP_VERIFICATION_CREATE_VACANCY);
                                            Timber.d(TAG, "FAB OTP verification create a vacancy Clicked");
                                        }
                                    });
                            builder.show();

                        } else {
                            if (editTextTitle.getText().length() > 100) {
                                setSnackbar("Vacancy title has to be less than 100 characters", "alert");
                            } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Vacancy title cannot be blank", "alert");
                            } else if (editTextDescription.getText().length() > 500) {
                                setSnackbar("Vacancy description has to be less than 500 characters", "alert");
                            } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Vacancy description cannot be blank", "alert");
                            } else if (streamId == 0) {
                                setSnackbar("Please select a stream", "alert");
                            } else if (!streamSelected) {
                                setSnackbar("Please select a stream", "alert");
                            } else if (courseId == 0) {
                                setSnackbar("Please select a course", "alert");
                            } else if (!courseSelected) {
                                setSnackbar("Please select a course", "alert");
                            } else if (courseYearId == 0) {
                                setSnackbar("Please select a course year", "alert");
                            } else if (!courseYearSelected) {
                                setSnackbar("Please select a course year", "alert");
                            } else if (checkBoxHasCourseSem.isChecked() && (courseSemId == 0 || !courseSemSelected)) {
                                setSnackbar("Please select a course sem", "alert");
                            } else if (checkBoxHasCourseUnit.isChecked() && (courseUnitId == 0 || !courseUnitSelected)) {
                                setSnackbar("Please select a course unit", "alert");
                            } else if (subjectId == 0) {
                                setSnackbar("Please select a subject", "alert");
                            } else if (!subjectSelected) {
                                setSnackbar("Please select a subject", "alert");
                            } else if (editTextSalaryMinimum.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Minimum salary per lecture cannot be blank", "alert");
                            } else if (editTextSalaryMinimum.getText().length() > 6) {
                                setSnackbar("Minimum salary per lecture less than 6 digits", "alert");
                            } else if (editTextSalaryMaximum.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Maximum salary per lecture cannot be blank", "alert");
                            } else if (editTextSalaryMaximum.getText().length() > 6) {
                                setSnackbar("Maximum salary per lecture less than 6 digits", "alert");
                            } else if (editTextExperienceMinimum.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Minimum experience cannot be blank", "alert");
                            } else if (editTextExperienceMaximum.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Maximum experience cannot be blank", "alert");
                            } else if (editTextExperienceMaximum.getText().length() > 2) {
                                setSnackbar("Maximum experience has to be less than 2 digits", "alert");
                            } else if (editTextWorkingHoursStarting.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Starting working hours range cannot be blank", "alert");
                            } else if (editTextWorkingHoursEnding.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Ending working hours range cannot be blank", "alert");
                            } else if (editTextNumberOfHours.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Number of hours cannot be blank", "alert");
                            } else if (editTextNumberOfHours.getText().length() > 2) {
                                setSnackbar("Number of hours has to be less than 2 digits", "alert");
                            } else if (checkBoxIsSchool.isChecked() && !schoolSelected) {
                                setSnackbar("Please select a school", "alert");
                            } else {
                                boolean isOnline;
                                isOnline = General.isOnline();
                                if (isOnline) {
                                    progressDialog = new ProgressDialog(CreateEditViewJobPostingActivity.this);
                                    progressDialog.setMessage("Uploading ....");
                                    if (type.equalsIgnoreCase("create")) {
                                        progressDialog.setTitle("Creating new vacancy");
                                    } else {
                                        progressDialog.setTitle("Updating vacancy");
                                    }
                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();

                                    vacancyTitle = editTextTitle.getText().toString();
                                    vacancyDescription = editTextDescription.getText().toString();

                                    if (checkBoxHasImage.isChecked()) {
                                        vacancyHasImage = 1;
                                        vacancyImageLink = vacancyImageLink;
                                    } else {
                                        vacancyHasImage = 0;
                                        vacancyImageLink = "";
                                    }

                                    if (checkBoxDelete.isChecked()) {
                                        isDeleted = 1;
                                    } else {
                                        isDeleted = 0;
                                    }

                                    if (checkBoxHasCourseSem.isChecked()) {
                                        hasCourseSem = 1;
                                    } else {
                                        hasCourseSem = 0;
                                    }

                                    if (checkBoxHasCourseUnit.isChecked()) {
                                        hasCourseUnit = 1;
                                    } else {
                                        hasCourseUnit = 0;
                                    }

                                    salaryPerLectureMinimum = Double.parseDouble(editTextSalaryMinimum.getText().toString());
                                    salaryPerLectureMaximum = Double.parseDouble(editTextSalaryMaximum.getText().toString());

                                    expYearsMin = Integer.parseInt(editTextExperienceMinimum.getText().toString());
                                    expYearsMax = Integer.parseInt(editTextExperienceMaximum.getText().toString());

                                    startTime = editTextWorkingHoursStarting.getText().toString();
                                    endTime = editTextWorkingHoursEnding.getText().toString();

                                    numberOfHours = Integer.parseInt(editTextNumberOfHours.getText().toString());

                                    final Context context = view.getContext();
                                    String url = URL_API + VACANCY_CREATE_UPDATE_VACANCY;
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if (IS_COMPRESSED > 0) {
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Timber.d(TAG, "Response VACANCY_CREATE_UPDATE_VACANCY " + response);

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
                                                            setSnackbar("Vacancy has been created", "info");
                                                            progressDialog.dismiss();
                                                            finish();
                                                        }else{
                                                            setSnackbar("Unable to create assignment. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to create vacancy. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                setSnackbar("Unable to create vacancy. Please try again", "alert");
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

                                                Timber.d(TAG, "user_id " + USER_ID);
                                                Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                                Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                                Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                                Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                                Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                                                Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                                Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                                params.put("type", type);
                                                params.put("vacancy_id", String.valueOf(vacancyId));
                                                params.put("vacancy_type", vacancyType);
                                                params.put("vacancy_title", vacancyTitle);
                                                params.put("vacancy_description", vacancyDescription);
                                                params.put("vacancy_has_image", String.valueOf(vacancyHasImage));
                                                params.put("vacancy_image_link", vacancyImageLink);
                                                params.put("vacancy_stream_id", String.valueOf(streamId));
                                                params.put("vacancy_course_id", String.valueOf(courseId));
                                                params.put("vacancy_course_year_id", String.valueOf(courseYearId));
                                                params.put("vacancy_subject_id", String.valueOf(subjectId));
                                                params.put("vacancy_per_lecture_minimum", String.valueOf(salaryPerLectureMinimum));
                                                params.put("vacancy_per_lecture_maximum", String.valueOf(salaryPerLectureMaximum));
                                                params.put("vacancy_exp_minimum", String.valueOf(expYearsMin));
                                                params.put("vacancy_exp_maximum", String.valueOf(expYearsMax));
                                                params.put("vacancy_start_time", startTime);
                                                params.put("vacancy_end_time", endTime);
                                                params.put("vacancy_number_of_hours", String.valueOf(numberOfHours));
                                                params.put("vacancy_longitude", String.valueOf(longitude));
                                                params.put("vacancy_latitude", String.valueOf(latitude));
                                                params.put("is_deleted", String.valueOf(isDeleted));
                                                params.put("guest_school_id", String.valueOf(schoolId));
                                                params.put("vacancy_school_id", String.valueOf(schoolId));

                                                Timber.d(TAG, "type " + type);
                                                Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
                                                Timber.d(TAG, "vacancy_type " + vacancyType);
                                                Timber.d(TAG, "vacancy_title " + vacancyTitle);
                                                Timber.d(TAG, "vacancy_description " + vacancyDescription);
                                                Timber.d(TAG, "vacancy_has_image " + String.valueOf(vacancyHasImage));
                                                Timber.d(TAG, "vacancy_image_link " + vacancyImageLink);
                                                Timber.d(TAG, "vacancy_stream_id " + String.valueOf(streamId));
                                                Timber.d(TAG, "vacancy_course_id " + String.valueOf(courseId));
                                                Timber.d(TAG, "vacancy_course_year_id " + String.valueOf(courseYearId));
                                                Timber.d(TAG, "vacancy_subject_id " + String.valueOf(subjectId));
                                                Timber.d(TAG, "vacancy_per_lecture_minimum " + String.valueOf(salaryPerLectureMinimum));
                                                Timber.d(TAG, "vacancy_per_lecture_maximum " + String.valueOf(salaryPerLectureMaximum));
                                                Timber.d(TAG, "vacancy_exp_minimum " + String.valueOf(expYearsMin));
                                                Timber.d(TAG, "vacancy_exp_maximum " + String.valueOf(expYearsMax));
                                                Timber.d(TAG, "vacancy_start_time " + startTime);
                                                Timber.d(TAG, "vacancy_end_time " + endTime);
                                                Timber.d(TAG, "vacancy_number_of_hours " + String.valueOf(numberOfHours));
                                                Timber.d(TAG, "vacancy_longitude " + String.valueOf(longitude));
                                                Timber.d(TAG, "vacancy_latitude " + String.valueOf(latitude));
                                                Timber.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                                Timber.d(TAG, "guest_school_id " + String.valueOf(schoolId));
                                                Timber.d(TAG, "vacancy_school_id " + String.valueOf(schoolId));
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
                                                Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                                                Timber.d(TAG, "Response VACANCY_CREATE_UPDATE_VACANCY " + response);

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
                                                            setSnackbar("Vacancy has been created", "info");
                                                            progressDialog.dismiss();
                                                            finish();
                                                        }else{
                                                            setSnackbar("Unable to create assignment. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to create vacancy. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                setSnackbar("Unable to create vacancy. Please try again", "alert");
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

                                                Timber.d(TAG, "user_id " + USER_ID);
                                                Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                                Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                                Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                                Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                                Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                                                Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                                Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                                params.put("type", type);
                                                params.put("vacancy_id", String.valueOf(vacancyId));
                                                params.put("vacancy_type", vacancyType);
                                                params.put("vacancy_title", vacancyTitle);
                                                params.put("vacancy_description", vacancyDescription);
                                                params.put("vacancy_has_image", String.valueOf(vacancyHasImage));
                                                params.put("vacancy_image_link", vacancyImageLink);
                                                params.put("vacancy_stream_id", String.valueOf(streamId));
                                                params.put("vacancy_course_id", String.valueOf(courseId));
                                                params.put("vacancy_course_year_id", String.valueOf(courseYearId));
                                                params.put("vacancy_subject_id", String.valueOf(subjectId));
                                                params.put("vacancy_per_lecture_minimum", String.valueOf(salaryPerLectureMinimum));
                                                params.put("vacancy_per_lecture_maximum", String.valueOf(salaryPerLectureMaximum));
                                                params.put("vacancy_exp_minimum", String.valueOf(expYearsMin));
                                                params.put("vacancy_exp_maximum", String.valueOf(expYearsMax));
                                                params.put("vacancy_start_time", startTime);
                                                params.put("vacancy_end_time", endTime);
                                                params.put("vacancy_number_of_hours", String.valueOf(numberOfHours));
                                                params.put("vacancy_longitude", String.valueOf(longitude));
                                                params.put("vacancy_latitude", String.valueOf(latitude));
                                                params.put("is_deleted", String.valueOf(isDeleted));
                                                params.put("guest_school_id", String.valueOf(schoolId));
                                                params.put("vacancy_school_id", String.valueOf(schoolId));

                                                Timber.d(TAG, "type " + type);
                                                Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
                                                Timber.d(TAG, "vacancy_type " + vacancyType);
                                                Timber.d(TAG, "vacancy_title " + vacancyTitle);
                                                Timber.d(TAG, "vacancy_description " + vacancyDescription);
                                                Timber.d(TAG, "vacancy_has_image " + String.valueOf(vacancyHasImage));
                                                Timber.d(TAG, "vacancy_image_link " + vacancyImageLink);
                                                Timber.d(TAG, "vacancy_stream_id " + String.valueOf(streamId));
                                                Timber.d(TAG, "vacancy_course_id " + String.valueOf(courseId));
                                                Timber.d(TAG, "vacancy_course_year_id " + String.valueOf(courseYearId));
                                                Timber.d(TAG, "vacancy_subject_id " + String.valueOf(subjectId));
                                                Timber.d(TAG, "vacancy_per_lecture_minimum " + String.valueOf(salaryPerLectureMinimum));
                                                Timber.d(TAG, "vacancy_per_lecture_maximum " + String.valueOf(salaryPerLectureMaximum));
                                                Timber.d(TAG, "vacancy_exp_minimum " + String.valueOf(expYearsMin));
                                                Timber.d(TAG, "vacancy_exp_maximum " + String.valueOf(expYearsMax));
                                                Timber.d(TAG, "vacancy_start_time " + startTime);
                                                Timber.d(TAG, "vacancy_end_time " + endTime);
                                                Timber.d(TAG, "vacancy_number_of_hours " + String.valueOf(numberOfHours));
                                                Timber.d(TAG, "vacancy_longitude " + String.valueOf(longitude));
                                                Timber.d(TAG, "vacancy_latitude " + String.valueOf(latitude));
                                                Timber.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                                Timber.d(TAG, "guest_school_id " + String.valueOf(schoolId));
                                                Timber.d(TAG, "vacancy_school_id " + String.valueOf(schoolId));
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
                                                Timber.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                        }
                    } else {
                        finish();
                    }
                } else {
                    finish();
                }
            }
        });

        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setSize(FloatingActionButton.SIZE_MINI);
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit) {
                    canEdit = false;
                    type = "view";
                    setSnackbar("Editing disabled", "info");
                } else {
                    canEdit = true;
                    type = "update";
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        setViews(this);

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a vacancy";
        } else {
            stopLocationUpdates();
            /*Get individual stream*/
            vacancyId = getIntent().getIntExtra("vacancy_id", 0);
            Timber.d(TAG, "getIntExtra vacancyId " + String.valueOf(vacancyId));
            /*vacancyTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + vacancyTitle;*/
            if (vacancyId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewJobPostingActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching vacancy details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + VACANCY_GET_INDIVIDUAL_VACANCY;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Timber.d(TAG, "Response VACANCY_GET_INDIVIDUAL_VACANCY " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get vacancy details. Please try again", "info");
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

                            Timber.d(TAG, "user_id " + USER_ID);
                            Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                            Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                            Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                            Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                            Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                            Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                            Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                            params.put("vacancy_id", String.valueOf(vacancyId));
                            Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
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
                            Timber.d(TAG, "Response VACANCY_GET_INDIVIDUAL_VACANCY " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get vacancy details. Please try again", "info");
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

                            Timber.d(TAG, "user_id " + USER_ID);
                            Timber.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                            Timber.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                            Timber.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                            Timber.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                            Timber.d(TAG, "is_prime " + IS_PRIME_STRING);
                            Timber.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                            Timber.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                            params.put("vacancy_id", String.valueOf(vacancyId));
                            Timber.d(TAG, "vacancy_id " + String.valueOf(vacancyId));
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

               // Timber.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.hide();
               //     Timber.d(TAG, "keyboard is open");
                } else {
                    // keyboard is closed
                    if (isCreator > 0) {
                        fabSend.show();
                        if(type.equalsIgnoreCase("create")){
                            fabEdit.hide();
                        }else{
                            fabEdit.show();
                        }
                    } else {
                        fabSend.show();
                        fabEdit.hide();
                    }
                 //   Timber.d(TAG, "keyboard is closed");
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualVacancyModel individualVacancyModel;

        if (!response.isEmpty()) {
            IndividualVacancyObjectModel individualVacancyObjectModel = mGson.fromJson(response, IndividualVacancyObjectModel.class);
            error = individualVacancyObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get vacancy details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualVacancyModel = individualVacancyObjectModel.getIndividualVacancyModel();
                if (individualVacancyModel != null) {
                    /*Set model variables and call setView*/
                    vacancyId = individualVacancyModel.getVacancyId();
                    vacancyTitle = individualVacancyModel.getVacancyTitle();
                    vacancyDescription = individualVacancyModel.getVacancyDescription();
                    vacancyHasImage = individualVacancyModel.getVacancyHasImage();
                    vacancyImageLink = individualVacancyModel.getVacancyImageLink();

                    isDeleted = individualVacancyModel.getIsDeleted();

                    createdByName = individualVacancyModel.getCreatedByUserName();
                    createdByHasImage = individualVacancyModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualVacancyModel.getCreatedByUserImageLink();
                    createdByAbb = individualVacancyModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualVacancyModel.getCreatedByUserSubAccountType();
                    createdByDate = individualVacancyModel.getDateCreated();
                    createdByDateTag = individualVacancyModel.getDateModified();

                    subjectId = individualVacancyModel.getSubjectId();
                    subjectTitle = individualVacancyModel.getSubjectTitle();
                    subjectAbb = individualVacancyModel.getSubjectAbb();
                    subjectHasImage = individualVacancyModel.getSubjectHasImage();
                    subjectImageLink = individualVacancyModel.getSubjectImageLink();

                    streamId = individualVacancyModel.getStreamId();
                    streamTitle = individualVacancyModel.getStreamTitle();
                    streamAbb = individualVacancyModel.getStreamAbb();
                    streamHasImage = individualVacancyModel.getStreamHasImage();
                    streamImageLink = individualVacancyModel.getStreamImageLink();

                    courseId = individualVacancyModel.getCourseId();
                    courseTitle = individualVacancyModel.getCourseTitle();
                    courseAbb = individualVacancyModel.getCourseAbb();
                    courseHasImage = individualVacancyModel.getCourseHasImage();
                    courseImageLink = individualVacancyModel.getCourseImageLink();

                    courseYearId = individualVacancyModel.getCourseYearId();
                    courseYearTitle = individualVacancyModel.getCourseYearTitle();
                    courseYearAbb = individualVacancyModel.getCourseYearAbb();
                    courseYearHasImage = individualVacancyModel.getCourseYearHasImage();
                    courseYearImageLink = individualVacancyModel.getCourseYearImageLink();

                    hasCourseSem = individualVacancyModel.getHasCourseSem();
                    courseSemId = individualVacancyModel.getCourseSemId();
                    courseSemTitle = individualVacancyModel.getCourseSemTitle();
                    courseSemAbb = individualVacancyModel.getCourseSemAbb();
                    courseSemHasImage = individualVacancyModel.getCourseSemHasImage();
                    courseSemImageLink = individualVacancyModel.getCourseSemImageLink();

                    hasCourseUnit = individualVacancyModel.getHasCourseUnit();
                    courseUnitId = individualVacancyModel.getCourseUnitId();
                    courseUnitTitle = individualVacancyModel.getCourseUnitTitle();
                    courseUnitAbb = individualVacancyModel.getCourseUnitAbb();
                    courseUnitHasImage = individualVacancyModel.getCourseUnitHasImage();
                    courseUnitImageLink = individualVacancyModel.getCourseUnitImageLink();

                    salaryPerLectureMinimum = individualVacancyModel.getSalaryPerLectureMinimum();
                    salaryPerLectureMaximum = individualVacancyModel.getSalaryPerLectureMaximum();
                    expYearsMin = individualVacancyModel.getExpYearsMin();
                    expYearsMax = individualVacancyModel.getExpYearsMax();
                    startTime = individualVacancyModel.getStartTime();
                    endTime = individualVacancyModel.getEndTime();
                    numberOfHours = individualVacancyModel.getNumberOfHours();
                    localAddress = individualVacancyModel.getLocalAddress();
                    isClosed = individualVacancyModel.getIsClosed();
                    dateClosed = individualVacancyModel.getDateClosed();
                    numberOfApplicants = individualVacancyModel.getNumberOfApplicants();
                    vacancyType = individualVacancyModel.getVacancyType();

                    isSchool = individualVacancyModel.getIsSchool();
                    isPrimeSchool = individualVacancyModel.getIsPrimeSchool();
                    schoolId = individualVacancyModel.getSchoolId();
                    schoolTitle = individualVacancyModel.getSchoolTitle();
                    schoolHasImage = individualVacancyModel.getSchoolHasImage();
                    schoolImageLink = individualVacancyModel.getSchoolImageLink();
                    schoolAbb = individualVacancyModel.getSchoolAbb();
                    isCreator = individualVacancyModel.getIsCreator();
                    hasAppliedToTheVacancy = individualVacancyModel.getHasAppliedToTheVacancy();

                    if (streamId != 0) {
                        streamSelected = true;
                    } else {
                        streamSelected = false;
                    }

                    if (courseId != 0) {
                        courseSelected = true;
                    } else {
                        courseSelected = false;
                    }

                    if (courseYearId != 0) {
                        courseYearSelected = true;
                    } else {
                        courseYearSelected = false;
                    }

                    if (courseSemId != 0) {
                        courseSemSelected = true;
                    } else {
                        courseSemSelected = false;
                    }

                    if (courseUnitId != 0) {
                        courseUnitSelected = true;
                    } else {
                        courseUnitSelected = false;
                    }

                    if (subjectId != 0) {
                        subjectSelected = true;
                    } else {
                        subjectSelected = false;
                    }

                    if (isSchool > 0) {
                        if (schoolId != 0) {
                            schoolSelected = true;
                        } else {
                            schoolSelected = false;
                        }
                    }

                    editTextExperienceMinimum.setText(String.valueOf(expYearsMin));

                    editTextExperienceMaximum.setText(String.valueOf(expYearsMax));

                    if (isCreator > 0) {
                        activityTitle = "Update vacancy";
                    } else {
                        activityTitle = "View vacancy";
                    }

                    textViewActivityTitle.setText(activityTitle);

                    if (vacancyHasImage == 0) {
                        AnimationHelper.collapse(squareLayoutImage);
                        checkBoxHasImage.setChecked(false);
                    } else {
                        AnimationHelper.expand(squareLayoutImage);
                        checkBoxHasImage.setChecked(true);
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get vacancy details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get vacancy details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(true);

            checkBoxIsSchool.setEnabled(false);
            checkBoxIsPrimeSchool.setEnabled(false);

            checkBoxHasCourseSem.setEnabled(false);
            checkBoxHasCourseUnit.setEnabled(false);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);

            textInputLayoutSalaryMinimum.setEnabled(true);
            textInputLayoutSalaryMaximum.setEnabled(true);

            textInputLayoutExperienceMinimum.setEnabled(true);
            textInputLayoutExperienceMaximum.setEnabled(true);

            textInputLayoutWorkingHoursStarting.setEnabled(true);
            textInputLayoutWorkingHoursEnding.setEnabled(true);
            textInputLayoutNumberOfHours.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);

            editTextSalaryMinimum.setEnabled(true);
            editTextSalaryMaximum.setEnabled(true);

            editTextExperienceMinimum.setEnabled(true);
            editTextExperienceMaximum.setEnabled(true);

            editTextWorkingHoursStarting.setEnabled(true);
            editTextWorkingHoursEnding.setEnabled(true);
            editTextNumberOfHours.setEnabled(true);


            AnimationHelper.expand(buttonSelectStream);
            buttonSelectStream.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourse);
            buttonSelectCourse.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourseSem);
            buttonSelectCourseSem.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourseUnit);
            buttonSelectCourseUnit.setEnabled(true);

            AnimationHelper.expand(buttonSelectSchool);
            buttonSelectSchool.setEnabled(true);


            imageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, R.color.ColorRed));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.ColorRed)));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);

            checkBoxIsSchool.setEnabled(false);
            checkBoxIsPrimeSchool.setEnabled(false);

            checkBoxHasCourseSem.setEnabled(false);
            checkBoxHasCourseUnit.setEnabled(false);


            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);

            textInputLayoutSalaryMinimum.setEnabled(false);
            textInputLayoutSalaryMaximum.setEnabled(false);

            textInputLayoutExperienceMinimum.setEnabled(false);
            textInputLayoutExperienceMaximum.setEnabled(false);

            textInputLayoutWorkingHoursStarting.setEnabled(false);
            textInputLayoutWorkingHoursEnding.setEnabled(false);
            textInputLayoutNumberOfHours.setEnabled(false);


            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);

            editTextSalaryMinimum.setEnabled(false);
            editTextSalaryMaximum.setEnabled(false);

            editTextExperienceMinimum.setEnabled(false);
            editTextExperienceMaximum.setEnabled(false);

            editTextWorkingHoursStarting.setEnabled(false);
            editTextWorkingHoursEnding.setEnabled(false);
            editTextNumberOfHours.setEnabled(false);


            AnimationHelper.collapse(buttonSelectStream);
            buttonSelectStream.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourse);
            buttonSelectCourse.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseSem);
            buttonSelectCourseSem.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseUnit);
            buttonSelectCourseUnit.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSchool);
            buttonSelectSchool.setEnabled(false);


            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if (isCreator > 0) {
            /*Do nothing*/
        } else {
            if (hasAppliedToTheVacancy > 0) {
                buttonVacancyStatus.setText("Applied");
                buttonVacancyStatus.setTextColor(ContextCompat.getColor(buttonVacancyStatus.getContext(), R.color.ColorWhite));
                buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(buttonVacancyStatus.getContext(), R.color.ColorAttendanceLate));

            } else {
                buttonVacancyStatus.setText("APPLY");
                buttonVacancyStatus.setTextColor(ContextCompat.getColor(buttonVacancyStatus.getContext(), R.color.ColorWhite));
                buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(buttonVacancyStatus.getContext(), R.color.MainColorPrimary));
            }
        }

        textViewActivityTitle.setText(activityTitle);

        if (!vacancyTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(vacancyTitle);
        }

        if (!vacancyDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(vacancyDescription);
        }


        if (salaryPerLectureMinimum > 0) {
            editTextSalaryMinimum.setText(String.valueOf(salaryPerLectureMinimum));
        }

        if (salaryPerLectureMaximum > 0) {
            editTextSalaryMaximum.setText(String.valueOf(salaryPerLectureMaximum));
        }


        if (!startTime.equalsIgnoreCase("")) {
            editTextWorkingHoursStarting.setText(startTime);
        }

        if (!endTime.equalsIgnoreCase("")) {
            editTextWorkingHoursEnding.setText(endTime);
        }

        if (numberOfHours > 0) {
            editTextNumberOfHours.setText(String.valueOf(numberOfHours));
        }


        if (hasCourseSem > 0) {
            checkBoxHasCourseSem.setChecked(true);
        } else {
            checkBoxHasCourseSem.setChecked(false);
        }

        if (hasCourseUnit > 0) {
            checkBoxHasCourseUnit.setChecked(true);
        } else {
            checkBoxHasCourseUnit.setChecked(false);
        }

        if (isSchool > 0) {
            checkBoxIsSchool.setChecked(true);
        } else {
            checkBoxIsSchool.setChecked(false);
        }

        if (isPrimeSchool > 0) {
            checkBoxIsPrimeSchool.setChecked(true);
        } else {
            checkBoxIsPrimeSchool.setChecked(false);
        }

        if (streamSelected) {
            AnimationHelper.expand(linearLayoutMainStream);
        } else {
            AnimationHelper.collapse(linearLayoutMainStream);
        }

        if (courseSelected) {
            AnimationHelper.expand(linearLayoutMainCourse);
        } else {
            AnimationHelper.collapse(linearLayoutMainCourse);
        }

        if (courseYearSelected) {
            AnimationHelper.expand(linearLayoutMainCourseYear);
        } else {
            AnimationHelper.collapse(linearLayoutMainCourseYear);
        }

        if (courseSemSelected) {
            AnimationHelper.expand(linearLayoutMainCourseSem);
            checkBoxHasCourseSem.setChecked(true);
        } else {
            AnimationHelper.collapse(linearLayoutMainCourseSem);
            checkBoxHasCourseSem.setChecked(false);
        }

        if (courseUnitSelected) {
            AnimationHelper.expand(linearLayoutMainCourseUnit);
            checkBoxHasCourseUnit.setChecked(true);
        } else {
            AnimationHelper.collapse(linearLayoutMainCourseUnit);
            checkBoxHasCourseUnit.setChecked(false);
        }

        if (schoolSelected) {
            AnimationHelper.expand(linearLayoutMainSchool);
        } else {
            AnimationHelper.collapse(linearLayoutMainSchool);
        }

        if (subjectSelected) {
            AnimationHelper.expand(linearLayoutMainSubject);
        } else {
            AnimationHelper.collapse(linearLayoutMainSubject);
        }

        /*Circle Image Code*/
        if (vacancyHasImage > 0) {
            if (vacancyImageLink != null) {
                if (vacancyImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(vacancyImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(vacancyImageLink)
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

        if (streamSelected) {
            if (streamHasImage > 0) {
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.VISIBLE);
                circleImageViewImagePicStream.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStream.setVisibility(GONE);
                textViewAbbStream.setVisibility(GONE);

                if (streamImageLink != null) {
                    if (streamImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(streamImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicStream);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(streamImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicStream);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicStream.getContext()).clear(
                            circleImageViewImagePicStream.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicStream.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicStream.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicStream.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewStream.setVisibility(GONE);
                circleImageViewImagePicStream.setVisibility(GONE);

                relativeLayoutInnerTextViewStream.setVisibility(View.VISIBLE);
                textViewAbbStream.setVisibility(View.VISIBLE);

                textViewAbbStream.setText(streamAbb);
                textViewAbbStream.setTypeface(mTypefaceHeading);
                textViewAbbStream.setTextColor(ContextCompat.getColor(textViewAbbStream.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewStream.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStream.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbStream.setBackground(ContextCompat.getDrawable(textViewAbbStream.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewStreamTitle.setText(streamTitle);
            textViewStreamTitle.setTypeface(mTypefaceHeading);
            textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (courseSelected) {
            if (courseHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourse.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourse.setVisibility(GONE);
                textViewAbbCourse.setVisibility(GONE);

                if (courseImageLink != null) {
                    if (courseImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourse);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourse);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourse.getContext()).clear(
                            circleImageViewImagePicCourse.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourse.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourse.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourse.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourse.setVisibility(GONE);
                circleImageViewImagePicCourse.setVisibility(GONE);

                relativeLayoutInnerTextViewCourse.setVisibility(View.VISIBLE);
                textViewAbbCourse.setVisibility(View.VISIBLE);

                textViewAbbCourse.setText(courseAbb);
                textViewAbbCourse.setTypeface(mTypefaceHeading);
                textViewAbbCourse.setTextColor(ContextCompat.getColor(textViewAbbCourse.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewCourse.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourse.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourse.setBackground(ContextCompat.getDrawable(textViewAbbCourse.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseTitle.setText(courseTitle);
            textViewCourseTitle.setTypeface(mTypefaceHeading);
            textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (courseYearSelected) {
            if (courseYearHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourseYear.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseYear.setVisibility(GONE);
                textViewAbbCourseYear.setVisibility(GONE);

                if (courseYearImageLink != null) {
                    if (courseYearImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseYear);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseYear);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourseYear.getContext()).clear(
                            circleImageViewImagePicCourseYear.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourseYear.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourseYear.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourseYear.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(GONE);
                circleImageViewImagePicCourseYear.setVisibility(GONE);

                relativeLayoutInnerTextViewCourseYear.setVisibility(View.VISIBLE);
                textViewAbbCourseYear.setVisibility(View.VISIBLE);

                textViewAbbCourseYear.setText(courseYearAbb);
                textViewAbbCourseYear.setTypeface(mTypefaceHeading);
                textViewAbbCourseYear.setTextColor(ContextCompat.getColor(textViewAbbCourseYear.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewCourseYear.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseYear.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourseYear.setBackground(ContextCompat.getDrawable(textViewAbbCourseYear.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseYearTitle.setText(courseYearTitle);
            textViewCourseYearTitle.setTypeface(mTypefaceHeading);
            textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (courseSemSelected) {
            if (courseSemHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourseSem.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseSem.setVisibility(GONE);
                textViewAbbCourseSem.setVisibility(GONE);

                if (courseSemImageLink != null) {
                    if (courseSemImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseSem);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseSem);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourseSem.getContext()).clear(
                            circleImageViewImagePicCourseSem.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourseSem.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourseSem.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourseSem.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(GONE);
                circleImageViewImagePicCourseSem.setVisibility(GONE);

                relativeLayoutInnerTextViewCourseSem.setVisibility(View.VISIBLE);
                textViewAbbCourseSem.setVisibility(View.VISIBLE);

                textViewAbbCourseSem.setText(courseSemAbb);
                textViewAbbCourseSem.setTypeface(mTypefaceHeading);
                textViewAbbCourseSem.setTextColor(ContextCompat.getColor(textViewAbbCourseSem.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewCourseSem.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseSem.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourseSem.setBackground(ContextCompat.getDrawable(textViewAbbCourseSem.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseSemTitle.setText(courseSemTitle);
            textViewCourseSemTitle.setTypeface(mTypefaceHeading);
            textViewCourseSemTitle.setTextColor(ContextCompat.getColor(textViewCourseSemTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (courseUnitSelected) {
            if (courseUnitHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourseUnit.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseUnit.setVisibility(GONE);
                textViewAbbCourseUnit.setVisibility(GONE);

                if (courseUnitImageLink != null) {
                    if (courseUnitImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseUnit);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseUnit);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourseUnit.getContext()).clear(
                            circleImageViewImagePicCourseUnit.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourseUnit.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourseUnit.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourseUnit.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(GONE);
                circleImageViewImagePicCourseUnit.setVisibility(GONE);

                relativeLayoutInnerTextViewCourseUnit.setVisibility(View.VISIBLE);
                textViewAbbCourseUnit.setVisibility(View.VISIBLE);

                textViewAbbCourseUnit.setText(courseUnitAbb);
                textViewAbbCourseUnit.setTypeface(mTypefaceHeading);
                textViewAbbCourseUnit.setTextColor(ContextCompat.getColor(textViewAbbCourseUnit.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewCourseUnit.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseUnit.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourseUnit.setBackground(ContextCompat.getDrawable(textViewAbbCourseUnit.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseUnitTitle.setText(courseUnitTitle);
            textViewCourseUnitTitle.setTypeface(mTypefaceHeading);
            textViewCourseUnitTitle.setTextColor(ContextCompat.getColor(textViewCourseUnitTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (subjectSelected) {
            if (subjectHasImage > 0) {
                relativeLayoutOuterCircleImageViewSubject.setVisibility(View.VISIBLE);
                circleImageViewImagePicSubject.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewSubject.setVisibility(GONE);
                textViewAbbSubject.setVisibility(GONE);

                if (subjectImageLink != null) {
                    if (subjectImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(subjectImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicSubject);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(subjectImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicSubject);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicSubject.getContext()).clear(
                            circleImageViewImagePicSubject.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicSubject.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewSubject.setVisibility(GONE);
                circleImageViewImagePicSubject.setVisibility(GONE);

                relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                textViewAbbSubject.setVisibility(View.VISIBLE);

                textViewAbbSubject.setText(subjectAbb);
                textViewAbbSubject.setTypeface(mTypefaceHeading);
                textViewAbbSubject.setTextColor(ContextCompat.getColor(textViewAbbSubject.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbSubject.setBackground(ContextCompat.getDrawable(textViewAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewSubjectTitle.setText(subjectTitle);
            textViewSubjectTitle.setTypeface(mTypefaceHeading);
            textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (schoolSelected) {
            if (schoolHasImage > 0) {
                relativeLayoutOuterCircleImageViewSchool.setVisibility(View.VISIBLE);
                circleImageViewImagePicSchool.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewSchool.setVisibility(GONE);
                textViewAbbSchool.setVisibility(GONE);

                if (schoolImageLink != null) {
                    if (schoolImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(schoolImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicSchool);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(schoolImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicSchool);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicSchool.getContext()).clear(
                            circleImageViewImagePicSchool.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicSchool.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicSchool.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicSchool.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewSchool.setVisibility(GONE);
                circleImageViewImagePicSchool.setVisibility(GONE);

                relativeLayoutInnerTextViewSchool.setVisibility(View.VISIBLE);
                textViewAbbSchool.setVisibility(View.VISIBLE);

                textViewAbbSchool.setText(schoolAbb);
                textViewAbbSchool.setTypeface(mTypefaceHeading);
                textViewAbbSchool.setTextColor(ContextCompat.getColor(textViewAbbSchool.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewSchool.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSchool.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbSchool.setBackground(ContextCompat.getDrawable(textViewAbbSchool.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewSchoolTitle.setText(schoolTitle);
            textViewSchoolTitle.setTypeface(mTypefaceHeading);
            textViewSchoolTitle.setTextColor(ContextCompat.getColor(textViewSchoolTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewStreamTag.setText("Stream - ");
        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCourseYearTag.setText("Course year - ");
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCourseSemTag.setText("Course sem - ");
        textViewCourseSemTag.setTypeface(mTypefaceSubHeading);
        textViewCourseSemTag.setTextColor(ContextCompat.getColor(textViewCourseSemTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCourseUnitTag.setText("Course unit - ");
        textViewCourseUnitTag.setTypeface(mTypefaceSubHeading);
        textViewCourseUnitTag.setTextColor(ContextCompat.getColor(textViewCourseUnitTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewSchoolTag.setText("School - ");
        textViewSchoolTag.setTypeface(mTypefaceSubHeading);
        textViewSchoolTag.setTextColor(ContextCompat.getColor(textViewSchoolTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewSalaryTitle.setText("Salary range per lecture in ₹ - ");
        textViewSalaryTitle.setTypeface(mTypefaceSubHeading);
        textViewSalaryTitle.setTextColor(ContextCompat.getColor(textViewSalaryTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewExperienceTitle.setText("Experience range in years - ");
        textViewExperienceTitle.setTypeface(mTypefaceSubHeading);
        textViewExperienceTitle.setTextColor(ContextCompat.getColor(textViewExperienceTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewWorkingHoursTitle.setText("Working hours range and number of hours per lecture - ");
        textViewWorkingHoursTitle.setTypeface(mTypefaceSubHeading);
        textViewWorkingHoursTitle.setTextColor(ContextCompat.getColor(textViewWorkingHoursTitle.getContext(), ColorProvider.ColorSecondaryText()));

        switch (USER_ACCOUNT_TYPE.toLowerCase()) {
            case "student": {
                if (vacancyType.equalsIgnoreCase("prime_student")) {
                    textViewVacancyType.setVisibility(View.GONE);
                    cardViewSchool.setVisibility(View.GONE);
                }
            }
            break;

            case "guardian": {
                if (vacancyType.equalsIgnoreCase("prime_guardian")) {
                    textViewVacancyType.setVisibility(View.GONE);
                    cardViewSchool.setVisibility(View.GONE);
                }
            }
            break;

            case "staff":
            case "schooladmin": {
                if (vacancyType.equalsIgnoreCase("prime_school")) {
                    textViewVacancyType.setVisibility(View.GONE);
                    cardViewSchool.setVisibility(View.GONE);
                }
            }
            break;

            case "guest": {
                if (vacancyType.equalsIgnoreCase("guest_parent")) {
                    textViewVacancyType.setVisibility(View.GONE);
                    cardViewSchool.setVisibility(View.GONE);
                }
            }
            break;

            case "main": {
                if (vacancyType.equalsIgnoreCase("prime_school")) {
                    cardViewSchool.setVisibility(View.VISIBLE);
                    if (isSchool > 0) {
                        if (isPrimeSchool > 0) {
                            vacancyType = "prime_school";
                        } else {
                            vacancyType = "guest_school";
                        }
                    }
                } else if (vacancyType.equalsIgnoreCase("guest_school")) {
                    cardViewSchool.setVisibility(View.VISIBLE);
                    if (isSchool > 0) {
                        if (isPrimeSchool > 0) {
                            vacancyType = "prime_school";
                        } else {
                            vacancyType = "guest_school";
                        }
                    }
                }

                textViewVacancyType.setVisibility(View.VISIBLE);
                textViewVacancyType.setText("Vacancy type - " + vacancyType);
                textViewVacancyType.setTypeface(mTypefaceSubHeading);
                textViewVacancyType.setTextColor(ContextCompat.getColor(textViewExperienceTitle.getContext(), ColorProvider.ColorSecondaryText()));
            }
            break;
        }

        if (!type.equalsIgnoreCase("create")) {
            cardViewCreatedBy.setVisibility(View.VISIBLE);
            textViewCreatedByTitle.setVisibility(View.VISIBLE);
            linearLayoutMainCreatedBy.setVisibility(View.VISIBLE);
            relativeLayoutImageMainCreateBy.setVisibility(View.VISIBLE);
            textViewCreatedByName.setVisibility(View.VISIBLE);
            textViewCreatedByDate.setVisibility(View.VISIBLE);
            textViewCreatedByDateTag.setVisibility(View.VISIBLE);
            cardViewStream.setVisibility(View.VISIBLE);
            cardViewCourse.setVisibility(View.VISIBLE);
            cardViewCourseYear.setVisibility(View.VISIBLE);
            cardViewCourseSem.setVisibility(View.VISIBLE);
            cardViewCourseUnit.setVisibility(View.VISIBLE);
            cardViewSubject.setVisibility(View.VISIBLE);

            buttonSelectStream.setVisibility(View.GONE);
            buttonSelectCourse.setVisibility(View.GONE);
            buttonSelectCourseYear.setVisibility(View.GONE);
            buttonSelectCourseSem.setVisibility(View.GONE);
            buttonSelectCourseUnit.setVisibility(View.GONE);
            buttonSelectSubject.setVisibility(View.GONE);
            buttonSelectSchool.setVisibility(View.GONE);

            buttonVacancyStatus.setTypeface(mTypefaceHeading);

            if (type.equalsIgnoreCase("view")) {
                if (isCreator > 0) {
                    buttonVacancyStatus.setVisibility(View.GONE);
                    buttonVacancyStatus.setEnabled(false);
                    fabEdit.show();
                    fabSend.show();

                    cardViewDelete.setVisibility(View.VISIBLE);
                    checkBoxDelete.setVisibility(View.VISIBLE);
                    cardViewCloseVacancy.setVisibility(View.VISIBLE);
                    buttonVacancyStatus.setVisibility(View.GONE);
                } else {
                    buttonVacancyStatus.setVisibility(View.VISIBLE);
                    buttonVacancyStatus.setEnabled(true);
                    fabEdit.hide();
                    fabSend.hide();

                    cardViewDelete.setVisibility(View.GONE);
                    checkBoxDelete.setVisibility(View.GONE);
                    cardViewCloseVacancy.setVisibility(View.GONE);
                    buttonVacancyStatus.setVisibility(View.VISIBLE);
                }
            } else {
                buttonVacancyStatus.setVisibility(View.GONE);
                buttonVacancyStatus.setEnabled(false);
                fabEdit.show();
                fabSend.show();
            }

            if (isClosed > 0) {
                buttonCloseVacancy.setText("Vacancy is closed");
                buttonCloseVacancy.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));
                buttonCloseVacancy.setBackgroundColor(ContextCompat.getColor(context, R.color.ColorRed));
            } else {
                buttonCloseVacancy.setText("Close Vacancy");
                buttonCloseVacancy.setTextColor(ContextCompat.getColor(context, R.color.ColorWhite));
                buttonCloseVacancy.setBackgroundColor(ContextCompat.getColor(context, R.color.MainColorPrimary));
            }
            buttonCloseVacancy.setTypeface(mTypefaceHeading);

            textViewNumberOfApplicants.setText("Number of applicants - " + String.valueOf(numberOfApplicants));
            textViewNumberOfApplicants.setTypeface(mTypefaceSubHeading);
            textViewNumberOfApplicants.setTextColor(ContextCompat.getColor(textViewExperienceTitle.getContext(), ColorProvider.ColorSecondaryText()));

            if (isDeleted > 0) {
                checkBoxDelete.setChecked(true);
            } else {
                checkBoxDelete.setChecked(false);
            }

            if (createdByHasImage > 0) {
                relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.VISIBLE);
                circleImageViewImagePicCreatedBy.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCreatedBy.setVisibility(GONE);
                textViewAbbCreatedBy.setVisibility(GONE);

                if (createdByUserImageLink != null) {
                    if (createdByUserImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(createdByUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCreatedBy);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(createdByUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCreatedBy);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCreatedBy.getContext()).clear(
                            circleImageViewImagePicCreatedBy.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCreatedBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(createdByUserSubAccountType)));
                circleImageViewImagePicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(GONE);
                circleImageViewImagePicCreatedBy.setVisibility(GONE);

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

            textViewCreatedByName.setText(createdByName);
            textViewCreatedByName.setTypeface(mTypefaceHeading);
            textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(), ColorProvider.ColorPrimary(createdByUserSubAccountType)));

            textViewCreatedByDate.setText("Date created - " + createdByDate);
            textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
            textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(), ColorProvider.ColorSecondaryText()));

            textViewCreatedByDateTag.setText(createdByDateTag);
            textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
            textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(), ColorProvider.ColorSecondaryText()));
        } else {
            buttonVacancyStatus.setVisibility(View.GONE);
            buttonVacancyStatus.setEnabled(false);

            checkBoxHasImage.setEnabled(true);

            checkBoxIsSchool.setEnabled(true);
            checkBoxIsPrimeSchool.setEnabled(true);

            checkBoxHasCourseSem.setEnabled(true);
            checkBoxHasCourseUnit.setEnabled(true);

            activityTitle = "Create a vacancy";
            textViewActivityTitle.setText(activityTitle);

            buttonSelectStream.setText("Select stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            buttonSelectCourse.setText("Select course");
            buttonSelectCourse.setTypeface(mTypefaceHeading);

            buttonSelectCourseYear.setText("Select course year");
            buttonSelectCourseYear.setTypeface(mTypefaceHeading);

            buttonSelectCourseSem.setText("Select course sem");
            buttonSelectCourseSem.setTypeface(mTypefaceHeading);

            buttonSelectCourseUnit.setText("Select course unit");
            buttonSelectCourseUnit.setTypeface(mTypefaceHeading);

            buttonSelectSubject.setText("Select subject");
            buttonSelectSubject.setTypeface(mTypefaceHeading);

            buttonSelectSchool.setText("Select school");
            buttonSelectSchool.setTypeface(mTypefaceHeading);

            switch (USER_ACCOUNT_TYPE.toLowerCase()) {
                case "student": {
                    vacancyType = "prime_student";
                    cardViewSchool.setVisibility(View.GONE);
                }
                break;

                case "guardian": {
                    vacancyType = "prime_guardian";
                    cardViewSchool.setVisibility(View.GONE);
                }
                break;

                case "staff":
                case "schooladmin": {
                    vacancyType = "prime_school";
                    cardViewSchool.setVisibility(View.GONE);
                }
                break;

                case "guest": {
                    vacancyType = "guest_parent";
                    cardViewSchool.setVisibility(View.GONE);
                }
                break;

                case "main": {
                    cardViewSchool.setVisibility(View.VISIBLE);
                    if (isSchool > 0) {
                        if (isPrimeSchool > 0) {
                            vacancyType = "prime_school";
                        } else {
                            vacancyType = "guest_school";
                        }
                    }
                }
                break;
            }

            fabEdit.hide();
            cardViewDelete.setVisibility(GONE);
            checkBoxDelete.setVisibility(GONE);
            cardViewCloseVacancy.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            textViewCreatedByTitle.setVisibility(GONE);
            linearLayoutMainCreatedBy.setVisibility(GONE);
            relativeLayoutImageMainCreateBy.setVisibility(GONE);
            textViewCreatedByName.setVisibility(GONE);
            textViewCreatedByDate.setVisibility(GONE);
            textViewCreatedByDateTag.setVisibility(GONE);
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
                            ActivityCompat.requestPermissions(CreateEditViewJobPostingActivity.this,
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
                }
                break;

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }
                break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Timber.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    vacancyImageLink = data.getStringExtra("file_path");

                    if (vacancyImageLink != null) {
                        if (vacancyImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(vacancyImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(vacancyImageLink)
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

                case REQUEST_SELECT_STREAM: {
                    streamImageLink = data.getStringExtra("select_image_link");
                    streamHasImage = data.getIntExtra("select_has_image", 0);
                    streamTitle = data.getStringExtra("select_title");
                    streamAbb = data.getStringExtra("select_abb");
                    streamSelected = true;
                    int receivedStreamId = data.getIntExtra("select_id", 0);
                    if (streamId == 0) {
                        streamId = receivedStreamId;
                    } else if (streamId == receivedStreamId) {
                        streamId = receivedStreamId;
                    } else {
                        streamId = receivedStreamId;
                        courseSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Stream selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_COURSE: {
                    courseImageLink = data.getStringExtra("select_image_link");
                    courseHasImage = data.getIntExtra("select_has_image", 0);
                    courseTitle = data.getStringExtra("select_title");
                    courseAbb = data.getStringExtra("select_abb");
                    courseSelected = true;
                    int receivedCourseId = data.getIntExtra("select_id", 0);
                    if (courseId == 0) {
                        courseId = receivedCourseId;
                    } else if (courseId == receivedCourseId) {
                        courseId = receivedCourseId;
                    } else {
                        courseId = receivedCourseId;
                        courseYearSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Course selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_COURSE_YEAR: {
                    courseYearImageLink = data.getStringExtra("select_image_link");
                    courseYearHasImage = data.getIntExtra("select_has_image", 0);
                    courseYearTitle = data.getStringExtra("select_title");
                    courseYearAbb = data.getStringExtra("select_abb");
                    courseYearSelected = true;
                    int receivedCourseYearId = data.getIntExtra("select_id", 0);
                    if (courseYearId == 0) {
                        courseYearId = receivedCourseYearId;
                    } else if (courseYearId == receivedCourseYearId) {
                        courseYearId = receivedCourseYearId;
                    } else {
                        courseYearId = receivedCourseYearId;
                        courseSemSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Course year selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_COURSE_SEM: {
                    courseSemImageLink = data.getStringExtra("select_image_link");
                    courseSemHasImage = data.getIntExtra("select_has_image", 0);
                    courseSemTitle = data.getStringExtra("select_title");
                    courseSemAbb = data.getStringExtra("select_abb");
                    courseSemSelected = true;
                    int receivedCourseSemId = data.getIntExtra("select_id", 0);
                    if (courseSemId == 0) {
                        courseSemId = receivedCourseSemId;
                    } else if (courseSemId == receivedCourseSemId) {
                        courseSemId = receivedCourseSemId;
                    } else {
                        courseSemId = receivedCourseSemId;
                        courseUnitSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Course sem selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_COURSE_UNIT: {
                    courseUnitImageLink = data.getStringExtra("select_image_link");
                    courseUnitHasImage = data.getIntExtra("select_has_image", 0);
                    courseUnitTitle = data.getStringExtra("select_title");
                    courseUnitAbb = data.getStringExtra("select_abb");
                    courseUnitSelected = true;
                    int receivedCourseUnitId = data.getIntExtra("select_id", 0);
                    if (courseUnitId == 0) {
                        courseUnitId = receivedCourseUnitId;
                    } else if (courseUnitId == receivedCourseUnitId) {
                        courseUnitId = receivedCourseUnitId;
                    } else {
                        courseUnitId = receivedCourseUnitId;
                        subjectSelected = false;
                    }
                    setSnackbar("Course unit selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_SUBJECT: {
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectId = data.getIntExtra("select_id", 0);
                    subjectSelected = true;
                    setSnackbar("Subject selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_GUEST_SCHOOL: {
                    schoolImageLink = data.getStringExtra("select_image_link");
                    schoolHasImage = data.getIntExtra("select_has_image", 0);
                    schoolTitle = data.getStringExtra("select_title");
                    schoolAbb = data.getStringExtra("select_abb");
                    schoolId = data.getIntExtra("select_id", 0);
                    schoolSelected = true;
                    setSnackbar("Guest school selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_PRIME_SCHOOL: {
                    schoolImageLink = data.getStringExtra("select_image_link");
                    schoolHasImage = data.getIntExtra("select_has_image", 0);
                    schoolTitle = data.getStringExtra("select_title");
                    schoolAbb = data.getStringExtra("select_abb");
                    schoolId = data.getIntExtra("select_id", 0);
                    schoolSelected = true;
                    setSnackbar("Prime school selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_OTP_VERIFICATION_CREATE_VACANCY: {
                    setSnackbar("OTP Verification successful. You can now create your vacancy !", "confirm");
                }
                break;

                case REQUEST_OTP_VERIFICATION_APPLY_VACANCY: {
                    setSnackbar("OTP Verification successful. You can now apply for the vacancy !", "confirm");
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_STREAM) {
                streamSelected = false;
                setSnackbar("Failed to select stream", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_COURSE) {
                courseSelected = false;
                setSnackbar("Failed to select course", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_COURSE_YEAR) {
                courseYearSelected = false;
                setSnackbar("Failed to select course year", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_COURSE_SEM) {
                courseSemSelected = false;
                setSnackbar("Failed to select course sem", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_COURSE_UNIT) {
                courseUnitSelected = false;
                setSnackbar("Failed to select course unit", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_SUBJECT) {
                subjectSelected = false;
                setSnackbar("Failed to select subject", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_GUEST_SCHOOL) {
                schoolSelected = false;
                setSnackbar("Failed to select guest school", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_PRIME_SCHOOL) {
                schoolSelected = false;
                setSnackbar("Failed to select prime school", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_OTP_VERIFICATION_CREATE_VACANCY) {
                setSnackbar("OTP Verification failed ! Please try again", "alert");
            } else if (requestCode == REQUEST_OTP_VERIFICATION_APPLY_VACANCY) {
                setSnackbar("OTP Verification failed ! Please try again", "alert");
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
        uCrop.start(CreateEditViewJobPostingActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String vacancyTitleForFileTemp = vacancyTitle;
            String vacancyTitleForFile = vacancyTitleForFileTemp.replaceAll(" ", "_").toLowerCase();


            String fileName = "record_vacancy_image_userId_" + String.valueOf(USER_ID) + "_" + vacancyTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewJobPostingActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewJobPostingActivity");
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
            Timber.e(TAG, "handleCropError: ", cropError);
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

    private void init() {
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mSettingsClient = LocationServices.getSettingsClient(this);

        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                super.onLocationResult(locationResult);
                // location is received
                mCurrentLocation = locationResult.getLastLocation();
                mLastUpdateTime = DateFormat.getTimeInstance().format(new Date());

                if (mCurrentLocation != null) {
                    latitude = mCurrentLocation.getLatitude();
                    longitude = mCurrentLocation.getLongitude();
                    Timber.d(TAG, "latitude: " + String.valueOf(latitude));
                    Timber.d(TAG, "longitude: " + String.valueOf(longitude));
                }else{
                    latitude = USER_LAT;
                    longitude = USER_LON;
                }
            }
        };

        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest.setFastestInterval(FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
        builder.addLocationRequest(mLocationRequest);
        mLocationSettingsRequest = builder.build();
        startLocationUpdates();
    }

    /**
     * Starting location updates
     * Check whether location settings are satisfied and then
     * location updates will be requested
     */
    private void startLocationUpdates() {
        mSettingsClient
                .checkLocationSettings(mLocationSettingsRequest)
                .addOnSuccessListener(this, new OnSuccessListener<LocationSettingsResponse>() {
                    @SuppressLint("MissingPermission")
                    @Override
                    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
                        Timber.i(TAG, "All location settings are satisfied.");

                        //noinspection MissingPermission
                        mFusedLocationClient.requestLocationUpdates(mLocationRequest,
                                mLocationCallback, Looper.myLooper());
                    }
                })
                .addOnFailureListener(this, new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        int statusCode = ((ApiException) e).getStatusCode();
                        switch (statusCode) {
                            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                                Timber.i(TAG, "Location settings are not satisfied. Attempting to upgrade " +
                                        "location settings ");
                                try {
                                    // Show the dialog by calling startResolutionForResult(), and check the
                                    // result in onActivityResult().
                                    ResolvableApiException rae = (ResolvableApiException) e;
                                    rae.startResolutionForResult(CreateEditViewJobPostingActivity.this, REQUEST_CHECK_SETTINGS);
                                } catch (IntentSender.SendIntentException sie) {
                                    Timber.i(TAG, "PendingIntent unable to execute request.");
                                }
                                break;
                            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                                String errorMessage = "Location settings are inadequate, and cannot be " +
                                        "fixed here. Fix in Settings.";
                                Timber.e(TAG, errorMessage);
                        }
                    }
                });
    }

    private void stopLocationUpdates() {
        if(mFusedLocationClient != null){
            mFusedLocationClient.removeLocationUpdates(mLocationCallback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
    }
}
