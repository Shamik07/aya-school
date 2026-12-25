package in.thinktek.aayaa.service.assignment;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_STUDENT_LIST_ASSIGNMENT;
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
import in.thinktek.aayaa.model.lists.assignment.AssignmentListOfStudentsMainObjectModel;
import in.thinktek.aayaa.model.lists.assignment.AssignmentListOfStudentsModel;
import in.thinktek.aayaa.model.lists.assignment.AssignmentListOfStudentsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.assignment.AssignmentListOfStudentsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.assignment.AssignmentListOfStudentsSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAssignmentListOfStudentsService {
    private static SharedPreferences sharedPreferences;
    private static String userId;
    public static final String TAG = DatabaseAssignmentListOfStudentsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonAssignmentListOfStudents" + userId + String.valueOf(USER_PRIME_ID) + String.valueOf(USER_ACCOUNT_ID)
            + USER_SUB_ACCOUNT_TYPE + ASSIGNMENT_STUDENT_LIST_ASSIGNMENT;
    private static String url = URL_API + ASSIGNMENT_STUDENT_LIST_ASSIGNMENT;
    private static AssignmentListOfStudentsMainObjectModel assignmentListOfStudentsMainObjectModel;
    private List<AssignmentListOfStudentsModel> listOfAssignmentListOfStudentsModel;
    private AssignmentListOfStudentsObjectModel assignmentListOfStudentsObjectModel;
    private AssignmentListOfStudentsModel assignmentListOfStudentsModel;
    private AssignmentListOfStudentsExpandableHeaderItem assignmentListOfStudentsPendingOverdueExpandableHeaderItem;
    private AssignmentListOfStudentsExpandableHeaderItem assignmentListOfStudentsSubmittedExpandableHeaderItem;
    private AssignmentListOfStudentsExpandableHeaderItem assignmentListOfStudentsResubmissionsExpandableHeaderItem;
    private AssignmentListOfStudentsExpandableHeaderItem assignmentListOfStudentsCheckedExpandableHeaderItem;
    private AssignmentListOfStudentsSubItem assignmentListOfStudentsSubItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static int updateFrequency = 10000; // 10 seconds
    private boolean showSavedDataMessage = false;
    private static int assignmentId = 0;

    private int canEdit;
    private int assignmentHasOnlineSubmission;
    private int hasGrading;
    private int maxGrade;
    private int passingGrade;
    private int checkForPlagiarism;
    private int isExpired;
    private int isClosed;

    public DatabaseAssignmentListOfStudentsService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    public static void initializeAssignmentListOfStudentsDatabase(final Context context) {
        boolean isOnline;
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        Log.d(TAG, "Initialized url " + url);
        isOnline = General.isOnline();
        if (isOnline) {
            performInitialCall(context);
        }
    }

    private static void performInitialCall(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        assignmentListOfStudentsMainObjectModel = mGson.fromJson(response, AssignmentListOfStudentsMainObjectModel.class);
                        error = assignmentListOfStudentsMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key + String.valueOf(assignmentId);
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


                    params.put("assignment_id", String.valueOf(assignmentId));
                    Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                        assignmentListOfStudentsMainObjectModel = mGson.fromJson(response, AssignmentListOfStudentsMainObjectModel.class);
                        error = assignmentListOfStudentsMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key + String.valueOf(assignmentId);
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

                    params.put("assignment_id", String.valueOf(assignmentId));
                    Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
    public void createAssignmentListOfStudentsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                     final Boolean updateDatabase,
                                                     final Context context,
                                                     final AppFlexibleAdapter appFlexibleAdapter,
                                                     final View coordinatorLayout,
                                                     final TextView textViewInstruct,
                                                     final ImageView imageViewInstruct,
                                                     Boolean isOnline,
                                                     final AVLoadingIndicatorView avLoadingIndicatorView,
                                                     final int assignmentId) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");

        mItems.clear();
        appFlexibleAdapter.notifyDataSetChanged();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + String.valueOf(assignmentId);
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
                    isOnline,assignmentId);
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
                            isOnline,assignmentId);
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
                            updateDatabase,assignmentId);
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
                        swipeRefreshLayout, avLoadingIndicatorView,
                        updateDatabase,assignmentId);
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
                                final int assignmentId) {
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
                                assignmentId);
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
                                    avLoadingIndicatorView, updateDatabase, assignmentId);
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

                        params.put("assignment_id", String.valueOf(assignmentId));
                        Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                                assignmentId);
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
                                    avLoadingIndicatorView, updateDatabase, assignmentId);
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

                        params.put("assignment_id", String.valueOf(assignmentId));
                        Log.d(TAG, "assignment_id " + String.valueOf(assignmentId));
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
                        assignmentId);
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
                                int assignmentId) {
        swipeRefreshLayout.setRefreshing(false);
        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            assignmentListOfStudentsMainObjectModel = mGson.fromJson(response, AssignmentListOfStudentsMainObjectModel.class);
            error = assignmentListOfStudentsMainObjectModel.isError();
            errorMessage = assignmentListOfStudentsMainObjectModel.getErrorMessage();
            assignmentListOfStudentsObjectModel = assignmentListOfStudentsMainObjectModel.getAssignmentListOfStudentsObjectModel();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    String tempKey = key + String.valueOf(assignmentId);
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if(assignmentListOfStudentsObjectModel != null){
                canEdit = assignmentListOfStudentsObjectModel.getCanEdit();
                assignmentHasOnlineSubmission = assignmentListOfStudentsObjectModel.getAssignmentHasOnlineSubmission();
                hasGrading = assignmentListOfStudentsObjectModel.getHasGrading();
                maxGrade = assignmentListOfStudentsObjectModel.getMaxGrade();
                passingGrade = assignmentListOfStudentsObjectModel.getPassingGrade();
                checkForPlagiarism = assignmentListOfStudentsObjectModel.getCheckForPlagiarism();
                isExpired = assignmentListOfStudentsObjectModel.getIsExpired();
                isClosed = assignmentListOfStudentsObjectModel.getIsClosed();

                listOfAssignmentListOfStudentsModel = assignmentListOfStudentsObjectModel.getListOfAssignmentListOfStudentsModel();
                if(listOfAssignmentListOfStudentsModel != null) {
                    Log.d(TAG, "JSON listOfAssignmentListOfStudentsModel Response " + String.valueOf(listOfAssignmentListOfStudentsModel));
                    Log.d(TAG, "JSON listOfAssignmentListOfStudentsModel Size " + String.valueOf(listOfAssignmentListOfStudentsModel.size()));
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
            if (listOfAssignmentListOfStudentsModel != null) {
                int listSize = listOfAssignmentListOfStudentsModel.size();
                if (listSize > 0) {
                    assignmentListOfStudentsPendingOverdueExpandableHeaderItem = new AssignmentListOfStudentsExpandableHeaderItem("EH" + 0);
                    assignmentListOfStudentsSubmittedExpandableHeaderItem = new AssignmentListOfStudentsExpandableHeaderItem("EH" + 1);
                    assignmentListOfStudentsResubmissionsExpandableHeaderItem = new AssignmentListOfStudentsExpandableHeaderItem("EH" + 2);
                    assignmentListOfStudentsCheckedExpandableHeaderItem = new AssignmentListOfStudentsExpandableHeaderItem("EH" + 3);
                    int iteratorChecked = 0;
                    int iteratorResubmission = 0;
                    int iteratorSubmitted = 0;
                    int iteratorPendingOverdue = 0;
                    for (int j = 0; j < listSize; j++) {
                        assignmentListOfStudentsModel = listOfAssignmentListOfStudentsModel.get(j);
                        if (assignmentListOfStudentsModel.getCheckedByTeacher() == 1 && assignmentListOfStudentsModel.getIsResubmission() == 0) {
                            /*Checked*/
                            assignmentListOfStudentsSubItem = new AssignmentListOfStudentsSubItem(assignmentListOfStudentsCheckedExpandableHeaderItem.getId() + "-SB" + j);
                            assignmentListOfStudentsSubItem.setRootLayout(View.VISIBLE);
                            assignmentListOfStudentsSubItem.setCanEdit(canEdit);
                            assignmentListOfStudentsSubItem.setAssignmentHasOnlineSubmission(assignmentHasOnlineSubmission);
                            assignmentListOfStudentsSubItem.setHasGrading(hasGrading);
                            assignmentListOfStudentsSubItem.setMaxGrade(maxGrade);
                            assignmentListOfStudentsSubItem.setPassingGrade(passingGrade);
                            assignmentListOfStudentsSubItem.setCheckForPlagiarism(checkForPlagiarism);
                            assignmentListOfStudentsSubItem.setIsExpired(isExpired);
                            assignmentListOfStudentsSubItem.setAssignmentId(assignmentId);
                            assignmentListOfStudentsSubItem.setAssignmentResultId(assignmentListOfStudentsModel.getAssignmentResultId());
                            assignmentListOfStudentsSubItem.setStudentRollNumber(assignmentListOfStudentsModel.getStudentRollNumber());
                            assignmentListOfStudentsSubItem.setStudentName(assignmentListOfStudentsModel.getStudentName());
                            assignmentListOfStudentsSubItem.setStudentHasImage(assignmentListOfStudentsModel.getStudentHasImage());
                            assignmentListOfStudentsSubItem.setStudentImageLink(assignmentListOfStudentsModel.getStudentImageLink());
                            assignmentListOfStudentsSubItem.setStudentAbb(assignmentListOfStudentsModel.getStudentAbb());
                            assignmentListOfStudentsSubItem.setStudentUserSubAccountType(assignmentListOfStudentsModel.getStudentUserSubAccountType());
                            assignmentListOfStudentsSubItem.setRank(assignmentListOfStudentsModel.getRank());
                            assignmentListOfStudentsSubItem.setGrade(assignmentListOfStudentsModel.getGrade());
                            assignmentListOfStudentsSubItem.setCompletedByStudent(assignmentListOfStudentsModel.getCompletedByStudent());
                            assignmentListOfStudentsSubItem.setCheckedByTeacher(assignmentListOfStudentsModel.getCheckedByTeacher());
                            assignmentListOfStudentsSubItem.setTeacherHasCommented(assignmentListOfStudentsModel.getTeacherHasCommented());
                            assignmentListOfStudentsSubItem.setTeacherComment(assignmentListOfStudentsModel.getTeacherComment());
                            assignmentListOfStudentsSubItem.setIsPending(assignmentListOfStudentsModel.getIsPending());
                            assignmentListOfStudentsSubItem.setIsResubmission(assignmentListOfStudentsModel.getIsResubmission());
                            assignmentListOfStudentsSubItem.setStudentSubmissionLink(assignmentListOfStudentsModel.getStudentSubmissionLink());
                            assignmentListOfStudentsSubItem.setCheckedForPlagiarism(assignmentListOfStudentsModel.getCheckedForPlagiarism());
                            assignmentListOfStudentsSubItem.setPlagiarismResultLink(assignmentListOfStudentsModel.getPlagiarismResultLink());
                            assignmentListOfStudentsSubItem.setPlagiarismResult(assignmentListOfStudentsModel.getPlagiarismResult());
                            assignmentListOfStudentsSubItem.setAttendanceToday(assignmentListOfStudentsModel.getAttendanceToday());
                            assignmentListOfStudentsSubItem.setHeader(assignmentListOfStudentsCheckedExpandableHeaderItem);
                            assignmentListOfStudentsCheckedExpandableHeaderItem.addExamSectionResultsSubItem(assignmentListOfStudentsSubItem);
                            iteratorChecked++;
                        } else if(assignmentListOfStudentsModel.getCheckedByTeacher() == 1 && assignmentListOfStudentsModel.getIsResubmission() == 1){
                            /*Resubmission*/
                            assignmentListOfStudentsSubItem = new AssignmentListOfStudentsSubItem(assignmentListOfStudentsResubmissionsExpandableHeaderItem.getId() + "-SB" + j);
                            assignmentListOfStudentsSubItem.setRootLayout(View.VISIBLE);
                            assignmentListOfStudentsSubItem.setCanEdit(canEdit);
                            assignmentListOfStudentsSubItem.setAssignmentHasOnlineSubmission(assignmentHasOnlineSubmission);
                            assignmentListOfStudentsSubItem.setHasGrading(hasGrading);
                            assignmentListOfStudentsSubItem.setMaxGrade(maxGrade);
                            assignmentListOfStudentsSubItem.setPassingGrade(passingGrade);
                            assignmentListOfStudentsSubItem.setCheckForPlagiarism(checkForPlagiarism);
                            assignmentListOfStudentsSubItem.setIsExpired(isExpired);
                            assignmentListOfStudentsSubItem.setAssignmentId(assignmentId);
                            assignmentListOfStudentsSubItem.setAssignmentResultId(assignmentListOfStudentsModel.getAssignmentResultId());
                            assignmentListOfStudentsSubItem.setStudentRollNumber(assignmentListOfStudentsModel.getStudentRollNumber());
                            assignmentListOfStudentsSubItem.setStudentName(assignmentListOfStudentsModel.getStudentName());
                            assignmentListOfStudentsSubItem.setStudentHasImage(assignmentListOfStudentsModel.getStudentHasImage());
                            assignmentListOfStudentsSubItem.setStudentImageLink(assignmentListOfStudentsModel.getStudentImageLink());
                            assignmentListOfStudentsSubItem.setStudentAbb(assignmentListOfStudentsModel.getStudentAbb());
                            assignmentListOfStudentsSubItem.setStudentUserSubAccountType(assignmentListOfStudentsModel.getStudentUserSubAccountType());
                            assignmentListOfStudentsSubItem.setRank(assignmentListOfStudentsModel.getRank());
                            assignmentListOfStudentsSubItem.setGrade(assignmentListOfStudentsModel.getGrade());
                            assignmentListOfStudentsSubItem.setCompletedByStudent(assignmentListOfStudentsModel.getCompletedByStudent());
                            assignmentListOfStudentsSubItem.setCheckedByTeacher(assignmentListOfStudentsModel.getCheckedByTeacher());
                            assignmentListOfStudentsSubItem.setTeacherHasCommented(assignmentListOfStudentsModel.getTeacherHasCommented());
                            assignmentListOfStudentsSubItem.setTeacherComment(assignmentListOfStudentsModel.getTeacherComment());
                            assignmentListOfStudentsSubItem.setIsPending(assignmentListOfStudentsModel.getIsPending());
                            assignmentListOfStudentsSubItem.setIsResubmission(assignmentListOfStudentsModel.getIsResubmission());
                            assignmentListOfStudentsSubItem.setStudentSubmissionLink(assignmentListOfStudentsModel.getStudentSubmissionLink());
                            assignmentListOfStudentsSubItem.setCheckedForPlagiarism(assignmentListOfStudentsModel.getCheckedForPlagiarism());
                            assignmentListOfStudentsSubItem.setPlagiarismResultLink(assignmentListOfStudentsModel.getPlagiarismResultLink());
                            assignmentListOfStudentsSubItem.setPlagiarismResult(assignmentListOfStudentsModel.getPlagiarismResult());
                            assignmentListOfStudentsSubItem.setAttendanceToday(assignmentListOfStudentsModel.getAttendanceToday());
                            assignmentListOfStudentsSubItem.setHeader(assignmentListOfStudentsResubmissionsExpandableHeaderItem);
                            assignmentListOfStudentsResubmissionsExpandableHeaderItem.addExamSectionResultsSubItem(assignmentListOfStudentsSubItem);
                            iteratorResubmission++;
                        }else if(assignmentListOfStudentsModel.getCheckedByTeacher() == 0 && assignmentListOfStudentsModel.getIsPending() == 0){
                            /*Submitted*/
                            assignmentListOfStudentsSubItem = new AssignmentListOfStudentsSubItem(assignmentListOfStudentsSubmittedExpandableHeaderItem.getId() + "-SB" + j);
                            assignmentListOfStudentsSubItem.setRootLayout(View.VISIBLE);
                            assignmentListOfStudentsSubItem.setCanEdit(canEdit);
                            assignmentListOfStudentsSubItem.setAssignmentHasOnlineSubmission(assignmentHasOnlineSubmission);
                            assignmentListOfStudentsSubItem.setHasGrading(hasGrading);
                            assignmentListOfStudentsSubItem.setMaxGrade(maxGrade);
                            assignmentListOfStudentsSubItem.setPassingGrade(passingGrade);
                            assignmentListOfStudentsSubItem.setCheckForPlagiarism(checkForPlagiarism);
                            assignmentListOfStudentsSubItem.setIsExpired(isExpired);
                            assignmentListOfStudentsSubItem.setAssignmentId(assignmentId);
                            assignmentListOfStudentsSubItem.setAssignmentResultId(assignmentListOfStudentsModel.getAssignmentResultId());
                            assignmentListOfStudentsSubItem.setStudentRollNumber(assignmentListOfStudentsModel.getStudentRollNumber());
                            assignmentListOfStudentsSubItem.setStudentName(assignmentListOfStudentsModel.getStudentRollNumber());
                            assignmentListOfStudentsSubItem.setStudentHasImage(assignmentListOfStudentsModel.getStudentHasImage());
                            assignmentListOfStudentsSubItem.setStudentImageLink(assignmentListOfStudentsModel.getStudentImageLink());
                            assignmentListOfStudentsSubItem.setStudentAbb(assignmentListOfStudentsModel.getStudentAbb());
                            assignmentListOfStudentsSubItem.setStudentUserSubAccountType(assignmentListOfStudentsModel.getStudentUserSubAccountType());
                            assignmentListOfStudentsSubItem.setRank(assignmentListOfStudentsModel.getRank());
                            assignmentListOfStudentsSubItem.setGrade(assignmentListOfStudentsModel.getGrade());
                            assignmentListOfStudentsSubItem.setCompletedByStudent(assignmentListOfStudentsModel.getCompletedByStudent());
                            assignmentListOfStudentsSubItem.setCheckedByTeacher(assignmentListOfStudentsModel.getCheckedByTeacher());
                            assignmentListOfStudentsSubItem.setTeacherHasCommented(assignmentListOfStudentsModel.getTeacherHasCommented());
                            assignmentListOfStudentsSubItem.setTeacherComment(assignmentListOfStudentsModel.getTeacherComment());
                            assignmentListOfStudentsSubItem.setIsPending(assignmentListOfStudentsModel.getIsPending());
                            assignmentListOfStudentsSubItem.setIsResubmission(assignmentListOfStudentsModel.getIsResubmission());
                            assignmentListOfStudentsSubItem.setStudentSubmissionLink(assignmentListOfStudentsModel.getStudentSubmissionLink());
                            assignmentListOfStudentsSubItem.setCheckedForPlagiarism(assignmentListOfStudentsModel.getCheckedForPlagiarism());
                            assignmentListOfStudentsSubItem.setPlagiarismResultLink(assignmentListOfStudentsModel.getPlagiarismResultLink());
                            assignmentListOfStudentsSubItem.setPlagiarismResult(assignmentListOfStudentsModel.getPlagiarismResult());
                            assignmentListOfStudentsSubItem.setAttendanceToday(assignmentListOfStudentsModel.getAttendanceToday());
                            assignmentListOfStudentsSubItem.setHeader(assignmentListOfStudentsSubmittedExpandableHeaderItem);
                            assignmentListOfStudentsSubmittedExpandableHeaderItem.addExamSectionResultsSubItem(assignmentListOfStudentsSubItem);
                            iteratorSubmitted++;
                        }else{
                            /*Pending or Overdue*/
                            assignmentListOfStudentsSubItem = new AssignmentListOfStudentsSubItem(assignmentListOfStudentsPendingOverdueExpandableHeaderItem.getId() + "-SB" + j);
                            assignmentListOfStudentsSubItem.setRootLayout(View.VISIBLE);
                            assignmentListOfStudentsSubItem.setCanEdit(canEdit);
                            assignmentListOfStudentsSubItem.setAssignmentHasOnlineSubmission(assignmentHasOnlineSubmission);
                            assignmentListOfStudentsSubItem.setHasGrading(hasGrading);
                            assignmentListOfStudentsSubItem.setMaxGrade(maxGrade);
                            assignmentListOfStudentsSubItem.setPassingGrade(passingGrade);
                            assignmentListOfStudentsSubItem.setCheckForPlagiarism(checkForPlagiarism);
                            assignmentListOfStudentsSubItem.setIsExpired(isExpired);
                            assignmentListOfStudentsSubItem.setAssignmentId(assignmentId);
                            assignmentListOfStudentsSubItem.setAssignmentResultId(assignmentListOfStudentsModel.getAssignmentResultId());
                            assignmentListOfStudentsSubItem.setStudentRollNumber(assignmentListOfStudentsModel.getStudentRollNumber());
                            assignmentListOfStudentsSubItem.setStudentName(assignmentListOfStudentsModel.getStudentRollNumber());
                            assignmentListOfStudentsSubItem.setStudentHasImage(assignmentListOfStudentsModel.getStudentHasImage());
                            assignmentListOfStudentsSubItem.setStudentImageLink(assignmentListOfStudentsModel.getStudentImageLink());
                            assignmentListOfStudentsSubItem.setStudentAbb(assignmentListOfStudentsModel.getStudentAbb());
                            assignmentListOfStudentsSubItem.setStudentUserSubAccountType(assignmentListOfStudentsModel.getStudentUserSubAccountType());
                            assignmentListOfStudentsSubItem.setRank(assignmentListOfStudentsModel.getRank());
                            assignmentListOfStudentsSubItem.setGrade(assignmentListOfStudentsModel.getGrade());
                            assignmentListOfStudentsSubItem.setCompletedByStudent(assignmentListOfStudentsModel.getCompletedByStudent());
                            assignmentListOfStudentsSubItem.setCheckedByTeacher(assignmentListOfStudentsModel.getCheckedByTeacher());
                            assignmentListOfStudentsSubItem.setTeacherHasCommented(assignmentListOfStudentsModel.getTeacherHasCommented());
                            assignmentListOfStudentsSubItem.setTeacherComment(assignmentListOfStudentsModel.getTeacherComment());
                            assignmentListOfStudentsSubItem.setIsPending(assignmentListOfStudentsModel.getIsPending());
                            assignmentListOfStudentsSubItem.setIsResubmission(assignmentListOfStudentsModel.getIsResubmission());
                            assignmentListOfStudentsSubItem.setStudentSubmissionLink(assignmentListOfStudentsModel.getStudentSubmissionLink());
                            assignmentListOfStudentsSubItem.setCheckedForPlagiarism(assignmentListOfStudentsModel.getCheckedForPlagiarism());
                            assignmentListOfStudentsSubItem.setPlagiarismResultLink(assignmentListOfStudentsModel.getPlagiarismResultLink());
                            assignmentListOfStudentsSubItem.setPlagiarismResult(assignmentListOfStudentsModel.getPlagiarismResult());
                            assignmentListOfStudentsSubItem.setAttendanceToday(assignmentListOfStudentsModel.getAttendanceToday());
                            assignmentListOfStudentsSubItem.setHeader(assignmentListOfStudentsPendingOverdueExpandableHeaderItem);
                            assignmentListOfStudentsPendingOverdueExpandableHeaderItem.addExamSectionResultsSubItem(assignmentListOfStudentsSubItem);
                            iteratorPendingOverdue++;
                        }
                    }

                    if (iteratorSubmitted > 0) {
                        assignmentListOfStudentsSubmittedExpandableHeaderItem.setHeaderTitle("Submitted");
                        mItems.add(assignmentListOfStudentsSubmittedExpandableHeaderItem);
                    }

                    if (iteratorPendingOverdue > 0) {
                        if(isExpired > 0){
                            assignmentListOfStudentsPendingOverdueExpandableHeaderItem.setHeaderTitle("Overdue");
                        }else{
                            assignmentListOfStudentsPendingOverdueExpandableHeaderItem.setHeaderTitle("Pending");
                        }

                        mItems.add(assignmentListOfStudentsPendingOverdueExpandableHeaderItem);
                    }

                    if (iteratorResubmission > 0) {
                        assignmentListOfStudentsResubmissionsExpandableHeaderItem.setHeaderTitle("Resubmission");
                        mItems.add(assignmentListOfStudentsResubmissionsExpandableHeaderItem);
                    }

                    if (iteratorChecked > 0) {
                        assignmentListOfStudentsCheckedExpandableHeaderItem.setHeaderTitle("Checked");
                        mItems.add(assignmentListOfStudentsCheckedExpandableHeaderItem);
                    }

                    if (mItems.isEmpty()) {
                        Log.d(TAG, "No students found");
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No students found");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    } else {
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    }
                } else {
                    Log.d(TAG, "No students found");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No students found");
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
                    if (!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                avLoadingIndicatorView, updateDatabase, assignmentId);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        assignmentId);
                Log.d(TAG, "Error " + errorMessage);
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
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   Boolean updateDatabase,
                                   int assignmentId) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");
        String defaultValue = "Empty";
        String tempKey = key + String.valueOf(assignmentId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    assignmentId);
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
