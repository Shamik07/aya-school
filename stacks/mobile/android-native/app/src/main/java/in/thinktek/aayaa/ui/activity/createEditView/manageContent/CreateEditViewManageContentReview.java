package in.thinktek.aayaa.ui.activity.createEditView.manageContent;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.REVIEW_CREATE_UPDATE_REVIEW;
import static in.thinktek.aayaa.tools.AppConstants.REVIEW_GET_INDIVIDUAL_REVIEW;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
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
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.manageContent.IndividualReviewModel;
import in.thinktek.aayaa.model.individual.manageContent.IndividualReviewObjectModel;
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

public class CreateEditViewManageContentReview extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageContentReview.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;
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
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false, streamSelected = false,
            courseSelected = false, courseYearSelected = false, courseSemSelected = false,
            courseUnitSelected = false, subjectSelected = false, chapterSelected = false,
            answerImageSelected = false,questionImageSelected = false;
    private String type = "create", activityTitle;
    private ProgressDialog progressDialog;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "", subjectTitle = "", subjectAbb = "",
            subjectImageLink = "", streamTitle = "", streamImageLink = "", streamAbb = "", courseTitle = "",
            courseImageLink = "", courseAbb = "", courseYearTitle = "", courseYearImageLink = "",
            courseYearAbb = "", courseSemTitle = "", courseSemImageLink = "", courseSemAbb = "",
            courseUnitTitle = "", courseUnitImageLink = "", courseUnitAbb = "", chapterTitle = "",
            questionText = "", answerText = "", questionImageLink = "", answerImageLink = "";
    int createdByHasImage = 0, chapterId = 0, subjectId = 0,answerHasText = 0,
            subjectHasImage = 0, streamId = 0, streamHasImage = 0,
            courseId = 0, courseHasImage = 0, courseYearId = 0, courseYearHasImage = 0,
            hasCourseSem = 0, courseSemId = 0, courseSemHasImage = 0, hasCourseUnit = 0,
            courseUnitId = 0, courseUnitHasImage = 0, questionHasImage = 0, favCount = 0, reviewId = 0,
            questionHasText = 0, chapterPosition = 0, answerHasImage = 0, imageSelectionTypeSquare = 0;

    private static final int REQUEST_SELECT_STREAM = 333;
    private static final int REQUEST_SELECT_COURSE = 444;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;
    private static final int REQUEST_SELECT_COURSE_SEM = 666;
    private static final int REQUEST_SELECT_COURSE_UNIT = 777;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private static final int REQUEST_SELECT_CHAPTER = 999;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;

    private static final int REQUEST_QUESTION_SQUARE_PICTURE_SELECTED = 211;
    private static final int REQUEST_ANSWER_SQUARE_PICTURE_SELECTED = 222;

    private static final int REQUEST_QUESTION_SQUARE_SELECT_PICTURE = 111;
    private static final int REQUEST_ANSWER_SQUARE_SELECT_PICTURE = 121;

    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    CardView cardViewQuestionImage;
    LinearLayout linearLayoutQuestionImage;
    CheckBox checkBoxHasQuestionImage;
    SquareLayout squareLayoutQuestionImage;
    ImageView imageViewQuestionImage;

    CardView cardViewQuestionText;
    LinearLayout linearLayoutQuestionDetails;
    CheckBox checkBoxQuestionHasText;
    TextInputLayout textInputLayoutQuestion;
    EditText editTextQuestion;

    CardView cardViewAnswerImage;
    LinearLayout linearLayoutAnswerImage;
    CheckBox checkBoxHasAnswerImage;
    SquareLayout squareLayoutAnswerImage;
    ImageView imageViewAnswerImage;

    CardView cardViewAnswerText;
    LinearLayout linearLayoutAnswerDetails;
    CheckBox checkBoxAnswerHasText;
    TextInputLayout textInputLayoutAnswer;
    EditText editTextAnswer;

    CardView cardViewStream;
    TextView textViewStreamTag;
    LinearLayout linearLayoutMainStream;
    RelativeLayout relativeLayoutImageMainStream;
    RelativeLayout relativeLayoutOuterCircleImageViewStream;
    CircleImageView circleImageViewPicStream;
    RelativeLayout relativeLayoutInnerTextViewStream;
    TextView textViewAbbStream;
    TextView textViewStreamTitle;
    Button buttonSelectStream;

    CardView cardViewCourse;
    TextView textViewCourseTag;
    LinearLayout linearLayoutMainCourse;
    RelativeLayout relativeLayoutImageMainCourse;
    RelativeLayout relativeLayoutOuterCircleImageViewCourse;
    CircleImageView circleImageViewPicCourse;
    RelativeLayout relativeLayoutInnerTextViewCourse;
    TextView textViewAbbCourse;
    TextView textViewCourseTitle;
    Button buttonSelectCourse;

    CardView cardViewCourseYear;
    TextView textViewCourseYearTag;
    LinearLayout linearLayoutMainCourseYear;
    RelativeLayout relativeLayoutImageMainCourseYear;
    RelativeLayout relativeLayoutOuterCircleImageViewCourseYear;
    CircleImageView circleImageViewPicCourseYear;
    RelativeLayout relativeLayoutInnerTextViewCourseYear;
    TextView textViewAbbCourseYear;
    TextView textViewCourseYearTitle;
    Button buttonSelectCourseYear;

    CardView cardViewCourseSem;
    CheckBox checkBoxHasCourseSem;
    LinearLayout linearLayoutMainHasCourseSem;
    TextView textViewCourseSemTag;
    LinearLayout linearLayoutMainCourseSem;
    RelativeLayout relativeLayoutImageMainCourseSem;
    RelativeLayout relativeLayoutOuterCircleImageViewCourseSem;
    CircleImageView circleImageViewPicCourseSem;
    RelativeLayout relativeLayoutInnerTextViewCourseSem;
    TextView textViewAbbCourseSem;
    TextView textViewCourseSemTitle;
    Button buttonSelectCourseSem;

    CardView cardViewCourseUnit;
    CheckBox checkBoxHasCourseUnit;
    LinearLayout linearLayoutMainHasCourseUnit;
    TextView textViewCourseUnitTag;
    LinearLayout linearLayoutMainCourseUnit;
    RelativeLayout relativeLayoutImageMainCourseUnit;
    RelativeLayout relativeLayoutOuterCircleImageViewCourseUnit;
    CircleImageView circleImageViewPicCourseUnit;
    RelativeLayout relativeLayoutInnerTextViewCourseUnit;
    TextView textViewAbbCourseUnit;
    TextView textViewCourseUnitTitle;
    Button buttonSelectCourseUnit;

    CardView cardViewSubject;
    TextView textViewSubjectTag;
    LinearLayout linearLayoutMainSubject;
    RelativeLayout relativeLayoutImageMainSubject;
    RelativeLayout relativeLayoutOuterCircleImageViewSubject;
    CircleImageView circleImageViewPicSubject;
    RelativeLayout relativeLayoutInnerTextViewSubject;
    TextView textViewAbbSubject;
    TextView textViewSubjectTitle;
    Button buttonSelectSubject;

    CardView cardViewChapter;
    TextView textViewChapterTag;
    LinearLayout linearLayoutMainChapter;
    RelativeLayout relativeLayoutImageMainChapter;
    RelativeLayout relativeLayoutOuterCircleImageViewChapter;
    CircleImageView circleImageViewPicChapter;
    RelativeLayout relativeLayoutInnerTextViewChapter;
    TextView textViewAbbChapter;
    TextView textViewChapterTitle;
    Button buttonSelectChapter;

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

        setContentView(R.layout.activity_create_edit_view_manage_content_review);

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

        cardViewQuestionImage = findViewById(R.id.card_view_question_image);
        checkBoxHasQuestionImage = findViewById(R.id.check_box_question_has_image);
        linearLayoutQuestionImage = findViewById(R.id.linear_layout_question_image);
        squareLayoutQuestionImage = findViewById(R.id.square_layout_question_image);
        imageViewQuestionImage = findViewById(R.id.image_view_question_image);

        cardViewQuestionText = findViewById(R.id.card_view_question_text);
        checkBoxQuestionHasText = findViewById(R.id.check_box_question_has_text);
        linearLayoutQuestionDetails = findViewById(R.id.linear_layout_question_details);
        textInputLayoutQuestion = findViewById(R.id.text_input_layout_question);
        editTextQuestion = findViewById(R.id.edit_text_question);

        cardViewAnswerImage = findViewById(R.id.card_view_answer_image);
        checkBoxHasAnswerImage = findViewById(R.id.check_box_answer_has_image);
        linearLayoutAnswerImage = findViewById(R.id.linear_layout_answer_image);
        squareLayoutAnswerImage = findViewById(R.id.square_layout_answer_image);
        imageViewAnswerImage = findViewById(R.id.image_view_answer_image);

        cardViewAnswerText = findViewById(R.id.card_view_answer_text);
        checkBoxAnswerHasText = findViewById(R.id.check_box_answer_has_text);
        linearLayoutAnswerDetails = findViewById(R.id.linear_layout_answer_details);
        textInputLayoutAnswer = findViewById(R.id.text_input_layout_answer);
        editTextAnswer = findViewById(R.id.edit_text_answer);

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

        cardViewCourse = findViewById(R.id.card_view_course);
        textViewCourseTag = findViewById(R.id.text_view_course_tag);
        linearLayoutMainCourse = findViewById(R.id.linear_layout_main_course);
        relativeLayoutImageMainCourse = findViewById(R.id.relative_layout_image_main_course);
        relativeLayoutOuterCircleImageViewCourse = findViewById(R.id.relative_layout_outer_circle_image_view_course);
        circleImageViewPicCourse = findViewById(R.id.circle_image_view_pic_course);
        relativeLayoutInnerTextViewCourse = findViewById(R.id.relative_layout_inner_text_view_course);
        textViewAbbCourse = findViewById(R.id.text_view_abb_course);
        textViewCourseTitle = findViewById(R.id.text_view_course_title);
        buttonSelectCourse = findViewById(R.id.button_select_course);

        cardViewCourseYear = findViewById(R.id.card_view_course_year);
        textViewCourseYearTag = findViewById(R.id.text_view_course_year_tag);
        linearLayoutMainCourseYear = findViewById(R.id.linear_layout_main_course_year);
        relativeLayoutImageMainCourseYear = findViewById(R.id.relative_layout_image_main_course_year);
        relativeLayoutOuterCircleImageViewCourseYear = findViewById(R.id.relative_layout_outer_circle_image_view_course_year);
        circleImageViewPicCourseYear = findViewById(R.id.circle_image_view_pic_course_year);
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
        circleImageViewPicCourseSem = findViewById(R.id.circle_image_view_pic_course_sem);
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
        circleImageViewPicCourseUnit = findViewById(R.id.circle_image_view_pic_course_unit);
        relativeLayoutInnerTextViewCourseUnit = findViewById(R.id.relative_layout_inner_text_view_course_unit);
        textViewAbbCourseUnit = findViewById(R.id.text_view_abb_course_unit);
        textViewCourseUnitTitle = findViewById(R.id.text_view_course_unit_title);
        buttonSelectCourseUnit = findViewById(R.id.button_select_course_unit);

        cardViewSubject = findViewById(R.id.card_view_subject);
        textViewSubjectTag = findViewById(R.id.text_view_subject_tag);
        linearLayoutMainSubject = findViewById(R.id.linear_layout_main_subject);
        relativeLayoutImageMainSubject = findViewById(R.id.relative_layout_image_main_subject);
        relativeLayoutOuterCircleImageViewSubject = findViewById(R.id.relative_layout_outer_circle_image_view_subject);
        circleImageViewPicSubject = findViewById(R.id.circle_image_view_pic_subject);
        relativeLayoutInnerTextViewSubject = findViewById(R.id.relative_layout_inner_text_view_subject);
        textViewAbbSubject = findViewById(R.id.text_view_abb_subject);
        textViewSubjectTitle = findViewById(R.id.text_view_subject_title);
        buttonSelectSubject = findViewById(R.id.button_select_subject);

        cardViewChapter = findViewById(R.id.card_view_chapter);
        textViewChapterTag = findViewById(R.id.text_view_chapter_tag);
        linearLayoutMainChapter = findViewById(R.id.linear_layout_main_chapter);
        relativeLayoutImageMainChapter = findViewById(R.id.relative_layout_image_main_chapter);
        relativeLayoutOuterCircleImageViewChapter = findViewById(R.id.relative_layout_outer_circle_image_view_chapter);
        circleImageViewPicChapter = findViewById(R.id.circle_image_view_pic_chapter);
        relativeLayoutInnerTextViewChapter = findViewById(R.id.relative_layout_inner_text_view_chapter);
        textViewAbbChapter = findViewById(R.id.text_view_abb_chapter);
        textViewChapterTitle = findViewById(R.id.text_view_chapter_title);
        buttonSelectChapter = findViewById(R.id.button_select_chapter);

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


        cardViewQuestionImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        imageViewQuestionImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 0;
                pickQuestionSquareImageFromGallery();
            }
        });

        checkBoxHasQuestionImage.setText("Question has image");
        checkBoxHasQuestionImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasQuestionImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasQuestionImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    questionHasImage = 1;
                    AnimationHelper.expand(squareLayoutQuestionImage);
                } else {
                    questionHasImage = 0;
                    AnimationHelper.collapse(squareLayoutQuestionImage);
                }
            }
        });


        cardViewQuestionText.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxQuestionHasText.setText("Question has text");
        checkBoxQuestionHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxQuestionHasText.setTypeface(mTypefaceSubHeading);
        checkBoxQuestionHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    questionHasText = 1;
                    AnimationHelper.expand(textInputLayoutQuestion);
                } else {
                    questionHasText = 0;
                    AnimationHelper.collapse(textInputLayoutQuestion);
                }
            }
        });
        textInputLayoutQuestion.setCounterEnabled(true);
        textInputLayoutQuestion.setErrorEnabled(true);
        textInputLayoutQuestion.setCounterMaxLength(500);
        textInputLayoutQuestion.setTypeface(mTypefaceHeading);

        editTextQuestion.setTypeface(mTypefaceSubHeading);
        editTextQuestion.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutQuestion.setHint("");
            editTextQuestion.setHint("Question");
            editTextQuestion.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextQuestion.setHint("");
            textInputLayoutQuestion.setHint("Question");
        }


        cardViewAnswerImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        imageViewAnswerImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 1;
                pickAnswerSquareImageFromGallery();
            }
        });

        checkBoxHasAnswerImage.setText("Answer has image");
        checkBoxHasAnswerImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasAnswerImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasAnswerImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    answerHasImage = 1;
                    AnimationHelper.expand(squareLayoutAnswerImage);
                } else {
                    answerHasImage = 0;
                    AnimationHelper.collapse(squareLayoutAnswerImage);
                }
            }
        });


        cardViewAnswerText.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxAnswerHasText.setText("Answer has text");
        checkBoxAnswerHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxAnswerHasText.setTypeface(mTypefaceSubHeading);
        checkBoxAnswerHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    answerHasText = 1;
                    AnimationHelper.expand(textInputLayoutAnswer);
                } else {
                    answerHasText = 0;
                    AnimationHelper.collapse(textInputLayoutAnswer);
                }
            }
        });
        textInputLayoutAnswer.setCounterEnabled(true);
        textInputLayoutAnswer.setErrorEnabled(true);
        textInputLayoutAnswer.setCounterMaxLength(500);
        textInputLayoutAnswer.setTypeface(mTypefaceHeading);

        editTextAnswer.setTypeface(mTypefaceSubHeading);
        editTextAnswer.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAnswer.setHint("");
            editTextAnswer.setHint("Answer");
            editTextAnswer.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAnswer.setHint("");
            textInputLayoutAnswer.setHint("Answer");
        }


        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStreamTag.setText("Stream - ");
        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewStreamTitle.setTypeface(mTypefaceHeading);
        textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectStream.setText("Select stream");
        buttonSelectStream.setTypeface(mTypefaceHeading);
        buttonSelectStream.setBackgroundColor(ContextCompat.getColor(buttonSelectStream.getContext(), R.color.ColorButtonSelect));
        buttonSelectStream.setTextColor(ContextCompat.getColor(buttonSelectStream.getContext(), R.color.ColorWhite));
        buttonSelectStream.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select stream");
                intent.putExtra("select", "stream");
                intent.putExtra("type", "all");
                intent.putExtra("id", SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_STREAM);
            }
        });


        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseTitle.setTypeface(mTypefaceHeading);
        textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectCourse.setText("Select course");
        buttonSelectCourse.setTypeface(mTypefaceHeading);
        buttonSelectCourse.setBackgroundColor(ContextCompat.getColor(buttonSelectCourse.getContext(), R.color.ColorButtonSelect));
        buttonSelectCourse.setTextColor(ContextCompat.getColor(buttonSelectCourse.getContext(), R.color.ColorWhite));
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
                        setSnackbar("Select stream before selecting stream year", "alert");
                    }
                } else {
                    setSnackbar("Select stream before selecting stream year", "alert");
                }
            }
        });


        cardViewCourseYear.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCourseYearTag.setText("Course year - ");
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseYearTitle.setTypeface(mTypefaceHeading);
        textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectCourseYear.setText("Select course year");
        buttonSelectCourseYear.setTypeface(mTypefaceHeading);
        buttonSelectCourseYear.setBackgroundColor(ContextCompat.getColor(buttonSelectCourseYear.getContext(), R.color.ColorButtonSelect));
        buttonSelectCourseYear.setTextColor(ContextCompat.getColor(buttonSelectCourseYear.getContext(), R.color.ColorWhite));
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


        cardViewCourseSem.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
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
        textViewCourseSemTag.setText("Course sem - ");
        textViewCourseSemTag.setTypeface(mTypefaceSubHeading);
        textViewCourseSemTag.setTextColor(ContextCompat.getColor(textViewCourseSemTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseSemTitle.setTypeface(mTypefaceHeading);
        textViewCourseSemTitle.setTextColor(ContextCompat.getColor(textViewCourseSemTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectCourseSem.setText("Select course sem");
        buttonSelectCourseSem.setTypeface(mTypefaceHeading);
        buttonSelectCourseSem.setBackgroundColor(ContextCompat.getColor(buttonSelectCourseSem.getContext(), R.color.ColorButtonSelect));
        buttonSelectCourseSem.setTextColor(ContextCompat.getColor(buttonSelectCourseSem.getContext(), R.color.ColorWhite));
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


        cardViewCourseUnit.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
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
        textViewCourseUnitTag.setText("Course unit - ");
        textViewCourseUnitTag.setTypeface(mTypefaceSubHeading);
        textViewCourseUnitTag.setTextColor(ContextCompat.getColor(textViewCourseUnitTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseUnitTitle.setTypeface(mTypefaceHeading);
        textViewCourseUnitTitle.setTextColor(ContextCompat.getColor(textViewCourseUnitTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectCourseUnit.setText("Select course unit");
        buttonSelectCourseUnit.setTypeface(mTypefaceHeading);
        buttonSelectCourseUnit.setBackgroundColor(ContextCompat.getColor(buttonSelectCourseUnit.getContext(), R.color.ColorButtonSelect));
        buttonSelectCourseUnit.setTextColor(ContextCompat.getColor(buttonSelectCourseUnit.getContext(), R.color.ColorWhite));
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


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
            }
        });


        cardViewChapter.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewChapterTag.setText("Chapter - ");
        textViewChapterTag.setTypeface(mTypefaceSubHeading);
        textViewChapterTag.setTextColor(ContextCompat.getColor(textViewChapterTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewChapterTitle.setTypeface(mTypefaceHeading);
        textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectChapter.setText("Select chapter");
        buttonSelectChapter.setTypeface(mTypefaceHeading);
        buttonSelectChapter.setBackgroundColor(ContextCompat.getColor(buttonSelectChapter.getContext(), R.color.ColorButtonSelect));
        buttonSelectChapter.setTextColor(ContextCompat.getColor(buttonSelectChapter.getContext(), R.color.ColorWhite));
        buttonSelectChapter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (subjectSelected) {
                    if (subjectId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select chapter");
                        intent.putExtra("select", "chapter");
                        intent.putExtra("type", "subject");
                        intent.putExtra("id", subjectId);
                        startActivityForResult(intent, REQUEST_SELECT_CHAPTER);
                    } else {
                        setSnackbar("Select subject before selecting chapter", "alert");
                    }
                } else {
                    setSnackbar("Select subject before selecting chapter", "alert");
                }
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (checkBoxQuestionHasText.isChecked() && editTextQuestion.getText().length() > 500) {
                        setSnackbar("Question text has to be less than 500 characters", "alert");
                    } else if (checkBoxQuestionHasText.isChecked() && editTextQuestion.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Question text cannot be blank", "alert");
                    } else if (checkBoxHasQuestionImage.isChecked() && (questionImageLink.equalsIgnoreCase(""))) {
                        setSnackbar("Please select an image for the question", "alert");
                    } else if (checkBoxAnswerHasText.isChecked() && editTextAnswer.getText().length() > 500) {
                        setSnackbar("Answer text has to be less than 500 characters", "alert");
                    } else if (checkBoxAnswerHasText.isChecked() && editTextAnswer.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Answer text cannot be blank", "alert");
                    } else if (checkBoxHasAnswerImage.isChecked() && (answerImageLink.equalsIgnoreCase(""))) {
                        setSnackbar("Please select an image for the answer", "alert");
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
                    } else if (chapterId == 0) {
                        setSnackbar("Please select a chapter", "alert");
                    } else if (!chapterSelected) {
                        setSnackbar("Please select a chapter", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageContentReview.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating review");
                            } else {
                                progressDialog.setTitle("Updating review");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            questionText = editTextQuestion.getText().toString();
                            answerText = editTextAnswer.getText().toString();
                            
                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxHasQuestionImage.isChecked()) {
                                questionHasImage = 1;
                            } else {
                                questionHasImage = 0;
                                questionImageLink = "";
                            }

                            if (checkBoxQuestionHasText.isChecked()) {
                                questionHasText = 1;
                            } else {
                                questionHasText = 0;
                                questionText = "";
                            }

                            if (checkBoxHasAnswerImage.isChecked()) {
                                answerHasImage = 1;
                            } else {
                                answerHasImage = 0;
                                answerImageLink = "";
                            }

                            if (checkBoxAnswerHasText.isChecked()) {
                                answerHasText = 1;
                            } else {
                                answerHasText = 0;
                                answerText = "";
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + REVIEW_CREATE_UPDATE_REVIEW;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response REVIEW_CREATE_UPDATE_REVIEW " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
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
                                                    setSnackbar("Review created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create review. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create review. Please try again", "alert");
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
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("question_has_text", String.valueOf(questionHasText));
                                        params.put("question_text", questionText);
                                        params.put("question_has_image", String.valueOf(questionHasImage));
                                        params.put("question_image_link", questionImageLink);
                                        params.put("answer_has_text", String.valueOf(answerHasText));
                                        params.put("answer_text", answerText);
                                        params.put("answer_has_image", String.valueOf(answerHasImage));
                                        params.put("answer_image_link", answerImageLink);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("review_id", String.valueOf(reviewId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG, "question_has_text " + String.valueOf(questionHasText));
                                        Log.d(TAG, "question_text " + questionText);
                                        Log.d(TAG, "question_has_image " + String.valueOf(questionHasImage));
                                        Log.d(TAG, "question_image_link " + questionImageLink);
                                        Log.d(TAG, "answer_has_text " + String.valueOf(answerHasText));
                                        Log.d(TAG, "answer_text " + answerText);
                                        Log.d(TAG, "answer_has_image " + String.valueOf(answerHasImage));
                                        Log.d(TAG, "answer_image_link " + answerImageLink);
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "review_id " + String.valueOf(reviewId));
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
                                        Log.d(TAG, "Response REVIEW_CREATE_UPDATE_REVIEW " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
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
                                                    setSnackbar("Review created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create review. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create review. Please try again", "alert");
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
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("question_has_text", String.valueOf(questionHasText));
                                        params.put("question_text", questionText);
                                        params.put("question_has_image", String.valueOf(questionHasImage));
                                        params.put("question_image_link", questionImageLink);
                                        params.put("answer_has_text", String.valueOf(answerHasText));
                                        params.put("answer_text", answerText);
                                        params.put("answer_has_image", String.valueOf(answerHasImage));
                                        params.put("answer_image_link", answerImageLink);
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("review_id", String.valueOf(reviewId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG, "question_has_text " + String.valueOf(questionHasText));
                                        Log.d(TAG, "question_text " + questionText);
                                        Log.d(TAG, "question_has_image " + String.valueOf(questionHasImage));
                                        Log.d(TAG, "question_image_link " + questionImageLink);
                                        Log.d(TAG, "answer_has_text " + String.valueOf(answerHasText));
                                        Log.d(TAG, "answer_text " + answerText);
                                        Log.d(TAG, "answer_has_image " + String.valueOf(answerHasImage));
                                        Log.d(TAG, "answer_image_link " + answerImageLink);
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "review_id " + String.valueOf(reviewId));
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

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create review";
        } else {
            /*Get individual subject*/
            reviewId = getIntent().getIntExtra("review_id", 0);
            activityTitle = "Edit review";
            if (reviewId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewManageContentReview.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching review details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + REVIEW_GET_INDIVIDUAL_REVIEW;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response REVIEW_GET_INDIVIDUAL_REVIEW " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get review details. Please try again", "info");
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

                            params.put("review_id", String.valueOf(reviewId));
                            Log.d(TAG, "review_id " + String.valueOf(reviewId));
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
                            Log.d(TAG, "Response REVIEW_GET_INDIVIDUAL_REVIEW " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get review details. Please try again", "info");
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

                            params.put("review_id", String.valueOf(reviewId));
                            Log.d(TAG, "review_id " + String.valueOf(reviewId));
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
            } else {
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
                    fabEdit.setVisibility(GONE);
                    Log.d(TAG, "keyboard is open");
                } else {
                    if(type.equalsIgnoreCase("create")) {
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        fabEdit.setVisibility(VISIBLE);
                    }
                    Log.d(TAG, "keyboard is closed");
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
        IndividualReviewModel individualReviewModel;

        if (!response.isEmpty()) {
            IndividualReviewObjectModel individualReviewObjectModel = mGson.fromJson(response, IndividualReviewObjectModel.class);
            error = individualReviewObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get review details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualReviewModel = individualReviewObjectModel.getIndividualReviewModel();
                if (individualReviewModel != null) {
                    /*Set model variables and call setView*/
                    questionHasText = individualReviewModel.getQuestionHasText();
                    questionText = individualReviewModel.getQuestionText();
                    questionHasImage = individualReviewModel.getQuestionHasImage();
                    questionImageLink = individualReviewModel.getQuestionImageLink();

                    answerHasText = individualReviewModel.getAnswerHasText();
                    answerText = individualReviewModel.getAnswerText();
                    answerHasImage = individualReviewModel.getAnswerHasImage();
                    answerImageLink = individualReviewModel.getAnswerImageLink();

                    chapterId = individualReviewModel.getChapterId();
                    chapterTitle = individualReviewModel.getChapterTitle();
                    chapterPosition = individualReviewModel.getChapterPosition();

                    favCount = individualReviewModel.getFavCount();
                    isDeleted = individualReviewModel.getIsDeleted();

                    createdByName = individualReviewModel.getCreatedByUserName();
                    createdByHasImage = individualReviewModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualReviewModel.getCreatedByUserImageLink();
                    createdByAbb = individualReviewModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualReviewModel.getCreatedByUserSubAccountType();
                    createdByDate = individualReviewModel.getDateCreated();
                    createdByDateTag = individualReviewModel.getDateModified();

                    subjectId = individualReviewModel.getSubjectId();
                    subjectTitle = individualReviewModel.getSubjectTitle();
                    subjectAbb = individualReviewModel.getSubjectAbb();
                    subjectHasImage = individualReviewModel.getSubjectHasImage();
                    subjectImageLink = individualReviewModel.getSubjectImageLink();

                    streamId = individualReviewModel.getStreamId();
                    streamTitle = individualReviewModel.getStreamTitle();
                    streamHasImage = individualReviewModel.getStreamHasImage();
                    streamImageLink = individualReviewModel.getStreamImageLink();
                    streamAbb = individualReviewModel.getStreamAbb();

                    courseId = individualReviewModel.getCourseId();
                    courseTitle = individualReviewModel.getCourseTitle();
                    courseHasImage = individualReviewModel.getCourseHasImage();
                    courseImageLink = individualReviewModel.getCourseImageLink();
                    courseAbb = individualReviewModel.getCourseAbb();

                    courseYearId = individualReviewModel.getCourseYearId();
                    courseYearTitle = individualReviewModel.getCourseYearTitle();
                    courseYearHasImage = individualReviewModel.getCourseYearHasImage();
                    courseYearImageLink = individualReviewModel.getCourseYearImageLink();
                    courseYearAbb = individualReviewModel.getCourseYearAbb();

                    hasCourseSem = individualReviewModel.getHasCourseSem();
                    courseSemId = individualReviewModel.getCourseSemId();
                    courseSemTitle = individualReviewModel.getCourseSemTitle();
                    courseSemHasImage = individualReviewModel.getCourseSemHasImage();
                    courseSemImageLink = individualReviewModel.getCourseSemImageLink();
                    courseSemAbb = individualReviewModel.getCourseSemAbb();

                    hasCourseUnit = individualReviewModel.getHasCourseUnit();
                    courseUnitId = individualReviewModel.getCourseUnitId();
                    courseUnitTitle = individualReviewModel.getCourseUnitTitle();
                    courseUnitHasImage = individualReviewModel.getCourseUnitHasImage();
                    courseUnitImageLink = individualReviewModel.getCourseUnitImageLink();
                    courseUnitAbb = individualReviewModel.getCourseUnitAbb();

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

                    if (chapterId != 0) {
                        chapterSelected = true;
                    } else {
                        chapterSelected = false;
                    }

                    if(questionImageLink.equalsIgnoreCase("")){
                        questionImageSelected = false;
                    }else{
                        questionImageSelected = true;
                    }

                    if(answerImageLink.equalsIgnoreCase("")){
                        answerImageSelected = false;
                    }else{
                        answerImageSelected = true;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get review details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get review details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewQuestionImage.setVisibility(VISIBLE);
            cardViewQuestionText.setVisibility(VISIBLE);
            cardViewAnswerImage.setVisibility(VISIBLE);
            cardViewAnswerText.setVisibility(VISIBLE);
            cardViewStream.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewCourseSem.setVisibility(VISIBLE);
            cardViewCourseUnit.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewQuestionImage.setVisibility(VISIBLE);
            cardViewQuestionText.setVisibility(VISIBLE);
            cardViewAnswerImage.setVisibility(VISIBLE);
            cardViewAnswerText.setVisibility(VISIBLE);
            cardViewStream.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewCourseSem.setVisibility(VISIBLE);
            cardViewCourseUnit.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxQuestionHasText.setEnabled(true);
            checkBoxQuestionHasText.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            
            checkBoxAnswerHasText.setEnabled(true);
            checkBoxAnswerHasText.setEnabled(true);

            checkBoxHasCourseSem.setEnabled(true);
            checkBoxHasCourseUnit.setEnabled(true);

            textInputLayoutQuestion.setEnabled(true);
            textInputLayoutAnswer.setEnabled(true);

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

            AnimationHelper.expand(buttonSelectSubject);
            buttonSelectSubject.setEnabled(true);

            AnimationHelper.expand(buttonSelectChapter);
            buttonSelectChapter.setEnabled(true);

            editTextQuestion.setEnabled(true);
            editTextAnswer.setEnabled(true);

            imageViewQuestionImage.setClickable(true);
            imageViewAnswerImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxQuestionHasText.setEnabled(false);
            checkBoxQuestionHasText.setEnabled(false);
            checkBoxDelete.setEnabled(false);

            checkBoxAnswerHasText.setEnabled(false);
            checkBoxAnswerHasText.setEnabled(false);

            checkBoxHasCourseSem.setEnabled(false);
            checkBoxHasCourseUnit.setEnabled(false);

            textInputLayoutQuestion.setEnabled(false);
            textInputLayoutAnswer.setEnabled(false);

            AnimationHelper.expand(buttonSelectStream);
            buttonSelectStream.setEnabled(false);

            AnimationHelper.expand(buttonSelectCourse);
            buttonSelectCourse.setEnabled(false);

            AnimationHelper.expand(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(false);

            AnimationHelper.expand(buttonSelectCourseSem);
            buttonSelectCourseSem.setEnabled(false);

            AnimationHelper.expand(buttonSelectCourseUnit);
            buttonSelectCourseUnit.setEnabled(false);

            AnimationHelper.expand(buttonSelectSubject);
            buttonSelectSubject.setEnabled(false);

            AnimationHelper.expand(buttonSelectChapter);
            buttonSelectChapter.setEnabled(false);

            editTextQuestion.setEnabled(false);
            editTextAnswer.setEnabled(false);

            imageViewQuestionImage.setClickable(false);
            imageViewAnswerImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!questionText.equalsIgnoreCase("")) {
            editTextQuestion.setText(questionText);
        }

        if (!answerText.equalsIgnoreCase("")) {
            editTextAnswer.setText(answerText);
        }

        if (streamSelected) {
            AnimationHelper.expand(linearLayoutMainStream);
            buttonSelectStream.setText("Change stream");
        } else {
            AnimationHelper.collapse(linearLayoutMainStream);
        }

        if (courseSelected) {
            AnimationHelper.expand(linearLayoutMainCourse);
            buttonSelectCourse.setText("Change course");
        } else {
            AnimationHelper.collapse(linearLayoutMainCourse);
        }

        if (courseYearSelected) {
            AnimationHelper.expand(linearLayoutMainCourseYear);
            buttonSelectCourseYear.setText("Change course year");
        } else {
            AnimationHelper.collapse(linearLayoutMainCourseYear);
        }

        if (courseSemSelected) {
            checkBoxHasCourseSem.setChecked(true);
            AnimationHelper.expand(linearLayoutMainCourseSem);
            buttonSelectCourseSem.setText("Change course sem");
        } else {
            checkBoxHasCourseSem.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainCourseSem);
        }

        if (courseUnitSelected) {
            checkBoxHasCourseUnit.setChecked(true);
            AnimationHelper.expand(linearLayoutMainCourseUnit);
            buttonSelectCourseUnit.setText("Change course unit");
        } else {
            checkBoxHasCourseUnit.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainCourseUnit);
        }

        if (subjectSelected) {
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        } else {
            AnimationHelper.collapse(linearLayoutMainSubject);
        }

        if (chapterSelected) {
            AnimationHelper.expand(linearLayoutMainChapter);
            buttonSelectChapter.setText("Change chapter");
        } else {
            AnimationHelper.collapse(linearLayoutMainChapter);
        }

        if(questionHasImage > 0){
            checkBoxHasQuestionImage.setChecked(true);
            AnimationHelper.expand(squareLayoutQuestionImage);
        }else{
            AnimationHelper.collapse(squareLayoutQuestionImage);
            checkBoxHasQuestionImage.setChecked(false);
        }

        if(questionHasImage > 0){
            checkBoxHasQuestionImage.setChecked(true);
            AnimationHelper.expand(squareLayoutQuestionImage);
        }else{
            AnimationHelper.collapse(squareLayoutQuestionImage);
            checkBoxHasQuestionImage.setChecked(false);
        }

        if(questionHasText > 0){
            checkBoxQuestionHasText.setChecked(true);
            AnimationHelper.expand(textInputLayoutQuestion);
        }else{
            AnimationHelper.collapse(textInputLayoutQuestion);
            checkBoxQuestionHasText.setChecked(false);
        }

        if(answerHasImage > 0){
            checkBoxHasAnswerImage.setChecked(true);
            AnimationHelper.expand(squareLayoutAnswerImage);
        }else{
            AnimationHelper.collapse(squareLayoutAnswerImage);
            checkBoxHasAnswerImage.setChecked(false);
        }

        if(answerHasText > 0){
            checkBoxAnswerHasText.setChecked(true);
            AnimationHelper.expand(textInputLayoutAnswer);
        }else{
            AnimationHelper.collapse(textInputLayoutAnswer);
            checkBoxAnswerHasText.setChecked(false);
        }

        /*Image Code*/
        if (questionImageLink != null) {
            if (questionImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(questionImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewQuestionImage);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(questionImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewQuestionImage);
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewQuestionImage.getContext()).clear(
                    imageViewQuestionImage.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewQuestionImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (answerImageLink != null) {
            if (answerImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(answerImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewAnswerImage);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(answerImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewAnswerImage);
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewAnswerImage.getContext()).clear(
                    imageViewAnswerImage.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewAnswerImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (streamSelected) {
            if (streamHasImage > 0) {
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.VISIBLE);
                circleImageViewPicStream.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStream.setVisibility(View.GONE);
                textViewAbbStream.setVisibility(View.GONE);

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

            } else {
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.GONE);
                circleImageViewPicStream.setVisibility(View.GONE);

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

            textViewStreamTag.setText("Stream - ");
            textViewStreamTag.setTypeface(mTypefaceSubHeading);
            textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(), ColorProvider.ColorSecondaryText()));
        }

        if (courseSelected) {
            if (courseHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.VISIBLE);
                circleImageViewPicCourse.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourse.setVisibility(View.GONE);
                textViewAbbCourse.setVisibility(View.GONE);

                if (courseImageLink != null) {
                    if (courseImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourse);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourse);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourse.getContext()).clear(
                            circleImageViewPicCourse.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourse.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourse.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourse.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.GONE);
                circleImageViewPicCourse.setVisibility(View.GONE);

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

            textViewCourseTag.setText("Course - ");
            textViewCourseTag.setTypeface(mTypefaceSubHeading);
            textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(), ColorProvider.ColorSecondaryText()));
        }

        if (courseYearSelected) {
            if (courseYearHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.VISIBLE);
                circleImageViewPicCourseYear.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseYear.setVisibility(View.GONE);
                textViewAbbCourseYear.setVisibility(View.GONE);

                if (courseYearImageLink != null) {
                    if (courseYearImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseYear);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseYear);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourseYear.getContext()).clear(
                            circleImageViewPicCourseYear.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourseYear.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourseYear.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourseYear.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.GONE);
                circleImageViewPicCourseYear.setVisibility(View.GONE);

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

            textViewCourseYearTag.setText("Course year - ");
            textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
            textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(), ColorProvider.ColorSecondaryText()));
        }

        if (courseSemSelected) {
            if (courseSemHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.VISIBLE);
                circleImageViewPicCourseSem.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseSem.setVisibility(View.GONE);
                textViewAbbCourseSem.setVisibility(View.GONE);

                if (courseSemImageLink != null) {
                    if (courseSemImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseSem);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseSem);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourseSem.getContext()).clear(
                            circleImageViewPicCourseSem.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourseSem.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourseSem.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourseSem.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.GONE);
                circleImageViewPicCourseSem.setVisibility(View.GONE);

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

            textViewCourseSemTag.setText("Course sem - ");
            textViewCourseSemTag.setTypeface(mTypefaceSubHeading);
            textViewCourseSemTag.setTextColor(ContextCompat.getColor(textViewCourseSemTag.getContext(), ColorProvider.ColorSecondaryText()));
        }

        if (courseUnitSelected) {
            if (courseUnitHasImage > 0) {
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(View.VISIBLE);
                circleImageViewPicCourseUnit.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseUnit.setVisibility(View.GONE);
                textViewAbbCourseUnit.setVisibility(View.GONE);

                if (courseUnitImageLink != null) {
                    if (courseUnitImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseUnit);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseUnit);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourseUnit.getContext()).clear(
                            circleImageViewPicCourseUnit.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourseUnit.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourseUnit.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourseUnit.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(View.GONE);
                circleImageViewPicCourseUnit.setVisibility(View.GONE);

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

            textViewCourseUnitTag.setText("Course unit - ");
            textViewCourseUnitTag.setTypeface(mTypefaceSubHeading);
            textViewCourseUnitTag.setTextColor(ContextCompat.getColor(textViewCourseUnitTag.getContext(), ColorProvider.ColorSecondaryText()));
        }

        if (subjectSelected) {
            if (subjectHasImage > 0) {
                relativeLayoutOuterCircleImageViewSubject.setVisibility(View.VISIBLE);
                circleImageViewPicSubject.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewSubject.setVisibility(View.GONE);
                textViewAbbSubject.setVisibility(View.GONE);

                if (subjectImageLink != null) {
                    if (subjectImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(subjectImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSubject);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(subjectImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSubject);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicSubject.getContext()).clear(
                            circleImageViewPicSubject.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicSubject.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewSubject.setVisibility(View.GONE);
                circleImageViewPicSubject.setVisibility(View.GONE);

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

            textViewSubjectTag.setText("Subject - ");
            textViewSubjectTag.setTypeface(mTypefaceSubHeading);
            textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));
        }

        if (chapterSelected) {
            {
                relativeLayoutOuterCircleImageViewChapter.setVisibility(View.GONE);
                circleImageViewPicChapter.setVisibility(View.GONE);

                relativeLayoutInnerTextViewChapter.setVisibility(View.VISIBLE);
                textViewAbbChapter.setVisibility(View.VISIBLE);

                textViewAbbChapter.setText(String.valueOf(chapterPosition));
                textViewAbbChapter.setTypeface(mTypefaceHeading);
                textViewAbbChapter.setTextColor(ContextCompat.getColor(textViewAbbChapter.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewChapter.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewChapter.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbChapter.setBackground(ContextCompat.getDrawable(textViewAbbChapter.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewChapterTitle.setText(chapterTitle);
            textViewChapterTitle.setTypeface(mTypefaceHeading);
            textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewChapterTag.setText("Chapter - ");
            textViewChapterTag.setTypeface(mTypefaceSubHeading);
            textViewChapterTag.setTextColor(ContextCompat.getColor(textViewChapterTag.getContext(), ColorProvider.ColorSecondaryText()));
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(createdByUserSubAccountType)));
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

            textViewCreatedByTitle.setText("Created by - ");
            textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
            textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(), ColorProvider.ColorSecondaryText()));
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
                            ActivityCompat.requestPermissions(CreateEditViewManageContentReview.this,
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

    private void pickQuestionSquareImageFromGallery() {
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
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_QUESTION_SQUARE_SELECT_PICTURE);
        }
    }

    private void pickAnswerSquareImageFromGallery() {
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
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_ANSWER_SQUARE_SELECT_PICTURE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_QUESTION_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case REQUEST_ANSWER_SQUARE_SELECT_PICTURE: {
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
                    switch (imageSelectionTypeSquare) {
                        case 0: {
                            handleQuestionSquareCropResult(data);
                        }
                        break;

                        case 1: {
                            handleAnswerSquareCropResult(data);
                        }
                        break;
                    }
                }
                break;

                case REQUEST_QUESTION_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_QUESTION_SQUARE_PICTURE_SELECTED");
                    questionImageLink = data.getStringExtra("file_path");

                    if (questionImageLink != null) {
                        questionImageSelected = true;
                        if (questionImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(questionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewQuestionImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(questionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewQuestionImage);
                        }
                    } else {
                        questionImageSelected = false;
                        Glide.with(imageViewQuestionImage.getContext()).clear(
                                imageViewQuestionImage.getRootView());
                        imageViewQuestionImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }
                }
                break;

                case REQUEST_ANSWER_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_ANSWER_SQUARE_PICTURE_SELECTED");
                    answerImageLink = data.getStringExtra("file_path");

                    if (answerImageLink != null) {
                        answerImageSelected = true;
                        if (answerImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(answerImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewAnswerImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(answerImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewAnswerImage);
                        }
                    } else {
                        answerImageSelected = false;
                        Glide.with(imageViewAnswerImage.getContext()).clear(
                                imageViewAnswerImage.getRootView());
                        imageViewAnswerImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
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
                    courseUnitId = data.getIntExtra("select_id", 0);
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
                    subjectId = data.getIntExtra("select_id", 0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;
                    setSnackbar("Subject selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_CHAPTER: {
                    chapterId = data.getIntExtra("select_id", 0);
                    chapterTitle = data.getStringExtra("select_title");
                    chapterPosition = Integer.parseInt(data.getStringExtra("select_abb"));
                    chapterSelected = true;
                    setSnackbar("Chapter selected", "info");
                    setViews(this);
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
            } else if (requestCode == REQUEST_SELECT_CHAPTER) {
                chapterSelected = false;
                setSnackbar("Failed to select chapter", "alert");
                setViews(this);
            }else if(requestCode == REQUEST_QUESTION_SQUARE_PICTURE_SELECTED){
                questionImageSelected = false;
            }else if(requestCode == REQUEST_ANSWER_SQUARE_PICTURE_SELECTED){
                answerImageSelected = false;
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
        uCrop.start(CreateEditViewManageContentReview.this);
    }

    private void handleQuestionSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String questionForFileTemp = String.valueOf(System.currentTimeMillis());
            String questionForFile = "question_" + questionForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("review");
            String fileName = "record_review_image_userId_" + String.valueOf(USER_ID) + "_" + questionForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageContentReview.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageContentReviewActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_QUESTION_SQUARE_PICTURE_SELECTED);
        }
    }

    private void handleAnswerSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String answerForFileTemp = String.valueOf(System.currentTimeMillis());
            String answerForFile = "answer_" + answerForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("review");
            String fileName = "record_review_image_userId_" + String.valueOf(USER_ID) + "_" + answerForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageContentReview.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageContentReviewActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_ANSWER_SQUARE_PICTURE_SELECTED);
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
