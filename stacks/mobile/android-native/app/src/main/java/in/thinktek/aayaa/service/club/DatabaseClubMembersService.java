package in.thinktek.aayaa.service.club;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_LIST_OF_MEMBERS_CLUB;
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
import in.thinktek.aayaa.model.lists.social.club.ClubMembersModel;
import in.thinktek.aayaa.model.lists.social.club.ClubMembersObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.social.club.ClubMembersExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.social.club.ClubMembersSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseClubMembersService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseClubMembersService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonClubMembers" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + CLUB_LIST_OF_MEMBERS_CLUB;
    private static String url = URL_API + CLUB_LIST_OF_MEMBERS_CLUB;
    private static ClubMembersObjectModel clubMembersObjectModel;
    private List<ClubMembersModel> listOfClubMembersModel;
    private static Boolean error = true;
    private String errorMessage;
    private int numberOfHeaders = 3;
    private ClubMembersExpandableHeaderItem pendingClubMembersExpandableHeaderItem;
    private ClubMembersSubItem pendingClubMembersSubItem;
    private ClubMembersModel pendingClubMembersModel;
    private ClubMembersExpandableHeaderItem adminsClubMembersExpandableHeaderItem;
    private ClubMembersSubItem adminsClubMembersSubItem;
    private ClubMembersModel adminsClubMembersModel;
    private ClubMembersExpandableHeaderItem othersClubMembersExpandableHeaderItem;
    private ClubMembersSubItem othersClubMembersSubItem;
    private ClubMembersModel othersClubMembersModel;
    private static int updateFrequency = 30000; // 30 sec
    private boolean showSavedDataMessage = false;

    public DatabaseClubMembersService() {
    }

	/*-------------------*/
    /* DATABASE CREATION */
    /*-------------------*/
    private static void performInitialCall(final Context context,
                                           final int clubId) {
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        clubMembersObjectModel = mGson.fromJson(response, ClubMembersObjectModel.class);
                        error = clubMembersObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key  +"_"+ String.valueOf(clubId);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("club_id", String.valueOf(clubId));
                    Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        clubMembersObjectModel = mGson.fromJson(response, ClubMembersObjectModel.class);
                        error = clubMembersObjectModel.isError();
                        if (error == null) {
                            error = true;
                        } else if (!error) {
                            String tempKey = key  +"_"+ String.valueOf(clubId);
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

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("club_id", String.valueOf(clubId));
                    Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }


    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    public void createClubMembersDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                          final Boolean updateDatabase,
                                          final Context context,
                                          final AppFlexibleAdapter appFlexibleAdapter,
                                          final View coordinatorLayout,
                                          final TextView textViewInstruct,
                                          final ImageView imageViewInstruct,
                                          Boolean isOnline,
                                          final AVLoadingIndicatorView avLoadingIndicatorView,
                                          final int clubId,
                                          final int isAdmin) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        mItems.clear();
        
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        long timeRightNow = Calendar.getInstance().getTimeInMillis();
        Log.d(TAG, "cache timeRightNow " + String.valueOf(timeRightNow));
        String tempKey = key  +"_"+ String.valueOf(clubId);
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
                    isOnline,clubId,isAdmin);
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
                            isOnline,clubId,isAdmin);
                } else {
                    /*Cache*/
                    Log.d(TAG, "Using cache 1");
                    showSavedDataMessage = false;
                    swipeRefreshLayout.setRefreshing(false);
                    textViewInstruct.setVisibility(View.GONE);
                    imageViewInstruct.setVisibility(View.GONE);
                    avLoadingIndicatorView.hide();
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout, context,
                            imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout,updateDatabase,avLoadingIndicatorView,
                            clubId,isAdmin);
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
                        imageViewInstruct, textViewInstruct, swipeRefreshLayout,
                        updateDatabase, avLoadingIndicatorView,
                        clubId,isAdmin);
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
                                final int clubId,
                                final int isAdmin) {
        if (isOnline) {
            VOLLEY_CONNECTION_ATTEMPT_NUMBER =0;
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response " + response);
                        onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                                avLoadingIndicatorView, response, context, updateDatabase,
                                coordinatorLayout, appFlexibleAdapter,false,
                                clubId,isAdmin);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    clubId,isAdmin);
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

                        params.put("club_id", String.valueOf(clubId));
                        Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                                coordinatorLayout, appFlexibleAdapter, false,
                                clubId,isAdmin);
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
                                    imageViewInstruct, textViewInstruct,  swipeRefreshLayout,
                                    updateDatabase, avLoadingIndicatorView,
                                    clubId,isAdmin);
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

                        params.put("club_id", String.valueOf(clubId));
                        Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        clubId,isAdmin);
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
                                int clubId,
                                int isAdmin) {
        swipeRefreshLayout.setRefreshing(false);

        textViewInstruct.setVisibility(View.GONE);
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.hide();

        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();

        if (!response.isEmpty()) {
            clubMembersObjectModel = mGson.fromJson(response, ClubMembersObjectModel.class);
            error = clubMembersObjectModel.isError();
            errorMessage = clubMembersObjectModel.getErrorMessage();
            if (error == null) {
                error = true;
            }

            if(!error){
                if(!usingSavedResponse){
                    String tempKey = key  +"_"+ String.valueOf(clubId);
                    General.saveResponse(response, tempKey, context);

                    long timeRightNow = Calendar.getInstance().getTimeInMillis();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("api_call_time_" + tempKey, timeRightNow);
                    editor.apply();
                }
            }

            if (clubMembersObjectModel != null) {
                Log.d(TAG, "JSON AssignPlanPeopleListObjectModel Response " + String.valueOf(response));

                listOfClubMembersModel = clubMembersObjectModel.getListOfClubMembersModel();
                if (listOfClubMembersModel != null) {
                    Log.d(TAG, "JSON listOfClubMembersModel Response " + String.valueOf(listOfClubMembersModel));
                    Log.d(TAG, "JSON listOfClubMembersModel Size " + String.valueOf(listOfClubMembersModel.size()));
                } else {
                    error = true;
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
            if (listOfClubMembersModel != null) {
                int listSize = listOfClubMembersModel.size();
                Log.d(TAG, "listOfClubMembersModel listSize " + String.valueOf(listSize));
                if (listSize > 0) {
                    for (int i = 1; i <= numberOfHeaders; i++) {
                        switch (i) {
                            case 1: {
                                int iterator = 0;
                                pendingClubMembersExpandableHeaderItem = new ClubMembersExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    pendingClubMembersModel = listOfClubMembersModel.get(j);
                                    if(pendingClubMembersModel.getIsPending() > 0){
                                        pendingClubMembersSubItem = new ClubMembersSubItem(pendingClubMembersExpandableHeaderItem.getId() + "-SB" + j);
                                        pendingClubMembersSubItem.setRootLayout(View.VISIBLE);
                                        pendingClubMembersSubItem.setClubMemberId(pendingClubMembersModel.getClubMemberId());
                                        pendingClubMembersSubItem.setIsAdmin(pendingClubMembersModel.getIsAdmin());
                                        pendingClubMembersSubItem.setApprovedByAdminUserName(pendingClubMembersModel.getApprovedByAdminUserName());
                                        pendingClubMembersSubItem.setClubMemberUserPrimeId(pendingClubMembersModel.getClubMemberUserPrimeId());
                                        pendingClubMembersSubItem.setClubMemberUserAccountId(pendingClubMembersModel.getClubMemberUserAccountId());
                                        pendingClubMembersSubItem.setClubMemberUserSubAccountType(pendingClubMembersModel.getClubMemberUserSubAccountType());
                                        pendingClubMembersSubItem.setClubMemberUserName(pendingClubMembersModel.getClubMemberUserName());
                                        pendingClubMembersSubItem.setClubMemberUserHasImage(pendingClubMembersModel.getClubMemberUserHasImage());
                                        pendingClubMembersSubItem.setClubMemberUserImageLink(pendingClubMembersModel.getClubMemberUserImageLink());
                                        pendingClubMembersSubItem.setClubMemberUserAbb(pendingClubMembersModel.getClubMemberUserAbb());
                                        pendingClubMembersSubItem.setMemberSince(pendingClubMembersModel.getMemberSince());
                                        pendingClubMembersSubItem.setClubMemberUserIsOnline(pendingClubMembersModel.getClubMemberUserIsOnline());
                                        pendingClubMembersSubItem.setUserIsAClubMember(pendingClubMembersModel.getUserIsAClubMember());
                                        pendingClubMembersSubItem.setUserIsAClubAdmin(isAdmin);
                                        pendingClubMembersSubItem.setIsPending(pendingClubMembersModel.getIsPending());
                                        pendingClubMembersSubItem.setCoordinatorLayout(coordinatorLayout);
                                        pendingClubMembersSubItem.setContext(context);
                                        pendingClubMembersSubItem.setHeader(pendingClubMembersExpandableHeaderItem);
                                        pendingClubMembersExpandableHeaderItem.addClubMembersSubItem(pendingClubMembersSubItem);
                                        iterator++;
                                    }
                                }
                                if (iterator == 0) {
                                    /*Do nothing*/
                                } else {
                                    pendingClubMembersExpandableHeaderItem.setHeaderType("Pending");
                                    mItems.add(pendingClubMembersExpandableHeaderItem);
                                }
                            }break;

                            case 2: {
                                int iterator = 0;
                                adminsClubMembersExpandableHeaderItem = new ClubMembersExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    adminsClubMembersModel = listOfClubMembersModel.get(j);
                                    if(adminsClubMembersModel.getIsAdmin() > 0 &&
                                            adminsClubMembersModel.getIsPending() == 0){
                                        adminsClubMembersSubItem = new ClubMembersSubItem(adminsClubMembersExpandableHeaderItem.getId() + "-SB" + j);
                                        adminsClubMembersSubItem.setRootLayout(View.VISIBLE);
                                        adminsClubMembersSubItem.setClubMemberId(adminsClubMembersModel.getClubMemberId());
                                        adminsClubMembersSubItem.setIsAdmin(adminsClubMembersModel.getIsAdmin());
                                        adminsClubMembersSubItem.setApprovedByAdminUserName(adminsClubMembersModel.getApprovedByAdminUserName());
                                        adminsClubMembersSubItem.setClubMemberUserPrimeId(adminsClubMembersModel.getClubMemberUserPrimeId());
                                        adminsClubMembersSubItem.setClubMemberUserAccountId(adminsClubMembersModel.getClubMemberUserAccountId());
                                        adminsClubMembersSubItem.setClubMemberUserSubAccountType(adminsClubMembersModel.getClubMemberUserSubAccountType());
                                        adminsClubMembersSubItem.setClubMemberUserName(adminsClubMembersModel.getClubMemberUserName());
                                        adminsClubMembersSubItem.setClubMemberUserHasImage(adminsClubMembersModel.getClubMemberUserHasImage());
                                        adminsClubMembersSubItem.setClubMemberUserImageLink(adminsClubMembersModel.getClubMemberUserImageLink());
                                        adminsClubMembersSubItem.setClubMemberUserAbb(adminsClubMembersModel.getClubMemberUserAbb());
                                        adminsClubMembersSubItem.setMemberSince(adminsClubMembersModel.getMemberSince());
                                        adminsClubMembersSubItem.setClubMemberUserIsOnline(adminsClubMembersModel.getClubMemberUserIsOnline());
                                        adminsClubMembersSubItem.setUserIsAClubMember(adminsClubMembersModel.getUserIsAClubMember());
                                        adminsClubMembersSubItem.setUserIsAClubAdmin(isAdmin);
                                        adminsClubMembersSubItem.setIsPending(adminsClubMembersModel.getIsPending());
                                        adminsClubMembersSubItem.setCoordinatorLayout(coordinatorLayout);
                                        adminsClubMembersSubItem.setHeader(adminsClubMembersExpandableHeaderItem);
                                        adminsClubMembersExpandableHeaderItem.addClubMembersSubItem(adminsClubMembersSubItem);
                                        iterator++;
                                    }
                                }
                                if (iterator == 0) {
                                    /*Do nothing*/
                                } else {
                                    adminsClubMembersExpandableHeaderItem.setHeaderType("Admin");
                                    mItems.add(adminsClubMembersExpandableHeaderItem);
                                }
                            }break;

                            case 3: {
                                int iterator = 0;
                                othersClubMembersExpandableHeaderItem = new ClubMembersExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    othersClubMembersModel = listOfClubMembersModel.get(j);
                                    if (othersClubMembersModel.getIsAdmin() == 0 &&
                                            othersClubMembersModel.getIsPending() == 0) {
                                        othersClubMembersSubItem = new ClubMembersSubItem(othersClubMembersExpandableHeaderItem.getId() + "-SB" + j);
                                        othersClubMembersSubItem.setRootLayout(View.VISIBLE);
                                        othersClubMembersSubItem.setClubMemberId(othersClubMembersModel.getClubMemberId());
                                        othersClubMembersSubItem.setIsAdmin(othersClubMembersModel.getIsAdmin());
                                        othersClubMembersSubItem.setApprovedByAdminUserName(othersClubMembersModel.getApprovedByAdminUserName());
                                        othersClubMembersSubItem.setClubMemberUserPrimeId(othersClubMembersModel.getClubMemberUserPrimeId());
                                        othersClubMembersSubItem.setClubMemberUserAccountId(othersClubMembersModel.getClubMemberUserAccountId());
                                        othersClubMembersSubItem.setClubMemberUserSubAccountType(othersClubMembersModel.getClubMemberUserSubAccountType());
                                        othersClubMembersSubItem.setClubMemberUserName(othersClubMembersModel.getClubMemberUserName());
                                        othersClubMembersSubItem.setClubMemberUserHasImage(othersClubMembersModel.getClubMemberUserHasImage());
                                        othersClubMembersSubItem.setClubMemberUserImageLink(othersClubMembersModel.getClubMemberUserImageLink());
                                        othersClubMembersSubItem.setClubMemberUserAbb(othersClubMembersModel.getClubMemberUserAbb());
                                        othersClubMembersSubItem.setMemberSince(othersClubMembersModel.getMemberSince());
                                        othersClubMembersSubItem.setClubMemberUserIsOnline(othersClubMembersModel.getClubMemberUserIsOnline());
                                        othersClubMembersSubItem.setUserIsAClubMember(othersClubMembersModel.getUserIsAClubMember());
                                        othersClubMembersSubItem.setUserIsAClubAdmin(isAdmin);
                                        othersClubMembersSubItem.setIsPending(othersClubMembersModel.getIsPending());
                                        othersClubMembersSubItem.setCoordinatorLayout(coordinatorLayout);
                                        othersClubMembersSubItem.setHeader(othersClubMembersExpandableHeaderItem);
                                        othersClubMembersExpandableHeaderItem.addClubMembersSubItem(othersClubMembersSubItem);
                                        iterator++;
                                    }
                                }
                                if (iterator == 0) {
                                    /*Do nothing*/
                                } else {
                                    othersClubMembersExpandableHeaderItem.setHeaderType("Members");
                                    mItems.add(othersClubMembersExpandableHeaderItem);
                                }
                            }break;
                        }
                    }

                    appFlexibleAdapter.updateDataSet(mItems, true);

                    if(mItems.isEmpty()){
                        textViewInstruct.setVisibility(View.VISIBLE);
                        imageViewInstruct.setVisibility(View.GONE);
                        if(isAdmin > 0){
                            textViewInstruct.setText("No users found in this club."+"\n"+"Press the add button\nto add a new member");
                        }else{
                            textViewInstruct.setText("No users found in this club.");
                        }

                        textViewInstruct.setTypeface(mTypefaceHeading);
                        textViewInstruct.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
                    }else{
                        textViewInstruct.setVisibility(View.GONE);
                        imageViewInstruct.setVisibility(View.GONE);
                    }
                }else{
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.GONE);
                    if(isAdmin > 0){
                        textViewInstruct.setText("No users found in this club."+"\n"+"Press the add button\nto add a new member");
                    }else{
                        textViewInstruct.setText("No users found in this club.");
                    }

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
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                                clubId,isAdmin);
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
                        context, imageViewInstruct, textViewInstruct,
                        swipeRefreshLayout, updateDatabase, avLoadingIndicatorView,
                        clubId,isAdmin);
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
                                   SwipeRefreshLayout swipeRefreshLayout,
                                   Boolean updateDatabase,
                                   AVLoadingIndicatorView avLoadingIndicatorView,
                                   int clubId,
                                   int isAdmin){
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        String defaultValue = "Empty";

        String tempKey = key  +"_"+ String.valueOf(clubId);
        String response = sharedPreferences.getString(tempKey, defaultValue);
        Log.d(TAG, "JSON Saved Response " + response);
        if (!response.equals(defaultValue)) {
            mItems.clear();

            onResponseBody(swipeRefreshLayout, textViewInstruct, imageViewInstruct,
                    avLoadingIndicatorView, response, context, updateDatabase,
                    coordinatorLayout, appFlexibleAdapter, true,
                    clubId, isAdmin);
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
