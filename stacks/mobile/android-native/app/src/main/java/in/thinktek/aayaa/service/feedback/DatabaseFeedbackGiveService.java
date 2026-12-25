package in.thinktek.aayaa.service.feedback;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.FEEDBACK_LIST_OF_FEEDBACK;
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
import in.thinktek.aayaa.model.lists.feedback.give.FeedbackGiveDoubtsModel;
import in.thinktek.aayaa.model.lists.feedback.give.FeedbackGiveMainObjectModel;
import in.thinktek.aayaa.model.lists.feedback.give.FeedbackGiveObjectModel;
import in.thinktek.aayaa.model.lists.feedback.give.FeedbackGiveTodayPendingModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.feedback.FeedbackGiveDoubtsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.feedback.FeedbackGiveDoubtsSubItem;
import in.thinktek.aayaa.viewholder.feedback.FeedbackGiveExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.feedback.FeedbackGiveSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseFeedbackGiveService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseFeedbackGiveService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonFeedbackGive" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" +FEEDBACK_LIST_OF_FEEDBACK;
    private static String url = URL_API + FEEDBACK_LIST_OF_FEEDBACK;
    private static FeedbackGiveMainObjectModel feedbackGiveMainObjectModel;
    private static FeedbackGiveObjectModel feedbackGiveObjectModel;
    private List<FeedbackGiveTodayPendingModel> listOfFeedbackGiveTodayModel;
    private List<FeedbackGiveTodayPendingModel> listOfFeedbackGivePendingModel;
    private List<FeedbackGiveDoubtsModel> listOfFeedbackGiveOpenDoubtsModel;
    private List<FeedbackGiveDoubtsModel> listOfFeedbackGiveClosedDoubtsModel;
    private static Boolean error = true;
    private String errorMessage;
    private int numberOfHeaders = 4;
    private int canLeaveFeedback = 0;
    private FeedbackGiveTodayPendingModel feedbackGiveTodayModel;
    private FeedbackGiveTodayPendingModel feedbackGivePendingModel;
    private FeedbackGiveDoubtsModel feedbackGiveOpenDoubtsModel;
    private FeedbackGiveDoubtsModel feedbackGiveClosedDoubtsModel;
    
    private FeedbackGiveExpandableHeaderItem feedbackGiveExpandableHeaderItem;
    private FeedbackGiveSubItem feedbackGiveSubItems;
    private FeedbackGiveDoubtsExpandableHeaderItem feedbackGiveDoubtsExpandableHeaderItem;
    private FeedbackGiveDoubtsSubItem feedbackGiveDoubtsSubItems;
    private static int updateFrequency = 5000; // 5 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseFeedbackGiveService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    public void performInitialCall(final Context context) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        feedbackGiveMainObjectModel = mGson.fromJson(response, FeedbackGiveMainObjectModel.class);
                        error = feedbackGiveMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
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
                        feedbackGiveMainObjectModel = mGson.fromJson(response, FeedbackGiveMainObjectModel.class);
                        error = feedbackGiveMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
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
    public void createFeedbackGiveDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                           final Boolean updateDatabase,
                                           final Context context,
                                           final AppFlexibleAdapter appFlexibleAdapter,
                                           final View coordinatorLayout,
                                           final TextView textViewInstruct,
                                           final ImageView imageViewInstruct,
                                           Boolean isOnline,
                                           final AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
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
                            context, imageViewInstruct, textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct, swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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

            feedbackGiveMainObjectModel = mGson.fromJson(response, FeedbackGiveMainObjectModel.class);
            error = feedbackGiveMainObjectModel.isError();
            errorMessage = feedbackGiveMainObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if (error == null) {
                error = true;
            }

            if (feedbackGiveMainObjectModel != null) {
                Log.d(TAG, "JSON feedbackGiveObjectModel Response " + String.valueOf(response));

                feedbackGiveObjectModel = feedbackGiveMainObjectModel.getFeedbackGiveObjectModel();

                if (feedbackGiveObjectModel != null) {
                    canLeaveFeedback = feedbackGiveObjectModel.getCanLeaveFeedback();

                    if (listOfFeedbackGiveTodayModel != null) {
                        listOfFeedbackGiveTodayModel.clear();
                    }
                    listOfFeedbackGiveTodayModel = feedbackGiveObjectModel.getListOfFeedbackGiveToday();
                    Log.d(TAG, "JSON listOfFeedbackGiveTodayModel Response " + String.valueOf(listOfFeedbackGiveTodayModel));
                    Log.d(TAG, "JSON listOfFeedbackGiveTodayModel Size " + String.valueOf(listOfFeedbackGiveTodayModel.size()));

                    if (listOfFeedbackGivePendingModel != null) {
                        listOfFeedbackGivePendingModel.clear();
                    }
                    listOfFeedbackGivePendingModel = feedbackGiveObjectModel.getListOfFeedbackGivePending();
                    Log.d(TAG, "JSON listOfFeedbackGivePendingModel Response " + String.valueOf(listOfFeedbackGivePendingModel));
                    Log.d(TAG, "JSON listOfFeedbackGivePendingModel Size " + String.valueOf(listOfFeedbackGivePendingModel.size()));

                    if (listOfFeedbackGiveOpenDoubtsModel != null) {
                        listOfFeedbackGiveOpenDoubtsModel.clear();
                    }
                    listOfFeedbackGiveOpenDoubtsModel = feedbackGiveObjectModel.getListOfFeedbackGiveOpenDoubts();
                    Log.d(TAG, "JSON listOfFeedbackGiveOpenDoubtsModel Response " + String.valueOf(listOfFeedbackGiveOpenDoubtsModel));
                    Log.d(TAG, "JSON listOfFeedbackGiveOpenDoubtsModel Size " + String.valueOf(listOfFeedbackGiveOpenDoubtsModel.size()));

                    if (listOfFeedbackGiveClosedDoubtsModel != null) {
                        listOfFeedbackGiveClosedDoubtsModel.clear();
                    }
                    listOfFeedbackGiveClosedDoubtsModel = feedbackGiveObjectModel.getListOfFeedbackGiveClosedDoubts();
                    Log.d(TAG, "JSON listOfFeedbackGiveClosedDoubtsModel Response " + String.valueOf(listOfFeedbackGiveClosedDoubtsModel));
                    Log.d(TAG, "JSON listOfFeedbackGiveClosedDoubtsModel Size " + String.valueOf(listOfFeedbackGiveClosedDoubtsModel.size()));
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
            if (feedbackGiveMainObjectModel != null) {
                if (canLeaveFeedback > 0) {
                    numberOfHeaders = 4;
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                int iterator = 0;
                                feedbackGiveExpandableHeaderItem = new FeedbackGiveExpandableHeaderItem("EH" + i);
                                    if (listOfFeedbackGiveTodayModel != null) {
                                        int listSize = listOfFeedbackGiveTodayModel.size();
                                        if (listSize > 0) {
                                            for (int j = 0; j < listSize; j++) {
                                                feedbackGiveTodayModel = listOfFeedbackGiveTodayModel.get(j);
                                                feedbackGiveSubItems = new FeedbackGiveSubItem(feedbackGiveExpandableHeaderItem.getId() + "-SB" + j);
                                                feedbackGiveSubItems.setRootLayout(View.VISIBLE);
                                                feedbackGiveSubItems.setFeedbackId(feedbackGiveTodayModel.getFeedbackId());
                                                feedbackGiveSubItems.setFeedbackExpiryDate(feedbackGiveTodayModel.getFeedbackExpiringIn());
                                                feedbackGiveSubItems.setSessionCreated(feedbackGiveTodayModel.getSessionCreated());
                                                feedbackGiveSubItems.setSessionNumber(feedbackGiveTodayModel.getSessionNumber());
                                                feedbackGiveSubItems.setSessionTitle(feedbackGiveTodayModel.getSessionTitle());
                                                feedbackGiveSubItems.setSessionDescription(feedbackGiveTodayModel.getSessionDescription());
                                                feedbackGiveSubItems.setChapterTitle(feedbackGiveTodayModel.getChapterTitle());
                                                feedbackGiveSubItems.setChapterDescription(feedbackGiveTodayModel.getChapterDescription());
                                                feedbackGiveSubItems.setChapterPosition(feedbackGiveTodayModel.getChapterPosition());
                                                feedbackGiveSubItems.setFeedbackPollSubmitted(feedbackGiveTodayModel.getFeedbackPollSubmitted());
                                                feedbackGiveSubItems.setFeedbackPollVote(feedbackGiveTodayModel.getFeedbackPollVote());
                                                feedbackGiveSubItems.setFeedbackDoubtSubmitted(feedbackGiveTodayModel.getFeedbackDoubtSubmitted());
                                                feedbackGiveSubItems.setFeedbackDoubtChatId(feedbackGiveTodayModel.getFeedbackDoubtChatId());
                                                feedbackGiveSubItems.setFeedbackDoubtRoom(feedbackGiveTodayModel.getFeedbackDoubtRoom());
                                                feedbackGiveSubItems.setFeedbackDoubtTitle(feedbackGiveTodayModel.getFeedbackDoubtTitle());
                                                feedbackGiveSubItems.setFeedbackDoubtDescription(feedbackGiveTodayModel.getFeedbackDoubtDescription());
                                                feedbackGiveSubItems.setFeedbackDoubtIsClosed(feedbackGiveTodayModel.getFeedbackDoubtIsClosed());
                                                feedbackGiveSubItems.setUnreadMessagesCount(feedbackGiveTodayModel.getUnreadMessagesCount());
                                                feedbackGiveSubItems.setSubjectTitle(feedbackGiveTodayModel.getSubjectTitle());
                                                feedbackGiveSubItems.setSubjectAbb(feedbackGiveTodayModel.getSubjectAbb());
                                                feedbackGiveSubItems.setSubjectHasImage(feedbackGiveTodayModel.getSubjectHasImage());
                                                feedbackGiveSubItems.setSubjectImageLink(feedbackGiveTodayModel.getSubjectImageLink());
                                                feedbackGiveSubItems.setTeacherName(feedbackGiveTodayModel.getTeacherName());
                                                feedbackGiveSubItems.setTeacherAbb(feedbackGiveTodayModel.getTeacherAbb());
                                                feedbackGiveSubItems.setTeacherUserSubAccountType(feedbackGiveTodayModel.getTeacherUserSubAccountType());
                                                feedbackGiveSubItems.setTeacherHasImage(feedbackGiveTodayModel.getTeacherHasImage());
                                                feedbackGiveSubItems.setTeacherImageLink(feedbackGiveTodayModel.getTeacherImageLink());
                                                feedbackGiveSubItems.setFeedbackHeaderTitle("Today");
                                                feedbackGiveSubItems.setHeader(feedbackGiveExpandableHeaderItem);
                                                feedbackGiveExpandableHeaderItem.addGiveFeedbackSubItem(feedbackGiveSubItems);
                                                iterator++;
                                            }
                                        }

                                        if (iterator == 0) {
                                            /*Do nothing*/
                                        } else {
                                            feedbackGiveExpandableHeaderItem.setFeedbackHeaderTitle("Today");
                                            mItems.add(feedbackGiveExpandableHeaderItem);
                                        }
                                    }
                            }
                            break;

                            case 2: {
                                int iterator = 0;
                                if (listOfFeedbackGivePendingModel != null) {
                                    int listSize = listOfFeedbackGivePendingModel.size();
                                    if (listSize > 0) {
                                        feedbackGiveExpandableHeaderItem = new FeedbackGiveExpandableHeaderItem("EH" + i);
                                        for (int j = 0; j < listSize; j++) {
                                            feedbackGivePendingModel = listOfFeedbackGivePendingModel.get(j);
                                            feedbackGiveSubItems = new FeedbackGiveSubItem(feedbackGiveExpandableHeaderItem.getId() + "-SB" + j);
                                            feedbackGiveSubItems.setRootLayout(View.VISIBLE);
                                            feedbackGiveSubItems.setFeedbackId(feedbackGivePendingModel.getFeedbackId());
                                            feedbackGiveSubItems.setFeedbackExpiryDate(feedbackGivePendingModel.getFeedbackExpiringIn());
                                            feedbackGiveSubItems.setSessionCreated(feedbackGivePendingModel.getSessionCreated());
                                            feedbackGiveSubItems.setSessionNumber(feedbackGivePendingModel.getSessionNumber());
                                            feedbackGiveSubItems.setSessionTitle(feedbackGivePendingModel.getSessionTitle());
                                            feedbackGiveSubItems.setSessionDescription(feedbackGivePendingModel.getSessionDescription());
                                            feedbackGiveSubItems.setChapterTitle(feedbackGivePendingModel.getChapterTitle());
                                            feedbackGiveSubItems.setChapterDescription(feedbackGivePendingModel.getChapterDescription());
                                            feedbackGiveSubItems.setChapterPosition(feedbackGivePendingModel.getChapterPosition());
                                            feedbackGiveSubItems.setFeedbackPollSubmitted(feedbackGivePendingModel.getFeedbackPollSubmitted());
                                            feedbackGiveSubItems.setFeedbackPollVote(feedbackGivePendingModel.getFeedbackPollVote());
                                            feedbackGiveSubItems.setFeedbackDoubtSubmitted(feedbackGivePendingModel.getFeedbackDoubtSubmitted());
                                            feedbackGiveSubItems.setFeedbackDoubtChatId(feedbackGivePendingModel.getFeedbackDoubtChatId());
                                            feedbackGiveSubItems.setFeedbackDoubtRoom(feedbackGivePendingModel.getFeedbackDoubtRoom());
                                            feedbackGiveSubItems.setFeedbackDoubtTitle(feedbackGivePendingModel.getFeedbackDoubtTitle());
                                            feedbackGiveSubItems.setFeedbackDoubtDescription(feedbackGivePendingModel.getFeedbackDoubtDescription());
                                            feedbackGiveSubItems.setFeedbackDoubtIsClosed(feedbackGivePendingModel.getFeedbackDoubtIsClosed());
                                            feedbackGiveSubItems.setUnreadMessagesCount(feedbackGivePendingModel.getUnreadMessagesCount());
                                            feedbackGiveSubItems.setSubjectTitle(feedbackGivePendingModel.getSubjectTitle());
                                            feedbackGiveSubItems.setSubjectAbb(feedbackGivePendingModel.getSubjectAbb());
                                            feedbackGiveSubItems.setSubjectHasImage(feedbackGivePendingModel.getSubjectHasImage());
                                            feedbackGiveSubItems.setSubjectImageLink(feedbackGivePendingModel.getSubjectImageLink());
                                            feedbackGiveSubItems.setTeacherName(feedbackGivePendingModel.getTeacherName());
                                            feedbackGiveSubItems.setTeacherAbb(feedbackGivePendingModel.getTeacherAbb());
                                            feedbackGiveSubItems.setTeacherUserSubAccountType(feedbackGivePendingModel.getTeacherUserSubAccountType());
                                            feedbackGiveSubItems.setTeacherHasImage(feedbackGivePendingModel.getTeacherHasImage());
                                            feedbackGiveSubItems.setTeacherImageLink(feedbackGivePendingModel.getTeacherImageLink());
                                            feedbackGiveSubItems.setFeedbackHeaderTitle("Pending");
                                            feedbackGiveSubItems.setHeader(feedbackGiveExpandableHeaderItem);
                                            feedbackGiveExpandableHeaderItem.addGiveFeedbackSubItem(feedbackGiveSubItems);
                                            iterator++;
                                        }

                                        if (iterator == 0) {
                                            /*Do nothing*/
                                        } else {
                                            feedbackGiveExpandableHeaderItem.setFeedbackHeaderTitle("Pending");
                                            mItems.add(feedbackGiveExpandableHeaderItem);
                                        }
                                    }
                                }
                            }
                            break;

                            case 3: {
                                int iterator = 0;
                                if (listOfFeedbackGiveOpenDoubtsModel != null) {
                                    int listSize = listOfFeedbackGiveOpenDoubtsModel.size();
                                    if (listSize > 0) {
                                        feedbackGiveDoubtsExpandableHeaderItem = new FeedbackGiveDoubtsExpandableHeaderItem("EH" + i);
                                        for (int j = 0; j < listSize; j++) {
                                            feedbackGiveOpenDoubtsModel = listOfFeedbackGiveOpenDoubtsModel.get(j);
                                            feedbackGiveDoubtsSubItems = new FeedbackGiveDoubtsSubItem(feedbackGiveDoubtsExpandableHeaderItem.getId() + "-SB" + j);
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsRootLayout(View.VISIBLE);
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtChatId(feedbackGiveOpenDoubtsModel.getFeedbackDoubtChatId());
                                            feedbackGiveDoubtsSubItems.setFeedbackExpiryDate(feedbackGiveOpenDoubtsModel.getFeedbackExpiryDate());
                                            feedbackGiveDoubtsSubItems.setSessionCreated(feedbackGiveOpenDoubtsModel.getSessionCreated());
                                            feedbackGiveDoubtsSubItems.setSessionNumber(feedbackGiveOpenDoubtsModel.getSessionNumber());
                                            feedbackGiveDoubtsSubItems.setSessionTitle(feedbackGiveOpenDoubtsModel.getSessionTitle());
                                            feedbackGiveDoubtsSubItems.setSessionDescription(feedbackGiveOpenDoubtsModel.getSessionDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtRoom(feedbackGiveOpenDoubtsModel.getFeedbackDoubtRoom());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtTitle(feedbackGiveOpenDoubtsModel.getFeedbackDoubtTitle());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtDescription(feedbackGiveOpenDoubtsModel.getFeedbackDoubtDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtIsClosed(feedbackGiveOpenDoubtsModel.getFeedbackDoubtIsClosed());
                                            feedbackGiveDoubtsSubItems.setUnreadMessagesCount(feedbackGiveOpenDoubtsModel.getUnreadMessagesCount());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtLastMessage(feedbackGiveOpenDoubtsModel.getFeedbackDoubtLastMessage());
                                            feedbackGiveDoubtsSubItems.setChapterTitle(feedbackGiveOpenDoubtsModel.getChapterTitle());
                                            feedbackGiveDoubtsSubItems.setChapterPosition(feedbackGiveOpenDoubtsModel.getChapterPosition());
                                            feedbackGiveDoubtsSubItems.setChapterDescription(feedbackGiveOpenDoubtsModel.getChapterDescription());
                                            feedbackGiveDoubtsSubItems.setSubjectTitle(feedbackGiveOpenDoubtsModel.getSubjectTitle());
                                            feedbackGiveDoubtsSubItems.setSubjectAbb(feedbackGiveOpenDoubtsModel.getSubjectAbb());
                                            feedbackGiveDoubtsSubItems.setSubjectHasImage(feedbackGiveOpenDoubtsModel.getSubjectHasImage());
                                            feedbackGiveDoubtsSubItems.setSubjectImageLink(feedbackGiveOpenDoubtsModel.getSubjectImageLink());
                                            feedbackGiveDoubtsSubItems.setTeacherName(feedbackGiveOpenDoubtsModel.getTeacherName());
                                            feedbackGiveDoubtsSubItems.setTeacherAbb(feedbackGiveOpenDoubtsModel.getTeacherAbb());
                                            feedbackGiveDoubtsSubItems.setDateCreated(feedbackGiveOpenDoubtsModel.getDateCreated());
                                            feedbackGiveDoubtsSubItems.setTeacherHasImage(feedbackGiveOpenDoubtsModel.getTeacherHasImage());
                                            feedbackGiveDoubtsSubItems.setTeacherImageLink(feedbackGiveOpenDoubtsModel.getTeacherImageLink());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtClosedByUserName(feedbackGiveOpenDoubtsModel.getFeedbackDoubtClosedByUserName());
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsHeaderTitle("Open Doubts");
                                            feedbackGiveDoubtsSubItems.setHeader(feedbackGiveDoubtsExpandableHeaderItem);
                                            feedbackGiveDoubtsExpandableHeaderItem.addFeedbackGiveSubItem(feedbackGiveDoubtsSubItems);
                                            iterator++;
                                        }

                                        if (iterator == 0) {
                                            /*Do nothing*/
                                        } else {
                                            feedbackGiveDoubtsExpandableHeaderItem.setFeedbackGiveDoubtsHeaderTitle("Open Doubts");
                                            mItems.add(feedbackGiveDoubtsExpandableHeaderItem);
                                        }
                                    }
                                }
                            }
                            break;

                            case 4: {
                                int iterator = 0;
                                if (listOfFeedbackGiveClosedDoubtsModel != null) {
                                    int listSize = listOfFeedbackGiveClosedDoubtsModel.size();
                                    if (listSize > 0) {
                                        feedbackGiveDoubtsExpandableHeaderItem = new FeedbackGiveDoubtsExpandableHeaderItem("EH" + i);
                                        for (int j = 0; j < listSize; j++) {
                                            feedbackGiveClosedDoubtsModel = listOfFeedbackGiveClosedDoubtsModel.get(j);
                                            feedbackGiveDoubtsSubItems = new FeedbackGiveDoubtsSubItem(feedbackGiveDoubtsExpandableHeaderItem.getId() + "-SB" + j);
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsRootLayout(View.VISIBLE);
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtChatId(feedbackGiveClosedDoubtsModel.getFeedbackDoubtChatId());
                                            feedbackGiveDoubtsSubItems.setFeedbackExpiryDate(feedbackGiveClosedDoubtsModel.getFeedbackExpiryDate());
                                            feedbackGiveDoubtsSubItems.setSessionCreated(feedbackGiveClosedDoubtsModel.getSessionCreated());
                                            feedbackGiveDoubtsSubItems.setSessionNumber(feedbackGiveClosedDoubtsModel.getSessionNumber());
                                            feedbackGiveDoubtsSubItems.setSessionTitle(feedbackGiveClosedDoubtsModel.getSessionTitle());
                                            feedbackGiveDoubtsSubItems.setSessionDescription(feedbackGiveClosedDoubtsModel.getSessionDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtRoom(feedbackGiveClosedDoubtsModel.getFeedbackDoubtRoom());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtTitle(feedbackGiveClosedDoubtsModel.getFeedbackDoubtTitle());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtDescription(feedbackGiveClosedDoubtsModel.getFeedbackDoubtDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtIsClosed(feedbackGiveClosedDoubtsModel.getFeedbackDoubtIsClosed());
                                            feedbackGiveDoubtsSubItems.setUnreadMessagesCount(feedbackGiveClosedDoubtsModel.getUnreadMessagesCount());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtLastMessage(feedbackGiveClosedDoubtsModel.getFeedbackDoubtLastMessage());
                                            feedbackGiveDoubtsSubItems.setChapterTitle(feedbackGiveClosedDoubtsModel.getChapterTitle());
                                            feedbackGiveDoubtsSubItems.setChapterPosition(feedbackGiveClosedDoubtsModel.getChapterPosition());
                                            feedbackGiveDoubtsSubItems.setChapterDescription(feedbackGiveOpenDoubtsModel.getChapterDescription());
                                            feedbackGiveDoubtsSubItems.setSubjectTitle(feedbackGiveClosedDoubtsModel.getSubjectTitle());
                                            feedbackGiveDoubtsSubItems.setSubjectAbb(feedbackGiveClosedDoubtsModel.getSubjectAbb());
                                            feedbackGiveDoubtsSubItems.setSubjectHasImage(feedbackGiveClosedDoubtsModel.getSubjectHasImage());
                                            feedbackGiveDoubtsSubItems.setSubjectImageLink(feedbackGiveClosedDoubtsModel.getSubjectImageLink());
                                            feedbackGiveDoubtsSubItems.setTeacherName(feedbackGiveClosedDoubtsModel.getTeacherName());
                                            feedbackGiveDoubtsSubItems.setTeacherAbb(feedbackGiveClosedDoubtsModel.getTeacherAbb());
                                            feedbackGiveDoubtsSubItems.setDateCreated(feedbackGiveClosedDoubtsModel.getDateCreated());
                                            feedbackGiveDoubtsSubItems.setTeacherHasImage(feedbackGiveClosedDoubtsModel.getTeacherHasImage());
                                            feedbackGiveDoubtsSubItems.setTeacherImageLink(feedbackGiveClosedDoubtsModel.getTeacherImageLink());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtClosedByUserName(feedbackGiveClosedDoubtsModel.getFeedbackDoubtClosedByUserName());
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsHeaderTitle("Closed Doubts");
                                            feedbackGiveDoubtsSubItems.setHeader(feedbackGiveDoubtsExpandableHeaderItem);
                                            feedbackGiveDoubtsExpandableHeaderItem.addFeedbackGiveSubItem(feedbackGiveDoubtsSubItems);
                                            iterator++;
                                        }

                                        if (iterator == 0) {
                                            /*Do nothing*/
                                        } else {
                                            feedbackGiveDoubtsExpandableHeaderItem.setFeedbackGiveDoubtsHeaderTitle("Closed Doubts");
                                            mItems.add(feedbackGiveDoubtsExpandableHeaderItem);
                                        }
                                    }
                                }
                            }
                            break;
                        }
                    }
                } else {
                    numberOfHeaders = 2;
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                int iterator = 0;
                                if (listOfFeedbackGiveOpenDoubtsModel != null) {
                                    int listSize = listOfFeedbackGiveOpenDoubtsModel.size();
                                    if (listSize > 0) {
                                        feedbackGiveDoubtsExpandableHeaderItem = new FeedbackGiveDoubtsExpandableHeaderItem("EH" + i);
                                        for (int j = 0; j < listSize; j++) {
                                            feedbackGiveOpenDoubtsModel = listOfFeedbackGiveOpenDoubtsModel.get(j);
                                            feedbackGiveDoubtsSubItems = new FeedbackGiveDoubtsSubItem(feedbackGiveDoubtsExpandableHeaderItem.getId() + "-SB" + j);
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsRootLayout(View.VISIBLE);
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtChatId(feedbackGiveOpenDoubtsModel.getFeedbackDoubtChatId());
                                            feedbackGiveDoubtsSubItems.setFeedbackExpiryDate(feedbackGiveOpenDoubtsModel.getFeedbackExpiryDate());
                                            feedbackGiveDoubtsSubItems.setSessionCreated(feedbackGiveOpenDoubtsModel.getSessionCreated());
                                            feedbackGiveDoubtsSubItems.setSessionNumber(feedbackGiveOpenDoubtsModel.getSessionNumber());
                                            feedbackGiveDoubtsSubItems.setSessionTitle(feedbackGiveOpenDoubtsModel.getSessionTitle());
                                            feedbackGiveDoubtsSubItems.setSessionDescription(feedbackGiveOpenDoubtsModel.getSessionDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtRoom(feedbackGiveOpenDoubtsModel.getFeedbackDoubtRoom());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtTitle(feedbackGiveOpenDoubtsModel.getFeedbackDoubtTitle());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtDescription(feedbackGiveOpenDoubtsModel.getFeedbackDoubtDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtIsClosed(feedbackGiveOpenDoubtsModel.getFeedbackDoubtIsClosed());
                                            feedbackGiveDoubtsSubItems.setUnreadMessagesCount(feedbackGiveOpenDoubtsModel.getUnreadMessagesCount());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtLastMessage(feedbackGiveOpenDoubtsModel.getFeedbackDoubtLastMessage());
                                            feedbackGiveDoubtsSubItems.setChapterTitle(feedbackGiveOpenDoubtsModel.getChapterTitle());
                                            feedbackGiveDoubtsSubItems.setChapterPosition(feedbackGiveOpenDoubtsModel.getChapterPosition());
                                            feedbackGiveDoubtsSubItems.setChapterDescription(feedbackGiveOpenDoubtsModel.getChapterDescription());
                                            feedbackGiveDoubtsSubItems.setSubjectTitle(feedbackGiveOpenDoubtsModel.getSubjectTitle());
                                            feedbackGiveDoubtsSubItems.setSubjectAbb(feedbackGiveOpenDoubtsModel.getSubjectAbb());
                                            feedbackGiveDoubtsSubItems.setSubjectHasImage(feedbackGiveOpenDoubtsModel.getSubjectHasImage());
                                            feedbackGiveDoubtsSubItems.setSubjectImageLink(feedbackGiveOpenDoubtsModel.getSubjectImageLink());
                                            feedbackGiveDoubtsSubItems.setTeacherName(feedbackGiveOpenDoubtsModel.getTeacherName());
                                            feedbackGiveDoubtsSubItems.setTeacherAbb(feedbackGiveOpenDoubtsModel.getTeacherAbb());
                                            feedbackGiveDoubtsSubItems.setDateCreated(feedbackGiveOpenDoubtsModel.getDateCreated());
                                            feedbackGiveDoubtsSubItems.setTeacherHasImage(feedbackGiveOpenDoubtsModel.getTeacherHasImage());
                                            feedbackGiveDoubtsSubItems.setTeacherImageLink(feedbackGiveOpenDoubtsModel.getTeacherImageLink());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtClosedByUserName(feedbackGiveOpenDoubtsModel.getFeedbackDoubtClosedByUserName());
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsHeaderTitle("Open Doubts");
                                            feedbackGiveDoubtsSubItems.setHeader(feedbackGiveDoubtsExpandableHeaderItem);
                                            feedbackGiveDoubtsExpandableHeaderItem.addFeedbackGiveSubItem(feedbackGiveDoubtsSubItems);
                                            iterator++;
                                        }

                                        if (iterator == 0) {
                                            /*Do nothing*/
                                        } else {
                                            feedbackGiveDoubtsExpandableHeaderItem.setFeedbackGiveDoubtsHeaderTitle("Open Doubts");
                                            mItems.add(feedbackGiveDoubtsExpandableHeaderItem);
                                        }
                                    }
                                }
                            }
                            break;

                            case 2: {
                                int iterator = 0;
                                if (listOfFeedbackGiveClosedDoubtsModel != null) {
                                    int listSize = listOfFeedbackGiveClosedDoubtsModel.size();
                                    if (listSize > 0) {
                                        feedbackGiveDoubtsExpandableHeaderItem = new FeedbackGiveDoubtsExpandableHeaderItem("EH" + i);
                                        for (int j = 0; j < listSize; j++) {
                                            feedbackGiveClosedDoubtsModel = listOfFeedbackGiveClosedDoubtsModel.get(j);
                                            feedbackGiveDoubtsSubItems = new FeedbackGiveDoubtsSubItem(feedbackGiveDoubtsExpandableHeaderItem.getId() + "-SB" + j);
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsRootLayout(View.VISIBLE);
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtChatId(feedbackGiveClosedDoubtsModel.getFeedbackDoubtChatId());
                                            feedbackGiveDoubtsSubItems.setFeedbackExpiryDate(feedbackGiveClosedDoubtsModel.getFeedbackExpiryDate());
                                            feedbackGiveDoubtsSubItems.setSessionCreated(feedbackGiveClosedDoubtsModel.getSessionCreated());
                                            feedbackGiveDoubtsSubItems.setSessionNumber(feedbackGiveClosedDoubtsModel.getSessionNumber());
                                            feedbackGiveDoubtsSubItems.setSessionTitle(feedbackGiveClosedDoubtsModel.getSessionTitle());
                                            feedbackGiveDoubtsSubItems.setSessionDescription(feedbackGiveClosedDoubtsModel.getSessionDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtRoom(feedbackGiveClosedDoubtsModel.getFeedbackDoubtRoom());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtTitle(feedbackGiveClosedDoubtsModel.getFeedbackDoubtTitle());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtDescription(feedbackGiveClosedDoubtsModel.getFeedbackDoubtDescription());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtIsClosed(feedbackGiveClosedDoubtsModel.getFeedbackDoubtIsClosed());
                                            feedbackGiveDoubtsSubItems.setUnreadMessagesCount(feedbackGiveClosedDoubtsModel.getUnreadMessagesCount());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtLastMessage(feedbackGiveClosedDoubtsModel.getFeedbackDoubtLastMessage());
                                            feedbackGiveDoubtsSubItems.setChapterTitle(feedbackGiveClosedDoubtsModel.getChapterTitle());
                                            feedbackGiveDoubtsSubItems.setChapterPosition(feedbackGiveClosedDoubtsModel.getChapterPosition());
                                            feedbackGiveDoubtsSubItems.setChapterDescription(feedbackGiveOpenDoubtsModel.getChapterDescription());
                                            feedbackGiveDoubtsSubItems.setSubjectTitle(feedbackGiveClosedDoubtsModel.getSubjectTitle());
                                            feedbackGiveDoubtsSubItems.setSubjectAbb(feedbackGiveClosedDoubtsModel.getSubjectAbb());
                                            feedbackGiveDoubtsSubItems.setSubjectHasImage(feedbackGiveClosedDoubtsModel.getSubjectHasImage());
                                            feedbackGiveDoubtsSubItems.setSubjectImageLink(feedbackGiveClosedDoubtsModel.getSubjectImageLink());
                                            feedbackGiveDoubtsSubItems.setTeacherName(feedbackGiveClosedDoubtsModel.getTeacherName());
                                            feedbackGiveDoubtsSubItems.setTeacherAbb(feedbackGiveClosedDoubtsModel.getTeacherAbb());
                                            feedbackGiveDoubtsSubItems.setDateCreated(feedbackGiveClosedDoubtsModel.getDateCreated());
                                            feedbackGiveDoubtsSubItems.setTeacherHasImage(feedbackGiveClosedDoubtsModel.getTeacherHasImage());
                                            feedbackGiveDoubtsSubItems.setTeacherImageLink(feedbackGiveClosedDoubtsModel.getTeacherImageLink());
                                            feedbackGiveDoubtsSubItems.setFeedbackDoubtClosedByUserName(feedbackGiveClosedDoubtsModel.getFeedbackDoubtClosedByUserName());
                                            feedbackGiveDoubtsSubItems.setFeedbackGiveDoubtsHeaderTitle("Closed Doubts");
                                            feedbackGiveDoubtsSubItems.setHeader(feedbackGiveDoubtsExpandableHeaderItem);
                                            feedbackGiveDoubtsExpandableHeaderItem.addFeedbackGiveSubItem(feedbackGiveDoubtsSubItems);
                                            iterator++;
                                        }

                                        if (iterator == 0) {
                                            /*Do nothing*/
                                        } else {
                                            feedbackGiveDoubtsExpandableHeaderItem.setFeedbackGiveDoubtsHeaderTitle("Closed Doubts");
                                            mItems.add(feedbackGiveDoubtsExpandableHeaderItem);
                                        }
                                    }
                                }
                            }
                            break;
                        }
                    }
                }

                if (mItems.isEmpty()) {
                    Log.d(TAG, "No feedback forms found");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No feedback forms found");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }else{
                    appFlexibleAdapter.updateDataSet(mItems, true);
                }
            }else{
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                avLoadingIndicatorView, updateDatabase);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }else{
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
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                        imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        avLoadingIndicatorView, updateDatabase);
                Log.d(TAG, "errorMessage " + errorMessage);
            }else{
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
