package in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_PLAN;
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
import in.thinktek.aayaa.model.individual.manageSubscription.IndividualSubscriptionPlanModel;
import in.thinktek.aayaa.model.individual.manageSubscription.IndividualSubscriptionPlanObjectModel;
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

public class CreateEditManageSubscriptionsPlanActivity extends AppCompatActivity {
    private static final String TAG = CreateEditManageSubscriptionsPlanActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag,textViewNumberOfActiveClients;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails, cardViewDelete, cardViewCreatedBy, cardViewPricing;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails,linearLayoutMainCreatedBy,
    linearLayoutPricing;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxHasImage,checkBoxDelete,checkBoxIsSmsFree,checkBoxIsPrePaid;
    private RelativeLayout relativeLayoutImage,relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView,circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutAbb, textInputLayoutNumberOfDays,
    textInputLayoutChargePerStudent,textInputLayoutChargePerSms,textInputLayoutTaxTitle,textInputLayoutTaxRate,
            textInputLayoutPrePaidNumberOfSms,textInputLayoutNumberOfGraceDays;
    private EditText editTextTitle, editTextAbb, editTextNumberOfDays,editTextChargePerStudent,
    editTextChargePerSms,editTextTaxTitle,editTextTaxRate,editTextPrePaidNumberOfSms,editTextNumberOfGraceDays;
    private int subscriptionPlanHasImage = 0,isDeleted = 0;
    private String subscriptionPlanImageLink = "", subscriptionPlanTitle = "", subscriptionPlanAbb = "", errorMessage = "";
    private AyaRealtimeNode databaseReference, databaseReferenceSquareProfile;
    private int isSmsFree = 0,isPrePaid = 0,numberOfPlanDays = 0,numberOfGraceDays = 0,numberOfActiveClients = 0;
    private double chargePerStudent = 0.0,chargePerSms = 0.0,taxRate = 0.0;

    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private String type = "create",activityTitle = "",taxTitle = "";
    private ProgressDialog progressDialog;
    int subscriptionPlanId = 0,prePaidNumberOfSms = 0;
    private LinearLayout linearLayoutPrePaid;

    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",createdByDateTag = "",createdByUserImageLink = "";
    int createdByHasImage = 0;
    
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
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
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
        
        setContentView(R.layout.activity_create_edit_manage_subscriptions_plan);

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
        databaseReferenceSquareProfile = databaseReference.child("subscriptionPlan");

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

        cardViewPricing = findViewById(R.id.card_view_pricing);
        linearLayoutPrePaid = findViewById(R.id.linear_layout_pre_paid);
        linearLayoutPricing = findViewById(R.id.linear_layout_pricing);
        checkBoxIsSmsFree = findViewById(R.id.check_box_is_sms_free);
        checkBoxIsPrePaid = findViewById(R.id.check_box_is_pre_paid);

        textInputLayoutNumberOfDays = findViewById(R.id.text_input_layout_number_of_days);
        editTextNumberOfDays = findViewById(R.id.edit_text_number_of_days);

        textInputLayoutNumberOfGraceDays = findViewById(R.id.text_input_layout_number_of_grace_days);
        editTextNumberOfGraceDays = findViewById(R.id.edit_text_number_of_grace_days);

        textInputLayoutChargePerStudent = findViewById(R.id.text_input_layout_charge_per_student);
        editTextChargePerStudent = findViewById(R.id.edit_text_charge_per_student);

        textInputLayoutChargePerSms = findViewById(R.id.text_input_layout_charge_per_sms);
        editTextChargePerSms = findViewById(R.id.edit_text_charge_per_sms);

        textInputLayoutPrePaidNumberOfSms = findViewById(R.id.text_input_layout_pre_paid_number_of_sms);
        editTextPrePaidNumberOfSms = findViewById(R.id.edit_text_pre_paid_number_of_sms);

        textViewNumberOfActiveClients = findViewById(R.id.text_view_number_of_active_clients);

        textInputLayoutTaxTitle = findViewById(R.id.text_input_layout_tax_title);
        editTextTaxTitle = findViewById(R.id.edit_text_tax_title);

