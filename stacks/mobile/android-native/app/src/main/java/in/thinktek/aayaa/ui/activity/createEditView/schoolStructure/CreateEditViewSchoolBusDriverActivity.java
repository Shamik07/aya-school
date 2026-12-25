package in.thinktek.aayaa.ui.activity.createEditView.schoolStructure;

import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.Context;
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
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditViewSchoolBusDriverActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewSchoolBusDriverActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;

    private boolean busSelected = false,
            staffSelected = false;
    private static final int REQUEST_SELECT_SCHOOL_BUS = 618;
    private static final int REQUEST_SELECT_STAFF = 719;
    private String activityTitle = "", busName = "", busAbb = "", busImageLink = "",
            staffName = "", staffAbb = "", staffImageLink = "";
    private ProgressDialog progressDialog;

    int schoolBusId = 0, busHasImage = 0, staffId = 0, staffHasImage = 0;

    String type = "create";

    private CardView cardViewBus;
    private LinearLayout linearLayoutMainBus;
    private RelativeLayout relativeLayoutImageMainBus, relativeLayoutOuterCircleImageViewBus,
            relativeLayoutInnerTextViewBus;
    private CircleImageView circleImageViewPicBus;
    private Button buttonSelectBus;
    private TextView textViewBusTag;
    private TextView textViewAbbBus;
    private TextView textViewBusTitle;

    private CardView cardViewStaff;
    private LinearLayout linearLayoutMainStaff;
    private RelativeLayout relativeLayoutImageMainStaff, relativeLayoutOuterCircleImageViewStaff,
            relativeLayoutInnerTextViewStaff;
    private CircleImageView circleImageViewPicStaff;
    private Button buttonSelectStaff;
    private TextView textViewStaffTag;
    private TextView textViewAbbStaff;
    private TextView textViewStaffTitle;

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

        setContentView(R.layout.activity_create_edit_view_school_bus_driver);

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

        cardViewBus = findViewById(R.id.card_view_bus);
        textViewBusTag = findViewById(R.id.text_view_bus_tag);
        linearLayoutMainBus = findViewById(R.id.linear_layout_main_bus);
        relativeLayoutImageMainBus = findViewById(R.id.relative_layout_image_main_bus);
        relativeLayoutOuterCircleImageViewBus = findViewById(R.id.relative_layout_outer_circle_image_view_bus);
        circleImageViewPicBus = findViewById(R.id.circle_image_view_pic_bus);
        relativeLayoutInnerTextViewBus = findViewById(R.id.relative_layout_inner_text_view_bus);
        textViewAbbBus = findViewById(R.id.text_view_abb_bus);
        textViewBusTitle = findViewById(R.id.text_view_bus_title);
        buttonSelectBus = findViewById(R.id.button_select_bus);

        cardViewStaff = findViewById(R.id.card_view_staff);
        textViewStaffTag = findViewById(R.id.text_view_staff_tag);
        linearLayoutMainStaff = findViewById(R.id.linear_layout_main_staff);
        relativeLayoutImageMainStaff = findViewById(R.id.relative_layout_image_main_staff);
        relativeLayoutOuterCircleImageViewStaff = findViewById(R.id.relative_layout_outer_circle_image_view_staff);
        circleImageViewPicStaff = findViewById(R.id.circle_image_view_pic_staff);
        relativeLayoutInnerTextViewStaff = findViewById(R.id.relative_layout_inner_text_view_staff);
        textViewAbbStaff = findViewById(R.id.text_view_abb_staff);
        textViewStaffTitle = findViewById(R.id.text_view_staff_title);
        buttonSelectStaff = findViewById(R.id.button_select_staff);

        fabSend = findViewById(R.id.fab_send);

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

        cardViewBus.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectBus.setTypeface(mTypefaceHeading);
        buttonSelectBus.setBackgroundColor(ContextCompat.getColor(buttonSelectBus.getContext(), R.color.ColorButtonSelect));
        buttonSelectBus.setTextColor(ContextCompat.getColor(buttonSelectBus.getContext(), R.color.ColorWhite));
        buttonSelectBus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select school bus");
                intent.putExtra("select", "bus");
                intent.putExtra("type", "");
                intent.putExtra("id", SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_SCHOOL_BUS);
            }
        });

        cardViewStaff.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSelectStaff.setTypeface(mTypefaceHeading);
        buttonSelectStaff.setBackgroundColor(ContextCompat.getColor(buttonSelectStaff.getContext(), R.color.ColorButtonSelect));
        buttonSelectStaff.setTextColor(ContextCompat.getColor(buttonSelectStaff.getContext(), R.color.ColorWhite));
        buttonSelectStaff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(busSelected && schoolBusId != 0){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select staff");
                    intent.putExtra("select", "staff");
                    intent.putExtra("type", "bus");
                    intent.putExtra("id", schoolBusId);
                    startActivityForResult(intent, REQUEST_SELECT_STAFF);
                }else{
                    setSnackbar("Please select a bus first", "alert");
                }
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (schoolBusId == 0) {
                    setSnackbar("Please select a bus", "alert");
                } else if (!busSelected) {
                    setSnackbar("Please select a bus", "alert");
                } else if (staffId == 0) {
                    setSnackbar("Please select a staff", "alert");
                } else if (!staffSelected) {
                    setSnackbar("Please select a staff", "alert");
                } else {
                    boolean isOnline;
                    isOnline = General.isOnline();
                    if (isOnline) {
                        progressDialog = new ProgressDialog(CreateEditViewSchoolBusDriverActivity.this);
                        progressDialog.setMessage("Uploading ....");
                        progressDialog.setTitle("Creating teacher bus staff connection");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();
                        fabSend.setEnabled(false);
                        final Context context = view.getContext();
                        String url = URL_API + SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER " + response);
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
                                                setSnackbar("Bus-Staff has been added to teacher's list of staffs", "info");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to add bus-staff. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to add bus-staff. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to add bus-staff. Please try again", "alert");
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
                                    params.put("school_bus_id", String.valueOf(schoolBusId));
                                    params.put("staff_id", String.valueOf(staffId));

                                    Log.d(TAG, "type " + type);
                                    Log.d(TAG, "school_bus_id " + String.valueOf(schoolBusId));
                                    Log.d(TAG, "staff_id " + String.valueOf(staffId));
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
                            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                        }else{
                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response TEACHER_ADD_REMOVE_SCHOOL_DIV_STAFF_TEACHER " + response);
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
                                                setSnackbar("Bus-Staff has been added to teacher's list of staffs", "info");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to add bus-staff. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to add bus-staff. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to add bus-staff. Please try again", "alert");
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
                                    params.put("school_bus_id", String.valueOf(schoolBusId));
                                    params.put("staff_id", String.valueOf(staffId));

                                    Log.d(TAG, "type " + type);
                                    Log.d(TAG, "school_bus_id " + String.valueOf(schoolBusId));
                                    Log.d(TAG, "staff_id " + String.valueOf(staffId));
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
                            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                        }
                    } else {
                        noInternetError();
                    }
                }

            }
        });

        activityTitle = "Add a school bus driver";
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
        cardViewBus.setVisibility(VISIBLE);
        cardViewStaff.setVisibility(VISIBLE);

        buttonSelectBus.setEnabled(true);
        buttonSelectStaff.setEnabled(true);

        textViewActivityTitle.setText(activityTitle);

        if (busSelected) {
            AnimationHelper.expand(linearLayoutMainBus);
            buttonSelectBus.setText("Change bus");
        } else {
            AnimationHelper.collapse(linearLayoutMainBus);
            buttonSelectBus.setText("Select bus");
        }

        if (staffSelected) {
            AnimationHelper.expand(linearLayoutMainStaff);
            buttonSelectStaff.setText("Change staff");
        } else {
            AnimationHelper.collapse(linearLayoutMainStaff);
            buttonSelectStaff.setText("Select staff");
        }

        textViewBusTag.setText("Bus - ");
        textViewBusTag.setTypeface(mTypefaceHeading);
        textViewBusTag.setTextColor(ContextCompat.getColor(textViewBusTag.getContext(), ColorProvider.ColorPrimaryText()));

        if (busSelected) {
            if (busHasImage > 0) {
                relativeLayoutOuterCircleImageViewBus.setVisibility(View.VISIBLE);
                circleImageViewPicBus.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewBus.setVisibility(View.GONE);
                textViewAbbBus.setVisibility(View.GONE);

                if (busImageLink != null) {
                    if (busImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(busImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicBus);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(busImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicBus);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicBus.getContext()).clear(
                            circleImageViewPicBus.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicBus.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicBus.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicBus.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewBus.setVisibility(View.GONE);
                circleImageViewPicBus.setVisibility(View.GONE);

                relativeLayoutInnerTextViewBus.setVisibility(View.VISIBLE);
                textViewAbbBus.setVisibility(View.VISIBLE);

                textViewAbbBus.setText(busAbb);
                textViewAbbBus.setTypeface(mTypefaceHeading);
                textViewAbbBus.setTextColor(ContextCompat.getColor(textViewAbbBus.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewBus.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewBus.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbBus.setBackground(ContextCompat.getDrawable(textViewAbbBus.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewBusTitle.setText(busName);
            textViewBusTitle.setTypeface(mTypefaceHeading);
            textViewBusTitle.setTextColor(ContextCompat.getColor(textViewBusTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewStaffTag.setText("Staff - ");
        textViewStaffTag.setTypeface(mTypefaceHeading);
        textViewStaffTag.setTextColor(ContextCompat.getColor(textViewStaffTag.getContext(), ColorProvider.ColorPrimaryText()));

        if (staffSelected) {
            if (staffHasImage > 0) {
                relativeLayoutOuterCircleImageViewStaff.setVisibility(View.VISIBLE);
                circleImageViewPicStaff.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewStaff.setVisibility(View.GONE);
                textViewAbbStaff.setVisibility(View.GONE);

                if (staffImageLink != null) {
                    if (staffImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(staffImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStaff);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(staffImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicStaff);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicStaff.getContext()).clear(
                            circleImageViewPicStaff.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicStaff.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicStaff.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicStaff.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewStaff.setVisibility(View.GONE);
                circleImageViewPicStaff.setVisibility(View.GONE);

                relativeLayoutInnerTextViewStaff.setVisibility(View.VISIBLE);
                textViewAbbStaff.setVisibility(View.VISIBLE);

                textViewAbbStaff.setText(staffAbb);
                textViewAbbStaff.setTypeface(mTypefaceHeading);
                textViewAbbStaff.setTextColor(ContextCompat.getColor(textViewAbbStaff.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewStaff.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStaff.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbStaff.setBackground(ContextCompat.getDrawable(textViewAbbStaff.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewStaffTitle.setText(staffName);
            textViewStaffTitle.setTypeface(mTypefaceHeading);
            textViewStaffTitle.setTextColor(ContextCompat.getColor(textViewStaffTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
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
                case REQUEST_SELECT_SCHOOL_BUS: {
                    int currentSchoolDivId = schoolBusId;
                    busImageLink = data.getStringExtra("select_image_link");
                    busHasImage = data.getIntExtra("select_has_image", 0);
                    schoolBusId = data.getIntExtra("select_id", 0);
                    busName = data.getStringExtra("select_title");
                    busAbb = data.getStringExtra("select_abb");
                    busSelected = true;
                    if(currentSchoolDivId == schoolBusId){
                        /*Do nothing*/
                    }else{
                        staffSelected = false;
                    }
                    setSnackbar("Bus selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_STAFF: {
                    staffImageLink = data.getStringExtra("select_image_link");
                    staffHasImage = data.getIntExtra("select_has_image", 0);
                    staffId = data.getIntExtra("select_id", 0);
                    staffName = data.getStringExtra("select_title");
                    staffAbb = data.getStringExtra("select_abb");
                    staffSelected = true;
                    setSnackbar("Staff selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_SCHOOL_BUS) {
                busSelected = false;
                staffSelected = false;
                setSnackbar("Failed to select bus", "alert");
                setViews(this);
            }else if (requestCode == REQUEST_SELECT_STAFF) {
                staffSelected = false;
                setSnackbar("Failed to select staff", "alert");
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
