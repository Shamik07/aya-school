package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_GET_CHAPTER_QUIZ;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_GET_SUBJECT_QUIZ;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_SUBMIT_CORRECT_ANSWER;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_SUBMIT_FINAL_SCORE;
import static in.thinktek.aayaa.tools.AppConstants.QUIZ_SUBMIT_QUESTION_USED;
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

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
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
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.manageContent.quiz.quizDataSet.QuizDataSetMainObjectModel;
import in.thinktek.aayaa.model.lists.manageContent.quiz.quizDataSet.QuizDataSetModel;
import in.thinktek.aayaa.model.lists.manageContent.quiz.quizDataSet.QuizDataSetObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;

public class QuizActivity extends AppCompatActivity {

    private static final String TAG = QuizActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private String activityTitle, type = "chapter";
    SharedPreferences sharedPreferences;
    private TextView textViewQuitQuizActivity;
    private ImageView imageViewLifeOneQuizActivity, imageViewLifeTwoQuizActivity, imageViewLifeThreeQuizActivity;
    private ImageView imageViewStageOneQuizActivity, imageViewStageTwoQuizActivity, imageViewStageThreeQuizActivity, imageViewStageFourQuizActivity,
            imageViewStageFiveQuizActivity, imageViewStageSixQuizActivity, imageViewStageSevenQuizActivity, imageViewStageEightQuizActivity,
            imageViewStageNineQuizActivity, imageViewStageTenQuizActivity;
    private TextView textViewQuestionQuizActivity;
    private RelativeLayout relativeLayoutMainAnswerOneQuizActivity, relativeLayoutMainAnswerTwoQuizActivity, relativeLayoutMainAnswerThreeQuizActivity,
            relativeLayoutMainAnswerFourQuizActivity;
    private LinearLayout linearLayoutMainAnswerOneQuizActivity, linearLayoutMainAnswerTwoQuizActivity, linearLayoutMainAnswerThreeQuizActivity,
            linearLayoutMainAnswerFourQuizActivity;
    private TextView textViewTagAnswerOneQuizActivity, textViewAnswerOneQuizActivity,
            textViewTagAnswerTwoQuizActivity, textViewAnswerTwoQuizActivity,
            textViewTagAnswerThreeQuizActivity, textViewAnswerThreeQuizActivity,
            textViewTagAnswerFourQuizActivity, textViewAnswerFourQuizActivity;
    private Button buttonCheckAnswer;
    private ScrollView scrollView;
    private SquareLayout squareLayoutQuestionQuizActivity;
    private ImageView imageViewQuestionQuizActivity;
    private CardView cardViewQuestion, cardViewAnswers;
    private TextView textViewScoreQuizActivity, textViewStreakQuizActivity;

    private int currentTheme = 1, numberOfOptions = 0, score = 0, stage = 0, lives = 3, streak = 0,
    bonus = 0, quizDatabaseId = 0;
    private String answerTextOne = "", answerTextTwo = "",
            answerTextThree = "", answerTextFour = "", questionText = "", questionImageLink = "";
    private Boolean setExit = false,gameIsOver = false,answerIsAnswerOne = false, answerIsAnswerTwo = false,
            answerIsAnswerThree = false, answerIsAnswerFour = false;
    private Boolean questionHasImage = false, questionHasText = false;
    private Boolean stageOneAnswered = false, stageTwoAnswered = false,
            stageThreeAnswered = false, stageFourAnswered = false,
            stageFiveAnswered = false, stageSixAnswered = false,
            stageSevenAnswered = false, stageEightAnswered = false,
            stageNineAnswered = false, stageTenAnswered = false;
    private Boolean stageOneAnsweredCorrectly = false, stageTwoAnsweredCorrectly = false,
            stageThreeAnsweredCorrectly = false, stageFourAnsweredCorrectly = false,
            stageFiveAnsweredCorrectly = false, stageSixAnsweredCorrectly = false,
            stageSevenAnsweredCorrectly = false, stageEightAnsweredCorrectly = false,
            stageNineAnsweredCorrectly = false, stageTenAnsweredCorrectly = false;
    private int answerSelected = 0, buttonState = 0, subjectId = 0, chapterId = 0,
    sessionId = 0, isPopQuiz = 0;

    LinearLayout linearLayoutMain1,linearLayoutMain2;
    RelativeLayout relativeLayoutGameOver;
    TextView textViewGameOver;
    QuizDataSetMainObjectModel quizDataSetMainObjectModel;
    QuizDataSetObjectModel quizDataSetObjectModels;
    List<QuizDataSetModel> listOfQuizDataSetModel;
    QuizDataSetModel quizDataSetModel;
    int quizDifficultyGradient = 0;
    Context context;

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
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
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

        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        setContentView(R.layout.activity_quiz);
        activityTitle = getIntent().getStringExtra("activity_title");
        type = getIntent().getStringExtra("type"); // chapter or subject
        subjectId = getIntent().getIntExtra("subject_id", 0);
        chapterId = getIntent().getIntExtra("chapter_id", 0);

        isPopQuiz = getIntent().getIntExtra("is_pop_quiz", 0);
        sessionId = getIntent().getIntExtra("session_id", 0);

        Log.d(TAG, "activity_title - " + activityTitle);
        Log.d(TAG, "type - " + type);
        Log.d(TAG, "subject_id - " + String.valueOf(subjectId));
        Log.d(TAG, "chapter_id - " + String.valueOf(chapterId));
        Log.d(TAG, "is_pop_quiz - " + String.valueOf(isPopQuiz));
        Log.d(TAG, "session_id - " + String.valueOf(sessionId));

        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        context = this;

