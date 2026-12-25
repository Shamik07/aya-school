package in.thinktek.aayaa.service.attendance.employee;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_STUDENT_ATTENDANCE;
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
import in.thinktek.aayaa.model.lists.attendance.employee.my.AttendanceMyEmployeeDailyModel;
import in.thinktek.aayaa.model.lists.attendance.employee.my.AttendanceMyEmployeeHourlyHeadersModel;
import in.thinktek.aayaa.model.lists.attendance.employee.my.AttendanceMyEmployeeHourlyModel;
import in.thinktek.aayaa.model.lists.attendance.employee.my.AttendanceMyEmployeeMainObjectModel;
import in.thinktek.aayaa.model.lists.attendance.employee.my.AttendanceMyEmployeeObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.attendance.employee.AttendanceEmployeeDailyExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.attendance.employee.AttendanceEmployeeDailySubItem;
import in.thinktek.aayaa.viewholder.attendance.employee.AttendanceEmployeeHourlyExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.attendance.employee.AttendanceEmployeeHourlySubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAttendanceEmployeeService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseAttendanceEmployeeService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonAttendanceEmployee" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID)
            + String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + ATTENDANCE_STUDENT_ATTENDANCE;
    private static String url = URL_API + ATTENDANCE_STUDENT_ATTENDANCE;
    private static AttendanceMyEmployeeObjectModel attendanceMyEmployeeObjectModel;
    private static AttendanceMyEmployeeMainObjectModel attendanceMyEmployeeMainObjectModel;
    private AttendanceMyEmployeeHourlyModel attendanceMyEmployeeHourlyModel;
    private AttendanceMyEmployeeDailyModel attendanceMyEmployeeDailyModel;
    private AttendanceMyEmployeeHourlyHeadersModel attendanceMyEmployeeHourlyHeadersModel;
    private List<AttendanceMyEmployeeHourlyModel> listOfAttendanceMyEmployeeHourlyModel;
    private List<AttendanceMyEmployeeDailyModel> listOfAttendanceMyEmployeeDailyModel;
    private List<AttendanceMyEmployeeHourlyHeadersModel> listOfAttendanceMyEmployeeHourlyHeadersModel;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;
    private int numberOfHeaders = 2;
    private int hasHourlyAttendance = 0;
    private static Boolean error = true;
    private String errorMessage;
    private AttendanceEmployeeDailyExpandableHeaderItem attendanceEmployeeDailyTodayExpandableHeaderItem;
    private AttendanceEmployeeDailyExpandableHeaderItem attendanceEmployeeDailyPreviousExpandableHeaderItem;
    private AttendanceEmployeeDailySubItem attendanceEmployeeDailySubItem;
    private AttendanceEmployeeHourlyExpandableHeaderItem attendanceEmployeeHourlyCurrentExpandableHeaderItem;
    private AttendanceEmployeeHourlyExpandableHeaderItem attendanceEmployeeHourlyTodayExpandableHeaderItem;
    private AttendanceEmployeeHourlyExpandableHeaderItem attendanceEmployeeHourlyExpandableHeaderItem;
    private AttendanceEmployeeHourlySubItem attendanceEmployeeHourlySubItem;

    public DatabaseAttendanceEmployeeService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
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
                            attendanceMyEmployeeMainObjectModel = mGson.fromJson(response, AttendanceMyEmployeeMainObjectModel.class);
                            error = attendanceMyEmployeeMainObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key + "_" + String.valueOf(USER_ACCOUNT_ID) + "_" + String.valueOf(USER_SUB_ACCOUNT_TYPE);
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

                        params.put("employee_user_account_id", String.valueOf(USER_ACCOUNT_ID));
                        params.put("employee_user_sub_account_type", USER_SUB_ACCOUNT_TYPE);

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "employee_user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "employee_user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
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
                            attendanceMyEmployeeMainObjectModel = mGson.fromJson(response, AttendanceMyEmployeeMainObjectModel.class);
                            error = attendanceMyEmployeeMainObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key + "_" + String.valueOf(USER_ACCOUNT_ID) + "_" + String.valueOf(USER_SUB_ACCOUNT_TYPE);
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

                        params.put("employee_user_account_id", String.valueOf(USER_ACCOUNT_ID));
                        params.put("employee_user_sub_account_type", USER_SUB_ACCOUNT_TYPE);

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "employee_user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "employee_user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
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
    public void createAttendanceEmployeeDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                 final Boolean updateDatabase,
                                                 final Context context,
                                                 final AppFlexibleAdapter appFlexibleAdapter,
                                                 final View coordinatorLayout,
                                                 final TextView textViewInstruct,
                                                 final ImageView imageViewInstruct,
                                                 Boolean isOnline,
                                                 final AVLoadingIndicatorView avLoadingIndicatorView,
                                                 final int employeeUserAccountId,
                                                 final String employeeUserSubAccountType) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();

        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + "_" + String.valueOf(employeeUserAccountId) + "_" + String.valueOf(employeeUserSubAccountType);

        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + tempKey, 0);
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
                    isOnline, employeeUserAccountId, employeeUserSubAccountType);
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
                            isOnline, employeeUserAccountId, employeeUserSubAccountType);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, employeeUserAccountId,
                            employeeUserSubAccountType, swipeRefreshLayout, updateDatabase,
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
                        imageViewInstruct, textViewInstruct, employeeUserAccountId,
                        employeeUserSubAccountType, swipeRefreshLayout, updateDatabase,
                        avLoadingIndicatorView);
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
                                final int employeeUserAccountId,
                                final String employeeUserSubAccountType) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, employeeUserAccountId,
                                employeeUserSubAccountType, false);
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
                                    imageViewInstruct, textViewInstruct, employeeUserAccountId,
                                    employeeUserSubAccountType, swipeRefreshLayout, updateDatabase,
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

                        params.put("employee_user_account_id", String.valueOf(employeeUserAccountId));
                        params.put("employee_user_sub_account_type", employeeUserSubAccountType);

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "employee_user_account_id " + String.valueOf(employeeUserAccountId));
                        Log.d(TAG, "employee_user_sub_account_type " + employeeUserSubAccountType);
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
                        } else {
                            setSnackbar(coordinatorLayout, "Retying.. Attempt number " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                                coordinatorLayout, appFlexibleAdapter, employeeUserAccountId,
                                employeeUserSubAccountType, false);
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
                                    imageViewInstruct, textViewInstruct, employeeUserAccountId,
                                    employeeUserSubAccountType, swipeRefreshLayout, updateDatabase,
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

                        params.put("employee_user_account_id", String.valueOf(employeeUserAccountId));
                        params.put("employee_user_sub_account_type", employeeUserSubAccountType);

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "employee_user_account_id " + String.valueOf(employeeUserAccountId));
                        Log.d(TAG, "employee_user_sub_account_type " + employeeUserSubAccountType);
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
                        } else {
                            setSnackbar(coordinatorLayout, "Retying.. Attempt number " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                        imageViewInstruct, textViewInstruct, employeeUserAccountId,
                        employeeUserSubAccountType, swipeRefreshLayout, updateDatabase,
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
                                int employeeUserAccountId,
                                String employeeUserSubAccountType,
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                String tempKey = key + "_" + String.valueOf(employeeUserAccountId) + "_" + String.valueOf(employeeUserSubAccountType);
                General.saveResponse(response, tempKey, context);

                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            attendanceMyEmployeeMainObjectModel = mGson.fromJson(response, AttendanceMyEmployeeMainObjectModel.class);
            error = attendanceMyEmployeeMainObjectModel.isError();
            errorMessage = attendanceMyEmployeeMainObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (attendanceMyEmployeeMainObjectModel != null) {

                attendanceMyEmployeeObjectModel = attendanceMyEmployeeMainObjectModel.getAttendanceMyEmployeeObjectModel();
                if (attendanceMyEmployeeObjectModel != null) {

                    hasHourlyAttendance = attendanceMyEmployeeObjectModel.getHasHourlyAttendance();

                    if (hasHourlyAttendance > 0) {
                        if (listOfAttendanceMyEmployeeHourlyModel != null) {
                            listOfAttendanceMyEmployeeHourlyModel.clear();
                        }
                        listOfAttendanceMyEmployeeHourlyModel = attendanceMyEmployeeObjectModel.getListOfAttendanceMyEmployeeHourlyModel();
                        if (listOfAttendanceMyEmployeeHourlyModel != null) {
                            Log.d(TAG, "JSON listOfAttendanceMyEmployeeHourlyModel Response " + String.valueOf(listOfAttendanceMyEmployeeHourlyModel));
                            Log.d(TAG, "JSON listOfAttendanceMyEmployeeHourlyModel Size " + String.valueOf(listOfAttendanceMyEmployeeHourlyModel.size()));
                        }

                        if (listOfAttendanceMyEmployeeHourlyHeadersModel != null) {
                            listOfAttendanceMyEmployeeHourlyHeadersModel.clear();
                        }
                        listOfAttendanceMyEmployeeHourlyHeadersModel = attendanceMyEmployeeObjectModel.getListOfAttendanceMyEmployeeHourlyHeadersModel();
                        if (listOfAttendanceMyEmployeeHourlyHeadersModel != null) {
                            Log.d(TAG, "JSON listOfAttendanceMyEmployeeHourlyHeadersModel Response " + String.valueOf(listOfAttendanceMyEmployeeHourlyHeadersModel));
                            Log.d(TAG, "JSON listOfAttendanceMyEmployeeHourlyHeadersModel Size " + String.valueOf(listOfAttendanceMyEmployeeHourlyHeadersModel.size()));
                        }
                    } else {
                        if (listOfAttendanceMyEmployeeDailyModel != null) {
                            listOfAttendanceMyEmployeeDailyModel.clear();
                        }
                        listOfAttendanceMyEmployeeDailyModel = attendanceMyEmployeeObjectModel.getListOfAttendanceMyEmployeeDailyModel();
                        if (listOfAttendanceMyEmployeeDailyModel != null) {
                            Log.d(TAG, "JSON listOfAttendanceMyEmployeeDailyModel Response " + String.valueOf(listOfAttendanceMyEmployeeDailyModel));
                            Log.d(TAG, "JSON listOfAttendanceMyEmployeeDailyModel Size " + String.valueOf(listOfAttendanceMyEmployeeDailyModel.size()));
                        }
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
            if (hasHourlyAttendance > 0) {
                if (listOfAttendanceMyEmployeeHourlyModel != null) {

                    int listSize = listOfAttendanceMyEmployeeHourlyModel.size();
                    Log.d(TAG, "listOfAttendanceMyEmployeeHourlyModel listSize " + String.valueOf(listSize));
                    if (listSize > 0) {
                        int iteratorCurrent = 0;
                        for (int i = 0; i < listSize; i++) {
                            attendanceMyEmployeeHourlyModel = listOfAttendanceMyEmployeeHourlyModel.get(i);
                            if (iteratorCurrent == 0) {
                                attendanceEmployeeHourlyCurrentExpandableHeaderItem = new AttendanceEmployeeHourlyExpandableHeaderItem("EHT" + 1);
                            }
                            if (attendanceMyEmployeeHourlyModel.getIsToday() == 2) {
                                attendanceEmployeeHourlySubItem = new AttendanceEmployeeHourlySubItem(attendanceEmployeeHourlyCurrentExpandableHeaderItem.getId() + "-SBT" + i);
                                attendanceEmployeeHourlySubItem.setRootLayout(View.VISIBLE);
                                attendanceEmployeeHourlySubItem.setAttendanceTitle(attendanceMyEmployeeHourlyModel.getAttendanceTitle());
                                attendanceEmployeeHourlySubItem.setHourOfAttendance(attendanceMyEmployeeHourlyModel.getHourOfAttendance());
                                attendanceEmployeeHourlySubItem.setDateTag(attendanceMyEmployeeHourlyModel.getDateTag());
                                attendanceEmployeeHourlySubItem.setAttendanceTaken(attendanceMyEmployeeHourlyModel.getAttendanceTaken());
                                attendanceEmployeeHourlySubItem.setAttendanceTimeStart(attendanceMyEmployeeHourlyModel.getAttendanceTimeStart());
                                attendanceEmployeeHourlySubItem.setAttendanceTimeEnd(attendanceMyEmployeeHourlyModel.getAttendanceTimeEnd());
                                attendanceEmployeeHourlySubItem.setAttendanceTotal(attendanceMyEmployeeHourlyModel.getAttendanceTotal());
                                attendanceEmployeeHourlySubItem.setAttendancePresent(attendanceMyEmployeeHourlyModel.getAttendancePresent());
                                attendanceEmployeeHourlySubItem.setAttendanceAbsent(attendanceMyEmployeeHourlyModel.getAttendanceAbsent());
                                attendanceEmployeeHourlySubItem.setIsToday(attendanceMyEmployeeHourlyModel.getIsToday());
                                attendanceEmployeeHourlySubItem.setAttendanceState(attendanceMyEmployeeHourlyModel.getAttendanceState());
                                attendanceEmployeeHourlySubItem.setLateBy(attendanceMyEmployeeHourlyModel.getLateBy());
                                attendanceEmployeeHourlySubItem.setHeader(attendanceEmployeeHourlyCurrentExpandableHeaderItem);
                                attendanceEmployeeHourlyCurrentExpandableHeaderItem.addAttendanceEmployeeHourlySubItem(attendanceEmployeeHourlySubItem);
                                iteratorCurrent++;
                            }
                        }

                        if (iteratorCurrent > 0) {
                            attendanceEmployeeHourlyCurrentExpandableHeaderItem.setHeaderTitle("Current");
                            attendanceEmployeeHourlyExpandableHeaderItem.setDailyAttendanceState(5);
                            mItems.add(attendanceEmployeeHourlyCurrentExpandableHeaderItem);
                        }

                        int iteratorToday = 0;
                        for (int i = 0; i < listSize; i++) {
                            attendanceMyEmployeeHourlyModel = listOfAttendanceMyEmployeeHourlyModel.get(i);
                            if (iteratorToday == 0) {
                                attendanceEmployeeHourlyTodayExpandableHeaderItem = new AttendanceEmployeeHourlyExpandableHeaderItem("EHT" + 1);
                            }
                            if (attendanceMyEmployeeHourlyModel.getIsToday() == 1) {
                                attendanceEmployeeHourlySubItem = new AttendanceEmployeeHourlySubItem(attendanceEmployeeHourlyTodayExpandableHeaderItem.getId() + "-SBT" + i);
                                attendanceEmployeeHourlySubItem.setRootLayout(View.VISIBLE);
                                attendanceEmployeeHourlySubItem.setAttendanceTitle(attendanceMyEmployeeHourlyModel.getAttendanceTitle());
                                attendanceEmployeeHourlySubItem.setHourOfAttendance(attendanceMyEmployeeHourlyModel.getHourOfAttendance());
                                attendanceEmployeeHourlySubItem.setDateTag(attendanceMyEmployeeHourlyModel.getDateTag());
                                attendanceEmployeeHourlySubItem.setAttendanceTaken(attendanceMyEmployeeHourlyModel.getAttendanceTaken());
                                attendanceEmployeeHourlySubItem.setAttendanceTimeStart(attendanceMyEmployeeHourlyModel.getAttendanceTimeStart());
                                attendanceEmployeeHourlySubItem.setAttendanceTimeEnd(attendanceMyEmployeeHourlyModel.getAttendanceTimeEnd());
                                attendanceEmployeeHourlySubItem.setAttendanceTotal(attendanceMyEmployeeHourlyModel.getAttendanceTotal());
                                attendanceEmployeeHourlySubItem.setAttendancePresent(attendanceMyEmployeeHourlyModel.getAttendancePresent());
                                attendanceEmployeeHourlySubItem.setAttendanceAbsent(attendanceMyEmployeeHourlyModel.getAttendanceAbsent());
                                attendanceEmployeeHourlySubItem.setIsToday(attendanceMyEmployeeHourlyModel.getIsToday());
                                attendanceEmployeeHourlySubItem.setAttendanceState(attendanceMyEmployeeHourlyModel.getAttendanceState());
                                attendanceEmployeeHourlySubItem.setLateBy(attendanceMyEmployeeHourlyModel.getLateBy());
                                attendanceEmployeeHourlySubItem.setHeader(attendanceEmployeeHourlyTodayExpandableHeaderItem);
                                attendanceEmployeeHourlyTodayExpandableHeaderItem.addAttendanceEmployeeHourlySubItem(attendanceEmployeeHourlySubItem);
                                iteratorToday++;
                            }
                        }

                        if (iteratorToday > 0) {
                            attendanceEmployeeHourlyTodayExpandableHeaderItem.setHeaderTitle("Today");
                            attendanceEmployeeHourlyExpandableHeaderItem.setDailyAttendanceState(5);
                            mItems.add(attendanceEmployeeHourlyTodayExpandableHeaderItem);
                        }


                        int listSizeHeader = 0;
                        if (listOfAttendanceMyEmployeeHourlyHeadersModel != null) {
                            listSizeHeader = listOfAttendanceMyEmployeeHourlyHeadersModel.size();
                        }

                        String headerTitle = "";
                        int iteratorPrevious = 0;
                        int dailyAttendanceState = 0;
                        if (listSizeHeader > 0) {
                            for (int j = 0; j < listSizeHeader; j++) {
                                attendanceMyEmployeeHourlyHeadersModel = listOfAttendanceMyEmployeeHourlyHeadersModel.get(j);
                                headerTitle = attendanceMyEmployeeHourlyHeadersModel.getAttendanceDate();
                                dailyAttendanceState = attendanceMyEmployeeHourlyHeadersModel.getDailyAttendanceState();
                                attendanceEmployeeHourlyExpandableHeaderItem = new AttendanceEmployeeHourlyExpandableHeaderItem("EHP" + j);
                                iteratorPrevious = 0;
                                for (int i = 0; i < listSize; i++) {
                                    attendanceMyEmployeeHourlyModel = listOfAttendanceMyEmployeeHourlyModel.get(i);

                                    if (attendanceMyEmployeeHourlyModel.getIsToday() == 0) {
                                        if (attendanceMyEmployeeHourlyModel.getDateTag().equalsIgnoreCase(headerTitle)) {
                                            attendanceEmployeeHourlySubItem = new AttendanceEmployeeHourlySubItem(attendanceEmployeeHourlyExpandableHeaderItem.getId() + "-SBP" + i);
                                            attendanceEmployeeHourlySubItem.setRootLayout(View.VISIBLE);
                                            attendanceEmployeeHourlySubItem.setAttendanceTitle(attendanceMyEmployeeHourlyModel.getAttendanceTitle());
                                            attendanceEmployeeHourlySubItem.setHourOfAttendance(attendanceMyEmployeeHourlyModel.getHourOfAttendance());
                                            attendanceEmployeeHourlySubItem.setDateTag(attendanceMyEmployeeHourlyModel.getDateTag());
                                            attendanceEmployeeHourlySubItem.setAttendanceTaken(attendanceMyEmployeeHourlyModel.getAttendanceTaken());
                                            attendanceEmployeeHourlySubItem.setAttendanceTimeStart(attendanceMyEmployeeHourlyModel.getAttendanceTimeStart());
                                            attendanceEmployeeHourlySubItem.setAttendanceTimeEnd(attendanceMyEmployeeHourlyModel.getAttendanceTimeEnd());
                                            attendanceEmployeeHourlySubItem.setAttendanceTotal(attendanceMyEmployeeHourlyModel.getAttendanceTotal());
                                            attendanceEmployeeHourlySubItem.setAttendancePresent(attendanceMyEmployeeHourlyModel.getAttendancePresent());
                                            attendanceEmployeeHourlySubItem.setAttendanceAbsent(attendanceMyEmployeeHourlyModel.getAttendanceAbsent());
                                            attendanceEmployeeHourlySubItem.setIsToday(attendanceMyEmployeeHourlyModel.getIsToday());
                                            attendanceEmployeeHourlySubItem.setAttendanceState(attendanceMyEmployeeHourlyModel.getAttendanceState());
                                            attendanceEmployeeHourlySubItem.setLateBy(attendanceMyEmployeeHourlyModel.getLateBy());
                                            attendanceEmployeeHourlySubItem.setHeader(attendanceEmployeeHourlyExpandableHeaderItem);
                                            attendanceEmployeeHourlyExpandableHeaderItem.addAttendanceEmployeeHourlySubItem(attendanceEmployeeHourlySubItem);
                                            iteratorPrevious++;
                                        }
                                    }
                                }

                                if (iteratorPrevious > 0) {
                                    attendanceEmployeeHourlyExpandableHeaderItem.setHeaderTitle(headerTitle);
                                    attendanceEmployeeHourlyExpandableHeaderItem.setDailyAttendanceState(dailyAttendanceState);
                                    mItems.add(attendanceEmployeeHourlyExpandableHeaderItem);
                                }
                            }
                        }

                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);

                        if (mItems.isEmpty()) {
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.GONE);
                            textViewInstruct.setText("No lecture attendance records found.");
                            textViewInstruct.setTypeface(mTypefaceHeading);
                            textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                        }
                    } else {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No lecture attendance records found.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }
                } else {
                    if (updateDatabase) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.VISIBLE);
                        General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                    } else {
                        if (!usingSavedResponse) {
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                                    employeeUserAccountId,employeeUserSubAccountType, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                            Log.d(TAG, "errorMessage " + errorMessage);
                        }
                    }
                }
            } else {
                if (listOfAttendanceMyEmployeeDailyModel != null) {
                    int listSize = listOfAttendanceMyEmployeeDailyModel.size();
                    Log.d(TAG, "listOfAttendanceMyEmployeeDailyModel listSize " + String.valueOf(listSize));
                    if (listSize > 0) {
                        int iteratorToday = 0;
                        int iteratorPrevious = 0;
                        for (int i = 0; i < listSize; i++) {
                            attendanceMyEmployeeDailyModel = listOfAttendanceMyEmployeeDailyModel.get(i);
                            for (int j = 1; j <= numberOfHeaders; j++) {
                                switch (j) {
                                    case 1: {
                                        if (iteratorToday == 0) {
                                            attendanceEmployeeDailyTodayExpandableHeaderItem = new AttendanceEmployeeDailyExpandableHeaderItem("EH" + j);
                                        }
                                        if (attendanceMyEmployeeDailyModel.getIsToday() > 0) {
                                            attendanceEmployeeDailySubItem = new AttendanceEmployeeDailySubItem(attendanceEmployeeDailyTodayExpandableHeaderItem.getId() + "-SB" + i);
                                            attendanceEmployeeDailySubItem.setRootLayout(View.VISIBLE);
                                            attendanceEmployeeDailySubItem.setAttendanceTitle(attendanceMyEmployeeDailyModel.getAttendanceTitle());
                                            attendanceEmployeeDailySubItem.setAttendanceTaken(attendanceMyEmployeeDailyModel.getAttendanceTaken());
                                            attendanceEmployeeDailySubItem.setAttendanceTimeStart(attendanceMyEmployeeDailyModel.getAttendanceTimeStart());
                                            attendanceEmployeeDailySubItem.setAttendanceTimeEnd(attendanceMyEmployeeDailyModel.getAttendanceTimeEnd());
                                            attendanceEmployeeDailySubItem.setAttendanceTotal(attendanceMyEmployeeDailyModel.getAttendanceTotal());
                                            attendanceEmployeeDailySubItem.setAttendancePresent(attendanceMyEmployeeDailyModel.getAttendancePresent());
                                            attendanceEmployeeDailySubItem.setAttendanceAbsent(attendanceMyEmployeeDailyModel.getAttendanceAbsent());
                                            attendanceEmployeeDailySubItem.setIsToday(attendanceMyEmployeeDailyModel.getIsToday());
                                            attendanceEmployeeDailySubItem.setAttendanceState(attendanceMyEmployeeDailyModel.getAttendanceState());
                                            attendanceEmployeeDailySubItem.setLateBy(attendanceMyEmployeeDailyModel.getLateBy());
                                            attendanceEmployeeDailySubItem.setHeader(attendanceEmployeeDailyTodayExpandableHeaderItem);
                                            attendanceEmployeeDailyTodayExpandableHeaderItem.addAttendanceEmployeeDailySubItem(attendanceEmployeeDailySubItem);
                                            iteratorToday++;
                                        }
                                    }
                                    break;

                                    case 2: {
                                        if (iteratorPrevious == 0) {
                                            attendanceEmployeeDailyPreviousExpandableHeaderItem = new AttendanceEmployeeDailyExpandableHeaderItem("EH" + j);
                                        }
                                        if (attendanceMyEmployeeDailyModel.getIsToday() == 0) {
                                            attendanceEmployeeDailySubItem = new AttendanceEmployeeDailySubItem(attendanceEmployeeDailyPreviousExpandableHeaderItem.getId() + "-SB" + i);
                                            attendanceEmployeeDailySubItem.setRootLayout(View.VISIBLE);
                                            attendanceEmployeeDailySubItem.setAttendanceTitle(attendanceMyEmployeeDailyModel.getAttendanceTitle());
                                            attendanceEmployeeDailySubItem.setAttendanceTaken(attendanceMyEmployeeDailyModel.getAttendanceTaken());
                                            attendanceEmployeeDailySubItem.setAttendanceTimeStart(attendanceMyEmployeeDailyModel.getAttendanceTimeStart());
                                            attendanceEmployeeDailySubItem.setAttendanceTimeEnd(attendanceMyEmployeeDailyModel.getAttendanceTimeEnd());
                                            attendanceEmployeeDailySubItem.setAttendanceTotal(attendanceMyEmployeeDailyModel.getAttendanceTotal());
                                            attendanceEmployeeDailySubItem.setAttendancePresent(attendanceMyEmployeeDailyModel.getAttendancePresent());
                                            attendanceEmployeeDailySubItem.setAttendanceAbsent(attendanceMyEmployeeDailyModel.getAttendanceAbsent());
                                            attendanceEmployeeDailySubItem.setIsToday(attendanceMyEmployeeDailyModel.getIsToday());
                                            attendanceEmployeeDailySubItem.setAttendanceState(attendanceMyEmployeeDailyModel.getAttendanceState());
                                            attendanceEmployeeDailySubItem.setLateBy(attendanceMyEmployeeDailyModel.getLateBy());
                                            attendanceEmployeeDailySubItem.setHeader(attendanceEmployeeDailyPreviousExpandableHeaderItem);
                                            attendanceEmployeeDailyPreviousExpandableHeaderItem.addAttendanceEmployeeDailySubItem(attendanceEmployeeDailySubItem);
                                            iteratorPrevious++;
                                        }
                                    }
                                    break;
                                }
                            }
                        }

                        if (iteratorToday > 0) {
                            attendanceEmployeeDailyTodayExpandableHeaderItem.setHeaderTitle("Today");
                            mItems.add(attendanceEmployeeDailyTodayExpandableHeaderItem);
                        }

                        if (iteratorPrevious > 0) {
                            attendanceEmployeeDailyPreviousExpandableHeaderItem.setHeaderTitle("Previous");
                            mItems.add(attendanceEmployeeDailyPreviousExpandableHeaderItem);
                        }

                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);

                        if (mItems.isEmpty()) {
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.GONE);
                            textViewInstruct.setText("No daily attendance records found.");
                            textViewInstruct.setTypeface(mTypefaceHeading);
                            textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                        }
                    } else {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No daily attendance records found.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }
                } else {
                    if (updateDatabase) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.VISIBLE);
                        General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                    } else {
                        if (!usingSavedResponse) {
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                                    employeeUserAccountId,employeeUserSubAccountType, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                            Log.d(TAG, "errorMessage " + errorMessage);
                        }
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                        employeeUserAccountId,employeeUserSubAccountType, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                Log.d(TAG, "errorMessage " + errorMessage);
            }
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   int employeeUserAccountId,
                                   String employeeUserSubAccountType,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key + "_" + String.valueOf(employeeUserAccountId) + "_" + String.valueOf(employeeUserSubAccountType);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    employeeUserAccountId, employeeUserSubAccountType, true);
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
