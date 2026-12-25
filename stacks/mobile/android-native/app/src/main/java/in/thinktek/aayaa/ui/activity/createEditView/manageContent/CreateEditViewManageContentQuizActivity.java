package in.thinktek.aayaa.ui.activity.createEditView.manageContent;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_CREATE_UPDATE_QUIZ;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_GET_INDIVIDUAL_QUIZ;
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
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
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
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerQuizNumberOfAnswersAdapter;
import in.thinktek.aayaa.model.individual.manageContent.IndividualQuizModel;
import in.thinktek.aayaa.model.individual.manageContent.IndividualQuizObjectModel;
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

public class CreateEditViewManageContentQuizActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageContentQuizActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,streamSelected = false,
            courseSelected = false,courseYearSelected = false,courseSemSelected = false,
            courseUnitSelected = false,subjectSelected = false,imageSelectionTypeSquare = true,
            chapterSelected = false;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",questionText = "",
            questionImageLink = "",subjectTitle = "",subjectAbb = "",subjectImageLink = "",
            streamTitle = "",streamImageLink = "",streamAbb = "",courseTitle = "",
            courseImageLink = "",courseAbb = "",courseYearTitle = "",courseYearImageLink = "",
            courseYearAbb = "",courseSemTitle = "",courseSemImageLink = "",courseSemAbb = "",
            courseUnitTitle = "",courseUnitImageLink = "",courseUnitAbb = "",chapterTitle = "",
            optionA = "",optionB = "",optionC = "",optionD = "",
            schoolName = "", schoolAbb = "", schoolImageLink = "";
    int createdByHasImage = 0,chapterId = 0, subjectId = 0,
            subjectHasImage = 0,streamId = 0,streamHasImage = 0,
            courseId = 0,courseHasImage = 0,courseYearId = 0,courseYearHasImage = 0,
            hasCourseSem = 0,courseSemId = 0,courseSemHasImage = 0,hasCourseUnit = 0,
            courseUnitId = 0,courseUnitHasImage = 0,questionHasImage = 0,usedCount = 0,quizDatabaseId = 0,
            questionHasText = 0,chapterPosition = 0,difficulty = 0,answeredCorrectlyCount = 0,
            numberOfOptions = 0,optionAisAnswer = 0,optionBisAnswer = 0,optionCisAnswer = 0,
            optionDisAnswer = 0, schoolId = 0, schoolHasImage = 0;

    private static final int REQUEST_SELECT_STREAM = 333;
    private static final int REQUEST_SELECT_COURSE = 444;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;
    private static final int REQUEST_SELECT_COURSE_SEM = 666;
    private static final int REQUEST_SELECT_COURSE_UNIT = 777;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private static final int REQUEST_SELECT_CHAPTER = 999;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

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
    CheckBox checkBoxQuestionHasText;
    TextInputLayout textInputLayoutQuestion;
    EditText editTextQuestion;
    TextView textViewNumberOfAnswersTag;
    Spinner spinnerNumberOfAnswers;
    CustomSpinnerQuizNumberOfAnswersAdapter customSpinnerQuizNumberOfAnswersAdapter;

    CardView cardViewOptionA;
    LinearLayout linearLayoutOptionA;
    TextInputLayout textInputLayoutOptionA;
    EditText editTextOptionA;
    CheckBox checkBoxIsAnswerOptionA;

    CardView cardViewOptionB;
    LinearLayout linearLayoutOptionB;
    TextInputLayout textInputLayoutOptionB;
    EditText editTextOptionB;
    CheckBox checkBoxIsAnswerOptionB;

    CardView cardViewOptionC;
    LinearLayout linearLayoutOptionC;
    TextInputLayout textInputLayoutOptionC;
    EditText editTextOptionC;
    CheckBox checkBoxIsAnswerOptionC;

    CardView cardViewOptionD;
    LinearLayout linearLayoutOptionD;
    TextInputLayout textInputLayoutOptionD;
    EditText editTextOptionD;
    CheckBox checkBoxIsAnswerOptionD;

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

    private int levelNumberOfAnswers[] = {0, 1, 2};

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

        setContentView(R.layout.activity_create_edit_manage_content_quiz);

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
        textViewNumberOfAnswersTag = findViewById(R.id.text_view_number_of_answers_tag);
        spinnerNumberOfAnswers = findViewById(R.id.spinner_number_of_answers);
        customSpinnerQuizNumberOfAnswersAdapter = new CustomSpinnerQuizNumberOfAnswersAdapter(this, levelNumberOfAnswers);
        checkBoxQuestionHasText = findViewById(R.id.check_box_question_has_text);
        textInputLayoutQuestion = findViewById(R.id.text_input_layout_question);
        editTextQuestion = findViewById(R.id.edit_text_question);

        cardViewOptionA = findViewById(R.id.card_view_option_a);
        linearLayoutOptionA = findViewById(R.id.linear_layout_option_a);
        textInputLayoutOptionA = findViewById(R.id.text_input_layout_option_a);
        editTextOptionA = findViewById(R.id.edit_text_option_a);
        checkBoxIsAnswerOptionA = findViewById(R.id.check_box_option_a_is_answer);

        cardViewOptionB = findViewById(R.id.card_view_option_b);
        linearLayoutOptionB = findViewById(R.id.linear_layout_option_b);
        textInputLayoutOptionB = findViewById(R.id.text_input_layout_option_b);
        editTextOptionB = findViewById(R.id.edit_text_option_b);
        checkBoxIsAnswerOptionB = findViewById(R.id.check_box_option_b_is_answer);

        cardViewOptionC = findViewById(R.id.card_view_option_c);
        linearLayoutOptionC = findViewById(R.id.linear_layout_option_c);
        textInputLayoutOptionC = findViewById(R.id.text_input_layout_option_c);
        editTextOptionC = findViewById(R.id.edit_text_option_c);
        checkBoxIsAnswerOptionC = findViewById(R.id.check_box_option_c_is_answer);

        cardViewOptionD = findViewById(R.id.card_view_option_d);
        linearLayoutOptionD = findViewById(R.id.linear_layout_option_d);
        textInputLayoutOptionD = findViewById(R.id.text_input_layout_option_d);
        editTextOptionD = findViewById(R.id.edit_text_option_d);
        checkBoxIsAnswerOptionD = findViewById(R.id.check_box_option_d_is_answer);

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
        if (questionHasImage == 0) {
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
                    questionHasImage = 1;
                } else {
                    questionHasImage = 0;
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
        textViewNumberOfAnswersTag.setText("Number of options - ");
        textViewNumberOfAnswersTag.setTypeface(mTypefaceSubHeading);
        textViewNumberOfAnswersTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(), ColorProvider.ColorSecondaryText()));

        spinnerNumberOfAnswers.setAdapter(customSpinnerQuizNumberOfAnswersAdapter);
        spinnerNumberOfAnswers.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                setViews(view.getContext());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                setViews(spinnerNumberOfAnswers.getContext());
            }
        });

        if (questionHasText == 0) {
            AnimationHelper.collapse(textInputLayoutQuestion);
            checkBoxQuestionHasText.setChecked(false);
        } else {
            AnimationHelper.expand(textInputLayoutQuestion);
            checkBoxQuestionHasText.setChecked(true);
        }
        checkBoxQuestionHasText.setText("Question has text");
        checkBoxQuestionHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxQuestionHasText.setTypeface(mTypefaceSubHeading);
        checkBoxQuestionHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(textInputLayoutQuestion);
                } else {
                    AnimationHelper.collapse(textInputLayoutQuestion);
                }
            }
        });
        textInputLayoutQuestion.setCounterEnabled(true);
        textInputLayoutQuestion.setErrorEnabled(true);
        textInputLayoutQuestion.setCounterMaxLength(250);
        textInputLayoutQuestion.setTypeface(mTypefaceHeading);
        textInputLayoutQuestion.setErrorTextAppearance(R.style.MyAppTheme_TextInputLayout);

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


        cardViewOptionA.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutOptionA.setCounterEnabled(true);
        textInputLayoutOptionA.setErrorEnabled(true);
        textInputLayoutOptionA.setCounterMaxLength(150);
        textInputLayoutOptionA.setTypeface(mTypefaceHeading);
        editTextOptionA.setTypeface(mTypefaceSubHeading);
        editTextOptionA.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutOptionA.setHint("");
            editTextOptionA.setHint("Option A");
            editTextOptionA.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextOptionA.setHint("");
            textInputLayoutOptionA.setHint("Option A");
        }
        if(optionAisAnswer > 0){
            checkBoxIsAnswerOptionA.setChecked(true);
        }else{
            checkBoxIsAnswerOptionA.setChecked(false);
        }
        checkBoxIsAnswerOptionA.setText("Option A is the correct answer");
        checkBoxIsAnswerOptionA.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsAnswerOptionA.setTypeface(mTypefaceSubHeading);
        checkBoxIsAnswerOptionA.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    optionAisAnswer = 1;
                } else {
                    optionAisAnswer = 0;
                }
            }
        });


        cardViewOptionB.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutOptionB.setCounterEnabled(true);
        textInputLayoutOptionB.setErrorEnabled(true);
        textInputLayoutOptionB.setCounterMaxLength(150);
        textInputLayoutOptionB.setTypeface(mTypefaceHeading);
        editTextOptionB.setTypeface(mTypefaceSubHeading);
        editTextOptionB.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutOptionB.setHint("");
            editTextOptionB.setHint("Option B");
            editTextOptionB.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextOptionB.setHint("");
            textInputLayoutOptionB.setHint("Option B");
        }
        if(optionBisAnswer > 0){
            checkBoxIsAnswerOptionB.setChecked(true);
        }else{
            checkBoxIsAnswerOptionB.setChecked(false);
        }
        checkBoxIsAnswerOptionB.setText("Option B is the correct answer");
        checkBoxIsAnswerOptionB.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsAnswerOptionB.setTypeface(mTypefaceSubHeading);
        checkBoxIsAnswerOptionB.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    optionBisAnswer = 1;
                } else {
                    optionBisAnswer = 0;
                }
            }
        });


        cardViewOptionC.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutOptionC.setCounterEnabled(true);
        textInputLayoutOptionC.setErrorEnabled(true);
        textInputLayoutOptionC.setCounterMaxLength(150);
        textInputLayoutOptionC.setTypeface(mTypefaceHeading);
        editTextOptionC.setTypeface(mTypefaceSubHeading);
        editTextOptionC.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutOptionC.setHint("");
            editTextOptionC.setHint("Option C");
            editTextOptionC.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextOptionC.setHint("");
            textInputLayoutOptionC.setHint("Option C");
        }
        if(optionCisAnswer > 0){
            checkBoxIsAnswerOptionC.setChecked(true);
        }else{
            checkBoxIsAnswerOptionC.setChecked(false);
        }
        checkBoxIsAnswerOptionC.setText("Option C is the correct answer");
        checkBoxIsAnswerOptionC.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsAnswerOptionC.setTypeface(mTypefaceSubHeading);
        checkBoxIsAnswerOptionC.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    optionCisAnswer = 1;
                } else {
                    optionCisAnswer = 0;
                }
            }
        });


        cardViewOptionD.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutOptionD.setCounterEnabled(true);
        textInputLayoutOptionD.setErrorEnabled(true);
        textInputLayoutOptionD.setCounterMaxLength(150);
        textInputLayoutOptionD.setTypeface(mTypefaceHeading);
        editTextOptionD.setTypeface(mTypefaceSubHeading);
        editTextOptionD.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutOptionD.setHint("");
            editTextOptionD.setHint("Option D");
            editTextOptionD.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextOptionD.setHint("");
            textInputLayoutOptionD.setHint("Option D");
        }
        if(optionDisAnswer > 0){
            checkBoxIsAnswerOptionD.setChecked(true);
        }else{
            checkBoxIsAnswerOptionD.setChecked(false);
        }
        checkBoxIsAnswerOptionD.setText("Option D is the correct answer");
        checkBoxIsAnswerOptionD.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsAnswerOptionD.setTypeface(mTypefaceSubHeading);
        checkBoxIsAnswerOptionD.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    optionDisAnswer = 1;
                } else {
                    optionDisAnswer = 0;
                }
            }
        });

        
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
                        setSnackbar("Select stream before selecting course", "alert");
                    }
                } else {
                    setSnackbar("Select stream before selecting course", "alert");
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
                    if (checkBoxQuestionHasText.isChecked() && editTextQuestion.getText().length() > 250) {
                        setSnackbar("Question text has to be less than 250 characters", "alert");
                    } else if (checkBoxQuestionHasText.isChecked() && editTextQuestion.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Question text cannot be blank", "alert");
                    }else if (checkBoxHasImage.isChecked() && (questionImageLink.equalsIgnoreCase(""))){
                        setSnackbar("Please select an image for the question", "alert");
                    }else if(editTextOptionA.getText().length() > 150){
                        setSnackbar("Option A cannot be more than 150 characters", "alert");
                    }else if (editTextOptionA.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Option A cannot be blank", "alert");
                    }else if(editTextOptionB.getText().length() > 150){
                        setSnackbar("Option B cannot be more than 150 characters", "alert");
                    }else if (editTextOptionB.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Option B cannot be blank", "alert");
                    }else if(spinnerNumberOfAnswers.getSelectedItemPosition() > 0 && editTextOptionC.getText().length() > 150){
                        setSnackbar("Option C cannot be more than 150 characters", "alert");
                    }else if(spinnerNumberOfAnswers.getSelectedItemPosition() > 0 && editTextOptionC.getText().length() > 150){
                        setSnackbar("Option C cannot be blank", "alert");
                    }else if(spinnerNumberOfAnswers.getSelectedItemPosition() > 1 && editTextOptionD.getText().length() > 150){
                        setSnackbar("Option D cannot be more than 150 characters", "alert");
                    }else if(spinnerNumberOfAnswers.getSelectedItemPosition() > 1 && editTextOptionD.getText().length() > 150){
                        setSnackbar("Option D cannot be blank", "alert");
                    } else if (!checkBoxIsAnswerOptionA.isChecked() && !checkBoxIsAnswerOptionB.isChecked()
                    && !checkBoxIsAnswerOptionC.isChecked() && !checkBoxIsAnswerOptionD.isChecked()) {
                        setSnackbar("Select at least one option as answer", "alert");
                    }else if (streamId == 0){
                        setSnackbar("Please select a stream", "alert");
                    }else if(!streamSelected){
                        setSnackbar("Please select a stream", "alert");
                    }else if (courseId == 0){
                        setSnackbar("Please select a course", "alert");
                    }else if(!courseSelected){
                        setSnackbar("Please select a course", "alert");
                    }else if (courseYearId == 0){
                        setSnackbar("Please select a course year", "alert");
                    }else if(!courseYearSelected){
                        setSnackbar("Please select a course year", "alert");
                    }else if (checkBoxHasCourseSem.isChecked() && (courseSemId == 0 || !courseSemSelected)){
                        setSnackbar("Please select a course sem", "alert");
                    }else if (checkBoxHasCourseUnit.isChecked() && (courseUnitId == 0 || !courseUnitSelected)){
                        setSnackbar("Please select a course unit", "alert");
                    }else if (subjectId == 0){
                        setSnackbar("Please select a subject", "alert");
                    }else if(!subjectSelected){
                        setSnackbar("Please select a subject", "alert");
                    }else if (chapterId == 0){
                        setSnackbar("Please select a chapter", "alert");
                    }else if(!chapterSelected){
                        setSnackbar("Please select a chapter", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageContentQuizActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating quiz");
                            } else {
                                progressDialog.setTitle("Updating quiz");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            questionText = editTextQuestion.getText().toString();
                            optionA = editTextOptionA.getText().toString();
                            optionB = editTextOptionB.getText().toString();
                            optionC = editTextOptionC.getText().toString();
                            optionD = editTextOptionD.getText().toString();

                            switch(spinnerNumberOfAnswers.getSelectedItemPosition()){
                                case 0:{
                                    numberOfOptions = 2;
                                }break;

                                case 1:{
                                    numberOfOptions = 3;
                                }break;

                                case 2:{
                                    numberOfOptions = 4;
                                }break;
                            }
                            
                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxHasImage.isChecked()) {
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

                            if (checkBoxIsAnswerOptionA.isChecked()) {
                                optionAisAnswer = 1;
                            } else {
                                optionAisAnswer = 0;
                            }

                            if (checkBoxIsAnswerOptionB.isChecked()) {
                                optionBisAnswer = 1;
                            } else {
                                optionBisAnswer = 0;
                            }

                            if (checkBoxIsAnswerOptionC.isChecked()) {
                                optionCisAnswer = 1;
                            } else {
                                optionCisAnswer = 0;
                            }

                            if (checkBoxIsAnswerOptionD.isChecked()) {
                                optionCisAnswer = 1;
                            } else {
                                optionCisAnswer = 0;
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + QUIZ_CREATE_UPDATE_QUIZ;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response QUIZ_CREATE_UPDATE_QUIZ " + response);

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
                                                    setSnackbar("Quiz created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create quiz. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create quiz. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create quiz. Please try again", "alert");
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
                                        params.put("question", questionText);
                                        params.put("question_has_image", String.valueOf(questionHasImage));
                                        params.put("question_image_link", questionImageLink);
                                        params.put("number_of_options", String.valueOf(numberOfOptions));
                                        params.put("option_a", optionA);
                                        params.put("option_b", optionB);
                                        params.put("option_c", optionC);
                                        params.put("option_d", optionD);
                                        params.put("option_a_is_answer", String.valueOf(optionAisAnswer));
                                        params.put("option_b_is_answer", String.valueOf(optionBisAnswer));
                                        params.put("option_c_is_answer", String.valueOf(optionCisAnswer));
                                        params.put("option_d_is_answer", String.valueOf(optionDisAnswer));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("quiz_database_id", String.valueOf(quizDatabaseId));

                                        Log.d(TAG,"type " + type);
                                        Log.d(TAG,"subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG,"chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG,"question_has_text " + String.valueOf(questionHasText));
                                        Log.d(TAG,"question " + questionText);
                                        Log.d(TAG,"question_has_image " + String.valueOf(questionHasImage));
                                        Log.d(TAG,"question_image_link " + questionImageLink);
                                        Log.d(TAG,"number_of_options " + String.valueOf(numberOfOptions));
                                        Log.d(TAG,"option_a " + optionA);
                                        Log.d(TAG,"option_b " + optionB);
                                        Log.d(TAG,"option_c " + optionC);
                                        Log.d(TAG,"option_d " + optionD);
                                        Log.d(TAG,"option_a_is_answer " + String.valueOf(optionAisAnswer));
                                        Log.d(TAG,"option_b_is_answer " + String.valueOf(optionBisAnswer));
                                        Log.d(TAG,"option_c_is_answer " + String.valueOf(optionCisAnswer));
                                        Log.d(TAG,"option_d_is_answer " + String.valueOf(optionDisAnswer));
                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG,"quiz_database_id " + String.valueOf(quizDatabaseId));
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
                                        Log.d(TAG, "Response QUIZ_CREATE_UPDATE_QUIZ " + response);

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
                                                    setSnackbar("Quiz created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create quiz. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create quiz. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create quiz. Please try again", "alert");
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
                                        params.put("question", questionText);
                                        params.put("question_has_image", String.valueOf(questionHasImage));
                                        params.put("question_image_link", questionImageLink);
                                        params.put("number_of_options", String.valueOf(numberOfOptions));
                                        params.put("option_a", optionA);
                                        params.put("option_b", optionB);
                                        params.put("option_c", optionC);
                                        params.put("option_d", optionD);
                                        params.put("option_a_is_answer", String.valueOf(optionAisAnswer));
                                        params.put("option_b_is_answer", String.valueOf(optionBisAnswer));
                                        params.put("option_c_is_answer", String.valueOf(optionCisAnswer));
                                        params.put("option_d_is_answer", String.valueOf(optionDisAnswer));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("quiz_database_id", String.valueOf(quizDatabaseId));

                                        Log.d(TAG,"type " + type);
                                        Log.d(TAG,"subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG,"chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG,"question_has_text " + String.valueOf(questionHasText));
                                        Log.d(TAG,"question " + questionText);
                                        Log.d(TAG,"question_has_image " + String.valueOf(questionHasImage));
                                        Log.d(TAG,"question_image_link " + questionImageLink);
                                        Log.d(TAG,"number_of_options " + String.valueOf(numberOfOptions));
                                        Log.d(TAG,"option_a " + optionA);
                                        Log.d(TAG,"option_b " + optionB);
                                        Log.d(TAG,"option_c " + optionC);
                                        Log.d(TAG,"option_d " + optionD);
                                        Log.d(TAG,"option_a_is_answer " + String.valueOf(optionAisAnswer));
                                        Log.d(TAG,"option_b_is_answer " + String.valueOf(optionBisAnswer));
                                        Log.d(TAG,"option_c_is_answer " + String.valueOf(optionCisAnswer));
                                        Log.d(TAG,"option_d_is_answer " + String.valueOf(optionDisAnswer));
                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG,"quiz_database_id " + String.valueOf(quizDatabaseId));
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

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create quiz";
        } else {
            /*Get individual subject*/
            quizDatabaseId = getIntent().getIntExtra("quiz_database_id", 0);
            activityTitle = "Edit quiz";
            if (quizDatabaseId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewManageContentQuizActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching quiz details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + QUIZ_GET_INDIVIDUAL_QUIZ;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response QUIZ_GET_INDIVIDUAL_QUIZ " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get quiz details. Please try again", "info");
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

                            params.put("quiz_database_id", String.valueOf(quizDatabaseId));
                            Log.d(TAG, "quiz_database_id " + String.valueOf(quizDatabaseId));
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
                            Log.d(TAG, "Response QUIZ_GET_INDIVIDUAL_QUIZ " + response);
                            onResponseCall(context, response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get quiz details. Please try again", "info");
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

                            params.put("quiz_database_id", String.valueOf(quizDatabaseId));
                            Log.d(TAG, "quiz_database_id " + String.valueOf(quizDatabaseId));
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

    private void onResponseCall(Context context, String response) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualQuizModel individualQuizModel;

        if (!response.isEmpty()) {
            IndividualQuizObjectModel individualQuizObjectModel = mGson.fromJson(response, IndividualQuizObjectModel.class);
            error = individualQuizObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get quiz details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualQuizModel = individualQuizObjectModel.getIndividualQuizModel();
                if (individualQuizModel != null) {
                    /*Set model variables and call setView*/
                    questionHasText = individualQuizModel.getQuestionHasText();
                    questionText = individualQuizModel.getQuestionText();
                    questionHasImage = individualQuizModel.getQuestionHasImage();
                    questionImageLink = individualQuizModel.getQuestionImageLink();
                    usedCount = individualQuizModel.getUsedCount();

                    chapterId = individualQuizModel.getChapterId();
                    chapterTitle = individualQuizModel.getChapterTitle();
                    chapterPosition = individualQuizModel.getChapterPosition();

                    answeredCorrectlyCount = individualQuizModel.getAnsweredCorrectlyCount();
                    numberOfOptions = individualQuizModel.getNumberOfOptions();
                    optionA = individualQuizModel.getOptionA();
                    optionAisAnswer = individualQuizModel.getOptionAisAnswer();
                    optionB = individualQuizModel.getOptionB();
                    optionBisAnswer = individualQuizModel.getOptionBisAnswer();
                    optionC = individualQuizModel.getOptionC();
                    optionCisAnswer = individualQuizModel.getOptionCisAnswer();
                    optionD = individualQuizModel.getOptionD();
                    optionDisAnswer = individualQuizModel.getOptionDisAnswer();
                    difficulty = individualQuizModel.getDifficulty();

                    isDeleted = individualQuizModel.getIsDeleted();

                    createdByName = individualQuizModel.getCreatedByUserName();
                    createdByHasImage = individualQuizModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualQuizModel.getCreatedByUserImageLink();
                    createdByAbb = individualQuizModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualQuizModel.getCreatedByUserSubAccountType();
                    createdByDate = individualQuizModel.getDateCreated();
                    createdByDateTag = individualQuizModel.getDateModified();

                    subjectId = individualQuizModel.getSubjectId();
                    subjectTitle = individualQuizModel.getSubjectTitle();
                    subjectAbb = individualQuizModel.getSubjectAbb();
                    subjectHasImage = individualQuizModel.getSubjectHasImage();
                    subjectImageLink = individualQuizModel.getSubjectImageLink();

                    streamId = individualQuizModel.getStreamId();
                    streamTitle = individualQuizModel.getStreamTitle();
                    streamHasImage = individualQuizModel.getStreamHasImage();
                    streamImageLink = individualQuizModel.getStreamImageLink();
                    streamAbb = individualQuizModel.getStreamAbb();

                    courseId = individualQuizModel.getCourseId();
                    courseTitle = individualQuizModel.getCourseTitle();
                    courseHasImage = individualQuizModel.getCourseHasImage();
                    courseImageLink = individualQuizModel.getCourseImageLink();
                    courseAbb = individualQuizModel.getCourseAbb();

                    courseYearId = individualQuizModel.getCourseYearId();
                    courseYearTitle = individualQuizModel.getCourseYearTitle();
                    courseYearHasImage = individualQuizModel.getCourseYearHasImage();
                    courseYearImageLink = individualQuizModel.getCourseYearImageLink();
                    courseYearAbb = individualQuizModel.getCourseYearAbb();

                    hasCourseSem = individualQuizModel.getHasCourseSem();
                    courseSemId = individualQuizModel.getCourseSemId();
                    courseSemTitle = individualQuizModel.getCourseSemTitle();
                    courseSemHasImage = individualQuizModel.getCourseSemHasImage();
                    courseSemImageLink = individualQuizModel.getCourseSemImageLink();
                    courseSemAbb = individualQuizModel.getCourseSemAbb();

                    hasCourseUnit = individualQuizModel.getHasCourseUnit();
                    courseUnitId = individualQuizModel.getCourseUnitId();
                    courseUnitTitle = individualQuizModel.getCourseUnitTitle();
                    courseUnitHasImage = individualQuizModel.getCourseUnitHasImage();
                    courseUnitImageLink = individualQuizModel.getCourseUnitImageLink();
                    courseUnitAbb = individualQuizModel.getCourseUnitAbb();

                    schoolId = individualQuizModel.getSchoolId();
                    schoolName = individualQuizModel.getSchoolTitle();
                    schoolAbb = individualQuizModel.getSchoolAbb();
                    schoolHasImage = individualQuizModel.getSchoolHasImage();
                    schoolImageLink = individualQuizModel.getSchoolImageLink();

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

                    switch (numberOfOptions){
                        case 2:{
                            spinnerNumberOfAnswers.setSelection(0);
                        }break;

                        case 3:{
                            spinnerNumberOfAnswers.setSelection(1);
                        }break;

                        case 4:{
                            spinnerNumberOfAnswers.setSelection(2);
                        }break;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get quiz details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get quiz details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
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
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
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
            checkBoxDelete.setEnabled(true);
            checkBoxHasImage.setEnabled(true);

            checkBoxIsAnswerOptionA.setEnabled(true);
            checkBoxIsAnswerOptionB.setEnabled(true);
            checkBoxIsAnswerOptionC.setEnabled(true);
            checkBoxIsAnswerOptionD.setEnabled(true);

            checkBoxHasCourseSem.setEnabled(true);
            checkBoxHasCourseUnit.setEnabled(true);

            textInputLayoutQuestion.setEnabled(true);
            
            textInputLayoutOptionA.setEnabled(true);
            textInputLayoutOptionB.setEnabled(true);
            textInputLayoutOptionC.setEnabled(true);
            textInputLayoutOptionD.setEnabled(true);
            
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

            editTextOptionA.setEnabled(true);
            editTextOptionB.setEnabled(true);
            editTextOptionC.setEnabled(true);
            editTextOptionD.setEnabled(true);

            imageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxQuestionHasText.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasImage.setEnabled(false);

            checkBoxIsAnswerOptionA.setEnabled(false);
            checkBoxIsAnswerOptionB.setEnabled(false);
            checkBoxIsAnswerOptionC.setEnabled(false);
            checkBoxIsAnswerOptionD.setEnabled(false);

            checkBoxHasCourseSem.setEnabled(false);
            checkBoxHasCourseUnit.setEnabled(false);

            textInputLayoutQuestion.setEnabled(false);

            textInputLayoutOptionA.setEnabled(false);
            textInputLayoutOptionB.setEnabled(false);
            textInputLayoutOptionC.setEnabled(false);
            textInputLayoutOptionD.setEnabled(false);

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

            editTextOptionA.setEnabled(false);
            editTextOptionB.setEnabled(false);
            editTextOptionC.setEnabled(false);
            editTextOptionD.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!questionText.equalsIgnoreCase("")) {
            editTextQuestion.setText(questionText);
        }

        if (!optionA.equalsIgnoreCase("")) {
            editTextOptionA.setText(optionA);
        }

        if (!optionB.equalsIgnoreCase("")) {
            editTextOptionB.setText(optionB);
        }

        if (!optionC.equalsIgnoreCase("")) {
            editTextOptionC.setText(optionC);
        }

        if (!optionD.equalsIgnoreCase("")) {
            editTextOptionD.setText(optionD);
        }

        if(streamSelected){
            AnimationHelper.expand(linearLayoutMainStream);
            buttonSelectStream.setText("Change stream");
        }else{
            AnimationHelper.collapse(linearLayoutMainStream);
        }

        if(courseSelected){
            AnimationHelper.expand(linearLayoutMainCourse);
            buttonSelectCourse.setText("Change course");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourse);
        }

        if(courseYearSelected){
            AnimationHelper.expand(linearLayoutMainCourseYear);
            buttonSelectCourseYear.setText("Change course year");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourseYear);
        }

        if(courseSemSelected){
            AnimationHelper.expand(linearLayoutMainCourseSem);
            buttonSelectCourseSem.setText("Change course sem");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourseSem);
        }

        if(courseUnitSelected){
            AnimationHelper.expand(linearLayoutMainCourseUnit);
            buttonSelectCourseUnit.setText("Change course unit");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourseUnit);
        }

        if(subjectSelected){
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        }else{
            AnimationHelper.collapse(linearLayoutMainSubject);
        }

        if(chapterSelected){
            AnimationHelper.expand(linearLayoutMainChapter);
            buttonSelectChapter.setText("Change chapter");
        }else{
            AnimationHelper.collapse(linearLayoutMainChapter);
        }

        if (questionHasImage > 0) {
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        } else {
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }



        Log.d(TAG, "spinnerNumberOfAnswers - "
                + String.valueOf(spinnerNumberOfAnswers.getSelectedItemPosition()));

        switch (spinnerNumberOfAnswers.getSelectedItemPosition()){
            case 0:{
                cardViewOptionA.setVisibility(VISIBLE);
                cardViewOptionB.setVisibility(VISIBLE);
                cardViewOptionC.setVisibility(GONE);
                cardViewOptionD.setVisibility(GONE);
                AnimationHelper.expand(linearLayoutOptionA);
                AnimationHelper.expand(linearLayoutOptionB);
                AnimationHelper.collapse(linearLayoutOptionC);
                AnimationHelper.collapse(linearLayoutOptionD);
            }break;

            case 1:{
                cardViewOptionA.setVisibility(VISIBLE);
                cardViewOptionB.setVisibility(VISIBLE);
                cardViewOptionC.setVisibility(VISIBLE);
                cardViewOptionD.setVisibility(GONE);
                AnimationHelper.expand(linearLayoutOptionA);
                AnimationHelper.expand(linearLayoutOptionB);
                AnimationHelper.expand(linearLayoutOptionC);
                AnimationHelper.collapse(linearLayoutOptionD);
            }break;

            case 2:{
                cardViewOptionA.setVisibility(VISIBLE);
                cardViewOptionB.setVisibility(VISIBLE);
                cardViewOptionC.setVisibility(VISIBLE);
                cardViewOptionD.setVisibility(VISIBLE);
                AnimationHelper.expand(linearLayoutOptionA);
                AnimationHelper.expand(linearLayoutOptionB);
                AnimationHelper.expand(linearLayoutOptionC);
                AnimationHelper.expand(linearLayoutOptionD);
            }break;
        }

        /*Image Code*/
        if (!questionImageLink.equalsIgnoreCase("")) {
            if (questionHasImage > 0) {
                if (questionImageLink != null) {
                    if (questionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(questionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(imageViewImage);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(questionImageLink)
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
            }
        }

        if(streamSelected){
            if(streamHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.GONE);
                circleImageViewPicStream.setVisibility(View.GONE);

                relativeLayoutInnerTextViewStream.setVisibility(View.VISIBLE);
                textViewAbbStream.setVisibility(View.VISIBLE);

                textViewAbbStream.setText(streamAbb);
                textViewAbbStream.setTypeface(mTypefaceHeading);
                textViewAbbStream.setTextColor(ContextCompat.getColor(textViewAbbStream.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewStream.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStream.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbStream.setBackground(ContextCompat.getDrawable(textViewAbbStream.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewStreamTitle.setText(streamTitle);
            textViewStreamTitle.setTypeface(mTypefaceHeading);
            textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewStreamTag.setText("Stream - ");
            textViewStreamTag.setTypeface(mTypefaceSubHeading);
            textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(courseSelected){
            if(courseHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.GONE);
                circleImageViewPicCourse.setVisibility(View.GONE);

                relativeLayoutInnerTextViewCourse.setVisibility(View.VISIBLE);
                textViewAbbCourse.setVisibility(View.VISIBLE);

                textViewAbbCourse.setText(courseAbb);
                textViewAbbCourse.setTypeface(mTypefaceHeading);
                textViewAbbCourse.setTextColor(ContextCompat.getColor(textViewAbbCourse.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewCourse.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourse.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourse.setBackground(ContextCompat.getDrawable(textViewAbbCourse.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseTitle.setText(courseTitle);
            textViewCourseTitle.setTypeface(mTypefaceHeading);
            textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewCourseTag.setText("Course - ");
            textViewCourseTag.setTypeface(mTypefaceSubHeading);
            textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(courseYearSelected){
            if(courseYearHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.GONE);
                circleImageViewPicCourseYear.setVisibility(View.GONE);

                relativeLayoutInnerTextViewCourseYear.setVisibility(View.VISIBLE);
                textViewAbbCourseYear.setVisibility(View.VISIBLE);

                textViewAbbCourseYear.setText(courseYearAbb);
                textViewAbbCourseYear.setTypeface(mTypefaceHeading);
                textViewAbbCourseYear.setTextColor(ContextCompat.getColor(textViewAbbCourseYear.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewCourseYear.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseYear.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourseYear.setBackground(ContextCompat.getDrawable(textViewAbbCourseYear.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseYearTitle.setText(courseYearTitle);
            textViewCourseYearTitle.setTypeface(mTypefaceHeading);
            textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewCourseYearTag.setText("Course year - ");
            textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
            textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(courseSemSelected){
            if(courseSemHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.GONE);
                circleImageViewPicCourseSem.setVisibility(View.GONE);

                relativeLayoutInnerTextViewCourseSem.setVisibility(View.VISIBLE);
                textViewAbbCourseSem.setVisibility(View.VISIBLE);

                textViewAbbCourseSem.setText(courseSemAbb);
                textViewAbbCourseSem.setTypeface(mTypefaceHeading);
                textViewAbbCourseSem.setTextColor(ContextCompat.getColor(textViewAbbCourseSem.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewCourseSem.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseSem.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourseSem.setBackground(ContextCompat.getDrawable(textViewAbbCourseSem.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseSemTitle.setText(courseSemTitle);
            textViewCourseSemTitle.setTypeface(mTypefaceHeading);
            textViewCourseSemTitle.setTextColor(ContextCompat.getColor(textViewCourseSemTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewCourseSemTag.setText("Course sem - ");
            textViewCourseSemTag.setTypeface(mTypefaceSubHeading);
            textViewCourseSemTag.setTextColor(ContextCompat.getColor(textViewCourseSemTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(courseUnitSelected){
            if(courseUnitHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(View.GONE);
                circleImageViewPicCourseUnit.setVisibility(View.GONE);

                relativeLayoutInnerTextViewCourseUnit.setVisibility(View.VISIBLE);
                textViewAbbCourseUnit.setVisibility(View.VISIBLE);

                textViewAbbCourseUnit.setText(courseUnitAbb);
                textViewAbbCourseUnit.setTypeface(mTypefaceHeading);
                textViewAbbCourseUnit.setTextColor(ContextCompat.getColor(textViewAbbCourseUnit.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewCourseUnit.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseUnit.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCourseUnit.setBackground(ContextCompat.getDrawable(textViewAbbCourseUnit.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewCourseUnitTitle.setText(courseUnitTitle);
            textViewCourseUnitTitle.setTypeface(mTypefaceHeading);
            textViewCourseUnitTitle.setTextColor(ContextCompat.getColor(textViewCourseUnitTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewCourseUnitTag.setText("Course unit - ");
            textViewCourseUnitTag.setTypeface(mTypefaceSubHeading);
            textViewCourseUnitTag.setTextColor(ContextCompat.getColor(textViewCourseUnitTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(subjectSelected){
            if(subjectHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewSubject.setVisibility(View.GONE);
                circleImageViewPicSubject.setVisibility(View.GONE);

                relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                textViewAbbSubject.setVisibility(View.VISIBLE);

                textViewAbbSubject.setText(subjectAbb);
                textViewAbbSubject.setTypeface(mTypefaceHeading);
                textViewAbbSubject.setTextColor(ContextCompat.getColor(textViewAbbSubject.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbSubject.setBackground(ContextCompat.getDrawable(textViewAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewSubjectTitle.setText(subjectTitle);
            textViewSubjectTitle.setTypeface(mTypefaceHeading);
            textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewSubjectTag.setText("Subject - ");
            textViewSubjectTag.setTypeface(mTypefaceSubHeading);
            textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),ColorProvider.ColorSecondaryText()));
        }

        if(chapterSelected){
            {
                relativeLayoutOuterCircleImageViewChapter.setVisibility(View.GONE);
                circleImageViewPicChapter.setVisibility(View.GONE);

                relativeLayoutInnerTextViewChapter.setVisibility(View.VISIBLE);
                textViewAbbChapter.setVisibility(View.VISIBLE);

                textViewAbbChapter.setText(String.valueOf(chapterPosition));
                textViewAbbChapter.setTypeface(mTypefaceHeading);
                textViewAbbChapter.setTextColor(ContextCompat.getColor(textViewAbbChapter.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewChapter.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewChapter.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbChapter.setBackground(ContextCompat.getDrawable(textViewAbbChapter.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewChapterTitle.setText(chapterTitle);
            textViewChapterTitle.setTypeface(mTypefaceHeading);
            textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewChapterTag.setText("Chapter - ");
            textViewChapterTag.setTypeface(mTypefaceSubHeading);
            textViewChapterTag.setTextColor(ContextCompat.getColor(textViewChapterTag.getContext(),ColorProvider.ColorSecondaryText()));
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

            textViewCreatedByTitle.setText("Created by - ");
            textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
            textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));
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
                            ActivityCompat.requestPermissions(CreateEditViewManageContentQuizActivity.this,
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
                    questionImageLink = data.getStringExtra("file_path");

                    if (questionImageLink != null) {
                        if (questionImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(questionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(questionImageLink)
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

                case REQUEST_SELECT_STREAM:{
                    streamImageLink = data.getStringExtra("select_image_link");
                    streamHasImage = data.getIntExtra("select_has_image", 0);
                    streamTitle = data.getStringExtra("select_title");
                    streamAbb = data.getStringExtra("select_abb");
                    streamSelected = true;
                    int receivedStreamId = data.getIntExtra("select_id",0);
                    if(streamId == 0){
                        streamId = receivedStreamId;
                    }else if(streamId == receivedStreamId){
                        streamId = receivedStreamId;
                    }else{
                        streamId = receivedStreamId;
                        courseSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Stream selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_COURSE:{
                    courseImageLink = data.getStringExtra("select_image_link");
                    courseHasImage = data.getIntExtra("select_has_image", 0);
                    courseTitle = data.getStringExtra("select_title");
                    courseAbb = data.getStringExtra("select_abb");
                    courseSelected = true;
                    int receivedCourseId = data.getIntExtra("select_id",0);
                    if(courseId == 0){
                        courseId = receivedCourseId;
                    }else if(courseId == receivedCourseId){
                        courseId = receivedCourseId;
                    }else{
                        courseId = receivedCourseId;
                        courseYearSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Course selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_COURSE_YEAR:{
                    courseYearImageLink = data.getStringExtra("select_image_link");
                    courseYearHasImage = data.getIntExtra("select_has_image", 0);
                    courseYearTitle = data.getStringExtra("select_title");
                    courseYearAbb = data.getStringExtra("select_abb");
                    courseYearSelected = true;
                    int receivedCourseYearId = data.getIntExtra("select_id",0);
                    if(courseYearId == 0){
                        courseYearId = receivedCourseYearId;
                    }else if(courseYearId == receivedCourseYearId){
                        courseYearId = receivedCourseYearId;
                    }else{
                        courseYearId = receivedCourseYearId;
                        courseSemSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Course year selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_COURSE_SEM:{
                    courseSemImageLink = data.getStringExtra("select_image_link");
                    courseSemHasImage = data.getIntExtra("select_has_image", 0);
                    courseSemTitle = data.getStringExtra("select_title");
                    courseSemAbb = data.getStringExtra("select_abb");
                    courseSemSelected = true;
                    int receivedCourseSemId = data.getIntExtra("select_id",0);
                    if(courseSemId == 0){
                        courseSemId = receivedCourseSemId;
                    }else if(courseSemId == receivedCourseSemId){
                        courseSemId = receivedCourseSemId;
                    }else{
                        courseSemId = receivedCourseSemId;
                        courseUnitSelected = false;
                        subjectSelected = false;
                    }
                    setSnackbar("Course sem selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_COURSE_UNIT:{
                    courseUnitImageLink = data.getStringExtra("select_image_link");
                    courseUnitHasImage = data.getIntExtra("select_has_image", 0);
                    courseUnitTitle = data.getStringExtra("select_title");
                    courseUnitAbb = data.getStringExtra("select_abb");
                    courseUnitId = data.getIntExtra("select_id",0);
                    courseUnitSelected = true;
                    int receivedCourseUnitId = data.getIntExtra("select_id",0);
                    if(courseUnitId == 0){
                        courseUnitId = receivedCourseUnitId;
                    }else if(courseUnitId == receivedCourseUnitId){
                        courseUnitId = receivedCourseUnitId;
                    }else{
                        courseUnitId = receivedCourseUnitId;
                        subjectSelected = false;
                    }
                    setSnackbar("Course unit selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_SUBJECT:{
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectId = data.getIntExtra("select_id",0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;
                    setSnackbar("Subject selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_CHAPTER:{
                    chapterId = data.getIntExtra("select_id",0);
                    chapterTitle = data.getStringExtra("select_title");
                    chapterPosition = Integer.parseInt(data.getStringExtra("select_abb"));
                    chapterSelected = true;
                    setSnackbar("Chapter selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_STREAM){
                streamSelected = false;
                setSnackbar("Failed to select stream","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_COURSE){
                courseSelected = false;
                setSnackbar("Failed to select course","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_COURSE_YEAR){
                courseYearSelected = false;
                setSnackbar("Failed to select course year","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_COURSE_SEM){
                courseSemSelected = false;
                setSnackbar("Failed to select course sem","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_COURSE_UNIT){
                courseUnitSelected = false;
                setSnackbar("Failed to select course unit","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_SUBJECT){
                subjectSelected = false;
                setSnackbar("Failed to select subject","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_CHAPTER){
                chapterSelected = false;
                setSnackbar("Failed to select chapter","alert");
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
        uCrop.start(CreateEditViewManageContentQuizActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String quizTitleForFileTemp = String.valueOf(System.currentTimeMillis());;
            String quizTitleForFile = quizTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("quiz");
            String fileName = "record_quiz_image_userId_" + String.valueOf(USER_ID) + "_" + quizTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageContentQuizActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageContentQuizActivity");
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
