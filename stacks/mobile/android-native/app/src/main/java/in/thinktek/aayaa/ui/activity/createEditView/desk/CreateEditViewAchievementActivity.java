package in.thinktek.aayaa.ui.activity.createEditView.desk;


import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.ACHIEVEMENT_AWARD_ACHIEVEMENT;
import static in.thinktek.aayaa.tools.AppConstants.ACHIEVEMENT_CREATE_UPDATE_ACHIEVEMENT;
import static in.thinktek.aayaa.tools.AppConstants.ACHIEVEMENT_GET_INDIVIDUAL_ACHIEVEMENT;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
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
import in.thinktek.aayaa.model.individual.desk.IndividualAchievementModel;
import in.thinktek.aayaa.model.individual.desk.IndividualAchievementObjectModel;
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

public class CreateEditViewAchievementActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewAchievementActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,
            textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false, imageSelectTypeIsTitle = false,
            imageSelectionTypeSquare = true;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByUserName = "", createdByUserAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "";
    int createdByUserHasImage = 0;

    private static final int REQUEST_SELECT_CLASS = 333;
    private static final int REQUEST_SELECT_DIVISION = 444;
    private static final int REQUEST_SELECT_STUDENT = 555;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    CircleImageView circleImageViewImage;

    CardView cardViewTitleImage;
    LinearLayout linearLayoutTitleImage;
    CheckBox checkBoxHasTitleImage;
    RelativeLayout relativeLayoutTitleImage;
    SquareLayout squareLayoutTitleImage;
    ImageView imageViewTitleImage;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutPoints;
    EditText editTextPoints;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    String className, classAbb, classImageLink;
    int classHasImage,schoolClassId = 0;
    boolean classSelected = false;
    CardView cardViewClass;
    TextView textViewClassTag;
    LinearLayout linearLayoutMainClass;
    RelativeLayout relativeLayoutImageMainClass;
    RelativeLayout relativeLayoutOuterCircleImageViewClass;
    CircleImageView circleImageViewPicClass;
    RelativeLayout relativeLayoutInnerTextViewClass;
    TextView textViewAbbClass;
    TextView textViewClassTitle;
    Button buttonSelectClass;

    String divisionName, divisionAbb, divisionImageLink;
    int divisionHasImage,schoolDivId = 0;
    boolean divisionSelected = false;
    CardView cardViewDivision;
    TextView textViewDivisionTag;
    LinearLayout linearLayoutMainDivision;
    RelativeLayout relativeLayoutImageMainDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewDivision;
    CircleImageView circleImageViewPicDivision;
    RelativeLayout relativeLayoutInnerTextViewDivision;
    TextView textViewAbbDivision;
    TextView textViewDivisionTitle;
    Button buttonSelectDivision;

    String studentName = "", studentAbb = "", studentImageLink = "",
    studentUserSubAccountType = "";
    int studentHasImage = 0,studentId = 0;
    boolean studentSelected = false;
    CardView cardViewStudentAwardedToo;
    TextView textViewStudentAwardedTooTag;
    LinearLayout linearLayoutMainStudentAwardedToo;
    RelativeLayout relativeLayoutImageMainStudentAwardedToo;
    RelativeLayout relativeLayoutOuterCircleImageViewStudentAwardedToo;
    CircleImageView circleImageViewPicStudentAwardedToo;
    RelativeLayout relativeLayoutInnerTextViewStudentAwardedToo;
    TextView textViewAbbStudentAwardedToo;
    TextView textViewStudentAwardedTooTitle;
    LinearLayout linearLayoutAwardButtons;
    Button buttonSelectStudentAwardedToo;
    Button buttonAwarded;

    int isAwarded = 0, achievementId = 0, achievementHasTitleImage = 0, achievementHasImage = 0;
    String achievementTitle = "",achievementTitleImageLink = "",achievementImageLink = "",
            achievementDescription = "", achievementAbb = "",achievementPoints = "";

    int createdByTeacher = 0, isCreator = 0;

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
                assert i != null;
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                assert i != null;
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

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        setContentView(R.layout.activity_create_edit_view_achievement);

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

        cardViewTitleImage = findViewById(R.id.card_view_title_image);
        linearLayoutTitleImage = findViewById(R.id.linear_layout_title_image);
        checkBoxHasTitleImage = findViewById(R.id.check_box_has_title_image);
        relativeLayoutTitleImage = findViewById(R.id.relative_layout_title_image);
        squareLayoutTitleImage = findViewById(R.id.square_layout_title_image);
        imageViewTitleImage = findViewById(R.id.image_view_title_image);

        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageViewImage = findViewById(R.id.circle_image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutPoints = findViewById(R.id.text_input_layout_points);
        editTextPoints = findViewById(R.id.edit_text_points);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewClass = findViewById(R.id.card_view_class);
        textViewClassTag = findViewById(R.id.text_view_class_tag);
        linearLayoutMainClass = findViewById(R.id.linear_layout_main_class);
        relativeLayoutImageMainClass = findViewById(R.id.relative_layout_image_main_class);
        relativeLayoutOuterCircleImageViewClass = findViewById(R.id.relative_layout_outer_circle_image_view_class);
        circleImageViewPicClass = findViewById(R.id.circle_image_view_pic_class);
        relativeLayoutInnerTextViewClass = findViewById(R.id.relative_layout_inner_text_view_class);
        textViewAbbClass = findViewById(R.id.text_view_abb_class);
        textViewClassTitle = findViewById(R.id.text_view_class_title);
        buttonSelectClass = findViewById(R.id.button_select_class);

        cardViewDivision = findViewById(R.id.card_view_division);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);
        buttonSelectDivision = findViewById(R.id.button_select_division);

        cardViewStudentAwardedToo = findViewById(R.id.card_view_student);
        textViewStudentAwardedTooTag = findViewById(R.id.text_view_student_tag);
        linearLayoutMainStudentAwardedToo = findViewById(R.id.linear_layout_main_student);
        relativeLayoutImageMainStudentAwardedToo = findViewById(R.id.relative_layout_image_main_student);
        relativeLayoutOuterCircleImageViewStudentAwardedToo = findViewById(R.id.relative_layout_outer_circle_image_view_student);
        circleImageViewPicStudentAwardedToo = findViewById(R.id.circle_image_view_pic_student);
        relativeLayoutInnerTextViewStudentAwardedToo = findViewById(R.id.relative_layout_inner_text_view_student);
        textViewAbbStudentAwardedToo = findViewById(R.id.text_view_abb_student);
        textViewStudentAwardedTooTitle = findViewById(R.id.text_view_student_title);
        linearLayoutAwardButtons = findViewById(R.id.linear_layout_award_buttons);
        buttonSelectStudentAwardedToo = findViewById(R.id.button_select_student);
        buttonAwarded = findViewById(R.id.button_select_award);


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
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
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


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (achievementHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setText("Achievement has image");
        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                    achievementHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    achievementHasImage = 0;
                }
            }
        });

        circleImageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                imageSelectTypeIsTitle = false;
                pickSquareImageFromGallery();
            }
        });


        cardViewTitleImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (achievementHasTitleImage == 0) {
            AnimationHelper.collapse(squareLayoutTitleImage);
            checkBoxHasTitleImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutTitleImage);
            checkBoxHasTitleImage.setChecked(true);
        }

        checkBoxHasTitleImage.setText("Achievement has title image");
        checkBoxHasTitleImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasTitleImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasTitleImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutTitleImage);
                    achievementHasTitleImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutTitleImage);
                    achievementHasTitleImage = 0;
                }
            }
        });

        imageViewTitleImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                imageSelectTypeIsTitle = true;
                pickSquareImageFromGallery();
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Achievement title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Achievement title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Achievement abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Achievement abbreviation");
        }

        textInputLayoutPoints.setCounterEnabled(true);
        textInputLayoutPoints.setErrorEnabled(true);
        textInputLayoutPoints.setCounterMaxLength(5);
        textInputLayoutPoints.setTypeface(mTypefaceHeading);

        editTextPoints.setTypeface(mTypefaceHeading);
        editTextPoints.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPoints.setHint("");
            editTextPoints.setHint("Achievement points");
            editTextPoints.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPoints.setHint("");
            textInputLayoutPoints.setHint("Achievement points");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Achievement description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Achievement description");
        }


        cardViewClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassTag.setText("Class -");
        textViewClassTag.setTypeface(mTypefaceHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectClass.setTypeface(mTypefaceHeading);
        buttonSelectClass.setBackgroundColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectClass.setTextColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorWhite));
        buttonSelectClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                    intent.putExtra("activity_title", "Select class");
                    intent.putExtra("select", "class");
                    intent.putExtra("type", "teacher");
                    intent.putExtra("id", USER_ACCOUNT_ID);
                }else{
                    intent.putExtra("activity_title", "Select class");
                    intent.putExtra("select", "class");
                    intent.putExtra("type", "school");
                    intent.putExtra("id", SCHOOL_ID);
                }
                startActivityForResult(intent, REQUEST_SELECT_CLASS);
            }
        });


        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDivisionTag.setText("Division -");
        textViewDivisionTag.setTypeface(mTypefaceHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(),
                ColorProvider.ColorPrimaryText()));
        buttonSelectDivision.setTypeface(mTypefaceHeading);
        buttonSelectDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectDivision.setTextColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorWhite));
        buttonSelectDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (classSelected) {
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                        intent.putExtra("activity_title", "Select division");
                        intent.putExtra("select", "division");
                        intent.putExtra("type", "teacher_class");
                        intent.putExtra("id", schoolClassId);
                    }else{
                        intent.putExtra("activity_title", "Select division");
                        intent.putExtra("select", "division");
                        intent.putExtra("type", "class");
                        intent.putExtra("id", schoolClassId);
                    }
                    startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                } else {
                    setSnackbar("Select class before selecting division", "alert");
                }
            }
        });


        cardViewStudentAwardedToo.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStudentAwardedTooTag.setText("Student awarded too -");
        textViewStudentAwardedTooTag.setTypeface(mTypefaceHeading);
        textViewStudentAwardedTooTag.setTextColor(ContextCompat.getColor(textViewStudentAwardedTooTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        buttonSelectStudentAwardedToo.setText("Select student");
        buttonSelectStudentAwardedToo.setTypeface(mTypefaceHeading);
        buttonSelectStudentAwardedToo.setBackgroundColor(ContextCompat.getColor(buttonSelectStudentAwardedToo.getContext(),
                R.color.ColorButtonSelect));
        buttonSelectStudentAwardedToo.setTextColor(ContextCompat.getColor(buttonSelectStudentAwardedToo.getContext(),
                R.color.ColorWhite));
        buttonSelectStudentAwardedToo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (classSelected) {
                    if (divisionSelected) {
                        Intent intent = new Intent(v.getContext(), SelectActivity.class);
                        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                            intent.putExtra("activity_title", "Select student");
                            intent.putExtra("select", "student");
                            intent.putExtra("type", "division");
                            intent.putExtra("id", schoolDivId);
                        }else{
                            intent.putExtra("activity_title", "Select student");
                            intent.putExtra("select", "student");
                            intent.putExtra("type", "teacher_division");
                            intent.putExtra("id", schoolDivId);
                        }
                        startActivityForResult(intent, REQUEST_SELECT_STUDENT);
                    }else{
                        setSnackbar("Select division before selecting student", "alert");
                    }
                } else {
                    setSnackbar("Select class before selecting division", "alert");
                }
            }
        });

        buttonAwarded.setText("Award");
        buttonAwarded.setTypeface(mTypefaceHeading);
        buttonAwarded.setBackgroundColor(ContextCompat.getColor(buttonSelectStudentAwardedToo.getContext(),
                R.color.ColorWarning));
        buttonAwarded.setTextColor(ContextCompat.getColor(buttonSelectStudentAwardedToo.getContext(),
                R.color.ColorWhite));
        buttonAwarded.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isAwarded > 0) {
                    setSnackbar("Already awarded", "alert");
                }else{
                    if(General.isOnline()){
                        progressDialog = new ProgressDialog(CreateEditViewAchievementActivity.this);
                        progressDialog.setMessage("Awarding ....");
                        progressDialog.setTitle("Award achievement");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        buttonAwarded.setEnabled(false);
                        String url = URL_API + ACHIEVEMENT_AWARD_ACHIEVEMENT;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;

                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response ACHIEVEMENT_AWARD_ACHIEVEMENT " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error;
                                    String errorMessage;
                                    buttonAwarded.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();

                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        } else {
                                            setSnackbar("Achievement awarded !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }
                                    } else {
                                        setSnackbar("Unable to award achievement. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonAwarded.setEnabled(true);
                                    setSnackbar("Unable to award achievement. Please try again", "alert");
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

                                    params.put("achievement_id", String.valueOf(achievementId));
                                    Log.d(TAG, "achievement_id " + String.valueOf(achievementId));
                                    params.put("student_id", String.valueOf(studentId));
                                    Log.d(TAG, "student_id " + String.valueOf(studentId));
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
                                    Log.d(TAG, "Response ACHIEVEMENT_AWARD_ACHIEVEMENT " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error;
                                    String errorMessage;
                                    buttonAwarded.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();

                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        } else {
                                            setSnackbar("Achievement awarded !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }
                                    } else {
                                        setSnackbar("Unable to award achievement. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonAwarded.setEnabled(true);
                                    setSnackbar("Unable to award achievement. Please try again", "alert");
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

                                    params.put("achievement_id", String.valueOf(achievementId));
                                    Log.d(TAG, "achievement_id " + String.valueOf(achievementId));
                                    params.put("student_id", String.valueOf(studentId));
                                    Log.d(TAG, "student_id " + String.valueOf(studentId));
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
                    }else{
                        setSnackbar("No internet connection found", "info");
                    }
                }
            }
        });

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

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


        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(isAwarded > 0){
                        setSnackbar("Achievement awarded. Can't make changes now.", "alert");
                    }else if (studentSelected) {
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        builder.setTitle("Achievement hasn't been awarded yet !");
                        builder.setMessage("You have selected the student to award this achievement to" +
                                "but you haven't awarded the achievement yet. " +
                                "Do you want to exit achievement without awarding it ?");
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
                                        finish();
                                    }
                                });
                        builder.show();
                    } else {
                            if (editTextTitle.getText().length() > 150) {
                                setSnackbar("Achievement title has to be less than 150 characters", "alert");
                            } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Achievement title cannot be blank ", "alert");
                            }else if(editTextAbb.getText().length() > 3){
                                setSnackbar("Achievement abbreviation cannot be more than 3 characters", "alert");
                            }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                                setSnackbar("Achievement abbreviation cannot be blank ", "alert");
                            }else if(editTextDescription.getText().length() > 500){
                                setSnackbar("Achievement description cannot be more than 500 characters", "alert");
                            }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                                setSnackbar("Achievement description cannot be blank", "alert");
                            } else if (editTextPoints.getText().length() > 5) {
                                setSnackbar("Achievement points cannot be more than 5 characters", "alert");
                            } else if (editTextPoints.getText().toString().equalsIgnoreCase("")) {
                                setSnackbar("Achievement points cannot be blank", "alert");
                            } else if (!classSelected || schoolClassId == 0) {
                                setSnackbar("Please select a class", "alert");
                            } else if (!divisionSelected || schoolDivId == 0) {
                                setSnackbar("Please select a division", "alert");
                            } else if (checkBoxHasTitleImage.isChecked() && achievementTitleImageLink.equalsIgnoreCase("")) {
                                setSnackbar("Select an achievement title image", "alert");
                            }else if (checkBoxHasImage.isChecked() && achievementImageLink.equalsIgnoreCase("")){
                                setSnackbar("Please select an image for the achievement", "alert");
                            } else {
                                boolean isOnline;
                                isOnline = General.isOnline();
                                if (isOnline) {
                                    progressDialog = new ProgressDialog(CreateEditViewAchievementActivity.this);
                                    progressDialog.setMessage("Uploading ....");
                                    if (type.equalsIgnoreCase("create")) {
                                        progressDialog.setTitle("Creating new achievement");
                                    } else {
                                        progressDialog.setTitle("Updating achievement");
                                    }
                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();

                                    achievementTitle = editTextTitle.getText().toString();
                                    achievementAbb = editTextAbb.getText().toString();
                                    achievementDescription = editTextDescription.getText().toString();
                                    achievementPoints = editTextPoints.getText().toString();

                                    if (checkBoxDelete.isChecked()) {
                                        isDeleted = 1;
                                    } else {
                                        isDeleted = 0;
                                    }

                                    if (checkBoxHasTitleImage.isChecked()) {
                                        achievementHasTitleImage = 1;
                                    } else {
                                        achievementHasTitleImage = 0;
                                    }

                                    if (checkBoxHasImage.isChecked()) {
                                        achievementHasImage = 1;
                                    } else {
                                        achievementHasImage = 0;
                                    }

                                    fabSend.setEnabled(false);
                                    final Context context = view.getContext();
                                    String url = URL_API + ACHIEVEMENT_CREATE_UPDATE_ACHIEVEMENT;
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if (IS_COMPRESSED > 0) {
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response ACHIEVEMENT_CREATE_UPDATE_ACHIEVEMENT " + response);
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
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar("Achievement has been created", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }
                                                } else {
                                                    setSnackbar("Unable to create achievement. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabSend.setEnabled(true);
                                                setSnackbar("Unable to create achievement. Please try again", "alert");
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
                                                params.put("achievement_id", String.valueOf(achievementId));
                                                params.put("title", achievementTitle);
                                                params.put("description", achievementDescription);
                                                params.put("achievement_abb", achievementAbb);
                                                params.put("points", achievementPoints);
                                                params.put("achievement_has_image", String.valueOf(achievementHasImage));
                                                params.put("achievement_image_link", achievementImageLink);
                                                params.put("achievement_has_title_image", String.valueOf(achievementHasTitleImage));
                                                params.put("achievement_title_image_link", achievementTitleImageLink);

                                                params.put("school_class_id", String.valueOf(schoolClassId));
                                                params.put("school_div_id", String.valueOf(schoolDivId));

                                                params.put("is_deleted", String.valueOf(isDeleted));

                                                Log.d(TAG,"type " + type);
                                                Log.d(TAG,"achievement_id " + String.valueOf(achievementId));
                                                Log.d(TAG,"title " + achievementTitle);
                                                Log.d(TAG,"description " + achievementDescription);
                                                Log.d(TAG,"achievement_abb " + achievementAbb);
                                                Log.d(TAG,"points " + achievementPoints);
                                                Log.d(TAG,"achievement_has_image " + String.valueOf(achievementHasImage));
                                                Log.d(TAG,"achievement_image_link " + achievementImageLink);
                                                Log.d(TAG,"achievement_has_title_image " + String.valueOf(achievementHasTitleImage));
                                                Log.d(TAG,"achievement_title_image_link " + achievementTitleImageLink);

                                                Log.d(TAG,"school_class_id " + String.valueOf(schoolClassId));
                                                Log.d(TAG,"school_div_id " + String.valueOf(schoolDivId));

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
                                                Log.d(TAG, "Response ACHIEVEMENT_CREATE_UPDATE_ACHIEVEMENT " + response);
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
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar("Achievement has been created", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }
                                                } else {
                                                    setSnackbar("Unable to create achievement. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabSend.setEnabled(true);
                                                setSnackbar("Unable to create achievement. Please try again", "alert");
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
                                                params.put("achievement_id", String.valueOf(achievementId));
                                                params.put("title", achievementTitle);
                                                params.put("description", achievementDescription);
                                                params.put("achievement_abb", achievementAbb);
                                                params.put("points", achievementPoints);
                                                params.put("achievement_has_image", String.valueOf(achievementHasImage));
                                                params.put("achievement_image_link", achievementImageLink);
                                                params.put("achievement_has_title_image", String.valueOf(achievementHasTitleImage));
                                                params.put("achievement_title_image_link", achievementTitleImageLink);

                                                params.put("school_class_id", String.valueOf(schoolClassId));
                                                params.put("school_div_id", String.valueOf(schoolDivId));

                                                params.put("is_deleted", String.valueOf(isDeleted));

                                                Log.d(TAG,"type " + type);
                                                Log.d(TAG,"achievement_id " + String.valueOf(achievementId));
                                                Log.d(TAG,"title " + achievementTitle);
                                                Log.d(TAG,"description " + achievementDescription);
                                                Log.d(TAG,"achievement_abb " + achievementAbb);
                                                Log.d(TAG,"points " + achievementPoints);
                                                Log.d(TAG,"achievement_has_image " + String.valueOf(achievementHasImage));
                                                Log.d(TAG,"achievement_image_link " + achievementImageLink);
                                                Log.d(TAG,"achievement_has_title_image " + String.valueOf(achievementHasTitleImage));
                                                Log.d(TAG,"achievement_title_image_link " + achievementTitleImageLink);

                                                Log.d(TAG,"school_class_id " + String.valueOf(schoolClassId));
                                                Log.d(TAG,"school_div_id " + String.valueOf(schoolDivId));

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


        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create an achievement";
        } else {
            /*Get individual subject*/
            achievementId = getIntent().getIntExtra("achievement_id", 0);
            achievementTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + achievementTitle;
            if (achievementId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewAchievementActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching achievement details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + ACHIEVEMENT_GET_INDIVIDUAL_ACHIEVEMENT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response ACHIEVEMENT_GET_INDIVIDUAL_ACHIEVEMENT " + response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get achievement details. Please try again", "info");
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

                            params.put("achievement_id", String.valueOf(achievementId));
                            Log.d(TAG, "achievement_id " + String.valueOf(achievementId));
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
                            Log.d(TAG, "Response ACHIEVEMENT_GET_INDIVIDUAL_ACHIEVEMENT " + response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get achievement details. Please try again", "info");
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

                            params.put("achievement_id", String.valueOf(achievementId));
                            Log.d(TAG, "achievement_id " + String.valueOf(achievementId));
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

                if (keypadHeight > screenHeight * 0.15) {
                    // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        if(isAwarded > 0){
                            fabEdit.setVisibility(GONE);
                        }else{
                            fabEdit.setVisibility(VISIBLE);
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
        final String key = "jsonIndividualAchievement"  + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
                String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" +
                ACHIEVEMENT_GET_INDIVIDUAL_ACHIEVEMENT + String.valueOf(achievementId);
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualAchievementModel individualAchievementModel;

        if (!response.isEmpty()) {
            General.saveResponse(response, key, context);
            IndividualAchievementObjectModel individualAchievementObjectModel = mGson.fromJson(response, IndividualAchievementObjectModel.class);
            error = individualAchievementObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get achievement details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualAchievementModel = individualAchievementObjectModel.getIndividualAchievementModel();
                if (individualAchievementModel != null) {
                    /*Set model variables and call setView*/
                    achievementId = individualAchievementModel.getAchievementId();
                    achievementHasImage = individualAchievementModel.getAchievementHasImage();

                    achievementImageLink = individualAchievementModel.getAchievementImageLink();
                    achievementHasTitleImage = individualAchievementModel.getAchievementHasTitleImage();
                    achievementTitleImageLink = individualAchievementModel.getAchievementTitleImageLink();
                    achievementTitle = individualAchievementModel.getTitle();
                    achievementDescription = individualAchievementModel.getDescription();

                    achievementAbb = individualAchievementModel.getAbb();
                    isDeleted = individualAchievementModel.getIsDeleted();
                    isAwarded = individualAchievementModel.getIsAwarded();
                    createdByTeacher = individualAchievementModel.getCreatedByTeacher();

                    schoolDivId = individualAchievementModel.getSchoolDivId();
                    schoolClassId = individualAchievementModel.getSchoolClassId();
                    achievementPoints = individualAchievementModel.getPoints();
                    isCreator = individualAchievementModel.getIsCreator();

                    createdByUserName = individualAchievementModel.getCreatedByUserName();
                    createdByUserHasImage = individualAchievementModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualAchievementModel.getCreatedByUserImageLink();
                    createdByUserAbb = individualAchievementModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualAchievementModel.getCreatedByUserSubAccountType();

                    studentName = individualAchievementModel.getAwardedToStudentUserName();
                    studentImageLink = individualAchievementModel.getAwardedToStudentUserImageLink();
                    studentAbb = individualAchievementModel.getAwardedToStudentUserAbb();
                    studentHasImage = individualAchievementModel.getAwardedToStudentUserHasImage();
                    studentUserSubAccountType = individualAchievementModel.getAwardedToStudentUserSubAccountType();

                    createdByDate = individualAchievementModel.getDateCreated();
                    createdByDateTag = individualAchievementModel.getDateModified();

                    className = individualAchievementModel.getClassName();
                    classHasImage = individualAchievementModel.getClassHasImage();
                    classImageLink = individualAchievementModel.getClassImageLink();
                    classAbb = individualAchievementModel.getClassAbb();

                    divisionName = individualAchievementModel.getDivisionName();
                    divisionHasImage = individualAchievementModel.getDivisionHasImage();
                    divisionImageLink = individualAchievementModel.getDivisionImageLink();
                    divisionAbb = individualAchievementModel.getDivisionAbb();

                    if(schoolDivId > 0){
                        divisionSelected = true;
                    }else{
                        divisionSelected = false;
                    }

                    if(schoolClassId > 0){
                        classSelected = true;
                    }else{
                        classSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get achievement achievement details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get achievement achievement details. Please try again", "info");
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
                    if(imageSelectTypeIsTitle){
                        achievementTitleImageLink = data.getStringExtra("file_path");
                        if (achievementTitleImageLink != null) {
                            if (achievementTitleImageLink.endsWith("gif")) {
                                Glide.with(this)
                                        .load(achievementTitleImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(imageViewTitleImage);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(achievementTitleImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewTitleImage);
                            }
                        } else {
                            Glide.with(imageViewTitleImage.getContext()).clear(
                                    imageViewTitleImage.getRootView());
                            imageViewTitleImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                        }
                    }else{
                        circleImageViewImage.setBorderWidth(CIRCLE_STROKE_LARGE);
                        circleImageViewImage.setBorderColor(ContextCompat.getColor(this,ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                        achievementImageLink = data.getStringExtra("file_path");
                        if (achievementImageLink != null) {
                            if (achievementImageLink.endsWith("gif")) {
                                Glide.with(this)
                                        .load(achievementImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                                .fitCenter())
                                        .into(circleImageViewImage);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(achievementImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageViewImage);
                            }
                        } else {
                            Glide.with(circleImageViewImage.getContext()).clear(
                                    circleImageViewImage.getRootView());
                            circleImageViewImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                        }
                    }
                }break;

                case REQUEST_SELECT_CLASS:{
                    int currentSchoolClassId = schoolClassId;
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id",0);
                    className = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    classSelected = true;
                    setSnackbar("Class selected","info");

                    if(currentSchoolClassId != schoolClassId){
                        divisionSelected = false;
                    }
                    setViews(this);
                }break;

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
                        studentSelected = false;
                    }
                    setViews(this);
                }break;

                case REQUEST_SELECT_STUDENT:{
                    studentImageLink = data.getStringExtra("select_image_link");
                    studentHasImage = data.getIntExtra("select_has_image", 0);
                    studentId = data.getIntExtra("select_id",0);
                    studentName = data.getStringExtra("select_title");
                    studentAbb = data.getStringExtra("select_abb");
                    studentUserSubAccountType = data.getStringExtra("select_user_sub_account_type");
                    studentSelected = true;
                    setSnackbar("Student selected","info");
                    setViews(this);
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }else if (requestCode == REQUEST_SELECT_CLASS){
            classSelected = false;
            setSnackbar("Failed to select class","alert");
            setViews(this);
        }else if (requestCode == REQUEST_SELECT_DIVISION){
            divisionSelected = false;
            setSnackbar("Failed to select division","alert");
            setViews(this);
        }else if (requestCode == REQUEST_SELECT_STUDENT){
            studentSelected = false;
            setSnackbar("Failed to select student","alert");
            setViews(this);
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewTitleImage.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            cardViewStudentAwardedToo.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewTitleImage.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            cardViewStudentAwardedToo.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasTitleImage.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutPoints.setEnabled(true);

            AnimationHelper.expand(buttonSelectClass);
            buttonSelectClass.setEnabled(true);

            AnimationHelper.expand(buttonSelectDivision);
            buttonSelectDivision.setEnabled(true);

            AnimationHelper.expand(buttonSelectStudentAwardedToo);
            buttonSelectStudentAwardedToo.setEnabled(true);

            AnimationHelper.expand(buttonAwarded);
            buttonAwarded.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextPoints.setEnabled(true);

            circleImageViewImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasTitleImage.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutPoints.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClass);
            buttonSelectClass.setEnabled(false);

            AnimationHelper.collapse(buttonSelectDivision);
            buttonSelectDivision.setEnabled(false);

            AnimationHelper.collapse(buttonSelectStudentAwardedToo);
            buttonSelectStudentAwardedToo.setEnabled(false);

            AnimationHelper.collapse(buttonAwarded);
            buttonAwarded.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextPoints.setEnabled(false);

            circleImageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!achievementTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(achievementTitle);
        }

        if (!achievementAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(achievementAbb);
        }

        if (!achievementPoints.equalsIgnoreCase("")) {
            editTextPoints.setText(achievementPoints);
        }

        if (!achievementDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(achievementDescription);
        }

        if(achievementHasTitleImage > 0){
            checkBoxHasTitleImage.setChecked(true);
        }else{
            checkBoxHasTitleImage.setChecked(false);
        }

        if(achievementHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(classSelected){
            AnimationHelper.expand(linearLayoutMainClass);
            buttonSelectClass.setText("Change class");
        }else{
            AnimationHelper.collapse(linearLayoutMainClass);
        }

        if(divisionSelected){
            AnimationHelper.expand(linearLayoutMainDivision);
            buttonSelectDivision.setText("Change division");
        }else{
            AnimationHelper.collapse(linearLayoutMainDivision);
        }

        if(studentSelected){
            AnimationHelper.expand(linearLayoutMainStudentAwardedToo);
            buttonSelectStudentAwardedToo.setText("Change student");

            if(isAwarded > 0){
                buttonSelectStudentAwardedToo.setVisibility(GONE);
                buttonAwarded.setVisibility(VISIBLE);
                buttonAwarded.setEnabled(false);
                buttonAwarded.setText("AWARDED");
                buttonAwarded.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorWarning));
                LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT, 2f);
                buttonAwarded.setLayoutParams(layoutParams1);

            }else{
                buttonSelectStudentAwardedToo.setVisibility(VISIBLE);
                buttonAwarded.setVisibility(VISIBLE);
                if(canEdit){
                    buttonAwarded.setEnabled(true);
                }else{
                    buttonAwarded.setEnabled(false);
                }
                buttonAwarded.setText("Award");
                buttonAwarded.setBackgroundColor(ContextCompat.getColor(context,R.color.GuestColorAccent));
                LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                buttonAwarded.setLayoutParams(layoutParams1);
                buttonSelectStudentAwardedToo.setLayoutParams(layoutParams1);
            }
        }else{
            buttonSelectStudentAwardedToo.setVisibility(VISIBLE);
            AnimationHelper.collapse(linearLayoutMainStudentAwardedToo);
            buttonAwarded.setVisibility(GONE);
            LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT, 2f);
            buttonSelectStudentAwardedToo.setLayoutParams(layoutParams1);
        }



        /*Image Code*/
        if (achievementHasImage > 0) {
            if (achievementImageLink != null) {
                if (achievementImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(achievementImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(achievementImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewImage.getContext()).clear(
                        circleImageViewImage.getRootView());
            }
        } else {
            circleImageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (achievementHasTitleImage > 0) {
            if (achievementTitleImageLink != null) {
                if (achievementTitleImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(achievementTitleImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewTitleImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(achievementTitleImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewTitleImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewTitleImage.getContext()).clear(
                        imageViewTitleImage.getRootView());
            }
        } else {
            imageViewTitleImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }
        circleImageViewImage.setBorderWidth(CIRCLE_STROKE_LARGE);
        circleImageViewImage.setBorderColor(ContextCompat.getColor(this,ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewClassTag.setText("Class - ");
        textViewClassTag.setTypeface(mTypefaceHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        if(classSelected){
            if(classHasImage > 0){
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.VISIBLE);
                circleImageViewPicClass.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewClass.setVisibility(View.GONE);
                textViewAbbClass.setVisibility(View.GONE);

                if (classImageLink != null) {
                    if (classImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicClass.getContext()).clear(
                            circleImageViewPicClass.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicClass.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicClass.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicClass.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.GONE);
                circleImageViewPicClass.setVisibility(View.GONE);

                relativeLayoutInnerTextViewClass.setVisibility(View.VISIBLE);
                textViewAbbClass.setVisibility(View.VISIBLE);

                textViewAbbClass.setText(classAbb);
                textViewAbbClass.setTypeface(mTypefaceHeading);
                textViewAbbClass.setTextColor(ContextCompat.getColor(textViewAbbClass.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewClass.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClass.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbClass.setBackground(ContextCompat.getDrawable(textViewAbbClass.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewClassTitle.setText(className);
            textViewClassTitle.setTypeface(mTypefaceHeading);
            textViewClassTitle.setTextColor(ContextCompat.getColor(textViewClassTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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

        if(studentSelected){
            if(studentHasImage > 0){
                relativeLayoutOuterCircleImageViewStudentAwardedToo.setVisibility(View.VISIBLE);
                circleImageViewPicStudentAwardedToo.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStudentAwardedToo.setVisibility(View.GONE);
                textViewAbbStudentAwardedToo.setVisibility(View.GONE);

                if (studentImageLink != null) {
                    if (studentImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(studentImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewPicStudentAwardedToo);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(studentImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudentAwardedToo);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicStudentAwardedToo.getContext()).clear(
                            circleImageViewPicStudentAwardedToo.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicStudentAwardedToo.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicStudentAwardedToo.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(studentUserSubAccountType)));
                circleImageViewPicStudentAwardedToo.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            }else{
                relativeLayoutOuterCircleImageViewStudentAwardedToo.setVisibility(View.GONE);
                circleImageViewPicStudentAwardedToo.setVisibility(View.GONE);

                relativeLayoutInnerTextViewStudentAwardedToo.setVisibility(View.VISIBLE);
                textViewAbbStudentAwardedToo.setVisibility(View.VISIBLE);

                textViewAbbStudentAwardedToo.setText(studentAbb);
                textViewAbbStudentAwardedToo.setTypeface(mTypefaceHeading);
                textViewAbbStudentAwardedToo.setTextColor(ContextCompat.getColor(textViewAbbStudentAwardedToo.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewStudentAwardedToo.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStudentAwardedToo.getContext(),
                        CircleProvider.ColorDark(studentUserSubAccountType)));
                textViewAbbStudentAwardedToo.setBackground(ContextCompat.getDrawable(textViewAbbStudentAwardedToo.getContext(),
                        CircleProvider.ColorPrimary(studentUserSubAccountType)));
            }

            textViewStudentAwardedTooTitle.setText(studentName);
            textViewStudentAwardedTooTitle.setTypeface(mTypefaceHeading);
            textViewStudentAwardedTooTitle.setTextColor(ContextCompat.getColor(textViewStudentAwardedTooTitle.getContext(),
                    ColorProvider.ColorPrimary(studentUserSubAccountType)));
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(createdByUserSubAccountType)));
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
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        if(createdByTeacher > 0){
            textViewCreatedByTitle.setText("Created by teacher - ");
        }else{
            textViewCreatedByTitle.setText("Created by school - ");
        }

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
                            ActivityCompat.requestPermissions(CreateEditViewAchievementActivity.this,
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
        uCrop.start(CreateEditViewAchievementActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String achievementTitleForFileTemp = "achievement_"+String.valueOf(achievementId)+"_"+editTextTitle.getText().toString();
            String achievementTitleForFile = achievementTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("achievement");
            String fileName = "record_achievement_image_userId_" + String.valueOf(USER_ID) + "_" + achievementTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewAchievementActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewAchievementActivity");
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

