package in.thinktek.aayaa.ui.activity.createEditView.work;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_COMPLETE_STEP_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_CREATE_UPDATE_STEP_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_UNDO_COMPLETE_STEP_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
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
import android.widget.EditText;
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
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

public class CreateEditViewPlanStepActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewPlanStepActivity.class.getSimpleName();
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
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String stepTitle = "", stepNumber = "";
    int planStepId = 0,isCreator = 1,createdByUserHasImage = 0,isCompleted = 0,planId = 0;
    String createdByDateCreated = "", createdByDateModified = "",createdByUserName = "",createdByUserImageLink = "",
    createdByUserAbb = "", createdByUserSubAccountType = "";

    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutTitle;
    private EditText editTextTitle;
    private TextInputLayout textInputLayoutStepNumber;
    private EditText editTextStepNumber;

    private CardView cardViewCompletedBy;
    private LinearLayout linearLayoutMainCompletedBy;
    private Button buttonComplete;
    private RelativeLayout relativeLayoutImageMainCompletedBy,
            relativeLayoutOuterCircleImageViewCompletedBy,
            relativeLayoutInnerTextViewCompletedBy;
    private CircleImageView circleImageViewPicCompletedBy;
    private TextView textViewCompletedByTag, textViewAbbCompletedBy,
            textViewCompletedByName,textViewCompletedByDate,
            textViewCompletedByDateTag;

    private CardView cardViewCreatedBy;
    private LinearLayout linearLayoutMainCreatedBy;
    private RelativeLayout relativeLayoutImageMainCreatedBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;

    String completedByUserName = "",completedByUserAbb = "",completedByUserImageLink = "",completedByUserSubAccountType = "",
            completedByDateCompleted = "",completedByDateCompletedTag = "";
    int completedByUserHasImage = 0,createdByUserPrimeId = 0,completedByUserPrimeId = 0, completedByUserAccountId = 0,
    createdByUserAccountId = 0;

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
        
        setContentView(R.layout.activity_create_edit_view_assign_plan_step);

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
        textInputLayoutStepNumber = findViewById(R.id.text_input_layout_step_number);
        editTextStepNumber = findViewById(R.id.edit_text_step_number);


        cardViewCompletedBy = findViewById(R.id.card_view_completed_by);
        textViewCompletedByTag = findViewById(R.id.text_view_completed_by_tag);
        linearLayoutMainCompletedBy = findViewById(R.id.linear_layout_main_completed_by);
        relativeLayoutImageMainCompletedBy = findViewById(R.id.relative_layout_image_main_completed_by);
        relativeLayoutOuterCircleImageViewCompletedBy = findViewById(R.id.relative_layout_outer_circle_image_view_completed_by);
        circleImageViewPicCompletedBy = findViewById(R.id.circle_image_view_pic_completed_by);
        relativeLayoutInnerTextViewCompletedBy = findViewById(R.id.relative_layout_inner_text_view_completed_by);
        textViewAbbCompletedBy = findViewById(R.id.text_view_abb_completed_by);
        textViewCompletedByName = findViewById(R.id.text_view_completed_by_name);
        textViewCompletedByDate = findViewById(R.id.text_view_completed_by_date);
        textViewCompletedByDateTag = findViewById(R.id.text_view_completed_by_date_tag);
        buttonComplete = findViewById(R.id.button_complete);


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
            editTextTitle.setHint("Step title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Step title");
        }

        textInputLayoutStepNumber.setCounterEnabled(true);
        textInputLayoutStepNumber.setErrorEnabled(true);
        textInputLayoutStepNumber.setCounterMaxLength(3);
        textInputLayoutStepNumber.setTypeface(mTypefaceHeading);

        editTextStepNumber.setTypeface(mTypefaceSubHeading);
        editTextStepNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStepNumber.setHint("");
            editTextStepNumber.setHint("Step number");
            editTextStepNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextStepNumber.setHint("");
            textInputLayoutStepNumber.setHint("Step number");
        }


        cardViewCompletedBy.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textViewCompletedByTag.setText("Completed by - ");
        textViewCompletedByTag.setTypeface(mTypefaceSubHeading);
        textViewCompletedByTag.setTextColor(ContextCompat.getColor(textViewCompletedByTag.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewCompletedByName.setTypeface(mTypefaceHeading);
        textViewCompletedByName.setTextColor(ContextCompat.getColor(textViewCompletedByName.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewCompletedByDate.setTypeface(mTypefaceSubHeading);
        textViewCompletedByDate.setTextColor(ContextCompat.getColor(textViewCompletedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCompletedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCompletedByDateTag.setTextColor(ContextCompat.getColor(textViewCompletedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        relativeLayoutImageMainCompletedBy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                launchNewIntent.putExtra("type","view");
                launchNewIntent.putExtra("user_name",completedByUserName);
                launchNewIntent.putExtra("user_abb",completedByUserAbb);
                launchNewIntent.putExtra("user_has_image",completedByUserHasImage);
                launchNewIntent.putExtra("user_image_link",completedByUserImageLink);
                launchNewIntent.putExtra("user_sub_account_type",completedByUserSubAccountType);
                launchNewIntent.putExtra("user_is_online",0);
                launchNewIntent.putExtra("user_prime_id",completedByUserPrimeId);
                launchNewIntent.putExtra("user_account_id",completedByUserAccountId);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        buttonComplete.setText("Complete");
        buttonComplete.setTypeface(mTypefaceHeading);
        buttonComplete.setBackgroundColor(ContextCompat.getColor(buttonComplete.getContext(), R.color.ColorButtonSelect));
        buttonComplete.setTextColor(ContextCompat.getColor(buttonComplete.getContext(), R.color.ColorWhite));
        buttonComplete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buttonComplete.setEnabled(false);
                if(isCompleted > 0){
                    progressDialog = new ProgressDialog(CreateEditViewPlanStepActivity.this);
                    progressDialog.setMessage("Marking step as uncompleted ....");
                    progressDialog.setTitle("Step uncompleted !");
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.show();
                    String url = URL_API + PLAN_UNDO_COMPLETE_STEP_PLAN;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response PLAN_UNDO_COMPLETE_STEP_PLAN " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                buttonComplete.setEnabled(true);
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
                                            setSnackbar("Step marked as uncompleted !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar("Unable to mark step as uncompleted. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to mark step as uncompleted. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonComplete.setEnabled(true);
                                setSnackbar("Unable to mark step as uncompleted. Please try again", "alert");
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

                                params.put("plan_id", String.valueOf(planId));
                                Log.d(TAG, "plan_id " + String.valueOf(planId));
                                params.put("plan_step_id", String.valueOf(planStepId));
                                Log.d(TAG, "plan_step_id " + String.valueOf(planStepId));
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

                        MySingleton.getInstance(v.getContext()).addToRequestQueue(gZipRequest);
                    }else{
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response PLAN_UNDO_COMPLETE_STEP_PLAN " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                buttonComplete.setEnabled(true);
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
                                            setSnackbar("Step marked as uncompleted !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar("Unable to mark step as uncompleted. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to mark step as uncompleted. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonComplete.setEnabled(true);
                                setSnackbar("Unable to mark step as uncompleted. Please try again", "alert");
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

                                params.put("plan_id", String.valueOf(planId));
                                Log.d(TAG, "plan_id " + String.valueOf(planId));
                                params.put("plan_step_id", String.valueOf(planStepId));
                                Log.d(TAG, "plan_step_id " + String.valueOf(planStepId));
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

                        MySingleton.getInstance(v.getContext()).addToRequestQueue(stringRequest);
                    }
                }else{
                    progressDialog = new ProgressDialog(CreateEditViewPlanStepActivity.this);
                    progressDialog.setMessage("Marking step as completed ....");
                    progressDialog.setTitle("Step completed !");
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.show();
                    String url = URL_API + PLAN_COMPLETE_STEP_PLAN;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response PLAN_COMPLETE_STEP_PLAN " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                buttonComplete.setEnabled(true);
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
                                            setSnackbar("Step marked as completed !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar("Unable to mark step as completed. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to mark step as completed. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonComplete.setEnabled(true);
                                setSnackbar("Unable to mark step as completed. Please try again", "alert");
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

                                params.put("plan_id", String.valueOf(planId));
                                Log.d(TAG, "plan_id " + String.valueOf(planId));
                                params.put("plan_step_id", String.valueOf(planStepId));
                                Log.d(TAG, "plan_step_id " + String.valueOf(planStepId));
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

                        MySingleton.getInstance(v.getContext()).addToRequestQueue(gZipRequest);
                    }else{
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response PLAN_COMPLETE_STEP_PLAN " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                buttonComplete.setEnabled(true);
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
                                            setSnackbar("Step marked as completed !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar("Unable to mark step as completed. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to mark step as completed. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonComplete.setEnabled(true);
                                setSnackbar("Unable to mark step as completed. Please try again", "alert");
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

                                params.put("plan_id", String.valueOf(planId));
                                Log.d(TAG, "plan_id " + String.valueOf(planId));
                                params.put("plan_step_id", String.valueOf(planStepId));
                                Log.d(TAG, "plan_step_id " + String.valueOf(planStepId));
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

                        MySingleton.getInstance(v.getContext()).addToRequestQueue(stringRequest);
                    }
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

        relativeLayoutImageMainCreatedBy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                launchNewIntent.putExtra("type","view");
                launchNewIntent.putExtra("user_name",createdByUserName);
                launchNewIntent.putExtra("user_abb",createdByUserAbb);
                launchNewIntent.putExtra("user_has_image",createdByUserHasImage);
                launchNewIntent.putExtra("user_image_link",createdByUserImageLink);
                launchNewIntent.putExtra("user_sub_account_type",createdByUserSubAccountType);
                launchNewIntent.putExtra("user_is_online",0);
                launchNewIntent.putExtra("user_prime_id",createdByUserPrimeId);
                launchNewIntent.putExtra("user_account_id",createdByUserAccountId);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Title has to be less than 250 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Title cannot be blank ", "alert");
                    } else if (editTextStepNumber.getText().length() > 3) {
                        setSnackbar("Step number has to be less than 3 digits", "alert");
                    } else if (editTextStepNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Step number cannot be blank ", "alert");
                    } else if (isCompleted > 0) {
                        setSnackbar("Step has been completed. Can't make changes now", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewPlanStepActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new a step");
                            } else {
                                progressDialog.setTitle("Updating step");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            stepTitle = editTextTitle.getText().toString();
                            stepNumber = editTextStepNumber.getText().toString();
                            
                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + PLAN_CREATE_UPDATE_STEP_PLAN;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response PLAN_CREATE_UPDATE_STEP_PLAN " + response);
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
                                                    setSnackbar("Step has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create step. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create step. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create step. Please try again", "alert");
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
                                        params.put("step_title", stepTitle);
                                        params.put("step_number", stepNumber);
                                        params.put("plan_id", String.valueOf(planId));

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("plan_step_id", String.valueOf(planStepId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "step_title " + stepNumber);
                                        Log.d(TAG, "step_number " + stepNumber);
                                        Log.d(TAG, "plan_id " + String.valueOf(planId));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "plan_step_id " + String.valueOf(planStepId));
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
                                        Log.d(TAG, "Response PLAN_CREATE_UPDATE_STEP_PLAN " + response);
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
                                                    setSnackbar("Step has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create step. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create step. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create step. Please try again", "alert");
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
                                        params.put("step_title", stepTitle);
                                        params.put("step_number", stepNumber);
                                        params.put("plan_id", String.valueOf(planId));

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("plan_step_id", String.valueOf(planStepId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "step_title " + stepNumber);
                                        Log.d(TAG, "step_number " + stepNumber);
                                        Log.d(TAG, "plan_id " + String.valueOf(planId));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "plan_step_id " + String.valueOf(planStepId));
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

        planId = getIntent().getIntExtra("plan_id", 0);
        if (planId == 0) {
            finish();
        }

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a step";
        } else {
            /*Get individual step*/
            planStepId = getIntent().getIntExtra("plan_step_id", 0);
            stepTitle = getIntent().getStringExtra("step_title");
            stepNumber = getIntent().getStringExtra("step_number");
            isCreator = getIntent().getIntExtra("is_creator", 0);
            isCompleted =  getIntent().getIntExtra("is_completed", 0);

            createdByUserName = getIntent().getStringExtra("created_by_user_name");
            createdByUserAbb = getIntent().getStringExtra("created_by_user_abb");
            createdByUserHasImage = getIntent().getIntExtra("created_by_user_has_image", 0);
            createdByUserImageLink = getIntent().getStringExtra("created_by_user_image_link");
            createdByUserSubAccountType = getIntent().getStringExtra("created_by_user_sub_account_type");
            createdByDateCreated = getIntent().getStringExtra("created_by_date_created");
            createdByDateModified = getIntent().getStringExtra("created_by_date_modified");
            createdByUserPrimeId = getIntent().getIntExtra("created_by_user_prime_id",0);
            createdByUserAccountId = getIntent().getIntExtra("created_by_user_account_id",0);

            completedByUserName = getIntent().getStringExtra("completed_by_user_name");
            completedByUserAbb = getIntent().getStringExtra("completed_by_user_abb");
            completedByUserHasImage = getIntent().getIntExtra("completed_by_user_has_image", 0);
            completedByUserImageLink = getIntent().getStringExtra("completed_by_user_image_link");
            completedByUserSubAccountType = getIntent().getStringExtra("completed_by_user_sub_account_type");
            completedByDateCompleted = getIntent().getStringExtra("completed_by_date_completed");
            completedByDateCompletedTag = getIntent().getStringExtra("completed_by_date_created_tag");
            completedByUserPrimeId = getIntent().getIntExtra("completed_by_user_prime_id",0);
            completedByUserAccountId = getIntent().getIntExtra("completed_by_user_account_id",0);

            activityTitle = "Edit - " + stepTitle;
            if (planStepId == 0) {
                finish();
            }
        }

        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                coordinatorLayout.getWindowVisibleDisplayFrame(r);
                int screenHeight = coordinatorLayout.getRootView().getHeight();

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
                    Log.d(TAG, "keyboard is closed");
                    if(isCreator > 0){
                        fabEdit.setVisibility(VISIBLE);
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

            cardViewCompletedBy.setVisibility(GONE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewDetails.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);
            cardViewCompletedBy.setVisibility(VISIBLE);

            if(isCreator > 0){
                if(isCompleted > 0){
                    fabEdit.setVisibility(GONE);
                }else{
                    fabEdit.setVisibility(VISIBLE);
                }
            }else{
                fabEdit.setVisibility(GONE);
            }
        }

        if (canEdit) {
            checkBoxDelete.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            editTextTitle.setEnabled(true);

            textInputLayoutStepNumber.setEnabled(true);
            editTextStepNumber.setEnabled(true);

            if(isCompleted > 0){
                buttonComplete.setEnabled(false);
            }else{
                buttonComplete.setEnabled(true);
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxDelete.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            editTextTitle.setEnabled(false);

            textInputLayoutStepNumber.setEnabled(false);
            editTextStepNumber.setEnabled(false);

            buttonComplete.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!stepTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(stepTitle);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if (!stepNumber.equalsIgnoreCase("")) {
            editTextStepNumber.setText(stepNumber);
        }

        if(isCompleted > 0){
            buttonComplete.setText("Undo Complete");
            buttonComplete.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorWarning));
        }else{
            buttonComplete.setText("Complete");
            buttonComplete.setBackgroundColor(ContextCompat.getColor(context,R.color.MainColorPrimary));
        }

        if(isCompleted > 0){
            AnimationHelper.expand(linearLayoutMainCompletedBy);

            textViewCompletedByName.setText(completedByUserName);
            textViewCompletedByName.setTypeface(mTypefaceHeading);
            textViewCompletedByName.setTextColor(ContextCompat.getColor(textViewCompletedByName.getContext(),
                    ColorProvider.ColorPrimary(completedByUserSubAccountType)));

            textViewCompletedByTag.setText("Completed by - ");
            textViewCompletedByTag.setTypeface(mTypefaceSubHeading);
            textViewCompletedByTag.setTextColor(ContextCompat.getColor(textViewCompletedByTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            textViewCompletedByDateTag.setText(completedByDateCompletedTag);
            textViewCompletedByDateTag.setTypeface(mTypefaceSubHeading);
            textViewCompletedByDateTag.setTextColor(ContextCompat.getColor(textViewCompletedByDateTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            textViewCompletedByDate.setText(completedByDateCompleted);
            textViewCompletedByDate.setTypeface(mTypefaceSubHeading);
            textViewCompletedByDate.setTextColor(ContextCompat.getColor(textViewCompletedByDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (completedByUserHasImage > 0) {
                relativeLayoutOuterCircleImageViewCompletedBy.setVisibility(View.VISIBLE);
                circleImageViewPicCompletedBy.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewCompletedBy.setVisibility(View.GONE);
                textViewAbbCompletedBy.setVisibility(View.GONE);

                if (completedByUserImageLink != null) {
                    if (completedByUserImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(completedByUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCompletedBy);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(completedByUserImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicCompletedBy);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicCompletedBy.getContext()).clear(
                            circleImageViewPicCompletedBy.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicCompletedBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicCompletedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicCompletedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewCompletedBy.setVisibility(View.GONE);
                circleImageViewPicCompletedBy.setVisibility(View.GONE);

                relativeLayoutInnerTextViewCompletedBy.setVisibility(View.VISIBLE);
                textViewAbbCompletedBy.setVisibility(View.VISIBLE);

                textViewAbbCompletedBy.setText(completedByUserAbb);
                textViewAbbCompletedBy.setTypeface(mTypefaceHeading);
                textViewAbbCompletedBy.setTextColor(ContextCompat.getColor(textViewAbbCompletedBy.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewCompletedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCompletedBy.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbCompletedBy.setBackground(ContextCompat.getDrawable(textViewAbbCompletedBy.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        }else{
            AnimationHelper.collapse(linearLayoutMainCompletedBy);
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
