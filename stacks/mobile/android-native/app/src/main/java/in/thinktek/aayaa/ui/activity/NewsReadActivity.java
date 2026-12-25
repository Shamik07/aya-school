package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_GET_INDIVIDUAL_NEWS_ARTICLE;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_LIKE_NEWS_ARTICLE;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.FlipNewsAdapter;
import in.thinktek.aayaa.model.lists.social.NewsPagesListModel;
import in.thinktek.aayaa.model.lists.social.NewsPagesListObjectModel;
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
import in.thinktek.aayaa.ui.activity.chat.NewsChatActivity;

public class NewsReadActivity extends AppCompatActivity
        implements FlipNewsAdapter.Callback, OnFlipListener, OnOverFlipListener {

    public static final String TAG = NewsReadActivity.class.getSimpleName();

    private FlipView flipView;
    private FlipNewsAdapter flipNewsAdapter;
    FloatingActionButton fabStart,fabEnd,fabBack,fabGallery,fabComment,fabLike;
    TextView textViewPageCount;
    int newsPublishedId, commentCount, likeCount, hasLiked, isMute;
    String newsTitle, newsImageLink, studentName, studentClassDivision, studentUsersAccountType,
            dateCreated, room,viewNewsUserProfileImage,viewNewsBody,viewNewsGallery;

    private ProgressDialog progressDialog;
    private CoordinatorLayout coordinatorLayout;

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
        
        setContentView(R.layout.activity_news_read);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        SharedPreferences sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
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

        newsPublishedId = getIntent().getIntExtra("news_published_id",0);

        commentCount = getIntent().getIntExtra("comment_count",0);
        likeCount = getIntent().getIntExtra("like_count",0);
        hasLiked = getIntent().getIntExtra("has_liked",0);
        isMute = getIntent().getIntExtra("is_mute",0);
        newsTitle = getIntent().getStringExtra("news_title");
        newsImageLink = getIntent().getStringExtra("news_image_link");
        studentName = getIntent().getStringExtra("student_name");
        studentClassDivision = getIntent().getStringExtra("student_class_division");
        studentUsersAccountType = getIntent().getStringExtra("student_user_sub_account_type");
        dateCreated = getIntent().getStringExtra("date_created");
        room = getIntent().getStringExtra("room");
        viewNewsUserProfileImage = getIntent().getStringExtra("view_news_user_profile_image");
        viewNewsBody = getIntent().getStringExtra("view_news_body");
        viewNewsGallery = getIntent().getStringExtra("view_news_gallery");

        Log.d(TAG, "news_published_id "+ newsPublishedId);

        coordinatorLayout = findViewById(R.id.root_layout);
        coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorBackground()));
        
        fabStart = findViewById(R.id.fab_start);
        fabEnd =  findViewById(R.id.fab_end);
        fabBack = findViewById(R.id.fab_back);

        fabGallery = findViewById(R.id.fab_gallery);
        fabComment = findViewById(R.id.fab_comment);
        fabLike = findViewById(R.id.fab_like);

        textViewPageCount = findViewById(R.id.text_view_news_page_count);
        flipView = findViewById(R.id.flip_view);

        fabStart.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabEnd.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        fabGallery.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabGallery.setVisibility(View.GONE);

        fabComment.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("guest")){
            fabComment.setVisibility(View.GONE);
        }else{
            fabComment.setVisibility(View.VISIBLE);
        }

        fabComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), NewsChatActivity.class);
                launchNewIntent.putExtra("news_title", newsTitle);
                launchNewIntent.putExtra("room", room);
                launchNewIntent.putExtra("news_published_id", newsPublishedId);
                launchNewIntent.putExtra("is_mute", isMute);
                launchNewIntent.putExtra("news_sub_title", "By - "+studentName);
                launchNewIntent.putExtra("news_image_link", newsImageLink);
                launchNewIntent.putExtra("news_description", studentClassDivision);
                launchNewIntent.putExtra("news_user_sub_account_type", studentUsersAccountType);
                launchNewIntent.putExtra("date_created", dateCreated);
                startActivity(launchNewIntent);
            }
        });


        fabBack.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        fabLike.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                likeCode(view.getContext());
            }
        });

        if(hasLiked > 0){
            fabLike.setImageDrawable(ContextCompat.getDrawable(fabLike.getContext(),
                    R.drawable.ic_like_white_24dp));
        }else{
            fabLike.setImageDrawable(ContextCompat.getDrawable(fabLike.getContext(),
                    R.drawable.ic_like_border_white_24dp));
        }

        textViewPageCount.setText(String.valueOf(1));
        textViewPageCount.setTypeface(mTypefaceHeading);
        textViewPageCount.setTextColor(ContextCompat.getColor(textViewPageCount.getContext()
                ,R.color.ColorWhite));

        performInitialCall(this);
    }

    private void likeCode(Context context) {
        String url = URL_API + NEWS_LIKE_NEWS_ARTICLE;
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
                                    if(hasLiked > 0){
                                        fabLike.setImageDrawable(ContextCompat.getDrawable(fabLike.getContext(),
                                                R.drawable.ic_like_border_white_24dp));
                                        hasLiked = 0;
                                    } else {
                                        fabLike.setImageDrawable(ContextCompat.getDrawable(fabLike.getContext(),
                                                R.drawable.ic_like_red_24dp));
                                        setSnackbar("Liked !", "confirm");
                                        hasLiked = 1;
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
                        if(hasLiked > 0){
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

                        params.put("news_published_id", String.valueOf(newsPublishedId));
                        Log.d(TAG, "news_published_id "+String.valueOf(newsPublishedId));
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
                                    if(hasLiked > 0){
                                        fabLike.setImageDrawable(ContextCompat.getDrawable(fabLike.getContext(),
                                                R.drawable.ic_like_border_white_24dp));
                                        hasLiked = 0;
                                    } else {
                                        fabLike.setImageDrawable(ContextCompat.getDrawable(fabLike.getContext(),
                                                R.drawable.ic_like_red_24dp));
                                        setSnackbar("Liked !", "confirm");
                                        hasLiked = 1;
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
                        if(hasLiked > 0){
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

                        params.put("news_published_id", String.valueOf(newsPublishedId));
                        Log.d(TAG, "news_published_id "+String.valueOf(newsPublishedId));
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
            if(hasLiked > 0){
                setSnackbar("Error while trying to unlike article. No internet connection found!", "alert");
            }else{
                setSnackbar("Error while trying to like article.No internet connection found!", "alert");
            }
        }
    }

    private void performInitialCall(final Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Downloading ....");
        progressDialog.setTitle("Fetching article details");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        String url = URL_API + NEWS_GET_INDIVIDUAL_NEWS_ARTICLE;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response NEWS_GET_INDIVIDUAL_NEWS_ARTICLE " + response);
                    performOnResponseMethod(response,context);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to get exam details. Please try again", "info");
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

                    params.put("news_published_id", String.valueOf(newsPublishedId));
                    Log.d(TAG, "news_published_id " + String.valueOf(newsPublishedId));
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
                    Log.d(TAG, "Response NEWS_GET_INDIVIDUAL_NEWS_ARTICLE " + response);
                    performOnResponseMethod(response,context);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    setSnackbar("Unable to get exam details. Please try again", "info");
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

                    params.put("news_published_id", String.valueOf(newsPublishedId));
                    Log.d(TAG, "news_published_id " + String.valueOf(newsPublishedId));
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

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;

        if (response != null && !response.isEmpty()) {
            NewsPagesListObjectModel newsPagesListObjectModel = mGson.fromJson(response, NewsPagesListObjectModel.class);
            error = newsPagesListObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get article details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                List<NewsPagesListModel> listOfNewsPagesListModel = newsPagesListObjectModel.getListOfNewsPagesListModels();
                if (listOfNewsPagesListModel != null) {
                    progressDialog.dismiss();

                    flipNewsAdapter = new FlipNewsAdapter(this,
                            listOfNewsPagesListModel,
                            fabStart,
                            fabEnd);
                    flipNewsAdapter.setCallback(this);
                    flipView.setAdapter(flipNewsAdapter);
                    //flipView.setOnFlipListener(this);
                    flipView.peakNext(false);
                    flipView.setOverFlipMode(OverFlipMode.RUBBER_BAND);
                    flipView.setEmptyView(findViewById(R.id.empty_view));
                    flipView.setOnOverFlipListener(this);
                    flipView.setOnFlipListener(new OnFlipListener() {
                        @Override
                        public void onFlippedToPage(FlipView v, int position, long id) {
                            textViewPageCount.setText(String.valueOf(position+1));
                            textViewPageCount.setTypeface(mTypefaceHeading);
                            textViewPageCount.setTextColor(ContextCompat.getColor(textViewPageCount.getContext()
                                    ,R.color.ColorWhite));
                        }
                    });
                } else {
                    setSnackbar("Unable to get article details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get article details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }
    


    /**
     * Event Handling for Individual menu item selected
     * Identify single menu item by it's id
     */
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
    public void onPageRequested(int page) {
        flipView.smoothFlipTo(page);
    }

    @Override
    public void onFlippedToPage(FlipView v, int position, long id) {
        Log.i("pageflip", "Page: "+position);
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
