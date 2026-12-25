package in.thinktek.aayaa.ui.activity.createEditView;

import static in.thinktek.aayaa.tools.AppConstants.CLIENT_SUPPORT_CREATE_SUPPORT_REQUEST;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.ServerValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerClientShamikUrgencyLevelAdapter;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;

public class CreateEditClientShamikActivity extends AppCompatActivity {
    private static final String TAG = CreateEditClientShamikActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewUrgencyLevelTag;
    private boolean pendingIntroAnimation,preSelectBilling = false;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails;
    private LinearLayout linearLayoutMain, linearLayoutImage, linearLayoutDetails;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;
    private RelativeLayout relativeLayoutImage;
    private SquareLayout squareLayoutImage;
    private Spinner spinnerClientSupportType;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutDescription;
    private EditText editTextTitle, editTextDescription;
    private AlertDialog alertDialog;
    private int levelUrgencyLevel[] = {0, 1, 2, 3, 4, 5, 6};
    private String type = "create", activityTitle = "", clientSupportTitle = "", clientSupportDescription = "",
            clientSupportRoom = "", clientSupportImageLink = "";
    private int clientSupportUrgencyLevel = 0,clientSupportHasImage = 0;
    private ProgressDialog progressDialog;
    private AyaRealtimeNode databaseReference, databaseReferenceClientSupportImages,
            databaseReferenceClientSupport,databaseReferenceClientSupportRequest,
            databaseReferenceClientSupportChat,databaseReferenceClientSupportBody,
            databaseReferenceClientSupportIsTyping,databaseReferenceClientSupportTypingCount;
    private ImageView imageViewImage;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_PICTURE_SELECTED = 2;
    private CheckBox checkBoxHasImage;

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
            case "Main": {
                setTheme(R.style.MainTheme);
            }
            break;
            case "Trustee": {
                setTheme(R.style.Trustee);
            }
            break;
            case "Restart": {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_client_shamik);
        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        databaseReference = FirebaseRealtimeAdapter.getReference().child("client_support");
        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Guest")) {
            databaseReferenceClientSupport = databaseReference.child(USER_ACCOUNT_TYPE);
            databaseReferenceClientSupportImages = databaseReference.child("images");
        } else {
            databaseReferenceClientSupport = databaseReference.child("school_id_" + String.valueOf(SCHOOL_ID)).child(USER_ACCOUNT_TYPE);
            databaseReferenceClientSupportImages = databaseReferenceClientSupport.child("images");
        }

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);

        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);

        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        fabSend = findViewById(R.id.fab_send);

        textViewUrgencyLevelTag = findViewById(R.id.text_view_urgency_tag);
        spinnerClientSupportType = findViewById(R.id.spinner_urgency);

        type = getIntent().getStringExtra("type");
        preSelectBilling = getIntent().getBooleanExtra("pre_select_billing",false);
        if(!type.equalsIgnoreCase("create")){
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        CustomSpinnerClientShamikUrgencyLevelAdapter customSpinnerClientSupportUrgencyLevelAdapter = new CustomSpinnerClientShamikUrgencyLevelAdapter(this, levelUrgencyLevel);
        spinnerClientSupportType.setAdapter(customSpinnerClientSupportUrgencyLevelAdapter);
        if(preSelectBilling){
            spinnerClientSupportType.setSelection(6);
        }else{
            spinnerClientSupportType.setSelection(0);
        }


        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        activityTitle = "Create a support request";
        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        textViewUrgencyLevelTag.setVisibility(View.VISIBLE);
        textViewUrgencyLevelTag.setTypeface(mTypefaceHeading);
        textViewUrgencyLevelTag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));

        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (clientSupportHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                }
            }
        });

        imageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickSquareImageFromGallery();
            }
        });

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Request title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Request title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Request description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Request description");
        }

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (editTextTitle.getText().length() > 150) {
                    setSnackbar("Support request title cannot be more than 150 characters", "alert");
                } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Support request title cannot be blank", "alert");
                } else if (editTextDescription.getText().length() > 500) {
                    setSnackbar("Support request description cannot be more than 500 characters", "alert");
                } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Support request description cannot be blank", "alert");
                } else if (checkBoxHasImage.isChecked() && clientSupportImageLink.equalsIgnoreCase("")) {
                    setSnackbar("Please attach support image", "alert");
                } else {
                    boolean isOnline;
                    isOnline = General.isOnline();
                    if (isOnline) {
                        progressDialog = new ProgressDialog(CreateEditClientShamikActivity.this);
                        progressDialog.setMessage("Uploading ....");
                        if (type.equalsIgnoreCase("create")) {
                            progressDialog.setTitle("Creating new support request");
                        } else {
                            progressDialog.setTitle("Updating support request");
                        }
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        clientSupportTitle = editTextTitle.getText().toString();
                        clientSupportDescription = editTextDescription.getText().toString();
                        if (checkBoxHasImage.isChecked()) {
                            clientSupportHasImage = 1;
                            clientSupportImageLink = clientSupportImageLink;
                        } else {
                            clientSupportHasImage = 0;
                            clientSupportImageLink = "";
                        }

                        clientSupportRoom = databaseReferenceClientSupport.child("requests").push().getKey();

                        databaseReferenceClientSupportRequest = databaseReferenceClientSupport.child("requests").child(clientSupportRoom);
                        databaseReferenceClientSupportChat = databaseReferenceClientSupportRequest.child("chat");
                        databaseReferenceClientSupportBody = databaseReferenceClientSupportRequest.child("body");
                        databaseReferenceClientSupportIsTyping = databaseReferenceClientSupportBody.child("is_typing");
                        databaseReferenceClientSupportTypingCount = databaseReferenceClientSupportIsTyping.child("typing_count");

                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

                        final String firebaseFirstMessageId = databaseReferenceClientSupportChat.push().getKey();

                        String firstChatMessage = "Title - "+clientSupportTitle+". Description - "+clientSupportDescription;

                        Map<String, Object> messageMap = new HashMap<String, Object>();
                        messageMap.put("chatId", firebaseFirstMessageId);
                        messageMap.put("chatMessage", firstChatMessage);
                        messageMap.put("chatMessageType", "text");
                        messageMap.put("chatUserId", USER_ID);
                        messageMap.put("chatUserName", USER_NAME);
                        messageMap.put("chatUserImageLink", USER_PROFILE_IMAGE);
                        messageMap.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                        messageMap.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                        databaseReferenceClientSupportChat.push().setValue(messageMap, new AyaRealtimeNode.CompletionListener() {
                            @Override
                            public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                if (databaseError != null) {
                                    Log.e(TAG, "Failed to write message", databaseError.toException());
                                }
                            }
                        });

                        if(clientSupportHasImage > 0){
                            final String firebaseSecondMessageId = databaseReferenceClientSupportChat.push().getKey();
                            Map<String, Object> messageMapSecond = new HashMap<String, Object>();
                            messageMapSecond.put("chatId", firebaseSecondMessageId);
                            messageMapSecond.put("chatMessage", clientSupportImageLink);
                            messageMapSecond.put("chatMessageType", "image");
                            messageMapSecond.put("chatUserId", USER_ID);
                            messageMapSecond.put("chatUserName", USER_NAME);
                            messageMapSecond.put("chatUserImageLink", USER_PROFILE_IMAGE);
                            messageMapSecond.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                            messageMapSecond.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                            databaseReferenceClientSupportChat.push().setValue(messageMapSecond, new AyaRealtimeNode.CompletionListener() {
                                @Override
                                public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                    if (databaseError != null) {
                                        Log.e(TAG, "Failed to write message", databaseError.toException());
                                    }
                                }
                            });
                        }
                        
                        clientSupportUrgencyLevel = spinnerClientSupportType.getSelectedItemPosition();

                        fabSend.setEnabled(false);
                        final Context context = view.getContext();
                        String url = URL_API + CLIENT_SUPPORT_CREATE_SUPPORT_REQUEST;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CLIENT_SUPPORT_CREATE_SUPPORT_REQUEST " + response);
                                    fabSend.setEnabled(true);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;

                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            Log.d(TAG, "Response errorMessage " + errorMessage);
                                            progressDialog.dismiss();
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if(result){
                                                setSnackbar("Client support request has been created", "info");
                                                Log.d(TAG, "Response Client support request has been created " + errorMessage);
                                                progressDialog.dismiss();
                                                setResult(RESULT_OK);
                                                finish();
                                            }else{
                                                setSnackbar("Unable to create client support request. Please try again", "alert");
                                                Log.d(TAG, "Response empty ");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to create client support request. Please try again", "alert");
                                        Log.d(TAG, "Response empty ");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to create client support request. Please try again", "alert");
                                    Log.d(TAG, "onErrorResponse " + error.toString());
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

                                    params.put("client_support_title", clientSupportTitle);
                                    params.put("client_support_description", clientSupportDescription);
                                    params.put("client_support_has_image", String.valueOf(clientSupportHasImage));
                                    params.put("client_support_image_link", clientSupportImageLink);
                                    params.put("client_support_room", clientSupportRoom);
                                    params.put("client_support_urgency_level", String.valueOf(clientSupportUrgencyLevel));
                                    params.put("message_firebase_id", firebaseFirstMessageId);

                                    Log.d(TAG, "client_support_title " + clientSupportTitle);
                                    Log.d(TAG, "client_support_description " + clientSupportDescription);
                                    Log.d(TAG, "client_support_has_image " + String.valueOf(clientSupportHasImage));
                                    Log.d(TAG, "client_support_image_link " + clientSupportImageLink);
                                    Log.d(TAG, "client_support_room " + clientSupportRoom);
                                    Log.d(TAG, "client_support_urgency_level " + String.valueOf(clientSupportUrgencyLevel));
                                    Log.d(TAG, "message_firebase_id " + firebaseFirstMessageId);
                                    return params;
                                }
                            };

                            gZipRequest.setRetryPolicy(new RetryPolicy() {
                                @Override
                                public int getCurrentTimeout() {
                                    Log.d(TAG, "getCurrentTimeout called");
                                    return VOLLEY_TIME_OUT_20_SECONDS;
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
                                    Log.d(TAG, "Response CLIENT_SUPPORT_CREATE_SUPPORT_REQUEST " + response);
                                    fabSend.setEnabled(true);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;

                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            Log.d(TAG, "Response errorMessage " + errorMessage);
                                            progressDialog.dismiss();
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if(result){
                                                setSnackbar("Client support request has been created", "info");
                                                Log.d(TAG, "Response Client support request has been created " + errorMessage);
                                                progressDialog.dismiss();
                                                setResult(RESULT_OK);
                                                finish();
                                            }else{
                                                setSnackbar("Unable to create client support request. Please try again", "alert");
                                                Log.d(TAG, "Response empty ");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to create client support request. Please try again", "alert");
                                        Log.d(TAG, "Response empty ");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to create client support request. Please try again", "alert");
                                    Log.d(TAG, "onErrorResponse " + error.toString());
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

                                    params.put("client_support_title", clientSupportTitle);
                                    params.put("client_support_description", clientSupportDescription);
                                    params.put("client_support_has_image", String.valueOf(clientSupportHasImage));
                                    params.put("client_support_image_link", clientSupportImageLink);
                                    params.put("client_support_room", clientSupportRoom);
                                    params.put("client_support_urgency_level", String.valueOf(clientSupportUrgencyLevel));
                                    params.put("message_firebase_id", firebaseFirstMessageId);

                                    Log.d(TAG, "client_support_title " + clientSupportTitle);
                                    Log.d(TAG, "client_support_description " + clientSupportDescription);
                                    Log.d(TAG, "client_support_has_image " + String.valueOf(clientSupportHasImage));
                                    Log.d(TAG, "client_support_image_link " + clientSupportImageLink);
                                    Log.d(TAG, "client_support_room " + clientSupportRoom);
                                    Log.d(TAG, "client_support_urgency_level " + String.valueOf(clientSupportUrgencyLevel));
                                    Log.d(TAG, "message_firebase_id " + firebaseFirstMessageId);
                                    return params;
                                }
                            };

                            stringRequest.setRetryPolicy(new RetryPolicy() {
                                @Override
                                public int getCurrentTimeout() {
                                    Log.d(TAG, "getCurrentTimeout called");
                                    return VOLLEY_TIME_OUT_20_SECONDS;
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
                    } else {
                        noInternetError();
                    }
                }
            }
        });

        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                CoordinatorLayout contentView = findViewById(R.id.root_layout);
                contentView.getWindowVisibleDisplayFrame(r);
                int screenHeight = contentView.getRootView().getHeight();

                // r.bottom is the position above soft keypad or device button.
                // if keypad is shown, the r.bottom is smaller than that before.
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    Log.d(TAG, "keyboard is open");
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    Log.d(TAG, "keyboard is closed");
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }
    }

    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // this takes the user 'back', as if they pressed the left-facing triangle icon on the main android toolbar.
                // if this doesn't work as desired, another possibility is to call `finish()` here.
                this.onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    /**
     * Requests given permission.
     * If the permission has been denied previously, a Dialog will prompt the user to grant the
     * permission, otherwise it is requested directly.
     */
    protected void requestPermission(final String permission, String rationale, final int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            showAlertDialog(getString(R.string.permission_title_rationale), rationale,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(CreateEditClientShamikActivity.this,
                                    new String[]{permission}, requestCode);
                        }
                    }, getString(R.string.label_ok), null, getString(R.string.label_cancel));
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
        }
    }

    /**
     * This method shows dialog with given title & message.
     * Also there is an option to pass onClickListener for positive & negative button.
     *
     * @param title                         - dialog title
     * @param message                       - dialog message
     * @param onPositiveButtonClickListener - listener for positive button
     * @param positiveText                  - positive button text
     * @param onNegativeButtonClickListener - listener for negative button
     * @param negativeText                  - negative button text
     */
    protected void showAlertDialog(@Nullable String title, @Nullable String message,
                                   @Nullable DialogInterface.OnClickListener onPositiveButtonClickListener,
                                   @NonNull String positiveText,
                                   @Nullable DialogInterface.OnClickListener onNegativeButtonClickListener,
                                   @NonNull String negativeText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton(positiveText, onPositiveButtonClickListener);
        builder.setNegativeButton(negativeText, onNegativeButtonClickListener);
        alertDialog = builder.show();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
    }

    private void pickSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_SELECT_PICTURE);
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case UCrop.REQUEST_CROP: {
                    handleSquareCropResult(data);
                }
                break;

                case REQUEST_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    clientSupportImageLink = data.getStringExtra("file_path");

                    if (clientSupportImageLink != null) {
                        if (clientSupportImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(clientSupportImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(clientSupportImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        }
                    } else {
                        Glide.with(imageViewImage.getContext()).clear(
                                imageViewImage.getRootView());
                    }
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        }

        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }
    }

    private void startIntroAnimation() {
        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewActivityTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewActivityTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        /*MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_template, menu);*/
        return true;
    }

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.useSourceImageAspectRatio();

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditClientShamikActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String clientSupportTitleForFileTemp = clientSupportTitle;
            String clientSupportTitleForFile = clientSupportTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            String fileName = "record_client_support_userId_" + String.valueOf(USER_ID) + "_" + clientSupportTitleForFile + "_fileId_" + databaseReferenceClientSupportImages.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditClientShamikActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditClientShamikActivity");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_PICTURE_SELECTED);
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        setSnackbar("Something went wrong while cropping image. Please try again", "info");
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
            //Toast.makeText(SampleActivity.this, cropError.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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
