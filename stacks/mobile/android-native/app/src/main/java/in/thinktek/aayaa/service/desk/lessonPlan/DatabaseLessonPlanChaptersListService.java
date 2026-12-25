package in.thinktek.aayaa.service.desk.lessonPlan;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.CHAPTER_LIST_OF_CHAPTERS;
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
import in.thinktek.aayaa.model.lists.ChaptersModel;
import in.thinktek.aayaa.model.lists.ChaptersObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.lessonPlan.LessonPlanListOfChaptersExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.lessonPlan.LessonPlanListOfChaptersSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseLessonPlanChaptersListService {
    private static SharedPreferences sharedPreferences;
    private static String userId,type = "subject";
    public static final String TAG = DatabaseLessonPlanChaptersListService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonLessonPlanChaptersList"  +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + CHAPTER_LIST_OF_CHAPTERS;
    private static String url = URL_API + CHAPTER_LIST_OF_CHAPTERS;
    private List<ChaptersModel> listOfChaptersModel;
    private ChaptersModel chaptersModel;
    private static ChaptersObjectModel chaptersObjectModel;
    private int numberOfHeaders = 2;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static int updateFrequency = 10000; // 10 seconds
    private boolean showSavedDataMessage = false;
    private LessonPlanListOfChaptersExpandableHeaderItem lessonPlanListOfChaptersExpandableHeaderItem;
    private LessonPlanListOfChaptersSubItem lessonPlanListOfChaptersSubItem;
    private static int subjectId = 0,isReview = 0;

    public DatabaseLessonPlanChaptersListService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    public static void initializeLessonPlanChaptersListDatabase(final Context context) {
        boolean isOnline;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        Log.d(TAG, "Initialized url " + url);
        isOnline = General.isOnline();
        if (isOnline) {
            performInitialCall(context);
        }
    }

    private static void performInitialCall(final Context context){
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        chaptersObjectModel = mGson.fromJson(response, ChaptersObjectModel.class);
                        error = chaptersObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key +"_"+ type +"_"+ String.valueOf(subjectId) +"_"+ String.valueOf(isReview);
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
                    params.put("subject_id", String.valueOf(subjectId));
                    Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                        chaptersObjectModel = mGson.fromJson(response, ChaptersObjectModel.class);
                        error = chaptersObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key +"_"+ type +"_"+ String.valueOf(subjectId) +"_"+ String.valueOf(isReview);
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
                    params.put("subject_id", String.valueOf(subjectId));
                    Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
    public void createLessonPlanChaptersListDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                     final Boolean updateDatabase,
                                                     final Context context,
                                                     final AppFlexibleAdapter appFlexibleAdapter,
                                                     final View coordinatorLayout,
                                                     final TextView textViewInstruct,
                                                     final ImageView imageViewInstruct,
                                                     Boolean isOnline,
                                                     final AVLoadingIndicatorView avLoadingIndicatorView,
                                                     String type,
                                                     int subjectId,
                                                     String activityTitle,
                                                     int isReview) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key +"_"+ type +"_"+ String.valueOf(subjectId) +"_"+ String.valueOf(isReview);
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
                    isOnline,type,subjectId,activityTitle,isReview);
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
                            isOnline,type,subjectId,activityTitle,isReview);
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
                            type,subjectId,activityTitle,isReview);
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
                        type,subjectId,activityTitle,isReview);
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
                                final String type,
                                final int subjectId,
                                final String activityTitle,
                                final int isReview){
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,
                                type,subjectId,activityTitle,isReview);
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
                            appFlexibleAdapter.notifyDataSetChanged();
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    avLoadingIndicatorView, updateDatabase,
                                    type,subjectId, activityTitle,isReview);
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

                        params.put("type", type);
                        Log.d(TAG, "type " + type);
                        params.put("subject_id", String.valueOf(subjectId));
                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                                coordinatorLayout, appFlexibleAdapter,false,
                                type,subjectId, activityTitle,isReview);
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
                            appFlexibleAdapter.notifyDataSetChanged();
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct,
                                    textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                    type,subjectId, activityTitle,isReview);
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

                        params.put("type", type);
                        Log.d(TAG, "type " + type);
                        params.put("subject_id", String.valueOf(subjectId));
                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                Log.d(TAG, "Backup Cached Use SavedPreference JSON onErrorResponse updateDatabase "
                        + updateDatabase + " " + errorMessage);
                mItems.clear();
                appFlexibleAdapter.notifyDataSetChanged();
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        type,subjectId, activityTitle,isReview);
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
                                final String type,
                                final int subjectId,
                                String activityTitle,
                                final int isReview) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if(!usingSavedResponse){
                String tempKey = key +"_"+ type +"_"+ String.valueOf(subjectId) +"_"+ String.valueOf(isReview);
                General.saveResponse(response, tempKey, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            chaptersObjectModel = mGson.fromJson(response, ChaptersObjectModel.class);
            error = chaptersObjectModel.isError();
            errorMessage = chaptersObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (chaptersObjectModel != null) {
                listOfChaptersModel = chaptersObjectModel.getListOfChaptersModel();
                if (listOfChaptersModel != null) {
                    Log.d(TAG, "JSON listOfChaptersModel Response " + String.valueOf(listOfChaptersModel));
                    Log.d(TAG, "JSON listOfChaptersModel Size " + String.valueOf(listOfChaptersModel.size()));
                } else {
                    if (error == null) {
                        error = true;
                    }
                    Log.d(TAG, "Error is null checker 1a  " + error);

                    if (updateDatabase) {
                        setSnackbar(coordinatorLayout,"There was a problem communicating with " +
                                APP_NAME + "'s server. Please try again", "warning");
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
            if (listOfChaptersModel != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1: {
                            lessonPlanListOfChaptersExpandableHeaderItem = new LessonPlanListOfChaptersExpandableHeaderItem("EH" + i);
                            if(isReview == 1){
                                lessonPlanListOfChaptersExpandableHeaderItem.setHeaderTitle("Fav");
                                lessonPlanListOfChaptersSubItem = new LessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersExpandableHeaderItem.getId() + "-SB" + i);
                                lessonPlanListOfChaptersSubItem.setRootLayout(View.VISIBLE);
                                lessonPlanListOfChaptersSubItem.setIsReview(isReview);
                                lessonPlanListOfChaptersSubItem.setChapterId(subjectId);
                                lessonPlanListOfChaptersSubItem.setChapterTitle("Subject Favorites");
                                lessonPlanListOfChaptersSubItem.setChapterNumber("Fav");
                                lessonPlanListOfChaptersSubItem.setChapterDescription("");
                                lessonPlanListOfChaptersSubItem.setSendToMy(true);
                                lessonPlanListOfChaptersSubItem.setActivityTitle(activityTitle);
                            }else if(isReview == 2){
                                lessonPlanListOfChaptersExpandableHeaderItem.setHeaderTitle("My");
                                lessonPlanListOfChaptersSubItem = new LessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersExpandableHeaderItem.getId() + "-SB" + i);
                                lessonPlanListOfChaptersSubItem.setRootLayout(View.VISIBLE);
                                lessonPlanListOfChaptersSubItem.setChapterId(subjectId);
                                lessonPlanListOfChaptersSubItem.setIsReview(isReview);
                                lessonPlanListOfChaptersSubItem.setChapterTitle("Your subject question bank");
                                lessonPlanListOfChaptersSubItem.setChapterNumber("My");
                                lessonPlanListOfChaptersSubItem.setChapterDescription("");
                                lessonPlanListOfChaptersSubItem.setSendToMy(true);
                                lessonPlanListOfChaptersSubItem.setActivityTitle(activityTitle);
                            } else{
                                lessonPlanListOfChaptersExpandableHeaderItem.setHeaderTitle("My");
                                lessonPlanListOfChaptersSubItem = new LessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersExpandableHeaderItem.getId() + "-SB" + i);
                                lessonPlanListOfChaptersSubItem.setRootLayout(View.VISIBLE);
                                lessonPlanListOfChaptersSubItem.setChapterId(subjectId);
                                lessonPlanListOfChaptersSubItem.setIsReview(isReview);
                                lessonPlanListOfChaptersSubItem.setChapterTitle("Your subject lesson plans");
                                lessonPlanListOfChaptersSubItem.setChapterNumber("My");
                                lessonPlanListOfChaptersSubItem.setChapterDescription("");
                                lessonPlanListOfChaptersSubItem.setSendToMy(true);
                                lessonPlanListOfChaptersSubItem.setActivityTitle(activityTitle);
                            }
                            Log.d(TAG, "subjectId  " + String.valueOf(subjectId));
                            lessonPlanListOfChaptersSubItem.setHeader(lessonPlanListOfChaptersExpandableHeaderItem);
                            lessonPlanListOfChaptersExpandableHeaderItem.addLessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersSubItem);
                            mItems.add(lessonPlanListOfChaptersExpandableHeaderItem);
                        }
                        break;

                        case 2: {
                            int listSize = listOfChaptersModel.size();
                            int iterator = 0;
                            if (listSize > 0) {
                                lessonPlanListOfChaptersExpandableHeaderItem = new LessonPlanListOfChaptersExpandableHeaderItem("EH" + i);
                                if(isReview == 1){
                                    lessonPlanListOfChaptersSubItem = new LessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersExpandableHeaderItem.getId() + "-SB" + 0);
                                    lessonPlanListOfChaptersSubItem.setRootLayout(View.VISIBLE);
                                    lessonPlanListOfChaptersSubItem.setChapterId(subjectId);
                                    lessonPlanListOfChaptersSubItem.setChapterTitle("Entire subject");
                                    lessonPlanListOfChaptersSubItem.setChapterNumber("Sub");
                                    lessonPlanListOfChaptersSubItem.setChapterDescription("");
                                    lessonPlanListOfChaptersSubItem.setIsReview(isReview);
                                    lessonPlanListOfChaptersSubItem.setIsEntireSubject(1);
                                    lessonPlanListOfChaptersSubItem.setSendToMy(false);
                                    lessonPlanListOfChaptersSubItem.setActivityTitle(activityTitle);
                                    lessonPlanListOfChaptersSubItem.setHeader(lessonPlanListOfChaptersExpandableHeaderItem);
                                    lessonPlanListOfChaptersExpandableHeaderItem.addLessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersSubItem);
                                    iterator++;

                                    for (int j = 0; j < listSize; j++) {
                                        chaptersModel = listOfChaptersModel.get(j);
                                        lessonPlanListOfChaptersSubItem = new LessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersExpandableHeaderItem.getId() + "-SB" + j+1);
                                        lessonPlanListOfChaptersSubItem.setRootLayout(View.VISIBLE);
                                        lessonPlanListOfChaptersSubItem.setChapterId(chaptersModel.getChapterId());
                                        lessonPlanListOfChaptersSubItem.setChapterTitle(chaptersModel.getChapterTitle());
                                        lessonPlanListOfChaptersSubItem.setChapterNumber(chaptersModel.getChapterNumber());
                                        lessonPlanListOfChaptersSubItem.setChapterDescription(chaptersModel.getChapterDescription());
                                        lessonPlanListOfChaptersSubItem.setIsReview(isReview);
                                        lessonPlanListOfChaptersSubItem.setIsEntireSubject(0);
                                        lessonPlanListOfChaptersSubItem.setSendToMy(false);
                                        lessonPlanListOfChaptersSubItem.setActivityTitle(activityTitle);
                                        lessonPlanListOfChaptersSubItem.setHeader(lessonPlanListOfChaptersExpandableHeaderItem);
                                        lessonPlanListOfChaptersExpandableHeaderItem.addLessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersSubItem);
                                        iterator++;
                                    }
                                }else{
                                    for (int j = 0; j < listSize; j++) {
                                        chaptersModel = listOfChaptersModel.get(j);
                                        lessonPlanListOfChaptersSubItem = new LessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersExpandableHeaderItem.getId() + "-SB" + j);
                                        lessonPlanListOfChaptersSubItem.setRootLayout(View.VISIBLE);
                                        lessonPlanListOfChaptersSubItem.setChapterId(chaptersModel.getChapterId());
                                        lessonPlanListOfChaptersSubItem.setChapterTitle(chaptersModel.getChapterTitle());
                                        lessonPlanListOfChaptersSubItem.setChapterNumber(chaptersModel.getChapterNumber());
                                        lessonPlanListOfChaptersSubItem.setChapterDescription(chaptersModel.getChapterDescription());
                                        lessonPlanListOfChaptersSubItem.setIsReview(isReview);
                                        lessonPlanListOfChaptersSubItem.setSendToMy(false);
                                        lessonPlanListOfChaptersSubItem.setActivityTitle(activityTitle);
                                        lessonPlanListOfChaptersSubItem.setHeader(lessonPlanListOfChaptersExpandableHeaderItem);
                                        lessonPlanListOfChaptersExpandableHeaderItem.addLessonPlanListOfChaptersSubItem(lessonPlanListOfChaptersSubItem);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    lessonPlanListOfChaptersExpandableHeaderItem.setHeaderTitle("Chapters");
                                    mItems.add(lessonPlanListOfChaptersExpandableHeaderItem);
                                }
                            }
                        }
                        break;

                        default: {
                            setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                        }break;
                    }
                }

                appFlexibleAdapter.updateDataSet(mItems, true);

                if(mItems.isEmpty()){
                    Log.d(TAG, "No lesson plans found reached ");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(isReview == 1){
                        textViewInstruct.setText("No reviews found");
                    }else if(isReview == 2){
                        textViewInstruct.setText("No questions found");
                    } else{
                        textViewInstruct.setText("No lesson plans found");
                    }
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }else{
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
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
                                avLoadingIndicatorView, updateDatabase,
                                type,subjectId, activityTitle,isReview);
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
                            avLoadingIndicatorView, updateDatabase,
                            type,subjectId, activityTitle,isReview);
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
                                   String type,
                                   int subjectId,
                                   String activityTitle,
                                   int isReview) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        String defaultValue = "Empty";
        String tempKey = key +"_"+ type +"_"+ String.valueOf(subjectId) +"_"+ String.valueOf(isReview);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,true,
                    type,subjectId, activityTitle, isReview);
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
