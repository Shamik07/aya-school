package in.thinktek.aayaa.service.examSection;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_LIST_OF_MY_EXAMS;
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
import in.thinktek.aayaa.model.lists.examSection.student.ExamMainStudentModel;
import in.thinktek.aayaa.model.lists.examSection.student.ExamStudentModel;
import in.thinktek.aayaa.model.lists.examSection.student.ExamsStudentMainObjectModel;
import in.thinktek.aayaa.model.lists.examSection.student.ExamsStudentObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.ExamMainExamsStudentExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.ExamMainExamsStudentSubItem;
import in.thinktek.aayaa.viewholder.examSection.student.ExamExamsStudentExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.student.ExamExamsStudentSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseExamsStudentService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseExamsStudentService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonExamsStudent" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" +
            EXAMS_LIST_OF_MY_EXAMS;
    private static String url = URL_API + EXAMS_LIST_OF_MY_EXAMS;

    private static ExamsStudentMainObjectModel examsStudentMainObjectModel;
    private static ExamsStudentObjectModel examsStudentObjectModel;
    private List<ExamStudentModel> listOfExamStudentModel;
    private List<ExamMainStudentModel> listOfExamMainStudentModel;

    private ExamStudentModel examStudentModel;
    private ExamMainStudentModel examMainStudentModel;

    private ExamMainExamsStudentExpandableHeaderItem examMainUpcomingExamsStudentExpandableHeaderItem;
    private ExamExamsStudentExpandableHeaderItem examExamsUpcomingStudentExpandableHeaderItem;

    private ExamMainExamsStudentExpandableHeaderItem examMainPastExamsStudentExpandableHeaderItem;
    private ExamExamsStudentExpandableHeaderItem examExamsPastStudentExpandableHeaderItem;

    private ExamMainExamsStudentExpandableHeaderItem examMainLiveExamsStudentExpandableHeaderItem;
    private ExamExamsStudentExpandableHeaderItem examExamsLiveStudentExpandableHeaderItem;

    private ExamMainExamsStudentSubItem examMainExamsStudentSubItem;
    private ExamExamsStudentSubItem examExamsStudentSubItem;

    private static Boolean error = true;
    private String errorMessage;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;

    public DatabaseExamsStudentService() {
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
                        examsStudentMainObjectModel = mGson.fromJson(response, ExamsStudentMainObjectModel.class);
                        error = examsStudentMainObjectModel.isError();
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
                        examsStudentMainObjectModel = mGson.fromJson(response, ExamsStudentMainObjectModel.class);
                        error = examsStudentMainObjectModel.isError();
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
    public void createExamsStudentDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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
            examsStudentMainObjectModel = mGson.fromJson(response, ExamsStudentMainObjectModel.class);
            error = examsStudentMainObjectModel.isError();
            errorMessage = examsStudentMainObjectModel.getErrorMessage();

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

            if (examsStudentMainObjectModel != null) {
                Log.d(TAG, "JSON EventMainObjectModel Response " + String.valueOf(response));

                examsStudentObjectModel = examsStudentMainObjectModel.getExamsStudentObjectModel();
                if (examsStudentObjectModel != null) {
                    if (listOfExamMainStudentModel != null) {
                        listOfExamMainStudentModel.clear();
                    }

                    listOfExamMainStudentModel = examsStudentObjectModel.getListOfExamMainStudentModel();
                    Log.d(TAG, "JSON listOfExamMainStudentModel Response " + String.valueOf(listOfExamMainStudentModel));
                    Log.d(TAG, "JSON listOfExamMainStudentModel Size " + String.valueOf(listOfExamMainStudentModel.size()));


                    if (listOfExamStudentModel != null) {
                        listOfExamStudentModel.clear();
                    }

                    listOfExamStudentModel = examsStudentObjectModel.getListOfExamStudentModel();
                    Log.d(TAG, "JSON listOfExamStudentModel Response " + String.valueOf(listOfExamStudentModel));
                    Log.d(TAG, "JSON listOfExamStudentModel Size " + String.valueOf(listOfExamStudentModel.size()));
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
            if (examsStudentMainObjectModel != null) {
                examMainLiveExamsStudentExpandableHeaderItem = new ExamMainExamsStudentExpandableHeaderItem("EH" + 1);
                examMainUpcomingExamsStudentExpandableHeaderItem = new ExamMainExamsStudentExpandableHeaderItem("EH" + 2);
                examMainPastExamsStudentExpandableHeaderItem = new ExamMainExamsStudentExpandableHeaderItem("EH" + 3);

                examExamsLiveStudentExpandableHeaderItem = new ExamExamsStudentExpandableHeaderItem("EH" + 4);
                examExamsUpcomingStudentExpandableHeaderItem = new ExamExamsStudentExpandableHeaderItem("EH" + 5);
                examExamsPastStudentExpandableHeaderItem = new ExamExamsStudentExpandableHeaderItem("EH" + 6);

                int iteratorUpcoming = 0;
                int iteratorPast = 0;
                int iteratorLive = 0;

                int iteratorMainUpcoming = 0;
                int iteratorMainPast = 0;
                int iteratorMainLive = 0;

                if (listOfExamMainStudentModel != null) {
                    int listSize = listOfExamMainStudentModel.size();
                    if (listSize > 0) {
                        for (int j = 0; j < listSize; j++) {
                            examMainStudentModel = listOfExamMainStudentModel.get(j);
                            if(examMainStudentModel.getExamState() == 1){
                                /*Live*/
                                examMainExamsStudentSubItem = new ExamMainExamsStudentSubItem("SI" + j);
                                examMainExamsStudentSubItem.setExamMainExamsStudentRootLayout(View.VISIBLE);
                                examMainExamsStudentSubItem.setExamMainId(examMainStudentModel.getExamMainId());
                                examMainExamsStudentSubItem.setExamState(examMainStudentModel.getExamState());
                                examMainExamsStudentSubItem.setExamTitle(examMainStudentModel.getExamTitle());
                                examMainExamsStudentSubItem.setExamFrom(examMainStudentModel.getExamFrom());
                                examMainExamsStudentSubItem.setExamTo(examMainStudentModel.getExamTo());
                                examMainExamsStudentSubItem.setNumberOfPapers(examMainStudentModel.getNumberOfPapers());
                                examMainExamsStudentSubItem.setNumberOfPapersLeft(examMainStudentModel.getNumberOfPapersLeft());
                                examMainExamsStudentSubItem.setNextPaperDate(examMainStudentModel.getNextPaperDate());
                                examMainExamsStudentSubItem.setNextPaperTitle(examMainStudentModel.getNextPaperTitle());
                                examMainExamsStudentSubItem.setExamDescription(examMainStudentModel.getExamDescription());
                                examMainExamsStudentSubItem.setNumberOfDaysLeft(examMainStudentModel.getNumberOfDaysLeft());
                                examMainExamsStudentSubItem.setExamStartTimeMilliseconds(examMainStudentModel.getExamStartTimeMilliseconds());
                                examMainExamsStudentSubItem.setTimeStamp(examMainStudentModel.getTimeStamp());
                                examMainExamsStudentSubItem.setHeader(examMainLiveExamsStudentExpandableHeaderItem);
                                examMainLiveExamsStudentExpandableHeaderItem.addExamMainExamsStudentSubItem(examMainExamsStudentSubItem);
                                iteratorMainLive++;
                            }else if(examMainStudentModel.getExamState() == 0){
                                /*Upcoming*/
                                examMainExamsStudentSubItem = new ExamMainExamsStudentSubItem("SJ" + j);
                                examMainExamsStudentSubItem.setExamMainExamsStudentRootLayout(View.VISIBLE);
                                examMainExamsStudentSubItem.setExamMainId(examMainStudentModel.getExamMainId());
                                examMainExamsStudentSubItem.setExamState(examMainStudentModel.getExamState());
                                examMainExamsStudentSubItem.setExamTitle(examMainStudentModel.getExamTitle());
                                examMainExamsStudentSubItem.setExamFrom(examMainStudentModel.getExamFrom());
                                examMainExamsStudentSubItem.setExamTo(examMainStudentModel.getExamTo());
                                examMainExamsStudentSubItem.setNumberOfPapers(examMainStudentModel.getNumberOfPapers());
                                examMainExamsStudentSubItem.setNumberOfPapersLeft(examMainStudentModel.getNumberOfPapersLeft());
                                examMainExamsStudentSubItem.setNextPaperDate(examMainStudentModel.getNextPaperDate());
                                examMainExamsStudentSubItem.setNextPaperTitle(examMainStudentModel.getNextPaperTitle());
                                examMainExamsStudentSubItem.setExamDescription(examMainStudentModel.getExamDescription());
                                examMainExamsStudentSubItem.setNumberOfDaysLeft(examMainStudentModel.getNumberOfDaysLeft());
                                examMainExamsStudentSubItem.setExamStartTimeMilliseconds(examMainStudentModel.getExamStartTimeMilliseconds());
                                examMainExamsStudentSubItem.setTimeStamp(examMainStudentModel.getTimeStamp());
                                examMainExamsStudentSubItem.setHeader(examMainUpcomingExamsStudentExpandableHeaderItem);
                                examMainUpcomingExamsStudentExpandableHeaderItem.addExamMainExamsStudentSubItem(examMainExamsStudentSubItem);
                                iteratorMainUpcoming++;
                            }else{
                                /*Past*/
                                examMainExamsStudentSubItem = new ExamMainExamsStudentSubItem("SK" + j);
                                examMainExamsStudentSubItem.setExamMainExamsStudentRootLayout(View.VISIBLE);
                                examMainExamsStudentSubItem.setExamMainId(examMainStudentModel.getExamMainId());
                                examMainExamsStudentSubItem.setExamState(examMainStudentModel.getExamState());
                                examMainExamsStudentSubItem.setExamTitle(examMainStudentModel.getExamTitle());
                                examMainExamsStudentSubItem.setExamFrom(examMainStudentModel.getExamFrom());
                                examMainExamsStudentSubItem.setExamTo(examMainStudentModel.getExamTo());
                                examMainExamsStudentSubItem.setNumberOfPapers(examMainStudentModel.getNumberOfPapers());
                                examMainExamsStudentSubItem.setNumberOfPapersLeft(examMainStudentModel.getNumberOfPapersLeft());
                                examMainExamsStudentSubItem.setNextPaperDate(examMainStudentModel.getNextPaperDate());
                                examMainExamsStudentSubItem.setNextPaperTitle(examMainStudentModel.getNextPaperTitle());
                                examMainExamsStudentSubItem.setExamDescription(examMainStudentModel.getExamDescription());
                                examMainExamsStudentSubItem.setNumberOfDaysLeft(examMainStudentModel.getNumberOfDaysLeft());
                                examMainExamsStudentSubItem.setExamStartTimeMilliseconds(examMainStudentModel.getExamStartTimeMilliseconds());
                                examMainExamsStudentSubItem.setTimeStamp(examMainStudentModel.getTimeStamp());
                                examMainExamsStudentSubItem.setHeader(examMainPastExamsStudentExpandableHeaderItem);
                                examMainPastExamsStudentExpandableHeaderItem.addExamMainExamsStudentSubItem(examMainExamsStudentSubItem);
                                iteratorMainPast++;
                            }

                        }
                    }
                }

                if (listOfExamStudentModel != null) {
                    int listSize = listOfExamStudentModel.size();
                    if (listSize > 0) {
                        for (int j = 0; j < listSize; j++) {
                            examStudentModel = listOfExamStudentModel.get(j);
                            if(examStudentModel.getExamState() == 1){
                                /*Live*/
                                examExamsStudentSubItem = new ExamExamsStudentSubItem("SL" + j);
                                examExamsStudentSubItem.setExamExamsStudentRootLayout(View.VISIBLE);
                                examExamsStudentSubItem.setExamId(examStudentModel.getExamId());
                                examExamsStudentSubItem.setExamState(examStudentModel.getExamState());
                                examExamsStudentSubItem.setExamTitle(examStudentModel.getExamTitle());
                                examExamsStudentSubItem.setExamFrom(examStudentModel.getExamFrom());
                                examExamsStudentSubItem.setExamTo(examStudentModel.getExamTo());
                                examExamsStudentSubItem.setNumberOfStudents(examStudentModel.getNumberOfStudents());
                                examExamsStudentSubItem.setIsPartOfMainExam(examStudentModel.getIsPartOfMainExam());
                                examExamsStudentSubItem.setMainExamName(examStudentModel.getMainExamName());
                                examExamsStudentSubItem.setSubjectHasImage(examStudentModel.getSubjectHasImage());
                                examExamsStudentSubItem.setSubjectName(examStudentModel.getSubjectName());
                                examExamsStudentSubItem.setSubjectImageLink(examStudentModel.getSubjectImageLink());
                                examExamsStudentSubItem.setSubjectAbb(examStudentModel.getSubjectAbb());
                                examExamsStudentSubItem.setExamPassingMarks(examStudentModel.getExamPassingMarks());
                                examExamsStudentSubItem.setExamMaximumMarks(examStudentModel.getExamMaximumMarks());
                                examExamsStudentSubItem.setExamStartDate(examStudentModel.getExamStartDate());
                                examExamsStudentSubItem.setPaperSet(examStudentModel.getPaperSet());
                                examExamsStudentSubItem.setCreatedBy(examStudentModel.getCreatedBy());
                                examExamsStudentSubItem.setExamDuration(examStudentModel.getExamDuration());
                                examExamsStudentSubItem.setExamDescription(examStudentModel.getExamDescription());
                                examExamsStudentSubItem.setNumberOfDaysLeft(examStudentModel.getNumberOfDaysLeft());
                                examExamsStudentSubItem.setExamStartTimeMilliseconds(examStudentModel.getExamStartTimeMilliseconds());
                                examExamsStudentSubItem.setExamTimeTag(examStudentModel.getExamTimeTag());
                                examExamsStudentSubItem.setHeader(examExamsLiveStudentExpandableHeaderItem);
                                examExamsLiveStudentExpandableHeaderItem.addExamExamsStudentSubItem(examExamsStudentSubItem);
                                iteratorLive++;
                            }else if(examStudentModel.getExamState() == 0){
                                /*Upcoming*/
                                examExamsStudentSubItem = new ExamExamsStudentSubItem("SM" + j);
                                examExamsStudentSubItem.setExamExamsStudentRootLayout(View.VISIBLE);
                                examExamsStudentSubItem.setExamId(examStudentModel.getExamId());
                                examExamsStudentSubItem.setExamState(examStudentModel.getExamState());
                                examExamsStudentSubItem.setExamTitle(examStudentModel.getExamTitle());
                                examExamsStudentSubItem.setExamFrom(examStudentModel.getExamFrom());
                                examExamsStudentSubItem.setExamTo(examStudentModel.getExamTo());
                                examExamsStudentSubItem.setNumberOfStudents(examStudentModel.getNumberOfStudents());
                                examExamsStudentSubItem.setIsPartOfMainExam(examStudentModel.getIsPartOfMainExam());
                                examExamsStudentSubItem.setMainExamName(examStudentModel.getMainExamName());
                                examExamsStudentSubItem.setSubjectHasImage(examStudentModel.getSubjectHasImage());
                                examExamsStudentSubItem.setSubjectName(examStudentModel.getSubjectName());
                                examExamsStudentSubItem.setSubjectImageLink(examStudentModel.getSubjectImageLink());
                                examExamsStudentSubItem.setSubjectAbb(examStudentModel.getSubjectAbb());
                                examExamsStudentSubItem.setExamPassingMarks(examStudentModel.getExamPassingMarks());
                                examExamsStudentSubItem.setExamMaximumMarks(examStudentModel.getExamMaximumMarks());
                                examExamsStudentSubItem.setExamStartDate(examStudentModel.getExamStartDate());
                                examExamsStudentSubItem.setPaperSet(examStudentModel.getPaperSet());
                                examExamsStudentSubItem.setCreatedBy(examStudentModel.getCreatedBy());
                                examExamsStudentSubItem.setExamDuration(examStudentModel.getExamDuration());
                                examExamsStudentSubItem.setExamDescription(examStudentModel.getExamDescription());
                                examExamsStudentSubItem.setNumberOfDaysLeft(examStudentModel.getNumberOfDaysLeft());
                                examExamsStudentSubItem.setExamStartTimeMilliseconds(examStudentModel.getExamStartTimeMilliseconds());
                                examExamsStudentSubItem.setExamTimeTag(examStudentModel.getExamTimeTag());
                                examExamsStudentSubItem.setHeader(examExamsUpcomingStudentExpandableHeaderItem);
                                examExamsUpcomingStudentExpandableHeaderItem.addExamExamsStudentSubItem(examExamsStudentSubItem);
                                iteratorUpcoming++;
                            }else{
                                /*Past*/
                                examExamsStudentSubItem = new ExamExamsStudentSubItem("SN" + j);
                                examExamsStudentSubItem.setExamExamsStudentRootLayout(View.VISIBLE);
                                examExamsStudentSubItem.setExamId(examStudentModel.getExamId());
                                examExamsStudentSubItem.setExamState(examStudentModel.getExamState());
                                examExamsStudentSubItem.setExamTitle(examStudentModel.getExamTitle());
                                examExamsStudentSubItem.setExamFrom(examStudentModel.getExamFrom());
                                examExamsStudentSubItem.setExamTo(examStudentModel.getExamTo());
                                examExamsStudentSubItem.setNumberOfStudents(examStudentModel.getNumberOfStudents());
                                examExamsStudentSubItem.setIsPartOfMainExam(examStudentModel.getIsPartOfMainExam());
                                examExamsStudentSubItem.setMainExamName(examStudentModel.getMainExamName());
                                examExamsStudentSubItem.setSubjectHasImage(examStudentModel.getSubjectHasImage());
                                examExamsStudentSubItem.setSubjectName(examStudentModel.getSubjectName());
                                examExamsStudentSubItem.setSubjectImageLink(examStudentModel.getSubjectImageLink());
                                examExamsStudentSubItem.setSubjectAbb(examStudentModel.getSubjectAbb());
                                examExamsStudentSubItem.setExamPassingMarks(examStudentModel.getExamPassingMarks());
                                examExamsStudentSubItem.setExamMaximumMarks(examStudentModel.getExamMaximumMarks());
                                examExamsStudentSubItem.setExamStartDate(examStudentModel.getExamStartDate());
                                examExamsStudentSubItem.setPaperSet(examStudentModel.getPaperSet());
                                examExamsStudentSubItem.setCreatedBy(examStudentModel.getCreatedBy());
                                examExamsStudentSubItem.setExamDuration(examStudentModel.getExamDuration());
                                examExamsStudentSubItem.setExamDescription(examStudentModel.getExamDescription());
                                examExamsStudentSubItem.setNumberOfDaysLeft(examStudentModel.getNumberOfDaysLeft());
                                examExamsStudentSubItem.setExamStartTimeMilliseconds(examStudentModel.getExamStartTimeMilliseconds());
                                examExamsStudentSubItem.setExamTimeTag(examStudentModel.getExamTimeTag());
                                examExamsStudentSubItem.setHeader(examExamsPastStudentExpandableHeaderItem);
                                examExamsPastStudentExpandableHeaderItem.addExamExamsStudentSubItem(examExamsStudentSubItem);
                                iteratorPast++;
                            }
                        }
                    }
                }

                if (iteratorLive > 0) {
                    examExamsLiveStudentExpandableHeaderItem.setExamExamsStudentHeaderType("Live exams");
                    mItems.add(examExamsLiveStudentExpandableHeaderItem);
                }

                if (iteratorMainLive > 0) {
                    examMainLiveExamsStudentExpandableHeaderItem.setExamMainExamsStudentHeaderType("Live main exams");
                    mItems.add(examMainLiveExamsStudentExpandableHeaderItem);
                }

                if (iteratorMainUpcoming > 0) {
                    examMainUpcomingExamsStudentExpandableHeaderItem.setExamMainExamsStudentHeaderType("Upcoming main exams");
                    mItems.add(examMainUpcomingExamsStudentExpandableHeaderItem);
                }

                if (iteratorUpcoming > 0) {
                    examExamsUpcomingStudentExpandableHeaderItem.setExamExamsStudentHeaderType("Upcoming exams");
                    mItems.add(examExamsUpcomingStudentExpandableHeaderItem);
                }

                if (iteratorMainPast > 0) {
                    examMainPastExamsStudentExpandableHeaderItem.setExamMainExamsStudentHeaderType("Past main exams");
                    mItems.add(examMainPastExamsStudentExpandableHeaderItem);
                }

                if (iteratorPast > 0) {
                    examExamsPastStudentExpandableHeaderItem.setExamExamsStudentHeaderType("Past exams");
                    mItems.add(examExamsPastStudentExpandableHeaderItem);
                }

                if(mItems.isEmpty()){
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No exams found.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }else{
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);

                    appFlexibleAdapter.updateDataSet(mItems,true);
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
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                                imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                avLoadingIndicatorView, updateDatabase);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if(!usingSavedResponse){
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
                Log.d(TAG, "Error " + errorMessage);
            }
        }
    }

    public void usingSavedResponse (AppFlexibleAdapter appFlexibleAdapter,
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
