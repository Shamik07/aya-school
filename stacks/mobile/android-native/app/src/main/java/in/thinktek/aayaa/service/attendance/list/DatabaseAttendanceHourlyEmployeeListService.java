package in.thinktek.aayaa.service.attendance.list;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_LIST_OF_EMPLOYEES_HOURLY_ATTENDANCE;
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
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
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
import in.thinktek.aayaa.model.lists.attendance.list.AttendanceHourlyEmployeeListModel;
import in.thinktek.aayaa.model.lists.attendance.list.AttendanceHourlyEmployeeListObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.attendance.list.AttendanceHourlyEmployeeListSimpleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAttendanceHourlyEmployeeListService {
    private static SharedPreferences sharedPreferences;
    private static String userId;
    public static final String TAG = DatabaseAttendanceHourlyEmployeeListService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonAttendanceHourlyEmployeeList"+ userId +
            String.valueOf(USER_PRIME_ID) + USER_SUB_ACCOUNT_TYPE + ATTENDANCE_LIST_OF_EMPLOYEES_HOURLY_ATTENDANCE;
    private static String url = URL_API + ATTENDANCE_LIST_OF_EMPLOYEES_HOURLY_ATTENDANCE;
    private AttendanceHourlyEmployeeListObjectModel attendanceHourlyEmployeeListObjectModel;
    private List<AttendanceHourlyEmployeeListModel> listOfAttendanceHourlyEmployeeListModel;
    private AttendanceHourlyEmployeeListModel attendanceHourlyEmployeeListModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private AttendanceHourlyEmployeeListSimpleItem attendanceHourlyEmployeeListSimpleItem;
    private int updateFrequency = 5000; // 5 sec
    private boolean showSavedDataMessage = false;

    public DatabaseAttendanceHourlyEmployeeListService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createAttendanceHourlyEmployeeListDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                         final Boolean updateDatabase,
                                                         final Context context,
                                                         final AppFlexibleAdapter appFlexibleAdapter,
                                                         final CoordinatorLayout coordinatorLayout,
                                                         final TextView textViewInstruct,
                                                         final ImageView imageViewInstruct,
                                                         Boolean isOnline,
                                                         final AVLoadingIndicatorView avLoadingIndicatorView,
                                                         final int employeeAttendanceHourlyId) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.notifyDataSetChanged();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key + String.valueOf(employeeAttendanceHourlyId);
        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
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
                    isOnline,employeeAttendanceHourlyId);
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
                            isOnline,employeeAttendanceHourlyId);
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
                            employeeAttendanceHourlyId);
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
                        updateDatabase, avLoadingIndicatorView,employeeAttendanceHourlyId);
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
                                final int employeeAttendanceHourlyId) {
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,
                                employeeAttendanceHourlyId);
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
                                    updateDatabase, avLoadingIndicatorView,employeeAttendanceHourlyId);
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

                        params.put("attendance_hourly_id", String.valueOf(employeeAttendanceHourlyId));
                        Log.d(TAG, "attendance_hourly_id " + String.valueOf(employeeAttendanceHourlyId));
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
                                coordinatorLayout, appFlexibleAdapter, false,
                                employeeAttendanceHourlyId);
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
                                    updateDatabase, avLoadingIndicatorView,
                                    employeeAttendanceHourlyId);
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

                        params.put("attendance_hourly_id", String.valueOf(employeeAttendanceHourlyId));
                        Log.d(TAG, "attendance_hourly_id " + String.valueOf(employeeAttendanceHourlyId));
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
                appFlexibleAdapter.notifyDataSetChanged();
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        employeeAttendanceHourlyId);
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
                                int employeeAttendanceHourlyId) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            attendanceHourlyEmployeeListObjectModel = mGson.fromJson(response, AttendanceHourlyEmployeeListObjectModel.class);
            error = attendanceHourlyEmployeeListObjectModel.isError();
            errorMessage = attendanceHourlyEmployeeListObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key + String.valueOf(employeeAttendanceHourlyId);
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (attendanceHourlyEmployeeListObjectModel != null) {
                Log.d(TAG, "JSON AttendanceHourlyEmployeeListObjectModel Response " + String.valueOf(response));

                if (listOfAttendanceHourlyEmployeeListModel != null) {
                    listOfAttendanceHourlyEmployeeListModel.clear();
                }

                listOfAttendanceHourlyEmployeeListModel = attendanceHourlyEmployeeListObjectModel.getListOfAttendanceHourlyEmployeeListModel();
                if (listOfAttendanceHourlyEmployeeListModel != null) {
                    Log.d(TAG, "JSON listOfAttendanceHourlyEmployeeListModel Response " + String.valueOf(listOfAttendanceHourlyEmployeeListModel));
                    Log.d(TAG, "JSON listOfAttendanceHourlyEmployeeListModel Size " + String.valueOf(listOfAttendanceHourlyEmployeeListModel.size()));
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
            if (listOfAttendanceHourlyEmployeeListModel != null) {
                int listSize = listOfAttendanceHourlyEmployeeListModel.size();
                Log.d(TAG, "listOfAttendanceDailyEmployeeListModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    int iterator = 0;
                    for (int i = 0; i < listSize; i++) {
                        attendanceHourlyEmployeeListModel = listOfAttendanceHourlyEmployeeListModel.get(i);
                        attendanceHourlyEmployeeListSimpleItem = new AttendanceHourlyEmployeeListSimpleItem("SI" + i);
                        attendanceHourlyEmployeeListSimpleItem.setRootLayout(View.VISIBLE);
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance1(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance1());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance2(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance2());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance3(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance3());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance4(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance4());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance5(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance5());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance6(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance6());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance7(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance7());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance8(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance8());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance9(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance9());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayAttendance10(attendanceHourlyEmployeeListModel.getEmployeeDayAttendance10());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag1(attendanceHourlyEmployeeListModel.getEmployeeDayTag1());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag2(attendanceHourlyEmployeeListModel.getEmployeeDayTag2());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag3(attendanceHourlyEmployeeListModel.getEmployeeDayTag3());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag4(attendanceHourlyEmployeeListModel.getEmployeeDayTag4());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag5(attendanceHourlyEmployeeListModel.getEmployeeDayTag5());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag6(attendanceHourlyEmployeeListModel.getEmployeeDayTag6());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag7(attendanceHourlyEmployeeListModel.getEmployeeDayTag7());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag8(attendanceHourlyEmployeeListModel.getEmployeeDayTag8());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag9(attendanceHourlyEmployeeListModel.getEmployeeDayTag9());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeDayTag10(attendanceHourlyEmployeeListModel.getEmployeeDayTag10());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeUserName(attendanceHourlyEmployeeListModel.getEmployeeUserName());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeUserAbb(attendanceHourlyEmployeeListModel.getEmployeeUserAbb());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeUserHasImage(attendanceHourlyEmployeeListModel.getEmployeeUserHasImage());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeUserImageLink(attendanceHourlyEmployeeListModel.getEmployeeUserImageLink());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeUserSubAccountType(attendanceHourlyEmployeeListModel.getEmployeeUserSubAccountType());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeIsExpected(attendanceHourlyEmployeeListModel.getEmployeeIsExpected());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeJobTitle(attendanceHourlyEmployeeListModel.getEmployeeJobTitle());
                        attendanceHourlyEmployeeListSimpleItem.setShiftStartFinal(attendanceHourlyEmployeeListModel.getShiftStartFinal());
                        attendanceHourlyEmployeeListSimpleItem.setAttendanceHourlyEmployeeListId(attendanceHourlyEmployeeListModel.getEmployeeListHourlyAttendanceId());
                        attendanceHourlyEmployeeListSimpleItem.setAttendanceTaken(attendanceHourlyEmployeeListModel.getAttendanceTaken());
                        attendanceHourlyEmployeeListSimpleItem.setEmployeeIsPresent(attendanceHourlyEmployeeListModel.getEmployeeIsPresent());
                        attendanceHourlyEmployeeListSimpleItem.setUserIsOnline(attendanceHourlyEmployeeListModel.getUserIsOnline());
                        attendanceHourlyEmployeeListSimpleItem.setAttendanceHour(attendanceHourlyEmployeeListModel.getAttendanceHour());
                        attendanceHourlyEmployeeListSimpleItem.setNumberOfShiftHours(attendanceHourlyEmployeeListModel.getNumberOfShiftHours());
                        attendanceHourlyEmployeeListSimpleItem.setCoordinatorLayout(coordinatorLayout);
                        mItems.add(attendanceHourlyEmployeeListSimpleItem);
                        appFlexibleAdapter.notifyItemInserted(i);
                        iterator++;
                    }

                    if(iterator > 0){
                        appFlexibleAdapter.notifyDataSetChanged();
                        appFlexibleAdapter.updateDataSet(mItems,true);
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }else{
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No employees found.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context,
                                ColorProvider.ColorPrimaryText()));
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No employees found.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimaryText()));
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
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                                employeeAttendanceHourlyId);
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
                            context, imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                            employeeAttendanceHourlyId);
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
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   int employeeAttendanceHourlyId){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        String defaultValue = "Empty";
        String tempKey = key + String.valueOf(employeeAttendanceHourlyId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,true,
                    employeeAttendanceHourlyId);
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
