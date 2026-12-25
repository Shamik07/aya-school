package in.thinktek.aayaa.ui.activity.createEditView.alumniManagement;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_APPLICATION_REQUIREMENTS;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_APPROVE_REJECT_EX_STUDENT_APPLICATION;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_CREATE_EX_STUDENT_APPLICATION;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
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
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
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
import com.google.android.material.textfield.TextInputEditText;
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
import in.thinktek.aayaa.model.ExStudentApplicationRequirementsModel;
import in.thinktek.aayaa.model.ExStudentApplicationRequirementsObjectModel;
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

public class CreateEditViewExStudentApplicationActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewExStudentApplicationActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private ScrollView scrollView;
    private boolean changesMade = false, canEdit = false;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    int isCreator = 1,createdByUserHasImage = 0;
    String createdByDate = "", createdByDateTag = "",createdByUserName = "",createdByUserImageLink = "",
            createdByUserAbb = "", createdByUserSubAccountType = "",imageLink = "", userEmail = "",
            userPhoneNumber = "", yearBatchTag = "";
    
    int isReplied = 0, isApproved = 0,repliedByUserHasImage = 0;

    private AlertDialog mAlertDialog;

    private CardView cardViewRequirementsDetails;
    private TextView textViewRequirementsTag;
    private LinearLayout linearLayoutRequirementsDetails;
    private TextInputLayout textInputLayoutRequirementsTitle;
    private TextInputEditText textInputEditTextRequirementsTitle;
    private TextInputLayout textInputLayoutRequirementsDescription;
    private TextInputEditText textInputEditTextRequirementsDescription;

    private CardView cardViewImage;
    private LinearLayout linearLayoutImage;
    private CheckBox checkBoxHasImage;
    private RelativeLayout relativeLayoutImage;
    private SquareLayout squareLayoutImage;
    private ImageView imageViewImage;

    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private CheckBox checkBoxHasText;
    private TextInputLayout textInputLayoutTitle;
    private TextInputEditText textInputEditTextTitle;

    private CardView cardViewClass;
    private LinearLayout linearLayoutMainClass;
    private RelativeLayout relativeLayoutImageMainClass, relativeLayoutOuterCircleImageViewClass,
            relativeLayoutInnerTextViewClass;
    private CircleImageView circleImageViewPicClass;
    private Button buttonSelectClass;
    private TextView textViewClassTag;
    private TextView textViewAbbClass;
    private TextView textViewClassTitle;

    private CardView cardViewDivision;
    private LinearLayout linearLayoutMainDivision;
    private RelativeLayout relativeLayoutImageMainDivision, relativeLayoutOuterCircleImageViewDivision,
            relativeLayoutInnerTextViewDivision;
    private CircleImageView circleImageViewPicDivision;
    private Button buttonSelectDivision;
    private TextView textViewDivisionTag;
    private TextView textViewAbbDivision;
    private TextView textViewDivisionTitle;


    private CardView cardViewReply;
    private TextView textViewReplyTag;
    private LinearLayout linearLayoutMainReply;
    private TextInputLayout textInputLayoutReplyTitle;
    private TextInputEditText textInputEditTextReplyTitle;
    private Button buttonAccept, buttonReject;

    private CardView cardViewCreatedBy;
    private LinearLayout linearLayoutMainCreatedBy;
    private RelativeLayout relativeLayoutImageMainCreatedBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewEmail, textViewPhoneNumber, textViewCreatedByDateTag;

    private CardView cardViewRepliedBy;
    private LinearLayout linearLayoutMainRepliedBy;
    private RelativeLayout relativeLayoutImageMainRepliedBy, relativeLayoutOuterCircleImageViewRepliedBy,
            relativeLayoutInnerTextViewRepliedBy;
    private CircleImageView circleImageViewPicRepliedBy;
    private TextView textViewRepliedByTitle, textViewAbbRepliedBy, textViewRepliedByName,
            textViewRepliedByDate, textViewRepliedByDateTag;
    
    String applicationTitle = "",requestDescription = "",replyTitle = "",replyDescription = "",
            repliedByUserName = "", repliedByUserImageLink = "",repliedByUserAbb = "",repliedByUserSubAccountType = "",
            repliedByDate = "", repliedByDateTag = "", exStudentProofTitle = "",
            exStudentProofDescription = "";

    private boolean exStudentClassSelected = false,exStudentDivisionSelected = false;
    int exStudentClassId = 0,hasText = 0,hasImage = 0,exStudentDivisionId = 0;
    private boolean imageSelectionTypeSquare = false;

    private static final int REQUEST_SELECT_EX_STUDENT_YEAR = 551;
    private static final int REQUEST_SELECT_EX_STUDENT_BATCH = 662;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    
    int  classHasImage = 0, divisionHasImage = 0, exStudentApplicationId = 0;

    private String  classImageLink = "", classTitle = "",
            classAbb = "", divisionName = "", divisionAbb = "", divisionImageLink = "";

    private AyaRealtimeNode  databaseReference,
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

        setContentView(R.layout.activity_create_edit_view_ex_student_application);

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

        databaseReference = FirebaseRealtimeAdapter.getReference();
        databaseReferenceSquareProfile = databaseReference.child("images");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewRequirementsDetails = findViewById(R.id.card_view_requirements_details);
        textViewRequirementsTag = findViewById(R.id.text_view_requirements_tag);
        textInputLayoutRequirementsTitle = findViewById(R.id.text_input_layout_requirements_title);
        textInputEditTextRequirementsTitle = findViewById(R.id.text_input_edit_text_requirements_title);
        textInputLayoutRequirementsDescription = findViewById(R.id.text_input_layout_requirements_description);
        textInputEditTextRequirementsDescription = findViewById(R.id.text_input_edit_text_requirements_description);

        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        checkBoxHasText = findViewById(R.id.check_box_has_text);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        textInputEditTextTitle = findViewById(R.id.text_input_edit_text_title);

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


        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreatedBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);
        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewEmail = findViewById(R.id.text_view_email);
        textViewPhoneNumber = findViewById(R.id.text_view_phone);
        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);

        
        cardViewReply = findViewById(R.id.card_view_reply);
        textViewReplyTag = findViewById(R.id.text_view_reply_tag);
        linearLayoutMainReply = findViewById(R.id.linear_layout_main_reply);
        textInputLayoutReplyTitle = findViewById(R.id.text_input_layout_reply_title);
        textInputEditTextReplyTitle = findViewById(R.id.text_input_edit_text_reply_title);
        buttonAccept = findViewById(R.id.button_accept);
        buttonReject = findViewById(R.id.button_reject);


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

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        cardViewRequirementsDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewRequirementsTag.setTypeface(mTypefaceSubHeading);
        textViewRequirementsTag.setTextColor(ContextCompat.getColor(textViewRequirementsTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        
        textInputLayoutRequirementsTitle.setCounterEnabled(true);
        textInputLayoutRequirementsTitle.setErrorEnabled(true);
        textInputLayoutRequirementsTitle.setCounterMaxLength(150);
        textInputLayoutRequirementsTitle.setTypeface(mTypefaceHeading);

        textInputEditTextRequirementsTitle.setTypeface(mTypefaceSubHeading);
        textInputEditTextRequirementsTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutRequirementsTitle.setHint("");
            textInputEditTextRequirementsTitle.setHint("Requirements title");
            textInputEditTextRequirementsTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextRequirementsTitle.setHint("");
            textInputLayoutRequirementsTitle.setHint("Requirements title");
        }

        textInputLayoutRequirementsDescription.setCounterEnabled(true);
        textInputLayoutRequirementsDescription.setErrorEnabled(true);
        textInputLayoutRequirementsDescription.setCounterMaxLength(500);
        textInputLayoutRequirementsDescription.setTypeface(mTypefaceHeading);

        textInputEditTextRequirementsDescription.setTypeface(mTypefaceSubHeading);
        textInputEditTextRequirementsDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutRequirementsDescription.setHint("");
            textInputEditTextRequirementsDescription.setHint("Requirements description");
            textInputEditTextRequirementsDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextRequirementsDescription.setHint("");
            textInputLayoutRequirementsDescription.setHint("Requirements description");
        }


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (hasImage == 0) {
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
                    hasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    hasImage = 0;
                }
            }
        });

        imageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });
        
        
        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasText.setTypeface(mTypefaceSubHeading);
        checkBoxHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasText = 1;
                    AnimationHelper.expand(textInputLayoutTitle);
                } else {
                    hasText = 0;
                    AnimationHelper.collapse(textInputLayoutTitle);
                }
            }
        });
        
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        textInputEditTextTitle.setTypeface(mTypefaceSubHeading);
        textInputEditTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            textInputEditTextTitle.setHint("Text");
            textInputEditTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            textInputEditTextTitle.setHint("");
            textInputLayoutTitle.setHint("Text");
        }


        cardViewClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectClass.setTypeface(mTypefaceHeading);
        buttonSelectClass.setBackgroundColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectClass.setTextColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorWhite));
        buttonSelectClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select pass out year");
                intent.putExtra("select", "ex_student_year");
                intent.putExtra("type", "all");
                intent.putExtra("id", GUEST_SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_EX_STUDENT_YEAR);
            }
        });

        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectDivision.setTypeface(mTypefaceHeading);
        buttonSelectDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectDivision.setTextColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorWhite));
        buttonSelectDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(exStudentClassSelected && exStudentClassId != 0){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select batch");
                    intent.putExtra("select", "ex_student_batch");
                    intent.putExtra("type", "year");
                    intent.putExtra("id", exStudentClassId);
                    startActivityForResult(intent, REQUEST_SELECT_EX_STUDENT_BATCH);
                }else{
                    setSnackbar("Please select a class first", "alert");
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

        textViewEmail.setTypeface(mTypefaceSubHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(textViewEmail.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewPhoneNumber.setTypeface(mTypefaceSubHeading);
        textViewPhoneNumber.setTextColor(ContextCompat.getColor(textViewPhoneNumber.getContext(),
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


        buttonAccept.setText("Accept");
        buttonAccept.setTypeface(mTypefaceHeading);
        buttonAccept.setBackgroundColor(ContextCompat.getColor(buttonAccept.getContext(), 
                R.color.GuestColorAccent));
        buttonAccept.setTextColor(ContextCompat.getColor(buttonAccept.getContext(), 
                R.color.ColorWhite));
        buttonAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (isReplied > 0) {
                    setSnackbar("Already approved", "alert");
                }else{
                    isApproved = 1;
                    sendReply(view.getContext());
                }
            }
        });


        buttonReject.setText("Reject");
        buttonReject.setTypeface(mTypefaceHeading);
        buttonReject.setBackgroundColor(ContextCompat.getColor(buttonReject.getContext(),
                R.color.ColorRed));
        buttonReject.setTextColor(ContextCompat.getColor(buttonReject.getContext(),
                R.color.ColorWhite));
        buttonReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (isReplied > 0) {
                    setSnackbar("Already rejected", "alert");
                }else{
                    isApproved = 0;
                    sendReply(view.getContext());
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
                        if (checkBoxHasText.isChecked() && textInputEditTextTitle.getText().length() > 150) {
                            setSnackbar("Text has to be less than 150 characters", "alert");
                        } else if (checkBoxHasText.isChecked() &&textInputEditTextTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Text cannot be blank ", "alert");
                        } else if (checkBoxHasImage.isChecked() && imageLink.equalsIgnoreCase("")) {
                            setSnackbar("Select an image before uploading application", "alert");
                        } else if (exStudentClassId == 0) {
                            setSnackbar("Please select a year", "alert");
                        } else if (!exStudentClassSelected) {
                            setSnackbar("Please select a year", "alert");
                        } else if (exStudentDivisionId == 0) {
                            setSnackbar("Please select a batch", "alert");
                        } else if (!exStudentDivisionSelected) {
                            setSnackbar("Please select a batch", "alert");
                        } else {
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewExStudentApplicationActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                progressDialog.setTitle("Uploading application");

                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                if (checkBoxHasImage.isChecked()) {
                                    hasImage = 1;
                                } else {
                                    hasImage = 0;
                                }

                                if (checkBoxHasText.isChecked()) {
                                    hasText= 1;
                                } else {
                                    hasText = 0;
                                }

                                applicationTitle = textInputEditTextTitle.getText().toString();

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = URL_API + EX_STUDENT_CREATE_EX_STUDENT_APPLICATION;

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
                                                        setSnackbar("Application has been sent", "info");
                                                        progressDialog.dismiss();
                                                        Intent intent = new Intent();
                                                        setResult(RESULT_OK, intent);
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to send application. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to send application. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to send application. Please try again", "alert");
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
                                            params.put("text", applicationTitle);
                                            params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                                            params.put("has_image", String.valueOf(hasImage));
                                            params.put("has_text", String.valueOf(hasText));
                                            params.put("image_link", imageLink);

                                            params.put("ex_student_class_id", String.valueOf(exStudentClassId));
                                            params.put("ex_student_division_id", String.valueOf(exStudentDivisionId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "text " + applicationTitle);
                                            Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
                                            Log.d(TAG, "has_image " + String.valueOf(hasImage));
                                            Log.d(TAG, "has_text " + String.valueOf(hasText));
                                            Log.d(TAG, "image_link " + imageLink);

                                            Log.d(TAG, "ex_student_class_id " + String.valueOf(exStudentClassId));
                                            Log.d(TAG, "ex_student_division_id " + String.valueOf(exStudentDivisionId));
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
                                                        setSnackbar("Application has been sent", "info");
                                                        progressDialog.dismiss();
                                                        Intent intent = new Intent();
                                                        setResult(RESULT_OK, intent);
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to send application. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to send application. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to send application. Please try again", "alert");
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
                                            params.put("text", applicationTitle);
                                            params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                                            params.put("has_image", String.valueOf(hasImage));
                                            params.put("has_text", String.valueOf(hasText));
                                            params.put("image_link", imageLink);

                                            params.put("ex_student_class_id", String.valueOf(exStudentClassId));
                                            params.put("ex_student_division_id", String.valueOf(exStudentDivisionId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "text " + applicationTitle);
                                            Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
                                            Log.d(TAG, "has_image " + String.valueOf(hasImage));
                                            Log.d(TAG, "has_text " + String.valueOf(hasText));
                                            Log.d(TAG, "image_link " + imageLink);

                                            Log.d(TAG, "ex_student_class_id " + String.valueOf(exStudentClassId));
                                            Log.d(TAG, "ex_student_division_id " + String.valueOf(exStudentDivisionId));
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


        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            checkForApplicationRequirements(this);
        } else {
            /*Get individual request*/
            exStudentApplicationId = getIntent().getIntExtra("ex_student_application_id", 0);
            activityTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + activityTitle;
            if (exStudentApplicationId > 0) {
                hasText = getIntent().getIntExtra("has_text",0);
                hasImage = getIntent().getIntExtra("has_image",0);
                applicationTitle = getIntent().getStringExtra("text");
                imageLink = getIntent().getStringExtra("image_link");
                createdByUserName = getIntent().getStringExtra("user_name");
                createdByUserAbb = getIntent().getStringExtra("user_abb");
                createdByUserHasImage = getIntent().getIntExtra("user_has_image",0);
                createdByUserImageLink = getIntent().getStringExtra("user_image_link");
                userEmail = getIntent().getStringExtra("email");
                userPhoneNumber = getIntent().getStringExtra("phone_number");
                isApproved = getIntent().getIntExtra("is_approved",0);
                isReplied = getIntent().getIntExtra("is_replied",0);
                createdByDateTag = getIntent().getStringExtra("date_created");
                yearBatchTag = getIntent().getStringExtra("year_batch");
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

    private void checkForApplicationRequirements(Context context) {
        /*
         * 0 - Banned or Approved - Dont show
         * 1 - Apply
         * 2 - Pending
         * */

        String url = URL_API + EX_STUDENT_APPLICATION_REQUIREMENTS;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    ExStudentApplicationRequirementsObjectModel exStudentApplicationRequirementsObjectModel = mGson.fromJson(response, ExStudentApplicationRequirementsObjectModel.class);
                    boolean error = exStudentApplicationRequirementsObjectModel.isError();
                    ExStudentApplicationRequirementsModel exStudentApplicationRequirementsModel
                            = exStudentApplicationRequirementsObjectModel.getExStudentApplicationRequirementsModel();

                    if(error){
                        setSnackbar("Opps something went wrong. Please try again", "info");
                    }else{
                        exStudentProofTitle = exStudentApplicationRequirementsModel.getExStudentProofTitle();
                        exStudentProofDescription = exStudentApplicationRequirementsModel.getExStudentProofDescription();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                    setSnackbar("Opps something went wrong. Please try again", "info");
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

                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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

            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    ExStudentApplicationRequirementsObjectModel exStudentApplicationRequirementsObjectModel = mGson.fromJson(response, ExStudentApplicationRequirementsObjectModel.class);
                    boolean error = exStudentApplicationRequirementsObjectModel.isError();
                    ExStudentApplicationRequirementsModel exStudentApplicationRequirementsModel
                            = exStudentApplicationRequirementsObjectModel.getExStudentApplicationRequirementsModel();

                    if(error){
                        setSnackbar("Opps something went wrong. Please try again", "info");
                    }else{
                        exStudentProofTitle = exStudentApplicationRequirementsModel.getExStudentProofTitle();
                        exStudentProofDescription = exStudentApplicationRequirementsModel.getExStudentProofDescription();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                    setSnackbar("Opps something went wrong. Please try again", "info");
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

                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void sendReply(Context context){
        if (isApproved == 0 && textInputEditTextReplyTitle.getText().length() > 500) {
            setSnackbar("Reason for rejection has to be less than 500 characters", "alert");
        } else if (isApproved == 0 && textInputEditTextReplyTitle.getText().toString().equalsIgnoreCase("")) {
            setSnackbar("Reason for rejection cannot be blank ", "alert");
        }else{
            progressDialog = new ProgressDialog(context);
            progressDialog.setMessage("Replying ....");
            progressDialog.setTitle("Reply application");
            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            progressDialog.show();

            buttonAccept.setEnabled(false);
            buttonReject.setEnabled(false);

            replyTitle = textInputEditTextReplyTitle.getText().toString();

            String url = URL_API + EX_STUDENT_APPROVE_REJECT_EX_STUDENT_APPLICATION;;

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
                        buttonAccept.setEnabled(true);
                        buttonReject.setEnabled(true);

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
                                    setSnackbar("Application replied !", "confirm");
                                    progressDialog.dismiss();
                                    finish();
                                }else{
                                    setSnackbar("Unable to reply to application. Please try again", "alert");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to reply to application. Please try again", "alert");
                            progressDialog.dismiss();
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonAccept.setEnabled(true);
                        buttonReject.setEnabled(true);

                        setSnackbar("Unable to reply to application. Please try again", "alert");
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

                        params.put("ex_student_application_id", String.valueOf(exStudentApplicationId));
                        params.put("is_approved", String.valueOf(isApproved));
                        params.put("reason_rejected", applicationTitle);

                        Log.d(TAG, "ex_student_application_id " + String.valueOf(exStudentApplicationId));
                        Log.d(TAG, "is_approved " + String.valueOf(isApproved));
                        Log.d(TAG, "reason_rejected " + applicationTitle);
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
                        buttonAccept.setEnabled(true);
                        buttonReject.setEnabled(true);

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
                                    setSnackbar("Application replied !", "confirm");
                                    progressDialog.dismiss();
                                    finish();
                                }else{
                                    setSnackbar("Unable to reply to application. Please try again", "alert");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to reply to application. Please try again", "alert");
                            progressDialog.dismiss();
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        buttonAccept.setEnabled(true);
                        buttonReject.setEnabled(true);

                        setSnackbar("Unable to reply to application. Please try again", "alert");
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

                        params.put("ex_student_application_id", String.valueOf(exStudentApplicationId));
                        params.put("is_approved", String.valueOf(isApproved));
                        params.put("reason_rejected", applicationTitle);

                        Log.d(TAG, "ex_student_application_id " + String.valueOf(exStudentApplicationId));
                        Log.d(TAG, "is_approved " + String.valueOf(isApproved));
                        Log.d(TAG, "reason_rejected " + applicationTitle);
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
                            ActivityCompat.requestPermissions(CreateEditViewExStudentApplicationActivity.this,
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
                    imageLink = data.getStringExtra("file_path");

                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        }
                    } else {
                        Glide.with(imageViewImage.getContext()).clear(
                                imageViewImage.getRootView());
                        imageViewImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }
                }break;

                case REQUEST_SELECT_EX_STUDENT_YEAR:{
                    int currentSchoolClassId = exStudentClassId;
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    exStudentClassId = data.getIntExtra("select_id", 0);
                    classTitle = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    exStudentClassSelected = true;
                    if(currentSchoolClassId == exStudentClassId){
                        /*Do nothing*/
                    }else{
                        exStudentDivisionSelected = false;
                    }
                    setSnackbar("Class selected","info");
                    setViews(this);
                }break;

                case REQUEST_SELECT_EX_STUDENT_BATCH:{
                    int currentSchoolDivId = exStudentDivisionId;
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    exStudentDivisionId = data.getIntExtra("select_id", 0);
                    divisionName = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    exStudentDivisionSelected = true;
                    if(currentSchoolDivId == exStudentDivisionId){
                        /*Do nothing*/
                    }
                    setSnackbar("Division selected","info");
                    setViews(this);
                }break; //


                default: {
                    /*Do nothing*/
                }break;
            }
        }else {
            if(requestCode == REQUEST_SELECT_EX_STUDENT_YEAR){
                exStudentClassSelected = false;
                setSnackbar("Failed to select year","alert");
                setViews(this);
            }else if(requestCode == REQUEST_SELECT_EX_STUDENT_BATCH){
                exStudentDivisionSelected = false;
                setSnackbar("Failed to select batch","alert");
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
        uCrop.start(CreateEditViewExStudentApplicationActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String applicationTitleForFileTemp = USER_NAME;
            String applicationTitleForFile = applicationTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("guest_school_id_"+String.valueOf(GUEST_SCHOOL_ID)).child("alumni_application");
            String fileName = "record_application_image_userId_" + String.valueOf(USER_ID) + "_" + applicationTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewExStudentApplicationActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewExStudentApplicationActivity");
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewDetails.setVisibility(VISIBLE);

            cardViewReply.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);
            cardViewRepliedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewDetails.setVisibility(VISIBLE);

            if(isCreator > 0){
                cardViewRepliedBy.setVisibility(GONE);
            }else{
                if(isReplied > 0){
                    cardViewRepliedBy.setVisibility(VISIBLE);
                }else{
                    cardViewRepliedBy.setVisibility(GONE);
                }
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
            }else{
                if(isCreator > 0){
                    cardViewReply.setVisibility(GONE);
                    cardViewRepliedBy.setVisibility(GONE);
                    cardViewCreatedBy.setVisibility(GONE);

                    textInputLayoutReplyTitle.setVisibility(GONE);

                    fabEdit.setVisibility(VISIBLE);
                }else{
                    cardViewReply.setVisibility(VISIBLE);
                    cardViewCreatedBy.setVisibility(VISIBLE);
                    cardViewRepliedBy.setVisibility(GONE);

                    textInputLayoutReplyTitle.setVisibility(VISIBLE);

                    fabEdit.setVisibility(GONE);
                }
            }
        }

        if (canEdit) {
            if(isReplied > 0){

                textInputLayoutTitle.setEnabled(false);
                textInputEditTextTitle.setEnabled(false);

                textInputLayoutReplyTitle.setEnabled(false);
                textInputEditTextReplyTitle.setEnabled(false);

            }else{
                if(isCreator > 0){

                    textInputLayoutTitle.setEnabled(true);
                    textInputEditTextTitle.setEnabled(true);

                    textInputLayoutReplyTitle.setEnabled(false);
                    textInputEditTextReplyTitle.setEnabled(false);

                }else{

                    textInputLayoutTitle.setEnabled(false);
                    textInputEditTextTitle.setEnabled(false);


                    textInputLayoutReplyTitle.setEnabled(true);
                    textInputEditTextReplyTitle.setEnabled(true);
                }
            }
            
            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {

            textInputLayoutTitle.setEnabled(false);
            textInputEditTextTitle.setEnabled(false);


            if(isCreator > 0){
                textInputLayoutReplyTitle.setEnabled(false);
                textInputEditTextReplyTitle.setEnabled(false);

            }else{
                if(isReplied > 0){
                    textInputLayoutReplyTitle.setEnabled(false);
                    textInputEditTextReplyTitle.setEnabled(false);

                }else{
                    textInputLayoutReplyTitle.setEnabled(true);
                    textInputEditTextReplyTitle.setEnabled(true);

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

        if (!applicationTitle.equalsIgnoreCase("")) {
            textInputEditTextTitle.setText(applicationTitle);
        }

        if (!replyTitle.equalsIgnoreCase("")) {
            textInputEditTextReplyTitle.setText(replyTitle);
        }


        /*if(isReplied > 0){
            if(isApproved > 0){
                buttonAccept.setText("Approved");
                buttonAccept.setBackgroundColor(ContextCompat.getColor(buttonReply.getContext(),
                        R.color.GuestColorAccent));
                bu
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
        }*/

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
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(createdByDateTag);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewEmail.setText(userEmail);
        textViewEmail.setTypeface(mTypefaceSubHeading);
        textViewEmail.setTextColor(ContextCompat.getColor(textViewEmail.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewPhoneNumber.setText(userPhoneNumber);
        textViewPhoneNumber.setTypeface(mTypefaceSubHeading);
        textViewPhoneNumber.setTextColor(ContextCompat.getColor(textViewPhoneNumber.getContext(),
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
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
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
            relativeLayoutInnerTextViewRepliedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewRepliedBy.getContext(),
                    CircleProvider.ColorDark(repliedByUserSubAccountType)));
            textViewAbbRepliedBy.setBackground(ContextCompat.getDrawable(textViewAbbRepliedBy.getContext(),
                    CircleProvider.ColorPrimary(repliedByUserSubAccountType)));
        }

        textViewRepliedByName.setText(repliedByUserName);
        textViewRepliedByName.setTypeface(mTypefaceHeading);
        textViewRepliedByName.setTextColor(ContextCompat.getColor(textViewRepliedByName.getContext(),ColorProvider.ColorPrimary(repliedByUserSubAccountType)));

        textViewRepliedByTitle.setText("Replied by - ");
        textViewRepliedByTitle.setTypeface(mTypefaceSubHeading);
        textViewRepliedByTitle.setTextColor(ContextCompat.getColor(textViewRepliedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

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
