package in.thinktek.aayaa.ui.activity.createEditView.desk;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SESSION_GET_INDIVIDUAL_SESSION;
import static in.thinktek.aayaa.tools.AppConstants.SESSION_START_VIDEO_LECTURE;
import static in.thinktek.aayaa.tools.AppConstants.SESSION_START_VIDEO_LECTURE_QUIZ;
import static in.thinktek.aayaa.tools.AppConstants.SESSION_UPDATE_SESSION;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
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
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.ServerValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import cn.iwgang.countdownview.CountdownView;
import cn.iwgang.countdownview.DynamicConfig;
import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.desk.IndividualSessionModel;
import in.thinktek.aayaa.model.individual.desk.IndividualSessionObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.QuizActivity;
import in.thinktek.aayaa.ui.activity.VideoCallActivity;
import in.thinktek.aayaa.ui.activity.chat.SessionChatActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanListActivity;
import in.thinktek.aayaa.ui.activity.list.quiz.PopQuizLeaderBoardActivity;
import in.thinktek.aayaa.ui.activity.viewpager.VideoLectureQuizGroupsActivity;
import in.thinktek.aayaa.ui.activity.viewpager.VideoQuizMainActivity;
import timber.log.Timber;

public class CreateEditViewSessionActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewSessionActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private FloatingActionButton fabSend, fabEdit;
    private boolean changesMade = false, canEdit = false, chapterSelected = false;
    private static final int REQUEST_SELECT_CHAPTER = 999;
    private String type = "create", activityTitle = "";
    private ProgressDialog progressDialog;
    String schoolName = "", schoolAbb = "", schoolImageLink = "", classroomTitle = "", classroomAbb = "", classroomImageLink = "",
            subjectTitle = "", subjectAbb = "", subjectImageLink = "", divisionName = "", divisionAbb = "",
            divisionImageLink = "", teacherName = "", teacherUserSubAccountType = "", teacherImageLink = "",
            teacherAbb = "", sessionDate = "", sessionTitle = "", sessionDescription = "",
            sessionChatRoom = "", chapterName = "", chapterPosition = "", lectureTimeStamp = "",
            firebaseFirstMessageSessionChatId = "", chapterImageLink = "", classroomFloor = "", videoLectureRoomName = "";
    int sessionId = 0, schoolId = 0, schoolHasImage = 0, classroomHasImage = 0,
            subjectHasImage = 0, divisionHasImage = 0, teacherHasImage = 0, sessionNumber = 0, isClosed = 0,
            activateSessionChat = 0, chapterId = 0, lectureIsInProcess = 0, lectureIsOver = 0,
            startTimeMilli = 0, sessionCreated = 0, subjectId = 0, guestSchoolId = 0, chapterHasImage = 0,
            hasPopQuiz = 0, quizIsActive = 0, hasVideoLecture = 0, hasVideoLectureQuiz = 0, videoLectureStarted = 0,
            videoLectureQuizStarted = 0, divisionHasVideoLectureQuizGroups = 0, numberOfQuestionsVideoLectureQuiz = 0,
            videoLectureQuizOver = 0, videoLectureOver = 0;

    private AyaRealtimeNode databaseReferenceMain,
            databaseReferenceFixedChats, databaseReferenceSessionChatRoomChat, databaseReferenceSessionChatRoom,
            databaseReferenceSessionChatRoomBody, databaseReferenceSessionChatRoomIsTyping,
            databaseReferenceSessionChatRoomTypingCount;

    private AlertDialog mAlertDialog;

    CardView cardViewHeader;
    LinearLayout linearLayoutHeader;
    LinearLayout linearLayoutStartsInTime;
    TextView textViewStartsIn;
    CountdownView countdownViewStartsInCountDown;
    TextView textViewSessionDate;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    CheckBox checkBoxActivateSessionChat;
    CheckBox checkBoxHasPopQuiz;
    CheckBox checkBoxHasVideoLecture;
    CheckBox checkBoxHasVideoLectureQuiz;
    TextInputLayout textInputLayoutNumberOfQuestionsVideoLectureQuiz;
    EditText editTextNumberOfQuestionsVideoLectureQuiz;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewSubject;
    TextView textViewSubjectTag;
    LinearLayout linearLayoutMainSubject;
    RelativeLayout relativeLayoutImageMainSubject;
    RelativeLayout relativeLayoutOuterCircleImageViewSubject;
    CircleImageView circleImageViewPicSubject;
    RelativeLayout relativeLayoutInnerTextViewSubject;
    TextView textViewAbbSubject;
    TextView textViewSubjectTitle;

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

    CardView cardViewTeacher;
    TextView textViewTeacherTag;
    LinearLayout linearLayoutMainTeacher;
    RelativeLayout relativeLayoutImageMainTeacher;
    RelativeLayout relativeLayoutOuterCircleImageViewTeacher;
    CircleImageView circleImageViewPicTeacher;
    RelativeLayout relativeLayoutInnerTextViewTeacher;
    TextView textViewAbbTeacher;
    TextView textViewTeacherTitle;

    CardView cardViewDivision;
    TextView textViewDivisionTag;
    LinearLayout linearLayoutMainDivision;
    RelativeLayout relativeLayoutImageMainDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewDivision;
    CircleImageView circleImageViewPicDivision;
    RelativeLayout relativeLayoutInnerTextViewDivision;
    TextView textViewAbbDivision;
    TextView textViewDivisionTitle;

    CardView cardViewClassroom;
    TextView textViewClassroomTag;
    LinearLayout linearLayoutMainClassroom;
    RelativeLayout relativeLayoutImageMainClassroom;
    RelativeLayout relativeLayoutOuterCircleImageViewClassroom;
    CircleImageView circleImageViewPicClassroom;
    RelativeLayout relativeLayoutInnerTextViewClassroom;
    TextView textViewAbbClassroom;
    TextView textViewClassroomTitle;
    TextView textViewClassroomFloor;

    CardView cardViewOpenSessionChat;
    Button buttonOpenSessionChat;

    CardView cardViewViewLessonPlans;
    Button buttonViewLessonPlans;

    CardView cardViewPopQuiz;
    Button buttonPopQuiz;

    CardView cardViewVideoLecture;
    Button buttonVideoLecture;

    CardView cardViewVideoLectureQuiz;
    Button buttonVideoLectureQuiz;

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

        setContentView(R.layout.activity_create_edit_view_session);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Timber.tag(TAG).d("settingTheme %s", String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Timber.tag(TAG).d("setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Timber.tag(TAG).d("setStatusBarColor TRANSPARENT");
            }
        }

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        AppBarLayout appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        ScrollView scrollView = findViewById(R.id.scroll_view);
        LinearLayout linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewHeader = findViewById(R.id.card_view_header);
        linearLayoutHeader = findViewById(R.id.linear_layout_header);
        linearLayoutStartsInTime = findViewById(R.id.linear_layout_starts_in_time);
        textViewStartsIn = findViewById(R.id.text_view_starts_in);
        countdownViewStartsInCountDown = findViewById(R.id.count_down_view_starts_in_countdown);
        textViewSessionDate = findViewById(R.id.text_view_session_date);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        checkBoxActivateSessionChat = findViewById(R.id.check_box_activate_session_chat);
        checkBoxHasPopQuiz = findViewById(R.id.check_box_has_pop_quiz);
        checkBoxHasVideoLecture = findViewById(R.id.check_box_has_video_lecture);
        checkBoxHasVideoLectureQuiz = findViewById(R.id.check_box_has_video_lecture_quiz);
        textInputLayoutNumberOfQuestionsVideoLectureQuiz = findViewById(R.id.text_input_layout_number_of_questions_video_lecture_quiz);
        editTextNumberOfQuestionsVideoLectureQuiz = findViewById(R.id.edit_text_number_of_questions_video_lecture_quiz);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewSubject = findViewById(R.id.card_view_subject);
        textViewSubjectTag = findViewById(R.id.text_view_subject_tag);
        linearLayoutMainSubject = findViewById(R.id.linear_layout_main_subject);
        relativeLayoutImageMainSubject = findViewById(R.id.relative_layout_image_main_subject);
        relativeLayoutOuterCircleImageViewSubject = findViewById(R.id.relative_layout_outer_circle_image_view_subject);
        circleImageViewPicSubject = findViewById(R.id.circle_image_view_pic_subject);
        relativeLayoutInnerTextViewSubject = findViewById(R.id.relative_layout_inner_text_view_subject);
        textViewAbbSubject = findViewById(R.id.text_view_abb_subject);
        textViewSubjectTitle = findViewById(R.id.text_view_subject_title);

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

        cardViewTeacher = findViewById(R.id.card_view_teacher);
        textViewTeacherTag = findViewById(R.id.text_view_teacher_tag);
        linearLayoutMainTeacher = findViewById(R.id.linear_layout_main_teacher);
        relativeLayoutImageMainTeacher = findViewById(R.id.relative_layout_image_main_teacher);
        relativeLayoutOuterCircleImageViewTeacher = findViewById(R.id.relative_layout_outer_circle_image_view_teacher);
        circleImageViewPicTeacher = findViewById(R.id.circle_image_view_pic_teacher);
        relativeLayoutInnerTextViewTeacher = findViewById(R.id.relative_layout_inner_text_view_teacher);
        textViewAbbTeacher = findViewById(R.id.text_view_abb_teacher);
        textViewTeacherTitle = findViewById(R.id.text_view_teacher_title);

        cardViewDivision = findViewById(R.id.card_view_division);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);

        cardViewClassroom = findViewById(R.id.card_view_classroom);
        textViewClassroomTag = findViewById(R.id.text_view_classroom_tag);
        linearLayoutMainClassroom = findViewById(R.id.linear_layout_main_classroom);
        relativeLayoutImageMainClassroom = findViewById(R.id.relative_layout_image_main_classroom);
        relativeLayoutOuterCircleImageViewClassroom = findViewById(R.id.relative_layout_outer_circle_image_view_classroom);
        circleImageViewPicClassroom = findViewById(R.id.circle_image_view_pic_classroom);
        relativeLayoutInnerTextViewClassroom = findViewById(R.id.relative_layout_inner_text_view_classroom);
        textViewAbbClassroom = findViewById(R.id.text_view_abb_classroom);
        textViewClassroomTitle = findViewById(R.id.text_view_classroom_title);
        textViewClassroomFloor = findViewById(R.id.text_view_classroom_floor);

        cardViewOpenSessionChat = findViewById(R.id.card_view_open_session_chat);
        buttonOpenSessionChat = findViewById(R.id.button_open_session_chat);

        cardViewPopQuiz = findViewById(R.id.card_view_view_pop_quiz);
        buttonPopQuiz = findViewById(R.id.button_pop_quiz);

        cardViewVideoLecture = findViewById(R.id.card_view_video_lecture);
        buttonVideoLecture = findViewById(R.id.button_video_lecture);

        cardViewVideoLectureQuiz = findViewById(R.id.card_view_video_lecture_quiz);
        buttonVideoLectureQuiz = findViewById(R.id.button_video_lecture_quiz);

        cardViewViewLessonPlans = findViewById(R.id.card_view_view_lesson_plans);
        buttonViewLessonPlans = findViewById(R.id.button_view_lesson_plans);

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
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)),
                    PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        if (activityTitle.length() > 30) {
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewHeader.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStartsIn.setText("Starts in - ");
        textViewStartsIn.setTypeface(mTypefaceSubHeading);
        textViewStartsIn.setTextColor(ContextCompat.getColor(textViewStartsIn.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSessionDate.setTypeface(mTypefaceHeading);
        textViewSessionDate.setTextColor(ContextCompat.getColor(textViewSessionDate.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (activateSessionChat == 0) {
            checkBoxActivateSessionChat.setChecked(false);
        } else {
            checkBoxActivateSessionChat.setChecked(true);
        }
        checkBoxActivateSessionChat.setText("Activate session chat");
        checkBoxActivateSessionChat.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxActivateSessionChat.setTypeface(mTypefaceSubHeading);
        checkBoxActivateSessionChat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    activateSessionChat = 1;
                } else {
                    activateSessionChat = 0;
                }
            }
        });

        if (hasPopQuiz == 0) {
            checkBoxHasPopQuiz.setChecked(false);
        } else {
            checkBoxHasPopQuiz.setChecked(true);
        }
        checkBoxHasPopQuiz.setText("Has pop quiz");
        checkBoxHasPopQuiz.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasPopQuiz.setTypeface(mTypefaceSubHeading);
        checkBoxHasPopQuiz.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasPopQuiz = 1;
                } else {
                    hasPopQuiz = 0;
                }
            }
        });

        if (hasVideoLecture == 0) {
            checkBoxHasVideoLecture.setChecked(false);
        } else {
            checkBoxHasVideoLecture.setChecked(true);
        }
        checkBoxHasVideoLecture.setText("Has video lecture");
        checkBoxHasVideoLecture.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasVideoLecture.setTypeface(mTypefaceSubHeading);
        checkBoxHasVideoLecture.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasVideoLecture = 1;
                } else {
                    hasVideoLecture = 0;
                }
            }
        });

        if (hasVideoLectureQuiz == 0) {
            checkBoxHasVideoLectureQuiz.setChecked(false);
        } else {
            checkBoxHasVideoLectureQuiz.setChecked(true);
        }
        checkBoxHasVideoLectureQuiz.setText("Has video lecture quiz");
        checkBoxHasVideoLectureQuiz.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasVideoLectureQuiz.setTypeface(mTypefaceSubHeading);
        checkBoxHasVideoLectureQuiz.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                    if (b) {
                        if(!chapterSelected){
                            setSnackbar("Please select a chapter first", "alert");
                            checkBoxHasVideoLectureQuiz.setChecked(false);
                            hasVideoLectureQuiz = 0;
                        }else if(divisionHasVideoLectureQuizGroups > 0){
                            hasVideoLectureQuiz = 1;
                            AnimationHelper.expand(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                            AnimationHelper.expand(cardViewVideoLectureQuiz);
                            //cardViewVideoLectureQuiz.setVisibility(VISIBLE);
                        }else{
                            showAlertDialog("Video lecture quiz groups",
                                    "This division does not have video lecture quiz groups, Would you like to create one right now ?",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialogInterface, int i) {
                                            Timber.tag(TAG).d("Make groups for video lecture CLICKED");
                                            Intent launchNewIntent = new Intent(compoundButton.getContext(),
                                                    VideoLectureQuizGroupsActivity.class);
                                            launchNewIntent.putExtra("session_id", sessionId);
                                            launchNewIntent.putExtra("school_div_id", 0);
                                            launchNewIntent.putExtra("pager_position", 0);
                                            launchNewIntent.putExtra("activity_title", "Video lecture quiz groups for "
                                                    + divisionName);
                                            startActivity(launchNewIntent);
                                        }
                                    },
                                    "Yes",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialogInterface, int i) {
                                            if (mAlertDialog != null && mAlertDialog.isShowing()) {
                                                mAlertDialog.dismiss();
                                                checkBoxHasVideoLectureQuiz.setChecked(false);
                                            }
                                        }
                                    },
                                    "No"
                            );
                        }
                    } else {
                        hasVideoLectureQuiz = 0;
                        AnimationHelper.collapse(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                        AnimationHelper.collapse(cardViewVideoLectureQuiz);
                        //cardViewVideoLectureQuiz.setVisibility(GONE);
                    }
                }else{
                    checkBoxHasVideoLectureQuiz.setEnabled(false);
                }
            }
        });

        textInputLayoutNumberOfQuestionsVideoLectureQuiz.setCounterEnabled(true);
        textInputLayoutNumberOfQuestionsVideoLectureQuiz.setErrorEnabled(true);
        textInputLayoutNumberOfQuestionsVideoLectureQuiz.setCounterMaxLength(2);
        textInputLayoutNumberOfQuestionsVideoLectureQuiz.setTypeface(mTypefaceHeading);

        editTextNumberOfQuestionsVideoLectureQuiz.setTypeface(mTypefaceSubHeading);
        editTextNumberOfQuestionsVideoLectureQuiz.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfQuestionsVideoLectureQuiz.setHint("");
            editTextNumberOfQuestionsVideoLectureQuiz.setHint("Number of questions");
            editTextNumberOfQuestionsVideoLectureQuiz.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfQuestionsVideoLectureQuiz.setHint("");
            textInputLayoutNumberOfQuestionsVideoLectureQuiz.setHint("Number of questions");
        }

        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Session title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Session title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Session description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Session description");
        }


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setText("Subject -");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


        cardViewChapter.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewChapterTag.setText("Chapter -");
        textViewChapterTag.setTypeface(mTypefaceSubHeading);
        textViewChapterTag.setTextColor(ContextCompat.getColor(textViewChapterTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewChapterTitle.setTypeface(mTypefaceHeading);
        textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectChapter.setTypeface(mTypefaceHeading);
        buttonSelectChapter.setBackgroundColor(ContextCompat.getColor(buttonSelectChapter.getContext(), R.color.ColorButtonSelect));
        buttonSelectChapter.setTextColor(ContextCompat.getColor(buttonSelectChapter.getContext(), R.color.ColorWhite));
        buttonSelectChapter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select chapter");
                intent.putExtra("select", "chapter");
                intent.putExtra("type", "subject");
                intent.putExtra("id", subjectId);
                startActivityForResult(intent, REQUEST_SELECT_CHAPTER);
            }
        });


        cardViewTeacher.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewTeacherTag.setText("Teacher -");
        textViewTeacherTag.setTypeface(mTypefaceSubHeading);
        textViewTeacherTag.setTextColor(ContextCompat.getColor(textViewTeacherTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewTeacherTitle.setTypeface(mTypefaceHeading);


        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDivisionTag.setText("Division -");
        textViewDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewDivisionTitle.setTypeface(mTypefaceHeading);
        textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


        cardViewClassroom.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassroomTag.setText("Classroom -");
        textViewClassroomTag.setTypeface(mTypefaceSubHeading);
        textViewClassroomTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewClassroomTitle.setTypeface(mTypefaceHeading);
        textViewClassroomTitle.setTextColor(ContextCompat.getColor(textViewClassroomTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewClassroomFloor.setTypeface(mTypefaceSubHeading);
        textViewClassroomFloor.setTextColor(ContextCompat.getColor(textViewClassroomFloor.getContext(), ColorProvider.ColorPrimaryText()));


        cardViewOpenSessionChat.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonOpenSessionChat.setTypeface(mTypefaceHeading);
        buttonOpenSessionChat.setBackgroundColor(ContextCompat.getColor(buttonOpenSessionChat.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        buttonOpenSessionChat.setTextColor(ContextCompat.getColor(buttonOpenSessionChat.getContext(),
                R.color.ColorWhite));
        buttonOpenSessionChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SessionChatActivity.class);
                intent.putExtra("session_id", sessionId);
                intent.putExtra("session_chat_room", sessionChatRoom);
                intent.putExtra("session_title", sessionTitle);
                intent.putExtra("session_description", sessionDescription);
                intent.putExtra("subject_title", subjectTitle);
                intent.putExtra("division_name", divisionName);
                intent.putExtra("session_name", sessionNumber);
                startActivity(intent);
            }
        });


        cardViewPopQuiz.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonPopQuiz.setTypeface(mTypefaceHeading);
        buttonPopQuiz.setBackgroundColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        buttonPopQuiz.setTextColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                R.color.ColorWhite));
        buttonPopQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hasPopQuiz > 0) {
                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                        if (quizIsActive > 0) {
                            Intent launchNewIntent = new Intent(v.getContext(), QuizActivity.class);
                            if (sessionCreated == 0) {
                                launchNewIntent.putExtra("subject_id", subjectId);
                                launchNewIntent.putExtra("type", "subject");
                                launchNewIntent.putExtra("is_pop_quiz", 1);
                                launchNewIntent.putExtra("session_id", sessionId);
                                launchNewIntent.putExtra("activity_title", subjectTitle + " - quiz");
                            } else {
                                launchNewIntent.putExtra("chapter_id", chapterId);
                                launchNewIntent.putExtra("type", "chapter");
                                launchNewIntent.putExtra("is_pop_quiz", 1);
                                launchNewIntent.putExtra("session_id", sessionId);
                                launchNewIntent.putExtra("activity_title", chapterName + " - Chapter quiz");
                            }
                            startActivity(launchNewIntent);
                        } else {
                            Intent intent = new Intent(v.getContext(), PopQuizLeaderBoardActivity.class);
                            intent.putExtra("session_id", sessionId);
                            intent.putExtra("activity_title", sessionTitle);
                            startActivity(intent);
                        }
                    } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")) {
                        Intent intent = new Intent(v.getContext(), PopQuizLeaderBoardActivity.class);
                        intent.putExtra("session_id", sessionId);
                        intent.putExtra("activity_title", sessionTitle);
                        startActivity(intent);
                    } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                        Intent intent = new Intent(v.getContext(), PopQuizLeaderBoardActivity.class);
                        intent.putExtra("session_id", sessionId);
                        intent.putExtra("activity_title", sessionTitle);
                        startActivity(intent);
                    }
                }
            }
        });


        cardViewVideoLecture.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonVideoLecture.setTypeface(mTypefaceHeading);
        buttonVideoLecture.setBackgroundColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        buttonVideoLecture.setTextColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                R.color.ColorWhite));
        buttonVideoLecture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lectureIsInProcess > 0) {
                    if (hasVideoLecture > 0) {
                        /*// Initialize default options for Jitsi Meet conferences.
                        URL serverURL;
                        try {
                            serverURL = new URL(VIDEO_SERVER);
                        } catch (MalformedURLException e) {
                            e.printStackTrace();
                            throw new RuntimeException("Invalid server URL!");
                        }
                        JitsiMeetConferenceOptions defaultOptions
                                = new JitsiMeetConferenceOptions.Builder()
                                .setServerURL(serverURL)
                                .setWelcomePageEnabled(false)
                                .build();
                        JitsiMeet.setDefaultConferenceOptions(defaultOptions);

                        JitsiMeetUserInfo jitsiMeetUserInfo = new JitsiMeetUserInfo();
                        jitsiMeetUserInfo.setDisplayName(USER_NAME);
                        JitsiMeetConferenceOptions options
                                = new JitsiMeetConferenceOptions.Builder()
                                .setRoom(videoLectureRoomName)
                                .setFeatureFlag("invite.enabled", false)
                                .setFeatureFlag("meeting-name.enabled", false)
                                .setFeatureFlag("calendar.enabled", false)
                                .setFeatureFlag("pip.enabled", false)
                                .setFeatureFlag("meeting-password.enabled", false)
                                .setFeatureFlag("kick-out.enabled", false)
                                .setFeatureFlag("add-people.enabled", false)
                                .setFeatureFlag("lobby-mode.enabled", false)
                                .setUserInfo(jitsiMeetUserInfo)
                                .build();*/

                        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                            if (videoLectureStarted > 0) {
                                // Launch the new activity with the given options. The launch() method takes care
                                // of creating the required Intent and passing the options.
                                //JitsiMeetActivity.launch(v.getContext(), options);

                                Intent intent = new Intent(v.getContext(), VideoCallActivity.class);
                                intent.putExtra("room",videoLectureRoomName);
                                intent.putExtra("subject",subjectTitle);
                                intent.putExtra("isLecturer",false);
                                intent.putExtra("isQuiz",false);
                                intent.putExtra("hasPassword",false);
                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                startActivity(intent);
                            } else {
                                setSnackbar("Please wait for teacher to start the lecture", "alert");
                            }
                        } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                            if (lectureIsInProcess > 1) {
                                if (videoLectureStarted > 0) {
                                    Intent intent = new Intent(v.getContext(), VideoCallActivity.class);
                                    intent.putExtra("room",videoLectureRoomName);
                                    intent.putExtra("subject",subjectTitle);
                                    intent.putExtra("isLecturer",true);
                                    intent.putExtra("isQuiz",false);
                                    intent.putExtra("hasPassword",false);
                                    overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                    startActivity(intent);
                                } else {
                                    Timber.tag(TAG).d("Starting video lecture");

                                    progressDialog = new ProgressDialog(CreateEditViewSessionActivity.this);
                                    progressDialog.setMessage("Starting ....");
                                    progressDialog.setTitle("Setting up virtual classroom");
                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();

                                    final Context context = v.getContext();
                                    String url = URL_API + SESSION_START_VIDEO_LECTURE;
                                    //videoLectureStatus - 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if (IS_COMPRESSED > 0) {
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Timber.tag(TAG).d("Response SESSION_START_VIDEO_LECTURE %s", response);
                                                progressDialog.dismiss();

                                                // Launch the new activity with the given options. The launch() method takes care
                                                // of creating the required Intent and passing the options.
                                                Intent intent = new Intent(v.getContext(), VideoCallActivity.class);
                                                intent.putExtra("room",videoLectureRoomName);
                                                intent.putExtra("subject",subjectTitle);
                                                intent.putExtra("isLecturer",true);
                                                intent.putExtra("isQuiz",false);
                                                intent.putExtra("hasPassword",false);
                                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                                startActivity(intent);
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                setSnackbar("Unable to start video lecture. Please try again", "info");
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

                                                Timber.tag(TAG).d("user_id %s", USER_ID);
                                                Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                                Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                                Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                                Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                                                Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                                                Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                                                Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                                                params.put("session_id", String.valueOf(sessionId));
                                                Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                                                return params;
                                            }
                                        };

                                        gZipRequest.setRetryPolicy(new RetryPolicy() {
                                            @Override
                                            public int getCurrentTimeout() {
                                                Timber.tag(TAG).d("getCurrentTimeout called");
                                                return VOLLEY_TIME_OUT_15_SECONDS;
                                            }

                                            @Override
                                            public int getCurrentRetryCount() {
                                                Timber.tag(TAG).d("getCurrentRetryCount called");
                                                return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                            }

                                            @Override
                                            public void retry(VolleyError error) throws VolleyError {
                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                                Timber.tag(TAG).d("retry called");
                                                Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is "
                                                        + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(v.getContext()).addToRequestQueue(gZipRequest);
                                    } else {
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Timber.tag(TAG).d("Response SESSION_START_VIDEO_LECTURE %s", response);
                                                progressDialog.dismiss();

                                                // Launch the new activity with the given options. The launch() method takes care
                                                // of creating the required Intent and passing the options.
                                                Intent intent = new Intent(v.getContext(), VideoCallActivity.class);
                                                intent.putExtra("room",videoLectureRoomName);
                                                intent.putExtra("subject",subjectTitle);
                                                intent.putExtra("isLecturer",true);
                                                intent.putExtra("isQuiz",false);
                                                intent.putExtra("hasPassword",false);
                                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                                startActivity(intent);
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                setSnackbar("Unable to start video lecture. Please try again", "info");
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

                                                Timber.tag(TAG).d("user_id %s", USER_ID);
                                                Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                                Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                                Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                                Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                                                Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                                                Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                                                Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                                                params.put("session_id", String.valueOf(sessionId));
                                                Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                                                return params;
                                            }
                                        };

                                        stringRequest.setRetryPolicy(new RetryPolicy() {
                                            @Override
                                            public int getCurrentTimeout() {
                                                Timber.tag(TAG).d("getCurrentTimeout called");
                                                return VOLLEY_TIME_OUT_15_SECONDS;
                                            }

                                            @Override
                                            public int getCurrentRetryCount() {
                                                Timber.tag(TAG).d("getCurrentRetryCount called");
                                                return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                            }

                                            @Override
                                            public void retry(VolleyError error) throws VolleyError {
                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                                Timber.tag(TAG).d("retry called");
                                                Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s",
                                                        String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(v.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    setSnackbar("Please wait for the lecture to start", "info");
                }
            }
        });


        cardViewVideoLectureQuiz.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonVideoLectureQuiz.setTypeface(mTypefaceHeading);
        buttonVideoLectureQuiz.setBackgroundColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        buttonVideoLectureQuiz.setTextColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                R.color.ColorWhite));
        buttonVideoLectureQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent launchNewIntent = new Intent(v.getContext(), VideoQuizMainActivity.class);
                launchNewIntent.putExtra("session_id", sessionId);
                launchNewIntent.putExtra("pager_position", 0);
                launchNewIntent.putExtra("activity_title", "VQ of " + subjectTitle + " for session - "
                        + String.valueOf(sessionNumber));

                if (lectureIsInProcess > 0) {
                    if (hasVideoLectureQuiz > 0) {
                        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                            if (videoLectureQuizStarted > 0) {
                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                v.getContext().startActivity(launchNewIntent);
                            } else {
                                setSnackbar("Please wait for teacher to start the video quiz", "info");
                            }
                        } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                            if (videoLectureQuizStarted > 0) {
                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                v.getContext().startActivity(launchNewIntent);
                            } else {
                                if (videoLectureQuizOver > 0) {
                                    overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                    v.getContext().startActivity(launchNewIntent);
                                } else {
                                    /*Start video lecture quiz*/
                                    showAlertDialog("Video lecture quiz",
                                            "Do you want to start the video lecture quiz ?",
                                            new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    Timber.tag(TAG).d("Starting video lecture quiz");

                                                    progressDialog = new ProgressDialog(CreateEditViewSessionActivity.this);
                                                    progressDialog.setMessage("Starting ....");
                                                    progressDialog.setTitle("Setting up virtual quizzes");
                                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                                    progressDialog.show();

                                                    String url = URL_API + SESSION_START_VIDEO_LECTURE_QUIZ;
                                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                                    if (IS_COMPRESSED > 0) {
                                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                            @Override
                                                            public void onResponse(String response) {
                                                                Timber.tag(TAG).d("Response SESSION_START_VIDEO_LECTURE_QUIZ %s", response);
                                                                progressDialog.dismiss();

                                                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                                                v.getContext().startActivity(launchNewIntent);
                                                            }
                                                        }, new Response.ErrorListener() {
                                                            @Override
                                                            public void onErrorResponse(VolleyError error) {
                                                                setSnackbar("Unable to start video lecture quiz. Please try again", "info");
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

                                                                Timber.tag(TAG).d("user_id %s", USER_ID);
                                                                Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                                                Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                                                Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                                                Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                                                                Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                                                                Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                                                                Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                                                                params.put("session_id", String.valueOf(sessionId));
                                                                Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                                                                return params;
                                                            }
                                                        };

                                                        gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                            @Override
                                                            public int getCurrentTimeout() {
                                                                Timber.tag(TAG).d("getCurrentTimeout called");
                                                                return VOLLEY_TIME_OUT_15_SECONDS;
                                                            }

                                                            @Override
                                                            public int getCurrentRetryCount() {
                                                                Timber.tag(TAG).d("getCurrentRetryCount called");
                                                                return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                                            }

                                                            @Override
                                                            public void retry(VolleyError error) throws VolleyError {
                                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                                                Timber.tag(TAG).d("retry called");
                                                                Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is "
                                                                        + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                                                    /* Restart app maybe */
                                                                    setSnackbar("Something went wrong here ", "info");
                                                                    throw error;
                                                                }
                                                            }
                                                        });

                                                        MySingleton.getInstance(v.getContext()).addToRequestQueue(gZipRequest);
                                                    } else {
                                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                            @Override
                                                            public void onResponse(String response) {
                                                                Timber.tag(TAG).d("Response SESSION_START_VIDEO_LECTURE_QUIZ %s", response);
                                                                progressDialog.dismiss();

                                                                overridePendingTransition(R.anim.open_next, R.anim.close_main);
                                                                v.getContext().startActivity(launchNewIntent);
                                                            }
                                                        }, new Response.ErrorListener() {
                                                            @Override
                                                            public void onErrorResponse(VolleyError error) {
                                                                setSnackbar("Unable to start video lecture quiz. Please try again", "info");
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

                                                                Timber.tag(TAG).d("user_id %s", USER_ID);
                                                                Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                                                Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                                                Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                                                Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                                                                Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                                                                Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                                                                Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                                                                params.put("session_id", String.valueOf(sessionId));
                                                                Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                                                                return params;
                                                            }
                                                        };

                                                        stringRequest.setRetryPolicy(new RetryPolicy() {
                                                            @Override
                                                            public int getCurrentTimeout() {
                                                                Timber.tag(TAG).d("getCurrentTimeout called");
                                                                return VOLLEY_TIME_OUT_15_SECONDS;
                                                            }

                                                            @Override
                                                            public int getCurrentRetryCount() {
                                                                Timber.tag(TAG).d("getCurrentRetryCount called");
                                                                return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                                            }

                                                            @Override
                                                            public void retry(VolleyError error) throws VolleyError {
                                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                                                Timber.tag(TAG).d("retry called");
                                                                Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s",
                                                                        String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                                                    /* Restart app maybe */
                                                                    setSnackbar("Something went wrong here ", "info");
                                                                    throw error;
                                                                }
                                                            }
                                                        });
                                                        MySingleton.getInstance(v.getContext()).addToRequestQueue(stringRequest);
                                                    }
                                                }
                                            },
                                            "Yes",
                                            new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    if (mAlertDialog != null && mAlertDialog.isShowing()) {
                                                        mAlertDialog.dismiss();
                                                    }
                                                }
                                            },
                                            "No"
                                    );
                                }
                            }
                        } else {
                            setSnackbar("Video lecture quiz not available to you", "info");
                            setViews(v.getContext());
                        }
                    } else {
                        setSnackbar("Video lecture quiz not available for this lecture", "info");
                        setViews(v.getContext());
                    }
                } else {
                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                            USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                        if (videoLectureQuizOver > 0) {
                            overridePendingTransition(R.anim.open_next, R.anim.close_main);
                            v.getContext().startActivity(launchNewIntent);
                        } else {
                            setSnackbar("Please wait for the lecture to start", "info");
                        }
                    }
                }
            }
        });


        cardViewViewLessonPlans.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonViewLessonPlans.setTypeface(mTypefaceHeading);
        buttonViewLessonPlans.setBackgroundColor(ContextCompat.getColor(buttonViewLessonPlans.getContext(),
                R.color.ColorButtonSelect));
        buttonViewLessonPlans.setTextColor(ContextCompat.getColor(buttonViewLessonPlans.getContext(),
                R.color.ColorWhite));
        buttonViewLessonPlans.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), LessonPlanListActivity.class);
                intent.putExtra("select_id", chapterId);
                intent.putExtra("type", "chapter");
                intent.putExtra("send_to_my", false);
                intent.putExtra("activity_title", chapterPosition + " - " + chapterName);
                startActivity(intent);
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Session title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Session title cannot be blank ", "alert");
                        //setSnackbar("Session abbreviation cannot be blank ", "alert");
                    } else if (editTextDescription.getText().length() > 500) {
                        setSnackbar("Session description cannot be more than 500 characters", "alert");
                    } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Session description cannot be blank", "alert");

                    } else if (hasVideoLectureQuiz > 1 && editTextNumberOfQuestionsVideoLectureQuiz.getText().length() > 2) {
                        setSnackbar("Video lecture quiz number of questions has to be less than 99 ", "alert");
                    } else if (hasVideoLectureQuiz > 1 && editTextNumberOfQuestionsVideoLectureQuiz.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Video lecture quiz number of questions cannot be blank", "alert");
                    } else if (hasVideoLectureQuiz > 1 && Integer.parseInt(editTextNumberOfQuestionsVideoLectureQuiz.getText().toString()) == 0) {
                        setSnackbar("Video lecture quiz number of questions cannot be 0", "alert");
                    } else if (chapterId == 0) {
                        setSnackbar("Please select a chapter", "alert");
                    } else if (!chapterSelected) {
                        setSnackbar("Please select a chapter", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewSessionActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new session");
                            } else {
                                progressDialog.setTitle("Updating session");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            sessionTitle = editTextTitle.getText().toString();
                            sessionDescription = editTextDescription.getText().toString();

                            if(hasVideoLectureQuiz > 0){
                                numberOfQuestionsVideoLectureQuiz = Integer.parseInt(editTextNumberOfQuestionsVideoLectureQuiz.getText().toString());
                            }else{
                                numberOfQuestionsVideoLectureQuiz = 0;
                            }

                            if (sessionCreated > 0) {
                                /*Do nothing*/
                            } else {
                                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);
                                databaseReferenceFixedChats = databaseReferenceMain.child("guest_school_id_" + String.valueOf(guestSchoolId))
                                        .child("session");

                                /*Student chat*/
                                sessionChatRoom = databaseReferenceFixedChats.push().getKey();
                                databaseReferenceSessionChatRoom = databaseReferenceFixedChats.child(sessionChatRoom);
                                databaseReferenceSessionChatRoomChat = databaseReferenceSessionChatRoom.child("chat");
                                databaseReferenceSessionChatRoomBody = databaseReferenceSessionChatRoom.child("body");
                                databaseReferenceSessionChatRoomIsTyping = databaseReferenceSessionChatRoomBody.child("is_typing");
                                databaseReferenceSessionChatRoomTypingCount = databaseReferenceSessionChatRoomIsTyping.child("typing_count");

                                firebaseFirstMessageSessionChatId = databaseReferenceSessionChatRoomChat.push().getKey();
                                String firstStudentChatMessage = "Hi ! This is an auto generated group consisting of all the students in your institutes. " +
                                        "Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapStudent = new HashMap<String, Object>();
                                messageMapStudent.put("chatId", firebaseFirstMessageSessionChatId);
                                messageMapStudent.put("chatMessage", firstStudentChatMessage);
                                messageMapStudent.put("chatMessageType", "text");
                                messageMapStudent.put("chatUserId", USER_ID);
                                messageMapStudent.put("chatUserName", USER_NAME);
                                messageMapStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceSessionChatRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });
                            }

                            final Context context = view.getContext();
                            String url = URL_API + SESSION_UPDATE_SESSION;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Timber.tag(TAG).d("Response SESSION_UPDATE_SESSION %s", response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (result) {
                                                    setSnackbar("Session has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create session. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create session. Please try again", "alert");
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

                                        Timber.tag(TAG).d("user_id %s", USER_ID);
                                        Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                        Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                        Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                        Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                                        Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                                        Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                                        Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                                        params.put("session_id", String.valueOf(sessionId));
                                        params.put("title", sessionTitle);
                                        params.put("description", sessionDescription);
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("session_chat_room", sessionChatRoom);
                                        params.put("activate_session_chat", String.valueOf(activateSessionChat));
                                        params.put("has_pop_quiz", String.valueOf(hasPopQuiz));
                                        params.put("has_video_lecture", String.valueOf(hasVideoLecture));
                                        params.put("has_video_lecture_quiz", String.valueOf(hasVideoLectureQuiz));
                                        params.put("video_lecture_quiz_number_of_questions", String.valueOf(numberOfQuestionsVideoLectureQuiz));

                                        Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                                        Timber.tag(TAG).d("title %s", sessionTitle);
                                        Timber.tag(TAG).d("description %s", sessionDescription);
                                        Timber.tag(TAG).d("chapter_id %s", String.valueOf(chapterId));
                                        Timber.tag(TAG).d("session_chat_room %s", sessionChatRoom);
                                        Timber.tag(TAG).d("activate_session_chat %s", String.valueOf(activateSessionChat));
                                        Timber.tag(TAG).d("has_pop_quiz %s", String.valueOf(hasPopQuiz));
                                        Timber.tag(TAG).d("has_video_lecture %s", String.valueOf(hasVideoLecture));
                                        Timber.tag(TAG).d("has_video_lecture_quiz %s", String.valueOf(hasVideoLectureQuiz));
                                        Timber.tag(TAG).d("video_lecture_quiz_number_of_questions %s", String.valueOf(numberOfQuestionsVideoLectureQuiz));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Timber.tag(TAG).d("getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
                                    }

                                    @Override
                                    public int getCurrentRetryCount() {
                                        Timber.tag(TAG).d("getCurrentRetryCount called");
                                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                    }

                                    @Override
                                    public void retry(VolleyError error) throws VolleyError {
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                        Timber.tag(TAG).d("retry called");
                                        Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                                        Timber.tag(TAG).d("Response SESSION_UPDATE_SESSION %s", response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (result) {
                                                    setSnackbar("Session has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create session. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create session. Please try again", "alert");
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

                                        Timber.tag(TAG).d("user_id %s", USER_ID);
                                        Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                                        Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                                        Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                                        Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                                        Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                                        Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                                        Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                                        params.put("session_id", String.valueOf(sessionId));
                                        params.put("title", sessionTitle);
                                        params.put("description", sessionDescription);
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("session_chat_room", sessionChatRoom);
                                        params.put("activate_session_chat", String.valueOf(activateSessionChat));
                                        params.put("has_pop_quiz", String.valueOf(hasPopQuiz));
                                        params.put("has_video_lecture", String.valueOf(hasVideoLecture));
                                        params.put("has_video_lecture_quiz", String.valueOf(hasVideoLectureQuiz));
                                        params.put("video_lecture_quiz_number_of_questions", String.valueOf(numberOfQuestionsVideoLectureQuiz));

                                        Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                                        Timber.tag(TAG).d("title %s", sessionTitle);
                                        Timber.tag(TAG).d("description %s", sessionDescription);
                                        Timber.tag(TAG).d("chapter_id %s", String.valueOf(chapterId));
                                        Timber.tag(TAG).d("session_chat_room %s", sessionChatRoom);
                                        Timber.tag(TAG).d("activate_session_chat %s", String.valueOf(activateSessionChat));
                                        Timber.tag(TAG).d("has_pop_quiz %s", String.valueOf(hasPopQuiz));
                                        Timber.tag(TAG).d("has_video_lecture %s", String.valueOf(hasVideoLecture));
                                        Timber.tag(TAG).d("has_video_lecture_quiz %s", String.valueOf(hasVideoLectureQuiz));
                                        Timber.tag(TAG).d("video_lecture_quiz_number_of_questions %s", String.valueOf(numberOfQuestionsVideoLectureQuiz));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Timber.tag(TAG).d("getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
                                    }

                                    @Override
                                    public int getCurrentRetryCount() {
                                        Timber.tag(TAG).d("getCurrentRetryCount called");
                                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                    }

                                    @Override
                                    public void retry(VolleyError error) throws VolleyError {
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                        Timber.tag(TAG).d("retry called");
                                        Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
            activityTitle = "Create a session";
        } else {
            /*Get individual subject*/
            sessionId = getIntent().getIntExtra("session_id", 0);
            activityTitle = getIntent().getStringExtra("activity_title");
            if (sessionId > 0) {
                Timber.tag(TAG).d("Response Reached here Session id %s", String.valueOf(sessionId));

                progressDialog = new ProgressDialog(CreateEditViewSessionActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching session details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SESSION_GET_INDIVIDUAL_SESSION;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Timber.tag(TAG).d("Response SESSION_GET_INDIVIDUAL_SESSION %s", response);
                            performOnIndividualResponse(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get session details. Please try again", "info");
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

                            Timber.tag(TAG).d("user_id %s", USER_ID);
                            Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                            Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                            Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                            Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                            Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                            Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                            Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                            params.put("session_id", String.valueOf(sessionId));
                            Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                            return params;
                        }
                    };

                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Timber.tag(TAG).d("getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_15_SECONDS;
                        }

                        @Override
                        public int getCurrentRetryCount() {
                            Timber.tag(TAG).d("getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }

                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Timber.tag(TAG).d("retry called");
                            Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                            Timber.tag(TAG).d("Response SESSION_GET_INDIVIDUAL_SESSION %s", response);
                            performOnIndividualResponse(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get session details. Please try again", "info");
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

                            Timber.tag(TAG).d("user_id %s", USER_ID);
                            Timber.tag(TAG).d("user_prime_id %s", String.valueOf(USER_PRIME_ID));
                            Timber.tag(TAG).d("user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                            Timber.tag(TAG).d("user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                            Timber.tag(TAG).d("public_api_token %s", PUBLIC_API_TOKEN);
                            Timber.tag(TAG).d("is_prime %s", IS_PRIME_STRING);
                            Timber.tag(TAG).d("is_compressed %s", String.valueOf(IS_COMPRESSED));
                            Timber.tag(TAG).d("school_id %s", String.valueOf(SCHOOL_ID));

                            params.put("session_id", String.valueOf(sessionId));
                            Timber.tag(TAG).d("session_id %s", String.valueOf(sessionId));
                            return params;
                        }
                    };

                    stringRequest.setRetryPolicy(new RetryPolicy() {
                        @Override
                        public int getCurrentTimeout() {
                            Timber.tag(TAG).d("getCurrentTimeout called");
                            return VOLLEY_TIME_OUT_15_SECONDS;
                        }

                        @Override
                        public int getCurrentRetryCount() {
                            Timber.tag(TAG).d("getCurrentRetryCount called");
                            return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                        }

                        @Override
                        public void retry(VolleyError error) throws VolleyError {
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                            Timber.tag(TAG).d("retry called");
                            Timber.tag(TAG).d("VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                } else {
                    // keyboard is closed
                    if (type.equalsIgnoreCase("create")) {
                        fabSend.show();
                        fabEdit.hide();
                    } else {
                        fabSend.show();
                        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                            if (isClosed > 0) {
                                fabEdit.hide();
                            } else {
                                fabEdit.show();
                            }
                        } else {
                            fabEdit.hide();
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
        IndividualSessionModel individualSessionModel;

        if (!response.isEmpty()) {
            IndividualSessionObjectModel individualSessionObjectModel = mGson.fromJson(response, IndividualSessionObjectModel.class);
            error = individualSessionObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get session details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualSessionModel = individualSessionObjectModel.getIndividualSessionModel();
                if (individualSessionModel != null) {
                    /*Set model variables and call setView*/
                    sessionId = individualSessionModel.getSessionId();

                    schoolId = individualSessionModel.getSchoolId();
                    schoolName = individualSessionModel.getSchoolName();
                    schoolAbb = individualSessionModel.getSchoolAbb();
                    schoolHasImage = individualSessionModel.getSchoolHasImage();
                    schoolImageLink = individualSessionModel.getSchoolImageLink();

                    classroomTitle = individualSessionModel.getClassroomTitle();
                    classroomAbb = individualSessionModel.getClassroomAbb();
                    classroomHasImage = individualSessionModel.getClassroomHasImage();
                    classroomImageLink = individualSessionModel.getClassroomImageLink();

                    subjectTitle = individualSessionModel.getSubjectTitle();
                    subjectAbb = individualSessionModel.getSubjectAbb();
                    subjectHasImage = individualSessionModel.getSubjectHasImage();
                    subjectImageLink = individualSessionModel.getSubjectImageLink();

                    divisionName = individualSessionModel.getDivisionName();
                    divisionAbb = individualSessionModel.getDivisionAbb();
                    divisionHasImage = individualSessionModel.getDivisionHasImage();
                    divisionImageLink = individualSessionModel.getDivisionImageLink();

                    teacherName = individualSessionModel.getTeacherName();
                    teacherUserSubAccountType = individualSessionModel.getTeacherUserSubAccountType();
                    teacherHasImage = individualSessionModel.getTeacherHasImage();
                    teacherImageLink = individualSessionModel.getTeacherImageLink();
                    teacherAbb = individualSessionModel.getTeacherAbb();

                    sessionDate = individualSessionModel.getSessionDate();
                    sessionNumber = individualSessionModel.getSessionNumber();
                    sessionTitle = individualSessionModel.getSessionTitle();
                    sessionDescription = individualSessionModel.getSessionDescription();

                    isClosed = individualSessionModel.getIsClosed();
                    activateSessionChat = individualSessionModel.getActivateSessionChat();
                    sessionChatRoom = individualSessionModel.getSessionChatRoom();
                    sessionCreated = individualSessionModel.getSessionCreated();

                    chapterId = individualSessionModel.getChapterId();
                    chapterName = individualSessionModel.getChapterName();
                    chapterPosition = individualSessionModel.getChapterPosition();

                    lectureIsInProcess = individualSessionModel.getLectureIsInProcess();
                    lectureIsOver = individualSessionModel.getLectureIsOver();
                    startTimeMilli = individualSessionModel.getStartTimeMilli();
                    lectureTimeStamp = individualSessionModel.getLectureTimeStamp();
                    classroomFloor = individualSessionModel.getClassroomFloor();

                    subjectId = individualSessionModel.getSubjectId();
                    hasPopQuiz = individualSessionModel.getHasPopQuiz();
                    quizIsActive = individualSessionModel.getQuizIsActive();

                    hasVideoLecture = individualSessionModel.getHasVideoLecture();
                    hasVideoLectureQuiz = individualSessionModel.getHasVideoLectureQuiz();
                    numberOfQuestionsVideoLectureQuiz = individualSessionModel.getNumberOfQuestionsVideoLectureQuiz();
                    divisionHasVideoLectureQuizGroups = individualSessionModel.getDivisionHasVideoLectureQuizGroups();

                    if(individualSessionModel.getVideoLectureStatus() == 1){
                        videoLectureStarted = 1;
                    }else if(individualSessionModel.getVideoLectureStatus() == 0){
                        videoLectureStarted = 0;
                    }else{
                        videoLectureOver = 2;
                    }

                    if(individualSessionModel.getVideoLectureQuizStatus() == 1){
                        videoLectureQuizStarted = 1;
                    }else if(individualSessionModel.getVideoLectureQuizStatus() == 0){
                        videoLectureQuizStarted = 0;
                    }else{
                        videoLectureQuizOver = 2;
                    }

                    if (sessionCreated > 0) {
                        chapterSelected = true;
                    } else {
                        chapterSelected = false;
                    }

                    videoLectureRoomName = divisionAbb + "SessionNumber" + sessionNumber + "Of" + subjectTitle;
                    videoLectureRoomName = videoLectureRoomName.replaceAll(" ", "");

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get session details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get session details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewHeader.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);
            cardViewTeacher.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewClassroom.setVisibility(VISIBLE);

            cardViewPopQuiz.setVisibility(GONE);
            cardViewOpenSessionChat.setVisibility(GONE);
            cardViewViewLessonPlans.setVisibility(GONE);

            fabEdit.hide();
        } else {
            cardViewDetails.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);
            cardViewTeacher.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewClassroom.setVisibility(VISIBLE);

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                fabEdit.show();
                if (sessionCreated > 0) {
                    cardViewViewLessonPlans.setVisibility(VISIBLE);
                } else {
                    cardViewViewLessonPlans.setVisibility(GONE);
                }
            } else {
                fabEdit.hide();
                cardViewViewLessonPlans.setVisibility(GONE);
            }

            if (hasPopQuiz > 0) {
                cardViewPopQuiz.setVisibility(VISIBLE);
            } else {
                cardViewPopQuiz.setVisibility(GONE);
            }
        }

        if (canEdit) {
            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                checkBoxActivateSessionChat.setEnabled(true);
                if (isClosed > 0) {
                    checkBoxHasPopQuiz.setEnabled(false);
                    checkBoxHasVideoLecture.setEnabled(false);
                    checkBoxHasVideoLectureQuiz.setEnabled(false);
                } else {
                    checkBoxHasPopQuiz.setEnabled(true);
                    checkBoxHasVideoLecture.setEnabled(true);
                    checkBoxHasVideoLectureQuiz.setEnabled(true);
                }
            } else {
                checkBoxActivateSessionChat.setEnabled(false);
                checkBoxHasPopQuiz.setEnabled(false);
                checkBoxHasVideoLecture.setEnabled(false);
                checkBoxHasVideoLectureQuiz.setEnabled(false);
            }

            if (lectureIsOver > 0) {
                textInputLayoutTitle.setEnabled(true);
                textInputLayoutDescription.setEnabled(true);
                textInputLayoutNumberOfQuestionsVideoLectureQuiz.setEnabled(false);

                editTextTitle.setEnabled(true);
                editTextDescription.setEnabled(true);
                editTextNumberOfQuestionsVideoLectureQuiz.setEnabled(false);

                buttonSelectChapter.setVisibility(GONE);
            } else {
                textInputLayoutTitle.setEnabled(true);
                textInputLayoutDescription.setEnabled(true);


                editTextTitle.setEnabled(true);
                editTextDescription.setEnabled(true);


                AnimationHelper.expand(buttonSelectChapter);
                buttonSelectChapter.setEnabled(true);

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                    textInputLayoutNumberOfQuestionsVideoLectureQuiz.setEnabled(true);
                    editTextNumberOfQuestionsVideoLectureQuiz.setEnabled(true);
                } else {
                    textInputLayoutNumberOfQuestionsVideoLectureQuiz.setEnabled(false);
                    editTextNumberOfQuestionsVideoLectureQuiz.setEnabled(false);
                }
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxActivateSessionChat.setEnabled(false);
            checkBoxHasPopQuiz.setEnabled(false);
            checkBoxHasVideoLecture.setEnabled(false);
            checkBoxHasVideoLectureQuiz.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);

            AnimationHelper.collapse(buttonSelectChapter);
            buttonSelectChapter.setEnabled(false);

            textInputLayoutNumberOfQuestionsVideoLectureQuiz.setEnabled(false);
            editTextNumberOfQuestionsVideoLectureQuiz.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if (type.equalsIgnoreCase("create")) {
            if (activityTitle.length() > 30) {
                textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        getResources().getDimension(R.dimen.list_item_title_text_size));
            }
            textViewActivityTitle.setText(activityTitle);
        } else {
            if (canEdit) {
                if (activityTitle.length() > 30) {
                    textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            getResources().getDimension(R.dimen.list_item_title_text_size));
                }
                textViewActivityTitle.setText("Edit " + activityTitle);
            } else {
                if (activityTitle.length() > 30) {
                    textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            getResources().getDimension(R.dimen.list_item_title_text_size));
                }
                textViewActivityTitle.setText(activityTitle);
            }
        }

        if (hasPopQuiz > 0) {
            checkBoxHasPopQuiz.setChecked(true);
            buttonPopQuiz.setEnabled(true);
            if (quizIsActive > 0) {
                buttonPopQuiz.setText("Answer quiz");
                buttonPopQuiz.setBackgroundColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            } else {
                buttonPopQuiz.setText("View leaderboard");
                buttonPopQuiz.setBackgroundColor(ContextCompat.getColor(buttonPopQuiz.getContext(),
                        R.color.MainColorPrimary));
            }
        } else {
            buttonPopQuiz.setEnabled(false);
            checkBoxHasPopQuiz.setChecked(false);
        }

        if (hasVideoLecture > 0) {
            checkBoxHasVideoLecture.setChecked(true);
            if (lectureIsInProcess > 0) {
                buttonVideoLecture.setEnabled(true);
                buttonVideoLecture.setText("Attend video lecture");
                buttonVideoLecture.setBackgroundColor(ContextCompat.getColor(
                        buttonVideoLecture.getContext(),
                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            } else {
                buttonVideoLecture.setEnabled(false);
                buttonVideoLecture.setText("Video lecture over");
                buttonVideoLecture.setBackgroundColor(ContextCompat.getColor(
                        buttonVideoLecture.getContext(),
                        R.color.MainColorPrimary));
            }
        } else {
            buttonVideoLecture.setEnabled(false);
            checkBoxHasVideoLecture.setChecked(false);
            cardViewVideoLecture.setVisibility(GONE);
        }

        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
            if (hasVideoLectureQuiz > 0) {
                checkBoxHasVideoLectureQuiz.setChecked(true);

                if (lectureIsInProcess > 0) {
                    if (videoLectureQuizStarted > 0) {
                        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                            buttonVideoLectureQuiz.setText("Participate in video Quiz!");
                            buttonVideoLectureQuiz.setEnabled(true);
                        } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                            buttonVideoLectureQuiz.setText("Observe video Quiz!");
                            buttonVideoLectureQuiz.setEnabled(true);
                        }
                        buttonVideoLectureQuiz.setBackgroundColor(ContextCompat.getColor(context,
                                R.color.ColorAttendancePresent));
                    } else {
                        if (videoLectureQuizOver > 0) {
                            buttonVideoLectureQuiz.setText("View leaderboard");
                            buttonVideoLectureQuiz.setEnabled(true);
                            buttonVideoLectureQuiz.setBackgroundColor(ContextCompat.getColor(context,
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                                buttonVideoLectureQuiz.setText("Wait for video Quiz to start");
                                buttonVideoLectureQuiz.setBackgroundColor(ContextCompat.getColor(context,
                                        R.color.ColorQuizUnSelected));
                                buttonVideoLectureQuiz.setEnabled(false);
                            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                                buttonVideoLectureQuiz.setText("Start video Quiz!");
                                buttonVideoLectureQuiz.setEnabled(true);
                                buttonVideoLectureQuiz.setBackgroundColor(ContextCompat.getColor(context,
                                        ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                            }
                        }
                    }
                } else if (lectureIsOver > 0) {
                    checkBoxHasVideoLectureQuiz.setEnabled(false);
                    buttonVideoLectureQuiz.setText("View leaderboard");
                    buttonVideoLectureQuiz.setEnabled(true);
                    buttonVideoLectureQuiz.setBackgroundColor(ContextCompat.getColor(context,
                            ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                        checkBoxHasVideoLectureQuiz.setEnabled(true);
                    } else {
                        checkBoxHasVideoLectureQuiz.setEnabled(false);
                    }

                    cardViewVideoLectureQuiz.setVisibility(GONE);
                }
            } else {
                if (lectureIsOver > 0) {
                    checkBoxHasVideoLectureQuiz.setEnabled(false);
                } else {
                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                        if(canEdit){
                            checkBoxHasVideoLectureQuiz.setEnabled(true);
                            if(hasVideoLectureQuiz > 0){
                                AnimationHelper.expand(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                            }else{
                                AnimationHelper.collapse(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                            }
                        }else{
                            checkBoxHasVideoLectureQuiz.setEnabled(false);
                            AnimationHelper.collapse(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                        }
                    } else {
                        checkBoxHasVideoLectureQuiz.setEnabled(false);
                        if(hasVideoLectureQuiz > 0){
                            AnimationHelper.expand(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                        }else{
                            AnimationHelper.collapse(textInputLayoutNumberOfQuestionsVideoLectureQuiz);
                        }
                    }
                }

                checkBoxHasVideoLectureQuiz.setChecked(false);
                buttonVideoLectureQuiz.setEnabled(false);
                cardViewVideoLectureQuiz.setVisibility(GONE);
            }
        } else {
            checkBoxHasVideoLectureQuiz.setChecked(false);
            buttonVideoLectureQuiz.setEnabled(false);
            cardViewVideoLectureQuiz.setVisibility(GONE);
        }


        if (!sessionTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(sessionTitle);
        }

        if (!sessionDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(sessionDescription);
        }

        if (activateSessionChat > 0) {
            checkBoxActivateSessionChat.setChecked(true);
        } else {
            checkBoxActivateSessionChat.setChecked(false);
        }

        if (lectureIsOver > 0) {
            linearLayoutStartsInTime.setVisibility(GONE);
            if (activateSessionChat > 0) {
                cardViewOpenSessionChat.setVisibility(VISIBLE);
            } else {
                cardViewOpenSessionChat.setVisibility(GONE);
            }

        } else if (lectureIsInProcess > 0) {
            linearLayoutStartsInTime.setVisibility(GONE);

            if (activateSessionChat > 0) {
                cardViewOpenSessionChat.setVisibility(VISIBLE);
            } else {
                cardViewOpenSessionChat.setVisibility(GONE);
            }
        } else {
            cardViewOpenSessionChat.setVisibility(GONE);
            linearLayoutStartsInTime.setVisibility(VISIBLE);
            DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
            dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(context, ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            countdownViewStartsInCountDown.setVisibility(View.VISIBLE);
            countdownViewStartsInCountDown.start(startTimeMilli);
            countdownViewStartsInCountDown.dynamicShow(dynamicConfigBuilder.build());
            countdownViewStartsInCountDown.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                @Override
                public void onEnd(CountdownView cv) {
                    countdownViewStartsInCountDown.setVisibility(View.GONE);
                    textViewStartsIn.setText("Session is LIVE !");
                    textViewStartsIn.setTypeface(AppConstants.mTypefaceHeading);
                    textViewStartsIn.setTextColor(ContextCompat.getColor(textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                }
            });
        }

        if (sessionCreated > 0) {
            linearLayoutMainChapter.setVisibility(VISIBLE);
        } else {
            linearLayoutMainChapter.setVisibility(GONE);
        }

        if (chapterSelected) {
            linearLayoutMainChapter.setVisibility(VISIBLE);
            buttonSelectChapter.setText("Change chapter");
        } else {
            linearLayoutMainChapter.setVisibility(GONE);
            buttonSelectChapter.setText("Select chapter");
        }

        textViewSessionDate.setText(sessionDate);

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

        if (chapterHasImage > 0) {
            relativeLayoutOuterCircleImageViewChapter.setVisibility(View.VISIBLE);
            circleImageViewPicChapter.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewChapter.setVisibility(View.GONE);
            textViewAbbChapter.setVisibility(View.GONE);

            if (chapterImageLink != null) {
                if (chapterImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(chapterImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicChapter);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(chapterImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicChapter);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicChapter.getContext()).clear(
                        circleImageViewPicChapter.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicChapter.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicChapter.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicChapter.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewChapter.setVisibility(View.GONE);
            circleImageViewPicChapter.setVisibility(View.GONE);

            relativeLayoutInnerTextViewChapter.setVisibility(View.VISIBLE);
            textViewAbbChapter.setVisibility(View.VISIBLE);

            textViewAbbChapter.setText(chapterPosition);
            textViewAbbChapter.setTypeface(mTypefaceHeading);
            textViewAbbChapter.setTextColor(ContextCompat.getColor(textViewAbbChapter.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewChapter.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewChapter.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbChapter.setBackground(ContextCompat.getDrawable(textViewAbbChapter.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (teacherHasImage > 0) {
            relativeLayoutOuterCircleImageViewTeacher.setVisibility(View.VISIBLE);
            circleImageViewPicTeacher.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewTeacher.setVisibility(View.GONE);
            textViewAbbTeacher.setVisibility(View.GONE);

            if (teacherImageLink != null) {
                if (teacherImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(teacherImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicTeacher);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(teacherImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicTeacher);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicTeacher.getContext()).clear(
                        circleImageViewPicTeacher.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicTeacher.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicTeacher.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(teacherUserSubAccountType)));
            circleImageViewPicTeacher.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewTeacher.setVisibility(View.GONE);
            circleImageViewPicTeacher.setVisibility(View.GONE);

            relativeLayoutInnerTextViewTeacher.setVisibility(View.VISIBLE);
            textViewAbbTeacher.setVisibility(View.VISIBLE);

            textViewAbbTeacher.setText(teacherAbb);
            textViewAbbTeacher.setTypeface(mTypefaceHeading);
            textViewAbbTeacher.setTextColor(ContextCompat.getColor(textViewAbbTeacher.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewTeacher.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewTeacher.getContext(),
                    CircleProvider.ColorDark(teacherUserSubAccountType)));
            textViewAbbTeacher.setBackground(ContextCompat.getDrawable(textViewAbbTeacher.getContext(),
                    CircleProvider.ColorPrimary(teacherUserSubAccountType)));
        }

        if (divisionHasImage > 0) {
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

        } else {
            relativeLayoutOuterCircleImageViewDivision.setVisibility(View.GONE);
            circleImageViewPicDivision.setVisibility(View.GONE);

            relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
            textViewAbbDivision.setVisibility(View.VISIBLE);

            textViewAbbDivision.setText(divisionAbb);
            textViewAbbDivision.setTypeface(mTypefaceHeading);
            textViewAbbDivision.setTextColor(ContextCompat.getColor(textViewAbbDivision.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewDivision.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbDivision.setBackground(ContextCompat.getDrawable(textViewAbbDivision.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (classroomHasImage > 0) {
            relativeLayoutOuterCircleImageViewClassroom.setVisibility(View.VISIBLE);
            circleImageViewPicClassroom.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewClassroom.setVisibility(View.GONE);
            textViewAbbClassroom.setVisibility(View.GONE);

            if (classroomImageLink != null) {
                if (classroomImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(classroomImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicClassroom);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(classroomImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicClassroom);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicClassroom.getContext()).clear(
                        circleImageViewPicClassroom.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicClassroom.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicClassroom.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicClassroom.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewClassroom.setVisibility(View.GONE);
            circleImageViewPicClassroom.setVisibility(View.GONE);

            relativeLayoutInnerTextViewClassroom.setVisibility(View.VISIBLE);
            textViewAbbClassroom.setVisibility(View.VISIBLE);

            textViewAbbClassroom.setText(classroomAbb);
            textViewAbbClassroom.setTypeface(mTypefaceHeading);
            textViewAbbClassroom.setTextColor(ContextCompat.getColor(textViewAbbClassroom.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewClassroom.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClassroom.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbClassroom.setBackground(ContextCompat.getDrawable(textViewAbbClassroom.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewSubjectTitle.setText(subjectTitle);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewChapterTitle.setText(chapterName);
        textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewTeacherTitle.setText(teacherName);
        textViewTeacherTitle.setTextColor(ContextCompat.getColor(textViewTeacherTitle.getContext(),
                ColorProvider.ColorPrimary(teacherUserSubAccountType)));

        textViewDivisionTitle.setText(divisionName);
        textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewClassroomTitle.setText(classroomTitle);
        textViewClassroomFloor.setText("Floor - " + classroomFloor);

        textViewClassroomTitle.setTextColor(ContextCompat.getColor(textViewClassroomTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewClassroomFloor.setTextColor(ContextCompat.getColor(textViewClassroomTitle.getContext(),
                ColorProvider.ColorPrimaryText()));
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
        Timber.tag(TAG).d("In Activity Result");
        if (resultCode == RESULT_OK) {
            Timber.tag(TAG).d("In Activity Result Okay");
            /*Do nothing*/
            if (requestCode == REQUEST_SELECT_CHAPTER) {
                chapterImageLink = data.getStringExtra("select_image_link");
                chapterHasImage = data.getIntExtra("select_has_image", 0);
                chapterId = data.getIntExtra("select_id", 0);
                chapterName = data.getStringExtra("select_title");
                chapterPosition = data.getStringExtra("select_abb");
                chapterSelected = true;
                setSnackbar("Chapter selected", "info");
                setViews(this);
            }
        } else {
            if (requestCode == REQUEST_SELECT_CHAPTER) {
                chapterSelected = false;
                setSnackbar("Failed to select chapter", "alert");
                setViews(this);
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
