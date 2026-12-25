package in.thinktek.aayaa.ui.activity.createEditView.fees;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FEES_CREATE_UPDATE_FEE_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.FEES_GET_INDIVIDUAL_FEE_PLAN;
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
import com.google.firebase.appindexing.Action;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.appindexing.builders.Actions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.fee.IndividualFeePlanModel;
import in.thinktek.aayaa.model.individual.fee.IndividualFeePlanObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.list.FeeListOfStudentsActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewFeeCourseYearlyActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewFeeCourseYearlyActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,
            textViewCreatedByName,textViewCreatedByDate, textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabListOfStudents;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreatedBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private String type = "create", activityTitle = "",createdByName = "", createdByAbb = "",
            createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "";
    private ProgressDialog progressDialog;

    private boolean changesMade = false, canEdit = false;
    private int isDeleted = 0,createdByHasImage = 0, primeSchoolFeePlanId = 0;
    private Snackbar snackbar;

    private static final int REQUEST_SELECT_PRIME_SCHOOL_OFFERED_COURSE = 4445;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;

    CardView cardViewDetails;
    CheckBox checkBoxIsPublic;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;
    TextInputLayout textInputLayoutTotalPreTax;
    EditText editTextTotalPreTax;
    TextInputLayout textInputLayoutTaxTitle;
    EditText editTextTaxTitle;
    TextInputLayout textInputLayoutTaxRate;
    EditText editTextTaxRate;
    TextView textViewTaxCost;
    TextView textViewTotalPostTax;

    CardView cardViewHasInstallments;
    CheckBox checkBoxHasInstallments;
    LinearLayout linearLayoutInstallments;
    TextInputLayout textInputLayoutNumberOfDaysBetweenInstallments;
    EditText editTextNumberOfDaysBetweenInstallments;
    TextInputLayout textInputLayoutNumberOfInstallments;
    EditText editTextNumberOfInstallments;
    TextView textViewCostPerInstallments;

    CardView cardViewCourse;
    TextView textViewCourseTag;
    LinearLayout linearLayoutMainCourse;
    RelativeLayout relativeLayoutImageMainCourse;
    RelativeLayout relativeLayoutOuterCircleImageViewCourse;
    CircleImageView circleImageViewPicCourse;
    RelativeLayout relativeLayoutInnerTextViewCourse;
    TextView textViewAbbCourse;
    TextView textViewCourseTitle;
    Button buttonSelectCourse;

    CardView cardViewCourseYear;
    TextView textViewCourseYearTag;
    LinearLayout linearLayoutMainCourseYear;
    RelativeLayout relativeLayoutImageMainCourseYear;
    RelativeLayout relativeLayoutOuterCircleImageViewCourseYear;
    CircleImageView circleImageViewPicCourseYear;
    RelativeLayout relativeLayoutInnerTextViewCourseYear;
    TextView textViewAbbCourseYear;
    TextView textViewCourseYearTitle;
    Button buttonSelectCourseYear;

    CardView cardViewStats;
    TextView textViewTagTotalStudents;
    TextView textViewTotalStudents;
    TextView textViewTagTotalPaidStudents;
    TextView textViewTotalPaidStudents;
    TextView textViewTagTotalPendingStudents;
    TextView textViewTotalPendingStudents;
    TextView textViewTagTotalOverdueStudents;
    TextView textViewTotalOverdueStudents;

    private AlertDialog mAlertDialog;

    int isPublic = 0,numberOfInstallments = 0,hasInstallments = 0,
            courseId = 0,courseYearId = 0,courseHasImage = 0,
            courseYearHasImage = 0,isCreator = 0;
    String  title = "",description = "",courseName = "",numberOfDaysBetweenInstallments = "",
            taxTitle = "", courseAbb = "",courseImageLink = "",courseYearName = "",courseYearAbb = "",
            courseYearImageLink = "", numberOfCurrentStudentsInFeePlan = "",numberOfCurrentPaidStudentsInFeePlan = "",
            numberOfCurrentPendingStudentsInFeePlan = "",numberOfCurrentOverDueStudentsInFeePlan = "";
    double totalPreTax = 0.0,taxRate = 0.0,taxAmount = 0.0,totalPostTax = 0.0, costPerInstallment = 0.0;
    boolean  courseSelected = false,courseYearSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr":{
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr":{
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

        setContentView(R.layout.activity_create_edit_view_fee_course_yearly);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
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
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);
        textInputLayoutTotalPreTax = findViewById(R.id.text_input_layout_total_pre_tax);
        editTextTotalPreTax = findViewById(R.id.edit_text_total_pre_tax);
        textInputLayoutTaxTitle = findViewById(R.id.text_input_layout_tax_title);
        editTextTaxTitle = findViewById(R.id.edit_text_tax_title);
        textInputLayoutTaxRate = findViewById(R.id.text_input_layout_tax_rate);
        editTextTaxRate = findViewById(R.id.edit_text_tax_rate);
        textViewTaxCost = findViewById(R.id.text_view_tax_cost);
        textViewTotalPostTax = findViewById(R.id.text_view_total_post_tax);


        cardViewHasInstallments = findViewById(R.id.card_view_installments);
        checkBoxHasInstallments = findViewById(R.id.check_box_has_installments);
        linearLayoutInstallments = findViewById(R.id.linear_layout_installments);
        textInputLayoutNumberOfDaysBetweenInstallments = findViewById(R.id.text_input_layout_number_of_days_between_installments);
        editTextNumberOfDaysBetweenInstallments = findViewById(R.id.edit_text_number_of_days_between_installments);
        textInputLayoutNumberOfInstallments = findViewById(R.id.text_input_layout_number_of_installments);
        editTextNumberOfInstallments = findViewById(R.id.edit_text_number_of_installments);
        textViewCostPerInstallments = findViewById(R.id.text_view_cost_per_installment);


        cardViewCourse = findViewById(R.id.card_view_course);
        textViewCourseTag = findViewById(R.id.text_view_course_tag);
        linearLayoutMainCourse = findViewById(R.id.linear_layout_main_course);
        relativeLayoutImageMainCourse = findViewById(R.id.relative_layout_image_main_course);
        relativeLayoutOuterCircleImageViewCourse = findViewById(R.id.relative_layout_outer_circle_image_view_course);
        circleImageViewPicCourse = findViewById(R.id.circle_image_view_pic_course);
        relativeLayoutInnerTextViewCourse = findViewById(R.id.relative_layout_inner_text_view_course);
        textViewAbbCourse = findViewById(R.id.text_view_abb_course);
        textViewCourseTitle = findViewById(R.id.text_view_course_title);
        buttonSelectCourse = findViewById(R.id.button_select_course);


        cardViewCourseYear = findViewById(R.id.card_view_course_year);
        textViewCourseYearTag = findViewById(R.id.text_view_course_year_tag);
        linearLayoutMainCourseYear = findViewById(R.id.linear_layout_main_course_year);
        relativeLayoutImageMainCourseYear = findViewById(R.id.relative_layout_image_main_course_year);
        relativeLayoutOuterCircleImageViewCourseYear = findViewById(R.id.relative_layout_outer_circle_image_view_course_year);
        circleImageViewPicCourseYear = findViewById(R.id.circle_image_view_pic_course_year);
        relativeLayoutInnerTextViewCourseYear = findViewById(R.id.relative_layout_inner_text_view_course_year);
        textViewAbbCourseYear = findViewById(R.id.text_view_abb_course_year);
        textViewCourseYearTitle = findViewById(R.id.text_view_course_year_title);
        buttonSelectCourseYear = findViewById(R.id.button_select_course_year);


        cardViewStats = findViewById(R.id.card_view_stats);
        textViewTagTotalStudents = findViewById(R.id.text_view_tag_total_students);
        textViewTotalStudents = findViewById(R.id.text_view_total_students);
        textViewTagTotalPaidStudents = findViewById(R.id.text_view_tag_total_paid_students);
        textViewTotalPaidStudents = findViewById(R.id.text_view_total_paid_students);
        textViewTagTotalPendingStudents = findViewById(R.id.text_view_tag_total_pending_students);
        textViewTotalPendingStudents = findViewById(R.id.text_view_total_pending_students);
        textViewTagTotalOverdueStudents = findViewById(R.id.text_view_tag_total_overdue_students);
        textViewTotalOverdueStudents = findViewById(R.id.text_view_total_overdue_students);


        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreatedBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);

        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);

        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabListOfStudents = findViewById(R.id.fab_list_of_students);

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

        checkBoxIsPublic.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxIsPublic.setTypeface(mTypefaceHeading);
        checkBoxIsPublic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isPublic = 1;
                } else {
                    isPublic = 0;
                }
                setViews(checkBoxIsPublic.getContext());
            }
        });

        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Fee title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Fee title");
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
            editTextDescription.setHint("Fee description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Fee description");
        }

        textInputLayoutTotalPreTax.setCounterEnabled(true);
        textInputLayoutTotalPreTax.setErrorEnabled(true);
        textInputLayoutTotalPreTax.setCounterMaxLength(10);
        textInputLayoutTotalPreTax.setTypeface(mTypefaceHeading);

        editTextTotalPreTax.setTypeface(mTypefaceSubHeading);
        editTextTotalPreTax.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTotalPreTax.setHint("");
            editTextTotalPreTax.setHint("Total pre tax");
            editTextTotalPreTax.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTotalPreTax.setHint("");
            textInputLayoutTotalPreTax.setHint("Total pre tax");
        }

        textInputLayoutTaxTitle.setCounterEnabled(true);
        textInputLayoutTaxTitle.setErrorEnabled(true);
        textInputLayoutTaxTitle.setCounterMaxLength(150);
        textInputLayoutTaxTitle.setTypeface(mTypefaceHeading);

        editTextTaxTitle.setTypeface(mTypefaceSubHeading);
        editTextTaxTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTaxTitle.setHint("");
            editTextTaxTitle.setHint("Fee tax title");
            editTextTaxTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTaxTitle.setHint("");
            textInputLayoutTaxTitle.setHint("Fee tax title");
        }

        textInputLayoutTaxRate.setCounterEnabled(true);
        textInputLayoutTaxRate.setErrorEnabled(true);
        textInputLayoutTaxRate.setCounterMaxLength(10);
        textInputLayoutTaxRate.setTypeface(mTypefaceHeading);

        editTextTaxRate.setTypeface(mTypefaceSubHeading);
        editTextTaxRate.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTaxRate.setHint("");
            editTextTaxRate.setHint("Total tax rate");
            editTextTaxRate.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTaxRate.setHint("");
            textInputLayoutTaxRate.setHint("Total tax rate");
        }

        textViewTaxCost.setTypeface(mTypefaceHeading);
        textViewTaxCost.setTextColor(ContextCompat.getColor(textViewTaxCost.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewTotalPostTax.setTypeface(mTypefaceHeading);
        textViewTotalPostTax.setTextColor(ContextCompat.getColor(textViewTotalPostTax.getContext(),
                ColorProvider.ColorPrimaryText()));


        cardViewHasInstallments.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasInstallments.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasInstallments.setTypeface(mTypefaceHeading);
        checkBoxHasInstallments.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasInstallments = 1;
                    AnimationHelper.expand(linearLayoutInstallments);
                } else {
                    hasInstallments = 0;
                    AnimationHelper.collapse(linearLayoutInstallments);
                }
            }
        });

        textInputLayoutNumberOfDaysBetweenInstallments.setCounterEnabled(true);
        textInputLayoutNumberOfDaysBetweenInstallments.setErrorEnabled(true);
        textInputLayoutNumberOfDaysBetweenInstallments.setCounterMaxLength(3);
        textInputLayoutNumberOfDaysBetweenInstallments.setTypeface(mTypefaceHeading);

        editTextNumberOfDaysBetweenInstallments.setTypeface(mTypefaceSubHeading);
        editTextNumberOfDaysBetweenInstallments.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfDaysBetweenInstallments.setHint("");
            editTextNumberOfDaysBetweenInstallments.setHint("Number of days between installments");
            editTextNumberOfDaysBetweenInstallments.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfDaysBetweenInstallments.setHint("");
            textInputLayoutNumberOfDaysBetweenInstallments.setHint("Number of days between installments");
        }

        textInputLayoutNumberOfInstallments.setCounterEnabled(true);
        textInputLayoutNumberOfInstallments.setErrorEnabled(true);
        textInputLayoutNumberOfInstallments.setCounterMaxLength(2);
        textInputLayoutNumberOfInstallments.setTypeface(mTypefaceHeading);

        editTextNumberOfInstallments.setTypeface(mTypefaceSubHeading);
        editTextNumberOfInstallments.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfInstallments.setHint("");
            editTextNumberOfInstallments.setHint("Number of installments");
            editTextNumberOfInstallments.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfInstallments.setHint("");
            textInputLayoutNumberOfInstallments.setHint("Number of installments");
        }

        textViewCostPerInstallments.setTypeface(mTypefaceHeading);
        textViewCostPerInstallments.setTextColor(ContextCompat.getColor(textViewCostPerInstallments.getContext(),
                ColorProvider.ColorPrimaryText()));


        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseTitle.setTypeface(mTypefaceHeading);
        textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectCourse.setTypeface(mTypefaceHeading);
        buttonSelectCourse.setBackgroundColor(ContextCompat.getColor(buttonSelectCourse.getContext(), R.color.ColorButtonSelect));
        buttonSelectCourse.setTextColor(ContextCompat.getColor(buttonSelectCourse.getContext(), R.color.ColorWhite));
        buttonSelectCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select course");
                intent.putExtra("select","prime_school_offered_courses");
                intent.putExtra("type","");
                intent.putExtra("id",SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_PRIME_SCHOOL_OFFERED_COURSE);
            }
        });


        cardViewCourseYear.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseYearTitle.setTypeface(mTypefaceHeading);
        textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectCourseYear.setTypeface(mTypefaceHeading);
        buttonSelectCourseYear.setBackgroundColor(ContextCompat.getColor(buttonSelectCourseYear.getContext(), R.color.ColorButtonSelect));
        buttonSelectCourseYear.setTextColor(ContextCompat.getColor(buttonSelectCourseYear.getContext(), R.color.ColorWhite));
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


        cardViewStats.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewTagTotalStudents.setText("Total students - ");
        textViewTagTotalStudents.setTypeface(mTypefaceSubHeading);
        textViewTagTotalStudents.setTextColor(ContextCompat.getColor(textViewTagTotalStudents.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewTotalStudents.setTypeface(mTypefaceHeading);
        textViewTotalStudents.setTextColor(ContextCompat.getColor(textViewTotalStudents.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewTagTotalPaidStudents.setText("Total paid students - ");
        textViewTagTotalPaidStudents.setTypeface(mTypefaceSubHeading);
        textViewTagTotalPaidStudents.setTextColor(ContextCompat.getColor(textViewTagTotalPaidStudents.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewTotalPaidStudents.setTypeface(mTypefaceHeading);
        textViewTotalPaidStudents.setTextColor(ContextCompat.getColor(textViewTotalPaidStudents.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewTagTotalPendingStudents.setText("Total pending students - ");
        textViewTagTotalPendingStudents.setTypeface(mTypefaceSubHeading);
        textViewTagTotalPendingStudents.setTextColor(ContextCompat.getColor(textViewTagTotalPendingStudents.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewTotalPendingStudents.setTypeface(mTypefaceHeading);
        textViewTotalPendingStudents.setTextColor(ContextCompat.getColor(textViewTotalPendingStudents.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewTagTotalOverdueStudents.setText("Total overdue students - ");
        textViewTagTotalOverdueStudents.setTypeface(mTypefaceSubHeading);
        textViewTagTotalOverdueStudents.setTextColor(ContextCompat.getColor(textViewTagTotalOverdueStudents.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewTotalOverdueStudents.setTypeface(mTypefaceHeading);
        textViewTotalOverdueStudents.setTextColor(ContextCompat.getColor(textViewTotalOverdueStudents.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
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


        fabListOfStudents.setImageResource(R.drawable.ic_list_white_24dp);
        fabListOfStudents.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.StudentMaleColorPrimary)));
        fabListOfStudents.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!type.equalsIgnoreCase("create")){
                    Intent intent = new Intent(v.getContext(), FeeListOfStudentsActivity.class);
                    intent.putExtra("fee_title", title);
                    intent.putExtra("activity_title", "List of course fee plan students");
                    intent.putExtra("is_yearly_fee", 1);
                    intent.putExtra("prime_school_fee_plan_id", primeSchoolFeePlanId);
                    startActivity(intent);
                }
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Fee title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Fee title cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Fee description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Fee description cannot be blank", "alert");
                    } else if (checkBoxHasInstallments.isChecked() && editTextNumberOfDaysBetweenInstallments.getText().length() > 4) {
                        setSnackbar("Number of days between installments has to be less than 4 characters", "alert");
                    } else if (checkBoxHasInstallments.isChecked() && editTextNumberOfDaysBetweenInstallments.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Number of days between installments cannot be blank ", "alert");
                    } else if (checkBoxHasInstallments.isChecked() && editTextNumberOfInstallments.getText().length() > 4) {
                        setSnackbar("Number of installments has to be less than 4 characters", "alert");
                    } else if (checkBoxHasInstallments.isChecked() && editTextNumberOfInstallments.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Number of installments cannot be blank ", "alert");
                    } else if (editTextTaxTitle.getText().length() > 150) {
                        setSnackbar("Tax title cannot be more than 150 characters", "alert");
                    } else if (editTextTaxTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Tax title cannot be blank", "alert");
                    } else if (editTextTaxRate.getText().length() > 10) {
                        setSnackbar("Tax rate cannot be more than 10 characters", "alert");
                    } else if (editTextTaxRate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Tax rate cannot be blank", "alert");
                    } else if (editTextTotalPreTax.getText().length() > 10) {
                        setSnackbar("Total pre tax amount cannot be more than 10 characters", "alert");
                    } else if (editTextTotalPreTax.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Total pre tax amount cannot be blank", "alert");
                    } else if (!courseSelected || courseId == 0) {
                        setSnackbar("Please select a course", "alert");
                    } else if (!courseYearSelected || courseYearId == 0) {
                        setSnackbar("Please select a course year", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewFeeCourseYearlyActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new fee plan");
                            } else {
                                progressDialog.setTitle("Updating fee plan");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            title = editTextTitle.getText().toString();
                            description = editTextDescription.getText().toString();
                            taxTitle = editTextTaxTitle.getText().toString();

                            totalPreTax = Double.parseDouble(editTextTotalPreTax.getText().toString());
                            taxRate = Double.parseDouble(editTextTaxRate.getText().toString());
                            taxAmount = (totalPreTax*taxRate)/100;
                            totalPostTax = taxAmount + totalPreTax;

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxIsPublic.isChecked()) {
                                isPublic = 1;
                            } else {
                                isPublic = 0;
                            }

                            if (checkBoxHasInstallments.isChecked()) {
                                hasInstallments = 1;
                                numberOfInstallments = Integer.parseInt(editTextNumberOfInstallments.getText().toString());
                                numberOfDaysBetweenInstallments = editTextNumberOfDaysBetweenInstallments.getText().toString();
                            } else {
                                hasInstallments = 0;
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + FEES_CREATE_UPDATE_FEE_PLAN;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response FEES_CREATE_UPDATE_FEE_PLAN " + response);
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
                                                    setSnackbar("Fee has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create fee. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create fee. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create fee. Please try again", "alert");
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
                                        params.put("prime_school_fee_plan_id", String.valueOf(primeSchoolFeePlanId));
                                        params.put("course_id", String.valueOf(courseId));
                                        params.put("course_year_id", String.valueOf(courseYearId));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("plan_title", title);
                                        params.put("plan_description", description);
                                        params.put("has_installments", String.valueOf(hasInstallments));
                                        params.put("number_of_installments", String.valueOf(numberOfInstallments));
                                        params.put("number_of_days_between_installments", numberOfDaysBetweenInstallments);
                                        params.put("total_pre_tax_cost", String.valueOf(totalPreTax));
                                        params.put("tax_rate", String.valueOf(taxRate));
                                        params.put("tax_title", taxTitle);
                                        params.put("tax_cost", String.valueOf(taxAmount));
                                        params.put("total_post_tax", String.valueOf(totalPostTax));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"prime_school_fee_plan_id " + String.valueOf(primeSchoolFeePlanId));
                                        Log.d(TAG,"course_id " + String.valueOf(courseId));
                                        Log.d(TAG,"course_year_id " + String.valueOf(courseYearId));
                                        Log.d(TAG,"is_public " + String.valueOf(isPublic));
                                        Log.d(TAG,"plan_title " + title);
                                        Log.d(TAG,"plan_description " + description);
                                        Log.d(TAG,"has_installments " + String.valueOf(hasInstallments));
                                        Log.d(TAG,"number_of_installments " + String.valueOf(numberOfInstallments));
                                        Log.d(TAG,"number_of_days_between_installments " + numberOfDaysBetweenInstallments);
                                        Log.d(TAG,"total_pre_tax_cost " + String.valueOf(totalPreTax));
                                        Log.d(TAG,"tax_rate " + String.valueOf(taxRate));
                                        Log.d(TAG,"tax_title " + taxTitle);
                                        Log.d(TAG,"tax_cost " + String.valueOf(taxAmount));
                                        Log.d(TAG,"total_post_tax " + String.valueOf(totalPostTax));
                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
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
                                        Log.d(TAG, "Response FEES_CREATE_UPDATE_FEE_PLAN " + response);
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
                                                    setSnackbar("Fee has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create fee. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create fee. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create fee. Please try again", "alert");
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
                                        params.put("prime_school_fee_plan_id", String.valueOf(primeSchoolFeePlanId));
                                        params.put("course_id", String.valueOf(courseId));
                                        params.put("course_year_id", String.valueOf(courseYearId));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("plan_title", title);
                                        params.put("plan_description", description);
                                        params.put("has_installments", String.valueOf(hasInstallments));
                                        params.put("number_of_installments", String.valueOf(numberOfInstallments));
                                        params.put("number_of_days_between_installments", numberOfDaysBetweenInstallments);
                                        params.put("total_pre_tax_cost", String.valueOf(totalPreTax));
                                        params.put("tax_rate", String.valueOf(taxRate));
                                        params.put("tax_title", taxTitle);
                                        params.put("tax_cost", String.valueOf(taxAmount));
                                        params.put("total_post_tax", String.valueOf(totalPostTax));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"prime_school_fee_plan_id " + String.valueOf(primeSchoolFeePlanId));
                                        Log.d(TAG,"course_id " + String.valueOf(courseId));
                                        Log.d(TAG,"course_year_id " + String.valueOf(courseYearId));
                                        Log.d(TAG,"is_public " + String.valueOf(isPublic));
                                        Log.d(TAG,"plan_title " + title);
                                        Log.d(TAG,"plan_description " + description);
                                        Log.d(TAG,"has_installments " + String.valueOf(hasInstallments));
                                        Log.d(TAG,"number_of_installments " + String.valueOf(numberOfInstallments));
                                        Log.d(TAG,"number_of_days_between_installments " + numberOfDaysBetweenInstallments);
                                        Log.d(TAG,"total_pre_tax_cost " + String.valueOf(totalPreTax));
                                        Log.d(TAG,"tax_rate " + String.valueOf(taxRate));
                                        Log.d(TAG,"tax_title " + taxTitle);
                                        Log.d(TAG,"tax_cost " + String.valueOf(taxAmount));
                                        Log.d(TAG,"total_post_tax " + String.valueOf(totalPostTax));
                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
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

                totalPreTax = Double.parseDouble(editTextTotalPreTax.getText().toString());
                taxRate = Double.parseDouble(editTextTaxRate.getText().toString());
                taxAmount = (totalPreTax*taxRate)/100;
                totalPostTax = totalPreTax + taxAmount;
                setViews(view.getContext());
            }
        });

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a course yearly fee plan";
        } else {
            /*Get individual fee*/
            primeSchoolFeePlanId = getIntent().getIntExtra("prime_school_fee_plan_id", 0);
            title = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + title;
            if (primeSchoolFeePlanId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewFeeCourseYearlyActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching fee plan details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + FEES_GET_INDIVIDUAL_FEE_PLAN;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response FEES_GET_INDIVIDUAL_FEE_PLAN " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get fee plan details. Please try again", "info");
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

                            params.put("prime_school_fee_plan_id", String.valueOf(primeSchoolFeePlanId));
                            Log.d(TAG, "prime_school_fee_plan_id " + String.valueOf(primeSchoolFeePlanId));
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
                            Log.d(TAG, "Response FEES_GET_INDIVIDUAL_FEE_PLAN " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get fee plan details. Please try again", "info");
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

                            params.put("prime_school_fee_plan_id", String.valueOf(primeSchoolFeePlanId));
                            Log.d(TAG, "prime_school_fee_plan_id " + String.valueOf(primeSchoolFeePlanId));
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

        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                coordinatorLayout.getWindowVisibleDisplayFrame(r);
                int screenHeight = coordinatorLayout.getRootView().getHeight();

                // r.bottom is the position above soft keypad or device button.
                // if keypad is shown, the r.bottom is smaller than that before.
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.hide();
                    fabListOfStudents.hide();
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabListOfStudents.hide();
                        fabEdit.hide();
                    }else{
                        fabSend.show();
                        fabEdit.show();
                        fabListOfStudents.show();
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
        final String key = "jsonIndividualFeePlan" + USER_ID + USER_SUB_ACCOUNT_TYPE + FEES_GET_INDIVIDUAL_FEE_PLAN + String.valueOf(primeSchoolFeePlanId);

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualFeePlanModel individualFeePlanModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualFeePlanObjectModel individualFeePlanObjectModel = mGson.fromJson(response, IndividualFeePlanObjectModel.class);
            error = individualFeePlanObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get fee plan details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualFeePlanModel = individualFeePlanObjectModel.getIndividualFeePlanModel();
                if (individualFeePlanModel != null) {
                    /*Set model variables and call setView*/
                    primeSchoolFeePlanId = individualFeePlanModel.getPrimeSchoolFeePlanId();

                    isPublic = individualFeePlanModel.getIsPublic();
                    numberOfInstallments = individualFeePlanModel.getNumberOfInstallments();
                    title = individualFeePlanModel.getTitle();
                    description = individualFeePlanModel.getDescription();
                    hasInstallments = individualFeePlanModel.getHasInstallments();
                    isDeleted = individualFeePlanModel.getIsDeleted();

                    totalPreTax = individualFeePlanModel.getTotalPreTax();
                    taxRate = individualFeePlanModel.getTaxRate();
                    taxTitle = individualFeePlanModel.getTaxTitle();
                    taxAmount = individualFeePlanModel.getTaxAmount();
                    totalPostTax = individualFeePlanModel.getTotalPostTax();
                    numberOfDaysBetweenInstallments = individualFeePlanModel.getNumberOfDaysBetweenInstallments();
                    courseId = individualFeePlanModel.getCourseId();
                    courseName = individualFeePlanModel.getCourseName();

                    courseAbb = individualFeePlanModel.getCourseAbb();
                    courseHasImage = individualFeePlanModel.getCourseHasImage();
                    courseImageLink = individualFeePlanModel.getCourseImageLink();
                    courseYearId = individualFeePlanModel.getCourseYearId();

                    courseYearName = individualFeePlanModel.getCourseYearName();
                    courseYearAbb = individualFeePlanModel.getCourseYearAbb();
                    courseYearHasImage = individualFeePlanModel.getCourseYearHasImage();
                    courseYearImageLink = individualFeePlanModel.getCourseYearImageLink();

                    numberOfCurrentStudentsInFeePlan = individualFeePlanModel.getNumberOfCurrentStudentsInFeePlan();
                    numberOfCurrentPaidStudentsInFeePlan = individualFeePlanModel.getNumberOfCurrentPaidStudentsInFeePlan();
                    numberOfCurrentPendingStudentsInFeePlan = individualFeePlanModel.getNumberOfCurrentPendingStudentsInFeePlan();

                    createdByName = individualFeePlanModel.getCreatedByUserName();
                    createdByHasImage = individualFeePlanModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualFeePlanModel.getCreatedByUserImageLink();
                    createdByAbb = individualFeePlanModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualFeePlanModel.getCreatedByUserSubAccountType();
                    createdByDate = individualFeePlanModel.getDateCreated();
                    createdByDateTag = individualFeePlanModel.getDateModified();
                    isCreator = individualFeePlanModel.getIsCreator();
                    numberOfCurrentOverDueStudentsInFeePlan = individualFeePlanModel.getNumberOfCurrentOverDueStudentsInFeePlan();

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

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get fee plan details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get fee plan details. Please try again", "info");
            progressDialog.dismiss();
            finish();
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
    public boolean onCreateOptionsMenu(Menu menu)
    {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    /**
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     * */
    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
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
                            ActivityCompat.requestPermissions(CreateEditViewFeeCourseYearlyActivity.this,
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
                case REQUEST_SELECT_PRIME_SCHOOL_OFFERED_COURSE:{
                    courseImageLink = data.getStringExtra("select_image_link");
                    courseHasImage = data.getIntExtra("select_has_image", 0);
                    courseName = data.getStringExtra("select_title");
                    courseAbb = data.getStringExtra("select_abb");
                    courseSelected = true;
                    int receivedStreamId = data.getIntExtra("select_id",0);
                    if(courseId == 0){
                        courseId = receivedStreamId;
                    }else if(courseId == receivedStreamId){
                        courseId = receivedStreamId;
                    }else{
                        courseId = receivedStreamId;
                        courseYearSelected = false;
                    }
                    setViews(this);
                }break;

                case REQUEST_SELECT_COURSE_YEAR:{
                    courseYearImageLink = data.getStringExtra("select_image_link");
                    courseYearHasImage = data.getIntExtra("select_has_image", 0);
                    courseYearId = data.getIntExtra("select_id",0);
                    courseYearName = data.getStringExtra("select_title");
                    courseYearAbb = data.getStringExtra("select_abb");
                    courseYearSelected = true;
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_PRIME_SCHOOL_OFFERED_COURSE){
                courseSelected = false;
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_COURSE_YEAR){
                courseYearSelected = false;
                setViews(this);
            }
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

    /**
     * ATTENTION: This was auto-generated to implement the App Indexing API.
     * See https://g.co/AppIndexing/AndroidStudio for more information.
     */
    public Action getIndexApiAction() {
        return Actions.newView("CreateEditFee", "http://[ENTER-YOUR-URL-HERE]");
    }

    @Override
    public void onStart() {
        super.onStart();

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        FirebaseServiceAdapter.startUserAction(this, getIndexApiAction());
    }

    @Override
    public void onStop() {

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        FirebaseServiceAdapter.endUserAction(this, getIndexApiAction());
        super.onStop();
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewHasInstallments.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewStats.setVisibility(VISIBLE);

            cardViewStats.setVisibility(GONE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();
            fabListOfStudents.hide();
        } else {
            cardViewHasInstallments.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewStats.setVisibility(VISIBLE);

            cardViewStats.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.show();
            fabListOfStudents.show();
        }

        if (canEdit) {
            checkBoxIsPublic.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasInstallments.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutNumberOfDaysBetweenInstallments.setEnabled(true);
            textInputLayoutNumberOfInstallments.setEnabled(true);
            textInputLayoutTotalPreTax.setEnabled(true);
            textInputLayoutTaxTitle.setEnabled(true);
            textInputLayoutTaxRate.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextNumberOfDaysBetweenInstallments.setEnabled(true);
            editTextNumberOfInstallments.setEnabled(true);

            editTextTotalPreTax.setEnabled(true);
            editTextTaxTitle.setEnabled(true);
            editTextTaxRate.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourse);
            buttonSelectCourse.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(true);

            AnimationHelper.collapse(linearLayoutInstallments);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsPublic.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasInstallments.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutNumberOfDaysBetweenInstallments.setEnabled(false);
            textInputLayoutNumberOfInstallments.setEnabled(false);
            textInputLayoutTotalPreTax.setEnabled(false);
            textInputLayoutTaxTitle.setEnabled(false);
            textInputLayoutTaxRate.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextNumberOfDaysBetweenInstallments.setEnabled(false);
            editTextNumberOfInstallments.setEnabled(false);

            editTextTotalPreTax.setEnabled(false);
            editTextTaxTitle.setEnabled(false);
            editTextTaxRate.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourse);
            buttonSelectCourse.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(false);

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

        if (!title.equalsIgnoreCase("")) {
            editTextTitle.setText(title);
        }

        if (!description.equalsIgnoreCase("")) {
            editTextDescription.setText(description);
        }

        if(isPublic > 0){
            checkBoxIsPublic.setChecked(true);
        }else{
            checkBoxIsPublic.setChecked(false);
        }

        if(hasInstallments > 0){
            checkBoxHasInstallments.setChecked(true);
            AnimationHelper.expand(linearLayoutInstallments);
        }else{
            checkBoxHasInstallments.setChecked(false);
            AnimationHelper.collapse(linearLayoutInstallments);
        }

        if (!taxTitle.equalsIgnoreCase("")) {
            editTextTaxTitle.setText(taxTitle);
        }

        if(editTextTotalPreTax.getText().toString().isEmpty() ||
                Double.parseDouble(editTextTotalPreTax.getText().toString()) == 0){
            editTextTotalPreTax.setText(String.valueOf(totalPreTax));
        }

        if(editTextTaxRate.getText().toString().isEmpty() ||
                Double.parseDouble(editTextTaxRate.getText().toString()) == 0){
            editTextTaxRate.setText(String.valueOf(taxRate));
        }

        taxAmount = (totalPreTax*taxRate)/100;
        totalPostTax = taxAmount + totalPreTax;

        if(totalPostTax > 0 && numberOfInstallments > 0){
            costPerInstallment = totalPostTax/numberOfInstallments;
            textViewCostPerInstallments.setText("Cost per installment (including tax) - "
                    +String.valueOf(costPerInstallment)+" ₹");
        }

        textViewTaxCost.setText("Total tax cost - "+String.valueOf(taxAmount)+" ₹");
        textViewTotalPostTax.setText("Total post tax cost - "+String.valueOf(totalPostTax)+" ₹");

        if (!numberOfCurrentStudentsInFeePlan.equalsIgnoreCase("")) {
            textViewTotalStudents.setText(numberOfCurrentStudentsInFeePlan);
        }

        if (!numberOfCurrentPaidStudentsInFeePlan.equalsIgnoreCase("")) {
            textViewTotalPaidStudents.setText(numberOfCurrentPaidStudentsInFeePlan);
        }

        if (!numberOfCurrentPendingStudentsInFeePlan.equalsIgnoreCase("")) {
            textViewTotalPendingStudents.setText(numberOfCurrentPendingStudentsInFeePlan);
        }

        if (!numberOfCurrentOverDueStudentsInFeePlan.equalsIgnoreCase("")) {
            textViewTotalOverdueStudents.setText(numberOfCurrentOverDueStudentsInFeePlan);
        }

        if(editTextNumberOfInstallments.getText().toString().isEmpty() ||
                Double.parseDouble(editTextNumberOfInstallments.getText().toString()) == 0){
            editTextNumberOfInstallments.setText(String.valueOf(numberOfInstallments));
        }

        if(editTextNumberOfDaysBetweenInstallments.getText().toString().isEmpty() ||
                Double.parseDouble(editTextNumberOfDaysBetweenInstallments.getText().toString()) == 0){
            editTextNumberOfDaysBetweenInstallments.setText(String.valueOf(numberOfDaysBetweenInstallments));
        }

        if(courseSelected){
            AnimationHelper.expand(linearLayoutMainCourse);
            buttonSelectCourse.setText("Change course");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourse);
        }

        if(courseYearSelected){
            AnimationHelper.expand(linearLayoutMainCourseYear);
            buttonSelectCourseYear.setText("Change course year");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourseYear);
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

        if(courseSelected){
            if(courseHasImage > 0){
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.VISIBLE);
                circleImageViewPicCourse.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourse.setVisibility(View.GONE);
                textViewAbbCourse.setVisibility(View.GONE);

                if (courseImageLink != null) {
                    if (courseImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicCourse);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourse);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourse.getContext()).clear(
                            circleImageViewPicCourse.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourse.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourse.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourse.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourse.setVisibility(View.GONE);
                circleImageViewPicCourse.setVisibility(View.GONE);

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

            textViewCourseTitle.setText(courseName);
            textViewCourseTitle.setTypeface(mTypefaceHeading);
            textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(courseYearSelected){
            if(courseYearHasImage > 0){
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.VISIBLE);
                circleImageViewPicCourseYear.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseYear.setVisibility(View.GONE);
                textViewAbbCourseYear.setVisibility(View.GONE);

                if (courseYearImageLink != null) {
                    if (courseYearImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicCourseYear);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseYearImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseYear);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourseYear.getContext()).clear(
                            circleImageViewPicCourseYear.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourseYear.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourseYear.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourseYear.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.GONE);
                circleImageViewPicCourseYear.setVisibility(View.GONE);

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

            textViewCourseYearTitle.setText(courseYearName);
            textViewCourseYearTitle.setTypeface(mTypefaceHeading);
            textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCourseYearTag.setText("Course year - ");
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
