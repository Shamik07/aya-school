package in.thinktek.aayaa.ui.activity.single;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_GET_INDIVIDUAL_STUDENT_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_STUDENT_COMPLETED_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_TEACHER_STUDENT_COMPLETED_ASSIGNMENT;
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
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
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
import android.util.TypedValue;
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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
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
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.desk.IndividualStudentAssignmentModel;
import in.thinktek.aayaa.model.individual.desk.IndividualStudentAssignmentObjectModel;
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
import in.thinktek.aayaa.ui.activity.WebActivity;

public class AssignmentViewActivity extends AppCompatActivity {
    private static final String TAG = AssignmentViewActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabPlagiarismCheck;
    private ScrollView scrollView;
    private boolean changesMade = false, canMakeChanges = false;
    private String activityTitle;
    private ProgressDialog progressDialog;
    int assignmentId = 0, assignmentResultId = 0, canEdit = 0, teacherHasCommented = 0,
            teacherHasImage = 0;
    String studentUserSubAccountType = "", studentName = "", studentRank = "", teacherName = "",
            teacherImageLink = "", teacherAbb = "",
            teacherComment = "", plagiarismCheckLink = "",
            studentAnswerPaperLink = "",
            questionPaperLink = "", assignmentTitle = "";
    int studentMarks = 0, maxMarks = 0, answerPaperLinkUploaded = 0,
            isChecked = 0, isResubmission = 0, completedByStudent = 0, hasGrading = 0,
            hasOnlineSubmission = 0, assignmentCheckForPlagiarism = 0,
            checkedForPlagiarism = 0;

    private static final int REQUEST_SELECT_ANSWER_PAPER_LINK = 1;
    private static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 555;

    private CardView cardViewResult;
    private TextView textViewStudentName, textViewStudentRank, textViewMaximumMarksTag;
    private LinearLayout linearLayoutMarks;
    private TextInputLayout textInputLayoutMarks;
    private EditText editTextMarks;

    private CardView cardViewDetails;
    private CheckBox checkBoxIsResubmission;
    private TextView textViewTeacherCommentTag;
    private LinearLayout linearLayoutTeacherComment;
    private RelativeLayout relativeLayoutCircleMain;
    private RelativeLayout relativeLayoutCircleSubMain;
    private RelativeLayout relativeLayoutCircleImageViewPic;
    private CircleImageView circleImageViewPic;
    private RelativeLayout relativeLayoutTextViewAbb;
    private RelativeLayout relativeLayoutInnerTextViewAbb;
    private TextView textViewAbb;
    private TextView textViewTeacherName;
    private TextView textViewTeacherDescription;
    private TextInputLayout textInputLayoutCommentDescription;
    private EditText editTextCommentDescription;

    private CardView cardViewStudentAnswerPaperLink;
    private CheckBox checkBoxStudentAnswerPaperLinkUploaded;
    private LinearLayout linearLayoutStudentAnswerPaperLink;
    private TextView textViewStudentAnswerPaperLink;
    private SquareLayout squareLayoutStudentAnswerPaper;
    private WebView webViewStudentAnswerPaper;
    private LinearLayout linearLayoutAnswerPaperButtons;
    private Button buttonSelectStudentAnswerPaperLink;
    private Button buttonViewStudentAnswerPaperLink;

    private CardView cardViewQuestionPaperLink;
    private LinearLayout linearLayoutQuestionPaperLink;
    private TextView textViewQuestionPaperLink;
    private SquareLayout squareLayoutQuestionPaper;
    private WebView webViewQuestionPaper;
    private Button buttonViewQuestionPaperLink;

    private AlertDialog mAlertDialog;
    private Uri filePathStudentAnswerPaperLink;
    private StorageReference storageReference;

    private IndividualStudentAssignmentObjectModel individualStudentAssignmentObjectModel;
    private IndividualStudentAssignmentModel individualStudentAssignmentModel;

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

            case "Restart":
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
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        //supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        /*Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                window.setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_assignment_view);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        storageReference = FirebaseServiceAdapter.getStorageReference(this);

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewResult = findViewById(R.id.card_view_result);
        linearLayoutMarks = findViewById(R.id.linear_layout_marks);
        textViewStudentName = findViewById(R.id.text_view_student_name);
        textViewStudentRank = findViewById(R.id.text_view_student_rank);
        textInputLayoutMarks = findViewById(R.id.text_input_layout_marks);
        editTextMarks = findViewById(R.id.edit_text_marks);
        textViewMaximumMarksTag = findViewById(R.id.text_view_maximum_marks_tag);

