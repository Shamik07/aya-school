package in.thinktek.aayaa.service.home;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_TIMETABLE_AND_ATTENDANCE_STUDENT;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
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
import in.thinktek.aayaa.model.lists.tAndA.TandABirthdaysModel;
import in.thinktek.aayaa.model.lists.tAndA.TandANextExamModel;
import in.thinktek.aayaa.model.lists.tAndA.TandANextHolidayModel;
import in.thinktek.aayaa.model.lists.tAndA.TandAObjectModel;
import in.thinktek.aayaa.model.lists.tAndA.TandAResultModel;
import in.thinktek.aayaa.model.lists.tAndA.TandATimetableModel;
import in.thinktek.aayaa.model.lists.tAndA.TandATodayAttendanceModel;
import in.thinktek.aayaa.model.lists.tAndA.TandAWeeksAttendanceModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.tAndA.TandABirthdaysExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.tAndA.TandABirthdaysSubItem;
import in.thinktek.aayaa.viewholder.tAndA.TandANextExamExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.tAndA.TandANextExamSubItem;
import in.thinktek.aayaa.viewholder.tAndA.TandANextHolidayExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.tAndA.TandANextHolidaySubItem;
import in.thinktek.aayaa.viewholder.tAndA.TandATimetableExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.tAndA.TandATimetableSubItem;
import in.thinktek.aayaa.viewholder.tAndA.TandATodayAttendanceExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.tAndA.TandATodayAttendanceSubItem;
import in.thinktek.aayaa.viewholder.tAndA.TandAWeeksAttendanceExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.tAndA.TandAWeeksAttendanceSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseTandAStudentService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseTandAStudentService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonTandA" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + STUDENT_TIMETABLE_AND_ATTENDANCE_STUDENT;
    private static String url = URL_API + STUDENT_TIMETABLE_AND_ATTENDANCE_STUDENT;
    private static TandAObjectModel tandAObjectModel;
    private TandAResultModel tandAResultModel;
    private List<TandABirthdaysModel> listTAndABirthdaysModel;
    private static Boolean error = true;
    private String errorMessage;
    private int numberOfHeaders = 6;
    private TandATimetableExpandableHeaderItem tandATimetableExpandableHeaderItem;
    private TandATimetableSubItem tandATimetableSubItem;
    private TandATodayAttendanceExpandableHeaderItem tandATodayAttendanceExpandableHeaderItem;
    private TandATodayAttendanceSubItem tandATodayAttendanceSubItem;
    private TandAWeeksAttendanceExpandableHeaderItem tandAWeeksAttendanceExpandableHeaderItem;
    private TandAWeeksAttendanceSubItem tandAWeeksAttendanceSubItem;
    private TandANextHolidayExpandableHeaderItem tandANextHolidayExpandableHeaderItem;
    private TandANextHolidaySubItem tandANextHolidaySubItem;
    private TandANextExamExpandableHeaderItem tandANextExamExpandableHeaderItem;
    private TandANextExamSubItem tandANextExamSubItem;
    private TandABirthdaysExpandableHeaderItem tandABirthdaysExpandableHeaderItem;
    private TandABirthdaysSubItem tandABirthdaysSubItem;
    private TandATimetableModel tAndATimetableModel;
    private TandATodayAttendanceModel tAndATodayAttendanceModel;
    private TandAWeeksAttendanceModel tAndAWeeksAttendanceModel;
    private TandANextHolidayModel tAndANextHolidayModel;
    private TandANextExamModel tAndANextExamModel;
    private TandABirthdaysModel tAndABirthdaysModel;
    private int isHoliday = 0;
    private String weekendAttendanceTitle = "";
    private static int updateFrequency = 20000; // 20 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseTandAStudentService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    public void performInitialCall(final Context context){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        tandAObjectModel = mGson.fromJson(response, TandAObjectModel.class);
                        error = tandAObjectModel.isError();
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
                        tandAObjectModel = mGson.fromJson(response, TandAObjectModel.class);
                        error = tandAObjectModel.isError();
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
    public void createTandADatabase(final SwipeRefreshLayout swipeRefreshLayout,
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
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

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
            if (!usingSavedResponse) {
                General.saveResponse(response, key, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + key, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            tandAObjectModel = mGson.fromJson(response, TandAObjectModel.class);
            error = tandAObjectModel.isError();
            errorMessage = tandAObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (tandAObjectModel != null) {
                Log.d(TAG, "JSON TandAObjectModel Response " + String.valueOf(response));
                tandAResultModel = tandAObjectModel.gettAndAResultModel();
                if (tandAResultModel != null) {

                    if (listTAndABirthdaysModel != null) {
                        listTAndABirthdaysModel.clear();
                    }

                    isHoliday = tandAResultModel.getIsAHoliday();
                    weekendAttendanceTitle = tandAResultModel.getWeekAttendanceTitle();

                    listTAndABirthdaysModel = tandAResultModel.gettAndABirthdaysModel();
                    if (listTAndABirthdaysModel != null) {
                        Log.d(TAG, "JSON listTAndABirthdaysModel Response " + String.valueOf(listTAndABirthdaysModel));
                        Log.d(TAG, "JSON listTAndABirthdaysModel Size " + String.valueOf(listTAndABirthdaysModel.size()));

                    }
                }
            } else {
                if (error == null) {
                    error = true;
                }

                if (updateDatabase) {
                    setSnackbar(coordinatorLayout,"There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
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
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            }
        }

        if (!error) {
            appFlexibleAdapter.clear();
            if (tandAObjectModel != null) {
                if (isHoliday > 0) {
                    numberOfHeaders = 5;
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                tandATimetableExpandableHeaderItem = new TandATimetableExpandableHeaderItem("EH" + i);
                                tAndATimetableModel = tandAResultModel.gettAndATimetableModel();
                                if (tAndATimetableModel != null) {
                                    tandATimetableSubItem = new TandATimetableSubItem(tandATimetableExpandableHeaderItem.getId() + "-SB" + 0);
                                    tandATimetableSubItem.settAndATimetableRootLayout(View.VISIBLE);
                                    tandATimetableSubItem.setIsAHoliday(tAndATimetableModel.getIsAHoliday());
                                    tandATimetableSubItem.setHolidayTitle(tAndATimetableModel.getHolidayTitle());
                                    tandATimetableSubItem.setHolidayFrom(tAndATimetableModel.getHolidayFrom());
                                    tandATimetableSubItem.setHolidayTo(tAndATimetableModel.getHolidayTo());
                                    tandATimetableSubItem.setHolidayDescription(tAndATimetableModel.getHolidayDescription());
                                    tandATimetableSubItem.setHolidayHasImage(tAndATimetableModel.getHolidayHasImage());
                                    tandATimetableSubItem.setHolidayImageLink(tAndATimetableModel.getHolidayImageLink());
                                    tandATimetableSubItem.setHeader(tandATimetableExpandableHeaderItem);
                                    tandATimetableExpandableHeaderItem.addTandATimetableSubItem(tandATimetableSubItem);
                                    tandATimetableExpandableHeaderItem.settAndATimetableHeaderType("Its a holiday today !");
                                    mItems.add(tandATimetableExpandableHeaderItem);
                                }
                            }break;

                            case 2: {
                                tandAWeeksAttendanceExpandableHeaderItem = new TandAWeeksAttendanceExpandableHeaderItem("EH" + i);
                                tAndAWeeksAttendanceModel = tandAResultModel.gettAndAWeeksAttendanceModel();
                                if (tAndAWeeksAttendanceModel != null) {
                                    tandAWeeksAttendanceSubItem = new TandAWeeksAttendanceSubItem(tandAWeeksAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                    tandAWeeksAttendanceSubItem.setTandAWeeksAttendanceRootLayout(View.VISIBLE);
                                    tandAWeeksAttendanceSubItem.settAndAWeeksAttendanceDaysModel(tAndAWeeksAttendanceModel.gettAndAWeeksAttendanceDaysModel());
                                    tandAWeeksAttendanceSubItem.setHeader(tandAWeeksAttendanceExpandableHeaderItem);
                                    tandAWeeksAttendanceExpandableHeaderItem.addTandAWeeksAttendanceSubItem(tandAWeeksAttendanceSubItem);
                                    tandAWeeksAttendanceExpandableHeaderItem.setTandAWeeksAttendanceHeaderType("Attendance of " + weekendAttendanceTitle);
                                    mItems.add(tandAWeeksAttendanceExpandableHeaderItem);
                                }
                            }break;

                            case 3: {
                                tandANextHolidayExpandableHeaderItem = new TandANextHolidayExpandableHeaderItem("EH" + i);
                                tAndANextHolidayModel = tandAResultModel.gettAndANextHolidayModel();
                                if (tAndANextHolidayModel != null) {
                                    tandANextHolidaySubItem = new TandANextHolidaySubItem(tandANextHolidayExpandableHeaderItem.getId() + "-SB" + 0);
                                    tandANextHolidaySubItem.setIsHoliday(tAndANextHolidayModel.getIsHoliday());
                                    if (tAndANextHolidayModel.getIsHoliday() > 0) {
                                        tandANextHolidaySubItem.setTandANextHolidayRootLayout(View.VISIBLE);
                                        tandANextHolidaySubItem.setIsHoliday(tAndANextHolidayModel.getIsHoliday());
                                        tandANextHolidaySubItem.setHolidayId(tAndANextHolidayModel.getHolidayId());
                                        tandANextHolidaySubItem.setHolidayTitle(tAndANextHolidayModel.getHolidayTitle());
                                        tandANextHolidaySubItem.setHolidayDescription(tAndANextHolidayModel.getHolidayDescription());
                                        tandANextHolidaySubItem.setHolidayFromDate(tAndANextHolidayModel.getHolidayFromDate());
                                        tandANextHolidaySubItem.setHolidayToDate(tAndANextHolidayModel.getHolidayToDate());
                                        tandANextHolidaySubItem.setHolidayHasImage(tAndANextHolidayModel.getHolidayHasImage());
                                        tandANextHolidaySubItem.setHolidayImageLink(tAndANextHolidayModel.getHolidayImageLink());
                                        tandANextHolidaySubItem.setHolidayType(tAndANextHolidayModel.getHolidayType());
                                        tandANextHolidaySubItem.setHolidayNumberOfDays(tAndANextHolidayModel.getHolidayNumberOfDays());
                                        tandANextHolidaySubItem.setHolidayIconHasImage(tAndANextHolidayModel.getHolidayIconHasImage());
                                        tandANextHolidaySubItem.setHolidayIconImageLink(tAndANextHolidayModel.getHolidayIconImageLink());
                                        tandANextHolidaySubItem.setHolidayIconAbb(tAndANextHolidayModel.getHolidayIconAbb());
                                        tandANextHolidaySubItem.setHolidayNumberOfDaysLeft(tAndANextHolidayModel.getHolidayNumberOfDaysLeft());
                                        tandANextHolidayExpandableHeaderItem.setTandANextHolidayHeaderType("Next Holiday");
                                        tandANextHolidaySubItem.setHeader(tandANextHolidayExpandableHeaderItem);
                                        tandANextHolidayExpandableHeaderItem.addTandANextHolidaySubItem(tandANextHolidaySubItem);
                                        mItems.add(tandANextHolidayExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                            case 4: {
                                tandANextExamExpandableHeaderItem = new TandANextExamExpandableHeaderItem("EH" + i);
                                tAndANextExamModel = tandAResultModel.gettAndANextExamModel();
                                if (tAndANextExamModel != null) {
                                    if(tAndANextExamModel.getExamTitle() != null){
                                        tandANextExamSubItem = new TandANextExamSubItem(tandANextExamExpandableHeaderItem.getId() + "-SB" + 0);
                                        tandANextExamSubItem.setTandANextExamRootLayout(View.VISIBLE);
                                        tandANextExamSubItem.setExamId(tAndANextExamModel.getExamId());
                                        tandANextExamSubItem.setExamSubjectTitle(tAndANextExamModel.getExamSubjectTitle());
                                        tandANextExamSubItem.setExamSubjectTitle(tAndANextExamModel.getExamSubjectTitle());
                                        tandANextExamSubItem.setExamSubjectAbb(tAndANextExamModel.getExamSubjectAbb());
                                        tandANextExamSubItem.setExamSubjectHasImage(tAndANextExamModel.getExamSubjectHasImage());
                                        tandANextExamSubItem.setExamSubjectImageLink(tAndANextExamModel.getExamSubjectImageLink());
                                        tandANextExamSubItem.setExamType(tAndANextExamModel.getExamType());
                                        tandANextExamSubItem.setExamMaxScore(tAndANextExamModel.getExamMaxScore());
                                        tandANextExamSubItem.setExamPassingScore(tAndANextExamModel.getExamPassingScore());
                                        tandANextExamSubItem.setExamStartTime(tAndANextExamModel.getExamStartTime());
                                        tandANextExamSubItem.setExamEndTime(tAndANextExamModel.getExamEndTime());
                                        tandANextExamSubItem.setExamDaysLeft(tAndANextExamModel.getExamDaysLeft());
                                        tandANextExamSubItem.setExamHasImage(tAndANextExamModel.getExamHasImage());
                                        tandANextExamSubItem.setExamImageLink(tAndANextExamModel.getExamImageLink());
                                        tandANextExamSubItem.setExamAbb(tAndANextExamModel.getExamAbb());
                                        tandANextExamSubItem.setExamTitle(tAndANextExamModel.getExamTitle());
                                        tandANextExamSubItem.setExamDescription(tAndANextExamModel.getExamDescription());
                                        tandANextExamSubItem.setExamIsMainExam(tAndANextExamModel.getExamIsMainExam());
                                        tandANextExamSubItem.setExamMainTitle(tAndANextExamModel.getExamMainTitle());
                                        tandANextExamSubItem.setExamTeacherName(tAndANextExamModel.getExamTeacherName());
                                        tandANextExamSubItem.setExamTeacherAbb(tAndANextExamModel.getExamTeacherAbb());
                                        tandANextExamSubItem.setExamTeacherHasImage(tAndANextExamModel.getExamTeacherHasImage());
                                        tandANextExamSubItem.setExamTeacherImageLink(tAndANextExamModel.getExamTeacherImageLink());
                                        tandANextExamSubItem.setExamInTime(tAndANextExamModel.getExamInTime());
                                        tandANextExamSubItem.setHeader(tandANextExamExpandableHeaderItem);
                                        tandANextExamExpandableHeaderItem.addTandANextExamSubItem(tandANextExamSubItem);
                                        tandANextExamExpandableHeaderItem.setTandANextExamHeaderType("Next Exam");
                                        mItems.add(tandANextExamExpandableHeaderItem);
                                    }
                                }
                            }break;

                            case 5: {
                                tandABirthdaysExpandableHeaderItem = new TandABirthdaysExpandableHeaderItem("EH" + i);
                                if (listTAndABirthdaysModel != null) {
                                    int listSize = listTAndABirthdaysModel.size();
                                    if (listSize > 0) {
                                        for (int j = 0; j < listSize; j++) {
                                            tAndABirthdaysModel = listTAndABirthdaysModel.get(j);
                                            tandABirthdaysSubItem = new TandABirthdaysSubItem(tandABirthdaysExpandableHeaderItem.getId() + "-SB" + j);
                                            tandABirthdaysSubItem.setTandABirthdaysRootLayout(View.VISIBLE);
                                            tandABirthdaysSubItem.setContactId(tAndABirthdaysModel.getContactId());
                                            tandABirthdaysSubItem.setHasChat(tAndABirthdaysModel.getHasChat());
                                            tandABirthdaysSubItem.setChatId(tAndABirthdaysModel.getChatId());
                                            tandABirthdaysSubItem.setChatRoom(tAndABirthdaysModel.getChatRoom());
                                            tandABirthdaysSubItem.setUserPrimeId(tAndABirthdaysModel.getUserPrimeId());
                                            tandABirthdaysSubItem.setUserAccountId(tAndABirthdaysModel.getUserAccountId());
                                            tandABirthdaysSubItem.setUserSubAccountType(tAndABirthdaysModel.getUserSubAccountType());
                                            tandABirthdaysSubItem.setUserName(tAndABirthdaysModel.getUserName());
                                            tandABirthdaysSubItem.setUserEmail(tAndABirthdaysModel.getUserEmail());
                                            tandABirthdaysSubItem.setUserStatus(tAndABirthdaysModel.getUserStatus());
                                            tandABirthdaysSubItem.setUserAbb(tAndABirthdaysModel.getUserAbb());
                                            tandABirthdaysSubItem.setUserHasProfilePic(tAndABirthdaysModel.getUserHasProfilePic());
                                            tandABirthdaysSubItem.setUserProfilePic(tAndABirthdaysModel.getUserProfilePic());
                                            tandABirthdaysSubItem.setUserProfilePicRectangle(tAndABirthdaysModel.getUserProfilePicRectangle());
                                            tandABirthdaysSubItem.setUserOnline(tAndABirthdaysModel.getUserOnline());
                                            tandABirthdaysSubItem.setUserLastSeen(tAndABirthdaysModel.getUserLastSeen());
                                            tandABirthdaysSubItem.setHeader(tandABirthdaysExpandableHeaderItem);
                                            tandABirthdaysExpandableHeaderItem.addTandABirthdaysSubItem(tandABirthdaysSubItem);
                                        }
                                        tandABirthdaysExpandableHeaderItem.setTandABirthdaysHeaderType("Birthdays");
                                        mItems.add(tandABirthdaysExpandableHeaderItem);
                                    }
                                }
                            }break;
                        }
                    }
                    
                    appFlexibleAdapter.updateDataSet(mItems, true);
                } else {
                    numberOfHeaders = 6;
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                tandATimetableExpandableHeaderItem = new TandATimetableExpandableHeaderItem("EH" + i);
                                tAndATimetableModel = tandAResultModel.gettAndATimetableModel();
                                if (tAndATimetableModel != null) {
                                    if (!tAndATimetableModel.getListOfTandATimetableLecturesModel().isEmpty()) {
                                        tandATimetableSubItem = new TandATimetableSubItem(tandATimetableExpandableHeaderItem.getId() + "-SB" + 0);
                                        tandATimetableSubItem.settAndATimetableRootLayout(View.VISIBLE);
                                        tandATimetableSubItem.setIsAHoliday(tAndATimetableModel.getIsAHoliday());
                                        tandATimetableSubItem.setHolidayTitle(tAndATimetableModel.getHolidayTitle());
                                        tandATimetableSubItem.setHolidayFrom(tAndATimetableModel.getHolidayFrom());
                                        tandATimetableSubItem.setHolidayTo(tAndATimetableModel.getHolidayTo());
                                        tandATimetableSubItem.setHolidayDescription(tAndATimetableModel.getHolidayDescription());
                                        tandATimetableSubItem.setHolidayHasImage(tAndATimetableModel.getHolidayHasImage());
                                        tandATimetableSubItem.setHolidayImageLink(tAndATimetableModel.getHolidayImageLink());
                                        tandATimetableSubItem.settAndANumberOfLectures(tAndATimetableModel.getNumberOfLectures());
                                        tandATimetableSubItem.settAndATimetableLecturesModel(tAndATimetableModel.getListOfTandATimetableLecturesModel());
                                        tandATimetableSubItem.setHasLectureChat(tAndATimetableModel.getHasLectureChat());
                                        tandATimetableSubItem.setLectureChatRoom(tAndATimetableModel.getLectureChatRoom());
                                        tandATimetableSubItem.setLectureId(tAndATimetableModel.getLectureId());
                                        tandATimetableSubItem.setVideoLectureStatus(tAndATimetableModel.getVideoLectureStatus());
                                        tandATimetableSubItem.setVideoLectureQuizStatus(tAndATimetableModel.getVideoLectureQuizStatus());
                                        tandATimetableSubItem.setCoordinatorLayout(coordinatorLayout);
                                        tandATimetableSubItem.setHeader(tandATimetableExpandableHeaderItem);
                                        tandATimetableExpandableHeaderItem.addTandATimetableSubItem(tandATimetableSubItem);
                                        tandATimetableExpandableHeaderItem.settAndATimetableHeaderType("Timetable");
                                        mItems.add(tandATimetableExpandableHeaderItem);
                                    }
                                }
                            }break;

                            case 2: {
                                tandATodayAttendanceExpandableHeaderItem = new TandATodayAttendanceExpandableHeaderItem("EH" + i);
                                tAndATodayAttendanceModel = tandAResultModel.gettAndATodayAttendanceModel();
                                if (tAndATodayAttendanceModel != null) {
                                    if(!tAndATodayAttendanceModel.getListOfTAndATodayAttendanceLecturesModel().isEmpty()){
                                        tandATodayAttendanceSubItem = new TandATodayAttendanceSubItem(tandATodayAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                        tandATodayAttendanceSubItem.setTandATodayAttendanceRootLayout(View.VISIBLE);
                                        tandATodayAttendanceSubItem.setNumberOfLectures(tAndATodayAttendanceModel.getNumberOfLectures());
                                        tandATodayAttendanceSubItem.settAndATodayAttendanceLecturesModel(tAndATodayAttendanceModel.getListOfTAndATodayAttendanceLecturesModel());
                                        tandATodayAttendanceSubItem.setCheckingMessage(tAndATodayAttendanceModel.getCheckingMessage());
                                        tandATodayAttendanceSubItem.setIsCheckInActive(tAndATodayAttendanceModel.getIsCheckInActive());
                                        tandATodayAttendanceSubItem.setIsCheckInType(tAndATodayAttendanceModel.getIsCheckInType());
                                        tandATodayAttendanceSubItem.setIsCheckInId(tAndATodayAttendanceModel.getIsCheckInId());
                                        tandATodayAttendanceSubItem.setCoordinatorLayout(coordinatorLayout);
                                        tandATodayAttendanceSubItem.setHeader(tandATodayAttendanceExpandableHeaderItem);
                                        tandATodayAttendanceExpandableHeaderItem.addTandATodayAttendanceSubItem(tandATodayAttendanceSubItem);
                                        tandATodayAttendanceExpandableHeaderItem.setTandATodayAttendanceHeaderType("Today's Attendance");
                                        mItems.add(tandATodayAttendanceExpandableHeaderItem);
                                        
                                    }
                                }
                            }break;

                            case 3: {
                                tandAWeeksAttendanceExpandableHeaderItem = new TandAWeeksAttendanceExpandableHeaderItem("EH" + i);
                                tAndAWeeksAttendanceModel = tandAResultModel.gettAndAWeeksAttendanceModel();
                                if (tAndAWeeksAttendanceModel != null) {
                                    tandAWeeksAttendanceSubItem = new TandAWeeksAttendanceSubItem(tandAWeeksAttendanceExpandableHeaderItem.getId() + "-SB" + 0);
                                    tandAWeeksAttendanceSubItem.setTandAWeeksAttendanceRootLayout(View.VISIBLE);
                                    tandAWeeksAttendanceSubItem.settAndAWeeksAttendanceDaysModel(tAndAWeeksAttendanceModel.gettAndAWeeksAttendanceDaysModel());
                                    tandAWeeksAttendanceSubItem.setHeader(tandAWeeksAttendanceExpandableHeaderItem);
                                    tandAWeeksAttendanceExpandableHeaderItem.addTandAWeeksAttendanceSubItem(tandAWeeksAttendanceSubItem);
                                    tandAWeeksAttendanceExpandableHeaderItem.setTandAWeeksAttendanceHeaderType("Attendance of " + weekendAttendanceTitle);
                                    mItems.add(tandAWeeksAttendanceExpandableHeaderItem);
                                    
                                }
                            }break;

                            case 4: {
                                tandANextHolidayExpandableHeaderItem = new TandANextHolidayExpandableHeaderItem("EH" + i);
                                tAndANextHolidayModel = tandAResultModel.gettAndANextHolidayModel();
                                if (tAndANextHolidayModel != null) {
                                    tandANextHolidaySubItem = new TandANextHolidaySubItem(tandANextHolidayExpandableHeaderItem.getId() + "-SB" + 0);
                                    tandANextHolidaySubItem.setIsHoliday(tAndANextHolidayModel.getIsHoliday());
                                    if (tAndANextHolidayModel.getIsHoliday() > 0) {
                                        tandANextHolidaySubItem.setTandANextHolidayRootLayout(View.VISIBLE);
                                        tandANextHolidaySubItem.setIsHoliday(tAndANextHolidayModel.getIsHoliday());
                                        tandANextHolidaySubItem.setHolidayId(tAndANextHolidayModel.getHolidayId());
                                        tandANextHolidaySubItem.setHolidayTitle(tAndANextHolidayModel.getHolidayTitle());
                                        tandANextHolidaySubItem.setHolidayDescription(tAndANextHolidayModel.getHolidayDescription());
                                        tandANextHolidaySubItem.setHolidayFromDate(tAndANextHolidayModel.getHolidayFromDate());
                                        tandANextHolidaySubItem.setHolidayToDate(tAndANextHolidayModel.getHolidayToDate());
                                        tandANextHolidaySubItem.setHolidayHasImage(tAndANextHolidayModel.getHolidayHasImage());
                                        tandANextHolidaySubItem.setHolidayImageLink(tAndANextHolidayModel.getHolidayImageLink());
                                        tandANextHolidaySubItem.setHolidayType(tAndANextHolidayModel.getHolidayType());
                                        tandANextHolidaySubItem.setHolidayNumberOfDays(tAndANextHolidayModel.getHolidayNumberOfDays());
                                        tandANextHolidaySubItem.setHolidayIconHasImage(tAndANextHolidayModel.getHolidayIconHasImage());
                                        tandANextHolidaySubItem.setHolidayIconImageLink(tAndANextHolidayModel.getHolidayIconImageLink());
                                        tandANextHolidaySubItem.setHolidayIconAbb(tAndANextHolidayModel.getHolidayIconAbb());
                                        tandANextHolidaySubItem.setHolidayNumberOfDaysLeft(tAndANextHolidayModel.getHolidayNumberOfDaysLeft());
                                        tandANextHolidayExpandableHeaderItem.setTandANextHolidayHeaderType("Next Holiday");
                                        tandANextHolidaySubItem.setHeader(tandANextHolidayExpandableHeaderItem);
                                        tandANextHolidayExpandableHeaderItem.addTandANextHolidaySubItem(tandANextHolidaySubItem);
                                        mItems.add(tandANextHolidayExpandableHeaderItem);
                                        
                                    }
                                }
                            }
                            break;

                            case 5: {
                                tandANextExamExpandableHeaderItem = new TandANextExamExpandableHeaderItem("EH" + i);
                                tAndANextExamModel = tandAResultModel.gettAndANextExamModel();
                                if (tAndANextExamModel != null) {
                                    if(tAndANextExamModel.getExamTitle() != null){
                                        tandANextExamSubItem = new TandANextExamSubItem(tandANextExamExpandableHeaderItem.getId() + "-SB" + 0);
                                        tandANextExamSubItem.setTandANextExamRootLayout(View.VISIBLE);
                                        tandANextExamSubItem.setExamId(tAndANextExamModel.getExamId());
                                        tandANextExamSubItem.setExamSubjectTitle(tAndANextExamModel.getExamSubjectTitle());
                                        tandANextExamSubItem.setExamSubjectTitle(tAndANextExamModel.getExamSubjectTitle());
                                        tandANextExamSubItem.setExamSubjectAbb(tAndANextExamModel.getExamSubjectAbb());
                                        tandANextExamSubItem.setExamSubjectHasImage(tAndANextExamModel.getExamSubjectHasImage());
                                        tandANextExamSubItem.setExamSubjectImageLink(tAndANextExamModel.getExamSubjectImageLink());
                                        tandANextExamSubItem.setExamType(tAndANextExamModel.getExamType());
                                        tandANextExamSubItem.setExamMaxScore(tAndANextExamModel.getExamMaxScore());
                                        tandANextExamSubItem.setExamPassingScore(tAndANextExamModel.getExamPassingScore());
                                        tandANextExamSubItem.setExamStartTime(tAndANextExamModel.getExamStartTime());
                                        tandANextExamSubItem.setExamEndTime(tAndANextExamModel.getExamEndTime());
                                        tandANextExamSubItem.setExamDaysLeft(tAndANextExamModel.getExamDaysLeft());
                                        tandANextExamSubItem.setExamHasImage(tAndANextExamModel.getExamHasImage());
                                        tandANextExamSubItem.setExamImageLink(tAndANextExamModel.getExamImageLink());
                                        tandANextExamSubItem.setExamAbb(tAndANextExamModel.getExamAbb());
                                        tandANextExamSubItem.setExamTitle(tAndANextExamModel.getExamTitle());
                                        tandANextExamSubItem.setExamDescription(tAndANextExamModel.getExamDescription());
                                        tandANextExamSubItem.setExamIsMainExam(tAndANextExamModel.getExamIsMainExam());
                                        tandANextExamSubItem.setExamMainTitle(tAndANextExamModel.getExamMainTitle());
                                        tandANextExamSubItem.setExamTeacherName(tAndANextExamModel.getExamTeacherName());
                                        tandANextExamSubItem.setExamTeacherAbb(tAndANextExamModel.getExamTeacherAbb());
                                        tandANextExamSubItem.setExamTeacherHasImage(tAndANextExamModel.getExamTeacherHasImage());
                                        tandANextExamSubItem.setExamTeacherImageLink(tAndANextExamModel.getExamTeacherImageLink());
                                        tandANextExamSubItem.setExamInTime(tAndANextExamModel.getExamInTime());
                                        tandANextExamSubItem.setHeader(tandANextExamExpandableHeaderItem);
                                        tandANextExamExpandableHeaderItem.addTandANextExamSubItem(tandANextExamSubItem);
                                        tandANextExamExpandableHeaderItem.setTandANextExamHeaderType("Next Exam");
                                        mItems.add(tandANextExamExpandableHeaderItem);
                                        
                                    }
                                }
                            }break;

                            case 6: {
                                tandABirthdaysExpandableHeaderItem = new TandABirthdaysExpandableHeaderItem("EH" + i);
                                if (listTAndABirthdaysModel != null) {
                                    int listSize = listTAndABirthdaysModel.size();
                                    if (listSize > 0) {
                                        for (int j = 0; j < listSize; j++) {
                                            tAndABirthdaysModel = listTAndABirthdaysModel.get(j);
                                            tandABirthdaysSubItem = new TandABirthdaysSubItem(tandABirthdaysExpandableHeaderItem.getId() + "-SB" + j);
                                            tandABirthdaysSubItem.setTandABirthdaysRootLayout(View.VISIBLE);
                                            tandABirthdaysSubItem.setContactId(tAndABirthdaysModel.getContactId());
                                            tandABirthdaysSubItem.setHasChat(tAndABirthdaysModel.getHasChat());
                                            tandABirthdaysSubItem.setChatId(tAndABirthdaysModel.getChatId());
                                            tandABirthdaysSubItem.setChatRoom(tAndABirthdaysModel.getChatRoom());
                                            tandABirthdaysSubItem.setUserPrimeId(tAndABirthdaysModel.getUserPrimeId());
                                            tandABirthdaysSubItem.setUserAccountId(tAndABirthdaysModel.getUserAccountId());
                                            tandABirthdaysSubItem.setUserSubAccountType(tAndABirthdaysModel.getUserSubAccountType());
                                            tandABirthdaysSubItem.setUserName(tAndABirthdaysModel.getUserName());
                                            tandABirthdaysSubItem.setUserEmail(tAndABirthdaysModel.getUserEmail());
                                            tandABirthdaysSubItem.setUserStatus(tAndABirthdaysModel.getUserStatus());
                                            tandABirthdaysSubItem.setUserAbb(tAndABirthdaysModel.getUserAbb());
                                            tandABirthdaysSubItem.setUserHasProfilePic(tAndABirthdaysModel.getUserHasProfilePic());
                                            tandABirthdaysSubItem.setUserProfilePic(tAndABirthdaysModel.getUserProfilePic());
                                            tandABirthdaysSubItem.setUserProfilePicRectangle(tAndABirthdaysModel.getUserProfilePicRectangle());
                                            tandABirthdaysSubItem.setUserOnline(tAndABirthdaysModel.getUserOnline());
                                            tandABirthdaysSubItem.setUserLastSeen(tAndABirthdaysModel.getUserLastSeen());
                                            tandABirthdaysSubItem.setHeader(tandABirthdaysExpandableHeaderItem);
                                            tandABirthdaysExpandableHeaderItem.addTandABirthdaysSubItem(tandABirthdaysSubItem);
                                        }
                                        tandABirthdaysExpandableHeaderItem.setTandABirthdaysHeaderType("Birthdays");
                                        mItems.add(tandABirthdaysExpandableHeaderItem);
                                        
                                    }
                                }
                            }break;
                        }
                    }
                    
                    appFlexibleAdapter.updateDataSet(mItems, true);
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
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            avLoadingIndicatorView, updateDatabase);
                    Log.d(TAG, "Reached here 12 ");
                }
            }
        } else {
            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                    context, imageViewInstruct, textViewInstruct,
                    swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
            Log.d(TAG, "Reached here 11 ");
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

