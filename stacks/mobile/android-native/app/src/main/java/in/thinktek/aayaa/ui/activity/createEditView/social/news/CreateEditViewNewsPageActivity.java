package in.thinktek.aayaa.ui.activity.createEditView.social.news;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_CLASS_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_CREATE_UPDATE_NEWS_PAGE;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_FLAG_PAGE;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_CAN_REVIEW_NEWS;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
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
import android.widget.CompoundButton;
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
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;

public class CreateEditViewNewsPageActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewNewsPageActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String flagText = "",pageImageLink = "",pageText = "";
    int newsPageId = 0,isFlagged = 0,hasImage = 0,hasText = 0, newsId = 0, isCreator = 1;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    ImageView imageViewImage;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    CheckBox checkBoxHasText;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewFlag;
    LinearLayout linearLayoutFlag;
    CheckBox checkBoxFlag;
    TextInputLayout textInputLayoutFlag;
    EditText editTextFlag;
    Button buttonFlag;

    private StorageReference storageReference;
    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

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

        setContentView(R.layout.activity_create_edit_view_news_page);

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
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        checkBoxHasText = findViewById(R.id.check_box_has_text);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);


        cardViewFlag = findViewById(R.id.card_view_flag);
        linearLayoutFlag = findViewById(R.id.linear_layout_flag);
        checkBoxFlag = findViewById(R.id.check_box_flag);
        textInputLayoutFlag = findViewById(R.id.text_input_layout_flag);
        editTextFlag = findViewById(R.id.edit_text_flag);
        buttonFlag = findViewById(R.id.button_flag);


        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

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
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (hasImage == 0) {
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
                    hasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    hasImage = 0;
                }
            }
        });

        imageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (hasText == 0) {
            AnimationHelper.collapse(textInputLayoutDescription);
            checkBoxHasText.setChecked(false);
        } else {
            AnimationHelper.expand(textInputLayoutDescription);
            checkBoxHasText.setChecked(true);
        }

        checkBoxHasText.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasText.setTypeface(mTypefaceSubHeading);
        checkBoxHasText.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(textInputLayoutDescription);
                    hasText = 1;
                } else {
                    AnimationHelper.collapse(textInputLayoutDescription);
                    hasText = 0;
                }
            }
        });
        
        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Text");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Text");
        }


        cardViewFlag.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (isFlagged == 0) {
            AnimationHelper.collapse(textInputLayoutFlag);
            AnimationHelper.collapse(buttonFlag);
            checkBoxFlag.setChecked(false);
        } else {
            AnimationHelper.expand(textInputLayoutFlag);
            AnimationHelper.expand(buttonFlag);
            checkBoxFlag.setChecked(true);
        }

        checkBoxFlag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxFlag.setTypeface(mTypefaceSubHeading);
        checkBoxFlag.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(textInputLayoutFlag);
                    AnimationHelper.expand(buttonFlag);
                    isFlagged = 1;
                } else {
                    AnimationHelper.collapse(textInputLayoutFlag);
                    AnimationHelper.collapse(buttonFlag);
                    isFlagged = 0;
                }
            }
        });

        textInputLayoutFlag.setCounterEnabled(true);
        textInputLayoutFlag.setErrorEnabled(true);
        textInputLayoutFlag.setCounterMaxLength(500);
        textInputLayoutFlag.setTypeface(mTypefaceHeading);

        editTextFlag.setTypeface(mTypefaceSubHeading);
        editTextFlag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFlag.setHint("");
            editTextFlag.setHint("Reason");
            editTextFlag.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFlag.setHint("");
            textInputLayoutFlag.setHint("Reason");
        }

        buttonFlag.setTypeface(mTypefaceHeading);
        buttonFlag.setBackgroundColor(ContextCompat.getColor(buttonFlag.getContext(), R.color.ColorButtonSelect));
        buttonFlag.setTextColor(ContextCompat.getColor(buttonFlag.getContext(), R.color.ColorWhite));
        buttonFlag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (editTextFlag.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Please enter a reason", "alert");
                } else if (editTextFlag.getText().toString().length() > 500) {
                    setSnackbar("Flag reason cannot be more than 500 characters", "alert");
                } else{
                    flagText = editTextFlag.getText().toString();

                    buttonFlag.setEnabled(false);
                    String url = URL_API + NEWS_FLAG_PAGE;
                    progressDialog = new ProgressDialog(CreateEditViewNewsPageActivity.this);
                    progressDialog.setMessage("Flagging ....");
                    progressDialog.setTitle("Flag article page");
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.show();

                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response NEWS_FLAG_PAGE " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                buttonFlag.setEnabled(true);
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
                                            setSnackbar("Page flagged !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar("Unable to flag page. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to flag page. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonFlag.setEnabled(true);
                                setSnackbar("Unable to flag page. Please try again", "alert");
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

                                params.put("flag_text", flagText);
                                Log.d(TAG, "flag_text " + flagText);
                                params.put("news_page_id", String.valueOf(newsPageId));
                                Log.d(TAG, "news_page_id " + String.valueOf(newsPageId));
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
                                Log.d(TAG, "Response NEWS_FLAG_PAGE " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                buttonFlag.setEnabled(true);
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
                                            setSnackbar("Page flagged !", "confirm");
                                            progressDialog.dismiss();
                                            finish();
                                        }else{
                                            setSnackbar("Unable to flag page. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                } else {
                                    setSnackbar("Unable to flag page. Please try again", "alert");
                                    progressDialog.dismiss();
                                    Log.d(TAG, "Response is empty error");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                buttonFlag.setEnabled(true);
                                setSnackbar("Unable to flag page. Please try again", "alert");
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

                                params.put("flag_text", flagText);
                                Log.d(TAG, "flag_text " + flagText);
                                params.put("news_page_id", String.valueOf(newsPageId));
                                Log.d(TAG, "news_page_id " + String.valueOf(newsPageId));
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
        });


        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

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
                    if (checkBoxHasImage.isChecked() && pageImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select a page image", "alert");
                    } else if (checkBoxHasText.isChecked() && editTextDescription.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("News page description cannot be blank", "alert");
                    } else if (checkBoxHasText.isChecked() && editTextDescription.getText().toString().length() > 500) {
                        setSnackbar("News page description cannot be more than 150 characters", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewNewsPageActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new page");
                            } else {
                                progressDialog.setTitle("Updating page");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxHasImage.isChecked()) {
                                hasImage = 1;
                            } else {
                                hasImage = 0;
                            }

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (checkBoxHasText.isChecked()) {
                                hasText = 1;
                            } else {
                                hasText = 0;
                            }

                            pageText = editTextDescription.getText().toString();

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + NEWS_CREATE_UPDATE_NEWS_PAGE;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NEWS_CREATE_UPDATE_NEWS_PAGE " + response);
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
                                                progressDialog.dismiss();
                                            } else {
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("News page has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create news page. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create news page. Please try again", "alert");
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
                                        params.put("news_id", String.valueOf(newsId));
                                        params.put("has_text", String.valueOf(hasText));
                                        params.put("text", pageText);
                                        params.put("image_link", pageImageLink);
                                        params.put("has_image", String.valueOf(hasImage));

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("news_page_id", String.valueOf(newsPageId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "news_id " + String.valueOf(newsId));
                                        Log.d(TAG, "has_text " + String.valueOf(hasText));
                                        Log.d(TAG, "text " + pageText);
                                        Log.d(TAG, "image_link " + pageImageLink);
                                        Log.d(TAG, "has_image " + String.valueOf(hasImage));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "news_page_id " + String.valueOf(newsPageId));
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
                                        Log.d(TAG, "Response NEWS_CREATE_UPDATE_NEWS_PAGE " + response);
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
                                                progressDialog.dismiss();
                                            } else {
                                                result = responseObjectModel.getResponse();
                                                if(result){
                                                    setSnackbar("News page has been created", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to create news page. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create news page. Please try again", "alert");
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
                                        params.put("news_id", String.valueOf(newsId));
                                        params.put("has_text", String.valueOf(hasText));
                                        params.put("text", pageText);
                                        params.put("image_link", pageImageLink);
                                        params.put("has_image", String.valueOf(hasImage));

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("news_page_id", String.valueOf(newsPageId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "news_id " + String.valueOf(newsId));
                                        Log.d(TAG, "has_text " + String.valueOf(hasText));
                                        Log.d(TAG, "text " + pageText);
                                        Log.d(TAG, "image_link " + pageImageLink);
                                        Log.d(TAG, "has_image " + String.valueOf(hasImage));

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "news_page_id " + String.valueOf(newsPageId));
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

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            isDeleted = 0;
            activityTitle = "Create a news page";
            newsId = getIntent().getIntExtra("news_id", 0);
        } else {
            /*Get individual flag*/
            activityTitle = "Edit news page";
            newsPageId = getIntent().getIntExtra("news_page_id", 0);
            hasImage = getIntent().getIntExtra("has_image", 0);
            pageImageLink = getIntent().getStringExtra("image_link");
            hasText = getIntent().getIntExtra("has_text", 0);
            pageText = getIntent().getStringExtra("text");
            isDeleted = getIntent().getIntExtra("is_deleted", 0);
            isFlagged = getIntent().getIntExtra("is_flagged", 0);
            flagText = getIntent().getStringExtra("flag_text");
            isCreator = getIntent().getIntExtra("is_creator",1);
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
                } else {
                    // keyboard is closed
                    if(type.equalsIgnoreCase("create")){
                        fabSend.show();
                        fabEdit.setVisibility(GONE);
                    }else{
                        fabSend.show();
                        fabEdit.setVisibility(VISIBLE);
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
            cardViewFlag.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("student")){
                cardViewDelete.setVisibility(VISIBLE);
            }else{
                cardViewDelete.setVisibility(GONE);
            }

            fabEdit.setVisibility(VISIBLE);

            if(isCreator > 0){
                if(isFlagged > 0){
                    cardViewFlag.setVisibility(VISIBLE);
                }else{
                    cardViewFlag.setVisibility(GONE);
                }
            }else{
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                    if(IS_CLASS_TEACHER){
                        cardViewFlag.setVisibility(VISIBLE);
                    }else{
                        cardViewFlag.setVisibility(GONE);
                    }
                }else if(USER_ACCOUNT_TYPE.equalsIgnoreCase("student")){
                    if(STUDENT_CAN_REVIEW_NEWS > 0){
                        cardViewFlag.setVisibility(VISIBLE);
                    }else{
                        cardViewFlag.setVisibility(GONE);
                    }
                }else{
                    if(isFlagged > 0){
                        cardViewFlag.setVisibility(VISIBLE);
                    }else{
                        cardViewFlag.setVisibility(GONE);
                    }
                }
            }
        }

        if (canEdit) {
            if(isCreator > 0){
                checkBoxHasImage.setEnabled(true);
                checkBoxDelete.setEnabled(true);
                checkBoxHasText.setEnabled(true);

                textInputLayoutDescription.setEnabled(true);
                editTextDescription.setEnabled(true);

                imageViewImage.setClickable(true);

                checkBoxFlag.setEnabled(false);
                textInputLayoutFlag.setEnabled(false);
                editTextFlag.setEnabled(false);
            }else{
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                    if(IS_CLASS_TEACHER){
                        checkBoxHasImage.setEnabled(false);
                        checkBoxDelete.setEnabled(false);
                        checkBoxHasText.setEnabled(false);

                        textInputLayoutDescription.setEnabled(false);
                        editTextDescription.setEnabled(false);

                        imageViewImage.setClickable(false);

                        checkBoxFlag.setEnabled(true);
                        textInputLayoutFlag.setEnabled(true);
                        editTextFlag.setEnabled(true);

                        buttonFlag.setVisibility(VISIBLE);
                    }else{
                        checkBoxHasImage.setEnabled(false);
                        checkBoxDelete.setEnabled(false);
                        checkBoxHasText.setEnabled(false);

                        textInputLayoutDescription.setEnabled(false);
                        editTextDescription.setEnabled(false);

                        imageViewImage.setClickable(false);

                        checkBoxFlag.setEnabled(false);
                        textInputLayoutFlag.setEnabled(false);
                        editTextFlag.setEnabled(false);
                    }
                }else if(USER_ACCOUNT_TYPE.equalsIgnoreCase("student")){
                    if(STUDENT_CAN_REVIEW_NEWS > 0){
                        checkBoxHasImage.setEnabled(false);
                        checkBoxDelete.setEnabled(false);
                        checkBoxHasText.setEnabled(false);

                        textInputLayoutDescription.setEnabled(false);
                        editTextDescription.setEnabled(false);

                        imageViewImage.setClickable(false);

                        checkBoxFlag.setEnabled(true);
                        textInputLayoutFlag.setEnabled(true);
                        editTextFlag.setEnabled(true);
                    }else{
                        checkBoxHasImage.setEnabled(false);
                        checkBoxDelete.setEnabled(false);
                        checkBoxHasText.setEnabled(false);

                        textInputLayoutDescription.setEnabled(false);
                        editTextDescription.setEnabled(false);

                        imageViewImage.setClickable(false);

                        checkBoxFlag.setEnabled(false);
                        textInputLayoutFlag.setEnabled(false);
                        editTextFlag.setEnabled(false);
                    }
                }else{
                    checkBoxHasImage.setEnabled(false);
                    checkBoxDelete.setEnabled(false);
                    checkBoxHasText.setEnabled(false);

                    textInputLayoutDescription.setEnabled(false);
                    editTextDescription.setEnabled(false);

                    imageViewImage.setClickable(false);

                    checkBoxFlag.setEnabled(false);
                    textInputLayoutFlag.setEnabled(false);
                    editTextFlag.setEnabled(false);
                }
            }

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasText.setEnabled(false);
            checkBoxFlag.setEnabled(false);

            textInputLayoutDescription.setEnabled(false);
            editTextDescription.setEnabled(false);

            textInputLayoutFlag.setEnabled(false);
            editTextFlag.setEnabled(false);

            imageViewImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!pageText.equalsIgnoreCase("")) {
            editTextDescription.setText(pageText);
        }

        if (!flagText.equalsIgnoreCase("")) {
            editTextFlag.setText(flagText);
        }

        if (hasText > 0) {
            checkBoxHasText.setChecked(true);
            AnimationHelper.expand(textInputLayoutDescription);
        }else{
            checkBoxHasText.setChecked(false);
            AnimationHelper.collapse(textInputLayoutDescription);
        }

        if(hasImage > 0){
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        }else{
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }

        if(isFlagged > 0){
            checkBoxFlag.setChecked(true);
            buttonFlag.setEnabled(false);
            buttonFlag.setText("Flagged");
            buttonFlag.setBackgroundColor(ContextCompat.getColor(context,R.color.ColorWarning));
            AnimationHelper.expand(textInputLayoutFlag);
            AnimationHelper.expand(buttonFlag);
        }else{
            checkBoxFlag.setChecked(false);
            AnimationHelper.collapse(textInputLayoutFlag);
            AnimationHelper.collapse(buttonFlag);
        }

        if (isDeleted > 0) {
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        fabEdit.setVisibility(VISIBLE);

        /*Image Code*/
        if (hasImage > 0) {
            if (pageImageLink != null) {
                if (pageImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(pageImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(pageImageLink)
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
                    pageImageLink = data.getStringExtra("file_path");
                    if (pageImageLink != null) {
                        if (pageImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(pageImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(pageImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        }
                    } else {
                        Glide.with(imageViewImage.getContext()).clear(
                                imageViewImage.getRootView());
                        imageViewImage.setImageResource(R.drawable.ic_account_circle_white_24dp);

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
                            ActivityCompat.requestPermissions(CreateEditViewNewsPageActivity.this,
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
        uCrop.start(CreateEditViewNewsPageActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String newsPageTitleForFileTemp = "news_page_"+String.valueOf(newsId);
            String newsPageTitleForFile = newsPageTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("news").child("pages");
            String fileName = "record_news_page_image_userId_" + String.valueOf(USER_ID) + "_" + newsPageTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewNewsPageActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewNewsPageActivity");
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
