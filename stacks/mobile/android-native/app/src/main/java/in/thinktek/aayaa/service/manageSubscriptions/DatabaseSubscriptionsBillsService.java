package in.thinktek.aayaa.service.manageSubscriptions;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_LIST_OF_SUBSCRIPTION_BILLS;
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
import in.thinktek.aayaa.model.lists.manageSubscriptions.SubscriptionsBillsModel;
import in.thinktek.aayaa.model.lists.manageSubscriptions.SubscriptionsBillsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.manageSubscriptions.SubscriptionsBillsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.manageSubscriptions.SubscriptionsBillsSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseSubscriptionsBillsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseSubscriptionsBillsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonSubscriptionsBills"  +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + SUBSCRIPTION_LIST_OF_SUBSCRIPTION_BILLS;
    private static String url = URL_API + SUBSCRIPTION_LIST_OF_SUBSCRIPTION_BILLS;
    private SubscriptionsBillsExpandableHeaderItem subscriptionsBillsExpandableHeaderItem;
    private SubscriptionsBillsSubItem subscriptionsBillsSubItem;
    private static SubscriptionsBillsObjectModel subscriptionsBillsObjectModel;
    private SubscriptionsBillsModel subscriptionsBillsModel;
    private List<SubscriptionsBillsModel> listOfSubscriptionsBillsModel;
    int numberOfHeaders = 3; /*if showPaid = 0 - Due Over Upcoming else Paid */
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;

    public DatabaseSubscriptionsBillsService() {
    }
    
    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context) {
        final int showIsPaid = 0;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        subscriptionsBillsObjectModel = mGson.fromJson(response, SubscriptionsBillsObjectModel.class);
                        error = subscriptionsBillsObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key +"_"+ String.valueOf(showIsPaid);
                            General.saveResponse(response, tempKey, context);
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

                    params.put("show_is_paid", String.valueOf(showIsPaid));
                    Log.d(TAG, "show_is_paid " + String.valueOf(showIsPaid));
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
                        subscriptionsBillsObjectModel = mGson.fromJson(response, SubscriptionsBillsObjectModel.class);
                        error = subscriptionsBillsObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key +"_"+ String.valueOf(showIsPaid);
                            General.saveResponse(response, tempKey, context);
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

                    params.put("show_is_paid", String.valueOf(showIsPaid));
                    Log.d(TAG, "show_is_paid " + String.valueOf(showIsPaid));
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
    public void createSubscriptionsBillsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                               final Boolean updateDatabase,
                                               final Context context,
                                               final AppFlexibleAdapter appFlexibleAdapter,
                                               final View coordinatorLayout,
                                               final TextView textViewInstruct,
                                               final ImageView imageViewInstruct,
                                               Boolean isOnline,
                                               final AVLoadingIndicatorView avLoadingIndicatorView,
                                               int showIsPaid) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        mItems.clear();

        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key +"_"+ String.valueOf(showIsPaid);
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
                    isOnline,showIsPaid);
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
                            isOnline,showIsPaid);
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
                            showIsPaid);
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
                        showIsPaid);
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
                                final int showIsPaid) {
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
                                showIsPaid);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,showIsPaid);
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

                        params.put("show_is_paid", String.valueOf(showIsPaid));
                        Log.d(TAG, "show_is_paid " + String.valueOf(showIsPaid));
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
                        }else{
                            setSnackbar(coordinatorLayout,"Retying.. Attempt number "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                                coordinatorLayout, appFlexibleAdapter,false,
                                showIsPaid);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    showIsPaid);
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

                        params.put("show_is_paid", String.valueOf(showIsPaid));
                        Log.d(TAG, "show_is_paid " + String.valueOf(showIsPaid));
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
                        }else{
                            setSnackbar(coordinatorLayout,"Retying.. Attempt number "
                                    +String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                Log.d(TAG, "Backup Cached Use SavedPreference JSON onErrorResponse updateDatabase "
                        + updateDatabase + " " + errorMessage);
                mItems.clear();

                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        showIsPaid);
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
                                int showIsPaid) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            subscriptionsBillsObjectModel = mGson.fromJson(response, SubscriptionsBillsObjectModel.class);
            error = subscriptionsBillsObjectModel.isError();
            errorMessage = subscriptionsBillsObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key +"_"+ String.valueOf(showIsPaid);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            if (subscriptionsBillsObjectModel != null) {
                Log.d(TAG, "JSON subscriptionsBillsObjectModel Response " + String.valueOf(response));

                listOfSubscriptionsBillsModel = subscriptionsBillsObjectModel.getSubscriptionsBillsModel();
                if (listOfSubscriptionsBillsModel != null) {
                    Log.d(TAG, "JSON ListOfSubscriptionsBillsModel Response " + String.valueOf(listOfSubscriptionsBillsModel));
                    Log.d(TAG, "JSON ListOfSubscriptionsBillsModel Size " + String.valueOf(listOfSubscriptionsBillsModel.size()));
                } else {
                    error = true;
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
            if (listOfSubscriptionsBillsModel != null) {
                int listSize = listOfSubscriptionsBillsModel.size();
                Log.d(TAG, "listOfSubscriptionsBillsModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    if(showIsPaid < 1){
                        /*Pending*/
                        numberOfHeaders = 2;
                        for (int i = 1; i <= numberOfHeaders; i++) {
                            switch (i) {
                                case 1: {
                                    int iterator = 0;
                                    subscriptionsBillsExpandableHeaderItem = new SubscriptionsBillsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        subscriptionsBillsModel = listOfSubscriptionsBillsModel.get(j);
                                        if (subscriptionsBillsModel.getBillIsOverdue() == 1) {
                                            subscriptionsBillsSubItem = new SubscriptionsBillsSubItem(subscriptionsBillsExpandableHeaderItem.getId() + "-SB" + j);
                                            subscriptionsBillsSubItem.setRootLayout(View.VISIBLE);
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanId(subscriptionsBillsModel.getSubscriptionBillPlanId());
                                            subscriptionsBillsSubItem.setSubscriptionBillId(subscriptionsBillsModel.getSubscriptionBillId());
                                            subscriptionsBillsSubItem.setSubscriptionBillTitle(subscriptionsBillsModel.getSubscriptionBillTitle());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanName(subscriptionsBillsModel.getSubscriptionBillPlanName());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanAbb(subscriptionsBillsModel.getSubscriptionBillPlanAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanHasImage(subscriptionsBillsModel.getSubscriptionBillPlanHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanImageLink(subscriptionsBillsModel.getSubscriptionBillPlanImageLink());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientName(subscriptionsBillsModel.getSubscriptionBillClientName());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientAbb(subscriptionsBillsModel.getSubscriptionBillClientAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientHasImage(subscriptionsBillsModel.getSubscriptionBillClientHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientImageLink(subscriptionsBillsModel.getSubscriptionBillClientImageLink());
                                            subscriptionsBillsSubItem.setBillIsPaid(subscriptionsBillsModel.getBillIsPaid());
                                            subscriptionsBillsSubItem.setNumberOfGraceDaysLeft(subscriptionsBillsModel.getNumberOfGraceDaysLeft());
                                            subscriptionsBillsSubItem.setBillIsActive(subscriptionsBillsModel.getBillIsActive());
                                            subscriptionsBillsSubItem.setNumberOfActiveStudents(subscriptionsBillsModel.getNumberOfActiveStudents());
                                            subscriptionsBillsSubItem.setChargePerActiveStudent(subscriptionsBillsModel.getChargePerActiveStudent());
                                            subscriptionsBillsSubItem.setChargeForActiveStudents(subscriptionsBillsModel.getChargeForActiveStudents());
                                            subscriptionsBillsSubItem.setNumberOfSmsSent(subscriptionsBillsModel.getNumberOfSmsSent());
                                            subscriptionsBillsSubItem.setChargePerSmsSent(subscriptionsBillsModel.getChargePerSmsSent());
                                            subscriptionsBillsSubItem.setChargeForSmsSent(subscriptionsBillsModel.getChargeForSmsSent());
                                            subscriptionsBillsSubItem.setNumberOfApiCalls(subscriptionsBillsModel.getNumberOfApiCalls());
                                            subscriptionsBillsSubItem.setTotalSizeOfApiCalls(subscriptionsBillsModel.getTotalSizeOfApiCalls());
                                            subscriptionsBillsSubItem.setNumberOfFirebaseMessages(subscriptionsBillsModel.getNumberOfFirebaseMessages());
                                            subscriptionsBillsSubItem.setTotalSizeOfFirebaseStorage(subscriptionsBillsModel.getTotalSizeOfFirebaseStorage());
                                            subscriptionsBillsSubItem.setTotalBillPreTax(subscriptionsBillsModel.getTotalBillPreTax());
                                            subscriptionsBillsSubItem.setBillTaxRate(subscriptionsBillsModel.getBillTaxRate());
                                            subscriptionsBillsSubItem.setBillTaxTitle(subscriptionsBillsModel.getBillTaxTitle());
                                            subscriptionsBillsSubItem.setBillTaxedAmount(subscriptionsBillsModel.getBillTaxedAmount());
                                            subscriptionsBillsSubItem.setTotalBillPostTax(subscriptionsBillsModel.getTotalBillPostTax());
                                            subscriptionsBillsSubItem.setCollectedByUserName(subscriptionsBillsModel.getCollectedByUserName());
                                            subscriptionsBillsSubItem.setCollectedByPhoneNumber(subscriptionsBillsModel.getCollectedByPhoneNumber());
                                            subscriptionsBillsSubItem.setCollectedByEmail(subscriptionsBillsModel.getCollectedByEmail());
                                            subscriptionsBillsSubItem.setCollectedByUserAbb(subscriptionsBillsModel.getCollectedByUserAbb());
                                            subscriptionsBillsSubItem.setCollectedByUserSubAccountType(subscriptionsBillsModel.getCollectedByUserSubAccountType());
                                            subscriptionsBillsSubItem.setCollectedByUserImageLink(subscriptionsBillsModel.getCollectedByUserImageLink());
                                            subscriptionsBillsSubItem.setCollectedByUserHasImage(subscriptionsBillsModel.getCollectedByUserHasImage());
                                            subscriptionsBillsSubItem.setCollectedMode(subscriptionsBillsModel.getCollectedMode());
                                            subscriptionsBillsSubItem.setCollectedModeDetails(subscriptionsBillsModel.getCollectedModeDetails());
                                            subscriptionsBillsSubItem.setPrePaidNumberOfStudents(subscriptionsBillsModel.getPrePaidNumberOfStudents());
                                            subscriptionsBillsSubItem.setDateOfCommencement(subscriptionsBillsModel.getDateOfCommencement());
                                            subscriptionsBillsSubItem.setIsDeleted(subscriptionsBillsModel.getIsDeleted());
                                            subscriptionsBillsSubItem.setBillIsOverdue(subscriptionsBillsModel.getBillIsOverdue());
                                            subscriptionsBillsSubItem.setBillIsOnGrace(subscriptionsBillsModel.getBillIsOnGrace());
                                            subscriptionsBillsSubItem.setIsBillFinal(subscriptionsBillsModel.getIsBillFinal());
                                            subscriptionsBillsSubItem.setNumberOfPlanDaysLeft(subscriptionsBillsModel.getNumberOfPlanDaysLeft());
                                            subscriptionsBillsSubItem.setDateOfExpiry(subscriptionsBillsModel.getDateOfExpiry());
                                            subscriptionsBillsSubItem.setDateOfGraceExpiry(subscriptionsBillsModel.getDateOfGraceExpiry());
                                            subscriptionsBillsSubItem.setDateCollected(subscriptionsBillsModel.getDateCollected());
                                            subscriptionsBillsSubItem.setNumberOfActiveUsers(subscriptionsBillsModel.getNumberOfActiveUsers());
                                            subscriptionsBillsSubItem.setNumberOfActiveExStudents(subscriptionsBillsModel.getNumberOfActiveExStudents());
                                            subscriptionsBillsSubItem.setNumberOfActiveTeachers(subscriptionsBillsModel.getNumberOfActiveTeachers());
                                            subscriptionsBillsSubItem.setNumberOfActiveStaff(subscriptionsBillsModel.getNumberOfActiveStaff());
                                            subscriptionsBillsSubItem.setNumberOfActivePrincipals(subscriptionsBillsModel.getNumberOfActivePrincipals());
                                            subscriptionsBillsSubItem.setNumberOfActiveTrustees(subscriptionsBillsModel.getNumberOfActiveTrustees());
                                            subscriptionsBillsSubItem.setNumberOfActiveSchoolAdmins(subscriptionsBillsModel.getNumberOfActiveSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfActiveGuardians(subscriptionsBillsModel.getNumberOfActiveGuardians());
                                            subscriptionsBillsSubItem.setNumberOfStudents(subscriptionsBillsModel.getNumberOfStudents());
                                            subscriptionsBillsSubItem.setNumberOfExStudents(subscriptionsBillsModel.getNumberOfExStudents());
                                            subscriptionsBillsSubItem.setNumberOfTeachers(subscriptionsBillsModel.getNumberOfTeachers());
                                            subscriptionsBillsSubItem.setNumberOfStaff(subscriptionsBillsModel.getNumberOfStaff());
                                            subscriptionsBillsSubItem.setNumberOfPrincipals(subscriptionsBillsModel.getNumberOfPrincipals());
                                            subscriptionsBillsSubItem.setNumberOfTrustees(subscriptionsBillsModel.getNumberOfTrustees());
                                            subscriptionsBillsSubItem.setNumberOfSchoolAdmins(subscriptionsBillsModel.getNumberOfSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfGuardians(subscriptionsBillsModel.getNumberOfGuardians());
                                            subscriptionsBillsSubItem.setNumberOfUsers(subscriptionsBillsModel.getNumberOfUsers());
                                            subscriptionsBillsSubItem.setIsPrePaid(subscriptionsBillsModel.getPlanIsPrepaid());
                                            subscriptionsBillsSubItem.setReceiverUpiId(subscriptionsBillsModel.getReceiverUpiId());
                                            subscriptionsBillsSubItem.setGstin(subscriptionsBillsModel.getGstin());
                                            subscriptionsBillsSubItem.setHeader(subscriptionsBillsExpandableHeaderItem);
                                            subscriptionsBillsExpandableHeaderItem.addSubscriptionsBillsSubItem(subscriptionsBillsSubItem);
                                            iterator++;
                                        }
                                    }
                                    if (iterator == 0) {
                                        /*Do nothing*/
                                    } else {
                                        subscriptionsBillsExpandableHeaderItem.setHeaderTitle("Overdue");
                                        mItems.add(subscriptionsBillsExpandableHeaderItem);

                                    }
                                }break;

                                case 2: {
                                    int iterator = 0;
                                    subscriptionsBillsExpandableHeaderItem = new SubscriptionsBillsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        subscriptionsBillsModel = listOfSubscriptionsBillsModel.get(j);
                                        if (subscriptionsBillsModel.getBillIsOverdue() == 0) {
                                            subscriptionsBillsSubItem = new SubscriptionsBillsSubItem(subscriptionsBillsExpandableHeaderItem.getId() + "-SB" + j);
                                            subscriptionsBillsSubItem.setRootLayout(View.VISIBLE);
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanId(subscriptionsBillsModel.getSubscriptionBillPlanId());
                                            subscriptionsBillsSubItem.setSubscriptionBillId(subscriptionsBillsModel.getSubscriptionBillId());
                                            subscriptionsBillsSubItem.setSubscriptionBillTitle(subscriptionsBillsModel.getSubscriptionBillTitle());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanName(subscriptionsBillsModel.getSubscriptionBillPlanName());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanAbb(subscriptionsBillsModel.getSubscriptionBillPlanAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanHasImage(subscriptionsBillsModel.getSubscriptionBillPlanHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanImageLink(subscriptionsBillsModel.getSubscriptionBillPlanImageLink());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientName(subscriptionsBillsModel.getSubscriptionBillClientName());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientAbb(subscriptionsBillsModel.getSubscriptionBillClientAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientHasImage(subscriptionsBillsModel.getSubscriptionBillClientHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientImageLink(subscriptionsBillsModel.getSubscriptionBillClientImageLink());
                                            subscriptionsBillsSubItem.setBillIsPaid(subscriptionsBillsModel.getBillIsPaid());
                                            subscriptionsBillsSubItem.setNumberOfGraceDaysLeft(subscriptionsBillsModel.getNumberOfGraceDaysLeft());
                                            subscriptionsBillsSubItem.setBillIsActive(subscriptionsBillsModel.getBillIsActive());
                                            subscriptionsBillsSubItem.setNumberOfActiveStudents(subscriptionsBillsModel.getNumberOfActiveStudents());
                                            subscriptionsBillsSubItem.setChargePerActiveStudent(subscriptionsBillsModel.getChargePerActiveStudent());
                                            subscriptionsBillsSubItem.setChargeForActiveStudents(subscriptionsBillsModel.getChargeForActiveStudents());
                                            subscriptionsBillsSubItem.setNumberOfSmsSent(subscriptionsBillsModel.getNumberOfSmsSent());
                                            subscriptionsBillsSubItem.setChargePerSmsSent(subscriptionsBillsModel.getChargePerSmsSent());
                                            subscriptionsBillsSubItem.setChargeForSmsSent(subscriptionsBillsModel.getChargeForSmsSent());
                                            subscriptionsBillsSubItem.setNumberOfApiCalls(subscriptionsBillsModel.getNumberOfApiCalls());
                                            subscriptionsBillsSubItem.setTotalSizeOfApiCalls(subscriptionsBillsModel.getTotalSizeOfApiCalls());
                                            subscriptionsBillsSubItem.setNumberOfFirebaseMessages(subscriptionsBillsModel.getNumberOfFirebaseMessages());
                                            subscriptionsBillsSubItem.setTotalSizeOfFirebaseStorage(subscriptionsBillsModel.getTotalSizeOfFirebaseStorage());
                                            subscriptionsBillsSubItem.setTotalBillPreTax(subscriptionsBillsModel.getTotalBillPreTax());
                                            subscriptionsBillsSubItem.setBillTaxRate(subscriptionsBillsModel.getBillTaxRate());
                                            subscriptionsBillsSubItem.setBillTaxTitle(subscriptionsBillsModel.getBillTaxTitle());
                                            subscriptionsBillsSubItem.setBillTaxedAmount(subscriptionsBillsModel.getBillTaxedAmount());
                                            subscriptionsBillsSubItem.setTotalBillPostTax(subscriptionsBillsModel.getTotalBillPostTax());
                                            subscriptionsBillsSubItem.setCollectedByUserName(subscriptionsBillsModel.getCollectedByUserName());
                                            subscriptionsBillsSubItem.setCollectedByPhoneNumber(subscriptionsBillsModel.getCollectedByPhoneNumber());
                                            subscriptionsBillsSubItem.setCollectedByEmail(subscriptionsBillsModel.getCollectedByEmail());
                                            subscriptionsBillsSubItem.setCollectedByUserAbb(subscriptionsBillsModel.getCollectedByUserAbb());
                                            subscriptionsBillsSubItem.setCollectedByUserSubAccountType(subscriptionsBillsModel.getCollectedByUserSubAccountType());
                                            subscriptionsBillsSubItem.setCollectedByUserImageLink(subscriptionsBillsModel.getCollectedByUserImageLink());
                                            subscriptionsBillsSubItem.setCollectedByUserHasImage(subscriptionsBillsModel.getCollectedByUserHasImage());
                                            subscriptionsBillsSubItem.setCollectedMode(subscriptionsBillsModel.getCollectedMode());
                                            subscriptionsBillsSubItem.setCollectedModeDetails(subscriptionsBillsModel.getCollectedModeDetails());
                                            subscriptionsBillsSubItem.setPrePaidNumberOfStudents(subscriptionsBillsModel.getPrePaidNumberOfStudents());
                                            subscriptionsBillsSubItem.setDateOfCommencement(subscriptionsBillsModel.getDateOfCommencement());
                                            subscriptionsBillsSubItem.setIsDeleted(subscriptionsBillsModel.getIsDeleted());
                                            subscriptionsBillsSubItem.setBillIsOverdue(subscriptionsBillsModel.getBillIsOverdue());
                                            subscriptionsBillsSubItem.setBillIsOnGrace(subscriptionsBillsModel.getBillIsOnGrace());
                                            subscriptionsBillsSubItem.setIsBillFinal(subscriptionsBillsModel.getIsBillFinal());
                                            subscriptionsBillsSubItem.setNumberOfPlanDaysLeft(subscriptionsBillsModel.getNumberOfPlanDaysLeft());
                                            subscriptionsBillsSubItem.setDateOfExpiry(subscriptionsBillsModel.getDateOfExpiry());
                                            subscriptionsBillsSubItem.setDateOfGraceExpiry(subscriptionsBillsModel.getDateOfGraceExpiry());
                                            subscriptionsBillsSubItem.setDateCollected(subscriptionsBillsModel.getDateCollected());
                                            subscriptionsBillsSubItem.setNumberOfActiveUsers(subscriptionsBillsModel.getNumberOfActiveUsers());
                                            subscriptionsBillsSubItem.setNumberOfActiveExStudents(subscriptionsBillsModel.getNumberOfActiveExStudents());
                                            subscriptionsBillsSubItem.setNumberOfActiveTeachers(subscriptionsBillsModel.getNumberOfActiveTeachers());
                                            subscriptionsBillsSubItem.setNumberOfActiveStaff(subscriptionsBillsModel.getNumberOfActiveStaff());
                                            subscriptionsBillsSubItem.setNumberOfActivePrincipals(subscriptionsBillsModel.getNumberOfActivePrincipals());
                                            subscriptionsBillsSubItem.setNumberOfActiveTrustees(subscriptionsBillsModel.getNumberOfActiveTrustees());
                                            subscriptionsBillsSubItem.setNumberOfActiveSchoolAdmins(subscriptionsBillsModel.getNumberOfActiveSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfActiveGuardians(subscriptionsBillsModel.getNumberOfActiveGuardians());
                                            subscriptionsBillsSubItem.setNumberOfStudents(subscriptionsBillsModel.getNumberOfStudents());
                                            subscriptionsBillsSubItem.setNumberOfExStudents(subscriptionsBillsModel.getNumberOfExStudents());
                                            subscriptionsBillsSubItem.setNumberOfTeachers(subscriptionsBillsModel.getNumberOfTeachers());
                                            subscriptionsBillsSubItem.setNumberOfStaff(subscriptionsBillsModel.getNumberOfStaff());
                                            subscriptionsBillsSubItem.setNumberOfPrincipals(subscriptionsBillsModel.getNumberOfPrincipals());
                                            subscriptionsBillsSubItem.setNumberOfTrustees(subscriptionsBillsModel.getNumberOfTrustees());
                                            subscriptionsBillsSubItem.setNumberOfSchoolAdmins(subscriptionsBillsModel.getNumberOfSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfGuardians(subscriptionsBillsModel.getNumberOfGuardians());
                                            subscriptionsBillsSubItem.setNumberOfUsers(subscriptionsBillsModel.getNumberOfUsers());
                                            subscriptionsBillsSubItem.setIsPrePaid(subscriptionsBillsModel.getPlanIsPrepaid());
                                            subscriptionsBillsSubItem.setReceiverUpiId(subscriptionsBillsModel.getReceiverUpiId());
                                            subscriptionsBillsSubItem.setGstin(subscriptionsBillsModel.getGstin());
                                            subscriptionsBillsSubItem.setHeader(subscriptionsBillsExpandableHeaderItem);
                                            subscriptionsBillsExpandableHeaderItem.addSubscriptionsBillsSubItem(subscriptionsBillsSubItem);
                                            iterator++;
                                        }
                                    }
                                    if (iterator == 0) {
                                        /*Do nothing*/
                                    } else {
                                        subscriptionsBillsExpandableHeaderItem.setHeaderTitle("Due");
                                        mItems.add(subscriptionsBillsExpandableHeaderItem);

                                    }
                                }break;
                            }
                        }
                    }else{
                        numberOfHeaders = 2;
                        for (int i = 1; i <= numberOfHeaders; i++) {
                            switch (i) {
                                case 1: {
                                    int iterator = 0;
                                    subscriptionsBillsExpandableHeaderItem = new SubscriptionsBillsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        subscriptionsBillsModel = listOfSubscriptionsBillsModel.get(j);
                                        if (subscriptionsBillsModel.getBillIsActive() == 1) {
                                            subscriptionsBillsSubItem = new SubscriptionsBillsSubItem(subscriptionsBillsExpandableHeaderItem.getId() + "-SB" + j);
                                            subscriptionsBillsSubItem.setRootLayout(View.VISIBLE);
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanId(subscriptionsBillsModel.getSubscriptionBillPlanId());
                                            subscriptionsBillsSubItem.setSubscriptionBillId(subscriptionsBillsModel.getSubscriptionBillId());
                                            subscriptionsBillsSubItem.setSubscriptionBillTitle(subscriptionsBillsModel.getSubscriptionBillTitle());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanName(subscriptionsBillsModel.getSubscriptionBillPlanName());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanAbb(subscriptionsBillsModel.getSubscriptionBillPlanAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanHasImage(subscriptionsBillsModel.getSubscriptionBillPlanHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanImageLink(subscriptionsBillsModel.getSubscriptionBillPlanImageLink());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientName(subscriptionsBillsModel.getSubscriptionBillClientName());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientAbb(subscriptionsBillsModel.getSubscriptionBillClientAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientHasImage(subscriptionsBillsModel.getSubscriptionBillClientHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientImageLink(subscriptionsBillsModel.getSubscriptionBillClientImageLink());
                                            subscriptionsBillsSubItem.setBillIsPaid(subscriptionsBillsModel.getBillIsPaid());
                                            subscriptionsBillsSubItem.setNumberOfGraceDaysLeft(subscriptionsBillsModel.getNumberOfGraceDaysLeft());
                                            subscriptionsBillsSubItem.setBillIsActive(subscriptionsBillsModel.getBillIsActive());
                                            subscriptionsBillsSubItem.setNumberOfActiveStudents(subscriptionsBillsModel.getNumberOfActiveStudents());
                                            subscriptionsBillsSubItem.setChargePerActiveStudent(subscriptionsBillsModel.getChargePerActiveStudent());
                                            subscriptionsBillsSubItem.setChargeForActiveStudents(subscriptionsBillsModel.getChargeForActiveStudents());
                                            subscriptionsBillsSubItem.setNumberOfSmsSent(subscriptionsBillsModel.getNumberOfSmsSent());
                                            subscriptionsBillsSubItem.setChargePerSmsSent(subscriptionsBillsModel.getChargePerSmsSent());
                                            subscriptionsBillsSubItem.setChargeForSmsSent(subscriptionsBillsModel.getChargeForSmsSent());
                                            subscriptionsBillsSubItem.setNumberOfApiCalls(subscriptionsBillsModel.getNumberOfApiCalls());
                                            subscriptionsBillsSubItem.setTotalSizeOfApiCalls(subscriptionsBillsModel.getTotalSizeOfApiCalls());
                                            subscriptionsBillsSubItem.setNumberOfFirebaseMessages(subscriptionsBillsModel.getNumberOfFirebaseMessages());
                                            subscriptionsBillsSubItem.setTotalSizeOfFirebaseStorage(subscriptionsBillsModel.getTotalSizeOfFirebaseStorage());
                                            subscriptionsBillsSubItem.setTotalBillPreTax(subscriptionsBillsModel.getTotalBillPreTax());
                                            subscriptionsBillsSubItem.setBillTaxRate(subscriptionsBillsModel.getBillTaxRate());
                                            subscriptionsBillsSubItem.setBillTaxTitle(subscriptionsBillsModel.getBillTaxTitle());
                                            subscriptionsBillsSubItem.setBillTaxedAmount(subscriptionsBillsModel.getBillTaxedAmount());
                                            subscriptionsBillsSubItem.setTotalBillPostTax(subscriptionsBillsModel.getTotalBillPostTax());
                                            subscriptionsBillsSubItem.setCollectedByUserName(subscriptionsBillsModel.getCollectedByUserName());
                                            subscriptionsBillsSubItem.setCollectedByPhoneNumber(subscriptionsBillsModel.getCollectedByPhoneNumber());
                                            subscriptionsBillsSubItem.setCollectedByEmail(subscriptionsBillsModel.getCollectedByEmail());
                                            subscriptionsBillsSubItem.setCollectedByUserAbb(subscriptionsBillsModel.getCollectedByUserAbb());
                                            subscriptionsBillsSubItem.setCollectedByUserSubAccountType(subscriptionsBillsModel.getCollectedByUserSubAccountType());
                                            subscriptionsBillsSubItem.setCollectedByUserImageLink(subscriptionsBillsModel.getCollectedByUserImageLink());
                                            subscriptionsBillsSubItem.setCollectedByUserHasImage(subscriptionsBillsModel.getCollectedByUserHasImage());
                                            subscriptionsBillsSubItem.setCollectedMode(subscriptionsBillsModel.getCollectedMode());
                                            subscriptionsBillsSubItem.setCollectedModeDetails(subscriptionsBillsModel.getCollectedModeDetails());
                                            subscriptionsBillsSubItem.setPrePaidNumberOfStudents(subscriptionsBillsModel.getPrePaidNumberOfStudents());
                                            subscriptionsBillsSubItem.setDateOfCommencement(subscriptionsBillsModel.getDateOfCommencement());
                                            subscriptionsBillsSubItem.setIsDeleted(subscriptionsBillsModel.getIsDeleted());
                                            subscriptionsBillsSubItem.setBillIsOverdue(subscriptionsBillsModel.getBillIsOverdue());
                                            subscriptionsBillsSubItem.setBillIsOnGrace(subscriptionsBillsModel.getBillIsOnGrace());
                                            subscriptionsBillsSubItem.setIsBillFinal(subscriptionsBillsModel.getIsBillFinal());
                                            subscriptionsBillsSubItem.setNumberOfPlanDaysLeft(subscriptionsBillsModel.getNumberOfPlanDaysLeft());
                                            subscriptionsBillsSubItem.setDateOfExpiry(subscriptionsBillsModel.getDateOfExpiry());
                                            subscriptionsBillsSubItem.setDateOfGraceExpiry(subscriptionsBillsModel.getDateOfGraceExpiry());
                                            subscriptionsBillsSubItem.setDateCollected(subscriptionsBillsModel.getDateCollected());
                                            subscriptionsBillsSubItem.setNumberOfActiveUsers(subscriptionsBillsModel.getNumberOfActiveUsers());
                                            subscriptionsBillsSubItem.setNumberOfActiveExStudents(subscriptionsBillsModel.getNumberOfActiveExStudents());
                                            subscriptionsBillsSubItem.setNumberOfActiveTeachers(subscriptionsBillsModel.getNumberOfActiveTeachers());
                                            subscriptionsBillsSubItem.setNumberOfActiveStaff(subscriptionsBillsModel.getNumberOfActiveStaff());
                                            subscriptionsBillsSubItem.setNumberOfActivePrincipals(subscriptionsBillsModel.getNumberOfActivePrincipals());
                                            subscriptionsBillsSubItem.setNumberOfActiveTrustees(subscriptionsBillsModel.getNumberOfActiveTrustees());
                                            subscriptionsBillsSubItem.setNumberOfActiveSchoolAdmins(subscriptionsBillsModel.getNumberOfActiveSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfActiveGuardians(subscriptionsBillsModel.getNumberOfActiveGuardians());
                                            subscriptionsBillsSubItem.setNumberOfStudents(subscriptionsBillsModel.getNumberOfStudents());
                                            subscriptionsBillsSubItem.setNumberOfExStudents(subscriptionsBillsModel.getNumberOfExStudents());
                                            subscriptionsBillsSubItem.setNumberOfTeachers(subscriptionsBillsModel.getNumberOfTeachers());
                                            subscriptionsBillsSubItem.setNumberOfStaff(subscriptionsBillsModel.getNumberOfStaff());
                                            subscriptionsBillsSubItem.setNumberOfPrincipals(subscriptionsBillsModel.getNumberOfPrincipals());
                                            subscriptionsBillsSubItem.setNumberOfTrustees(subscriptionsBillsModel.getNumberOfTrustees());
                                            subscriptionsBillsSubItem.setNumberOfSchoolAdmins(subscriptionsBillsModel.getNumberOfSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfGuardians(subscriptionsBillsModel.getNumberOfGuardians());
                                            subscriptionsBillsSubItem.setNumberOfUsers(subscriptionsBillsModel.getNumberOfUsers());
                                            subscriptionsBillsSubItem.setIsPrePaid(subscriptionsBillsModel.getPlanIsPrepaid());
                                            subscriptionsBillsSubItem.setReceiverUpiId(subscriptionsBillsModel.getReceiverUpiId());
                                            subscriptionsBillsSubItem.setGstin(subscriptionsBillsModel.getGstin());
                                            subscriptionsBillsSubItem.setHeader(subscriptionsBillsExpandableHeaderItem);
                                            subscriptionsBillsExpandableHeaderItem.addSubscriptionsBillsSubItem(subscriptionsBillsSubItem);
                                            iterator++;
                                        }
                                    }
                                    if (iterator == 0) {
                                        /*Do nothing*/
                                    } else {
                                        subscriptionsBillsExpandableHeaderItem.setHeaderTitle("Active");
                                        mItems.add(subscriptionsBillsExpandableHeaderItem);

                                    }
                                }break;

                                case 2: {
                                    int iterator = 0;
                                    subscriptionsBillsExpandableHeaderItem = new SubscriptionsBillsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        subscriptionsBillsModel = listOfSubscriptionsBillsModel.get(j);
                                        if (subscriptionsBillsModel.getBillIsActive() == 0) {
                                            subscriptionsBillsSubItem = new SubscriptionsBillsSubItem(subscriptionsBillsExpandableHeaderItem.getId() + "-SB" + j);
                                            subscriptionsBillsSubItem.setRootLayout(View.VISIBLE);
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanId(subscriptionsBillsModel.getSubscriptionBillPlanId());
                                            subscriptionsBillsSubItem.setSubscriptionBillId(subscriptionsBillsModel.getSubscriptionBillId());
                                            subscriptionsBillsSubItem.setSubscriptionBillTitle(subscriptionsBillsModel.getSubscriptionBillTitle());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanName(subscriptionsBillsModel.getSubscriptionBillPlanName());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanAbb(subscriptionsBillsModel.getSubscriptionBillPlanAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanHasImage(subscriptionsBillsModel.getSubscriptionBillPlanHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillPlanImageLink(subscriptionsBillsModel.getSubscriptionBillPlanImageLink());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientName(subscriptionsBillsModel.getSubscriptionBillClientName());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientAbb(subscriptionsBillsModel.getSubscriptionBillClientAbb());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientHasImage(subscriptionsBillsModel.getSubscriptionBillClientHasImage());
                                            subscriptionsBillsSubItem.setSubscriptionBillClientImageLink(subscriptionsBillsModel.getSubscriptionBillClientImageLink());
                                            subscriptionsBillsSubItem.setBillIsPaid(subscriptionsBillsModel.getBillIsPaid());
                                            subscriptionsBillsSubItem.setNumberOfGraceDaysLeft(subscriptionsBillsModel.getNumberOfGraceDaysLeft());
                                            subscriptionsBillsSubItem.setBillIsActive(subscriptionsBillsModel.getBillIsActive());
                                            subscriptionsBillsSubItem.setNumberOfActiveStudents(subscriptionsBillsModel.getNumberOfActiveStudents());
                                            subscriptionsBillsSubItem.setChargePerActiveStudent(subscriptionsBillsModel.getChargePerActiveStudent());
                                            subscriptionsBillsSubItem.setChargeForActiveStudents(subscriptionsBillsModel.getChargeForActiveStudents());
                                            subscriptionsBillsSubItem.setNumberOfSmsSent(subscriptionsBillsModel.getNumberOfSmsSent());
                                            subscriptionsBillsSubItem.setChargePerSmsSent(subscriptionsBillsModel.getChargePerSmsSent());
                                            subscriptionsBillsSubItem.setChargeForSmsSent(subscriptionsBillsModel.getChargeForSmsSent());
                                            subscriptionsBillsSubItem.setNumberOfApiCalls(subscriptionsBillsModel.getNumberOfApiCalls());
                                            subscriptionsBillsSubItem.setTotalSizeOfApiCalls(subscriptionsBillsModel.getTotalSizeOfApiCalls());
                                            subscriptionsBillsSubItem.setNumberOfFirebaseMessages(subscriptionsBillsModel.getNumberOfFirebaseMessages());
                                            subscriptionsBillsSubItem.setTotalSizeOfFirebaseStorage(subscriptionsBillsModel.getTotalSizeOfFirebaseStorage());
                                            subscriptionsBillsSubItem.setTotalBillPreTax(subscriptionsBillsModel.getTotalBillPreTax());
                                            subscriptionsBillsSubItem.setBillTaxRate(subscriptionsBillsModel.getBillTaxRate());
                                            subscriptionsBillsSubItem.setBillTaxTitle(subscriptionsBillsModel.getBillTaxTitle());
                                            subscriptionsBillsSubItem.setBillTaxedAmount(subscriptionsBillsModel.getBillTaxedAmount());
                                            subscriptionsBillsSubItem.setTotalBillPostTax(subscriptionsBillsModel.getTotalBillPostTax());
                                            subscriptionsBillsSubItem.setCollectedByUserName(subscriptionsBillsModel.getCollectedByUserName());
                                            subscriptionsBillsSubItem.setCollectedByPhoneNumber(subscriptionsBillsModel.getCollectedByPhoneNumber());
                                            subscriptionsBillsSubItem.setCollectedByEmail(subscriptionsBillsModel.getCollectedByEmail());
                                            subscriptionsBillsSubItem.setCollectedByUserAbb(subscriptionsBillsModel.getCollectedByUserAbb());
                                            subscriptionsBillsSubItem.setCollectedByUserSubAccountType(subscriptionsBillsModel.getCollectedByUserSubAccountType());
                                            subscriptionsBillsSubItem.setCollectedByUserImageLink(subscriptionsBillsModel.getCollectedByUserImageLink());
                                            subscriptionsBillsSubItem.setCollectedByUserHasImage(subscriptionsBillsModel.getCollectedByUserHasImage());
                                            subscriptionsBillsSubItem.setCollectedMode(subscriptionsBillsModel.getCollectedMode());
                                            subscriptionsBillsSubItem.setCollectedModeDetails(subscriptionsBillsModel.getCollectedModeDetails());
                                            subscriptionsBillsSubItem.setPrePaidNumberOfStudents(subscriptionsBillsModel.getPrePaidNumberOfStudents());
                                            subscriptionsBillsSubItem.setDateOfCommencement(subscriptionsBillsModel.getDateOfCommencement());
                                            subscriptionsBillsSubItem.setIsDeleted(subscriptionsBillsModel.getIsDeleted());
                                            subscriptionsBillsSubItem.setBillIsOverdue(subscriptionsBillsModel.getBillIsOverdue());
                                            subscriptionsBillsSubItem.setBillIsOnGrace(subscriptionsBillsModel.getBillIsOnGrace());
                                            subscriptionsBillsSubItem.setIsBillFinal(subscriptionsBillsModel.getIsBillFinal());
                                            subscriptionsBillsSubItem.setNumberOfPlanDaysLeft(subscriptionsBillsModel.getNumberOfPlanDaysLeft());
                                            subscriptionsBillsSubItem.setDateOfExpiry(subscriptionsBillsModel.getDateOfExpiry());
                                            subscriptionsBillsSubItem.setDateOfGraceExpiry(subscriptionsBillsModel.getDateOfGraceExpiry());
                                            subscriptionsBillsSubItem.setDateCollected(subscriptionsBillsModel.getDateCollected());
                                            subscriptionsBillsSubItem.setNumberOfActiveUsers(subscriptionsBillsModel.getNumberOfActiveUsers());
                                            subscriptionsBillsSubItem.setNumberOfActiveExStudents(subscriptionsBillsModel.getNumberOfActiveExStudents());
                                            subscriptionsBillsSubItem.setNumberOfActiveTeachers(subscriptionsBillsModel.getNumberOfActiveTeachers());
                                            subscriptionsBillsSubItem.setNumberOfActiveStaff(subscriptionsBillsModel.getNumberOfActiveStaff());
                                            subscriptionsBillsSubItem.setNumberOfActivePrincipals(subscriptionsBillsModel.getNumberOfActivePrincipals());
                                            subscriptionsBillsSubItem.setNumberOfActiveTrustees(subscriptionsBillsModel.getNumberOfActiveTrustees());
                                            subscriptionsBillsSubItem.setNumberOfActiveSchoolAdmins(subscriptionsBillsModel.getNumberOfActiveSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfActiveGuardians(subscriptionsBillsModel.getNumberOfActiveGuardians());
                                            subscriptionsBillsSubItem.setNumberOfStudents(subscriptionsBillsModel.getNumberOfStudents());
                                            subscriptionsBillsSubItem.setNumberOfExStudents(subscriptionsBillsModel.getNumberOfExStudents());
                                            subscriptionsBillsSubItem.setNumberOfTeachers(subscriptionsBillsModel.getNumberOfTeachers());
                                            subscriptionsBillsSubItem.setNumberOfStaff(subscriptionsBillsModel.getNumberOfStaff());
                                            subscriptionsBillsSubItem.setNumberOfPrincipals(subscriptionsBillsModel.getNumberOfPrincipals());
                                            subscriptionsBillsSubItem.setNumberOfTrustees(subscriptionsBillsModel.getNumberOfTrustees());
                                            subscriptionsBillsSubItem.setNumberOfSchoolAdmins(subscriptionsBillsModel.getNumberOfSchoolAdmins());
                                            subscriptionsBillsSubItem.setNumberOfGuardians(subscriptionsBillsModel.getNumberOfGuardians());
                                            subscriptionsBillsSubItem.setNumberOfUsers(subscriptionsBillsModel.getNumberOfUsers());
                                            subscriptionsBillsSubItem.setIsPrePaid(subscriptionsBillsModel.getPlanIsPrepaid());
                                            subscriptionsBillsSubItem.setReceiverUpiId(subscriptionsBillsModel.getReceiverUpiId());
                                            subscriptionsBillsSubItem.setGstin(subscriptionsBillsModel.getGstin());
                                            subscriptionsBillsSubItem.setHeader(subscriptionsBillsExpandableHeaderItem);
                                            subscriptionsBillsExpandableHeaderItem.addSubscriptionsBillsSubItem(subscriptionsBillsSubItem);
                                            iterator++;
                                        }
                                    }
                                    if (iterator == 0) {
                                        /*Do nothing*/
                                    } else {
                                        subscriptionsBillsExpandableHeaderItem.setHeaderTitle("Paid");
                                        mItems.add(subscriptionsBillsExpandableHeaderItem);

                                    }
                                }break;
                            }
                        }
                    }

                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(showIsPaid > 0){
                        textViewInstruct.setText("No paid bills found.");
                    }else{
                        textViewInstruct.setText("No pending bills found.");
                    }

                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }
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
                                showIsPaid);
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
                        showIsPaid);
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
                                   final int showIsPaid){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = key +"_"+ String.valueOf(showIsPaid);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,true,
                    showIsPaid);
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
