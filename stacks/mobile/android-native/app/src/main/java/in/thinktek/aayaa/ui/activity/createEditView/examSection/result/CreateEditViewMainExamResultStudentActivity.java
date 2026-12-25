package in.thinktek.aayaa.ui.activity.createEditView.examSection.result;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_GET_INDIVIDUAL_MAIN_EXAM_RESULT;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_TEACHER_EXAM_COMMENT;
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

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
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
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamResultModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualMainExamResultMainObjectModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualMainExamResultObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.WebActivity;

public class CreateEditViewMainExamResultStudentActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewMainExamResultStudentActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private ScrollView scrollView;
    private boolean changesMade = false, canMakeChanges = false;
    private String activityTitle;
    private ProgressDialog progressDialog;

    String studentRollNumber = "", studentImageLink = "",studentUserSubAccountType = "",
            studentAbb = "",studentFirstName = "", studentLastName = "",
    studentRank = "",classTeacherName = "",classTeacherImageLink = "",classTeacherAbb = "",
            classTeacherCommentTitle = "",classTeacherCommentDescription = "",
            mainResultStudentEvaluationInWords = "";
    int examMainResultId = 0, canEdit = 0, classTeacherHasCommented = 0,
            studentHasImage = 0,resultIsFinal = 0,numberOfSubjects = 0,
            subjectSelected = 0,classTeacherHasImage = 0;
    double overallPercentage = 0.0, passingPercentage = 0.0,
            mainResultHighestPercentage = 0.0,mainResultAveragePercentage = 0.0,
            mainResultExpectedPercentage = 0.0,mainResultLowestPercentage = 0.0;

    LinearLayout linearLayout;

    CardView cardViewResult;
    LinearLayout linearLayoutMain;
    LinearLayout linearLayoutMainContent;
    RelativeLayout relativeLayoutStudentPicMain;
    RelativeLayout relativeLayoutStudentPic;
    CircleImageView circleImageViewStudentPic;
    RelativeLayout relativeLayoutOuterTextViewStudentAbb;
    RelativeLayout relativeLayoutInnerTextViewStudentAbb;
    TextView textViewStudentAbb;
    RelativeLayout relativeLayoutRollNumber;
    TextView textViewRollNumber;

    TextView textViewStudentName;
    TextView textViewResultIsFinal;
    TextView textViewTeacherHasCommented;

    TextView textViewTitleStudentMainOverallPercentage;
    TextView textViewTitleStudentOverallRank;
    TextView textViewResult;

    RelativeLayout relativeLayoutResultCharts;
    FrameLayout frameLayoutResultCharts;
    FitChart chartHighest;
    FitChart chartAverage;
    FitChart chartStudent;
    FitChart chartExpected;
    FitChart chartPassing;
    FitChart chartLowest;
    TextView textViewChartHighest;
    TextView textViewChartAverage;
    TextView textViewChartStudent;
    TextView textViewChartExpected;
    TextView textViewChartPassing;
    TextView textViewChartLowest;

    TextView textViewSubjectResult;
    TextView textViewSubjectRank;
    TextView textViewChartFooter;
    
    LinearLayout linearLayoutLegendMain;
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

    CardView cardViewOverall;
    LinearLayout linearLayoutOverall;
    FrameLayout frameLayoutHeaderOverall;
    TextView textViewHeaderOverall;
    FrameLayout frameLayoutOverall;
    TextView textViewOverall;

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

    LinearLayout linearLayoutRowOne;
    CardView cardViewSubjectOne;
    LinearLayout linearLayoutSubjectOne;
    FrameLayout frameLayoutHeaderSubjectOne;
    TextView textViewHeaderSubjectOne;
    FrameLayout frameLayoutSubjectOne;
    TextView textViewMarksSubjectOne;

    CardView cardViewSubjectTwo;
    LinearLayout linearLayoutSubjectTwo;
    FrameLayout frameLayoutHeaderSubjectTwo;
    TextView textViewHeaderSubjectTwo;
    FrameLayout frameLayoutSubjectTwo;
    TextView textViewMarksSubjectTwo;

    CardView cardViewSubjectThree;
    LinearLayout linearLayoutSubjectThree;
    FrameLayout frameLayoutHeaderSubjectThree;
    TextView textViewHeaderSubjectThree;
    FrameLayout frameLayoutSubjectThree;
    TextView textViewMarksSubjectThree;

    CardView cardViewSubjectFour;
    LinearLayout linearLayoutSubjectFour;
    FrameLayout frameLayoutHeaderSubjectFour;
    TextView textViewHeaderSubjectFour;
    FrameLayout frameLayoutSubjectFour;
    TextView textViewMarksSubjectFour;

    
    LinearLayout linearLayoutRowTwo;
    CardView cardViewSubjectFive;
    LinearLayout linearLayoutSubjectFive;
    FrameLayout frameLayoutHeaderSubjectFive;
    TextView textViewHeaderSubjectFive;
    FrameLayout frameLayoutSubjectFive;
    TextView textViewMarksSubjectFive;

    CardView cardViewSubjectSix;
    LinearLayout linearLayoutSubjectSix;
    FrameLayout frameLayoutHeaderSubjectSix;
    TextView textViewHeaderSubjectSix;
    FrameLayout frameLayoutSubjectSix;
    TextView textViewMarksSubjectSix;

    CardView cardViewSubjectSeven;
    LinearLayout linearLayoutSubjectSeven;
    FrameLayout frameLayoutHeaderSubjectSeven;
    TextView textViewHeaderSubjectSeven;
    FrameLayout frameLayoutSubjectSeven;
    TextView textViewMarksSubjectSeven;

    CardView cardViewSubjectEight;
    LinearLayout linearLayoutSubjectEight;
    FrameLayout frameLayoutHeaderSubjectEight;
    TextView textViewHeaderSubjectEight;
    FrameLayout frameLayoutSubjectEight;
    TextView textViewMarksSubjectEight;


    LinearLayout linearLayoutRowThree;
    CardView cardViewSubjectNine;
    LinearLayout linearLayoutSubjectNine;
    FrameLayout frameLayoutHeaderSubjectNine;
    TextView textViewHeaderSubjectNine;
    FrameLayout frameLayoutSubjectNine;
    TextView textViewMarksSubjectNine;

    CardView cardViewSubjectTen;
    LinearLayout linearLayoutSubjectTen;
    FrameLayout frameLayoutHeaderSubjectTen;
    TextView textViewHeaderSubjectTen;
    FrameLayout frameLayoutSubjectTen;
    TextView textViewMarksSubjectTen;

    CardView cardViewSubjectEleven;
    LinearLayout linearLayoutSubjectEleven;
    FrameLayout frameLayoutHeaderSubjectEleven;
    TextView textViewHeaderSubjectEleven;
    FrameLayout frameLayoutSubjectEleven;
    TextView textViewMarksSubjectEleven;

    CardView cardViewSubjectTwelve;
    LinearLayout linearLayoutSubjectTwelve;
    FrameLayout frameLayoutHeaderSubjectTwelve;
    TextView textViewHeaderSubjectTwelve;
    FrameLayout frameLayoutSubjectTwelve;
    TextView textViewMarksSubjectTwelve;

    CardView cardViewDetails;
    LinearLayout linearLayoutMainTeacherComment;
    TextView textViewTeachersCommentTag;
    LinearLayout linearLayoutTeacherComment;
    LinearLayout linearLayoutTeacher;
    RelativeLayout relativeLayoutCircleMainTeacher;
    RelativeLayout relativeLayoutCircleSubMainTeacher;
    RelativeLayout relativeLayoutCircleImageViewPicTeacher;
    CircleImageView circleImageViewPicTeacher;
    RelativeLayout relativeLayoutTextViewAbbTeacher;
    RelativeLayout relativeLayoutInnerTextViewAbbTeacher;
    TextView textViewAbbTeacher;
    TextView textViewTeacherName;
    TextView textViewTeacherDescription;

    TextInputLayout textInputLayoutCommentTitle;
    EditText editTextCommentTitle;
    TextInputLayout textInputLayoutCommentDescription;
    EditText editTextCommentDescription;
    Button buttonAnswerPaperLink;
    Button buttonSolutionPaperLink;
    Button buttonQuestionPaperLink;

    IndividualExamResultModel individualExamResultModel;
    List<IndividualExamResultModel> listOfIndividualExamResultModel;
    IndividualMainExamResultObjectModel individualMainExamResultObjectModel;
    IndividualMainExamResultMainObjectModel individualMainExamResultMainObjectModel;
    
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

        setContentView(R.layout.activity_create_edit_main_exam_results_student);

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

        cardViewResult = findViewById(R.id.card_view_result);
        linearLayoutMain = findViewById(R.id.linear_layout_main);
        linearLayoutMainContent = findViewById(R.id.linear_layout_main_content);
        relativeLayoutStudentPicMain = findViewById(R.id.relative_layout_student_pic_main);
        relativeLayoutStudentPic = findViewById(R.id.relative_layout_student_pic);
        circleImageViewStudentPic = findViewById(R.id.circle_image_view_student_pic);
        relativeLayoutOuterTextViewStudentAbb = findViewById(R.id.relative_layout_outer_text_view_student_abb);
        relativeLayoutInnerTextViewStudentAbb = findViewById(R.id.relative_layout_inner_text_view_student_abb);
        textViewStudentAbb = findViewById(R.id.text_view_student_abb);
        relativeLayoutRollNumber = findViewById(R.id.relative_layout_roll_number);
        textViewRollNumber = findViewById(R.id.text_view_roll_number);

        textViewStudentName = findViewById(R.id.text_view_student_name);
        textViewResultIsFinal = findViewById(R.id.text_view_result_is_final);
        textViewTeacherHasCommented = findViewById(R.id.text_view_teacher_has_commented);

        textViewTitleStudentMainOverallPercentage = findViewById(R.id.text_view_title_student_main_overall_percentage);
        textViewTitleStudentOverallRank = findViewById(R.id.text_view_title_student_overall_rank);
        textViewResult = findViewById(R.id.text_view_result);

        relativeLayoutResultCharts = findViewById(R.id.relative_layout_result_charts);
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

        textViewSubjectResult = findViewById(R.id.text_view_subject_result);
        textViewSubjectRank = findViewById(R.id.text_view_subject_rank);
        textViewChartFooter = findViewById(R.id.text_view_chart_footer);

        linearLayoutLegendMain = findViewById(R.id.linear_layout_legend_main);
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

        cardViewOverall = findViewById(R.id.card_view_overall);
        linearLayoutOverall = findViewById(R.id.linear_layout_overall);
        frameLayoutHeaderOverall = findViewById(R.id.frame_layout_header_overall);
        textViewHeaderOverall = findViewById(R.id.text_view_header_overall);
        frameLayoutOverall = findViewById(R.id.frame_layout_overall);
        textViewOverall = findViewById(R.id.text_view_overall);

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

        linearLayoutRowOne = findViewById(R.id.linear_layout_row_one);
        cardViewSubjectOne = findViewById(R.id.card_view_subject_one);
        linearLayoutSubjectOne = findViewById(R.id.linear_layout_subject_one);
        frameLayoutHeaderSubjectOne = findViewById(R.id.frame_layout_header_subject_one);
        textViewHeaderSubjectOne = findViewById(R.id.text_view_header_subject_one);
        frameLayoutSubjectOne = findViewById(R.id.frame_layout_subject_one);
        textViewMarksSubjectOne = findViewById(R.id.text_view_marks_subject_one);

        cardViewSubjectTwo = findViewById(R.id.card_view_subject_two);
        linearLayoutSubjectTwo = findViewById(R.id.linear_layout_subject_two);
        frameLayoutHeaderSubjectTwo = findViewById(R.id.frame_layout_header_subject_two);
        textViewHeaderSubjectTwo = findViewById(R.id.text_view_header_subject_two);
        frameLayoutSubjectTwo = findViewById(R.id.frame_layout_subject_two);
        textViewMarksSubjectTwo = findViewById(R.id.text_view_marks_subject_two);

        cardViewSubjectThree = findViewById(R.id.card_view_subject_three);
        linearLayoutSubjectThree = findViewById(R.id.linear_layout_subject_three);
        frameLayoutHeaderSubjectThree = findViewById(R.id.frame_layout_header_subject_three);
        textViewHeaderSubjectThree = findViewById(R.id.text_view_header_subject_three);
        frameLayoutSubjectThree = findViewById(R.id.frame_layout_subject_three);
        textViewMarksSubjectThree = findViewById(R.id.text_view_marks_subject_three);

        cardViewSubjectFour = findViewById(R.id.card_view_subject_four);
        linearLayoutSubjectFour = findViewById(R.id.linear_layout_subject_four);
        frameLayoutHeaderSubjectFour = findViewById(R.id.frame_layout_header_subject_four);
        textViewHeaderSubjectFour = findViewById(R.id.text_view_header_subject_four);
        frameLayoutSubjectFour = findViewById(R.id.frame_layout_subject_four);
        textViewMarksSubjectFour = findViewById(R.id.text_view_marks_subject_four);

        linearLayoutRowTwo = findViewById(R.id.linear_layout_row_two);
        cardViewSubjectFive = findViewById(R.id.card_view_subject_five);
        linearLayoutSubjectFive = findViewById(R.id.linear_layout_subject_five);
        frameLayoutHeaderSubjectFive = findViewById(R.id.frame_layout_header_subject_five);
        textViewHeaderSubjectFive = findViewById(R.id.text_view_header_subject_five);
        frameLayoutSubjectFive = findViewById(R.id.frame_layout_subject_five);
        textViewMarksSubjectFive = findViewById(R.id.text_view_marks_subject_five);

        cardViewSubjectSix = findViewById(R.id.card_view_subject_six);
        linearLayoutSubjectSix = findViewById(R.id.linear_layout_subject_six);
        frameLayoutHeaderSubjectSix = findViewById(R.id.frame_layout_header_subject_six);
        textViewHeaderSubjectSix = findViewById(R.id.text_view_header_subject_six);
        frameLayoutSubjectSix = findViewById(R.id.frame_layout_subject_six);
        textViewMarksSubjectSix = findViewById(R.id.text_view_marks_subject_six);

        cardViewSubjectSeven = findViewById(R.id.card_view_subject_seven);
        linearLayoutSubjectSeven = findViewById(R.id.linear_layout_subject_seven);
        frameLayoutHeaderSubjectSeven = findViewById(R.id.frame_layout_header_subject_seven);
        textViewHeaderSubjectSeven = findViewById(R.id.text_view_header_subject_seven);
        frameLayoutSubjectSeven = findViewById(R.id.frame_layout_subject_seven);
        textViewMarksSubjectSeven = findViewById(R.id.text_view_marks_subject_seven);

        cardViewSubjectEight = findViewById(R.id.card_view_subject_eight);
        linearLayoutSubjectEight = findViewById(R.id.linear_layout_subject_eight);
        frameLayoutHeaderSubjectEight = findViewById(R.id.frame_layout_header_subject_eight);
        textViewHeaderSubjectEight = findViewById(R.id.text_view_header_subject_eight);
        frameLayoutSubjectEight = findViewById(R.id.frame_layout_subject_eight);
        textViewMarksSubjectEight = findViewById(R.id.text_view_marks_subject_eight);

        linearLayoutRowThree = findViewById(R.id.linear_layout_row_three);
        cardViewSubjectNine = findViewById(R.id.card_view_subject_nine);
        linearLayoutSubjectNine = findViewById(R.id.linear_layout_subject_nine);
        frameLayoutHeaderSubjectNine = findViewById(R.id.frame_layout_header_subject_nine);
        textViewHeaderSubjectNine = findViewById(R.id.text_view_header_subject_nine);
        frameLayoutSubjectNine = findViewById(R.id.frame_layout_subject_nine);
        textViewMarksSubjectNine = findViewById(R.id.text_view_marks_subject_nine);

        cardViewSubjectTen = findViewById(R.id.card_view_subject_ten);
        linearLayoutSubjectTen = findViewById(R.id.linear_layout_subject_ten);
        frameLayoutHeaderSubjectTen = findViewById(R.id.frame_layout_header_subject_ten);
        textViewHeaderSubjectTen = findViewById(R.id.text_view_header_subject_ten);
        frameLayoutSubjectTen = findViewById(R.id.frame_layout_subject_ten);
        textViewMarksSubjectTen = findViewById(R.id.text_view_marks_subject_ten);

        cardViewSubjectEleven = findViewById(R.id.card_view_subject_eleven);
        linearLayoutSubjectEleven = findViewById(R.id.linear_layout_subject_eleven);
        frameLayoutHeaderSubjectEleven = findViewById(R.id.frame_layout_header_subject_eleven);
        textViewHeaderSubjectEleven = findViewById(R.id.text_view_header_subject_eleven);
        frameLayoutSubjectEleven = findViewById(R.id.frame_layout_subject_eleven);
        textViewMarksSubjectEleven = findViewById(R.id.text_view_marks_subject_eleven);

        cardViewSubjectTwelve = findViewById(R.id.card_view_subject_twelve);
        linearLayoutSubjectTwelve = findViewById(R.id.linear_layout_subject_twelve);
        frameLayoutHeaderSubjectTwelve = findViewById(R.id.frame_layout_header_subject_twelve);
        textViewHeaderSubjectTwelve = findViewById(R.id.text_view_header_subject_twelve);
        frameLayoutSubjectTwelve = findViewById(R.id.frame_layout_subject_twelve);
        textViewMarksSubjectTwelve = findViewById(R.id.text_view_marks_subject_twelve);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutMainTeacherComment = findViewById(R.id.linear_layout_main_teacher_comment);
        textViewTeachersCommentTag = findViewById(R.id.text_view_teachers_comment_tag);
        linearLayoutTeacherComment = findViewById(R.id.linear_layout_teacher_comment);
        linearLayoutTeacher = findViewById(R.id.linear_layout_teacher);
        relativeLayoutCircleMainTeacher = findViewById(R.id.relative_layout_circle_main_teacher);
        relativeLayoutCircleSubMainTeacher = findViewById(R.id.relative_layout_circle_sub_main_teacher);
        relativeLayoutCircleImageViewPicTeacher = findViewById(R.id.relative_layout_circle_image_view_pic_teacher);
        circleImageViewPicTeacher = findViewById(R.id.circle_image_view_pic_teacher);
        relativeLayoutTextViewAbbTeacher = findViewById(R.id.relative_layout_text_view_abb_teacher);
        relativeLayoutInnerTextViewAbbTeacher = findViewById(R.id.relative_layout_inner_text_view_abb_teacher);
        textViewAbbTeacher = findViewById(R.id.text_view_abb_teacher);
        textViewTeacherName = findViewById(R.id.text_view_teacher_name);
        textViewTeacherDescription = findViewById(R.id.text_view_teacher_description);

        textInputLayoutCommentTitle = findViewById(R.id.text_input_layout_comment_title);
        editTextCommentTitle = findViewById(R.id.edit_text_comment_title);
        textInputLayoutCommentDescription = findViewById(R.id.text_input_layout_comment_description);
        editTextCommentDescription = findViewById(R.id.edit_text_comment_description);
        buttonAnswerPaperLink = findViewById(R.id.button_answer_paper_link);
        buttonSolutionPaperLink = findViewById(R.id.button_solution_paper_link);
        buttonQuestionPaperLink = findViewById(R.id.button_question_paper_link);
        
        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        /*Manage intents here*/
        canEdit = getIntent().getIntExtra("can_edit",0);
        if(canEdit > 0){
            changesMade = true;
            canMakeChanges = true;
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
        textViewStudentAbb.setTypeface(mTypefaceHeading);
        textViewStudentAbb.setTextColor(ContextCompat.getColor(textViewStudentAbb.getContext(),
                R.color.ColorWhite));
        textViewRollNumber.setTypeface(mTypefaceHeading);
        textViewRollNumber.setTextColor(ContextCompat.getColor(textViewRollNumber.getContext(),
                R.color.ColorWhite));

        textViewStudentName.setTypeface(mTypefaceHeading);
        textViewResultIsFinal.setTypeface(mTypefaceSubHeading);
        textViewResultIsFinal.setTextColor(ContextCompat.getColor(textViewResultIsFinal.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewTeacherHasCommented.setTypeface(mTypefaceSubHeading);
        textViewTeacherHasCommented.setTextColor(ContextCompat.getColor(textViewTeacherHasCommented.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewTitleStudentMainOverallPercentage.setTypeface(mTypefaceHeading);
        textViewTitleStudentOverallRank.setTypeface(mTypefaceHeading);
        textViewResult.setTypeface(mTypefaceHeading);

        chartHighest.setMinValue(0f);
        chartHighest.setMaxValue(100f);

        chartAverage.setMinValue(0f);
        chartAverage.setMaxValue(100f);

        chartStudent.setMinValue(0f);
        chartStudent.setMaxValue(100f);

        chartPassing.setMinValue(0f);
        chartPassing.setMaxValue(100f);

        chartExpected.setMinValue(0f);
        chartExpected.setMaxValue(100f);

        chartLowest.setMinValue(0f);
        chartLowest.setMaxValue(100f);

        textViewChartHighest.setTypeface(mTypefaceSubHeading);
        textViewChartHighest.setTextColor(ContextCompat.getColor(this, R.color.colorHighestMarks));

        textViewChartAverage.setTypeface(mTypefaceSubHeading);
        textViewChartAverage.setTextColor(ContextCompat.getColor(this, R.color.colorAverageMarks));

        textViewChartStudent.setTypeface(mTypefaceHeading);
        textViewChartStudent.setTextColor(ContextCompat.getColor(this, R.color.StudentMaleColorPrimary));

        textViewChartPassing.setTypeface(mTypefaceHeading);
        textViewChartPassing.setTextColor(ContextCompat.getColor(this, R.color.MainColorPrimary));

        textViewChartExpected.setTypeface(mTypefaceSubHeading);
        textViewChartExpected.setTextColor(ContextCompat.getColor(this, R.color.TeacherColorPrimary));

        textViewChartLowest.setTypeface(mTypefaceSubHeading);
        textViewChartLowest.setTextColor(ContextCompat.getColor(this, R.color.colorLowestMarks));

        textViewSubjectResult.setTypeface(mTypefaceSubHeading);
        textViewSubjectResult.setTextColor(ContextCompat.getColor(textViewSubjectResult.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewSubjectRank.setTypeface(mTypefaceHeading);

        textViewChartFooter.setTypeface(mTypefaceSubHeading);
        textViewChartFooter.setTextColor(ContextCompat.getColor(textViewChartFooter.getContext(),
                ColorProvider.ColorSecondaryText()));


        cardViewLegendLeft.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewLegendUser.setTypeface(mTypefaceSubHeading);
        textViewLegendUser.setTextColor(ContextCompat.getColor(this, R.color.StudentMaleColorPrimary));
        textViewLegendUser.setText(studentFirstName+" "+studentLastName);

        textViewLegendAverage.setTypeface(mTypefaceSubHeading);
        textViewLegendAverage.setTextColor(ContextCompat.getColor(this, R.color.colorAverageMarks));
        textViewLegendAverage.setText("Average");

        textViewLegendPassing.setTypeface(mTypefaceSubHeading);
        textViewLegendPassing.setTextColor(ContextCompat.getColor(this, R.color.colorPassingMarks));
        textViewLegendPassing.setText("Passing");


        cardViewOverall.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderOverall.setText("Overall");
        textViewHeaderOverall.setTypeface(mTypefaceSubHeading);
        textViewHeaderOverall.setTextColor(ContextCompat.getColor(textViewHeaderOverall.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderOverall.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewOverall.setTypeface(mTypefaceHeading);
        textViewOverall.setTextColor(ContextCompat.getColor(textViewOverall.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewOverall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                subjectSelected = 0;
                setChartAndComments(view.getContext());
            }
        });


        cardViewLegendRight.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewLegendHighest.setTypeface(mTypefaceSubHeading);
        textViewLegendHighest.setTextColor(ContextCompat.getColor(this, R.color.colorHighestMarks));
        textViewLegendHighest.setText("Highest");

        textViewLegendLowest.setTypeface(mTypefaceSubHeading);
        textViewLegendLowest.setTextColor(ContextCompat.getColor(this, R.color.colorLowestMarks));
        textViewLegendLowest.setText("Lowest");

        textViewLegendExpected.setTypeface(mTypefaceSubHeading);
        textViewLegendExpected.setTextColor(ContextCompat.getColor(this, R.color.TeacherColorPrimary));
        textViewLegendExpected.setText("Expected");


        cardViewSubjectOne.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectOne.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectOne.setTextColor(ContextCompat.getColor(textViewHeaderSubjectOne.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectOne.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectOne.setTypeface(mTypefaceHeading);
        textViewMarksSubjectOne.setTextColor(ContextCompat.getColor(textViewMarksSubjectOne.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 1){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 1;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectTwo.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectTwo.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectTwo.setTextColor(ContextCompat.getColor(textViewHeaderSubjectTwo.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectTwo.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectTwo.setTypeface(mTypefaceHeading);
        textViewMarksSubjectTwo.setTextColor(ContextCompat.getColor(textViewMarksSubjectTwo.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 2){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 2;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectThree.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectThree.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectThree.setTextColor(ContextCompat.getColor(textViewHeaderSubjectThree.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectThree.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectThree.setTypeface(mTypefaceHeading);
        textViewMarksSubjectThree.setTextColor(ContextCompat.getColor(textViewMarksSubjectThree.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectThree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 3){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 3;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectFour.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectFour.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectFour.setTextColor(ContextCompat.getColor(textViewHeaderSubjectFour.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectFour.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectFour.setTypeface(mTypefaceHeading);
        textViewMarksSubjectFour.setTextColor(ContextCompat.getColor(textViewMarksSubjectFour.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectFour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 4){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 4;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectFive.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectFive.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectFive.setTextColor(ContextCompat.getColor(textViewHeaderSubjectFive.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectFive.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectFive.setTypeface(mTypefaceHeading);
        textViewMarksSubjectFive.setTextColor(ContextCompat.getColor(textViewMarksSubjectFive.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectFive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 5){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 5;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectSix.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectSix.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectSix.setTextColor(ContextCompat.getColor(textViewHeaderSubjectSix.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectSix.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectSix.setTypeface(mTypefaceHeading);
        textViewMarksSubjectSix.setTextColor(ContextCompat.getColor(textViewMarksSubjectSix.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectSix.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 6){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 6;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectSeven.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectSeven.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectSeven.setTextColor(ContextCompat.getColor(textViewHeaderSubjectSeven.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectSeven.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectSeven.setTypeface(mTypefaceHeading);
        textViewMarksSubjectSeven.setTextColor(ContextCompat.getColor(textViewMarksSubjectSeven.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectSeven.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 7){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 7;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectEight.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectEight.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectEight.setTextColor(ContextCompat.getColor(textViewHeaderSubjectEight.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectEight.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectEight.setTypeface(mTypefaceHeading);
        textViewMarksSubjectEight.setTextColor(ContextCompat.getColor(textViewMarksSubjectEight.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectEight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 8){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 8;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectNine.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectNine.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectNine.setTextColor(ContextCompat.getColor(textViewHeaderSubjectNine.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectNine.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectNine.setTypeface(mTypefaceHeading);
        textViewMarksSubjectNine.setTextColor(ContextCompat.getColor(textViewMarksSubjectNine.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectNine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 9){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 9;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectTen.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectTen.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectTen.setTextColor(ContextCompat.getColor(textViewHeaderSubjectTen.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectTen.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectTen.setTypeface(mTypefaceHeading);
        textViewMarksSubjectTen.setTextColor(ContextCompat.getColor(textViewMarksSubjectTen.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectTen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 10){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 10;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectEleven.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectEleven.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectEleven.setTextColor(ContextCompat.getColor(textViewHeaderSubjectEleven.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectEleven.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectEleven.setTypeface(mTypefaceHeading);
        textViewMarksSubjectEleven.setTextColor(ContextCompat.getColor(textViewMarksSubjectEleven.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectEleven.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 11){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 11;
                    setChartAndComments(view.getContext());
                }
            }
        });

        cardViewSubjectTwelve.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHeaderSubjectTwelve.setTypeface(mTypefaceSubHeading);
        textViewHeaderSubjectTwelve.setTextColor(ContextCompat.getColor(textViewHeaderSubjectTwelve.getContext(),
                R.color.ColorWhite));
        frameLayoutHeaderSubjectTwelve.setBackgroundColor(ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
        textViewMarksSubjectTwelve.setTypeface(mTypefaceHeading);
        textViewMarksSubjectTwelve.setTextColor(ContextCompat.getColor(textViewMarksSubjectTwelve.getContext(),
                ColorProvider.ColorPrimaryText()));
        cardViewSubjectTwelve.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(subjectSelected == 12){
                    individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamResultStudentActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", studentFirstName+"'s result of exam "
                            +individualExamResultModel.getExamTitle());
                    launchNewIntent.putExtra("exam_result_id", individualExamResultModel.getExamResultId());
                    launchNewIntent.putExtra("can_edit", canEdit);
                    view.getContext().startActivity(launchNewIntent);
                }else{
                    subjectSelected = 12;
                    setChartAndComments(view.getContext());
                }
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if(classTeacherHasCommented > 0){
            AnimationHelper.expand(linearLayoutTeacherComment);
            textViewTeachersCommentTag.setText("Class teacher's comment");
        }else{
            AnimationHelper.collapse(linearLayoutTeacherComment);
            textViewTeachersCommentTag.setText("Class teacher has not yet commented");
        }

        textViewTeachersCommentTag.setTypeface(mTypefaceSubHeading);
        textViewTeachersCommentTag.setTextColor(ContextCompat.getColor(textViewTeachersCommentTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewAbbTeacher.setTypeface(mTypefaceHeading);
        textViewAbbTeacher.setTextColor(ContextCompat.getColor(textViewAbbTeacher.getContext(), R.color.ColorWhite));

        textViewTeacherName.setTypeface(mTypefaceHeading);
        textViewTeacherName.setTextColor(ContextCompat.getColor(textViewTeacherName.getContext(), R.color.TeacherColorPrimary));

        textViewTeacherDescription.setTypeface(mTypefaceSubHeading);
        textViewTeacherDescription.setTextColor(ContextCompat.getColor(textViewTeacherDescription.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutCommentTitle.setCounterEnabled(true);
        textInputLayoutCommentTitle.setErrorEnabled(true);
        textInputLayoutCommentTitle.setCounterMaxLength(250);
        textInputLayoutCommentTitle.setTypeface(mTypefaceHeading);

        editTextCommentTitle.setTypeface(mTypefaceSubHeading);
        editTextCommentTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCommentTitle.setHint("");
            editTextCommentTitle.setHint("Comment title");
            editTextCommentTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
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

        buttonAnswerPaperLink.setText("Answer paper");
        buttonAnswerPaperLink.setVisibility(GONE);
        buttonAnswerPaperLink.setTypeface(mTypefaceHeading);
        buttonAnswerPaperLink.setBackgroundColor(ContextCompat.getColor(buttonAnswerPaperLink.getContext(),
                R.color.StudentMaleColorPrimary));
        buttonAnswerPaperLink.setTextColor(ContextCompat.getColor(buttonAnswerPaperLink.getContext(),
                R.color.ColorWhite));

        buttonSolutionPaperLink.setText("Solution paper");
        buttonSolutionPaperLink.setVisibility(GONE);
        buttonSolutionPaperLink.setTypeface(mTypefaceHeading);
        buttonSolutionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonSolutionPaperLink.getContext(),
                R.color.GuestColorAccent));
        buttonSolutionPaperLink.setTextColor(ContextCompat.getColor(buttonSolutionPaperLink.getContext(),
                R.color.ColorWhite));

        buttonQuestionPaperLink.setText("Question paper");
        buttonSolutionPaperLink.setVisibility(GONE);
        buttonQuestionPaperLink.setTypeface(mTypefaceHeading);
        buttonQuestionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonQuestionPaperLink.getContext(),
                R.color.ColorButtonSelect));
        buttonQuestionPaperLink.setTextColor(ContextCompat.getColor(buttonQuestionPaperLink.getContext(),
                R.color.ColorWhite));

        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(canEdit > 0){
                    if(changesMade){
                        if (editTextCommentTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Comment title cannot be blank", "alert");
                        } else if (editTextCommentTitle.getText().toString().length() > 250) {
                            setSnackbar("Comment title cannot be more than 250 characters", "alert");
                        } else if (editTextCommentDescription.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Comment description cannot be blank", "alert");
                        } else if (editTextCommentDescription.getText().toString().length() > 500) {
                            setSnackbar("Comment description cannot be more than 500 characters", "alert");
                        } else {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewMainExamResultStudentActivity.this);
                                progressDialog.setMessage("Sending ....");
                                progressDialog.setTitle("Commenting");
                                
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                
                                classTeacherCommentTitle = editTextCommentTitle.getText().toString();
                                classTeacherCommentDescription = editTextCommentDescription.getText().toString();

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = URL_API + RESULT_TEACHER_EXAM_COMMENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response RESULT_TEACHER_EXAM_COMMENT " + response);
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
                                                        setSnackbar("Comment left successfully !", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to leave comment. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to leave comment. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to leave comment. Please try again", "alert");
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


                                            params.put("is_main_exam", String.valueOf(1));
                                            params.put("title", classTeacherCommentTitle);
                                            params.put("description", classTeacherCommentDescription);
                                            params.put("id", String.valueOf(examMainResultId));

                                            Log.d(TAG, "is_main_exam " + String.valueOf(1));
                                            Log.d(TAG, "title " + classTeacherCommentTitle);
                                            Log.d(TAG, "description " + classTeacherCommentDescription);
                                            Log.d(TAG, "id " + String.valueOf(examMainResultId));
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
                                            Log.d(TAG, "Response RESULT_TEACHER_EXAM_COMMENT " + response);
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
                                                        setSnackbar("Comment left successfully !", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to leave comment. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to leave comment. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to leave comment. Please try again", "alert");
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


                                            params.put("is_main_exam", String.valueOf(1));
                                            params.put("title", classTeacherCommentTitle);
                                            params.put("description", classTeacherCommentDescription);
                                            params.put("id", String.valueOf(examMainResultId));

                                            Log.d(TAG, "is_main_exam " + String.valueOf(1));
                                            Log.d(TAG, "title " + classTeacherCommentTitle);
                                            Log.d(TAG, "description " + classTeacherCommentDescription);
                                            Log.d(TAG, "id " + String.valueOf(examMainResultId));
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
                    }else{
                        finish();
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
                if (canMakeChanges) {
                    canMakeChanges = false;
                    setSnackbar("Editing disabled", "info");
                } else {
                    canMakeChanges = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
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
                    if(canEdit > 0){
                        fabEdit.setVisibility(VISIBLE);
                    }else{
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

    public void setChartAndComments(final Context context){
        if(subjectSelected == 0){
            if(canMakeChanges){
                textInputLayoutCommentTitle.setEnabled(true);
                textInputLayoutCommentDescription.setEnabled(true);
                editTextCommentTitle.setEnabled(true);
                editTextCommentDescription.setEnabled(true);
            }else{
                textInputLayoutCommentTitle.setEnabled(false);
                textInputLayoutCommentDescription.setEnabled(false);
                editTextCommentTitle.setEnabled(false);
                editTextCommentDescription.setEnabled(false);
            }

            Resources resources = getResources();
            Collection<FitChartValue> valueHighest = new ArrayList<>();  // Highest
            valueHighest.add(new FitChartValue((float) mainResultHighestPercentage,
                    resources.getColor(R.color.colorHighestMarks)));
            chartHighest.setValues(valueHighest);

            Collection<FitChartValue> valueAverage = new ArrayList<>(); // Average Marks
            valueAverage.add(new FitChartValue((float) mainResultAveragePercentage,
                    resources.getColor(R.color.colorAverageMarks)));
            chartAverage.setValues(valueAverage);

            Collection<FitChartValue> valueStudent = new ArrayList<>();  // User Marks
            valueStudent.add(new FitChartValue((float) overallPercentage,
                    resources.getColor(R.color.StudentMaleColorPrimary)));
            chartStudent.setValues(valueStudent);

            Collection<FitChartValue> valueExpected = new ArrayList<>();  // Expected Marks
            valueExpected.add(new FitChartValue((float) mainResultExpectedPercentage,
                    resources.getColor(R.color.TeacherColorPrimary)));
            chartExpected.setValues(valueExpected);

            Collection<FitChartValue> valuePassing = new ArrayList<>();  // Passing Marks
            valuePassing.add(new FitChartValue((float) passingPercentage,
                    resources.getColor(R.color.colorPassingMarks)));
            chartPassing.setValues(valuePassing);

            Collection<FitChartValue> valueLowest = new ArrayList<>(); // Lowest
            valueLowest.add(new FitChartValue((float) mainResultLowestPercentage,
                    resources.getColor(R.color.colorLowestMarks)));
            chartLowest.setValues(valueLowest);

            textViewTitleStudentMainOverallPercentage.setText("Overall - "+String.valueOf(overallPercentage)+" %");
            textViewTitleStudentMainOverallPercentage.setTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewTitleStudentOverallRank.setText("Rank - "+studentRank);
            textViewTitleStudentOverallRank.setTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if(overallPercentage >= passingPercentage){
                textViewResult.setText("Main exam result - "+studentFirstName+" has PASSED");
                textViewResult.setTextColor(ContextCompat.getColor(context,
                        R.color.colorHighestMarks));
            }else{
                textViewResult.setText("Main exam result - "+studentFirstName+" has FAILED");
                textViewResult.setTextColor(ContextCompat.getColor(context,
                        R.color.colorLowestMarks));
            }

            textViewSubjectResult.setVisibility(GONE);
            textViewSubjectRank.setVisibility(GONE);

            textViewChartFooter.setText("");

            if(overallPercentage > mainResultExpectedPercentage){
                textViewChartFooter.setText(studentFirstName+" has scored more than expected. Performance has been "
                        +mainResultStudentEvaluationInWords+".");
            }else{
                textViewChartFooter.setText(studentFirstName+" has scored less than expected. Performance has been "
                        +mainResultStudentEvaluationInWords+".");
            }

            if(classTeacherHasCommented > 0){
                AnimationHelper.expand(linearLayoutTeacherComment);
                textViewTeachersCommentTag.setText("Class teacher's comment");

                editTextCommentTitle.setText(classTeacherCommentTitle);
                editTextCommentDescription.setText(classTeacherCommentDescription);
            }else{
                AnimationHelper.collapse(linearLayoutTeacherComment);
                textViewTeachersCommentTag.setText("Class teacher has not yet commented");
            }

            buttonAnswerPaperLink.setVisibility(GONE);
            buttonSolutionPaperLink.setVisibility(GONE);
            buttonQuestionPaperLink.setVisibility(GONE);

            textViewTeacherName.setText(classTeacherName);
            textViewTeacherDescription.setText("Class teacher");

            if (classTeacherHasImage > 0) {
                circleImageViewPicTeacher.setVisibility(View.VISIBLE);
                relativeLayoutCircleImageViewPicTeacher.setVisibility(View.VISIBLE);

                relativeLayoutTextViewAbbTeacher.setVisibility(GONE);
                relativeLayoutInnerTextViewAbbTeacher.setVisibility(GONE);
                textViewAbbTeacher.setVisibility(GONE);

                String imageLink = classTeacherImageLink;
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(circleImageViewPicTeacher.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicTeacher);
                    } else {
                        Glide.with(circleImageViewPicTeacher.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicTeacher);
                    }
                } else {
                    Glide.with(circleImageViewPicTeacher.getContext()).clear(
                            circleImageViewPicTeacher.getRootView());
                    circleImageViewPicTeacher.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                circleImageViewPicTeacher.setBorderColor(ContextCompat.getColor(circleImageViewPicTeacher.getContext(),
                        ColorProvider.ColorPrimary("Teacher")));
                circleImageViewPicTeacher.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                circleImageViewPicTeacher.setVisibility(GONE);
                relativeLayoutCircleImageViewPicTeacher.setVisibility(GONE);

                relativeLayoutTextViewAbbTeacher.setVisibility(View.VISIBLE);
                relativeLayoutInnerTextViewAbbTeacher.setVisibility(View.VISIBLE);
                textViewAbbTeacher.setVisibility(View.VISIBLE);

                textViewAbbTeacher.setText(classTeacherAbb);
                textViewAbbTeacher.setTypeface(AppConstants.mTypefaceHeading);
                textViewAbbTeacher.setTextColor(ContextCompat.getColor(textViewAbbTeacher.getContext(), R.color.ColorWhite));
                textViewAbbTeacher.setBackground(ContextCompat.getDrawable(textViewAbbTeacher.getContext(),
                        CircleProvider.ColorPrimary("Teacher")));
                relativeLayoutInnerTextViewAbbTeacher.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewAbbTeacher.getContext(),
                        CircleProvider.ColorDark("Teacher")));
            }
        }else{
            textInputLayoutCommentTitle.setEnabled(false);
            textInputLayoutCommentDescription.setEnabled(false);
            editTextCommentTitle.setEnabled(false);
            editTextCommentDescription.setEnabled(false);

            individualExamResultModel = listOfIndividualExamResultModel.get(subjectSelected - 1);
            if(individualExamResultModel.getResultUploaded() > 0){
                Resources resources = getResources();
                Collection<FitChartValue> valueHighest = new ArrayList<>();  // Highest
                valueHighest.add(new FitChartValue((float) ((individualExamResultModel.getSubjectHighestMarks()/
                        individualExamResultModel.getSubjectMaxMarks())*100),
                        resources.getColor(R.color.colorHighestMarks)));
                chartHighest.setValues(valueHighest);

                Collection<FitChartValue> valueAverage = new ArrayList<>(); // Average Marks
                valueAverage.add(new FitChartValue((float) ((individualExamResultModel.getSubjectAverageMarks()/
                        individualExamResultModel.getSubjectMaxMarks())*100),
                        resources.getColor(R.color.colorAverageMarks)));
                chartAverage.setValues(valueAverage);

                Collection<FitChartValue> valueStudent = new ArrayList<>();  // User Marks
                valueStudent.add(new FitChartValue((float) ((individualExamResultModel.getSubjectStudentMarks()/
                        individualExamResultModel.getSubjectMaxMarks())*100),
                        resources.getColor(R.color.StudentMaleColorPrimary)));
                chartStudent.setValues(valueStudent);

                Collection<FitChartValue> valueExpected = new ArrayList<>();  // Expected Marks
                valueExpected.add(new FitChartValue((float) ((individualExamResultModel.getSubjectExpectedMarks()/
                        individualExamResultModel.getSubjectMaxMarks())*100),
                        resources.getColor(R.color.TeacherColorPrimary)));
                chartExpected.setValues(valueExpected);

                Collection<FitChartValue> valuePassing = new ArrayList<>();  // Passing Marks
                valuePassing.add(new FitChartValue((float) ((individualExamResultModel.getSubjectPassingMarks()/
                        individualExamResultModel.getSubjectMaxMarks())*100),
                        resources.getColor(R.color.colorPassingMarks)));
                chartPassing.setValues(valuePassing);

                Collection<FitChartValue> valueLowest = new ArrayList<>(); // Lowest
                valueLowest.add(new FitChartValue((float) ((individualExamResultModel.getSubjectLowestMarks()/
                        individualExamResultModel.getSubjectMaxMarks())*100),
                        resources.getColor(R.color.colorLowestMarks)));
                chartLowest.setValues(valueLowest);

                textViewSubjectResult.setVisibility(VISIBLE);
                textViewSubjectRank.setVisibility(VISIBLE);

                textViewSubjectRank.setText("Subject rank - "+individualExamResultModel.getStudentRank());
                textViewSubjectRank.setTextColor(ContextCompat.getColor(context,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                textViewChartFooter.setText("");
                if(individualExamResultModel.getSubjectStudentMarks() >
                        individualExamResultModel.getSubjectExpectedMarks()){
                    textViewChartFooter.setText(studentFirstName+" has scored more than expected in this subject. Performance has been "
                            +mainResultStudentEvaluationInWords+".");
                }else{
                    textViewChartFooter.setText(studentFirstName+" has scored less than expected in this subject. Performance has been "
                            +mainResultStudentEvaluationInWords+".");
                }

                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewSubjectResult.setText("Subject result - "+studentFirstName+" has PASSED");
                    textViewSubjectResult.setTextColor(ContextCompat.getColor(context,
                            R.color.colorHighestMarks));
                }else{
                    textViewSubjectResult.setText("Subject result - "+studentFirstName+" has FAILED");
                    textViewSubjectResult.setTextColor(ContextCompat.getColor(context,
                            R.color.colorLowestMarks));
                }

                if(individualExamResultModel.getTeacherHasCommented() > 0){
                    AnimationHelper.expand(linearLayoutTeacherComment);
                    textViewTeachersCommentTag.setText("Subject teacher's comment");

                    editTextCommentTitle.setText(individualExamResultModel.getTeacherCommentTitle());
                    editTextCommentDescription.setText(individualExamResultModel.getTeacherCommentDescription());
                }else{
                    AnimationHelper.collapse(linearLayoutTeacherComment);
                    textViewTeachersCommentTag.setText("Subject teacher has not yet commented");
                }

                if(individualExamResultModel.getSubjectAnswerPaperLinkUploaded() > 0){
                    buttonAnswerPaperLink.setVisibility(VISIBLE);
                    buttonAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                            intentThinktek.putExtra("URL", individualExamResultModel.getSubjectAnswerPaperLink());
                            startActivity(intentThinktek);
                        }
                    });
                }else{
                    buttonAnswerPaperLink.setVisibility(GONE);
                }

                if(individualExamResultModel.getSubjectQuestionPaperLinkUploaded() > 0){
                    buttonQuestionPaperLink.setVisibility(VISIBLE);
                    buttonQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                            intentThinktek.putExtra("URL", individualExamResultModel.getSubjectQuestionPaperLink());
                            startActivity(intentThinktek);
                        }
                    });
                }else{
                    buttonQuestionPaperLink.setVisibility(GONE);
                }

                if(individualExamResultModel.getSubjectSolutionPaperLinkUploaded() > 0){
                    buttonSolutionPaperLink.setVisibility(VISIBLE);
                    buttonSolutionPaperLink.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                            intentThinktek.putExtra("URL", individualExamResultModel.getSubjectSolutionPaperLink());
                            startActivity(intentThinktek);
                        }
                    });
                }else{
                    buttonSolutionPaperLink.setVisibility(GONE);
                }

                textViewTeacherName.setText(individualExamResultModel.getTeacherName());
                textViewTeacherDescription.setText("Subject teacher");

                if (individualExamResultModel.getTeacherHasImage() > 0) {
                    circleImageViewPicTeacher.setVisibility(View.VISIBLE);
                    relativeLayoutCircleImageViewPicTeacher.setVisibility(View.VISIBLE);

                    relativeLayoutTextViewAbbTeacher.setVisibility(GONE);
                    relativeLayoutInnerTextViewAbbTeacher.setVisibility(GONE);
                    textViewAbbTeacher.setVisibility(GONE);

                    String imageLink = individualExamResultModel.getTeacherImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(circleImageViewPicTeacher.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageViewPicTeacher);
                        } else {
                            Glide.with(circleImageViewPicTeacher.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewPicTeacher);
                        }
                    } else {
                        Glide.with(circleImageViewPicTeacher.getContext()).clear(
                                circleImageViewPicTeacher.getRootView());
                        circleImageViewPicTeacher.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    circleImageViewPicTeacher.setBorderColor(ContextCompat.getColor(circleImageViewPicTeacher.getContext(),
                            ColorProvider.ColorPrimary("Teacher")));
                    circleImageViewPicTeacher.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    circleImageViewPicTeacher.setVisibility(GONE);
                    relativeLayoutCircleImageViewPicTeacher.setVisibility(GONE);

                    relativeLayoutTextViewAbbTeacher.setVisibility(View.VISIBLE);
                    relativeLayoutInnerTextViewAbbTeacher.setVisibility(View.VISIBLE);
                    textViewAbbTeacher.setVisibility(View.VISIBLE);

                    textViewAbbTeacher.setText(individualExamResultModel.getTeacherAbb());
                    textViewAbbTeacher.setTypeface(AppConstants.mTypefaceHeading);
                    textViewAbbTeacher.setTextColor(ContextCompat.getColor(textViewAbbTeacher.getContext(), R.color.ColorWhite));
                    textViewAbbTeacher.setBackground(ContextCompat.getDrawable(textViewAbbTeacher.getContext(),
                            CircleProvider.ColorPrimary("Teacher")));
                    relativeLayoutInnerTextViewAbbTeacher.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewAbbTeacher.getContext(),
                            CircleProvider.ColorDark("Teacher")));
                }
            }
        }
    }

    public void initialRequest(final Context context){
        examMainResultId = getIntent().getIntExtra("exam_main_result_id", 0);
        activityTitle = getIntent().getStringExtra("activity_title");
        if(canEdit > 0){
            activityTitle = "Edit - " + activityTitle;
        }else{
            activityTitle = "View - " + activityTitle;
        }
        if (examMainResultId > 0) {
            progressDialog = new ProgressDialog(CreateEditViewMainExamResultStudentActivity.this);
            progressDialog.setMessage("Downloading ....");
            progressDialog.setTitle("Fetching main exam result details");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            String url = URL_API + RESULT_GET_INDIVIDUAL_MAIN_EXAM_RESULT;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if(IS_COMPRESSED > 0){
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response RESULT_GET_INDIVIDUAL_MAIN_EXAM_RESULT " + response);
                        performOnResponseMethod(response,context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get main exam result details. Please try again", "info");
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

                        params.put("exam_main_result_id", String.valueOf(examMainResultId));
                        Log.d(TAG, "exam_main_result_id " + String.valueOf(examMainResultId));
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
                        Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM " + response);
                        performOnResponseMethod(response,context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get main exam result details. Please try again", "info");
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

                        params.put("exam_main_result_id", String.valueOf(examMainResultId));
                        Log.d(TAG, "exam_main_result_id " + String.valueOf(examMainResultId));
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

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        
        if (!response.isEmpty()) {
            individualMainExamResultMainObjectModel = mGson.fromJson(response, IndividualMainExamResultMainObjectModel.class);
            error = individualMainExamResultMainObjectModel.isError();
            individualMainExamResultObjectModel = individualMainExamResultMainObjectModel.getIndividualMainExamResultObjectModel();
            if (error) {
                setSnackbar("Unable to get main exam result details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                if (individualMainExamResultObjectModel != null) {
                    listOfIndividualExamResultModel = individualMainExamResultObjectModel.getListOfIndividualExamResultModel();

                    classTeacherHasCommented = individualMainExamResultObjectModel.getClassTeacherHasCommented();
                    resultIsFinal = individualMainExamResultObjectModel.getResultIsFinal();

                    classTeacherName = individualMainExamResultObjectModel.getClassTeacherName();
                    classTeacherHasImage = individualMainExamResultObjectModel.getClassTeacherHasImage();
                    classTeacherImageLink = individualMainExamResultObjectModel.getClassTeacherImageLink();
                    classTeacherAbb = individualMainExamResultObjectModel.getClassTeacherAbb();
                    classTeacherCommentTitle = individualMainExamResultObjectModel.getClassTeacherCommentTitle();
                    classTeacherCommentDescription = individualMainExamResultObjectModel.getClassTeacherCommentDescription();

                    overallPercentage = individualMainExamResultObjectModel.getOverallPercentage();
                    passingPercentage = individualMainExamResultObjectModel.getPassingPercentage();

                    mainResultHighestPercentage = individualMainExamResultObjectModel.getMainResultHighestPercentage();
                    mainResultAveragePercentage = individualMainExamResultObjectModel.getMainResultAveragePercentage();
                    mainResultExpectedPercentage = individualMainExamResultObjectModel.getMainResultExpectedPercentage();
                    mainResultLowestPercentage = individualMainExamResultObjectModel.getMainResultLowestPercentage();
                    mainResultStudentEvaluationInWords = individualMainExamResultObjectModel.getMainResultStudentEvaluationInWords();

                    studentRollNumber = individualMainExamResultObjectModel.getStudentRollNumber();
                    studentImageLink = individualMainExamResultObjectModel.getStudentImageLink();
                    studentUserSubAccountType = individualMainExamResultObjectModel.getStudentUserSubAccountType();
                    studentAbb = individualMainExamResultObjectModel.getStudentAbb();
                    studentFirstName = individualMainExamResultObjectModel.getStudentFirstName();
                    studentLastName = individualMainExamResultObjectModel.getStudentLastName();
                    
                    studentHasImage = individualMainExamResultObjectModel.getStudentHasImage();
                    numberOfSubjects = individualMainExamResultObjectModel.getNumberOfSubjects();
                    studentRank =  individualMainExamResultObjectModel.getStudentRank();
                    subjectSelected = 0;

                    setViews(context);
                    setChartAndComments(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get main exam result details. " +
                            "Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get main exam result details. " +
                    "Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }
    
    public void setViews(Context context) {
        if (canEdit > 0) {
            fabEdit.setVisibility(GONE);
        } else {
            fabEdit.setVisibility(VISIBLE);
        }

        if (canMakeChanges) {
            textInputLayoutCommentTitle.setEnabled(true);
            textInputLayoutCommentDescription.setEnabled(true);
            editTextCommentTitle.setEnabled(true);
            editTextCommentDescription.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            textInputLayoutCommentTitle.setEnabled(false);
            textInputLayoutCommentDescription.setEnabled(false);
            editTextCommentTitle.setEnabled(false);
            editTextCommentDescription.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (canEdit > 0) {
            fabEdit.setVisibility(VISIBLE);
        }else{
            fabEdit.setVisibility(GONE);
        }

        textViewRollNumber.setText(studentRollNumber);
        textViewRollNumber.setTypeface(mTypefaceHeading);
        textViewRollNumber.setTextColor(ContextCompat.getColor(textViewStudentAbb.getContext(),R.color.ColorWhite));
        textViewRollNumber.setBackground(ContextCompat.getDrawable(context,R.drawable.circle_user_available));

        textViewStudentName.setText(studentFirstName + " " +studentLastName);
        textViewStudentName.setTypeface(mTypefaceHeading);
        textViewStudentName.setTextColor(ContextCompat.getColor(textViewStudentName.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        if(resultIsFinal > 0){
            textViewResultIsFinal.setText("Result is final - Yes");
        }else{
            textViewResultIsFinal.setText("Result is final - No");
        }
        textViewResultIsFinal.setTypeface(mTypefaceSubHeading);
        textViewResultIsFinal.setTextColor(ContextCompat.getColor(textViewResultIsFinal.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(classTeacherHasCommented > 0){
            textViewTeacherHasCommented.setText("Class Teacher has commented - Yes");
        }else{
            textViewTeacherHasCommented.setText("Class Teacher has commented - No");
        }
        textViewTeacherHasCommented.setTypeface(mTypefaceSubHeading);
        textViewTeacherHasCommented.setTextColor(ContextCompat.getColor(textViewTeacherHasCommented.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewTitleStudentMainOverallPercentage.setText(String.valueOf(overallPercentage) + " %");
        textViewTitleStudentMainOverallPercentage.setTypeface(mTypefaceHeading);
        textViewTitleStudentMainOverallPercentage.setTextColor(ContextCompat.getColor(textViewTitleStudentMainOverallPercentage.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        textViewTitleStudentOverallRank.setText(studentRank);
        textViewTitleStudentOverallRank.setTypeface(mTypefaceHeading);
        textViewTitleStudentOverallRank.setTextColor(ContextCompat.getColor(textViewTitleStudentOverallRank.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        if(overallPercentage >= passingPercentage){
            textViewResult.setText("Main exam result - Student has PASSED");
        }else{
            textViewResult.setText("Main exam result - Student has FAILED");
        }
        textViewResult.setTypeface(mTypefaceHeading);
        textViewResult.setTextColor(ContextCompat.getColor(textViewResult.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewLegendUser.setText(studentFirstName + " " +studentLastName);
        textViewLegendUser.setTextColor(ContextCompat.getColor(textViewTitleStudentOverallRank.getContext(),
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        textViewOverall.setText(String.valueOf(overallPercentage)+" %");

        switch (numberOfSubjects){
            case 0:{
                linearLayoutRowOne.setVisibility(GONE);
                linearLayoutRowTwo.setVisibility(GONE);
                linearLayoutRowThree.setVisibility(GONE);
            }break;

            case 1:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(GONE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(GONE);
                cardViewSubjectThree.setVisibility(GONE);
                cardViewSubjectFour.setVisibility(GONE);
            }break;

            case 2:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(GONE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(GONE);
                cardViewSubjectFour.setVisibility(GONE);
            }break;

            case 3:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(GONE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(GONE);
            }break;

            case 4:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(GONE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);
            }break;

            case 5:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(GONE);
                cardViewSubjectSeven.setVisibility(GONE);
                cardViewSubjectEight.setVisibility(GONE);
            }break;

            case 6:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(GONE);
                cardViewSubjectEight.setVisibility(GONE);
            }break;

            case 7:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(VISIBLE);
                cardViewSubjectEight.setVisibility(GONE);
            }break;

            case 8:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(GONE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(VISIBLE);
                cardViewSubjectEight.setVisibility(VISIBLE);
            }break;

            case 9:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(VISIBLE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(VISIBLE);
                cardViewSubjectEight.setVisibility(VISIBLE);

                cardViewSubjectNine.setVisibility(VISIBLE);
                cardViewSubjectTen.setVisibility(GONE);
                cardViewSubjectEleven.setVisibility(GONE);
                cardViewSubjectTwelve.setVisibility(GONE);
            }break;

            case 10:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(VISIBLE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(VISIBLE);
                cardViewSubjectEight.setVisibility(VISIBLE);

                cardViewSubjectNine.setVisibility(VISIBLE);
                cardViewSubjectTen.setVisibility(VISIBLE);
                cardViewSubjectEleven.setVisibility(GONE);
                cardViewSubjectTwelve.setVisibility(GONE);
            }break;

            case 11:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(VISIBLE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(VISIBLE);
                cardViewSubjectEight.setVisibility(VISIBLE);

                cardViewSubjectNine.setVisibility(VISIBLE);
                cardViewSubjectTen.setVisibility(VISIBLE);
                cardViewSubjectEleven.setVisibility(VISIBLE);
                cardViewSubjectTwelve.setVisibility(GONE);
            }break;

            case 12:{
                linearLayoutRowOne.setVisibility(VISIBLE);
                linearLayoutRowTwo.setVisibility(VISIBLE);
                linearLayoutRowThree.setVisibility(VISIBLE);

                cardViewSubjectOne.setVisibility(VISIBLE);
                cardViewSubjectTwo.setVisibility(VISIBLE);
                cardViewSubjectThree.setVisibility(VISIBLE);
                cardViewSubjectFour.setVisibility(VISIBLE);

                cardViewSubjectFive.setVisibility(VISIBLE);
                cardViewSubjectSix.setVisibility(VISIBLE);
                cardViewSubjectSeven.setVisibility(VISIBLE);
                cardViewSubjectEight.setVisibility(VISIBLE);

                cardViewSubjectNine.setVisibility(VISIBLE);
                cardViewSubjectTen.setVisibility(VISIBLE);
                cardViewSubjectEleven.setVisibility(VISIBLE);
                cardViewSubjectTwelve.setVisibility(VISIBLE);
            }break;
        }

        /*Image Code*/
        if(studentHasImage > 0){
            relativeLayoutStudentPic.setVisibility(View.VISIBLE);
            circleImageViewStudentPic.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewStudentAbb.setVisibility(View.GONE);
            textViewStudentAbb.setVisibility(View.GONE);

            if (studentImageLink != null) {
                if (studentImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(studentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewStudentPic);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(studentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewStudentPic);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewStudentPic.getContext()).clear(
                        circleImageViewStudentPic.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewStudentPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewStudentPic.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(studentUserSubAccountType)));
            circleImageViewStudentPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutStudentPic.setVisibility(View.GONE);
            circleImageViewStudentPic.setVisibility(View.GONE);

            relativeLayoutInnerTextViewStudentAbb.setVisibility(View.VISIBLE);
            textViewStudentAbb.setVisibility(View.VISIBLE);

            textViewStudentAbb.setText(studentAbb);
            textViewStudentAbb.setTypeface(mTypefaceHeading);
            textViewStudentAbb.setTextColor(ContextCompat.getColor(textViewStudentAbb.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewStudentAbb.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStudentAbb.getContext(),
                    CircleProvider.ColorDark(studentUserSubAccountType)));
            textViewStudentAbb.setBackground(ContextCompat.getDrawable(textViewStudentAbb.getContext(),
                    CircleProvider.ColorPrimary(studentUserSubAccountType)));
        }

        if(numberOfSubjects > 0){
            individualExamResultModel = listOfIndividualExamResultModel.get(0);
            
            textViewHeaderSubjectOne.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectOne.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectOne.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectOne.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectOne.setText("NA");
                textViewMarksSubjectOne.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 1){
            individualExamResultModel = listOfIndividualExamResultModel.get(1);

            textViewHeaderSubjectTwo.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectTwo.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectTwo.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectTwo.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectTwo.setText("NA");
                textViewMarksSubjectTwo.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 2){
            individualExamResultModel = listOfIndividualExamResultModel.get(2);

            textViewHeaderSubjectThree.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectThree.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectThree.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectThree.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectThree.setText("NA");
                textViewMarksSubjectThree.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 3){
            individualExamResultModel = listOfIndividualExamResultModel.get(3);

            textViewHeaderSubjectFour.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectFour.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectFour.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectFour.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectFour.setText("NA");
                textViewMarksSubjectFour.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 4){
            individualExamResultModel = listOfIndividualExamResultModel.get(4);

            textViewHeaderSubjectFive.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectFive.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectFive.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectFive.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectFive.setText("NA");
                textViewMarksSubjectFive.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 5){
            individualExamResultModel = listOfIndividualExamResultModel.get(5);

            textViewHeaderSubjectSix.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectSix.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectSix.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectSix.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectSix.setText("NA");
                textViewMarksSubjectSix.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 6){
            individualExamResultModel = listOfIndividualExamResultModel.get(6);

            textViewHeaderSubjectSeven.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectSeven.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectSeven.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectSeven.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectSeven.setText("NA");
                textViewMarksSubjectSeven.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 7){
            individualExamResultModel = listOfIndividualExamResultModel.get(7);

            textViewHeaderSubjectEight.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectEight.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectEight.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectEight.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectEight.setText("NA");
                textViewMarksSubjectEight.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 8){
            individualExamResultModel = listOfIndividualExamResultModel.get(8);

            textViewHeaderSubjectNine.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectNine.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectNine.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectNine.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectNine.setText("NA");
                textViewMarksSubjectNine.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 9){
            individualExamResultModel = listOfIndividualExamResultModel.get(9);

            textViewHeaderSubjectTen.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectTen.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectTen.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectTen.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectTen.setText("NA");
                textViewMarksSubjectTen.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 10){
            individualExamResultModel = listOfIndividualExamResultModel.get(10);

            textViewHeaderSubjectEleven.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectEleven.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectEleven.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectEleven.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectEleven.setText("NA");
                textViewMarksSubjectEleven.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
        }

        if(numberOfSubjects > 11){
            individualExamResultModel = listOfIndividualExamResultModel.get(11);

            textViewHeaderSubjectTwelve.setText(individualExamResultModel.getSubjectTitle());
            if(individualExamResultModel.getResultUploaded() > 0){
                textViewMarksSubjectTwelve.setText(String.valueOf(individualExamResultModel.getSubjectStudentMarks()));
                if(individualExamResultModel.getSubjectStudentMarks() >=
                        individualExamResultModel.getSubjectPassingMarks()){
                    textViewMarksSubjectTwelve.setTextColor(ContextCompat.getColor(context,R.color.colorHighestMarks));
                }else{
                    textViewMarksSubjectTwelve.setTextColor(ContextCompat.getColor(context,R.color.colorLowestMarks));
                }
            }else{
                textViewMarksSubjectTwelve.setText("NA");
                textViewMarksSubjectTwelve.setTextColor(ContextCompat.getColor(context,ColorProvider.ColorPrimaryText()));
            }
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
                finish();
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
