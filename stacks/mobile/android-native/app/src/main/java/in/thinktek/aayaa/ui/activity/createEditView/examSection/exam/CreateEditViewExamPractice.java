package in.thinktek.aayaa.ui.activity.createEditView.examSection.exam;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_CREATE_PRACTICE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_GET_INDIVIDUAL_PRACTICE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_JOIN_PRACTICE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_LEAVE_PRACTICE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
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

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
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
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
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
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.github.clans.fab.FloatingActionMenu;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamPracticeModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamPracticeObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.model.response.ResponseWithIdObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.desk.ExamPracticeQuestionSolutionPaperActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfChaptersActivity;
import in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfStudentAnswersActivity;
import in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeResultListOfStudentsActivity;

public class CreateEditViewExamPractice extends AppCompatActivity {
    private static final String TAG = CreateEditViewExamPractice.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName, textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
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
    private boolean changesMade = false, canEdit = false, subjectSelected = false;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private String type = "create", activityTitle, subjectImageLink = "", subjectTitle = "",
            subjectAbb = "";
    private ProgressDialog progressDialog;
    int isPrivate = 0, isAllChapters = 0, subjectHasImage = 0, subjectId = 0, examPracticeId = 0;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "",
            examDate = "", examFromTime = "", examTillTime = "", examPracticeName = "",
            schoolName = "", schoolAbb = "", schoolImageLink = "", studentName = "", studentUserSubAccountType = "", studentImageLink = "", studentAbb = "",
            questionPaperLink = "", solutionPaperLink = "";
    int createdByHasImage = 0, passingScore = 0, maxScore = 0, schoolId = 0, schoolHasImage = 0,
            studentHasImage = 0, allChapters = 0, chaptersAdded = 0, isLive = 0, isExpired = 0,
            passingMarks = 0, questionPaperIsSet = 0, maxMarks = 0, highestMarksScored = 0,
            averageMarksScored = 0, lowestMarksScored = 0, isCreator = 0;
    private AlertDialog mAlertDialog;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    CheckBox checkBoxIsPrivate;
    CheckBox checkBoxIsAllChapters;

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

    int startYear, startMonth, startDay, hour, minute, examStartTimeMilliseconds;
    private int examPracticeResultId;

    FloatingActionMenu fabMenu;
    com.github.clans.fab.FloatingActionButton fabListOfStudents, fabListOfChapters,
            fabLeave, fabQuestionPaper, fabSolutionPaper, fabMyAnswerPaper;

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

        setContentView(R.layout.activity_create_edit_view_exam_practice);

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

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        checkBoxIsPrivate = findViewById(R.id.check_box_is_private);
        checkBoxIsAllChapters = findViewById(R.id.check_box_is_all_chapters);

        cardViewScore = findViewById(R.id.card_view_score);
        textViewScoreTitle = findViewById(R.id.text_view_score_title);
        linearLayoutScore = findViewById(R.id.linear_layout_score);
        textInputLayoutPassingScore = findViewById(R.id.text_input_layout_passing_score);
        editTextPassingScore = findViewById(R.id.edit_text_passing_score);
        textInputLayoutMaxScore = findViewById(R.id.text_input_layout_max_score);
        editTextMaxScore = findViewById(R.id.edit_text_max_score);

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

