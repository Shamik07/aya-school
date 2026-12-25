package in.thinktek.aayaa.ui.activity.createEditView.social;

import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_CREATE_DISCUSS;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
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
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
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
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;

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
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerDiscussNumberOfPollsAdapter;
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

public class CreateEditViewDiscussActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewDiscussActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;
    private ScrollView scrollView;
    private boolean changesMade = false, canEdit = false,imageSelectionTypeSquare = true;
    private String type = "create", discussType = "",activityTitle;
    private ProgressDialog progressDialog;
    String message = "", pollEndDate = "", pollEndTime = "", discussImageLink = "",
            pollExpiryDateTime = "", answerRoom = "",teacherAnswerRoom = "";
    int discussId = 0, selectId = 0,hasImage = 0, hasMessage = 0, hasPoll = 0,numberOfPollOptions = 2;
    int startYear,startMonth,startDay, hour, minute,guestSchoolId;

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
    CheckBox checkBoxHasMessage;
    TextInputLayout textInputLayoutMessage;
    EditText editTextMessage;

    CardView cardViewPoll;
    TextView textViewPoll;
    CheckBox checkBoxHasPoll;
    LinearLayout linearLayoutMainPoll;
    TextInputLayout textInputLayoutPollExpiryDate;
    EditText editTextPollEndDate;
    TextInputLayout textInputLayoutPollEndTime;
    EditText editTextPollEndTime;
    TextView textViewNumberOfOptions;
    Spinner spinnerNumberOfOptions;
    CustomSpinnerDiscussNumberOfPollsAdapter customSpinnerDiscussNumberOfPollsAdapter;

    TextInputLayout textInputLayoutPollOption1;
    EditText editTextPollOption1;
    TextInputLayout textInputLayoutPollOption2;
    EditText editTextPollOption2;
    TextInputLayout textInputLayoutPollOption3;
    EditText editTextPollOption3;
    TextInputLayout textInputLayoutPollOption4;
    EditText editTextPollOption4;
    TextInputLayout textInputLayoutPollOption5;
    EditText editTextPollOption5;


    private AlertDialog mAlertDialog;
    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile, databaseReferenceDiscussAnswerChats,
            databaseReferenceDiscussAnswerRoom, databaseReferenceDiscussAnswerRoomChat,
            databaseReferenceDiscussAnswerRoomBody, databaseReferenceDiscussAnswerRoomIsTyping,
            databaseReferenceDiscussAnswerRoomTypingCount;

    private AyaRealtimeNode databaseReferenceDiscussTeacherAnswerChats,
    databaseReferenceDiscussTeacherAnswerRoom,databaseReferenceDiscussTeacherAnswerRoomChat,
    databaseReferenceDiscussTeacherAnswerRoomBody, databaseReferenceDiscussTeacherAnswerRoomIsTyping,
    databaseReferenceDiscussTeacherAnswerRoomTypingCount;
    
    private int levelNumberOfPollOptions[] = {0, 1, 2, 3};
    private String pollTitleOption1 = "",
            pollTitleOption2 = "",
            pollTitleOption3 = "",
            pollTitleOption4 = "",
            pollTitleOption5 = "";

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
                assert i != null;
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                assert i != null;
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");
        
        setContentView(R.layout.activity_create_edit_view_discuss);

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
        checkBoxHasMessage = findViewById(R.id.check_box_has_message);
        textInputLayoutMessage = findViewById(R.id.text_input_layout_message);
        editTextMessage = findViewById(R.id.edit_text_message);

        cardViewPoll = findViewById(R.id.card_view_poll);
        textViewPoll = findViewById(R.id.text_view_poll);
        checkBoxHasPoll = findViewById(R.id.check_box_has_poll);
        linearLayoutMainPoll = findViewById(R.id.linear_layout_main_poll);
        textInputLayoutPollExpiryDate = findViewById(R.id.text_input_layout_end_date);
        editTextPollEndDate = findViewById(R.id.edit_text_end_date);
        textInputLayoutPollEndTime = findViewById(R.id.text_input_layout_end_time);
        editTextPollEndTime = findViewById(R.id.edit_text_end_time);

        textViewNumberOfOptions = findViewById(R.id.text_view_number_of_options);
        spinnerNumberOfOptions = findViewById(R.id.spinner_number_of_options);
        customSpinnerDiscussNumberOfPollsAdapter = new CustomSpinnerDiscussNumberOfPollsAdapter(this,levelNumberOfPollOptions);

        textInputLayoutPollOption1 = findViewById(R.id.text_input_layout_poll_option_1);
        editTextPollOption1 = findViewById(R.id.edit_text_poll_option_1);

        textInputLayoutPollOption2 = findViewById(R.id.text_input_layout_poll_option_2);
        editTextPollOption2 = findViewById(R.id.edit_text_poll_option_2);

        textInputLayoutPollOption3 = findViewById(R.id.text_input_layout_poll_option_3);
        editTextPollOption3 = findViewById(R.id.edit_text_poll_option_3);

        textInputLayoutPollOption4 = findViewById(R.id.text_input_layout_poll_option_4);
        editTextPollOption4 = findViewById(R.id.edit_text_poll_option_4);

        textInputLayoutPollOption5 = findViewById(R.id.text_input_layout_poll_option_5);
        editTextPollOption5 = findViewById(R.id.edit_text_poll_option_5);

        fabSend = findViewById(R.id.fab_send);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        discussType  = getIntent().getStringExtra("discuss_type");
        selectId = getIntent().getIntExtra("select_id",0);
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

        checkBoxHasMessage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasMessage.setTypeface(mTypefaceSubHeading);
        checkBoxHasMessage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasMessage = 1;
                    AnimationHelper.expand(textInputLayoutMessage);
                } else {
                    hasMessage = 0;
                    AnimationHelper.collapse(textInputLayoutMessage);
                }
            }
        });

        textInputLayoutMessage.setCounterEnabled(true);
        textInputLayoutMessage.setErrorEnabled(true);
        textInputLayoutMessage.setCounterMaxLength(500);
        textInputLayoutMessage.setTypeface(mTypefaceHeading);

        editTextMessage.setTypeface(mTypefaceSubHeading);
        editTextMessage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMessage.setHint("");
            editTextMessage.setHint("Text");
            editTextMessage.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMessage.setHint("");
            textInputLayoutMessage.setHint("Text");
        }



        cardViewPoll.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewPoll.setText("Poll -");
        textViewPoll.setTypeface(mTypefaceHeading);
        textViewPoll.setTextColor(ContextCompat.getColor(textViewPoll.getContext(),
                ColorProvider.ColorSecondaryText()));

        checkBoxHasPoll.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasPoll.setTypeface(mTypefaceSubHeading);
        checkBoxHasPoll.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasPoll = 1;
                    AnimationHelper.expand(linearLayoutMainPoll);
                } else {
                    hasPoll = 0;
                    AnimationHelper.collapse(linearLayoutMainPoll);
                }
            }
        });

        textInputLayoutPollExpiryDate.setCounterMaxLength(20);
        textInputLayoutPollExpiryDate.setCounterEnabled(true);
        textInputLayoutPollExpiryDate.setErrorEnabled(true);
        textInputLayoutPollExpiryDate.setTypeface(mTypefaceHeading);

        editTextPollEndDate.setTypeface(mTypefaceSubHeading);
        editTextPollEndDate.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollExpiryDate.setHint("");
            editTextPollEndDate.setHint("Expiry date");
            editTextPollEndDate.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollEndDate.setHint("");
            textInputLayoutPollExpiryDate.setHint("Expiry date");
        }

        editTextPollEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Date
                final Calendar c = Calendar.getInstance();
                startYear = c.get(Calendar.YEAR);
                startMonth = c.get(Calendar.MONTH);
                startDay = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextPollEndDate.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                                pollEndDate = editTextPollEndDate.getText().toString();
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis()+24*60*60*1000);
                datePickerDialog.show();
            }
        });

        textInputLayoutPollEndTime.setCounterEnabled(true);
        textInputLayoutPollEndTime.setErrorEnabled(true);
        textInputLayoutPollEndTime.setCounterMaxLength(20);
        textInputLayoutPollEndTime.setTypeface(mTypefaceHeading);

        editTextPollEndTime.setTypeface(mTypefaceSubHeading);
        editTextPollEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollEndTime.setHint("");
            editTextPollEndTime.setHint("End time");
            editTextPollEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollEndTime.setHint("");
            textInputLayoutPollEndTime.setHint("End time");
        }

        editTextPollEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                hour = c.get(Calendar.HOUR_OF_DAY);
                minute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextPollEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextPollEndTime.setText(hourOfDay + ":" + minute + "");
                                }
                                pollEndTime = editTextPollEndTime.getText().toString();
                            }
                        }, hour, minute, true);
                timePickerDialog.show();
            }
        });

        textViewNumberOfOptions.setText("Number of options -");
        textViewNumberOfOptions.setTypeface(mTypefaceHeading);
        textViewNumberOfOptions.setTextColor(ContextCompat.getColor(textViewNumberOfOptions.getContext(),
                ColorProvider.ColorSecondaryText()));

        spinnerNumberOfOptions.setAdapter(customSpinnerDiscussNumberOfPollsAdapter);
        spinnerNumberOfOptions.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch(position) {
                    case 0:{
                        numberOfPollOptions = 2;
                        AnimationHelper.expand(textInputLayoutPollOption1);
                        AnimationHelper.expand(textInputLayoutPollOption2);

                        AnimationHelper.collapse(textInputLayoutPollOption3);
                        AnimationHelper.collapse(textInputLayoutPollOption4);
                        AnimationHelper.collapse(textInputLayoutPollOption5);
                    }break;

                    case 1:{
                        numberOfPollOptions = 3;
                        AnimationHelper.expand(textInputLayoutPollOption1);
                        AnimationHelper.expand(textInputLayoutPollOption2);
                        AnimationHelper.expand(textInputLayoutPollOption3);

                        AnimationHelper.collapse(textInputLayoutPollOption4);
                        AnimationHelper.collapse(textInputLayoutPollOption5);
                    }break;

                    case 2:{
                        numberOfPollOptions = 4;
                        AnimationHelper.expand(textInputLayoutPollOption1);
                        AnimationHelper.expand(textInputLayoutPollOption2);
                        AnimationHelper.expand(textInputLayoutPollOption3);
                        AnimationHelper.expand(textInputLayoutPollOption4);

                        AnimationHelper.collapse(textInputLayoutPollOption5);
                    }break;

                    case 3:{
                        numberOfPollOptions = 5;
                        AnimationHelper.expand(textInputLayoutPollOption1);
                        AnimationHelper.expand(textInputLayoutPollOption2);
                        AnimationHelper.expand(textInputLayoutPollOption3);
                        AnimationHelper.expand(textInputLayoutPollOption4);
                        AnimationHelper.expand(textInputLayoutPollOption5);
                    }break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        textInputLayoutPollOption1.setCounterEnabled(true);
        textInputLayoutPollOption1.setErrorEnabled(true);
        textInputLayoutPollOption1.setCounterMaxLength(150);
        textInputLayoutPollOption1.setTypeface(mTypefaceHeading);

        editTextPollOption1.setTypeface(mTypefaceSubHeading);
        editTextPollOption1.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollOption1.setHint("");
            editTextPollOption1.setHint("Option 1");
            editTextPollOption1.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollOption1.setHint("");
            textInputLayoutPollOption1.setHint("Option 1");
        }

        textInputLayoutPollOption2.setCounterEnabled(true);
        textInputLayoutPollOption2.setErrorEnabled(true);
        textInputLayoutPollOption2.setCounterMaxLength(150);
        textInputLayoutPollOption2.setTypeface(mTypefaceHeading);

        editTextPollOption2.setTypeface(mTypefaceSubHeading);
        editTextPollOption2.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollOption2.setHint("");
            editTextPollOption2.setHint("Option 2");
            editTextPollOption2.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollOption2.setHint("");
            textInputLayoutPollOption2.setHint("Option 2");
        }
        
        textInputLayoutPollOption3.setCounterEnabled(true);
        textInputLayoutPollOption3.setErrorEnabled(true);
        textInputLayoutPollOption3.setCounterMaxLength(150);
        textInputLayoutPollOption3.setTypeface(mTypefaceHeading);

        editTextPollOption3.setTypeface(mTypefaceSubHeading);
        editTextPollOption3.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollOption3.setHint("");
            editTextPollOption3.setHint("Option 3");
            editTextPollOption3.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollOption3.setHint("");
            textInputLayoutPollOption3.setHint("Option 3");
        }

        textInputLayoutPollOption4.setCounterEnabled(true);
        textInputLayoutPollOption4.setErrorEnabled(true);
        textInputLayoutPollOption4.setCounterMaxLength(150);
        textInputLayoutPollOption4.setTypeface(mTypefaceHeading);

        editTextPollOption4.setTypeface(mTypefaceSubHeading);
        editTextPollOption4.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollOption4.setHint("");
            editTextPollOption4.setHint("Option 4");
            editTextPollOption4.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollOption4.setHint("");
            textInputLayoutPollOption4.setHint("Option 4");
        }

        textInputLayoutPollOption5.setCounterEnabled(true);
        textInputLayoutPollOption5.setErrorEnabled(true);
        textInputLayoutPollOption5.setCounterMaxLength(150);
        textInputLayoutPollOption5.setTypeface(mTypefaceHeading);

        editTextPollOption5.setTypeface(mTypefaceSubHeading);
        editTextPollOption5.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPollOption5.setHint("");
            editTextPollOption5.setHint("Option 5");
            editTextPollOption5.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPollOption5.setHint("");
            textInputLayoutPollOption5.setHint("Option 5");
        }

        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (General.isOnline()) {
                    if(checkBoxHasMessage.isChecked() && editTextMessage.getText().length() > 500){
                        setSnackbar("Text cannot be more than 500 characters", "alert");
                    }else if (checkBoxHasMessage.isChecked() && editTextMessage.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Text cannot be blank", "alert");
                    }else if (checkBoxHasImage.isChecked() && discussImageLink.equalsIgnoreCase("")){
                        setSnackbar("Please select an image for the plan", "alert");

                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 1 &&
                            editTextPollOption1.getText().length() > 150) {
                        setSnackbar("Poll option 1 cannot be more than 150 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 1 &&
                            editTextPollOption1.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll option 1 cannot be blank", "alert");

                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 1 &&
                            editTextPollOption2.getText().length() > 150) {
                        setSnackbar("Poll option 1 cannot be more than 150 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 1 &&
                            editTextPollOption2.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll option 1 cannot be blank", "alert");

                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 2 &&
                            editTextPollOption3.getText().length() > 150) {
                        setSnackbar("Poll option 1 cannot be more than 150 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 2 &&
                            editTextPollOption3.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll option 1 cannot be blank", "alert");

                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 3 &&
                            editTextPollOption4.getText().length() > 150) {
                        setSnackbar("Poll option 4 cannot be more than 150 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 3 &&
                            editTextPollOption4.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll option 4 cannot be blank", "alert");

                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 4 &&
                            editTextPollOption5.getText().length() > 150) {
                        setSnackbar("Poll option 5 cannot be more than 150 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            numberOfPollOptions > 4 &&
                            editTextPollOption5.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll option 5 cannot be blank", "alert");

                    } else if (checkBoxHasPoll.isChecked() &&
                            editTextPollEndDate.getText().length() > 20) {
                        setSnackbar("Poll end date cannot be more than 20 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            editTextPollEndDate.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll end date cannot be blank", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            editTextPollEndTime.getText().length() > 20) {
                        setSnackbar("Poll end time cannot be more than 20 characters", "alert");
                    } else if (checkBoxHasPoll.isChecked() &&
                            editTextPollEndTime.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Poll end time cannot be blank", "alert");

                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewDiscussActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Starting a new discussion");
                            } else {
                                progressDialog.setTitle("Updating discussion");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();


                            message = editTextMessage.getText().toString();
                            pollEndDate = editTextPollEndDate.getText().toString();
                            pollEndTime = editTextPollEndTime.getText().toString();

                            pollTitleOption1 = editTextPollOption1.getText().toString();
                            pollTitleOption2 = editTextPollOption2.getText().toString();
                            pollTitleOption3 = editTextPollOption3.getText().toString();
                            pollTitleOption4 = editTextPollOption4.getText().toString();
                            pollTitleOption5 = editTextPollOption5.getText().toString();

                            if (checkBoxHasMessage.isChecked()) {
                                hasMessage = 1;
                            } else {
                                hasMessage = 0;
                            }

                            if (checkBoxHasImage.isChecked()) {
                                hasImage = 1;
                            } else {
                                hasImage = 0;
                            }

                            pollExpiryDateTime = pollEndDate +" "+ pollEndTime;

                            if (type.equalsIgnoreCase("create")) {
                                sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                                guestSchoolId = sharedPreferences.getInt("user_guest_school_id", 0);
                                databaseReferenceDiscussAnswerChats = databaseReferenceMain.child("guest_school_id_" + String.valueOf(guestSchoolId))
                                        .child("discuss");

                                databaseReferenceDiscussTeacherAnswerChats = databaseReferenceMain.child("guest_school_id_" + String.valueOf(guestSchoolId))
                                        .child("discuss");

                                /*Discuss chat*/
                                answerRoom = databaseReferenceDiscussAnswerChats.push().getKey();
                                databaseReferenceDiscussAnswerRoom = databaseReferenceDiscussAnswerChats.child(answerRoom);
                                databaseReferenceDiscussAnswerRoomChat = databaseReferenceDiscussAnswerRoom.child("chat");
                                databaseReferenceDiscussAnswerRoomBody = databaseReferenceDiscussAnswerRoom.child("body");
                                databaseReferenceDiscussAnswerRoomIsTyping = databaseReferenceDiscussAnswerRoomBody.child("is_typing");
                                databaseReferenceDiscussAnswerRoomTypingCount = databaseReferenceDiscussAnswerRoomIsTyping.child("typing_count");

                                if(discussType.equalsIgnoreCase("subject")){
                                    teacherAnswerRoom = databaseReferenceDiscussTeacherAnswerChats.push().getKey();
                                    databaseReferenceDiscussTeacherAnswerRoom = databaseReferenceDiscussTeacherAnswerChats.child(teacherAnswerRoom);
                                    databaseReferenceDiscussTeacherAnswerRoomChat = databaseReferenceDiscussTeacherAnswerRoom.child("chat");
                                    databaseReferenceDiscussTeacherAnswerRoomBody = databaseReferenceDiscussTeacherAnswerRoom.child("body");
                                    databaseReferenceDiscussTeacherAnswerRoomIsTyping = databaseReferenceDiscussTeacherAnswerRoomBody.child("is_typing");
                                    databaseReferenceDiscussTeacherAnswerRoomTypingCount = databaseReferenceDiscussTeacherAnswerRoomIsTyping.child("typing_count");
                                }

                                /*firebaseFirstMessageNewsId = databaseReferenceDiscussAnswerRoomChat.push().getKey();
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

                                databaseReferenceDiscussAnswerRoomChat.push().setValue(messageMapStudent, new AyaRealtimeNode.CompletionListener() {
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
                            String url = URL_API + DISCUSS_CREATE_DISCUSS;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response DISCUSS_CREATE_DISCUSS " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
                                        String errorMessage;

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
                                                    setSnackbar("Discussion has been started", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to start discussion. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to start discussion. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create plan. Please try again", "alert");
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

                                        params.put("select_id", String.valueOf(selectId));

                                        params.put("discuss_type", discussType);
                                        params.put("has_message", String.valueOf(hasMessage));
                                        params.put("message", message);
                                        params.put("has_image", String.valueOf(hasImage));
                                        params.put("image_link", discussImageLink);

                                        params.put("has_poll", String.valueOf(hasPoll));
                                        params.put("number_of_option", String.valueOf(numberOfPollOptions));
                                        params.put("poll_expiry_date", pollExpiryDateTime);

                                        params.put("poll_one_title", pollTitleOption1);
                                        params.put("poll_two_title", pollTitleOption2);
                                        params.put("poll_three_title", pollTitleOption3);
                                        params.put("poll_four_title", pollTitleOption4);
                                        params.put("poll_five_title", pollTitleOption5);

                                        params.put("teacher_answer_room", teacherAnswerRoom);
                                        params.put("answer_room", answerRoom);

                                        Log.d(TAG,"select_id " + String.valueOf(selectId));

                                        Log.d(TAG,"discuss_type " + discussType);
                                        Log.d(TAG,"has_message " + String.valueOf(hasMessage));
                                        Log.d(TAG,"message " + message);
                                        Log.d(TAG,"has_image " + String.valueOf(hasImage));
                                        Log.d(TAG,"image_link " + discussImageLink);

                                        Log.d(TAG,"has_poll " + String.valueOf(hasPoll));
                                        Log.d(TAG,"number_of_option " + String.valueOf(numberOfPollOptions));
                                        Log.d(TAG,"poll_expiry_date " + pollExpiryDateTime);

                                        Log.d(TAG,"poll_one_title " + pollTitleOption1);
                                        Log.d(TAG,"poll_two_title " + pollTitleOption2);
                                        Log.d(TAG,"poll_three_title " + pollTitleOption3);
                                        Log.d(TAG,"poll_four_title " + pollTitleOption4);
                                        Log.d(TAG,"poll_five_title " + pollTitleOption5);

                                        Log.d(TAG,"teacher_answer_room " + teacherAnswerRoom);
                                        Log.d(TAG,"answer_room " + answerRoom);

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
                                        Log.d(TAG, "Response DISCUSS_CREATE_DISCUSS " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
                                        String errorMessage;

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
                                                    setSnackbar("Discussion has been started", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                }else{
                                                    setSnackbar("Unable to start discussion. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to start discussion. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create plan. Please try again", "alert");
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

                                        params.put("select_id", String.valueOf(selectId));

                                        params.put("discuss_type", discussType);
                                        params.put("has_message", String.valueOf(hasMessage));
                                        params.put("message", message);
                                        params.put("has_image", String.valueOf(hasImage));
                                        params.put("image_link", discussImageLink);

                                        params.put("has_poll", String.valueOf(hasPoll));
                                        params.put("number_of_option", String.valueOf(numberOfPollOptions));
                                        params.put("poll_expiry_date", pollExpiryDateTime);

                                        params.put("poll_one_title", pollTitleOption1);
                                        params.put("poll_two_title", pollTitleOption2);
                                        params.put("poll_three_title", pollTitleOption3);
                                        params.put("poll_four_title", pollTitleOption4);
                                        params.put("poll_five_title", pollTitleOption5);

                                        params.put("teacher_answer_room", teacherAnswerRoom);
                                        params.put("answer_room", answerRoom);

                                        Log.d(TAG,"select_id " + String.valueOf(selectId));

                                        Log.d(TAG,"discuss_type " + discussType);
                                        Log.d(TAG,"has_message " + String.valueOf(hasMessage));
                                        Log.d(TAG,"message " + message);
                                        Log.d(TAG,"has_image " + String.valueOf(hasImage));
                                        Log.d(TAG,"image_link " + discussImageLink);

                                        Log.d(TAG,"has_poll " + String.valueOf(hasPoll));
                                        Log.d(TAG,"number_of_option " + String.valueOf(numberOfPollOptions));
                                        Log.d(TAG,"poll_expiry_date " + pollExpiryDateTime);

                                        Log.d(TAG,"poll_one_title " + pollTitleOption1);
                                        Log.d(TAG,"poll_two_title " + pollTitleOption2);
                                        Log.d(TAG,"poll_three_title " + pollTitleOption3);
                                        Log.d(TAG,"poll_four_title " + pollTitleOption4);
                                        Log.d(TAG,"poll_five_title " + pollTitleOption5);

                                        Log.d(TAG,"teacher_answer_room " + teacherAnswerRoom);
                                        Log.d(TAG,"answer_room " + answerRoom);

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
                    noInternetError();
                }
            }
        });
        
        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Start a discussion";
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
                } else {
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
                    discussImageLink = data.getStringExtra("file_path");
                    if (discussImageLink != null) {
                        if (discussImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(discussImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(imageViewImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(discussImageLink)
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
                            ActivityCompat.requestPermissions(CreateEditViewDiscussActivity.this,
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
        uCrop.start(CreateEditViewDiscussActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String discussTitleForFileTemp = "discuss_"+String.valueOf(discussId)+"_"+discussType;
            String discussTitleForFile = discussTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            if(IS_PRIME){
                databaseReferenceSquareProfile = databaseReference.child("_school_"+String.valueOf(SCHOOL_ID)).child("discuss");
            }else{
                databaseReferenceSquareProfile = databaseReference.child("discuss");
            }

            String fileName = "record_discuss_image_userId_" + String.valueOf(USER_ID) + "_" + discussTitleForFile + "_fileId_" + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewDiscussActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewDiscussActivity");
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

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewPoll.setVisibility(VISIBLE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewPoll.setVisibility(VISIBLE);
        }

        checkBoxHasImage.setEnabled(true);
        checkBoxHasMessage.setEnabled(true);
        checkBoxHasPoll.setEnabled(true);
        textInputLayoutMessage.setEnabled(true);
        textInputLayoutPollExpiryDate.setEnabled(true);
        textInputLayoutPollEndTime.setEnabled(true);

        editTextMessage.setEnabled(true);
        editTextPollEndDate.setEnabled(true);
        editTextPollEndTime.setEnabled(true);

        textInputLayoutPollOption1.setEnabled(true);
        textInputLayoutPollOption2.setEnabled(true);
        textInputLayoutPollOption3.setEnabled(true);
        textInputLayoutPollOption4.setEnabled(true);
        textInputLayoutPollOption5.setEnabled(true);

        editTextPollOption1.setEnabled(true);
        editTextPollOption2.setEnabled(true);
        editTextPollOption3.setEnabled(true);
        editTextPollOption4.setEnabled(true);
        editTextPollOption5.setEnabled(true);

        imageViewImage.setEnabled(true);

        textViewActivityTitle.setText(activityTitle);

        if (!message.equalsIgnoreCase("")) {
            editTextMessage.setText(message);
        }

        if (!pollEndDate.equalsIgnoreCase("")) {
            editTextPollEndDate.setText(pollEndDate);
        }

        if (!pollEndTime.equalsIgnoreCase("")) {
            editTextPollEndTime.setText(pollEndTime);
        }

        if(hasMessage > 0){
            checkBoxHasMessage.setChecked(true);
            AnimationHelper.expand(textInputLayoutMessage);
        }else{
            checkBoxHasMessage.setChecked(false);
            AnimationHelper.collapse(textInputLayoutMessage);
        }

        if(hasImage > 0){
            checkBoxHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutImage);
        }else{
            checkBoxHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutImage);
        }

        if(hasPoll > 0){
            checkBoxHasPoll.setChecked(true);
            AnimationHelper.expand(linearLayoutMainPoll);
        }else{
            checkBoxHasPoll.setChecked(false);
            AnimationHelper.collapse(linearLayoutMainPoll);
        }

        /*Image Code*/
        if (hasImage > 0) {
            if (discussImageLink != null) {
                if (discussImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(discussImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(discussImageLink)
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
}
