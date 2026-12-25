package in.thinktek.aayaa.ui.activity.createEditView.appStructure;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBJECTS_CREATE_UPDATE_SUBJECT;
import static in.thinktek.aayaa.tools.AppConstants.SUBJECTS_GET_INDIVIDUAL_SUBJECT;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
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
import in.thinktek.aayaa.model.individual.appStructure.IndividualSubjectModel;
import in.thinktek.aayaa.model.individual.appStructure.IndividualSubjectObjectModel;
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

public class CreateEditAppStructureSubjectActivity extends AppCompatActivity {
    private static final String TAG = CreateEditAppStructureSubjectActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag,textViewStreamTag,textViewAbbStream,textViewStreamTitle,
            textViewCourseTag, textViewAbbCourse,textViewCourseTitle, textViewCourseYearTag, textViewAbbCourseYear,
            textViewCourseYearTitle,textViewCourseSemTag,textViewAbbCourseSem, textViewCourseSemTitle,
            textViewCourseUnitTag,textViewAbbCourseUnit,textViewCourseUnitTitle,
    textViewLowTag,textViewAverageTag,textViewHighTag,textViewLow,textViewAverage,textViewHigh;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails, cardViewDelete, cardViewCreatedBy,
            cardViewStream,cardViewCourse,cardViewCourseYear,cardViewCourseSem,cardViewCourseUnit,cardViewIsOptional,
    cardViewExtras;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails,linearLayoutMainCreatedBy,
            linearLayoutMainStream,linearLayoutMainCourse,linearLayoutMainCourseYear,linearLayoutMainCourseSem,
            linearLayoutMainCourseUnit,linearLayoutResultStats,linearLayoutMainHasCourseSem,linearLayoutMainHasCourseUnit;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxHasImage,checkBoxDelete,checkBoxHasCourseSem,checkBoxHasCourseUnit,checkBoxIsOptional;
    private RelativeLayout relativeLayoutImage,relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy,relativeLayoutImageMainStream,
            relativeLayoutOuterCircleImageViewStream, relativeLayoutInnerTextViewStream,
            relativeLayoutImageMainCourse,relativeLayoutOuterCircleImageViewCourse,
            relativeLayoutInnerTextViewCourse, relativeLayoutImageMainCourseYear,relativeLayoutOuterCircleImageViewCourseYear,
            relativeLayoutInnerTextViewCourseYear,relativeLayoutImageMainCourseSem,relativeLayoutOuterCircleImageViewCourseSem,
            relativeLayoutInnerTextViewCourseSem,relativeLayoutImageMainCourseUnit,relativeLayoutOuterCircleImageViewCourseUnit,
            relativeLayoutInnerTextViewCourseUnit;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView,circleImageViewPicCreatedBy,circleImageViewPicStream,
            circleImageViewPicCourse,circleImageViewPicCourseYear,circleImageViewPicCourseSem,
            circleImageViewPicCourseUnit;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutAbb, textInputLayoutDescription;
    private EditText editTextTitle, editTextAbb, editTextDescription;
    private String courseImageLink = "", courseSemTitle = "", courseAbb = "",
            courseYearImageLink = "", courseYearAbb = "", courseTitle = "", courseSemAbb = "",subjectTitle = "",
            subjectAbb = "",subjectDescription = "",courseUnitImageLink = "", courseUnitAbb = "";
    private AyaRealtimeNode databaseReference, databaseReferenceSquareProfile;

    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false,
            streamSelected = false, courseSelected = false, courseYearSelected = false,
            courseSemSelected = false,courseUnitSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_STREAM = 333;
    private static final int REQUEST_SELECT_COURSE = 444;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;
    private static final int REQUEST_SELECT_COURSE_SEM = 666;
    private static final int REQUEST_SELECT_COURSE_UNIT = 777;
    private String type = "create",activityTitle,streamImageLink = "",streamTitle = "",
            streamAbb = "",courseYearTitle = "",courseSemImageLink = "",subjectImageLink = "",
            courseUnitTitle = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectStream,buttonSelectCourse,buttonSelectCourseYear,buttonSelectCourseSem,
            buttonSelectCourseUnit;
    int courseId = 0,courseHasImage = 0,isDeleted = 0,streamId = 0,streamHasImage = 0,
            courseYearId = 0,courseYearHasImage = 0,
            courseSemHasImage = 0,subjectHasImage = 0,
            courseUnitId = 0,courseUnitHasImage = 0,hasCourseSem = 0,hasCourseUnit = 0;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "";
    int createdByHasImage = 0,courseSemId = 0,subjectId = 0,isOptional = 0;
    double aayaaExamAverage = 0,aayaaExamHigh = 0,aayaaExamLow = 0;

    Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                setTheme(R.style.MaleStudentTheme);
            }break;

            case "FemaleStudent":
            case "FemaleStudentSr": {
                setTheme(R.style.FemaleStudentTheme);
            }break;

            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                setTheme(R.style.TeacherTheme);
            }break;

            case "GuardianTypeA":
            case "GuardianTypeB": {
                setTheme(R.style.GuardianTheme);
            }break;

            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                setTheme(R.style.StaffTheme);
            }break;

            case "Principal": {
                setTheme(R.style.PrincipalTheme);
            }break;

            case "ExStudentMale": {
                setTheme(R.style.ExStudentMaleTheme);
            }break;

            case "ExStudentFemale": {
                setTheme(R.style.ExStudentFemaleTheme);
            }break;

            case "SchoolAdmin": {
                setTheme(R.style.SchoolAdmin);
            }break;

            case "Guest": {
                setTheme(R.style.GuestTheme);
            }break;

            case "Main": {
                setTheme(R.style.MainTheme);
            }break;

            case "Trustee": {
                setTheme(R.style.Trustee);
            }break;

            case "Restart": {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }break;

            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }
        
        setContentView(R.layout.activity_create_edit_app_structure_subject);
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

        databaseReference = FirebaseRealtimeAdapter.getReference().child("app").child("images");
        databaseReferenceSquareProfile = databaseReference.child("subject");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);

        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);

        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);

        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewIsOptional = findViewById(R.id.card_view_is_optional);
        checkBoxIsOptional = findViewById(R.id.check_box_is_optional);

        cardViewStream = findViewById(R.id.card_view_stream);
        textViewStreamTag = findViewById(R.id.text_view_stream_tag);
        linearLayoutMainStream = findViewById(R.id.linear_layout_main_stream);
        relativeLayoutImageMainStream = findViewById(R.id.relative_layout_image_main_stream);
        relativeLayoutOuterCircleImageViewStream = findViewById(R.id.relative_layout_outer_circle_image_view_stream);
        circleImageViewPicStream = findViewById(R.id.circle_image_view_pic_stream);
        relativeLayoutInnerTextViewStream = findViewById(R.id.relative_layout_inner_text_view_stream);
        textViewAbbStream = findViewById(R.id.text_view_abb_stream);
        textViewStreamTitle = findViewById(R.id.text_view_stream_title);
        buttonSelectStream = findViewById(R.id.button_select_stream);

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

        cardViewCourseSem = findViewById(R.id.card_view_course_sem);
        checkBoxHasCourseSem = findViewById(R.id.check_box_has_course_sem);
        linearLayoutMainHasCourseSem = findViewById(R.id.linear_layout_main_has_course_sem);
        textViewCourseSemTag = findViewById(R.id.text_view_course_sem_tag);
        linearLayoutMainCourseSem = findViewById(R.id.linear_layout_main_course_sem);
        relativeLayoutImageMainCourseSem = findViewById(R.id.relative_layout_image_main_course_sem);
        relativeLayoutOuterCircleImageViewCourseSem = findViewById(R.id.relative_layout_outer_circle_image_view_course_sem);
        circleImageViewPicCourseSem = findViewById(R.id.circle_image_view_pic_course_sem);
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
        circleImageViewPicCourseUnit = findViewById(R.id.circle_image_view_pic_course_unit);
        relativeLayoutInnerTextViewCourseUnit = findViewById(R.id.relative_layout_inner_text_view_course_unit);
        textViewAbbCourseUnit = findViewById(R.id.text_view_abb_course_unit);
        textViewCourseUnitTitle = findViewById(R.id.text_view_course_unit_title);
        buttonSelectCourseUnit = findViewById(R.id.button_select_course_unit);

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

        cardViewExtras = findViewById(R.id.card_view_extras);
        linearLayoutResultStats = findViewById(R.id.linear_layout_result_stats);
        textViewLowTag = findViewById(R.id.text_view_low_tag);
        textViewLow = findViewById(R.id.text_view_low);
        textViewAverageTag = findViewById(R.id.text_view_average_tag);
        textViewAverage = findViewById(R.id.text_view_average);
        textViewHighTag = findViewById(R.id.text_view_high_tag);
        textViewHigh = findViewById(R.id.text_view_high);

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
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)),
                    PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (subjectHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                }
            }
        });

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        checkBoxIsOptional.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsOptional.setTypeface(mTypefaceSubHeading);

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

        circleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(100);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Subject title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Subject title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Subject abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Subject abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Subject description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Subject description");
        }

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewIsOptional.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewExtras.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseYear.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseSem.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourseUnit.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
            cardViewExtras.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
            cardViewExtras.setVisibility(View.VISIBLE);
        }

        textViewLowTag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewLowTag.setTypeface(mTypefaceSubHeading);
        textViewAverageTag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewAverageTag.setTypeface(mTypefaceSubHeading);
        textViewHighTag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        textViewHighTag.setTypeface(mTypefaceSubHeading);

        textViewLow.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        textViewLow.setTypeface(mTypefaceHeading);
        textViewAverage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        textViewAverage.setTypeface(mTypefaceHeading);
        textViewHigh.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        textViewHigh.setTypeface(mTypefaceHeading);
        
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

        fabSend.setSize(FloatingActionButton.SIZE_MINI);
        fabEdit.setSize(FloatingActionButton.SIZE_MINI);

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(editTextTitle.getText().length() > 100){
                        setSnackbar("Subject title has to be less than 100 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Subject title cannot be blank ", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Subject abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Subject abbreviation cannot be blank ", "alert");
                    }else if (streamId == 0){
                        setSnackbar("Please select a stream ", "alert");
                    }else if(!streamSelected){
                        setSnackbar("Please select a stream ", "alert");
                    }else if (courseId == 0){
                        setSnackbar("Please select a course ", "alert");
                    }else if(!courseSelected){
                        setSnackbar("Please select a course ", "alert");
                    }else if (courseYearId == 0){
                        setSnackbar("Please select a course year ", "alert");
                    }else if(!courseYearSelected){
                        setSnackbar("Please select a course year ", "alert");
                    }else if (checkBoxHasCourseSem.isChecked() && (courseSemId == 0 || !courseSemSelected)){
                        setSnackbar("Please select a course sem ", "alert");
                    }else if (checkBoxHasCourseUnit.isChecked() && (courseUnitId == 0 || !courseUnitSelected)){
                        setSnackbar("Please select a course unit ", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditAppStructureSubjectActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new subject");
                            }else{
                                progressDialog.setTitle("Updating subject");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            subjectTitle = editTextTitle.getText().toString();
                            subjectAbb = editTextAbb.getText().toString();
                            subjectDescription = editTextDescription.getText().toString();
                            if(checkBoxHasImage.isChecked()){
                                subjectHasImage = 1;
                                subjectImageLink = subjectImageLink;
                            }else{
                                subjectHasImage = 0;
                                subjectImageLink = "";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if(checkBoxIsOptional.isChecked()){
                                isOptional = 1;
                            }else{
                                isOptional = 0;
                            }

                            if(checkBoxHasCourseSem.isChecked()){
                                hasCourseSem = 1;
                            }else{
                                hasCourseSem = 0;
                            }

                            if(checkBoxHasCourseUnit.isChecked()){
                                hasCourseUnit = 1;
                            }else{
                                hasCourseUnit = 0;
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + SUBJECTS_CREATE_UPDATE_SUBJECT;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if(IS_COMPRESSED > 0){
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SUBJECTS_CREATE_UPDATE_SUBJECT " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        fabSend.setEnabled(true);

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
                                                    setSnackbar("Subject has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create subject. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create subject. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create subject. Please try again","alert");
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
                                        params.put("subject_title", subjectTitle);
                                        params.put("subject_description", subjectDescription);
                                        params.put("subject_has_image", String.valueOf(subjectHasImage));
                                        params.put("subject_image_link", subjectImageLink);
                                        params.put("subject_abb", subjectAbb);
                                        params.put("is_optional", String.valueOf(isOptional));
                                        params.put("course_id", String.valueOf(courseId));
                                        params.put("course_year_id", String.valueOf(courseYearId));
                                        params.put("has_course_sem", String.valueOf(hasCourseSem));
                                        params.put("course_sem_id", String.valueOf(courseSemId));
                                        params.put("has_course_unit", String.valueOf(hasCourseUnit));
                                        params.put("course_unit_id", String.valueOf(courseUnitId));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("subject_id", String.valueOf(subjectId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subject_title " + subjectTitle);
                                        Log.d(TAG, "subject_description " + subjectDescription);
                                        Log.d(TAG, "subject_has_image " + String.valueOf(subjectHasImage));
                                        Log.d(TAG, "subject_image_link " + subjectImageLink);
                                        Log.d(TAG, "subject_abb " + subjectAbb);
                                        Log.d(TAG, "is_optional " + String.valueOf(isOptional));
                                        Log.d(TAG, "course_id " + String.valueOf(courseId));
                                        Log.d(TAG, "course_year_id " + String.valueOf(courseYearId));
                                        Log.d(TAG, "has_course_sem " + String.valueOf(hasCourseSem));
                                        Log.d(TAG, "course_sem_id " + String.valueOf(courseSemId));
                                        Log.d(TAG, "has_course_unit " + String.valueOf(hasCourseUnit));
                                        Log.d(TAG, "course_unit_id " + String.valueOf(courseUnitId));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                                        Log.d(TAG, "Response SUBJECTS_CREATE_UPDATE_SUBJECT " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        fabSend.setEnabled(true);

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
                                                    setSnackbar("Subject has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create subject. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create subject. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create subject. Please try again","alert");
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
                                        params.put("subject_title", subjectTitle);
                                        params.put("subject_description", subjectDescription);
                                        params.put("subject_has_image", String.valueOf(subjectHasImage));
                                        params.put("subject_image_link", subjectImageLink);
                                        params.put("subject_abb", subjectAbb);
                                        params.put("is_optional", String.valueOf(isOptional));
                                        params.put("course_id", String.valueOf(courseId));
                                        params.put("course_year_id", String.valueOf(courseYearId));
                                        params.put("has_course_sem", String.valueOf(hasCourseSem));
                                        params.put("course_sem_id", String.valueOf(courseSemId));
                                        params.put("has_course_unit", String.valueOf(hasCourseUnit));
                                        params.put("course_unit_id", String.valueOf(courseUnitId));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("subject_id", String.valueOf(subjectId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subject_title " + subjectTitle);
                                        Log.d(TAG, "subject_description " + subjectDescription);
                                        Log.d(TAG, "subject_has_image " + String.valueOf(subjectHasImage));
                                        Log.d(TAG, "subject_image_link " + subjectImageLink);
                                        Log.d(TAG, "subject_abb " + subjectAbb);
                                        Log.d(TAG, "is_optional " + String.valueOf(isOptional));
                                        Log.d(TAG, "course_id " + String.valueOf(courseId));
                                        Log.d(TAG, "course_year_id " + String.valueOf(courseYearId));
                                        Log.d(TAG, "has_course_sem " + String.valueOf(hasCourseSem));
                                        Log.d(TAG, "course_sem_id " + String.valueOf(courseSemId));
                                        Log.d(TAG, "has_course_unit " + String.valueOf(hasCourseUnit));
                                        Log.d(TAG, "course_unit_id " + String.valueOf(courseUnitId));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
            activityTitle = "Create a subject";
        }else{
            /*Get individual subject*/
            subjectId = getIntent().getIntExtra("subject_id",0);
            Log.d(TAG, "getIntExtra subjectId " + String.valueOf(subjectId));
            subjectTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ subjectTitle;
            if(subjectId > 0){
                progressDialog = new ProgressDialog(CreateEditAppStructureSubjectActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching subject details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SUBJECTS_GET_INDIVIDUAL_SUBJECT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SUBJECTS_GET_INDIVIDUAL_SUBJECT " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get subject details. Please try again","info");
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

                            params.put("subject_id", String.valueOf(subjectId));
                            Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }else{
                                setSnackbar("Retrying. Attempt number - "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SUBJECTS_GET_INDIVIDUAL_SUBJECT " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get subject details. Please try again","info");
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

                            params.put("subject_id", String.valueOf(subjectId));
                            Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }else{
                                setSnackbar("Retrying. Attempt number - "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                    Log.d(TAG, "keyboard is open");
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    fabEdit.setVisibility(View.VISIBLE);
                    Log.d(TAG, "keyboard is closed");
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void onResponseCall(Context context,String response){
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualSubjectModel individualSubjectModel;

        if (!response.isEmpty()) {
            IndividualSubjectObjectModel individualSubjectObjectModel = mGson.fromJson(response, IndividualSubjectObjectModel.class);
            error = individualSubjectObjectModel.isError();
            if(error){
                setSnackbar("Unable to get subject details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualSubjectModel = individualSubjectObjectModel.getIndividualSubjectModel();
                if(individualSubjectModel != null){
                    /*Set model variables and call setView*/
                    subjectId = individualSubjectModel.getSubjectId();
                    subjectTitle = individualSubjectModel.getSubjectTitle();
                    subjectDescription = individualSubjectModel.getSubjectDescription();
                    subjectAbb = individualSubjectModel.getSubjectAbb();
                    subjectHasImage = individualSubjectModel.getSubjectHasImage();
                    subjectImageLink = individualSubjectModel.getSubjectImageLink();
                    isOptional = individualSubjectModel.getIsOptional();

                    aayaaExamAverage = individualSubjectModel.getAayaaExamAverage();
                    aayaaExamHigh = individualSubjectModel.getAayaaExamHigh();
                    aayaaExamLow = individualSubjectModel.getAayaaExamLow();

                    isDeleted = individualSubjectModel.getIsDeleted();
                    createdByName = individualSubjectModel.getCreatedByUserName();
                    createdByHasImage = individualSubjectModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualSubjectModel.getCreatedByUserImageLink();
                    createdByAbb = individualSubjectModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualSubjectModel.getCreatedByUserSubAccountType();
                    createdByDate = individualSubjectModel.getDateCreated();
                    createdByDateTag = individualSubjectModel.getDateModified();

                    streamId = individualSubjectModel.getStreamId();
                    streamTitle = individualSubjectModel.getStreamTitle();
                    streamAbb = individualSubjectModel.getStreamAbb();
                    streamHasImage = individualSubjectModel.getStreamHasImage();
                    streamImageLink = individualSubjectModel.getStreamImageLink();

                    courseId = individualSubjectModel.getCourseId();
                    courseTitle = individualSubjectModel.getCourseTitle();
                    courseAbb = individualSubjectModel.getCourseAbb();
                    courseHasImage = individualSubjectModel.getCourseHasImage();
                    courseImageLink = individualSubjectModel.getCourseImageLink();

                    courseYearId = individualSubjectModel.getCourseYearId();
                    courseYearTitle = individualSubjectModel.getCourseYearTitle();
                    courseYearAbb = individualSubjectModel.getCourseYearAbb();
                    courseYearHasImage = individualSubjectModel.getCourseYearHasImage();
                    courseYearImageLink = individualSubjectModel.getCourseYearImageLink();

                    hasCourseSem = individualSubjectModel.getHasCourseSem();
                    courseSemId = individualSubjectModel.getCourseSemId();
                    courseSemTitle = individualSubjectModel.getCourseSemTitle();
                    courseSemAbb = individualSubjectModel.getCourseSemAbb();
                    courseSemHasImage = individualSubjectModel.getCourseSemHasImage();
                    courseSemImageLink = individualSubjectModel.getCourseSemImageLink();

                    hasCourseUnit = individualSubjectModel.getHasCourseUnit();
                    courseUnitId = individualSubjectModel.getCourseUnitId();
                    courseUnitTitle = individualSubjectModel.getCourseUnitTitle();
                    courseUnitAbb = individualSubjectModel.getCourseUnitAbb();
                    courseUnitHasImage = individualSubjectModel.getCourseUnitHasImage();
                    courseUnitImageLink = individualSubjectModel.getCourseUnitImageLink();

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

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get subject details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get subject details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);

            checkBoxHasCourseSem.setEnabled(true);
            checkBoxHasCourseUnit.setEnabled(true);
            checkBoxIsOptional.setEnabled(true);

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

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);

            circleImageView.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);

            checkBoxHasCourseSem.setEnabled(false);
            checkBoxHasCourseUnit.setEnabled(false);
            checkBoxIsOptional.setEnabled(false);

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

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);

            circleImageView.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!subjectTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(subjectTitle);
        }

        if (!subjectAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(subjectAbb);
        }

        if (!subjectDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(subjectDescription);
        }

        if(subjectHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(isOptional > 0){
            checkBoxIsOptional.setChecked(true);
        }else{
            checkBoxIsOptional.setChecked(false);
        }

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

        /*Circle Image Code*/
        if (subjectHasImage > 0) {
            if (subjectImageLink != null) {
                if (subjectImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(subjectImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(subjectImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageView.getContext()).clear(
                        circleImageView.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if(streamSelected){
            if(streamHasImage > 0){
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.VISIBLE);
                circleImageViewPicStream.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStream.setVisibility(View.GONE);
                textViewAbbStream.setVisibility(View.GONE);

                if (streamImageLink != null) {
                    if (streamImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(streamImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicStream);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(streamImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStream);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicStream.getContext()).clear(
                            circleImageViewPicStream.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicStream.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicStream.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicStream.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewStream.setVisibility(View.GONE);
                circleImageViewPicStream.setVisibility(View.GONE);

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

            textViewCourseTitle.setText(courseTitle);
            textViewCourseTitle.setTypeface(mTypefaceHeading);
            textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                circleImageViewPicCourseYear.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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

            textViewCourseYearTitle.setText(courseYearTitle);
            textViewCourseYearTitle.setTypeface(mTypefaceHeading);
            textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(courseSemSelected){
            if(courseSemHasImage > 0){
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.VISIBLE);
                circleImageViewPicCourseSem.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseSem.setVisibility(View.GONE);
                textViewAbbCourseSem.setVisibility(View.GONE);

                if (courseSemImageLink != null) {
                    if (courseSemImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicCourseSem);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseSemImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseSem);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourseSem.getContext()).clear(
                            circleImageViewPicCourseSem.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourseSem.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourseSem.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourseSem.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourseSem.setVisibility(View.GONE);
                circleImageViewPicCourseSem.setVisibility(View.GONE);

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
                circleImageViewPicCourseUnit.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCourseUnit.setVisibility(View.GONE);
                textViewAbbCourseUnit.setVisibility(View.GONE);

                if (courseUnitImageLink != null) {
                    if (courseUnitImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicCourseUnit);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(courseUnitImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCourseUnit);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCourseUnit.getContext()).clear(
                            circleImageViewPicCourseUnit.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCourseUnit.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCourseUnit.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCourseUnit.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewCourseUnit.setVisibility(View.GONE);
                circleImageViewPicCourseUnit.setVisibility(View.GONE);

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

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

        if(!type.equalsIgnoreCase("create")){
            fabEdit.setVisibility(View.VISIBLE);
            cardViewDelete.setVisibility(View.VISIBLE);
            checkBoxDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
            textViewCreatedByTitle.setVisibility(View.VISIBLE);
            linearLayoutMainCreatedBy.setVisibility(View.VISIBLE);
            relativeLayoutImageMainCreateBy.setVisibility(View.VISIBLE);
            textViewCreatedByName.setVisibility(View.VISIBLE);
            textViewCreatedByDate.setVisibility(View.VISIBLE);
            textViewCreatedByDateTag.setVisibility(View.VISIBLE);
            cardViewStream.setVisibility(View.VISIBLE);
            cardViewCourse.setVisibility(View.VISIBLE);
            cardViewCourseYear.setVisibility(View.VISIBLE);
            cardViewCourseSem.setVisibility(View.VISIBLE);
            cardViewCourseUnit.setVisibility(View.VISIBLE);
            cardViewExtras.setVisibility(View.VISIBLE);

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

            textViewLow.setText(String.valueOf(aayaaExamLow));
            textViewAverage.setText(String.valueOf(aayaaExamAverage));
            textViewHigh.setText(String.valueOf(aayaaExamHigh));

            if(isDeleted > 0){
                checkBoxDelete.setChecked(true);
            }else{
                checkBoxDelete.setChecked(false);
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
        }else{
            activityTitle = "Create a subject";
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

            fabEdit.setVisibility(View.GONE);
            cardViewDelete.setVisibility(View.GONE);
            checkBoxDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
            textViewCreatedByTitle.setVisibility(View.GONE);
            linearLayoutMainCreatedBy.setVisibility(View.GONE);
            relativeLayoutImageMainCreateBy.setVisibility(View.GONE);
            textViewCreatedByName.setVisibility(View.GONE);
            textViewCreatedByDate.setVisibility(View.GONE);
            textViewCreatedByDateTag.setVisibility(View.GONE);
            cardViewExtras.setVisibility(View.GONE);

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
                            ActivityCompat.requestPermissions(CreateEditAppStructureSubjectActivity.this,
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

    private void pickSquareImageFromGallery() {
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
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_SELECT_PICTURE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }break;

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    subjectImageLink = data.getStringExtra("file_path");

                    if (subjectImageLink != null) {
                        if (subjectImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(subjectImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .load(subjectImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(circleImageView);
                        }
                    } else {
                        Glide.with(circleImageView.getContext()).clear(
                                circleImageView.getRootView());
                        circleImageView.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    circleImageView.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }break;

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
                    setSnackbar("Course unit selected","info");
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
        uCrop.start(CreateEditAppStructureSubjectActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String subjectTitleForFileTemp = subjectTitle;
            String subjectTitleForFile = subjectTitleForFileTemp.replaceAll(" ", "_").toLowerCase();


            String fileName = "record_subject_image_userId_" + String.valueOf(USER_ID) + "_" + subjectTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditAppStructureSubjectActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditAppStructureSubjectActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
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
