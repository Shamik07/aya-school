package in.thinktek.aayaa.ui.activity.createEditView.desk;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_CREATE_UPDATE_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_GET_INDIVIDUAL_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_NOTIFY_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FILE_SIZE_LIMIT;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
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

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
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
import android.widget.Toast;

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
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.desk.IndividualAssignmentModel;
import in.thinktek.aayaa.model.individual.desk.IndividualAssignmentObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.list.AssignmentListOfStudentsActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewAssignmentActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewAssignmentActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,
            textViewCreatedByName,textViewCreatedByDate, textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabListOfStudents, fabNotify;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private Snackbar snackbar;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false;
    private static final int REQUEST_SELECT_ASSIGNMENT_PAPER_LINK = 444;
    private static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 555;
    private static final int REQUEST_SELECT_FROM_SESSION = 666;
    private static final int REQUEST_SELECT_TO_SESSION = 777;
    private static final int REQUEST_SELECT_SUBJECT = 888;
    private static final int REQUEST_SELECT_DIVISION = 999;
    private String type = "create",activityTitle = "";
    private ProgressDialog progressDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "",assignmentType = "",
            assignmentStartDateTime = "",assignmentEndDateTime = "";
    int createdByHasImage = 0,assignmentId = 0;
    int startYear,startMonth,startDay, startHour, startMinute;
    int endYear,endMonth,endDay, endHour, endMinute;

    private AlertDialog mAlertDialog;
    private Uri filePathAssignmentPaperLink;
    private StorageReference storageReference;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewSettings;
    CheckBox checkBoxEachAssignmentIsUnique;
    CheckBox checkBoxHasOnlineStudentSubmission;
    CheckBox checkBoxCheckForPlagiarism;

    CardView cardViewScore;
    TextView textViewScoreTitle;
    CheckBox checkBoxHasGrading;
    LinearLayout linearLayoutGrading;
    TextInputLayout textInputLayoutPassingGrade;
    EditText editTextPassingGrade;
    TextInputLayout textInputLayoutMaxGrade;
    EditText editTextMaxGrade;

    CardView cardViewSession;
    CheckBox checkBoxIsSessionToSession;
    LinearLayout linearLayoutMainSession;

    LinearLayout linearLayoutMainFromSession;
    TextView textViewFromSessionTag;
    RelativeLayout relativeLayoutImageMainFromSession;
    RelativeLayout relativeLayoutOuterCircleImageViewFromSession;
    CircleImageView circleImageViewPicFromSession;
    RelativeLayout relativeLayoutInnerTextViewFromSession;
    TextView textViewAbbFromSession;
    TextView textViewFromSessionTitle;
    TextView textViewFromSessionDescription;
    Button buttonSelectFromSession;

    CardView cardViewToSession;
    LinearLayout linearLayoutMainToSession;
    TextView textViewToSessionTag;
    RelativeLayout relativeLayoutImageMainToSession;
    RelativeLayout relativeLayoutOuterCircleImageViewToSession;
    CircleImageView circleImageViewPicToSession;
    RelativeLayout relativeLayoutInnerTextViewToSession;
    TextView textViewAbbToSession;
    TextView textViewToSessionTitle;
    TextView textViewToSessionDescription;
    Button buttonSelectToSession;

    CardView cardViewAssignmentDateTime;
    TextView textViewAssignmentDateTimeTag;
    TextInputLayout textInputLayoutStartDate;
    EditText editTextStartDate;
    TextInputLayout textInputLayoutStartTime;
    EditText editTextStartTime;
    TextInputLayout textInputLayoutEndDate;
    EditText editTextEndDate;
    TextInputLayout textInputLayoutEndTime;
    EditText editTextEndTime;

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

    CardView cardViewDivision;
    CheckBox checkBoxIsForEntireDivision;
    LinearLayout linearLayoutDivision;
    TextView textViewDivisionTag;
    LinearLayout linearLayoutMainDivision;
    RelativeLayout relativeLayoutImageMainDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewDivision;
    CircleImageView circleImageViewPicDivision;
    RelativeLayout relativeLayoutInnerTextViewDivision;
    TextView textViewAbbDivision;
    TextView textViewDivisionTitle;
    Button buttonSelectDivision;

    CardView cardViewAssignmentPaperLink;
    CheckBox checkBoxAssignmentPaperLinkUploaded;
    LinearLayout linearLayoutAssignmentPaperLink;
    TextView textViewAssignmentPaperLink;
    SquareLayout squareLayoutAssignmentPaper;
    WebView webViewAssignmentPaper;
    Button buttonSelectAssignmentPaperLink;

    int eachAssignmentIsUnique = 0,hasOnlineStudentSubmission = 0,checkForPlagiarism = 0,
            isSessionToSession = 1,subjectId = 0, schoolDivId = 0,passingGrade = 0,
            maxGrade = 0,assignmentPaperLinkUploaded = 0,
            hasGrading = 0,subjectHasImage = 0, divisionHasImage = 0,isEntireDivision = 0,
            teacherHasImage = 0,isCreator = 0,isExpired = 0,isClosed = 0;
    boolean subjectSelected = false, divisionSelected = false,assignmentPaperLinkSelected = false,
            fromSessionSelected = false, toSessionSelected = false;
    
    
    String  assignmentStartDate = "", assignmentStartTime = "",assignmentEndDate = "",assignmentEndTime = ""
            ,assignmentPaperLink = "",assignmentTitle = "",assignmentDescription = "",
            divisionImageLink = "", subjectImageLink = "",divisionAbb = "",
            subjectAbb = "", subjectTitle = "";

    String teacherName = "",teacherUserSubAccountType = "",teacherImageLink = "",
            teacherAbb = "",divisionName = "";
    
    String fromSessionTitle = "", fromSessionImageLink = "",fromSessionAbb = "",
            fromSessionDescription = "";
    int fromSessionId = 0,fromSessionHasImage = 0;

    String toSessionTitle = "", toSessionImageLink = "",toSessionAbb = "",
            toSessionDescription = "";
    int toSessionId = 0,toSessionHasImage = 0;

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

        setContentView(R.layout.activity_create_edit_view_assignment);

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

        storageReference = FirebaseServiceAdapter.getStorageReference(this);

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
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewSettings = findViewById(R.id.card_view_settings);
        checkBoxEachAssignmentIsUnique = findViewById(R.id.check_box_each_assignment_is_unique);
        checkBoxHasOnlineStudentSubmission = findViewById(R.id.check_box_has_online_student_submission);
        checkBoxCheckForPlagiarism = findViewById(R.id.check_box_check_for_plagiarism);

        cardViewScore = findViewById(R.id.card_view_score);
        textViewScoreTitle = findViewById(R.id.text_view_score_title);
        checkBoxHasGrading = findViewById(R.id.check_box_has_grading);
        linearLayoutGrading = findViewById(R.id.linear_layout_grading);
        textInputLayoutPassingGrade = findViewById(R.id.text_input_layout_passing_grade);
        editTextPassingGrade = findViewById(R.id.edit_text_passing_grade);
        textInputLayoutMaxGrade = findViewById(R.id.text_input_layout_max_grade);
        editTextMaxGrade = findViewById(R.id.edit_text_max_grade);

        cardViewSession = findViewById(R.id.card_view_session);
        checkBoxIsSessionToSession = findViewById(R.id.check_box_is_session);
        linearLayoutMainSession = findViewById(R.id.linear_layout_main_session);

        linearLayoutMainFromSession = findViewById(R.id.linear_layout_from_session);
        textViewFromSessionTag = findViewById(R.id.text_view_from_session_tag);
        relativeLayoutImageMainFromSession = findViewById(R.id.relative_layout_image_main_from_session);
        relativeLayoutOuterCircleImageViewFromSession = findViewById(R.id.relative_layout_outer_circle_image_view_from_session);
        circleImageViewPicFromSession = findViewById(R.id.circle_image_view_pic_from_session);
        relativeLayoutInnerTextViewFromSession = findViewById(R.id.relative_layout_inner_text_view_from_session);
        textViewAbbFromSession = findViewById(R.id.text_view_abb_from_session);
        textViewFromSessionTitle = findViewById(R.id.text_view_from_session_title);
        textViewFromSessionDescription = findViewById(R.id.text_view_from_session_description);
        buttonSelectFromSession = findViewById(R.id.button_select_from_session);


        cardViewToSession = findViewById(R.id.card_view_to_session);
        linearLayoutMainToSession = findViewById(R.id.linear_layout_to_session);
        textViewToSessionTag = findViewById(R.id.text_view_to_session_tag);
        relativeLayoutImageMainToSession = findViewById(R.id.relative_layout_image_main_to_session);
        relativeLayoutOuterCircleImageViewToSession = findViewById(R.id.relative_layout_outer_circle_image_view_to_session);
        circleImageViewPicToSession = findViewById(R.id.circle_image_view_pic_to_session);
        relativeLayoutInnerTextViewToSession = findViewById(R.id.relative_layout_inner_text_view_to_session);
        textViewAbbToSession = findViewById(R.id.text_view_abb_to_session);
        textViewToSessionTitle = findViewById(R.id.text_view_to_session_title);
        textViewToSessionDescription = findViewById(R.id.text_view_to_session_description);
        buttonSelectToSession = findViewById(R.id.button_select_to_session);

        cardViewAssignmentDateTime = findViewById(R.id.card_view_assignment_date_time);
        textViewAssignmentDateTimeTag = findViewById(R.id.text_view_assignment_date_time_title);
        textInputLayoutStartDate = findViewById(R.id.text_input_layout_assignment_start_date);
        editTextStartDate = findViewById(R.id.edit_text_assignment_start_date);
        textInputLayoutStartTime = findViewById(R.id.text_input_layout_assignment_start_time);
        editTextStartTime = findViewById(R.id.edit_text_assignment_start_time);
        textInputLayoutEndDate = findViewById(R.id.text_input_layout_assignment_end_date);
        editTextEndDate = findViewById(R.id.edit_text_assignment_end_date);
        textInputLayoutEndTime = findViewById(R.id.text_input_layout_assignment_end_time);
        editTextEndTime = findViewById(R.id.edit_text_assignment_end_time);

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

        cardViewDivision = findViewById(R.id.card_view_division);
        checkBoxIsForEntireDivision = findViewById(R.id.check_box_is_division);
        linearLayoutDivision = findViewById(R.id.linear_layout_main_has_division);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);
        buttonSelectDivision = findViewById(R.id.button_select_division);

        cardViewAssignmentPaperLink = findViewById(R.id.card_view_assignment_paper_link);
        checkBoxAssignmentPaperLinkUploaded = findViewById(R.id.check_box_assignment_uploaded);
        linearLayoutAssignmentPaperLink = findViewById(R.id.linear_layout_assignment_paper_link);
        textViewAssignmentPaperLink = findViewById(R.id.text_view_assignment_paper_link);
        squareLayoutAssignmentPaper = findViewById(R.id.square_layout_assignment_paper);
        webViewAssignmentPaper = findViewById(R.id.web_view_assignment_paper);
        buttonSelectAssignmentPaperLink = findViewById(R.id.button_select_assignment_paper_link);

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

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Assignment title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Assignment title");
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
            editTextDescription.setHint("Assignment description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Assignment description");
        }

        cardViewSettings.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxEachAssignmentIsUnique.setText("Each assignment is unique");
        checkBoxEachAssignmentIsUnique.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxEachAssignmentIsUnique.setTypeface(mTypefaceHeading);
        checkBoxEachAssignmentIsUnique.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    eachAssignmentIsUnique = 1;
                } else {
                    eachAssignmentIsUnique = 0;
                }
            }
        });

        checkBoxHasOnlineStudentSubmission.setText("Assignment has online student submission");
        checkBoxHasOnlineStudentSubmission.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasOnlineStudentSubmission.setTypeface(mTypefaceHeading);
        checkBoxHasOnlineStudentSubmission.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasOnlineStudentSubmission = 1;
                } else {
                    hasOnlineStudentSubmission = 0;
                }
            }
        });

        checkBoxCheckForPlagiarism.setText("Check for plagiarism");
        checkBoxCheckForPlagiarism.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxCheckForPlagiarism.setTypeface(mTypefaceHeading);
        checkBoxCheckForPlagiarism.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkForPlagiarism = 1;
                } else {
                    checkForPlagiarism = 0;
                }
            }
        });

        
        cardViewSettings.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasGrading.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGrading.setTypeface(mTypefaceHeading);
        checkBoxHasGrading.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutGrading);
                    hasGrading = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutGrading);
                    hasGrading = 0;
                }
            }
        });

        textViewScoreTitle.setText("Grading - ");
        textViewScoreTitle.setTypeface(mTypefaceSubHeading);
        textViewScoreTitle.setTextColor(ContextCompat.getColor(textViewScoreTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutMaxGrade.setCounterEnabled(true);
        textInputLayoutMaxGrade.setErrorEnabled(true);
        textInputLayoutMaxGrade.setCounterMaxLength(3);
        textInputLayoutMaxGrade.setTypeface(mTypefaceHeading);

        editTextMaxGrade.setTypeface(mTypefaceSubHeading);
        editTextMaxGrade.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMaxGrade.setHint("");
            editTextMaxGrade.setHint("Max grade");
            editTextMaxGrade.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMaxGrade.setHint("");
            textInputLayoutMaxGrade.setHint("Max grade");
        }

        textInputLayoutPassingGrade.setCounterEnabled(true);
        textInputLayoutPassingGrade.setErrorEnabled(true);
        textInputLayoutPassingGrade.setCounterMaxLength(3);
        textInputLayoutPassingGrade.setTypeface(mTypefaceHeading);

        editTextPassingGrade.setTypeface(mTypefaceSubHeading);
        editTextPassingGrade.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPassingGrade.setHint("");
            editTextPassingGrade.setHint("Passing grade");
            editTextPassingGrade.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPassingGrade.setHint("");
            textInputLayoutPassingGrade.setHint("Passing grade");
        }


        cardViewSession.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsSessionToSession.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsSessionToSession.setTypeface(mTypefaceHeading);
        checkBoxIsSessionToSession.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutMainSession);
                    isSessionToSession = 1;
                    cardViewAssignmentDateTime.setVisibility(GONE);
                } else {
                    AnimationHelper.collapse(linearLayoutMainSession);
                    isSessionToSession = 0;
                    fromSessionSelected = false;
                    toSessionSelected = false;
                }
                setViews(checkBoxIsSessionToSession.getContext());
            }
        });

        textViewFromSessionTag.setTypeface(mTypefaceSubHeading);
        textViewFromSessionTag.setTextColor(ContextCompat.getColor(textViewFromSessionTag.getContext(), 
                ColorProvider.ColorSecondaryText()));
        textViewFromSessionTitle.setTypeface(mTypefaceHeading);
        textViewFromSessionTitle.setTextColor(ContextCompat.getColor(textViewFromSessionTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewFromSessionDescription.setTypeface(mTypefaceSubHeading);
        textViewFromSessionDescription.setTextColor(ContextCompat.getColor(textViewFromSessionDescription.getContext(),
                ColorProvider.ColorSecondaryText()));

        buttonSelectFromSession.setTypeface(mTypefaceHeading);
        buttonSelectFromSession.setBackgroundColor(ContextCompat.getColor(buttonSelectFromSession.getContext(), R.color.ColorButtonSelect));
        buttonSelectFromSession.setTextColor(ContextCompat.getColor(buttonSelectFromSession.getContext(), R.color.ColorWhite));
        buttonSelectFromSession.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(divisionSelected || schoolDivId != 0) {
                    if(subjectSelected || subjectId != 0) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        intent.putExtra("activity_title", "Select from session");
                        intent.putExtra("select", "session");
                        intent.putExtra("type", "from");
                        intent.putExtra("id", schoolDivId);
                        intent.putExtra("extra_id", subjectId);
                        startActivityForResult(intent, REQUEST_SELECT_FROM_SESSION);
                    }else{
                        setSnackbar("Select subject before selecting from session", "alert");
                    }
                }else{
                    setSnackbar("Select division before selecting from session", "alert");
                }
            }
        });

        textViewToSessionTag.setTypeface(mTypefaceSubHeading);
        textViewToSessionTag.setTextColor(ContextCompat.getColor(textViewToSessionTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewToSessionTitle.setTypeface(mTypefaceHeading);
        textViewToSessionTitle.setTextColor(ContextCompat.getColor(textViewToSessionTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewToSessionDescription.setTypeface(mTypefaceSubHeading);
        textViewToSessionDescription.setTextColor(ContextCompat.getColor(textViewToSessionTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        buttonSelectToSession.setTypeface(mTypefaceHeading);
        buttonSelectToSession.setBackgroundColor(ContextCompat.getColor(buttonSelectToSession.getContext(), R.color.ColorButtonSelect));
        buttonSelectToSession.setTextColor(ContextCompat.getColor(buttonSelectToSession.getContext(), R.color.ColorWhite));
        buttonSelectToSession.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(fromSessionSelected || fromSessionId != 0) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select to session");
                    intent.putExtra("select", "session");
                    intent.putExtra("type", "to");
                    intent.putExtra("id", fromSessionId);
                    startActivityForResult(intent, REQUEST_SELECT_TO_SESSION);
                }else{
                    setSnackbar("Select from session before selecting to session", "alert");
                }
            }
        });

        cardViewAssignmentDateTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewAssignmentDateTimeTag.setText("Assignment date and time - ");
        textViewAssignmentDateTimeTag.setTypeface(mTypefaceSubHeading);
        textViewAssignmentDateTimeTag.setTextColor(ContextCompat.getColor(textViewAssignmentDateTimeTag.getContext(),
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
                                assignmentStartDate = editTextStartDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutStartTime.setCounterEnabled(true);
        textInputLayoutStartTime.setErrorEnabled(true);
        textInputLayoutStartTime.setCounterMaxLength(20);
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
                                assignmentStartTime = editTextStartTime.getText().toString();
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
                                assignmentEndDate = editTextEndDate.getText().toString();
                            }
                        }, endYear, endMonth, endDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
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
                                assignmentEndTime = editTextEndTime.getText().toString();
                            }
                        }, endHour, endMinute, true);
                timePickerDialog.show();
            }
        });


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        buttonSelectSubject.setText("Select subject");
        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(divisionSelected || schoolDivId != 0){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select subject");
                    intent.putExtra("select", "subject");
                    intent.putExtra("type", "teacher_school_div_subject");
                    intent.putExtra("id", schoolDivId);
                    startActivityForResult(intent, REQUEST_SELECT_SUBJECT);
                }else{
                    setSnackbar("Select division before selecting subject", "alert");
                }
            }
        });


        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewDivisionTitle.setTypeface(mTypefaceHeading);
        textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        checkBoxIsForEntireDivision.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsForEntireDivision.setTypeface(mTypefaceHeading);
        checkBoxIsForEntireDivision.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isEntireDivision = 1;
                    assignmentType = "division";
                } else {
                    isEntireDivision = 0;
                    assignmentType = "individual";
                }
            }
        });

        buttonSelectDivision.setText("Select division");
        buttonSelectDivision.setTypeface(mTypefaceHeading);
        buttonSelectDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectDivision.getContext(),
                R.color.ColorButtonSelect));
        buttonSelectDivision.setTextColor(ContextCompat.getColor(buttonSelectDivision.getContext(),
                R.color.ColorWhite));
        buttonSelectDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select division");
                    intent.putExtra("select", "division");
                    intent.putExtra("type", "teacher");
                    intent.putExtra("id", USER_ACCOUNT_ID);
                    startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                }else if(USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select division");
                    intent.putExtra("select", "division");
                    intent.putExtra("type", "school");
                    intent.putExtra("id", SCHOOL_ID);
                    startActivityForResult(intent, REQUEST_SELECT_DIVISION);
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


        cardViewAssignmentPaperLink.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (assignmentPaperLinkUploaded == 0) {
            AnimationHelper.collapse(linearLayoutAssignmentPaperLink);
            checkBoxAssignmentPaperLinkUploaded.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutAssignmentPaperLink);
            checkBoxAssignmentPaperLinkUploaded.setChecked(true);
        }
        checkBoxAssignmentPaperLinkUploaded.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxAssignmentPaperLinkUploaded.setTypeface(mTypefaceHeading);
        checkBoxAssignmentPaperLinkUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutAssignmentPaperLink);
                    assignmentPaperLinkUploaded = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutAssignmentPaperLink);
                    assignmentPaperLinkUploaded = 0;
                }
            }
        });

        textViewAssignmentPaperLink.setText("Assignment paper link -");
        textViewAssignmentPaperLink.setTypeface(mTypefaceSubHeading);
        textViewAssignmentPaperLink.setTextColor(ContextCompat.getColor(textViewAssignmentPaperLink.getContext(),
                ColorProvider.ColorSecondaryText()));

        webViewAssignmentPaper.getSettings().setJavaScriptEnabled(true);
        webViewAssignmentPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);

        buttonSelectAssignmentPaperLink.setText("Select assignment paper");
        buttonSelectAssignmentPaperLink.setTypeface(mTypefaceHeading);
        buttonSelectAssignmentPaperLink.setBackgroundColor(ContextCompat.getColor(buttonSelectAssignmentPaperLink.getContext(),
                R.color.ColorButtonSelect));
        buttonSelectAssignmentPaperLink.setTextColor(ContextCompat.getColor(buttonSelectAssignmentPaperLink.getContext(),
                R.color.ColorWhite));
        buttonSelectAssignmentPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickAssignmentPaperLink();
            }
        });

        fabListOfStudents.setImageResource(R.drawable.ic_list_white_24dp);
        fabListOfStudents.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.StudentMaleColorPrimary)));
        fabListOfStudents.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!type.equalsIgnoreCase("create")){
                    Intent intent = new Intent(v.getContext(), AssignmentListOfStudentsActivity.class);
                    intent.putExtra("activity_title", "List of assignment students");
                    intent.putExtra("assignment_id", assignmentId);
                    startActivity(intent);
                }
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
                builder.setTitle("Assignment notification");
                builder.setMessage("Notification will be sent to all students and parents/guardians informing them about the assignment once you do this."+
                        "Do you want to notify ?");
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
                                progressDialog = new ProgressDialog(CreateEditViewAssignmentActivity.this);
                                progressDialog.setMessage("Sending notifications ....");
                                progressDialog.setTitle("Assignment notification");
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();
                                String url = URL_API + ASSIGNMENT_NOTIFY_ASSIGNMENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if(IS_COMPRESSED > 0){
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response ASSIGNMENT_NOTIFY_ASSIGNMENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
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
                                                    setSnackbar("Notifications sent !", "confirm");
                                                    progressDialog.dismiss();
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

                                            params.put("assignment_id", String.valueOf(assignmentId));
                                            Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                                            Log.d(TAG, "Response ASSIGNMENT_NOTIFY_ASSIGNMENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error;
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
                                                    setSnackbar("Notifications sent !", "confirm");
                                                    progressDialog.dismiss();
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

                                            params.put("assignment_id", String.valueOf(assignmentId));
                                            Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                    passingGrade = Integer.parseInt(editTextPassingGrade.getText().toString());
                    maxGrade = Integer.parseInt(editTextMaxGrade.getText().toString());

                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Assignment title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assignment title cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Assignment description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Assignment description cannot be blank", "alert");
                    } else if (editTextPassingGrade.getText().length() > 3) {
                        setSnackbar("Passing grade has to be less than 3 characters", "alert");
                    } else if (editTextPassingGrade.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Passing grade cannot be blank ", "alert");
                    } else if (editTextMaxGrade.getText().length() > 3) {
                        setSnackbar("Max grade cannot be more than 3 characters", "alert");
                    } else if (editTextMaxGrade.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Max grade cannot be blank ", "alert");
                    } else if (isSessionToSession > 0 && !fromSessionSelected) {
                        setSnackbar("Select from session", "alert");
                    } else if (isSessionToSession > 0 && !toSessionSelected) {
                        setSnackbar("Select to session", "alert");
                    } else if (isSessionToSession > 0 && fromSessionId == 0) {
                        setSnackbar("Select from session", "alert");
                    } else if (isSessionToSession > 0 && toSessionId == 0) {
                        setSnackbar("Select to session", "alert");
                    } else if (isSessionToSession == 0 && editTextStartDate.getText().length() > 20) {
                        setSnackbar("Assignment start date cannot be more than 20 characters", "alert");
                    } else if (isSessionToSession == 0 && editTextStartDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assignment start date cannot be blank", "alert");
                    } else if (isSessionToSession == 0 && editTextStartTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assignment start time cannot be blank", "alert");
                    } else if (isSessionToSession == 0 && editTextStartTime.getText().length() > 20) {
                        setSnackbar("Assignment start time cannot be more than 20 characters", "alert");
                    } else if (isSessionToSession == 0 && editTextEndDate.getText().length() > 20) {
                        setSnackbar("Assignment end date cannot be more than 20 characters", "alert");
                    } else if (isSessionToSession == 0 && editTextEndDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assignment end date cannot be blank", "alert");
                    } else if (isSessionToSession == 0 && editTextEndTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Assignment end time cannot be blank", "alert");
                    } else if (isSessionToSession == 0 && editTextEndTime.getText().length() > 20) {
                        setSnackbar("Assignment end time cannot be more than 20 characters", "alert");
                    }else if (subjectId == 0){
                        setSnackbar("Please select a subject ", "alert");
                    }else if(!subjectSelected){
                        setSnackbar("Please select a subject ", "alert");
                    }else if (schoolDivId == 0){
                        setSnackbar("Please select a division ", "alert");
                    }else if(!divisionSelected){
                        setSnackbar("Please select a division ", "alert");
                    }else if (checkBoxAssignmentPaperLinkUploaded.isChecked() && (assignmentPaperLink.equalsIgnoreCase("") || !assignmentPaperLinkSelected)){
                        setSnackbar("Please upload assignment paper link", "alert");
                    } else if (passingGrade >= maxGrade) {
                        setSnackbar("Passing grade cant be more than or equal to max grade", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewAssignmentActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new assignment");
                            } else {
                                progressDialog.setTitle("Updating assignment");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            assignmentTitle = editTextTitle.getText().toString();
                            assignmentDescription = editTextDescription.getText().toString();

                            assignmentStartDate = editTextStartDate.getText().toString();
                            assignmentStartTime = editTextStartTime.getText().toString();
                            assignmentEndDate = editTextEndDate.getText().toString();
                            assignmentEndTime = editTextEndTime.getText().toString();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxAssignmentPaperLinkUploaded.isChecked()) {
                            } else {
                                assignmentPaperLink = "";
                            }

                            if (checkBoxEachAssignmentIsUnique.isChecked()) {
                                eachAssignmentIsUnique = 1;
                            } else {
                                eachAssignmentIsUnique = 0;
                            }

                            if (checkBoxHasOnlineStudentSubmission.isChecked()) {
                                hasOnlineStudentSubmission = 1;
                            } else {
                                hasOnlineStudentSubmission = 0;
                            }

                            if (checkBoxCheckForPlagiarism.isChecked()) {
                                checkForPlagiarism = 1;
                            } else {
                                checkForPlagiarism = 0;
                            }

                            assignmentStartDateTime = assignmentStartDate+" "+assignmentStartTime;
                            assignmentEndDateTime = assignmentEndDate+" "+assignmentEndTime;

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + ASSIGNMENT_CREATE_UPDATE_ASSIGNMENT;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response ASSIGNMENT_CREATE_UPDATE_ASSIGNMENT " + response);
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
                                                    setSnackbar("Assignment has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create assignment. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create assignment. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create assignment. Please try again", "alert");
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
                                        params.put("assignment_id", String.valueOf(assignmentId));
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("assignment_type", assignmentType);
                                        params.put("title", assignmentTitle);
                                        params.put("description", assignmentDescription);
                                        params.put("link", assignmentPaperLink);
                                        params.put("is_session_to_session", String.valueOf(isSessionToSession));
                                        params.put("from_session_id", String.valueOf(fromSessionId));
                                        params.put("to_session_id", String.valueOf(toSessionId));
                                        params.put("start_date", assignmentStartDateTime);
                                        params.put("expiry_date", assignmentEndDateTime);
                                        params.put("each_assignment_is_unique", String.valueOf(eachAssignmentIsUnique));
                                        params.put("has_student_online_submission", String.valueOf(hasOnlineStudentSubmission));
                                        params.put("has_grading", String.valueOf(hasGrading));
                                        params.put("passing_grade", String.valueOf(passingGrade));
                                        params.put("max_grade", String.valueOf(maxGrade));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("check_for_plagiarism", String.valueOf(checkForPlagiarism));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"assignment_id " + String.valueOf(assignmentId));
                                        Log.d(TAG,"school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG,"subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG,"assignment_type " + assignmentType);
                                        Log.d(TAG,"title " + assignmentTitle);
                                        Log.d(TAG,"description " + assignmentDescription);
                                        Log.d(TAG,"link " + assignmentPaperLink);
                                        Log.d(TAG,"is_session_to_session " + String.valueOf(isSessionToSession));
                                        Log.d(TAG,"from_session_id " + String.valueOf(fromSessionId));
                                        Log.d(TAG,"to_session_id " + String.valueOf(toSessionId));
                                        Log.d(TAG,"start_date " + assignmentStartDateTime);
                                        Log.d(TAG,"expiry_date " + assignmentEndDateTime);
                                        Log.d(TAG,"each_assignment_is_unique " + String.valueOf(eachAssignmentIsUnique));
                                        Log.d(TAG,"has_student_online_submission " + String.valueOf(hasOnlineStudentSubmission));
                                        Log.d(TAG,"has_grading " + String.valueOf(hasGrading));
                                        Log.d(TAG,"passing_grade " + String.valueOf(passingGrade));
                                        Log.d(TAG,"max_grade " + String.valueOf(maxGrade));
                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG,"check_for_plagiarism " + String.valueOf(checkForPlagiarism));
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
                                        Log.d(TAG, "Response ASSIGNMENT_CREATE_UPDATE_ASSIGNMENT " + response);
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
                                                    setSnackbar("Assignment has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create assignment. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create assignment. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create assignment. Please try again", "alert");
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
                                        params.put("assignment_id", String.valueOf(assignmentId));
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("assignment_type", assignmentType);
                                        params.put("title", assignmentTitle);
                                        params.put("description", assignmentDescription);
                                        params.put("link", assignmentPaperLink);
                                        params.put("is_session_to_session", String.valueOf(isSessionToSession));
                                        params.put("from_session_id", String.valueOf(fromSessionId));
                                        params.put("to_session_id", String.valueOf(toSessionId));
                                        params.put("start_date", assignmentStartDateTime);
                                        params.put("expiry_date", assignmentEndDateTime);
                                        params.put("each_assignment_is_unique", String.valueOf(eachAssignmentIsUnique));
                                        params.put("has_student_online_submission", String.valueOf(hasOnlineStudentSubmission));
                                        params.put("has_grading", String.valueOf(hasGrading));
                                        params.put("passing_grade", String.valueOf(passingGrade));
                                        params.put("max_grade", String.valueOf(maxGrade));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("check_for_plagiarism", String.valueOf(checkForPlagiarism));

                                        Log.d(TAG,"type" + type);
                                        Log.d(TAG,"assignment_id " + String.valueOf(assignmentId));
                                        Log.d(TAG,"school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG,"subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG,"assignment_type " + assignmentType);
                                        Log.d(TAG,"title " + assignmentTitle);
                                        Log.d(TAG,"description " + assignmentDescription);
                                        Log.d(TAG,"link " + assignmentPaperLink);
                                        Log.d(TAG,"is_session_to_session " + String.valueOf(isSessionToSession));
                                        Log.d(TAG,"from_session_id " + String.valueOf(fromSessionId));
                                        Log.d(TAG,"to_session_id " + String.valueOf(toSessionId));
                                        Log.d(TAG,"start_date " + assignmentStartDateTime);
                                        Log.d(TAG,"expiry_date " + assignmentEndDateTime);
                                        Log.d(TAG,"each_assignment_is_unique " + String.valueOf(eachAssignmentIsUnique));
                                        Log.d(TAG,"has_student_online_submission " + String.valueOf(hasOnlineStudentSubmission));
                                        Log.d(TAG,"has_grading " + String.valueOf(hasGrading));
                                        Log.d(TAG,"passing_grade " + String.valueOf(passingGrade));
                                        Log.d(TAG,"max_grade " + String.valueOf(maxGrade));
                                        Log.d(TAG,"is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG,"check_for_plagiarism " + String.valueOf(checkForPlagiarism));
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


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create an assignment";
        } else {
            /*Get individual assignment*/
            assignmentId = getIntent().getIntExtra("assignment_id", 0);
            assignmentTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + assignmentTitle;
            if (assignmentId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewAssignmentActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching assignment details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + ASSIGNMENT_GET_INDIVIDUAL_ASSIGNMENT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response ASSIGNMENT_GET_INDIVIDUAL_ASSIGNMENT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get assignment details. Please try again", "info");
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

                            params.put("assignment_id", String.valueOf(assignmentId));
                            Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                            Log.d(TAG, "Response ASSIGNMENT_GET_INDIVIDUAL_ASSIGNMENT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get assignment details. Please try again", "info");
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

                            params.put("assignment_id", String.valueOf(assignmentId));
                            Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                    fabListOfStudents.setVisibility(GONE);
                    fabNotify.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                        fabListOfStudents.setVisibility(GONE);
                        fabNotify.setVisibility(GONE);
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

    private void performOnIndividualResponse(String response, Context context) {
        final String key = "jsonIndividualAssignment" + USER_ID + USER_SUB_ACCOUNT_TYPE +
                ASSIGNMENT_GET_INDIVIDUAL_ASSIGNMENT + String.valueOf(assignmentId);

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualAssignmentModel individualAssignmentModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualAssignmentObjectModel individualAssignmentObjectModel = mGson.fromJson(response, IndividualAssignmentObjectModel.class);
            error = individualAssignmentObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get assignment details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualAssignmentModel = individualAssignmentObjectModel.getIndividualAssignmentModel();
                if (individualAssignmentModel != null) {
                    /*Set model variables and call setView*/
                    assignmentId = individualAssignmentModel.getAssignmentId();
                    String assignmentType = individualAssignmentModel.getAssignmentType();
                    if(assignmentType.equalsIgnoreCase("division")){
                        isEntireDivision = 1;
                    }else{
                        isEntireDivision = 0;
                    }

                    teacherName = individualAssignmentModel.getTeacherName();
                    teacherUserSubAccountType = individualAssignmentModel.getTeacherUserSubAccountType();
                    teacherHasImage = individualAssignmentModel.getTeacherHasImage();
                    teacherImageLink = individualAssignmentModel.getTeacherImageLink();
                    teacherAbb = individualAssignmentModel.getTeacherAbb();
                    isDeleted = individualAssignmentModel.getIsDeleted();

                    assignmentTitle = individualAssignmentModel.getTitle();
                    assignmentDescription = individualAssignmentModel.getDescription();
                    assignmentPaperLink = individualAssignmentModel.getLink();
                    isExpired = individualAssignmentModel.getIsExpired();
                    isSessionToSession = individualAssignmentModel.getIsSessionToSession();
                    isClosed = individualAssignmentModel.getIsClosed();
                    eachAssignmentIsUnique = individualAssignmentModel.getEachStudentIsUnique();
                    maxGrade = individualAssignmentModel.getMaxGrade();
                    passingGrade = individualAssignmentModel.getPassingGrade();
                    
                    checkForPlagiarism = individualAssignmentModel.getCheckForPlagiarism();
                    hasOnlineStudentSubmission = individualAssignmentModel.getHasStudentOnlineSubmission();
                    hasGrading = individualAssignmentModel.getHasGrading();
                    assignmentPaperLinkUploaded = individualAssignmentModel.getAssignmentPaperUploaded();

                    subjectId = individualAssignmentModel.getSubjectId();
                    subjectTitle = individualAssignmentModel.getSubjectTitle();
                    subjectAbb = individualAssignmentModel.getSubjectAbb();
                    subjectHasImage = individualAssignmentModel.getSubjectHasImage();
                    subjectImageLink = individualAssignmentModel.getSubjectImageLink();

                    assignmentStartDate = individualAssignmentModel.getAssignmentStartDate();
                    assignmentStartTime = individualAssignmentModel.getAssignmentStartTime();
                    assignmentEndDate = individualAssignmentModel.getAssignmentExpiryDate();
                    assignmentEndTime = individualAssignmentModel.getAssignmentExpiryTime();

                    schoolDivId = individualAssignmentModel.getSchoolDivId();
                    divisionName = individualAssignmentModel.getDivisionName();
                    divisionAbb = individualAssignmentModel.getDivisionAbb();
                    divisionHasImage = individualAssignmentModel.getDivisionHasImage();
                    divisionImageLink = individualAssignmentModel.getDivisionImageLink();

                    createdByName = individualAssignmentModel.getCreatedByUserName();
                    createdByHasImage = individualAssignmentModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualAssignmentModel.getCreatedByUserImageLink();
                    createdByAbb = individualAssignmentModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualAssignmentModel.getCreatedByUserSubAccountType();
                    createdByDate = individualAssignmentModel.getDateCreated();
                    createdByDateTag = individualAssignmentModel.getDateModified();
                    isCreator = individualAssignmentModel.getIsCreator();

                    fromSessionId = individualAssignmentModel.getFromSessionId();
                    fromSessionTitle = individualAssignmentModel.getFromSessionTitle();
                    fromSessionAbb = individualAssignmentModel.getFromSessionAbb();
                    fromSessionHasImage = individualAssignmentModel.getFromSessionHasImage();
                    fromSessionImageLink = individualAssignmentModel.getFromSessionImageLink();
                    fromSessionDescription = individualAssignmentModel.getFromSessionDescription();

                    toSessionId = individualAssignmentModel.getToSessionId();
                    toSessionTitle = individualAssignmentModel.getToSessionTitle();
                    toSessionAbb = individualAssignmentModel.getToSessionAbb();
                    toSessionHasImage = individualAssignmentModel.getToSessionHasImage();
                    toSessionImageLink = individualAssignmentModel.getToSessionImageLink();
                    toSessionDescription = individualAssignmentModel.getToSessionDescription();

                    if (subjectId != 0) {
                        subjectSelected = true;
                    } else {
                        subjectSelected = false;
                    }

                    if(schoolDivId != 0){
                        divisionSelected = true;
                    }else{
                        divisionSelected = false;
                    }
                    
                    if(isSessionToSession > 0){
                        if (fromSessionId != 0) {
                            fromSessionSelected = true;
                        } else {
                            fromSessionSelected = false;
                        }

                        if (toSessionId != 0) {
                            toSessionSelected = true;
                        } else {
                            toSessionSelected = false;
                        }
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get assignment details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get assignment details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    private void loadAssignmentPaperLinkInWebView() {
        String url = null;
        try {
            url = URLEncoder.encode(assignmentPaperLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webViewAssignmentPaper.loadUrl(path);
        webViewAssignmentPaper.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(view.getContext());
                    progressDialog.setMessage("Loading...");
                    progressDialog.show();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                try {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }

            @Override
            public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                in.thinktek.aayaa.tools.WebViewSecurityHelper.handleSslError(view != null ? view.getContext() : null, handler);
            }
        });
    }

    private void pickAssignmentPaperLink() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("application/pdf");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_resume)),
                    REQUEST_SELECT_ASSIGNMENT_PAPER_LINK);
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
                            ActivityCompat.requestPermissions(CreateEditViewAssignmentActivity.this,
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
                case REQUEST_SELECT_ASSIGNMENT_PAPER_LINK: {
                    Uri selectedUri = data.getData();
                    long size = 0;
                    if (selectedUri != null) {
                        String filename;
                        Cursor cursor = getContentResolver().query(selectedUri, null, null,
                                null, null);
                        if (cursor == null) { // Source is Dropbox or other similar local file path
                            filename = selectedUri.getPath();
                        } else {
                            cursor.moveToFirst();
                            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                            if (sizeIndex >= 0) { size = cursor.getLong(sizeIndex); }
                            int idx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME);
                            filename = cursor.getString(idx);
                            cursor.close();
                        }

                        String extension = filename.substring(filename.lastIndexOf("."));
                        //String extension = filename.substring(filename.lastIndexOf(".") + 1);

                        Log.d(TAG, "File extension "+extension);
                        Log.d(TAG, "File size "+String.valueOf(size));

                        uploadAssignmentPaperToFirebase(data.getData(), this, extension, size);
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while uploading question paper. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SELECT_DIVISION:{
                    int currentSchoolDivId = schoolDivId;
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id",0);
                    divisionName = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    divisionSelected = true;
                    setSnackbar("Division selected","info");
                    if(currentSchoolDivId != schoolDivId){
                        subjectSelected = false;
                        fromSessionSelected = false;
                        toSessionSelected = false;
                    }
                    setViews(this);
                }break;

                case REQUEST_SELECT_SUBJECT: {
                    int currentSubjectId = subjectId;
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectId = data.getIntExtra("select_id", 0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;
                    setSnackbar("Subject selected", "info");
                    if(currentSubjectId != subjectId){
                        toSessionSelected = false;
                        fromSessionSelected = false;
                    }
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_FROM_SESSION: {
                    int currentFromSessionId = fromSessionId;
                    fromSessionImageLink = data.getStringExtra("select_image_link");
                    fromSessionHasImage = data.getIntExtra("select_has_image", 0);
                    fromSessionId = data.getIntExtra("select_id", 0);
                    fromSessionTitle = data.getStringExtra("select_title");
                    fromSessionAbb = data.getStringExtra("select_abb");
                    fromSessionDescription = data.getStringExtra("select_description");
                    fromSessionSelected = true;
                    setSnackbar("From session selected", "info");
                    if(currentFromSessionId != fromSessionId){
                        toSessionSelected = false;
                    }
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_TO_SESSION: {
                    toSessionImageLink = data.getStringExtra("select_image_link");
                    toSessionHasImage = data.getIntExtra("select_has_image", 0);
                    toSessionId = data.getIntExtra("select_id", 0);
                    toSessionTitle = data.getStringExtra("select_title");
                    toSessionAbb = data.getStringExtra("select_abb");
                    toSessionDescription = data.getStringExtra("select_description");
                    toSessionSelected = true;
                    setSnackbar("To session selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_DIVISION){
                divisionSelected = false;
                setSnackbar("Failed to select division","alert");
                setViews(this);
            }else if (requestCode == REQUEST_SELECT_SUBJECT) {
                subjectSelected = false;
                setSnackbar("Failed to select subject", "alert");
                setViews(this);
            }else if (requestCode == REQUEST_SELECT_FROM_SESSION) {
                fromSessionSelected = false;
                setSnackbar("Failed to select from session selected", "alert");
                setViews(this);
            }else if (requestCode == REQUEST_SELECT_TO_SESSION) {
                toSessionSelected = false;
                setSnackbar("Failed to select to session selected", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_ASSIGNMENT_PAPER_LINK) {
                assignmentPaperLinkSelected = false;
                setSnackbar("Failed to upload assignment paper link", "alert");
                setViews(this);
            }
        }
    }

    private void uploadAssignmentPaperToFirebase(Uri data, final Context context, String extension, final long size) {
        filePathAssignmentPaperLink = data;
        Log.d(TAG, "File size is "+String.valueOf(size));
        Log.d(TAG, "File Path "+data.getPath());
        if (FILE_SIZE_LIMIT >= size) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone("IST"));
            String fileName = "aya_assignment_paper_link" + "_" + assignmentTitle + "_" + df.format(new Date()) + extension;
            fileName = fileName.replaceAll(" ", "_").toLowerCase();
            if (filePathAssignmentPaperLink != null) {
                progressDialog = new ProgressDialog(CreateEditViewAssignmentActivity.this);
                progressDialog.setMessage("Uploading ....");
                if (type.equalsIgnoreCase("create")) {
                    progressDialog.setTitle("Uploading assignment paper");
                } else {
                    progressDialog.setTitle("Uploading assignment paper");
                }
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                int guestSchoolId = sharedPreferences.getInt("user_guest_school_id",0);

                final StorageReference riversRef = storageReference.child("guest_school_id_"+String.valueOf(guestSchoolId))
                        .child("assignment").child("assignment_id_"+String.valueOf(assignmentId)).child("question_paper").child(fileName);//fileName
                riversRef.putFile(filePathAssignmentPaperLink)
                        .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                //calculating progress percentage
                                double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                progressDialog.setMessage("Uploading ...."+String.valueOf(progress)+" %");
                            }
                        })
                        .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                // Forward any exceptions
                                if (!task.isSuccessful()) {
                                    throw task.getException();
                                }
                                Log.d(TAG, "uploadFromUri: upload success");
                                // Request the public download URL
                                return riversRef.getDownloadUrl();
                            }
                        })
                        .addOnSuccessListener(new OnSuccessListener<Uri>() {
                            @Override
                            public void onSuccess(@NonNull Uri downloadUri) {
                                General.setFirebaseStorageSize(context,size);

                                //if the upload is successfull
                                //hiding the progress dialog
                                // progressDialog.dismiss();
                                progressDialog.dismiss();
                                // Get the public download URL
                                assignmentPaperLink = downloadUri.toString();
                                Log.d(TAG, "File path is " + assignmentPaperLink);
                                assignmentPaperLinkSelected = true;
                                setSnackbar("Assignment paper uploaded succesfuly !", "info");
                                setViews(context);
                                loadAssignmentPaperLinkInWebView();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception exception) {
                                //if the upload is not successfull
                                //hiding the progress dialog
                                //progressDialog.dismiss();
                                //and displaying error message
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), exception.getMessage(), Toast.LENGTH_LONG).show();
                                setSnackbar("Opps something went wrong ! Please try again", "alert");
                                assignmentPaperLinkSelected = false;
                                setViews(context);
                            }
                        });
            }
        }else {
            setSnackbar("File size limit. Please select a smaller file.", "alert");
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewSettings.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewScore.setVisibility(VISIBLE);
            cardViewSession.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewAssignmentDateTime.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewAssignmentPaperLink.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            fabListOfStudents.setVisibility(GONE);
            fabNotify.setVisibility(GONE);

            checkBoxIsForEntireDivision.setVisibility(VISIBLE);

            if(checkBoxHasGrading.isChecked()){
                AnimationHelper.expand(linearLayoutGrading);
            }else{
                AnimationHelper.collapse(linearLayoutGrading);
            }
        } else {
            cardViewSettings.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewScore.setVisibility(VISIBLE);
            cardViewSession.setVisibility(VISIBLE);
            cardViewSubject.setVisibility(VISIBLE);
            cardViewAssignmentDateTime.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewAssignmentPaperLink.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
            fabListOfStudents.setVisibility(VISIBLE);
            fabNotify.setVisibility(VISIBLE);
            checkBoxIsForEntireDivision.setVisibility(GONE);
        }

        if (canEdit) {
            if(isExpired > 0){
                checkBoxEachAssignmentIsUnique.setEnabled(false);
                checkBoxDelete.setEnabled(false);
                checkBoxHasOnlineStudentSubmission.setEnabled(false);
                checkBoxCheckForPlagiarism.setEnabled(false);
                checkBoxHasGrading.setEnabled(false);
                checkBoxIsSessionToSession.setEnabled(false);
                checkBoxAssignmentPaperLinkUploaded.setEnabled(false);

                textInputLayoutTitle.setEnabled(false);
                textInputLayoutDescription.setEnabled(false);
                textInputLayoutPassingGrade.setEnabled(false);
                textInputLayoutMaxGrade.setEnabled(false);
                textInputLayoutStartDate.setEnabled(false);
                textInputLayoutStartTime.setEnabled(false);
                textInputLayoutEndDate.setEnabled(false);
                textInputLayoutEndTime.setEnabled(false);

                editTextTitle.setEnabled(false);
                editTextDescription.setEnabled(false);
                editTextPassingGrade.setEnabled(false);
                editTextMaxGrade.setEnabled(false);
                editTextStartDate.setEnabled(false);
                editTextStartTime.setEnabled(false);
                editTextEndDate.setEnabled(false);
                editTextEndTime.setEnabled(false);

                AnimationHelper.collapse(buttonSelectSubject);
                buttonSelectSubject.setEnabled(false);

                AnimationHelper.collapse(buttonSelectToSession);
                buttonSelectToSession.setEnabled(false);

                AnimationHelper.collapse(buttonSelectFromSession);
                buttonSelectFromSession.setEnabled(false);

                AnimationHelper.collapse(buttonSelectDivision);
                buttonSelectDivision.setEnabled(false);

                AnimationHelper.collapse(buttonSelectAssignmentPaperLink);
                buttonSelectAssignmentPaperLink.setEnabled(false);
            }else{
                checkBoxEachAssignmentIsUnique.setEnabled(true);
                checkBoxDelete.setEnabled(true);
                checkBoxHasOnlineStudentSubmission.setEnabled(true);
                checkBoxCheckForPlagiarism.setEnabled(true);
                checkBoxHasGrading.setEnabled(true);
                checkBoxIsSessionToSession.setEnabled(true);
                checkBoxAssignmentPaperLinkUploaded.setEnabled(true);

                textInputLayoutTitle.setEnabled(true);
                textInputLayoutDescription.setEnabled(true);
                textInputLayoutPassingGrade.setEnabled(true);
                textInputLayoutMaxGrade.setEnabled(true);
                textInputLayoutStartDate.setEnabled(true);
                textInputLayoutStartTime.setEnabled(true);
                textInputLayoutEndDate.setEnabled(true);
                textInputLayoutEndTime.setEnabled(true);

                editTextTitle.setEnabled(true);
                editTextDescription.setEnabled(true);
                editTextPassingGrade.setEnabled(true);
                editTextMaxGrade.setEnabled(true);
                editTextStartDate.setEnabled(true);
                editTextStartTime.setEnabled(true);
                editTextEndDate.setEnabled(true);
                editTextEndTime.setEnabled(true);

                AnimationHelper.expand(buttonSelectSubject);
                buttonSelectSubject.setEnabled(true);

                AnimationHelper.expand(buttonSelectToSession);
                buttonSelectToSession.setEnabled(true);

                AnimationHelper.expand(buttonSelectFromSession);
                buttonSelectFromSession.setEnabled(true);

                AnimationHelper.expand(buttonSelectDivision);
                buttonSelectDivision.setEnabled(true);

                AnimationHelper.expand(buttonSelectAssignmentPaperLink);
                buttonSelectAssignmentPaperLink.setEnabled(true);
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxEachAssignmentIsUnique.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasOnlineStudentSubmission.setEnabled(false);
            checkBoxCheckForPlagiarism.setEnabled(false);
            checkBoxHasGrading.setEnabled(false);
            checkBoxIsSessionToSession.setEnabled(false);
            checkBoxAssignmentPaperLinkUploaded.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutPassingGrade.setEnabled(false);
            textInputLayoutMaxGrade.setEnabled(false);
            textInputLayoutStartDate.setEnabled(false);
            textInputLayoutStartTime.setEnabled(false);
            textInputLayoutEndDate.setEnabled(false);
            textInputLayoutEndTime.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextPassingGrade.setEnabled(false);
            editTextMaxGrade.setEnabled(false);
            editTextStartDate.setEnabled(false);
            editTextStartTime.setEnabled(false);
            editTextEndDate.setEnabled(false);
            editTextEndTime.setEnabled(false);

            AnimationHelper.collapse(buttonSelectSubject);
            buttonSelectSubject.setEnabled(false);

            AnimationHelper.collapse(buttonSelectToSession);
            buttonSelectToSession.setEnabled(false);

            AnimationHelper.collapse(buttonSelectDivision);
            buttonSelectDivision.setEnabled(false);

            AnimationHelper.collapse(buttonSelectFromSession);
            buttonSelectFromSession.setEnabled(false);

            AnimationHelper.collapse(buttonSelectAssignmentPaperLink);
            buttonSelectAssignmentPaperLink.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);



        if (!assignmentTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(assignmentTitle);
        }

        if (!assignmentDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(assignmentDescription);
        }


        if(editTextPassingGrade.getText().toString().isEmpty() ||
                Integer.parseInt(editTextPassingGrade.getText().toString()) == 0){
            editTextPassingGrade.setText(String.valueOf(passingGrade));
        }

        if(editTextMaxGrade.getText().toString().isEmpty() ||
                Integer.parseInt(editTextMaxGrade.getText().toString()) == 0){
            editTextMaxGrade.setText(String.valueOf(maxGrade));
        }

        if (!assignmentStartDate.equalsIgnoreCase("")) {
            editTextStartDate.setText(assignmentStartDate);
        }

        if (!assignmentStartTime.equalsIgnoreCase("")) {
            editTextStartTime.setText(assignmentStartTime);
        }

        if (!assignmentEndDate.equalsIgnoreCase("")) {
            editTextEndDate.setText(assignmentEndDate);
        }

        if (!assignmentEndTime.equalsIgnoreCase("")) {
            editTextEndTime.setText(assignmentEndTime);
        }

        if(eachAssignmentIsUnique > 0){
            checkBoxEachAssignmentIsUnique.setChecked(true);
        }else{
            checkBoxEachAssignmentIsUnique.setChecked(false);
        }

        if(hasOnlineStudentSubmission > 0){
            checkBoxHasOnlineStudentSubmission.setChecked(true);
        }else{
            checkBoxHasOnlineStudentSubmission.setChecked(false);
        }

        if(checkForPlagiarism > 0){
            checkBoxCheckForPlagiarism.setChecked(true);
        }else{
            checkBoxCheckForPlagiarism.setChecked(false);
        }

        if(hasGrading > 0){
            checkBoxHasGrading.setChecked(true);
        }else{
            checkBoxHasGrading.setChecked(false);
        }

        if(isSessionToSession > 0){
            checkBoxIsSessionToSession.setChecked(true);
            AnimationHelper.expand(linearLayoutMainSession);
            AnimationHelper.collapse(cardViewAssignmentDateTime);
            cardViewToSession.setVisibility(VISIBLE);
        }else{
            checkBoxIsSessionToSession.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainSession);
            AnimationHelper.expand(cardViewAssignmentDateTime);
            cardViewToSession.setVisibility(GONE);
        }

        if(subjectSelected){
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        }else{
            AnimationHelper.collapse(linearLayoutMainSubject);
        }

        if(isEntireDivision > 0){
            checkBoxIsForEntireDivision.setChecked(true);
        }else{
            checkBoxIsForEntireDivision.setChecked(false);
        }

        if(divisionSelected){
            AnimationHelper.expand(linearLayoutMainDivision);
            buttonSelectDivision.setText("Change division");
        }else{
            AnimationHelper.collapse(linearLayoutMainDivision);
        }

        if(assignmentPaperLinkSelected){
            AnimationHelper.expand(squareLayoutAssignmentPaper);
            buttonSelectAssignmentPaperLink.setText("Change assignment paper link");
        }else{
            AnimationHelper.collapse(squareLayoutAssignmentPaper);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(assignmentPaperLinkUploaded > 0){
            checkBoxAssignmentPaperLinkUploaded.setChecked(true);
            AnimationHelper.expand(linearLayoutAssignmentPaperLink);
            AnimationHelper.expand(squareLayoutAssignmentPaper);
            loadAssignmentPaperLinkInWebView();
        }else{
            checkBoxAssignmentPaperLinkUploaded.setChecked(false);
            AnimationHelper.collapse(linearLayoutAssignmentPaperLink);
        }

        if(toSessionSelected){
            linearLayoutMainToSession.setVisibility(VISIBLE);
            buttonSelectToSession.setText("Change 'TO' session");
        }else{
            linearLayoutMainToSession.setVisibility(GONE);
            buttonSelectToSession.setText("Select 'TO' session");
        }

        if(fromSessionSelected){
            linearLayoutMainFromSession.setVisibility(VISIBLE);
            AnimationHelper.expand(cardViewToSession);
            buttonSelectFromSession.setText("Change 'FROM' session");
        }else{
            linearLayoutMainFromSession.setVisibility(GONE);
            AnimationHelper.collapse(cardViewToSession);
            buttonSelectFromSession.setText("Select 'FROM' session");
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
                circleImageViewPicDivision.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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

            textViewDivisionTitle.setText(divisionName);
            textViewDivisionTitle.setTypeface(mTypefaceHeading);
            textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
            textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(fromSessionSelected){
            if(fromSessionHasImage > 0){
                relativeLayoutOuterCircleImageViewFromSession.setVisibility(View.VISIBLE);
                circleImageViewPicFromSession.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewFromSession.setVisibility(View.GONE);
                textViewAbbFromSession.setVisibility(View.GONE);

                if (fromSessionImageLink != null) {
                    if (fromSessionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(fromSessionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicFromSession);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(fromSessionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicFromSession);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicFromSession.getContext()).clear(
                            circleImageViewPicFromSession.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicFromSession.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicFromSession.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicFromSession.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewFromSession.setVisibility(View.GONE);
                circleImageViewPicFromSession.setVisibility(View.GONE);

                relativeLayoutInnerTextViewFromSession.setVisibility(View.VISIBLE);
                textViewAbbFromSession.setVisibility(View.VISIBLE);

                textViewAbbFromSession.setText(fromSessionAbb);
                textViewAbbFromSession.setTypeface(mTypefaceHeading);
                textViewAbbFromSession.setTextColor(ContextCompat.getColor(textViewAbbFromSession.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewFromSession.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewFromSession.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbFromSession.setBackground(ContextCompat.getDrawable(textViewAbbFromSession.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewFromSessionTitle.setText(fromSessionTitle);
            textViewFromSessionTitle.setTypeface(mTypefaceHeading);
            textViewFromSessionTitle.setTextColor(ContextCompat.getColor(textViewFromSessionTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewFromSessionDescription.setText(fromSessionDescription);
            textViewFromSessionDescription.setTypeface(mTypefaceHeading);
            textViewFromSessionDescription.setTextColor(ContextCompat.getColor(textViewFromSessionDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }

        if(toSessionSelected){
            if(toSessionHasImage > 0){
                relativeLayoutOuterCircleImageViewToSession.setVisibility(View.VISIBLE);
                circleImageViewPicToSession.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewToSession.setVisibility(View.GONE);
                textViewAbbToSession.setVisibility(View.GONE);

                if (toSessionImageLink != null) {
                    if (toSessionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(toSessionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicToSession);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(toSessionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicToSession);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicToSession.getContext()).clear(
                            circleImageViewPicToSession.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicToSession.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicToSession.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicToSession.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewToSession.setVisibility(View.GONE);
                circleImageViewPicToSession.setVisibility(View.GONE);

                relativeLayoutInnerTextViewToSession.setVisibility(View.VISIBLE);
                textViewAbbToSession.setVisibility(View.VISIBLE);

                textViewAbbToSession.setText(toSessionAbb);
                textViewAbbToSession.setTypeface(mTypefaceHeading);
                textViewAbbToSession.setTextColor(ContextCompat.getColor(textViewAbbToSession.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewToSession.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewToSession.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbToSession.setBackground(ContextCompat.getDrawable(textViewAbbToSession.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewToSessionTitle.setText(toSessionTitle);
            textViewToSessionTitle.setTypeface(mTypefaceHeading);
            textViewToSessionTitle.setTextColor(ContextCompat.getColor(textViewToSessionTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            textViewToSessionDescription.setText(toSessionDescription);
            textViewToSessionDescription.setTypeface(mTypefaceHeading);
            textViewToSessionDescription.setTextColor(ContextCompat.getColor(textViewToSessionDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));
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

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewDivisionTag.setText("Division - ");
        textViewDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(createdByDate);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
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
