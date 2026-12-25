package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.REVIEW_FAV_REVIEW;
import static in.thinktek.aayaa.tools.AppConstants.REVIEW_GET_REVIEW;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.FlipReviewAdapter;
import in.thinktek.aayaa.model.lists.library.review.ReviewListModel;
import in.thinktek.aayaa.model.lists.library.review.ReviewListObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.tools.flip.FlipView;
import in.thinktek.aayaa.tools.flip.FlipView.OnFlipListener;
import in.thinktek.aayaa.tools.flip.FlipView.OnOverFlipListener;
import in.thinktek.aayaa.tools.flip.OverFlipMode;

public class ReviewActivity extends AppCompatActivity implements OnFlipListener, OnOverFlipListener {

    public static final String TAG = ReviewActivity.class.getSimpleName();

    private FlipView flipView;
    FloatingActionButton fabStart,fabEnd, fabFav;
    TextView textViewPageCount;
    int selectId, showFavorites;
    String activityTitle, type;

    private ProgressDialog progressDialog;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Toolbar toolbar;
    SharedPreferences sharedPreferences;
    int currentTheme = 0;
    TextView textViewActivityTitle;
    CardView cardViewFlip;
    int currentPosition = 0, listCount = 0;
    List<ReviewListModel> listOfReviewListModel;
    ReviewListModel reviewListModel;
    FlipReviewAdapter flipReviewAdapter;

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
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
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
        super.onCreate(savedInstanceState);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        setContentView(R.layout.activity_review);

        selectId = getIntent().getIntExtra("select_id",0);
        type = getIntent().getStringExtra("type");
        showFavorites = getIntent().getIntExtra("show_favorites",0);
        activityTitle = getIntent().getStringExtra("activity_title");

        Log.d(TAG, "select_id "+ selectId);

        //Adding toolbar to the activity
        initializeToolbar(settingTheme);

