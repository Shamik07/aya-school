package in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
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
import android.widget.LinearLayout;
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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class CreateEditViewQuestionPaperSectionActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewQuestionPaperSectionActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabDelete;
    private ScrollView scrollView;
    private boolean changesMade = false, canEdit = false;
    private String type = "create", activityTitle;
    private ProgressDialog progressDialog;
    int selectId = 0, questionPaperSectionId = 0, isCreator = 0,questionPaperIsSet = 0,
            minDifficulty = 0, maxDifficulty = 0, numberOfQuestions = 0, hasMultipleChoice = 0,
            marks = 0, timeNeeded = 0, sectionNumber = 0, isPracticeExam = 0;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    CheckBox checkBoxHasMultipleChoice;
    TextInputLayout textInputLayoutMinDifficulty;
    EditText editTextMinDifficulty;
    TextInputLayout textInputLayoutMaxDifficulty;
    EditText editTextMaxDifficulty;
    TextInputLayout textInputLayoutSectionNumber;
    EditText editTextSectionNumber;
    TextInputLayout textInputLayoutMarks;
    EditText editTextMarks;
    TextInputLayout textInputLayoutTimeNeeded;
    EditText editTextTimeNeeded;
    TextInputLayout textInputLayoutNumberOfQuestions;
    EditText editTextNumberOfQuestions;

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

        setContentView(R.layout.activity_create_edit_view_question_paper_section);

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


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        checkBoxHasMultipleChoice = findViewById(R.id.check_box_has_multiple_choice);
        textInputLayoutMinDifficulty = findViewById(R.id.text_input_layout_min_difficulty);
        editTextMinDifficulty = findViewById(R.id.edit_text_min_difficulty);
        textInputLayoutMaxDifficulty = findViewById(R.id.text_input_layout_max_difficulty);
        editTextMaxDifficulty = findViewById(R.id.edit_text_max_difficulty);
        textInputLayoutSectionNumber = findViewById(R.id.text_input_layout_section_number);
        editTextSectionNumber = findViewById(R.id.edit_text_section_number);
        textInputLayoutMarks = findViewById(R.id.text_input_layout_marks);
        editTextMarks = findViewById(R.id.edit_text_marks);
        textInputLayoutTimeNeeded = findViewById(R.id.text_input_layout_time_needed);
        editTextTimeNeeded = findViewById(R.id.edit_text_time_needed);
        textInputLayoutNumberOfQuestions = findViewById(R.id.text_input_layout_number_of_questions);
        editTextNumberOfQuestions = findViewById(R.id.edit_text_number_of_questions);


        fabSend = findViewById(R.id.fab_send);
        fabDelete = findViewById(R.id.fab_delete);


        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;
            isCreator = 1;
            activityTitle = "Create a question paper section";

            selectId = getIntent().getIntExtra("select_id", 0);
            isPracticeExam = getIntent().getIntExtra("is_practice_exam", 0);

            checkBoxHasMultipleChoice.setEnabled(true);

            textInputLayoutMinDifficulty.setEnabled(true);
            editTextMinDifficulty.setEnabled(true);
            textInputLayoutMaxDifficulty.setEnabled(true);
            editTextMaxDifficulty.setEnabled(true);
            textInputLayoutSectionNumber.setEnabled(true);
            editTextSectionNumber.setEnabled(true);
            textInputLayoutMarks.setEnabled(true);
            editTextMarks.setEnabled(true);
            textInputLayoutTimeNeeded.setEnabled(true);
            editTextTimeNeeded.setEnabled(true);
            textInputLayoutNumberOfQuestions.setEnabled(true);
            editTextNumberOfQuestions.setEnabled(true);
        } else {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

            questionPaperSectionId = getIntent().getIntExtra("question_paper_section_id", 0);
            minDifficulty = getIntent().getIntExtra("min_difficulty", 0);
            maxDifficulty = getIntent().getIntExtra("max_difficulty", 0);
            numberOfQuestions = getIntent().getIntExtra("number_of_questions", 0);
            hasMultipleChoice = getIntent().getIntExtra("has_multiple_choice", 0);
            marks = getIntent().getIntExtra("marks", 0);
            timeNeeded = getIntent().getIntExtra("time_needed", 0);
            sectionNumber = getIntent().getIntExtra("section_number", 0);
            questionPaperIsSet = getIntent().getIntExtra("question_paper_is_set", 0);
            isCreator = getIntent().getIntExtra("is_creator", 0);

            if (isCreator > 0) {
                activityTitle = "Update question paper section";
            } else {
                activityTitle = "Question paper section";
            }

            checkBoxHasMultipleChoice.setEnabled(false);

            textInputLayoutMinDifficulty.setEnabled(false);
            editTextMinDifficulty.setEnabled(false);
            textInputLayoutMaxDifficulty.setEnabled(false);
            editTextMaxDifficulty.setEnabled(false);
            textInputLayoutSectionNumber.setEnabled(false);
            editTextSectionNumber.setEnabled(false);
            textInputLayoutMarks.setEnabled(false);
            editTextMarks.setEnabled(false);
            textInputLayoutTimeNeeded.setEnabled(false);
            editTextTimeNeeded.setEnabled(false);
            textInputLayoutNumberOfQuestions.setEnabled(false);
            editTextNumberOfQuestions.setEnabled(false);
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


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (hasMultipleChoice == 0) {
            checkBoxHasMultipleChoice.setChecked(false);
        } else {
            checkBoxHasMultipleChoice.setChecked(true);
        }

        checkBoxHasMultipleChoice.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasMultipleChoice.setTypeface(mTypefaceSubHeading);
        checkBoxHasMultipleChoice.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasMultipleChoice = 1;
                } else {
                    hasMultipleChoice = 0;
                }
            }
        });

        textInputLayoutMinDifficulty.setCounterEnabled(true);
        textInputLayoutMinDifficulty.setErrorEnabled(true);
        textInputLayoutMinDifficulty.setCounterMaxLength(1);
        textInputLayoutMinDifficulty.setTypeface(mTypefaceHeading);

        editTextMinDifficulty.setTypeface(mTypefaceSubHeading);
        editTextMinDifficulty.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMinDifficulty.setHint("");
            editTextMinDifficulty.setHint("Minimum difficulty");
            editTextMinDifficulty.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextMinDifficulty.setHint("");
            textInputLayoutMinDifficulty.setHint("Minimum difficulty");
        }

        textInputLayoutMaxDifficulty.setCounterEnabled(true);
        textInputLayoutMaxDifficulty.setErrorEnabled(true);
        textInputLayoutMaxDifficulty.setCounterMaxLength(2);
        textInputLayoutMaxDifficulty.setTypeface(mTypefaceHeading);

        editTextMaxDifficulty.setTypeface(mTypefaceSubHeading);
        editTextMaxDifficulty.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMaxDifficulty.setHint("");
            editTextMaxDifficulty.setHint("Maximum difficulty");
            editTextMaxDifficulty.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextMaxDifficulty.setHint("");
            textInputLayoutMaxDifficulty.setHint("Maximum difficulty");
        }

        textInputLayoutSectionNumber.setCounterEnabled(true);
        textInputLayoutSectionNumber.setErrorEnabled(true);
        textInputLayoutSectionNumber.setCounterMaxLength(2);
        textInputLayoutSectionNumber.setTypeface(mTypefaceHeading);

        editTextSectionNumber.setTypeface(mTypefaceSubHeading);
        editTextSectionNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSectionNumber.setHint("");
            editTextSectionNumber.setHint("Section number");
            editTextSectionNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSectionNumber.setHint("");
            textInputLayoutSectionNumber.setHint("Section number");
        }

        textInputLayoutMarks.setCounterEnabled(true);
        textInputLayoutMarks.setErrorEnabled(true);
        textInputLayoutMarks.setCounterMaxLength(2);
        textInputLayoutMarks.setTypeface(mTypefaceHeading);

        editTextMarks.setTypeface(mTypefaceSubHeading);
        editTextMarks.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMarks.setHint("");
            editTextMarks.setHint("Section total marks");
            editTextMarks.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextMarks.setHint("");
            textInputLayoutMarks.setHint("Section total marks");
        }

        textInputLayoutTimeNeeded.setCounterEnabled(true);
        textInputLayoutTimeNeeded.setErrorEnabled(true);
        textInputLayoutTimeNeeded.setCounterMaxLength(2);
        textInputLayoutTimeNeeded.setTypeface(mTypefaceHeading);

        editTextTimeNeeded.setTypeface(mTypefaceSubHeading);
        editTextTimeNeeded.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTimeNeeded.setHint("");
            editTextTimeNeeded.setHint("Time needed in minutes");
            editTextTimeNeeded.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTimeNeeded.setHint("");
            textInputLayoutTimeNeeded.setHint("Time needed in minutes");
        }

        textInputLayoutNumberOfQuestions.setCounterEnabled(true);
        textInputLayoutNumberOfQuestions.setErrorEnabled(true);
        textInputLayoutNumberOfQuestions.setCounterMaxLength(2);
        textInputLayoutNumberOfQuestions.setTypeface(mTypefaceHeading);

        editTextNumberOfQuestions.setTypeface(mTypefaceSubHeading);
        editTextNumberOfQuestions.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutNumberOfQuestions.setHint("");
            editTextNumberOfQuestions.setHint("Number of questions (Section marks will be divided equally)");
            editTextNumberOfQuestions.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextNumberOfQuestions.setHint("");
            textInputLayoutNumberOfQuestions.setHint("Number of questions (Section marks will be divided equally)");
        }

        if (type.equalsIgnoreCase("create")) {
            fabDelete.hide();
        } else {
            if (isCreator > 0) {
                if(questionPaperIsSet > 0){
                    fabDelete.hide();
                }else{
                    fabDelete.show();
                }
            } else {
                fabDelete.hide();
            }
        }

        editTextMinDifficulty.setText(String.valueOf(minDifficulty));
        editTextMaxDifficulty.setText(String.valueOf(maxDifficulty));
        editTextSectionNumber.setText(String.valueOf(sectionNumber));
        editTextMarks.setText(String.valueOf(marks));
        editTextTimeNeeded.setText(String.valueOf(timeNeeded));
        editTextNumberOfQuestions.setText(String.valueOf(numberOfQuestions));

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (type.equalsIgnoreCase("create")) {
                    if (editTextMinDifficulty.getText().length() > 1) {
                        setSnackbar("Minimum difficulty has to be less than 2 digits", "alert");
                    } else if (editTextMinDifficulty.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Minimum difficulty cannot be blank ", "alert");
                    } else if (Integer.parseInt(editTextMinDifficulty.getText().toString()) > 9) {
                        setSnackbar("Minimum difficulty cannot be more than 9 ", "alert");
                    } else if (Integer.parseInt(editTextMinDifficulty.getText().toString()) < 1) {
                        setSnackbar("Minimum difficulty cannot be less than 1 ", "alert");
                    } else if (editTextMaxDifficulty.getText().length() > 2) {
                        setSnackbar("Maximum difficulty has to be less than 3 digits", "alert");
                    } else if (editTextMaxDifficulty.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Maximum difficulty cannot be blank ", "alert");
                    } else if (Integer.parseInt(editTextMaxDifficulty.getText().toString()) > 10) {
                        setSnackbar("Maximum difficulty cannot be more than 10", "alert");
                    } else if (Integer.parseInt(editTextMaxDifficulty.getText().toString()) < 1) {
                        setSnackbar("Maximum difficulty cannot be less than 1 ", "alert");
                    } else if (Integer.parseInt(editTextMaxDifficulty.getText().toString()) <
                            Integer.parseInt(editTextMinDifficulty.getText().toString())) {
                        setSnackbar("Minimum difficulty cannot be more than maximum difficulty", "alert");
                    } else if (Integer.parseInt(editTextMaxDifficulty.getText().toString()) ==
                            Integer.parseInt(editTextMinDifficulty.getText().toString())) {
                        setSnackbar("Minimum difficulty cannot be equal to maximum difficulty", "alert");
                    } else if (editTextSectionNumber.getText().length() > 2) {
                        setSnackbar("Section number has to be less than 3 digits", "alert");
                    } else if (editTextSectionNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Section number cannot be blank ", "alert");
                    } else if (editTextMarks.getText().length() > 2) {
                        setSnackbar("Marks has to be less than 3 digits", "alert");
                    } else if (editTextMarks.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Marks cannot be blank ", "alert");
                    } else if (editTextTimeNeeded.getText().length() > 2) {
                        setSnackbar("Time needed has to be less than 3 digits", "alert");
                    } else if (editTextTimeNeeded.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Time needed cannot be blank ", "alert");
                    } else if (editTextNumberOfQuestions.getText().length() > 2) {
                        setSnackbar("Number of questions has to be less than 3 digits", "alert");
                    } else if (editTextNumberOfQuestions.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Number of questions cannot be blank ", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewQuestionPaperSectionActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            progressDialog.setTitle("Creating new question paper section");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxHasMultipleChoice.isChecked()) {
                                hasMultipleChoice = 1;
                            } else {
                                hasMultipleChoice = 0;
                            }

                            minDifficulty = Integer.parseInt(editTextMinDifficulty.getText().toString());
                            maxDifficulty = Integer.parseInt(editTextMaxDifficulty.getText().toString());
                            sectionNumber = Integer.parseInt(editTextSectionNumber.getText().toString());
                            marks = Integer.parseInt(editTextMarks.getText().toString());
                            timeNeeded = Integer.parseInt(editTextTimeNeeded.getText().toString());
                            numberOfQuestions = Integer.parseInt(editTextNumberOfQuestions.getText().toString());

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION " + response);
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
                                                if (result) {
                                                    setSnackbar("Section has been added to question paper.", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar("Unable to create question paper section. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create question paper section. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create question paper section. Please try again", "alert");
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
                                        params.put("select_id", String.valueOf(selectId));
                                        params.put("is_practice_exam", String.valueOf(isPracticeExam));
                                        params.put("min_difficulty", String.valueOf(minDifficulty));
                                        params.put("max_difficulty", String.valueOf(maxDifficulty));
                                        params.put("number", String.valueOf(sectionNumber));
                                        params.put("has_multiple_choice", String.valueOf(hasMultipleChoice));
                                        params.put("marks", String.valueOf(marks));
                                        params.put("time_needed", String.valueOf(timeNeeded));
                                        params.put("number_of_questions", String.valueOf(numberOfQuestions));

                                        params.put("question_paper_section_id", String.valueOf(questionPaperSectionId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                                        Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                                        Log.d(TAG, "min_difficulty " + String.valueOf(minDifficulty));
                                        Log.d(TAG, "max_difficulty " + String.valueOf(maxDifficulty));
                                        Log.d(TAG, "number " + String.valueOf(sectionNumber));
                                        Log.d(TAG, "has_multiple_choice " + String.valueOf(hasMultipleChoice));
                                        Log.d(TAG, "marks " + String.valueOf(marks));
                                        Log.d(TAG, "time_needed " + String.valueOf(timeNeeded));
                                        Log.d(TAG, "number_of_questions " + String.valueOf(numberOfQuestions));

                                        Log.d(TAG, "question_paper_section_id " + String.valueOf(questionPaperSectionId));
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
                                        Log.d(TAG, "Response EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION " + response);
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
                                                if (result) {
                                                    setSnackbar("Section has been added to question paper.", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar("Unable to create question paper section. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create question paper section. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create question paper section. Please try again", "alert");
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
                                        params.put("select_id", String.valueOf(selectId));
                                        params.put("is_practice_exam", String.valueOf(isPracticeExam));
                                        params.put("min_difficulty", String.valueOf(minDifficulty));
                                        params.put("max_difficulty", String.valueOf(maxDifficulty));
                                        params.put("number", String.valueOf(sectionNumber));
                                        params.put("has_multiple_choice", String.valueOf(hasMultipleChoice));
                                        params.put("marks", String.valueOf(marks));
                                        params.put("time_needed", String.valueOf(timeNeeded));
                                        params.put("number_of_questions", String.valueOf(numberOfQuestions));

                                        params.put("question_paper_section_id", String.valueOf(questionPaperSectionId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "select_id " + String.valueOf(selectId));
                                        Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                                        Log.d(TAG, "min_difficulty " + String.valueOf(minDifficulty));
                                        Log.d(TAG, "max_difficulty " + String.valueOf(maxDifficulty));
                                        Log.d(TAG, "number " + String.valueOf(sectionNumber));
                                        Log.d(TAG, "has_multiple_choice " + String.valueOf(hasMultipleChoice));
                                        Log.d(TAG, "marks " + String.valueOf(marks));
                                        Log.d(TAG, "time_needed " + String.valueOf(timeNeeded));
                                        Log.d(TAG, "number_of_questions " + String.valueOf(numberOfQuestions));

                                        Log.d(TAG, "question_paper_section_id " + String.valueOf(questionPaperSectionId));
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


        fabDelete.setBackgroundColor(ContextCompat.getColor(this, R.color.ColorRed));
        fabDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(type.equalsIgnoreCase("create")){
                    fabDelete.hide();
                }else{
                    boolean isOnline;
                    isOnline = General.isOnline();
                    if (isOnline) {
                        progressDialog = new ProgressDialog(CreateEditViewQuestionPaperSectionActivity.this);
                        progressDialog.setMessage("Deleting ....");
                        progressDialog.setTitle("Delete question paper section");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        fabSend.setEnabled(false);
                        final Context context = view.getContext();
                        String url = URL_API + EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION " + response);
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
                                            if (result) {
                                                setSnackbar("Section has been deleted from question paper", "info");
                                                progressDialog.dismiss();
                                                finish();
                                            } else {
                                                setSnackbar("Unable to delete question paper section. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to delete question paper section. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to delete question paper section. Please try again", "alert");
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

                                    params.put("question_paper_section_id", String.valueOf(questionPaperSectionId));
                                    Log.d(TAG, "question_paper_section_id " + String.valueOf(questionPaperSectionId));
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
                                    Log.d(TAG, "Response EXAMS_CREATE_REMOVE_QUESTION_PAPER_SECTION " + response);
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
                                            if (result) {
                                                setSnackbar("Section has been deleted from question paper", "info");
                                                progressDialog.dismiss();
                                                finish();
                                            } else {
                                                setSnackbar("Unable to delete question paper section. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    } else {
                                        setSnackbar("Unable to delete question paper section. Please try again", "alert");
                                        progressDialog.dismiss();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    fabSend.setEnabled(true);
                                    setSnackbar("Unable to delete question paper section. Please try again", "alert");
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

                                    params.put("question_paper_section_id", String.valueOf(questionPaperSectionId));
                                    Log.d(TAG, "question_paper_section_id " + String.valueOf(questionPaperSectionId));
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

                Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabDelete.hide();
                } else {
                    // keyboard is closed
                    if (type.equalsIgnoreCase("create")) {
                        fabSend.show();
                        fabDelete.hide();
                    } else {
                        fabSend.show();
                        if (isCreator > 0) {
                            fabDelete.show();
                        } else {
                            if(questionPaperIsSet > 0){
                                fabDelete.hide();
                            }else{
                                fabDelete.show();
                            }
                        }

                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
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

    @Override
    public void onStop() {
        super.onStop();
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
