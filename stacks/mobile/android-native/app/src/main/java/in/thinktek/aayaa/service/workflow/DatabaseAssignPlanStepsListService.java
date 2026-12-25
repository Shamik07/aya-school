package in.thinktek.aayaa.service.workflow;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_LIST_OF_STEPS_ASSIGN;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_LIST_OF_STEPS_PLAN;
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
import in.thinktek.aayaa.model.lists.workflow.AssignPlanStepsListModel;
import in.thinktek.aayaa.model.lists.workflow.AssignPlanStepsListObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.workflow.AssignPlanStepsListExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.workflow.AssignPlanStepsListSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAssignPlanStepsListService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseAssignPlanStepsListService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();

    private static String key_1 = "jsonAssignPlanStepsList"+"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + PLAN_LIST_OF_STEPS_PLAN;
    private static String url_1 = URL_API + PLAN_LIST_OF_STEPS_PLAN;

    private static String key_2 = "jsonAssignPlanStepsList" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + ASSIGN_LIST_OF_STEPS_ASSIGN;
    private static String url_2 = URL_API + ASSIGN_LIST_OF_STEPS_ASSIGN;

    private static AssignPlanStepsListObjectModel assignPlanStepsListObjectModel;
    private static List<AssignPlanStepsListModel> listOfAssignPlanStepsListModel;
    private AssignPlanStepsListModel assignPlanStepsListModel;
    private AssignPlanStepsListExpandableHeaderItem assignPlanStepsListExpandableHeaderItem;
    private AssignPlanStepsListSubItem assignPlanStepsListSubItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;
    private static int selectId = 0;
    private static int isPlan = 1;
    private int numberOfHeaders = 2; // Completed Pending

    public DatabaseAssignPlanStepsListService() {
    }
    
	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context) {
        String url = "";
        if(isPlan > 0){
            url = url_1;
            Log.d(TAG, "Initialized url " + url_1);
        }else{
            url = url_2;
            Log.d(TAG, "Initialized url " + url_2);
        }

        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        assignPlanStepsListObjectModel = mGson.fromJson(response, AssignPlanStepsListObjectModel.class);
                        error = assignPlanStepsListObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = "";
                            if(isPlan > 0){
                                tempKey = key_1  + "_" + String.valueOf(selectId);
                            }else{
                                tempKey = key_2  + "_" + String.valueOf(selectId);
                            }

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

                    if(isPlan > 0){
                        params.put("plan_id", String.valueOf(selectId));
                        Log.d(TAG, "plan_id " + String.valueOf(selectId));
                    }else{
                        params.put("assign_task_id", String.valueOf(selectId));
                        Log.d(TAG, "assign_task_id " + String.valueOf(selectId));
                    }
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
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        assignPlanStepsListObjectModel = mGson.fromJson(response, AssignPlanStepsListObjectModel.class);
                        error = assignPlanStepsListObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = "";
                            if(isPlan > 0){
                                tempKey = key_1  + "_" + String.valueOf(selectId);
                            }else{
                                tempKey = key_2  + "_" + String.valueOf(selectId);
                            }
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

                    if(isPlan > 0){
                        params.put("plan_id", String.valueOf(selectId));
                        Log.d(TAG, "plan_id " + String.valueOf(selectId));
                    }else{
                        params.put("assign_task_id", String.valueOf(selectId));
                        Log.d(TAG, "assign_task_id " + String.valueOf(selectId));
                    }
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
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createAssignPlanStepsListDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                          final Boolean updateDatabase,
                                                          final Context context,
                                                          final AppFlexibleAdapter appFlexibleAdapter,
                                                          final View coordinatorLayout,
                                                          final TextView textViewInstruct,
                                                          final ImageView imageViewInstruct,
                                                          Boolean isOnline,
                                                          final AVLoadingIndicatorView avLoadingIndicatorView,
                                                          final int selectId,
                                                          final int isPlan,
                                                          final int currentUserIsCreator) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = "";
        if(isPlan > 0){
            tempKey = key_1  + "_" + String.valueOf(selectId);
        }else{
            tempKey = key_2  + "_" + String.valueOf(selectId);
        }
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
                    isOnline, selectId, isPlan,currentUserIsCreator);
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
                            isOnline, selectId, isPlan,currentUserIsCreator);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout,updateDatabase,avLoadingIndicatorView,
                            selectId, isPlan,currentUserIsCreator);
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
                        imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,
                        selectId, isPlan,currentUserIsCreator);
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
                                final int selectId,
                                final int isPlan,
                                final int currentUserIsCreator) {
        if (isOnline) {
            String url = "";
            if(isPlan > 0){
                url = url_1;
                Log.d(TAG, "Initialized url " + url_1);
            }else{
                url = url_2;
                Log.d(TAG, "Initialized url " + url_2);
            }

            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,
                                selectId, isPlan, currentUserIsCreator);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    selectId, isPlan, currentUserIsCreator);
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

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        if(isPlan > 0){
                            params.put("plan_id", String.valueOf(selectId));
                            Log.d(TAG, "plan_id " + String.valueOf(selectId));
                        }else{
                            params.put("assign_task_id", String.valueOf(selectId));
                            Log.d(TAG, "assign_task_id " + String.valueOf(selectId));
                        }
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
                                coordinatorLayout, appFlexibleAdapter, false,
                                selectId, isPlan, currentUserIsCreator);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    selectId, isPlan, currentUserIsCreator);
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

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        if(isPlan > 0){
                            params.put("plan_id", String.valueOf(selectId));
                            Log.d(TAG, "plan_id " + String.valueOf(selectId));
                        }else{
                            params.put("assign_task_id", String.valueOf(selectId));
                            Log.d(TAG, "assign_task_id " + String.valueOf(selectId));
                        }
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
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        selectId, isPlan, currentUserIsCreator);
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
                                int selectId,
                                int isPlan,
                                int currentUserIsCreator) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            assignPlanStepsListObjectModel = mGson.fromJson(response, AssignPlanStepsListObjectModel.class);
            error = assignPlanStepsListObjectModel.isError();
            errorMessage = assignPlanStepsListObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = "";
                    if(isPlan > 0){
                        tempKey = key_1  + "_" + String.valueOf(selectId);
                    }else{
                        tempKey = key_2  + "_" + String.valueOf(selectId);
                    }
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            if (assignPlanStepsListObjectModel != null) {
                Log.d(TAG, "JSON AssignPlanStepsListObjectModel Response " + String.valueOf(response));

                listOfAssignPlanStepsListModel = assignPlanStepsListObjectModel.getListOfAssignPlanStepsListModel();
                if (listOfAssignPlanStepsListModel != null) {
                    Log.d(TAG, "JSON listOfAssignPlanStepsListModel Response " + String.valueOf(listOfAssignPlanStepsListModel));
                    Log.d(TAG, "JSON listOfAssignPlanStepsListModel Size " + String.valueOf(listOfAssignPlanStepsListModel.size()));
                } else {
                    error = true;
                }
            }
        } else {
            if (error == null) {
                error = true;
            }

            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME +
                            "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            }
        }

        if (!error) {
            if (listOfAssignPlanStepsListModel != null) {
                int listSize = listOfAssignPlanStepsListModel.size();
                Log.d(TAG, "listOfAssignPlanStepsListModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                int iterator = 0;
                                assignPlanStepsListExpandableHeaderItem = new AssignPlanStepsListExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    assignPlanStepsListModel = listOfAssignPlanStepsListModel.get(j);
                                    if (assignPlanStepsListModel.getIsStepCompleted() == 0) {
                                        assignPlanStepsListSubItem = new AssignPlanStepsListSubItem(assignPlanStepsListExpandableHeaderItem.getId() + "-SB" + j);
                                        assignPlanStepsListSubItem.setRootLayout(View.VISIBLE);
                                        assignPlanStepsListSubItem.setAssignPlanStepsId(assignPlanStepsListModel.getAssignPlanStepsId());
                                        assignPlanStepsListSubItem.setStepTitle(assignPlanStepsListModel.getStepTitle());
                                        assignPlanStepsListSubItem.setStepNumber(assignPlanStepsListModel.getStepNumber());
                                        assignPlanStepsListSubItem.setIsStepCompleted(assignPlanStepsListModel.getIsStepCompleted());
                                        assignPlanStepsListSubItem.setIsCreator(assignPlanStepsListModel.getIsCreator());
                                        assignPlanStepsListSubItem.setCreatedByUserPrimeId(assignPlanStepsListModel.getCreatedByUserPrimeId());
                                        assignPlanStepsListSubItem.setCreatedByUserAccountId(assignPlanStepsListModel.getCreatedByUserAccountId());
                                        assignPlanStepsListSubItem.setCreatedByUserSubAccountType(assignPlanStepsListModel.getCreatedByUserSubAccountType());
                                        assignPlanStepsListSubItem.setDateCreated(assignPlanStepsListModel.getDateCreated());
                                        assignPlanStepsListSubItem.setDateCreatedTag(assignPlanStepsListModel.getDateCreatedTag());
                                        assignPlanStepsListSubItem.setCreatedByUserName(assignPlanStepsListModel.getCreatedByUserName());
                                        assignPlanStepsListSubItem.setCreatedByUserHasImage(assignPlanStepsListModel.getCreatedByUserHasImage());
                                        assignPlanStepsListSubItem.setCreatedByUserImageLink(assignPlanStepsListModel.getCreatedByUserImageLink());
                                        assignPlanStepsListSubItem.setCreatedByUserAbb(assignPlanStepsListModel.getCreatedByUserAbb());
                                        assignPlanStepsListSubItem.setCompletedByUserPrimeId(assignPlanStepsListModel.getCompletedByUserPrimeId());
                                        assignPlanStepsListSubItem.setCompletedByUserAccountId(assignPlanStepsListModel.getCompletedByUserAccountId());
                                        assignPlanStepsListSubItem.setCompletedByUserSubAccountType(assignPlanStepsListModel.getCompletedByUserSubAccountType());
                                        assignPlanStepsListSubItem.setDateCompleted(assignPlanStepsListModel.getDateCompleted());
                                        assignPlanStepsListSubItem.setDateCompletedTag(assignPlanStepsListModel.getDateCompletedTag());
                                        assignPlanStepsListSubItem.setCompletedByUserName(assignPlanStepsListModel.getCompletedByUserName());
                                        assignPlanStepsListSubItem.setCompletedByUserHasImage(assignPlanStepsListModel.getCompletedByUserHasImage());
                                        assignPlanStepsListSubItem.setCompletedByUserImageLink(assignPlanStepsListModel.getCompletedByUserImageLink());
                                        assignPlanStepsListSubItem.setCompletedByUserAbb(assignPlanStepsListModel.getCompletedByUserAbb());
                                        assignPlanStepsListSubItem.setIsPlan(isPlan);
                                        assignPlanStepsListSubItem.setCoordinatorLayout(coordinatorLayout);
                                        assignPlanStepsListSubItem.setAssignPlanId(selectId);
                                        assignPlanStepsListSubItem.setHeader(assignPlanStepsListExpandableHeaderItem);
                                        assignPlanStepsListExpandableHeaderItem.addAssignPlanStepsListSubItem(assignPlanStepsListSubItem);
                                        iterator++;
                                    }
                                }
                                if (iterator == 0) {
                                    /*Do nothing*/
                                } else {
                                    assignPlanStepsListExpandableHeaderItem.setHeaderTitle("Pending");
                                    mItems.add(assignPlanStepsListExpandableHeaderItem);
                                }
                            }break;

                            case 2: {
                                int iterator = 0;
                                assignPlanStepsListExpandableHeaderItem = new AssignPlanStepsListExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    assignPlanStepsListModel = listOfAssignPlanStepsListModel.get(j);
                                    if (assignPlanStepsListModel.getIsStepCompleted() == 1) {
                                        assignPlanStepsListSubItem = new AssignPlanStepsListSubItem(assignPlanStepsListExpandableHeaderItem.getId() + "-SB" + j);
                                        assignPlanStepsListSubItem.setRootLayout(View.VISIBLE);
                                        assignPlanStepsListSubItem.setAssignPlanStepsId(assignPlanStepsListModel.getAssignPlanStepsId());
                                        assignPlanStepsListSubItem.setStepTitle(assignPlanStepsListModel.getStepTitle());
                                        assignPlanStepsListSubItem.setStepNumber(assignPlanStepsListModel.getStepNumber());
                                        assignPlanStepsListSubItem.setIsStepCompleted(assignPlanStepsListModel.getIsStepCompleted());
                                        assignPlanStepsListSubItem.setIsCreator(assignPlanStepsListModel.getIsCreator());
                                        assignPlanStepsListSubItem.setCreatedByUserPrimeId(assignPlanStepsListModel.getCreatedByUserPrimeId());
                                        assignPlanStepsListSubItem.setCreatedByUserAccountId(assignPlanStepsListModel.getCreatedByUserAccountId());
                                        assignPlanStepsListSubItem.setCreatedByUserSubAccountType(assignPlanStepsListModel.getCreatedByUserSubAccountType());
                                        assignPlanStepsListSubItem.setDateCreated(assignPlanStepsListModel.getDateCreated());
                                        assignPlanStepsListSubItem.setDateCreatedTag(assignPlanStepsListModel.getDateCreatedTag());
                                        assignPlanStepsListSubItem.setCreatedByUserName(assignPlanStepsListModel.getCreatedByUserName());
                                        assignPlanStepsListSubItem.setCreatedByUserHasImage(assignPlanStepsListModel.getCreatedByUserHasImage());
                                        assignPlanStepsListSubItem.setCreatedByUserImageLink(assignPlanStepsListModel.getCreatedByUserImageLink());
                                        assignPlanStepsListSubItem.setCreatedByUserAbb(assignPlanStepsListModel.getCreatedByUserAbb());
                                        assignPlanStepsListSubItem.setCompletedByUserPrimeId(assignPlanStepsListModel.getCompletedByUserPrimeId());
                                        assignPlanStepsListSubItem.setCompletedByUserAccountId(assignPlanStepsListModel.getCompletedByUserAccountId());
                                        assignPlanStepsListSubItem.setCompletedByUserSubAccountType(assignPlanStepsListModel.getCompletedByUserSubAccountType());
                                        assignPlanStepsListSubItem.setDateCompleted(assignPlanStepsListModel.getDateCompleted());
                                        assignPlanStepsListSubItem.setDateCompletedTag(assignPlanStepsListModel.getDateCompletedTag());
                                        assignPlanStepsListSubItem.setCompletedByUserName(assignPlanStepsListModel.getCompletedByUserName());
                                        assignPlanStepsListSubItem.setCompletedByUserHasImage(assignPlanStepsListModel.getCompletedByUserHasImage());
                                        assignPlanStepsListSubItem.setCompletedByUserImageLink(assignPlanStepsListModel.getCompletedByUserImageLink());
                                        assignPlanStepsListSubItem.setCompletedByUserAbb(assignPlanStepsListModel.getCompletedByUserAbb());
                                        assignPlanStepsListSubItem.setIsPlan(isPlan);
                                        assignPlanStepsListSubItem.setCoordinatorLayout(coordinatorLayout);
                                        assignPlanStepsListSubItem.setAssignPlanId(selectId);
                                        assignPlanStepsListSubItem.setHeader(assignPlanStepsListExpandableHeaderItem);
                                        assignPlanStepsListExpandableHeaderItem.addAssignPlanStepsListSubItem(assignPlanStepsListSubItem);
                                        iterator++;
                                    }
                                }
                                if (iterator == 0) {
                                    /*Do nothing*/
                                } else {
                                    assignPlanStepsListExpandableHeaderItem.setHeaderTitle("Completed");
                                    mItems.add(assignPlanStepsListExpandableHeaderItem);
                                }
                            }break;
                        }
                    }

                    
                    appFlexibleAdapter.updateDataSet(mItems, true);

                    if(mItems.isEmpty()){
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if(isPlan > 0){
                            textViewInstruct.setText("No steps found."+"\n"+"Press the add button to add a step");
                        }else if(currentUserIsCreator > 0){
                            textViewInstruct.setText("No steps found."+"\n"+"Press the add button to add a step");
                        }else{
                            textViewInstruct.setText("No steps found.");
                        }
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }else{
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(isPlan > 0){
                        textViewInstruct.setText("No steps found."+"\n"+"Press the add button to add a step");
                    }else if(currentUserIsCreator > 0){
                        textViewInstruct.setText("No steps found."+"\n"+"Press the add button to add a step");
                    }else{
                        textViewInstruct.setText("No steps found.");
                    }
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }
            }else{
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                                APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if(!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                                selectId, isPlan, currentUserIsCreator);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }else{
                        if (showSavedDataMessage) {
                            setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                                    APP_NAME + "'s server. Please try again", "warning");
                        }
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.VISIBLE);
                        General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                    }
                }
            }
        } else {
            if(!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        selectId, isPlan, currentUserIsCreator);
                Log.d(TAG, "errorMessage " + errorMessage);
            }else{
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                            APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            }
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   int selectId,
                                   int isPlan,
                                   int currentUserIsCreator){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = "";
        if(isPlan > 0){
            tempKey = key_1  + "_" + String.valueOf(selectId);
        }else{
            tempKey = key_2  + "_" + String.valueOf(selectId);
        }

        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    selectId, isPlan, currentUserIsCreator);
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
