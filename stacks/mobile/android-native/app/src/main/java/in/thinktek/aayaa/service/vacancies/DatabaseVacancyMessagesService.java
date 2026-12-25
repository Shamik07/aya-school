package in.thinktek.aayaa.service.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_LIST_OF_MESSAGES_VACANCIES;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_LIST_OF_MY_VACANCY_MESSAGES;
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
import in.thinktek.aayaa.model.lists.vacancy.VacancyMessagesModel;
import in.thinktek.aayaa.model.lists.vacancy.VacancyMessagesObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.vacancies.VacancyMessagesExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.vacancies.VacancyMessagesSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseVacancyMessagesService extends Thread {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseVacancyMessagesService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();

    private static VacancyMessagesObjectModel vacancyMessagesObjectModel;
    private List<VacancyMessagesModel> listOfVacancyMessagesModel;
    private VacancyMessagesModel vacancyMessagesModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int numberOfHeaders = 4;

    private static String url_1 = URL_API + VACANCY_LIST_OF_MESSAGES_VACANCIES;
    private static String key_1 = "jsonVacanciesMessages" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + VACANCY_LIST_OF_MESSAGES_VACANCIES;


    private static String url_2 = URL_API + VACANCY_LIST_OF_MY_VACANCY_MESSAGES;
    private static String key_2 = "jsonCandidateVacancyMessages" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + VACANCY_LIST_OF_MY_VACANCY_MESSAGES;


    private VacancyMessagesExpandableHeaderItem vacancyMessagesExpandableHeaderItem;
    private VacancyMessagesSubItem vacancyMessagesSubItems;
    private static int updateFrequency = 10000; // 10 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseVacancyMessagesService() {
    }

    public static void performInitialCall(final Context context, final int isCandidate) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        String url;
        if (isCandidate > 0) {
            url = url_2;
        } else {
            url = url_1;
        }
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        vacancyMessagesObjectModel = mGson.fromJson(response, VacancyMessagesObjectModel.class);
                        error = vacancyMessagesObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String key;
                            if (isCandidate > 0) {
                                key = key_2;
                            } else {
                                key = key_1;
                            }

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
                        vacancyMessagesObjectModel = mGson.fromJson(response, VacancyMessagesObjectModel.class);
                        error = vacancyMessagesObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String key;
                            if (isCandidate > 0) {
                                key = key_2;
                            } else {
                                key = key_1;
                            }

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
    public void createVacancyMessagesDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                              final Boolean updateDatabase,
                                              final Context context,
                                              final AppFlexibleAdapter appFlexibleAdapter,
                                              final View coordinatorLayout,
                                              final TextView textViewInstruct,
                                              final ImageView imageViewInstruct,
                                              Boolean isOnline,
                                              final AVLoadingIndicatorView avLoadingIndicatorView,
                                              final int isCandidate) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String key;
        if (isCandidate > 0) {
            key = key_2;
        } else {
            key = key_1;
        }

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
                    isOnline, isCandidate);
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
                            isOnline, isCandidate);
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
                            isCandidate);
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
                        isCandidate);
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
                                final int isCandidate) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            String url;
            if (isCandidate > 0) {
                url = url_2;
            } else {
                url = url_1;
            }
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, false,
                                isCandidate);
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
                                    avLoadingIndicatorView, updateDatabase,isCandidate);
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
                                coordinatorLayout, appFlexibleAdapter, false,
                                isCandidate);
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
                                    avLoadingIndicatorView, updateDatabase,isCandidate);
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,isCandidate);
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
                                int isCandidate) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                String key;
                if (isCandidate > 0) {
                    key = key_2;
                } else {
                    key = key_1;
                }

                General.saveResponse(response, key, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + key, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            vacancyMessagesObjectModel = mGson.fromJson(response, VacancyMessagesObjectModel.class);
            listOfVacancyMessagesModel = vacancyMessagesObjectModel.getListOfVacancyMessages();
            error = vacancyMessagesObjectModel.isError();

            errorMessage = vacancyMessagesObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (listOfVacancyMessagesModel != null) {
                Log.d(TAG, "JSON VacancyMessagesObjectModel Response " + String.valueOf(response));
                Log.d(TAG, "JSON VacancyMessagesModel Response " + String.valueOf(listOfVacancyMessagesModel));
                Log.d(TAG, "JSON VacancyMessagesModel Size " + String.valueOf(listOfVacancyMessagesModel.size()));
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
            if (listOfVacancyMessagesModel != null) {
                int listSize = listOfVacancyMessagesModel.size();
                Log.d(TAG, "listOfVacancyMessagesModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                vacancyMessagesExpandableHeaderItem = new VacancyMessagesExpandableHeaderItem("EH" + i);
                                int iterator = 0;
                                for (int j = 0; j < listSize; j++) {
                                    vacancyMessagesModel = listOfVacancyMessagesModel.get(j);
                                    if (vacancyMessagesModel.getHeaderType().equalsIgnoreCase("interview")) {
                                        vacancyMessagesSubItems = new VacancyMessagesSubItem(vacancyMessagesExpandableHeaderItem.getId() + "-SB" + j);
                                        vacancyMessagesSubItems.setRootLayout(View.VISIBLE);
                                        vacancyMessagesSubItems.setIsCandidate(isCandidate);
                                        vacancyMessagesSubItems.setVacancyMessageListId(vacancyMessagesModel.getVacancyMessageListId());
                                        vacancyMessagesSubItems.setSubjectTitle(vacancyMessagesModel.getSubjectTitle());
                                        vacancyMessagesSubItems.setRoom(vacancyMessagesModel.getRoom());
                                        vacancyMessagesSubItems.setLastMessage(vacancyMessagesModel.getLastMessage());
                                        vacancyMessagesSubItems.setUserName(vacancyMessagesModel.getUserName());
                                        vacancyMessagesSubItems.setMessageUnreadCount(vacancyMessagesModel.getMessageUnreadCount());
                                        vacancyMessagesSubItems.setUserPic(vacancyMessagesModel.getUserPic());
                                        vacancyMessagesSubItems.setUserOnline(vacancyMessagesModel.getUserOnline());
                                        vacancyMessagesSubItems.setUserLastSeen(vacancyMessagesModel.getUserLastSeen());
                                        vacancyMessagesSubItems.setMessageUserSubAccountType(vacancyMessagesModel.getMessageUserSubAccountType());
                                        vacancyMessagesSubItems.setMuteByUser(vacancyMessagesModel.getMuteByUser());
                                        vacancyMessagesSubItems.setHeaderType(vacancyMessagesModel.getHeaderType());

                                        vacancyMessagesSubItems.setVacancyType(vacancyMessagesModel.getVacancyType());
                                        vacancyMessagesSubItems.setIsClosed(vacancyMessagesModel.getIsClosed());
                                        vacancyMessagesSubItems.setDateCreated(vacancyMessagesModel.getDateCreated());
                                        vacancyMessagesSubItems.setHasSquareImage(vacancyMessagesModel.getHasSquareImage());
                                        vacancyMessagesSubItems.setSquareImageLink(vacancyMessagesModel.getSquareImageLink());
                                        vacancyMessagesSubItems.setCandidateUserId(vacancyMessagesModel.getCandidateUserId());
                                        vacancyMessagesSubItems.setCandidateJobProfileId(vacancyMessagesModel.getCandidateJobProfileId());
                                        vacancyMessagesSubItems.setCandidateHasResume(vacancyMessagesModel.getCandidateHasResume());
                                        vacancyMessagesSubItems.setCandidateResumeLink(vacancyMessagesModel.getCandidateResumeLink());
                                        vacancyMessagesSubItems.setVacancyTitle(vacancyMessagesModel.getVacancyTitle());
                                        vacancyMessagesSubItems.setVacancyDescription(vacancyMessagesModel.getVacancyDescription());
                                        vacancyMessagesSubItems.setSubjectExperience(vacancyMessagesModel.getSubjectExperience());
                                        vacancyMessagesSubItems.setCandidateBio(vacancyMessagesModel.getCandidateBio());
                                        vacancyMessagesSubItems.setVacancySchoolId(vacancyMessagesModel.getVacancySchoolId());
                                        vacancyMessagesSubItems.setVacancyId(vacancyMessagesModel.getVacancyId());

                                        vacancyMessagesSubItems.setHeader(vacancyMessagesExpandableHeaderItem);
                                        vacancyMessagesExpandableHeaderItem.addVacancyMessagesSubItem(vacancyMessagesSubItems);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    vacancyMessagesExpandableHeaderItem.setHeaderType("Interviews");
                                    mItems.add(vacancyMessagesExpandableHeaderItem);
                                }
                            }
                            break;

                            case 2: {
                                vacancyMessagesExpandableHeaderItem = new VacancyMessagesExpandableHeaderItem("EH" + i);
                                int iterator = 0;
                                for (int j = 0; j < listSize; j++) {
                                    vacancyMessagesModel = listOfVacancyMessagesModel.get(j);
                                    if (vacancyMessagesModel.getHeaderType().equalsIgnoreCase("shortlisted")) {
                                        vacancyMessagesSubItems = new VacancyMessagesSubItem(vacancyMessagesExpandableHeaderItem.getId() + "-SB" + j);
                                        vacancyMessagesSubItems.setRootLayout(View.VISIBLE);
                                        vacancyMessagesSubItems.setIsCandidate(isCandidate);
                                        vacancyMessagesSubItems.setVacancyMessageListId(vacancyMessagesModel.getVacancyMessageListId());
                                        vacancyMessagesSubItems.setSubjectTitle(vacancyMessagesModel.getSubjectTitle());
                                        vacancyMessagesSubItems.setRoom(vacancyMessagesModel.getRoom());
                                        vacancyMessagesSubItems.setLastMessage(vacancyMessagesModel.getLastMessage());
                                        vacancyMessagesSubItems.setUserName(vacancyMessagesModel.getUserName());
                                        vacancyMessagesSubItems.setMessageUnreadCount(vacancyMessagesModel.getMessageUnreadCount());
                                        vacancyMessagesSubItems.setUserPic(vacancyMessagesModel.getUserPic());
                                        vacancyMessagesSubItems.setUserOnline(vacancyMessagesModel.getUserOnline());
                                        vacancyMessagesSubItems.setUserLastSeen(vacancyMessagesModel.getUserLastSeen());
                                        vacancyMessagesSubItems.setMessageUserSubAccountType(vacancyMessagesModel.getMessageUserSubAccountType());
                                        vacancyMessagesSubItems.setMuteByUser(vacancyMessagesModel.getMuteByUser());
                                        vacancyMessagesSubItems.setHeaderType(vacancyMessagesModel.getHeaderType());

                                        vacancyMessagesSubItems.setVacancyType(vacancyMessagesModel.getVacancyType());
                                        vacancyMessagesSubItems.setIsClosed(vacancyMessagesModel.getIsClosed());
                                        vacancyMessagesSubItems.setDateCreated(vacancyMessagesModel.getDateCreated());
                                        vacancyMessagesSubItems.setHasSquareImage(vacancyMessagesModel.getHasSquareImage());
                                        vacancyMessagesSubItems.setSquareImageLink(vacancyMessagesModel.getSquareImageLink());
                                        vacancyMessagesSubItems.setCandidateUserId(vacancyMessagesModel.getCandidateUserId());
                                        vacancyMessagesSubItems.setCandidateJobProfileId(vacancyMessagesModel.getCandidateJobProfileId());
                                        vacancyMessagesSubItems.setCandidateHasResume(vacancyMessagesModel.getCandidateHasResume());
                                        vacancyMessagesSubItems.setCandidateResumeLink(vacancyMessagesModel.getCandidateResumeLink());
                                        vacancyMessagesSubItems.setVacancyTitle(vacancyMessagesModel.getVacancyTitle());
                                        vacancyMessagesSubItems.setVacancyDescription(vacancyMessagesModel.getVacancyDescription());
                                        vacancyMessagesSubItems.setSubjectExperience(vacancyMessagesModel.getSubjectExperience());
                                        vacancyMessagesSubItems.setCandidateBio(vacancyMessagesModel.getCandidateBio());
                                        vacancyMessagesSubItems.setVacancySchoolId(vacancyMessagesModel.getVacancySchoolId());
                                        vacancyMessagesSubItems.setVacancyId(vacancyMessagesModel.getVacancyId());

                                        vacancyMessagesSubItems.setHeader(vacancyMessagesExpandableHeaderItem);
                                        vacancyMessagesExpandableHeaderItem.addVacancyMessagesSubItem(vacancyMessagesSubItems);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    vacancyMessagesExpandableHeaderItem.setHeaderType("Shortlisted");
                                    mItems.add(vacancyMessagesExpandableHeaderItem);
                                }
                            }
                            break;

                            case 3: {
                                vacancyMessagesExpandableHeaderItem = new VacancyMessagesExpandableHeaderItem("EH" + i);
                                int iterator = 0;
                                for (int j = 0; j < listSize; j++) {
                                    vacancyMessagesModel = listOfVacancyMessagesModel.get(j);
                                    if (vacancyMessagesModel.getHeaderType().equalsIgnoreCase("replies")) {
                                        vacancyMessagesSubItems = new VacancyMessagesSubItem(vacancyMessagesExpandableHeaderItem.getId() + "-SB" + j);
                                        vacancyMessagesSubItems.setRootLayout(View.VISIBLE);
                                        vacancyMessagesSubItems.setIsCandidate(isCandidate);
                                        vacancyMessagesSubItems.setVacancyMessageListId(vacancyMessagesModel.getVacancyMessageListId());
                                        vacancyMessagesSubItems.setSubjectTitle(vacancyMessagesModel.getSubjectTitle());
                                        vacancyMessagesSubItems.setRoom(vacancyMessagesModel.getRoom());
                                        vacancyMessagesSubItems.setLastMessage(vacancyMessagesModel.getLastMessage());
                                        vacancyMessagesSubItems.setUserName(vacancyMessagesModel.getUserName());
                                        vacancyMessagesSubItems.setMessageUnreadCount(vacancyMessagesModel.getMessageUnreadCount());
                                        vacancyMessagesSubItems.setUserPic(vacancyMessagesModel.getUserPic());
                                        vacancyMessagesSubItems.setUserOnline(vacancyMessagesModel.getUserOnline());
                                        vacancyMessagesSubItems.setUserLastSeen(vacancyMessagesModel.getUserLastSeen());
                                        vacancyMessagesSubItems.setMessageUserSubAccountType(vacancyMessagesModel.getMessageUserSubAccountType());
                                        vacancyMessagesSubItems.setMuteByUser(vacancyMessagesModel.getMuteByUser());
                                        vacancyMessagesSubItems.setHeaderType(vacancyMessagesModel.getHeaderType());

                                        vacancyMessagesSubItems.setVacancyType(vacancyMessagesModel.getVacancyType());
                                        vacancyMessagesSubItems.setIsClosed(vacancyMessagesModel.getIsClosed());
                                        vacancyMessagesSubItems.setDateCreated(vacancyMessagesModel.getDateCreated());
                                        vacancyMessagesSubItems.setHasSquareImage(vacancyMessagesModel.getHasSquareImage());
                                        vacancyMessagesSubItems.setSquareImageLink(vacancyMessagesModel.getSquareImageLink());
                                        vacancyMessagesSubItems.setCandidateUserId(vacancyMessagesModel.getCandidateUserId());
                                        vacancyMessagesSubItems.setCandidateJobProfileId(vacancyMessagesModel.getCandidateJobProfileId());
                                        vacancyMessagesSubItems.setCandidateHasResume(vacancyMessagesModel.getCandidateHasResume());
                                        vacancyMessagesSubItems.setCandidateResumeLink(vacancyMessagesModel.getCandidateResumeLink());
                                        vacancyMessagesSubItems.setVacancyTitle(vacancyMessagesModel.getVacancyTitle());
                                        vacancyMessagesSubItems.setVacancyDescription(vacancyMessagesModel.getVacancyDescription());
                                        vacancyMessagesSubItems.setSubjectExperience(vacancyMessagesModel.getSubjectExperience());
                                        vacancyMessagesSubItems.setCandidateBio(vacancyMessagesModel.getCandidateBio());
                                        vacancyMessagesSubItems.setVacancySchoolId(vacancyMessagesModel.getVacancySchoolId());
                                        vacancyMessagesSubItems.setVacancyId(vacancyMessagesModel.getVacancyId());

                                        vacancyMessagesSubItems.setHeader(vacancyMessagesExpandableHeaderItem);
                                        vacancyMessagesExpandableHeaderItem.addVacancyMessagesSubItem(vacancyMessagesSubItems);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    vacancyMessagesExpandableHeaderItem.setHeaderType("Replies");
                                    mItems.add(vacancyMessagesExpandableHeaderItem);
                                }
                            }
                            break;

                            case 4: {
                                vacancyMessagesExpandableHeaderItem = new VacancyMessagesExpandableHeaderItem("EH" + i);
                                int iterator = 0;
                                for (int j = 0; j < listSize; j++) {
                                    vacancyMessagesModel = listOfVacancyMessagesModel.get(j);
                                    if (vacancyMessagesModel.getHeaderType().equalsIgnoreCase("closed")) {
                                        vacancyMessagesSubItems = new VacancyMessagesSubItem(vacancyMessagesExpandableHeaderItem.getId() + "-SB" + j);
                                        vacancyMessagesSubItems.setRootLayout(View.VISIBLE);
                                        vacancyMessagesSubItems.setIsCandidate(isCandidate);
                                        vacancyMessagesSubItems.setVacancyMessageListId(vacancyMessagesModel.getVacancyMessageListId());
                                        vacancyMessagesSubItems.setSubjectTitle(vacancyMessagesModel.getSubjectTitle());
                                        vacancyMessagesSubItems.setRoom(vacancyMessagesModel.getRoom());
                                        vacancyMessagesSubItems.setLastMessage(vacancyMessagesModel.getLastMessage());
                                        vacancyMessagesSubItems.setUserName(vacancyMessagesModel.getUserName());
                                        vacancyMessagesSubItems.setMessageUnreadCount(vacancyMessagesModel.getMessageUnreadCount());
                                        vacancyMessagesSubItems.setUserPic(vacancyMessagesModel.getUserPic());
                                        vacancyMessagesSubItems.setUserOnline(vacancyMessagesModel.getUserOnline());
                                        vacancyMessagesSubItems.setUserLastSeen(vacancyMessagesModel.getUserLastSeen());
                                        vacancyMessagesSubItems.setMessageUserSubAccountType(vacancyMessagesModel.getMessageUserSubAccountType());
                                        vacancyMessagesSubItems.setMuteByUser(vacancyMessagesModel.getMuteByUser());
                                        vacancyMessagesSubItems.setHeaderType(vacancyMessagesModel.getHeaderType());

                                        vacancyMessagesSubItems.setVacancyType(vacancyMessagesModel.getVacancyType());
                                        vacancyMessagesSubItems.setIsClosed(vacancyMessagesModel.getIsClosed());
                                        vacancyMessagesSubItems.setDateCreated(vacancyMessagesModel.getDateCreated());
                                        vacancyMessagesSubItems.setHasSquareImage(vacancyMessagesModel.getHasSquareImage());
                                        vacancyMessagesSubItems.setSquareImageLink(vacancyMessagesModel.getSquareImageLink());
                                        vacancyMessagesSubItems.setCandidateUserId(vacancyMessagesModel.getCandidateUserId());
                                        vacancyMessagesSubItems.setCandidateJobProfileId(vacancyMessagesModel.getCandidateJobProfileId());
                                        vacancyMessagesSubItems.setCandidateHasResume(vacancyMessagesModel.getCandidateHasResume());
                                        vacancyMessagesSubItems.setCandidateResumeLink(vacancyMessagesModel.getCandidateResumeLink());
                                        vacancyMessagesSubItems.setVacancyTitle(vacancyMessagesModel.getVacancyTitle());
                                        vacancyMessagesSubItems.setVacancyDescription(vacancyMessagesModel.getVacancyDescription());
                                        vacancyMessagesSubItems.setSubjectExperience(vacancyMessagesModel.getSubjectExperience());
                                        vacancyMessagesSubItems.setCandidateBio(vacancyMessagesModel.getCandidateBio());
                                        vacancyMessagesSubItems.setVacancySchoolId(vacancyMessagesModel.getVacancySchoolId());
                                        vacancyMessagesSubItems.setVacancyId(vacancyMessagesModel.getVacancyId());

                                        vacancyMessagesSubItems.setHeader(vacancyMessagesExpandableHeaderItem);
                                        vacancyMessagesExpandableHeaderItem.addVacancyMessagesSubItem(vacancyMessagesSubItems);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    vacancyMessagesExpandableHeaderItem.setHeaderType("Closed");
                                    mItems.add(vacancyMessagesExpandableHeaderItem);
                                }
                            }
                            break;
                        }
                    }

                    if(!mItems.isEmpty()){
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }else{
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No vacancy messages for now");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }

                    appFlexibleAdapter.updateDataSet(mItems, true);
                } else {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No vacancy messages for now");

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
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            avLoadingIndicatorView, updateDatabase,isCandidate);
                    Log.d(TAG, "errorMessage " + errorMessage);
                }
            }
        } else {
            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                    context, imageViewInstruct, textViewInstruct,
                    swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,isCandidate);
            Log.d(TAG, "Error " + errorMessage);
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
                                   int isCandidate) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String key;
        if (isCandidate > 0) {
            key = key_2;
        } else {
            key = key_1;
        }

        String response = sharedPreferences.getString(key, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    isCandidate);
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
