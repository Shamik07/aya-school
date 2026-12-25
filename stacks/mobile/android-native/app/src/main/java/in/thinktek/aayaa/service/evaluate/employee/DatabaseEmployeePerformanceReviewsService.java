package in.thinktek.aayaa.service.evaluate.employee;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EMPLOYEE_LIST_OF_EMPLOYEES_PERFORMANCE_REVIEWS;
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
import in.thinktek.aayaa.model.lists.evaluate.employee.EmployeePerformanceReviewsModel;
import in.thinktek.aayaa.model.lists.evaluate.employee.EmployeePerformanceReviewsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.evaluate.employee.EmployeePerformanceReviewExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.evaluate.employee.EmployeePerformanceReviewSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseEmployeePerformanceReviewsService {
    private static SharedPreferences sharedPreferences;
    private static EmployeePerformanceReviewsObjectModel employeePerformanceReviewObjectModel;
    private List<EmployeePerformanceReviewsModel> listOfEmployeePerformanceReviewsModel;
    private EmployeePerformanceReviewsModel employeePerformanceReviewModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    public static final String TAG = DatabaseEmployeePerformanceReviewsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonEmployeePerformanceReview"+ "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + EMPLOYEE_LIST_OF_EMPLOYEES_PERFORMANCE_REVIEWS;
    private static String url = URL_API + EMPLOYEE_LIST_OF_EMPLOYEES_PERFORMANCE_REVIEWS;
    int numberOfHeaders = 2;
    private EmployeePerformanceReviewSubItem employeePerformanceReviewSubItem;
    private EmployeePerformanceReviewExpandableHeaderItem employeePerformanceReviewExpandableHeaderItem;
    private static int updateFrequency = 15000; // 15 seconds
    private boolean showSavedDataMessage = false;

    //Database original items (used as cache)
    public DatabaseEmployeePerformanceReviewsService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        final String type = "all";
        final int selectId = 0;
        boolean isOnline = General.isOnline();
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Initialized response " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();

                        if (!response.isEmpty()) {
                            employeePerformanceReviewObjectModel = mGson.fromJson(response, EmployeePerformanceReviewsObjectModel.class);
                            error = employeePerformanceReviewObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String temp = key + "_"+type+"_"+String.valueOf(selectId);
                                General.saveResponse(response, temp, context);
                                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putLong("api_call_time_" + temp, timeRightNow);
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
                        params.put("select_id", String.valueOf(selectId));
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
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
                            employeePerformanceReviewObjectModel = mGson.fromJson(response, EmployeePerformanceReviewsObjectModel.class);
                            error = employeePerformanceReviewObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String temp = key + "_"+type+"_"+String.valueOf(selectId);
                                General.saveResponse(response, temp, context);
                                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putLong("api_call_time_" + temp, timeRightNow);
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
                        params.put("select_id", String.valueOf(selectId));
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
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
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createEmployeePerformanceReviewDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                        final Boolean updateDatabase,
                                                        final Context context,
                                                        final AppFlexibleAdapter appFlexibleAdapter,
                                                        final View coordinatorLayout,
                                                        final TextView textViewInstruct,
                                                        final ImageView imageViewInstruct,
                                                        Boolean isOnline,
                                                        final AVLoadingIndicatorView avLoadingIndicatorView,
                                                        final String type,
                                                        final int selectId,
                                                        final int isSupervisor) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String temp = key + "_"+type+"_"+String.valueOf(selectId);
        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + temp, 0);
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
                    isOnline,type,selectId,isSupervisor);
        } else {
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
                            isOnline,type,selectId,isSupervisor);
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
                            type,selectId,isSupervisor);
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase
                        ,type,selectId,isSupervisor);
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
                                final int selectId,
                                final int isSupervisor) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, false,
                                type,selectId,isSupervisor);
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
                                    avLoadingIndicatorView, updateDatabase,type,selectId,isSupervisor);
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
                        params.put("select_id", String.valueOf(selectId));
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar(coordinatorLayout, "Something went wrong here, Please try again", "info");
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
                                type,selectId,isSupervisor);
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
                                    avLoadingIndicatorView, updateDatabase,
                                    type,selectId,isSupervisor);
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
                        params.put("select_id", String.valueOf(selectId));
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                            /* Restart app maybe */
                            setSnackbar(coordinatorLayout, "Something went wrong here, Please try again", "info");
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase
                        ,type,selectId,isSupervisor);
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
                                String type,
                                int selectId,
                                final int isSupervisor) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            employeePerformanceReviewObjectModel = mGson.fromJson(response, EmployeePerformanceReviewsObjectModel.class);
            error = employeePerformanceReviewObjectModel.isError();
            errorMessage = employeePerformanceReviewObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    String temp = key + "_"+type+"_"+String.valueOf(selectId);
                    General.saveResponse(response, temp, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + temp, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (employeePerformanceReviewObjectModel != null) {
                Log.d(TAG, "JSON EmployeePerformanceReviewsObjectModel Response " + String.valueOf(response));
                listOfEmployeePerformanceReviewsModel = employeePerformanceReviewObjectModel.getListOfEmployeePerformanceReviewsModel();
                if (listOfEmployeePerformanceReviewsModel != null) {
                    Log.d(TAG, "JSON EmployeePerformanceReviewsModel Response " + String.valueOf(listOfEmployeePerformanceReviewsModel));
                    Log.d(TAG, "JSON EmployeePerformanceReviewsModel Size " + String.valueOf(listOfEmployeePerformanceReviewsModel.size()));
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
            if (listOfEmployeePerformanceReviewsModel != null) {
                int listSize = listOfEmployeePerformanceReviewsModel.size();
                Log.d(TAG, "listOfEmployeePerformanceReviewsModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                employeePerformanceReviewExpandableHeaderItem = new EmployeePerformanceReviewExpandableHeaderItem("EH" + i);
                                int incrementer = 0;
                                for (int j = 0; j < listSize; j++) {
                                    employeePerformanceReviewModel = listOfEmployeePerformanceReviewsModel.get(j);
                                    if(employeePerformanceReviewModel.getIsSubmitted() == 0) {
                                        employeePerformanceReviewSubItem = new EmployeePerformanceReviewSubItem(employeePerformanceReviewExpandableHeaderItem.getId() + "-SB" + incrementer);
                                        employeePerformanceReviewSubItem.setRootLayout(View.VISIBLE);
                                        employeePerformanceReviewSubItem.setEmployeePerformanceReviewId(employeePerformanceReviewModel.getEmployeePerformanceReviewId());
                                        employeePerformanceReviewSubItem.setUserName(employeePerformanceReviewModel.getUserName());
                                        employeePerformanceReviewSubItem.setUserHasImage(employeePerformanceReviewModel.getUserHasImage());
                                        employeePerformanceReviewSubItem.setUserImageLink(employeePerformanceReviewModel.getUserImageLink());
                                        employeePerformanceReviewSubItem.setUserAbb(employeePerformanceReviewModel.getUserAbb());
                                        employeePerformanceReviewSubItem.setUserSubAccountType(employeePerformanceReviewModel.getUserSubAccountType());
                                        employeePerformanceReviewSubItem.setUserSupervisorName(employeePerformanceReviewModel.getUserSupervisorName());
                                        employeePerformanceReviewSubItem.setUserSupervisorHasImage(employeePerformanceReviewModel.getUserSupervisorHasImage());
                                        employeePerformanceReviewSubItem.setUserSupervisorImageLink(employeePerformanceReviewModel.getUserSupervisorImageLink());
                                        employeePerformanceReviewSubItem.setUserSupervisorAbb(employeePerformanceReviewModel.getUserSupervisorAbb());
                                        employeePerformanceReviewSubItem.setUserSupervisorSubAccountType(employeePerformanceReviewModel.getUserSupervisorSubAccountType());
                                        employeePerformanceReviewSubItem.setJobTitle(employeePerformanceReviewModel.getJobTitle());
                                        employeePerformanceReviewSubItem.setEmployeeMonthlyReviewTitle(employeePerformanceReviewModel.getEmployeeMonthlyReviewTitle());
                                        employeePerformanceReviewSubItem.setReviewTitle(employeePerformanceReviewModel.getReviewTitle());
                                        employeePerformanceReviewSubItem.setIsSubmitted(employeePerformanceReviewModel.getIsSubmitted());
                                        employeePerformanceReviewSubItem.setAttendanceAndPunctuality(employeePerformanceReviewModel.getAttendanceAndPunctuality());
                                        employeePerformanceReviewSubItem.setCommunicationSkill(employeePerformanceReviewModel.getCommunicationSkill());
                                        employeePerformanceReviewSubItem.setAppearance(employeePerformanceReviewModel.getAppearance());
                                        employeePerformanceReviewSubItem.setProductivity(employeePerformanceReviewModel.getProductivity());
                                        employeePerformanceReviewSubItem.setWorkQuantity(employeePerformanceReviewModel.getWorkQuantity());
                                        employeePerformanceReviewSubItem.setWorkQuality(employeePerformanceReviewModel.getWorkQuality());
                                        employeePerformanceReviewSubItem.setWorkConsistency(employeePerformanceReviewModel.getWorkConsistency());
                                        employeePerformanceReviewSubItem.setKnowledgeOfJob(employeePerformanceReviewModel.getKnowledgeOfJob());
                                        employeePerformanceReviewSubItem.setAttitude(employeePerformanceReviewModel.getAttitude());
                                        employeePerformanceReviewSubItem.setJudgement(employeePerformanceReviewModel.getJudgement());
                                        employeePerformanceReviewSubItem.setReviewDate(employeePerformanceReviewModel.getReviewDate());
                                        employeePerformanceReviewSubItem.setReviewDateTag(employeePerformanceReviewModel.getReviewDateTag());
                                        employeePerformanceReviewSubItem.setAttendanceTotal(employeePerformanceReviewModel.getAttendanceTotal());
                                        employeePerformanceReviewSubItem.setAttendancePresent(employeePerformanceReviewModel.getAttendancePresent());
                                        employeePerformanceReviewSubItem.setShowScores(employeePerformanceReviewModel.getShowScores());
                                        employeePerformanceReviewSubItem.setReviewDescription(employeePerformanceReviewModel.getReviewDescription());
                                        employeePerformanceReviewSubItem.setIsSupervisor(isSupervisor);
                                        employeePerformanceReviewSubItem.setHeader(employeePerformanceReviewExpandableHeaderItem);
                                        employeePerformanceReviewExpandableHeaderItem.addEmployeePerformanceReviewSubItem(employeePerformanceReviewSubItem);
                                        incrementer++;
                                    }
                                }

                                if (incrementer == 0) {
                                    /*Do nothing*/
                                } else {
                                    employeePerformanceReviewExpandableHeaderItem.setHeaderTitle("Pending");
                                    mItems.add(employeePerformanceReviewExpandableHeaderItem);
                                }
                            }
                            break;

                            case 2: {
                                employeePerformanceReviewExpandableHeaderItem = new EmployeePerformanceReviewExpandableHeaderItem("EH" + i);
                                int incrementer = 0;
                                for (int j = 0; j < listSize; j++) {
                                    employeePerformanceReviewModel = listOfEmployeePerformanceReviewsModel.get(j);
                                    if(employeePerformanceReviewModel.getIsSubmitted() == 1) {
                                        employeePerformanceReviewSubItem = new EmployeePerformanceReviewSubItem(employeePerformanceReviewExpandableHeaderItem.getId() + "-SB" + incrementer);
                                        employeePerformanceReviewSubItem.setRootLayout(View.VISIBLE);
                                        employeePerformanceReviewSubItem.setEmployeePerformanceReviewId(employeePerformanceReviewModel.getEmployeePerformanceReviewId());
                                        employeePerformanceReviewSubItem.setUserName(employeePerformanceReviewModel.getUserName());
                                        employeePerformanceReviewSubItem.setUserHasImage(employeePerformanceReviewModel.getUserHasImage());
                                        employeePerformanceReviewSubItem.setUserImageLink(employeePerformanceReviewModel.getUserImageLink());
                                        employeePerformanceReviewSubItem.setUserAbb(employeePerformanceReviewModel.getUserAbb());
                                        employeePerformanceReviewSubItem.setUserSubAccountType(employeePerformanceReviewModel.getUserSubAccountType());
                                        employeePerformanceReviewSubItem.setUserSupervisorName(employeePerformanceReviewModel.getUserSupervisorName());
                                        employeePerformanceReviewSubItem.setUserSupervisorHasImage(employeePerformanceReviewModel.getUserSupervisorHasImage());
                                        employeePerformanceReviewSubItem.setUserSupervisorImageLink(employeePerformanceReviewModel.getUserSupervisorImageLink());
                                        employeePerformanceReviewSubItem.setUserSupervisorAbb(employeePerformanceReviewModel.getUserSupervisorAbb());
                                        employeePerformanceReviewSubItem.setUserSupervisorSubAccountType(employeePerformanceReviewModel.getUserSupervisorSubAccountType());
                                        employeePerformanceReviewSubItem.setJobTitle(employeePerformanceReviewModel.getJobTitle());
                                        employeePerformanceReviewSubItem.setEmployeeMonthlyReviewTitle(employeePerformanceReviewModel.getEmployeeMonthlyReviewTitle());
                                        employeePerformanceReviewSubItem.setReviewTitle(employeePerformanceReviewModel.getReviewTitle());
                                        employeePerformanceReviewSubItem.setIsSubmitted(employeePerformanceReviewModel.getIsSubmitted());
                                        employeePerformanceReviewSubItem.setAttendanceAndPunctuality(employeePerformanceReviewModel.getAttendanceAndPunctuality());
                                        employeePerformanceReviewSubItem.setCommunicationSkill(employeePerformanceReviewModel.getCommunicationSkill());
                                        employeePerformanceReviewSubItem.setAppearance(employeePerformanceReviewModel.getAppearance());
                                        employeePerformanceReviewSubItem.setProductivity(employeePerformanceReviewModel.getProductivity());
                                        employeePerformanceReviewSubItem.setWorkQuantity(employeePerformanceReviewModel.getWorkQuantity());
                                        employeePerformanceReviewSubItem.setWorkQuality(employeePerformanceReviewModel.getWorkQuality());
                                        employeePerformanceReviewSubItem.setWorkConsistency(employeePerformanceReviewModel.getWorkConsistency());
                                        employeePerformanceReviewSubItem.setKnowledgeOfJob(employeePerformanceReviewModel.getKnowledgeOfJob());
                                        employeePerformanceReviewSubItem.setAttitude(employeePerformanceReviewModel.getAttitude());
                                        employeePerformanceReviewSubItem.setJudgement(employeePerformanceReviewModel.getJudgement());
                                        employeePerformanceReviewSubItem.setReviewDate(employeePerformanceReviewModel.getReviewDate());
                                        employeePerformanceReviewSubItem.setReviewDateTag(employeePerformanceReviewModel.getReviewDateTag());
                                        employeePerformanceReviewSubItem.setAttendanceTotal(employeePerformanceReviewModel.getAttendanceTotal());
                                        employeePerformanceReviewSubItem.setAttendancePresent(employeePerformanceReviewModel.getAttendancePresent());
                                        employeePerformanceReviewSubItem.setShowScores(employeePerformanceReviewModel.getShowScores());
                                        employeePerformanceReviewSubItem.setReviewDescription(employeePerformanceReviewModel.getReviewDescription());
                                        employeePerformanceReviewSubItem.setIsSupervisor(isSupervisor);
                                        employeePerformanceReviewSubItem.setHeader(employeePerformanceReviewExpandableHeaderItem);
                                        employeePerformanceReviewExpandableHeaderItem.addEmployeePerformanceReviewSubItem(employeePerformanceReviewSubItem);
                                        incrementer++;
                                    }
                                }

                                if (incrementer == 0) {
                                    /*Do nothing*/
                                } else {
                                    employeePerformanceReviewExpandableHeaderItem.setHeaderTitle("Completed");
                                    mItems.add(employeePerformanceReviewExpandableHeaderItem);
                                }
                            }
                            break;
                        }
                    }

                    appFlexibleAdapter.updateDataSet(mItems, true);

                    if(mItems.isEmpty()){
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No reviews found"+"\n\n"+"If you have enabled this\nplease give it a months time\n" +
                                "from the time of opting in.\nIf not contact "+APP_NAME+" team to enable it.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }else{
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No reviews found"+"\n\n"+"If you have enabled this\nplease give it a months time\n" +
                            "from the time of opting in.\nIf not contact "+APP_NAME+" team to enable it.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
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
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                avLoadingIndicatorView, updateDatabase,
                                type,selectId,isSupervisor);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if(!usingSavedResponse){
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase
                        ,type,selectId,isSupervisor);
                Log.d(TAG, "Error " + errorMessage);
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
                                   int selectId,
                                   final int isSupervisor) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String temp = key + "_"+type+"_"+String.valueOf(selectId);
        String response = sharedPreferences.getString(temp, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    type,selectId,isSupervisor);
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
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout,
                                        message, Snackbar.LENGTH_SHORT);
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
