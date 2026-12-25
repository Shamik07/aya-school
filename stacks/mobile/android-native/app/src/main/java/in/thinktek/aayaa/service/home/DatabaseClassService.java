package in.thinktek.aayaa.service.home;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.TEACHER_MY_CLASS;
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
import in.thinktek.aayaa.model.lists.home.teacherClass.ClassBirthdayListModel;
import in.thinktek.aayaa.model.lists.home.teacherClass.ClassMainObjectModel;
import in.thinktek.aayaa.model.lists.home.teacherClass.ClassObjectModel;
import in.thinktek.aayaa.model.lists.home.teacherClass.ClassRequestModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.ClassExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.ClassSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseClassService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseClassService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonClass" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + TEACHER_MY_CLASS;
    private static String url = URL_API + TEACHER_MY_CLASS;
    private static ClassMainObjectModel classMainObjectModel;
    private ClassObjectModel classObjectModel;
    private List<ClassBirthdayListModel> listOfClassBirthdayListModel;
    private List<ClassRequestModel> listOfClassRequestUnreadModel;
    private List<ClassRequestModel> listOfClassRequestReadModel;
    private ClassBirthdayListModel classBirthdayListModel;
    private ClassRequestModel classRequestUnreadModel;
    private ClassRequestModel classRequestReadModel;
    private List<ClassRequestModel> listOfClassLeaveApplicationUnreadModel;
    private List<ClassRequestModel> listOfClassLeaveApplicationReadModel;
    private ClassRequestModel classLeaveApplicationUnreadModel;
    private ClassRequestModel classLeaveApplicationReadModel;
    private int numberOfHeaders = 5;
    private static Boolean error = true;
    private String errorMessage;
    private ClassExpandableHeaderItem classExpandableHeaderItem;
    private ClassSubItem classSubItems;
    private static int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context){
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        classMainObjectModel = mGson.fromJson(response, ClassMainObjectModel.class);
                        error = classMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            General.saveResponse(response, key, context);
                            long timeRightNow = Calendar.getInstance().getTimeInMillis();
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putLong("api_call_time_" + key, timeRightNow);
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
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        classMainObjectModel = mGson.fromJson(response, ClassMainObjectModel.class);
                        error = classMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            
                            General.saveResponse(response, key, context);
                            long timeRightNow = Calendar.getInstance().getTimeInMillis();
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putLong("api_call_time_" + key, timeRightNow);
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
    public void createClassDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                    final Boolean updateDatabase,
                                    final Context context,
                                    final AppFlexibleAdapter appFlexibleAdapter,
                                    final View coordinatorLayout,
                                    final TextView textViewInstruct,
                                    final ImageView imageViewInstruct,
                                    Boolean isOnline,
                                    final AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        
        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + key, 0);
        Log.d(TAG, "cache lastApiCallTime " + String.valueOf(lastApiCallTime));

        long tempLastApiCallTime;
        if (timeRightNow != lastApiCallTime) {
            tempLastApiCallTime = lastApiCallTime + updateFrequency;
        } else {
            tempLastApiCallTime = timeRightNow - 1;
        }

        if (lastApiCallTime == 0) {
            Log.d(TAG, "lastApiCallTime == 0");
            showSavedDataMessage = false;
            performTheCall(swipeRefreshLayout, textViewInstruct,
                    imageViewInstruct, avLoadingIndicatorView,
                    context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    isOnline);
        } else {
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
                            isOnline);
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
                            swipeRefreshLayout, avLoadingIndicatorView,
                            updateDatabase);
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
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        avLoadingIndicatorView, updateDatabase);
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
                                Boolean isOnline) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, false);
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
                                    imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    avLoadingIndicatorView, updateDatabase);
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
                                coordinatorLayout, appFlexibleAdapter, false);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    avLoadingIndicatorView, updateDatabase);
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            classMainObjectModel = mGson.fromJson(response, ClassMainObjectModel.class);
            error = classMainObjectModel.isError();
            errorMessage = classMainObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if (!usingSavedResponse) {
                    
                    General.saveResponse(response, key, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + key, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            classObjectModel = classMainObjectModel.getClassObjectModel();
            if (classObjectModel != null) {
                Log.d(TAG, "JSON classObjectModel Response " + String.valueOf(response));

                if (listOfClassBirthdayListModel != null) {
                    listOfClassBirthdayListModel = null;
                }
                
                listOfClassBirthdayListModel = classObjectModel.getListOfClassBirthdayListModel();
                if (listOfClassBirthdayListModel != null) {
                    Log.d(TAG, "JSON listOfClassBirthdayListModel Response " + String.valueOf(listOfClassBirthdayListModel));
                    Log.d(TAG, "JSON listOfClassBirthdayListModel Size " + String.valueOf(listOfClassBirthdayListModel.size()));
                }

                if (listOfClassRequestUnreadModel != null) {
                    listOfClassRequestUnreadModel = null;
                }

                listOfClassRequestUnreadModel = classObjectModel.getListOfClassRequestUnreadModel();
                if (listOfClassRequestUnreadModel != null) {
                    Log.d(TAG, "JSON listOfClassRequestUnreadModel Response " + String.valueOf(listOfClassRequestUnreadModel));
                    Log.d(TAG, "JSON listOfClassRequestUnreadModel Size " + String.valueOf(listOfClassRequestUnreadModel.size()));
                }

                if (listOfClassRequestReadModel != null) {
                    listOfClassRequestReadModel = null;
                }

                listOfClassRequestReadModel = classObjectModel.getListOfClassRequestReadModel();
                if (listOfClassRequestReadModel != null) {
                    Log.d(TAG, "JSON listOfClassRequestReadModel Response " + String.valueOf(listOfClassRequestReadModel));
                    Log.d(TAG, "JSON listOfClassRequestReadModel Size " + String.valueOf(listOfClassRequestReadModel.size()));
                }

                if (listOfClassLeaveApplicationUnreadModel != null) {
                    listOfClassLeaveApplicationUnreadModel = null;
                }

                listOfClassLeaveApplicationUnreadModel = classObjectModel.getListOfClassUnreadLeaveApplicationModel();
                if (listOfClassLeaveApplicationUnreadModel != null) {
                    Log.d(TAG, "JSON listOfClassLeaveApplicationUnreadModel Response " + String.valueOf(listOfClassLeaveApplicationUnreadModel));
                    Log.d(TAG, "JSON listOfClassLeaveApplicationUnreadModel Size " + String.valueOf(listOfClassLeaveApplicationUnreadModel.size()));
                }

                if (listOfClassLeaveApplicationReadModel != null) {
                    listOfClassLeaveApplicationReadModel = null;
                }

                listOfClassLeaveApplicationReadModel = classObjectModel.getListOfClassReadLeaveApplicationModel();
                if (listOfClassLeaveApplicationReadModel != null) {
                    Log.d(TAG, "JSON listOfClassLeaveApplicationReadModel Response " + String.valueOf(listOfClassLeaveApplicationReadModel));
                    Log.d(TAG, "JSON listOfClassLeaveApplicationReadModel Size " + String.valueOf(listOfClassLeaveApplicationReadModel.size()));
                }
            } else {
                if (error == null) {
                    error = true;
                }

                if (updateDatabase) {
                    setSnackbar(coordinatorLayout,"There was a problem communicating with " +
                            APP_NAME + "'s server. Please try again", "warning");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                }
            }
        } else {
            if (error == null) {
                error = true;
            }

            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                            APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            }
        }

        if (!error) {
            if (classObjectModel != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1:
                            if(listOfClassBirthdayListModel != null){
                                int listSize = listOfClassBirthdayListModel.size();
                                int iterator = 0;
                                if (listSize > 0) {
                                    classExpandableHeaderItem = new ClassExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        classBirthdayListModel = listOfClassBirthdayListModel.get(j);
                                        classSubItems = new ClassSubItem(classExpandableHeaderItem.getId() + "-SB" + j);
                                        classSubItems.setClassRootLayout(View.VISIBLE);
                                        classSubItems.setStudentId(classBirthdayListModel.getStudentId());
                                        classSubItems.setStudentName(classBirthdayListModel.getStudentName());
                                        classSubItems.setStudentHasImage(classBirthdayListModel.getStudentHasImage());
                                        classSubItems.setStudentImageLink(classBirthdayListModel.getStudentImageLink());
                                        classSubItems.setStudentAbb(classBirthdayListModel.getStudentAbb());
                                        classSubItems.setRollNumber(classBirthdayListModel.getRollNumber());
                                        classSubItems.setUserSubAccountType(classBirthdayListModel.getUserSubAccountType());
                                        classSubItems.setClassHeaderType("Birthdays");
                                        classSubItems.setHeader(classExpandableHeaderItem);
                                        classExpandableHeaderItem.addClassSubItem(classSubItems);
                                        iterator++;
                                    }
                                    if (iterator > 0) {
                                        classExpandableHeaderItem.setClassHeaderType("Birthdays");
                                        mItems.add(classExpandableHeaderItem);
                                    }
                                }
                            }
                        break;

                        case 2:
                            if (listOfClassRequestUnreadModel != null) {
                                int listSize = listOfClassRequestUnreadModel.size();
                                int iterator = 0;
                                if (listSize > 0) {
                                    classExpandableHeaderItem = new ClassExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        classRequestUnreadModel = listOfClassRequestUnreadModel.get(j);
                                        classSubItems = new ClassSubItem(classExpandableHeaderItem.getId() + "-SB" + j);
                                        classSubItems.setClassRootLayout(View.VISIBLE);
                                        classSubItems.setRequestClassTeacherId(classRequestUnreadModel.getRequestClassTeacherId());
                                        classSubItems.setRequestTitle(classRequestUnreadModel.getRequestTitle());
                                        classSubItems.setRequestDescription(classRequestUnreadModel.getRequestDescription());
                                        classSubItems.setCreatedByUserName(classRequestUnreadModel.getCreatedByUserName());
                                        classSubItems.setCreatedByUserHasImage(classRequestUnreadModel.getCreatedByUserHasImage());
                                        classSubItems.setCreatedByUserAbb(classRequestUnreadModel.getCreatedByUserAbb());
                                        classSubItems.setCreatedByUserImageLink(classRequestUnreadModel.getCreatedByUserImageLink());
                                        classSubItems.setCreatedByUserSubAccountType(classRequestUnreadModel.getCreatedByUserSubAccountType());
                                        classSubItems.setDateCreated(classRequestUnreadModel.getDateCreated());
                                        classSubItems.setDateCreatedTimeStamp(classRequestUnreadModel.getDateCreatedTimeStamp());
                                        classSubItems.setIsOnline(classRequestUnreadModel.getIsOnline());
                                        classSubItems.setClassHeaderType("Open requests");
                                        classSubItems.setIsReplied(0);
                                        classSubItems.setHeader(classExpandableHeaderItem);
                                        classExpandableHeaderItem.addClassSubItem(classSubItems);

                                        Log.d(TAG, "Reached getReplyTitle " +classRequestUnreadModel.getRequestTitle());

                                        iterator++;
                                    }
                                    if (iterator > 0) {
                                        classExpandableHeaderItem.setClassHeaderType("Open requests");
                                        mItems.add(classExpandableHeaderItem);
                                    }
                                }
                            }
                        break;

                        case 3:
                            if (listOfClassRequestReadModel != null) {
                                int listSize = listOfClassRequestReadModel.size();
                                int iterator = 0;
                                if (listSize > 0) {
                                    classExpandableHeaderItem = new ClassExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        classRequestReadModel = listOfClassRequestReadModel.get(j);
                                        classSubItems = new ClassSubItem(classExpandableHeaderItem.getId() + "-SB" + j);
                                        classSubItems.setClassRootLayout(View.VISIBLE);
                                        classSubItems.setRequestClassTeacherId(classRequestReadModel.getRequestClassTeacherId());
                                        classSubItems.setRequestTitle(classRequestReadModel.getRequestTitle());
                                        classSubItems.setRequestDescription(classRequestReadModel.getRequestDescription());
                                        classSubItems.setCreatedByUserName(classRequestReadModel.getCreatedByUserName());
                                        classSubItems.setCreatedByUserHasImage(classRequestReadModel.getCreatedByUserHasImage());
                                        classSubItems.setCreatedByUserAbb(classRequestReadModel.getCreatedByUserAbb());
                                        classSubItems.setCreatedByUserImageLink(classRequestReadModel.getCreatedByUserImageLink());
                                        classSubItems.setCreatedByUserSubAccountType(classRequestReadModel.getCreatedByUserSubAccountType());
                                        classSubItems.setDateCreated(classRequestReadModel.getDateCreated());
                                        classSubItems.setDateCreatedTimeStamp(classRequestReadModel.getDateCreatedTimeStamp());
                                        classSubItems.setIsApproved(classRequestReadModel.getIsApproved());
                                        classSubItems.setReplyTitle(classRequestReadModel.getReplyTitle());
                                        classSubItems.setDateReplied(classRequestReadModel.getDateReplied());
                                        classSubItems.setIsOnline(classRequestReadModel.getIsOnline());
                                        classSubItems.setClassHeaderType("Closed requests");
                                        classSubItems.setIsReplied(1);
                                        classSubItems.setHeader(classExpandableHeaderItem);
                                        classExpandableHeaderItem.addClassSubItem(classSubItems);
                                        iterator++;
                                    }
                                    if (iterator > 0) {
                                        classExpandableHeaderItem.setClassHeaderType("Closed requests");
                                        mItems.add(classExpandableHeaderItem);
                                    }
                                }
                            }
                        break;

                        case 4:
                            if (listOfClassLeaveApplicationUnreadModel != null) {
                                int listSize = listOfClassLeaveApplicationUnreadModel.size();
                                int iterator = 0;
                                if (listSize > 0) {
                                    classExpandableHeaderItem = new ClassExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        classLeaveApplicationUnreadModel = listOfClassLeaveApplicationUnreadModel.get(j);
                                        classSubItems = new ClassSubItem(classExpandableHeaderItem.getId() + "-SB" + j);
                                        classSubItems.setClassRootLayout(View.VISIBLE);
                                        classSubItems.setRequestClassTeacherId(classLeaveApplicationUnreadModel.getRequestClassTeacherId());
                                        classSubItems.setRequestTitle(classLeaveApplicationUnreadModel.getRequestTitle());
                                        classSubItems.setRequestDescription(classLeaveApplicationUnreadModel.getRequestDescription());
                                        classSubItems.setCreatedByUserName(classLeaveApplicationUnreadModel.getCreatedByUserName());
                                        classSubItems.setCreatedByUserHasImage(classLeaveApplicationUnreadModel.getCreatedByUserHasImage());
                                        classSubItems.setCreatedByUserAbb(classLeaveApplicationUnreadModel.getCreatedByUserAbb());
                                        classSubItems.setCreatedByUserImageLink(classLeaveApplicationUnreadModel.getCreatedByUserImageLink());
                                        classSubItems.setCreatedByUserSubAccountType(classLeaveApplicationUnreadModel.getCreatedByUserSubAccountType());
                                        classSubItems.setDateCreated(classLeaveApplicationUnreadModel.getDateCreated());
                                        classSubItems.setDateCreatedTimeStamp(classLeaveApplicationUnreadModel.getDateCreatedTimeStamp());
                                        classSubItems.setNumberOfDays(classLeaveApplicationUnreadModel.getNumberOfDays());
                                        classSubItems.setStartDate(classLeaveApplicationUnreadModel.getStartDate());
                                        classSubItems.setEndDate(classLeaveApplicationUnreadModel.getEndDate());
                                        classSubItems.setIsOnline(classLeaveApplicationUnreadModel.getIsOnline());
                                        classSubItems.setClassHeaderType("Open leave applications");
                                        classSubItems.setIsReplied(0);
                                        classSubItems.setHeader(classExpandableHeaderItem);
                                        classExpandableHeaderItem.addClassSubItem(classSubItems);
                                        iterator++;
                                    }
                                    if (iterator > 0) {
                                        classExpandableHeaderItem.setClassHeaderType("Open leave applications");
                                        mItems.add(classExpandableHeaderItem);
                                    }
                                }
                            }
                        break;

                        case 5: 
                            if (listOfClassLeaveApplicationReadModel != null) {
                            int listSize = listOfClassLeaveApplicationReadModel.size();
                            int iterator = 0;
                            if (listSize > 0) {
                                classExpandableHeaderItem = new ClassExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    classLeaveApplicationReadModel = listOfClassLeaveApplicationReadModel.get(j);
                                    classSubItems = new ClassSubItem(classExpandableHeaderItem.getId() + "-SB" + j);
                                    classSubItems.setClassRootLayout(View.VISIBLE);
                                    classSubItems.setRequestClassTeacherId(classLeaveApplicationReadModel.getRequestClassTeacherId());
                                    classSubItems.setRequestTitle(classLeaveApplicationReadModel.getRequestTitle());
                                    classSubItems.setRequestDescription(classLeaveApplicationReadModel.getRequestDescription());
                                    classSubItems.setCreatedByUserName(classLeaveApplicationReadModel.getCreatedByUserName());
                                    classSubItems.setCreatedByUserHasImage(classLeaveApplicationReadModel.getCreatedByUserHasImage());
                                    classSubItems.setCreatedByUserAbb(classLeaveApplicationReadModel.getCreatedByUserAbb());
                                    classSubItems.setCreatedByUserImageLink(classLeaveApplicationReadModel.getCreatedByUserImageLink());
                                    classSubItems.setCreatedByUserSubAccountType(classLeaveApplicationReadModel.getCreatedByUserSubAccountType());
                                    classSubItems.setDateCreated(classLeaveApplicationReadModel.getDateCreated());
                                    classSubItems.setDateCreatedTimeStamp(classLeaveApplicationReadModel.getDateCreatedTimeStamp());
                                    classSubItems.setNumberOfDays(classLeaveApplicationReadModel.getNumberOfDays());
                                    classSubItems.setStartDate(classLeaveApplicationReadModel.getStartDate());
                                    classSubItems.setEndDate(classLeaveApplicationReadModel.getEndDate());
                                    classSubItems.setIsApproved(classLeaveApplicationReadModel.getIsApproved());
                                    classSubItems.setReplyTitle(classLeaveApplicationReadModel.getReplyTitle());
                                    classSubItems.setDateReplied(classLeaveApplicationReadModel.getDateReplied());
                                    classSubItems.setIsOnline(classLeaveApplicationReadModel.getIsOnline());
                                    classSubItems.setClassHeaderType("Closed leave applications");
                                    classSubItems.setIsReplied(1);
                                    classSubItems.setHeader(classExpandableHeaderItem);
                                    classExpandableHeaderItem.addClassSubItem(classSubItems);
                                    iterator++;
                                }
                                if (iterator > 0) {
                                    classExpandableHeaderItem.setClassHeaderType("Closed leave applications");
                                    mItems.add(classExpandableHeaderItem);
                                }
                            }
                        }
                        break;
                    }
                }

                appFlexibleAdapter.updateDataSet(mItems, true);

                if(mItems.size() == 0){
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No class requests for now.");

                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }
            } else {
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                avLoadingIndicatorView, updateDatabase);
                        Log.d(TAG, "Reached here 12 ");
                    }
                }
            }
        } else {
            if(!usingSavedResponse){
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                        imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        avLoadingIndicatorView, updateDatabase);
                Log.d(TAG, "Reached here 12 ");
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
                                   Boolean updateDatabase) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        
        String response = sharedPreferences.getString(key, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true);
        } else {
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
