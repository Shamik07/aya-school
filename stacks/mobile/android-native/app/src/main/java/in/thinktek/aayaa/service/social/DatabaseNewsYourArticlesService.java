package in.thinktek.aayaa.service.social;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_LIST_OF_MY_NEWS_ARTICLES;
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
import in.thinktek.aayaa.model.lists.social.news.NewsViewModel;
import in.thinktek.aayaa.model.lists.social.news.NewsViewObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.social.news.NewsViewExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.social.news.NewsViewSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseNewsYourArticlesService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseNewsYourArticlesService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonNewsViewYourArticles" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + NEWS_LIST_OF_MY_NEWS_ARTICLES;
    private static String url = URL_API + NEWS_LIST_OF_MY_NEWS_ARTICLES;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static NewsViewObjectModel newsViewObjectModel;
    private List<NewsViewModel> listOfNewsViewModel;
    private NewsViewModel newsViewModel;
    private NewsViewExpandableHeaderItem newsViewExpandableHeaderItem;
    private NewsViewSubItem newsViewSubItems;
    private static int updateFrequency = 10000; // 10 secs
    private boolean showSavedDataMessage = false;
    private int numberOfHeaders = 4;
    private int selectId = 0;
    private String type = "my";

    public DatabaseNewsYourArticlesService() {
    }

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
                        newsViewObjectModel = mGson.fromJson(response, NewsViewObjectModel.class);
                        error = newsViewObjectModel.isError();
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
                        newsViewObjectModel = mGson.fromJson(response, NewsViewObjectModel.class);
                        error = newsViewObjectModel.isError();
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
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createNewsYourArticlesDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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
        this.selectId = selectId;
        this.type = type;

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
                            imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            updateDatabase, avLoadingIndicatorView);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, swipeRefreshLayout,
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, swipeRefreshLayout,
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
                Log.d(TAG, "Backup Cached Use SavedPreference JSON onErrorResponse updateDatabase "
                        + updateDatabase + " " + errorMessage);
                mItems.clear();
                
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                        imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView);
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

            newsViewObjectModel = mGson.fromJson(response, NewsViewObjectModel.class);
            error = newsViewObjectModel.isError();
            errorMessage = newsViewObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (newsViewObjectModel != null) {

                if (listOfNewsViewModel != null) {
                    listOfNewsViewModel.clear();
                }
                listOfNewsViewModel = newsViewObjectModel.getListOfNewsViewModel();
                if (listOfNewsViewModel != null) {
                    Log.d(TAG, "JSON listOfNewsViewModel Response " + String.valueOf(listOfNewsViewModel));
                    Log.d(TAG, "JSON listOfNewsViewModel Size " + String.valueOf(listOfNewsViewModel.size()));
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
            if (listOfNewsViewModel != null) {
                int listSize = listOfNewsViewModel.size();
                Log.d(TAG, "listOfNewsViewModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                /*Reviewed*/
                                int iterator = 0;
                                newsViewExpandableHeaderItem = new NewsViewExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    newsViewModel = listOfNewsViewModel.get(j);
                                    if (newsViewModel.getHeaderType() == 1) {
                                        newsViewSubItems = new NewsViewSubItem(newsViewExpandableHeaderItem.getId() + "-SB" + i);
                                        newsViewSubItems.setNewsRootLayout(View.VISIBLE);
                                        newsViewSubItems.setNewsPublishedId(newsViewModel.getNewsPublishedId());
                                        newsViewSubItems.setIsCreator(newsViewModel.getIsCreator());
                                        newsViewSubItems.setHasLiked(newsViewModel.getHasLiked());
                                        newsViewSubItems.setHasViewed(newsViewModel.getHasViewed());
                                        newsViewSubItems.setHasCommented(newsViewModel.getHasCommented());
                                        newsViewSubItems.setIsMute(newsViewModel.getIsMute());
                                        newsViewSubItems.setHasFav(newsViewModel.getHasFav());
                                        newsViewSubItems.setArticleHeadline(newsViewModel.getArticleHeadline());
                                        newsViewSubItems.setArticleHeadlineImageLink(newsViewModel.getArticleHeadlineImageLink());
                                        newsViewSubItems.setRoom(newsViewModel.getRoom());
                                        newsViewSubItems.setStudentName(newsViewModel.getStudentName());
                                        newsViewSubItems.setStudentUserSubAccountType(newsViewModel.getStudentUserSubAccountType());
                                        newsViewSubItems.setStudentHasImage(newsViewModel.getStudentHasImage());
                                        newsViewSubItems.setStudentImageLink(newsViewModel.getStudentImageLink());
                                        newsViewSubItems.setStudentAbb(newsViewModel.getStudentAbb());
                                        newsViewSubItems.setSchoolName(newsViewModel.getSchoolName());
                                        newsViewSubItems.setClassName(newsViewModel.getClassName());
                                        newsViewSubItems.setDivName(newsViewModel.getDivName());
                                        newsViewSubItems.setLikeCount(newsViewModel.getLikeCount());
                                        newsViewSubItems.setCommentCount(newsViewModel.getCommentCount());
                                        newsViewSubItems.setDatePublished(newsViewModel.getDatePublished());
                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());

                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());
                                        newsViewSubItems.setNewsId(newsViewModel.getNewsId());
                                        newsViewSubItems.setStudentIsOnline(newsViewModel.getStudentIsOnline());
                                        newsViewSubItems.setStudentId(newsViewModel.getStudentId());
                                        newsViewSubItems.setStudentUserPrimeId(newsViewModel.getStudentUserPrimeId());
                                        newsViewSubItems.setCanReview(newsViewModel.getCanReview());
                                        newsViewSubItems.setReviewText(newsViewModel.getReviewText());
                                        newsViewSubItems.setHasFloatingHeadline(false);

                                        newsViewSubItems.setHeaderType(newsViewModel.getHeaderType());
                                        newsViewSubItems.setNewsType("school");
                                        newsViewSubItems.setHeader(newsViewExpandableHeaderItem);
                                        newsViewExpandableHeaderItem.addViewNewsSubItem(newsViewSubItems);
                                        iterator++;
                                    }
                                }
                                if (iterator > 0) {
                                    newsViewExpandableHeaderItem.setArticleHeadline("Reviewed");
                                    mItems.add(newsViewExpandableHeaderItem);
                                }
                            }
                            break;

                            case 2: {
                                /*Submitted*/
                                int iterator = 0;
                                newsViewExpandableHeaderItem = new NewsViewExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    newsViewModel = listOfNewsViewModel.get(j);
                                    if (newsViewModel.getHeaderType() == 2) {
                                        newsViewSubItems = new NewsViewSubItem(newsViewExpandableHeaderItem.getId() + "-SB" + i);
                                        newsViewSubItems.setNewsRootLayout(View.VISIBLE);
                                        newsViewSubItems.setNewsPublishedId(newsViewModel.getNewsPublishedId());
                                        newsViewSubItems.setIsCreator(newsViewModel.getIsCreator());
                                        newsViewSubItems.setHasLiked(newsViewModel.getHasLiked());
                                        newsViewSubItems.setHasViewed(newsViewModel.getHasViewed());
                                        newsViewSubItems.setHasCommented(newsViewModel.getHasCommented());
                                        newsViewSubItems.setIsMute(newsViewModel.getIsMute());
                                        newsViewSubItems.setHasFav(newsViewModel.getHasFav());
                                        newsViewSubItems.setArticleHeadline(newsViewModel.getArticleHeadline());
                                        newsViewSubItems.setArticleHeadlineImageLink(newsViewModel.getArticleHeadlineImageLink());
                                        newsViewSubItems.setRoom(newsViewModel.getRoom());
                                        newsViewSubItems.setStudentName(newsViewModel.getStudentName());
                                        newsViewSubItems.setStudentUserSubAccountType(newsViewModel.getStudentUserSubAccountType());
                                        newsViewSubItems.setStudentHasImage(newsViewModel.getStudentHasImage());
                                        newsViewSubItems.setStudentImageLink(newsViewModel.getStudentImageLink());
                                        newsViewSubItems.setStudentAbb(newsViewModel.getStudentAbb());
                                        newsViewSubItems.setSchoolName(newsViewModel.getSchoolName());
                                        newsViewSubItems.setClassName(newsViewModel.getClassName());
                                        newsViewSubItems.setDivName(newsViewModel.getDivName());
                                        newsViewSubItems.setLikeCount(newsViewModel.getLikeCount());
                                        newsViewSubItems.setCommentCount(newsViewModel.getCommentCount());
                                        newsViewSubItems.setDatePublished(newsViewModel.getDatePublished());
                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());

                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());
                                        newsViewSubItems.setNewsId(newsViewModel.getNewsId());
                                        newsViewSubItems.setStudentIsOnline(newsViewModel.getStudentIsOnline());
                                        newsViewSubItems.setStudentId(newsViewModel.getStudentId());
                                        newsViewSubItems.setStudentUserPrimeId(newsViewModel.getStudentUserPrimeId());
                                        newsViewSubItems.setCanReview(newsViewModel.getCanReview());
                                        newsViewSubItems.setReviewText(newsViewModel.getReviewText());
                                        newsViewSubItems.setHasFloatingHeadline(false);

                                        newsViewSubItems.setHeaderType(newsViewModel.getHeaderType());
                                        newsViewSubItems.setNewsType("school");
                                        newsViewSubItems.setHeader(newsViewExpandableHeaderItem);
                                        newsViewExpandableHeaderItem.addViewNewsSubItem(newsViewSubItems);
                                        iterator++;
                                    }
                                }
                                if (iterator > 0) {
                                    newsViewExpandableHeaderItem.setArticleHeadline("Submitted");
                                    mItems.add(newsViewExpandableHeaderItem);
                                }
                            }
                            break;

                            case 3: {
                                /*Draft*/
                                int iterator = 0;
                                newsViewExpandableHeaderItem = new NewsViewExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    newsViewModel = listOfNewsViewModel.get(j);
                                    if (newsViewModel.getHeaderType() == 3) {
                                        newsViewSubItems = new NewsViewSubItem(newsViewExpandableHeaderItem.getId() + "-SB" + i);
                                        newsViewSubItems.setNewsRootLayout(View.VISIBLE);
                                        newsViewSubItems.setNewsPublishedId(newsViewModel.getNewsPublishedId());
                                        newsViewSubItems.setIsCreator(newsViewModel.getIsCreator());
                                        newsViewSubItems.setHasLiked(newsViewModel.getHasLiked());
                                        newsViewSubItems.setHasViewed(newsViewModel.getHasViewed());
                                        newsViewSubItems.setHasCommented(newsViewModel.getHasCommented());
                                        newsViewSubItems.setIsMute(newsViewModel.getIsMute());
                                        newsViewSubItems.setHasFav(newsViewModel.getHasFav());
                                        newsViewSubItems.setArticleHeadline(newsViewModel.getArticleHeadline());
                                        newsViewSubItems.setArticleHeadlineImageLink(newsViewModel.getArticleHeadlineImageLink());
                                        newsViewSubItems.setRoom(newsViewModel.getRoom());
                                        newsViewSubItems.setStudentName(newsViewModel.getStudentName());
                                        newsViewSubItems.setStudentUserSubAccountType(newsViewModel.getStudentUserSubAccountType());
                                        newsViewSubItems.setStudentHasImage(newsViewModel.getStudentHasImage());
                                        newsViewSubItems.setStudentImageLink(newsViewModel.getStudentImageLink());
                                        newsViewSubItems.setStudentAbb(newsViewModel.getStudentAbb());
                                        newsViewSubItems.setSchoolName(newsViewModel.getSchoolName());
                                        newsViewSubItems.setClassName(newsViewModel.getClassName());
                                        newsViewSubItems.setDivName(newsViewModel.getDivName());
                                        newsViewSubItems.setLikeCount(newsViewModel.getLikeCount());
                                        newsViewSubItems.setCommentCount(newsViewModel.getCommentCount());
                                        newsViewSubItems.setDatePublished(newsViewModel.getDatePublished());

                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());

                                        newsViewSubItems.setNewsId(newsViewModel.getNewsId());
                                        newsViewSubItems.setStudentIsOnline(newsViewModel.getStudentIsOnline());
                                        newsViewSubItems.setStudentId(newsViewModel.getStudentId());
                                        newsViewSubItems.setStudentUserPrimeId(newsViewModel.getStudentUserPrimeId());
                                        newsViewSubItems.setCanReview(newsViewModel.getCanReview());
                                        newsViewSubItems.setReviewText(newsViewModel.getReviewText());
                                        newsViewSubItems.setHasFloatingHeadline(false);

                                        newsViewSubItems.setHeaderType(newsViewModel.getHeaderType());
                                        newsViewSubItems.setNewsType("school");
                                        newsViewSubItems.setHeader(newsViewExpandableHeaderItem);
                                        newsViewExpandableHeaderItem.addViewNewsSubItem(newsViewSubItems);
                                        iterator++;
                                    }
                                }
                                if (iterator > 0) {
                                    newsViewExpandableHeaderItem.setArticleHeadline("Draft");
                                    mItems.add(newsViewExpandableHeaderItem);
                                }
                            }
                            break;

                            case 4: {
                                /*Published*/
                                int iterator = 0;
                                newsViewExpandableHeaderItem = new NewsViewExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    newsViewModel = listOfNewsViewModel.get(j);
                                    if (newsViewModel.getHeaderType() == 0) {
                                        newsViewSubItems = new NewsViewSubItem(newsViewExpandableHeaderItem.getId() + "-SB" + i);
                                        newsViewSubItems.setNewsRootLayout(View.VISIBLE);
                                        newsViewSubItems.setNewsPublishedId(newsViewModel.getNewsPublishedId());
                                        newsViewSubItems.setIsCreator(newsViewModel.getIsCreator());
                                        newsViewSubItems.setHasLiked(newsViewModel.getHasLiked());
                                        newsViewSubItems.setHasViewed(newsViewModel.getHasViewed());
                                        newsViewSubItems.setHasCommented(newsViewModel.getHasCommented());
                                        newsViewSubItems.setIsMute(newsViewModel.getIsMute());
                                        newsViewSubItems.setHasFav(newsViewModel.getHasFav());
                                        newsViewSubItems.setArticleHeadline(newsViewModel.getArticleHeadline());
                                        newsViewSubItems.setArticleHeadlineImageLink(newsViewModel.getArticleHeadlineImageLink());
                                        newsViewSubItems.setRoom(newsViewModel.getRoom());
                                        newsViewSubItems.setStudentName(newsViewModel.getStudentName());
                                        newsViewSubItems.setStudentUserSubAccountType(newsViewModel.getStudentUserSubAccountType());
                                        newsViewSubItems.setStudentHasImage(newsViewModel.getStudentHasImage());
                                        newsViewSubItems.setStudentImageLink(newsViewModel.getStudentImageLink());
                                        newsViewSubItems.setStudentAbb(newsViewModel.getStudentAbb());
                                        newsViewSubItems.setSchoolName(newsViewModel.getSchoolName());
                                        newsViewSubItems.setClassName(newsViewModel.getClassName());
                                        newsViewSubItems.setDivName(newsViewModel.getDivName());
                                        newsViewSubItems.setLikeCount(newsViewModel.getLikeCount());
                                        newsViewSubItems.setCommentCount(newsViewModel.getCommentCount());
                                        newsViewSubItems.setDatePublished(newsViewModel.getDatePublished());
                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());

                                        newsViewSubItems.setIsPublished(newsViewModel.getIsPublished());
                                        newsViewSubItems.setIsReviewed(newsViewModel.getIsReviewed());
                                        newsViewSubItems.setIsSubmitted(newsViewModel.getIsSubmitted());
                                        newsViewSubItems.setNewsId(newsViewModel.getNewsId());
                                        newsViewSubItems.setStudentIsOnline(newsViewModel.getStudentIsOnline());
                                        newsViewSubItems.setStudentId(newsViewModel.getStudentId());
                                        newsViewSubItems.setStudentUserPrimeId(newsViewModel.getStudentUserPrimeId());
                                        newsViewSubItems.setCanReview(newsViewModel.getCanReview());
                                        newsViewSubItems.setReviewText(newsViewModel.getReviewText());
                                        newsViewSubItems.setHasFloatingHeadline(false);

                                        newsViewSubItems.setHeaderType(newsViewModel.getHeaderType());
                                        newsViewSubItems.setNewsType("school");
                                        newsViewSubItems.setHeader(newsViewExpandableHeaderItem);
                                        newsViewExpandableHeaderItem.addViewNewsSubItem(newsViewSubItems);
                                        iterator++;
                                    }
                                }
                                if (iterator > 0) {
                                    newsViewExpandableHeaderItem.setArticleHeadline("Published");
                                    mItems.add(newsViewExpandableHeaderItem);
                                }
                            }
                            break;
                        }

                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if (appFlexibleAdapter != null) {
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        }
                    }
                    if (mItems.isEmpty()) {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No news articles found.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context,
                                ColorProvider.ColorPrimaryText()));
                    }
                } else if (mItems.isEmpty()) {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No news articles found.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimaryText()));
                }
            } else {
                if (updateDatabase) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with "
                            + APP_NAME + "'s server. Please try again", "warning");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if (!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                        imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String response = sharedPreferences.getString(key, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    true);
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
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout,
                                        message, Snackbar.LENGTH_SHORT);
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