        coordinatorLayout = findViewById(R.id.root_layout);
        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorBackground()));

        appBarLayout = findViewById(R.id.app_bar_layout);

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
        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorBackground()));

        cardViewFlip = findViewById(R.id.card_view_flip);
        cardViewFlip.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        cardViewFlip.setRadius(cardViewFlip.getContext().getResources().getDimension(R.dimen.card_elevation));
        cardViewFlip.setCardElevation(cardViewFlip.getContext().getResources().getDimension(R.dimen.card_radius));
        cardViewFlip.setUseCompatPadding(false);
        
        fabStart = findViewById(R.id.fab_start);
        fabEnd =  findViewById(R.id.fab_end);
        
        fabFav = findViewById(R.id.fab_fav);

        textViewPageCount = findViewById(R.id.text_view_news_page_count);

        textViewPageCount.setTypeface(mTypefaceHeading);
        textViewPageCount.setTextColor(ContextCompat.getColor(textViewPageCount.getContext()
                ,R.color.ColorWhite));

        fabStart.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabEnd.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        fabStart.hide();
        fabStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "onClick fabStart C ");
                Log.d(TAG, "onClick currentPosition "+String.valueOf(currentPosition));
                if(currentPosition != 0){
                    if(currentPosition > 0){
                        if(listOfReviewListModel != null){
                            currentPosition--;
                            reviewListModel = listOfReviewListModel.get(currentPosition);
                            flipReviewAdapter = new FlipReviewAdapter(view.getContext(),
                                    listOfReviewListModel, currentPosition);
                            setFlipAdapter();
                            Log.d(TAG, "onClick fabStart "+String.valueOf(currentPosition));
                            Log.d(TAG, "onClick fabStart "+String.valueOf(listCount));
                            if(currentPosition != listCount){
                                fabEnd.show();
                            }
                        }
                    }
                    fabStart.show();
                }else{
                    fabStart.hide();
                }
            }
        });

        fabEnd.show();
        fabEnd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "onClick fabEnd C ");
                Log.d(TAG, "onClick currentPosition "+String.valueOf(currentPosition));
                Log.d(TAG, "onClick listCount "+String.valueOf(listCount));
                if(currentPosition < listCount){
                    if(listOfReviewListModel != null){
                        currentPosition++;
                        if(currentPosition != listCount){
                            fabEnd.setVisibility(View.VISIBLE);
                            reviewListModel = listOfReviewListModel.get(currentPosition);
                            flipReviewAdapter = new FlipReviewAdapter(view.getContext(),
                                    listOfReviewListModel, currentPosition);
                            setFlipAdapter();
                            Log.d(TAG, "onClick fabEnd "+String.valueOf(currentPosition));
                            Log.d(TAG, "onClick fabEnd "+String.valueOf(listCount));
                        }else{
                            fabEnd.setVisibility(View.GONE);
                        }
                    }else{
                        Log.d(TAG, "listOfReviewListModel is null ");
                    }

                    if(currentPosition > 0){
                        fabStart.setVisibility(View.VISIBLE);
                    }
                }
            }
        });
        
        fabFav.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabFav.setImageResource(R.drawable.ic_fav_border_white_24dp);
        fabFav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(listOfReviewListModel != null){
                    reviewListModel = listOfReviewListModel.get(currentPosition);
                    int reviewId = reviewListModel.getReviewId();
                    int hasFav = reviewListModel.getIsFav();
                    favCode(view.getContext(),reviewId,hasFav);
                }
            }
        });

        textViewPageCount.setText(String.valueOf(1));
        textViewPageCount.setTypeface(mTypefaceHeading);
        textViewPageCount.setTextColor(ContextCompat.getColor(textViewPageCount.getContext()
                ,R.color.ColorWhite));

        performInitialCall(this);
    }

    private void favCode(Context context,
                         final int reviewId,
                         final int hasFav) {
        String url = URL_API + REVIEW_FAV_REVIEW;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(General.isOnline()){
            if(IS_COMPRESSED > 0){
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error,result;
                        String errorMessage;
                        ResponseObjectModel responseObjectModel;
                        if (response != null && !response.isEmpty()) {
                            responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();

                            if(error){
                                setSnackbar(errorMessage, "alert");
                            }else{
                                result = responseObjectModel.getResponse();
                                if(result){
                                    if(hasFav > 0){
                                        fabFav.setImageDrawable(ContextCompat.getDrawable(fabFav.getContext(),
                                                R.drawable.ic_fav_border_white_24dp));
                                        reviewListModel.setIsFav(0);
                                    } else {
                                        fabFav.setImageDrawable(ContextCompat.getDrawable(fabFav.getContext(),
                                                R.drawable.ic_fav_white_24dp));
                                        setSnackbar("Favored !", "confirm");
                                        reviewListModel.setIsFav(1);
                                    }
                                }else{
                                    setSnackbar(errorMessage, "alert");
                                }
                            }
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if(hasFav > 0){
                            setSnackbar("Error while trying to unlike article. Please try again !", "alert");
                        }else{
                            setSnackbar("Error while trying to like article. Please try again !", "alert");
                        }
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

                        params.put("review_id", String.valueOf(reviewId));
                        Log.d(TAG, "review_id "+String.valueOf(reviewId));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                            /* Restart app maybe */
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
                        boolean error,result;
                        String errorMessage;
                        ResponseObjectModel responseObjectModel;
                        if (response != null && !response.isEmpty()) {
                            responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();

                            if(error){
                                setSnackbar(errorMessage, "alert");
                            }else{
                                result = responseObjectModel.getResponse();
                                if(result){
                                    if(hasFav > 0){
                                        fabFav.setImageDrawable(ContextCompat.getDrawable(fabFav.getContext(),
                                                R.drawable.ic_fav_border_white_24dp));
                                        reviewListModel.setIsFav(0);
                                    } else {
                                        fabFav.setImageDrawable(ContextCompat.getDrawable(fabFav.getContext(),
                                                R.drawable.ic_fav_white_24dp));
                                        setSnackbar("Favored !", "confirm");
                                        reviewListModel.setIsFav(1);
                                    }
                                }else{
                                    setSnackbar(errorMessage, "alert");
                                }
                            }
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if(hasFav > 0){
                            setSnackbar("Error while trying to unlike article. Please try again !", "alert");
                        }else{
                            setSnackbar("Error while trying to like article. Please try again !", "alert");
                        }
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

                        params.put("review_id", String.valueOf(reviewId));
                        Log.d(TAG, "review_id "+String.valueOf(reviewId));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                            /* Restart app maybe */
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        }else{
            if(hasFav > 0){
                setSnackbar("Error while trying to unlike article. No internet connection found!", "alert");
            }else{
                setSnackbar("Error while trying to like article.No internet connection found!", "alert");
            }
        }
    }

    private void performInitialCall(final Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Downloading ....");
        progressDialog.setTitle("Fetching reviews");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        String url = URL_API + REVIEW_GET_REVIEW;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response REVIEW_GET_REVIEW " + response);
                    performOnResponseMethod(response);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to get reviews. Please try again", "info");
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

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("show_favorites", String.valueOf(showFavorites));
                    Log.d(TAG, "show_favorites " + String.valueOf(showFavorites));
                    params.put("type", type);
                    Log.d(TAG, "type " + type);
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
                    Log.d(TAG, "Response REVIEW_GET_REVIEW " + response);
                    performOnResponseMethod(response);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to get reviews. Please try again", "info");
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

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("show_favorites", String.valueOf(showFavorites));
                    Log.d(TAG, "show_favorites " + String.valueOf(showFavorites));
                    params.put("type", type);
                    Log.d(TAG, "type " + type);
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
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(this).addToRequestQueue(stringRequest);
        }
    }

    private void performOnResponseMethod(String response) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;

        if (response != null && !response.isEmpty()) {
            ReviewListObjectModel reviewListObjectModel = mGson.fromJson(response, ReviewListObjectModel.class);
            error = reviewListObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get reviews. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                listOfReviewListModel = reviewListObjectModel.getListOfReviewListModels();
                if (listOfReviewListModel != null) {
                    progressDialog.dismiss();
                    listCount = listOfReviewListModel.size();
                    Log.d(TAG, "listCount "+String.valueOf(listCount));
                    Log.d(TAG, "currentPosition "+String.valueOf(currentPosition));
                    reviewListModel = listOfReviewListModel.get(currentPosition);
                    flipReviewAdapter = new FlipReviewAdapter(this,
                            listOfReviewListModel, currentPosition);
                    setFlipAdapter();
                    textViewPageCount.setText(String.valueOf(currentPosition+1));
                } else {
                    setSnackbar("Unable to get reviews. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get reviews. Please try again", "info");
            progressDialog.dismiss();
            finish();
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

    private void setFlipAdapter(){
        reviewListModel = listOfReviewListModel.get(currentPosition);
        Log.d(TAG, "reviewListModel is "+String.valueOf(reviewListModel.getReviewId()));
        flipView = findViewById(R.id.flip_view);
        if(reviewListModel.getIsFav() > 0){
            fabFav.setImageResource(R.drawable.ic_fav_white_24dp);
        }else{
            fabFav.setImageResource(R.drawable.ic_fav_border_white_24dp);
        }
        int temp = currentPosition + 1;
        textViewPageCount.setText(String.valueOf(temp));
        flipView.setAdapter(flipReviewAdapter);
        flipView.peakNext(false);
        flipView.setOverFlipMode(OverFlipMode.RUBBER_BAND);
        flipView.setEmptyView(findViewById(R.id.empty_view));
        flipReviewAdapter.addItems(2);

        flipView.setOnOverFlipListener(this);
        flipView.setOnFlipListener(new OnFlipListener() {
            @Override
            public void onFlippedToPage(FlipView v, int position, long id) {
                Log.d(TAG, "page flipped "+String.valueOf(position));
            }
        });
        flipReviewAdapter.notifyDataSetChanged();
    }

    @Override
    public void onFlippedToPage(FlipView v, int position, long id) {
        Log.i("pageflip", "Page: "+position);
        /*if(position > flipView.getPageCount()-3 && flipView.getPageCount()<30){
            flipReviewAdapter.addItems(5);
        }*/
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
        if (activityTitle.length() > 15) {
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));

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

    @Override
    public void onOverFlip(FlipView v, OverFlipMode mode,
                           boolean overFlippingPrevious, float overFlipDistance,
                           float flipDistancePerPage) {
        Log.i("overflip", "overFlipDistance = "+overFlipDistance);
    }

}
