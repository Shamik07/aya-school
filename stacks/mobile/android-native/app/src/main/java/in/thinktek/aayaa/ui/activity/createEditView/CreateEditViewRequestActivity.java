package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.HR_CREATE_UPDATE_HR_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.HR_GET_INDIVIDUAL_HR_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.HR_REPLY_HR_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.LEAVES_CREATE_UPDATE_HR_LEAVE_APPLICATION_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.LEAVES_GET_INDIVIDUAL_HR_LEAVE_APPLICATION_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.LEAVES_REPLY_HR_LEAVE_APPLICATION_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_CREATE_UPDATE_CLASS_TEACHER_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_CREATE_UPDATE_PRINCIPAL_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_CREATE_UPDATE_SUPERVISOR_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_GET_INDIVIDUAL_CLASS_TEACHER_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_GET_INDIVIDUAL_PRINCIPAL_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_GET_INDIVIDUAL_SUPERVISOR_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_REPLY_CLASS_TEACHER_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_REPLY_PRINCIPAL_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.REQUEST_REPLY_SUPERVISOR_REQUEST;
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

import android.app.DatePickerDialog;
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
import android.widget.DatePicker;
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
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.request.IndividualRequestModel;
import in.thinktek.aayaa.model.individual.request.IndividualRequestObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class CreateEditViewRequestActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewRequestActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false;
    private String type = "create",activityTitle = "Create a principal request";
    private ProgressDialog progressDialog;
    int requestId = 0,isCreator = 1,createdByUserHasImage = 0;
    String createdByDate = "", createdByDateTag = "",createdByUserName = "",createdByUserImageLink = "",
            createdByUserAbb = "", createdByUserSubAccountType = "";
    
    int isReplied = 0, isApproved = 0,repliedByUserHasImage = 0,isLeaveApplication = 0;

    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutTitle;
    private TextInputEditText textInputEditTextTitle;
    private TextInputLayout textInputLayoutDescription;
    private TextInputEditText textInputEditTextDescription;
    private CheckBox checkBoxIsLeaveApplication;
    private LinearLayout linearLayoutMainLeaveApplication;
    private TextInputLayout textInputLayoutStartDate;
    private TextInputEditText textInputEditTextStartDate;
    private TextInputLayout textInputLayoutEndDate;
    private TextInputEditText textInputEditTextEndDate;


    private CardView cardViewReply;
    private TextView textViewReplyTag;
    private LinearLayout linearLayoutMainReply;
    private TextInputLayout textInputLayoutReplyTitle;
    private TextInputEditText textInputEditTextReplyTitle;
    private TextInputLayout textInputLayoutReplyDescription;
    private TextInputEditText textInputEditTextReplyDescription;
    Button buttonReply;

    private CardView cardViewCreatedBy;
    private LinearLayout linearLayoutMainCreatedBy;
    private RelativeLayout relativeLayoutImageMainCreatedBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;

    private CardView cardViewRepliedBy;
    private LinearLayout linearLayoutMainRepliedBy;
    private RelativeLayout relativeLayoutImageMainRepliedBy, relativeLayoutOuterCircleImageViewRepliedBy,
            relativeLayoutInnerTextViewRepliedBy;
    private CircleImageView circleImageViewPicRepliedBy;
    private TextView textViewRepliedByTitle, textViewAbbRepliedBy, textViewRepliedByName,
            textViewRepliedByDate, textViewRepliedByDateTag;
    
    String requestType = "",requestTitle = "",requestDescription = "",leaveStartDate = "",
            leaveEndDate = "",replyTitle = "",replyDescription = "",repliedByUserName = "",
            repliedByUserImageLink = "",repliedByUserAbb = "",repliedByUserSubAccountType = "",
            repliedByDate = "", repliedByDateTag = "";

    int startYear,startMonth,startDay;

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

        setContentView(R.layout.activity_create_edit_view_request);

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
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        textInputEditTextTitle = findViewById(R.id.text_input_edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        textInputEditTextDescription = findViewById(R.id.text_input_edit_text_description);
        checkBoxIsLeaveApplication = findViewById(R.id.check_box_is_leave_application);
        linearLayoutMainLeaveApplication = findViewById(R.id.linear_layout_main_leave_application);
        textInputLayoutStartDate = findViewById(R.id.text_input_layout_start_date);
        textInputEditTextStartDate = findViewById(R.id.text_input_edit_text_start_date);
        textInputLayoutEndDate = findViewById(R.id.text_input_layout_end_date);
        textInputEditTextEndDate = findViewById(R.id.text_input_edit_text_end_date);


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

        
        cardViewReply = findViewById(R.id.card_view_reply);
        textViewReplyTag = findViewById(R.id.text_view_reply_tag);
        linearLayoutMainReply = findViewById(R.id.linear_layout_main_reply);
        textInputLayoutReplyTitle = findViewById(R.id.text_input_layout_reply_title);
        textInputEditTextReplyTitle = findViewById(R.id.text_input_edit_text_reply_title);
        textInputLayoutReplyDescription = findViewById(R.id.text_input_layout_reply_description);
        textInputEditTextReplyDescription = findViewById(R.id.text_input_edit_text_reply_description);
        buttonReply = findViewById(R.id.button_reply);


        cardViewRepliedBy = findViewById(R.id.card_view_replied_by);
        textViewRepliedByTitle = findViewById(R.id.text_view_replied_by_title);
        linearLayoutMainRepliedBy = findViewById(R.id.linear_layout_main_replied_by);
        relativeLayoutImageMainRepliedBy = findViewById(R.id.relative_layout_image_main_replied_by);
        relativeLayoutOuterCircleImageViewRepliedBy = findViewById(R.id.relative_layout_outer_circle_image_view_replied_by);
        circleImageViewPicRepliedBy = findViewById(R.id.circle_image_view_pic_replied_by);
        relativeLayoutInnerTextViewRepliedBy = findViewById(R.id.relative_layout_inner_text_view_replied_by);
        textViewAbbRepliedBy = findViewById(R.id.text_view_abb_replied_by);
        textViewRepliedByName = findViewById(R.id.text_view_replied_by_name);
        textViewRepliedByDate = findViewById(R.id.text_view_replied_by_date);
        textViewRepliedByDateTag = findViewById(R.id.text_view_date_tag);


        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        requestType = getIntent().getStringExtra("request_type");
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


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        textInputEditTextTitle.setTypeface(mTypefaceSubHeading);
        textInputEditTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            textInputEditTextTitle.setHint("Request title");
            textInputEditTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextTitle.setHint("");
            textInputLayoutTitle.setHint("Request title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        textInputEditTextDescription.setTypeface(mTypefaceSubHeading);
        textInputEditTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            textInputEditTextDescription.setHint("Request description");
            textInputEditTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextDescription.setHint("");
            textInputLayoutDescription.setHint("Request description");
        }

        checkBoxIsLeaveApplication.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsLeaveApplication.setTypeface(mTypefaceSubHeading);
        checkBoxIsLeaveApplication.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isLeaveApplication = 1;
                    AnimationHelper.expand(linearLayoutMainLeaveApplication);
                } else {
                    isLeaveApplication = 0;
                    AnimationHelper.collapse(linearLayoutMainLeaveApplication);
                }
            }
        });

        textInputLayoutStartDate.setCounterMaxLength(20);
        textInputLayoutStartDate.setCounterEnabled(true);
        textInputLayoutStartDate.setErrorEnabled(true);
        textInputLayoutStartDate.setTypeface(mTypefaceHeading);

        textInputEditTextStartDate.setTypeface(mTypefaceSubHeading);
        textInputEditTextStartDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStartDate.setHint("");
            textInputEditTextStartDate.setHint("From -");
            textInputEditTextStartDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextStartDate.setHint("");
            textInputLayoutStartDate.setHint("From -");
        }

        textInputEditTextStartDate.setOnClickListener(new View.OnClickListener() {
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

                                textInputEditTextStartDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                leaveStartDate = textInputEditTextStartDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutEndDate.setCounterMaxLength(20);
        textInputLayoutEndDate.setCounterEnabled(true);
        textInputLayoutEndDate.setErrorEnabled(true);
        textInputLayoutEndDate.setTypeface(mTypefaceHeading);

        textInputEditTextEndDate.setTypeface(mTypefaceSubHeading);
        textInputEditTextEndDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEndDate.setHint("");
            textInputEditTextEndDate.setHint("End -");
            textInputEditTextEndDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextEndDate.setHint("");
            textInputLayoutEndDate.setHint("End -");
        }

        textInputEditTextEndDate.setOnClickListener(new View.OnClickListener() {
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

                                textInputEditTextEndDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                leaveEndDate = textInputEditTextEndDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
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


        cardViewReply.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewReplyTag.setTypeface(mTypefaceHeading);
        textViewReplyTag.setTextColor(ContextCompat.getColor(textViewReplyTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textInputLayoutReplyTitle.setCounterEnabled(true);
        textInputLayoutReplyTitle.setErrorEnabled(true);
        textInputLayoutReplyTitle.setCounterMaxLength(150);
        textInputLayoutReplyTitle.setTypeface(mTypefaceHeading);

        textInputEditTextReplyTitle.setTypeface(mTypefaceSubHeading);
        textInputEditTextReplyTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutReplyTitle.setHint("");
            textInputEditTextReplyTitle.setHint("Reply title");
            textInputEditTextReplyTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextReplyTitle.setHint("");
            textInputLayoutReplyTitle.setHint("Reply title");
        }

        textInputLayoutReplyDescription.setCounterEnabled(true);
        textInputLayoutReplyDescription.setErrorEnabled(true);
        textInputLayoutReplyDescription.setCounterMaxLength(500);
        textInputLayoutReplyDescription.setTypeface(mTypefaceHeading);

        textInputEditTextReplyDescription.setTypeface(mTypefaceSubHeading);
        textInputEditTextReplyDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutReplyDescription.setHint("");
            textInputEditTextReplyDescription.setHint("Reply description");
            textInputEditTextReplyDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextReplyDescription.setHint("");
            textInputLayoutReplyDescription.setHint("Reply description");
        }

        buttonReply.setTypeface(mTypefaceHeading);
        buttonReply.setBackgroundColor(ContextCompat.getColor(buttonReply.getContext(), 
                R.color.ColorButtonSelect));
        buttonReply.setTextColor(ContextCompat.getColor(buttonReply.getContext(), 
                R.color.ColorWhite));
        buttonReply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (isReplied > 0) {
                    setSnackbar("Already replied", "alert");
                }else{
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Request approved");
                    builder.setMessage("Do you want to approve this request ?");
                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    isApproved = 0;
                                    sendReply(view.getContext());
                                }
                            });
                    builder.setNeutralButton("Back",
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
                                    isApproved = 1;
                                    sendReply(view.getContext());
                                }
                            });
                    builder.show();
                }
            }
        });
        

        cardViewRepliedBy.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewRepliedByName.setTypeface(mTypefaceHeading);
        textViewRepliedByName.setTextColor(ContextCompat.getColor(textViewRepliedByName.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewRepliedByTitle.setTypeface(mTypefaceSubHeading);
        textViewRepliedByTitle.setTextColor(ContextCompat.getColor(textViewRepliedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewRepliedByDate.setTypeface(mTypefaceSubHeading);
        textViewRepliedByDate.setTextColor(ContextCompat.getColor(textViewRepliedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewRepliedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewRepliedByDateTag.setTextColor(ContextCompat.getColor(textViewRepliedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isCreator > 0){
                    if (changesMade) {
                        if (textInputEditTextTitle.getText().length() > 150) {
                            setSnackbar("Title has to be less than 150 characters", "alert");
                        } else if (textInputEditTextTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Title cannot be blank ", "alert");
                        } else if (textInputEditTextDescription.getText().length() > 500) {
                            setSnackbar("Description has to be less than 500 characters", "alert");
                        } else if (textInputEditTextDescription.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Description cannot be blank ", "alert");
                        } else if (checkBoxIsLeaveApplication.isChecked() && textInputEditTextStartDate.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Please select leave start date", "alert");
                        } else if (checkBoxIsLeaveApplication.isChecked() && textInputEditTextEndDate.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Please select leave end date", "alert");
                        } else {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewRequestActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                if (type.equalsIgnoreCase("create")) {
                                    progressDialog.setTitle("Creating new request");
                                } else {
                                    progressDialog.setTitle("Updating request");
                                }
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                if (checkBoxIsLeaveApplication.isChecked()) {
                                    isLeaveApplication = 1;
                                } else {
                                    isLeaveApplication = 0;
                                }

                                if (checkBoxDelete.isChecked()) {
                                    isDeleted = 1;
                                } else {
                                    isDeleted = 0;
                                }

                                requestTitle = textInputEditTextTitle.getText().toString();
                                requestDescription = textInputEditTextDescription.getText().toString();
                                leaveStartDate = textInputEditTextStartDate.getText().toString();
                                leaveEndDate = textInputEditTextEndDate.getText().toString();

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = "";
                                switch (requestType){
                                    case "principal":{
                                        url = URL_API + REQUEST_CREATE_UPDATE_PRINCIPAL_REQUEST;
                                    }break;

                                    case "supervisor":{
                                        url = URL_API + REQUEST_CREATE_UPDATE_SUPERVISOR_REQUEST;
                                    }break;

                                    case "class_teacher":{
                                        if(isLeaveApplication > 0){
                                            url = URL_API + REQUEST_CREATE_UPDATE_CLASS_TEACHER_REQUEST;
                                            requestType = "student_leave_application";
                                        }else{
                                            url = URL_API + REQUEST_CREATE_UPDATE_CLASS_TEACHER_REQUEST;
                                        }
                                    }break;

                                    case "hr":{
                                        if(isLeaveApplication > 0){
                                            url = URL_API + LEAVES_CREATE_UPDATE_HR_LEAVE_APPLICATION_REQUEST;
                                            requestType = "employee_leave_application";
                                        }else{
                                            url = URL_API + HR_CREATE_UPDATE_HR_REQUEST;
                                        }
                                    }break;

                                    case "employee_leave_application":{
                                        url = URL_API + LEAVES_CREATE_UPDATE_HR_LEAVE_APPLICATION_REQUEST;
                                    }break;

                                    case "student_leave_application":{
                                        url = URL_API + REQUEST_CREATE_UPDATE_CLASS_TEACHER_REQUEST;
                                    }break;
                                }

                                Log.d(TAG, "url " + url);

                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response " + response);
                                            fabSend.setEnabled(true);
                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
                                            String errorMessage;
                                            boolean result;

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
                                                        setSnackbar("Request has been sent", "info");
                                                        progressDialog.dismiss();
                                                        Intent intent = new Intent();
                                                        setResult(RESULT_OK, intent);
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to sent request. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to sent request. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to sent request. Please try again", "alert");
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
                                            params.put("title", requestTitle);
                                            params.put("description", requestDescription);
                                            params.put("is_leave_application", String.valueOf(isLeaveApplication));
                                            params.put("start_date", leaveStartDate);
                                            params.put("end_date", leaveEndDate);
                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("request_id", String.valueOf(requestId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "title " + requestTitle);
                                            Log.d(TAG, "description " + requestDescription);
                                            Log.d(TAG, "is_leave_application " + String.valueOf(isLeaveApplication));
                                            Log.d(TAG, "start_date " + leaveStartDate);
                                            Log.d(TAG, "end_date " + leaveEndDate);
                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "request_id " + String.valueOf(requestId));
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
                                            Log.d(TAG, "Response " + response);
                                            fabSend.setEnabled(true);
                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
                                            String errorMessage;
                                            boolean result;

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
                                                        setSnackbar("Request has been sent", "info");
                                                        progressDialog.dismiss();
                                                        Intent intent = new Intent();
                                                        setResult(RESULT_OK, intent);
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to sent request. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to sent request. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to sent request. Please try again", "alert");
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
                                            params.put("title", requestTitle);
                                            params.put("description", requestDescription);
                                            params.put("is_leave_application", String.valueOf(isLeaveApplication));
                                            params.put("start_date", leaveStartDate);
                                            params.put("end_date", leaveEndDate);
                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("request_id", String.valueOf(requestId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "title " + requestTitle);
                                            Log.d(TAG, "description " + requestDescription);
                                            Log.d(TAG, "is_leave_application " + String.valueOf(isLeaveApplication));
                                            Log.d(TAG, "start_date " + leaveStartDate);
                                            Log.d(TAG, "end_date " + leaveEndDate);
                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "request_id " + String.valueOf(requestId));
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
                    }
                }else{
                    finish();
                }
            }
        });

        fabEdit.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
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


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            switch (requestType){
                case "my_principal_requests":
                case "principal":{
                    activityTitle = getString(R.string.create_principal_request);
                    requestType = "principal";
                    checkBoxIsLeaveApplication.setVisibility(GONE);
                }break;

                case "my_supervisor_requests":
                case "supervisor":{
                    activityTitle = "Create a supervisor request";
                    requestType = "supervisor";
                    checkBoxIsLeaveApplication.setVisibility(GONE);
                }break;

                case "my_class_teacher_requests":
                case "class_teacher":{
                    activityTitle = "Create a class teacher request";
                    requestType = "class_teacher";
                    checkBoxIsLeaveApplication.setVisibility(VISIBLE);
                }break;

                case "school_hr_requests":
                case "my_hr_requests":
                case "hr":{
                    activityTitle = "Create a HR request";
                    requestType = "hr";
                    checkBoxIsLeaveApplication.setVisibility(GONE);
                }break;

                case "my_employee_leave_applications":
                case "employee_leave_application":{
                    activityTitle = "Create a leave application";
                    requestType = "employee_leave_application";
                    checkBoxIsLeaveApplication.setVisibility(VISIBLE);
                }break;

                case "my_student_leave_applications":
                case "student_leave_application":{
                    activityTitle = "Create a leave application";
                    requestType = "student_leave_application";
                    checkBoxIsLeaveApplication.setVisibility(GONE);
                }break;

                default:{
                    activityTitle = "Create a request";
                    requestType = "class_teacher";
                    checkBoxIsLeaveApplication.setVisibility(GONE);
                }break;
            }
        } else {
            /*Get individual request*/
            requestId = getIntent().getIntExtra("request_id", 0);
            activityTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + activityTitle;
            if (requestId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewRequestActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching request details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = "";
                switch (requestType){
                    case "my_principal_requests":
                    case "principal":{
                        url = URL_API + REQUEST_GET_INDIVIDUAL_PRINCIPAL_REQUEST;
                        checkBoxIsLeaveApplication.setVisibility(GONE);
                    }break;

                    case "my_supervisor_requests":
                    case "supervisor":{
                        url = URL_API + REQUEST_GET_INDIVIDUAL_SUPERVISOR_REQUEST;
                        checkBoxIsLeaveApplication.setVisibility(GONE);
                    }break;

                    case "my_class_teacher_requests":
                    case "class_teacher":{
                        url = URL_API + REQUEST_GET_INDIVIDUAL_CLASS_TEACHER_REQUEST;
                        checkBoxIsLeaveApplication.setVisibility(VISIBLE);
                    }break;

                    case "school_hr_requests":
                    case "my_hr_requests":
                    case "hr":{
                        url = URL_API + HR_GET_INDIVIDUAL_HR_REQUEST;
                        checkBoxIsLeaveApplication.setVisibility(GONE);
                    }break;

                    case "my_employee_leave_applications":
                    case "employee_leave_application":{
                        url = URL_API + LEAVES_GET_INDIVIDUAL_HR_LEAVE_APPLICATION_REQUEST;
                        checkBoxIsLeaveApplication.setVisibility(VISIBLE);
                    }break;

                    case "my_student_leave_applications":
                    case "student_leave_application":{
                        url = URL_API + REQUEST_GET_INDIVIDUAL_CLASS_TEACHER_REQUEST;
                        checkBoxIsLeaveApplication.setVisibility(VISIBLE);
                    }break;
                }
                Log.d(TAG, "url "+ url);

                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response "+ response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get request details. Please try again", "info");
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

                            params.put("request_id", String.valueOf(requestId));
                            Log.d(TAG, "request_id " + String.valueOf(requestId));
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
                            Log.d(TAG, "Response "+ response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get request details. Please try again", "info");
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

                            params.put("request_id", String.valueOf(requestId));
                            Log.d(TAG, "request_id " + String.valueOf(requestId));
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

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 15){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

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
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if(isCreator > 0){
                        if(type.equalsIgnoreCase("create")){
                            fabEdit.setVisibility(GONE);
                        }else{
                            fabEdit.setVisibility(VISIBLE);
                        }
                    }else{
                        fabEdit.setVisibility(GONE);
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void sendReply(Context context){
        if (textInputEditTextReplyTitle.getText().length() > 150) {
            setSnackbar("Reply title has to be less than 150 characters", "alert");
        } else if (textInputEditTextReplyTitle.getText().toString().equalsIgnoreCase("")) {
            setSnackbar("Reply title cannot be blank ", "alert");
        } else if (textInputEditTextReplyDescription.getText().length() > 500) {
            setSnackbar("Reply description has to be less than 500 characters", "alert");
        } else if (textInputEditTextReplyDescription.getText().toString().equalsIgnoreCase("")) {
            setSnackbar("Reply description cannot be blank ", "alert");
        }else{
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Replying ....");
            progressDialog.setTitle("Reply request");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            buttonReply.setEnabled(false);

            replyTitle = textInputEditTextReplyTitle.getText().toString();
            replyDescription = textInputEditTextReplyDescription.getText().toString();

            String url = "";

            switch (requestType){
                case "principal":{
                    url = URL_API + REQUEST_REPLY_PRINCIPAL_REQUEST;
                }break;

                case "supervisor":{
                    url = URL_API + REQUEST_REPLY_SUPERVISOR_REQUEST;
                }break;

                case "class_teacher":{
                    url = URL_API + REQUEST_REPLY_CLASS_TEACHER_REQUEST;
                }break;

                case "hr":{
                    url = URL_API + HR_REPLY_HR_REQUEST;
                }break;

                case "employee_leave_application":{
                    url = URL_API + LEAVES_REPLY_HR_LEAVE_APPLICATION_REQUEST;
                }break;

                case "student_leave_application":{
                    url = URL_API + REQUEST_REPLY_CLASS_TEACHER_REQUEST;
                }break;
            }

            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if(IS_COMPRESSED > 0){
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response url " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error, result;
                        String errorMessage;
                        buttonReply.setEnabled(true);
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
                                    setSnackbar("Request replied !", "confirm");
                                    progressDialog.dismiss();
                                    finish();
                                }else{
                                    setSnackbar("Unable to reply to request. Please try again", "alert");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to reply to request. Please try again", "alert");
                            progressDialog.dismiss();
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonReply.setEnabled(true);
                        setSnackbar("Unable to reply to request. Please try again", "alert");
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

                        params.put("request_id", String.valueOf(requestId));
                        params.put("is_approved", String.valueOf(isApproved));
                        params.put("reply_title", requestTitle);
                        params.put("reply_description", requestDescription);

                        Log.d(TAG, "request_id " + String.valueOf(requestId));
                        Log.d(TAG, "is_approved " + String.valueOf(isApproved));
                        Log.d(TAG, "reply_title " + requestTitle);
                        Log.d(TAG, "reply_description " + requestDescription);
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
                        Log.d(TAG, "Response url " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error, result;
                        String errorMessage;
                        buttonReply.setEnabled(true);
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
                                    setSnackbar("Request replied !", "confirm");
                                    progressDialog.dismiss();
                                    finish();
                                }else{
                                    setSnackbar("Unable to reply to request. Please try again", "alert");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to reply to request. Please try again", "alert");
                            progressDialog.dismiss();
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonReply.setEnabled(true);
                        setSnackbar("Unable to reply to request. Please try again", "alert");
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

                        params.put("request_id", String.valueOf(requestId));
                        params.put("is_approved", String.valueOf(isApproved));
                        params.put("reply_title", requestTitle);
                        params.put("reply_description", requestDescription);

                        Log.d(TAG, "request_id " + String.valueOf(requestId));
                        Log.d(TAG, "is_approved " + String.valueOf(isApproved));
                        Log.d(TAG, "reply_title " + requestTitle);
                        Log.d(TAG, "reply_description " + requestDescription);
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
    }

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualRequestModel individualRequestModel;

        if (!response.isEmpty()) {
            IndividualRequestObjectModel individualRequestObjectModel = mGson.fromJson(response, IndividualRequestObjectModel.class);
            error = individualRequestObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get request details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualRequestModel = individualRequestObjectModel.getIndividualRequestModel();
                if (individualRequestModel != null) {
                    /*Set model variables and call setView*/
                    requestId = individualRequestModel.getRequestId();
                    requestType = individualRequestModel.getRequestType();

                    requestTitle = individualRequestModel.getRequestTitle();
                    requestDescription = individualRequestModel.getRequestDescription();
                    isLeaveApplication = individualRequestModel.getIsLeaveApplication();
                    leaveStartDate = individualRequestModel.getLeaveStartDate();
                    leaveEndDate = individualRequestModel.getLeaveEndDate();

                    createdByUserName = individualRequestModel.getCreatedByUserName();
                    createdByUserHasImage = individualRequestModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualRequestModel.getCreatedByUserImageLink();
                    createdByUserAbb = individualRequestModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualRequestModel.getCreatedByUserSubAccountType();
                    createdByDate = individualRequestModel.getCreatedByDate();
                    createdByDateTag = individualRequestModel.getCreatedByDateTag();

                    isReplied = individualRequestModel.getIsReplied();
                    isApproved = individualRequestModel.getIsApproved();
                    replyTitle = individualRequestModel.getReplyTitle();
                    replyDescription = individualRequestModel.getReplyDescription();

                    repliedByUserName = individualRequestModel.getRepliedByUserName();
                    repliedByUserHasImage = individualRequestModel.getRepliedByUserHasImage();
                    repliedByUserImageLink = individualRequestModel.getRepliedByUserImageLink();
                    repliedByUserAbb = individualRequestModel.getRepliedByUserAbb();
                    repliedByUserSubAccountType = individualRequestModel.getRepliedByUserSubAccountType();
                    repliedByDate = individualRequestModel.getRepliedByDate();
                    repliedByDateTag = individualRequestModel.getRepliedByDateTag();
                    isCreator = individualRequestModel.getIsCreator();
                    isDeleted = individualRequestModel.getIsDeleted();

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get request details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get request details. Please try again", "info");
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewDetails.setVisibility(VISIBLE);

            cardViewReply.setVisibility(GONE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            cardViewRepliedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewDetails.setVisibility(VISIBLE);

            if(isCreator > 0){
                if(isReplied > 0){
                    cardViewDelete.setVisibility(GONE);
                }else{
                    cardViewDelete.setVisibility(VISIBLE);
                }
            }else{
                cardViewDelete.setVisibility(GONE);
            }

            if(isReplied > 0){
                if(isCreator > 0){
                    cardViewCreatedBy.setVisibility(GONE);
                }else{
                    cardViewCreatedBy.setVisibility(VISIBLE);
                }

                cardViewReply.setVisibility(VISIBLE);
                cardViewRepliedBy.setVisibility(VISIBLE);
                fabEdit.setVisibility(GONE);

                textInputLayoutReplyTitle.setVisibility(VISIBLE);
                textInputLayoutReplyDescription.setVisibility(VISIBLE);
            }else{
                if(isCreator > 0){
                    cardViewReply.setVisibility(GONE);
                    cardViewRepliedBy.setVisibility(GONE);
                    cardViewCreatedBy.setVisibility(GONE);

                    textInputLayoutReplyTitle.setVisibility(GONE);
                    textInputLayoutReplyDescription.setVisibility(GONE);

                    fabEdit.setVisibility(VISIBLE);
                }else{
                    cardViewReply.setVisibility(VISIBLE);
                    cardViewCreatedBy.setVisibility(VISIBLE);
                    cardViewRepliedBy.setVisibility(GONE);

                    textInputLayoutReplyTitle.setVisibility(VISIBLE);
                    textInputLayoutReplyDescription.setVisibility(VISIBLE);

                    fabEdit.setVisibility(GONE);
                }
            }
        }

        if (canEdit) {
            if(isReplied > 0){
                checkBoxDelete.setEnabled(false);

                textInputLayoutTitle.setEnabled(false);
                textInputEditTextTitle.setEnabled(false);
                textInputLayoutDescription.setEnabled(false);
                textInputEditTextDescription.setEnabled(false);

                textInputLayoutReplyTitle.setEnabled(false);
                textInputEditTextReplyTitle.setEnabled(false);
                textInputLayoutReplyDescription.setEnabled(false);
                textInputEditTextReplyDescription.setEnabled(false);
                buttonReply.setEnabled(false);

                textInputLayoutStartDate.setEnabled(false);
                textInputEditTextStartDate.setEnabled(false);
                textInputLayoutEndDate.setEnabled(false);
                textInputEditTextEndDate.setEnabled(false);

                checkBoxIsLeaveApplication.setEnabled(false);
            }else{
                if(isCreator > 0){
                    checkBoxDelete.setEnabled(true);

                    textInputLayoutTitle.setEnabled(true);
                    textInputEditTextTitle.setEnabled(true);
                    textInputLayoutDescription.setEnabled(true);
                    textInputEditTextDescription.setEnabled(true);

                    textInputLayoutReplyTitle.setEnabled(false);
                    textInputEditTextReplyTitle.setEnabled(false);
                    textInputLayoutReplyDescription.setEnabled(false);
                    textInputEditTextReplyDescription.setEnabled(false);
                    buttonReply.setEnabled(false);

                    textInputLayoutStartDate.setEnabled(true);
                    textInputEditTextStartDate.setEnabled(true);
                    textInputLayoutEndDate.setEnabled(true);
                    textInputEditTextEndDate.setEnabled(true);

                    if (type.equalsIgnoreCase("create")) {
                        checkBoxIsLeaveApplication.setEnabled(true);
                    }else{
                        checkBoxIsLeaveApplication.setEnabled(false);
                    }
                }else{
                    checkBoxDelete.setEnabled(false);

                    textInputLayoutTitle.setEnabled(false);
                    textInputEditTextTitle.setEnabled(false);
                    textInputLayoutDescription.setEnabled(false);
                    textInputEditTextDescription.setEnabled(false);

                    textInputLayoutStartDate.setEnabled(false);
                    textInputEditTextStartDate.setEnabled(false);
                    textInputLayoutEndDate.setEnabled(false);
                    textInputEditTextEndDate.setEnabled(false);

                    checkBoxIsLeaveApplication.setEnabled(false);

                    textInputLayoutReplyTitle.setEnabled(true);
                    textInputEditTextReplyTitle.setEnabled(true);
                    textInputLayoutReplyDescription.setEnabled(true);
                    textInputEditTextReplyDescription.setEnabled(true);
                    buttonReply.setEnabled(true);
                }
            }
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxDelete.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputEditTextTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputEditTextDescription.setEnabled(false);
            
            textInputLayoutStartDate.setEnabled(false);
            textInputEditTextStartDate.setEnabled(false);
            textInputLayoutEndDate.setEnabled(false);
            textInputEditTextEndDate.setEnabled(false);

            checkBoxIsLeaveApplication.setEnabled(false);

            if(isCreator > 0){
                textInputLayoutReplyTitle.setEnabled(false);
                textInputEditTextReplyTitle.setEnabled(false);
                textInputLayoutReplyDescription.setEnabled(false);
                textInputEditTextReplyDescription.setEnabled(false);
                buttonReply.setEnabled(false);
            }else{
                if(isReplied > 0){
                    textInputLayoutReplyTitle.setEnabled(false);
                    textInputEditTextReplyTitle.setEnabled(false);
                    textInputLayoutReplyDescription.setEnabled(false);
                    textInputEditTextReplyDescription.setEnabled(false);
                    buttonReply.setEnabled(false);
                }else{
                    textInputLayoutReplyTitle.setEnabled(true);
                    textInputEditTextReplyTitle.setEnabled(true);
                    textInputLayoutReplyDescription.setEnabled(true);
                    textInputEditTextReplyDescription.setEnabled(true);
                    buttonReply.setEnabled(true);
                }
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 15){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (!requestTitle.equalsIgnoreCase("")) {
            textInputEditTextTitle.setText(requestTitle);
        }

        if (!requestDescription.equalsIgnoreCase("")) {
            textInputEditTextDescription.setText(requestDescription);
        }

        if (!leaveStartDate.equalsIgnoreCase("")) {
            textInputEditTextStartDate.setText(leaveStartDate);
        }

        if (!leaveEndDate.equalsIgnoreCase("")) {
            textInputEditTextEndDate.setText(leaveEndDate);
        }

        if (!replyTitle.equalsIgnoreCase("")) {
            textInputEditTextReplyTitle.setText(replyTitle);
        }

        if (!replyDescription.equalsIgnoreCase("")) {
            textInputEditTextReplyDescription.setText(replyDescription);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(isLeaveApplication > 0){
            checkBoxIsLeaveApplication.setVisibility(VISIBLE);
            checkBoxIsLeaveApplication.setChecked(true);
            AnimationHelper.expand(linearLayoutMainLeaveApplication);
        }else{
            /*if(isCreator == 0){
                checkBoxIsLeaveApplication.setVisibility(GONE);
            }else{
                checkBoxIsLeaveApplication.setVisibility(VISIBLE);
            }*/
            checkBoxIsLeaveApplication.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainLeaveApplication);
        }

        if(isReplied > 0){
            if(isApproved > 0){
                buttonReply.setText("Approved");
                buttonReply.setBackgroundColor(ContextCompat.getColor(buttonReply.getContext(),
                        R.color.GuestColorAccent));
            }else{
                buttonReply.setText("Rejected");
                buttonReply.setBackgroundColor(ContextCompat.getColor(buttonReply.getContext(),
                        R.color.ColorRed));
            }
        }else{
            if(isCreator > 0){
                buttonReply.setText("Pending");
                buttonReply.setBackgroundColor(ContextCompat.getColor(buttonReply.getContext(),
                        R.color.ColorWarning));
            }else{
                buttonReply.setText("Reply");
                buttonReply.setBackgroundColor(ContextCompat.getColor(buttonReply.getContext(),
                        R.color.ColorButtonSelect));
            }
        }

        if(createdByUserHasImage > 0){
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(createdByUserSubAccountType)));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByUserAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }
        
        textViewCreatedByName.setText(createdByUserName);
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


        if(repliedByUserHasImage > 0){
            relativeLayoutOuterCircleImageViewRepliedBy.setVisibility(View.VISIBLE);
            circleImageViewPicRepliedBy.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewRepliedBy.setVisibility(View.GONE);
            textViewAbbRepliedBy.setVisibility(View.GONE);

            if (repliedByUserImageLink != null) {
                if (repliedByUserImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(repliedByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicRepliedBy);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(repliedByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicRepliedBy);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicRepliedBy.getContext()).clear(
                        circleImageViewPicRepliedBy.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicRepliedBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicRepliedBy.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(repliedByUserSubAccountType)));
            circleImageViewPicRepliedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewRepliedBy.setVisibility(View.GONE);
            circleImageViewPicRepliedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewRepliedBy.setVisibility(View.VISIBLE);
            textViewAbbRepliedBy.setVisibility(View.VISIBLE);

            textViewAbbRepliedBy.setText(repliedByUserAbb);
            textViewAbbRepliedBy.setTypeface(mTypefaceHeading);
            textViewAbbRepliedBy.setTextColor(ContextCompat.getColor(textViewAbbRepliedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewRepliedBy.setBackground(ContextCompat.getDrawable(
                    relativeLayoutInnerTextViewRepliedBy.getContext(),
                    CircleProvider.ColorDark(repliedByUserSubAccountType)));
            textViewAbbRepliedBy.setBackground(ContextCompat.getDrawable(textViewAbbRepliedBy.getContext(),
                    CircleProvider.ColorPrimary(repliedByUserSubAccountType)));
        }

        textViewRepliedByName.setText(repliedByUserName);
        textViewRepliedByName.setTypeface(mTypefaceHeading);
        textViewRepliedByName.setTextColor(ContextCompat.getColor(textViewRepliedByName.getContext(),
                ColorProvider.ColorPrimary(repliedByUserSubAccountType)));

        textViewRepliedByTitle.setText("Replied by - ");
        textViewRepliedByTitle.setTypeface(mTypefaceSubHeading);
        textViewRepliedByTitle.setTextColor(ContextCompat.getColor(textViewRepliedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewRepliedByDateTag.setText(repliedByDateTag);
        textViewRepliedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewRepliedByDateTag.setTextColor(ContextCompat.getColor(textViewRepliedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewRepliedByDate.setText(repliedByDate);
        textViewRepliedByDate.setTypeface(mTypefaceSubHeading);
        textViewRepliedByDate.setTextColor(ContextCompat.getColor(textViewRepliedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
