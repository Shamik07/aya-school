package in.thinktek.aayaa.ui.activity.createEditView.lessonPlan;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.LESSON_PLAN_CREATE_UPDATE_LESSON_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.LESSON_PLAN_GET_INDIVIDUAL_LESSON_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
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
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.manageContent.IndividualLessonPlanModel;
import in.thinktek.aayaa.model.individual.manageContent.IndividualLessonPlanObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.model.response.ResponseWithIdObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanPagesListActivity;

public class CreateEditViewLessonPlanActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewLessonPlanActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabLessonPlanPagesList;
    private CheckBox checkBoxDelete;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false,chapterSelected = false;
    private String type = "create",activityTitle;
    private ProgressDialog progressDialog;
    String lessonPlanTitle = "";
    int lessonPlanId = 0,isCreator = 1,createdByUserHasImage = 0,chapterId = 0,chapterHasImage = 0;
    String dateCreated = "", dateModified = "",createdByUserName = "",createdByUserImageLink = "",
    createdByUserAbb = "", createdByUserSubAccountType = "",chapterName = "", chapterImageLink = "";

    private boolean subjectSelected = false;
    private static final int REQUEST_SELECT_SUBJECT_FOR_TEACHER = 414;
    private static final int REQUEST_SELECT_CHAPTER = 999;

    private String subjectImageLink = "", subjectTitle = "",
            subjectAbb = "",createdByUserDescription = "",chapterAbb = "";
    int subjectId = 0, subjectHasImage = 0,isPublic = 0;
    
    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutTitle;
    private EditText editTextTitle;
    private CheckBox checkBoxIsPublic;

    private CardView cardViewSubject;
    private LinearLayout linearLayoutMainSubject;
    private Button buttonSelectSubject;
    private RelativeLayout relativeLayoutImageMainSubject,
            relativeLayoutOuterCircleImageViewSubject,
            relativeLayoutInnerTextViewSubject;
    private CircleImageView circleImageViewPicSubject;
    private TextView textViewSubjectTag, textViewAbbSubject,
            textViewSubjectTitle;

    CardView cardViewChapter;
    TextView textViewChapterTag;
    LinearLayout linearLayoutMainChapter;
    RelativeLayout relativeLayoutImageMainChapter;
    RelativeLayout relativeLayoutOuterCircleImageViewChapter;
    CircleImageView circleImageViewPicChapter;
    RelativeLayout relativeLayoutInnerTextViewChapter;
    TextView textViewAbbChapter;
    TextView textViewChapterTitle;
    Button buttonSelectChapter;

    private CardView cardViewCreatedBy;
    private LinearLayout linearLayoutMainCreatedBy;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private TextView textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewUserDescription,textViewCreatedByDate, textViewCreatedByDateTag;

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
        
        setContentView(R.layout.activity_create_edit_view_lesson_plan);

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
        textInputLayoutTitle = findViewById(R.id.text_input_layout_title);
        editTextTitle = findViewById(R.id.edit_text_title);
        checkBoxIsPublic = findViewById(R.id.check_box_is_public);


        cardViewSubject = findViewById(R.id.card_view_subject);
        textViewSubjectTag = findViewById(R.id.text_view_subject_tag);
        linearLayoutMainSubject = findViewById(R.id.linear_layout_main_subject);
        relativeLayoutImageMainSubject = findViewById(R.id.relative_layout_image_main_subject);
        relativeLayoutOuterCircleImageViewSubject = findViewById(R.id.relative_layout_outer_circle_image_view_subject);
        circleImageViewPicSubject = findViewById(R.id.circle_image_view_pic_subject);
        relativeLayoutInnerTextViewSubject = findViewById(R.id.relative_layout_inner_text_view_subject);
        textViewAbbSubject = findViewById(R.id.text_view_abb_subject);
        textViewSubjectTitle = findViewById(R.id.text_view_subject_title);
        buttonSelectSubject = findViewById(R.id.button_select_subject);


        cardViewChapter = findViewById(R.id.card_view_chapter);
        textViewChapterTag = findViewById(R.id.text_view_chapter_tag);
        linearLayoutMainChapter = findViewById(R.id.linear_layout_main_chapter);
        relativeLayoutImageMainChapter = findViewById(R.id.relative_layout_image_main_chapter);
        relativeLayoutOuterCircleImageViewChapter = findViewById(R.id.relative_layout_outer_circle_image_view_chapter);
        circleImageViewPicChapter = findViewById(R.id.circle_image_view_pic_chapter);
        relativeLayoutInnerTextViewChapter = findViewById(R.id.relative_layout_inner_text_view_chapter);
        textViewAbbChapter = findViewById(R.id.text_view_abb_chapter);
        textViewChapterTitle = findViewById(R.id.text_view_chapter_title);
        buttonSelectChapter = findViewById(R.id.button_select_chapter);


        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreateBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);
        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewUserDescription = findViewById(R.id.text_view_description);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);
        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);
        

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabLessonPlanPagesList = findViewById(R.id.fab_lesson_plan_pages_list);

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


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Lesson plan title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Lesson plan title");
        }

        checkBoxIsPublic.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsPublic.setTypeface(mTypefaceSubHeading);
        checkBoxIsPublic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isPublic = 1;
                } else {
                    isPublic = 0;
                }
            }
        });


        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setText("Subject -");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectSubject.setTypeface(mTypefaceHeading);
        buttonSelectSubject.setBackgroundColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorButtonSelect));
        buttonSelectSubject.setTextColor(ContextCompat.getColor(buttonSelectSubject.getContext(), R.color.ColorWhite));
        buttonSelectSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select subject");
                intent.putExtra("select", "subject");
                intent.putExtra("type", "teacher_subject");
                intent.putExtra("id", USER_ACCOUNT_ID);
                startActivityForResult(intent, REQUEST_SELECT_SUBJECT_FOR_TEACHER);
            }
        });


        cardViewChapter.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewChapterTag.setText("Chapter -");
        textViewChapterTag.setTypeface(mTypefaceSubHeading);
        textViewChapterTag.setTextColor(ContextCompat.getColor(textViewChapterTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewChapterTitle.setTypeface(mTypefaceHeading);
        textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectChapter.setTypeface(mTypefaceHeading);
        buttonSelectChapter.setBackgroundColor(ContextCompat.getColor(buttonSelectChapter.getContext(), R.color.ColorButtonSelect));
        buttonSelectChapter.setTextColor(ContextCompat.getColor(buttonSelectChapter.getContext(), R.color.ColorWhite));
        buttonSelectChapter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select chapter");
                intent.putExtra("select", "chapter");
                intent.putExtra("type", "subject");
                intent.putExtra("id", subjectId);
                startActivityForResult(intent, REQUEST_SELECT_CHAPTER);
            }
        });


        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewUserDescription.setTypeface(mTypefaceSubHeading);
        textViewUserDescription.setTextColor(ContextCompat.getColor(textViewUserDescription.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        fabLessonPlanPagesList.setBackgroundColor(ContextCompat.getColor(this, R.color.MainColorPrimary));
        fabLessonPlanPagesList.setImageResource(R.drawable.ic_list_white_24dp);
        fabLessonPlanPagesList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), LessonPlanPagesListActivity.class);
                launchNewIntent.putExtra("type","view"); // int
                launchNewIntent.putExtra("lesson_plan_id",lessonPlanId); // string
                launchNewIntent.putExtra("activity_title",lessonPlanTitle);
                launchNewIntent.putExtra("is_creator",isCreator);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (changesMade) {
                    if (editTextTitle.getText().length() > 150) {
                        setSnackbar("Title has to be less than 150 characters", "alert");
                    } else if (editTextTitle.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Title cannot be blank ", "alert");
                    } else if (!subjectSelected) {
                        setSnackbar("Please select subject ", "alert");
                    } else if (!chapterSelected) {
                        setSnackbar("Please select chapter ", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewLessonPlanActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new lesson plan");
                            } else {
                                progressDialog.setTitle("Updating lesson plan");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            if (checkBoxIsPublic.isChecked()) {
                                isPublic = 1;
                            } else {
                                isPublic = 0;
                            }

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            lessonPlanTitle = editTextTitle.getText().toString();
                            
                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + LESSON_PLAN_CREATE_UPDATE_LESSON_PLAN;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response LESSON_PLAN_CREATE_UPDATE_LESSON_PLAN " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            if(type.equalsIgnoreCase("create")){
                                                ResponseWithIdObjectModel responseWithIdObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                                error = responseWithIdObjectModel.isError();
                                                errorMessage = responseWithIdObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    lessonPlanId = responseWithIdObjectModel.getResponseId();
                                                    isCreator = 1;
                                                    type = "update";
                                                    setSnackbar("Lesson plan has been created", "info");
                                                    progressDialog.dismiss();

                                                    Intent launchNewIntent = new Intent(view.getContext(), LessonPlanPagesListActivity.class);
                                                    launchNewIntent.putExtra("type","view"); // int
                                                    launchNewIntent.putExtra("lesson_plan_id",lessonPlanId); // string
                                                    launchNewIntent.putExtra("activity_title",lessonPlanTitle);
                                                    launchNewIntent.putExtra("is_creator",isCreator);
                                                    view.getContext().startActivity(launchNewIntent);

                                                    setViews(view.getContext());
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
                                                        setSnackbar("Lesson plan has been update", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to update lesson plan. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to update lesson plan. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create lesson plan. Please try again", "alert");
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
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("title", lessonPlanTitle);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("lesson_plan_id", String.valueOf(lessonPlanId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "title " + lessonPlanTitle);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "lesson_plan_id " + String.valueOf(lessonPlanId));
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
                            } else {
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response LESSON_PLAN_CREATE_UPDATE_LESSON_PLAN " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error,result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            if(type.equalsIgnoreCase("create")){
                                                ResponseWithIdObjectModel responseWithIdObjectModel = mGson.fromJson(response, ResponseWithIdObjectModel.class);
                                                error = responseWithIdObjectModel.isError();
                                                errorMessage = responseWithIdObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    lessonPlanId = responseWithIdObjectModel.getResponseId();
                                                    isCreator = 1;
                                                    type = "update";
                                                    setSnackbar("Lesson plan has been created", "info");
                                                    progressDialog.dismiss();

                                                    Intent launchNewIntent = new Intent(view.getContext(), LessonPlanPagesListActivity.class);
                                                    launchNewIntent.putExtra("type","view"); // int
                                                    launchNewIntent.putExtra("lesson_plan_id",lessonPlanId); // string
                                                    launchNewIntent.putExtra("activity_title",lessonPlanTitle);
                                                    launchNewIntent.putExtra("is_creator",isCreator);
                                                    view.getContext().startActivity(launchNewIntent);

                                                    setViews(view.getContext());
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
                                                        setSnackbar("Lesson plan has been update", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to update lesson plan. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to update lesson plan. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create lesson plan. Please try again", "alert");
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
                                        params.put("subject_id", String.valueOf(subjectId));
                                        params.put("chapter_id", String.valueOf(chapterId));
                                        params.put("is_public", String.valueOf(isPublic));
                                        params.put("title", lessonPlanTitle);

                                        params.put("is_deleted", String.valueOf(isDeleted));
                                        params.put("lesson_plan_id", String.valueOf(lessonPlanId));

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "subject_id " + String.valueOf(subjectId));
                                        Log.d(TAG, "chapter_id " + String.valueOf(chapterId));
                                        Log.d(TAG, "is_public " + String.valueOf(isPublic));
                                        Log.d(TAG, "title " + lessonPlanTitle);

                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
                                        Log.d(TAG, "lesson_plan_id " + String.valueOf(lessonPlanId));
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
                        } else {
                            noInternetError();
                        }
                    }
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

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }


        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a lesson plan";
        } else {
            /*Get individual subject*/
            lessonPlanId = getIntent().getIntExtra("lesson_plan_id", 0);
            activityTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + activityTitle;
            if (lessonPlanId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewLessonPlanActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching lesson plan details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + LESSON_PLAN_GET_INDIVIDUAL_LESSON_PLAN;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response LESSON_PLAN_GET_INDIVIDUAL_LESSON_PLAN " + response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get lesson plan details. Please try again", "info");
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

                            params.put("lesson_plan_id", String.valueOf(lessonPlanId));
                            Log.d(TAG, "lesson_plan_id " + String.valueOf(lessonPlanId));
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
                            Log.d(TAG, "Response EXAMS_GET_INDIVIDUAL_EXAM " + response);
                            performOnResponseMethod(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get plan details. Please try again", "info");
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

                            params.put("lesson_plan_id", String.valueOf(lessonPlanId));
                            Log.d(TAG, "lesson_plan_id " + String.valueOf(lessonPlanId));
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
            } else {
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

                Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                    fabLessonPlanPagesList.setVisibility(GONE);
                }
                else {
                    // keyboard is closed
                    fabSend.show();
                    if(type.equalsIgnoreCase("create")){
                        fabEdit.setVisibility(GONE);
                        fabLessonPlanPagesList.setVisibility(GONE);
                    }else{
                        fabLessonPlanPagesList.setVisibility(VISIBLE);
                        Log.d(TAG, "keyboard is closed");
                        if(isCreator > 0){
                            fabEdit.setVisibility(VISIBLE);
                        }else{
                            fabEdit.setVisibility(GONE);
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

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualLessonPlanModel individualLessonPlanModel;

        if (!response.isEmpty()) {
            IndividualLessonPlanObjectModel individualLessonPlanObjectModel = mGson.fromJson(response, IndividualLessonPlanObjectModel.class);
            error = individualLessonPlanObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get lesson plan details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualLessonPlanModel = individualLessonPlanObjectModel.getIndividualLessonPlanModel();
                if (individualLessonPlanModel != null) {
                    /*Set model variables and call setView*/
                    lessonPlanId = individualLessonPlanModel.getLessonPlanId();
                    lessonPlanTitle = individualLessonPlanModel.getTitle();

                    isPublic = individualLessonPlanModel.getIsPublic();
                    chapterId = individualLessonPlanModel.getChapterId();
                    chapterName = individualLessonPlanModel.getChapterName();
                    chapterAbb = individualLessonPlanModel.getChapterAbb();
                    chapterHasImage = individualLessonPlanModel.getChapterHasImage();
                    chapterImageLink = individualLessonPlanModel.getChapterImageLink();
                    
                    subjectId = individualLessonPlanModel.getSubjectId();
                    subjectTitle = individualLessonPlanModel.getSubjectTitle();
                    subjectAbb = individualLessonPlanModel.getSubjectAbb();
                    subjectHasImage = individualLessonPlanModel.getSubjectHasImage();
                    subjectImageLink = individualLessonPlanModel.getSubjectImageLink();

                    isDeleted = individualLessonPlanModel.getIsDeleted();
                    
                    createdByUserName = individualLessonPlanModel.getCreatedByUserName();
                    createdByUserHasImage = individualLessonPlanModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualLessonPlanModel.getCreatedByUserImageLink();
                    createdByUserAbb = individualLessonPlanModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualLessonPlanModel.getCreatedByUserSubAccountType();
                    createdByUserDescription = individualLessonPlanModel.getCreatedByUserDescription();
                    
                    isCreator = individualLessonPlanModel.getIsCreator();

                    dateCreated = individualLessonPlanModel.getDateCreated();
                    dateModified = individualLessonPlanModel.getDateModified();

                    if(subjectId != 0){
                        subjectSelected = true;
                    }

                    if(chapterId != 0){
                        chapterSelected = true;
                    }
                    
                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get lesson plan details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get lesson plan details. Please try again", "info");
            progressDialog.dismiss();
            finish();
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
                case REQUEST_SELECT_SUBJECT_FOR_TEACHER: {
                    subjectImageLink = data.getStringExtra("select_image_link");
                    subjectHasImage = data.getIntExtra("select_has_image", 0);
                    subjectId = data.getIntExtra("select_id", 0);
                    subjectTitle = data.getStringExtra("select_title");
                    subjectAbb = data.getStringExtra("select_abb");
                    subjectSelected = true;
                    setSnackbar("Subject selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_CHAPTER: {
                    chapterImageLink = data.getStringExtra("select_image_link");
                    chapterHasImage = data.getIntExtra("select_has_image", 0);
                    chapterId = data.getIntExtra("select_id", 0);
                    chapterName = data.getStringExtra("select_title");
                    chapterAbb = data.getStringExtra("select_abb");
                    chapterSelected = true;
                    setSnackbar("Chapter selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_SUBJECT_FOR_TEACHER) {
                subjectSelected = false;
                setSnackbar("Failed to select subject", "alert");
                setViews(this);
            }else if (requestCode == REQUEST_SELECT_CHAPTER) {
                chapterSelected = false;
                setSnackbar("Failed to select chapter", "alert");
                setViews(this);
            }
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
            cardViewSubject.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.setVisibility(GONE);
            fabLessonPlanPagesList.setVisibility(GONE);
        } else {
            cardViewSubject.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewChapter.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabLessonPlanPagesList.setVisibility(VISIBLE);
            if(isCreator > 0){
                fabEdit.setVisibility(VISIBLE);
            }else{
                fabEdit.setVisibility(GONE);
            }
        }

        if (canEdit) {
            checkBoxIsPublic.setEnabled(true);
            checkBoxDelete.setEnabled(true);

            textInputLayoutTitle.setEnabled(true);
            editTextTitle.setEnabled(true);

            buttonSelectChapter.setEnabled(true);
            buttonSelectSubject.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsPublic.setEnabled(false);
            checkBoxDelete.setEnabled(false);

            textInputLayoutTitle.setEnabled(false);
            editTextTitle.setEnabled(false);

            buttonSelectChapter.setEnabled(false);
            buttonSelectSubject.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!lessonPlanTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(lessonPlanTitle);
        }

        if(isDeleted > 0){
            checkBoxDelete.setChecked(true);
        }else{
            checkBoxDelete.setChecked(false);
        }

        if(isPublic > 0){
            checkBoxIsPublic.setChecked(true);
        }else{
            checkBoxIsPublic.setChecked(false);
        }

        if(subjectSelected){
            Log.d(TAG, "subjectSelected is true");
            AnimationHelper.expand(linearLayoutMainSubject);
            buttonSelectSubject.setText("Change subject");
        }else{
            Log.d(TAG, "subjectSelected is false");
            AnimationHelper.collapse(linearLayoutMainSubject);
            buttonSelectSubject.setText("Select subject");
        }

        if(chapterSelected){
            Log.d(TAG, "chapterSelected is true");
            AnimationHelper.expand(linearLayoutMainChapter);

            buttonSelectChapter.setText("Change chapter");
        }else{
            Log.d(TAG, "chapterSelected is false");
            buttonSelectChapter.setText("Select chapter");
            AnimationHelper.collapse(linearLayoutMainChapter);
        }

        textViewSubjectTitle.setText(subjectTitle);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        
        if (subjectHasImage > 0) {
            relativeLayoutOuterCircleImageViewSubject.setVisibility(View.VISIBLE);
            circleImageViewPicSubject.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewSubject.setVisibility(View.GONE);
            textViewAbbSubject.setVisibility(View.GONE);

            if (subjectImageLink != null) {
                if (subjectImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(subjectImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicSubject);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(subjectImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSubject);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicSubject.getContext()).clear(
                        circleImageViewPicSubject.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicSubject.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewSubject.setVisibility(View.GONE);
            circleImageViewPicSubject.setVisibility(View.GONE);

            relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
            textViewAbbSubject.setVisibility(View.VISIBLE);

            textViewAbbSubject.setText(subjectAbb);
            textViewAbbSubject.setTypeface(mTypefaceHeading);
            textViewAbbSubject.setTextColor(ContextCompat.getColor(textViewAbbSubject.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSubject.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbSubject.setBackground(ContextCompat.getDrawable(textViewAbbSubject.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }


        textViewChapterTitle.setText(chapterName);
        textViewChapterTitle.setTextColor(ContextCompat.getColor(textViewChapterTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        
        if (chapterHasImage > 0) {
            relativeLayoutOuterCircleImageViewChapter.setVisibility(View.VISIBLE);
            circleImageViewPicChapter.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewChapter.setVisibility(View.GONE);
            textViewAbbChapter.setVisibility(View.GONE);

            if (chapterImageLink != null) {
                if (chapterImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(chapterImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicChapter);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(chapterImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicChapter);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicChapter.getContext()).clear(
                        circleImageViewPicChapter.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicChapter.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicChapter.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicChapter.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewChapter.setVisibility(View.GONE);
            circleImageViewPicChapter.setVisibility(View.GONE);

            relativeLayoutInnerTextViewChapter.setVisibility(View.VISIBLE);
            textViewAbbChapter.setVisibility(View.VISIBLE);

            textViewAbbChapter.setText(chapterAbb);
            textViewAbbChapter.setTypeface(mTypefaceHeading);
            textViewAbbChapter.setTextColor(ContextCompat.getColor(textViewAbbChapter.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewChapter.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewChapter.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbChapter.setBackground(ContextCompat.getDrawable(textViewAbbChapter.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if(createdByUserHasImage > 0){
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
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(createdByUserSubAccountType)));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByUserAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewUserDescription.setText(createdByUserDescription);
        textViewUserDescription.setTypeface(mTypefaceHeading);
        textViewUserDescription.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimaryText()));

        textViewCreatedByName.setText(createdByUserName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setText(dateModified);
        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setText(dateCreated);
        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
