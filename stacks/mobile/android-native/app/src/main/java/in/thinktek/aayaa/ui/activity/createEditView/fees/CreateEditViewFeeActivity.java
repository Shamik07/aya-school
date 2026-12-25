package in.thinktek.aayaa.ui.activity.createEditView.fees;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FEES_CLOSE_FEE;
import static in.thinktek.aayaa.tools.AppConstants.FEES_CREATE_UPDATE_FEE;
import static in.thinktek.aayaa.tools.AppConstants.FEES_GET_INDIVIDUAL_FEE;
import static in.thinktek.aayaa.tools.AppConstants.FEES_NOTIFY_OF_FEE_PAYMENT;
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
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.appindexing.Action;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.appindexing.builders.Actions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerFeeForAdapter;
import in.thinktek.aayaa.model.individual.fee.IndividualFeeModel;
import in.thinktek.aayaa.model.individual.fee.IndividualFeeObjectModel;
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

public class CreateEditViewFeeActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewFeeActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,
            textViewCreatedByName,textViewCreatedByDate, textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabNotify, fabListOfStudents;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private Snackbar snackbar;
    private String type = "create", activityTitle = "",createdByName = "", createdByAbb = "",
            createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "";
    private ProgressDialog progressDialog;

    private boolean changesMade = false, canEdit = false,receiverSelected = false;
    private int isDeleted = 0,createdByHasImage = 0, feeId = 0,
            hasLateFee = 0;
    String feeStartDate = "",feeStartTime = "",feeEndDate = "",feeEndTime = "";

    int startYear,startMonth,startDay, startHour, startMinute;
    int endYear,endMonth,endDay, endHour, endMinute;
    private int levelFeeType[] = {0, 1, 2, 3};

    private static final int REQUEST_SELECT_CLASS = 412;
    private static final int REQUEST_SELECT_DIVISION = 413;
    private static final int REQUEST_SELECT_STUDENT = 414;

    private AlertDialog mAlertDialog;
    
    CardView cardViewDetails;
    CheckBox checkBoxIsCompulsory;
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
    CheckBox checkBoxHasLateFee;
    TextInputLayout textInputLayoutLateFee;
    EditText editTextLateFee;
    TextView textViewPostLateFeeTaxCost;
    TextView textViewPostLateFeeTotalPostTax;

    CardView cardViewFeeFor;
    TextView textViewFeeForTag;
    Spinner spinnerFeeType;
    CustomSpinnerFeeForAdapter customSpinnerFeeForAdapter;
    TextView textViewFeeFor;
    LinearLayout linearLayoutMainFeeFor;
    RelativeLayout relativeLayoutImageMainFeeFor;
    RelativeLayout relativeLayoutOuterCircleImageViewFeeFor;
    CircleImageView circleImageViewPicFeeFor;
    RelativeLayout relativeLayoutInnerTextViewFeeFor;
    TextView textViewAbbFeeFor;
    TextView textViewFeeForTitle;
    TextView textViewFeeForDescription;
    Button buttonSelectFeeFor;

    CardView cardViewFeeDateTime;
    TextView textViewFeeDateTimeTag;
    TextInputLayout textInputLayoutStartDate;
    EditText editTextStartDate;
    TextInputLayout textInputLayoutStartTime;
    EditText editTextStartTime;
    TextInputLayout textInputLayoutEndDate;
    EditText editTextEndDate;
    TextInputLayout textInputLayoutEndTime;
    EditText editTextEndTime;

    CardView cardViewStats;
    TextView textViewTagTotalStudents;
    TextView textViewTotalStudents;
    TextView textViewTagTotalPaidStudents;
    TextView textViewTotalPaidStudents;
    TextView textViewTagTotalPendingStudents;
    TextView textViewTotalPendingStudents;

    CardView cardViewCloseFee;
    Button buttonCloseFee;

    String feeType = "fee_school",title = "",description = "",taxTitle = "",
            receiverName = "",receiverImageLink = "",receiverAbb = "",numberOfStudents = "",
            receiverUserSubAccountType = "",receiverDescription = "",numberOfPaidStudents = "",
            numberOfUnPaidStudents = "",feeStartDateTime = "", feeEndDateTime = "";

    double lateFee = 0.0,totalPreTax = 0.0,taxRate = 0.0,taxAmount = 0.0,
            totalPostTax = 0.0,taxCostPostLateFee = 0.0,totalPostLateFee = 0.0;

    int isLive = 0,isOverDue = 0,isCompulsory = 0,receiverHasImage = 0
            ,receiverId = 0,isCreator = 0,isClosed = 0;

    boolean studentPreSelected = false;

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

        setContentView(R.layout.activity_create_edit_fee);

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
        checkBoxIsCompulsory = findViewById(R.id.check_box_is_compulsory);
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
        checkBoxHasLateFee = findViewById(R.id.check_box_has_late_fee);
        textInputLayoutLateFee = findViewById(R.id.text_input_layout_late_fee);
        editTextLateFee = findViewById(R.id.edit_text_late_fee);
        textViewPostLateFeeTaxCost = findViewById(R.id.text_view_post_late_fee_tax_cost);
        textViewPostLateFeeTotalPostTax = findViewById(R.id.text_view_post_late_fee_total_post_tax);


        cardViewFeeFor = findViewById(R.id.card_view_fee_for);
        textViewFeeForTag = findViewById(R.id.text_view_fee_for_tag);
        spinnerFeeType = findViewById(R.id.spinner_fee_type);
        customSpinnerFeeForAdapter = new CustomSpinnerFeeForAdapter(this,levelFeeType);
        textViewFeeFor = findViewById(R.id.text_view_fee_for);
        linearLayoutMainFeeFor = findViewById(R.id.linear_layout_main_fee_for);
        relativeLayoutImageMainFeeFor = findViewById(R.id.relative_layout_image_main_fee_for);
        relativeLayoutOuterCircleImageViewFeeFor = findViewById(R.id.relative_layout_outer_circle_image_view_fee_for);
        circleImageViewPicFeeFor = findViewById(R.id.circle_image_view_pic_fee_for);
        relativeLayoutInnerTextViewFeeFor = findViewById(R.id.relative_layout_inner_text_view_fee_for);
        textViewAbbFeeFor = findViewById(R.id.text_view_abb_fee_for);
        textViewFeeForTitle = findViewById(R.id.text_view_fee_for_title);
        textViewFeeForDescription = findViewById(R.id.text_view_fee_for_description);
        buttonSelectFeeFor = findViewById(R.id.button_select_fee_for);


        cardViewFeeDateTime = findViewById(R.id.card_view_fee_date_time);
        textViewFeeDateTimeTag = findViewById(R.id.text_view_fee_date_time_tag);
        textInputLayoutStartDate = findViewById(R.id.text_input_layout_fee_start_date);
        editTextStartDate = findViewById(R.id.edit_text_fee_start_date);
        textInputLayoutStartTime = findViewById(R.id.text_input_layout_fee_start_time);
        editTextStartTime = findViewById(R.id.edit_text_fee_start_time);
        textInputLayoutEndDate = findViewById(R.id.text_input_layout_fee_end_date);
        editTextEndDate = findViewById(R.id.edit_text_fee_end_date);
        textInputLayoutEndTime = findViewById(R.id.text_input_layout_fee_end_time);
        editTextEndTime = findViewById(R.id.edit_text_fee_end_time);


        cardViewStats = findViewById(R.id.card_view_stats);
        textViewTagTotalStudents = findViewById(R.id.text_view_tag_total_students);
        textViewTotalStudents = findViewById(R.id.text_view_total_students);
        textViewTagTotalPaidStudents = findViewById(R.id.text_view_tag_total_paid_students);
        textViewTotalPaidStudents = findViewById(R.id.text_view_total_paid_students);
        textViewTagTotalPendingStudents = findViewById(R.id.text_view_tag_total_pending_students);
        textViewTotalPendingStudents = findViewById(R.id.text_view_total_pending_students);


        cardViewCloseFee = findViewById(R.id.card_view_close_fee);
        buttonCloseFee = findViewById(R.id.button_close_fee);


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
        fabListOfStudents = findViewById(R.id.fab_list_of_students);
        fabNotify = findViewById(R.id.fab_notify);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        studentPreSelected = getIntent().getBooleanExtra("student_pre_selected",false);

        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;

            if(studentPreSelected){
                feeType = "fee_student";
                receiverId = getIntent().getIntExtra("student_id",0);
                receiverName = getIntent().getStringExtra("student_name");
                receiverImageLink = getIntent().getStringExtra("student_image_link");
                receiverAbb = getIntent().getStringExtra("student_abb");
                receiverHasImage = getIntent().getIntExtra("student_has_image",0);
                receiverUserSubAccountType = getIntent().getStringExtra("student_user_sub_account_type");
            }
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

        checkBoxIsCompulsory.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxIsCompulsory.setTypeface(mTypefaceHeading);
        checkBoxIsCompulsory.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isCompulsory = 1;
                } else {
                    isCompulsory = 0;
                }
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
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Fee description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Fee description");
        }

        textInputLayoutTotalPreTax.setCounterEnabled(true);
        textInputLayoutTotalPreTax.setErrorEnabled(true);
        textInputLayoutTotalPreTax.setCounterMaxLength(10);
        textInputLayoutTotalPreTax.setTypeface(mTypefaceHeading);

        editTextTotalPreTax.setTypeface(mTypefaceSubHeading);
        editTextTotalPreTax.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTotalPreTax.setHint("");
            editTextTotalPreTax.setHint("Total pre tax");
            editTextTotalPreTax.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTotalPreTax.setHint("");
            textInputLayoutTotalPreTax.setHint("Total pre tax");
        }

        textInputLayoutTaxTitle.setCounterEnabled(true);
        textInputLayoutTaxTitle.setErrorEnabled(true);
        textInputLayoutTaxTitle.setCounterMaxLength(150);
        textInputLayoutTaxTitle.setTypeface(mTypefaceHeading);

        editTextTaxTitle.setTypeface(mTypefaceSubHeading);
        editTextTaxTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTaxTitle.setHint("");
            editTextTaxTitle.setHint("Fee tax title");
            editTextTaxTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTaxTitle.setHint("");
            textInputLayoutTaxTitle.setHint("Fee tax title");
        }

        textInputLayoutTaxRate.setCounterEnabled(true);
        textInputLayoutTaxRate.setErrorEnabled(true);
        textInputLayoutTaxRate.setCounterMaxLength(10);
        textInputLayoutTaxRate.setTypeface(mTypefaceHeading);

        editTextTaxRate.setTypeface(mTypefaceSubHeading);
        editTextTaxRate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTaxRate.setHint("");
            editTextTaxRate.setHint("Total tax rate");
            editTextTaxRate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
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

        checkBoxHasLateFee.setText("Has late fee");
        checkBoxHasLateFee.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasLateFee.setTypeface(mTypefaceHeading);
        checkBoxHasLateFee.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasLateFee = 1;
                    AnimationHelper.expand(textInputLayoutLateFee);
                } else {
                    hasLateFee = 0;
                    AnimationHelper.collapse(textInputLayoutLateFee);
                }
                setViews(checkBoxHasLateFee.getContext());
            }
        });

        textInputLayoutLateFee.setCounterEnabled(true);
        textInputLayoutLateFee.setErrorEnabled(true);
        textInputLayoutLateFee.setCounterMaxLength(10);
        textInputLayoutLateFee.setTypeface(mTypefaceHeading);

        editTextLateFee.setTypeface(mTypefaceSubHeading);
        editTextLateFee.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLateFee.setHint("");
            editTextLateFee.setHint("Late fee");
            editTextLateFee.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLateFee.setHint("");
            textInputLayoutLateFee.setHint("Late fee");
        }

        textViewPostLateFeeTaxCost.setTypeface(mTypefaceHeading);
        textViewPostLateFeeTaxCost.setTextColor(ContextCompat.getColor(textViewPostLateFeeTaxCost.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewPostLateFeeTotalPostTax.setTypeface(mTypefaceHeading);
        textViewPostLateFeeTotalPostTax.setTextColor(ContextCompat.getColor(textViewPostLateFeeTotalPostTax.getContext(),
                ColorProvider.ColorPrimaryText()));


        cardViewFeeFor.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewFeeForTag.setTypeface(mTypefaceSubHeading);
        textViewFeeForTag.setTextColor(ContextCompat.getColor(textViewFeeForTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewFeeForTitle.setTypeface(mTypefaceHeading);
        textViewFeeForTitle.setTextColor(ContextCompat.getColor(textViewFeeForTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewFeeForDescription.setTypeface(mTypefaceSubHeading);
        textViewFeeForDescription.setTextColor(ContextCompat.getColor(textViewFeeForDescription.getContext(),
                ColorProvider.ColorPrimaryText()));

        spinnerFeeType.setAdapter(customSpinnerFeeForAdapter);
        spinnerFeeType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                feeAdapterCode(position,view.getContext());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                /*Nothing*/
                AnimationHelper.collapse(linearLayoutMainFeeFor);
                receiverSelected = true;
                textViewFeeForTag.setVisibility(GONE);
            }
        });

        buttonSelectFeeFor.setTypeface(mTypefaceHeading);
        buttonSelectFeeFor.setText("Select fee for");
        buttonSelectFeeFor.setBackgroundColor(ContextCompat.getColor(buttonSelectFeeFor.getContext(), R.color.ColorButtonSelect));
        buttonSelectFeeFor.setTextColor(ContextCompat.getColor(buttonSelectFeeFor.getContext(), R.color.ColorWhite));
        buttonSelectFeeFor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch(spinnerFeeType.getSelectedItemPosition()){
                    case 0:{
                        /*School*/
                    }break;

                    case 1:{
                        /*Class*/
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select class");
                        intent.putExtra("select","class");
                        intent.putExtra("type","all");
                        intent.putExtra("id",SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_CLASS);
                    }break;

                    case 2:{
                        /*Division*/
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select division");
                        intent.putExtra("select","division");
                        intent.putExtra("type","all");
                        intent.putExtra("id",SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                    }break;

                    case 3:{
                        /*Student*/
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title","Select student");
                        intent.putExtra("select","student");
                        intent.putExtra("type","school");
                        intent.putExtra("id",SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_STUDENT);
                    }break;

                    default:{
                        /*All*/
                    }break;
                }
            }
        });

        cardViewFeeDateTime.setCardBackgroundColor(ContextCompat.getColor(this, 
                ColorProvider.ColorCardBackground()));
        textViewFeeDateTimeTag.setText("Fee date and time - ");
        textViewFeeDateTimeTag.setTypeface(mTypefaceSubHeading);
        textViewFeeDateTimeTag.setTextColor(ContextCompat.getColor(textViewFeeDateTimeTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutStartDate.setCounterEnabled(true);
        textInputLayoutStartDate.setErrorEnabled(true);
        textInputLayoutStartDate.setCounterMaxLength(20);
        textInputLayoutStartDate.setTypeface(mTypefaceHeading);

        editTextStartDate.setTypeface(mTypefaceSubHeading);
        editTextStartDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStartDate.setHint("");
            editTextStartDate.setHint("Start date");
            editTextStartDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextStartDate.setHint("");
            textInputLayoutStartDate.setHint("Start date");
        }

        editTextStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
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
                                editTextStartDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                feeStartDate = editTextStartDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutStartTime.setCounterEnabled(true);
        textInputLayoutStartTime.setErrorEnabled(true);
        textInputLayoutStartTime.setCounterMaxLength(10);
        textInputLayoutStartTime.setTypeface(mTypefaceHeading);

        editTextStartTime.setTypeface(mTypefaceSubHeading);
        editTextStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStartTime.setHint("");
            editTextStartTime.setHint("Start time");
            editTextStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextStartTime.setHint("");
            textInputLayoutStartTime.setHint("Start time");
        }

        editTextStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                startHour = c.get(Calendar.HOUR_OF_DAY);
                startMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextStartTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextStartTime.setText(hourOfDay + ":" + minute + "");
                                }
                                feeStartTime = editTextStartTime.getText().toString();
                            }
                        }, startHour, startMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutEndDate.setCounterEnabled(true);
        textInputLayoutEndDate.setErrorEnabled(true);
        textInputLayoutEndDate.setCounterMaxLength(10);
        textInputLayoutEndDate.setTypeface(mTypefaceHeading);

        editTextEndDate.setTypeface(mTypefaceSubHeading);
        editTextEndDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEndDate.setHint("");
            editTextEndDate.setHint("End date");
            editTextEndDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEndDate.setHint("");
            textInputLayoutEndDate.setHint("End date");
        }

        editTextEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Date
                final Calendar c = Calendar.getInstance();
                endYear = c.get(Calendar.YEAR);
                endMonth = c.get(Calendar.MONTH);
                endDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " endDay " + dayOfMonth);
                                Log.d(TAG, " endMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " endYear" + year);

                                editTextEndDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                feeEndDate = editTextEndDate.getText().toString();
                            }
                        }, endYear, endMonth, endDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutEndTime.setCounterEnabled(true);
        textInputLayoutEndTime.setErrorEnabled(true);
        textInputLayoutEndTime.setCounterMaxLength(10);
        textInputLayoutEndTime.setTypeface(mTypefaceHeading);

        editTextEndTime.setTypeface(mTypefaceSubHeading);
        editTextEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEndTime.setHint("");
            editTextEndTime.setHint("End time");
            editTextEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEndTime.setHint("");
            textInputLayoutEndTime.setHint("End time");
        }

        editTextEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                endHour = c.get(Calendar.HOUR_OF_DAY);
                endMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextEndTime.setText(hourOfDay + ":" + minute + "");
                                }
                                feeEndTime = editTextEndTime.getText().toString();
                            }
                        }, endHour, endMinute, true);
                timePickerDialog.show();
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

        fabListOfStudents.setImageResource(R.drawable.ic_list_white_24dp);
        fabListOfStudents.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.StudentMaleColorPrimary)));
        fabListOfStudents.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!type.equalsIgnoreCase("create")){
                    Intent intent = new Intent(v.getContext(), FeeListOfStudentsActivity.class);
                    intent.putExtra("fee_title", title);
                    intent.putExtra("activity_title", "List of fee students");
                    intent.putExtra("is_yearly_fee", 0);
                    intent.putExtra("fee_id", feeId);
                    startActivity(intent);
                }
            }
        });

        cardViewCloseFee.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        buttonCloseFee.setTypeface(mTypefaceHeading);
        buttonCloseFee.setText("Close fee");
        buttonCloseFee.setBackgroundColor(ContextCompat.getColor(buttonCloseFee.getContext(), R.color.ColorRed));
        buttonCloseFee.setTextColor(ContextCompat.getColor(buttonCloseFee.getContext(), R.color.ColorWhite));
        buttonCloseFee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                builder.setTitle("Fee closure");
                builder.setMessage("This fee will now be closed. Any students pending will no longer be able to pay this fee.\n" +
                        "You wont be able to undo this !\n\n"+
                        "Do you want to close fee ?");
                builder.setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                            }
                        });
                builder.setPositiveButton("YES",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                                buttonCloseFee.setEnabled(false);
                                final ProgressDialog progressDialog;
                                progressDialog = new ProgressDialog(CreateEditViewFeeActivity.this);
                                progressDialog.setMessage("Closing fee ....");
                                progressDialog.setTitle("Fee closure");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                String url = URL_API + FEES_CLOSE_FEE;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response FEES_CLOSE_FEE " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            buttonCloseFee.setEnabled(true);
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
                                                        setSnackbar("Fee closed !", "confirm");
                                                        progressDialog.dismiss();
                                                        isClosed = 1;
                                                        setViews(buttonCloseFee.getContext());
                                                    }else{
                                                        setSnackbar("Unable to close fee. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to close fee. Please try again", "alert");
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            buttonCloseFee.setEnabled(true);
                                            setSnackbar("Unable to close fee. Please try again", "alert");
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

                                            params.put("fee_id", String.valueOf(feeId));
                                            Log.d(TAG, "fee_id " + String.valueOf(feeId));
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                }else{
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response FEES_CLOSE_FEE " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            buttonCloseFee.setEnabled(true);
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
                                                        setSnackbar("Fee closed !", "confirm");
                                                        progressDialog.dismiss();
                                                        isClosed = 1;
                                                        setViews(buttonCloseFee.getContext());
                                                    }else{
                                                        setSnackbar("Unable to close fee. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to close fee. Please try again", "alert");
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            buttonCloseFee.setEnabled(true);
                                            setSnackbar("Unable to close fee. Please try again", "alert");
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

                                            params.put("fee_id", String.valueOf(feeId));
                                            Log.d(TAG, "fee_id " + String.valueOf(feeId));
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                }
                            }
                        });
                builder.show();
            }
        });

        fabNotify.setImageResource(R.drawable.ic_notifications_white_24dp);
        fabNotify.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.ColorEnquiryAdmission)));
        fabNotify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        view.getContext());
                builder.setTitle("Fee notification");
                builder.setMessage("Notification will be sent to all students and parents/guardians whose fee is either pending or overdue, Informing them about the fee."+
                        " Do you want to notify ?");
                builder.setNegativeButton("NO",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                            }
                        });
                builder.setPositiveButton("YES",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog,
                                                int which) {
                                dialog.dismiss();
                                fabNotify.setEnabled(false);
                                final ProgressDialog progressDialog;
                                progressDialog = new ProgressDialog(CreateEditViewFeeActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Fee notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                String url = URL_API + FEES_NOTIFY_OF_FEE_PAYMENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response FEES_NOTIFY_OF_FEE_PAYMENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabNotify.setEnabled(true);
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
                                                        setSnackbar("Notifications sent !", "confirm");
                                                        progressDialog.dismiss();
                                                    }else{
                                                        setSnackbar("Unable to send notifications. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to send notifications. Please try again", "alert");
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabNotify.setEnabled(true);
                                            setSnackbar("Unable to send notifications. Please try again", "alert");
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

                                            params.put("fee_id", String.valueOf(feeId));
                                            Log.d(TAG, "fee_id " + String.valueOf(feeId));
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                }else{
                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response FEES_NOTIFY_OF_FEE_PAYMENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;
                                            fabNotify.setEnabled(true);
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
                                                        setSnackbar("Notifications sent !", "confirm");
                                                        progressDialog.dismiss();
                                                    }else{
                                                        setSnackbar("Unable to send notifications. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to send notifications. Please try again", "alert");
                                                progressDialog.dismiss();
                                                Log.d(TAG, "Response is empty error");
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabNotify.setEnabled(true);
                                            setSnackbar("Unable to send notifications. Please try again", "alert");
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

                                            params.put("fee_id", String.valueOf(feeId));
                                            Log.d(TAG, "fee_id " + String.valueOf(feeId));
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                                /* Restart app maybe */
                                                setSnackbar("Something went wrong here ", "info");
                                                throw error;
                                            }
                                        }
                                    });

                                    MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                }
                            }
                        });
                builder.show();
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
                    } else if (checkBoxHasLateFee.isChecked() && editTextLateFee.getText().length() > 10) {
                        setSnackbar("Late fee has to be less than 10 characters", "alert");
                    } else if (checkBoxHasLateFee.isChecked() && editTextLateFee.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Late fee cannot be blank ", "alert");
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
                    }else if(editTextStartDate.getText().length() > 20){
                        setSnackbar("Start date cannot be more than 20 characters", "alert");
                    }else if (editTextStartDate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Start date cannot be blank", "alert");
                    }else if(editTextStartTime.getText().length() > 20){
                        setSnackbar("Start time cannot be more than 20 characters", "alert");
                    }else if (editTextStartTime.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Start time cannot be blank", "alert");
                    }else if(editTextEndDate.getText().length() > 20){
                        setSnackbar("End date cannot be more than 20 characters", "alert");
                    }else if (editTextEndDate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("End date cannot be blank", "alert");
                    }else if(editTextEndTime.getText().length() > 20){
                        setSnackbar("End time cannot be more than 20 characters", "alert");
                    }else if (editTextEndTime.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("End time cannot be blank", "alert");
                    } else if (!receiverSelected) {
                        setSnackbar("Please select fee for", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewFeeActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new fee");
                            } else {
                                progressDialog.setTitle("Updating fee");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            title = editTextTitle.getText().toString();
                            description = editTextDescription.getText().toString();

                            feeStartDate = editTextStartDate.getText().toString();
                            feeStartTime = editTextStartTime.getText().toString();
                            feeEndDate = editTextEndDate.getText().toString();
                            feeEndTime = editTextEndTime.getText().toString();

                            totalPreTax = Double.parseDouble(editTextTotalPreTax.getText().toString());
                            lateFee = Double.parseDouble(editTextLateFee.getText().toString());
                            taxRate = Double.parseDouble(editTextTaxRate.getText().toString());
                            taxTitle = editTextTaxTitle.getText().toString();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }
                            
                            if (checkBoxIsCompulsory.isChecked()) {
                                isCompulsory = 1;
                            } else {
                                isCompulsory = 0;
                            }

                            if (checkBoxHasLateFee.isChecked()) {
                                hasLateFee = 1;
                            } else {
                                hasLateFee = 0;
                            }
                            
                            feeStartDateTime = feeStartDate+" "+feeStartTime;
                            feeEndDateTime = feeEndDate+" "+feeEndTime;

                            taxAmount = (totalPreTax*taxRate)/100;
                            totalPostTax = totalPreTax + taxAmount;

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + FEES_CREATE_UPDATE_FEE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response FEES_CREATE_UPDATE_FEE " + response);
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
                                        params.put("fee_id", String.valueOf(feeId));
                                        params.put("fee_type", feeType);
                                        params.put("title", title);
                                        params.put("description", description);
                                        params.put("total_pre_tax", String.valueOf(totalPreTax));
                                        params.put("has_late_fee", String.valueOf(hasLateFee));
                                        params.put("late_fee", String.valueOf(lateFee));
                                        params.put("tax_rate", String.valueOf(taxRate));
                                        params.put("tax_title", taxTitle);
                                        params.put("tax_amount", String.valueOf(taxAmount));
                                        params.put("total_post_tax", String.valueOf(totalPostTax));
                                        params.put("date_live", feeStartDateTime);
                                        params.put("date_expiry", feeEndDateTime);
                                        params.put("is_compulsory", String.valueOf(isCompulsory));
                                        params.put("fee_user_id", String.valueOf(receiverId));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"fee_id " + String.valueOf(feeId));
                                        Log.d(TAG,"fee_type " + feeType);
                                        Log.d(TAG,"title " + title);
                                        Log.d(TAG,"description " + description);
                                        Log.d(TAG,"total_pre_tax " + String.valueOf(totalPreTax));
                                        Log.d(TAG,"has_late_fee " + String.valueOf(hasLateFee));
                                        Log.d(TAG,"late_fee " + String.valueOf(lateFee));
                                        Log.d(TAG,"tax_rate " + String.valueOf(taxRate));
                                        Log.d(TAG,"tax_title " + taxTitle);
                                        Log.d(TAG,"tax_amount " + String.valueOf(taxAmount));
                                        Log.d(TAG,"total_post_tax " + String.valueOf(totalPostTax));
                                        Log.d(TAG,"date_live " + feeStartDateTime);
                                        Log.d(TAG,"date_expiry " + feeEndDateTime);
                                        Log.d(TAG,"is_compulsory " + String.valueOf(isCompulsory));
                                        Log.d(TAG,"fee_user_id " + String.valueOf(receiverId));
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
                                        Log.d(TAG, "Response FEES_CREATE_UPDATE_FEE " + response);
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
                                        params.put("fee_id", String.valueOf(feeId));
                                        params.put("fee_type", feeType);
                                        params.put("title", title);
                                        params.put("description", description);
                                        params.put("total_pre_tax", String.valueOf(totalPreTax));
                                        params.put("has_late_fee", String.valueOf(hasLateFee));
                                        params.put("late_fee", String.valueOf(lateFee));
                                        params.put("tax_rate", String.valueOf(taxRate));
                                        params.put("tax_title", taxTitle);
                                        params.put("tax_amount", String.valueOf(taxAmount));
                                        params.put("total_post_tax", String.valueOf(totalPostTax));
                                        params.put("date_live", feeStartDateTime);
                                        params.put("date_expiry", feeEndDateTime);
                                        params.put("is_compulsory", String.valueOf(isCompulsory));
                                        params.put("fee_user_id", String.valueOf(receiverId));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"fee_id " + String.valueOf(feeId));
                                        Log.d(TAG,"fee_type " + feeType);
                                        Log.d(TAG,"title " + title);
                                        Log.d(TAG,"description " + description);
                                        Log.d(TAG,"total_pre_tax " + String.valueOf(totalPreTax));
                                        Log.d(TAG,"has_late_fee " + String.valueOf(hasLateFee));
                                        Log.d(TAG,"late_fee " + String.valueOf(lateFee));
                                        Log.d(TAG,"tax_rate " + String.valueOf(taxRate));
                                        Log.d(TAG,"tax_title " + taxTitle);
                                        Log.d(TAG,"tax_amount " + String.valueOf(taxAmount));
                                        Log.d(TAG,"total_post_tax " + String.valueOf(totalPostTax));
                                        Log.d(TAG,"date_live " + feeStartDateTime);
                                        Log.d(TAG,"date_expiry " + feeEndDateTime);
                                        Log.d(TAG,"is_compulsory " + String.valueOf(isCompulsory));
                                        Log.d(TAG,"fee_user_id " + String.valueOf(receiverId));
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

                taxCostPostLateFee = ((totalPreTax + lateFee)*taxRate)/100;
                totalPostLateFee = taxCostPostLateFee + totalPreTax + lateFee;

                setViews(view.getContext());
            }
        });

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this,ColorProvider.ColorCardBackground()));
        checkBoxDelete.setText("Delete fee");
        checkBoxDelete.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceHeading);

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
            cardViewCloseFee.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
            cardViewCloseFee.setVisibility(View.VISIBLE);
        }

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create an fee";
        } else {
            /*Get individual fee*/
            feeId = getIntent().getIntExtra("fee_id", 0);
            title = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + title;
            if (feeId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewFeeActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching fee details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + FEES_GET_INDIVIDUAL_FEE;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response FEES_GET_INDIVIDUAL_FEE " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get fee details. Please try again", "info");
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

                            params.put("fee_id", String.valueOf(feeId));
                            Log.d(TAG, "fee_id " + String.valueOf(feeId));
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
                            Log.d(TAG, "Response FEES_GET_INDIVIDUAL_FEE " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get fee details. Please try again", "info");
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

                            params.put("fee_id", String.valueOf(feeId));
                            Log.d(TAG, "fee_id " + String.valueOf(feeId));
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
                    fabNotify.setVisibility(GONE);
                    fabListOfStudents.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                        fabNotify.setVisibility(GONE);
                        fabListOfStudents.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        fabEdit.setVisibility(VISIBLE);
                        if(canEdit){
                            fabListOfStudents.setVisibility(GONE);
                            fabNotify.setVisibility(GONE);
                        }else{
                            fabListOfStudents.setVisibility(VISIBLE);
                            fabNotify.setVisibility(VISIBLE);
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

    private void feeAdapterCode(int position, Context context) {
        switch (position) {
            case 0:{
                /*School*/
                textViewFeeForTag.setText("Fee for - All students");
                textViewFeeFor.setText("School");
                textViewFeeForTag.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(GONE);
                receiverSelected = true;
                feeType = "fee_school";
            }break;

            case 1:{
                /*Class*/
                textViewFeeForTag.setText("Fee for - Class");
                textViewFeeFor.setText("Class");
                textViewFeeForTag.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(VISIBLE);
                receiverSelected = false;
                feeType = "fee_class";
            }break;

            case 2:{
                /*Division*/
                textViewFeeForTag.setText("Fee for - Division");
                textViewFeeFor.setText("Division");
                textViewFeeForTag.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(VISIBLE);
                receiverSelected = false;
                feeType = "fee_division";
            }break;

            case 3:{
                /*Student*/
                textViewFeeForTag.setText("Fee for - Student");
                textViewFeeFor.setText("Student");
                textViewFeeForTag.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(GONE);
                receiverSelected = false;
                feeType = "fee_student";
            }break;
            
            default:{
                /*All*/
            }break;
        }
        setViews(context);
    }

    private void performOnIndividualResponse(String response, Context context) {
        final String key = "jsonIndividualFee" + USER_ID + USER_SUB_ACCOUNT_TYPE + FEES_GET_INDIVIDUAL_FEE + String.valueOf(feeId);

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualFeeModel individualFeeModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualFeeObjectModel individualFeeObjectModel = mGson.fromJson(response, IndividualFeeObjectModel.class);
            error = individualFeeObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get fee details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualFeeModel = individualFeeObjectModel.getIndividualFeeModel();
                if (individualFeeModel != null) {
                    /*Set model variables and call setView*/
                    feeId = individualFeeModel.getFeeId();

                    feeType = individualFeeModel.getFeeType();
                    hasLateFee = individualFeeModel.getHasLateFee();
                    title = individualFeeModel.getTitle();
                    description = individualFeeModel.getDescription();
                    lateFee = individualFeeModel.getLateFee();
                    isDeleted = individualFeeModel.getIsDeleted();

                    totalPreTax = individualFeeModel.getTotalPreTax();
                    taxRate = individualFeeModel.getTaxRate();
                    taxTitle = individualFeeModel.getTaxTitle();
                    taxAmount = individualFeeModel.getTaxAmount();
                    totalPostTax = individualFeeModel.getTotalPostTax();
                    isLive = individualFeeModel.getIsLive();
                    isOverDue = individualFeeModel.getIsOverDue();
                    isCompulsory = individualFeeModel.getIsCompulsory();

                    feeStartDate = individualFeeModel.getFeeStartDate();
                    feeStartTime = individualFeeModel.getFeeStartTime();
                    feeEndDate = individualFeeModel.getFeeExpiryDate();
                    feeEndTime = individualFeeModel.getFeeExpiryTime();

                    receiverId = individualFeeModel.getReceiverId();
                    receiverName = individualFeeModel.getReceiverName();
                    receiverHasImage = individualFeeModel.getReceiverHasImage();
                    receiverImageLink = individualFeeModel.getReceiverImageLink();
                    receiverAbb = individualFeeModel.getReceiverAbb();
                    receiverUserSubAccountType = individualFeeModel.getReceiverUserSubAccountType();
                    receiverDescription = individualFeeModel.getReceiverDescription();

                    createdByName = individualFeeModel.getCreatedByUserName();
                    createdByHasImage = individualFeeModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualFeeModel.getCreatedByUserImageLink();
                    createdByAbb = individualFeeModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualFeeModel.getCreatedByUserSubAccountType();
                    createdByDate = individualFeeModel.getDateCreated();
                    createdByDateTag = individualFeeModel.getDateModified();
                    isCreator = individualFeeModel.getIsCreator();
                    isClosed = individualFeeModel.getIsClosed();
                    numberOfStudents = individualFeeModel.getNumberOfStudents();
                    numberOfPaidStudents = individualFeeModel.getNumberOfPaidStudents();
                    numberOfUnPaidStudents = individualFeeModel.getNumberOfUnPaidStudents();

                    if (receiverId != 0) {
                        receiverSelected = true;
                    } else {
                        receiverSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get fee details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get fee details. Please try again", "info");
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
                            ActivityCompat.requestPermissions(CreateEditViewFeeActivity.this,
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
                case REQUEST_SELECT_STUDENT:{
                    receiverImageLink = data.getStringExtra("select_image_link");
                    receiverHasImage = data.getIntExtra("select_has_image", 0);
                    receiverId = data.getIntExtra("select_id",0);
                    receiverName = data.getStringExtra("select_title");
                    receiverDescription = data.getStringExtra("select_description");
                    receiverAbb = data.getStringExtra("select_abb");
                    receiverUserSubAccountType = data.getStringExtra("select_user_sub_account_type");
                    receiverSelected = true;
                    setSnackbar("Individual selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_CLASS:{
                    receiverImageLink = data.getStringExtra("select_image_link");
                    receiverHasImage = data.getIntExtra("select_has_image", 0);
                    receiverId = data.getIntExtra("select_id",0);
                    receiverName = data.getStringExtra("select_title");
                    receiverDescription = data.getStringExtra("select_description");
                    receiverAbb = data.getStringExtra("select_abb");
                    receiverSelected = true;
                    receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    setSnackbar("Class selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_DIVISION:{
                    receiverImageLink = data.getStringExtra("select_image_link");
                    receiverHasImage = data.getIntExtra("select_has_image", 0);
                    receiverId = data.getIntExtra("select_id",0);
                    receiverName = data.getStringExtra("select_title");
                    receiverDescription = data.getStringExtra("select_description");
                    receiverAbb = data.getStringExtra("select_abb");
                    receiverSelected = true;
                    receiverUserSubAccountType = USER_SUB_ACCOUNT_TYPE;
                    setSnackbar("Division selected","info");
                    setViews(this);
                }break; //

                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_CLASS){
                receiverSelected = false;
                setSnackbar("Failed to select class","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_DIVISION){
                receiverSelected = false;
                setSnackbar("Failed to select division","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_STUDENT){
                receiverSelected = false;
                setSnackbar("Failed to select student","alert");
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
            cardViewFeeFor.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewFeeDateTime.setVisibility(VISIBLE);
            
            cardViewStats.setVisibility(GONE);
            cardViewCloseFee.setVisibility(GONE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewFeeFor.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewFeeDateTime.setVisibility(VISIBLE);
            
            cardViewStats.setVisibility(VISIBLE);
            cardViewCloseFee.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxIsCompulsory.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasLateFee.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutStartDate.setEnabled(true);
            textInputLayoutStartTime.setEnabled(true);
            textInputLayoutEndDate.setEnabled(true);
            textInputLayoutEndTime.setEnabled(true);

            textInputLayoutTotalPreTax.setEnabled(true);
            textInputLayoutTaxTitle.setEnabled(true);
            textInputLayoutTaxRate.setEnabled(true);
            textInputLayoutLateFee.setEnabled(true);
            
            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextStartDate.setEnabled(true);
            editTextStartTime.setEnabled(true);
            editTextEndDate.setEnabled(true);
            editTextEndTime.setEnabled(true);

            editTextTotalPreTax.setEnabled(true);
            editTextTaxTitle.setEnabled(true);
            editTextTaxRate.setEnabled(true);
            editTextLateFee.setEnabled(true);

            AnimationHelper.expand(buttonSelectFeeFor);
            buttonSelectFeeFor.setEnabled(true);
            buttonCloseFee.setEnabled(true);

            spinnerFeeType.setEnabled(true);
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsCompulsory.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasLateFee.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutStartDate.setEnabled(false);
            textInputLayoutStartTime.setEnabled(false);
            textInputLayoutEndDate.setEnabled(false);
            textInputLayoutEndTime.setEnabled(false);

            textInputLayoutTotalPreTax.setEnabled(false);
            textInputLayoutTaxTitle.setEnabled(false);
            textInputLayoutTaxRate.setEnabled(false);
            textInputLayoutLateFee.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextStartDate.setEnabled(false);
            editTextStartTime.setEnabled(false);
            editTextEndDate.setEnabled(false);
            editTextEndTime.setEnabled(false);

            editTextTotalPreTax.setEnabled(false);
            editTextTaxTitle.setEnabled(false);
            editTextTaxRate.setEnabled(false);
            editTextLateFee.setEnabled(false);

            AnimationHelper.collapse(buttonSelectFeeFor);
            buttonSelectFeeFor.setEnabled(false);
            buttonCloseFee.setEnabled(false);

            spinnerFeeType.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!title.equalsIgnoreCase("")) {
            editTextTitle.setText(title);
        }

        if (!description.equalsIgnoreCase("")) {
            editTextDescription.setText(description);
        }

        if (!feeStartDate.equalsIgnoreCase("")) {
            editTextStartDate.setText(feeStartDate);
        }

        if (!feeStartTime.equalsIgnoreCase("")) {
            editTextStartTime.setText(feeStartTime);
        }

        if (!feeEndDate.equalsIgnoreCase("")) {
            editTextEndDate.setText(feeEndDate);
        }

        if (!feeEndTime.equalsIgnoreCase("")) {
            editTextEndTime.setText(feeEndTime);
        }

        if(receiverSelected){
            AnimationHelper.expand(linearLayoutMainFeeFor);
            textViewFeeFor.setVisibility(VISIBLE);
            buttonSelectFeeFor.setText("Change fee for");
        }else{
            AnimationHelper.collapse(linearLayoutMainFeeFor);
            textViewFeeFor.setVisibility(GONE);
            buttonSelectFeeFor.setText("Select fee for");
        }

        if(isClosed > 0){
            cardViewCloseFee.setVisibility(GONE);
            buttonCloseFee.setEnabled(false);
        }

        if(isCompulsory > 0){
            checkBoxIsCompulsory.setChecked(true);
        }else{
            checkBoxIsCompulsory.setChecked(false);
        }

        if(hasLateFee > 0){
            checkBoxHasLateFee.setChecked(true);
            textViewPostLateFeeTaxCost.setVisibility(View.VISIBLE);
            textViewPostLateFeeTotalPostTax.setVisibility(View.VISIBLE);

            textInputLayoutLateFee.setVisibility(View.VISIBLE);
            editTextLateFee.setVisibility(View.VISIBLE);
        }else{
            checkBoxHasLateFee.setChecked(false);
            textViewPostLateFeeTaxCost.setVisibility(View.GONE);
            textViewPostLateFeeTotalPostTax.setVisibility(View.GONE);

            textInputLayoutLateFee.setVisibility(View.GONE);
            editTextLateFee.setVisibility(View.GONE);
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

        if(editTextLateFee.getText().toString().isEmpty() ||
                Double.parseDouble(editTextLateFee.getText().toString()) == 0){
            editTextLateFee.setText(String.valueOf(lateFee));
        }

        textViewTaxCost.setText("Total tax cost - "+String.valueOf(taxAmount)+" ₹");
        textViewTotalPostTax.setText("Total post tax cost - "+String.valueOf(totalPostTax)+" ₹");
        textViewPostLateFeeTaxCost.setText("Total tax cost (Post late fee) - "+String.valueOf(taxCostPostLateFee)+" ₹");
        textViewPostLateFeeTotalPostTax.setText("Total post tax cost (Post late fee) - "+String.valueOf(totalPostLateFee)+" ₹");

        if (!numberOfStudents.equalsIgnoreCase("")) {
            textViewTotalStudents.setText(numberOfStudents);
        }

        if (!numberOfPaidStudents.equalsIgnoreCase("")) {
            textViewTotalPaidStudents.setText(numberOfPaidStudents);
        }

        textViewTotalPendingStudents.setText(numberOfUnPaidStudents);

        if(isOverDue > 0){
            textViewTagTotalPendingStudents.setText("Total overdue students - ");
        }else{
            textViewTagTotalPendingStudents.setText("Total pending students - ");
        }

        switch(feeType){
            case "fee_school":{
                spinnerFeeType.setSelection(0);
                linearLayoutMainFeeFor.setVisibility(GONE);
                buttonSelectFeeFor.setVisibility(GONE);
                textViewFeeFor.setVisibility(GONE);
            }break;

            case "fee_class":{
                spinnerFeeType.setSelection(1);
                linearLayoutMainFeeFor.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(VISIBLE);
                textViewFeeFor.setVisibility(VISIBLE);
            }break;

            case "fee_division":{
                spinnerFeeType.setSelection(2);
                linearLayoutMainFeeFor.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(VISIBLE);
                textViewFeeFor.setVisibility(VISIBLE);
            }break;

            case "fee_student":{
                spinnerFeeType.setSelection(3);
                linearLayoutMainFeeFor.setVisibility(VISIBLE);
                buttonSelectFeeFor.setVisibility(VISIBLE);
                textViewFeeFor.setVisibility(VISIBLE);
            }break;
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

        if(receiverSelected){
            if(receiverHasImage > 0){
                relativeLayoutOuterCircleImageViewFeeFor.setVisibility(View.VISIBLE);
                circleImageViewPicFeeFor.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewFeeFor.setVisibility(View.GONE);
                textViewAbbFeeFor.setVisibility(View.GONE);

                if (receiverImageLink != null) {
                    if (receiverImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(receiverImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicFeeFor);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(receiverImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicFeeFor);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicFeeFor.getContext()).clear(
                            circleImageViewPicFeeFor.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicFeeFor.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicFeeFor.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(receiverUserSubAccountType)));
                circleImageViewPicFeeFor.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewFeeFor.setVisibility(View.GONE);
                circleImageViewPicFeeFor.setVisibility(View.GONE);

                relativeLayoutInnerTextViewFeeFor.setVisibility(View.VISIBLE);
                textViewAbbFeeFor.setVisibility(View.VISIBLE);

                textViewAbbFeeFor.setText(receiverAbb);
                textViewAbbFeeFor.setTypeface(mTypefaceHeading);
                textViewAbbFeeFor.setTextColor(ContextCompat.getColor(textViewAbbFeeFor.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewFeeFor.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewFeeFor.getContext(),
                        CircleProvider.ColorDark(receiverUserSubAccountType)));
                textViewAbbFeeFor.setBackground(ContextCompat.getDrawable(textViewAbbFeeFor.getContext(),
                        CircleProvider.ColorPrimary(receiverUserSubAccountType)));
            }

            textViewFeeForTitle.setText(receiverName);
            textViewFeeForTitle.setTypeface(mTypefaceHeading);
            textViewFeeForTitle.setTextColor(ContextCompat.getColor(textViewFeeForTitle.getContext(),
                    ColorProvider.ColorPrimary(receiverUserSubAccountType)));

            textViewFeeForDescription.setText(receiverDescription);
            textViewFeeForDescription.setTypeface(mTypefaceSubHeading);
            textViewFeeForDescription.setTextColor(ContextCompat.getColor(textViewFeeForDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));
        }
    }
}
