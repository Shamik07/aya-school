package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EMPLOYEE_SUBMIT_PERFORMANCE_REVIEW;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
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
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class CreateEditViewEmployeePerformanceReviewActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewEmployeePerformanceReviewActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;

    private ScrollView scrollView;
    private boolean changesMade = false, canEdit = false;
    private String activityTitle;
    private ProgressDialog progressDialog;
    int employeePerformanceReviewId = 0;

    private CardView cardViewEmployeeDetails;
    private RelativeLayout relativeLayoutImageMainEmployee;
    private CircleImageView circleImageViewEmployeePic;
    private RelativeLayout relativeLayoutInnerTextViewEmployeeAbb;
    private TextView textViewEmployeeAbb;
    private TextView textViewEmployeeName;
    private TextView textViewEmployeeJobTitle;
    private TextView textViewAttendanceSummary;


    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutTitle;
    private EditText editTextTitle;
    private TextInputLayout textInputLayoutDescription;
    private EditText editTextDescription;


    private CardView cardViewRatings;
    private LinearLayout linearLayoutRatingsRow;

    private LinearLayout linearLayoutMainAttendanceAndPunctuality;
    private TextView textViewRatingTagAttendanceAndPunctuality;
    private RatingBar ratingBarAttendanceAndPunctuality;
    private TextView textViewRatingValueAttendanceAndPunctuality;

    private LinearLayout linearLayoutMainCommunicationSkill;
    private TextView textViewRatingTagCommunicationSkill;
    private RatingBar ratingBarCommunicationSkill;
    private TextView textViewRatingValueCommunicationSkill;

    private LinearLayout linearLayoutMainAppearance;
    private TextView textViewRatingTagAppearance;
    private RatingBar ratingBarAppearance;
    private TextView textViewRatingValueAppearance;

    private LinearLayout linearLayoutMainProductivity;
    private TextView textViewRatingTagProductivity;
    private RatingBar ratingBarProductivity;
    private TextView textViewRatingValueProductivity;

    private LinearLayout linearLayoutMainWorkQuantity;
    private TextView textViewRatingTagWorkQuantity;
    private RatingBar ratingBarWorkQuantity;
    private TextView textViewRatingValueWorkQuantity;

    private LinearLayout linearLayoutMainWorkQuality;
    private TextView textViewRatingTagWorkQuality;
    private RatingBar ratingBarWorkQuality;
    private TextView textViewRatingValueWorkQuality;

    private LinearLayout linearLayoutMainWorkConsistency;
    private TextView textViewRatingTagWorkConsistency;
    private RatingBar ratingBarWorkConsistency;
    private TextView textViewRatingValueWorkConsistency;

    private LinearLayout linearLayoutMainKnowledgeOfJob;
    private TextView textViewRatingTagKnowledgeOfJob;
    private RatingBar ratingBarKnowledgeOfJob;
    private TextView textViewRatingValueKnowledgeOfJob;

    private LinearLayout linearLayoutMainAttitude;
    private TextView textViewRatingTagAttitude;
    private RatingBar ratingBarAttitude;
    private TextView textViewRatingValueAttitude;

    private LinearLayout linearLayoutMainJudgement;
    private TextView textViewRatingTagJudgement;
    private RatingBar ratingBarJudgement;
    private TextView textViewRatingValueJudgement;

    private FloatingActionButton fabSend, fabEdit;

    String userName,userImageLink,userAbb,userSubAccountType,userSupervisorName,userSupervisorImageLink,
            userSupervisorAbb,userSupervisorSubAccountType,jobTitle,employeeMonthlyReviewTitle,
            reviewTitle,reviewDescription,reviewDate,reviewDateTag;
    int userHasImage,userSupervisorHasImage,isSubmitted,attendanceAndPunctuality,communicationSkill,
            appearance,productivity,workQuantity,workQuality,workConsistency,knowledgeOfJob,
            attitude,judgement,attendanceTotal,attendancePresent,showScores;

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

        setContentView(R.layout.activity_create_edit_view_employee_performance_review);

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


        cardViewEmployeeDetails = findViewById(R.id.card_view_employee_details);
        relativeLayoutImageMainEmployee = findViewById(R.id.relative_layout_image_main_employee);
        circleImageViewEmployeePic = findViewById(R.id.circle_image_view_employee_pic);
        relativeLayoutInnerTextViewEmployeeAbb = findViewById(R.id.relative_layout_inner_text_view_employee_abb);
        textViewEmployeeAbb = findViewById(R.id.text_view_employee_abb);
        textViewEmployeeName = findViewById(R.id.text_view_employee_name);
        textViewEmployeeJobTitle = findViewById(R.id.text_view_employee_job_title);
        textViewAttendanceSummary = findViewById(R.id.text_view_attendance_summary);


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);


        cardViewRatings = findViewById(R.id.card_view_ratings);
        linearLayoutRatingsRow = findViewById(R.id.linear_layout_ratings_row);

        linearLayoutMainAttendanceAndPunctuality = findViewById(R.id.linear_layout_main_attendance_and_punctuality);
        textViewRatingTagAttendanceAndPunctuality = findViewById(R.id.text_view_rating_tag_attendance_and_punctuality);
        ratingBarAttendanceAndPunctuality = findViewById(R.id.rating_bar_attendance_and_punctuality);
        textViewRatingValueAttendanceAndPunctuality = findViewById(R.id.text_view_rating_value_attendance_and_punctuality);

        linearLayoutMainCommunicationSkill = findViewById(R.id.linear_layout_main_communication_skill);
        textViewRatingTagCommunicationSkill = findViewById(R.id.text_view_rating_tag_communication_skill);
        ratingBarCommunicationSkill = findViewById(R.id.rating_bar_communication_skill);
        textViewRatingValueCommunicationSkill = findViewById(R.id.text_view_rating_value_communication_skill);

        linearLayoutMainAppearance = findViewById(R.id.linear_layout_main_appearance);
        textViewRatingTagAppearance = findViewById(R.id.text_view_rating_tag_appearance);
        ratingBarAppearance = findViewById(R.id.rating_bar_appearance);
        textViewRatingValueAppearance = findViewById(R.id.text_view_rating_value_appearance);

        linearLayoutMainProductivity = findViewById(R.id.linear_layout_main_productivity);
        textViewRatingTagProductivity = findViewById(R.id.text_view_rating_tag_productivity);
        ratingBarProductivity = findViewById(R.id.rating_bar_productivity);
        textViewRatingValueProductivity = findViewById(R.id.text_view_rating_value_productivity);

        linearLayoutMainWorkQuantity = findViewById(R.id.linear_layout_main_work_quantity);
        textViewRatingTagWorkQuantity = findViewById(R.id.text_view_rating_tag_work_quantity);
        ratingBarWorkQuantity = findViewById(R.id.rating_bar_work_quantity);
        textViewRatingValueWorkQuantity = findViewById(R.id.text_view_rating_value_work_quantity);

        linearLayoutMainWorkQuality = findViewById(R.id.linear_layout_main_work_quality);
        textViewRatingTagWorkQuality = findViewById(R.id.text_view_rating_tag_work_quality);
        ratingBarWorkQuality = findViewById(R.id.rating_bar_work_quality);
        textViewRatingValueWorkQuality = findViewById(R.id.text_view_rating_value_work_quality);

        linearLayoutMainWorkConsistency = findViewById(R.id.linear_layout_main_work_consistency);
        textViewRatingTagWorkConsistency = findViewById(R.id.text_view_rating_tag_work_consistency);
        ratingBarWorkConsistency = findViewById(R.id.rating_bar_work_consistency);
        textViewRatingValueWorkConsistency = findViewById(R.id.text_view_rating_value_work_consistency);

        linearLayoutMainKnowledgeOfJob = findViewById(R.id.linear_layout_main_knowledge_of_job);
        textViewRatingTagKnowledgeOfJob = findViewById(R.id.text_view_rating_tag_knowledge_of_job);
        ratingBarKnowledgeOfJob = findViewById(R.id.rating_bar_knowledge_of_job);
        textViewRatingValueKnowledgeOfJob = findViewById(R.id.text_view_rating_value_knowledge_of_job);

        linearLayoutMainAttitude = findViewById(R.id.linear_layout_main_attitude);
        textViewRatingTagAttitude = findViewById(R.id.text_view_rating_tag_attitude);
        ratingBarAttitude = findViewById(R.id.rating_bar_attitude);
        textViewRatingValueAttitude = findViewById(R.id.text_view_rating_value_attitude);

        linearLayoutMainJudgement = findViewById(R.id.linear_layout_main_judgement);
        textViewRatingTagJudgement = findViewById(R.id.text_view_rating_tag_judgement);
        ratingBarJudgement = findViewById(R.id.rating_bar_judgement);
        textViewRatingValueJudgement = findViewById(R.id.text_view_rating_value_judgement);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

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


        cardViewEmployeeDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewEmployeeAbb.setTypeface(AppConstants.mTypefaceHeading);
        textViewEmployeeAbb.setTextColor(ContextCompat.getColor(textViewEmployeeAbb.getContext(),
                R.color.ColorWhite));

        textViewEmployeeName.setTypeface(AppConstants.mTypefaceHeading);
        textViewEmployeeName.setTextColor(ContextCompat.getColor(textViewEmployeeName.getContext(),
                ColorProvider.ColorPrimary(userSubAccountType)));
        
        textViewEmployeeJobTitle.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewEmployeeJobTitle.setTextColor(ContextCompat.getColor(textViewEmployeeJobTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewAttendanceSummary.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewAttendanceSummary.setTextColor(ContextCompat.getColor(textViewAttendanceSummary.getContext(),
                ColorProvider.ColorPrimaryText()));
        
        
        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(500);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Text");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Text");
        }
        
        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Description");
        }


        cardViewRatings.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewRatingTagAttendanceAndPunctuality.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagAttendanceAndPunctuality.setTextColor(ContextCompat.getColor(textViewRatingTagAttendanceAndPunctuality.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarAttendanceAndPunctuality.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueAttendanceAndPunctuality.setText(Math.round(v));
            }
        });


        textViewRatingValueAttendanceAndPunctuality.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueAttendanceAndPunctuality.setTextColor(ContextCompat.getColor(textViewRatingValueAttendanceAndPunctuality.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagCommunicationSkill.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagCommunicationSkill.setTextColor(ContextCompat.getColor(textViewRatingTagCommunicationSkill.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarCommunicationSkill.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueCommunicationSkill.setText(Math.round(v));
            }
        });

        textViewRatingValueCommunicationSkill.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueCommunicationSkill.setTextColor(ContextCompat.getColor(textViewRatingValueCommunicationSkill.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagAppearance.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagAppearance.setTextColor(ContextCompat.getColor(textViewRatingTagAppearance.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarAppearance.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueAppearance.setText(Math.round(v));
            }
        });

        textViewRatingValueAppearance.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueAppearance.setTextColor(ContextCompat.getColor(textViewRatingValueAppearance.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagProductivity.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagProductivity.setTextColor(ContextCompat.getColor(textViewRatingTagProductivity.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarProductivity.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueProductivity.setText(Math.round(v));
            }
        });

        textViewRatingValueProductivity.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueProductivity.setTextColor(ContextCompat.getColor(textViewRatingValueProductivity.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagWorkQuantity.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagWorkQuantity.setTextColor(ContextCompat.getColor(textViewRatingTagWorkQuantity.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarWorkQuantity.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueWorkQuantity.setText(Math.round(v));
            }
        });

        textViewRatingValueWorkQuantity.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueWorkQuantity.setTextColor(ContextCompat.getColor(textViewRatingValueWorkQuantity.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagWorkConsistency.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagWorkConsistency.setTextColor(ContextCompat.getColor(textViewRatingTagWorkConsistency.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarWorkConsistency.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueWorkConsistency.setText(Math.round(v));
            }
        });

        textViewRatingValueWorkConsistency.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueWorkConsistency.setTextColor(ContextCompat.getColor(textViewRatingValueWorkConsistency.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagKnowledgeOfJob.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagKnowledgeOfJob.setTextColor(ContextCompat.getColor(textViewRatingTagKnowledgeOfJob.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarKnowledgeOfJob.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueKnowledgeOfJob.setText(Math.round(v));
            }
        });

        textViewRatingValueKnowledgeOfJob.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueKnowledgeOfJob.setTextColor(ContextCompat.getColor(textViewRatingValueKnowledgeOfJob.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagAttitude.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagAttitude.setTextColor(ContextCompat.getColor(textViewRatingTagAttitude.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarAttitude.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueAttitude.setText(Math.round(v));
            }
        });

        textViewRatingValueAttitude.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueAttitude.setTextColor(ContextCompat.getColor(textViewRatingValueAttitude.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        textViewRatingTagJudgement.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewRatingTagJudgement.setTextColor(ContextCompat.getColor(textViewRatingTagJudgement.getContext(),
                ColorProvider.ColorPrimaryText()));

        ratingBarJudgement.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                textViewRatingValueJudgement.setText(Math.round(v));
            }
        });

        textViewRatingValueJudgement.setTypeface(AppConstants.mTypefaceHeading);
        textViewRatingValueJudgement.setTextColor(ContextCompat.getColor(textViewRatingValueJudgement.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Review title cannot be blank", "alert");
                    } else if (editTextTitle.getText().toString().length() > 150) {
                        setSnackbar("Review title cannot be more than 150 characters", "alert");
                    } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Review description cannot be blank", "alert");
                    } else if (editTextDescription.getText().toString().length() > 500) {
                        setSnackbar("Review description cannot be more than 500 characters", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewEmployeePerformanceReviewActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            progressDialog.setTitle("Submitting review");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            reviewTitle = editTextTitle.getText().toString();
                            reviewDescription = editTextDescription.getText().toString();

                            attendanceAndPunctuality = ratingBarAttendanceAndPunctuality.getNumStars();
                            communicationSkill = ratingBarCommunicationSkill.getNumStars();
                            appearance = ratingBarAppearance.getNumStars();
                            productivity = ratingBarProductivity.getNumStars();
                            workQuantity = ratingBarWorkQuantity.getNumStars();
                            workQuality = ratingBarWorkQuality.getNumStars();
                            workConsistency = ratingBarWorkConsistency.getNumStars();
                            knowledgeOfJob = ratingBarKnowledgeOfJob.getNumStars();
                            attitude = ratingBarAttitude.getNumStars();
                            judgement = ratingBarJudgement.getNumStars();

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EMPLOYEE_SUBMIT_PERFORMANCE_REVIEW;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EMPLOYEE_SUBMIT_PERFORMANCE_REVIEW " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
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
                                                if(result){
                                                    setSnackbar("Review sent !", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to submit review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to submit review. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to submit review. Please try again", "alert");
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


                                        params.put("review_title", reviewTitle);
                                        params.put("review_description", reviewDescription);

                                        params.put("employee_performance_review_id", String.valueOf(employeePerformanceReviewId));

                                        params.put("attendance_and_punctuality", String.valueOf(attendanceAndPunctuality));
                                        params.put("communication_skill", String.valueOf(communicationSkill));
                                        params.put("appearance", String.valueOf(appearance));
                                        params.put("productivity", String.valueOf(productivity));
                                        params.put("work_quantity", String.valueOf(workQuantity));

                                        params.put("work_quality", String.valueOf(workQuality));
                                        params.put("work_consistency", String.valueOf(workConsistency));
                                        params.put("knowledge_of_job", String.valueOf(knowledgeOfJob));
                                        params.put("attitude", String.valueOf(attitude));
                                        params.put("judgement", String.valueOf(judgement));


                                        Log.d(TAG, "review_title " + reviewTitle);
                                        Log.d(TAG, "review_description " + reviewDescription);

                                        Log.d(TAG, "employee_performance_review_id " + String.valueOf(employeePerformanceReviewId));

                                        Log.d(TAG, "attendance_and_punctuality " + String.valueOf(attendanceAndPunctuality));
                                        Log.d(TAG, "communication_skill " + String.valueOf(communicationSkill));
                                        Log.d(TAG, "appearance " + String.valueOf(appearance));
                                        Log.d(TAG, "productivity " + String.valueOf(productivity));
                                        Log.d(TAG, "work_quantity " + String.valueOf(workQuantity));

                                        Log.d(TAG, "work_quality " + String.valueOf(workQuality));
                                        Log.d(TAG, "work_consistency " + String.valueOf(workConsistency));
                                        Log.d(TAG, "knowledge_of_job " + String.valueOf(knowledgeOfJob));
                                        Log.d(TAG, "attitude " + String.valueOf(attitude));
                                        Log.d(TAG, "judgement " + String.valueOf(judgement));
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
                                        Log.d(TAG, "Response EMPLOYEE_SUBMIT_PERFORMANCE_REVIEW " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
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
                                                if(result){
                                                    setSnackbar("Review sent !", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to submit review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to submit review. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to submit review. Please try again", "alert");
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


                                        params.put("review_title", reviewTitle);
                                        params.put("review_description", reviewDescription);

                                        params.put("employee_performance_review_id", String.valueOf(employeePerformanceReviewId));

                                        params.put("attendance_and_punctuality", String.valueOf(attendanceAndPunctuality));
                                        params.put("communication_skill", String.valueOf(communicationSkill));
                                        params.put("appearance", String.valueOf(appearance));
                                        params.put("productivity", String.valueOf(productivity));
                                        params.put("work_quantity", String.valueOf(workQuantity));

                                        params.put("work_quality", String.valueOf(workQuality));
                                        params.put("work_consistency", String.valueOf(workConsistency));
                                        params.put("knowledge_of_job", String.valueOf(knowledgeOfJob));
                                        params.put("attitude", String.valueOf(attitude));
                                        params.put("judgement", String.valueOf(judgement));


                                        Log.d(TAG, "review_title " + reviewTitle);
                                        Log.d(TAG, "review_description " + reviewDescription);

                                        Log.d(TAG, "employee_performance_review_id " + String.valueOf(employeePerformanceReviewId));

                                        Log.d(TAG, "attendance_and_punctuality " + String.valueOf(attendanceAndPunctuality));
                                        Log.d(TAG, "communication_skill " + String.valueOf(communicationSkill));
                                        Log.d(TAG, "appearance " + String.valueOf(appearance));
                                        Log.d(TAG, "productivity " + String.valueOf(productivity));
                                        Log.d(TAG, "work_quantity " + String.valueOf(workQuantity));

                                        Log.d(TAG, "work_quality " + String.valueOf(workQuality));
                                        Log.d(TAG, "work_consistency " + String.valueOf(workConsistency));
                                        Log.d(TAG, "knowledge_of_job " + String.valueOf(knowledgeOfJob));
                                        Log.d(TAG, "attitude " + String.valueOf(attitude));
                                        Log.d(TAG, "judgement " + String.valueOf(judgement));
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


        /*Manage intents here*/
        employeePerformanceReviewId = getIntent().getIntExtra("employeePerformanceReviewId", 0);
        userName = getIntent().getStringExtra("userName");
        userHasImage = getIntent().getIntExtra("userHasImage",0);
        userImageLink = getIntent().getStringExtra("userImageLink");
        userAbb = getIntent().getStringExtra("userAbb");

        userSubAccountType = getIntent().getStringExtra("userSubAccountType");
        userSupervisorName = getIntent().getStringExtra("userSupervisorName");
        userSupervisorHasImage = getIntent().getIntExtra("userSupervisorHasImage", 0);
        userSupervisorImageLink = getIntent().getStringExtra("userSupervisorImageLink");
        userSupervisorAbb = getIntent().getStringExtra("userSupervisorAbb");
        userSupervisorSubAccountType = getIntent().getStringExtra("userSupervisorSubAccountType");

        jobTitle = getIntent().getStringExtra("jobTitle");
        employeeMonthlyReviewTitle = getIntent().getStringExtra("employeeMonthlyReviewTitle");
        reviewTitle = getIntent().getStringExtra("reviewTitle");

        isSubmitted = getIntent().getIntExtra("isSubmitted", 0);
        attendanceAndPunctuality = getIntent().getIntExtra("attendanceAndPunctuality",0);
        communicationSkill = getIntent().getIntExtra("communicationSkill", 0);
        appearance = getIntent().getIntExtra("appearance", 0);
        productivity = getIntent().getIntExtra("productivity", 0);
        workQuantity = getIntent().getIntExtra("workQuantity", 0);
        workQuality = getIntent().getIntExtra("workQuality", 0);
        workConsistency = getIntent().getIntExtra("workConsistency", 0);
        knowledgeOfJob = getIntent().getIntExtra("knowledgeOfJob", 0);
        attitude = getIntent().getIntExtra("attitude", 0);
        judgement = getIntent().getIntExtra("judgement", 0);

        reviewDate = getIntent().getStringExtra("reviewDate");
        reviewDateTag = getIntent().getStringExtra("reviewDateTag");

        attendanceTotal = getIntent().getIntExtra("attendanceTotal",0);
        attendancePresent = getIntent().getIntExtra("attendancePresent", 0);
        showScores = getIntent().getIntExtra("showScores", 0);
        reviewDescription = getIntent().getStringExtra("reviewDescription");

        activityTitle = userName+"'s performance review for "+employeeMonthlyReviewTitle;
        setViews(this);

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
                } else {
                    // keyboard is closed
                    fabSend.show();
                    fabEdit.setVisibility(VISIBLE);
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    public void setViews(Context context) {
        if (isSubmitted == 0) {
            ratingBarAttendanceAndPunctuality.setEnabled(true);
            ratingBarCommunicationSkill.setEnabled(true);
            ratingBarAppearance.setEnabled(true);
            ratingBarProductivity.setEnabled(true);
            ratingBarWorkQuantity.setEnabled(true);

            ratingBarWorkQuality.setEnabled(true);
            ratingBarWorkConsistency.setEnabled(true);
            ratingBarKnowledgeOfJob.setEnabled(true);
            ratingBarAttitude.setEnabled(true);
            ratingBarJudgement.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            editTextTitle.setEnabled(true);

            textInputLayoutDescription.setEnabled(true);
            editTextDescription.setEnabled(true);
        } else {
            ratingBarAttendanceAndPunctuality.setEnabled(false);
            ratingBarCommunicationSkill.setEnabled(false);
            ratingBarAppearance.setEnabled(false);
            ratingBarProductivity.setEnabled(false);
            ratingBarWorkQuantity.setEnabled(false);

            ratingBarWorkQuality.setEnabled(false);
            ratingBarWorkConsistency.setEnabled(false);
            ratingBarKnowledgeOfJob.setEnabled(false);
            ratingBarAttitude.setEnabled(false);
            ratingBarJudgement.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            editTextTitle.setEnabled(false);

            textInputLayoutDescription.setEnabled(false);
            editTextDescription.setEnabled(false);
        }

        textViewActivityTitle.setText(activityTitle);

        if (!reviewTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(reviewTitle);
        }

        if (!reviewDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(reviewDescription);
        }

        textViewEmployeeName.setText(userName);
        textViewEmployeeName.setTextColor(ContextCompat.getColor(
                context,ColorProvider.ColorPrimary(userSubAccountType)));

        textViewEmployeeJobTitle.setText(jobTitle);

        double attendancePercentage = (double) (attendancePresent/attendanceTotal)*100;

        DecimalFormat decimalFormat = new DecimalFormat(".#");
        String result = decimalFormat.format(attendancePercentage);

        textViewAttendanceSummary.setText("Attended "+String.valueOf(attendancePresent)+" days out of a possible "+String.valueOf(attendanceTotal)
                +" days.\nAttendance is "+result+" %");
        
        /*Image Code*/
        if (userHasImage > 0) {
            circleImageViewEmployeePic.setVisibility(View.VISIBLE);

            textViewEmployeeAbb.setVisibility(View.GONE);
            relativeLayoutInnerTextViewEmployeeAbb.setVisibility(View.GONE);

            String imageLink = userImageLink;
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewEmployeePic);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewEmployeePic);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewEmployeePic.getContext()).clear(
                        circleImageViewEmployeePic.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewEmployeePic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewEmployeePic.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(userSubAccountType)));
            circleImageViewEmployeePic.setBorderWidth(CIRCLE_STROKE_LARGE);

        } else {
            circleImageViewEmployeePic.setVisibility(View.GONE);

            textViewEmployeeAbb.setVisibility(View.VISIBLE);
            relativeLayoutInnerTextViewEmployeeAbb.setVisibility(View.VISIBLE);

            textViewEmployeeAbb.setText(userAbb);
            textViewEmployeeAbb.setTypeface(AppConstants.mTypefaceHeading);

            relativeLayoutInnerTextViewEmployeeAbb.setBackground(ContextCompat.getDrawable(context, CircleProvider.ColorDark(userSubAccountType)));
            textViewEmployeeAbb.setBackground(ContextCompat.getDrawable(context, CircleProvider.ColorPrimary(userSubAccountType)));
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
