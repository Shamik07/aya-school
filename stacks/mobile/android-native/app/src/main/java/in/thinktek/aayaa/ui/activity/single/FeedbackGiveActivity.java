package in.thinktek.aayaa.ui.activity.single;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.FEEDBACK_GIVE_FEEDBACK;
import static in.thinktek.aayaa.tools.AppConstants.FEEDBACK_GIVE_FEEDBACK_FORM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.util.TypedValue;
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
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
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
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.chat.FeedbackChatActivity;

public class FeedbackGiveActivity extends AppCompatActivity {

    private static final String TAG = FeedbackGiveActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend;
    private ScrollView scrollView;
    private String activityTitle;
    private ProgressDialog progressDialog;

    CardView cardViewSession;
    LinearLayout linearLayoutSession;
    TextInputLayout textInputLayoutSessionNumber;
    EditText editTextSessionNumber;
    TextInputLayout textInputLayoutTeacher;
    EditText editTextTeacher;
    TextInputLayout textInputLayoutSubject;
    EditText editTextSubject;
    TextInputLayout textInputLayoutChapter;
    EditText editTextChapter;
    TextInputLayout textInputLayoutChapterDescription;
    EditText editTextChapterDescription;
    TextInputLayout textInputLayoutSessionTitle;
    EditText editTextSessionTitle;
    TextInputLayout textInputLayoutSessionDescription;
    EditText editTextSessionDescription;
    TextView textViewFeedbackVoteTag;

    LinearLayout linearLayoutButtons;
    Button buttonYes;
    Button buttonNo;
    ProgressBar progressBar;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    CheckBox checkBoxHaveADoubt;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;
    Button buttonSubmit;

    private AyaRealtimeNode databaseReferenceMain,
            databaseReferenceFeedbackDoubtChat,databaseReferenceChatRoom,
            databaseReferenceChatRoomChat,databaseReferenceChatRoomBody,
            databaseReferenceChatRoomIsTyping,databaseReferenceChatRoomTypingCount;

    int sessionCreated,feedbackId,feedbackPollSubmitted,vote,
            feedbackDoubtSubmitted,feedbackDoubtChatId,feedbackDoubtIsClosed,
    feedbackIsExpired,teacherHasImage,feedbackDoubtIsMute,guestSchoolId;
    String sessionNumber,sessionTitle,sessionDescription,chapterTitle,
            chapterDescription,chapterPosition,feedbackDoubtRoom,
            feedbackDoubtTitle,feedbackDoubtDescription,subjectTitle,
            teacherName,teacherImageLink,teacherAbb,teacherLastSeen,
            feedbackDoubtDateCreated,firebaseFirstMessageChatId;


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
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        //supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        /*Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                window.setStatusBarColor(ContextCompat.getColor(this,
                        ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/
        super.onCreate(savedInstanceState);

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        setContentView(R.layout.activity_feedback_give);

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewSession = findViewById(R.id.card_view_session);
        linearLayoutSession = findViewById(R.id.linear_layout_session);
        textInputLayoutSessionNumber = findViewById(R.id.text_input_layout_session_number);
        editTextSessionNumber = findViewById(R.id.edit_text_session_number);
        textInputLayoutTeacher = findViewById(R.id.text_input_layout_teacher);
        editTextTeacher = findViewById(R.id.edit_text_teacher);
        textInputLayoutSubject = findViewById(R.id.text_input_layout_subject);
        editTextSubject = findViewById(R.id.edit_text_subject);
        textInputLayoutChapter = findViewById(R.id.text_input_layout_chapter);
        editTextChapter = findViewById(R.id.edit_text_chapter);
        textInputLayoutChapterDescription = findViewById(R.id.text_input_layout_chapter_description);
        editTextChapterDescription = findViewById(R.id.edit_text_chapter_description);
        textInputLayoutSessionTitle = findViewById(R.id.text_input_layout_session_title);
        editTextSessionTitle = findViewById(R.id.edit_text_session_title);
        textInputLayoutSessionDescription = findViewById(R.id.text_input_layout_session_description);
        editTextSessionDescription = findViewById(R.id.edit_text_session_description);

