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
import in.thinktek.aayaa.model.lists.feedback.receive.FeedbackResultsModel;
import in.thinktek.aayaa.model.lists.feedback.receive.FeedbackResultsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.feedback.FeedbackReceiveResultsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.feedback.FeedbackReceiveResultsSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseFeedbackResultsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseFeedbackResultsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String url = URL_API + FEEDBACK_LIST_OF_FEEDBACK;
    private static String key = "jsonFeedbackListOfFeedbackResults" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID)
            + String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + FEEDBACK_LIST_OF_FEEDBACK;
    private static FeedbackResultsObjectModel feedbackResultsObjectModel;
    private List<FeedbackResultsModel> listOfFeedbackResultsModel;
    private FeedbackResultsModel feedbackResultsModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    int numberOfHeaders = 3;
    private FeedbackReceiveResultsExpandableHeaderItem feedbackReceiveResultsExpandableHeaderItem;
    private FeedbackReceiveResultsSubItem feedbackReceiveResultsSubItem;
    private static int updateFrequency = 15000; // 15 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseFeedbackResultsService() {
    }

    private static void performInitialCall(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        final String type = "teacher";
        final int selectId = USER_ACCOUNT_ID;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        feedbackResultsObjectModel = mGson.fromJson(response, FeedbackResultsObjectModel.class);
                        error = feedbackResultsObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key + "_" + type + "_" + String.valueOf(USER_ACCOUNT_ID);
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

                    params.put("type", type);
                    params.put("select_id", String.valueOf(selectId));

                    Log.d(TAG, "type " + type);
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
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
                        feedbackResultsObjectModel = mGson.fromJson(response, FeedbackResultsObjectModel.class);
                        error = feedbackResultsObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key + "_" + type + "_" + String.valueOf(USER_ACCOUNT_ID);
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

                    params.put("type", type);
                    params.put("select_id", String.valueOf(selectId));

                    Log.d(TAG, "type " + type);
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    return params;
                }
            };
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createReceiveFeedbackDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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

        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + "_" + type + "_" + String.valueOf(selectId);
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
                    isOnline,type,selectId);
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
                            isOnline,type,selectId);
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
                            type,selectId);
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
                        type,selectId);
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
                                    avLoadingIndicatorView, updateDatabase,type,selectId);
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
                        params.put("select_id", String.valueOf(selectId));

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
                                    avLoadingIndicatorView, updateDatabase,type,selectId);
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
                        params.put("select_id", String.valueOf(selectId));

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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,type,selectId);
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

        if (!response.isEmpty()) {
            feedbackResultsObjectModel = mGson.fromJson(response, FeedbackResultsObjectModel.class);
            error = feedbackResultsObjectModel.isError();
            errorMessage = feedbackResultsObjectModel.getErrorMessage();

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

            if (feedbackResultsObjectModel != null) {
                Log.d(TAG, "JSON feedbackResultsObjectModel Response " + String.valueOf(response));
                listOfFeedbackResultsModel = feedbackResultsObjectModel.getListOfFeedbackResultsModel();

                if (listOfFeedbackResultsModel != null) {
                    Log.d(TAG, "JSON listOfFeedbackResultsModel Response " + String.valueOf(listOfFeedbackResultsModel));
                    Log.d(TAG, "JSON listOfFeedbackResultsModel Size " + String.valueOf(listOfFeedbackResultsModel.size()));
                }
            } else {
                error = true;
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
            if (feedbackResultsObjectModel != null &&
                    listOfFeedbackResultsModel != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1: {
                            feedbackReceiveResultsExpandableHeaderItem = new FeedbackReceiveResultsExpandableHeaderItem("EH" + i);
                            if (listOfFeedbackResultsModel != null) {
                                int listOfFeedbackReceiveResultsModelListSize = listOfFeedbackResultsModel.size();
                                int iterator = 0;
                                for (int j = 0; j < listOfFeedbackReceiveResultsModelListSize; j++) {
                                    feedbackResultsModel = listOfFeedbackResultsModel.get(j);
                                    if (feedbackResultsModel.getFeedbackType() == 0) {
                                        feedbackReceiveResultsSubItem = new FeedbackReceiveResultsSubItem(feedbackReceiveResultsExpandableHeaderItem.getId() + "-SB" + j);
                                        feedbackReceiveResultsSubItem.setFeedbackReceiveRootLayout(View.VISIBLE);
                                        feedbackReceiveResultsSubItem.setFeedbackId(feedbackResultsModel.getFeedbackId());
                                        feedbackReceiveResultsSubItem.setFeedbackEndTime(feedbackResultsModel.getFeedbackEndTime());
                                        feedbackReceiveResultsSubItem.setSessionCreated(feedbackResultsModel.getSessionCreated());
                                        feedbackReceiveResultsSubItem.setSessionNumber(feedbackResultsModel.getSessionNumber());
                                        feedbackReceiveResultsSubItem.setSessionTitle(feedbackResultsModel.getSessionTitle());
                                        feedbackReceiveResultsSubItem.setSessionDescription(feedbackResultsModel.getSessionDescription());
                                        feedbackReceiveResultsSubItem.setIsLive(feedbackResultsModel.getIsLive());
                                        feedbackReceiveResultsSubItem.setFeedbackHasDoubts(feedbackResultsModel.getFeedbackHasDoubts());
                                        feedbackReceiveResultsSubItem.setNumberOfDoubts(feedbackResultsModel.getNumberOfDoubts());
                                        feedbackReceiveResultsSubItem.setFeedbackHasActiveDoubts(feedbackResultsModel.getFeedbackHasActiveDoubts());
                                        feedbackReceiveResultsSubItem.setNumberOfActiveDoubts(feedbackResultsModel.getNumberOfActiveDoubts());
                                        feedbackReceiveResultsSubItem.setMaxValidVotes(feedbackResultsModel.getMaxValidVotes());
                                        feedbackReceiveResultsSubItem.setValidYes(feedbackResultsModel.getValidYes());
                                        feedbackReceiveResultsSubItem.setValidNo(feedbackResultsModel.getValidNo());
                                        feedbackReceiveResultsSubItem.setChapterTitle(feedbackResultsModel.getChapterTitle());
                                        feedbackReceiveResultsSubItem.setChapterPosition(feedbackResultsModel.getChapterPosition());
                                        feedbackReceiveResultsSubItem.setSubjectTitle(feedbackResultsModel.getSubjectTitle());
                                        feedbackReceiveResultsSubItem.setSubjectAbb(feedbackResultsModel.getSubjectAbb());
                                        feedbackReceiveResultsSubItem.setSubjectHasImage(feedbackResultsModel.getSubjectHasImage());
                                        feedbackReceiveResultsSubItem.setSubjectImageLink(feedbackResultsModel.getSubjectImageLink());
                                        feedbackReceiveResultsSubItem.setSchoolDivName(feedbackResultsModel.getSchoolDivName());
                                        feedbackReceiveResultsSubItem.setSchoolDivAbb(feedbackResultsModel.getSchoolDivAbb());
                                        feedbackReceiveResultsSubItem.setSchoolDivHasImage(feedbackResultsModel.getSchoolDivHasImage());
                                        feedbackReceiveResultsSubItem.setSchoolDivImageLink(feedbackResultsModel.getSchoolDivImageLink());
                                        feedbackReceiveResultsSubItem.setFeedbackType(feedbackResultsModel.getFeedbackType());
                                        feedbackReceiveResultsSubItem.setHeader(feedbackReceiveResultsExpandableHeaderItem);
                                        feedbackReceiveResultsExpandableHeaderItem.addFeedbackReceiveSubItem(feedbackReceiveResultsSubItem);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    feedbackReceiveResultsExpandableHeaderItem.setFeedbackReceiveHeaderTitle("Today");
                                    mItems.add(feedbackReceiveResultsExpandableHeaderItem);
                                }
                            }
                        }break;

                        case 2: {
                            feedbackReceiveResultsExpandableHeaderItem = new FeedbackReceiveResultsExpandableHeaderItem("EH" + i);
                            if (listOfFeedbackResultsModel != null) {
                                int listOfFeedbackReceiveResultsModelListSize = listOfFeedbackResultsModel.size();
                                int iterator = 0;
                                for (int j = 0; j < listOfFeedbackReceiveResultsModelListSize; j++) {
                                    feedbackResultsModel = listOfFeedbackResultsModel.get(j);
                                    if (feedbackResultsModel.getFeedbackType() == 1) {
                                        feedbackReceiveResultsSubItem = new FeedbackReceiveResultsSubItem(feedbackReceiveResultsExpandableHeaderItem.getId() + "-SB" + j);
                                        feedbackReceiveResultsSubItem.setFeedbackReceiveRootLayout(View.VISIBLE);
                                        feedbackReceiveResultsSubItem.setFeedbackId(feedbackResultsModel.getFeedbackId());
                                        feedbackReceiveResultsSubItem.setFeedbackEndTime(feedbackResultsModel.getFeedbackEndTime());
                                        feedbackReceiveResultsSubItem.setSessionCreated(feedbackResultsModel.getSessionCreated());
                                        feedbackReceiveResultsSubItem.setSessionNumber(feedbackResultsModel.getSessionNumber());
                                        feedbackReceiveResultsSubItem.setSessionTitle(feedbackResultsModel.getSessionTitle());
                                        feedbackReceiveResultsSubItem.setSessionDescription(feedbackResultsModel.getSessionDescription());
                                        feedbackReceiveResultsSubItem.setIsLive(feedbackResultsModel.getIsLive());
                                        feedbackReceiveResultsSubItem.setFeedbackHasDoubts(feedbackResultsModel.getFeedbackHasDoubts());
                                        feedbackReceiveResultsSubItem.setNumberOfDoubts(feedbackResultsModel.getNumberOfDoubts());
                                        feedbackReceiveResultsSubItem.setFeedbackHasActiveDoubts(feedbackResultsModel.getFeedbackHasActiveDoubts());
                                        feedbackReceiveResultsSubItem.setNumberOfActiveDoubts(feedbackResultsModel.getNumberOfActiveDoubts());
                                        feedbackReceiveResultsSubItem.setMaxValidVotes(feedbackResultsModel.getMaxValidVotes());
                                        feedbackReceiveResultsSubItem.setValidYes(feedbackResultsModel.getValidYes());
                                        feedbackReceiveResultsSubItem.setValidNo(feedbackResultsModel.getValidNo());
                                        feedbackReceiveResultsSubItem.setChapterTitle(feedbackResultsModel.getChapterTitle());
                                        feedbackReceiveResultsSubItem.setChapterPosition(feedbackResultsModel.getChapterPosition());
                                        feedbackReceiveResultsSubItem.setSubjectTitle(feedbackResultsModel.getSubjectTitle());
                                        feedbackReceiveResultsSubItem.setSubjectAbb(feedbackResultsModel.getSubjectAbb());
                                        feedbackReceiveResultsSubItem.setSubjectHasImage(feedbackResultsModel.getSubjectHasImage());
                                        feedbackReceiveResultsSubItem.setSubjectImageLink(feedbackResultsModel.getSubjectImageLink());
                                        feedbackReceiveResultsSubItem.setSchoolDivName(feedbackResultsModel.getSchoolDivName());
                                        feedbackReceiveResultsSubItem.setSchoolDivAbb(feedbackResultsModel.getSchoolDivAbb());
                                        feedbackReceiveResultsSubItem.setSchoolDivHasImage(feedbackResultsModel.getSchoolDivHasImage());
                                        feedbackReceiveResultsSubItem.setSchoolDivImageLink(feedbackResultsModel.getSchoolDivImageLink());
                                        feedbackReceiveResultsSubItem.setFeedbackType(feedbackResultsModel.getFeedbackType());
                                        feedbackReceiveResultsSubItem.setHeader(feedbackReceiveResultsExpandableHeaderItem);
                                        feedbackReceiveResultsExpandableHeaderItem.addFeedbackReceiveSubItem(feedbackReceiveResultsSubItem);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    feedbackReceiveResultsExpandableHeaderItem.setFeedbackReceiveHeaderTitle("Pending");
                                    mItems.add(feedbackReceiveResultsExpandableHeaderItem);
                                }
                            }
                        }break;

                        case 3: {
                            feedbackReceiveResultsExpandableHeaderItem = new FeedbackReceiveResultsExpandableHeaderItem("EH" + i);
                            if (listOfFeedbackResultsModel != null) {
                                int listOfFeedbackReceiveResultsModelListSize = listOfFeedbackResultsModel.size();
                                int iterator = 0;
                                for (int j = 0; j < listOfFeedbackReceiveResultsModelListSize; j++) {
                                    feedbackResultsModel = listOfFeedbackResultsModel.get(j);
                                    if (feedbackResultsModel.getFeedbackType() > 1) {
                                        feedbackReceiveResultsSubItem = new FeedbackReceiveResultsSubItem(feedbackReceiveResultsExpandableHeaderItem.getId() + "-SB" + j);
                                        feedbackReceiveResultsSubItem.setFeedbackReceiveRootLayout(View.VISIBLE);
                                        feedbackReceiveResultsSubItem.setFeedbackId(feedbackResultsModel.getFeedbackId());
                                        feedbackReceiveResultsSubItem.setFeedbackEndTime(feedbackResultsModel.getFeedbackEndTime());
                                        feedbackReceiveResultsSubItem.setSessionCreated(feedbackResultsModel.getSessionCreated());
                                        feedbackReceiveResultsSubItem.setSessionNumber(feedbackResultsModel.getSessionNumber());
                                        feedbackReceiveResultsSubItem.setSessionTitle(feedbackResultsModel.getSessionTitle());
                                        feedbackReceiveResultsSubItem.setSessionDescription(feedbackResultsModel.getSessionDescription());
                                        feedbackReceiveResultsSubItem.setIsLive(feedbackResultsModel.getIsLive());
                                        feedbackReceiveResultsSubItem.setFeedbackHasDoubts(feedbackResultsModel.getFeedbackHasDoubts());
                                        feedbackReceiveResultsSubItem.setNumberOfDoubts(feedbackResultsModel.getNumberOfDoubts());
                                        feedbackReceiveResultsSubItem.setFeedbackHasActiveDoubts(feedbackResultsModel.getFeedbackHasActiveDoubts());
                                        feedbackReceiveResultsSubItem.setNumberOfActiveDoubts(feedbackResultsModel.getNumberOfActiveDoubts());
                                        feedbackReceiveResultsSubItem.setMaxValidVotes(feedbackResultsModel.getMaxValidVotes());
                                        feedbackReceiveResultsSubItem.setValidYes(feedbackResultsModel.getValidYes());
                                        feedbackReceiveResultsSubItem.setValidNo(feedbackResultsModel.getValidNo());
                                        feedbackReceiveResultsSubItem.setChapterTitle(feedbackResultsModel.getChapterTitle());
                                        feedbackReceiveResultsSubItem.setChapterPosition(feedbackResultsModel.getChapterPosition());
                                        feedbackReceiveResultsSubItem.setSubjectTitle(feedbackResultsModel.getSubjectTitle());
                                        feedbackReceiveResultsSubItem.setSubjectAbb(feedbackResultsModel.getSubjectAbb());
                                        feedbackReceiveResultsSubItem.setSubjectHasImage(feedbackResultsModel.getSubjectHasImage());
                                        feedbackReceiveResultsSubItem.setSubjectImageLink(feedbackResultsModel.getSubjectImageLink());
                                        feedbackReceiveResultsSubItem.setSchoolDivName(feedbackResultsModel.getSchoolDivName());
                                        feedbackReceiveResultsSubItem.setSchoolDivAbb(feedbackResultsModel.getSchoolDivAbb());
                                        feedbackReceiveResultsSubItem.setSchoolDivHasImage(feedbackResultsModel.getSchoolDivHasImage());
                                        feedbackReceiveResultsSubItem.setSchoolDivImageLink(feedbackResultsModel.getSchoolDivImageLink());
                                        feedbackReceiveResultsSubItem.setFeedbackType(feedbackResultsModel.getFeedbackType());
                                        feedbackReceiveResultsSubItem.setHeader(feedbackReceiveResultsExpandableHeaderItem);
                                        feedbackReceiveResultsExpandableHeaderItem.addFeedbackReceiveSubItem(feedbackReceiveResultsSubItem);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    feedbackReceiveResultsExpandableHeaderItem.setFeedbackReceiveHeaderTitle("Expired");
                                    mItems.add(feedbackReceiveResultsExpandableHeaderItem);
                                }
                            }
                        }break;
                    }
                }

                if (mItems.isEmpty()) {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No feedback results found");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));

                } else {
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    Log.d(TAG, "mItems " + String.valueOf(mItems.size()));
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
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,type,selectId);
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,type,selectId);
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
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message,
                                        Snackbar.LENGTH_SHORT);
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
