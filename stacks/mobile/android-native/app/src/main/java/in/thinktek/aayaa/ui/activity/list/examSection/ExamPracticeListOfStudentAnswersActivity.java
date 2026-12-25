package in.thinktek.aayaa.ui.activity.list.examSection;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_ADD_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.LOADING_INDICATOR_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_RECTANGLE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_RECTANGLE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_IS_ONLINE;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.General.isNetworkAvailable;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.app.SearchManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.appindexing.Action;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.appindexing.builders.Actions;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wang.avi.AVLoadingIndicatorView;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import cn.iwgang.countdownview.CountdownView;
import eu.davidea.flexibleadapter.common.SmoothScrollLinearLayoutManager;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.service.examSection.practice.DatabaseExamPracticeListOfStudentAnswerService;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.GpsService;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;

public class ExamPracticeListOfStudentAnswersActivity extends AppCompatActivity implements SearchView.OnQueryTextListener,
        AppFlexibleAdapter.OnUpdateListener{

    public static final String TAG = ExamPracticeListOfStudentAnswersActivity.class.getSimpleName();

    private BroadcastReceiver broadcastReceiver;
    private static final int FIVE_MINUTES = 1000 * 60 * 5; // 1000 * 60 * 5 = 5 mins; activity_plan_people_list

    private Toolbar toolbar;
    private SharedPreferences sharedPreferences;
    private TextView textViewActivityTitle;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private String activityTitle;
    private RelativeLayout relativeLayoutContainerMainContent;
    private SearchView searchView;
    private AVLoadingIndicatorView avLoadingIndicatorView;
    private AppFlexibleAdapter adapter;
    public SwipeRefreshLayout swipeRefreshLayout;
    public RecyclerView recyclerView;
    public ImageView imageViewInstruct;
    public TextView textViewInstruct;
    public DatabaseExamPracticeListOfStudentAnswerService databaseExamPracticeListOfStudentAnswerService;
    private FloatingActionButton fabSend;
    private boolean pendingIntroAnimation;
    int currentTheme = 1;

    private AlertDialog mAlertDialog;
    protected static final int REQUEST_RECTANGLE_STORAGE_READ_ACCESS_PERMISSION = 102;
    private static final int REQUEST_RECTANGLE_SELECT_PICTURE = 3;
    private static final int REQUEST_RECTANGLE_PICTURE_SELECTED = 4;

    private AyaRealtimeNode databaseReference,
            databaseReferenceRectangleProfile;

    private ProgressDialog progressDialog;
    int examPracticeResultId = 0, isLive = 0, isExpired = 0, justView = 0, showStudentAnswers = 0;

    private LinearLayout linearLayoutCountDown;
    private TextView textViewClosesIn;
    private CountdownView countdownViewClosesIn;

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
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        }


        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        setContentView(R.layout.activity_exam_practice_list_of_students_answers);

        activityTitle = getIntent().getStringExtra("activity_title");
        examPracticeResultId = getIntent().getIntExtra("exam_practice_result_id", 0);
        justView = getIntent().getIntExtra("just_view", 0);
        showStudentAnswers = getIntent().getIntExtra("show_student_answers", 0);
        isExpired = getIntent().getIntExtra("is_expired", 0);
        isLive = getIntent().getIntExtra("is_live", 0);

        databaseExamPracticeListOfStudentAnswerService = new DatabaseExamPracticeListOfStudentAnswerService();


        Log.d(TAG, "activity_title - " + activityTitle);

        databaseReference = FirebaseRealtimeAdapter.getReference().child("practice_exams")
                .child("exam_practice_result_id_" + String.valueOf(examPracticeResultId));
        databaseReferenceRectangleProfile = databaseReference.child("student");


        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        coordinatorLayout = findViewById(R.id.root_layout);
        linearLayoutCountDown = findViewById(R.id.linear_layout_count_down);
        textViewClosesIn = findViewById(R.id.text_view_closes_in);
        countdownViewClosesIn = findViewById(R.id.count_down_view_closes_in);

        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorBackground()));

        relativeLayoutContainerMainContent = findViewById(R.id.relative_layout_container);

        appBarLayout = findViewById(R.id.app_bar_layout);

        avLoadingIndicatorView = findViewById(R.id.avi_loading);
        recyclerView = findViewById(R.id.recycler_view);
        adapter = new AppFlexibleAdapter(databaseExamPracticeListOfStudentAnswerService.getDatabaseList(), this);

        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        swipeRefreshLayout.setEnabled(true);
        textViewInstruct = findViewById(R.id.text_view_instruct);
        imageViewInstruct = findViewById(R.id.image_view_instruct);
        textViewInstruct.setVisibility(View.VISIBLE);
        imageViewInstruct.setVisibility(View.GONE);

        avLoadingIndicatorView.setIndicator(LOADING_INDICATOR_TYPE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);
        avLoadingIndicatorView.show();
        avLoadingIndicatorView.setIndicatorColor(ContextCompat.getColor(avLoadingIndicatorView.getContext(),
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

        swipeRefreshLayout.setDistanceToTriggerSync(390);
        swipeRefreshLayout.setEnabled(true);
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(
                ColorProvider.ColorSwipeRefreshBackground());
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_purple, android.R.color.holo_blue_light,
                android.R.color.holo_green_light, android.R.color.holo_orange_light);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                initializeRecyclerView(swipeRefreshLayout, true,
                        avLoadingIndicatorView);
            }
        });

        fabSend = findViewById(R.id.fab_button_1);
        fabSend.show();
        fabSend.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));

        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
            fabSend.setImageResource(R.drawable.ic_add_white_24dp);
            fabSend.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pickRectangleImageFromGallery();
                }
            });
        } else {
            fabSend.setImageResource(R.drawable.ic_arrow_back_white_24dp);
            fabSend.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }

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

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        boolean gpsRecord = sharedPreferences.getBoolean("gps_record", false);
        if (gpsRecord) {
            if (!runtime_permissions()) {
                Intent i = new Intent(getApplicationContext(), GpsService.class);
                startService(i);
                Log.d(TAG, "!runtime_permissions");
                scheduleNotify();
            }
        } else {
            Intent i = new Intent(getApplicationContext(), GpsService.class);
            stopService(i);
        }
        USER_IS_ONLINE = 1;
        General.setResetUserOnline(this, "exam_practice_list_of_students_answers_activity");

        adapter.expandItemsAtStartUp()
                .setNotifyMoveOfFilteredItems(true)
                .setNotifyChangeOfUnfilteredItems(true);

        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(false);
        recyclerView.setLayoutManager(createNewLinearLayoutManager());
        adapter.setLongPressDragEnabled(false);

        initializeRecyclerView(swipeRefreshLayout, false,
                avLoadingIndicatorView);
    }

    protected void requestPermission(final String permission, String rationale, final int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            showAlertDialog(getString(R.string.permission_title_rationale), rationale,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(ExamPracticeListOfStudentAnswersActivity.this,
                                    new String[]{permission}, requestCode);
                        }
                    }, getString(R.string.label_ok), null, getString(R.string.label_cancel));
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
        }
    }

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

    private void pickRectangleImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_RECTANGLE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)),
                    REQUEST_RECTANGLE_SELECT_PICTURE);
        }
    }

    protected LinearLayoutManager createNewLinearLayoutManager() {
        return new SmoothScrollLinearLayoutManager(this);
    }

    @SuppressWarnings({"ConstantConditions", "NullableProblems"})
    private void initializeRecyclerView(SwipeRefreshLayout swipeRefreshLayout,
                                        Boolean updateDatabase,
                                        AVLoadingIndicatorView avLoadingIndicatorView) {
        if (isNetworkAvailable(this)) {
            if (isOnline()) {
                databaseExamPracticeListOfStudentAnswerService.createExamPracticeListOfStudentAnswerDatabase(swipeRefreshLayout,
                        updateDatabase, this, adapter, coordinatorLayout,
                        textViewInstruct, imageViewInstruct, true, avLoadingIndicatorView,
                        textViewClosesIn,countdownViewClosesIn,examPracticeResultId,
                        linearLayoutCountDown,fabSend,showStudentAnswers);
            } else {
                databaseExamPracticeListOfStudentAnswerService.createExamPracticeListOfStudentAnswerDatabase(swipeRefreshLayout,
                        updateDatabase, this, adapter, coordinatorLayout, textViewInstruct,
                        imageViewInstruct, false, avLoadingIndicatorView,
                        textViewClosesIn,countdownViewClosesIn,examPracticeResultId,
                        linearLayoutCountDown,fabSend,showStudentAnswers);
                noInternetError();
            }
        } else {
            databaseExamPracticeListOfStudentAnswerService.createExamPracticeListOfStudentAnswerDatabase(swipeRefreshLayout,
                    updateDatabase, this, adapter, coordinatorLayout, textViewInstruct,
                    imageViewInstruct, false, avLoadingIndicatorView,
                    textViewClosesIn,countdownViewClosesIn,examPracticeResultId,
                    linearLayoutCountDown,fabSend,showStudentAnswers);
            noInternetError();
        }
    }

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
        }
    }

    private boolean runtime_permissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            Log.d(TAG, "runtime_permissions TRUE A");
            return true;
        }
        Log.d(TAG, "runtime_permissions FALSE ExamPracticeListOfStudentAnswersActivity");
        return false;
    }

    private void initializeToolbar(int settingTheme) {
        Log.d(TAG, "initializeToolbar as actionBar");
        if (settingTheme == 0) {
            toolbar = findViewById(R.id.toolbar_black);
            Toolbar toolbarWhite = findViewById(R.id.toolbar_white);
            toolbar.setVisibility(View.VISIBLE);
            toolbarWhite.setVisibility(View.GONE);
            textViewActivityTitle = findViewById(R.id.text_view_app_title_black);
        } else {
            toolbar = findViewById(R.id.toolbar_white);
            Toolbar toolbarBlack = findViewById(R.id.toolbar_black);
            toolbar.setVisibility(View.VISIBLE);
            toolbarBlack.setVisibility(View.GONE);
            textViewActivityTitle = findViewById(R.id.text_view_app_title_white);
        }

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");

        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            if (requestCode == REQUEST_RECTANGLE_SELECT_PICTURE) {
                final Uri selectedUri = data.getData();
                if (selectedUri != null) {
                    startRectangleCropActivity(data.getData());
                }
            } else if (requestCode == UCrop.REQUEST_CROP) {
                handleRectangleCropResult(data);
            } else if (requestCode == REQUEST_RECTANGLE_PICTURE_SELECTED) {
                Log.d(TAG, "In Activity Result Okay REQUEST_RECTANGLE_PICTURE_SELECTED");
                String answerImage = data.getStringExtra("file_path");
                uploadImage(this,answerImage);
            }
        }

        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }

    }

    private void uploadImage(Context context,
                             final String answerImage) {
        String url = URL_API + EXAMS_ADD_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Uploading ....");
        progressDialog.setTitle("Upload answer image");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response EXAMS_ADD_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM " + response);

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
                                setSnackbar("Answer image uploaded !","info");
                                progressDialog.dismiss();
                                finish();
                            }else{
                                setSnackbar(errorMessage,"alert");
                                progressDialog.dismiss();
                            }
                        }
                    }else{
                        setSnackbar("Unable to upload answer image. Please try again","alert");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to upload answer image. Please try again","alert");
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

                    params.put("exam_practice_result_id",
                            String.valueOf(examPracticeResultId));
                    params.put("student_answer_image_link", answerImage);

                    Log.d(TAG, "exam_practice_result_id "
                            + String.valueOf(examPracticeResultId));
                    Log.d(TAG, "student_answer_image_link " + answerImage);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "
                            + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                    Log.d(TAG, "Response EXAMS_ADD_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM " + response);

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
                                setSnackbar("Answer image uploaded !","info");
                                progressDialog.dismiss();
                                finish();
                            }else{
                                setSnackbar(errorMessage,"alert");
                                progressDialog.dismiss();
                            }
                        }
                    }else{
                        setSnackbar("Unable to upload answer image. Please try again","alert");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to upload answer image. Please try again","alert");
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

                    params.put("exam_practice_result_id",
                            String.valueOf(examPracticeResultId));
                    params.put("student_answer_image_link", answerImage);

                    Log.d(TAG, "exam_practice_result_id "
                            + String.valueOf(examPracticeResultId));
                    Log.d(TAG, "student_answer_image_link " + answerImage);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "
                            + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void startRectangleCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_RECTANGLE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(9, 16);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_RECTANGLE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this,
                ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.ColorText));
        uCrop.withOptions(options);
        uCrop.start(ExamPracticeListOfStudentAnswersActivity.this);
    }

    private void handleRectangleCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String time = String.valueOf(Calendar.getInstance().getTimeInMillis());
            String fileName = "exam_practice_result_id" + "_" + String.valueOf(examPracticeResultId)
                    + "_student_" + databaseReferenceRectangleProfile.push().getKey() + "_" + time + ".jpg";
            Intent intent = new Intent(ExamPracticeListOfStudentAnswersActivity.this,
                    ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "ExamPracticeListOfStudentAnswersActivity");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_RECTANGLE_PICTURE_SELECTED);
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
            //Toast.makeText(SampleActivity.this, cropError.getMessage(), Toast.LENGTH_LONG).show();
        } else {
            //Toast.makeText(SampleActivity.this, R.string.toast_unexpected_error, Toast.LENGTH_SHORT).show();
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
        relativeLayoutContainerMainContent.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(500);
    }

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        Log.v(TAG, "onCreateOptionsMenu called!");
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_just_search_white, menu);

        //Associate searchable configuration with the SearchView
        SearchManager searchManager = (SearchManager) this.getSystemService(Context.SEARCH_SERVICE);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
        searchView.setInputType(InputType.TYPE_TEXT_VARIATION_FILTER);
        searchView.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_FULLSCREEN);
        searchView.setQueryHint(getString(R.string.action_search));
        if (searchManager != null) {
            searchView.setSearchableInfo(searchManager.getSearchableInfo(this.getComponentName()));
        }
        searchView.setOnQueryTextListener(this);

        if (currentTheme == 0) {
            searchItem.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_search_grey_800_24dp));
        } else {
            searchItem.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_search_white_24dp));
        }

        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHintTextColor(ContextCompat.getColor(searchEditText.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        searchEditText.setTypeface(mTypefaceHeading);
        searchEditText.setTextColor(ContextCompat.getColor(searchEditText.getContext(), ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        searchEditText.setHint("Search ..");
        return true;
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        if (!searchView.isIconified()) {
            searchView.setIconified(true);
        } else {
            finish(); /// Finish Activity
        }
        super.onBackPressed();
    }

    /**
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: {
                // add on result events
                finish(); /// Finish Activity
            }
            return true;

            default:
                return super.onOptionsItemSelected(item);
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

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        if (searchView != null) {
            if (adapter != null) {
                if (!adapter.hasFilter()) {
                    Log.d(TAG, "onPrepareOptionsMenu Clearing SearchView!");
                    searchView.setIconified(true);
                } else {
                    menu.findItem(R.id.action_search).expandActionView();
                    searchView.setQuery(adapter.getFilter(String.class), false);
                    searchView.clearFocus();//Optionally the keyboard can be closed
                }
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }

    /**
     * ATTENTION: This was auto-generated to implement the App Indexing API.
     * See https://g.co/AppIndexing/AndroidStudio for more information.
     */
    public Action getIndexApiAction() {
        return Actions.newView("ClientShamik", "http://[ENTER-YOUR-URL-HERE]");
    }

    @Override
    public void onStart() {
        super.onStart();

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        FirebaseServiceAdapter.startUserAction(this, getIndexApiAction());
    }

    @Override
    public void onStop() {

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        FirebaseServiceAdapter.endUserAction(this, getIndexApiAction());
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        Log.v(TAG, "onQueryTextSubmit called!");
        return onQueryTextChange(query);
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        if (adapter.hasNewFilter(newText)) {
            Log.d(TAG, "onQueryTextChange newText: " + newText);
            adapter.setFilter(newText);
            adapter.filterItems(0L);
            adapter.notifyDataSetChanged();
            setSnackbar(String.valueOf(adapter.getItemCount())
                    + " search results found", "info");
        }
        swipeRefreshLayout.setEnabled(!adapter.hasFilter());
        return false;
    }

    @Override
    public void onUpdateEmptyView(int size) {

    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        if (broadcastReceiver == null) {
            broadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {

                    // textView.append("\n" +intent.getExtras().get("coordinates"));
                    Log.d(TAG, "onResume broadcastReceiver NOT NULL");
                }
            };
        }
        in.thinktek.aayaa.tools.ReceiverCompat.registerNotExported(this, broadcastReceiver, new IntentFilter("location_update"));

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "onResume settingTheme " + String.valueOf(settingTheme));
        if (currentTheme != settingTheme) {
            Intent intent = getIntent();
            finish();
            startActivity(intent);
        }

        initializeRecyclerView(swipeRefreshLayout, true,
                avLoadingIndicatorView);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
            Log.d(TAG, "onDestroy broadcastReceiver NOT NULL");
        }
        USER_IS_ONLINE = 0;
        General.setResetUserOnline(this, "exam_practice_list_of_students_answers_activity");
        Log.d(TAG, "setResetUserOnline");
    }

    private void scheduleNotify() {
        Log.d(TAG, "in scheduleNotify");
        Intent notificationIntent = new Intent(this, GpsService.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, 0, FIVE_MINUTES, pendingIntent);
        }
    }
}
