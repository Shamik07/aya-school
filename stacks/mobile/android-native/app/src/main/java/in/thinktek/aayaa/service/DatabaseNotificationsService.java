package in.thinktek.aayaa.service;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NOTIFICATIONS_LIST_OF_NOTIFICATIONS;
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
import in.thinktek.aayaa.model.lists.home.notifications.NotificationHeadersModel;
import in.thinktek.aayaa.model.lists.home.notifications.NotificationListModel;
import in.thinktek.aayaa.model.lists.home.notifications.NotificationsModel;
import in.thinktek.aayaa.model.lists.home.notifications.NotificationsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.home.NotificationsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.home.NotificationsSubItem;
import timber.log.Timber;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseNotificationsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseNotificationsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static final String key = "jsonNotifications" + "_" + USER_ID + "_" + USER_PRIME_ID + "_" +
            USER_ACCOUNT_ID + "_" + USER_SUB_ACCOUNT_TYPE;
    private static final String url = URL_API + NOTIFICATIONS_LIST_OF_NOTIFICATIONS;
    private static NotificationsObjectModel notificationsObjectModel;
    private List<NotificationsModel> listNotificationsModel;
    private List<NotificationHeadersModel> listNotificationHeadersModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static final int updateFrequency = 30000; // 30 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseNotificationsService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    public void performInitialCall(final Context context){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Timber.tag(TAG).d( "Initialized response %s", response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        notificationsObjectModel = mGson.fromJson(response, NotificationsObjectModel.class);
                        error = notificationsObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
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
                    Timber.tag(TAG).d( "Initialized Error %s", volleyError.getMessage());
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

                    Timber.tag(TAG).d( "user_id %s", USER_ID);
                    Timber.tag(TAG).d( "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                    Timber.tag(TAG).d( "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                    Timber.tag(TAG).d( "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                    Timber.tag(TAG).d( "public_api_token %s", PUBLIC_API_TOKEN);
                    Timber.tag(TAG).d( "is_prime %s", IS_PRIME_STRING);
                    Timber.tag(TAG).d( "is_compressed %s", String.valueOf(IS_COMPRESSED));
                    Timber.tag(TAG).d( "school_id %s", String.valueOf(SCHOOL_ID));
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.tag(TAG).d( "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_10_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.tag(TAG).d( "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.tag(TAG).d( "retry called");
                    Timber.tag(TAG).d( "VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                        throw error;
                    }
                }
            });
            
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Timber.tag(TAG).d( "Initialized response %s", response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        notificationsObjectModel = mGson.fromJson(response, NotificationsObjectModel.class);
                        error = notificationsObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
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
                    Timber.tag(TAG).d( "Initialized Error %s", volleyError.getMessage());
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

                    Timber.tag(TAG).d( "user_id %s", USER_ID);
                    Timber.tag(TAG).d( "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                    Timber.tag(TAG).d( "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                    Timber.tag(TAG).d( "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                    Timber.tag(TAG).d( "public_api_token %s", PUBLIC_API_TOKEN);
                    Timber.tag(TAG).d( "is_prime %s", IS_PRIME_STRING);
                    Timber.tag(TAG).d( "is_compressed %s", String.valueOf(IS_COMPRESSED));
                    Timber.tag(TAG).d( "school_id %s", String.valueOf(SCHOOL_ID));
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Timber.tag(TAG).d( "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_10_SECONDS;
                }
                @Override
                public int getCurrentRetryCount() {
                    Timber.tag(TAG).d( "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }
                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Timber.tag(TAG).d( "retry called");
                    Timber.tag(TAG).d( "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+ VOLLEY_CONNECTION_ATTEMPT_NUMBER);
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
    public void createNotificationsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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
        Timber.tag(TAG).d("cache timeRightNow %s", String.valueOf(timeRightNow));
        long lastApiCallTime = sharedPreferences.getLong("api_call_time_" + key, 0);
        Timber.tag(TAG).d( "cache lastApiCallTime %s", String.valueOf(lastApiCallTime));

        long tempLastApiCallTime;
        if (timeRightNow != lastApiCallTime) {
            tempLastApiCallTime = lastApiCallTime + updateFrequency;
        } else {
            tempLastApiCallTime = timeRightNow - 1;
        }

        if(lastApiCallTime == 0){
            Timber.tag(TAG).d( "lastApiCallTime == 0");
            showSavedDataMessage = false;
            performTheCall(swipeRefreshLayout, textViewInstruct,
                    imageViewInstruct, avLoadingIndicatorView,
                    context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    isOnline);
        }else{
            Timber.tag(TAG).d( "cache tempLastApiCallTime %s", String.valueOf(tempLastApiCallTime));
            if (timeRightNow != lastApiCallTime) {
                Timber.tag(TAG).d( "New response called");
                if (timeRightNow > tempLastApiCallTime) {
                    Timber.tag(TAG).d( "timeRightNow > tempLastApiCallTime");
                    showSavedDataMessage = true;
                    performTheCall(swipeRefreshLayout, textViewInstruct,
                            imageViewInstruct, avLoadingIndicatorView,
                            context, updateDatabase,
                            coordinatorLayout, appFlexibleAdapter,
                            isOnline);
                } else {
                    /*Cache*/
                    Timber.tag(TAG).d( "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout,updateDatabase,avLoadingIndicatorView);
                }
            } else {
                /*Cache*/
                Timber.tag(TAG).d( "Using cache 2");
                showSavedDataMessage = false;
                swipeRefreshLayout.setRefreshing(false);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                avLoadingIndicatorView.hide();
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                        imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView);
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
                        Timber.tag(TAG).d( "Response %s", response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false);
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
                            Timber.tag(TAG).d( "onErrorResponse updateDatabase - %s  errorMessage - %s", updateDatabase, errorMessage);
                            mItems.clear();
                            
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Timber.tag(TAG).d( "onErrorResponse updateDatabase - %s  errorMessage - %s", updateDatabase, errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView);
                        }
                        Timber.tag(TAG).d( "onErrorResponse %s", volleyError.getMessage());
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

                        Timber.tag(TAG).d( "user_id %s", USER_ID);
                        Timber.tag(TAG).d( "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                        Timber.tag(TAG).d( "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                        Timber.tag(TAG).d( "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                        Timber.tag(TAG).d( "public_api_token %s", PUBLIC_API_TOKEN);
                        Timber.tag(TAG).d( "is_prime %s", IS_PRIME_STRING);
                        Timber.tag(TAG).d( "is_compressed %s", String.valueOf(IS_COMPRESSED));
                        Timber.tag(TAG).d( "school_id %s", String.valueOf(SCHOOL_ID));
                        return params;
                    }
                };

                gZipRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Timber.tag(TAG).d( "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_15_SECONDS;
                    }
                    @Override
                    public int getCurrentRetryCount() {
                        Timber.tag(TAG).d( "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }
                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Timber.tag(TAG).d( "retry called");
                        Timber.tag(TAG).d( "VOLLEY_CONNECTION_ATTEMPT_NUMBER is %s", String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                        Timber.tag(TAG).d( "Response %s", response);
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
                            Timber.tag(TAG).d( "onErrorResponse updateDatabase - %s  errorMessage - %s", updateDatabase, errorMessage);
                            mItems.clear();
                            
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Timber.tag(TAG).d( "onErrorResponse updateDatabase - %s  errorMessage - %s", updateDatabase, errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct,swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView);
                        }
                        Timber.tag(TAG).d( "onErrorResponse %s", volleyError.getMessage());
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

                        Timber.tag(TAG).d( "user_id %s", USER_ID);
                        Timber.tag(TAG).d( "user_prime_id %s", String.valueOf(USER_PRIME_ID));
                        Timber.tag(TAG).d( "user_account_id %s", String.valueOf(USER_ACCOUNT_ID));
                        Timber.tag(TAG).d( "user_sub_account_type %s", USER_SUB_ACCOUNT_TYPE);
                        Timber.tag(TAG).d( "public_api_token %s", PUBLIC_API_TOKEN);
                        Timber.tag(TAG).d( "is_prime %s", IS_PRIME_STRING);
                        Timber.tag(TAG).d( "is_compressed %s", String.valueOf(IS_COMPRESSED));
                        Timber.tag(TAG).d( "school_id %s", String.valueOf(SCHOOL_ID));
                        return params;
                    }
                };

                stringRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Timber.tag(TAG).d( "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_15_SECONDS;
                    }
                    @Override
                    public int getCurrentRetryCount() {
                        Timber.tag(TAG).d( "getCurrentRetryCount called");
                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                    }
                    @Override
                    public void retry(VolleyError error) throws VolleyError {
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                        Timber.tag(TAG).d( "retry called");
                        Timber.tag(TAG).d( "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + VOLLEY_CONNECTION_ATTEMPT_NUMBER);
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
                Timber.tag(TAG).d( "Backup Cached Use SavedPreference JSON onErrorResponse updateDatabase - %s  errorMessage - %s", updateDatabase, errorMessage);
                mItems.clear();
                
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Timber.tag(TAG).d( "onErrorResponse updateDatabase - %s  errorMessage - %s", updateDatabase, errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
            if(!usingSavedResponse){
                General.saveResponse(response, key, context);

                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + key, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            notificationsObjectModel = mGson.fromJson(response, NotificationsObjectModel.class);
            error = notificationsObjectModel.isError();
            errorMessage = notificationsObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (notificationsObjectModel != null) {
                Timber.tag(TAG).d( "JSON NotificationsObjectModel Response %s", response);
                NotificationListModel notificationListModel = notificationsObjectModel.getNotificationListModel();

                if (notificationListModel != null) {
                    if (listNotificationHeadersModel != null) {
                        listNotificationHeadersModel.clear();
                    }

                    listNotificationHeadersModel = notificationListModel.getListOfNotificationHeadersModel();
                    if (listNotificationHeadersModel != null) {
                        Timber.tag(TAG).d( "JSON listNotificationHeadersModel Response %s", String.valueOf(listNotificationHeadersModel));
                        Timber.tag(TAG).d( "JSON listNotificationHeadersModel Size %s", String.valueOf(listNotificationHeadersModel.size()));
                    }


                    if (listNotificationsModel != null) {
                        listNotificationsModel.clear();
                    }

                    listNotificationsModel = notificationListModel.getListOfNotificationsModel();
                    if (listNotificationsModel != null) {
                        Timber.tag(TAG).d( "JSON listNotificationsModel Response %s", String.valueOf(listNotificationsModel));
                        Timber.tag(TAG).d( "JSON listNotificationsModel Size %s", String.valueOf(listNotificationsModel.size()));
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
            if (listNotificationHeadersModel != null || listNotificationsModel != null) {
                int numberOfHeaders = 0;
                if (listNotificationHeadersModel != null) {
                    numberOfHeaders = listNotificationHeadersModel.size();
                }
                if(numberOfHeaders == 0){
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);

                    textViewInstruct.setText("No notification for today !");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }else{
                    for (int i = 0; i < numberOfHeaders; i++) {
                        NotificationHeadersModel notificationHeadersModel = listNotificationHeadersModel.get(i);
                        NotificationsExpandableHeaderItem notificationsExpandableHeaderItem = new NotificationsExpandableHeaderItem("EH" + i);
                        notificationsExpandableHeaderItem.setNotificationsHeaderTitle(notificationHeadersModel.getHeaderTitle());
                        int iterator = 0;
                        int listSize = listNotificationsModel.size();

                        if(listSize > 0){
                            for (int j = 0; j < listSize; j++) {
                                NotificationsModel notificationsModel = listNotificationsModel.get(j);
                                if (notificationsModel.getNotificationType().equalsIgnoreCase(notificationHeadersModel.getHeaderTitle())) {
                                    NotificationsSubItem notificationsSubItems = new NotificationsSubItem(notificationsExpandableHeaderItem.getId() + "-SB" + iterator);
                                    notificationsSubItems.setRootLayout(View.VISIBLE);
                                    notificationsSubItems.setNotificationId(notificationsModel.getNotificationId());
                                    notificationsSubItems.setNotificationType(notificationsModel.getNotificationType());
                                    notificationsSubItems.setNotificationTitle(notificationsModel.getNotificationTitle());
                                    notificationsSubItems.setNotificationDescription(notificationsModel.getNotificationDescription());
                                    notificationsSubItems.setNotificationHasImage(notificationsModel.getNotificationHasImage());
                                    notificationsSubItems.setNotificationIconImage(notificationsModel.getNotificationIconImage());
                                    notificationsSubItems.setNotificationIconText(notificationsModel.getNotificationIconText());
                                    notificationsSubItems.setNotificationIsDismissible(notificationsModel.getNotificationIsDismissible());
                                    notificationsSubItems.setNotificationDateCreated(notificationsModel.getNotificationDateCreated());
                                    notificationsSubItems.setNotificationIntent1(notificationsModel.getNotificationIntent1());
                                    notificationsSubItems.setNotificationIntent2(notificationsModel.getNotificationIntent2());
                                    notificationsSubItems.setNotificationIntent3(notificationsModel.getNotificationIntent3());
                                    notificationsSubItems.setNotificationIntent4(notificationsModel.getNotificationIntent4());
                                    notificationsSubItems.setCoordinatorLayout(coordinatorLayout);
                                    notificationsSubItems.setHeader(notificationsExpandableHeaderItem);
                                    notificationsExpandableHeaderItem.addNotificationsSubItem(notificationsSubItems);
                                    iterator++;
                                }
                            }
                        }

                        if(iterator > 0){
                            mItems.add(notificationsExpandableHeaderItem);
                        }
                    }

                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    appFlexibleAdapter.updateDataSet(mItems,true);
                }
            }else {
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                updateDatabase, avLoadingIndicatorView);
                    }
                    Timber.tag(TAG).d( "errorMessage %s", errorMessage);
                }
            }
        } else {
            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            } else {
                if(!usingSavedResponse){
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            updateDatabase, avLoadingIndicatorView);
                }
                Timber.tag(TAG).d( "errorMessage " + errorMessage);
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
                                   AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String response = sharedPreferences.getString(key, defaultValue);
        Timber.tag(TAG).d( "JSON Saved Response %s", response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,true);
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
