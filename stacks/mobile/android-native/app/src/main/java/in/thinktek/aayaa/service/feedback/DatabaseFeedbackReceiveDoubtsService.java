package in.thinktek.aayaa.service.feedback;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.FEEDBACK_RECEIVE_DOUBTS_FEEDBACK;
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
import in.thinktek.aayaa.model.lists.feedback.doubts.FeedbackDoubtsListMainObjectModel;
import in.thinktek.aayaa.model.lists.feedback.doubts.FeedbackDoubtsListModel;
import in.thinktek.aayaa.model.lists.feedback.doubts.FeedbackDoubtsListObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.feedback.FeedbackReceiveDoubtsListExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.feedback.FeedbackReceiveDoubtsListSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseFeedbackReceiveDoubtsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseFeedbackReceiveDoubtsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonFeedbackReceiveDoubtsFeedback" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + FEEDBACK_RECEIVE_DOUBTS_FEEDBACK;
    private static String url = URL_API + FEEDBACK_RECEIVE_DOUBTS_FEEDBACK;
    private static FeedbackDoubtsListMainObjectModel feedbackDoubtsListMainObjectModel;
    private static FeedbackDoubtsListObjectModel feedbackDoubtsListObjectModel;
    private static FeedbackDoubtsListModel feedbackDoubtsListModel;
    private List<FeedbackDoubtsListModel> listOfFeedbackDoubtsListModel;
    private FeedbackReceiveDoubtsListExpandableHeaderItem feedbackReceiveDoubtsListExpandableHeaderItem;
    private FeedbackReceiveDoubtsListSubItem feedbackReceiveDoubtsListSubItem;
    private FeedbackReceiveDoubtsListExpandableHeaderItem openFeedbackReceiveDoubtsListExpandableHeaderItem;
    private FeedbackReceiveDoubtsListExpandableHeaderItem closedFeedbackReceiveDoubtsListExpandableHeaderItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;
    private static int feedbackId = 0;
    private int evaluation;
    private int numberOfDoubts;
    private int numberOfActiveDoubts;
    private int feedbackIsExpired;
    private String feedbackExpiryDateTag;
    private int startTimeMilli;

    public DatabaseFeedbackReceiveDoubtsService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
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
                        feedbackDoubtsListMainObjectModel = mGson.fromJson(response, FeedbackDoubtsListMainObjectModel.class);
                        error = feedbackDoubtsListMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key  +"_"+ String.valueOf(feedbackId);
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

                    params.put("feedback_id", String.valueOf(feedbackId));
                    Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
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
                        feedbackDoubtsListMainObjectModel = mGson.fromJson(response, FeedbackDoubtsListMainObjectModel.class);
                        error = feedbackDoubtsListMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key  +"_"+ String.valueOf(feedbackId);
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

                    params.put("feedback_id", String.valueOf(feedbackId));
                    Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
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
    public void createFeedbackReceiveDoubtsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                    final Boolean updateDatabase,
                                                    final Context context,
                                                    final AppFlexibleAdapter appFlexibleAdapter,
                                                    final View coordinatorLayout,
                                                    final TextView textViewInstruct,
                                                    final ImageView imageViewInstruct,
                                                    Boolean isOnline,
                                                    final AVLoadingIndicatorView avLoadingIndicatorView,
                                                    final int feedbackId){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        mItems.clear();

        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key  +"_"+ String.valueOf(feedbackId);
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
                    isOnline,feedbackId);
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
                            isOnline,feedbackId);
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
                            feedbackId);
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
                        updateDatabase, avLoadingIndicatorView,
                        feedbackId);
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
                                final int feedbackId) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,
                                feedbackId);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    feedbackId);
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

                        params.put("feedback_id", String.valueOf(feedbackId));
                        Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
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
                                coordinatorLayout, appFlexibleAdapter, false,
                                feedbackId);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    feedbackId);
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

                        params.put("feedback_id", String.valueOf(feedbackId));
                        Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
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
                        feedbackId);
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
                                int feedbackId) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            feedbackDoubtsListMainObjectModel = mGson.fromJson(response, FeedbackDoubtsListMainObjectModel.class);
            error = feedbackDoubtsListMainObjectModel.isError();
            errorMessage = feedbackDoubtsListMainObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key  +"_"+ String.valueOf(feedbackId);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            if (feedbackDoubtsListMainObjectModel != null) {
                Log.d(TAG, "JSON FeedbackDoubtsListMainObjectModel Response " + String.valueOf(response));
                feedbackDoubtsListObjectModel = feedbackDoubtsListMainObjectModel.getFeedbackDoubtsListObjectModel();
                if(feedbackDoubtsListObjectModel != null){
                    evaluation = feedbackDoubtsListObjectModel.getEvaluation();
                    numberOfDoubts = feedbackDoubtsListObjectModel.getNumberOfDoubts();
                    numberOfActiveDoubts = feedbackDoubtsListObjectModel.getNumberOfActiveDoubts();
                    feedbackIsExpired = feedbackDoubtsListObjectModel.getFeedbackIsExpired();
                    feedbackExpiryDateTag = feedbackDoubtsListObjectModel.getFeedbackExpiryDateTag();
                    startTimeMilli = feedbackDoubtsListObjectModel.getStartTimeMilli();

                    listOfFeedbackDoubtsListModel = feedbackDoubtsListObjectModel.getListOfFeedbackDoubtsListModel();
                    if (listOfFeedbackDoubtsListModel != null) {
                        Log.d(TAG, "JSON listOfFeedbackDoubtsListModel Response " + String.valueOf(listOfFeedbackDoubtsListModel));
                        Log.d(TAG, "JSON listOfFeedbackDoubtsListModel Size " + String.valueOf(listOfFeedbackDoubtsListModel.size()));
                    } else {
                        error = true;
                    }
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
            if (feedbackDoubtsListMainObjectModel != null) {
                feedbackReceiveDoubtsListExpandableHeaderItem = new FeedbackReceiveDoubtsListExpandableHeaderItem("EH" + 0);
                feedbackReceiveDoubtsListSubItem = new FeedbackReceiveDoubtsListSubItem(feedbackReceiveDoubtsListExpandableHeaderItem.getId() + "-SB" + 0);
                feedbackReceiveDoubtsListSubItem.setRootLayout(View.VISIBLE);
                feedbackReceiveDoubtsListSubItem.setEvaluation(evaluation);
                feedbackReceiveDoubtsListSubItem.setNumberOfDoubts(numberOfDoubts);
                feedbackReceiveDoubtsListSubItem.setNumberOfActiveDoubts(numberOfActiveDoubts);
                feedbackReceiveDoubtsListSubItem.setFeedbackIsExpired(feedbackIsExpired);
                feedbackReceiveDoubtsListSubItem.setFeedbackExpiryDateTag(feedbackExpiryDateTag);
                feedbackReceiveDoubtsListSubItem.setStartTimeMilli(startTimeMilli);
                feedbackReceiveDoubtsListSubItem.setIsPoll(1);
                feedbackReceiveDoubtsListSubItem.setHeader(feedbackReceiveDoubtsListExpandableHeaderItem);
                feedbackReceiveDoubtsListExpandableHeaderItem.addFeedbackReceiveDoubtsListSubItem(feedbackReceiveDoubtsListSubItem);
                feedbackReceiveDoubtsListExpandableHeaderItem.setHeaderTitle("Poll");
                mItems.add(feedbackReceiveDoubtsListExpandableHeaderItem);
                appFlexibleAdapter.notifyItemInserted(0);

                int listSize = listOfFeedbackDoubtsListModel.size();
                Log.d(TAG, "listOfFeedbackDoubtsListModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    openFeedbackReceiveDoubtsListExpandableHeaderItem = new FeedbackReceiveDoubtsListExpandableHeaderItem("EH" + 1);
                    closedFeedbackReceiveDoubtsListExpandableHeaderItem = new FeedbackReceiveDoubtsListExpandableHeaderItem("EH" + 2);
                    int iteratorOne = 0;
                    int iteratorTwo = 0;
                    for (int i = 0; i <= listSize; i++) {
                        feedbackDoubtsListModel = listOfFeedbackDoubtsListModel.get(i);
                        if(feedbackDoubtsListModel.getIsClosed() > 0){
                            feedbackReceiveDoubtsListSubItem = new FeedbackReceiveDoubtsListSubItem(feedbackReceiveDoubtsListExpandableHeaderItem.getId() + "-SB" + i);
                            feedbackReceiveDoubtsListSubItem.setRootLayout(View.VISIBLE);
                            feedbackReceiveDoubtsListSubItem.setFeedbackDoubtChatId(feedbackDoubtsListModel.getFeedbackDoubtChatId());
                            feedbackReceiveDoubtsListSubItem.setTitle(feedbackDoubtsListModel.getTitle());
                            feedbackReceiveDoubtsListSubItem.setDescription(feedbackDoubtsListModel.getDescription());
                            feedbackReceiveDoubtsListSubItem.setRoom(feedbackDoubtsListModel.getRoom());
                            feedbackReceiveDoubtsListSubItem.setLastMessage(feedbackDoubtsListModel.getLastMessage());
                            feedbackReceiveDoubtsListSubItem.setIsClosed(feedbackDoubtsListModel.getIsClosed());
                            feedbackReceiveDoubtsListSubItem.setClosedByUserName(feedbackDoubtsListModel.getClosedByUserName());
                            feedbackReceiveDoubtsListSubItem.setIsMute(feedbackDoubtsListModel.getIsMute());
                            feedbackReceiveDoubtsListSubItem.setUnreadMessageCount(feedbackDoubtsListModel.getUnreadMessageCount());
                            feedbackReceiveDoubtsListSubItem.setFeedbackChatUserId(feedbackDoubtsListModel.getFeedbackChatUserId());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserPrimeId(feedbackDoubtsListModel.getCreatedByUserPrimeId());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserAccountId(feedbackDoubtsListModel.getCreatedByUserAccountId());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserSubAccountType(feedbackDoubtsListModel.getCreatedByUserSubAccountType());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserHasPic(feedbackDoubtsListModel.getCreatedByUserHasPic());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserPic(feedbackDoubtsListModel.getCreatedByUserPic());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserName(feedbackDoubtsListModel.getCreatedByUserName());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserAbb(feedbackDoubtsListModel.getCreatedByUserAbb());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserLastSeen(feedbackDoubtsListModel.getCreatedByUserLastSeen());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserOnline(feedbackDoubtsListModel.getCreatedByUserOnline());
                            feedbackReceiveDoubtsListSubItem.setDateCreated(feedbackDoubtsListModel.getDateCreated());
                            feedbackReceiveDoubtsListSubItem.setIsPoll(0);
                            feedbackReceiveDoubtsListSubItem.setHeader(closedFeedbackReceiveDoubtsListExpandableHeaderItem);
                            closedFeedbackReceiveDoubtsListExpandableHeaderItem.addFeedbackReceiveDoubtsListSubItem(feedbackReceiveDoubtsListSubItem);
                            iteratorOne++;
                        }else{
                            feedbackReceiveDoubtsListSubItem = new FeedbackReceiveDoubtsListSubItem(feedbackReceiveDoubtsListExpandableHeaderItem.getId() + "-SB" + i);
                            feedbackReceiveDoubtsListSubItem.setRootLayout(View.VISIBLE);
                            feedbackReceiveDoubtsListSubItem.setFeedbackDoubtChatId(feedbackDoubtsListModel.getFeedbackDoubtChatId());
                            feedbackReceiveDoubtsListSubItem.setTitle(feedbackDoubtsListModel.getTitle());
                            feedbackReceiveDoubtsListSubItem.setDescription(feedbackDoubtsListModel.getDescription());
                            feedbackReceiveDoubtsListSubItem.setRoom(feedbackDoubtsListModel.getRoom());
                            feedbackReceiveDoubtsListSubItem.setLastMessage(feedbackDoubtsListModel.getLastMessage());
                            feedbackReceiveDoubtsListSubItem.setIsClosed(feedbackDoubtsListModel.getIsClosed());
                            feedbackReceiveDoubtsListSubItem.setClosedByUserName(feedbackDoubtsListModel.getClosedByUserName());
                            feedbackReceiveDoubtsListSubItem.setIsMute(feedbackDoubtsListModel.getIsMute());
                            feedbackReceiveDoubtsListSubItem.setUnreadMessageCount(feedbackDoubtsListModel.getUnreadMessageCount());
                            feedbackReceiveDoubtsListSubItem.setFeedbackChatUserId(feedbackDoubtsListModel.getFeedbackChatUserId());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserPrimeId(feedbackDoubtsListModel.getCreatedByUserPrimeId());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserAccountId(feedbackDoubtsListModel.getCreatedByUserAccountId());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserSubAccountType(feedbackDoubtsListModel.getCreatedByUserSubAccountType());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserHasPic(feedbackDoubtsListModel.getCreatedByUserHasPic());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserPic(feedbackDoubtsListModel.getCreatedByUserPic());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserName(feedbackDoubtsListModel.getCreatedByUserName());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserAbb(feedbackDoubtsListModel.getCreatedByUserAbb());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserLastSeen(feedbackDoubtsListModel.getCreatedByUserLastSeen());
                            feedbackReceiveDoubtsListSubItem.setCreatedByUserOnline(feedbackDoubtsListModel.getCreatedByUserOnline());
                            feedbackReceiveDoubtsListSubItem.setDateCreated(feedbackDoubtsListModel.getDateCreated());
                            feedbackReceiveDoubtsListSubItem.setIsPoll(0);
                            feedbackReceiveDoubtsListSubItem.setHeader(openFeedbackReceiveDoubtsListExpandableHeaderItem);
                            openFeedbackReceiveDoubtsListExpandableHeaderItem.addFeedbackReceiveDoubtsListSubItem(feedbackReceiveDoubtsListSubItem);
                            iteratorTwo++;
                        } 
                    }

                    if(iteratorTwo > 0){
                        openFeedbackReceiveDoubtsListExpandableHeaderItem.setHeaderTitle("Open Doubts");
                        mItems.add(openFeedbackReceiveDoubtsListExpandableHeaderItem);
                    }

                    if(iteratorOne > 0){
                        closedFeedbackReceiveDoubtsListExpandableHeaderItem.setHeaderTitle("Closed Doubts");
                        mItems.add(closedFeedbackReceiveDoubtsListExpandableHeaderItem);
                    }
                }
                appFlexibleAdapter.notifyDataSetChanged();
                appFlexibleAdapter.updateDataSet(mItems, true);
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
                    if(!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                                feedbackId);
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
            if(!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        feedbackId);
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
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   int feedbackId){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = key  +"_"+ String.valueOf(feedbackId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    feedbackId);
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
