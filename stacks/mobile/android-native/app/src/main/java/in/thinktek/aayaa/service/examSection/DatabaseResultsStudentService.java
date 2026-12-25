package in.thinktek.aayaa.service.examSection;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_LIST_OF_RESULTS;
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
import in.thinktek.aayaa.model.lists.examSection.ResultsStudentModel;
import in.thinktek.aayaa.model.lists.examSection.ResultsStudentObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.student.ResultsStudentExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.student.ResultsStudentSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseResultsStudentService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseResultsStudentService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonResultsStudent" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" +
            RESULT_LIST_OF_RESULTS;
    private static String url = URL_API + RESULT_LIST_OF_RESULTS;
    private static ResultsStudentObjectModel resultsStudentObjectModel;
    private List<ResultsStudentModel> listOfResultsStudentModel;
    private ResultsStudentModel resultsStudentModel;
    private ResultsStudentExpandableHeaderItem resultsStudentExpandableHeaderItem;
    private ResultsStudentSubItem resultsStudentSubItem;
    private int numberOfHeaders = 3;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;

    public DatabaseResultsStudentService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    private static void performInitialCall(final Context context) {
        final int selectId = 0;
        final String type = "my";
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        resultsStudentObjectModel = mGson.fromJson(response, ResultsStudentObjectModel.class);
                        error = resultsStudentObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key + "_" + type + "_" + String.valueOf(selectId);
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

                    params.put("select_id", String.valueOf(selectId));
                    params.put("type", type);
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    Log.d(TAG, "type " + type);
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
                        resultsStudentObjectModel = mGson.fromJson(response, ResultsStudentObjectModel.class);
                        error = resultsStudentObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key + "_" + type + "_" + String.valueOf(selectId);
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

                    params.put("select_id", String.valueOf(selectId));
                    params.put("type", type);
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    Log.d(TAG, "type " + type);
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
    public void createResultsStudentDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                             final Boolean updateDatabase,
                                             final Context context,
                                             final AppFlexibleAdapter appFlexibleAdapter,
                                             final View coordinatorLayout,
                                             final TextView textViewInstruct,
                                             final ImageView imageViewInstruct,
                                             Boolean isOnline,
                                             final AVLoadingIndicatorView avLoadingIndicatorView,
                                             final String type,
                                             final int selectId) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + type + String.valueOf(selectId);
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
                    isOnline, type, selectId);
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
                            isOnline, type, selectId);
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
                            type, selectId);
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        type, selectId);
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
                                final int selectId) {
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
                                type, selectId);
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
                                    avLoadingIndicatorView, updateDatabase, type, selectId);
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

                        params.put("select_id", String.valueOf(selectId));
                        params.put("type", type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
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
                                type, selectId);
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
                                    avLoadingIndicatorView, updateDatabase, type, selectId);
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

                        params.put("select_id", String.valueOf(selectId));
                        params.put("type", type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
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
                        , type, selectId);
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
                                int selectId) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if(response == null){
            response = "";
        }

        if (!response.isEmpty()) {
            resultsStudentObjectModel = mGson.fromJson(response, ResultsStudentObjectModel.class);
            error = resultsStudentObjectModel.isError();
            errorMessage = resultsStudentObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    String tempKey = key + "_" + type + "_" + String.valueOf(selectId);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (resultsStudentObjectModel != null) {
                Log.d(TAG, "JSON ResultsStudentObjectModel Response " + String.valueOf(response));

                if (listOfResultsStudentModel != null) {
                    listOfResultsStudentModel.clear();
                }

                listOfResultsStudentModel = resultsStudentObjectModel.getListOfResultsStudentModel();
                if(listOfResultsStudentModel != null){
                    Log.d(TAG, "JSON listOfResultsStudentModel Response " + String.valueOf(listOfResultsStudentModel));
                    Log.d(TAG, "JSON listOfResultsStudentModel Size " + String.valueOf(listOfResultsStudentModel.size()));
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
            if (resultsStudentObjectModel != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1:
                            if (listOfResultsStudentModel != null) {
                                int listSize = listOfResultsStudentModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    resultsStudentExpandableHeaderItem = new ResultsStudentExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        resultsStudentModel = listOfResultsStudentModel.get(j);
                                        if (resultsStudentModel.getExamResultsUploaded() == 0 &&
                                                resultsStudentModel.getResultUploaded() == 0) {
                                            resultsStudentSubItem = new ResultsStudentSubItem("SI" + j);
                                            resultsStudentSubItem.setRootLayout(View.VISIBLE);
                                            resultsStudentSubItem.setExamResultId(resultsStudentModel.getExamResultId());
                                            resultsStudentSubItem.setExamTitle(resultsStudentModel.getExamTitle());
                                            resultsStudentSubItem.setIsPartOfMainExam(resultsStudentModel.getIsExamMain());
                                            resultsStudentSubItem.setObtainedScore(resultsStudentModel.getObtainedScore());
                                            resultsStudentSubItem.setExamMainTitle(resultsStudentModel.getExamMainTitle());
                                            resultsStudentSubItem.setRank(resultsStudentModel.getRank());
                                            resultsStudentSubItem.setExamPassingMarks(resultsStudentModel.getExamPassingMarks());
                                            resultsStudentSubItem.setExamMaxScore(resultsStudentModel.getExamMaxScore());
                                            resultsStudentSubItem.setResultUploaded(resultsStudentModel.getResultUploaded());
                                            resultsStudentSubItem.setExamConductedOn(resultsStudentModel.getExamConductedOn());
                                            resultsStudentSubItem.setResultDate(resultsStudentModel.getResultDate());
                                            resultsStudentSubItem.setNumberOfStudents(resultsStudentModel.getNumberOfStudents());
                                            resultsStudentSubItem.setExamResultsUploaded(resultsStudentModel.getExamResultsUploaded());
                                            resultsStudentSubItem.setNumberOfPapers(resultsStudentModel.getNumberOfPapers());
                                            resultsStudentSubItem.setSubjectTitle(resultsStudentModel.getSubjectTitle());
                                            resultsStudentSubItem.setIsPracticeExam(0);
                                            resultsStudentSubItem.setIsExamMain(0);

                                            resultsStudentSubItem.setTeacherHasCommented(resultsStudentModel.getTeacherHasCommented());
                                            resultsStudentSubItem.setTeacherCommentTitle(resultsStudentModel.getTeacherCommentTitle());
                                            resultsStudentSubItem.setTeacherName(resultsStudentModel.getTeacherName());
                                            resultsStudentSubItem.setTeacherComment(resultsStudentModel.getTeacherComment());

                                            resultsStudentSubItem.setExamAverageScore(resultsStudentModel.getExamAverageScore());
                                            resultsStudentSubItem.setExamHighestScore(resultsStudentModel.getExamHighestScore());
                                            resultsStudentSubItem.setExamLowestScore(resultsStudentModel.getExamLowestScore());

                                            resultsStudentSubItem.setHeader(resultsStudentExpandableHeaderItem);
                                            resultsStudentExpandableHeaderItem.addResultsStudentSubItem(resultsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        resultsStudentExpandableHeaderItem.setHeaderTitle("Pending");
                                        mItems.add(resultsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 2:
                            if (listOfResultsStudentModel != null) {
                                int listSize = listOfResultsStudentModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    resultsStudentExpandableHeaderItem = new ResultsStudentExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        resultsStudentModel = listOfResultsStudentModel.get(j);
                                        if (resultsStudentModel.getExamResultsUploaded() == 0 &&
                                                resultsStudentModel.getResultUploaded() == 1) {
                                            resultsStudentSubItem = new ResultsStudentSubItem("SI" + j);
                                            resultsStudentSubItem.setRootLayout(View.VISIBLE);
                                            resultsStudentSubItem.setExamResultId(resultsStudentModel.getExamResultId());
                                            resultsStudentSubItem.setExamTitle(resultsStudentModel.getExamTitle());
                                            resultsStudentSubItem.setIsPartOfMainExam(resultsStudentModel.getIsExamMain());
                                            resultsStudentSubItem.setObtainedScore(resultsStudentModel.getObtainedScore());
                                            resultsStudentSubItem.setExamMainTitle(resultsStudentModel.getExamMainTitle());
                                            resultsStudentSubItem.setRank(resultsStudentModel.getRank());
                                            resultsStudentSubItem.setExamPassingMarks(resultsStudentModel.getExamPassingMarks());
                                            resultsStudentSubItem.setExamMaxScore(resultsStudentModel.getExamMaxScore());
                                            resultsStudentSubItem.setResultUploaded(resultsStudentModel.getResultUploaded());
                                            resultsStudentSubItem.setExamConductedOn(resultsStudentModel.getExamConductedOn());
                                            resultsStudentSubItem.setResultDate(resultsStudentModel.getResultDate());
                                            resultsStudentSubItem.setNumberOfStudents(resultsStudentModel.getNumberOfStudents());
                                            resultsStudentSubItem.setExamResultsUploaded(resultsStudentModel.getExamResultsUploaded());
                                            resultsStudentSubItem.setNumberOfPapers(resultsStudentModel.getNumberOfPapers());
                                            resultsStudentSubItem.setSubjectTitle(resultsStudentModel.getSubjectTitle());
                                            resultsStudentSubItem.setIsPracticeExam(0);
                                            resultsStudentSubItem.setIsExamMain(0);

                                            resultsStudentSubItem.setTeacherHasCommented(resultsStudentModel.getTeacherHasCommented());
                                            resultsStudentSubItem.setTeacherCommentTitle(resultsStudentModel.getTeacherCommentTitle());
                                            resultsStudentSubItem.setTeacherName(resultsStudentModel.getTeacherName());
                                            resultsStudentSubItem.setTeacherComment(resultsStudentModel.getTeacherComment());

                                            resultsStudentSubItem.setExamAverageScore(resultsStudentModel.getExamAverageScore());
                                            resultsStudentSubItem.setExamHighestScore(resultsStudentModel.getExamHighestScore());
                                            resultsStudentSubItem.setExamLowestScore(resultsStudentModel.getExamLowestScore());

                                            resultsStudentSubItem.setHeader(resultsStudentExpandableHeaderItem);
                                            resultsStudentExpandableHeaderItem.addResultsStudentSubItem(resultsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        resultsStudentExpandableHeaderItem.setHeaderTitle("Provisional");
                                        mItems.add(resultsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 3:
                            if (listOfResultsStudentModel != null) {
                                int listSize = listOfResultsStudentModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    resultsStudentExpandableHeaderItem = new ResultsStudentExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        resultsStudentModel = listOfResultsStudentModel.get(j);
                                        if (resultsStudentModel.getExamResultsUploaded() == 1 &&
                                                resultsStudentModel.getResultUploaded() == 1) {
                                            resultsStudentSubItem = new ResultsStudentSubItem("SI" + j);
                                            resultsStudentSubItem.setRootLayout(View.VISIBLE);
                                            resultsStudentSubItem.setExamResultId(resultsStudentModel.getExamResultId());
                                            resultsStudentSubItem.setExamTitle(resultsStudentModel.getExamTitle());
                                            resultsStudentSubItem.setIsPartOfMainExam(resultsStudentModel.getIsExamMain());
                                            resultsStudentSubItem.setObtainedScore(resultsStudentModel.getObtainedScore());
                                            resultsStudentSubItem.setExamMainTitle(resultsStudentModel.getExamMainTitle());
                                            resultsStudentSubItem.setRank(resultsStudentModel.getRank());
                                            resultsStudentSubItem.setExamPassingMarks(resultsStudentModel.getExamPassingMarks());
                                            resultsStudentSubItem.setExamMaxScore(resultsStudentModel.getExamMaxScore());
                                            resultsStudentSubItem.setResultUploaded(resultsStudentModel.getResultUploaded());
                                            resultsStudentSubItem.setExamConductedOn(resultsStudentModel.getExamConductedOn());
                                            resultsStudentSubItem.setResultDate(resultsStudentModel.getResultDate());
                                            resultsStudentSubItem.setNumberOfStudents(resultsStudentModel.getNumberOfStudents());
                                            resultsStudentSubItem.setExamResultsUploaded(resultsStudentModel.getExamResultsUploaded());
                                            resultsStudentSubItem.setNumberOfPapers(resultsStudentModel.getNumberOfPapers());
                                            resultsStudentSubItem.setSubjectTitle(resultsStudentModel.getSubjectTitle());
                                            resultsStudentSubItem.setIsPracticeExam(0);
                                            resultsStudentSubItem.setIsExamMain(0);

                                            resultsStudentSubItem.setTeacherHasCommented(resultsStudentModel.getTeacherHasCommented());
                                            resultsStudentSubItem.setTeacherCommentTitle(resultsStudentModel.getTeacherCommentTitle());
                                            resultsStudentSubItem.setTeacherName(resultsStudentModel.getTeacherName());
                                            resultsStudentSubItem.setTeacherComment(resultsStudentModel.getTeacherComment());

                                            resultsStudentSubItem.setExamAverageScore(resultsStudentModel.getExamAverageScore());
                                            resultsStudentSubItem.setExamHighestScore(resultsStudentModel.getExamHighestScore());
                                            resultsStudentSubItem.setExamLowestScore(resultsStudentModel.getExamLowestScore());

                                            resultsStudentSubItem.setHeader(resultsStudentExpandableHeaderItem);
                                            resultsStudentExpandableHeaderItem.addResultsStudentSubItem(resultsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        resultsStudentExpandableHeaderItem.setHeaderTitle("Final");
                                        mItems.add(resultsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;
                    }
                }

                if (mItems.isEmpty()) {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No results found.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                } else {
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);

                    appFlexibleAdapter.updateDataSet(mItems, true);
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
                                avLoadingIndicatorView, updateDatabase, type, selectId);
                        Log.d(TAG, "errorMessage " + errorMessage);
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
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase, type, selectId);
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
                                   String type,
                                   int selectId) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = key + "_" + type + "_" + String.valueOf(selectId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    type, selectId);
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