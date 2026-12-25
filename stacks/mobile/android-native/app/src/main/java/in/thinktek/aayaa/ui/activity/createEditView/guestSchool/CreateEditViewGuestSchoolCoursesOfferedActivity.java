package in.thinktek.aayaa.ui.activity.createEditView.guestSchool;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_COURSE;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_COURSE;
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

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.guestSchool.IndividualGuestSchoolCourseModel;
import in.thinktek.aayaa.model.individual.guestSchool.IndividualGuestSchoolCourseObjectModel;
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

public class CreateEditViewGuestSchoolCoursesOfferedActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewGuestSchoolCoursesOfferedActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag,textViewStreamTag,textViewAbbStream,textViewStreamTitle,textViewCourseTag,
            textViewAbbCourse,textViewCourseTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDetails, cardViewDelete, cardViewCreatedBy,
            cardViewStream,cardViewCourse;
    private LinearLayout linearLayoutMain, linearLayoutDetails,linearLayoutMainCreatedBy,
            linearLayoutMainStream,linearLayoutMainCourse;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy,relativeLayoutImageMainStream,
            relativeLayoutOuterCircleImageViewStream, relativeLayoutInnerTextViewStream,
            relativeLayoutImageMainCourse,relativeLayoutOuterCircleImageViewCourse,
            relativeLayoutInnerTextViewCourse;
    private CircleImageView circleImageViewPicCreatedBy,circleImageViewPicStream,
            circleImageViewPicCourse;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutCourseCost;
    private EditText editTextCourseCost;
    private String courseImageLink = "", courseAbb = "", errorMessage = "",
            courseTitle = "";
    private double courseCost = 0;

    private AlertDialog mAlertDialog;
    private boolean changesMade = false, canEdit = false,
            streamSelected = false, courseSelected = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SELECT_STREAM = 333;
    private static final int REQUEST_SELECT_COURSE = 444;
    private String type = "create",activityTitle,streamImageLink = "",streamTitle = "",
            streamAbb = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectStream,buttonSelectCourse;
    int courseId = 0,courseHasImage = 0,isDeleted = 0,streamId = 0,streamHasImage = 0,
            courseOfferedId = 0;

    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "";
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
        setContentView(R.layout.activity_create_edit_view_guest_school_courses_offered);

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

        textInputLayoutCourseCost = findViewById(R.id.text_input_layout_course_cost);
        editTextCourseCost = findViewById(R.id.edit_text_course_cost);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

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

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutCourseCost.setCounterEnabled(true);
        textInputLayoutCourseCost.setErrorEnabled(true);
        textInputLayoutCourseCost.setCounterMaxLength(10);
        textInputLayoutCourseCost.setTypeface(mTypefaceHeading);

        editTextCourseCost.setTypeface(mTypefaceSubHeading);
        editTextCourseCost.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutCourseCost.setHint("");
            editTextCourseCost.setHint("Course cost");
            editTextCourseCost.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextCourseCost.setHint("");
            textInputLayoutCourseCost.setHint("Course cost");
        }

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));


        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        buttonSelectStream.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title","Select stream");
                intent.putExtra("select","stream");
                intent.putExtra("type","school");
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                    intent.putExtra("id",SCHOOL_ID);
                }else{
                    intent.putExtra("id",GUEST_SCHOOL_ID);
                }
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

        fabSend.setSize(FloatingActionButton.SIZE_MINI);
        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if(editTextCourseCost.getText().length() > 10){
                        setSnackbar("Course cost has to be less than 11 characters", "alert");
                    }else if (editTextCourseCost.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Course cost cannot be blank ", "alert");
                    }else if (streamId == 0){
                        setSnackbar("Please select a stream ", "alert");
                    }else if(!streamSelected){
                        setSnackbar("Please select a stream ", "alert");
                    }else if (courseId == 0){
                        setSnackbar("Please select a course ", "alert");
                    }else if(!courseSelected){
                        setSnackbar("Please select a course ", "alert");
                    }else{
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewGuestSchoolCoursesOfferedActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if(type.equalsIgnoreCase("create")){
                                progressDialog.setTitle("Creating new guest school course cost");
                            }else{
                                progressDialog.setTitle("Updating guest school course cost");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            courseCost = Double.parseDouble(editTextCourseCost.getText().toString());

                            if(checkBoxDelete.isChecked()){
                                isDeleted = 1;
                            }else{
                                isDeleted = 0;
                            }

                            final Context context = view.getContext();
                            String url = URL_API + SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_COURSE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_COURSE " + response);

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
                                                    setSnackbar("Guest school course fee has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create guest school course fee. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create guest school course fee. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create guest school course fee. Please try again","alert");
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
                                        params.put("course_cost", String.valueOf(courseCost));
                                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("course_id", String.valueOf(courseId));
                                        params.put("course_offered_id", String.valueOf(courseOfferedId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "course_cost " + String.valueOf(courseCost));
                                        Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "course_id " + String.valueOf(courseId));
                                        Log.d(TAG, "course_offered_id " + String.valueOf(courseOfferedId));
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
                                        Log.d(TAG, "Response SCHOOL_CREATE_UPDATE_GUEST_SCHOOL_COURSE " + response);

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
                                                    setSnackbar("Guest school course fee has been created","info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create guest school course fee. Please try again","alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        }else{
                                            setSnackbar("Unable to create guest school course fee. Please try again","alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        setSnackbar("Unable to create guest school course fee. Please try again","alert");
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
                                        params.put("course_cost", String.valueOf(courseCost));
                                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("course_id", String.valueOf(courseId));
                                        params.put("course_offered_id", String.valueOf(courseOfferedId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "course_cost " + String.valueOf(courseCost));
                                        Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "course_id " + String.valueOf(courseId));
                                        Log.d(TAG, "course_offered_id " + String.valueOf(courseOfferedId));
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
            activityTitle = "Create a guest school course fee";
        }else{
            /*Get individual stream*/
            courseOfferedId = getIntent().getIntExtra("course_offered_id",0);
            Log.d(TAG, "getIntExtra courseOfferedId " + String.valueOf(courseOfferedId));
            activityTitle = "Edit - Guest school course fee";
            if(courseOfferedId > 0){
                progressDialog = new ProgressDialog(CreateEditViewGuestSchoolCoursesOfferedActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching guest school course fee details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_COURSE;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_COURSE " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guest school course fee details. Please try again","info");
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

                            params.put("course_offered_id", String.valueOf(courseOfferedId));
                            Log.d(TAG, "course_offered_id " + String.valueOf(courseOfferedId));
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
                            Log.d(TAG, "Response SCHOOL_GET_INDIVIDUAL_GUEST_SCHOOL_COURSE " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get guest school course fee details. Please try again","info");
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

                            params.put("course_offered_id", String.valueOf(courseOfferedId));
                            Log.d(TAG, "course_offered_id " + String.valueOf(courseOfferedId));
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
                    fabEdit.setVisibility(GONE);
                    Log.d(TAG, "keyboard is open");
                } else {
                    if(type.equalsIgnoreCase("create")) {
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        fabEdit.setVisibility(VISIBLE);
                    }
                    Log.d(TAG, "keyboard is closed");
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
        IndividualGuestSchoolCourseModel individualGuestSchoolCourseModel;

        if (!response.isEmpty()) {
            IndividualGuestSchoolCourseObjectModel individualGuestSchoolCourseObjectModel = mGson.fromJson(response, IndividualGuestSchoolCourseObjectModel.class);
            error = individualGuestSchoolCourseObjectModel.isError();
            if(error){
                setSnackbar("Unable to get guest school course fee details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualGuestSchoolCourseModel = individualGuestSchoolCourseObjectModel.getIndividualGuestSchoolCourseModel();
                if(individualGuestSchoolCourseModel != null){
                    /*Set model variables and call setView*/
                    courseOfferedId = individualGuestSchoolCourseModel.getCourseOfferedId();
                    courseCost = individualGuestSchoolCourseModel.getCourseCost();
                    isDeleted = individualGuestSchoolCourseModel.getIsDeleted();
                    createdByName = individualGuestSchoolCourseModel.getCreatedByUserName();
                    createdByHasImage = individualGuestSchoolCourseModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualGuestSchoolCourseModel.getCreatedByUserImageLink();
                    createdByAbb = individualGuestSchoolCourseModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualGuestSchoolCourseModel.getCreatedByUserSubAccountType();
                    createdByDate = individualGuestSchoolCourseModel.getDateCreated();
                    createdByDateTag = individualGuestSchoolCourseModel.getDateModified();

                    streamId = individualGuestSchoolCourseModel.getStreamId();
                    streamTitle = individualGuestSchoolCourseModel.getStreamTitle();
                    streamAbb = individualGuestSchoolCourseModel.getStreamAbb();
                    streamHasImage = individualGuestSchoolCourseModel.getStreamHasImage();
                    streamImageLink = individualGuestSchoolCourseModel.getStreamImageLink();

                    courseId = individualGuestSchoolCourseModel.getCourseId();
                    courseTitle = individualGuestSchoolCourseModel.getCourseTitle();
                    courseAbb = individualGuestSchoolCourseModel.getCourseAbb();
                    courseHasImage = individualGuestSchoolCourseModel.getCourseHasImage();
                    courseImageLink = individualGuestSchoolCourseModel.getCourseImageLink();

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

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get guest school course fee details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get guest school course fee details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (canEdit) {
            checkBoxDelete.setEnabled(true);
            textInputLayoutCourseCost.setEnabled(true);

            AnimationHelper.expand(buttonSelectStream);
            buttonSelectStream.setEnabled(true);

            AnimationHelper.expand(buttonSelectCourse);
            buttonSelectCourse.setEnabled(true);

            editTextCourseCost.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxDelete.setEnabled(false);
            textInputLayoutCourseCost.setEnabled(false);

            AnimationHelper.collapse(buttonSelectStream);
            buttonSelectStream.setEnabled(false);

            AnimationHelper.collapse(buttonSelectCourse);
            buttonSelectCourse.setEnabled(false);

            editTextCourseCost.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        editTextCourseCost.setText(String.valueOf(courseCost));

        if(streamSelected){
            AnimationHelper.expand(linearLayoutMainStream);
            buttonSelectCourse.setText("Change Stream");
        }else{
            AnimationHelper.collapse(linearLayoutMainStream);
            buttonSelectCourse.setText("Select Stream");
        }

        if(courseSelected){
            AnimationHelper.expand(linearLayoutMainCourse);
            buttonSelectCourse.setText("Change Course");
        }else{
            AnimationHelper.collapse(linearLayoutMainCourse);
            buttonSelectCourse.setText("Select Course");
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
                circleImageViewPicStream.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
            textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                circleImageViewPicCourse.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
            textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewStreamTag.setText("Stream - ");
        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(),ColorProvider.ColorSecondaryText()));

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

            buttonSelectStream.setText("Change stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            buttonSelectCourse.setText("Change course");
            buttonSelectCourse.setTypeface(mTypefaceHeading);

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

            textViewCreatedByName.setText(createdByName);
            textViewCreatedByName.setTypeface(mTypefaceHeading);
            textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),
                    ColorProvider.ColorPrimary(createdByUserSubAccountType)));

            textViewCreatedByDate.setText("Date created - "+createdByDate);
            textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
            textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            textViewCreatedByDateTag.setText(createdByDateTag);
            textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
            textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }else{
            activityTitle = "Create a guest school course fee";
            textViewActivityTitle.setText(activityTitle);

            buttonSelectStream.setText("Select stream");
            buttonSelectStream.setTypeface(mTypefaceHeading);

            buttonSelectCourse.setText("Select course");
            buttonSelectCourse.setTypeface(mTypefaceHeading);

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
     * permission, otherwise it is requested directly. CreateEditViewGuestSchoolCoursesOfferedActivity
     */
    protected void requestPermission(final String permission, String rationale, final int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            showAlertDialog(getString(R.string.permission_title_rationale), rationale,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(CreateEditViewGuestSchoolCoursesOfferedActivity.this,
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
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
                    setViews(this);
                }break;

                case REQUEST_SELECT_COURSE:{
                    courseImageLink = data.getStringExtra("select_image_link");
                    courseHasImage = data.getIntExtra("select_has_image", 0);
                    courseId = data.getIntExtra("select_id",0);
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
                    }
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
            }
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
}
