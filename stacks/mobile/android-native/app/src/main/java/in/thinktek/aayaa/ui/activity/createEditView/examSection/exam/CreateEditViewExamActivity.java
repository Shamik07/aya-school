package in.thinktek.aayaa.ui.activity.createEditView.examSection.exam;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_CREATE_UPDATE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_GET_INDIVIDUAL_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_NOTIFY_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.FILE_SIZE_LIMIT;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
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
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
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
import android.widget.Toast;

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
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.examSection.ExamCoachExamListOfNotificationsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.QuestionPaperGenerateActivity;

public class CreateEditViewExamActivity extends AppCompatActivity {

    private static final String TAG = CreateEditViewExamActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain, linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabNotify, fabExamCoach, fabQuestionPaperGenerate;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0, teacherHasImage = 0, examConducted = 0, examResultsUploaded = 0, notificationSent = 0,
            oneDayNotificationSent = 0, questionPaperLinkUploaded = 0, solutionPaperLinkUploaded = 0,
            subjectHasImage = 0, examMainHasImage = 0, hasOutSideQuestions = 0,
            divisionHasImage = 0, isPublic = 0, questionPaperIsSet = 0;
    private boolean changesMade = false, canEdit = false, imageSelectionTypeSquare = false;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private static final int REQUEST_SELECT_MAIN_EXAM = 8457;
    private static final int REQUEST_SELECT_DIVISION = 999;
    private String type = "create", activityTitle = "Create an exam";
    private ProgressDialog progressDialog;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "", questionPaperLink = "",
            solutionPaperLink = "", examDate = "", examFromTime = "", examTillTime = "",
            examTitle = "", examAbb = "", examDescription = "", examImageLink = "", examType = "school", teacherName = "",
            teacherUserSubAccountType = "", teacherImageLink = "", teacherAbb = "",
            subjectTitle = "", subjectAbb = "", subjectImageLink = "", divisionName = "", examMainAbb = "",
            examMainImageLink = "", examMainTitle = "", divisionAbb = "", divisionImageLink = "";
    int createdByHasImage = 0, examHasImage = 0, isPartOfMainExam = 0,
            hasQuestionPaperLink = 0, hasSolutionPaperLink = 0, subjectId = 0,
            examMainId = 0, passingScore = 0, maxScore = 0,
            examId = 0, isCreator = 0;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_QUESTION_PAPER_LINK = 3;
    private static final int REQUEST_SELECT_SOLUTION_PAPER_LINK = 4;
    boolean subjectSelected = false, mainExamSelected = false, questionPaperLinkSelected = false,
            solutionPaperLinkSelected = false, divisionSelected = false;
    private StorageReference storageReference;
    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;
    private Uri filePathQuestionPaperLink, filePathSolutionPaperLink;
    int startYear, startMonth, startDay, hour, minute;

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

    CardView cardViewScore;
    TextView textViewScoreTitle;
    LinearLayout linearLayoutScore;
    TextInputLayout textInputLayoutPassingScore;
    EditText editTextPassingScore;
    TextInputLayout textInputLayoutMaxScore;
    EditText editTextMaxScore;

    CardView cardViewExamDateTime;
    TextView textViewExamDateTimeTitle;
    LinearLayout linearLayoutExamDateTime;
    TextInputLayout textInputLayoutExamDate;
    EditText editTextExamDate;
    TextInputLayout textInputLayoutExamFromTime;
    EditText editTextExamFromTime;
    TextInputLayout textInputLayoutExamTillTime;
    EditText editTextExamTillTime;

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

    CardView cardViewExamFor;
    CheckBox checkBoxQuestionPaperIsSet;
    CheckBox checkBoxHasOutsideQuestions;
    CheckBox checkBoxIsPublic;
    CheckBox checkBoxIsPartOfMainExam;
    LinearLayout linearLayoutExamFor;
    TextView textViewExamForTag;
    LinearLayout linearLayoutMainExamFor;
    RelativeLayout relativeLayoutImageMainExamFor;
    RelativeLayout relativeLayoutOuterCircleImageViewExamFor;
    CircleImageView circleImageViewPicExamFor;
    RelativeLayout relativeLayoutInnerTextViewExamFor;
    TextView textViewAbbExamFor;
    TextView textViewExamForTitle;
    Button buttonSelectExamFor;

    CardView cardViewQuestionPaperLink;
    CheckBox checkBoxQuestionPaperLinkUploaded;
    LinearLayout linearLayoutQuestionPaperLink;
    TextView textViewQuestionPaperLink;
    SquareLayout squareLayoutQuestionPaper;
    WebView webViewQuestionPaper;
    Button buttonSelectQuestionPaperLink;

    CardView cardViewSolutionPaperLink;
    CheckBox checkBoxSolutionPaperLinkUploaded;
    LinearLayout linearLayoutSolutionPaperLink;
    TextView textViewSolutionPaperLink;
    SquareLayout squareLayoutSolutionPaper;
    WebView webViewSolutionPaper;
    Button buttonSelectSolutionPaperLink;

    int schoolDivId = 0;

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

        setContentView(R.layout.activity_create_edit_view_exam);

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

        storageReference = FirebaseServiceAdapter.getStorageReference(this);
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
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewScore = findViewById(R.id.card_view_score);
        textViewScoreTitle = findViewById(R.id.text_view_score_title);
        linearLayoutScore = findViewById(R.id.linear_layout_score);
        textInputLayoutPassingScore = findViewById(R.id.text_input_layout_passing_score);
        editTextPassingScore = findViewById(R.id.edit_text_passing_score);
        textInputLayoutMaxScore = findViewById(R.id.text_input_layout_max_score);
        editTextMaxScore = findViewById(R.id.edit_text_max_score);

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

        cardViewExamDateTime = findViewById(R.id.card_view_exam_date_time);
        textViewExamDateTimeTitle = findViewById(R.id.text_view_exam_date_time_title);
        linearLayoutExamDateTime = findViewById(R.id.linear_layout_exam_date_time);
        textInputLayoutExamDate = findViewById(R.id.text_input_layout_exam_date);
        editTextExamDate = findViewById(R.id.edit_text_exam_date);
        textInputLayoutExamFromTime = findViewById(R.id.text_input_layout_exam_from_time);
        editTextExamFromTime = findViewById(R.id.edit_text_exam_from_time);
        textInputLayoutExamTillTime = findViewById(R.id.text_input_layout_exam_till_time);
        editTextExamTillTime = findViewById(R.id.edit_text_exam_till_time);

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

