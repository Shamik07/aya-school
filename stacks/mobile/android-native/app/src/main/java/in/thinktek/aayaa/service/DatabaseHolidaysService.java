package in.thinktek.aayaa.service;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.HOLIDAY_LIST_OF_HOLIDAYS;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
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
import in.thinktek.aayaa.model.lists.holidays.HolidaysModel;
import in.thinktek.aayaa.model.lists.holidays.HolidaysObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.desk.HolidayExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.desk.HolidaySubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseHolidaysService {
    private static SharedPreferences sharedPreferences;
    private static String holidayType;
    public static final String TAG = DatabaseHolidaysService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonHoliday" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + HOLIDAY_LIST_OF_HOLIDAYS;
    private static String url = URL_API + HOLIDAY_LIST_OF_HOLIDAYS;
    private static HolidaysObjectModel holidaysObjectModel;
    private List<HolidaysModel> listOfHolidaysModel;
    private HolidaysModel holidaysModel;
    private HolidayExpandableHeaderItem holidayExpandableHeaderItem;
    private HolidaySubItem holidaySubItem;
    private int numberOfHeaders = 2;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;

    //Database original items (used as cache)
    public DatabaseHolidaysService() {
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createHolidayDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                      final int position,
                                      final Boolean updateDatabase,
                                      final Context context,
                                      final AppFlexibleAdapter appFlexibleAdapter,
                                      final View coordinatorLayout,
                                      final TextView textViewInstruct,
                                      final ImageView imageViewInstruct,
                                      Boolean isOnline,
                                      final AVLoadingIndicatorView avLoadingIndicatorView,
                                      final int showRegular) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        switch(position){
            case 0:{
                holidayType = "all";
            }break;

            case 1:{
                holidayType = "school";
            }break;

            case 2:{
                holidayType = "class";
            }break;

            case 3:{
                holidayType = "division";
            }break;

            case 4:{
                holidayType = "students";
            }break;

            case 5:{
                holidayType = "teachers";
            }break;

            case 6:{
                holidayType = "staff";
            }break;

            case 7:{
                holidayType = "individual";
            }break;

            case 8:{
                holidayType = "my";
            }break;
        }

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key + "_" + holidayType+"_"+String.valueOf(showRegular);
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
                    isOnline, holidayType,showRegular);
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
                            isOnline, holidayType,showRegular);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct, holidayType,
                            swipeRefreshLayout,updateDatabase,avLoadingIndicatorView,showRegular);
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
                        imageViewInstruct, textViewInstruct, holidayType, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,showRegular);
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
                                final String holidayType,
                                final int showRegular) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,holidayType,false,
                                showRegular);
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
                                    imageViewInstruct, textViewInstruct, holidayType, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,showRegular);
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

                        params.put("type", holidayType);
                        params.put("show_regular", String.valueOf(showRegular));
                        Log.d(TAG, "type " + holidayType);
                        Log.d(TAG, "show_regular " + String.valueOf(showRegular));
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
                                coordinatorLayout, appFlexibleAdapter, holidayType,
                                false,showRegular);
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
                                    imageViewInstruct, textViewInstruct, holidayType, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,showRegular);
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

                        params.put("type", holidayType);
                        params.put("show_regular", String.valueOf(showRegular));
                        Log.d(TAG, "type " + holidayType);
                        Log.d(TAG, "show_regular " + String.valueOf(showRegular));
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
                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "
                                +String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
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
                        context, imageViewInstruct, textViewInstruct, holidayType,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        showRegular);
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
                                String holidayType,
                                boolean usingSavedResponse,
                                int showRegular) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            holidaysObjectModel = mGson.fromJson(response, HolidaysObjectModel.class);
            error = holidaysObjectModel.isError();
            errorMessage = holidaysObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key + "_" + holidayType+"_"+String.valueOf(showRegular);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            if (holidaysObjectModel != null) {
                Log.d(TAG, "JSON EmployeePerformanceReviewsMonthsObjectModel Response " + String.valueOf(response));
                listOfHolidaysModel = holidaysObjectModel.getHolidaysModel();

                if(listOfHolidaysModel != null){
                    Log.d(TAG, "JSON ListOfHolidaysModel Response " + String.valueOf(listOfHolidaysModel));
                    Log.d(TAG, "JSON ListOfHolidaysModel Size " + String.valueOf(listOfHolidaysModel.size()));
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
            if (listOfHolidaysModel != null) {
                int listSize = listOfHolidaysModel.size();
                Log.d(TAG, "listOfHolidaysModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                holidayExpandableHeaderItem = new HolidayExpandableHeaderItem("EH" + i);
                                int iteratorOne = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        holidaysModel = listOfHolidaysModel.get(j);
                                        if (holidaysModel.getHolidayDone() == 0) {
                                            holidaySubItem = new HolidaySubItem("SI" + j);
                                            holidaySubItem.setRootLayout(View.VISIBLE);
                                            holidaySubItem.setHolidayId(holidaysModel.getHolidayId());
                                            holidaySubItem.setHolidayTitle(holidaysModel.getHolidayTitle());
                                            holidaySubItem.setHolidayHasImage(holidaysModel.getHolidayHasImage());
                                            holidaySubItem.setHolidayImageLink(holidaysModel.getHolidayImageLink());
                                            holidaySubItem.setHolidayFromDate(holidaysModel.getHolidayFromDate());
                                            holidaySubItem.setHolidayToDate(holidaysModel.getHolidayToDate());
                                            holidaySubItem.setHolidaySentTo(holidaysModel.getHolidaySentTo());
                                            holidaySubItem.setHolidaySentToUserAccountType(holidaysModel.getHolidaySentToUserAccountType());
                                            holidaySubItem.setHolidaySentToUserHasImage(holidaysModel.getHolidaySentToUserHasImage());
                                            holidaySubItem.setHolidaySentToUserImageLink(holidaysModel.getHolidaySentToUserImageLink());
                                            holidaySubItem.setHolidaySentToUserAbb(holidaysModel.getHolidaySentToUserAbb());
                                            holidaySubItem.setHolidayDescription(holidaysModel.getHolidayDescription());
                                            holidaySubItem.setHolidayType(holidayType);
                                            holidaySubItem.setHolidayDone(holidaysModel.getHolidayDone());
                                            holidaySubItem.setHolidayNumberOfDays(holidaysModel.getHolidayNumberOfDays());
                                            holidaySubItem.setHolidayDaysToHoliday(holidaysModel.getHolidayDaysToHoliday());
                                            holidaySubItem.setNoHolidaysFound(false);
                                            holidaySubItem.setHeader(holidayExpandableHeaderItem);
                                            holidayExpandableHeaderItem.addHolidaySubItem(holidaySubItem);
                                            iteratorOne++;
                                        }
                                    }

                                    if (iteratorOne > 0) {
                                        holidayExpandableHeaderItem.setHolidayHeaderType("Upcoming");
                                        mItems.add(holidayExpandableHeaderItem);
                                    }
                            }break;

                            case 2: {
                                holidayExpandableHeaderItem = new HolidayExpandableHeaderItem("EF" + i);
                                int iteratorTwo = 0;
                                    for (int j = 0; j < listSize; j++) {
                                        holidaysModel = listOfHolidaysModel.get(j);
                                        if(holidaysModel.getHolidayDone() > 0){
                                            holidaySubItem = new HolidaySubItem("SI" + j);
                                            holidaySubItem.setRootLayout(View.VISIBLE);
                                            holidaySubItem.setHolidayId(holidaysModel.getHolidayId());
                                            holidaySubItem.setHolidayTitle(holidaysModel.getHolidayTitle());
                                            holidaySubItem.setHolidayHasImage(holidaysModel.getHolidayHasImage());
                                            holidaySubItem.setHolidayImageLink(holidaysModel.getHolidayImageLink());
                                            holidaySubItem.setHolidayFromDate(holidaysModel.getHolidayFromDate());
                                            holidaySubItem.setHolidayToDate(holidaysModel.getHolidayToDate());
                                            holidaySubItem.setHolidaySentTo(holidaysModel.getHolidaySentTo());
                                            holidaySubItem.setHolidaySentToUserAccountType(holidaysModel.getHolidaySentToUserAccountType());
                                            holidaySubItem.setHolidaySentToUserHasImage(holidaysModel.getHolidaySentToUserHasImage());
                                            holidaySubItem.setHolidaySentToUserImageLink(holidaysModel.getHolidaySentToUserImageLink());
                                            holidaySubItem.setHolidaySentToUserAbb(holidaysModel.getHolidaySentToUserAbb());
                                            holidaySubItem.setHolidayDescription(holidaysModel.getHolidayDescription());
                                            holidaySubItem.setHolidayType(holidayType);
                                            holidaySubItem.setHolidayDone(holidaysModel.getHolidayDone());
                                            holidaySubItem.setHolidayNumberOfDays(holidaysModel.getHolidayNumberOfDays());
                                            holidaySubItem.setHolidayDaysToHoliday(holidaysModel.getHolidayDaysToHoliday());
                                            holidaySubItem.setNoHolidaysFound(false);
                                            holidaySubItem.setHeader(holidayExpandableHeaderItem);
                                            holidayExpandableHeaderItem.addHolidaySubItem(holidaySubItem);
                                            iteratorTwo++;
                                        }
                                    }

                                    if(iteratorTwo > 0){
                                        holidayExpandableHeaderItem.setHolidayHeaderType("Previous");
                                        mItems.add(holidayExpandableHeaderItem);
                                    }
                            }break;
                        }
                    }

                    if (mItems.isEmpty()) {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                            textViewInstruct.setText("No holidays found.\n\nPress the + add button to create a new holiday");
                        }else{
                            textViewInstruct.setText("No holidays found.");
                        }
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    } else {
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No holidays found.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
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
                                context, imageViewInstruct, textViewInstruct, holidayType,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                                showRegular);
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
                        context, imageViewInstruct, textViewInstruct, holidayType,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        showRegular);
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
                                   String holidayType,
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   int showRegular){

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = key + "_" + holidayType+"_"+String.valueOf(showRegular);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    holidayType,true,showRegular);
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
