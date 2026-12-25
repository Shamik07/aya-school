package in.thinktek.aayaa.service.guestSchool;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.RESULT_LIST_OF_GUEST_SCHOOL_RESULTS;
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
import in.thinktek.aayaa.model.lists.examSection.ExamSectionMainExamResultsModel;
import in.thinktek.aayaa.model.lists.examSection.ExamSectionResultsModel;
import in.thinktek.aayaa.model.lists.guest.guestSchool.GuestSchoolResultsMainObjectModel;
import in.thinktek.aayaa.model.lists.guest.guestSchool.GuestSchoolResultsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.ExamSectionMainExamResultsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.ExamSectionMainExamResultsSubItem;
import in.thinktek.aayaa.viewholder.examSection.ExamSectionResultsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.ExamSectionResultsSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseGuestSchoolResultsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseGuestSchoolResultsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonGuestSchoolResults"+ "_" + String.valueOf(USER_ID) +
            "_" +String.valueOf(GUEST_SCHOOL_ID) + "_" + RESULT_LIST_OF_GUEST_SCHOOL_RESULTS;
    private static String url = URL_API + RESULT_LIST_OF_GUEST_SCHOOL_RESULTS;
    private ExamSectionResultsExpandableHeaderItem examSectionResultsExpandableHeaderItem;
    private ExamSectionResultsSubItem examSectionResultsSubItem;
    private ExamSectionMainExamResultsExpandableHeaderItem examSectionMainExamResultsExpandableHeaderItem;
    private ExamSectionMainExamResultsSubItem examSectionMainExamResultsSubItem;
    private static GuestSchoolResultsMainObjectModel guestSchoolResultsMainObjectModel;
    private static GuestSchoolResultsObjectModel guestSchoolResultsObjectModel;
    private static ExamSectionResultsModel examSectionResultsModel;
    private static ExamSectionMainExamResultsModel examSectionMainExamResultsModel;
    private List<ExamSectionResultsModel> listOfExamSectionResultsModel;
    private List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel;
    int numberOfHeaders = 2; /*Main Exams   Exams*/
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;


    public DatabaseGuestSchoolResultsService() {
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
                        guestSchoolResultsMainObjectModel = mGson.fromJson(response, GuestSchoolResultsMainObjectModel.class);
                        error = guestSchoolResultsMainObjectModel.isError();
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

                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
                        guestSchoolResultsMainObjectModel = mGson.fromJson(response, GuestSchoolResultsMainObjectModel.class);
                        error = guestSchoolResultsMainObjectModel.isError();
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

                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                    Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
    public void createGuestSchoolResultsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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

        if(lastApiCallTime == 0){
            Log.d(TAG, "lastApiCallTime == 0");
            showSavedDataMessage = false;
            performTheCall(swipeRefreshLayout, textViewInstruct,
                    imageViewInstruct, avLoadingIndicatorView,
                    context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    isOnline);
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
                            isOnline);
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
                            swipeRefreshLayout,updateDatabase,avLoadingIndicatorView);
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
                        Log.d(TAG, "Response " + response);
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
                                    updateDatabase, avLoadingIndicatorView);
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

                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                        Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
                            appFlexibleAdapter.notifyDataSetChanged();
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView);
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

                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));
                        Log.d(TAG, "guest_school_id " + String.valueOf(GUEST_SCHOOL_ID));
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
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
            guestSchoolResultsMainObjectModel = mGson.fromJson(response, GuestSchoolResultsMainObjectModel.class);
            error = guestSchoolResultsMainObjectModel.isError();
            errorMessage = guestSchoolResultsMainObjectModel.getErrorMessage();
            guestSchoolResultsObjectModel = guestSchoolResultsMainObjectModel.getGuestSchoolResultsObjectModel();

            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    General.saveResponse(response, key, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + key, timeRightNow);
                    editor.apply();
                }
            }

            if (guestSchoolResultsObjectModel != null) {
                Log.d(TAG, "JSON guestSchoolResultsObjectModel Response " + String.valueOf(response));

                listOfExamSectionResultsModel = guestSchoolResultsObjectModel.getListOfExamSectionResultsModel();
                if (listOfExamSectionResultsModel != null) {
                    Log.d(TAG, "JSON ListOfExamSectionResultsModel Response " + String.valueOf(listOfExamSectionResultsModel));
                    Log.d(TAG, "JSON ListOfExamSectionResultsModel Size " + String.valueOf(listOfExamSectionResultsModel.size()));
                }

                listOfExamSectionMainExamResultsModel = guestSchoolResultsObjectModel.getListOfExamSectionMainExamResultsModel();
                if (listOfExamSectionMainExamResultsModel != null) {
                    Log.d(TAG, "JSON ListOfExamSectionMainExamResultsModel Response " + String.valueOf(listOfExamSectionMainExamResultsModel));
                    Log.d(TAG, "JSON ListOfExamSectionMainExamResultsModel Size " + String.valueOf(listOfExamSectionMainExamResultsModel.size()));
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
            if (listOfExamSectionResultsModel != null || listOfExamSectionMainExamResultsModel != null) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                int iterator = 0;
                                int listSize = 0;
                                if (listOfExamSectionMainExamResultsModel != null) {
                                    listSize = listOfExamSectionMainExamResultsModel.size();
                                }

                                if (listSize > 0) {
                                    Log.d(TAG, "listOfExamSectionMainExamsModel listSize " + String.valueOf(listSize));
                                    examSectionMainExamResultsExpandableHeaderItem = new ExamSectionMainExamResultsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        examSectionMainExamResultsModel = listOfExamSectionMainExamResultsModel.get(j);
                                        if (examSectionMainExamResultsModel.getResultState() == 0) {
                                            examSectionMainExamResultsSubItem = new ExamSectionMainExamResultsSubItem(examSectionMainExamResultsExpandableHeaderItem.getId() + "-SB" + j);
                                            examSectionMainExamResultsSubItem.setRootLayout(View.VISIBLE);
                                            examSectionMainExamResultsSubItem.setExamMainId(examSectionMainExamResultsModel.getExamMainId());
                                            examSectionMainExamResultsSubItem.setExamTitle(examSectionMainExamResultsModel.getExamTitle());
                                            examSectionMainExamResultsSubItem.setExamAbb(examSectionMainExamResultsModel.getExamAbb());
                                            examSectionMainExamResultsSubItem.setExamHasImage(examSectionMainExamResultsModel.getExamHasImage());
                                            examSectionMainExamResultsSubItem.setExamImageLink(examSectionMainExamResultsModel.getExamImageLink());
                                            examSectionMainExamResultsSubItem.setNumberOfStudents(examSectionMainExamResultsModel.getNumberOfStudents());
                                            examSectionMainExamResultsSubItem.setNumberOfChecked(examSectionMainExamResultsModel.getNumberOfChecked());
                                            examSectionMainExamResultsSubItem.setNumberOfCommented(examSectionMainExamResultsModel.getNumberOfCommented());
                                            examSectionMainExamResultsSubItem.setNumberOfPapers(examSectionMainExamResultsModel.getNumberOfPapers());
                                            examSectionMainExamResultsSubItem.setExamStartDate(examSectionMainExamResultsModel.getExamStartDate());
                                            examSectionMainExamResultsSubItem.setDivisionName(examSectionMainExamResultsModel.getDivisionName());
                                            examSectionMainExamResultsSubItem.setDivisionAbb(examSectionMainExamResultsModel.getDivisionAbb());
                                            examSectionMainExamResultsSubItem.setDivisionHasImage(examSectionMainExamResultsModel.getDivisionHasImage());
                                            examSectionMainExamResultsSubItem.setDivisionImageLink(examSectionMainExamResultsModel.getDivisionImageLink());
                                            examSectionMainExamResultsSubItem.setTeacherName(examSectionMainExamResultsModel.getTeacherName());
                                            examSectionMainExamResultsSubItem.setTeacherAbb(examSectionMainExamResultsModel.getTeacherAbb());
                                            examSectionMainExamResultsSubItem.setTeacherHasImage(examSectionMainExamResultsModel.getTeacherHasImage());
                                            examSectionMainExamResultsSubItem.setTeacherImageLink(examSectionMainExamResultsModel.getTeacherImageLink());
                                            examSectionMainExamResultsSubItem.setResultState(examSectionMainExamResultsModel.getResultState());
                                            examSectionMainExamResultsSubItem.setFirstRankerFirstName(examSectionMainExamResultsModel.getFirstRankerFirstName());
                                            examSectionMainExamResultsSubItem.setSecondRankerFirstName(examSectionMainExamResultsModel.getSecondRankerFirstName());
                                            examSectionMainExamResultsSubItem.setThirdRankerFirstName(examSectionMainExamResultsModel.getThirdRankerFirstName());
                                            examSectionMainExamResultsSubItem.setFirstRankerLastName(examSectionMainExamResultsModel.getFirstRankerLastName());
                                            examSectionMainExamResultsSubItem.setSecondRankerLastName(examSectionMainExamResultsModel.getSecondRankerLastName());
                                            examSectionMainExamResultsSubItem.setThirdRankerLastName(examSectionMainExamResultsModel.getThirdRankerLastName());
                                            examSectionMainExamResultsSubItem.setFirstRankerPercentage(examSectionMainExamResultsModel.getFirstRankerPercentage());
                                            examSectionMainExamResultsSubItem.setSecondRankerPercentage(examSectionMainExamResultsModel.getSecondRankerPercentage());
                                            examSectionMainExamResultsSubItem.setThirdRankerPercentage(examSectionMainExamResultsModel.getThirdRankerPercentage());
                                            examSectionMainExamResultsSubItem.setAverageRankerPercentage(examSectionMainExamResultsModel.getAverageRankerPercentage());
                                            examSectionMainExamResultsSubItem.setHasClassTeacher(examSectionMainExamResultsModel.getHasClassTeacher());
                                            examSectionMainExamResultsSubItem.setHeader(examSectionMainExamResultsExpandableHeaderItem);
                                            examSectionMainExamResultsExpandableHeaderItem.addExamSectionMainExamResultsSubItem(examSectionMainExamResultsSubItem);
                                            iterator++;
                                        }
                                    }
                                    if (iterator == 0) {
                                        /*Do nothing*/
                                    } else {
                                        examSectionMainExamResultsExpandableHeaderItem.setHeaderTitle("Main exams");
                                        mItems.add(examSectionMainExamResultsExpandableHeaderItem);
                                    }
                                }
                            }break;

                            case 2: {
                                int iterator = 0;
                                int listSize = 0;
                                if (listOfExamSectionResultsModel != null) {
                                    listSize = listOfExamSectionResultsModel.size();
                                }

                                if (listSize > 0) {
                                    Log.d(TAG, "listOfExamSectionMainExamsModel listSize " + String.valueOf(listSize));
                                    examSectionResultsExpandableHeaderItem = new ExamSectionResultsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        examSectionResultsModel = listOfExamSectionResultsModel.get(j);
                                        if (examSectionResultsModel.getResultState() == 0) {
                                            examSectionResultsSubItem = new ExamSectionResultsSubItem(examSectionResultsExpandableHeaderItem.getId() + "-SB" + j);
                                            examSectionResultsSubItem.setRootLayout(View.VISIBLE);
                                            examSectionResultsSubItem.setExamId(examSectionResultsModel.getExamId());
                                            examSectionResultsSubItem.setExamTitle(examSectionResultsModel.getExamTitle());
                                            examSectionResultsSubItem.setExamAbb(examSectionResultsModel.getExamAbb());
                                            examSectionResultsSubItem.setExamHasImage(examSectionResultsModel.getExamHasImage());
                                            examSectionResultsSubItem.setExamImageLink(examSectionResultsModel.getExamImageLink());
                                            examSectionResultsSubItem.setNumberOfStudents(examSectionResultsModel.getNumberOfStudents());
                                            examSectionResultsSubItem.setNumberOfChecked(examSectionResultsModel.getNumberOfChecked());
                                            examSectionResultsSubItem.setNumberOfCommented(examSectionResultsModel.getNumberOfCommented());
                                            examSectionResultsSubItem.setIsPartOfMainExam(examSectionResultsModel.getIsPartOfMainExam());
                                            examSectionResultsSubItem.setMainExamName(examSectionResultsModel.getMainExamName());
                                            examSectionResultsSubItem.setSubjectName(examSectionResultsModel.getSubjectName());
                                            examSectionResultsSubItem.setSubjectAbb(examSectionResultsModel.getSubjectAbb());
                                            examSectionResultsSubItem.setExamPassingMarks(examSectionResultsModel.getExamPassingMarks());
                                            examSectionResultsSubItem.setExamMaximumMarks(examSectionResultsModel.getExamMaximumMarks());
                                            examSectionResultsSubItem.setExamStartDate(examSectionResultsModel.getExamStartDate());
                                            examSectionResultsSubItem.setDivisionName(examSectionResultsModel.getDivisionName());
                                            examSectionResultsSubItem.setDivisionAbb(examSectionResultsModel.getDivisionAbb());
                                            examSectionResultsSubItem.setDivisionHasImage(examSectionResultsModel.getDivisionHasImage());
                                            examSectionResultsSubItem.setDivisionImageLink(examSectionResultsModel.getDivisionImageLink());
                                            examSectionResultsSubItem.setTeacherName(examSectionResultsModel.getTeacherName());
                                            examSectionResultsSubItem.setTeacherAbb(examSectionResultsModel.getTeacherAbb());
                                            examSectionResultsSubItem.setTeacherHasImage(examSectionResultsModel.getTeacherHasImage());
                                            examSectionResultsSubItem.setTeacherImageLink(examSectionResultsModel.getTeacherImageLink());
                                            examSectionResultsSubItem.setResultState(examSectionResultsModel.getResultState());
                                            examSectionResultsSubItem.setFirstRankerFirstName(examSectionResultsModel.getFirstRankerFirstName());
                                            examSectionResultsSubItem.setSecondRankerFirstName(examSectionResultsModel.getSecondRankerFirstName());
                                            examSectionResultsSubItem.setThirdRankerFirstName(examSectionResultsModel.getThirdRankerFirstName());
                                            examSectionResultsSubItem.setFirstRankerLastName(examSectionResultsModel.getFirstRankerLastName());
                                            examSectionResultsSubItem.setSecondRankerLastName(examSectionResultsModel.getSecondRankerLastName());
                                            examSectionResultsSubItem.setThirdRankerLastName(examSectionResultsModel.getThirdRankerLastName());
                                            examSectionResultsSubItem.setFirstRankerScore(examSectionResultsModel.getFirstRankerScore());
                                            examSectionResultsSubItem.setSecondRankerScore(examSectionResultsModel.getSecondRankerScore());
                                            examSectionResultsSubItem.setThirdRankerScore(examSectionResultsModel.getThirdRankerScore());
                                            examSectionResultsSubItem.setAverageRankerScore(examSectionResultsModel.getAverageRankerScore());
                                            examSectionResultsSubItem.setHeader(examSectionResultsExpandableHeaderItem);
                                            examSectionResultsExpandableHeaderItem.addExamSectionResultsSubItem(examSectionResultsSubItem);
                                            iterator++;
                                        }
                                    }
                                    if (iterator == 0) {
                                        /*Do nothing*/
                                    } else {
                                        examSectionResultsExpandableHeaderItem.setHeaderTitle("Exams");
                                        mItems.add(examSectionResultsExpandableHeaderItem);
                                    }
                                }
                            }break;
                        }
                    }
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);

                if (mItems.isEmpty()) {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("Institute hasn't uploaded any results\nor hasn't made any results public.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimaryText()));
                }else{
                    appFlexibleAdapter.updateDataSet(mItems, true);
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
                    if(!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
                                   AVLoadingIndicatorView avLoadingIndicatorView){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        
        String response = sharedPreferences.getString(key, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true);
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
