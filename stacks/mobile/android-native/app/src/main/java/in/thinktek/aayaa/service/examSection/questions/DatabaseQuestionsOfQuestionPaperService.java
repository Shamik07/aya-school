package in.thinktek.aayaa.service.examSection.questions;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_LIST_OF_QUESTIONS_OF_QUESTION_PAPER;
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
import in.thinktek.aayaa.model.lists.examSection.list.QuestionsOfQuestionPaperMainObjectModel;
import in.thinktek.aayaa.model.lists.examSection.list.QuestionsOfQuestionPaperModel;
import in.thinktek.aayaa.model.lists.examSection.list.QuestionsOfQuestionPaperObjectModel;
import in.thinktek.aayaa.model.lists.examSection.list.SectionsOfQuestionPaperModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.examSection.list.QuestionsOfQuestionPaperExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.examSection.list.QuestionsOfQuestionPaperSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseQuestionsOfQuestionPaperService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseQuestionsOfQuestionPaperService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonSchoolHelp" + "_" + USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_"
            + String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + EXAMS_LIST_OF_QUESTIONS_OF_QUESTION_PAPER;
    private static String url = URL_API + EXAMS_LIST_OF_QUESTIONS_OF_QUESTION_PAPER;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static QuestionsOfQuestionPaperMainObjectModel questionsOfQuestionPaperMainObjectModel;
    private QuestionsOfQuestionPaperObjectModel questionsOfQuestionPaperObjectModel;
    private List<QuestionsOfQuestionPaperModel> listOfQuestionsOfQuestionPaperModel;
    private List<SectionsOfQuestionPaperModel> listOfSectionsOfQuestionPaperModel;
    private SectionsOfQuestionPaperModel sectionsOfQuestionPaperModel;
    private QuestionsOfQuestionPaperModel questionsOfQuestionPaperModel;
    private QuestionsOfQuestionPaperExpandableHeaderItem questionsOfQuestionPaperExpandableHeaderItem;
    private QuestionsOfQuestionPaperSubItem questionsOfQuestionPaperSubItem;
    private int updateFrequency = 10000; // 10 sec
    private boolean showSavedDataMessage = false;

    public DatabaseQuestionsOfQuestionPaperService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createQuestionsOfQuestionPaperDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                                       final Boolean updateDatabase,
                                                       final Context context,
                                                       final AppFlexibleAdapter appFlexibleAdapter,
                                                       final View coordinatorLayout,
                                                       final TextView textViewInstruct,
                                                       final ImageView imageViewInstruct,
                                                       Boolean isOnline,
                                                       final AVLoadingIndicatorView avLoadingIndicatorView,
                                                       int isPracticeExam,
                                                       int selectId,
                                                       int questionPaperIsSet) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        mItems.clear();

        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key + "_" + String.valueOf(selectId) + "_" + String.valueOf(isPracticeExam);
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
                    isOnline, selectId, isPracticeExam, questionPaperIsSet);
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
                            isOnline, selectId, isPracticeExam, questionPaperIsSet);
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
                            selectId, isPracticeExam, questionPaperIsSet);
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
                        selectId, isPracticeExam, questionPaperIsSet);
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
                                final int selectId,
                                final int isPracticeExam,
                                final int questionPaperIsSet) {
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
                                , selectId, isPracticeExam, questionPaperIsSet);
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
                                    context, imageViewInstruct, textViewInstruct,
                                    swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                    selectId, isPracticeExam, questionPaperIsSet);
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

                        params.put("select_id", String.valueOf(selectId));
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        params.put("is_practice_exam", String.valueOf(isPracticeExam));
                        Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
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
                                coordinatorLayout, appFlexibleAdapter, false
                                , selectId, isPracticeExam, questionPaperIsSet);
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
                                    context, imageViewInstruct, textViewInstruct,
                                    swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                    selectId, isPracticeExam, questionPaperIsSet);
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

                        params.put("select_id", String.valueOf(selectId));
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        params.put("is_practice_exam", String.valueOf(isPracticeExam));
                        Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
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
                Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                textViewInstruct.setVisibility(View.GONE);
                imageViewInstruct.setVisibility(View.GONE);
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        selectId, isPracticeExam, questionPaperIsSet);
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
                                int selectId,
                                int isPracticeExam,
                                int questionPaperIsSet) {

        Log.v(TAG, "is_practice_exam is "+String.valueOf(isPracticeExam));
        Log.v(TAG, "select_id is "+String.valueOf(selectId));
        Log.v(TAG, "question_paper_is_set is "+String.valueOf(questionPaperIsSet));

        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                String tempKey = key + "_" + String.valueOf(selectId) + "_" + String.valueOf(isPracticeExam);
                General.saveResponse(response, tempKey, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            questionsOfQuestionPaperMainObjectModel = mGson.fromJson(response, QuestionsOfQuestionPaperMainObjectModel.class);
            error = questionsOfQuestionPaperMainObjectModel.isError();
            errorMessage = questionsOfQuestionPaperMainObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (questionsOfQuestionPaperMainObjectModel != null) {

                questionsOfQuestionPaperObjectModel = questionsOfQuestionPaperMainObjectModel.getQuestionsOfQuestionPaperObjectModel();
                if (questionsOfQuestionPaperObjectModel != null) {
                    if (listOfSectionsOfQuestionPaperModel != null) {
                        listOfSectionsOfQuestionPaperModel.clear();
                    }
                    listOfSectionsOfQuestionPaperModel = questionsOfQuestionPaperObjectModel.getListOfSectionsOfQuestionPaperModel();
                    if (listOfSectionsOfQuestionPaperModel != null) {
                        Log.d(TAG, "JSON listOfSectionsOfQuestionPaperModel Response " + String.valueOf(listOfSectionsOfQuestionPaperModel));
                        Log.d(TAG, "JSON listOfSectionsOfQuestionPaperModel Size " + String.valueOf(listOfSectionsOfQuestionPaperModel.size()));
                    }

                    if (listOfQuestionsOfQuestionPaperModel != null) {
                        listOfQuestionsOfQuestionPaperModel.clear();
                    }
                    listOfQuestionsOfQuestionPaperModel = questionsOfQuestionPaperObjectModel.getListOfQuestionsOfQuestionPaperModel();
                    if (listOfQuestionsOfQuestionPaperModel != null) {
                        Log.d(TAG, "JSON listOfQuestionsOfQuestionPaperModel Response " + String.valueOf(listOfQuestionsOfQuestionPaperModel));
                        Log.d(TAG, "JSON listOfQuestionsOfQuestionPaperModel Size " + String.valueOf(listOfQuestionsOfQuestionPaperModel.size()));
                    }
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
            if (listOfSectionsOfQuestionPaperModel != null) {
                int listSizeHeader = listOfSectionsOfQuestionPaperModel.size();
                Log.d(TAG, "listOfSectionsOfQuestionPaperModel listSize " + String.valueOf(listSizeHeader));
                if (listSizeHeader > 0) {
                    for (int j = 0; j < listSizeHeader; j++) {
                        questionsOfQuestionPaperExpandableHeaderItem = new QuestionsOfQuestionPaperExpandableHeaderItem("EH" + j);
                        sectionsOfQuestionPaperModel = listOfSectionsOfQuestionPaperModel.get(j);
                        questionsOfQuestionPaperExpandableHeaderItem.setNumberOfQuestions(sectionsOfQuestionPaperModel.getNumberOfQuestions());
                        questionsOfQuestionPaperExpandableHeaderItem.setErrorMessage(sectionsOfQuestionPaperModel.getErrorMessage());
                        questionsOfQuestionPaperExpandableHeaderItem.setSectionTimeNeeded(sectionsOfQuestionPaperModel.getSectionTimeNeeded());
                        questionsOfQuestionPaperExpandableHeaderItem.setSectionMarks(sectionsOfQuestionPaperModel.getSectionMarks());
                        questionsOfQuestionPaperExpandableHeaderItem.setQuestionTime(sectionsOfQuestionPaperModel.getQuestionTime());
                        questionsOfQuestionPaperExpandableHeaderItem.setQuestionMarks(sectionsOfQuestionPaperModel.getQuestionMarks());
                        questionsOfQuestionPaperExpandableHeaderItem.setNumberOfQuestionSelected(sectionsOfQuestionPaperModel.getNumberOfQuestionSelected());
                        questionsOfQuestionPaperExpandableHeaderItem.setSectionNumber(sectionsOfQuestionPaperModel.getSectionNumber());
                        if (listOfQuestionsOfQuestionPaperModel != null) {
                            int listSize = listOfQuestionsOfQuestionPaperModel.size();
                            Log.d(TAG, "listOfQuestionsOfQuestionPaperModel listSize " + String.valueOf(listSize));
                            if (listSize > 0) {
                                int iterator = 0;
                                for (int i = 0; i < listSize; i++) {
                                    questionsOfQuestionPaperModel = listOfQuestionsOfQuestionPaperModel.get(i);
                                    if (questionsOfQuestionPaperModel.getQuestionPaperSectionId() == sectionsOfQuestionPaperModel.getQuestionPaperSectionId()) {
                                        questionsOfQuestionPaperSubItem = new QuestionsOfQuestionPaperSubItem(questionsOfQuestionPaperExpandableHeaderItem.getId() + "-SB" + i);
                                        questionsOfQuestionPaperSubItem.setRootLayout(View.VISIBLE);
                                        questionsOfQuestionPaperSubItem.setQuestionPaperQuestionId(questionsOfQuestionPaperModel.getQuestionPaperQuestionId());
                                        questionsOfQuestionPaperSubItem.setMarks(questionsOfQuestionPaperModel.getMarks());
                                        questionsOfQuestionPaperSubItem.setChapterTitle(questionsOfQuestionPaperModel.getChapterTitle());
                                        questionsOfQuestionPaperSubItem.setIsLocal(questionsOfQuestionPaperModel.getIsLocal());
                                        questionsOfQuestionPaperSubItem.setUsedCount(questionsOfQuestionPaperModel.getUsedCount());
                                        questionsOfQuestionPaperSubItem.setDifficulty(questionsOfQuestionPaperModel.getDifficulty());
                                        questionsOfQuestionPaperSubItem.setTimeNeeded(questionsOfQuestionPaperModel.getTimeNeeded());
                                        questionsOfQuestionPaperSubItem.setQuestionHasText(questionsOfQuestionPaperModel.getQuestionHasText());
                                        questionsOfQuestionPaperSubItem.setQuestionText(questionsOfQuestionPaperModel.getQuestionText());
                                        questionsOfQuestionPaperSubItem.setAnswerText(questionsOfQuestionPaperModel.getAnswerText());
                                        questionsOfQuestionPaperSubItem.setAnswerHasText(questionsOfQuestionPaperModel.getAnswerHasText());
                                        questionsOfQuestionPaperSubItem.setQuestionHasImage(questionsOfQuestionPaperModel.getQuestionHasImage());
                                        questionsOfQuestionPaperSubItem.setQuestionImageLink(questionsOfQuestionPaperModel.getQuestionImageLink());
                                        questionsOfQuestionPaperSubItem.setAnswerHasImage(questionsOfQuestionPaperModel.getAnswerHasImage());
                                        questionsOfQuestionPaperSubItem.setAnswerImageLink(questionsOfQuestionPaperModel.getAnswerImageLink());
                                        questionsOfQuestionPaperSubItem.setIsMultipleChoice(questionsOfQuestionPaperModel.getIsMultipleChoice());
                                        questionsOfQuestionPaperSubItem.setHasChoiceOne(questionsOfQuestionPaperModel.getHasChoiceOne());
                                        questionsOfQuestionPaperSubItem.setHasChoiceTwo(questionsOfQuestionPaperModel.getHasChoiceTwo());
                                        questionsOfQuestionPaperSubItem.setHasChoiceThree(questionsOfQuestionPaperModel.getHasChoiceThree());
                                        questionsOfQuestionPaperSubItem.setHasChoiceFour(questionsOfQuestionPaperModel.getHasChoiceFour());
                                        questionsOfQuestionPaperSubItem.setChoiceOneText(questionsOfQuestionPaperModel.getChoiceOneText());
                                        questionsOfQuestionPaperSubItem.setChoiceTwoText(questionsOfQuestionPaperModel.getChoiceTwoText());
                                        questionsOfQuestionPaperSubItem.setChoiceThreeText(questionsOfQuestionPaperModel.getChoiceThreeText());
                                        questionsOfQuestionPaperSubItem.setChoiceFourText(questionsOfQuestionPaperModel.getChoiceFourText());
                                        questionsOfQuestionPaperSubItem.setChoiceOneIsAnswer(questionsOfQuestionPaperModel.getChoiceOneIsAnswer());
                                        questionsOfQuestionPaperSubItem.setChoiceTwoIsAnswer(questionsOfQuestionPaperModel.getChoiceTwoIsAnswer());
                                        questionsOfQuestionPaperSubItem.setChoiceThreeIsAnswer(questionsOfQuestionPaperModel.getChoiceThreeIsAnswer());
                                        questionsOfQuestionPaperSubItem.setChoiceFourIsAnswer(questionsOfQuestionPaperModel.getChoiceFourIsAnswer());
                                        questionsOfQuestionPaperSubItem.setSchoolUsedCount(questionsOfQuestionPaperModel.getSchoolUsedCount());
                                        questionsOfQuestionPaperSubItem.setQuestionPaperSectionId(questionsOfQuestionPaperModel.getQuestionPaperSectionId());
                                        questionsOfQuestionPaperSubItem.setQuestionPaperIsSet(questionPaperIsSet);
                                        questionsOfQuestionPaperSubItem.setCoordinatorLayout(coordinatorLayout);
                                        questionsOfQuestionPaperSubItem.setHeader(questionsOfQuestionPaperExpandableHeaderItem);
                                        questionsOfQuestionPaperExpandableHeaderItem.addQuestionsOfQuestionPaperSubItem(questionsOfQuestionPaperSubItem);
                                        iterator++;
                                    }
                                }

                                if (iterator > 0) {
                                    questionsOfQuestionPaperExpandableHeaderItem.setHeaderIsEmpty(0);
                                    mItems.add(questionsOfQuestionPaperExpandableHeaderItem);
                                }else{
                                    questionsOfQuestionPaperExpandableHeaderItem.setHeaderIsEmpty(1);
                                    mItems.add(questionsOfQuestionPaperExpandableHeaderItem);
                                }
                            }
                        }
                    }

                    if(mItems.isEmpty()){
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if(questionPaperIsSet > 0){
                            textViewInstruct.setText("No questions found. Regenerate the question paper in question paper settings.");
                        }else{
                            textViewInstruct.setText("No questions found.\n\nPress the generate button\nto create question paper");
                        }
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }else{
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                        appFlexibleAdapter.updateDataSet(mItems, true);
                    }
                } else {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(questionPaperIsSet > 0){
                        textViewInstruct.setText("No questions found.");
                    }else{
                        textViewInstruct.setText("No questions found.\n\nPress the generate button\nto create question paper");
                    }
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                }
            } else {
                if (updateDatabase) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME
                            + "'s server. Please try again", "warning");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if (!usingSavedResponse) {
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                                selectId, isPracticeExam, questionPaperIsSet);
                        Log.d(TAG, "errorMessage " + errorMessage);
                    }
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        selectId, isPracticeExam, questionPaperIsSet);
                Log.d(TAG, "errorMessage " + errorMessage);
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
                                   int selectId,
                                   int isPracticeExam,
                                   int questionPaperIsSet) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = key + "_" + String.valueOf(selectId) + "_" + String.valueOf(isPracticeExam);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    selectId, isPracticeExam, questionPaperIsSet);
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
