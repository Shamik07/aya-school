package in.thinktek.aayaa.ui.activity.createEditView.examSection;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAM_COACH_CREATE_UPDATE_NOTIFICATION_EXAM_COACH;
import static in.thinktek.aayaa.tools.AppConstants.EXAM_COACH_GET_INDIVIDUAL_EXAM_COACH_NOTIFICATION;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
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
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;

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

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamCoachNotificationModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualExamCoachNotificationObjectModel;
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

public class CreateEditViewExamCoachNotificationActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewExamCoachNotificationActivity.class.getSimpleName();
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
    private boolean changesMade = false, canEdit = false,examSelected = false;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String notificationTitle = "";
    int examCoachNotificationId = 0,isCreator = 1,createdByUserHasImage = 0,notificationSent = 0, examId = 0;
    String createdByDateCreated = "", createdByDateModified = "",createdByUserName = "",createdByUserImageLink = "",
            createdByUserAbb = "", createdByUserSubAccountType = "";

    private static final int REQUEST_SELECT_EXAM = 8447;

    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutTitle;
    private EditText editTextTitle;

    private CardView cardViewNotificationDateTime;
    private TextView textViewNotificationDateTimeTag;
    private LinearLayout linearLayoutNotificationDateTime;
    private TextInputLayout textInputLayoutNotificationDate;
    private EditText editTextNotificationDate;
    private TextInputLayout textInputLayoutNotificationTime;
    private EditText editTextNotificationTime;

    private CardView cardViewExam;
    private LinearLayout linearLayoutExam;
    private TextView textViewExamTag;
    private LinearLayout linearLayoutMainExam;
    private RelativeLayout relativeLayoutImageMainExam;
    private RelativeLayout relativeLayoutOuterCircleImageViewExam;
    private CircleImageView circleImageViewPicExam;
    private RelativeLayout relativeLayoutInnerTextViewExam;
    private TextView textViewAbbExam;
    private TextView textViewExamTitle;
    private TextView textViewExamDescription;
    private Button buttonSelectExam;

    private CardView cardViewExceptional;
    private LinearLayout linearLayoutExceptional;
    private TextView textViewExceptionalTag;
    private TextInputLayout textInputLayoutExceptional;
    private EditText editTextExceptional;

    private CardView cardViewHigh;
    private LinearLayout linearLayoutHigh;
    private TextView textViewHighTag;
    private TextInputLayout textInputLayoutHigh;
    private EditText editTextHigh;

    private CardView cardViewAboveAverage;
    private LinearLayout linearLayoutAboveAverage;
    private TextView textViewAboveAverageTag;
    private TextInputLayout textInputLayoutAboveAverage;
    private EditText editTextAboveAverage;

    private CardView cardViewAverage;
    private LinearLayout linearLayoutAverage;
    private TextView textViewAverageTag;
    private TextInputLayout textInputLayoutAverage;
    private EditText editTextAverage;

    private CardView cardViewBelowAverage;
    private LinearLayout linearLayoutBelowAverage;
    private TextView textViewBelowAverageTag;
    private TextInputLayout textInputLayoutBelowAverage;
    private EditText editTextBelowAverage;

    private CardView cardViewLow;
    private LinearLayout linearLayoutLow;
    private TextView textViewLowTag;
    private TextInputLayout textInputLayoutLow;
    private EditText editTextLow;

    private CardView cardViewCreatedBy;
    private LinearLayout linearLayoutMainCreatedBy;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;

    String notificationDate = "",notificationTime = "",notificationMessageExceptional = "",notificationMessageHigh = "",
            notificationMessageAboveAverage = "",notificationMessageAverage = "",notificationMessageBelowAverage = "",
            notificationMessageLow = "",examAbb = "", examName = "", examImageLink = "", examDescription = "";
    int examHasImage = 0;

    int startYear,startMonth,startDay, hour, minute;
    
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

        setContentView(R.layout.activity_create_edit_view_exam_coach_notification);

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
        editTextTitle = findViewById(R.id.edit_text_title);


        cardViewNotificationDateTime = findViewById(R.id.card_view_notification_date_time);
        textViewNotificationDateTimeTag = findViewById(R.id.text_view_notification_date_time_tag);
        linearLayoutNotificationDateTime = findViewById(R.id.linear_layout_notification_date_time);
        textInputLayoutNotificationDate = findViewById(R.id.text_input_layout_notification_date);
        editTextNotificationDate = findViewById(R.id.edit_text_notification_date);
        textInputLayoutNotificationTime = findViewById(R.id.text_input_layout_notification_time);
        editTextNotificationTime = findViewById(R.id.edit_text_notification_time);


        cardViewExam = findViewById(R.id.card_view_exam_for);
        linearLayoutExam = findViewById(R.id.linear_layout_exam_for);
        textViewExamTag = findViewById(R.id.text_view_exam_for_tag);
        linearLayoutMainExam = findViewById(R.id.linear_layout_main_exam_for);
        relativeLayoutImageMainExam = findViewById(R.id.relative_layout_image_main_exam_for);
        relativeLayoutOuterCircleImageViewExam = findViewById(R.id.relative_layout_outer_circle_image_view_exam_for);
        circleImageViewPicExam = findViewById(R.id.circle_image_view_pic_exam_for);
        relativeLayoutInnerTextViewExam = findViewById(R.id.relative_layout_inner_text_view_exam_for);
        textViewAbbExam = findViewById(R.id.text_view_abb_exam_for);
        textViewExamTitle = findViewById(R.id.text_view_exam_for_title);
        textViewExamDescription = findViewById(R.id.text_view_description);
        buttonSelectExam = findViewById(R.id.button_select_exam_for);


        cardViewExceptional = findViewById(R.id.card_view_exceptional);
        linearLayoutExceptional = findViewById(R.id.linear_layout_exceptional);
        textViewExceptionalTag = findViewById(R.id.text_view_exceptional_tag);
        textInputLayoutExceptional = findViewById(R.id.text_input_layout_exceptional);
        editTextExceptional = findViewById(R.id.edit_text_exceptional);


        cardViewHigh = findViewById(R.id.card_view_high);
        linearLayoutHigh = findViewById(R.id.linear_layout_high);
        textViewHighTag = findViewById(R.id.text_view_high_tag);
        textInputLayoutHigh = findViewById(R.id.text_input_layout_high);
        editTextHigh = findViewById(R.id.edit_text_high);


        cardViewAboveAverage = findViewById(R.id.card_view_above_average);
        linearLayoutAboveAverage = findViewById(R.id.linear_layout_above_average);
        textViewAboveAverageTag = findViewById(R.id.text_view_above_average_tag);
        textInputLayoutAboveAverage = findViewById(R.id.text_input_layout_above_average);
        editTextAboveAverage = findViewById(R.id.edit_text_above_average);


        cardViewAverage = findViewById(R.id.card_view_average);
        linearLayoutAverage = findViewById(R.id.linear_layout_average);
        textViewAverageTag = findViewById(R.id.text_view_average_tag);
        textInputLayoutAverage = findViewById(R.id.text_input_layout_average);
        editTextAverage = findViewById(R.id.edit_text_average);


        cardViewBelowAverage = findViewById(R.id.card_view_below_average);
        linearLayoutBelowAverage = findViewById(R.id.linear_layout_below_average);
        textViewBelowAverageTag = findViewById(R.id.text_view_below_average_tag);
        textInputLayoutBelowAverage = findViewById(R.id.text_input_layout_below_average);
        editTextBelowAverage = findViewById(R.id.edit_text_below_average);


        cardViewLow = findViewById(R.id.card_view_low);
        linearLayoutLow = findViewById(R.id.linear_layout_low);
        textViewLowTag = findViewById(R.id.text_view_low_tag);
        textInputLayoutLow = findViewById(R.id.text_input_layout_low);
        editTextLow = findViewById(R.id.edit_text_low);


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


        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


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

        checkBoxDelete.setText("Delete notification");
        checkBoxDelete.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(250);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Notification title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Notification title");
        }


        cardViewNotificationDateTime.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewNotificationDateTimeTag.setText("Notification date and time -");
        textViewNotificationDateTimeTag.setTypeface(mTypefaceHeading);
        textViewNotificationDateTimeTag.setTextColor(ContextCompat.getColor(textViewNotificationDateTimeTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutNotificationDate.setCounterEnabled(true);
        textInputLayoutNotificationDate.setErrorEnabled(true);
        textInputLayoutNotificationDate.setCounterMaxLength(20);
        textInputLayoutNotificationDate.setTypeface(mTypefaceHeading);

        editTextNotificationDate.setTypeface(mTypefaceSubHeading);
        editTextNotificationDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNotificationDate.setHint("");
            editTextNotificationDate.setHint("Send date -");
            editTextNotificationDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextNotificationDate.setHint("");
            textInputLayoutNotificationDate.setHint("Send date -");
        }

        editTextNotificationDate.setOnClickListener(new View.OnClickListener() {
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

                                editTextNotificationDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                notificationDate = editTextNotificationDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutNotificationTime.setCounterEnabled(true);
        textInputLayoutNotificationTime.setErrorEnabled(true);
        textInputLayoutNotificationTime.setCounterMaxLength(20);
        textInputLayoutNotificationTime.setTypeface(mTypefaceHeading);

        editTextNotificationTime.setTypeface(mTypefaceSubHeading);
        editTextNotificationTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNotificationTime.setHint("");
            editTextNotificationTime.setHint("Send time");
            editTextNotificationTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextNotificationTime.setHint("");
            textInputLayoutNotificationTime.setHint("Send time");
        }

        editTextNotificationTime.setOnClickListener(new View.OnClickListener() {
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
                                    editTextNotificationTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextNotificationTime.setText(hourOfDay + ":" + minute + "");
                                }
                                notificationTime = editTextNotificationTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });


        cardViewExam.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewExamTag.setText("For exam - ");
        textViewExamTag.setTypeface(mTypefaceSubHeading);
        textViewExamTag.setTextColor(ContextCompat.getColor(textViewExamTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewExamTitle.setTypeface(mTypefaceHeading);
        textViewExamTitle.setTextColor(ContextCompat.getColor(textViewExamTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectExam.setTypeface(mTypefaceHeading);
        buttonSelectExam.setBackgroundColor(ContextCompat.getColor(buttonSelectExam.getContext(), R.color.ColorButtonSelect));
        buttonSelectExam.setTextColor(ContextCompat.getColor(buttonSelectExam.getContext(), R.color.ColorWhite));
        buttonSelectExam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    if(USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")){
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select exam");
                        intent.putExtra("select", "exam");
                        intent.putExtra("type", "teacher");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_EXAM);
                    }else{
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select exam");
                        intent.putExtra("select", "exam");
                        intent.putExtra("type", "school");
                        intent.putExtra("id", SCHOOL_ID);
                        startActivityForResult(intent, REQUEST_SELECT_EXAM);
                    }
            }
        });


        cardViewExceptional.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewExceptionalTag.setText("Exceptional - ");
        textViewExceptionalTag.setTypeface(mTypefaceSubHeading);
        textViewExceptionalTag.setTextColor(ContextCompat.getColor(textViewExceptionalTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutExceptional.setCounterEnabled(true);
        textInputLayoutExceptional.setErrorEnabled(true);
        textInputLayoutExceptional.setCounterMaxLength(500);
        textInputLayoutExceptional.setTypeface(mTypefaceHeading);

        editTextExceptional.setTypeface(mTypefaceSubHeading);
        editTextExceptional.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExceptional.setHint("");
            editTextExceptional.setHint("Message for exceptional students");
            editTextExceptional.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextExceptional.setHint("");
            textInputLayoutExceptional.setHint("Message for exceptional students");
        }


        cardViewHigh.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewHighTag.setText("High - ");
        textViewHighTag.setTypeface(mTypefaceSubHeading);
        textViewHighTag.setTextColor(ContextCompat.getColor(textViewHighTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutHigh.setCounterEnabled(true);
        textInputLayoutHigh.setErrorEnabled(true);
        textInputLayoutHigh.setCounterMaxLength(500);
        textInputLayoutHigh.setTypeface(mTypefaceHeading);

        editTextHigh.setTypeface(mTypefaceSubHeading);
        editTextHigh.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutHigh.setHint("");
            editTextHigh.setHint("Message for high students");
            editTextHigh.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextHigh.setHint("");
            textInputLayoutHigh.setHint("Message for high students");
        }


        cardViewAboveAverage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewAboveAverageTag.setText("Above average - ");
        textViewAboveAverageTag.setTypeface(mTypefaceSubHeading);
        textViewAboveAverageTag.setTextColor(ContextCompat.getColor(textViewAboveAverageTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutAboveAverage.setCounterEnabled(true);
        textInputLayoutAboveAverage.setErrorEnabled(true);
        textInputLayoutAboveAverage.setCounterMaxLength(500);
        textInputLayoutAboveAverage.setTypeface(mTypefaceHeading);

        editTextAboveAverage.setTypeface(mTypefaceSubHeading);
        editTextAboveAverage.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAboveAverage.setHint("");
            editTextAboveAverage.setHint("Message for above average students");
            editTextAboveAverage.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAboveAverage.setHint("");
            textInputLayoutAboveAverage.setHint("Message for above average students");
        }


        cardViewAverage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewAverageTag.setText("Average - ");
        textViewAverageTag.setTypeface(mTypefaceSubHeading);
        textViewAverageTag.setTextColor(ContextCompat.getColor(textViewAverageTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutAverage.setCounterEnabled(true);
        textInputLayoutAverage.setErrorEnabled(true);
        textInputLayoutAverage.setCounterMaxLength(500);
        textInputLayoutAverage.setTypeface(mTypefaceHeading);

        editTextAverage.setTypeface(mTypefaceSubHeading);
        editTextAverage.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAverage.setHint("");
            editTextAverage.setHint("Message for average students");
            editTextAverage.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAverage.setHint("");
            textInputLayoutAverage.setHint("Message for average students");
        }


        cardViewBelowAverage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewBelowAverageTag.setText("Below average - ");
        textViewBelowAverageTag.setTypeface(mTypefaceSubHeading);
        textViewBelowAverageTag.setTextColor(ContextCompat.getColor(textViewBelowAverageTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutBelowAverage.setCounterEnabled(true);
        textInputLayoutBelowAverage.setErrorEnabled(true);
        textInputLayoutBelowAverage.setCounterMaxLength(500);
        textInputLayoutBelowAverage.setTypeface(mTypefaceHeading);

        editTextBelowAverage.setTypeface(mTypefaceSubHeading);
        editTextBelowAverage.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutBelowAverage.setHint("");
            editTextBelowAverage.setHint("Message for below average students");
            editTextBelowAverage.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextBelowAverage.setHint("");
            textInputLayoutBelowAverage.setHint("Message for below average students");
        }
        

        cardViewLow.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewLowTag.setText("Low - ");
        textViewLowTag.setTypeface(mTypefaceSubHeading);
        textViewLowTag.setTextColor(ContextCompat.getColor(textViewLowTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutLow.setCounterEnabled(true);
        textInputLayoutLow.setErrorEnabled(true);
        textInputLayoutLow.setCounterMaxLength(500);
        textInputLayoutLow.setTypeface(mTypefaceHeading);

        editTextLow.setTypeface(mTypefaceSubHeading);
        editTextLow.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLow.setHint("");
            editTextLow.setHint("Message for low students");
            editTextLow.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextLow.setHint("");
            textInputLayoutLow.setHint("Message for low students");
        }

        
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

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Title has to be less than 250 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Title cannot be blank ", "alert");

                    } else if (editTextNotificationDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Notification send date cannot be blank ", "alert");
                    } else if (editTextNotificationTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Notification send time cannot be blank ", "alert");

                    } else if (examId == 0 || !examSelected) {
                        setSnackbar("Please select an exam", "alert");
                        
                    } else if (editTextExceptional.getText().length() > 500) {
                        setSnackbar("Exceptional students message has to be less than 500 characters", "alert");
                    } else if (editTextExceptional.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Exceptional students message cannot be blank ", "alert");

                    } else if (editTextHigh.getText().length() > 500) {
                        setSnackbar("High students message has to be less than 500 characters", "alert");
                    } else if (editTextHigh.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("High students message cannot be blank ", "alert");

                    } else if (editTextAboveAverage.getText().length() > 500) {
                        setSnackbar("Above average students message has to be less than 500 characters", "alert");
                    } else if (editTextAboveAverage.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Above average students message cannot be blank ", "alert");

                    } else if (editTextAverage.getText().length() > 500) {
                        setSnackbar("Average students message has to be less than 500 characters", "alert");
                    } else if (editTextAverage.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Average students message cannot be blank ", "alert");

                    } else if (editTextBelowAverage.getText().length() > 500) {
                        setSnackbar("Below average students message has to be less than 500 characters", "alert");
                    } else if (editTextBelowAverage.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Below average students message cannot be blank ", "alert");

                    } else if (editTextLow.getText().length() > 500) {
                        setSnackbar("Low students message has to be less than 500 characters", "alert");
                    } else if (editTextLow.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Low students message cannot be blank ", "alert");

                    } else if (notificationSent > 0) {
                        setSnackbar("Notification has already been sent. Can't make changes now", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewExamCoachNotificationActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new a exam coach notification");
                            } else {
                                progressDialog.setTitle("Updating an exam coach notification");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            notificationTitle = editTextTitle.getText().toString();

                            notificationMessageExceptional = editTextExceptional.getText().toString();
                            notificationMessageHigh = editTextHigh.getText().toString();
                            notificationMessageAboveAverage = editTextAboveAverage.getText().toString();
                            notificationMessageAverage = editTextAverage.getText().toString();
                            notificationMessageBelowAverage = editTextBelowAverage.getText().toString();
                            notificationMessageLow = editTextLow.getText().toString();

                            notificationDate = editTextNotificationDate.getText().toString();
                            notificationTime = editTextNotificationTime.getText().toString();
                            
                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EXAM_COACH_CREATE_UPDATE_NOTIFICATION_EXAM_COACH;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EXAM_COACH_CREATE_UPDATE_NOTIFICATION_EXAM_COACH " + response);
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
                                                    setSnackbar("Exam coach notification has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to add  video  to library. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create exam coach notification. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create exam coach notification. Please try again", "alert");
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
                                        params.put("exam_id", String.valueOf(examId));
                                        params.put("title", notificationTitle);
                                        params.put("notification_date", notificationDate);
                                        params.put("notification_time", notificationTime);
                                        params.put("notification_exceptional", notificationMessageExceptional);
                                        params.put("notification_high", notificationMessageHigh);
                                        params.put("notification_above_average", notificationMessageAboveAverage);
                                        params.put("notification_average", notificationMessageAverage);
                                        params.put("notification_below_average", notificationMessageBelowAverage);
                                        params.put("notification_low", notificationMessageLow);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("exam_coach_notification_id", String.valueOf(examCoachNotificationId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "exam_id " + String.valueOf(examId));
                                        Log.d(TAG, "title " + notificationTitle);
                                        Log.d(TAG, "notification_date " + notificationDate);
                                        Log.d(TAG, "notification_time " + notificationTime);
                                        Log.d(TAG, "notification_exceptional " + notificationMessageExceptional);
                                        Log.d(TAG, "notification_high " + notificationMessageHigh);
                                        Log.d(TAG, "notification_above_average " + notificationMessageAboveAverage);
                                        Log.d(TAG, "notification_average " + notificationMessageAverage);
                                        Log.d(TAG, "notification_below_average " + notificationMessageBelowAverage);
                                        Log.d(TAG, "notification_low " + notificationMessageLow);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "exam_coach_notification_id " + String.valueOf(examCoachNotificationId));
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
                                        Log.d(TAG, "Response EXAM_COACH_CREATE_UPDATE_NOTIFICATION_EXAM_COACH " + response);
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
                                                    setSnackbar("Exam coach notification has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to add  video  to library. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create exam coach notification. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create exam coach notification. Please try again", "alert");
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
                                        params.put("exam_id", String.valueOf(examId));
                                        params.put("title", notificationTitle);
                                        params.put("notification_date", notificationDate);
                                        params.put("notification_time", notificationTime);
                                        params.put("notification_exceptional", notificationMessageExceptional);
                                        params.put("notification_high", notificationMessageHigh);
                                        params.put("notification_above_average", notificationMessageAboveAverage);
                                        params.put("notification_average", notificationMessageAverage);
                                        params.put("notification_below_average", notificationMessageBelowAverage);
                                        params.put("notification_low", notificationMessageLow);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("exam_coach_notification_id", String.valueOf(examCoachNotificationId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "exam_id " + String.valueOf(examId));
                                        Log.d(TAG, "title " + notificationTitle);
                                        Log.d(TAG, "notification_date " + notificationDate);
                                        Log.d(TAG, "notification_time " + notificationTime);
                                        Log.d(TAG, "notification_exceptional " + notificationMessageExceptional);
                                        Log.d(TAG, "notification_high " + notificationMessageHigh);
                                        Log.d(TAG, "notification_above_average " + notificationMessageAboveAverage);
                                        Log.d(TAG, "notification_average " + notificationMessageAverage);
                                        Log.d(TAG, "notification_below_average " + notificationMessageBelowAverage);
                                        Log.d(TAG, "notification_low " + notificationMessageLow);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "exam_coach_notification_id " + String.valueOf(examCoachNotificationId));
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

        examSelected = getIntent().getBooleanExtra("exam_selected", false);

        if(examSelected){
            examId = getIntent().getIntExtra("exam_id", 0);
            examHasImage = getIntent().getIntExtra("exam_has_image", 0);
            examAbb = getIntent().getStringExtra("exam_abb");
            examName = getIntent().getStringExtra("exam_name");
            examImageLink = getIntent().getStringExtra("exam_image_link");
            examDescription = getIntent().getStringExtra("exam_description");

            if (examId == 0) {
                finish();
            }
        }

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create an exam coach notification";
        } else {
            /*Get individual subject*/
            examCoachNotificationId = getIntent().getIntExtra("exam_coach_notification_id", 0);
            notificationTitle = getIntent().getStringExtra("notification_title");
            activityTitle = "Edit - " + notificationTitle;
            if (examCoachNotificationId == 0) {
                finish();
            }else{
                progressDialog = new ProgressDialog(CreateEditViewExamCoachNotificationActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching notification details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EXAM_COACH_GET_INDIVIDUAL_EXAM_COACH_NOTIFICATION;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EXAM_COACH_GET_INDIVIDUAL_EXAM_COACH_NOTIFICATION " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get notification details. Please try again", "info");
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

                            params.put("exam_coach_notification_id", String.valueOf(examCoachNotificationId));
                            Log.d(TAG, "exam_coach_notification_id " + String.valueOf(examCoachNotificationId));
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
                            Log.d(TAG, "Response EXAM_COACH_GET_INDIVIDUAL_EXAM_COACH_NOTIFICATION " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get notification details. Please try again", "info");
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

                            params.put("exam_coach_notification_id", String.valueOf(examCoachNotificationId));
                            Log.d(TAG, "exam_coach_notification_id " + String.valueOf(examCoachNotificationId));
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
                    fabEdit.hide();
                    Log.d(TAG, "keyboard is open");
                } else {
                    // keyboard is closed
                    fabSend.show();
                    Log.d(TAG, "keyboard is closed");
                    if(isCreator > 0){
                        if(type.equalsIgnoreCase("create")){
                            fabEdit.hide();
                        }else{
                            fabEdit.show();
                        }
                    }else{
                        fabEdit.hide();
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
        IndividualExamCoachNotificationModel individualExamCoachNotificationModel;

        if (!response.isEmpty()) {
            IndividualExamCoachNotificationObjectModel individualExamCoachNotificationObjectModel = mGson.fromJson(response, IndividualExamCoachNotificationObjectModel.class);
            error = individualExamCoachNotificationObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get assignment details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualExamCoachNotificationModel = individualExamCoachNotificationObjectModel.getIndividualExamCoachNotificationModel();
                if (individualExamCoachNotificationModel != null) {
                    /*Set model variables and call setView*/
                    isCreator = individualExamCoachNotificationModel.getIsCreator();
                    notificationTitle =  individualExamCoachNotificationModel.getNotificationTitle();
                    notificationSent =  individualExamCoachNotificationModel.getNotificationSent();

                    createdByUserName = individualExamCoachNotificationModel.getCreatedByUserName();
                    createdByUserAbb = individualExamCoachNotificationModel.getCreatedByUserAbb();
                    createdByUserHasImage = individualExamCoachNotificationModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualExamCoachNotificationModel.getCreatedByUserImageLink();
                    createdByUserSubAccountType = individualExamCoachNotificationModel.getCreatedByUserSubAccountType();
                    createdByDateCreated = individualExamCoachNotificationModel.getDateCreated();
                    createdByDateModified = individualExamCoachNotificationModel.getDateModified();

                    notificationDate = individualExamCoachNotificationModel.getNotificationDate();
                    notificationTime = individualExamCoachNotificationModel.getNotificationTime();
                    notificationMessageExceptional = individualExamCoachNotificationModel.getNotificationExceptional();
                    notificationMessageHigh = individualExamCoachNotificationModel.getNotificationHigh();
                    notificationMessageAboveAverage = individualExamCoachNotificationModel.getNotificationAboveAverage();
                    notificationMessageAverage = individualExamCoachNotificationModel.getNotificationAverage();
                    notificationMessageBelowAverage = individualExamCoachNotificationModel.getNotificationBelowAverage();
                    notificationMessageLow = individualExamCoachNotificationModel.getNotificationLow();

                    examId = individualExamCoachNotificationModel.getExamId();
                    examHasImage = individualExamCoachNotificationModel.getExamHasImage();
                    examAbb = individualExamCoachNotificationModel.getExamAbb();
                    examName = individualExamCoachNotificationModel.getExamTitle();
                    examImageLink = individualExamCoachNotificationModel.getExamImageLink();
                    examDescription = "Days before exam - "+individualExamCoachNotificationModel.getDaysBeforeExam();

                    if(examId != 0){
                        examSelected = true;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get exam coach notification details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get exam coach notification details. Please try again", "info");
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SELECT_EXAM:{
                    examImageLink = data.getStringExtra("select_image_link");
                    examHasImage = data.getIntExtra("select_has_image", 0);
                    examId = data.getIntExtra("select_id",0);
                    examName = data.getStringExtra("select_title");
                    examAbb = data.getStringExtra("select_abb");
                    examDescription = data.getStringExtra("select_description");
                    examSelected = true;
                    setSnackbar(" exam selected","info");
                    setViews(this);
                }break;
                
                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_EXAM) {
                examSelected = false;
                setSnackbar("Failed to select exam", "alert");
                setViews(this);
            } 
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewDetails.setVisibility(VISIBLE);
            cardViewExam.setVisibility(VISIBLE);
            cardViewNotificationDateTime.setVisibility(VISIBLE);
            cardViewExceptional.setVisibility(VISIBLE);
            cardViewHigh.setVisibility(VISIBLE);
            cardViewAboveAverage.setVisibility(VISIBLE);
            cardViewAverage.setVisibility(VISIBLE);
            cardViewBelowAverage.setVisibility(VISIBLE);
            cardViewLow.setVisibility(VISIBLE);
            
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();

            AnimationHelper.collapse(linearLayoutMainExam);
        } else {
            cardViewDetails.setVisibility(VISIBLE);
            cardViewExam.setVisibility(VISIBLE);
            cardViewNotificationDateTime.setVisibility(VISIBLE);
            cardViewExceptional.setVisibility(VISIBLE);
            cardViewHigh.setVisibility(VISIBLE);
            cardViewAboveAverage.setVisibility(VISIBLE);
            cardViewAverage.setVisibility(VISIBLE);
            cardViewBelowAverage.setVisibility(VISIBLE);
            cardViewLow.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            
            if(isCreator > 0){
                if(notificationSent > 0){
                    fabEdit.hide();
                }else{
                    fabEdit.show();
                }
            }else{
                fabEdit.hide();
            }
        }

        if (canEdit) {
            checkBoxDelete.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            editTextTitle.setEnabled(true);

            textInputLayoutNotificationDate.setEnabled(true);
            editTextNotificationDate.setEnabled(true);

            textInputLayoutNotificationTime.setEnabled(true);
            editTextNotificationTime.setEnabled(true);

            textInputLayoutExceptional.setEnabled(true);
            editTextExceptional.setEnabled(true);

            textInputLayoutHigh.setEnabled(true);
            editTextHigh.setEnabled(true);

            textInputLayoutAboveAverage.setEnabled(true);
            editTextAboveAverage.setEnabled(true);

            textInputLayoutAverage.setEnabled(true);
            editTextAverage.setEnabled(true);

            textInputLayoutBelowAverage.setEnabled(true);
            editTextBelowAverage.setEnabled(true);

            textInputLayoutLow.setEnabled(true);
            editTextLow.setEnabled(true);
            
            if(notificationSent > 0){
                buttonSelectExam.setVisibility(GONE);
                buttonSelectExam.setEnabled(false);
            }else{
                buttonSelectExam.setVisibility(VISIBLE);
                buttonSelectExam.setEnabled(true);
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxDelete.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            editTextTitle.setEnabled(false);

            textInputLayoutNotificationDate.setEnabled(false);
            editTextNotificationDate.setEnabled(false);

            textInputLayoutNotificationTime.setEnabled(false);
            editTextNotificationTime.setEnabled(false);

            textInputLayoutExceptional.setEnabled(false);
            editTextExceptional.setEnabled(false);

            textInputLayoutHigh.setEnabled(false);
            editTextHigh.setEnabled(false);

            textInputLayoutAboveAverage.setEnabled(false);
            editTextAboveAverage.setEnabled(false);

            textInputLayoutAverage.setEnabled(false);
            editTextAverage.setEnabled(false);

            textInputLayoutBelowAverage.setEnabled(false);
            editTextBelowAverage.setEnabled(false);

            textInputLayoutLow.setEnabled(false);
            editTextLow.setEnabled(false);

            buttonSelectExam.setVisibility(GONE);
            buttonSelectExam.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!notificationTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(notificationTitle);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if (!notificationDate.equalsIgnoreCase("")) {
            editTextNotificationDate.setText(notificationDate);
        }

        if (!notificationTime.equalsIgnoreCase("")) {
            editTextNotificationTime.setText(notificationTime);
        }

        if (!notificationMessageExceptional.equalsIgnoreCase("")) {
            editTextExceptional.setText(notificationMessageExceptional);
        }

        if (!notificationMessageHigh.equalsIgnoreCase("")) {
            editTextHigh.setText(notificationMessageHigh);
        }

        if (!notificationMessageAboveAverage.equalsIgnoreCase("")) {
            editTextAboveAverage.setText(notificationMessageAboveAverage);
        }

        if (!notificationMessageAverage.equalsIgnoreCase("")) {
            editTextAverage.setText(notificationMessageAverage);
        }

        if (!notificationMessageBelowAverage.equalsIgnoreCase("")) {
            editTextBelowAverage.setText(notificationMessageBelowAverage);
        }

        if (!notificationMessageLow.equalsIgnoreCase("")) {
            editTextLow.setText(notificationMessageLow);
        }

        if(notificationSent > 0){
            buttonSelectExam.setVisibility(GONE);
        }else{
            buttonSelectExam.setVisibility(VISIBLE);
        }

        if(examSelected){
            AnimationHelper.expand(linearLayoutMainExam);
            buttonSelectExam.setText("Change exam for");
        }else{
            AnimationHelper.collapse(linearLayoutMainExam);
            buttonSelectExam.setText("Select exam for");
        }

        textViewExamTitle.setText(examName);
        textViewExamTitle.setTypeface(mTypefaceHeading);
        textViewExamTitle.setTextColor(ContextCompat.getColor(textViewExamTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewExamTag.setText("For exam - ");
        textViewExamTag.setTypeface(mTypefaceSubHeading);
        textViewExamTag.setTextColor(ContextCompat.getColor(textViewExamTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewExamDescription.setText(examDescription);
        textViewExamDescription.setTypeface(mTypefaceSubHeading);
        textViewExamDescription.setTextColor(ContextCompat.getColor(textViewExamDescription.getContext(),
                ColorProvider.ColorSecondaryText()));

        if (examHasImage > 0) {
            relativeLayoutOuterCircleImageViewExam.setVisibility(View.VISIBLE);
            circleImageViewPicExam.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewExam.setVisibility(View.GONE);
            textViewAbbExam.setVisibility(View.GONE);

            if (examImageLink != null) {
                if (examImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(examImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicExam);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(examImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicExam);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicExam.getContext()).clear(
                        circleImageViewPicExam.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicExam.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicExam.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicExam.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewExam.setVisibility(View.GONE);
            circleImageViewPicExam.setVisibility(View.GONE);

            relativeLayoutInnerTextViewExam.setVisibility(View.VISIBLE);
            textViewAbbExam.setVisibility(View.VISIBLE);

            textViewAbbExam.setText(examAbb);
            textViewAbbExam.setTypeface(mTypefaceHeading);
            textViewAbbExam.setTextColor(ContextCompat.getColor(textViewAbbExam.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewExam.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewExam.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbExam.setBackground(ContextCompat.getDrawable(textViewAbbExam.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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

        textViewExamTag.setText("Exam for - ");
        textViewExamTag.setTypeface(mTypefaceSubHeading);
        textViewExamTag.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateModified);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(createdByDateCreated);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
