package in.thinktek.aayaa.ui.activity.createEditView;

import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_ADD_SUBORDINATE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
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

public class CreateEmployeeSubordinateActivity extends AppCompatActivity {
    private static final String TAG = CreateEmployeeSubordinateActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewSubEmployeeTag, textViewAbbSubEmployee, textViewSubEmployeeName;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewSubEmployee;
    private LinearLayout linearLayoutMain, linearLayoutMainSubEmployee;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;

    private String errorMessage = "";
    private AlertDialog mAlertDialog;
    private boolean subEmployeeSelected = false;
    private static final int REQUEST_SELECT_SUBORDINATE_OF_EMPLOYEE = 4571;
    private String activityTitle, subEmployeeImageLink = "", subEmployeeUserName = "",
            subEmployeeAbb = "",subEmployeeUserSubAccountType = "";
    private ProgressDialog progressDialog;
    private Button buttonSelectSubject;
    int subEmployeeId = 0, subEmployeeHasImage = 0;

    private RelativeLayout relativeLayoutImageMainSubEmployee, relativeLayoutOuterCircleImageViewSubEmployee,
            relativeLayoutInnerTextViewSubEmployee;
    private CircleImageView circleImageViewPicSubEmployee;

    CardView cardViewEmployee;
    LinearLayout linearLayoutMainHasEmployee;
    TextView textViewEmployeeTag;
    LinearLayout linearLayoutMainEmployee;
    RelativeLayout relativeLayoutImageMainEmployee;
    RelativeLayout relativeLayoutOuterCircleImageViewEmployee;
    CircleImageView circleImageViewPicEmployee;
    RelativeLayout relativeLayoutInnerTextViewEmployee;
    TextView textViewAbbEmployee;
    TextView textViewEmployeeTitle;

    int employeeUserAccountId = 0, employeeHasImage = 0;
    String employeeName, employeeAbb, employeeImageLink, employeeUserAccountType;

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

        setContentView(R.layout.activity_create_teacher_class);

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

        cardViewSubEmployee = findViewById(R.id.card_view_class);
        textViewSubEmployeeTag = findViewById(R.id.text_view_class_tag);
        linearLayoutMainSubEmployee = findViewById(R.id.linear_layout_main_class);
        relativeLayoutImageMainSubEmployee = findViewById(R.id.relative_layout_image_main_class);
        relativeLayoutOuterCircleImageViewSubEmployee = findViewById(R.id.relative_layout_outer_circle_image_view_class);
        circleImageViewPicSubEmployee = findViewById(R.id.circle_image_view_pic_class);
        relativeLayoutInnerTextViewSubEmployee = findViewById(R.id.relative_layout_inner_text_view_class);
        textViewAbbSubEmployee = findViewById(R.id.text_view_abb_class);
        textViewSubEmployeeName = findViewById(R.id.text_view_class_title);
        buttonSelectSubject = findViewById(R.id.button_select_class);

        cardViewEmployee = findViewById(R.id.card_view_teacher);
        linearLayoutMainHasEmployee = findViewById(R.id.linear_layout_has_teacher);
        textViewEmployeeTag = findViewById(R.id.text_view_teacher_tag);
        linearLayoutMainEmployee = findViewById(R.id.linear_layout_main_teacher);
        relativeLayoutImageMainEmployee = findViewById(R.id.relative_layout_image_main_teacher);
        relativeLayoutOuterCircleImageViewEmployee = findViewById(R.id.relative_layout_outer_circle_image_view_teacher);
        circleImageViewPicEmployee = findViewById(R.id.circle_image_view_pic_teacher);
        relativeLayoutInnerTextViewEmployee = findViewById(R.id.relative_layout_inner_text_view_teacher);
        textViewAbbEmployee = findViewById(R.id.text_view_abb_teacher);
        textViewEmployeeTitle = findViewById(R.id.text_view_teacher_title);

        fabSend = findViewById(R.id.fab_send);

        /*Manage intents here*/
        activityTitle = getIntent().getStringExtra("activity_title");
        employeeName = getIntent().getStringExtra("employee_name");
        employeeAbb = getIntent().getStringExtra("employee_abb");
        employeeHasImage = getIntent().getIntExtra("employee_has_image", 0);
        employeeImageLink = getIntent().getStringExtra("employee_image_link");
        employeeUserAccountId = getIntent().getIntExtra("employee_user_account_id", 0);
        employeeUserAccountType = getIntent().getStringExtra("employee_user_account_type");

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

