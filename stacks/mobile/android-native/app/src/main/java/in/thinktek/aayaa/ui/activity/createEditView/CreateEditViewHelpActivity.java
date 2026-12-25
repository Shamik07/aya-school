package in.thinktek.aayaa.ui.activity.createEditView;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.HELP_CREATE_UPDATE_HELP;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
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
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerHelpUserTypeAdapter;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;

public class CreateEditViewHelpActivity extends AppCompatActivity {
    public static final String TAG = CreateEditViewHelpActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewHelpUserTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewImage, cardViewDetails;
    private LinearLayout linearLayoutMain, linearLayoutDetails;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private SquareLayout squareLayoutImage;

    private ScrollView scrollView;
    private TextInputLayout textInputLayoutTitle, textInputLayoutDescription;
    private EditText editTextTitle, editTextDescription;
    private AlertDialog alertDialog;
    private int levelHelpUserType[] = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
    private String type = "create", activityTitle = "", helpTitle = "", helpDescription = "",
            helpImageLink = "", helpVideoLink = "", helpYoutubeId = "", helpParent = "";
    private String helpUserType = "guest";
    private ProgressDialog progressDialog;
    private AyaRealtimeNode databaseReference, databaseReferenceHelpImages;
    private ImageView imageViewImage;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_PICTURE_SELECTED = 2;

    private TextInputLayout textInputLayoutVideoLink;
    private EditText editTextVideoLink;
    private TextInputLayout textInputLayoutYoutubeId;
    private EditText editTextYoutubeId;
    private TextInputLayout textInputLayoutParent;
    private EditText editTextParent;
    private Spinner spinnerHelpUserType;

    private CardView cardViewDelete;
    private CheckBox checkBoxDelete;

    int isDeleted = 0, helpId = 0;
    private boolean changesMade = false, canEdit = false;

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

        setContentView(R.layout.activity_create_edit_view_help);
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