        coordinatorLayout = findViewById(R.id.root_layout);
        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorBackground()));

        appBarLayout = findViewById(R.id.app_bar_layout);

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
        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorBackground()));

        linearLayoutMain1 = findViewById(R.id.linear_layout_main_1);
        linearLayoutMain2 = findViewById(R.id.linear_layout_main_2);
        scrollView = findViewById(R.id.scroll_view_content_quiz_activity);

        relativeLayoutGameOver = findViewById(R.id.relative_layout_game_over);
        textViewGameOver = findViewById(R.id.text_view_game_over);

        linearLayoutMain1.setVisibility(View.VISIBLE);
        linearLayoutMain2.setVisibility(View.VISIBLE);
        scrollView.setVisibility(View.VISIBLE);

        relativeLayoutGameOver.setVisibility(View.GONE);
        textViewGameOver.setVisibility(View.GONE);

        cardViewQuestion = findViewById(R.id.card_view_question_quiz_activity);
        cardViewQuestion.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        cardViewAnswers = findViewById(R.id.card_view_answers_quiz_activity);
        cardViewAnswers.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        buttonCheckAnswer = findViewById(R.id.button_check_answer);
        buttonCheckAnswer.setText("SELECT");
        buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                R.color.ColorWhite));
        buttonCheckAnswer.setTypeface(AppConstants.mTypefaceHeading);
        buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                R.color.ColorQuizUnSelected));

        textViewQuitQuizActivity = findViewById(R.id.text_view_quit_quiz_activity);
        textViewQuitQuizActivity.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        textViewQuitQuizActivity.setTypeface(AppConstants.mTypefaceHeading);

        textViewScoreQuizActivity = findViewById(R.id.text_view_score_quiz_activity);
        textViewScoreQuizActivity.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        textViewScoreQuizActivity.setTypeface(AppConstants.mTypefaceHeading);

        textViewStreakQuizActivity = findViewById(R.id.text_view_streak_quiz_activity);
        textViewStreakQuizActivity.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        textViewStreakQuizActivity.setTypeface(AppConstants.mTypefaceHeading);

        textViewQuestionQuizActivity = findViewById(R.id.text_view_question_quiz_activity);
        textViewQuestionQuizActivity.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        textViewQuestionQuizActivity.setTypeface(AppConstants.mTypefaceHeading);

        squareLayoutQuestionQuizActivity = findViewById(R.id.square_layout_question_quiz_activity);
        imageViewQuestionQuizActivity = findViewById(R.id.image_view_question_quiz_activity);

        imageViewLifeOneQuizActivity = findViewById(R.id.image_view_life_one_quiz_activity);
        imageViewLifeTwoQuizActivity = findViewById(R.id.image_view_life_two_quiz_activity);
        imageViewLifeThreeQuizActivity = findViewById(R.id.image_view_life_three_quiz_activity);

        imageViewStageOneQuizActivity = findViewById(R.id.image_view_stage_one_quiz_activity);
        imageViewStageTwoQuizActivity = findViewById(R.id.image_view_stage_two_quiz_activity);
        imageViewStageThreeQuizActivity = findViewById(R.id.image_view_stage_three_quiz_activity);
        imageViewStageFourQuizActivity = findViewById(R.id.image_view_stage_four_quiz_activity);
        imageViewStageFiveQuizActivity = findViewById(R.id.image_view_stage_five_quiz_activity);
        imageViewStageSixQuizActivity = findViewById(R.id.image_view_stage_six_quiz_activity);
        imageViewStageSevenQuizActivity = findViewById(R.id.image_view_stage_seven_quiz_activity);
        imageViewStageEightQuizActivity = findViewById(R.id.image_view_stage_eight_quiz_activity);
        imageViewStageNineQuizActivity = findViewById(R.id.image_view_stage_nine_quiz_activity);
        imageViewStageTenQuizActivity = findViewById(R.id.image_view_stage_ten_quiz_activity);

        relativeLayoutMainAnswerOneQuizActivity = findViewById(R.id.relative_layout_main_answer_one_quiz_activity);
        relativeLayoutMainAnswerTwoQuizActivity = findViewById(R.id.relative_layout_main_answer_two_quiz_activity);
        relativeLayoutMainAnswerThreeQuizActivity = findViewById(R.id.relative_layout_main_answer_three_quiz_activity);
        relativeLayoutMainAnswerFourQuizActivity = findViewById(R.id.relative_layout_main_answer_four_quiz_activity);

        linearLayoutMainAnswerOneQuizActivity = findViewById(R.id.linear_layout_answer_one_quiz_activity);
        linearLayoutMainAnswerTwoQuizActivity = findViewById(R.id.linear_layout_answer_two_quiz_activity);
        linearLayoutMainAnswerThreeQuizActivity = findViewById(R.id.linear_layout_answer_three_quiz_activity);
        linearLayoutMainAnswerFourQuizActivity = findViewById(R.id.linear_layout_answer_four_quiz_activity);

        textViewTagAnswerOneQuizActivity = findViewById(R.id.text_view_tag_answer_one_quiz_activity);
        textViewTagAnswerTwoQuizActivity = findViewById(R.id.text_view_tag_answer_two_quiz_activity);
        textViewTagAnswerThreeQuizActivity = findViewById(R.id.text_view_tag_answer_three_quiz_activity);
        textViewTagAnswerFourQuizActivity = findViewById(R.id.text_view_tag_answer_four_quiz_activity);

        textViewAnswerOneQuizActivity = findViewById(R.id.text_view_answer_one_quiz_activity);
        textViewAnswerTwoQuizActivity = findViewById(R.id.text_view_answer_two_quiz_activity);
        textViewAnswerThreeQuizActivity = findViewById(R.id.text_view_answer_three_quiz_activity);
        textViewAnswerFourQuizActivity = findViewById(R.id.text_view_answer_four_quiz_activity);

        textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewTagAnswerOneQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewTagAnswerTwoQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewTagAnswerThreeQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewTagAnswerFourQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

        textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewAnswerOneQuizActivity.setTypeface(AppConstants.mTypefaceHeading);
        textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewAnswerTwoQuizActivity.setTypeface(AppConstants.mTypefaceHeading);
        textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewAnswerThreeQuizActivity.setTypeface(AppConstants.mTypefaceHeading);
        textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                ColorProvider.ColorPrimaryText()));
        textViewAnswerFourQuizActivity.setTypeface(AppConstants.mTypefaceHeading);

        if (type.equalsIgnoreCase("chapter")) {
            getChapterQuiz(this);
        } else if (type.equalsIgnoreCase("subject")) {
            getSubjectQuiz(this);
        } else {
            finish();
        }

        buttonCheckAnswer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(setExit){
                    submitFinalScoreAndExit(view.getContext());
                }else if(gameIsOver){
                    linearLayoutMain1.setVisibility(View.GONE);
                    linearLayoutMain2.setVisibility(View.GONE);
                    scrollView.setVisibility(View.GONE);

                    relativeLayoutGameOver.setVisibility(View.VISIBLE);
                    textViewGameOver.setVisibility(View.VISIBLE);

                    textViewGameOver.setTextColor(ContextCompat.getColor(view.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewGameOver.setTypeface(AppConstants.mTypefaceHeading);
                    textViewGameOver.setText("Well played. " +
                            "\n\n\nBonus points received - "+String.valueOf(bonus)
                            +"\n\nFinal points - "+String.valueOf(score));
                    setExit = true;
                    buttonCheckAnswer.setText("Finish");
                    buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                            R.color.ColorWhite));
                    buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

                }else{
                    if(answerSelected == 0){
                        buttonCheckAnswer.setText("Select");
                        buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                R.color.ColorWhite));
                        buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                R.color.ColorQuizUnSelected));
                        setSnackbar("Select an option","info");
                    }else if(answerSelected == 5){
                        answerSelected = 0;
                        buttonCheckAnswer.setText("Select");
                        buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                R.color.ColorWhite));
                        buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                R.color.ColorQuizUnSelected));
                        /*setAnswers(view.getContext());
                        setButton();*/
                        initializeQuiz();
                    }else{
                        buttonState = 2;
                        setAnswers(view.getContext());
                    }
                }
            }
        });

        linearLayoutMainAnswerOneQuizActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                answerSelected = 1;
                buttonCheckAnswer.setText("Check");
                buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorWhite));
                buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorQuizCheckAnswer));
                setButton();
            }
        });

        linearLayoutMainAnswerTwoQuizActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                answerSelected = 2;
                buttonCheckAnswer.setText("Check");
                buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorWhite));
                buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorQuizCheckAnswer));
                setButton();
            }
        });

        linearLayoutMainAnswerThreeQuizActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                answerSelected = 3;
                buttonCheckAnswer.setText("Check");
                buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorWhite));
                buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorQuizCheckAnswer));
                setButton();
            }
        });

        linearLayoutMainAnswerFourQuizActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                answerSelected = 4;
                buttonCheckAnswer.setText("Check");
                buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorWhite));
                buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                        R.color.ColorQuizCheckAnswer));
                setButton();
            }
        });

        setStage();
        setButton();
        setLife();
        setQuestion();
        setAnswers(this);

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void initializeToolbar(int settingTheme) {
        Log.d(TAG, "initializeToolbar as actionBar");
        if (settingTheme == 0) {
            toolbar = findViewById(R.id.toolbar_black);
            Toolbar toolbarWhite = findViewById(R.id.toolbar_white);
            toolbar.setVisibility(View.VISIBLE);
            toolbarWhite.setVisibility(View.GONE);
            textViewActivityTitle = findViewById(R.id.text_view_app_title_black);
        } else {
            toolbar = findViewById(R.id.toolbar_white);
            Toolbar toolbarBlack = findViewById(R.id.toolbar_black);
            toolbar.setVisibility(View.VISIBLE);
            toolbarBlack.setVisibility(View.GONE);
            textViewActivityTitle = findViewById(R.id.text_view_app_title_white);
        }

        textViewActivityTitle.setText(activityTitle);
        if (activityTitle.length() > 15) {
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));

    }

    private void setAnswers(Context context) {
        switch (numberOfOptions) {
            case 0: {
                relativeLayoutMainAnswerOneQuizActivity.setVisibility(View.GONE);
                relativeLayoutMainAnswerTwoQuizActivity.setVisibility(View.GONE);
                relativeLayoutMainAnswerThreeQuizActivity.setVisibility(View.GONE);
                relativeLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                linearLayoutMainAnswerOneQuizActivity.setVisibility(View.GONE);
                linearLayoutMainAnswerTwoQuizActivity.setVisibility(View.GONE);
                linearLayoutMainAnswerThreeQuizActivity.setVisibility(View.GONE);
                linearLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);
            }
            break;

            case 1: {
                relativeLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerTwoQuizActivity.setVisibility(View.GONE);
                relativeLayoutMainAnswerThreeQuizActivity.setVisibility(View.GONE);
                relativeLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                linearLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerTwoQuizActivity.setVisibility(View.GONE);
                linearLayoutMainAnswerThreeQuizActivity.setVisibility(View.GONE);
                linearLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                textViewAnswerOneQuizActivity.setText(answerTextOne);
                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerOneQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                linearLayoutMainAnswerOneQuizActivity.setEnabled(true);
                linearLayoutMainAnswerTwoQuizActivity.setEnabled(true);
                linearLayoutMainAnswerThreeQuizActivity.setEnabled(true);
                linearLayoutMainAnswerFourQuizActivity.setEnabled(true);

                if (answerSelected == 1) {
                    textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerOne) {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }
            }
            break;

            case 2: {
                relativeLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerTwoQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerThreeQuizActivity.setVisibility(View.GONE);
                relativeLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                linearLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerTwoQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerThreeQuizActivity.setVisibility(View.GONE);
                linearLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                textViewAnswerOneQuizActivity.setText(answerTextOne);
                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerOneQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                textViewAnswerTwoQuizActivity.setText(answerTextTwo);
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                linearLayoutMainAnswerOneQuizActivity.setEnabled(true);
                linearLayoutMainAnswerTwoQuizActivity.setEnabled(true);
                linearLayoutMainAnswerThreeQuizActivity.setEnabled(true);
                linearLayoutMainAnswerFourQuizActivity.setEnabled(true);

                if (answerSelected == 1) {
                    textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerOne) {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }

                if (answerSelected == 2) {
                    textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerTwo) {
                            linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }
            }
            break;

            case 3: {
                relativeLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerTwoQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerThreeQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                linearLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerTwoQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerThreeQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerFourQuizActivity.setVisibility(View.GONE);

                textViewAnswerOneQuizActivity.setText(answerTextOne);
                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerOneQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                textViewAnswerTwoQuizActivity.setText(answerTextTwo);
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                textViewAnswerThreeQuizActivity.setText(answerTextThree);
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                linearLayoutMainAnswerOneQuizActivity.setEnabled(true);
                linearLayoutMainAnswerTwoQuizActivity.setEnabled(true);
                linearLayoutMainAnswerThreeQuizActivity.setEnabled(true);
                linearLayoutMainAnswerFourQuizActivity.setEnabled(true);

                if (answerSelected == 1) {
                    textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerOne) {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }

                if (answerSelected == 2) {
                    textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerTwo) {
                            linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }

                if (answerSelected == 3) {
                    textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerThree) {
                            linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }
            }
            break;

            case 4: {
                relativeLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerTwoQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerThreeQuizActivity.setVisibility(View.VISIBLE);
                relativeLayoutMainAnswerFourQuizActivity.setVisibility(View.VISIBLE);

                linearLayoutMainAnswerOneQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerTwoQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerThreeQuizActivity.setVisibility(View.VISIBLE);
                linearLayoutMainAnswerFourQuizActivity.setVisibility(View.VISIBLE);

                textViewAnswerOneQuizActivity.setText(answerTextOne);
                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerOneQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                textViewAnswerTwoQuizActivity.setText(answerTextTwo);
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                textViewAnswerThreeQuizActivity.setText(answerTextThree);
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                textViewAnswerFourQuizActivity.setText(answerTextFour);
                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerFourQuizActivity.setTypeface(AppConstants.mTypefaceSubHeading);

                linearLayoutMainAnswerOneQuizActivity.setEnabled(true);
                linearLayoutMainAnswerTwoQuizActivity.setEnabled(true);
                linearLayoutMainAnswerThreeQuizActivity.setEnabled(true);
                linearLayoutMainAnswerFourQuizActivity.setEnabled(true);

                if (answerSelected == 1) {
                    textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerOne) {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }

                if (answerSelected == 2) {
                    textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerTwo) {
                            linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }

                if (answerSelected == 3) {
                    textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerThree) {
                            linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }

                if (answerSelected == 4) {
                    textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                            R.color.ColorWhite));
                    if (buttonState == 1) {
                        linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerFourQuizActivity.getContext(),
                                R.color.ColorQuizCheckAnswer));
                    } else if (buttonState == 2) {
                        submitQuestionUsed(context);
                        if (answerIsAnswerFour) {
                            linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerFourQuizActivity.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            buttonCheckAnswer.setText("Correct Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizCorrectAnswer));
                            correctAnswer();
                            submitCorrectAnswerUsed(context);
                        } else {
                            linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerFourQuizActivity.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            buttonCheckAnswer.setText("Wrong Answer");
                            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                                    R.color.ColorQuizWrongAnswer));
                            wrongAnswer();
                        }
                        linearLayoutMainAnswerOneQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerTwoQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerThreeQuizActivity.setEnabled(false);
                        linearLayoutMainAnswerFourQuizActivity.setEnabled(false);
                    }
                    answerSelected = 5;
                }
            }
            break;
        }
    }

    private void wrongAnswer() {
        stage++;
        streak = 0;
        if(lives > 0){
            lives--;
        }else{
            /*Game is over*/
            int average = score + quizDifficultyGradient;
            double temp = (double) score/ (double) average;
            Log.d(TAG, "temp 1 - " + String.valueOf(temp));
            temp = temp * score;
            Log.d(TAG, "temp 2 - " + String.valueOf(temp));
            int finalScore = (int) Math.round(temp);
            Log.d(TAG, "finalScore - " + String.valueOf(finalScore));

            bonus = score - finalScore;
            score = finalScore + bonus;
            gameIsOver = true;
            buttonCheckAnswer.setText("GAME OVER");
            buttonCheckAnswer.setTextColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                    R.color.ColorWhite));
            buttonCheckAnswer.setBackgroundColor(ContextCompat.getColor(buttonCheckAnswer.getContext(),
                    R.color.ColorQuizCheckAnswer));
            Log.d(TAG, "score wrongAnswer game over - " + String.valueOf(score));
            Log.d(TAG, "bonus wrongAnswer game over - " + String.valueOf(bonus));
        }

        switch (stage) {
            case 0: {
                /*Do nothing*/
            }break;

            case 1: {
                stageOneAnswered = true;
                stageOneAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 2: {
                stageTwoAnswered = true;
                stageTwoAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 3: {
                stageThreeAnswered = true;
                stageThreeAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 4: {
                stageFourAnswered = true;
                stageFourAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 5: {
                stageFiveAnswered = true;
                stageFiveAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 6: {
                stageSixAnswered = true;
                stageSixAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 7: {
                stageSevenAnswered = true;
                stageSevenAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 8: {
                stageEightAnswered = true;
                stageEightAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 9: {
                stageNineAnswered = true;
                stageNineAnsweredCorrectly = false;
                setSnackbar("Tap button for next question !","info");
            }break;

            case 10: {
                stageTenAnswered = true;
                stageTenAnsweredCorrectly = false;
            }break;
        }

        setStage();
        setLife();
    }

    private void correctAnswer() {
        stage++;
        streak++;
        final MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.notification);
        mediaPlayer.start();
        switch (stage) {
            case 0: {
                /*Do nothing*/
            }break;

            case 1: {
                stageOneAnswered = true;
                stageOneAnsweredCorrectly = true;
                int tempScore = 1;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 2: {
                stageTwoAnswered = true;
                stageTwoAnsweredCorrectly = true;
                int tempScore = 2;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 3: {
                stageThreeAnswered = true;
                stageThreeAnsweredCorrectly = true;
                int tempScore = 3;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 4: {
                stageFourAnswered = true;
                stageFourAnsweredCorrectly = true;
                int tempScore = 4;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 5: {
                stageFiveAnswered = true;
                stageFiveAnsweredCorrectly = true;
                int tempScore = 5;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 6: {
                stageSixAnswered = true;
                stageSixAnsweredCorrectly = true;
                int tempScore = 6;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 7: {
                stageSevenAnswered = true;
                stageSevenAnsweredCorrectly = true;
                int tempScore = 7;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 8: {
                stageEightAnswered = true;
                stageEightAnsweredCorrectly = true;
                int tempScore = 8;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 9: {
                stageNineAnswered = true;
                stageNineAnsweredCorrectly = true;
                int tempScore = 9;
                score = score + tempScore;
                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
                setSnackbar("Tap button for next question !","info");
                Log.d(TAG, "score - " + String.valueOf(score));
            }break;

            case 10: {
                stageTenAnswered = true;
                stageTenAnsweredCorrectly = true;
                int tempScore = 10;
                score = score + tempScore;
                if(streak > 0){
                    score = (score * streak) + (lives*10);
                }else{
                    score = score + (lives*10);
                }

                int average = score + quizDifficultyGradient;
                Log.d(TAG, "average - " + String.valueOf(average));
                Log.d(TAG, "score 1 - " + String.valueOf(score));
                double temp = (double) score/ (double) average;
                Log.d(TAG, "temp 1 - " + String.valueOf(temp));
                temp = temp * score;
                Log.d(TAG, "temp 2 - " + String.valueOf(temp));
                int finalScore = (int) Math.round(temp);
                Log.d(TAG, "finalScore - " + String.valueOf(finalScore));

                bonus = score - finalScore;
                score = finalScore + bonus;
                gameIsOver = true;
                Log.d(TAG, "score 10 - " + String.valueOf(score));
                Log.d(TAG, "bonus 10 - " + String.valueOf(bonus));
            }break;
        }

        setStage();
    }

    private void setQuestion() {
        if(questionHasText){
            textViewQuestionQuizActivity.setVisibility(View.VISIBLE);
            textViewQuestionQuizActivity.setText(questionText);
        }else{
            textViewQuestionQuizActivity.setVisibility(View.GONE);
        }

        if(questionHasImage){
            squareLayoutQuestionQuizActivity.setVisibility(View.VISIBLE);
            imageViewQuestionQuizActivity.setVisibility(View.VISIBLE);

            if (questionImageLink.endsWith("gif")) {
                Glide.with(imageViewQuestionQuizActivity.getContext())
                        .load(questionImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .fitCenter())
                        .into(imageViewQuestionQuizActivity);
            } else {
                Glide.with(imageViewQuestionQuizActivity.getContext())
                        .asBitmap()
                        .load(questionImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewQuestionQuizActivity);
            }
        }else{
            squareLayoutQuestionQuizActivity.setVisibility(View.GONE);
            imageViewQuestionQuizActivity.setVisibility(View.GONE);
        }
    }

    private void setLife() {
        switch (lives) {
            case 0: {
                imageViewLifeOneQuizActivity.setVisibility(View.INVISIBLE);
                imageViewLifeTwoQuizActivity.setVisibility(View.INVISIBLE);
                imageViewLifeThreeQuizActivity.setVisibility(View.INVISIBLE);
            }
            break;

            case 1: {
                imageViewLifeOneQuizActivity.setVisibility(View.VISIBLE);
                imageViewLifeTwoQuizActivity.setVisibility(View.INVISIBLE);
                imageViewLifeThreeQuizActivity.setVisibility(View.INVISIBLE);
                imageViewLifeOneQuizActivity.setImageResource(R.drawable.ic_favorite_red_500_18dp);
            }
            break;

            case 2: {
                imageViewLifeOneQuizActivity.setVisibility(View.VISIBLE);
                imageViewLifeTwoQuizActivity.setVisibility(View.VISIBLE);
                imageViewLifeThreeQuizActivity.setVisibility(View.INVISIBLE);
                imageViewLifeOneQuizActivity.setImageResource(R.drawable.ic_favorite_red_500_18dp);
                imageViewLifeTwoQuizActivity.setImageResource(R.drawable.ic_favorite_red_500_18dp);
            }
            break;

            case 3: {
                imageViewLifeOneQuizActivity.setVisibility(View.VISIBLE);
                imageViewLifeTwoQuizActivity.setVisibility(View.VISIBLE);
                imageViewLifeThreeQuizActivity.setVisibility(View.VISIBLE);
                imageViewLifeOneQuizActivity.setImageResource(R.drawable.ic_favorite_red_500_18dp);
                imageViewLifeTwoQuizActivity.setImageResource(R.drawable.ic_favorite_red_500_18dp);
                imageViewLifeThreeQuizActivity.setImageResource(R.drawable.ic_favorite_red_500_18dp);
            }
            break;
        }
    }

    private void setButton() {
        switch(answerSelected){
            case 0:{
                linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerOneQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerTwoQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerThreeQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerFourQuizActivity.getContext(), ColorProvider.ColorCardBackground()));

                textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));

                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }break;

            case 1:{
                linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerOneQuizActivity.getContext(), R.color.ColorQuizCheckAnswer));

                linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerTwoQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerThreeQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerFourQuizActivity.getContext(), ColorProvider.ColorCardBackground()));

                textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));

                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }break;

            case 2:{
                linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerTwoQuizActivity.getContext(), R.color.ColorQuizCheckAnswer));

                linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerOneQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerThreeQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerFourQuizActivity.getContext(), ColorProvider.ColorCardBackground()));


                textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));


                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }break;

            case 3:{
                linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerThreeQuizActivity.getContext(), R.color.ColorQuizCheckAnswer));

                linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerOneQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerTwoQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerFourQuizActivity.getContext(), ColorProvider.ColorCardBackground()));


                textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));


                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }break;

            case 4:{
                linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerFourQuizActivity.getContext(), R.color.ColorQuizCheckAnswer));

                linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerOneQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerTwoQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerThreeQuizActivity.getContext(), ColorProvider.ColorCardBackground()));


                textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));


                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        R.color.ColorWhite));

                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }break;

            case 5:{
                if(answerIsAnswerOne){
                    linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                            R.color.ColorQuizCorrectAnswer));
                    textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                            R.color.ColorWhite));
                }else{
                    linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerOneQuizActivity.getContext(),
                            R.color.ColorQuizWrongAnswer));
                    textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                            R.color.ColorWhite));
                }

                if(answerIsAnswerTwo){
                    linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                            R.color.ColorQuizCorrectAnswer));
                    textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                            R.color.ColorWhite));
                }else{
                    linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerTwoQuizActivity.getContext(),
                            R.color.ColorQuizWrongAnswer));
                    textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                            R.color.ColorWhite));
                }

                if(answerIsAnswerThree){
                    linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                            R.color.ColorQuizCorrectAnswer));
                    textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                            R.color.ColorWhite));
                }else{
                    linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerThreeQuizActivity.getContext(),
                            R.color.ColorQuizWrongAnswer));
                    textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                            R.color.ColorWhite));
                }

                if(answerIsAnswerFour){
                    linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerFourQuizActivity.getContext(),
                            R.color.ColorQuizCorrectAnswer));
                    textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                            R.color.ColorWhite));
                }else{
                    linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(linearLayoutMainAnswerFourQuizActivity.getContext(),
                            R.color.ColorQuizWrongAnswer));
                    textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                            R.color.ColorWhite));
                }
            }break;

            default:{
                linearLayoutMainAnswerOneQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerOneQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerTwoQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerTwoQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerThreeQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerThreeQuizActivity.getContext(), ColorProvider.ColorCardBackground()));
                linearLayoutMainAnswerFourQuizActivity.setBackgroundColor(ContextCompat.getColor(
                        linearLayoutMainAnswerFourQuizActivity.getContext(), ColorProvider.ColorCardBackground()));

                textViewTagAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewTagAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewTagAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));

                textViewAnswerOneQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerOneQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerTwoQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerTwoQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerThreeQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerThreeQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
                textViewAnswerFourQuizActivity.setTextColor(ContextCompat.getColor(textViewAnswerFourQuizActivity.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }break;
        }
    }

    private void setStage() {
        switch (stage) {
            case 0: {
                imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 1: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 2: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 3: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 4: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 5: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFiveAnswered) {
                    if (stageFiveAnsweredCorrectly) {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 6: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFiveAnswered) {
                    if (stageFiveAnsweredCorrectly) {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSixAnswered) {
                    if (stageSixAnsweredCorrectly) {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 7: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFiveAnswered) {
                    if (stageFiveAnsweredCorrectly) {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSixAnswered) {
                    if (stageSixAnsweredCorrectly) {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSevenAnswered) {
                    if (stageSevenAnsweredCorrectly) {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 8: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFiveAnswered) {
                    if (stageFiveAnsweredCorrectly) {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSixAnswered) {
                    if (stageSixAnsweredCorrectly) {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSevenAnswered) {
                    if (stageSevenAnsweredCorrectly) {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageEightAnswered) {
                    if (stageEightAnsweredCorrectly) {
                        imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }
                imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 9: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFiveAnswered) {
                    if (stageFiveAnsweredCorrectly) {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSixAnswered) {
                    if (stageSixAnsweredCorrectly) {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSevenAnswered) {
                    if (stageSevenAnsweredCorrectly) {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageEightAnswered) {
                    if (stageEightAnsweredCorrectly) {
                        imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageNineAnswered) {
                    if (stageNineAnsweredCorrectly) {
                        imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }
                imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
            }
            break;

            case 10: {
                if (stageOneAnswered) {
                    if (stageOneAnsweredCorrectly) {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageOneQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }

                if (stageTwoAnswered) {
                    if (stageTwoAnsweredCorrectly) {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageTwoQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageThreeAnswered) {
                    if (stageThreeAnsweredCorrectly) {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageThreeQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFourAnswered) {
                    if (stageFourAnsweredCorrectly) {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFourQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageFiveAnswered) {
                    if (stageFiveAnsweredCorrectly) {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageFiveQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSixAnswered) {
                    if (stageSixAnsweredCorrectly) {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSixQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageSevenAnswered) {
                    if (stageSevenAnsweredCorrectly) {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageSevenQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageEightAnswered) {
                    if (stageEightAnsweredCorrectly) {
                        imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageEightQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageNineAnswered) {
                    if (stageNineAnsweredCorrectly) {
                        imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_green);
                    } else {
                        imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_red);
                    }
                } else {
                    imageViewStageNineQuizActivity.setImageResource(R.drawable.quiz_stage_box_un_selected);
                }

                if (stageTenAnswered) {
                    if (stageTenAnsweredCorrectly) {
                        imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_green);
                    } else {
                        imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_red);
                    }
                } else {
                    imageViewStageTenQuizActivity.setImageResource(R.drawable.quiz_stage_circle_un_selected);
                }
            }
            break;
        }
    }

    private void getSubjectQuiz(Context context) {
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(QuizActivity.this);
        progressDialog.setMessage("Fetching questions ....");
        progressDialog.setTitle("Preparing quiz");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();
        String url = URL_API + QUIZ_GET_SUBJECT_QUIZ;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_GET_SUBJECT_QUIZ " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    if (response != null && !response.isEmpty()) {
                        quizDataSetMainObjectModel = mGson.fromJson(response, QuizDataSetMainObjectModel.class);
                        error = quizDataSetMainObjectModel.isError();
                        errorMessage = quizDataSetMainObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(errorMessage, "alert");
                        } else {
                            quizDataSetObjectModels = quizDataSetMainObjectModel.getQuizDataSetObjectModels();
                            if (quizDataSetObjectModels != null) {
                                listOfQuizDataSetModel = quizDataSetObjectModels.getListOfQuizDataSetModel();
                                quizDifficultyGradient = quizDataSetObjectModels.getQuizDifficultyGradient();
                                if (listOfQuizDataSetModel != null) {
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Response " + String.valueOf(listOfQuizDataSetModel));
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Size " + String.valueOf(listOfQuizDataSetModel.size()));
                                }
                                Log.d(TAG, "JSON quizDifficultyGradient " + String.valueOf(quizDifficultyGradient));

                                if (listOfQuizDataSetModel != null) {
                                    if (listOfQuizDataSetModel.size() > 0) {
                                        if (quizDifficultyGradient > 0) {
                                            stage = 0;
                                            initializeQuiz();
                                        } else {
                                            setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                            Log.d(TAG, "Response is empty error");
                                        }
                                    } else {
                                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                        Log.d(TAG, "Response is empty error");
                                    }
                                } else {
                                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }
                    } else {
                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                        Log.d(TAG, "Response is empty error");
                    }

                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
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

                    params.put("subject_id", String.valueOf(subjectId));
                    Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                        setSnackbar("Something went wrong here, Please try again", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_GET_SUBJECT_QUIZ " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    if (response != null && !response.isEmpty()) {
                        quizDataSetMainObjectModel = mGson.fromJson(response, QuizDataSetMainObjectModel.class);
                        error = quizDataSetMainObjectModel.isError();
                        errorMessage = quizDataSetMainObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(errorMessage, "alert");
                        } else {
                            quizDataSetObjectModels = quizDataSetMainObjectModel.getQuizDataSetObjectModels();
                            if (quizDataSetObjectModels != null) {
                                listOfQuizDataSetModel = quizDataSetObjectModels.getListOfQuizDataSetModel();
                                quizDifficultyGradient = quizDataSetObjectModels.getQuizDifficultyGradient();
                                if (listOfQuizDataSetModel != null) {
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Response " + String.valueOf(listOfQuizDataSetModel));
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Size " + String.valueOf(listOfQuizDataSetModel.size()));
                                }
                                Log.d(TAG, "JSON quizDifficultyGradient " + String.valueOf(quizDifficultyGradient));

                                if (listOfQuizDataSetModel != null) {
                                    if (listOfQuizDataSetModel.size() > 0) {
                                        if (quizDifficultyGradient > 0) {
                                            stage = 0;
                                            initializeQuiz();
                                        } else {
                                            setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                            Log.d(TAG, "Response is empty error");
                                        }
                                    } else {
                                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                        Log.d(TAG, "Response is empty error");
                                    }
                                } else {
                                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }
                    } else {
                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                        Log.d(TAG, "Response is empty error");
                    }

                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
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

                    params.put("subject_id", String.valueOf(subjectId));
                    Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                        setSnackbar("Something went wrong here, Please try again", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void getChapterQuiz(Context context) {
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(QuizActivity.this);
        progressDialog.setMessage("Fetching questions ....");
        progressDialog.setTitle("Preparing quiz");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();
        String url = URL_API + QUIZ_GET_CHAPTER_QUIZ;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_GET_CHAPTER_QUIZ " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    if (response != null && !response.isEmpty()) {
                        quizDataSetMainObjectModel = mGson.fromJson(response, QuizDataSetMainObjectModel.class);
                        error = quizDataSetMainObjectModel.isError();
                        errorMessage = quizDataSetMainObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(errorMessage, "alert");
                        } else {
                            quizDataSetObjectModels = quizDataSetMainObjectModel.getQuizDataSetObjectModels();
                            if (quizDataSetObjectModels != null) {
                                listOfQuizDataSetModel = quizDataSetObjectModels.getListOfQuizDataSetModel();
                                quizDifficultyGradient = quizDataSetObjectModels.getQuizDifficultyGradient();
                                if (listOfQuizDataSetModel != null) {
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Response " + String.valueOf(listOfQuizDataSetModel));
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Size " + String.valueOf(listOfQuizDataSetModel.size()));
                                }
                                Log.d(TAG, "JSON quizDifficultyGradient " + String.valueOf(quizDifficultyGradient));

                                if (listOfQuizDataSetModel != null) {
                                    if (listOfQuizDataSetModel.size() > 0) {
                                        if (quizDifficultyGradient > 0) {
                                            stage = 0;
                                            initializeQuiz();
                                        } else {
                                            setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                            Log.d(TAG, "Response is empty error");
                                        }
                                    } else {
                                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                        Log.d(TAG, "Response is empty error");
                                    }
                                } else {
                                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }
                    } else {
                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                        Log.d(TAG, "Response is empty error");
                    }

                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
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

                    params.put("chapter_id", String.valueOf(chapterId));
                    Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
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
                        setSnackbar("Something went wrong here, Please try again", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_GET_CHAPTER_QUIZ " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    if (response != null && !response.isEmpty()) {
                        quizDataSetMainObjectModel = mGson.fromJson(response, QuizDataSetMainObjectModel.class);
                        error = quizDataSetMainObjectModel.isError();
                        errorMessage = quizDataSetMainObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(errorMessage, "alert");
                        } else {
                            quizDataSetObjectModels = quizDataSetMainObjectModel.getQuizDataSetObjectModels();
                            if (quizDataSetObjectModels != null) {
                                listOfQuizDataSetModel = quizDataSetObjectModels.getListOfQuizDataSetModel();
                                quizDifficultyGradient = quizDataSetObjectModels.getQuizDifficultyGradient();
                                if (listOfQuizDataSetModel != null) {
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Response " + String.valueOf(listOfQuizDataSetModel));
                                    Log.d(TAG, "JSON listOfQuizDataSetModel Size " + String.valueOf(listOfQuizDataSetModel.size()));
                                }
                                Log.d(TAG, "JSON quizDifficultyGradient " + String.valueOf(quizDifficultyGradient));

                                if (listOfQuizDataSetModel != null) {
                                    if (listOfQuizDataSetModel.size() > 0) {
                                        if (quizDifficultyGradient > 0) {
                                            stage = 0;
                                            initializeQuiz();
                                        } else {
                                            setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                            Log.d(TAG, "Response is empty error");
                                        }
                                    } else {
                                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                        Log.d(TAG, "Response is empty error");
                                    }
                                } else {
                                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }
                    } else {
                        setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
                        Log.d(TAG, "Response is empty error");
                    }

                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to fetch quiz questions. Please try again", "alert");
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

                    params.put("chapter_id", String.valueOf(chapterId));
                    Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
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
                        setSnackbar("Something went wrong here, Please try again", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void initializeQuiz() {
        quizDataSetModel = listOfQuizDataSetModel.get(stage);
        numberOfOptions = quizDataSetModel.getNumberOfOptions();

        Log.d(TAG, "numberOfOptions "+String.valueOf(numberOfOptions));
        Log.d(TAG, "stage "+String.valueOf(stage));

        if (quizDataSetModel.getQuestionHasText() > 0) {
            questionHasText = true;
            questionText = quizDataSetModel.getQuestion();
        } else {
            questionHasText = false;
        }

        if (quizDataSetModel.getQuestionHasImage() > 0) {
            questionHasImage = true;
            questionImageLink = quizDataSetModel.getQuestionImageLink();
        } else {
            questionHasImage = false;
            questionImageLink = "";
        }

        quizDatabaseId = quizDataSetModel.getQuizDatabaseId();
        answerTextOne = quizDataSetModel.getOptionA();
        answerTextTwo = quizDataSetModel.getOptionB();
        answerTextThree = quizDataSetModel.getOptionC();
        answerTextFour = quizDataSetModel.getOptionD();

        if(quizDataSetModel.getOptionAIsAnswer() > 0){
            answerIsAnswerOne = true;
        }else{
            answerIsAnswerOne = false;
        }

        if(quizDataSetModel.getOptionBIsAnswer() > 0){
            answerIsAnswerTwo = true;
        }else{
            answerIsAnswerTwo = false;
        }

        if(quizDataSetModel.getOptionCIsAnswer() > 0){
            answerIsAnswerThree = true;
        }else{
            answerIsAnswerThree = false;
        }

        if(quizDataSetModel.getOptionDIsAnswer() > 0){
            answerIsAnswerFour = true;
        }else{
            answerIsAnswerFour = false;
        }

        switch (stage) {
            case 0: {
                Log.d(TAG, "stage is 0");
                Log.d(TAG, "score is 0");
                score = 0;
                streak = 0;
                stageOneAnswered = false;
                stageTwoAnswered = false;
                stageThreeAnswered = false;
                stageFourAnswered = false;
                stageFiveAnswered = false;
                stageSixAnswered = false;
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageOneAnsweredCorrectly = false;
                stageTwoAnsweredCorrectly = false;
                stageThreeAnsweredCorrectly = false;
                stageFourAnsweredCorrectly = false;
                stageFiveAnsweredCorrectly = false;
                stageSixAnsweredCorrectly = false;
                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;

                textViewScoreQuizActivity.setText(String.valueOf(score));
                if(streak > 0){
                    textViewStreakQuizActivity.setVisibility(View.VISIBLE);
                    textViewStreakQuizActivity.setText("x "+String.valueOf(streak));
                }else{
                    textViewStreakQuizActivity.setVisibility(View.GONE);
                }
            }break;

            case 1: {
                stageTwoAnswered = false;
                stageThreeAnswered = false;
                stageFourAnswered = false;
                stageFiveAnswered = false;
                stageSixAnswered = false;
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageTwoAnsweredCorrectly = false;
                stageThreeAnsweredCorrectly = false;
                stageFourAnsweredCorrectly = false;
                stageFiveAnsweredCorrectly = false;
                stageSixAnsweredCorrectly = false;
                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 2: {
                stageThreeAnswered = false;
                stageFourAnswered = false;
                stageFiveAnswered = false;
                stageSixAnswered = false;
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageThreeAnsweredCorrectly = false;
                stageFourAnsweredCorrectly = false;
                stageFiveAnsweredCorrectly = false;
                stageSixAnsweredCorrectly = false;
                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 3: {
                stageFourAnswered = false;
                stageFiveAnswered = false;
                stageSixAnswered = false;
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageFourAnsweredCorrectly = false;
                stageFiveAnsweredCorrectly = false;
                stageSixAnsweredCorrectly = false;
                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 4: {
                stageFiveAnswered = false;
                stageSixAnswered = false;
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageFiveAnsweredCorrectly = false;
                stageSixAnsweredCorrectly = false;
                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 5: {
                stageSixAnswered = false;
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageSixAnsweredCorrectly = false;
                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 6: {
                stageSevenAnswered = false;
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageSevenAnsweredCorrectly = false;
                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 7: {
                stageEightAnswered = false;
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageEightAnsweredCorrectly = false;
                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 8: {
                stageNineAnswered = false;
                stageTenAnswered = false;

                stageNineAnsweredCorrectly = false;
                stageTenAnsweredCorrectly = false;
            }break;

            case 9: {
                stageTenAnswered = false;
                stageTenAnsweredCorrectly = false;
            }break;
        }

        setStage();
        setButton();
        setLife();
        setQuestion();
        setAnswers(this);
    }

    private void submitCorrectAnswerUsed(Context context) {
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading ....");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        String url = URL_API + QUIZ_SUBMIT_CORRECT_ANSWER;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_SUBMIT_CORRECT_ANSWER " + response);
                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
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

                    params.put("quiz_database_id", String.valueOf(quizDatabaseId));
                    Log.d(TAG, "quiz_database_id " + String.valueOf(quizDatabaseId));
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
                    Log.d(TAG, "Response QUIZ_SUBMIT_CORRECT_ANSWER " + response);
                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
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

                    params.put("quiz_database_id", String.valueOf(quizDatabaseId));
                    Log.d(TAG, "quiz_database_id " + String.valueOf(quizDatabaseId));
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void submitQuestionUsed(Context context) {
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Loading ....");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        String url = URL_API + QUIZ_SUBMIT_QUESTION_USED;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_SUBMIT_QUESTION_USED " + response);
                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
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

                    params.put("quiz_database_id", String.valueOf(quizDatabaseId));
                    Log.d(TAG, "quiz_database_id " + String.valueOf(quizDatabaseId));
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
                    Log.d(TAG, "Response QUIZ_SUBMIT_QUESTION_USED " + response);
                    progressDialog.dismiss();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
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

                    params.put("quiz_database_id", String.valueOf(quizDatabaseId));
                    Log.d(TAG, "quiz_database_id " + String.valueOf(quizDatabaseId));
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void submitFinalScoreAndExit(Context context) {
        final ProgressDialog progressDialog;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Please wait ....");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        String url = URL_API + QUIZ_SUBMIT_FINAL_SCORE;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response QUIZ_SUBMIT_FINAL_SCORE " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;
                    if (response != null && !response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            progressDialog.dismiss();
                        } else {
                            result = responseObjectModel.getResponse();
                            if(result){
                                setSnackbar("Score submitted !", "confirm");
                                progressDialog.dismiss();
                            }else{
                                setSnackbar("Unable to send score. Please try again", "alert");
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Unable to send score. Please try again", "alert");
                        progressDialog.dismiss();
                        Log.d(TAG, "Response is empty error");
                    }

                    finish();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to send score. Please try again", "alert");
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

                    params.put("subject_id", String.valueOf(subjectId));
                    Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                    params.put("chapter_id", String.valueOf(chapterId));
                    Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                    params.put("final_score", String.valueOf(score));
                    Log.d(TAG, "final_score " + String.valueOf(score));
                    params.put("type", type);
                    Log.d(TAG, "type " + type);

                    params.put("is_pop_quiz", String.valueOf(isPopQuiz));
                    Log.d(TAG, "is_pop_quiz " + String.valueOf(isPopQuiz));
                    params.put("session_id", String.valueOf(sessionId));
                    Log.d(TAG, "session_id " + String.valueOf(sessionId));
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
                    Log.d(TAG, "Response QUIZ_SUBMIT_FINAL_SCORE " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error, result;
                    String errorMessage;
                    if (response != null && !response.isEmpty()) {
                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                        error = responseObjectModel.isError();
                        errorMessage = responseObjectModel.getErrorMessage();

                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            progressDialog.dismiss();
                        } else {
                            result = responseObjectModel.getResponse();
                            if(result){
                                setSnackbar("Score submitted !", "confirm");
                                progressDialog.dismiss();
                            }else{
                                setSnackbar("Unable to send score. Please try again", "alert");
                                progressDialog.dismiss();
                            }
                        }
                    } else {
                        setSnackbar("Unable to send score. Please try again", "alert");
                        progressDialog.dismiss();
                        Log.d(TAG, "Response is empty error");
                    }

                    finish();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to send score. Please try again", "alert");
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

                    params.put("subject_id", String.valueOf(subjectId));
                    Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                    params.put("chapter_id", String.valueOf(chapterId));
                    Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                    params.put("final_score", String.valueOf(score));
                    Log.d(TAG, "final_score " + String.valueOf(score));
                    params.put("type", type);
                    Log.d(TAG, "type " + type);

                    params.put("is_pop_quiz", String.valueOf(isPopQuiz));
                    Log.d(TAG, "is_pop_quiz " + String.valueOf(isPopQuiz));
                    params.put("session_id", String.valueOf(sessionId));
                    Log.d(TAG, "session_id " + String.valueOf(sessionId));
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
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

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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
