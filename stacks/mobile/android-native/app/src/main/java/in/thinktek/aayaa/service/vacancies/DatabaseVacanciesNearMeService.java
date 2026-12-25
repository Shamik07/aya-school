package in.thinktek.aayaa.service.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_ID;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_YEAR_ID;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.STREAM_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_LIST_OF_VACANCIES;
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
import in.thinktek.aayaa.model.lists.vacancy.VacanciesNearMeModel;
import in.thinktek.aayaa.model.lists.vacancy.VacanciesNearMeObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.vacancies.VacanciesNearMeExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.vacancies.VacanciesNearMeSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseVacanciesNearMeService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseVacanciesNearMeService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonVacanciesNearMe" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + VACANCY_LIST_OF_VACANCIES;
    private static String url = URL_API + VACANCY_LIST_OF_VACANCIES;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static VacanciesNearMeObjectModel vacanciesNearMeObjectModel;
    private List<VacanciesNearMeModel> listOfVacanciesNearMeModel;
    private VacanciesNearMeModel vacanciesNearMeModel;
    private VacanciesNearMeSubItem vacanciesNearMeSubItem;
    private VacanciesNearMeExpandableHeaderItem vacanciesNearMeExpandableHeaderItem;
    private int updateFrequency = 300000; // 5 mins
    private boolean showSavedDataMessage = false;

    //Database original items (used as cache)
    public DatabaseVacanciesNearMeService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context){
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        final String vacancyType = "all_nearest";
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        String tempKey = key +"_"+ vacancyType +"_"+ String.valueOf(STREAM_ID) +"_"
                                + String.valueOf(COURSE_ID) +"_"+ String.valueOf(GUEST_SCHOOL_ID);
                        vacanciesNearMeObjectModel = mGson.fromJson(response, VacanciesNearMeObjectModel.class);
                        error = vacanciesNearMeObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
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

                    params.put("user_lat", String.valueOf(USER_LAT));
                    params.put("user_long", String.valueOf(USER_LON));

                    params.put("course_year_id", String.valueOf(COURSE_YEAR_ID));
                    params.put("stream_id", String.valueOf(STREAM_ID));
                    params.put("course_id", String.valueOf(COURSE_ID));

                    params.put("type", vacancyType);
                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                    Log.d(TAG, "user_long " + String.valueOf(USER_LON));

                    Log.d(TAG, "course_year_id " + String.valueOf(COURSE_YEAR_ID));
                    Log.d(TAG, "stream_id " + String.valueOf(STREAM_ID));
                    Log.d(TAG, "course_id " + String.valueOf(COURSE_ID));

                    Log.d(TAG, "type " + vacancyType);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });

            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        String tempKey = key +"_"+ vacancyType +"_"+ String.valueOf(STREAM_ID) +"_"
                                + String.valueOf(COURSE_ID) +"_"+ String.valueOf(GUEST_SCHOOL_ID);
                        vacanciesNearMeObjectModel = mGson.fromJson(response, VacanciesNearMeObjectModel.class);
                        error = vacanciesNearMeObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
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

                    params.put("user_lat", String.valueOf(USER_LAT));
                    params.put("user_long", String.valueOf(USER_LON));

                    params.put("course_year_id", String.valueOf(COURSE_YEAR_ID));
                    params.put("stream_id", String.valueOf(STREAM_ID));
                    params.put("course_id", String.valueOf(COURSE_ID));

                    params.put("type", vacancyType);
                    params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                    Log.d(TAG, "user_long " + String.valueOf(USER_LON));

                    Log.d(TAG, "course_year_id " + String.valueOf(COURSE_YEAR_ID));
                    Log.d(TAG, "stream_id " + String.valueOf(STREAM_ID));
                    Log.d(TAG, "course_id " + String.valueOf(COURSE_ID));

                    Log.d(TAG, "type " + vacancyType);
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
     * List of expandable items (headers/sections) with SubItems with Header attached. GuestVacanciesAdapter guestVacanciesAdapter
     */
    public void createVacanciesNearMeDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                              final Boolean updateDatabase,
                                              final Context context,
                                              final AppFlexibleAdapter appFlexibleAdapter,
                                              final View coordinatorLayout,
                                              final TextView textViewInstruct,
                                              final ImageView imageViewInstruct,
                                              Boolean isOnline,
                                              final String vacancyType,
                                              final AVLoadingIndicatorView avLoadingIndicatorView) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key +"_"+ vacancyType +"_"+ String.valueOf(STREAM_ID) +"_"
                + String.valueOf(COURSE_ID) +"_"+ String.valueOf(GUEST_SCHOOL_ID);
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
                    isOnline, vacancyType);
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
                            isOnline, vacancyType);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, vacancyType,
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
                        imageViewInstruct, textViewInstruct, vacancyType, swipeRefreshLayout,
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
                                final String vacancyType) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,vacancyType,false);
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
                                    imageViewInstruct, textViewInstruct, vacancyType, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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

                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_long", String.valueOf(USER_LON));

                        params.put("course_year_id", String.valueOf(COURSE_YEAR_ID));
                        params.put("stream_id", String.valueOf(STREAM_ID));
                        params.put("course_id", String.valueOf(COURSE_ID));

                        params.put("type", vacancyType);
                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Log.d(TAG, "user_long " + String.valueOf(USER_LON));

                        Log.d(TAG, "course_year_id " + String.valueOf(COURSE_YEAR_ID));
                        Log.d(TAG, "stream_id " + String.valueOf(STREAM_ID));
                        Log.d(TAG, "course_id " + String.valueOf(COURSE_ID));

                        Log.d(TAG, "type " + vacancyType);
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
                                coordinatorLayout, appFlexibleAdapter, vacancyType,false);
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
                                    imageViewInstruct, textViewInstruct, vacancyType, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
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

                        params.put("user_lat", String.valueOf(USER_LAT));
                        params.put("user_long", String.valueOf(USER_LON));

                        params.put("course_year_id", String.valueOf(COURSE_YEAR_ID));
                        params.put("stream_id", String.valueOf(STREAM_ID));
                        params.put("course_id", String.valueOf(COURSE_ID));

                        params.put("type", vacancyType);
                        params.put("guest_school_id", String.valueOf(GUEST_SCHOOL_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "user_lat " + String.valueOf(USER_LAT));
                        Log.d(TAG, "user_long " + String.valueOf(USER_LON));

                        Log.d(TAG, "course_year_id " + String.valueOf(COURSE_YEAR_ID));
                        Log.d(TAG, "stream_id " + String.valueOf(STREAM_ID));
                        Log.d(TAG, "course_id " + String.valueOf(COURSE_ID));

                        Log.d(TAG, "type " + vacancyType);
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
                
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                /// Backup Cached Use SavedPreference JSON ///
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct, vacancyType,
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
                                String vacancyType,
                                boolean usingSavedResponse) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if(!usingSavedResponse){
                String tempKey = key +"_"+ vacancyType +"_"+ String.valueOf(STREAM_ID) +"_"
                        + String.valueOf(COURSE_ID) +"_"+ String.valueOf(GUEST_SCHOOL_ID);
                General.saveResponse(response, tempKey, context);

                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            vacanciesNearMeObjectModel = mGson.fromJson(response, VacanciesNearMeObjectModel.class);
            error = vacanciesNearMeObjectModel.isError();
            errorMessage = vacanciesNearMeObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (vacanciesNearMeObjectModel != null) {
                Log.d(TAG, "JSON vacanciesNearMeObjectModel Response " + String.valueOf(response));

                if (listOfVacanciesNearMeModel != null) {
                    listOfVacanciesNearMeModel.clear();
                }

                listOfVacanciesNearMeModel = vacanciesNearMeObjectModel.getListOfVacanciesNearMeModel();
                if (listOfVacanciesNearMeModel != null) {
                    Log.d(TAG, "JSON listOfVacanciesNearMeModel Response " + String.valueOf(listOfVacanciesNearMeModel));
                    Log.d(TAG, "JSON listOfVacanciesNearMeModel Size " + String.valueOf(listOfVacanciesNearMeModel.size()));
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
            if (listOfVacanciesNearMeModel != null) {
                int listSize = listOfVacanciesNearMeModel.size();
                Log.d(TAG, "listOfVacanciesNearMeModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 0; i < listSize; i++) {
                        vacanciesNearMeExpandableHeaderItem = new VacanciesNearMeExpandableHeaderItem("EH" + i);
                        vacanciesNearMeModel = listOfVacanciesNearMeModel.get(i);
                        vacanciesNearMeExpandableHeaderItem.setVacancyHeaderType(vacanciesNearMeModel.getVacancyTitle());
                        vacanciesNearMeSubItem = new VacanciesNearMeSubItem(vacanciesNearMeExpandableHeaderItem.getId() + "-SB" + i);
                        vacanciesNearMeSubItem.setRootLayout(View.VISIBLE);
                        vacanciesNearMeSubItem.setVacancyId(vacanciesNearMeModel.getVacancyId());
                        vacanciesNearMeSubItem.setVacancyCreatedByName(vacanciesNearMeModel.getVacancyCreatedByName());
                        vacanciesNearMeSubItem.setVacancyCreatedByAbb(vacanciesNearMeModel.getVacancyCreatedByAbb());
                        vacanciesNearMeSubItem.setVacancyCreatedByHasImage(vacanciesNearMeModel.getVacancyCreatedByHasImage());
                        vacanciesNearMeSubItem.setVacancyCreatedByImageLink(vacanciesNearMeModel.getVacancyCreatedByImageLink());
                        vacanciesNearMeSubItem.setVacancyCircleColor(vacanciesNearMeModel.getVacancyCircleColor());
                        vacanciesNearMeSubItem.setVacancyTitle(vacanciesNearMeModel.getVacancyTitle());
                        vacanciesNearMeSubItem.setVacancyDescription(vacanciesNearMeModel.getVacancyDescription());
                        vacanciesNearMeSubItem.setVacancyStreamCourseYearTag(vacanciesNearMeModel.getVacancyStreamCourseYearTag());
                        vacanciesNearMeSubItem.setVacancySubjectTitle(vacanciesNearMeModel.getVacancySubjectTitle());
                        vacanciesNearMeSubItem.setVacancySalaryTag(vacanciesNearMeModel.getVacancySalaryTag());
                        vacanciesNearMeSubItem.setVacancyExpTag(vacanciesNearMeModel.getVacancyExpTag());
                        vacanciesNearMeSubItem.setVacancyTimeTag(vacanciesNearMeModel.getVacancyTimeTag());
                        vacanciesNearMeSubItem.setVacancyNumberOfHours(vacanciesNearMeModel.getVacancyNumberOfHours());
                        vacanciesNearMeSubItem.setVacancyHasImage(vacanciesNearMeModel.getVacancyHasImage());
                        vacanciesNearMeSubItem.setVacancyImageLink(vacanciesNearMeModel.getVacancyImageLink());
                        vacanciesNearMeSubItem.setVacancyLatitude(vacanciesNearMeModel.getVacancyLatitude());
                        vacanciesNearMeSubItem.setVacancyLongitude(vacanciesNearMeModel.getVacancyLongitude());
                        vacanciesNearMeSubItem.setDistance(vacanciesNearMeModel.getDistance());
                        vacanciesNearMeSubItem.setVacancyNumberOfApplicants(vacanciesNearMeModel.getVacancyNumberOfApplicants());
                        vacanciesNearMeSubItem.setVacancyDateCreated(vacanciesNearMeModel.getVacancyDateCreated());
                        vacanciesNearMeSubItem.setHasAppliedToTheVacancy(vacanciesNearMeModel.getHasAppliedToTheVacancy());
                        vacanciesNearMeSubItem.setVacancyAddress(vacanciesNearMeModel.getVacancyAddress());
                        vacanciesNearMeSubItem.setIsCreator(vacanciesNearMeModel.getIsCreator());
                        vacanciesNearMeSubItem.setHeader(vacanciesNearMeExpandableHeaderItem);
                        vacanciesNearMeExpandableHeaderItem.addVacanciesNearMeSubItem(vacanciesNearMeSubItem);
                        mItems.add(vacanciesNearMeExpandableHeaderItem);
                        
                    }

                    if(mItems.size() == 0){
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if(vacancyType.equalsIgnoreCase("school")){
                            textViewInstruct.setText("No vacancies in the institute right now.");
                        }else{
                            textViewInstruct.setText("No vacancies found near you.");
                        }
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }else{
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);

                        appFlexibleAdapter.updateDataSet(mItems, true);
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(vacancyType.equalsIgnoreCase("school")){
                        textViewInstruct.setText("No vacancies in the institute right now.");
                    }else{
                        textViewInstruct.setText("No vacancies found near you.");
                    }
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }
            }else{
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct, vacancyType, swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
                    Log.d(TAG, "errorMessage " + errorMessage);
                }
            }
        } else {
            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                    context, imageViewInstruct, textViewInstruct, vacancyType,
                    swipeRefreshLayout, updateDatabase, avLoadingIndicatorView);
            Log.d(TAG, "Error " + errorMessage);
        }
    }

    public void usingSavedResponse(AppFlexibleAdapter appFlexibleAdapter,
                                   View coordinatorLayout,
                                   Context context,
                                   ImageView imageViewInstruct,
                                   TextView textViewInstruct,
                                   String vacancyType,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView){

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key +"_"+ vacancyType +"_"+ String.valueOf(STREAM_ID) +"_"
                + String.valueOf(COURSE_ID) +"_"+ String.valueOf(GUEST_SCHOOL_ID);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    vacancyType,true);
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
