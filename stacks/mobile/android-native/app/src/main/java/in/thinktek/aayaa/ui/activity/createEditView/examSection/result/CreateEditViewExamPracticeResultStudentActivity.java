package in.thinktek.aayaa.ui.activity.createEditView.examSection.result;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_TEACHER_UPLOAD_RESULT_PRACTICE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_GET_INDIVIDUAL_PRACTICE_EXAM_RESULT;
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

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.http.SslError;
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
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamPracticeResultModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamPracticeResultObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.WebActivity;
import in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfStudentAnswersActivity;

public class CreateEditViewExamPracticeResultStudentActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewExamPracticeResultStudentActivity.class.getSimpleName();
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
    int examPracticeId = 0, examPracticeResultId = 0, canEdit = 0, teacherHasCommented = 0,
            studentHasImage = 0, resultIsFinal = 0, resultUploaded = 0;
    String studentImageLink = "", studentUserSubAccountType = "",
            studentAbb = "", studentFirstName = "", studentLastName = "",
            studentRank = "", teacherCommentTitle = "", teacherCommentDescription = "",
            solutionPaperLink = "", questionPaperLink = "", subjectTitle = "";
    int studentMarks = 0, passingMarks = 0, highestMarks = 0, lowestMarks = 0,
            averageMarks = 0, maxMarks = 0, solutionPaperLinkUploaded = 0, questionPaperLinkUploaded = 0,
            isExpired = 0, isLive = 0;
    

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
    private RelativeLayout relativeLayoutLevel3ImageMain, relativeLayoutLevel3Pic;
    private CircleImageView circleImageViewLevel3Pic;
    private RelativeLayout relativeLayoutOuterTextViewLevel3Abb,
            relativeLayoutInnerTextViewLevel3Abb;
    private TextView textViewLevel3Abb;

    private TextView textViewPassingMarks;
    private TextView textViewMaximumMarks;

    private TextView textViewResultIsFinal;

    private TextView textViewTeacherHasCommented;

    private LinearLayout linearLayoutResultUploaded;
    private RelativeLayout relativeLayoutResultCharts;
    private TextView textViewResult;
    private FrameLayout frameLayoutResultCharts;

    private FitChart chartLowest;
    private FitChart chartStudent;
    private FitChart chartAverage;
    private FitChart chartPassing;
    private FitChart chartHighest;

    private TextView textViewChartHighest;
    private TextView textViewChartAverage;
    private TextView textViewChartStudent;
    private TextView textViewChartPassing;
    private TextView textViewChartLowest;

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

    private CardView cardViewDetails;
    private TextView textViewTeacherCommentTag;
    private LinearLayout linearLayoutTeacherComment;
    private TextInputLayout textInputLayoutCommentTitle;
    private EditText editTextCommentTitle;
    private TextInputLayout textInputLayoutCommentDescription;
    private EditText editTextCommentDescription;

    private CardView cardViewStudentAnswerPapers;
    private TextView textViewStudentAnswerPapers;
    private Button buttonStudentAnswerPapers;
    private Button buttonTeacherCorrectedAnswerPapers;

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

    private IndividualExamPracticeResultObjectModel individualExamPracticeResultObjectModel;
    private IndividualExamPracticeResultModel individualExamPracticeResultModel;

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

        setContentView(R.layout.activity_create_edit_exam_practice_results_student);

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
        textViewStudentRank = null;
        textInputLayoutMarks = findViewById(R.id.text_input_layout_marks);
        editTextMarks = findViewById(R.id.edit_text_marks);

        relativeLayoutLevel2PicMain = findViewById(R.id.relative_layout_level_2_pic_main);
        relativeLayoutLevel2Pic = findViewById(R.id.relative_layout_level_2_pic);
        circleImageViewLevel2Pic = findViewById(R.id.circle_image_view_level_2_pic);
        relativeLayoutOuterTextViewLevel2Abb = findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
        relativeLayoutInnerTextViewLevel2Abb = findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
        textViewLevel2Abb = findViewById(R.id.text_view_level_2_abb);

        relativeLayoutLevel1And3Main = null;

        relativeLayoutLevel3ImageMain = null;
        relativeLayoutLevel3Pic = null;
        circleImageViewLevel3Pic = null;

        relativeLayoutOuterTextViewLevel3Abb = null;
        relativeLayoutInnerTextViewLevel3Abb = null;
        textViewLevel3Abb = null;

        textViewPassingMarks = findViewById(R.id.text_view_passing_marks);
        textViewMaximumMarks = findViewById(R.id.text_view_maximum_marks);

        textViewResultIsFinal = findViewById(R.id.text_view_result_is_final);

        textViewTeacherHasCommented = findViewById(R.id.text_view_teacher_has_commented);

        linearLayoutResultUploaded = findViewById(R.id.linear_layout_result_uploaded);

        relativeLayoutResultCharts = findViewById(R.id.relative_layout_result_charts);
        textViewResult = findViewById(R.id.text_view_result);
        frameLayoutResultCharts = findViewById(R.id.frame_layout_result_charts);

        chartHighest = findViewById(R.id.chart_first);
        chartAverage = findViewById(R.id.chart_average);
        chartStudent = findViewById(R.id.chart_student);
        chartPassing = findViewById(R.id.chart_passing);
        chartLowest = findViewById(R.id.chart_lowest);

        textViewChartHighest = findViewById(R.id.text_view_chart_highest);
        textViewChartAverage = findViewById(R.id.text_view_chart_average);
        textViewChartStudent = findViewById(R.id.text_view_chart_student);
        textViewChartPassing = findViewById(R.id.text_view_chart_passing);
        textViewChartLowest = findViewById(R.id.text_view_chart_lowest);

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

        cardViewDetails = findViewById(R.id.card_view_details);
        textViewTeacherCommentTag = null;
        linearLayoutTeacherComment = findViewById(R.id.linear_layout_teacher_comment);
        textInputLayoutCommentTitle = findViewById(R.id.text_input_layout_comment_title);
        editTextCommentTitle = findViewById(R.id.edit_text_comment_title);
        textInputLayoutCommentDescription = findViewById(R.id.text_input_layout_comment_description);
        editTextCommentDescription = findViewById(R.id.edit_text_comment_description);


        cardViewStudentAnswerPapers = findViewById(R.id.card_view_answer_papers);
        textViewStudentAnswerPapers = findViewById(R.id.text_view_answer_papers);
        buttonStudentAnswerPapers = findViewById(R.id.button_student_answer_papers);
        buttonTeacherCorrectedAnswerPapers = findViewById(R.id.button_teacher_corrected_answer_papers);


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


        /*Manage intents here*/
        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
            canEdit = 1;
        }else{
            canEdit = 0;
        }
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

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        

        cardViewResult.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
        if (textViewStudentRank != null) {
            textViewStudentRank.setTypeface(AppConstants.mTypefaceHeading);
        }

        textInputLayoutMarks.setEnabled(false);
        editTextMarks.setEnabled(false);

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

        textViewTeacherHasCommented.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTeacherHasCommented.setTextColor(ContextCompat.getColor(textViewTeacherHasCommented.getContext(),
                ColorProvider.ColorSecondaryText()));

        if (relativeLayoutLevel1And3Main != null) {
            relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);
        }

        relativeLayoutResultCharts.setVisibility(View.VISIBLE);

        chartHighest.setMinValue(0f);
        chartHighest.setMaxValue(100f);

        chartAverage.setMinValue(0f);
        chartAverage.setMaxValue(100f);

        chartStudent.setMinValue(0f);
        chartStudent.setMaxValue(100f);

        chartLowest.setMinValue(0f);
        chartLowest.setMaxValue(100f);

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
        if (textViewTeacherCommentTag != null) {
            textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceSubHeading);
            textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(textViewTeacherCommentTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            textViewTeacherCommentTag.setVisibility(VISIBLE);
        }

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


        cardViewStudentAnswerPapers.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewStudentAnswerPapers.setText("Student papers -");
        textViewStudentAnswerPapers.setTypeface(mTypefaceSubHeading);
        textViewStudentAnswerPapers.setTextColor(ContextCompat.getColor(textViewStudentAnswerPapers.getContext(),
                ColorProvider.ColorSecondaryText()));
        buttonStudentAnswerPapers.setText("Student answer papers");
        buttonStudentAnswerPapers.setTypeface(mTypefaceHeading);
        buttonStudentAnswerPapers.setBackgroundColor(ContextCompat.getColor(buttonStudentAnswerPapers.getContext(),
                R.color.ColorButtonSelect));
        buttonStudentAnswerPapers.setTextColor(ContextCompat.getColor(buttonStudentAnswerPapers.getContext(),
                R.color.ColorWhite));
        buttonStudentAnswerPapers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentAnswerPaper = new Intent(view.getContext(), ExamPracticeListOfStudentAnswersActivity.class);
                intentAnswerPaper.putExtra("exam_practice_result_id", examPracticeResultId);
                intentAnswerPaper.putExtra("is_live", isLive);
                intentAnswerPaper.putExtra("is_expired", isExpired);
                intentAnswerPaper.putExtra("just_view", 0);
                intentAnswerPaper.putExtra("show_student_answers", 1);
                intentAnswerPaper.putExtra("activity_title", "Your practice exam answer paper");
                startActivity(intentAnswerPaper);
            }
        });

        buttonTeacherCorrectedAnswerPapers.setText("Teacher corrected answer papers");
        buttonTeacherCorrectedAnswerPapers.setTypeface(mTypefaceHeading);
        buttonTeacherCorrectedAnswerPapers.setBackgroundColor(ContextCompat.getColor(buttonTeacherCorrectedAnswerPapers.getContext(),
                R.color.GuestColorAccent));
        buttonTeacherCorrectedAnswerPapers.setTextColor(ContextCompat.getColor(buttonTeacherCorrectedAnswerPapers.getContext(),
                R.color.ColorWhite));
        buttonTeacherCorrectedAnswerPapers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentAnswerPaper = new Intent(view.getContext(), ExamPracticeListOfStudentAnswersActivity.class);
                intentAnswerPaper.putExtra("exam_practice_result_id", examPracticeResultId);
                intentAnswerPaper.putExtra("is_live", isLive);
                intentAnswerPaper.putExtra("is_expired", isExpired);
                intentAnswerPaper.putExtra("just_view", 0);
                intentAnswerPaper.putExtra("show_student_answers", 0);
                intentAnswerPaper.putExtra("activity_title", "Your practice exam answer paper");
                startActivity(intentAnswerPaper);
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
        loadSolutionPaperLinkInWebView();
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
        loadQuestionPaperLinkInWebView();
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
                        } else {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewExamPracticeResultStudentActivity.this);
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

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = URL_API + EXAMS_TEACHER_UPLOAD_RESULT_PRACTICE_EXAM;

                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response EXAMS_TEACHER_UPLOAD_RESULT_PRACTICE_EXAM " + response);
                                            fabSend.setEnabled(true);
                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("Result uploaded successfully !", "info");
                                                    progressDialog.dismiss();
                                                    finish();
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


                                            params.put("teacher_comment_title", teacherCommentTitle);
                                            params.put("teacher_comment_description", teacherCommentDescription);
                                            params.put("teacher_has_commented", String.valueOf(teacherHasCommented));
                                            params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));

                                            Log.d(TAG, "teacher_comment_title " + teacherCommentTitle);
                                            Log.d(TAG, "teacher_comment_description " + teacherCommentDescription);
                                            Log.d(TAG, "teacher_has_commented " + String.valueOf(teacherHasCommented));
                                            Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
                                            Log.d(TAG, "Response EXAMS_TEACHER_UPLOAD_RESULT_PRACTICE_EXAM " + response);
                                            fabSend.setEnabled(true);
                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar("Result uploaded successfully !", "info");
                                                    progressDialog.dismiss();
                                                    finish();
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


                                            params.put("teacher_comment_title", teacherCommentTitle);
                                            params.put("teacher_comment_description", teacherCommentDescription);
                                            params.put("teacher_has_commented", String.valueOf(teacherHasCommented));
                                            params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));

                                            Log.d(TAG, "teacher_comment_title " + teacherCommentTitle);
                                            Log.d(TAG, "teacher_comment_description " + teacherCommentDescription);
                                            Log.d(TAG, "teacher_has_commented " + String.valueOf(teacherHasCommented));
                                            Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
                    fabEdit.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (canEdit > 0) {
                        fabEdit.setVisibility(VISIBLE);
                    } else {
                        fabEdit.setVisibility(GONE);
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        initialRequest(this);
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

    public void initialRequest(final Context context) {
        examPracticeResultId = getIntent().getIntExtra("exam_practice_result_id", 0);
        activityTitle = getIntent().getStringExtra("activity_title");
        activityTitle = "Edit - " + activityTitle;
        if (examPracticeResultId > 0) {
            progressDialog = new ProgressDialog(CreateEditViewExamPracticeResultStudentActivity.this);
            progressDialog.setMessage("Downloading ....");
            progressDialog.setTitle("Fetching exam practice result details");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            String url = URL_API + RESULT_GET_INDIVIDUAL_PRACTICE_EXAM_RESULT;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response RESULT_GET_INDIVIDUAL_PRACTICE_EXAM_RESULT " + response);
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

                        params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));
                        Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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

                        params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));
                        Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
            individualExamPracticeResultObjectModel = mGson.fromJson(response, IndividualExamPracticeResultObjectModel.class);
            error = individualExamPracticeResultObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get exam result details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                if (individualExamPracticeResultObjectModel != null) {
                    individualExamPracticeResultModel = individualExamPracticeResultObjectModel.getIndividualExamPracticeResultModel();

                    examPracticeResultId = individualExamPracticeResultModel.getExamPracticeResultId();
                    examPracticeId = individualExamPracticeResultModel.getExamPracticeId();
                    subjectTitle = individualExamPracticeResultModel.getSubjectTitle();
                    resultIsFinal = individualExamPracticeResultModel.getResultUploadCompleted();
                    teacherHasCommented = individualExamPracticeResultModel.getTeacherHasCommented();
                    teacherCommentTitle = individualExamPracticeResultModel.getTeacherCommentTitle();
                    teacherCommentDescription = individualExamPracticeResultModel.getTeacherCommentDescription();

                    questionPaperLink = individualExamPracticeResultModel.getSubjectQuestionPaperLink();
                    solutionPaperLink = individualExamPracticeResultModel.getSubjectSolutionPaperLink();

                    studentMarks = individualExamPracticeResultModel.getSubjectStudentMarks();
                    passingMarks = individualExamPracticeResultModel.getSubjectPassingMarks();

                    highestMarks = individualExamPracticeResultModel.getSubjectHighestMarks();
                    averageMarks = individualExamPracticeResultModel.getSubjectAverageMarks();
                    lowestMarks = individualExamPracticeResultModel.getSubjectLowestMarks();
                    maxMarks = individualExamPracticeResultModel.getSubjectMaxMarks();

                    studentImageLink = individualExamPracticeResultModel.getStudentImageLink();
                    studentUserSubAccountType = individualExamPracticeResultModel.getStudentUserSubAccountType();
                    studentAbb = individualExamPracticeResultModel.getStudentAbb();
                    studentFirstName = individualExamPracticeResultModel.getStudentFirstName();
                    studentLastName = individualExamPracticeResultModel.getStudentLastName();

                    studentHasImage = individualExamPracticeResultModel.getStudentHasImage();
                    studentRank = individualExamPracticeResultModel.getStudentRank();

                    isExpired = individualExamPracticeResultModel.getIsExpired();
                    isLive = individualExamPracticeResultModel.getIsLive();

                    setChartAndComments(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get practice exam result details. " +
                            "Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get practice exam result details. " +
                    "Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setChartAndComments(final Context context) {
        if (canMakeChanges) {
            textInputLayoutCommentTitle.setEnabled(true);
            textInputLayoutCommentDescription.setEnabled(true);
            editTextCommentTitle.setEnabled(true);
            editTextCommentDescription.setEnabled(true);
        } else {
            textInputLayoutCommentTitle.setEnabled(false);
            textInputLayoutCommentDescription.setEnabled(false);
            editTextCommentTitle.setEnabled(false);
            editTextCommentDescription.setEnabled(false);
        }

        textViewChartHighest.setText("Highest - " + String.valueOf(highestMarks));
        textViewChartHighest.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartHighest.setTextColor(ContextCompat.getColor(textViewChartHighest.getContext(),
                R.color.colorHighestMarks));

        textViewChartAverage.setText("Average - " + String.valueOf(averageMarks));
        textViewChartAverage.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartAverage.setTextColor(ContextCompat.getColor(textViewChartAverage.getContext(),
                R.color.colorAverageMarks));

        textViewChartStudent.setText("Student - " + String.valueOf(studentMarks));
        textViewChartStudent.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartStudent.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(studentUserSubAccountType)));

        textViewChartPassing.setText("Passing - " + String.valueOf(passingMarks));
        textViewChartPassing.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartPassing.setTextColor(ContextCompat.getColor(textViewChartStudent.getContext(),
                R.color.colorPassingMarks));

        textViewChartLowest.setText("Lowest - " + String.valueOf(lowestMarks));
        textViewChartLowest.setTypeface(AppConstants.mTypefaceHeading);
        textViewChartLowest.setTextColor(ContextCompat.getColor(textViewChartLowest.getContext(),
                R.color.colorLowestMarks));

        Resources resources = getResources();
        Collection<FitChartValue> valueHighest = new ArrayList<>();  // Highest
        valueHighest.add(new FitChartValue((float) ((highestMarks / maxMarks) * 100),
                resources.getColor(R.color.colorHighestMarks)));
        chartHighest.setValues(valueHighest);

        Collection<FitChartValue> valueAverage = new ArrayList<>(); // Average Marks
        valueAverage.add(new FitChartValue((float) ((averageMarks / maxMarks) * 100),
                resources.getColor(R.color.colorAverageMarks)));
        chartAverage.setValues(valueAverage);

        Collection<FitChartValue> valueStudent = new ArrayList<>();  // User Marks
        valueStudent.add(new FitChartValue((float) ((studentMarks / maxMarks) * 100),
                ContextCompat.getColor(context, ColorProvider.ColorPrimary(studentUserSubAccountType))));
        chartStudent.setValues(valueStudent);

        Collection<FitChartValue> valuePassing = new ArrayList<>();  // Passing Marks
        valuePassing.add(new FitChartValue((float) ((passingMarks / maxMarks) * 100),
                resources.getColor(R.color.colorPassingMarks)));
        chartPassing.setValues(valuePassing);

        Collection<FitChartValue> valueLowest = new ArrayList<>(); // Lowest
        valueLowest.add(new FitChartValue((float) ((lowestMarks / maxMarks) * 100),
                resources.getColor(R.color.colorLowestMarks)));
        chartLowest.setValues(valueLowest);

        if (resultIsFinal > 0) {
            editTextMarks.setText(studentMarks);

            if (studentMarks >= passingMarks) {
                textViewResult.setText("Exam result - " + studentFirstName + " has PASSED");
                textViewResult.setTextColor(ContextCompat.getColor(context,
                        R.color.colorHighestMarks));
            } else {
                textViewResult.setText("Exam result - " + studentFirstName + " has FAILED");
                textViewResult.setTextColor(ContextCompat.getColor(context,
                        R.color.colorLowestMarks));
            }

            if (textViewStudentRank != null) {
                textViewStudentRank.setVisibility(VISIBLE);
                textViewStudentRank.setText("Rank - " + studentRank);
                textViewStudentRank.setTextColor(ContextCompat.getColor(context,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        } else {
            if (textViewStudentRank != null) {
                textViewStudentRank.setVisibility(GONE);
            }
            textViewResult.setText("Exam result - Pending");
            textViewResult.setTextColor(ContextCompat.getColor(context,
                    R.color.ColorPrimaryText));
        }


        if (teacherHasCommented > 0) {
            AnimationHelper.expand(linearLayoutTeacherComment);
            if (textViewTeacherCommentTag != null) {
                textViewTeacherCommentTag.setText("Teacher's comment");
            }

            editTextCommentTitle.setText(teacherCommentTitle);
            editTextCommentDescription.setText(teacherCommentDescription);
        } else {
            AnimationHelper.collapse(linearLayoutTeacherComment);
            if (textViewTeacherCommentTag != null) {
                textViewTeacherCommentTag.setText("Teacher has not yet commented");
            }
        }
        
        if (questionPaperLinkUploaded > 0) {
            buttonViewQuestionPaperLink.setVisibility(VISIBLE);
            buttonViewQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                    intentThinktek.putExtra("URL", questionPaperLink);
                    startActivity(intentThinktek);
                }
            });
        } else {
            buttonViewQuestionPaperLink.setVisibility(GONE);
        }

        if (solutionPaperLinkUploaded > 0) {
            buttonViewSolutionPaperLink.setVisibility(VISIBLE);
            buttonViewSolutionPaperLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                    intentThinktek.putExtra("URL", solutionPaperLink);
                    startActivity(intentThinktek);
                }
            });
        } else {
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
                            ActivityCompat.requestPermissions(CreateEditViewExamPracticeResultStudentActivity.this,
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
