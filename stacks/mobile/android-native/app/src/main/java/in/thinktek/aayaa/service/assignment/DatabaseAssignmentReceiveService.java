package in.thinktek.aayaa.service.assignment;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_LIST_OF_ASSIGNMENTS;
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
import in.thinktek.aayaa.model.lists.assignment.AssignmentReceiveModel;
import in.thinktek.aayaa.model.lists.assignment.AssignmentReceiveObject;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.assignment.AssignmentReceiveExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.assignment.AssignmentReceiveSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseAssignmentReceiveService {
    private static SharedPreferences sharedPreferences;
    private static String userId;
    public static final String TAG = DatabaseAssignmentReceiveService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonReceiveAssignments" + userId + USER_SUB_ACCOUNT_TYPE + ASSIGNMENT_LIST_OF_ASSIGNMENTS;
    private static String url = URL_API + ASSIGNMENT_LIST_OF_ASSIGNMENTS;
    private static AssignmentReceiveObject assignmentReceiveObject;
    private List<AssignmentReceiveModel> listOfAssignmentReceiveModel;
    private AssignmentReceiveModel assignmentReceiveModel;
    private static Boolean error = true;
    private String errorMessage;
    private int numberOfHeaders = 5;
    private AssignmentReceiveExpandableHeaderItem assignmentReceiveExpandableHeaderItem;
    private AssignmentReceiveSubItem assignmentReceiveSubItems;
    private static int updateFrequency = 60000; // 30 seconds
    private boolean showSavedDataMessage = false;
    private int selectId = 0;
    private String type = "student";

    public DatabaseAssignmentReceiveService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    public void performInitialCall(final Context context) {
        if (General.isOnline()) {
            final String type = "student";
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Initialized response " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();

                        if (!response.isEmpty()) {
                            assignmentReceiveObject = mGson.fromJson(response, AssignmentReceiveObject.class);
                            error = assignmentReceiveObject.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                General.saveResponse(response, key, context);
                                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                                sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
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

                        params.put("type", type);
                        params.put("select_id", String.valueOf(USER_ACCOUNT_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "type " + type);
                        Log.d(TAG, "select_id " + String.valueOf(USER_ACCOUNT_ID));
                        return params;
                    }
                };
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Initialized response " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();

                        if (!response.isEmpty()) {
                            assignmentReceiveObject = mGson.fromJson(response, AssignmentReceiveObject.class);
                            error = assignmentReceiveObject.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                General.saveResponse(response, key, context);
                                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                                sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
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

                        params.put("type", type);
                        params.put("select_id", String.valueOf(USER_ACCOUNT_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "type " + type);
                        Log.d(TAG, "select_id " + String.valueOf(USER_ACCOUNT_ID));
                        return params;
                    }
                };
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        }
    }


    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createAssignmentsReceiveDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                 final Boolean updateDatabase,
                                                 final Context context,
                                                 final AppFlexibleAdapter appFlexibleAdapter,
                                                 final View coordinatorLayout,
                                                 final TextView textViewInstruct,
                                                 final ImageView imageViewInstruct,
                                                 Boolean isOnline,
                                                 final AVLoadingIndicatorView avLoadingIndicatorView,
                                                 final int selectId,
                                                 final String type) {
        this.selectId = selectId;
        this.type = type;

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");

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
                if (timeRightNow > tempLastApiCallTime) {
                    Log.d(TAG, "New response called");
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
                            context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            avLoadingIndicatorView, updateDatabase);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct,
                                    textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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

                        params.put("type", type);
                        params.put("select_id", String.valueOf(selectId));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "type " + type);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct,
                                    textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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

                        params.put("type", type);
                        params.put("select_id", String.valueOf(selectId));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "type " + type);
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

            assignmentReceiveObject = mGson.fromJson(response, AssignmentReceiveObject.class);
            error = assignmentReceiveObject.isError();
            errorMessage = assignmentReceiveObject.getErrorMessage();

            if (error == null) {
                error = true;
            }
            Log.d(TAG, "Error is null checker 1a  " + error);

            if (assignmentReceiveObject != null) {

                if (listOfAssignmentReceiveModel != null) {
                    listOfAssignmentReceiveModel.clear();
                }
                listOfAssignmentReceiveModel = assignmentReceiveObject.getListOfAssignmentReceiveModel();
                Log.d(TAG, "JSON listOfAssignmentReceiveModel Response " + String.valueOf(listOfAssignmentReceiveModel));
                Log.d(TAG, "JSON listOfAssignmentReceiveModel Size " + String.valueOf(listOfAssignmentReceiveModel.size()));

            } else {
                Log.d(TAG, "assignmentReceiveObject is null");
            }
        } else {
            if (error == null) {
                error = true;
            }

            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with "
                            + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            }
        }

        if (!error) {
            if (assignmentReceiveObject != null) {
                if (listOfAssignmentReceiveModel != null) {
                    int listSize = listOfAssignmentReceiveModel.size();
                    if (listSize > 0) {
                        for (int i = 1; i <= numberOfHeaders; i++) {
                            switch (i) {
                                case 1: {
                                    assignmentReceiveExpandableHeaderItem = new AssignmentReceiveExpandableHeaderItem("EH" + i);
                                    int iterator = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        assignmentReceiveModel = listOfAssignmentReceiveModel.get(j);
                                        if(assignmentReceiveModel.getAssignmentHeader() == 0){
                                            assignmentReceiveSubItems = new AssignmentReceiveSubItem(assignmentReceiveExpandableHeaderItem.getId() + "-SB" + j);
                                            assignmentReceiveSubItems.setRootLayout(View.VISIBLE);
                                            assignmentReceiveSubItems.setAssignmentId(assignmentReceiveModel.getAssignmentId());
                                            assignmentReceiveSubItems.setSubjectHasImage(assignmentReceiveModel.getSubjectHasImage());
                                            assignmentReceiveSubItems.setSubjectImageLink(assignmentReceiveModel.getSubjectImageLink());
                                            assignmentReceiveSubItems.setSubjectAbb(assignmentReceiveModel.getSubjectAbb());
                                            assignmentReceiveSubItems.setSubjectTitle(assignmentReceiveModel.getSubjectTitle());
                                            assignmentReceiveSubItems.setAssignmentTitle(assignmentReceiveModel.getAssignmentTitle());
                                            assignmentReceiveSubItems.setAssignmentDescription(assignmentReceiveModel.getAssignmentDescription());
                                            assignmentReceiveSubItems.setAssignmentStartDate(assignmentReceiveModel.getAssignmentStartDate());
                                            assignmentReceiveSubItems.setAssignmentExpiryDate(assignmentReceiveModel.getAssignmentExpiryDate());
                                            assignmentReceiveSubItems.setAssignmentHasStudentOnlineSubmission(assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission());
                                            assignmentReceiveSubItems.setAssignmentIsExpired(assignmentReceiveModel.getAssignmentIsExpired());
                                            assignmentReceiveSubItems.setAssignmentIsClosed(assignmentReceiveModel.getAssignmentIsClosed());
                                            assignmentReceiveSubItems.setHasGrading(assignmentReceiveModel.getHasGrading());
                                            assignmentReceiveSubItems.setRank(assignmentReceiveModel.getRank());
                                            assignmentReceiveSubItems.setGrade(assignmentReceiveModel.getGrade());
                                            assignmentReceiveSubItems.setPassingGrade(assignmentReceiveModel.getPassingGrade());
                                            assignmentReceiveSubItems.setMaxGrade(assignmentReceiveModel.getMaxGrade());
                                            assignmentReceiveSubItems.setGradeMessage(assignmentReceiveModel.getGradeMessage());
                                            assignmentReceiveSubItems.setCompletedByStudent(assignmentReceiveModel.getCompletedByStudent());
                                            assignmentReceiveSubItems.setCheckedByTeacher(assignmentReceiveModel.getCheckedByTeacher());
                                            assignmentReceiveSubItems.setTeacherHasCommented(assignmentReceiveModel.getTeacherHasCommented());
                                            assignmentReceiveSubItems.setTeacherComment(assignmentReceiveModel.getTeacherComment());
                                            assignmentReceiveSubItems.setIsPending(assignmentReceiveModel.getIsPending());
                                            assignmentReceiveSubItems.setIsResubmission(assignmentReceiveModel.getIsResubmission());
                                            assignmentReceiveSubItems.setStudentSubmissionLink(assignmentReceiveModel.getStudentSubmissionLink());
                                            assignmentReceiveSubItems.setTimeStamp(assignmentReceiveModel.getTimeStamp());
                                            assignmentReceiveSubItems.setAssignmentHeader(assignmentReceiveModel.getAssignmentHeader());
                                            assignmentReceiveSubItems.setAssignmentLink(assignmentReceiveModel.getAssignmentLink());
                                            assignmentReceiveSubItems.setAssignmentReceiveModel(assignmentReceiveModel);
                                            assignmentReceiveSubItems.setAssignmentResultId(assignmentReceiveModel.getAssignmentResultId());
                                            assignmentReceiveSubItems.setHeader(assignmentReceiveExpandableHeaderItem);
                                            assignmentReceiveExpandableHeaderItem.addReceiveAssignmentsSubItem(assignmentReceiveSubItems);
                                            iterator++;
                                        }
                                    }
                                    if (iterator > 0) {
                                        assignmentReceiveExpandableHeaderItem.setReceiveAssignmentsHeaderTitle("Today");
                                        mItems.add(assignmentReceiveExpandableHeaderItem);
                                    }
                                }break;

                                case 2: {
                                    assignmentReceiveExpandableHeaderItem = new AssignmentReceiveExpandableHeaderItem("EH" + i);
                                    int iterator = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        assignmentReceiveModel = listOfAssignmentReceiveModel.get(j);
                                        if(assignmentReceiveModel.getAssignmentHeader() == 1){
                                            assignmentReceiveSubItems = new AssignmentReceiveSubItem(assignmentReceiveExpandableHeaderItem.getId() + "-SC" + j);
                                            assignmentReceiveSubItems.setRootLayout(View.VISIBLE);
                                            assignmentReceiveSubItems.setAssignmentId(assignmentReceiveModel.getAssignmentId());
                                            assignmentReceiveSubItems.setSubjectHasImage(assignmentReceiveModel.getSubjectHasImage());
                                            assignmentReceiveSubItems.setSubjectImageLink(assignmentReceiveModel.getSubjectImageLink());
                                            assignmentReceiveSubItems.setSubjectAbb(assignmentReceiveModel.getSubjectAbb());
                                            assignmentReceiveSubItems.setSubjectTitle(assignmentReceiveModel.getSubjectTitle());
                                            assignmentReceiveSubItems.setAssignmentTitle(assignmentReceiveModel.getAssignmentTitle());
                                            assignmentReceiveSubItems.setAssignmentDescription(assignmentReceiveModel.getAssignmentDescription());
                                            assignmentReceiveSubItems.setAssignmentStartDate(assignmentReceiveModel.getAssignmentStartDate());
                                            assignmentReceiveSubItems.setAssignmentExpiryDate(assignmentReceiveModel.getAssignmentExpiryDate());
                                            assignmentReceiveSubItems.setAssignmentHasStudentOnlineSubmission(assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission());
                                            assignmentReceiveSubItems.setAssignmentIsExpired(assignmentReceiveModel.getAssignmentIsExpired());
                                            assignmentReceiveSubItems.setAssignmentIsClosed(assignmentReceiveModel.getAssignmentIsClosed());
                                            assignmentReceiveSubItems.setHasGrading(assignmentReceiveModel.getHasGrading());
                                            assignmentReceiveSubItems.setRank(assignmentReceiveModel.getRank());
                                            assignmentReceiveSubItems.setGrade(assignmentReceiveModel.getGrade());
                                            assignmentReceiveSubItems.setPassingGrade(assignmentReceiveModel.getPassingGrade());
                                            assignmentReceiveSubItems.setMaxGrade(assignmentReceiveModel.getMaxGrade());
                                            assignmentReceiveSubItems.setGradeMessage(assignmentReceiveModel.getGradeMessage());
                                            assignmentReceiveSubItems.setCompletedByStudent(assignmentReceiveModel.getCompletedByStudent());
                                            assignmentReceiveSubItems.setCheckedByTeacher(assignmentReceiveModel.getCheckedByTeacher());
                                            assignmentReceiveSubItems.setTeacherHasCommented(assignmentReceiveModel.getTeacherHasCommented());
                                            assignmentReceiveSubItems.setTeacherComment(assignmentReceiveModel.getTeacherComment());
                                            assignmentReceiveSubItems.setIsPending(assignmentReceiveModel.getIsPending());
                                            assignmentReceiveSubItems.setIsResubmission(assignmentReceiveModel.getIsResubmission());
                                            assignmentReceiveSubItems.setStudentSubmissionLink(assignmentReceiveModel.getStudentSubmissionLink());
                                            assignmentReceiveSubItems.setTimeStamp(assignmentReceiveModel.getTimeStamp());
                                            assignmentReceiveSubItems.setAssignmentHeader(assignmentReceiveModel.getAssignmentHeader());
                                            assignmentReceiveSubItems.setAssignmentLink(assignmentReceiveModel.getAssignmentLink());
                                            assignmentReceiveSubItems.setAssignmentReceiveModel(assignmentReceiveModel);
                                            assignmentReceiveSubItems.setAssignmentResultId(assignmentReceiveModel.getAssignmentResultId());
                                            assignmentReceiveSubItems.setHeader(assignmentReceiveExpandableHeaderItem);
                                            assignmentReceiveExpandableHeaderItem.addReceiveAssignmentsSubItem(assignmentReceiveSubItems);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        assignmentReceiveExpandableHeaderItem.setReceiveAssignmentsHeaderTitle("Pending");
                                        mItems.add(assignmentReceiveExpandableHeaderItem);
                                    }
                                }break;

                                case 3: {
                                    assignmentReceiveExpandableHeaderItem = new AssignmentReceiveExpandableHeaderItem("EH" + i);
                                    int iterator = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        assignmentReceiveModel = listOfAssignmentReceiveModel.get(j);
                                        if(assignmentReceiveModel.getAssignmentHeader() == 2) {
                                            assignmentReceiveSubItems = new AssignmentReceiveSubItem(assignmentReceiveExpandableHeaderItem.getId() + "-SD" + j);
                                            assignmentReceiveSubItems.setRootLayout(View.VISIBLE);
                                            assignmentReceiveSubItems.setAssignmentId(assignmentReceiveModel.getAssignmentId());
                                            assignmentReceiveSubItems.setSubjectHasImage(assignmentReceiveModel.getSubjectHasImage());
                                            assignmentReceiveSubItems.setSubjectImageLink(assignmentReceiveModel.getSubjectImageLink());
                                            assignmentReceiveSubItems.setSubjectAbb(assignmentReceiveModel.getSubjectAbb());
                                            assignmentReceiveSubItems.setSubjectTitle(assignmentReceiveModel.getSubjectTitle());
                                            assignmentReceiveSubItems.setAssignmentTitle(assignmentReceiveModel.getAssignmentTitle());
                                            assignmentReceiveSubItems.setAssignmentDescription(assignmentReceiveModel.getAssignmentDescription());
                                            assignmentReceiveSubItems.setAssignmentStartDate(assignmentReceiveModel.getAssignmentStartDate());
                                            assignmentReceiveSubItems.setAssignmentExpiryDate(assignmentReceiveModel.getAssignmentExpiryDate());
                                            assignmentReceiveSubItems.setAssignmentHasStudentOnlineSubmission(assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission());
                                            assignmentReceiveSubItems.setAssignmentIsExpired(assignmentReceiveModel.getAssignmentIsExpired());
                                            assignmentReceiveSubItems.setAssignmentIsClosed(assignmentReceiveModel.getAssignmentIsClosed());
                                            assignmentReceiveSubItems.setHasGrading(assignmentReceiveModel.getHasGrading());
                                            assignmentReceiveSubItems.setRank(assignmentReceiveModel.getRank());
                                            assignmentReceiveSubItems.setGrade(assignmentReceiveModel.getGrade());
                                            assignmentReceiveSubItems.setPassingGrade(assignmentReceiveModel.getPassingGrade());
                                            assignmentReceiveSubItems.setMaxGrade(assignmentReceiveModel.getMaxGrade());
                                            assignmentReceiveSubItems.setGradeMessage(assignmentReceiveModel.getGradeMessage());
                                            assignmentReceiveSubItems.setCompletedByStudent(assignmentReceiveModel.getCompletedByStudent());
                                            assignmentReceiveSubItems.setCheckedByTeacher(assignmentReceiveModel.getCheckedByTeacher());
                                            assignmentReceiveSubItems.setTeacherHasCommented(assignmentReceiveModel.getTeacherHasCommented());
                                            assignmentReceiveSubItems.setTeacherComment(assignmentReceiveModel.getTeacherComment());
                                            assignmentReceiveSubItems.setIsPending(assignmentReceiveModel.getIsPending());
                                            assignmentReceiveSubItems.setIsResubmission(assignmentReceiveModel.getIsResubmission());
                                            assignmentReceiveSubItems.setStudentSubmissionLink(assignmentReceiveModel.getStudentSubmissionLink());
                                            assignmentReceiveSubItems.setTimeStamp(assignmentReceiveModel.getTimeStamp());
                                            assignmentReceiveSubItems.setAssignmentHeader(assignmentReceiveModel.getAssignmentHeader());
                                            assignmentReceiveSubItems.setAssignmentLink(assignmentReceiveModel.getAssignmentLink());
                                            assignmentReceiveSubItems.setAssignmentReceiveModel(assignmentReceiveModel);
                                            assignmentReceiveSubItems.setAssignmentResultId(assignmentReceiveModel.getAssignmentResultId());
                                            assignmentReceiveSubItems.setHeader(assignmentReceiveExpandableHeaderItem);
                                            assignmentReceiveExpandableHeaderItem.addReceiveAssignmentsSubItem(assignmentReceiveSubItems);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        assignmentReceiveExpandableHeaderItem.setReceiveAssignmentsHeaderTitle("Assigned");
                                        mItems.add(assignmentReceiveExpandableHeaderItem);
                                    }

                                }break;

                                case 4: {
                                    assignmentReceiveExpandableHeaderItem = new AssignmentReceiveExpandableHeaderItem("EH" + i);
                                    int iterator = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        assignmentReceiveModel = listOfAssignmentReceiveModel.get(j);
                                        if(assignmentReceiveModel.getAssignmentHeader() == 4) {
                                            assignmentReceiveSubItems = new AssignmentReceiveSubItem(assignmentReceiveExpandableHeaderItem.getId() + "-SE" + j);
                                            assignmentReceiveSubItems.setRootLayout(View.VISIBLE);
                                            assignmentReceiveSubItems.setAssignmentId(assignmentReceiveModel.getAssignmentId());
                                            assignmentReceiveSubItems.setSubjectHasImage(assignmentReceiveModel.getSubjectHasImage());
                                            assignmentReceiveSubItems.setSubjectImageLink(assignmentReceiveModel.getSubjectImageLink());
                                            assignmentReceiveSubItems.setSubjectAbb(assignmentReceiveModel.getSubjectAbb());
                                            assignmentReceiveSubItems.setSubjectTitle(assignmentReceiveModel.getSubjectTitle());
                                            assignmentReceiveSubItems.setAssignmentTitle(assignmentReceiveModel.getAssignmentTitle());
                                            assignmentReceiveSubItems.setAssignmentDescription(assignmentReceiveModel.getAssignmentDescription());
                                            assignmentReceiveSubItems.setAssignmentStartDate(assignmentReceiveModel.getAssignmentStartDate());
                                            assignmentReceiveSubItems.setAssignmentExpiryDate(assignmentReceiveModel.getAssignmentExpiryDate());
                                            assignmentReceiveSubItems.setAssignmentHasStudentOnlineSubmission(assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission());
                                            assignmentReceiveSubItems.setAssignmentIsExpired(assignmentReceiveModel.getAssignmentIsExpired());
                                            assignmentReceiveSubItems.setAssignmentIsClosed(assignmentReceiveModel.getAssignmentIsClosed());
                                            assignmentReceiveSubItems.setHasGrading(assignmentReceiveModel.getHasGrading());
                                            assignmentReceiveSubItems.setRank(assignmentReceiveModel.getRank());
                                            assignmentReceiveSubItems.setGrade(assignmentReceiveModel.getGrade());
                                            assignmentReceiveSubItems.setPassingGrade(assignmentReceiveModel.getPassingGrade());
                                            assignmentReceiveSubItems.setMaxGrade(assignmentReceiveModel.getMaxGrade());
                                            assignmentReceiveSubItems.setGradeMessage(assignmentReceiveModel.getGradeMessage());
                                            assignmentReceiveSubItems.setCompletedByStudent(assignmentReceiveModel.getCompletedByStudent());
                                            assignmentReceiveSubItems.setCheckedByTeacher(assignmentReceiveModel.getCheckedByTeacher());
                                            assignmentReceiveSubItems.setTeacherHasCommented(assignmentReceiveModel.getTeacherHasCommented());
                                            assignmentReceiveSubItems.setTeacherComment(assignmentReceiveModel.getTeacherComment());
                                            assignmentReceiveSubItems.setIsPending(assignmentReceiveModel.getIsPending());
                                            assignmentReceiveSubItems.setIsResubmission(assignmentReceiveModel.getIsResubmission());
                                            assignmentReceiveSubItems.setStudentSubmissionLink(assignmentReceiveModel.getStudentSubmissionLink());
                                            assignmentReceiveSubItems.setTimeStamp(assignmentReceiveModel.getTimeStamp());
                                            assignmentReceiveSubItems.setAssignmentHeader(assignmentReceiveModel.getAssignmentHeader());
                                            assignmentReceiveSubItems.setAssignmentLink(assignmentReceiveModel.getAssignmentLink());
                                            assignmentReceiveSubItems.setAssignmentReceiveModel(assignmentReceiveModel);
                                            assignmentReceiveSubItems.setAssignmentResultId(assignmentReceiveModel.getAssignmentResultId());
                                            assignmentReceiveSubItems.setHeader(assignmentReceiveExpandableHeaderItem);
                                            assignmentReceiveExpandableHeaderItem.addReceiveAssignmentsSubItem(assignmentReceiveSubItems);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        assignmentReceiveExpandableHeaderItem.setReceiveAssignmentsHeaderTitle("Submitted");
                                        mItems.add(assignmentReceiveExpandableHeaderItem);
                                    }
                                }break;

                                case 5: {
                                    assignmentReceiveExpandableHeaderItem = new AssignmentReceiveExpandableHeaderItem("EH" + i);
                                    int iterator = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        assignmentReceiveModel = listOfAssignmentReceiveModel.get(j);
                                        if(assignmentReceiveModel.getAssignmentHeader() == 3) {
                                            assignmentReceiveSubItems = new AssignmentReceiveSubItem(assignmentReceiveExpandableHeaderItem.getId() + "-SF" + j);
                                            assignmentReceiveSubItems.setRootLayout(View.VISIBLE);
                                            assignmentReceiveSubItems.setAssignmentId(assignmentReceiveModel.getAssignmentId());
                                            assignmentReceiveSubItems.setSubjectHasImage(assignmentReceiveModel.getSubjectHasImage());
                                            assignmentReceiveSubItems.setSubjectImageLink(assignmentReceiveModel.getSubjectImageLink());
                                            assignmentReceiveSubItems.setSubjectAbb(assignmentReceiveModel.getSubjectAbb());
                                            assignmentReceiveSubItems.setSubjectTitle(assignmentReceiveModel.getSubjectTitle());
                                            assignmentReceiveSubItems.setAssignmentTitle(assignmentReceiveModel.getAssignmentTitle());
                                            assignmentReceiveSubItems.setAssignmentDescription(assignmentReceiveModel.getAssignmentDescription());
                                            assignmentReceiveSubItems.setAssignmentStartDate(assignmentReceiveModel.getAssignmentStartDate());
                                            assignmentReceiveSubItems.setAssignmentExpiryDate(assignmentReceiveModel.getAssignmentExpiryDate());
                                            assignmentReceiveSubItems.setAssignmentHasStudentOnlineSubmission(assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission());
                                            assignmentReceiveSubItems.setAssignmentIsExpired(assignmentReceiveModel.getAssignmentIsExpired());
                                            assignmentReceiveSubItems.setAssignmentIsClosed(assignmentReceiveModel.getAssignmentIsClosed());
                                            assignmentReceiveSubItems.setHasGrading(assignmentReceiveModel.getHasGrading());
                                            assignmentReceiveSubItems.setRank(assignmentReceiveModel.getRank());
                                            assignmentReceiveSubItems.setGrade(assignmentReceiveModel.getGrade());
                                            assignmentReceiveSubItems.setPassingGrade(assignmentReceiveModel.getPassingGrade());
                                            assignmentReceiveSubItems.setMaxGrade(assignmentReceiveModel.getMaxGrade());
                                            assignmentReceiveSubItems.setGradeMessage(assignmentReceiveModel.getGradeMessage());
                                            assignmentReceiveSubItems.setCompletedByStudent(assignmentReceiveModel.getCompletedByStudent());
                                            assignmentReceiveSubItems.setCheckedByTeacher(assignmentReceiveModel.getCheckedByTeacher());
                                            assignmentReceiveSubItems.setTeacherHasCommented(assignmentReceiveModel.getTeacherHasCommented());
                                            assignmentReceiveSubItems.setTeacherComment(assignmentReceiveModel.getTeacherComment());
                                            assignmentReceiveSubItems.setIsPending(assignmentReceiveModel.getIsPending());
                                            assignmentReceiveSubItems.setIsResubmission(assignmentReceiveModel.getIsResubmission());
                                            assignmentReceiveSubItems.setStudentSubmissionLink(assignmentReceiveModel.getStudentSubmissionLink());
                                            assignmentReceiveSubItems.setTimeStamp(assignmentReceiveModel.getTimeStamp());
                                            assignmentReceiveSubItems.setAssignmentHeader(assignmentReceiveModel.getAssignmentHeader());
                                            assignmentReceiveSubItems.setAssignmentLink(assignmentReceiveModel.getAssignmentLink());
                                            assignmentReceiveSubItems.setAssignmentReceiveModel(assignmentReceiveModel);
                                            assignmentReceiveSubItems.setAssignmentResultId(assignmentReceiveModel.getAssignmentResultId());
                                            assignmentReceiveSubItems.setHeader(assignmentReceiveExpandableHeaderItem);
                                            assignmentReceiveExpandableHeaderItem.addReceiveAssignmentsSubItem(assignmentReceiveSubItems);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        assignmentReceiveExpandableHeaderItem.setReceiveAssignmentsHeaderTitle("Checked");
                                        mItems.add(assignmentReceiveExpandableHeaderItem);
                                    }
                                }break;

                                default: {
                                    setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                                }
                                break;
                            }
                        }
                    }
                }

                if (mItems.isEmpty()) {
                    Log.d(TAG, "No assignments found reached ");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No assignments found");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                } else {
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    appFlexibleAdapter.updateDataSet(mItems, true);
                }
            } else {
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.GONE);
                textViewInstruct.setText("No assignments found");
                textViewInstruct.setTypeface(mTypefaceHeading);
                textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
            }
        } else {
            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with "
                            + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            } else {
                if (!usingSavedResponse) {
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            avLoadingIndicatorView, updateDatabase);
                }
                Log.d(TAG, "errorMessage " + errorMessage);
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
        userId = sharedPreferences.getString("user_id", "1");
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

