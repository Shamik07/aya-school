package in.thinktek.aayaa.ui.activity.createEditView.examSection.result;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FILE_SIZE_LIMIT;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_EDIT_EXAM_RESULT;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_GET_INDIVIDUAL_EXAM_RESULT;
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
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Resources;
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
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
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
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.txusballesteros.widgets.AnimationMode;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamResultModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamResultObjectModel;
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
import in.thinktek.aayaa.ui.activity.WebActivity;

public class CreateEditViewExamResultStudentActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewExamResultStudentActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private ScrollView scrollView;
    private boolean changesMade = false, canMakeChanges = false;
    private String activityTitle;
    private ProgressDialog progressDialog;
    int examId = 0, examResultId = 0, canEdit = 0, teacherHasCommented = 0,
            studentHasImage = 0, resultIsFinal = 0,
            teacherHasImage = 0;
    String studentRollNumber = "", studentImageLink = "", studentUserSubAccountType = "",
            studentAbb = "", studentFirstName = "", studentLastName = "",
            studentRank = "", teacherName = "", teacherImageLink = "", teacherAbb = "",
            teacherCommentTitle = "", teacherCommentDescription = "",
            studentEvaluationInWords = "", studentAnswerPaperLink = "",
            solutionPaperLink = "", questionPaperLink = "", examTitle = "", subjectTitle = "";
    int studentMarks = 0, passingMarks = 0, highestMarks = 0, lowestMarks = 0,
            averageMarks = 0, expectedMarks = 0, maxMarks = 0, answerPaperLinkUploaded = 0,
            solutionPaperLinkUploaded = 0, questionPaperLinkUploaded = 0;

    private static final int REQUEST_SELECT_ANSWER_PAPER_LINK = 1;
    private static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 555;

    private CardView cardViewResult;
    private TextView textViewStudentName, textViewStudentRank;
    private TextInputLayout textInputLayoutMarks;
    private EditText editTextMarks;

    private RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
    private CircleImageView circleImageViewLevel2Pic;
    private RelativeLayout relativeLayoutOuterTextViewLevel2Abb,
            relativeLayoutInnerTextViewLevel2Abb;
    private TextView textViewLevel2Abb;

    private RelativeLayout relativeLayoutLevel1And3Main;
    private TextView textViewLevel1Abb;

    private TextView textViewPassingMarks;
    private TextView textViewMaximumMarks;

    private TextView textViewResultIsFinal;

    private TextView textViewPaperLinkAttached;
    private TextView textViewTeacherHasCommented;

    private LinearLayout linearLayoutResultUploaded;
    private RelativeLayout relativeLayoutResultCharts;
    private TextView textViewResult;
    private FrameLayout frameLayoutResultCharts;

    private FitChart chartLowest;
    private FitChart chartExpected;
    private FitChart chartStudent;
    private FitChart chartAverage;
    private FitChart chartPassing;
    private FitChart chartHighest;

    private TextView textViewChartHighest;
    private TextView textViewChartAverage;
    private TextView textViewChartStudent;
    private TextView textViewChartPassing;
    private TextView textViewChartExpected;
    private TextView textViewChartLowest;
    private TextView textViewChartFooter;

    LinearLayout linearLayoutLegendHead;

    CardView cardViewLegendLeft;
    LinearLayout linearLayoutLegendLeft;
    LinearLayout linearLayoutLegendUser;
    View viewLegendUser;
    TextView textViewLegendUser;
    LinearLayout linearLayoutLegendAverage;
    View viewLegendAverage;
    TextView textViewLegendAverage;
    View viewLegendPassing;
    TextView textViewLegendPassing;
    LinearLayout linearLayoutLegendPassing;

    CardView cardViewLegendRight;
    LinearLayout linearLayoutLegendRight;
    LinearLayout linearLayoutLegendHighest;
    View viewLegendHighest;
    TextView textViewLegendHighest;
    LinearLayout linearLayoutLegendLowest;
    View viewLegendLowest;
    TextView textViewLegendLowest;
    View viewLegendExpected;
    TextView textViewLegendExpected;
    LinearLayout linearLayoutLegendExpected;

    private CardView cardViewDetails;
    private TextView textViewTeacherCommentTag;
    private LinearLayout linearLayoutTeacherComment;
    private RelativeLayout relativeLayoutCircleMain;
    private RelativeLayout relativeLayoutCircleSubMain;
    private RelativeLayout relativeLayoutCircleImageViewPic;
    private CircleImageView circleImageViewPic;
    private RelativeLayout relativeLayoutTextViewAbb;
    private RelativeLayout relativeLayoutInnerTextViewAbb;
    private TextView textViewAbb;
    private TextView textViewTeacherName;
    private TextView textViewTeacherDescription;
    private TextInputLayout textInputLayoutCommentTitle;
    private EditText editTextCommentTitle;
    private TextInputLayout textInputLayoutCommentDescription;
    private EditText editTextCommentDescription;

    private CardView cardViewStudentAnswerPaperLink;
    private CheckBox checkBoxStudentAnswerPaperLinkUploaded;
    private LinearLayout linearLayoutStudentAnswerPaperLink;
    private TextView textViewStudentAnswerPaperLink;
    private SquareLayout squareLayoutStudentAnswerPaper;
    private WebView webViewStudentAnswerPaper;
    private LinearLayout linearLayoutAnswerPaperButtons;
    private Button buttonSelectStudentAnswerPaperLink;
    private Button buttonViewStudentAnswerPaperLink;

    private CardView cardViewQuestionPaperLink;
    private LinearLayout linearLayoutQuestionPaperLink;
    private TextView textViewQuestionPaperLink;
    private SquareLayout squareLayoutQuestionPaper;
    private WebView webViewQuestionPaper;
    private Button buttonViewQuestionPaperLink;

    private CardView cardViewSolutionPaperLink;
    private LinearLayout linearLayoutSolutionPaperLink;
    private TextView textViewSolutionPaperLink;
    private SquareLayout squareLayoutSolutionPaper;
    private WebView webViewSolutionPaper;
    private Button buttonViewSolutionPaperLink;

    private AlertDialog mAlertDialog;
    private Uri filePathStudentAnswerPaperLink;
    private StorageReference storageReference;

    private IndividualExamResultObjectModel individualExamResultObjectModel;
    private IndividualExamResultModel individualExamResultModel;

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

        setContentView(R.layout.activity_create_edit_exam_results_student);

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

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewResult = findViewById(R.id.card_view_result);
        textViewStudentName = findViewById(R.id.text_view_student_name);
        textViewStudentRank = findViewById(R.id.text_view_student_rank);
        textInputLayoutMarks = findViewById(R.id.text_input_layout_marks);
        editTextMarks = findViewById(R.id.edit_text_marks);

        relativeLayoutLevel2PicMain = findViewById(R.id.relative_layout_level_2_pic_main);
        relativeLayoutLevel2Pic = findViewById(R.id.relative_layout_level_2_pic);
        circleImageViewLevel2Pic = findViewById(R.id.circle_image_view_level_2_pic);
        relativeLayoutOuterTextViewLevel2Abb = findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
        relativeLayoutInnerTextViewLevel2Abb = findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
        textViewLevel2Abb = findViewById(R.id.text_view_level_2_abb);

        relativeLayoutLevel1And3Main = findViewById(R.id.relative_layout_image_main);
        textViewLevel1Abb = findViewById(R.id.text_view_level_1_abb);

        textViewPassingMarks = findViewById(R.id.text_view_passing_marks);
        textViewMaximumMarks = findViewById(R.id.text_view_maximum_marks);

        textViewResultIsFinal = findViewById(R.id.text_view_result_is_final);

        textViewPaperLinkAttached = findViewById(R.id.text_view_paper_link_attached);
        textViewTeacherHasCommented = findViewById(R.id.text_view_teacher_has_commented);

        linearLayoutResultUploaded = findViewById(R.id.linear_layout_result_uploaded);

        relativeLayoutResultCharts = findViewById(R.id.relative_layout_result_charts);
        textViewResult = findViewById(R.id.text_view_result);
        frameLayoutResultCharts = findViewById(R.id.frame_layout_result_charts);
        chartHighest = findViewById(R.id.chart_first);
        chartAverage = findViewById(R.id.chart_average);
        chartStudent = findViewById(R.id.chart_student);
        chartPassing = findViewById(R.id.chart_passing);
        chartExpected = findViewById(R.id.chart_expected);
        chartLowest = findViewById(R.id.chart_lowest);
        textViewChartHighest = findViewById(R.id.text_view_chart_highest);
        textViewChartAverage = findViewById(R.id.text_view_chart_average);
        textViewChartStudent = findViewById(R.id.text_view_chart_student);
        textViewChartPassing = findViewById(R.id.text_view_chart_passing);
        textViewChartExpected = findViewById(R.id.text_view_chart_expected);
        textViewChartLowest = findViewById(R.id.text_view_chart_lowest);

        textViewChartFooter = findViewById(R.id.text_view_chart_footer);

        linearLayoutLegendHead = findViewById(R.id.linear_layout_legend_head);

        cardViewLegendLeft = findViewById(R.id.card_view_legend_left);
        linearLayoutLegendLeft = findViewById(R.id.linear_layout_legend_left);
        linearLayoutLegendUser = findViewById(R.id.linear_layout_legend_user);
        viewLegendUser = findViewById(R.id.view_legend_user);
        textViewLegendUser = findViewById(R.id.text_view_legend_user);
        linearLayoutLegendAverage = findViewById(R.id.linear_layout_legend_average);
        viewLegendAverage = findViewById(R.id.view_legend_average);
        textViewLegendAverage = findViewById(R.id.text_view_legend_average);
        linearLayoutLegendPassing = findViewById(R.id.linear_layout_legend_passing);
        viewLegendPassing = findViewById(R.id.view_legend_passing);
        textViewLegendPassing = findViewById(R.id.text_view_legend_passing);

        cardViewLegendRight = findViewById(R.id.card_view_legend_right);
        linearLayoutLegendRight = findViewById(R.id.linear_layout_legend_right);
        linearLayoutLegendHighest = findViewById(R.id.linear_layout_legend_highest);
        viewLegendHighest = findViewById(R.id.view_legend_highest);
        textViewLegendHighest = findViewById(R.id.text_view_legend_highest);
        linearLayoutLegendLowest = findViewById(R.id.linear_layout_legend_lowest);
        viewLegendLowest = findViewById(R.id.view_legend_lowest);
        textViewLegendLowest = findViewById(R.id.text_view_legend_lowest);
        linearLayoutLegendExpected = findViewById(R.id.linear_layout_legend_expected);
        viewLegendExpected = findViewById(R.id.view_legend_expected);
        textViewLegendExpected = findViewById(R.id.text_view_legend_expected);

        cardViewDetails = findViewById(R.id.card_view_details);
        textViewTeacherCommentTag = findViewById(R.id.text_view_teacher_comment_tag);
        linearLayoutTeacherComment = findViewById(R.id.linear_layout_teacher_comment);
        relativeLayoutCircleMain = findViewById(R.id.relative_layout_circle_main_teacher);
        relativeLayoutCircleSubMain = findViewById(R.id.relative_layout_circle_sub_main_teacher);
        relativeLayoutCircleImageViewPic = findViewById(R.id.relative_layout_circle_image_view_pic_teacher);
        circleImageViewPic = findViewById(R.id.circle_image_view_pic_teacher);
        relativeLayoutTextViewAbb = findViewById(R.id.relative_layout_text_view_abb_teacher);
        relativeLayoutInnerTextViewAbb = findViewById(R.id.relative_layout_inner_text_view_abb_teacher);
        textViewAbb = findViewById(R.id.text_view_abb_teacher);
        textViewTeacherName = findViewById(R.id.text_view_teacher_name);
        textViewTeacherDescription = findViewById(R.id.text_view_teacher_description);
        textInputLayoutCommentTitle = findViewById(R.id.text_input_layout_comment_title);
        editTextCommentTitle = findViewById(R.id.edit_text_comment_title);
        textInputLayoutCommentDescription = findViewById(R.id.text_input_layout_comment_description);
        editTextCommentDescription = findViewById(R.id.edit_text_comment_description);


        cardViewStudentAnswerPaperLink = findViewById(R.id.card_view_answer_paper_link);
        checkBoxStudentAnswerPaperLinkUploaded = findViewById(R.id.check_box_answer_uploaded);
        linearLayoutStudentAnswerPaperLink = findViewById(R.id.linear_layout_answer_paper_link);
        textViewStudentAnswerPaperLink = findViewById(R.id.text_view_answer_paper_link);
        squareLayoutStudentAnswerPaper = findViewById(R.id.square_layout_answer_paper);
        webViewStudentAnswerPaper = findViewById(R.id.web_view_answer_paper);
        linearLayoutAnswerPaperButtons = findViewById(R.id.linear_layout_answer_paper_buttons);
        buttonSelectStudentAnswerPaperLink = findViewById(R.id.button_select_answer_paper_link);
        buttonViewStudentAnswerPaperLink = findViewById(R.id.button_view_answer_paper_link);


        cardViewSolutionPaperLink = findViewById(R.id.card_view_solution_paper_link);
        linearLayoutSolutionPaperLink = findViewById(R.id.linear_layout_solution_paper_link);
        textViewSolutionPaperLink = findViewById(R.id.text_view_solution_paper_link);
        squareLayoutSolutionPaper = findViewById(R.id.square_layout_solution_paper);
        webViewSolutionPaper = findViewById(R.id.web_view_solution_paper);
        buttonViewSolutionPaperLink = findViewById(R.id.button_view_solution_paper_link);


        cardViewQuestionPaperLink = findViewById(R.id.card_view_question_paper_link);
        linearLayoutQuestionPaperLink = findViewById(R.id.linear_layout_question_paper_link);
        textViewQuestionPaperLink = findViewById(R.id.text_view_question_paper_link);
        squareLayoutQuestionPaper = findViewById(R.id.square_layout_question_paper);
        webViewQuestionPaper = findViewById(R.id.web_view_question_paper);
        buttonViewQuestionPaperLink = findViewById(R.id.button_view_question_paper_link);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);


        textInputLayoutMarks.setCounterEnabled(true);
        textInputLayoutMarks.setErrorEnabled(true);
        textInputLayoutMarks.setCounterMaxLength(3);
        textInputLayoutMarks.setTypeface(mTypefaceHeading);

        editTextMarks.setTypeface(mTypefaceSubHeading);
        editTextMarks.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMarks.setHint("");
            editTextMarks.setHint("Marks obtained");
            editTextMarks.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextMarks.setHint("");
            textInputLayoutMarks.setHint("Marks obtained");
        }
        

        textInputLayoutCommentTitle.setCounterEnabled(true);
        textInputLayoutCommentTitle.setErrorEnabled(true);
        textInputLayoutCommentTitle.setCounterMaxLength(150);
        textInputLayoutCommentTitle.setTypeface(mTypefaceHeading);

        editTextCommentTitle.setTypeface(mTypefaceSubHeading);
        editTextCommentTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCommentTitle.setHint("");
            editTextCommentTitle.setHint("Comment title");
            editTextCommentTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextCommentTitle.setHint("");
            textInputLayoutCommentTitle.setHint("Comment title");
        }

        textInputLayoutCommentDescription.setCounterEnabled(true);
        textInputLayoutCommentDescription.setErrorEnabled(true);
        textInputLayoutCommentDescription.setCounterMaxLength(500);
        textInputLayoutCommentDescription.setTypeface(mTypefaceHeading);

        editTextCommentDescription.setTypeface(mTypefaceSubHeading);
        editTextCommentDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCommentDescription.setHint("");
            editTextCommentDescription.setHint("Comment description");
            editTextCommentDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextCommentDescription.setHint("");
            textInputLayoutCommentDescription.setHint("Comment description");
        }


        /*Manage intents here*/
        canEdit = getIntent().getIntExtra("can_edit", 0);
        if (canEdit > 0) {
            changesMade = true;
            canMakeChanges = true;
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
            upArrow.setColorFilter(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));


        cardViewResult.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
        textViewStudentRank.setTypeface(AppConstants.mTypefaceHeading);

        textViewResultIsFinal.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewResultIsFinal.setTextColor(ContextCompat.getColor(textViewResultIsFinal.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewResult.setTypeface(AppConstants.mTypefaceHeading);

        textViewPassingMarks.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewPassingMarks.setTextColor(ContextCompat.getColor(textViewPassingMarks.getContext(),
                ColorProvider.ColorSecondaryText()));


        textViewMaximumMarks.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewMaximumMarks.setTextColor(ContextCompat.getColor(textViewMaximumMarks.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewPaperLinkAttached.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewPaperLinkAttached.setTextColor(ContextCompat.getColor(textViewPaperLinkAttached.getContext(),
                ColorProvider.ColorSecondaryText()));


        textViewTeacherHasCommented.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTeacherHasCommented.setTextColor(ContextCompat.getColor(textViewTeacherHasCommented.getContext(),
                ColorProvider.ColorSecondaryText()));

        relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);

        textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
        textViewLevel1Abb.setTextColor(ContextCompat.getColor(textViewLevel1Abb.getContext(), R.color.ColorWhite));

        textViewChartFooter.setVisibility(View.VISIBLE);
        textViewChartFooter.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewChartFooter.setTextColor(ContextCompat.getColor(textViewChartFooter.getContext(),
                ColorProvider.ColorSecondaryText()));

        relativeLayoutResultCharts.setVisibility(View.VISIBLE);

        chartHighest.setMinValue(0f);
        chartHighest.setMaxValue(100f);

        chartAverage.setMinValue(0f);
        chartAverage.setMaxValue(100f);

        chartStudent.setMinValue(0f);
        chartStudent.setMaxValue(100f);

        chartExpected.setMinValue(0f);
        chartExpected.setMaxValue(100f);

        chartLowest.setMinValue(0f);
        chartLowest.setMaxValue(100f);
        /*@TODO Do this for all FitChart*/
        chartLowest.setAnimationMode(AnimationMode.OVERDRAW);

        chartPassing.setMinValue(0f);
        chartPassing.setMaxValue(100f);

        frameLayoutResultCharts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setChartAndComments(view.getContext());
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(textViewTeacherCommentTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewTeacherCommentTag.setVisibility(VISIBLE);

        textViewTeacherName.setText(teacherName);
        textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
        textViewTeacherName.setTextColor(ContextCompat.getColor(textViewTeacherName.getContext(),
                ColorProvider.ColorPrimary("Teacher")));


        textViewTeacherDescription.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTeacherDescription.setTextColor(ContextCompat.getColor(textViewTeacherDescription.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutCommentTitle.setCounterEnabled(true);
        textInputLayoutCommentTitle.setErrorEnabled(true);
        textInputLayoutCommentTitle.setCounterMaxLength(250);
        textInputLayoutCommentTitle.setTypeface(mTypefaceHeading);

        editTextCommentTitle.setTypeface(mTypefaceSubHeading);
        editTextCommentTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCommentTitle.setHint("");
            editTextCommentTitle.setHint("Teacher's comment title");
            editTextCommentTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextCommentTitle.setHint("");
            textInputLayoutCommentTitle.setHint("Teacher's comment title");
        }

        textInputLayoutCommentDescription.setCounterEnabled(true);
        textInputLayoutCommentDescription.setErrorEnabled(true);
        textInputLayoutCommentDescription.setCounterMaxLength(500);
        textInputLayoutCommentDescription.setTypeface(mTypefaceHeading);

        editTextCommentDescription.setTypeface(mTypefaceSubHeading);
        editTextCommentDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCommentDescription.setHint("");
            editTextCommentDescription.setHint("Teacher's comment description");
            editTextCommentDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextCommentDescription.setHint("");
            textInputLayoutCommentDescription.setHint("Teacher's comment description");
        }


        cardViewStudentAnswerPaperLink.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (answerPaperLinkUploaded == 0) {
            AnimationHelper.collapse(linearLayoutStudentAnswerPaperLink);
            checkBoxStudentAnswerPaperLinkUploaded.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutStudentAnswerPaperLink);
            checkBoxStudentAnswerPaperLinkUploaded.setChecked(true);
        }
        checkBoxStudentAnswerPaperLinkUploaded.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxStudentAnswerPaperLinkUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxStudentAnswerPaperLinkUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutStudentAnswerPaperLink);
                } else {
                    AnimationHelper.collapse(linearLayoutStudentAnswerPaperLink);
                }
            }
        });

        textViewStudentAnswerPaperLink.setText("Student answer paper link -");
        textViewStudentAnswerPaperLink.setTypeface(mTypefaceSubHeading);
        textViewStudentAnswerPaperLink.setTextColor(ContextCompat.getColor(textViewStudentAnswerPaperLink.getContext(),
                ColorProvider.ColorSecondaryText()));
        webViewStudentAnswerPaper.getSettings().setJavaScriptEnabled(true);
        webViewStudentAnswerPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);

        buttonSelectStudentAnswerPaperLink.setText("Select student answer paper");
        buttonSelectStudentAnswerPaperLink.setTypeface(mTypefaceHeading);
        buttonSelectStudentAnswerPaperLink.setBackgroundColor(ContextCompat.getColor(buttonSelectStudentAnswerPaperLink.getContext(),
                R.color.ColorButtonSelect));
        buttonSelectStudentAnswerPaperLink.setTextColor(ContextCompat.getColor(buttonSelectStudentAnswerPaperLink.getContext(),
                R.color.ColorWhite));
        buttonSelectStudentAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickStudentAnswerPaperLink();
            }
        });

        buttonViewStudentAnswerPaperLink.setText("View student answer paper");
        buttonViewStudentAnswerPaperLink.setTypeface(mTypefaceHeading);
        buttonViewStudentAnswerPaperLink.setBackgroundColor(ContextCompat.getColor(buttonViewStudentAnswerPaperLink.getContext(),
                R.color.GuestColorAccent));
        buttonViewStudentAnswerPaperLink.setTextColor(ContextCompat.getColor(buttonViewStudentAnswerPaperLink.getContext(),
                R.color.ColorWhite));
        buttonViewStudentAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                intentThinktek.putExtra("URL", studentAnswerPaperLink);
                startActivity(intentThinktek);
            }
        });


        cardViewSolutionPaperLink.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (solutionPaperLinkUploaded == 0) {
            AnimationHelper.collapse(linearLayoutSolutionPaperLink);
        } else {
            AnimationHelper.expand(linearLayoutSolutionPaperLink);
        }

        textViewSolutionPaperLink.setText("Solution paper link -");
        textViewSolutionPaperLink.setTypeface(mTypefaceSubHeading);
        textViewSolutionPaperLink.setTextColor(ContextCompat.getColor(textViewSolutionPaperLink.getContext(),
                ColorProvider.ColorSecondaryText()));
        webViewSolutionPaper.getSettings().setJavaScriptEnabled(true);
        webViewSolutionPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);

        buttonViewSolutionPaperLink.setText("View solution answer paper");
        buttonViewSolutionPaperLink.setTypeface(mTypefaceHeading);
        buttonViewSolutionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonViewSolutionPaperLink.getContext(),
                R.color.GuestColorAccent));
        buttonViewSolutionPaperLink.setTextColor(ContextCompat.getColor(buttonViewSolutionPaperLink.getContext(),
                R.color.ColorWhite));
        buttonViewSolutionPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                intentThinktek.putExtra("URL", solutionPaperLink);
                startActivity(intentThinktek);
            }
        });


        cardViewQuestionPaperLink.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (questionPaperLinkUploaded == 0) {
            AnimationHelper.collapse(linearLayoutQuestionPaperLink);
        } else {
            AnimationHelper.expand(linearLayoutQuestionPaperLink);
        }

        textViewQuestionPaperLink.setText("Question paper link -");
        textViewQuestionPaperLink.setTypeface(mTypefaceSubHeading);
        textViewQuestionPaperLink.setTextColor(ContextCompat.getColor(textViewQuestionPaperLink.getContext(),
                ColorProvider.ColorSecondaryText()));
        webViewQuestionPaper.getSettings().setJavaScriptEnabled(true);
        webViewQuestionPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);

        buttonViewQuestionPaperLink.setText("View question answer paper");
        buttonViewQuestionPaperLink.setTypeface(mTypefaceHeading);
        buttonViewQuestionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonViewQuestionPaperLink.getContext(),
                R.color.GuestColorAccent));
        buttonViewQuestionPaperLink.setTextColor(ContextCompat.getColor(buttonViewQuestionPaperLink.getContext(),
                R.color.ColorWhite));
        buttonViewQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                intentThinktek.putExtra("URL", questionPaperLink);
                startActivity(intentThinktek);
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit > 0) {
                    if (changesMade) {
                        if (!editTextCommentTitle.getText().toString().equalsIgnoreCase("") &&
                                editTextCommentTitle.getText().toString().length() > 250) {
                            setSnackbar("Comment title cannot be more than 250 characters", "alert");
                        } else if (!editTextCommentTitle.getText().toString().equalsIgnoreCase("") &&
                                editTextCommentDescription.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Comment description cannot be blank", "alert");
                        } else if (!editTextCommentTitle.getText().toString().equalsIgnoreCase("") &&
                                editTextCommentDescription.getText().toString().length() > 500) {
                            setSnackbar("Comment description cannot be more than 500 characters", "alert");
                        } else if (editTextMarks.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Student marks obtained cannot be blank", "alert");
                        } else if (Integer.parseInt(editTextMarks.getText().toString()) > maxMarks) {
                            setSnackbar("Student marks obtained cannot be more than maximum marks", "alert");
                        } else if (checkBoxStudentAnswerPaperLinkUploaded.isChecked() && studentAnswerPaperLink.equalsIgnoreCase("")) {
                            setSnackbar("Select student answer paper link", "alert");
                        } else {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewExamResultStudentActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                progressDialog.setTitle("Upload result");

                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                if (editTextCommentTitle.getText().toString().equalsIgnoreCase("")) {
                                    teacherHasCommented = 0;
                                } else {
                                    teacherHasCommented = 1;
                                    teacherCommentTitle = editTextCommentTitle.getText().toString();
                                    teacherCommentDescription = editTextCommentDescription.getText().toString();
                                }

                                if (editTextMarks.getText().toString().equalsIgnoreCase("")) {
                                    resultIsFinal = 0;
                                    studentMarks = 0;
                                } else {
                                    resultIsFinal = 1;
                                    studentMarks = Integer.parseInt(editTextMarks.getText().toString());
                                }

                                if (!checkBoxStudentAnswerPaperLinkUploaded.isChecked()) {
                                    answerPaperLinkUploaded = 0;
                                    studentAnswerPaperLink = "";
                                } else {
                                    answerPaperLinkUploaded = 1;
                                }

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = URL_API + RESULT_EDIT_EXAM_RESULT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response RESULT_EDIT_EXAM_RESULT " + response);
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
                                                        setSnackbar("Result uploaded successfully !", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to upload result. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to upload result. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to upload result. Please try again", "alert");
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


                                            params.put("obtained_score", String.valueOf(studentMarks));
                                            params.put("title", teacherCommentTitle);
                                            params.put("description", teacherCommentDescription);
                                            params.put("teacher_has_commented", String.valueOf(teacherHasCommented));
                                            params.put("student_paper_link", studentAnswerPaperLink);
                                            params.put("student_paper_link_attached", String.valueOf(answerPaperLinkUploaded));
                                            params.put("result_uploaded", String.valueOf(resultIsFinal));

                                            params.put("exam_result_id", String.valueOf(examResultId));

                                            Log.d(TAG, "obtained_score " + String.valueOf(studentMarks));
                                            Log.d(TAG, "title " + teacherCommentTitle);
                                            Log.d(TAG, "description " + teacherCommentDescription);
                                            Log.d(TAG, "teacher_has_commented " + String.valueOf(teacherHasCommented));
                                            Log.d(TAG, "student_paper_link " + studentAnswerPaperLink);
                                            Log.d(TAG, "student_paper_link_attached " + String.valueOf(answerPaperLinkUploaded));
                                            Log.d(TAG, "result_uploaded " + String.valueOf(resultIsFinal));

                                            Log.d(TAG, "exam_result_id " + String.valueOf(examResultId));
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
                                            Log.d(TAG, "Response RESULT_EDIT_EXAM_RESULT " + response);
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
                                                        setSnackbar("Result uploaded successfully !", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to upload result. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to upload result. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to upload result. Please try again", "alert");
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


                                            params.put("obtained_score", String.valueOf(studentMarks));
                                            params.put("title", teacherCommentTitle);
                                            params.put("description", teacherCommentDescription);
                                            params.put("teacher_has_commented", String.valueOf(teacherHasCommented));
                                            params.put("student_paper_link", studentAnswerPaperLink);
                                            params.put("student_paper_link_attached", String.valueOf(answerPaperLinkUploaded));
                                            params.put("result_uploaded", String.valueOf(resultIsFinal));

                                            params.put("exam_result_id", String.valueOf(examResultId));

                                            Log.d(TAG, "obtained_score " + String.valueOf(studentMarks));
                                            Log.d(TAG, "title " + teacherCommentTitle);
                                            Log.d(TAG, "description " + teacherCommentDescription);
                                            Log.d(TAG, "teacher_has_commented " + String.valueOf(teacherHasCommented));
                                            Log.d(TAG, "student_paper_link " + studentAnswerPaperLink);
                                            Log.d(TAG, "student_paper_link_attached " + String.valueOf(answerPaperLinkUploaded));
                                            Log.d(TAG, "result_uploaded " + String.valueOf(resultIsFinal));

                                            Log.d(TAG, "exam_result_id " + String.valueOf(examResultId));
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
                } else {
                    finish();
                }
            }
        });


        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canMakeChanges) {
                    canMakeChanges = false;
                    setSnackbar("Editing disabled", "info");
                } else {
                    canMakeChanges = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setChartAndComments(view.getContext());
            }
        });


        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                CoordinatorLayout contentView = findViewById(R.id.root_layout);
                contentView.getWindowVisibleDisplayFrame(r);
                int screenHeight = contentView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (canEdit > 0) {
                        fabEdit.show();
                    } else {
                        fabEdit.hide();
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        initialRequest(this);
    }

    private void loadStudentAnswerPaperLinkInWebView() {
        String url = null;
        try {
            url = URLEncoder.encode(studentAnswerPaperLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webViewStudentAnswerPaper.loadUrl(path);
        webViewStudentAnswerPaper.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(view.getContext());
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
                    progressDialog = new ProgressDialog(view.getContext());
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
                    progressDialog = new ProgressDialog(view.getContext());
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

    private void pickStudentAnswerPaperLink() {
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
                    REQUEST_SELECT_ANSWER_PAPER_LINK);
        }
    }

    public void initialRequest(final Context context) {
        examResultId = getIntent().getIntExtra("exam_result_id", 0);
        activityTitle = getIntent().getStringExtra("activity_title");
        if (canEdit > 0) {
            activityTitle = "Edit - " + activityTitle;
        } else {
            activityTitle = "View - " + activityTitle;
        }

        if (examResultId > 0) {
            progressDialog = new ProgressDialog(CreateEditViewExamResultStudentActivity.this);
            progressDialog.setMessage("Downloading ....");
            progressDialog.setTitle("Fetching exam result details");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            String url = URL_API + RESULT_GET_INDIVIDUAL_EXAM_RESULT;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response RESULT_GET_INDIVIDUAL_EXAM_RESULT " + response);
                        performOnResponseMethod(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get exam result details. Please try again", "info");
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

                        params.put("exam_result_id", String.valueOf(examResultId));
                        Log.d(TAG, "exam_result_id " + String.valueOf(examResultId));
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
                        Log.d(TAG, "Response RESULT_GET_INDIVIDUAL_EXAM_RESULT " + response);
                        performOnResponseMethod(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get exam result details. Please try again", "info");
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

                        params.put("exam_result_id", String.valueOf(examResultId));
                        Log.d(TAG, "exam_result_id " + String.valueOf(examResultId));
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

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;

        if (!response.isEmpty()) {
            individualExamResultObjectModel = mGson.fromJson(response, IndividualExamResultObjectModel.class);
            error = individualExamResultObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get exam result details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                if (individualExamResultObjectModel != null) {
                    individualExamResultModel = individualExamResultObjectModel.getIndividualExamResultModel();

                    examResultId = individualExamResultModel.getExamResultId();
                    examId = individualExamResultModel.getExamId();
                    examTitle = individualExamResultModel.getExamTitle();
                    teacherName = individualExamResultModel.getTeacherName();
                    teacherHasImage = individualExamResultModel.getTeacherHasImage();
                    teacherImageLink = individualExamResultModel.getTeacherImageLink();
                    teacherAbb = individualExamResultModel.getTeacherAbb();
                    subjectTitle = individualExamResultModel.getSubjectTitle();
                    resultIsFinal = individualExamResultModel.getResultUploaded();
                    teacherHasCommented = individualExamResultModel.getTeacherHasCommented();
                    teacherCommentTitle = individualExamResultModel.getTeacherCommentTitle();
                    teacherCommentDescription = individualExamResultModel.getTeacherCommentDescription();

                    answerPaperLinkUploaded = individualExamResultModel.getSubjectAnswerPaperLinkUploaded();
                    studentAnswerPaperLink = individualExamResultModel.getSubjectAnswerPaperLink();

                    questionPaperLinkUploaded = individualExamResultModel.getSubjectQuestionPaperLinkUploaded();
                    questionPaperLink = individualExamResultModel.getSubjectQuestionPaperLink();

                    solutionPaperLinkUploaded = individualExamResultModel.getSubjectSolutionPaperLinkUploaded();
                    solutionPaperLink = individualExamResultModel.getSubjectSolutionPaperLink();

                    studentMarks = individualExamResultModel.getSubjectStudentMarks();
                    passingMarks = individualExamResultModel.getSubjectPassingMarks();

                    highestMarks = individualExamResultModel.getSubjectHighestMarks();
                    averageMarks = individualExamResultModel.getSubjectAverageMarks();
                    expectedMarks = individualExamResultModel.getSubjectExpectedMarks();
                    lowestMarks = individualExamResultModel.getSubjectLowestMarks();
                    maxMarks = individualExamResultModel.getSubjectMaxMarks();
                    studentEvaluationInWords = individualExamResultModel.getSubjectStudentEvaluationInWords();

                    studentRollNumber = individualExamResultModel.getStudentRollNumber();
                    studentImageLink = individualExamResultModel.getStudentImageLink();
                    studentUserSubAccountType = individualExamResultModel.getStudentUserSubAccountType();
                    studentAbb = individualExamResultModel.getStudentAbb();
                    studentFirstName = individualExamResultModel.getStudentFirstName();
                    studentLastName = individualExamResultModel.getStudentLastName();

                    studentHasImage = individualExamResultModel.getStudentHasImage();
                    studentRank = individualExamResultModel.getStudentRank();

                    Log.d(TAG, "In individualExamResultObjectModel");
                    Log.d(TAG, "In answerPaperLinkUploaded = "+String.valueOf(answerPaperLinkUploaded));

                    setChartAndComments(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get exam result details. " +
                            "Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get exam result details. " +
                    "Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setChartAndComments(final Context context) {
        if (canMakeChanges) {
            textInputLayoutCommentTitle.setEnabled(true);
            textInputLayoutCommentDescription.setEnabled(true);
            textInputLayoutMarks.setEnabled(true);

            editTextCommentTitle.setEnabled(true);
            editTextCommentDescription.setEnabled(true);
            editTextMarks.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            textInputLayoutCommentTitle.setEnabled(false);
            textInputLayoutCommentDescription.setEnabled(false);
            textInputLayoutMarks.setEnabled(false);

            editTextCommentTitle.setEnabled(false);
            editTextCommentDescription.setEnabled(false);
            editTextMarks.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        textViewStudentName.setText(studentFirstName + " " + studentLastName);
        textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
        textViewStudentName.setTextColor(ContextCompat.getColor(textViewStudentName.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        textViewLevel1Abb.setText(studentRollNumber);
        textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
        textViewLevel1Abb.setTextColor(ContextCompat.getColor(textViewLevel1Abb.getContext(),
                R.color.ColorWhite));

        textViewLegendUser.setText(studentFirstName + " " + studentLastName);
        textViewLegendUser.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLegendUser.setTextColor(ContextCompat.getColor(textViewLegendUser.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        viewLegendUser.setBackground(ContextCompat.getDrawable(this,
                CircleProvider.ColorPrimary(studentUserSubAccountType)));

        textViewLegendHighest.setText(R.string.result_legend_highest);
        textViewLegendHighest.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLegendHighest.setTextColor(ContextCompat.getColor(textViewLegendHighest.getContext(),
                R.color.colorHighestMarks));

        textViewLegendAverage.setText(R.string.result_legend_average);
        textViewLegendAverage.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLegendAverage.setTextColor(ContextCompat.getColor(textViewLegendAverage.getContext(),
                R.color.colorAverageMarks));

        textViewLegendExpected.setText(R.string.result_legend_expected);
        textViewLegendExpected.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLegendExpected.setTextColor(ContextCompat.getColor(textViewLegendExpected.getContext(),
                R.color.TeacherColorPrimary));

        textViewLegendPassing.setText(R.string.result_legend_passing);
        textViewLegendPassing.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLegendPassing.setTextColor(ContextCompat.getColor(textViewLegendPassing.getContext(),
                R.color.colorPassingMarks));

        textViewLegendLowest.setText(R.string.result_legend_lowest);
        textViewLegendLowest.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLegendLowest.setTextColor(ContextCompat.getColor(textViewLegendLowest.getContext(),
                R.color.colorLowestMarks));


        textViewChartHighest.setText("Highest - " + String.valueOf(highestMarks));
        textViewChartHighest.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartHighest.setTextColor(ContextCompat.getColor(textViewChartHighest.getContext(),
                R.color.colorHighestMarks));

        textViewChartAverage.setText("Average - " + String.valueOf(averageMarks));
        textViewChartAverage.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartAverage.setTextColor(ContextCompat.getColor(textViewChartAverage.getContext(),
                R.color.colorAverageMarks));

        textViewChartStudent.setText(studentFirstName+" - " + String.valueOf(studentMarks));
        textViewChartStudent.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartStudent.setTextColor(ContextCompat.getColor(textViewChartStudent.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        textViewChartExpected.setText("Expected - " + String.valueOf(expectedMarks));
        textViewChartExpected.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartExpected.setTextColor(ContextCompat.getColor(textViewChartStudent.getContext(),
                R.color.TeacherColorPrimary));

        textViewChartPassing.setText("Passing - " + String.valueOf(expectedMarks));
        textViewChartPassing.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartPassing.setTextColor(ContextCompat.getColor(textViewChartStudent.getContext(),
                R.color.colorPassingMarks));

        textViewChartLowest.setText("Lowest - " + String.valueOf(lowestMarks));
        textViewChartLowest.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartLowest.setTextColor(ContextCompat.getColor(textViewChartLowest.getContext(),
                R.color.colorLowestMarks));

        float highestMarksFloat = (float) (Double.valueOf(highestMarks)/Double.valueOf(maxMarks))*100;
        Log.d(TAG, "highestMarksFloat "+String.valueOf(highestMarksFloat));

        float averageMarksFloat = (float) (Double.valueOf(averageMarks)/Double.valueOf(maxMarks))*100;
        Log.d(TAG, "averageMarksFloat "+String.valueOf(averageMarksFloat));

        float studentMarksFloat = (float) (Double.valueOf(studentMarks)/Double.valueOf(maxMarks))*100;
        Log.d(TAG, "studentMarksFloat "+String.valueOf(studentMarksFloat));

        float expectedMarksFloat = (float) (Double.valueOf(expectedMarks)/Double.valueOf(maxMarks))*100;
        Log.d(TAG, "expectedMarksFloat "+String.valueOf(expectedMarksFloat));

        float passingMarksFloat = (float) (Double.valueOf(passingMarks)/Double.valueOf(maxMarks))*100;
        Log.d(TAG, "passingMarksFloat "+String.valueOf(passingMarksFloat));

        float lowestMarksFloat = (float) (Double.valueOf(lowestMarks)/Double.valueOf(maxMarks))*100;
        Log.d(TAG, "lowestMarksFloat "+String.valueOf(lowestMarksFloat));
        
        Resources resources = getResources();
        Collection<FitChartValue> valueHighest = new ArrayList<>();  // Highest
        valueHighest.add(new FitChartValue(highestMarksFloat,
                resources.getColor(R.color.colorHighestMarks)));
        chartHighest.setValues(valueHighest);

        Collection<FitChartValue> valueAverage = new ArrayList<>(); // Average Marks
        valueAverage.add(new FitChartValue(averageMarksFloat,
                resources.getColor(R.color.colorAverageMarks)));
        chartAverage.setValues(valueAverage);

        Collection<FitChartValue> valueStudent = new ArrayList<>();  // User Marks
        valueStudent.add(new FitChartValue(studentMarksFloat,
                resources.getColor(R.color.StudentMaleColorPrimary)));
        chartStudent.setValues(valueStudent);

        Collection<FitChartValue> valueExpected = new ArrayList<>();  // Expected Marks
        valueExpected.add(new FitChartValue(expectedMarksFloat,
                resources.getColor(R.color.TeacherColorPrimary)));
        chartExpected.setValues(valueExpected);

        Collection<FitChartValue> valuePassing = new ArrayList<>();  // Passing Marks
        valuePassing.add(new FitChartValue(passingMarksFloat,
                resources.getColor(R.color.colorPassingMarks)));
        chartPassing.setValues(valuePassing);

        Collection<FitChartValue> valueLowest = new ArrayList<>(); // Lowest
        valueLowest.add(new FitChartValue(lowestMarksFloat,
                resources.getColor(R.color.colorLowestMarks)));
        chartLowest.setValues(valueLowest);


        if (resultIsFinal > 0) {
            editTextMarks.setText(String.valueOf(studentMarks));

            if (studentMarks >= passingMarks) {
                textViewResult.setText("Exam result - " + studentFirstName + " has PASSED");
                textViewResult.setTextColor(ContextCompat.getColor(context,
                        R.color.colorHighestMarks));
            } else {
                textViewResult.setText("Exam result - " + studentFirstName + " has FAILED");
                textViewResult.setTextColor(ContextCompat.getColor(context,
                        R.color.colorLowestMarks));
            }

            textViewStudentRank.setVisibility(VISIBLE);
            textViewStudentRank.setText("Rank - " + studentRank);
            textViewStudentRank.setTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewChartFooter.setVisibility(VISIBLE);
            if (studentMarks > expectedMarks) {
                textViewChartFooter.setText(studentFirstName + " has scored more than expected. Performance has been "
                        + studentEvaluationInWords + ".");
            } else {
                textViewChartFooter.setText(studentFirstName + " has scored less than expected. Performance has been "
                        + studentEvaluationInWords + ".");
            }
        } else {
            textViewStudentRank.setVisibility(GONE);
            textViewResult.setText("Exam result - Pending");
            textViewResult.setTextColor(ContextCompat.getColor(context,
                    R.color.ColorPrimaryText));

            textViewChartFooter.setVisibility(GONE);
        }


        if (teacherHasCommented > 0) {
            AnimationHelper.expand(linearLayoutTeacherComment);
            textViewTeacherCommentTag.setText("Teacher's comment");

            editTextCommentTitle.setText(teacherCommentTitle);
            editTextCommentDescription.setText(teacherCommentDescription);
        } else {
            if(canEdit == 0 || USER_ACCOUNT_TYPE.equalsIgnoreCase("student")
                    || USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")){
                AnimationHelper.collapse(linearLayoutTeacherComment);
            }else{
                AnimationHelper.expand(linearLayoutTeacherComment);
            }
            textViewTeacherCommentTag.setText("Teacher has not yet commented");
        }

        textViewTeacherName.setText(teacherName);
        textViewTeacherDescription.setText("Subject teacher");

        if (studentHasImage > 0) {
            circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
            relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

            relativeLayoutOuterTextViewLevel2Abb.setVisibility(GONE);
            relativeLayoutInnerTextViewLevel2Abb.setVisibility(GONE);
            textViewLevel2Abb.setVisibility(GONE);

            String imageLink = studentImageLink;
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(circleImageViewLevel2Pic.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewLevel2Pic);
                } else {
                    Glide.with(circleImageViewLevel2Pic.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewLevel2Pic);
                }
            } else {
                Glide.with(circleImageViewLevel2Pic.getContext()).clear(
                        circleImageViewLevel2Pic.getRootView());
                circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(circleImageViewLevel2Pic.getContext(),
                    ColorProvider.ColorPrimary(studentUserSubAccountType)));
            circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        } else {
            circleImageViewLevel2Pic.setVisibility(GONE);
            relativeLayoutLevel2Pic.setVisibility(GONE);

            relativeLayoutOuterTextViewLevel2Abb.setVisibility(View.VISIBLE);
            relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
            textViewLevel2Abb.setVisibility(View.VISIBLE);

            textViewLevel2Abb.setText(studentAbb);
            textViewLevel2Abb.setTypeface(AppConstants.mTypefaceHeading);
            textViewLevel2Abb.setTextColor(ContextCompat.getColor(textViewLevel2Abb.getContext(), R.color.ColorWhite));
            textViewLevel2Abb.setBackground(ContextCompat.getDrawable(textViewLevel2Abb.getContext(),
                    CircleProvider.ColorPrimary(studentUserSubAccountType)));
            relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewLevel2Abb.getContext(),
                    CircleProvider.ColorDark(studentUserSubAccountType)));
        }

        if (teacherHasImage > 0) {
            circleImageViewPic.setVisibility(View.VISIBLE);
            relativeLayoutCircleImageViewPic.setVisibility(View.VISIBLE);

            relativeLayoutTextViewAbb.setVisibility(GONE);
            relativeLayoutInnerTextViewAbb.setVisibility(GONE);
            textViewAbb.setVisibility(GONE);

            String imageLink = teacherImageLink;
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(circleImageViewPic.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPic);
                } else {
                    Glide.with(circleImageViewPic.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPic);
                }
            } else {
                Glide.with(circleImageViewPic.getContext()).clear(
                        circleImageViewPic.getRootView());
                circleImageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            circleImageViewPic.setBorderColor(ContextCompat.getColor(circleImageViewPic.getContext(),
                    ColorProvider.ColorPrimary("Teacher")));
            circleImageViewPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        } else {
            circleImageViewPic.setVisibility(GONE);
            relativeLayoutCircleImageViewPic.setVisibility(GONE);

            relativeLayoutTextViewAbb.setVisibility(View.VISIBLE);
            relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
            textViewAbb.setVisibility(View.VISIBLE);

            textViewAbb.setText(teacherAbb);
            textViewAbb.setTypeface(AppConstants.mTypefaceHeading);
            textViewAbb.setTextColor(ContextCompat.getColor(textViewAbb.getContext(), R.color.ColorWhite));
            textViewAbb.setBackground(ContextCompat.getDrawable(textViewAbb.getContext(),
                    CircleProvider.ColorPrimary("Teacher")));
            relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewAbb.getContext(),
                    CircleProvider.ColorDark("Teacher")));
        }

        if (canEdit > 0) {
            linearLayoutAnswerPaperButtons.setWeightSum(2f);
            buttonSelectStudentAnswerPaperLink.setVisibility(VISIBLE);
            checkBoxStudentAnswerPaperLinkUploaded.setEnabled(true);
        } else {
            checkBoxStudentAnswerPaperLinkUploaded.setEnabled(false);
            linearLayoutAnswerPaperButtons.setWeightSum(1f);
            buttonSelectStudentAnswerPaperLink.setVisibility(GONE);
        }

        if (answerPaperLinkUploaded > 0) {
            checkBoxStudentAnswerPaperLinkUploaded.setChecked(true);
            cardViewStudentAnswerPaperLink.setVisibility(VISIBLE);
            AnimationHelper.expand(linearLayoutStudentAnswerPaperLink);
            loadStudentAnswerPaperLinkInWebView();
            buttonViewStudentAnswerPaperLink.setVisibility(VISIBLE);
            buttonViewStudentAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                    intentThinktek.putExtra("URL", GOOGLE_DOCS_URL_PATH
                            + studentAnswerPaperLink);
                    startActivity(intentThinktek);
                }
            });
        } else {
            checkBoxStudentAnswerPaperLinkUploaded.setChecked(false);
            AnimationHelper.collapse(linearLayoutStudentAnswerPaperLink);
            buttonViewStudentAnswerPaperLink.setVisibility(GONE);
        }

        if (questionPaperLinkUploaded > 0) {
            cardViewQuestionPaperLink.setVisibility(VISIBLE);
            AnimationHelper.expand(linearLayoutQuestionPaperLink);
            loadQuestionPaperLinkInWebView();
            buttonViewQuestionPaperLink.setVisibility(VISIBLE);
            buttonViewQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                    intentThinktek.putExtra("URL", GOOGLE_DOCS_URL_PATH
                            + questionPaperLink);
                    startActivity(intentThinktek);
                }
            });
        } else {
            cardViewQuestionPaperLink.setVisibility(GONE);
            AnimationHelper.collapse(linearLayoutQuestionPaperLink);
            buttonViewQuestionPaperLink.setVisibility(GONE);
        }

        if (solutionPaperLinkUploaded > 0) {
            cardViewSolutionPaperLink.setVisibility(VISIBLE);
            AnimationHelper.expand(linearLayoutSolutionPaperLink);
            loadSolutionPaperLinkInWebView();
            buttonViewSolutionPaperLink.setVisibility(VISIBLE);
            buttonViewSolutionPaperLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                    intentThinktek.putExtra("URL", GOOGLE_DOCS_URL_PATH
                            + solutionPaperLink);
                    startActivity(intentThinktek);
                }
            });
        } else {
            cardViewSolutionPaperLink.setVisibility(GONE);
            AnimationHelper.collapse(linearLayoutSolutionPaperLink);
            buttonViewSolutionPaperLink.setVisibility(GONE);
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
    public void onResume() {
        super.onResume();
        if(answerPaperLinkUploaded > 0){
            loadStudentAnswerPaperLinkInWebView();
        }

        if(questionPaperLinkUploaded > 0){
            loadQuestionPaperLinkInWebView();
        }

        if(solutionPaperLinkUploaded > 0){
            loadSolutionPaperLinkInWebView();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SELECT_ANSWER_PAPER_LINK: {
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

                        uploadStudentAnswerPaperToFirebase(data.getData(), this, extension, size);
                    } else {
                        setSnackbar("Something went wrong while uploading question paper. " +
                                "Please try again", "info");
                    }
                }
                break;
            }
        } else if (requestCode == REQUEST_SELECT_ANSWER_PAPER_LINK) {
            answerPaperLinkUploaded = 0;
            setSnackbar("Failed to upload assignment paper link", "alert");
            setChartAndComments(this);
        }
    }

    private void uploadStudentAnswerPaperToFirebase(Uri data, final Context context, String extension, final long size) {
        filePathStudentAnswerPaperLink = data;
        Log.d(TAG, "File size is "+String.valueOf(size));
        Log.d(TAG, "File Path "+data.getPath());
        if (FILE_SIZE_LIMIT >= size) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone("IST"));
            String fileName = "aya_answer_paper_link_" + examTitle + "_" + studentFirstName +
                    "_" + studentLastName + "_" + df.format(new Date()) + extension;
            fileName = fileName.replaceAll(" ", "_").toLowerCase();

            if (filePathStudentAnswerPaperLink != null) {
                progressDialog = new ProgressDialog(CreateEditViewExamResultStudentActivity.this);
                progressDialog.setMessage("Uploading ....");
                progressDialog.setTitle("Uploading student answer paper link");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                int guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);

                final StorageReference riversRef = storageReference.child("guest_school_id_" + String.valueOf(guestSchoolId))
                        .child("exam").child("exam_id_" + String.valueOf(examId)).child("answer_papers").child(fileName);//fileName
                riversRef.putFile(filePathStudentAnswerPaperLink)
                        .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                //calculating progress percentage
                                double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                progressDialog.setMessage("Uploading ...." + String.valueOf(progress) + " %");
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
                                studentAnswerPaperLink = downloadUri.toString();
                                Log.d(TAG, "File path is " + studentAnswerPaperLink);
                                answerPaperLinkUploaded = 1;
                                setSnackbar("Student answer paper link uploaded succesfuly !", "info");
                                setChartAndComments(context);
                                loadStudentAnswerPaperLinkInWebView();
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
                                answerPaperLinkUploaded = 0;
                                setChartAndComments(context);
                            }
                        });
            }
        }else {
            setSnackbar("File size limit reached. Please select a file smaller that 100 mb.", "alert");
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
                            ActivityCompat.requestPermissions(CreateEditViewExamResultStudentActivity.this,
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
