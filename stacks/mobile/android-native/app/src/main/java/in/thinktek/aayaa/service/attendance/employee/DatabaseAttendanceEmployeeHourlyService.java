package in.thinktek.aayaa.service.attendance.employee;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_LIST_OF_PERIOD_HOURLY_ATTENDANCE;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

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
import in.thinktek.aayaa.model.lists.attendance.AttendanceEmployeeHourlyMainObjectModel;
import in.thinktek.aayaa.model.lists.attendance.AttendanceEmployeeHourlyModel;
import in.thinktek.aayaa.model.lists.attendance.AttendanceEmployeeHourlyObjectModel;
import in.thinktek.aayaa.model.lists.attendance.HolidaySingleModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.attendance.LectureAttendanceExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.attendance.LectureAttendanceSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAttendanceEmployeeHourlyService {
    private static SharedPreferences sharedPreferences;
    private static String userId, type = "employees";
    public static final String TAG = DatabaseAttendanceEmployeeHourlyService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonEmployeeHourlyTakeAttendance" + userId +
            String.valueOf(USER_PRIME_ID)+ USER_SUB_ACCOUNT_TYPE + ATTENDANCE_LIST_OF_PERIOD_HOURLY_ATTENDANCE;
    private static String url = URL_API + ATTENDANCE_LIST_OF_PERIOD_HOURLY_ATTENDANCE;
    private static AttendanceEmployeeHourlyMainObjectModel attendanceEmployeeHourlyMainObjectModel;
    private static AttendanceEmployeeHourlyObjectModel attendanceEmployeeHourlyObjectModel;
    private static HolidaySingleModel holidaySingleModel;
    private List<AttendanceEmployeeHourlyModel> listOfAttendanceEmployeeHourlyModel;
    private AttendanceEmployeeHourlyModel attendanceEmployeeHourlyModel;
    private LectureAttendanceExpandableHeaderItem lectureAttendanceExpandableHeaderItem;
    private LectureAttendanceSubItem lectureAttendanceSubItems;
    int numberOfHeaders = 3; /*Current Today and Previous*/
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;

    private static int updateFrequency = 10000; // 10 sec
    private boolean showSavedDataMessage = false;

    public DatabaseAttendanceEmployeeHourlyService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    public static void initializeAttendanceEmployeeHourlyDatabase(final Context context) {
        boolean isOnline;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        Log.d(TAG, "Initialized url " + url);
        isOnline = General.isOnline();

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + type;
        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + tempKey, 0);
        Log.d(TAG, "cache lastApiCallTime " + String.valueOf(lastApiCallTime));

        long tempLastApiCallTime;
        if (timeRightNow != lastApiCallTime) {
            tempLastApiCallTime = lastApiCallTime + updateFrequency;
        } else {
            tempLastApiCallTime = timeRightNow - 1;
        }

        if (isOnline) {
            if(lastApiCallTime == 0){
                performInitialCall(context);
            }else{
                Log.d(TAG, "cache tempLastApiCallTime " + String.valueOf(tempLastApiCallTime));
                if (timeRightNow != lastApiCallTime) {
                    Log.d(TAG, "New response called");
                    if (timeRightNow > tempLastApiCallTime) {
                        Log.d(TAG, "timeRightNow > tempLastApiCallTime");
                        performInitialCall(context);
                    } else {
                        /*Cache*/
                        Log.d(TAG, "Using cache 1");
                    }
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 2");

                }
            }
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
                        attendanceEmployeeHourlyMainObjectModel = mGson.fromJson(response, AttendanceEmployeeHourlyMainObjectModel.class);
                        error = attendanceEmployeeHourlyMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key + type;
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
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        attendanceEmployeeHourlyMainObjectModel = mGson.fromJson(response, AttendanceEmployeeHourlyMainObjectModel.class);
                        error = attendanceEmployeeHourlyMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            String tempKey = key + type;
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
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createAttendanceEmployeeHourlyDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                       final Boolean updateDatabase,
                                                       final Context context,
                                                       final AppFlexibleAdapter appFlexibleAdapter,
                                                       final View coordinatorLayout,
                                                       final TextView textViewInstruct,
                                                       final ImageView imageViewInstruct,
                                                       Boolean isOnline,
                                                       final AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.notifyDataSetChanged();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + type;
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
                    isOnline, type);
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
                            isOnline, type);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, type,
                            swipeRefreshLayout,updateDatabase,avLoadingIndicatorView);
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
                        imageViewInstruct, textViewInstruct, type, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView);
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
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,type,false);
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
                                    imageViewInstruct, textViewInstruct, type, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView);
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
                        params.put("type", type);

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));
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
                                coordinatorLayout, appFlexibleAdapter, type,false);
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
                                    imageViewInstruct, textViewInstruct, type, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView);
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
                        params.put("type", type);

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));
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
                appFlexibleAdapter.notifyDataSetChanged();
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct, type,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
                                String type,
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            attendanceEmployeeHourlyMainObjectModel = mGson.fromJson(response, AttendanceEmployeeHourlyMainObjectModel.class);
            error = attendanceEmployeeHourlyMainObjectModel.isError();
            errorMessage = attendanceEmployeeHourlyMainObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key + type;
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (attendanceEmployeeHourlyMainObjectModel != null) {
                Log.d(TAG, "JSON AttendanceEmployeeHourlyMainObjectModel Response " + String.valueOf(response));

                attendanceEmployeeHourlyObjectModel = attendanceEmployeeHourlyMainObjectModel.getAttendanceEmployeeHourlyObjectModel();
                if (attendanceEmployeeHourlyObjectModel != null) {
                    listOfAttendanceEmployeeHourlyModel = attendanceEmployeeHourlyObjectModel.getListOfAttendanceEmployeeHourlyModel();
                    holidaySingleModel = attendanceEmployeeHourlyObjectModel.getHolidaySingleModel();

                    if (listOfAttendanceEmployeeHourlyModel != null) {
                        Log.d(TAG, "JSON ListAttendanceEmployeeHourlyModel Response " + String.valueOf(listOfAttendanceEmployeeHourlyModel));
                        Log.d(TAG, "JSON ListAttendanceEmployeeHourlyModel Size " + String.valueOf(listOfAttendanceEmployeeHourlyModel.size()));
                    }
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
            if (holidaySingleModel != null) {
                if (holidaySingleModel.getIsHoliday() > 0) {
                    numberOfHeaders = 2;
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                lectureAttendanceExpandableHeaderItem = new LectureAttendanceExpandableHeaderItem("EH" + i);
                                lectureAttendanceExpandableHeaderItem.setLectureAttendanceHeaderType("Today");
                                {
                                    if (holidaySingleModel != null) {
                                        if (holidaySingleModel.getIsHoliday() > 0) {
                                            lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                            lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                            lectureAttendanceSubItems.setIsHoliday(holidaySingleModel.getIsHoliday());
                                            lectureAttendanceSubItems.setHolidayId(holidaySingleModel.getHolidayId());
                                            lectureAttendanceSubItems.setHolidayTitle(holidaySingleModel.getHolidayTitle());
                                            lectureAttendanceSubItems.setHolidayDescription(holidaySingleModel.getHolidayDescription());
                                            lectureAttendanceSubItems.setHolidayHasImage(holidaySingleModel.getHolidayHasImage());
                                            lectureAttendanceSubItems.setHolidayImageLink(holidaySingleModel.getHolidayImageLink());
                                            lectureAttendanceSubItems.setHolidayIconHasImage(holidaySingleModel.getHolidayIconHasImage());
                                            lectureAttendanceSubItems.setHolidayIconImageLink(holidaySingleModel.getHolidayIconImageLink());
                                            lectureAttendanceSubItems.setHolidayIconAbb(holidaySingleModel.getHolidayIconAbb());
                                            lectureAttendanceSubItems.setHolidayFromDate(holidaySingleModel.getHolidayFromDate());
                                            lectureAttendanceSubItems.setHolidayToDate(holidaySingleModel.getHolidayToDate());
                                            lectureAttendanceSubItems.setHolidayNumberOfDays(holidaySingleModel.getHolidayNumberOfDays());
                                            lectureAttendanceSubItems.setNoAttendanceFound(false);
                                            lectureAttendanceSubItems.setForStudents(false);
                                            lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                            lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                        } else {
                                            lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                            lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                            lectureAttendanceSubItems.setIsHoliday(0);
                                            lectureAttendanceSubItems.setNoAttendanceFound(true);
                                            lectureAttendanceSubItems.setForStudents(false);
                                            lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                            lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                        }
                                    } else {
                                        lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                        lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                        lectureAttendanceSubItems.setIsHoliday(0);
                                        lectureAttendanceSubItems.setNoAttendanceFound(true);
                                        lectureAttendanceSubItems.setForStudents(false);
                                        lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                        lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                    }
                                }
                                mItems.add(lectureAttendanceExpandableHeaderItem);
                                appFlexibleAdapter.notifyItemInserted(i);
                            }break;

                            case 2: {
                                lectureAttendanceExpandableHeaderItem = new LectureAttendanceExpandableHeaderItem("EH" + i);
                                lectureAttendanceExpandableHeaderItem.setLectureAttendanceHeaderType("Previous");
                                {
                                    if (listOfAttendanceEmployeeHourlyModel != null) {
                                        int listSize = listOfAttendanceEmployeeHourlyModel.size();
                                        if (listSize > 0) {
                                            int iterator = 0;
                                            for (int j = 0; j < listSize; j++) {
                                                attendanceEmployeeHourlyModel = listOfAttendanceEmployeeHourlyModel.get(j);
                                                if (attendanceEmployeeHourlyModel.getIsToday() == 2) {
                                                    lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + j);
                                                    lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                    lectureAttendanceSubItems.setIsHoliday(0);
                                                    lectureAttendanceSubItems.setAttendanceLectureId(attendanceEmployeeHourlyModel.getEmployeeAttendanceHourlyId());
                                                    lectureAttendanceSubItems.setAttendanceTitle(attendanceEmployeeHourlyModel.getAttendanceTitle());
                                                    lectureAttendanceSubItems.setHourOfAttendance(attendanceEmployeeHourlyModel.getHourOfAttendance());
                                                    lectureAttendanceSubItems.setAttendanceTaken(attendanceEmployeeHourlyModel.getAttendanceTaken());
                                                    lectureAttendanceSubItems.setAttendanceTimeStart(attendanceEmployeeHourlyModel.getAttendanceTimeStart());
                                                    lectureAttendanceSubItems.setAttendanceTimeEnd(attendanceEmployeeHourlyModel.getAttendanceTimeEnd());
                                                    lectureAttendanceSubItems.setAttendanceTotal(attendanceEmployeeHourlyModel.getAttendanceTotal());
                                                    lectureAttendanceSubItems.setAttendancePresent(attendanceEmployeeHourlyModel.getAttendancePresent());
                                                    lectureAttendanceSubItems.setAttendanceAbsent(attendanceEmployeeHourlyModel.getAttendanceAbsent());
                                                    lectureAttendanceSubItems.setIsToday(attendanceEmployeeHourlyModel.getIsToday());
                                                    lectureAttendanceSubItems.setDateTag(attendanceEmployeeHourlyModel.getDateTag());
                                                    lectureAttendanceSubItems.setNoAttendanceFound(false);
                                                    lectureAttendanceSubItems.setForStudents(false);
                                                    lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                    lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                                    iterator++;
                                                }
                                            }
                                            if (iterator == 0) {
                                                lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                                lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                lectureAttendanceSubItems.setIsHoliday(0);
                                                lectureAttendanceSubItems.setNoAttendanceFound(true);
                                                lectureAttendanceSubItems.setForStudents(false);
                                                lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                            }
                                        } else {
                                            lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                            lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                            lectureAttendanceSubItems.setIsHoliday(0);
                                            lectureAttendanceSubItems.setNoAttendanceFound(true);
                                            lectureAttendanceSubItems.setForStudents(false);
                                            lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                            lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                        }

                                    } else {
                                        lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                        lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                        lectureAttendanceSubItems.setIsHoliday(0);
                                        lectureAttendanceSubItems.setNoAttendanceFound(true);
                                        lectureAttendanceSubItems.setForStudents(false);
                                        lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                        lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                    }
                                }
                                mItems.add(lectureAttendanceExpandableHeaderItem);
                                appFlexibleAdapter.notifyItemInserted(i);
                            }
                            break;

                            default: {
                                setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                            }
                            break;
                        }
                    }
                } else {
                    numberOfHeaders = 3;
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                lectureAttendanceExpandableHeaderItem = new LectureAttendanceExpandableHeaderItem("EH" + i);
                                lectureAttendanceExpandableHeaderItem.setLectureAttendanceHeaderType("Current");
                                {
                                    if (listOfAttendanceEmployeeHourlyModel != null) {
                                        int listSize = listOfAttendanceEmployeeHourlyModel.size();
                                        if (listSize > 0) {
                                            int iterator = 0;
                                            for (int j = 0; j < listSize; j++) {
                                                attendanceEmployeeHourlyModel = listOfAttendanceEmployeeHourlyModel.get(j);
                                                if (attendanceEmployeeHourlyModel.getIsToday() == 0) {
                                                    lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + j);
                                                    lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                    lectureAttendanceSubItems.setIsHoliday(0);
                                                    lectureAttendanceSubItems.setAttendanceLectureId(attendanceEmployeeHourlyModel.getEmployeeAttendanceHourlyId());
                                                    lectureAttendanceSubItems.setAttendanceTitle(attendanceEmployeeHourlyModel.getAttendanceTitle());
                                                    lectureAttendanceSubItems.setHourOfAttendance(attendanceEmployeeHourlyModel.getHourOfAttendance());
                                                    lectureAttendanceSubItems.setAttendanceTaken(attendanceEmployeeHourlyModel.getAttendanceTaken());
                                                    lectureAttendanceSubItems.setAttendanceTimeStart(attendanceEmployeeHourlyModel.getAttendanceTimeStart());
                                                    lectureAttendanceSubItems.setAttendanceTimeEnd(attendanceEmployeeHourlyModel.getAttendanceTimeEnd());
                                                    lectureAttendanceSubItems.setAttendanceTotal(attendanceEmployeeHourlyModel.getAttendanceTotal());
                                                    lectureAttendanceSubItems.setAttendancePresent(attendanceEmployeeHourlyModel.getAttendancePresent());
                                                    lectureAttendanceSubItems.setAttendanceAbsent(attendanceEmployeeHourlyModel.getAttendanceAbsent());
                                                    lectureAttendanceSubItems.setIsToday(attendanceEmployeeHourlyModel.getIsToday());
                                                    lectureAttendanceSubItems.setDateTag(attendanceEmployeeHourlyModel.getDateTag());
                                                    lectureAttendanceSubItems.setNoAttendanceFound(false);
                                                    lectureAttendanceSubItems.setForStudents(false);
                                                    lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                    lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                                    iterator++;
                                                }
                                            }
                                            if (iterator == 0) {
                                                lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                                lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                lectureAttendanceSubItems.setIsHoliday(0);
                                                lectureAttendanceSubItems.setNoAttendanceFound(true);
                                                lectureAttendanceSubItems.setForStudents(false);
                                                lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                            }
                                        } else {
                                            lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                            lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                            lectureAttendanceSubItems.setIsHoliday(0);
                                            lectureAttendanceSubItems.setNoAttendanceFound(true);
                                            lectureAttendanceSubItems.setForStudents(false);
                                            lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                            lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                        }

                                    } else {
                                        lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                        lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                        lectureAttendanceSubItems.setIsHoliday(0);
                                        lectureAttendanceSubItems.setNoAttendanceFound(true);
                                        lectureAttendanceSubItems.setForStudents(false);
                                        lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                        lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                    }
                                }
                                mItems.add(lectureAttendanceExpandableHeaderItem);
                                appFlexibleAdapter.notifyItemInserted(i);
                            }
                            break;

                            case 2: {
                                lectureAttendanceExpandableHeaderItem = new LectureAttendanceExpandableHeaderItem("EH" + i);
                                lectureAttendanceExpandableHeaderItem.setLectureAttendanceHeaderType("Today");
                                {
                                    if (listOfAttendanceEmployeeHourlyModel != null) {
                                        int listSize = listOfAttendanceEmployeeHourlyModel.size();
                                        if (listSize > 0) {
                                            int iterator = 0;
                                            for (int j = 0; j < listSize; j++) {
                                                attendanceEmployeeHourlyModel = listOfAttendanceEmployeeHourlyModel.get(j);
                                                if (attendanceEmployeeHourlyModel.getIsToday() == 1) {
                                                    lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + j);
                                                    lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                    lectureAttendanceSubItems.setIsHoliday(0);
                                                    lectureAttendanceSubItems.setAttendanceLectureId(attendanceEmployeeHourlyModel.getEmployeeAttendanceHourlyId());
                                                    lectureAttendanceSubItems.setAttendanceTitle(attendanceEmployeeHourlyModel.getAttendanceTitle());
                                                    lectureAttendanceSubItems.setHourOfAttendance(attendanceEmployeeHourlyModel.getHourOfAttendance());
                                                    lectureAttendanceSubItems.setAttendanceTaken(attendanceEmployeeHourlyModel.getAttendanceTaken());
                                                    lectureAttendanceSubItems.setAttendanceTimeStart(attendanceEmployeeHourlyModel.getAttendanceTimeStart());
                                                    lectureAttendanceSubItems.setAttendanceTimeEnd(attendanceEmployeeHourlyModel.getAttendanceTimeEnd());
                                                    lectureAttendanceSubItems.setAttendanceTotal(attendanceEmployeeHourlyModel.getAttendanceTotal());
                                                    lectureAttendanceSubItems.setAttendancePresent(attendanceEmployeeHourlyModel.getAttendancePresent());
                                                    lectureAttendanceSubItems.setAttendanceAbsent(attendanceEmployeeHourlyModel.getAttendanceAbsent());
                                                    lectureAttendanceSubItems.setIsToday(attendanceEmployeeHourlyModel.getIsToday());
                                                    lectureAttendanceSubItems.setDateTag(attendanceEmployeeHourlyModel.getDateTag());
                                                    lectureAttendanceSubItems.setNoAttendanceFound(false);
                                                    lectureAttendanceSubItems.setForStudents(false);
                                                    lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                    lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                                    iterator++;
                                                }
                                            }
                                            if (iterator == 0) {
                                                lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                                lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                lectureAttendanceSubItems.setIsHoliday(0);
                                                lectureAttendanceSubItems.setNoAttendanceFound(true);
                                                lectureAttendanceSubItems.setForStudents(false);
                                                lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                            }
                                        } else {
                                            lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                            lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                            lectureAttendanceSubItems.setIsHoliday(0);
                                            lectureAttendanceSubItems.setNoAttendanceFound(true);
                                            lectureAttendanceSubItems.setForStudents(false);
                                            lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                            lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                        }

                                    } else {
                                        lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                        lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                        lectureAttendanceSubItems.setIsHoliday(0);
                                        lectureAttendanceSubItems.setNoAttendanceFound(true);
                                        lectureAttendanceSubItems.setForStudents(false);
                                        lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                        lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                    }
                                }
                                mItems.add(lectureAttendanceExpandableHeaderItem);
                                appFlexibleAdapter.notifyItemInserted(i);
                            }break;

                            case 3: {
                                lectureAttendanceExpandableHeaderItem = new LectureAttendanceExpandableHeaderItem("EH" + i);
                                lectureAttendanceExpandableHeaderItem.setLectureAttendanceHeaderType("Previous");
                                {
                                    if (listOfAttendanceEmployeeHourlyModel != null) {
                                        int listSize = listOfAttendanceEmployeeHourlyModel.size();
                                        if (listSize > 0) {
                                            int iterator = 0;
                                            for (int j = 0; j < listSize; j++) {
                                                attendanceEmployeeHourlyModel = listOfAttendanceEmployeeHourlyModel.get(j);
                                                if (attendanceEmployeeHourlyModel.getIsToday() == 2) {
                                                    lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + j);
                                                    lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                    lectureAttendanceSubItems.setIsHoliday(0);
                                                    lectureAttendanceSubItems.setAttendanceLectureId(attendanceEmployeeHourlyModel.getEmployeeAttendanceHourlyId());
                                                    lectureAttendanceSubItems.setAttendanceTitle(attendanceEmployeeHourlyModel.getAttendanceTitle());
                                                    lectureAttendanceSubItems.setHourOfAttendance(attendanceEmployeeHourlyModel.getHourOfAttendance());
                                                    lectureAttendanceSubItems.setAttendanceTaken(attendanceEmployeeHourlyModel.getAttendanceTaken());
                                                    lectureAttendanceSubItems.setAttendanceTimeStart(attendanceEmployeeHourlyModel.getAttendanceTimeStart());
                                                    lectureAttendanceSubItems.setAttendanceTimeEnd(attendanceEmployeeHourlyModel.getAttendanceTimeEnd());
                                                    lectureAttendanceSubItems.setAttendanceTotal(attendanceEmployeeHourlyModel.getAttendanceTotal());
                                                    lectureAttendanceSubItems.setAttendancePresent(attendanceEmployeeHourlyModel.getAttendancePresent());
                                                    lectureAttendanceSubItems.setAttendanceAbsent(attendanceEmployeeHourlyModel.getAttendanceAbsent());
                                                    lectureAttendanceSubItems.setIsToday(attendanceEmployeeHourlyModel.getIsToday());
                                                    lectureAttendanceSubItems.setDateTag(attendanceEmployeeHourlyModel.getDateTag());
                                                    lectureAttendanceSubItems.setNoAttendanceFound(false);
                                                    lectureAttendanceSubItems.setForStudents(false);
                                                    lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                    lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                                    iterator++;
                                                }
                                            }
                                            if (iterator == 0) {
                                                lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                                lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                                lectureAttendanceSubItems.setIsHoliday(0);
                                                lectureAttendanceSubItems.setNoAttendanceFound(true);
                                                lectureAttendanceSubItems.setForStudents(false);
                                                lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                                lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                            }
                                        } else {
                                            lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                            lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                            lectureAttendanceSubItems.setIsHoliday(0);
                                            lectureAttendanceSubItems.setNoAttendanceFound(true);
                                            lectureAttendanceSubItems.setForStudents(false);
                                            lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                            lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                        }

                                    } else {
                                        lectureAttendanceSubItems = new LectureAttendanceSubItem(lectureAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                        lectureAttendanceSubItems.setLectureAttendanceRootLayout(View.VISIBLE);
                                        lectureAttendanceSubItems.setIsHoliday(0);
                                        lectureAttendanceSubItems.setNoAttendanceFound(true);
                                        lectureAttendanceSubItems.setForStudents(false);
                                        lectureAttendanceSubItems.setHeader(lectureAttendanceExpandableHeaderItem);
                                        lectureAttendanceExpandableHeaderItem.addLectureTakeAttendanceSubItem(lectureAttendanceSubItems);
                                    }
                                }
                                mItems.add(lectureAttendanceExpandableHeaderItem);
                                appFlexibleAdapter.notifyItemInserted(i);
                            }break;

                            default: {
                                setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                            }break;
                        }
                    }
                }
                appFlexibleAdapter.notifyDataSetChanged();
                appFlexibleAdapter.updateDataSet(mItems, true);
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
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct, type, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                            APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            } else {
                if(!usingSavedResponse){
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct, type, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                    Log.d(TAG, "errorMessage " + errorMessage);
                }
            }
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   String type,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView){

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        String defaultValue = "Empty";
        String tempKey = key + type;
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    type,true);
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
