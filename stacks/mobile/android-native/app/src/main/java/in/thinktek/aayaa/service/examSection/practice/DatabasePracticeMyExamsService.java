package in.thinktek.aayaa.service.examSection.practice;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_LIST_OF_MY_CREATED_PRACTICE_EXAMS;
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
import in.thinktek.aayaa.model.lists.examSection.PracticeExamsModel;
import in.thinktek.aayaa.model.lists.examSection.PracticeExamsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.student.ExamsPracticeExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.student.ExamsPracticeSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabasePracticeMyExamsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabasePracticeMyExamsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonPracticeExamsStudent" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + EXAMS_LIST_OF_MY_CREATED_PRACTICE_EXAMS;
    private static String url = URL_API + EXAMS_LIST_OF_MY_CREATED_PRACTICE_EXAMS;
    private static PracticeExamsObjectModel practiceExamsObjectModel;
    private List<PracticeExamsModel> listOfPracticeExamsModel;
    private PracticeExamsModel practiceExamsModel;
    private ExamsPracticeExpandableHeaderItem practiceExamsStudentExpandableHeaderItem;
    private ExamsPracticeSubItem practiceExamsStudentSubItem;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;
    private int numberOfHeaders = 6;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;

    public DatabasePracticeMyExamsService() {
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
                        practiceExamsObjectModel = mGson.fromJson(response, PracticeExamsObjectModel.class);
                        error = practiceExamsObjectModel.isError();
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
                        practiceExamsObjectModel = mGson.fromJson(response, PracticeExamsObjectModel.class);
                        error = practiceExamsObjectModel.isError();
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
    public void createPracticeExamsStudentDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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
                            context, imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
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
                                    avLoadingIndicatorView, updateDatabase);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                    imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    avLoadingIndicatorView, updateDatabase);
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
            practiceExamsObjectModel = mGson.fromJson(response, PracticeExamsObjectModel.class);
            error = practiceExamsObjectModel.isError();
            errorMessage = practiceExamsObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    General.saveResponse(response, key, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + key, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (practiceExamsObjectModel != null) {
                Log.d(TAG, "JSON EventMainObjectModel Response " + String.valueOf(response));

                if (listOfPracticeExamsModel != null) {
                    listOfPracticeExamsModel.clear();
                }

                listOfPracticeExamsModel = practiceExamsObjectModel.getListOfPracticeExamsModel();
                Log.d(TAG, "JSON listOfPracticeExamsModel Response " + String.valueOf(listOfPracticeExamsModel));
                Log.d(TAG, "JSON listOfPracticeExamsModel Size " + String.valueOf(listOfPracticeExamsModel.size()));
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
            if (practiceExamsObjectModel != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1:
                            if (listOfPracticeExamsModel != null) {
                                int listSize = listOfPracticeExamsModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    practiceExamsStudentExpandableHeaderItem = new ExamsPracticeExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        practiceExamsModel = listOfPracticeExamsModel.get(j);
                                        if (practiceExamsModel.getIsLive() > 0 &&
                                                practiceExamsModel.getIsCreator() > 0) {
                                            practiceExamsStudentSubItem = new ExamsPracticeSubItem("SI" + j);
                                            practiceExamsStudentSubItem.setRootLayout(View.VISIBLE);
                                            practiceExamsStudentSubItem.setExamPracticeId(practiceExamsModel.getExamPracticeId());
                                            practiceExamsStudentSubItem.setSubjectTitle(practiceExamsModel.getSubjectTitle());
                                            practiceExamsStudentSubItem.setSubjectAbb(practiceExamsModel.getSubjectAbb());
                                            practiceExamsStudentSubItem.setSubjectHasImage(practiceExamsModel.getSubjectHasImage());
                                            practiceExamsStudentSubItem.setSubjectImageLink(practiceExamsModel.getSubjectImageLink());
                                            practiceExamsStudentSubItem.setExamStartDate(practiceExamsModel.getExamStartDate());
                                            practiceExamsStudentSubItem.setExamFrom(practiceExamsModel.getExamFrom());
                                            practiceExamsStudentSubItem.setExamTo(practiceExamsModel.getExamTo());
                                            practiceExamsStudentSubItem.setDaysLeftForExam(practiceExamsModel.getDaysLeftForExam());
                                            practiceExamsStudentSubItem.setMaxMarks(practiceExamsModel.getMaxMarks());
                                            practiceExamsStudentSubItem.setPassingMarks(practiceExamsModel.getPassingMarks());
                                            practiceExamsStudentSubItem.setNumberOfStudents(practiceExamsModel.getNumberOfStudents());
                                            practiceExamsStudentSubItem.setSchoolTitle(practiceExamsModel.getSchoolTitle());
                                            practiceExamsStudentSubItem.setQuestionPaperIsSet(practiceExamsModel.getQuestionPaperIsSet());
                                            practiceExamsStudentSubItem.setCreatedByUserName(practiceExamsModel.getCreatedByUserName());
                                            practiceExamsStudentSubItem.setNumberOfChapters(practiceExamsModel.getNumberOfChapters());
                                            practiceExamsStudentSubItem.setStudentHasAlreadySignedUpForPracticeExam(
                                                    practiceExamsModel.getStudentHasAlreadySignedUpForPracticeExam());
                                            practiceExamsStudentSubItem.setDuration(practiceExamsModel.getDuration());
                                            practiceExamsStudentSubItem.setIsExpired(practiceExamsModel.getIsExpired());
                                            practiceExamsStudentSubItem.setIsPrivate(practiceExamsModel.getIsPrivate());
                                            practiceExamsStudentSubItem.setIsLive(practiceExamsModel.getIsLive());
                                            practiceExamsStudentSubItem.setChaptersAdded(practiceExamsModel.getChaptersAdded());
                                            practiceExamsStudentSubItem.setDifferenceInMilliSeconds(practiceExamsModel.getDifferenceInMilliSeconds());
                                            practiceExamsStudentSubItem.setIsCreator(practiceExamsModel.getIsCreator());
                                            practiceExamsStudentSubItem.setShowExtras(1);
                                            practiceExamsStudentSubItem.setHeader(practiceExamsStudentExpandableHeaderItem);
                                            practiceExamsStudentExpandableHeaderItem.addPracticeExamsStudentSubItem(practiceExamsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        practiceExamsStudentExpandableHeaderItem.setHeaderTitle("My live exams");
                                        mItems.add(practiceExamsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 2:
                            if (listOfPracticeExamsModel != null) {
                                int listSize = listOfPracticeExamsModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    practiceExamsStudentExpandableHeaderItem = new ExamsPracticeExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        practiceExamsModel = listOfPracticeExamsModel.get(j);
                                        if (practiceExamsModel.getIsLive() > 0 &&
                                                practiceExamsModel.getIsCreator() == 0) {
                                            practiceExamsStudentSubItem = new ExamsPracticeSubItem("SI" + j);
                                            practiceExamsStudentSubItem.setRootLayout(View.VISIBLE);
                                            practiceExamsStudentSubItem.setExamPracticeId(practiceExamsModel.getExamPracticeId());
                                            practiceExamsStudentSubItem.setSubjectTitle(practiceExamsModel.getSubjectTitle());
                                            practiceExamsStudentSubItem.setSubjectAbb(practiceExamsModel.getSubjectAbb());
                                            practiceExamsStudentSubItem.setSubjectHasImage(practiceExamsModel.getSubjectHasImage());
                                            practiceExamsStudentSubItem.setSubjectImageLink(practiceExamsModel.getSubjectImageLink());
                                            practiceExamsStudentSubItem.setExamStartDate(practiceExamsModel.getExamStartDate());
                                            practiceExamsStudentSubItem.setExamFrom(practiceExamsModel.getExamFrom());
                                            practiceExamsStudentSubItem.setExamTo(practiceExamsModel.getExamTo());
                                            practiceExamsStudentSubItem.setDaysLeftForExam(practiceExamsModel.getDaysLeftForExam());
                                            practiceExamsStudentSubItem.setMaxMarks(practiceExamsModel.getMaxMarks());
                                            practiceExamsStudentSubItem.setPassingMarks(practiceExamsModel.getPassingMarks());
                                            practiceExamsStudentSubItem.setNumberOfStudents(practiceExamsModel.getNumberOfStudents());
                                            practiceExamsStudentSubItem.setSchoolTitle(practiceExamsModel.getSchoolTitle());
                                            practiceExamsStudentSubItem.setQuestionPaperIsSet(practiceExamsModel.getQuestionPaperIsSet());
                                            practiceExamsStudentSubItem.setCreatedByUserName(practiceExamsModel.getCreatedByUserName());
                                            practiceExamsStudentSubItem.setNumberOfChapters(practiceExamsModel.getNumberOfChapters());
                                            practiceExamsStudentSubItem.setStudentHasAlreadySignedUpForPracticeExam(
                                                    practiceExamsModel.getStudentHasAlreadySignedUpForPracticeExam());
                                            practiceExamsStudentSubItem.setDuration(practiceExamsModel.getDuration());
                                            practiceExamsStudentSubItem.setIsExpired(practiceExamsModel.getIsExpired());
                                            practiceExamsStudentSubItem.setIsPrivate(practiceExamsModel.getIsPrivate());
                                            practiceExamsStudentSubItem.setIsLive(practiceExamsModel.getIsLive());
                                            practiceExamsStudentSubItem.setChaptersAdded(practiceExamsModel.getChaptersAdded());
                                            practiceExamsStudentSubItem.setDifferenceInMilliSeconds(practiceExamsModel.getDifferenceInMilliSeconds());
                                            practiceExamsStudentSubItem.setIsCreator(practiceExamsModel.getIsCreator());
                                            practiceExamsStudentSubItem.setShowExtras(1);
                                            practiceExamsStudentSubItem.setHeader(practiceExamsStudentExpandableHeaderItem);
                                            practiceExamsStudentExpandableHeaderItem.addPracticeExamsStudentSubItem(practiceExamsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        practiceExamsStudentExpandableHeaderItem.setHeaderTitle("Attending live exams");
                                        mItems.add(practiceExamsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 3:
                            if (listOfPracticeExamsModel != null) {
                                int listSize = listOfPracticeExamsModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    practiceExamsStudentExpandableHeaderItem = new ExamsPracticeExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        practiceExamsModel = listOfPracticeExamsModel.get(j);
                                        if (practiceExamsModel.getIsLive() == 0 &&
                                                practiceExamsModel.getIsExpired() == 0 &&
                                                practiceExamsModel.getIsCreator() > 0) {
                                            practiceExamsStudentSubItem = new ExamsPracticeSubItem("SI" + j);
                                            practiceExamsStudentSubItem.setRootLayout(View.VISIBLE);
                                            practiceExamsStudentSubItem.setExamPracticeId(practiceExamsModel.getExamPracticeId());
                                            practiceExamsStudentSubItem.setSubjectTitle(practiceExamsModel.getSubjectTitle());
                                            practiceExamsStudentSubItem.setSubjectAbb(practiceExamsModel.getSubjectAbb());
                                            practiceExamsStudentSubItem.setSubjectHasImage(practiceExamsModel.getSubjectHasImage());
                                            practiceExamsStudentSubItem.setSubjectImageLink(practiceExamsModel.getSubjectImageLink());
                                            practiceExamsStudentSubItem.setExamStartDate(practiceExamsModel.getExamStartDate());
                                            practiceExamsStudentSubItem.setExamFrom(practiceExamsModel.getExamFrom());
                                            practiceExamsStudentSubItem.setExamTo(practiceExamsModel.getExamTo());
                                            practiceExamsStudentSubItem.setDaysLeftForExam(practiceExamsModel.getDaysLeftForExam());
                                            practiceExamsStudentSubItem.setMaxMarks(practiceExamsModel.getMaxMarks());
                                            practiceExamsStudentSubItem.setPassingMarks(practiceExamsModel.getPassingMarks());
                                            practiceExamsStudentSubItem.setNumberOfStudents(practiceExamsModel.getNumberOfStudents());
                                            practiceExamsStudentSubItem.setSchoolTitle(practiceExamsModel.getSchoolTitle());
                                            practiceExamsStudentSubItem.setQuestionPaperIsSet(practiceExamsModel.getQuestionPaperIsSet());
                                            practiceExamsStudentSubItem.setCreatedByUserName(practiceExamsModel.getCreatedByUserName());
                                            practiceExamsStudentSubItem.setNumberOfChapters(practiceExamsModel.getNumberOfChapters());
                                            practiceExamsStudentSubItem.setStudentHasAlreadySignedUpForPracticeExam(
                                                    practiceExamsModel.getStudentHasAlreadySignedUpForPracticeExam());
                                            practiceExamsStudentSubItem.setDuration(practiceExamsModel.getDuration());
                                            practiceExamsStudentSubItem.setIsExpired(practiceExamsModel.getIsExpired());
                                            practiceExamsStudentSubItem.setIsPrivate(practiceExamsModel.getIsPrivate());
                                            practiceExamsStudentSubItem.setIsLive(practiceExamsModel.getIsLive());
                                            practiceExamsStudentSubItem.setChaptersAdded(practiceExamsModel.getChaptersAdded());
                                            practiceExamsStudentSubItem.setDifferenceInMilliSeconds(practiceExamsModel.getDifferenceInMilliSeconds());
                                            practiceExamsStudentSubItem.setIsCreator(practiceExamsModel.getIsCreator());
                                            practiceExamsStudentSubItem.setShowExtras(1);
                                            practiceExamsStudentSubItem.setHeader(practiceExamsStudentExpandableHeaderItem);
                                            practiceExamsStudentExpandableHeaderItem.addPracticeExamsStudentSubItem(practiceExamsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        practiceExamsStudentExpandableHeaderItem.setHeaderTitle("My upcoming exams");
                                        mItems.add(practiceExamsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 4:
                            if (listOfPracticeExamsModel != null) {
                                int listSize = listOfPracticeExamsModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    practiceExamsStudentExpandableHeaderItem = new ExamsPracticeExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        practiceExamsModel = listOfPracticeExamsModel.get(j);
                                        if (practiceExamsModel.getIsLive() == 0 &&
                                                practiceExamsModel.getIsExpired() == 0 &&
                                                practiceExamsModel.getIsCreator() == 0) {
                                            practiceExamsStudentSubItem = new ExamsPracticeSubItem("SI" + j);
                                            practiceExamsStudentSubItem.setRootLayout(View.VISIBLE);
                                            practiceExamsStudentSubItem.setExamPracticeId(practiceExamsModel.getExamPracticeId());
                                            practiceExamsStudentSubItem.setSubjectTitle(practiceExamsModel.getSubjectTitle());
                                            practiceExamsStudentSubItem.setSubjectAbb(practiceExamsModel.getSubjectAbb());
                                            practiceExamsStudentSubItem.setSubjectHasImage(practiceExamsModel.getSubjectHasImage());
                                            practiceExamsStudentSubItem.setSubjectImageLink(practiceExamsModel.getSubjectImageLink());
                                            practiceExamsStudentSubItem.setExamStartDate(practiceExamsModel.getExamStartDate());
                                            practiceExamsStudentSubItem.setExamFrom(practiceExamsModel.getExamFrom());
                                            practiceExamsStudentSubItem.setExamTo(practiceExamsModel.getExamTo());
                                            practiceExamsStudentSubItem.setDaysLeftForExam(practiceExamsModel.getDaysLeftForExam());
                                            practiceExamsStudentSubItem.setMaxMarks(practiceExamsModel.getMaxMarks());
                                            practiceExamsStudentSubItem.setPassingMarks(practiceExamsModel.getPassingMarks());
                                            practiceExamsStudentSubItem.setNumberOfStudents(practiceExamsModel.getNumberOfStudents());
                                            practiceExamsStudentSubItem.setSchoolTitle(practiceExamsModel.getSchoolTitle());
                                            practiceExamsStudentSubItem.setQuestionPaperIsSet(practiceExamsModel.getQuestionPaperIsSet());
                                            practiceExamsStudentSubItem.setCreatedByUserName(practiceExamsModel.getCreatedByUserName());
                                            practiceExamsStudentSubItem.setNumberOfChapters(practiceExamsModel.getNumberOfChapters());
                                            practiceExamsStudentSubItem.setStudentHasAlreadySignedUpForPracticeExam(
                                                    practiceExamsModel.getStudentHasAlreadySignedUpForPracticeExam());
                                            practiceExamsStudentSubItem.setDuration(practiceExamsModel.getDuration());
                                            practiceExamsStudentSubItem.setIsExpired(practiceExamsModel.getIsExpired());
                                            practiceExamsStudentSubItem.setIsPrivate(practiceExamsModel.getIsPrivate());
                                            practiceExamsStudentSubItem.setIsLive(practiceExamsModel.getIsLive());
                                            practiceExamsStudentSubItem.setChaptersAdded(practiceExamsModel.getChaptersAdded());
                                            practiceExamsStudentSubItem.setDifferenceInMilliSeconds(practiceExamsModel.getDifferenceInMilliSeconds());
                                            practiceExamsStudentSubItem.setIsCreator(practiceExamsModel.getIsCreator());
                                            practiceExamsStudentSubItem.setShowExtras(1);
                                            practiceExamsStudentSubItem.setHeader(practiceExamsStudentExpandableHeaderItem);
                                            practiceExamsStudentExpandableHeaderItem.addPracticeExamsStudentSubItem(practiceExamsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        practiceExamsStudentExpandableHeaderItem.setHeaderTitle("Attending upcoming exams");
                                        mItems.add(practiceExamsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 5:
                            if (listOfPracticeExamsModel != null) {
                                int listSize = listOfPracticeExamsModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    practiceExamsStudentExpandableHeaderItem = new ExamsPracticeExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        practiceExamsModel = listOfPracticeExamsModel.get(j);
                                        if (practiceExamsModel.getIsLive() == 0 &&
                                                practiceExamsModel.getIsExpired() > 0 &&
                                                practiceExamsModel.getIsCreator() > 0) {
                                            practiceExamsStudentSubItem = new ExamsPracticeSubItem("SI" + j);
                                            practiceExamsStudentSubItem.setRootLayout(View.VISIBLE);
                                            practiceExamsStudentSubItem.setExamPracticeId(practiceExamsModel.getExamPracticeId());
                                            practiceExamsStudentSubItem.setSubjectTitle(practiceExamsModel.getSubjectTitle());
                                            practiceExamsStudentSubItem.setSubjectAbb(practiceExamsModel.getSubjectAbb());
                                            practiceExamsStudentSubItem.setSubjectHasImage(practiceExamsModel.getSubjectHasImage());
                                            practiceExamsStudentSubItem.setSubjectImageLink(practiceExamsModel.getSubjectImageLink());
                                            practiceExamsStudentSubItem.setExamStartDate(practiceExamsModel.getExamStartDate());
                                            practiceExamsStudentSubItem.setExamFrom(practiceExamsModel.getExamFrom());
                                            practiceExamsStudentSubItem.setExamTo(practiceExamsModel.getExamTo());
                                            practiceExamsStudentSubItem.setDaysLeftForExam(practiceExamsModel.getDaysLeftForExam());
                                            practiceExamsStudentSubItem.setMaxMarks(practiceExamsModel.getMaxMarks());
                                            practiceExamsStudentSubItem.setPassingMarks(practiceExamsModel.getPassingMarks());
                                            practiceExamsStudentSubItem.setNumberOfStudents(practiceExamsModel.getNumberOfStudents());
                                            practiceExamsStudentSubItem.setSchoolTitle(practiceExamsModel.getSchoolTitle());
                                            practiceExamsStudentSubItem.setQuestionPaperIsSet(practiceExamsModel.getQuestionPaperIsSet());
                                            practiceExamsStudentSubItem.setCreatedByUserName(practiceExamsModel.getCreatedByUserName());
                                            practiceExamsStudentSubItem.setNumberOfChapters(practiceExamsModel.getNumberOfChapters());
                                            practiceExamsStudentSubItem.setStudentHasAlreadySignedUpForPracticeExam(
                                                    practiceExamsModel.getStudentHasAlreadySignedUpForPracticeExam());
                                            practiceExamsStudentSubItem.setDuration(practiceExamsModel.getDuration());
                                            practiceExamsStudentSubItem.setIsExpired(practiceExamsModel.getIsExpired());
                                            practiceExamsStudentSubItem.setIsPrivate(practiceExamsModel.getIsPrivate());
                                            practiceExamsStudentSubItem.setIsLive(practiceExamsModel.getIsLive());
                                            practiceExamsStudentSubItem.setChaptersAdded(practiceExamsModel.getChaptersAdded());
                                            practiceExamsStudentSubItem.setDifferenceInMilliSeconds(practiceExamsModel.getDifferenceInMilliSeconds());
                                            practiceExamsStudentSubItem.setIsCreator(practiceExamsModel.getIsCreator());
                                            practiceExamsStudentSubItem.setShowExtras(1);
                                            practiceExamsStudentSubItem.setHeader(practiceExamsStudentExpandableHeaderItem);
                                            practiceExamsStudentExpandableHeaderItem.addPracticeExamsStudentSubItem(practiceExamsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        practiceExamsStudentExpandableHeaderItem.setHeaderTitle("My expired exams");
                                        mItems.add(practiceExamsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;

                        case 6:
                            if (listOfPracticeExamsModel != null) {
                                int listSize = listOfPracticeExamsModel.size();
                                if (listSize > 0) {
                                    int iterator = 0;
                                    practiceExamsStudentExpandableHeaderItem = new ExamsPracticeExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        practiceExamsModel = listOfPracticeExamsModel.get(j);
                                        if (practiceExamsModel.getIsLive() == 0 &&
                                                practiceExamsModel.getIsExpired() > 0 &&
                                                practiceExamsModel.getIsCreator() == 0) {
                                            practiceExamsStudentSubItem = new ExamsPracticeSubItem("SI" + j);
                                            practiceExamsStudentSubItem.setRootLayout(View.VISIBLE);
                                            practiceExamsStudentSubItem.setExamPracticeId(practiceExamsModel.getExamPracticeId());
                                            practiceExamsStudentSubItem.setSubjectTitle(practiceExamsModel.getSubjectTitle());
                                            practiceExamsStudentSubItem.setSubjectAbb(practiceExamsModel.getSubjectAbb());
                                            practiceExamsStudentSubItem.setSubjectHasImage(practiceExamsModel.getSubjectHasImage());
                                            practiceExamsStudentSubItem.setSubjectImageLink(practiceExamsModel.getSubjectImageLink());
                                            practiceExamsStudentSubItem.setExamStartDate(practiceExamsModel.getExamStartDate());
                                            practiceExamsStudentSubItem.setExamFrom(practiceExamsModel.getExamFrom());
                                            practiceExamsStudentSubItem.setExamTo(practiceExamsModel.getExamTo());
                                            practiceExamsStudentSubItem.setDaysLeftForExam(practiceExamsModel.getDaysLeftForExam());
                                            practiceExamsStudentSubItem.setMaxMarks(practiceExamsModel.getMaxMarks());
                                            practiceExamsStudentSubItem.setPassingMarks(practiceExamsModel.getPassingMarks());
                                            practiceExamsStudentSubItem.setNumberOfStudents(practiceExamsModel.getNumberOfStudents());
                                            practiceExamsStudentSubItem.setSchoolTitle(practiceExamsModel.getSchoolTitle());
                                            practiceExamsStudentSubItem.setQuestionPaperIsSet(practiceExamsModel.getQuestionPaperIsSet());
                                            practiceExamsStudentSubItem.setCreatedByUserName(practiceExamsModel.getCreatedByUserName());
                                            practiceExamsStudentSubItem.setNumberOfChapters(practiceExamsModel.getNumberOfChapters());
                                            practiceExamsStudentSubItem.setStudentHasAlreadySignedUpForPracticeExam(
                                                    practiceExamsModel.getStudentHasAlreadySignedUpForPracticeExam());
                                            practiceExamsStudentSubItem.setDuration(practiceExamsModel.getDuration());
                                            practiceExamsStudentSubItem.setIsExpired(practiceExamsModel.getIsExpired());
                                            practiceExamsStudentSubItem.setIsPrivate(practiceExamsModel.getIsPrivate());
                                            practiceExamsStudentSubItem.setIsLive(practiceExamsModel.getIsLive());
                                            practiceExamsStudentSubItem.setChaptersAdded(practiceExamsModel.getChaptersAdded());
                                            practiceExamsStudentSubItem.setDifferenceInMilliSeconds(practiceExamsModel.getDifferenceInMilliSeconds());
                                            practiceExamsStudentSubItem.setIsCreator(practiceExamsModel.getIsCreator());
                                            practiceExamsStudentSubItem.setShowExtras(1);
                                            practiceExamsStudentSubItem.setHeader(practiceExamsStudentExpandableHeaderItem);
                                            practiceExamsStudentExpandableHeaderItem.addPracticeExamsStudentSubItem(practiceExamsStudentSubItem);
                                            iterator++;
                                        }
                                    }

                                    if (iterator > 0) {
                                        practiceExamsStudentExpandableHeaderItem.setHeaderTitle("Attended expired exams");
                                        mItems.add(practiceExamsStudentExpandableHeaderItem);
                                    }
                                }
                            }
                            break;
                    }
                }

                if (mItems.isEmpty()) {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No practice exams found.");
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
                                avLoadingIndicatorView, updateDatabase);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
                Log.d(TAG, "Error " + errorMessage);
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