        cardViewSubEmployee.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select new subordinates of employee");
                intent.putExtra("select", "new_subordinates_of_employee");
                intent.putExtra("type", employeeUserAccountType);
                intent.putExtra("id", employeeUserAccountId);
                startActivityForResult(intent, REQUEST_SELECT_SUBORDINATE_OF_EMPLOYEE);
            }
        });

        cardViewEmployee.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewEmployeeTag.setText("Employee - ");
        textViewEmployeeTag.setTypeface(mTypefaceHeading);
        textViewEmployeeTag.setTextColor(ContextCompat.getColor(textViewEmployeeTag.getContext(), ColorProvider.ColorPrimaryText()));
        textViewEmployeeTitle.setTypeface(mTypefaceHeading);
        textViewEmployeeTitle.setTextColor(ContextCompat.getColor(textViewEmployeeTitle.getContext(), ColorProvider.ColorPrimary("Employee")));

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (subEmployeeId == 0) {
                    setSnackbar("Please select a subordinate employee", "alert");
                } else if (!subEmployeeSelected) {
                    setSnackbar("Please select a subordinate employee", "alert");
                } else if (employeeUserAccountId == 0) {
                    finish();
                } else {
                    boolean isOnline;
                    isOnline = General.isOnline();
                    if (isOnline) {
                        progressDialog = new ProgressDialog(CreateEmployeeSubordinateActivity.this);
                        progressDialog.setMessage("Uploading ....");
                        progressDialog.setTitle("Creating employee-subordinate connection");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        final Context context = view.getContext();
                        String url = URL_API + ASSIGN_ADD_SUBORDINATE;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response ASSIGN_ADD_SUBORDINATE " + response);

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
                                            setSnackbar("Subordinate has been assigned to the employee", "info");
                                            progressDialog.dismiss();
                                            finish();
                                        }
                                    } else {
                                        setSnackbar("Unable to add subordinate. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    setSnackbar("Unable to add subordinate. Please try again", "alert");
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

                                    params.put("employee_user_account_id", String.valueOf(employeeUserAccountId));
                                    params.put("employee_user_account_type", employeeUserAccountType);
                                    params.put("sub_employee_id", String.valueOf(subEmployeeId));
                                    params.put("sub_employee_user_sub_account_type", subEmployeeUserSubAccountType);

                                    Log.d(TAG, "employee_user_account_id " + String.valueOf(employeeUserAccountId));
                                    Log.d(TAG, "employee_user_account_type " + employeeUserAccountType);
                                    Log.d(TAG, "sub_employee_id " + String.valueOf(subEmployeeId));
                                    Log.d(TAG, "sub_employee_user_sub_account_type " + subEmployeeUserSubAccountType);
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
                                    Log.d(TAG, "Response ASSIGN_ADD_SUBORDINATE " + response);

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
                                            setSnackbar("Subordinate has been assigned to the employee", "info");
                                            progressDialog.dismiss();
                                            finish();
                                        }
                                    } else {
                                        setSnackbar("Unable to add subordinate. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    setSnackbar("Unable to add subordinate. Please try again", "alert");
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

                                    params.put("employee_user_account_id", String.valueOf(employeeUserAccountId));
                                    params.put("employee_user_account_type", employeeUserAccountType);
                                    params.put("sub_employee_id", String.valueOf(subEmployeeId));
                                    params.put("sub_employee_user_sub_account_type", subEmployeeUserSubAccountType);

                                    Log.d(TAG, "employee_user_account_id " + String.valueOf(employeeUserAccountId));
                                    Log.d(TAG, "employee_user_account_type " + employeeUserAccountType);
                                    Log.d(TAG, "sub_employee_id " + String.valueOf(subEmployeeId));
                                    Log.d(TAG, "sub_employee_user_sub_account_type " + subEmployeeUserSubAccountType);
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

        setViews();
    }

    public void setViews() {
        cardViewSubEmployee.setVisibility(VISIBLE);
        cardViewEmployee.setVisibility(VISIBLE);

        AnimationHelper.expand(buttonSelectSubject);
        buttonSelectSubject.setEnabled(true);

        textViewActivityTitle.setText(activityTitle);

        if (subEmployeeSelected) {
            AnimationHelper.expand(linearLayoutMainSubEmployee);
            buttonSelectSubject.setText("Change subordinate");
        } else {
            AnimationHelper.collapse(linearLayoutMainSubEmployee);
            buttonSelectSubject.setText("Select subordinate");
        }

        AnimationHelper.expand(linearLayoutMainHasEmployee);

        /*Circle Image Code*/
        textViewSubEmployeeTag.setText("Subordinate - ");
        textViewSubEmployeeTag.setTypeface(mTypefaceHeading);
        textViewSubEmployeeTag.setTextColor(ContextCompat.getColor(textViewSubEmployeeTag.getContext(), ColorProvider.ColorPrimaryText()));

        if (subEmployeeSelected) {
            if (subEmployeeHasImage > 0) {
                relativeLayoutOuterCircleImageViewSubEmployee.setVisibility(View.VISIBLE);
                circleImageViewPicSubEmployee.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewSubEmployee.setVisibility(View.GONE);
                textViewAbbSubEmployee.setVisibility(View.GONE);

                if (subEmployeeImageLink != null) {
                    if (subEmployeeImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(subEmployeeImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSubEmployee);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(subEmployeeImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicSubEmployee);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicSubEmployee.getContext()).clear(
                            circleImageViewPicSubEmployee.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicSubEmployee.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicSubEmployee.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(subEmployeeUserSubAccountType)));
                circleImageViewPicSubEmployee.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewSubEmployee.setVisibility(View.GONE);
                circleImageViewPicSubEmployee.setVisibility(View.GONE);

                relativeLayoutInnerTextViewSubEmployee.setVisibility(View.VISIBLE);
                textViewAbbSubEmployee.setVisibility(View.VISIBLE);

                textViewAbbSubEmployee.setText(subEmployeeAbb);
                textViewAbbSubEmployee.setTypeface(mTypefaceHeading);
                textViewAbbSubEmployee.setTextColor(ContextCompat.getColor(textViewAbbSubEmployee.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewSubEmployee.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSubEmployee.getContext(),
                        CircleProvider.ColorDark(subEmployeeUserSubAccountType)));
                textViewAbbSubEmployee.setBackground(ContextCompat.getDrawable(textViewAbbSubEmployee.getContext(),
                        CircleProvider.ColorPrimary(subEmployeeUserSubAccountType)));
            }

            textViewSubEmployeeName.setText(subEmployeeUserName);
            textViewSubEmployeeName.setTypeface(mTypefaceHeading);
            textViewSubEmployeeName.setTextColor(ContextCompat.getColor(textViewSubEmployeeName.getContext(),
                    ColorProvider.ColorPrimary(subEmployeeUserSubAccountType)));
        }

        if (employeeHasImage > 0) {
            relativeLayoutOuterCircleImageViewEmployee.setVisibility(View.VISIBLE);
            circleImageViewPicEmployee.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewEmployee.setVisibility(View.GONE);
            textViewAbbEmployee.setVisibility(View.GONE);

            if (employeeImageLink != null) {
                if (employeeImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(employeeImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicEmployee);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(employeeImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicEmployee);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicEmployee.getContext()).clear(
                        circleImageViewPicEmployee.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicEmployee.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicEmployee.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(employeeUserAccountType)));
            circleImageViewPicEmployee.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewEmployee.setVisibility(View.GONE);
            circleImageViewPicEmployee.setVisibility(View.GONE);

            relativeLayoutInnerTextViewEmployee.setVisibility(View.VISIBLE);
            textViewAbbEmployee.setVisibility(View.VISIBLE);

            textViewAbbEmployee.setText(employeeAbb);
            textViewAbbEmployee.setTypeface(mTypefaceHeading);
            textViewAbbEmployee.setTextColor(ContextCompat.getColor(textViewAbbEmployee.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewEmployee.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewEmployee.getContext(),
                    CircleProvider.ColorDark(employeeUserAccountType)));
            textViewAbbEmployee.setBackground(ContextCompat.getDrawable(textViewAbbEmployee.getContext(),
                    CircleProvider.ColorPrimary(employeeUserAccountType)));
        }

        textViewEmployeeTitle.setText(employeeName);
        textViewEmployeeTitle.setTypeface(mTypefaceHeading);
        textViewEmployeeTitle.setTextColor(ContextCompat.getColor(textViewEmployeeTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                            ActivityCompat.requestPermissions(CreateEmployeeSubordinateActivity.this,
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
                case REQUEST_SELECT_SUBORDINATE_OF_EMPLOYEE: {
                    subEmployeeImageLink = data.getStringExtra("select_image_link");
                    subEmployeeHasImage = data.getIntExtra("select_has_image", 0);
                    subEmployeeId = data.getIntExtra("select_id", 0);
                    subEmployeeUserName = data.getStringExtra("select_title");
                    subEmployeeAbb = data.getStringExtra("select_abb");
                    subEmployeeUserSubAccountType = data.getStringExtra("select_user_sub_account_type");
                    subEmployeeSelected = true;
                    setSnackbar("Subordinate selected", "info");
                    setViews();
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_SUBORDINATE_OF_EMPLOYEE) {
                subEmployeeSelected = false;
                setSnackbar("Failed to select subordinate", "alert");
                setViews();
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
