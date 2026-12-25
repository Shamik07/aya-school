package in.thinktek.aayaa.ui.activity.createEditView.schoolStructure;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLASS_CREATE_UPDATE_CLASS;
import static in.thinktek.aayaa.tools.AppConstants.CLASS_GET_INDIVIDUAL_CLASS;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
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
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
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
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.ServerValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualClassModel;
import in.thinktek.aayaa.model.individual.schoolStructure.IndividualClassObjectModel;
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

public class CreateEditViewClassActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewClassActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag,textViewCourseTag,
            textViewAbbCourse,textViewCourseTitle,textViewCourseYearTag,textViewAbbCourseYear,textViewCourseYearTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails, cardViewDelete, cardViewCreatedBy,
            cardViewCourse,cardViewCourseYear;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails,linearLayoutMainCreatedBy,
            linearLayoutMainCourse,linearLayoutMainCourseYear;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxHasImage,checkBoxDelete;
    private RelativeLayout relativeLayoutImage,relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy, relativeLayoutImageMainCourse,relativeLayoutOuterCircleImageViewCourse,
            relativeLayoutInnerTextViewCourse, relativeLayoutImageMainCourseYear,relativeLayoutOuterCircleImageViewCourseYear,
            relativeLayoutInnerTextViewCourseYear;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView,circleImageViewPicCreatedBy,circleImageViewPicCourse,circleImageViewPicCourseYear;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutAbb,textInputLayoutDescription;
    private EditText editTextTitle, editTextAbb,editTextDescription;
    private String courseImageLink = "", classTitle = "", courseAbb = "", errorMessage = "",
            courseYearImageLink = "", courseYearAbb = "", courseTitle = "",classAbb = "",classDescription = "";
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile, databaseReferenceFixedChats,
            databaseReferenceStudentChatRoom,databaseReferenceStudentChatRoomChat,databaseReferenceStudentChatRoomBody,
            databaseReferenceStudentChatRoomIsTyping,databaseReferenceStudentChatRoomTypingCount,
            databaseReferenceGuardianChatRoom,databaseReferenceGuardianChatRoomChat,databaseReferenceGuardianChatRoomBody,
            databaseReferenceGuardianChatRoomIsTyping,databaseReferenceGuardianChatRoomTypingCount;
    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false,
            courseSelected = false, courseYearSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_PRIME_SCHOOL_OFFERED_COURSE = 4445;
    private static final int REQUEST_SELECT_COURSE_YEAR = 555;
    private String type = "create",activityTitle,courseYearTitle = "",classImageLink = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectCourse,buttonSelectCourseYear;
    int courseId = 0,courseHasImage = 0,isDeleted = 0,courseYearId = 0,courseYearHasImage = 0,classHasImage = 0;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "";
    int createdByHasImage = 0, schoolClassId = 0;
    String studentClassChatRoom = "", guardianClassChatRoom = "";

    int schoolId,schoolHasImage,isClassExpired,hasStudentChatRoom,hasGuardianChatRoom,chatHasTimeLimit,
    guestSchoolId;
    String schoolTitle = "",schoolAbb = "",schoolImageLink = "", academicYearStart = "",
            academicYearEnd = "",chatTimeStart = "", chatTimeEnd = "",firebaseFirstMessageStudentChatId = "",
            firebaseFirstMessageGuardianChatId = "";
    private int startYear = 0, startMonth = 0, startDay = 0;

    
    CardView cardViewAcademicYearTime;
    TextView textViewAcademicYearTimeTitle;
    LinearLayout linearLayoutMainAcademicYearTime;
    TextInputLayout textInputLayoutAcademicYearStartTime;
    EditText editTextAcademicYearStartTime;
    TextInputLayout textInputLayoutAcademicYearEndTime;
    EditText editTextAcademicYearEndTime;

    CardView cardViewChatRoom;
    CheckBox checkBoxHasStudentChatRoom;
    CheckBox checkBoxHasGuardianChatRoom;
    CheckBox checkBoxChatHasTimeLimit;
    LinearLayout linearLayoutTimeLimit;
    TextView textViewChatTimeLimit;
    LinearLayout linearLayoutMainChatTimeLimitTitle;
    TextInputLayout textInputLayoutChatTimeLimitStartTime;
    EditText editTextChatTimeLimitStartTime;
    TextInputLayout textInputLayoutChatTimeLimitEndTime;
    EditText editTextChatTimeLimitEndTime;

    CardView cardViewDefaultersList;
    LinearLayout linearLayoutMainDefaultersList;
    CheckBox checkBoxGenerateDefaultersList;
    LinearLayout linearLayoutDefaultersList;
    CheckBox checkBoxSubjectWiseDefaulterList;
    TextInputLayout textInputLayoutDefaulterListInterval;
    EditText editTextDefaulterListInterval;
    TextInputLayout textInputLayoutDefaulterListCutOff;
    EditText editTextDefaulterListCutOff;

    private int mHour, mMinute, generateDefaultersList = 0, defaulterListCutOff = 0,
            defaulterListInterval = 1, subjectWiseDefaulterList = 0;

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

        setContentView(R.layout.activity_create_edit_view_school_structure_class);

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


        cardViewAcademicYearTime = findViewById(R.id.card_view_academic_year_time);
        textViewAcademicYearTimeTitle = findViewById(R.id.text_view_academic_year_time_title);
        linearLayoutMainAcademicYearTime = findViewById(R.id.linear_layout_main_academic_year_time);
        textInputLayoutAcademicYearStartTime = findViewById(R.id.text_input_layout_academic_year_start_time);
        editTextAcademicYearStartTime = findViewById(R.id.edit_text_academic_year_start_time);
        textInputLayoutAcademicYearEndTime = findViewById(R.id.text_input_layout_academic_year_end_time);
        editTextAcademicYearEndTime = findViewById(R.id.edit_text_academic_year_end_time);


        cardViewChatRoom = findViewById(R.id.card_view_chat_room);
        checkBoxHasStudentChatRoom = findViewById(R.id.check_box_has_student_chat_room);
        checkBoxHasGuardianChatRoom = findViewById(R.id.check_box_has_guardian_chat_room);
        checkBoxChatHasTimeLimit = findViewById(R.id.check_box_chat_has_time_limit);
        linearLayoutTimeLimit = findViewById(R.id.linear_layout_time_limit);
        textViewChatTimeLimit = findViewById(R.id.text_view_chat_time_limit_title);
        linearLayoutMainChatTimeLimitTitle = findViewById(R.id.linear_layout_main_chat_time_limit_title);
        textInputLayoutChatTimeLimitStartTime = findViewById(R.id.text_input_layout_chat_time_limit_start_time);
        editTextChatTimeLimitStartTime = findViewById(R.id.edit_text_chat_time_limit_start_time);
        textInputLayoutChatTimeLimitEndTime = findViewById(R.id.text_input_layout_chat_time_limit_end_time);
        editTextChatTimeLimitEndTime = findViewById(R.id.edit_text_chat_time_limit_end_time);


        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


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


        cardViewDefaultersList = findViewById(R.id.card_view_defaulter_list);
        linearLayoutMainDefaultersList = findViewById(R.id.linear_layout_main_defaulter_list);
        checkBoxGenerateDefaultersList = findViewById(R.id.check_box_has_defaulter_list);
        linearLayoutDefaultersList = findViewById(R.id.linear_layout_defaulter_list);
        checkBoxSubjectWiseDefaulterList = findViewById(R.id.check_box_subject_wise_defaulter_list);
        textInputLayoutDefaulterListInterval = findViewById(R.id.text_input_layout_defaulter_list_interval);
        editTextDefaulterListInterval = findViewById(R.id.edit_text_defaulter_list_interval);
        textInputLayoutDefaulterListCutOff = findViewById(R.id.text_input_layout_defaulter_list_cut_off);
        editTextDefaulterListCutOff = findViewById(R.id.edit_text_defaulter_list_cut_off);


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
        if (classHasImage == 0) {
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

        circleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });


        cardViewDefaultersList.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (generateDefaultersList == 0) {
            AnimationHelper.collapse(linearLayoutDefaultersList);
            checkBoxGenerateDefaultersList.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutDefaultersList);
            checkBoxGenerateDefaultersList.setChecked(true);
        }

        checkBoxGenerateDefaultersList.setText("Generate defaulters list for this class");
        checkBoxGenerateDefaultersList.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxGenerateDefaultersList.setTypeface(mTypefaceSubHeading);
        checkBoxGenerateDefaultersList.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutDefaultersList);
                    generateDefaultersList = 1;
                } else {
                    AnimationHelper.collapse(linearLayoutDefaultersList);
                    generateDefaultersList = 0;
                }
            }
        });

        checkBoxSubjectWiseDefaulterList.setText("Subject wise defaulters list");
        checkBoxSubjectWiseDefaulterList.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxSubjectWiseDefaulterList.setTypeface(mTypefaceSubHeading);
        checkBoxSubjectWiseDefaulterList.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    subjectWiseDefaulterList = 1;
                } else {
                    subjectWiseDefaulterList = 0;
                }
            }
        });

        textInputLayoutDefaulterListInterval.setCounterEnabled(true);
        textInputLayoutDefaulterListInterval.setErrorEnabled(true);
        textInputLayoutDefaulterListInterval.setCounterMaxLength(1);
        textInputLayoutDefaulterListInterval.setTypeface(mTypefaceHeading);

        editTextDefaulterListInterval.setTypeface(mTypefaceHeading);
        editTextDefaulterListInterval.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDefaulterListInterval.setHint("");
            editTextDefaulterListInterval.setHint("Defaulter list interval (months)");
            editTextDefaulterListInterval.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDefaulterListInterval.setHint("");
            textInputLayoutDefaulterListInterval.setHint("Defaulter list interval (months)");
        }

        textInputLayoutDefaulterListCutOff.setCounterEnabled(true);
        textInputLayoutDefaulterListCutOff.setErrorEnabled(true);
        textInputLayoutDefaulterListCutOff.setCounterMaxLength(2);
        textInputLayoutDefaulterListCutOff.setTypeface(mTypefaceHeading);

        editTextDefaulterListCutOff.setTypeface(mTypefaceHeading);
        editTextDefaulterListCutOff.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDefaulterListCutOff.setHint("");
            editTextDefaulterListCutOff.setHint("Defaulter cut off %");
            editTextDefaulterListCutOff.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDefaulterListCutOff.setHint("");
            textInputLayoutDefaulterListCutOff.setHint("Defaulter cut off %");
        }


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Class title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Class title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);
        
        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Class abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Class abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Class description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Class description");
        }

        cardViewAcademicYearTime.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewAcademicYearTimeTitle.setTypeface(mTypefaceSubHeading);
        textViewAcademicYearTimeTitle.setTextColor(ContextCompat.getColor(textViewAcademicYearTimeTitle.getContext(), 
                ColorProvider.ColorSecondaryText()));
        
        textInputLayoutAcademicYearStartTime.setCounterEnabled(true);
        textInputLayoutAcademicYearStartTime.setErrorEnabled(true);
        textInputLayoutAcademicYearStartTime.setTypeface(mTypefaceHeading);

        editTextAcademicYearStartTime.setTypeface(mTypefaceSubHeading);
        editTextAcademicYearStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAcademicYearStartTime.setHint("");
            editTextAcademicYearStartTime.setHint("Start");
            editTextAcademicYearStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAcademicYearStartTime.setHint("");
            textInputLayoutAcademicYearStartTime.setHint("Start");
        }

        editTextAcademicYearStartTime.setOnClickListener(new View.OnClickListener() {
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
                                academicYearStart = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
                                editTextAcademicYearStartTime.setText(academicYearStart);

                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutAcademicYearEndTime.setCounterEnabled(true);
        textInputLayoutAcademicYearEndTime.setErrorEnabled(true);
        textInputLayoutAcademicYearEndTime.setTypeface(mTypefaceHeading);

        editTextAcademicYearEndTime.setTypeface(mTypefaceSubHeading);
        editTextAcademicYearEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAcademicYearEndTime.setHint("");
            editTextAcademicYearEndTime.setHint("End");
            editTextAcademicYearEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAcademicYearEndTime.setHint("");
            textInputLayoutAcademicYearEndTime.setHint("End");
        }

        editTextAcademicYearEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(type.equalsIgnoreCase("create") && startDay == 0){
                    setSnackbar("Select academic year start first", "alert");
                }else if (academicYearStart.equalsIgnoreCase("")){
                    setSnackbar("Select academic year start first", "alert");
                }else{
                    // Get Date
                    final Calendar c = Calendar.getInstance();
                    startYear = c.get(Calendar.YEAR);
                    startMonth = c.get(Calendar.MONTH);
                    startDay = c.get(Calendar.DAY_OF_MONTH);
                    startDay = startDay + 365;

                    Calendar maxCal = Calendar.getInstance();
                    maxCal.set(Calendar.YEAR, maxCal.get(Calendar.YEAR) + 1);

                    DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                            new DatePickerDialog.OnDateSetListener() {

                                @Override
                                public void onDateSet(DatePicker view, int year,
                                                      int monthOfYear, int dayOfMonth) {

                                    Log.d(TAG, " startDay " + dayOfMonth);
                                    Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                    Log.d(TAG, " startYear" + year);
                                    academicYearEnd = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year;
                                    editTextAcademicYearEndTime.setText(academicYearEnd);
                                }
                            }, startYear, startMonth, startDay);
                    datePickerDialog.getDatePicker().setMaxDate(maxCal.getTimeInMillis());
                    datePickerDialog.getDatePicker().setMinDate(c.getTimeInMillis());
                    datePickerDialog.show();
                }
            }
        });


        cardViewChatRoom.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewChatTimeLimit.setTypeface(mTypefaceSubHeading);
        textViewChatTimeLimit.setTextColor(ContextCompat.getColor(textViewChatTimeLimit.getContext(),
                ColorProvider.ColorSecondaryText()));

        checkBoxHasStudentChatRoom.setText("Class has a class wide student chat room");
        checkBoxHasStudentChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasStudentChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasStudentChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasStudentChatRoom = 1;
                } else {
                    hasStudentChatRoom = 0;
                }
            }
        });

        checkBoxHasGuardianChatRoom.setText("Class has a class wide parents/guardians chat room");
        checkBoxHasGuardianChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGuardianChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasGuardianChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasGuardianChatRoom = 1;
                } else {
                    hasGuardianChatRoom = 0;
                }
            }
        });

        checkBoxChatHasTimeLimit.setText("Chat has a time limit");
        checkBoxChatHasTimeLimit.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxChatHasTimeLimit.setTypeface(mTypefaceSubHeading);
        checkBoxChatHasTimeLimit.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    chatHasTimeLimit = 1;
                    AnimationHelper.expand(linearLayoutTimeLimit);
                } else {
                    chatHasTimeLimit = 0;
                    AnimationHelper.collapse(linearLayoutTimeLimit);
                }
            }
        });

        textInputLayoutChatTimeLimitStartTime.setCounterEnabled(true);
        textInputLayoutChatTimeLimitStartTime.setErrorEnabled(true);
        textInputLayoutChatTimeLimitStartTime.setTypeface(mTypefaceHeading);
        editTextChatTimeLimitStartTime.setTypeface(mTypefaceSubHeading);
        editTextChatTimeLimitStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChatTimeLimitStartTime.setHint("");
            editTextChatTimeLimitStartTime.setHint("Chat start time");
            editTextChatTimeLimitStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChatTimeLimitStartTime.setHint("");
            textInputLayoutChatTimeLimitStartTime.setHint("Chat start time");
        }

        editTextChatTimeLimitStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    chatTimeStart = hourOfDay + ":" + "00" + "";
                                    editTextChatTimeLimitStartTime.setText(chatTimeStart);
                                } else {
                                    chatTimeStart = hourOfDay + ":" + minute + "";
                                    editTextChatTimeLimitStartTime.setText(chatTimeStart);
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutChatTimeLimitEndTime.setCounterEnabled(true);
        textInputLayoutChatTimeLimitEndTime.setErrorEnabled(true);
        textInputLayoutChatTimeLimitEndTime.setTypeface(mTypefaceHeading);
        editTextChatTimeLimitEndTime.setTypeface(mTypefaceSubHeading);
        editTextChatTimeLimitEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChatTimeLimitEndTime.setHint("");
            editTextChatTimeLimitEndTime.setHint("Chat end time");
            editTextChatTimeLimitEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChatTimeLimitEndTime.setHint("");
            textInputLayoutChatTimeLimitEndTime.setHint("Chat end time");
        }

        editTextChatTimeLimitEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    chatTimeEnd = hourOfDay + ":" + "00" + "";
                                    editTextChatTimeLimitEndTime.setText(chatTimeEnd);
                                } else {
                                    chatTimeEnd = hourOfDay + ":" + minute + "";
                                    editTextChatTimeLimitEndTime.setText(chatTimeEnd);
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });


        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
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


        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(editTextTitle.getText().length() > 100){
                        setSnackbar("Class title has to be less than 100 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Class title cannot be blank", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Class abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Class abb cannot be blank", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Class description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Class description cannot be blank", "alert");
                    }else if (courseId == 0){
                        setSnackbar("Please select a course", "alert");
                    }else if(!courseSelected){
                        setSnackbar("Please select a course", "alert");
                    }else if (courseYearId == 0){
                        setSnackbar("Please select a course year", "alert");
                    }else if(!courseYearSelected){
                        setSnackbar("Please select a course year", "alert");
                    }else if(classHasImage > 0 && classImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please an image for the class", "alert");
                    }else if (editTextAcademicYearStartTime.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Academic start time cannot be blank", "alert");
                    }else if (editTextAcademicYearEndTime.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Academic end time cannot be blank", "alert");
                    }else if(chatHasTimeLimit > 0 && chatTimeStart.equalsIgnoreCase("")){
                        setSnackbar("Chat time limit start cannot be blank", "alert");
                    }else if(chatHasTimeLimit > 0 && chatTimeEnd.equalsIgnoreCase("")){
                        setSnackbar("Chat time limit end cannot be blank", "alert");
                    }else if(generateDefaultersList > 0 && editTextDefaulterListInterval.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Defaulter list interval cannot be blank", "alert");
                    }else if(generateDefaultersList > 0 && editTextDefaulterListInterval.getText().length() > 1){
                        setSnackbar("Defaulter list interval cannot be more than 9 months", "alert");
                    }else if(generateDefaultersList > 0 && editTextDefaulterListCutOff.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Defaulter list cut off cannot be blank", "alert");
                    }else if(generateDefaultersList > 0 && editTextDefaulterListCutOff.getText().length() > 2){
                        setSnackbar("Defaulter list cut off cannot be more than 99 %", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewClassActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new class");
                            }else{
                                progressDialog.setTitle("Updating class");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            classTitle = editTextTitle.getText().toString();
                            classAbb = editTextAbb.getText().toString();
                            classDescription = editTextDescription.getText().toString();

                            if(!editTextDefaulterListInterval.getText().toString().equalsIgnoreCase("")){
                                defaulterListInterval = Integer.parseInt(editTextDefaulterListInterval.getText().toString());
                            }else{
                                defaulterListInterval = 0;
                            }

                            if(!editTextDefaulterListCutOff.getText().toString().equalsIgnoreCase("")){
                                defaulterListCutOff = Integer.parseInt(editTextDefaulterListCutOff.getText().toString());
                            }else{
                                defaulterListCutOff = 0;
                            }

                            if(checkBoxHasImage.isChecked()){
                                classHasImage = 1;
                                classImageLink = classImageLink;
                            }else{
                                classHasImage = 0;
                                classImageLink = "";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }
                            
                            if (type.equalsIgnoreCase("create")) {
                                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                guestSchoolId = sharedPreferences.getInt("user_guest_school_id",0);
                                databaseReferenceFixedChats = databaseReferenceMain.child("guest_school_id_"+String.valueOf(guestSchoolId))
                                        .child("chats").child("fixed_chats");

                                /*Student chat*/
                                studentClassChatRoom = databaseReferenceFixedChats.push().getKey();
                                databaseReferenceStudentChatRoom = databaseReferenceFixedChats.child(studentClassChatRoom);
                                databaseReferenceStudentChatRoomChat = databaseReferenceStudentChatRoom.child("chat");
                                databaseReferenceStudentChatRoomBody = databaseReferenceStudentChatRoom.child("body");
                                databaseReferenceStudentChatRoomIsTyping = databaseReferenceStudentChatRoomBody.child("is_typing");
                                databaseReferenceStudentChatRoomTypingCount = databaseReferenceStudentChatRoomIsTyping.child("typing_count");

                                firebaseFirstMessageStudentChatId = databaseReferenceStudentChatRoomChat.push().getKey();
                                String firstStudentChatMessage = "Hi ! This is an auto generated group consisting of all the students in your class " +classTitle+
                                        ".Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapStudent = new HashMap<String, Object>();
                                messageMapStudent.put("chatId", firebaseFirstMessageStudentChatId);
                                messageMapStudent.put("chatMessage", firstStudentChatMessage);
                                messageMapStudent.put("chatMessageType", "text");
                                messageMapStudent.put("chatUserId", USER_ID);
                                messageMapStudent.put("chatUserName", USER_NAME);
                                messageMapStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceStudentChatRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });

                                /*Guardian chat*/
                                guardianClassChatRoom = databaseReferenceFixedChats.push().getKey();
                                databaseReferenceGuardianChatRoom = databaseReferenceFixedChats.child(guardianClassChatRoom);
                                databaseReferenceGuardianChatRoomChat = databaseReferenceGuardianChatRoom.child("chat");
                                databaseReferenceGuardianChatRoomBody = databaseReferenceGuardianChatRoom.child("body");
                                databaseReferenceGuardianChatRoomIsTyping = databaseReferenceGuardianChatRoomBody.child("is_typing");
                                databaseReferenceGuardianChatRoomTypingCount = databaseReferenceGuardianChatRoomIsTyping.child("typing_count");

                                firebaseFirstMessageGuardianChatId = databaseReferenceGuardianChatRoomChat.push().getKey();
                                String firstGuardianChatMessage = "Hi ! This is an auto generated group consisting of all the parents/guardians in your ward's class " +classTitle+
                                        " .Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapGuardian = new HashMap<String, Object>();
                                messageMapGuardian.put("chatId", firebaseFirstMessageGuardianChatId);
                                messageMapGuardian.put("chatMessage", firstGuardianChatMessage);
                                messageMapGuardian.put("chatMessageType", "text");
                                messageMapGuardian.put("chatUserId", USER_ID);
                                messageMapGuardian.put("chatUserName", USER_NAME);
                                messageMapGuardian.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapGuardian.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapGuardian.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceGuardianChatRoomChat.push().setValue(messageMapGuardian, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });
                            }
                            
                            final Context context = view.getContext();
                            String url = URL_API + CLASS_CREATE_UPDATE_CLASS;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response CLASS_CREATE_UPDATE_CLASS " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response,
                                                    ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("Class has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create class. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create class. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create class. Please try again","alert");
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
                                        params.put("course_year_id", String.valueOf(courseYearId));
                                        params.put("academic_year_start", academicYearStart);
                                        params.put("academic_year_end", academicYearEnd);
                                        params.put("has_student_chat_room", String.valueOf(hasStudentChatRoom));
                                        params.put("student_chat_room", studentClassChatRoom);
                                        params.put("has_guardian_chat_room", String.valueOf(hasGuardianChatRoom));
                                        params.put("guardian_chat_room", guardianClassChatRoom);
                                        params.put("class_abb", classAbb);
                                        params.put("class_image_link", classImageLink);
                                        params.put("class_has_image", String.valueOf(classHasImage));
                                        params.put("class_name", classTitle);
                                        params.put("class_description", classDescription);
                                        params.put("first_message_student_firebase_id", firebaseFirstMessageStudentChatId);
                                        params.put("first_message_guardian_firebase_id", firebaseFirstMessageGuardianChatId);

                                        params.put("chat_has_time_limit", String.valueOf(chatHasTimeLimit));
                                        params.put("chat_time_start", chatTimeStart);
                                        params.put("chat_time_end", chatTimeEnd);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("school_class_id", String.valueOf(schoolClassId));

                                        params.put("generate_defaulters_list", String.valueOf(generateDefaultersList));
                                        params.put("defaulter_list_interval", String.valueOf(defaulterListInterval));
                                        params.put("subject_wise_defaulters_list", String.valueOf(subjectWiseDefaulterList));
                                        params.put("defaulter_attendance_cutoff", String.valueOf(defaulterListCutOff));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "course_year_id " + String.valueOf(courseYearId));
                                        Log.d(TAG, "academic_year_start " + academicYearStart);
                                        Log.d(TAG, "academic_year_end " + academicYearEnd);
                                        Log.d(TAG, "has_student_chat_room " + String.valueOf(hasStudentChatRoom));
                                        Log.d(TAG, "student_chat_room " + studentClassChatRoom);
                                        Log.d(TAG, "has_guardian_chat_room " + String.valueOf(hasGuardianChatRoom));
                                        Log.d(TAG, "guardian_chat_room " + guardianClassChatRoom);
                                        Log.d(TAG, "class_abb " + classAbb);
                                        Log.d(TAG, "class_image_link " + classImageLink);
                                        Log.d(TAG, "class_has_image " + String.valueOf(classHasImage));
                                        Log.d(TAG, "class_name " + classTitle);
                                        Log.d(TAG, "class_description " + classDescription);
                                        Log.d(TAG, "first_message_student_firebase_id " + firebaseFirstMessageStudentChatId);
                                        Log.d(TAG, "first_message_guardian_firebase_id " + firebaseFirstMessageGuardianChatId);

                                        Log.d(TAG, "chat_has_time_limit " + String.valueOf(chatHasTimeLimit));
                                        Log.d(TAG, "chat_time_start " + chatTimeStart);
                                        Log.d(TAG, "chat_time_end " + chatTimeEnd);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));

                                        Log.d(TAG, "generate_defaulters_list " + String.valueOf(generateDefaultersList));
                                        Log.d(TAG, "defaulter_list_interval " + String.valueOf(defaulterListInterval));
                                        Log.d(TAG, "subject_wise_defaulters_list " + String.valueOf(subjectWiseDefaulterList));
                                        Log.d(TAG, "defaulter_attendance_cutoff " + String.valueOf(defaulterListCutOff));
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
                                        Log.d(TAG, "Response CLASS_CREATE_UPDATE_CLASS " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response,
                                                    ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if(error){
                                                setSnackbar(errorMessage,"alert");
                                                progressDialog.dismiss();
                                            }else{
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("Class has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create class. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create class. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create class. Please try again","alert");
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
                                        params.put("course_year_id", String.valueOf(courseYearId));
                                        params.put("academic_year_start", academicYearStart);
                                        params.put("academic_year_end", academicYearEnd);
                                        params.put("has_student_chat_room", String.valueOf(hasStudentChatRoom));
                                        params.put("student_chat_room", studentClassChatRoom);
                                        params.put("has_guardian_chat_room", String.valueOf(hasGuardianChatRoom));
                                        params.put("guardian_chat_room", guardianClassChatRoom);
                                        params.put("class_abb", classAbb);
                                        params.put("class_image_link", classImageLink);
                                        params.put("class_has_image", String.valueOf(classHasImage));
                                        params.put("class_name", classTitle);
                                        params.put("class_description", classDescription);
                                        params.put("first_message_student_firebase_id", firebaseFirstMessageStudentChatId);
                                        params.put("first_message_guardian_firebase_id", firebaseFirstMessageGuardianChatId);

                                        params.put("chat_has_time_limit", String.valueOf(chatHasTimeLimit));
                                        params.put("chat_time_start", chatTimeStart);
                                        params.put("chat_time_end", chatTimeEnd);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("school_class_id", String.valueOf(schoolClassId));

                                        params.put("generate_defaulters_list", String.valueOf(generateDefaultersList));
                                        params.put("defaulter_list_interval", String.valueOf(defaulterListInterval));
                                        params.put("subject_wise_defaulters_list", String.valueOf(subjectWiseDefaulterList));
                                        params.put("defaulter_attendance_cutoff", String.valueOf(defaulterListCutOff));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "course_year_id " + String.valueOf(courseYearId));
                                        Log.d(TAG, "academic_year_start " + academicYearStart);
                                        Log.d(TAG, "academic_year_end " + academicYearEnd);
                                        Log.d(TAG, "has_student_chat_room " + String.valueOf(hasStudentChatRoom));
                                        Log.d(TAG, "student_chat_room " + studentClassChatRoom);
                                        Log.d(TAG, "has_guardian_chat_room " + String.valueOf(hasGuardianChatRoom));
                                        Log.d(TAG, "guardian_chat_room " + guardianClassChatRoom);
                                        Log.d(TAG, "class_abb " + classAbb);
                                        Log.d(TAG, "class_image_link " + classImageLink);
                                        Log.d(TAG, "class_has_image " + String.valueOf(classHasImage));
                                        Log.d(TAG, "class_name " + classTitle);
                                        Log.d(TAG, "class_description " + classDescription);
                                        Log.d(TAG, "first_message_student_firebase_id " + firebaseFirstMessageStudentChatId);
                                        Log.d(TAG, "first_message_guardian_firebase_id " + firebaseFirstMessageGuardianChatId);

                                        Log.d(TAG, "chat_has_time_limit " + String.valueOf(chatHasTimeLimit));
                                        Log.d(TAG, "chat_time_start " + chatTimeStart);
                                        Log.d(TAG, "chat_time_end " + chatTimeEnd);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));

                                        Log.d(TAG, "generate_defaulters_list " + String.valueOf(generateDefaultersList));
                                        Log.d(TAG, "defaulter_list_interval " + String.valueOf(defaulterListInterval));
                                        Log.d(TAG, "subject_wise_defaulters_list " + String.valueOf(subjectWiseDefaulterList));
                                        Log.d(TAG, "defaulter_attendance_cutoff " + String.valueOf(defaulterListCutOff));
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

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create a class";
        }else{
            /*Get individual stream*/
            schoolClassId = getIntent().getIntExtra("school_class_id",0);
            Log.d(TAG, "getIntExtra school_class_id " + String.valueOf(schoolClassId));
            classTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ classTitle;
            if(schoolClassId > 0){
                progressDialog = new ProgressDialog(CreateEditViewClassActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching class details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + CLASS_GET_INDIVIDUAL_CLASS;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response CLASS_GET_INDIVIDUAL_CLASS " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get class details. Please try again","info");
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

                            params.put("school_class_id", String.valueOf(schoolClassId));
                            Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));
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
                            Log.d(TAG, "Response CLASS_GET_INDIVIDUAL_CLASS " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get class details. Please try again","info");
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

                            params.put("school_class_id", String.valueOf(schoolClassId));
                            Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));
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
            }else{
                finish();
            }
        }

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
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
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (type.equalsIgnoreCase("create")) {
                        fabEdit.setVisibility(GONE);
                    }else{
                        fabEdit.setVisibility(VISIBLE);
                    }
                }
            }
        });

        setViews(this);
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualClassModel individualClassModel;
        if (!response.isEmpty()) {
            IndividualClassObjectModel individualClassObjectModel = mGson.fromJson(response, IndividualClassObjectModel.class);
            error = individualClassObjectModel.isError();
            if(error){
                setSnackbar("Unable to get class details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualClassModel = individualClassObjectModel.getIndividualClassModel();
                if(individualClassModel != null){
                    /*Set model variables and call setView*/
                    classTitle = individualClassModel.getClassTitle();
                    classAbb = individualClassModel.getClassAbb();
                    classDescription = individualClassModel.getClassDescription();
                    classHasImage = individualClassModel.getClassHasImage();
                    classImageLink = individualClassModel.getClassImageLink();
                    isDeleted = individualClassModel.getIsDeleted();
                    createdByName = individualClassModel.getCreatedByUserName();
                    createdByHasImage = individualClassModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualClassModel.getCreatedByUserImageLink();
                    createdByAbb = individualClassModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualClassModel.getCreatedByUserSubAccountType();
                    createdByDate = individualClassModel.getDateCreated();
                    createdByDateTag = individualClassModel.getDateModified();

                    courseId = individualClassModel.getCourseId();
                    courseTitle = individualClassModel.getCourseTitle();
                    courseAbb = individualClassModel.getCourseAbb();
                    courseHasImage = individualClassModel.getCourseHasImage();
                    courseImageLink = individualClassModel.getCourseImageLink();

                    courseYearId = individualClassModel.getCourseYearId();
                    courseYearTitle = individualClassModel.getCourseYearTitle();
                    courseYearAbb = individualClassModel.getCourseYearAbb();
                    courseYearHasImage = individualClassModel.getCourseYearHasImage();
                    courseYearImageLink = individualClassModel.getCourseYearImageLink();

                    schoolId = individualClassModel.getSchoolId();
                    schoolTitle = individualClassModel.getSchoolTitle();
                    schoolAbb = individualClassModel.getSchoolAbb();
                    schoolHasImage = individualClassModel.getSchoolHasImage();
                    schoolImageLink = individualClassModel.getSchoolImageLink();

                    isClassExpired = individualClassModel.getIsClassExpired();
                    academicYearStart = individualClassModel.getAcademicYearStart();
                    academicYearEnd = individualClassModel.getAcademicYearEnd();

                    hasStudentChatRoom = individualClassModel.getHasStudentChatRoom();
                    hasGuardianChatRoom = individualClassModel.getHasGuardianChatRoom();
                    chatHasTimeLimit = individualClassModel.getChatHasTimeLimit();

                    chatTimeStart = individualClassModel.getChatTimeStart();
                    chatTimeEnd = individualClassModel.getChatTimeEnd();

                    generateDefaultersList = individualClassModel.getGenerateDefaultersList();
                    defaulterListCutOff = individualClassModel.getDefaulterAttendanceCutoff();
                    defaulterListInterval = individualClassModel.getDefaulterListInterval();
                    subjectWiseDefaulterList = individualClassModel.getSubjectWiseDefaultersList();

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
                }else{
                    setSnackbar("Unable to get class details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get class details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewAcademicYearTime.setVisibility(VISIBLE);
            cardViewChatRoom.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewAcademicYearTime.setVisibility(VISIBLE);
            cardViewChatRoom.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasStudentChatRoom.setEnabled(true);
            checkBoxHasGuardianChatRoom.setEnabled(true);
            checkBoxChatHasTimeLimit.setEnabled(true);

            checkBoxGenerateDefaultersList.setEnabled(true);
            checkBoxSubjectWiseDefaulterList.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);

            textInputLayoutDefaulterListInterval.setEnabled(true);
            textInputLayoutDefaulterListCutOff.setEnabled(true);

            if(isClassExpired > 0){
                textInputLayoutAcademicYearStartTime.setEnabled(false);
                textInputLayoutAcademicYearEndTime.setEnabled(false);
                textInputLayoutChatTimeLimitStartTime.setEnabled(false);
                textInputLayoutChatTimeLimitEndTime.setEnabled(false);
            }else{
                textInputLayoutAcademicYearStartTime.setEnabled(true);
                textInputLayoutAcademicYearEndTime.setEnabled(true);
                textInputLayoutChatTimeLimitStartTime.setEnabled(true);
                textInputLayoutChatTimeLimitEndTime.setEnabled(true);
            }


            AnimationHelper.expand(buttonSelectCourse);
            buttonSelectCourse.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(true);
            
            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);

            editTextDefaulterListInterval.setEnabled(true);
            editTextDefaulterListCutOff.setEnabled(true);

            if(isClassExpired > 0){
                editTextAcademicYearStartTime.setEnabled(false);
                editTextAcademicYearEndTime.setEnabled(false);
                editTextChatTimeLimitStartTime.setEnabled(false);
                editTextChatTimeLimitEndTime.setEnabled(false);
            }else{
                editTextAcademicYearStartTime.setEnabled(true);
                editTextAcademicYearEndTime.setEnabled(true);
                editTextChatTimeLimitStartTime.setEnabled(true);
                editTextChatTimeLimitEndTime.setEnabled(true);
            }

            circleImageView.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasStudentChatRoom.setEnabled(false);
            checkBoxHasGuardianChatRoom.setEnabled(false);
            checkBoxChatHasTimeLimit.setEnabled(false);
            checkBoxHasGuardianChatRoom.setEnabled(false);
            checkBoxChatHasTimeLimit.setEnabled(false);
         
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutAcademicYearStartTime.setEnabled(false);
            textInputLayoutAcademicYearEndTime.setEnabled(false);
            textInputLayoutChatTimeLimitStartTime.setEnabled(false);
            textInputLayoutChatTimeLimitEndTime.setEnabled(false);

            textInputLayoutDefaulterListInterval.setEnabled(false);
            textInputLayoutDefaulterListCutOff.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourse);
            buttonSelectCourse.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourseYear);
            buttonSelectCourseYear.setEnabled(false);
            
            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextAcademicYearStartTime.setEnabled(false);
            editTextAcademicYearEndTime.setEnabled(false);
            editTextChatTimeLimitStartTime.setEnabled(false);
            editTextChatTimeLimitEndTime.setEnabled(false);

            editTextDefaulterListInterval.setEnabled(false);
            editTextDefaulterListCutOff.setEnabled(false);
            
            circleImageView.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!classTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(classTitle);
        }

        if (!classDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(classDescription);
        }

        if (!classAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(classAbb);
        }

        if(classHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if (defaulterListInterval > 0) {
            editTextDefaulterListInterval.setText(String.valueOf(defaulterListInterval));
        }

        if (defaulterListCutOff > 0) {
            editTextDefaulterListCutOff.setText(String.valueOf(defaulterListCutOff));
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

        if(hasStudentChatRoom > 0){
            checkBoxHasStudentChatRoom.setChecked(true);
        }else{
            checkBoxHasStudentChatRoom.setChecked(false);
        }

        if(hasGuardianChatRoom > 0){
            checkBoxHasGuardianChatRoom.setChecked(true);
        }else{
            checkBoxHasGuardianChatRoom.setChecked(false);
        }

        if(generateDefaultersList > 0){
            checkBoxGenerateDefaultersList.setChecked(true);
        }else{
            checkBoxGenerateDefaultersList.setChecked(false);
        }

        if(subjectWiseDefaulterList > 0){
            checkBoxSubjectWiseDefaulterList.setChecked(true);
        }else{
            checkBoxSubjectWiseDefaulterList.setChecked(false);
        }

        if(chatHasTimeLimit > 0){
            AnimationHelper.expand(linearLayoutTimeLimit);
            checkBoxChatHasTimeLimit.setChecked(true);
        }else{
            AnimationHelper.collapse(linearLayoutTimeLimit);
            checkBoxChatHasTimeLimit.setChecked(false);
        }

        if (!academicYearStart.equalsIgnoreCase("")) {
            editTextAcademicYearStartTime.setText(academicYearStart);
        }

        if (!academicYearEnd.equalsIgnoreCase("")) {
            editTextAcademicYearEndTime.setText(academicYearEnd);
        }

        if (!chatTimeStart.equalsIgnoreCase("")) {
            editTextChatTimeLimitStartTime.setText(chatTimeStart);
        }

        if (!chatTimeEnd.equalsIgnoreCase("")) {
            editTextChatTimeLimitEndTime.setText(chatTimeEnd);
        }

        /*Circle Image Code*/
        if (classHasImage > 0) {
            if (classImageLink != null) {
                if (classImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(classImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(classImageLink)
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

        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCourseYearTag.setText("Course year - ");
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(),ColorProvider.ColorSecondaryText()));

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
                            ActivityCompat.requestPermissions(CreateEditViewClassActivity.this,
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
                    classImageLink = data.getStringExtra("file_path");
                    classHasImage = 1;
                    if (classImageLink != null) {
                        if (classImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(classImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(classImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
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

                case REQUEST_SELECT_PRIME_SCHOOL_OFFERED_COURSE:{
                    courseImageLink = data.getStringExtra("select_image_link");
                    courseHasImage = data.getIntExtra("select_has_image", 0);
                    courseTitle = data.getStringExtra("select_title");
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
                    courseYearTitle = data.getStringExtra("select_title");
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
        uCrop.start(CreateEditViewClassActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String classTitleForFileTemp = classTitle;
            String classTitleForFile = classTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_id_"+String.valueOf(SCHOOL_ID)).child("class");
            String fileName = "record_class_image_userId_" + String.valueOf(USER_ID) + "_" + classTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewClassActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewClassActivity");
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
