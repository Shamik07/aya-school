package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.CHAT_CREATE_CONTACT_CHAT;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CONTACTS_ADD_CONTACT;
import static in.thinktek.aayaa.tools.AppConstants.CONTACTS_BLOCK_CONTACT;
import static in.thinktek.aayaa.tools.AppConstants.CONTACTS_CONNECTION_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.CONTACTS_VIEW_CONTACT;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.github.clans.fab.FloatingActionMenu;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.IndividualContactViewModel;
import in.thinktek.aayaa.model.individual.IndividualContactViewObjectModel;
import in.thinktek.aayaa.model.response.ResponseChatModel;
import in.thinktek.aayaa.model.response.ResponseChatObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.chat.ChatActivity;

public class UserProfileViewActivity extends AppCompatActivity {

    private static final String TAG = UserProfileViewActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewAppTitle, textViewUserStatus;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private FloatingActionMenu fabMenu;
    private com.github.clans.fab.FloatingActionButton fabMessage, fabEmail, fabBlock;
    private FloatingActionButton fabAccept, fabReject, fabAdd;
    private CircleImageView circleImageViewUserImage;
    private ImageView imageViewUserRectangleImage;
    private FrameLayout frameLayoutStatusBackground;
    private LinearLayout linearLayoutConnectionRequest;
    private SharedPreferences sharedPreferences;
    private ProgressDialog progressDialog;
    private RelativeLayout relativeLayoutImageView;
    private RelativeLayout relativeLayoutInnerTextViewUserAbb;
    private TextView textViewUserAbb;

    private int contactId, hasConnectionRequest, hasChat = 0, chatId, contactUserPrimeId,
            contactUserAccountId, contactUserHasSquarePic, currentUserHasBlocked, currentUserHasBeenBlocked,
            activeConnectionRequestId = 0, connectionRequestId, contactExists = 0, hasActiveContactRequest = 0,
            contactUserHasRectanglePic = 0, guestSchoolId = 0, chatIsActive = 0, hasContacts = 0;
    private String chatRoom, contactUserSubAccountType = "", contactUserName = "", contactUserEmail = "",
            contactUserStatus = "", contactUserAbb = "", contactUserSquarePicLink = "",
            contactUserRectanglePicLink = "";

    private AyaRealtimeNode databaseReferenceMain,
            databaseReferenceChats, databaseReferenceChatRoom,databaseReferenceChatRoomChat,
            databaseReferenceChatRoomBody, databaseReferenceChatRoomIsTyping,
            databaseReferenceChatRoomTypingCount;



