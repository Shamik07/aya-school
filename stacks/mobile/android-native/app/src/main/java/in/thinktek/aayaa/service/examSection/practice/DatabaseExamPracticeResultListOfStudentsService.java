package in.thinktek.aayaa.service.examSection.practice;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_LIST_OF_STUDENTS_PRACTICE_EXAM;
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
import in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents.ExamPracticeResultListOfStudentsMainObjectModel;
import in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents.ExamPracticeResultListOfStudentsModel;
import in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents.ExamPracticeResultListOfStudentsObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.list.practice.ExamPracticeResultListOfStudentsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.list.practice.ExamPracticeResultListOfStudentsSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseExamPracticeResultListOfStudentsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseExamPracticeResultListOfStudentsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonExamPracticeResultStudents"+ "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + EXAMS_LIST_OF_STUDENTS_PRACTICE_EXAM;
    private static String url = URL_API + EXAMS_LIST_OF_STUDENTS_PRACTICE_EXAM;
    private static ExamPracticeResultListOfStudentsMainObjectModel examPracticeResultListOfStudentsMainObjectModel;
    private static ExamPracticeResultListOfStudentsObjectModel examPracticeResultListOfStudentsObjectModel;
    private ExamPracticeResultListOfStudentsModel examPracticeResultListOfStudentsModel;
    private List<ExamPracticeResultListOfStudentsModel> listOfExamPracticeResultListOfStudentsModels;
    private ExamPracticeResultListOfStudentsExpandableHeaderItem resultExamsStudentsListUploadExpandableHeaderItem;
    private ExamPracticeResultListOfStudentsExpandableHeaderItem resultExamsStudentsListPendingExpandableHeaderItem;
    private ExamPracticeResultListOfStudentsSubItem resultExamsStudentsListSubItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static int updateFrequency = 15000; // 15 seconds
    private boolean showSavedDataMessage = false;
    private int examMaxScore; 
    private double examPassingScore; 
    private double examAverageScore; 
    private int examResultsUploaded; 
    private double examHighestScore; 
    private double examLowestScore; 
    private String solutionPaperLink; 
    private String questionPaperLink;

    public DatabaseExamPracticeResultListOfStudentsService() {
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createExamPracticeResultListOfStudentsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                   final Boolean updateDatabase,
                                                   final Context context,
                                                   final AppFlexibleAdapter appFlexibleAdapter,
                                                   final View coordinatorLayout,
                                                   final TextView textViewInstruct,
                                                   final ImageView imageViewInstruct,
                                                   Boolean isOnline,
                                                   final AVLoadingIndicatorView avLoadingIndicatorView,
                                                   int examPracticeId) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key+"_"+String.valueOf(examPracticeId);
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
                    isOnline,examPracticeId);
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
                            isOnline,examPracticeId);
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
                            swipeRefreshLayout, avLoadingIndicatorView,
                            updateDatabase,examPracticeId);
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
                        swipeRefreshLayout, avLoadingIndicatorView,
                        updateDatabase,examPracticeId);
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
                                final int examPracticeId) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,
                                false,examPracticeId);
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
                                    examPracticeId);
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

                        params.put("exam_practice_id", String.valueOf(examPracticeId));
                        Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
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
                                coordinatorLayout, appFlexibleAdapter,
                                false,examPracticeId);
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
                                    examPracticeId);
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

                        params.put("exam_practice_id", String.valueOf(examPracticeId));
                        Log.d(TAG, "exam_practice_id " + String.valueOf(examPracticeId));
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
                        swipeRefreshLayout, avLoadingIndicatorView,
                        updateDatabase,examPracticeId);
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
                                int examPracticeId) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            examPracticeResultListOfStudentsMainObjectModel = mGson.fromJson(response, ExamPracticeResultListOfStudentsMainObjectModel.class);
            error = examPracticeResultListOfStudentsMainObjectModel.isError();
            errorMessage = examPracticeResultListOfStudentsMainObjectModel.getErrorMessage();
            examPracticeResultListOfStudentsObjectModel = examPracticeResultListOfStudentsMainObjectModel.getExamPracticeResultListOfStudentsObjectModel();

            if (error == null) {
                error = true;
            }

            if (!usingSavedResponse) {
                if (!error) {
                    String tempKey = key+"_"+String.valueOf(examPracticeId);
                    General.saveResponse(response, tempKey, context);
                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            if(examPracticeResultListOfStudentsObjectModel != null){
                listOfExamPracticeResultListOfStudentsModels = examPracticeResultListOfStudentsObjectModel.getListOfExamPracticeResultListOfStudentsModel();
                if (listOfExamPracticeResultListOfStudentsModels != null) {
                    Log.d(TAG, "JSON listOfExamPracticeResultListOfStudentsModels Response "
                            + String.valueOf(listOfExamPracticeResultListOfStudentsModels));
                    Log.d(TAG, "JSON listOfExamPracticeResultListOfStudentsModels Size "
                            + String.valueOf(listOfExamPracticeResultListOfStudentsModels.size()));
                }

                examMaxScore = examPracticeResultListOfStudentsObjectModel.getExamMaxScore();
                examPassingScore = examPracticeResultListOfStudentsObjectModel.getExamPassingScore();
                examAverageScore = examPracticeResultListOfStudentsObjectModel.getExamAverageScore();
                examResultsUploaded = examPracticeResultListOfStudentsObjectModel.getExamResultsUploaded();
                examHighestScore = examPracticeResultListOfStudentsObjectModel.getExamHighestScore();
                examLowestScore = examPracticeResultListOfStudentsObjectModel.getExamLowestScore();

                questionPaperLink = examPracticeResultListOfStudentsObjectModel.getQuestionPaperLink();
                solutionPaperLink = examPracticeResultListOfStudentsObjectModel.getSolutionPaperLink();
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
            if (listOfExamPracticeResultListOfStudentsModels != null) {
                int listSize = listOfExamPracticeResultListOfStudentsModels.size();
                if (listSize > 0) {
                    resultExamsStudentsListUploadExpandableHeaderItem = new ExamPracticeResultListOfStudentsExpandableHeaderItem("EH" + 0);
                    resultExamsStudentsListPendingExpandableHeaderItem = new ExamPracticeResultListOfStudentsExpandableHeaderItem("EH" + 1);
                    int iteratorOne = 0;
                    int iteratorTwo = 0;
                    for (int j = 0; j < listSize; j++) {
                        examPracticeResultListOfStudentsModel = listOfExamPracticeResultListOfStudentsModels.get(j);
                        if (examPracticeResultListOfStudentsModel.getResultUploaded() == 1) {
                            resultExamsStudentsListSubItem = new ExamPracticeResultListOfStudentsSubItem(resultExamsStudentsListUploadExpandableHeaderItem.getId() + "-SB" + j);
                            resultExamsStudentsListSubItem.setRootLayout(View.VISIBLE);
                            resultExamsStudentsListSubItem.setExamMaxScore(examMaxScore);
                            resultExamsStudentsListSubItem.setExamPassingScore(examPassingScore);
                            resultExamsStudentsListSubItem.setExamAverageScore(examAverageScore);
                            resultExamsStudentsListSubItem.setExamResultsUploaded(examResultsUploaded);
                            resultExamsStudentsListSubItem.setExamHighestScore(examHighestScore);
                            resultExamsStudentsListSubItem.setExamLowestScore(examLowestScore);
                            resultExamsStudentsListSubItem.setQuestionPaperLink(questionPaperLink);
                            resultExamsStudentsListSubItem.setSolutionPaperLink(solutionPaperLink);
                            resultExamsStudentsListSubItem.setExamPracticeResultId(examPracticeResultListOfStudentsModel.getExamPracticeResultId());
                            resultExamsStudentsListSubItem.setSchoolTitle(examPracticeResultListOfStudentsModel.getSchoolTitle());
                            resultExamsStudentsListSubItem.setStudentName(examPracticeResultListOfStudentsModel.getStudentName());
                            resultExamsStudentsListSubItem.setStudentHasImage(examPracticeResultListOfStudentsModel.getStudentHasImage());
                            resultExamsStudentsListSubItem.setStudentImageLink(examPracticeResultListOfStudentsModel.getStudentImageLink());
                            resultExamsStudentsListSubItem.setStudentAbb(examPracticeResultListOfStudentsModel.getStudentAbb());
                            resultExamsStudentsListSubItem.setStudentUserSubAccountType(examPracticeResultListOfStudentsModel.getStudentUserSubAccountType());
                            resultExamsStudentsListSubItem.setRank(examPracticeResultListOfStudentsModel.getRank());
                            resultExamsStudentsListSubItem.setMarksScored(examPracticeResultListOfStudentsModel.getMarksScored());
                            resultExamsStudentsListSubItem.setTeacherHasCommented(examPracticeResultListOfStudentsModel.getTeacherHasCommented());
                            resultExamsStudentsListSubItem.setTeacherCommentDescription(examPracticeResultListOfStudentsModel.getTeacherCommentDescription());
                            resultExamsStudentsListSubItem.setTeacherCommentTitle(examPracticeResultListOfStudentsModel.getTeacherCommentTitle());
                            resultExamsStudentsListSubItem.setResultUploaded(examPracticeResultListOfStudentsModel.getResultUploaded());
                            resultExamsStudentsListSubItem.setStudentAnswerUploaded(examPracticeResultListOfStudentsModel.getStudentAnswerUploaded());
                            resultExamsStudentsListSubItem.setStudentId(examPracticeResultListOfStudentsModel.getStudentId());
                            resultExamsStudentsListSubItem.setHeader(resultExamsStudentsListUploadExpandableHeaderItem);
                            resultExamsStudentsListUploadExpandableHeaderItem.addExamSectionResultsSubItem(resultExamsStudentsListSubItem);
                            iteratorOne++;
                        } else {
                            resultExamsStudentsListSubItem = new ExamPracticeResultListOfStudentsSubItem(resultExamsStudentsListPendingExpandableHeaderItem.getId() + "-SB" + j);
                            resultExamsStudentsListSubItem.setRootLayout(View.VISIBLE);
                            resultExamsStudentsListSubItem.setExamMaxScore(examMaxScore);
                            resultExamsStudentsListSubItem.setExamPassingScore(examPassingScore);
                            resultExamsStudentsListSubItem.setExamAverageScore(examAverageScore);
                            resultExamsStudentsListSubItem.setExamResultsUploaded(examResultsUploaded);
                            resultExamsStudentsListSubItem.setExamHighestScore(examHighestScore);
                            resultExamsStudentsListSubItem.setExamLowestScore(examLowestScore);
                            resultExamsStudentsListSubItem.setQuestionPaperLink(questionPaperLink);
                            resultExamsStudentsListSubItem.setSolutionPaperLink(solutionPaperLink);
                            resultExamsStudentsListSubItem.setExamPracticeResultId(examPracticeResultListOfStudentsModel.getExamPracticeResultId());
                            resultExamsStudentsListSubItem.setSchoolTitle(examPracticeResultListOfStudentsModel.getSchoolTitle());
                            resultExamsStudentsListSubItem.setStudentName(examPracticeResultListOfStudentsModel.getStudentName());
                            resultExamsStudentsListSubItem.setStudentHasImage(examPracticeResultListOfStudentsModel.getStudentHasImage());
                            resultExamsStudentsListSubItem.setStudentImageLink(examPracticeResultListOfStudentsModel.getStudentImageLink());
                            resultExamsStudentsListSubItem.setStudentAbb(examPracticeResultListOfStudentsModel.getStudentAbb());
                            resultExamsStudentsListSubItem.setStudentUserSubAccountType(examPracticeResultListOfStudentsModel.getStudentUserSubAccountType());
                            resultExamsStudentsListSubItem.setRank(examPracticeResultListOfStudentsModel.getRank());
                            resultExamsStudentsListSubItem.setMarksScored(examPracticeResultListOfStudentsModel.getMarksScored());
                            resultExamsStudentsListSubItem.setTeacherHasCommented(examPracticeResultListOfStudentsModel.getTeacherHasCommented());
                            resultExamsStudentsListSubItem.setTeacherCommentDescription(examPracticeResultListOfStudentsModel.getTeacherCommentDescription());
                            resultExamsStudentsListSubItem.setTeacherCommentTitle(examPracticeResultListOfStudentsModel.getTeacherCommentTitle());
                            resultExamsStudentsListSubItem.setResultUploaded(examPracticeResultListOfStudentsModel.getResultUploaded());
                            resultExamsStudentsListSubItem.setStudentAnswerUploaded(examPracticeResultListOfStudentsModel.getStudentAnswerUploaded());
                            resultExamsStudentsListSubItem.setStudentId(examPracticeResultListOfStudentsModel.getStudentId());
                            resultExamsStudentsListSubItem.setHeader(resultExamsStudentsListPendingExpandableHeaderItem);
                            resultExamsStudentsListPendingExpandableHeaderItem.addExamSectionResultsSubItem(resultExamsStudentsListSubItem);
                            iteratorTwo++;
                        }
                    }

                    if (iteratorOne > 0) {
                        resultExamsStudentsListUploadExpandableHeaderItem.setHeaderTitle("Uploaded");
                        mItems.add(resultExamsStudentsListUploadExpandableHeaderItem);
                    }

                    if (iteratorTwo > 0) {
                        resultExamsStudentsListPendingExpandableHeaderItem.setHeaderTitle("Pending");
                        mItems.add(resultExamsStudentsListPendingExpandableHeaderItem);
                    }


                    if (mItems.isEmpty()) {
                        Log.d(TAG, "No students found");
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No students found");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    } else {
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    }
                } else {
                    Log.d(TAG, "No students found");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No students found");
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
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                examPracticeId);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if(!usingSavedResponse){
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        examPracticeId);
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
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   Boolean updateDatabase,
                                   int examPracticeId) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key+"_"+String.valueOf(examPracticeId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (response != null) {
            if (!response.equals(defaultValue)) {
                mItems.clear();
                onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                        avLoadingIndicatorView, response, context, updateDatabase,
                        coordinatorLayout, appFlexibleAdapter, true,
                        examPracticeId);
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
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout,
                                        message, Snackbar.LENGTH_SHORT);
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