        cardViewDetails = findViewById(R.id.card_view_details);
        checkBoxIsResubmission = findViewById(R.id.check_box_is_resubmission);
        textViewTeacherCommentTag = findViewById(R.id.text_view_teachers_comment_tag);
        linearLayoutTeacherComment = findViewById(R.id.linear_layout_teacher_comment);
        relativeLayoutCircleMain = findViewById(R.id.relative_layout_circle_main_teacher);
        relativeLayoutCircleSubMain = findViewById(R.id.relative_layout_circle_sub_main_teacher);
        relativeLayoutCircleImageViewPic = findViewById(R.id.relative_layout_circle_image_view_pic_teacher);
        circleImageViewPic = findViewById(R.id.circle_image_view_pic_teacher);
        relativeLayoutTextViewAbb = findViewById(R.id.relative_layout_text_view_abb_teacher);
        relativeLayoutInnerTextViewAbb = findViewById(R.id.relative_layout_inner_text_view_abb_teacher);
        textViewAbb = findViewById(R.id.text_view_abb_teacher);
        textViewTeacherName = findViewById(R.id.text_view_teacher_name);
        textViewTeacherDescription = findViewById(R.id.text_view_teacher_description);
        textInputLayoutCommentDescription = findViewById(R.id.text_input_layout_comment_description);
        editTextCommentDescription = findViewById(R.id.edit_text_comment_description);


        cardViewStudentAnswerPaperLink = findViewById(R.id.card_view_answer_paper_link);
        checkBoxStudentAnswerPaperLinkUploaded = findViewById(R.id.check_box_answer_uploaded);
        linearLayoutStudentAnswerPaperLink = findViewById(R.id.linear_layout_answer_paper_link);
        textViewStudentAnswerPaperLink = findViewById(R.id.text_view_answer_paper_link);
        squareLayoutStudentAnswerPaper = findViewById(R.id.square_layout_answer_paper);
        webViewStudentAnswerPaper = findViewById(R.id.web_view_answer_paper);
        linearLayoutAnswerPaperButtons = findViewById(R.id.linear_layout_answer_paper_buttons);
        buttonSelectStudentAnswerPaperLink = findViewById(R.id.button_select_answer_paper_link);
        buttonViewStudentAnswerPaperLink = findViewById(R.id.button_view_answer_paper_link);


        cardViewQuestionPaperLink = findViewById(R.id.card_view_question_paper_link);
        linearLayoutQuestionPaperLink = findViewById(R.id.linear_layout_question_paper_link);
        textViewQuestionPaperLink = findViewById(R.id.text_view_question_paper_link);
        squareLayoutQuestionPaper = findViewById(R.id.square_layout_question_paper);
        webViewQuestionPaper = findViewById(R.id.web_view_question_paper);
        buttonViewQuestionPaperLink = findViewById(R.id.button_view_question_paper_link);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabPlagiarismCheck = findViewById(R.id.fab_plagiarism_check);