    @Override
    protected void onCreate(Bundle savedInstanceState) {

        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr": {
                setTheme(R.style.FemaleStudentTheme);
            }
            break;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                setTheme(R.style.TeacherTheme);
            }
            break;
            case "GuardianTypeA":
            case "GuardianTypeB": {
                setTheme(R.style.GuardianTheme);
            }
            break;
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                setTheme(R.style.StaffTheme);
            }
            break;
            case "Principal": {
                setTheme(R.style.PrincipalTheme);
            }
            break;
            case "ExStudentMale": {
                setTheme(R.style.ExStudentMaleTheme);
            }
            break;
            case "ExStudentFemale": {
                setTheme(R.style.ExStudentFemaleTheme);
            }
            break;
            case "SchoolAdmin": {
                setTheme(R.style.SchoolAdmin);
            }
            break;
            case "Guest": {
                setTheme(R.style.GuestTheme);
            }
            break;
            default: {
                setTheme(R.style.GuestTheme);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();

        setContentView(R.layout.activity_user_profile_view);

        //Default Night Mode as Auto Mode

        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        sharedPreferences = this.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        hasContacts = sharedPreferences.getInt("user_has_contact", 0);

        /*
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/

        toolbar = findViewById(R.id.toolbar);
        textViewAppTitle = findViewById(R.id.text_view_app_title);
        textViewUserStatus = findViewById(R.id.text_view_user_status);
        coordinatorLayout = findViewById(R.id.root_layout);
        appBarLayout = findViewById(R.id.app_bar_layout);

        relativeLayoutImageView = findViewById(R.id.relative_layout_image_view);
        circleImageViewUserImage = findViewById(R.id.image_view_user_pic);
        relativeLayoutInnerTextViewUserAbb = findViewById(R.id.relative_layout_inner_text_view_user_abb);
        textViewUserAbb = findViewById(R.id.text_view_user_abb);

        imageViewUserRectangleImage = findViewById(R.id.image_view_user_pic_rectangle);

        frameLayoutStatusBackground = findViewById(R.id.frame_layout_status_background);

        contactExists = getIntent().getIntExtra("has_contact_id", 0);
        if(contactExists > 0){
            contactId = getIntent().getIntExtra("contact_id", 0);
        }

        hasChat = getIntent().getIntExtra("has_chat", 0);
        chatId = getIntent().getIntExtra("chat_id", 0);
        chatRoom = getIntent().getStringExtra("chat_room");

        contactUserEmail = getIntent().getStringExtra("user_email");
        contactUserStatus = getIntent().getStringExtra("user_status");

        contactUserName = getIntent().getStringExtra("user_name");
        contactUserAbb = getIntent().getStringExtra("user_abb");
        contactUserHasSquarePic = getIntent().getIntExtra("user_has_image", 0);
        contactUserSquarePicLink = getIntent().getStringExtra("user_image_link");

        contactUserPrimeId = getIntent().getIntExtra("user_prime_id", 0);
        contactUserAccountId = getIntent().getIntExtra("user_account_id", 0);
        contactUserSubAccountType = getIntent().getStringExtra("user_sub_account_type");

        fabMenu = findViewById(R.id.fab);
        fabMessage = findViewById(R.id.fab_message);
        fabEmail = findViewById(R.id.fab_email);
        fabBlock = findViewById(R.id.fab_block);
        linearLayoutConnectionRequest = findViewById(R.id.linear_layout_connection_request);
        fabAccept = findViewById(R.id.fab_accept);
        fabReject = findViewById(R.id.fab_reject);
        fabAdd = findViewById(R.id.fab_add);

        if(contactId > 0){
            contactUserSubAccountType = "Guest";
            contactUserAccountId = 0;
            contactUserPrimeId = 0;
        }

        if (contactUserAccountId > 0 ||
                contactId > 0) {
            Log.d(TAG, "Response contactUserAccountId > 0 ||\n" +
                    "                contactId > 0 ");
            doTheCall();
        } else {
            finish();
        }

        setSupportActionBar(toolbar);

        fabAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if(hasContacts > 0){
                    setSnackbar("Accepting connection request", "info");

                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Accept connection request");
                    builder.setMessage("Accept connection request to this user ?");

                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    fabAdd.setEnabled(false);
                                    final ProgressDialog progressDialog;
                                    progressDialog = new ProgressDialog(UserProfileViewActivity.this);
                                    progressDialog.setMessage("Accepting request ....");
                                    progressDialog.setTitle("Request");

                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();
                                    String url = URL_API + CONTACTS_CONNECTION_REQUEST;
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if(IS_COMPRESSED > 0){
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_CONNECTION_REQUEST " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                fabAdd.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if(result){
                                                            setSnackbar("Done !", "confirm");
                                                            progressDialog.dismiss();
                                                            doTheCall();
                                                        }else{
                                                            setSnackbar("Unable to complete request. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabAdd.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("connection_request_id", String.valueOf(connectionRequestId));
                                                Log.d(TAG, "connection_request_id " + String.valueOf(connectionRequestId));
                                                params.put("request_approved", String.valueOf(1));
                                                Log.d(TAG, "request_approved " + String.valueOf(1));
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                    }else{
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_CONNECTION_REQUEST " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                fabAdd.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if(result){
                                                            setSnackbar("Done !", "confirm");
                                                            progressDialog.dismiss();
                                                            doTheCall();
                                                        }else{
                                                            setSnackbar("Unable to complete request. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabAdd.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("connection_request_id", String.valueOf(connectionRequestId));
                                                Log.d(TAG, "connection_request_id " + String.valueOf(connectionRequestId));
                                                params.put("request_approved", String.valueOf(1));
                                                Log.d(TAG, "request_approved " + String.valueOf(1));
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            });
                    builder.show();
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if(hasContacts > 0){
                    setSnackbar("Rejecting connection request", "info");

                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Reject connection request");
                    builder.setMessage("Reject connection request to this user ?");

                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    fabAdd.setEnabled(false);
                                    final ProgressDialog progressDialog;
                                    progressDialog = new ProgressDialog(UserProfileViewActivity.this);
                                    progressDialog.setMessage("Rejecting request ....");
                                    progressDialog.setTitle("Request");

                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();
                                    String url = URL_API + CONTACTS_CONNECTION_REQUEST;
                                    if(IS_COMPRESSED > 0){
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_CONNECTION_REQUEST " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error;
                                                String errorMessage;
                                                fabAdd.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar("Done !", "confirm");
                                                        progressDialog.dismiss();
                                                        doTheCall();
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabAdd.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("connection_request_id", String.valueOf(connectionRequestId));
                                                Log.d(TAG, "connection_request_id " + String.valueOf(connectionRequestId));
                                                params.put("request_approved", String.valueOf(0));
                                                Log.d(TAG, "request_approved " + String.valueOf(0));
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                    }else{
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_CONNECTION_REQUEST " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error;
                                                String errorMessage;
                                                fabAdd.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar("Done !", "confirm");
                                                        progressDialog.dismiss();
                                                        doTheCall();
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabAdd.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("connection_request_id", String.valueOf(connectionRequestId));
                                                Log.d(TAG, "connection_request_id " + String.valueOf(connectionRequestId));
                                                params.put("request_approved", String.valueOf(0));
                                                Log.d(TAG, "request_approved " + String.valueOf(0));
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            });
                    builder.show();
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if(hasContacts > 0){
                    setSnackbar("Sending connection request", "info");

                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Send connection request");
                    builder.setMessage("Send a connection request to this user ?");

                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    fabAdd.setEnabled(false);
                                    final ProgressDialog progressDialog;
                                    progressDialog = new ProgressDialog(UserProfileViewActivity.this);
                                    progressDialog.setMessage("Sending request ....");
                                    progressDialog.setTitle("Request");

                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();
                                    String url = URL_API + CONTACTS_ADD_CONTACT;
                                    if(IS_COMPRESSED > 0){
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_ADD_CONTACT " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                fabAdd.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if(result){
                                                            setSnackbar("Done !", "confirm");
                                                            progressDialog.dismiss();
                                                            doTheCall();
                                                        }else{
                                                            setSnackbar("Unable to complete request. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabAdd.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("contact_user_prime_id", String.valueOf(contactUserPrimeId));
                                                Log.d(TAG, "contact_user_prime_id " + String.valueOf(contactUserPrimeId));
                                                params.put("contact_user_account_id", String.valueOf(contactUserAccountId));
                                                Log.d(TAG, "contact_user_account_id " + String.valueOf(contactUserAccountId));
                                                params.put("contact_user_sub_account_type", contactUserSubAccountType);
                                                Log.d(TAG, "contact_user_sub_account_type " + contactUserSubAccountType);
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                    }else{
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_ADD_CONTACT " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                fabAdd.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if(result){
                                                            setSnackbar("Done !", "confirm");
                                                            progressDialog.dismiss();
                                                            doTheCall();
                                                        }else{
                                                            setSnackbar("Unable to complete request. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabAdd.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("contact_user_prime_id", String.valueOf(contactUserPrimeId));
                                                Log.d(TAG, "contact_user_prime_id " + String.valueOf(contactUserPrimeId));
                                                params.put("contact_user_account_id", String.valueOf(contactUserAccountId));
                                                Log.d(TAG, "contact_user_account_id " + String.valueOf(contactUserAccountId));
                                                params.put("contact_user_sub_account_type", contactUserSubAccountType);
                                                Log.d(TAG, "contact_user_sub_account_type " + contactUserSubAccountType);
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            });
                    builder.show();
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabBlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (hasContacts > 0) {
                    if (currentUserHasBlocked > 0) {
                        setSnackbar("Unblocking User", "info");
                    } else {
                        setSnackbar("Blocking User", "info");
                    }

                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    if (currentUserHasBlocked > 0) {
                        builder.setTitle("Unblock user");
                        builder.setMessage("This user will be able to send you messages and emails, Once you unblock them." +
                                "Unblock this user ?");
                    } else {
                        builder.setTitle("Block user");
                        builder.setMessage("This user will be not be able to send you messages and emails, Once you block them." +
                                "Block this user ?");
                    }

                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    fabBlock.setEnabled(false);
                                    final ProgressDialog progressDialog;
                                    progressDialog = new ProgressDialog(UserProfileViewActivity.this);
                                    if (currentUserHasBlocked > 0) {
                                        progressDialog.setMessage("Unblocking user ....");
                                        progressDialog.setTitle("Unblock");
                                    } else {
                                        progressDialog.setMessage("Blocking user ....");
                                        progressDialog.setTitle("Block");
                                    }

                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();
                                    String url = URL_API + CONTACTS_BLOCK_CONTACT;
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if (IS_COMPRESSED > 0) {
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_BLOCK_CONTACT " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                fabBlock.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if (result) {
                                                            setSnackbar("Done !", "confirm");
                                                            progressDialog.dismiss();
                                                            doTheCall();
                                                        } else {
                                                            setSnackbar("Unable to complete request. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabBlock.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("contact_id", String.valueOf(contactId));
                                                Log.d(TAG, "contact_id " + String.valueOf(contactId));
                                                params.put("is_blocked", String.valueOf(currentUserHasBlocked));
                                                Log.d(TAG, "is_blocked " + String.valueOf(currentUserHasBlocked));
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                    } else {
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CONTACTS_BLOCK_CONTACT " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                fabBlock.setEnabled(true);
                                                if (response != null && !response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();

                                                    if (error) {
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if (result) {
                                                            setSnackbar("Done !", "confirm");
                                                            progressDialog.dismiss();
                                                            doTheCall();
                                                        } else {
                                                            setSnackbar("Unable to complete request. Please try again", "alert");
                                                            progressDialog.dismiss();
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar("Unable to complete request. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                fabBlock.setEnabled(true);
                                                setSnackbar("Unable to complete request. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
                                            }
                                        }) {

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

                                                params.put("contact_id", String.valueOf(contactId));
                                                Log.d(TAG, "contact_id " + String.valueOf(contactId));
                                                params.put("is_blocked", String.valueOf(currentUserHasBlocked));
                                                Log.d(TAG, "is_blocked " + String.valueOf(currentUserHasBlocked));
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
                                                    /* Restart app maybe */
                                                    setSnackbar("Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            });
                    builder.show();
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(hasContacts > 0){
                    if(hasChat > 0){
                        Intent launchNewIntent = new Intent(view.getContext(), ChatActivity.class);
                        launchNewIntent.putExtra("chat_id", chatId);
                        launchNewIntent.putExtra("chat_title", contactUserName);
                        launchNewIntent.putExtra("chat_abb", contactUserAbb);
                        launchNewIntent.putExtra("chat_has_image", contactUserHasSquarePic);
                        launchNewIntent.putExtra("chat_image_link", contactUserSquarePicLink);
                        launchNewIntent.putExtra("chat_user_sub_account_type", contactUserSubAccountType);
                        launchNewIntent.putExtra("chat_description", "");
                        launchNewIntent.putExtra("is_closed", 0);
                        launchNewIntent.putExtra("room", chatRoom);
                        launchNewIntent.putExtra("is_mute", 0);
                        launchNewIntent.putExtra("chat_type", "contact");
                        startActivity(launchNewIntent);
                    }else{
                        createChat(view.getContext());
                    }
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        fabEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(hasContacts > 0){
                    setSnackbar("Opening Email Client", "info");
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setData(Uri.parse("mailto:"));
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_EMAIL, new String[]{contactUserEmail});
                    intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                    view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                    setSnackbar("Emailing ...", "info");
                }else{
                    setSnackbar("Your institute has not activated this feature yet !", "warning");
                }
            }
        });

        setViews(this);

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    private void createChat(final Context context) {
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);
        databaseReferenceChats = databaseReferenceMain.child("guest_school_id_" + String.valueOf(guestSchoolId))
                .child("chat");
        chatRoom = databaseReferenceChats.push().getKey();
        databaseReferenceChatRoom = databaseReferenceChats.child(chatRoom);
        databaseReferenceChatRoomChat = databaseReferenceChatRoom.child("chat");
        databaseReferenceChatRoomBody = databaseReferenceChatRoom.child("body");
        databaseReferenceChatRoomIsTyping = databaseReferenceChatRoomBody.child("is_typing");
        databaseReferenceChatRoomTypingCount = databaseReferenceChatRoomIsTyping.child("typing_count");


        String url = URL_API + CHAT_CREATE_CONTACT_CHAT;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response CHAT_CREATE_CONTACT_CHAT " + response);
                    fabMessage.setEnabled(true);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;

                    if (response != null && !response.isEmpty()) {
                        ResponseChatObjectModel responseChatObjectModel = mGson.fromJson(response, ResponseChatObjectModel.class);
                        error = responseChatObjectModel.isError();
                        errorMessage = responseChatObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            progressDialog.dismiss();
                        } else {
                            ResponseChatModel responseChatModel = responseChatObjectModel.getResponseChatModel();
                            error = responseChatModel.isError();
                            errorMessage = responseChatModel.getErrorMessage();
                            if(error){
                                setSnackbar(errorMessage, "alert");
                                progressDialog.dismiss();
                            }else{
                                progressDialog.dismiss();

                                chatId = responseChatModel.getChatId();
                                chatIsActive = responseChatModel.getChatIsActive();

                                Intent launchNewIntent = new Intent(context, ChatActivity.class);
                                launchNewIntent.putExtra("chat_id", chatId);
                                launchNewIntent.putExtra("chat_title", contactUserName);
                                launchNewIntent.putExtra("chat_sub_title", contactUserStatus);
                                launchNewIntent.putExtra("chat_abb", contactUserAbb);
                                launchNewIntent.putExtra("chat_has_image", contactUserHasSquarePic);
                                launchNewIntent.putExtra("chat_image_link", contactUserSquarePicLink);
                                launchNewIntent.putExtra("chat_user_sub_account_type", contactUserSubAccountType);
                                launchNewIntent.putExtra("chat_description", "");
                                launchNewIntent.putExtra("user_last_seen", "");
                                launchNewIntent.putExtra("chat_is_active", chatIsActive);
                                launchNewIntent.putExtra("room", chatRoom);
                                launchNewIntent.putExtra("is_mute", 0);
                                launchNewIntent.putExtra("is_admin", 1);
                                launchNewIntent.putExtra("chat_type", "contact");
                                startActivity(launchNewIntent);
                                finish();
                            }
                        }
                    } else {
                        setSnackbar("Unable to create chat. Please try again", "alert");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    fabMessage.setEnabled(true);
                    setSnackbar("Unable to create chat. Please try again", "alert");
                    progressDialog.dismiss();
                    error.printStackTrace();
                }
            }) {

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

                    params.put("contact_id", String.valueOf(contactId));
                    params.put("chat_room", chatRoom);

                    Log.d(TAG,"contact_id " + String.valueOf(contactId));
                    Log.d(TAG,"chat_room " + chatRoom);
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_25_SECONDS;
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
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
        }else{
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response CHAT_CREATE_CONTACT_CHAT " + response);
                    fabMessage.setEnabled(true);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;

                    if (response != null && !response.isEmpty()) {
                        ResponseChatObjectModel responseChatObjectModel = mGson.fromJson(response, ResponseChatObjectModel.class);
                        error = responseChatObjectModel.isError();
                        errorMessage = responseChatObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar(errorMessage, "alert");
                            progressDialog.dismiss();
                        } else {
                            ResponseChatModel responseChatModel = responseChatObjectModel.getResponseChatModel();
                            error = responseChatModel.isError();
                            errorMessage = responseChatModel.getErrorMessage();
                            if(error){
                                setSnackbar(errorMessage, "alert");
                                progressDialog.dismiss();
                            }else{
                                progressDialog.dismiss();

                                chatId = responseChatModel.getChatId();
                                chatIsActive = responseChatModel.getChatIsActive();

                                Intent launchNewIntent = new Intent(context, ChatActivity.class);
                                launchNewIntent.putExtra("chat_id", chatId);
                                launchNewIntent.putExtra("chat_title", contactUserName);
                                launchNewIntent.putExtra("chat_sub_title", contactUserStatus);
                                launchNewIntent.putExtra("chat_abb", contactUserAbb);
                                launchNewIntent.putExtra("chat_has_image", contactUserHasSquarePic);
                                launchNewIntent.putExtra("chat_image_link", contactUserSquarePicLink);
                                launchNewIntent.putExtra("chat_user_sub_account_type", contactUserSubAccountType);
                                launchNewIntent.putExtra("chat_description", "");
                                launchNewIntent.putExtra("user_last_seen", "");
                                launchNewIntent.putExtra("chat_is_active", chatIsActive);
                                launchNewIntent.putExtra("room", chatRoom);
                                launchNewIntent.putExtra("is_mute", 0);
                                launchNewIntent.putExtra("is_admin", 1);
                                launchNewIntent.putExtra("chat_type", "contact");
                                startActivity(launchNewIntent);
                                finish();
                            }
                        }
                    } else {
                        setSnackbar("Unable to create chat. Please try again", "alert");
                        progressDialog.dismiss();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    fabMessage.setEnabled(true);
                    setSnackbar("Unable to create chat. Please try again", "alert");
                    progressDialog.dismiss();
                    error.printStackTrace();
                }
            }) {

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

                    params.put("contact_id", String.valueOf(contactId));
                    params.put("chat_room", chatRoom);

                    Log.d(TAG,"contact_id " + String.valueOf(contactId));
                    Log.d(TAG,"chat_room " + chatRoom);
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_25_SECONDS;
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
                        /* Restart app maybe */
                        setSnackbar("Something went wrong here ", "info");
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(context).addToRequestQueue(stringRequest);
        }
    }

    private void doTheCall() {
        progressDialog = new ProgressDialog(UserProfileViewActivity.this);
        progressDialog.setMessage("Downloading ....");
        progressDialog.setTitle("Fetching contact details");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        if(General.isOnline()){
            String url = URL_API + CONTACTS_VIEW_CONTACT;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            if (IS_COMPRESSED > 0) {
                Log.d(TAG, "doTheCall IS_COMPRESSED 1");

                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response CONTACTS_VIEW_CONTACT " + response);
                        onResponseCall( response);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get contact details. Please try again", "info");
                        progressDialog.dismiss();
                        error.printStackTrace();

                        /*if (error instanceof NetworkError) {
                            Log.d(TAG, "Response NetworkError error ");
                        } else if (error instanceof ServerError) {
                            Log.d(TAG, "Response ServerError error ");
                        } else if (error instanceof AuthFailureError) {
                            Log.d(TAG, "Response AuthFailureError error ");
                        } else if (error instanceof ParseError) {
                            Log.d(TAG, "Response ParseError error ");
                        } else if (error instanceof NoConnectionError) {
                            Log.d(TAG, "Response NoConnectionError error ");
                        } else if (error instanceof TimeoutError) {
                            Log.d(TAG, "Response timeout error ");
                        }*/
                    }
                }) {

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

                        params.put("contact_id", String.valueOf(contactId));
                        params.put("has_contact_id", String.valueOf(contactExists));
                        params.put("contact_user_prime_id", String.valueOf(contactUserPrimeId));
                        params.put("contact_user_account_id", String.valueOf(contactUserAccountId));
                        params.put("contact_user_sub_account_type", contactUserSubAccountType);

                        Log.d(TAG, "contact_id " + String.valueOf(contactId));
                        Log.d(TAG, "has_contact_id " + String.valueOf(contactExists));
                        Log.d(TAG, "contact_user_prime_id " + String.valueOf(contactUserPrimeId));
                        Log.d(TAG, "contact_user_account_id " + String.valueOf(contactUserAccountId));
                        Log.d(TAG, "contact_user_sub_account_type " + contactUserSubAccountType);
                        return params;
                    }
                };

                gZipRequest.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        Log.d(TAG, "getCurrentTimeout called");
                        return VOLLEY_TIME_OUT_5_SECONDS;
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
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response CONTACTS_VIEW_CONTACT " + response);
                        onResponseCall(response);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        setSnackbar("Unable to get contact details. Please try again", "info");
                        progressDialog.dismiss();
                        error.printStackTrace();
                    }
                }) {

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

                        params.put("contact_id", String.valueOf(contactId));
                        params.put("has_contact_id", String.valueOf(contactExists));
                        params.put("contact_user_prime_id", String.valueOf(contactUserPrimeId));
                        params.put("contact_user_account_id", String.valueOf(contactUserAccountId));
                        params.put("contact_user_sub_account_type", contactUserSubAccountType);

                        Log.d(TAG, "contact_id " + String.valueOf(contactId));
                        Log.d(TAG, "has_contact_id " + String.valueOf(contactExists));
                        Log.d(TAG, "contact_user_prime_id " + String.valueOf(contactUserPrimeId));
                        Log.d(TAG, "contact_user_account_id " + String.valueOf(contactUserAccountId));
                        Log.d(TAG, "contact_user_sub_account_type " + contactUserSubAccountType);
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
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });
                MySingleton.getInstance(this).addToRequestQueue(stringRequest);
            }
        }else{
            setSnackbar("No Internet connection found", "info");
            progressDialog.dismiss();
        }
    }

    private void onResponseCall(String response) {
        Context context = this;
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualContactViewModel individualContactViewModel;

        if (response != null && !response.isEmpty()) {
            IndividualContactViewObjectModel individualContactViewObjectModel = mGson.fromJson(response, IndividualContactViewObjectModel.class);
            error = individualContactViewObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get contact details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualContactViewModel = individualContactViewObjectModel.getIndividualContactViewModel();
                if (individualContactViewModel != null) {
                    /*Set model variables and call setView*/
                    contactExists = individualContactViewModel.getContactExists();
                    hasConnectionRequest = individualContactViewModel.getHasContactRequest();
                    hasActiveContactRequest = individualContactViewModel.getHasActiveContactRequest();
                    contactId = individualContactViewModel.getContactId();
                    connectionRequestId = individualContactViewModel.getConnectionRequestId();
                    activeConnectionRequestId = individualContactViewModel.getActiveConnectionRequestId();

                    contactUserStatus = individualContactViewModel.getUserStatus();
                    contactUserName = individualContactViewModel.getUserName();
                    contactUserHasSquarePic = individualContactViewModel.getUserHasSquarePic();
                    contactUserHasRectanglePic = individualContactViewModel.getUserHasRectanglePic();
                    contactUserSquarePicLink = individualContactViewModel.getUserSquarePicLink();
                    contactUserRectanglePicLink = individualContactViewModel.getUserRectanglePicLink();
                    contactUserAbb = individualContactViewModel.getUserAbb();

                    contactUserEmail = individualContactViewModel.getEmail();

                    hasChat = individualContactViewModel.getContactIdExistsInChat();
                    chatId = individualContactViewModel.getChatId();
                    chatRoom = individualContactViewModel.getChatRoom();

                    contactUserPrimeId = individualContactViewModel.getContactUserPrimeId();
                    contactUserAccountId = individualContactViewModel.getContactUserAccountId();
                    contactUserSubAccountType = individualContactViewModel.getContactUserSubAccountType();

                    currentUserHasBlocked = individualContactViewModel.getIsBlocked();
                    currentUserHasBeenBlocked = individualContactViewModel.getIsBlockedByContactUser();
                    connectionRequestId = individualContactViewModel.getConnectionRequestId();

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get contact details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get contact details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if(contactExists > 0){
            linearLayoutConnectionRequest.setVisibility(View.GONE);
            fabMenu.setVisibility(View.VISIBLE);

            fabEmail.setVisibility(View.VISIBLE);
            fabMessage.setVisibility(View.VISIBLE);
            fabBlock.setVisibility(View.VISIBLE);
            fabBlock.setImageResource(R.drawable.ic_block_white_24dp);
            fabBlock.setLabelText("Block user");

            if(currentUserHasBeenBlocked > 0){
                fabEmail.setVisibility(View.GONE);
                fabMessage.setVisibility(View.GONE);
                setSnackbar("You have been blocked by this user !","info");
            }

            if(currentUserHasBlocked > 0){
                fabEmail.setVisibility(View.GONE);
                fabMessage.setVisibility(View.GONE);
                fabBlock.setVisibility(View.VISIBLE);
                fabBlock.setImageResource(R.drawable.ic_done_all_white_24dp);
                setSnackbar("You have blocked this user !","info");
                fabBlock.setLabelText("Unblock user");
            }
        }else{
            linearLayoutConnectionRequest.setVisibility(View.VISIBLE);
            fabMenu.setVisibility(View.GONE);
            if(hasConnectionRequest > 0){
                fabAdd.setVisibility(View.GONE);
                fabReject.setVisibility(View.VISIBLE);
                fabAccept.setVisibility(View.VISIBLE);
                setSnackbar("You have a connection request from this user !","info");
            }else if(hasActiveContactRequest > 0){
                fabAdd.setVisibility(View.GONE);
                fabReject.setVisibility(View.GONE);
                fabAccept.setVisibility(View.GONE);
                setSnackbar("Awaiting reply of connection request","warning");
            }else{
                fabAdd.setVisibility(View.VISIBLE);
                fabReject.setVisibility(View.GONE);
                fabAccept.setVisibility(View.GONE);
                setSnackbar("You can add this user to your contacts !","info");
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorDark(contactUserSubAccountType)));
        }

        textViewAppTitle.setText(contactUserName);
        textViewAppTitle.setVisibility(View.VISIBLE);
        textViewAppTitle.setTypeface(AppConstants.mTypefaceHeading);

        textViewUserStatus.setText(contactUserStatus);
        textViewUserStatus.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewAppTitle.setTextColor(ContextCompat.getColor(context,
                R.color.ColorWhite));

        if(contactUserSubAccountType != null){
            fabMenu.setMenuButtonColorNormal(ContextCompat.getColor(this,
                    ColorProvider.ColorAccent(contactUserSubAccountType)));

            if (contactUserHasSquarePic > 0) {
                circleImageViewUserImage.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                textViewUserAbb.setVisibility(View.GONE);
                if (contactUserSquarePicLink != null) {
                    if (contactUserSquarePicLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(contactUserSquarePicLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewUserImage);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(contactUserSquarePicLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .centerCrop())
                                .into(circleImageViewUserImage);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewUserImage.getContext()).clear(
                            circleImageViewUserImage.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewUserImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewUserImage.setBorderColor(ContextCompat.getColor(this,
                        ColorProvider.ColorPrimary(contactUserSubAccountType)));
                circleImageViewUserImage.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                circleImageViewUserImage.setVisibility(View.GONE);

                relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                textViewUserAbb.setVisibility(View.VISIBLE);

                textViewUserAbb.setText(contactUserAbb);
                textViewUserAbb.setTypeface(mTypefaceHeading);
                textViewUserAbb.setTextColor(ContextCompat.getColor(textViewUserAbb.getContext(),R.color.ColorWhite));
                relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(contactUserSubAccountType)));
                textViewUserAbb.setBackground(ContextCompat.getDrawable(textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(contactUserSubAccountType)));
            }

            Log.d(TAG, "userProfileImageRectangle" + contactUserRectanglePicLink);
            if (contactUserRectanglePicLink != null) {
                if (contactUserRectanglePicLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(contactUserRectanglePicLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewUserRectangleImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(contactUserRectanglePicLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .centerCrop())
                            .into(imageViewUserRectangleImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewUserRectangleImage.getContext()).clear(
                        imageViewUserRectangleImage.getRootView());
                // remove the placeholder (optional); read comments below
                imageViewUserRectangleImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            circleImageViewUserImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(view.getContext());
                    //LayoutInflater inflater = mContext.getLayoutInflater();
                    LayoutInflater inflater = (LayoutInflater) view.getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    final View dialogView = inflater.inflate(R.layout.dialog_user_profile_circular_view, null);
                    dialogBuilder.setView(dialogView);

                    //dialogView.setBackgroundColor(Color.TRANSPARENT);
                    // dialogView.setBackground(null);

                    final CircleImageView dialogCircleImageViewUserPic =
                            dialogView.findViewById(R.id.dialog_circle_image_view_user_pic);
                    if (contactUserSquarePicLink != null) {
                        if (contactUserSquarePicLink.endsWith("gif")) {
                            Glide.with(view.getContext())
                                    .load(contactUserSquarePicLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                                            .fitCenter())
                                    .into(dialogCircleImageViewUserPic);
                        } else {
                            Glide.with(view.getContext())
                                    .asBitmap()
                                    .load(contactUserSquarePicLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(dialogCircleImageViewUserPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(dialogCircleImageViewUserPic.getContext()).clear(
                                dialogCircleImageViewUserPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        dialogCircleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                    dialogCircleImageViewUserPic.setBorderColor(ContextCompat.getColor(view.getContext(),
                            ColorProvider.ColorPrimary(contactUserSubAccountType)));
                    dialogCircleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    AlertDialog b = dialogBuilder.create();
                    b.show();
                }
            });

            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
                getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
                getSupportActionBar().setDisplayShowHomeEnabled(true);
                //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
                final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
                upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(contactUserSubAccountType)),
                        PorterDuff.Mode.SRC_ATOP);
                getSupportActionBar().setHomeAsUpIndicator(upArrow);
            }

            toolbar.setBackgroundColor(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbar(contactUserSubAccountType)));
            appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbar(contactUserSubAccountType)));

            fabMessage.setColorNormal(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(contactUserSubAccountType)));
            fabMessage.setColorPressed(ContextCompat.getColor(this,
                    ColorProvider.ColorAccent(contactUserSubAccountType)));

            fabEmail.setColorNormal(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(contactUserSubAccountType)));
            fabEmail.setColorPressed(ContextCompat.getColor(this,
                    ColorProvider.ColorAccent(contactUserSubAccountType)));

            textViewAppTitle.setTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorToolbarTextColor(contactUserSubAccountType)));

            frameLayoutStatusBackground.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimaryTransparent(contactUserSubAccountType)));

            fabBlock.setColorNormal(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(contactUserSubAccountType)));
            fabBlock.setColorPressed(ContextCompat.getColor(this,
                    ColorProvider.ColorAccent(contactUserSubAccountType)));

        }

        fabMessage.setImageResource(R.drawable.ic_chat_white_24dp);
        fabEmail.setImageResource(R.drawable.ic_email_white_24dp);
        fabBlock.setImageResource(R.drawable.ic_block_white_24dp);
        fabAccept.setImageResource(R.drawable.ic_check_white_24dp);
        fabAccept.setBackgroundColor(ContextCompat.getColor(this,
                R.color.ColorAttendancePresent));

        fabReject.setImageResource(R.drawable.ic_close_white_24dp);
        fabReject.setBackgroundColor(ContextCompat.getColor(this,
                R.color.ColorAttendanceAbsent));

        fabAdd.setImageResource(R.drawable.ic_add_white_24dp);
        fabAdd.setBackgroundColor(ContextCompat.getColor(this,
                R.color.MainColorPrimary));
    }

    private void startIntroAnimation() {

        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewAppTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewAppTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void setSnackbar(final String message, String type) {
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
