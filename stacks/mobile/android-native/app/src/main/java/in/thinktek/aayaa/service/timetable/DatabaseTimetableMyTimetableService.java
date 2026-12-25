package in.thinktek.aayaa.service.timetable;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.TIMETABLE_LIST_OF_TEMPLATE_TIMETABLE;
import static in.thinktek.aayaa.tools.AppConstants.TIMETABLE_LIST_OF_UPCOMING_TIMETABLE;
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
import in.thinktek.aayaa.model.lists.desk.TimetableMyObjectModel;
import in.thinktek.aayaa.model.lists.desk.TimetableMyTimetableLecturesModel;
import in.thinktek.aayaa.model.lists.desk.TimetableMyTimetableTemplateObjectModel;
import in.thinktek.aayaa.model.lists.desk.TimetableMyTimetableUpcomingObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.desk.TimetableMyTimetableExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.desk.TimetableMyTimetableSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseTimetableMyTimetableService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseTimetableMyTimetableService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();

    private static String key_1 = "jsonTimetableMyTimetableUpcoming" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + TIMETABLE_LIST_OF_UPCOMING_TIMETABLE;
    private static String url_1 = URL_API + TIMETABLE_LIST_OF_UPCOMING_TIMETABLE;

    private static String key_2 = "jsonTimetableMyTimetableTemplate" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + TIMETABLE_LIST_OF_TEMPLATE_TIMETABLE;
    private static String url_2 = URL_API + TIMETABLE_LIST_OF_TEMPLATE_TIMETABLE;

    private static TimetableMyTimetableUpcomingObjectModel timetableMyTimetableUpcomingObjectModel;
    private static List<TimetableMyObjectModel> listOfTimetableMyUpcomingObjectModel;
    private static List<TimetableMyTimetableLecturesModel> listOfTimetableMyTimetableUpcomingLecturesModel;
    private static TimetableMyTimetableLecturesModel timetableStudentMyUpcomingLecturesModel;

    private static TimetableMyTimetableTemplateObjectModel timetableMyTimetableTemplateObjectModel;
    private static List<TimetableMyObjectModel> listOfTimetableMyTemplateObjectModel;
    private static List<TimetableMyTimetableLecturesModel> listOfTimetableMyTimetableTemplateLecturesModel;
    private static TimetableMyTimetableLecturesModel timetableMyTimetableTemplateLecturesModel;

    private int numberOfHeaders = 7;

    private TimetableMyTimetableExpandableHeaderItem timetableMyTimetableExpandableHeaderItem;
    private TimetableMyTimetableSubItem timetableMyTimetableSubItem;

    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;

    private int updateFrequency = 20000; // 20 seconds
    private boolean showSavedDataMessage = false;
    private static int databaseType = 0;

    public DatabaseTimetableMyTimetableService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    public static void initializeTimetableStudentMyDatabase(final Context context) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url_1, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        String tempKey;
                        if (databaseType > 0) {
                            tempKey = key_1 + "_" + String.valueOf(databaseType);
                        } else {
                            tempKey = key_2 + "_" + String.valueOf(databaseType);
                        }
                        timetableMyTimetableUpcomingObjectModel = mGson.fromJson(response, TimetableMyTimetableUpcomingObjectModel.class);
                        error = timetableMyTimetableUpcomingObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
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
                    Log.d(TAG, "Error " + volleyError.getMessage());
                    error = false;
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
        }
    }
    
    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createTimetableMyTimetableDatabase(final int databaseType,
                                                   final Boolean updateDatabase,
                                                   final Context context,
                                                   final AppFlexibleAdapter appFlexibleAdapter,
                                                   final View coordinatorLayout,
                                                   final TextView textViewInstruct,
                                                   final ImageView imageViewInstruct,
                                                   Boolean isOnline,
                                                   final SwipeRefreshLayout swipeRefreshLayout,
                                                   final AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey;
        if (databaseType > 0) {
            tempKey = key_1 + "_" + String.valueOf(databaseType);
        } else {
            tempKey = key_2 + "_" + String.valueOf(databaseType);
        }
        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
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
                    isOnline, databaseType);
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
                            isOnline, databaseType);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, databaseType,
                            swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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
                        imageViewInstruct, textViewInstruct, databaseType, swipeRefreshLayout,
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
                                Boolean isOnline,
                                final int databaseType) {
        String url;
        if (databaseType > 0) {
            url = url_1;
        } else {
            url = url_2;
        }

        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, databaseType, false);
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
                                    imageViewInstruct, textViewInstruct, databaseType, swipeRefreshLayout,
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
                        } else {
                            setSnackbar(coordinatorLayout, "Retying.. Attempt number " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                                coordinatorLayout, appFlexibleAdapter, databaseType, false);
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
                                    imageViewInstruct, textViewInstruct, databaseType, swipeRefreshLayout,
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
                        } else {
                            setSnackbar(coordinatorLayout, "Retying.. Attempt number " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                        context, imageViewInstruct, textViewInstruct, databaseType,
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
                                int databaseType,
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if (databaseType > 0) {
                timetableMyTimetableUpcomingObjectModel = mGson.fromJson(response, TimetableMyTimetableUpcomingObjectModel.class);
                error = timetableMyTimetableUpcomingObjectModel.isError();
                errorMessage = timetableMyTimetableUpcomingObjectModel.getErrorMessage();
                if (error == null) {
                    error = true;
                }

                if (!error) {
                    if (!usingSavedResponse) {
                        String tempKey;
                        tempKey = key_1 + "_" + String.valueOf(databaseType);
                        General.saveResponse(response, tempKey, context);
                        long timeRightNow = Calendar.getInstance().getTimeInMillis();
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putLong("api_call_time_" + tempKey, timeRightNow);
                        editor.apply();
                    }
                }

                if (timetableMyTimetableUpcomingObjectModel != null) {
                    Log.d(TAG, "JSON timetableMyTimetableUpcomingObjectModel Response " + String.valueOf(response));
                    listOfTimetableMyUpcomingObjectModel = timetableMyTimetableUpcomingObjectModel.getListOfTimetableMyUpcomingObjectModel();

                    if (listOfTimetableMyUpcomingObjectModel != null) {
                        Log.d(TAG, "JSON listOfTimetableMyUpcomingObjectModel Response " + String.valueOf(listOfTimetableMyUpcomingObjectModel));
                        Log.d(TAG, "JSON listOfTimetableMyUpcomingObjectModel Size " + String.valueOf(listOfTimetableMyUpcomingObjectModel.size()));
                    }
                }
            } else {
                timetableMyTimetableTemplateObjectModel = mGson.fromJson(response, TimetableMyTimetableTemplateObjectModel.class);
                error = timetableMyTimetableTemplateObjectModel.isError();
                errorMessage = timetableMyTimetableTemplateObjectModel.getErrorMessage();
                if (error == null) {
                    error = true;
                }

                if (!error) {
                    if (!usingSavedResponse) {
                        String tempKey;
                        tempKey = key_2 + "_" + String.valueOf(databaseType);

                        General.saveResponse(response, tempKey, context);
                        long timeRightNow = Calendar.getInstance().getTimeInMillis();
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putLong("api_call_time_" + tempKey, timeRightNow);
                        editor.apply();
                    }
                }

                if (timetableMyTimetableTemplateObjectModel != null) {
                    Log.d(TAG, "JSON timetableMyTimetableTemplateObjectModel Response " + String.valueOf(response));
                    listOfTimetableMyTemplateObjectModel = timetableMyTimetableTemplateObjectModel.getListOfTimetableMyTemplateObjectModel();

                    if (listOfTimetableMyTemplateObjectModel != null) {
                        Log.d(TAG, "JSON listOfTimetableMyTemplateObjectModel Response " + String.valueOf(listOfTimetableMyTemplateObjectModel));
                        Log.d(TAG, "JSON listOfTimetableMyTemplateObjectModel Size " + String.valueOf(listOfTimetableMyTemplateObjectModel.size()));
                    }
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
            if (databaseType > 0) {
                if (listOfTimetableMyUpcomingObjectModel != null) {
                    int listSizeMain = listOfTimetableMyUpcomingObjectModel.size();
                    Log.d(TAG, "listOfTimetableMyUpcomingObjectModel listSize " + String.valueOf(listSizeMain));
                    if (listSizeMain > 0) {
                        numberOfHeaders = listSizeMain;
                        for (int i = 0; i < numberOfHeaders; i++) {
                            timetableMyTimetableExpandableHeaderItem = new TimetableMyTimetableExpandableHeaderItem("EH" + i);
                            int isHoliday = listOfTimetableMyUpcomingObjectModel.get(i).getIsHoliday();
                            if (isHoliday > 0) {
                                timetableMyTimetableExpandableHeaderItem.setTimetableMyHeaderType(listOfTimetableMyUpcomingObjectModel.get(i).getHeaderName() + " is a holiday");
                                int holidayId = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayId();
                                String holidayTitle = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayTitle();
                                String holidayDescription = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayDescription();
                                int holidayHasImage = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayHasImage();
                                String holidayImageLink = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayImageLink();
                                String holidayFrom = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayFrom();
                                String holidayTo = listOfTimetableMyUpcomingObjectModel.get(i).getHolidayTo();

                                timetableMyTimetableSubItem = new TimetableMyTimetableSubItem(timetableMyTimetableExpandableHeaderItem.getId() + "-SB" + 0);
                                timetableMyTimetableSubItem.setNoLecturesFound(false);
                                timetableMyTimetableSubItem.setRootLayout(View.VISIBLE);
                                timetableMyTimetableSubItem.setIsHoliday(isHoliday);
                                timetableMyTimetableSubItem.setHolidayId(holidayId);
                                timetableMyTimetableSubItem.setHolidayTitle(holidayTitle);
                                timetableMyTimetableSubItem.setHolidayDescription(holidayDescription);
                                timetableMyTimetableSubItem.setHolidayHasImage(holidayHasImage);
                                timetableMyTimetableSubItem.setHolidayImageLink(holidayImageLink);
                                timetableMyTimetableSubItem.setHolidayFrom(holidayFrom);
                                timetableMyTimetableSubItem.setHolidayTo(holidayTo);
                                timetableMyTimetableSubItem.setTimetableMyHeaderType(listOfTimetableMyUpcomingObjectModel.get(i).getHeaderName());
                                timetableMyTimetableSubItem.setHeader(timetableMyTimetableExpandableHeaderItem);
                                timetableMyTimetableExpandableHeaderItem.addTimetableMySubItem(timetableMyTimetableSubItem);
                            } else {
                                listOfTimetableMyTimetableUpcomingLecturesModel = listOfTimetableMyUpcomingObjectModel.get(i).getListOfTimetableMyTimetableLecturesModel();
                                int listSize = listOfTimetableMyTimetableUpcomingLecturesModel.size();
                                if (listSize > 0) {
                                    timetableMyTimetableExpandableHeaderItem.setTimetableMyHeaderType(listOfTimetableMyUpcomingObjectModel.get(i).getHeaderName());
                                    for (int j = 0; j < listSize; j++) {
                                        timetableStudentMyUpcomingLecturesModel = listOfTimetableMyTimetableUpcomingLecturesModel.get(j);
                                        timetableMyTimetableSubItem = new TimetableMyTimetableSubItem(timetableMyTimetableExpandableHeaderItem.getId() + "-SB" + j);
                                        timetableMyTimetableSubItem.setNoLecturesFound(false);
                                        timetableMyTimetableSubItem.setRootLayout(View.VISIBLE);
                                        timetableMyTimetableSubItem.setTimetableDailyId(timetableStudentMyUpcomingLecturesModel.getTimetableDailyId());

                                        timetableMyTimetableSubItem.setTeacherName(timetableStudentMyUpcomingLecturesModel.getTeacherName());
                                        timetableMyTimetableSubItem.setTeacherHasImage(timetableStudentMyUpcomingLecturesModel.getTeacherHasImage());
                                        timetableMyTimetableSubItem.setTeacherImageLink(timetableStudentMyUpcomingLecturesModel.getTeacherImageLink());
                                        timetableMyTimetableSubItem.setTeacherAbb(timetableStudentMyUpcomingLecturesModel.getTeacherAbb());

                                        timetableMyTimetableSubItem.setSubjectTitle(timetableStudentMyUpcomingLecturesModel.getSubjectTitle());
                                        timetableMyTimetableSubItem.setSubjectHasImage(timetableStudentMyUpcomingLecturesModel.getSubjectHasImage());
                                        timetableMyTimetableSubItem.setSubjectImageLink(timetableStudentMyUpcomingLecturesModel.getSubjectImageLink());
                                        timetableMyTimetableSubItem.setSubjectAbb(timetableStudentMyUpcomingLecturesModel.getSubjectAbb());

                                        timetableMyTimetableSubItem.setIsBreak(timetableStudentMyUpcomingLecturesModel.getIsBreak());
                                        timetableMyTimetableSubItem.setStartTime(timetableStudentMyUpcomingLecturesModel.getStartTime());
                                        timetableMyTimetableSubItem.setEndTime(timetableStudentMyUpcomingLecturesModel.getEndTime());
                                        timetableMyTimetableSubItem.setLectureNumber(timetableStudentMyUpcomingLecturesModel.getLectureNumber());
                                        timetableMyTimetableSubItem.setLectureState(timetableStudentMyUpcomingLecturesModel.getLectureState());

                                        timetableMyTimetableSubItem.setChapterSelected(timetableStudentMyUpcomingLecturesModel.getChapterSelected());
                                        timetableMyTimetableSubItem.setChapterTitle(timetableStudentMyUpcomingLecturesModel.getChapterTitle());
                                        timetableMyTimetableSubItem.setChapterNumber(timetableStudentMyUpcomingLecturesModel.getChapterNumber());

                                        timetableMyTimetableSubItem.setIsToday(timetableStudentMyUpcomingLecturesModel.getIsToday());
                                        timetableMyTimetableSubItem.setSessionCreated(timetableStudentMyUpcomingLecturesModel.getSessionCreated());
                                        timetableMyTimetableSubItem.setLectureSessionId(timetableStudentMyUpcomingLecturesModel.getLectureSessionId());
                                        timetableMyTimetableSubItem.setSessionTitle(timetableStudentMyUpcomingLecturesModel.getSessionTitle());
                                        timetableMyTimetableSubItem.setClassRoomSelected(timetableStudentMyUpcomingLecturesModel.getClassRoomSelected());
                                        timetableMyTimetableSubItem.setClassRoomTitle(timetableStudentMyUpcomingLecturesModel.getClassRoomTitle());
                                        timetableMyTimetableSubItem.setClassRoomHasImage(timetableStudentMyUpcomingLecturesModel.getClassRoomHasImage());
                                        timetableMyTimetableSubItem.setClassRoomImageLink(timetableStudentMyUpcomingLecturesModel.getClassRoomImageLink());
                                        timetableMyTimetableSubItem.setClassRoomAbb(timetableStudentMyUpcomingLecturesModel.getClassRoomAbb());

                                        timetableMyTimetableSubItem.setTimetableMyHeaderType(listOfTimetableMyUpcomingObjectModel.get(i).getHeaderName());
                                        timetableMyTimetableSubItem.setHeader(timetableMyTimetableExpandableHeaderItem);
                                        timetableMyTimetableExpandableHeaderItem.addTimetableMySubItem(timetableMyTimetableSubItem);
                                    }
                                } else {
                                    timetableMyTimetableExpandableHeaderItem.setTimetableMyHeaderType(listOfTimetableMyUpcomingObjectModel.get(i).getHeaderName());
                                    timetableMyTimetableSubItem = new TimetableMyTimetableSubItem(timetableMyTimetableExpandableHeaderItem.getId() + "-SB" + 0);
                                    timetableMyTimetableSubItem.setRootLayout(View.VISIBLE);
                                    timetableMyTimetableSubItem.setNoLecturesFound(true);
                                    timetableMyTimetableSubItem.setHeader(timetableMyTimetableExpandableHeaderItem);
                                    timetableMyTimetableExpandableHeaderItem.addTimetableMySubItem(timetableMyTimetableSubItem);
                                }
                            }
                            mItems.add(timetableMyTimetableExpandableHeaderItem);
                            
                        }

                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    } else {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No upcoming lectures found.");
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
                        if (!usingSavedResponse) {
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct, databaseType,
                                    swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                            Log.d(TAG, "Error " + errorMessage);
                        } else {
                            setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                                    APP_NAME + "'s server. Please try again", "warning");
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                        }
                    }
                }
            } else {
                if (listOfTimetableMyTemplateObjectModel != null) {
                    int listSizeMain = listOfTimetableMyTemplateObjectModel.size();
                    Log.d(TAG, "listOfTimetableMyTemplateObjectModel listSize " + String.valueOf(listSizeMain));
                    if (listSizeMain > 0) {
                        numberOfHeaders = listSizeMain;
                        for (int i = 0; i < numberOfHeaders; i++) {
                            timetableMyTimetableExpandableHeaderItem = new TimetableMyTimetableExpandableHeaderItem("EH" + i);
                            listOfTimetableMyTimetableTemplateLecturesModel = listOfTimetableMyTemplateObjectModel.get(i).getListOfTimetableMyTimetableLecturesModel();
                            int listSize = listOfTimetableMyTimetableTemplateLecturesModel.size();
                            if (listSize > 0) {
                                timetableMyTimetableExpandableHeaderItem.setTimetableMyHeaderType(listOfTimetableMyTemplateObjectModel.get(i).getHeaderName());
                                for (int j = 0; j < listSize; j++) {
                                    timetableMyTimetableTemplateLecturesModel = listOfTimetableMyTimetableTemplateLecturesModel.get(j);
                                    timetableMyTimetableSubItem = new TimetableMyTimetableSubItem(timetableMyTimetableExpandableHeaderItem.getId() + "-SB" + j);
                                    timetableMyTimetableSubItem.setRootLayout(View.VISIBLE);
                                    timetableMyTimetableSubItem.setNoLecturesFound(false);
                                    timetableMyTimetableSubItem.setTimetableDailyId(timetableMyTimetableTemplateLecturesModel.getTimetableDailyId());

                                    timetableMyTimetableSubItem.setTeacherName(timetableMyTimetableTemplateLecturesModel.getTeacherName());
                                    timetableMyTimetableSubItem.setTeacherHasImage(timetableMyTimetableTemplateLecturesModel.getTeacherHasImage());
                                    timetableMyTimetableSubItem.setTeacherImageLink(timetableMyTimetableTemplateLecturesModel.getTeacherImageLink());
                                    timetableMyTimetableSubItem.setTeacherAbb(timetableMyTimetableTemplateLecturesModel.getTeacherAbb());

                                    timetableMyTimetableSubItem.setSubjectTitle(timetableMyTimetableTemplateLecturesModel.getSubjectTitle());
                                    timetableMyTimetableSubItem.setSubjectHasImage(timetableMyTimetableTemplateLecturesModel.getSubjectHasImage());
                                    timetableMyTimetableSubItem.setSubjectImageLink(timetableMyTimetableTemplateLecturesModel.getSubjectImageLink());
                                    timetableMyTimetableSubItem.setSubjectAbb(timetableMyTimetableTemplateLecturesModel.getSubjectAbb());

                                    timetableMyTimetableSubItem.setIsBreak(timetableMyTimetableTemplateLecturesModel.getIsBreak());
                                    timetableMyTimetableSubItem.setStartTime(timetableMyTimetableTemplateLecturesModel.getStartTime());
                                    timetableMyTimetableSubItem.setEndTime(timetableMyTimetableTemplateLecturesModel.getEndTime());
                                    timetableMyTimetableSubItem.setLectureNumber(timetableMyTimetableTemplateLecturesModel.getLectureNumber());
                                    timetableMyTimetableSubItem.setLectureState(timetableMyTimetableTemplateLecturesModel.getLectureState());

                                    timetableMyTimetableSubItem.setChapterSelected(timetableMyTimetableTemplateLecturesModel.getChapterSelected());
                                    timetableMyTimetableSubItem.setChapterTitle(timetableMyTimetableTemplateLecturesModel.getChapterTitle());
                                    timetableMyTimetableSubItem.setChapterNumber(timetableMyTimetableTemplateLecturesModel.getChapterNumber());

                                    timetableMyTimetableSubItem.setIsToday(timetableMyTimetableTemplateLecturesModel.getIsToday());
                                    timetableMyTimetableSubItem.setSessionCreated(timetableMyTimetableTemplateLecturesModel.getSessionCreated());
                                    timetableMyTimetableSubItem.setLectureSessionId(timetableMyTimetableTemplateLecturesModel.getLectureSessionId());
                                    timetableMyTimetableSubItem.setSessionTitle(timetableMyTimetableTemplateLecturesModel.getSessionTitle());
                                    timetableMyTimetableSubItem.setClassRoomSelected(timetableMyTimetableTemplateLecturesModel.getClassRoomSelected());
                                    timetableMyTimetableSubItem.setClassRoomTitle(timetableMyTimetableTemplateLecturesModel.getClassRoomTitle());
                                    timetableMyTimetableSubItem.setClassRoomHasImage(timetableMyTimetableTemplateLecturesModel.getClassRoomHasImage());
                                    timetableMyTimetableSubItem.setClassRoomImageLink(timetableMyTimetableTemplateLecturesModel.getClassRoomImageLink());
                                    timetableMyTimetableSubItem.setClassRoomAbb(timetableMyTimetableTemplateLecturesModel.getClassRoomAbb());

                                    timetableMyTimetableSubItem.setTimetableMyHeaderType(listOfTimetableMyTemplateObjectModel.get(i).getHeaderName());
                                    timetableMyTimetableSubItem.setHeader(timetableMyTimetableExpandableHeaderItem);
                                    timetableMyTimetableExpandableHeaderItem.addTimetableMySubItem(timetableMyTimetableSubItem);
                                }
                            } else {
                                timetableMyTimetableExpandableHeaderItem.setTimetableMyHeaderType(listOfTimetableMyTemplateObjectModel.get(i).getHeaderName());
                                timetableMyTimetableSubItem = new TimetableMyTimetableSubItem(timetableMyTimetableExpandableHeaderItem.getId() + "-SB" + 0);
                                timetableMyTimetableSubItem.setRootLayout(View.VISIBLE);
                                timetableMyTimetableSubItem.setNoLecturesFound(true);
                                timetableMyTimetableSubItem.setHeader(timetableMyTimetableExpandableHeaderItem);
                                timetableMyTimetableExpandableHeaderItem.addTimetableMySubItem(timetableMyTimetableSubItem);
                            }
                            mItems.add(timetableMyTimetableExpandableHeaderItem);
                        }
                        
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    } else {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No lectures found.");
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
                        if (!usingSavedResponse) {
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct, databaseType,
                                    swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                            Log.d(TAG, "Error " + errorMessage);
                        } else {
                            setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                                    APP_NAME + "'s server. Please try again", "warning");
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                        }
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct, databaseType,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                Log.d(TAG, "Error " + errorMessage);
            } else {
                setSnackbar(coordinatorLayout, "There was a problem communicating with " +
                        APP_NAME + "'s server. Please try again", "warning");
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
                                   int databaseType,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey;
        if (databaseType > 0) {
            tempKey = key_1 + "_" + String.valueOf(databaseType);
        } else {
            tempKey = key_2 + "_" + String.valueOf(databaseType);
        }
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    databaseType, true);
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