        textViewFeedbackVoteTag = findViewById(R.id.text_view_feedback_vote_tag);
        linearLayoutButtons = findViewById(R.id.linear_layout_buttons);
        buttonYes = findViewById(R.id.button_yes);
        buttonNo = findViewById(R.id.button_no);
        progressBar = findViewById(R.id.progress_bar);


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        checkBoxHaveADoubt = findViewById(R.id.check_box_have_a_doubt);
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        textInputLayoutDescription = findViewById(R.id.text_input_layout_description);
        editTextDescription = findViewById(R.id.edit_text_description);
        buttonSubmit = findViewById(R.id.button_submit);


        fabSend = findViewById(R.id.fab_send);

        /*Manage intents here*/
        sessionCreated = getIntent().getIntExtra("session_created",0);
        feedbackId = getIntent().getIntExtra("feedback_id",0);
        sessionNumber = getIntent().getStringExtra("session_number");
        sessionTitle = getIntent().getStringExtra("session_title");
        sessionDescription = getIntent().getStringExtra("session_description");
        chapterTitle = getIntent().getStringExtra("chapter_title");
        chapterDescription = getIntent().getStringExtra("chapter_description");
        chapterPosition = getIntent().getStringExtra("chapter_position");
        feedbackPollSubmitted = getIntent().getIntExtra("feedback_poll_submitted",0);
        vote = getIntent().getIntExtra("vote",0);
        feedbackDoubtSubmitted = getIntent().getIntExtra("feedback_doubt_submitted",0);
        feedbackDoubtChatId = getIntent().getIntExtra("feedback_doubt_chat_id",0);
        feedbackDoubtRoom = getIntent().getStringExtra("feedback_doubt_room");
        feedbackDoubtTitle = getIntent().getStringExtra("feedback_doubt_title");
        feedbackDoubtDescription = getIntent().getStringExtra("feedback_doubt_description");
        feedbackDoubtIsClosed = getIntent().getIntExtra("feedback_doubt_is_closed",0);
        subjectTitle = getIntent().getStringExtra("subject_title");
        teacherName = getIntent().getStringExtra("teacher_name");
        teacherHasImage = getIntent().getIntExtra("teacher_has_image",0);
        teacherImageLink = getIntent().getStringExtra("teacher_image_link");
        teacherAbb = getIntent().getStringExtra("teacher_abb");
        teacherLastSeen = getIntent().getStringExtra("user_last_seen");
        feedbackDoubtDateCreated = getIntent().getStringExtra("feedback_doubt_date_created");
        feedbackIsExpired = getIntent().getIntExtra("feedback_is_expired",0);
        feedbackDoubtIsMute = getIntent().getIntExtra("feedback_is_mute",0);

        chapterTitle = chapterPosition+" - "+chapterTitle;

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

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

