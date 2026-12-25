package in.thinktek.aayaa.service.social;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_LIST_OF_NEWS_ARTICLES;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wang.avi.AVLoadingIndicatorView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.model.lists.social.news.NewsViewModel;
import in.thinktek.aayaa.model.lists.social.news.NewsViewObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.social.news.NewsViewExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.social.news.NewsViewSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseNewsViewService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseNewsViewService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonSchoolNewsView" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" +
            NEWS_LIST_OF_NEWS_ARTICLES;
    private static String url = URL_API + NEWS_LIST_OF_NEWS_ARTICLES;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static NewsViewObjectModel newsViewObjectModel;
    private List<NewsViewModel> listNewsViewModel;
    private NewsViewModel newsViewModel;
    private NewsViewExpandableHeaderItem newsViewExpandableHeaderItem;
    private NewsViewSubItem newsViewSubItems;
    private static int updateFrequency = 300000; // 5 mins
    private boolean showSavedDataMessage = false;

    public DatabaseNewsViewService() {
    }

    private void performInitialCall(final Context context, final String newsType){
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        newsViewObjectModel = mGson.fromJson(response, NewsViewObjectModel.class);
                        error = newsViewObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key + "_" +newsType+ "_" +String.valueOf(GUEST_SCHOOL_ID)+ "_" +String.valueOf(SCHOOL_ID);
                            General.saveResponse(response, tempKey, context);
                            long timeRightNow = Calendar.getInstance().getTimeInMillis();
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putLong("api_call_time_" + tempKey, timeRightNow);
                            editor.apply();
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Log.d(TAG, "Initialized Error " + volleyError.getMessage());
                    error = true;
                }
            }) {

                @Override
                public String getBodyContentType() {
                    return "application/x-www-form-urlencoded; charset=UTF-8";
                }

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

                    params.put("type", newsType);
                    params.put("user_lat", String.valueOf(USER_LAT));
                    params.put("user_long", String.valueOf(USER_LON));
                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "type " + newsType);
                    Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                    Log.d(TAG, "user_long " + String.valueOf(USER_LON));
                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        newsViewObjectModel = mGson.fromJson(response, NewsViewObjectModel.class);
                        error = newsViewObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key + "_" +newsType+ "_" +String.valueOf(GUEST_SCHOOL_ID)+ "_" +String.valueOf(SCHOOL_ID);
                            General.saveResponse(response, tempKey, context);
                            long timeRightNow = Calendar.getInstance().getTimeInMillis();
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putLong("api_call_time_" + tempKey, timeRightNow);
                            editor.apply();
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Log.d(TAG, "Initialized Error " + volleyError.getMessage());
                    error = true;
                }
            }) {

                @Override
                public String getBodyContentType() {
                    return "application/x-www-form-urlencoded; charset=UTF-8";
                }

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

                    params.put("type", newsType);
                    params.put("user_lat", String.valueOf(USER_LAT));
                    params.put("user_long", String.valueOf(USER_LON));
                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "type " + newsType);
                    Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                    Log.d(TAG, "user_long " + String.valueOf(USER_LON));
                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    
    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createNewsViewDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                       final Boolean updateDatabase,
                                       final Context context,
                                       final AppFlexibleAdapter appFlexibleAdapter,
                                       final View coordinatorLayout,
                                       final TextView textViewInstruct, 
                                       final ImageView imageViewInstruct,
                                       Boolean isOnline, 
                                       final String newsType,
                                       final AVLoadingIndicatorView avLoadingIndicatorView) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        int hasNews = 0;
        if(IS_PRIME){
            hasNews = sharedPreferences.getInt("user_has_news", 0);
        }else{
            hasNews = 1;
        }

        if(hasNews > 0){
            long timeRightNow = Calendar.getInstance().getTimeInMillis();
            Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
            String tempKey = key + "_" +newsType+ "_" +String.valueOf(GUEST_SCHOOL_ID)+ "_" +String.valueOf(SCHOOL_ID);
            long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + tempKey, 0);
            Log.d(TAG, "cache lastApiCallTime " + String.valueOf(lastApiCallTime));

            long tempLastApiCallTime;
            if (timeRightNow != lastApiCallTime) {
                tempLastApiCallTime = lastApiCallTime + updateFrequency;
            } else {
                tempLastApiCallTime = timeRightNow - 1;
            }

            if(lastApiCallTime == 0){
                Log.d(TAG, "lastApiCallTime == 0");
                showSavedDataMessage = false;
                performTheCall(swipeRefreshLayout, textViewInstruct,
                        imageViewInstruct, avLoadingIndicatorView,
                        context, updateDatabase,
                        coordinatorLayout, appFlexibleAdapter,
                        isOnline, newsType);
            }else{
                Log.d(TAG, "cache tempLastApiCallTime " + String.valueOf(tempLastApiCallTime));
                if (timeRightNow != lastApiCallTime) {
                    Log.d(TAG, "New response called");
                    if (timeRightNow > tempLastApiCallTime) {
                        Log.d(TAG, "timeRightNow > tempLastApiCallTime");
                        showSavedDataMessage = true;
                        performTheCall(swipeRefreshLayout, textViewInstruct,
                                imageViewInstruct, avLoadingIndicatorView,
                                context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,
                                isOnline, newsType);
                    } else {
                        /*Cache*/
                        Log.d(TAG, "Using cache 1");
                        showSavedDataMessage = false;
                        swipeRefreshLayout.setRefreshing(false);
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        avLoadingIndicatorView.hide();
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, GUEST_SCHOOL_ID,
                                SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,
                                avLoadingIndicatorView);
                    }
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 2");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, GUEST_SCHOOL_ID,
                            SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,
                            avLoadingIndicatorView);
                }
            }
        }else{
            setSnackbar(coordinatorLayout,"Your institute has not activated this feature yet !", "warning");
            textViewInstruct.setVisibility(View.VISIBLE);
            imageViewInstruct.setVisibility(View.GONE);
            textViewInstruct.setText("Your institute has not activated this feature yet.\nPlease contact your institute or\n"+APP_NAME+" team for further questions");
        }
    }

    private void performTheCall(final SwipeRefreshLayout swipeRefreshLayout,
                                final TextView textViewInstruct,
                                final ImageView imageViewInstruct,
                                final AVLoadingIndicatorView avLoadingIndicatorView,
                                final Context context,
                                final Boolean updateDatabase,
                                final View coordinatorLayout,
                                final AppFlexibleAdapter appFlexibleAdapter,
                                Boolean isOnline,
                                final String newsType) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,newsType,false);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        avLoadingIndicatorView.hide();
                        swipeRefreshLayout.setRefreshing(false);
                        if (coordinatorLayout != null) {
                            setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME
                                    + "'s server. Please try again", "warning");
                        }

                        if (updateDatabase) {
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            mItems.clear();
                            
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, GUEST_SCHOOL_ID,
                                    SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,
                                    avLoadingIndicatorView);
                        }
                        Log.d(TAG, "onErrorResponse " + volleyError.getMessage());
                    }
                }) {

                    @Override
                    public String getBodyContentType() {
                        return "application/x-www-form-urlencoded; charset=UTF-8";
                    }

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

                        params.put("type", newsType);
                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_long", String.valueOf(USER_LON));
                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "type " + newsType);
                        Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Log.d(TAG, "user_long " + String.valueOf(USER_LON));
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
                            setSnackbar(coordinatorLayout,"Something went wrong here, Please try again", "info");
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
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, newsType,false);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        avLoadingIndicatorView.hide();
                        swipeRefreshLayout.setRefreshing(false);
                        if (coordinatorLayout != null) {
                            setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME
                                    + "'s server. Please try again", "warning");
                        }

                        if (updateDatabase) {
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            mItems.clear();
                            
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, GUEST_SCHOOL_ID,
                                    SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,
                                    avLoadingIndicatorView);
                        }
                        Log.d(TAG, "onErrorResponse " + volleyError.getMessage());
                    }
                }) {

                    @Override
                    public String getBodyContentType() {
                        return "application/x-www-form-urlencoded; charset=UTF-8";
                    }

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

                        params.put("type", newsType);
                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_long", String.valueOf(USER_LON));
                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "type " + newsType);
                        Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Log.d(TAG, "user_long " + String.valueOf(USER_LON));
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
                            setSnackbar(coordinatorLayout,"Something went wrong here, Please try again", "info");
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            swipeRefreshLayout.setRefreshing(false);
            avLoadingIndicatorView.hide();
            /// Backup Cached Use SavedPreference JSON ///
            if (updateDatabase) {
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setInternetErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                Log.d(TAG, "Backup Cached Use SavedPreference JSON onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                mItems.clear();
                
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                        imageViewInstruct, textViewInstruct, GUEST_SCHOOL_ID,
                        SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,
                        avLoadingIndicatorView);
            }
        }
    }

    private void onResponseBody(SwipeRefreshLayout swipeRefreshLayout,
                                TextView textViewInstruct,
                                ImageView imageViewInstruct,
                                AVLoadingIndicatorView avLoadingIndicatorView,
                                String response,
                                Context context,
                                Boolean updateDatabase,
                                View coordinatorLayout,
                                AppFlexibleAdapter appFlexibleAdapter,
                                String newsType,
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if(!usingSavedResponse){
                String tempKey = key + newsType + String.valueOf(GUEST_SCHOOL_ID);
                General.saveResponse(response, tempKey, context);

                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            newsViewObjectModel = mGson.fromJson(response, NewsViewObjectModel.class);
            error = newsViewObjectModel.isError();
            errorMessage = newsViewObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (newsViewObjectModel != null) {

                if (listNewsViewModel != null) {
                    listNewsViewModel.clear();
                }
                listNewsViewModel = newsViewObjectModel.getListOfNewsViewModel();
                if(listNewsViewModel != null){
                    Log.d(TAG, "JSON listNewsViewModel Response " + String.valueOf(listNewsViewModel));
                    Log.d(TAG, "JSON listNewsViewModel Size " + String.valueOf(listNewsViewModel.size()));
                }
            }
        } else {
            if (error == null) {
                error = true;
            }

            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            }
        }

        if (!error) {
            if (listNewsViewModel != null) {
                int listSize = listNewsViewModel.size();
                Log.d(TAG, "listNewsViewModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 0; i < listSize; i++) {
                        newsViewExpandableHeaderItem = new NewsViewExpandableHeaderItem("EH" + i);
                        newsViewModel = listNewsViewModel.get(i);
                        newsViewExpandableHeaderItem.setArticleHeadline(newsViewModel.getArticleHeadline());
                        newsViewSubItems = new NewsViewSubItem(newsViewExpandableHeaderItem.getId() + "-SB" + i);
                        newsViewSubItems.setNewsRootLayout(View.VISIBLE);
                        newsViewSubItems.setNewsPublishedId(newsViewModel.getNewsPublishedId());
                        newsViewSubItems.setIsCreator(newsViewModel.getIsCreator());
                        newsViewSubItems.setHasLiked(newsViewModel.getHasLiked());
                        newsViewSubItems.setHasViewed(newsViewModel.getHasViewed());
                        newsViewSubItems.setHasCommented(newsViewModel.getHasCommented());
                        newsViewSubItems.setIsMute(newsViewModel.getIsMute());
                        newsViewSubItems.setHasFav(newsViewModel.getHasFav());
                        newsViewSubItems.setArticleHeadline(newsViewModel.getArticleHeadline());
                        newsViewSubItems.setArticleHeadlineImageLink(newsViewModel.getArticleHeadlineImageLink());
                        newsViewSubItems.setRoom(newsViewModel.getRoom());
                        newsViewSubItems.setStudentName(newsViewModel.getStudentName());
                        newsViewSubItems.setStudentUserSubAccountType(newsViewModel.getStudentUserSubAccountType());
                        newsViewSubItems.setStudentHasImage(newsViewModel.getStudentHasImage());
                        newsViewSubItems.setStudentImageLink(newsViewModel.getStudentImageLink());
                        newsViewSubItems.setStudentAbb(newsViewModel.getStudentAbb());
                        newsViewSubItems.setSchoolName(newsViewModel.getSchoolName());
                        newsViewSubItems.setClassName(newsViewModel.getClassName());
                        newsViewSubItems.setDivName(newsViewModel.getDivName());
                        newsViewSubItems.setLikeCount(newsViewModel.getLikeCount());
                        newsViewSubItems.setCommentCount(newsViewModel.getCommentCount());
                        newsViewSubItems.setDatePublished(newsViewModel.getDatePublished());

                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());

                        newsViewSubItems.setNewsId(newsViewModel.getNewsId());
                        newsViewSubItems.setStudentIsOnline(newsViewModel.getStudentIsOnline());
                        newsViewSubItems.setStudentId(newsViewModel.getStudentId());
                        newsViewSubItems.setStudentUserPrimeId(newsViewModel.getStudentUserPrimeId());
                        newsViewSubItems.setCanReview(newsViewModel.getCanReview());
                        newsViewSubItems.setReviewText(newsViewModel.getReviewText());
                        newsViewSubItems.setHasFloatingHeadline(true);
                        newsViewSubItems.setCoordinatorLayout(coordinatorLayout);

                        newsViewSubItems.setHeaderType(newsViewModel.getHeaderType());
                        newsViewSubItems.setNewsType(newsType);
                        newsViewSubItems.setHeader(newsViewExpandableHeaderItem);
                        newsViewExpandableHeaderItem.addViewNewsSubItem(newsViewSubItems);
                        mItems.add(newsViewExpandableHeaderItem);
                    }

                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    appFlexibleAdapter.updateDataSet(mItems,true);
                } else {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(USER_ACCOUNT_TYPE.toLowerCase().equalsIgnoreCase("student")){
                        textViewInstruct.setText("No news articles found."+"\n\n"+"Press the add button to\ncreate a new article");
                    }else{
                        textViewInstruct.setText("No news articles found.");
                    }
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }
            } else {
                if (updateDatabase) {
                    setSnackbar(coordinatorLayout,"There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                }else{
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                                GUEST_SCHOOL_ID,SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,avLoadingIndicatorView);
                        Log.d(TAG, "errorMessage "+ errorMessage);
                    }
                }
            }
        } else {
            if(!usingSavedResponse){
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                        GUEST_SCHOOL_ID,SCHOOL_ID,newsType,swipeRefreshLayout,updateDatabase,avLoadingIndicatorView);
                Log.d(TAG, "errorMessage "+ errorMessage);
            }
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   int guestSchoolId,
                                   int schoolId,
                                   String newsType,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key + newsType + String.valueOf(guestSchoolId) + String.valueOf(schoolId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    newsType,true);
        }else {
            if (showSavedDataMessage) {
                setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                        APP_NAME + "'s server. Please try again", "warning");
            }
            textViewInstruct.setVisibility(View.VISIBLE);
            imageViewInstruct.setVisibility(View.VISIBLE);
            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
        }
    }

    /**
     * @return Always a copy of the original list.
     */
    public List<AbstractFlexibleItem> getDatabaseList() {
        //Return a copy of the DB: we will perform some tricky code on this list.
        return new ArrayList<>(mItems);
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        Snackbar snackbar;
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
}
