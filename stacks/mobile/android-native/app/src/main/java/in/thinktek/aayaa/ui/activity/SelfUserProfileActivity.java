package in.thinktek.aayaa.ui.activity;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_RECTANGLE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_RECTANGLE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USERS_UPDATE_USER_STATUS_AND_IMAGES;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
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
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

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
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class SelfUserProfileActivity extends AppCompatActivity {

    private ImageView imageViewUserPicRectangle,imageViewEditUserPicRectangle;
    private FrameLayout frameLayoutStatusBackground;
    private EditText editTextUserStatus;
    private CircleImageView circleImageViewUserPic;
    private AppBarLayout appBarLayout;
    private Toolbar toolbar;
    private SharedPreferences sharedPreferences;
    public static final String TAG = SelfUserProfileActivity.class.getSimpleName();
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_RECTANGLE_SELECT_PICTURE = 3;
    private static final int REQUEST_RECTANGLE_PICTURE_SELECTED = 4;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    protected static final int REQUEST_RECTANGLE_STORAGE_READ_ACCESS_PERMISSION = 102;
    private AyaRealtimeNode databaseReference,databaseReferenceSquareProfile,
            databaseReferenceRectangleProfile;
    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false,changesMade = false, canEdit = false;

    private CardView cardViewDetails;
    private EditText editTextUserFirstName;
    private EditText editTextUserMiddleName;
    private EditText editTextUserLastName;
    private FloatingActionButton fabEdit;
    private CoordinatorLayout coordinatorLayout;

    String userStatus,userFirstName,userMiddleName,userLastName, userProfilePic, userRectanglePic;
    int userProfilePicSet,userHomeRectangleImageSet;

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
            case "Guardian":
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

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        setContentView(R.layout.activity_self_user_profile);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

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
        }

        userFirstName = sharedPreferences.getString("user_first_name", "");
        userMiddleName = sharedPreferences.getString("user_middle_name", "");
        userLastName = sharedPreferences.getString("user_last_name", "");
        userStatus = sharedPreferences.getString("user_status", "");
        userProfilePicSet = sharedPreferences.getInt("user_profile_pic_set", 0);
        userHomeRectangleImageSet = sharedPreferences.getInt("user_home_rectangle_image_set", 0);
        userProfilePic = sharedPreferences.getString("user_home_square_image", "");
        userRectanglePic = sharedPreferences.getString("user_home_rectangle_image", "");

        coordinatorLayout = findViewById(R.id.root_layout);
        imageViewUserPicRectangle = findViewById(R.id.image_view_user_pic_rectangle);
        frameLayoutStatusBackground = findViewById(R.id.frame_layout_status_background);
        cardViewDetails = findViewById(R.id.card_view_details);
        editTextUserStatus = findViewById(R.id.edit_text_user_status);
        circleImageViewUserPic = findViewById(R.id.circle_image_view_user_pic);
        imageViewEditUserPicRectangle = findViewById(R.id.image_view_user_pic_rectangle);
        appBarLayout = findViewById(R.id.app_bar_layout);
        toolbar = findViewById(R.id.toolbar);

        fabEdit = findViewById(R.id.fab_edit);

        editTextUserFirstName = findViewById(R.id.edit_text_user_first_name);
        editTextUserMiddleName = findViewById(R.id.edit_text_user_middle_name);
        editTextUserLastName = findViewById(R.id.edit_text_user_last_name);

        editTextUserFirstName.setTypeface(mTypefaceHeading);
        editTextUserFirstName.setHint("First name");
        editTextUserFirstName.setTextColor(ContextCompat.getColor(this, R.color.ColorWhite));

        editTextUserMiddleName.setTypeface(mTypefaceHeading);
        editTextUserMiddleName.setHint("Middle name");
        editTextUserMiddleName.setTextColor(ContextCompat.getColor(this, R.color.ColorWhite));

        editTextUserLastName.setTypeface(mTypefaceHeading);
        editTextUserLastName.setHint("Last name");
        editTextUserLastName.setTextColor(ContextCompat.getColor(this, R.color.ColorWhite));

        databaseReference = FirebaseRealtimeAdapter.getReference().child("school_id_"
                +String.valueOf(SCHOOL_ID)).child("profile");
        databaseReferenceSquareProfile = databaseReference.child("square");
        databaseReferenceRectangleProfile = databaseReference.child("rectangle");


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        editTextUserStatus.setTypeface(mTypefaceSubHeading);
        editTextUserStatus.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        editTextUserStatus.setHint("Status");
        editTextUserStatus.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));

        editTextUserStatus.setTextColor(ContextCompat.getColor(this,ColorProvider.ColorPrimaryText()));
        editTextUserStatus.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (!hasFocus) {
                    updateUserDetails(view.getContext(),false);
                }
            }
        });

        frameLayoutStatusBackground.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryTransparentRectangleProfile(USER_SUB_ACCOUNT_TYPE)));

        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit) {
                    canEdit = false;
                    setSnackbar("Editing disabled", "info");
                    updateUserDetails(view.getContext(),false);
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews();
            }
        });


        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        circleImageViewUserPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });

        imageViewEditUserPicRectangle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = false;
                pickRectangleImageFromGallery();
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

                if (keypadHeight > screenHeight * 0.15) {
                    // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabEdit.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    fabEdit.setVisibility(VISIBLE);
                }
            }
        });

        setViews();
    }

    private void setViews() {
        fabEdit.setVisibility(VISIBLE);
        if (canEdit) {
            circleImageViewUserPic.setEnabled(true);
            editTextUserStatus.setEnabled(true);
            imageViewUserPicRectangle.setEnabled(true);
            editTextUserFirstName.setEnabled(true);
            editTextUserMiddleName.setEnabled(true);
            editTextUserLastName.setEnabled(true);

            cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                    ColorProvider.ColorCardBackground()));
        }else{
            circleImageViewUserPic.setEnabled(false);
            editTextUserStatus.setEnabled(false);
            imageViewUserPicRectangle.setEnabled(false);
            editTextUserFirstName.setEnabled(false);
            editTextUserMiddleName.setEnabled(false);
            editTextUserLastName.setEnabled(false);

            cardViewDetails.setCardBackgroundColor(Color.TRANSPARENT);
        }

        editTextUserStatus.setText(userStatus);
        editTextUserFirstName.setText(userFirstName);
        editTextUserMiddleName.setText(userMiddleName);
        editTextUserLastName.setText(userLastName);

        if (userProfilePicSet > 0) {
            if (userProfilePic.endsWith("gif")) {
                Glide.with(this)
                        .load(userProfilePic)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .fitCenter())
                        .into(circleImageViewUserPic);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(userProfilePic)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(circleImageViewUserPic);
            }
        } else {
            Glide.with(circleImageViewUserPic.getContext()).clear(
                    circleImageViewUserPic.getRootView());
            circleImageViewUserPic.setImageResource(R.mipmap.ic_launcher);
        }

        circleImageViewUserPic.setBorderColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        circleImageViewUserPic.setBorderWidth(AppConstants.CIRCLE_STROKE_MEDIUM);

        if (userHomeRectangleImageSet > 0) {
            if (userRectanglePic.endsWith("gif")) {
                Glide.with(this)
                        .load(userRectanglePic)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.img_login_background)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .fitCenter())
                        .into(imageViewUserPicRectangle);
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(userRectanglePic)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.img_login_background)
                                .fitCenter())
                        .into(imageViewUserPicRectangle);
            }
        } else {
            Glide.with(imageViewUserPicRectangle.getContext()).clear(
                    imageViewUserPicRectangle.getRootView());
            imageViewUserPicRectangle.setImageResource(R.drawable.img_login_background);
        }
    }

    private void updateUserDetails(Context context, final boolean finishActivity) {
        /// update status in preference too
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user_status"+String.valueOf(USER_PRIME_ID),userStatus);
        editor.apply();

        if (changesMade) {
            if (editTextUserFirstName.getText().length() > 25) {
                setSnackbar("First name has to be less than 25 characters", "alert");
            } else if (editTextUserFirstName.getText().toString().equalsIgnoreCase("")) {
                setSnackbar("First name cannot be blank ", "alert");
            }else if (editTextUserMiddleName.getText().length() > 25) {
                setSnackbar("Middle name has to be less than 25 characters", "alert");
            }else if (editTextUserMiddleName.getText().toString().equalsIgnoreCase("")) {
                setSnackbar("Middle name cannot be blank ", "alert");
            }else if (editTextUserStatus.getText().length() > 150) {
                setSnackbar("Status has to be less than 150 characters", "alert");
            }else if (editTextUserLastName.getText().length() > 25) {
                setSnackbar("Last name has to be less than 25 characters", "alert");
            }else if (editTextUserLastName.getText().toString().equalsIgnoreCase("")) {
                setSnackbar("Last name cannot be blank ", "alert");
            }else{
                userStatus = editTextUserStatus.getText().toString();
                userFirstName = editTextUserFirstName.getText().toString();
                userLastName = editTextUserLastName.getText().toString();
                userMiddleName = editTextUserMiddleName.getText().toString();

                String url = URL_API + USERS_UPDATE_USER_STATUS_AND_IMAGES;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;

                final ProgressDialog progressDialog = new ProgressDialog(context);
                progressDialog.setMessage("Updating profile ....");
                progressDialog.setTitle("Update profile");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response " + response);
                            progressDialog.dismiss();

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error, result;
                            String errorMessage;
                            if (response != null && !response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if (error) {
                                    setSnackbar(errorMessage, "alert");
                                } else {
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        USER_NAME = userFirstName + " " + userLastName;
                                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                        SharedPreferences.Editor editorTemp = sharedPreferences.edit();
                                        editorTemp.putString("google_profile_name", USER_NAME);
                                        editorTemp.putString("user_first_name", userFirstName);
                                        editorTemp.putString("user_middle_name", userMiddleName);
                                        editorTemp.putString("user_last_name", userLastName);
                                        editorTemp.putInt("user_profile_pic_set", userProfilePicSet);
                                        editorTemp.putString("user_home_square_image", userProfilePic);
                                        editorTemp.putInt("user_home_rectangle_image_set", userHomeRectangleImageSet);
                                        editorTemp.putString("user_home_rectangle_image", userRectanglePic);
                                        editorTemp.putString("user_status", userStatus);
                                        editorTemp.commit();

                                        setSnackbar("Profile updated !", "confirm");
                                    }else{
                                        setSnackbar("Failed to update profile. Please try again", "alert");
                                    }
                                }
                            } else {
                                setSnackbar("Failed to update profile. Please try again", "alert");
                                Log.d(TAG, "Response is empty error");
                            }

                            if(finishActivity){
                                finish();
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            progressDialog.dismiss();
                            setSnackbar("Failed to update profile. Please try again", "alert");
                            error.printStackTrace();
                            Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));

                            if(finishActivity){
                                finish();
                            }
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

                            params.put("first_name", userFirstName);
                            Log.d(TAG, "first_name " + userFirstName);
                            params.put("middle_name", userMiddleName);
                            Log.d(TAG, "middle_name " + userMiddleName);
                            params.put("last_name", userLastName);
                            Log.d(TAG, "last_name " + userLastName);
                            params.put("user_status", userStatus);
                            Log.d(TAG, "user_status " + userStatus);
                            params.put("user_profile_image", userProfilePic);
                            Log.d(TAG, "user_profile_image " + userProfilePic);
                            params.put("user_rectangle_image", userRectanglePic);
                            Log.d(TAG, "user_rectangle_image " + userRectanglePic);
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

                    MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response " + response);
                            progressDialog.dismiss();

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error, result;
                            String errorMessage;
                            if (response != null && !response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if (error) {
                                    setSnackbar(errorMessage, "alert");
                                } else {
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        USER_NAME = userFirstName + " " + userLastName;
                                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                        SharedPreferences.Editor editorTemp = sharedPreferences.edit();
                                        editorTemp.putString("google_profile_name", USER_NAME);
                                        editorTemp.putString("user_first_name", userFirstName);
                                        editorTemp.putString("user_middle_name", userMiddleName);
                                        editorTemp.putString("user_last_name", userLastName);
                                        editorTemp.putInt("user_profile_pic_set", userProfilePicSet);
                                        editorTemp.putString("user_home_square_image", userProfilePic);
                                        editorTemp.putInt("user_home_rectangle_image_set", userHomeRectangleImageSet);
                                        editorTemp.putString("user_home_rectangle_image", userRectanglePic);
                                        editorTemp.putString("user_status", userStatus);
                                        editorTemp.commit();

                                        setSnackbar("Profile updated !", "confirm");
                                    }else{
                                        setSnackbar("Failed to update profile. Please try again", "alert");
                                    }
                                }
                            } else {
                                setSnackbar("Failed to update profile. Please try again", "alert");
                                Log.d(TAG, "Response is empty error");
                            }

                            if(finishActivity){
                                finish();
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            progressDialog.dismiss();
                            setSnackbar("Failed to update profile. Please try again", "alert");
                            error.printStackTrace();
                            Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));

                            if(finishActivity){
                                finish();
                            }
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

                            params.put("first_name", userFirstName);
                            Log.d(TAG, "first_name " + userFirstName);
                            params.put("middle_name", userMiddleName);
                            Log.d(TAG, "middle_name " + userMiddleName);
                            params.put("last_name", userLastName);
                            Log.d(TAG, "last_name " + userLastName);
                            params.put("user_status", userStatus);
                            Log.d(TAG, "user_status " + userStatus);
                            params.put("user_profile_image", userProfilePic);
                            Log.d(TAG, "user_profile_image " + userProfilePic);
                            params.put("user_rectangle_image", userRectanglePic);
                            Log.d(TAG, "user_rectangle_image " + userRectanglePic);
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

                    MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                }
            }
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
                            ActivityCompat.requestPermissions(SelfUserProfileActivity.this,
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                updateUserDetails(this,true);
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");

        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");

            if (requestCode == REQUEST_SQUARE_SELECT_PICTURE) {
                final Uri selectedUri = data.getData();
                if (selectedUri != null) {
                    startSquareCropActivity(data.getData());
                } else {
                    //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                }
            } else if(requestCode == REQUEST_RECTANGLE_SELECT_PICTURE){
                final Uri selectedUri = data.getData();
                if (selectedUri != null) {
                    startRectangleCropActivity(data.getData());
                } else {
                    //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                }
            }else if (requestCode == UCrop.REQUEST_CROP) {
                if(imageSelectionTypeSquare){
                    handleSquareCropResult(data);
                }else{
                    handleRectangleCropResult(data);
                }
            } else if (requestCode == REQUEST_SQUARE_PICTURE_SELECTED) {
                Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                String filePath = data.getStringExtra("file_path");

                if (filePath != null) {
                    if (filePath.endsWith("gif")) {
                        Glide.with(this)
                                .load(filePath)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(circleImageViewUserPic);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(filePath)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewUserPic);
                    }
                } else {
                    Glide.with(circleImageViewUserPic.getContext()).clear(
                            circleImageViewUserPic.getRootView());
                    circleImageViewUserPic.setImageResource(R.mipmap.ic_launcher);
                }

                circleImageViewUserPic.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewUserPic.setBorderWidth(AppConstants.CIRCLE_STROKE_MEDIUM);

                userProfilePic = filePath;
                updateUserDetails(this,false);

            }else if (requestCode == REQUEST_RECTANGLE_PICTURE_SELECTED) {
                Log.d(TAG, "In Activity Result Okay REQUEST_RECTANGLE_PICTURE_SELECTED");
                String filePath = data.getStringExtra("file_path");

                if (filePath != null) {
                    if (filePath.endsWith("gif")) {
                        Glide.with(this)
                                .load(filePath)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.img_login_background)
                                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                                        .fitCenter())
                                .into(imageViewUserPicRectangle);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(filePath)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.img_login_background)
                                        .fitCenter())
                                .into(imageViewUserPicRectangle);
                    }
                } else {
                    Glide.with(imageViewUserPicRectangle.getContext()).clear(
                            imageViewUserPicRectangle.getRootView());
                    imageViewUserPicRectangle.setImageResource(R.drawable.img_login_background);
                }

                userRectanglePic = filePath;
                updateUserDetails(this,false);
            }
        }


        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }

    }

    /**
     * Callback received when a permissions request has been completed.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    pickSquareImageFromGallery();
                }
                break;
            case REQUEST_RECTANGLE_STORAGE_READ_ACCESS_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    pickRectangleImageFromGallery();
                }
                break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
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

    private void pickRectangleImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_RECTANGLE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_RECTANGLE_SELECT_PICTURE);
        }
    }

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(1,1);

        //uCrop = basisConfig(uCrop);
        //uCrop = advancedConfig(uCrop);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.ColorText));
        uCrop.withOptions(options);
        uCrop.start(SelfUserProfileActivity.this);
    }

    private void startRectangleCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_RECTANGLE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(9,16);

        //uCrop = basisConfig(uCrop);
        //uCrop = advancedConfig(uCrop);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_RECTANGLE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.ColorText));
        uCrop.withOptions(options);
        uCrop.start(SelfUserProfileActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String fileName = "user_profile_square_image_" + "_schoolId_" + String.valueOf(SCHOOL_ID) + "_userId_" + String.valueOf(USER_ID) + "_userSubAccountType_" + USER_SUB_ACCOUNT_TYPE + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(SelfUserProfileActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "SelfUserProfileActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
        }
    }

    private void handleRectangleCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String fileName = "user_profile_rectangle_image_" + "_schoolId_" + String.valueOf(SCHOOL_ID) + "_userId_"
                    + String.valueOf(USER_ID) + "_userSubAccountType_" + USER_SUB_ACCOUNT_TYPE + "_fileId_"
                    + databaseReferenceRectangleProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(SelfUserProfileActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "SelfUserProfileActivity");
            intent.putExtra("aspect_ratio_type", "Rectangle");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_RECTANGLE_PICTURE_SELECTED);
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
            //Toast.makeText(SampleActivity.this, cropError.getMessage(), Toast.LENGTH_LONG).show();
        } else {
            //Toast.makeText(SampleActivity.this, R.string.toast_unexpected_error, Toast.LENGTH_SHORT).show();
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