        textInputLayoutTaxRate = findViewById(R.id.text_input_layout_tax_rate);
        editTextTaxRate = findViewById(R.id.edit_text_tax_rate);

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

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (subscriptionPlanHasImage == 0) {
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

        checkBoxIsSmsFree.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsSmsFree.setTypeface(mTypefaceSubHeading);
        checkBoxIsSmsFree.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutPrePaid);
                } else {
                    AnimationHelper.collapse(linearLayoutPrePaid);
                }
            }
        });

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        checkBoxIsPrePaid.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPrePaid.setTypeface(mTypefaceSubHeading);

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
            editTextTitle.setHint("Subscription plan title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Subscription plan title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Subscription plan abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Subscription plan abbreviation");
        }

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
            textViewNumberOfActiveClients.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            textViewNumberOfActiveClients.setVisibility(VISIBLE);
        }

        cardViewPricing.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutNumberOfDays.setCounterEnabled(true);
        textInputLayoutNumberOfDays.setErrorEnabled(true);
        textInputLayoutNumberOfDays.setCounterMaxLength(10000);
        textInputLayoutNumberOfDays.setTypeface(mTypefaceHeading);

        editTextNumberOfDays.setTypeface(mTypefaceSubHeading);
        editTextNumberOfDays.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfDays.setHint("");
            editTextNumberOfDays.setHint("Number of days");
            editTextNumberOfDays.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfDays.setHint("");
            textInputLayoutNumberOfDays.setHint("Number of days");
        }

        textInputLayoutNumberOfGraceDays.setCounterEnabled(true);
        textInputLayoutNumberOfGraceDays.setErrorEnabled(true);
        textInputLayoutNumberOfGraceDays.setCounterMaxLength(10000);
        textInputLayoutNumberOfGraceDays.setTypeface(mTypefaceHeading);

        editTextNumberOfGraceDays.setTypeface(mTypefaceSubHeading);
        editTextNumberOfGraceDays.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfGraceDays.setHint("");
            editTextNumberOfGraceDays.setHint("Number of grace days");
            editTextNumberOfGraceDays.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfGraceDays.setHint("");
            textInputLayoutNumberOfGraceDays.setHint("Number of grace days");
        }

        textInputLayoutChargePerStudent.setCounterEnabled(true);
        textInputLayoutChargePerStudent.setErrorEnabled(true);
        textInputLayoutChargePerStudent.setCounterMaxLength(100);
        textInputLayoutChargePerStudent.setTypeface(mTypefaceHeading);

        editTextChargePerStudent.setTypeface(mTypefaceSubHeading);
        editTextChargePerStudent.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChargePerStudent.setHint("");
            editTextChargePerStudent.setHint("Charge per student");
            editTextChargePerStudent.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChargePerStudent.setHint("");
            textInputLayoutChargePerStudent.setHint("Charge per student");
        }

        textInputLayoutChargePerSms.setCounterEnabled(true);
        textInputLayoutChargePerSms.setErrorEnabled(true);
        textInputLayoutChargePerSms.setCounterMaxLength(100);
        textInputLayoutChargePerSms.setTypeface(mTypefaceHeading);

        editTextChargePerSms.setTypeface(mTypefaceSubHeading);
        editTextChargePerSms.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChargePerSms.setHint("");
            editTextChargePerSms.setHint("Charge per sms");
            editTextChargePerSms.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextChargePerSms.setHint("");
            textInputLayoutChargePerSms.setHint("Charge per sms");
        }

        textInputLayoutTaxTitle.setCounterEnabled(true);
        textInputLayoutTaxTitle.setErrorEnabled(true);
        textInputLayoutTaxTitle.setCounterMaxLength(150);
        textInputLayoutTaxTitle.setTypeface(mTypefaceHeading);

        editTextTaxTitle.setTypeface(mTypefaceSubHeading);
        editTextTaxTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTaxTitle.setHint("");
            editTextTaxTitle.setHint("Tax title");
            editTextTaxTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTaxTitle.setHint("");
            textInputLayoutTaxTitle.setHint("Tax title");
        }

        textInputLayoutTaxRate.setCounterEnabled(true);
        textInputLayoutTaxRate.setErrorEnabled(true);
        textInputLayoutTaxRate.setCounterMaxLength(100);
        textInputLayoutTaxRate.setTypeface(mTypefaceHeading);

        editTextTaxRate.setTypeface(mTypefaceSubHeading);
        editTextTaxRate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTaxRate.setHint("");
            editTextTaxRate.setHint("Tax rate");
            editTextTaxRate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTaxRate.setHint("");
            textInputLayoutTaxRate.setHint("Tax rate");
        }

        textInputLayoutPrePaidNumberOfSms.setCounterEnabled(true);
        textInputLayoutPrePaidNumberOfSms.setErrorEnabled(true);
        textInputLayoutPrePaidNumberOfSms.setCounterMaxLength(150);
        textInputLayoutPrePaidNumberOfSms.setTypeface(mTypefaceHeading);

        editTextPrePaidNumberOfSms.setTypeface(mTypefaceSubHeading);
        editTextPrePaidNumberOfSms.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPrePaidNumberOfSms.setHint("");
            editTextPrePaidNumberOfSms.setHint("Pre paid number of sms");
            editTextPrePaidNumberOfSms.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPrePaidNumberOfSms.setHint("");
            textInputLayoutPrePaidNumberOfSms.setHint("Pre paid number of sms");
        }

        fabSend.setSize(FloatingActionButton.SIZE_MINI);
        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(editTextTitle.getText().length() > 100){
                        setSnackbar("Subscription plan title has to be less than 100 characters", "alert");
                    }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Subscription plan title cannot be blank", "alert");
                    }else if(editTextAbb.getText().length() > 3){
                        setSnackbar("Subscription plan abbreviation cannot be more than 3 characters", "alert");
                    }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Subscription plan abb cannot be blank", "alert");
                    }else if (editTextNumberOfDays.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Number of days cannot be blank", "alert");
                    }else if(Integer.parseInt(editTextNumberOfDays.getText().toString()) < 1){
                        setSnackbar("Number of days cannot be less than 1", "alert");
                    }else if (editTextNumberOfGraceDays.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Number of grace days cannot be blank", "alert");
                    }else if(Integer.parseInt(editTextNumberOfGraceDays.getText().toString()) < 1){
                        setSnackbar("Number of grace days cannot be less than 1", "alert");
                    }else if (editTextChargePerStudent.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Charge per student cannot be blank", "alert");
                    }else if (editTextChargePerSms.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Charge per sms cannot be blank", "alert");
                    }else if (editTextTaxTitle.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Tax title cannot be blank", "alert");
                    }else if (editTextTaxRate.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Tax rate cannot be blank", "alert");
                    }else if (editTextPrePaidNumberOfSms.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Pre paid number of sms cannot be blank", "alert");
                    }else{
                        fabSend.setEnabled(false);
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditManageSubscriptionsPlanActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new subscription plan");
                            }else{
                                progressDialog.setTitle("Updating subscription plan");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            subscriptionPlanTitle = editTextTitle.getText().toString();
                            subscriptionPlanAbb = editTextAbb.getText().toString();
                            if(checkBoxHasImage.isChecked()){
                                subscriptionPlanHasImage = 1;
                                subscriptionPlanImageLink = subscriptionPlanImageLink;
                            }else{
                                subscriptionPlanHasImage = 0;
                                subscriptionPlanImageLink = "";
                            }

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            if(checkBoxIsSmsFree.isChecked()){
                                isSmsFree = 1;
                            }else{
                                isSmsFree = 0;
                            }

                            if(checkBoxIsPrePaid.isChecked()){
                                isPrePaid = 1;
                            }else{
                                isPrePaid = 0;
                            }

                            numberOfPlanDays = Integer.parseInt(editTextNumberOfDays.getText().toString());
                            numberOfGraceDays = Integer.parseInt(editTextNumberOfGraceDays.getText().toString());
                            chargePerStudent = Double.parseDouble(editTextChargePerStudent.getText().toString());
                            chargePerSms = Double.parseDouble(editTextChargePerSms.getText().toString());
                            taxTitle = editTextTaxTitle.getText().toString();
                            taxRate = Double.parseDouble(editTextTaxRate.getText().toString());
                            prePaidNumberOfSms = Integer.parseInt(editTextPrePaidNumberOfSms.getText().toString());

                            final Context context = view.getContext();
                            String url = URL_API + SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_PLAN;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        fabSend.setEnabled(true);

                                        Log.d(TAG, "Response SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_PLAN " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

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
                                                    setSnackbar("Subscription plan has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create subscription plan. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create subscription plan. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create subscription plan. Please try again","alert");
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
                                        params.put("subscription_plan_id", String.valueOf(subscriptionPlanId));
                                        params.put("plan_title", subscriptionPlanTitle);
                                        params.put("plan_abb", subscriptionPlanAbb);
                                        params.put("plan_has_image", String.valueOf(subscriptionPlanHasImage));
                                        params.put("plan_image_link", subscriptionPlanImageLink);
                                        params.put("number_of_days", String.valueOf(numberOfPlanDays));
                                        params.put("number_of_grace_days", String.valueOf(numberOfGraceDays));
                                        params.put("charge_per_student", String.valueOf(chargePerStudent));
                                        params.put("is_sms_free", String.valueOf(isSmsFree));
                                        params.put("charge_per_sms", String.valueOf(chargePerSms));
                                        params.put("is_prepaid", String.valueOf(isPrePaid));
                                        params.put("tax_title", taxTitle);
                                        params.put("tax_rate", String.valueOf(taxRate));
                                        params.put("pre_paid_number_of_sms", String.valueOf(prePaidNumberOfSms));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subscription_plan_id " + String.valueOf(subscriptionPlanId));
                                        Log.d(TAG, "plan_title " + subscriptionPlanTitle);
                                        Log.d(TAG, "plan_abb " + subscriptionPlanAbb);
                                        Log.d(TAG, "plan_has_image " + String.valueOf(subscriptionPlanHasImage));
                                        Log.d(TAG, "plan_image_link " + subscriptionPlanImageLink);
                                        Log.d(TAG, "number_of_days " + String.valueOf(numberOfPlanDays));
                                        Log.d(TAG, "number_of_grace_days " + String.valueOf(numberOfGraceDays));
                                        Log.d(TAG, "charge_per_student " + String.valueOf(chargePerStudent));
                                        Log.d(TAG, "is_sms_free " + String.valueOf(isSmsFree));
                                        Log.d(TAG, "charge_per_sms " + String.valueOf(chargePerSms));
                                        Log.d(TAG, "is_prepaid " + String.valueOf(isPrePaid));
                                        Log.d(TAG, "tax_title " + taxTitle);
                                        Log.d(TAG, "tax_rate " + String.valueOf(taxRate));
                                        Log.d(TAG, "pre_paid_number_of_sms " + String.valueOf(prePaidNumberOfSms));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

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
                                        fabSend.setEnabled(true);

                                        Log.d(TAG, "Response SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_PLAN " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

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
                                                    setSnackbar("Subscription plan has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create subscription plan. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create subscription plan. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create subscription plan. Please try again","alert");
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
                                        params.put("subscription_plan_id", String.valueOf(subscriptionPlanId));
                                        params.put("plan_title", subscriptionPlanTitle);
                                        params.put("plan_abb", subscriptionPlanAbb);
                                        params.put("plan_has_image", String.valueOf(subscriptionPlanHasImage));
                                        params.put("plan_image_link", subscriptionPlanImageLink);
                                        params.put("number_of_days", String.valueOf(numberOfPlanDays));
                                        params.put("number_of_grace_days", String.valueOf(numberOfGraceDays));
                                        params.put("charge_per_student", String.valueOf(chargePerStudent));
                                        params.put("is_sms_free", String.valueOf(isSmsFree));
                                        params.put("charge_per_sms", String.valueOf(chargePerSms));
                                        params.put("is_prepaid", String.valueOf(isPrePaid));
                                        params.put("tax_title", taxTitle);
                                        params.put("tax_rate", String.valueOf(taxRate));
                                        params.put("pre_paid_number_of_sms", String.valueOf(prePaidNumberOfSms));
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subscription_plan_id " + String.valueOf(subscriptionPlanId));
                                        Log.d(TAG, "plan_title " + subscriptionPlanTitle);
                                        Log.d(TAG, "plan_abb " + subscriptionPlanAbb);
                                        Log.d(TAG, "plan_has_image " + String.valueOf(subscriptionPlanHasImage));
                                        Log.d(TAG, "plan_image_link " + subscriptionPlanImageLink);
                                        Log.d(TAG, "number_of_days " + String.valueOf(numberOfPlanDays));
                                        Log.d(TAG, "number_of_grace_days " + String.valueOf(numberOfGraceDays));
                                        Log.d(TAG, "charge_per_student " + String.valueOf(chargePerStudent));
                                        Log.d(TAG, "is_sms_free " + String.valueOf(isSmsFree));
                                        Log.d(TAG, "charge_per_sms " + String.valueOf(chargePerSms));
                                        Log.d(TAG, "is_prepaid " + String.valueOf(isPrePaid));
                                        Log.d(TAG, "tax_title " + taxTitle);
                                        Log.d(TAG, "tax_rate " + String.valueOf(taxRate));
                                        Log.d(TAG, "pre_paid_number_of_sms " + String.valueOf(prePaidNumberOfSms));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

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

        fabEdit.setSize(FloatingActionButton.SIZE_MINI);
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
            activityTitle = "Create a subscription plan";
        }else{
            /*Get individual subscription plan*/
            subscriptionPlanId = getIntent().getIntExtra("subscription_plan_id",0);
            subscriptionPlanTitle = getIntent().getStringExtra("activity_title");
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                activityTitle = "Edit - "+subscriptionPlanTitle;
            }else {
                activityTitle = subscriptionPlanTitle;
            }

            if(subscriptionPlanId > 0){
                progressDialog = new ProgressDialog(CreateEditManageSubscriptionsPlanActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching subscription plan details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_PLAN;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_PLAN " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get subscription plan details. Please try again","info");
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

                            params.put("subscription_plan_id", String.valueOf(subscriptionPlanId));
                            Log.d(TAG, "subscription_plan_id " + String.valueOf(subscriptionPlanId));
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
                            Log.d(TAG, "Response SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_PLAN " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get subscription plan details. Please try again","info");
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

                            params.put("subscription_plan_id", String.valueOf(subscriptionPlanId));
                            Log.d(TAG, "subscription_plan_id " + String.valueOf(subscriptionPlanId));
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
                    Log.d(TAG, "keyboard is closed");
                    if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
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
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualSubscriptionPlanModel individualSubscriptionPlanModel;

        if (!response.isEmpty()) {
            IndividualSubscriptionPlanObjectModel individualSubscriptionPlanObjectModel = mGson.fromJson(response, IndividualSubscriptionPlanObjectModel.class);
            error = individualSubscriptionPlanObjectModel.isError();
            if(error){
                setSnackbar("Unable to get subscription plan details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualSubscriptionPlanModel = individualSubscriptionPlanObjectModel.getIndividualSubscriptionPlanModel();
                if(individualSubscriptionPlanModel != null){
                    /*Set model variables and call setView*/
                    subscriptionPlanId = individualSubscriptionPlanModel.getSubscriptionPlanId();
                    subscriptionPlanTitle = individualSubscriptionPlanModel.getSubscriptionPlanTitle();
                    subscriptionPlanAbb = individualSubscriptionPlanModel.getSubscriptionPlanAbb();
                    subscriptionPlanHasImage = individualSubscriptionPlanModel.getSubscriptionPlanHasImage();
                    subscriptionPlanImageLink = individualSubscriptionPlanModel.getSubscriptionPlanImageLink();
                    isDeleted = individualSubscriptionPlanModel.getIsDeleted();
                    createdByName = individualSubscriptionPlanModel.getCreatedByUserName();
                    createdByHasImage = individualSubscriptionPlanModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualSubscriptionPlanModel.getCreatedByUserImageLink();
                    createdByAbb = individualSubscriptionPlanModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualSubscriptionPlanModel.getCreatedByUserSubAccountType();
                    createdByDate = individualSubscriptionPlanModel.getDateCreated();
                    createdByDateTag = individualSubscriptionPlanModel.getDateModified();

                    numberOfPlanDays = individualSubscriptionPlanModel.getNumberOfPlanDays();
                    numberOfGraceDays = individualSubscriptionPlanModel.getNumberOfGraceDays();
                    chargePerStudent = individualSubscriptionPlanModel.getChargePerStudent();
                    chargePerSms = individualSubscriptionPlanModel.getChargePerSms();
                    taxTitle = individualSubscriptionPlanModel.getTaxTitle();
                    taxRate = individualSubscriptionPlanModel.getTaxRate();
                    prePaidNumberOfSms = individualSubscriptionPlanModel.getPrePaidNumberOfSms();
                    isSmsFree = individualSubscriptionPlanModel.getIsSmsFree();
                    isPrePaid = individualSubscriptionPlanModel.getIsPrePaid();
                    numberOfActiveClients = individualSubscriptionPlanModel.getNumberOfActiveClients();

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get subscription plan details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get subscription plan details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxIsSmsFree.setEnabled(true);
            checkBoxIsPrePaid.setEnabled(true);
            
            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutNumberOfDays.setEnabled(true);
            textInputLayoutNumberOfGraceDays.setEnabled(true);
            textInputLayoutChargePerStudent.setEnabled(true);
            textInputLayoutChargePerSms.setEnabled(true);
            textInputLayoutTaxTitle.setEnabled(true);
            textInputLayoutTaxRate.setEnabled(true);
            textInputLayoutPrePaidNumberOfSms.setEnabled(true);
            
            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextNumberOfDays.setEnabled(true);
            editTextNumberOfGraceDays.setEnabled(true);
            editTextChargePerStudent.setEnabled(true);
            editTextChargePerSms.setEnabled(true);
            editTextTaxTitle.setEnabled(true);
            editTextTaxRate.setEnabled(true);
            editTextPrePaidNumberOfSms.setEnabled(true);

            circleImageView.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxIsSmsFree.setEnabled(false);
            checkBoxIsPrePaid.setEnabled(false);
            
            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutNumberOfDays.setEnabled(false);
            textInputLayoutNumberOfGraceDays.setEnabled(false);
            textInputLayoutChargePerStudent.setEnabled(false);
            textInputLayoutChargePerSms.setEnabled(false);
            textInputLayoutTaxTitle.setEnabled(false);
            textInputLayoutTaxRate.setEnabled(false);
            textInputLayoutPrePaidNumberOfSms.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextNumberOfDays.setEnabled(false);
            editTextNumberOfGraceDays.setEnabled(false);
            editTextChargePerStudent.setEnabled(false);
            editTextChargePerSms.setEnabled(false);
            editTextTaxTitle.setEnabled(false);
            editTextTaxRate.setEnabled(false);
            editTextPrePaidNumberOfSms.setEnabled(false);

            circleImageView.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if(type.equalsIgnoreCase("create")){

        }else{
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                cardViewCreatedBy.setVisibility(VISIBLE);
                cardViewDelete.setVisibility(VISIBLE);
            }else{
                cardViewCreatedBy.setVisibility(GONE);
                cardViewDelete.setVisibility(GONE);
            }
        }

        textViewActivityTitle.setText(activityTitle);

        if (!subscriptionPlanTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(subscriptionPlanTitle);
        }

        if (!subscriptionPlanAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(subscriptionPlanAbb);
        }

        editTextNumberOfDays.setText(String.valueOf(numberOfPlanDays));
        
        editTextNumberOfGraceDays.setText(String.valueOf(numberOfGraceDays));

        editTextChargePerStudent.setText(String.valueOf(chargePerStudent));

        editTextChargePerSms.setText(String.valueOf(chargePerSms));

        editTextTaxRate.setText(String.valueOf(taxRate));

        editTextPrePaidNumberOfSms.setText(String.valueOf(prePaidNumberOfSms));

        if (!taxTitle.equalsIgnoreCase("")) {
            editTextTaxTitle.setText(taxTitle);
        }

        if(subscriptionPlanHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(isSmsFree > 0){
            checkBoxIsSmsFree.setChecked(true);
        }else{
            checkBoxIsSmsFree.setChecked(false);
        }

        if(isPrePaid > 0){
            checkBoxIsPrePaid.setChecked(true);
        }else{
            checkBoxIsPrePaid.setChecked(false);
        }

        /*Circle Image Code*/
        if (subscriptionPlanHasImage > 0) {
            if (subscriptionPlanImageLink != null) {
                if (subscriptionPlanImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(subscriptionPlanImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(subscriptionPlanImageLink)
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

        if(!type.equalsIgnoreCase("create")){
            fabEdit.show();
            cardViewDelete.setVisibility(VISIBLE);
            checkBoxDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            textViewCreatedByTitle.setVisibility(VISIBLE);
            linearLayoutMainCreatedBy.setVisibility(VISIBLE);
            relativeLayoutImageMainCreateBy.setVisibility(VISIBLE);
            textViewCreatedByName.setVisibility(VISIBLE);
            textViewCreatedByDate.setVisibility(VISIBLE);
            textViewCreatedByDateTag.setVisibility(VISIBLE);
            textViewNumberOfActiveClients.setVisibility(VISIBLE);

            if(isDeleted > 0){
                checkBoxDelete.setChecked(true);
            }else{
                checkBoxDelete.setChecked(false);
            }

            if(createdByHasImage > 0){
                relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(VISIBLE);
                circleImageViewPicCreatedBy.setVisibility(VISIBLE);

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

                relativeLayoutInnerTextViewCreatedBy.setVisibility(VISIBLE);
                textViewAbbCreatedBy.setVisibility(VISIBLE);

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

            textViewNumberOfActiveClients.setText("Number of active clients - "+String.valueOf(numberOfActiveClients));
            textViewNumberOfActiveClients.setText(createdByDateTag);
            textViewNumberOfActiveClients.setTypeface(mTypefaceSubHeading);
            textViewNumberOfActiveClients.setTextColor(ContextCompat.getColor(textViewNumberOfActiveClients.getContext(),ColorProvider.ColorSecondaryText()));
        }else{
            activityTitle = "Create a subscription plan";
            textViewActivityTitle.setText(activityTitle);

            fabEdit.hide();
            cardViewDelete.setVisibility(View.GONE);
            checkBoxDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
            textViewCreatedByTitle.setVisibility(View.GONE);
            linearLayoutMainCreatedBy.setVisibility(View.GONE);
            relativeLayoutImageMainCreateBy.setVisibility(View.GONE);
            textViewCreatedByName.setVisibility(View.GONE);
            textViewCreatedByDate.setVisibility(View.GONE);
            textViewCreatedByDateTag.setVisibility(View.GONE);
            textViewNumberOfActiveClients.setVisibility(View.GONE);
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
                            ActivityCompat.requestPermissions(CreateEditManageSubscriptionsPlanActivity.this,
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
                }
                break;

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }
                break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    subscriptionPlanImageLink = data.getStringExtra("file_path");

                    if (subscriptionPlanImageLink != null) {
                        if (subscriptionPlanImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(subscriptionPlanImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(subscriptionPlanImageLink)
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
                    subscriptionPlanHasImage = 1;
                }
                break;

                default: {
                    /*Do nothing*/
                }break;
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
        uCrop.start(CreateEditManageSubscriptionsPlanActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String subscriptionPlanTitleForFileTemp = subscriptionPlanTitle;
            String subscriptionPlanTitleForFile = subscriptionPlanTitleForFileTemp.replaceAll(" ", "_").toLowerCase();


            String fileName = "record_subscription_plan_image_userId_" + String.valueOf(USER_ID) + "_" + subscriptionPlanTitleForFile
                    + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditManageSubscriptionsPlanActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditManageSubscriptionsPlanActivity");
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