        fabMenu = findViewById(R.id.fab_menu);
        fabListOfStudents = findViewById(R.id.fab_list_of_students);
        fabListOfChapters = findViewById(R.id.fab_list_of_chapters);
        fabLeave = findViewById(R.id.fab_leave);
        fabQuestionPaper = findViewById(R.id.fab_question_paper);
        fabSolutionPaper = findViewById(R.id.fab_solution_paper);
        fabMyAnswerPaper = findViewById(R.id.fab_my_answer_paper);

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


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsPrivate.setText("Exam is private (Other students will not be able to join)");
        checkBoxIsPrivate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPrivate.setTypeface(mTypefaceSubHeading);
        checkBoxIsPrivate.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isPrivate = 1;
                } else {
                    isPrivate = 0;
                }
            }
        });

        checkBoxIsAllChapters.setText("All chapters of the subject are included in the exam");
        checkBoxIsAllChapters.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsAllChapters.setTypeface(mTypefaceSubHeading);
        checkBoxIsAllChapters.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isAllChapters = 1;
                } else {
                    isAllChapters = 0;
                }
            }
        });


        cardViewScore.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewScoreTitle.setText("Score - ");
        textViewScoreTitle.setTypeface(mTypefaceHeading);
        textViewScoreTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textInputLayoutPassingScore.setCounterEnabled(true);
        textInputLayoutPassingScore.setErrorEnabled(true);
        textInputLayoutPassingScore.setCounterMaxLength(3);
        textInputLayoutPassingScore.setTypeface(mTypefaceHeading);

        editTextPassingScore.setTypeface(mTypefaceSubHeading);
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

        editTextMaxScore.setTypeface(mTypefaceSubHeading);
        editTextMaxScore.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMaxScore.setHint("");
            editTextMaxScore.setHint("Max score");
            editTextMaxScore.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMaxScore.setHint("");
            textInputLayoutMaxScore.setHint("Max score");
        }


        cardViewExamDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewExamDateTimeTitle.setText("Exam date and time - ");
        textViewExamDateTimeTitle.setTypeface(mTypefaceHeading);
        textViewExamDateTimeTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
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
                setSnackbar("Pick a date 10 days from today !", "info");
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
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() + 864000000);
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
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setText("Subject - ");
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
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("select", "subject");
                    intent.putExtra("type", "student_subject");
                    intent.putExtra("activity_title", "Select subject");
                    intent.putExtra("id", USER_ACCOUNT_ID);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("select", "subject");
                    intent.putExtra("type", "guardian_subject");
                    intent.putExtra("activity_title", "Select subject");
                    intent.putExtra("id", USER_ACCOUNT_ID);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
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

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (changesMade) {
                    passingScore = Integer.parseInt(editTextPassingScore.getText().toString());
                    maxScore = Integer.parseInt(editTextMaxScore.getText().toString());

                    if (editTextPassingScore.getText().length() > 3) {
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
                    } else if (!subjectSelected) {
                        setSnackbar("Please select a subject", "alert");
                    } else if (passingScore >= maxScore) {
                        setSnackbar("Passing score cant be more than or equal to max score", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewExamPractice.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new practice exam");
                            } else {
                                progressDialog.setTitle("Updating practice exam");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();


                            examDate = editTextExamDate.getText().toString();
                            examFromTime = editTextExamFromTime.getText().toString();
                            examTillTime = editTextExamTillTime.getText().toString();

                            if (checkBoxIsPrivate.isChecked()) {
                                isPrivate = 1;
                            } else {
                                isPrivate = 0;
                            }

                            if (checkBoxIsAllChapters.isChecked()) {
                                isAllChapters = 1;
                            } else {
                                isAllChapters = 0;
                            }

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            examFromTime = examDate + " " + examFromTime;
                            examTillTime = examDate + " " + examTillTime;

                            final Context context = view.getContext();
                            String url = URL_API + EXAMS_CREATE_PRACTICE_EXAM;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EXAMS_CREATE_PRACTICE_EXAM " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error;

                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseWithIdObjectModel responseObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                examPracticeId = responseObjectModel.getResponseId();
                                                setSnackbar("Practice exam has been created", "info");
                                                progressDialog.dismiss();

                                                if(allChapters > 0){
                                                    finish();
                                                }else{
                                                    Intent intentListOfChapters = new Intent(view.getContext(), ExamPracticeListOfChaptersActivity.class);
                                                    intentListOfChapters.putExtra("exam_practice_id", examPracticeId);
                                                    intentListOfChapters.putExtra("can_edit", 1);
                                                    intentListOfChapters.putExtra("chapters_added", 0);
                                                    intentListOfChapters.putExtra("activity_title", "List of chapters of practice exam ");
                                                    startActivity(intentListOfChapters);
                                                    finish();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create practice exam. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create practice exam. Please try again", "alert");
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
                                        params.put("all_chapters", String.valueOf(isAllChapters));
                                        params.put("start_time", examFromTime);
                                        params.put("end_time", examTillTime);
                                        params.put("max_marks", String.valueOf(maxScore));
                                        params.put("passing_marks", String.valueOf(passingScore));
                                        params.put("is_private", String.valueOf(isPrivate));

                                        Log.d(TAG, "type" + type);
                                        Log.d(TAG, "subject_id" + String.valueOf(subjectId));
                                        Log.d(TAG, "all_chapters" + String.valueOf(isAllChapters));
                                        Log.d(TAG, "start_time" + examFromTime);
                                        Log.d(TAG, "end_time" + examTillTime);
                                        Log.d(TAG, "max_marks" + String.valueOf(maxScore));
                                        Log.d(TAG, "passing_marks" + String.valueOf(passingScore));
                                        Log.d(TAG, "is_private" + String.valueOf(isPrivate));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
                                        Log.d(TAG, "Response EXAMS_CREATE_PRACTICE_EXAM " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error;

                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseWithIdObjectModel responseObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                examPracticeId = responseObjectModel.getResponseId();
                                                setSnackbar("Practice exam has been created", "info");
                                                progressDialog.dismiss();

                                                if(allChapters > 0){
                                                    finish();
                                                }else{
                                                    Intent intentListOfChapters = new Intent(view.getContext(), ExamPracticeListOfChaptersActivity.class);
                                                    intentListOfChapters.putExtra("exam_practice_id", examPracticeId);
                                                    intentListOfChapters.putExtra("can_edit", 1);
                                                    intentListOfChapters.putExtra("chapters_added", 0);
                                                    intentListOfChapters.putExtra("activity_title", "List of chapters of practice exam ");
                                                    startActivity(intentListOfChapters);
                                                    finish();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create practice exam. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create practice exam. Please try again", "alert");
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
                                        params.put("all_chapters", String.valueOf(isAllChapters));
                                        params.put("start_time", examFromTime);
                                        params.put("end_time", examTillTime);
                                        params.put("max_marks", String.valueOf(maxScore));
                                        params.put("passing_marks", String.valueOf(passingScore));
                                        params.put("is_private", String.valueOf(isPrivate));

                                        Log.d(TAG, "type" + type);
                                        Log.d(TAG, "subject_id" + String.valueOf(subjectId));
                                        Log.d(TAG, "all_chapters" + String.valueOf(isAllChapters));
                                        Log.d(TAG, "start_time" + examFromTime);
                                        Log.d(TAG, "end_time" + examTillTime);
                                        Log.d(TAG, "max_marks" + String.valueOf(maxScore));
                                        Log.d(TAG, "passing_marks" + String.valueOf(passingScore));
                                        Log.d(TAG, "is_private" + String.valueOf(isPrivate));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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

        fabMenu = findViewById(R.id.fab_menu);
        fabMenu.setMenuButtonColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        fabLeave = findViewById(R.id.fab_leave);
        fabLeave.setColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabLeave.setColorPressed(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabLeave.setImageResource(R.drawable.ic_delete_white_24dp);
        fabLeave.setLabelText("Leave");
        fabLeave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(examPracticeResultId > 0){
                    if (General.isOnline()) {
                        progressDialog = new ProgressDialog(CreateEditViewExamPractice.this);
                        progressDialog.setMessage("Leaving ....");
                        progressDialog.setTitle("Leave practice exam");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        fabLeave.setEnabled(false);
                        String url = URL_API + EXAMS_LEAVE_PRACTICE_EXAM;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response EXAMS_LEAVE_PRACTICE_EXAM " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    fabLeave.setEnabled(true);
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
                                                setSnackbar("Done !", "confirm");
                                                progressDialog.dismiss();
                                            } else {
                                                setSnackbar("Unable to leave practice exam. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to leave practice exam. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabLeave.setEnabled(true);
                                    setSnackbar("Unable to leave practice exam. Please try again", "alert");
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

                                    params.put("exam_practice_id", String.valueOf(examPracticeId));
                                    Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
                                    params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));
                                    Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
                                    Log.d(TAG, "Response EXAMS_LEAVE_PRACTICE_EXAM " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    fabLeave.setEnabled(true);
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
                                                setSnackbar("Done !", "confirm");
                                                progressDialog.dismiss();
                                            } else {
                                                setSnackbar("Unable to leave practice exam. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to leave practice exam. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabLeave.setEnabled(true);
                                    setSnackbar("Unable to leave practice exam. Please try again", "alert");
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

                                    params.put("exam_practice_id", String.valueOf(examPracticeId));
                                    Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
                                    params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));
                                    Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
                    } else {
                        noInternetError();
                    }
                }else{
                    if (General.isOnline()) {
                        progressDialog = new ProgressDialog(CreateEditViewExamPractice.this);
                        progressDialog.setMessage("Joining ....");
                        progressDialog.setTitle("Join practice exam");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        fabLeave.setEnabled(false);
                        String url = URL_API + EXAMS_JOIN_PRACTICE_EXAM;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response EXAMS_JOIN_PRACTICE_EXAM " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    fabLeave.setEnabled(true);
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
                                                setSnackbar("Done !", "confirm");
                                                progressDialog.dismiss();
                                            } else {
                                                setSnackbar("Unable to join practice exam. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to join practice exam. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabLeave.setEnabled(true);
                                    setSnackbar("Unable to join practice exam. Please try again", "alert");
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

                                    params.put("exam_practice_id", String.valueOf(examPracticeId));
                                    Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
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
                                    Log.d(TAG, "Response EXAMS_JOIN_PRACTICE_EXAM " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    fabLeave.setEnabled(true);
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
                                                setSnackbar("Done !", "confirm");
                                                progressDialog.dismiss();
                                            } else {
                                                setSnackbar("Unable to join practice exam. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to join practice exam. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabLeave.setEnabled(true);
                                    setSnackbar("Unable to join practice exam. Please try again", "alert");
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

                                    params.put("exam_practice_id", String.valueOf(examPracticeId));
                                    Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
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
                    } else {
                        noInternetError();
                    }
                }
            }
        });


        fabListOfStudents = findViewById(R.id.fab_list_of_students);
        fabListOfStudents.setColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Student")));
        fabListOfStudents.setColorPressed(ContextCompat.getColor(this,
                ColorProvider.ColorAccent("Student")));
        fabListOfStudents.setImageResource(R.drawable.ic_contacts_white_24dp);
        fabListOfStudents.setLabelText("Students");
        fabListOfStudents.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentListOfStudents = new Intent(view.getContext(), ExamPracticeResultListOfStudentsActivity.class);
                intentListOfStudents.putExtra("exam_practice_id", examPracticeId);
                intentListOfStudents.putExtra("activity_title", "Student's enrolled for practice exam ");
                startActivity(intentListOfStudents);
            }
        });


        fabListOfChapters = findViewById(R.id.fab_list_of_chapters);
        fabListOfChapters.setColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Teacher")));
        fabListOfChapters.setColorPressed(ContextCompat.getColor(this,
                ColorProvider.ColorAccent("Teacher")));
        fabListOfChapters.setImageResource(R.drawable.ic_list_white_24dp);
        fabListOfChapters.setLabelText("Chapters");
        fabListOfChapters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int canAddRemoveChapters = 0;

                if(questionPaperIsSet > 0 || chaptersAdded > 0){
                    canAddRemoveChapters = 0;
                }else if(isLive > 0){
                    canAddRemoveChapters = 0;
                }else if(isExpired > 0){
                    canAddRemoveChapters = 0;
                }else if(isCreator > 0){
                    canAddRemoveChapters = 1;
                }

                Intent intentListOfChapters = new Intent(view.getContext(), ExamPracticeListOfChaptersActivity.class);
                intentListOfChapters.putExtra("exam_practice_id", examPracticeId);
                intentListOfChapters.putExtra("can_edit", canAddRemoveChapters);
                intentListOfChapters.putExtra("chapters_added", chaptersAdded);
                intentListOfChapters.putExtra("activity_title", "List of chapters of practice exam ");
                startActivity(intentListOfChapters);
            }
        });


        fabQuestionPaper = findViewById(R.id.fab_question_paper);
        fabQuestionPaper.setColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Teacher")));
        fabQuestionPaper.setColorPressed(ContextCompat.getColor(this,
                ColorProvider.ColorAccent("Teacher")));
        fabQuestionPaper.setImageResource(R.drawable.ic_assignment_late_white_24dp);
        fabQuestionPaper.setLabelText("Question paper");
        fabQuestionPaper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (questionPaperIsSet == 0) {
                    setSnackbar("Question paper not yet set", "info");
                } else if (isExpired > 0 || isLive > 0) {
                    Intent intentQuestionPaper = new Intent(view.getContext(), ExamPracticeQuestionSolutionPaperActivity.class);
                    intentQuestionPaper.putExtra("exam_practice_id", examPracticeId);
                    intentQuestionPaper.putExtra("paper_link", questionPaperLink);
                    intentQuestionPaper.putExtra("is_question_paper", 1);
                    intentQuestionPaper.putExtra("exam_practice_name", examPracticeName);
                    intentQuestionPaper.putExtra("activity_title", "Practice exam question paper");
                    startActivity(intentQuestionPaper);
                }
            }
        });


        fabSolutionPaper = findViewById(R.id.fab_solution_paper);
        fabSolutionPaper.setColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary("Teacher")));
        fabSolutionPaper.setColorPressed(ContextCompat.getColor(this,
                ColorProvider.ColorAccent("Teacher")));
        fabSolutionPaper.setImageResource(R.drawable.ic_assignment_turned_in_white_24dp);
        fabSolutionPaper.setLabelText("Solution paper");
        fabSolutionPaper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (questionPaperIsSet == 0) {
                    setSnackbar("Solution paper not available yet", "info");
                } else if (isLive > 0) {
                    setSnackbar("Exam is going on", "info");
                } else if (isExpired > 0) {
                    Intent intentSolutionPaper = new Intent(view.getContext(), ExamPracticeQuestionSolutionPaperActivity.class);
                    intentSolutionPaper.putExtra("exam_practice_id", examPracticeId);
                    intentSolutionPaper.putExtra("paper_link", solutionPaperLink);
                    intentSolutionPaper.putExtra("is_question_paper", 0);
                    intentSolutionPaper.putExtra("exam_practice_name", examPracticeName);
                    intentSolutionPaper.putExtra("activity_title", "Practice exam solution paper");
                    startActivity(intentSolutionPaper);
                }
            }
        });

        fabMyAnswerPaper = findViewById(R.id.fab_my_answer_paper);
        fabMyAnswerPaper.setColorNormal(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabMyAnswerPaper.setColorPressed(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabMyAnswerPaper.setImageResource(R.drawable.ic_assignment_white_24dp);
        fabMyAnswerPaper.setLabelText("Your answer paper");
        fabMyAnswerPaper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (questionPaperIsSet == 0) {
                    setSnackbar("Answer paper not available yet", "info");
                } else {
                    Intent intentAnswerPaper = new Intent(view.getContext(), ExamPracticeListOfStudentAnswersActivity.class);
                    intentAnswerPaper.putExtra("exam_practice_result_id", examPracticeResultId);
                    intentAnswerPaper.putExtra("is_live", isLive);
                    intentAnswerPaper.putExtra("is_expired", isExpired);
                    intentAnswerPaper.putExtra("just_view", 0);
                    intentAnswerPaper.putExtra("show_student_answers", 1);
                    intentAnswerPaper.putExtra("activity_title", "Your practice exam answer paper");
                    startActivity(intentAnswerPaper);
                }
            }
        });


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a practice exam";
        } else {
            /*Get individual exam*/
            examPracticeId = getIntent().getIntExtra("exam_practice_id", 0);
            if (examPracticeId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewExamPractice.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching exam practice details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EXAMS_GET_INDIVIDUAL_PRACTICE_EXAM;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_PRACTICE_EXAM " + response);
                            performOnIndividualResponse(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get exam practice details. Please try again", "info");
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

                            params.put("exam_practice_id", String.valueOf(examPracticeId));
                            Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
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
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_PRACTICE_EXAM " + response);
                            performOnIndividualResponse(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get exam practice details. Please try again", "info");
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

                            params.put("exam_practice_id", String.valueOf(examPracticeId));
                            Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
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
                    fabEdit.setVisibility(GONE);
                    fabMenu.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.setVisibility(GONE);
                        fabMenu.setVisibility(GONE);
                    } else {
                        if(isAllChapters > 0){
                            fabListOfChapters.setVisibility(GONE);
                        }else{
                            fabListOfChapters.setVisibility(VISIBLE);
                        }

                        if(isPrivate > 0){
                            fabListOfStudents.setVisibility(GONE);
                        }else{
                            fabListOfStudents.setVisibility(VISIBLE);
                        }

                        fabQuestionPaper.setVisibility(GONE);
                        fabSolutionPaper.setVisibility(GONE);
                        fabMyAnswerPaper.setVisibility(GONE);

                        if (isCreator > 0) {
                            if (questionPaperIsSet > 0) {
                                fabEdit.setVisibility(GONE);
                            } else {
                                if(isLive > 0){
                                    fabEdit.setVisibility(GONE);
                                    if(USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                                        fabMyAnswerPaper.setVisibility(GONE);
                                    }else{
                                        fabMyAnswerPaper.setVisibility(VISIBLE);
                                    }
                                }else if(isExpired > 0){
                                    fabEdit.setVisibility(GONE);
                                    fabQuestionPaper.setVisibility(VISIBLE);
                                    fabSolutionPaper.setVisibility(VISIBLE);
                                    if(USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                                        fabMyAnswerPaper.setVisibility(GONE);
                                    }else{
                                        fabMyAnswerPaper.setVisibility(VISIBLE);
                                    }
                                }else{
                                    fabEdit.setVisibility(VISIBLE);
                                }
                            }
                        } else {
                            fabEdit.setVisibility(GONE);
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

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualExamPracticeModel individualExamPracticeModel;

        if (!response.isEmpty()) {
            IndividualExamPracticeObjectModel individualExamPracticeObjectModel = mGson.fromJson(response, IndividualExamPracticeObjectModel.class);
            error = individualExamPracticeObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get  exam practice details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualExamPracticeModel = individualExamPracticeObjectModel.getIndividualExamPracticeModel();
                if (individualExamPracticeModel != null) {
                    /*Set model variables and call setView*/
                    examPracticeId = individualExamPracticeModel.getExamPracticeId();

                    schoolId = individualExamPracticeModel.getSchoolId();
                    schoolName = individualExamPracticeModel.getSchoolName();
                    schoolAbb = individualExamPracticeModel.getSchoolAbb();
                    schoolHasImage = individualExamPracticeModel.getSchoolHasImage();
                    schoolImageLink = individualExamPracticeModel.getSchoolImageLink();

                    studentName = individualExamPracticeModel.getStudentName();
                    studentUserSubAccountType = individualExamPracticeModel.getStudentUserSubAccountType();
                    studentHasImage = individualExamPracticeModel.getStudentHasImage();
                    studentImageLink = individualExamPracticeModel.getStudentImageLink();
                    studentAbb = individualExamPracticeModel.getStudentAbb();

                    isDeleted = individualExamPracticeModel.getIsDeleted();
                    isPrivate = individualExamPracticeModel.getIsPrivate();
                    allChapters = individualExamPracticeModel.getAllChapters();
                    chaptersAdded = individualExamPracticeModel.getChaptersAdded();
                    isLive = individualExamPracticeModel.getIsLive();
                    isExpired = individualExamPracticeModel.getIsExpired();

                    examDate = individualExamPracticeModel.getExamDate();
                    examFromTime = individualExamPracticeModel.getStartTime();
                    examTillTime = individualExamPracticeModel.getEndTime();
                    maxMarks = individualExamPracticeModel.getMaxMarks();
                    passingMarks = individualExamPracticeModel.getPassingMarks();
                    questionPaperIsSet = individualExamPracticeModel.getQuestionPaperIsSet();
                    questionPaperLink = individualExamPracticeModel.getQuestionPaperLink();
                    solutionPaperLink = individualExamPracticeModel.getSolutionPaperLink();

                    subjectTitle = individualExamPracticeModel.getSubjectTitle();
                    subjectHasImage = individualExamPracticeModel.getSubjectHasImage();
                    subjectImageLink = individualExamPracticeModel.getSubjectImageLink();
                    subjectAbb = individualExamPracticeModel.getSubjectAbb();

                    highestMarksScored = individualExamPracticeModel.getHighestMarksScored();
                    averageMarksScored = individualExamPracticeModel.getAverageMarksScored();
                    lowestMarksScored = individualExamPracticeModel.getLowestMarksScored();

                    isCreator = individualExamPracticeModel.getIsDeleted();

                    createdByName = individualExamPracticeModel.getCreatedByUserName();
                    createdByHasImage = individualExamPracticeModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualExamPracticeModel.getCreatedByUserImageLink();
                    createdByAbb = individualExamPracticeModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualExamPracticeModel.getCreatedByUserSubAccountType();
                    createdByDate = individualExamPracticeModel.getDateCreated();
                    createdByDateTag = individualExamPracticeModel.getDateModified();

                    examStartTimeMilliseconds = individualExamPracticeModel.getExamStartTimeMilliseconds();
                    examPracticeResultId = individualExamPracticeModel.getExamPracticeResultId();

                    examPracticeName = subjectTitle+" exam at "+examDate;

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get exam practice details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get exam practice details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewDetails.setVisibility(VISIBLE);
            cardViewScore.setVisibility(VISIBLE);
            cardViewExamDateTime.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewDetails.setVisibility(VISIBLE);
            cardViewScore.setVisibility(VISIBLE);
            cardViewExamDateTime.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxIsPrivate.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxIsAllChapters.setEnabled(true);

            textInputLayoutPassingScore.setEnabled(true);
            textInputLayoutMaxScore.setEnabled(true);
            textInputLayoutExamDate.setEnabled(true);
            textInputLayoutExamFromTime.setEnabled(true);
            textInputLayoutExamTillTime.setEnabled(true);

            editTextPassingScore.setEnabled(true);
            editTextMaxScore.setEnabled(true);
            editTextExamDate.setEnabled(true);
            editTextExamFromTime.setEnabled(true);
            editTextExamTillTime.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsPrivate.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxIsAllChapters.setEnabled(false);

            textInputLayoutPassingScore.setEnabled(false);
            textInputLayoutMaxScore.setEnabled(false);
            textInputLayoutExamDate.setEnabled(false);
            textInputLayoutExamFromTime.setEnabled(false);
            textInputLayoutExamTillTime.setEnabled(false);

            editTextPassingScore.setEnabled(false);
            editTextMaxScore.setEnabled(false);
            editTextExamDate.setEnabled(false);
            editTextExamFromTime.setEnabled(false);
            editTextExamTillTime.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if(examPracticeResultId > 0){
            fabLeave.setImageResource(R.drawable.ic_delete_white_24dp);
            fabLeave.setLabelText("Leave");
        }else{
            fabLeave.setImageResource(R.drawable.ic_check_white_24dp);
            fabLeave.setLabelText("Join");
        }

        if(type.equalsIgnoreCase("create")){
            /*Do nothing*/
        }else{
            if(canEdit){
                activityTitle = "Edit - "+examPracticeName;
            }else{
                activityTitle = examPracticeName;
            }
        }

        textViewActivityTitle.setText(activityTitle);

        editTextPassingScore.setText(String.valueOf(passingScore));

        editTextMaxScore.setText(String.valueOf(maxScore));

        if (!examDate.equalsIgnoreCase("")) {
            editTextExamDate.setText(examDate);
        }

        if (!examFromTime.equalsIgnoreCase("")) {
            editTextExamFromTime.setText(examFromTime);
        }

        if (!examTillTime.equalsIgnoreCase("")) {
            editTextExamTillTime.setText(examTillTime);
        }

        if (isPrivate > 0) {
            checkBoxIsPrivate.setChecked(true);
        } else {
            checkBoxIsPrivate.setChecked(false);
        }

        if (isAllChapters > 0) {
            checkBoxIsAllChapters.setChecked(true);
        } else {
            checkBoxIsAllChapters.setChecked(false);
        }

        if (subjectSelected) {
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        } else {
            AnimationHelper.collapse(linearLayoutMainSubject);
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
        }

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(), ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(), ColorProvider.ColorSecondaryText()));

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
                            ActivityCompat.requestPermissions(CreateEditViewExamPractice.this,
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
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
            if (requestCode == REQUEST_SELECT_SUBJECT) {
                subjectSelected = false;
                setSnackbar("Failed to select subject", "alert");
                setViews(this);
            }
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
