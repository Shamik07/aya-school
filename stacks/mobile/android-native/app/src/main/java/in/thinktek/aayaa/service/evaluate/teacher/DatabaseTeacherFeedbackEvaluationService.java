package in.thinktek.aayaa.service.evaluate.teacher;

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
import in.thinktek.aayaa.model.lists.evaluate.teacher.TeacherFeedbackEvaluationModel;
import in.thinktek.aayaa.model.lists.evaluate.teacher.TeacherFeedbackEvaluationObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.evaluate.teacher.TeacherFeedbackEvaluationExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.evaluate.teacher.TeacherFeedbackEvaluationSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseTeacherFeedbackEvaluationService {
    private static SharedPreferences sharedPreferences;
    private static String type;
    private static int selectId;
    public static final String TAG = DatabaseTeacherFeedbackEvaluationService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonTeacherFeedbackEvaluation" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID)
            + String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + FEEDBACK_EVALUATE_FEEDBACK
            + "_" + type + "_" + String.valueOf(selectId);
    private static String url = URL_API + FEEDBACK_EVALUATE_FEEDBACK;
    private static TeacherFeedbackEvaluationObjectModel teacherFeedbackEvaluationObjectModel;
    private TeacherFeedbackEvaluationModel teacherFeedbackEvaluationModel;
    private List<TeacherFeedbackEvaluationModel> listOfTeacherFeedbackEvaluationModel;
    private static Boolean error = true;
    private String errorMessage;

    private TeacherFeedbackEvaluationExpandableHeaderItem teacherFeedbackEvaluationOverallExpandableHeaderItem;
    private TeacherFeedbackEvaluationExpandableHeaderItem teacherFeedbackEvaluationSubjectExpandableHeaderItem;
    private TeacherFeedbackEvaluationExpandableHeaderItem teacherFeedbackEvaluationClassExpandableHeaderItem;
    private TeacherFeedbackEvaluationExpandableHeaderItem teacherFeedbackEvaluationDivisionExpandableHeaderItem;

    private TeacherFeedbackEvaluationSubItem teacherFeedbackEvaluationSubItem;
    

    private int updateFrequency = 15000; // 15 sec
    private boolean showSavedDataMessage = false;

    public DatabaseTeacherFeedbackEvaluationService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    private static void performInitialCall(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        type = "teacher";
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
                            teacherFeedbackEvaluationObjectModel = mGson.fromJson(response, TeacherFeedbackEvaluationObjectModel.class);
                            error = teacherFeedbackEvaluationObjectModel.isError();
                            if (error == null) {
                                error = true;
                            } else if (!error) {
                                String tempKey = key +" "+type+ "_" + String.valueOf(USER_ACCOUNT_ID);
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
                            teacherFeedbackEvaluationObjectModel = mGson.fromJson(response, TeacherFeedbackEvaluationObjectModel.class);
                            error = teacherFeedbackEvaluationObjectModel.isError();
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
    public void createTeacherFeedbackEvaluationDatabase(final SwipeRefreshLayout swipeRefreshLayout,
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

        DatabaseTeacherFeedbackEvaluationService.selectId = selectId;
        DatabaseTeacherFeedbackEvaluationService.type = type;

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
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
            teacherFeedbackEvaluationObjectModel = mGson.fromJson(response, TeacherFeedbackEvaluationObjectModel.class);
            error = teacherFeedbackEvaluationObjectModel.isError();
            errorMessage = teacherFeedbackEvaluationObjectModel.getErrorMessage();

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

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (teacherFeedbackEvaluationObjectModel != null) {
                if(listOfTeacherFeedbackEvaluationModel != null){
                    listOfTeacherFeedbackEvaluationModel.clear();
                }

                listOfTeacherFeedbackEvaluationModel = teacherFeedbackEvaluationObjectModel.getListOfTeacherFeedbackEvaluationModel();
                if (listOfTeacherFeedbackEvaluationModel != null) {
                    Log.d(TAG, "JSON listOfTeacherFeedbackEvaluationModel Response " + String.valueOf(listOfTeacherFeedbackEvaluationModel));
                    Log.d(TAG, "JSON listOfTeacherFeedbackEvaluationModel Size " + String.valueOf(listOfTeacherFeedbackEvaluationModel.size()));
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
            if (listOfTeacherFeedbackEvaluationModel != null) {
                int listSize = listOfTeacherFeedbackEvaluationModel.size();
                if (listSize > 0) {
                    int iteratorOverall = 0;
                    int iteratorSubjects = 0;
                    int iteratorClass = 0;
                    int iteratorDivision = 0;

                    teacherFeedbackEvaluationOverallExpandableHeaderItem = new TeacherFeedbackEvaluationExpandableHeaderItem("EH" + 0);
                    teacherFeedbackEvaluationSubjectExpandableHeaderItem = new TeacherFeedbackEvaluationExpandableHeaderItem("EH" + 1);
                    teacherFeedbackEvaluationClassExpandableHeaderItem = new TeacherFeedbackEvaluationExpandableHeaderItem("EH" + 2);
                    teacherFeedbackEvaluationDivisionExpandableHeaderItem = new TeacherFeedbackEvaluationExpandableHeaderItem("EH" + 3);

                    for (int j = 0; j < listSize; j++) {
                        teacherFeedbackEvaluationModel = listOfTeacherFeedbackEvaluationModel.get(j);

                        if (teacherFeedbackEvaluationModel.getHeaderType().equalsIgnoreCase("overall")) {
                            teacherFeedbackEvaluationSubItem = new TeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationOverallExpandableHeaderItem.getId() + "-SB" + j);
                            teacherFeedbackEvaluationSubItem.setRootLayout(View.VISIBLE);
                            teacherFeedbackEvaluationSubItem.setEvaluationTeacher(teacherFeedbackEvaluationModel.getEvaluationTeacher());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfLectures(teacherFeedbackEvaluationModel.getTotalNumberOfLectures());
                            teacherFeedbackEvaluationSubItem.setTotalYesLectures(teacherFeedbackEvaluationModel.getTotalYesLectures());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfActiveDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfActiveDoubts());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfDoubts());
                            teacherFeedbackEvaluationSubItem.setHeaderType(teacherFeedbackEvaluationModel.getHeaderType());

                            teacherFeedbackEvaluationSubItem.setEvaluationAverage(teacherFeedbackEvaluationModel.getEvaluationAverage());
                            teacherFeedbackEvaluationSubItem.setEvaluationHighest(teacherFeedbackEvaluationModel.getEvaluationHighest());
                            teacherFeedbackEvaluationSubItem.setEvaluationLowest(teacherFeedbackEvaluationModel.getEvaluationLowest());

                            teacherFeedbackEvaluationSubItem.setHeader(teacherFeedbackEvaluationOverallExpandableHeaderItem);
                            teacherFeedbackEvaluationOverallExpandableHeaderItem.addTeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationSubItem);
                            iteratorOverall++;
                        }else if(teacherFeedbackEvaluationModel.getHeaderType().equalsIgnoreCase("subjects")){
                            teacherFeedbackEvaluationSubItem = new TeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationSubjectExpandableHeaderItem.getId() + "-SB" + j);
                            teacherFeedbackEvaluationSubItem.setRootLayout(View.VISIBLE);
                            teacherFeedbackEvaluationSubItem.setEvaluationTeacher(teacherFeedbackEvaluationModel.getEvaluationTeacher());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfLectures(teacherFeedbackEvaluationModel.getTotalNumberOfLectures());
                            teacherFeedbackEvaluationSubItem.setTotalYesLectures(teacherFeedbackEvaluationModel.getTotalYesLectures());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfActiveDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfActiveDoubts());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfDoubts());
                            teacherFeedbackEvaluationSubItem.setHeaderType(teacherFeedbackEvaluationModel.getHeaderType());

                            teacherFeedbackEvaluationSubItem.setObjectName(teacherFeedbackEvaluationModel.getObjectName());
                            teacherFeedbackEvaluationSubItem.setObjectHasImage(teacherFeedbackEvaluationModel.getObjectHasImage());
                            teacherFeedbackEvaluationSubItem.setObjectImageLink(teacherFeedbackEvaluationModel.getObjectImageLink());
                            teacherFeedbackEvaluationSubItem.setObjectAbb(teacherFeedbackEvaluationModel.getObjectAbb());

                            teacherFeedbackEvaluationSubItem.setEvaluationAverage(teacherFeedbackEvaluationModel.getEvaluationAverage());
                            teacherFeedbackEvaluationSubItem.setEvaluationHighest(teacherFeedbackEvaluationModel.getEvaluationHighest());
                            teacherFeedbackEvaluationSubItem.setEvaluationLowest(teacherFeedbackEvaluationModel.getEvaluationLowest());

                            teacherFeedbackEvaluationSubItem.setHeader(teacherFeedbackEvaluationSubjectExpandableHeaderItem);
                            teacherFeedbackEvaluationSubjectExpandableHeaderItem.addTeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationSubItem);
                            iteratorSubjects++;
                        }else if(teacherFeedbackEvaluationModel.getHeaderType().equalsIgnoreCase("class")){
                            teacherFeedbackEvaluationSubItem = new TeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationClassExpandableHeaderItem.getId() + "-SB" + j);
                            teacherFeedbackEvaluationSubItem.setRootLayout(View.VISIBLE);
                            teacherFeedbackEvaluationSubItem.setEvaluationTeacher(teacherFeedbackEvaluationModel.getEvaluationTeacher());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfLectures(teacherFeedbackEvaluationModel.getTotalNumberOfLectures());
                            teacherFeedbackEvaluationSubItem.setTotalYesLectures(teacherFeedbackEvaluationModel.getTotalYesLectures());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfActiveDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfActiveDoubts());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfDoubts());
                            teacherFeedbackEvaluationSubItem.setHeaderType(teacherFeedbackEvaluationModel.getHeaderType());

                            teacherFeedbackEvaluationSubItem.setObjectName(teacherFeedbackEvaluationModel.getObjectName());
                            teacherFeedbackEvaluationSubItem.setObjectHasImage(teacherFeedbackEvaluationModel.getObjectHasImage());
                            teacherFeedbackEvaluationSubItem.setObjectImageLink(teacherFeedbackEvaluationModel.getObjectImageLink());
                            teacherFeedbackEvaluationSubItem.setObjectAbb(teacherFeedbackEvaluationModel.getObjectAbb());

                            teacherFeedbackEvaluationSubItem.setEvaluationAverage(teacherFeedbackEvaluationModel.getEvaluationAverage());
                            teacherFeedbackEvaluationSubItem.setEvaluationHighest(teacherFeedbackEvaluationModel.getEvaluationHighest());
                            teacherFeedbackEvaluationSubItem.setEvaluationLowest(teacherFeedbackEvaluationModel.getEvaluationLowest());

                            teacherFeedbackEvaluationSubItem.setHeader(teacherFeedbackEvaluationClassExpandableHeaderItem);
                            teacherFeedbackEvaluationClassExpandableHeaderItem.addTeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationSubItem);
                            iteratorClass++;
                        }else if(teacherFeedbackEvaluationModel.getHeaderType().equalsIgnoreCase("division")){
                            teacherFeedbackEvaluationSubItem = new TeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationDivisionExpandableHeaderItem.getId() + "-SB" + j);
                            teacherFeedbackEvaluationSubItem.setRootLayout(View.VISIBLE);
                            teacherFeedbackEvaluationSubItem.setEvaluationTeacher(teacherFeedbackEvaluationModel.getEvaluationTeacher());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfLectures(teacherFeedbackEvaluationModel.getTotalNumberOfLectures());
                            teacherFeedbackEvaluationSubItem.setTotalYesLectures(teacherFeedbackEvaluationModel.getTotalYesLectures());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfActiveDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfActiveDoubts());
                            teacherFeedbackEvaluationSubItem.setTotalNumberOfDoubts(teacherFeedbackEvaluationModel.getTotalNumberOfDoubts());

                            teacherFeedbackEvaluationSubItem.setHeaderType(teacherFeedbackEvaluationModel.getHeaderType());
                            teacherFeedbackEvaluationSubItem.setObjectName(teacherFeedbackEvaluationModel.getObjectName());
                            teacherFeedbackEvaluationSubItem.setObjectHasImage(teacherFeedbackEvaluationModel.getObjectHasImage());
                            teacherFeedbackEvaluationSubItem.setObjectImageLink(teacherFeedbackEvaluationModel.getObjectImageLink());
                            teacherFeedbackEvaluationSubItem.setObjectAbb(teacherFeedbackEvaluationModel.getObjectAbb());
                            teacherFeedbackEvaluationSubItem.setSubjectTitle(teacherFeedbackEvaluationModel.getSubjectTitle());
                            teacherFeedbackEvaluationSubItem.setEvaluationAverage(teacherFeedbackEvaluationModel.getEvaluationAverage());
                            teacherFeedbackEvaluationSubItem.setEvaluationHighest(teacherFeedbackEvaluationModel.getEvaluationHighest());
                            teacherFeedbackEvaluationSubItem.setEvaluationLowest(teacherFeedbackEvaluationModel.getEvaluationLowest());

                            teacherFeedbackEvaluationSubItem.setHeader(teacherFeedbackEvaluationDivisionExpandableHeaderItem);
                            teacherFeedbackEvaluationDivisionExpandableHeaderItem.addTeacherFeedbackEvaluationSubItem(teacherFeedbackEvaluationSubItem);
                            iteratorDivision++;
                        }
                    }

                    if (iteratorOverall == 0) {
                        /*Do nothing*/
                    } else {
                        teacherFeedbackEvaluationOverallExpandableHeaderItem.setHeaderTitle("Overall");
                        mItems.add(teacherFeedbackEvaluationOverallExpandableHeaderItem);
                    }

                    if (iteratorSubjects == 0) {
                        /*Do nothing*/
                    } else {
                        teacherFeedbackEvaluationSubjectExpandableHeaderItem.setHeaderTitle("Subjects");
                        mItems.add(teacherFeedbackEvaluationSubjectExpandableHeaderItem);
                    }

                    if (iteratorClass == 0) {
                        /*Do nothing*/
                    } else {
                        teacherFeedbackEvaluationClassExpandableHeaderItem.setHeaderTitle("Class");
                        mItems.add(teacherFeedbackEvaluationClassExpandableHeaderItem);
                    }

                    if (iteratorDivision == 0) {
                        /*Do nothing*/
                    } else {
                        teacherFeedbackEvaluationDivisionExpandableHeaderItem.setHeaderTitle("Division");
                        mItems.add(teacherFeedbackEvaluationDivisionExpandableHeaderItem);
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
        String tempKey = key + "_" + type + "_" + String.valueOf(selectId);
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
