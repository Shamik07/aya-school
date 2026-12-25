package in.thinktek.aayaa.ui.activity.createEditView.applications;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_ADD_SUBJECT_GUEST_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_GET_INDIVIDUAL_GUEST_TEACHER_SUBJECT;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_REMOVE_SUBJECT_GUEST_TEACHER;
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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.IndividualGuestTeacherSubjectModel;
import in.thinktek.aayaa.model.individual.IndividualGuestTeacherSubjectObjectModel;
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

public class CreateEditApplicationSubject extends AppCompatActivity {
    private static final String TAG = CreateEditApplicationSubject.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewStreamTag,textViewAbbStream,textViewStreamTitle,
            textViewCourseTag, textViewAbbCourse,textViewCourseTitle, textViewCourseYearTag, textViewAbbCourseYear,
            textViewCourseYearTitle,textViewCourseSemTag,textViewAbbCourseSem, textViewCourseSemTitle,
            textViewCourseUnitTag,textViewAbbCourseUnit,textViewCourseUnitTitle,
            textViewSubjectTag,textViewAbbSubject,textViewSubjectTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDetails, cardViewDelete,cardViewStream,cardViewCourse,cardViewCourseYear,cardViewCourseSem,
            cardViewCourseUnit,cardViewSubject;
    private LinearLayout linearLayoutMain, linearLayoutDetails, linearLayoutMainStream,
            linearLayoutMainCourse,linearLayoutMainCourseYear,linearLayoutMainCourseSem,
            linearLayoutMainCourseUnit, linearLayoutMainSubject,linearLayoutMainHasCourseUnit,
            linearLayoutMainHasCourseSem;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete,checkBoxHasCourseSem,checkBoxHasCourseUnit;
    private RelativeLayout relativeLayoutImageMainStream,
            relativeLayoutOuterCircleImageViewStream, relativeLayoutInnerTextViewStream,
            relativeLayoutImageMainCourse,relativeLayoutOuterCircleImageViewCourse,
            relativeLayoutInnerTextViewCourse, relativeLayoutImageMainCourseYear,relativeLayoutOuterCircleImageViewCourseYear,
            relativeLayoutInnerTextViewCourseYear,relativeLayoutImageMainCourseSem,relativeLayoutOuterCircleImageViewCourseSem,
            relativeLayoutInnerTextViewCourseSem,relativeLayoutImageMainCourseUnit,relativeLayoutOuterCircleImageViewCourseUnit,
            relativeLayoutInnerTextViewCourseUnit,relativeLayoutImageMainSubject,
            relativeLayoutOuterCircleImageViewSubject, relativeLayoutInnerTextViewSubject;
    private CircleImageView circleImageViewImagePicStream, circleImageViewImagePicCourse,
            circleImageViewImagePicCourseYear, circleImageViewImagePicCourseSem,
            circleImageViewImagePicCourseUnit,circleImageViewPicSubject;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutSalaryPerLecture, textInputLayoutSubjectExperience;
    private EditText editTextSubjectExperience;
    private EditText editTextSalaryPerLecture;
    private int isDeleted = 0;
    private String courseImageLink = "", courseSemTitle = "", courseAbb = "",courseUnitImageLink = "", courseUnitAbb = "",
            courseYearImageLink = "", courseYearAbb = "", courseTitle = "", courseSemAbb = "";
    private double salaryPerLecture = 0.0;
    private int subjectExperience = 0;
    private AlertDialog mAlertDialog;
    private boolean changesMade = false, canEdit = false,
            subjectSelected = false,streamSelected = false, courseSelected = false, courseYearSelected = false,
            courseSemSelected = false,courseUnitSelected = false;
    private static final int REQUEST_SELECT_STREAM = 333;
    private static final int REQUEST_SELECT_COURSE = 444;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;
    private static final int REQUEST_SELECT_COURSE_SEM = 666;
    private static final int REQUEST_SELECT_COURSE_UNIT = 777;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private String type = "create",activityTitle,subjectImageLink = "",subjectTitle = "",
            streamImageLink = "",streamTitle = "",subjectAbb = "",
            streamAbb = "",courseYearTitle = "",courseSemImageLink = "",courseUnitTitle = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectSubject,buttonSelectStream,buttonSelectCourse,buttonSelectCourseYear,
            buttonSelectCourseSem, buttonSelectCourseUnit;
    int guestTeacherSubjectId = 0,subjectId = 0,subjectHasImage = 0,courseId = 0,courseHasImage = 0,
            streamId = 0,streamHasImage = 0, courseYearId = 0,courseYearHasImage = 0,
            courseSemHasImage = 0,courseUnitId = 0,courseUnitHasImage = 0,hasCourseSem = 0,hasCourseUnit = 0;
    int  courseSemId = 0;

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
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_application_subject);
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

        textInputLayoutSalaryPerLecture = findViewById(R.id.text_input_layout_salary_per_lecture);
        editTextSalaryPerLecture = findViewById(R.id.edit_text_salary_per_lecture);

        textInputLayoutSubjectExperience = findViewById(R.id.text_input_layout_subject_experience_in_years);
        editTextSubjectExperience = findViewById(R.id.edit_text_subject_experience_in_years);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewStream = findViewById(R.id.card_view_stream);
        textViewStreamTag = findViewById(R.id.text_view_stream_tag);
        linearLayoutMainStream = findViewById(R.id.linear_layout_main_stream);
        relativeLayoutImageMainStream = findViewById(R.id.relative_layout_image_main_stream);
        relativeLayoutOuterCircleImageViewStream = findViewById(R.id.relative_layout_outer_circle_image_view_stream);
        circleImageViewImagePicStream = findViewById(R.id.circle_image_view_pic_stream);
        relativeLayoutInnerTextViewStream = findViewById(R.id.relative_layout_inner_text_view_stream);
        textViewAbbStream = findViewById(R.id.text_view_abb_stream);
        textViewStreamTitle = findViewById(R.id.text_view_stream_title);
        buttonSelectStream = findViewById(R.id.button_select_stream);

        cardViewCourse = findViewById(R.id.card_view_course);
        textViewCourseTag = findViewById(R.id.text_view_course_tag);
        linearLayoutMainCourse = findViewById(R.id.linear_layout_main_course);
        relativeLayoutImageMainCourse = findViewById(R.id.relative_layout_image_main_course);
        relativeLayoutOuterCircleImageViewCourse = findViewById(R.id.relative_layout_outer_circle_image_view_course);
        circleImageViewImagePicCourse = findViewById(R.id.circle_image_view_pic_course);
        relativeLayoutInnerTextViewCourse = findViewById(R.id.relative_layout_inner_text_view_course);
        textViewAbbCourse = findViewById(R.id.text_view_abb_course);
        textViewCourseTitle = findViewById(R.id.text_view_course_title);
        buttonSelectCourse = findViewById(R.id.button_select_course);

        cardViewCourseYear = findViewById(R.id.card_view_course_year);
        textViewCourseYearTag = findViewById(R.id.text_view_course_year_tag);
        linearLayoutMainCourseYear = findViewById(R.id.linear_layout_main_course_year);
        relativeLayoutImageMainCourseYear = findViewById(R.id.relative_layout_image_main_course_year);
        relativeLayoutOuterCircleImageViewCourseYear = findViewById(R.id.relative_layout_outer_circle_image_view_course_year);
        circleImageViewImagePicCourseYear = findViewById(R.id.circle_image_view_pic_course_year);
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
        circleImageViewImagePicCourseSem = findViewById(R.id.circle_image_view_pic_course_sem);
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
        circleImageViewImagePicCourseUnit = findViewById(R.id.circle_image_view_pic_course_unit);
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

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutSalaryPerLecture.setCounterEnabled(true);
        textInputLayoutSalaryPerLecture.setErrorEnabled(true);
        textInputLayoutSalaryPerLecture.setCounterMaxLength(5);
        textInputLayoutSalaryPerLecture.setTypeface(mTypefaceHeading);

        editTextSalaryPerLecture.setTypeface(mTypefaceSubHeading);
        editTextSalaryPerLecture.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSalaryPerLecture.setHint("");
            editTextSalaryPerLecture.setHint("Salary per lecture in ₹");
            editTextSalaryPerLecture.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSalaryPerLecture.setHint("");
            textInputLayoutSalaryPerLecture.setHint("Salary per lecture in ₹");
        }

        textInputLayoutSubjectExperience.setCounterEnabled(true);
        textInputLayoutSubjectExperience.setCounterMaxLength(2);
        textInputLayoutSubjectExperience.setTypeface(mTypefaceHeading);

        editTextSubjectExperience.setTypeface(mTypefaceSubHeading);
        editTextSubjectExperience.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSubjectExperience.setHint("");
            editTextSubjectExperience.setHint("Subject experience in years");
            editTextSubjectExperience.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSubjectExperience.setHint("");
            textInputLayoutSubjectExperience.setHint("Subject experience in years");
        }

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseYear.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseSem.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseUnit.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
        }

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

        buttonSelectStream.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select stream");
                intent.putExtra("select","stream");
                intent.putExtra("type","all");
                intent.putExtra("id",0);
                startActivityForResult(intent, REQUEST_SELECT_STREAM);
            }
        });

        buttonSelectCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(streamSelected){
                    if(streamId != 0){
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select course");
                        intent.putExtra("select","course");
                        intent.putExtra("type","stream");
                        intent.putExtra("id",streamId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE);
                    }else{
                        setSnackbar("Select stream before selecting course","alert");
                    }
                }else{
                    setSnackbar("Select stream before selecting course","alert");
                }
            }
        });

        buttonSelectCourseYear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(courseSelected){
                    if(courseId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select course year");
                        intent.putExtra("select", "course_year");
                        intent.putExtra("type", "course");
                        intent.putExtra("id", courseId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE_YEAR);
                    }else{
                        setSnackbar("Select course before selecting course year","alert");
                    }
                }else{
                    setSnackbar("Select course before selecting course year","alert");
                }
            }
        });

        buttonSelectCourseSem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(courseYearSelected){
                    if(courseYearId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select course sem");
                        intent.putExtra("select", "course_sem");
                        intent.putExtra("type", "course_year");
                        intent.putExtra("id", courseYearId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE_SEM);
                    }else{
                        setSnackbar("Select course year before selecting course sem","alert");
                    }
                }else{
                    setSnackbar("Select course year before selecting course sem","alert");
                }
            }
        });

        buttonSelectCourseUnit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(courseSemSelected){
                    if(courseSemId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select course unit");
                        intent.putExtra("select", "course_unit");
                        intent.putExtra("type", "course_sem");
                        intent.putExtra("id", courseSemId);
                        startActivityForResult(intent, REQUEST_SELECT_COURSE_UNIT);
                    }else{
                        setSnackbar("Select course sem before selecting course unit","alert");
                    }
                }else{
                    setSnackbar("Select course sem before selecting course unit","alert");
                }
            }
        });

        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(streamSelected) {
                    if(streamId != 0) {
                        if(courseSelected){
                            if(courseId != 0) {
                                if(courseYearSelected){
                                    if(courseYearId != 0){
                                        if(hasCourseSem > 0){
                                            if(courseSemSelected) {
                                                if (courseSemId != 0) {
                                                    if(hasCourseUnit > 0){
                                                        if(courseUnitSelected){
                                                            if(courseUnitId != 0){
                                                                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                                                                intent.putExtra("activity_title","Select subject");
                                                                intent.putExtra("select", "subject");
                                                                intent.putExtra("type", "course_unit");
                                                                intent.putExtra("id", courseUnitId);
                                                                startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                                                            }else{
                                                                setSnackbar("Select course unit before selecting subject","alert");
                                                            }
                                                        }else{
                                                            setSnackbar("Select course unit before selecting subject","alert");
                                                        }
                                                    }else{
                                                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                                                        intent.putExtra("activity_title","Select subject");
                                                        intent.putExtra("select", "subject");
                                                        intent.putExtra("type", "course_sem");
                                                        intent.putExtra("id", courseSemId);
                                                        startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                                                    }
                                                }else{
                                                    setSnackbar("Select course sem before selecting subject","alert");
                                                }
                                            }else{
                                                setSnackbar("Select course sem before selecting subject","alert");
                                            }
                                        }else{
                                            Intent intent = new Intent(v.getContext(), SelectActivity.class);
                                            intent.putExtra("activity_title","Select subject");
                                            intent.putExtra("select", "subject");
                                            intent.putExtra("type", "course_year");
                                            intent.putExtra("id", courseYearId);
                                            startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                                        }
                                    }else{
                                        setSnackbar("Select course year before selecting subject","alert");
                                    }
                                }else{
                                    setSnackbar("Select course year before selecting subject","alert");
                                }
                            }else{
                                setSnackbar("Select course before selecting subject","alert");
                            }
                        }else{
                            setSnackbar("Select course before selecting subject","alert");
                        }
                    }else{
                        setSnackbar("Select stream before selecting subject","alert");
                    }
                }else{
                    setSnackbar("Select stream before selecting subject","alert");
                }
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(editTextSalaryPerLecture.getText().length() > 5){
                        setSnackbar("Salary per lecture has to be less than 5 digits", "alert");
                    }else if (editTextSalaryPerLecture.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Salary per lecture cannot be blank ", "alert");
                    }else if (editTextSubjectExperience.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Subject teaching experience cannot be blank ", "alert");
                    }else if(editTextSubjectExperience.getText().length() > 5){
                            setSnackbar("Subject teaching experience has to be less than 3 digits", "alert");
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
                        setSnackbar("Please select a subject ", "alert");
                    }else if(!subjectSelected){
                        setSnackbar("Please select a subject ", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditApplicationSubject.this);
                            if(checkBoxDelete.isChecked()){
                                progressDialog.setMessage("Deleting ....");
                                progressDialog.setTitle("Deleting subject from your profile");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();


                                isDeleted = 1;
                                final Context context = view.getContext();
                                String url = URL_API + VACANCY_REMOVE_SUBJECT_GUEST_TEACHER;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response VACANCY_REMOVE_SUBJECT_GUEST_TEACHER " + response);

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
                                                        setSnackbar("Subject has been deleted from your profile","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar(errorMessage,"alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to delete subject from your profile. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to delete subject from your profile. Please try again","alert");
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

                                            params.put("guest_teacher_subject_id", String.valueOf(guestTeacherSubjectId));
                                            Log.d(TAG, "guest_teacher_subject_id " + String.valueOf(guestTeacherSubjectId));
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
                                            Log.d(TAG, "Response VACANCY_REMOVE_SUBJECT_GUEST_TEACHER " + response);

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
                                                        setSnackbar("Subject has been deleted from your profile","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar(errorMessage,"alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to delete subject from your profile. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to delete subject from your profile. Please try again","alert");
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

                                            params.put("guest_teacher_subject_id", String.valueOf(guestTeacherSubjectId));
                                            Log.d(TAG, "guest_teacher_subject_id " + String.valueOf(guestTeacherSubjectId));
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
                                progressDialog.setMessage("Uploading ....");
                                if(type.equalsIgnoreCase("create")){
                                    progressDialog.setTitle("Adding subject to your profile");
                                }else{
                                    progressDialog.setTitle("Updating subject in your profile");
                                }
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                isDeleted = 0;
                                salaryPerLecture = Double.parseDouble(editTextSalaryPerLecture.getText().toString());
                                subjectExperience = Integer.parseInt(editTextSubjectExperience.getText().toString());
                                final Context context = view.getContext();
                                String url = URL_API + VACANCY_ADD_SUBJECT_GUEST_TEACHER;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response VACANCY_ADD_SUBJECT_GUEST_TEACHER " + response);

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
                                                        setSnackbar("Subject has been added to your profile","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar(errorMessage,"alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to add subject to your profile. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to add subject yo your profile. Please try again","alert");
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
                                            params.put("salary_per_lecture", String.valueOf(salaryPerLecture));
                                            params.put("exp", String.valueOf(subjectExperience));
                                            params.put("subject_id", String.valueOf(subjectId));
                                            params.put("guest_teacher_subject_id", String.valueOf(guestTeacherSubjectId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "salary_per_lecture " + String.valueOf(salaryPerLecture));
                                            Log.d(TAG, "exp " + String.valueOf(subjectExperience));
                                            Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                            Log.d(TAG, "guest_teacher_subject_id " + String.valueOf(guestTeacherSubjectId));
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
                                            Log.d(TAG, "Response VACANCY_ADD_SUBJECT_GUEST_TEACHER " + response);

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
                                                        setSnackbar("Subject has been added to your profile","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar(errorMessage,"alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to add subject to your profile. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to add subject yo your profile. Please try again","alert");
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
                                            params.put("salary_per_lecture", String.valueOf(salaryPerLecture));
                                            params.put("exp", String.valueOf(subjectExperience));
                                            params.put("subject_id", String.valueOf(subjectId));
                                            params.put("guest_teacher_subject_id", String.valueOf(guestTeacherSubjectId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "salary_per_lecture " + String.valueOf(salaryPerLecture));
                                            Log.d(TAG, "exp " + String.valueOf(subjectExperience));
                                            Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                            Log.d(TAG, "guest_teacher_subject_id " + String.valueOf(guestTeacherSubjectId));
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

        setViews(this);

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Add a subject to your profile";
        }else{
            /*Get individual subject*/
            guestTeacherSubjectId = getIntent().getIntExtra("guest_teacher_subject_id",0);
            subjectTitle = getIntent().getStringExtra("activity_title");
            Log.d(TAG, "getIntExtra guestTeacherSubjectId " + String.valueOf(guestTeacherSubjectId));
            activityTitle = "Edit - "+subjectTitle;
            if(guestTeacherSubjectId > 0){
                progressDialog = new ProgressDialog(CreateEditApplicationSubject.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching teacher subject details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + VACANCY_GET_INDIVIDUAL_GUEST_TEACHER_SUBJECT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response VACANCY_GET_INDIVIDUAL_GUEST_TEACHER_SUBJECT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guest teacher subject details. Please try again","info");
                            progressDialog.dismiss();
                            error.printStackTrace();
                            finish();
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

                            params.put("guest_teacher_subject_id", String.valueOf(guestTeacherSubjectId));
                            Log.d(TAG, "guest_teacher_subject_id " + String.valueOf(guestTeacherSubjectId));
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
                }else{
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response VACANCY_GET_INDIVIDUAL_GUEST_TEACHER_SUBJECT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guest teacher subject details. Please try again","info");
                            progressDialog.dismiss();
                            error.printStackTrace();
                            finish();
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

                            params.put("guest_teacher_subject_id", String.valueOf(guestTeacherSubjectId));
                            Log.d(TAG, "guest_teacher_subject_id " + String.valueOf(guestTeacherSubjectId));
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

                Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                    Log.d(TAG, "keyboard is open");
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if(type.equalsIgnoreCase("create")){
                        /*Do nothing*/
                    }else{
                        fabEdit.setVisibility(View.VISIBLE);
                    }
                    Log.d(TAG, "keyboard is closed");
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualGuestTeacherSubjectModel individualGuestTeacherSubjectModel;

        if (!response.isEmpty()) {
            IndividualGuestTeacherSubjectObjectModel individualGuestTeacherSubjectObjectModel = mGson.fromJson(response, IndividualGuestTeacherSubjectObjectModel.class);
            error = individualGuestTeacherSubjectObjectModel.isError();
            if(error){
                setSnackbar("Unable to get guest teacher subject details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualGuestTeacherSubjectModel = individualGuestTeacherSubjectObjectModel.getIndividualGuestTeacherSubjectModel();
                if(individualGuestTeacherSubjectModel != null){
                    /*Set model variables and call setView*/
                    guestTeacherSubjectId = individualGuestTeacherSubjectModel.getGuestTeacherSubjectId();
                    salaryPerLecture = individualGuestTeacherSubjectModel.getSalaryPerLecture();
                    subjectExperience = individualGuestTeacherSubjectModel.getSubjectExperience();
                    isDeleted = individualGuestTeacherSubjectModel.getIsDeleted();

                    streamId = individualGuestTeacherSubjectModel.getStreamId();
                    streamTitle = individualGuestTeacherSubjectModel.getStreamTitle();
                    streamAbb = individualGuestTeacherSubjectModel.getStreamAbb();
                    streamHasImage = individualGuestTeacherSubjectModel.getStreamHasImage();
                    streamImageLink = individualGuestTeacherSubjectModel.getStreamImageLink();

                    courseId = individualGuestTeacherSubjectModel.getCourseId();
                    courseTitle = individualGuestTeacherSubjectModel.getCourseTitle();
                    courseAbb = individualGuestTeacherSubjectModel.getCourseAbb();
                    courseHasImage = individualGuestTeacherSubjectModel.getCourseHasImage();
                    courseImageLink = individualGuestTeacherSubjectModel.getCourseImageLink();

                    courseYearId = individualGuestTeacherSubjectModel.getCourseYearId();
                    courseYearTitle = individualGuestTeacherSubjectModel.getCourseYearTitle();
                    courseYearAbb = individualGuestTeacherSubjectModel.getCourseYearAbb();
                    courseYearHasImage = individualGuestTeacherSubjectModel.getCourseYearHasImage();
                    courseYearImageLink = individualGuestTeacherSubjectModel.getCourseYearImageLink();

                    hasCourseSem = individualGuestTeacherSubjectModel.getHasCourseSem();
                    courseSemId = individualGuestTeacherSubjectModel.getCourseSemId();
                    courseSemTitle = individualGuestTeacherSubjectModel.getCourseSemTitle();
                    courseSemAbb = individualGuestTeacherSubjectModel.getCourseSemAbb();
                    courseSemHasImage = individualGuestTeacherSubjectModel.getCourseSemHasImage();
                    courseSemImageLink = individualGuestTeacherSubjectModel.getCourseSemImageLink();

                    hasCourseUnit = individualGuestTeacherSubjectModel.getHasCourseUnit();
                    courseUnitId = individualGuestTeacherSubjectModel.getCourseUnitId();
                    courseUnitTitle = individualGuestTeacherSubjectModel.getCourseUnitTitle();
                    courseUnitAbb = individualGuestTeacherSubjectModel.getCourseUnitAbb();
                    courseUnitHasImage = individualGuestTeacherSubjectModel.getCourseUnitHasImage();
                    courseUnitImageLink = individualGuestTeacherSubjectModel.getCourseUnitImageLink();

                    subjectId = individualGuestTeacherSubjectModel.getSubjectId();
                    subjectTitle = individualGuestTeacherSubjectModel.getSubjectTitle();
                    subjectAbb = individualGuestTeacherSubjectModel.getSubjectAbb();
                    subjectHasImage = individualGuestTeacherSubjectModel.getSubjectHasImage();
                    subjectImageLink = individualGuestTeacherSubjectModel.getSubjectImageLink();

                    if(streamId != 0){
                        streamSelected = true;
                    }else{
                        streamSelected = false;
                    }

                    if(courseId != 0){
                        courseSelected = true;
                    }else{
                        courseSelected = false;
                    }

                    if(courseYearId != 0){
                        courseYearSelected = true;
                    }else{
                        courseYearSelected = false;
                    }

                    if(courseSemId != 0){
                        courseSemSelected = true;
                    }else{
                        courseSemSelected = false;
                    }

                    if(courseUnitId != 0){
                        courseUnitSelected = true;
                    }else{
                        courseUnitSelected = false;
                    }

                    if(subjectId != 0){
                        subjectSelected = true;
                    }else{
                        subjectSelected = false;
                    }

                    editTextSalaryPerLecture.setText(String.valueOf(salaryPerLecture));

                    editTextSubjectExperience.setText(String.valueOf(subjectExperience));

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get guest teacher subject details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get guest teacher subject details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxDelete.setEnabled(true);
            textInputLayoutSalaryPerLecture.setEnabled(true);
            textInputLayoutSubjectExperience.setEnabled(true);

            checkBoxHasCourseSem.setEnabled(true);
            checkBoxHasCourseUnit.setEnabled(true);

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

            editTextSalaryPerLecture.setEnabled(true);
            editTextSubjectExperience.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxDelete.setEnabled(false);
            textInputLayoutSalaryPerLecture.setEnabled(false);
            textInputLayoutSubjectExperience.setEnabled(false);

            checkBoxHasCourseSem.setEnabled(false);
            checkBoxHasCourseUnit.setEnabled(false);

            AnimationHelper.collapse(buttonSelectStream);
            buttonSelectStream.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourse);
            buttonSelectCourse.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseSem);
            buttonSelectCourseSem.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseUnit);
            buttonSelectCourseUnit.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSubject);
            buttonSelectSubject.setEnabled(false);

            editTextSalaryPerLecture.setEnabled(false);
            editTextSubjectExperience.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if(streamSelected){
            AnimationHelper.expand(linearLayoutMainStream);
        }else{
            AnimationHelper.collapse(linearLayoutMainStream);
        }

        if(courseSelected){
            AnimationHelper.expand(linearLayoutMainCourse);
        }else{
            AnimationHelper.collapse(linearLayoutMainCourse);
        }

        if(courseYearSelected){
            AnimationHelper.expand(linearLayoutMainCourseYear);
        }else{
            AnimationHelper.collapse(linearLayoutMainCourseYear);
        }

        if (courseSemSelected) {
            AnimationHelper.expand(linearLayoutMainCourseSem);
            checkBoxHasCourseSem.setChecked(true);
        } else {
            AnimationHelper.collapse(linearLayoutMainCourseSem);
            checkBoxHasCourseSem.setChecked(false);
        }

        if (courseUnitSelected) {
            AnimationHelper.expand(linearLayoutMainCourseUnit);
            checkBoxHasCourseUnit.setChecked(true);
        } else {
            AnimationHelper.collapse(linearLayoutMainCourseUnit);
            checkBoxHasCourseUnit.setChecked(false);
        }

        if(subjectSelected){
            AnimationHelper.expand(linearLayoutMainSubject);
        }else{
            AnimationHelper.collapse(linearLayoutMainSubject);
        }

        if(streamSelected){
            if(streamHasImage > 0){
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.VISIBLE);
                circleImageViewImagePicStream.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStream.setVisibility(GONE);
                textViewAbbStream.setVisibility(GONE);

                if (streamImageLink != null) {
                    if (streamImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(streamImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewImagePicStream);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(streamImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicStream);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicStream.getContext()).clear(
                            circleImageViewImagePicStream.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicStream.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicStream.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicStream.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewStream.setVisibility(GONE);
                circleImageViewImagePicStream.setVisibility(GONE);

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
        }

        if(courseSelected){
            if(courseHasImage > 0){
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourse.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourse.setVisibility(GONE);
                textViewAbbCourse.setVisibility(GONE);

                if (courseImageLink != null) {
                    if (courseImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourse);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourse);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourse.getContext()).clear(
                            circleImageViewImagePicCourse.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourse.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourse.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourse.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourse.setVisibility(GONE);
                circleImageViewImagePicCourse.setVisibility(GONE);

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
        }

        if(courseYearSelected){
            if(courseYearHasImage > 0){
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourseYear.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseYear.setVisibility(GONE);
                textViewAbbCourseYear.setVisibility(GONE);

                if (courseYearImageLink != null) {
                    if (courseYearImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseYear);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseYear);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourseYear.getContext()).clear(
                            circleImageViewImagePicCourseYear.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourseYear.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourseYear.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourseYear.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(GONE);
                circleImageViewImagePicCourseYear.setVisibility(GONE);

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
        }

        if(courseSemSelected){
            if(courseSemHasImage > 0){
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourseSem.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseSem.setVisibility(GONE);
                textViewAbbCourseSem.setVisibility(GONE);

                if (courseSemImageLink != null) {
                    if (courseSemImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseSem);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseSem);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourseSem.getContext()).clear(
                            circleImageViewImagePicCourseSem.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourseSem.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourseSem.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourseSem.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(GONE);
                circleImageViewImagePicCourseSem.setVisibility(GONE);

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
        }

        if(courseUnitSelected){
            if(courseUnitHasImage > 0){
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(View.VISIBLE);
                circleImageViewImagePicCourseUnit.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseUnit.setVisibility(GONE);
                textViewAbbCourseUnit.setVisibility(GONE);

                if (courseUnitImageLink != null) {
                    if (courseUnitImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseUnit);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewImagePicCourseUnit);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewImagePicCourseUnit.getContext()).clear(
                            circleImageViewImagePicCourseUnit.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewImagePicCourseUnit.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewImagePicCourseUnit.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewImagePicCourseUnit.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(GONE);
                circleImageViewImagePicCourseUnit.setVisibility(GONE);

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

        textViewStreamTag.setText("Stream - ");
        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCourseYearTag.setText("Course year - ");
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCourseSemTag.setText("Course sem - ");
        textViewCourseSemTag.setTypeface(mTypefaceSubHeading);
        textViewCourseSemTag.setTextColor(ContextCompat.getColor(textViewCourseSemTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCourseUnitTag.setText("Course unit - ");
        textViewCourseUnitTag.setTypeface(mTypefaceSubHeading);
        textViewCourseUnitTag.setTextColor(ContextCompat.getColor(textViewCourseUnitTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),ColorProvider.ColorSecondaryText()));

        if(!type.equalsIgnoreCase("create")){
            fabEdit.setVisibility(View.VISIBLE);
            cardViewDelete.setVisibility(View.VISIBLE);
            checkBoxDelete.setVisibility(View.VISIBLE);
            cardViewStream.setVisibility(View.VISIBLE);
            cardViewCourse.setVisibility(View.VISIBLE);
            cardViewCourseYear.setVisibility(View.VISIBLE);
            cardViewCourseSem.setVisibility(View.VISIBLE);
            cardViewCourseUnit.setVisibility(View.VISIBLE);
            cardViewSubject.setVisibility(View.VISIBLE);

            buttonSelectStream.setText("Change stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            buttonSelectCourse.setText("Change course");
            buttonSelectCourse.setTypeface(mTypefaceHeading);

            buttonSelectCourseYear.setText("Change course year");
            buttonSelectCourseYear.setTypeface(mTypefaceHeading);

            buttonSelectCourseSem.setText("Change course sem");
            buttonSelectCourseSem.setTypeface(mTypefaceHeading);

            buttonSelectCourseUnit.setText("Change course unit");
            buttonSelectCourseUnit.setTypeface(mTypefaceHeading);

            buttonSelectSubject.setText("Change subject");
            buttonSelectSubject.setTypeface(mTypefaceHeading);

            if(isDeleted > 0){
                checkBoxDelete.setChecked(true);
            }else{
                checkBoxDelete.setChecked(false);
            }

        }else{
            activityTitle = "Add a subject to your profile";
            textViewActivityTitle.setText(activityTitle);

            buttonSelectStream.setText("Select stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            buttonSelectCourse.setText("Select course");
            buttonSelectCourse.setTypeface(mTypefaceHeading);

            buttonSelectCourseYear.setText("Select course year");
            buttonSelectCourseYear.setTypeface(mTypefaceHeading);

            buttonSelectCourseSem.setText("Select course sem");
            buttonSelectCourseSem.setTypeface(mTypefaceHeading);

            buttonSelectCourseUnit.setText("Select course unit");
            buttonSelectCourseUnit.setTypeface(mTypefaceHeading);

            buttonSelectSubject.setText("Select subject");
            buttonSelectSubject.setTypeface(mTypefaceHeading);

            fabEdit.setVisibility(View.GONE);
            cardViewDelete.setVisibility(View.GONE);
            checkBoxDelete.setVisibility(View.GONE);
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
                            ActivityCompat.requestPermissions(CreateEditApplicationSubject.this,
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
