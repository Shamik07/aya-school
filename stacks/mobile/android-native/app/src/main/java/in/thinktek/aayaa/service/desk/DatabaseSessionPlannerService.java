package in.thinktek.aayaa.service.desk;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SESSION_PLANNER_SESSION;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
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
import in.thinktek.aayaa.model.lists.desk.SessionPlannerObjectModel;
import in.thinktek.aayaa.model.lists.desk.SessionsMyModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.desk.LecturesMyExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.desk.LecturesMySubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseSessionPlannerService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseSessionPlannerService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonSessionPlanner" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" + String.valueOf(USER_ACCOUNT_ID)
            + "_" + USER_SUB_ACCOUNT_TYPE + "_" + SESSION_PLANNER_SESSION;
    private static String url = URL_API + SESSION_PLANNER_SESSION;
    private static SessionPlannerObjectModel sessionPlannerObjectModel;
    private SessionsMyModel sessionsMyModel;
    private List<SessionsMyModel> listOfSessionsMyModels;
    private LecturesMyExpandableHeaderItem lecturesMyTodayExpandableHeaderItem;
    private LecturesMyExpandableHeaderItem lecturesMyUpcomingExpandableHeaderItem;
    private LecturesMyExpandableHeaderItem lecturesMyCompletedExpandableHeaderItem;
    private LecturesMySubItem lecturesMySubItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static int updateFrequency = 10000; // 10 seconds
    private boolean showSavedDataMessage = false;
    private int numberOfHeaders = 3;

    public DatabaseSessionPlannerService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createSessionPlannerDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                             final Boolean updateDatabase,
                                             final Context context,
                                             final AppFlexibleAdapter appFlexibleAdapter,
                                             final View coordinatorLayout,
                                             final TextView textViewInstruct,
                                             final ImageView imageViewInstruct,
                                             Boolean isOnline,
                                             final AVLoadingIndicatorView avLoadingIndicatorView,
                                             final int schoolDivId,
                                             final int subjectId,
                                             final int teacherId
    ) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key+"_school_div_id_"+String.valueOf(schoolDivId)
                +"_subject_id_"+String.valueOf(subjectId)
                +"_teacher_id_"+String.valueOf(teacherId);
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
                    isOnline,schoolDivId,teacherId,subjectId);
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
                            isOnline,schoolDivId,teacherId,subjectId);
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
                            schoolDivId, teacherId, subjectId);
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
                        schoolDivId, teacherId, subjectId);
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
                                final int schoolDivId,
                                final int teacherId,
                                final int subjectId) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, false,
                                schoolDivId, teacherId, subjectId);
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
                                    avLoadingIndicatorView, updateDatabase,
                                    schoolDivId, teacherId, subjectId);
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

                        params.put("teacher_id", String.valueOf(teacherId));
                        params.put("school_div_id", String.valueOf(schoolDivId));
                        params.put("subject_id", String.valueOf(subjectId));

                        Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                                schoolDivId, teacherId, subjectId);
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
                                    avLoadingIndicatorView, updateDatabase,
                                    schoolDivId, teacherId, subjectId);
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

                        params.put("teacher_id", String.valueOf(teacherId));
                        params.put("school_div_id", String.valueOf(schoolDivId));
                        params.put("subject_id", String.valueOf(subjectId));

                        Log.d(TAG, "teacher_id " + String.valueOf(teacherId));
                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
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
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        schoolDivId, teacherId, subjectId);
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
                                int schoolDivId,
                                int teacherId,
                                int subjectId) {
        swipeRefreshLayout.setRefreshing(false);
        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            sessionPlannerObjectModel = mGson.fromJson(response, SessionPlannerObjectModel.class);
            error = sessionPlannerObjectModel.isError();
            errorMessage = sessionPlannerObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    String tempKey = key+"_school_div_id_"+String.valueOf(schoolDivId)
                            +"_subject_id_"+String.valueOf(subjectId)
                            +"_teacher_id_"+String.valueOf(teacherId);
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if(listOfSessionsMyModels != null){
                listOfSessionsMyModels.clear();
            }

            listOfSessionsMyModels = sessionPlannerObjectModel.getListOfSessionsMyModel();
            if (listOfSessionsMyModels != null) {
                Log.d(TAG, "JSON listOfSessionsMyModel Response " + String.valueOf(listOfSessionsMyModels));
                Log.d(TAG, "JSON listOfSessionsMyModel Size " + String.valueOf(listOfSessionsMyModels.size()));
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
            if (listOfSessionsMyModels != null) {
                for (int i = 1; i <= numberOfHeaders; i++) {
                    switch (i) {
                        case 1: {
                            lecturesMyTodayExpandableHeaderItem = new LecturesMyExpandableHeaderItem("EH" + String.valueOf(0));
                            int listSize = listOfSessionsMyModels.size();
                            if(listSize > 0){
                                int incrementer = 0;
                                for (int j = 0; j < listSize; j++) {
                                    sessionsMyModel = listOfSessionsMyModels.get(j);
                                    if(sessionsMyModel.getIsToday() == 1) {
                                        lecturesMySubItem = new LecturesMySubItem(lecturesMyTodayExpandableHeaderItem.getId() + "-SB" + j);
                                        lecturesMySubItem.setLectureMyRootLayout(View.VISIBLE);
                                        lecturesMySubItem.setSessionId(sessionsMyModel.getSessionId());
                                        lecturesMySubItem.setTeacherDivisionName(sessionsMyModel.getTeacherDivisionName());
                                        lecturesMySubItem.setTeacherDivisionHasImage(sessionsMyModel.getTeacherDivisionHasImage());
                                        lecturesMySubItem.setTeacherDivisionImageLink(sessionsMyModel.getTeacherDivisionImageLink());
                                        lecturesMySubItem.setTeacherDivisionAbb(sessionsMyModel.getTeacherDivisionAbb());
                                        lecturesMySubItem.setSubjectTitle(sessionsMyModel.getSubjectTitle());
                                        lecturesMySubItem.setSubjectHasImage(sessionsMyModel.getSubjectHasImage());
                                        lecturesMySubItem.setSubjectImageLink(sessionsMyModel.getSubjectImageLink());
                                        lecturesMySubItem.setSubjectAbb(sessionsMyModel.getSubjectAbb());
                                        lecturesMySubItem.setSessionNumber(sessionsMyModel.getSessionNumber());
                                        lecturesMySubItem.setStartTime(sessionsMyModel.getStartTime());
                                        lecturesMySubItem.setEndTime(sessionsMyModel.getEndTime());
                                        lecturesMySubItem.setPeriodNumber(sessionsMyModel.getPeriodNumber());
                                        lecturesMySubItem.setLectureState(sessionsMyModel.getLectureState());
                                        lecturesMySubItem.setChapterSelected(sessionsMyModel.getChapterSelected());
                                        lecturesMySubItem.setChapterTitle(sessionsMyModel.getChapterTitle());
                                        lecturesMySubItem.setChapterPosition(sessionsMyModel.getChapterPosition());
                                        lecturesMySubItem.setIsToday(sessionsMyModel.getIsToday());
                                        lecturesMySubItem.setSessionCreated(sessionsMyModel.getSessionCreated());
                                        lecturesMySubItem.setSessionTitle(sessionsMyModel.getSessionTitle());
                                        lecturesMySubItem.setSessionDescription(sessionsMyModel.getSessionDescription());
                                        lecturesMySubItem.setActivateSessionChat(sessionsMyModel.getActivateSessionChat());
                                        lecturesMySubItem.setSessionDate(sessionsMyModel.getSessionDate());
                                        lecturesMySubItem.setAttendanceState(sessionsMyModel.getAttendanceState());
                                        lecturesMySubItem.setHeader(lecturesMyTodayExpandableHeaderItem);
                                        lecturesMyTodayExpandableHeaderItem.addLecturesMySubItem(lecturesMySubItem);
                                        incrementer++;
                                    }
                                }

                                if (incrementer > 0) {
                                    lecturesMyTodayExpandableHeaderItem.setLectureMyHeaderTitle("Today");
                                    mItems.add(lecturesMyTodayExpandableHeaderItem);
                                }
                            }
                        }break;

                        case 2: {
                            lecturesMyUpcomingExpandableHeaderItem = new LecturesMyExpandableHeaderItem("EH" + String.valueOf(0));
                            int listSize = listOfSessionsMyModels.size();
                            if(listSize > 0){
                                int incrementer = 0;
                                for (int j = 0; j < listSize; j++) {
                                    sessionsMyModel = listOfSessionsMyModels.get(j);
                                    if(sessionsMyModel.getIsToday() == 2) {
                                        lecturesMySubItem = new LecturesMySubItem(lecturesMyUpcomingExpandableHeaderItem.getId() + "-SB" + j);
                                        lecturesMySubItem.setLectureMyRootLayout(View.VISIBLE);
                                        lecturesMySubItem.setSessionId(sessionsMyModel.getSessionId());
                                        lecturesMySubItem.setTeacherDivisionName(sessionsMyModel.getTeacherDivisionName());
                                        lecturesMySubItem.setTeacherDivisionHasImage(sessionsMyModel.getTeacherDivisionHasImage());
                                        lecturesMySubItem.setTeacherDivisionImageLink(sessionsMyModel.getTeacherDivisionImageLink());
                                        lecturesMySubItem.setTeacherDivisionAbb(sessionsMyModel.getTeacherDivisionAbb());
                                        lecturesMySubItem.setSubjectTitle(sessionsMyModel.getSubjectTitle());
                                        lecturesMySubItem.setSubjectHasImage(sessionsMyModel.getSubjectHasImage());
                                        lecturesMySubItem.setSubjectImageLink(sessionsMyModel.getSubjectImageLink());
                                        lecturesMySubItem.setSubjectAbb(sessionsMyModel.getSubjectAbb());
                                        lecturesMySubItem.setSessionNumber(sessionsMyModel.getSessionNumber());
                                        lecturesMySubItem.setStartTime(sessionsMyModel.getStartTime());
                                        lecturesMySubItem.setEndTime(sessionsMyModel.getEndTime());
                                        lecturesMySubItem.setPeriodNumber(sessionsMyModel.getPeriodNumber());
                                        lecturesMySubItem.setLectureState(sessionsMyModel.getLectureState());
                                        lecturesMySubItem.setChapterSelected(sessionsMyModel.getChapterSelected());
                                        lecturesMySubItem.setChapterTitle(sessionsMyModel.getChapterTitle());
                                        lecturesMySubItem.setChapterPosition(sessionsMyModel.getChapterPosition());
                                        lecturesMySubItem.setIsToday(sessionsMyModel.getIsToday());
                                        lecturesMySubItem.setSessionCreated(sessionsMyModel.getSessionCreated());
                                        lecturesMySubItem.setSessionTitle(sessionsMyModel.getSessionTitle());
                                        lecturesMySubItem.setSessionDescription(sessionsMyModel.getSessionDescription());
                                        lecturesMySubItem.setActivateSessionChat(sessionsMyModel.getActivateSessionChat());
                                        lecturesMySubItem.setSessionDate(sessionsMyModel.getSessionDate());
                                        lecturesMySubItem.setAttendanceState(sessionsMyModel.getAttendanceState());
                                        lecturesMySubItem.setHeader(lecturesMyUpcomingExpandableHeaderItem);
                                        lecturesMyUpcomingExpandableHeaderItem.addLecturesMySubItem(lecturesMySubItem);
                                        incrementer++;
                                    }
                                }

                                if (incrementer > 0) {
                                    lecturesMyUpcomingExpandableHeaderItem.setLectureMyHeaderTitle("Upcoming");
                                    mItems.add(lecturesMyUpcomingExpandableHeaderItem);
                                }
                            }
                        }break;

                        case 3: {
                            lecturesMyCompletedExpandableHeaderItem = new LecturesMyExpandableHeaderItem("EH" + String.valueOf(0));
                            int listSize = listOfSessionsMyModels.size();
                            if(listSize > 0){
                                int incrementer = 0;
                                for (int j = 0; j < listSize; j++) {
                                    sessionsMyModel = listOfSessionsMyModels.get(j);
                                    if(sessionsMyModel.getIsToday() == 0) {
                                        lecturesMySubItem = new LecturesMySubItem(lecturesMyCompletedExpandableHeaderItem.getId() + "-SB" + j);
                                        lecturesMySubItem.setLectureMyRootLayout(View.VISIBLE);
                                        lecturesMySubItem.setSessionId(sessionsMyModel.getSessionId());
                                        lecturesMySubItem.setTeacherDivisionName(sessionsMyModel.getTeacherDivisionName());
                                        lecturesMySubItem.setTeacherDivisionHasImage(sessionsMyModel.getTeacherDivisionHasImage());
                                        lecturesMySubItem.setTeacherDivisionImageLink(sessionsMyModel.getTeacherDivisionImageLink());
                                        lecturesMySubItem.setTeacherDivisionAbb(sessionsMyModel.getTeacherDivisionAbb());
                                        lecturesMySubItem.setSubjectTitle(sessionsMyModel.getSubjectTitle());
                                        lecturesMySubItem.setSubjectHasImage(sessionsMyModel.getSubjectHasImage());
                                        lecturesMySubItem.setSubjectImageLink(sessionsMyModel.getSubjectImageLink());
                                        lecturesMySubItem.setSubjectAbb(sessionsMyModel.getSubjectAbb());
                                        lecturesMySubItem.setSessionNumber(sessionsMyModel.getSessionNumber());
                                        lecturesMySubItem.setStartTime(sessionsMyModel.getStartTime());
                                        lecturesMySubItem.setEndTime(sessionsMyModel.getEndTime());
                                        lecturesMySubItem.setPeriodNumber(sessionsMyModel.getPeriodNumber());
                                        lecturesMySubItem.setLectureState(sessionsMyModel.getLectureState());
                                        lecturesMySubItem.setChapterSelected(sessionsMyModel.getChapterSelected());
                                        lecturesMySubItem.setChapterTitle(sessionsMyModel.getChapterTitle());
                                        lecturesMySubItem.setChapterPosition(sessionsMyModel.getChapterPosition());
                                        lecturesMySubItem.setIsToday(sessionsMyModel.getIsToday());
                                        lecturesMySubItem.setSessionCreated(sessionsMyModel.getSessionCreated());
                                        lecturesMySubItem.setSessionTitle(sessionsMyModel.getSessionTitle());
                                        lecturesMySubItem.setSessionDescription(sessionsMyModel.getSessionDescription());
                                        lecturesMySubItem.setActivateSessionChat(sessionsMyModel.getActivateSessionChat());
                                        lecturesMySubItem.setSessionDate(sessionsMyModel.getSessionDate());
                                        lecturesMySubItem.setAttendanceState(sessionsMyModel.getAttendanceState());
                                        lecturesMySubItem.setHeader(lecturesMyCompletedExpandableHeaderItem);
                                        lecturesMyCompletedExpandableHeaderItem.addLecturesMySubItem(lecturesMySubItem);
                                        incrementer++;
                                    }
                                }

                                if (incrementer > 0) {
                                    lecturesMyCompletedExpandableHeaderItem.setLectureMyHeaderTitle("Completed");
                                    mItems.add(lecturesMyCompletedExpandableHeaderItem);
                                }
                            }
                        }break;
                    }
                }

                if(mItems.isEmpty()){
                    Log.d(TAG, "No session or lectures found");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No session or lectures found");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }else{
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                }

                appFlexibleAdapter.updateDataSet(mItems, true);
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
                                avLoadingIndicatorView, updateDatabase,
                                schoolDivId, teacherId, subjectId);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        schoolDivId, teacherId, subjectId);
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
                                   Boolean updateDatabase,
                                   int schoolDivId,
                                   int teacherId,
                                   int subjectId) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key+"_school_div_id_"+String.valueOf(schoolDivId)
                +"_subject_id_"+String.valueOf(subjectId)
                +"_teacher_id_"+String.valueOf(teacherId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    schoolDivId, teacherId, subjectId);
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