        activityTitle = "Feedback form for "+subjectTitle+"'s session number "+sessionNumber;
        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 15){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewSession.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textInputLayoutSessionNumber.setTypeface(mTypefaceHeading);
        textInputLayoutSessionNumber.setEnabled(false);
        editTextSessionNumber.setEnabled(false);
        editTextSessionNumber.setTypeface(mTypefaceSubHeading);
        editTextSessionNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSessionNumber.setHint("");
            editTextSessionNumber.setHint("Session number");
            editTextSessionNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSessionNumber.setHint("");
            textInputLayoutSessionNumber.setHint("Session number");
        }

        textInputLayoutTeacher.setTypeface(mTypefaceHeading);
        textInputLayoutTeacher.setEnabled(false);
        editTextTeacher.setEnabled(false);
        editTextTeacher.setTypeface(mTypefaceSubHeading);
        editTextTeacher.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTeacher.setHint("");
            editTextTeacher.setHint("Teacher");
            editTextTeacher.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTeacher.setHint("");
            textInputLayoutTeacher.setHint("Teacher");
        }

        textInputLayoutSubject.setTypeface(mTypefaceHeading);
        textInputLayoutSubject.setEnabled(false);
        editTextSubject.setEnabled(false);
        editTextSubject.setTypeface(mTypefaceSubHeading);
        editTextSubject.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSubject.setHint("");
            editTextSubject.setHint("Subject");
            editTextSubject.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSubject.setHint("");
            textInputLayoutSubject.setHint("Subject");
        }

        textInputLayoutChapter.setTypeface(mTypefaceHeading);
        textInputLayoutChapter.setEnabled(false);
        editTextChapter.setEnabled(false);
        editTextChapter.setTypeface(mTypefaceSubHeading);
        editTextChapter.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChapter.setHint("");
            editTextChapter.setHint("Chapter");
            editTextChapter.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextChapter.setHint("");
            textInputLayoutChapter.setHint("Chapter");
        }

        textInputLayoutChapterDescription.setTypeface(mTypefaceHeading);
        textInputLayoutChapterDescription.setEnabled(false);
        editTextChapterDescription.setEnabled(false);
        editTextChapterDescription.setTypeface(mTypefaceSubHeading);
        editTextChapterDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutChapterDescription.setHint("");
            editTextChapterDescription.setHint("Chapter description");
            editTextChapterDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextChapterDescription.setHint("");
            textInputLayoutChapterDescription.setHint("Chapter description");
        }

        textInputLayoutSessionTitle.setTypeface(mTypefaceHeading);
        textInputLayoutSessionTitle.setEnabled(false);
        editTextSessionTitle.setEnabled(false);
        editTextSessionTitle.setTypeface(mTypefaceSubHeading);
        editTextSessionTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSessionTitle.setHint("");
            editTextSessionTitle.setHint("Session title");
            editTextSessionTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSessionTitle.setHint("");
            textInputLayoutSessionTitle.setHint("Session title");
        }

        textInputLayoutSessionDescription.setTypeface(mTypefaceHeading);
        textInputLayoutSessionDescription.setEnabled(false);
        editTextSessionDescription.setEnabled(false);
        editTextSessionDescription.setTypeface(mTypefaceSubHeading);
        editTextSessionDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSessionDescription.setHint("");
            editTextSessionDescription.setHint("Session description");
            editTextSessionDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSessionDescription.setHint("");
            textInputLayoutSessionDescription.setHint("Session description");
        }

        textViewFeedbackVoteTag.setVisibility(View.VISIBLE);
        textViewFeedbackVoteTag.setText("Did you understand the lecture ?");
        textViewFeedbackVoteTag.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewFeedbackVoteTag.setTextColor(ContextCompat.getColor(textViewFeedbackVoteTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        buttonYes.setText("Yes");
        buttonYes.setTypeface(mTypefaceHeading);
        buttonYes.setBackgroundColor(ContextCompat.getColor(buttonYes.getContext(), R.color.GuestColorAccent));
        buttonYes.setTextColor(ContextCompat.getColor(buttonYes.getContext(), R.color.ColorWhite));
        buttonYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                buttonYes.setEnabled(false);
                progressBar.setVisibility(View.VISIBLE);
                progressBar.animate();

                progressDialog = new ProgressDialog(view.getContext());
                progressDialog.setMessage("Sending ....");
                progressDialog.setTitle("Send poll result");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                String url = URL_API + FEEDBACK_GIVE_FEEDBACK;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                final int answerFeedback = 1;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response FEEDBACK_GIVE_FEEDBACK " + response);

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error;
                            String errorMessage;
                            boolean result;
                            buttonYes.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();
                                result = responseObjectModel.getResponse();
                                if (error) {
                                    setSnackbar(errorMessage, "alert");
                                } else {
                                    if(result){
                                        vote = answerFeedback;
                                        feedbackPollSubmitted = 1;
                                        setSnackbar("Feedback form answered !", "confirm");
                                    }else{
                                        setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                    }
                                }
                            } else {
                                setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                Log.d(TAG, "Response is empty error");
                            }
                            setViews();
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            buttonYes.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            setSnackbar("Unable to answer feedback form. Please try again", "alert");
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

                            params.put("feedback_id", String.valueOf(feedbackId));
                            Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
                            params.put("answer_feedback", String.valueOf(answerFeedback));
                            Log.d(TAG, "answer_feedback " + String.valueOf(answerFeedback));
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
                            Log.d(TAG, "Response FEEDBACK_GIVE_FEEDBACK " + response);

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error;
                            String errorMessage;
                            boolean result;
                            buttonYes.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();
                                result = responseObjectModel.getResponse();
                                if (error) {
                                    setSnackbar(errorMessage, "alert");
                                } else {
                                    if(result){
                                        vote = answerFeedback;
                                        feedbackPollSubmitted = 1;
                                        setSnackbar("Feedback form answered !", "confirm");
                                    }else{
                                        setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                    }
                                }
                            } else {
                                setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                Log.d(TAG, "Response is empty error");
                            }
                            setViews();
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            buttonYes.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            setSnackbar("Unable to answer feedback form. Please try again", "alert");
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

                            params.put("feedback_id", String.valueOf(feedbackId));
                            Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
                            params.put("answer_feedback", String.valueOf(answerFeedback));
                            Log.d(TAG, "answer_feedback " + String.valueOf(answerFeedback));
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

        buttonNo.setText("No");
        buttonNo.setTypeface(mTypefaceHeading);
        buttonNo.setBackgroundColor(ContextCompat.getColor(buttonYes.getContext(), R.color.ColorRed));
        buttonNo.setTextColor(ContextCompat.getColor(buttonYes.getContext(), R.color.ColorWhite));
        buttonNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                buttonNo.setEnabled(false);
                progressBar.setVisibility(View.VISIBLE);
                progressBar.animate();
                String url = URL_API + FEEDBACK_GIVE_FEEDBACK;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;

                final int answerFeedback = 0;

                progressDialog = new ProgressDialog(view.getContext());
                progressDialog.setMessage("Sending ....");
                progressDialog.setTitle("Send poll result");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response FEEDBACK_GIVE_FEEDBACK " + response);

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error, result;
                            String errorMessage;
                            buttonNo.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if (error) {
                                    setSnackbar(errorMessage, "alert");
                                } else {
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        vote = answerFeedback;
                                        feedbackPollSubmitted = 1;
                                        setSnackbar("Feedback form answered !", "confirm");
                                    }else{
                                        setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            } else {
                                setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                Log.d(TAG, "Response is empty error");
                            }
                            setViews();
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            buttonNo.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            setSnackbar("Unable to answer feedback form. Please try again", "alert");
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

                            params.put("feedback_id", String.valueOf(feedbackId));
                            Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
                            params.put("answer_feedback", String.valueOf(answerFeedback));
                            Log.d(TAG, "answer_feedback " + String.valueOf(answerFeedback));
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
                            Log.d(TAG, "Response FEEDBACK_GIVE_FEEDBACK " + response);

                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error, result;
                            String errorMessage;
                            buttonNo.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();

                                if (error) {
                                    setSnackbar(errorMessage, "alert");
                                } else {
                                    result = responseObjectModel.getResponse();
                                    if(result){
                                        vote = answerFeedback;
                                        feedbackPollSubmitted = 1;
                                        setSnackbar("Feedback form answered !", "confirm");
                                    }else{
                                        setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                        Log.d(TAG, "Response is empty error");
                                    }
                                }
                            } else {
                                setSnackbar("Unable to answer feedback form. Please try again", "alert");
                                Log.d(TAG, "Response is empty error");
                            }
                            setViews();
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            buttonNo.setEnabled(true);
                            progressBar.setVisibility(View.GONE);
                            progressDialog.dismiss();
                            setSnackbar("Unable to answer feedback form. Please try again", "alert");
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

                            params.put("feedback_id", String.valueOf(feedbackId));
                            Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
                            params.put("answer_feedback", String.valueOf(answerFeedback));
                            Log.d(TAG, "answer_feedback " + String.valueOf(answerFeedback));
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


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        if (feedbackDoubtSubmitted == 0) {
            AnimationHelper.collapse(linearLayoutDetails);
            checkBoxHaveADoubt.setChecked(false);
        } else {
            AnimationHelper.expand(linearLayoutDetails);
            checkBoxHaveADoubt.setChecked(true);
        }

        checkBoxHaveADoubt.setText("Have a doubt");
        checkBoxHaveADoubt.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHaveADoubt.setTypeface(mTypefaceSubHeading);
        checkBoxHaveADoubt.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutDetails);
                } else {
                    AnimationHelper.collapse(linearLayoutDetails);
                }
            }
        });
        
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(250);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);
        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Doubt title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Doubt title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);
        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Doubt description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Doubt description");
        }

        buttonSubmit.setText("Submit");
        buttonSubmit.setTypeface(mTypefaceHeading);
        buttonSubmit.setBackgroundColor(ContextCompat.getColor(buttonSubmit.getContext(), R.color.MainColorPrimary));
        buttonSubmit.setTextColor(ContextCompat.getColor(buttonSubmit.getContext(), R.color.ColorWhite));
        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if(feedbackDoubtSubmitted > 0){
                    Intent launchFeedbackChat = new Intent(view.getContext(), FeedbackChatActivity.class);
                    launchFeedbackChat.putExtra("room", feedbackDoubtRoom);
                    launchFeedbackChat.putExtra("feedback_doubt_chat_id", feedbackDoubtChatId);
                    launchFeedbackChat.putExtra("feedback_id", feedbackId);
                    launchFeedbackChat.putExtra("is_closed", feedbackDoubtIsClosed);
                    launchFeedbackChat.putExtra("is_mute", feedbackDoubtIsMute);
                    launchFeedbackChat.putExtra("feedback_title", feedbackDoubtTitle);
                    launchFeedbackChat.putExtra("feedback_sub_title", teacherName);
                    launchFeedbackChat.putExtra("feedback_description", feedbackDoubtDescription);
                    launchFeedbackChat.putExtra("feedback_has_image", teacherHasImage);
                    launchFeedbackChat.putExtra("feedback_image_link", teacherImageLink);
                    launchFeedbackChat.putExtra("feedback_abb", teacherAbb);
                    launchFeedbackChat.putExtra("feedback_user_sub_account_type", "Teacher");
                    launchFeedbackChat.putExtra("date_created", feedbackDoubtDateCreated);
                    launchFeedbackChat.putExtra("user_last_seen", teacherLastSeen);
                    view.getContext().startActivity(launchFeedbackChat);
                }else{
                    if (editTextTitle.getText().length() > 250) {
                        setSnackbar("Doubt title has to be less than 250 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Doubt title cannot be blank ", "alert");
                    }else if(editTextDescription.getText().length() > 500){
                        setSnackbar("Doubt description cannot be more than 500 characters", "alert");
                    }else if (editTextDescription.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Doubt description cannot be blank", "alert");
                    } else{
                        feedbackDoubtTitle = editTextTitle.getText().toString();
                        feedbackDoubtDescription = editTextDescription.getText().toString();

                        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                        guestSchoolId = sharedPreferences.getInt("user_guest_school_id",0);
                        databaseReferenceFeedbackDoubtChat = databaseReferenceMain.child("guest_school_id_"+String.valueOf(guestSchoolId))
                                .child("feedback").child("feedback_id_"+String.valueOf(feedbackId));

                        /*Feedback chat*/
                        feedbackDoubtRoom = databaseReferenceFeedbackDoubtChat.push().getKey();
                        databaseReferenceChatRoom = databaseReferenceFeedbackDoubtChat.child(feedbackDoubtRoom);
                        databaseReferenceChatRoomChat = databaseReferenceChatRoom.child("chat");
                        databaseReferenceChatRoomBody = databaseReferenceChatRoom.child("body");
                        databaseReferenceChatRoomIsTyping = databaseReferenceChatRoomBody.child("is_typing");
                        databaseReferenceChatRoomTypingCount = databaseReferenceChatRoomIsTyping.child("typing_count");

                        firebaseFirstMessageChatId = databaseReferenceChatRoomChat.push().getKey();
                        String firstChatMessage = "Hi !\nTitle - " +feedbackDoubtTitle+
                                " .\nDescription - "+feedbackDoubtDescription;
                        Map<String, Object> messageMap = new HashMap<String, Object>();
                        messageMap.put("chatId", firebaseFirstMessageChatId);
                        messageMap.put("chatMessage", firstChatMessage);
                        messageMap.put("chatMessageType", "text");
                        messageMap.put("chatUserId", USER_ID);
                        messageMap.put("chatUserName", USER_NAME);
                        messageMap.put("chatUserImageLink", USER_PROFILE_IMAGE);
                        messageMap.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                        messageMap.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                        databaseReferenceChatRoomChat.push().setValue(messageMap, new AyaRealtimeNode.CompletionListener() {
                            @Override
                            public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                if (databaseError != null) {
                                    Log.e(TAG, "Failed to write message", databaseError.toException());
                                }
                            }
                        });

                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        builder.setTitle("Feedback doubt");
                        builder.setMessage("Your teacher "+teacherName+", Will be informed about this doubt."+
                                " Do you want to ask this doubt ?");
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
                                        buttonSubmit.setEnabled(false);
                                        final ProgressDialog progressDialog;
                                        progressDialog = new ProgressDialog(FeedbackGiveActivity.this);
                                        progressDialog.setMessage("Sending doubt ....");
                                        progressDialog.setTitle("Feedback doubt");
                                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                        progressDialog.show();
                                        String url = URL_API + FEEDBACK_GIVE_FEEDBACK_FORM;
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                        if(IS_COMPRESSED > 0){
                                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response FEEDBACK_GIVE_FEEDBACK_FORM " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    boolean result;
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
                                                                setSnackbar("Feedback doubt sent !", "confirm");
                                                                progressDialog.dismiss();
                                                                finish();
                                                            }else{
                                                                setSnackbar("Unable to send feedback doubt. Please try again", "alert");
                                                                progressDialog.dismiss();
                                                            }
                                                        }
                                                    } else {
                                                        setSnackbar("Unable to send feedback doubt. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    buttonSubmit.setEnabled(true);
                                                    setSnackbar("Unable to send feedback doubt. Please try again", "alert");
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

                                                    params.put("feedback_id", String.valueOf(feedbackId));
                                                    Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
                                                    params.put("title", feedbackDoubtTitle);
                                                    Log.d(TAG, "title " + feedbackDoubtTitle);
                                                    params.put("description", feedbackDoubtDescription);
                                                    Log.d(TAG, "description " + feedbackDoubtDescription);
                                                    params.put("feedback_room", feedbackDoubtRoom);
                                                    Log.d(TAG, "feedback_room " + feedbackDoubtRoom);
                                                    params.put("first_message_firebase_id", firebaseFirstMessageChatId);
                                                    Log.d(TAG, "first_message_firebase_id " + firebaseFirstMessageChatId);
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
                                                    Log.d(TAG, "Response FEEDBACK_GIVE_FEEDBACK_FORM " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    boolean result;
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
                                                                setSnackbar("Feedback doubt sent !", "confirm");
                                                                progressDialog.dismiss();
                                                                finish();
                                                            }else{
                                                                setSnackbar("Unable to send feedback doubt. Please try again", "alert");
                                                                progressDialog.dismiss();
                                                            }
                                                        }
                                                    } else {
                                                        setSnackbar("Unable to send feedback doubt. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    buttonSubmit.setEnabled(true);
                                                    setSnackbar("Unable to send feedback doubt. Please try again", "alert");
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

                                                    params.put("feedback_id", String.valueOf(feedbackId));
                                                    Log.d(TAG, "feedback_id " + String.valueOf(feedbackId));
                                                    params.put("title", feedbackDoubtTitle);
                                                    Log.d(TAG, "title " + feedbackDoubtTitle);
                                                    params.put("description", feedbackDoubtDescription);
                                                    Log.d(TAG, "description " + feedbackDoubtDescription);
                                                    params.put("feedback_room", feedbackDoubtRoom);
                                                    Log.d(TAG, "feedback_room " + feedbackDoubtRoom);
                                                    params.put("first_message_firebase_id", firebaseFirstMessageChatId);
                                                    Log.d(TAG, "first_message_firebase_id " + firebaseFirstMessageChatId);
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
                                });
                        builder.show();
                    }
                }
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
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
                } else {
                    // keyboard is closed
                    fabSend.show();
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews();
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

    public void setViews() {
        cardViewSession.setVisibility(VISIBLE);
        cardViewDetails.setVisibility(VISIBLE);

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 15){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        textInputLayoutSessionNumber.setEnabled(false);
        textInputLayoutTeacher.setEnabled(false);
        textInputLayoutSubject.setEnabled(false);
        textInputLayoutChapter.setEnabled(false);
        textInputLayoutChapterDescription.setEnabled(false);
        textInputLayoutSessionTitle.setEnabled(false);
        textInputLayoutSessionDescription.setEnabled(false);

        editTextSessionNumber.setEnabled(false);
        editTextTeacher.setEnabled(false);
        editTextSubject.setEnabled(false);
        editTextChapter.setEnabled(false);
        editTextChapterDescription.setEnabled(false);
        editTextSessionTitle.setEnabled(false);
        editTextSessionDescription.setEnabled(false);

        if(!sessionNumber.equalsIgnoreCase("")){
            textInputLayoutSessionNumber.setVisibility(VISIBLE);
            editTextSessionNumber.setVisibility(VISIBLE);
            editTextSessionNumber.setText(sessionNumber);
        }else{
            textInputLayoutSessionNumber.setVisibility(GONE);
            editTextSessionNumber.setVisibility(GONE);
        }

        if(!teacherName.equalsIgnoreCase("")){
            textInputLayoutTeacher.setVisibility(VISIBLE);
            editTextTeacher.setVisibility(VISIBLE);
            editTextTeacher.setText(teacherName);
        }else{
            textInputLayoutTeacher.setVisibility(GONE);
            editTextTeacher.setVisibility(GONE);
        }

        if(!subjectTitle.equalsIgnoreCase("")){
            textInputLayoutSubject.setVisibility(VISIBLE);
            editTextSubject.setVisibility(VISIBLE);
            editTextSubject.setText(subjectTitle);
        }else{
            textInputLayoutSubject.setVisibility(GONE);
            editTextSubject.setVisibility(GONE);
        }

        if(!chapterTitle.equalsIgnoreCase("")){
            textInputLayoutChapter.setVisibility(VISIBLE);
            editTextChapter.setVisibility(VISIBLE);
            editTextChapter.setText(chapterTitle);
        }else{
            textInputLayoutChapter.setVisibility(GONE);
            editTextChapter.setVisibility(GONE);
        }

        if(!chapterDescription.equalsIgnoreCase("")){
            textInputLayoutChapterDescription.setVisibility(VISIBLE);
            editTextChapterDescription.setVisibility(VISIBLE);
            editTextChapterDescription.setText(chapterDescription);
        }else{
            textInputLayoutChapterDescription.setVisibility(GONE);
            editTextChapterDescription.setVisibility(GONE);
        }

        if(sessionCreated > 0){
            if(!sessionTitle.equalsIgnoreCase("")){
                textInputLayoutSessionTitle.setVisibility(VISIBLE);
                editTextSessionTitle.setVisibility(VISIBLE);
                editTextSessionTitle.setText(sessionTitle);
            }else{
                textInputLayoutSessionTitle.setVisibility(GONE);
                editTextSessionTitle.setVisibility(GONE);
            }

            if(!sessionDescription.equalsIgnoreCase("")){
                textInputLayoutSessionDescription.setVisibility(VISIBLE);
                editTextSessionDescription.setVisibility(VISIBLE);
                editTextSessionDescription.setText(sessionDescription);
            }else{
                textInputLayoutSessionDescription.setVisibility(GONE);
                editTextSessionDescription.setVisibility(GONE);
            }
        }else{
            textInputLayoutSessionTitle.setVisibility(GONE);
            editTextSessionTitle.setVisibility(GONE);

            textInputLayoutSessionDescription.setVisibility(GONE);
            editTextSessionDescription.setVisibility(GONE);
        }

        if(feedbackPollSubmitted > 0){
            linearLayoutButtons.setWeightSum(1f);
            buttonYes.setEnabled(false);
            buttonNo.setEnabled(false);
            textViewFeedbackVoteTag.setText("Poll answered as - ");
            if(vote > 0){
                buttonYes.setText("Yes");
                buttonYes.setVisibility(VISIBLE);
                buttonYes.setBackgroundColor(ContextCompat.getColor(buttonYes.getContext(),
                        R.color.GuestColorAccent));

                buttonNo.setVisibility(GONE);
            }else{
                buttonYes.setVisibility(GONE);

                buttonNo.setText("No");
                buttonNo.setVisibility(VISIBLE);
                buttonNo.setBackgroundColor(ContextCompat.getColor(buttonYes.getContext(),
                        R.color.ColorRed));
            }
        }else{
            if(feedbackIsExpired > 0){
                textViewFeedbackVoteTag.setText("Feedback expired");
                buttonYes.setEnabled(false);
                buttonNo.setEnabled(false);
                buttonYes.setVisibility(GONE);
                buttonNo.setVisibility(GONE);
            }else{
                textViewFeedbackVoteTag.setText("Did you understand the lecture ?");
                buttonYes.setText("Yes");
                buttonYes.setEnabled(true);
                buttonYes.setVisibility(VISIBLE);
                buttonYes.setBackgroundColor(ContextCompat.getColor(buttonYes.getContext(),
                        R.color.GuestColorAccent));

                buttonNo.setText("No");
                buttonNo.setEnabled(true);
                buttonNo.setVisibility(VISIBLE);
                buttonNo.setBackgroundColor(ContextCompat.getColor(buttonYes.getContext(),
                        R.color.ColorRed));
            }
        }

        if(feedbackDoubtSubmitted > 0){
            cardViewDetails.setVisibility(VISIBLE);

            checkBoxHaveADoubt.setChecked(true);
            checkBoxHaveADoubt.setEnabled(false);
            AnimationHelper.expand(linearLayoutDetails);

            textInputLayoutTitle.setEnabled(false);
            editTextTitle.setEnabled(false);

            textInputLayoutDescription.setEnabled(false);
            editTextDescription.setEnabled(false);

            if(!feedbackDoubtTitle.equalsIgnoreCase("")){
                textInputLayoutTitle.setVisibility(VISIBLE);
                editTextTitle.setVisibility(VISIBLE);
                editTextTitle.setText(feedbackDoubtTitle);
            }else{
                textInputLayoutTitle.setVisibility(GONE);
                editTextTitle.setVisibility(GONE);
            }

            if(!feedbackDoubtDescription.equalsIgnoreCase("")){
                textInputLayoutDescription.setVisibility(VISIBLE);
                editTextDescription.setVisibility(VISIBLE);
                editTextDescription.setText(feedbackDoubtDescription);
            }else{
                textInputLayoutDescription.setVisibility(GONE);
                editTextDescription.setVisibility(GONE);
            }

            buttonSubmit.setText("Open Chat");
            buttonSubmit.setTypeface(mTypefaceHeading);
            buttonSubmit.setBackgroundColor(ContextCompat.getColor(buttonSubmit.getContext(),
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        }else{
            if(feedbackIsExpired > 0){
                cardViewDetails.setVisibility(GONE);
            }else{
                cardViewDetails.setVisibility(VISIBLE);
                checkBoxHaveADoubt.setChecked(false);
                AnimationHelper.collapse(linearLayoutDetails);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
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

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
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
