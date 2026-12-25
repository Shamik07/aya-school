package in.thinktek.aayaa.service.evaluate.student;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.FEEDBACK_EVALUATE_FEEDBACK;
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
import in.thinktek.aayaa.model.lists.evaluate.student.StudentFeedbackEvaluationMainObjectModel;
import in.thinktek.aayaa.model.lists.evaluate.student.StudentFeedbackEvaluationObjectModel;
import in.thinktek.aayaa.model.lists.evaluate.student.StudentFeedbackIndividualEvaluationModel;
import in.thinktek.aayaa.model.lists.evaluate.student.StudentFeedbackOverallEvaluationModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.evaluate.student.feedback.StudentFeedbackEvaluationIndividualExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.evaluate.student.feedback.StudentFeedbackEvaluationIndividualSubItem;
import in.thinktek.aayaa.viewholder.evaluate.student.feedback.StudentFeedbackEvaluationOverallExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.evaluate.student.feedback.StudentFeedbackEvaluationOverallSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseStudentFeedbackEvaluationService {
    private static SharedPreferences sharedPreferences;
    private static String type;
    private static int selectId;
    public static final String TAG = DatabaseStudentFeedbackEvaluationService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonStudentFeedbackEvaluation" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID)
            + String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + FEEDBACK_EVALUATE_FEEDBACK
            + "_" + type + "_" + String.valueOf(selectId);
    private static String url = URL_API + FEEDBACK_EVALUATE_FEEDBACK;
    private static StudentFeedbackEvaluationObjectModel studentFeedbackEvaluationObjectModel;
    private static StudentFeedbackEvaluationMainObjectModel studentFeedbackEvaluationMainObjectModel;
    private StudentFeedbackOverallEvaluationModel studentFeedbackOverallEvaluationModel;
    private StudentFeedbackIndividualEvaluationModel studentFeedbackIndividualEvaluationModel;
    private List<StudentFeedbackOverallEvaluationModel> listOfStudentFeedbackOverallEvaluationModel;
    private List<StudentFeedbackIndividualEvaluationModel> listOfStudentFeedbackIndividualTodayEvaluationModel;
    private List<StudentFeedbackOverallEvaluationModel> listOfStudentFeedbackOverallSubjectEvaluationModel;
    private List<StudentFeedbackIndividualEvaluationModel> listOfStudentFeedbackIndividualPreviousEvaluationModel;
    private int numberOfHeaders = 4; // overall subject today previous
    private static Boolean error = true;
    private String errorMessage;

    private StudentFeedbackEvaluationOverallExpandableHeaderItem studentFeedbackEvaluationOverallExpandableHeaderItem;
    private StudentFeedbackEvaluationOverallSubItem studentFeedbackEvaluationOverallSubItem;

    private StudentFeedbackEvaluationIndividualExpandableHeaderItem studentFeedbackEvaluationIndividualExpandableHeaderItem;
    private StudentFeedbackEvaluationIndividualSubItem studentFeedbackEvaluationIndividualSubItem;



    private int updateFrequency = 3600000; // 1 hour   60 sec = 60000
    private boolean showSavedDataMessage = false;

    public DatabaseStudentFeedbackEvaluationService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    private static void performInitialCall(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        type = "student";
        selectId = USER_ACCOUNT_ID;
        boolean isOnline = General.isOnline();
        if (isOnline) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Initialized response " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();

                        if (!response.isEmpty()) {
                            studentFeedbackEvaluationMainObjectModel = mGson.fromJson(response, StudentFeedbackEvaluationMainObjectModel.class);
                            error = studentFeedbackEvaluationMainObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key + "_" + String.valueOf(USER_ACCOUNT_ID);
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
                            studentFeedbackEvaluationMainObjectModel = mGson.fromJson(response, StudentFeedbackEvaluationMainObjectModel.class);
                            error = studentFeedbackEvaluationMainObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key + "_" + String.valueOf(USER_ACCOUNT_ID);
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
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createStudentFeedbackEvaluationDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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

        DatabaseStudentFeedbackEvaluationService.selectId = selectId;
        DatabaseStudentFeedbackEvaluationService.type = type;

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + "_" + String.valueOf(selectId);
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
                            appFlexibleAdapter.notifyDataSetChanged();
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
                appFlexibleAdapter.notifyDataSetChanged();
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
            studentFeedbackEvaluationMainObjectModel = mGson.fromJson(response, StudentFeedbackEvaluationMainObjectModel.class);
            error = studentFeedbackEvaluationMainObjectModel.isError();
            errorMessage = studentFeedbackEvaluationMainObjectModel.getErrorMessage();
            studentFeedbackEvaluationObjectModel = studentFeedbackEvaluationMainObjectModel.getStudentFeedbackEvaluationObjectModel();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    String tempKey = key + "_" + String.valueOf(selectId);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (studentFeedbackEvaluationObjectModel != null) {
                listOfStudentFeedbackOverallEvaluationModel = studentFeedbackEvaluationObjectModel.getListOfStudentFeedbackOverallEvaluationModel();
                if (listOfStudentFeedbackOverallEvaluationModel != null) {
                    Log.d(TAG, "JSON listOfStudentFeedbackOverallEvaluationModel Response " + String.valueOf(listOfStudentFeedbackOverallEvaluationModel));
                    Log.d(TAG, "JSON listOfStudentFeedbackOverallEvaluationModel Size " + String.valueOf(listOfStudentFeedbackOverallEvaluationModel.size()));
                }

                listOfStudentFeedbackOverallSubjectEvaluationModel = studentFeedbackEvaluationObjectModel.getListOfStudentFeedbackOverallSubjectEvaluationModel();
                if (listOfStudentFeedbackOverallSubjectEvaluationModel != null) {
                    Log.d(TAG, "JSON listOfStudentFeedbackOverallSubjectEvaluationModel Response " + String.valueOf(listOfStudentFeedbackOverallSubjectEvaluationModel));
                    Log.d(TAG, "JSON listOfStudentFeedbackOverallSubjectEvaluationModel Size " + String.valueOf(listOfStudentFeedbackOverallSubjectEvaluationModel.size()));
                }

                listOfStudentFeedbackIndividualTodayEvaluationModel = studentFeedbackEvaluationObjectModel.getListOfStudentFeedbackIndividualTodayEvaluationModel();
                if (listOfStudentFeedbackIndividualTodayEvaluationModel != null) {
                    Log.d(TAG, "JSON listOfStudentFeedbackIndividualTodayEvaluationModel Response " + String.valueOf(listOfStudentFeedbackIndividualTodayEvaluationModel));
                    Log.d(TAG, "JSON listOfStudentFeedbackIndividualTodayEvaluationModel Size " + String.valueOf(listOfStudentFeedbackIndividualTodayEvaluationModel.size()));
                }

                listOfStudentFeedbackIndividualPreviousEvaluationModel = studentFeedbackEvaluationObjectModel.getListOfStudentFeedbackIndividualPreviousEvaluationModel();
                if (listOfStudentFeedbackIndividualPreviousEvaluationModel != null) {
                    Log.d(TAG, "JSON listOfStudentFeedbackIndividualPreviousEvaluationModel Response " + String.valueOf(listOfStudentFeedbackIndividualPreviousEvaluationModel));
                    Log.d(TAG, "JSON listOfStudentFeedbackIndividualPreviousEvaluationModel Size " + String.valueOf(listOfStudentFeedbackIndividualPreviousEvaluationModel.size()));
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
            if (listOfStudentFeedbackOverallEvaluationModel != null ||
                    listOfStudentFeedbackOverallSubjectEvaluationModel != null ||
                    listOfStudentFeedbackIndividualTodayEvaluationModel != null ||
                    listOfStudentFeedbackIndividualPreviousEvaluationModel != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1: {
                            int iterator = 0;
                            studentFeedbackEvaluationOverallExpandableHeaderItem = new StudentFeedbackEvaluationOverallExpandableHeaderItem("EH" + i);
                            int listSize = listOfStudentFeedbackOverallEvaluationModel.size();
                            if (listSize > 0) {
                                for (int j = 0; j < listSize; j++) {
                                    studentFeedbackOverallEvaluationModel = listOfStudentFeedbackOverallEvaluationModel.get(j);
                                    if (studentFeedbackOverallEvaluationModel.getHeader().equalsIgnoreCase("overall")) {
                                        studentFeedbackEvaluationOverallSubItem = new StudentFeedbackEvaluationOverallSubItem(studentFeedbackEvaluationOverallExpandableHeaderItem.getId() + "-SB" + iterator);
                                        studentFeedbackEvaluationOverallSubItem.setRootLayout(View.VISIBLE);
                                        studentFeedbackEvaluationOverallSubItem.setTotal(studentFeedbackOverallEvaluationModel.getTotal());
                                        studentFeedbackEvaluationOverallSubItem.setTotalYes(studentFeedbackOverallEvaluationModel.getTotalYes());
                                        studentFeedbackEvaluationOverallSubItem.setDivisionFeedbackResultAveragePercentage(studentFeedbackOverallEvaluationModel.getDivisionFeedbackResultAveragePercentage());
                                        studentFeedbackEvaluationOverallSubItem.setStudentFeedbackResultPercentage(studentFeedbackOverallEvaluationModel.getStudentFeedbackResultPercentage());
                                        studentFeedbackEvaluationOverallSubItem.setHeaderTitle(studentFeedbackOverallEvaluationModel.getHeader());

                                        studentFeedbackEvaluationOverallSubItem.setTotalNumberOfStudentDoubtsAsked(studentFeedbackOverallEvaluationModel.getTotalNumberOfStudentDoubtsAsked());
                                        studentFeedbackEvaluationOverallSubItem.setTotalNumberOfDivisionDoubtsAsked(studentFeedbackOverallEvaluationModel.getTotalNumberOfDivisionDoubtsAsked());

                                        studentFeedbackEvaluationOverallSubItem.setHeader(studentFeedbackEvaluationOverallExpandableHeaderItem);
                                        studentFeedbackEvaluationOverallExpandableHeaderItem.addStudentFeedbackEvaluationOverallSubItem(studentFeedbackEvaluationOverallSubItem);
                                        iterator++;
                                    }
                                }
                            }

                            if (iterator == 0) {
                                /*Do nothing*/
                            } else {
                                studentFeedbackEvaluationOverallExpandableHeaderItem.setHeaderTitle("Overall");
                                mItems.add(studentFeedbackEvaluationOverallExpandableHeaderItem);
                            }
                        }
                        break;

                        case 2: {
                            int iterator = 0;
                            studentFeedbackEvaluationOverallExpandableHeaderItem = new StudentFeedbackEvaluationOverallExpandableHeaderItem("EH" + i);
                            int listSize = listOfStudentFeedbackOverallSubjectEvaluationModel.size();
                            if (listSize > 0) {
                                for (int j = 0; j < listSize; j++) {
                                    studentFeedbackOverallEvaluationModel = listOfStudentFeedbackOverallSubjectEvaluationModel.get(j);
                                    if (studentFeedbackOverallEvaluationModel.getHeader().equalsIgnoreCase("subject")) {
                                        studentFeedbackEvaluationOverallSubItem = new StudentFeedbackEvaluationOverallSubItem(studentFeedbackEvaluationOverallExpandableHeaderItem.getId() + "-SB" + iterator);
                                        studentFeedbackEvaluationOverallSubItem.setRootLayout(View.VISIBLE);
                                        studentFeedbackEvaluationOverallSubItem.setTotal(studentFeedbackOverallEvaluationModel.getTotal());
                                        studentFeedbackEvaluationOverallSubItem.setTotalYes(studentFeedbackOverallEvaluationModel.getTotalYes());
                                        studentFeedbackEvaluationOverallSubItem.setDivisionFeedbackResultAveragePercentage(studentFeedbackOverallEvaluationModel.getDivisionFeedbackResultAveragePercentage());
                                        studentFeedbackEvaluationOverallSubItem.setStudentFeedbackResultPercentage(studentFeedbackOverallEvaluationModel.getStudentFeedbackResultPercentage());
                                        studentFeedbackEvaluationOverallSubItem.setHeaderTitle(studentFeedbackOverallEvaluationModel.getHeader());

                                        studentFeedbackEvaluationOverallSubItem.setSubjectTitle(studentFeedbackOverallEvaluationModel.getSubjectTitle());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherName(studentFeedbackOverallEvaluationModel.getTeacherName());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherHasImage(studentFeedbackOverallEvaluationModel.getTeacherHasImage());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherAbb(studentFeedbackOverallEvaluationModel.getTeacherAbb());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherImageLink(studentFeedbackOverallEvaluationModel.getTeacherImageLink());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherId(studentFeedbackOverallEvaluationModel.getTeacherId());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherUserPrimeId(studentFeedbackOverallEvaluationModel.getTeacherUserPrimeId());
                                        studentFeedbackEvaluationOverallSubItem.setTeacherUserSubAccountType(studentFeedbackOverallEvaluationModel.getTeacherUserSubAccountType());

                                        studentFeedbackEvaluationOverallSubItem.setTotalNumberOfStudentDoubtsAsked(studentFeedbackOverallEvaluationModel.getTotalNumberOfStudentDoubtsAsked());
                                        studentFeedbackEvaluationOverallSubItem.setTotalNumberOfDivisionDoubtsAsked(studentFeedbackOverallEvaluationModel.getTotalNumberOfDivisionDoubtsAsked());

                                        studentFeedbackEvaluationOverallSubItem.setHeader(studentFeedbackEvaluationOverallExpandableHeaderItem);
                                        studentFeedbackEvaluationOverallExpandableHeaderItem.addStudentFeedbackEvaluationOverallSubItem(studentFeedbackEvaluationOverallSubItem);
                                        iterator++;
                                    }
                                }
                            }

                            if (iterator == 0) {
                                /*Do nothing*/
                            } else {
                                studentFeedbackEvaluationOverallExpandableHeaderItem.setHeaderTitle("Subjects");
                                mItems.add(studentFeedbackEvaluationOverallExpandableHeaderItem);
                            }
                        }
                        break;

                        case 3: {
                            int iterator = 0;
                            studentFeedbackEvaluationIndividualExpandableHeaderItem = new StudentFeedbackEvaluationIndividualExpandableHeaderItem("EH" + i);
                            int listSize = listOfStudentFeedbackIndividualTodayEvaluationModel.size();
                            if (listSize > 0) {
                                for (int j = 0; j < listSize; j++) {
                                    studentFeedbackIndividualEvaluationModel = listOfStudentFeedbackIndividualTodayEvaluationModel.get(j);
                                    studentFeedbackEvaluationIndividualSubItem = new StudentFeedbackEvaluationIndividualSubItem(studentFeedbackEvaluationIndividualExpandableHeaderItem.getId() + "-SB" + iterator);
                                    studentFeedbackEvaluationIndividualSubItem.setRootLayout(View.VISIBLE);

                                    studentFeedbackEvaluationIndividualSubItem.setIsExpired(studentFeedbackIndividualEvaluationModel.getIsExpired());
                                    studentFeedbackEvaluationIndividualSubItem.setFeedbackEndTime(studentFeedbackIndividualEvaluationModel.getFeedbackEndTime());
                                    studentFeedbackEvaluationIndividualSubItem.setFeedbackPollSubmitted(studentFeedbackIndividualEvaluationModel.getFeedbackPollSubmitted());
                                    studentFeedbackEvaluationIndividualSubItem.setVoteCharacOutcome(studentFeedbackIndividualEvaluationModel.getVoteCharacOutcome());

                                    studentFeedbackEvaluationIndividualSubItem.setSubjectTitle(studentFeedbackIndividualEvaluationModel.getSubjectTitle());
                                    studentFeedbackEvaluationIndividualSubItem.setSubjectHasImage(studentFeedbackIndividualEvaluationModel.getSubjectHasImage());
                                    studentFeedbackEvaluationIndividualSubItem.setSubjectImageLink(studentFeedbackIndividualEvaluationModel.getSubjectImageLink());
                                    studentFeedbackEvaluationIndividualSubItem.setSubjectAbb(studentFeedbackIndividualEvaluationModel.getSubjectAbb());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherName(studentFeedbackIndividualEvaluationModel.getTeacherName());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherHasImage(studentFeedbackIndividualEvaluationModel.getTeacherHasImage());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherAbb(studentFeedbackIndividualEvaluationModel.getTeacherAbb());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherImageLink(studentFeedbackIndividualEvaluationModel.getTeacherImageLink());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherId(studentFeedbackIndividualEvaluationModel.getTeacherId());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherUserPrimeId(studentFeedbackIndividualEvaluationModel.getTeacherUserPrimeId());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherUserSubAccountType(studentFeedbackIndividualEvaluationModel.getTeacherUserSubAccountType());

                                    studentFeedbackEvaluationIndividualSubItem.setSessionNumber(studentFeedbackIndividualEvaluationModel.getSessionNumber());
                                    studentFeedbackEvaluationIndividualSubItem.setSessionCreated(studentFeedbackIndividualEvaluationModel.getSessionCreated());
                                    studentFeedbackEvaluationIndividualSubItem.setChapterTitle(studentFeedbackIndividualEvaluationModel.getChapterTitle());
                                    studentFeedbackEvaluationIndividualSubItem.setChapterPosition(studentFeedbackIndividualEvaluationModel.getChapterPosition());
                                    studentFeedbackEvaluationIndividualSubItem.setSessionTitle(studentFeedbackIndividualEvaluationModel.getSessionTitle());
                                    studentFeedbackEvaluationIndividualSubItem.setFeedbackResult(studentFeedbackIndividualEvaluationModel.getFeedbackResult());
                                    studentFeedbackEvaluationIndividualSubItem.setSessionId(studentFeedbackIndividualEvaluationModel.getSessionId());

                                    studentFeedbackEvaluationIndividualSubItem.setHeader(studentFeedbackEvaluationIndividualExpandableHeaderItem);
                                    studentFeedbackEvaluationIndividualExpandableHeaderItem.addStudentFeedbackEvaluationIndividualSubItem(studentFeedbackEvaluationIndividualSubItem);
                                    iterator++;
                                }
                            }

                            if (iterator == 0) {
                                /*Do nothing*/
                            } else {
                                studentFeedbackEvaluationIndividualExpandableHeaderItem.setHeaderTitle("Today");
                                mItems.add(studentFeedbackEvaluationIndividualExpandableHeaderItem);
                            }
                        }
                        break;

                        case 4: {
                            int iterator = 0;
                            studentFeedbackEvaluationIndividualExpandableHeaderItem = new StudentFeedbackEvaluationIndividualExpandableHeaderItem("EH" + i);
                            int listSize = listOfStudentFeedbackIndividualPreviousEvaluationModel.size();
                            if (listSize > 0) {
                                for (int j = 0; j < listSize; j++) {
                                    studentFeedbackIndividualEvaluationModel = listOfStudentFeedbackIndividualPreviousEvaluationModel.get(j);
                                    studentFeedbackEvaluationIndividualSubItem = new StudentFeedbackEvaluationIndividualSubItem(studentFeedbackEvaluationIndividualExpandableHeaderItem.getId() + "-SB" + iterator);
                                    studentFeedbackEvaluationIndividualSubItem.setRootLayout(View.VISIBLE);

                                    studentFeedbackEvaluationIndividualSubItem.setIsExpired(studentFeedbackIndividualEvaluationModel.getIsExpired());
                                    studentFeedbackEvaluationIndividualSubItem.setFeedbackEndTime(studentFeedbackIndividualEvaluationModel.getFeedbackEndTime());
                                    studentFeedbackEvaluationIndividualSubItem.setFeedbackPollSubmitted(studentFeedbackIndividualEvaluationModel.getFeedbackPollSubmitted());
                                    studentFeedbackEvaluationIndividualSubItem.setVoteCharacOutcome(studentFeedbackIndividualEvaluationModel.getVoteCharacOutcome());

                                    studentFeedbackEvaluationIndividualSubItem.setSubjectTitle(studentFeedbackIndividualEvaluationModel.getSubjectTitle());
                                    studentFeedbackEvaluationIndividualSubItem.setSubjectHasImage(studentFeedbackIndividualEvaluationModel.getSubjectHasImage());
                                    studentFeedbackEvaluationIndividualSubItem.setSubjectImageLink(studentFeedbackIndividualEvaluationModel.getSubjectImageLink());
                                    studentFeedbackEvaluationIndividualSubItem.setSubjectAbb(studentFeedbackIndividualEvaluationModel.getSubjectAbb());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherName(studentFeedbackIndividualEvaluationModel.getTeacherName());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherHasImage(studentFeedbackIndividualEvaluationModel.getTeacherHasImage());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherAbb(studentFeedbackIndividualEvaluationModel.getTeacherAbb());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherImageLink(studentFeedbackIndividualEvaluationModel.getTeacherImageLink());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherId(studentFeedbackIndividualEvaluationModel.getTeacherId());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherUserPrimeId(studentFeedbackIndividualEvaluationModel.getTeacherUserPrimeId());
                                    studentFeedbackEvaluationIndividualSubItem.setTeacherUserSubAccountType(studentFeedbackIndividualEvaluationModel.getTeacherUserSubAccountType());

                                    studentFeedbackEvaluationIndividualSubItem.setSessionNumber(studentFeedbackIndividualEvaluationModel.getSessionNumber());
                                    studentFeedbackEvaluationIndividualSubItem.setSessionCreated(studentFeedbackIndividualEvaluationModel.getSessionCreated());
                                    studentFeedbackEvaluationIndividualSubItem.setChapterTitle(studentFeedbackIndividualEvaluationModel.getChapterTitle());
                                    studentFeedbackEvaluationIndividualSubItem.setChapterPosition(studentFeedbackIndividualEvaluationModel.getChapterPosition());
                                    studentFeedbackEvaluationIndividualSubItem.setSessionTitle(studentFeedbackIndividualEvaluationModel.getSessionTitle());
                                    studentFeedbackEvaluationIndividualSubItem.setFeedbackResult(studentFeedbackIndividualEvaluationModel.getFeedbackResult());
                                    studentFeedbackEvaluationIndividualSubItem.setSessionId(studentFeedbackIndividualEvaluationModel.getSessionId());

                                    studentFeedbackEvaluationIndividualSubItem.setHeader(studentFeedbackEvaluationIndividualExpandableHeaderItem);
                                    studentFeedbackEvaluationIndividualExpandableHeaderItem.addStudentFeedbackEvaluationIndividualSubItem(studentFeedbackEvaluationIndividualSubItem);
                                    iterator++;
                                }
                            }

                            if (iterator == 0) {
                                /*Do nothing*/
                            } else {
                                studentFeedbackEvaluationIndividualExpandableHeaderItem.setHeaderTitle("Previous");
                                mItems.add(studentFeedbackEvaluationIndividualExpandableHeaderItem);
                            }
                        }
                        break;
                    }
                }

                appFlexibleAdapter.updateDataSet(mItems, true);

                if (mItems.isEmpty()) {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("Could'nt find any feedback evaluations");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                } else {
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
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
                                   Boolean updateDatabase) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key + "_" + String.valueOf(selectId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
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
