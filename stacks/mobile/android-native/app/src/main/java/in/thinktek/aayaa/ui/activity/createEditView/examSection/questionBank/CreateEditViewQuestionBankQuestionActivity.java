package in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_CREATE_UPDATE_QUESTION_BANK_QUESTION;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_GET_INDIVIDUAL_QUESTION_BANK_QUESTION;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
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
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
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
import android.widget.ImageView;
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
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.examSection.IndividualQuestionBankQuestionModel;
import in.thinktek.aayaa.model.individual.examSection.IndividualQuestionBankQuestionObjectModel;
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
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewQuestionBankQuestionActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewQuestionBankQuestionActivity.class.getSimpleName();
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
    private boolean changesMade = false, canEdit = false, chapterSelected = false;
    private String type = "create", activityTitle;
    private ProgressDialog progressDialog;
    String lessonPlanTitle = "";
    int questionBankId = 0, isCreator = 1, createdByUserHasImage = 0, chapterId = 0, chapterHasImage = 0;
    String dateCreated = "", dateModified = "", createdByUserName = "", createdByUserImageLink = "",
            createdByUserAbb = "", createdByUserSubAccountType = "", chapterName = "", chapterImageLink = "";

    private boolean subjectSelected = false;
    private static final int REQUEST_SELECT_SUBJECT_FOR_TEACHER = 414;
    private static final int REQUEST_SELECT_CHAPTER = 999;

    private String subjectImageLink = "", subjectTitle = "",
            subjectAbb = "", createdByUserDescription = "", chapterAbb = "";
    int subjectId = 0, subjectHasImage = 0, isPublic = 0, schoolId = 0;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;

    private CardView cardViewSettings;
    private LinearLayout linearLayoutSettings;
    private TextView textViewUsedCount;
    private CheckBox checkBoxIsPublic;
    private CheckBox checkBoxIsMultipleChoice;
    private TextInputLayout textInputLayoutDifficulty;
    private EditText editTextDifficulty;
    private TextInputLayout textInputLayoutTimeNeeded;
    private EditText editTextTimeNeeded;

    private CardView cardViewSubject;
    private LinearLayout linearLayoutMainSubject;
    private Button buttonSelectSubject;
    private RelativeLayout relativeLayoutImageMainSubject,
            relativeLayoutOuterCircleImageViewSubject,
            relativeLayoutInnerTextViewSubject;
    private CircleImageView circleImageViewPicSubject;
    private TextView textViewSubjectTag, textViewAbbSubject,
            textViewSubjectTitle;

    private CardView cardViewChapter;
    private TextView textViewChapterTag;
    private LinearLayout linearLayoutMainChapter;
    private RelativeLayout relativeLayoutImageMainChapter;
    private RelativeLayout relativeLayoutOuterCircleImageViewChapter;
    private CircleImageView circleImageViewPicChapter;
    private RelativeLayout relativeLayoutInnerTextViewChapter;
    private TextView textViewAbbChapter;
    private TextView textViewChapterTitle;
    private Button buttonSelectChapter;

    private CardView cardViewQuestionImage;
    private LinearLayout linearLayoutQuestionImage;
    private CheckBox checkBoxQuestionHasImage;
    private RelativeLayout relativeLayoutQuestionImage;
    private SquareLayout squareLayoutQuestionImage;
    private ImageView imageViewQuestionImage;

    private CardView cardViewAnswerImage;
    private LinearLayout linearLayoutAnswerImage;
    private CheckBox checkBoxAnswerHasImage;
    private RelativeLayout relativeLayoutAnswerImage;
    private SquareLayout squareLayoutAnswerImage;
    private ImageView imageViewAnswerImage;

    private CardView cardViewQuestionText;
    private LinearLayout linearLayoutQuestionText;
    private CheckBox checkBoxQuestionHasText;
    private TextInputLayout textInputLayoutQuestionText;
    private EditText editTextQuestionText;

    private CardView cardViewAnswerText;
    private LinearLayout linearLayoutAnswerText;
    private CheckBox checkBoxAnswerHasText;
    private TextInputLayout textInputLayoutAnswerText;
    private EditText editTextAnswerText;

    private CardView cardViewChoiceOne;
    private LinearLayout linearLayoutChoiceOne;
    private CheckBox checkBoxChoiceOneIs;
    private TextInputLayout textInputLayoutChoiceOne;
    private EditText editTextChoiceOne;

    private CardView cardViewChoiceTwo;
    private LinearLayout linearLayoutChoiceTwo;
    private CheckBox checkBoxChoiceTwoIs;
    private TextInputLayout textInputLayoutChoiceTwo;
    private EditText editTextChoiceTwo;

    private CardView cardViewChoiceThree;
    private LinearLayout linearLayoutMainChoiceThree;
    private CheckBox checkBoxHasChoiceThree;
    private LinearLayout linearLayoutChoiceThree;
    private CheckBox checkBoxChoiceThreeIs;
    private TextInputLayout textInputLayoutChoiceThree;
    private EditText editTextChoiceThree;

    private CardView cardViewChoiceFour;
    private LinearLayout linearLayoutMainChoiceFour;
    private CheckBox checkBoxHasChoiceFour;
    private LinearLayout linearLayoutChoiceFour;
    private CheckBox checkBoxChoiceFourIs;
    private TextInputLayout textInputLayoutChoiceFour;
    private EditText editTextChoiceFour;

    private CardView cardViewCreatedBy;
    private LinearLayout linearLayoutMainCreatedBy;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewUserDescription, textViewCreatedByDate, textViewCreatedByDateTag;

    private int difficulty = 0, timeNeeded = 0, questionHasText = 0, answerHasText = 0, questionHasImage = 0, answerHasImage = 0,
            isMultipleChoice = 0, hasChoiceOne = 0, hasChoiceTwo = 0, hasChoiceThree = 0, hasChoiceFour = 0, choiceOneIsAnswer = 0,
            choiceTwoIsAnswer = 0, choiceThreeIsAnswer = 0, choiceFourIsAnswer = 0, usedCount = 0,
            imageSelectionTypeSquare = 0;;
    private String questionText = "", answerText = "", questionImageLink = "", answerImageLink = "", choiceOneText = "",
            choiceTwoText = "", choiceThreeText = "", choiceFourText = "";

    private static final int REQUEST_QUESTION_SQUARE_PICTURE_SELECTED = 211;
    private static final int REQUEST_ANSWER_SQUARE_PICTURE_SELECTED = 222;

    private static final int REQUEST_QUESTION_SQUARE_SELECT_PICTURE = 111;
    private static final int REQUEST_ANSWER_SQUARE_SELECT_PICTURE = 121;

    private boolean answerImageSelected = false,questionImageSelected = false;
    private AlertDialog mAlertDialog;

    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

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

        setContentView(R.layout.activity_create_edit_view_question_bank_question);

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

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewSettings = findViewById(R.id.card_view_settings);
        linearLayoutSettings = findViewById(R.id.linear_layout_settings);
        textViewUsedCount = findViewById(R.id.text_view_used_count);
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);
        checkBoxIsMultipleChoice = findViewById(R.id.check_box_is_multiple_choice);
        textInputLayoutDifficulty = findViewById(R.id.text_input_layout_difficulty);
        editTextDifficulty = findViewById(R.id.edit_text_difficulty);
        textInputLayoutTimeNeeded = findViewById(R.id.text_input_layout_time_needed);
        editTextTimeNeeded = findViewById(R.id.edit_text_time_needed);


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


        cardViewQuestionImage = findViewById(R.id.card_view_question_image);
        linearLayoutQuestionImage = findViewById(R.id.linear_layout_question_image);
        checkBoxQuestionHasImage = findViewById(R.id.check_box_question_has_image);
        relativeLayoutQuestionImage = findViewById(R.id.relative_layout_question_image);
        squareLayoutQuestionImage = findViewById(R.id.square_layout_question_image);
        imageViewQuestionImage = findViewById(R.id.image_view_question_image);


        cardViewAnswerImage = findViewById(R.id.card_view_answer_image);
        linearLayoutAnswerImage = findViewById(R.id.linear_layout_answer_image);
        checkBoxAnswerHasImage = findViewById(R.id.check_box_answer_has_image);
        relativeLayoutAnswerImage = findViewById(R.id.relative_layout_answer_image);
        squareLayoutAnswerImage = findViewById(R.id.square_layout_answer_image);
        imageViewAnswerImage = findViewById(R.id.image_view_answer_image);


        cardViewQuestionText = findViewById(R.id.card_view_question_text);
        linearLayoutQuestionText = findViewById(R.id.linear_layout_question_text);
        checkBoxQuestionHasText = findViewById(R.id.check_box_question_has_text);
        textInputLayoutQuestionText = findViewById(R.id.text_input_layout_question_text);
        editTextQuestionText = findViewById(R.id.edit_text_question_text);


        cardViewAnswerText = findViewById(R.id.card_view_answer_text);
        linearLayoutAnswerText = findViewById(R.id.linear_layout_answer_text);
        checkBoxAnswerHasText = findViewById(R.id.check_box_answer_has_text);
        textInputLayoutAnswerText = findViewById(R.id.text_input_layout_answer_text);
        editTextAnswerText = findViewById(R.id.edit_text_answer_text);


        cardViewChoiceOne = findViewById(R.id.card_view_choice_one);
        linearLayoutChoiceOne = findViewById(R.id.linear_layout_choice_one);
        checkBoxChoiceOneIs = findViewById(R.id.check_box_choice_one_is);
        textInputLayoutChoiceOne = findViewById(R.id.text_input_layout_choice_one);
        editTextChoiceOne = findViewById(R.id.edit_text_choice_one);


        cardViewChoiceTwo = findViewById(R.id.card_view_choice_two);
        linearLayoutChoiceTwo = findViewById(R.id.linear_layout_choice_two);
        checkBoxChoiceTwoIs = findViewById(R.id.check_box_choice_two_is);
        textInputLayoutChoiceTwo = findViewById(R.id.text_input_layout_choice_two);
        editTextChoiceTwo = findViewById(R.id.edit_text_choice_two);


        cardViewChoiceThree = findViewById(R.id.card_view_choice_three);
        linearLayoutMainChoiceThree = findViewById(R.id.linear_layout_main_choice_three);
        checkBoxHasChoiceThree = findViewById(R.id.check_box_has_choice_three);
        linearLayoutChoiceThree = findViewById(R.id.linear_layout_choice_three);
        checkBoxChoiceThreeIs = findViewById(R.id.check_box_choice_three_is);
        textInputLayoutChoiceThree = findViewById(R.id.text_input_layout_choice_three);
        editTextChoiceThree = findViewById(R.id.edit_text_choice_three);


        cardViewChoiceFour = findViewById(R.id.card_view_choice_four);
        linearLayoutMainChoiceFour = findViewById(R.id.linear_layout_main_choice_four);
        checkBoxHasChoiceFour = findViewById(R.id.check_box_has_choice_four);
        linearLayoutChoiceFour = findViewById(R.id.linear_layout_choice_four);
        checkBoxChoiceFourIs = findViewById(R.id.check_box_choice_four_is);
        textInputLayoutChoiceFour = findViewById(R.id.text_input_layout_choice_four);
        editTextChoiceFour = findViewById(R.id.edit_text_choice_four);


        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreateBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);
        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewUserDescription = findViewById(R.id.text_view_description);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);
        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);


        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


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
        checkBoxDelete.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isDeleted = 1;
                } else {
                    isDeleted = 0;
                }
            }
        });

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        cardViewSettings.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewUsedCount.setTypeface(mTypefaceHeading);
        textViewUsedCount.setTextColor(ContextCompat.getColor(textViewUsedCount.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        checkBoxIsPublic.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPublic.setTypeface(mTypefaceSubHeading);
        checkBoxIsPublic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isPublic = 1;
                } else {
                    isPublic = 0;
                }
            }
        });

        checkBoxIsMultipleChoice.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsMultipleChoice.setTypeface(mTypefaceSubHeading);
        checkBoxIsMultipleChoice.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isMultipleChoice = 1;
                    hasChoiceOne = 1;
                    hasChoiceTwo = 1;
                    cardViewChoiceOne.setVisibility(VISIBLE);
                    cardViewChoiceTwo.setVisibility(VISIBLE);
                    cardViewChoiceThree.setVisibility(VISIBLE);
                    cardViewChoiceFour.setVisibility(VISIBLE);
                } else {
                    isMultipleChoice = 0;
                    hasChoiceOne = 0;
                    hasChoiceTwo = 0;
                    cardViewChoiceOne.setVisibility(GONE);
                    cardViewChoiceTwo.setVisibility(GONE);
                    cardViewChoiceThree.setVisibility(GONE);
                    cardViewChoiceFour.setVisibility(GONE);
                }
            }
        });

        textInputLayoutDifficulty.setCounterEnabled(true);
        textInputLayoutDifficulty.setErrorEnabled(true);
        textInputLayoutDifficulty.setCounterMaxLength(2);
        textInputLayoutDifficulty.setTypeface(mTypefaceHeading);

        editTextDifficulty.setTypeface(mTypefaceSubHeading);
        editTextDifficulty.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDifficulty.setHint("");
            editTextDifficulty.setHint("Difficulty level between 1 and 10");
            editTextDifficulty.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDifficulty.setHint("");
            textInputLayoutDifficulty.setHint("Difficulty level between 1 and 10");
        }

        textInputLayoutTimeNeeded.setCounterEnabled(true);
        textInputLayoutTimeNeeded.setErrorEnabled(true);
        textInputLayoutTimeNeeded.setCounterMaxLength(4);
        textInputLayoutTimeNeeded.setTypeface(mTypefaceHeading);

        editTextTimeNeeded.setTypeface(mTypefaceSubHeading);
        editTextTimeNeeded.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTimeNeeded.setHint("");
            editTextTimeNeeded.setHint("Time needed to answer this question in seconds");
            editTextTimeNeeded.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTimeNeeded.setHint("");
            textInputLayoutTimeNeeded.setHint("Time needed to answer this question in seconds");
        }


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setText("Subject -");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select subject for teacher");
                intent.putExtra("select", "subject");
                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")) {
                    intent.putExtra("type", "teacher_subject");
                } else {
                    intent.putExtra("type", "school_subjects");
                }
                intent.putExtra("id", USER_ACCOUNT_ID);
                startActivityForResult(intent, REQUEST_SELECT_SUBJECT_FOR_TEACHER);
            }
        });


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


        cardViewQuestionImage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxQuestionHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxQuestionHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxQuestionHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    questionHasImage = 1;
                    AnimationHelper.expand(squareLayoutQuestionImage);
                } else {
                    questionHasImage = 0;
                    AnimationHelper.collapse(squareLayoutQuestionImage);
                }
            }
        });

        imageViewQuestionImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 0;
                pickQuestionSquareImageFromGallery();
            }
        });


        cardViewAnswerImage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxAnswerHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxAnswerHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxAnswerHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    answerHasImage = 1;
                    AnimationHelper.expand(squareLayoutAnswerImage);
                } else {
                    answerHasImage = 0;
                    AnimationHelper.collapse(squareLayoutAnswerImage);
                }
            }
        });

        imageViewAnswerImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 1;
                pickAnswerSquareImageFromGallery();
            }
        });


        cardViewQuestionText.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxQuestionHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxQuestionHasText.setTypeface(mTypefaceSubHeading);
        checkBoxQuestionHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    questionHasText = 1;
                    AnimationHelper.expand(textInputLayoutQuestionText);
                } else {
                    questionHasText = 0;
                    AnimationHelper.collapse(textInputLayoutQuestionText);
                }
            }
        });

        textInputLayoutQuestionText.setCounterEnabled(true);
        textInputLayoutQuestionText.setErrorEnabled(true);
        textInputLayoutQuestionText.setCounterMaxLength(500);
        textInputLayoutQuestionText.setTypeface(mTypefaceHeading);

        editTextQuestionText.setTypeface(mTypefaceSubHeading);
        editTextQuestionText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutQuestionText.setHint("");
            editTextQuestionText.setHint("Question has text");
            editTextQuestionText.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextQuestionText.setHint("");
            textInputLayoutQuestionText.setHint("Question has text");
        }


        cardViewAnswerText.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxAnswerHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxAnswerHasText.setTypeface(mTypefaceSubHeading);
        checkBoxAnswerHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    answerHasText = 1;
                    AnimationHelper.expand(textInputLayoutAnswerText);
                } else {
                    answerHasText = 0;
                    AnimationHelper.collapse(textInputLayoutAnswerText);
                }
            }
        });

        textInputLayoutAnswerText.setCounterEnabled(true);
        textInputLayoutAnswerText.setErrorEnabled(true);
        textInputLayoutAnswerText.setCounterMaxLength(1500);
        textInputLayoutAnswerText.setTypeface(mTypefaceHeading);

        editTextAnswerText.setTypeface(mTypefaceSubHeading);
        editTextAnswerText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAnswerText.setHint("");
            editTextAnswerText.setHint("Answer has text");
            editTextAnswerText.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAnswerText.setHint("");
            textInputLayoutAnswerText.setHint("Answer has text");
        }


        cardViewChoiceOne.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxChoiceOneIs.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxChoiceOneIs.setTypeface(mTypefaceSubHeading);
        checkBoxChoiceOneIs.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    choiceOneIsAnswer = 1;
                } else {
                    choiceOneIsAnswer = 0;
                }
            }
        });

        textInputLayoutChoiceOne.setCounterEnabled(true);
        textInputLayoutChoiceOne.setErrorEnabled(true);
        textInputLayoutChoiceOne.setCounterMaxLength(150);
        textInputLayoutChoiceOne.setTypeface(mTypefaceHeading);

        editTextChoiceOne.setTypeface(mTypefaceSubHeading);
        editTextChoiceOne.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChoiceOne.setHint("");
            editTextChoiceOne.setHint("Choice one");
            editTextChoiceOne.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChoiceOne.setHint("");
            textInputLayoutChoiceOne.setHint("Choice one");
        }


        cardViewChoiceTwo.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxChoiceTwoIs.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxChoiceTwoIs.setTypeface(mTypefaceSubHeading);
        checkBoxChoiceTwoIs.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    choiceTwoIsAnswer = 1;
                } else {
                    choiceTwoIsAnswer = 0;
                }
            }
        });

        textInputLayoutChoiceTwo.setCounterEnabled(true);
        textInputLayoutChoiceTwo.setErrorEnabled(true);
        textInputLayoutChoiceTwo.setCounterMaxLength(150);
        textInputLayoutChoiceTwo.setTypeface(mTypefaceHeading);

        editTextChoiceTwo.setTypeface(mTypefaceSubHeading);
        editTextChoiceTwo.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChoiceTwo.setHint("");
            editTextChoiceTwo.setHint("Choice two");
            editTextChoiceTwo.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChoiceTwo.setHint("");
            textInputLayoutChoiceTwo.setHint("Choice two");
        }


        cardViewChoiceThree.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasChoiceThree.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasChoiceThree.setTypeface(mTypefaceSubHeading);
        checkBoxHasChoiceThree.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasChoiceThree = 1;
                    AnimationHelper.expand(linearLayoutChoiceThree);
                } else {
                    hasChoiceThree = 0;
                    AnimationHelper.collapse(linearLayoutChoiceThree);
                }
            }
        });

        checkBoxChoiceThreeIs.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxChoiceThreeIs.setTypeface(mTypefaceSubHeading);
        checkBoxChoiceThreeIs.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    choiceThreeIsAnswer = 1;
                } else {
                    choiceThreeIsAnswer = 0;
                }
            }
        });

        textInputLayoutChoiceThree.setCounterEnabled(true);
        textInputLayoutChoiceThree.setErrorEnabled(true);
        textInputLayoutChoiceThree.setCounterMaxLength(150);
        textInputLayoutChoiceThree.setTypeface(mTypefaceHeading);

        editTextChoiceThree.setTypeface(mTypefaceSubHeading);
        editTextChoiceThree.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChoiceThree.setHint("");
            editTextChoiceThree.setHint("Choice three");
            editTextChoiceThree.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChoiceThree.setHint("");
            textInputLayoutChoiceThree.setHint("Choice three");
        }


        cardViewChoiceFour.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasChoiceFour.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasChoiceFour.setTypeface(mTypefaceSubHeading);
        checkBoxHasChoiceFour.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasChoiceFour = 1;
                    AnimationHelper.expand(linearLayoutChoiceFour);
                } else {
                    hasChoiceFour = 0;
                    AnimationHelper.collapse(linearLayoutChoiceFour);
                }
            }
        });

        checkBoxChoiceFourIs.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxChoiceFourIs.setTypeface(mTypefaceSubHeading);
        checkBoxChoiceFourIs.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    choiceFourIsAnswer = 1;
                } else {
                    choiceFourIsAnswer = 0;
                }
            }
        });

        textInputLayoutChoiceFour.setCounterEnabled(true);
        textInputLayoutChoiceFour.setErrorEnabled(true);
        textInputLayoutChoiceFour.setCounterMaxLength(150);
        textInputLayoutChoiceFour.setTypeface(mTypefaceHeading);

        editTextChoiceFour.setTypeface(mTypefaceSubHeading);
        editTextChoiceFour.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChoiceFour.setHint("");
            editTextChoiceFour.setHint("Choice four");
            editTextChoiceFour.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChoiceFour.setHint("");
            textInputLayoutChoiceFour.setHint("Choice four");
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

        textViewUserDescription.setTypeface(mTypefaceSubHeading);
        textViewUserDescription.setTextColor(ContextCompat.getColor(textViewUserDescription.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (changesMade) {
                    if (editTextDifficulty.getText().length() > 2) {
                        setSnackbar("Difficulty has to be less than 3 digits", "alert");
                    } else if (editTextDifficulty.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Difficulty cannot be blank ", "alert");
                    } else if (Integer.parseInt(editTextDifficulty.getText().toString()) > 10) {
                        setSnackbar("Difficulty cannot be more than 10 ", "alert");
                    } else if (Integer.parseInt(editTextDifficulty.getText().toString()) < 1) {
                        setSnackbar("Difficulty cannot be less than 1 ", "alert");
                    } else if (!type.equalsIgnoreCase("create") && !subjectSelected) {
                        setSnackbar("Please select subject ", "alert");
                    } else if (!type.equalsIgnoreCase("create") && !chapterSelected) {
                        setSnackbar("Please select chapter ", "alert");
                    } else if (editTextTimeNeeded.getText().length() > 4) {
                        setSnackbar("Time needed has to be less than 5 digits", "alert");
                    } else if (editTextTimeNeeded.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Time needed cannot be blank ", "alert");
                    } else if (Integer.parseInt(editTextTimeNeeded.getText().toString()) < 1) {
                        setSnackbar("Time needed cannot be less than 1 second", "alert");
                    } else if (Integer.parseInt(editTextTimeNeeded.getText().toString()) > 1800) {
                        setSnackbar("Time needed cannot be more than 1800 seconds", "alert");
                    } else if (checkBoxQuestionHasImage.isChecked() && questionImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select question image", "alert");
                    } else if (checkBoxAnswerHasImage.isChecked() && answerImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select answer image", "alert");
                    } else if (checkBoxQuestionHasText.isChecked() && editTextQuestionText.getText().length() > 500) {
                        setSnackbar("Question text has to be less than 500 characters", "alert");
                    } else if (checkBoxQuestionHasText.isChecked() && editTextQuestionText.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Question text cannot be blank ", "alert");
                    } else if (checkBoxAnswerHasText.isChecked() && editTextAnswerText.getText().length() > 1500) {
                        setSnackbar("Answer text has to be less than 1500 characters", "alert");
                    } else if (checkBoxAnswerHasText.isChecked() && editTextAnswerText.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Answer text cannot be blank ", "alert");
                    } else if (checkBoxIsMultipleChoice.isChecked() && editTextChoiceOne.getText().length() > 150) {
                        setSnackbar("Choice one text has to be less than 150 characters", "alert");
                    } else if (checkBoxIsMultipleChoice.isChecked() && editTextChoiceOne.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Choice one text has to be cannot be blank ", "alert");
                    } else if (checkBoxIsMultipleChoice.isChecked() && editTextChoiceTwo.getText().length() > 150) {
                        setSnackbar("Choice two text has to be less than 150 characters", "alert");
                    } else if (checkBoxIsMultipleChoice.isChecked() && editTextChoiceTwo.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Choice two text has to be cannot be blank ", "alert");
                    } else if (checkBoxHasChoiceThree.isChecked() && editTextChoiceThree.getText().length() > 150) {
                        setSnackbar("Choice three text has to be less than 150 characters", "alert");
                    } else if (checkBoxHasChoiceThree.isChecked() && editTextChoiceThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Choice three text has to be cannot be blank ", "alert");
                    } else if (checkBoxHasChoiceFour.isChecked() && editTextChoiceFour.getText().length() > 150) {
                        setSnackbar("Choice four text has to be less than 150 characters", "alert");
                    } else if (checkBoxHasChoiceFour.isChecked() && editTextChoiceFour.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Choice four text has to be cannot be blank ", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewQuestionBankQuestionActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new question in question bank");
                            } else {
                                progressDialog.setTitle("Updating question");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            difficulty = Integer.parseInt(editTextDifficulty.getText().toString());
                            timeNeeded = Integer.parseInt(editTextTimeNeeded.getText().toString());
                            questionText = editTextQuestionText.getText().toString();
                            answerText = editTextAnswerText.getText().toString();
                            choiceOneText = editTextChoiceOne.getText().toString();
                            choiceTwoText = editTextChoiceTwo.getText().toString();
                            choiceThreeText = editTextChoiceThree.getText().toString();
                            choiceFourText = editTextChoiceFour.getText().toString();

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EXAMS_CREATE_UPDATE_QUESTION_BANK_QUESTION;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EXAMS_CREATE_UPDATE_QUESTION_BANK_QUESTION " + response);
                                        fabSend.setEnabled(true);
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
                                                    setSnackbar("Question has been added/updated", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar("Unable to create or update question. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create or update question. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create or update question. Please try again", "alert");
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
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("difficulty", String.valueOf(difficulty));
                                        params.put("time_needed", String.valueOf(timeNeeded));
                                        params.put("question_has_text", String.valueOf(questionHasText));
                                        params.put("question_text", questionText);
                                        params.put("answer_text", answerText);
                                        params.put("answer_has_text", String.valueOf(answerHasText));
                                        params.put("question_has_image", String.valueOf(questionHasImage));
                                        params.put("question_image_link", questionImageLink);
                                        params.put("answer_has_image", String.valueOf(answerHasImage));
                                        params.put("answer_image_link", answerImageLink);
                                        params.put("is_multiple_choice", String.valueOf(isMultipleChoice));
                                        params.put("has_choice_one", String.valueOf(hasChoiceOne));
                                        params.put("has_choice_two", String.valueOf(hasChoiceTwo));
                                        params.put("has_choice_three", String.valueOf(hasChoiceThree));
                                        params.put("has_choice_four", String.valueOf(hasChoiceFour));
                                        params.put("choice_one_text", choiceOneText);
                                        params.put("choice_two_text", choiceTwoText);
                                        params.put("choice_three_text", choiceThreeText);
                                        params.put("choice_four_text", choiceFourText);
                                        params.put("choice_one_is_answer", String.valueOf(choiceOneIsAnswer));
                                        params.put("choice_two_is_answer", String.valueOf(choiceTwoIsAnswer));
                                        params.put("choice_three_is_answer", String.valueOf(choiceThreeIsAnswer));
                                        params.put("choice_four_is_answer", String.valueOf(choiceFourIsAnswer));

                                        params.put("question_bank_id", String.valueOf(questionBankId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "difficulty " + String.valueOf(difficulty));
                                        Log.d(TAG, "time_needed " + String.valueOf(timeNeeded));
                                        Log.d(TAG, "question_has_text " + String.valueOf(questionHasText));
                                        Log.d(TAG, "question_text " + questionText);
                                        Log.d(TAG, "answer_text " + answerText);
                                        Log.d(TAG, "answer_has_text " + String.valueOf(answerHasText));
                                        Log.d(TAG, "question_has_image " + String.valueOf(questionHasImage));
                                        Log.d(TAG, "question_image_link " + questionImageLink);
                                        Log.d(TAG, "answer_has_image " + String.valueOf(answerHasImage));
                                        Log.d(TAG, "answer_image_link " + answerImageLink);
                                        Log.d(TAG, "is_multiple_choice " + String.valueOf(isMultipleChoice));
                                        Log.d(TAG, "has_choice_one " + String.valueOf(hasChoiceOne));
                                        Log.d(TAG, "has_choice_two " + String.valueOf(hasChoiceTwo));
                                        Log.d(TAG, "has_choice_three " + String.valueOf(hasChoiceThree));
                                        Log.d(TAG, "has_choice_four " + String.valueOf(hasChoiceFour));
                                        Log.d(TAG, "choice_one_text " + choiceOneText);
                                        Log.d(TAG, "choice_two_text " + choiceTwoText);
                                        Log.d(TAG, "choice_three_text " + choiceThreeText);
                                        Log.d(TAG, "choice_four_text " + choiceFourText);
                                        Log.d(TAG, "choice_one_is_answer " + String.valueOf(choiceOneIsAnswer));
                                        Log.d(TAG, "choice_two_is_answer " + String.valueOf(choiceTwoIsAnswer));
                                        Log.d(TAG, "choice_three_is_answer " + String.valueOf(choiceThreeIsAnswer));
                                        Log.d(TAG, "choice_four_is_answer " + String.valueOf(choiceFourIsAnswer));

                                        Log.d(TAG, "question_bank_id " + String.valueOf(questionBankId));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
                                        Log.d(TAG, "Response EXAMS_CREATE_UPDATE_QUESTION_BANK_QUESTION " + response);
                                        fabSend.setEnabled(true);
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
                                                    setSnackbar("Question has been added/updated", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar("Unable to create or update question. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create or update question. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create or update question. Please try again", "alert");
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
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("difficulty", String.valueOf(difficulty));
                                        params.put("time_needed", String.valueOf(timeNeeded));
                                        params.put("question_has_text", String.valueOf(questionHasText));
                                        params.put("question_text", questionText);
                                        params.put("answer_text", answerText);
                                        params.put("answer_has_text", String.valueOf(answerHasText));
                                        params.put("question_has_image", String.valueOf(questionHasImage));
                                        params.put("question_image_link", questionImageLink);
                                        params.put("answer_has_image", String.valueOf(answerHasImage));
                                        params.put("answer_image_link", answerImageLink);
                                        params.put("is_multiple_choice", String.valueOf(isMultipleChoice));
                                        params.put("has_choice_one", String.valueOf(hasChoiceOne));
                                        params.put("has_choice_two", String.valueOf(hasChoiceTwo));
                                        params.put("has_choice_three", String.valueOf(hasChoiceThree));
                                        params.put("has_choice_four", String.valueOf(hasChoiceFour));
                                        params.put("choice_one_text", choiceOneText);
                                        params.put("choice_two_text", choiceTwoText);
                                        params.put("choice_three_text", choiceThreeText);
                                        params.put("choice_four_text", choiceFourText);
                                        params.put("choice_one_is_answer", String.valueOf(choiceOneIsAnswer));
                                        params.put("choice_two_is_answer", String.valueOf(choiceTwoIsAnswer));
                                        params.put("choice_three_is_answer", String.valueOf(choiceThreeIsAnswer));
                                        params.put("choice_four_is_answer", String.valueOf(choiceFourIsAnswer));

                                        params.put("question_bank_id", String.valueOf(questionBankId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "difficulty " + String.valueOf(difficulty));
                                        Log.d(TAG, "time_needed " + String.valueOf(timeNeeded));
                                        Log.d(TAG, "question_has_text " + String.valueOf(questionHasText));
                                        Log.d(TAG, "question_text " + questionText);
                                        Log.d(TAG, "answer_text " + answerText);
                                        Log.d(TAG, "answer_has_text " + String.valueOf(answerHasText));
                                        Log.d(TAG, "question_has_image " + String.valueOf(questionHasImage));
                                        Log.d(TAG, "question_image_link " + questionImageLink);
                                        Log.d(TAG, "answer_has_image " + String.valueOf(answerHasImage));
                                        Log.d(TAG, "answer_image_link " + answerImageLink);
                                        Log.d(TAG, "is_multiple_choice " + String.valueOf(isMultipleChoice));
                                        Log.d(TAG, "has_choice_one " + String.valueOf(hasChoiceOne));
                                        Log.d(TAG, "has_choice_two " + String.valueOf(hasChoiceTwo));
                                        Log.d(TAG, "has_choice_three " + String.valueOf(hasChoiceThree));
                                        Log.d(TAG, "has_choice_four " + String.valueOf(hasChoiceFour));
                                        Log.d(TAG, "choice_one_text " + choiceOneText);
                                        Log.d(TAG, "choice_two_text " + choiceTwoText);
                                        Log.d(TAG, "choice_three_text " + choiceThreeText);
                                        Log.d(TAG, "choice_four_text " + choiceFourText);
                                        Log.d(TAG, "choice_one_is_answer " + String.valueOf(choiceOneIsAnswer));
                                        Log.d(TAG, "choice_two_is_answer " + String.valueOf(choiceTwoIsAnswer));
                                        Log.d(TAG, "choice_three_is_answer " + String.valueOf(choiceThreeIsAnswer));
                                        Log.d(TAG, "choice_four_is_answer " + String.valueOf(choiceFourIsAnswer));

                                        Log.d(TAG, "question_bank_id " + String.valueOf(questionBankId));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a question bank question";
            chapterId = getIntent().getIntExtra("chapter_id", 0);
        } else {
            /*Get individual subject*/
            questionBankId = getIntent().getIntExtra("question_bank_id", 0);
            activityTitle = "Edit - Question bank question";
            if (questionBankId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewQuestionBankQuestionActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching question bank question details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + EXAMS_GET_INDIVIDUAL_QUESTION_BANK_QUESTION;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_QUESTION_BANK_QUESTION " + response);
                            performOnResponseMethod(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get question bank question details. Please try again", "info");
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

                            params.put("question_bank_id", String.valueOf(questionBankId));
                            Log.d(TAG, "question_bank_id " + String.valueOf(questionBankId));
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
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM " + response);
                            performOnResponseMethod(response, context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get plan details. Please try again", "info");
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

                            params.put("question_bank_id", String.valueOf(questionBankId));
                            Log.d(TAG, "question_bank_id " + String.valueOf(questionBankId));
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
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.hide();
                    } else {
                        if (isCreator > 0) {
                            fabEdit.show();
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

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualQuestionBankQuestionModel individualQuestionBankQuestionModel;

        if (!response.isEmpty()) {
            IndividualQuestionBankQuestionObjectModel individualQuestionBankQuestionObjectModel = mGson.fromJson(response, IndividualQuestionBankQuestionObjectModel.class);
            error = individualQuestionBankQuestionObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get question bank question details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualQuestionBankQuestionModel = individualQuestionBankQuestionObjectModel.getIndividualQuestionBankQuestionModel();
                if (individualQuestionBankQuestionModel != null) {
                    /*Set model variables and call setView*/
                    questionBankId = individualQuestionBankQuestionModel.getQuestionBankId();
                    schoolId = individualQuestionBankQuestionModel.getSchoolId();

                    isPublic = individualQuestionBankQuestionModel.getIsPublic();
                    chapterId = individualQuestionBankQuestionModel.getChapterId();
                    chapterName = individualQuestionBankQuestionModel.getChapterName();
                    chapterAbb = individualQuestionBankQuestionModel.getChapterAbb();
                    chapterHasImage = individualQuestionBankQuestionModel.getChapterHasImage();
                    chapterImageLink = individualQuestionBankQuestionModel.getChapterImageLink();

                    subjectId = individualQuestionBankQuestionModel.getSubjectId();
                    subjectTitle = individualQuestionBankQuestionModel.getSubjectTitle();
                    subjectAbb = individualQuestionBankQuestionModel.getSubjectAbb();
                    subjectHasImage = individualQuestionBankQuestionModel.getSubjectHasImage();
                    subjectImageLink = individualQuestionBankQuestionModel.getSubjectImageLink();

                    isDeleted = individualQuestionBankQuestionModel.getIsDeleted();

                    createdByUserName = individualQuestionBankQuestionModel.getCreatedByUserName();
                    createdByUserHasImage = individualQuestionBankQuestionModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualQuestionBankQuestionModel.getCreatedByUserImageLink();
                    createdByUserAbb = individualQuestionBankQuestionModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualQuestionBankQuestionModel.getCreatedByUserSubAccountType();
                    createdByUserDescription = individualQuestionBankQuestionModel.getCreatedByUserDescription();

                    isCreator = individualQuestionBankQuestionModel.getIsCreator();

                    dateCreated = individualQuestionBankQuestionModel.getDateCreated();
                    dateModified = individualQuestionBankQuestionModel.getDateModified();

                    usedCount = individualQuestionBankQuestionModel.getUsedCount();
                    difficulty = individualQuestionBankQuestionModel.getDifficulty();
                    timeNeeded = individualQuestionBankQuestionModel.getTimeNeeded();
                    questionHasText = individualQuestionBankQuestionModel.getQuestionHasText();
                    questionText = individualQuestionBankQuestionModel.getQuestionText();
                    answerHasText = individualQuestionBankQuestionModel.getAnswerHasText();
                    answerText = individualQuestionBankQuestionModel.getAnswerText();
                    questionHasImage = individualQuestionBankQuestionModel.getQuestionHasImage();
                    questionImageLink = individualQuestionBankQuestionModel.getQuestionImageLink();
                    answerHasImage = individualQuestionBankQuestionModel.getAnswerHasImage();
                    answerImageLink = individualQuestionBankQuestionModel.getAnswerImageLink();
                    isMultipleChoice = individualQuestionBankQuestionModel.getIsMultipleChoice();
                    hasChoiceOne = individualQuestionBankQuestionModel.getHasChoiceOne();
                    hasChoiceTwo = individualQuestionBankQuestionModel.getHasChoiceTwo();
                    hasChoiceThree = individualQuestionBankQuestionModel.getHasChoiceThree();
                    hasChoiceFour = individualQuestionBankQuestionModel.getHasChoiceFour();
                    choiceOneIsAnswer = individualQuestionBankQuestionModel.getChoiceOneIsAnswer();
                    choiceTwoIsAnswer = individualQuestionBankQuestionModel.getChoiceTwoIsAnswer();
                    choiceThreeIsAnswer = individualQuestionBankQuestionModel.getChoiceThreeIsAnswer();
                    choiceFourIsAnswer = individualQuestionBankQuestionModel.getChoiceFourIsAnswer();
                    choiceOneText = individualQuestionBankQuestionModel.getDateCreated();
                    choiceTwoText = individualQuestionBankQuestionModel.getDateCreated();
                    choiceThreeText = individualQuestionBankQuestionModel.getDateCreated();
                    choiceFourText = individualQuestionBankQuestionModel.getDateCreated();

                    if (subjectId != 0) {
                        subjectSelected = true;
                    }

                    if (chapterId != 0) {
                        chapterSelected = true;
                    }

                    if (schoolId == SCHOOL_ID) {
                        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                            isCreator = 1;
                        }
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get question bank question details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get question bank question details. Please try again", "info");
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_QUESTION_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case REQUEST_ANSWER_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case UCrop.REQUEST_CROP: {
                    switch (imageSelectionTypeSquare) {
                        case 0: {
                            handleQuestionSquareCropResult(data);
                        }
                        break;

                        case 1: {
                            handleAnswerSquareCropResult(data);
                        }
                        break;
                    }
                }
                break;

                case REQUEST_QUESTION_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_QUESTION_SQUARE_PICTURE_SELECTED");
                    questionImageLink = data.getStringExtra("file_path");

                    if (questionImageLink != null) {
                        questionImageSelected = true;
                        if (questionImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(questionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewQuestionImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(questionImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewQuestionImage);
                        }
                    } else {
                        questionImageSelected = false;
                        Glide.with(imageViewQuestionImage.getContext()).clear(
                                imageViewQuestionImage.getRootView());
                        imageViewQuestionImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }
                }
                break;

                case REQUEST_ANSWER_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_ANSWER_SQUARE_PICTURE_SELECTED");
                    answerImageLink = data.getStringExtra("file_path");

                    if (answerImageLink != null) {
                        answerImageSelected = true;
                        if (answerImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(answerImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewAnswerImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(answerImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewAnswerImage);
                        }
                    } else {
                        answerImageSelected = false;
                        Glide.with(imageViewAnswerImage.getContext()).clear(
                                imageViewAnswerImage.getRootView());
                        imageViewAnswerImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }
                }
                break;

                case REQUEST_SELECT_SUBJECT_FOR_TEACHER: {
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectId = data.getIntExtra("select_id", 0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;
                    chapterSelected = false;
                    setSnackbar("Subject selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_CHAPTER: {
                    chapterImageLink = data.getStringExtra("select_image_link");
                    chapterHasImage = data.getIntExtra("select_has_image", 0);
                    chapterId = data.getIntExtra("select_id", 0);
                    chapterName = data.getStringExtra("select_title");
                    chapterAbb = data.getStringExtra("select_abb");
                    chapterSelected = true;
                    setSnackbar("Chapter selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_SUBJECT_FOR_TEACHER) {
                subjectSelected = false;
                chapterSelected = false;
                setSnackbar("Failed to select subject", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_CHAPTER) {
                chapterSelected = false;
                setSnackbar("Failed to select chapter", "alert");
                setViews(this);
            }else if(requestCode == REQUEST_QUESTION_SQUARE_PICTURE_SELECTED){
                questionImageSelected = false;
            }else if(requestCode == REQUEST_ANSWER_SQUARE_PICTURE_SELECTED){
                answerImageSelected = false;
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

    private void pickQuestionSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_QUESTION_SQUARE_SELECT_PICTURE);
        }
    }

    private void pickAnswerSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_ANSWER_SQUARE_SELECT_PICTURE);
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
                            ActivityCompat.requestPermissions(CreateEditViewQuestionBankQuestionActivity.this,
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

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(1, 1);

        //uCrop = basisConfig(uCrop);
        //uCrop = advancedConfig(uCrop);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditViewQuestionBankQuestionActivity.this);
    }

    private void handleQuestionSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String questionForFileTemp = String.valueOf(System.currentTimeMillis());
            String questionForFile = "question_" + questionForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("question_bank");
            String fileName = "question_bank_question_image_userId_" + String.valueOf(USER_ID) + "_" + questionForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewQuestionBankQuestionActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewQuestionBankQuestionActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_QUESTION_SQUARE_PICTURE_SELECTED);
        }
    }

    private void handleAnswerSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String answerForFileTemp = String.valueOf(System.currentTimeMillis());
            String answerForFile = "answer_" + answerForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("question_bank");
            String fileName = "question_bank_question_image_userId_" + String.valueOf(USER_ID) + "_" + answerForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewQuestionBankQuestionActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewQuestionBankQuestionActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_ANSWER_SQUARE_PICTURE_SELECTED);
        }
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewSettings.setVisibility(VISIBLE);
            cardViewQuestionImage.setVisibility(VISIBLE);
            cardViewAnswerImage.setVisibility(VISIBLE);
            cardViewQuestionText.setVisibility(VISIBLE);
            cardViewAnswerText.setVisibility(VISIBLE);
            cardViewChoiceOne.setVisibility(VISIBLE);
            cardViewChoiceTwo.setVisibility(VISIBLE);
            cardViewChoiceThree.setVisibility(VISIBLE);
            cardViewChoiceFour.setVisibility(VISIBLE);


            cardViewSubject.setVisibility(GONE);
            cardViewChapter.setVisibility(GONE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            textViewUsedCount.setVisibility(GONE);

            fabEdit.hide();
        } else {
            cardViewSettings.setVisibility(VISIBLE);
            cardViewQuestionImage.setVisibility(VISIBLE);
            cardViewAnswerImage.setVisibility(VISIBLE);
            cardViewQuestionText.setVisibility(VISIBLE);
            cardViewAnswerText.setVisibility(VISIBLE);
            cardViewChoiceOne.setVisibility(VISIBLE);
            cardViewChoiceTwo.setVisibility(VISIBLE);
            cardViewChoiceThree.setVisibility(VISIBLE);
            cardViewChoiceFour.setVisibility(VISIBLE);

            cardViewSubject.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            textViewUsedCount.setVisibility(VISIBLE);
            
            if (isCreator > 0) {
                fabEdit.show();
            } else {
                fabEdit.hide();
            }
        }

        if (canEdit) {
            checkBoxIsMultipleChoice.setEnabled(true);
            checkBoxIsPublic.setEnabled(true);
            checkBoxDelete.setEnabled(true);

            checkBoxAnswerHasImage.setEnabled(true);
            checkBoxQuestionHasImage.setEnabled(true);
            checkBoxQuestionHasText.setEnabled(true);
            checkBoxAnswerHasText.setEnabled(true);

            checkBoxHasChoiceThree.setEnabled(true);
            checkBoxHasChoiceFour.setEnabled(true);

            checkBoxChoiceOneIs.setEnabled(true);
            checkBoxChoiceTwoIs.setEnabled(true);
            checkBoxChoiceThreeIs.setEnabled(true);
            checkBoxChoiceFourIs.setEnabled(true);

            textInputLayoutDifficulty.setEnabled(true);
            editTextDifficulty.setEnabled(true);
            textInputLayoutTimeNeeded.setEnabled(true);
            editTextTimeNeeded.setEnabled(true);
            textInputLayoutQuestionText.setEnabled(true);
            editTextQuestionText.setEnabled(true);
            textInputLayoutAnswerText.setEnabled(true);
            editTextAnswerText.setEnabled(true);
            textInputLayoutChoiceOne.setEnabled(true);
            editTextChoiceOne.setEnabled(true);
            textInputLayoutChoiceTwo.setEnabled(true);
            editTextChoiceTwo.setEnabled(true);
            textInputLayoutChoiceThree.setEnabled(true);
            editTextChoiceThree.setEnabled(true);
            textInputLayoutChoiceFour.setEnabled(true);
            editTextChoiceFour.setEnabled(true);

            buttonSelectChapter.setEnabled(true);
            buttonSelectSubject.setEnabled(true);

            buttonSelectChapter.setVisibility(VISIBLE);
            buttonSelectSubject.setVisibility(VISIBLE);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsMultipleChoice.setEnabled(false);
            checkBoxIsPublic.setEnabled(false);
            checkBoxDelete.setEnabled(false);

            checkBoxAnswerHasImage.setEnabled(false);
            checkBoxQuestionHasImage.setEnabled(false);
            checkBoxQuestionHasText.setEnabled(false);
            checkBoxAnswerHasText.setEnabled(false);

            checkBoxHasChoiceThree.setEnabled(false);
            checkBoxHasChoiceFour.setEnabled(false);

            checkBoxChoiceOneIs.setEnabled(false);
            checkBoxChoiceTwoIs.setEnabled(false);
            checkBoxChoiceThreeIs.setEnabled(false);
            checkBoxChoiceFourIs.setEnabled(false);

            textInputLayoutDifficulty.setEnabled(false);
            editTextDifficulty.setEnabled(false);
            textInputLayoutTimeNeeded.setEnabled(false);
            editTextTimeNeeded.setEnabled(false);
            textInputLayoutQuestionText.setEnabled(false);
            editTextQuestionText.setEnabled(false);
            textInputLayoutAnswerText.setEnabled(false);
            editTextAnswerText.setEnabled(false);
            textInputLayoutChoiceOne.setEnabled(false);
            editTextChoiceOne.setEnabled(false);
            textInputLayoutChoiceTwo.setEnabled(false);
            editTextChoiceTwo.setEnabled(false);
            textInputLayoutChoiceThree.setEnabled(false);
            editTextChoiceThree.setEnabled(false);
            textInputLayoutChoiceFour.setEnabled(false);
            editTextChoiceFour.setEnabled(false);

            buttonSelectChapter.setEnabled(false);
            buttonSelectSubject.setEnabled(false);

            buttonSelectChapter.setVisibility(GONE);
            buttonSelectSubject.setVisibility(GONE);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if(editTextQuestionText.getText().toString().equals("")){
            if (!questionText.equalsIgnoreCase("")) {
                editTextQuestionText.setText(questionText);
            }
        }

        if(editTextAnswerText.getText().toString().equals("")){
            if (!answerText.equalsIgnoreCase("")) {
                editTextAnswerText.setText(answerText);
            }
        }

        if(editTextChoiceOne.getText().toString().equals("")){
            if (!choiceOneText.equalsIgnoreCase("")) {
                editTextChoiceOne.setText(choiceOneText);
            }
        }


        if(editTextChoiceTwo.getText().toString().equals("")){
            if (!choiceTwoText.equalsIgnoreCase("")) {
                editTextChoiceTwo.setText(choiceTwoText);
            }
        }


        if(editTextChoiceThree.getText().toString().equals("")){
            if (!choiceThreeText.equalsIgnoreCase("")) {
                editTextChoiceThree.setText(choiceThreeText);
            }
        }


        if(editTextChoiceFour.getText().toString().equals("")){
            if (!choiceFourText.equalsIgnoreCase("")) {
                editTextChoiceFour.setText(choiceFourText);
            }
        }


        editTextDifficulty.setText(String.valueOf(difficulty));
        editTextTimeNeeded.setText(String.valueOf(timeNeeded));

        textViewUsedCount.setText("Used count - "+String.valueOf(usedCount));

        if(isMultipleChoice > 0){
            cardViewChoiceOne.setVisibility(VISIBLE);
            cardViewChoiceTwo.setVisibility(VISIBLE);
            cardViewChoiceThree.setVisibility(VISIBLE);
            cardViewChoiceFour.setVisibility(VISIBLE);
        }else{
            cardViewChoiceOne.setVisibility(GONE);
            cardViewChoiceTwo.setVisibility(GONE);
            cardViewChoiceThree.setVisibility(GONE);
            cardViewChoiceFour.setVisibility(GONE);
        }

        if(questionHasText > 0){
            checkBoxQuestionHasText.setChecked(true);
            AnimationHelper.expand(textInputLayoutQuestionText);
        }else{
            checkBoxQuestionHasText.setChecked(false);
            AnimationHelper.collapse(textInputLayoutQuestionText);
        }

        if(answerHasText > 0){
            checkBoxAnswerHasText.setChecked(true);
            AnimationHelper.expand(textInputLayoutAnswerText);
        }else{
            checkBoxAnswerHasText.setChecked(false);
            AnimationHelper.collapse(textInputLayoutAnswerText);
        }

        if(questionHasImage > 0){
            AnimationHelper.expand(squareLayoutQuestionImage);
        }else{
            AnimationHelper.collapse(squareLayoutQuestionImage);
        }

        if(answerHasImage > 0){
            AnimationHelper.expand(squareLayoutAnswerImage);
        }else{
            AnimationHelper.collapse(squareLayoutAnswerImage);
        }

        if (isDeleted > 0) {
            checkBoxDelete.setChecked(true);
        } else {
            checkBoxDelete.setChecked(false);
        }

        if (isPublic > 0) {
            checkBoxIsPublic.setChecked(true);
        } else {
            checkBoxIsPublic.setChecked(false);
        }

        if (isMultipleChoice > 0) {
            checkBoxIsMultipleChoice.setChecked(true);
        } else {
            checkBoxIsMultipleChoice.setChecked(false);
        }

        if(choiceOneIsAnswer > 0){
            checkBoxChoiceOneIs.setChecked(true);
        } else {
            checkBoxChoiceOneIs.setChecked(false);
        }

        if(choiceTwoIsAnswer > 0){
            checkBoxChoiceTwoIs.setChecked(true);
        } else {
            checkBoxChoiceTwoIs.setChecked(false);
        }

        if(choiceThreeIsAnswer > 0){
            checkBoxChoiceThreeIs.setChecked(true);
        } else {
            checkBoxChoiceThreeIs.setChecked(false);
        }

        if(choiceFourIsAnswer > 0){
            checkBoxChoiceFourIs.setChecked(true);
        } else {
            checkBoxChoiceFourIs.setChecked(false);
        }

        if(hasChoiceThree > 0){
            checkBoxHasChoiceThree.setChecked(true);
            AnimationHelper.expand(linearLayoutChoiceThree);
        } else {
            checkBoxHasChoiceThree.setChecked(false);
            AnimationHelper.collapse(linearLayoutChoiceThree);
        }

        if(hasChoiceFour > 0){
            checkBoxHasChoiceFour.setChecked(true);
            AnimationHelper.expand(linearLayoutChoiceFour);
        } else {
            checkBoxHasChoiceFour.setChecked(false);
            AnimationHelper.collapse(linearLayoutChoiceFour);
        }

        if (subjectSelected) {
            Log.d(TAG, "subjectSelected is true");
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        } else {
            Log.d(TAG, "subjectSelected is false");
            AnimationHelper.collapse(linearLayoutMainSubject);
            buttonSelectSubject.setText("Select subject");
        }

        if (chapterSelected) {
            Log.d(TAG, "chapterSelected is true");
            AnimationHelper.expand(linearLayoutMainChapter);

            buttonSelectChapter.setText("Change chapter");
        } else {
            Log.d(TAG, "chapterSelected is false");
            buttonSelectChapter.setText("Select chapter");
            AnimationHelper.collapse(linearLayoutMainChapter);
        }

        if (questionImageLink != null) {
            if (questionImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(questionImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewQuestionImage);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(questionImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewQuestionImage);
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewQuestionImage.getContext()).clear(
                    imageViewQuestionImage.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewQuestionImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (answerImageLink != null) {
            if (answerImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(answerImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewAnswerImage);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(answerImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewAnswerImage);
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewAnswerImage.getContext()).clear(
                    imageViewAnswerImage.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewAnswerImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        textViewSubjectTitle.setText(subjectTitle);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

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


        textViewChapterTitle.setText(chapterName);
        textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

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

            textViewAbbChapter.setText(chapterAbb);
            textViewAbbChapter.setTypeface(mTypefaceHeading);
            textViewAbbChapter.setTextColor(ContextCompat.getColor(textViewAbbChapter.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewChapter.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewChapter.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbChapter.setBackground(ContextCompat.getDrawable(textViewAbbChapter.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (createdByUserHasImage > 0) {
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

        } else {
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByUserAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewUserDescription.setText(createdByUserDescription);
        textViewUserDescription.setTypeface(mTypefaceHeading);
        textViewUserDescription.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(), ColorProvider.ColorPrimaryText()));

        textViewCreatedByName.setText(createdByUserName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(), ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(dateModified);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(dateCreated);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
