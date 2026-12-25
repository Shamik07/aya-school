package in.thinktek.aayaa.service.social;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.CONTACTS_LIST_OF_MY_CONTACTS;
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

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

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
import in.thinktek.aayaa.model.lists.social.contact.ContactsMainObjectModel;
import in.thinktek.aayaa.model.lists.social.contact.ContactsObjectModel;
import in.thinktek.aayaa.model.lists.social.contact.ContactsRequestsModel;
import in.thinktek.aayaa.model.lists.social.contact.ContactsUserModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.viewholder.social.contacts.ContactsExpandableHeaderItem;
import in.thinktek.aayaa.viewholder.social.contacts.ContactsSubItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class DatabaseContactsService {
    private static SharedPreferences sharedPreferences;
    public static final String TAG = DatabaseContactsService.class.getSimpleName();
    public List<AbstractFlexibleItem> mItems = new ArrayList<AbstractFlexibleItem>();
    private static String key = "jsonListOfMyContacts" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
            String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + CONTACTS_LIST_OF_MY_CONTACTS;
    private static final String url = URL_API + CONTACTS_LIST_OF_MY_CONTACTS;
    private static ContactsMainObjectModel contactsMainObjectModel;
    private List<ContactsRequestsModel> listContactsRequestsModel;
    private List<ContactsUserModel> listContactsFixedModel;
    private List<ContactsUserModel> listContactsOtherModel;
    private static Boolean error = true;  /// CHANGE THIS
    private String errorMessage;
    private static final int updateFrequency = 20000; // 20 seconds
    private boolean showSavedDataMessage = false;

    public DatabaseContactsService() {
    }

    /*
     * List of expandable items (headers/sections) with SubItems with Header attached.
     */
    private static void performInitialCall(final Context context){
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if(IS_COMPRESSED > 0){
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Initialized response " + response);

                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();

                    if (!response.isEmpty()) {
                        contactsMainObjectModel = mGson.fromJson(response, ContactsMainObjectModel.class);
                        error = contactsMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            General.saveResponse(response, key, context);
                            long timeRightNow = Calendar.getInstance().getTimeInMillis();
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putLong("api_call_time_" + key, timeRightNow);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
                        contactsMainObjectModel = mGson.fromJson(response, ContactsMainObjectModel.class);
                        error = contactsMainObjectModel.isError();
                        if (error == null) {
                            error = true;
                        }else if(!error){
                            General.saveResponse(response, key, context);
                            long timeRightNow = Calendar.getInstance().getTimeInMillis();
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putLong("api_call_time_" + key, timeRightNow);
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    public void createContactsDatabase(final SwipeRefreshLayout swipeRefreshLayout,
                                       final Boolean updateDatabase,
                                       final Context context,
                                       final AppFlexibleAdapter appFlexibleAdapter,
                                       final View coordinatorLayout,
                                       final TextView textViewInstruct,
                                       final ImageView imageViewInstruct,
                                       Boolean isOnline,
                                       final AVLoadingIndicatorView avLoadingIndicatorView) {

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

        mItems.clear();
        appFlexibleAdapter.updateDataSet(mItems, true);
        General.setRefreshingImageAndText(imageViewInstruct, textViewInstruct, context);

        avLoadingIndicatorView.show();
        imageViewInstruct.setVisibility(View.GONE);
        avLoadingIndicatorView.setVisibility(View.VISIBLE);

        int hasContacts = sharedPreferences.getInt("user_has_contact", 0);
        if(hasContacts > 0){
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
                        isOnline);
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
                                isOnline);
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
                                updateDatabase);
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
                            avLoadingIndicatorView, updateDatabase);
                }
            }
        }else{
            setSnackbar(coordinatorLayout,"Your institute has not activated this feature yet !", "warning");
            textViewInstruct.setVisibility(View.VISIBLE);
            imageViewInstruct.setVisibility(View.GONE);
            textViewInstruct.setText("Your institute has not activated this feature yet.\nPlease contact your institute or\n"+APP_NAME+" team for further questions");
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
                                Boolean isOnline) {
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
                            appFlexibleAdapter.notifyDataSetChanged();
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
                            appFlexibleAdapter.notifyDataSetChanged();
                            appFlexibleAdapter.updateDataSet(mItems, true);
                        } else {
                            /// Backup Cached Use SavedPreference JSON ///
                            Log.d(TAG, "onErrorResponse updateDatabase " + updateDatabase + " " + errorMessage);
                            textViewInstruct.setVisibility(View.GONE);
                            imageViewInstruct.setVisibility(View.GONE);
                            usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                    context, imageViewInstruct, textViewInstruct, swipeRefreshLayout,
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
                appFlexibleAdapter.notifyDataSetChanged();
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

        if (!response.isEmpty()) {
            if (!usingSavedResponse) {
                General.saveResponse(response, key, context);
                long timeRightNow = Calendar.getInstance().getTimeInMillis();
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("api_call_time_" + key, timeRightNow);
                editor.apply();
            }

            textViewInstruct.setVisibility(View.GONE);
            mItems.clear();

            contactsMainObjectModel = mGson.fromJson(response, ContactsMainObjectModel.class);
            ContactsObjectModel contactsObjectModel = contactsMainObjectModel.getContactsObjectModel();
            error = contactsMainObjectModel.isError();
            errorMessage = contactsMainObjectModel.getErrorMessage();

            if (error == null) {
                error = true;
            }

            if (contactsObjectModel != null) {
                Log.d(TAG, "JSON contactsObjectModel Response " + String.valueOf(response));

                if (listContactsRequestsModel != null) {
                    listContactsRequestsModel.clear();
                }
                listContactsRequestsModel = contactsObjectModel.getListOfContactsRequestsModel();
                Log.d(TAG, "JSON listContactsRequestsModel Response " + String.valueOf(listContactsRequestsModel));
                Log.d(TAG, "JSON listContactsRequestsModel Size " + String.valueOf(listContactsRequestsModel.size()));

                if (listContactsFixedModel != null) {
                    listContactsFixedModel.clear();
                }
                listContactsFixedModel = contactsObjectModel.getListOfContactsUserModel();
                Log.d(TAG, "JSON listContactsFixedModel Response " + String.valueOf(listContactsFixedModel));
                Log.d(TAG, "JSON listContactsFixedModel Size " + String.valueOf(listContactsFixedModel.size()));

                if (listContactsOtherModel != null) {
                    listContactsOtherModel.clear();
                }
                listContactsOtherModel = contactsObjectModel.getListOfContactsOtherModel();
                Log.d(TAG, "JSON listContactsOtherModel Response " + String.valueOf(listContactsOtherModel));
                Log.d(TAG, "JSON listContactsOtherModel Size " + String.valueOf(listContactsOtherModel.size()));

            } else {
                if (error == null) {
                    error = true;
                }

                if (updateDatabase) {
                    setSnackbar(coordinatorLayout,"There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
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
            if (listContactsRequestsModel != null || listContactsFixedModel != null || listContactsOtherModel != null) {
                int numberOfHeaders = 3;
                for (int i = 1; i <= numberOfHeaders; i++) {
                    ContactsSubItem contactsSubItem;
                    ContactsExpandableHeaderItem contactsExpandableHeaderItem;
                    switch (i) {
                        case 1:
                            if (listContactsRequestsModel != null) {
                                int listSize = listContactsRequestsModel.size();
                            int iterator = 0;
                            if (listSize > 0) {
                                contactsExpandableHeaderItem = new ContactsExpandableHeaderItem("EH" + i);
                                for (int j = 0; j < listSize; j++) {
                                    ContactsRequestsModel contactsRequestsModel = listContactsRequestsModel.get(j);
                                    contactsSubItem = new ContactsSubItem(contactsExpandableHeaderItem.getId() + "-SB" + j);
                                    contactsSubItem.setContactRequestId(contactsRequestsModel.getContactRequestId());
                                    contactsSubItem.setUserSubAccountType(contactsRequestsModel.getUserSubAccountType());
                                    contactsSubItem.setUserName(contactsRequestsModel.getUserName());
                                    contactsSubItem.setUserEmail(contactsRequestsModel.getUserEmail());
                                    contactsSubItem.setUserStatus(contactsRequestsModel.getUserStatus());
                                    contactsSubItem.setUserAbb(contactsRequestsModel.getUserAbb());
                                    contactsSubItem.setUserHasProfilePic(contactsRequestsModel.getUserHasProfilePic());
                                    contactsSubItem.setUserProfilePic(contactsRequestsModel.getUserProfilePic());
                                    contactsSubItem.setUserRectanglePicLink(contactsRequestsModel.getUserProfilePicRectangle());
                                    contactsSubItem.setUserOnline(contactsRequestsModel.getUserOnline());
                                    contactsSubItem.setUserLastSeen(contactsRequestsModel.getUserLastSeen());
                                    contactsSubItem.setUserPrimeId(contactsRequestsModel.getUserPrimeId());
                                    contactsSubItem.setUserAccountId(contactsRequestsModel.getUserAccountId());
                                    contactsSubItem.setHeaderType("Requests");
                                    contactsSubItem.setHeader(contactsExpandableHeaderItem);
                                    contactsExpandableHeaderItem.addContactsSubItem(contactsSubItem);
                                    iterator++;
                                }
                                if (iterator > 0) {
                                    contactsExpandableHeaderItem.setHeaderType("Requests");
                                    mItems.add(contactsExpandableHeaderItem);
                                    appFlexibleAdapter.notifyItemInserted(i);
                                }
                            }
                        }
                        break;

                        case 2:
                            if (listContactsFixedModel != null) {
                                int listSize = listContactsFixedModel.size();
                                int iterator = 0;
                                if (listSize > 0) {
                                    contactsExpandableHeaderItem = new ContactsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        ContactsUserModel contactsFixedModel = listContactsFixedModel.get(j);
                                        contactsSubItem = new ContactsSubItem(contactsExpandableHeaderItem.getId() + "-SB" + j);
                                        contactsSubItem.setContactId(contactsFixedModel.getContactId());
                                        contactsSubItem.setIsFixed(contactsFixedModel.getIsFixed());
                                        contactsSubItem.setHasChat(contactsFixedModel.getHasChat());
                                        contactsSubItem.setChatId(contactsFixedModel.getChatId());
                                        contactsSubItem.setChatRoom(contactsFixedModel.getChatRoom());
                                        contactsSubItem.setUserSubAccountType(contactsFixedModel.getUserSubAccountType());
                                        contactsSubItem.setUserName(contactsFixedModel.getUserName());
                                        contactsSubItem.setUserEmail(contactsFixedModel.getUserEmail());
                                        contactsSubItem.setUserStatus(contactsFixedModel.getUserStatus());
                                        contactsSubItem.setUserAbb(contactsFixedModel.getUserAbb());
                                        contactsSubItem.setUserHasProfilePic(contactsFixedModel.getUserHasProfilePic());
                                        contactsSubItem.setUserProfilePic(contactsFixedModel.getUserProfilePic());
                                        contactsSubItem.setUserRectanglePicLink(contactsFixedModel.getUserProfilePicRectangle());
                                        contactsSubItem.setUserOnline(contactsFixedModel.getUserOnline());
                                        contactsSubItem.setUserLastSeen(contactsFixedModel.getUserLastSeen());
                                        contactsSubItem.setUserPrimeId(contactsFixedModel.getUserPrimeId());
                                        contactsSubItem.setUserAccountId(contactsFixedModel.getUserAccountId());
                                        contactsSubItem.setHeaderType("Fixed");
                                        contactsSubItem.setHeader(contactsExpandableHeaderItem);
                                        contactsExpandableHeaderItem.addContactsSubItem(contactsSubItem);
                                        iterator++;
                                    }
                                    if (iterator > 0) {
                                        contactsExpandableHeaderItem.setHeaderType("Fixed");
                                        mItems.add(contactsExpandableHeaderItem);
                                        appFlexibleAdapter.notifyItemInserted(i);
                                    }
                                }
                            }
                            break;

                        case 3:
                            if (listContactsOtherModel != null) {
                                int listSize = listContactsOtherModel.size();
                                int iterator = 0;
                                if (listSize > 0) {
                                    contactsExpandableHeaderItem = new ContactsExpandableHeaderItem("EH" + i);
                                    for (int j = 0; j < listSize; j++) {
                                        ContactsUserModel contactsOtherModel = listContactsOtherModel.get(j);
                                        contactsSubItem = new ContactsSubItem(contactsExpandableHeaderItem.getId() + "-SB" + j);
                                        contactsSubItem.setContactId(contactsOtherModel.getContactId());
                                        contactsSubItem.setIsFixed(contactsOtherModel.getIsFixed());
                                        contactsSubItem.setHasChat(contactsOtherModel.getHasChat());
                                        contactsSubItem.setChatId(contactsOtherModel.getChatId());
                                        contactsSubItem.setChatRoom(contactsOtherModel.getChatRoom());
                                        contactsSubItem.setUserSubAccountType(contactsOtherModel.getUserSubAccountType());
                                        contactsSubItem.setUserName(contactsOtherModel.getUserName());
                                        contactsSubItem.setUserEmail(contactsOtherModel.getUserEmail());
                                        contactsSubItem.setUserStatus(contactsOtherModel.getUserStatus());
                                        contactsSubItem.setUserAbb(contactsOtherModel.getUserAbb());
                                        contactsSubItem.setUserHasProfilePic(contactsOtherModel.getUserHasProfilePic());
                                        contactsSubItem.setUserProfilePic(contactsOtherModel.getUserProfilePic());
                                        contactsSubItem.setUserRectanglePicLink(contactsOtherModel.getUserProfilePicRectangle());
                                        contactsSubItem.setUserOnline(contactsOtherModel.getUserOnline());
                                        contactsSubItem.setUserLastSeen(contactsOtherModel.getUserLastSeen());
                                        contactsSubItem.setUserPrimeId(contactsOtherModel.getUserPrimeId());
                                        contactsSubItem.setUserAccountId(contactsOtherModel.getUserAccountId());
                                        contactsSubItem.setHeaderType("All");
                                        contactsSubItem.setHeader(contactsExpandableHeaderItem);
                                        contactsExpandableHeaderItem.addContactsSubItem(contactsSubItem);
                                        iterator++;
                                    }
                                    if (iterator > 0) {
                                        contactsExpandableHeaderItem.setHeaderType("All");
                                        mItems.add(contactsExpandableHeaderItem);
                                        appFlexibleAdapter.notifyItemInserted(i);
                                    }
                                }
                            }
                            break;

                        default: {
                            setSnackbar(coordinatorLayout, "Oops something went wrong here", "warning");
                        }break;
                    }
                }
                appFlexibleAdapter.notifyDataSetChanged();
                appFlexibleAdapter.updateDataSet(mItems, true);
            } else {
                if (updateDatabase) {
                    if (showSavedDataMessage) {
                        setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                    }
                    textViewInstruct.setVisibility(View.VISIBLE);
                    imageViewInstruct.setVisibility(View.VISIBLE);
                    General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
                } else {
                    if(!usingSavedResponse){
                        usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                                context, imageViewInstruct, textViewInstruct,
                                swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
                        Log.d(TAG, "Reached here 12 ");
                    }
                }
            }
        } else {
            if (updateDatabase) {
                if (showSavedDataMessage) {
                    setSnackbar(coordinatorLayout, "There was a problem communicating with " + APP_NAME + "'s server. Please try again", "warning");
                }
                textViewInstruct.setVisibility(View.VISIBLE);
                imageViewInstruct.setVisibility(View.VISIBLE);
                General.setServerErrorImageAndText(imageViewInstruct, textViewInstruct, context);
            } else {
                if(!usingSavedResponse){
                    usingSavedResponse(appFlexibleAdapter, coordinatorLayout,
                            context, imageViewInstruct, textViewInstruct,
                            swipeRefreshLayout, avLoadingIndicatorView, updateDatabase);
                    Log.d(TAG, "Reached here 12 ");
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
