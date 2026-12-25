package in.thinktek.aayaa.ui.activity.createEditView.social.club;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_CREATE_UPDATE_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_DELETE_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_GET_INDIVIDUAL_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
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

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.manageSocial.IndividualClubModel;
import in.thinktek.aayaa.model.individual.manageSocial.IndividualClubObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;

public class CreateEditViewClubActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewClubActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle,textViewCreatedByTitle,
            textViewAbbCreatedBy,textViewCreatedByName,textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain,linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy,relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String createdByName = "",createdByAbb = "",createdByUserSubAccountType = "",createdByDate = "",
            createdByDateTag = "",createdByUserImageLink = "", clubTitle = "",
            clubAbb = "",description = "",clubImageLink = "", clubTitleImage = "",
            clubNumberOfMembers = "",schoolTitle = "",schoolAbb = "",schoolImageLink = "",
            clubChatRoom = "",firebaseFirstMessageClubId = "";
    int createdByHasImage = 0,clubHasImage = 0,clubHasTitleImage = 0,schoolHasImage = 0,
            clubId = 0,guestSchoolId = 0;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile, databaseReferenceClubs,
            databaseReferenceClubRoom,databaseReferenceClubRoomChat,databaseReferenceClubRoomBody,
            databaseReferenceClubRoomIsTyping,databaseReferenceClubRoomTypingCount;
    private AlertDialog mAlertDialog;

    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    boolean selectImageTitle = false;

    CardView cardViewImage;
    LinearLayout linearLayoutImage;
    CheckBox checkBoxHasImage;
    RelativeLayout relativeLayoutImage;
    SquareLayout squareLayoutImage;
    CircleImageView circleImageView;

    CardView cardViewTitleImage;
    LinearLayout linearLayoutTitleImage;
    CheckBox checkBoxHasTitleImage;
    RelativeLayout relativeLayoutTitleImage;
    SquareLayout squareLayoutTitleImage;
    ImageView imageViewTitleImage;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;
    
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
                    startActivity(i);
                }
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_create_edit_view_club);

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

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewImage = findViewById(R.id.card_view_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);

        cardViewTitleImage = findViewById(R.id.card_view_title_image);
        checkBoxHasTitleImage = findViewById(R.id.check_box_has_title_image);
        linearLayoutTitleImage = findViewById(R.id.linear_layout_title_image);
        relativeLayoutTitleImage = findViewById(R.id.relative_layout_title_image);
        squareLayoutTitleImage = findViewById(R.id.square_layout_title_image);
        imageViewTitleImage = findViewById(R.id.image_view_title_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreateBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);

        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);

        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);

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
        if (clubHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setText("Club has image");
        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                    clubHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                    clubHasImage = 0;
                }
            }
        });

        circleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImageTitle = false;
                pickSquareImageFromGallery();
            }
        });


        cardViewTitleImage.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        if (clubHasTitleImage == 0) {
            AnimationHelper.collapse(squareLayoutTitleImage);
            checkBoxHasTitleImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutTitleImage);
            checkBoxHasTitleImage.setChecked(true);
        }

        checkBoxHasTitleImage.setText("Club has title image");
        checkBoxHasTitleImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasTitleImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasTitleImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutTitleImage);
                    clubHasTitleImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutTitleImage);
                    clubHasTitleImage = 0;
                }
            }
        });

        imageViewTitleImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImageTitle = true;
                pickSquareImageFromGallery();
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(100);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Club title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Club title");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Club abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Club abbreviation");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Club description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Club description");
        }

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if(type.equalsIgnoreCase("create")){
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        }else{
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (changesMade) {
                    if(checkBoxDelete.isChecked()){
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        builder.setTitle("Delete club");
                        builder.setMessage("This club will be deleted and a notification will be sent to all club members informing them about this."+
                                "\n\nDo you want to delete this club ?");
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
                                        fabSend.setEnabled(false);
                                        final ProgressDialog progressDialog;
                                        progressDialog = new ProgressDialog(CreateEditViewClubActivity.this);
                                        progressDialog.setMessage("Deleting club ....");
                                        progressDialog.setTitle("Delete this club");
                                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                        progressDialog.show();
                                        String url = URL_API + CLUB_DELETE_CLUB;
                                        if(IS_COMPRESSED > 0){
                                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response CLUB_DELETE_CLUB " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    fabSend.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();

                                                        if (error) {
                                                            setSnackbar(errorMessage, "alert");
                                                            progressDialog.dismiss();
                                                        } else {
                                                            setSnackbar("Club deleted !", "confirm");
                                                            progressDialog.dismiss();
                                                        }
                                                    } else {
                                                        setSnackbar("Unable to delete club. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    fabSend.setEnabled(true);
                                                    setSnackbar("Unable to delete club. Please try again", "alert");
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

                                                    params.put("club_id", String.valueOf(clubId));
                                                    Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                                                    Log.d(TAG, "Response CLUB_DELETE_CLUB " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    fabSend.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();

                                                        if (error) {
                                                            setSnackbar(errorMessage, "alert");
                                                            progressDialog.dismiss();
                                                        } else {
                                                            setSnackbar("Club deleted !", "confirm");
                                                            progressDialog.dismiss();
                                                        }
                                                    } else {
                                                        setSnackbar("Unable to delete club. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    fabSend.setEnabled(true);
                                                    setSnackbar("Unable to delete club. Please try again", "alert");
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

                                                    params.put("club_id", String.valueOf(clubId));
                                                    Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                        if(editTextTitle.getText().length() > 100){
                            setSnackbar("Club title has to be less than 100 characters", "alert");
                        }else if (editTextTitle.getText().toString().equalsIgnoreCase("")){
                            setSnackbar("Club title cannot be blank ", "alert");
                        }else if(editTextAbb.getText().length() > 3){
                            setSnackbar("Club abbreviation cannot be more than 3 characters", "alert");
                        }else if (editTextAbb.getText().toString().equalsIgnoreCase("")){
                            setSnackbar("Club abbreviation cannot be blank ", "alert");
                        }else if(editTextDescription.getText().length() > 500){
                            setSnackbar("Club description cannot be more than 500 characters", "alert");
                        }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                            setSnackbar("Club description cannot be blank", "alert");
                        }else if(clubHasImage > 0 && clubImageLink.equalsIgnoreCase("")){
                            setSnackbar("Please select an image for the club", "alert");
                        }else if(clubHasTitleImage > 0 && clubTitleImage.equalsIgnoreCase("")){
                            setSnackbar("Please select an title image for the club", "alert");
                        }else{
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditViewClubActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                if(type.equalsIgnoreCase("create")){
                                    progressDialog.setTitle("Creating new club");
                                }else{
                                    progressDialog.setTitle("Updating club");
                                }
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                clubTitle = editTextTitle.getText().toString();
                                clubAbb = editTextAbb.getText().toString();
                                description = editTextDescription.getText().toString();

                                if(checkBoxHasImage.isChecked()){
                                    clubHasImage = 1;
                                }else{
                                    clubHasImage = 0;
                                    clubImageLink = "";
                                }

                                if(checkBoxHasTitleImage.isChecked()){
                                    clubHasTitleImage = 1;
                                }else{
                                    clubHasTitleImage = 0;
                                    clubTitleImage = "";
                                }

                                if (type.equalsIgnoreCase("create")) {
                                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                    guestSchoolId = sharedPreferences.getInt("user_guest_school_id",0);
                                    databaseReferenceClubs = databaseReferenceMain.child("guest_school_id_"+String.valueOf(guestSchoolId))
                                            .child("chats").child("club");

                                    /*Student chat*/
                                    clubChatRoom = databaseReferenceClubs.push().getKey();
                                    databaseReferenceClubRoom = databaseReferenceClubs.child(clubChatRoom);
                                    databaseReferenceClubRoomChat = databaseReferenceClubRoom.child("chat");
                                    databaseReferenceClubRoomBody = databaseReferenceClubRoom.child("body");
                                    databaseReferenceClubRoomIsTyping = databaseReferenceClubRoomBody.child("is_typing");
                                    databaseReferenceClubRoomTypingCount = databaseReferenceClubRoomIsTyping.child("typing_count");

                                    firebaseFirstMessageClubId = databaseReferenceClubRoomChat.push().getKey();
                                    String firstClubMessage = "Hi ! This is the club message board. " +
                                            "Please follow all the social media guidelines laid out by your institute. " +
                                            "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                            " Thank you !";
                                    Map<String, Object> messageMapStudent = new HashMap<String, Object>();
                                    messageMapStudent.put("chatId", firebaseFirstMessageClubId);
                                    messageMapStudent.put("chatMessage", firstClubMessage);
                                    messageMapStudent.put("chatMessageType", "text");
                                    messageMapStudent.put("chatUserId", USER_ID);
                                    messageMapStudent.put("chatUserName", USER_NAME);
                                    messageMapStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                    messageMapStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                    messageMapStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                    databaseReferenceClubRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
                                        @Override
                                        public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                            if (databaseError != null) {
                                                Log.e(TAG, "Failed to write message", databaseError.toException());
                                            }
                                        }
                                    });
                                }

                                fabSend.setEnabled(false);
                                final Context context = view.getContext();
                                String url = URL_API + CLUB_CREATE_UPDATE_CLUB;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response CLUB_CREATE_UPDATE_CLUB " + response);

                                            fabSend.setEnabled(true);
                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if(error){
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }else{
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        setSnackbar("Club has been created","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create club. Please try again","alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to create club. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to create club. Please try again", "alert");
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
                                            params.put("has_image", String.valueOf(clubHasImage));
                                            params.put("image_link", clubImageLink);
                                            params.put("title", clubTitle);
                                            params.put("has_title_image", String.valueOf(clubHasTitleImage));
                                            params.put("title_image_link", clubTitleImage);
                                            params.put("description", description);
                                            params.put("club_abb", clubAbb);
                                            params.put("room", clubChatRoom);

                                            params.put("club_id", String.valueOf(clubId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "has_image " + String.valueOf(clubHasImage));
                                            Log.d(TAG, "image_link " + clubImageLink);
                                            Log.d(TAG, "title " + clubTitle);
                                            Log.d(TAG, "has_title_image " + String.valueOf(clubHasTitleImage));
                                            Log.d(TAG, "title_image_link " + clubTitleImage);
                                            Log.d(TAG, "description " + description);
                                            Log.d(TAG, "club_abb " + clubAbb);
                                            Log.d(TAG, "room " + clubChatRoom);

                                            Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                                            Log.d(TAG, "Response CLUB_CREATE_UPDATE_CLUB " + response);

                                            fabSend.setEnabled(true);
                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if(error){
                                                    setSnackbar(errorMessage,"alert");
                                                    progressDialog.dismiss();
                                                }else{
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        setSnackbar("Club has been created","info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create club. Please try again","alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }else{
                                                setSnackbar("Unable to create club. Please try again","alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            fabSend.setEnabled(true);
                                            setSnackbar("Unable to create club. Please try again", "alert");
                                            progressDialog.dismiss();
                                            error.printStackTrace();
                                        }
                                    }) {

                                        @Override
                                        protected Map<String, String> getParams() throws AuthFailureError {
                                            Map<String, String> params = new HashMap<>();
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
                                            params.put("has_image", String.valueOf(clubHasImage));
                                            params.put("image_link", clubImageLink);
                                            params.put("title", clubTitle);
                                            params.put("has_title_image", String.valueOf(clubHasTitleImage));
                                            params.put("title_image_link", clubTitleImage);
                                            params.put("description", description);
                                            params.put("club_abb", clubAbb);
                                            params.put("room", clubChatRoom);

                                            params.put("is_deleted", String.valueOf(isDeleted));
                                            params.put("club_id", String.valueOf(clubId));

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "has_image " + String.valueOf(clubHasImage));
                                            Log.d(TAG, "image_link " + clubImageLink);
                                            Log.d(TAG, "title " + clubTitle);
                                            Log.d(TAG, "has_title_image " + String.valueOf(clubHasTitleImage));
                                            Log.d(TAG, "title_image_link " + clubTitleImage);
                                            Log.d(TAG, "description " + description);
                                            Log.d(TAG, "club_abb " + clubAbb);
                                            Log.d(TAG, "room " + clubChatRoom);

                                            Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                            Log.d(TAG, "club_id " + String.valueOf(clubId));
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
                            }else{
                                noInternetError();
                            }
                        }
                    }
                }else{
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

        if(type.equalsIgnoreCase("create")){
            canEdit = true;
            activityTitle = "Create a club";
        }else{
            /*Get individual division*/
            clubId = getIntent().getIntExtra("club_id",0);
            clubTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - "+ clubTitle;
            if(clubId > 0){
                progressDialog = new ProgressDialog(CreateEditViewClubActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching club details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + CLUB_GET_INDIVIDUAL_CLUB;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response CLUB_GET_INDIVIDUAL_CLUB " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get club details. Please try again","info");
                            progressDialog.dismiss();
                            error.printStackTrace();
                        }
                    }) {

                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> params = new HashMap<>();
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
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response CLUB_GET_INDIVIDUAL_CLUB " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get club details. Please try again","info");
                            progressDialog.dismiss();
                            error.printStackTrace();
                        }
                    }) {

                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> params = new HashMap<>();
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
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(stringRequest);
                }
            }else{
                finish();
            }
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
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualClubModel individualClubModel;

        if (!response.isEmpty()) {
            IndividualClubObjectModel individualClubObjectModel = mGson.fromJson(response, IndividualClubObjectModel.class);
            error = individualClubObjectModel.isError();
            if(error){
                setSnackbar("Unable to get club details. Please try again","info");
                progressDialog.dismiss();
                finish();
            }else{
                individualClubModel = individualClubObjectModel.getIndividualClubModel();
                if(individualClubModel != null){
                    /*Set model variables and call setView*/
                    clubTitle = individualClubModel.getClubTitle();
                    clubAbb = individualClubModel.getClubAbb();
                    description = individualClubModel.getDescription();
                    clubHasImage = individualClubModel.getClubHasImage();
                    clubImageLink = individualClubModel.getClubImageLink();
                    clubHasTitleImage = individualClubModel.getClubHasTitleImage();
                    clubTitleImage = individualClubModel.getClubTitleImage();
                    clubNumberOfMembers = individualClubModel.getClubNumberOfMembers();

                    schoolTitle = individualClubModel.getSchoolTitle();
                    schoolAbb = individualClubModel.getSchoolAbb();
                    schoolHasImage = individualClubModel.getSchoolHasImage();
                    schoolImageLink = individualClubModel.getSchoolImageLink();

                    isDeleted = individualClubModel.getIsDeleted();
                    createdByName = individualClubModel.getCreatedByAdminName();
                    createdByHasImage = individualClubModel.getCreatedByAdminHasImage();
                    createdByUserImageLink = individualClubModel.getCreatedByAdminImageLink();
                    createdByAbb = individualClubModel.getCreatedByAdminAbb();
                    createdByUserSubAccountType = individualClubModel.getCreatedByUserSubAccountType();
                    createdByDate = individualClubModel.getDateCreated();
                    createdByDateTag = individualClubModel.getDateModified();

                    setViews(context);
                    progressDialog.dismiss();
                }else{
                    setSnackbar("Unable to get club details. Please try again","info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        }else{
            setSnackbar("Unable to get club details. Please try again","info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewTitleImage.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewTitleImage.setVisibility(VISIBLE);
            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxHasTitleImage.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutDescription.setEnabled(true);
            
            editTextTitle.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextDescription.setEnabled(true);

            circleImageView.setClickable(true);
            imageViewTitleImage.setClickable(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxHasTitleImage.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutDescription.setEnabled(false);
            
            editTextTitle.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextDescription.setEnabled(false);
            
            circleImageView.setClickable(false);
            imageViewTitleImage.setClickable(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!clubTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(clubTitle);
        }

        if (!clubAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(clubAbb);
        }

        if (!description.equalsIgnoreCase("")) {
            editTextDescription.setText(description);
        }
        
        if(clubHasImage > 0){
            checkBoxHasImage.setChecked(true);
        }else{
            checkBoxHasImage.setChecked(false);
        }

        if(clubHasTitleImage > 0){
            checkBoxHasTitleImage.setChecked(true);
        }else{
            checkBoxHasTitleImage.setChecked(false);
        }
        
        /*Image Code*/
        if (clubHasImage > 0) {
            if (clubImageLink != null) {
                if (clubImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(clubImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(clubImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageView.getContext()).clear(
                        circleImageView.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (clubHasTitleImage > 0) {
            if (clubTitleImage != null) {
                if (clubTitleImage.endsWith("gif")) {
                    Glide.with(this)
                            .load(clubTitleImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewTitleImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(clubTitleImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewTitleImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewTitleImage.getContext()).clear(
                        imageViewTitleImage.getRootView());
                // remove the placeholder (optional); read comments below
                imageViewTitleImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        } else {
            imageViewTitleImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if(createdByHasImage > 0){
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.VISIBLE);
            circleImageViewPicCreatedBy.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.GONE);
            textViewAbbCreatedBy.setVisibility(View.GONE);

            if (createdByUserImageLink != null) {
                if (createdByUserImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(createdByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(createdByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicCreatedBy.getContext()).clear(
                        circleImageViewPicCreatedBy.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicCreatedBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(createdByUserSubAccountType)));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));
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
                            ActivityCompat.requestPermissions(CreateEditViewClubActivity.this,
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay, Request code is - "+String.valueOf(requestCode));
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

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_SQUARE_PICTURE_SELECTED");
                    if(selectImageTitle){
                        clubTitleImage = data.getStringExtra("file_path");
                        if (clubTitleImage != null) {
                            if (clubTitleImage.endsWith("gif")) {
                                Glide.with(this)
                                        .load(clubTitleImage)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewTitleImage);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(clubTitleImage)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(imageViewTitleImage);
                            }
                        } else {
                            Glide.with(imageViewTitleImage.getContext()).clear(
                                    imageViewTitleImage.getRootView());
                            imageViewTitleImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                        }
                    }else{
                        clubImageLink = data.getStringExtra("file_path");
                        if (clubImageLink != null) {
                            if (clubImageLink.endsWith("gif")) {
                                Glide.with(this)
                                        .load(clubImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageView);
                            } else {
                                Glide.with(this)
                                        .asBitmap()
                                        .load(clubImageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(circleImageView);
                            }
                            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
                        } else {
                            Glide.with(circleImageView.getContext()).clear(
                                    circleImageView.getRootView());
                            circleImageView.setImageResource(R.drawable.ic_account_circle_white_24dp);
                        }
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
        uCrop.start(CreateEditViewClubActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            if(selectImageTitle){
                String divisionTitleForFileTemp = clubTitle;
                String divisionTitleForFile = divisionTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
                databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("club").child("title");
                String fileName = "record_division_image_userId_" + String.valueOf(USER_ID) + "_" + divisionTitleForFile + "_fileId_"
                        + databaseReferenceSquareProfile.push().getKey() + ".jpg";
                Intent intent = new Intent(CreateEditViewClubActivity.this, ImageCropResultActivity.class);
                intent.setData(resultUri);
                intent.putExtra("calling_class", "CreateEditViewClubActivityTitle");
                intent.putExtra("aspect_ratio_type", "Square");
                intent.putExtra("file_name", fileName);
                startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
            }else{
                String divisionTitleForFileTemp = clubTitle;
                String divisionTitleForFile = divisionTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
                databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("club");
                String fileName = "record_club_image_userId_" + String.valueOf(USER_ID) + "_" + divisionTitleForFile + "_fileId_"
                        + databaseReferenceSquareProfile.push().getKey() + ".jpg";
                Intent intent = new Intent(CreateEditViewClubActivity.this, ImageCropResultActivity.class);
                intent.setData(resultUri);
                intent.putExtra("calling_class", "CreateEditViewClubActivity");
                intent.putExtra("aspect_ratio_type", "Square");
                intent.putExtra("file_name", fileName);
                startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
            }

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