        databaseReference = FirebaseRealtimeAdapter.getReference().child("help");
        databaseReferenceHelpImages = databaseReference.child("images");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewImage = findViewById(R.id.card_view_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);

        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);

        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        textInputLayoutVideoLink = findViewById(R.id.text_input_layout_video_link);
        editTextVideoLink = findViewById(R.id.edit_text_video_link);

        textInputLayoutYoutubeId = findViewById(R.id.text_input_layout_youtube_id);
        editTextYoutubeId = findViewById(R.id.edit_text_youtube_id);

        textInputLayoutParent = findViewById(R.id.text_input_layout_parent);
        editTextParent = findViewById(R.id.edit_text_parent);

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        textViewHelpUserTag = findViewById(R.id.text_view_user_tag);
        spinnerHelpUserType = findViewById(R.id.spinner_user);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        type = getIntent().getStringExtra("type");
        if(!type.equalsIgnoreCase("create")){
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

            helpId = getIntent().getIntExtra("help_id", 0);
            helpVideoLink = getIntent().getStringExtra("video_link");
            helpTitle = getIntent().getStringExtra("title");
            helpDescription = getIntent().getStringExtra("description");
            helpYoutubeId = getIntent().getStringExtra("youtube_id");
            helpImageLink = getIntent().getStringExtra("image_link");
            helpParent = getIntent().getStringExtra("parent");
            helpUserType = getIntent().getStringExtra("for_user_account_type");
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

        CustomSpinnerHelpUserTypeAdapter customSpinnerHelpUserTypeAdapter = new CustomSpinnerHelpUserTypeAdapter(this, levelHelpUserType);
        spinnerHelpUserType.setAdapter(customSpinnerHelpUserTypeAdapter);
        spinnerHelpUserType.setSelection(0);

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        activityTitle = "Create a help guide";
        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        textViewHelpUserTag.setText("User type");
        textViewHelpUserTag.setVisibility(View.VISIBLE);
        textViewHelpUserTag.setTypeface(mTypefaceHeading);
        textViewHelpUserTag.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));

        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        squareLayoutImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickSquareImageFromGallery();
            }
        });

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Help title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Help title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Help description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Help description");
        }

        
        textInputLayoutVideoLink.setCounterEnabled(true);
        textInputLayoutVideoLink.setErrorEnabled(true);
        textInputLayoutVideoLink.setCounterMaxLength(500);
        textInputLayoutVideoLink.setTypeface(mTypefaceHeading);

        editTextVideoLink.setTypeface(mTypefaceSubHeading);
        editTextVideoLink.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutVideoLink.setHint("");
            editTextVideoLink.setHint("Video link");
            editTextVideoLink.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextVideoLink.setHint("");
            textInputLayoutVideoLink.setHint("Video link");
        }


        textInputLayoutYoutubeId.setCounterEnabled(true);
        textInputLayoutYoutubeId.setErrorEnabled(true);
        textInputLayoutYoutubeId.setCounterMaxLength(250);
        textInputLayoutYoutubeId.setTypeface(mTypefaceHeading);

        editTextYoutubeId.setTypeface(mTypefaceSubHeading);
        editTextYoutubeId.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutYoutubeId.setHint("");
            editTextYoutubeId.setHint("Youtube id");
            editTextYoutubeId.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextYoutubeId.setHint("");
            textInputLayoutYoutubeId.setHint("Youtube id");
        }


        textInputLayoutParent.setCounterEnabled(true);
        textInputLayoutParent.setErrorEnabled(true);
        textInputLayoutParent.setCounterMaxLength(45);
        textInputLayoutParent.setTypeface(mTypefaceHeading);

        editTextParent.setTypeface(mTypefaceSubHeading);
        editTextParent.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutParent.setHint("");
            editTextParent.setHint("Parent");
            editTextParent.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextParent.setHint("");
            textInputLayoutParent.setHint("Parent");
        }


        checkBoxDelete.setText("Is deleted");
        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);
        checkBoxDelete.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(b){
                    isDeleted = 1;
                }else{
                    isDeleted = 0;
                }
            }
        });

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
        } else {
            cardViewDelete.setVisibility(View.VISIBLE);
        }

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

        
        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (editTextTitle.getText().length() > 150) {
                    setSnackbar("Help title cannot be more than 150 characters", "alert");
                } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Help title cannot be blank", "alert");
                } else if (editTextDescription.getText().length() > 500) {
                    setSnackbar("Help description cannot be more than 500 characters", "alert");
                } else if (editTextDescription.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Help description cannot be blank", "alert");
                } else if (editTextVideoLink.getText().length() > 500) {
                    setSnackbar("Help video link cannot be more than 500 characters", "alert");
                } else if (editTextVideoLink.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Help video link cannot be blank", "alert");
                } else if (editTextYoutubeId.getText().length() > 250) {
                    setSnackbar("Help youtube id cannot be more than 250 characters", "alert");
                } else if (editTextYoutubeId.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Help youtube id cannot be blank", "alert");
                } else if (editTextParent.getText().length() > 45) {
                    setSnackbar("Help parent cannot be more than 45 characters", "alert");
                } else if (editTextParent.getText().toString().equalsIgnoreCase("")) {
                    setSnackbar("Help parent cannot be blank", "alert");
                } else if (helpImageLink.equalsIgnoreCase("")) {
                    setSnackbar("Please attach guide image", "alert");
                } else {
                    boolean isOnline;
                    isOnline = General.isOnline();
                    if (isOnline) {
                        progressDialog = new ProgressDialog(CreateEditViewHelpActivity.this);
                        progressDialog.setMessage("Uploading ....");
                        if (type.equalsIgnoreCase("create")) {
                            progressDialog.setTitle("Creating new help guide");
                        } else {
                            progressDialog.setTitle("Updating help guide");
                        }
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        helpTitle = editTextTitle.getText().toString();
                        helpDescription = editTextDescription.getText().toString();
                        helpVideoLink = editTextVideoLink.getText().toString();
                        helpYoutubeId = editTextYoutubeId.getText().toString();
                        helpParent = editTextParent.getText().toString();
                        
                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                        
                        switch(spinnerHelpUserType.getSelectedItemPosition()){
                            case 0:{
                                helpUserType = "guest";
                            }break;

                            case 1:{
                                helpUserType = "student";
                            }break;

                            case 2:{
                                helpUserType = "teacher";
                            }break;

                            case 3:{
                                helpUserType = "guardian";
                            }break;

                            case 4:{
                                helpUserType = "ex_student";
                            }break;

                            case 5:{
                                helpUserType = "staff";
                            }break;

                            case 6:{
                                helpUserType = "principal";
                            }break;

                            case 7:{
                                helpUserType = "school_admin";
                            }break;

                            case 8:{
                                helpUserType = "trustee";
                            }break;

                            case 9:{
                                helpUserType = "main";
                            }break;
                        }

                        final Context context = view.getContext();
                        String url = URL_API + HELP_CREATE_UPDATE_HELP;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response HELP_CREATE_UPDATE_HELP " + response);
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
                                                setSnackbar("Help guide has been created", "info");
                                                Log.d(TAG, "Help guide has been created " + errorMessage);
                                                progressDialog.dismiss();
                                                setResult(RESULT_OK);
                                                finish();
                                            }else{
                                                setSnackbar("Unable to create help guide. Please try again", "alert");
                                                Log.d(TAG, "Response empty ");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to create help guide. Please try again", "alert");
                                        Log.d(TAG, "Response empty ");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to create help guide. Please try again", "alert");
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

                                    params.put("type", type);
                                    params.put("is_deleted", String.valueOf(isDeleted));
                                    params.put("help_id", String.valueOf(helpId));
                                    params.put("parent", helpParent);
                                    params.put("for_user_account_type", helpUserType);
                                    params.put("video_link", helpVideoLink);
                                    params.put("youtube_id", helpYoutubeId);
                                    params.put("image_link", helpImageLink);
                                    params.put("title", helpTitle);
                                    params.put("description", helpDescription);

                                    Log.d(TAG, "type " + type);
                                    Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                    Log.d(TAG, "help_id " + String.valueOf(helpId));
                                    Log.d(TAG, "parent " + helpParent);
                                    Log.d(TAG, "for_user_account_type " + helpUserType);
                                    Log.d(TAG, "video_link " + helpVideoLink);
                                    Log.d(TAG, "youtube_id " + helpYoutubeId);
                                    Log.d(TAG, "image_link " + helpImageLink);
                                    Log.d(TAG, "title " + helpTitle);
                                    Log.d(TAG, "description " + helpDescription);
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
                                    Log.d(TAG, "Response HELP_CREATE_UPDATE_HELP " + response);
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
                                                setSnackbar("Help guide has been created", "info");
                                                Log.d(TAG, "Help guide has been created " + errorMessage);
                                                progressDialog.dismiss();
                                                setResult(RESULT_OK);
                                                finish();
                                            }else{
                                                setSnackbar("Unable to create help guide. Please try again", "alert");
                                                Log.d(TAG, "Response empty ");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to create help guide. Please try again", "alert");
                                        Log.d(TAG, "Response empty ");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to create help guide. Please try again", "alert");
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

                                    params.put("type", type);
                                    params.put("is_deleted", String.valueOf(isDeleted));
                                    params.put("help_id", String.valueOf(helpId));
                                    params.put("parent", helpParent);
                                    params.put("for_user_account_type", helpUserType);
                                    params.put("video_link", helpVideoLink);
                                    params.put("youtube_id", helpYoutubeId);
                                    params.put("image_link", helpImageLink);
                                    params.put("title", helpTitle);
                                    params.put("description", helpDescription);

                                    Log.d(TAG, "type " + type);
                                    Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                    Log.d(TAG, "help_id " + String.valueOf(helpId));
                                    Log.d(TAG, "parent " + helpParent);
                                    Log.d(TAG, "for_user_account_type " + helpUserType);
                                    Log.d(TAG, "video_link " + helpVideoLink);
                                    Log.d(TAG, "youtube_id " + helpYoutubeId);
                                    Log.d(TAG, "image_link " + helpImageLink);
                                    Log.d(TAG, "title " + helpTitle);
                                    Log.d(TAG, "description " + helpDescription);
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
                    fabEdit.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if(type.equalsIgnoreCase("create")){
                        fabEdit.hide();
                    }else{
                        fabEdit.show();
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);

            fabEdit.hide();
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);

            fabEdit.show();
        }

        if (canEdit) {
            squareLayoutImage.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            textInputLayoutVideoLink.setEnabled(true);
            textInputLayoutYoutubeId.setEnabled(true);
            textInputLayoutParent.setEnabled(true);

            editTextTitle.setEnabled(true);
            editTextDescription.setEnabled(true);
            editTextVideoLink.setEnabled(true);
            editTextYoutubeId.setEnabled(true);
            editTextParent.setEnabled(true);

            spinnerHelpUserType.setEnabled(true);
            checkBoxDelete.setEnabled(true);
        }else{
            squareLayoutImage.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            textInputLayoutVideoLink.setEnabled(false);
            textInputLayoutYoutubeId.setEnabled(false);
            textInputLayoutParent.setEnabled(false);

            editTextTitle.setEnabled(false);
            editTextDescription.setEnabled(false);
            editTextVideoLink.setEnabled(false);
            editTextYoutubeId.setEnabled(false);
            editTextParent.setEnabled(false);

            spinnerHelpUserType.setEnabled(false);
            checkBoxDelete.setEnabled(false);
        }

        if(!helpTitle.equalsIgnoreCase("")){
            editTextTitle.setText(helpTitle);
        }

        if(!helpDescription.equalsIgnoreCase("")){
            editTextDescription.setText(helpDescription);
        }

        if(!helpVideoLink.equalsIgnoreCase("")){
            editTextVideoLink.setText(helpVideoLink);
        }

        if(!helpYoutubeId.equalsIgnoreCase("")){
            editTextYoutubeId.setText(helpYoutubeId);
        }

        if(!helpParent.equalsIgnoreCase("")){
            editTextParent.setText(helpParent);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if (helpImageLink != null) {
            if (helpImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(helpImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(imageViewImage);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(helpImageLink)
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

        if(!helpUserType.equalsIgnoreCase("")){
            switch(helpUserType){
                case "guest":{
                    spinnerHelpUserType.setSelection(0);
                }break;

                case "student":{
                    spinnerHelpUserType.setSelection(1);
                }break;

                case "teacher":{
                    spinnerHelpUserType.setSelection(2);
                }break;

                case "guardian":{
                    spinnerHelpUserType.setSelection(3);
                }break;

                case "ex_student":{
                    spinnerHelpUserType.setSelection(4);
                }break;

                case "staff":{
                    spinnerHelpUserType.setSelection(5);
                }break;

                case "principal":{
                    spinnerHelpUserType.setSelection(6);
                }break;

                case "school_admin":{
                    spinnerHelpUserType.setSelection(7);
                }break;

                case "trustee":{
                    spinnerHelpUserType.setSelection(8);
                }break;

                case "main":{
                    spinnerHelpUserType.setSelection(9);
                }break;
            }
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
                            ActivityCompat.requestPermissions(CreateEditViewHelpActivity.this,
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
                    handleSquareCropResult(data);
                }break;

                case REQUEST_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    helpImageLink = data.getStringExtra("file_path");

                    if (helpImageLink != null) {
                        if (helpImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(helpImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(helpImageLink)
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
        uCrop.start(CreateEditViewHelpActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String clientSupportTitleForFileTemp = helpTitle;
            String clientSupportTitleForFile = clientSupportTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            String fileName = "record_held_user_id_" + String.valueOf(USER_ID) + "_" + clientSupportTitleForFile + "_fileId_" + databaseReferenceHelpImages.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewHelpActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewHelpActivity");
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
