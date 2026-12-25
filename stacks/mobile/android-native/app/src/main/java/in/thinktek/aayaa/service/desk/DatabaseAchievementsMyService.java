package in.thinktek.aayaa.service.desk;

import static in.thinktek.aayaa.tools.AppConstants.ACHIEVEMENT_LIST_OF_ACHIEVEMENTS;
import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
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
import in.thinktek.aayaa.model.lists.desk.achievement.AchievementsMyMainObjectModel;
import in.thinktek.aayaa.model.lists.desk.achievement.AchievementsMyModel;
import in.thinktek.aayaa.model.lists.desk.achievement.AchievementsMyObjectModel;
import in.thinktek.aayaa.model.lists.desk.achievement.AchievementsMyPointsModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.desk.achievement.AchievementMyPointsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.desk.achievement.AchievementMyPointsSubItem;
import in.thinktek.aayaa.viewholder.desk.achievement.AchievementMyStudentExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.desk.achievement.AchievementMyStudentSubItem;
import in.thinktek.aayaa.viewholder.desk.achievement.AchievementMyTeacherSchoolExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.desk.achievement.AchievementMyTeacherSchoolSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAchievementsMyService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseAchievementsMyService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static final String key = "jsonAchievementsMy" +"_"+ USER_ID +"_"+ String.valueOf(USER_PRIME_ID) +"_"+ String.valueOf(USER_ACCOUNT_ID)
            +"_"+ USER_SUB_ACCOUNT_TYPE +"_"+ ACHIEVEMENT_LIST_OF_ACHIEVEMENTS;
    private static final String url = URL_API + ACHIEVEMENT_LIST_OF_ACHIEVEMENTS;
    private static AchievementsMyMainObjectModel achievementsMyMainObjectModel;
    private List<AchievementsMyModel> listOfAchievementsMyModel;
    private AchievementsMyPointsModel achievementsMyPointsModel;

    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;

    private static boolean showSavedDataMessage = false;

    private int selectId = 0;

    //Database original items (used as cache)
    public DatabaseAchievementsMyService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    private static void performInitialCall(final Context context){
        final int selectId = 0;
        final String type = "my";
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        achievementsMyMainObjectModel = mGson.fromJson(response, AchievementsMyMainObjectModel.class);
                        error = achievementsMyMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key +"_"+ type +"_"+ String.valueOf(selectId);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("type", type);
                    Log.d(TAG, "type " + type);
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
                        achievementsMyMainObjectModel = mGson.fromJson(response, AchievementsMyMainObjectModel.class);
                        error = achievementsMyMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key +"_"+ type +"_"+ String.valueOf(selectId);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("type", type);
                    Log.d(TAG, "type " + type);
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
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createAchievementsMyDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                             final Boolean updateDatabase,
                                             final Context context,
                                             final AppFlexibleAdapter appFlexibleAdapter,
                                             final View coordinatorLayout,
                                             final TextView textViewInstruct,
                                             final ImageView imageViewInstruct,
                                             Boolean isOnline,
                                             final AVLoadingIndicatorView avLoadingIndicatorView,
                                             final String type,
                                             final int selectId) {

        this.selectId = selectId;

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key +"_"+ type +"_"+ String.valueOf(selectId);
        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + tempKey, 0);
        Log.d(TAG, "cache lastApiCallTime " + String.valueOf(lastApiCallTime));

        long tempLastApiCallTime;
        if (timeRightNow != lastApiCallTime) {
            //
            int updateFrequency = 10000;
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
                    isOnline,type);
        }else{
            Log.d(TAG, "cache tempLastApiCallTime " + String.valueOf(tempLastApiCallTime));
            if (timeRightNow != lastApiCallTime) {
                if (timeRightNow > tempLastApiCallTime) {
                    Log.d(TAG, "New response called");
                    Log.d(TAG, "timeRightNow > tempLastApiCallTime");
                    showSavedDataMessage = true;
                    performTheCall(swipeRefreshLayout, textViewInstruct,
                    imageViewInstruct, avLoadingIndicatorView,
                    context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    isOnline,type);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                            type);
                }
            } else {
                /*Cache*/
                Log.d(TAG, "Using cache 2");
                showSavedDataMessage = false;
                swipeRefreshLayout.setRefreshing(false);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                avLoadingIndicatorView.hide();
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        type);
            }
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
                                final String type) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,type);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct,
                                    textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,type);
                        }
                        Log.d(TAG, "Error " + volleyError.getMessage());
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

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        params.put("select_id", String.valueOf(selectId));
                        params.put("type", type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        Log.d(TAG, "type " + type);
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
                        }else{
                            setSnackbar(coordinatorLayout,"Retying.. Attempt number "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                                coordinatorLayout, appFlexibleAdapter,false,type);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct,
                                    textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,type);
                        }
                        Log.d(TAG, "Error " + volleyError.getMessage());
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

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        params.put("select_id", String.valueOf(selectId));
                        params.put("type", type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        Log.d(TAG, "type " + type);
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
                        }else{
                            setSnackbar(coordinatorLayout,"Retying.. Attempt number "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase, type);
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
                                boolean usingSavedResponse,
                                String type) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if(!usingSavedResponse){
                String tempKey = key +"_"+ type +"_"+ String.valueOf(selectId);
                General.saveResponse(response, tempKey, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            achievementsMyMainObjectModel = mGson.fromJson(response, AchievementsMyMainObjectModel.class);
            error = achievementsMyMainObjectModel.isError();
            errorMessage = achievementsMyMainObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (achievementsMyMainObjectModel != null) {
                AchievementsMyObjectModel achievementsMyObjectModel = achievementsMyMainObjectModel.getAchievementsMyObjectModel();

                if (achievementsMyObjectModel != null) {
                    Log.d(TAG, "JSON AchievementsMyObjectModel Response " + String.valueOf(response));

                    achievementsMyPointsModel = achievementsMyObjectModel.getAchievementsMyPointsModel();
                    Log.d(TAG, "JSON achievementsMyPointsModel Response " + String.valueOf(achievementsMyPointsModel));

                    if (listOfAchievementsMyModel != null) {
                        listOfAchievementsMyModel.clear();
                    }
                    listOfAchievementsMyModel = achievementsMyObjectModel.getListOfAchievementsMyModel();
                    Log.d(TAG, "JSON listOfAchievementsMyModel Response " + String.valueOf(listOfAchievementsMyModel));
                    Log.d(TAG, "JSON listOfAchievementsMyModel Size " + String.valueOf(listOfAchievementsMyModel.size()));

                } else {
                    if (error == null) {
                        error = true;
                    }
                    Log.d(TAG, "Error is null checker 1a  " + error);

                    if (updateDatabase) {
                        setSnackbar(coordinatorLayout,"There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.VISIBLE);
                        General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                    }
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
            if (achievementsMyMainObjectModel != null) {
                AchievementsMyModel achievementsMyModel;
                AchievementMyPointsExpandableHeaderItem achievementMyPointsExpandableHeaderItem;
                AchievementMyPointsSubItem achievementMyPointsSubItem;
                AchievementMyTeacherSchoolExpandableHeaderItem achievementMyTeacherSchoolExpandableHeaderItem;
                AchievementMyTeacherSchoolSubItem achievementMyTeacherSchoolSubItem;
                switch(type){
                    case "student":{
                        for (int i = 1; i <= 2; i++) {
                            switch (i) {
                                case 1: {
                                    if (achievementsMyPointsModel != null) {
                                        Log.d(TAG, "achievementsMyPointsModel reached ");
                                        achievementMyPointsExpandableHeaderItem = new AchievementMyPointsExpandableHeaderItem("EH" + i);
                                        achievementMyPointsExpandableHeaderItem.setStudentAchievementPointsHeaderType("Points");
                                        achievementMyPointsSubItem = new AchievementMyPointsSubItem(achievementMyPointsExpandableHeaderItem.getId() + "-SB" + i);
                                        achievementMyPointsSubItem.setStudentAchievementPointsRootLayout(View.VISIBLE);
                                        achievementMyPointsSubItem.setAchievementRankingAbb(achievementsMyPointsModel.getAchievementRankingAbb());
                                        achievementMyPointsSubItem.setAchievementRankingImageLink(achievementsMyPointsModel.getAchievementRankingImageLink());
                                        achievementMyPointsSubItem.setAchievementRankingHasImage(achievementsMyPointsModel.getAchievementRankingHasImage());
                                        achievementMyPointsSubItem.setAchievementRankingPoints(achievementsMyPointsModel.getAchievementRankingPoints());
                                        achievementMyPointsSubItem.setAchievementRankingRank(achievementsMyPointsModel.getAchievementRankingRank());
                                        achievementMyPointsSubItem.setType(type);
                                        achievementMyPointsSubItem.setHeader(achievementMyPointsExpandableHeaderItem);
                                        achievementMyPointsExpandableHeaderItem.addStudentAchievementPointsSubItem(achievementMyPointsSubItem);
                                        mItems.add(achievementMyPointsExpandableHeaderItem);
                                    }
                                }
                                break;

                                case 2: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            AchievementMyStudentExpandableHeaderItem achievementMyExpandableHeaderItem = new AchievementMyStudentExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                AchievementMyStudentSubItem achievementMySubItem = new AchievementMyStudentSubItem(achievementMyExpandableHeaderItem.getId() + "-SB" + j);
                                                achievementMySubItem.setStudentAchievementsRootLayout(View.VISIBLE);
                                                achievementMySubItem.setStudentAchievementId(achievementsMyModel.getAchievementId());
                                                achievementMySubItem.setStudentAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                achievementMySubItem.setStudentAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                achievementMySubItem.setStudentAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                achievementMySubItem.setStudentAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                achievementMySubItem.setStudentAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                achievementMySubItem.setStudentAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                achievementMySubItem.setIsAwardedBySchool(achievementsMyModel.getIsCreatedBySchool());
                                                achievementMySubItem.setIsAwardedByAbb(achievementsMyModel.getStudentUserAbb());
                                                achievementMySubItem.setIsAwardedByHasImage(achievementsMyModel.getStudentUserHasImage());
                                                achievementMySubItem.setIsAwardedByImageLink(achievementsMyModel.getStudentUserImageLink());
                                                achievementMySubItem.setStudentAchievementDate(achievementsMyModel.getAchievementDate());
                                                achievementMySubItem.setStudentAchievementPoints(achievementsMyModel.getAchievementPoints());
                                                achievementMySubItem.setHeader(achievementMyExpandableHeaderItem);
                                                achievementMyExpandableHeaderItem.addStudentAchievementsSubItem(achievementMySubItem);
                                                iterator++;
                                            }
                                            if (iterator > 0) {
                                                achievementMyExpandableHeaderItem.setStudentAchievementsHeaderType("Achievements");
                                                mItems.add(achievementMyExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }
                                break;

                                default: {
                                    setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                                }break;
                            }
                        }
                    }break;

                    case "teacher":{
                        for (int i = 1; i <= 3; i++) {
                            switch (i) {
                                case 1: {
                                    if (achievementsMyPointsModel != null) {
                                        Log.d(TAG, "achievementsMyPointsModel reached ");
                                        achievementMyPointsExpandableHeaderItem = new AchievementMyPointsExpandableHeaderItem("EH" + i);
                                        achievementMyPointsExpandableHeaderItem.setStudentAchievementPointsHeaderType("Points");
                                        achievementMyPointsSubItem = new AchievementMyPointsSubItem(achievementMyPointsExpandableHeaderItem.getId() + "-SB" + i);
                                        achievementMyPointsSubItem.setStudentAchievementPointsRootLayout(View.VISIBLE);
                                        achievementMyPointsSubItem.setAchievementRankingAbb(achievementsMyPointsModel.getAchievementRankingAbb());
                                        achievementMyPointsSubItem.setAchievementRankingImageLink(achievementsMyPointsModel.getAchievementRankingImageLink());
                                        achievementMyPointsSubItem.setAchievementRankingHasImage(achievementsMyPointsModel.getAchievementRankingHasImage());
                                        achievementMyPointsSubItem.setAchievementRankingPoints(achievementsMyPointsModel.getAchievementRankingPoints());
                                        achievementMyPointsSubItem.setAchievementRankingRank(achievementsMyPointsModel.getAchievementRankingRank());
                                        achievementMyPointsSubItem.setType(type);
                                        achievementMyPointsSubItem.setHeader(achievementMyPointsExpandableHeaderItem);
                                        achievementMyPointsExpandableHeaderItem.addStudentAchievementPointsSubItem(achievementMyPointsSubItem);
                                        mItems.add(achievementMyPointsExpandableHeaderItem);
                                    }
                                }
                                break;

                                case 2: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            achievementMyTeacherSchoolExpandableHeaderItem = new AchievementMyTeacherSchoolExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                if(achievementsMyModel.getIsAwarded()  == 0){
                                                    achievementMyTeacherSchoolSubItem = new AchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolExpandableHeaderItem.getId() + "-SB" + j);
                                                    achievementMyTeacherSchoolSubItem.setRootLayout(View.VISIBLE);

                                                    achievementMyTeacherSchoolSubItem.setAchievementId(achievementsMyModel.getAchievementId());
                                                    achievementMyTeacherSchoolSubItem.setAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                    achievementMyTeacherSchoolSubItem.setAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                    achievementMyTeacherSchoolSubItem.setAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                    achievementMyTeacherSchoolSubItem.setAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                    achievementMyTeacherSchoolSubItem.setAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                    achievementMyTeacherSchoolSubItem.setAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                    achievementMyTeacherSchoolSubItem.setAchievementDate(achievementsMyModel.getAchievementDate());
                                                    achievementMyTeacherSchoolSubItem.setAchievementPoints(achievementsMyModel.getAchievementPoints());

                                                    achievementMyTeacherSchoolSubItem.setStudentUserHasImage(achievementsMyModel.getStudentUserHasImage());
                                                    achievementMyTeacherSchoolSubItem.setStudentUserImageLink(achievementsMyModel.getStudentUserImageLink());
                                                    achievementMyTeacherSchoolSubItem.setStudentUserAbb(achievementsMyModel.getStudentUserAbb());
                                                    achievementMyTeacherSchoolSubItem.setStudentUserSubAccountType(achievementsMyModel.getStudentUserSubAccountType());
                                                    achievementMyTeacherSchoolSubItem.setClassDivisionTag(achievementsMyModel.getClassDivisionTag());
                                                    achievementMyTeacherSchoolSubItem.setStudentRollNumber(achievementsMyModel.getStudentRollNumber());

                                                    achievementMyTeacherSchoolSubItem.setIsAwarded(achievementsMyModel.getIsAwarded());
                                                    achievementMyTeacherSchoolSubItem.setIsCreatedBySchool(achievementsMyModel.getIsCreatedBySchool());

                                                    achievementMyTeacherSchoolSubItem.setHeader(achievementMyTeacherSchoolExpandableHeaderItem);
                                                    achievementMyTeacherSchoolExpandableHeaderItem.addAchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolSubItem);
                                                    iterator++;
                                                }
                                            }
                                            if (iterator > 0) {
                                                achievementMyTeacherSchoolExpandableHeaderItem.setHeaderTitle("Pending");
                                                mItems.add(achievementMyTeacherSchoolExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }break;

                                case 3: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            achievementMyTeacherSchoolExpandableHeaderItem = new AchievementMyTeacherSchoolExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                if(achievementsMyModel.getIsAwarded()  == 1){
                                                    achievementMyTeacherSchoolSubItem = new AchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolExpandableHeaderItem.getId() + "-SB" + j);
                                                    achievementMyTeacherSchoolSubItem.setRootLayout(View.VISIBLE);

                                                    achievementMyTeacherSchoolSubItem.setAchievementId(achievementsMyModel.getAchievementId());
                                                    achievementMyTeacherSchoolSubItem.setAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                    achievementMyTeacherSchoolSubItem.setAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                    achievementMyTeacherSchoolSubItem.setAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                    achievementMyTeacherSchoolSubItem.setAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                    achievementMyTeacherSchoolSubItem.setAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                    achievementMyTeacherSchoolSubItem.setAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                    achievementMyTeacherSchoolSubItem.setAchievementDate(achievementsMyModel.getAchievementDate());
                                                    achievementMyTeacherSchoolSubItem.setAchievementPoints(achievementsMyModel.getAchievementPoints());

                                                    achievementMyTeacherSchoolSubItem.setStudentUserHasImage(achievementsMyModel.getStudentUserHasImage());
                                                    achievementMyTeacherSchoolSubItem.setStudentUserImageLink(achievementsMyModel.getStudentUserImageLink());
                                                    achievementMyTeacherSchoolSubItem.setStudentUserAbb(achievementsMyModel.getStudentUserAbb());
                                                    achievementMyTeacherSchoolSubItem.setStudentUserSubAccountType(achievementsMyModel.getStudentUserSubAccountType());
                                                    achievementMyTeacherSchoolSubItem.setClassDivisionTag(achievementsMyModel.getClassDivisionTag());
                                                    achievementMyTeacherSchoolSubItem.setStudentRollNumber(achievementsMyModel.getStudentRollNumber());

                                                    achievementMyTeacherSchoolSubItem.setIsAwarded(achievementsMyModel.getIsAwarded());
                                                    achievementMyTeacherSchoolSubItem.setIsCreatedBySchool(achievementsMyModel.getIsCreatedBySchool());

                                                    achievementMyTeacherSchoolSubItem.setHeader(achievementMyTeacherSchoolExpandableHeaderItem);
                                                    achievementMyTeacherSchoolExpandableHeaderItem.addAchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolSubItem);
                                                    iterator++;
                                                }
                                            }
                                            if (iterator > 0) {
                                                achievementMyTeacherSchoolExpandableHeaderItem.setHeaderTitle("Awarded");
                                                mItems.add(achievementMyTeacherSchoolExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }break;

                                default: {
                                    setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                                }break;
                            }
                        }
                    }break;

                    case "division":
                    case "class":
                    case "school":{
                        for (int i = 1; i <= 4; i++) {
                            switch (i) {
                                case 1: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            achievementMyTeacherSchoolExpandableHeaderItem = new AchievementMyTeacherSchoolExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                if(achievementsMyModel.getIsAwarded()  == 0){
                                                    if(achievementsMyModel.getIsCreatedBySchool()  == 1){
                                                        achievementMyTeacherSchoolSubItem = new AchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolExpandableHeaderItem.getId() + "-SB" + j);
                                                        achievementMyTeacherSchoolSubItem.setRootLayout(View.VISIBLE);

                                                        achievementMyTeacherSchoolSubItem.setAchievementId(achievementsMyModel.getAchievementId());
                                                        achievementMyTeacherSchoolSubItem.setAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                        achievementMyTeacherSchoolSubItem.setAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                        achievementMyTeacherSchoolSubItem.setAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDate(achievementsMyModel.getAchievementDate());
                                                        achievementMyTeacherSchoolSubItem.setAchievementPoints(achievementsMyModel.getAchievementPoints());

                                                        achievementMyTeacherSchoolSubItem.setStudentUserHasImage(achievementsMyModel.getStudentUserHasImage());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserImageLink(achievementsMyModel.getStudentUserImageLink());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserAbb(achievementsMyModel.getStudentUserAbb());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserSubAccountType(achievementsMyModel.getStudentUserSubAccountType());
                                                        achievementMyTeacherSchoolSubItem.setClassDivisionTag(achievementsMyModel.getClassDivisionTag());
                                                        achievementMyTeacherSchoolSubItem.setStudentRollNumber(achievementsMyModel.getStudentRollNumber());

                                                        achievementMyTeacherSchoolSubItem.setIsAwarded(achievementsMyModel.getIsAwarded());
                                                        achievementMyTeacherSchoolSubItem.setIsCreatedBySchool(achievementsMyModel.getIsCreatedBySchool());

                                                        achievementMyTeacherSchoolSubItem.setHeader(achievementMyTeacherSchoolExpandableHeaderItem);
                                                        achievementMyTeacherSchoolExpandableHeaderItem.addAchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolSubItem);
                                                        iterator++;
                                                    }
                                                }
                                            }
                                            if (iterator > 0) {
                                                achievementMyTeacherSchoolExpandableHeaderItem.setHeaderTitle("Pending");
                                                mItems.add(achievementMyTeacherSchoolExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }break;

                                case 2: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            achievementMyTeacherSchoolExpandableHeaderItem = new AchievementMyTeacherSchoolExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                if(achievementsMyModel.getIsAwarded()  == 1){
                                                    if(achievementsMyModel.getIsCreatedBySchool()  == 1){
                                                        achievementMyTeacherSchoolSubItem = new AchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolExpandableHeaderItem.getId() + "-SB" + j);
                                                        achievementMyTeacherSchoolSubItem.setRootLayout(View.VISIBLE);

                                                        achievementMyTeacherSchoolSubItem.setAchievementId(achievementsMyModel.getAchievementId());
                                                        achievementMyTeacherSchoolSubItem.setAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                        achievementMyTeacherSchoolSubItem.setAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                        achievementMyTeacherSchoolSubItem.setAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDate(achievementsMyModel.getAchievementDate());
                                                        achievementMyTeacherSchoolSubItem.setAchievementPoints(achievementsMyModel.getAchievementPoints());

                                                        achievementMyTeacherSchoolSubItem.setStudentUserHasImage(achievementsMyModel.getStudentUserHasImage());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserImageLink(achievementsMyModel.getStudentUserImageLink());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserAbb(achievementsMyModel.getStudentUserAbb());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserSubAccountType(achievementsMyModel.getStudentUserSubAccountType());
                                                        achievementMyTeacherSchoolSubItem.setClassDivisionTag(achievementsMyModel.getClassDivisionTag());
                                                        achievementMyTeacherSchoolSubItem.setStudentRollNumber(achievementsMyModel.getStudentRollNumber());

                                                        achievementMyTeacherSchoolSubItem.setIsAwarded(achievementsMyModel.getIsAwarded());
                                                        achievementMyTeacherSchoolSubItem.setIsCreatedBySchool(achievementsMyModel.getIsCreatedBySchool());

                                                        achievementMyTeacherSchoolSubItem.setHeader(achievementMyTeacherSchoolExpandableHeaderItem);
                                                        achievementMyTeacherSchoolExpandableHeaderItem.addAchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolSubItem);
                                                        iterator++;
                                                    }
                                                }
                                            }
                                            if (iterator > 0) {
                                                achievementMyTeacherSchoolExpandableHeaderItem.setHeaderTitle("Awarded");
                                                mItems.add(achievementMyTeacherSchoolExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }break;

                                case 3: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            achievementMyTeacherSchoolExpandableHeaderItem = new AchievementMyTeacherSchoolExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                if(achievementsMyModel.getIsAwarded()  == 0){
                                                    if(achievementsMyModel.getIsCreatedBySchool()  == 0){
                                                        achievementMyTeacherSchoolSubItem = new AchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolExpandableHeaderItem.getId() + "-SB" + j);
                                                        achievementMyTeacherSchoolSubItem.setRootLayout(View.VISIBLE);

                                                        achievementMyTeacherSchoolSubItem.setAchievementId(achievementsMyModel.getAchievementId());
                                                        achievementMyTeacherSchoolSubItem.setAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                        achievementMyTeacherSchoolSubItem.setAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                        achievementMyTeacherSchoolSubItem.setAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDate(achievementsMyModel.getAchievementDate());
                                                        achievementMyTeacherSchoolSubItem.setAchievementPoints(achievementsMyModel.getAchievementPoints());

                                                        achievementMyTeacherSchoolSubItem.setStudentUserHasImage(achievementsMyModel.getStudentUserHasImage());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserImageLink(achievementsMyModel.getStudentUserImageLink());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserAbb(achievementsMyModel.getStudentUserAbb());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserSubAccountType(achievementsMyModel.getStudentUserSubAccountType());
                                                        achievementMyTeacherSchoolSubItem.setClassDivisionTag(achievementsMyModel.getClassDivisionTag());
                                                        achievementMyTeacherSchoolSubItem.setStudentRollNumber(achievementsMyModel.getStudentRollNumber());

                                                        achievementMyTeacherSchoolSubItem.setIsAwarded(achievementsMyModel.getIsAwarded());
                                                        achievementMyTeacherSchoolSubItem.setIsCreatedBySchool(achievementsMyModel.getIsCreatedBySchool());

                                                        achievementMyTeacherSchoolSubItem.setHeader(achievementMyTeacherSchoolExpandableHeaderItem);
                                                        achievementMyTeacherSchoolExpandableHeaderItem.addAchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolSubItem);
                                                        iterator++;
                                                    }
                                                }
                                            }
                                            if (iterator > 0) {
                                                achievementMyTeacherSchoolExpandableHeaderItem.setHeaderTitle("Pending by teacher");
                                                mItems.add(achievementMyTeacherSchoolExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }break;

                                case 4: {
                                    if (listOfAchievementsMyModel != null) {
                                        int listSize = listOfAchievementsMyModel.size();
                                        int iterator = 0;
                                        if (listSize > 0) {
                                            achievementMyTeacherSchoolExpandableHeaderItem = new AchievementMyTeacherSchoolExpandableHeaderItem("EH" + i);
                                            for (int j = 0; j < listSize; j++) {
                                                achievementsMyModel = listOfAchievementsMyModel.get(j);
                                                if(achievementsMyModel.getIsAwarded()  == 1){
                                                    if(achievementsMyModel.getIsCreatedBySchool()  == 0){
                                                        achievementMyTeacherSchoolSubItem = new AchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolExpandableHeaderItem.getId() + "-SB" + j);
                                                        achievementMyTeacherSchoolSubItem.setRootLayout(View.VISIBLE);

                                                        achievementMyTeacherSchoolSubItem.setAchievementId(achievementsMyModel.getAchievementId());
                                                        achievementMyTeacherSchoolSubItem.setAchievementTitle(achievementsMyModel.getAchievementTitle());
                                                        achievementMyTeacherSchoolSubItem.setAchievementHasImage(achievementsMyModel.getAchievementHasImage());
                                                        achievementMyTeacherSchoolSubItem.setAchievementImageLink(achievementsMyModel.getAchievementImageLink());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAbb(achievementsMyModel.getAchievementAbb());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDescription(achievementsMyModel.getAchievementDescription());
                                                        achievementMyTeacherSchoolSubItem.setAchievementAwardedBy(achievementsMyModel.getAchievementAwardedBy());
                                                        achievementMyTeacherSchoolSubItem.setAchievementDate(achievementsMyModel.getAchievementDate());
                                                        achievementMyTeacherSchoolSubItem.setAchievementPoints(achievementsMyModel.getAchievementPoints());

                                                        achievementMyTeacherSchoolSubItem.setStudentUserHasImage(achievementsMyModel.getStudentUserHasImage());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserImageLink(achievementsMyModel.getStudentUserImageLink());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserAbb(achievementsMyModel.getStudentUserAbb());
                                                        achievementMyTeacherSchoolSubItem.setStudentUserSubAccountType(achievementsMyModel.getStudentUserSubAccountType());
                                                        achievementMyTeacherSchoolSubItem.setClassDivisionTag(achievementsMyModel.getClassDivisionTag());
                                                        achievementMyTeacherSchoolSubItem.setStudentRollNumber(achievementsMyModel.getStudentRollNumber());

                                                        achievementMyTeacherSchoolSubItem.setIsAwarded(achievementsMyModel.getIsAwarded());
                                                        achievementMyTeacherSchoolSubItem.setIsCreatedBySchool(achievementsMyModel.getIsCreatedBySchool());

                                                        achievementMyTeacherSchoolSubItem.setHeader(achievementMyTeacherSchoolExpandableHeaderItem);
                                                        achievementMyTeacherSchoolExpandableHeaderItem.addAchievementMyTeacherSchoolSubItem(achievementMyTeacherSchoolSubItem);
                                                        iterator++;
                                                    }
                                                }
                                            }
                                            if (iterator > 0) {
                                                achievementMyTeacherSchoolExpandableHeaderItem.setHeaderTitle("Awarded by teacher");
                                                mItems.add(achievementMyTeacherSchoolExpandableHeaderItem);
                                            }
                                        }
                                    }
                                }break;

                                default: {
                                    setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                                }break;
                            }
                        }
                    }break;
                }
                
                if(mItems.isEmpty()){
                    Log.d(TAG, "No achievements found reached ");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No achievements found");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }else{
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    
                    appFlexibleAdapter.updateDataSet(mItems, true);
                }
            }else{
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with "
                                + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                avLoadingIndicatorView, updateDatabase, type);
                    }
                    Log.d(TAG, "errorMessage " + errorMessage);
                }
            }
        } else {
            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with "
                            + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            } else {
                if(!usingSavedResponse){
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            avLoadingIndicatorView, updateDatabase, type);
                }
                Log.d(TAG, "errorMessage " + errorMessage);
            }
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   Boolean updateDatabase,
                                   String type) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key +"_"+ type +"_"+ String.valueOf(selectId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,true,
                    type);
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

    /**
     * @return Always a copy of the original list.
     */
    public List<AbstractFlexibleItem> getDatabaseList() {
        //Return a copy of the DB: we will perform some tricky code on this list.
        return new ArrayList<>(mItems);
    }
}
