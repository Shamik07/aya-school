package in.thinktek.aayaa.service.examSection.practice;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_LIST_OF_STUDENT_RESULT_IMAGES_PRACTICE_EXAM;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import cn.iwgang.countdownview.CountdownView;
import cn.iwgang.countdownview.DynamicConfig;
import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.AppFlexibleAdapter;
import in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents.ExamPracticeListOfStudentAnswersMainObjectModel;
import in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents.ExamPracticeListOfStudentAnswersModel;
import in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents.ExamPracticeListOfStudentAnswersObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.list.practice.ExamPracticeListOfStudentAnswersSimpleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseExamPracticeListOfStudentAnswerService {
    private SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseExamPracticeListOfStudentAnswerService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonExamPracticeListOfStudentAnswers" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + EXAMS_LIST_OF_STUDENT_RESULT_IMAGES_PRACTICE_EXAM;
    private static String url = URL_API + EXAMS_LIST_OF_STUDENT_RESULT_IMAGES_PRACTICE_EXAM;
    private ExamPracticeListOfStudentAnswersMainObjectModel examPracticeListOfStudentAnswersMainObjectModel;
    private ExamPracticeListOfStudentAnswersObjectModel examPracticeListOfStudentAnswersObjectModel;
    private List<ExamPracticeListOfStudentAnswersModel> listOfExamPracticeListOfStudentAnswersModel;
    private ExamPracticeListOfStudentAnswersModel examPracticeListOfStudentAnswersModel;
    private int canAdd;
    private int differenceInMilliSeconds;
    private String totalMarksScored;
    private String maxMarks;
    private ExamPracticeListOfStudentAnswersSimpleItem examPracticeListOfStudentAnswersSimpleItem;
    private static Boolean error = true;
    private String errorMessage;
    private int updateFrequency = 10000; // 10 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseExamPracticeListOfStudentAnswerService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createExamPracticeListOfStudentAnswerDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                              final Boolean updateDatabase,
                                                              final Context context,
                                                              final AppFlexibleAdapter appFlexibleAdapter,
                                                              final View coordinatorLayout,
                                                              final TextView textViewInstruct,
                                                              final ImageView imageViewInstruct,
                                                              Boolean isOnline,
                                                              final AVLoadingIndicatorView avLoadingIndicatorView,
                                                              TextView textViewClosesIn,
                                                              CountdownView countdownViewClosesIn,
                                                              int examPracticeResultId,
                                                              LinearLayout linearLayoutCountDown,
                                                              FloatingActionButton fabSend,
                                                              int showStudentAnswers) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();

        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key + "_" + String.valueOf(examPracticeResultId);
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
                    isOnline, examPracticeResultId,textViewClosesIn,countdownViewClosesIn,
                    linearLayoutCountDown,fabSend,showStudentAnswers);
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
                            isOnline, examPracticeResultId,textViewClosesIn,countdownViewClosesIn,
                            linearLayoutCountDown,fabSend,showStudentAnswers);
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
                            examPracticeResultId,textViewClosesIn,countdownViewClosesIn,
                            linearLayoutCountDown,fabSend,showStudentAnswers);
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
                        examPracticeResultId,textViewClosesIn,countdownViewClosesIn,
                        linearLayoutCountDown,fabSend,showStudentAnswers);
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
                                final int examPracticeResultId,
                                final TextView textViewClosesIn,
                                final CountdownView countdownViewClosesIn,
                                final LinearLayout linearLayoutCountDown,
                                final FloatingActionButton fabSend,
                                final int showStudentAnswers) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter, false
                                , examPracticeResultId,textViewClosesIn,countdownViewClosesIn,
                                linearLayoutCountDown,fabSend,showStudentAnswers);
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
                        errorMessage = volleyError.toString();
                        if (updateDatabase) {
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);

                            mItems.clear();

                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct,
                                    swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                    examPracticeResultId,textViewClosesIn,countdownViewClosesIn,linearLayoutCountDown,
                                    fabSend,showStudentAnswers);
                        }
                        Log.d(TAG, "onErrorResponse updateDatabase B" + updateDatabase + " Volley error - " + volleyError.toString());
                        volleyError.printStackTrace();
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

                        params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));
                        Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
                                examPracticeResultId,textViewClosesIn,countdownViewClosesIn,linearLayoutCountDown,
                                fabSend,showStudentAnswers);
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
                        errorMessage = volleyError.toString();
                        if (updateDatabase) {
                            textViewInstruct.setVisibility(View.VISIBLE);
                            imageViewInstruct.setVisibility(View.VISIBLE);
                            General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                            mItems.clear();

                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct,
                                    swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                    examPracticeResultId,textViewClosesIn,countdownViewClosesIn,linearLayoutCountDown,
                                    fabSend, showStudentAnswers);
                        }
                        Log.d(TAG, "onErrorResponse updateDatabase C" + updateDatabase + " Volley error - " + volleyError.toString());
                        volleyError.printStackTrace();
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

                        params.put("exam_practice_result_id", String.valueOf(examPracticeResultId));
                        Log.d(TAG, "exam_practice_result_id " + String.valueOf(examPracticeResultId));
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
                Log.d(TAG, "onErrorResponse updateDatabase D" + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        examPracticeResultId,textViewClosesIn,countdownViewClosesIn,linearLayoutCountDown,
                        fabSend,showStudentAnswers);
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
                                final View coordinatorLayout,
                                AppFlexibleAdapter appFlexibleAdapter,
                                boolean usingSavedResponse,
                                int examPracticeResultId,
                                final TextView textViewClosesIn,
                                final CountdownView countdownViewClosesIn,
                                final LinearLayout linearLayoutCountDown,
                                final FloatingActionButton fabSend,
                                int showStudentAnswers) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                String tempKey = key + "_" + String.valueOf(examPracticeResultId);
                General.saveResponse(response, tempKey, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            examPracticeListOfStudentAnswersMainObjectModel = mGson.fromJson(response, ExamPracticeListOfStudentAnswersMainObjectModel.class);
            error = examPracticeListOfStudentAnswersMainObjectModel.isError();
            errorMessage = examPracticeListOfStudentAnswersMainObjectModel.getErrorMessage();
            examPracticeListOfStudentAnswersObjectModel = examPracticeListOfStudentAnswersMainObjectModel.getExamPracticeListOfStudentAnswersObjectModel();

            if (error == null) {
                error = true;
            }

            if (examPracticeListOfStudentAnswersMainObjectModel != null) {
                Log.d(TAG, "JSON examPracticeListOfStudentAnswersMainObjectModel Response " + String.valueOf(response));

                if(examPracticeListOfStudentAnswersObjectModel != null){
                    listOfExamPracticeListOfStudentAnswersModel = examPracticeListOfStudentAnswersObjectModel.getListOfExamPracticeListOfStudentAnswersModel();
                    if (listOfExamPracticeListOfStudentAnswersModel != null) {
                        Log.d(TAG, "JSON listOfExamPracticeListOfStudentAnswersModel Response "
                                + String.valueOf(listOfExamPracticeListOfStudentAnswersModel));
                        Log.d(TAG, "JSON listOfExamPracticeListOfStudentAnswersModel Size "
                                + String.valueOf(listOfExamPracticeListOfStudentAnswersModel.size()));
                    }

                    canAdd = examPracticeListOfStudentAnswersObjectModel.getCanAdd();
                    differenceInMilliSeconds = examPracticeListOfStudentAnswersObjectModel.getDifferenceInMilliSeconds();
                    totalMarksScored = examPracticeListOfStudentAnswersObjectModel.getTotalMarksScored();
                    maxMarks = examPracticeListOfStudentAnswersObjectModel.getMaxMarks();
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
            if (listOfExamPracticeListOfStudentAnswersModel != null) {
                int listSize = listOfExamPracticeListOfStudentAnswersModel.size();
                int paperLeftUnCorrected = 0;
                if (listSize > 0) {
                    for (int i = 0; i < listSize; i++) {
                        examPracticeListOfStudentAnswersModel = listOfExamPracticeListOfStudentAnswersModel.get(i);
                        examPracticeListOfStudentAnswersSimpleItem = new ExamPracticeListOfStudentAnswersSimpleItem("SI" + i);
                        examPracticeListOfStudentAnswersSimpleItem.setRootLayout(View.VISIBLE);
                        examPracticeListOfStudentAnswersSimpleItem.setCanAdd(canAdd);
                        examPracticeListOfStudentAnswersSimpleItem.setShowStudentAnswers(showStudentAnswers);
                        examPracticeListOfStudentAnswersSimpleItem.setExamPracticeResultId(examPracticeResultId);
                        examPracticeListOfStudentAnswersSimpleItem.setExamPracticeStudentSubmissionImageId(examPracticeListOfStudentAnswersModel.getExamPracticeStudentSubmissionImageId());
                        examPracticeListOfStudentAnswersSimpleItem.setMarksSet(examPracticeListOfStudentAnswersModel.getMarksSet());
                        examPracticeListOfStudentAnswersSimpleItem.setMarks(examPracticeListOfStudentAnswersModel.getMarks());
                        examPracticeListOfStudentAnswersSimpleItem.setStudentImageLink(examPracticeListOfStudentAnswersModel.getStudentImageLink());
                        examPracticeListOfStudentAnswersSimpleItem.setTeacherImageLink(examPracticeListOfStudentAnswersModel.getTeacherImageLink());
                        examPracticeListOfStudentAnswersSimpleItem.setCoordinatorLayout(coordinatorLayout);
                        if(examPracticeListOfStudentAnswersModel.getMarksSet() == 0){
                            paperLeftUnCorrected++;
                        }

                        mItems.add(examPracticeListOfStudentAnswersSimpleItem);
                    }

                    if(canAdd > 0){
                        textViewClosesIn.setText("Closes in : ");
                        textViewClosesIn.setTypeface(AppConstants.mTypefaceSubHeading);
                        textViewClosesIn.setTextColor(ContextCompat.getColor(textViewClosesIn.getContext(),
                                R.color.ColorWhite));

                        linearLayoutCountDown.setBackgroundColor(ContextCompat.getColor(textViewClosesIn.getContext(),
                                R.color.ColorRed));

                        DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
                        dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(countdownViewClosesIn.getContext(),
                                R.color.ColorWhite));
                        countdownViewClosesIn.setVisibility(View.VISIBLE);
                        countdownViewClosesIn.start(differenceInMilliSeconds);
                        countdownViewClosesIn.dynamicShow(dynamicConfigBuilder.build());
                        countdownViewClosesIn.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                            @Override
                            public void onEnd(CountdownView cv) {
                                countdownViewClosesIn.setVisibility(View.GONE);
                                textViewClosesIn.setText("CLOSED !");
                                textViewClosesIn.setTypeface(AppConstants.mTypefaceHeading);
                                textViewClosesIn.setTextColor(ContextCompat.getColor(textViewClosesIn.getContext(),
                                        R.color.ColorWhite));
                                linearLayoutCountDown.setBackgroundColor(ContextCompat.getColor(textViewClosesIn.getContext(),
                                        R.color.MainColorPrimary));
                                setSnackbar(coordinatorLayout,"Time over ! Can't upload anymore images.","info");

                                fabSend.setImageResource(R.drawable.ic_arrow_back_white_24dp);
                                fabSend.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        ((Activity) view.getContext()).finish();
                                    }
                                });
                            }
                        });
                    }else{
                        countdownViewClosesIn.setVisibility(View.GONE);
                        linearLayoutCountDown.setBackgroundColor(ContextCompat.getColor(textViewClosesIn.getContext(),
                                R.color.MainColorPrimary));
                        if(paperLeftUnCorrected == 0){
                            textViewClosesIn.setText("Marks scored - "+totalMarksScored+"\nOut of - "+totalMarksScored);
                        }else{
                            textViewClosesIn.setText("Marks scored - "+totalMarksScored+"\nOut of - "+totalMarksScored
                                    +"\n\nNumber of images left uncorrected - "
                                    +String.valueOf(paperLeftUnCorrected));
                        }

                        textViewClosesIn.setTypeface(AppConstants.mTypefaceHeading);
                        textViewClosesIn.setTextColor(ContextCompat.getColor(textViewClosesIn.getContext(),
                                R.color.ColorWhite));

                        fabSend.setImageResource(R.drawable.ic_arrow_back_white_24dp);
                        fabSend.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                ((Activity) view.getContext()).finish();
                            }
                        });
                    }

                    appFlexibleAdapter.updateDataSet(mItems, true);

                    if (mItems.isEmpty()) {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if (canAdd > 0) {
                            textViewInstruct.setText("No images found.\nPress the add button\nto add a new image");
                        } else {
                            textViewInstruct.setText("No images found.");
                        }
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context,
                                ColorProvider.ColorPrimaryText()));
                    } else {
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }
                } else {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if (canAdd > 0) {
                        textViewInstruct.setText("No images found.\nPress the add button\nto add a new image");
                    } else {
                        textViewInstruct.setText("No images found.");
                    }
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context,
                            ColorProvider.ColorPrimaryText()));
                }
            } else {
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME +
                                "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if (!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                examPracticeResultId,textViewClosesIn,countdownViewClosesIn,linearLayoutCountDown,fabSend,showStudentAnswers);
                        Log.d(TAG, "Error " + errorMessage);
                    } else {
                        if (showSavedDataMessage) {
                            setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME +
                                    "'s server. Please try again", "warning");
                        }
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.VISIBLE);
                        General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        examPracticeResultId,textViewClosesIn,countdownViewClosesIn,linearLayoutCountDown,fabSend,showStudentAnswers);
                Log.d(TAG, "Error " + errorMessage);
            } else {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME +
                            "'s server. Please try again", "warning");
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
                                   int examPracticeResultId,
                                   TextView textViewClosesIn,
                                   CountdownView countdownViewClosesIn,
                                   LinearLayout linearLayoutCountDown,
                                   FloatingActionButton fabSend,
                                   int showStudentAnswers) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key + "_" + String.valueOf(examPracticeResultId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    true, examPracticeResultId,
                    textViewClosesIn, countdownViewClosesIn,
                    linearLayoutCountDown,fabSend,showStudentAnswers);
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
        switch (String.valueOf(type)) {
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