        cardViewExamFor = findViewById(R.id.card_view_exam_for);
        checkBoxQuestionPaperIsSet = findViewById(R.id.check_box_question_paper_is_set);
        checkBoxHasOutsideQuestions = findViewById(R.id.check_box_has_outside_question);
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);
        checkBoxIsPartOfMainExam = findViewById(R.id.check_box_is_part_of_main_exam);
        linearLayoutExamFor = findViewById(R.id.linear_layout_exam_for);
        textViewExamForTag = findViewById(R.id.text_view_exam_for_tag);
        linearLayoutMainExamFor = findViewById(R.id.linear_layout_main_exam_for);
        relativeLayoutImageMainExamFor = findViewById(R.id.relative_layout_image_main_exam_for);
        relativeLayoutOuterCircleImageViewExamFor = findViewById(R.id.relative_layout_outer_circle_image_view_exam_for);
        circleImageViewPicExamFor = findViewById(R.id.circle_image_view_pic_exam_for);
        relativeLayoutInnerTextViewExamFor = findViewById(R.id.relative_layout_inner_text_view_exam_for);
        textViewAbbExamFor = findViewById(R.id.text_view_abb_exam_for);
        textViewExamForTitle = findViewById(R.id.text_view_exam_for_title);
        buttonSelectExamFor = findViewById(R.id.button_select_exam_for);

        cardViewQuestionPaperLink = findViewById(R.id.card_view_question_paper_link);
        checkBoxQuestionPaperLinkUploaded = findViewById(R.id.check_box_question_paper_link_uploaded);
        linearLayoutQuestionPaperLink = findViewById(R.id.linear_layout_question_paper_link);
        textViewQuestionPaperLink = findViewById(R.id.text_view_question_paper_link);
        squareLayoutQuestionPaper = findViewById(R.id.square_layout_question_paper);
        webViewQuestionPaper = findViewById(R.id.web_view_question_paper);
        buttonSelectQuestionPaperLink = findViewById(R.id.button_select_question_paper_link);

        cardViewSolutionPaperLink = findViewById(R.id.card_view_solution_paper_link);
        checkBoxSolutionPaperLinkUploaded = findViewById(R.id.check_box_solution_paper_link_uploaded);
        linearLayoutSolutionPaperLink = findViewById(R.id.linear_layout_solution_paper_link);
        textViewSolutionPaperLink = findViewById(R.id.text_view_solution_paper_link);
        squareLayoutSolutionPaper = findViewById(R.id.square_layout_solution_paper);
        webViewSolutionPaper = findViewById(R.id.web_view_solution_paper);
        buttonSelectSolutionPaperLink = findViewById(R.id.button_select_solution_paper_link);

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
        fabExamCoach = findViewById(R.id.fab_exam_coach);
        fabQuestionPaperGenerate = findViewById(R.id.fab_question_paper_generate);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");

        mainExamSelected = getIntent().getBooleanExtra("main_exam_selected", false);
        if (mainExamSelected) {
            isPartOfMainExam = 1;
            examMainId = getIntent().getIntExtra("exam_main_id", 0);
            examMainTitle = getIntent().getStringExtra("exam_main_title");
            examMainHasImage = getIntent().getIntExtra("exam_main_has_image", 0);
            examMainImageLink = getIntent().getStringExtra("exam_main_image_link");
            examMainAbb = getIntent().getStringExtra("exam_main_abb");
        }

        examType = getIntent().getStringExtra("exam_type");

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


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (examHasImage == 0) {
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
                    examHasImage = 1;
                    if (!examImageLink.isEmpty()) {
                        setViews(checkBoxHasImage.getContext());
                    }
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    examHasImage = 0;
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
            editTextTitle.setHint("Exam title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Exam title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Exam abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Exam abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Exam description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Exam description");
        }


        cardViewScore.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewScoreTitle.setText("Exam scoring -");
        textViewScoreTitle.setTypeface(mTypefaceHeading);
        textViewScoreTitle.setTextColor(ContextCompat.getColor(textViewScoreTitle.getContext(),
                ColorProvider.ColorSecondaryText()));
        textInputLayoutPassingScore.setCounterEnabled(true);
        textInputLayoutPassingScore.setErrorEnabled(true);
        textInputLayoutPassingScore.setCounterMaxLength(3);
        textInputLayoutPassingScore.setTypeface(mTypefaceHeading);

        editTextPassingScore.setTypeface(mTypefaceHeading);
        editTextPassingScore.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPassingScore.setHint("");
            editTextPassingScore.setHint("Passing score");
            editTextPassingScore.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPassingScore.setHint("");
            textInputLayoutPassingScore.setHint("Passing score");
        }

        textInputLayoutMaxScore.setCounterEnabled(true);
        textInputLayoutMaxScore.setErrorEnabled(true);
        textInputLayoutMaxScore.setCounterMaxLength(3);
        textInputLayoutMaxScore.setTypeface(mTypefaceHeading);

        editTextMaxScore.setTypeface(mTypefaceHeading);
        editTextMaxScore.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMaxScore.setHint("");
            editTextMaxScore.setHint("Max score");
            editTextMaxScore.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMaxScore.setHint("");
            textInputLayoutMaxScore.setHint("Max score");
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


        cardViewExamDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewExamDateTimeTitle.setText("Exam date and time -");
        textViewExamDateTimeTitle.setTypeface(mTypefaceHeading);
        textViewExamDateTimeTitle.setTextColor(ContextCompat.getColor(textViewExamDateTimeTitle.getContext(),
                ColorProvider.ColorSecondaryText()));
        textInputLayoutExamDate.setCounterEnabled(true);
        textInputLayoutExamDate.setErrorEnabled(true);
        textInputLayoutExamDate.setTypeface(mTypefaceHeading);

        editTextExamDate.setTypeface(mTypefaceSubHeading);
        editTextExamDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExamDate.setHint("");
            editTextExamDate.setHint("From -");
            editTextExamDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExamDate.setHint("");
            textInputLayoutExamDate.setHint("From -");
        }

        editTextExamDate.setOnClickListener(new View.OnClickListener() {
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

                                editTextExamDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                examDate = editTextExamDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutExamFromTime.setCounterEnabled(true);
        textInputLayoutExamFromTime.setErrorEnabled(true);
        textInputLayoutExamFromTime.setCounterMaxLength(100);
        textInputLayoutExamFromTime.setTypeface(mTypefaceHeading);

        editTextExamFromTime.setTypeface(mTypefaceSubHeading);
        editTextExamFromTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExamFromTime.setHint("");
            editTextExamFromTime.setHint("From time");
            editTextExamFromTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExamFromTime.setHint("");
            textInputLayoutExamFromTime.setHint("From time");
        }

        editTextExamFromTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextExamFromTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextExamFromTime.setText(hourOfDay + ":" + minute + "");
                                }
                                examFromTime = editTextExamFromTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutExamTillTime.setCounterEnabled(true);
        textInputLayoutExamTillTime.setErrorEnabled(true);
        textInputLayoutExamTillTime.setCounterMaxLength(100);
        textInputLayoutExamTillTime.setTypeface(mTypefaceHeading);

        editTextExamTillTime.setTypeface(mTypefaceSubHeading);
        editTextExamTillTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExamTillTime.setHint("");
            editTextExamTillTime.setHint("Till time");
            editTextExamTillTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExamTillTime.setHint("");
            textInputLayoutExamTillTime.setHint("Till time");
        }

        editTextExamTillTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextExamTillTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextExamTillTime.setText(hourOfDay + ":" + minute + "");
                                }
                                examTillTime = editTextExamTillTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });

        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectSubject.setText("Select subject");
        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")) {
                    if (divisionSelected || schoolDivId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select subject");
                        intent.putExtra("select", "subject");
                        intent.putExtra("type", "teacher_school_div_subject");
                        intent.putExtra("id", schoolDivId);
                        startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                    } else {
                        setSnackbar("Select division before selecting subject", "alert");
                    }
                } else if (isPartOfMainExam == 1 && mainExamSelected) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select subject");
                    intent.putExtra("select", "subject");
                    intent.putExtra("type", "exam_main");
                    intent.putExtra("id", examMainId);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                } else if (isPartOfMainExam == 1) {
                    setSnackbar("Select main exam before selecting subject", "alert");
                } else if (isPartOfMainExam == 0 && divisionSelected) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select subject");
                    intent.putExtra("select", "subject");
                    intent.putExtra("type", "division");
                    intent.putExtra("id", schoolDivId);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                } else {
                    setSnackbar("Select division before selecting subject", "alert");
                }
            }
        });


        cardViewExamFor.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        checkBoxQuestionPaperIsSet.setText("Question paper is set (Locks question paper generation)");
        checkBoxQuestionPaperIsSet.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxQuestionPaperIsSet.setTypeface(mTypefaceSubHeading);
        checkBoxQuestionPaperIsSet.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    questionPaperIsSet = 1;
                } else {
                    questionPaperIsSet = 0;
                }
            }
        });

        checkBoxHasOutsideQuestions.setText("Use outside question bank for questions (Question paper generation)");
        checkBoxHasOutsideQuestions.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasOutsideQuestions.setTypeface(mTypefaceSubHeading);
        checkBoxHasOutsideQuestions.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasOutSideQuestions = 1;
                } else {
                    hasOutSideQuestions = 0;
                }
            }
        });

        checkBoxIsPublic.setText("Is public (Overall all result overview will shown to guest users)");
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


        if (isPartOfMainExam == 0) {
            AnimationHelper.collapse(linearLayoutMainExamFor);
            checkBoxIsPartOfMainExam.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutMainExamFor);
            checkBoxIsPartOfMainExam.setChecked(true);
        }

        checkBoxIsPartOfMainExam.setText("Is part of main exam");
        checkBoxIsPartOfMainExam.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPartOfMainExam.setTypeface(mTypefaceSubHeading);
        checkBoxIsPartOfMainExam.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                divisionSelected = false;
                mainExamSelected = false;
                if (b) {
                    isPartOfMainExam = 1;
                    textViewExamForTag.setText("Main exam - ");
                } else {
                    isPartOfMainExam = 0;
                    textViewExamForTag.setText("Division - ");
                }
            }
        });


        textViewExamForTag.setTypeface(mTypefaceSubHeading);
        textViewExamForTag.setTextColor(ContextCompat.getColor(textViewExamForTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewExamForTitle.setTypeface(mTypefaceHeading);
        textViewExamForTitle.setTextColor(ContextCompat.getColor(textViewExamForTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectExamFor.setTypeface(mTypefaceHeading);
        buttonSelectExamFor.setBackgroundColor(ContextCompat.getColor(buttonSelectExamFor.getContext(), R.color.ColorButtonSelect));
        buttonSelectExamFor.setTextColor(ContextCompat.getColor(buttonSelectExamFor.getContext(), R.color.ColorWhite));
        buttonSelectExamFor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPartOfMainExam > 0) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select main exam");
                    intent.putExtra("select", "main_exam");
                    intent.putExtra("type", "school");
                    intent.putExtra("id", SCHOOL_ID);
                    startActivityForResult(intent, REQUEST_SELECT_MAIN_EXAM);
                } else {
                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select division");
                        intent.putExtra("select", "division");
                        intent.putExtra("type", "teacher");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                    } else {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select division");
                        intent.putExtra("select", "division");
                        intent.putExtra("type", "school");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                    }
                }
            }
        });


        cardViewQuestionPaperLink.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (hasQuestionPaperLink == 0) {
            AnimationHelper.collapse(linearLayoutQuestionPaperLink);
            checkBoxQuestionPaperLinkUploaded.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutQuestionPaperLink);
            checkBoxQuestionPaperLinkUploaded.setChecked(true);
        }
        checkBoxQuestionPaperLinkUploaded.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxQuestionPaperLinkUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxQuestionPaperLinkUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutQuestionPaperLink);
                    hasQuestionPaperLink = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutQuestionPaperLink);
                    hasQuestionPaperLink = 0;
                }
            }
        });
        textViewQuestionPaperLink.setText("Question paper link - ");
        textViewQuestionPaperLink.setTypeface(mTypefaceSubHeading);
        textViewQuestionPaperLink.setTextColor(ContextCompat.getColor(textViewQuestionPaperLink.getContext(), ColorProvider.ColorSecondaryText()));
        webViewQuestionPaper.getSettings().setJavaScriptEnabled(true);
        webViewQuestionPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        loadQuestionPaperLinkInWebView();
        buttonSelectQuestionPaperLink.setText("Select question paper");
        buttonSelectQuestionPaperLink.setTypeface(mTypefaceHeading);
        buttonSelectQuestionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonSelectQuestionPaperLink.getContext(), R.color.ColorButtonSelect));
        buttonSelectQuestionPaperLink.setTextColor(ContextCompat.getColor(buttonSelectQuestionPaperLink.getContext(), R.color.ColorWhite));
        buttonSelectQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickQuestionPaperLink();
            }
        });


        cardViewSolutionPaperLink.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (hasSolutionPaperLink == 0) {
            AnimationHelper.collapse(linearLayoutSolutionPaperLink);
            checkBoxSolutionPaperLinkUploaded.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutSolutionPaperLink);
            checkBoxSolutionPaperLinkUploaded.setChecked(true);
        }
        checkBoxSolutionPaperLinkUploaded.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSolutionPaperLinkUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxSolutionPaperLinkUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutSolutionPaperLink);
                    hasSolutionPaperLink = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutSolutionPaperLink);
                    hasSolutionPaperLink = 0;
                }
            }
        });
        textViewSolutionPaperLink.setText("Solution paper link - ");
        textViewSolutionPaperLink.setTypeface(mTypefaceSubHeading);
        textViewSolutionPaperLink.setTextColor(ContextCompat.getColor(textViewSolutionPaperLink.getContext(), ColorProvider.ColorSecondaryText()));
        webViewSolutionPaper.getSettings().setJavaScriptEnabled(true);
        webViewSolutionPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        loadSolutionPaperLinkInWebView();
        buttonSelectSolutionPaperLink.setText("Select solution paper");
        buttonSelectSolutionPaperLink.setTypeface(mTypefaceHeading);
        buttonSelectSolutionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonSelectSolutionPaperLink.getContext(), R.color.ColorButtonSelect));
        buttonSelectSolutionPaperLink.setTextColor(ContextCompat.getColor(buttonSelectSolutionPaperLink.getContext(), R.color.ColorWhite));
        buttonSelectSolutionPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickSolutionPaperLink();
            }
        });


        fabExamCoach.setImageResource(R.drawable.ic_list_white_24dp);
        fabExamCoach.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.TeacherColorPrimary)));
        fabExamCoach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int canEdit = 0;
                if (isCreator > 0) {
                    canEdit = 1;
                } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                    canEdit = 1;
                }

                Intent intent = new Intent(view.getContext(), ExamCoachExamListOfNotificationsActivity.class);
                intent.putExtra("activity_title", "Exam coach notifications");
                intent.putExtra("exam_selected", true);
                intent.putExtra("exam_id", examId);
                intent.putExtra("exam_has_image", examHasImage);
                intent.putExtra("exam_abb", examAbb);
                intent.putExtra("exam_name", examTitle);
                intent.putExtra("exam_image_link", examImageLink);
                intent.putExtra("exam_description", examDescription);
                intent.putExtra("can_edit", canEdit);
                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                startActivity(intent);
            }
        });


        fabQuestionPaperGenerate.setImageResource(R.drawable.ic_settings_backup_restore_white_24dp);
        fabQuestionPaperGenerate.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.TeacherColorPrimary)));
        fabQuestionPaperGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int canEdit = 0;
                if (isCreator > 0) {
                    canEdit = 1;
                } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                    canEdit = 1;
                }

                if(canEdit > 0){
                    Intent intent = new Intent(view.getContext(), QuestionPaperGenerateActivity.class);
                    intent.putExtra("is_practice_exam", 0);
                    intent.putExtra("select_id", examId);
                    intent.putExtra("question_paper_is_set", questionPaperIsSet);
                    intent.putExtra("has_out_side_questions", hasOutSideQuestions);
                    intent.putExtra("exam_name", examTitle);
                    intent.putExtra("can_edit", canEdit);
                    overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }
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
                builder.setTitle("Exam notification");
                builder.setMessage("Notification will be sent to all students and parents/guardians informing them about the exam once you do this." +
                        "\n\nDo you want to notify ?");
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
                                progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Exam notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + EXAMS_NOTIFY_EXAM;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EXAMS_NOTIFY_EXAM " + response);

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
                                                    if (result) {
                                                        setSnackbar("Notifications sent !", "confirm");
                                                        progressDialog.dismiss();
                                                    } else {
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

                                            params.put("exam_id", String.valueOf(examId));
                                            Log.d(TAG, "exam_id " + String.valueOf(examId));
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

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                } else {
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EXAMS_NOTIFY_EXAM " + response);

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
                                                    if (result) {
                                                        setSnackbar("Notifications sent !", "confirm");
                                                        progressDialog.dismiss();
                                                    } else {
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

                                            params.put("exam_id", String.valueOf(examId));
                                            Log.d(TAG, "exam_id " + String.valueOf(examId));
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

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                }
                            }
                        });
                builder.show();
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


        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    passingScore = Integer.parseInt(editTextPassingScore.getText().toString());
                    maxScore = Integer.parseInt(editTextMaxScore.getText().toString());
                    final String usersSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Exam title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exam title cannot be blank ", "alert");
                    } else if (editTextAbb.getText().length() > 3) {
                        setSnackbar("Exam abbreviation cannot be more than 3 characters", "alert");
                    } else if (editTextAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exam abbreviation cannot be blank ", "alert");
                    } else if (editTextDescription.getText().length() > 500) {
                        setSnackbar("Exam description cannot be more than 500 characters", "alert");
                    } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exam description cannot be blank", "alert");
                    } else if (editTextPassingScore.getText().length() > 3) {
                        setSnackbar("Passing score has to be less than 3 characters", "alert");
                    } else if (editTextPassingScore.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Passing score cannot be blank ", "alert");
                    } else if (editTextMaxScore.getText().length() > 3) {
                        setSnackbar("Max score cannot be more than 3 characters", "alert");
                    } else if (editTextMaxScore.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Max score cannot be blank ", "alert");
                    } else if (editTextExamDate.getText().length() > 20) {
                        setSnackbar("Exam date cannot be more than 20 characters", "alert");
                    } else if (editTextExamDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exam date cannot be blank", "alert");
                    } else if (editTextExamFromTime.getText().length() > 20) {
                        setSnackbar("Exam from time cannot be more than 20 characters", "alert");
                    } else if (editTextExamFromTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exam from time cannot be blank", "alert");
                    } else if (editTextExamTillTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exam till time cannot be blank", "alert");
                    } else if (editTextExamTillTime.getText().length() > 20) {
                        setSnackbar("Exam till time cannot be more than 20 characters", "alert");
                    } else if (checkBoxHasImage.isChecked() && examImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select an image for the exam", "alert");
                    } else if (isPartOfMainExam > 0 && examMainId == 0) {
                        setSnackbar("Please select a main exam", "alert");
                    } else if (isPartOfMainExam > 0 && !mainExamSelected) {
                        setSnackbar("Please select a main exam", "alert");
                    } else if (isPartOfMainExam == 0 && schoolDivId == 0) {
                        setSnackbar("Please select a division", "alert");
                    } else if (isPartOfMainExam == 0 && !divisionSelected) {
                        setSnackbar("Please select a division", "alert");
                    } else if (subjectId == 0) {
                        setSnackbar("Please select a subject ", "alert");
                    } else if (!subjectSelected) {
                        setSnackbar("Please select a subject ", "alert");
                    } else if (checkBoxIsPartOfMainExam.isChecked() && (examMainId == 0 || !mainExamSelected)) {
                        setSnackbar("Please select a main exam", "alert");
                    } else if (checkBoxQuestionPaperLinkUploaded.isChecked() && (questionPaperLink.equalsIgnoreCase("") || !questionPaperLinkSelected)) {
                        setSnackbar("Please upload question paper link", "alert");
                    } else if (checkBoxSolutionPaperLinkUploaded.isChecked() && (solutionPaperLink.equalsIgnoreCase("") || !solutionPaperLinkSelected)) {
                        setSnackbar("Please upload solution paper link", "alert");
                    } else if (!checkBoxIsPartOfMainExam.isChecked() && (schoolDivId == 0 || !divisionSelected)) {
                        setSnackbar("Please select a division for the exam", "alert");
                    } else if (passingScore >= maxScore) {
                        setSnackbar("Passing score cant be more than or equal to max score", "alert");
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
                            progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new exam");
                            } else {
                                progressDialog.setTitle("Updating exam");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                                examType = "teacher";
                            } else {
                                examType = "school";
                            }

                            examTitle = editTextTitle.getText().toString();
                            examAbb = editTextAbb.getText().toString();
                            examDescription = editTextDescription.getText().toString();

                            examDate = editTextExamDate.getText().toString();
                            examFromTime = editTextExamFromTime.getText().toString();
                            examTillTime = editTextExamTillTime.getText().toString();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxQuestionPaperIsSet.isChecked()) {
                                questionPaperIsSet = 1;
                            } else {
                                questionPaperIsSet = 0;
                            }

                            if (checkBoxHasOutsideQuestions.isChecked()) {
                                hasOutSideQuestions = 1;
                            } else {
                                hasOutSideQuestions = 0;
                            }

                            if (checkBoxIsPublic.isChecked()) {
                                isPublic = 1;
                            } else {
                                isPublic = 0;
                            }

                            if (checkBoxIsPartOfMainExam.isChecked()) {
                                isPartOfMainExam = 1;
                            } else {
                                isPartOfMainExam = 0;
                            }

                            if (checkBoxHasImage.isChecked()) {
                                examHasImage = 1;
                            } else {
                                examHasImage = 0;
                            }

                            if (checkBoxAwardAchievements.isChecked()) {
                                awardAchievements = 1;
                            } else {
                                awardAchievements = 0;
                            }

                            firstPoints = Integer.parseInt(editTextFirstPoints.getText().toString());
                            secondPoints = Integer.parseInt(editTextSecondPoints.getText().toString());
                            thirdPoints = Integer.parseInt(editTextThirdPoints.getText().toString());

                            examFromTime = examDate + " " + examFromTime;
                            examTillTime = examDate + " " + examTillTime;

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EXAMS_CREATE_UPDATE_EXAM;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EXAMS_CREATE_UPDATE_EXAM " + response);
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
                                                if (result) {
                                                    setSnackbar("Exam has been created", "info");
                                                    progressDialog.dismiss();
                                                    finishActivity(RESULT_OK);
                                                } else {
                                                    setSnackbar("Unable to create exam. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create exam. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create exam. Please try again", "alert");
                                        progressDialog.dismiss();
                                        error.printStackTrace();
                                        Log.d(TAG, "Error response - user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "Error response - user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "Error response - user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        USER_SUB_ACCOUNT_TYPE = usersSubAccountType;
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
                                        params.put("exam_id", String.valueOf(examId));
                                        params.put("exam_type", examType);
                                        params.put("title", examTitle);
                                        params.put("description", examDescription);
                                        params.put("max_score", String.valueOf(maxScore));
                                        params.put("passing_score", String.valueOf(passingScore));
                                        params.put("exam_start_time", examFromTime);
                                        params.put("exam_end_time", examTillTime);
                                        params.put("question_paper_link", questionPaperLink);
                                        params.put("solution_paper_link", solutionPaperLink);
                                        params.put("question_paper_is_set", String.valueOf(questionPaperIsSet));
                                        params.put("use_outside_questions", String.valueOf(hasOutSideQuestions));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("is_main_exam", String.valueOf(isPartOfMainExam));
                                        params.put("exam_main_id", String.valueOf(examMainId));
                                        params.put("exam_has_image", String.valueOf(examHasImage));
                                        params.put("exam_image_link", examImageLink);
                                        params.put("exam_abb", examAbb);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("award_achievements", String.valueOf(awardAchievements));
                                        params.put("first_points", String.valueOf(firstPoints));
                                        params.put("second_points", String.valueOf(secondPoints));
                                        params.put("third_points", String.valueOf(thirdPoints));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "exam_id " + String.valueOf(examId));
                                        Log.d(TAG, "exam_type " + examType);
                                        Log.d(TAG, "title " + examTitle);
                                        Log.d(TAG, "description " + examDescription);
                                        Log.d(TAG, "max_score " + String.valueOf(maxScore));
                                        Log.d(TAG, "passing_score " + String.valueOf(passingScore));
                                        Log.d(TAG, "exam_start_time " + examFromTime);
                                        Log.d(TAG, "exam_end_time " + examTillTime);
                                        Log.d(TAG, "question_paper_link " + questionPaperLink);
                                        Log.d(TAG, "solution_paper_link " + solutionPaperLink);
                                        Log.d(TAG, "question_paper_is_set " + String.valueOf(questionPaperIsSet));
                                        Log.d(TAG, "use_outside_questions " + String.valueOf(hasOutSideQuestions));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "is_main_exam " + String.valueOf(isPartOfMainExam));
                                        Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
                                        Log.d(TAG, "exam_has_image " + String.valueOf(examHasImage));
                                        Log.d(TAG, "exam_image_link " + examImageLink);
                                        Log.d(TAG, "exam_abb " + examAbb);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
                                        Log.d(TAG, "Response EXAMS_CREATE_UPDATE_EXAM " + response);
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
                                                if (result) {
                                                    setSnackbar("Exam has been created", "info");
                                                    progressDialog.dismiss();
                                                    finishActivity(RESULT_OK);
                                                } else {
                                                    setSnackbar("Unable to create exam. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create exam. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create exam. Please try again", "alert");
                                        progressDialog.dismiss();
                                        error.printStackTrace();
                                        Log.d(TAG, "Error response - user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "Error response - user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "Error response - user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        USER_SUB_ACCOUNT_TYPE = usersSubAccountType;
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
                                        params.put("exam_id", String.valueOf(examId));
                                        params.put("exam_type", examType);
                                        params.put("title", examTitle);
                                        params.put("description", examDescription);
                                        params.put("max_score", String.valueOf(maxScore));
                                        params.put("passing_score", String.valueOf(passingScore));
                                        params.put("exam_start_time", examFromTime);
                                        params.put("exam_end_time", examTillTime);
                                        params.put("question_paper_link", questionPaperLink);
                                        params.put("solution_paper_link", solutionPaperLink);
                                        params.put("question_paper_is_set", String.valueOf(questionPaperIsSet));
                                        params.put("use_outside_questions", String.valueOf(hasOutSideQuestions));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("is_main_exam", String.valueOf(isPartOfMainExam));
                                        params.put("exam_main_id", String.valueOf(examMainId));
                                        params.put("exam_has_image", String.valueOf(examHasImage));
                                        params.put("exam_image_link", examImageLink);
                                        params.put("exam_abb", examAbb);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("award_achievements", String.valueOf(awardAchievements));
                                        params.put("first_points", String.valueOf(firstPoints));
                                        params.put("second_points", String.valueOf(secondPoints));
                                        params.put("third_points", String.valueOf(thirdPoints));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "exam_id " + String.valueOf(examId));
                                        Log.d(TAG, "exam_type " + examType);
                                        Log.d(TAG, "title " + examTitle);
                                        Log.d(TAG, "description " + examDescription);
                                        Log.d(TAG, "max_score " + String.valueOf(maxScore));
                                        Log.d(TAG, "passing_score " + String.valueOf(passingScore));
                                        Log.d(TAG, "exam_start_time " + examFromTime);
                                        Log.d(TAG, "exam_end_time " + examTillTime);
                                        Log.d(TAG, "question_paper_link " + questionPaperLink);
                                        Log.d(TAG, "solution_paper_link " + solutionPaperLink);
                                        Log.d(TAG, "question_paper_is_set " + String.valueOf(questionPaperIsSet));
                                        Log.d(TAG, "use_outside_questions " + String.valueOf(hasOutSideQuestions));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "is_main_exam " + String.valueOf(isPartOfMainExam));
                                        Log.d(TAG, "exam_main_id " + String.valueOf(examMainId));
                                        Log.d(TAG, "exam_has_image " + String.valueOf(examHasImage));
                                        Log.d(TAG, "exam_image_link " + examImageLink);
                                        Log.d(TAG, "exam_abb " + examAbb);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
            activityTitle = "Create an exam";
        } else {
            /*Get individual subject*/
            examId = getIntent().getIntExtra("exam_id", 0);
            if (examId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching exam details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EXAMS_GET_INDIVIDUAL_EXAM;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM " + response);
                            performOnResponseMethod(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get exam details. Please try again", "info");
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

                            params.put("exam_id", String.valueOf(examId));
                            Log.d(TAG, "exam_id " + String.valueOf(examId));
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
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                } else {
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM " + response);
                            performOnResponseMethod(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get exam details. Please try again", "info");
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

                            params.put("exam_id", String.valueOf(examId));
                            Log.d(TAG, "exam_id " + String.valueOf(examId));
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
                    fabEdit.hide();
                    fabNotify.hide();
                    fabExamCoach.hide();
                    fabQuestionPaperGenerate.hide();
                } else {
                    // keyboard is closed
                    if (type.equalsIgnoreCase("create")) {
                        fabSend.show();
                        fabEdit.hide();
                        fabNotify.hide();
                        fabExamCoach.hide();
                        fabQuestionPaperGenerate.hide();
                    } else {
                        if(isCreator > 0 ||
                                USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")
                                || USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                            fabEdit.show();
                        }else{
                            fabEdit.hide();
                        }

                        if (canEdit) {
                            fabSend.hide();
                            fabNotify.hide();
                            fabExamCoach.hide();
                            fabQuestionPaperGenerate.hide();
                        } else {
                            fabSend.show();
                            fabExamCoach.show();
                            fabQuestionPaperGenerate.show();
                            if (isCreator > 0) {
                                fabEdit.show();
                                fabNotify.show();
                            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                                fabEdit.show();
                                fabNotify.show();
                            } else {
                                fabEdit.hide();
                                fabNotify.hide();
                            }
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
        IndividualExamModel individualExamModel;

        if (!response.isEmpty()) {
            IndividualExamObjectModel individualExamObjectModel = mGson.fromJson(response, IndividualExamObjectModel.class);
            error = individualExamObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get exam details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualExamModel = individualExamObjectModel.getIndividualExamModel();
                if (individualExamModel != null) {
                    /*Set model variables and call setView*/
                    examId = individualExamModel.getExamId();
                    examType = individualExamModel.getExamType();

                    teacherName = individualExamModel.getTeacherName();
                    teacherUserSubAccountType = individualExamModel.getTeacherUserSubAccountType();
                    teacherHasImage = individualExamModel.getTeacherHasImage();
                    teacherImageLink = individualExamModel.getTeacherImageLink();
                    teacherAbb = individualExamModel.getTeacherAbb();

                    isDeleted = individualExamModel.getIsDeleted();
                    examConducted = individualExamModel.getExamConducted();

                    examResultsUploaded = individualExamModel.getExamResultsUploaded();
                    notificationSent = individualExamModel.getNotificationSent();
                    oneDayNotificationSent = individualExamModel.getOneDayNotificationSent();

                    examDate = individualExamModel.getExamDate();
                    examFromTime = individualExamModel.getStartTime();
                    examTillTime = individualExamModel.getEndTime();

                    maxScore = individualExamModel.getMaxMarks();
                    passingScore = individualExamModel.getPassingMarks();

                    questionPaperLinkUploaded = individualExamModel.getQuestionPaperLinkUploaded();
                    questionPaperLink = individualExamModel.getQuestionPaperLink();
                    solutionPaperLinkUploaded = individualExamModel.getSolutionPaperLinkUploaded();
                    solutionPaperLink = individualExamModel.getSolutionPaperLink();

                    subjectId = individualExamModel.getSubjectId();
                    subjectTitle = individualExamModel.getSubjectTitle();
                    subjectAbb = individualExamModel.getSubjectAbb();
                    subjectHasImage = individualExamModel.getSubjectHasImage();
                    subjectImageLink = individualExamModel.getSubjectImageLink();

                    questionPaperIsSet = individualExamModel.getQuestionPaperIsSet();
                    isPublic = individualExamModel.getIsPublic();
                    isPartOfMainExam = individualExamModel.getIsPartOfMainExam();
                    examMainId = individualExamModel.getExamMainId();
                    examMainTitle = individualExamModel.getExamMainTitle();
                    examMainAbb = individualExamModel.getExamMainAbb();
                    examMainHasImage = individualExamModel.getExamMainHasImage();
                    examMainImageLink = individualExamModel.getExamMainImageLink();

                    schoolDivId = individualExamModel.getSchoolDivId();
                    divisionName = individualExamModel.getDivisionName();
                    divisionAbb = individualExamModel.getDivisionAbb();
                    divisionHasImage = individualExamModel.getDivisionHasImage();
                    divisionImageLink = individualExamModel.getDivisionImageLink();

                    createdByName = individualExamModel.getCreatedByUserName();
                    createdByHasImage = individualExamModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualExamModel.getCreatedByUserImageLink();
                    createdByAbb = individualExamModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualExamModel.getCreatedByUserSubAccountType();
                    createdByDate = individualExamModel.getDateCreated();
                    createdByDateTag = individualExamModel.getDateModified();

                    isCreator = individualExamModel.getIsCreator();

                    examAbb = individualExamModel.getExamAbb();
                    examTitle = individualExamModel.getExamTitle();
                    examDescription = individualExamModel.getDescription();
                    examHasImage = individualExamModel.getExamHasImage();
                    examImageLink = individualExamModel.getExamImageLink();

                    awardAchievements = individualExamModel.getAwardAchievements();
                    firstPoints = individualExamModel.getFirstPoints();
                    secondPoints = individualExamModel.getSecondPoints();
                    thirdPoints = individualExamModel.getThirdPoints();
                    hasOutSideQuestions = individualExamModel.getHasOutSideQuestions();

                    if (subjectId != 0) {
                        subjectSelected = true;
                    } else {
                        subjectSelected = false;
                    }

                    hasQuestionPaperLink = questionPaperLinkUploaded;
                    hasSolutionPaperLink = solutionPaperLinkUploaded;

                    if (questionPaperLinkUploaded > 0) {
                        questionPaperLinkSelected = true;
                    } else {
                        questionPaperLinkSelected = false;
                    }

                    if (solutionPaperLinkUploaded > 0) {
                        solutionPaperLinkSelected = true;
                    } else {
                        solutionPaperLinkSelected = false;
                    }

                    if (isPartOfMainExam > 0) {
                        if (examMainId != 0) {
                            mainExamSelected = true;
                            divisionSelected = false;
                        } else {
                            mainExamSelected = false;
                            divisionSelected = false;
                        }
                    } else {
                        if (schoolDivId != 0) {
                            divisionSelected = true;
                            mainExamSelected = false;
                        } else {
                            divisionSelected = false;
                            mainExamSelected = false;
                        }
                    }

                    canEdit = false;
                    setViews(context);
                    if(progressDialog != null){
                        progressDialog.dismiss();
                    }

                } else {
                    setSnackbar("Unable to get exam details. Please try again", "info");
                    if(progressDialog != null){
                        progressDialog.dismiss();
                    }
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get exam details. Please try again", "info");
            if(progressDialog != null){
                progressDialog.dismiss();
            }
            finish();
        }
    }

    private void loadQuestionPaperLinkInWebView() {
        String url = null;
        try {
            url = URLEncoder.encode(questionPaperLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webViewQuestionPaper.loadUrl(path);
        webViewQuestionPaper.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                    progressDialog.setMessage("Loading...");
                    progressDialog.show();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                try {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }

            @Override
            public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                in.thinktek.aayaa.tools.WebViewSecurityHelper.handleSslError(view != null ? view.getContext() : null, handler);
            }
        });
    }

    private void pickQuestionPaperLink() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("application/pdf");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_resume)),
                    REQUEST_SELECT_QUESTION_PAPER_LINK);
        }
    }

    private void loadSolutionPaperLinkInWebView() {
        String url = null;
        try {
            url = URLEncoder.encode(solutionPaperLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webViewSolutionPaper.loadUrl(path);
        webViewSolutionPaper.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                    progressDialog.setMessage("Loading...");
                    progressDialog.show();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                try {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }

            @Override
            public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                in.thinktek.aayaa.tools.WebViewSecurityHelper.handleSslError(view != null ? view.getContext() : null, handler);
            }
        });
    }

    private void pickSolutionPaperLink() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("application/pdf");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_resume)),
                    REQUEST_SELECT_SOLUTION_PAPER_LINK);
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
                            ActivityCompat.requestPermissions(CreateEditViewExamActivity.this,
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
                    examImageLink = data.getStringExtra("file_path");
                    if (examImageLink != null) {
                        if (examImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(examImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(examImageLink)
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

                case REQUEST_SELECT_QUESTION_PAPER_LINK: {
                    Uri selectedUri = data.getData();
                    long size = 0;
                    if (selectedUri != null) {
                        String filename;
                        Cursor cursor = getContentResolver().query(selectedUri, null, null,
                                null, null);
                        if (cursor == null) { // Source is Dropbox or other similar local file path
                            filename = selectedUri.getPath();
                        } else {
                            cursor.moveToFirst();
                            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                            if (sizeIndex >= 0) { size = cursor.getLong(sizeIndex); }
                            int idx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                            filename = cursor.getString(idx);
                            cursor.close();
                        }

                        String extension = filename.substring(filename.lastIndexOf("."));
                        //String extension = filename.substring(filename.lastIndexOf(".") + 1);

                        Log.d(TAG, "File extension "+extension);
                        Log.d(TAG, "File size "+String.valueOf(size));

                        uploadQuestionPaperToFirebase(data.getData(), this, extension, size);
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while uploading question paper. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SELECT_SOLUTION_PAPER_LINK: {
                    Uri selectedUri = data.getData();
                    long size = 0;
                    if (selectedUri != null) {
                        String filename;
                        Cursor cursor = getContentResolver().query(selectedUri, null, null,
                                null, null);
                        if (cursor == null) { // Source is Dropbox or other similar local file path
                            filename = selectedUri.getPath();
                        } else {
                            cursor.moveToFirst();
                            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                            if (sizeIndex >= 0) { size = cursor.getLong(sizeIndex); }
                            int idx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                            filename = cursor.getString(idx);
                            cursor.close();
                        }

                        String extension = filename.substring(filename.lastIndexOf("."));
                        //String extension = filename.substring(filename.lastIndexOf(".") + 1);

                        Log.d(TAG, "File extension "+extension);
                        Log.d(TAG, "File size "+String.valueOf(size));

                        uploadSolutionPaperToFirebase(data.getData(), this, extension, size);
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while uploading solution paper. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SELECT_MAIN_EXAM: {
                    int currentExamMainId = examMainId;
                    examMainImageLink = data.getStringExtra("select_image_link");
                    examMainHasImage = data.getIntExtra("select_has_image", 0);
                    examMainId = data.getIntExtra("select_id", 0);
                    examMainTitle = data.getStringExtra("select_title");
                    examMainAbb = data.getStringExtra("select_abb");
                    mainExamSelected = true;
                    setSnackbar("Main exam selected", "info");
                    setViews(this);
                    if (currentExamMainId != examMainId) {
                        subjectSelected = false;
                    }
                }
                break;

                case REQUEST_SELECT_DIVISION: {
                    int currentSchoolDivId = schoolDivId;
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id", 0);
                    divisionName = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;
                    setSnackbar("Class selected", "info");
                    setViews(this);
                    if (currentSchoolDivId != schoolDivId) {
                        subjectSelected = false;
                    }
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

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_DIVISION) {
                divisionSelected = false;
                setSnackbar("Failed to select division", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_SUBJECT) {
                subjectSelected = false;
                setSnackbar("Failed to select subject", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_MAIN_EXAM) {
                mainExamSelected = false;
                setSnackbar("Failed to select main exam", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_QUESTION_PAPER_LINK) {
                questionPaperLinkSelected = false;
                setSnackbar("Failed to upload question paper link", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_SOLUTION_PAPER_LINK) {
                solutionPaperLinkSelected = false;
                setSnackbar("Failed to upload solution paper link", "alert");
                setViews(this);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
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
        uCrop.start(CreateEditViewExamActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String examTitleForFileTemp = examTitle;
            String examTitleForFile = examTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("exam");
            String fileName = "record_exam_image_userId_" + String.valueOf(USER_ID) + "_" + examTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewExamActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewExamActivity");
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

    private void uploadSolutionPaperToFirebase(Uri data, final Context context, String extension, final long size) {
        filePathSolutionPaperLink = data;
        Log.d(TAG, "File size is "+String.valueOf(size));
        Log.d(TAG, "File Path "+data.getPath());
        if (FILE_SIZE_LIMIT >= size) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone("IST"));
            String fileName = "aya_solution_paper_link" + "_" + USER_ID + "_" + df.format(new Date()) + extension;
            if (filePathSolutionPaperLink != null) {
                progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                progressDialog.setMessage("Uploading ....");
                if (type.equalsIgnoreCase("create")) {
                    progressDialog.setTitle("Uploading solution paper");
                } else {
                    progressDialog.setTitle("Uploading solution paper");
                }
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final StorageReference riversRef = storageReference.child("solution_paper_link").child("school_id_" + String.valueOf(SCHOOL_ID)).child(fileName);
                riversRef.putFile(filePathSolutionPaperLink)
                        .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                //calculating progress percentage
                                double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                progressDialog.setMessage("Uploading ...." + String.valueOf(Math.round(progress)) + " %");
                            }
                        })
                        .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                // Forward any exceptions
                                if (!task.isSuccessful()) {
                                    throw task.getException();
                                }
                                Log.d(TAG, "uploadFromUri: upload success");
                                // Request the public download URL
                                return riversRef.getDownloadUrl();
                            }
                        })
                        .addOnSuccessListener(new OnSuccessListener<Uri>() {
                            @Override
                            public void onSuccess(@NonNull Uri downloadUri) {
                                General.setFirebaseStorageSize(context,size);
                                //if the upload is successfull
                                //hiding the progress dialog
                                // progressDialog.dismiss();
                                progressDialog.dismiss();
                                // Get the public download URL
                                //Uri downloadUri = taskSnapshot.getMetadata().getDownloadUrl();
                                solutionPaperLink = downloadUri.toString();
                                Log.d(TAG, "File path is " + solutionPaperLink);
                                solutionPaperLinkSelected = true;
                                setSnackbar("Solution paper uploaded succesfuly !", "info");
                                setViews(context);
                                loadSolutionPaperLinkInWebView();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception exception) {
                                //if the upload is not successfull
                                //hiding the progress dialog
                                //progressDialog.dismiss();
                                //and displaying error message
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), exception.getMessage(), Toast.LENGTH_LONG).show();
                                setSnackbar("Opps something went wrong ! Please try again", "alert");
                                solutionPaperLinkSelected = false;
                                setViews(context);
                            }
                        });
            }
        }else {
            setSnackbar("File size limit reached. Please select a file smaller that 100 mb.", "alert");
        }
    }

    private void uploadQuestionPaperToFirebase(Uri data, final Context context, String extension, final long size) {
        filePathQuestionPaperLink = data;
        Log.d(TAG, "File size is "+String.valueOf(size));
        Log.d(TAG, "File Path "+data.getPath());
        if (FILE_SIZE_LIMIT >= size) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone("IST"));
            String fileName = "aya_question_paper_link" + "_" + USER_ID + "_" + df.format(new Date()) + extension;
            if (filePathQuestionPaperLink != null) {
                progressDialog = new ProgressDialog(CreateEditViewExamActivity.this);
                progressDialog.setMessage("Uploading ....");
                if (type.equalsIgnoreCase("create")) {
                    progressDialog.setTitle("Uploading question paper");
                } else {
                    progressDialog.setTitle("Uploading question paper");
                }
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final StorageReference riversRef = storageReference.child("question_paper_link").child("school_id_" + String.valueOf(SCHOOL_ID)).child(fileName);
                riversRef.putFile(filePathQuestionPaperLink)
                        .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                //calculating progress percentage
                                double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                progressDialog.setMessage("Uploading ...." + String.valueOf(Math.round(progress)) + " %");
                            }
                        })
                        .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                // Forward any exceptions
                                if (!task.isSuccessful()) {
                                    throw task.getException();
                                }
                                Log.d(TAG, "uploadFromUri: upload success");
                                // Request the public download URL
                                return riversRef.getDownloadUrl();
                            }
                        })
                        .addOnSuccessListener(new OnSuccessListener<Uri>() {
                            @Override
                            public void onSuccess(@NonNull Uri downloadUri) {
                                General.setFirebaseStorageSize(context,size);
                                //if the upload is successfull
                                //hiding the progress dialog
                                // progressDialog.dismiss();
                                progressDialog.dismiss();
                                // Get the public download URL
                                questionPaperLink = downloadUri.toString();
                                Log.d(TAG, "File path is " + questionPaperLink);
                                questionPaperLinkSelected = true;
                                setSnackbar("Question paper uploaded succesfuly !", "info");
                                setViews(context);
                                loadQuestionPaperLinkInWebView();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception exception) {
                                //if the upload is not successfull
                                //hiding the progress dialog
                                //progressDialog.dismiss();
                                //and displaying error message
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), exception.getMessage(), Toast.LENGTH_LONG).show();
                                setSnackbar("Opps something went wrong ! Please try again", "alert");
                                questionPaperLinkSelected = false;
                                setViews(context);
                            }
                        });
            }
        }else {
            setSnackbar("File size limit reached. Please select a file smaller that 100 mb.", "alert");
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
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     */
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
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewScore.setVisibility(VISIBLE);
            cardViewExamDateTime.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewExamFor.setVisibility(VISIBLE);
            cardViewAwardAchievements.setVisibility(VISIBLE);
            cardViewQuestionPaperLink.setVisibility(VISIBLE);
            cardViewSolutionPaperLink.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();

            checkBoxIsPublic.setVisibility(VISIBLE);

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")) {
                checkBoxIsPartOfMainExam.setVisibility(GONE);
                mainExamSelected = false;
            } else {
                checkBoxIsPartOfMainExam.setVisibility(VISIBLE);
            }
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewScore.setVisibility(VISIBLE);
            cardViewExamDateTime.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewExamFor.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            cardViewAwardAchievements.setVisibility(VISIBLE);

            if (isCreator > 0) {
                cardViewQuestionPaperLink.setVisibility(VISIBLE);
                cardViewSolutionPaperLink.setVisibility(VISIBLE);
                fabEdit.show();
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                cardViewQuestionPaperLink.setVisibility(VISIBLE);
                cardViewSolutionPaperLink.setVisibility(VISIBLE);
                fabEdit.show();
            } else if (examConducted > 0) {
                cardViewQuestionPaperLink.setVisibility(VISIBLE);
                cardViewSolutionPaperLink.setVisibility(VISIBLE);
                fabEdit.hide();
            } else {
                cardViewQuestionPaperLink.setVisibility(GONE);
                cardViewSolutionPaperLink.setVisibility(GONE);
                fabEdit.hide();
            }

            if(isCreator > 0 ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")
                    || USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                activityTitle = "Edit - Exam - "+examTitle;
            }else{
                activityTitle = "Exam - "+examTitle;
            }
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxIsPublic.setEnabled(true);
            if (examConducted > 0) {
                checkBoxIsPartOfMainExam.setEnabled(false);
                checkBoxAwardAchievements.setEnabled(false);
                checkBoxQuestionPaperIsSet.setEnabled(false);
                checkBoxHasOutsideQuestions.setEnabled(false);
            } else {
                checkBoxIsPartOfMainExam.setEnabled(true);
                checkBoxAwardAchievements.setEnabled(true);
                checkBoxQuestionPaperIsSet.setEnabled(true);
                if (type.equalsIgnoreCase("create")) {
                    checkBoxHasOutsideQuestions.setEnabled(true);
                }else{
                    checkBoxHasOutsideQuestions.setEnabled(false);
                }
            }

            checkBoxQuestionPaperLinkUploaded.setEnabled(true);
            checkBoxSolutionPaperLinkUploaded.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            if (examConducted > 0) {
                textInputLayoutPassingScore.setEnabled(false);
                textInputLayoutMaxScore.setEnabled(false);
                textInputLayoutExamDate.setEnabled(false);
                textInputLayoutExamFromTime.setEnabled(false);
                textInputLayoutExamTillTime.setEnabled(false);
                textInputLayoutFirstPoints.setEnabled(false);
                textInputLayoutSecondPoints.setEnabled(false);
                textInputLayoutThirdPoints.setEnabled(false);
            } else {
                textInputLayoutPassingScore.setEnabled(true);
                textInputLayoutMaxScore.setEnabled(true);
                textInputLayoutExamDate.setEnabled(true);
                textInputLayoutExamFromTime.setEnabled(true);
                textInputLayoutExamTillTime.setEnabled(true);
                textInputLayoutFirstPoints.setEnabled(true);
                textInputLayoutSecondPoints.setEnabled(true);
                textInputLayoutThirdPoints.setEnabled(true);
            }

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);
            if (examConducted > 0) {
                editTextPassingScore.setEnabled(false);
                editTextMaxScore.setEnabled(false);
                editTextExamDate.setEnabled(false);
                editTextExamFromTime.setEnabled(false);
                editTextExamTillTime.setEnabled(false);

                editTextFirstPoints.setEnabled(false);
                editTextSecondPoints.setEnabled(false);
                editTextThirdPoints.setEnabled(false);
            } else {
                editTextPassingScore.setEnabled(true);
                editTextMaxScore.setEnabled(true);
                editTextExamDate.setEnabled(true);
                editTextExamFromTime.setEnabled(true);
                editTextExamTillTime.setEnabled(true);

                editTextFirstPoints.setEnabled(true);
                editTextSecondPoints.setEnabled(true);
                editTextThirdPoints.setEnabled(true);
            }

            if (examConducted > 0) {
                AnimationHelper.collapse(buttonSelectSubject);
                buttonSelectSubject.setEnabled(false);
                AnimationHelper.collapse(buttonSelectExamFor);
                buttonSelectExamFor.setEnabled(false);
            } else {
                AnimationHelper.expand(buttonSelectSubject);
                buttonSelectSubject.setEnabled(true);
                AnimationHelper.expand(buttonSelectExamFor);
                buttonSelectExamFor.setEnabled(true);
            }


            AnimationHelper.expand(buttonSelectQuestionPaperLink);
            buttonSelectQuestionPaperLink.setEnabled(true);
            AnimationHelper.expand(buttonSelectSolutionPaperLink);
            buttonSelectSolutionPaperLink.setEnabled(true);

            imageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxIsPublic.setEnabled(false);
            checkBoxIsPartOfMainExam.setEnabled(false);
            checkBoxAwardAchievements.setEnabled(false);
            checkBoxQuestionPaperIsSet.setEnabled(false);
            checkBoxHasOutsideQuestions.setEnabled(false);

            checkBoxQuestionPaperLinkUploaded.setEnabled(false);
            checkBoxSolutionPaperLinkUploaded.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutPassingScore.setEnabled(false);
            textInputLayoutMaxScore.setEnabled(false);
            textInputLayoutExamDate.setEnabled(false);
            textInputLayoutExamFromTime.setEnabled(false);
            textInputLayoutExamTillTime.setEnabled(false);
            textInputLayoutFirstPoints.setEnabled(false);
            textInputLayoutSecondPoints.setEnabled(false);
            textInputLayoutThirdPoints.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextPassingScore.setEnabled(false);
            editTextMaxScore.setEnabled(false);
            editTextExamDate.setEnabled(false);
            editTextExamFromTime.setEnabled(false);
            editTextExamTillTime.setEnabled(false);
            editTextFirstPoints.setEnabled(false);
            editTextSecondPoints.setEnabled(false);
            editTextThirdPoints.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSubject);
            buttonSelectSubject.setEnabled(false);
            AnimationHelper.collapse(buttonSelectExamFor);
            buttonSelectExamFor.setEnabled(false);

            AnimationHelper.collapse(buttonSelectQuestionPaperLink);
            buttonSelectQuestionPaperLink.setEnabled(false);
            AnimationHelper.collapse(buttonSelectSolutionPaperLink);
            buttonSelectSolutionPaperLink.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if(questionPaperIsSet > 0){
            fabQuestionPaperGenerate.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    R.color.ColorGreen)));
        }else{
            fabQuestionPaperGenerate.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                    R.color.ColorRed)));
        }

        textViewActivityTitle.setText(activityTitle);
        if (activityTitle.length() > 30) {
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setText(activityTitle);

        if (!examTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(examTitle);
        }

        if (!examAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(examAbb);
        }

        if (!examDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(examDescription);
        }

        if (type.equalsIgnoreCase("create")) {
            /*Do nothing*/
        } else {
            if (editTextPassingScore.getText().toString().isEmpty() ||
                    Integer.parseInt(editTextPassingScore.getText().toString()) == 0) {
                editTextPassingScore.setText(String.valueOf(passingScore));
            }

            if (editTextMaxScore.getText().toString().isEmpty() ||
                    Integer.parseInt(editTextMaxScore.getText().toString()) == 0) {
                editTextMaxScore.setText(String.valueOf(maxScore));
            }
        }


        if (!examDate.equalsIgnoreCase("")) {
            editTextExamDate.setText(examDate);
        }

        if (!examFromTime.equalsIgnoreCase("")) {
            editTextExamFromTime.setText(examFromTime);
        }

        if (!examTillTime.equalsIgnoreCase("")) {
            editTextExamTillTime.setText(examTillTime);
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

        if (awardAchievements > 0) {
            AnimationHelper.expand(linearLayoutAwardAchievements);
            checkBoxAwardAchievements.setChecked(true);
        } else {
            AnimationHelper.collapse(linearLayoutAwardAchievements);
            checkBoxAwardAchievements.setChecked(false);
        }

        if (examHasImage > 0) {
            checkBoxHasImage.setChecked(true);
        } else {
            checkBoxHasImage.setChecked(false);
        }

        if (questionPaperIsSet > 0) {
            checkBoxQuestionPaperIsSet.setChecked(true);
        } else {
            checkBoxQuestionPaperIsSet.setChecked(false);
        }

        if (hasOutSideQuestions > 0) {
            checkBoxHasOutsideQuestions.setChecked(true);
        } else {
            checkBoxHasOutsideQuestions.setChecked(false);
        }

        if (isPublic > 0) {
            checkBoxIsPublic.setChecked(true);
        } else {
            checkBoxIsPublic.setChecked(false);
        }

        if (isPartOfMainExam > 0) {
            checkBoxIsPartOfMainExam.setChecked(true);
        } else {
            checkBoxIsPartOfMainExam.setChecked(false);
        }

        if (hasQuestionPaperLink > 0) {
            checkBoxQuestionPaperLinkUploaded.setChecked(true);
        } else {
            checkBoxQuestionPaperLinkUploaded.setChecked(false);
        }

        if (hasSolutionPaperLink > 0) {
            checkBoxSolutionPaperLinkUploaded.setChecked(true);
        } else {
            checkBoxSolutionPaperLinkUploaded.setChecked(false);
        }

        if (isDeleted > 0) {
            checkBoxDelete.setChecked(true);
        } else {
            checkBoxDelete.setChecked(false);
        }

        if (subjectSelected) {
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        } else {
            AnimationHelper.collapse(linearLayoutMainSubject);
        }

        if (isPartOfMainExam > 0) {
            if (mainExamSelected) {
                AnimationHelper.expand(linearLayoutMainExamFor);
                buttonSelectExamFor.setText("Change main exam");
            } else {
                AnimationHelper.collapse(linearLayoutMainExamFor);
            }
        } else if (divisionSelected) {
            AnimationHelper.expand(linearLayoutMainExamFor);
            buttonSelectExamFor.setText("Change division");
        } else {
            AnimationHelper.collapse(linearLayoutMainExamFor);
        }

        if (questionPaperLinkSelected) {
            AnimationHelper.expand(squareLayoutQuestionPaper);
            buttonSelectQuestionPaperLink.setText("Change question paper link");
        } else {
            AnimationHelper.collapse(squareLayoutQuestionPaper);
        }

        if (solutionPaperLinkSelected) {
            AnimationHelper.expand(squareLayoutSolutionPaper);
            buttonSelectSolutionPaperLink.setText("Change solution paper link");
        } else {
            AnimationHelper.collapse(squareLayoutSolutionPaper);
        }

        /*Circle Image Code*/
        if (examHasImage > 0) {
            if (examImageLink != null) {
                if (examImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(examImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(examImageLink)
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

        if (isPartOfMainExam > 0) {
            if (mainExamSelected) {
                if (examMainHasImage > 0) {
                    relativeLayoutOuterCircleImageViewExamFor.setVisibility(View.VISIBLE);
                    circleImageViewPicExamFor.setVisibility(View.VISIBLE);

                    relativeLayoutInnerTextViewExamFor.setVisibility(View.GONE);
                    textViewAbbExamFor.setVisibility(View.GONE);

                    if (examMainImageLink != null) {
                        if (examMainImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(examMainImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageViewPicExamFor);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(examMainImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewPicExamFor);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(circleImageViewPicExamFor.getContext()).clear(
                                circleImageViewPicExamFor.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewPicExamFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    circleImageViewPicExamFor.setBorderColor(ContextCompat.getColor(this,
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    circleImageViewPicExamFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                } else {
                    relativeLayoutOuterCircleImageViewExamFor.setVisibility(View.GONE);
                    circleImageViewPicExamFor.setVisibility(View.GONE);

                    relativeLayoutInnerTextViewExamFor.setVisibility(View.VISIBLE);
                    textViewAbbExamFor.setVisibility(View.VISIBLE);

                    textViewAbbExamFor.setText(examMainAbb);
                    textViewAbbExamFor.setTypeface(mTypefaceHeading);
                    textViewAbbExamFor.setTextColor(ContextCompat.getColor(textViewAbbExamFor.getContext(), R.color.ColorWhite));
                    relativeLayoutInnerTextViewExamFor.setBackground(ContextCompat.getDrawable(
                            relativeLayoutInnerTextViewExamFor.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    textViewAbbExamFor.setBackground(ContextCompat.getDrawable(textViewAbbExamFor.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                textViewExamForTitle.setText(examMainTitle);
                textViewExamForTitle.setTypeface(mTypefaceHeading);
                textViewExamForTitle.setTextColor(ContextCompat.getColor(textViewExamForTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        } else {
            if (divisionSelected) {
                if (divisionHasImage > 0) {
                    relativeLayoutOuterCircleImageViewExamFor.setVisibility(View.VISIBLE);
                    circleImageViewPicExamFor.setVisibility(View.VISIBLE);

                    relativeLayoutInnerTextViewExamFor.setVisibility(View.GONE);
                    textViewAbbExamFor.setVisibility(View.GONE);

                    if (divisionImageLink != null) {
                        if (divisionImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(divisionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageViewPicExamFor);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(divisionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewPicExamFor);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(circleImageViewPicExamFor.getContext()).clear(
                                circleImageViewPicExamFor.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewPicExamFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    circleImageViewPicExamFor.setBorderColor(ContextCompat.getColor(this,
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    circleImageViewPicExamFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                } else {
                    relativeLayoutOuterCircleImageViewExamFor.setVisibility(View.GONE);
                    circleImageViewPicExamFor.setVisibility(View.GONE);

                    relativeLayoutInnerTextViewExamFor.setVisibility(View.VISIBLE);
                    textViewAbbExamFor.setVisibility(View.VISIBLE);

                    textViewAbbExamFor.setText(divisionAbb);
                    textViewAbbExamFor.setTypeface(mTypefaceHeading);
                    textViewAbbExamFor.setTextColor(ContextCompat.getColor(textViewAbbExamFor.getContext(), R.color.ColorWhite));
                    relativeLayoutInnerTextViewExamFor.setBackground(ContextCompat.getDrawable(
                            relativeLayoutInnerTextViewExamFor.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    textViewAbbExamFor.setBackground(ContextCompat.getDrawable(textViewAbbExamFor.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                textViewExamForTitle.setText(divisionName);
                textViewExamForTitle.setTypeface(mTypefaceHeading);
                textViewExamForTitle.setTextColor(ContextCompat.getColor(textViewExamForTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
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
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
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
                circleImageViewPicSubject.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewSubject.setVisibility(View.GONE);
                circleImageViewPicSubject.setVisibility(View.GONE);

                relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                textViewAbbSubject.setVisibility(View.VISIBLE);

                textViewAbbSubject.setText(subjectAbb);
                textViewAbbSubject.setTypeface(mTypefaceHeading);
                textViewAbbSubject.setTextColor(ContextCompat.getColor(textViewAbbSubject.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewSubject.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbSubject.setBackground(ContextCompat.getDrawable(textViewAbbSubject.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewSubjectTitle.setText(subjectTitle);
            textViewSubjectTitle.setTypeface(mTypefaceHeading);
            textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(
                    relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),
                ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(createdByDate);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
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
