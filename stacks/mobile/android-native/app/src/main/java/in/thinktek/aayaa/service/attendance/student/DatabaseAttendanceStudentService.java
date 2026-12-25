package in.thinktek.aayaa.service.attendance.student;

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
import in.thinktek.aayaa.model.lists.attendance.student.my.AttendanceMyStudentDailyModel;
import in.thinktek.aayaa.model.lists.attendance.student.my.AttendanceMyStudentLectureHeadersModel;
import in.thinktek.aayaa.model.lists.attendance.student.my.AttendanceMyStudentLectureModel;
import in.thinktek.aayaa.model.lists.attendance.student.my.AttendanceMyStudentMainObjectModel;
import in.thinktek.aayaa.model.lists.attendance.student.my.AttendanceMyStudentObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.attendance.student.my.AttendanceStudentDailyExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.attendance.student.my.AttendanceStudentDailySubItem;
import in.thinktek.aayaa.viewholder.attendance.student.my.AttendanceStudentLectureExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.attendance.student.my.AttendanceStudentLectureSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAttendanceStudentService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseAttendanceStudentService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonAttendanceStudent" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID)
            + String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + ATTENDANCE_STUDENT_ATTENDANCE;
    private static String url = URL_API + ATTENDANCE_STUDENT_ATTENDANCE;
    private static AttendanceMyStudentObjectModel attendanceMyStudentObjectModel;
    private static AttendanceMyStudentMainObjectModel attendanceMyStudentMainObjectModel;
    private AttendanceMyStudentLectureModel attendanceMyStudentLectureModel;
    private AttendanceMyStudentDailyModel attendanceMyStudentDailyModel;
    private AttendanceMyStudentLectureHeadersModel attendanceMyStudentLectureHeadersModel;
    private List<AttendanceMyStudentLectureModel> listOfAttendanceMyStudentLectureModel;
    private List<AttendanceMyStudentDailyModel> listOfAttendanceMyStudentDailyModel;
    private List<AttendanceMyStudentLectureHeadersModel> listOfAttendanceMyStudentLectureHeadersModel;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;
    private int studentId = 0;
    private int numberOfHeaders = 2;
    private int hasLectureAttendance = 0;
    private static Boolean error = true;
    private String errorMessage;
    private AttendanceStudentDailyExpandableHeaderItem attendanceStudentDailyTodayExpandableHeaderItem;
    private AttendanceStudentDailyExpandableHeaderItem attendanceStudentDailyPreviousExpandableHeaderItem;
    private AttendanceStudentDailySubItem attendanceStudentDailySubItem;
    private AttendanceStudentLectureExpandableHeaderItem attendanceStudentLectureTodayExpandableHeaderItem;
    private AttendanceStudentLectureExpandableHeaderItem attendanceStudentLectureExpandableHeaderItem;
    private AttendanceStudentLectureSubItem attendanceStudentLectureSubItem;

    public DatabaseAttendanceStudentService() {
    }
    
	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context){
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
                            attendanceMyStudentMainObjectModel = mGson.fromJson(response, AttendanceMyStudentMainObjectModel.class);
                            error = attendanceMyStudentMainObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key + "_" + String.valueOf(USER_ACCOUNT_ID);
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

                        params.put("student_id", String.valueOf(USER_ACCOUNT_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "student_id " + String.valueOf(USER_ACCOUNT_ID));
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
                            attendanceMyStudentMainObjectModel = mGson.fromJson(response, AttendanceMyStudentMainObjectModel.class);
                            error = attendanceMyStudentMainObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key + "_" + String.valueOf(USER_ACCOUNT_ID);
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

                        params.put("student_id", String.valueOf(USER_ACCOUNT_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "student_id " + String.valueOf(USER_ACCOUNT_ID));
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
    public void createAttendanceStudentDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                           final Boolean updateDatabase,
                                           final Context context,
                                           final AppFlexibleAdapter appFlexibleAdapter,
                                           final View coordinatorLayout,
                                           final TextView textViewInstruct,
                                           final ImageView imageViewInstruct,
                                           Boolean isOnline,
                                           final AVLoadingIndicatorView avLoadingIndicatorView,
                                           final int selectId) {
        this.studentId = selectId;

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();

        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + "_" + String.valueOf(studentId);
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
                    isOnline, studentId);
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
                            isOnline, studentId);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, studentId,
                            swipeRefreshLayout, updateDatabase,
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
                        imageViewInstruct, textViewInstruct, studentId,
                        swipeRefreshLayout, updateDatabase,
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
                                final int studentId) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, studentId, false);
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
                                    imageViewInstruct, textViewInstruct, studentId,
                                    swipeRefreshLayout, updateDatabase,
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

                        params.put("student_id", String.valueOf(studentId));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "student_id " + String.valueOf(studentId));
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
                                coordinatorLayout, appFlexibleAdapter, studentId, false);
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
                                    imageViewInstruct, textViewInstruct, studentId,
                                    swipeRefreshLayout, updateDatabase,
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

                        params.put("student_id", String.valueOf(studentId));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "student_id " + String.valueOf(studentId));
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
                        imageViewInstruct, textViewInstruct, studentId,
                        swipeRefreshLayout, updateDatabase,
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
                                int studentId,
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                String tempKey = key + "_" + String.valueOf(studentId);
                General.saveResponse(response, tempKey, context);

                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            attendanceMyStudentMainObjectModel = mGson.fromJson(response, AttendanceMyStudentMainObjectModel.class);
            error = attendanceMyStudentMainObjectModel.isError();
            errorMessage = attendanceMyStudentMainObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (attendanceMyStudentMainObjectModel != null) {

                attendanceMyStudentObjectModel = attendanceMyStudentMainObjectModel.getAttendanceMyStudentObjectModel();
                if(attendanceMyStudentObjectModel != null){

                    hasLectureAttendance = attendanceMyStudentObjectModel.getHasLectureAttendance();

                    if(hasLectureAttendance > 0){
                        if (listOfAttendanceMyStudentLectureModel != null) {
                            listOfAttendanceMyStudentLectureModel.clear();
                        }
                        listOfAttendanceMyStudentLectureModel = attendanceMyStudentObjectModel.getListOfAttendanceMyStudentLectureModel();
                        if (listOfAttendanceMyStudentLectureModel != null) {
                            Log.d(TAG, "JSON listOfAttendanceMyStudentLectureModel Response " + String.valueOf(listOfAttendanceMyStudentLectureModel));
                            Log.d(TAG, "JSON listOfAttendanceMyStudentLectureModel Size " + String.valueOf(listOfAttendanceMyStudentLectureModel.size()));
                        }

                        if (listOfAttendanceMyStudentLectureHeadersModel != null) {
                            listOfAttendanceMyStudentLectureHeadersModel.clear();
                        }
                        listOfAttendanceMyStudentLectureHeadersModel = attendanceMyStudentObjectModel.getListOfAttendanceMyStudentLectureHeadersModel();
                        if (listOfAttendanceMyStudentLectureHeadersModel != null) {
                            Log.d(TAG, "JSON listOfAttendanceMyStudentLectureHeadersModel Response " + String.valueOf(listOfAttendanceMyStudentLectureHeadersModel));
                            Log.d(TAG, "JSON listOfAttendanceMyStudentLectureHeadersModel Size " + String.valueOf(listOfAttendanceMyStudentLectureHeadersModel.size()));
                        }
                    }else{
                        if (listOfAttendanceMyStudentDailyModel != null) {
                            listOfAttendanceMyStudentDailyModel.clear();
                        }
                        listOfAttendanceMyStudentDailyModel = attendanceMyStudentObjectModel.getListOfAttendanceMyStudentDailyModel();
                        if (listOfAttendanceMyStudentDailyModel != null) {
                            Log.d(TAG, "JSON listOfAttendanceMyStudentDailyModel Response " + String.valueOf(listOfAttendanceMyStudentDailyModel));
                            Log.d(TAG, "JSON listOfAttendanceMyStudentDailyModel Size " + String.valueOf(listOfAttendanceMyStudentDailyModel.size()));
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
            if(hasLectureAttendance > 0){
                if (listOfAttendanceMyStudentLectureModel != null) {

                    int listSize = listOfAttendanceMyStudentLectureModel.size();
                    Log.d(TAG, "listOfAttendanceMyStudentLectureModel listSize " + String.valueOf(listSize));
                    if (listSize > 0) {
                        int iteratorToday = 0;
                        for (int i = 0; i < listSize; i++) {
                            attendanceMyStudentLectureModel = listOfAttendanceMyStudentLectureModel.get(i);
                            if(iteratorToday == 0){
                                attendanceStudentLectureTodayExpandableHeaderItem = new AttendanceStudentLectureExpandableHeaderItem("EHT" + 1);
                            }
                            if(attendanceMyStudentLectureModel.getIsToday() > 0){
                                attendanceStudentLectureSubItem = new AttendanceStudentLectureSubItem(attendanceStudentLectureTodayExpandableHeaderItem.getId() + "-SBT" + i);
                                attendanceStudentLectureSubItem.setRootLayout(View.VISIBLE);
                                attendanceStudentLectureSubItem.setAttendanceTitle(attendanceMyStudentLectureModel.getAttendanceTitle());
                                attendanceStudentLectureSubItem.setTeacherName(attendanceMyStudentLectureModel.getTeacherName());
                                attendanceStudentLectureSubItem.setTeacherHasImage(attendanceMyStudentLectureModel.getTeacherHasImage());
                                attendanceStudentLectureSubItem.setTeacherImageLink(attendanceMyStudentLectureModel.getTeacherImageLink());
                                attendanceStudentLectureSubItem.setTeacherAbb(attendanceMyStudentLectureModel.getTeacherAbb());
                                attendanceStudentLectureSubItem.setAttendanceTaken(attendanceMyStudentLectureModel.getAttendanceTaken());
                                attendanceStudentLectureSubItem.setAttendanceTimeStart(attendanceMyStudentLectureModel.getAttendanceTimeStart());
                                attendanceStudentLectureSubItem.setAttendanceTimeEnd(attendanceMyStudentLectureModel.getAttendanceTimeEnd());
                                attendanceStudentLectureSubItem.setAttendanceTotal(attendanceMyStudentLectureModel.getAttendanceTotal());
                                attendanceStudentLectureSubItem.setAttendancePresent(attendanceMyStudentLectureModel.getAttendancePresent());
                                attendanceStudentLectureSubItem.setAttendanceAbsent(attendanceMyStudentLectureModel.getAttendanceAbsent());
                                attendanceStudentLectureSubItem.setIsToday(attendanceMyStudentLectureModel.getIsToday());
                                attendanceStudentLectureSubItem.setPeriodNumber(attendanceMyStudentLectureModel.getPeriodNumber());
                                attendanceStudentLectureSubItem.setSubjectTitle(attendanceMyStudentLectureModel.getSubjectTitle());
                                attendanceStudentLectureSubItem.setAttendanceState(attendanceMyStudentLectureModel.getAttendanceState());
                                attendanceStudentLectureSubItem.setSubjectImageLink(attendanceMyStudentLectureModel.getSubjectImageLink());
                                attendanceStudentLectureSubItem.setSubjectAbb(attendanceMyStudentLectureModel.getSubjectAbb());
                                attendanceStudentLectureSubItem.setSubjectHasImage(attendanceMyStudentLectureModel.getSubjectHasImage());
                                attendanceStudentLectureSubItem.setSessionId(attendanceMyStudentLectureModel.getSessionId());
                                attendanceStudentLectureSubItem.setLateBy(attendanceMyStudentLectureModel.getLateBy());
                                attendanceStudentLectureSubItem.setAttendanceDate(attendanceMyStudentLectureModel.getAttendanceDate());
                                attendanceStudentLectureSubItem.setLateBy(attendanceMyStudentLectureModel.getLateBy());
                                attendanceStudentLectureSubItem.setHeader(attendanceStudentLectureTodayExpandableHeaderItem);
                                attendanceStudentLectureTodayExpandableHeaderItem.addAttendanceStudentLectureSubItem(attendanceStudentLectureSubItem);
                                iteratorToday++;
                            }
                        }

                        if(iteratorToday > 0){
                            attendanceStudentLectureTodayExpandableHeaderItem.setHeaderTitle("Today");
                            attendanceStudentLectureTodayExpandableHeaderItem.setDailyAttendanceState(5);
                            mItems.add(attendanceStudentLectureTodayExpandableHeaderItem);
                        }


                        int listSizeHeader = 0;
                        if(listOfAttendanceMyStudentLectureHeadersModel != null){
                            listSizeHeader = listOfAttendanceMyStudentLectureHeadersModel.size();
                        }

                        String headerTitle = "";
                        int iteratorPrevious = 0;
                        int dailyAttendanceState = 0;
                        if(listSizeHeader > 0){
                            for (int j = 0; j < listSizeHeader; j++) {
                                attendanceMyStudentLectureHeadersModel = listOfAttendanceMyStudentLectureHeadersModel.get(j);
                                headerTitle = attendanceMyStudentLectureHeadersModel.getAttendanceDate();
                                dailyAttendanceState = attendanceMyStudentLectureHeadersModel.getDailyAttendanceState();
                                attendanceStudentLectureExpandableHeaderItem = new AttendanceStudentLectureExpandableHeaderItem("EHP" + j);
                                iteratorPrevious = 0;
                                for (int i = 0; i < listSize; i++) {
                                    attendanceMyStudentLectureModel = listOfAttendanceMyStudentLectureModel.get(i);
                                    
                                    if(attendanceMyStudentLectureModel.getIsToday() == 0){
                                        if(attendanceMyStudentLectureModel.getAttendanceDate().equalsIgnoreCase(headerTitle)){
                                            attendanceStudentLectureSubItem = new AttendanceStudentLectureSubItem(attendanceStudentLectureExpandableHeaderItem.getId() + "-SBP" + i);
                                            attendanceStudentLectureSubItem.setRootLayout(View.VISIBLE);
                                            attendanceStudentLectureSubItem.setAttendanceTitle(attendanceMyStudentLectureModel.getAttendanceTitle());
                                            attendanceStudentLectureSubItem.setTeacherName(attendanceMyStudentLectureModel.getTeacherName());
                                            attendanceStudentLectureSubItem.setTeacherHasImage(attendanceMyStudentLectureModel.getTeacherHasImage());
                                            attendanceStudentLectureSubItem.setTeacherImageLink(attendanceMyStudentLectureModel.getTeacherImageLink());
                                            attendanceStudentLectureSubItem.setTeacherAbb(attendanceMyStudentLectureModel.getTeacherAbb());
                                            attendanceStudentLectureSubItem.setAttendanceTaken(attendanceMyStudentLectureModel.getAttendanceTaken());
                                            attendanceStudentLectureSubItem.setAttendanceTimeStart(attendanceMyStudentLectureModel.getAttendanceTimeStart());
                                            attendanceStudentLectureSubItem.setAttendanceTimeEnd(attendanceMyStudentLectureModel.getAttendanceTimeEnd());
                                            attendanceStudentLectureSubItem.setAttendanceTotal(attendanceMyStudentLectureModel.getAttendanceTotal());
                                            attendanceStudentLectureSubItem.setAttendancePresent(attendanceMyStudentLectureModel.getAttendancePresent());
                                            attendanceStudentLectureSubItem.setAttendanceAbsent(attendanceMyStudentLectureModel.getAttendanceAbsent());
                                            attendanceStudentLectureSubItem.setIsToday(attendanceMyStudentLectureModel.getIsToday());
                                            attendanceStudentLectureSubItem.setPeriodNumber(attendanceMyStudentLectureModel.getPeriodNumber());
                                            attendanceStudentLectureSubItem.setSubjectTitle(attendanceMyStudentLectureModel.getSubjectTitle());
                                            attendanceStudentLectureSubItem.setAttendanceState(attendanceMyStudentLectureModel.getAttendanceState());
                                            attendanceStudentLectureSubItem.setSubjectImageLink(attendanceMyStudentLectureModel.getSubjectImageLink());
                                            attendanceStudentLectureSubItem.setSubjectAbb(attendanceMyStudentLectureModel.getSubjectAbb());
                                            attendanceStudentLectureSubItem.setSubjectHasImage(attendanceMyStudentLectureModel.getSubjectHasImage());
                                            attendanceStudentLectureSubItem.setSessionId(attendanceMyStudentLectureModel.getSessionId());
                                            attendanceStudentLectureSubItem.setLateBy(attendanceMyStudentLectureModel.getLateBy());
                                            attendanceStudentLectureSubItem.setAttendanceDate(attendanceMyStudentLectureModel.getAttendanceDate());
                                            attendanceStudentLectureSubItem.setLateBy(attendanceMyStudentLectureModel.getLateBy());
                                            attendanceStudentLectureSubItem.setHeader(attendanceStudentLectureExpandableHeaderItem);
                                            attendanceStudentLectureExpandableHeaderItem.addAttendanceStudentLectureSubItem(attendanceStudentLectureSubItem);
                                            iteratorPrevious++;
                                        }
                                    }
                                }
                                
                                if(iteratorPrevious > 0){
                                    attendanceStudentLectureExpandableHeaderItem.setHeaderTitle(headerTitle);
                                    attendanceStudentLectureExpandableHeaderItem.setDailyAttendanceState(dailyAttendanceState);
                                    mItems.add(attendanceStudentLectureExpandableHeaderItem);
                                }
                            }
                        }

                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);

                        if(mItems.isEmpty()){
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
                                    studentId, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                            Log.d(TAG, "errorMessage " + errorMessage);
                        }
                    }
                }
            }else{
                if (listOfAttendanceMyStudentDailyModel != null) {
                    int listSize = listOfAttendanceMyStudentDailyModel.size();
                    Log.d(TAG, "listOfAttendanceMyStudentDailyModel listSize " + String.valueOf(listSize));
                    if (listSize > 0) {
                        int iteratorToday = 0;
                        int iteratorPrevious = 0;
                        for (int i = 0; i < listSize; i++) {
                            attendanceMyStudentDailyModel = listOfAttendanceMyStudentDailyModel.get(i);
                            for (int j = 1; j <= numberOfHeaders; j++) {
                                switch (j) {
                                    case 1: {
                                        if(iteratorToday == 0){
                                            attendanceStudentDailyTodayExpandableHeaderItem = new AttendanceStudentDailyExpandableHeaderItem("EH" + j);
                                        }
                                        if(attendanceMyStudentDailyModel.getIsToday() > 0){
                                            attendanceStudentDailySubItem = new AttendanceStudentDailySubItem(attendanceStudentDailyTodayExpandableHeaderItem.getId() + "-SB" + i);
                                            attendanceStudentDailySubItem.setRootLayout(View.VISIBLE);
                                            attendanceStudentDailySubItem.setAttendanceTitle(attendanceMyStudentDailyModel.getAttendanceTitle());
                                            attendanceStudentDailySubItem.setDivisionName(attendanceMyStudentDailyModel.getDivisionName());
                                            attendanceStudentDailySubItem.setDivisionHasImage(attendanceMyStudentDailyModel.getDivisionHasImage());
                                            attendanceStudentDailySubItem.setDivisionImageLink(attendanceMyStudentDailyModel.getDivisionImageLink());
                                            attendanceStudentDailySubItem.setDivisionAbb(attendanceMyStudentDailyModel.getDivisionAbb());
                                            attendanceStudentDailySubItem.setAttendanceTaken(attendanceMyStudentDailyModel.getAttendanceTaken());
                                            attendanceStudentDailySubItem.setAttendanceTimeStart(attendanceMyStudentDailyModel.getAttendanceTimeStart());
                                            attendanceStudentDailySubItem.setAttendanceTimeEnd(attendanceMyStudentDailyModel.getAttendanceTimeEnd());
                                            attendanceStudentDailySubItem.setAttendanceTotal(attendanceMyStudentDailyModel.getAttendanceTotal());
                                            attendanceStudentDailySubItem.setAttendancePresent(attendanceMyStudentDailyModel.getAttendancePresent());
                                            attendanceStudentDailySubItem.setAttendanceAbsent(attendanceMyStudentDailyModel.getAttendanceAbsent());
                                            attendanceStudentDailySubItem.setIsToday(attendanceMyStudentDailyModel.getIsToday());
                                            attendanceStudentDailySubItem.setAttendanceState(attendanceMyStudentDailyModel.getAttendanceState());
                                            attendanceStudentDailySubItem.setLateBy(attendanceMyStudentDailyModel.getLateBy());
                                            attendanceStudentDailySubItem.setHeader(attendanceStudentDailyTodayExpandableHeaderItem);
                                            attendanceStudentDailyTodayExpandableHeaderItem.addAttendanceStudentDailySubItem(attendanceStudentDailySubItem);
                                            iteratorToday++;
                                        }
                                    }break;

                                    case 2: {
                                        if(iteratorPrevious == 0){
                                            attendanceStudentDailyPreviousExpandableHeaderItem = new AttendanceStudentDailyExpandableHeaderItem("EH" + j);
                                        }
                                        if(attendanceMyStudentDailyModel.getIsToday() == 0){
                                            attendanceStudentDailySubItem = new AttendanceStudentDailySubItem(attendanceStudentDailyPreviousExpandableHeaderItem.getId() + "-SB" + i);
                                            attendanceStudentDailySubItem.setRootLayout(View.VISIBLE);
                                            attendanceStudentDailySubItem.setAttendanceTitle(attendanceMyStudentDailyModel.getAttendanceTitle());
                                            attendanceStudentDailySubItem.setDivisionName(attendanceMyStudentDailyModel.getDivisionName());
                                            attendanceStudentDailySubItem.setDivisionHasImage(attendanceMyStudentDailyModel.getDivisionHasImage());
                                            attendanceStudentDailySubItem.setDivisionImageLink(attendanceMyStudentDailyModel.getDivisionImageLink());
                                            attendanceStudentDailySubItem.setDivisionAbb(attendanceMyStudentDailyModel.getDivisionAbb());
                                            attendanceStudentDailySubItem.setAttendanceTaken(attendanceMyStudentDailyModel.getAttendanceTaken());
                                            attendanceStudentDailySubItem.setAttendanceTimeStart(attendanceMyStudentDailyModel.getAttendanceTimeStart());
                                            attendanceStudentDailySubItem.setAttendanceTimeEnd(attendanceMyStudentDailyModel.getAttendanceTimeEnd());
                                            attendanceStudentDailySubItem.setAttendanceTotal(attendanceMyStudentDailyModel.getAttendanceTotal());
                                            attendanceStudentDailySubItem.setAttendancePresent(attendanceMyStudentDailyModel.getAttendancePresent());
                                            attendanceStudentDailySubItem.setAttendanceAbsent(attendanceMyStudentDailyModel.getAttendanceAbsent());
                                            attendanceStudentDailySubItem.setIsToday(attendanceMyStudentDailyModel.getIsToday());
                                            attendanceStudentDailySubItem.setAttendanceState(attendanceMyStudentDailyModel.getAttendanceState());
                                            attendanceStudentDailySubItem.setLateBy(attendanceMyStudentDailyModel.getLateBy());
                                            attendanceStudentDailySubItem.setHeader(attendanceStudentDailyPreviousExpandableHeaderItem);
                                            attendanceStudentDailyPreviousExpandableHeaderItem.addAttendanceStudentDailySubItem(attendanceStudentDailySubItem);
                                            iteratorPrevious++;
                                        }
                                    }break;
                                }
                            }
                        }

                        if(iteratorToday > 0){
                            attendanceStudentDailyTodayExpandableHeaderItem.setHeaderTitle("Today");
                            mItems.add(attendanceStudentDailyTodayExpandableHeaderItem);
                        }

                        if(iteratorPrevious > 0){
                            attendanceStudentDailyPreviousExpandableHeaderItem.setHeaderTitle("Previous");
                            mItems.add(attendanceStudentDailyPreviousExpandableHeaderItem);
                        }

                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);

                        if(mItems.isEmpty()){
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
                                    studentId, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                            Log.d(TAG, "errorMessage " + errorMessage);
                        }
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                        studentId, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                Log.d(TAG, "errorMessage " + errorMessage);
            }
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   int studentId,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key + "_" + String.valueOf(studentId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    studentId, true);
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
