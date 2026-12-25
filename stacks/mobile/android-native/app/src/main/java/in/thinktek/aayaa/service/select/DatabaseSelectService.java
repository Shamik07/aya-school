package in.thinktek.aayaa.service.select;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_SELECT_TO_ADD_STUDENTS;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_SELECT_SUBORDINATES_TO_ADD_TO_ASSIGN;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_SELECT_SUBORDINATES_TO_ADD_TO_EMPLOYEE;
import static in.thinktek.aayaa.tools.AppConstants.CHAPTER_SELECT_CHAPTER;
import static in.thinktek.aayaa.tools.AppConstants.CLASSROOM_SELECT_CLASSROOM;
import static in.thinktek.aayaa.tools.AppConstants.CLASS_SELECT_CLASS;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_SELECT_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CONTACTS_SELECT_CONTACT;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_SELECT_COURSE;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_SELECT_COURSE_SEM;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_SELECT_COURSE_UNIT;
import static in.thinktek.aayaa.tools.AppConstants.COURSE_SELECT_COURSE_YEAR;
import static in.thinktek.aayaa.tools.AppConstants.DIVISION_SELECT_DIVISION;
import static in.thinktek.aayaa.tools.AppConstants.EMPLOYEE_SELECT_EMPLOYEE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_SELECT_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_SELECT_MAIN_EXAM;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_SELECT_CLASS;
import static in.thinktek.aayaa.tools.AppConstants.EX_STUDENT_SELECT_DIVISION;
import static in.thinktek.aayaa.tools.AppConstants.GIF_SELECT_GIF_CATEGORY;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_BUS_SELECT_SCHOOL_BUS;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_SELECT_GUEST_SCHOOL;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_SELECT_PRIME_SCHOOL;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_SELECT_PRIME_SCHOOL_OFFERED_COURSES;
import static in.thinktek.aayaa.tools.AppConstants.SESSION_SELECT_SESSION;
import static in.thinktek.aayaa.tools.AppConstants.STAFF_SELECT_STAFF;
import static in.thinktek.aayaa.tools.AppConstants.STREAM_SELECT_STREAM;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_SELECT_STUDENT;
import static in.thinktek.aayaa.tools.AppConstants.SUBJECTS_SELECT_SUBJECT;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_SELECT_SUBSCRIPTION_CLIENT;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_SELECT_SUBSCRIPTION_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.TEACHER_SELECT_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USERS_SELECT_PRIME_MAIN;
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
import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.model.lists.SelectModel;
import in.thinktek.aayaa.model.lists.SelectObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.select.SelectSimpleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseSelectService {
    private static SharedPreferences sharedPreferences;
    private static String userId;
    public static final String TAG = DatabaseSelectService.class.getSimpleName();
    public static List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonSelect"+ userId + USER_SUB_ACCOUNT_TYPE;
    private static String url = "";
    private SelectObjectModel selectObjectModel;
    private List<SelectModel> listOfSelectModel;
    private SelectModel selectModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private SelectSimpleItem selectSimpleItem;
    boolean selectHasExtras = false;
    private static int updateFrequency = 10000; // 10 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseSelectService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    public void createSelectDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                     final String type,
                                     final String select,
                                     final int selectId,
                                     final Boolean updateDatabase, 
                                     final Context context, 
                                     final AppFlexibleAdapter appFlexibleAdapter,
                                     final View coordinatorLayout,
                                     final TextView textViewInstruct,
                                     final ImageView imageViewInstruct,
                                     Boolean isOnline,
                                     final AVLoadingIndicatorView avLoadingIndicatorView,
                                     final int extraId) {
        mItems.clear();
        
        appFlexibleAdapter.updateDataSet(mItems,true);

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        userId = sharedPreferences.getString("user_id", "1");

        switch(select){
            case "ex_student_division":{
                selectHasExtras = false;
                key = "jsonSelectExStudentDivision" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + EX_STUDENT_SELECT_DIVISION;
            }break;

            case "ex_student_class":{
                selectHasExtras = false;
                key = "jsonSelectExStudentClass" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + EX_STUDENT_SELECT_CLASS;
            }break;

            case "bus":{
                selectHasExtras = false;
                key = "jsonSelectSchoolBus" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SCHOOL_BUS_SELECT_SCHOOL_BUS;
            }break;

            case "staff":{
                selectHasExtras = true;
                key = "jsonSelectStaff" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + STAFF_SELECT_STAFF;
            }break;

            case "contact":{
                selectHasExtras = true;
                key = "jsonSelectContact" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + CONTACTS_SELECT_CONTACT;
            }break;

            case "club":{
                selectHasExtras = false;
                key = "jsonSelectClub" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + CLUB_SELECT_CLUB;
            }break;

            case "student":{
                selectHasExtras = true;
                key = "jsonSelectStudent" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + STUDENT_SELECT_STUDENT;
            }break;

            case "assignment_student":{
                selectHasExtras = true;
                key = "jsonSelectAssignmentStudent" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + ASSIGNMENT_SELECT_TO_ADD_STUDENTS;
            }break;

            case "session":{
                selectHasExtras = false;
                key = "jsonSelectSession" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SESSION_SELECT_SESSION;
            }break;

            case "exam":{
                selectHasExtras = false;
                key = "jsonSelectExam" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + EXAMS_SELECT_EXAM;
            }break;

            case "main_exam":{
                selectHasExtras = false;
                key = "jsonSelectMainExam" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + EXAMS_SELECT_MAIN_EXAM;
            }break;

            case "new_subordinates_of_employee":{
                selectHasExtras = true;
                key = "jsonSelectNewSubordinatesOfEmployee" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + ASSIGN_SELECT_SUBORDINATES_TO_ADD_TO_EMPLOYEE;
            }break;

            case "subordinates":{
                selectHasExtras = true;
                key = "jsonSelectNewSubordinatesOfEmployee" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + ASSIGN_SELECT_SUBORDINATES_TO_ADD_TO_ASSIGN;
            }break;

            case "teacher":{
                selectHasExtras = false;
                key = "jsonSelectTeacher" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + TEACHER_SELECT_TEACHER;
            }break;

            case "classroom":{
                selectHasExtras = false;
                key = "jsonSelectClassroom" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + CLASSROOM_SELECT_CLASSROOM;
            }break;

            case "employee":{
                selectHasExtras = true;
                key = "jsonSelectEmployee" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + EMPLOYEE_SELECT_EMPLOYEE;
            }break;

            case "division":{
                selectHasExtras = false;
                key = "jsonSelectDivision" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + DIVISION_SELECT_DIVISION;
            }break;

            case "class":{
                selectHasExtras = false;
                key = "jsonSelectClass" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + CLASS_SELECT_CLASS;
            }break;

            case "prime_school_offered_courses":{
                selectHasExtras = false;
                key = "jsonSelectPrimeSchoolOfferedCourses" + type + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SCHOOL_SELECT_PRIME_SCHOOL_OFFERED_COURSES;
            }break;

            case "stream":{
                selectHasExtras = false;
                key = "jsonSelectStream" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + STREAM_SELECT_STREAM;
            }break;

            case "course":{
                selectHasExtras = false;
                key = "jsonSelectCourse" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + COURSE_SELECT_COURSE;
            }break;

            case "course_year":{
                selectHasExtras = false;
                key = "jsonSelectCourseYear" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + COURSE_SELECT_COURSE_YEAR;
            }break;

            case "course_sem":{
                selectHasExtras = false;
                key = "jsonSelectCourseSem" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + COURSE_SELECT_COURSE_SEM;
            }break;

            case "course_unit":{
                selectHasExtras = false;
                key = "jsonSelectCourseUnit" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + COURSE_SELECT_COURSE_UNIT;
            }break;

            case "subject":{
                selectHasExtras = false;
                key = "jsonSelectSubject" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SUBJECTS_SELECT_SUBJECT;
            }break;

            case "chapter":{
                selectHasExtras = false;
                key = "jsonSelectChapter" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + CHAPTER_SELECT_CHAPTER;
            }break;

            case "gif_category":{
                selectHasExtras = false;
                key = "jsonSelectGifCategory" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + GIF_SELECT_GIF_CATEGORY;
            }break;

            case "guest_school":{
                selectHasExtras = false;
                key = "jsonSelectGuestSchool" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SCHOOL_SELECT_GUEST_SCHOOL;
            }break;

            case "prime_school":{
                selectHasExtras = false;
                key = "jsonSelectPrimeSchool" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SCHOOL_SELECT_PRIME_SCHOOL;
            }break;

            case "subscription_plan":{
                selectHasExtras = false;
                key = "jsonSelectSubscriptionPlan" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SUBSCRIPTION_SELECT_SUBSCRIPTION_PLAN;
            }break;

            case "subscription_client":{
                selectHasExtras = false;
                key = "jsonSelectSubscriptionClient" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + SUBSCRIPTION_SELECT_SUBSCRIPTION_CLIENT;
            }break;

            case "prime_main":{
                selectHasExtras = false;
                key = "jsonSelectPrimeMain" + type + select + String.valueOf(selectId) + userId + USER_SUB_ACCOUNT_TYPE;
                url = URL_API + USERS_SELECT_PRIME_MAIN;
            }break;
        }

        Log.d(TAG, "Select - " + select + ". Type - "+type + ". Select id - "+String.valueOf(selectId));
        Log.d(TAG, "URL - " + url);

        if(url.isEmpty()){
            setSnackbar(coordinatorLayout,"There was a problem communicating with " + APP_NAME
                    + "'s server. Please try again", "warning");
        }else{
            mItems.clear();
            
            appFlexibleAdapter.updateDataSet(mItems,true);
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
                        isOnline, type, selectId, extraId);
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
                                isOnline, type, selectId, extraId);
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
                                final String type,
                                final int selectId,
                                final int extraId) {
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

                        params.put("type", type);
                        params.put("select_id", String.valueOf(selectId));
                        params.put("extra_id", String.valueOf(extraId));

                        Log.d(TAG, "type " + type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        Log.d(TAG, "extra_id " + String.valueOf(extraId));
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

                        params.put("type", type);
                        params.put("select_id", String.valueOf(selectId));
                        params.put("extra_id", String.valueOf(extraId));

                        Log.d(TAG, "type " + type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        Log.d(TAG, "extra_id " + String.valueOf(extraId));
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

        if(response != null){
            if (!response.isEmpty()) {
                selectObjectModel = mGson.fromJson(response, SelectObjectModel.class);
                error = selectObjectModel.isError();
                errorMessage = selectObjectModel.getErrorMessage();
                if (error == null) {
                    error = true;
                }

                if(!error){
                    if(!usingSavedResponse){
                        General.saveResponse(response, key, context);
                        long timeRightNow = Calendar.getInstance().getTimeInMillis();
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putLong("api_call_time_" + key, timeRightNow);
                        editor.apply();
                    }
                }

                textViewInstruct.setVisibility(View.GONE);
                mItems.clear();

                if (selectObjectModel != null) {
                    Log.d(TAG, "JSON TeacherSubjectsObjectModel Response " + String.valueOf(response));

                    if (listOfSelectModel != null) {
                        listOfSelectModel.clear();
                    }

                    listOfSelectModel = selectObjectModel.getListOfSelectModel();
                    if (listOfSelectModel != null) {
                        Log.d(TAG, "JSON listOfSelectModel Response " + String.valueOf(listOfSelectModel));
                        Log.d(TAG, "JSON listOfSelectModel Size " + String.valueOf(listOfSelectModel.size()));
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
        }else{
            error = true;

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
            if (listOfSelectModel != null) {
                int listSize = listOfSelectModel.size();
                Log.d(TAG, "listOfSessionsMyModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    int iterator = 0;
                    for (int i = 0; i < listSize; i++) {
                        selectModel = listOfSelectModel.get(i);
                        long serialVersionUID = UUID.randomUUID().getMostSignificantBits();
                        selectSimpleItem = new SelectSimpleItem(String.valueOf(serialVersionUID));
                        selectSimpleItem.setSelectRootLayout(View.VISIBLE);
                        selectSimpleItem.setSelectId(selectModel.getSelectId());
                        selectSimpleItem.setSelectName(selectModel.getSelectName());
                        selectSimpleItem.setSelectDescription(selectModel.getSelectDescription());
                        selectSimpleItem.setSelectAbb(selectModel.getSelectAbb());
                        selectSimpleItem.setSelectHasImage(selectModel.getSelectHasPic());
                        selectSimpleItem.setSelectImageLink(selectModel.getSelectImageLink());
                        selectSimpleItem.setSelectHasExtras(selectHasExtras);
                        if(selectHasExtras){
                            selectSimpleItem.setSelectUserSubAccountType(selectModel.getSelectUserSubAccountType());
                            selectSimpleItem.setSelectUserIsOnline(selectModel.getSelectUserIsOnline());
                            selectSimpleItem.setSelectAttendanceToday(selectModel.getSelectAttendanceToday());
                        }
                        mItems.add(selectSimpleItem);
                        iterator++;
                    }

                    if(iterator > 0){
                        
                        appFlexibleAdapter.updateDataSet(mItems,true);
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }else{
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("List currently empty.");
                        setSnackbar(coordinatorLayout,"List currently empty. " +
                                "Please try again later", "info");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context,
                                ColorProvider.ColorPrimaryText()));
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("List currently empty.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimaryText()));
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
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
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
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
                    Log.d(TAG, "errorMessage " + errorMessage);
                }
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
        userId = sharedPreferences.getString("user_id", "1");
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
