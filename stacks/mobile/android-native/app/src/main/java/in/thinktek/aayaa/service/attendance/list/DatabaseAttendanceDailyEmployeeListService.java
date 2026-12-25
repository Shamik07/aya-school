package in.thinktek.aayaa.service.attendance.list;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_LIST_OF_EMPLOYEES_DAILY_ATTENDANCE;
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
import in.thinktek.aayaa.model.lists.attendance.list.AttendanceDailyEmployeeListModel;
import in.thinktek.aayaa.model.lists.attendance.list.AttendanceDailyEmployeeListObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.attendance.list.AttendanceDailyEmployeeListSimpleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAttendanceDailyEmployeeListService {
    private static SharedPreferences sharedPreferences;
    private static String userId;
    public static final String TAG = DatabaseAttendanceDailyEmployeeListService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonAttendanceDailyEmployeeList"+ userId + 
            String.valueOf(USER_PRIME_ID) + USER_SUB_ACCOUNT_TYPE + ATTENDANCE_LIST_OF_EMPLOYEES_DAILY_ATTENDANCE;
    private static String url = URL_API + ATTENDANCE_LIST_OF_EMPLOYEES_DAILY_ATTENDANCE;
    private static AttendanceDailyEmployeeListObjectModel attendanceDailyEmployeeListObjectModel;
    private List<AttendanceDailyEmployeeListModel> listOfAttendanceDailyEmployeeListModel;
    private AttendanceDailyEmployeeListModel attendanceDailyEmployeeListModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private AttendanceDailyEmployeeListSimpleItem attendanceDailyEmployeeListSimpleItem;
    private int updateFrequency = 5000; // 5 sec
    private boolean showSavedDataMessage = false;

    public DatabaseAttendanceDailyEmployeeListService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createAttendanceDailyEmployeeListDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                         final Boolean updateDatabase,
                                                         final Context context,
                                                         final AppFlexibleAdapter appFlexibleAdapter,
                                                         final CoordinatorLayout coordinatorLayout,
                                                         final TextView textViewInstruct,
                                                         final ImageView imageViewInstruct,
                                                         Boolean isOnline,
                                                         final AVLoadingIndicatorView avLoadingIndicatorView,
                                                         final int employeeAttendanceDailyId) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.notifyDataSetChanged();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key + String.valueOf(employeeAttendanceDailyId);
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
                    isOnline,employeeAttendanceDailyId);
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
                            isOnline,employeeAttendanceDailyId);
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
                            employeeAttendanceDailyId);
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
                        updateDatabase, avLoadingIndicatorView,employeeAttendanceDailyId);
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
                                final int employeeAttendanceDailyId) {
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,
                                employeeAttendanceDailyId);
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
                                    updateDatabase, avLoadingIndicatorView,employeeAttendanceDailyId);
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

                        params.put("employee_attendance_daily_id", String.valueOf(employeeAttendanceDailyId));
                        Log.d(TAG, "employee_attendance_daily_id " + String.valueOf(employeeAttendanceDailyId));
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
                                employeeAttendanceDailyId);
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
                                    employeeAttendanceDailyId);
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

                        params.put("employee_attendance_daily_id", String.valueOf(employeeAttendanceDailyId));
                        Log.d(TAG, "employee_attendance_daily_id " + String.valueOf(employeeAttendanceDailyId));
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
                        employeeAttendanceDailyId);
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
                                int employeeAttendanceDailyId) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            attendanceDailyEmployeeListObjectModel = mGson.fromJson(response, AttendanceDailyEmployeeListObjectModel.class);
            error = attendanceDailyEmployeeListObjectModel.isError();
            errorMessage = attendanceDailyEmployeeListObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key + String.valueOf(employeeAttendanceDailyId);
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (attendanceDailyEmployeeListObjectModel != null) {
                Log.d(TAG, "JSON AttendanceDailyEmployeeListObjectModel Response " + String.valueOf(response));

                if (listOfAttendanceDailyEmployeeListModel != null) {
                    listOfAttendanceDailyEmployeeListModel.clear();
                }

                listOfAttendanceDailyEmployeeListModel = attendanceDailyEmployeeListObjectModel.getListOfAttendanceDailyEmployeeListModel();
                if (listOfAttendanceDailyEmployeeListModel != null) {
                    Log.d(TAG, "JSON listOfAttendanceDailyEmployeeListModel Response " + String.valueOf(listOfAttendanceDailyEmployeeListModel));
                    Log.d(TAG, "JSON listOfAttendanceDailyEmployeeListModel Size " + String.valueOf(listOfAttendanceDailyEmployeeListModel.size()));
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
            if (listOfAttendanceDailyEmployeeListModel != null) {
                int listSize = listOfAttendanceDailyEmployeeListModel.size();
                Log.d(TAG, "listOfAttendanceDailyEmployeeListModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                        int iterator = 0;
                    for (int i = 0; i < listSize; i++) {
                            attendanceDailyEmployeeListModel = listOfAttendanceDailyEmployeeListModel.get(i);
                            attendanceDailyEmployeeListSimpleItem = new AttendanceDailyEmployeeListSimpleItem("SI" + i);
                            attendanceDailyEmployeeListSimpleItem.setRootLayout(View.VISIBLE);
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance1(attendanceDailyEmployeeListModel.getEmployeeDayAttendance1());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance2(attendanceDailyEmployeeListModel.getEmployeeDayAttendance2());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance3(attendanceDailyEmployeeListModel.getEmployeeDayAttendance3());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance4(attendanceDailyEmployeeListModel.getEmployeeDayAttendance4());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance5(attendanceDailyEmployeeListModel.getEmployeeDayAttendance5());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance6(attendanceDailyEmployeeListModel.getEmployeeDayAttendance6());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance7(attendanceDailyEmployeeListModel.getEmployeeDayAttendance7());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance8(attendanceDailyEmployeeListModel.getEmployeeDayAttendance8());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance9(attendanceDailyEmployeeListModel.getEmployeeDayAttendance9());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayAttendance10(attendanceDailyEmployeeListModel.getEmployeeDayAttendance10());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag1(attendanceDailyEmployeeListModel.getEmployeeDayTag1());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag2(attendanceDailyEmployeeListModel.getEmployeeDayTag2());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag3(attendanceDailyEmployeeListModel.getEmployeeDayTag3());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag4(attendanceDailyEmployeeListModel.getEmployeeDayTag4());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag5(attendanceDailyEmployeeListModel.getEmployeeDayTag5());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag6(attendanceDailyEmployeeListModel.getEmployeeDayTag6());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag7(attendanceDailyEmployeeListModel.getEmployeeDayTag7());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag8(attendanceDailyEmployeeListModel.getEmployeeDayTag8());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag9(attendanceDailyEmployeeListModel.getEmployeeDayTag9());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeDayTag10(attendanceDailyEmployeeListModel.getEmployeeDayTag10());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeUserName(attendanceDailyEmployeeListModel.getEmployeeUserName());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeUserAbb(attendanceDailyEmployeeListModel.getEmployeeUserAbb());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeUserHasImage(attendanceDailyEmployeeListModel.getEmployeeUserHasImage());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeUserImageLink(attendanceDailyEmployeeListModel.getEmployeeUserImageLink());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeUserSubAccountType(attendanceDailyEmployeeListModel.getEmployeeUserSubAccountType());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeIsExpected(attendanceDailyEmployeeListModel.getEmployeeIsExpected());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeJobTitle(attendanceDailyEmployeeListModel.getEmployeeJobTitle());
                            attendanceDailyEmployeeListSimpleItem.setShiftStartFinal(attendanceDailyEmployeeListModel.getShiftStartFinal());
                            attendanceDailyEmployeeListSimpleItem.setAttendanceDailyEmployeeListId(attendanceDailyEmployeeListModel.getEmployeeListDailyAttendanceId());
                            attendanceDailyEmployeeListSimpleItem.setAttendanceTaken(attendanceDailyEmployeeListModel.getAttendanceTaken());
                            attendanceDailyEmployeeListSimpleItem.setEmployeeIsPresent(attendanceDailyEmployeeListModel.getEmployeeIsPresent());
                            attendanceDailyEmployeeListSimpleItem.setUserIsOnline(attendanceDailyEmployeeListModel.getUserIsOnline());
                            attendanceDailyEmployeeListSimpleItem.setIsExpired(attendanceDailyEmployeeListModel.getIsExpired());
                            attendanceDailyEmployeeListSimpleItem.setIsLive(attendanceDailyEmployeeListModel.getIsLive());
                            attendanceDailyEmployeeListSimpleItem.setIsPending(attendanceDailyEmployeeListModel.getIsPending());
                            attendanceDailyEmployeeListSimpleItem.setIsLate(attendanceDailyEmployeeListModel.getIsLate());
                            attendanceDailyEmployeeListSimpleItem.setCoordinatorLayout(coordinatorLayout);
                            mItems.add(attendanceDailyEmployeeListSimpleItem);
                            iterator++;
                        }

                    if(iterator > 0){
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
                                employeeAttendanceDailyId);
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
                            employeeAttendanceDailyId);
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
                                   int employeeAttendanceDailyId){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        String defaultValue = "Empty";
        String tempKey = key + String.valueOf(employeeAttendanceDailyId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,true,
                    employeeAttendanceDailyId);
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