        /*Manage intents here*/
        canEdit = getIntent().getIntExtra("can_edit", 0);
        if (canEdit > 0) {
            changesMade = true;
            canMakeChanges = true;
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


        cardViewResult.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
        textViewStudentRank.setTypeface(AppConstants.mTypefaceHeading);

        textViewMaximumMarksTag.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewMaximumMarksTag.setTextColor(ContextCompat.getColor(textViewMaximumMarksTag.getContext(),
                ColorProvider.ColorPrimaryText()));


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxIsResubmission.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxIsResubmission.setTypeface(mTypefaceSubHeading);
        checkBoxIsResubmission.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isResubmission = 1;
                    AnimationHelper.collapse(linearLayoutMarks);
                } else {
                    isResubmission = 0;
                    AnimationHelper.expand(linearLayoutMarks);
                }
            }
        });


        textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(textViewTeacherCommentTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewTeacherCommentTag.setVisibility(VISIBLE);

        textViewTeacherName.setText(teacherName);
        textViewTeacherName.setTypeface(AppConstants.mTypefaceHeading);
        textViewTeacherName.setTextColor(ContextCompat.getColor(textViewTeacherName.getContext(),
                ColorProvider.ColorPrimary("Teacher")));


        textViewTeacherDescription.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTeacherDescription.setTextColor(ContextCompat.getColor(textViewTeacherDescription.getContext(),
                ColorProvider.ColorSecondaryText()));


        textInputLayoutCommentDescription.setCounterEnabled(true);
        textInputLayoutCommentDescription.setErrorEnabled(true);
        textInputLayoutCommentDescription.setCounterMaxLength(500);
        textInputLayoutCommentDescription.setTypeface(mTypefaceHeading);

        editTextCommentDescription.setTypeface(mTypefaceSubHeading);
        editTextCommentDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCommentDescription.setHint("");
            editTextCommentDescription.setHint("Teacher's comment description");
            editTextCommentDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextCommentDescription.setHint("");
            textInputLayoutCommentDescription.setHint("Teacher's comment description");
        }


        cardViewStudentAnswerPaperLink.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (answerPaperLinkUploaded == 0) {
            AnimationHelper.collapse(linearLayoutStudentAnswerPaperLink);
            checkBoxStudentAnswerPaperLinkUploaded.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutStudentAnswerPaperLink);
            checkBoxStudentAnswerPaperLinkUploaded.setChecked(true);
        }
        checkBoxStudentAnswerPaperLinkUploaded.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxStudentAnswerPaperLinkUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxStudentAnswerPaperLinkUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutStudentAnswerPaperLink);
                } else {
                    AnimationHelper.collapse(linearLayoutStudentAnswerPaperLink);
                }
            }
        });

        textViewStudentAnswerPaperLink.setText("Student answer paper link -");
        textViewStudentAnswerPaperLink.setTypeface(mTypefaceSubHeading);
        textViewStudentAnswerPaperLink.setTextColor(ContextCompat.getColor(textViewStudentAnswerPaperLink.getContext(),
                ColorProvider.ColorSecondaryText()));
        webViewStudentAnswerPaper.getSettings().setJavaScriptEnabled(true);
        webViewStudentAnswerPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        loadStudentAnswerPaperLinkInWebView();
        buttonSelectStudentAnswerPaperLink.setText("Select student answer paper");
        buttonSelectStudentAnswerPaperLink.setTypeface(mTypefaceHeading);
        buttonSelectStudentAnswerPaperLink.setBackgroundColor(ContextCompat.getColor(buttonSelectStudentAnswerPaperLink.getContext(),
                R.color.ColorButtonSelect));
        buttonSelectStudentAnswerPaperLink.setTextColor(ContextCompat.getColor(buttonSelectStudentAnswerPaperLink.getContext(),
                R.color.ColorWhite));
        buttonSelectStudentAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickStudentAnswerPaperLink();
            }
        });

        buttonViewStudentAnswerPaperLink.setText("View student answer paper");
        buttonViewStudentAnswerPaperLink.setTypeface(mTypefaceHeading);
        buttonViewStudentAnswerPaperLink.setBackgroundColor(ContextCompat.getColor(buttonViewStudentAnswerPaperLink.getContext(),
                R.color.GuestColorAccent));
        buttonViewStudentAnswerPaperLink.setTextColor(ContextCompat.getColor(buttonViewStudentAnswerPaperLink.getContext(),
                R.color.ColorWhite));
        buttonViewStudentAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                intentThinktek.putExtra("URL", studentAnswerPaperLink);
                startActivity(intentThinktek);
            }
        });


        cardViewQuestionPaperLink.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textViewQuestionPaperLink.setText("Question paper link -");
        textViewQuestionPaperLink.setTypeface(mTypefaceSubHeading);
        textViewQuestionPaperLink.setTextColor(ContextCompat.getColor(textViewQuestionPaperLink.getContext(),
                ColorProvider.ColorSecondaryText()));
        webViewQuestionPaper.getSettings().setJavaScriptEnabled(true);
        webViewQuestionPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        loadQuestionPaperLinkInWebView();
        buttonViewQuestionPaperLink.setText("View question answer paper");
        buttonViewQuestionPaperLink.setTypeface(mTypefaceHeading);
        buttonViewQuestionPaperLink.setBackgroundColor(ContextCompat.getColor(buttonViewQuestionPaperLink.getContext(),
                R.color.GuestColorAccent));
        buttonViewQuestionPaperLink.setTextColor(ContextCompat.getColor(buttonViewQuestionPaperLink.getContext(),
                R.color.ColorWhite));
        buttonViewQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                intentThinktek.putExtra("URL", questionPaperLink);
                startActivity(intentThinktek);
            }
        });


        fabPlagiarismCheck.setImageResource(R.drawable.ic_review_white_24dp);
        fabPlagiarismCheck.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.TeacherColorPrimary)));
        fabPlagiarismCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentPlagiarismCheck = new Intent(view.getContext(), WebActivity.class);
                intentPlagiarismCheck.putExtra("URL", plagiarismCheckLink);
                startActivity(intentPlagiarismCheck);
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                    if (isChecked == 1 && isResubmission == 0) {
                        finish();
                    } else if (completedByStudent == 1) {
                        finish();
                    } else if (hasOnlineSubmission == 1 && !studentAnswerPaperLink.equalsIgnoreCase("")) {
                        finish();
                    } else if (hasOnlineSubmission == 1 && answerPaperLinkUploaded == 0) {
                        finish();
                    } else {
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        if (hasOnlineSubmission > 0) {
                            builder.setTitle("Submit assignment");
                            builder.setMessage("The assignment paper that you have attached will be sent to teacher for correction." +
                                    "Do you want to submit your assignment ?");
                        } else {
                            builder.setTitle("Marking assignment as completed");
                            builder.setMessage("This assignment will be marked as completed. " +
                                    "You can then submit the assignment to your teacher." +
                                    "Do you want mark this assignment as completed ?");
                        }

                        builder.setNegativeButton("NO, Close",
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
                                        fabSend.setEnabled(false);
                                        final ProgressDialog progressDialog;
                                        progressDialog = new ProgressDialog(AssignmentViewActivity.this);
                                        if (hasOnlineSubmission > 0) {
                                            progressDialog.setMessage("Sending assignment ....");
                                            progressDialog.setTitle("Submit assignment");
                                        } else {
                                            progressDialog.setMessage("Marking assignment as completed ....");
                                            progressDialog.setTitle("Mark assignment");
                                        }

                                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                        progressDialog.show();
                                        String url = URL_API + ASSIGNMENT_STUDENT_COMPLETED_ASSIGNMENT;
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                        if (IS_COMPRESSED > 0) {
                                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response ASSIGNMENT_STUDENT_COMPLETED_ASSIGNMENT " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    fabSend.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();

                                                        if (error) {
                                                            setSnackbar(errorMessage, "alert");
                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                        } else {
                                                            if (hasOnlineSubmission > 0) {
                                                                setSnackbar("Assignment submitted !", "confirm");
                                                            } else {
                                                                setSnackbar("Assignment marked as completed !", "confirm");
                                                            }

                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                        }
                                                    } else {
                                                        if (hasOnlineSubmission > 0) {
                                                            setSnackbar("Unable to submit assignment. Please try again", "alert");
                                                        } else {
                                                            setSnackbar("Unable to mark assignment as completed. Please try again", "alert");
                                                        }

                                                        if (progressDialog != null) {
                                                            progressDialog.dismiss();
                                                        }
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    fabSend.setEnabled(true);
                                                    setSnackbar("Unable to mark assignment as completed. Please try again", "alert");
                                                    if (progressDialog != null) {
                                                        progressDialog.dismiss();
                                                    }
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

                                                    params.put("assignment_result_id", String.valueOf(assignmentResultId));
                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(assignmentResultId));
                                                    params.put("student_submission_link", studentAnswerPaperLink);
                                                    Log.d(TAG, "student_submission_link " + studentAnswerPaperLink);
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
                                                    Log.d(TAG, "Response ASSIGNMENT_STUDENT_COMPLETED_ASSIGNMENT " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    fabSend.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();

                                                        if (error) {
                                                            setSnackbar(errorMessage, "alert");
                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                        } else {
                                                            if (hasOnlineSubmission > 0) {
                                                                setSnackbar("Assignment submitted !", "confirm");
                                                            } else {
                                                                setSnackbar("Assignment marked as completed !", "confirm");
                                                            }

                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                        }
                                                    } else {
                                                        if (hasOnlineSubmission > 0) {
                                                            setSnackbar("Unable to submit assignment. Please try again", "alert");
                                                        } else {
                                                            setSnackbar("Unable to mark assignment as completed. Please try again", "alert");
                                                        }

                                                        if (progressDialog != null) {
                                                            progressDialog.dismiss();
                                                        }
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    fabSend.setEnabled(true);
                                                    setSnackbar("Unable to mark assignment as completed. Please try again", "alert");
                                                    if (progressDialog != null) {
                                                        progressDialog.dismiss();
                                                    }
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

                                                    params.put("assignment_result_id", String.valueOf(assignmentResultId));
                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(assignmentResultId));
                                                    params.put("student_submission_link", studentAnswerPaperLink);
                                                    Log.d(TAG, "student_submission_link " + studentAnswerPaperLink);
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
                                    }
                                });
                        builder.show();
                    }
                } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                    if (isChecked > 0 || completedByStudent == 0) {
                        finish();
                    } else {
                        if (canEdit > 0) {
                            if (changesMade) {
                                if (!editTextCommentDescription.getText().toString().equalsIgnoreCase("")) {
                                    setSnackbar("Comment cannot be blank", "alert");
                                } else if (editTextCommentDescription.getText().toString().length() > 500) {
                                    setSnackbar("Comment cannot be more than 500 characters", "alert");
                                } else if (isResubmission == 0 && hasGrading == 1 && editTextMarks.getText().toString().equalsIgnoreCase("")) {
                                    setSnackbar("Student marks obtained cannot be blank", "alert");
                                } else if (isResubmission == 0 && hasGrading == 1 && Integer.parseInt(editTextMarks.getText().toString()) > maxMarks) {
                                    setSnackbar("Student marks obtained cannot be more than maximum marks", "alert");
                                } else {
                                    boolean isOnline;
                                    isOnline = General.isOnline();
                                    if (isOnline) {
                                        progressDialog = new ProgressDialog(AssignmentViewActivity.this);
                                        progressDialog.setMessage("Uploading ....");
                                        progressDialog.setTitle("Upload result");

                                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                        progressDialog.show();

                                        if (editTextCommentDescription.getText().toString().equalsIgnoreCase("")) {
                                            teacherHasCommented = 0;
                                            teacherComment = "";
                                        } else {
                                            teacherHasCommented = 1;
                                            teacherComment = editTextCommentDescription.getText().toString();
                                        }

                                        if (editTextMarks.getText().toString().equalsIgnoreCase("")) {
                                            studentMarks = 0;
                                        } else {
                                            studentMarks = Integer.parseInt(editTextMarks.getText().toString());
                                        }

                                        if (!checkBoxIsResubmission.isChecked()) {
                                            isResubmission = 1;
                                        } else {
                                            isResubmission = 0;
                                        }

                                        fabSend.setEnabled(false);
                                        final Context context = view.getContext();
                                        String url = URL_API + ASSIGNMENT_TEACHER_STUDENT_COMPLETED_ASSIGNMENT;
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                        if (IS_COMPRESSED > 0) {
                                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response ASSIGNMENT_TEACHER_STUDENT_COMPLETED_ASSIGNMENT " + response);
                                                    fabSend.setEnabled(true);
                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;

                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();
                                                        if (error) {
                                                            setSnackbar(errorMessage, "alert");
                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                        } else {
                                                            setSnackbar("Result uploaded successfully !", "info");
                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                            finish();
                                                        }
                                                    } else {
                                                        setSnackbar("Unable to upload result. Please try again", "alert");
                                                        if (progressDialog != null) {
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    fabSend.setEnabled(true);
                                                    setSnackbar("Unable to upload result. Please try again", "alert");
                                                    if (progressDialog != null) {
                                                        progressDialog.dismiss();
                                                    }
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


                                                    params.put("is_resubmission", String.valueOf(isResubmission));
                                                    params.put("teacher_comment", teacherComment);
                                                    params.put("teacher_has_commented", String.valueOf(teacherHasCommented));
                                                    params.put("grade", String.valueOf(studentMarks));

                                                    params.put("assignment_result_id", String.valueOf(assignmentResultId));

                                                    Log.d(TAG, "is_resubmission " + String.valueOf(isResubmission));
                                                    Log.d(TAG, "teacher_comment " + teacherComment);
                                                    Log.d(TAG, "teacher_has_commented " + String.valueOf(teacherHasCommented));
                                                    Log.d(TAG, "grade " + String.valueOf(studentMarks));

                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(assignmentResultId));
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
                                                    Log.d(TAG, "Response RESULT_EDIT_EXAM_RESULT " + response);
                                                    fabSend.setEnabled(true);
                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;

                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();
                                                        if (error) {
                                                            setSnackbar(errorMessage, "alert");
                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                        } else {
                                                            setSnackbar("Result uploaded successfully !", "info");
                                                            if (progressDialog != null) {
                                                                progressDialog.dismiss();
                                                            }
                                                            finish();
                                                        }
                                                    } else {
                                                        setSnackbar("Unable to upload result. Please try again", "alert");
                                                        if (progressDialog != null) {
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    fabSend.setEnabled(true);
                                                    setSnackbar("Unable to upload result. Please try again", "alert");
                                                    if (progressDialog != null) {
                                                        progressDialog.dismiss();
                                                    }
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


                                                    params.put("is_resubmission", String.valueOf(isResubmission));
                                                    params.put("teacher_comment", teacherComment);
                                                    params.put("teacher_has_commented", String.valueOf(teacherHasCommented));
                                                    params.put("grade", String.valueOf(studentMarks));

                                                    params.put("assignment_result_id", String.valueOf(assignmentResultId));

                                                    Log.d(TAG, "is_resubmission " + String.valueOf(isResubmission));
                                                    Log.d(TAG, "teacher_comment " + teacherComment);
                                                    Log.d(TAG, "teacher_has_commented " + String.valueOf(teacherHasCommented));
                                                    Log.d(TAG, "grade " + String.valueOf(studentMarks));

                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(assignmentResultId));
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
                        } else {
                            finish();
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
                if (canMakeChanges) {
                    canMakeChanges = false;
                    setSnackbar("Editing disabled", "info");
                } else {
                    canMakeChanges = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });


        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                CoordinatorLayout contentView = findViewById(R.id.root_layout);
                contentView.getWindowVisibleDisplayFrame(r);
                int screenHeight = contentView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (canEdit > 0) {
                        fabEdit.setVisibility(VISIBLE);
                        if (assignmentCheckForPlagiarism > 0) {
                            if (checkedForPlagiarism > 0) {
                                fabPlagiarismCheck.setVisibility(VISIBLE);
                            } else {
                                fabPlagiarismCheck.setVisibility(GONE);
                            }
                        } else {
                            fabPlagiarismCheck.setVisibility(GONE);
                        }
                    } else {
                        fabEdit.setVisibility(GONE);
                        fabPlagiarismCheck.setVisibility(GONE);
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        initialRequest(this);
    }

    private void loadStudentAnswerPaperLinkInWebView() {
        webViewStudentAnswerPaper.getSettings().setJavaScriptEnabled(true);
        webViewStudentAnswerPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = null;
        try {
            url = URLEncoder.encode(studentAnswerPaperLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webViewStudentAnswerPaper.loadUrl(path);
        webViewStudentAnswerPaper.setWebViewClient(new WebViewClient() {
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
                        if (progressDialog != null) {
                            progressDialog.dismiss();
                        }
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

    private void loadQuestionPaperLinkInWebView() {
        webViewQuestionPaper.getSettings().setJavaScriptEnabled(true);
        webViewQuestionPaper.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = null;
        try {
            url = URLEncoder.encode(questionPaperLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webViewQuestionPaper.loadUrl(path);
        webViewQuestionPaper.setWebViewClient(new WebViewClient() {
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
                        if (progressDialog != null) {
                            progressDialog.dismiss();
                        }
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


    private void pickStudentAnswerPaperLink() {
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
                    REQUEST_SELECT_ANSWER_PAPER_LINK);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadQuestionPaperLinkInWebView();
        loadStudentAnswerPaperLinkInWebView();
    }

    public void initialRequest(final Context context) {
        /*Manage intents here*/
        assignmentResultId = getIntent().getIntExtra("assignment_result_id", 0);
        activityTitle = getIntent().getStringExtra("activity_title");
        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
            activityTitle = "Review - " + activityTitle + "'s assignment";
        } else {
            activityTitle = "Edit - " + activityTitle;
        }

        textViewActivityTitle.setText(activityTitle);
        if (activityTitle.length() > 25) {
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (assignmentResultId > 0) {
            progressDialog = new ProgressDialog(AssignmentViewActivity.this);
            progressDialog.setMessage("Downloading ....");
            progressDialog.setTitle("Fetching assignment details");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            String url = URL_API + ASSIGNMENT_GET_INDIVIDUAL_STUDENT_ASSIGNMENT;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response ASSIGNMENT_GET_INDIVIDUAL_STUDENT_ASSIGNMENT " + response);
                        performOnResponseMethod(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get assignment details details. Please try again", "info");
                        if (progressDialog != null) {
                            progressDialog.dismiss();
                        }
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

                        params.put("assignment_result_id", String.valueOf(assignmentResultId));
                        Log.d(TAG, "assignment_result_id " + String.valueOf(assignmentResultId));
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

                MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response ASSIGNMENT_GET_INDIVIDUAL_STUDENT_ASSIGNMENT " + response);
                        performOnResponseMethod(response, context);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get assignment details details. Please try again", "info");
                        if (progressDialog != null) {
                            progressDialog.dismiss();
                        }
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

                        params.put("assignment_result_id", String.valueOf(assignmentResultId));
                        Log.d(TAG, "assignment_result_id " + String.valueOf(assignmentResultId));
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
                MySingleton.getInstance(this).addToRequestQueue(stringRequest);
            }
        } else {
            finish();
        }
    }

    private void performOnResponseMethod(String response, Context context) {
        final String key = "jsonIndividualStudentAssignment" + USER_ID + String.valueOf(USER_PRIME_ID) +
                String.valueOf(USER_ACCOUNT_ID) + USER_SUB_ACCOUNT_TYPE +
                ASSIGNMENT_GET_INDIVIDUAL_STUDENT_ASSIGNMENT + String.valueOf(assignmentResultId);
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            individualStudentAssignmentObjectModel = mGson.fromJson(response, IndividualStudentAssignmentObjectModel.class);
            error = individualStudentAssignmentObjectModel.isError();
            individualStudentAssignmentModel = individualStudentAssignmentObjectModel.getIndividualStudentAssignmentModel();
            if (error) {
                setSnackbar("Unable to get main exam result details. Please try again", "info");
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
                finish();
            } else {
                if (individualStudentAssignmentModel != null) {
                    assignmentId = individualStudentAssignmentModel.getAssignmentId();
                    assignmentTitle = individualStudentAssignmentModel.getAssignmentTitle();
                    questionPaperLink = individualStudentAssignmentModel.getQuestionPaperLink();

                    maxMarks = individualStudentAssignmentModel.getMaxMarks();
                    teacherHasCommented = individualStudentAssignmentModel.getTeacherHasCommented();
                    teacherHasImage = individualStudentAssignmentModel.getTeacherHasImage();
                    teacherName = individualStudentAssignmentModel.getTeacherName();
                    teacherImageLink = individualStudentAssignmentModel.getTeacherImageLink();
                    teacherAbb = individualStudentAssignmentModel.getTeacherAbb();
                    teacherComment = individualStudentAssignmentModel.getTeacherComment();
                    studentName = individualStudentAssignmentModel.getStudentName();
                    studentRank = individualStudentAssignmentModel.getStudentRank();
                    studentMarks = individualStudentAssignmentModel.getStudentMarks();
                    studentUserSubAccountType = individualStudentAssignmentModel.getStudentUserSubAccountType();

                    plagiarismCheckLink = individualStudentAssignmentModel.getPlagiarismCheckLink();
                    studentAnswerPaperLink = individualStudentAssignmentModel.getStudentAnswerPaperLink();
                    answerPaperLinkUploaded = individualStudentAssignmentModel.getAnswerPaperLinkUploaded();
                    isChecked = individualStudentAssignmentModel.getIsChecked();
                    isResubmission = individualStudentAssignmentModel.getIsResubmission();
                    completedByStudent = individualStudentAssignmentModel.getCompletedByStudent();
                    hasGrading = individualStudentAssignmentModel.getHasGrading();
                    hasOnlineSubmission = individualStudentAssignmentModel.getHasOnlineSubmission();
                    assignmentCheckForPlagiarism = individualStudentAssignmentModel.getAssignmentCheckForPlagiarism();
                    checkedForPlagiarism = individualStudentAssignmentModel.getCheckedForPlagiarism();

                    setViews(context);
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                    }
                } else {
                    setSnackbar("Unable to get assignment result details. " +
                            "Please try again", "info");
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                    }
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get assignment result details. " +
                    "Please try again", "info");
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
            finish();
        }
    }

    public void setViews(final Context context) {
        if (canMakeChanges) {
            if (isChecked > 0) {
                textInputLayoutCommentDescription.setEnabled(false);
                editTextCommentDescription.setEnabled(false);

                textInputLayoutMarks.setEnabled(false);
                editTextMarks.setEnabled(false);

                checkBoxIsResubmission.setEnabled(false);
            } else {
                textInputLayoutCommentDescription.setEnabled(true);
                editTextCommentDescription.setEnabled(true);

                textInputLayoutMarks.setEnabled(true);
                editTextMarks.setEnabled(true);

                checkBoxIsResubmission.setEnabled(true);
            }
        } else {
            textInputLayoutCommentDescription.setEnabled(false);
            editTextCommentDescription.setEnabled(false);

            textInputLayoutMarks.setEnabled(false);
            editTextMarks.setEnabled(false);

            checkBoxIsResubmission.setEnabled(false);
        }

        if (hasGrading > 0) {
            if (isChecked > 0) {
                textViewMaximumMarksTag.setVisibility(VISIBLE);
                textViewStudentRank.setVisibility(VISIBLE);

                textInputLayoutCommentDescription.setVisibility(VISIBLE);
                editTextCommentDescription.setVisibility(VISIBLE);
            } else {
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                    textViewMaximumMarksTag.setVisibility(VISIBLE);

                    textInputLayoutCommentDescription.setVisibility(VISIBLE);
                    editTextCommentDescription.setVisibility(VISIBLE);
                } else {
                    textViewMaximumMarksTag.setVisibility(GONE);
                    textInputLayoutCommentDescription.setVisibility(GONE);
                    editTextCommentDescription.setVisibility(GONE);
                }

                textViewStudentRank.setVisibility(GONE);
            }

            textViewMaximumMarksTag.setText("Out of " + String.valueOf(maxMarks));
            textViewStudentRank.setText("Rank - " + studentRank);
            textViewStudentRank.setTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        } else {
            textInputLayoutCommentDescription.setVisibility(GONE);
            editTextCommentDescription.setVisibility(GONE);
            textViewStudentRank.setVisibility(GONE);
            textViewMaximumMarksTag.setVisibility(GONE);
        }

        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
            if (isChecked > 0) {
                checkBoxStudentAnswerPaperLinkUploaded.setEnabled(false);
                textInputLayoutMarks.setVisibility(VISIBLE);
            } else if (answerPaperLinkUploaded > 0) {
                checkBoxStudentAnswerPaperLinkUploaded.setEnabled(false);
                textInputLayoutMarks.setVisibility(GONE);
            } else {
                checkBoxStudentAnswerPaperLinkUploaded.setEnabled(true);
                textInputLayoutMarks.setVisibility(GONE);
            }
        } else {
            checkBoxStudentAnswerPaperLinkUploaded.setEnabled(false);
            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                textInputLayoutMarks.setVisibility(VISIBLE);
            } else if (isChecked > 0) {
                textInputLayoutMarks.setVisibility(GONE);
            } else {
                textInputLayoutMarks.setVisibility(GONE);
            }
        }

        textViewStudentName.setVisibility(VISIBLE);
        textViewStudentName.setText(studentName);
        textViewStudentName.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorPrimary(studentUserSubAccountType)));

        if (isChecked > 0) {
            if (teacherHasCommented > 0) {
                AnimationHelper.expand(linearLayoutTeacherComment);
                textViewTeacherCommentTag.setText("Teacher's comment");
                editTextCommentDescription.setText(teacherComment);
            } else {
                AnimationHelper.collapse(linearLayoutTeacherComment);
                textViewTeacherCommentTag.setText("Teacher has not yet commented");
            }
        } else {
            textViewTeacherCommentTag.setVisibility(GONE);
            AnimationHelper.collapse(linearLayoutTeacherComment);
        }

        textViewTeacherName.setText(teacherName);
        textViewTeacherDescription.setText("Subject teacher");

        if (teacherHasImage > 0) {
            circleImageViewPic.setVisibility(View.VISIBLE);
            relativeLayoutCircleImageViewPic.setVisibility(View.VISIBLE);

            relativeLayoutTextViewAbb.setVisibility(GONE);
            relativeLayoutInnerTextViewAbb.setVisibility(GONE);
            textViewAbb.setVisibility(GONE);

            String imageLink = teacherImageLink;
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(circleImageViewPic.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPic);
                } else {
                    Glide.with(circleImageViewPic.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPic);
                }
            } else {
                Glide.with(circleImageViewPic.getContext()).clear(
                        circleImageViewPic.getRootView());
                circleImageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            circleImageViewPic.setBorderColor(ContextCompat.getColor(circleImageViewPic.getContext(),
                    ColorProvider.ColorPrimary("Teacher")));
            circleImageViewPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        } else {
            circleImageViewPic.setVisibility(GONE);
            relativeLayoutCircleImageViewPic.setVisibility(GONE);

            relativeLayoutTextViewAbb.setVisibility(View.VISIBLE);
            relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
            textViewAbb.setVisibility(View.VISIBLE);

            textViewAbb.setText(teacherAbb);
            textViewAbb.setTypeface(AppConstants.mTypefaceHeading);
            textViewAbb.setTextColor(ContextCompat.getColor(textViewAbb.getContext(), R.color.ColorWhite));
            textViewAbb.setBackground(ContextCompat.getDrawable(textViewAbb.getContext(),
                    CircleProvider.ColorPrimary("Teacher")));
            relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewAbb.getContext(),
                    CircleProvider.ColorDark("Teacher")));
        }

        if (hasOnlineSubmission > 0) {
            cardViewStudentAnswerPaperLink.setVisibility(VISIBLE);
            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                if (completedByStudent > 0) {
                    linearLayoutAnswerPaperButtons.setWeightSum(1);
                    buttonViewStudentAnswerPaperLink.setVisibility(VISIBLE);
                    buttonSelectStudentAnswerPaperLink.setVisibility(GONE);
                } else {
                    if (answerPaperLinkUploaded > 0) {
                        linearLayoutAnswerPaperButtons.setWeightSum(2);
                        buttonViewStudentAnswerPaperLink.setVisibility(VISIBLE);
                        buttonSelectStudentAnswerPaperLink.setVisibility(VISIBLE);
                    } else {
                        linearLayoutAnswerPaperButtons.setWeightSum(1);
                        buttonViewStudentAnswerPaperLink.setVisibility(GONE);
                        buttonSelectStudentAnswerPaperLink.setVisibility(VISIBLE);
                    }
                }
            } else {
                linearLayoutAnswerPaperButtons.setWeightSum(1);
                buttonSelectStudentAnswerPaperLink.setVisibility(GONE);
                if (answerPaperLinkUploaded > 0) {
                    buttonViewStudentAnswerPaperLink.setText("Answer paper");
                    buttonViewStudentAnswerPaperLink.setVisibility(VISIBLE);
                    buttonViewStudentAnswerPaperLink.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                            intentThinktek.putExtra("URL", studentAnswerPaperLink);
                            startActivity(intentThinktek);
                        }
                    });
                } else {
                    linearLayoutAnswerPaperButtons.setWeightSum(0);
                    linearLayoutAnswerPaperButtons.setVisibility(GONE);
                    buttonViewStudentAnswerPaperLink.setVisibility(GONE);
                }
            }
        } else {
            cardViewStudentAnswerPaperLink.setVisibility(GONE);
        }


        buttonViewQuestionPaperLink.setText("Assignment");
        buttonViewQuestionPaperLink.setVisibility(VISIBLE);
        buttonViewQuestionPaperLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentThinktek = new Intent(view.getContext(), WebActivity.class);
                intentThinktek.putExtra("URL", questionPaperLink);
                startActivity(intentThinktek);
            }
        });
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {// this takes the user 'back', as if they pressed the left-facing triangle icon on the main android toolbar.
            // if this doesn't work as desired, another possibility is to call `finish()` here.
            this.onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            if (requestCode == REQUEST_SELECT_ANSWER_PAPER_LINK) {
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

                    Log.d(TAG, "File extension " + extension);
                    Log.d(TAG, "File size " + String.valueOf(size));

                    uploadStudentAnswerPaperToFirebase(data.getData(), this, extension, size);
                } else {
                    setSnackbar("Something went wrong while uploading question paper. " +
                            "Please try again", "info");
                }
            }
        } else if (requestCode == REQUEST_SELECT_ANSWER_PAPER_LINK) {
            answerPaperLinkUploaded = 0;
            setSnackbar("Failed to upload assignment paper link", "alert");
            setViews(this);
        }
    }

    private void uploadStudentAnswerPaperToFirebase(Uri data, final Context context, String extension, final long size) {
        filePathStudentAnswerPaperLink = data;
        Log.d(TAG, "File size is " + String.valueOf(size));
        if (FILE_SIZE_LIMIT >= size) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone("IST"));
            String fileName = "aya_answer_paper_link_" + assignmentTitle + "_" + studentName +
                    "_" + df.format(new Date()) + extension;
            fileName = fileName.replaceAll(" ", "_").toLowerCase();

            if (filePathStudentAnswerPaperLink != null) {
                progressDialog = new ProgressDialog(AssignmentViewActivity.this);
                progressDialog.setMessage("Uploading ....");
                progressDialog.setTitle("Uploading student answer paper link");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                int guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);

                final StorageReference riversRef = storageReference.child("guest_school_id_" + String.valueOf(guestSchoolId))
                        .child("assignment").child("assignment_id_" + String.valueOf(assignmentId)).child("student_submissions").child(fileName);//fileName
                riversRef.putFile(filePathStudentAnswerPaperLink)
                        .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                //calculating progress percentage
                                double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                progressDialog.setMessage("Uploading ...." + String.valueOf(progress) + " %");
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
                                if (progressDialog != null) {
                                    progressDialog.dismiss();
                                }
                                // Get the public download URL
                                studentAnswerPaperLink = downloadUri.toString();
                                Log.d(TAG, "File path is " + studentAnswerPaperLink);
                                answerPaperLinkUploaded = 1;
                                setSnackbar("Student answer paper link uploaded succesfuly !", "info");
                                setViews(context);
                                loadStudentAnswerPaperLinkInWebView();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception exception) {
                                //if the upload is not successfull
                                //hiding the progress dialog
                                //progressDialog.dismiss();
                                //and displaying error message
                                if (progressDialog != null) {
                                    progressDialog.dismiss();
                                }
                                Toast.makeText(getApplicationContext(), exception.getMessage(), Toast.LENGTH_LONG).show();
                                setSnackbar("Opps something went wrong ! Please try again", "alert");
                                answerPaperLinkUploaded = 0;
                                setViews(context);
                            }
                        });
            }
        } else {
            setSnackbar("File size limit. Please select a smaller file.", "alert");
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
                            ActivityCompat.requestPermissions(AssignmentViewActivity.this,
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
