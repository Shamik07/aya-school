package in.thinktek.aayaa.ui.activity.createEditView.schoolStructure;

import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.DIVISION_ADD_REMOVE_DIVISION_MONITOR;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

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
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateDivisionMonitorStudentActivity extends AppCompatActivity {
    private static final String TAG = CreateDivisionMonitorStudentActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewStudentTag, textViewAbbStudent, textViewStudentName;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewStudent;
    private LinearLayout linearLayoutMain, linearLayoutMainStudent;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;

    private String errorMessage = "";
    private AlertDialog mAlertDialog;
    private boolean studentSelected = false;
    private static final int REQUEST_SELECT_STUDENT_FOR_DIVISION_MONITOR = 714;
    private String activityTitle, studentImageLink = "", studentName = "",
            studentAbb = "", divisionName = "", divisionImageLink = "", divisionAbb = "",
            studentUserSubAccountType = "", studentDescription = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectStudent;
    int studentId = 0, studentHasImage = 0, schoolDivId = 0, divisionHasImage = 0;

    private RelativeLayout relativeLayoutImageMainStudent, relativeLayoutOuterCircleImageViewStudent,
            relativeLayoutInnerTextViewStudent;
    private CircleImageView circleImageViewPicStudent;

    CardView cardViewDivision;
    LinearLayout linearLayoutMainHasDivision;
    TextView textViewDivisionTag;
    LinearLayout linearLayoutMainDivision;
    RelativeLayout relativeLayoutImageMainDivision;
    RelativeLayout relativeLayoutOuterCircleImageViewDivision;
    CircleImageView circleImageViewPicDivision;
    RelativeLayout relativeLayoutInnerTextViewDivision;
    TextView textViewAbbDivision;
    TextView textViewDivisionTitle;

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

        setContentView(R.layout.activity_create_division_monitor);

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

        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewStudent = findViewById(R.id.card_view_student);
        textViewStudentTag = findViewById(R.id.text_view_student_tag);
        linearLayoutMainStudent = findViewById(R.id.linear_layout_main_student);
        relativeLayoutImageMainStudent = findViewById(R.id.relative_layout_image_main_student);
        relativeLayoutOuterCircleImageViewStudent = findViewById(R.id.relative_layout_outer_circle_image_view_student);
        circleImageViewPicStudent = findViewById(R.id.circle_image_view_pic_student);
        relativeLayoutInnerTextViewStudent = findViewById(R.id.relative_layout_inner_text_view_student);
        textViewAbbStudent = findViewById(R.id.text_view_abb_student);
        textViewStudentName = findViewById(R.id.text_view_student_title);
        buttonSelectStudent = findViewById(R.id.button_select_student);

        cardViewDivision = findViewById(R.id.card_view_division);
        linearLayoutMainHasDivision = findViewById(R.id.linear_layout_has_division);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);

        fabSend = findViewById(R.id.fab_send);

        /*Manage intents here*/
        divisionName = getIntent().getStringExtra("division_name");
        divisionAbb = getIntent().getStringExtra("division_abb");
        divisionHasImage = getIntent().getIntExtra("division_has_image", 0);
        divisionImageLink = getIntent().getStringExtra("division_image_link");
        schoolDivId = getIntent().getIntExtra("school_div_id", 0);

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

        activityTitle = "Add a student to division's list of monitors";

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        cardViewStudent.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectStudent.setTypeface(mTypefaceHeading);
        buttonSelectStudent.setBackgroundColor(ContextCompat.getColor(buttonSelectStudent.getContext(), R.color.ColorButtonSelect));
        buttonSelectStudent.setTextColor(ContextCompat.getColor(buttonSelectStudent.getContext(), R.color.ColorWhite));
        buttonSelectStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select student for division monitor");
                intent.putExtra("select", "student");
                intent.putExtra("type", "students_for_division_monitor");
                intent.putExtra("id", schoolDivId);
                startActivityForResult(intent, REQUEST_SELECT_STUDENT_FOR_DIVISION_MONITOR);
            }
        });

        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewDivisionTag.setText("Division - ");
        textViewDivisionTag.setTypeface(mTypefaceHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(), ColorProvider.ColorPrimaryText()));
        textViewDivisionTitle.setTypeface(mTypefaceHeading);
        textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (studentId == 0) {
                    setSnackbar("Please select a student", "alert");
                } else if (!studentSelected) {
                    setSnackbar("Please select a student", "alert");
                } else if (schoolDivId == 0) {
                    finish();
                } else {
                    boolean isOnline;
                    isOnline = General.isOnline();
                    if (isOnline) {
                        progressDialog = new ProgressDialog(CreateDivisionMonitorStudentActivity.this);
                        progressDialog.setMessage("Uploading ....");
                        progressDialog.setTitle("Adding student as division monitor");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();
                        fabSend.setEnabled(false);
                        final Context context = view.getContext();
                        String url = URL_API + DIVISION_ADD_REMOVE_DIVISION_MONITOR;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response DIVISION_ADD_REMOVE_DIVISION_MONITOR " + response);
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
                                            if(result){
                                                setSnackbar("Student has been added to division's list of monitors", "info");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to add student as division monitor. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to add student as division monitor. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to add student as division monitor. Please try again", "alert");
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

                                    params.put("school_div_id", String.valueOf(schoolDivId));
                                    params.put("student_id", String.valueOf(studentId));
                                    params.put("division_monitor_id", String.valueOf(0));

                                    Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                    Log.d(TAG, "student_id " + String.valueOf(studentId));
                                    Log.d(TAG, "division_monitor_id " + String.valueOf(0));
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
                                    Log.d(TAG, "Response DIVISION_ADD_REMOVE_DIVISION_MONITOR " + response);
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
                                            if(result){
                                                setSnackbar("Student has been added to division's list of monitors", "info");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to add student as division monitor. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to add student as division monitor. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to add student as division monitor. Please try again", "alert");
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

                                    params.put("school_div_id", String.valueOf(schoolDivId));
                                    params.put("student_id", String.valueOf(studentId));
                                    params.put("division_monitor_id", String.valueOf(0));

                                    Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                    Log.d(TAG, "student_id " + String.valueOf(studentId));
                                    Log.d(TAG, "division_monitor_id " + String.valueOf(0));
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
                    } else {
                        noInternetError();
                    }
                }

            }
        });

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
                } else {
                    // keyboard is closed
                    fabSend.show();
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    public void setViews(Context context) {
        cardViewStudent.setVisibility(VISIBLE);
        cardViewDivision.setVisibility(VISIBLE);

        AnimationHelper.expand(buttonSelectStudent);
        buttonSelectStudent.setEnabled(true);

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        if (studentSelected) {
            AnimationHelper.expand(linearLayoutMainStudent);
            buttonSelectStudent.setText("Change student");
        } else {
            AnimationHelper.collapse(linearLayoutMainStudent);
            buttonSelectStudent.setText("Select student");
        }

        AnimationHelper.expand(linearLayoutMainHasDivision);

        /*Circle Image Code*/
        textViewStudentTag.setText("Student - ");
        textViewStudentTag.setTypeface(mTypefaceHeading);
        textViewStudentTag.setTextColor(ContextCompat.getColor(textViewStudentTag.getContext(), ColorProvider.ColorPrimaryText()));

        if (studentSelected) {
            if (studentHasImage > 0) {
                relativeLayoutOuterCircleImageViewStudent.setVisibility(View.VISIBLE);
                circleImageViewPicStudent.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStudent.setVisibility(View.GONE);
                textViewAbbStudent.setVisibility(View.GONE);

                if (studentImageLink != null) {
                    if (studentImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(studentImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudent);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(studentImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStudent);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicStudent.getContext()).clear(
                            circleImageViewPicStudent.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicStudent.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicStudent.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(studentUserSubAccountType)));
                circleImageViewPicStudent.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewStudent.setVisibility(View.GONE);
                circleImageViewPicStudent.setVisibility(View.GONE);

                relativeLayoutInnerTextViewStudent.setVisibility(View.VISIBLE);
                textViewAbbStudent.setVisibility(View.VISIBLE);

                textViewAbbStudent.setText(studentAbb);
                textViewAbbStudent.setTypeface(mTypefaceHeading);
                textViewAbbStudent.setTextColor(ContextCompat.getColor(textViewAbbStudent.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewStudent.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStudent.getContext(),
                        CircleProvider.ColorDark(studentUserSubAccountType)));
                textViewAbbStudent.setBackground(ContextCompat.getDrawable(textViewAbbStudent.getContext(),
                        CircleProvider.ColorPrimary(studentUserSubAccountType)));
            }

            textViewStudentName.setText(studentName);
            textViewStudentName.setTypeface(mTypefaceHeading);
            textViewStudentName.setTextColor(ContextCompat.getColor(textViewStudentName.getContext(), ColorProvider.ColorPrimary(studentUserSubAccountType)));
        }

        if (divisionHasImage > 0) {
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
            circleImageViewPicDivision.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewDivision.setVisibility(View.GONE);
            circleImageViewPicDivision.setVisibility(View.GONE);

            relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
            textViewAbbDivision.setVisibility(View.VISIBLE);

            textViewAbbDivision.setText(divisionAbb);
            textViewAbbDivision.setTypeface(mTypefaceHeading);
            textViewAbbDivision.setTextColor(ContextCompat.getColor(textViewAbbDivision.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewDivision.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbDivision.setBackground(ContextCompat.getDrawable(textViewAbbDivision.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewDivisionTitle.setText(divisionName);
        textViewDivisionTitle.setTypeface(mTypefaceHeading);
        textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                            ActivityCompat.requestPermissions(CreateDivisionMonitorStudentActivity.this,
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
                case REQUEST_SELECT_STUDENT_FOR_DIVISION_MONITOR: {
                    studentImageLink = data.getStringExtra("select_image_link");
                    studentHasImage = data.getIntExtra("select_has_image", 0);
                    studentId = data.getIntExtra("select_id", 0);
                    studentName = data.getStringExtra("select_title");
                    studentAbb = data.getStringExtra("select_abb");
                    studentUserSubAccountType = data.getStringExtra("select_user_sub_account_type");
                    studentDescription = data.getStringExtra("select_description");
                    studentSelected = true;
                    setSnackbar("Student selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_STUDENT_FOR_DIVISION_MONITOR) {
                studentSelected = false;
                setSnackbar("Failed to select student", "alert");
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

        /*MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_template, menu);*/
        return true;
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
