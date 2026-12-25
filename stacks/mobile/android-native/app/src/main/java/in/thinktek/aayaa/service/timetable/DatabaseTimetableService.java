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
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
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
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.model.lists.attendance.HolidaySingleModel;
import in.thinktek.aayaa.model.lists.timetable.list.TimetableTemplateModel;
import in.thinktek.aayaa.model.lists.timetable.list.TimetableTemplateObjectModel;
import in.thinktek.aayaa.model.lists.timetable.list.TimetableUpcomingMainObjectModel;
import in.thinktek.aayaa.model.lists.timetable.list.TimetableUpcomingModel;
import in.thinktek.aayaa.model.lists.timetable.list.TimetableUpcomingObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewHolidayActivity;
import in.thinktek.aayaa.viewholder.timetable.TimetableTemplateSimpleItem;
import in.thinktek.aayaa.viewholder.timetable.TimetableUpcomingSimpleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseTimetableService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseTimetableService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();

    private static String key_1 = "jsonTimetableUpcoming" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" +TIMETABLE_LIST_OF_UPCOMING_TIMETABLE;
    private static String url_1 = URL_API + TIMETABLE_LIST_OF_UPCOMING_TIMETABLE;

    private static String key_2 = "jsonTimetableTemplate" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + TIMETABLE_LIST_OF_TEMPLATE_TIMETABLE;
    private static String url_2 = URL_API + TIMETABLE_LIST_OF_TEMPLATE_TIMETABLE;

    private String url,key;
    private static TimetableTemplateObjectModel timetableTemplateObjectModel;
    private List<TimetableTemplateModel> listTimetableTemplateModel;
    private TimetableTemplateModel timetableTemplateModel;
    private TimetableTemplateSimpleItem timetableTemplateSimpleItem;
    private static TimetableUpcomingMainObjectModel timetableUpcomingMainObjectModel;
    private static TimetableUpcomingObjectModel timetableUpcomingObjectModel;
    private static HolidaySingleModel holidaySingleModel;
    private List<TimetableUpcomingModel> listTimetableUpcomingModel;
    private TimetableUpcomingModel timetableUpcomingModel;
    private TimetableUpcomingSimpleItem timetableUpcomingSimpleItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int updateFrequency = 20000; // 20 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseTimetableService() {
    }

    public void createTimetableDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                        final Boolean updateDatabase,
                                        final Context context,
                                        final AppFlexibleAdapter appFlexibleAdapter,
                                        final View coordinatorLayout,
                                        final TextView textViewInstruct,
                                        final ImageView imageViewInstruct,
                                        Boolean isOnline,
                                        final AVLoadingIndicatorView avLoadingIndicatorView,
                                        final String timetableType,
                                        final String showTimetableFor,
                                        final int position,
                                        final int teacherId,
                                        final int schoolDivId,
                                        final FloatingActionButton fab) {
        Log.d(TAG, "createTimetableDatabase  called");
        Log.d(TAG, "timetableType "+timetableType);
        Log.d(TAG, "showTimetableFor "+showTimetableFor);
        Log.d(TAG, "position "+String.valueOf(position));
        Log.d(TAG, "teacherId "+String.valueOf(teacherId));
        Log.d(TAG, "schoolDivId "+String.valueOf(schoolDivId));

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        if(timetableType.equalsIgnoreCase("upcoming")){
            url = url_1;
            key = key_1;
        }else{
            url = url_2;
            key = key_2;
        }

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key +"_"+ timetableType +"_"+ showTimetableFor + String.valueOf(position) +
                "_" + String.valueOf(teacherId) + "_" + String.valueOf(schoolDivId);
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

        if(lastApiCallTime == 0){
            Log.d(TAG, "lastApiCallTime == 0");
            showSavedDataMessage = false;
            performTheCall(swipeRefreshLayout, textViewInstruct,
                    imageViewInstruct, avLoadingIndicatorView,
                    context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    isOnline,showTimetableFor,teacherId,schoolDivId,
                    position,fab,timetableType);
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
                            isOnline,showTimetableFor,teacherId,schoolDivId,
                            position,fab,timetableType);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                            updateDatabase, avLoadingIndicatorView,timetableType,
                            showTimetableFor,position,teacherId,schoolDivId,fab);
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
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,timetableType,
                        showTimetableFor,position,teacherId,schoolDivId,fab);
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
                                final String showTimetableFor,
                                final int teacherId,
                                final int schoolDivId,
                                final int position,
                                final FloatingActionButton fab,
                                final String timetableType){
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,showTimetableFor,
                                fab,false,timetableType,position,
                                teacherId,schoolDivId);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,timetableType,
                                    showTimetableFor,position,teacherId,schoolDivId,fab);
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

                        params.put("type", showTimetableFor);
                        Log.d(TAG, "type " + showTimetableFor);
                        params.put("teacher_id", String.valueOf(teacherId));
                        Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                        params.put("school_div_id", String.valueOf(schoolDivId));
                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                        params.put("day_number", String.valueOf(position));
                        Log.d(TAG, "day_number " + String.valueOf(position));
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
                        }else{
                            setSnackbar(coordinatorLayout,"Retying.. Attempt number "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                                coordinatorLayout, appFlexibleAdapter,showTimetableFor,
                                fab,false,timetableType,position,
                                teacherId,schoolDivId);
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
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,timetableType,
                                    showTimetableFor,position,teacherId,schoolDivId,fab);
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

                        params.put("type", showTimetableFor);
                        Log.d(TAG, "type " + showTimetableFor);
                        params.put("teacher_id", String.valueOf(teacherId));
                        Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                        params.put("school_div_id", String.valueOf(schoolDivId));
                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                        params.put("day_number", String.valueOf(position));
                        Log.d(TAG, "day_number " + String.valueOf(position));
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
                        }else{
                            setSnackbar(coordinatorLayout,"Retying.. Attempt number "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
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
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,timetableType,
                        showTimetableFor,position,teacherId,schoolDivId,fab);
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
                                String showTimetableFor,
                                FloatingActionButton fab,
                                boolean usingSavedResponse,
                                String timetableType,
                                int position,
                                int teacherId,
                                int schoolDivId) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if(timetableType.equalsIgnoreCase("upcoming")){
            if (!response.isEmpty()) {
                if(!usingSavedResponse){
                    String tempKey = key +"_"+ timetableType +"_"+ showTimetableFor + String.valueOf(position) +
                            "_" + String.valueOf(teacherId) + "_" + String.valueOf(schoolDivId);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }

                textViewInstruct.setVisibility(View.GONE);
                mItems.clear();

                timetableUpcomingMainObjectModel = mGson.fromJson(response, TimetableUpcomingMainObjectModel.class);
                timetableUpcomingObjectModel = timetableUpcomingMainObjectModel.getTimetableUpcomingObjectModel();
                error = timetableUpcomingMainObjectModel.isError();
                errorMessage = timetableUpcomingMainObjectModel.getErrorMessage();

                if (error == null) {
                    error = true;
                }

                if (timetableUpcomingObjectModel != null) {
                    Log.d(TAG, "JSON timetableUpcomingObjectModel Response " + String.valueOf(response));

                    listTimetableUpcomingModel = timetableUpcomingObjectModel.getListOfTimetableUpcomingModel();
                    if (listTimetableUpcomingModel != null) {
                        Log.d(TAG, "JSON listTimetableUpcomingModel Response " + String.valueOf(listTimetableUpcomingModel));
                        Log.d(TAG, "JSON listTimetableUpcomingModel Size " + String.valueOf(listTimetableUpcomingModel.size()));
                    }

                    holidaySingleModel = timetableUpcomingObjectModel.getHolidaySingleModel();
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
                if(listTimetableUpcomingModel != null){
                    int listSize = listTimetableUpcomingModel.size();
                    Log.d(TAG, "listOfApiLogModel listSize " + String.valueOf(listSize));
                    if (listSize > 0) {
                        int iterator = 0;
                        for (int j = 0; j < listSize; j++) {
                            timetableUpcomingModel = listTimetableUpcomingModel.get(j);
                            timetableUpcomingSimpleItem = new TimetableUpcomingSimpleItem("SI"+ j);
                            timetableUpcomingSimpleItem.setRootLayout(View.VISIBLE);
                            timetableUpcomingSimpleItem.setTimetableDailyId(timetableUpcomingModel.getTimetableDailyId());
                            timetableUpcomingSimpleItem.setSubjectTitle(timetableUpcomingModel.getSubjectTitle());
                            timetableUpcomingSimpleItem.setSubjectAbb(timetableUpcomingModel.getSubjectAbb());
                            timetableUpcomingSimpleItem.setTeacherName(timetableUpcomingModel.getTeacherName());
                            timetableUpcomingSimpleItem.setTeacherAbb(timetableUpcomingModel.getTeacherAbb());
                            timetableUpcomingSimpleItem.setTeacherHasImage(timetableUpcomingModel.getTeacherHasImage());
                            timetableUpcomingSimpleItem.setTeacherImageLink(timetableUpcomingModel.getTeacherImageLink());
                            timetableUpcomingSimpleItem.setDivisionName(timetableUpcomingModel.getDivisionName());
                            timetableUpcomingSimpleItem.setDivisionAbb(timetableUpcomingModel.getDivisionAbb());
                            timetableUpcomingSimpleItem.setDivisionHasImage(timetableUpcomingModel.getDivisionHasImage());
                            timetableUpcomingSimpleItem.setDivisionImageLink(timetableUpcomingModel.getDivisionImageLink());
                            timetableUpcomingSimpleItem.setIsBreak(timetableUpcomingModel.getIsBreak());
                            timetableUpcomingSimpleItem.setClassroomSelected(timetableUpcomingModel.getClassroomSelected());
                            timetableUpcomingSimpleItem.setClassroomName(timetableUpcomingModel.getClassroomName());
                            timetableUpcomingSimpleItem.setLectureStartTime(timetableUpcomingModel.getLectureStartTime());
                            timetableUpcomingSimpleItem.setLectureEndTime(timetableUpcomingModel.getLectureEndTime());
                            timetableUpcomingSimpleItem.setLectureNumber(timetableUpcomingModel.getLectureNumber());
                            timetableUpcomingSimpleItem.setLectureState(timetableUpcomingModel.getLectureState());
                            timetableUpcomingSimpleItem.setChapterSelected(timetableUpcomingModel.getChapterSelected());
                            timetableUpcomingSimpleItem.setChapterTitle(timetableUpcomingModel.getChapterTitle());
                            timetableUpcomingSimpleItem.setChapterPosition(timetableUpcomingModel.getChapterPosition());
                            timetableUpcomingSimpleItem.setSessionCreated(timetableUpcomingModel.getSessionCreated());
                            timetableUpcomingSimpleItem.setSessionTitle(timetableUpcomingModel.getSessionTitle());
                            timetableUpcomingSimpleItem.setSessionNumber(timetableUpcomingModel.getSessionNumber());
                            timetableUpcomingSimpleItem.setIsBlankView(0);
                            timetableUpcomingSimpleItem.setShowTimetableFor(showTimetableFor);
                            mItems.add(timetableUpcomingSimpleItem);
                            
                            iterator++;
                        }

                        if(iterator == 0){
                            if(holidaySingleModel != null){
                                if(holidaySingleModel.getIsHoliday() == 0){
                                    setSnackbar(coordinatorLayout,"Sorry, List currently empty. Please try again later", "info");
                                    textViewInstruct.setVisibility(View.VISIBLE);
                                    imageViewInstruct.setVisibility(View.GONE);
                                    textViewInstruct.setText("No lectures found for this day."+"\n\n"+"Press the add button to\ncreate a new lecture.");
                                    textViewInstruct.setTypeface(mTypefaceHeading);
                                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                                }
                            }else{
                                setSnackbar(coordinatorLayout,"Sorry, List currently empty. Please try again later", "info");
                                textViewInstruct.setVisibility(View.VISIBLE);
                                imageViewInstruct.setVisibility(View.GONE);
                                textViewInstruct.setText("No lectures found for this day."+"\n\n"+"Press the add button to\ncreate a new lecture.");
                                textViewInstruct.setTypeface(mTypefaceHeading);
                                textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                            }
                        }else{
                            if(holidaySingleModel != null) {
                                if (holidaySingleModel.getIsHoliday() == 0) {
                                    if(iterator > 6){
                                        timetableUpcomingSimpleItem = new TimetableUpcomingSimpleItem("SI"+ iterator + 1);
                                        timetableUpcomingSimpleItem.setRootLayout(View.VISIBLE);
                                        timetableUpcomingSimpleItem.setIsBlankView(1);
                                        mItems.add(timetableUpcomingSimpleItem);

                                        timetableUpcomingSimpleItem = new TimetableUpcomingSimpleItem("SI"+ iterator + 2);
                                        timetableUpcomingSimpleItem.setRootLayout(View.VISIBLE);
                                        timetableUpcomingSimpleItem.setIsBlankView(1);
                                        mItems.add(timetableUpcomingSimpleItem);
                                    }

                                    textViewInstruct.setVisibility(View.GONE);
                                    imageViewInstruct.setVisibility(View.GONE);
                                    if (appFlexibleAdapter != null) {
                                        appFlexibleAdapter.updateDataSet(mItems, true);
                                    }
                                }
                            }else{
                                textViewInstruct.setVisibility(View.GONE);
                                imageViewInstruct.setVisibility(View.GONE);
                                if (appFlexibleAdapter != null) {
                                    appFlexibleAdapter.updateDataSet(mItems, true);
                                }
                            }
                        }

                        if(holidaySingleModel != null){
                            if(holidaySingleModel.getIsHoliday() > 0){
                                textViewInstruct.setVisibility(View.VISIBLE);
                                imageViewInstruct.setVisibility(View.GONE);
                                setSnackbar(coordinatorLayout,"Holiday found !", "confirm");
                                textViewInstruct.setText(holidaySingleModel.getHolidayDescription());
                                textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                                fab.setImageResource(R.drawable.ic_beach_access_white_24dp);
                                fab.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(fab.getContext(), R.color.ColorHoliday)));
                                fab.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                                            launchNewIntent.putExtra("type","update");
                                            launchNewIntent.putExtra("activity_title",holidaySingleModel.getHolidayTitle());
                                            launchNewIntent.putExtra("holiday_id",holidaySingleModel.getHolidayId());
                                            view.getContext().startActivity(launchNewIntent);
                                        }else{
                                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewHolidayActivity.class);
                                            launchNewIntent.putExtra("type","view");
                                            launchNewIntent.putExtra("activity_title",holidaySingleModel.getHolidayTitle());
                                            launchNewIntent.putExtra("holiday_id",holidaySingleModel.getHolidayId());
                                            view.getContext().startActivity(launchNewIntent);
                                        }
                                    }
                                });
                            }
                        }
                    } else {
                        if (coordinatorLayout != null) {
                            setSnackbar(coordinatorLayout, "List currently empty.", "info");
                        }
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No lectures found.");

                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }
                } else {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                }
            } else {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,timetableType,
                        showTimetableFor,position,teacherId,schoolDivId,fab);
                Log.d(TAG, "Error " + errorMessage);
            }
        }else{
            /*Template*/
            if (!response.isEmpty()) {
                if(!usingSavedResponse){
                    String tempKey = key +"_"+ timetableType +"_"+ showTimetableFor + String.valueOf(position) +
                            "_" + String.valueOf(teacherId) + "_" + String.valueOf(schoolDivId);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }

                textViewInstruct.setVisibility(View.GONE);
                mItems.clear();

                timetableTemplateObjectModel = mGson.fromJson(response, TimetableTemplateObjectModel.class);
                listTimetableTemplateModel = timetableTemplateObjectModel.getTimetableTemplateModel();
                error = timetableTemplateObjectModel.isError();
                errorMessage = timetableTemplateObjectModel.getErrorMessage();

                if (error == null) {
                    error = true;
                }

                if (timetableTemplateObjectModel != null) {
                    Log.d(TAG, "JSON timetableUpcomingObjectModel Response " + String.valueOf(response));

                    listTimetableTemplateModel = timetableTemplateObjectModel.getTimetableTemplateModel();
                    if (listTimetableTemplateModel != null) {
                        Log.d(TAG, "JSON listTimetableTemplateModel Response " + String.valueOf(listTimetableTemplateModel));
                        Log.d(TAG, "JSON listTimetableTemplateModel Size " + String.valueOf(listTimetableTemplateModel.size()));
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
                if(listTimetableTemplateModel != null){
                    int listSize = listTimetableTemplateModel.size();
                    Log.d(TAG, "listTimetableTemplateModel listSize " + String.valueOf(listSize));
                    if (listSize > 0) {
                        int iterator = 0;
                        for (int j = 0; j < listSize; j++) {
                            timetableTemplateModel = listTimetableTemplateModel.get(j);
                            timetableTemplateSimpleItem = new TimetableTemplateSimpleItem("SI"+ j);
                            timetableTemplateSimpleItem.setRootLayout(View.VISIBLE);
                            timetableTemplateSimpleItem.setTimeTableTemplateId(timetableTemplateModel.getTimeTableTemplateId());
                            timetableTemplateSimpleItem.setSubjectTitle(timetableTemplateModel.getSubjectTitle());
                            timetableTemplateSimpleItem.setSubjectAbb(timetableTemplateModel.getSubjectAbb());
                            timetableTemplateSimpleItem.setTeacherName(timetableTemplateModel.getTeacherName());
                            timetableTemplateSimpleItem.setTeacherAbb(timetableTemplateModel.getTeacherAbb());
                            timetableTemplateSimpleItem.setTeacherHasImage(timetableTemplateModel.getTeacherHasImage());
                            timetableTemplateSimpleItem.setTeacherImageLink(timetableTemplateModel.getTeacherImageLink());
                            timetableTemplateSimpleItem.setDivisionName(timetableTemplateModel.getDivisionName());
                            timetableTemplateSimpleItem.setDivisionAbb(timetableTemplateModel.getDivisionAbb());
                            timetableTemplateSimpleItem.setDivisionHasImage(timetableTemplateModel.getDivisionHasImage());
                            timetableTemplateSimpleItem.setDivisionImageLink(timetableTemplateModel.getDivisionImageLink());
                            timetableTemplateSimpleItem.setIsBreak(timetableTemplateModel.getIsBreak());
                            timetableTemplateSimpleItem.setClassroomSelected(timetableTemplateModel.getClassroomSelected());
                            timetableTemplateSimpleItem.setClassroomName(timetableTemplateModel.getClassroomName());
                            timetableTemplateSimpleItem.setLectureStartTime(timetableTemplateModel.getLectureStartTime());
                            timetableTemplateSimpleItem.setLectureEndTime(timetableTemplateModel.getLectureEndTime());
                            timetableTemplateSimpleItem.setLectureNumber(timetableTemplateModel.getLectureNumber());
                            timetableTemplateSimpleItem.setLectureDuration(timetableTemplateModel.getLectureDuration());
                            timetableTemplateSimpleItem.setIsBlankView(0);
                            timetableTemplateSimpleItem.setShowTimetableFor(showTimetableFor);
                            mItems.add(timetableTemplateSimpleItem);
                            iterator++;
                        }

                        if(iterator == 0){
                            setSnackbar(coordinatorLayout,"Sorry, List currently empty. P" +
                                    "lease try again later", "info");
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                        }else{
                            if(iterator > 6){
                                timetableTemplateSimpleItem = new TimetableTemplateSimpleItem("SI"+ iterator + 1);
                                timetableTemplateSimpleItem.setRootLayout(View.VISIBLE);
                                timetableTemplateSimpleItem.setIsBlankView(1);
                                mItems.add(timetableTemplateSimpleItem);

                                timetableTemplateSimpleItem = new TimetableTemplateSimpleItem("SI"+ iterator + 2);
                                timetableTemplateSimpleItem.setRootLayout(View.VISIBLE);
                                timetableTemplateSimpleItem.setIsBlankView(1);
                                mItems.add(timetableTemplateSimpleItem);
                            }

                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            appFlexibleAdapter.updateDataSet(mItems,true);
                        }
                    } else {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No lectures found.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }
                } else {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with "
                                + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                }
            } else {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,timetableType,
                        showTimetableFor,position,teacherId,schoolDivId,fab);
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
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   String timetableType,
                                   String showTimetableFor,
                                   int position,
                                   int teacherId,
                                   int schoolDivId, FloatingActionButton fab){

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key +"_"+ timetableType +"_"+ showTimetableFor + String.valueOf(position) +
                "_" + String.valueOf(teacherId) + "_" + String.valueOf(schoolDivId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,showTimetableFor,
                    fab,true,timetableType,position,
                    teacherId,schoolDivId);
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
