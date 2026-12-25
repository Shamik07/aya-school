package in.thinktek.aayaa.ui.activity.createEditView.social.news;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_CREATE_UPDATE_NEWS_ARTICLE;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_REVIEW_NEWS_ARTICLE;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_SUBMIT_NEWS_ARTICLE;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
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
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.model.response.ResponseWithIdObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;
import in.thinktek.aayaa.ui.activity.list.social.NewsPagesListActivity;

public class CreateEditViewNewsActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewNewsActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabPages;
    private CheckBox checkBoxDelete;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String reviewText = "", headlineImageLink = "", newsHeadline = "";
    String room = "",firebaseFirstMessageNewsId = "";
    int newsId = 0,isReviewed = 0,isCreator = 1, isPublished = 0,guestSchoolId = 0,
            isSubmitted = 0,canReview = 0;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    ImageView imageViewImage;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutHeadline;
    EditText editTextHeadline;

    CardView cardViewSubmit;
    LinearLayout linearLayoutSubmit;
    TextInputLayout textInputLayoutReason;
    EditText editTextReason;
    LinearLayout linearLayoutReviewButtons;
    Button buttonResubmit;
    Button buttonApproved;
    
    CardView cardViewSubmission;
    Button buttonSubmit;

    private StorageReference storageReference;
    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile, databaseReferenceNewsChats,
            databaseReferenceNewsRoom,databaseReferenceNewsRoomChat,
            databaseReferenceNewsRoomBody, databaseReferenceNewsRoomIsTyping,
            databaseReferenceNewsRoomTypingCount;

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

        storageReference = FirebaseServiceAdapter.getStorageReference(this);
        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");
        
        setContentView(R.layout.activity_create_edit_news);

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

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutHeadline = findViewById(R.id.text_input_layout_headline);
        editTextHeadline = findViewById(R.id.edit_text_headline);


        cardViewSubmit = findViewById(R.id.card_view_submit);
        linearLayoutSubmit = findViewById(R.id.linear_layout_submit);
        textInputLayoutReason = findViewById(R.id.text_input_layout_reason);
        editTextReason = findViewById(R.id.edit_text_reason);
        linearLayoutReviewButtons = findViewById(R.id.linear_layout_review_buttons);
        buttonResubmit = findViewById(R.id.button_resubmit);
        buttonApproved = findViewById(R.id.button_approved);

        cardViewSubmission = findViewById(R.id.card_view_submission);
        buttonSubmit = findViewById(R.id.button_submit);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabPages = findViewById(R.id.fab_pages);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if(type.equalsIgnoreCase("create")){
            changesMade = true;
            canEdit = true;
        }else{
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        AnimationHelper.expand(squareLayoutImage);

        imageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textInputLayoutHeadline.setCounterEnabled(true);
        textInputLayoutHeadline.setErrorEnabled(true);
        textInputLayoutHeadline.setCounterMaxLength(500);
        textInputLayoutHeadline.setTypeface(mTypefaceHeading);

        editTextHeadline.setTypeface(mTypefaceSubHeading);
        editTextHeadline.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutHeadline.setHint("");
            editTextHeadline.setHint("Headline");
            editTextHeadline.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextHeadline.setHint("");
            textInputLayoutHeadline.setHint("Headline");
        }


        cardViewSubmit.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutReason.setCounterEnabled(true);
        textInputLayoutReason.setErrorEnabled(true);
        textInputLayoutReason.setCounterMaxLength(500);
        textInputLayoutReason.setTypeface(mTypefaceHeading);

        editTextReason.setTypeface(mTypefaceSubHeading);
        editTextReason.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutReason.setHint("");
            editTextReason.setHint("Review");
            editTextReason.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextReason.setHint("");
            textInputLayoutReason.setHint("Review");
        }

        buttonResubmit.setText("Resubmit");
        buttonResubmit.setTypeface(mTypefaceHeading);
        buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext(), R.color.ColorButtonSelect));
        buttonResubmit.setTextColor(ContextCompat.getColor(buttonResubmit.getContext(), R.color.ColorWhite));
        buttonResubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isCreator == 1){
                    buttonResubmit.setEnabled(false);
                }else{
                    if (editTextReason.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Please enter a reason", "alert");
                    } else if (editTextReason.getText().toString().length() > 500) {
                        setSnackbar("Flag reason cannot be more than 500 characters", "alert");
                    } else{
                        isPublished = 0;

                        progressDialog = new ProgressDialog(CreateEditViewNewsActivity.this);
                        progressDialog.setMessage("Sending article review result ....");
                        progressDialog.setTitle("Resubmit new article");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        reviewText = editTextReason.getText().toString();

                        buttonResubmit.setEnabled(false);
                        String url = URL_API + NEWS_REVIEW_NEWS_ARTICLE;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response NEWS_REVIEW_NEWS_ARTICLE " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    buttonResubmit.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        result = responseObjectModel.getResponse();

                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        } else {
                                            if(result){
                                                setSnackbar("Review sent !", "confirm");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to review news. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to review news. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonResubmit.setEnabled(true);
                                    setSnackbar("Unable to review news. Please try again", "alert");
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

                                    params.put("review_message", reviewText);
                                    Log.d(TAG, "review_message " + reviewText);
                                    params.put("news_id", String.valueOf(newsId));
                                    Log.d(TAG, "news_id " + String.valueOf(newsId));
                                    params.put("is_published", String.valueOf(isPublished));
                                    Log.d(TAG, "is_published " + String.valueOf(isPublished));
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
                                    Log.d(TAG, "Response NEWS_REVIEW_NEWS_ARTICLE " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    buttonResubmit.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        result = responseObjectModel.getResponse();

                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        } else {
                                            if(result){
                                                setSnackbar("Review sent !", "confirm");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to review news. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to review news. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonResubmit.setEnabled(true);
                                    setSnackbar("Unable to review news. Please try again", "alert");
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

                                    params.put("review_message", reviewText);
                                    Log.d(TAG, "review_message " + reviewText);
                                    params.put("news_id", String.valueOf(newsId));
                                    Log.d(TAG, "news_id " + String.valueOf(newsId));
                                    params.put("is_published", String.valueOf(isPublished));
                                    Log.d(TAG, "is_published " + String.valueOf(isPublished));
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
                }
            }
        });

        buttonApproved.setText("Approved");
        buttonApproved.setTypeface(mTypefaceHeading);
        buttonApproved.setBackgroundColor(ContextCompat.getColor(buttonApproved.getContext(), R.color.GuestColorAccent));
        buttonApproved.setTextColor(ContextCompat.getColor(buttonApproved.getContext(), R.color.ColorWhite));
        buttonApproved.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isCreator == 1){
                    buttonApproved.setEnabled(false);
                }else{
                    if (editTextReason.getText().toString().length() > 500) {
                        setSnackbar("Reason cannot be more than 500 characters", "alert");
                    }else{
                        progressDialog = new ProgressDialog(CreateEditViewNewsActivity.this);
                        progressDialog.setMessage("Preparing to publish news article ....");
                        progressDialog.setTitle("Approve news article");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        isPublished = 1;

                        reviewText = editTextReason.getText().toString();

                        buttonApproved.setEnabled(false);
                        String url = URL_API + NEWS_REVIEW_NEWS_ARTICLE;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response NEWS_REVIEW_NEWS_ARTICLE " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    buttonApproved.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        result = responseObjectModel.getResponse();

                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        } else {
                                            if(result){
                                                setSnackbar("Review sent !", "confirm");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to review news. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to review news. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonApproved.setEnabled(true);
                                    setSnackbar("Unable to review news. Please try again", "alert");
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

                                    params.put("review_message", reviewText);
                                    Log.d(TAG, "review_message " + reviewText);
                                    params.put("news_id", String.valueOf(newsId));
                                    Log.d(TAG, "news_id " + String.valueOf(newsId));
                                    params.put("is_published", String.valueOf(isPublished));
                                    Log.d(TAG, "is_published " + String.valueOf(isPublished));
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
                                    Log.d(TAG, "Response NEWS_REVIEW_NEWS_ARTICLE " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    buttonApproved.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        result = responseObjectModel.getResponse();

                                        if (error) {
                                            setSnackbar(errorMessage, "alert");
                                            progressDialog.dismiss();
                                        } else {
                                            if(result){
                                                setSnackbar("Review sent !", "confirm");
                                                progressDialog.dismiss();
                                                finish();
                                            }else{
                                                setSnackbar("Unable to review news. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to review news. Please try again", "alert");
                                        progressDialog.dismiss();
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonApproved.setEnabled(true);
                                    setSnackbar("Unable to review news. Please try again", "alert");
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

                                    params.put("review_message", reviewText);
                                    Log.d(TAG, "review_message " + reviewText);
                                    params.put("news_id", String.valueOf(newsId));
                                    Log.d(TAG, "news_id " + String.valueOf(newsId));
                                    params.put("is_published", String.valueOf(isPublished));
                                    Log.d(TAG, "is_published " + String.valueOf(isPublished));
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
                }
            }
        });


        cardViewSubmission.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        buttonSubmit.setText("Submit");
        buttonSubmit.setTypeface(mTypefaceHeading);
        buttonSubmit.setBackgroundColor(ContextCompat.getColor(buttonSubmit.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        buttonSubmit.setTextColor(ContextCompat.getColor(buttonSubmit.getContext(), R.color.ColorWhite));
        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isCreator == 1){
                    if (type.equalsIgnoreCase("create")) {
                        buttonSubmit.setEnabled(false);
                    }else{
                        if(isSubmitted > 0){
                            setSnackbar("Article already sent for review", "confirm");
                        }else{
                            progressDialog = new ProgressDialog(CreateEditViewNewsActivity.this);
                            progressDialog.setMessage("Submitting news article ....");
                            progressDialog.setTitle("Submit news article for approval");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            buttonSubmit.setEnabled(false);
                            String url = URL_API + NEWS_SUBMIT_NEWS_ARTICLE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if(IS_COMPRESSED > 0){
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NEWS_SUBMIT_NEWS_ARTICLE " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        buttonSubmit.setEnabled(true);
                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();

                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if(result){
                                                    setSnackbar("Article sent for review!", "confirm");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to send article for review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to send article for review. Please try again", "alert");
                                            progressDialog.dismiss();
                                            Log.d(TAG, "Response is empty error");
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        buttonSubmit.setEnabled(true);
                                        setSnackbar("Unable to send article for review. Please try again", "alert");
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

                                        params.put("news_id", String.valueOf(newsId));
                                        Log.d(TAG, "news_id " + String.valueOf(newsId));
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
                                        Log.d(TAG, "Response NEWS_SUBMIT_NEWS_ARTICLE " + response);

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        buttonSubmit.setEnabled(true);
                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();

                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if(result){
                                                    setSnackbar("Article sent for review!", "confirm");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to send article for review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to send article for review. Please try again", "alert");
                                            progressDialog.dismiss();
                                            Log.d(TAG, "Response is empty error");
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        buttonSubmit.setEnabled(true);
                                        setSnackbar("Unable to send article for review. Please try again", "alert");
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

                                        params.put("news_id", String.valueOf(newsId));
                                        Log.d(TAG, "news_id " + String.valueOf(newsId));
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
                    }
                }else{
                    buttonSubmit.setEnabled(false);
                }
            }
        });


        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        
        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
        }


        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                    finish();
                }else if (changesMade) {
                    if (headlineImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select a headline image", "alert");
                    } else if (editTextHeadline.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("News headline cannot be blank", "alert");
                    } else if (editTextHeadline.getText().toString().length() > 500) {
                        setSnackbar("News headline cannot be more than 150 characters", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewNewsActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new article");
                            } else {
                                progressDialog.setTitle("Updating article");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            newsHeadline = editTextHeadline.getText().toString();

                            if (type.equalsIgnoreCase("create")) {
                                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);
                                databaseReferenceNewsChats = databaseReferenceMain.child("guest_school_id_" + String.valueOf(guestSchoolId))
                                        .child("news");

                                /*News chat*/
                                room = databaseReferenceNewsChats.push().getKey();
                                databaseReferenceNewsRoom = databaseReferenceNewsChats.child(room);
                                databaseReferenceNewsRoomChat = databaseReferenceNewsRoom.child("chat");
                                databaseReferenceNewsRoomBody = databaseReferenceNewsRoom.child("body");
                                databaseReferenceNewsRoomIsTyping = databaseReferenceNewsRoomBody.child("is_typing");
                                databaseReferenceNewsRoomTypingCount = databaseReferenceNewsRoomIsTyping.child("typing_count");

                                /*firebaseFirstMessageNewsId = databaseReferenceNewsRoomChat.push().getKey();
                                String firstNewsMessage = "Hi ! This is an auto generated group consisting of all the students in your class " + classTitle +
                                        ".Please follow all the social media guidelines laid out by your institute. " +
                                        "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                        " Thank you !";
                                Map<String, Object> messageMapStudent = new HashMap<String, Object>();
                                messageMapStudent.put("chatId", firebaseFirstMessageNewsId);
                                messageMapStudent.put("chatMessage", firstNewsMessage);
                                messageMapStudent.put("chatMessageType", "text");
                                messageMapStudent.put("chatUserId", USER_ID);
                                messageMapStudent.put("chatUserName", USER_NAME);
                                messageMapStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                messageMapStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                messageMapStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                databaseReferenceNewsRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
                                    @Override
                                    public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                        if (databaseError != null) {
                                            Log.e(TAG, "Failed to write message", databaseError.toException());
                                        }
                                    }
                                });*/
                            }

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + NEWS_CREATE_UPDATE_NEWS_ARTICLE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NEWS_CREATE_UPDATE_NEWS_ARTICLE " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        int responseId;

                                        if (!response.isEmpty()) {
                                            if (type.equalsIgnoreCase("create")) {
                                                ResponseWithIdObjectModel responseWithIdObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                                error = responseWithIdObjectModel.isError();
                                                errorMessage = responseWithIdObjectModel.getErrorMessage();
                                                responseId = responseWithIdObjectModel.getResponseId();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    type = "update";
                                                    isCreator = 1;
                                                    isPublished = 0;
                                                    newsId = responseId;
                                                    activityTitle = "Edit news article - "+newsHeadline;
                                                    setViews(context);

                                                    Intent intent = new Intent(context, NewsPagesListActivity.class);
                                                    intent.putExtra("is_creator", isCreator);
                                                    intent.putExtra("activity_title", "List of pages in article");
                                                    intent.putExtra("news_id", newsId);
                                                    intent.putExtra("is_published",isPublished);
                                                    startActivity(intent);
                                                }
                                            }else{
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                result = responseObjectModel.getResponse();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    if(result){
                                                        setSnackbar("News article has been updated", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create news article. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create news article. Please try again", "alert");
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

                                        params.put("type", type);
                                        params.put("room", room);
                                        params.put("article_headline", newsHeadline);
                                        params.put("article_headline_image_link", headlineImageLink);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("news_id", String.valueOf(newsId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "room " + room);
                                        Log.d(TAG, "article_headline " + newsHeadline);
                                        Log.d(TAG, "article_headline_image_link " + headlineImageLink);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "news_id " + String.valueOf(newsId));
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
                            } else {
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NEWS_CREATE_UPDATE_NEWS_ARTICLE " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;
                                        int responseId;


                                        if (!response.isEmpty()) {
                                            if (type.equalsIgnoreCase("create")) {
                                                ResponseWithIdObjectModel responseWithIdObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                                error = responseWithIdObjectModel.isError();
                                                errorMessage = responseWithIdObjectModel.getErrorMessage();
                                                responseId = responseWithIdObjectModel.getResponseId();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    type = "update";
                                                    isCreator = 1;
                                                    isPublished = 0;
                                                    newsId = responseId;
                                                    activityTitle = "Edit news article - "+newsHeadline;
                                                    setViews(context);

                                                    Intent intent = new Intent(context, NewsPagesListActivity.class);
                                                    intent.putExtra("is_creator", isCreator);
                                                    intent.putExtra("activity_title", "List of pages in article");
                                                    intent.putExtra("news_id", newsId);
                                                    intent.putExtra("is_published",isPublished);
                                                    startActivity(intent);
                                                }
                                            }else{
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                result = responseObjectModel.getResponse();

                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    if(result){
                                                        setSnackbar("News article has been updated", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar(errorMessage, "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create news article. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create news page. Please try again", "alert");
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

                                        params.put("type", type);
                                        params.put("room", room);
                                        params.put("article_headline", newsHeadline);
                                        params.put("article_headline_image_link", headlineImageLink);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("news_id", String.valueOf(newsId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "room " + room);
                                        Log.d(TAG, "article_headline " + newsHeadline);
                                        Log.d(TAG, "article_headline_image_link " + headlineImageLink);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "news_id " + String.valueOf(newsId));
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
                } else {
                    finish();
                }
            }
        });


        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit) {
                    canEdit = false;
                    setSnackbar("Editing disabled", "info");
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        fabPages.setImageResource(R.drawable.ic_list_white_24dp);
        fabPages.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                R.color.MainColorPrimary)));
        fabPages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), NewsPagesListActivity.class);
                intent.putExtra("is_creator", isCreator);
                intent.putExtra("activity_title", "List of pages in article - "+newsHeadline);
                intent.putExtra("news_id", newsId);
                intent.putExtra("is_published",isPublished);
                startActivity(intent);
            }
        });

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            isDeleted = 0;
            activityTitle = "Create a new article";
        } else {
            /*Get individual flag*/
            activityTitle = getIntent().getStringExtra("activity_title");
            newsId = getIntent().getIntExtra("news_id", 0);
            isCreator = getIntent().getIntExtra("is_creator", 0);
            headlineImageLink = getIntent().getStringExtra("image_link");
            newsHeadline = getIntent().getStringExtra("headline");
            isDeleted = getIntent().getIntExtra("is_deleted", 0);
            isPublished = getIntent().getIntExtra("is_published", 0);
            isReviewed = getIntent().getIntExtra("is_reviewed", 0);
            reviewText = getIntent().getStringExtra("review_text");
            isSubmitted = getIntent().getIntExtra("is_submitted", 0);
            canReview = getIntent().getIntExtra("can_review", 0);

            Log.d(TAG, "Response can_review " + String.valueOf(canReview));
            setViews(this);
        }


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
                    fabEdit.setVisibility(GONE);
                    fabPages.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                        if(newsId > 0){
                            fabPages.setVisibility(VISIBLE);
                        }else{
                            fabPages.setVisibility(GONE);
                        }
                    }else{
                        fabSend.show();
                        fabPages.setVisibility(VISIBLE);
                        if(isCreator > 0){
                            fabEdit.setVisibility(VISIBLE);
                        }else{
                            if(canReview > 0){
                                fabEdit.setVisibility(VISIBLE);
                            }else{
                                fabEdit.setVisibility(GONE);
                            }
                        }
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewSubmit.setVisibility(GONE);
            cardViewSubmission.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);

            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                cardViewSubmit.setVisibility(VISIBLE);
                cardViewDelete.setVisibility(GONE);
                cardViewSubmission.setVisibility(GONE);
                if(isPublished > 0){
                    fabEdit.setVisibility(GONE);
                }else{
                    if(isReviewed > 0){
                        cardViewSubmit.setVisibility(VISIBLE);

                        buttonApproved.setVisibility(GONE);
                        buttonResubmit.setVisibility(VISIBLE);
                        buttonApproved.setEnabled(false);
                        buttonResubmit.setEnabled(false);
                        buttonResubmit.setText("Resubmit with changes");
                        buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext(), R.color.ColorRed));

                        linearLayoutReviewButtons.setWeightSum(1f);

                        textInputLayoutReason.setVisibility(VISIBLE);
                        editTextReason.setVisibility(VISIBLE);
                        textInputLayoutReason.setEnabled(false);
                        editTextReason.setEnabled(false);

                        fabEdit.setVisibility(GONE);
                    }else {
                        if(isSubmitted > 0){
                            cardViewSubmit.setVisibility(VISIBLE);
                            if (canReview > 0) {
                                if (canEdit) {
                                    buttonApproved.setEnabled(true);
                                    buttonResubmit.setEnabled(true);

                                    /*buttonApproved.setVisibility(VISIBLE);
                                    buttonResubmit.setVisibility(VISIBLE);*/

                                    AnimationHelper.expand(linearLayoutReviewButtons);

                                    /*AnimationHelper.expand(buttonApproved);sdfds
                                    AnimationHelper.expand(buttonResubmit);*/
                                } else {
                                    buttonApproved.setEnabled(false);
                                    buttonResubmit.setEnabled(false);

                                    AnimationHelper.collapse(linearLayoutReviewButtons);

                                   /* buttonApproved.setVisibility(GONE);
                                    buttonResubmit.setVisibility(GONE);*/

                                   /* AnimationHelper.collapse(buttonApproved);
                                    AnimationHelper.collapse(buttonResubmit);*/
                                }

                                buttonResubmit.setText("Resubmit");
                                buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext(),
                                        R.color.ColorButtonSelect));

                                buttonApproved.setText("Approved");
                                buttonApproved.setBackgroundColor(ContextCompat.getColor(buttonApproved.getContext(),
                                        R.color.GuestColorAccent));

                                fabEdit.setVisibility(VISIBLE);
                            }else{
                                fabEdit.setVisibility(GONE);
                            }
                        }else{
                            cardViewSubmit.setVisibility(GONE);
                            fabEdit.setVisibility(GONE);
                        }
                    }
                }
            }else{
                if(isPublished > 0){
                    cardViewSubmission.setVisibility(GONE);
                    cardViewSubmit.setVisibility(GONE);
                    cardViewDelete.setVisibility(GONE);
                    fabEdit.setVisibility(GONE);
                }else{
                    cardViewSubmit.setVisibility(VISIBLE);
                    cardViewDelete.setVisibility(VISIBLE);

                    if(isCreator > 0){
                        if(isReviewed > 0){
                            buttonApproved.setVisibility(GONE);
                            buttonResubmit.setVisibility(VISIBLE);
                            buttonApproved.setEnabled(false);
                            buttonResubmit.setEnabled(false);
                            buttonResubmit.setText("Resubmit with changes");
                            buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext(),
                                    R.color.ColorRed));

                            linearLayoutReviewButtons.setWeightSum(1f);

                            textInputLayoutReason.setVisibility(VISIBLE);
                            editTextReason.setVisibility(VISIBLE);
                            textInputLayoutReason.setEnabled(false);
                            editTextReason.setEnabled(false);

                            fabEdit.setVisibility(VISIBLE);

                            cardViewSubmission.setVisibility(VISIBLE);
                            buttonSubmit.setVisibility(VISIBLE);
                            buttonSubmit.setEnabled(true);
                            buttonSubmit.setText("Resubmit");
                        }else{
                            if(isSubmitted > 0){
                                cardViewSubmission.setVisibility(GONE);
                                buttonSubmit.setVisibility(GONE);
                                buttonSubmit.setEnabled(false);

                                buttonApproved.setVisibility(GONE);
                                buttonResubmit.setVisibility(VISIBLE);
                                buttonApproved.setEnabled(false);
                                buttonResubmit.setEnabled(false);
                                buttonResubmit.setText("Review pending");
                                buttonResubmit.setBackgroundColor(ContextCompat.getColor(context
                                        ,R.color.ColorWarning));

                                linearLayoutReviewButtons.setWeightSum(1f);

                                textInputLayoutReason.setVisibility(GONE);
                                editTextReason.setVisibility(GONE);
                                textInputLayoutReason.setEnabled(false);
                                editTextReason.setEnabled(false);

                                fabEdit.setVisibility(GONE);
                            }else{
                                cardViewSubmit.setVisibility(GONE);
                                fabEdit.setVisibility(VISIBLE);

                                cardViewSubmission.setVisibility(VISIBLE);
                                buttonSubmit.setVisibility(VISIBLE);
                                buttonSubmit.setEnabled(true);
                                buttonSubmit.setText("Submit");
                            }
                        }
                    }else{
                        if(isReviewed > 0){
                            buttonApproved.setVisibility(GONE);
                            buttonResubmit.setVisibility(VISIBLE);
                            buttonApproved.setEnabled(false);
                            buttonResubmit.setEnabled(false);
                            buttonResubmit.setText("Resubmit with changes");
                            buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext(),
                                    R.color.ColorRed));

                            linearLayoutReviewButtons.setWeightSum(1f);

                            textInputLayoutReason.setVisibility(VISIBLE);
                            editTextReason.setVisibility(VISIBLE);
                            textInputLayoutReason.setEnabled(false);
                            editTextReason.setEnabled(false);

                            fabEdit.setVisibility(GONE);
                        }else{
                            if(canReview > 0){
                                if(canEdit){
                                    AnimationHelper.expand(buttonApproved);
                                    AnimationHelper.expand(buttonResubmit);
                                }else{
                                    AnimationHelper.collapse(buttonApproved);
                                    AnimationHelper.collapse(buttonResubmit);
                                }

                                buttonApproved.setVisibility(VISIBLE);
                                buttonResubmit.setVisibility(VISIBLE);

                                linearLayoutReviewButtons.setWeightSum(2f);

                                buttonResubmit.setText("Resubmit");
                                buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext(),
                                        R.color.ColorButtonSelect));

                                buttonApproved.setText("Approved");
                                buttonApproved.setBackgroundColor(ContextCompat.getColor(buttonApproved.getContext(),
                                        R.color.GuestColorAccent));

                                fabEdit.setVisibility(VISIBLE);
                            }else{
                                cardViewSubmit.setVisibility(VISIBLE);
                                fabEdit.setVisibility(GONE);

                                buttonApproved.setVisibility(GONE);
                                buttonResubmit.setVisibility(VISIBLE);
                                buttonApproved.setEnabled(false);
                                buttonResubmit.setEnabled(false);
                                buttonResubmit.setText("Review pending");
                                buttonResubmit.setBackgroundColor(ContextCompat.getColor(buttonResubmit.getContext()
                                        ,R.color.ColorWarning));

                                linearLayoutReviewButtons.setWeightSum(1f);

                                textInputLayoutReason.setVisibility(GONE);
                                editTextReason.setVisibility(GONE);
                                textInputLayoutReason.setEnabled(false);
                                editTextReason.setEnabled(false);

                                cardViewSubmission.setVisibility(GONE);
                                buttonSubmit.setVisibility(GONE);
                                buttonSubmit.setEnabled(false);
                                buttonSubmit.setText("PENDING REVIEW");
                            }
                        }
                    }
                }
            }
        }

        if (canEdit) {
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                checkBoxDelete.setEnabled(false);
                textInputLayoutHeadline.setEnabled(false);
                editTextHeadline.setEnabled(false);
                imageViewImage.setClickable(false);

                if(isPublished > 0){
                    textInputLayoutReason.setEnabled(false);
                    editTextReason.setEnabled(false);
                }else{
                    if(canReview > 0){
                        if(isReviewed > 0){
                            textInputLayoutReason.setEnabled(false);
                            editTextReason.setEnabled(false);
                        }else{
                            if(isSubmitted > 0){
                                textInputLayoutReason.setEnabled(true);
                                editTextReason.setEnabled(true);
                            }else{
                                textInputLayoutReason.setEnabled(false);
                                editTextReason.setEnabled(false);
                            }
                        }
                    }else{
                        textInputLayoutReason.setEnabled(false);
                        editTextReason.setEnabled(false);
                    }
                }
            }else{
                if(isPublished > 0){
                    textInputLayoutHeadline.setEnabled(false);
                    editTextHeadline.setEnabled(false);
                    textInputLayoutReason.setEnabled(false);
                    editTextReason.setEnabled(false);
                }else{
                    if(canReview > 0){
                        if(isReviewed > 0){
                            textInputLayoutReason.setEnabled(false);
                            editTextReason.setEnabled(false);

                            if(isCreator > 0){
                                textInputLayoutHeadline.setEnabled(true);
                                editTextHeadline.setEnabled(true);
                                checkBoxDelete.setEnabled(true);
                            }else{
                                textInputLayoutHeadline.setEnabled(false);
                                editTextHeadline.setEnabled(false);
                                checkBoxDelete.setEnabled(false);
                            }
                        }else{
                            if(isSubmitted > 0){
                                textInputLayoutReason.setEnabled(true);
                                editTextReason.setEnabled(true);
                                textInputLayoutHeadline.setEnabled(false);
                                editTextHeadline.setEnabled(false);
                                checkBoxDelete.setEnabled(false);
                            }else{
                                textInputLayoutHeadline.setEnabled(true);
                                editTextHeadline.setEnabled(true);
                                checkBoxDelete.setEnabled(true);
                                textInputLayoutReason.setEnabled(false);
                                editTextReason.setEnabled(false);
                            }
                        }
                    }else{
                        textInputLayoutReason.setEnabled(false);
                        editTextReason.setEnabled(false);
                        if(isCreator > 0){
                            textInputLayoutHeadline.setEnabled(true);
                            editTextHeadline.setEnabled(true);
                            checkBoxDelete.setEnabled(true);
                        }else{
                            textInputLayoutHeadline.setEnabled(false);
                            editTextHeadline.setEnabled(false);
                            checkBoxDelete.setEnabled(false);
                        }
                    }
                }
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxDelete.setEnabled(false);
            textInputLayoutReason.setEnabled(false);
            editTextReason.setEnabled(false);
            textInputLayoutHeadline.setEnabled(false);
            editTextHeadline.setEnabled(false);
            buttonResubmit.setEnabled(false);
            buttonApproved.setEnabled(false);

            textInputLayoutHeadline.setEnabled(false);
            editTextHeadline.setEnabled(false);

            textInputLayoutReason.setEnabled(false);
            editTextReason.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!newsHeadline.equalsIgnoreCase("")) {
            editTextHeadline.setText(newsHeadline);
        }

        if (!reviewText.equalsIgnoreCase("")) {
            editTextReason.setText(reviewText);
        }

        if (isDeleted > 0) {
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        fabEdit.setVisibility(VISIBLE);

        /*Image Code*/
        if (!headlineImageLink.equalsIgnoreCase("")) {
            if (headlineImageLink != null) {
                if (headlineImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(headlineImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(headlineImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewImage.getContext()).clear(
                        imageViewImage.getRootView());
                imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        } else {
            imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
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
                }break;

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    headlineImageLink = data.getStringExtra("file_path");
                    if (headlineImageLink != null) {
                        if (headlineImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(headlineImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(headlineImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        }
                    } else {
                        imageViewImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                        Glide.with(imageViewImage.getContext()).clear(
                                imageViewImage.getRootView());
                    }
                }break;

                default: {
                    /*Do nothing*/
                }break;
            }
        }else if (resultCode == UCrop.RESULT_ERROR) {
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
                            ActivityCompat.requestPermissions(CreateEditViewNewsActivity.this,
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
        mAlertDialog = builder.show();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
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

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(1, 1);

        //uCrop = basisConfig(uCrop);
        //uCrop = advancedConfig(uCrop);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditViewNewsActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String newsTitleForFileTemp = "news_"+String.valueOf(newsId)+"_"+editTextHeadline.getText().toString();
            String newsTitleForFile = newsTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("news");
            String fileName = "record_news_image_userId_" + String.valueOf(USER_ID) + "_" + newsTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewNewsActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewNewsActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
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
