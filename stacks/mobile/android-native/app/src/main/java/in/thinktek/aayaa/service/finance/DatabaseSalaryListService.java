package in.thinktek.aayaa.service.finance;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SALARY_LIST_OF_SALARIES;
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
import in.thinktek.aayaa.model.lists.finances.SalaryModel;
import in.thinktek.aayaa.model.lists.finances.SalaryObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.finance.SalaryListSimpleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseSalaryListService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseSalaryListService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonSalaryList" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + SALARY_LIST_OF_SALARIES;
    private static String url = URL_API + SALARY_LIST_OF_SALARIES;
    private SalaryObjectModel salaryObjectModel;
    private List<SalaryModel> listOfSalaryModel;
    private SalaryModel salaryModel;
    private SalaryListSimpleItem salaryListSimpleItem;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private int updateFrequency = 5000; // 5 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseSalaryListService() {
    }

    /*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createSalaryListDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                             final Boolean updateDatabase,
                                             final Context context,
                                             final AppFlexibleAdapter appFlexibleAdapter,
                                             final View coordinatorLayout,
                                             final TextView textViewInstruct,
                                             final ImageView imageViewInstruct,
                                             Boolean isOnline,
                                             final AVLoadingIndicatorView avLoadingIndicatorView,
                                             String type,
                                             int selectId,
                                             int isCreator) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        String tempKey = key +"_"+ String.valueOf(selectId) +"_"+ String.valueOf(isCreator) +"_"+type;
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
                    isOnline, selectId, isCreator,type);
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
                            isOnline, selectId, isCreator,type);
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
                            selectId, isCreator,type);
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
                        selectId, isCreator,type);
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
                                final int isCreator,
                                final String type) {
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
                                , selectId, isCreator,type);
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
                                    selectId, isCreator,type);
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
                        params.put("user_sub_account_isCreator", USER_SUB_ACCOUNT_TYPE);
                        params.put("public_api_token", PUBLIC_API_TOKEN);
                        params.put("is_prime", IS_PRIME_STRING);
                        params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                        params.put("school_id", String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_isCreator " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        params.put("select_id", String.valueOf(selectId));
                        params.put("type", type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        Log.d(TAG, "type " + type);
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
                                selectId,isCreator,type);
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
                                    selectId,isCreator,type);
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
                        params.put("user_sub_account_isCreator", USER_SUB_ACCOUNT_TYPE);
                        params.put("public_api_token", PUBLIC_API_TOKEN);
                        params.put("is_prime", IS_PRIME_STRING);
                        params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                        params.put("school_id", String.valueOf(SCHOOL_ID));

                        Log.d(TAG, "user_id " + USER_ID);
                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                        Log.d(TAG, "user_sub_account_isCreator " + USER_SUB_ACCOUNT_TYPE);
                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                        params.put("select_id", String.valueOf(selectId));
                        params.put("type", type);
                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                        Log.d(TAG, "type " + type);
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
                        selectId,isCreator,type);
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
                                int isCreator,
                                String type) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                String tempKey = key +"_"+ String.valueOf(selectId) +"_"+ String.valueOf(isCreator) +"_"+type;
                General.saveResponse(response, tempKey, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + tempKey, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            salaryObjectModel = mGson.fromJson(response, SalaryObjectModel.class);
            error = salaryObjectModel.isError();
            errorMessage = salaryObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (salaryObjectModel != null) {
                Log.d(TAG, "JSON salaryObjectModel Response " + String.valueOf(response));

                listOfSalaryModel = salaryObjectModel.getListOfSalaryModel();
                if (listOfSalaryModel != null) {
                    Log.d(TAG, "JSON listOfSalaryModel Response " + String.valueOf(listOfSalaryModel));
                    Log.d(TAG, "JSON listOfSalaryModel Size " + String.valueOf(listOfSalaryModel.size()));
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
            if (listOfSalaryModel != null) {
                int listSize = listOfSalaryModel.size();
                if (listSize > 0) {
                    for (int i = 0; i < listSize; i++) {
                        salaryModel = listOfSalaryModel.get(i);
                        if(salaryModel.getIsTemplate() > 0){
                            salaryListSimpleItem = new SalaryListSimpleItem("SI" + 0);
                            salaryListSimpleItem.setRootLayout(View.VISIBLE);
                            salaryListSimpleItem.setSalaryId(salaryModel.getSalaryId());
                            salaryListSimpleItem.setEarnings(salaryModel.getEarnings());
                            salaryListSimpleItem.setDeductions(salaryModel.getDeductions());
                            salaryListSimpleItem.setNumberOfEarningsComponent(salaryModel.getNumberOfEarningsComponent());
                            salaryListSimpleItem.setNumberOfDeductionsComponent(salaryModel.getNumberOfDeductionsComponent());
                            salaryListSimpleItem.setUserSubAccountType(salaryModel.getUserSubAccountType());
                            salaryListSimpleItem.setUserName(salaryModel.getUserName());
                            salaryListSimpleItem.setUserHasImage(salaryModel.getUserHasImage());
                            salaryListSimpleItem.setUserImageLink(salaryModel.getUserImageLink());
                            salaryListSimpleItem.setUserAbb(salaryModel.getUserAbb());
                            salaryListSimpleItem.setJobTitle(salaryModel.getJobTitle());
                            salaryListSimpleItem.setEarningsTitleOne(salaryModel.getEarningsTitleOne());
                            salaryListSimpleItem.setEarningsAmountOne(salaryModel.getEarningsAmountOne());
                            salaryListSimpleItem.setEarningsTitleTwo(salaryModel.getEarningsTitleTwo());
                            salaryListSimpleItem.setEarningsAmountTwo(salaryModel.getEarningsAmountTwo());
                            salaryListSimpleItem.setEarningsTitleThree(salaryModel.getEarningsTitleThree());
                            salaryListSimpleItem.setEarningsAmountThree(salaryModel.getEarningsAmountThree());
                            salaryListSimpleItem.setEarningsTitleFour(salaryModel.getEarningsTitleFour());
                            salaryListSimpleItem.setEarningsAmountFour(salaryModel.getEarningsAmountFour());
                            salaryListSimpleItem.setEarningsTitleFive(salaryModel.getEarningsTitleFive());
                            salaryListSimpleItem.setEarningsAmountFive(salaryModel.getEarningsAmountFive());
                            salaryListSimpleItem.setEarningsTitleSix(salaryModel.getEarningsTitleSix());
                            salaryListSimpleItem.setEarningsAmountSix(salaryModel.getEarningsAmountSix());
                            salaryListSimpleItem.setEarningsTitleSeven(salaryModel.getEarningsTitleSeven());
                            salaryListSimpleItem.setEarningsAmountSeven(salaryModel.getEarningsAmountSeven());
                            salaryListSimpleItem.setEarningsTitleEight(salaryModel.getEarningsTitleEight());
                            salaryListSimpleItem.setEarningsAmountEight(salaryModel.getEarningsAmountEight());
                            salaryListSimpleItem.setEarningsTitleNine(salaryModel.getEarningsTitleNine());
                            salaryListSimpleItem.setEarningsAmountNine(salaryModel.getEarningsAmountNine());
                            salaryListSimpleItem.setEarningsTitleTen(salaryModel.getEarningsTitleTen());
                            salaryListSimpleItem.setEarningsAmountTen(salaryModel.getEarningsAmountTen());
                            salaryListSimpleItem.setDeductionsTitleOne(salaryModel.getDeductionsTitleOne());
                            salaryListSimpleItem.setDeductionsAmountOne(salaryModel.getDeductionsAmountOne());
                            salaryListSimpleItem.setDeductionsTitleTwo(salaryModel.getDeductionsTitleTwo());
                            salaryListSimpleItem.setDeductionsAmountTwo(salaryModel.getDeductionsAmountTwo());
                            salaryListSimpleItem.setDeductionsTitleThree(salaryModel.getDeductionsTitleThree());
                            salaryListSimpleItem.setDeductionsAmountThree(salaryModel.getDeductionsAmountThree());
                            salaryListSimpleItem.setDeductionsTitleFour(salaryModel.getDeductionsTitleFour());
                            salaryListSimpleItem.setDeductionsAmountFour(salaryModel.getDeductionsAmountFour());
                            salaryListSimpleItem.setDeductionsTitleFive(salaryModel.getDeductionsTitleFive());
                            salaryListSimpleItem.setDeductionsAmountFive(salaryModel.getDeductionsAmountFive());
                            salaryListSimpleItem.setDeductionsTitleSix(salaryModel.getDeductionsTitleSix());
                            salaryListSimpleItem.setDeductionsAmountSix(salaryModel.getDeductionsAmountSix());
                            salaryListSimpleItem.setDeductionsTitleSeven(salaryModel.getDeductionsTitleSeven());
                            salaryListSimpleItem.setDeductionsAmountSeven(salaryModel.getDeductionsAmountSeven());
                            salaryListSimpleItem.setDeductionsTitleEight(salaryModel.getDeductionsTitleEight());
                            salaryListSimpleItem.setDeductionsAmountEight(salaryModel.getDeductionsAmountEight());
                            salaryListSimpleItem.setDeductionsTitleNine(salaryModel.getDeductionsTitleNine());
                            salaryListSimpleItem.setDeductionsAmountNine(salaryModel.getDeductionsAmountNine());
                            salaryListSimpleItem.setDeductionsTitleTen(salaryModel.getDeductionsTitleTen());
                            salaryListSimpleItem.setDeductionsAmountTen(salaryModel.getDeductionsAmountTen());
                            salaryListSimpleItem.setIsTemplate(salaryModel.getIsTemplate());
                            salaryListSimpleItem.setSalaryModel(salaryModel);
                            salaryListSimpleItem.setType(type);
                            salaryListSimpleItem.setIsCreator(isCreator);
                            mItems.add(salaryListSimpleItem);
                        }
                    }


                    for (int i = 0; i < listSize; i++) {
                        salaryModel = listOfSalaryModel.get(i);
                        if(salaryModel.getIsTemplate() == 0){
                            salaryListSimpleItem = new SalaryListSimpleItem("SI" + i + 1);
                            salaryListSimpleItem.setRootLayout(View.VISIBLE);
                            salaryListSimpleItem.setSalaryId(salaryModel.getSalaryId());
                            salaryListSimpleItem.setEarnings(salaryModel.getEarnings());
                            salaryListSimpleItem.setDeductions(salaryModel.getDeductions());
                            salaryListSimpleItem.setNumberOfEarningsComponent(salaryModel.getNumberOfEarningsComponent());
                            salaryListSimpleItem.setNumberOfDeductionsComponent(salaryModel.getNumberOfDeductionsComponent());
                            salaryListSimpleItem.setUserSubAccountType(salaryModel.getUserSubAccountType());
                            salaryListSimpleItem.setUserName(salaryModel.getUserName());
                            salaryListSimpleItem.setUserHasImage(salaryModel.getUserHasImage());
                            salaryListSimpleItem.setUserImageLink(salaryModel.getUserImageLink());
                            salaryListSimpleItem.setUserAbb(salaryModel.getUserAbb());
                            salaryListSimpleItem.setJobTitle(salaryModel.getJobTitle());
                            salaryListSimpleItem.setEarningsTitleOne(salaryModel.getEarningsTitleOne());
                            salaryListSimpleItem.setEarningsAmountOne(salaryModel.getEarningsAmountOne());
                            salaryListSimpleItem.setEarningsTitleTwo(salaryModel.getEarningsTitleTwo());
                            salaryListSimpleItem.setEarningsAmountTwo(salaryModel.getEarningsAmountTwo());
                            salaryListSimpleItem.setEarningsTitleThree(salaryModel.getEarningsTitleThree());
                            salaryListSimpleItem.setEarningsAmountThree(salaryModel.getEarningsAmountThree());
                            salaryListSimpleItem.setEarningsTitleFour(salaryModel.getEarningsTitleFour());
                            salaryListSimpleItem.setEarningsAmountFour(salaryModel.getEarningsAmountFour());
                            salaryListSimpleItem.setEarningsTitleFive(salaryModel.getEarningsTitleFive());
                            salaryListSimpleItem.setEarningsAmountFive(salaryModel.getEarningsAmountFive());
                            salaryListSimpleItem.setEarningsTitleSix(salaryModel.getEarningsTitleSix());
                            salaryListSimpleItem.setEarningsAmountSix(salaryModel.getEarningsAmountSix());
                            salaryListSimpleItem.setEarningsTitleSeven(salaryModel.getEarningsTitleSeven());
                            salaryListSimpleItem.setEarningsAmountSeven(salaryModel.getEarningsAmountSeven());
                            salaryListSimpleItem.setEarningsTitleEight(salaryModel.getEarningsTitleEight());
                            salaryListSimpleItem.setEarningsAmountEight(salaryModel.getEarningsAmountEight());
                            salaryListSimpleItem.setEarningsTitleNine(salaryModel.getEarningsTitleNine());
                            salaryListSimpleItem.setEarningsAmountNine(salaryModel.getEarningsAmountNine());
                            salaryListSimpleItem.setEarningsTitleTen(salaryModel.getEarningsTitleTen());
                            salaryListSimpleItem.setEarningsAmountTen(salaryModel.getEarningsAmountTen());
                            salaryListSimpleItem.setDeductionsTitleOne(salaryModel.getDeductionsTitleOne());
                            salaryListSimpleItem.setDeductionsAmountOne(salaryModel.getDeductionsAmountOne());
                            salaryListSimpleItem.setDeductionsTitleTwo(salaryModel.getDeductionsTitleTwo());
                            salaryListSimpleItem.setDeductionsAmountTwo(salaryModel.getDeductionsAmountTwo());
                            salaryListSimpleItem.setDeductionsTitleThree(salaryModel.getDeductionsTitleThree());
                            salaryListSimpleItem.setDeductionsAmountThree(salaryModel.getDeductionsAmountThree());
                            salaryListSimpleItem.setDeductionsTitleFour(salaryModel.getDeductionsTitleFour());
                            salaryListSimpleItem.setDeductionsAmountFour(salaryModel.getDeductionsAmountFour());
                            salaryListSimpleItem.setDeductionsTitleFive(salaryModel.getDeductionsTitleFive());
                            salaryListSimpleItem.setDeductionsAmountFive(salaryModel.getDeductionsAmountFive());
                            salaryListSimpleItem.setDeductionsTitleSix(salaryModel.getDeductionsTitleSix());
                            salaryListSimpleItem.setDeductionsAmountSix(salaryModel.getDeductionsAmountSix());
                            salaryListSimpleItem.setDeductionsTitleSeven(salaryModel.getDeductionsTitleSeven());
                            salaryListSimpleItem.setDeductionsAmountSeven(salaryModel.getDeductionsAmountSeven());
                            salaryListSimpleItem.setDeductionsTitleEight(salaryModel.getDeductionsTitleEight());
                            salaryListSimpleItem.setDeductionsAmountEight(salaryModel.getDeductionsAmountEight());
                            salaryListSimpleItem.setDeductionsTitleNine(salaryModel.getDeductionsTitleNine());
                            salaryListSimpleItem.setDeductionsAmountNine(salaryModel.getDeductionsAmountNine());
                            salaryListSimpleItem.setDeductionsTitleTen(salaryModel.getDeductionsTitleTen());
                            salaryListSimpleItem.setDeductionsAmountTen(salaryModel.getDeductionsAmountTen());
                            salaryListSimpleItem.setIsTemplate(salaryModel.getIsTemplate());
                            salaryListSimpleItem.setSalaryModel(salaryModel);
                            salaryListSimpleItem.setType(type);
                            salaryListSimpleItem.setIsCreator(isCreator);
                            mItems.add(salaryListSimpleItem);
                        }
                    }

                    appFlexibleAdapter.updateDataSet(mItems, true);

                    if (mItems.isEmpty()) {
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        textViewInstruct.setText("No salaries found.");
                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    } else {
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }
                } else {
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    textViewInstruct.setText("No salaries found.");
                    textViewInstruct.setTypeface(mTypefaceHeading);
                    textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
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
                                selectId,isCreator,type);
                    }
                    Log.d(TAG, "errorMessage " + errorMessage);
                }
            }
        } else {
            if (!usingSavedResponse) {
                usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, avLoadingIndicatorView, updateDatabase,
                        selectId,isCreator,type);
            }
            Log.d(TAG, "Error " + errorMessage);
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
                                   int isCreator,
                                   String type) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";
        String tempKey = key +"_"+ String.valueOf(selectId) +"_"+ String.valueOf(isCreator) +"_"+type;
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();
            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter,
                    true, selectId,isCreator,type);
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

    public void setSnackbar(final View coordinatorLayout, final String message, String isCreator) {
        Snackbar snackbar;
        switch (String.valueOf(isCreator)) {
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
