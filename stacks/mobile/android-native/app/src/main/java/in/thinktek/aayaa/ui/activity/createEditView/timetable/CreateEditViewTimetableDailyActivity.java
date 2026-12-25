package in.thinktek.aayaa.ui.activity.createEditView.timetable;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.TIMETABLE_CREATE_UPDATE_DAILY_TIMETABLE;
import static in.thinktek.aayaa.tools.AppConstants.TIMETABLE_GET_INDIVIDUAL_TIMETABLE_DAILY;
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
import android.widget.FrameLayout;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.timetable.IndividualTimetableDailyModel;
import in.thinktek.aayaa.model.individual.timetable.IndividualTimetableDailyObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewTimetableDailyActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewTimetableDailyActivity.class.getSimpleName();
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
    private AlertDialog mAlertDialog;
    private boolean changesMade = false, canEdit = false;
    private static final int REQUEST_SELECT_CLASS = 963;
    private static final int REQUEST_SELECT_DIVISION = 964;
    private static final int REQUEST_SELECT_CLASSROOM = 965;
    private static final int REQUEST_SELECT_TEACHER = 966;
    private static final int REQUEST_SELECT_SUBJECT_TEACHER = 967;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private String type = "create",activityTitle,lectureStartTime = "",lectureEndTime = "",
            classImageLink = "",classTitle = "",classAbb = "",divisionImageLink = "",
            divisionTitle = "",divisionAbb = "",classroomImageLink = "",classroomTitle = "",
            classroomAbb = "",subjectImageLink = "",subjectTitle = "",subjectAbb = "",
            teacherImageLink = "",teacherName = "",teacherAbb = "",teacherUserSubAccountType = "Teacher"
            ,timetableType = "teacher";
    private boolean classSelected,divisionSelected,subjectSelected,teacherSelected,classroomSelected;
    private ProgressDialog progressDialog;
    int schoolClassId = 0, schoolDivId = 0,subjectId = 0,teacherId = 0,isBreak = 0,
            classroomLocationId = 0,timetableDailyId = 0,timetableId = 0,
            classHasImage = 0,divisionHasImage = 0,classroomHasImage = 0,subjectHasImage = 0,
            teacherHasImage = 0;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "", positionTitle = "";
    int createdByHasImage = 0,lectureIsInProcess = 0,lectureIsOver = 0, position = 0;

    FrameLayout frameLayoutDate;
    TextView textViewDate;

    CardView cardViewLectureTime;
    CheckBox checkBoxIsBreak;
    TextView textViewLectureTimeTitle;
    LinearLayout linearLayoutExamDateTime;
    TextInputLayout textInputLayoutLectureStartTime;
    EditText editTextLectureStartTime;
    TextInputLayout textInputLayoutLectureEndTime;
    EditText editTextLectureEndTime;

    CardView cardViewClass;
    TextView textViewClassTag;
    LinearLayout linearLayoutMainClass;
    RelativeLayout relativeLayoutImageMainClass;
    RelativeLayout relativeLayoutOuterCircleImageViewClass;
    CircleImageView circleImageViewPicClass;
    RelativeLayout relativeLayoutInnerTextViewClass;
    TextView textViewAbbClass;
    TextView textViewClassTitle;
    Button buttonSelectClass;

    CardView cardViewDivision;
    TextView textViewDivisionTag;
    LinearLayout linearLayoutMainDivision;
    RelativeLayout relativeLayoutImageMainDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewDivision;
    CircleImageView circleImageViewPicDivision;
    RelativeLayout relativeLayoutInnerTextViewDivision;
    TextView textViewAbbDivision;
    TextView textViewDivisionTitle;
    Button buttonSelectDivision;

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

    CardView cardViewClassroom;
    TextView textViewClassroomTag;
    LinearLayout linearLayoutMainClassroom;
    RelativeLayout relativeLayoutImageMainClassroom;
    RelativeLayout relativeLayoutOuterCircleImageViewClassroom;
    CircleImageView circleImageViewPicClassroom;
    RelativeLayout relativeLayoutInnerTextViewClassroom;
    TextView textViewAbbClassroom;
    TextView textViewClassroomTitle;
    Button buttonSelectClassroom;

    CardView cardViewTeacher;
    TextView textViewTeacherTag;
    LinearLayout linearLayoutMainTeacher;
    RelativeLayout relativeLayoutImageMainTeacher;
    RelativeLayout relativeLayoutOuterCircleImageViewTeacher;
    CircleImageView circleImageViewPicTeacher;
    RelativeLayout relativeLayoutInnerTextViewTeacher;
    TextView textViewAbbTeacher;
    TextView textViewTeacherTitle;
    Button buttonSelectTeacher;

    Snackbar snackbar;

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
                    startActivity(i);
                }
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_view_timetable);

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

        frameLayoutDate = findViewById(R.id.frame_layout_date);
        textViewDate = findViewById(R.id.text_view_date);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewLectureTime = findViewById(R.id.card_view_lecture_time);
        checkBoxIsBreak = findViewById(R.id.check_box_is_break);
        textViewLectureTimeTitle = findViewById(R.id.text_view_lecture_time_title);
        linearLayoutExamDateTime = findViewById(R.id.linear_layout_exam_date_time);
        textInputLayoutLectureStartTime = findViewById(R.id.text_input_layout_lecture_start_time);
        editTextLectureStartTime = findViewById(R.id.edit_text_lecture_start_time);
        textInputLayoutLectureEndTime = findViewById(R.id.text_input_layout_lecture_end_time);
        editTextLectureEndTime = findViewById(R.id.edit_text_lecture_end_time);

        cardViewClass = findViewById(R.id.card_view_class);
        textViewClassTag = findViewById(R.id.text_view_class_tag);
        linearLayoutMainClass = findViewById(R.id.linear_layout_main_class);
        relativeLayoutImageMainClass = findViewById(R.id.relative_layout_image_main_class);
        relativeLayoutOuterCircleImageViewClass = findViewById(R.id.relative_layout_outer_circle_image_view_class);
        circleImageViewPicClass = findViewById(R.id.circle_image_view_pic_class);
        relativeLayoutInnerTextViewClass = findViewById(R.id.relative_layout_inner_text_view_class);
        textViewAbbClass = findViewById(R.id.text_view_abb_class);
        textViewClassTitle = findViewById(R.id.text_view_class_title);
        buttonSelectClass = findViewById(R.id.button_select_class);

        cardViewDivision = findViewById(R.id.card_view_division);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);
        buttonSelectDivision = findViewById(R.id.button_select_division);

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

        cardViewClassroom = findViewById(R.id.card_view_classroom);
        textViewClassroomTag = findViewById(R.id.text_view_classroom_tag);
        linearLayoutMainClassroom = findViewById(R.id.linear_layout_main_classroom);
        relativeLayoutImageMainClassroom = findViewById(R.id.relative_layout_image_main_classroom);
        relativeLayoutOuterCircleImageViewClassroom = findViewById(R.id.relative_layout_outer_circle_image_view_classroom);
        circleImageViewPicClassroom = findViewById(R.id.circle_image_view_pic_classroom);
        relativeLayoutInnerTextViewClassroom = findViewById(R.id.relative_layout_inner_text_view_classroom);
        textViewAbbClassroom = findViewById(R.id.text_view_abb_classroom);
        textViewClassroomTitle = findViewById(R.id.text_view_classroom_title);
        buttonSelectClassroom = findViewById(R.id.button_select_classroom);

        cardViewTeacher = findViewById(R.id.card_view_teacher);
        textViewTeacherTag = findViewById(R.id.text_view_teacher_tag);
        linearLayoutMainTeacher = findViewById(R.id.linear_layout_main_teacher);
        relativeLayoutImageMainTeacher = findViewById(R.id.relative_layout_image_main_teacher);
        relativeLayoutOuterCircleImageViewTeacher = findViewById(R.id.relative_layout_outer_circle_image_view_teacher);
        circleImageViewPicTeacher = findViewById(R.id.circle_image_view_pic_teacher);
        relativeLayoutInnerTextViewTeacher = findViewById(R.id.relative_layout_inner_text_view_teacher);
        textViewAbbTeacher = findViewById(R.id.text_view_abb_teacher);
        textViewTeacherTitle = findViewById(R.id.text_view_teacher_title);
        buttonSelectTeacher = findViewById(R.id.button_select_teacher);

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
        timetableType = getIntent().getStringExtra("timetable_type");
        position = getIntent().getIntExtra("position",position);

        if(type.equalsIgnoreCase("create")){
            if(timetableType.equalsIgnoreCase("division")){
                classSelected = true;
                divisionSelected = true;
                teacherSelected = false;

                schoolDivId = getIntent().getIntExtra("school_div_id",0);
                divisionTitle = getIntent().getStringExtra("division_name");

                cardViewClass.setVisibility(GONE);
                cardViewDivision.setVisibility(GONE);
            }else if(timetableType.equalsIgnoreCase("teacher")){
                classSelected = false;
                divisionSelected = false;
                teacherSelected = true;

                teacherId = getIntent().getIntExtra("teacher_id",0);
                teacherName = getIntent().getStringExtra("teacher_name");
                cardViewTeacher.setVisibility(GONE);
            }else{
                classSelected = false;
                divisionSelected = false;
                teacherSelected = false;
            }
        }

        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE, position); // Adding days
        positionTitle = df.format(c.getTime());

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

        frameLayoutDate.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent("Guest")));
        textViewDate.setText(positionTitle);
        textViewDate.setTypeface(mTypefaceHeading);
        textViewDate.setTextColor(ContextCompat.getColor(textViewDate.getContext(),
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewLectureTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsBreak.setText("Lecture is a break");
        checkBoxIsBreak.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsBreak.setTypeface(mTypefaceSubHeading);
        checkBoxIsBreak.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isBreak = 1;
                    cardViewSubject.setVisibility(GONE);
                    cardViewTeacher.setVisibility(GONE);
                } else {
                    isBreak = 0;
                    cardViewSubject.setVisibility(VISIBLE);
                    cardViewTeacher.setVisibility(VISIBLE);
                }
            }
        });
        textViewLectureTimeTitle.setText("Lecture times -");
        textViewLectureTimeTitle.setTypeface(mTypefaceHeading);
        textViewLectureTimeTitle.setTextColor(ContextCompat.getColor(textViewLectureTimeTitle.getContext(),
                ColorProvider.ColorPrimaryText()));

        textInputLayoutLectureStartTime.setCounterEnabled(true);
        textInputLayoutLectureStartTime.setErrorEnabled(true);
        textInputLayoutLectureStartTime.setCounterMaxLength(100);
        textInputLayoutLectureStartTime.setTypeface(mTypefaceHeading);

        editTextLectureStartTime.setTypeface(mTypefaceSubHeading);
        editTextLectureStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLectureStartTime.setHint("");
            editTextLectureStartTime.setHint("Start time");
            editTextLectureStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLectureStartTime.setHint("");
            textInputLayoutLectureStartTime.setHint("Start time");
        }

        editTextLectureStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                int mHour = c.get(Calendar.HOUR_OF_DAY);
                int mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextLectureStartTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextLectureStartTime.setText(hourOfDay + ":" + minute + "");
                                }

                                lectureStartTime = editTextLectureStartTime.getText().toString();
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutLectureEndTime.setCounterEnabled(true);
        textInputLayoutLectureEndTime.setErrorEnabled(true);
        textInputLayoutLectureEndTime.setCounterMaxLength(100);
        textInputLayoutLectureEndTime.setTypeface(mTypefaceHeading);

        editTextLectureEndTime.setTypeface(mTypefaceSubHeading);
        editTextLectureEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLectureEndTime.setHint("");
            editTextLectureEndTime.setHint("End time");
            editTextLectureEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLectureEndTime.setHint("");
            textInputLayoutLectureEndTime.setHint("End time");
        }

        editTextLectureEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                int mHour = c.get(Calendar.HOUR_OF_DAY);
                int mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextLectureEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextLectureEndTime.setText(hourOfDay + ":" + minute + "");
                                }

                                lectureEndTime = editTextLectureEndTime.getText().toString();
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });


        cardViewClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassTag.setText("Class -");
        textViewClassTag.setTypeface(mTypefaceHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectClass.setTypeface(mTypefaceHeading);
        buttonSelectClass.setBackgroundColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectClass.setTextColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorWhite));
        buttonSelectClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (type.equalsIgnoreCase("create") && timetableType.equalsIgnoreCase("teacher")) {
                    if (subjectSelected) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select class");
                        intent.putExtra("select", "class");
                        intent.putExtra("type", "subject");
                        intent.putExtra("id", subjectId);
                        startActivityForResult(intent, REQUEST_SELECT_CLASS);
                    }else{
                        setSnackbar("Select subject before selecting class", "alert");
                    }
                }else{
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select class");
                    intent.putExtra("select", "class");
                    intent.putExtra("type", "all_school");
                    intent.putExtra("id", SCHOOL_ID);
                    startActivityForResult(intent, REQUEST_SELECT_CLASS);
                }
            }
        });


        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDivisionTag.setText("Division -");
        textViewDivisionTag.setTypeface(mTypefaceHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectDivision.setTypeface(mTypefaceHeading);
        buttonSelectDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectDivision.setTextColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorWhite));
        buttonSelectDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(classSelected){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title","Select division");
                    intent.putExtra("select","division");
                    intent.putExtra("type","class");
                    intent.putExtra("id",schoolClassId);
                    startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                }else{
                    setSnackbar("Select class before selecting division","alert");
                }
            }
        });


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setText("Subject -");
        textViewSubjectTag.setTypeface(mTypefaceHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (type.equalsIgnoreCase("create") && timetableType.equalsIgnoreCase("teacher")) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select subject");
                    intent.putExtra("select", "subject");
                    intent.putExtra("type", "teacher_subject");
                    intent.putExtra("id", teacherId);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                }else{
                    if (classSelected) {
                        if(divisionSelected){
                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                            intent.putExtra("activity_title", "Select subject");
                            intent.putExtra("select", "subject");
                            intent.putExtra("type", "division");
                            intent.putExtra("id", schoolDivId);
                            startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                        }else{
                            setSnackbar("Select division before selecting subject", "alert");
                        }
                    } else {
                        setSnackbar("Select class before selecting subject", "alert");
                    }
                }
            }
        });


        cardViewClassroom.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassroomTag.setText("Classroom -");
        textViewClassroomTag.setTypeface(mTypefaceHeading);
        textViewClassroomTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectClassroom.setTypeface(mTypefaceHeading);
        buttonSelectClassroom.setBackgroundColor(ContextCompat.getColor(buttonSelectClassroom.getContext(), R.color.ColorButtonSelect));
        buttonSelectClassroom.setTextColor(ContextCompat.getColor(buttonSelectClassroom.getContext(), R.color.ColorWhite));
        buttonSelectClassroom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select classroom");
                intent.putExtra("select","classroom");
                intent.putExtra("type","school");
                intent.putExtra("id",SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_CLASSROOM);
            }
        });


        cardViewTeacher.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewTeacherTag.setText("Teacher -");
        textViewTeacherTag.setTypeface(mTypefaceHeading);
        textViewTeacherTag.setTextColor(ContextCompat.getColor(textViewTeacherTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectTeacher.setTypeface(mTypefaceHeading);
        buttonSelectTeacher.setBackgroundColor(ContextCompat.getColor(buttonSelectTeacher.getContext(), R.color.ColorButtonSelect));
        buttonSelectTeacher.setTextColor(ContextCompat.getColor(buttonSelectTeacher.getContext(), R.color.ColorWhite));
        buttonSelectTeacher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(isBreak > 0){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title","Select teacher");
                    intent.putExtra("select","teacher");
                    intent.putExtra("type","all");
                    intent.putExtra("id",SCHOOL_ID);
                    startActivityForResult(intent, REQUEST_SELECT_TEACHER);
                }else{
                    if(subjectSelected){
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select teacher");
                        intent.putExtra("select","teacher");
                        intent.putExtra("type","subject");
                        intent.putExtra("id",subjectId);
                        startActivityForResult(intent, REQUEST_SELECT_SUBJECT_TEACHER);
                    }else{
                        setSnackbar("Select subject before selecting teacher","alert");
                    }
                }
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


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (type.equalsIgnoreCase("create") && !timetableType.equalsIgnoreCase("division") && schoolClassId == 0){
                        setSnackbar("Please select a class", "alert");
                    }else if(type.equalsIgnoreCase("create") && !timetableType.equalsIgnoreCase("division") && !classSelected){
                        setSnackbar("Please select a class", "alert");
                    }else if (schoolClassId == 0){
                        setSnackbar("Please select a class", "alert");
                    }else if(!classSelected){
                        setSnackbar("Please select a class", "alert");
                    }else if (schoolDivId == 0){
                        setSnackbar("Please select a division", "alert");
                    }else if(!divisionSelected){
                        setSnackbar("Please select a division", "alert");
                    } else if (isBreak == 0 && subjectId == 0) {
                        setSnackbar("Please select a subject", "alert");
                    } else if (isBreak == 0 && !subjectSelected) {
                        setSnackbar("Please select a subject", "alert");
                    } else if (isBreak == 0 && teacherId == 0) {
                        setSnackbar("Please select a teacher", "alert");
                    } else if (isBreak == 0 && !teacherSelected) {
                        setSnackbar("Please select a teacher", "alert");
                    } else if (isBreak == 0 && classroomLocationId == 0) {
                        setSnackbar("Please select a classroom", "alert");
                    } else if (isBreak == 0 && !classroomSelected) {
                        setSnackbar("Please select a classroom", "alert");
                    } else if (editTextLectureStartTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Lecture starting time cannot be blank ", "alert");
                    } else if (editTextLectureEndTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Lecture ending time cannot be blank ", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewTimetableDailyActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new lecture");
                            }else{
                                progressDialog.setTitle("Updating lecture");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            lectureStartTime = editTextLectureStartTime.getText().toString();
                            lectureEndTime = editTextLectureEndTime.getText().toString();

                            if(checkBoxIsBreak.isChecked()){
                                isBreak = 1;
                            }else{
                                isBreak = 0;
                            }
                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + TIMETABLE_CREATE_UPDATE_DAILY_TIMETABLE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if(IS_COMPRESSED > 0){
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response TIMETABLE_CREATE_UPDATE_DAILY_TIMETABLE " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("Lecture has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create lecture. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create lecture. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create lecture. Please try again","alert");
                                        progressDialog.dismiss();
                                        error.printStackTrace();
                                        Log.d(TAG, "VolleyError "+ error.toString());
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
                                        params.put("date", positionTitle);
                                        params.put("timetable_type", timetableType);
                                        params.put("timetable_id", String.valueOf(timetableId));
                                        params.put("start_time", lectureStartTime);
                                        params.put("end_time", lectureEndTime);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("is_break", String.valueOf(isBreak));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("timetable_daily_id", String.valueOf(timetableDailyId));
                                        if(isBreak == 0){
                                            params.put("subject_id", String.valueOf(subjectId));
                                            params.put("teacher_id", String.valueOf(teacherId));
                                        }
                                        if(classroomLocationId > 0){
                                            params.put("class_room_location_id", String.valueOf(classroomLocationId));
                                        }

                                        Log.d(TAG, "type " + USER_ID);
                                        Log.d(TAG, "date " + positionTitle);
                                        Log.d(TAG, "timetable_type " + timetableType);
                                        Log.d(TAG, "timetable_id " + String.valueOf(timetableId));
                                        Log.d(TAG, "start_time " + lectureStartTime);
                                        Log.d(TAG, "end_time " + lectureEndTime);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "is_break " + String.valueOf(isBreak));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "timetable_daily_id " + String.valueOf(timetableDailyId));
                                        if(isBreak == 0){
                                            Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                            Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                                        }
                                        if(classroomLocationId > 0){
                                            Log.d(TAG, "class_room_location_id " + String.valueOf(classroomLocationId));
                                        }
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
                                        Log.d(TAG, "Response TIMETABLE_CREATE_UPDATE_DAILY_TIMETABLE " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("Lecture has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create lecture. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create lecture. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create lecture. Please try again","alert");
                                        progressDialog.dismiss();
                                        error.printStackTrace();
                                        Log.d(TAG, "VolleyError "+ error.toString());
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
                                        params.put("date", positionTitle);
                                        params.put("timetable_type", timetableType);
                                        params.put("timetable_id", String.valueOf(timetableId));
                                        params.put("start_time", lectureStartTime);
                                        params.put("end_time", lectureEndTime);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("is_break", String.valueOf(isBreak));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("timetable_daily_id", String.valueOf(timetableDailyId));
                                        if(isBreak == 0){
                                            params.put("subject_id", String.valueOf(subjectId));
                                            params.put("teacher_id", String.valueOf(teacherId));
                                        }
                                        if(classroomLocationId > 0){
                                            params.put("class_room_location_id", String.valueOf(classroomLocationId));
                                        }

                                        Log.d(TAG, "type " + USER_ID);
                                        Log.d(TAG, "date " + positionTitle);
                                        Log.d(TAG, "timetable_type " + timetableType);
                                        Log.d(TAG, "timetable_id " + String.valueOf(timetableId));
                                        Log.d(TAG, "start_time " + lectureStartTime);
                                        Log.d(TAG, "end_time " + lectureEndTime);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "is_break " + String.valueOf(isBreak));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "timetable_daily_id " + String.valueOf(timetableDailyId));
                                        if(isBreak == 0){
                                            Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                            Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                                        }
                                        if(classroomLocationId > 0){
                                            Log.d(TAG, "class_room_location_id " + String.valueOf(classroomLocationId));
                                        }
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
                        }else{
                            noInternetError();
                        }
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
                if(lectureIsInProcess > 0){
                    canEdit = false;
                    setSnackbar("Lecture is in process. Edits cannot be made", "warning");
                }else if (lectureIsOver > 0){
                    canEdit = false;
                    setSnackbar("Lecture is over. Edits cannot be made", "warning");
                }else{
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
            }
        });


        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            if(timetableType.equalsIgnoreCase("division")){
                activityTitle = "Create a lecture for "+divisionTitle;
            }else if(timetableType.equalsIgnoreCase("teacher")){
                activityTitle = "Create a lecture for "+teacherName;
            }else{
                activityTitle = "Create a lecture";
            }
        }else{
            /*Get individual timetable daily lecture*/
            timetableDailyId = getIntent().getIntExtra("timetable_daily_id",0);
            activityTitle = "Edit lecture";
            frameLayoutDate.setVisibility(GONE);
            if(timetableDailyId > 0){
                progressDialog = new ProgressDialog(CreateEditViewTimetableDailyActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching lecture details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + TIMETABLE_GET_INDIVIDUAL_TIMETABLE_DAILY;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response TIMETABLE_GET_INDIVIDUAL_TIMETABLE_DAILY " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get lecture details. Please try again","info");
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

                            params.put("timetable_daily_id", String.valueOf(timetableDailyId));
                            Log.d(TAG, "timetable_daily_id " + String.valueOf(timetableDailyId));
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
                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                /* Restart app maybe */
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            } else {
                                setSnackbar("Retrying. Attempt number - " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response TIMETABLE_GET_INDIVIDUAL_TIMETABLE_DAILY " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get lecture details. Please try again","info");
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

                            params.put("timetable_daily_id", String.valueOf(timetableDailyId));
                            Log.d(TAG, "timetable_daily_id " + String.valueOf(timetableDailyId));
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
                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                /* Restart app maybe */
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            } else {
                                setSnackbar("Retrying. Attempt number - " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(stringRequest);
                }
            }else{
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

    private void onResponseCall(Context context,String response){
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualTimetableDailyModel individualTimetableDailyModel;

        if (!response.isEmpty()) {
            IndividualTimetableDailyObjectModel individualTimetableDailyObjectModel = mGson.fromJson(response, IndividualTimetableDailyObjectModel.class);
            error = individualTimetableDailyObjectModel.isError();
            if(error){
                setSnackbar("Unable to get timetable template lecture details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualTimetableDailyModel = individualTimetableDailyObjectModel.getIndividualTimetableDailyModel();
                if(individualTimetableDailyModel != null){
                    /*Set model variables and call setView*/
                    timetableDailyId = individualTimetableDailyModel.getTimetableDailyId();
                    lectureStartTime = individualTimetableDailyModel.getLectureStartTime();
                    lectureEndTime = individualTimetableDailyModel.getLectureEndTime();
                    isBreak = individualTimetableDailyModel.getIsBreak();

                    schoolDivId = individualTimetableDailyModel.getSchoolDivId();
                    divisionTitle = individualTimetableDailyModel.getDivName();
                    divisionAbb = individualTimetableDailyModel.getDivAbb();
                    divisionHasImage = individualTimetableDailyModel.getDivHasImage();
                    divisionImageLink = individualTimetableDailyModel.getDivImageLink();

                    schoolClassId = individualTimetableDailyModel.getSchoolClassId();
                    classTitle = individualTimetableDailyModel.getClassName();
                    classAbb = individualTimetableDailyModel.getClassAbb();
                    classHasImage = individualTimetableDailyModel.getClassHasImage();
                    classImageLink = individualTimetableDailyModel.getClassImageLink();

                    teacherId = individualTimetableDailyModel.getTeacherId();
                    teacherName = individualTimetableDailyModel.getTeacherName();
                    teacherAbb = individualTimetableDailyModel.getTeacherAbb();
                    teacherHasImage = individualTimetableDailyModel.getTeacherHasImage();
                    teacherImageLink = individualTimetableDailyModel.getTeacherImageLink();
                    teacherUserSubAccountType = "Teacher";

                    subjectId = individualTimetableDailyModel.getSubjectId();
                    subjectTitle = individualTimetableDailyModel.getSubjectTitle();
                    subjectAbb = individualTimetableDailyModel.getSubjectAbb();
                    subjectHasImage = individualTimetableDailyModel.getSubjectHasImage();
                    subjectImageLink = individualTimetableDailyModel.getSubjectImageLink();

                    classroomLocationId = individualTimetableDailyModel.getClassroomLocationId();
                    classroomTitle = individualTimetableDailyModel.getClassroomTitle();
                    classroomAbb = individualTimetableDailyModel.getClassroomAbb();
                    classroomHasImage = individualTimetableDailyModel.getClassroomHasImage();
                    classroomImageLink = individualTimetableDailyModel.getClassroomImageLink();

                    isDeleted = individualTimetableDailyModel.getIsDeleted();
                    createdByName = individualTimetableDailyModel.getCreatedByUserName();
                    createdByHasImage = individualTimetableDailyModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualTimetableDailyModel.getCreatedByUserImageLink();
                    createdByAbb = individualTimetableDailyModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualTimetableDailyModel.getCreatedByUserSubAccountType();
                    createdByDate = individualTimetableDailyModel.getDateCreated();
                    createdByDateTag = individualTimetableDailyModel.getDateModified();

                    lectureIsInProcess = individualTimetableDailyModel.getLectureIsInProcess();
                    lectureIsOver = individualTimetableDailyModel.getLectureIsOver();

                    if(schoolClassId != 0){
                        classSelected = true;
                    }else{
                        classSelected = false;
                    }

                    if(schoolDivId != 0){
                        divisionSelected = true;
                    }else{
                        divisionSelected = false;
                    }

                    if(subjectId != 0){
                        subjectSelected = true;
                    }else{
                        subjectSelected = false;
                    }

                    if(classroomLocationId != 0){
                        classroomSelected = true;
                    }else{
                        classroomSelected = false;
                    }

                    if(teacherId != 0){
                        teacherSelected = true;
                    }else{
                        teacherSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get lecture details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get lecture details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewLectureTime.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewClassroom.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);

            if(timetableType.equalsIgnoreCase("division")){
                cardViewTeacher.setVisibility(VISIBLE);
                cardViewClass.setVisibility(GONE);
                cardViewDivision.setVisibility(GONE);
            }else{
                cardViewTeacher.setVisibility(GONE);
                cardViewClass.setVisibility(VISIBLE);
                cardViewDivision.setVisibility(VISIBLE);
            }
        } else {
            cardViewLectureTime.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewClassroom.setVisibility(VISIBLE);
            cardViewTeacher.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
            frameLayoutDate.setVisibility(GONE);
        }

        if (type.equalsIgnoreCase("create") && timetableType.equalsIgnoreCase("teacher")) {
            checkBoxIsBreak.setVisibility(GONE);
        }else{
            checkBoxIsBreak.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxIsBreak.setEnabled(true);
            checkBoxDelete.setEnabled(true);

            textInputLayoutLectureStartTime.setEnabled(true);
            textInputLayoutLectureEndTime.setEnabled(true);

            if (type.equalsIgnoreCase("create")){
                if(timetableType.equalsIgnoreCase("division")){
                    AnimationHelper.collapse(buttonSelectClass);
                    buttonSelectClass.setEnabled(false);

                    AnimationHelper.collapse(buttonSelectDivision);
                    buttonSelectDivision.setEnabled(false);

                    AnimationHelper.expand(buttonSelectTeacher);
                    buttonSelectTeacher.setEnabled(true);
                }else{
                    AnimationHelper.expand(buttonSelectClass);
                    buttonSelectClass.setEnabled(true);

                    AnimationHelper.expand(buttonSelectDivision);
                    buttonSelectDivision.setEnabled(true);

                    AnimationHelper.collapse(buttonSelectTeacher);
                    buttonSelectTeacher.setEnabled(false);
                }
            }else{
                AnimationHelper.expand(buttonSelectClass);
                buttonSelectClass.setEnabled(true);

                AnimationHelper.expand(buttonSelectDivision);
                buttonSelectDivision.setEnabled(true);

                AnimationHelper.collapse(buttonSelectTeacher);
                buttonSelectTeacher.setEnabled(true);
            }

            AnimationHelper.expand(buttonSelectClassroom);
            buttonSelectClassroom.setEnabled(true);

            AnimationHelper.expand(buttonSelectSubject);
            buttonSelectSubject.setEnabled(true);

            editTextLectureStartTime.setEnabled(true);
            editTextLectureEndTime.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsBreak.setEnabled(false);
            checkBoxDelete.setEnabled(false);

            textInputLayoutLectureStartTime.setEnabled(false);
            textInputLayoutLectureEndTime.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClass);
            buttonSelectClass.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClassroom);
            buttonSelectClassroom.setEnabled(false);

            AnimationHelper.collapse(buttonSelectDivision);
            buttonSelectDivision.setEnabled(false);

            AnimationHelper.collapse(buttonSelectTeacher);
            buttonSelectTeacher.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSubject);
            buttonSelectSubject.setEnabled(false);

            editTextLectureStartTime.setEnabled(false);
            editTextLectureEndTime.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!lectureStartTime.equalsIgnoreCase("")) {
            editTextLectureStartTime.setText(lectureStartTime);
        }

        if (!lectureEndTime.equalsIgnoreCase("")) {
            editTextLectureEndTime.setText(lectureEndTime);
        }

        if (divisionSelected) {
            AnimationHelper.expand(linearLayoutMainDivision);
            buttonSelectDivision.setText("Change division");
        } else {
            AnimationHelper.collapse(linearLayoutMainDivision);
            buttonSelectDivision.setText("Select division");
        }

        if (classSelected) {
            AnimationHelper.expand(linearLayoutMainClass);
            buttonSelectClass.setText("Change class");
        } else {
            AnimationHelper.collapse(linearLayoutMainClass);
            buttonSelectClass.setText("Select class");
        }

        if (teacherSelected) {
            AnimationHelper.expand(linearLayoutMainTeacher);
            buttonSelectTeacher.setText("Change teacher");
        } else {
            AnimationHelper.collapse(linearLayoutMainTeacher);
            buttonSelectTeacher.setText("Select teacher");
        }

        if (subjectSelected) {
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        } else {
            AnimationHelper.collapse(linearLayoutMainSubject);
            buttonSelectSubject.setText("Select subject");
        }

        if (classroomSelected) {
            AnimationHelper.expand(linearLayoutMainClassroom);
            buttonSelectClassroom.setText("Change classroom");
        } else {
            AnimationHelper.collapse(linearLayoutMainClassroom);
            buttonSelectClassroom.setText("Select classroom");
        }

        if(isBreak > 0){
            checkBoxIsBreak.setChecked(true);
            cardViewSubject.setVisibility(GONE);
            cardViewTeacher.setVisibility(GONE);
            AnimationHelper.collapse(linearLayoutMainTeacher);
            AnimationHelper.collapse(linearLayoutMainSubject);
        }else{
            checkBoxIsBreak.setChecked(false);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(classSelected){
            if(classHasImage > 0){
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.VISIBLE);
                circleImageViewPicClass.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewClass.setVisibility(View.GONE);
                textViewAbbClass.setVisibility(View.GONE);

                if (classImageLink != null) {
                    if (classImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicClass.getContext()).clear(
                            circleImageViewPicClass.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicClass.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicClass.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicClass.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.GONE);
                circleImageViewPicClass.setVisibility(View.GONE);

                relativeLayoutInnerTextViewClass.setVisibility(View.VISIBLE);
                textViewAbbClass.setVisibility(View.VISIBLE);

                textViewAbbClass.setText(classAbb);
                textViewAbbClass.setTypeface(mTypefaceHeading);
                textViewAbbClass.setTextColor(ContextCompat.getColor(textViewAbbClass.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewClass.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClass.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbClass.setBackground(ContextCompat.getDrawable(textViewAbbClass.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewClassTitle.setText(classTitle);
            textViewClassTitle.setTypeface(mTypefaceHeading);
            textViewClassTitle.setTextColor(ContextCompat.getColor(textViewClassTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(divisionSelected){
            if(divisionHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewDivision.setVisibility(View.GONE);
                circleImageViewPicDivision.setVisibility(View.GONE);

                relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                textViewAbbDivision.setVisibility(View.VISIBLE);

                textViewAbbDivision.setText(divisionAbb);
                textViewAbbDivision.setTypeface(mTypefaceHeading);
                textViewAbbDivision.setTextColor(ContextCompat.getColor(textViewAbbDivision.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewDivision.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbDivision.setBackground(ContextCompat.getDrawable(textViewAbbDivision.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewDivisionTitle.setText(divisionTitle);
            textViewDivisionTitle.setTypeface(mTypefaceHeading);
            textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(teacherSelected){
            if(teacherHasImage > 0){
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
                circleImageViewPicTeacher.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(teacherUserSubAccountType)));
                circleImageViewPicTeacher.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewTeacher.setVisibility(View.GONE);
                circleImageViewPicTeacher.setVisibility(View.GONE);

                relativeLayoutInnerTextViewTeacher.setVisibility(View.VISIBLE);
                textViewAbbTeacher.setVisibility(View.VISIBLE);

                textViewAbbTeacher.setText(teacherAbb);
                textViewAbbTeacher.setTypeface(mTypefaceHeading);
                textViewAbbTeacher.setTextColor(ContextCompat.getColor(textViewAbbTeacher.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewTeacher.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewTeacher.getContext(),
                        CircleProvider.ColorDark(teacherUserSubAccountType)));
                textViewAbbTeacher.setBackground(ContextCompat.getDrawable(textViewAbbTeacher.getContext(),
                        CircleProvider.ColorPrimary(teacherUserSubAccountType)));
            }

            textViewTeacherTitle.setText(teacherName);
            textViewTeacherTitle.setTypeface(mTypefaceHeading);
            textViewTeacherTitle.setTextColor(ContextCompat.getColor(textViewTeacherTitle.getContext(),
                    ColorProvider.ColorPrimary(teacherUserSubAccountType)));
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
                circleImageViewPicSubject.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
        }

        if(classroomSelected){
            if(classroomHasImage > 0){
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

            }else{
                relativeLayoutOuterCircleImageViewClassroom.setVisibility(View.GONE);
                circleImageViewPicClassroom.setVisibility(View.GONE);

                relativeLayoutInnerTextViewClassroom.setVisibility(View.VISIBLE);
                textViewAbbClassroom.setVisibility(View.VISIBLE);

                textViewAbbClassroom.setText(classroomAbb);
                textViewAbbClassroom.setTypeface(mTypefaceHeading);
                textViewAbbClassroom.setTextColor(ContextCompat.getColor(textViewAbbClassroom.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewClassroom.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClassroom.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbClassroom.setBackground(ContextCompat.getDrawable(textViewAbbClassroom.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewClassroomTitle.setText(classroomTitle);
            textViewClassroomTitle.setTypeface(mTypefaceHeading);
            textViewClassroomTitle.setTextColor(ContextCompat.getColor(textViewClassroomTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
        }

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByDate.setText("Date created - "+createdByDate);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewClassTag.setText("Class - ");
        textViewClassTag.setTypeface(mTypefaceHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewDivisionTag.setText("Division - ");
        textViewDivisionTag.setTypeface(mTypefaceHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewTeacherTag.setText("Teacher - ");
        textViewTeacherTag.setTypeface(mTypefaceHeading);
        textViewTeacherTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewClassroomTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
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
                case REQUEST_SELECT_CLASS:{
                    int currentSchoolClassId = schoolClassId;
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id", 0);
                    classTitle = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    classSelected = true;

                    if(currentSchoolClassId != schoolClassId){
                        subjectSelected = false;
                        teacherSelected = false;
                    }
                    setSnackbar("Class selected", "info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_DIVISION:{
                    int currentSchoolDivId = schoolDivId;
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id", 0);
                    divisionTitle = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;

                    if(currentSchoolDivId != schoolDivId){
                        subjectSelected = false;
                        teacherSelected = false;
                    }
                    setSnackbar("Division selected", "info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_CLASSROOM:{
                    classroomImageLink = data.getStringExtra("select_image_link");
                    classroomHasImage = data.getIntExtra("select_has_image", 0);
                    classroomLocationId = data.getIntExtra("select_id",0);
                    classroomTitle = data.getStringExtra("select_title");
                    classroomAbb = data.getStringExtra("select_abb");
                    classroomSelected = true;
                    setSnackbar("Classroom selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_SUBJECT:{
                    int currentSubjectId = subjectId;
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectId = data.getIntExtra("select_id", 0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;

                    if(currentSubjectId != subjectId){
                        teacherSelected = false;
                    }
                    setSnackbar("Subject selected", "info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_TEACHER:
                case REQUEST_SELECT_SUBJECT_TEACHER:{
                    teacherImageLink = data.getStringExtra("select_image_link");
                    teacherHasImage = data.getIntExtra("select_has_image", 0);
                    teacherId = data.getIntExtra("select_id",0);
                    teacherName = data.getStringExtra("select_title");
                    teacherAbb = data.getStringExtra("select_abb");
                    teacherSelected = true;
                    setSnackbar("Teacher selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_CLASS){
                classSelected = false;
                setSnackbar("Failed to select class","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_DIVISION){
                classSelected = false;
                setSnackbar("Failed to select division","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_CLASSROOM){
                classroomSelected = false;
                setSnackbar("Failed to select classroom","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_TEACHER){
                teacherSelected = false;
                setSnackbar("Failed to select teacher","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_SUBJECT_TEACHER){
                teacherSelected = false;
                setSnackbar("Failed to select teacher","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_SUBJECT){
                subjectSelected = false;
                setSnackbar("Failed to select subject","alert");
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
